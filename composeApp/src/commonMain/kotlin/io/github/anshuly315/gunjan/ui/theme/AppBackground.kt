package io.github.anshuly315.gunjan.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * What the main pages sit on, chosen in Settings → User interface → Background, separately from the
 * theme colour and the app look:
 * - [PLAIN]: the scheme's own page colour.
 * - [SONG_GRADIENT]: erhu's Gradient UI: a vertical gradient from the playing song's colour into the page colour.
 * - [ACCENT_GRADIENT]: the same gradient, from the theme's accent instead, so it stays put between songs.
 * - [AMOLED]: pure black pages, sheets, bars and tabs in the dark theme (the light theme is unchanged).
 *
 * Gradients are painted once behind the phone's navigation host (see App.kt); Desktop keeps its panels.
 * Stored as [key] under [STORE_KEY].
 */
enum class AppBackground(
    val key: String,
) {
    PLAIN("PLAIN"),
    SONG_GRADIENT("SONG_GRADIENT"),
    ACCENT_GRADIENT("ACCENT_GRADIENT"),
    AMOLED("AMOLED"),
    /** The page colour with no coloured glows at all, not even the tab pages' own (My Music, Radio, YouTube). */
    FLAT("FLAT"),
    ;

    companion object {
        const val STORE_KEY = "app_background"

        fun fromKey(key: String?): AppBackground = entries.firstOrNull { it.key == key } ?: PLAIN
    }
}

/** A song-coloured page gradient: [tone] at the top fading into [page]. */
internal fun songPageGradient(
    page: Color,
    tone: Color,
): List<Color> =
    listOf(
        lerp(page, tone, 0.42f),
        lerp(page, tone, 0.18f),
        page,
    )

/**
 * Pure black for the dark theme, after Lede's AMOLED theme: the page, the plain surface and the
 * lowest container are black, and each raised tier is the scheme's own tone pulled 55-75% toward
 * black, so cards, sheets and the tab bar still read as raised and keep a trace of the theme colour.
 */
internal fun ColorScheme.withAmoledSurfaces(): ColorScheme {
    fun Color.toBlack(amount: Float) = lerp(this, Color.Black, amount)
    return copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceDim = Color.Black,
        surfaceBright = surfaceBright.toBlack(0.55f),
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = surfaceContainerLow.toBlack(0.75f),
        surfaceContainer = surfaceContainer.toBlack(0.7f),
        surfaceContainerHigh = surfaceContainerHigh.toBlack(0.62f),
        surfaceContainerHighest = surfaceContainerHighest.toBlack(0.55f),
        surfaceVariant = surfaceVariant.toBlack(0.55f),
        inverseOnSurface = Color.Black,
    )
}
