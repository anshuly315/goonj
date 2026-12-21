package io.github.anshuly315.gunjan.radio.ui

import io.github.anshuly315.gunjan.radio.data.genre
import io.github.anshuly315.gunjan.radio.data.shortCountry

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.domain.data.radio.RadioStreams
import com.maxrave.domain.mediaservice.handler.PlayerEvent
import io.github.anshuly315.gunjan.radio.data.RadioBrowserApi
import io.github.anshuly315.gunjan.radio.data.RadioNow
import io.github.anshuly315.gunjan.radio.data.RadioPlayer
import io.github.anshuly315.gunjan.radio.data.RadioRecorder
import io.github.anshuly315.gunjan.radio.data.RadioSongLog
import io.github.anshuly315.gunjan.radio.data.RadioStation
import io.github.anshuly315.gunjan.radio.data.RadioStore
import io.github.anshuly315.gunjan.radio.ui.icons.ArrowBack
import io.github.anshuly315.gunjan.radio.ui.icons.Favorite
import io.github.anshuly315.gunjan.radio.ui.icons.FavoriteBorder
import io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons
import io.github.anshuly315.gunjan.radio.ui.icons.Share
import kotlinx.coroutines.launch

private val FavPink = Color(0xFFFF8FB1)
private val RecordRed = Color(0xFFFF4D4D)

/**
 * One station on its own page: its artwork large, where it is from and what it plays, what is on
 * air now and what it has played while the app was open, the facts the directory has about it,
 * and stations like it.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
internal fun StationPage(
    station: RadioStation,
    api: RadioBrowserApi,
    store: RadioStore,
    player: RadioPlayer,
    bottomPadding: androidx.compose.ui.unit.Dp,
    back: () -> Unit,
    open: (RadioStation) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val favs by store.favourites.collectAsState()
    val fav = favs.any { it.uuid == station.uuid }
    val nowPlaying by player.handler.nowPlaying.collectAsState()
    val control by player.handler.controlState.collectAsState()
    val stalled = rememberStationStalled(player.handler)
    val isThis = nowPlaying?.mediaId == RadioStreams.idFor(station.uuid)
    val title = rememberStationTitle(station, store)
    val log by RadioSongLog.songs.collectAsState()
    val heard = log[station.uuid].orEmpty()
    var similar by remember(station.uuid) { mutableStateOf<List<RadioStation>>(emptyList()) }
    LaunchedEffect(station.uuid) {
        val tag = station.genre()
        similar =
            runCatching {
                (if (tag != null) api.byTag(tag, 30) else if (station.countryCode.isNotBlank()) api.byCountry(station.countryCode, 30) else emptyList())
            }.getOrDefault(emptyList()).filter { it.uuid != station.uuid }.take(15)
    }
    val recording by RadioRecorder.current.collectAsState()
    val recordingThis = recording?.stationUuid == station.uuid
    // Reports how a recording ended, once, wherever it was stopped from.
    val recordResult by RadioRecorder.result.collectAsState()
    LaunchedEffect(recordResult) {
        when (val r = recordResult) {
            is RadioRecorder.Result.Saved -> Toast.makeText(context, "Saved to ${r.folder}. It's in My Music now.", Toast.LENGTH_LONG).show()
            is RadioRecorder.Result.Failed -> Toast.makeText(context, r.reason, Toast.LENGTH_LONG).show()
            null -> {}
        }
        if (recordResult != null) RadioRecorder.consumeResult()
    }
    var streamQuality by remember(station.uuid) { mutableStateOf(io.github.anshuly315.gunjan.radio.data.StreamChoices.qualityOf(station)) }
    val tags = remember(station.tags) { station.tags.split(',').map { it.trim() }.filter { it.isNotBlank() }.distinct().take(5) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 44.dp, bottom = bottomPadding)) {
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                GlassCircleButton("Back", onClick = back) { Icon(LocalIcons.ArrowBack, null, tint = Ink, modifier = Modifier.size(20.dp)) }
                Spacer(Modifier.weight(1f))
                GlassCircleButton("Share station", onClick = { shareStation(context, station) }) { Icon(LocalIcons.Share, null, tint = Ink, modifier = Modifier.size(20.dp)) }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                StationArt(
                    station,
                    Modifier.size(220.dp).shadow(28.dp, io.github.anshuly315.gunjan.radio.ui.appRounded(44.dp), ambientColor = Mint, spotColor = Mint),
                    44.dp,
                )
                Spacer(Modifier.height(16.dp))
                Text(station.name, color = Ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                val where = listOf(shortCountry(station.country), prettyList(station.language)).filter { it.isNotBlank() }.joinToString(" · ")
                if (where.isNotBlank()) Text("${flagOf(station.countryCode)}  $where", color = Muted, fontSize = 14.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    tags.forEach { t -> Text(t, color = Ink, fontSize = 12.sp, modifier = Modifier.card(RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 6.dp)) }
                    StreamQualityChip(station, api, player, isThis) { streamQuality = it }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp).card(io.github.anshuly315.gunjan.radio.ui.appRounded(22.dp)).padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                val reconnecting = isThis && control.isPlaying && stalled
                Box(Modifier.size(8.dp).clip(CircleShape).background(if (isThis && control.isPlaying && !reconnecting) Color(0xFFFF4D4D) else Muted))
                Spacer(Modifier.width(8.dp))
                Text(if (reconnecting) "RECONNECTING" else if (isThis && control.isPlaying) "ON AIR" else "NOW", color = Mint, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.width(12.dp))
                Text(
                    title ?: if (store.showNowPlaying) "This station doesn't share song names" else "Song names are off in settings",
                    color = if (title != null) Ink else Muted,
                    fontSize = 15.sp,
                    fontWeight = if (title != null) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(vertical = 20.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                GlassCircleButton(if (fav) "Remove from favourites" else "Add to favourites", size = 54.dp, onClick = { store.toggleFavourite(station) }) {
                    Icon(if (fav) LocalIcons.Favorite else LocalIcons.FavoriteBorder, null, tint = if (fav) FavPink else Ink, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(28.dp))
                AccentPlayButton(playing = isThis && control.isPlaying, size = 76.dp) {
                    if (isThis) {
                        scope.launch { player.handler.onPlayerEvent(PlayerEvent.PlayPause) }
                    } else {
                        val queue = listOf(station) + similar
                        scope.launch { player.play(queue, 0, station.name) }
                    }
                }
                Spacer(Modifier.width(28.dp))
                GlassCircleButton("Save to the first free preset", size = 54.dp, onClick = {
                    val presets = store.presets.value
                    val slot = presets.indexOfFirst { it?.uuid == station.uuid }.takeIf { it >= 0 } ?: presets.indexOfFirst { it == null }
                    when {
                        presets.any { it?.uuid == station.uuid } -> Toast.makeText(context, "Already preset ${slot + 1}", Toast.LENGTH_SHORT).show()
                        slot < 0 -> Toast.makeText(context, "All presets are full. Hold one on the Radio page to replace it.", Toast.LENGTH_LONG).show()
                        else -> {
                            store.setPreset(slot, station)
                            Toast.makeText(context, "Saved to preset ${slot + 1}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }) { Text("P+", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold) }
                Spacer(Modifier.width(20.dp))
                // Record: a red dot, a red square while this station is being recorded.
                GlassCircleButton(if (recordingThis) "Stop recording" else "Record this station", size = 54.dp, onClick = {
                    when {
                        recordingThis -> RadioRecorder.stop()
                        recording != null -> Toast.makeText(context, "Already recording ${recording?.stationName}", Toast.LENGTH_SHORT).show()
                        else -> {
                            RadioRecorder.start(context, station)
                            if (RadioRecorder.current.value != null) Toast.makeText(context, "Recording ${station.name}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }) {
                    Box(Modifier.size(if (recordingThis) 16.dp else 20.dp).clip(if (recordingThis) io.github.anshuly315.gunjan.radio.ui.appRounded(4.dp) else CircleShape).background(RecordRed))
                }
            }
        }
        if (recordingThis) {
            item {
                // Ticks every second while recording, from the moment it began.
                var now by remember { mutableStateOf(System.currentTimeMillis()) }
                LaunchedEffect(Unit) {
                    while (true) {
                        now = System.currentTimeMillis()
                        kotlinx.coroutines.delay(1000)
                    }
                }
                val r = recording
                val secs = ((now - (r?.startedAt ?: now)) / 1000).coerceAtLeast(0)
                val mb = (r?.bytes ?: 0) / (1024f * 1024f)
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 16.dp).card(io.github.anshuly315.gunjan.radio.ui.appRounded(22.dp)).padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(RecordRed))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Recording  %d:%02d  ·  %.1f MB".format(secs / 60, secs % 60, mb),
                        color = Ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    Text("Stop", color = RecordRed, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(RoundedCornerShape(50)).clickable { RadioRecorder.stop() }.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
        }
        if (heard.isNotEmpty()) {
            item {
                SectionHeader("Played on this station")
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).card(io.github.anshuly315.gunjan.radio.ui.appRounded(22.dp)).padding(horizontal = 16.dp, vertical = 4.dp)) {
                    val fmt = remember { java.text.SimpleDateFormat("H:mm", java.util.Locale.getDefault()) }
                    heard.take(8).forEachIndexed { i, e ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(e.title, color = Ink, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(8.dp))
                            Text(if (i == 0) "now" else fmt.format(java.util.Date(e.atMillis)), color = Muted, fontSize = 12.sp)
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
        item {
            // The station report: what this phone has seen of the station.
            val listened by io.github.anshuly315.gunjan.radio.data.RadioListenLog.all.collectAsState()
            val mine = listened[station.uuid]
            val health = remember(station.uuid, mine?.plays) { io.github.anshuly315.gunjan.radio.data.StationHealthLog.record(station.uuid) }
            if (mine != null || health != null) {
                SectionHeader("Your listening")
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).card(io.github.anshuly315.gunjan.radio.ui.appRounded(22.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row {
                        Fact("Time listened", mine?.let { listenTime(it.seconds) } ?: "—", Modifier.weight(1f))
                        Fact("Plays", mine?.plays?.takeIf { it > 0 }?.toString() ?: "—", Modifier.weight(1f))
                    }
                    Row {
                        val tries = health?.let { it.ok + it.failed } ?: 0
                        Fact("Connected", if (tries > 0) "${health!!.ok} of $tries times" else "—", Modifier.weight(1f))
                        Fact("Last played", mine?.lastMillis?.takeIf { it > 0 }?.let { lastPlayed(it) } ?: "—", Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
        item {
            SectionHeader("About")
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).card(io.github.anshuly315.gunjan.radio.ui.appRounded(22.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row {
                    Fact("Votes", if (station.votes > 0) "%,d".format(station.votes) else "—", Modifier.weight(1f))
                    Fact("Stream", streamQuality.ifBlank { if (station.isHls) "HLS" else "—" }, Modifier.weight(1f))
                }
                Row {
                    Fact("Country", shortCountry(station.country).ifBlank { "—" }, Modifier.weight(1f))
                    Fact("Language", prettyList(station.language).ifBlank { "—" }, Modifier.weight(1f))
                }
                if (station.homepage.startsWith("http")) {
                    Column(Modifier.clip(io.github.anshuly315.gunjan.radio.ui.appRounded(8.dp)).clickable {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(station.homepage)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    }) {
                        Text("Website", color = Muted, fontSize = 12.sp)
                        Text(station.homepage.removePrefix("https://").removePrefix("http://").removePrefix("www.").trimEnd('/'), color = Mint, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        if (similar.isNotEmpty()) {
            item {
                SectionHeader("More like this")
                StationShelf(similar, onPlay = { i -> scope.launch { player.play(similar, i, "Like ${station.name}") } }, onOpen = open, size = 112.dp)
            }
        }
    }
}

@Composable
private fun Fact(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, color = Muted, fontSize = 12.sp)
        Text(value, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * The station's stream quality. When the directory lists the station with other streams too, it
 * opens a menu of them; the pick is kept for the station and, if it is playing, switches at once.
 */
@Composable
private fun StreamQualityChip(
    station: RadioStation,
    api: RadioBrowserApi,
    player: RadioPlayer,
    playingThis: Boolean,
    onQuality: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var options by remember(station.uuid) { mutableStateOf<List<io.github.anshuly315.gunjan.radio.data.StreamOption>>(emptyList()) }
    var chosen by remember(station.uuid) { mutableStateOf(io.github.anshuly315.gunjan.radio.data.StreamChoices.get(station.uuid)) }
    var open by remember { mutableStateOf(false) }
    LaunchedEffect(station.uuid) { options = runCatching { api.streamOptions(station) }.getOrDefault(emptyList()) }
    val label = chosen?.label ?: station.quality
    val choosable = options.size > 1
    if (label.isBlank() && !choosable) return
    Box {
        Text(
            if (choosable) "${label.ifBlank { "Quality" }} ▾" else label,
            color = Ink,
            fontSize = 12.sp,
            fontWeight = if (choosable) FontWeight.SemiBold else FontWeight.Normal,
            modifier =
                Modifier.card(RoundedCornerShape(50)).clip(RoundedCornerShape(50))
                    .then(if (choosable) Modifier.clickable { open = true } else Modifier)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
        )
        JellyMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { o ->
                val current = if (chosen == null) o.own else (!o.own && o.url == chosen?.url)
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text((if (current) "✓ " else "") + o.label + (if (o.own) "  (default)" else "")) },
                    onClick = {
                        open = false
                        if (current) return@DropdownMenuItem
                        io.github.anshuly315.gunjan.radio.data.StreamChoices.set(station.uuid, o)
                        chosen = io.github.anshuly315.gunjan.radio.data.StreamChoices.get(station.uuid)
                        onQuality(io.github.anshuly315.gunjan.radio.data.StreamChoices.qualityOf(station))
                        com.maxrave.domain.data.radio.RadioStreams.register(RadioStreams.idFor(station.uuid), io.github.anshuly315.gunjan.radio.data.StreamChoices.linkFor(station))
                        if (playingThis) {
                            // Start again on the new stream, keeping the queue the station was in.
                            val queue = RadioNow.queue.value.takeIf { q -> q.any { it.uuid == station.uuid } } ?: listOf(station)
                            scope.launch { player.play(queue, queue.indexOfFirst { it.uuid == station.uuid }.coerceAtLeast(0), "Radio") }
                        }
                        Toast.makeText(context, "${station.name}: ${o.label}", Toast.LENGTH_SHORT).show()
                    },
                )
            }
        }
    }
}

/** "2 h 05 min", "12 min", "40 s". */
internal fun listenTime(seconds: Long): String =
    when {
        seconds >= 3600 -> "${seconds / 3600} h ${"%02d".format((seconds % 3600) / 60)} min"
        seconds >= 60 -> "${seconds / 60} min"
        else -> "$seconds s"
    }

/** "Today", "Yesterday", or the date. */
internal fun lastPlayed(millis: Long): String {
    val day = 86_400_000L
    val zone = java.util.TimeZone.getDefault()
    fun dayOf(t: Long) = (t + zone.getOffset(t)) / day
    return when (dayOf(System.currentTimeMillis()) - dayOf(millis)) {
        0L -> "Today"
        1L -> "Yesterday"
        else -> java.text.SimpleDateFormat("d MMM", java.util.Locale.getDefault()).format(java.util.Date(millis))
    }
}
