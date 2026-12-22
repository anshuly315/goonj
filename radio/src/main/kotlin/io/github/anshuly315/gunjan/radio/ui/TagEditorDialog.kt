package io.github.anshuly315.gunjan.radio.ui

import android.app.Activity
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import io.github.anshuly315.gunjan.radio.ui.icons.Check
import io.github.anshuly315.gunjan.radio.ui.icons.Delete
import io.github.anshuly315.gunjan.radio.ui.icons.Image
import io.github.anshuly315.gunjan.radio.ui.icons.MusicNote
import io.github.anshuly315.gunjan.radio.ui.icons.Refresh
import io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons
import io.github.anshuly315.gunjan.radio.local.CoverEdit
import io.github.anshuly315.gunjan.radio.local.LocalTagEditor
import io.github.anshuly315.gunjan.radio.local.LocalTags
import io.github.anshuly315.gunjan.radio.local.OnlineTags
import io.github.anshuly315.gunjan.radio.local.TagSource
import io.github.anshuly315.gunjan.radio.local.TagSuggestion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Searches YouTube Music for the tag editor; the app provides it, this module cannot reach YouTube. */
val LocalYouTubeTags = staticCompositionLocalOf<(suspend (String) -> List<TagSuggestion>)?> { null }

private enum class SourceState { SEARCHING, DONE, FAILED }

private enum class UseMatch(val label: String) {
    ALL("Details and cover"),
    DETAILS("Details only"),
    COVER("Cover only"),
}

/** Edits the tags and cover of the one file [trackId] points at. Nothing here runs on its own or in bulk. */
@Composable
fun LocalTagEditorDialog(
    trackId: String,
    /** The file now holds the new details; true when its cover changed too. */
    onSaved: suspend (Boolean) -> Unit,
    /** Opens the phone's pictures straight away ("Change cover"). */
    chooseCover: Boolean = false,
    onDismiss: () -> Unit,
) {
    val context: Context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val youTube = LocalYouTubeTags.current
    val mediaId = remember(trackId) { LocalTagEditor.mediaIdOf(trackId) }
    if (mediaId == null) {
        LaunchedEffect(Unit) { onDismiss() }
        return
    }
    val uri: Uri = remember(mediaId) { LocalTagEditor.uriOf(mediaId) }
    var original by remember { mutableStateOf(LocalTags()) }
    var tags by remember { mutableStateOf(LocalTags()) }
    var fileCover by remember { mutableStateOf<ByteArray?>(null) }
    var details by remember { mutableStateOf("") }
    var path by remember { mutableStateOf("") }
    var loaded by remember { mutableStateOf(false) }
    // The new cover, from the phone (bytes) or online (address); [coverRemoved] takes the old one out.
    var picked by remember { mutableStateOf<ByteArray?>(null) }
    var online by remember { mutableStateOf<TagSuggestion?>(null) }
    var coverRemoved by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    val matches = remember { mutableStateMapOf<TagSource, List<TagSuggestion>>() }
    val sources = remember { mutableStateMapOf<TagSource, SourceState>() }
    var searchJob by remember { mutableStateOf<Job?>(null) }
    var shown by remember { mutableStateOf<TagSource?>(null) }
    var use by remember { mutableStateOf(UseMatch.ALL) }
    var status by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val coverChanged = picked != null || online != null || coverRemoved

    LaunchedEffect(uri) {
        val file = LocalTagEditor.read(context, uri)
        if (file == null) {
            status = "This file's tags could not be read, so it cannot be edited."
        } else {
            original = file.tags
            tags = file.tags
            fileCover = file.cover
            details = file.details
            path = file.path
            search = listOf(file.tags.title.ifBlank { file.path.substringAfterLast('/').substringBeforeLast('.') }, file.tags.artist.substringBefore(',')).filter { it.isNotBlank() }.joinToString(" ")
            loaded = true
        }
    }

    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { chosen ->
            if (chosen != null) {
                scope.launch {
                    val picture = LocalTagEditor.pictureFrom(context, chosen)
                    if (picture == null) {
                        status = "That picture could not be opened"
                    } else {
                        picked = picture
                        online = null
                        coverRemoved = false
                        status = null
                    }
                }
            }
        }

    var asked by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(loaded) {
        if (loaded && chooseCover && !asked) {
            asked = true
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }

    val writeRef = remember { mutableStateOf<() -> Unit>({}) }
    // Android asks the user before another app's file may change; this is that prompt's answer.
    val consent =
        rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { res ->
            if (res.resultCode == Activity.RESULT_OK) writeRef.value() else status = "Permission to edit the file was not given"
        }

    fun doWrite() {
        scope.launch {
            busy = true
            status = null
            val cover =
                when {
                    picked != null -> CoverEdit.Replace(picked!!)
                    online != null -> {
                        // A large size can be missing where the small one, already on screen, is not.
                        val picture = OnlineTags.picture(online!!.artwork) ?: OnlineTags.picture(online!!.thumbnail)
                        if (picture == null) {
                            status = "Could not download that cover. Nothing was saved."
                            busy = false
                            return@launch
                        }
                        CoverEdit.Replace(picture)
                    }
                    coverRemoved -> CoverEdit.Remove
                    else -> CoverEdit.Keep
                }
            val r = LocalTagEditor.write(context, uri, tags, original, cover)
            busy = false
            r.onSuccess {
                val changed = cover != CoverEdit.Keep
                if (changed) io.github.anshuly315.gunjan.radio.local.LocalArtwork.coverWritten(context, mediaId)
                onSaved(changed)
                Toast(context, "Saved")
                onDismiss()
            }
            r.onFailure {
                val rse = it as? android.app.RecoverableSecurityException
                if (rse != null) {
                    consent.launch(IntentSenderRequest.Builder(rse.userAction.actionIntent.intentSender).build())
                } else {
                    android.util.Log.w("GoonjTags", "tag save failed", it)
                    status = "Couldn't save the changes. The song file was not altered."
                }
            }
        }
    }
    writeRef.value = ::doWrite

    fun save() {
        val sender = if (android.os.Build.VERSION.SDK_INT >= 30) LocalTagEditor.writeRequest(context, uri) else null
        // API 29 raises the prompt from the write itself; try, and ask on that exception.
        if (sender != null) consent.launch(IntentSenderRequest.Builder(sender).build()) else doWrite()
    }

    fun find() {
        val words = search.trim()
        if (words.isEmpty()) return
        focus.clearFocus()
        searchJob?.cancel()
        matches.clear()
        sources.clear()
        status = null
        searchJob =
            scope.launch {
                fun ask(
                    source: TagSource,
                    look: suspend () -> List<TagSuggestion>,
                ) {
                    sources[source] = SourceState.SEARCHING
                    launch {
                        try {
                            matches[source] = related(look().filter { it.title.isNotBlank() }, words)
                            sources[source] = SourceState.DONE
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            android.util.Log.w("GoonjTags", "${source.label} search failed: ${e.message}")
                            sources[source] = SourceState.FAILED
                        }
                    }
                }
                ask(TagSource.APPLE) { OnlineTags.apple(words) }
                youTube?.let { ask(TagSource.YOUTUBE) { it(words) } }
                ask(TagSource.MUSICBRAINZ) {
                    // It searches by field, so the untouched search words are better sent as the fields they came from.
                    val fromFields = original.title.isNotBlank() && words.startsWith(original.title)
                    if (fromFields) OnlineTags.musicBrainz(original.title, original.artist.substringBefore(',')) else OnlineTags.musicBrainz(words, "")
                }
            }
    }

    fun take(s: TagSuggestion) {
        if (use != UseMatch.COVER) {
            tags =
                tags.copy(
                    title = s.title.ifBlank { tags.title },
                    artist = s.artist.ifBlank { tags.artist },
                    album = s.album.ifBlank { tags.album },
                    albumArtist = s.albumArtist.ifBlank { tags.albumArtist },
                    genre = s.genre.ifBlank { tags.genre },
                    year = s.year.ifBlank { tags.year },
                    track = s.track.ifBlank { tags.track },
                    trackTotal = s.trackTotal.ifBlank { tags.trackTotal },
                    disc = s.disc.ifBlank { tags.disc },
                    discTotal = s.discTotal.ifBlank { tags.discTotal },
                )
        }
        if (use != UseMatch.DETAILS && s.artwork.isNotBlank()) {
            online = s
            picked = null
            coverRemoved = false
        }
    }

    Dialog(
        onDismissRequest = { if (!busy) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false, decorFitsSystemWindows = false),
    ) {
        // A dialog is its own window: without this its clock and battery stay white on a light page.
        val view = androidx.compose.ui.platform.LocalView.current
        val lightPage = MaterialTheme.colorScheme.background.luminance() > 0.5f
        SideEffect {
            (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window?.let { window ->
                androidx.core.view.WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = lightPage
            }
        }
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background, contentColor = Ink) {
            Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onDismiss, enabled = !busy) { Text("Cancel", color = Ink) }
                    Text("Edit song", Modifier.weight(1f), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Button(onClick = ::save, enabled = loaded && !busy && (coverChanged || tags != original)) { Text(if (busy) "Saving…" else "Save", color = LocalContentColor.current) }
                }
                if (busy || (!loaded && status == null)) LinearProgressIndicator(Modifier.fillMaxWidth())
                // Above the scrolling part, so a message is never out of sight.
                status?.let {
                    Text(
                        it,
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val cover: Any? = if (coverRemoved) null else picked ?: online?.thumbnail ?: fileCover
                        CoverBox(cover, 132.dp)
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            CoverButton(LocalIcons.Image, "Choose a picture", loaded && !busy) {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                            if (coverChanged) {
                                CoverButton(LocalIcons.Refresh, "Undo cover change", !busy) { picked = null; online = null; coverRemoved = false }
                            }
                            if (!coverRemoved && cover != null) {
                                CoverButton(LocalIcons.Delete, "Remove cover", loaded && !busy) { picked = null; online = null; coverRemoved = fileCover != null }
                            }
                        }
                    }

                    EditorLabel("Find online")
                    OutlinedTextField(
                        search,
                        { search = it },
                        Modifier.fillMaxWidth(),
                        label = { Text("Song, artist or film") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink),
                        shape = appRounded(14.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { find() }),
                        trailingIcon = { TextButton(onClick = ::find, enabled = loaded && !busy && search.isNotBlank()) { Text("Search") } },
                    )
                    if (sources.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            EditorChip("All", shown == null) { shown = null }
                            TagSource.entries.filter { it in sources }.forEach { source ->
                                val note =
                                    when (sources[source]) {
                                        SourceState.SEARCHING -> "…"
                                        SourceState.FAILED -> "no answer"
                                        else -> matches[source].orEmpty().size.toString()
                                    }
                                EditorChip("${source.label} · $note", shown == source) { shown = source }
                            }
                        }
                        val list = if (shown != null) matches[shown].orEmpty() else mixed(matches)
                        if (list.isEmpty()) {
                            val searching = sources.any { (s, state) -> state == SourceState.SEARCHING && (shown == null || s == shown) }
                            Text(if (searching) "Searching…" else "No matches. Try fewer words, or the film's name.", Modifier.padding(vertical = 12.dp), color = Muted, fontSize = 14.sp)
                        } else {
                            Text("Tap a match to use its", Modifier.padding(top = 10.dp, bottom = 4.dp), color = Muted, fontSize = 13.sp)
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                UseMatch.entries.forEach { u -> EditorChip(u.label, use == u) { use = u } }
                            }
                            Spacer(Modifier.height(4.dp))
                            list.take(12).forEach { MatchRow(it, picked = online == it) { take(it) } }
                        }
                    }

                    EditorLabel("Song")
                    Field("Title", tags.title) { tags = tags.copy(title = it) }
                    Field("Artist", tags.artist) { tags = tags.copy(artist = it) }
                    Field("Composer", tags.composer) { tags = tags.copy(composer = it) }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Field("Genre", tags.genre, Modifier.weight(1f)) { tags = tags.copy(genre = it) }
                        Number("Year", tags.year, Modifier.width(104.dp), 4) { tags = tags.copy(year = it) }
                    }
                    EditorLabel("Album")
                    Field("Album", tags.album) { tags = tags.copy(album = it) }
                    Field("Album artist", tags.albumArtist) { tags = tags.copy(albumArtist = it) }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Number("Track", tags.track, Modifier.weight(1f)) { tags = tags.copy(track = it) }
                        Number("of", tags.trackTotal, Modifier.weight(1f)) { tags = tags.copy(trackTotal = it) }
                        Number("Disc", tags.disc, Modifier.weight(1f)) { tags = tags.copy(disc = it) }
                        Number("of", tags.discTotal, Modifier.weight(1f)) { tags = tags.copy(discTotal = it) }
                    }
                    if (details.isNotBlank()) {
                        EditorLabel("File")
                        Text(details, color = Ink, fontSize = 14.sp)
                        if (path.isNotBlank()) Text(path, Modifier.padding(top = 2.dp), color = Muted, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

/**
 * Drops matches whose title shares no word with the search: YouTube pads its answers with unrelated
 * songs. When nothing shares one (the title is written in another script) all are kept.
 */
internal fun related(
    found: List<TagSuggestion>,
    words: String,
): List<TagSuggestion> {
    fun wordsOf(s: String) = s.lowercase().split(Regex("""[^\p{L}\p{M}\p{N}]+""")).filter { it.length >= 2 && it != "from" }.toSet()
    val wanted = wordsOf(words)
    return found.filter { m -> wordsOf(m.title).any { it in wanted } }.ifEmpty { found }
}

/** One from each source in turn, so no source's list hides another's best match. */
internal fun mixed(matches: Map<TagSource, List<TagSuggestion>>): List<TagSuggestion> {
    val lists = TagSource.entries.map { matches[it].orEmpty() }
    return (0 until (lists.maxOfOrNull { it.size } ?: 0)).flatMap { i -> lists.mapNotNull { it.getOrNull(i) } }
}

@Composable
private fun CoverBox(
    cover: Any?,
    size: Dp,
) {
    Box(Modifier.size(size).clip(appRounded(if (size > 100.dp) 16.dp else 10.dp)).background(Wash), Alignment.Center) {
        Icon(LocalIcons.MusicNote, null, tint = Muted, modifier = Modifier.size(size / 3))
        if (cover != null) AsyncImage(cover, "Cover", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
}

@Composable
private fun CoverButton(
    icon: ImageVector,
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 44.dp).clip(CircleShape).background(Wash).clickable(enabled = enabled, onClick = onClick).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = Ink, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, color = Ink, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun EditorLabel(text: String) {
    Text(text, Modifier.padding(top = 22.dp, bottom = 6.dp), color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun EditorChip(
    text: String,
    on: Boolean,
    onClick: () -> Unit,
) {
    Box(
        Modifier.heightIn(min = 36.dp).clip(CircleShape).background(if (on) MaterialTheme.colorScheme.primary else Wash).clickable(onClick = onClick).padding(horizontal = 14.dp),
        Alignment.Center,
    ) {
        Text(text, color = if (on) MaterialTheme.colorScheme.onPrimary else Ink, fontSize = 13.sp, maxLines = 1)
    }
}

@Composable
private fun MatchRow(
    s: TagSuggestion,
    picked: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clip(appRounded(12.dp)).clickable(onClick = onClick).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CoverBox(s.thumbnail.ifBlank { null }, 56.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(s.title, color = Ink, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(listOf(s.artist, s.album).filter { it.isNotBlank() }.joinToString(" · "), color = Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(listOf(s.source.label, s.year).filter { it.isNotBlank() }.joinToString(" · "), color = Muted, fontSize = 12.sp, maxLines = 1)
        }
        if (picked) Icon(LocalIcons.Check, "Cover chosen", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value,
        onChange,
        modifier.padding(bottom = 6.dp),
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink),
        shape = appRounded(14.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
    )
}

@Composable
private fun Number(
    label: String,
    value: String,
    modifier: Modifier,
    digits: Int = 3,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value,
        { onChange(it.filter(Char::isDigit).take(digits)) },
        modifier.padding(bottom = 6.dp),
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink),
        shape = appRounded(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
    )
}

private fun Toast(context: Context, msg: String) = android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
