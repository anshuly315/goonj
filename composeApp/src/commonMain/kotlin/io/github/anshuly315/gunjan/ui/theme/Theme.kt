package io.github.anshuly315.gunjan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.RippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.materialkolor.PaletteStyle
import com.materialkolor.rememberDynamicColorScheme
import com.maxrave.domain.manager.DataStoreManager
import io.github.anshuly315.gunjan.expect.ui.SystemBarAppearanceEffect
import io.github.anshuly315.gunjan.expect.ui.platformDynamicColorScheme

/**
 * Semantic colors that sit outside the Material 3 ColorScheme.
 * Read them via [LocalAppColors] inside composables.
 */
@Immutable
data class AppColors(
    val favorite: Color,
    val lyricActive: Color,
    val shimmerBackground: Color,
    val shimmerLine: Color,
    val overlay: Color,
    val overlayHeavy: Color,
)

private val DarkAppColors =
    AppColors(
        favorite = favoriteColor,
        lyricActive = lyricActiveColor,
        shimmerBackground = shimmerBackground,
        shimmerLine = shimmerLine,
        overlay = overlay,
        overlayHeavy = blackMoreOverlay,
    )

// Overlays stay dark in both themes: they cover artwork, where content is always light.
private val LightAppColors =
    DarkAppColors.copy(
        shimmerBackground = shimmerBackgroundLight,
        shimmerLine = shimmerLineLight,
    )

val LocalAppColors = staticCompositionLocalOf { DarkAppColors }

/** The one corner every rounded artwork takes — covers, thumbnails, sleeves — as Spotify's 4dp. */
val ArtworkShape = io.github.anshuly315.gunjan.ui.theme.appRounded(4.dp)

/** True in dark theme. Provided by [AppTheme] so platform glass (blur/tint) can adapt reliably. */
val LocalIsDarkTheme = staticCompositionLocalOf { true }

/**
 * Whether liquid-glass surfaces may actually draw glass.
 *
 * Provided by [AppTheme] from the user's setting; the default is true so previews and anything
 * composed outside [AppTheme] keep today's look. The setting row is Android-only, so Desktop always
 * provides true — its capsule player and detail-screen buttons are glass by design, with no switch.
 */
val LocalLiquidGlassEnabled = staticCompositionLocalOf { true }

/**
 * erhu's "Gradient UI": with Theme colour on "Gradient from the playing song", the main pages are
 * see-through and sit on this vertical gradient (the cover's tone at the top, the page colour at
 * the bottom), painted once behind the navigation host. Null for every other theme.
 */
val LocalPageGradient = androidx.compose.runtime.compositionLocalOf<List<Color>?> { null }

/** False with Background → Flat: the tab pages drop their coloured glows and sit on the plain page colour. */
val LocalPageGlows = staticCompositionLocalOf { true }

internal fun pageGradientOf(scheme: androidx.compose.material3.ColorScheme): List<Color> =
    listOf(
        androidx.compose.ui.graphics.lerp(scheme.background, scheme.primaryContainer, 0.6f),
        androidx.compose.ui.graphics.lerp(scheme.background, scheme.primaryContainer, 0.28f),
        scheme.background,
    )

/**
 * The dark scheme to use for immersive screens while the app itself is on the light theme.
 * Provided by [AppTheme], consumed by [ForceDarkContent]; null only outside of [AppTheme].
 */
val LocalForcedDarkColorScheme = staticCompositionLocalOf<ColorScheme?> { null }

/**
 * The app's own light scheme, for the sheets opened over an immersive screen (see [AppThemeContent]);
 * null while the app is dark, when those sheets already match.
 */
private val LocalAppLightScheme = staticCompositionLocalOf<ColorScheme?> { null }

/** Parses "RRGGBB" or "AARRGGBB" (optionally "#"-prefixed) into a [Color]; null if malformed. */
fun parseThemeColorHex(hex: String): Color? {
    val clean = hex.trim().removePrefix("#")
    val argb =
        when (clean.length) {
            6 -> "FF$clean"
            8 -> clean
            else -> return null
        }
    return argb.toLongOrNull(16)?.let { Color(it) }
}

/**
 * Neutral surfaces for the light theme, on a pure neutral-grey ramp (R=G=B, no seed tint);
 * primary/secondary/tertiary stay seed-derived. The page background is #FAFAFA (neutral tone 98,
 * the Material 3 stance) rather than pure white: a full-bleed #FFFFFF expanse glares on a large
 * desktop window, and even Apple — who pins systemBackground to white — puts #F2F2F7 behind
 * list pages. Pure white is kept for surfaceBright/surfaceContainerLowest so cards and sheets
 * still have a brighter-than-page tier to lift onto. Dark keeps the generated neutrals (a tone-6
 * page), not AMOLED pure black.
 */
private fun ColorScheme.withNeutralLightSurfaces(): ColorScheme =
    copy(
        background = Color(0xFFFAFAFA),
        onBackground = Color(0xFF1B1B1B),
        surface = Color(0xFFFAFAFA),
        onSurface = Color(0xFF1B1B1B),
        surfaceVariant = Color(0xFFE2E2E2),
        onSurfaceVariant = Color(0xFF474747),
        surfaceTint = primary,
        surfaceBright = Color(0xFFFFFFFF),
        surfaceDim = Color(0xFFDADADA),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7F7F7),
        surfaceContainer = Color(0xFFF1F1F1),
        surfaceContainerHigh = Color(0xFFECECEC),
        surfaceContainerHighest = Color(0xFFE6E6E6),
        outline = Color(0xFF777777),
        outlineVariant = Color(0xFFC7C7C7),
        inverseSurface = Color(0xFF303030),
        inverseOnSurface = Color(0xFFF1F1F1),
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppTheme(
    themeMode: String = DataStoreManager.THEME_MODE_DARK,
    themeColorSource: String = DataStoreManager.THEME_COLOR_DEFAULT,
    customThemeColor: Color? = null,
    artworkThemeColor: Color? = null,
    liquidGlassEnabled: Boolean = true,
    appLook: AppLook = AppLook.GUNJAN,
    background: AppBackground = AppBackground.PLAIN,
    font: AppFont = AppFont.LOOK,
    layoutDensity: LayoutDensity = LayoutDensity.COMFORTABLE,
    content:
        @Composable()
        () -> Unit,
) {
    val isDark = isDarkTheme(themeMode)
    val wallpaperScheme =
        if (themeColorSource == DataStoreManager.THEME_COLOR_WALLPAPER) {
            platformDynamicColorScheme(isDark)
        } else {
            null
        }
    val seedColor =
        when (themeColorSource) {
            DataStoreManager.THEME_COLOR_CUSTOM -> customThemeColor ?: seed
            DataStoreManager.THEME_COLOR_ARTWORK, DataStoreManager.THEME_COLOR_ARTWORK_GRADIENT -> artworkThemeColor ?: seed
            else -> seed
        }
    // Light pins the neutrals to a neutral-grey ramp (the seed otherwise tints them warm/cream);
    // dark keeps the generated neutrals as they are.
    val generatedScheme =
        wallpaperScheme
            ?: rememberDynamicColorScheme(
                seedColor = seedColor,
                isDark = isDark,
                style = PaletteStyle.TonalSpot,
                modifyColorScheme = { cs -> if (isDark) cs else cs.withNeutralLightSurfaces() },
            )
    // Immersive screens stay dark even at light theme (see [ForceDarkContent]). Resolve their scheme
    // once here instead of letting every such subtree build a palette of its own.
    val generatedDarkScheme =
        if (isDark) {
            generatedScheme
        } else {
            rememberDynamicColorScheme(
                seedColor = seedColor,
                isDark = true,
                style = PaletteStyle.TonalSpot,
            )
        }
    val isDefaultColor = themeColorSource == DataStoreManager.THEME_COLOR_DEFAULT
    // Zenith's accent: Apple Music red by default, else the colour the chosen source gives.
    val zenithAccent =
        when {
            isDefaultColor -> ZenithAppleRed
            wallpaperScheme != null -> wallpaperScheme.primary
            else -> seedColor
        }
    // AMOLED black: Theme → AMOLED (always dark), or Background → AMOLED black while the theme is dark.
    val amoled = background == AppBackground.AMOLED || themeMode == DataStoreManager.THEME_MODE_AMOLED
    val lookScheme =
        when {
            appLook == AppLook.ERHU && isDefaultColor -> erhuColorScheme(isDark)
            appLook == AppLook.ZENITH -> zenithColorScheme(isDark, zenithAccent)
            else -> generatedScheme
        }
    val colorScheme = if (amoled && isDark) lookScheme.withAmoledSurfaces() else lookScheme
    val forcedDarkScheme =
        when {
            isDark -> colorScheme
            appLook == AppLook.ERHU && isDefaultColor -> erhuColorScheme(true)
            appLook == AppLook.ZENITH -> zenithColorScheme(true, zenithAccent)
            else -> generatedDarkScheme
        }.let { if (amoled) it.withAmoledSurfaces() else it }
    // The page gradient: the Background setting, or the older "Gradient from the playing song" theme colour.
    val pageGradient =
        when {
            background == AppBackground.SONG_GRADIENT ->
                songPageGradient(colorScheme.background, artworkThemeColor ?: colorScheme.primaryContainer)
            background == AppBackground.ACCENT_GRADIENT -> pageGradientOf(colorScheme)
            themeColorSource == DataStoreManager.THEME_COLOR_ARTWORK_GRADIENT -> pageGradientOf(colorScheme)
            else -> null
        }
    SystemBarAppearanceEffect(isDark)
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        shapes = appLook.shapes(AppCorners.scale),
        content = {
            CompositionLocalProvider(
                LocalAppLook provides appLook,
                LocalRippleConfiguration provides SoftRippleConfiguration,
                LocalContentColor provides colorScheme.onSurfaceVariant,
                LocalAppColors provides if (isDark) DarkAppColors else LightAppColors,
                LocalIsDarkTheme provides isDark,
                LocalForcedDarkColorScheme provides forcedDarkScheme,
                LocalAppLightScheme provides colorScheme.takeUnless { isDark },
                LocalLiquidGlassEnabled provides liquidGlassEnabled,
                LocalPageGradient provides pageGradient,
                // AMOLED promises pure black pages, so the colour glows go with it, as on Flat.
                LocalPageGlows provides (background != AppBackground.FLAT && !(amoled && isDark)),
                LocalAppFont provides font,
                LocalAmoled provides (amoled && isDark),
            ) {
                // Compact: every dp a little smaller, text the same size (the font scale makes up
                // the difference), so more fits on each screen.
                // Always provided, even at 1, so switching it keeps the screen's state rather than
                // rebuilding it as a different tree.
                val density = androidx.compose.ui.platform.LocalDensity.current
                CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalDensity provides
                        androidx.compose.ui.unit.Density(
                            density.density * layoutDensity.factor,
                            density.fontScale / layoutDensity.factor,
                        ),
                    content = content,
                )
            }
        },
        typography = typo(colorScheme, look = appLook, font = font),
    )
}

/**
 * A quieter ripple than the Material default, applied app-wide.
 *
 * Material 3's own alphas are tuned for light surfaces; on the near-black background this app
 * uses they read as a grey flash rather than a touch response. Each value is roughly 40% of
 * the default — enough to register the touch, not enough to wash the surface.
 *
 * The colour is left unspecified on purpose, so the ripple keeps deriving from LocalContentColor
 * and stays correct inside [ForceDarkContent] subtrees, which run a different scheme.
 *
 * This reaches bare `Modifier.clickable` too, not just Material components: MaterialTheme
 * already provides `material3.ripple()` as LocalIndication, and that is the one indication that
 * reads this configuration. Nothing extra has to be provided for it.
 *
 * The (color, rippleAlpha) constructor is deprecated in favour of one that also takes a `focus`,
 * but that three-argument version is internal to material3, and the two public replacements —
 * (color) and (focus, color) — drop rippleAlpha entirely. Adjusting ripple alpha therefore has
 * no non-deprecated path in this version, so the warning is suppressed rather than designed
 * around. Revisit once material3 opens up the full constructor.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("DEPRECATION")
private val SoftRippleConfiguration =
    RippleConfiguration(
        // Colour is deliberately left alone. Ripple derives it from LocalContentColor, which is
        // light on the dark theme and dark on the light one — always contrasting with what it
        // covers. Pinning a dark grey here instead made the ripple paint *darker* than the black
        // surface underneath, so a tap read as a sooty smudge rather than a highlight.
        // Alpha is the only lever that softens without changing which way the contrast runs.
        rippleAlpha =
            RippleAlpha(
                draggedAlpha = 0.06f,
                focusedAlpha = 0.04f,
                hoveredAlpha = 0.03f,
                pressedAlpha = 0.04f,
            ),
    )

/**
 * Wraps immersive screens — artist, album, playlist, local playlist, podcast and the players — which
 * always draw over dark artwork and must therefore render dark even on the light theme.
 *
 * [LocalForceDarkText] alone is not enough: it only recolors text through [typo]. Icons, buttons and
 * every other Material default read [LocalContentColor] and [MaterialTheme.colorScheme], which at
 * light theme resolve to dark-on-light and turn grey and unreadable over the artwork. Providing the
 * dark scheme here fixes the whole subtree in one place.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ForceDarkContent(content: @Composable () -> Unit) {
    val darkScheme = LocalForcedDarkColorScheme.current ?: MaterialTheme.colorScheme
    MaterialExpressiveTheme(
        colorScheme = darkScheme,
        content = {
            CompositionLocalProvider(
                LocalForceDarkText provides true,
                LocalIsDarkTheme provides true,
                LocalContentColor provides darkScheme.onSurfaceVariant,
                LocalAppColors provides DarkAppColors,
                content = content,
            )
        },
        typography = typo(darkScheme, forceDark = true),
    )
}

/**
 * Undoes [ForceDarkContent] for what opens on top of an immersive screen: a sheet covers the artwork
 * instead of sitting on it, so with the light theme on it should be light like every other sheet.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppThemeContent(content: @Composable () -> Unit) {
    val lightScheme = LocalAppLightScheme.current
    if (lightScheme == null) {
        content()
        return
    }
    MaterialExpressiveTheme(
        colorScheme = lightScheme,
        content = {
            CompositionLocalProvider(
                LocalForceDarkText provides false,
                LocalIsDarkTheme provides false,
                LocalContentColor provides lightScheme.onSurfaceVariant,
                LocalAppColors provides LightAppColors,
                content = content,
            )
        },
        typography = typo(lightScheme, forceDark = false),
    )
}

/**
 * Resolves the stored theme mode to a plain boolean.
 *
 * Pulled out of [AppTheme] so chrome living *outside* it can ask the same question — the desktop
 * title bar is drawn before AppTheme is entered, so it has no MaterialTheme to read and would
 * otherwise need its own copy of this `when`.
 */
@Composable
fun isDarkTheme(themeMode: String): Boolean =
    when (themeMode) {
        DataStoreManager.THEME_MODE_LIGHT -> false
        DataStoreManager.THEME_MODE_SYSTEM -> isSystemInDarkTheme()
        else -> true
    }
