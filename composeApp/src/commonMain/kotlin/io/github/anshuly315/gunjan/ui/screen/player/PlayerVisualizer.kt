package io.github.anshuly315.gunjan.ui.screen.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import io.github.anshuly315.gunjan.expect.ui.cycleVisualizerMode
import io.github.anshuly315.gunjan.ui.icon.GraphicEq
import io.github.anshuly315.gunjan.ui.icon.SimpIcons
import io.github.anshuly315.gunjan.ui.theme.typo
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import io.github.anshuly315.gunjan.expect.ui.VisualizerLauncher
import io.github.anshuly315.gunjan.expect.ui.VisualizerMode
import io.github.anshuly315.gunjan.expect.ui.VisualizerSurface
import io.github.anshuly315.gunjan.expect.ui.rememberVisualizerFadeSettings
import io.github.anshuly315.gunjan.expect.ui.visualizerSupported
import io.github.anshuly315.gunjan.ui.component.LocalPlayerPanel
import kotlinx.coroutines.delay

/**
 * Where the playing song's cover sits on the player page, whatever the style. Each style marks its
 * cover with [PlayerCoverVisual]; the gesture layer uses the bounds to tell a swipe on the cover
 * from one elsewhere, and in "In cover" mode the visualizer plays in that place instead of the cover.
 */
class PlayerArtworkSlot {
    var coordinates: androidx.compose.ui.layout.LayoutCoordinates? = null

    /**
     * Measured when asked for. The player slides open on a layer, which moves the cover without
     * reporting a new position: a rectangle kept from then stays where the cover was mid-slide.
     */
    val bounds: Rect? get() = coordinates?.takeIf { it.isAttached }?.boundsInRoot()
    var coverVisual by mutableStateOf(false)
}

val LocalPlayerArtworkSlot = compositionLocalOf<PlayerArtworkSlot?> { null }

/**
 * True while the visual plays in the cover's place. A layout whose visual fades at its edges hides
 * its cover meanwhile: otherwise the cover shows through wherever the visual fades out.
 */
@Composable
fun coverReplacedByVisual(): Boolean = LocalPlayerArtworkSlot.current?.coverVisual == true

/**
 * Put inside the box that holds the current page's cover, above the cover image. Draws nothing and
 * takes no touches unless the visualizer is set to play in the cover; then the visual sits exactly
 * over the cover. Swipes still reach the artwork pager, which is an ancestor of this.
 */
@Composable
fun PlayerCoverVisual(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    aboveContent: Boolean = true,
    /** The cover's shape (rounded corners, faded edges), so the visual takes it too. */
    edges: io.github.anshuly315.gunjan.expect.ui.VisualizerEdges? = null,
) {
    val slot = LocalPlayerArtworkSlot.current ?: return
    Box(
        modifier =
            modifier.onGloballyPositioned { coordinates ->
                if (enabled) slot.coordinates = coordinates
            },
    ) {
        if (enabled && slot.coverVisual) VisualizerSurface(Modifier.fillMaxSize(), aboveContent = aboveContent, edges = edges)
    }
}

/**
 * Around the whole player page: provides the cover slot and runs the visualizer's in-player modes,
 * after Poweramp's "Visualization on player screen":
 * - In cover: the visual plays where the cover is.
 * - Faded controls: the visual fills the page behind the player, which fades to the chosen opacity
 *   after a few seconds without a touch; while faded, the first touch only brings the player back.
 * Both run only while music plays and the player is fully open, so nothing draws behind the mini player.
 */
@Composable
fun PlayerVisualizerHost(
    isPlaying: Boolean,
    content: @Composable () -> Unit,
) {
    val slot = remember { PlayerArtworkSlot() }
    val panel = LocalPlayerPanel.current
    val fullyOpen by remember(panel) {
        derivedStateOf { panel == null || (panel.openFraction() >= 1f && !panel.holding) }
    }
    val mode = VisualizerLauncher.mode.value
    val running = visualizerSupported && isPlaying && fullyOpen
    val faded = running && mode == VisualizerMode.FADED
    val inCover = running && mode == VisualizerMode.IN_COVER
    SideEffect { slot.coverVisual = inCover }

    val fade = rememberVisualizerFadeSettings()
    var bright by remember { mutableStateOf(true) }
    var touches by remember { mutableIntStateOf(0) }
    LaunchedEffect(faded, bright, touches, fade.uiTimeoutMs) {
        if (!faded) {
            bright = true
        } else if (bright) {
            delay(fade.uiTimeoutMs)
            bright = false
        }
    }
    val playerAlpha by animateFloatAsState(
        targetValue = if (faded && !bright) fade.fadedAlpha else 1f,
        animationSpec = tween(if (bright) 200 else 900),
        label = "playerFade",
    )
    val wake =
        if (!faded) {
            Modifier
        } else {
            Modifier.pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    if (bright) {
                        touches++
                        return@awaitEachGesture
                    }
                    // Faded: this touch only brings the player back (Poweramp's "Ignore touch").
                    bright = true
                    do {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        event.changes.forEach { it.consume() }
                    } while (event.changes.any { it.pressed })
                }
            }
        }
    CompositionLocalProvider(LocalPlayerArtworkSlot provides slot) {
        Box(modifier = wake) {
            if (faded) VisualizerSurface(Modifier.matchParentSize())
            Box(modifier = Modifier.graphicsLayer { alpha = playerAlpha }) { content() }
        }
    }
}

/**
 * Visualizer modes for a tap, Poweramp's way: Off, In cover, Faded controls, Full screen, Off...
 * A long press opens the options. The new mode's name shows above the button for a moment.
 */
fun visualizerTap(onShown: (String) -> Unit) {
    cycleVisualizerMode()
    onShown(VisualizerLauncher.mode.value.label)
}

fun visualizerLongPress() {
    VisualizerLauncher.options.value = true
}

/** The label that flashes above a visualizer button after a tap. */
@Composable
fun VisualizerModeToast(
    text: String?,
    onGone: () -> Unit,
) {
    if (text == null) return
    LaunchedEffect(text) {
        delay(1300)
        onGone()
    }
    Popup(alignment = Alignment.TopCenter, offset = IntOffset(0, -120)) {
        Text(
            text = "Visualizer: $text",
            style = typo().labelLarge,
            color = Color.White,
            modifier =
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.75f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

/** A round 40dp player button: tap cycles the visualizer mode, long press opens its options. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlayerVisualizerButton(
    tint: Color,
    activeTint: Color = tint,
    modifier: Modifier = Modifier,
) {
    if (!visualizerSupported) return
    var toast by remember { mutableStateOf<String?>(null) }
    val on = VisualizerLauncher.mode.value != VisualizerMode.OFF
    Box(
        modifier =
            modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (on) tint.copy(alpha = 0.16f) else Color.Transparent)
                .combinedClickable(
                    onClickLabel = "Change visualizer mode",
                    onLongClickLabel = "Visualizer options",
                    onLongClick = { visualizerLongPress() },
                    onClick = { visualizerTap { toast = it } },
                ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = SimpIcons.GraphicEq,
            contentDescription = "Visualizer: ${VisualizerLauncher.mode.value.label}",
            tint = if (on) activeTint else tint,
            modifier = Modifier.size(24.dp),
        )
        VisualizerModeToast(toast) { toast = null }
    }
}
