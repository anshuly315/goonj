package io.github.anshuly315.gunjan.radio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.anshuly315.gunjan.radio.data.CustomStreams
import io.github.anshuly315.gunjan.radio.data.GenreFilter
import io.github.anshuly315.gunjan.radio.data.MinBitrate
import io.github.anshuly315.gunjan.radio.data.Reliability
import io.github.anshuly315.gunjan.radio.data.RadioStation
import io.github.anshuly315.gunjan.radio.data.StationFilter
import io.github.anshuly315.gunjan.radio.data.StreamFormat

/**
 * Quality, format and genre choices for a station list, with how many of [total] stations they
 * leave. [genres] are the list's own commonest genres; the genre menu is hidden when there are none.
 */
@Composable
internal fun StationFilterRow(
    filter: StationFilter,
    shown: Int,
    total: Int,
    onChange: (StationFilter) -> Unit,
    genres: List<Pair<String, Int>> = emptyList(),
    genreFilter: GenreFilter = GenreFilter(),
    onGenres: (GenreFilter) -> Unit = {},
) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilterChoice(filter.minBitrate.label, filter.minBitrate != MinBitrate.Any, MinBitrate.values().toList(), { it.label }, filter.minBitrate) {
            onChange(filter.copy(minBitrate = it))
        }
        FilterChoice(filter.format.label, filter.format != StreamFormat.Any, StreamFormat.values().toList(), { it.label }, filter.format) {
            onChange(filter.copy(format = it))
        }
        FilterChoice(filter.reliability.label, filter.reliability != Reliability.Any, Reliability.values().toList(), { it.label }, filter.reliability) {
            onChange(filter.copy(reliability = it))
        }
        if (genres.isNotEmpty() || genreFilter.isActive) GenreChoice(genres, genreFilter, onGenres)
        if (filter.isActive || genreFilter.isActive) {
            Text("$shown of $total", color = Muted, fontSize = 13.sp)
            Text(
                "Clear",
                color = Mint,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onChange(StationFilter()); onGenres(GenreFilter()) }.padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun <T> FilterChoice(
    label: String,
    active: Boolean,
    options: List<T>,
    name: (T) -> String,
    current: T,
    onPick: (T) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        Box(
            Modifier.clip(RoundedCornerShape(50))
                .then(if (active) Modifier.background(Mint) else Modifier.background(Wash))
                .clickable { open = true }
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Text("$label ▾", color = if (active) OnMint else Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
        JellyMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { o ->
                DropdownMenuItem(
                    text = { Text(if (o == current) "✓ ${name(o)}" else name(o)) },
                    onClick = { onPick(o); open = false },
                )
            }
        }
    }
}

private fun genreLabel(tag: String): String = tag.split(' ').joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }

/**
 * Several genres at once: the menu stays open while genres are ticked, and "Any" / "All" decides
 * whether a station needs one of them or every one.
 */
@Composable
private fun GenreChoice(
    genres: List<Pair<String, Int>>,
    filter: GenreFilter,
    onChange: (GenreFilter) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val picked = filter.picked.sorted()
    val label =
        when (picked.size) {
            0 -> "Genre"
            1 -> genreLabel(picked[0])
            else -> genreLabel(picked[0]) + " +" + (picked.size - 1)
        }
    // Ticked genres stay listed even when the list's own top genres no longer include them.
    val options = genres.map { it.first } + picked.filter { p -> genres.none { it.first == p } }
    val counts = genres.toMap()
    Box {
        Box(
            Modifier.clip(RoundedCornerShape(50))
                .then(if (filter.isActive) Modifier.background(Mint) else Modifier.background(Wash))
                .clickable { open = true }
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Text("$label ▾", color = if (filter.isActive) OnMint else Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
        JellyMenu(expanded = open, onDismissRequest = { open = false }) {
            if (picked.size > 1) {
                DropdownMenuItem(text = { Text(if (!filter.all) "✓ Any of these" else "Any of these") }, onClick = { onChange(filter.copy(all = false)) })
                DropdownMenuItem(text = { Text(if (filter.all) "✓ All of these" else "All of these") }, onClick = { onChange(filter.copy(all = true)) })
            }
            options.forEach { g ->
                val n = counts[g]
                DropdownMenuItem(
                    text = { Text((if (g in filter.picked) "✓ " else "") + genreLabel(g) + (n?.let { "  ($it)" } ?: "")) },
                    onClick = { onChange(filter.toggle(g)) },
                )
            }
        }
    }
}

/**
 * Asks for a stream link and a name. [onAdd] gets the station; the link is checked here, so a typo
 * is caught before anything is saved. Nothing is fetched: a link that is not a stream shows as a
 * playback error, the same as a broken directory station.
 */
@Composable
internal fun AddStreamDialog(
    onDismiss: () -> Unit,
    onAdd: (RadioStation) -> Unit,
) {
    var url by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var tried by remember { mutableStateOf(false) }
    val station = CustomStreams.station(url, name)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add a stream") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Paste the link of an internet radio stream (http or https). It is saved to your favourites.", fontSize = 14.sp)
                OutlinedTextField(
                    url,
                    { url = it },
                    label = { Text("Stream link") },
                    singleLine = true,
                    isError = tried && station == null,
                    supportingText = if (tried && station == null) ({ Text("That isn't a http or https link.") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(name, { name = it }, label = { Text("Name (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                tried = true
                station?.let(onAdd)
            }) { Text("Add and play") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
