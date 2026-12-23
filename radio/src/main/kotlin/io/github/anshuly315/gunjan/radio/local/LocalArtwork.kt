package io.github.anshuly315.gunjan.radio.local

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.setValue
import com.maxrave.domain.data.radio.PhoneArt
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Albums on the phone that have no cover, and covers found for them online.
 *
 * A file's own artwork is never changed: a cover found online is kept here, by album id, and
 * [LocalSong.albumArt] hands it out in place of the empty album-art slot, so every list, the
 * player and the notification show it. Clearing the list brings the files' own state back.
 *
 * Lookups go to MusicBrainz and the Cover Art Archive, then Apple's iTunes search for albums
 * MusicBrainz cannot match (album and artist names only), and only when the user asks. Both are open data; MusicBrainz asks for at most one request a second and a
 * User-Agent naming the app.
 */
object LocalArtwork {
    private const val PREFS = "local_artwork"
    private const val USER_AGENT = "Goonj/2.6 ( https://github.com/anshuly315/goonj )"

    // Snapshot state, so a cover that arrives redraws every artwork already on screen.
    private val found = mutableStateMapOf<Long, String>()

    @Volatile private var loaded = false

    data class Missing(val albumId: Long, val album: String, val artist: String, val songs: Int)

    /** [found] covers kept; [unanswered] albums MusicBrainz could not be asked about (busy or offline). */
    data class LookUpResult(val found: Int, val unanswered: Int)

    private class Busy : Exception()

    fun init(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            prefs.all.forEach { (k, v) -> k.toLongOrNull()?.let { id -> (v as? String)?.let { found[id] = it } } }
            loaded = true
        }
    }

    /** Reads the covers again, after a restored backup wrote them. */
    internal fun reload(context: Context) {
        synchronized(this) { loaded = false }
        init(context)
    }

    /** The cover found online for this album, or null to use the file's own. */
    fun override(albumId: Long): String? = if (loaded) found[albumId] else null

    val foundCount: Int get() = found.size

    // Read by [phoneArt], so a cover written into a file redraws every list showing it.
    private var coverEdits by mutableIntStateOf(0)

    /** The phone's own cover for this album, under a new address once the user has replaced it. */
    fun phoneArt(albumId: Long): String {
        coverEdits
        return PhoneArt.url(albumId)
    }

    /** Albums whose album-art slot is empty, checked the same way the lists load covers. */
    suspend fun findMissing(context: Context, songs: List<LocalSong>): List<Missing> =
        withContext(Dispatchers.IO) {
            init(context)
            val resolver = context.applicationContext.contentResolver
            songs.groupBy { it.albumId }
                .filterKeys { it !in found }
                .mapNotNull { (albumId, inAlbum) ->
                    val hasArt =
                        try {
                            resolver.openInputStream(Uri.parse(inAlbum.first().contentArt))?.use { it.read() >= 0 } == true
                        } catch (_: Exception) {
                            false
                        }
                    if (hasArt) {
                        null
                    } else {
                        val first = inAlbum.first()
                        Missing(albumId, first.album, first.albumArtist ?: first.artist, inAlbum.size)
                    }
                }.sortedByDescending { it.songs }
        }

    /**
     * Looks each album up and keeps the covers it finds. Albums without a real album or artist
     * name are skipped: a folder name or "<unknown>" would only match something else.
     * An album MusicBrainz could not be asked about is counted apart from one it has no cover
     * for, so a busy service is not reported as "no covers".
     */
    suspend fun lookUp(
        context: Context,
        missing: List<Missing>,
        onProgress: (done: Int, total: Int) -> Unit,
    ): LookUpResult {
        init(context)
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val worth = missing.filter { isRealName(it.album) && isRealName(it.artist) }
        var got = 0
        var unanswered = 0
        worth.forEachIndexed { i, m ->
            onProgress(i, worth.size)
            val url =
                try {
                    coverFor(m.album, m.artist)
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (_: Exception) {
                    unanswered++
                    null
                }
            if (url != null) {
                found[m.albumId] = url
                prefs.edit().putString(m.albumId.toString(), url).apply()
                got++
            }
            // MusicBrainz's limit is one request a second.
            delay(1100)
        }
        onProgress(worth.size, worth.size)
        return LookUpResult(got, unanswered)
    }

    /**
     * The user just wrote a cover into the file [mediaId]: it wins over one found online for its
     * album, and the picture already in memory (same address, old image) is dropped.
     */
    fun coverWritten(
        context: Context,
        mediaId: Long,
    ) {
        init(context)
        runCatching {
            context.contentResolver
                .query(LocalTagEditor.uriOf(mediaId), arrayOf(android.provider.MediaStore.Audio.Media.ALBUM_ID), null, null, null)
                ?.use { if (it.moveToFirst()) it.getLong(0) else null }
                ?.let { albumId ->
                    PhoneArt.changed(albumId)
                    if (found.remove(albumId) != null) {
                        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(albumId.toString()).apply()
                    }
                }
        }
        coil3.SingletonImageLoader.get(context).memoryCache?.clear()
        coverEdits++
    }

    /** Forgets every cover found online; albums show their files' own state again. */
    fun clear(context: Context) {
        found.clear()
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }

    /**
     * MusicBrainz first, Apple's iTunes search second. iTunes is asked when MusicBrainz has no
     * match and also when it is too busy to answer, so a busy MusicBrainz alone does not leave an
     * album unanswered. Throws only when neither could be asked.
     */
    private suspend fun coverFor(album: String, artist: String): String? {
        var asked = false
        val fromMusicBrainz =
            try {
                musicBrainzCover(album, artist).also { asked = true }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
        if (fromMusicBrainz != null) return fromMusicBrainz
        val fromITunes =
            try {
                iTunesCover(album, artist).also { asked = true }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
        if (fromITunes != null) return fromITunes
        if (!asked) throw Busy()
        return null
    }

    private suspend fun musicBrainzCover(album: String, artist: String): String? {
        val query = "releasegroup:${quoted(album)} AND artist:${quoted(artist)}"
        val json = JSONObject(get("https://musicbrainz.org/ws/2/release-group/?fmt=json&limit=3&query=" + URLEncoder.encode(query, "UTF-8")))
        val groups = json.optJSONArray("release-groups") ?: return null
        for (i in 0 until groups.length()) {
            val g = groups.getJSONObject(i)
            // MusicBrainz scores its own matches 0–100; below 90 it is usually a different record.
            if (g.optInt("score") < 90) continue
            val cover = "https://coverartarchive.org/release-group/${g.getString("id")}/front-500"
            if (exists(cover)) return cover
        }
        return null
    }

    /**
     * Apple's free search, strong on Indian film albums where MusicBrainz is thin. The album must
     * match by name once bracketed notes ("(Original Motion Picture Soundtrack)") are set aside,
     * share at least one artist name, and not be a single or a "From …" release.
     */
    private suspend fun iTunesCover(album: String, artist: String): String? {
        val base = baseTitle(album)
        val leadArtist = artist.split(',', '&', '/', ';').first().trim()
        val country = java.util.Locale.getDefault().country.takeIf { it.length == 2 } ?: "US"
        val url = "https://itunes.apple.com/search?entity=album&limit=8&country=$country&term=" +
            URLEncoder.encode("$base $leadArtist", "UTF-8")
        val results = JSONObject(getOnceITunes(url)).optJSONArray("results") ?: return null
        val wantKey = key(base)
        val wantArtists = artistTokens(artist)
        if (wantKey.isEmpty()) return null
        for (i in 0 until results.length()) {
            val r = results.getJSONObject(i)
            val name = r.optString("collectionName")
            if (name.contains(" - Single") || name.contains(" - EP") || name.contains("(From ")) continue
            if (key(baseTitle(name)) != wantKey) continue
            if (artistTokens(r.optString("artistName")).none { it in wantArtists }) continue
            val art = r.optString("artworkUrl100")
            if (art.isBlank()) continue
            return art.replace("100x100bb", "600x600bb")
        }
        return null
    }

    private fun baseTitle(s: String) = s.replace(Regex("""\s*[(\[][^)\]]*[)\]]"""), "").substringBefore(" - ").trim()

    private fun key(s: String) = s.lowercase().filter { it.isLetterOrDigit() }

    private fun artistTokens(s: String) =
        s.lowercase().split(Regex("""[^\p{L}\p{N}]+""")).filter { it.length >= 3 }.toSet()

    private suspend fun getOnceITunes(url: String): String =
        withContext(Dispatchers.IO) {
            val c = URL(url).openConnection() as HttpURLConnection
            try {
                c.connectTimeout = 10000
                c.readTimeout = 15000
                c.setRequestProperty("User-Agent", USER_AGENT)
                val code = c.responseCode
                if (code !in 200..299) error("HTTP $code")
                c.inputStream.bufferedReader().use { it.readText() }
            } finally {
                c.disconnect()
            }
        }

    /** A Lucene phrase: quotes and backslashes are the only characters that need escaping in one. */
    private fun quoted(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

    // MusicBrainz answers 503 when it, or its global limit, is busy, with Retry-After in seconds.
    // A few patient retries get through; after that the album counts as unanswered.
    private suspend fun get(url: String): String {
        repeat(4) { attempt ->
            try {
                return getOnce(url)
            } catch (b: Busy) {
                delay(1500L * (attempt + 1))
            }
        }
        throw Busy()
    }

    private suspend fun getOnce(url: String): String =
        withContext(Dispatchers.IO) {
            val c = URL(url).openConnection() as HttpURLConnection
            try {
                c.connectTimeout = 10000
                c.readTimeout = 15000
                c.setRequestProperty("User-Agent", USER_AGENT)
                c.setRequestProperty("Accept", "application/json")
                val code = c.responseCode
                if (code == 503 || code == 429) throw Busy()
                if (code !in 200..299) error("HTTP $code")
                c.inputStream.bufferedReader().use { it.readText() }
            } finally {
                c.disconnect()
            }
        }

    // The archive answers 307 to the image when a front cover exists and 404 when not.
    private suspend fun exists(url: String): Boolean =
        withContext(Dispatchers.IO) {
            val c = URL(url).openConnection() as HttpURLConnection
            try {
                c.requestMethod = "HEAD"
                c.instanceFollowRedirects = false
                c.connectTimeout = 10000
                c.readTimeout = 15000
                c.setRequestProperty("User-Agent", USER_AGENT)
                c.responseCode in 200..399
            } catch (_: Exception) {
                false
            } finally {
                c.disconnect()
            }
        }
}
