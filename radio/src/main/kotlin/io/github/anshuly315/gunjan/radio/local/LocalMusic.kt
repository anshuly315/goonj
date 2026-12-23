package io.github.anshuly315.gunjan.radio.local

import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import com.maxrave.common.Config
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.searchResult.songs.Album
import com.maxrave.domain.data.model.searchResult.songs.Artist
import com.maxrave.domain.data.model.searchResult.songs.Thumbnail
import com.maxrave.domain.data.radio.RadioStreams
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.mediaservice.handler.QueueData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import io.github.anshuly315.gunjan.radio.data.FallbackArt

data class LocalSong(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val addedAt: Long,
    val uri: String,
    val genre: String? = null,
    val year: Int = 0,
    /** The folder the file sits in, e.g. "Music/Albums"; empty when unknown. */
    val folder: String = "",
    /** MediaStore's TRACK: disc × 1000 + track, 0 when the file has none. */
    val track: Int = 0,
    val mime: String = "",
    /** Bits per second, from MediaStore (Android 11+); 0 when unknown. */
    val bitrate: Int = 0,
    /** The composer tag; null when the file has none. */
    val composer: String? = null,
    /** The album artist tag (Android 11+); null when the file has none. */
    val albumArtist: String? = null,
) {
    /** "FLAC", "MP3 320"…: what the file says about itself, nothing guessed. */
    val formatLabel: String
        get() {
            val kind = when {
                mime.contains("flac") -> "FLAC"
                mime.contains("mpeg") || mime.contains("mp3") -> "MP3"
                mime.contains("mp4") || mime.contains("aac") || mime.contains("m4a") -> "AAC"
                mime.contains("opus") -> "Opus"
                mime.contains("ogg") || mime.contains("vorbis") -> "Ogg"
                mime.contains("wav") -> "WAV"
                mime.contains("alac") -> "ALAC"
                else -> mime.substringAfter('/').uppercase()
            }
            val kbps = bitrate / 1000
            return if (kbps > 0 && kind != "FLAC" && kind != "WAV" && kind != "ALAC") "$kind $kbps" else kind
        }

    /** The phone's own album-art slot for this song's album; empty when no file in it has a cover. */
    val contentArt: String get() = LocalArtwork.phoneArt(albumId)

    /** What every screen shows: a cover found online for an album without one, else the phone's own. */
    val albumArt: String get() = LocalArtwork.override(albumId) ?: contentArt
    val trackId: String get() = RadioStreams.PREFIX + "local-" + id
}

/** A tag's text, or null when it is empty or MediaStore's "<unknown>" placeholder. */
internal fun tagOrNull(raw: String?): String? = raw?.trim()?.takeIf { it.isNotEmpty() && !it.equals("<unknown>", true) }

/** "Music/Albums/" or "/storage/emulated/0/Music/Albums/song.mp3" -> "Music/Albums". */
internal fun folderOf(raw: String?): String {
    if (raw.isNullOrBlank()) return ""
    var p = raw.trim()
    if (p.startsWith("/storage/emulated/0/")) p = p.removePrefix("/storage/emulated/0/")
    if (p.contains('.') && p.substringAfterLast('/').contains('.')) p = p.substringBeforeLast('/', "")
    return p.trim('/')
}

/** Folders the user switched off. Everything is on by default, so new folders show up by themselves. */
object LocalFolders {
    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences("local_folders", Context.MODE_PRIVATE)

    fun excluded(context: Context): Set<String> = prefs(context).getStringSet("excluded", emptySet()) ?: emptySet()

    fun setExcluded(context: Context, folders: Set<String>) = prefs(context).edit().putStringSet("excluded", folders).apply()
}

/** Reads the music already on the phone from MediaStore. */
object LocalMusic {
    suspend fun scan(context: Context): List<LocalSong> =
        withContext(Dispatchers.IO) {
            val collection =
                if (Build.VERSION.SDK_INT >= 29) {
                    MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
                } else {
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                }
            val cols =
                arrayOf(
                    MediaStore.Audio.Media._ID,
                    MediaStore.Audio.Media.TITLE,
                    MediaStore.Audio.Media.ARTIST,
                    MediaStore.Audio.Media.ALBUM,
                    MediaStore.Audio.Media.ALBUM_ID,
                    MediaStore.Audio.Media.DURATION,
                    MediaStore.Audio.Media.DATE_ADDED,
                    MediaStore.Audio.Media.YEAR,
                    MediaStore.Audio.Media.TRACK,
                    MediaStore.Audio.Media.MIME_TYPE,
                    MediaStore.Audio.Media.COMPOSER,
                ) + (if (Build.VERSION.SDK_INT >= 30) arrayOf(MediaStore.Audio.Media.GENRE, MediaStore.Audio.Media.BITRATE, MediaStore.Audio.Media.ALBUM_ARTIST) else emptyArray()) +
                (if (Build.VERSION.SDK_INT >= 29) arrayOf(MediaStore.Audio.Media.RELATIVE_PATH) else arrayOf(MediaStore.Audio.Media.DATA))
            // Real songs only: no ringtones, notification sounds, or clips under 30 seconds.
            val where = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= 30000"
            val out = ArrayList<LocalSong>()
            runCatching {
                context.contentResolver.query(collection, cols, where, null, "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC")?.use { c ->
                    val iId = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                    val iTitle = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                    val iArtist = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                    val iAlbum = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                    val iAlbumId = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                    val iDur = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                    val iAdded = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
                    val iYear = c.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)
                    val iTrack = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
                    val iMime = c.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
                    val iBitrate = if (Build.VERSION.SDK_INT >= 30) c.getColumnIndex(MediaStore.Audio.Media.BITRATE) else -1
                    val iGenre = if (Build.VERSION.SDK_INT >= 30) c.getColumnIndex(MediaStore.Audio.Media.GENRE) else -1
                    val iComposer = c.getColumnIndex(MediaStore.Audio.Media.COMPOSER)
                    val iAlbumArtist = if (Build.VERSION.SDK_INT >= 30) c.getColumnIndex(MediaStore.Audio.Media.ALBUM_ARTIST) else -1
                    val iPath = c.getColumnIndex(if (Build.VERSION.SDK_INT >= 29) MediaStore.Audio.Media.RELATIVE_PATH else MediaStore.Audio.Media.DATA)
                    while (c.moveToNext()) {
                        val id = c.getLong(iId)
                        val artist = c.getString(iArtist)?.trim()?.takeIf { it.isNotBlank() && it != "<unknown>" } ?: "Unknown artist"
                        out +=
                            LocalSong(
                                id = id,
                                title = c.getString(iTitle) ?: "Unknown",
                                artist = artist,
                                album = c.getString(iAlbum).orEmpty(),
                                albumId = c.getLong(iAlbumId),
                                durationMs = c.getLong(iDur),
                                addedAt = c.getLong(iAdded),
                                uri = ContentUris.withAppendedId(collection, id).toString(),
                                genre = if (iGenre >= 0) c.getString(iGenre)?.takeIf { it.isNotBlank() } else null,
                                year = c.getInt(iYear),
                                folder = folderOf(if (iPath >= 0) c.getString(iPath) else null),
                                track = c.getInt(iTrack),
                                mime = c.getString(iMime).orEmpty().lowercase(),
                                bitrate = if (iBitrate >= 0) c.getInt(iBitrate) else 0,
                                composer = if (iComposer >= 0) tagOrNull(c.getString(iComposer)) else null,
                                albumArtist = if (iAlbumArtist >= 0) tagOrNull(c.getString(iAlbumArtist)) else null,
                            )
                    }
                }
            }
            if (out.isNotEmpty()) io.github.anshuly315.gunjan.radio.data.AppExtras.matchPending(context.applicationContext)
            out
        }
}

/** Hands phone files to the app's normal player. */
class LocalPlayer(
    private val context: Context,
    private val handler: MediaPlayerHandler,
) {
    init {
        LocalPlayRecorder.start(context, handler)
    }

    /** Takes deleted files out of the queue, from the end so earlier positions stay valid. */
    fun removeFromQueue(ids: Set<Long>) {
        val gone = ids.map { RadioStreams.PREFIX + "local-" + it }.toSet()
        val tracks = handler.queueData.value?.data?.listTracks ?: return
        tracks.indices.reversed().filter { tracks[it].videoId in gone }.forEach { handler.removeMediaItem(it) }
    }

    /** Puts [songs] right after the playing track, in order. Starts them when nothing is queued. */
    suspend fun playNext(songs: List<LocalSong>, queueName: String = "My Music") {
        if (songs.isEmpty()) return
        if (handler.queueData.value?.data?.listTracks.isNullOrEmpty()) return play(songs, 0, queueName)
        songs.forEach { RadioStreams.register(it.trackId, it.uri) }
        // playNext inserts right after the current track, so the last song goes in first.
        songs.asReversed().forEach { handler.playNext(it.toTrack(FallbackArt.uriFor(context, it.id.toString()))) }
    }

    /** Appends [songs] to the end of the queue. Starts them when nothing is queued. */
    suspend fun addToQueue(songs: List<LocalSong>, queueName: String = "My Music") {
        if (songs.isEmpty()) return
        if (handler.queueData.value?.data?.listTracks.isNullOrEmpty()) return play(songs, 0, queueName)
        songs.forEach { RadioStreams.register(it.trackId, it.uri) }
        handler.loadMoreCatalog(ArrayList(songs.map { it.toTrack(FallbackArt.uriFor(context, it.id.toString())) }), isAddToQueue = true)
    }

    /** Plays [songs] from the top with the whole queue on repeat. */
    suspend fun playOnRepeat(songs: List<LocalSong>, queueName: String) {
        play(songs, 0, queueName)
        // The player's repeat button cycles Off → All → One; step it until it lands on All.
        repeat(3) {
            if (handler.controlState.value.repeatState == com.maxrave.domain.mediaservice.handler.RepeatState.All) return
            handler.onPlayerEvent(com.maxrave.domain.mediaservice.handler.PlayerEvent.Repeat)
        }
    }

    /** The user just edited this song's tags or cover: the player and queue show the new details at once. */
    suspend fun refresh(
        trackId: String,
        coverChanged: Boolean,
    ) = handler.refreshPhoneSong(trackId, coverChanged)

    suspend fun play(
        songs: List<LocalSong>,
        index: Int,
        queueName: String = "My Music",
    ) {
        val chosen = songs.getOrNull(index) ?: return
        songs.forEach { RadioStreams.register(it.trackId, it.uri) }
        val tracks = songs.map { it.toTrack(FallbackArt.uriFor(context, it.id.toString())) }
        io.github.anshuly315.gunjan.radio.data.RadioNow.station.value = null
        handler.setQueueData(
            QueueData.Data(
                listTracks = tracks,
                firstPlayedTrack = tracks[index],
                playlistId = "local_" + queueName.lowercase().replace(' ', '_'),
                playlistName = queueName,
                playlistType = PlaylistType.PLAYLIST,
                continuation = null,
            ),
        )
        handler.loadMediaItem(tracks[index], Config.PLAYLIST_CLICK, index)
    }
}

private fun LocalSong.toTrack(fallbackArt: String?): Track =
    Track(
        // The album tag, so the player can show it; no browse id, since it has no YouTube page.
        album = album.takeIf { it.isNotBlank() && it != "<unknown>" }?.let { Album(id = "", name = it) },
        artists = listOf(Artist(id = null, name = artist)),
        duration = null,
        durationSeconds = (durationMs / 1000).toInt(),
        isAvailable = true,
        isExplicit = false,
        likeStatus = null,
        thumbnails = listOf(Thumbnail(height = 512, url = albumArt, width = 512)),
        title = title,
        videoId = trackId,
        videoType = null,
        category = null,
        feedbackTokens = null,
        resultType = null,
    )
