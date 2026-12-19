package io.github.anshuly315.gunjan.radio.data

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

/**
 * Client for https://api.radio-browser.info, the free community directory of internet radio.
 * Mirrors are discovered once and tried in turn, as the project asks of its clients.
 */
class RadioBrowserApi {
    private val fallbackServers =
        listOf(
            "https://de1.api.radio-browser.info",
            "https://de2.api.radio-browser.info",
            "https://nl1.api.radio-browser.info",
            "https://at1.api.radio-browser.info",
        )

    @Volatile
    private var servers: List<String> = emptyList()

    // URLEncoder writes a space as "+", which only a query string reads as a space: in a path
    // ("bytagexact/classic+rock") the server looks for a literal "+" and finds nothing. "%20" is
    // a space in both places.
    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8").replace("+", "%20")

    private suspend fun serverList(): List<String> {
        if (servers.isNotEmpty()) return servers
        val found =
            runCatching {
                JSONArray(rawGet("https://all.api.radio-browser.info/json/servers", 6000))
                    .let { arr -> (0 until arr.length()).map { "https://" + arr.getJSONObject(it).getString("name") } }
                    .distinct()
                    .shuffled()
            }.getOrDefault(emptyList())
        servers = found.ifEmpty { fallbackServers.shuffled() }
        return servers
    }

    private suspend fun rawGet(
        url: String,
        timeoutMs: Int = 10000,
    ): String =
        withContext(Dispatchers.IO) {
            val c = URL(url).openConnection() as HttpURLConnection
            try {
                c.connectTimeout = timeoutMs
                c.readTimeout = timeoutMs
                c.setRequestProperty("User-Agent", USER_AGENT)
                if (c.responseCode !in 200..299) error("HTTP ${c.responseCode}")
                c.inputStream.bufferedReader().use { it.readText() }
            } finally {
                c.disconnect()
            }
        }

    private suspend fun get(path: String): String {
        var last: Throwable? = null
        for (server in serverList()) {
            try {
                return rawGet(server + path)
            } catch (t: Throwable) {
                last = t
            }
        }
        servers = emptyList()
        throw last ?: IllegalStateException("No Radio Browser server reachable")
    }

    private fun parseStations(json: String): List<RadioStation> {
        val arr = JSONArray(json)
        return (0 until arr.length()).mapNotNull { RadioStation.fromApi(arr.getJSONObject(it)) }
    }

    private suspend fun stations(
        path: String,
        params: String = "",
    ): List<RadioStation> =
        parseStations(get("$path?hidebroken=true$params"))

    /** One station picked at random from the whole directory. */
    suspend fun random(): RadioStation? =
        stations("/json/stations/search", "&order=random&limit=1").firstOrNull()

    suspend fun popular(limit: Int = 60) = stations("/json/stations/topvote/$limit")

    suspend fun trending(limit: Int = 60) = stations("/json/stations/topclick/$limit")

    suspend fun search(
        query: String,
        limit: Int = 80,
    ) = stations("/json/stations/search", "&name=${enc(query)}&limit=$limit&order=clickcount&reverse=true")

    suspend fun byCountry(
        code: String,
        limit: Int = 200,
    ) = stations("/json/stations/bycountrycodeexact/${enc(code)}", "&limit=$limit&order=votes&reverse=true")

    suspend fun byLanguage(
        language: String,
        limit: Int = 200,
    ) = stations("/json/stations/bylanguageexact/${enc(language)}", "&limit=$limit&order=votes&reverse=true")

    suspend fun byTag(
        tag: String,
        limit: Int = 200,
    ) = stations("/json/stations/bytagexact/${enc(tag)}", "&limit=$limit&order=votes&reverse=true")

    /**
     * Other links for station [uuid], best first (see [fallbackStreams]), leaving out [failed].
     * Playlist links (.pls, .m3u) are opened to the stream inside. Empty when offline.
     */
    suspend fun streamFallbacks(
        uuid: String,
        failed: String?,
    ): List<String> {
        fun entry(o: org.json.JSONObject) =
            StreamEntry(o.optString("stationuuid"), o.optString("url"), o.optString("url_resolved"), o.optInt("votes"), o.optInt("lastcheckok") == 1)
        fun entries(json: String) = JSONArray(json).let { a -> (0 until a.length()).map { entry(a.getJSONObject(it)) } }
        val ownJson = runCatching { JSONArray(get("/json/stations/byuuid/${enc(uuid)}")).optJSONObject(0) }.getOrNull() ?: return emptyList()
        val own = entry(ownJson)
        val name = ownJson.optString("name").trim()
        val twins =
            if (name.isBlank()) emptyList()
            else runCatching { entries(get("/json/stations/bynameexact/${enc(name)}?hidebroken=true&limit=20&order=votes&reverse=true")) }.getOrDefault(emptyList())
        return fallbackStreams(own, twins, failed).mapNotNull { link ->
            if (CustomStreams.isPlaylistFile(link)) runCatching { CustomStreams.resolve(link) }.getOrNull() else link
        }.distinct()
    }

    /**
     * The streams [station] can be played from (see [streamOptions]): its own and the other
     * directory entries with exactly its name. Just its own when offline or when there are none.
     */
    suspend fun streamOptions(station: RadioStation): List<StreamOption> {
        val twins =
            if (station.name.isBlank() || CustomStreams.isCustom(station)) {
                emptyList()
            } else {
                runCatching {
                    val a = JSONArray(get("/json/stations/bynameexact/${enc(station.name.trim())}?hidebroken=true&limit=20&order=votes&reverse=true"))
                    (0 until a.length()).map { i ->
                        val o = a.getJSONObject(i)
                        StreamVariant(
                            uuid = o.optString("stationuuid"),
                            url = o.optString("url_resolved").ifBlank { o.optString("url") },
                            codec = o.optString("codec"),
                            bitrate = o.optInt("bitrate"),
                            isHls = o.optInt("hls") == 1,
                            ok = o.optInt("lastcheckok") == 1,
                        )
                    }
                }.getOrDefault(emptyList())
            }
        return streamOptions(station, twins)
    }

    /** Stations within [radiusKm] of a point, for "Near me". */
    suspend fun near(
        lat: Double,
        lon: Double,
        radiusKm: Int = 150,
        limit: Int = 80,
    ) = stations(
        "/json/stations/search",
        "&geo_lat=$lat&geo_long=$lon&geo_distance=${radiusKm * 1000}&limit=$limit&order=votes&reverse=true",
    ).filter { it.lat != null }

    suspend fun countries(): List<RadioFacet> =
        facets("/json/countries?hidebroken=true&order=stationcount&reverse=true") { o ->
            RadioFacet(o.optString("name"), o.optString("iso_3166_1"), o.optInt("stationcount"))
        }.filter { it.code.isNotBlank() }

    suspend fun languages(): List<RadioFacet> =
        facets("/json/languages?hidebroken=true&order=stationcount&reverse=true&limit=300") { o ->
            RadioFacet(o.optString("name"), o.optString("name"), o.optInt("stationcount"))
        }

    /**
     * Genres. Radio Browser's tags are free text, so its most used ones include places ("usa",
     * "united states", "south-america"), languages and words like "music" or "fm". Those are cut
     * here, so the Genres page lists only kinds of music and talk; places and languages have their
     * own pages.
     */
    suspend fun tags(): List<RadioFacet> =
        facets("/json/tags?hidebroken=true&order=stationcount&reverse=true&limit=300") { o ->
            RadioFacet(o.optString("name"), o.optString("name"), o.optInt("stationcount"))
        }.filter { isGenreTag(it.name) }.take(200)

    private suspend fun facets(
        path: String,
        map: (org.json.JSONObject) -> RadioFacet,
    ): List<RadioFacet> {
        val arr = JSONArray(get(path))
        return (0 until arr.length()).map { map(arr.getJSONObject(it)) }.filter { it.name.isNotBlank() }
    }

    /** Tells the directory a station was played (it ranks stations by this) and returns its working URL. */
    suspend fun registerClick(uuid: String): String? =
        runCatching {
            val o = org.json.JSONObject(get("/json/url/${enc(uuid)}"))
            o.optString("url").takeIf { o.optBoolean("ok", true) && it.isNotBlank() }
        }.getOrNull()

    /** Votes for a station, which is how listeners lift good ones in the Popular list. */
    suspend fun vote(uuid: String) {
        runCatching { get("/json/vote/${enc(uuid)}") }
    }

    private companion object {
        const val USER_AGENT = "Goonj/1.0 (+https://github.com/anshuly315/gunjan)"
    }
}

private fun normaliseTag(tag: String): String =
    tag.lowercase(java.util.Locale.ROOT).replace('-', ' ').replace('_', ' ').replace(Regex("\\s+"), " ").trim()

/** Places and languages, by their English names, plus common short forms seen in Radio Browser's tags. */
private val notGenreTags: Set<String> by lazy {
    val en = java.util.Locale.ENGLISH
    val countries = java.util.Locale.getISOCountries().map { java.util.Locale("", it).getDisplayCountry(en) }
    val languages = java.util.Locale.getISOLanguages().map { java.util.Locale(it).getDisplayLanguage(en) }
    val extra =
        listOf(
            "usa", "us", "uk", "u.s.a", "united states", "united states of america", "america",
            "north america", "south america", "latin america", "central america", "europe", "asia",
            "africa", "oceania", "middle east", "caribbean", "scandinavia", "balkan", "world",
            "england", "scotland", "wales", "ireland", "bavaria", "catalonia", "quebec", "california",
            "texas", "new york", "london", "paris", "berlin", "moscow",
            "music", "radio", "fm", "am", "fm radio", "am radio", "online", "online radio", "internet",
            "internet radio", "webradio", "web radio", "stream", "streaming", "station", "local",
            "local radio", "local music", "community", "community radio", "public radio", "public",
            "college radio", "university", "student radio", "various", "variety", "other", "misc",
            "free", "live", "24/7", "non stop", "nonstop", "hd", "128k", "mp3", "aac",
        )
    // "Latin" is a language too, but as a tag it almost always means the music.
    (countries + languages + extra).map(::normaliseTag).filter { it.isNotBlank() && it != "latin" }.toSet()
}

/** True for a tag that names a kind of music or talk, false for a place, a language or filler. */
internal fun isGenreTag(tag: String): Boolean {
    val t = normaliseTag(tag)
    if (t.length < 2 || t in notGenreTags) return false
    // Frequencies and call numbers ("101.1", "98.5 fm").
    if (Regex("^[0-9 .,/]+( ?[a-z]{1,2})?$").matches(t)) return false
    return true
}
