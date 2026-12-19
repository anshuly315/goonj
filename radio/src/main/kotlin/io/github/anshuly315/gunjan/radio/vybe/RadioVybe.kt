package io.github.anshuly315.gunjan.radio.vybe

import io.github.anshuly315.gunjan.radio.data.RadioBrowserApi
import io.github.anshuly315.gunjan.radio.data.RadioStation
import io.github.anshuly315.gunjan.radio.data.RadioStore
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/** A station the mood search found, with why: the genre it came from, or "Yours" for one you keep. */
class RadioMoodHit(
    val station: RadioStation,
    val reason: String,
    val percent: Int,
)

/**
 * Vybe for radio. Radio Browser lists ~50 000 stations, far too many to embed on a phone, so the
 * mood is matched against the genre list (~200 names, embedded once and kept on disk) and the
 * stations come from the best genres, most voted first. The listener's own stations (favourites,
 * presets, recently played) are few, so those are matched directly by name, genres and country.
 */
object RadioVybe {
    private const val TOP_GENRES = 3
    private const val PER_GENRE = 6
    private const val MAX_RESULTS = 12
    private const val MAX_OWN = 4

    // A mood picks out a few genres: the best one stands clear of the typical one. Nonsense, a
    // greeting or a vague "best radio" scores every genre about the same, so the gap stays small.
    // Measured on the phone (EmbeddingGemma, 2026-12-19), best − median: "high energy workout" 0.086,
    // "music to sleep to" 0.118, "party all night" 0.249, "breaking news" 0.216; against "xqzt blorp"
    // 0.068, "hello" 0.061, "rainy day" 0.058, "best radio" 0.053, "asdfgh" 0.047.
    private const val MIN_BEST = 0.20f
    private const val MIN_SPREAD = 0.08f

    // Genres within this of the best one still count; further away they drift off the mood.
    private const val GENRE_SPREAD = 0.05f

    fun genreText(tag: String) = "Radio station genre: ${tag.replace('-', ' ')}"

    fun stationText(s: RadioStation): String =
        listOfNotNull(
            "Radio station: ${s.name.trim()}",
            s.tags.split(',').map { it.trim() }.filter { it.isNotBlank() }.take(8).takeIf { it.isNotEmpty() }?.let { "Genres: " + it.joinToString(", ") },
            s.country.takeIf { it.isNotBlank() }?.let { "Country: $it" },
            s.language.takeIf { it.isNotBlank() }?.let { "Language: $it" },
        ).joinToString(". ")

    /** The listener's own stations, the ones matched by name as well as by genre. */
    fun ownStations(store: RadioStore): List<RadioStation> =
        (store.favourites.value + store.presets.value.filterNotNull() + store.history.value.take(40))
            .distinctBy { it.uuid }
            .filterNot { it.uuid in store.hidden.value }

    /** Stations for [query], best first; empty when the words don't read as a mood or the model isn't ready. */
    suspend fun search(
        engine: VybeEngine,
        api: RadioBrowserApi,
        store: RadioStore,
        query: String,
        genres: List<String>,
    ): List<RadioMoodHit> {
        if (query.isBlank() || genres.isEmpty()) return emptyList()
        val byText = genres.associateBy { genreText(it) }
        val ranked = engine.rankTexts(query, byText.keys.toList()) ?: return emptyList()
        val best = ranked.firstOrNull()?.second ?: return emptyList()
        val median = ranked[ranked.size / 2].second
        if (best < MIN_BEST || best - median < MIN_SPREAD) return emptyList()
        val picked = ranked.takeWhile { it.second >= best - GENRE_SPREAD }.take(TOP_GENRES).map { byText.getValue(it.first) to it.second }

        val own = ownStations(store)
        val ownByText = own.associateBy { stationText(it) }
        val ownHits =
            (engine.rankTexts(query, ownByText.keys.toList()) ?: emptyList())
                .filter { it.second >= best - GENRE_SPREAD }
                .take(MAX_OWN)
                .map { (t, score) -> RadioMoodHit(ownByText.getValue(t), "Yours", pct(score)) }

        val hidden = store.hidden.value
        val lists =
            coroutineScope {
                picked.map { (tag, score) ->
                    async { runCatching { api.byTag(tag, PER_GENRE * 2) }.getOrDefault(emptyList()).filterNot { it.uuid in hidden }.map { RadioMoodHit(it, pretty(tag), pct(score)) } }
                }.map { it.await() }
            }
        // Taking from each genre in turn, so one genre with many stations doesn't push out the rest.
        val fromGenres = mutableListOf<RadioMoodHit>()
        for (i in 0 until PER_GENRE) lists.forEach { l -> l.getOrNull(i)?.let(fromGenres::add) }
        return (ownHits + fromGenres).distinctBy { it.station.uuid }.take(MAX_RESULTS)
    }

    private fun pct(score: Float) = (score * 100).toInt().coerceIn(1, 99)

    private fun pretty(tag: String) = tag.replace('-', ' ').split(' ').joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
}
