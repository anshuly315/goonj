package io.github.anshuly315.gunjan.radio.local

/** One named group of songs: a year, a composer or an album artist. */
data class SongGroup(val name: String, val songs: List<LocalSong>)

/** Ways My Music groups songs besides albums, artists, genres and folders. */
enum class GroupKind(val title: String, val empty: String) {
    Years("Years", "None of your files have a year tag."),
    Composers("Composers", "None of your files have a composer tag."),
    AlbumArtists("Album artists", "None of your files have an album artist tag."),
    ;

    fun groups(all: List<LocalSong>): List<SongGroup> =
        when (this) {
            Years -> byYear(all)
            Composers -> byComposer(all)
            AlbumArtists -> byAlbumArtist(all)
        }
}

/** Album order inside a group: album, then disc and track, then title. */
private val albumOrder = compareBy<LocalSong>({ it.album.lowercase() }, { it.track }, { it.title.lowercase() })

/** Newest year first. MediaStore reports 0 for no year; anything before 1000 is a broken tag. */
fun byYear(all: List<LocalSong>): List<SongGroup> =
    all.filter { it.year >= 1000 }
        .groupBy { it.year }
        .toList()
        .sortedByDescending { it.first }
        .map { (y, s) -> SongGroup(y.toString(), s.sortedWith(albumOrder)) }

/**
 * A song with several composers ("Lennon, McCartney", "A / B") is in each one's group. Names are
 * matched without regard to case, dots and spaces; the spelling seen most often is shown.
 */
fun byComposer(all: List<LocalSong>): List<SongGroup> =
    groupByNames(all) { s -> s.composer?.let(::splitComposers).orEmpty() }

/**
 * Album artists, split on commas and semicolons ("A. R. Rahman, Chinmayi") so a credit shared on
 * one album still lands under each name. "&" is left alone: "Simon & Garfunkel" is one act.
 */
fun byAlbumArtist(all: List<LocalSong>): List<SongGroup> =
    groupByNames(all) { s -> s.albumArtist?.split(LIST_SEPARATORS).orEmpty().map { it.trim() }.filter(::isRealName) }

private val LIST_SEPARATORS = Regex("""\s*[,;，、]\s*""")

/** "A / B" always; "A. Dodd/Adam Watts" too, since a side has a space or a dot; "AC/DC" stays whole. */
private fun splitSlashes(tag: String): List<String> =
    tag.split('/').map { it.trim() }.let { parts ->
        val spaced = tag.contains(" / ")
        if (parts.size > 1 && parts.all { it.isNotEmpty() } && (spaced || parts.any { p -> p.contains(' ') || p.contains('.') })) parts else listOf(tag)
    }

internal fun splitComposers(tag: String): List<String> =
    splitArtists(tag).flatMap(::splitSlashes).map { it.trim() }.filter(::isRealName).distinctBy(::nameKey)

private val SITE = Regex("""(?i)(https?://|www\.|\.(com|net|org|in|info|pk|me|co|cc|io|fm|pw|ws)\b)""")

/**
 * False for what download sites write into tags instead of a name: a web address, an @handle,
 * a bracketed note ("[ By @shwant ]"), or text with almost no letters ("@#$%^ ~ HP ~").
 */
internal fun isRealName(name: String): Boolean {
    val n = name.trim()
    if (n.isEmpty() || SITE.containsMatchIn(n) || n.startsWith('@') || n.contains("@")) return false
    if ((n.startsWith('[') && n.endsWith(']')) || (n.startsWith('(') && n.endsWith(')'))) return false
    val letters = n.count { it.isLetter() }
    return letters >= 2 && letters * 2 >= n.count { !it.isWhitespace() }
}

/** "A. R. Rahman", "A.R. Rahman" and "a r rahman" are one person: case, dots, spaces and dashes aside. */
internal fun nameKey(name: String): String = name.lowercase().filter { it.isLetterOrDigit() }

private fun groupByNames(
    all: List<LocalSong>,
    names: (LocalSong) -> List<String>,
): List<SongGroup> {
    val songs = LinkedHashMap<String, MutableList<LocalSong>>()
    val spellings = HashMap<String, MutableMap<String, Int>>()
    for (s in all) {
        for (n in names(s)) {
            val key = nameKey(n).ifEmpty { n.lowercase() }
            songs.getOrPut(key) { mutableListOf() }.add(s)
            spellings.getOrPut(key) { mutableMapOf() }.merge(n, 1, Int::plus)
        }
    }
    return songs.map { (key, list) ->
        // The commonest spelling; on a tie the first one met (maxBy keeps the first of equals).
        val name = spellings.getValue(key).entries.maxBy { it.value }.key
        SongGroup(name, list.sortedWith(albumOrder))
    }.sortedBy { it.name.lowercase() }
}
