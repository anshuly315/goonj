package io.github.anshuly315.gunjan.radio.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.anshuly315.gunjan.radio.local.LocalArtist
import io.github.anshuly315.gunjan.radio.local.LocalSong
import io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons
import io.github.anshuly315.gunjan.radio.ui.icons.PlayArrow
import io.github.anshuly315.gunjan.radio.ui.icons.Shuffle

/*
 * My Music's home in the same language as Radio's: a large title over a one-line summary of the
 * library, a glass card for the last song played, round artist portraits, a ranked Most played
 * card and accent Play all / Shuffle buttons. Everything here reads the phone's own files and the
 * local play counts; nothing is fetched.
 */

/** "1,284 songs · 96 albums · 3 days of music". */
internal fun librarySummary(songs: List<LocalSong>, albums: Int): String {
    val totalMin = songs.sumOf { it.durationMs } / 60_000
    val length =
        when {
            totalMin >= 2 * 24 * 60 -> "${totalMin / (24 * 60)} days of music"
            totalMin >= 120 -> "${totalMin / 60} hours of music"
            else -> "$totalMin min of music"
        }
    return listOf(
        "%,d song%s".format(songs.size, if (songs.size == 1) "" else "s"),
        length,
    ).joinToString(" · ")
}

@Composable
internal fun MyMusicTitle(summary: String, trailing: @Composable () -> Unit) {
    // The same banner as Radio's, in My Music's gold.
    Box(Modifier.padding(top = 4.dp, bottom = 16.dp)) { TabBanner("My Music", summary, trailing) }
}

/** The song played last, ready to start again: the first thing on the page, like Radio's now-playing card. */
@Composable
internal fun LastPlayedCard(song: LocalSong, onPlay: () -> Unit, onShuffleAll: () -> Unit) {
    val shape = io.github.anshuly315.gunjan.radio.ui.appRounded(28.dp)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp).card(shape).clip(shape).clickable(onClick = onPlay).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LocalArt(song, Modifier.size(72.dp), 18.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text("JUMP BACK IN", color = Mint, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(song.title, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                listOf(song.artist, song.album).filter { it.isNotBlank() && !it.startsWith("<") }.joinToString(" · "),
                color = Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(10.dp))
        GlassCircleButton("Shuffle all", size = 44.dp, onClick = onShuffleAll) {
            Icon(LocalIcons.Shuffle, null, tint = Ink, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        AccentPlayButton(playing = false, size = 52.dp, onClick = onPlay)
    }
}

/** Round artist portraits (their first song's artwork), the most-heard first. */
@Composable
internal fun ArtistCircles(artists: List<LocalArtist>, onOpen: (LocalArtist) -> Unit) {
    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        items(artists, key = { it.name }) { a ->
            Column(
                Modifier.width(88.dp).clip(io.github.anshuly315.gunjan.radio.ui.appRounded(16.dp)).clickable { onOpen(a) }.semantics { contentDescription = a.name },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                LocalArt(a.songs.first(), Modifier.size(84.dp).border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape), 42.dp)
                Spacer(Modifier.height(8.dp))
                Text(a.name, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                Text(if (a.songs.size == 1) "1 song" else "${a.songs.size} songs", color = Muted, fontSize = 11.sp, maxLines = 1)
            }
        }
    }
}

/** The five songs played most on this phone, ranked, in one glass card. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MostPlayedCard(songs: List<Pair<LocalSong, Int>>, onPlay: (Int) -> Unit, onLong: (LocalSong) -> Unit = {}) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).card(io.github.anshuly315.gunjan.radio.ui.appRounded(24.dp)).padding(vertical = 6.dp)) {
        songs.forEachIndexed { i, (s, plays) ->
            Row(
                Modifier.fillMaxWidth().combinedClickable(onClick = { onPlay(i) }, onLongClick = { onLong(s) }).padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("${i + 1}", color = Mint, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.width(24.dp))
                LocalArt(s, Modifier.size(46.dp), 12.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(s.title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${s.artist} · $plays plays", color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(LocalIcons.PlayArrow, "Play ${s.title}", tint = Ink, modifier = Modifier.size(24.dp))
            }
        }
    }
}

/** Play all in the accent with its glow, Shuffle in glass beside it. */
@Composable
internal fun PlayShuffleButtons(onPlay: () -> Unit, onShuffle: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        val shape = RoundedCornerShape(50)
        Row(
            Modifier.weight(1f).height(48.dp).shadow(14.dp, shape, ambientColor = Mint, spotColor = Mint).clip(shape).background(Mint).clickable(onClick = onPlay),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(LocalIcons.PlayArrow, null, tint = OnMint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(6.dp))
            Text("Play all", color = OnMint, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        Row(
            Modifier.weight(1f).height(48.dp).card(shape).clip(shape).clickable(onClick = onShuffle),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(LocalIcons.Shuffle, null, tint = Ink, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text("Shuffle", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun Gap(h: Int = 24) = Spacer(Modifier.height(h.dp))
