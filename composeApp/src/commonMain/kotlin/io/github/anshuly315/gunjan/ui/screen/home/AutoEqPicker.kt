package io.github.anshuly315.gunjan.ui.screen.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.anshuly315.gunjan.ui.icon.Check
import io.github.anshuly315.gunjan.ui.icon.Close
import io.github.anshuly315.gunjan.ui.icon.Search
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.anshuly315.gunjan.ui.icon.DownloadForOffline
import io.github.anshuly315.gunjan.ui.icon.DownloadForOfflineOutlined
import io.github.anshuly315.gunjan.ui.icon.KeyboardArrowDown
import io.github.anshuly315.gunjan.ui.icon.SimpIcons
import io.github.anshuly315.gunjan.ui.theme.typo
import io.github.anshuly315.gunjan.viewModel.AutoEqStatus
import io.github.anshuly315.gunjan.viewModel.AutoEqViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import gunjan.composeapp.generated.resources.Res
import gunjan.composeapp.generated.resources.equalizer_autoeq_choose
import gunjan.composeapp.generated.resources.equalizer_autoeq_downloading
import gunjan.composeapp.generated.resources.equalizer_autoeq_empty
import gunjan.composeapp.generated.resources.equalizer_autoeq_failed
import gunjan.composeapp.generated.resources.equalizer_autoeq_search
import gunjan.composeapp.generated.resources.equalizer_autoeq_unavailable

/** The headphone forms AutoEq files results under, with the chip label for each. */
private val FORMS = listOf(null to "All", "in-ear" to "In-ear", "over-ear" to "Over-ear", "earbud" to "Earbuds")

/**
 * Pick the headphone whose AutoEq correction should become the curve.
 *
 * The row beside "AutoEq" names the current pick; tapping it opens a full-screen browser over all
 * of AutoEq's profiles — several thousand of them — with search, form, source and "saved" filters,
 * because a dropdown of that many rows was only usable by someone who already knew the exact name.
 */
@Composable
fun AutoEqPicker(
    label: String?,
    modifier: Modifier = Modifier,
    viewModel: AutoEqViewModel = koinViewModel(),
) {
    var open by remember { mutableStateOf(false) }

    // The index is only wanted once the browser is actually opened: the equalizer card is in the
    // settings list whether or not anyone scrolls to it, and must not spend a request on that.
    LaunchedEffect(open) {
        if (open) viewModel.onOpen()
    }

    Box(modifier = modifier) {
        Row(
            modifier =
                Modifier
                    .clip(io.github.anshuly315.gunjan.ui.theme.appRounded(8.dp))
                    .clickable(onClickLabel = "Choose headphone", role = Role.Button) { open = true }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label ?: stringResource(Res.string.equalizer_autoeq_choose),
                style = typo().bodyMedium,
                color =
                    if (label != null) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
            )
            Icon(
                imageVector = SimpIcons.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }

    if (open) {
        AutoEqBrowser(viewModel = viewModel, currentLabel = label, onClose = { open = false })
    }
}

@Composable
private fun AutoEqBrowser(
    viewModel: AutoEqViewModel,
    currentLabel: String?,
    onClose: () -> Unit,
) {
    var failed by remember { mutableStateOf(false) }
    val query by viewModel.query.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()
    val cachedPaths by viewModel.cachedPaths.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
    val source by viewModel.source.collectAsStateWithLifecycle()
    val savedOnly by viewModel.savedOnly.collectAsStateWithLifecycle()
    val sources by viewModel.sources.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    // A new filter is a new list: start it from the top rather than mid-way down the old one.
    LaunchedEffect(query, form, source, savedOnly) { listState.scrollToItem(0) }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 16.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onClose) {
                        Icon(SimpIcons.Close, contentDescription = "Close")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Headphone EQ", style = typo().titleLarge)
                        Text(
                            text = "AutoEq · ${results.size} of ${sources.sumOf { it.count }} profiles",
                            style = typo().bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        failed = false
                        viewModel.onQueryChange(it)
                    },
                    singleLine = true,
                    textStyle = typo().bodyMedium,
                    leadingIcon = { Icon(SimpIcons.Search, contentDescription = null) },
                    trailingIcon =
                        if (query.isNotEmpty()) {
                            {
                                IconButton(onClick = { viewModel.onQueryChange("") }) {
                                    Icon(SimpIcons.Close, contentDescription = "Clear search")
                                }
                            }
                        } else {
                            null
                        },
                    placeholder = { Text(text = stringResource(Res.string.equalizer_autoeq_search)) },
                    shape = io.github.anshuly315.gunjan.ui.theme.appRounded(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(FORMS, key = { it.second }) { (value, text) ->
                        FilterChip(
                            selected = form == value,
                            onClick = { viewModel.onFormChange(value) },
                            label = { Text(text) },
                        )
                    }
                    item(key = "saved") {
                        FilterChip(
                            selected = savedOnly,
                            onClick = { viewModel.onSavedOnlyChange(!savedOnly) },
                            label = { Text("Saved") },
                            leadingIcon = {
                                Icon(SimpIcons.DownloadForOffline, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                        )
                    }
                }
                if (sources.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item(key = "all-sources") {
                            FilterChip(
                                selected = source == null,
                                onClick = { viewModel.onSourceChange(null) },
                                label = { Text("All sources") },
                            )
                        }
                        items(sources, key = { it.source }) { s ->
                            FilterChip(
                                selected = source == s.source,
                                onClick = { viewModel.onSourceChange(if (source == s.source) null else s.source) },
                                label = { Text("${s.source} · ${s.count}") },
                            )
                        }
                    }
                }
                if (status == AutoEqStatus.DOWNLOADING || status == AutoEqStatus.APPLYING) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp))
                }
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    if (failed) {
                        Message(
                            text = stringResource(Res.string.equalizer_autoeq_failed),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    when {
                        status == AutoEqStatus.DOWNLOADING ->
                            Message(stringResource(Res.string.equalizer_autoeq_downloading))
                        status == AutoEqStatus.UNAVAILABLE ->
                            Message(stringResource(Res.string.equalizer_autoeq_unavailable))
                        results.isEmpty() -> Message(stringResource(Res.string.equalizer_autoeq_empty))
                    }
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(results, key = { it.path }) { entry ->
                        val downloaded = entry.path in cachedPaths
                        val current = currentLabel == AutoEqViewModel.labelFor(entry)
                        val detail = listOfNotNull(entry.source, entry.rig).joinToString(" · ")
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clickable(onClickLabel = "Apply") {
                                        failed = false
                                        viewModel.apply(entry) { ok ->
                                            if (ok) onClose() else failed = true
                                        }
                                    }.semantics(mergeDescendants = true) {
                                        selected = current
                                        contentDescription =
                                            entry.name + ", " + detail + (if (downloaded) ", saved" else "")
                                    }.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.name,
                                    style = typo().bodyLarge,
                                    color = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    // The same headphone is measured by several sources, and
                                    // sometimes on more than one rig, so the row says which.
                                    text = detail,
                                    style = typo().bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (current) {
                                Icon(
                                    SimpIcons.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            // Filled means the curve is already on disk and works with no
                            // connection; outlined means picking it has to fetch it first.
                            Icon(
                                imageVector =
                                    if (downloaded) SimpIcons.DownloadForOffline else SimpIcons.DownloadForOfflineOutlined,
                                contentDescription = null,
                                tint =
                                    if (downloaded) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                    },
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    item(key = "credit") {
                        Text(
                            text = "Corrections from the AutoEq project by Jaakko Pasanen (MIT licence).",
                            style = typo().bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Message(
    text: String,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Text(
        text = text,
        style = typo().bodySmall,
        color = color,
        modifier = Modifier.padding(vertical = 12.dp),
    )
}
