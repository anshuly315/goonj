package io.github.anshuly315.gunjan.ui.screen.player.content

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
) {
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
            // Nothing past one place is ever on screen: a card two places out has already vanished.
            beyondViewportPageCount = 1,
            verticalAlignment = Alignment.CenterVertically,
            userScrollEnabled = state.artworkQueue.isNotEmpty() && state.controllerState.repeatState !is RepeatState.One,
            key = { idx -> "erhu_${state.artworkQueue.getOrNull(idx)?.videoId.orEmpty()}_$idx" },
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            // Where this card stands, read where it is used (layer and draw), never in composition:
            // read here, every card recomposed on every frame of a swipe.
            val signed = { (page - pager.currentPage) - pager.currentPageOffsetFraction }
            val inFront by remember(page) { derivedStateOf { signed().absoluteValue < 0.5f } }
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
                    .zIndex(if (inFront) 1f else 0f)
                    .graphicsLayer { depthCard(signed(), stack(), hideLeft) }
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
                                Text(title, color = cardColors.content, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                        .graphicsLayer { alpha = signed().absoluteValue.coerceIn(0f, 1f) }
                        .background(Color.Black.copy(alpha = 0.45f)),
                )
            }
        }
    }
}

/** Side cards: where they stand (share of a card's width from the centre), how small, how turned. */
private const val SIDE_SPACING = 0.62f
private const val SIDE_SCALE = 0.78f
private const val SIDE_TURN_DEGREES = 32f
private const val STACKED_BEHIND_SCALE = 1.06f
private const val STACKED_HIDE_RATE = 1.5f
private const val VANISH_DISTANCE = 1.6f
private const val CAMERA_DISTANCE = 11f

/**
 * In flight between two places the cards turn further than at rest and sink back a little, so a
 * track change reads as two cards rotating past each other. Zero at rest and while stacked.
 */
private const val TRANSIT_TURN_DEGREES = 28f
private const val TRANSIT_SINK = 0.05f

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
 * erhu's depth carousel, as a transform on the shell's pager pages: a card [distance] places from
 * the centre moves in to [SIDE_SPACING] of its width, shrinks and turns towards the centre, and
 * fades out past one place. [stack] gathers the neighbours into one slightly larger card behind
 * the current one. The pager lays pages one width apart, so that spacing is taken back out.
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
    val scale = lerp(1f - (1f - SIDE_SCALE) * depth, 1f + (STACKED_BEHIND_SCALE - 1f) * depth, stack) * (1f - TRANSIT_SINK * transit)
    scaleX = scale
    scaleY = scale
    val wanted = lerp(distance * size.width * SIDE_SPACING, sign * size.width * SIDE_SPACING * stackedOut, stack)
    translationX = wanted - distance * size.width
    rotationY = -sign * (SIDE_TURN_DEGREES * depth * (1f - stack) + TRANSIT_TURN_DEGREES * transit)
    cameraDistance = CAMERA_DISTANCE * density
    // A turned card is drawn flat into its own layer first, so its rounded clips stay on the GPU.
    compositingStrategy =
        if (rotationY != 0f) androidx.compose.ui.graphics.CompositingStrategy.Offscreen else androidx.compose.ui.graphics.CompositingStrategy.Auto
    val vanish = (1f - (away - 1f).coerceAtLeast(0f) / (VANISH_DISTANCE - 1f)).coerceIn(0f, 1f)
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
