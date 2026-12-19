package io.github.anshuly315.gunjan.radio.data

import android.content.Context
import com.maxrave.domain.data.radio.RadioBrowse
import com.maxrave.domain.data.radio.RadioBrowseProvider
import com.maxrave.domain.data.radio.RadioItem

/**
 * Lets Android Auto (and any other media browser) list favourites, recent and popular stations.
 * Call [install] once at app start; the media service then finds the provider on its own.
 */
object RadioAuto {
    fun install(context: Context) {
        val app = context.applicationContext
        val store = RadioStore(app)
        val api = RadioBrowserApi()
        StreamChoices.install(app)
        // Saved stations get their stream URLs back at once, so a queue restored after a restart
        // plays from the mini player before the Radio tab was ever opened.
        com.maxrave.domain.data.radio.RadioStreams.registerAll(
            (store.favourites.value + store.history.value + store.presets.value.filterNotNull()).associate { com.maxrave.domain.data.radio.RadioStreams.idFor(it.uuid) to StreamChoices.linkFor(it) },
        )
        com.maxrave.domain.data.radio.RadioStreams.registerAll(PodcastUrls.load(context))
        com.maxrave.domain.data.radio.LocalLyrics.reader = { trackId ->
            io.github.anshuly315.gunjan.radio.local.LocalTagEditor.lyrics(app, trackId)
        }
        com.maxrave.domain.data.radio.LocalGain.reader = { trackId ->
            io.github.anshuly315.gunjan.radio.local.LocalTagEditor.replayGain(app, trackId)
        }
        // A station whose link stops working is tried on the directory's other links for it.
        // Streams added by link have no directory entry, so they have nothing to fall back to.
        StationHealthLog.install(context)
        com.maxrave.domain.data.radio.StationHealth.report = { stationId, ok ->
            StationHealthLog.report(stationId.removePrefix(com.maxrave.domain.data.radio.RadioStreams.PREFIX), ok)
        }
        com.maxrave.domain.data.radio.StationFallback.finder = { stationId ->
            val uuid = stationId.removePrefix(com.maxrave.domain.data.radio.RadioStreams.PREFIX)
            if (uuid.startsWith(CustomStreams.UUID_PREFIX)) {
                emptyList()
            } else {
                runCatching { api.streamFallbacks(uuid, com.maxrave.domain.data.radio.RadioStreams.urlFor(stationId)) }.getOrDefault(emptyList())
            }
        }

        fun RadioStation.item() = RadioItem(uuid, name, subtitle, favicon.takeIf { it.startsWith("http") } ?: FallbackArt.uriFor(app, uuid, tags, language), streamUrl)
        RadioBrowse.provider =
            object : RadioBrowseProvider {
                override suspend fun favourites() = store.favourites.value.map { it.item() }

                override suspend fun recent() = store.history.value.take(30).map { it.item() }

                override suspend fun popular() = runCatching { api.popular(40).map { it.item() } }.getOrDefault(emptyList())

                override suspend fun search(query: String) = runCatching { api.search(query, 30).map { it.item() } }.getOrDefault(emptyList())
            }
    }
}
