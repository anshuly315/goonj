package io.github.anshuly315.gunjan.radio.data

import kotlin.math.abs

/** A phone song as a backup remembers it. [path] is "Music/Albums/song.mp3". */
data class SongRef(
    val id: Long,
    val albumId: Long,
    val path: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
)

/**
 * Finds the songs of a backup on this phone: old MediaStore id to the song here.
 *
 * Android hands out new ids after a reset or on another phone, so the id alone would point at
 * some other song. The same path wins; a file that moved is recognised by its name, then by title
 * and artist, but only with the same length and only when exactly one song fits. No guess is made.
 */
fun matchSongs(
    old: List<SongRef>,
    here: List<SongRef>,
): Map<Long, SongRef> {
    val out = LinkedHashMap<Long, SongRef>()
    val taken = HashSet<Long>()

    fun pass(
        sameLength: Boolean,
        key: (SongRef) -> String?,
    ) {
        val byKey = here.filter { it.id !in taken }.groupBy(key)
        old.filter { it.id !in out }.forEach { song ->
            val k = key(song) ?: return@forEach
            val fits = byKey[k].orEmpty().filter { it.id !in taken && (!sameLength || abs(it.durationMs - song.durationMs) <= 2_000) }
            fits.singleOrNull()?.let {
                out[song.id] = it
                taken += it.id
            }
        }
    }
    pass(sameLength = false) { it.path.lowercase() }
    pass(sameLength = true) { it.path.substringAfterLast('/').lowercase().ifBlank { null } }
    pass(sameLength = true) { if (it.title.isBlank()) null else it.title.lowercase() + "\n" + it.artist.lowercase() }
    return out
}
