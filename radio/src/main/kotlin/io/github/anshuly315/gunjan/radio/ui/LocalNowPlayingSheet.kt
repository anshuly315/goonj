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
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import io.github.anshuly315.gunjan.radio.local.LocalLibrary
import io.github.anshuly315.gunjan.radio.local.LocalMusic
import io.github.anshuly315.gunjan.radio.local.LocalPlayer
import io.github.anshuly315.gunjan.radio.local.LocalSong
import io.github.anshuly315.gunjan.radio.local.albumOrder
import io.github.anshuly315.gunjan.radio.local.splitArtists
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
 * The Now Playing ⋯ menu for a phone file: the same Poweramp-style sheet a long press on a song in
 * the Local tab opens, plus the player's own rows. [onMissing] is called when the file is no longer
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
    LaunchedEffect(sheetOpen, adding, tags) { if (!sheetOpen && !adding && !tags) onDismiss() }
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
    ProvideLocalDeleter(library, { ids -> player.removeFromQueue(ids) }) {
        CompositionLocalProvider(LocalActionsLocal provides actions) {
            if (adding) AddToPlaylistDialog(listOf(song.id), library, playlists) { adding = false }
            if (tags) LocalTagEditorDialog(song.trackId, onSaved = { player.refresh(song.trackId, it) }) { tags = false }
            if (sheetOpen) {
                val queue = remember(songs, song) { songs.filter { it.albumId == song.albumId }.albumOrder() }
                SongSheet(
                    song = song,
                    queue = queue,
                    onDismiss = { sheetOpen = false },
                    onAddToPlaylist = { adding = true },
                    onTags = { tags = true },
                    extra = { dismiss ->
                        if (playerRows.isNotEmpty()) {
                            SectionLabel("Player")
                            PlayerTiles(playerRows) { row ->
                                dismiss()
                                row.onClick()
                            }
                        }
                    },
                )
            }
        }
    }
}
