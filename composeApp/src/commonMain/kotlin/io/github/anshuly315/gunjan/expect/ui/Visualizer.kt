package io.github.anshuly315.gunjan.expect.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf

/** Whether this platform has the MilkDrop visualiser (Android only, for now). */
internal expect val visualizerSupported: Boolean

/** Full-screen visualiser over everything else; [onClose] when the user leaves it. */
@Composable
internal expect fun VisualizerOverlay(onClose: () -> Unit)

/** Opened from the player's menu, shown by App at the root so it outlives the menu sheet. */
internal object VisualizerLauncher {
    val open = mutableStateOf(false)
}
