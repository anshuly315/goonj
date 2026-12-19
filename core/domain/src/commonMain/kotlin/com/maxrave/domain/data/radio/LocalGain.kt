package com.maxrave.domain.data.radio

/**
 * ReplayGain for phone files: the track gain (dB) a file's own tags carry, or null when it has
 * none. Set by the radio module at app start; null on platforms without phone files.
 *
 * ReplayGain 2.0 levels to -18 LUFS, YouTube's loudness figure to about -14 LUFS, so [PREAMP_DB]
 * is added to a tagged file's gain: a phone file and a YouTube song then play at the same level
 * when "Normalize volume" is on.
 */
object LocalGain {
    @Volatile
    var reader: (suspend (trackId: String) -> Float?)? = null

    const val PREAMP_DB = 4f

    /** "-6.48 dB", "+1.2", "-6,48 dB" → the number in dB; null when there is none or it is absurd. */
    fun parseDb(value: String?): Float? {
        val m = Regex("[-+]?\\d+(?:[.,]\\d+)?").find(value ?: return null) ?: return null
        return m.value.replace(',', '.').toFloatOrNull()?.takeIf { it in -30f..30f }
    }
}
