package io.github.anshuly315.gunjan.radio.ui

import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.layout.positionInWindow
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.drawBackdrop
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.anshuly315.gunjan.radio.ui.icons.ArrowBack
import io.github.anshuly315.gunjan.radio.ui.icons.Shuffle
import io.github.anshuly315.gunjan.radio.ui.icons.Favorite
import io.github.anshuly315.gunjan.radio.ui.icons.Category
import io.github.anshuly315.gunjan.radio.ui.icons.QueueMusic
import kotlinx.coroutines.launch
import io.github.anshuly315.gunjan.radio.data.RadioBrowserApi
import io.github.anshuly315.gunjan.radio.data.RadioFacet
import io.github.anshuly315.gunjan.radio.data.RadioPlayer
import io.github.anshuly315.gunjan.radio.data.RadioStation
import io.github.anshuly315.gunjan.radio.data.RadioStore
import io.github.anshuly315.gunjan.radio.local.LocalMusic
import io.github.anshuly315.gunjan.radio.local.LocalPlayer
import io.github.anshuly315.gunjan.radio.local.LocalSong

/** The app theme's colours and glass switch, handed in by the tab host so Radio and Local follow Settings. */
@androidx.compose.runtime.Immutable
data class RadioTheme(
    val bg: Color = Color(0xFF0E1110),
    val surface: Color = Color(0xFF1D2220),
    val accent: Color = Color(0xFFA9E5C0),
    val onAccent: Color = Color(0xFF0B2A1A),
    val muted: Color = Color(0xFF9BA6A0),
    val ink: Color = Color(0xFFF2F5F3),
    val dark: Boolean = true,
    val glass: Boolean = true,
    /** 0 clear .. 1 frosted (Settings > Glass strength); 0.5 is the stock look. */
    val glassStrength: Float = 0.5f,
    /** Radio's own look: warm amber light and three coloured glows behind the glass, after SolCube and Zenith. */
    val warm: Boolean = false,
    /** False draws the page on its plain colour, with no glows (Settings → Background → Flat). */
    val ambient: Boolean = true,
    /** The three glows behind the glass in the warm look, top-left, mid-right, bottom-left. */
    val glows: List<Color> = listOf(Color(0xFFFF9A45), Color(0xFFC0508F), Color(0xFF4F78FF)),
)

val LocalRadioTheme = androidx.compose.runtime.staticCompositionLocalOf { RadioTheme() }

internal val Bg: Color @androidx.compose.runtime.Composable get() = LocalRadioTheme.current.bg
internal val Surface: Color @androidx.compose.runtime.Composable get() = LocalRadioTheme.current.surface
internal val Mint: Color @androidx.compose.runtime.Composable get() = LocalRadioTheme.current.accent
internal val OnMint: Color @androidx.compose.runtime.Composable get() = LocalRadioTheme.current.onAccent
internal val Muted: Color @androidx.compose.runtime.Composable get() = LocalRadioTheme.current.muted
internal val Ink: Color @androidx.compose.runtime.Composable get() = LocalRadioTheme.current.ink

/** Text and icons on an Ink-filled control. Not [Bg]: with the gradient look Bg is transparent, which blanked the album's Play pill. */
internal val OnInk: Color @androidx.compose.runtime.Composable get() =
    if (LocalRadioTheme.current.ink.luminance() > 0.5f) Color(0xFF15110D) else Color.White

/** A faint wash of the text colour: unselected chips and pills, readable in either theme. */
internal val Wash: Color @androidx.compose.runtime.Composable get() = Ink.copy(alpha = 0.08f)

/** The backdrop the glass panels of Radio and Local refract (the ambient page background). */
internal val LocalGlassSource = androidx.compose.runtime.compositionLocalOf<com.kyant.backdrop.backdrops.LayerBackdrop?> { null }

/**
 * Liquid glass like the SimpMusic pages: blur, vibrancy and lens over the page backdrop, with a rim
 * light. Follows the Liquid glass setting: off, or with no backdrop, it is a flat translucent pill.
 */
@androidx.compose.runtime.Composable
internal fun Modifier.glass(shape: androidx.compose.ui.graphics.Shape): Modifier {
    val theme = LocalRadioTheme.current
    val backdrop = LocalGlassSource.current
    val edge = if (theme.dark) Color.White else Color.Black
    val rim = androidx.compose.ui.graphics.Brush.verticalGradient(listOf(edge.copy(alpha = if (theme.dark) 0.4f else 0.18f), edge.copy(alpha = 0.06f)))
    if (backdrop == null || !theme.glass) {
        // No glass: a light frosted wash rather than a solid grey slab, so tiles and buttons keep
        // the page's colour showing through, like the YouTube tab's tiles.
        val fill = if (theme.surface.alpha < 1f) theme.surface else if (theme.dark) Color.White.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.6f)
        return this.clip(shape)
            .background(fill)
            .border(1.dp, rim, shape)
    }
    return this.drawBackdrop(
        backdrop = backdrop,
        effects = {
            vibrancy()
            colorControls(brightness = 0.05f, contrast = 1f, saturation = 1.5f)
            blur(10f.dp.toPx() * (0.4f + 1.2f * theme.glassStrength))
            lens(12f.dp.toPx(), size.minDimension / 2f, true)
        },
        shape = { shape },
        onDrawSurface = {
            val tint = 0.5f + theme.glassStrength
            drawRect(if (theme.dark) Color.White.copy(alpha = 0.08f * tint) else Color.White.copy(alpha = (0.35f * tint).coerceAtMost(0.8f)))
        },
    ).border(1.dp, rim, shape)
}

/**
 * A content card: a soft wash and a hairline rim, no glass. Glass is for what floats over the content
 * (search fields, header buttons, sort pills, the selection bar, the tab bar and mini player), as
 * Apple's materials guidance has it; tiles, rows, chips and cards in the content use this
 * (design audit 2026-12-21, decision 2).
 */
@androidx.compose.runtime.Composable
internal fun Modifier.card(shape: androidx.compose.ui.graphics.Shape): Modifier {
    val theme = LocalRadioTheme.current
    val edge = if (theme.dark) Color.White else Color.Black
    val rim = androidx.compose.ui.graphics.Brush.verticalGradient(listOf(edge.copy(alpha = if (theme.dark) 0.16f else 0.1f), edge.copy(alpha = 0.04f)))
    val fill = if (theme.dark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.62f)
    return this.clip(shape).background(fill).border(1.dp, rim, shape)
}

/** The page: ambient glows are the glass source; [content] sits beside it, never inside it. */
@androidx.compose.runtime.Composable
internal fun GlassPage(modifier: Modifier = Modifier, content: @androidx.compose.runtime.Composable () -> Unit) {
    val backdrop = com.kyant.backdrop.backdrops.rememberLayerBackdrop()
    Box(modifier.fillMaxSize()) {
        Box(Modifier.matchParentSize().ambientBackdrop().layerBackdrop(backdrop))
        androidx.compose.runtime.CompositionLocalProvider(LocalGlassSource provides backdrop) { content() }
        StatusBarEdge()
    }
}

/**
 * The scroll edge under the status bar: lists run edge to edge, so without it a row scrolled up sits
 * under the clock ("1364 stations" did). A short fade from the page colour, as the Apple scroll edge
 * effect does, rather than a solid bar. Draws nothing to touch: it only paints.
 */
@androidx.compose.runtime.Composable
private fun androidx.compose.foundation.layout.BoxScope.StatusBarEdge() {
    val t = LocalRadioTheme.current
    // With the gradient look the page colour is transparent; fade from the warm base instead.
    val edge = if (t.bg.alpha > 0f) t.bg else if (t.dark) Color(0xFF0D0907) else Color(0xFFFBF5EF)
    val inset = androidx.compose.foundation.layout.WindowInsets.statusBars
        .asPaddingValues().calculateTopPadding()
    if (inset == 0.dp) return
    Box(
        Modifier.align(Alignment.TopCenter).fillMaxWidth().height(inset + 14.dp)
            .background(androidx.compose.ui.graphics.Brush.verticalGradient(
                0f to edge.copy(alpha = 0.94f), inset.value / (inset.value + 14f) to edge.copy(alpha = 0.7f), 1f to Color.Transparent,
            )),
    )
}

/** The page backdrop: the theme background with two soft glows of the accent, so the glass has something to frost. */
@androidx.compose.runtime.Composable
internal fun Modifier.ambientBackdrop(): Modifier {
    val t = LocalRadioTheme.current
    if (!t.ambient) return this.background(t.bg)
    if (t.warm) {
        val amber = t.glows[0].copy(alpha = if (t.dark) 0.42f else 0.34f)
        val plum = t.glows[1].copy(alpha = if (t.dark) 0.28f else 0.22f)
        val blue = t.glows[2].copy(alpha = if (t.dark) 0.22f else 0.18f)
        return this.background(t.bg)
            .background(androidx.compose.ui.graphics.Brush.radialGradient(listOf(amber, Color.Transparent), center = androidx.compose.ui.geometry.Offset(120f, 160f), radius = 1100f))
            .background(androidx.compose.ui.graphics.Brush.radialGradient(listOf(plum, Color.Transparent), center = androidx.compose.ui.geometry.Offset(1250f, 1300f), radius = 1000f))
            .background(androidx.compose.ui.graphics.Brush.radialGradient(listOf(blue, Color.Transparent), center = androidx.compose.ui.geometry.Offset(100f, 2600f), radius = 1100f))
    }
    val glowA = t.accent.copy(alpha = if (t.dark) 0.2f else 0.28f)
    val glowB = androidx.compose.ui.graphics.lerp(t.accent, Color(0xFF607CFF), 0.6f).copy(alpha = if (t.dark) 0.2f else 0.24f)
    return this.background(t.bg).background(
        androidx.compose.ui.graphics.Brush.radialGradient(listOf(glowA, Color.Transparent), center = androidx.compose.ui.geometry.Offset(150f, 250f), radius = 900f),
    ).background(
        androidx.compose.ui.graphics.Brush.radialGradient(listOf(glowB, Color.Transparent), center = androidx.compose.ui.geometry.Offset(1000f, 1500f), radius = 1100f),
    )
}


private enum class StationSort(val label: String) {
    Default("Default order"),
    NameAsc("Name A–Z"),
    NameDesc("Name Z–A"),
    Popular("Most popular"),
    Quality("Highest bitrate"),
    Country("Country"),
    Language("Language"),
}

private fun List<RadioStation>.sortedBy(sort: StationSort): List<RadioStation> =
    when (sort) {
        StationSort.Default -> this
        StationSort.NameAsc -> sortedBy { it.name.trim().lowercase() }
        StationSort.NameDesc -> sortedByDescending { it.name.trim().lowercase() }
        StationSort.Popular -> sortedByDescending { it.votes }
        StationSort.Quality -> sortedByDescending { it.bitrate }
        StationSort.Country -> sortedWith(compareBy({ it.country.isBlank() }, { it.country.lowercase() }, { it.name.lowercase() }))
        StationSort.Language -> sortedWith(compareBy({ it.language.isBlank() }, { it.language.lowercase() }, { it.name.lowercase() }))
    }

/** Plays one random station from the whole directory. */
private fun playRandom(scope: kotlinx.coroutines.CoroutineScope, api: RadioBrowserApi, player: RadioPlayer) {
    scope.launch {
        val s = runCatching { api.random() }.getOrNull() ?: return@launch
        player.play(listOf(s), 0, "Random station")
    }
}

@Composable
private fun RandomButton(onClick: () -> Unit) {
    Box(Modifier.padding(start = 8.dp)) {
        GlassCircleButton("Play a random station", size = 40.dp, onClick = onClick) {
            androidx.compose.material3.Icon(io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons.Shuffle, null, tint = Ink, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun SortButton(
    sort: StationSort,
    onSort: (StationSort) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier.glass(RoundedCornerShape(50)).clickable { open = true }
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Sort", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(" ▾", color = Muted, fontSize = 14.sp)
        }
        JellyMenu(expanded = open, onDismissRequest = { open = false }) {
            StationSort.values().forEach { o ->
                DropdownMenuItem(
                    text = { Text(if (o == sort) "✓ ${o.label}" else o.label) },
                    onClick = { onSort(o); open = false },
                )
            }
        }
    }
}

internal sealed interface Page {
    data object Home : Page
    data class Stations(val title: String, val load: suspend () -> List<RadioStation>) : Page
    data class Facets(val title: String, val kind: String) : Page
    data object Favourites : Page
    data object Near : Page
    data object Podcasts : Page
    data class Station(val station: RadioStation) : Page
}

internal sealed interface Load<out T> {
    data object Loading : Load<Nothing>
    data class Failed(val message: String) : Load<Nothing>
    data class Ready<T>(val value: T) : Load<T>
}

/** The Radio tab: Popular and Trending on the home page, then Countries, Languages and Genres, search, Favourites. */
@Composable
fun RadioScreen(
    api: RadioBrowserApi,
    store: RadioStore,
    player: RadioPlayer,
    localPlayer: LocalPlayer,
    modifier: Modifier = Modifier,
    bottomPadding: androidx.compose.ui.unit.Dp = 120.dp,
) {
    val stack = remember { mutableStateListOf<Page>(Page.Home) }
    val modeState = rememberViewMode(store)
    val page = stack.last()
    BackHandler(enabled = stack.size > 1) { stack.removeAt(stack.lastIndex) }
    val flight = remember { TileFlight() }
    val badge = remember(page) { radioBadgeFor(page) }
    var hostPos by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    GlassPage(modifier) {
        androidx.compose.runtime.CompositionLocalProvider(LocalTileFlight provides flight, LocalHeaderBadge provides badge) {
        Box(Modifier.fillMaxSize().onGloballyPositioned { hostPos = it.positionInWindow() }) {
        Box(Modifier.fillMaxSize().unfurl(flight)) {
        when (page) {
            Page.Home -> HomePage(api, store, player, bottomPadding) { stack.add(it) }
            is Page.Stations -> StationListPage(page.title, page.load, api, store, player, modeState, bottomPadding) { stack.removeAt(stack.lastIndex) }
            is Page.Facets -> FacetBrowsePage(page.title, page.kind, api, store, bottomPadding, { stack.removeAt(stack.lastIndex) }) { stack.add(it) }
            Page.Favourites -> FavouritesPage(api, store, player, modeState, bottomPadding) { stack.removeAt(stack.lastIndex) }
            Page.Near -> NearMePage(api, store, player, modeState, bottomPadding) { stack.removeAt(stack.lastIndex) }
            Page.Podcasts -> PodcastsPage(player, bottomPadding) { stack.removeAt(stack.lastIndex) }
            is Page.Station -> StationPage(page.station, api, store, player, bottomPadding, { stack.removeAt(stack.lastIndex) }) { stack.add(Page.Station(it)) }
        }
        }
        TileFlightOverlay(flight, badge, hostPos)
        }
        }
    }
}

/** The banner a Radio page gets, matching the tile that opens it. */
private fun radioBadgeFor(page: Page): HeaderBadge? = when (page) {
    Page.Favourites -> HeaderBadge("Favourites", io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons.Favorite, Color(0xFFFF8FB1))
    Page.Near -> HeaderBadge("Near me", null, Color(0xFFFFB25E), Glyphs.Pin)
    Page.Podcasts -> HeaderBadge("Podcasts", null, Color(0xFFFF9A6B), Glyphs.Mic)
    is Page.Facets -> when (page.kind) {
        "tag" -> HeaderBadge("Genres", io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons.Category, Color(0xFFC9A2FF))
        "country" -> HeaderBadge("Countries", null, Color(0xFF8EC5FF), Glyphs.Globe)
        else -> HeaderBadge("Languages", null, Color(0xFF7FD6A5), Glyphs.Letters)
    }
    is Page.Stations -> when (page.title) {
        "Trending now" -> HeaderBadge("Trending", null, Color(0xFFFFD36B), Glyphs.Trend)
        "All stations" -> HeaderBadge("All stations", io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons.QueueMusic, Color(0xFFE9DCCB))
        else -> null
    }
    else -> null
}

@Composable
private fun HomePage(
    api: RadioBrowserApi,
    store: RadioStore,
    player: RadioPlayer,
    bottomPadding: androidx.compose.ui.unit.Dp,
    open: (Page) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var popular by remember { mutableStateOf<Load<List<RadioStation>>>(Load.Loading) }
    var trending by remember { mutableStateOf<Load<List<RadioStation>>>(Load.Loading) }
    var tags by remember { mutableStateOf<List<RadioFacet>>(emptyList()) }
    var countries by remember { mutableStateOf<List<RadioFacet>>(emptyList()) }
    var languages by remember { mutableStateOf<List<RadioFacet>>(emptyList()) }
    var attempt by remember { mutableStateOf(0) }
    val history by store.history.collectAsState()
    var tools by remember { mutableStateOf(false) }
    if (tools) ToolsDialog(player.handler, store) { tools = false }
    // Everything loads side by side: one slow list no longer holds up the others.
    LaunchedEffect(attempt) {
        if (popular !is Load.Ready) popular = Load.Loading
        if (trending !is Load.Ready) trending = Load.Loading
        launch { if (popular !is Load.Ready) popular = runCatching { Load.Ready(api.popular().filterNot(::hiddenFromHome)) }.getOrElse { Load.Failed(it.message ?: "Offline") } }
        launch { if (trending !is Load.Ready) trending = runCatching { Load.Ready(api.trending()) }.getOrElse { Load.Failed(it.message ?: "Offline") } }
        launch { if (tags.isEmpty()) tags = runCatching { api.tags() }.getOrDefault(emptyList()) }
        launch { if (countries.isEmpty()) countries = runCatching { api.countries() }.getOrDefault(emptyList()) }
        launch { if (languages.isEmpty()) languages = runCatching { api.languages() }.getOrDefault(emptyList()) }
    }
    val openStation: (RadioStation) -> Unit = { open(Page.Station(it)) }
    fun openFacet(kind: String, f: RadioFacet) {
        open(
            Page.Stations(f.name.replaceFirstChar { it.uppercase() }) {
                when (kind) {
                    "country" -> api.byCountry(f.code)
                    "language" -> api.byLanguage(f.code)
                    else -> api.byTag(f.code)
                }
            },
        )
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 44.dp, bottom = bottomPadding)) {
        item {
            RadioHeader(onTools = { tools = true }, onRandom = { playRandom(scope, api, player) })
            Spacer(Modifier.height(16.dp))
            Box(Modifier.padding(horizontal = 20.dp)) { NowPlayingCard(player.handler, store, onOpen = openStation) }
            Spacer(Modifier.height(14.dp))
            // With Khoj at the top of the tab, station search lives there.
            if (LocalKhojBar.current == null) {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    SearchBox(query, { query = it }, hint = "Stations, cities, genres, languages") {
                        if (query.isNotBlank()) open(Page.Stations("\"$query\"") { api.search(query.trim()) })
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
            val radioContext = androidx.compose.ui.platform.LocalContext.current
            val radioPrefs = remember { radioContext.getSharedPreferences("radio_view", android.content.Context.MODE_PRIVATE) }
            var tileOrder by remember { mutableStateOf(TileOrder.load(radioPrefs, "tile_order")) }
            var arranging by remember { mutableStateOf(false) }
            val radioTiles = TileOrder.apply(
                listOf(
                    QuickTile("Near me", Color(0xFFFFB25E), Glyphs.Pin) { open(Page.Near) },
                    QuickTile("Favourites", Color(0xFFFF8FB1), IconGlyph(io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons.Favorite)) { open(Page.Favourites) },
                    QuickTile("Trending", Color(0xFFFFD36B), Glyphs.Trend) { open(Page.Stations("Trending now") { api.trending(120) }) },
                    QuickTile("Genres", Color(0xFFC9A2FF), IconGlyph(io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons.Category)) { open(Page.Facets("Genres", "tag")) },
                    QuickTile("Countries", Color(0xFF8EC5FF), Glyphs.Globe) { open(Page.Facets("Countries", "country")) },
                    QuickTile("Languages", Color(0xFF7FD6A5), Glyphs.Letters) { open(Page.Facets("Languages", "language")) },
                    QuickTile("Podcasts", Color(0xFFFF9A6B), Glyphs.Mic) { open(Page.Podcasts) },
                    QuickTile("All stations", Color(0xFFE9DCCB), IconGlyph(io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons.QueueMusic)) { open(Page.Stations("All stations") { api.popular(1000) }) },
                ),
                tileOrder,
            ) { it.label }
            QuickTileGrid(
                radioTiles,
                arranging = arranging,
                onMove = { from, to ->
                    tileOrder = TileOrder.move(radioTiles.map { it.label }, from, to)
                    TileOrder.save(radioPrefs, "tile_order", tileOrder)
                },
                onArrange = { arranging = true },
            )
            ArrangeFooter(arranging, { arranging = it })
            Spacer(Modifier.height(24.dp))
        }
        item {
            when (val p = popular) {
                Load.Loading -> { SectionHeader("Featured"); LoadingRow(196.dp) }
                is Load.Failed -> FailedRow(p.message) { attempt++ }
                is Load.Ready -> {
                    val featured = p.value.take(6)
                    FeaturedCarousel(featured, onPlay = { i -> scope.launch { player.play(featured, i, "Featured") } }, onOpen = openStation)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
        item {
            PresetRow(store, player)
            Spacer(Modifier.height(24.dp))
        }
        // The shelf skips the stations kept off home; they stay in history and under Recent.
        val jumpBackIn = history.filterNot(::hiddenFromHome)
        if (jumpBackIn.isNotEmpty()) {
            item {
                SectionHeader("Jump back in", "All") { open(Page.Favourites) }
                val recent = jumpBackIn.take(15)
                StationShelf(recent, onPlay = { i -> scope.launch { player.play(recent, i, "Recently played") } }, onOpen = openStation)
                Spacer(Modifier.height(24.dp))
            }
        }
        val genres = tags.genres(6)
        if (genres.isNotEmpty()) {
            item {
                SectionHeader("Browse by genre", "All") { open(Page.Facets("Genres", "tag")) }
                GenreGrid(genres) { openFacet("tag", it) }
                Spacer(Modifier.height(24.dp))
            }
        }
        item {
            SectionHeader("Trending now", "Top 100") { open(Page.Stations("Trending now") { api.trending(120) }) }
            when (val t = trending) {
                Load.Loading -> LoadingRow()
                is Load.Failed -> FailedRow(t.message) { attempt++ }
                is Load.Ready -> {
                    val top = t.value.take(5)
                    RankedList(top, onPlay = { i -> scope.launch { player.play(t.value, i, "Trending") } }, onOpen = openStation)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
        (popular as? Load.Ready)?.value?.drop(6)?.takeIf { it.isNotEmpty() }?.let { rest ->
            item {
                SectionHeader("Most loved", "More") { open(Page.Stations("Most loved") { api.popular(200) }) }
                StationShelf(rest, onPlay = { i -> scope.launch { player.play(rest, i, "Most loved") } }, onOpen = openStation)
                Spacer(Modifier.height(24.dp))
            }
        }
        // Languages has its own tile at the top, so no second Languages row down here.
    }
}

@Composable
private fun StationListPage(
    title: String,
    load: suspend () -> List<RadioStation>,
    api: RadioBrowserApi,
    store: RadioStore,
    player: RadioPlayer,
    modeState: androidx.compose.runtime.MutableIntState,
    bottomPadding: androidx.compose.ui.unit.Dp,
    back: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<Load<List<RadioStation>>>(Load.Loading) }
    var sort by remember { mutableStateOf(StationSort.Default) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val filter by remember { io.github.anshuly315.gunjan.radio.data.StationFilters.current(context) }.collectAsState()
    var genreFilter by remember(title) { mutableStateOf(io.github.anshuly315.gunjan.radio.data.GenreFilter()) }
    LaunchedEffect(title) { state = runCatching { Load.Ready(load()) }.getOrElse { Load.Failed(it.message ?: "Offline") } }
    Column(Modifier.fillMaxSize().padding(top = 48.dp)) {
        PageHeader(title, back) {
            SortButton(sort) { sort = it }
            RandomButton { playRandom(scope, api, player) }
        }
        when (val s = state) {
            Load.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = Mint) }
            is Load.Failed -> Text("Couldn't load stations (${s.message}).", color = Muted, modifier = Modifier.padding(20.dp))
            is Load.Ready ->
                if (s.value.isEmpty()) {
                    Text("No stations found.", color = Muted, modifier = Modifier.padding(20.dp))
                } else {
                    val sorted = remember(s.value, sort, filter, genreFilter) { s.value.filter { filter.matches(it) && genreFilter.matches(it) }.sortedBy(sort) }
                    val genres = remember(s.value) { io.github.anshuly315.gunjan.radio.data.commonGenres(s.value, ::isMenuGenre) }
                    StationFilterRow(
                        filter, sorted.size, s.value.size,
                        onChange = { io.github.anshuly315.gunjan.radio.data.StationFilters.set(context, it) },
                        genres = genres, genreFilter = genreFilter, onGenres = { genreFilter = it },
                    )
                    if (sorted.isEmpty()) {
                        Text("No stations here match the filter.", color = Muted, modifier = Modifier.padding(20.dp))
                    } else {
                        StationCollection(sorted, store, modeState, bottomPadding) { i -> scope.launch { player.play(sorted, i, title) } }
                    }
                }
        }
    }
}

@Composable
private fun FavouritesPage(
    api: RadioBrowserApi,
    store: RadioStore,
    player: RadioPlayer,
    modeState: androidx.compose.runtime.MutableIntState,
    bottomPadding: androidx.compose.ui.unit.Dp,
    back: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val favs by store.favourites.collectAsState()
    val history by store.history.collectAsState()
    var showHistory by remember { mutableStateOf(false) }
    var showStats by remember { mutableStateOf(false) }
    var sort by remember { mutableStateOf(StationSort.Default) }
    val list = remember(showHistory, history, favs, sort) { (if (showHistory) history else favs).sortedBy(sort) }
    Column(Modifier.fillMaxSize().padding(top = 48.dp)) {
        PageHeader("My stations", back) {
            SortButton(sort) { sort = it }
            RandomButton { playRandom(scope, api, player) }
        }
        var adding by remember { mutableStateOf(false) }
        Row(
            Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()).padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Chip("Favourites", !showHistory && !showStats) { showHistory = false; showStats = false }
            Chip("Recent", showHistory && !showStats) { showHistory = true; showStats = false }
            Chip("Your stats", showStats) { showStats = true }
            Chip("+ Add stream", false) { adding = true }
        }
        if (adding) {
            AddStreamDialog(onDismiss = { adding = false }) { station ->
                adding = false
                showHistory = false
                scope.launch {
                    // A .pls or .m3u file is opened here for the stream inside it; the id stays the
                    // one from the link typed, so adding it again finds the same station.
                    val resolved = station.copy(streamUrl = io.github.anshuly315.gunjan.radio.data.CustomStreams.resolve(station.streamUrl))
                    if (!store.isFavourite(resolved.uuid)) store.toggleFavourite(resolved)
                    player.play(listOf(resolved), 0, "Favourites")
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        if (showStats) {
            RadioStats(known = history + favs, bottomPadding = bottomPadding) { stations, i -> scope.launch { player.play(stations, i, "Most listened") } }
        } else if (list.isEmpty()) {
            Text(if (showHistory) "Nothing played yet." else "Tap the heart on a station to keep it here.", color = Muted, modifier = Modifier.padding(20.dp))
        } else {
            StationCollection(list, store, modeState, bottomPadding) { i -> scope.launch { player.play(list, i, if (showHistory) "Recently played" else "Favourites") } }
        }
    }
}

/**
 * Section colours, softened (Anshul's choice 2026-12-21, the "middle option" of the design audit):
 * every section keeps its own colour, but as a pale tint with the icon in that colour, instead of a
 * bright filled disc with a white icon and a coloured glow. Eleven bright discs on one screen drowned
 * out the tab's own colour, which is the one that means "play" or "act".
 */
internal object SoftTint {
    /** The disc behind a section icon. */
    fun disc(tint: Color, dark: Boolean): Color = tint.copy(alpha = if (dark) 0.2f else 0.22f)
    /** The icon on that disc: the colour itself on dark, a deeper shade of it on light (≥ 3:1). */
    fun glyph(tint: Color, dark: Boolean): Color =
        if (dark) androidx.compose.ui.graphics.lerp(tint, Color.White, 0.12f) else androidx.compose.ui.graphics.lerp(tint, Color.Black, 0.5f)
    /** The faint wash of the colour across a tile or header. */
    fun wash(dark: Boolean): Float = if (dark) 0.1f else 0.12f
}

/** The round Local shortcut shown in a page header in place of its title; [bounds] is where it sits in the window. */
internal class HeaderBadge(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector?,
    val tint: Color,
    val glyph: (@Composable (Color) -> Unit)? = null,
) {
    var bounds by mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
    var arrived by mutableStateOf(true)
}

@Composable
private fun BadgeGlyph(badge: HeaderBadge, size: androidx.compose.ui.unit.Dp) {
    val ink = SoftTint.glyph(badge.tint, LocalRadioTheme.current.dark)
    when {
        badge.glyph != null -> badge.glyph.invoke(ink)
        badge.icon != null -> androidx.compose.material3.Icon(badge.icon, contentDescription = null, tint = ink, modifier = Modifier.size(size))
    }
}

/**
 * A tile on My Music's or Radio's grid opening its page: the tapped tile (window [start]) rises
 * into the page's header banner, its name sliding over beside the icon, while the page unfurls
 * from the top behind it. [progress] runs 0 to 1; 1 when nothing is flying.
 */
internal class TileFlight {
    var start by mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
    var progress by androidx.compose.runtime.mutableFloatStateOf(1f)
    fun launch(from: androidx.compose.ui.geometry.Rect?) {
        if (from == null) return
        start = from
        progress = 0f
    }
}

internal val LocalTileFlight = androidx.compose.runtime.compositionLocalOf<TileFlight?> { null }

/** The page unfurling from the top while a tile flies into its header. */
internal fun Modifier.unfurl(flight: TileFlight?): Modifier =
    if (flight == null) this else this.drawWithContent {
        val k = flight.progress
        if (k >= 1f) drawContent()
        else clipRect(bottom = size.height * (0.12f + 0.88f * k)) { this@drawWithContent.drawContent() }
    }.graphicsLayer { alpha = (0.35f + flight.progress * 0.65f).coerceAtMost(1f) }

/** Draws the flying tile; place it last in the page host, whose window position is [hostPos]. */
@Composable
internal fun TileFlightOverlay(flight: TileFlight, badge: HeaderBadge?, hostPos: androidx.compose.ui.geometry.Offset) {
    val start = flight.start ?: return
    if (badge == null) {
        // The page has no banner to land on: nothing to fly, so just let it show.
        LaunchedEffect(start) { flight.start = null; flight.progress = 1f }
        return
    }
    val end = badge.bounds ?: return
    val anim = remember(start) { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(start) {
        try {
            anim.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.82f, stiffness = 210f)) { flight.progress = value.coerceIn(0f, 1f) }
        } finally {
            // In a finally: an interrupted flight still has to land, or the banner stays hidden.
            flight.progress = 1f
            flight.start = null
            badge.arrived = true
        }
    }
    val k = anim.value
    fun lerpF(a: Float, b: Float) = a + (b - a) * k
    val d = androidx.compose.ui.platform.LocalDensity.current
    val shape = io.github.anshuly315.gunjan.radio.ui.appRounded(22.dp)
    val dark = LocalRadioTheme.current.dark
    val tint = badge.tint
    Box(
        Modifier
            .offset { androidx.compose.ui.unit.IntOffset((lerpF(start.left, end.left) - hostPos.x).toInt(), (lerpF(start.top, end.top) - hostPos.y).toInt()) }
            .size(with(d) { lerpF(start.width, end.width).toDp() }, with(d) { lerpF(start.height, end.height).toDp() })
            .clip(shape)
            .background(if (dark) Color(0xFF15110D) else Color.White.copy(alpha = 0.9f))
            .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(tint.copy(alpha = SoftTint.wash(dark) + 0.06f * k), tint.copy(alpha = SoftTint.wash(dark) * (1f - 0.7f * k)))))
            .border(1.dp, tint.copy(alpha = 0.22f), shape),
    ) {
        // The icon moves from the tile's centre-top to the banner's left edge, the name from under
        // it to beside it, growing from the tile's label size to the banner's title size.
        Box(
            Modifier.align(androidx.compose.ui.BiasAlignment(lerpF(0f, -1f), lerpF(-0.42f, 0f)))
                .padding(start = (10f * k).dp)
                .size(38.dp).clip(CircleShape)
                .background(SoftTint.disc(tint, dark)),
            contentAlignment = Alignment.Center,
        ) { BadgeGlyph(badge, 20.dp) }
        Text(
            badge.label,
            color = Ink,
            fontSize = lerpF(12.5f, 20f).sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            modifier = Modifier.align(androidx.compose.ui.BiasAlignment(lerpF(0f, -1f), lerpF(0.62f, 0f))).padding(start = (60f * k).dp),
        )
    }
}

internal val LocalHeaderBadge = androidx.compose.runtime.compositionLocalOf<HeaderBadge?> { null }

@Composable
internal fun PageHeader(
    title: String,
    back: (() -> Unit)?,
    trailing: @Composable () -> Unit = {},
) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (back != null) {
            Box(Modifier.padding(start = 8.dp, end = 12.dp)) {
                GlassCircleButton("Back", size = 42.dp, onClick = back) {
                    androidx.compose.material3.Icon(io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons.ArrowBack, null, tint = Ink, modifier = Modifier.size(20.dp))
                }
            }
        } else {
            Spacer(Modifier.width(8.dp))
        }
        val badge = LocalHeaderBadge.current
        val flying = LocalTileFlight.current?.start != null
        if (badge != null) {
            // A My Music section page: its tile's icon and colour on a small banner, the same card
            // for every section (Songs, Albums, Artists, Genres, Playlists, Favourites, Folders).
            val shape = io.github.anshuly315.gunjan.radio.ui.appRounded(22.dp)
            Row(
                Modifier.weight(1f).height(56.dp)
                    .onGloballyPositioned { badge.bounds = it.boundsInWindow() }
                    .graphicsLayer { alpha = if (flying) 0f else 1f }
                    .clip(shape)
                    .background(if (LocalRadioTheme.current.dark) Color(0xFF15110D) else Color.White.copy(alpha = 0.75f))
                    .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(badge.tint.copy(alpha = SoftTint.wash(LocalRadioTheme.current.dark) + 0.06f), badge.tint.copy(alpha = 0.03f))))
                    .border(1.dp, badge.tint.copy(alpha = 0.22f), shape)
                    .semantics { contentDescription = title }
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(38.dp).clip(CircleShape).background(SoftTint.disc(badge.tint, LocalRadioTheme.current.dark)),
                    contentAlignment = Alignment.Center,
                ) {
                    BadgeGlyph(badge, 20.dp)
                }
                Spacer(Modifier.width(12.dp))
                Text(title.replaceFirstChar { it.uppercase() }, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.width(8.dp))
        } else {
            Text(title.replaceFirstChar { it.uppercase() }, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        }
        trailing()
    }
}

@Composable
internal fun Chip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        Modifier.clip(RoundedCornerShape(50)).background(if (selected) Mint else Color.Transparent)
            .then(if (selected) Modifier else Modifier.background(Wash))
            .clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 9.dp),
    ) {
        Text(text, color = if (selected) OnMint else Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false)
    }
}

/** The "more" chip: tap or long-press to fold the extra chips in or out. The arrow is the hint. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun MoreChip(
    label: String,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    Box(
        Modifier.glass(RoundedCornerShape(50))
            .combinedClickable(onClick = onToggle, onLongClick = onToggle).padding(horizontal = 16.dp, vertical = 9.dp),
    ) {
        Text(label + if (expanded) " ▴" else " ▾", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun SearchBox(
    value: String,
    onChange: (String) -> Unit,
    hint: String = "Search stations, countries, genres",
    onSearch: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().height(48.dp).glass(io.github.anshuly315.gunjan.radio.ui.appRounded(24.dp)).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("⌕", color = Muted, fontSize = 20.sp)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Text(hint, color = Muted, fontSize = 14.sp)
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = TextStyle(color = Ink, fontSize = 14.sp),
                cursorBrush = SolidColor(Mint),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Search),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = { onSearch() }),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}


private enum class LocalSort(val label: String) {
    Title("Title A–Z"),
    Artist("Artist"),
    Album("Album"),
    Newest("Recently added"),
    Longest("Longest first"),
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun LocalMusicPage(
    player: LocalPlayer,
    bottomPadding: androidx.compose.ui.unit.Dp,
    back: (() -> Unit)?,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val permission =
        if (android.os.Build.VERSION.SDK_INT >= 33) android.Manifest.permission.READ_MEDIA_AUDIO else android.Manifest.permission.READ_EXTERNAL_STORAGE
    var granted by remember {
        mutableStateOf(androidx.core.content.ContextCompat.checkSelfPermission(context, permission) == android.content.pm.PackageManager.PERMISSION_GRANTED)
    }
    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { granted = it }
    var songs by remember { mutableStateOf<List<LocalSong>?>(null) }
    var query by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(LocalSort.Title) }
    var sortOpen by remember { mutableStateOf(false) }
    var mixKey by remember { mutableStateOf<String?>(null) }
    val seed = remember { System.currentTimeMillis() / 3_600_000L }
    val stats = remember { io.github.anshuly315.gunjan.radio.local.PlayStats(context) }
    var scanned by remember { mutableStateOf<List<LocalSong>?>(null) }
    var excluded by remember { mutableStateOf(io.github.anshuly315.gunjan.radio.local.LocalFolders.excluded(context)) }
    var foldersOpen by remember { mutableStateOf(false) }
    // Rescans when MediaStore changes (a download finishes, a file is deleted elsewhere), a second
    // after the last change so a burst of edits costs one scan.
    var mediaVersion by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    androidx.compose.runtime.DisposableEffect(granted) {
        val observer =
            object : android.database.ContentObserver(android.os.Handler(android.os.Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) { mediaVersion++ }
            }
        if (granted) context.contentResolver.registerContentObserver(android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, true, observer)
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }
    LaunchedEffect(granted, mediaVersion) {
        if (!granted) return@LaunchedEffect
        if (mediaVersion > 0) kotlinx.coroutines.delay(1_000)
        scanned = LocalMusic.scan(context)
    }
    LaunchedEffect(scanned, excluded) { songs = scanned?.filter { it.folder !in excluded } }
    var showVybe by remember { mutableStateOf(false) }
    val loadedSongs = songs
    if (showVybe && loadedSongs != null) {
        androidx.activity.compose.BackHandler { showVybe = false }
        // The same coloured banner as the other My Music pages, with the Vybe tile's boombox.
        val vybeBadge =
            remember {
                HeaderBadge("Vybe", null, Color(0xFFFF9A6B)) { c ->
                    androidx.compose.material3.Icon(
                        androidx.compose.ui.res.painterResource(io.github.anshuly315.gunjan.radio.R.drawable.ic_vybe_boombox),
                        null,
                        tint = c,
                        modifier = Modifier.size(width = 20.dp, height = 14.dp),
                    )
                }
            }
        androidx.compose.runtime.CompositionLocalProvider(LocalHeaderBadge provides vybeBadge) {
            VybePage(loadedSongs, player, bottomPadding) { showVybe = false }
        }
        return
    }
    Column(Modifier.fillMaxSize().padding(top = 48.dp)) {
        if (!granted) {
            PageHeader("My Music", back)
            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Allow access to the music on your phone to play it here.", color = Muted, fontSize = 15.sp)
                Spacer(Modifier.height(16.dp))
                Chip("Allow access", true) { launcher.launch(permission) }
            }
            return@Column
        }
        val all = songs
        if (all == null) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = Mint) }
            return@Column
        }
        if (all.isEmpty()) {
            PageHeader("My Music", back)
            Text(
                if (scanned.isNullOrEmpty()) "No music files found on this phone." else "Every folder is switched off.",
                color = Muted, modifier = Modifier.padding(20.dp),
            )
            if (!scanned.isNullOrEmpty()) Box(Modifier.padding(horizontal = 20.dp)) { Chip("Choose folders", true) { foldersOpen = true } }
            val every0 = scanned
            if (foldersOpen && every0 != null) {
                LocalFolderDialog(every0, excluded, { foldersOpen = false }) { chosen ->
                    io.github.anshuly315.gunjan.radio.local.LocalFolders.setExcluded(context, chosen)
                    excluded = chosen
                    foldersOpen = false
                }
            }
            return@Column
        }
        val showMixes = remember { RadioStore(context).showSmartMixes }
        val mixes = remember(all, seed, showMixes) { if (showMixes) io.github.anshuly315.gunjan.radio.local.SmartMixes.build(all, stats, seed) else emptyList() }
        LocalHome(
            all = all,
            mixes = mixes,
            player = player,
            bottomPadding = bottomPadding,
            onVybe = { showVybe = true },
            onDeleted = { ids -> scanned = scanned?.filterNot { it.id in ids } },
            onHideFolder = { folder ->
                val chosen = excluded + folder
                io.github.anshuly315.gunjan.radio.local.LocalFolders.setExcluded(context, chosen)
                excluded = chosen
            },
            onRescanFolder = { folder ->
                // MediaStore rescans a whole directory when handed its path; the change observer
                // above then reloads the list. The explicit bump covers a scan that changed nothing.
                val dir = java.io.File(android.os.Environment.getExternalStorageDirectory(), folder).absolutePath
                android.widget.Toast.makeText(context, "Rescanning ${folderName(folder)}…", android.widget.Toast.LENGTH_SHORT).show()
                android.media.MediaScannerConnection.scanFile(context.applicationContext, arrayOf(dir), null) { _, _ ->
                    android.os.Handler(android.os.Looper.getMainLooper()).post { mediaVersion++ }
                }
            },
            onChooseFolders = { foldersOpen = true },
            sortLabel = sort.label,
            sorter = { list ->
                when (sort) {
                    LocalSort.Title -> list.sortedBy { it.title.lowercase() }
                    LocalSort.Artist -> list.sortedWith(compareBy({ it.artist.lowercase() }, { it.title.lowercase() }))
                    LocalSort.Album -> list.sortedWith(compareBy({ it.album.lowercase() }, { it.title.lowercase() }))
                    LocalSort.Newest -> list.sortedByDescending { it.addedAt }
                    LocalSort.Longest -> list.sortedByDescending { it.durationMs }
                }
            },
            sortMenu = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                // Vybe and Folders are tiles on the My Music grid now; only Sort stays up here.
                Box {
                    Row(
                        Modifier.glass(RoundedCornerShape(50)).clickable { sortOpen = true }.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Sort", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text(" ▾", color = Muted, fontSize = 14.sp)
                    }
                    JellyMenu(expanded = sortOpen, onDismissRequest = { sortOpen = false }) {
                        LocalSort.values().forEach { o ->
                            DropdownMenuItem(text = { Text(if (o == sort) "✓ ${o.label}" else o.label) }, onClick = { sort = o; sortOpen = false })
                        }
                    }
                }
                }
            },
        )
        val every = scanned
        if (foldersOpen && every != null) {
            LocalFolderDialog(every, excluded, { foldersOpen = false }) { chosen ->
                io.github.anshuly315.gunjan.radio.local.LocalFolders.setExcluded(context, chosen)
                excluded = chosen
                foldersOpen = false
            }
        }
    }
}

@Composable
internal fun LocalArt(
    song: LocalSong,
    modifier: Modifier,
    corner: androidx.compose.ui.unit.Dp = 14.dp,
) {
    Box(modifier.clip(RoundedCornerShape(corner)).background(Surface)) {
        val fallback: @Composable () -> Unit = { MonogramArt(song.title, song.title, station = false, artist = song.artist) }
        coil3.compose.SubcomposeAsyncImage(
            model = song.albumArt,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            loading = { fallback() },
            error = { fallback() },
        )
    }
}

/** The Local tab: music files on the phone. */
@Composable
fun LocalMusicScreen(
    player: LocalPlayer,
    bottomPadding: androidx.compose.ui.unit.Dp = 120.dp,
    modifier: Modifier = Modifier,
) {
    GlassPage(modifier) { LocalMusicPage(player, bottomPadding, null) }
}

/**
 * Stations kept off Radio's home (Featured, Most loved and Jump back in), matched by name since
 * the directory lists the same station under several entries. Anshul's choice, 2026-12-19 and 21.
 */
private val HIDDEN_FROM_HOME = setOf("mangoradio")

private fun hiddenFromHome(s: RadioStation): Boolean =
    s.name.lowercase().filter { it.isLetterOrDigit() } in HIDDEN_FROM_HOME

/**
 * Radio stats: how much radio this phone has played, and the stations it played most, with a bar
 * for each against the top one. From [io.github.anshuly315.gunjan.radio.data.RadioListenLog].
 */
@Composable
private fun RadioStats(
    known: List<RadioStation>,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onPlay: (List<RadioStation>, Int) -> Unit,
) {
    val all by io.github.anshuly315.gunjan.radio.data.RadioListenLog.all.collectAsState()
    val byId = remember(known) { known.associateBy { it.uuid } }
    val top =
        remember(all, byId) {
            all.entries
                .filter { it.value.seconds >= 60 }
                .sortedByDescending { it.value.seconds }
                .mapNotNull { (id, s) -> byId[id]?.let { it to s } }
                .take(20)
        }
    val total = all.values.sumOf { it.seconds }
    androidx.compose.foundation.lazy.LazyColumn(
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth().card(io.github.anshuly315.gunjan.radio.ui.appRounded(22.dp)).padding(16.dp)) {
                StatFact("Listened", if (total > 0) listenTime(total) else "—", Modifier.weight(1f))
                StatFact("Stations", all.count { it.value.seconds >= 60 }.toString(), Modifier.weight(1f))
                StatFact("Plays", all.values.sumOf { it.plays }.toString(), Modifier.weight(1f))
            }
        }
        if (top.isEmpty()) {
            item { Text("Listen to a station for a minute and it shows up here.", color = Muted, modifier = Modifier.padding(vertical = 12.dp)) }
        } else {
            item { Text("Most listened", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp)) }
            val stations = top.map { it.first }
            val most = top.first().second.seconds.coerceAtLeast(1)
            items(top.size) { i ->
                val (station, stat) = top[i]
                Row(
                    Modifier.fillMaxWidth().clip(io.github.anshuly315.gunjan.radio.ui.appRounded(16.dp)).clickable { onPlay(stations, i) }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("${i + 1}", color = Muted, fontSize = 14.sp, modifier = Modifier.width(26.dp))
                    StationArt(station, Modifier.size(48.dp), corner = 12.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(station.name, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(6.dp))
                        Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50)).background(Muted.copy(alpha = 0.25f))) {
                            Box(Modifier.fillMaxWidth(stat.seconds.toFloat() / most).height(4.dp).clip(RoundedCornerShape(50)).background(Mint))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(listenTime(stat.seconds), color = Muted, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun StatFact(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, color = Muted, fontSize = 12.sp)
        Text(value, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}
