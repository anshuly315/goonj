package io.github.anshuly315.gunjan.radio.data

import com.maxrave.common.Config
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.searchResult.songs.Artist
import com.maxrave.domain.data.model.searchResult.songs.Thumbnail
import com.maxrave.domain.data.radio.RadioStreams
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.mediaservice.handler.QueueData

/**
 * Hands radio stations to the app's normal player: each station becomes a Track whose id is
 * "radio:<uuid>", and its stream URL is registered so the player layer can open it directly.
 */
class RadioPlayer(
    private val context: android.content.Context,
    val handler: MediaPlayerHandler,
    private val api: RadioBrowserApi,
    private val store: RadioStore,
) {
    init {
        RadioListenLog.start(context, handler)
    }

    /** Re-registers saved stations so a restored queue can still play after the app restarts. */
    fun restoreRegistry() {
        val all = store.favourites.value + store.history.value + store.presets.value.filterNotNull()
        RadioStreams.registerAll(all.associate { RadioStreams.idFor(it.uuid) to StreamChoices.linkFor(it) })
    }

    suspend fun play(
        stations: List<RadioStation>,
        index: Int,
        queueName: String = "Radio",
    ) {
        if (stations.isEmpty()) return
        val playable = stations.filterNot { it.uuid in store.hidden.value }
        val chosen = stations.getOrNull(index) ?: return
        val pos = playable.indexOfFirst { it.uuid == chosen.uuid }.coerceAtLeast(0)
        // A station plays the stream picked for it on its page, else its own.
        playable.forEach { RadioStreams.register(RadioStreams.idFor(it.uuid), StreamChoices.linkFor(it)) }
        // Stations with no logo get their monogram placeholder, written to the cache off the main thread.
        val tracks =
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                playable.map { s -> s.toTrack(if (s.favicon.startsWith("http")) null else Monogram.fileUri(context, s.uuid, s.name, station = true, genre = s.genre())) }
            }
        val first = tracks[pos]
        handler.setQueueData(
            QueueData.Data(
                listTracks = tracks,
                firstPlayedTrack = first,
                playlistId = "radio_" + queueName.lowercase().replace(' ', '_'),
                playlistName = queueName,
                playlistType = PlaylistType.PLAYLIST,
                continuation = null,
            ),
        )
        RadioNow.queue.value = playable
        RadioNow.station.value = chosen
        handler.loadMediaItem(first, Config.PLAYLIST_CLICK, pos)
        store.addToHistory(chosen)
        // Tells the directory it was played, and refreshes the stream URL in case it moved.
        // A stream added by link is not in the directory, so there is nothing to tell it.
        if (CustomStreams.isCustom(chosen)) return
        val link = api.registerClick(chosen.uuid)
        // The refreshed link is the station's own stream, so it only applies when no other was picked.
        if (link != null && StreamChoices.get(chosen.uuid) == null) RadioStreams.register(RadioStreams.idFor(chosen.uuid), link)
    }

    /** Plays podcast episodes through the same player; they are ordinary files, never live streams. */
    suspend fun playEpisodes(
        episodes: List<PodcastEpisode>,
        index: Int,
        queueName: String,
    ) {
        val chosen = episodes.getOrNull(index) ?: return
        episodes.forEach { RadioStreams.register(it.trackId, it.url) }
        PodcastUrls.remember(context, episodes.associate { it.trackId to it.url })
        val tracks = episodes.map { it.toTrack() }
        RadioNow.station.value = null
        RadioNow.queue.value = emptyList()
        handler.setQueueData(
            QueueData.Data(
                listTracks = tracks,
                firstPlayedTrack = tracks[index],
                playlistId = "podcast_" + queueName.lowercase().replace(' ', '_'),
                playlistName = queueName,
                playlistType = PlaylistType.PLAYLIST,
                continuation = null,
            ),
        )
        handler.loadMediaItem(tracks[index], Config.PLAYLIST_CLICK, index)
    }
}

fun RadioStation.toTrack(fallbackArt: String? = null): Track =
    Track(
        album = null,
        artists = listOf(Artist(id = null, name = subtitle.ifBlank { "Live radio" })),
        duration = null,
        durationSeconds = null,
        isAvailable = true,
        isExplicit = false,
        likeStatus = null,
        thumbnails = (favicon.takeIf { it.startsWith("http") } ?: fallbackArt)?.let { listOf(Thumbnail(height = 512, url = it, width = 512)) },
        title = name,
        videoId = RadioStreams.idFor(uuid),
        videoType = null,
        category = null,
        feedbackTokens = null,
        resultType = null,
    )

private fun PodcastEpisode.toTrack(): Track =
    Track(
        album = null,
        artists = listOf(Artist(id = null, name = show)),
        duration = null,
        durationSeconds = durationSeconds,
        isAvailable = true,
        isExplicit = false,
        likeStatus = null,
        thumbnails = artwork.takeIf { it.startsWith("http") }?.let { listOf(Thumbnail(height = 512, url = it, width = 512)) },
        title = title,
        videoId = trackId,
        videoType = null,
        category = null,
        feedbackTokens = null,
        resultType = null,
    )


/**
 * Episode URLs kept on disk (the newest 300), so a podcast queue restored after the app restarts
 * still knows where each episode lives. Registered at app start by [RadioAuto.install].
 */
object PodcastUrls {
    private const val PREFS = "podcast_urls"
    private const val KEY = "map"
    private const val MAX = 300

    fun remember(context: android.content.Context, urls: Map<String, String>) {
        val prefs = context.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE)
        val all = LinkedHashMap(load(context))
        urls.forEach { (id, url) -> all.remove(id); all[id] = url }
        val kept = all.entries.toList().takeLast(MAX)
        val json = org.json.JSONObject().apply { kept.forEach { put(it.key, it.value) } }
        prefs.edit().putString(KEY, json.toString()).apply()
    }

    fun load(context: android.content.Context): Map<String, String> {
        val raw = context.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE).getString(KEY, null) ?: return emptyMap()
        return runCatching {
            val o = org.json.JSONObject(raw)
            o.keys().asSequence().associateWith { o.getString(it) }
        }.getOrDefault(emptyMap())
    }
}
