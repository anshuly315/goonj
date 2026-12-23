package io.github.anshuly315.gunjan

import androidx.compose.ui.input.nestedscroll.nestedScroll
import io.github.anshuly315.gunjan.ui.component.rememberBarScrollConnection
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import io.github.anshuly315.gunjan.expect.ui.toImageBitmap
import io.github.anshuly315.gunjan.expect.ui.toReadableBitmap
import com.materialkolor.ktx.themeColorOrNull
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowSizeClass.Companion.HEIGHT_DP_MEDIUM_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import com.maxrave.common.Config
import com.maxrave.common.LibraryChipType
import com.maxrave.domain.data.player.GenericMediaItem
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.manager.DataStoreManager.Values.TRUE
import com.maxrave.logger.Logger
import io.github.anshuly315.gunjan.expect.Orientation
import io.github.anshuly315.gunjan.expect.currentOrientation
import io.github.anshuly315.gunjan.expect.openUrl
import io.github.anshuly315.gunjan.expect.ui.layerBackdrop
import io.github.anshuly315.gunjan.expect.ui.rememberBackdrop
import io.github.anshuly315.gunjan.extension.copy
import io.github.anshuly315.gunjan.ui.component.AppBottomNavigationBar
import io.github.anshuly315.gunjan.ui.component.AppNavigationRail
import io.github.anshuly315.gunjan.ui.component.DesktopSidebar
import io.github.anshuly315.gunjan.ui.component.LiquidGlassAppBottomNavigationBar
import io.github.anshuly315.gunjan.ui.component.LocalAppDialogOpen
import io.github.anshuly315.gunjan.ui.component.LocalNowPlayingOpen
import io.github.anshuly315.gunjan.ui.component.LocalUserStarted
import io.github.anshuly315.gunjan.ui.icon.ArrowForwardIos
import io.github.anshuly315.gunjan.ui.icon.KeyboardArrowDown
import io.github.anshuly315.gunjan.ui.icon.SimpIcons
import io.github.anshuly315.gunjan.ui.navigation.destination.home.AnalyticsDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.home.HomeDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.LocalDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.home.NotificationDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.home.WrappedDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.LibraryDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.MixForYouDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.list.AlbumDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.list.ArtistDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.list.PlaylistDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.player.FullscreenDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.search.SearchDestination
import io.github.anshuly315.gunjan.ui.navigation.graph.AppNavigationGraph
import io.github.anshuly315.gunjan.ui.screen.MiniPlayer
import io.github.anshuly315.gunjan.ui.screen.player.NowPlayingScreen
import io.github.anshuly315.gunjan.ui.screen.player.NowPlayingScreenContent
import io.github.anshuly315.gunjan.ui.theme.AppTheme
import io.github.anshuly315.gunjan.ui.theme.ForceDarkContent
import io.github.anshuly315.gunjan.ui.theme.desktopPanelDark
import io.github.anshuly315.gunjan.ui.theme.desktopWindowDark
import io.github.anshuly315.gunjan.ui.theme.desktopWindowLight
import io.github.anshuly315.gunjan.ui.theme.fontFamily
import io.github.anshuly315.gunjan.ui.theme.parseThemeColorHex
import io.github.anshuly315.gunjan.ui.theme.typo
import io.github.anshuly315.gunjan.utils.VersionManager
import io.github.anshuly315.gunjan.utils.isAppLinkAvailable
import io.github.anshuly315.gunjan.utils.libraryTabOf
import io.github.anshuly315.gunjan.viewModel.SharedViewModel
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownTypography
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import gunjan.composeapp.generated.resources.Res
import gunjan.composeapp.generated.resources.cancel
import gunjan.composeapp.generated.resources.do_not_show_again
import gunjan.composeapp.generated.resources.download
import gunjan.composeapp.generated.resources.good_night
import gunjan.composeapp.generated.resources.notification
import gunjan.composeapp.generated.resources.settings
import gunjan.composeapp.generated.resources.sleep_timer_off
import gunjan.composeapp.generated.resources.this_app_needs_to_access_your_notification
import gunjan.composeapp.generated.resources.this_link_is_not_supported
import gunjan.composeapp.generated.resources.unknown
import gunjan.composeapp.generated.resources.update_available
import gunjan.composeapp.generated.resources.update_message
import gunjan.composeapp.generated.resources.yes
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class, ExperimentalFoundationApi::class)
@Composable
fun App(
    viewModel: SharedViewModel = koinInject(),
    showDesktopNotificationPermissionDialog: Boolean = false,
    onDismissDesktopNotificationPermissionDialog: (doNotShowAgain: Boolean) -> Unit = {},
    onOpenDesktopNotificationSettings: (doNotShowAgain: Boolean) -> Unit = {},
) {
    val windowSize = currentWindowAdaptiveInfo().windowSizeClass
    val navController = rememberNavController()
    val isDesktopShell = getPlatform() == Platform.Desktop

    val sleepTimerState by viewModel.sleepTimerState.collectAsStateWithLifecycle()
    val nowPlayingData by viewModel.nowPlayingState.collectAsStateWithLifecycle()
    val updateData by viewModel.updateResponse.collectAsStateWithLifecycle()
    val intent by viewModel.intent.collectAsStateWithLifecycle()
    val showNotificationPermissionDialog by viewModel.showNotificationPermissionDialog.collectAsStateWithLifecycle()

    val isLiquidGlassEnabled by viewModel.getEnableLiquidGlass().collectAsStateWithLifecycle(DataStoreManager.FALSE)
    // Analytics only makes sense with local tracking on, so its tab follows that setting.
    val isLocalTrackingEnabled by viewModel.getLocalTrackingEnabled().collectAsStateWithLifecycle(DataStoreManager.FALSE)
    val showAnalyticsTab = isLocalTrackingEnabled == TRUE
    // Mix for you comes from the signed-in YouTube account, so its tab follows the session — the
    // same condition that used to hide the chip inside Library.
    val isYouTubeLoggedIn by viewModel.getYouTubeLoggedIn().collectAsStateWithLifecycle(DataStoreManager.FALSE)
    val showMixForYouTab = true // always visible; its content needs a signed-in YouTube account

    val themeMode by viewModel.getThemeMode().collectAsStateWithLifecycle(DataStoreManager.THEME_MODE_DARK)
    val themeColorSource by viewModel.getThemeColorSource().collectAsStateWithLifecycle(DataStoreManager.THEME_COLOR_DEFAULT)
    val customThemeColorHex by viewModel.getCustomThemeColor().collectAsStateWithLifecycle(DataStoreManager.DEFAULT_THEME_COLOR_HEX)
    // MiniPlayer visibility: derived, never stored.
    //
    // This used to be a rememberSaveable Boolean written by a LaunchedEffect. Two things went
    // wrong with that. The effect only runs AFTER the first composition, so the first frame drew
    // whatever the initial value said — and rememberSaveable RESTORES a previously saved value,
    // so flipping that initial value from true to false changed nothing on a process that had
    // already saved true. The bar therefore showed, hid, and showed again on every start.
    //
    // Reading it straight from nowPlayingData removes both failure modes: there is no first-frame
    // guess to be wrong, and no saved copy to disagree with the source.
    val isShowMiniPlayer by remember {
        derivedStateOf {
            val item = nowPlayingData?.mediaItem
            item != null && item != GenericMediaItem.EMPTY
        }
    }

    // Now playing screen
    var isShowNowPlaylistScreen by rememberSaveable {
        mutableStateOf(false)
    }

    // Fullscreen
    var isInFullscreen by rememberSaveable {
        mutableStateOf(false)
    }

    var isNavBarVisible by rememberSaveable {
        mutableStateOf(true)
    }

    var shouldShowUpdateDialog by rememberSaveable {
        mutableStateOf(false)
    }

    // Every dialog this file raises on its own. Home's launch banner waits until none is up; see
    // LocalAppDialogOpen. (The banner waits for a running update check by itself.)
    val appDialogOpen =
        shouldShowUpdateDialog || showNotificationPermissionDialog ||
            showDesktopNotificationPermissionDialog || sleepTimerState.isDone

    // Set by the first press or wheel scroll anywhere in the app this launch, or by opening Now
    // Playing. A launch banner that has not had its turn yet then waits for a later launch.
    var userStarted by remember {
        mutableStateOf(false)
    }
    LaunchedEffect(isShowNowPlaylistScreen) {
        if (isShowNowPlaylistScreen) userStarted = true
    }

    val hazeState =
        rememberHazeState()

    LaunchedEffect(intent) {
        val intent = intent ?: return@LaunchedEffect
        val data = intent.data
        Logger.d("MainActivity", "onCreate: $data")
        if (data != null) {
            if (data.scheme == "simpmusic" && data.host == "notification") {
                viewModel.setIntent(null)
                navController.navigate(
                    NotificationDestination,
                )
            } else if (data.scheme == "wordbyword" && data.host == "lastfm-auth") {
                // Last.fm sends the user back here after they approve access, carrying the request
                // token: wordbyword://lastfm-auth?token=xxx. The callback is fixed on the API
                // account, which is why the scheme is not "simpmusic".
                val token = data.getQueryParameter("token")
                Logger.d("MainActivity", "Last.fm callback, token present: ${!token.isNullOrEmpty()}")
                viewModel.setIntent(null)
                // Deliberately no navigation: the login screen is almost certainly already open —
                // the browser was opened from it — and navigating would stack a second copy on top
                // of it. The token is handed straight to the shared view model, and the screen
                // closes itself when it sees a session key appear.
                token?.let { viewModel.completeLastfmLogin(it) }
            } else if (data.scheme == "simpmusic" && data.host == "discord-auth") {
                // Discord sends the user back here after they approve SimpMusic (Full builds):
                // simpmusic://discord-auth?code=…&state=…. No navigation, as with Last.fm: the login
                // screen is already open and closes itself once the login is stored.
                Logger.d("MainActivity", "Discord callback, code present: ${!data.getQueryParameter("code").isNullOrEmpty()}")
                viewModel.setIntent(null)
                viewModel.completeDiscordLogin(data.toString())
            } else if (data.host == "simpmusic.org" || data.scheme == "simpmusic") {
                // https://simpmusic.org/app/watch?v=VIDEO_ID
                // https://simpmusic.org/app/playlist?list=PLAYLIST_ID
                // https://simpmusic.org/app/channel/CHANNEL_ID
                // simpmusic://watch?v=VIDEO_ID  (host="watch", no path)
                // simpmusic://playlist?list=PLAYLIST_ID
                // simpmusic://channel/CHANNEL_ID
                val segments = data.pathSegments
                // For simpmusic.org: segments = ["app", "watch"] → appPath = segments[1]
                // For simpmusic://: host IS the appPath (e.g. host="watch"), segments = []
                val appPath =
                    if (data.scheme == "simpmusic") {
                        data.host
                    } else {
                        segments.getOrNull(1)
                    }
                Logger.d("MainActivity", "simpmusic.org deep link, appPath: $appPath")
                // A path added to the when below must also go into APP_LINK_PATHS in AppLinks.kt.
                // Some screens exist only with local tracking on or while signed in to YouTube; see
                // isAppLinkAvailable. Read before setIntent(null): clearing the intent changes this
                // effect's key, and the next frame cancels the effect wherever it is suspended, which
                // would lose a navigation waiting on these reads.
                val localTrackingOn = viewModel.getLocalTrackingEnabled().first() == TRUE
                val youTubeLoggedIn = viewModel.getYouTubeLoggedIn().first() == TRUE
                viewModel.setIntent(null)
                when (appPath) {
                    "watch" -> {
                        data.getQueryParameter("v")?.let { videoId ->
                            viewModel.loadSharedMediaItem(videoId)
                        }
                    }

                    "playlist" -> {
                        data.getQueryParameter("list")?.let { playlistId ->
                            if (playlistId.startsWith("OLAK5uy_")) {
                                navController.navigate(AlbumDestination(browseId = playlistId))
                            } else if (playlistId.startsWith("VL")) {
                                navController.navigate(PlaylistDestination(playlistId = playlistId))
                            } else {
                                navController.navigate(PlaylistDestination(playlistId = "VL$playlistId"))
                            }
                        }
                    }

                    "channel", "c" -> {
                        // simpmusic://channel/UCxxx → segments = ["UCxxx"]
                        // simpmusic.org/app/channel/UCxxx → segments = ["app", "channel", "UCxxx"]
                        val artistId =
                            if (data.scheme == "simpmusic") {
                                segments.firstOrNull()
                            } else {
                                segments.getOrNull(2)
                            }
                        artistId?.let {
                            if (it.startsWith("UC")) {
                                navController.navigate(ArtistDestination(channelId = it))
                            } else {
                                viewModel.makeToast(getString(Res.string.this_link_is_not_supported))
                            }
                        }
                    }

                    "album" -> {
                        data.getQueryParameter("id")?.let { albumId ->
                            navController.navigate(AlbumDestination(browseId = albumId))
                        }
                    }

                    // simpmusic://library                     → the Library tab
                    // simpmusic://library?type=favorite       → one of its collections
                    // Added for the Playlists widget, whose shortcuts have to reach these
                    // screens from the home screen without the app already running.
                    "library" -> {
                        val type = data.getQueryParameter("type")
                        if (type.isNullOrBlank()) {
                            // simpmusic://library?tab=wrapped → the Library tab on one of its chips,
                            // named as LibraryChipType stores them (a launch banner points at Wrapped).
                            val tab = libraryTabOf(data)
                            if (!isAppLinkAvailable(appPath, tab, localTrackingOn, youTubeLoggedIn)) {
                                viewModel.makeToast(getString(Res.string.this_link_is_not_supported))
                            } else {
                                viewModel.requestLibraryTab(tab)
                                navController.navigate(LibraryDestination)
                            }
                        } else {
                            navController.navigate(LibraryDynamicPlaylistDestination(type = type))
                        }
                    }

                    // simpmusic://analytics — added for the launch banners.
                    "analytics" -> {
                        if (isAppLinkAvailable(appPath, null, localTrackingOn, youTubeLoggedIn)) {
                            navController.navigate(AnalyticsDestination)
                        } else {
                            viewModel.makeToast(getString(Res.string.this_link_is_not_supported))
                        }
                    }

                    // simpmusic://taste — the AI taste card, which sits on Your library. A link of its
                    // own rather than library?tab=your_library, so it can say that the card exists only
                    // while local tracking is on.
                    "taste" -> {
                        if (isAppLinkAvailable(appPath, null, localTrackingOn, youTubeLoggedIn)) {
                            viewModel.requestLibraryTab(LibraryChipType.YOUR_LIBRARY)
                            navController.navigate(LibraryDestination)
                        } else {
                            viewModel.makeToast(getString(Res.string.this_link_is_not_supported))
                        }
                    }

                    // simpmusic://recognize — the Quick Settings tile (Android only): Search with the
                    // song recognition sheet open.
                    "recognize" -> {
                        if (isAppLinkAvailable(appPath, null, localTrackingOn, youTubeLoggedIn)) {
                            viewModel.requestSongRecognition(true)
                            // Single top: already on Search, that screen opens the sheet. A second
                            // copy would race the one leaving for the request.
                            navController.navigate(SearchDestination) { launchSingleTop = true }
                        } else {
                            viewModel.makeToast(getString(Res.string.this_link_is_not_supported))
                        }
                    }

                    else -> {
                        viewModel.makeToast(getString(Res.string.this_link_is_not_supported))
                    }
                }
            } else {
                Logger.d("MainActivity", "onCreate: $data")
                when (val path = data.pathSegments.firstOrNull()) {
                    "playlist" -> {
                        data
                            .getQueryParameter("list")
                            ?.let { playlistId ->
                                viewModel.setIntent(null)
                                if (playlistId.startsWith("OLAK5uy_")) {
                                    navController.navigate(
                                        AlbumDestination(
                                            browseId = playlistId,
                                        ),
                                    )
                                } else if (playlistId.startsWith("VL")) {
                                    navController.navigate(
                                        PlaylistDestination(
                                            playlistId = playlistId,
                                        ),
                                    )
                                } else {
                                    navController.navigate(
                                        PlaylistDestination(
                                            playlistId = "VL$playlistId",
                                        ),
                                    )
                                }
                            }
                    }

                    "channel", "c" -> {
                        data.lastPathSegment?.let { artistId ->
                            if (artistId.startsWith("UC")) {
                                viewModel.setIntent(null)
                                navController.navigate(
                                    ArtistDestination(
                                        channelId = artistId,
                                    ),
                                )
                            } else {
                                viewModel.makeToast(
                                    getString(
                                        Res.string.this_link_is_not_supported,
                                    ),
                                )
                            }
                        }
                    }

                    else -> {
                        when {
                            path == "watch" -> data.getQueryParameter("v")
                            data.host == "youtu.be" -> path
                            else -> null
                        }?.let { videoId ->
                            viewModel.loadSharedMediaItem(videoId)
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(updateData) {
        val response = updateData ?: return@LaunchedEffect
        // Only a NEWER release is offered. This used to compare the tags for inequality, which told a
        // build ahead of the latest release (dev, beta) to "update" back down to it, and told every
        // F-Droid-channel user to update on each launch: that channel's tag carries no leading "v".
        if (viewModel.showedUpdateDialog && VersionManager.isUpdate(response)) {
            shouldShowUpdateDialog = true
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    LaunchedEffect(navBackStackEntry) {
        Logger.d("MainActivity", "Current destination: ${navBackStackEntry?.destination?.route}")
        if (navBackStackEntry?.destination?.route?.contains("FullscreenDestination") == true) {
            isShowNowPlaylistScreen = false
        }
        // Wrapped counts as fullscreen for the same reason the video player does: it is a
        // full-bleed reel, and the rail and the mini player would sit on top of the card the user
        // is meant to be reading — and on top of every card captured as a share image.
        isInFullscreen = navBackStackEntry?.destination?.hierarchy?.any {
            it.hasRoute(FullscreenDestination::class) || it.hasRoute(WrappedDestination::class)
        } == true
    }
    LaunchedEffect(showAnalyticsTab) {
        // Turning tracking off removes the Analytics tab, so leaving the user standing on it would
        // strand them on a screen no tab points at anymore.
        if (!showAnalyticsTab &&
            navBackStackEntry?.destination?.hierarchy?.any {
                it.hasRoute(AnalyticsDestination::class)
            } == true
        ) {
            navController.navigate(LocalDestination) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }
    LaunchedEffect(showMixForYouTab) {
        // Same for signing out of YouTube: the Mix for you tab goes away, so nobody may be left
        // standing on a screen that has no mixes to show and no tab pointing at it.
        if (!showMixForYouTab &&
            navBackStackEntry?.destination?.hierarchy?.any {
                it.hasRoute(MixForYouDestination::class)
            } == true
        ) {
            navController.navigate(LocalDestination) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }
    // Every page's vertical scroll folds the phone bar into a circle with the mini player beside
    // it (Zenith's floating bar); scrolling back up, or reaching the top, opens it again.
    val barScroll = rememberBarScrollConnection()
    val isScrolledToTop = !barScroll.isFolded
    // A new page starts with the bar open.
    LaunchedEffect(navBackStackEntry?.destination?.route) { barScroll.expand() }
    val isTablet = isTabletLayout()
    val isTabletLandscape = isTablet && currentOrientation() == Orientation.LANDSCAPE
    // Phones: the mini player and the full player are one panel that grows out of the mini player.
    // Tablets keep the side panel and the sheet; Desktop its own shell.
    val usePlayerPanel = getPlatform() == Platform.Android && !isTablet
    val playerPanel =
        io.github.anshuly315.gunjan.ui.component.rememberPlayerPanelState(
            shown = isShowNowPlaylistScreen && usePlayerPanel,
        ) { isShowNowPlaylistScreen = it }

    val glassStrength by remember(viewModel) { viewModel.getGlassStrength() }.collectAsStateWithLifecycle(0.5f)
    androidx.compose.runtime.SideEffect { io.github.anshuly315.gunjan.ui.component.GlassTuning.strength = glassStrength }
    val appLook by remember(viewModel) { viewModel.getAppLook() }.collectAsStateWithLifecycle(io.github.anshuly315.gunjan.ui.theme.AppLook.GUNJAN)
    val appBackground by remember(viewModel) { viewModel.getAppBackground() }
        .collectAsStateWithLifecycle(io.github.anshuly315.gunjan.ui.theme.AppBackground.PLAIN)
    // Lede's appearance options: font, glass look, animation speed, and the AMOLED tint on glass.
    val appFont by remember(viewModel) { viewModel.getAppFont() }
        .collectAsStateWithLifecycle(io.github.anshuly315.gunjan.ui.theme.AppFont.LOOK)
    val glassLook by remember(viewModel) { viewModel.getGlassLook() }
        .collectAsStateWithLifecycle(io.github.anshuly315.gunjan.ui.theme.GlassLook.LIQUID)
    val motionSpeed by remember(viewModel) { viewModel.getMotionSpeed() }
        .collectAsStateWithLifecycle(io.github.anshuly315.gunjan.ui.theme.MotionSpeed.SYSTEM)
    val cornerStyle by remember(viewModel) { viewModel.getCornerStyle() }
        .collectAsStateWithLifecycle(io.github.anshuly315.gunjan.ui.theme.CornerStyle.ROUND)
    val layoutDensity by remember(viewModel) { viewModel.getLayoutDensity() }
        .collectAsStateWithLifecycle(io.github.anshuly315.gunjan.ui.theme.LayoutDensity.COMFORTABLE)
    androidx.compose.runtime.SideEffect {
        io.github.anshuly315.gunjan.ui.theme.AppCorners.apply(cornerStyle)
        io.github.anshuly315.gunjan.ui.component.GlassTuning.look = glassLook
        io.github.anshuly315.gunjan.ui.component.GlassTuning.amoled =
            appBackground == io.github.anshuly315.gunjan.ui.theme.AppBackground.AMOLED ||
            themeMode == DataStoreManager.THEME_MODE_AMOLED
        io.github.anshuly315.gunjan.ui.theme.AppMotionScale.speed = motionSpeed
    }
    AppTheme(
        appLook = appLook,
        background = appBackground,
        font = appFont,
        layoutDensity = layoutDensity,
        themeMode = themeMode,
        themeColorSource = themeColorSource,
        customThemeColor = parseThemeColorHex(customThemeColorHex),
        artworkThemeColor =
            rememberArtworkThemeColor(
                viewModel,
                enabled =
                    themeColorSource == DataStoreManager.THEME_COLOR_ARTWORK ||
                        themeColorSource == DataStoreManager.THEME_COLOR_ARTWORK_GRADIENT ||
                        appBackground == io.github.anshuly315.gunjan.ui.theme.AppBackground.SONG_GRADIENT,
            ),
        // The setting governs Desktop too, the same as Android: off, every glass surface draws flat.
        liquidGlassEnabled = isLiquidGlassEnabled == TRUE,
    ) {
        io.github.anshuly315.gunjan.ui.component.SettingsSheetsHost()
        // Read inside AppTheme so MaterialTheme reflects the resolved scheme.
        val isLightScheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

        // The desktop shell is a window colour with panels floating on it. The two schemes mirror
        // each other: the window takes the extreme (pure black / pure white) and the panel steps
        // one shade back towards the middle, so the panels read as raised either way.
        val desktopWindow = if (isLightScheme) desktopWindowLight else desktopWindowDark
        val desktopPanel =
            if (isLightScheme) MaterialTheme.colorScheme.surfaceContainer else desktopPanelDark

        // Backdrop base must match the page, so glass over an empty area reads as the page itself.
        // On Desktop the page is the panel: its colour is painted outside the recorded layer, and
        // colorScheme.background carries the seed's hue, which the glass's saturation boost brings out.
        val backdrop = rememberBackdrop(if (isDesktopShell) desktopPanel else MaterialTheme.colorScheme.background)
        // Gradient UI (Android): one gradient behind everything; the Scaffold and the main pages are see-through.
        val pageGradient = if (isDesktopShell) null else io.github.anshuly315.gunjan.ui.theme.LocalPageGradient.current
        CompositionLocalProvider(
            io.github.anshuly315.gunjan.ui.component.LocalPlayerPanel provides if (usePlayerPanel) playerPanel else null,
        ) {
        Scaffold(
            // Watches for userStarted without consuming anything. Dialogs and sheets are windows or
            // layers of their own, so a press inside one (closing the update dialog, say) does not count.
            modifier =
                Modifier
                    .then(
                        if (pageGradient != null) {
                            Modifier.background(androidx.compose.ui.graphics.Brush.verticalGradient(pageGradient))
                        } else {
                            Modifier
                        },
                    ).pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (!userStarted) {
                            val type = awaitPointerEvent(PointerEventPass.Initial).type
                            if (type == PointerEventType.Press || type == PointerEventType.Scroll) {
                                userStarted = true
                            }
                        }
                    }
                },
            containerColor =
                when {
                    isDesktopShell -> desktopWindow
                    pageGradient != null -> androidx.compose.ui.graphics.Color.Transparent
                    else -> MaterialTheme.colorScheme.background
                },
            bottomBar = {
                if (!isTablet) {
                    AnimatedVisibility(
                        isNavBarVisible,
                        enter = fadeIn() + slideInHorizontally(),
                        exit = fadeOut(),
                    ) {
                        // On Android both materials go through the folding bar, which draws the mini
                        // player itself. Desktop keeps the always-open flat bar under its own one.
                        val useFoldingBar = getPlatform() == Platform.Android || isLiquidGlassEnabled == TRUE
                        // A fade behind the floating mini player and tab bar, so a row scrolling into
                        // the gap between them dims into the page instead of showing through as a
                        // stray strip. Clear at the top edge, the page colour by the bar's middle.
                        val pageBottom = pageGradient?.lastOrNull() ?: MaterialTheme.colorScheme.background
                        Column(
                            if (getPlatform() == Platform.Android) {
                                Modifier.background(
                                    androidx.compose.ui.graphics.Brush.verticalGradient(
                                        0f to pageBottom.copy(alpha = 0f),
                                        0.4f to pageBottom.copy(alpha = 0.92f),
                                        1f to pageBottom,
                                    ),
                                )
                            } else {
                                Modifier
                            },
                        ) {
                            AnimatedVisibility(
                                isShowMiniPlayer && !useFoldingBar && isLiquidGlassEnabled == DataStoreManager.FALSE,
                                enter = fadeIn() + slideInHorizontally(),
                                exit = fadeOut(),
                            ) {
                                MiniPlayer(
                                    Modifier
                                        // 56dp card + the 4dp gap below.
                                        .height(60.dp)
                                        .fillMaxWidth()
                                        .padding(
                                            // The bottom bar's own 16dp, so both edges line up.
                                            horizontal = 16.dp,
                                        ).padding(
                                            bottom = 4.dp,
                                        ),
                                    backdrop = backdrop,
                                    navController = navController,
                                    onClick = {
                                        isShowNowPlaylistScreen = true
                                    },
                                    onClose = {
                                        viewModel.stopPlayer()
                                        viewModel.isServiceRunning = false
                                    },
                                )
                            }
                            if (useFoldingBar) {
                                LiquidGlassAppBottomNavigationBar(
                                    navController = navController,
                                    backdrop = backdrop,
                                    viewModel = viewModel,
                                    onOpenNowPlaying = { isShowNowPlaylistScreen = true },
                                    isScrolledToTop = isScrolledToTop,
                                    showAnalyticsTab = showAnalyticsTab,
                                    showMixForYouTab = showMixForYouTab,
                                    liquidGlass = isLiquidGlassEnabled == TRUE,
                                ) { klass ->
                                    viewModel.reloadDestination(klass)
                                }
                            } else {
                                AppBottomNavigationBar(
                                    navController = navController,
                                    showAnalyticsTab = showAnalyticsTab,
                                    showMixForYouTab = showMixForYouTab,
                                ) { klass ->
                                    viewModel.reloadDestination(klass)
                                }
                            }
                        }
                    }
                }
            },
            content = { innerPadding ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .then(
                            if (isLiquidGlassEnabled == TRUE && !isTablet) {
                                Modifier.layerBackdrop(backdrop)
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    val tabletMiniPlayer: @Composable (Modifier) -> Unit = { modifier ->
                        androidx.compose.animation.AnimatedVisibility(
                            visible = isShowMiniPlayer && isTablet && !isInFullscreen,
                            modifier = modifier,
                            enter = fadeIn() + slideInHorizontally(),
                            exit = fadeOut(),
                        ) {
                            MiniPlayer(
                                if (getPlatform() == Platform.Android) {
                                    Modifier
                                        // Glass keeps its 52dp card; the flat one is 56dp.
                                        .height(if (isLiquidGlassEnabled == TRUE) 56.dp else 60.dp)
                                        .fillMaxWidth(0.8f)
                                        .padding(
                                            horizontal = 12.dp,
                                        ).padding(
                                            bottom = 4.dp,
                                        )
                                } else {
                                    // Floating capsule, Apple Music style: a fixed size so it never
                                    // stretches to the window width, and no haze at all — the capsule
                                    // paints its own liquid glass. Layering haze underneath blurs the
                                    // same pixels twice and reads as a dark smear, not glass.
                                    // padding BEFORE height: the other way round the bottom margin
                                    // eats into the 72dp and the capsule ends up 52dp tall.
                                    // 60dp is the floor for this layout: the content row is centred
                                    // on the capsule's axis and the 16dp progress box hangs off the
                                    // bottom, so the height has to cover the taller of the artwork
                                    // (32dp) and the two text lines (~33dp), plus that 16dp, plus a
                                    // gap. Going lower means shrinking the artwork again.
                                    Modifier
                                        .wrapContentWidth()
                                        .padding(bottom = 20.dp)
                                        .height(60.dp)
                                },
                                backdrop = backdrop,
                                navController = navController,
                                // An Android tablet records no backdrop (see layerBackdrop above), so
                                // glass there would only be a tint over the page: draw it solid.
                                glass = getPlatform() != Platform.Android,
                                onClick = {
                                    isShowNowPlaylistScreen = true
                                },
                                onClose = {
                                    viewModel.stopPlayer()
                                    viewModel.isServiceRunning = false
                                },
                                // The page lives in the Now Playing panel, so the panel opens with it.
                                onOpenFullscreenLyrics = {
                                    viewModel.requestFullscreenLyrics()
                                    isShowNowPlaylistScreen = true
                                },
                            )
                        }
                    }
                    Row(
                        Modifier.fillMaxSize(),
                    ) {
                        // Everything left of Now Playing. On Desktop the capsule player sits on the centre of
                        // this whole area, sidebar included, so it lives here rather than in the content panel,
                        // which is both narrower than the capsule and clipped; and the area is what its glass
                        // records, so the part over the sidebar refracts the sidebar instead of nothing.
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        ) {
                            Row(
                                Modifier
                                    .fillMaxSize()
                                    .then(
                                        // The Desktop capsule player's glass refracts this. Off, the capsule
                                        // draws flat and nothing reads the recording, so skip it.
                                        if (isLiquidGlassEnabled == TRUE && isDesktopShell && isTablet && !isInFullscreen) {
                                            Modifier.layerBackdrop(backdrop)
                                        } else {
                                            Modifier
                                        },
                                    ),
                            ) {
                                if (isTablet && !isInFullscreen) {
                                    if (isDesktopShell) {
                                        DesktopSidebar(
                                            navController = navController,
                                            containerColor = desktopPanel,
                                            showAnalyticsTab = showAnalyticsTab,
                                            showMixForYouTab = showMixForYouTab,
                                            // No end padding: the content panel's own 8dp is the gap between the two.
                                            modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp),
                                        ) { klass ->
                                            viewModel.reloadDestination(klass)
                                        }
                                    } else {
                                        AppNavigationRail(
                                            navController = navController,
                                            showAnalyticsTab = showAnalyticsTab,
                                            showMixForYouTab = showMixForYouTab,
                                        ) { klass ->
                                            viewModel.reloadDestination(klass)
                                        }
                                    }
                                }
                                // Desktop only: the content sits in its own rounded panel floating on a
                                // pure black window, Spotify style, while the rail stays flat black
                                // outside it. Phones keep one continuous surface — the inset only reads
                                // as deliberate when there is a window frame around it.
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .weight(1f)
                                        .then(
                                            if (isDesktopShell) {
                                                Modifier
                                                    .padding(8.dp)
                                                    .clip(io.github.anshuly315.gunjan.ui.theme.appRounded(12.dp))
                                                    .background(desktopPanel)
                                            } else {
                                                Modifier
                                            },
                                        ),
                                ) {
                                    Box(
                                        Modifier
                                            .fillMaxSize()
                                            .then(
                                                // Tablets record the capsule's source here; Desktop records it on
                                                // the Row above, which takes in the sidebar as well.
                                                if (isLiquidGlassEnabled == TRUE && !isDesktopShell && isTablet && !isInFullscreen) {
                                                    Modifier.layerBackdrop(backdrop)
                                                } else {
                                                    Modifier
                                                },
                                            ).nestedScroll(barScroll)
                                            .hazeSource(hazeState),
                                    ) {
                                        CompositionLocalProvider(
                                            LocalAppDialogOpen provides appDialogOpen,
                                            LocalNowPlayingOpen provides isShowNowPlaylistScreen,
                                            LocalUserStarted provides userStarted,
                                        ) {
                                            AppNavigationGraph(
                                                innerPadding = innerPadding,
                                                navController = navController,
                                                hideNavBar = {
                                                    isNavBarVisible = false
                                                },
                                                showNavBar = {
                                                    isNavBarVisible = true
                                                },
                                                showNowPlayingSheet = {
                                                    isShowNowPlaylistScreen = true
                                                },
                                                onScrolling = { onTop ->
                                                    if (onTop) barScroll.expand() else barScroll.fold()
                                                },
                                            )
                                        }
                                    }
                                    if (!isDesktopShell) {
                                        tabletMiniPlayer(Modifier.padding(innerPadding).align(Alignment.BottomCenter))
                                    }
                                }
                            }
                            if (isDesktopShell) {
                                tabletMiniPlayer(Modifier.padding(innerPadding).align(Alignment.BottomCenter))
                            }
                        }
                        if (isTablet && isTabletLandscape && !isInFullscreen) {
                            AnimatedVisibility(
                                isShowNowPlaylistScreen,
                                enter = expandHorizontally() + fadeIn(),
                                exit = fadeOut() + shrinkHorizontally(),
                            ) {
                                Row(
                                    Modifier
                                        .fillMaxHeight()
                                        // The width Now Playing has always had: `fillMaxWidth(0.35f)` of what the
                                        // 80dp NavigationRail left in this Row. The rail and the sidebar now sit
                                        // inside the weighted Box, so that share is taken by hand from the Row's
                                        // own width; otherwise it would follow the sidebar. On Desktop it is 8dp
                                        // less, the spacer it no longer has, so the card keeps its exact size.
                                        .layout { measurable, constraints ->
                                            val width =
                                                (
                                                    ((constraints.maxWidth - 80.dp.roundToPx()) * 0.35f).roundToInt() -
                                                        if (isDesktopShell) 8.dp.roundToPx() else 0
                                                ).coerceIn(0, constraints.maxWidth)
                                            val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                                            layout(placeable.width, placeable.height) { placeable.placeRelative(0, 0) }
                                        },
                                ) {
                                    // On Desktop the content panel's own 8dp end padding is already the gap,
                                    // the same 8dp it keeps from the sidebar; a spacer here doubled it.
                                    if (!isDesktopShell) Spacer(Modifier.width(8.dp))
                                    Box(
                                        Modifier
                                            .padding(
                                                innerPadding.copy(
                                                    start = 0.dp,
                                                    top = 0.dp,
                                                    bottom = 0.dp,
                                                ),
                                            ).then(
                                                // Matches the inset of the content panel so the two
                                                // read as a pair of floating cards, not one panel
                                                // with a seam down the middle.
                                                if (isDesktopShell) {
                                                    Modifier.padding(top = 8.dp, end = 8.dp, bottom = 8.dp)
                                                } else {
                                                    Modifier
                                                },
                                            ).clip(
                                                io.github.anshuly315.gunjan.ui.theme.appRounded(12.dp),
                                            ).then(
                                                if (isDesktopShell) {
                                                    Modifier.background(desktopPanel)
                                                } else {
                                                    Modifier
                                                },
                                            ),
                                    ) {
                                        ForceDarkContent {
                                            NowPlayingScreenContent(
                                                navController = navController,
                                                sharedViewModel = viewModel,
                                                isExpanded = true,
                                                dismissIcon = SimpIcons.ArrowForwardIos,
                                            ) {
                                                isShowNowPlaylistScreen = false
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (isShowNowPlaylistScreen && !isTabletLandscape && !usePlayerPanel) {
                    ForceDarkContent {
                        NowPlayingScreen(
                            navController = navController,
                        ) {
                            isShowNowPlaylistScreen = false
                        }
                    }
                }

                if (sleepTimerState.isDone) {
                    Logger.w("MainActivity", "Sleep Timer Done: $sleepTimerState")
                    AlertDialog(
                        properties =
                            DialogProperties(
                                dismissOnBackPress = false,
                                dismissOnClickOutside = false,
                            ),
                        onDismissRequest = {
                            viewModel.stopSleepTimer()
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                viewModel.stopSleepTimer()
                            }) {
                                Text(
                                    stringResource(Res.string.yes),
                                    style = typo().bodySmall,
                                )
                            }
                        },
                        text = {
                            Text(
                                stringResource(Res.string.sleep_timer_off),
                                style = typo().labelSmall,
                            )
                        },
                        title = {
                            Text(
                                stringResource(Res.string.good_night),
                                style = typo().bodySmall,
                            )
                        },
                    )
                }

                if (shouldShowUpdateDialog) {
                    val response = updateData ?: return@Scaffold
                    val file = io.github.anshuly315.gunjan.expect.updateFileFor(response.files)
                    if (response.build != null && file != null) {
                        io.github.anshuly315.gunjan.ui.component.UpdateDialog(response, file) {
                            shouldShowUpdateDialog = false
                            viewModel.showedUpdateDialog = false
                        }
                        return@Scaffold
                    }
                    AlertDialog(
                        properties =
                            DialogProperties(
                                dismissOnBackPress = false,
                                dismissOnClickOutside = false,
                            ),
                        onDismissRequest = {
                            shouldShowUpdateDialog = false
                            viewModel.showedUpdateDialog = false
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    shouldShowUpdateDialog = false
                                    viewModel.showedUpdateDialog = false
                                    openUrl(Config.GUNJAN_RELEASES_URL)
                                },
                            ) {
                                Text(
                                    stringResource(Res.string.download),
                                    style = typo().bodySmall,
                                )
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    shouldShowUpdateDialog = false
                                    viewModel.showedUpdateDialog = false
                                },
                            ) {
                                Text(
                                    stringResource(Res.string.cancel),
                                    style = typo().bodySmall,
                                )
                            }
                        },
                        title = {
                            Text(
                                stringResource(Res.string.update_available),
                                style = typo().labelSmall,
                            )
                        },
                        text = {
                            val formatted =
                                response.releaseTime?.let { input ->
                                    try {
                                        val instant = kotlin.time.Instant.parse(input)
                                        val dateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
                                        dateTime.format(
                                            LocalDateTime.Format {
                                                day()
                                                char(' ')
                                                monthName(MonthNames.ENGLISH_ABBREVIATED)
                                                char(' ')
                                                year()
                                                char(' ')
                                                hour()
                                                char(':')
                                                minute()
                                                char(':')
                                                second()
                                            },
                                        )
                                    } catch (e: Exception) {
                                        stringResource(Res.string.unknown)
                                    }
                                } ?: stringResource(Res.string.unknown)

                            val updateMessage =
                                runBlocking {
                                    getString(
                                        Res.string.update_message,
                                        response.tagName,
                                        formatted,
                                        // values-iw/values-in still carry an old %3$s; Compose Resources indexes
                                        // args without a bounds check, so omitting it crashes the dialog
                                        "",
                                    )
                                }
                            Column(
                                Modifier
                                    .heightIn(
                                        max = 400.dp,
                                    ).verticalScroll(
                                        rememberScrollState(),
                                    ),
                            ) {
                                Text(
                                    text = updateMessage,
                                    style = typo().labelMedium,
                                    modifier =
                                        Modifier.padding(
                                            vertical = 8.dp,
                                        ),
                                )
                                Markdown(
                                    response.body,
                                    typography =
                                        markdownTypography(
                                            h1 = typo().labelLarge,
                                            h2 = typo().labelMedium,
                                            h3 = typo().labelSmall,
                                            text = typo().bodySmall,
                                            bullet = typo().bodySmall,
                                            paragraph = typo().bodySmall,
                                            textLink =
                                                TextLinkStyles(
                                                    SpanStyle(
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Normal,
                                                        fontFamily = fontFamily(),
                                                        textDecoration = TextDecoration.Underline,
                                                    ),
                                                ),
                                        ),
                                )
                            }
                        },
                    )
                }

                if (showNotificationPermissionDialog || showDesktopNotificationPermissionDialog) {
                    var doNotShowAgain by remember { mutableStateOf(false) }
                    val dismissPermissionDialog = {
                        if (showDesktopNotificationPermissionDialog) {
                            onDismissDesktopNotificationPermissionDialog(doNotShowAgain)
                        } else {
                            viewModel.dismissNotificationPermissionDialog(doNotShowAgain)
                        }
                    }
                    AlertDialog(
                        onDismissRequest = {
                            dismissPermissionDialog()
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    if (showDesktopNotificationPermissionDialog) {
                                        onOpenDesktopNotificationSettings(doNotShowAgain)
                                    } else {
                                        viewModel.dismissNotificationPermissionDialog(doNotShowAgain)
                                    }
                                },
                            ) {
                                Text(
                                    stringResource(
                                        if (showDesktopNotificationPermissionDialog) {
                                            Res.string.settings
                                        } else {
                                            Res.string.yes
                                        },
                                    ),
                                    style = typo().bodySmall,
                                )
                            }
                        },
                        dismissButton =
                            if (showDesktopNotificationPermissionDialog) {
                                {
                                    TextButton(onClick = dismissPermissionDialog) {
                                        Text(
                                            stringResource(Res.string.cancel),
                                            style = typo().bodySmall,
                                        )
                                    }
                                }
                            } else {
                                null
                            },
                        title = {
                            Text(
                                stringResource(Res.string.notification),
                                style = typo().labelSmall,
                            )
                        },
                        text = {
                            Column {
                                Text(
                                    stringResource(Res.string.this_app_needs_to_access_your_notification),
                                    style = typo().bodySmall,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier =
                                        Modifier
                                            .clickable { doNotShowAgain = !doNotShowAgain }
                                            .fillMaxWidth(),
                                ) {
                                    Checkbox(
                                        checked = doNotShowAgain,
                                        onCheckedChange = { doNotShowAgain = it },
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        stringResource(Res.string.do_not_show_again),
                                        style = typo().bodySmall,
                                    )
                                }
                            }
                        },
                    )
                }
            },
        )
        // Above the Scaffold, bars included: the panel covers the whole window as it opens.
        if (usePlayerPanel) {
            io.github.anshuly315.gunjan.ui.component.PlayerPanelHost(
                state = playerPanel,
                appIsDark = !isLightScheme,
            ) { isOpen, close ->
                ForceDarkContent {
                    NowPlayingScreenContent(
                        navController = navController,
                        sharedViewModel = viewModel,
                        isExpanded = isOpen,
                        dismissIcon = SimpIcons.KeyboardArrowDown,
                        onDismiss = close,
                    )
                }
            }
        }
        if (io.github.anshuly315.gunjan.expect.ui.VisualizerLauncher.open.value) {
            io.github.anshuly315.gunjan.expect.ui.VisualizerOverlay(
                onClose = { io.github.anshuly315.gunjan.expect.ui.VisualizerLauncher.open.value = false },
            )
        }
        if (io.github.anshuly315.gunjan.expect.ui.VisualizerLauncher.options.value) {
            io.github.anshuly315.gunjan.expect.ui.VisualizerOptionsSheet(
                onDismiss = { io.github.anshuly315.gunjan.expect.ui.VisualizerLauncher.options.value = false },
            )
        }
        }
    }
}


/**
 * The colour the whole app takes on when "Theme colour" is "From the playing song": the cover is
 * quantized and scored the way Material You scores a wallpaper. Loads the cover itself, so it works
 * with the player closed. Eases between songs so a track change glides rather than flashes.
 */
@Composable
private fun rememberArtworkThemeColor(
    viewModel: SharedViewModel,
    enabled: Boolean,
): androidx.compose.ui.graphics.Color? {
    val urlFlow = remember(viewModel) { viewModel.nowPlayingScreenData.map { it.thumbnailURL }.distinctUntilChanged() }
    val url by urlFlow.collectAsStateWithLifecycle(null)
    val context = coil3.compose.LocalPlatformContext.current
    val picked by androidx.compose.runtime.produceState<androidx.compose.ui.graphics.Color?>(null, url, enabled) {
        val u = url
        if (!enabled || u == null) return@produceState
        val color =
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                runCatching {
                    val result =
                        coil3.SingletonImageLoader
                            .get(context)
                            .execute(coil3.request.ImageRequest.Builder(context).data(u).build())
                    (result as? coil3.request.SuccessResult)
                        ?.image
                        ?.toImageBitmap()
                        ?.toReadableBitmap(ARTWORK_SEED_PX, ARTWORK_SEED_PX)
                        ?.themeColorOrNull()
                }.getOrNull()
            }
        if (color != null) value = color
    }
    val animated by androidx.compose.animation.animateColorAsState(
        targetValue = picked ?: androidx.compose.ui.graphics.Color.Transparent,
        animationSpec = androidx.compose.animation.core.tween(800),
        label = "artworkTheme",
    )
    return if (enabled && picked != null) animated else null
}

private const val ARTWORK_SEED_PX = 112

/**
 * Whether the app uses its wide layout (navigation rail, side-panel player). Width alone is not
 * enough on a phone: turned sideways it is 800+dp wide but only ~400dp tall, and the wide layout
 * then squeezed the player into a strip with its controls over the artwork. A phone in landscape
 * keeps the phone layout; Android needs a medium height too, Desktop windows go by width.
 */
@Composable
internal fun isTabletLayout(): Boolean {
    val sizeClass = currentWindowAdaptiveInfo().windowSizeClass
    return sizeClass.isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND) &&
        (getPlatform() == Platform.Desktop || sizeClass.isHeightAtLeastBreakpoint(HEIGHT_DP_MEDIUM_LOWER_BOUND))
}
