package io.github.anshuly315.gunjan.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.maxrave.domain.data.player.SoundTuning
import com.maxrave.domain.manager.DataStoreManager
import io.github.anshuly315.gunjan.extension.LeftToRight
import io.github.anshuly315.gunjan.ui.theme.typo
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Poweramp's Tone / Balance / Stereo panel: bass and treble shelves, left-right balance, stereo
 * width down to mono, and a limiter. One stored value ([SoundTuning.KEY]); every slider writes on
 * release, like the equalizer's preamp, and shows the value under the finger while it moves.
 */
@Composable
fun SoundTuningSection(dataStore: DataStoreManager = koinInject()) {
    val stored by remember(dataStore) {
        dataStore.getString(SoundTuning.KEY).map { SoundTuning.decode(it) }
    }.collectAsState(SoundTuning.NEUTRAL)
    var draft by remember { mutableStateOf<SoundTuning?>(null) }
    LaunchedEffect(stored) { draft = null }
    val scope = rememberCoroutineScope()
    val shown = draft ?: stored

    fun commit(next: SoundTuning) {
        val value = next.normalized()
        draft = value
        scope.launch { dataStore.putString(SoundTuning.KEY, value.encode()) }
    }

    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        shape = io.github.anshuly315.gunjan.ui.theme.appRounded(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            ToneSlider(
                label = "Bass",
                value = shown.bassDb,
                range = -SoundTuning.TONE_RANGE_DB..SoundTuning.TONE_RANGE_DB,
                steps = (SoundTuning.TONE_RANGE_DB * 2).toInt() - 1,
                readout = { db(it) },
                onChange = { draft = shown.copy(bassDb = it.roundToInt().toFloat()) },
                onDone = { draft?.let(::commit) },
            )
            ToneSlider(
                label = "Treble",
                value = shown.trebleDb,
                range = -SoundTuning.TONE_RANGE_DB..SoundTuning.TONE_RANGE_DB,
                steps = (SoundTuning.TONE_RANGE_DB * 2).toInt() - 1,
                readout = { db(it) },
                onChange = { draft = shown.copy(trebleDb = it.roundToInt().toFloat()) },
                onDone = { draft?.let(::commit) },
            )
            ToneSlider(
                label = "Balance",
                value = shown.balance,
                range = -1f..1f,
                steps = 39,
                readout = { balanceLabel(it) },
                onChange = { draft = shown.copy(balance = (it * 20).roundToInt() / 20f) },
                onDone = { draft?.let(::commit) },
            )
            ToneSlider(
                label = "Width",
                value = shown.width,
                range = 0f..SoundTuning.MAX_WIDTH,
                steps = 39,
                readout = { if (it == 0f) "Mono" else "${(it * 100).roundToInt()}%" },
                onChange = { draft = shown.copy(width = (it * 20).roundToInt() / 20f) },
                onDone = { draft?.let(::commit) },
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Limiter", style = typo().bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        "Stops loud boosts from clipping",
                        style = typo().bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = shown.limiter, onCheckedChange = { commit(shown.copy(limiter = it)) })
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                OutlinedButton(onClick = { commit(SoundTuning.NEUTRAL) }, enabled = !shown.isNeutral) {
                    Text("Reset", style = typo().labelMedium)
                }
            }
        }
    }
}

@Composable
private fun ToneSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    readout: (Float) -> String,
    onChange: (Float) -> Unit,
    onDone: () -> Unit,
) {
    LeftToRight {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = typo().bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(64.dp),
            )
            Slider(
                value = value,
                onValueChange = onChange,
                onValueChangeFinished = onDone,
                valueRange = range,
                steps = steps,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = readout(value),
                style = typo().bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.width(56.dp),
            )
        }
    }
}

private fun db(value: Float): String {
    val v = value.roundToInt()
    return if (v > 0) "+$v dB" else "$v dB"
}

private fun balanceLabel(value: Float): String {
    val pct = (abs(value) * 100).roundToInt()
    return when {
        pct == 0 -> "Centre"
        value < 0 -> "L $pct%"
        else -> "R $pct%"
    }
}
