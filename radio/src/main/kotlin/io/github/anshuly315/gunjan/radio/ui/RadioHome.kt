package io.github.anshuly315.gunjan.radio.ui

import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import io.github.anshuly315.gunjan.radio.data.genre
import io.github.anshuly315.gunjan.radio.data.shortCountry

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.zIndex
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.anshuly315.gunjan.radio.data.IcyReader
import io.github.anshuly315.gunjan.radio.data.RadioFacet
import io.github.anshuly315.gunjan.radio.data.RadioSongLog
import io.github.anshuly315.gunjan.radio.data.RadioStation
import io.github.anshuly315.gunjan.radio.data.RadioStore
import io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons
import io.github.anshuly315.gunjan.radio.ui.icons.Pause
import io.github.anshuly315.gunjan.radio.ui.icons.PlayArrow
import io.github.anshuly315.gunjan.radio.ui.icons.Shuffle
import io.github.anshuly315.gunjan.radio.ui.icons.Settings
import kotlinx.coroutines.delay

/** Tile colours for genre cards: deep, warm-to-cool, each readable under white text. */
private val GenreTints =
    listOf(
        Color(0xFFE0651F) to Color(0xFF7A2410),
        Color(0xFF5B2A8C) to Color(0xFF241046),
        Color(0xFF0F6A6A) to Color(0xFF0A3030),
        Color(0xFFB0263A) to Color(0xFF520E1A),
        Color(0xFF2A5AD1) to Color(0xFF132766),
        Color(0xFFA8862A) to Color(0xFF443410),
    )

/** Words in Radio Browser's tag list that describe the medium, not the music: no use as a genre. */

/** Tags that are really music styles (the directory's tag list also holds places, years and slogans). */
private val KnownGenres = setOf(
    "pop", "rock", "news", "jazz", "classical", "dance", "talk", "electronic", "oldies", "country", "hip hop", "hiphop",
    "christian", "chillout", "80s", "90s", "70s", "60s", "bollywood", "folk", "latin", "reggae", "metal", "ambient", "blues",
    "soul", "house", "lounge", "sports", "techno", "classic rock", "indie", "r&b", "rnb", "gospel", "trance", "alternative",
    "world music", "easy listening", "punk", "disco", "funk", "religious", "islamic", "devotional", "kids", "comedy",
)

internal fun List<RadioFacet>.genres(n: Int): List<RadioFacet> =
    filter { it.name.lowercase().trim() in KnownGenres }.distinctBy { it.name.lowercase().replace(" ", "") }.take(n)

/** Radio Browser tags that describe where or how a station broadcasts, not what it plays. */
private val NotGenres = setOf(
    "music", "radio", "fm", "am", "internet", "internet radio", "webradio", "web radio", "online", "online radio", "mp3", "aac",
    "stream", "live", "hd", "24/7", "247", "station", "cdmx", "usa", "uk", "united states", "local", "local news", "public radio",
    "variety", "various", "misc", "other", "general", "entertainment", "free", "free radio",
)
private val Regions = listOf("europe", "america", "asia", "africa", "oceania", "caribbean", "middle east", "scandinavia", "balkan")

/** US states, which Radio Browser uses as tags as often as countries ("virginia", "texas"). */
private val UsStates =
    setOf(
        "alabama", "alaska", "arizona", "arkansas", "california", "colorado", "connecticut", "delaware", "florida", "georgia",
        "hawaii", "idaho", "illinois", "indiana", "iowa", "kansas", "kentucky", "louisiana", "maine", "maryland", "massachusetts",
        "michigan", "minnesota", "mississippi", "missouri", "montana", "nebraska", "nevada", "new hampshire", "new jersey",
        "new mexico", "new york", "north carolina", "north dakota", "ohio", "oklahoma", "oregon", "pennsylvania", "rhode island",
        "south carolina", "south dakota", "tennessee", "texas", "utah", "vermont", "virginia", "washington", "west virginia",
        "wisconsin", "wyoming",
    )

/** Every country and language name Android knows, in English, lower case. */
private val PlaceAndLanguageNames: Set<String> by lazy {
    val en = java.util.Locale.ENGLISH
    (java.util.Locale.getISOCountries().map { java.util.Locale("", it).getDisplayCountry(en) } +
        java.util.Locale.getISOLanguages().map { java.util.Locale(it).getDisplayLanguage(en) })
        .map { it.lowercase() }.filter { it.length > 2 }.toSet()
}

/**
 * Whether a Radio Browser tag reads as a genre for the full Genres list. Looser than the home
 * page's [KnownGenres] so real but rarer genres stay; drops two-letter codes ("be", "ca"), places
 * ("Central-europe", "Germany"), language names and broadcast words ("Music", "FM").
 */
internal fun isGenreTag(name: String): Boolean {
    // Accents dropped first, so "América" is caught as a region.
    val t = java.text.Normalizer.normalize(name.lowercase().trim(), java.text.Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")
    if (t in KnownGenres) return true
    if (t.length <= 2 || t.none { it.isLetter() }) return false
    if (t in NotGenres || t in PlaceAndLanguageNames) return false
    val words = t.replace('-', ' ').replace('_', ' ')
    if (words in PlaceAndLanguageNames) return false
    if (words in UsStates) return false
    return Regions.none { it in words }
}

/**
 * More real genres, beyond the home page's short list, for a station list's genre menu. The menu
 * offers only these and [KnownGenres]: a looser test let a network's own tags ("Estación",
 * "Moi Merino", "Música") fill the menu, since one network can have hundreds of entries.
 */
private val MenuGenres =
    setOf(
        "hits", "top 40", "classic hits", "adult contemporary", "smooth jazz", "edm", "k-pop", "kpop", "j-pop", "rap", "chill",
        "relax", "relaxing", "acoustic", "instrumental", "soundtrack", "new age", "lofi", "lo-fi", "electro", "deep house",
        "drum and bass", "dubstep", "hard rock", "pop rock", "soft rock", "indian classical", "carnatic", "hindustani", "ghazal",
        "sufi", "qawwali", "punjabi", "bhangra", "bhajan", "salsa", "bachata", "cumbia", "tango", "flamenco", "opera", "baroque",
        "piano", "meditation", "christmas", "chanson", "schlager", "celtic", "bluegrass", "americana", "grunge", "progressive",
        "psytrance", "minimal", "synthwave", "reggaeton", "afrobeat", "highlife", "bossa nova", "samba", "mpb", "fado", "arabic music",
        "pop music", "dance music", "classical music", "rock music", "jazz music", "50s", "00s", "2000s", "2010s",
    )

/** Whether a station's tag is a genre the genre menu may offer (see [MenuGenres]). */
internal fun isMenuGenre(name: String): Boolean {
    val t = java.text.Normalizer.normalize(name.lowercase().trim(), java.text.Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")
    return t in KnownGenres || t in MenuGenres
}

/** "english,german" → "English, German". */
internal fun prettyList(s: String): String =
    s.split(',').map { it.trim() }.filter { it.isNotBlank() }.joinToString(", ") { it.replaceFirstChar { c -> c.uppercase() } }

/** A two-letter country code as its flag (regional indicator pair), which Android draws in colour. */
internal fun flagOf(code: String): String {
    val c = code.trim().uppercase()
    if (c.length != 2 || !c.all { it in 'A'..'Z' }) return "🏳"
    return String(Character.toChars(0x1F1E6 + (c[0] - 'A'))) + String(Character.toChars(0x1F1E6 + (c[1] - 'A')))
}

@Composable
internal fun GlassCircleButton(
    label: String,
    size: Dp = 44.dp,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        Modifier.size(size).glass(CircleShape).clip(CircleShape).clickable(onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** A small clock face, for the sleep timer and alarm tools (no Symbols icon ships in this module). */
@Composable
internal fun TimerGlyph(color: Color, size: Dp = 20.dp) {
    Canvas(Modifier.size(size)) {
        val w = this.size.minDimension
        val stroke = Stroke(width = w * 0.1f, cap = StrokeCap.Round)
        val c = Offset(w / 2, w * 0.56f)
        drawCircle(color, radius = w * 0.38f, center = c, style = stroke)
        drawLine(color, c, Offset(c.x, c.y - w * 0.2f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
        drawLine(color, c, Offset(c.x + w * 0.14f, c.y + w * 0.08f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.36f, w * 0.06f), Offset(w * 0.64f, w * 0.06f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
    }
}

@Composable
internal fun RadioHeader(
    onTools: () -> Unit,
    onRandom: () -> Unit,
) {
    TabBanner("Radio", "Live stations worldwide") {
        GlassCircleButton("Sleep timer and alarm", onClick = onTools) { TimerGlyph(Ink) }
        Spacer(Modifier.width(10.dp))
        GlassCircleButton("Play a random station", onClick = onRandom) {
            Icon(LocalIcons.Shuffle, null, tint = Ink, modifier = Modifier.size(20.dp))
        }
    }
}

/**
 * A tab's banner: title and summary on a card washed in the tab's accent from the left, with a
 * soft glow of it and an accent bar, so the top of each tab stands out as its own place. The
 * YouTube tab draws the same card (TabTitle in composeApp).
 */
@Composable
internal fun TabBanner(title: String, summary: String, actions: @Composable () -> Unit = {}) {
    Column(Modifier.fillMaxWidth()) {
        // Khoj, above the banner, on the tabs that have it: search plus the Live bars settings button.
        LocalKhojBar.current?.let { bar ->
            Box(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 14.dp)) { bar() }
        }
        TabBannerCard(title, summary, actions)
    }
}

/**
 * The banner's block and type colours. A light accent (the dark theme's gold and amber, where white
 * type measured 2.5–2.7:1) keeps its colour and takes dark type; a deeper one is darkened until white
 * reaches 4.5:1 at the light, sheened end where the type sits. Same rule as TabTitle in composeApp.
 */
private fun bannerColors(accent: Color): Pair<Color, Color> {
    if (accent.luminance() > 0.4f) return accent to Color(0xFF1A1216)
    var block = accent
    repeat(16) { if (androidx.compose.ui.graphics.lerp(block, Color.White, 0.35f).luminance() > 0.183f) block = androidx.compose.ui.graphics.lerp(block, Color.Black, 0.08f) }
    return block to Color.White
}

@Composable
private fun TabBannerCard(title: String, summary: String, actions: @Composable () -> Unit) {
    // A solid block in the tab's own colour (chosen from the banner mockups, option D): a light
    // diagonal sheen, two soft rings for depth, white type, and the actions as clear glass on it.
    val t = LocalRadioTheme.current
    val shape = io.github.anshuly315.gunjan.radio.ui.appRounded(28.dp)

    val (block, on) = bannerColors(Mint)
    val top = androidx.compose.ui.graphics.lerp(block, Color.White, 0.22f)
    val deep = androidx.compose.ui.graphics.lerp(block, Color.Black, 0.18f)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            .shadow(20.dp, shape, ambientColor = Mint, spotColor = Mint)
            .clip(shape)
            .background(Brush.linearGradient(listOf(top, deep)))
            .drawBehind {
                drawRect(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.26f), Color.Transparent), end = androidx.compose.ui.geometry.Offset(size.width * 0.55f, size.height)))
                val r = size.height * 0.95f
                drawCircle(Color.White.copy(alpha = 0.10f), r, androidx.compose.ui.geometry.Offset(size.width - r * 0.35f, size.height * 0.9f))
                drawCircle(Color.White.copy(alpha = 0.08f), r * 0.55f, androidx.compose.ui.geometry.Offset(size.width - r * 1.05f, size.height * 0.05f), style = androidx.compose.ui.graphics.drawscope.Stroke(r * 0.12f))
            }
            .padding(start = 20.dp, end = 14.dp, top = 20.dp, bottom = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // A soft shadow under the white type, so it stays readable on the light end of the gold
        // and peach blocks.
        Column(Modifier.weight(1f)) {
            Text(title, color = on, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(summary, color = on, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        // On the coloured block the buttons read as clear glass with white glyphs.
        androidx.compose.runtime.CompositionLocalProvider(
            LocalRadioTheme provides t.copy(dark = on.luminance() > 0.5f, ink = on, muted = on.copy(alpha = 0.85f), surface = on.copy(alpha = 0.14f)),
        ) {
            actions()
            // Settings, in plain sight on every tab (it used to open only by long-pressing Search).
            LocalBannerSettings.current?.takeIf { LocalKhojBar.current == null }?.let { open ->
                Spacer(Modifier.width(10.dp))
                GlassCircleButton("Settings", onClick = open) {
                    Icon(LocalIcons.Settings, null, tint = on, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
internal fun SectionHeader(
    title: String,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) {
            Text(
                action,
                color = Mint,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onAction).padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }
    }
}

/** The lit chip: filled in the accent with a soft glow of it, the way the selected tab lights. */
@Composable
internal fun AccentChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(50)
    Box(
        Modifier
            .then(if (selected) Modifier.shadow(10.dp, shape, ambientColor = Mint, spotColor = Mint) else Modifier)
            .then(if (selected) Modifier.clip(shape).background(Mint) else Modifier.card(shape))
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(text, color = if (selected) OnMint else Ink, fontSize = 14.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
internal fun LoadingRow(height: Dp = 160.dp) {
    Box(Modifier.fillMaxWidth().height(height), Alignment.Center) { CircularProgressIndicator(color = Mint, strokeWidth = 3.dp, modifier = Modifier.size(28.dp)) }
}

@Composable
internal fun FailedRow(message: String, onRetry: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp).card(io.github.anshuly315.gunjan.radio.ui.appRounded(20.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Couldn't reach the station directory ($message).", color = Muted, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        AccentChip("Retry", true, onRetry)
    }
}

/**
 * Big swipeable cards for a handful of well-loved stations: the logo fills the card, a dark fade
 * keeps the words readable, and "Play live" starts it. Long-press opens the station page.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun FeaturedCarousel(
    stations: List<RadioStation>,
    onPlay: (Int) -> Unit,
    onOpen: (RadioStation) -> Unit,
) {
    if (stations.isEmpty()) return
    val pager = rememberPagerState { stations.size }
    Column {
        SectionHeader("Featured")
        HorizontalPager(pager, contentPadding = PaddingValues(start = 20.dp, end = 56.dp), pageSpacing = 12.dp) { i ->
            val s = stations[i]
            val shape = io.github.anshuly315.gunjan.radio.ui.appRounded(26.dp)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .clip(shape)
                    .combinedClickable(onClick = { onPlay(i) }, onLongClick = { onOpen(s) }),
            ) {
                StationArt(s, Modifier.fillMaxSize(), 26.dp)
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(0f to Color.Transparent, 0.35f to Color(0x33000000), 1f to Color(0xE6000000)),
                    ),
                )
                Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                    val kicker = listOf(s.genre(), shortCountry(s.country).takeIf { it.isNotBlank() })
                        .filterNotNull().joinToString(" · ").uppercase()
                    if (kicker.isNotBlank()) Text(kicker, color = Color(0xFFFFE2C6), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(s.name, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(
                            Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.92f)).clickable { onPlay(i) }.padding(start = 10.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(LocalIcons.PlayArrow, null, tint = Color(0xFF2A1405), modifier = Modifier.size(18.dp))
                            Text("Play live", color = Color(0xFF2A1405), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        if (s.quality.isNotBlank()) {
                            Spacer(Modifier.width(10.dp))
                            Text(s.quality, color = Color(0xFFFFE2C6), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            repeat(stations.size) { i ->
                val on = pager.currentPage == i
                Box(Modifier.padding(horizontal = 3.dp).height(6.dp).width(if (on) 18.dp else 6.dp).clip(CircleShape).background(if (on) Mint else Ink.copy(alpha = 0.25f)))
            }
        }
    }
}

/** A row of square station tiles; tap plays (queued with the row), long-press opens the station page. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun StationShelf(
    stations: List<RadioStation>,
    onPlay: (Int) -> Unit,
    onOpen: (RadioStation) -> Unit,
    size: Dp = 136.dp,
) {
    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        itemsIndexed(stations) { i, s ->
            // Only the top is rounded hard: a 20dp bottom corner used to slice the first letter of
            // the subtitle ("ermany").
            Column(
                Modifier.width(size)
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
                    .combinedClickable(onClick = { onPlay(i) }, onLongClick = { onOpen(s) })
                    .padding(bottom = 4.dp),
            ) {
                StationArt(s, Modifier.size(size), 22.dp)
                Spacer(Modifier.height(8.dp))
                Text(s.name, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(s.subtitle, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** Six genre tiles in two columns, each a colour of its own with the station count. */
@Composable
internal fun GenreGrid(
    genres: List<RadioFacet>,
    onOpen: (RadioFacet) -> Unit,
) {
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        genres.chunked(2).forEachIndexed { row, pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEachIndexed { col, g ->
                    val (a, b) = GenreTints[(row * 2 + col) % GenreTints.size]
                    Column(
                        Modifier
                            .weight(1f)
                            .height(80.dp)
                            .clip(io.github.anshuly315.gunjan.radio.ui.appRounded(20.dp))
                            .background(Brush.linearGradient(listOf(a, b)))
                            .clickable { onOpen(g) }
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(g.name.replaceFirstChar { it.uppercase() }, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${g.count} stations", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** Countries as round flags, the listener's own country first. */
@Composable
internal fun CountryRow(
    countries: List<RadioFacet>,
    onOpen: (RadioFacet) -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    // The SIM's network country first, which is where the listener is; the phone's language region otherwise.
    val home = remember {
        val tm = context.getSystemService(android.content.Context.TELEPHONY_SERVICE) as? android.telephony.TelephonyManager
        (tm?.networkCountryIso?.takeIf { it.length == 2 } ?: tm?.simCountryIso?.takeIf { it.length == 2 } ?: java.util.Locale.getDefault().country).uppercase()
    }
    val ordered = remember(countries, home) { countries.sortedByDescending { it.code.equals(home, true) } }
    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        itemsIndexed(ordered) { _, c ->
            Column(Modifier.width(68.dp).clip(io.github.anshuly315.gunjan.radio.ui.appRounded(16.dp)).clickable { onOpen(c) }, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(64.dp).card(CircleShape), contentAlignment = Alignment.Center) {
                    Text(flagOf(c.code), fontSize = 32.sp)
                }
                Spacer(Modifier.height(6.dp))
                Text(shortCountry(c.name), color = Ink, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** The top of the trending list, ranked, in one glass card. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun RankedList(
    stations: List<RadioStation>,
    onPlay: (Int) -> Unit,
    onOpen: (RadioStation) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).card(io.github.anshuly315.gunjan.radio.ui.appRounded(24.dp)).padding(vertical = 6.dp)) {
        stations.forEachIndexed { i, s ->
            Row(
                Modifier.fillMaxWidth().combinedClickable(onClick = { onPlay(i) }, onLongClick = { onOpen(s) }).padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("${i + 1}", color = Mint, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.width(24.dp))
                StationArt(s, Modifier.size(46.dp), 12.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(s.name, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(listOf(s.subtitle, s.language).filter { it.isNotBlank() }.joinToString(" · "), color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(LocalIcons.PlayArrow, "Play ${s.name}", tint = Ink, modifier = Modifier.size(24.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LanguageChips(
    languages: List<RadioFacet>,
    onOpen: (RadioFacet) -> Unit,
) {
    FlowRow(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        languages.forEach { l ->
            AccentChip(l.name.replaceFirstChar { it.uppercase() }, false) { onOpen(l) }
        }
    }
}

/**
 * What [station] says it is playing, asked of the stream every 20 seconds while this is on screen
 * (the setting "Show what's playing" turns it off), and logged for the station page.
 */
@Composable
internal fun rememberStationTitle(
    station: RadioStation,
    store: RadioStore,
): String? {
    val log by RadioSongLog.songs.collectAsState()
    var title by remember(station.uuid) { mutableStateOf(log[station.uuid]?.firstOrNull()?.title) }
    LaunchedEffect(station.uuid) {
        while (true) {
            if (store.showNowPlaying && !station.streamUrl.contains(".m3u8", true)) {
                IcyReader.nowPlaying(station.streamUrl)?.takeIf { it.isNotBlank() }?.let {
                    title = it
                    RadioSongLog.record(station.uuid, it)
                }
            }
            delay(20_000)
        }
    }
    return title
}

/** Level bars that dance while a station plays and lie flat otherwise. */
@Composable
internal fun LiveBars(
    playing: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    bars: Int = 30,
) {
    val t = rememberInfiniteTransition(label = "liveBars")
    val phase by t.animateFloat(0f, (2 * Math.PI).toFloat(), infiniteRepeatable(tween(1800), RepeatMode.Restart), label = "phase")
    Canvas(modifier.height(22.dp).fillMaxWidth()) {
        val gap = 3.dp.toPx()
        val w = (size.width - gap * (bars - 1)) / bars
        for (i in 0 until bars) {
            val h =
                if (playing) {
                    val v = 0.5f + 0.5f * kotlin.math.sin(phase * 2 + i * 0.9f) * kotlin.math.cos(phase + i * 0.37f)
                    (0.2f + 0.8f * v) * size.height
                } else {
                    3.dp.toPx()
                }
            val x = i * (w + gap)
            drawRoundRect(
                color.copy(alpha = if (i < bars * 0.7f) 1f else 0.45f),
                topLeft = Offset(x, size.height - h),
                size = androidx.compose.ui.geometry.Size(w, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w / 2, w / 2),
            )
        }
    }
}

@Composable
internal fun AccentPlayButton(
    playing: Boolean,
    size: Dp = 64.dp,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .size(size)
            .shadow(16.dp, CircleShape, ambientColor = Mint, spotColor = Mint)
            .clip(CircleShape)
            .background(Mint)
            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = if (playing) "Pause" else "Play" },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (playing) LocalIcons.Pause else LocalIcons.PlayArrow,
            null,
            tint = OnMint,
            modifier = Modifier.size(size * 0.46f),
        )
    }
}

/** One destination on Radio's quick grid: a glass tile with a softly lit glyph in its own colour. */
internal class QuickTile(val label: String, val tint: Color, val glyph: @Composable (Color) -> Unit, val onLongClick: (() -> Unit)? = null, val onClick: () -> Unit)

@OptIn(ExperimentalFoundationApi::class)
/**
 * Radio's and My Music's shortcuts as a fixed grid of glass tiles: everything visible at once,
 * nothing scrolls sideways.
 *
 * With [arranging] on, a tile is dragged to a new place instead of opened: [onMove] is told each
 * time it passes over another tile, so the others shift around it. The drag is read by the grid,
 * not by the tile, because a tile that changes rows is a new node and would drop the finger.
 * [onArrange] is a long press on a tile that has no long press of its own.
 */
@Composable
internal fun QuickTileGrid(
    tiles: List<QuickTile>,
    columns: Int = 4,
    arranging: Boolean = false,
    onMove: (from: Int, to: Int) -> Unit = { _, _ -> },
    onArrange: (() -> Unit)? = null,
) {
    val rects = remember { androidx.compose.runtime.mutableStateMapOf<String, androidx.compose.ui.geometry.Rect>() }
    var dragged by remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    // Where the finger is, in the window, and where on the tile it took hold.
    var finger by remember { androidx.compose.runtime.mutableStateOf(Offset.Zero) }
    var grab by remember { androidx.compose.runtime.mutableStateOf(Offset.Zero) }
    var origin by remember { androidx.compose.runtime.mutableStateOf(Offset.Zero) }
    val latestTiles by androidx.compose.runtime.rememberUpdatedState(tiles)
    val latestMove by androidx.compose.runtime.rememberUpdatedState(onMove)
    if (!arranging && dragged != null) dragged = null
    val tileHeight = (70f + (androidx.compose.ui.platform.LocalDensity.current.fontScale - 1f).coerceAtLeast(0f) * 40f).dp
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            .onGloballyPositioned { origin = it.boundsInWindow().topLeft }
            .then(
                if (!arranging) {
                    Modifier
                } else {
                    Modifier.pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { at ->
                                val w = origin + at
                                val hit = rects.entries.firstOrNull { it.value.contains(w) } ?: return@detectDragGestures
                                dragged = hit.key
                                finger = w
                                grab = w - hit.value.topLeft
                            },
                            onDrag = { change, amount ->
                                val name = dragged ?: return@detectDragGestures
                                change.consume()
                                finger += amount
                                val over = rects.entries.firstOrNull { it.key != name && it.value.contains(finger) }?.key ?: return@detectDragGestures
                                val names = latestTiles.map { it.label }
                                latestMove(names.indexOf(name), names.indexOf(over))
                            },
                            onDragEnd = { dragged = null },
                            onDragCancel = { dragged = null },
                        )
                    }
                },
            ),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
    ) {
        tiles.chunked(columns).forEach { row ->
            // The row holding the dragged tile draws above the others, so the tile passes over them.
            Row(
                Modifier.zIndex(if (row.any { it.label == dragged }) 1f else 0f),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { t ->
                    // Tinted glass: the tile carries a wash of its own colour from the top-left, its
                    // glyph sits white on a solid lit disc, and it dips slightly while pressed.
                    val shape = io.github.anshuly315.gunjan.radio.ui.appRounded(18.dp)
                    val dark = LocalRadioTheme.current.dark
                    val press = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    val pressed by press.collectIsPressedAsState()
                    val lifted = t.label == dragged
                    val scale by androidx.compose.animation.core.animateFloatAsState(
                        when {
                            lifted -> 1.08f
                            pressed -> 0.95f
                            arranging -> 0.94f
                            else -> 1f
                        },
                        label = "tilePress",
                    )
                    val flight = LocalTileFlight.current
                    var rect by remember { androidx.compose.runtime.mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
                    Column(
                        // 70dp at the normal text size, taller as Android's text size grows, so a
                        // two-line label ("Album artists", "Favourites") is never cut off.
                        Modifier.weight(1f).height(tileHeight)
                            .zIndex(if (lifted) 1f else 0f)
                            .onGloballyPositioned { c ->
                                val r = c.boundsInWindow()
                                rect = r
                                rects[t.label] = r
                            }
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                // The lifted tile follows the finger from wherever its slot now is.
                                val slot = rect
                                if (lifted && slot != null) {
                                    translationX = finger.x - grab.x - slot.left
                                    translationY = finger.y - grab.y - slot.top
                                    shadowElevation = 16f
                                }
                            }
                            .card(shape).clip(shape)
                            .drawBehind {
                                drawRect(Brush.radialGradient(listOf(t.tint.copy(alpha = SoftTint.wash(dark)), Color.Transparent), center = Offset(size.width * 0.2f, 0f), radius = size.maxDimension * 1.1f))
                            }
                            .then(
                                if (arranging) {
                                    Modifier
                                } else {
                                    Modifier.combinedClickable(
                                        interactionSource = press,
                                        indication = null,
                                        onClick = { flight?.launch(rect); t.onClick() },
                                        onLongClick = t.onLongClick ?: onArrange,
                                    )
                                },
                            )
                            .semantics { contentDescription = t.label },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        // Icons on one line across a row; a long label ("Album artists") wraps below
                        // rather than being cut to "Album arti…" (design audit 2026-12-21, decision 3).
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Top,
                    ) {
                        Spacer(Modifier.height(8.dp))
                        Box(
                            Modifier.size(30.dp)
                                .clip(CircleShape)
                                .background(SoftTint.disc(t.tint, dark)),
                            contentAlignment = Alignment.Center,
                        ) {
                            // Glyphs are drawn at 18dp for the header badges too; the smaller tile disc scales them.
                            Box(Modifier.graphicsLayer { scaleX = 0.82f; scaleY = 0.82f }) { t.glyph(SoftTint.glyph(t.tint, dark)) }
                        }
                        Spacer(Modifier.height(4.dp))
                        // A one-word label shrinks to stay whole ("Favourites" rather than
                        // "Favourit-es"); two words may take two lines.
                        val oneWord = !t.label.trim().contains(' ')
                        androidx.compose.foundation.text.BasicText(
                            t.label,
                            style =
                                androidx.compose.ui.text.TextStyle(
                                    color = Ink, fontSize = 11.sp, lineHeight = 12.sp, fontWeight = FontWeight.SemiBold,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                ),
                            maxLines = if (oneWord) 1 else 2,
                            overflow = TextOverflow.Ellipsis,
                            autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 11.sp),
                            modifier = Modifier.padding(horizontal = 2.dp),
                        )
                    }
                }
                // A short last row keeps the grid's columns: one empty cell per missing tile (this
                // sat inside the loop above, adding a gap per tile, which only a short row shows).
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/**
 * Under a tile grid: "Arrange" to start moving tiles, and while arranging a hint and "Done".
 * [trailing] sits at the other end (My Music's "Show all" / "Show less").
 */
@Composable
internal fun ArrangeFooter(
    arranging: Boolean,
    onArranging: (Boolean) -> Unit,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (arranging) {
            Text("Drag tiles to move them", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(start = 8.dp).weight(1f))
            Text(
                "Done",
                color = Mint,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onArranging(false) }.padding(horizontal = 12.dp, vertical = 8.dp),
            )
        } else {
            Text(
                "Arrange",
                color = Muted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onArranging(true) }.padding(horizontal = 8.dp, vertical = 8.dp),
            )
            Spacer(Modifier.weight(1f))
            trailing()
        }
    }
    if (arranging) androidx.activity.compose.BackHandler { onArranging(false) }
}

internal fun IconGlyph(icon: androidx.compose.ui.graphics.vector.ImageVector): @Composable (Color) -> Unit = { c -> Icon(icon, null, tint = c, modifier = Modifier.size(18.dp)) }

/** Small line glyphs for the tiles the icon set has nothing for. */
internal object Glyphs {
    val Pin: @Composable (Color) -> Unit = { c ->
        Canvas(Modifier.size(18.dp)) {
            val w = size.width
            val p = androidx.compose.ui.graphics.Path().apply {
                moveTo(w / 2, w * 0.95f)
                cubicTo(w * 0.1f, w * 0.55f, w * 0.15f, w * 0.08f, w / 2, w * 0.08f)
                cubicTo(w * 0.85f, w * 0.08f, w * 0.9f, w * 0.55f, w / 2, w * 0.95f)
                close()
            }
            drawPath(p, c)
            drawCircle(Color.Black.copy(alpha = 0.35f), radius = w * 0.13f, center = Offset(w / 2, w * 0.4f))
        }
    }
    val Trend: @Composable (Color) -> Unit = { c ->
        Canvas(Modifier.size(18.dp)) {
            val w = size.width; val s = Stroke(w * 0.12f, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round)
            drawPath(androidx.compose.ui.graphics.Path().apply { moveTo(w * 0.08f, w * 0.75f); lineTo(w * 0.4f, w * 0.43f); lineTo(w * 0.58f, w * 0.6f); lineTo(w * 0.92f, w * 0.25f) }, c, style = s)
            drawPath(androidx.compose.ui.graphics.Path().apply { moveTo(w * 0.66f, w * 0.25f); lineTo(w * 0.92f, w * 0.25f); lineTo(w * 0.92f, w * 0.5f) }, c, style = s)
        }
    }
    val Globe: @Composable (Color) -> Unit = { c ->
        Canvas(Modifier.size(18.dp)) {
            val w = size.width; val s = Stroke(w * 0.09f)
            drawCircle(c, radius = w * 0.44f, style = s)
            drawOval(c, topLeft = Offset(w * 0.3f, w * 0.06f), size = androidx.compose.ui.geometry.Size(w * 0.4f, w * 0.88f), style = s)
            drawLine(c, Offset(w * 0.08f, w / 2), Offset(w * 0.92f, w / 2), strokeWidth = w * 0.09f)
        }
    }
    val Mic: @Composable (Color) -> Unit = { c ->
        Canvas(Modifier.size(18.dp)) {
            val w = size.width; val s = Stroke(w * 0.1f, cap = StrokeCap.Round)
            drawRoundRect(c, topLeft = Offset(w * 0.35f, w * 0.05f), size = androidx.compose.ui.geometry.Size(w * 0.3f, w * 0.55f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.15f))
            drawArc(c, 0f, 180f, false, topLeft = Offset(w * 0.2f, w * 0.2f), size = androidx.compose.ui.geometry.Size(w * 0.6f, w * 0.55f), style = s)
            drawLine(c, Offset(w / 2, w * 0.76f), Offset(w / 2, w * 0.95f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
        }
    }
    val Letters: @Composable (Color) -> Unit = { c -> Text("Aa", color = c, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
}

/** Opens the app's Settings from a tab banner's gear; null hides the gear. Set by the app shell. */
val LocalBannerSettings = androidx.compose.runtime.staticCompositionLocalOf<(() -> Unit)?> { null }
