package io.github.anshuly315.gunjan.radio.data

import org.json.JSONObject

/** One internet radio station, as served by the Radio Browser directory. */
data class RadioStation(
    val uuid: String,
    val name: String,
    val streamUrl: String,
    val homepage: String = "",
    val favicon: String = "",
    val tags: String = "",
    val country: String = "",
    val countryCode: String = "",
    val language: String = "",
    val codec: String = "",
    val bitrate: Int = 0,
    val votes: Int = 0,
    val isHls: Boolean = false,
    val lat: Double? = null,
    val lon: Double? = null,
    /**
     * When the directory last found the stream working (epoch ms), 0 when not known. Not saved with
     * favourites or history: a saved time only grows stale, so a saved station counts as unknown.
     */
    val lastCheckOk: Long = 0L,
    /** The directory's last check hit a certificate problem on an https stream. */
    val sslError: Boolean = false,
) {
    val subtitle: String
        get() = listOf(shortCountry(country), genre().orEmpty())
            .filter { it.isNotBlank() }
            .joinToString(" · ")

    val quality: String
        get() = listOf(codec.takeIf { it.isNotBlank() }, bitrate.takeIf { it > 0 }?.let { "$it kbps" })
            .filterNotNull()
            .joinToString(" · ")

    fun toJson(): JSONObject =
        JSONObject()
            .put("uuid", uuid).put("name", name).put("url", streamUrl).put("homepage", homepage)
            .put("favicon", favicon).put("tags", tags).put("country", country)
            .put("cc", countryCode).put("lang", language).put("codec", codec)
            .put("bitrate", bitrate).put("votes", votes).put("hls", isHls)
            .also { o ->
                lat?.let { o.put("lat", it) }
                lon?.let { o.put("lon", it) }
            }

    companion object {
        fun fromJson(o: JSONObject): RadioStation =
            RadioStation(
                uuid = o.optString("uuid"),
                name = o.optString("name").trim(),
                streamUrl = o.optString("url"),
                homepage = o.optString("homepage"),
                favicon = o.optString("favicon"),
                tags = o.optString("tags"),
                country = o.optString("country"),
                countryCode = o.optString("cc"),
                language = o.optString("lang"),
                codec = o.optString("codec"),
                bitrate = o.optInt("bitrate"),
                votes = o.optInt("votes"),
                isHls = o.optBoolean("hls"),
                lat = if (o.has("lat")) o.optDouble("lat") else null,
                lon = if (o.has("lon")) o.optDouble("lon") else null,
            )

        /** Parses one entry of the Radio Browser API's own JSON. */
        fun fromApi(o: JSONObject): RadioStation? {
            val url = o.optString("url_resolved").ifBlank { o.optString("url") }
            val uuid = o.optString("stationuuid")
            if (uuid.isBlank() || url.isBlank()) return null
            return RadioStation(
                uuid = uuid,
                name = o.optString("name").trim().ifBlank { "Unnamed station" },
                streamUrl = url,
                homepage = o.optString("homepage"),
                favicon = o.optString("favicon"),
                tags = o.optString("tags"),
                country = o.optString("country"),
                countryCode = o.optString("countrycode"),
                language = o.optString("language"),
                codec = o.optString("codec"),
                bitrate = o.optInt("bitrate"),
                votes = o.optInt("votes"),
                isHls = o.optInt("hls") == 1,
                lat = if (o.isNull("geo_lat")) null else o.optDouble("geo_lat"),
                lon = if (o.isNull("geo_long")) null else o.optDouble("geo_long"),
                lastCheckOk = parseIsoTime(o.optString("lastcheckoktime_iso8601")),
                sslError = o.optInt("ssl_error") == 1,
            )
        }

        /** "2026-12-19T16:20:15Z" as epoch ms; 0 for anything else. */
        internal fun parseIsoTime(text: String): Long =
            runCatching { java.time.Instant.parse(text.trim()).toEpochMilli() }.getOrDefault(0L)
    }
}

/** A country, language or tag with its station count, for the Browse lists. */
data class RadioFacet(
    val name: String,
    val code: String,
    val count: Int,
)

/** Tags that say nothing about the music ("music", "radio", "fm"...). */
internal val NotGenres = setOf("music", "radio", "fm", "am", "online", "internet", "web", "community radio", "public radio", "variety", "various", "misc", "local", "free", "entertainment", "hits")

/** The first of a station's tags that says something about the music. */
fun RadioStation.genre(): String? =
    tags.split(',').map { it.trim() }.firstOrNull { it.isNotBlank() && it.lowercase() !in NotGenres }

/** Radio Browser uses official names ("The United States Of America"); these read better on a tile. */
fun shortCountry(name: String): String =
    when (name.trim().lowercase()) {
        "the united states of america" -> "USA"
        "the united kingdom of great britain and northern ireland" -> "UK"
        "the russian federation" -> "Russia"
        "the netherlands" -> "Netherlands"
        "the philippines" -> "Philippines"
        "korea, republic of", "republic of korea", "the republic of korea" -> "South Korea"
        "iran (islamic republic of)", "the islamic republic of iran" -> "Iran"
        "the united arab emirates" -> "UAE"
        "türkiye" -> "Turkey"
        else -> name.removePrefix("The ").trim()
    }

