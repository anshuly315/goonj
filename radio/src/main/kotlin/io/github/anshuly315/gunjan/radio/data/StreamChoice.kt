package io.github.anshuly315.gunjan.radio.data

import android.content.Context

/** One stream a station can be played from: the directory lists a station once per stream. */
data class StreamOption(
    val url: String,
    val codec: String,
    val bitrate: Int,
    val isHls: Boolean = false,
    /** The stream of the station entry itself, which plays when nothing else is chosen. */
    val own: Boolean = false,
) {
    val label: String get() = qualityLabel(codec, bitrate, isHls)
}

/** "AAC · 192 kbps", "MP3", "HLS", or "Unknown quality". */
fun qualityLabel(
    codec: String,
    bitrate: Int,
    isHls: Boolean,
): String {
    val c = codec.trim().takeUnless { it.isBlank() || it.equals("UNKNOWN", true) }
    val parts = listOfNotNull(c ?: if (isHls) "HLS" else null, bitrate.takeIf { it > 0 }?.let { "$it kbps" })
    return parts.joinToString(" · ").ifBlank { "Unknown quality" }
}

/** A directory entry with the same name as the station, as [streamOptions] reads it. */
data class StreamVariant(
    val uuid: String,
    val url: String,
    val codec: String,
    val bitrate: Int,
    val isHls: Boolean,
    val ok: Boolean,
)

/**
 * The streams a station offers: its own, then each other entry under its name that passed the
 * directory's last check. Only http(s) links; one per link and one per format-and-bitrate (the
 * first, so the station's own and then the most voted win). Highest bitrate first, unknown last.
 */
fun streamOptions(
    station: RadioStation,
    twins: List<StreamVariant>,
): List<StreamOption> {
    fun key(url: String) = url.trim().substringAfter("://").trimEnd('/').lowercase()
    fun web(url: String) = url.startsWith("http://", true) || url.startsWith("https://", true)
    val own = StreamOption(station.streamUrl, station.codec, station.bitrate, station.isHls, own = true)
    val others =
        twins.filter { it.ok && it.uuid != station.uuid && web(it.url) }
            .map { StreamOption(it.url, it.codec, it.bitrate, it.isHls) }
    val links = HashSet<String>()
    val qualities = HashSet<String>()
    return (listOf(own) + others)
        .filter { web(it.url) }
        .filter { links.add(key(it.url)) && qualities.add(it.label.lowercase()) }
        .sortedWith(compareBy<StreamOption> { it.bitrate <= 0 }.thenByDescending { it.bitrate })
}

/** The stream picked for each station, kept across restarts. Nothing saved means the station's own. */
object StreamChoices {
    private const val PREFS = "radio_stream_choice"
    private var prefs: android.content.SharedPreferences? = null

    fun install(context: Context) {
        if (prefs == null) prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    fun get(uuid: String): StreamOption? {
        val parts = prefs?.getString(uuid, null)?.split('\n') ?: return null
        if (parts.size != 4) return null
        return StreamOption(parts[0], parts[1], parts[2].toIntOrNull() ?: 0, parts[3] == "1")
    }

    /** Saves [option] for the station; the station's own stream (or null) clears the choice. */
    fun set(
        uuid: String,
        option: StreamOption?,
    ) {
        val p = prefs ?: return
        if (option == null || option.own) {
            p.edit().remove(uuid).apply()
        } else {
            p.edit().putString(uuid, listOf(option.url, option.codec, option.bitrate.toString(), if (option.isHls) "1" else "0").joinToString("\n")).apply()
        }
    }

    /** The link to play for [station]: the chosen stream, else its own. */
    fun linkFor(station: RadioStation): String = get(station.uuid)?.url ?: station.streamUrl

    /** The quality to show for [station]: the chosen stream's, else the directory's. */
    fun qualityOf(station: RadioStation): String = get(station.uuid)?.label ?: station.quality
}
