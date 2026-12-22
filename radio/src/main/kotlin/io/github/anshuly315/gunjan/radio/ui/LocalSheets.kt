package io.github.anshuly315.gunjan.radio.ui

import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.anshuly315.gunjan.radio.local.LocalLibrary
import io.github.anshuly315.gunjan.radio.local.LocalSong
import io.github.anshuly315.gunjan.radio.local.albumOrder
import io.github.anshuly315.gunjan.radio.ui.icons.Album
import io.github.anshuly315.gunjan.radio.ui.icons.Delete
import io.github.anshuly315.gunjan.radio.ui.icons.Favorite
import io.github.anshuly315.gunjan.radio.ui.icons.FavoriteBorder
import io.github.anshuly315.gunjan.radio.ui.icons.Folder
import io.github.anshuly315.gunjan.radio.ui.icons.Image
import io.github.anshuly315.gunjan.radio.ui.icons.Info
import io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons
import io.github.anshuly315.gunjan.radio.ui.icons.Person
import io.github.anshuly315.gunjan.radio.ui.icons.PlayArrow
import io.github.anshuly315.gunjan.radio.ui.icons.PlaylistAdd
import io.github.anshuly315.gunjan.radio.ui.icons.PlaylistPlay
import io.github.anshuly315.gunjan.radio.ui.icons.QueueMusic
import io.github.anshuly315.gunjan.radio.ui.icons.Refresh
import io.github.anshuly315.gunjan.radio.ui.icons.Repeat
import io.github.anshuly315.gunjan.radio.ui.icons.RingVolume
import io.github.anshuly315.gunjan.radio.ui.icons.Settings
import io.github.anshuly315.gunjan.radio.ui.icons.Share
import io.github.anshuly315.gunjan.radio.ui.icons.Shuffle
import io.github.anshuly315.gunjan.radio.ui.icons.VisibilityOff

/** What a long-press sheet can do outside itself: play, queue, and move around the Local tab. */
@Immutable
internal class LocalActions(
    val library: LocalLibrary,
    val all: List<LocalSong>,
    val play: (List<LocalSong>, Int, String) -> Unit,
    val playNext: (List<LocalSong>) -> Unit,
    val addToQueue: (List<LocalSong>) -> Unit,
    val playOnRepeat: (List<LocalSong>, String) -> Unit,
    val openAlbum: (Long) -> Unit,
    val openArtist: (String) -> Unit,
    val openFolder: (String) -> Unit,
    val hideFolder: (String) -> Unit,
    val rescanFolder: (String) -> Unit,
    val chooseFolders: () -> Unit,
    /** After a tag edit: track id, and whether the cover changed. */
    val songEdited: suspend (String, Boolean) -> Unit = { _, _ -> },
)

internal val LocalActionsLocal = staticCompositionLocalOf<LocalActions?> { null }

internal val Danger = Color(0xFFFF6B6B)
internal val Heart = Color(0xFFFF8FB1)

/** The last part of a folder path, "Other" for files MediaStore gave no folder. */
/** "1 song", "12 songs". */
internal fun songsLabel(n: Int): String = if (n == 1) "1 song" else "$n songs"

/** "1 album", "3 albums". */
internal fun albumsLabel(n: Int): String = if (n == 1) "1 album" else "$n albums"

internal fun folderName(folder: String) = folder.substringAfterLast('/').ifBlank { "Other" }

/**
 * Poweramp-style long press on a song: a quick row, then play options, go-to jumps and the file's
 * own tools. Every action here works on this one file; nothing runs on its own or in bulk.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SongSheet(
    song: LocalSong,
    queue: List<LocalSong>,
    onDismiss: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onTags: () -> Unit,
    extra: @Composable (() -> Unit) -> Unit = {},
) {
    val actions = LocalActionsLocal.current ?: return
    val context = LocalContext.current
    val deleter = LocalDeleter.current
    val favs by actions.library.favourites.collectAsState()
    val fav = song.id in favs
    val albumSongs = actions.all.filter { it.albumId == song.albumId }.albumOrder()
    fun run(block: () -> Unit) { onDismiss(); block() }
    LocalSheet(onDismiss) {
        SheetHeader({ LocalArt(song, Modifier.size(44.dp), 10.dp) }, song.title, listOf(song.artist, song.album, fmtTime(song.durationMs)).filter { it.isNotBlank() }.joinToString(" · "))
        QuickRow(
            QuickAction(LocalIcons.PlayArrow, "Play next") { run { actions.playNext(listOf(song)); toast(context, "Plays next") } },
            QuickAction(LocalIcons.QueueMusic, "Add to queue") { run { actions.addToQueue(listOf(song)); toast(context, "Added to queue") } },
            QuickAction(LocalIcons.PlaylistAdd, "Playlist") { run(onAddToPlaylist) },
            QuickAction(if (fav) LocalIcons.Favorite else LocalIcons.FavoriteBorder, if (fav) "Liked" else "Like", tint = if (fav) Heart else Ink) {
                actions.library.toggleFavourite(song.id)
            },
        )
        extra(onDismiss)
        SectionLabel("Go to")
        TileRow {
            GoTile(LocalIcons.Album, "Album", song.album.ifBlank { "Unknown" }) { run { actions.openAlbum(song.albumId) } }
            GoTile(LocalIcons.Person, "Artist", song.artist) { run { actions.openArtist(song.artist) } }
            GoTile(LocalIcons.Folder, "Folder", folderName(song.folder)) { run { actions.openFolder(song.folder) } }
        }
        SectionLabel("Song")
        TileRow {
            SheetTile(LocalIcons.Shuffle, "Shuffle from here") {
                run {
                    val rest = (queue.ifEmpty { albumSongs }).filterNot { it.id == song.id }.shuffled()
                    actions.play(listOf(song) + rest, 0, "Shuffle")
                }
            }
            if (albumSongs.size > 1) {
                SheetTile(LocalIcons.Repeat, "Play album on repeat") {
                    run { actions.playOnRepeat(albumSongs, song.album.ifBlank { "Album" }) }
                }
            }
            // One tile: "Info / Tags" and "Album art" both opened this same editor.
            SheetTile(LocalIcons.Image, "Edit tags & artwork") { run(onTags) }
        }
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PillAction(LocalIcons.Share, "Share", Modifier.weight(1f)) { run { shareSong(context, song) } }
            PillAction(LocalIcons.RingVolume, "Ringtone", Modifier.weight(1f)) { run { setRingtone(context, song) } }
            PillAction(LocalIcons.Delete, "Delete", Modifier.weight(1f), Danger) {
                run { deleter(listOf(song), "\"${song.title}\"") }
            }
        }
    }
}

/** Long press on an album, artist or folder: the whole group at once. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GroupSheet(
    title: String,
    subtitle: String,
    songs: List<LocalSong>,
    onDismiss: () -> Unit,
    onAddToPlaylist: () -> Unit,
    folder: String? = null,
    artist: String? = null,
) {
    val actions = LocalActionsLocal.current ?: return
    val context = LocalContext.current
    val deleter = LocalDeleter.current
    fun run(block: () -> Unit) { onDismiss(); block() }
    LocalSheet(onDismiss) {
        SheetHeader({ if (songs.isNotEmpty()) LocalArt(songs.first(), Modifier.size(52.dp), 10.dp) }, title, subtitle)
        QuickRow(
            QuickAction(LocalIcons.PlayArrow, "Play") { run { actions.play(songs, 0, title) } },
            QuickAction(LocalIcons.Shuffle, "Shuffle") { run { actions.play(songs.shuffled(), 0, title) } },
            QuickAction(LocalIcons.QueueMusic, "Add to queue") { run { actions.addToQueue(songs); toast(context, "Added ${songsLabel(songs.size)} to queue") } },
            QuickAction(LocalIcons.PlaylistAdd, "Playlist") { run(onAddToPlaylist) },
        )
        SheetRow(LocalIcons.PlaylistPlay, "Play next") { run { actions.playNext(songs); toast(context, "${songsLabel(songs.size)} play next") } }
        if (artist != null) SheetRow(LocalIcons.Person, "Go to artist", artist) { run { actions.openArtist(artist) } }
        if (folder != null) {
            HorizontalDivider(Modifier.padding(vertical = 6.dp), color = Ink.copy(alpha = 0.08f))
            SheetRow(LocalIcons.VisibilityOff, "Hide this folder from Local", color = Danger) {
                run { actions.hideFolder(folder); toast(context, "${folderName(folder)} is hidden. Bring it back from Folders.") }
            }
            SheetRow(LocalIcons.Refresh, "Rescan folder") { run { actions.rescanFolder(folder) } }
            SheetRow(LocalIcons.Settings, "Choose which folders Local shows…") { run(actions.chooseFolders) }
        } else {
            SheetRow(LocalIcons.Delete, "Delete from device", color = Danger) {
                run { deleter(songs, "All ${songsLabel(songs.size)} in \"$title\"") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LocalSheet(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Surface,
        contentColor = Ink,
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 12.dp)) { content() }
    }
}

@Composable
internal fun SheetHeader(art: @Composable () -> Unit, title: String, subtitle: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        art()
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

internal class QuickAction(val icon: ImageVector, val label: String, val tint: Color? = null, val onClick: () -> Unit)

@Composable
internal fun QuickRow(vararg items: QuickAction) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        items.forEach { a ->
            Column(
                Modifier.weight(1f).clip(io.github.anshuly315.gunjan.radio.ui.appRounded(14.dp)).clickable(onClick = a.onClick).padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.size(42.dp).clip(CircleShape).background(Wash), Alignment.Center) {
                    Icon(a.icon, null, tint = a.tint ?: Ink, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.height(4.dp))
                Text(a.label, color = Ink, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
    HorizontalDivider(color = Ink.copy(alpha = 0.08f))
}

@Composable
internal fun SectionLabel(text: String) {
    Text(text.uppercase(), color = Muted, fontSize = 11.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(start = 20.dp, top = 9.dp, bottom = 2.dp))
}

/** The player's tools as tiles, three to a line. */
@Composable
internal fun PlayerTiles(rows: List<LocalSheetRow>, onRow: (LocalSheetRow) -> Unit) {
    rows.chunked(if (rows.size == 4) 2 else 3).forEach { line ->
        TileRow { line.forEach { row -> SheetTile(row.icon, row.text) { onRow(row) } } }
    }
}

/** One line of tiles, all as tall as the tallest: a large text size grows the line, never cuts it. */
@Composable
private fun TileRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(horizontal = 16.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        content = content,
    )
}

/** A tool: icon over a short label. */
@Composable
private fun RowScope.SheetTile(icon: ImageVector, text: String, onClick: () -> Unit) {
    Column(
        Modifier.weight(1f).fillMaxHeight().heightIn(min = 56.dp).clip(appRounded(14.dp)).background(Wash).clickable(onClick = onClick).padding(horizontal = 4.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, null, tint = Ink, modifier = Modifier.size(19.dp))
        Spacer(Modifier.height(3.dp))
        Text(
            text,
            color = Ink,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

/** A place to go: what it is, and its name under it. */
@Composable
private fun RowScope.GoTile(icon: ImageVector, kind: String, name: String, onClick: () -> Unit) {
    Row(
        Modifier.weight(1f).fillMaxHeight().heightIn(min = 48.dp).clip(appRounded(14.dp)).background(Wash).clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = Muted, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(kind, color = Ink, fontSize = 12.sp, lineHeight = 15.sp, maxLines = 1)
            Text(name, color = Muted, fontSize = 11.sp, lineHeight = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** One row of a long-press sheet: icon, label, and an optional hint on the right. */
@Composable
internal fun SheetRow(icon: ImageVector, text: String, hint: String? = null, color: Color = Ink, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = if (color == Ink) Muted else color, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(18.dp))
        Text(text, color = color, fontSize = 15.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (!hint.isNullOrBlank()) {
            Spacer(Modifier.width(12.dp))
            Text(hint, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.8f, fill = false))
        }
    }
}

@Composable
private fun PillAction(icon: ImageVector, label: String, modifier: Modifier, color: Color = Ink, onClick: () -> Unit) {
    Row(
        modifier.clip(RoundedCornerShape(50)).background(Wash).clickable(onClick = onClick).padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = color, fontSize = 13.sp, maxLines = 1)
    }
}

internal fun fmtTime(ms: Long): String {
    val s = ms / 1000
    return if (s >= 3600) "%d:%02d:%02d".format(s / 3600, s / 60 % 60, s % 60) else "%d:%02d".format(s / 60, s % 60)
}

internal fun toast(context: Context, msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

/** Hands the file itself to another app (messaging, Drive, Bluetooth…). */
internal fun shareSong(context: Context, song: LocalSong) {
    val send =
        Intent(Intent.ACTION_SEND)
            .setType(song.mime.ifBlank { "audio/*" })
            .putExtra(Intent.EXTRA_STREAM, Uri.parse(song.uri))
            .putExtra(Intent.EXTRA_TITLE, song.title)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    runCatching {
        context.startActivity(Intent.createChooser(send, "Share \"${song.title}\"").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.onFailure { toast(context, "No app can share this file") }
}

/**
 * Makes the song the phone's ringtone. Android lets an app do that only after the user allows it
 * to modify system settings, so the first try opens that page instead.
 */
internal fun setRingtone(context: Context, song: LocalSong) {
    if (!android.provider.Settings.System.canWrite(context)) {
        toast(context, "Allow \"Modify system settings\", then choose Ringtone again")
        runCatching {
            context.startActivity(
                Intent(android.provider.Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:" + context.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
        return
    }
    runCatching { RingtoneManager.setActualDefaultRingtoneUri(context, RingtoneManager.TYPE_RINGTONE, Uri.parse(song.uri)) }
        .onSuccess { toast(context, "\"${song.title}\" is your ringtone") }
        .onFailure { toast(context, "Couldn't set the ringtone") }
}
