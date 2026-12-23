@file:OptIn(ExperimentalMaterial3Api::class)

package io.github.anshuly315.gunjan.ui.screen.player

import androidx.compose.animation.Animatable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.kmpalette.rememberPaletteState
import com.maxrave.common.Config.MAIN_PLAYER
import com.maxrave.common.MERGING_DATA_TYPE
import com.maxrave.domain.extension.isVideo
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.logger.Logger
import io.github.anshuly315.gunjan.Platform
import io.github.anshuly315.gunjan.expect.ui.rememberVideoAspectRatio
import io.github.anshuly315.gunjan.extension.GradientAngle
import io.github.anshuly315.gunjan.extension.GradientOffset
import io.github.anshuly315.gunjan.extension.KeepScreenOn
import io.github.anshuly315.gunjan.extension.getColorFromPalette
import io.github.anshuly315.gunjan.extension.getCoverCardColor
import io.github.anshuly315.gunjan.extension.getScreenSizeInfo
import io.github.anshuly315.gunjan.extension.hsvToColor
import io.github.anshuly315.gunjan.extension.parseTimestampToMilliseconds
import io.github.anshuly315.gunjan.extension.rememberIsInPipMode
import io.github.anshuly315.gunjan.getPlatform
import io.github.anshuly315.gunjan.ui.component.AddLyricsSheet
import io.github.anshuly315.gunjan.utils.toUserLrc
import io.github.anshuly315.gunjan.ui.component.AddToPlaylistModalBottomSheet
import io.github.anshuly315.gunjan.ui.component.FullscreenLyricsContent
import io.github.anshuly315.gunjan.ui.component.FullscreenLyricsSheet
import io.github.anshuly315.gunjan.ui.component.CommentsBottomSheet
import io.github.anshuly315.gunjan.ui.component.InfoPlayerBottomSheet
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.utils.YouTubeLikeStatus
import com.maxrave.domain.utils.toSongEntity
import io.github.anshuly315.gunjan.ui.component.NowPlayingBottomSheet
import io.github.anshuly315.gunjan.ui.component.QueueBottomSheet
import io.github.anshuly315.gunjan.ui.component.QueuePosition
import io.github.anshuly315.gunjan.ui.component.VoteLyricsDialog
import io.github.anshuly315.gunjan.ui.component.YouTubeDislikeState
import io.github.anshuly315.gunjan.ui.icon.KeyboardArrowDown
import io.github.anshuly315.gunjan.ui.icon.SimpIcons
import io.github.anshuly315.gunjan.ui.navigation.destination.home.ListenTogetherDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.LocalDestination
import io.github.anshuly315.gunjan.ui.component.PlayerMenuItem
import io.github.anshuly315.gunjan.ui.icon.AddPhotoAlternate
import io.github.anshuly315.gunjan.ui.icon.Edit
import io.github.anshuly315.gunjan.ui.icon.Info
import io.github.anshuly315.gunjan.ui.icon.Album
import io.github.anshuly315.gunjan.ui.icon.Lyrics
import io.github.anshuly315.gunjan.ui.icon.GraphicEq
import io.github.anshuly315.gunjan.ui.navigation.destination.list.ArtistDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.login.LoginDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.player.FullscreenDestination
import io.github.anshuly315.gunjan.ui.screen.player.content.NowPlayingContentActions
import io.github.anshuly315.gunjan.ui.screen.player.content.NowPlayingContentAppleMusic
import io.github.anshuly315.gunjan.ui.screen.player.content.NowPlayingContentM3Expressive
import io.github.anshuly315.gunjan.ui.screen.player.content.NowPlayingContentSpotify
import io.github.anshuly315.gunjan.ui.screen.player.content.NowPlayingContentState
import io.github.anshuly315.gunjan.ui.screen.player.content.PlayerBackdropColor
import io.github.anshuly315.gunjan.ui.screen.player.content.fullscreenCanvas
import io.github.anshuly315.gunjan.ui.screen.player.content.toAudioQualityLabel
import io.github.anshuly315.gunjan.viewModel.LyricsProvider
import io.github.anshuly315.gunjan.viewModel.NowPlayingBottomSheetUIEvent
import io.github.anshuly315.gunjan.viewModel.NowPlayingBottomSheetViewModel
import io.github.anshuly315.gunjan.viewModel.SharedViewModel
import io.github.anshuly315.gunjan.viewModel.UIEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.abs

private const val TAG = "NowPlayingScreen"

// Desktop's fullscreen lyrics page: in a little slower than out, so opening reads as arriving and
// closing gets out of the way.
private const val FULLSCREEN_LYRICS_ENTER_MS = 300
private const val FULLSCREEN_LYRICS_EXIT_MS = 220

@OptIn(ExperimentalFoundationApi::class)
@ExperimentalMaterial3Api
@Composable
fun NowPlayingScreen(
    sharedViewModel: SharedViewModel = koinInject(),
    navController: NavController,
    onDismiss: () -> Unit = {},
) {
    val coroutineScope = rememberCoroutineScope()
    val sheetState =
        rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
        )

    val hideSheet: () -> Unit = {
        coroutineScope.launch {
            sheetState.hide()
            onDismiss()
        }
    }

    ModalBottomSheet(
        modifier =
            Modifier
                .fillMaxHeight(),
        onDismissRequest = {
            onDismiss()
        },
        containerColor = Color.Black,
        dragHandle = {},
        scrimColor = Color.Black.copy(alpha = .5f),
        sheetState = sheetState,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        shape = RectangleShape,
    ) {
        NowPlayingScreenContent(
            sharedViewModel = sharedViewModel,
            navController = navController,
            isExpanded = sheetState.currentValue == SheetValue.Expanded,
            dismissIcon = SimpIcons.KeyboardArrowDown,
            onDismiss = {
                hideSheet()
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NowPlayingScreenContent(
    sharedViewModel: SharedViewModel = koinInject(),
    mediaPlayerHandler: MediaPlayerHandler = koinInject(),
    navController: NavController,
    isExpanded: Boolean,
    dismissIcon: ImageVector,
    onDismiss: () -> Unit = {},
) {
    val coroutineScope = rememberCoroutineScope()

    // ViewModel State
    val controllerState by sharedViewModel.controllerState.collectAsStateWithLifecycle()
    val screenDataState by sharedViewModel.nowPlayingScreenData.collectAsStateWithLifecycle()
    // The whole page recomposes on every change to this, so it moves in 250 ms steps: 1-2 px on a
    // seek bar, and 4 rebuilds a second instead of 10. The lyric line below and the lyric views
    // read the fine timeline themselves (timelineFlow).
    val timelineState by remember(sharedViewModel) {
        sharedViewModel.timeline
            .map { it.coarse() }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(sharedViewModel.timeline.value.coarse())
    // Audio-delay correction, read here and applied ONLY to the lyric line below. The seek bar and
    // the elapsed-time readout keep the raw position: they report where the player is, while a
    // lyric reports what the ear is hearing, and those two are what the offset separates.
    val lyricsOffsetMs by sharedViewModel.getLyricsOffsetMs().collectAsStateWithLifecycle(0)
    val likeStatus by sharedViewModel.likeStatus.collectAsStateWithLifecycle()
    val isDislikePending by sharedViewModel.isDislikePending.collectAsStateWithLifecycle()
    val castState by sharedViewModel.castState.collectAsStateWithLifecycle()
    // Apple Music style's quality line under the progress bar — see NowPlayingContentState.toAudioQualityLabel.
    val formatState by sharedViewModel.format.collectAsStateWithLifecycle(initialValue = null)

    val shouldShowVideo by sharedViewModel.getVideo.collectAsStateWithLifecycle()
    val translatedVoteState by sharedViewModel.translatedVoteState.collectAsStateWithLifecycle()
    val lyricsVoteState by sharedViewModel.lyricsVoteState.collectAsStateWithLifecycle()
    val isUserLoggedIn by sharedViewModel
        .isUserLoggedInFlow()
        .collectAsStateWithLifecycle(initialValue = false)

    // Which Now Playing style renders the content layer (Settings → Now Playing style).
    // Null until the stored choice is read: guessing a style would flash the wrong layout first.
    val nowPlayingStyle by sharedViewModel
        .getNowPlayingStyle()
        .collectAsStateWithLifecycle<String?>(initialValue = null)

    // Settings → Now Playing → "Scroll long titles" (absent = on), handed to every style's title.
    val coverZoomStore = koinInject<com.maxrave.domain.manager.DataStoreManager>()
    val coverZoom by remember(coverZoomStore) { coverZoomStore.getString(PLAYER_COVER_ZOOM_KEY) }
        .collectAsStateWithLifecycle(initialValue = null)
    val titleScrollStore = koinInject<com.maxrave.domain.manager.DataStoreManager>()
    val titleScroll by remember(titleScrollStore) { titleScrollStore.getString(io.github.anshuly315.gunjan.ui.theme.PLAYER_TITLE_SCROLL_KEY) }
        .collectAsStateWithLifecycle(initialValue = null)

    // Artwork Pager state — Spotify-style horizontal swipe between queue tracks.
    // The pager wraps the Canvas + Thumbnail layers. Controller layout below stays fixed.
    val nowPlayingState by sharedViewModel.nowPlayingState.collectAsStateWithLifecycle()
    val queueDataState by sharedViewModel.getQueueDataState().collectAsStateWithLifecycle()
    val artworkQueue by remember {
        derivedStateOf { queueDataState?.data?.listTracks ?: emptyList() }
    }
    // ⚠️ Use track.videoId (already prefix-stripped at MediaServiceHandlerImpl.kt:386).
    // Do NOT use mediaItem.mediaId — it carries the "Video" prefix for video items.
    val nowPlayingVideoId: String? = nowPlayingState?.track?.videoId
    // The comments sheet reads the id off the media item instead: track is null whenever the item
    // was not in the queue list at the moment it started, and comments exist for every track.
    val commentsVideoId: String? =
        nowPlayingState
            ?.mediaItem
            ?.let { if (it.isVideo()) it.mediaId.removePrefix(MERGING_DATA_TYPE.VIDEO) else it.mediaId }
            ?.takeIf { it.isNotEmpty() }
    // currentOrderIndex() is a plain getter over the player, NOT Compose state, so it is read
    // inside this remember block — whose keys (the queue, and the track now playing) are exactly
    // the two things that can move the player's position. nowPlayingState is published FROM the
    // player's own transition callback, so by the time nowPlayingVideoId changes here the player
    // index has already moved; reading it any earlier would sample the outgoing track.
    val currentOrderIndex by remember(artworkQueue, nowPlayingVideoId) {
        derivedStateOf {
            deriveOrderIndex(
                queue = artworkQueue,
                nowPlayingVideoId = nowPlayingVideoId,
                playerOrderIndex = mediaPlayerHandler.currentOrderIndex(),
            )
        }
    }
    // Single PagerState — the unified ArtworkPager renders BOTH the fullscreen canvas
    // background and the centered square thumbnail in each page, so we don't need two
    // pagers + state mirroring.
    val artworkPagerState =
        rememberPagerState(
            initialPage = currentOrderIndex.coerceAtLeast(0),
            pageCount = { artworkQueue.size.coerceAtLeast(1) },
        )
    var isAnimatingFromPlayer by remember { mutableStateOf(false) }
    var isUserDraggingActive by remember { mutableStateOf(false) }
    // Whether a real finger-drag is waiting to be turned into a seek. See the latch below.
    var pendingUserSwipe by remember { mutableStateOf(false) }

    // Drag detection — `isScrollInProgress` is `true` for both user drags (forwarded
    // by the outer Modifier.scrollable on the Column) and programmatic
    // `animateScrollToPage`. We disambiguate via `isAnimatingFromPlayer`, which we
    // set explicitly around the player → pager animation (try/finally).
    LaunchedEffect(artworkPagerState) {
        snapshotFlow {
            artworkPagerState.isScrollInProgress to isAnimatingFromPlayer
        }.collect { (scrolling, animating) ->
            isUserDraggingActive = scrolling && !animating
            // Latched, and cleared only once a seek has been dispatched for it. settledPage can
            // move for reasons that are NOT a swipe — the pager being composed for the first time,
            // or re-composed after the Apple Music style spent a while on its Queue/Lyrics tab,
            // where the pager does not exist at all and its settledPage stays frozen on the track
            // that was playing when the user left MAIN. Without this latch, coming back from that
            // tab replays a stale page as though it had just been swiped to.
            if (isUserDraggingActive) pendingUserSwipe = true
        }
    }

    // ① Player → Pager: animate to new track when player advances.
    //
    // Keyed on the track ALONE. It used to be keyed on the queue SIZE as well, and a changing key
    // cancels the running effect — including the animateScrollToPage in flight. A cancelled scroll
    // simply stops where it is; nothing snaps it to a page afterwards, because snapping belongs to
    // the gesture path, not to a programmatic scroll. Turning on the radio appends to the queue
    // repeatedly, so the size changed again and again and cut the animation short each time,
    // leaving the pager parked between two pages. The size is still read below — just as a value,
    // not as a trigger; ③ handles the case where the queue shrinks under the current page.
    LaunchedEffect(currentOrderIndex) {
        val target = currentOrderIndex
        if (!isUserDraggingActive &&
            artworkQueue.isNotEmpty() &&
            target in 0 until artworkQueue.size &&
            target != artworkPagerState.currentPage
        ) {
            isAnimatingFromPlayer = true
            try {
                // Animate only a neighbouring page — that is a track change, and the slide IS the
                // feedback. A jump of many pages is not: trimming a radio queue's history drops the
                // current track's index by dozens without changing the track, and animating that
                // flings the pager through dozens of covers to land on the same song.
                if (abs(target - artworkPagerState.currentPage) <= 1) {
                    artworkPagerState.animateScrollToPage(target)
                } else {
                    artworkPagerState.scrollToPage(target)
                }
            } finally {
                isAnimatingFromPlayer = false
            }
        }
    }

    // ② Pager → Player: seek when user settles on a different page.
    // Adjacent (±1) → Next/Previous (preserves crossfade flow on Android).
    // Far skip → playMediaItemInMediaSource (handles unshuffling internally).
    //
    // Keyed on artworkPagerState ALONE — deliberately NOT on currentOrderIndex/queue size, which
    // are read through rememberUpdatedState instead. This effect exists to catch a user SWIPE, and
    // the only thing that moves settledPage is the pager. Re-keying it on the track built a NEW
    // snapshotFlow on every track change, and a new flow's FIRST emission is whatever settledPage
    // happens to hold — distinctUntilChanged has no previous value to suppress it against — so a
    // STALE page was dispatched as though the user had just swiped to it.
    //
    // That is what broke the Apple Music queue: its pager lives inside MAIN, so while QUEUE is on
    // screen the pager is not composed at all and settledPage still points at the previous track.
    // Tapping a row seeked correctly, the track changed, this effect was rebuilt, and it
    // immediately read the stale page — computeSeekAction(previous, current) == Previous — which
    // sent the player straight back to the song that had just been playing.
    // AppleMusicQueueView already uses rememberUpdatedState for exactly this hazard (its offset).
    val latestOrderIndex by rememberUpdatedState(currentOrderIndex)
    val latestQueueSize by rememberUpdatedState(artworkQueue.size)
    LaunchedEffect(artworkPagerState) {
        snapshotFlow { artworkPagerState.settledPage }
            .distinctUntilChanged()
            .collect { settled ->
                if (isAnimatingFromPlayer) return@collect
                // The seek is a response to a SWIPE, so there must have been one. This is what
                // stops the Apple Music queue from being overruled: tapping a row seeks correctly,
                // the track changes, and then this effect would otherwise notice the pager sitting
                // on the old page and "correct" it right back.
                if (!pendingUserSwipe) return@collect
                pendingUserSwipe = false
                val queueSize = latestQueueSize
                val orderIndex = latestOrderIndex
                if (queueSize == 0) return@collect
                if (settled !in 0 until queueSize) return@collect
                if (settled == orderIndex) return@collect

                runCatching {
                    when (val action = computeSeekAction(settled, orderIndex)) {
                        ArtworkSeekAction.Next -> {
                            sharedViewModel.onUIEvent(UIEvent.Next)
                        }
                        // Use SkipToPrevious so a swipe always goes to the previous track —
                        // UIEvent.Previous would seek to 0 of the current track once the
                        // playhead has passed the 3-second mark.
                        ArtworkSeekAction.Previous -> {
                            sharedViewModel.onUIEvent(UIEvent.SkipToPrevious)
                        }
                        is ArtworkSeekAction.Skip -> {
                            mediaPlayerHandler.playMediaItemInMediaSource(action.index)
                        }
                        ArtworkSeekAction.NoOp -> {
                            Unit
                        }
                    }
                }.onFailure { error ->
                    Logger.w(TAG, "ArtworkPager seek failed: ${error.message}")
                }
            }
    }

    // ③ Queue mutation guard — when queue shrinks below currentPage, scroll to last index
    // to avoid IndexOutOfBoundsException during recomposition.
    LaunchedEffect(artworkQueue.size) {
        if (artworkQueue.isNotEmpty() && artworkPagerState.currentPage >= artworkQueue.size) {
            runCatching { artworkPagerState.scrollToPage(artworkQueue.lastIndex) }
        }
    }

    // State
    val isInPipMode = rememberIsInPipMode()

    val mainScrollState = rememberScrollState()

    var showHideMiddleLayout by rememberSaveable {
        mutableStateOf(true)
    }

    var showSheet by rememberSaveable {
        mutableStateOf(false)
    }

    var showFullscreenLyrics by rememberSaveable {
        mutableStateOf(false)
    }
    val fullscreenLyricsRequested by sharedViewModel.fullscreenLyricsRequest.collectAsStateWithLifecycle()
    LaunchedEffect(fullscreenLyricsRequested) {
        if (fullscreenLyricsRequested) {
            showFullscreenLyrics = true
            sharedViewModel.consumeFullscreenLyricsRequest()
        }
    }

    var showQueueBottomSheet by rememberSaveable {
        mutableStateOf(false)
    }
    // A queue row's ⋯ in the Apple Music style, whose queue is a tab of this screen rather than a
    // sheet: its position and the track that was there. The other styles' queue sheet hosts its own.
    var queueMoreFor by remember { mutableStateOf<Pair<Int, Track>?>(null) }
    // The song Add lyrics was opened for, as its id, title and artist. Typing a song's lyrics by hand
    // can outlast the song, and Save must still go to this one; saveable, because a rotation or a
    // theme change recreates the activity mid-typing.
    var addLyricsFor by rememberSaveable { mutableStateOf<List<String>?>(null) }
    var chooseLyricsFor by rememberSaveable { mutableStateOf<List<String>?>(null) }
    // videoId, title, artist and the lyrics as LRC, while Edit lyrics is open.
    var editLyricsFor by rememberSaveable { mutableStateOf<List<String>?>(null) }

        var showInfoBottomSheet by rememberSaveable {
        mutableStateOf(false)
    }

    var showCommentsSheet by rememberSaveable {
        mutableStateOf(false)
    }
    var commentDraft by rememberSaveable { mutableStateOf("") }

    var showVoteDialog by rememberSaveable {
        mutableStateOf(false)
    }

    // NEW: Add to Playlist state
    var showAddToPlaylistDirectly by rememberSaveable {
        mutableStateOf(false)
    }

    var shouldShowToolbar by remember {
        mutableStateOf(false)
    }

    // Palette state
    val paletteState = rememberPaletteState()

    // Starts from the colour this song's cover gave last time the player was open, so reopening the
    // player does not flash black and then fade to the cover colour (design audit 2026-12-21).
    val startColor =
        remember {
            Animatable(PlayerColorMemory.colorFor(screenDataState.thumbnailURL) ?: Color.Black)
        }
    val endColor =
        remember {
            Animatable(Color.Black)
        }
    val gradientOffset by remember {
        mutableStateOf(GradientOffset(GradientAngle.CW135))
    }

    // The cards under the player; null until this cover's palette is ready.
    var coverCardColor by remember { mutableStateOf<Color?>(null) }
    var spotShadowColor by remember {
        mutableStateOf(Color.White)
    }

    LaunchedEffect(screenDataState) {
        Logger.d(TAG, "ScreenDataState: $screenDataState")
        // Only a canvas that fills the page replaces it; animated artwork sits at its top.
        showHideMiddleLayout = screenDataState.fullscreenCanvas() == null
    }

    // Palette generation lives in its own NEVER-restarting effect. Keyed on screenDataState it
    // was cancelled mid-generate every time ANOTHER field of the data class arrived (canvasData,
    // lyrics, songInfo), and kmpalette parks on Loading when generate() is cancelled — palette
    // stays null, startColor stays black, and the M3E style falls back to the app seed (the
    // "canvas songs are always cyan" bug). Canvas songs hit this deterministically because the
    // canvas fetch always lands after the artwork bitmap.
    LaunchedEffect(Unit) {
        snapshotFlow { screenDataState.bitmap }
            .filterNotNull()
            .distinctUntilChanged()
            .collectLatest {
                paletteState.generate(it)
            }
    }

    LaunchedEffect(Unit) {
        snapshotFlow { paletteState.palette }
            .distinctUntilChanged()
            .collectLatest {
                it.getCoverCardColor()?.let { color -> coverCardColor = color }
                spotShadowColor = it.getColorFromPalette()
                if (it != null) PlayerColorMemory.store(screenDataState.thumbnailURL, it.getColorFromPalette())
                startColor.animateTo(it.getColorFromPalette())
                // Lands on the same backdrop colour the fade and the area below the gradient
                // use, so the palette ramp resolves into the surface instead of a black patch.
                endColor.animateTo(PlayerBackdropColor)
            }
    }

    LaunchedEffect(spotShadowColor) {
        Logger.d(TAG, "spotShadowColor: $spotShadowColor")
    }

    var isSliding by rememberSaveable {
        mutableStateOf(false)
    }
    var sliderValue by rememberSaveable {
        mutableFloatStateOf(0f)
    }
    LaunchedEffect(key1 = timelineState, key2 = isSliding) {
        if (!isSliding) {
            sliderValue =
                if (timelineState.total > 0L) {
                    timelineState.current.toFloat() * 100 / timelineState.total.toFloat()
                } else {
                    0f
                }
        }
    }

    // Crossfade: RGB rainbow color cycling when transitioning between tracks. Runs ONLY while a
    // crossfade is on: it is read here, at the top of the page, so an always-running hue rebuilt
    // the whole player every frame (measured on the phone: ~65 frames/s with nothing moving).
    val rainbowHue = remember { Animatable(0f) }
    LaunchedEffect(timelineState.isCrossfading) {
        if (timelineState.isCrossfading) {
            while (true) {
                rainbowHue.snapTo(0f)
                rainbowHue.animateTo(360f, tween(1000, easing = LinearEasing))
            }
        } else {
            rainbowHue.snapTo(0f)
        }
    }
    val rainbowColor = if (timelineState.isCrossfading) hsvToColor(rainbowHue.value, 1f, 1f) else Color.White
    val sliderTrackColor by animateColorAsState(
        targetValue = if (timelineState.isCrossfading) rainbowColor else Color.White,
        animationSpec = tween(300),
        label = "sliderCrossfadeColor",
    )

    // Show ControlLayout Or Show Artist Badge
    var showHideControlLayout by rememberSaveable {
        mutableStateOf(true)
    }
    val controlLayoutAlpha: Float by animateFloatAsState(
        targetValue = if (showHideControlLayout) 1f else 0f,
        animationSpec =
            tween(
                durationMillis = 500,
                easing = LinearEasing,
            ),
        label = "ControlLayoutAlpha",
    )

    var showHideJob by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(key1 = showHideJob) {
        if (!showHideJob) {
            delay(5000)
            if (mainScrollState.value == 0) showHideControlLayout = false
            showHideJob = true
        }
    }

    LaunchedEffect(Unit) {
        snapshotFlow {
            screenDataState
        }.distinctUntilChangedBy {
            it.canvasData?.url
        }.collectLatest {
            if (it.fullscreenCanvas() != null && mainScrollState.value == 0) {
                showHideJob = false
            } else {
                showHideJob = true
                showHideControlLayout = true
            }
        }
    }

    LaunchedEffect(key1 = showHideControlLayout) {
        if (showHideControlLayout && screenDataState.fullscreenCanvas() != null && mainScrollState.value == 0) {
            showHideJob = false
        }
    }

    LaunchedEffect(Unit) {
        snapshotFlow { mainScrollState.value }
            .distinctUntilChanged()
            .collect {
                if (it > 0 && !showHideControlLayout && screenDataState.fullscreenCanvas() != null) {
                    showHideJob = true
                    showHideControlLayout = true
                } else if (showHideControlLayout && it == 0 && screenDataState.fullscreenCanvas() != null) {
                    showHideJob = false
                }
            }
    }

    var currentLyricLineIndex by rememberSaveable {
        mutableIntStateOf(-1)
    }

    // Canvas subtitle sync
    LaunchedEffect(screenDataState.lyricsData?.lyrics, lyricsOffsetMs) {
        // The fine timeline, not the stepped one the page uses, so a line lands on its beat.
        sharedViewModel.timeline.collect { fineTimeline ->
            val lyrics = screenDataState.lyricsData?.lyrics
            if (lyrics == null || lyrics.syncType == "UNSYNCED" || lyrics.syncType == null) {
                currentLyricLineIndex = -1
                return@collect
            }
            val lines = lyrics.lines ?: return@collect
            val translatedLines =
                screenDataState.lyricsData
                    ?.translatedLyrics
                    ?.first
                    ?.lines
            // What the ear is hearing right now, which is what a lyric answers to. Keyed on the offset
            // as well so dragging the setting while paused still moves the line.
            val nowMs = fineTimeline.current - lyricsOffsetMs
            if (nowMs > 0L) {
                lines.indices.forEach { i ->
                    val startTimeMs = lines[i].startTimeMs.toLongOrNull() ?: 0L
                    val endTimeMs =
                        if (i < lines.size - 1) {
                            lines[i + 1].startTimeMs.toLongOrNull() ?: 0L
                        } else {
                            startTimeMs + 60000
                        }
                    if (nowMs in startTimeMs..endTimeMs) {
                        currentLyricLineIndex = i
                    }
                }
                if (lines.isNotEmpty() &&
                    nowMs in 0..(lines.getOrNull(0)?.startTimeMs?.toLongOrNull() ?: 0L)
                ) {
                    currentLyricLineIndex = -1
                }
            } else {
                currentLyricLineIndex = -1
            }
        }
    }

    if (screenDataState.lyricsData != null && controllerState.isPlaying) {
        KeepScreenOn()
    }
    // A phone file's heart is My Music › Favourites and a station's is Radio › Favourites; only a
    // YouTube song (and a podcast episode) keeps the app's own like. Every style reads isLiked and
    // sends ToggleLike, so swapping both here covers all of them at once.
    val sourceFavourite = io.github.anshuly315.gunjan.ui.screen.radio.rememberSourceFavourite(commentsVideoId)
    val isYouTubeItem =
        io.github.anshuly315.gunjan.ui.screen.player.content.playSourceOf(commentsVideoId) ==
            io.github.anshuly315.gunjan.ui.screen.player.content.PlaySource.YOUTUBE
    val state =
        NowPlayingContentState(
            screenData = screenDataState,
            controllerState = sourceFavourite?.let { controllerState.copy(isLiked = it.isFavourite) } ?: controllerState,
            timelineState = timelineState,
            timelineFlow = sharedViewModel.timeline,
            likeStatus = likeStatus == YouTubeLikeStatus.LIKE,
            castState = castState,
            shouldShowVideo = shouldShowVideo,
            // Only gates the "add to YouTube liked" button, which means nothing off YouTube.
            isUserLoggedIn = isUserLoggedIn && isYouTubeItem,
            artworkQueue = artworkQueue,
            currentOrderIndex = currentOrderIndex,
            artworkPagerState = artworkPagerState,
            startColor = startColor,
            endColor = endColor,
            spotShadowColor = spotShadowColor,
            coverCardColor = coverCardColor,
            gradientOffset = gradientOffset,
            sliderTrackColor = sliderTrackColor,
            sliderValue = sliderValue,
            currentLyricLineIndex = currentLyricLineIndex,
            showControlLayout = showHideControlLayout,
            controlLayoutAlpha = controlLayoutAlpha,
            showHideMiddleLayout = showHideMiddleLayout,
            shouldShowToolbar = shouldShowToolbar,
            isInPipMode = isInPipMode,
            mainScrollState = mainScrollState,
            isExpanded = isExpanded,
            dismissIcon = dismissIcon,
            audioQualityLabel = formatState.toAudioQualityLabel(),
            lyricsOffsetMs = lyricsOffsetMs.toLong(),
            videoAspectRatio = rememberVideoAspectRatio(MAIN_PLAYER) ?: 16f / 9,
            videoId = commentsVideoId,
            commentsAvailable = !com.maxrave.domain.data.radio.RadioStreams.isRadio(commentsVideoId),
        )
    // "Choose lyrics" for the song playing; null for stations (nothing to search) and before a song loads.
    val chooseLyrics: (() -> Unit)? =
        nowPlayingState
            ?.songEntity
            ?.takeIf { com.maxrave.domain.data.radio.RadioStreams.isSong(it.videoId) }
            ?.let { song ->
                {
                    chooseLyricsFor =
                        arrayListOf(
                            song.videoId,
                            song.title,
                            song.artistName?.joinToString(", ").orEmpty(),
                            (song.durationSeconds.takeIf { it > 0 } ?: (timelineState.total / 1000).toInt()).toString(),
                        )
                }
            }
    var showCoverMenu by remember { mutableStateOf(false) }
    val goToLocalTab: () -> Unit = {
        onDismiss()
        navController.navigate(LocalDestination) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val requestPhonePage = io.github.anshuly315.gunjan.ui.screen.radio.rememberPhonePageRequest()
    // A phone song's album or artist page in My Music.
    val openPhonePage: (String, Boolean) -> Unit = { trackId, artist ->
        coroutineScope.launch { if (requestPhonePage(trackId, artist)) goToLocalTab() }
    }
    val actions =
        NowPlayingContentActions(
            onUIEvent = { event ->
                if (event == UIEvent.ToggleLike && sourceFavourite != null) sourceFavourite.toggle() else sharedViewModel.onUIEvent(event)
            },
            onSeekToQueueIndex = { index ->
                mediaPlayerHandler.playMediaItemInMediaSource(index)
            },
            // Without this the cards keep the colour of a cover that is gone.
            onArtworkMissing = { coverCardColor = Color(0xFF2A2A30) },
            onArtworkBitmap = { sharedViewModel.setBitmap(it) },
            onSliderChange = { newValue ->
                isSliding = true
                sliderValue = newValue
            },
            onSliderChangeFinished = {
                isSliding = false
                sharedViewModel.onUIEvent(
                    UIEvent.UpdateProgress(sliderValue),
                )
            },
            onToggleControls = {
                showHideJob = true
                showHideControlLayout = !showHideControlLayout
            },
            onNavigateToAlbum = {
                val song = sharedViewModel.nowPlayingState.value?.songEntity
                val id = song?.videoId
                when {
                    com.maxrave.domain.data.radio.RadioStreams.isStation(id) -> showInfoBottomSheet = true
                    com.maxrave.domain.data.radio.RadioStreams.isPhoneSong(id) -> openPhonePage(id.orEmpty(), false)
                    song?.albumId.isNullOrEmpty() ->
                        multiplatform.network.cmptoast.showToast("This one has no album", multiplatform.network.cmptoast.ToastGravity.Bottom)
                    else ->
                        song?.albumId?.let { albumId ->
                            onDismiss()
                            navController.navigate(
                                io.github.anshuly315.gunjan.ui.navigation.destination.list
                                    .AlbumDestination(browseId = albumId),
                            )
                        }
                }
            },
            onNavigateToArtist = {
                val song = sharedViewModel.nowPlayingState.value?.songEntity
                if (com.maxrave.domain.data.radio.RadioStreams.isPhoneSong(song?.videoId)) {
                    openPhonePage(song?.videoId.orEmpty(), true)
                } else {
                (
                    song?.artistId?.firstOrNull()?.takeIf { it.isNotEmpty() }
                        ?: screenDataState.songInfoData?.authorId
                )?.let { channelId ->
                    onDismiss()
                    navController.navigate(
                        ArtistDestination(
                            channelId = channelId,
                        ),
                    )
                }
                }
            },
            onOpenListenTogether = {
                onDismiss()
                navController.navigate(ListenTogetherDestination)
            },
            onAddToYouTubeLiked = { sharedViewModel.addToYouTubeLiked() },
            onShowMoreSheet = { showSheet = true },
            onShowCoverMenu = { showCoverMenu = true },
            onShowQueue = { showQueueBottomSheet = true },
            onShowInfo = { showInfoBottomSheet = true },
            onShowAddToPlaylist = { showAddToPlaylistDirectly = true },
            onShowComments = {
                commentDraft = ""
                showCommentsSheet = true
            },
            onWriteComment = { draft ->
                commentDraft = draft
                showCommentsSheet = true
            },
            // The Lyrics button in every layout: the lyrics when there are some, else "Choose lyrics".
            onShowFullscreenLyrics = {
                val choose = chooseLyrics
                if (screenDataState.lyricsData == null && choose != null) choose() else showFullscreenLyrics = true
            },
            onShowVoteDialog = { showVoteDialog = true },
            onLyricsOffsetChange = { sharedViewModel.setLyricsOffsetMs(it) },
            onEnterFullscreenVideo = {
                onDismiss()
                navController.navigate(FullscreenDestination)
            },
            onDismiss = onDismiss,
            onToolbarVisibilityChange = { shouldShowToolbar = it },
            onMoveQueueItem = { from, to ->
                coroutineScope.launch {
                    mediaPlayerHandler.swap(from, to)
                }
            },
            onRemoveQueueItem = { index ->
                mediaPlayerHandler.removeMediaItem(index)
            },
            onQueueItemMore = { index, track -> queueMoreFor = index to track },
        )

    // Below `state`/`actions`: the landscape lyrics layout renders the current style's own track row
    // and playback controls, so it takes the same contract the style content does.
    if (showFullscreenLyrics) {
        if (getPlatform() == Platform.Desktop) {
            // Desktop's Now Playing is a side panel, not a sheet, so the page opens as a Popup over
            // the whole window — the custom title bar included. A Popup that stops below the bar
            // leaves the bar outside it, and a focusable Popup dismisses on any press outside
            // itself, so a click on the bar used to close the page.
            val windowSize = LocalWindowInfo.current.containerSize
            val density = LocalDensity.current
            // DesktopApp makes the window transparent and clips its content to 12dp corners exactly
            // when it draws the custom title bar (both macOS-only). A Popup is a layer of its own
            // that clip never reaches, so the page rounds itself. getScreenSizeInfo() subtracts that
            // same bar, which makes the height difference the one signal commonMain can read.
            val windowIsRounded = windowSize.height > getScreenSizeInfo().hPX
            val popupPositionProvider =
                remember {
                    object : PopupPositionProvider {
                        override fun calculatePosition(
                            anchorBounds: IntRect,
                            windowSize: IntSize,
                            layoutDirection: LayoutDirection,
                            popupContentSize: IntSize,
                        ): IntOffset = IntOffset.Zero
                    }
                }
            // A Popup appears in a single frame, which reads as a flash over the whole window. The
            // page fades and scales in instead, and a close plays the reverse first: the flag only
            // drops once the exit has finished, or the Popup would leave mid-animation.
            val pageVisibility = remember { MutableTransitionState(false).apply { targetState = true } }
            val closePage = { pageVisibility.targetState = false }
            LaunchedEffect(pageVisibility.currentState, pageVisibility.isIdle) {
                if (pageVisibility.isIdle && !pageVisibility.currentState) {
                    showFullscreenLyrics = false
                }
            }
            Popup(
                popupPositionProvider = popupPositionProvider,
                onDismissRequest = closePage,
                properties = PopupProperties(focusable = true),
            ) {
                AnimatedVisibility(
                    visibleState = pageVisibility,
                    enter =
                        fadeIn(tween(FULLSCREEN_LYRICS_ENTER_MS)) +
                            scaleIn(tween(FULLSCREEN_LYRICS_ENTER_MS, easing = FastOutSlowInEasing), initialScale = 0.96f),
                    exit =
                        fadeOut(tween(FULLSCREEN_LYRICS_EXIT_MS)) +
                            scaleOut(tween(FULLSCREEN_LYRICS_EXIT_MS, easing = FastOutSlowInEasing), targetScale = 0.96f),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(
                                    with(density) { windowSize.width.toDp() },
                                    with(density) { windowSize.height.toDp() },
                                ).then(
                                    if (windowIsRounded) Modifier.clip(io.github.anshuly315.gunjan.ui.theme.appRounded(12.dp)) else Modifier,
                                ),
                    ) {
                        FullscreenLyricsContent(
                            sharedViewModel = sharedViewModel,
                            navController = navController,
                            color = startColor.value,
                            state = state,
                            actions = actions,
                            nowPlayingStyle = nowPlayingStyle ?: DataStoreManager.NOW_PLAYING_STYLE_APPLE_MUSIC,
                            onDismiss = closePage,
                        )
                    }
                }
            }
        } else {
            FullscreenLyricsSheet(
                sharedViewModel = sharedViewModel,
                navController = navController,
                color = startColor.value,
                state = state,
                actions = actions,
                nowPlayingStyle = nowPlayingStyle ?: DataStoreManager.NOW_PLAYING_STYLE_APPLE_MUSIC,
            ) {
                showFullscreenLyrics = false
            }
        }
    }

    // Declared AFTER the lyrics host on purpose. A rotation recreates the activity, so every open
    // sheet re-enters composition in one pass and attaches in declaration order: the landscape
    // lyrics page opens these same sheets (more, queue, add to playlist) on top of itself, and
    // declaring them first would bury them under the page after the device is turned.
    var tagEditTrackId by remember { mutableStateOf<String?>(null) }
    var tagEditCover by remember { mutableStateOf(false) }
    // The player is always dark, its sheets are not: they follow the app's theme.
    io.github.anshuly315.gunjan.ui.theme.AppThemeContent {
    tagEditTrackId?.let { io.github.anshuly315.gunjan.ui.screen.radio.LocalTagEditorHost(it, tagEditCover) { tagEditTrackId = null } }
    if (showCoverMenu) {
        val id = nowPlayingState?.songEntity?.videoId
        val streams = com.maxrave.domain.data.radio.RadioStreams
        io.github.anshuly315.gunjan.ui.component.CoverMenu(
            picture = screenDataState.bitmap,
            fallback = { modifier ->
                androidx.compose.foundation.Image(
                    io.github.anshuly315.gunjan.ui.component.rememberHolderPainter(square = true),
                    null,
                    modifier,
                )
            },
            title = screenDataState.nowPlayingTitle,
            coverItems =
                if (id != null && streams.isPhoneSong(id)) {
                    listOf(
                        PlayerMenuItem(SimpIcons.AddPhotoAlternate, "Change cover") {
                            tagEditCover = true
                            tagEditTrackId = id
                        },
                    )
                } else {
                    emptyList()
                },
            groups =
                listOf(
                    buildList {
                        if (id != null && streams.isPhoneSong(id)) {
                            add(
                                PlayerMenuItem(SimpIcons.Edit, "Edit tags") {
                                    tagEditCover = false
                                    tagEditTrackId = id
                                },
                            )
                        }
                        if (streams.isStation(id)) {
                            add(PlayerMenuItem(SimpIcons.Info, "Stream info") { showInfoBottomSheet = true })
                        } else if (streams.isPhoneSong(id) || !nowPlayingState?.songEntity?.albumId.isNullOrEmpty()) {
                            add(PlayerMenuItem(SimpIcons.Album, "Go to album") { actions.onNavigateToAlbum() })
                        }
                        if (streams.isSong(id)) add(PlayerMenuItem(SimpIcons.Lyrics, "Lyrics") { actions.onShowFullscreenLyrics() })
                        if (io.github.anshuly315.gunjan.expect.ui.visualizerSupported) {
                            add(
                                PlayerMenuItem(SimpIcons.GraphicEq, "Visualizer") {
                                    io.github.anshuly315.gunjan.expect.ui.VisualizerLauncher.options.value = true
                                },
                            )
                        }
                    },
                ),
            onDismiss = { showCoverMenu = false },
        )
    }
    if (showSheet) {
        NowPlayingBottomSheet(
            asCard = true,
            onEditLocalTags = {
                tagEditCover = false
                tagEditTrackId = it
            },
            onShowInfo = { showInfoBottomSheet = true },
            onOpenEffects = {
                io.github.anshuly315.gunjan.ui.component.SettingsSheets.open = io.github.anshuly315.gunjan.ui.component.SettingsSheet.SOUND
            },
            onEditLyrics =
                nowPlayingState
                    ?.songEntity
                    ?.takeIf { com.maxrave.domain.data.radio.RadioStreams.isSong(it.videoId) }
                    ?.let { song ->
                        screenDataState.lyricsData?.lyrics?.takeIf { !it.lines.isNullOrEmpty() }?.let { lyrics ->
                            {
                                editLyricsFor =
                                    arrayListOf(
                                        song.videoId,
                                        song.title,
                                        song.artistName?.joinToString(", ").orEmpty(),
                                        lyrics.toUserLrc(),
                                    )
                            }
                        }
                    },
            onDismiss = {
                showSheet = false
            },
            navController = navController,
            onNavigateToOtherScreen = {
                onDismiss()
            },
            song = null, // Auto set now playing
            setSleepTimerEnable = true,
            changeMainLyricsProviderEnable = true,
            // Offered only once every provider and the offline cache came back empty for this song.
            onAddLyrics =
                nowPlayingState
                    ?.songEntity
                    ?.takeIf { screenDataState.lyricsNotFound && screenDataState.lyricsData == null }
                    ?.let { song ->
                        { addLyricsFor = arrayListOf(song.videoId, song.title, song.artistName?.joinToString(", ").orEmpty()) }
                    },
            onChooseLyrics = chooseLyrics,
            youTubeDislike =
                when {
                    !isUserLoggedIn -> null
                    likeStatus == YouTubeLikeStatus.DISLIKE -> YouTubeDislikeState.DISLIKED
                    isDislikePending -> YouTubeDislikeState.DISLIKING
                    else -> YouTubeDislikeState.DISLIKE
                },
            onYouTubeDislike = { videoId -> sharedViewModel.addToYouTubeDisliked(videoId) },
            // A phone file gets the Local tab's own menu (podcast episodes keep this one).
            localTrackId =
                commentsVideoId?.takeIf { it.startsWith("radio:local-") && !it.startsWith("radio:local-pod-") },
            onGoToLocal = goToLocalTab,
        )
    }

    if (showQueueBottomSheet) {
        QueueBottomSheet(
            onDismiss = {
                showQueueBottomSheet = false
            },
            navController = navController,
            onNavigateToOtherScreen = {
                showQueueBottomSheet = false
                onDismiss()
            },
        )
    }

    queueMoreFor?.let { (index, track) ->
        NowPlayingBottomSheet(
            onDismiss = { queueMoreFor = null },
            navController = navController,
            song = track.toSongEntity(),
            queuePosition = QueuePosition(index, track.videoId),
            onNavigateToOtherScreen = { onDismiss() },
        )
    }

    if (showInfoBottomSheet) {
        InfoPlayerBottomSheet(
            onDismiss = {
                showInfoBottomSheet = false
            },
        )
    }

    if (showCommentsSheet) {
        val videoId = commentsVideoId
        if (videoId == null) {
            // Nothing is playing: drop the request rather than open it on whatever plays next.
            LaunchedEffect(Unit) { showCommentsSheet = false }
        } else {
            CommentsBottomSheet(
                videoId = videoId,
                isLoggedIn = isUserLoggedIn,
                onTimestamp = { raw ->
                    // The rule the Info card's description follows: only a time inside the track seeks.
                    val timestamp = parseTimestampToMilliseconds(raw)
                    val total = timelineState.total
                    if (timestamp != 0.0 && timestamp < total) {
                        sharedViewModel.onUIEvent(UIEvent.UpdateProgress(((timestamp * 100) / total).toFloat()))
                    }
                },
                onLogIn = {
                    showCommentsSheet = false
                    onDismiss()
                    navController.navigate(LoginDestination)
                },
                onDismiss = { showCommentsSheet = false },
                initialDraft = commentDraft,
            )
        }
    }

    chooseLyricsFor?.let { (videoId, title, artist, seconds) ->
        io.github.anshuly315.gunjan.ui.component.ChooseLyricsSheet(
            songTitle = title,
            artist = artist,
            durationSeconds = seconds.toIntOrNull() ?: 0,
            onPick = { lyrics -> sharedViewModel.usePickedLyrics(videoId, lyrics) },
            onDismiss = { chooseLyricsFor = null },
            onTypeOwn = { addLyricsFor = arrayListOf(videoId, title, artist) },
        )
    }

    editLyricsFor?.let { (videoId, title, artist, text) ->
        AddLyricsSheet(
            songTitle = title,
            artist = artist,
            initialText = text,
            onSave = { lyrics -> sharedViewModel.saveUserLyrics(videoId, lyrics) },
            onDismiss = { editLyricsFor = null },
        )
    }

    addLyricsFor?.let { (videoId, title, artist) ->
        AddLyricsSheet(
            songTitle = title,
            artist = artist,
            onSave = { lyrics -> sharedViewModel.saveUserLyrics(videoId, lyrics) },
            onDismiss = { addLyricsFor = null },
        )
    }

    // NEW: Add to Playlist Bottom Sheet
    if (showAddToPlaylistDirectly) {
        val viewModel: NowPlayingBottomSheetViewModel = koinViewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            viewModel.resetPlaylists()
            viewModel.setSongEntity(null) // Uses current playing song
        }

        AddToPlaylistModalBottomSheet(
            isBottomSheetVisible = true,
            listLocalPlaylist = uiState.listLocalPlaylist,
            listYouTubePlaylist = uiState.listYouTubePlaylist,
            onDismiss = { showAddToPlaylistDirectly = false },
            onClick = { playlist ->
                viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.AddToPlaylist(playlist.id))
                showAddToPlaylistDirectly = false
            },
            onYTPlaylistClick = { playlist ->
                viewModel.onUIEvent(NowPlayingBottomSheetUIEvent.AddToYouTubePlaylist(playlist.browseId))
                showAddToPlaylistDirectly = false
            },
            videoId = uiState.songUIState.videoId,
        )
    }

    // Vote Dialog
    if (showVoteDialog) {
        val canVoteLyrics =
            screenDataState.lyricsData?.lyricsProvider == LyricsProvider.SIMPMUSIC &&
                screenDataState.lyricsData
                    ?.lyrics
                    ?.simpMusicLyrics != null
        val canVoteTranslatedLyrics =
            screenDataState.lyricsData?.translatedLyrics?.second == LyricsProvider.SIMPMUSIC &&
                screenDataState.lyricsData
                    ?.translatedLyrics
                    ?.first
                    ?.simpMusicLyrics != null

        VoteLyricsDialog(
            canVoteLyrics = canVoteLyrics,
            canVoteTranslatedLyrics = canVoteTranslatedLyrics,
            lyricsVoteState = lyricsVoteState,
            translatedLyricsVoteState = translatedVoteState,
            onVoteLyrics = { upvote ->
                sharedViewModel.voteLyrics(upvote)
            },
            onVoteTranslatedLyrics = { upvote ->
                sharedViewModel.voteTranslatedLyrics(upvote)
            },
            onDismiss = {
                showVoteDialog = false
            },
        )
    }
    }

    // Poweramp's "next / previous category": the first song of the next album in the queue, or the
    // first song of the album before this one. Songs count as one album while they share an album id
    // (or name, for local files without one).
    val albumStep: (Boolean) -> Unit = { forward ->
        val queue = artworkQueue
        val here = currentOrderIndex
        if (here in queue.indices) {
            fun albumOf(i: Int): String {
                val track = queue[i]
                return track.album?.id?.takeIf { it.isNotBlank() } ?: track.album?.name?.takeIf { it.isNotBlank() } ?: "#${track.videoId}"
            }
            val current = albumOf(here)
            val target =
                if (forward) {
                    (here + 1 until queue.size).firstOrNull { albumOf(it) != current }
                } else {
                    var start = here
                    while (start > 0 && albumOf(start - 1) == current) start--
                    if (start == 0) {
                        null
                    } else {
                        val previous = albumOf(start - 1)
                        var first = start - 1
                        while (first > 0 && albumOf(first - 1) == previous) first--
                        first
                    }
                }
            if (target != null) mediaPlayerHandler.playMediaItemInMediaSource(target)
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(io.github.anshuly315.gunjan.ui.theme.LocalPlayerTitleScroll provides (titleScroll != "false"), LocalPlayerCoverZoom provides (coverZoom != "false")) {
    PlayerVisualizerHost(isPlaying = controllerState.isPlaying) {
    PlayerGestureLayer(actions = actions, onAlbumStep = albumStep) {
        when (nowPlayingStyle) {
            null -> Unit
            DataStoreManager.NOW_PLAYING_STYLE_M3_EXPRESSIVE ->
                NowPlayingContentM3Expressive(
                    state = state,
                    actions = actions,
                )

            DataStoreManager.NOW_PLAYING_STYLE_APPLE_MUSIC ->
                NowPlayingContentAppleMusic(
                    state = state,
                    actions = actions,
                )

            DataStoreManager.NOW_PLAYING_STYLE_ERHU_CARDS ->
                // "Cards": the Apple Music page with erhu's song cards where the cover was.
                NowPlayingContentAppleMusic(state = state, actions = actions, cards = true)

            DataStoreManager.NOW_PLAYING_STYLE_ERHU_GLASS ->
                // The old separate Glass style: the same player, starting on the blurred artwork.
                NowPlayingContentAppleMusic(state = state, actions = actions, cards = true, glassCardsByDefault = true)

            else ->
                NowPlayingContentSpotify(
                    state = state,
                    actions = actions,
                )
        }
    }
    }
    }
}

/** The last cover colour the player worked out, and for which cover, kept while the app runs. */
private object PlayerColorMemory {
    private var url: String? = null
    private var color: Color? = null

    fun colorFor(thumbnail: String?): Color? = if (thumbnail != null && thumbnail == url) color else null

    fun store(thumbnail: String?, value: Color) {
        if (thumbnail == null) return
        url = thumbnail
        color = value
    }
}

/** How coarsely the Now Playing page follows the position (see where the timeline is collected). */
private const val PAGE_TICK_MS = 250L

private fun com.maxrave.domain.data.model.streams.TimeLine.coarse() =
    if (current > 0L) copy(current = current - current % PAGE_TICK_MS) else this
