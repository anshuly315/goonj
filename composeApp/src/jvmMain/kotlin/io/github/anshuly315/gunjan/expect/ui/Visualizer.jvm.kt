package io.github.anshuly315.gunjan.expect.ui

import androidx.compose.runtime.Composable

internal actual val visualizerSupported: Boolean = false

@Composable
internal actual fun VisualizerOverlay(onClose: () -> Unit) {
    onClose()
}
