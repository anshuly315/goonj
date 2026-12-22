package io.github.anshuly315.gunjan.expect.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier

/** Whether this platform has the MilkDrop visualiser (Android only, for now). */
internal expect val visualizerSupported: Boolean

/**
 * Where the visualiser plays while music plays, after Poweramp's player-screen visualisation:
 * nowhere, in the cover's place, behind the player with its controls faded, or full screen.
 */
enum class VisualizerMode(
    val label: String,
) {
    OFF("Off"),
    IN_COVER("In cover"),
    FADED("Faded controls"),
    FULL("Full screen"),
}

/** Opened from the player, shown by App at the root so it outlives the menu sheet. */
internal object VisualizerLauncher {
    /** The full-screen visualiser is showing. */
    val open = mutableStateOf(false)

    /** The player's visualiser mode; loaded and saved by the platform. */
    val mode = mutableStateOf(VisualizerMode.OFF)

    /** The options sheet (long press on the player's visualiser button) is showing. */
    val options = mutableStateOf(false)
}

/** The next mode in Poweramp's order, saved; Full screen opens the full-screen visualiser. */
internal expect fun cycleVisualizerMode()

/** Set and save [mode]; Full screen opens the full-screen visualiser. */
internal expect fun setVisualizerMode(mode: VisualizerMode)

/** Full-screen visualiser over everything else; [onClose] when the user leaves it. */
@Composable
internal expect fun VisualizerOverlay(onClose: () -> Unit)

/**
 * The shape of the cover the visual stands in for: rounded [cornerRadius], and the outer [sideFade]
 * of its width (each side), [topFade] and [bottomFade] of its height dissolving into the page
 * (fractions; [smooth] for a smoothstep ramp instead of a straight one; [topCurve] arches the top
 * one, starting that much of the height lower at the sides).
 */
data class VisualizerEdges(
    val cornerRadius: androidx.compose.ui.unit.Dp = androidx.compose.ui.unit.Dp(0f),
    val sideFade: Float = 0f,
    val topFade: Float = 0f,
    val bottomFade: Float = 0f,
    val smooth: Boolean = false,
    val topCurve: Float = 0f,
)

/** The visual alone, sized by [modifier]: the player puts it in the cover's place or behind itself. */
@Composable
internal expect fun VisualizerSurface(
    modifier: Modifier,
    aboveContent: Boolean = false,
    edges: VisualizerEdges? = null,
)

/** Mode, preset change, frame rate, faded-controls look and the preset list (with delete). */
@Composable
internal expect fun VisualizerOptionsSheet(onDismiss: () -> Unit)

/** How see-through the player is in Faded controls mode (0..1), and how long it stays bright after a touch. */
internal data class VisualizerFadeSettings(
    val fadedAlpha: Float,
    val uiTimeoutMs: Long,
)

@Composable
internal expect fun rememberVisualizerFadeSettings(): VisualizerFadeSettings
