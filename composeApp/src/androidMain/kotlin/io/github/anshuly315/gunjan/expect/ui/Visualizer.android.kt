package io.github.anshuly315.gunjan.expect.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.anshuly315.gunjan.ui.icon.Close
import io.github.anshuly315.gunjan.ui.icon.Pause
import io.github.anshuly315.gunjan.ui.icon.PlayArrow
import io.github.anshuly315.gunjan.ui.icon.SimpIcons
import io.github.anshuly315.gunjan.ui.icon.SkipNext
import io.github.anshuly315.gunjan.ui.icon.SkipPrevious
import io.github.anshuly315.gunjan.ui.theme.typo
import io.github.anshuly315.gunjan.visualizer.VisualizerPresets
import io.github.anshuly315.gunjan.visualizer.VisualizerView
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

internal actual val visualizerSupported: Boolean = true

/** How long one preset plays before the next blends in, unless held. */
private const val PRESET_SECONDS = 25L

/** Controls fade out after this long without a touch. */
private const val CONTROLS_MS = 5_000L

@Composable
internal actual fun VisualizerOverlay(onClose: () -> Unit) {
    val context = LocalContext.current
    val presets = remember { VisualizerPresets.all(context) }
    if (presets.isEmpty()) {
        LaunchedEffect(Unit) { onClose() }
        return
    }
    // A shuffled play order, fixed for this opening, so "previous" really goes back.
    val order = remember { presets.indices.shuffled(Random(System.nanoTime())) }
    var position by remember { mutableIntStateOf(0) }
    var smooth by remember { mutableStateOf(false) }
    var held by remember { mutableStateOf(false) }
    var controls by remember { mutableStateOf(true) }
    var touches by remember { mutableIntStateOf(0) }
    var view by remember { mutableStateOf<VisualizerView?>(null) }
    val preset = presets[order[position]]

    fun step(by: Int) {
        smooth = true
        position = (position + by).mod(order.size)
    }

    LaunchedEffect(view, position) { view?.show(preset, smooth) }
    LaunchedEffect(position, held) {
        if (held) return@LaunchedEffect
        delay(PRESET_SECONDS * 1000)
        step(1)
    }
    LaunchedEffect(controls, touches) {
        if (controls) {
            delay(CONTROLS_MS)
            controls = false
        }
    }

    Dialog(
        onDismissRequest = onClose,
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
                            onDragEnd = {
                                if (abs(dragged) > 120f) step(if (dragged < 0) 1 else -1)
                            },
                        ) { _, amount -> dragged += amount }
                    },
        ) {
            AndroidView(
                factory = { ctx ->
                    VisualizerView(ctx).also {
                        it.keepScreenOn = true
                        view = it
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
            AnimatedVisibility(visible = controls, enter = fadeIn(), exit = fadeOut()) {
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
                        IconButton(onClick = onClose) {
                            Icon(SimpIcons.Close, contentDescription = "Close visualizer", tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
                            Text(
                                text = preset.name,
                                style = typo().titleMedium.copy(shadow = androidx.compose.ui.graphics.Shadow(Color.Black, blurRadius = 8f)),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${preset.group} · ${position + 1} of ${order.size}",
                                style = typo().bodySmall.copy(shadow = androidx.compose.ui.graphics.Shadow(Color.Black, blurRadius = 6f)),
                                color = Color.White.copy(alpha = 0.85f),
                            )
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
                            step(-1)
                            touches++
                        }) {
                            Icon(SimpIcons.SkipPrevious, contentDescription = "Previous preset", tint = Color.White)
                        }
                        IconButton(onClick = {
                            held = !held
                            touches++
                        }) {
                            Icon(
                                if (held) SimpIcons.PlayArrow else SimpIcons.Pause,
                                contentDescription = if (held) "Resume changing presets" else "Keep this preset",
                                tint = Color.White,
                            )
                        }
                        IconButton(onClick = {
                            step(1)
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
