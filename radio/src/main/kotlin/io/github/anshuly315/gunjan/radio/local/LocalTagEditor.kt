package io.github.anshuly315.gunjan.radio.local

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import java.util.logging.Level
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import org.jaudiotagger.tag.images.ArtworkFactory

/** What the file says about itself right now. */
data class LocalTags(
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val albumArtist: String = "",
    val genre: String = "",
    val year: String = "",
    val track: String = "",
    val trackTotal: String = "",
    val disc: String = "",
    val discTotal: String = "",
    val composer: String = "",
)

/** A file opened for editing: its tags, the cover inside it, and what kind of file it is. */
class TaggedFile(val tags: LocalTags, val cover: ByteArray?, val details: String, val path: String)

/** What to do with the cover when saving. */
sealed interface CoverEdit {
    data object Keep : CoverEdit

    data object Remove : CoverEdit

    class Replace(val picture: ByteArray) : CoverEdit
}

private val TAG_FIELDS: List<Pair<FieldKey, (LocalTags) -> String>> =
    listOf(
        FieldKey.TITLE to { it.title },
        FieldKey.ARTIST to { it.artist },
        FieldKey.ALBUM to { it.album },
        FieldKey.ALBUM_ARTIST to { it.albumArtist },
        FieldKey.GENRE to { it.genre },
        FieldKey.YEAR to { it.year },
        FieldKey.TRACK to { it.track },
        FieldKey.TRACK_TOTAL to { it.trackTotal },
        FieldKey.DISC_NO to { it.disc },
        FieldKey.DISC_TOTAL to { it.discTotal },
        FieldKey.COMPOSER to { it.composer },
    )

/**
 * Edits the tags and cover of ONE file the user picked, nothing in bulk. Android only lets an app
 * change other apps' media after the user agrees, so [write] throws SecurityException until then and
 * the caller asks through [writeRequest].
 */
object LocalTagEditor {
    /** The MediaStore id inside a local track id, or null for anything that is not a phone file. */
    fun mediaIdOf(trackId: String): Long? = trackId.removePrefix("radio:local-").takeIf { trackId.startsWith("radio:local-") }?.toLongOrNull()

    fun uriOf(mediaId: Long): Uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, mediaId)

    /** The consent prompt for API 30+; null where the SecurityException itself carries one or none is needed. */
    fun writeRequest(
        context: Context,
        uri: Uri,
    ): android.content.IntentSender? =
        if (android.os.Build.VERSION.SDK_INT >= 30) MediaStore.createWriteRequest(context.contentResolver, listOf(uri)).intentSender else null

    private fun extensionOf(
        context: Context,
        uri: Uri,
    ): String {
        context.contentResolver.query(uri, arrayOf(MediaStore.Audio.Media.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0)?.substringAfterLast('.', "")?.lowercase()?.takeIf { e -> e.isNotBlank() }?.let { e -> return e }
        }
        return "mp3"
    }

    suspend fun read(
        context: Context,
        uri: Uri,
    ): TaggedFile? =
        withContext(Dispatchers.IO) {
            runCatching {
                silence()
                val file = copyToCache(context, uri, "read")
                try {
                    val audio = AudioFileIO.read(file)
                    val tag = audio.tag
                    // Not every format knows every field; one it does not know reads as empty.
                    fun get(key: FieldKey) = runCatching { tag?.getFirst(key) }.getOrNull().orEmpty().trim()
                    fun number(key: FieldKey) = get(key).takeWhile(Char::isDigit).trimStart('0')
                    TaggedFile(
                        LocalTags(
                            title = get(FieldKey.TITLE),
                            artist = get(FieldKey.ARTIST),
                            album = get(FieldKey.ALBUM),
                            albumArtist = get(FieldKey.ALBUM_ARTIST),
                            genre = get(FieldKey.GENRE),
                            year = get(FieldKey.YEAR),
                            track = number(FieldKey.TRACK),
                            trackTotal = number(FieldKey.TRACK_TOTAL),
                            disc = number(FieldKey.DISC_NO),
                            discTotal = number(FieldKey.DISC_TOTAL),
                            composer = get(FieldKey.COMPOSER),
                        ),
                        runCatching { tag?.firstArtwork?.binaryData }.getOrNull()?.takeIf { it.isNotEmpty() },
                        runCatching { detailsOf(audio.audioHeader, file) }.getOrDefault(""),
                        pathOf(context, uri).orEmpty(),
                    )
                } finally {
                    file.delete()
                }
            }.getOrNull()
        }

    /** "MP3 · 320 kbps · 44.1 kHz · 4:35 · 10.5 MB". */
    private fun detailsOf(
        header: org.jaudiotagger.audio.AudioHeader,
        file: File,
    ): String =
        listOfNotNull(
            file.extension.uppercase(),
            header.bitRateAsNumber.takeIf { it > 0 }?.let { "$it kbps" },
            header.sampleRateAsNumber.takeIf { it > 0 }?.let { "${(it / 1000f).toString().removeSuffix(".0")} kHz" },
            header.trackLength.takeIf { it > 0 }?.let { "${it / 60}:${(it % 60).toString().padStart(2, '0')}" },
            String.format(java.util.Locale.US, "%.1f MB", file.length() / 1_048_576f),
        ).joinToString(" · ")

    private fun pathOf(
        context: Context,
        uri: Uri,
    ): String? =
        runCatching {
            context.contentResolver.query(uri, arrayOf(MediaStore.Audio.Media.DATA), null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else null }
        }.getOrNull()

    /** A picture the user chose, turned the right way up and small enough to live in a song file. */
    suspend fun pictureFrom(
        context: Context,
        uri: Uri,
    ): ByteArray? =
        withContext(Dispatchers.IO) {
            runCatching {
                if (android.os.Build.VERSION.SDK_INT < 28) {
                    return@runCatching context.contentResolver.openInputStream(uri)!!.use { it.readBytes() }.let { raw -> downscale(raw).takeUnless { it === raw } }
                }
                val source = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
                val bmp =
                    android.graphics.ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                        decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
                        val longest = maxOf(info.size.width, info.size.height)
                        if (longest > MAX_COVER_PX) {
                            val k = MAX_COVER_PX.toFloat() / longest
                            decoder.setTargetSize((info.size.width * k).toInt().coerceAtLeast(1), (info.size.height * k).toInt().coerceAtLeast(1))
                        }
                    }
                jpeg(bmp)
            }.getOrNull()
        }

    /**
     * The lyrics this phone file carries: its own lyrics tag first, then an .lrc (or .txt) with
     * the same name in its folder. The file is read in place when the path is readable, and from a
     * temporary copy otherwise.
     */
    suspend fun lyrics(
        context: Context,
        trackId: String,
    ): String? =
        withContext(Dispatchers.IO) {
            val id = mediaIdOf(trackId) ?: return@withContext null
            val uri = uriOf(id)
            val path =
                runCatching {
                    context.contentResolver.query(uri, arrayOf(MediaStore.Audio.Media.DATA), null, null, null)?.use {
                        if (it.moveToFirst()) it.getString(0) else null
                    }
                }.getOrNull()
            val tagged =
                runCatching {
                    silence()
                    val direct = path?.let(::File)?.takeIf { it.canRead() }
                    val file = direct ?: copyToCache(context, uri, "lyrics")
                    try {
                        AudioFileIO.read(file).tag?.getFirst(FieldKey.LYRICS)?.takeIf { it.isNotBlank() }
                    } finally {
                        if (direct == null) file.delete()
                    }
                }.getOrNull()
            tagged ?: path?.let { p ->
                val base = p.substringBeforeLast('.')
                listOf("$base.lrc", "$base.LRC", "$base.txt")
                    .map(::File)
                    .firstOrNull { runCatching { it.isFile && it.canRead() }.getOrDefault(false) }
                    ?.let { runCatching { it.readText() }.getOrNull() }
                    ?.takeIf { it.isNotBlank() }
            }
        }

    private val gains = java.util.concurrent.ConcurrentHashMap<String, Float>()
    private const val NO_GAIN = Float.NaN

    /**
     * The ReplayGain track gain (dB) of a phone file, or null when it has none. Read from whichever
     * place the file's format keeps it: an ID3 TXXX frame (MP3), a Vorbis comment (FLAC, OGG), an
     * iTunes field (M4A), or Opus's R128_TRACK_GAIN (Q7.8 against -23 LUFS, moved to the -18 LUFS
     * ReplayGain level). The album gain stands in when a file has only that. Kept per file.
     */
    suspend fun replayGain(
        context: Context,
        trackId: String,
    ): Float? {
        gains[trackId]?.let { return it.takeUnless { v -> v.isNaN() } }
        val gain =
            withContext(Dispatchers.IO) {
                val id = mediaIdOf(trackId) ?: return@withContext null
                val uri = uriOf(id)
                runCatching {
                    silence()
                    val path =
                        context.contentResolver.query(uri, arrayOf(MediaStore.Audio.Media.DATA), null, null, null)?.use {
                            if (it.moveToFirst()) it.getString(0) else null
                        }
                    val direct = path?.let(::File)?.takeIf { it.canRead() }
                    val file = direct ?: copyToCache(context, uri, "gain")
                    try {
                        gainOf(AudioFileIO.read(file).tag)
                    } finally {
                        if (direct == null) file.delete()
                    }
                }.getOrNull()
            }
        gains[trackId] = gain ?: NO_GAIN
        return gain
    }

    internal fun gainOf(tag: org.jaudiotagger.tag.Tag?): Float? {
        tag ?: return null
        fun named(name: String): String? = runCatching { tag.getFirst(name) }.getOrNull()?.takeIf { it.isNotBlank() }
        fun txxx(description: String): String? =
            (tag as? org.jaudiotagger.tag.id3.AbstractID3v2Tag)
                ?.let { runCatching { it.getFields("TXXX") }.getOrNull() }
                ?.mapNotNull { ((it as? org.jaudiotagger.tag.id3.AbstractID3v2Frame)?.body as? org.jaudiotagger.tag.id3.framebody.FrameBodyTXXX) }
                ?.firstOrNull { it.description.equals(description, ignoreCase = true) }
                ?.text
        fun any(key: String): String? =
            txxx(key) ?: named(key.uppercase()) ?: named(key.lowercase()) ?: named("----:com.apple.iTunes:" + key.lowercase())
        val rg = com.maxrave.domain.data.radio.LocalGain.parseDb(any("REPLAYGAIN_TRACK_GAIN") ?: any("REPLAYGAIN_ALBUM_GAIN"))
        if (rg != null) return rg
        val r128 = (named("R128_TRACK_GAIN") ?: named("R128_ALBUM_GAIN"))?.trim()?.toIntOrNull() ?: return null
        return r128 / 256f + 5f
    }

    private fun silence() {
        java.util.logging.Logger.getLogger("org.jaudiotagger").level = Level.OFF
    }

    private fun copyToCache(
        context: Context,
        uri: Uri,
        tag: String,
    ): File {
        val dir = File(context.cacheDir, "tag-edit").apply { mkdirs() }
        val f = File(dir, "${UUID.randomUUID()}-$tag.${extensionOf(context, uri)}")
        context.contentResolver.openInputStream(uri)!!.use { i -> f.outputStream().use { i.copyTo(it) } }
        return f
    }

    /**
     * Writes the fields that differ from [original], and the cover. Untouched fields are not rewritten,
     * so nothing the editor does not show (several artists in one tag, say) is lost. The edit happens on a cached copy that is read
     * back and checked; only then is it streamed over the original, and the original is restored if
     * that fails half way.
     */
    suspend fun write(
        context: Context,
        uri: Uri,
        tags: LocalTags,
        original: LocalTags,
        cover: CoverEdit,
    ): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                silence()
                val backup = copyToCache(context, uri, "orig")
                val edited = File(backup.parentFile, backup.name.replace("-orig.", "-edit."))
                try {
                    backup.copyTo(edited, overwrite = true)
                    val af = AudioFileIO.read(edited)
                    val tag = af.tagOrCreateAndSetDefault
                    TAG_FIELDS.forEach { (key, value) ->
                        val now = value(tags).trim()
                        if (now == value(original).trim()) return@forEach
                        // A year is kept in more than one place in some files; the old ones go first.
                        if (now.isEmpty() || key == FieldKey.YEAR) tag.deleteField(key)
                        if (now.isNotEmpty()) tag.setField(key, now)
                    }
                    when (cover) {
                        CoverEdit.Keep -> Unit
                        CoverEdit.Remove -> tag.deleteArtworkField()
                        is CoverEdit.Replace -> {
                            val art = File(edited.parentFile, "${UUID.randomUUID()}-art.jpg")
                            try {
                                art.writeBytes(downscale(cover.picture))
                                tag.deleteArtworkField()
                                tag.setField(ArtworkFactory.createArtworkFromFile(art))
                            } finally {
                                art.delete()
                            }
                        }
                    }
                    af.tag = tag
                    AudioFileIO.write(af)
                    val check = AudioFileIO.read(edited).tag ?: error("No tag after write")
                    if (tags.title.isNotBlank() && check.getFirst(FieldKey.TITLE).trim() != tags.title.trim()) error("Title did not read back")
                    if (cover is CoverEdit.Replace && check.firstArtwork == null) error("Cover did not read back")
                    try {
                        context.contentResolver.openOutputStream(uri, "wt")!!.use { o -> edited.inputStream().use { it.copyTo(o) } }
                    } catch (e: SecurityException) {
                        throw e
                    } catch (e: Exception) {
                        runCatching { context.contentResolver.openOutputStream(uri, "wt")!!.use { o -> backup.inputStream().use { it.copyTo(o) } } }
                        throw e
                    }
                    reindex(context, uri)
                    context.contentResolver.notifyChange(uri, null)
                } finally {
                    backup.delete()
                    edited.delete()
                }
            }
        }

    /** Has Android read the file again now, and waits for it: its own turn can come seconds later. */
    private suspend fun reindex(
        context: Context,
        uri: Uri,
    ) {
        val path = pathOf(context, uri) ?: return
        kotlinx.coroutines.withTimeoutOrNull(5000) {
            kotlinx.coroutines.suspendCancellableCoroutine<Unit> { done ->
                android.media.MediaScannerConnection.scanFile(context.applicationContext, arrayOf(path), null) { _, _ ->
                    if (done.isActive) done.resumeWith(Result.success(Unit))
                }
            }
        }
    }

    private fun downscale(raw: ByteArray): ByteArray {
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(raw, 0, raw.size, o)
        var s = 1
        while (o.outWidth / s > MAX_COVER_PX || o.outHeight / s > MAX_COVER_PX) s *= 2
        val bmp = BitmapFactory.decodeByteArray(raw, 0, raw.size, BitmapFactory.Options().apply { inSampleSize = s }) ?: return raw
        return jpeg(bmp)
    }

    private fun jpeg(bmp: Bitmap): ByteArray = ByteArrayOutputStream().also { bmp.compress(Bitmap.CompressFormat.JPEG, 90, it); bmp.recycle() }.toByteArray()

    private const val MAX_COVER_PX = 1440
}
