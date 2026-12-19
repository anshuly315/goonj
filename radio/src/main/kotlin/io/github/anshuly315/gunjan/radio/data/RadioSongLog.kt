package io.github.anshuly315.gunjan.radio.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * The songs each station has been heard playing in this run of the app, newest first, from the
 * stream's own ICY title. In memory on purpose: it is a "what was that song?" list, not a history.
 */
object RadioSongLog {
    data class Entry(val title: String, val atMillis: Long)

    private const val MAX_PER_STATION = 20

    val songs = MutableStateFlow<Map<String, List<Entry>>>(emptyMap())

    fun record(stationUuid: String, title: String) {
        val clean = title.trim()
        if (clean.isBlank()) return
        songs.update { all ->
            val list = all[stationUuid].orEmpty()
            if (list.firstOrNull()?.title == clean) {
                all
            } else {
                all + (stationUuid to (listOf(Entry(clean, System.currentTimeMillis())) + list).take(MAX_PER_STATION))
            }
        }
    }
}
