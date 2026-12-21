package io.github.anshuly315.gunjan.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import gunjan.composeapp.generated.resources.Res
import gunjan.composeapp.generated.resources.dm_sans_400
import gunjan.composeapp.generated.resources.dm_sans_600
import gunjan.composeapp.generated.resources.dm_sans_700
import gunjan.composeapp.generated.resources.figtree_400
import gunjan.composeapp.generated.resources.figtree_600
import gunjan.composeapp.generated.resources.figtree_700
import gunjan.composeapp.generated.resources.hind_400
import gunjan.composeapp.generated.resources.hind_600
import gunjan.composeapp.generated.resources.hind_700
import gunjan.composeapp.generated.resources.inter_display_bold
import gunjan.composeapp.generated.resources.inter_display_regular
import gunjan.composeapp.generated.resources.inter_display_semibold
import gunjan.composeapp.generated.resources.lexend_400
import gunjan.composeapp.generated.resources.lexend_600
import gunjan.composeapp.generated.resources.lexend_700
import gunjan.composeapp.generated.resources.lora_400
import gunjan.composeapp.generated.resources.lora_600
import gunjan.composeapp.generated.resources.lora_700
import gunjan.composeapp.generated.resources.manrope_400
import gunjan.composeapp.generated.resources.manrope_600
import gunjan.composeapp.generated.resources.manrope_700
import gunjan.composeapp.generated.resources.nunito_400
import gunjan.composeapp.generated.resources.nunito_600
import gunjan.composeapp.generated.resources.nunito_700
import gunjan.composeapp.generated.resources.outfit_400
import gunjan.composeapp.generated.resources.outfit_600
import gunjan.composeapp.generated.resources.outfit_700
import gunjan.composeapp.generated.resources.plus_jakarta_sans_400
import gunjan.composeapp.generated.resources.plus_jakarta_sans_600
import gunjan.composeapp.generated.resources.plus_jakarta_sans_700
import gunjan.composeapp.generated.resources.rubik_400
import gunjan.composeapp.generated.resources.rubik_600
import gunjan.composeapp.generated.resources.rubik_700
import gunjan.composeapp.generated.resources.sora_400
import gunjan.composeapp.generated.resources.sora_600
import gunjan.composeapp.generated.resources.sora_700
import gunjan.composeapp.generated.resources.space_grotesk_400
import gunjan.composeapp.generated.resources.space_grotesk_600
import gunjan.composeapp.generated.resources.space_grotesk_700
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.FontResource

/*
 * Appearance options brought over from Lede (GPL-3.0, a fork of Read You via Brief You): the
 * AMOLED theme, glass looks, a font choice and animation speed. The values are Gunjan's own; the
 * set of choices follows Lede's Appearance screen.
 */

/** True while the theme is AMOLED black (Theme → AMOLED, or Background → AMOLED black in the dark theme). */
val LocalAmoled = staticCompositionLocalOf { false }

/**
 * Settings → User interface → Font. [LOOK] keeps each App look's own type (Poppins, the system
 * font, Inter Display); every other entry sets the whole app in that face. All bundled faces are
 * SIL Open Font License 1.1 (Google Fonts), static Regular / SemiBold / Bold cuts. Text in a script
 * a face lacks (Devanagari in most of them) falls back to the system font; Hind covers Hindi itself.
 */
enum class AppFont(
    val key: String,
    val label: String,
) {
    LOOK("LOOK", "Match the style"),
    SYSTEM("SYSTEM", "System font"),
    INTER("INTER", "Inter"),
    MANROPE("MANROPE", "Manrope"),
    DM_SANS("DM_SANS", "DM Sans"),
    NUNITO("NUNITO", "Nunito · rounded"),
    OUTFIT("OUTFIT", "Outfit"),
    PLUS_JAKARTA("PLUS_JAKARTA", "Plus Jakarta Sans"),
    LEXEND("LEXEND", "Lexend · easy reading"),
    FIGTREE("FIGTREE", "Figtree"),
    RUBIK("RUBIK", "Rubik · soft corners"),
    SPACE_GROTESK("SPACE_GROTESK", "Space Grotesk"),
    SORA("SORA", "Sora"),
    HIND("HIND", "Hind · made for Hindi"),
    LORA("LORA", "Lora · serif"),
    ;

    companion object {
        const val STORE_KEY = "app_font"

        fun fromKey(key: String?): AppFont = entries.firstOrNull { it.key == key } ?: LOOK
    }
}

val LocalAppFont = staticCompositionLocalOf { AppFont.LOOK }

/** The face for [font], or null for [AppFont.LOOK] (the App look decides). */
@Composable
internal fun appFontFamily(font: AppFont): FontFamily? =
    when (font) {
        AppFont.LOOK -> null
        AppFont.SYSTEM -> FontFamily.Default
        AppFont.INTER -> threeCuts(Res.font.inter_display_regular, Res.font.inter_display_semibold, Res.font.inter_display_bold)
        AppFont.MANROPE -> threeCuts(Res.font.manrope_400, Res.font.manrope_600, Res.font.manrope_700)
        AppFont.DM_SANS -> threeCuts(Res.font.dm_sans_400, Res.font.dm_sans_600, Res.font.dm_sans_700)
        AppFont.NUNITO -> threeCuts(Res.font.nunito_400, Res.font.nunito_600, Res.font.nunito_700)
        AppFont.OUTFIT -> threeCuts(Res.font.outfit_400, Res.font.outfit_600, Res.font.outfit_700)
        AppFont.PLUS_JAKARTA -> threeCuts(Res.font.plus_jakarta_sans_400, Res.font.plus_jakarta_sans_600, Res.font.plus_jakarta_sans_700)
        AppFont.LEXEND -> threeCuts(Res.font.lexend_400, Res.font.lexend_600, Res.font.lexend_700)
        AppFont.FIGTREE -> threeCuts(Res.font.figtree_400, Res.font.figtree_600, Res.font.figtree_700)
        AppFont.RUBIK -> threeCuts(Res.font.rubik_400, Res.font.rubik_600, Res.font.rubik_700)
        AppFont.SPACE_GROTESK -> threeCuts(Res.font.space_grotesk_400, Res.font.space_grotesk_600, Res.font.space_grotesk_700)
        AppFont.SORA -> threeCuts(Res.font.sora_400, Res.font.sora_600, Res.font.sora_700)
        AppFont.HIND -> threeCuts(Res.font.hind_400, Res.font.hind_600, Res.font.hind_700)
        AppFont.LORA -> threeCuts(Res.font.lora_400, Res.font.lora_600, Res.font.lora_700)
    }

/**
 * The face for the three source tabs' labels (My Music, Radio, YouTube). It is deliberately not the
 * app's own type, so the navigation reads as its own element: Space Grotesk, or Sora when the user
 * has set the whole app in Space Grotesk. Both SIL OFL 1.1, already bundled.
 */
@Composable
fun tabLabelFontFamily(): FontFamily =
    if (LocalAppFont.current == AppFont.SPACE_GROTESK) {
        threeCuts(Res.font.sora_400, Res.font.sora_600, Res.font.sora_700)
    } else {
        threeCuts(Res.font.space_grotesk_400, Res.font.space_grotesk_600, Res.font.space_grotesk_700)
    }

/** Regular for Normal and Medium, SemiBold for SemiBold, Bold for Bold and heavier. */
@Composable
private fun threeCuts(
    regular: FontResource,
    semiBold: FontResource,
    bold: FontResource,
): FontFamily =
    FontFamily(
        Font(regular, FontWeight.W400),
        Font(regular, FontWeight.W500),
        Font(semiBold, FontWeight.W600),
        Font(bold, FontWeight.W700),
        Font(bold, FontWeight.W800),
        Font(bold, FontWeight.W900),
    )

/**
 * Settings → User interface → Glass look, after Lede's glass presets. Each scales the glass's
 * blur, its darkening tint and its edge refraction; Glass strength still moves the whole look
 * between clear and frosted. [LIQUID] is the glass Gunjan had before this setting.
 */
enum class GlassLook(
    val key: String,
    val label: String,
    val blur: Float,
    val tint: Float,
    val lens: Float,
) {
    LIQUID("LIQUID", "Liquid · clear, bends the edges", 1f, 1f, 1f),
    SOFT("SOFT", "Soft · lightly misted, gentle edges", 0.75f, 0.8f, 0.7f),
    FROSTED("FROSTED", "Frosted · heavy blur, more tint", 1.6f, 1.25f, 0.85f),
    CRYSTAL("CRYSTAL", "Crystal · sharp and clear, strong refraction", 0.35f, 0.6f, 1.4f),
    ;

    companion object {
        const val STORE_KEY = "glass_look"

        fun fromKey(key: String?): GlassLook = entries.firstOrNull { it.key == key } ?: LIQUID
    }
}

/** Settings → User interface → Animation speed, after Lede's motion setting. Android only. */
enum class MotionSpeed(
    val key: String,
    val label: String,
) {
    SYSTEM("SYSTEM", "Follow system"),
    FULL("FULL", "Full · every animation at its own pace"),
    FAST("FAST", "Fast · animations at double speed"),
    OFF("OFF", "Off · no animations"),
    ;

    companion object {
        const val STORE_KEY = "motion_speed"

        fun fromKey(key: String?): MotionSpeed = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

/**
 * The duration scale every Compose animation in the app runs at. Android installs it in the
 * window's recomposer (MainActivity), which is where Compose reads [MotionDurationScale] from, so
 * one value speeds up or stops every animation, including those in dialogs and popups. 0 makes
 * animations jump to their end, as the system's own "Remove animations" does.
 */
object AppMotionScale : MotionDurationScale {
    var speed by mutableStateOf(MotionSpeed.SYSTEM)

    /** The system's animator duration scale, refreshed by the platform when the app comes back. */
    var systemScale by mutableFloatStateOf(1f)

    override val scaleFactor: Float
        get() =
            when (speed) {
                MotionSpeed.SYSTEM -> systemScale
                MotionSpeed.FULL -> 1f
                MotionSpeed.FAST -> 0.5f
                MotionSpeed.OFF -> 0f
            }
}

/**
 * Settings → Appearance → Corners. Scales every fixed corner in the app (cards, tiles, sheets,
 * Material's own shapes); pills and circles keep their shape, since those are half the height.
 */
enum class CornerStyle(
    val key: String,
    val label: String,
    val scale: Float,
) {
    ROUND("ROUND", "Round · Goonj's own", 1f),
    EXTRA("EXTRA", "Extra round · softer still", 1.35f),
    SUBTLE("SUBTLE", "Subtle · gently rounded", 0.55f),
    SQUARE("SQUARE", "Square · nearly sharp", 0.2f),
    ;

    companion object {
        const val STORE_KEY = "corner_style"

        fun fromKey(key: String?): CornerStyle = entries.firstOrNull { it.key == key } ?: ROUND
    }
}

/**
 * The corner scale every [appRounded] corner is cut at. A snapshot state, so a corner drawn in
 * composition redraws when it changes; [onScale] passes it on to the radio module's own copy.
 */
object AppCorners {
    var scale by mutableFloatStateOf(1f)
        private set

    var onScale: ((Float) -> Unit)? = null

    fun apply(style: CornerStyle) {
        if (scale == style.scale) return
        scale = style.scale
        onScale?.invoke(style.scale)
    }
}

/** A rounded corner of [size] at the chosen corner style. */
fun appRounded(size: androidx.compose.ui.unit.Dp): androidx.compose.foundation.shape.RoundedCornerShape =
    androidx.compose.foundation.shape.RoundedCornerShape(size * AppCorners.scale)

/**
 * Settings → Appearance → Layout. Compact draws everything about 10% smaller while text keeps its
 * size, so more fits on each screen; it works like a smaller display size that leaves text alone.
 */
enum class LayoutDensity(
    val key: String,
    val label: String,
    val factor: Float,
) {
    COMFORTABLE("COMFORTABLE", "Comfortable", 1f),
    COMPACT("COMPACT", "Compact · more on each screen, same text size", 0.9f),
    ;

    companion object {
        const val STORE_KEY = "layout_density"

        fun fromKey(key: String?): LayoutDensity = entries.firstOrNull { it.key == key } ?: COMFORTABLE
    }
}
