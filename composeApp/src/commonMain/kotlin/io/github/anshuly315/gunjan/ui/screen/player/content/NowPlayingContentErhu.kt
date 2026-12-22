package io.github.anshuly315.gunjan.ui.screen.player.content

import io.github.anshuly315.gunjan.ui.theme.playerTitleMarquee
import androidx.compose.ui.draw.blur
import io.github.anshuly315.gunjan.ui.component.playerPanelCover
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.shadow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import coil3.compose.LocalPlatformContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.domain.mediaservice.handler.RepeatState
import com.maxrave.common.Config.MAIN_PLAYER
import io.github.anshuly315.gunjan.expect.ui.MediaPlayerView
import io.github.anshuly315.gunjan.expect.ui.MediaPlayerViewWithSubtitle
import io.github.anshuly315.gunjan.expect.ui.PlatformBackdrop
import io.github.anshuly315.gunjan.ui.theme.typo
import io.github.anshuly315.gunjan.expect.ui.layerBackdrop
import io.github.anshuly315.gunjan.expect.ui.rememberBackdrop
import io.github.anshuly315.gunjan.expect.ui.toImageBitmap
import com.maxrave.domain.manager.DataStoreManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import io.github.anshuly315.gunjan.ui.component.liquidGlass
import io.github.anshuly315.gunjan.extension.LeftToRight
import io.github.anshuly315.gunjan.extension.elapsedLabel
import io.github.anshuly315.gunjan.extension.lengthLabel
import io.github.anshuly315.gunjan.ui.component.rememberHolderPainter
import io.github.anshuly315.gunjan.ui.icon.Favorite
import io.github.anshuly315.gunjan.ui.icon.FavoriteBorder
import io.github.anshuly315.gunjan.ui.icon.Add
import io.github.anshuly315.gunjan.ui.icon.BlurOn
import io.github.anshuly315.gunjan.ui.icon.Layers
import io.github.anshuly315.gunjan.ui.icon.ViewCarousel
import io.github.anshuly315.gunjan.ui.icon.OpenInFull
import io.github.anshuly315.gunjan.ui.icon.MoreVert
import io.github.anshuly315.gunjan.ui.icon.Pause
import io.github.anshuly315.gunjan.ui.icon.PlayArrow
import io.github.anshuly315.gunjan.ui.icon.QueueMusic
import io.github.anshuly315.gunjan.ui.icon.Repeat
import io.github.anshuly315.gunjan.ui.icon.RepeatOne
import io.github.anshuly315.gunjan.ui.icon.Shuffle
import io.github.anshuly315.gunjan.ui.icon.SimpIcons
import io.github.anshuly315.gunjan.ui.icon.SkipNext
import io.github.anshuly315.gunjan.ui.icon.SkipPrevious
import io.github.anshuly315.gunjan.ui.screen.player.PlayerCoverVisual
import io.github.anshuly315.gunjan.ui.screen.player.coverPlayZoom
import io.github.anshuly315.gunjan.ui.screen.player.content.expressive.WavySeekBar
import io.github.anshuly315.gunjan.viewModel.UIEvent
import kotlin.math.absoluteValue

/**
 * erhu's song cards, as the artwork of the "Cards" player (the Apple Music page with these cards in
 * place of its cover, see [NowPlayingContentAppleMusic]). They ride the shell's artwork pager, so a
 * swipe changes track exactly as the cover does in the other styles.
 *
 * [stack] (read at draw time, so animating it never recomposes) gathers the neighbours into one
 * slightly larger card behind the current one: erhu's stacked layout at 1, the three-card carousel
 * at 0. With [showInfo] off a card is the artwork on its own card body, the title row living below.
 * The current card plays what the other styles play in place of the cover: the music video (with
 * lyrics as subtitles) or the track's canvas loop.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun ErhuCardDeck(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    glass: Boolean,
    backdrop: PlatformBackdrop,
    stack: () -> Float,
    selectable: Boolean,
    showInfo: Boolean = true,
    frontWidthFraction: Float = 0.8f,
    maxTallness: Float = 1f,
    onCurrentBitmap: (ImageBitmap) -> Unit = {},
    onLongPress: (() -> Unit)? = null,
    polaroid: Boolean = false,
) {
    if (polaroid) {
        BoxWithConstraints(Modifier.fillMaxSize()) { PolaroidDeck(state, actions, stack, selectable, onCurrentBitmap, onLongPress) }
        return
    }
    val pager = state.artworkPagerState
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // With the title row below the deck (showInfo off) the card is the artwork itself, edge to
        // edge: a padded frame with a rim around a lone cover read as a border, not as glass.
        val pad = if (showInfo) 10.dp else 0.dp
        val showAlbum = showInfo && maxHeight >= 340.dp
        val metaH = if (showInfo) (62.dp + if (showAlbum) 18.dp else 0.dp) else 0.dp
        // Room for the card stacked behind, which is drawn larger, so it is never cut off top or bottom.
        val usableHeight = maxHeight / STACKED_BEHIND_SCALE
        // The artwork frame may be taller than wide (up to [maxTallness]) so the cards fill more of
        // the page; the cover is cropped to it. Short pages fall back to a square, then shrink.
        val widthBased = maxWidth * frontWidthFraction - pad * 2
        val heightRoom = usableHeight - metaH - pad * 2
        val artHeight = minOf(widthBased * maxTallness, heightRoom).coerceAtLeast(140.dp)
        val artWidth = minOf(widthBased, artHeight).coerceAtLeast(140.dp)
        val cardW = artWidth + pad * 2
        val cardH = artHeight + pad * 2 + metaH
        val sidePad = ((maxWidth - cardW) / 2).coerceAtLeast(0.dp)
        // Tinted glass: a soft 18dp corner on the artwork, the card padding on the card around it.
        val artShape = io.github.anshuly315.gunjan.ui.theme.appRounded(18.dp)
        val shape = RoundedCornerShape(18.dp + pad)
        HorizontalPager(
            state = pager,
            contentPadding = PaddingValues(horizontal = sidePad),
            pageSpacing = 0.dp,
            // The fan shows two cards each side, so two places out must already be composed.
            beyondViewportPageCount = 2,
            verticalAlignment = Alignment.CenterVertically,
            userScrollEnabled = state.artworkQueue.isNotEmpty() && state.controllerState.repeatState !is RepeatState.One,
            key = { idx -> "erhu_${state.artworkQueue.getOrNull(idx)?.videoId.orEmpty()}_$idx" },
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            // Where this card stands, read where it is used (layer and draw), never in composition:
            // read here, every card recomposed on every frame of a swipe.
            val signed = { (page - pager.currentPage) - pager.currentPageOffsetFraction }
            // Nearer cards lie on top of farther ones: 3 in front, 2 beside it, 1 two places out.
            val layer by remember(page) { derivedStateOf { 3f - kotlin.math.round(signed().absoluteValue).coerceAtMost(3f) } }
            val isCurrent = page == pager.currentPage
            val track = state.artworkQueue.getOrNull(page)
            val hideLeft = page + 1 < state.artworkQueue.size
            var url by remember(page, state.screenData.thumbnailURL, track?.videoId) {
                mutableStateOf(
                    if (isCurrent) state.screenData.thumbnailURL else track?.thumbnails?.maxByOrNull { it.width * it.height }?.url,
                )
            }
            // Every card wears its own song's colours, as in erhu: stacked, the card behind is the next song's.
            var pageBitmap by remember(track?.videoId) { mutableStateOf<ImageBitmap?>(null) }
            val cardColors = rememberErhuColors(pageBitmap ?: if (isCurrent) state.screenData.bitmap else null, state.startColor.value)
            // A card that was loaded as a neighbour already has its picture when it becomes current,
            // so the page is told then, not only when a picture finishes loading.
            androidx.compose.runtime.LaunchedEffect(isCurrent, pageBitmap) {
                val image = pageBitmap
                if (isCurrent && image != null) {
                    actions.onArtworkBitmap(image)
                    onCurrentBitmap(image)
                }
            }
            val title = if (isCurrent) state.screenData.nowPlayingTitle else track?.title.orEmpty()
            val artist = if (isCurrent) state.screenData.artistName else track?.artists?.joinToString { it.name }.orEmpty()
            val album = track?.album?.name.orEmpty()
            Box(
                Modifier
                    .height(cardH)
                    .fillMaxWidth()
                    .zIndex(layer)
                    .graphicsLayer { depthCard(signed(), stack(), hideLeft) }.coverPlayZoom(state.controllerState.isPlaying, paused = 0.95f)
                    // A lone cover lifts off the page with a soft glow in its own colour instead of a rim.
                    .then(if (!showInfo) Modifier.shadow(22.dp, shape, ambientColor = cardColors.card.first(), spotColor = cardColors.card.first()) else Modifier)
                    .then(if (glass && showInfo) Modifier.liquidGlass(backdrop, shape, interactive = false) else Modifier)
                    .clip(shape)
                    .erhuCardSurface(cardColors, shape, glass)
                    .combinedClickable(
                        onClick = { if (!isCurrent && selectable) actions.onSeekToQueueIndex(page) },
                        onLongClick = onLongPress,
                    ),
            ) {
                Column(Modifier.fillMaxSize().padding(pad)) {
                    AsyncImage(
                        model =
                            ImageRequest
                                .Builder(LocalPlatformContext.current)
                                .data(url)
                                .diskCachePolicy(CachePolicy.ENABLED)
                                .crossfade(300)
                                .build(),
                        contentDescription = track?.title,
                        contentScale = ContentScale.Crop,
                        placeholder = rememberHolderPainter(),
                        error = rememberHolderPainter(),
                        onSuccess = { pageBitmap = it.result.image.toImageBitmap() },
                        onError = {
                            val fallback = url?.replace("maxresdefault", "hqdefault")
                            if (fallback != null && fallback != url) url = fallback
                        },
                        modifier =
                            Modifier
                                .size(artWidth, artHeight)
                                // The front card's cover is where the mini player's cover flies to.
                                .playerPanelCover(18.dp, enabled = isCurrent)
                                .clip(artShape),
                    )
                    if (showInfo) {
                        Row(
                            Modifier.fillMaxWidth().height(metaH).padding(start = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                                Text(
                                    title,
                                    color = cardColors.content,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = if (isCurrent) Modifier.clickable(onClickLabel = "Open the album") { actions.onNavigateToAlbum() } else Modifier,
                                )
                                Text(
                                    artist,
                                    color = cardColors.content.copy(alpha = 0.8f),
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = if (isCurrent) Modifier.clickable { actions.onNavigateToArtist() } else Modifier,
                                )
                                if (showAlbum && album.isNotBlank()) {
                                    Text(album, color = cardColors.content.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            if (isCurrent && state.showHeart()) {
                                RoundButton(44.dp, Color.Transparent, onClick = { actions.onUIEvent(UIEvent.ToggleLike) }) {
                                    Icon(
                                        if (state.controllerState.isLiked) SimpIcons.Favorite else SimpIcons.FavoriteBorder,
                                        contentDescription = if (state.controllerState.isLiked) "Remove from liked" else "Like",
                                        tint = if (state.controllerState.isLiked) cardColors.accent else cardColors.content,
                                    )
                                }
                            }
                        }
                    }
                }
                // The cover stays under the video, because its bitmap is what colours the page.
                if (isCurrent) {
                    val canvasVideo = state.screenData.canvasData?.takeIf { it.isVideo }?.url
                    val showVideo = state.screenData.isVideo && state.shouldShowVideo
                    if (showVideo || canvasVideo != null) {
                        Box(
                            Modifier
                                .padding(pad)
                                .size(artWidth, artHeight)
                                .clip(artShape)
                                .background(Color.Black),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (showVideo) {
                                MediaPlayerViewWithSubtitle(
                                    playerName = MAIN_PLAYER,
                                    modifier = Modifier.align(Alignment.Center),
                                    shouldShowSubtitle = true,
                                    shouldPip = false,
                                    shouldScaleDownSubtitle = true,
                                    timelineState = state.timelineState,
                                    lyricsData = state.screenData.lyricsData?.lyrics,
                                    translatedLyricsData = state.screenData.lyricsData?.translatedLyrics?.first,
                                    isInPipMode = state.isInPipMode,
                                    mainTextStyle = typo().bodyLarge,
                                    translatedTextStyle = typo().bodyMedium,
                                )
                            } else if (canvasVideo != null) {
                                MediaPlayerView(url = canvasVideo, modifier = Modifier.fillMaxSize(), cropToBounds = true)
                            }
                        }
                    }
                }
                // Neighbours dim as they leave the front. Always composed, its strength set at draw time.
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = (signed().absoluteValue * 0.75f).coerceIn(0f, 1f) }
                        .background(Color.Black.copy(alpha = 0.45f)),
                )
            }
        }
    }
}

/**
 * The fan: like a hand of cards held from below. Each place out tilts a card [FAN_DEGREES] about a
 * point [FAN_PIVOT] card-heights below its top, shifts it [FAN_SPREAD] of a width outwards and
 * shrinks it by [FAN_SHRINK], so two cards a side peek out from behind the front one.
 */
private const val FAN_DEGREES = 7f
private const val FAN_PIVOT = 2.4f
private const val FAN_SPREAD = 0.07f
private const val FAN_SHRINK = 0.07f
private const val STACKED_BEHIND_SCALE = 1.06f
private const val STACKED_HIDE_RATE = 1.5f
private const val VANISH_DISTANCE = 2.6f

/** In flight a card lifts a little towards the viewer, so a track change reads as one card dealt over another. */
private const val TRANSIT_LIFT = 0.04f
private const val FAN_SWING = 0.32f

/** DataStore key and values for the card layout. */
internal const val ERHU_STACKED_KEY = "erhu_cards_layout"
internal const val ERHU_LAYOUT_STACKED = "stacked"
internal const val ERHU_LAYOUT_CAROUSEL = "carousel"

/**
 * DataStore key and values for the page behind the cards. "gradient" (kept so old settings still
 * read right) is now the mesh of the front card's colours; "blur" is the blurred artwork with glass cards.
 */
internal const val ERHU_BACKGROUND_KEY = "erhu_cards_background"
internal const val ERHU_BACKGROUND_GRADIENT = "gradient"
internal const val ERHU_BACKGROUND_BLUR = "blur"

/**
 * Where a card [distance] places from the front stands. At [stack] 0 the cards fan out about a point
 * below the deck; at 1 the neighbours gather into one slightly larger card behind the current one.
 * The pager lays pages one width apart, so that spacing is taken back out.
 */
private fun androidx.compose.ui.graphics.GraphicsLayerScope.depthCard(
    distance: Float,
    stack: Float,
    hideLeft: Boolean,
) {
    val away = distance.absoluteValue
    val near = away.coerceAtMost(1f)
    val depth = near * near * (3f - 2f * near)
    val sign = kotlin.math.sign(distance)
    val stackedOut = 2f * minOf(near, 1f - near)
    val transit = 4f * near * (1f - near) * (1f - stack)
    val fanAway = away.coerceAtMost(2f)
    val fanScale = (1f - FAN_SHRINK * fanAway) * (1f + TRANSIT_LIFT * transit)
    val scale = lerp(fanScale, 1f + (STACKED_BEHIND_SCALE - 1f) * depth, stack)
    scaleX = scale
    scaleY = scale
    val fanX = sign * fanAway * size.width * FAN_SPREAD
    val wanted = lerp(fanX, sign * size.width * 0.62f * stackedOut, stack)
    // In flight the card swings out to the side and back, so a change reads as one card dealt past another.
    val swing = sign * transit * size.width * FAN_SWING
    // Turned about a point well below the card, so the top swings out and the bottom stays gathered.
    // Rotating there is rotating about the centre plus a shift; scaling stays about the centre, or the
    // smaller cards would sink towards that point.
    val turn = sign * fanAway * FAN_DEGREES * (1f - stack)
    val reach = (FAN_PIVOT - 0.5f) * size.height
    val rad = turn * (kotlin.math.PI.toFloat() / 180f)
    rotationZ = turn
    translationX = wanted + swing + reach * kotlin.math.sin(rad) - distance * size.width
    translationY = reach * (1f - kotlin.math.cos(rad))
    val vanish = (1f - (away - 2f).coerceAtLeast(0f) / (VANISH_DISTANCE - 2f)).coerceIn(0f, 1f)
    val gathered = if (hideLeft) (stack * (-distance).coerceIn(0f, 1f) * STACKED_HIDE_RATE).coerceAtMost(1f) else 0f
    alpha = vanish * (1f - gathered)
}

/**
 * Tinted glass: the card body is a muted, darker tint of the song's own colours, part see-through
 * (over real glass on the blurred background, over the soft mesh otherwise), with light along the
 * top edge and a hairline instead of a thick rim.
 */
private fun Modifier.erhuCardSurface(
    colors: ErhuColors,
    shape: androidx.compose.ui.graphics.Shape,
    glass: Boolean,
    rim: Boolean = true,
): Modifier =
    drawWithCache {
        val light = colors.card.first().muted()
        val deep = lerp(colors.card.last().muted(), Color.Black, 0.4f)
        val body =
            Brush.linearGradient(
                listOf(
                    light.copy(alpha = if (glass) 0.30f else 0.40f),
                    deep.copy(alpha = if (glass) 0.55f else 0.78f),
                ),
                start = Offset(size.width * 0.3f, 0f),
                end = Offset(size.width * 0.7f, size.height),
            )
        val sheen = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent), startY = 0f, endY = 36.dp.toPx())
        // A thin, crisp rim: bright along the top where light catches it, fading but never gone below.
        val edge = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.10f)))
        val outline = shape.createOutline(size, layoutDirection, this)
        val hairline = 1.6.dp.toPx() // half of it falls outside the clip
        // The rim goes over the content: with no padding the artwork reaches the edge and would hide it.
        onDrawWithContent {
            drawRect(body)
            drawRect(sheen)
            drawContent()
            if (rim) drawOutline(outline, edge, style = Stroke(width = hairline))
        }
    }

/** Pulls a colour a third of the way to its own grey, so a loud sleeve tints the glass rather than paints it. */
private fun Color.muted(): Color {
    val grey = 0.2126f * red + 0.7152f * green + 0.0722f * blue
    return lerp(this, Color(grey, grey, grey, alpha), 0.35f)
}

@Composable
private fun RoundButton(
    size: Dp,
    fill: Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        Modifier.size(size).clip(CircleShape).background(fill).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/**
 * The "Cards" player's deck: frosted glass polaroids in a hand-of-cards fan. Each card is a frame of
 * its own cover, blurred and frosted, with the whole cover inset at the top and the song, artist,
 * album and the like/more buttons in the deep bottom margin. The card grows to fill the page above
 * the controls, so no title row is needed under the deck.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun androidx.compose.foundation.layout.BoxWithConstraintsScope.PolaroidDeck(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    stack: () -> Float,
    selectable: Boolean,
    onCurrentBitmap: (ImageBitmap) -> Unit,
    onLongPress: (() -> Unit)?,
) {
    val pager = state.artworkPagerState
    val usableHeight = maxHeight / STACKED_BEHIND_SCALE
    // Wide enough that the cover reads big, narrow enough that the fan shows either side.
    var cardW = maxWidth * POLAROID_WIDTH_FRACTION
    var art = cardW - POLAROID_PAD * 2
    // Tall: as much of the page as there is, up to a polaroid's deep margin under the cover.
    val maxCardH = art + POLAROID_PAD + POLAROID_MAX_MARGIN
    var cardH = minOf(usableHeight, maxCardH)
    if (cardH < art + POLAROID_PAD + POLAROID_MIN_MARGIN) {
        // A short page: shrink the cover so the margin keeps its text.
        art = (cardH - POLAROID_PAD - POLAROID_MIN_MARGIN).coerceAtLeast(120.dp)
        cardW = art + POLAROID_PAD * 2
        cardH = art + POLAROID_PAD + POLAROID_MIN_MARGIN
    }
    val sidePad = ((maxWidth - cardW) / 2).coerceAtLeast(0.dp)
    val shape = RoundedCornerShape(28.dp)
    val artShape = io.github.anshuly315.gunjan.ui.theme.appRounded(16.dp)
    HorizontalPager(
        state = pager,
        contentPadding = PaddingValues(horizontal = sidePad),
        pageSpacing = 0.dp,
        beyondViewportPageCount = 2,
        verticalAlignment = Alignment.CenterVertically,
        userScrollEnabled = state.artworkQueue.isNotEmpty() && state.controllerState.repeatState !is RepeatState.One,
        key = { idx -> "polaroid_${state.artworkQueue.getOrNull(idx)?.videoId.orEmpty()}_$idx" },
        modifier = Modifier.fillMaxSize(),
    ) { page ->
        val signed = { (page - pager.currentPage) - pager.currentPageOffsetFraction }
        val layer by remember(page) { derivedStateOf { 3f - kotlin.math.round(signed().absoluteValue).coerceAtMost(3f) } }
        val isCurrent = page == pager.currentPage
        val track = state.artworkQueue.getOrNull(page)
        val hideLeft = page + 1 < state.artworkQueue.size
        var url by remember(page, state.screenData.thumbnailURL, track?.videoId) {
            mutableStateOf(
                if (isCurrent) state.screenData.thumbnailURL else track?.thumbnails?.maxByOrNull { it.width * it.height }?.url,
            )
        }
        var pageBitmap by remember(track?.videoId) { mutableStateOf<ImageBitmap?>(null) }
        val cardColors = rememberErhuColors(pageBitmap ?: if (isCurrent) state.screenData.bitmap else null, state.startColor.value)
        androidx.compose.runtime.LaunchedEffect(isCurrent, pageBitmap) {
            val image = pageBitmap
            if (isCurrent && image != null) {
                actions.onArtworkBitmap(image)
                onCurrentBitmap(image)
            }
        }
        val title = if (isCurrent) state.screenData.nowPlayingTitle else track?.title.orEmpty()
        val artist = if (isCurrent) state.screenData.artistName else track?.artists?.joinToString { it.name }.orEmpty()
        val album = track?.album?.name.orEmpty()
        val request =
            ImageRequest
                .Builder(LocalPlatformContext.current)
                .data(url)
                .diskCachePolicy(CachePolicy.ENABLED)
                .crossfade(300)
                .build()
        Box(
            Modifier
                .height(cardH)
                .fillMaxWidth()
                .zIndex(layer)
                .graphicsLayer { depthCard(signed(), stack(), hideLeft) }.coverPlayZoom(state.controllerState.isPlaying, paused = 0.95f)
                .shadow(20.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
                .clip(shape)
                // Solid underneath, so a song with no cover (nothing to blur) never lets the card behind show through.
                .background(Color(0xFF17171C))
                // Under the frost: the song's own tint, all a phone below Android 12 (no blur) shows.
                .erhuCardSurface(cardColors, shape, glass = true, rim = false)
                .combinedClickable(
                    onClick = { if (!isCurrent && selectable) actions.onSeekToQueueIndex(page) },
                    onLongClick = onLongPress,
                ),
        ) {
            // The frame: the cover itself, blown up and blurred, then frosted with a white veil. The
            // black over it deepens with a pale cover, so the white title and artist stay readable.
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter =
                    androidx.compose.ui.graphics.ColorFilter.tint(
                        Color.Black.copy(alpha = cardColors.frameTint),
                        androidx.compose.ui.graphics.BlendMode.SrcAtop,
                    ),
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 1.6f
                            scaleY = 1.6f
                        }.blur(30.dp, androidx.compose.ui.draw.BlurredEdgeTreatment.Rectangle),
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.05f)),
                        ),
                    ),
            )
            // A soft glow along both sides, where light caught in the glass gathers at its edges (the
            // rim along the top is the same light). Under the cover and the text, so it cannot wash
            // either out; at 18 % it reads as glow, not as a border.
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            // Gone by 6 % in, where the title and artist start, so it costs them no contrast.
                            0f to Color.White.copy(alpha = 0.18f),
                            0.025f to Color.White.copy(alpha = 0.07f),
                            0.06f to Color.Transparent,
                            0.94f to Color.Transparent,
                            0.975f to Color.White.copy(alpha = 0.07f),
                            1f to Color.White.copy(alpha = 0.18f),
                        ),
                    ),
            )
            Column(Modifier.fillMaxSize().padding(start = POLAROID_PAD, end = POLAROID_PAD, top = POLAROID_PAD)) {
                Box(
                    Modifier
                        .size(art)
                        .shadow(8.dp, artShape)
                        .clip(artShape),
                ) {
                    AsyncImage(
                        model = request,
                        contentDescription = track?.title,
                        contentScale = ContentScale.Crop,
                        placeholder = rememberHolderPainter(),
                        error = rememberHolderPainter(),
                        onSuccess = { pageBitmap = it.result.image.toImageBitmap() },
                        onError = {
                            val fallback = url?.replace("maxresdefault", "hqdefault")
                            if (fallback != null && fallback != url) url = fallback
                        },
                        modifier = Modifier.fillMaxSize().playerPanelCover(16.dp, enabled = isCurrent),
                    )
                    if (isCurrent) {
                        val canvasVideo = state.screenData.canvasData?.takeIf { it.isVideo }?.url
                        val showVideo = state.screenData.isVideo && state.shouldShowVideo
                        if (showVideo || canvasVideo != null) {
                            Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                                if (showVideo) {
                                    MediaPlayerViewWithSubtitle(
                                        playerName = MAIN_PLAYER,
                                        modifier = Modifier.align(Alignment.Center),
                                        shouldShowSubtitle = true,
                                        shouldPip = false,
                                        shouldScaleDownSubtitle = true,
                                        timelineState = state.timelineState,
                                        lyricsData = state.screenData.lyricsData?.lyrics,
                                        translatedLyricsData = state.screenData.lyricsData?.translatedLyrics?.first,
                                        isInPipMode = state.isInPipMode,
                                        mainTextStyle = typo().bodyLarge,
                                        translatedTextStyle = typo().bodyMedium,
                                    )
                                } else if (canvasVideo != null) {
                                    MediaPlayerView(url = canvasVideo, modifier = Modifier.fillMaxSize(), cropToBounds = true)
                                }
                            }
                        }
                        // The visualizer's "In cover" mode plays here, as it does in the other layouts;
                        // a video or moving cover keeps the slot instead.
                        PlayerCoverVisual(
                            Modifier.matchParentSize(),
                            enabled = !showVideo && canvasVideo == null,
                            // The cover's own 16dp corners (artShape).
                            edges = io.github.anshuly315.gunjan.expect.ui.VisualizerEdges(cornerRadius = 16.dp * io.github.anshuly315.gunjan.ui.theme.AppCorners.scale),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    // Only the front card's title scrolls: the others are half hidden behind it.
                    modifier =
                        Modifier
                            .padding(horizontal = 6.dp)
                            .then(if (isCurrent) Modifier.clickable(onClickLabel = "Open the album") { actions.onNavigateToAlbum() }.playerTitleMarquee(state.controllerState.isPlaying) else Modifier),
                )
                Text(
                    artist,
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                        Modifier
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .then(if (isCurrent) Modifier.clickable { actions.onNavigateToArtist() } else Modifier),
                )
                Spacer(Modifier.weight(1f))
                Box(Modifier.fillMaxWidth().padding(horizontal = 6.dp).height(1.dp).background(Color.White.copy(alpha = 0.22f)))
                Row(
                    Modifier.fillMaxWidth().height(POLAROID_ROW).padding(start = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        album,
                        color = Color.White.copy(alpha = 0.75f),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    // The like and more buttons belong to the playing song, so only the front card has them.
                    if (isCurrent) {
                        io.github.anshuly315.gunjan.ui.screen.player.content.applemusic.AppleMusicHeaderActions(
                            state = state,
                            actions = actions,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }
            // A bright rim along the top where light catches the glass, fading below.
            Box(
                Modifier
                    .fillMaxSize()
                    .border(
                        BorderStroke(
                            1.5.dp,
                            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.6f), Color.White.copy(alpha = 0.22f))),
                        ),
                        shape,
                    ),
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = (signed().absoluteValue * 0.75f).coerceIn(0f, 1f) }
                    .background(Color.Black.copy(alpha = 0.45f)),
            )
        }
    }
}

private const val POLAROID_WIDTH_FRACTION = 0.82f
private val POLAROID_PAD = 15.dp
private val POLAROID_ROW = 48.dp
/** The bottom margin's range: enough for the title, artist and the button row; no deeper than a real polaroid's. */
private val POLAROID_MIN_MARGIN = 124.dp
private val POLAROID_MAX_MARGIN = 140.dp
