package io.github.anshuly315.gunjan.ui.screen.radio

import androidx.compose.runtime.Composable

/** Desktop has no Local tab. */
@Composable
actual fun rememberPhonePageRequest(): suspend (trackId: String, artist: Boolean) -> Boolean = { _, _ -> false }
