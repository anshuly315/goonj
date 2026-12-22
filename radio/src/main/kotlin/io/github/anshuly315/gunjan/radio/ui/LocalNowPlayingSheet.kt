package io.github.anshuly315.gunjan.radio.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import io.github.anshuly315.gunjan.radio.local.LocalLibrary
import io.github.anshuly315.gunjan.radio.local.LocalMusic
import io.github.anshuly315.gunjan.radio.local.LocalPlayer
import io.github.anshuly315.gunjan.radio.local.LocalSong
import io.github.anshuly315.gunjan.radio.local.albumOrder
import io.github.anshuly315.gunjan.radio.local.splitArtists
import io.github.anshuly315.gunjan.radio.ui.icons.Album
import io.github.anshuly315.gunjan.radio.ui.icons.Delete
import io.github.anshuly315.gunjan.radio.ui.icons.Favorite
import io.github.anshuly315.gunjan.radio.ui.icons.FavoriteBorder
import io.github.anshuly315.gunjan.radio.ui.icons.Folder
import io.github.anshuly315.gunjan.radio.ui.icons.Image
import io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons
import io.github.anshuly315.gunjan.radio.ui.icons.Person
import io.github.anshuly315.gunjan.radio.ui.icons.PlaylistAdd
import io.github.anshuly315.gunjan.radio.ui.icons.PlaylistPlay
import io.github.anshuly315.gunjan.radio.ui.icons.QueueMusic
import io.github.anshuly315.gunjan.radio.ui.icons.RingVolume
import io.github.anshuly315.gunjan.radio.ui.icons.Share
import io.github.anshuly315.gunjan.radio.ui.icons.Shuffle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/** Where a "Go to" from outside the Local tab wants the Local tab to open. */
sealed interface LocalNavTarget {
    data class Album(val id: Long) : LocalNavTarget

    data class Artist(val name: String) : LocalNavTarget

    data class Folder(val path: String) : LocalNavTarget

    /** The Folders page (every folder). */
    data object Folders : LocalNavTarget
}

/**
 * A page the Local tab should open the next time it shows. The Now Playing menu sets it and then
 * switches to the Local tab, which opens the page and clears the request.
 */
object LocalNav {
    val request = MutableStateFlow<LocalNavTarget?>(null)
}

/** A row the player adds to the local song sheet (sleep timer, speed and pitch…). */
class LocalSheetRow(
    val icon: ImageVector,
    val text: String,
    val hint: String? = null,
    val onClick: () -> Unit,
)

/**
 * The Now Playing ⋯ menu for a phone file: what a long press on a song in the
 * Local tab offers, plus the player's own rows, drawn by [menu]. [onMissing] is called when the file is no longer
 * on the phone (deleted, or its folder hidden), so the caller can show its generic menu instead.
 */
@Composable
fun LocalNowPlayingSheet(
    trackId: String,
    handler: MediaPlayerHandler,
    onDismiss: () -> Unit,
    onGoToLocal: () -> Unit,
    onMissing: () -> Unit,
    playerRows: List<LocalSheetRow> = emptyList(),
    /** Draws the menu; its second argument closes it. */
    menu: @Composable (SourceMenu, () -> Unit) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val player = remember(handler) { LocalPlayer(context, handler) }
    val library = remember { LocalLibrary.get(context) }
    val playlists by library.playlists.collectAsState()
    var all by remember { mutableStateOf<List<LocalSong>?>(null) }
    LaunchedEffect(trackId) {
        val scanned = LocalMusic.scan(context)
        all = scanned
        if (scanned.none { it.trackId == trackId }) onMissing()
    }
    val songs = all ?: return
    val song = songs.firstOrNull { it.trackId == trackId } ?: return
    var adding by remember { mutableStateOf(false) }
    var tags by remember { mutableStateOf(false) }
    var sheetOpen by remember { mutableStateOf(true) }
    // The sheet closes itself before running a row; the dialogs a row opens outlive it.
    var deleting by remember { mutableStateOf(false) }
    LaunchedEffect(sheetOpen, adding, tags, deleting) { if (!sheetOpen && !adding && !tags && !deleting) onDismiss() }
    fun goTo(target: LocalNavTarget) {
        LocalNav.request.value = target
        onGoToLocal()
    }
    val actions =
        remember(songs, library, player) {
            LocalActions(
                library = library,
                all = songs,
                play = { list, i, name -> scope.launch { player.play(list, i, name) } },
                playNext = { list -> scope.launch { player.playNext(list) } },
                addToQueue = { list -> scope.launch { player.addToQueue(list) } },
                playOnRepeat = { list, name -> scope.launch { player.playOnRepeat(list, name) } },
                openAlbum = { goTo(LocalNavTarget.Album(it)) },
                openArtist = { goTo(LocalNavTarget.Artist(splitArtists(it).first())) },
                openFolder = { goTo(LocalNavTarget.Folder(it)) },
                hideFolder = {},
                rescanFolder = {},
                chooseFolders = {},
            )
        }
    ProvideLocalDeleter(library, { ids -> player.removeFromQueue(ids) }, onActive = { deleting = it }) {
        CompositionLocalProvider(LocalActionsLocal provides actions) {
            if (adding) AddToPlaylistDialog(listOf(song.id), library, playlists) { adding = false }
            if (tags) LocalTagEditorDialog(song.trackId, onSaved = { player.refresh(song.trackId, it) }) { tags = false }
            if (sheetOpen) {
                val deleter = LocalDeleter.current
                val favs by library.favourites.collectAsState()
                val fav = song.id in favs
                val album = remember(songs, song) { songs.filter { it.albumId == song.albumId }.albumOrder() }
                menu(
                    SourceMenu(
                        art = { LocalArt(song, it, 0.dp) },
                        title = song.title,
                        subtitle = song.artist,
                        detail = listOf(fmtTime(song.durationMs), song.formatLabel).filter { it.isNotBlank() }.joinToString(" · "),
                        groups =
                            listOf(
                                listOf(
                                    SourceMenuItem(LocalIcons.PlaylistPlay, "Play next") { actions.playNext(listOf(song)); toast(context, "Plays next") },
                                    SourceMenuItem(LocalIcons.QueueMusic, "Add to queue") { actions.addToQueue(listOf(song)); toast(context, "Added to queue") },
                                    SourceMenuItem(LocalIcons.PlaylistAdd, "Playlist") { adding = true },
                                    SourceMenuItem(
                                        if (fav) LocalIcons.Favorite else LocalIcons.FavoriteBorder,
                                        if (fav) "Liked" else "Like",
                                        tint = if (fav) Heart else null,
                                        keepsOpen = true,
                                    ) { library.toggleFavourite(song.id) },
                                ),
                                listOf(
                                    SourceMenuItem(LocalIcons.Album, "Album") { actions.openAlbum(song.albumId) },
                                    SourceMenuItem(LocalIcons.Person, "Artist") { actions.openArtist(song.artist) },
                                    SourceMenuItem(LocalIcons.Folder, "Folder") { actions.openFolder(song.folder) },
                                    SourceMenuItem(LocalIcons.Shuffle, "Shuffle album") {
                                        actions.play(listOf(song) + album.filterNot { it.id == song.id }.shuffled(), 0, "Shuffle")
                                    },
                                ),
                                playerRows.map { row -> SourceMenuItem(row.icon, row.text, onClick = row.onClick) },
                                listOf(
                                    SourceMenuItem(LocalIcons.Image, "Tags & cover") { tags = true },
                                    SourceMenuItem(LocalIcons.Share, "Share") { shareSong(context, song) },
                                    SourceMenuItem(LocalIcons.RingVolume, "Ringtone") { setRingtone(context, song) },
                                    SourceMenuItem(LocalIcons.Delete, "Delete", tint = Danger) {
                                        deleting = true
                                        deleter(listOf(song), "\"${song.title}\"")
                                    },
                                ),
                            ),
                    ),
                ) { sheetOpen = false }
            }
        }
    }
}
