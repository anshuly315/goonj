package io.github.anshuly315.gunjan.ui.screen.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import io.github.anshuly315.gunjan.expect.ui.cycleVisualizerMode
import io.github.anshuly315.gunjan.ui.icon.GraphicEq
import kotlin.math.abs
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.maxrave.domain.manager.DataStoreManager
import io.github.anshuly315.gunjan.ui.component.SettingItem
import io.github.anshuly315.gunjan.ui.icon.FastForward
import io.github.anshuly315.gunjan.ui.icon.FastRewind
import io.github.anshuly315.gunjan.ui.icon.Favorite
import io.github.anshuly315.gunjan.ui.icon.Lyrics
import io.github.anshuly315.gunjan.ui.icon.MoreVert
import io.github.anshuly315.gunjan.ui.icon.PlayArrow
import io.github.anshuly315.gunjan.ui.icon.QueueMusic
import io.github.anshuly315.gunjan.ui.icon.Repeat
import io.github.anshuly315.gunjan.ui.icon.Shuffle
import io.github.anshuly315.gunjan.ui.icon.SimpIcons
import io.github.anshuly315.gunjan.ui.icon.SkipNext
import io.github.anshuly315.gunjan.ui.icon.SkipPrevious
import io.github.anshuly315.gunjan.ui.screen.player.content.NowPlayingContentActions
import io.github.anshuly315.gunjan.ui.theme.typo
import io.github.anshuly315.gunjan.viewModel.UIEvent
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/**
 * What a gesture on the open player does, after Poweramp's configurable player gestures. Swipes
 * left and right already change track (the artwork pager) and a swipe down closes the player, so
 * the free gestures are a double tap and a long press on the artwork and page.
 */
enum class PlayerGestureAction(
    val key: String,
    val label: String,
) {
    NONE("none", "Nothing"),
    PLAY_PAUSE("play_pause", "Play / pause"),
    NEXT("next", "Next song"),
    PREVIOUS("previous", "Previous song"),
    FORWARD("forward", "Skip forward"),
    BACKWARD("backward", "Skip back"),
    LIKE("like", "Like / unlike"),
    QUEUE("queue", "Open queue"),
    LYRICS("lyrics", "Full-screen lyrics"),
    SHUFFLE("shuffle", "Shuffle on / off"),
    REPEAT("repeat", "Change repeat"),
    MORE("more", "Song menu"),
    COVER("cover", "Cover menu"),
    NEXT_ALBUM("next_album", "Next album in the queue"),
    PREVIOUS_ALBUM("previous_album", "Previous album in the queue"),
    VISUALIZER("visualizer", "Visualizer on / off"),
    ;

    companion object {
        fun from(key: String?, fallback: PlayerGestureAction) = entries.firstOrNull { it.key == key } ?: fallback
    }
}

enum class PlayerGesture(
    val key: String,
    val title: String,
    val default: PlayerGestureAction,
) {
    DOUBLE_TAP("gesture_double_tap", "Double tap", PlayerGestureAction.PLAY_PAUSE),
    LONG_PRESS("gesture_long_press", "Long press", PlayerGestureAction.COVER),
    SWIPE_UP("gesture_swipe_up_cover", "Swipe up on the cover", PlayerGestureAction.QUEUE),
}

private fun PlayerGestureAction.icon(): ImageVector? =
    when (this) {
        PlayerGestureAction.NONE, PlayerGestureAction.COVER -> null
        PlayerGestureAction.PLAY_PAUSE -> SimpIcons.PlayArrow
        PlayerGestureAction.NEXT -> SimpIcons.SkipNext
        PlayerGestureAction.PREVIOUS -> SimpIcons.SkipPrevious
        PlayerGestureAction.FORWARD -> SimpIcons.FastForward
        PlayerGestureAction.BACKWARD -> SimpIcons.FastRewind
        PlayerGestureAction.LIKE -> SimpIcons.Favorite
        PlayerGestureAction.QUEUE -> SimpIcons.QueueMusic
        PlayerGestureAction.LYRICS -> SimpIcons.Lyrics
        PlayerGestureAction.SHUFFLE -> SimpIcons.Shuffle
        PlayerGestureAction.REPEAT -> SimpIcons.Repeat
        PlayerGestureAction.MORE -> SimpIcons.MoreVert
        PlayerGestureAction.NEXT_ALBUM -> SimpIcons.SkipNext
        PlayerGestureAction.PREVIOUS_ALBUM -> SimpIcons.SkipPrevious
        PlayerGestureAction.VISUALIZER -> SimpIcons.GraphicEq
    }

/**
 * Wraps the player page. A double tap or long press that no button inside took runs the chosen
 * action and flashes its icon in the middle of the screen, so the user sees what happened.
 * Buttons, sliders and the artwork pager consume their own touches first, so they are unaffected.
 */
@Composable
fun PlayerGestureLayer(
    actions: NowPlayingContentActions,
    onAlbumStep: (forward: Boolean) -> Unit = {},
    dataStore: DataStoreManager = koinInject(),
    content: @Composable () -> Unit,
) {
    val doubleTap by remember(dataStore) {
        dataStore.getString(PlayerGesture.DOUBLE_TAP.key).map { PlayerGestureAction.from(it, PlayerGesture.DOUBLE_TAP.default) }
    }.collectAsState(PlayerGesture.DOUBLE_TAP.default)
    val longPress by remember(dataStore) {
        dataStore.getString(PlayerGesture.LONG_PRESS.key).map { PlayerGestureAction.from(it, PlayerGesture.LONG_PRESS.default) }
    }.collectAsState(PlayerGesture.LONG_PRESS.default)
    val swipeUp by remember(dataStore) {
        dataStore.getString(PlayerGesture.SWIPE_UP.key).map { PlayerGestureAction.from(it, PlayerGesture.SWIPE_UP.default) }
    }.collectAsState(PlayerGesture.SWIPE_UP.default)
    val currentActions by rememberUpdatedState(actions)
    val albumStep by rememberUpdatedState(onAlbumStep)
    val slot = LocalPlayerArtworkSlot.current
    var layerCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val flash = remember { Animatable(0f) }
    var flashIcon by remember { mutableStateOf<ImageVector?>(null) }

    fun run(action: PlayerGestureAction) {
        val a = currentActions
        when (action) {
            PlayerGestureAction.NONE -> return
            PlayerGestureAction.PLAY_PAUSE -> a.onUIEvent(UIEvent.PlayPause)
            PlayerGestureAction.NEXT -> a.onUIEvent(UIEvent.Next)
            PlayerGestureAction.PREVIOUS -> a.onUIEvent(UIEvent.SkipToPrevious)
            PlayerGestureAction.FORWARD -> a.onUIEvent(UIEvent.Forward)
            PlayerGestureAction.BACKWARD -> a.onUIEvent(UIEvent.Backward)
            PlayerGestureAction.LIKE -> a.onUIEvent(UIEvent.ToggleLike)
            PlayerGestureAction.QUEUE -> a.onShowQueue()
            PlayerGestureAction.LYRICS -> a.onShowFullscreenLyrics()
            PlayerGestureAction.SHUFFLE -> a.onUIEvent(UIEvent.Shuffle)
            PlayerGestureAction.REPEAT -> a.onUIEvent(UIEvent.Repeat)
            PlayerGestureAction.MORE -> a.onShowMoreSheet()
            PlayerGestureAction.COVER -> a.onShowCoverMenu()
            PlayerGestureAction.NEXT_ALBUM -> albumStep(true)
            PlayerGestureAction.PREVIOUS_ALBUM -> albumStep(false)
            PlayerGestureAction.VISUALIZER -> cycleVisualizerMode()
        }
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        flashIcon = action.icon()
        scope.launch {
            flash.snapTo(1f)
            flash.animateTo(0f, tween(650))
        }
    }

    // The cover menu belongs to the cover: holding the empty page around it opens nothing.
    fun onCover(at: androidx.compose.ui.geometry.Offset): Boolean {
        val cover = slot?.bounds ?: return true
        val point = layerCoordinates?.takeIf { it.isAttached }?.localToRoot(at) ?: return true
        return cover.contains(point)
    }

    val gestureModifier =
        if (doubleTap == PlayerGestureAction.NONE && longPress == PlayerGestureAction.NONE) {
            Modifier
        } else {
            Modifier.pointerInput(doubleTap, longPress) {
                detectTapGestures(
                    onDoubleTap = if (doubleTap != PlayerGestureAction.NONE) ({ run(doubleTap) }) else null,
                    onLongPress = if (longPress != PlayerGestureAction.NONE) ({ at -> if (longPress != PlayerGestureAction.COVER || onCover(at)) run(longPress) }) else null,
                )
            }
        }
    // Swipe up on the cover. Watched on the Main pass, after everything inside: if the page scrolled
    // or the pager moved, they consumed the movement and this stays out of it.
    val swipeModifier =
        if (swipeUp == PlayerGestureAction.NONE || slot == null) {
            Modifier
        } else {
            Modifier.pointerInput(swipeUp) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val origin = layerCoordinates?.takeIf { it.isAttached }?.localToRoot(down.position)
                    val cover = slot.bounds
                    if (origin == null || cover == null || !cover.contains(origin)) return@awaitEachGesture
                    var dx = 0f
                    var dy = 0f
                    var taken = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (change.isConsumed) taken = true
                        if (!change.pressed) break
                        val delta = change.positionChange()
                        dx += delta.x
                        dy += delta.y
                    }
                    val enough = SWIPE_UP_DISTANCE.toPx()
                    if (!taken && dy < -enough && abs(dy) > 2f * abs(dx)) run(swipeUp)
                }
            }
        }
    Box(
        modifier =
            gestureModifier
                .then(swipeModifier)
                .onGloballyPositioned { layerCoordinates = it },
    ) {
        content()
        val icon = flashIcon
        if (icon != null) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.Center)
                        .graphicsLayer {
                            alpha = flash.value
                            val s = 0.8f + 0.3f * (1f - flash.value)
                            scaleX = s
                            scaleY = s
                        }.size(88.dp)
                        .background(Color.Black.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(44.dp))
            }
        }
    }
}

/** How far a finger must travel up the cover to count as a swipe. */
private val SWIPE_UP_DISTANCE = 72.dp

/** The Settings rows: one per gesture, each opening a pick-one list of actions. */
@Composable
fun PlayerGestureSettings(dataStore: DataStoreManager = koinInject()) {
    val scope = rememberCoroutineScope()
    PlayerGesture.entries.forEach { gesture ->
        val current by remember(dataStore, gesture) {
            dataStore.getString(gesture.key).map { PlayerGestureAction.from(it, gesture.default) }
        }.collectAsState(gesture.default)
        var open by remember { mutableStateOf(false) }
        SettingItem(
            title = "${gesture.title} on the player",
            subtitle = current.label,
            smallSubtitle = true,
            onClick = { open = true },
        )
        if (open) {
            AlertDialog(
                onDismissRequest = { open = false },
                title = { Text("${gesture.title} on the player") },
                text = {
                    Column {
                        PlayerGestureAction.entries.forEach { action ->
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            scope.launch { dataStore.putString(gesture.key, action.key) }
                                            open = false
                                        }.padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(selected = action == current, onClick = null)
                                Text(
                                    action.label,
                                    style = typo().bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(start = 12.dp),
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { open = false }) { Text("Close", color = LocalContentColor.current) }
                },
            )
        }
    }
}

/** How often a held Next / Previous steps through the song (each step is the player's 5 s). */
private const val HOLD_SEEK_STEP_MS = 250L

/**
 * Poweramp's hold on Next / Previous: past the long-press timeout the song scans forward (or
 * back) one step every [HOLD_SEEK_STEP_MS] until the finger lifts. From then on the touch is
 * consumed, so the button's own tap, which would change track, is cancelled; a quick tap still
 * changes track as before. Put it ahead of the button's clickable in the modifier chain.
 */
@Composable
fun Modifier.holdToSeek(
    forward: Boolean,
    onUIEvent: (UIEvent) -> Unit,
): Modifier {
    val send by rememberUpdatedState(onUIEvent)
    val haptics = LocalHapticFeedback.current
    return pointerInput(forward) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val liftedEarly =
                withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                    var up = false
                    while (!up) {
                        up = awaitPointerEvent(PointerEventPass.Initial).changes.none { it.pressed }
                    }
                    true
                } ?: false
            if (liftedEarly) return@awaitEachGesture
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            while (true) {
                send(if (forward) UIEvent.Forward else UIEvent.Backward)
                val lifted =
                    withTimeoutOrNull(HOLD_SEEK_STEP_MS) {
                        var up = false
                        while (!up) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            event.changes.forEach { it.consume() }
                            up = event.changes.none { it.pressed }
                        }
                        true
                    } ?: false
                if (lifted) break
            }
        }
    }
}

/** Poweramp's long press on the elapsed time: back to 0:00 of the same song. */
@Composable
fun Modifier.restartOnLongPress(onUIEvent: (UIEvent) -> Unit): Modifier {
    val send by rememberUpdatedState(onUIEvent)
    val haptics = LocalHapticFeedback.current
    return pointerInput(Unit) {
        detectTapGestures(
            onLongPress = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                send(UIEvent.UpdateProgress(0f))
            },
        )
    }
}
