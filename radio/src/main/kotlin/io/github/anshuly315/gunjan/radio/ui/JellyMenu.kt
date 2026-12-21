package io.github.anshuly315.gunjan.radio.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sign

/*
 * A drop-down menu that folds out of the button it belongs to and wobbles under a finger, after
 * Zenith's PopupMorph and PopupJelly (GPL-3.0, rezapranata089-bit). Same call shape as Material's
 * DropdownMenu, so it is a drop-in: the menu items inside are still DropdownMenuItem.
 *
 * Open and close are springs on Compose's own animation clock, so Settings › Animation speed scales
 * them and "Off" makes the menu simply appear and go.
 */

private const val MORPH_HEIGHT_LAG = 1.35f
private const val MORPH_MIN_SCALE_X = 0.55f
private const val MORPH_MIN_SCALE_Y = 0.12f
private const val MORPH_FOLD_TILT = 7f

@Composable
fun JellyMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    shape: androidx.compose.ui.graphics.Shape = io.github.anshuly315.gunjan.radio.ui.appRounded(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val progress = remember { Animatable(0f) }
    var present by remember { mutableStateOf(expanded) }
    LaunchedEffect(expanded) {
        if (expanded) {
            present = true
            progress.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 420f))
        } else if (present) {
            progress.animateTo(0f, spring(dampingRatio = 1f, stiffness = 900f))
            present = false
        }
    }
    if (!present) return
    var opensUp by remember { mutableStateOf(false) }
    var alignsEnd by remember { mutableStateOf(false) }
    val localDensity = androidx.compose.ui.platform.LocalDensity.current
    val offsetPx =
        with(localDensity) { IntOffset(offset.x.roundToPx(), offset.y.roundToPx()) }
    val provider =
        remember(offsetPx) {
            AnchoredBelow(offsetPx) { up, end ->
                opensUp = up
                alignsEnd = end
            }
        }
    val scope = rememberCoroutineScope()
    val jelly = remember { MenuJelly(scope) }
    Popup(
        popupPositionProvider = provider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            modifier
                .padding(8.dp)
                .graphicsLayer {
                    val p = progress.value
                    val pw = p.coerceAtLeast(0f)
                    val ph = pw.pow(MORPH_HEIGHT_LAG)
                    transformOrigin =
                        TransformOrigin(if (alignsEnd) 1f else 0f, if (opensUp) 1f else 0f)
                    scaleX = lerp(MORPH_MIN_SCALE_X, 1f, pw) * jelly.stretchX.value
                    scaleY = lerp(MORPH_MIN_SCALE_Y, 1f, ph) * jelly.stretchY.value
                    translationX = jelly.shiftX.value
                    translationY = jelly.shiftY.value
                    alpha = (p * 3f).coerceIn(0f, 1f)
                    cameraDistance = 16f * density
                    rotationX = MORPH_FOLD_TILT * (1f - p).coerceAtLeast(0f) * if (opensUp) -1f else 1f
                }.shadow(10.dp, shape)
                .background(MaterialTheme.colorScheme.surfaceContainer, shape)
                .pointerInput(jelly) {
                    // Watches the finger without taking it, so the rows still get their taps.
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull() ?: continue
                            when (event.type) {
                                PointerEventType.Press -> jelly.begin(change.position)
                                PointerEventType.Move ->
                                    jelly.move(change.position, size.width.toFloat(), size.height.toFloat(), 6.dp.toPx(), 10.dp.toPx())
                                PointerEventType.Release, PointerEventType.Exit -> jelly.finish()
                                else -> Unit
                            }
                        }
                    }
                }.width(IntrinsicSize.Max)
                .heightIn(max = 460.dp)
                .graphicsLayer {
                    // The rows come in once the card has mostly grown, and leave before it folds.
                    alpha = ((progress.value - 0.25f) / 0.45f).coerceIn(0f, 1f)
                }.verticalScroll(rememberScrollState())
                .padding(vertical = 6.dp),
            content = content,
        )
    }
}

/** Below the anchor, start-aligned, flipping up and to the end edge where the window runs out. */
private class AnchoredBelow(
    private val offset: IntOffset,
    private val onPlaced: (opensUp: Boolean, alignsEnd: Boolean) -> Unit,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val dx = offset.x
        val dy = offset.y
        val ltr = layoutDirection == LayoutDirection.Ltr
        val startX = if (ltr) anchorBounds.left + dx else anchorBounds.right - popupContentSize.width - dx
        val endX = if (ltr) anchorBounds.right - popupContentSize.width - dx else anchorBounds.left + dx
        val fitsStart = startX >= 0 && startX + popupContentSize.width <= windowSize.width
        val x = (if (fitsStart) startX else endX).coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
        val below = anchorBounds.bottom + dy
        val above = anchorBounds.top - popupContentSize.height - dy
        val opensUp = below + popupContentSize.height > windowSize.height && above >= 0
        val y = (if (opensUp) above else below).coerceIn(0, (windowSize.height - popupContentSize.height).coerceAtLeast(0))
        onPlaced(opensUp, if (ltr) !fitsStart else fitsStart)
        return IntOffset(x, y)
    }
}

/**
 * The card slides and stretches toward a finger moved across it on a loose spring, and wobbles back
 * when it lifts: Zenith's figures, a dead zone, a capped shift and a capped stretch.
 */
private class MenuJelly(
    private val scope: CoroutineScope,
) {
    val shiftX = Animatable(0f)
    val shiftY = Animatable(0f)
    val stretchX = Animatable(1f)
    val stretchY = Animatable(1f)
    private var down = Offset.Zero

    fun begin(position: Offset) {
        down = position
    }

    fun move(
        position: Offset,
        width: Float,
        height: Float,
        dead: Float,
        maxShift: Float,
    ) {
        fun soft(d: Float): Float = if (abs(d) <= dead) 0f else (abs(d) - dead) * sign(d)
        val dx = soft(position.x - down.x)
        val dy = soft(position.y - down.y)
        val tx = (dx * 0.07f).coerceIn(-maxShift, maxShift)
        val ty = (dy * 0.07f).coerceIn(-maxShift, maxShift)
        val ax = (abs(dx) / width.coerceAtLeast(1f) * 0.22f).coerceAtMost(0.06f)
        val ay = (abs(dy) / height.coerceAtLeast(1f) * 0.22f).coerceAtMost(0.06f)
        val follow = spring<Float>(dampingRatio = 0.6f, stiffness = 500f)
        scope.launch { shiftX.animateTo(tx, follow) }
        scope.launch { shiftY.animateTo(ty, follow) }
        scope.launch { stretchX.animateTo(1f + ax - ay * 0.5f, follow) }
        scope.launch { stretchY.animateTo(1f + ay - ax * 0.5f, follow) }
    }

    fun finish() {
        val wobble = spring<Float>(dampingRatio = 0.34f, stiffness = 260f)
        scope.launch { shiftX.animateTo(0f, wobble) }
        scope.launch { shiftY.animateTo(0f, wobble) }
        scope.launch { stretchX.animateTo(1f, wobble) }
        scope.launch { stretchY.animateTo(1f, wobble) }
    }
}

private fun lerp(
    start: Float,
    stop: Float,
    fraction: Float,
): Float = start + (stop - start) * fraction
