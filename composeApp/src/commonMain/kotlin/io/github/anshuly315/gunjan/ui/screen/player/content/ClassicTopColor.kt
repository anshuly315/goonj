package io.github.anshuly315.gunjan.ui.screen.player.content

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import io.github.anshuly315.gunjan.expect.ui.toReadableBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val SAMPLE = 40
private const val SAMPLE_ROWS = 4
private const val COLUMNS = 5

/** The brightest the page may get behind the white header text (4.5:1 contrast). */
private const val MAX_LUMINANCE = 0.18f

/**
 * The colours along the top edge of [cover], left to right, for the page above it: the cover's top
 * then fades into its own colours. [ratio] is the frame's width / height; a square cover loses its
 * sides to a tall frame, and what is cropped away is not sampled. Null for a wide picture (a video
 * thumbnail), which does not fill the frame, or when the pixels cannot be read.
 */
internal suspend fun coverTopColors(
    cover: ImageBitmap,
    ratio: Float,
): List<Color>? =
    withContext(Dispatchers.Default) {
        val aspect = cover.width / cover.height.toFloat()
        if (aspect > 1.3f) return@withContext null
        runCatching {
            val pixels = IntArray(SAMPLE * SAMPLE)
            cover.toReadableBitmap(SAMPLE, SAMPLE).readPixels(pixels)
            val visible = (ratio / aspect).coerceIn(0.3f, 1f)
            val first = SAMPLE * (1f - visible) / 2f
            val step = SAMPLE * visible / COLUMNS
            List(COLUMNS) { column ->
                var r = 0f
                var g = 0f
                var b = 0f
                var n = 0
                val from = (first + column * step).toInt()
                val to = (first + (column + 1) * step).toInt().coerceIn(from + 1, SAMPLE)
                for (y in 0 until SAMPLE_ROWS) {
                    for (x in from until to) {
                        val c = Color(pixels[y * SAMPLE + x])
                        r += c.red
                        g += c.green
                        b += c.blue
                        n++
                    }
                }
                Color(r / n, g / n, b / n).readableBehindWhite()
            }
        }.getOrNull()
    }

/** Darkened evenly, so the hue stays, until white text reads on it. */
private fun Color.readableBehindWhite(): Color {
    var c = this
    while (c.luminance() > MAX_LUMINANCE) c = Color(c.red * 0.96f, c.green * 0.96f, c.blue * 0.96f)
    return c
}

/**
 * Paints [colors] across the top of the page, solid down to [solid] (where the cover is fully
 * opaque) and gone by [end], over whatever background the page already has. Eases in when found.
 */
@Composable
internal fun Modifier.classicTopColor(
    colors: List<Color>?,
    solid: Dp,
    end: Dp,
): Modifier {
    val shown by animateFloatAsState(if (colors != null) 1f else 0f, tween(400), label = "classicTopColor")
    if (colors == null) return this
    return graphicsLayer {
        alpha = shown
        compositingStrategy = CompositingStrategy.Offscreen
    }.drawWithCache {
        val area = Size(size.width, end.toPx().coerceIn(1f, size.height.coerceAtLeast(1f)))
        val across = Brush.horizontalGradient(colors)
        val down =
            Brush.verticalGradient(
                0f to Color.Black,
                (solid / end).coerceIn(0f, 0.99f) to Color.Black,
                1f to Color.Transparent,
                endY = area.height,
            )
        onDrawBehind {
            drawRect(across, size = area)
            drawRect(down, size = area, blendMode = BlendMode.DstIn)
        }
    }
}
