package io.github.anshuly315.gunjan.ui.screen.radio

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import io.github.anshuly315.gunjan.ui.component.SettingGroup
import io.github.anshuly315.gunjan.ui.component.SettingItem
import io.github.anshuly315.gunjan.ui.component.SettingsScope
import io.github.anshuly315.gunjan.radio.data.RadioStore
import io.github.anshuly315.gunjan.radio.local.PlayStats

@Composable
actual fun RadioLocalSettingsGroup() {
    val context = LocalContext.current
    val store = remember { RadioStore(context) }
    val favourites by store.favourites.collectAsState()
    val history by store.history.collectAsState()
    val hidden by store.hidden.collectAsState()
    var nowPlaying by remember { mutableStateOf(store.showNowPlaying) }
    var mixes by remember { mutableStateOf(store.showSmartMixes) }
    var hiddenFolders by remember { mutableStateOf(io.github.anshuly315.gunjan.radio.local.LocalFolders.excluded(context)) }
    fun toast(m: String) = Toast.makeText(context, m, Toast.LENGTH_SHORT).show()

    SettingGroup(
        title = "Local music",
        scope = SettingsScope.Local,
        footer = { androidx.compose.material3.Text("To fix one song's tags or cover, open it in the player, tap the three dots and choose Edit tags & artwork.") },
    ) {
        SettingItem(
            title = "Smart mixes",
            subtitle = "Show mixes such as recently added, most played and forgotten favourites above your songs",
            switch = mixes to { mixes = it; store.showSmartMixes = it },
        )
        val vybe = remember { io.github.anshuly315.gunjan.radio.vybe.VybeEngine.get(context) }
        val vybeStatus by vybe.status.collectAsState()
        SettingItem(
            title = "VYBE model",
            subtitle = if (vybe.isInstalled()) "Installed (about 184 MB). Tap to delete it and free the space." else "Not downloaded. Open VYBE in the Local tab to set it up.",
            isEnable = vybe.isInstalled() || vybeStatus is io.github.anshuly315.gunjan.radio.vybe.VybeStatus.Downloading,
            onClick = { vybe.deleteModel(); toast("VYBE model deleted") },
        )
        SettingItem(
            title = "Music folders",
            subtitle =
                if (hiddenFolders.isEmpty()) {
                    "Every folder is shown. Choose folders from the Local tab's Folders button."
                } else {
                    "${hiddenFolders.size} folder${if (hiddenFolders.size == 1) "" else "s"} hidden. Tap to show every folder again."
                },
            isEnable = hiddenFolders.isNotEmpty(),
            onClick = {
                io.github.anshuly315.gunjan.radio.local.LocalFolders.setExcluded(context, emptySet())
                hiddenFolders = emptySet()
                toast("All music folders shown")
            },
        )
        AlbumCoversItem()
        SettingItem(
            title = "Reset play counts",
            subtitle = "Clear the counts behind Most played, Recently played and the smart mixes",
            onClick = { PlayStats(context).clear(); toast("Play counts reset") },
        )
    }
    SettingGroup(
        title = "Radio",
        scope = SettingsScope.Radio,
        footer = { androidx.compose.material3.Text("Pinch any list to change how it looks. Stations are kept out of your listening history, Most played and Last.fm.") },
    ) {
        SettingItem(
            title = "Show what's playing",
            subtitle = "Show the song a station says is on air, read from the stream's own title tag",
            switch = nowPlaying to { nowPlaying = it; store.showNowPlaying = it },
        )
        SettingItem(
            title = "Clear radio history",
            subtitle = "${history.size} recently played stations",
            isEnable = history.isNotEmpty(),
            onClick = { store.clearHistory(); toast("Radio history cleared") },
        )
        SettingItem(
            title = "Show hidden stations again",
            subtitle = "${hidden.size} hidden stations · ${favourites.size} favourites kept",
            isEnable = hidden.isNotEmpty(),
            onClick = { store.unhideAll(); toast("Hidden stations restored") },
        )
        SettingItem(
            title = "Reset list layouts",
            subtitle = "Stations, songs, albums, artists and playlists back to their default views",
            onClick = { store.resetLayouts(); toast("Layouts reset. Reopen the tab to see it.") },
        )
    }
}

/**
 * Albums with no cover: how many, and a tap to look them up online. Nothing is sent until tapped,
 * and only album and artist names go out. Covers found are kept in the app; files are not changed.
 */
@Composable
private fun AlbumCoversItem() {
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var missing by remember { mutableStateOf<List<io.github.anshuly315.gunjan.radio.local.LocalArtwork.Missing>?>(null) }
    var progress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var foundOnline by remember { mutableStateOf(io.github.anshuly315.gunjan.radio.local.LocalArtwork.foundCount) }
    var checkTick by remember { mutableStateOf(0) }
    androidx.compose.runtime.LaunchedEffect(checkTick) {
        missing = null
        val songs = runCatching { io.github.anshuly315.gunjan.radio.local.LocalMusic.scan(context) }.getOrDefault(emptyList())
        missing = io.github.anshuly315.gunjan.radio.local.LocalArtwork.findMissing(context, songs)
        foundOnline = io.github.anshuly315.gunjan.radio.local.LocalArtwork.foundCount
    }
    val m = missing
    val p = progress
    SettingItem(
        title = "Album covers",
        subtitle =
            when {
                p != null -> "Looking up ${p.first + 1} of ${p.second}…"
                m == null -> "Checking your albums…"
                m.isEmpty() -> "Every album has a cover"
                else -> {
                    val songs = m.sumOf { it.songs }
                    "${m.size} album${if (m.size == 1) "" else "s"} ($songs song${if (songs == 1) "" else "s"}) have no cover. Tap to look them up on MusicBrainz and iTunes; only album and artist names are sent."
                }
            },
        isEnable = p == null && !m.isNullOrEmpty(),
        onClick = {
            val list = m ?: return@SettingItem
            scope.launch {
                val r = io.github.anshuly315.gunjan.radio.local.LocalArtwork.lookUp(context, list) { done, total -> progress = done to total }
                progress = null
                val message =
                    when {
                        r.found > 0 && r.unanswered > 0 -> "Found ${r.found} cover${if (r.found == 1) "" else "s"}. ${r.unanswered} could not be checked; try again later for those."
                        r.found > 0 -> "Found ${r.found} cover${if (r.found == 1) "" else "s"}"
                        r.unanswered > 0 -> "The cover services are busy or out of reach. Try again in a few minutes."
                        else -> "No covers found for these albums"
                    }
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                checkTick++
            }
        },
    )
    if (foundOnline > 0) {
        SettingItem(
            title = "Covers found online",
            subtitle = "$foundOnline album${if (foundOnline == 1) " uses" else "s use"} a cover found online. Tap to remove them.",
            onClick = {
                io.github.anshuly315.gunjan.radio.local.LocalArtwork.clear(context)
                foundOnline = 0
                Toast.makeText(context, "Online covers removed", Toast.LENGTH_SHORT).show()
                checkTick++
            },
        )
    }
}
