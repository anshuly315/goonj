package io.github.anshuly315.gunjan.radio.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray

/**
 * Everything radio keeps on the device: favourites, listening history, stations the listener hid
 * because they were dead, and the last station played. A small JSON blob in SharedPreferences, so
 * the music database and its migrations stay untouched.
 */
class RadioStore(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val prefs = context.applicationContext.getSharedPreferences("radio_store", Context.MODE_PRIVATE)

    // One live copy of each list for the whole process. Screens each make their own RadioStore, and
    // with per-instance flows a favourite saved from the player never reached the Radio tab (and the
    // tab's next save wrote its stale list back over it).
    private val _favourites = shared(KEY_FAV) { MutableStateFlow(readList(KEY_FAV)) }
    val favourites: StateFlow<List<RadioStation>> = _favourites

    private val _history = shared(KEY_HISTORY) { MutableStateFlow(readList(KEY_HISTORY)) }
    val history: StateFlow<List<RadioStation>> = _history

    private val _hidden = shared(KEY_HIDDEN) { MutableStateFlow(prefs.getStringSet(KEY_HIDDEN, emptySet()).orEmpty()) }
    val hidden: StateFlow<Set<String>> = _hidden

    private val _presets = shared(KEY_PRESETS) { MutableStateFlow(readPresets()) }

    /** Eight numbered preset buttons, like a car radio. An empty slot is null. */
    val presets: StateFlow<List<RadioStation?>> = _presets

    private fun readPresets(): List<RadioStation?> =
        runCatching {
            val arr = JSONArray(prefs.getString(KEY_PRESETS, "[]"))
            List(PRESET_SLOTS) { i ->
                arr.optJSONObject(i)?.let { runCatching { RadioStation.fromJson(it) }.getOrNull() }
            }
        }.getOrDefault(List(PRESET_SLOTS) { null })

    /** Puts [station] in [slot] (null empties it). A station sits in one slot only. */
    fun setPreset(
        slot: Int,
        station: RadioStation?,
    ) {
        if (slot !in 0 until PRESET_SLOTS) return
        val next =
            _presets.value
                .map { if (station != null && it?.uuid == station.uuid) null else it }
                .toMutableList()
                .also { it[slot] = station }
        _presets.value = next
        val arr = JSONArray()
        next.forEach { arr.put(it?.toJson() ?: org.json.JSONObject.NULL) }
        prefs.edit().putString(KEY_PRESETS, arr.toString()).apply()
    }

    private fun readList(key: String): List<RadioStation> =
        runCatching {
            val arr = JSONArray(prefs.getString(key, "[]"))
            (0 until arr.length()).map { RadioStation.fromJson(arr.getJSONObject(it)) }
        }.getOrDefault(emptyList())

    private fun writeList(
        key: String,
        list: List<RadioStation>,
    ) {
        val arr = JSONArray()
        list.forEach { arr.put(it.toJson()) }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    /** The station list layout: 0 cards, 1 list, 2 grid, 3 compact grid. */
    var viewMode: Int
        get() = prefs.getInt("view_mode", 2)
        set(v) = prefs.edit().putInt("view_mode", v.coerceIn(0, 5)).apply()

    /** Show the song a station says is playing (reads the stream's own title tag). */
    var showNowPlaying: Boolean
        get() = prefs.getBoolean("icy_now_playing", true)
        set(v) = prefs.edit().putBoolean("icy_now_playing", v).apply()

    /** Put the smart mixes row above the Local music list. */
    var showSmartMixes: Boolean
        get() = prefs.getBoolean("smart_mixes", true)
        set(v) = prefs.edit().putBoolean("smart_mixes", v).apply()

    fun unhideAll() {
        _hidden.value = emptySet()
        prefs.edit().putStringSet(KEY_HIDDEN, emptySet()).apply()
    }

    /** Back to the default pinch level in every radio and local list. */
    fun resetLayouts() {
        prefs.edit().putInt("view_mode", 2).apply()
        appContext.getSharedPreferences("local_view", Context.MODE_PRIVATE).edit().clear().apply()
    }

    fun isFavourite(uuid: String) = _favourites.value.any { it.uuid == uuid }

    fun toggleFavourite(station: RadioStation) {
        val next =
            if (isFavourite(station.uuid)) {
                _favourites.value.filterNot { it.uuid == station.uuid }
            } else {
                listOf(station) + _favourites.value
            }
        _favourites.value = next
        writeList(KEY_FAV, next)
    }

    fun addToHistory(station: RadioStation) {
        val next = (listOf(station) + _history.value.filterNot { it.uuid == station.uuid }).take(MAX_HISTORY)
        _history.value = next
        writeList(KEY_HISTORY, next)
        prefs.edit().putString(KEY_LAST, station.toJson().toString()).apply()
    }

    fun clearHistory() {
        _history.value = emptyList()
        writeList(KEY_HISTORY, emptyList())
    }

    fun lastStation(): RadioStation? =
        prefs.getString(KEY_LAST, null)?.let { runCatching { RadioStation.fromJson(org.json.JSONObject(it)) }.getOrNull() }

    fun hide(uuid: String) {
        val next = _hidden.value + uuid
        _hidden.value = next
        prefs.edit().putStringSet(KEY_HIDDEN, next).apply()
    }

    companion object {
        const val PRESET_SLOTS = 8

        private val flows = HashMap<String, MutableStateFlow<*>>()

        @Suppress("UNCHECKED_CAST")
        private fun <T> shared(
            key: String,
            make: () -> MutableStateFlow<T>,
        ): MutableStateFlow<T> = synchronized(flows) { flows.getOrPut(key, make) as MutableStateFlow<T> }

        private const val KEY_FAV = "favourites"
        private const val KEY_HISTORY = "history"
        private const val KEY_HIDDEN = "hidden"
        private const val KEY_LAST = "last"
        private const val KEY_PRESETS = "presets"
        private const val MAX_HISTORY = 100
    }
}
