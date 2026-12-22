package io.github.anshuly315.gunjan.ui.screen.radio

import androidx.compose.runtime.Composable

@Composable
actual fun LocalTagEditorHost(trackId: String, onDismiss: () -> Unit) {
    val handler = org.koin.compose.koinInject<com.maxrave.domain.mediaservice.handler.MediaPlayerHandler>()
    io.github.anshuly315.gunjan.radio.ui.LocalTagEditorDialog(trackId, onSaved = { handler.refreshPhoneSong(trackId, it) }, onDismiss = onDismiss)
}
