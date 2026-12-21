package io.github.anshuly315.gunjan.radio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.anshuly315.gunjan.radio.data.RadioBrowserApi
import io.github.anshuly315.gunjan.radio.data.RadioFacet
import io.github.anshuly315.gunjan.radio.data.RadioStore
import io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons
import io.github.anshuly315.gunjan.radio.ui.icons.ArrowBack
import kotlinx.coroutines.launch
import java.util.Locale

/*
 * Genres, Languages and Countries, as one page in three parts:
 *  1. what's yours: genres you play, your phone's languages, your country (plus continent chips),
 *  2. a bento of the biggest entries, each tile sized by its station count and lit with its own art,
 *  3. everything in one frosted A–Z list with a letter scrubber on the edge.
 * Pinching resizes the A–Z list through six levels, as on the station lists: 0 two columns of
 * names, 1 a plain text list, 2 rows with small art, 3 rows with full art (the default), 4 a grid
 * of three, 5 a grid of two big tiles. Below level 2 parts 1 and 2 drop away, leaving the bare
 * list; typing in the filter does the same while there is text.
 */

/** Quiet, deep tile colours, one per entry, picked from its name so a tile keeps its colour. */
private val TilePalette =
    listOf(
        0xFF8E3B7A, 0xFF8A3A2E, 0xFF35507E, 0xFF2F6B5C, 0xFF4B3C8E, 0xFF8A6A2A,
        0xFF5E6A2C, 0xFF2D6E7E, 0xFF7A2F4E, 0xFF6B4A2B, 0xFF3F5F3A, 0xFF5A3A7A,
    ).map { Color(it) }

private fun tileColour(name: String): Color = TilePalette[Math.floorMod(name.lowercase().hashCode(), TilePalette.size)]

private fun pretty(s: String) = s.split(' ').joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }

private fun stations(n: Int) = if (n == 1) "1 station" else "%,d stations".format(n)

/** Radio Browser names languages in lower-case English; this finds the language in its own words. */
private object Languages {
    private val byEnglish: Map<String, Locale> by lazy {
        Locale.getAvailableLocales()
            .filter { it.language.isNotEmpty() }
            .distinctBy { it.language }
            .associateBy { it.getDisplayLanguage(Locale.ENGLISH).lowercase() }
    }

    fun locale(name: String): Locale? = byEnglish[name.lowercase().trim()]

    /** "Español" for spanish; null when Android doesn't know the language or it's already English. */
    fun native(name: String): String? {
        val l = locale(name) ?: return null
        val n = l.getDisplayLanguage(l).replaceFirstChar { it.titlecase(l) }
        return n.takeIf { it.isNotBlank() && !it.equals(name, true) }
    }

    /** Two letters of the language's own script, for a round badge ("Ne", "日本", "한국"). */
    fun badge(name: String): String {
        val n = native(name) ?: pretty(name)
        val cps = n.codePoints().toArray().take(2)
        return String(cps.toIntArray(), 0, cps.size)
    }
}

private val Asia = "AF AM AZ BH BD BT BN KH CN CY GE HK IN ID IR IQ IL JP JO KZ KW KG LA LB MO MY MV MN MM NP KP OM PK PS PH QA SA SG KR LK SY TW TJ TH TL TR TM AE UZ VN YE".split(' ').toSet()
private val Europe = "AL AD AT BY BE BA BG HR CZ DK EE FO FI FR DE GI GR GG HU IS IE IM IT JE XK LV LI LT LU MT MD MC ME NL MK NO PL PT RO RU SM RS SK SI ES SE CH UA GB VA AX".split(' ').toSet()
private val Africa = "DZ AO BJ BW BF BI CV CM CF TD KM CG CD CI DJ EG GQ ER SZ ET GA GM GH GN GW KE LS LR LY MG MW ML MR MU YT MA MZ NA NE NG RE RW SH ST SN SC SL SO ZA SS SD TZ TG TN UG EH ZM ZW".split(' ').toSet()
private val Oceania = "AS AU CK FJ PF GU KI MH FM NR NC NZ NU NF MP PW PG PN WS SB TK TO TV VU WF".split(' ').toSet()

private fun continentOf(code: String): String =
    when (code.uppercase()) {
        in Asia -> "Asia"
        in Europe -> "Europe"
        in Africa -> "Africa"
        in Oceania -> "Oceania"
        else -> "Americas"
    }

/** Radio Browser uses formal UN names; these are the names people say. */
private val ShortCountry =
    mapOf(
        "the united states of america" to "USA",
        "the united kingdom of great britain and northern ireland" to "UK",
        "the russian federation" to "Russia",
        "the netherlands" to "Netherlands",
        "the philippines" to "Philippines",
        "the republic of korea" to "South Korea",
        "the democratic people's republic of korea" to "North Korea",
        "iran (islamic republic of)" to "Iran",
        "bolivia (plurinational state of)" to "Bolivia",
        "venezuela (bolivarian republic of)" to "Venezuela",
        "the united arab emirates" to "UAE",
        "taiwan, republic of china" to "Taiwan",
        "viet nam" to "Vietnam",
        "türkiye" to "Turkey",
        "the czech republic" to "Czechia",
        "the dominican republic" to "Dominican Republic",
        "republic of north macedonia" to "North Macedonia",
        "the republic of moldova" to "Moldova",
        "tanzania, united republic of" to "Tanzania",
        "the lao people's democratic republic" to "Laos",
        "syrian arab republic" to "Syria",
    )

private fun countryName(name: String): String =
    ShortCountry[name.lowercase()] ?: name.removePrefix("The ").removePrefix("the ").replaceFirstChar { it.uppercase() }

private fun label(f: RadioFacet, kind: String) = if (kind == "country") countryName(f.name) else pretty(f.name)

private val Continents = listOf("All", "Asia", "Europe", "Americas", "Africa", "Oceania")

@Composable
internal fun FacetBrowsePage(
    title: String,
    kind: String,
    api: RadioBrowserApi,
    store: RadioStore,
    bottomPadding: Dp,
    back: () -> Unit,
    open: (Page) -> Unit,
) {
    var state by remember { mutableStateOf<Load<List<RadioFacet>>>(Load.Loading) }
    var filter by remember { mutableStateOf("") }
    var continent by remember { mutableStateOf("All") }
    // 0–1 is the plain A–Z list; 2 and up is the full page. Kept per kind across restarts.
    val (level, setLevelPref) = rememberPrefLevel("browse_$kind", 3)
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    val setLevel: (Int) -> Unit = { l ->
        setLevelPref(l)
        haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
    }
    LaunchedEffect(kind) {
        state = runCatching {
            Load.Ready(
                when (kind) {
                    "country" -> api.countries()
                    "language" -> api.languages()
                    // The raw tag list mixes in places, codes and words like "Music".
                    else -> api.tags().filter { isGenreTag(it.name) }
                },
            )
        }.getOrElse { Load.Failed(it.message ?: "Offline") }
    }
    val openFacet: (RadioFacet) -> Unit = { f ->
        open(
            Page.Stations(label(f, kind)) {
                when (kind) {
                    "country" -> api.byCountry(f.code)
                    "language" -> api.byLanguage(f.code)
                    else -> api.byTag(f.code)
                }
            },
        )
    }
    val noun = when (kind) { "country" -> "countries"; "language" -> "languages"; else -> "genres" }
    Column(Modifier.fillMaxSize().padding(top = 48.dp)) {
        val count = (state as? Load.Ready)?.value?.size
        // The section's banner, which the tile from Radio home flies into.
        PageHeader(title, back)
        Box(Modifier.padding(horizontal = 20.dp)) {
            SearchBox(filter, { filter = it }, hint = count?.let { "Filter %,d $noun".format(it) } ?: "Filter $noun") {}
        }
        when (val s = state) {
            Load.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = Mint) }
            is Load.Failed -> Text("Couldn't load the list (${s.message}).", color = Muted, modifier = Modifier.padding(20.dp))
            is Load.Ready -> {
                val all = s.value
                val full = level.intValue >= 2 && filter.isBlank()
                val inScope = remember(all, continent, kind) { if (kind == "country" && continent != "All") all.filter { continentOf(it.code) == continent } else all }
                val az = remember(inScope, filter) {
                    inScope
                        // Radio Browser's free-text languages include "#japan" and "128 brazilian portuguese".
                        .filter { kind != "language" || it.name.firstOrNull()?.isLetter() == true }
                        .filter { label(it, kind).contains(filter, true) || it.name.contains(filter, true) || (kind == "language" && Languages.native(it.name)?.contains(filter, true) == true) }
                        .sortedBy { label(it, kind).lowercase() }
                }
                BrowseBody(
                    kind = kind,
                    all = all,
                    inScope = inScope,
                    az = az,
                    full = full,
                    size = level.intValue.coerceIn(0, LEVEL_MAX),
                    noun = noun,
                    store = store,
                    continent = continent,
                    onContinent = { continent = it },
                    bottomPadding = bottomPadding,
                    modifier = Modifier.pinchLevel(level, setLevel),
                    open = openFacet,
                )
            }
        }
    }
}

@Composable
private fun BrowseHeader(
    title: String,
    count: String?,
    back: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.padding(start = 8.dp, end = 14.dp)) {
            GlassCircleButton("Back", size = 42.dp, onClick = back) {
                Icon(LocalIcons.ArrowBack, null, tint = Ink, modifier = Modifier.size(20.dp))
            }
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            if (count != null) Text(count, color = Muted, fontSize = 14.sp)
        }
    }
}

@Composable
private fun BrowseLabel(text: String) {
    Text(
        text.uppercase(),
        color = Muted,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 10.dp),
    )
}

@Composable
private fun BrowseBody(
    kind: String,
    all: List<RadioFacet>,
    inScope: List<RadioFacet>,
    az: List<RadioFacet>,
    full: Boolean,
    size: Int,
    noun: String,
    store: RadioStore,
    continent: String,
    onContinent: (String) -> Unit,
    bottomPadding: Dp,
    modifier: Modifier,
    open: (RadioFacet) -> Unit,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val history by store.history.collectAsState()
    val favourites by store.favourites.collectAsState()
    val context = LocalContext.current
    // Genres you play, from the tags of the stations you've played and kept.
    val yourGenres = remember(all, history, favourites, kind) {
        if (kind != "tag") return@remember emptyList()
        val byName = all.associateBy { it.name.lowercase() }
        (favourites + history).flatMap { st -> st.tags.split(',').map { it.trim().lowercase() } }
            .filter { it in byName }
            .groupingBy { it }.eachCount()
            .entries.sortedByDescending { it.value }
            .take(4).mapNotNull { byName[it.key] }
    }
    // The phone's own languages, in its language-settings order.
    val phoneLanguages = remember(all, kind) {
        if (kind != "language") return@remember emptyList()
        val byName = all.associateBy { it.name.lowercase() }
        val tags = androidx.core.os.LocaleListCompat.getAdjustedDefault().toLanguageTags().split(',')
        tags.mapNotNull { t -> byName[Locale.forLanguageTag(t).getDisplayLanguage(Locale.ENGLISH).lowercase()] }.distinct().take(4)
    }
    val home = remember(all, kind) {
        if (kind != "country") return@remember null
        val tm = context.getSystemService(android.content.Context.TELEPHONY_SERVICE) as? android.telephony.TelephonyManager
        val code = (tm?.networkCountryIso?.takeIf { it.length == 2 } ?: tm?.simCountryIso?.takeIf { it.length == 2 } ?: Locale.getDefault().country).uppercase()
        all.firstOrNull { it.code.equals(code, true) }
    }
    // The picks above are already on screen, so the bento starts after them.
    val bento = remember(inScope, phoneLanguages, home) {
        val shown = phoneLanguages.toSet() + listOfNotNull(home)
        inScope.filter { it !in shown }.sortedByDescending { it.count }.take(7)
    }
    val letters = remember(az, kind) {
        az.mapIndexedNotNull { i, f -> label(f, kind).firstOrNull()?.uppercaseChar()?.takeIf { it in 'A'..'Z' }?.let { it to i } }.distinctBy { it.first }
    }
    // How many entries share one line of the A–Z part at this pinch level.
    val cols = gridColumnScale()
    val per = when (size) { 0 -> scaledColumns(2, cols); 4 -> scaledColumns(3, cols); 5 -> scaledColumns(2, cols); else -> 1 }
    val lines = remember(az, per) { az.indices.chunked(per) }
    // Where the A–Z rows begin in the LazyColumn, so the scrubber can jump to a letter. Counted
    // here, in step with the items emitted below, rather than written from inside the list.
    val listStart =
        if (!full) {
            1
        } else {
            val picks =
                when (kind) {
                    "tag" -> if (yourGenres.isNotEmpty()) 2 else 0
                    "language" -> if (phoneLanguages.isNotEmpty()) 2 else 0
                    else -> (if (home != null) 1 else 0) + 1
                }
            picks + (if (bento.isNotEmpty()) 2 else 0) + 1
        }

    Box(modifier.fillMaxSize()) {
        LazyColumn(state = listState, contentPadding = PaddingValues(bottom = bottomPadding + 12.dp), modifier = Modifier.fillMaxSize()) {
            if (full) {
                when (kind) {
                    "tag" -> if (yourGenres.isNotEmpty()) {
                        item(key = "yours_l") { BrowseLabel("Your genres") }
                        item(key = "yours") {
                            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(yourGenres, key = { it.name }) { GenreChip(it) { open(it) } }
                            }
                        }
                    }
                    "language" -> if (phoneLanguages.isNotEmpty()) {
                        item(key = "yours_l") { BrowseLabel("From your phone") }
                        item(key = "yours") {
                            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                phoneLanguages.chunked(2).forEach { pair ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        pair.forEach { f -> BentoTile(f, kind, Modifier.weight(1f).height(88.dp), compact = true) { open(f) } }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        if (home != null) {
                            item(key = "home") { HomeCountryCard(home, Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp)) { open(home) } }
                        }
                        item(key = "continents") {
                            LazyRow(Modifier.padding(top = 12.dp), contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(Continents) { c -> Chip(c, c == continent) { onContinent(c) } }
                            }
                        }
                    }
                }
                if (bento.isNotEmpty()) {
                    item(key = "bento_l") { BrowseLabel("Most listened") }
                    item(key = "bento") { Bento(bento, kind) { open(it) } }
                }
                item(key = "az_l") { BrowseLabel("All $noun · A–Z") }
            } else {
                item(key = "pad") { Spacer(Modifier.height(10.dp)) }
            }
            if (az.isEmpty()) {
                item(key = "none") { Text("Nothing matches.", color = Muted, modifier = Modifier.padding(24.dp)) }
            }
            items(lines.size, key = { "az_${size}_" + az[lines[it][0]].name + "_" + az[lines[it][0]].code }) { li ->
                val idx = lines[li]
                when (size) {
                    4, 5 ->
                        Row(
                            Modifier.padding(start = 20.dp, end = 26.dp, top = if (li == 0) 4.dp else 0.dp, bottom = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(if (size == 4) 10.dp else 14.dp),
                        ) {
                            idx.forEach { i -> FacetTile(az[i], kind, big = size == 5, modifier = Modifier.weight(1f)) { open(az[i]) } }
                            repeat(per - idx.size) { Spacer(Modifier.weight(1f)) }
                        }
                    else ->
                        AzCard(first = li == 0, last = li == lines.lastIndex) {
                            if (size == 0) {
                                Row {
                                    idx.forEach { i -> AzCell(az[i], kind, size, Modifier.weight(1f)) { open(az[i]) } }
                                    repeat(per - idx.size) { Spacer(Modifier.weight(1f)) }
                                }
                            } else {
                                AzCell(az[idx[0]], kind, size, Modifier.fillMaxWidth()) { open(az[idx[0]]) }
                            }
                        }
                }
            }
        }
        if (letters.size > 3) {
            Scrubber(
                letters.map { it.first },
                Modifier.align(Alignment.CenterEnd).padding(end = 2.dp, bottom = bottomPadding),
            ) { ch ->
                val target = letters.firstOrNull { it.first == ch }?.second ?: return@Scrubber
                scope.launch { listState.scrollToItem(listStart + target / per) }
            }
        }
    }
}

@Composable
private fun GenreChip(
    f: RadioFacet,
    onClick: () -> Unit,
) {
    val c = tileColour(f.name)
    Row(
        Modifier.clip(RoundedCornerShape(50)).card(RoundedCornerShape(50)).clickable(onClick = onClick).padding(start = 6.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(30.dp).clip(CircleShape).background(Brush.radialGradient(listOf(lerp(c, Color.White, 0.3f), c))), contentAlignment = Alignment.Center) {
            Icon(genreIcon(f.name), null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(pretty(f.name), color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Seven tiles in three rows: a big and a tall, three small, a wide and a small. Biggest first. */
@Composable
private fun Bento(
    items: List<RadioFacet>,
    kind: String,
    open: (RadioFacet) -> Unit,
) {
    val rows = listOf(listOf(2f, 1f) to 176.dp, listOf(1f, 1f, 1f) to 92.dp, listOf(2f, 1f) to 92.dp)
    var i = 0
    Column(Modifier.padding(start = 20.dp, end = 26.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for ((weights, h) in rows) {
            if (i >= items.size) break
            val row = items.drop(i).take(weights.size)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEachIndexed { j, f ->
                    val hero = i == 0 && j == 0
                    BentoTile(f, kind, Modifier.weight(weights[j]).height(h), hero = hero) { open(f) }
                }
                for (k in row.size until weights.size) Spacer(Modifier.weight(weights[k]))
            }
            i += row.size
        }
    }
}

@Composable
private fun BentoTile(
    f: RadioFacet,
    kind: String,
    modifier: Modifier,
    hero: Boolean = false,
    compact: Boolean = false,
    onClick: () -> Unit,
) {
    val c = tileColour(if (kind == "country") f.code else f.name)
    val shape = io.github.anshuly315.gunjan.radio.ui.appRounded(22.dp)
    val native = if (kind == "language") Languages.native(f.name) else null
    BoxWithConstraints(
        modifier.clip(shape)
            .background(Brush.linearGradient(listOf(lerp(c, Color.White, 0.12f), lerp(c, Color.Black, 0.35f))))
            .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.32f), Color.White.copy(alpha = 0.06f))), shape)
            .clickable(onClick = onClick),
    ) {
        val tall = maxHeight > 120.dp
        val d = LocalDensity.current
        when (kind) {
            "country" -> {
                // The flag itself, blown up and blurred into the tile as its glow.
                Text(
                    flagOf(f.code),
                    fontSize = with(d) { (maxHeight * 1.4f).toSp() },
                    modifier = Modifier.align(Alignment.Center).offset(x = maxWidth * 0.12f).alpha(0.55f).blur(28.dp),
                )
                Text(flagOf(f.code), fontSize = if (tall) 46.sp else 28.sp, modifier = Modifier.padding(start = 14.dp, top = 10.dp))
            }
            "language" -> {
                Text(
                    native ?: pretty(f.name),
                    color = Color.White,
                    fontSize = when { hero -> 44.sp; compact -> 24.sp; else -> 21.sp },
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 12.dp),
                )
            }
            else -> {
                // The genre's symbol twice: small in a lit disc, and large and faint in the corner.
                Icon(
                    genreIcon(f.name), null, tint = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 10.dp, y = (-6).dp).size(if (tall) 110.dp else 64.dp),
                )
                Box(
                    Modifier.padding(start = 14.dp, top = 12.dp).size(if (tall) 36.dp else 30.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center,
                ) { Icon(genreIcon(f.name), null, tint = Color.White, modifier = Modifier.size(if (tall) 20.dp else 16.dp)) }
            }
        }
        Column(Modifier.align(Alignment.BottomStart).padding(start = 16.dp, end = 12.dp, bottom = 12.dp)) {
            val name = label(f, kind)
            if (!(kind == "language" && native == null)) {
                Text(
                    name, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    fontSize = if (hero && kind != "language") 26.sp else if (kind == "language" && compact) 13.sp else 16.sp,
                )
            }
            Text(
                if (compact) "%,d".format(f.count) + if (kind == "language" && native != null) "" else " stations" else stations(f.count),
                color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp, maxLines = 1,
            )
        }
    }
}

@Composable
private fun HomeCountryCard(
    f: RadioFacet,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val c = tileColour(f.code)
    val shape = io.github.anshuly315.gunjan.radio.ui.appRounded(24.dp)
    Row(
        modifier.fillMaxWidth().height(104.dp).clip(shape)
            .background(Brush.horizontalGradient(listOf(lerp(c, Color.Black, 0.2f), lerp(c, Color.White, 0.08f))))
            .border(1.dp, Color.White.copy(alpha = 0.25f), shape)
            .clickable(onClick = onClick).padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(flagOf(f.code), fontSize = 52.sp)
        Spacer(Modifier.width(16.dp))
        Column {
            Text("Your country", color = Color(0xFFFF9A73), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(countryName(f.name), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(stations(f.count), color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp)
        }
    }
}

/** One line of the frosted A–Z list. The lines together look like one card. */
@Composable
private fun AzCard(
    first: Boolean,
    last: Boolean,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(topStart = if (first) 24.dp else 0.dp, topEnd = if (first) 24.dp else 0.dp, bottomStart = if (last) 24.dp else 0.dp, bottomEnd = if (last) 24.dp else 0.dp)
    Box(Modifier.padding(start = 20.dp, end = 26.dp).fillMaxWidth().background(Ink.copy(alpha = 0.06f), shape).clip(shape)) { content() }
}

/**
 * One entry inside the A–Z card. [size] is the pinch level: 0 a name and count in half a line,
 * 1 a plain text row, 2 a row with a small badge, 3 the full row with a large badge.
 */
@Composable
private fun AzCell(
    f: RadioFacet,
    kind: String,
    size: Int,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val c = tileColour(if (kind == "country") f.code else f.name)
    val native = if (kind == "language") Languages.native(f.name) else null
    val badge = when (size) { 2 -> 32.dp; 3 -> 42.dp; else -> null }
    Row(
        modifier.clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = if (size <= 1) 9.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (badge != null) {
            Box(
                Modifier.size(badge).clip(CircleShape).background(Brush.radialGradient(listOf(lerp(c, Color.White, 0.3f), c))),
                contentAlignment = Alignment.Center,
            ) {
                when (kind) {
                    "country" -> Text(flagOf(f.code), fontSize = if (size == 2) 17.sp else 22.sp)
                    "language" -> Text(Languages.badge(f.name), color = Color.White, fontSize = if (size == 2) 11.sp else 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    else -> Icon(genreIcon(f.name), null, tint = Color.White, modifier = Modifier.size(if (size == 2) 16.dp else 20.dp))
                }
            }
            Spacer(Modifier.width(if (size == 2) 12.dp else 14.dp))
        } else if (kind == "country") {
            // Even the text levels keep the flag: it is how a country is found by eye.
            Text(flagOf(f.code), fontSize = 16.sp)
            Spacer(Modifier.width(8.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                label(f, kind), color = Ink, fontSize = if (size == 0) 14.sp else if (size == 1) 15.sp else 16.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            val sub =
                when {
                    size == 0 -> "%,d".format(f.count)
                    kind == "country" && size >= 2 -> continentOf(f.code) + " · " + stations(f.count)
                    kind == "language" -> (native?.let { "$it · " } ?: "") + stations(f.count)
                    else -> stations(f.count)
                }
            Text(sub, color = Muted, fontSize = if (size == 0) 11.sp else 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (size >= 1) Text("›", color = Muted, fontSize = if (size == 1) 18.sp else 22.sp)
    }
}

/** A grid tile for pinch levels 4 (three across) and 5 (two across, [big]). */
@Composable
private fun FacetTile(
    f: RadioFacet,
    kind: String,
    big: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val corner = if (big) 22.dp else 16.dp
    // Round only the top hard: a full-radius bottom corner cut the first digit of the count.
    Column(
        modifier.clip(RoundedCornerShape(topStart = corner, topEnd = corner, bottomStart = 6.dp, bottomEnd = 6.dp))
            .clickable(onClick = onClick).padding(bottom = 4.dp),
    ) {
        FacetArt(f.name, f.code, kind, Modifier.fillMaxWidth().aspectRatio(1f), corner)
        Spacer(Modifier.height(6.dp))
        Text(label(f, kind), color = Ink, fontSize = if (big) 15.sp else 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(if (big) stations(f.count) else "%,d".format(f.count), color = Muted, fontSize = if (big) 12.sp else 11.sp, maxLines = 1)
    }
}

/** The letters down the right edge: tap or drag along them to jump through the A–Z list. */
@Composable
private fun Scrubber(
    letters: List<Char>,
    modifier: Modifier,
    onLetter: (Char) -> Unit,
) {
    var height by remember { mutableStateOf(1) }
    var last by remember { mutableStateOf<Char?>(null) }
    fun pick(y: Float) {
        val i = ((y / height) * letters.size).toInt().coerceIn(0, letters.lastIndex)
        if (letters[i] != last) { last = letters[i]; onLetter(letters[i]) }
    }
    Column(
        modifier.width(20.dp)
            .onSizeChanged { height = it.height }
            .pointerInput(letters) {
                awaitPointerEventScope {
                    while (true) {
                        val ev = awaitPointerEvent()
                        val p = ev.changes.firstOrNull() ?: continue
                        if (p.pressed) { pick(p.position.y); p.consume() } else last = null
                    }
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        letters.forEach { Text(it.toString(), color = Color(0xFFFF7A4D), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, lineHeight = 13.sp) }
    }
}
