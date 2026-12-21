package io.github.anshuly315.gunjan.radio.ui

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.foundation.clickable
import io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons
import io.github.anshuly315.gunjan.radio.ui.icons.MoreHoriz
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.anshuly315.gunjan.radio.data.RadioStation
import io.github.anshuly315.gunjan.radio.ui.icons.MusicNote
import io.github.anshuly315.gunjan.radio.ui.icons.Audiotrack
import io.github.anshuly315.gunjan.radio.ui.icons.Album
import io.github.anshuly315.gunjan.radio.ui.icons.Category
import io.github.anshuly315.gunjan.radio.ui.icons.Artist
import io.github.anshuly315.gunjan.radio.ui.icons.AlbumOutline
import io.github.anshuly315.gunjan.radio.ui.icons.Info
import io.github.anshuly315.gunjan.radio.ui.icons.GraphicEq
import io.github.anshuly315.gunjan.radio.ui.icons.Piano
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawBehind
import io.github.anshuly315.gunjan.radio.data.RadioStore
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics

internal fun shareStation(
    context: Context,
    s: RadioStation,
) {
    val link = s.homepage.ifBlank { s.streamUrl }
    val send =
        Intent(Intent.ACTION_SEND).setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, "Listening to ${s.name} on Goonj\n$link")
    context.startActivity(Intent.createChooser(send, "Share station").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}


internal const val LEVEL_MAX = 5

/** A pinch level of its own for one kind of list, kept across restarts. */
@Composable
internal fun rememberPrefLevel(key: String, default: Int): Pair<androidx.compose.runtime.MutableIntState, (Int) -> Unit> {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("radio_view_levels", Context.MODE_PRIVATE) }
    val state = remember(key) { mutableIntStateOf(prefs.getInt(key, default).coerceIn(0, LEVEL_MAX)) }
    val set: (Int) -> Unit = remember(key) { { l -> state.intValue = l; prefs.edit().putInt(key, l).apply() } }
    return state to set
}

/**
 * Artwork for a genre, language or country list entry, in the same neon glow as the station
 * placeholders (colours picked from the name), with one clear mark in a lit disc: the flag for a
 * country, a letter of the language's own script, or the genre's symbol.
 */
@Composable
internal fun FacetArt(name: String, code: String, kind: String, modifier: Modifier, corner: Dp) {
    val dark = LocalRadioTheme.current.dark
    if (kind == "country") {
        // Just the flag, large, on a quiet glass tile.
        androidx.compose.foundation.layout.BoxWithConstraints(
            modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(corner))
                .background(if (dark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.75f)),
            contentAlignment = Alignment.Center,
        ) {
            val side = minOf(maxWidth, maxHeight)
            val d = androidx.compose.ui.platform.LocalDensity.current
            Text(flagOf(code), fontSize = with(d) { (side * 0.6f).toSp() })
        }
        return
    }
    val glow = remember(name) { io.github.anshuly315.gunjan.radio.data.Monogram.glowFor(name).map { Color(it) } }
    val spots = remember(name) { io.github.anshuly315.gunjan.radio.data.Monogram.spotsFor(name) }
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(corner)).drawBehind { drawGlow(glow, spots, dark) },
        contentAlignment = Alignment.Center,
    ) {
        val side = minOf(maxWidth, maxHeight)
        val disc = side * 0.52f
        val d = androidx.compose.ui.platform.LocalDensity.current
        Box(
            Modifier.size(disc)
                .shadow(14.dp, CircleShape, ambientColor = glow[0], spotColor = glow[0])
                .clip(CircleShape)
                .background(if (dark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.7f))
                .border(1.dp, Color.White.copy(alpha = if (dark) 0.35f else 0.95f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            val ink = if (dark) Color.White else Color(0xFF1D1712)
            when (kind) {
                "country" -> Text(flagOf(code), fontSize = with(d) { (disc * 0.5f).toSp() })
                "language" -> Text(scriptLetter(name), color = ink, fontWeight = FontWeight.ExtraBold, fontSize = with(d) { (disc * 0.44f).toSp() })
                else -> androidx.compose.material3.Icon(genreIcon(name), null, tint = ink, modifier = Modifier.size(disc * 0.48f))
            }
        }
    }
}

/** A letter of the language's own script, so the tile says which language it is at a glance. */
internal fun scriptLetter(language: String): String {
    val l = language.lowercase()
    val map = listOf(
        "hindi" to "अ", "marathi" to "म", "nepali" to "न", "sanskrit" to "ॐ", "bengali" to "অ", "bangla" to "অ", "punjabi" to "ੳ",
        "gujarati" to "અ", "tamil" to "த", "telugu" to "అ", "kannada" to "ಅ", "malayalam" to "അ", "odia" to "ଅ", "urdu" to "ا",
        "arabic" to "ع", "persian" to "ف", "farsi" to "ف", "hebrew" to "א", "chinese" to "中", "mandarin" to "中", "cantonese" to "粵",
        "japanese" to "あ", "korean" to "한", "thai" to "ก", "russian" to "Я", "ukrainian" to "Ї", "greek" to "Ω", "bulgarian" to "Ж",
        "serbian" to "Ђ", "georgian" to "ა", "armenian" to "Ա", "vietnamese" to "Ư", "turkish" to "Ğ", "german" to "ß", "french" to "Ç",
        "spanish" to "Ñ", "portuguese" to "Ã", "polish" to "Ł", "czech" to "Ř", "swedish" to "Å", "norwegian" to "Ø", "danish" to "Æ",
        "icelandic" to "Þ", "hungarian" to "Ő", "romanian" to "Ș", "croatian" to "Ž", "dutch" to "IJ", "italian" to "È", "english" to "Aa",
    )
    return map.firstOrNull { l.contains(it.first) }?.second ?: language.trim().take(1).uppercase().ifEmpty { "Aa" }
}

/** The symbol for a genre tag. */
internal fun genreIcon(tag: String): androidx.compose.ui.graphics.vector.ImageVector {
    val t = tag.lowercase()
    val i = io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons
    return when {
        listOf("classical", "piano", "orchestra", "opera", "symphon", "baroque", "instrumental").any { it in t } -> i.Piano
        listOf("electro", "dance", "house", "techno", "trance", "edm", "club", "dubstep", "synth").any { it in t } -> i.GraphicEq
        listOf("news", "talk", "sport", "politic", "comedy", "podcast", "information").any { it in t } -> i.Info
        listOf("rock", "metal", "punk", "grunge", "alternative", "indie").any { it in t } -> BadgeBolt
        listOf("hip", "rap", "r&b", "rnb", "urban").any { it in t } -> i.Artist
        listOf("world", "latin", "african", "folk", "ethnic", "international").any { it in t } -> i.Category
        listOf("oldies", "80s", "90s", "70s", "60s", "classic", "retro").any { it in t } -> BadgeRadio
        listOf("pop", "hits", "top", "chart").any { it in t } -> BadgeStar
        else -> i.MusicNote
    }
}

/** Remembers the pinch level across pages and restarts. */
@Composable
internal fun rememberViewMode(store: RadioStore): androidx.compose.runtime.MutableIntState =
    remember { mutableIntStateOf(store.viewMode.coerceIn(0, LEVEL_MAX)) }

/**
 * One collection, six levels of detail, driven by pinching: 0 two text columns, 1 text list,
 * 2 list with small art, 3 list with large art, 4 grid of three, 5 grid of two with big art.
 * Pinch in for denser, out for larger; every step can repeat within one gesture. The listener
 * watches without consuming, so scrolling and taps still work.
 */
/**
 * The pinch gesture on its own, for any scrolling page: pinch in for denser, out for larger, one
 * level per step, every step can repeat within one gesture. It watches without consuming, so
 * scrolling and taps still work. No live scaling: the layout simply switches.
 */
internal fun Modifier.pinchLevel(
    level: androidx.compose.runtime.MutableIntState,
    onLevel: (Int) -> Unit,
): Modifier =
    pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            var zoom = 1f
            do {
                val ev = awaitPointerEvent(PointerEventPass.Initial)
                if (ev.changes.size >= 2) {
                    zoom *= ev.calculateZoom()
                    if (zoom < 0.8f && level.intValue > 0) { onLevel(level.intValue - 1); zoom = 1f }
                    else if (zoom > 1.25f && level.intValue < LEVEL_MAX) { onLevel(level.intValue + 1); zoom = 1f }
                }
            } while (ev.changes.any { it.pressed })
        }
    }

/** One entry of a pinch layout: a row (with or without art) or a grid tile. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun <T> PinchCell(
    i: Int,
    t: T,
    l: Int,
    artSize: Dp?,
    corner: Dp,
    sub: Boolean,
    row: Boolean,
    title: (T) -> String,
    subtitle: (T) -> String,
    art: @Composable (T, Modifier, Dp) -> Unit,
    trailing: @Composable (T) -> Unit,
    menu: @Composable (T, Boolean, () -> Unit) -> Unit,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    moreButton: Boolean = false,
) {
    var open by remember(t) { mutableStateOf(false) }
    val click = Modifier.combinedClickable(onClick = { onClick(i) }, onLongClick = { open = true })
    Box(modifier) {
        if (row) {
            Row(Modifier.fillMaxWidth().then(click).padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (artSize != null) { art(t, Modifier.size(artSize), corner); Spacer(Modifier.width(12.dp)) }
                Column(Modifier.weight(1f)) {
                    Text(title(t), color = Ink, fontSize = if (artSize == null) 13.sp else 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (sub) Text(subtitle(t), color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                trailing(t)
                // The item menu on show, not only behind a long press most people never try.
                if (moreButton) {
                    Icon(
                        LocalIcons.MoreHoriz, "More", tint = Muted,
                        modifier = Modifier.clip(CircleShape).clickable { open = true }.padding(10.dp).size(20.dp),
                    )
                }
            }
        } else {
            Column(Modifier.fillMaxWidth().then(click)) {
                art(t, Modifier.fillMaxWidth().aspectRatio(1f), corner)
                Spacer(Modifier.height(6.dp))
                Text(title(t), color = Ink, fontSize = if (l == 4) 12.sp else 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle(t), color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        menu(t, open) { open = false }
    }
}

/**
 * One collection, six levels of detail, driven by pinching: 0 two text columns, 1 text list,
 * 2 list with small art, 3 list with large art, 4 grid of three, 5 grid of two with big art.
 */
@Composable
internal fun <T> PinchCollection(
    items: List<T>,
    level: androidx.compose.runtime.MutableIntState,
    bottomPadding: Dp,
    onLevel: (Int) -> Unit,
    title: (T) -> String,
    subtitle: (T) -> String,
    art: @Composable (T, Modifier, Dp) -> Unit,
    trailing: @Composable (T) -> Unit = {},
    menu: @Composable (T, Boolean, () -> Unit) -> Unit = { _, _, _ -> },
    key: ((T) -> Any)? = null,
    // A ⋮ button at the end of each list row that opens [menu]; off for collections without one.
    moreButton: Boolean = false,
    onClick: (Int) -> Unit,
) {
    val l = level.intValue.coerceIn(0, LEVEL_MAX)
    val cols = gridColumnScale()
    // Keyed by item, so a long press (and its open sheet) stays with its item if the list changes.
    val itemKey: ((Int, T) -> Any)? = key?.let { k -> { _, t -> k(t) } }
    Box(Modifier.fillMaxSize().pinchLevel(level, onLevel)) {
        @Composable
        fun cell(i: Int, t: T, artSize: Dp?, corner: Dp, sub: Boolean, row: Boolean) =
            PinchCell(i, t, l, artSize, corner, sub, row, title, subtitle, art, trailing, menu, onClick, moreButton = moreButton)
        when (l) {
            0 ->
                LazyVerticalGrid(GridCells.Fixed(scaledColumns(2, cols)), contentPadding = PaddingValues(top = 8.dp, bottom = bottomPadding)) {
                    itemsIndexed(items, key = itemKey) { i, t -> cell(i, t, null, 0.dp, false, true) }
                }
            1 ->
                LazyColumn(contentPadding = PaddingValues(top = 8.dp, bottom = bottomPadding)) {
                    itemsIndexed(items, key = itemKey) { i, t -> cell(i, t, null, 0.dp, true, true) }
                }
            2 ->
                LazyColumn(contentPadding = PaddingValues(top = 8.dp, bottom = bottomPadding)) {
                    itemsIndexed(items, key = itemKey) { i, t -> cell(i, t, 44.dp, 10.dp, true, true) }
                }
            3 ->
                LazyColumn(contentPadding = PaddingValues(top = 8.dp, bottom = bottomPadding)) {
                    itemsIndexed(items, key = itemKey) { i, t -> cell(i, t, 84.dp, 14.dp, true, true) }
                }
            else ->
                LazyVerticalGrid(
                    columns = GridCells.Fixed(scaledColumns(if (l == 4) 3 else 2, cols)),
                    contentPadding = PaddingValues(top = 8.dp, bottom = bottomPadding, start = 12.dp, end = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(items, key = itemKey) { i, t -> cell(i, t, null, if (l == 4) 14.dp else 20.dp, true, false) }
                }
        }
    }
}

/**
 * The same six levels as [PinchCollection], emitted into a LazyColumn that also holds other
 * content (Local home's Tracks section under its shelves). Grids become rows of cells, since a
 * LazyColumn cannot hold a LazyVerticalGrid. Pair it with [pinchLevel] on that LazyColumn.
 */
internal fun <T> androidx.compose.foundation.lazy.LazyListScope.pinchItems(
    items: List<T>,
    level: Int,
    title: (T) -> String,
    subtitle: (T) -> String,
    art: @Composable (T, Modifier, Dp) -> Unit,
    trailing: @Composable (T) -> Unit = {},
    menu: @Composable (T, Boolean, () -> Unit) -> Unit = { _, _, _ -> },
    columnScale: Float = 1f,
    moreButton: Boolean = false,
    onClick: (Int) -> Unit,
) {
    val l = level.coerceIn(0, LEVEL_MAX)
    when (l) {
        1, 2, 3 ->
            itemsIndexed(items) { i, t ->
                when (l) {
                    1 -> PinchCell(i, t, l, null, 0.dp, true, true, title, subtitle, art, trailing, menu, onClick, moreButton = moreButton)
                    2 -> PinchCell(i, t, l, 44.dp, 10.dp, true, true, title, subtitle, art, trailing, menu, onClick, moreButton = moreButton)
                    else -> PinchCell(i, t, l, 84.dp, 14.dp, true, true, title, subtitle, art, trailing, menu, onClick, moreButton = moreButton)
                }
            }
        else -> {
            val per = scaledColumns(when (l) { 0 -> 2; 4 -> 3; else -> 2 }, columnScale)
            val rows = items.indices.chunked(per)
            itemsIndexed(rows) { _, idx ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = if (l == 0) 0.dp else 12.dp, vertical = if (l == 0) 0.dp else 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(if (l == 0) 0.dp else 10.dp),
                ) {
                    idx.forEach { i ->
                        if (l == 0) {
                            PinchCell(i, items[i], l, null, 0.dp, false, true, title, subtitle, art, trailing, menu, onClick, Modifier.weight(1f), moreButton = moreButton)
                        } else {
                            PinchCell(i, items[i], l, null, if (l == 4) 14.dp else 20.dp, true, false, title, subtitle, art, trailing, menu, onClick, Modifier.weight(1f), moreButton = moreButton)
                        }
                    }
                    repeat(per - idx.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** Stations in the pinch layout, with the station long-press menu. */
@Composable
internal fun StationCollection(
    stations: List<RadioStation>,
    store: RadioStore,
    modeState: androidx.compose.runtime.MutableIntState,
    bottomPadding: Dp,
    onPlay: (Int) -> Unit,
) {
    val context = LocalContext.current
    val favs by store.favourites.collectAsState()
    PinchCollection(
        items = stations,
        level = modeState,
        bottomPadding = bottomPadding,
        onLevel = { modeState.intValue = it; store.viewMode = it },
        title = { it.name },
        subtitle = { listOf(it.subtitle, it.quality).filter { x -> x.isNotBlank() }.joinToString(" · ") },
        art = { s, m, c -> StationArt(s, m, c) },
        trailing = { s ->
            val fav = favs.any { it.uuid == s.uuid }
            Text(
                if (fav) "♥" else "♡",
                color = if (fav) Color(0xFFFF8FB1) else Muted,
                fontSize = 22.sp,
                modifier =
                    Modifier.clip(CircleShape).combinedClickable(onClick = { store.toggleFavourite(s) })
                        .clearAndSetSemantics { contentDescription = if (fav) "Remove from Favourites" else "Add to Favourites" }
                        .padding(8.dp),
            )
        },
        menu = { s, open, close ->
            val fav = favs.any { it.uuid == s.uuid }
            JellyMenu(expanded = open, onDismissRequest = close) {
                DropdownMenuItem(text = { Text(if (fav) "Remove from favourites" else "Add to favourites") }, onClick = { store.toggleFavourite(s); close() })
                DropdownMenuItem(text = { Text("Share") }, onClick = { shareStation(context, s); close() })
                DropdownMenuItem(text = { Text("Hide this station") }, onClick = { store.hide(s.uuid); close() })
            }
        },
        onClick = onPlay,
    )
}


/**
 * How many times wider than a phone held upright the screen is (1 on a phone, about 2 on a phone
 * on its side), so a grid adds columns instead of blowing its tiles up in landscape.
 */
@Composable
internal fun gridColumnScale(): Float =
    (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp / 400f).coerceAtLeast(1f)

internal fun scaledColumns(base: Int, scale: Float): Int = (base * scale).toInt().coerceAtLeast(base)

/** Material Symbols Rounded (filled) glyphs for the genre badges, drawn from their SVG path data. */
private fun symbol(name: String, path: String): androidx.compose.ui.graphics.vector.ImageVector =
    androidx.compose.ui.graphics.vector.ImageVector.Builder(name, 24.dp, 24.dp, 960f, 960f)
        .addGroup(translationY = 960f)
        .addPath(androidx.compose.ui.graphics.vector.PathParser().parsePathString(path).toNodes(), fill = androidx.compose.ui.graphics.SolidColor(Color.Black))
        .clearGroup()
        .build()

private val BadgeBolt by lazy { symbol("Bolt", "M360-360H236q-24 0-35.5-21.5T203-423l299-430q10-14 26-19.5t33 .5q17 6 25 21t6 32l-32 259h155q26 0 36.5 23t-6.5 43L416-100q-11 13-27 17t-31-3q-15-7-23.5-21.5T328-139l32-221Z") }
private val BadgeRadio by lazy { symbol("Radio", "M160-80q-33 0-56.5-23.5T80-160v-534l523-213q14-5 27.5.5T649-887q5 14-.5 27.5T629-841L332-720h468q33 0 56.5 23.5T880-640v480q0 33-23.5 56.5T800-80H160Zm231-149q29-29 29-71t-29-71q-29-29-71-29t-71 29q-29 29-29 71t29 71q29 29 71 29t71-29ZM160-520h480v-40q0-17 11.5-28.5T680-600q17 0 28.5 11.5T720-560v40h80v-120H160v120Z") }
private val BadgeStar by lazy { symbol("Star", "M480-269 314-169q-11 7-23 6t-21-8q-9-7-14-17.5t-2-23.5l44-189-147-127q-10-9-12.5-20.5T140-571q4-11 12-18t22-9l194-17 75-178q5-12 15.5-18t21.5-6q11 0 21.5 6t15.5 18l75 178 194 17q14 2 22 9t12 18q4 11 1.5 22.5T809-528L662-401l44 189q3 13-2 23.5T690-171q-9 7-21 8t-23-6L480-269Z") }
