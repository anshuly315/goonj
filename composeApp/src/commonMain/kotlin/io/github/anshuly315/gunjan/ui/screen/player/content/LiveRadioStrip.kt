package io.github.anshuly315.gunjan.ui.screen.player.content

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.maxrave.domain.data.radio.RadioStreams
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/** True while a live radio station (not a phone file or podcast) is the current item: it has no length to seek in. */
internal fun NowPlayingContentState.isLiveStation(): Boolean = RadioStreams.isStation(videoId)

/**
 * What a live station shows where a song has its seek bar: a pulsing LIVE (or CONNECTING) tag
 * and a row of bars that dance while the stream plays and settle to a thin line when it is
 * paused or buffering. There is nothing to scrub, so nothing here takes touches.
 */
@Composable
internal fun LiveRadioStrip(
    state: NowPlayingContentState,
    barColor: Color,
    labelColor: Color,
    modifier: Modifier = Modifier,
) {
    val playing = state.controllerState.isPlaying
    // The player keeps saying "playing" while it reconnects a dropped station (so the lock screen
    // does not flicker); a position that has not moved for 4 s is how that shows here.
    val latestPosition by rememberUpdatedState(state.timelineState.current)
    var stalled by remember { mutableStateOf(false) }
    LaunchedEffect(playing) {
        stalled = false
        if (!playing) return@LaunchedEffect
        var last = latestPosition
        var stillSeconds = 0
        while (true) {
            delay(1_000)
            val now = latestPosition
            if (now == last) stillSeconds++ else { stillSeconds = 0; last = now }
            stalled = stillSeconds >= 4
        }
    }
    val connecting = state.timelineState.loading || stalled
    val transition = rememberInfiniteTransition(label = "liveRadioStrip")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "liveRadioPhase",
    )
    val pulse by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "liveRadioPulse",
    )
    val energy by animateFloatAsState(
        targetValue = if (playing && !connecting) 1f else 0f,
        animationSpec = tween(400),
        label = "liveRadioEnergy",
    )
    val dotColor = if (connecting) Color(0xFFFFB74D) else Color(0xFFFF4D4D)
    Row(
        modifier = modifier.fillMaxWidth().height(40.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(8.dp)) {
                drawCircle(dotColor.copy(alpha = if (playing || connecting) pulse else 0.5f))
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (stalled) "RECONNECTING" else if (connecting) "CONNECTING" else if (playing) "LIVE" else "PAUSED",
                style = io.github.anshuly315.gunjan.ui.theme.typo().labelMedium,
                color = labelColor,
            )
        }
        Canvas(Modifier.weight(1f).height(32.dp)) {
            val count = 36
            val gap = 3.dp.toPx()
            val barW = ((size.width - gap * (count - 1)) / count).coerceAtLeast(1f)
            for (i in 0 until count) {
                val wave = abs(sin(phase * (1 + (i % 3)) + i * 0.7f))
                val envelope = 0.55f + 0.45f * sin(i * 0.35f + phase * 0.5f)
                val h = (size.height * (0.12f + 0.88f * wave * envelope * energy)).coerceAtLeast(3.dp.toPx())
                drawRoundRect(
                    color = barColor.copy(alpha = if (energy > 0.01f) 0.9f else 0.45f),
                    topLeft = Offset(i * (barW + gap), (size.height - h) / 2f),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                )
            }
        }
    }
}
