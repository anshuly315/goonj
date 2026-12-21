package io.github.anshuly315.gunjan.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.maxrave.domain.data.model.metadata.Lyrics
import com.maxrave.domain.data.model.metadata.LyricsCandidate
import com.maxrave.domain.repository.LyricsCanvasRepository
import com.maxrave.domain.utils.Resource
import gunjan.composeapp.generated.resources.Res
import gunjan.composeapp.generated.resources.choose_lyrics
import gunjan.composeapp.generated.resources.choose_lyrics_failed
import gunjan.composeapp.generated.resources.choose_lyrics_none
import gunjan.composeapp.generated.resources.choose_lyrics_plain
import gunjan.composeapp.generated.resources.choose_lyrics_search
import gunjan.composeapp.generated.resources.line_synced
import gunjan.composeapp.generated.resources.rich_synced
import io.github.anshuly315.gunjan.ui.icon.Close
import io.github.anshuly315.gunjan.ui.icon.Search
import io.github.anshuly315.gunjan.ui.icon.SimpIcons
import io.github.anshuly315.gunjan.ui.theme.typo
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import kotlin.math.abs

/**
 * Lyrics picked by hand: a search (pre-filled with the song and artist) lists every LRCLIB result
 * with its length, album and sync type; results closest to this song's length come first and the
 * gap is shown, so a different edit or a wrong song is easy to spot. A tap uses that result.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChooseLyricsSheet(
    songTitle: String,
    artist: String,
    durationSeconds: Int,
    onPick: (Lyrics) -> Unit,
    onDismiss: () -> Unit,
    // Offered when the search finds nothing or fails: type or paste the lyrics by hand.
    onTypeOwn: (() -> Unit)? = null,
) {
    val repository: LyricsCanvasRepository = koinInject()
    val colors = rememberSurfaceDarkColors()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val localDensity = LocalDensity.current
    var query by remember { mutableStateOf(listOf(songTitle, artist).filter { it.isNotBlank() }.joinToString(" ")) }
    var searchNo by remember { mutableIntStateOf(0) }
    var results by remember { mutableStateOf<List<LyricsCandidate>?>(null) }
    var failed by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    val close: () -> Unit = { scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() } }

    LaunchedEffect(searchNo) {
        if (query.isBlank()) return@LaunchedEffect
        loading = true
        failed = false
        val answer = repository.searchLyricsCandidates(query).first()
        val list = answer.data
        if (answer is Resource.Success && list != null) {
            results =
                list.sortedWith(
                    compareBy<LyricsCandidate> { if (durationSeconds > 0) abs(it.durationSeconds - durationSeconds) / 4 else 0 }
                        .thenBy { if (it.wordSynced) 0 else if (it.synced) 1 else 2 },
                )
        } else {
            failed = true
            results = null
        }
        loading = false
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(top = with(localDensity) { WindowInsets.statusBars.getTop(localDensity).toDp() }),
        ) {
            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                colors = CardDefaults.cardColors().copy(containerColor = colors.container),
            ) {
                Column(Modifier.fillMaxSize().navigationBarsPadding().imePadding()) {
                    Spacer(Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.align(Alignment.CenterHorizontally).width(32.dp).height(4.dp),
                        colors = CardDefaults.cardColors().copy(containerColor = colors.handle),
                        shape = RoundedCornerShape(50),
                    ) {}
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 6.dp),
                    ) {
                        Text(stringResource(Res.string.choose_lyrics), style = typo().titleMedium, color = colors.content, modifier = Modifier.weight(1f))
                        IconButton(onClick = close) { Icon(SimpIcons.Close, null, tint = colors.content) }
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        label = { Text(stringResource(Res.string.choose_lyrics_search)) },
                        trailingIcon = {
                            IconButton(onClick = { searchNo++ }) { Icon(SimpIcons.Search, null, tint = colors.content) }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { searchNo++ }),
                        colors =
                            OutlinedTextFieldDefaults.colors(
                                focusedTextColor = colors.content,
                                unfocusedTextColor = colors.content,
                                focusedLabelColor = colors.subtitle,
                                unfocusedLabelColor = colors.subtitle,
                            ),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    when {
                        loading ->
                            Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        failed || results?.isEmpty() == true ->
                            androidx.compose.foundation.layout.Column {
                                Message(
                                    stringResource(if (failed) Res.string.choose_lyrics_failed else Res.string.choose_lyrics_none),
                                    colors.subtitle,
                                )
                                if (onTypeOwn != null) {
                                    androidx.compose.material3.FilledTonalButton(
                                        onClick = {
                                            close()
                                            onTypeOwn()
                                        },
                                        modifier = Modifier.padding(start = 20.dp, bottom = 24.dp),
                                    ) { Text("Type or paste them yourself") }
                                }
                            }
                        else ->
                            LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                                items(results.orEmpty()) { candidate ->
                                    CandidateRow(candidate, durationSeconds, colors) {
                                        onPick(candidate.lyrics)
                                        close()
                                    }
                                }
                            }
                    }
                }
            }
        }
    }
}

@Composable
private fun Message(
    text: String,
    color: Color,
) {
    Text(text, style = typo().bodyMedium, color = color, modifier = Modifier.padding(20.dp))
}

@Composable
private fun CandidateRow(
    candidate: LyricsCandidate,
    songSeconds: Int,
    colors: SurfaceDarkColors,
    onClick: () -> Unit,
) {
    val gap = if (songSeconds > 0) candidate.durationSeconds - songSeconds else null
    val close = gap != null && abs(gap) <= 3
    val syncLabel =
        when {
            candidate.wordSynced -> stringResource(Res.string.rich_synced)
            candidate.synced -> stringResource(Res.string.line_synced)
            else -> stringResource(Res.string.choose_lyrics_plain)
        }
    val preview =
        candidate.lyrics.lines
            ?.map { it.words.replace(Regex("<[^>]*>"), "").trim() }
            ?.firstOrNull { it.isNotBlank() && it != "♫" }
            .orEmpty()
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Text(candidate.title, style = typo().titleSmall, color = colors.content, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            listOf(candidate.artist, candidate.album).filter { it.isNotBlank() }.joinToString(" · "),
            style = typo().bodySmall,
            color = colors.subtitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Pill(syncLabel, if (candidate.synced) MaterialTheme.colorScheme.primary else colors.subtitle)
            val length = "${candidate.durationSeconds / 60}:${(candidate.durationSeconds % 60).toString().padStart(2, '0')}"
            val gapText =
                gap?.takeIf { it != 0 }?.let { if (it > 0) " (+${it}s)" else " (${it}s)" }.orEmpty()
            Pill(length + gapText, if (close) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error.takeIf { gap != null && abs(gap) > 10 } ?: colors.subtitle)
        }
        if (preview.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text("“$preview”", style = typo().bodySmall, color = colors.subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun Pill(
    text: String,
    color: Color,
) {
    Text(
        text,
        style = typo().labelSmall,
        color = color,
        modifier =
            Modifier
                .clip(RoundedCornerShape(50))
                .background(color.copy(alpha = 0.14f))
                .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}
