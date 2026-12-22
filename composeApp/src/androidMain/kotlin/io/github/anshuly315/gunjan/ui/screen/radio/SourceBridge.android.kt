package io.github.anshuly315.gunjan.ui.screen.radio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.maxrave.domain.data.radio.RadioStreams
import io.github.anshuly315.gunjan.radio.data.RadioStore
import io.github.anshuly315.gunjan.radio.local.LocalLibrary
import io.github.anshuly315.gunjan.radio.ui.LocalSheetRow
import io.github.anshuly315.gunjan.radio.ui.StationNowPlayingSheet
import io.github.anshuly315.gunjan.radio.ui.stationFor

@Composable
actual fun rememberSourceFavourite(mediaId: String?): SourceFavourite? {
    val context = LocalContext.current
    return when {
        RadioStreams.isPhoneSong(mediaId) -> {
            val songId = mediaId!!.removePrefix(RadioStreams.PREFIX + "local-").toLongOrNull() ?: return null
            val library = remember { LocalLibrary.get(context) }
            val favs by library.favourites.collectAsState()
            SourceFavourite(songId in favs) { library.toggleFavourite(songId) }
        }
        RadioStreams.isStation(mediaId) -> {
            val store = remember { RadioStore(context) }
            val favs by store.favourites.collectAsState()
            val station = stationFor(mediaId, store) ?: return null
            SourceFavourite(favs.any { it.uuid == station.uuid }) { store.toggleFavourite(station) }
        }
        else -> null
    }
}

@Composable
actual fun StationMenuHost(
    mediaId: String,
    onDismiss: () -> Unit,
    playerRows: List<LocalMenuRow>,
) {
    val rows = remember(playerRows) { playerRows.map { LocalSheetRow(it.icon, it.text, it.hint, it.onClick) } }
    ProvideRadioTheme {
        StationNowPlayingSheet(mediaId = mediaId, onDismiss = onDismiss, playerRows = rows) { menu, close -> PlayerSourceMenu(menu, close) }
    }
}
