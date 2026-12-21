package io.github.anshuly315.gunjan.ui.component

import androidx.compose.foundation.background
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * The app's shared page furniture, matched to the Radio and My Music tabs (which draw their own
 * copies in the radio module): a big tab title over a one-line summary, a fixed 4-across grid of
 * frosted tiles each with a softly lit glyph in its own colour, and the section title style.
 */

/** One tile: [selected] lights it in [tint] (used for a chosen mood). */
class GlassTile(
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val selected: Boolean = false,
    /** True for a tile that opens another screen: it rises into a banner and unfolds into it. */
    val opens: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * The tab's banner, the same block the Radio and My Music tabs draw: a solid card in the tab's
 * [accent] with a light diagonal sheen, two soft rings for depth and white type. [actions] sit at
 * the right.
 */
/**
 * A banner block that white type can sit on: a light accent (luminance > 0.4, e.g. gold) is kept and
 * takes dark type; a mid-tone one (the YouTube pink, the Settings lavender, where white measured
 * 3.5–4.1:1) is deepened until white reaches 4.5:1. Returns the block colour and its type colour.
 */
fun bannerColors(accent: Color): Pair<Color, Color> {
    if (accent.luminance() > 0.4f) return accent to Color(0xFF1A1216)
    var block = accent
    // The type sits at the light end: the gradient's 0.22 toward white plus the corner sheen.
    repeat(16) { if (lerp(block, Color.White, 0.35f).luminance() > 0.183f) block = lerp(block, Color.Black, 0.08f) }
    return block to Color.White
}

@Composable
fun TabTitle(
    title: String,
    summary: String,
    accent: Color,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {},
) {
    val shape = io.github.anshuly315.gunjan.ui.theme.appRounded(28.dp)
    val (block, on) = bannerColors(accent)
    val top = lerp(block, Color.White, 0.22f)
    val deep = lerp(block, Color.Black, 0.18f)
    Row(
        modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .shadow(20.dp, shape, ambientColor = accent, spotColor = accent)
            .clip(shape)
            .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(top, deep)))
            .drawBehind {
                drawRect(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.26f), Color.Transparent),
                        end = androidx.compose.ui.geometry.Offset(size.width * 0.55f, size.height),
                    ),
                )
                val r = size.height * 0.95f
                drawCircle(Color.White.copy(alpha = 0.10f), r, androidx.compose.ui.geometry.Offset(size.width - r * 0.35f, size.height * 0.9f))
                drawCircle(
                    Color.White.copy(alpha = 0.08f),
                    r * 0.55f,
                    androidx.compose.ui.geometry.Offset(size.width - r * 1.05f, size.height * 0.05f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(r * 0.12f),
                )
            }.padding(horizontal = 20.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = on, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(summary, color = on, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides on) { actions() }
    }
}

/**
 * Section colours, softened (Anshul's choice 2026-12-21): each keeps its colour as a pale disc with
 * the icon in that colour, not a bright filled disc with a white icon and a glow. Same rule as
 * SoftTint in the radio module, which this module cannot see.
 */
object SoftTint {
    fun disc(tint: Color, dark: Boolean): Color = tint.copy(alpha = if (dark) 0.2f else 0.22f)
    fun glyph(tint: Color, dark: Boolean): Color = if (dark) lerp(tint, Color.White, 0.12f) else lerp(tint, Color.Black, 0.5f)
    fun wash(dark: Boolean): Float = if (dark) 0.1f else 0.12f
}

@Composable
fun GlassTileGrid(
    tiles: List<GlassTile>,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 20.dp,
) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val fill = if (dark) Color.White.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.55f)
    val rim = if (dark) Color.White.copy(alpha = 0.13f) else Color.White.copy(alpha = 0.85f)
    var flying by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Pair<GlassTile, androidx.compose.ui.geometry.Rect>?>(null) }
    flying?.let { (tile, rect) -> TileOpening(tile, rect) { flying = null } }
    Column(modifier.fillMaxWidth().padding(horizontal = horizontalPadding), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        tiles.chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { t ->
                    // Same tile as Radio and My Music: a wash of its colour from the top-left, a white
                    // glyph on a solid lit disc, and a slight dip while pressed.
                    val shape = io.github.anshuly315.gunjan.ui.theme.appRounded(22.dp)
                    val press = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    val pressed = press.collectIsPressedAsState().value
                    val scale = androidx.compose.animation.core.animateFloatAsState(if (pressed) 0.95f else 1f, label = "tilePress").value
                    var rect by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
                    Column(
                        Modifier
                            .weight(1f)
                            .height(84.dp)
                            .onGloballyPositioned { rect = it.boundsInWindow() }
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .then(if (t.selected) Modifier.shadow(12.dp, shape, ambientColor = t.tint, spotColor = t.tint) else Modifier)
                            .clip(shape)
                            .background(if (t.selected) t.tint.copy(alpha = if (dark) 0.34f else 0.36f) else fill)
                            .drawBehind {
                                drawRect(
                                    androidx.compose.ui.graphics.Brush.radialGradient(
                                        listOf(t.tint.copy(alpha = SoftTint.wash(dark)), Color.Transparent),
                                        center = androidx.compose.ui.geometry.Offset(size.width * 0.2f, 0f),
                                        radius = size.maxDimension * 1.1f,
                                    ),
                                )
                            }.border(1.dp, if (t.selected) t.tint.copy(alpha = 0.8f) else rim, shape)
                            .clickable(interactionSource = press, indication = null) {
                                val r = rect
                                if (t.opens && r != null && flying == null) flying = t to r else if (!t.opens) t.onClick()
                            }
                            .semantics { contentDescription = t.label },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SoftTint.disc(t.tint, dark)),
                            contentAlignment = Alignment.Center,
                        ) { Icon(t.icon, null, tint = SoftTint.glyph(t.tint, dark), modifier = Modifier.size(19.dp)) }
                        Spacer(Modifier.height(7.dp))
                        Text(
                            t.label,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/**
 * A tile opening its screen, as My Music's and Radio's tiles open their pages: the tile rises to
 * the top as a banner (its icon moving to the left, its name sliding beside it), then the banner
 * unfolds down over the page in the page's own colour, the new screen is opened beneath it, and
 * the cover fades away.
 */
@Composable
private fun TileOpening(tile: GlassTile, start: androidx.compose.ui.geometry.Rect, done: () -> Unit) {
    val rise = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    val open = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    val fade = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(1f) }
    val onClick = androidx.compose.runtime.rememberUpdatedState(tile.onClick)
    androidx.compose.runtime.LaunchedEffect(Unit) {
        try {
            rise.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.85f, stiffness = 260f))
            open.animateTo(1f, androidx.compose.animation.core.tween(260, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            onClick.value()
            kotlinx.coroutines.delay(120)
            fade.animateTo(0f, androidx.compose.animation.core.tween(240))
        } finally {
            done()
        }
    }
    val page = MaterialTheme.colorScheme.background
    val dark = page.luminance() < 0.5f
    androidx.compose.ui.window.Popup(
        popupPositionProvider = object : androidx.compose.ui.window.PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: androidx.compose.ui.unit.IntRect,
                windowSize: androidx.compose.ui.unit.IntSize,
                layoutDirection: androidx.compose.ui.unit.LayoutDirection,
                popupContentSize: androidx.compose.ui.unit.IntSize,
            ) = androidx.compose.ui.unit.IntOffset.Zero
        },
        properties = androidx.compose.ui.window.PopupProperties(focusable = false, clippingEnabled = false),
    ) {
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize().graphicsLayer { alpha = fade.value }) {
            val d = androidx.compose.ui.platform.LocalDensity.current
            val w = with(d) { maxWidth.toPx() }
            val h = with(d) { maxHeight.toPx() }
            val k = rise.value
            val u = open.value
            fun lerpF(a: Float, b: Float, t: Float) = a + (b - a) * t
            // Where the banner settles: the top of the screen, inset like the tab banners.
            val endLeft = with(d) { 20.dp.toPx() }
            val endTop = with(d) { 48.dp.toPx() }
            val endW = w - endLeft * 2
            val endH = with(d) { 64.dp.toPx() }
            val left = lerpF(lerpF(start.left, endLeft, k), 0f, u)
            val top = lerpF(lerpF(start.top, endTop, k), 0f, u)
            val width = lerpF(lerpF(start.width, endW, k), w, u)
            val height = lerpF(lerpF(start.height, endH, k), h, u)
            val corner = lerpF(22f, 0f, u)
            val shape = io.github.anshuly315.gunjan.ui.theme.appRounded(corner.dp)
            Box(
                Modifier
                    .offset { androidx.compose.ui.unit.IntOffset(left.toInt(), top.toInt()) }
                    .size(with(d) { width.toDp() }, with(d) { height.toDp() })
                    .shadow((14f * (1f - u)).dp, shape, ambientColor = tile.tint, spotColor = tile.tint)
                    .clip(shape)
                    .background(page)
                    .background(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(tile.tint.copy(alpha = (if (dark) 0.34f else 0.4f) * (1f - u * 0.7f)), tile.tint.copy(alpha = 0.08f * (1f - u))),
                        ),
                    ),
            ) {
                // The banner's content stays at its top while the rest unfolds below it.
                Box(Modifier.fillMaxWidth().height(with(d) { lerpF(start.height, endH, k).toDp() }).offset { androidx.compose.ui.unit.IntOffset(0, (endTop * u).toInt()) }) {
                    Box(
                        Modifier
                            .align(androidx.compose.ui.BiasAlignment(lerpF(0f, -1f, k), lerpF(-0.42f, 0f, k)))
                            .padding(start = (12f * k + 20f * u).dp)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(lerp(tile.tint, Color.White, 0.15f), lerp(tile.tint, Color.Black, 0.28f)))),
                        contentAlignment = Alignment.Center,
                    ) { Icon(tile.icon, null, tint = Color.White, modifier = Modifier.size(19.dp)) }
                    Text(
                        tile.label,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = lerpF(12.5f, 20f, k).sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        modifier = Modifier.align(androidx.compose.ui.BiasAlignment(lerpF(0f, -1f, k), lerpF(0.62f, 0f, k))).padding(start = (62f * k + 20f * u).dp),
                    )
                }
            }
        }
    }
}
