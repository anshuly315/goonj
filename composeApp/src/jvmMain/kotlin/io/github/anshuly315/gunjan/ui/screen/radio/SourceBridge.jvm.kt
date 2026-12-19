package io.github.anshuly315.gunjan.ui.screen.radio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
actual fun rememberSourceFavourite(mediaId: String?): SourceFavourite? = null

@Composable
actual fun StationMenuHost(
    mediaId: String,
    onDismiss: () -> Unit,
    playerRows: List<LocalMenuRow>,
) {
    LaunchedEffect(Unit) { onDismiss() }
}
