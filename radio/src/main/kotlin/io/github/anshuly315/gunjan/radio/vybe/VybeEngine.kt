package io.github.anshuly315.gunjan.radio.vybe

import android.content.Context
import android.util.Log
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.Executors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import io.github.anshuly315.gunjan.radio.local.LocalSong
import io.github.anshuly315.gunjan.radio.vybe.core.EmbeddingRole
import io.github.anshuly315.gunjan.radio.vybe.core.IndexedSong
import io.github.anshuly315.gunjan.radio.vybe.core.MediaPipeTextEmbedder
import io.github.anshuly315.gunjan.radio.vybe.core.SongText
import io.github.anshuly315.gunjan.radio.vybe.core.SongVectors
import io.github.anshuly315.gunjan.radio.vybe.core.VybeAnswer
import io.github.anshuly315.gunjan.radio.vybe.core.VybeDiscovery
import io.github.anshuly315.gunjan.radio.vybe.core.VybeIndexFile
import io.github.anshuly315.gunjan.radio.vybe.core.VybeMatch
import io.github.anshuly315.gunjan.radio.vybe.core.VybeNameIndex
import io.github.anshuly315.gunjan.radio.vybe.core.VybeText
import io.github.anshuly315.gunjan.radio.vybe.core.textHash

sealed interface VybeStatus {
    data object NoModel : VybeStatus
    data object LoadingModel : VybeStatus
    data class Downloading(val bytes: Long, val total: Long, val verifying: Boolean = false) : VybeStatus
    data class Indexing(val done: Int, val total: Int) : VybeStatus
    data class Ready(val songs: Int) : VybeStatus
    data class Failed(val message: String) : VybeStatus
}

/**
 * VYBE for the songs on the phone: describe what you want to hear and it ranks your own music by
 * how close each song's description (artist, genre, year) is to the words. Google's EmbeddingGemma
 * runs on the device through MediaPipe; the only network use is the one-time model download.
 * Model work runs on one background thread, in order, as the model and index file have one owner.
 */
class VybeEngine private constructor(context: Context) {
    private val context = context.applicationContext
    private val dispatcher = Executors.newSingleThreadExecutor { Thread(it, "vybe").apply { isDaemon = true } }.asCoroutineDispatcher()
    // Last line of defence: a failure on Vybe's own threads is logged and shown, never fatal.
    private val guard = kotlinx.coroutines.CoroutineExceptionHandler { _, e ->
        Log.w(TAG, "Vybe failed", e)
        _status.value = VybeStatus.Failed(e.message ?: e.javaClass.simpleName)
    }
    private val scope = CoroutineScope(SupervisorJob() + dispatcher + guard)
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO + guard)

    private val _status = MutableStateFlow<VybeStatus>(if (modelInstalledQuick()) VybeStatus.LoadingModel else VybeStatus.NoModel)
    val status: StateFlow<VybeStatus> = _status

    private var embedder: MediaPipeTextEmbedder? = null
    private var index: VybeIndexFile? = null
    private var library: List<SongText> = emptyList()
    private var names = VybeNameIndex(emptyList())
    private var job: Job? = null
    private var download: Job? = null
    /** The library [sync] was last asked to index, so a finished download can start indexing it. */
    @Volatile private var pending: List<LocalSong>? = null

    private fun dir() = File(context.filesDir, "vybe").apply { mkdirs() }
    private fun modelFile() = File(dir(), "embedding_gemma.task")
    private fun modelInstalledQuick() = modelFile().let { it.isFile && it.length() == MODEL_BYTES }

    /** Downloads the model straight from Google, resuming a partial file, and checks its SHA-256. */
    fun downloadModel() {
        if (download?.isActive == true) return
        download =
            ioScope.launch {
                val part = File(dir(), "embedding_gemma.task.part")
                try {
                    var have = if (part.isFile) part.length() else 0L
                    if (have > MODEL_BYTES) { part.delete(); have = 0 }
                    if (have < MODEL_BYTES) {
                        val c = URL(MODEL_URL).openConnection() as HttpURLConnection
                        c.connectTimeout = 15000; c.readTimeout = 30000
                        if (have > 0) c.setRequestProperty("Range", "bytes=$have-")
                        val resumed = c.responseCode == 206
                        if (c.responseCode != 200 && !resumed) error("Download failed (${c.responseCode})")
                        if (!resumed) have = 0
                        c.inputStream.use { input ->
                            java.io.FileOutputStream(part, resumed).use { out ->
                                val buf = ByteArray(64 * 1024)
                                var last = 0L
                                while (true) {
                                    ensureActive()
                                    val n = input.read(buf)
                                    if (n < 0) break
                                    out.write(buf, 0, n); have += n
                                    if (have - last > 512 * 1024) { last = have; _status.value = VybeStatus.Downloading(have, MODEL_BYTES) }
                                }
                            }
                        }
                    }
                    _status.value = VybeStatus.Downloading(MODEL_BYTES, MODEL_BYTES, verifying = true)
                    if (part.length() != MODEL_BYTES || sha256(part) != MODEL_SHA256) {
                        part.delete()
                        error("The downloaded model did not match its checksum. Try again.")
                    }
                    if (!part.renameTo(modelFile())) error("Could not save the model")
                    _status.value = VybeStatus.LoadingModel
                    // The page asked for a sync before the model existed; load and index now.
                    pending?.let { sync(it) }
                } catch (e: CancellationException) {
                    _status.value = if (modelInstalledQuick()) VybeStatus.LoadingModel else VybeStatus.NoModel
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Model download failed", e)
                    _status.value = VybeStatus.Failed(e.message ?: "Download failed")
                }
            }
    }

    /** Removes the model and the index it built to free the space. */
    fun deleteModel() {
        download?.cancel()
        job?.cancel()
        scope.launch {
            embedder?.close(); embedder = null; index = null
            dir().deleteRecursively()
            _status.value = VybeStatus.NoModel
        }
    }

    fun isInstalled() = modelInstalledQuick()

    fun cancelDownload() { download?.cancel() }

    /** Loads the model (if installed) and indexes [songs]; safe to call whenever the library changes. */
    fun sync(songs: List<LocalSong>) {
        pending = songs
        if (!modelInstalledQuick()) { if (_status.value is VybeStatus.LoadingModel) _status.value = VybeStatus.NoModel; return }
        val texts = songs.map { it.toText() }
        job?.cancel()
        job = scope.launch {
            if (!loadModel()) return@launch
            library = texts
            names = VybeNameIndex(texts)
            reindex(texts)
        }
    }

    /** Null while the model isn't loaded; a failed search comes back as an answer with [VybeAnswer.Described.error], never a throw. */
    suspend fun search(query: String, limit: Int = 60): VybeAnswer? =
        withContext(dispatcher) {
            val model = embedder ?: return@withContext null
            val file = index ?: return@withContext null
            try {
                val stored = file.entries()
                val live = library.mapNotNull { s -> documentHash(s).takeIf { stored[s.songId] == it }?.let { s.songId to it } }.toMap()
                VybeDiscovery(model, Vectors(file, live)).search(query, library, limit, names)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Search failed", e)
                VybeAnswer.Described(query, emptyList(), weak = false, error = "VYBE couldn't search: ${e.message ?: e.javaClass.simpleName}")
            }
        }

    // Radio: short texts (genre names, station descriptions) and their vectors, kept on disk so a
    // genre is embedded once per install rather than once per search.
    private val textVectors = HashMap<String, FloatArray>()
    private var textVectorsLoaded = false

    private fun textCacheFile() = File(dir(), "texts.bin")

    private fun loadTextVectors() {
        if (textVectorsLoaded) return
        textVectorsLoaded = true
        runCatching {
            java.io.DataInputStream(textCacheFile().inputStream().buffered()).use { inp ->
                if (inp.readUTF() != MODEL_ID) return
                repeat(inp.readInt()) {
                    val key = inp.readUTF()
                    val v = FloatArray(inp.readInt()) { inp.readFloat() }
                    textVectors[key] = v
                }
            }
        }
    }

    private fun saveTextVectors() {
        runCatching {
            val tmp = File(dir(), "texts.bin.tmp")
            java.io.DataOutputStream(tmp.outputStream().buffered()).use { out ->
                out.writeUTF(MODEL_ID)
                out.writeInt(textVectors.size)
                textVectors.forEach { (k, v) ->
                    out.writeUTF(k)
                    out.writeInt(v.size)
                    v.forEach(out::writeFloat)
                }
            }
            tmp.renameTo(textCacheFile())
        }
    }

    /**
     * Ranks [texts] (radio genres, station descriptions) by how close each is to [query], best
     * first. Null while the model is not loaded. Each text is embedded once and kept on disk.
     */
    suspend fun rankTexts(query: String, texts: List<String>): List<Pair<String, Float>>? =
        withContext(dispatcher) {
            val model = embedder ?: return@withContext null
            loadTextVectors()
            val q = runCatching { model.embed(query.take(1024), EmbeddingRole.QUERY) }.getOrNull() ?: return@withContext null
            var added = false
            val scored =
                texts.distinct().mapNotNull { t ->
                    currentCoroutineContext().ensureActive()
                    val v =
                        textVectors[t] ?: runCatching { model.embed(t, EmbeddingRole.DOCUMENT) }.getOrNull()?.also {
                            textVectors[t] = it
                            added = true
                        }
                    v?.let { vec -> io.github.anshuly315.gunjan.radio.vybe.core.cosineSimilarity(q, vec)?.let { t to it } }
                }
            if (added) saveTextVectors()
            scored.sortedByDescending { it.second }
        }

    /** Embeds [texts] ahead of time (on Vybe's thread, after anything already queued), so the first radio mood search is quick. */
    fun warmTexts(texts: List<String>) {
        scope.launch {
            val model = embedder ?: return@launch
            loadTextVectors()
            var added = 0
            for (t in texts.distinct()) {
                if (t in textVectors) continue
                runCatching { model.embed(t, EmbeddingRole.DOCUMENT) }.getOrNull()?.let { textVectors[t] = it; added++ }
                yield()
            }
            if (added > 0) saveTextVectors()
        }
    }

    private fun loadModel(): Boolean {
        if (embedder != null) return true
        _status.value = VybeStatus.LoadingModel
        return try {
            val m = MediaPipeTextEmbedder.fromFile(context, modelFile())
            embedder = m
            index = VybeIndexFile(File(dir(), "index.bin"), MODEL_ID, m.dimension)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            // Anything MediaPipe throws (a RuntimeException from its protobuf settings, a missing
            // native library) must end as Vybe's own error, never as an app crash.
            Log.w(TAG, "Model load failed", e)
            embedder = null
            _status.value = VybeStatus.Failed("Could not load the model: " + causeChain(e))
            false
        }
    }

    private suspend fun reindex(songs: List<SongText>) {
        val model = embedder ?: return
        val file = index ?: return
        val stored = file.entries()
        val wanted = songs.associate { it.songId to documentHash(it) }
        val missing = songs.filter { stored[it.songId] != wanted[it.songId] }
        var done = songs.size - missing.size
        _status.value = if (missing.isEmpty()) VybeStatus.Ready(songs.size) else VybeStatus.Indexing(done, songs.size)
        val batch = mutableListOf<IndexedSong>()
        try {
            for ((text, group) in missing.groupBy { VybeText.describe(it) }) {
                currentCoroutineContext().ensureActive()
                val vector = model.embed(text, EmbeddingRole.DOCUMENT)
                group.forEach { batch += IndexedSong(it.songId, wanted.getValue(it.songId), vector) }
                done += group.size
                if (batch.size >= 8) { file.append(batch.toList()); batch.clear() }
                _status.value = VybeStatus.Indexing(done, songs.size)
                yield()
            }
            file.append(batch)
            if (file.recordCount() > wanted.size * 2 + 64) file.compact(wanted)
            _status.value = VybeStatus.Ready(songs.size)
        } catch (e: CancellationException) {
            file.append(batch)
            throw e
        } catch (e: Exception) {
            file.append(batch)
            Log.w(TAG, "Indexing failed", e)
            _status.value = VybeStatus.Failed("Indexing stopped: ${e.message}")
        }
    }

    private class Vectors(private val file: VybeIndexFile, private val live: Map<Long, Long>) : SongVectors {
        override fun rank(limit: Int, score: (songId: Long, vector: FloatArray) -> Float?): List<VybeMatch> = file.rank(live, limit, score)
        override fun vectorOf(songId: Long): FloatArray? = if (songId in live) file.vectorOf(songId) else null
    }

    /** "ExceptionInInitializerError ← NoSuchFieldException: platform_", so the real cause shows on screen. */
    private fun causeChain(e: Throwable): String =
        generateSequence(e) { it.cause?.takeIf { c -> c !== it } }.take(4)
            .joinToString(" ← ") { t -> t.javaClass.simpleName + (t.message?.take(120)?.let { ": $it" } ?: "") }

    private fun LocalSong.toText() = SongText(songId = id, title = title, artist = artist, album = album, genre = genre, year = year)

    companion object {
        private const val TAG = "Vybe"
        const val MODEL_URL = "https://storage.googleapis.com/mediapipe-models/text_embedder/embedding_gemma/int4int8/latest/embedding_gemma.task"
        const val MODEL_BYTES = 183816181L
        const val MODEL_SHA256 = "913b7a1edc7c7c3d1da3979ec1d0648ed9e0a370f181bb59ab177ca4b97707ad"
        private val MODEL_ID = "embeddinggemma-300m-int4int8|$MODEL_SHA256|doc${VybeText.DOCUMENT_VERSION}"

        @Volatile private var instance: VybeEngine? = null
        fun get(context: Context): VybeEngine = instance ?: synchronized(this) { instance ?: VybeEngine(context).also { instance = it } }

        fun documentHash(song: SongText): Long = textHash(VybeText.describe(song))

        private fun sha256(f: File): String {
            val d = MessageDigest.getInstance("SHA-256")
            f.inputStream().buffered().use { i -> val b = ByteArray(64 * 1024); while (true) { val n = i.read(b); if (n < 0) break; d.update(b, 0, n) } }
            return d.digest().joinToString("") { "%02x".format(it) }
        }
    }
}
