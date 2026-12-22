package io.github.anshuly315.gunjan.expect.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

internal actual val visualizerSupported: Boolean = false

internal actual fun cycleVisualizerMode() = Unit

internal actual fun setVisualizerMode(mode: VisualizerMode) = Unit

@Composable
internal actual fun VisualizerOverlay(onClose: () -> Unit) {
    onClose()
}

@Composable
internal actual fun VisualizerSurface(
    modifier: Modifier,
    aboveContent: Boolean,
    edges: VisualizerEdges?,
) = Unit

@Composable
internal actual fun VisualizerOptionsSheet(onDismiss: () -> Unit) {
    onDismiss()
}

@Composable
internal actual fun rememberVisualizerFadeSettings() = VisualizerFadeSettings(fadedAlpha = 1f, uiTimeoutMs = 0L)
