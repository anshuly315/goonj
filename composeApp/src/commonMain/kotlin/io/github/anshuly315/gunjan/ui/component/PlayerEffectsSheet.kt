package io.github.anshuly315.gunjan.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maxrave.domain.manager.DataStoreManager
import io.github.anshuly315.gunjan.ui.icon.ArrowForwardIos
import io.github.anshuly315.gunjan.ui.icon.SimpIcons
import io.github.anshuly315.gunjan.ui.icon.Tune
import io.github.anshuly315.gunjan.ui.screen.home.EqualizerSection
import io.github.anshuly315.gunjan.ui.screen.player.content.applemusic.displayName
import io.github.anshuly315.gunjan.viewModel.SettingsViewModel
import org.koin.compose.viewmodel.koinViewModel

/**
 * Equalizer & effects, over the player (brief Part 4: "audio effects access" from Now Playing).
 *
 * The same switch and curve Settings shows, so there is one equalizer, not two. People adjust it
 * while listening, so it opens over the music instead of sending them away from it. Delay, reverb
 * and tone stay in Settings, one tap away under [onMoreEffects].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerEffectsSheet(
    onDismiss: () -> Unit,
    onMoreEffects: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    // Loads the switch and type from storage; the curve block below does the same, but only while shown.
    LaunchedEffect(Unit) { viewModel.getEqualizer() }
    val enabled by viewModel.equalizerEnabled.collectAsStateWithLifecycle()
    val type by viewModel.equalizerType.collectAsStateWithLifecycle()
    val systemEq = type == DataStoreManager.EQUALIZER_TYPE_SYSTEM
    val colors = rememberSurfaceDarkColors()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.container,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(SimpIcons.Tune, null, tint = colors.content, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Text("Equalizer & effects", color = colors.content, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            if (systemEq) {
                // The phone's own equalizer is in charge; this one would stack on top of it.
                Text(
                    "Goonj is set to use your phone's equalizer. Switch to the built-in one in Settings to shape the sound here.",
                    color = colors.subtitle,
                    fontSize = 15.sp,
                )
            } else {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Switch) { viewModel.setEqualizerEnabled(!enabled) }
                        .semantics { contentDescription = "Equalizer" }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Equalizer", color = colors.content, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (enabled) "On" else "Off", color = colors.subtitle, fontSize = 14.sp)
                    }
                    Switch(checked = enabled, onCheckedChange = { viewModel.setEqualizerEnabled(it) })
                }
                AnimatedVisibility(visible = enabled) {
                    Column {
                        Spacer(Modifier.height(8.dp))
                        EqualizerSection(viewModel = viewModel)
                    }
                }
                PerOutputRow(contentColor = colors.content, subtitleColor = colors.subtitle)
            }
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { onMoreEffects() }
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("More effects", color = colors.content, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text("Delay, reverb, tone and balance in Settings", color = colors.subtitle, fontSize = 14.sp)
                }
                Icon(SimpIcons.ArrowForwardIos, null, tint = colors.subtitle, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/**
 * "Remember for each output" (PerOutputEqualizer in core/data does the switching). Shows which
 * output the equalizer is saved for, the way Poweramp labels its assigned device.
 */
@Composable
internal fun PerOutputRow(
    contentColor: androidx.compose.ui.graphics.Color,
    subtitleColor: androidx.compose.ui.graphics.Color,
) {
    val dataStore = org.koin.compose.koinInject<DataStoreManager>()
    val player = org.koin.compose.koinInject<com.maxrave.domain.mediaservice.handler.MediaPlayerHandler>().player
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val on by dataStore.getString(DataStoreManager.EQ_PER_OUTPUT).collectAsStateWithLifecycle(null)
    val outputs by player.audioOutputs.collectAsStateWithLifecycle()
    val active = outputs.firstOrNull { it.isActive }
    val remembering = on == DataStoreManager.TRUE
    // The built-in speaker reports the phone's model as its name.
    val activeName =
        active?.let {
            if (it.kind == com.maxrave.domain.data.player.AudioOutputKind.DEVICE_SPEAKER) "Phone speaker" else it.displayName()
        }
    fun set(value: Boolean) {
        scope.launch { dataStore.putString(DataStoreManager.EQ_PER_OUTPUT, if (value) DataStoreManager.TRUE else DataStoreManager.FALSE) }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch) { set(!remembering) }
            .semantics { contentDescription = "Remember for each output" }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("Remember for each output", color = contentColor, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(
                if (remembering && activeName != null) {
                    "Saved for $activeName"
                } else {
                    "The speaker, headphones and each Bluetooth device keep their own settings"
                },
                color = subtitleColor,
                fontSize = 14.sp,
            )
        }
        Switch(checked = remembering, onCheckedChange = { set(it) })
    }
}
