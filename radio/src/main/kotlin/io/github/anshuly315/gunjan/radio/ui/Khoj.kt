package io.github.anshuly315.gunjan.radio.ui

import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import io.github.anshuly315.gunjan.radio.data.RadioBrowserApi
import io.github.anshuly315.gunjan.radio.data.RadioPlayer
import io.github.anshuly315.gunjan.radio.data.RadioStation
import io.github.anshuly315.gunjan.radio.local.LocalMusic
import io.github.anshuly315.gunjan.radio.local.LocalPlayer
import io.github.anshuly315.gunjan.radio.local.LocalSong
import io.github.anshuly315.gunjan.radio.ui.icons.ArrowBack
import io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons
import io.github.anshuly315.gunjan.radio.vybe.VybeEngine
import io.github.anshuly315.gunjan.radio.vybe.VybeStatus
import io.github.anshuly315.gunjan.radio.vybe.core.VybeAnswer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** The Khoj bar, drawn by the app above each tab's banner; when present the banner drops its gear. */
val LocalKhojBar = staticCompositionLocalOf<(@Composable () -> Unit)?> { null }

/** A YouTube result as Khoj shows it; the app fills these in and knows how to play them. */
class KhojRow(
    val title: String,
    val subtitle: String,
    val art: String?,
    val play: () -> Unit,
)

/** What only the app can do for Khoj: search YouTube and open its own pages. */
class KhojHost(
    val searchYouTube: suspend (String) -> List<KhojRow>,
    val openYouTube: (String) -> Unit,
    val openSettings: (String?) -> Unit,
)

/** The settings Khoj can jump to, with the words people use for them. */
private val SettingEntries =
    listOf(
        "Equalizer" to "equaliser eq bass treble sound",
        "Normalise volume" to "normalise normalize volume loudness loud quiet level replaygain",
        "Skip silence" to "skip silence silent gap",
        "Sleep timer" to "sleep timer stop",
        "Theme" to "theme dark light colour color",
        "Player layout" to "now playing player layout style",
        "Lyrics" to "lyrics words",
        "Crossfade" to "crossfade gapless fade",
        "Animated artwork" to "animated artwork cover moving",
        "Glass effect" to "glass blur transparency",
        "Font" to "font typeface text size",
        "Streaming quality" to "quality bitrate data",
        "Backup" to "backup restore",
        "Storage" to "storage cache downloads",
        "Delay" to "delay echo reverb effects",
        "Language" to "language",
        "Radio" to "radio stations",
    )

private val Moods = listOf("songs for a long drive", "calm instrumental for study", "90s hindi romance", "late night lo-fi", "workout energy")

private enum class Scope(val label: String) { All("All"), Mine("My Music"), Radio("Radio"), YouTube("YouTube"), Settings("Settings") }

private fun recent(context: Context): List<String> =
    context.getSharedPreferences("khoj", Context.MODE_PRIVATE).getString("recent", "")!!.split('\n').filter { it.isNotBlank() }

private fun rememberQuery(context: Context, q: String) {
    val list = (listOf(q) + recent(context).filterNot { it.equals(q, true) }).take(8)
    context.getSharedPreferences("khoj", Context.MODE_PRIVATE).edit().putString("recent", list.joinToString("\n")).apply()
}

@Composable
fun KhojScreen(
    localPlayer: LocalPlayer,
    radioPlayer: RadioPlayer,
    api: RadioBrowserApi,
    host: KhojHost,
    bottomPadding: Dp,
    startVoice: Boolean,
    back: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val engine = remember { VybeEngine.get(context) }
    val vybe by engine.status.collectAsState()
    var query by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf("") }
    var scopeSel by remember { mutableStateOf(Scope.All) }
    var songs by remember { mutableStateOf<List<LocalSong>>(emptyList()) }
    var recents by remember { mutableStateOf(recent(context)) }
    LaunchedEffect(Unit) { songs = runCatching { LocalMusic.scan(context) }.getOrDefault(emptyList()) }
    // Re-run once a download lands (status turns LoadingModel), so the first search after setup works.
    LaunchedEffect(songs, vybe is VybeStatus.LoadingModel) { if (songs.isNotEmpty()) engine.sync(songs) }
    val focusRequester = remember { FocusRequester() }
    val voice =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
            val said = r.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!said.isNullOrBlank()) { query = said; submitted = said }
        }
    fun listen() {
        runCatching {
            voice.launch(
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    .putExtra(RecognizerIntent.EXTRA_PROMPT, "Say a song, a station or a mood"),
            )
        }
    }
    LaunchedEffect(Unit) { if (startVoice) listen() else runCatching { focusRequester.requestFocus() } }
    // Searching as you type, after a short pause.
    LaunchedEffect(query) {
        if (query.isBlank()) { submitted = ""; return@LaunchedEffect }
        delay(450)
        submitted = query.trim()
    }

    // Results, each source on its own so a slow one never holds up the others.
    var mine by remember { mutableStateOf<List<LocalSong>>(emptyList()) }
    var moods by remember { mutableStateOf<List<Pair<LocalSong, Int>>>(emptyList()) }
    var stations by remember { mutableStateOf<List<RadioStation>?>(null) }
    // Vybe for radio: the mood matched against the genre list, and stations from the best genres.
    val radioStore = remember { io.github.anshuly315.gunjan.radio.data.RadioStore(context) }
    var genres by remember { mutableStateOf<List<String>>(emptyList()) }
    var radioMoods by remember { mutableStateOf<List<io.github.anshuly315.gunjan.radio.vybe.RadioMoodHit>>(emptyList()) }
    LaunchedEffect(Unit) { genres = runCatching { api.tags().map { it.name }.filter { isGenreTag(it) } }.getOrDefault(emptyList()) }
    // Embeds the genres in the background once the model is up, so the first mood search is quick.
    LaunchedEffect(genres, vybe is VybeStatus.Ready || vybe is VybeStatus.Indexing) {
        if (genres.isNotEmpty() && (vybe is VybeStatus.Ready || vybe is VybeStatus.Indexing)) {
            engine.warmTexts(genres.map(io.github.anshuly315.gunjan.radio.vybe.RadioVybe::genreText))
        }
    }
    var youtube by remember { mutableStateOf<List<KhojRow>?>(null) }
    LaunchedEffect(submitted, songs) {
        val q = submitted
        mine = if (q.isBlank()) emptyList() else songs.filter { it.title.contains(q, true) || it.artist.contains(q, true) || it.album.contains(q, true) }.take(6)
    }
    LaunchedEffect(submitted, vybe) {
        val q = submitted
        moods = emptyList()
        if (q.isBlank() || vybe !is VybeStatus.Ready && vybe !is VybeStatus.Indexing) return@LaunchedEffect
        val byId = songs.associateBy { it.id }
        moods =
            when (val a = runCatching { engine.search(q, 8) }.getOrNull()) {
                is VybeAnswer.Described -> if (a.weak) emptyList() else a.hits.mapNotNull { h -> byId[h.songId]?.let { it to (h.score * 100).toInt().coerceIn(1, 99) } }
                is VybeAnswer.References -> a.hits.mapNotNull { h -> byId[h.songId]?.let { it to (h.score * 100).toInt().coerceIn(1, 99) } }
                else -> emptyList()
            }.filterNot { (s, _) -> mine.any { it.id == s.id } }.take(5)
    }
    LaunchedEffect(submitted, genres, vybe is VybeStatus.Ready || vybe is VybeStatus.Indexing) {
        radioMoods = emptyList()
        val q = submitted
        if (q.isBlank() || genres.isEmpty() || vybe !is VybeStatus.Ready && vybe !is VybeStatus.Indexing) return@LaunchedEffect
        radioMoods = runCatching { io.github.anshuly315.gunjan.radio.vybe.RadioVybe.search(engine, api, radioStore, q, genres) }.getOrDefault(emptyList())
    }
    LaunchedEffect(submitted) {
        stations = null
        if (submitted.isBlank()) return@LaunchedEffect
        stations = runCatching { api.search(submitted, 8) }.getOrDefault(emptyList())
    }
    LaunchedEffect(submitted) {
        youtube = null
        if (submitted.isBlank()) return@LaunchedEffect
        youtube = runCatching { host.searchYouTube(submitted) }.getOrDefault(emptyList()).take(5)
    }
    val settingHits =
        remember(submitted) {
            val q = submitted.lowercase()
            if (q.isBlank()) emptyList() else SettingEntries.filter { (name, words) -> name.lowercase().contains(q) || q.split(' ').any { w -> w.length > 2 && words.contains(w) } }
        }
    fun keep() { if (submitted.isNotBlank()) { rememberQuery(context, submitted); recents = recent(context) } }

    GlassPage {
    Column(Modifier.fillMaxSize().padding(top = 48.dp)) {
        // The search field.
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassCircleButton("Back", size = 44.dp, onClick = back) {
                Icon(LocalIcons.ArrowBack, null, tint = Ink, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Row(
                Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(50)).glass(RoundedCornerShape(50))
                    .border(1.dp, Mint.copy(alpha = 0.55f), RoundedCornerShape(50)).padding(start = 14.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("✦", color = Mint, fontSize = 18.sp)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Text("Search or describe a mood", color = Muted, fontSize = 15.sp, maxLines = 1)
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Ink, fontSize = 15.sp),
                        cursorBrush = SolidColor(Mint),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { submitted = query.trim(); keep(); focus.clearFocus() }),
                        modifier =
                            Modifier.fillMaxWidth().focusRequester(focusRequester).semantics {
                                contentDescription = "Search songs, stations, moods and settings"
                            },
                    )
                }
                Box(
                    Modifier.size(36.dp).clip(CircleShape)
                        .clickable { if (query.isEmpty()) listen() else query = "" }
                        .clearAndSetSemantics {
                            contentDescription = if (query.isEmpty()) "Search by voice" else "Clear search"
                            role = androidx.compose.ui.semantics.Role.Button
                        },
                    contentAlignment = Alignment.Center,
                ) { Text(if (query.isEmpty()) "🎙" else "✕", color = Muted, fontSize = if (query.isEmpty()) 16.sp else 15.sp) }
            }
        }
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Scope.entries) { s -> Chip(s.label, s == scopeSel) { scopeSel = s } }
        }
        Spacer(Modifier.height(6.dp))
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = bottomPadding)) {
            // Vybe's one-time setup lives here now that My Music has no Vybe tile: shown until the
            // model is on the phone, then never again.
            if (vybe is VybeStatus.NoModel || vybe is VybeStatus.Downloading || (vybe is VybeStatus.Failed && !engine.isInstalled())) {
                item { VybeSetupCard(vybe, onDownload = { engine.downloadModel() }, onCancel = { engine.cancelDownload() }) }
            }
            if (submitted.isBlank()) {
                if (recents.isNotEmpty()) {
                    item { KhojLabel("Recent") }
                    item {
                        FlowRow(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            recents.forEach { r -> Chip("🕘 $r", false) { query = r; submitted = r } }
                            Chip("Clear", false) {
                                context.getSharedPreferences("khoj", Context.MODE_PRIVATE).edit().remove("recent").apply()
                                recents = emptyList()
                            }
                        }
                    }
                }
                item { KhojLabel("Try describing a mood") }
                items(Moods) { m ->
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 4.dp).fillMaxWidth().clip(io.github.anshuly315.gunjan.radio.ui.appRounded(16.dp)).card(io.github.anshuly315.gunjan.radio.ui.appRounded(16.dp))
                            .clickable { query = m; submitted = m }.padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("✦", color = Mint, fontSize = 14.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(m, color = Ink, fontSize = 15.sp)
                    }
                }
                item { KhojLabel("Jump to") }
                item {
                    Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Equalizer", "Sleep timer", "Theme", "Settings").forEach { s ->
                            Box(
                                Modifier.weight(1f).height(52.dp).clip(io.github.anshuly315.gunjan.radio.ui.appRounded(14.dp)).card(io.github.anshuly315.gunjan.radio.ui.appRounded(14.dp))
                                    .clickable { host.openSettings(if (s == "Settings") null else s) },
                                contentAlignment = Alignment.Center,
                            ) { Text(s, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1) }
                        }
                    }
                }
                return@LazyColumn
            }
            val all = scopeSel == Scope.All
            if (all || scopeSel == Scope.Mine) {
                if (mine.isNotEmpty()) {
                    item { KhojLabel("In your library", Color(0xFFFFC53D)) }
                    items(mine, key = { "m" + it.id }) { s ->
                        SongRow(s, null) { keep(); scope.launch { localPlayer.play(mine, mine.indexOf(s), "Khoj") } }
                    }
                }
                if (moods.isNotEmpty()) {
                    item { KhojLabel("Mood match in your library", Color(0xFFFFC53D)) }
                    items(moods, key = { "v" + it.first.id }) { (s, pct) ->
                        val list = moods.map { it.first }
                        SongRow(s, pct) { keep(); scope.launch { localPlayer.play(list, list.indexOf(s), "Khoj · $submitted") } }
                    }
                }
                if (scopeSel == Scope.Mine && mine.isEmpty() && moods.isEmpty()) item { Empty("Nothing in your library matches.") }
            }
            if (all || scopeSel == Scope.Radio) {
                val rm = radioMoods.filterNot { h -> stations.orEmpty().any { it.uuid == h.station.uuid } }
                if (rm.isNotEmpty()) {
                    item { KhojLabel("Mood match on radio", Color(0xFFFF7A4D)) }
                    val list = rm.map { it.station }
                    items(rm, key = { "rv" + it.station.uuid }) { h ->
                        StationRow(h.station, h.reason) { keep(); scope.launch { radioPlayer.play(list, list.indexOf(h.station), "Khoj · $submitted") } }
                    }
                }
                val st = stations
                if (st == null) {
                    if (scopeSel == Scope.Radio) item { Loading() }
                } else if (st.isNotEmpty()) {
                    item { KhojLabel("Stations", Color(0xFFFF7A4D)) }
                    items(st, key = { "r" + it.uuid }) { s ->
                        StationRow(s) { keep(); scope.launch { radioPlayer.play(st, st.indexOf(s), "Khoj") } }
                    }
                } else if (scopeSel == Scope.Radio && rm.isEmpty()) {
                    item { Empty("No stations match.") }
                }
            }
            if (all || scopeSel == Scope.YouTube) {
                val yt = youtube
                if (yt == null) {
                    if (scopeSel == Scope.YouTube || all) item { Loading() }
                } else {
                    item { KhojLabel("YouTube", Color(0xFFFF5C8A)) }
                    items(yt.size) { i ->
                        val r = yt[i]
                        ArtRow(r.title, r.subtitle, r.art) { keep(); r.play() }
                    }
                    item {
                        Text(
                            "See all YouTube results for “$submitted”",
                            color = Mint,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp).clip(RoundedCornerShape(50)).clickable { keep(); host.openYouTube(submitted) },
                        )
                    }
                }
            }
            if (all || scopeSel == Scope.Settings) {
                if (settingHits.isNotEmpty()) {
                    item { KhojLabel("Settings", Color(0xFF9B8CFF)) }
                    items(settingHits.size) { i ->
                        val (name, _) = settingHits[i]
                        Row(
                            Modifier.fillMaxWidth().clickable { host.openSettings(name) }.padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("⚙", color = Color(0xFF9B8CFF), fontSize = 18.sp)
                            Spacer(Modifier.width(14.dp))
                            Text(name, color = Ink, fontSize = 15.sp, modifier = Modifier.weight(1f))
                            Text("›", color = Muted, fontSize = 20.sp)
                        }
                    }
                } else if (scopeSel == Scope.Settings) {
                    item { Empty("No setting by that name.") }
                }
            }
        }
    }
    }
}

@Composable
private fun KhojLabel(
    text: String,
    dot: Color? = null,
) {
    Row(Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (dot != null) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(dot))
            Spacer(Modifier.width(8.dp))
        }
        Text(text.uppercase(), color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
    }
}

@Composable
private fun Empty(text: String) = Text(text, color = Muted, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))

@Composable
private fun Loading() = Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) { CircularProgressIndicator(color = Mint, modifier = Modifier.size(22.dp), strokeWidth = 2.dp) }

@Composable
private fun SongRow(
    s: LocalSong,
    percent: Int?,
    onClick: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        // A note sits underneath, so a song with no cover is not a blank square.
        Box(Modifier.size(48.dp).clip(io.github.anshuly315.gunjan.radio.ui.appRounded(10.dp)).background(Wash), contentAlignment = Alignment.Center) {
            Text("♪", color = Muted, fontSize = 22.sp)
            AsyncImage(model = io.github.anshuly315.gunjan.radio.local.LocalArtwork.phoneArt(s.albumId), contentDescription = null, modifier = Modifier.fillMaxSize())
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(s.title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(listOf(s.artist, s.album).filter { it.isNotBlank() }.joinToString(" · "), color = Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (percent != null) {
            Text(
                "$percent%",
                color = Color(0xFFFFC53D),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xFFFFC53D).copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}

@Composable
private fun StationRow(
    s: RadioStation,
    reason: String? = null,
    onClick: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).clip(io.github.anshuly315.gunjan.radio.ui.appRounded(10.dp)).background(Wash), contentAlignment = Alignment.Center) {
            if (s.favicon.isNotBlank()) {
                AsyncImage(model = s.favicon, contentDescription = null, modifier = Modifier.fillMaxSize())
            } else {
                Text(flagOf(s.countryCode), fontSize = 22.sp)
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(s.name.trim(), color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(listOf(s.country, prettyList(s.tags).take(40)).filter { it.isNotBlank() }.joinToString(" · "), color = Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        // Why a mood match is here: the genre it came from, or "Yours" for a station you keep.
        if (reason != null) {
            Text(
                reason,
                color = Color(0xFFFF7A4D),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier.widthIn(max = 110.dp).clip(RoundedCornerShape(50)).background(Color(0xFFFF7A4D).copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 3.dp),
            )
        } else Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFFF4D4D)))
            Spacer(Modifier.width(5.dp))
            Text("LIVE", color = Color(0xFFFF7A4D), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ArtRow(
    title: String,
    subtitle: String,
    art: String?,
    onClick: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        AsyncImage(model = art, contentDescription = null, modifier = Modifier.size(48.dp).clip(io.github.anshuly315.gunjan.radio.ui.appRounded(10.dp)).background(Wash))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Vybe's one-time setup: what it is, the download, its progress, and a retry if it failed. */
@Composable
private fun VybeSetupCard(status: VybeStatus, onDownload: () -> Unit, onCancel: () -> Unit) {
    val shape = io.github.anshuly315.gunjan.radio.ui.appRounded(20.dp)
    val tint = Color(0xFFFF9A6B)
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            .card(shape).clip(shape)
            .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(tint.copy(alpha = 0.22f), Color.Transparent)))
            .padding(16.dp),
    ) {
        Text("Set up Vybe", color = Ink, fontSize = 16.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(
            "Describe a mood here, like \"rainy evening\" or \"workout\", and Vybe finds it in your music. " +
                "It runs on the phone; this is a one-time download of " + (VybeEngine.MODEL_BYTES / 1_000_000) + " MB.",
            color = Muted, fontSize = 13.sp,
        )
        Spacer(Modifier.height(12.dp))
        when (status) {
            is VybeStatus.Downloading -> {
                val f = if (status.total > 0) (status.bytes.toFloat() / status.total).coerceIn(0f, 1f) else 0f
                androidx.compose.material3.LinearProgressIndicator(progress = { f }, color = tint, trackColor = tint.copy(alpha = 0.2f), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (status.verifying) "Checking the download…" else "Downloading… ${(f * 100).toInt()}%", color = Muted, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    if (!status.verifying) Chip("Cancel", false, onCancel)
                }
            }
            is VybeStatus.Failed -> {
                Text(status.message, color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Chip("Try again", true, onDownload)
            }
            else -> Chip("Download", true, onDownload)
        }
    }
}
