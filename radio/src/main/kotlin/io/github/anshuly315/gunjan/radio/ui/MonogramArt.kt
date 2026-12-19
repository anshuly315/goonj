package io.github.anshuly315.gunjan.radio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import io.github.anshuly315.gunjan.radio.data.Monogram
import io.github.anshuly315.gunjan.radio.ui.icons.MusicNote
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas

/**
 * The placeholder for a song with no cover or a station with no logo (see [Monogram]): a soft
 * neon glow in colours picked from [key], with a vinyl record on it for songs and a tuner dial with
 * the [genre] and name for stations. Vivid on near-black at night, a pastel wash on cream by day.
 */
@Composable
fun MonogramArt(
    key: String,
    name: String,
    station: Boolean,
    modifier: Modifier = Modifier,
    genre: String? = null,
    artist: String? = null,
) {
    val dark = LocalRadioTheme.current.dark
    val glow = remember(key) { Monogram.glowFor(key).map { Color(it) } }
    val spots = remember(key) { Monogram.spotsFor(key) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val side = minOf(maxWidth, maxHeight)
        Canvas(Modifier.fillMaxSize()) {
            drawGlow(glow, spots, dark)
            if (station) drawDial(glow[0], dark) else drawVinyl(glow, dark, name, artist.orEmpty(), side.toPx() >= 64.dp.toPx())
        }
        // The small lit badge: a note for songs, the genre's own symbol for stations.
        if (side.value >= 64f) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(side * 0.07f).size(side * 0.2f)
                    .shadow(side * 0.05f, CircleShape, ambientColor = glow[0], spotColor = glow[0])
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(glow[0], glow[1])))
                    .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.material3.Icon(
                    if (station) genreIcon(genre.orEmpty()) else io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons.MusicNote,
                    null,
                    tint = Color.White,
                    modifier = Modifier.size(side * 0.12f),
                )
            }
        }
        if (station && side.value >= 64f) {
            val ink = if (dark) Color.White else Color(0xFF1D1712)
            val d = LocalDensity.current
            Box(Modifier.fillMaxSize().padding(start = side * 0.09f, end = side * 0.07f, bottom = side * 0.08f), contentAlignment = Alignment.BottomStart) {
                androidx.compose.foundation.layout.Column {
                    genre?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            it.replaceFirstChar { c -> c.uppercase() },
                            color = ink,
                            fontSize = with(d) { (side * 0.14f).toSp() },
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        name,
                        color = ink.copy(alpha = 0.78f),
                        fontSize = with(d) { (side * 0.075f).toSp() },
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

internal fun DrawScope.drawGlow(
    glow: List<Color>,
    spots: List<Triple<Float, Float, Float>>,
    dark: Boolean,
) {
    drawRect(if (dark) Color(0xFF0D0912) else Color(0xFFFBF3EA))
    val a = if (dark) 0.95f else 0.55f
    glow.forEachIndexed { i, c ->
        val (x, y, r) = spots[i]
        val center = Offset(size.width * x, size.height * y)
        drawCircle(Brush.radialGradient(listOf(c.copy(alpha = a), c.copy(alpha = a * 0.45f), Color.Transparent), center, size.minDimension * r), size.minDimension * r, center)
    }
}

private fun DrawScope.drawVinyl(
    glow: List<Color>,
    dark: Boolean,
    title: String,
    artist: String,
    withText: Boolean,
) {
    val c = Offset(size.width / 2, size.height / 2)
    val r = size.minDimension * 0.39f
    drawCircle(Brush.radialGradient(listOf(glow[0].copy(alpha = if (dark) 0.55f else 0.35f), Color.Transparent), c, r * 1.35f), r * 1.35f, c)
    drawCircle(if (dark) Color(0xFF110D15) else Color(0xFF241C18), r, c)
    val groove = if (dark) Color.White.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.09f)
    var g = r * 0.95f
    while (g > r * 0.5f) {
        drawCircle(groove, g, c, style = Stroke(size.minDimension * 0.006f))
        g -= r * 0.07f
    }
    // A sheen across the grooves.
    drawCircle(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.12f), Color.Transparent, Color.White.copy(alpha = 0.06f)), Offset(c.x - r, c.y - r), Offset(c.x + r, c.y + r)), r, c)
    // A printed paper label: cream, two rings in the name's colours, the title curved round the
    // top and the artist below, like a real record.
    val lr = r * 0.62f
    drawCircle(Color(0xFFF6EEE2), lr, c)
    drawCircle(glow[0], lr * 0.93f, c, style = Stroke(lr * 0.1f))
    drawCircle(glow[1], lr * 0.8f, c, style = Stroke(lr * 0.03f))
    if (withText) {
        drawIntoCanvas { cv ->
            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF2A211C.toInt()
                textSize = lr * 0.2f
                typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                textAlign = android.graphics.Paint.Align.CENTER
                letterSpacing = 0.04f
            }
            val ar = lr * 0.6f
            val arc = android.graphics.Path().apply {
                addArc(android.graphics.RectF(c.x - ar, c.y - ar, c.x + ar, c.y + ar), 180f, 180f)
            }
            var t = title.uppercase()
            while (t.length > 3 && paint.measureText(t) > Math.PI.toFloat() * ar * 0.95f) t = t.dropLast(2) + "…"
            cv.nativeCanvas.drawTextOnPath(t, arc, 0f, 0f, paint)
            if (artist.isNotBlank()) {
                paint.textSize = lr * 0.15f
                paint.typeface = android.graphics.Typeface.DEFAULT
                paint.color = 0xFF6B5B4F.toInt()
                var a = artist
                while (a.length > 3 && paint.measureText(a) > lr * 1.15f) a = a.dropLast(2) + "…"
                cv.nativeCanvas.drawText(a, c.x, c.y + lr * 0.5f, paint)
            }
        }
    }
    drawCircle(if (dark) Color(0xFF0D0912) else Color(0xFFFBF3EA), lr * 0.1f, c)
}

private fun DrawScope.drawDial(
    accent: Color,
    dark: Boolean,
) {
    val w = size.width
    val left = w * 0.08f
    val top = size.height * 0.1f
    val dw = w * 0.84f
    val dh = size.height * 0.27f
    drawRoundRect(if (dark) Color.White.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.6f), Offset(left, top), Size(dw, dh), CornerRadius(dh * 0.3f))
    drawRoundRect(if (dark) Color.White.copy(alpha = 0.25f) else Color.White, Offset(left, top), Size(dw, dh), CornerRadius(dh * 0.3f), style = Stroke(w * 0.006f))
    val tick = if (dark) Color.White.copy(alpha = 0.5f) else Color(0xFF1D1712).copy(alpha = 0.4f)
    var x = left + dw * 0.06f
    var i = 0
    while (x < left + dw * 0.95f) {
        val long = i % 5 == 0
        drawLine(tick, Offset(x, top + dh * (if (long) 0.45f else 0.6f)), Offset(x, top + dh * 0.85f), w * 0.006f)
        x += dw * 0.045f
        i++
    }
    val nx = left + dw * 0.62f
    drawLine(accent.copy(alpha = 0.45f), Offset(nx, top + dh * 0.12f), Offset(nx, top + dh * 0.88f), w * 0.05f)
    drawLine(accent, Offset(nx, top + dh * 0.12f), Offset(nx, top + dh * 0.88f), w * 0.018f)
}
