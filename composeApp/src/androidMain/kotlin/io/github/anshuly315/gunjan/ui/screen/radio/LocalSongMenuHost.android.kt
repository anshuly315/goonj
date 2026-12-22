package io.github.anshuly315.gunjan.ui.screen.radio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import io.github.anshuly315.gunjan.radio.ui.LocalNowPlayingSheet
import io.github.anshuly315.gunjan.radio.ui.LocalSheetRow
import org.koin.compose.koinInject

@Composable
actual fun LocalSongMenuHost(
    trackId: String,
    onDismiss: () -> Unit,
    onGoToLocal: () -> Unit,
    onMissing: () -> Unit,
    playerRows: List<LocalMenuRow>,
) {
    val handler: MediaPlayerHandler = koinInject()
    val rows = remember(playerRows) { playerRows.map { LocalSheetRow(it.icon, it.text, it.hint, it.onClick) } }
    ProvideRadioTheme {
        LocalNowPlayingSheet(
            trackId = trackId,
            handler = handler,
            onDismiss = onDismiss,
            onGoToLocal = onGoToLocal,
            onMissing = onMissing,
            playerRows = rows,
        ) { menu, close ->
            PlayerSourceMenu(menu, close)
        }
    }
}
