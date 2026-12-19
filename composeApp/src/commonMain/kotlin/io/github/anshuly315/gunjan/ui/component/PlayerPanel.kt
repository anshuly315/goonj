package io.github.anshuly315.gunjan.ui.component

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import io.github.anshuly315.gunjan.expect.ui.PlatformBackHandler
import io.github.anshuly315.gunjan.expect.ui.SystemBarAppearanceEffect
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/*
 * The mini player and the full player as one surface, after Zenith's PlayerPanel / PlayerDock /
 * PlayerSheetMotion (GPL-3.0, rezapranata089-bit). Rewritten for Gunjan: the panel grows out of
 * the mini player's own rectangle, follows a finger pulled up from it or down from the open player,
 * and the cover flies between the mini player's artwork and the player's.
 *
 * Every slide is a critically damped spring, so it never bounces, and runs through Compose's own
 * animation clock: Settings › Animation speed scales it, and "Off" makes it instant.
 */

/**
 * Zenith's figure was 150: no bounce, but a long settle. Recorded on the phone it covered most of
 * the screen in 0.3s and crept on for another 0.5s, which read as lag (Anshul, 2026-12-19). At 500
 * the same no-bounce slide is about 90% there in 0.18s and settled by about 0.3s.
 */
private const val SLIDE_STIFFNESS = 500f
private const val SLIDE_SETTLED_PX = 0.5f

/** Until this much of the way open, the panel's black fill is still fading in over the mini player. */
private const val FILL_UNTIL = 0.18f

/** The player's own content fades in over this much of the way. */
private const val CONTENT_FROM = 0.08f
private const val CONTENT_UNTIL = 0.55f

/** The mini player's corner, which the panel starts from. */
private val MINI_CORNER = 16.dp

/** On the way, the panel's corner grows toward a phone's own display corner. */
private val TRAVEL_CORNER = 32.dp

/**
 * Where the player panel stands, and what the cover flies between. One per window; the phone layout
 * provides it through [LocalPlayerPanel], and everything else (tablets, Desktop) gets null and keeps
 * the old sheet and side panel.
 */
@Stable
class PlayerPanelState internal constructor(
    private val scope: CoroutineScope,
    initiallyShown: Boolean,
) {
    /** Whether the panel is in the window at all. */
    var shown by mutableStateOf(initiallyShown)
        private set

    /** How far below fully open the panel's top is, in pixels. NaN when it simply stands open. */
    private var held by mutableFloatStateOf(Float.NaN)

    /** The window height: the whole way from closed to open. */
    internal var travel by mutableFloatStateOf(0f)

    /** Where the host sits in the window, so window rectangles can be read in its space. */
    internal var hostOrigin by mutableStateOf(Offset.Zero)

    /** The mini player's card and its artwork, in window coordinates. */
    internal var miniRect by mutableStateOf<Rect?>(null)
    internal var miniArtRect by mutableStateOf<Rect?>(null)
    internal var miniArtCorner by mutableStateOf(0.dp)

    /** The artwork the cover flight draws: the mini player's own picture. */
    internal var artUrl by mutableStateOf<String?>(null)

    /** The player's cover, in the open player's own coordinates. */
    internal var contentRoot: LayoutCoordinates? = null
    internal var playerArtRect by mutableStateOf<Rect?>(null)
    internal var playerArtCorner by mutableStateOf(0.dp)

    /** How fast a release must be, in pixels a second, to count as a flick. */
    internal var flingVelocity = 1500f

    /** Told when the panel comes and goes, so the app's own flag follows it. */
    internal var onShownChange: (Boolean) -> Unit = {}

    private var settle: Job? = null
    private var closing = false
    private var dismissPull = false
    private var pullStartAt = 0f
    private var pullStartNanos = 0L

    val holding: Boolean get() = !held.isNaN()

    /** 0 closed (the panel is the mini player), 1 fully open. */
    fun openFraction(): Float {
        if (!shown) return 0f
        val h = held
        if (h.isNaN() || travel <= 0f) return 1f
        return (1f - h / travel).coerceIn(0f, 1f)
    }

    /** Whether the cover is in flight: the panel is on its way and both ends are known. */
    fun coverFlying(): Boolean =
        shown && holding && miniArtRect != null && playerArtRect != null && artUrl != null

    /** A tap on the mini player, or anything else that asks for the player. */
    fun open() {
        if (shown) {
            // Asked again while it is on its way down: back up from where it is.
            if (closing && holding) {
                settle?.cancel()
                closing = false
                val from = held
                settle = scope.launch {
                    slide(from, 0f)
                    held = Float.NaN
                }
            }
            return
        }
        settle?.cancel()
        closing = false
        held = travel.takeIf { it > 0f } ?: 1f
        markShown(true)
        settle = scope.launch {
            slide(held, 0f)
            held = Float.NaN
        }
    }

    /** The player's own close, Back, a tap on the scrim: all go down the same way. */
    fun close() {
        if (!shown || closing) return
        closing = true
        dismissPull = false
        settle?.cancel()
        if (travel <= 0f) {
            dismiss()
            return
        }
        val from = if (holding) held else 0f
        held = from
        settle = scope.launch {
            slide(from, travel)
            dismiss()
        }
    }

    /** A finger pulling the mini player up by [delta] pixels (negative is up). */
    fun dragFromMini(delta: Float) {
        if (!holding) {
            if (delta >= 0f || shown || travel <= 0f) return
            settle?.cancel()
            closing = false
            held = travel
            pullStartAt = held
            pullStartNanos = System.nanoTime()
            markShown(true)
        }
        settle?.cancel()
        held = (held + delta).coerceIn(0f, travel)
    }

    /** The finger lifted: it goes the way it was flicked, or to whichever end is nearer. */
    fun release(velocity: Float) {
        if (!holding) return
        // A short fast swipe can lift with no speed on its last event; the pull's average covers it.
        val seconds = (System.nanoTime() - pullStartNanos) / 1e9f
        val average = if (seconds > 0f) (held - pullStartAt) / seconds else 0f
        val speed = if (abs(average) > abs(velocity)) average else velocity
        val open = if (abs(speed) >= flingVelocity) speed < 0f else held < travel / 2f
        closing = !open
        val from = held
        settle?.cancel()
        settle = scope.launch {
            slide(from, if (open) 0f else travel, speed)
            if (open) held = Float.NaN else dismiss()
        }
    }

    /** Whether a finger is pulling the open player down. */
    internal val pulling: Boolean get() = dismissPull

    /** A finger pulling the open player down. Returns how much of [delta] the panel took. */
    internal fun pullBy(delta: Float): Float {
        if (!shown || closing || travel <= 0f) return 0f
        if (!dismissPull) {
            if (delta <= 0f) return 0f
            settle?.cancel()
            dismissPull = true
            if (!holding) held = 0f
            pullStartAt = held
            pullStartNanos = System.nanoTime()
        }
        val before = held
        held = (held + delta).coerceIn(0f, travel)
        return held - before
    }

    internal fun releasePull(velocity: Float) {
        if (!dismissPull) return
        dismissPull = false
        release(velocity)
    }

    /** The app's flag went false while the panel was up: slide it away. */
    internal fun syncShown(wanted: Boolean) {
        if (wanted && !shown) open() else if (!wanted && shown) close()
    }

    private fun markShown(value: Boolean) {
        shown = value
        onShownChange(value)
    }

    private fun dismiss() {
        closing = false
        dismissPull = false
        held = Float.NaN
        playerArtRect = null
        contentRoot = null
        markShown(false)
    }

    private suspend fun slide(from: Float, to: Float, velocity: Float = 0f) {
        val max = travel.coerceAtLeast(1f)
        animate(
            initialValue = from,
            targetValue = to,
            initialVelocity = velocity,
            animationSpec = spring(Spring.DampingRatioNoBouncy, SLIDE_STIFFNESS, SLIDE_SETTLED_PX),
        ) { value, _ ->
            held = value.coerceIn(0f, max)
        }
    }

    /** The panel's rectangle this frame, in the host's space. */
    internal fun panelBounds(window: Size): Rect {
        val f = openFraction()
        val full = Rect(0f, 0f, window.width, window.height)
        if (f >= 1f) return full
        val mini = miniRect?.translate(-hostOrigin) ?: Rect(0f, window.height, window.width, window.height)
        return Rect(
            lerp(mini.left, full.left, f),
            lerp(mini.top, full.top, f),
            lerp(mini.right, full.right, f),
            lerp(mini.bottom, full.bottom, f),
        )
    }
}

/** The phone's player panel, or null where the player is a sheet or a side panel. */
val LocalPlayerPanel = staticCompositionLocalOf<PlayerPanelState?> { null }

@Composable
fun rememberPlayerPanelState(
    shown: Boolean,
    onShownChange: (Boolean) -> Unit,
): PlayerPanelState {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val state = remember { PlayerPanelState(scope, initiallyShown = shown) }
    val latest by rememberUpdatedState(onShownChange)
    state.onShownChange = { latest(it) }
    state.flingVelocity = with(density) { 600.dp.toPx() }
    androidx.compose.runtime.LaunchedEffect(shown) { state.syncShown(shown) }
    return state
}

private class PanelCorner(private val state: PlayerPanelState) : CornerSize {
    override fun toPx(shapeSize: Size, density: Density): Float {
        val f = state.openFraction()
        if (f >= 1f) return 0f
        return with(density) { lerp(MINI_CORNER.toPx(), TRAVEL_CORNER.toPx(), f) }
    }
}

/**
 * The panel, laid over the whole window. Always composed (empty and touch-transparent while
 * closed) so the window height is known before the first open.
 *
 * [appIsDark] is the app's own theme, for the status bar icons once the panel is put away.
 */
@Composable
fun PlayerPanelHost(
    state: PlayerPanelState,
    appIsDark: Boolean,
    content: @Composable (isOpen: Boolean, close: () -> Unit) -> Unit,
) {
    var full by remember { mutableStateOf(IntSize.Zero) }
    Box(
        Modifier
            .fillMaxSize()
            .onSizeChanged {
                full = it
                state.travel = it.height.toFloat()
            }.onGloballyPositioned { state.hostOrigin = it.positionInWindow() },
    ) {
        // Light status bar glyphs over the player once it covers most of the screen, and the app's
        // own again once it is put away.
        val overPage by remember { derivedStateOf { state.openFraction() > 0.5f } }
        SystemBarAppearanceEffect(isDark = overPage || appIsDark)
        if (!state.shown) return@Box
        PlatformBackHandler(enabled = true) { state.close() }
        val shape = remember(state) { RoundedCornerShape(PanelCorner(state)) }
        val isOpen by remember { derivedStateOf { state.openFraction() >= 1f } }
        // The scrim: the page dims as the player comes up, and a tap on it puts the player away.
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    val f = state.openFraction()
                    if (f < 1f) drawRect(Color.Black.copy(alpha = 0.55f * f))
                }.pointerInput(state) { detectTapGestures { state.close() } },
        )
        Box(
            Modifier
                .panelBounds(state)
                .clip(shape)
                .drawBehind {
                    val fill = (state.openFraction() / FILL_UNTIL).coerceIn(0f, 1f)
                    drawRect(Color.Black.copy(alpha = fill))
                }.playerPullDown(state),
        ) {
            Box(
                Modifier
                    .windowSized(state) { full }
                    .graphicsLayer {
                        alpha = ((state.openFraction() - CONTENT_FROM) / (CONTENT_UNTIL - CONTENT_FROM)).coerceIn(0f, 1f)
                    }.onGloballyPositioned { state.contentRoot = it },
            ) {
                content(isOpen) { state.close() }
            }
        }
        CoverFlight(state)
    }
}

/** The container's place this frame. */
private fun Modifier.panelBounds(state: PlayerPanelState): Modifier =
    layout { measurable, constraints ->
        val rect = state.panelBounds(Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat()))
        val placeable =
            measurable.measure(
                Constraints.fixed(rect.width.roundToInt().coerceAtLeast(1), rect.height.roundToInt().coerceAtLeast(1)),
            )
        layout(constraints.maxWidth, constraints.maxHeight) {
            placeable.place(rect.left.roundToInt(), rect.top.roundToInt())
        }
    }

/**
 * The player, laid out at the whole window's size whatever the panel is, and put back where the
 * window's left edge is: the panel reveals it, it is never squeezed.
 */
private fun Modifier.windowSized(
    state: PlayerPanelState,
    full: () -> IntSize,
): Modifier =
    layout { measurable, constraints ->
        val size = full().takeIf { it.width > 0 } ?: IntSize(constraints.maxWidth, constraints.maxHeight)
        val placeable = measurable.measure(Constraints.fixed(size.width, size.height))
        layout(constraints.maxWidth, constraints.maxHeight) {
            val rect = state.panelBounds(Size(size.width.toFloat(), size.height.toFloat()))
            placeable.place(-rect.left.roundToInt(), 0)
        }
    }

/**
 * Drag the open player down to put it away: a drag nothing inside claims, and the pull a list
 * leaves over at its top, both move the panel.
 */
@Composable
private fun Modifier.playerPullDown(state: PlayerPanelState): Modifier {
    val connection =
        remember(state) {
            object : NestedScrollConnection {
                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    // Back up first: a pulled panel returns before the list scrolls again.
                    if (!state.pulling || available.y >= 0f) return Offset.Zero
                    return Offset(0f, state.pullBy(available.y))
                }

                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (source != NestedScrollSource.UserInput || available.y <= 0f) return Offset.Zero
                    return Offset(0f, state.pullBy(available.y))
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    if (!state.pulling) return Velocity.Zero
                    state.releasePull(available.y)
                    return available
                }
            }
        }
    val dragState = rememberDraggableState { delta -> state.pullBy(delta) }
    return this
        .nestedScroll(connection)
        .draggable(
            state = dragState,
            orientation = Orientation.Vertical,
            onDragStopped = { velocity -> state.releasePull(velocity) },
        )
}

/** The cover on its way between the mini player and the player, drawn above both. */
@Composable
private fun CoverFlight(state: PlayerPanelState) {
    val flying by remember { derivedStateOf { state.coverFlying() } }
    if (!flying) return
    val density = LocalDensity.current
    val url = state.artUrl
    Box(
        Modifier
            .layout { measurable, constraints ->
                val f = state.openFraction()
                val from = state.miniArtRect?.translate(-state.hostOrigin) ?: Rect.Zero
                val to = state.playerArtRect ?: Rect.Zero
                val rect =
                    Rect(
                        lerp(from.left, to.left, f),
                        lerp(from.top, to.top, f),
                        lerp(from.right, to.right, f),
                        lerp(from.bottom, to.bottom, f),
                    )
                val placeable =
                    measurable.measure(
                        Constraints.fixed(rect.width.roundToInt().coerceAtLeast(1), rect.height.roundToInt().coerceAtLeast(1)),
                    )
                layout(constraints.maxWidth, constraints.maxHeight) {
                    placeable.place(IntOffset(rect.left.roundToInt(), rect.top.roundToInt()))
                }
            }.graphicsLayer {
                val f = state.openFraction()
                val corner = with(density) { lerp(state.miniArtCorner.toPx(), state.playerArtCorner.toPx(), f) }
                shape = RoundedCornerShape(corner)
                clip = true
            },
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalPlatformContext.current).data(url).build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/** The mini player's card: where the panel grows from. */
fun Modifier.playerPanelMiniBounds(state: PlayerPanelState?): Modifier =
    if (state == null) this else onGloballyPositioned { state.miniRect = it.boundsInWindow() }

/**
 * The mini player's artwork: where the cover flies from. It stands aside while the cover is in
 * flight, since the flying copy is the one on screen.
 */
@Composable
fun Modifier.playerPanelMiniCover(
    state: PlayerPanelState?,
    url: String?,
    corner: Dp,
): Modifier {
    if (state == null) return this
    androidx.compose.runtime.SideEffect {
        state.artUrl = url
        state.miniArtCorner = corner
    }
    return onGloballyPositioned { state.miniArtRect = it.boundsInWindow() }
        .graphicsLayer { alpha = if (state.coverFlying() && state.openFraction() > 0f) 0f else 1f }
}

/**
 * The player's cover: where the cover flies to. Read in the open player's own coordinates, so the
 * target is where it will be once the panel is up, wherever the panel is now.
 */
@Composable
fun Modifier.playerPanelCover(
    corner: Dp,
    enabled: Boolean = true,
): Modifier {
    val state = LocalPlayerPanel.current ?: return this
    if (!enabled) return this
    return this
        .onGloballyPositioned { coordinates ->
            val root = state.contentRoot ?: return@onGloballyPositioned
            if (!root.isAttached || !coordinates.isAttached) return@onGloballyPositioned
            val rect = root.localBoundingBoxOf(coordinates, clipBounds = false)
            val old = state.playerArtRect
            if (old == null || abs(old.left - rect.left) > 0.5f || abs(old.top - rect.top) > 0.5f ||
                abs(old.width - rect.width) > 0.5f || abs(old.height - rect.height) > 0.5f
            ) {
                state.playerArtRect = rect
            }
            state.playerArtCorner = corner
        }.graphicsLayer { alpha = if (state.coverFlying()) 0f else 1f }
}
