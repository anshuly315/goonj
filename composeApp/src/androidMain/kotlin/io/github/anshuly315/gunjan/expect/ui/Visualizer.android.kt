package io.github.anshuly315.gunjan.expect.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.anshuly315.gunjan.ui.icon.Close
import io.github.anshuly315.gunjan.ui.icon.Delete
import io.github.anshuly315.gunjan.ui.icon.Pause
import io.github.anshuly315.gunjan.ui.icon.PlayArrow
import io.github.anshuly315.gunjan.ui.icon.SimpIcons
import io.github.anshuly315.gunjan.ui.icon.SkipNext
import io.github.anshuly315.gunjan.ui.icon.SkipPrevious
import io.github.anshuly315.gunjan.ui.icon.Tune
import io.github.anshuly315.gunjan.ui.theme.typo
import io.github.anshuly315.gunjan.visualizer.VisualizerPreset
import io.github.anshuly315.gunjan.visualizer.VisualizerPresets
import io.github.anshuly315.gunjan.visualizer.VisualizerView
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

internal actual val visualizerSupported: Boolean = true

/** How presets move on, after Poweramp's preset modes. */
private enum class PresetChange(
    val label: String,
) {
    SHUFFLE("Shuffle"),
    IN_ORDER("In order"),
    HOLD("Hold"),
}

/**
 * One preset rotation for the whole app: the cover, the faded player and the full screen all show
 * the same preset and move on together, and a deleted preset leaves every one of them.
 * "Delete" takes a preset out of rotation (the files ship inside the app, so it can always come back).
 */
private object VisSession {
    private var prefs: SharedPreferences? = null
    private var all: List<VisualizerPreset> = emptyList()
    val hidden = mutableStateListOf<String>()
    private var order: List<Int> = emptyList()
    val position = mutableIntStateOf(0)

    /** Bumped whenever the rotation is rebuilt, so the list and the surfaces recompose. */
    val version = mutableIntStateOf(0)
    var smooth = false
    val change = mutableStateOf(PresetChange.SHUFFLE)
    val seconds = mutableIntStateOf(25)
    val cap30 = mutableStateOf(false)
    val fadedAlpha = mutableFloatStateOf(0.35f)
    val brightSeconds = mutableIntStateOf(3)

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p
        all = VisualizerPresets.all(context)
        hidden.addAll(p.getStringSet(KEY_HIDDEN, emptySet()).orEmpty())
        change.value = PresetChange.entries.getOrElse(p.getInt(KEY_CHANGE, 0)) { PresetChange.SHUFFLE }
        seconds.intValue = p.getInt(KEY_SECONDS, 25)
        cap30.value = p.getBoolean(KEY_CAP_30, false)
        fadedAlpha.floatValue = p.getFloat(KEY_FADED, 0.35f)
        brightSeconds.intValue = p.getInt(KEY_BRIGHT, 3)
        VisualizerLauncher.mode.value = VisualizerMode.entries.getOrElse(p.getInt(KEY_MODE, 0)) { VisualizerMode.OFF }
        // Full screen is a page of its own and does not survive the app closing: left on, the button
        // came back lit with nothing showing.
        if (VisualizerLauncher.mode.value == VisualizerMode.FULL && !VisualizerLauncher.open.value) VisualizerLauncher.mode.value = VisualizerMode.OFF
        rebuild(keep = null)
    }

    fun key(p: VisualizerPreset) = "${p.group}/${p.file}"

    val presets: List<VisualizerPreset> get() = all
    val visibleCount: Int get() = order.size
    val current: VisualizerPreset? get() = order.getOrNull(position.intValue)?.let { all[it] }

    private fun rebuild(keep: VisualizerPreset?) {
        val visible = all.indices.filter { key(all[it]) !in hidden }
        order = if (change.value == PresetChange.SHUFFLE) visible.shuffled(Random(System.nanoTime())) else visible
        position.intValue = keep?.let { k -> order.indexOfFirst { all[it] == k }.takeIf { it >= 0 } } ?: 0
        version.intValue++
    }

    fun step(by: Int) {
        if (order.isEmpty()) return
        smooth = true
        position.intValue = (position.intValue + by).mod(order.size)
    }

    fun jumpTo(preset: VisualizerPreset) {
        val i = order.indexOfFirst { all[it] == preset }
        if (i >= 0) {
            smooth = true
            position.intValue = i
        }
    }

    fun delete(preset: VisualizerPreset) {
        val wasCurrent = current == preset
        hidden.add(key(preset))
        save { putStringSet(KEY_HIDDEN, hidden.toSet()) }
        val next = if (wasCurrent) order.getOrNull(position.intValue + 1)?.let { all[it] } else current
        rebuild(keep = next)
    }

    fun restoreAll() {
        hidden.clear()
        save { putStringSet(KEY_HIDDEN, emptySet()) }
        rebuild(keep = current)
    }

    fun setChange(value: PresetChange) {
        change.value = value
        save { putInt(KEY_CHANGE, value.ordinal) }
        rebuild(keep = current)
    }

    fun save(block: SharedPreferences.Editor.() -> Unit) {
        prefs?.edit()?.apply { block() }?.apply()
    }
}

private const val PREFS = "visualizer"
private const val KEY_MODE = "mode"
private const val KEY_HIDDEN = "hidden"
private const val KEY_CHANGE = "change"
private const val KEY_SECONDS = "seconds"
private const val KEY_CAP_30 = "cap30"
private const val KEY_FADED = "faded"
private const val KEY_BRIGHT = "bright"

/** Controls fade out after this long without a touch, in full screen. */
private const val CONTROLS_MS = 5_000L

internal actual fun cycleVisualizerMode() {
    val entries = VisualizerMode.entries
    setVisualizerMode(entries[(VisualizerLauncher.mode.value.ordinal + 1) % entries.size])
}

internal actual fun setVisualizerMode(mode: VisualizerMode) {
    VisualizerLauncher.mode.value = mode
    VisSession.save { putInt(KEY_MODE, mode.ordinal) }
    VisualizerLauncher.open.value = mode == VisualizerMode.FULL
}

@Composable
internal actual fun rememberVisualizerFadeSettings(): VisualizerFadeSettings {
    val context = LocalContext.current
    remember { VisSession.init(context) }
    return VisualizerFadeSettings(
        fadedAlpha = VisSession.fadedAlpha.floatValue,
        uiTimeoutMs = VisSession.brightSeconds.intValue * 1000L,
    )
}

@Composable
internal actual fun VisualizerSurface(
    modifier: Modifier,
    aboveContent: Boolean,
    edges: VisualizerEdges?,
) {
    val context = LocalContext.current
    remember { VisSession.init(context) }
    var view by remember { mutableStateOf<VisualizerView?>(null) }
    val position = VisSession.position.intValue
    val version = VisSession.version.intValue
    val preset = VisSession.current
    val cap30 = VisSession.cap30.value
    LaunchedEffect(view, preset, version) { preset?.let { view?.show(it, VisSession.smooth) } }
    LaunchedEffect(view, cap30) { view?.capTo30 = cap30 }
    val change = VisSession.change.value
    val seconds = VisSession.seconds.intValue
    LaunchedEffect(position, version, change, seconds) {
        if (change == PresetChange.HOLD) return@LaunchedEffect
        delay(seconds * 1000L)
        VisSession.step(1)
    }
    // The cover's shape, in pixels for the GL side. Only a surface above the window can be
    // see-through (one under it already shows through a hole), so only the cover modes get one.
    val density = androidx.compose.ui.platform.LocalDensity.current
    val edgeMask =
        edges?.let {
            io.github.anshuly315.gunjan.visualizer.VisualizerEdgeMask(
                cornerRadiusPx = with(density) { it.cornerRadius.toPx() },
                sideFade = it.sideFade,
                topFade = it.topFade,
                bottomFade = it.bottomFade,
                smooth = it.smooth,
                topCurve = it.topCurve,
            )
        }
    LaunchedEffect(view, edgeMask) { view?.setEdgeMask(edgeMask) }
    AndroidView(
        factory = { ctx ->
            VisualizerView(ctx, translucent = aboveContent).also {
                // Before its first frame, or that one shows with hard edges.
                it.setEdgeMask(edgeMask)
                // A surface normally sits under the window and shows through a hole the view clears,
                // which an offscreen layer anywhere above it swallows (the Apple Music cover page has
                // one). On top of the window it needs no hole: only for the cover, which nothing covers.
                // (Media overlay is not enough: that is still under the window, just above other surfaces.)
                if (aboveContent) it.setZOrderOnTop(true)
                it.keepScreenOn = true
                it.capTo30 = cap30
                view = it
            }
        },
        modifier = modifier,
    )
}

@Composable
internal actual fun VisualizerOverlay(onClose: () -> Unit) {
    val context = LocalContext.current
    remember { VisSession.init(context) }
    val close = {
        if (VisualizerLauncher.mode.value == VisualizerMode.FULL) setVisualizerMode(VisualizerMode.OFF)
        onClose()
    }
    var controls by remember { mutableStateOf(true) }
    var touches by remember { mutableIntStateOf(0) }
    LaunchedEffect(controls, touches) {
        if (controls) {
            delay(CONTROLS_MS)
            controls = false
        }
    }
    val preset = VisSession.current
    VisSession.version.intValue

    // In a window of its own: the app window has offscreen layers that would swallow the surface.
    Dialog(
        onDismissRequest = close,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .pointerInput(Unit) {
                    detectTapGestures {
                        controls = !controls
                        touches++
                    }
                }.pointerInput(Unit) {
                    var dragged = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { dragged = 0f },
                        onDragEnd = { if (abs(dragged) > 120f) VisSession.step(if (dragged < 0) 1 else -1) },
                    ) { _, amount -> dragged += amount }
                },
    ) {
        VisualizerSurface(Modifier.fillMaxSize())
        // A plain `if`, not AnimatedVisibility: under the animated version the buttons' touch areas
        // sat below where they were drawn, so their upper halves did nothing.
        if (controls) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.85f), Color.Black.copy(alpha = 0.4f), Color.Transparent)))
                            .statusBarsPadding()
                            .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = close) {
                        Icon(SimpIcons.Close, contentDescription = "Close visualizer", tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
                        Text(
                            text = preset?.name ?: "No presets",
                            style = typo().titleMedium.copy(shadow = Shadow(Color.Black, blurRadius = 8f)),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${preset?.group.orEmpty()} · ${VisSession.position.intValue + 1} of ${VisSession.visibleCount}",
                            style = typo().bodySmall.copy(shadow = Shadow(Color.Black, blurRadius = 6f)),
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                    IconButton(onClick = {
                        preset?.let { VisSession.delete(it) }
                        touches++
                    }) {
                        Icon(SimpIcons.Delete, contentDescription = "Delete this preset", tint = Color.White)
                    }
                    IconButton(onClick = {
                        VisualizerLauncher.options.value = true
                        touches++
                    }) {
                        Icon(SimpIcons.Tune, contentDescription = "Visualizer options", tint = Color.White)
                    }
                }
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.4f), Color.Black.copy(alpha = 0.85f))))
                            .navigationBarsPadding()
                            .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = {
                        VisSession.step(-1)
                        touches++
                    }) {
                        Icon(SimpIcons.SkipPrevious, contentDescription = "Previous preset", tint = Color.White)
                    }
                    val holding = VisSession.change.value == PresetChange.HOLD
                    IconButton(onClick = {
                        VisSession.setChange(if (holding) PresetChange.SHUFFLE else PresetChange.HOLD)
                        touches++
                    }) {
                        Icon(
                            if (holding) SimpIcons.PlayArrow else SimpIcons.Pause,
                            contentDescription = if (holding) "Resume changing presets" else "Keep this preset",
                            tint = Color.White,
                        )
                    }
                    IconButton(onClick = {
                        VisSession.step(1)
                        touches++
                    }) {
                        Icon(SimpIcons.SkipNext, contentDescription = "Next preset", tint = Color.White)
                    }
                }
            }
        }
    }
}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal actual fun VisualizerOptionsSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    remember { VisSession.init(context) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    VisSession.version.intValue
    val current = VisSession.current
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        LazyColumn(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            item {
                Text("Visualizer", style = typo().titleLarge)
                Spacer(Modifier.height(16.dp))
                Label("Where it plays")
                ChipRow {
                    VisualizerMode.entries.forEach { mode ->
                        FilterChip(
                            selected = VisualizerLauncher.mode.value == mode,
                            onClick = { setVisualizerMode(mode) },
                            label = { Text(mode.label) },
                        )
                    }
                }
                Label("Presets change")
                ChipRow {
                    PresetChange.entries.forEach { c ->
                        FilterChip(selected = VisSession.change.value == c, onClick = { VisSession.setChange(c) }, label = { Text(c.label) })
                    }
                }
                Label("Change every ${VisSession.seconds.intValue} s")
                Slider(
                    value = VisSession.seconds.intValue.toFloat(),
                    onValueChange = { VisSession.seconds.intValue = (it / 5f).roundToInt() * 5 },
                    onValueChangeFinished = { VisSession.save { putInt(KEY_SECONDS, VisSession.seconds.intValue) } },
                    valueRange = 10f..120f,
                    enabled = VisSession.change.value != PresetChange.HOLD,
                )
                Label("Frame rate")
                ChipRow {
                    listOf(false to "60 fps", true to "30 fps (saves battery)").forEach { (cap, text) ->
                        FilterChip(
                            selected = VisSession.cap30.value == cap,
                            onClick = {
                                VisSession.cap30.value = cap
                                VisSession.save { putBoolean(KEY_CAP_30, cap) }
                            },
                            label = { Text(text) },
                        )
                    }
                }
                Label("Faded controls: ${(VisSession.fadedAlpha.floatValue * 100).roundToInt()}% visible")
                Slider(
                    value = VisSession.fadedAlpha.floatValue,
                    onValueChange = { VisSession.fadedAlpha.floatValue = it },
                    onValueChangeFinished = { VisSession.save { putFloat(KEY_FADED, VisSession.fadedAlpha.floatValue) } },
                    valueRange = 0.1f..0.8f,
                )
                Label("Controls stay bright for ${VisSession.brightSeconds.intValue} s after a touch")
                Slider(
                    value = VisSession.brightSeconds.intValue.toFloat(),
                    onValueChange = { VisSession.brightSeconds.intValue = it.roundToInt() },
                    onValueChangeFinished = { VisSession.save { putInt(KEY_BRIGHT, VisSession.brightSeconds.intValue) } },
                    valueRange = 1f..10f,
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Presets · ${VisSession.visibleCount} of ${VisSession.presets.size}",
                        style = typo().titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    if (VisSession.hidden.isNotEmpty()) {
                        TextButton(onClick = { VisSession.restoreAll() }) { Text("Restore ${VisSession.hidden.size} deleted") }
                    }
                }
            }
            items(VisSession.presets.filter { VisSession.key(it) !in VisSession.hidden }, key = { VisSession.key(it) }) { preset ->
                val isCurrent = preset == current
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { VisSession.jumpTo(preset) }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            preset.name,
                            style = typo().bodyLarge,
                            color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(preset.group, style = typo().bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { VisSession.delete(preset) }) {
                        Icon(SimpIcons.Delete, contentDescription = "Delete ${preset.name}")
                    }
                }
            }
            item { Spacer(Modifier.navigationBarsPadding().height(16.dp)) }
        }
    }
}

@Composable
private fun Label(text: String) {
    Spacer(Modifier.height(12.dp))
    Text(text, style = typo().labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) { content() }
}
