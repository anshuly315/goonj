package io.github.anshuly315.gunjan.radio.local

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Where the tag editor looks a song up. Only the words in its search box leave the phone. */
enum class TagSource(val label: String) {
    APPLE("Apple Music"),
    YOUTUBE("YouTube Music"),
    MUSICBRAINZ("MusicBrainz"),
}

/** An online match for a file. A blank field is one the source did not give, and is left alone. */
data class TagSuggestion(
    val source: TagSource,
    val title: String,
    val artist: String,
    val album: String = "",
    val albumArtist: String = "",
    val genre: String = "",
    val year: String = "",
    val track: String = "",
    val trackTotal: String = "",
    val disc: String = "",
    val discTotal: String = "",
    val artwork: String = "",
    val thumbnail: String = artwork,
)

object OnlineTags {
    private const val USER_AGENT = "Goonj/2.6 ( https://github.com/anshuly315/goonj )"

    /** Apple's catalogue search, which needs no account: the phone's own country first, then the US one. */
    suspend fun apple(words: String): List<TagSuggestion> {
        val home = Locale.getDefault().country.takeIf { it.length == 2 } ?: "US"
        for (country in listOf(home, "US").distinct()) {
            val found = parseApple(get("https://itunes.apple.com/search?media=music&entity=song&limit=10&country=$country&term=" + encode(words)))
            if (found.isNotEmpty()) return found
        }
        return emptyList()
    }

    internal fun parseApple(json: String): List<TagSuggestion> {
        val arr = JSONObject(json).optJSONArray("results") ?: return emptyList()
        return (0 until arr.length()).map { arr.getJSONObject(it) }.map { o ->
            val art = o.optString("artworkUrl100")
            TagSuggestion(
                source = TagSource.APPLE,
                title = o.optString("trackName"),
                artist = o.optString("artistName"),
                album = o.optString("collectionName"),
                albumArtist = o.optString("collectionArtistName").ifBlank { o.optString("artistName") },
                genre = o.optString("primaryGenreName"),
                year = o.optString("releaseDate").take(4),
                track = o.number("trackNumber"),
                trackTotal = o.number("trackCount"),
                disc = o.number("discNumber"),
                discTotal = o.number("discCount"),
                // The catalogue serves any size from the same link.
                artwork = art.replace("100x100bb", "1200x1200bb"),
                thumbnail = art.replace("100x100bb", "300x300bb"),
            )
        }
    }

    /** MusicBrainz answers 503 while busy, so it is asked a few times before giving up. */
    suspend fun musicBrainz(
        title: String,
        artist: String,
    ): List<TagSuggestion> {
        val query = if (artist.isBlank()) title else "recording:(${plain(title)}) AND artist:(${plain(artist)})"
        val url = "https://musicbrainz.org/ws/2/recording?fmt=json&limit=6&query=" + encode(query)
        repeat(3) { attempt ->
            try {
                return parseMusicBrainz(get(url))
            } catch (_: Busy) {
                delay(1500L * (attempt + 1))
            }
        }
        return parseMusicBrainz(get(url))
    }

    internal fun parseMusicBrainz(json: String): List<TagSuggestion> {
        val arr = JSONObject(json).optJSONArray("recordings") ?: return emptyList()
        return (0 until arr.length()).map { arr.getJSONObject(it) }.filter { it.optInt("score") >= 70 }.map { o ->
            val release = o.optJSONArray("releases")?.optJSONObject(0)
            val medium = release?.optJSONArray("media")?.optJSONObject(0)
            val group = release?.optJSONObject("release-group")?.optString("id").orEmpty()
            val cover = if (group.isBlank()) "" else "https://coverartarchive.org/release-group/$group/front"
            TagSuggestion(
                source = TagSource.MUSICBRAINZ,
                title = o.optString("title"),
                artist = credit(o),
                album = release?.optString("title").orEmpty(),
                albumArtist = release?.let(::credit).orEmpty(),
                year = (release?.optString("date").orEmpty().ifBlank { o.optString("first-release-date") }).take(4),
                track = medium?.optJSONArray("track")?.optJSONObject(0)?.optString("number").orEmpty().filter(Char::isDigit),
                trackTotal = medium?.number("track-count").orEmpty(),
                disc = medium?.number("position").orEmpty(),
                artwork = if (cover.isBlank()) "" else "$cover-1200",
                thumbnail = if (cover.isBlank()) "" else "$cover-250",
            )
        }
    }

    private fun credit(o: JSONObject): String {
        val names = o.optJSONArray("artist-credit") ?: return ""
        return buildString {
            for (i in 0 until names.length()) names.optJSONObject(i)?.let { append(it.optString("name")).append(it.optString("joinphrase")) }
        }
    }

    private fun JSONObject.number(key: String): String = optInt(key).takeIf { it > 0 }?.toString().orEmpty()

    /** Words only: the search language gives brackets, colons and the like a meaning of their own. */
    private fun plain(s: String) = s.replace(Regex("""[^\p{L}\p{M}\p{N}]+"""), " ").trim()

    private fun encode(s: String): String = URLEncoder.encode(s.trim(), "UTF-8")

    private class Busy : Exception("busy")

    private suspend fun get(url: String): String =
        withContext(Dispatchers.IO) {
            open(url) { it.inputStream.bufferedReader().use { r -> r.readText() } }
        }

    /** The picture itself, or null when it could not be fetched. */
    suspend fun picture(url: String): ByteArray? =
        withContext(Dispatchers.IO) {
            try {
                open(url) { it.inputStream.use { s -> s.readBytes() } }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
        }

    private fun <T> open(
        url: String,
        hops: Int = 0,
        read: (HttpURLConnection) -> T,
    ): T {
        val c = URL(url).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 10000
            c.readTimeout = 20000
            c.setRequestProperty("User-Agent", USER_AGENT)
            val code = c.responseCode
            // The cover archive hands over to another server, sometimes from https to http, which
            // the platform does not follow by itself.
            if (code in 300..399 && hops < 5) {
                val next = c.getHeaderField("Location")?.let { URL(URL(url), it).toString().replaceFirst("http://", "https://") }
                if (next != null) return open(next, hops + 1, read)
            }
            if (code == 503 || code == 429) throw Busy()
            if (code !in 200..299) error("HTTP $code")
            return read(c)
        } finally {
            c.disconnect()
        }
    }
}
