package io.github.anshuly315.gunjan.radio.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.maxrave.domain.data.radio.RadioStreams
import io.github.anshuly315.gunjan.radio.data.RadioNow
import io.github.anshuly315.gunjan.radio.data.RadioRecorder
import io.github.anshuly315.gunjan.radio.data.RadioStation
import io.github.anshuly315.gunjan.radio.data.RadioStore
import io.github.anshuly315.gunjan.radio.data.shortCountry
import io.github.anshuly315.gunjan.radio.ui.icons.Favorite
import io.github.anshuly315.gunjan.radio.ui.icons.FavoriteBorder
import io.github.anshuly315.gunjan.radio.ui.icons.Info
import io.github.anshuly315.gunjan.radio.ui.icons.PlaylistPlay
import io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons
import io.github.anshuly315.gunjan.radio.ui.icons.Share
import io.github.anshuly315.gunjan.radio.ui.icons.VisibilityOff

/**
 * The station the player has on, found by its media id: among the stations it was queued with, or,
 * when the app was restarted with a station still loaded (nothing queued yet), among the listener's
 * own stations — favourites, presets, recently played.
 */
fun stationFor(
    mediaId: String?,
    store: RadioStore? = null,
): RadioStation? {
    if (!RadioStreams.isStation(mediaId)) return null
    fun RadioStation.matches() = RadioStreams.idFor(uuid) == mediaId
    return RadioNow.queue.value.firstOrNull { it.matches() }
        ?: RadioNow.station.value?.takeIf { it.matches() }
        ?: store?.let { st ->
            st.favourites.value.firstOrNull { it.matches() }
                ?: st.presets.value.firstOrNull { it?.matches() == true }
                ?: st.history.value.firstOrNull { it.matches() }
                ?: st.lastStation()?.takeIf { it.matches() }
        }
}

/** A filled dot, for Record (the module ships no record symbol). */
private val RecordDot: ImageVector by lazy {
    ImageVector.Builder("RecordDot", 24.dp, 24.dp, 24f, 24f).path(fill = SolidColor(Color.Black)) {
        moveTo(12f, 5f)
        arcTo(7f, 7f, 0f, true, true, 11.99f, 5f)
        close()
    }.build()
}

/** A filled square, for Stop recording. */
private val StopSquare: ImageVector by lazy {
    ImageVector.Builder("StopSquare", 24.dp, 24.dp, 24f, 24f).path(fill = SolidColor(Color.Black)) {
        moveTo(6f, 6f); lineTo(18f, 6f); lineTo(18f, 18f); lineTo(6f, 18f); close()
    }.build()
}

/**
 * The Now Playing ⋯ menu for a live station: what can be done with a station (keep it, record it,
 * put it on a preset, share it, open its website, hide it) plus the player's own rows (sleep timer).
 * Song actions (playlists, downloads, lyrics, YouTube) are not offered: a stream has none of them.
 */
@Composable
fun StationNowPlayingSheet(
    mediaId: String,
    onDismiss: () -> Unit,
    playerRows: List<LocalSheetRow> = emptyList(),
    /** Draws the menu; its second argument closes it. */
    menu: @Composable (SourceMenu, () -> Unit) -> Unit,
) {
    val context = LocalContext.current
    val store = remember { RadioStore(context) }
    val station = stationFor(mediaId, store)
    if (station == null) {
        onDismiss()
        return
    }
    val favs by store.favourites.collectAsState()
    val presets by store.presets.collectAsState()
    val recording by RadioRecorder.current.collectAsState()
    val fav = favs.any { it.uuid == station.uuid }
    val recordingThis = recording?.stationUuid == station.uuid
    val presetSlot = presets.indexOfFirst { it?.uuid == station.uuid }
    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    menu(
        SourceMenu(
            art = { StationArt(station, it, 0.dp) },
            title = station.name,
            subtitle = shortCountry(station.country),
            detail = listOf("Live", io.github.anshuly315.gunjan.radio.data.StreamChoices.qualityOf(station)).filter { it.isNotBlank() }.joinToString(" · "),
            groups =
                listOf(
                    listOf(
                        SourceMenuItem(
                            if (fav) LocalIcons.Favorite else LocalIcons.FavoriteBorder,
                            if (fav) "Saved" else "Favourite",
                            tint = if (fav) Heart else null,
                            keepsOpen = true,
                        ) { store.toggleFavourite(station) },
                        SourceMenuItem(if (recordingThis) StopSquare else RecordDot, if (recordingThis) "Stop recording" else "Record", tint = Danger) {
                            if (recordingThis) {
                                RadioRecorder.stop()
                            } else if (recording != null) {
                                toast("Already recording ${recording?.stationName}")
                            } else {
                                RadioRecorder.start(context, station)
                                if (RadioRecorder.current.value != null) toast("Recording ${station.name}")
                            }
                        },
                        SourceMenuItem(LocalIcons.PlaylistPlay, if (presetSlot >= 0) "On preset ${presetSlot + 1}" else "Save to preset") {
                            if (presetSlot >= 0) {
                                toast("Already preset ${presetSlot + 1}")
                            } else {
                                val free = presets.indexOfFirst { it == null }
                                if (free < 0) {
                                    toast("All presets are full. Hold one on the Radio page to replace it.")
                                } else {
                                    store.setPreset(free, station)
                                    toast("Saved to preset ${free + 1}")
                                }
                            }
                        },
                        SourceMenuItem(LocalIcons.Share, "Share") { shareStation(context, station) },
                    ),
                    playerRows.map { row -> SourceMenuItem(row.icon, row.text, onClick = row.onClick) },
                    listOfNotNull(
                        SourceMenuItem(LocalIcons.Info, "Website") {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(station.homepage)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            }
                        }.takeIf { station.homepage.isNotBlank() },
                        SourceMenuItem(LocalIcons.VisibilityOff, "Hide station") {
                            store.hide(station.uuid)
                            toast("${station.name} won't show in lists")
                        },
                    ),
                ),
        ),
        onDismiss,
    )
}
