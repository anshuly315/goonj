package io.github.anshuly315.gunjan.radio.data

/**
 * One directory entry's links, as Radio Browser lists them: [resolved] is the stream behind
 * [url] when [url] is a playlist file, [ok] whether the directory's last check reached it.
 */
data class StreamEntry(
    val uuid: String,
    val url: String,
    val resolved: String,
    val votes: Int,
    val ok: Boolean,
)

/**
 * Other links for a station, best first: the station's own unresolved link (often a playlist or
 * a different server than the resolved one), then the links of other directory entries with the
 * same name that passed the directory's last check, most voted first. The link that failed and
 * repeats are left out.
 */
fun fallbackStreams(
    own: StreamEntry?,
    twins: List<StreamEntry>,
    failed: String?,
): List<String> {
    val ownLinks = listOfNotNull(own?.resolved, own?.url)
    val twinLinks =
        twins.filter { it.ok && it.uuid != own?.uuid }
            .sortedByDescending { it.votes }
            .flatMap { listOf(it.resolved, it.url) }
    val seen = HashSet<String>()
    failed?.let { seen += key(it) }
    return (ownLinks + twinLinks)
        .map { it.trim() }
        .filter { it.startsWith("http://") || it.startsWith("https://") }
        .filter { seen.add(key(it)) }
}

/** "http://a/b/" and "https://a/b" are the same stream. */
private fun key(url: String): String = url.trim().substringAfter("://").trimEnd('/').lowercase()
