package io.github.anshuly315.gunjan.radio.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import java.io.File

/**
 * Placeholder artwork for a song with no cover or a station with no logo: a warm two-colour
 * gradient picked from the name, the first letters of the name large in white, and a small badge
 * (a note for songs, sound bars for stations). The app draws it with Compose ([MonogramArt] in the
 * UI); the player screen, notification and lock screen get the same picture as a PNG from
 * [fileUri], written once per name into the cache.
 */
object Monogram {
    /** Gradient pairs, from the tab accents and tile colours, so a placeholder sits with the rest of the app. */
    val palette: List<Pair<Int, Int>> =
        listOf(
            0xFFFFC53D.toInt() to 0xFFE66E46.toInt(),
            0xFFFF9A45.toInt() to 0xFFC0508F.toInt(),
            0xFFF0507F.toInt() to 0xFF8A3BB0.toInt(),
            0xFF5FC8A8.toInt() to 0xFF2F6F9A.toInt(),
            0xFF8EC5FF.toInt() to 0xFF6B4FA0.toInt(),
            0xFFFFB86B.toInt() to 0xFFB3204E.toInt(),
            0xFF7FD6A5.toInt() to 0xFFB08A2E.toInt(),
            0xFFC9A2FF.toInt() to 0xFFE66E46.toInt(),
        )

    fun colorsFor(key: String): Pair<Int, Int> = palette[(key.hashCode() and 0x7fffffff) % palette.size]

    /** Neon triads for the glow behind a placeholder, one picked per name. */
    private val neon: List<List<Int>> =
        listOf(
            listOf(0xFFFF2BD6, 0xFF7A2BFF, 0xFF00D0FF), listOf(0xFFFF6A00, 0xFFFF2B6E, 0xFFFFD000),
            listOf(0xFF00FFB0, 0xFF0094FF, 0xFFB400FF), listOf(0xFFFF3D3D, 0xFFFF9E00, 0xFF9D00FF),
            listOf(0xFF39FF6A, 0xFF00C8FF, 0xFFFF00A8), listOf(0xFFFFD400, 0xFFFF4F9A, 0xFF00E1C4),
            listOf(0xFF5D5DFF, 0xFFFF2BD6, 0xFF00FFD5), listOf(0xFFFF8A00, 0xFF00B7FF, 0xFFFF2B2B),
        ).map { t -> t.map { it.toInt() } }

    fun glowFor(key: String): List<Int> = neon[(key.hashCode() and 0x7fffffff) % neon.size]

    /** Where the three glow spots sit (x, y as a share of the side) and how far each spreads. */
    fun spotsFor(key: String): List<Triple<Float, Float, Float>> {
        val k = key.hashCode() and 0x7fffffff
        return listOf(
            Triple(0.1f + (k % 30) / 100f, 0.1f + (k / 30 % 30) / 100f, 0.75f),
            Triple(0.7f + (k / 900 % 25) / 100f, 0.45f + (k / 22500 % 25) / 100f, 0.7f),
            Triple(0.25f + (k / 562500 % 30) / 100f, 0.85f, 0.65f),
        )
    }

    /** Up to two letters or digits: the first of the first two words ("Radio Mirchi" -> "RM"), else the first two of one word. */
    fun initials(name: String): String {
        val words = name.split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotEmpty() }
        val first = words.firstOrNull() ?: return "♪"
        val two =
            if (words.size >= 2) {
                first.take(1) + words[1].take(1)
            } else {
                first.take(2)
            }
        return two.uppercase()
    }

    private const val VERSION = 2
    private const val SIZE = 384

    /** A file:// URI of this placeholder as a PNG, made on first use. Null if the cache cannot be written. */
    fun fileUri(
        context: Context,
        key: String,
        name: String,
        station: Boolean,
        genre: String? = null,
    ): String? =
        runCatching {
            val dir = File(context.cacheDir, "monogram").apply { mkdirs() }
            val file = File(dir, "v$VERSION-${if (station) "s" else "m"}-${(key + "|" + name + "|" + genre).hashCode().toUInt()}.png")
            if (!file.exists() || file.length() == 0L) {
                val tmp = File(dir, file.name + ".tmp")
                tmp.outputStream().use { draw(key, name, station, genre).compress(Bitmap.CompressFormat.PNG, 100, it) }
                tmp.renameTo(file)
            }
            "file://" + file.absolutePath
        }.getOrNull()

    /** The night version of [io.github.anshuly315.gunjan.radio.ui.MonogramArt], for the player, notification and lock screen. */
    private fun draw(
        key: String,
        name: String,
        station: Boolean,
        genre: String?,
    ): Bitmap {
        val s = SIZE.toFloat()
        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        c.drawColor(0xFF0D0912.toInt())
        val glow = glowFor(key)
        spotsFor(key).forEachIndexed { i, (x, y, r) ->
            val col = glow[i]
            val rr = s * r
            p.shader = RadialGradient(s * x, s * y, rr, intArrayOf(withAlpha(col, 0.95f), withAlpha(col, 0.43f), 0), floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
            c.drawCircle(s * x, s * y, rr, p)
        }
        p.shader = null
        if (!station) {
            val cx = s / 2
            val r = s * 0.39f
            p.shader = RadialGradient(cx, cx, r * 1.35f, withAlpha(glow[0], 0.55f), 0, Shader.TileMode.CLAMP)
            c.drawCircle(cx, cx, r * 1.35f, p)
            p.shader = null
            p.color = 0xFF110D15.toInt()
            c.drawCircle(cx, cx, r, p)
            p.style = Paint.Style.STROKE
            p.strokeWidth = s * 0.006f
            p.color = 0x12FFFFFF
            var g = r * 0.95f
            while (g > r * 0.5f) { c.drawCircle(cx, cx, g, p); g -= r * 0.07f }
            p.style = Paint.Style.FILL
            val lr = r * 0.42f
            p.shader = android.graphics.LinearGradient(cx - lr, cx - lr, cx + lr, cx + lr, glow[0], glow[1], Shader.TileMode.CLAMP)
            c.drawCircle(cx, cx, lr, p)
            p.shader = null
            p.color = 0xFF0D0912.toInt()
            c.drawCircle(cx, cx, lr * 0.12f, p)
        } else {
            val left = s * 0.08f
            val top = s * 0.1f
            val dw = s * 0.84f
            val dh = s * 0.27f
            p.color = 0x17FFFFFF
            c.drawRoundRect(left, top, left + dw, top + dh, dh * 0.3f, dh * 0.3f, p)
            p.color = 0x80FFFFFF.toInt()
            p.strokeWidth = s * 0.006f
            var x = left + dw * 0.06f
            var i = 0
            while (x < left + dw * 0.95f) {
                c.drawLine(x, top + dh * (if (i % 5 == 0) 0.45f else 0.6f), x, top + dh * 0.85f, p)
                x += dw * 0.045f; i++
            }
            p.color = glow[0]
            p.strokeWidth = s * 0.018f
            val nx = left + dw * 0.62f
            c.drawLine(nx, top + dh * 0.12f, nx, top + dh * 0.88f, p)
            p.color = 0xFFFFFFFF.toInt()
            p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            if (!genre.isNullOrBlank()) {
                p.textSize = s * 0.14f
                c.drawText(genre.replaceFirstChar { it.uppercase() }.take(12), s * 0.09f, s * 0.8f, p)
            }
            p.textSize = s * 0.075f
            p.color = 0xC8FFFFFF.toInt()
            c.drawText(name.take(22), s * 0.09f, s * 0.92f, p)
        }
        return bmp
    }

    private fun withAlpha(color: Int, a: Float): Int = (color and 0x00FFFFFF) or ((a * 255).toInt() shl 24)
}
