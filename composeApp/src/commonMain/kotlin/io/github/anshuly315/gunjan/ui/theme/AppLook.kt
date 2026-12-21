package io.github.anshuly315.gunjan.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The app's whole look, chosen in Settings → User interface → App look, independent of the Now
 * Playing style:
 * - [GUNJAN]: the Material You look from SimpMusic, the scheme generated from the theme colour, Poppins.
 * - [ERHU]: erhu's graphite theme (its Default Dark and Light palettes: near-black and near-white
 *   neutrals with a monochrome accent), its corner radii and the system font.
 * - [ZENITH]: Zenith's Apple Music look: pure black (or white) pages on Apple's system greys, one
 *   accent colour, continuous (squircle) corners and Inter Display set with Apple's tracking.
 *
 * With Theme colour on anything but Default, [ERHU] keeps the colours that source makes (erhu's own
 * Dominant Color and Gradient UI themes) and [ZENITH] takes that colour as its accent.
 */
enum class AppLook(
    val key: String,
) {
    GUNJAN("GUNJAN"),
    ERHU("ERHU"),
    ZENITH("ZENITH"),
    ;

    companion object {
        const val STORE_KEY = "app_look"

        // "SWAR" is what the look was stored as before the app was renamed Gunjan.
        fun fromKey(key: String?): AppLook = if (key == "SWAR") GUNJAN else entries.firstOrNull { it.key == key } ?: GUNJAN
    }
}

val LocalAppLook = staticCompositionLocalOf { AppLook.GUNJAN }

/** The look in effect, for components that change shape or type with it. */
val currentAppLook: AppLook
    @Composable
    @ReadOnlyComposable
    get() = LocalAppLook.current

// ---------------------------------------------------------------------------------------------
// erhu: BuiltInThemes.DEFAULT_DARK / DEFAULT_LIGHT (github.com/lochanpthakke/erhu, GPL-3.0).
// The roles erhu's palette leaves out are filled in from its own neutrals, stepping up from the
// page the way its cards (surface) sit on its background.
// ---------------------------------------------------------------------------------------------

internal fun erhuColorScheme(isDark: Boolean): ColorScheme =
    if (isDark) {
        darkColorScheme(
            primary = Color(0xFFF8F9FA),
            onPrimary = Color(0xFF101216),
            primaryContainer = Color(0xFF2D3748),
            onPrimaryContainer = Color(0xFFF8F9FA),
            inversePrimary = Color(0xFF121316),
            secondary = Color(0xFFA0AEC0),
            onSecondary = Color(0xFF101216),
            secondaryContainer = Color(0xFF2D3748),
            onSecondaryContainer = Color(0xFFF8F9FA),
            tertiary = Color(0xFFCBD5E0),
            onTertiary = Color(0xFF101216),
            tertiaryContainer = Color(0xFF2D3748),
            onTertiaryContainer = Color(0xFFF8F9FA),
            background = Color(0xFF101216),
            onBackground = Color(0xFFF8F9FA),
            surface = Color(0xFF101216),
            onSurface = Color(0xFFF8F9FA),
            surfaceVariant = Color(0xFF2D3748),
            onSurfaceVariant = Color(0xFFA0AEC0),
            surfaceTint = Color(0xFFF8F9FA),
            inverseSurface = Color(0xFFF8F9FA),
            inverseOnSurface = Color(0xFF101216),
            outline = Color(0xFF4A5568),
            outlineVariant = Color(0xFF2D3748),
            scrim = Color.Black,
            surfaceBright = Color(0xFF2D3748),
            surfaceDim = Color(0xFF101216),
            surfaceContainerLowest = Color(0xFF0A0C0E),
            surfaceContainerLow = Color(0xFF171A20),
            surfaceContainer = Color(0xFF1E222A),
            surfaceContainerHigh = Color(0xFF262B35),
            surfaceContainerHighest = Color(0xFF2D3748),
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF121316),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFE2E4E8),
            onPrimaryContainer = Color(0xFF121316),
            inversePrimary = Color(0xFFF8F9FA),
            secondary = Color(0xFF4A5568),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFE2E8F0),
            onSecondaryContainer = Color(0xFF121316),
            tertiary = Color(0xFF718096),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFE2E8F0),
            onTertiaryContainer = Color(0xFF121316),
            background = Color(0xFFF4F5F8),
            onBackground = Color(0xFF121316),
            surface = Color(0xFFF4F5F8),
            onSurface = Color(0xFF121316),
            surfaceVariant = Color(0xFFE2E8F0),
            onSurfaceVariant = Color(0xFF4A5568),
            surfaceTint = Color(0xFF121316),
            inverseSurface = Color(0xFF1E222A),
            inverseOnSurface = Color(0xFFF8F9FA),
            outline = Color(0xFFA0AEC0),
            outlineVariant = Color(0xFFCBD5E0),
            scrim = Color.Black,
            surfaceBright = Color(0xFFFFFFFF),
            surfaceDim = Color(0xFFE2E8F0),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFAFBFC),
            surfaceContainer = Color(0xFFFFFFFF),
            surfaceContainerHigh = Color(0xFFEDF0F4),
            surfaceContainerHighest = Color(0xFFE2E8F0),
        )
    }

/** erhu's ErhuShapes: buttons 24dp, cards 16dp, sheets 28dp. */
private val ErhuShapes =
    Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(24.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )

// ---------------------------------------------------------------------------------------------
// Zenith: ui/theme/Theme.kt (github.com/rezapranata089-bit/Zenith, GPL-3.0).
// ---------------------------------------------------------------------------------------------

/** Apple Music's accent, Zenith's default. */
internal val ZenithAppleRed = Color(0xFFFA243C)

private val ZenithDark =
    darkColorScheme(
        primary = ZenithAppleRed,
        onPrimary = Color.White,
        primaryContainer = Color(0xFF3A1217),
        onPrimaryContainer = Color(0xFFFFD9DD),
        secondary = Color(0xFF98989F),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF2C2C2E),
        onSecondaryContainer = Color.White,
        tertiary = Color(0xFF0A84FF),
        onTertiary = Color.White,
        background = Color.Black,
        onBackground = Color.White,
        surface = Color(0xFF0D0D0F),
        onSurface = Color.White,
        surfaceVariant = Color(0xFF1C1C1E),
        onSurfaceVariant = Color(0xFF8E8E93),
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color(0xFF111113),
        surfaceContainer = Color(0xFF1C1C1E),
        surfaceContainerHigh = Color(0xFF2C2C2E),
        surfaceContainerHighest = Color(0xFF3A3A3C),
        surfaceBright = Color(0xFF2C2C2E),
        surfaceDim = Color.Black,
        outline = Color(0xFF2C2C2E),
        outlineVariant = Color(0xFF38383A),
        error = Color(0xFFFF453A),
        onError = Color.White,
        inverseSurface = Color(0xFFF2F2F7),
        inverseOnSurface = Color.Black,
        scrim = Color.Black,
    )

private val ZenithLight =
    lightColorScheme(
        primary = ZenithAppleRed,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFE3E6),
        onPrimaryContainer = Color(0xFF5C0A14),
        secondary = Color(0xFF6E6E73),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE5E5EA),
        onSecondaryContainer = Color.Black,
        tertiary = Color(0xFF007AFF),
        onTertiary = Color.White,
        background = Color.White,
        onBackground = Color.Black,
        surface = Color(0xFFF7F7F9),
        onSurface = Color.Black,
        surfaceVariant = Color(0xFFF2F2F7),
        onSurfaceVariant = Color(0xFF6E6E73),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFF9F9FB),
        surfaceContainer = Color(0xFFF2F2F7),
        surfaceContainerHigh = Color(0xFFE5E5EA),
        surfaceContainerHighest = Color(0xFFD1D1D6),
        surfaceBright = Color.White,
        surfaceDim = Color(0xFFE5E5EA),
        outline = Color(0xFFE5E5EA),
        outlineVariant = Color(0xFFC6C6C8),
        error = Color(0xFFFF3B30),
        onError = Color.White,
        inverseSurface = Color(0xFF1C1C1E),
        inverseOnSurface = Color.White,
        scrim = Color.Black,
    )

/**
 * Zenith's scheme with [accent] where Zenith puts its accent: the primary and its container.
 * Everything else keeps Apple's greys.
 */
internal fun zenithColorScheme(
    isDark: Boolean,
    accent: Color,
): ColorScheme {
    val base = if (isDark) ZenithDark else ZenithLight
    // Text on a light accent (yellow, a pale custom colour) is black, as Zenith draws it on yellow.
    val onAccent = if (accent.luminance() > 0.55f) Color.Black else Color.White
    return base.copy(
        primary = accent,
        onPrimary = onAccent,
        surfaceTint = accent,
        inversePrimary = accent,
        primaryContainer = if (isDark) lerp(Color.Black, accent, 0.28f) else lerp(Color.White, accent, 0.16f),
        onPrimaryContainer = if (isDark) lerp(accent, Color.White, 0.8f) else lerp(accent, Color.Black, 0.65f),
    )
}

/** Zenith's AppleShapes: every corner Material draws on its own, cut as Apple's continuous squircle. */
private val ZenithShapes =
    Shapes(
        extraSmall = RoundedCornerShape(8.dp).continuous(),
        small = RoundedCornerShape(12.dp).continuous(),
        medium = RoundedCornerShape(16.dp).continuous(),
        large = RoundedCornerShape(20.dp).continuous(),
        extraLarge = RoundedCornerShape(28.dp).continuous(),
    )

internal fun AppLook.shapes(scale: Float = 1f): Shapes =
    if (scale == 1f) {
        when (this) {
            AppLook.GUNJAN -> Shapes()
            AppLook.ERHU -> ErhuShapes
            AppLook.ZENITH -> ZenithShapes
        }
    } else {
        // The look's own corner sizes at the Corners setting's scale.
        val sizes =
            when (this) {
                AppLook.GUNJAN -> listOf(4, 8, 12, 16, 28)
                AppLook.ERHU -> listOf(8, 24, 16, 28, 28)
                AppLook.ZENITH -> listOf(8, 12, 16, 20, 28)
            }.map { RoundedCornerShape((it * scale).dp) }
        val cut: (RoundedCornerShape) -> androidx.compose.foundation.shape.CornerBasedShape =
            if (this == AppLook.ZENITH) { s -> s.continuous() } else { s -> s }
        Shapes(
            extraSmall = cut(sizes[0]),
            small = cut(sizes[1]),
            medium = cut(sizes[2]),
            large = cut(sizes[3]),
            extraLarge = cut(sizes[4]),
        )
    }

/**
 * A rounded corner of [radius] in the current look: a continuous squircle under Zenith, a plain
 * circular corner otherwise. For the app's own cards (settings groups and the like).
 */
@Composable
@ReadOnlyComposable
fun lookCornerShape(radius: Dp): CornerBasedShape =
    appRounded(radius).let { if (LocalAppLook.current == AppLook.ZENITH) it.continuous() else it }

/**
 * Letter spacing for text of [fontSize] in this look; [title] for the bold title styles.
 *
 * Zenith's spacing is what it measured off Apple Music's own screens: small text opens up (about
 * +0.25 to +0.3 at 11 to 14), and the spacing closes as the size grows, to just under nothing for
 * the large titles. erhu draws Material's own type scale, whose tracking these follow.
 */
internal fun AppLook.letterSpacing(
    fontSize: Float,
    title: Boolean,
): TextUnit =
    when (this) {
        AppLook.GUNJAN -> TextUnit.Unspecified
        AppLook.ERHU ->
            when {
                fontSize <= 14f -> if (title) 0.1.sp else 0.25.sp
                fontSize <= 18f -> if (title) 0.15.sp else 0.5.sp
                else -> 0.sp
            }
        AppLook.ZENITH ->
            when {
                fontSize <= 14f -> if (title) 0.25.sp else 0.3.sp
                fontSize <= 16f -> if (title) 0.05.sp else 0.2.sp
                fontSize <= 18f -> if (title) (-0.1).sp else 0.15.sp
                fontSize <= 22f -> (-0.25).sp
                else -> (-0.4).sp
            }
    }
