package com.maxrave.data.mediaservice

import com.maxrave.domain.data.player.AudioOutput
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.logger.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * "Remember for each output": the equalizer keeps its own switch, curve, preamp and AutoEq label
 * for every output — the phone speaker, a wired headset, each Bluetooth device by name.
 *
 * Off by default. While on, whatever the user sets is saved for the output playing, and moving to
 * another output loads what was saved for it. An output seen for the first time starts from the
 * settings already in use, so plugging in new earbuds never resets the sound.
 *
 * Poweramp does the same by assigning presets to output types and named devices; remembering
 * edits per output gets the same result without an assignment step.
 *
 * It only reads and writes the stored equalizer values, which both players already follow, so
 * nothing in the audio path changes.
 */
internal class PerOutputEqualizer(
    private val dataStore: DataStoreManager,
    private val outputs: StateFlow<List<AudioOutput>>,
) {
    private data class Settings(
        val enabled: String,
        val bands: String,
        val preamp: Float,
        val autoEq: String,
    )

    fun start(scope: CoroutineScope) {
        scope.launch {
            val activeOutput = outputs.map { list -> list.firstOrNull { it.isActive }?.let(::keyOf) }.distinctUntilChanged()
            val current =
                combine(
                    dataStore.equalizerEnabled,
                    dataStore.equalizerBands,
                    dataStore.equalizerPreamp,
                    dataStore.equalizerAutoEqProfile,
                ) { enabled, bands, preamp, autoEq -> Settings(enabled, bands, preamp, autoEq) }.distinctUntilChanged()
            val switchedOn = dataStore.getString(ENABLED_KEY).map { it == DataStoreManager.TRUE }.distinctUntilChanged()

            var profiles = decode(dataStore.getString(PROFILES_KEY).first())
            var lastOutput: String? = null
            var wasOn = false
            // Settings being loaded for a new output. The four values land one by one, and the
            // half-written mixes in between must not be saved as the user's edit.
            var loading: Settings? = null
            var loadingSince = 0L

            combine(switchedOn, activeOutput, current) { on, output, settings -> Triple(on, output, settings) }
                .collect { (on, output, settings) ->
                    if (!on || output == null) {
                        lastOutput = null
                        loading = null
                        wasOn = on
                        return@collect
                    }
                    // Switching it on keeps the sound as it is now: the settings in use become this
                    // output's, rather than an older copy saved before the switch was turned off.
                    if (!wasOn) {
                        wasOn = true
                        lastOutput = output
                    }
                    val pending = loading
                    if (pending != null) {
                        val stillLoading = settings != pending && nowMs() - loadingSince < LOAD_TIMEOUT_MS
                        if (stillLoading && output == lastOutput) return@collect
                        loading = null
                    }
                    if (output != lastOutput) {
                        lastOutput = output
                        val saved = profiles[output]
                        if (saved != null && saved != settings) {
                            Logger.d(TAG, "Output $output: loading its equalizer")
                            loading = saved
                            loadingSince = nowMs()
                            apply(saved)
                            return@collect
                        }
                    }
                    if (profiles[output] != settings) {
                        profiles = profiles + (output to settings)
                        dataStore.putString(PROFILES_KEY, encode(profiles))
                    }
                }
        }
    }

    private suspend fun apply(settings: Settings) {
        val bands = settings.bands.split(",").mapNotNull { it.trim().toFloatOrNull() }
        dataStore.setEqualizerBands(bands)
        dataStore.setEqualizerPreamp(settings.preamp)
        val label = settings.autoEq.substringBefore('\n', "")
        if (label.isNotEmpty()) {
            val autoEqBands = settings.autoEq.substringAfter('\n', "").split(",").mapNotNull { it.trim().toFloatOrNull() }
            dataStore.setEqualizerAutoEqProfile(label, autoEqBands)
        }
        dataStore.setEqualizerEnabled(settings.enabled == DataStoreManager.TRUE)
    }

    private fun encode(profiles: Map<String, Settings>): String =
        profiles.entries.joinToString(RECORD) { (output, s) ->
            listOf(output, s.enabled, s.bands, s.preamp.toString(), s.autoEq.replace("\n", NEWLINE)).joinToString(FIELD)
        }

    private fun decode(stored: String?): Map<String, Settings> =
        stored
            .orEmpty()
            .split(RECORD)
            .mapNotNull { record ->
                val f = record.split(FIELD)
                if (f.size < 5) return@mapNotNull null
                val preamp = f[3].toFloatOrNull() ?: return@mapNotNull null
                f[0] to Settings(f[1], f[2], preamp, f[4].replace(NEWLINE, "\n"))
            }.toMap()

    private fun nowMs(): Long =
        kotlin.time.Clock.System
            .now()
            .toEpochMilliseconds()

    companion object {
        private const val TAG = "PerOutputEqualizer"

        private const val ENABLED_KEY = DataStoreManager.EQ_PER_OUTPUT
        private const val PROFILES_KEY = "eq_output_profiles"
        private const val LOAD_TIMEOUT_MS = 3_000L

        // Control characters cannot appear in a device name or a number list.
        private const val RECORD = "\u001E"
        private const val FIELD = "\u001F"
        private const val NEWLINE = "\u001D"

        /** One output, by kind and name: the id a device gets changes every time it connects. */
        fun keyOf(output: AudioOutput): String = "${output.kind.name}|${output.name}"
    }
}
