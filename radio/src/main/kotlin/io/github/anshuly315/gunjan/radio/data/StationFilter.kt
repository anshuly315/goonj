package io.github.anshuly315.gunjan.radio.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** The lowest bitrate a station list shows. A station that reports no bitrate is left out once one is set. */
enum class MinBitrate(val kbps: Int, val label: String) {
    Any(0, "Any quality"),
    K64(64, "64 kbps and up"),
    K128(128, "128 kbps and up"),
    K192(192, "192 kbps and up"),
}

/**
 * The stream format a station list shows. Radio Browser's codec field is free text ("MP3", "AAC+",
 * "AAC,H.264", "OGG", "UNKNOWN"), so each choice matches by what the field contains.
 */
enum class StreamFormat(val label: String, private val marks: List<String>) {
    Any("Any format", emptyList()),
    Mp3("MP3", listOf("MP3")),
    Aac("AAC", listOf("AAC")),
    Ogg("Ogg / Opus", listOf("OGG", "OPUS", "VORBIS")),
    Flac("FLAC", listOf("FLAC")),
    ;

    fun matches(codec: String): Boolean = this == Any || marks.any { codec.uppercase().contains(it) }
}

/**
 * How sure a station list should be that a station plays.
 * - [Checked]: the directory found the stream working within the last day, with no certificate
 *   error. Stations it holds no check time for (saved ones, links you added) are not hidden.
 * - [Reliable]: as [Checked], and the station did not fail the last time you played it, unless it
 *   has played for you more often than it has failed.
 */
enum class Reliability(val label: String) {
    Any("Any reliability"),
    Checked("Checked today"),
    Reliable("Plays reliably"),
    ;

    fun matches(
        station: RadioStation,
        now: Long,
        record: (uuid: String) -> StationRecord?,
    ): Boolean {
        if (this == Any) return true
        val checked = station.lastCheckOk == 0L || (now - station.lastCheckOk < DAY_MS && !station.sslError)
        if (!checked) return false
        return this == Checked || record(station.uuid)?.isFailing != true
    }

    companion object {
        const val DAY_MS = 24L * 60 * 60 * 1000
    }
}

data class StationFilter(
    val minBitrate: MinBitrate = MinBitrate.Any,
    val format: StreamFormat = StreamFormat.Any,
    val reliability: Reliability = Reliability.Any,
) {
    val isActive: Boolean get() = minBitrate != MinBitrate.Any || format != StreamFormat.Any || reliability != Reliability.Any

    fun matches(
        station: RadioStation,
        now: Long = System.currentTimeMillis(),
        record: (uuid: String) -> StationRecord? = StationHealthLog::record,
    ): Boolean =
        (minBitrate == MinBitrate.Any || station.bitrate >= minBitrate.kbps) &&
            format.matches(station.codec) &&
            reliability.matches(station, now, record)
}

/** How a station has fared when you played it: starts that reached audio, and times it gave up. */
data class StationRecord(
    val ok: Int = 0,
    val failed: Int = 0,
    val lastFailed: Boolean = false,
) {
    /** It failed last time, and has not played more often than it has failed. */
    val isFailing: Boolean get() = lastFailed && failed >= ok

    fun after(ok: Boolean): StationRecord = if (ok) copy(ok = this.ok + 1, lastFailed = false) else copy(failed = failed + 1, lastFailed = true)

    fun encode(): String = "$ok,$failed,${if (lastFailed) 1 else 0}"

    companion object {
        fun decode(text: String?): StationRecord? {
            val p = text?.split(',')?.mapNotNull { it.trim().toIntOrNull() } ?: return null
            if (p.size != 3) return null
            return StationRecord(p[0], p[1], p[2] == 1)
        }
    }
}

/**
 * Your play record per station, filled by the player through StationHealth. A failure while the
 * phone has no internet is not the station's fault, so it is not counted.
 */
object StationHealthLog {
    private const val PREFS = "radio_health"
    private var prefs: android.content.SharedPreferences? = null
    private var online: () -> Boolean = { true }

    fun install(context: Context) {
        val app = context.applicationContext
        prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        online = {
            runCatching {
                val cm = app.getSystemService(android.net.ConnectivityManager::class.java)
                cm.getNetworkCapabilities(cm.activeNetwork)?.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
            }.getOrDefault(true)
        }
    }

    fun record(uuid: String): StationRecord? = StationRecord.decode(prefs?.getString(uuid, null))

    fun report(
        uuid: String,
        ok: Boolean,
    ) {
        val p = prefs ?: return
        if (!ok && !online()) return
        val next = (record(uuid) ?: StationRecord()).after(ok)
        p.edit().putString(uuid, next.encode()).apply()
    }
}

/**
 * Genres picked on one station list. A station shows when it carries any picked genre, or every
 * one of them with [all]. Kept per list rather than saved: each list offers its own genres.
 */
data class GenreFilter(
    val picked: Set<String> = emptySet(),
    val all: Boolean = false,
) {
    val isActive: Boolean get() = picked.isNotEmpty()

    fun matches(station: RadioStation): Boolean {
        if (picked.isEmpty()) return true
        val tags = stationTags(station.tags)
        return if (all) picked.all { it in tags } else picked.any { it in tags }
    }

    fun toggle(genre: String): GenreFilter = copy(picked = if (genre in picked) picked - genre else picked + genre)
}

/** Radio Browser's comma-separated tags, trimmed and lower-cased. */
fun stationTags(tags: String): Set<String> = tags.split(',').map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()

/** The commonest genres among [stations] with how many carry each, most common first. */
fun commonGenres(
    stations: List<RadioStation>,
    isGenre: (String) -> Boolean,
    limit: Int = 24,
): List<Pair<String, Int>> =
    stations.flatMap { stationTags(it.tags) }
        .filter(isGenre)
        .groupingBy { it }.eachCount()
        .entries.sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
        .take(limit)
        .map { it.key to it.value }

/** The filter every station list shares, kept across restarts. */
object StationFilters {
    private const val PREFS = "radio_filter"
    private val state = MutableStateFlow(StationFilter())
    private var loaded = false

    fun current(context: Context): StateFlow<StationFilter> {
        if (!loaded) {
            val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            state.value =
                StationFilter(
                    minBitrate = runCatching { MinBitrate.valueOf(p.getString("min", "Any")!!) }.getOrDefault(MinBitrate.Any),
                    format = runCatching { StreamFormat.valueOf(p.getString("format", "Any")!!) }.getOrDefault(StreamFormat.Any),
                    reliability = runCatching { Reliability.valueOf(p.getString("reliability", "Any")!!) }.getOrDefault(Reliability.Any),
                )
            loaded = true
        }
        return state
    }

    fun set(
        context: Context,
        filter: StationFilter,
    ) {
        state.value = filter
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("min", filter.minBitrate.name).putString("format", filter.format.name)
            .putString("reliability", filter.reliability.name).apply()
    }
}

/** Stations the listener added by link rather than from the directory. */
object CustomStreams {
    const val UUID_PREFIX = "custom-"

    fun isCustom(station: RadioStation): Boolean = station.uuid.startsWith(UUID_PREFIX)

    /** True for a link to a .pls or .m3u playlist file (not HLS's .m3u8), which a player cannot open itself. */
    fun isPlaylistFile(url: String): Boolean {
        val path = runCatching { java.net.URI(url.trim()).path }.getOrNull()?.lowercase() ?: return false
        return path.endsWith(".pls") || path.endsWith(".m3u")
    }

    /** The first stream link in a .pls ("File1=http://…") or .m3u (one link per line) file. */
    fun firstStreamIn(playlist: String): String? =
        playlist.lineSequence()
            .map { it.trim() }
            .map { line -> if (line.matches(Regex("(?i)^file\\d+=.*"))) line.substringAfter('=').trim() else line }
            .firstOrNull { it.startsWith("http://", true) || it.startsWith("https://", true) }

    /** Reads a playlist file and returns the stream inside it, or the link itself for anything else. */
    suspend fun resolve(url: String): String {
        val link = url.trim()
        if (!isPlaylistFile(link)) return link
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                val c = java.net.URL(link).openConnection() as java.net.HttpURLConnection
                c.connectTimeout = 8000
                c.readTimeout = 8000
                c.instanceFollowRedirects = true
                try {
                    c.inputStream.bufferedReader().use { r -> firstStreamIn(r.readText().take(64_000)) }
                } finally {
                    c.disconnect()
                }
            }.getOrNull() ?: link
        }
    }

    /**
     * A station for a stream link, or null when the link cannot be a stream (not http or https, or
     * no host). The id comes from the link itself, so adding the same link twice gives one station.
     * HLS is recognised from the ".m3u8" ending, as the directory does.
     */
    fun station(
        url: String,
        name: String,
    ): RadioStation? {
        val link = url.trim()
        val uri = runCatching { java.net.URI(link) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") return null
        val host = uri.host?.takeIf { it.isNotBlank() } ?: return null
        val id = UUID_PREFIX + java.util.UUID.nameUUIDFromBytes(link.toByteArray()).toString()
        val path = (uri.path ?: "").lowercase()
        return RadioStation(
            uuid = id,
            name = name.trim().ifBlank { host.removePrefix("www.") },
            streamUrl = link,
            tags = "custom",
            isHls = path.endsWith(".m3u8"),
        )
    }
}
