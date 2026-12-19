package io.github.anshuly315.gunjan.radio.ui

import android.content.SharedPreferences

/**
 * The order the listener gave a tile grid, kept by tile name. Tiles named in the saved order come
 * first, in that order; any others (a tile that is new, or was hidden when the order was saved)
 * follow in their usual order.
 */
internal object TileOrder {
    fun <T> apply(
        items: List<T>,
        saved: List<String>,
        name: (T) -> String,
    ): List<T> {
        val at = saved.withIndex().associate { (i, n) -> n to i }
        return items.withIndex()
            .sortedWith(compareBy({ at[name(it.value)] ?: Int.MAX_VALUE }, { it.index }))
            .map { it.value }
    }

    /** [names] with the one at [from] moved to [to]. */
    fun move(
        names: List<String>,
        from: Int,
        to: Int,
    ): List<String> {
        if (from !in names.indices || to !in names.indices || from == to) return names
        return names.toMutableList().apply { add(to, removeAt(from)) }
    }

    fun load(
        prefs: SharedPreferences,
        key: String,
    ): List<String> = prefs.getString(key, null)?.split('\n')?.filter { it.isNotEmpty() }.orEmpty()

    fun save(
        prefs: SharedPreferences,
        key: String,
        names: List<String>,
    ) {
        prefs.edit().putString(key, names.joinToString("\n")).apply()
    }
}
