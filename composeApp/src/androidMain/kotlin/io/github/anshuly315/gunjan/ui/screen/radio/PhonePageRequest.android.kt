package io.github.anshuly315.gunjan.ui.screen.radio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import io.github.anshuly315.gunjan.radio.local.LocalMusic
import io.github.anshuly315.gunjan.radio.local.splitArtists
import io.github.anshuly315.gunjan.radio.ui.LocalNav
import io.github.anshuly315.gunjan.radio.ui.LocalNavTarget

@Composable
actual fun rememberPhonePageRequest(): suspend (trackId: String, artist: Boolean) -> Boolean {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        { trackId, artist ->
            val song = LocalMusic.scan(context).firstOrNull { it.trackId == trackId }
            if (song != null) {
                LocalNav.request.value =
                    if (artist) LocalNavTarget.Artist(splitArtists(song.artist).first()) else LocalNavTarget.Album(song.albumId)
            }
            song != null
        }
    }
}
