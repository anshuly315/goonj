package io.github.anshuly315.gunjan.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import io.github.anshuly315.gunjan.ui.icon.SimpIcons
import io.github.anshuly315.gunjan.ui.icon.Tune
import io.github.anshuly315.gunjan.ui.screen.home.EqualizerSection
import io.github.anshuly315.gunjan.ui.screen.player.content.applemusic.displayName
import io.github.anshuly315.gunjan.viewModel.SettingsViewModel
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import gunjan.composeapp.generated.resources.Res
import gunjan.composeapp.generated.resources.audio_delay
import gunjan.composeapp.generated.resources.audio_delay_description
import gunjan.composeapp.generated.resources.audio_eight_d
import gunjan.composeapp.generated.resources.audio_eight_d_description
import gunjan.composeapp.generated.resources.audio_reverb
import gunjan.composeapp.generated.resources.audio_reverb_description
import gunjan.composeapp.generated.resources.eight_d_unavailable
import gunjan.composeapp.generated.resources.equalizer
import gunjan.composeapp.generated.resources.equalizer_description
import gunjan.composeapp.generated.resources.equalizer_type
import gunjan.composeapp.generated.resources.equalizer_type_built_in
import gunjan.composeapp.generated.resources.equalizer_type_system
import gunjan.composeapp.generated.resources.not_available_while_casting
import gunjan.composeapp.generated.resources.open_system_equalizer
import gunjan.composeapp.generated.resources.use_your_system_equalizer
import io.github.anshuly315.gunjan.Platform
import io.github.anshuly315.gunjan.getPlatform
import io.github.anshuly315.gunjan.expect.ui.openEqResult
import io.github.anshuly315.gunjan.ui.screen.home.DelaySection
import io.github.anshuly315.gunjan.ui.screen.home.EightDSection
import io.github.anshuly315.gunjan.ui.screen.home.ReverbSection
import io.github.anshuly315.gunjan.ui.screen.home.SoundTuningSection
import org.jetbrains.compose.resources.stringResource

/**
 * Equalizer & effects: every setting that shapes the sound, for YouTube, radio and phone files
 * alike. Opened over the player, from Quick settings and from search ([SettingsSheets]); it is the
 * only place these live, so there is one equalizer and no second page to keep in step.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerEffectsSheet(
    onDismiss: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    LaunchedEffect(Unit) {
        viewModel.getEqualizer()
        viewModel.getAudioEffects()
    }
    val enabled by viewModel.equalizerEnabled.collectAsStateWithLifecycle()
    val type by viewModel.equalizerType.collectAsStateWithLifecycle()
    val delayOn by viewModel.delayEnabled.collectAsStateWithLifecycle()
    val reverbOn by viewModel.reverbEnabled.collectAsStateWithLifecycle()
    val eightDOn by viewModel.eightDEnabled.collectAsStateWithLifecycle()
    val eightDAvailable by viewModel.eightDAvailable.collectAsStateWithLifecycle()
    val castState by viewModel.castState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val android = getPlatform() == Platform.Android
    val systemEq = android && type == DataStoreManager.EQUALIZER_TYPE_SYSTEM
    val systemEqLauncher = openEqResult(viewModel.getAudioSessionId())
    val onSurface = MaterialTheme.colorScheme.onSurface
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(SimpIcons.Tune, null, tint = onSurface, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Text("Equalizer & effects", color = onSurface, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            ThemeCard {
                if (!systemEq) {
                    SettingItem(
                        title = stringResource(Res.string.equalizer),
                        subtitle = stringResource(Res.string.equalizer_description),
                        smallSubtitle = true,
                        switch = (enabled to { viewModel.setEqualizerEnabled(it) }),
                    )
                    // The bands outlive the switch, so turning it back on returns to the same curve.
                    AnimatedVisibility(visible = enabled) { EqualizerSection(viewModel = viewModel) }
                    Column(Modifier.padding(horizontal = 16.dp)) { PerOutputRow(contentColor = onSurface, subtitleColor = muted) }
                }
                if (android) {
                    // Two equalizers on one song would stack, so only one is ever in charge.
                    ThemeChoice(
                        title = stringResource(Res.string.equalizer_type),
                        options =
                            listOf(
                                DataStoreManager.EQUALIZER_TYPE_BUILT_IN to stringResource(Res.string.equalizer_type_built_in),
                                DataStoreManager.EQUALIZER_TYPE_SYSTEM to stringResource(Res.string.equalizer_type_system),
                            ),
                        current = type,
                        onPick = viewModel::setEqualizerType,
                    )
                }
                if (systemEq) {
                    SettingItem(
                        title = stringResource(Res.string.open_system_equalizer),
                        subtitle =
                            stringResource(
                                if (castState.isRemote) Res.string.not_available_while_casting else Res.string.use_your_system_equalizer,
                            ),
                        smallSubtitle = true,
                        isEnable = !castState.isRemote,
                        onClick = { scope.launch { systemEqLauncher.launch() } },
                    )
                }
            }
            // Android only: the desktop player ignores these, so a switch there would do nothing.
            if (android) {
                ThemeCard {
                    var toneOpen by rememberSaveable { mutableStateOf(false) }
                    SettingItem(
                        title = "Tone & stereo",
                        subtitle = "Bass, treble, balance, stereo width or mono, limiter",
                        smallSubtitle = true,
                        onClick = { toneOpen = !toneOpen },
                    )
                    AnimatedVisibility(visible = toneOpen) { SoundTuningSection() }
                }
            }
            ThemeCard {
                SettingItem(
                    title = stringResource(Res.string.audio_delay),
                    subtitle = stringResource(Res.string.audio_delay_description),
                    smallSubtitle = true,
                    switch = (delayOn to { viewModel.setDelayEnabled(it) }),
                )
                AnimatedVisibility(visible = delayOn) { DelaySection(viewModel) }
                SettingItem(
                    title = stringResource(Res.string.audio_reverb),
                    subtitle = stringResource(Res.string.audio_reverb_description),
                    smallSubtitle = true,
                    switch = (reverbOn to { viewModel.setReverbEnabled(it) }),
                )
                AnimatedVisibility(visible = reverbOn) { ReverbSection(viewModel) }
                SettingItem(
                    title = stringResource(Res.string.audio_eight_d),
                    subtitle =
                        when {
                            castState.isRemote -> stringResource(Res.string.not_available_while_casting)
                            !eightDAvailable -> stringResource(Res.string.eight_d_unavailable)
                            else -> stringResource(Res.string.audio_eight_d_description)
                        },
                    smallSubtitle = true,
                    switch = (eightDOn to viewModel::setEightDEnabled),
                    // A saved on-state may still be switched off when the native filter is absent.
                    isEnable = !castState.isRemote && (eightDAvailable || eightDOn),
                )
                AnimatedVisibility(visible = eightDOn && eightDAvailable && !castState.isRemote) { EightDSection(viewModel) }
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
