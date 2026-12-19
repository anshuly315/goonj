package io.github.anshuly315.gunjan.radio.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Records a live station to a file in Music/Goonj Recordings, which then shows up in My Music
 * like any other song.
 *
 * It opens its own connection to the station and copies the stream's bytes as they arrive, so
 * the file is exactly what the station sends (no re-encoding, no quality loss) and playback is
 * left alone: stopping, pausing or switching station does not touch the recording. The cost is
 * a second download of the same stream while both run.
 *
 * Only plain Icecast/Shoutcast-style streams can be recorded this way. HLS stations arrive as a
 * playlist of short segments, so they are refused with a message rather than saved as a file
 * that would not play.
 */
object RadioRecorder {
    data class Recording(
        val stationUuid: String,
        val stationName: String,
        val startedAt: Long,
        val bytes: Long = 0,
    )

    sealed interface Result {
        data class Saved(val name: String, val folder: String) : Result

        data class Failed(val reason: String) : Result
    }

    /** Longest single recording, so a forgotten one can't fill the phone. */
    private const val MAX_MILLIS = 3L * 60 * 60 * 1000
    const val FOLDER = "Goonj Recordings"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null
    private var stopRequested = false

    private val _current = MutableStateFlow<Recording?>(null)
    val current: StateFlow<Recording?> = _current

    /** The outcome of the last recording that ended, for the UI to report once. */
    private val _result = MutableStateFlow<Result?>(null)
    val result: StateFlow<Result?> = _result

    fun consumeResult() {
        _result.value = null
    }

    fun canRecord(station: RadioStation): Boolean = !station.isHls && !station.streamUrl.contains(".m3u8", ignoreCase = true)

    fun start(
        context: Context,
        station: RadioStation,
    ) {
        if (_current.value != null) return
        if (!canRecord(station)) {
            _result.value = Result.Failed("This station streams in short pieces (HLS), which can't be recorded yet.")
            return
        }
        val app = context.applicationContext
        stopRequested = false
        val started = System.currentTimeMillis()
        _current.value = Recording(station.uuid, station.name, started)
        job =
            scope.launch {
                _result.value = record(app, station, started)
                _current.value = null
            }
    }

    fun stop() {
        stopRequested = true
    }

    private suspend fun record(
        context: Context,
        station: RadioStation,
        started: Long,
    ): Result {
        var connection: HttpURLConnection? = null
        var target: Target? = null
        var total = 0L
        return try {
            connection = open(station.streamUrl)
            val type = connection.contentType.orEmpty().lowercase()
            if (type.contains("mpegurl") || type.contains("x-scpls") || type.startsWith("text/")) {
                return Result.Failed("This station sends a playlist rather than audio, so it can't be recorded.")
            }
            val (ext, mime) = formatFor(type, station.codec)
            val stamp = SimpleDateFormat("d MMM yyyy, HH.mm", Locale.getDefault()).format(Date(started))
            val title = "${station.name} · $stamp"
            val fileName = safeName("${station.name} $stamp") + ".$ext"
            target = Target.create(context, fileName, mime, title, station.name)
            val input = connection.inputStream
            val buffer = ByteArray(16 * 1024)
            var lastReport = 0L
            while (scope.isActive && !stopRequested && System.currentTimeMillis() - started < MAX_MILLIS) {
                val n = input.read(buffer)
                if (n < 0) break
                target.out.write(buffer, 0, n)
                total += n
                if (total - lastReport > 64 * 1024) {
                    lastReport = total
                    _current.value = _current.value?.copy(bytes = total)
                }
            }
            if (total < 16 * 1024) {
                target.discard(context)
                Result.Failed("Nothing was recorded. The station may be offline.")
            } else {
                target.finish(context)
                Result.Saved(title, "Music/$FOLDER")
            }
        } catch (e: Exception) {
            // A dropped connection mid-way still leaves a playable file of what arrived.
            if (target != null && total >= 16 * 1024) {
                runCatching { target.finish(context) }
                Result.Saved(station.name, "Music/$FOLDER")
            } else {
                runCatching { target?.discard(context) }
                Result.Failed("Couldn't record this station: ${e.message ?: "connection failed"}")
            }
        } finally {
            runCatching { connection?.disconnect() }
        }
    }

    /** Follows redirects by hand, since HttpURLConnection won't cross from http to https. */
    private fun open(url: String): HttpURLConnection {
        var current = url
        repeat(5) {
            val c = URL(current).openConnection() as HttpURLConnection
            c.instanceFollowRedirects = false
            c.connectTimeout = 15_000
            c.readTimeout = 20_000
            c.setRequestProperty("User-Agent", "Goonj/1.0")
            // No interleaved song-title blocks: they would end up inside the audio file.
            c.setRequestProperty("Icy-MetaData", "0")
            val code = c.responseCode
            if (code in 300..399) {
                val next = c.getHeaderField("Location") ?: throw IllegalStateException("redirect without a location")
                c.disconnect()
                current = URL(URL(current), next).toString()
            } else if (code in 200..299) {
                return c
            } else {
                c.disconnect()
                throw IllegalStateException("the station answered $code")
            }
        }
        throw IllegalStateException("too many redirects")
    }

    private fun formatFor(
        contentType: String,
        codec: String,
    ): Pair<String, String> {
        val c = codec.lowercase()
        return when {
            contentType.contains("aac") || c.contains("aac") -> "aac" to "audio/aac"
            contentType.contains("ogg") || c.contains("ogg") || c.contains("vorbis") || c.contains("opus") -> "ogg" to "audio/ogg"
            contentType.contains("flac") || c.contains("flac") -> "flac" to "audio/flac"
            else -> "mp3" to "audio/mpeg"
        }
    }

    private fun safeName(s: String): String = s.replace(Regex("[\\\\/:*?\"<>|]"), " ").replace(Regex("\\s+"), " ").trim().take(80)

    /** Where the bytes go: MediaStore on Android 10 and up, the app's own Music folder before. */
    private class Target(
        val out: OutputStream,
        private val uri: Uri?,
        private val file: File?,
    ) {
        fun finish(context: Context) {
            out.close()
            if (uri != null) {
                context.contentResolver.update(uri, ContentValues().apply { put(MediaStore.Audio.Media.IS_PENDING, 0) }, null, null)
            } else if (file != null) {
                android.media.MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), null, null)
            }
        }

        fun discard(context: Context) {
            runCatching { out.close() }
            if (uri != null) context.contentResolver.delete(uri, null, null)
            file?.delete()
        }

        companion object {
            fun create(
                context: Context,
                fileName: String,
                mime: String,
                title: String,
                stationName: String,
            ): Target =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values =
                        ContentValues().apply {
                            put(MediaStore.Audio.Media.DISPLAY_NAME, fileName)
                            put(MediaStore.Audio.Media.MIME_TYPE, mime)
                            put(MediaStore.Audio.Media.TITLE, title)
                            put(MediaStore.Audio.Media.ARTIST, stationName)
                            put(MediaStore.Audio.Media.ALBUM, "Radio recordings")
                            put(MediaStore.Audio.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MUSIC}/$FOLDER")
                            put(MediaStore.Audio.Media.IS_PENDING, 1)
                        }
                    val uri =
                        context.contentResolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
                            ?: throw IllegalStateException("couldn't create the file")
                    val out = context.contentResolver.openOutputStream(uri) ?: throw IllegalStateException("couldn't open the file")
                    Target(out.buffered(), uri, null)
                } else {
                    val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_MUSIC), FOLDER).apply { mkdirs() }
                    val file = File(dir, fileName)
                    Target(file.outputStream().buffered(), null, file)
                }
        }
    }
}
