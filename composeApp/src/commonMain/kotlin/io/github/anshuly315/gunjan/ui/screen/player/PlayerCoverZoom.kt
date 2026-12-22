package io.github.anshuly315.gunjan.ui.screen.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/** Settings → Now Playing → "Cover zooms with play", stored as "true"/"false" (absent = on). */
const val PLAYER_COVER_ZOOM_KEY = "player_cover_zoom"

/** Whether the cover grows as a song plays; provided by the Now Playing shell. */
val LocalPlayerCoverZoom = compositionLocalOf { true }

/**
 * The cover eases up to [active] when the song starts and back down to [paused] when it stops. One
 * short spring each way, on the layer only: nothing is laid out again and nothing runs in between.
 */
@Composable
fun Modifier.coverPlayZoom(
    playing: Boolean,
    paused: Float = 0.92f,
    active: Float = 1f,
): Modifier {
    if (!LocalPlayerCoverZoom.current) return this
    val scale by animateFloatAsState(
        targetValue = if (playing) active else paused,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 220f),
        label = "coverPlayZoom",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
