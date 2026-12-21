package io.github.anshuly315.gunjan.radio.ui

import android.widget.Toast
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.domain.data.radio.RadioStreams
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.mediaservice.handler.PlayerEvent
import com.maxrave.domain.mediaservice.handler.SimpleMediaState
import io.github.anshuly315.gunjan.radio.data.IcyReader
import io.github.anshuly315.gunjan.radio.data.RadioNow
import io.github.anshuly315.gunjan.radio.data.RadioPlayer
import io.github.anshuly315.gunjan.radio.data.RadioStation
import io.github.anshuly315.gunjan.radio.data.RadioStore
import io.github.anshuly315.gunjan.radio.ui.icons.Favorite
import io.github.anshuly315.gunjan.radio.ui.icons.FavoriteBorder
import io.github.anshuly315.gunjan.radio.ui.icons.Info
import io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons
import io.github.anshuly315.gunjan.radio.ui.icons.Pause
import io.github.anshuly315.gunjan.radio.ui.icons.PlayArrow
import io.github.anshuly315.gunjan.radio.ui.icons.SkipNext
import io.github.anshuly315.gunjan.radio.ui.icons.SkipPrevious
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val LiveRed = Color(0xFFFF4D4D)

/** The station on the speakers: found by the player's own media id, so Next/Previous follow it. */
@Composable
internal fun rememberPlayingStation(handler: MediaPlayerHandler): RadioStation? {
    val nowPlaying by handler.nowPlaying.collectAsState()
    val queue by RadioNow.queue.collectAsState()
    val picked by RadioNow.station.collectAsState()
    val id = nowPlaying?.mediaId
    if (!RadioStreams.isStation(id)) return null
    return queue.firstOrNull { RadioStreams.idFor(it.uuid) == id }
        ?: picked?.takeIf { RadioStreams.idFor(it.uuid) == id }
}

/**
 * True while a station should be playing but its stream position has not moved for 4 s: the
 * connection dropped and the player is retrying it. The player keeps reporting "playing" through a
 * reconnect (so the lock screen and media controls do not flicker), so the stopped clock is the
 * only sign of it.
 */
@Composable
internal fun rememberStationStalled(handler: MediaPlayerHandler): Boolean {
    val control by handler.controlState.collectAsState()
    val log = io.github.anshuly315.gunjan.radio.data.RadioListenLog
    var stalled by remember { mutableStateOf(log.isStalled(control.isPlaying)) }
    LaunchedEffect(control.isPlaying) {
        while (true) {
            stalled = log.isStalled(control.isPlaying)
            if (!control.isPlaying) break
            delay(1_000)
        }
    }
    return stalled
}

/**
 * What the playing station says is on air, with a live dot, its connection state and the
 * station transport: previous / play-pause / next move through the stations it was queued with.
 */
@Composable
internal fun NowPlayingCard(
    handler: MediaPlayerHandler,
    store: RadioStore,
    modifier: Modifier = Modifier,
    onOpen: (RadioStation) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val s = rememberPlayingStation(handler) ?: return
    val control by handler.controlState.collectAsState()
    val media by handler.simpleMediaState.collectAsState()
    // A live stream reports Loading for as long as it downloads, which is always: only a real stall
    // (Buffering), or loading before any sound, counts as connecting.
    val connecting = media is SimpleMediaState.Buffering || (!control.isPlaying && (media is SimpleMediaState.Loading || media is SimpleMediaState.Initial))
    val stalled = rememberStationStalled(handler)
    val title = rememberStationTitle(s, store)
    val favs by store.favourites.collectAsState()
    val fav = favs.any { it.uuid == s.uuid }
    val status =
        when {
            stalled -> "RECONNECTING"
            connecting -> "CONNECTING"
            control.isPlaying -> "LIVE"
            else -> "PAUSED"
        }
    Column(modifier.fillMaxWidth().card(io.github.anshuly315.gunjan.radio.ui.appRounded(28.dp)).padding(16.dp)) {
        Row(Modifier.clip(io.github.anshuly315.gunjan.radio.ui.appRounded(18.dp)).clickable { onOpen(s) }, verticalAlignment = Alignment.CenterVertically) {
            StationArt(s, Modifier.size(72.dp), 18.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LiveDot(live = status == "LIVE", connecting = connecting || stalled)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        listOf(status, s.quality).filter { it.isNotBlank() }.joinToString(" · "),
                        color = Mint,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(title ?: s.name, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    if (title != null) listOf(s.name, io.github.anshuly315.gunjan.radio.data.shortCountry(s.country)).filter { it.isNotBlank() }.joinToString(" · ") else s.subtitle,
                    color = Muted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        LiveBars(playing = control.isPlaying && !connecting && !stalled, color = Mint)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            TransportButton(if (fav) LocalIcons.Favorite else LocalIcons.FavoriteBorder, if (fav) "Remove from favourites" else "Add to favourites", tint = if (fav) Color(0xFFFF8FB1) else Ink) {
                store.toggleFavourite(s)
            }
            TransportButton(LocalIcons.SkipPrevious, "Previous station") { scope.launch { handler.onPlayerEvent(PlayerEvent.Previous) } }
            AccentPlayButton(playing = control.isPlaying) { scope.launch { handler.onPlayerEvent(PlayerEvent.PlayPause) } }
            TransportButton(LocalIcons.SkipNext, "Next station") { scope.launch { handler.onPlayerEvent(PlayerEvent.Next) } }
            TransportButton(LocalIcons.Info, "Station details") { onOpen(s) }
        }
    }
}

@Composable
private fun LiveDot(
    live: Boolean,
    connecting: Boolean,
) {
    val pulse = rememberInfiniteTransition(label = "live")
    val a by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(if (connecting) 380 else 900), RepeatMode.Reverse),
        label = "liveAlpha",
    )
    Box(
        Modifier
            .size(8.dp)
            .alpha(if (live || connecting) a else 1f)
            .clip(CircleShape)
            .background(if (live) LiveRed else if (connecting) Mint else Muted),
    )
}

@Composable
private fun TransportButton(
    icon: ImageVector,
    label: String,
    big: Boolean = false,
    tint: Color = Ink,
    onClick: () -> Unit,
) {
    val size = if (big) 52.dp else 42.dp
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .then(if (big) Modifier.background(Mint.copy(alpha = 0.22f)) else Modifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(if (big) 30.dp else 26.dp))
    }
}

/**
 * Eight numbered buttons, like a car radio's, all on screen at once. Tap a filled one to play it (the queue is the
 * presets, so Next/Previous step through them); tap an empty one to save the station playing now;
 * long-press any to save the playing station there or empty it.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun PresetRow(
    store: RadioStore,
    player: RadioPlayer,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val presets by store.presets.collectAsState()
    val playing = rememberPlayingStation(player.handler)
    var editing by remember { mutableStateOf<Int?>(null) }

    fun save(slot: Int) {
        val s = playing
        if (s == null) {
            Toast.makeText(context, "Play a station first, then save it to a preset", Toast.LENGTH_SHORT).show()
        } else {
            store.setPreset(slot, s)
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            Toast.makeText(context, "${s.name} saved to preset ${slot + 1}", Toast.LENGTH_SHORT).show()
        }
    }

    Column {
        Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Presets", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("Hold to save or clear", color = Muted, fontSize = 12.sp)
        }
        Spacer(Modifier.height(8.dp))
        // All eight on screen at once, like a car radio's buttons: four by two on a phone, one
        // line of eight when the screen is wide enough (tablet, or a phone on its side).
        val perLine = if (gridColumnScale() >= 1.8f) RadioStore.PRESET_SLOTS else RadioStore.PRESET_SLOTS / 2
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            (0 until RadioStore.PRESET_SLOTS).chunked(perLine).forEach { line ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    line.forEach { slot ->
                        val station = presets.getOrNull(slot)
                        val on = station != null && playing?.uuid == station.uuid
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(io.github.anshuly315.gunjan.radio.ui.appRounded(16.dp))
                                    .then(if (station == null) Modifier.card(io.github.anshuly315.gunjan.radio.ui.appRounded(16.dp)) else Modifier.border(if (on) 2.dp else 0.dp, if (on) Mint else Color.Transparent, io.github.anshuly315.gunjan.radio.ui.appRounded(16.dp)))
                                    .combinedClickable(
                                        onClick = {
                                            if (station == null) {
                                                save(slot)
                                            } else {
                                                val filled = presets.filterNotNull()
                                                scope.launch { player.play(filled, filled.indexOfFirst { it.uuid == station.uuid }, "Presets") }
                                            }
                                        },
                                        onLongClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            editing = slot
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (station != null) {
                                    StationArt(station, Modifier.fillMaxSize(), 16.dp)
                                    Box(
                                        Modifier.align(Alignment.TopStart).padding(4.dp).size(18.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.6f)),
                                        contentAlignment = Alignment.Center,
                                    ) { Text("${slot + 1}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                                } else {
                                    Text("${slot + 1}", color = Muted, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(station?.name ?: "Empty", color = if (station == null) Muted else Ink, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }

    editing?.let { slot ->
        val current = presets.getOrNull(slot)
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Preset ${slot + 1}") },
            text = {
                Text(
                    when {
                        playing != null && current != null -> "Replace ${current.name} with ${playing.name}?"
                        playing != null -> "Save ${playing.name} here?"
                        current != null -> "${current.name} is saved here. Play a station to replace it."
                        else -> "Play a station first, then save it here."
                    },
                )
            },
            confirmButton = {
                if (playing != null) TextButton(onClick = { save(slot); editing = null }) { Text("Save playing station") }
            },
            dismissButton = {
                Row {
                    if (current != null) TextButton(onClick = { store.setPreset(slot, null); editing = null }) { Text("Clear") }
                    TextButton(onClick = { editing = null }) { Text("Cancel") }
                }
            },
        )
    }
}
