package io.github.anshuly315.gunjan.radio.data

import android.content.Context
import android.os.Build
import android.provider.MediaStore
import com.maxrave.logger.Logger
import io.github.anshuly315.gunjan.radio.local.LocalArtwork
import io.github.anshuly315.gunjan.radio.local.LocalLibrary
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * The part of a backup outside the settings file and the main database: radio favourites, presets,
 * history and alarm, My Music's favourites, playlists, folders and play counts, view choices, the
 * visualizer's settings and playlist covers.
 *
 * A restore only puts the data aside ([restoreEntry]). [applyPending] takes it in at the next start,
 * before anything has read the old values and could write them back. Lists of phone songs wait for
 * the first scan of the phone's music ([matchPending]), because their ids have to be looked up.
 */
object AppExtras {
    private const val TAG = "AppExtras"
    private const val ENTRY = "goonj/extras.json"
    private const val COVERS = "goonj/covers/"
    private const val COVER_DIR = "playlist_covers"
    private const val PENDING = "restore_pending.json"

    /** Songs not copied to the phone yet are looked for this long after a restore. */
    private const val KEEP_LOOKING_MS = 30L * 24 * 60 * 60 * 1000

    // Hold MediaStore ids, so they are never copied over as they are.
    private const val LIBRARY = "local_library"
    private const val STATS = "local_play_stats"
    private const val ARTWORK = "local_artwork"
    private val BY_ID = listOf(LIBRARY, STATS, ARTWORK)

    private val STORES =
        BY_ID +
            listOf(
                "radio_store", "radio_alarm", "radio_listening", "radio_health", "radio_filter", "radio_stream_choice",
                "radio_view", "radio_view_levels", "podcast_urls", "local_view", "local_folders", "khoj", "visualizer",
            )

    fun writeTo(
        context: Context,
        zip: ZipOutputStream,
    ) {
        val stores = JSONObject()
        STORES.forEach { name ->
            val values = context.getSharedPreferences(name, Context.MODE_PRIVATE).all
            if (values.isNotEmpty()) stores.put(name, JSONObject().also { o -> values.forEach { (k, v) -> encode(v)?.let { o.put(k, it) } } })
        }
        val songs = JSONArray()
        songsHere(context).forEach { songs.put(it.toJson()) }
        zip.putNextEntry(ZipEntry(ENTRY))
        zip.write(JSONObject().put("version", 1).put("stores", stores).put("songs", songs).toString().toByteArray())
        zip.closeEntry()
        File(context.filesDir, COVER_DIR).listFiles()?.filter { it.isFile }?.forEach { cover ->
            zip.putNextEntry(ZipEntry(COVERS + cover.name))
            cover.inputStream().use { it.copyTo(zip) }
            zip.closeEntry()
        }
    }

    /** Takes one entry of a backup being restored. False when it is not one of ours. */
    fun restoreEntry(
        context: Context,
        name: String,
        input: InputStream,
    ): Boolean {
        when {
            name == ENTRY -> {
                val text = input.readBytes().decodeToString()
                JSONObject(text).getJSONObject("stores")
                save(context, text)
            }
            name.startsWith(COVERS) -> {
                // The bare file name only: a path inside the zip must not reach outside the folder.
                val file = File(name.removePrefix(COVERS)).name
                if (file.isNotBlank() && file != "..") {
                    File(File(context.filesDir, COVER_DIR).apply { mkdirs() }, file).outputStream().use { input.copyTo(it) }
                }
            }
            else -> return false
        }
        return true
    }

    /** First thing at app start. Does nothing unless a backup was just restored. */
    fun applyPending(context: Context) {
        val file = pending(context)
        if (!file.exists()) return
        runCatching {
            val root = JSONObject(file.readText())
            if (root.has("appliedAt")) return
            val stores = root.getJSONObject("stores")
            STORES.forEach { name ->
                val edit = context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear()
                if (name !in BY_ID) stores.optJSONObject(name)?.let { o -> o.keys().forEach { k -> decode(edit, k, o.getJSONObject(k)) } }
                edit.commit()
            }
            save(context, root.put("appliedAt", System.currentTimeMillis()).toString())
            // An alarm that can't be set must not cost the user the rest.
            runCatching { RadioAlarm.reschedule(context) }.onFailure { Logger.w(TAG, "Alarm not set: ${it.message}") }
        }.onFailure {
            Logger.e(TAG, "Could not apply the restored data: ${it::class.simpleName} ${it.message}")
            file.delete()
        }
    }

    /** After a scan of the phone's music: gives restored lists the ids the songs have here. */
    @Synchronized
    fun matchPending(context: Context) {
        val file = pending(context)
        if (!file.exists()) return
        runCatching {
            val root = JSONObject(file.readText())
            if (!root.has("appliedAt")) return
            val here = songsHere(context)
            // No permission yet, or no music on the phone: try again after the next scan.
            if (here.isNotEmpty()) {
                val old = root.getJSONArray("songs").let { a -> (0 until a.length()).map { songRef(a.getJSONObject(it)) } }
                val found = matchSongs(old, here)
                val first = !root.optBoolean("matched")
                if (first || found.isNotEmpty()) {
                    merge(context, root.getJSONObject("stores"), old, found, first)
                    LocalLibrary.get(context).reload()
                    LocalArtwork.reload(context)
                }
                val missing = old.filter { it.id !in found }
                Logger.i(TAG, "Restored songs: ${found.size} found, ${missing.size} not on this phone")
                if (missing.isEmpty()) {
                    file.delete()
                    return
                }
                root.put("matched", true).put("songs", JSONArray().also { a -> missing.forEach { a.put(it.toJson()) } })
                save(context, root.toString())
            }
            if (System.currentTimeMillis() - root.getLong("appliedAt") > KEEP_LOOKING_MS) file.delete()
        }.onFailure {
            Logger.e(TAG, "Could not match the restored songs: ${it::class.simpleName} ${it.message}")
        }
    }

    private fun merge(
        context: Context,
        stores: JSONObject,
        old: List<SongRef>,
        found: Map<Long, SongRef>,
        first: Boolean,
    ) {
        fun prefs(name: String) = context.getSharedPreferences(name, Context.MODE_PRIVATE)

        fun saved(
            store: String,
            key: String,
        ) = stores.optJSONObject(store)?.optJSONObject(key)

        fun ids(a: JSONArray) = (0 until a.length()).map { a.getLong(it) }

        val library = prefs(LIBRARY)
        val favourites = ids(JSONArray(library.getString("favs", "[]"))) + ids(JSONArray(saved(LIBRARY, "favs")?.getString("v") ?: "[]")).mapNotNull { found[it]?.id }
        val backup = JSONArray(saved(LIBRARY, "playlists")?.getString("v") ?: "[]")
        val now = JSONArray(library.getString("playlists", "[]"))
        val byId = (0 until now.length()).map { now.getJSONObject(it) }.associateBy { it.getString("id") }
        for (i in 0 until backup.length()) {
            val list = backup.getJSONObject(i)
            val songs = ids(list.getJSONArray("ids")).mapNotNull { found[it]?.id }
            val existing = byId[list.getString("id")]
            when {
                existing != null -> existing.put("ids", JSONArray((ids(existing.getJSONArray("ids")) + songs).distinct()))
                // Only the first time: later it is missing because the user deleted it.
                first -> now.put(JSONObject(list.toString()).put("ids", JSONArray(songs)))
            }
        }
        library.edit().putString("favs", JSONArray(favourites.distinct()).toString()).putString("playlists", now.toString()).commit()

        val stats = prefs(STATS)
        val statsEdit = stats.edit()
        found.forEach { (oldId, song) ->
            saved(STATS, "c$oldId")?.let { statsEdit.putInt("c${song.id}", stats.getInt("c${song.id}", 0) + it.getInt("v")) }
            saved(STATS, "t$oldId")?.let { statsEdit.putLong("t${song.id}", maxOf(stats.getLong("t${song.id}", 0L), it.getLong("v"))) }
        }
        statsEdit.commit()

        val artwork = prefs(ARTWORK)
        val artworkEdit = artwork.edit()
        old.forEach { song ->
            val album = found[song.id]?.albumId?.toString() ?: return@forEach
            val cover = saved(ARTWORK, song.albumId.toString()) ?: return@forEach
            if (!artwork.contains(album)) artworkEdit.putString(album, cover.getString("v"))
        }
        artworkEdit.commit()
    }

    private fun songsHere(context: Context): List<SongRef> {
        val modern = Build.VERSION.SDK_INT >= 29
        val collection = if (modern) MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL) else MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val columns =
            arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.ALBUM_ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.DISPLAY_NAME,
                if (modern) MediaStore.Audio.Media.RELATIVE_PATH else MediaStore.Audio.Media.DATA,
            )
        val out = ArrayList<SongRef>()
        runCatching {
            context.contentResolver.query(collection, columns, "${MediaStore.Audio.Media.IS_MUSIC} != 0", null, null)?.use { c ->
                while (c.moveToNext()) {
                    val place = c.getString(6).orEmpty()
                    val path = if (modern) place.trimEnd('/') + "/" + c.getString(5).orEmpty() else place.removePrefix("/storage/emulated/0/")
                    out += SongRef(c.getLong(0), c.getLong(1), path, c.getString(2).orEmpty(), c.getString(3).orEmpty(), c.getLong(4))
                }
            }
        }
        return out
    }

    private fun SongRef.toJson() =
        JSONObject().put("id", id).put("album", albumId).put("path", path).put("title", title).put("artist", artist).put("ms", durationMs)

    private fun songRef(o: JSONObject) =
        SongRef(o.getLong("id"), o.getLong("album"), o.getString("path"), o.getString("title"), o.getString("artist"), o.getLong("ms"))

    private fun pending(context: Context) = File(context.filesDir, PENDING)

    private fun save(
        context: Context,
        text: String,
    ) {
        val temp = File(context.filesDir, "$PENDING.tmp")
        temp.writeText(text)
        if (!temp.renameTo(pending(context))) {
            pending(context).writeText(text)
            temp.delete()
        }
    }

    // Preferences are typed: an Int read back as a Long crashes, so the type is kept with the value.
    private fun encode(value: Any?): JSONObject? {
        val (type, v) =
            when (value) {
                is String -> "s" to value
                is Int -> "i" to value
                is Long -> "l" to value
                is Float -> "f" to value.toDouble()
                is Boolean -> "b" to value
                is Set<*> -> "ss" to JSONArray(value.filterIsInstance<String>())
                else -> return null
            }
        return JSONObject().put("t", type).put("v", v)
    }

    private fun decode(
        edit: android.content.SharedPreferences.Editor,
        key: String,
        o: JSONObject,
    ) {
        when (o.getString("t")) {
            "s" -> edit.putString(key, o.getString("v"))
            "i" -> edit.putInt(key, o.getInt("v"))
            "l" -> edit.putLong(key, o.getLong("v"))
            "f" -> edit.putFloat(key, o.getDouble("v").toFloat())
            "b" -> edit.putBoolean(key, o.getBoolean("v"))
            "ss" -> edit.putStringSet(key, o.getJSONArray("v").let { a -> (0 until a.length()).map { a.getString(it) }.toSet() })
        }
    }
}
