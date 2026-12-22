package io.github.anshuly315.gunjan.ui.screen.radio

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import org.koin.compose.koinInject
import io.github.anshuly315.gunjan.radio.data.RadioBrowserApi
import io.github.anshuly315.gunjan.radio.data.RadioPlayer
import io.github.anshuly315.gunjan.radio.data.RadioStore
import io.github.anshuly315.gunjan.radio.ui.RadioScreen
import kotlinx.coroutines.flow.firstOrNull
import com.maxrave.domain.utils.toTrack

@Composable
actual fun RadioTabScreen(innerPadding: PaddingValues) {
    val context = LocalContext.current
    val handler: MediaPlayerHandler = koinInject()
    val api = remember { RadioBrowserApi() }
    val store = remember { RadioStore(context) }
    val player = remember(handler) { RadioPlayer(context, handler, api, store).also { it.restoreRegistry() } }
    val localPlayer = remember(handler) { io.github.anshuly315.gunjan.radio.local.LocalPlayer(context, handler) }
    ProvideRadioTheme(warm = true) {
    androidx.compose.runtime.CompositionLocalProvider(io.github.anshuly315.gunjan.radio.ui.LocalBannerSettings provides LocalOpenSettings.current, io.github.anshuly315.gunjan.radio.ui.LocalKhojBar provides LocalTabKhojBar.current) {
    RadioScreen(
        localPlayer = localPlayer,
        api = api,
        store = store,
        player = player,
        modifier = Modifier,
        bottomPadding = innerPadding.calculateBottomPadding() + 120.dp,
    )
    }
    }
}

@Composable
actual fun LocalTabScreen(innerPadding: PaddingValues) {
    val context = LocalContext.current
    val handler: MediaPlayerHandler = koinInject()
    val localPlayer = remember(handler) { io.github.anshuly315.gunjan.radio.local.LocalPlayer(context, handler) }
    ProvideRadioTheme(warm = true, gold = true) {
        androidx.compose.runtime.CompositionLocalProvider(io.github.anshuly315.gunjan.radio.ui.LocalBannerSettings provides LocalOpenSettings.current, io.github.anshuly315.gunjan.radio.ui.LocalKhojBar provides LocalTabKhojBar.current) {
            io.github.anshuly315.gunjan.radio.ui.LocalMusicScreen(
                player = localPlayer,
                bottomPadding = innerPadding.calculateBottomPadding() + 120.dp,
            )
        }
    }
}

/** Radio and Local draw in the app's own colours and follow the Liquid glass setting. */
@Composable
internal fun ProvideRadioTheme(
    warm: Boolean = false,
    // My Music's variant of the warm look: gold accent (its tab colour) and gold/coral/teal glows.
    gold: Boolean = false,
    content: @Composable () -> Unit,
) {
    val scheme = androidx.compose.material3.MaterialTheme.colorScheme
    val dark = io.github.anshuly315.gunjan.ui.theme.LocalIsDarkTheme.current
    val glass = io.github.anshuly315.gunjan.ui.theme.LocalLiquidGlassEnabled.current
    val strength = io.github.anshuly315.gunjan.ui.component.GlassTuning.radioStrength
    val gradient = io.github.anshuly315.gunjan.ui.theme.LocalPageGradient.current != null
    val isAmoled = io.github.anshuly315.gunjan.ui.theme.LocalAmoled.current
    val glows = io.github.anshuly315.gunjan.ui.theme.LocalPageGlows.current
    val theme =
        remember(scheme, dark, glass, strength, gradient, warm, gold, isAmoled, glows) {
            // Radio's warm look: deep warm black in the dark theme, amber accent in both.
            val warmBg = if (dark) androidx.compose.ui.graphics.Color(0xFF0D0907) else androidx.compose.ui.graphics.Color(0xFFFBF5EF)
            val amber =
                if (gold) {
                    if (dark) androidx.compose.ui.graphics.Color(0xFFFFC53D) else androidx.compose.ui.graphics.Color(0xFF9A6200)
                } else if (dark) androidx.compose.ui.graphics.Color(0xFFFFB25E) else androidx.compose.ui.graphics.Color(0xFFB8520F)
            val onAmber =
                if (gold && dark) androidx.compose.ui.graphics.Color(0xFF2A1C02)
                else if (dark) androidx.compose.ui.graphics.Color(0xFF2A1405) else androidx.compose.ui.graphics.Color.White
            io.github.anshuly315.gunjan.radio.ui.RadioTheme(
                // Gradient UI: the app's gradient shows through; the glows still give the glass something to frost.
                bg = if (gradient) androidx.compose.ui.graphics.Color.Transparent else if (warm && !isAmoled) warmBg else scheme.background,
                surface = scheme.surfaceContainerHigh,
                accent = if (warm) amber else scheme.primary,
                onAccent = if (warm) onAmber else scheme.onPrimary,
                // A little closer to the main text than the stock grey: the small hints ("Hold to save or
                // clear", "Empty") were too faint on the warm dark page.
                muted = androidx.compose.ui.graphics.lerp(scheme.onSurfaceVariant, scheme.onSurface, 0.3f),
                ink = scheme.onBackground,
                dark = dark,
                glass = glass,
                glassStrength = strength,
                warm = warm,
                ambient = glows,
                glows =
                    if (gold) {
                        listOf(androidx.compose.ui.graphics.Color(0xFFFFC53D), androidx.compose.ui.graphics.Color(0xFFE66E46), androidx.compose.ui.graphics.Color(0xFF5FC8A8))
                    } else {
                        listOf(androidx.compose.ui.graphics.Color(0xFFFF9A45), androidx.compose.ui.graphics.Color(0xFFC0508F), androidx.compose.ui.graphics.Color(0xFF4F78FF))
                    },
            )
        }
    val search: com.maxrave.domain.repository.SearchRepository = koinInject()
    val youTubeTags: suspend (String) -> List<io.github.anshuly315.gunjan.radio.local.TagSuggestion> = remember(search) { { words -> youTubeTags(search, words) } }
    androidx.compose.runtime.CompositionLocalProvider(
        io.github.anshuly315.gunjan.radio.ui.LocalRadioTheme provides theme,
        io.github.anshuly315.gunjan.radio.ui.LocalYouTubeTags provides youTubeTags,
        content = content,
    )
}

/** YouTube Music's matches for the tag editor. It gives no year, genre or track number. */
private suspend fun youTubeTags(
    search: com.maxrave.domain.repository.SearchRepository,
    words: String,
): List<io.github.anshuly315.gunjan.radio.local.TagSuggestion> {
    val result =
        search.getSearchDataSong(words).firstOrNull {
            it is com.maxrave.domain.utils.Resource.Success || it is com.maxrave.domain.utils.Resource.Error
        }
    if (result == null || result is com.maxrave.domain.utils.Resource.Error) error(result?.message ?: "no answer")
    return result.data.orEmpty().take(8).map { song ->
        val art = song.thumbnails?.lastOrNull()?.url.orEmpty()
        // The size is part of the address ("=w120-h120-l90-rj").
        fun sized(px: Int) = art.replace(Regex("=w\\d+-h\\d+"), "=w$px-h$px")
        io.github.anshuly315.gunjan.radio.local.TagSuggestion(
            source = io.github.anshuly315.gunjan.radio.local.TagSource.YOUTUBE,
            title = song.title.orEmpty(),
            artist = song.artists?.joinToString(", ") { it.name }.orEmpty(),
            album = song.album?.name.orEmpty(),
            artwork = sized(1200),
            thumbnail = sized(300),
        )
    }
}

@Composable
actual fun KhojTabScreen(
    innerPadding: PaddingValues,
    navController: androidx.navigation.NavController,
) {
    val context = LocalContext.current
    val handler: MediaPlayerHandler = koinInject()
    val searchRepository: com.maxrave.domain.repository.SearchRepository = koinInject()
    val searchViewModel: io.github.anshuly315.gunjan.viewModel.SearchViewModel = koinInject()
    val api = remember { RadioBrowserApi() }
    val store = remember { RadioStore(context) }
    val player = remember(handler) { RadioPlayer(context, handler, api, store).also { it.restoreRegistry() } }
    val localPlayer = remember(handler) { io.github.anshuly315.gunjan.radio.local.LocalPlayer(context, handler) }
    val startVoice = remember { io.github.anshuly315.gunjan.ui.component.KhojLaunch.voice.also { io.github.anshuly315.gunjan.ui.component.KhojLaunch.voice = false } }
    val host =
        remember(navController) {
            io.github.anshuly315.gunjan.radio.ui.KhojHost(
                searchYouTube = { q ->
                    val result =
                        searchRepository.getSearchDataSong(q).firstOrNull {
                            it is com.maxrave.domain.utils.Resource.Success || it is com.maxrave.domain.utils.Resource.Error
                        }
                    (result?.data ?: emptyList()).map { song ->
                        io.github.anshuly315.gunjan.radio.ui.KhojRow(
                            title = song.title.orEmpty(),
                            subtitle = listOfNotNull(song.artists?.joinToString(", ") { it.name }, song.album?.name).filter { it.isNotBlank() }.joinToString(" · "),
                            art = song.thumbnails?.lastOrNull()?.url,
                        ) {
                            val track = song.toTrack()
                            searchViewModel.setQueueData(
                                com.maxrave.domain.mediaservice.handler.QueueData.Data(
                                    listTracks = arrayListOf(track),
                                    firstPlayedTrack = track,
                                    playlistId = "RDAMVM${song.videoId}",
                                    playlistName = "\"$q\" in Khoj",
                                    playlistType = com.maxrave.domain.mediaservice.handler.PlaylistType.RADIO,
                                    continuation = null,
                                ),
                            )
                            searchViewModel.loadMediaItem(track, com.maxrave.common.Config.SONG_CLICK)
                        }
                    }
                },
                openYouTube = { q ->
                    navController.navigate(io.github.anshuly315.gunjan.ui.navigation.destination.search.YouTubeSearchDestination(q))
                },
                openSettings = { q ->
                    if (!io.github.anshuly315.gunjan.ui.component.SettingsSheets.openFor(q)) {
                        io.github.anshuly315.gunjan.ui.component.SettingsSearch.query = q ?: ""
                        navController.navigate(io.github.anshuly315.gunjan.ui.navigation.destination.home.SettingsDestination) { launchSingleTop = true }
                    }
                },
            )
        }
    ProvideRadioTheme(warm = true) {
                io.github.anshuly315.gunjan.radio.ui.KhojScreen(
                    localPlayer = localPlayer,
                    radioPlayer = player,
                    api = api,
                    host = host,
                    bottomPadding = innerPadding.calculateBottomPadding() + 120.dp,
                    startVoice = startVoice,
                    back = { navController.navigateUp() },
                )
    }
}
