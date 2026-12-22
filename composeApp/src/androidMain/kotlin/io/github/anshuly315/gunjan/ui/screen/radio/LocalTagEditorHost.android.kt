package io.github.anshuly315.gunjan.ui.screen.radio

import androidx.compose.runtime.Composable

@Composable
actual fun LocalTagEditorHost(trackId: String, chooseCover: Boolean, onDismiss: () -> Unit) {
    val handler = org.koin.compose.koinInject<com.maxrave.domain.mediaservice.handler.MediaPlayerHandler>()
    ProvideRadioTheme {
        io.github.anshuly315.gunjan.radio.ui.LocalTagEditorDialog(trackId, onSaved = { handler.refreshPhoneSong(trackId, it) }, chooseCover = chooseCover, onDismiss = onDismiss)
    }
}
