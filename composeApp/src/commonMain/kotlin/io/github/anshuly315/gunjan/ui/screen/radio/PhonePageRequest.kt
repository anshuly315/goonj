package io.github.anshuly315.gunjan.ui.screen.radio

import androidx.compose.runtime.Composable

/**
 * Asks My Music to open a phone song's artist page (`artist` true) or album page the next time it
 * shows. Answers false when the song is no longer on the phone, and nothing is asked for then.
 */
@Composable
expect fun rememberPhonePageRequest(): suspend (trackId: String, artist: Boolean) -> Boolean
