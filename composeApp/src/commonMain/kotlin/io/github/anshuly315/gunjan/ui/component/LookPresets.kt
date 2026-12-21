package io.github.anshuly315.gunjan.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.domain.manager.DataStoreManager
import io.github.anshuly315.gunjan.ui.theme.AppBackground
import io.github.anshuly315.gunjan.ui.theme.AppLook
import io.github.anshuly315.gunjan.ui.theme.GlassLook
import io.github.anshuly315.gunjan.ui.theme.typo

/**
 * One tap sets the style, background, glass and player layout together. Every part stays
 * adjustable on its own in the rows below; a preset is only a starting point.
 */
enum class LookPreset(
    val label: String,
    val summary: String,
    val look: AppLook,
    val background: AppBackground,
    val glass: Boolean,
    val glassLook: GlassLook,
    val player: String,
    val swatch: List<Color>,
) {
    GOONJ(
        "Goonj", "Warm colours, plain pages, Frosted player",
        AppLook.GUNJAN, AppBackground.PLAIN, false, GlassLook.LIQUID, DataStoreManager.NOW_PLAYING_STYLE_APPLE_MUSIC,
        listOf(Color(0xFFE8C26A), Color(0xFF2A2118)),
    ),
    GLASS(
        "Glass", "Frosted glass over the song's colours",
        AppLook.GUNJAN, AppBackground.SONG_GRADIENT, true, GlassLook.FROSTED, DataStoreManager.NOW_PLAYING_STYLE_APPLE_MUSIC,
        listOf(Color(0xFF9B8CFF), Color(0xFF4FB3C9)),
    ),
    MINIMAL(
        "Minimal", "Calm greys, no glows, Classic player",
        AppLook.ERHU, AppBackground.FLAT, false, GlassLook.LIQUID, DataStoreManager.NOW_PLAYING_STYLE_SPOTIFY,
        listOf(Color(0xFF8A8A8A), Color(0xFF2B2B2B)),
    ),
    AMOLED(
        "AMOLED", "Pure black, one accent colour, dark theme",
        AppLook.ZENITH, AppBackground.AMOLED, false, GlassLook.LIQUID, DataStoreManager.NOW_PLAYING_STYLE_SPOTIFY,
        listOf(Color(0xFF000000), Color(0xFF000000)),
    ),
    ;

    fun matches(look: AppLook, background: AppBackground, glass: Boolean, player: String) =
        look == this.look && background == this.background && glass == this.glass && player == this.player
}

@Composable
fun LookPresetsRow(
    current: LookPreset?,
    onApply: (LookPreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text("Quick looks", style = typo().titleSmall, color = MaterialTheme.colorScheme.onSurface)
        Text(
            current?.summary ?: "Pick one to start from; every part can still be changed below",
            style = typo().bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LookPreset.entries.forEach { preset ->
                val on = preset == current
                val shape = io.github.anshuly315.gunjan.ui.theme.appRounded(14.dp)
                Column(
                    Modifier
                        .weight(1f)
                        .clip(shape)
                        .border(
                            if (on) 2.dp else 1.dp,
                            if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                            shape,
                        ).clickable(role = Role.RadioButton) { onApply(preset) }
                        .semantics {
                            selected = on
                            contentDescription = "${preset.label} look: ${preset.summary}"
                        }.padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(io.github.anshuly315.gunjan.ui.theme.appRounded(9.dp))
                            .background(Brush.linearGradient(preset.swatch))
                            .border(1.dp, Color.White.copy(alpha = 0.12f), io.github.anshuly315.gunjan.ui.theme.appRounded(9.dp)),
                    )
                    Spacer(Modifier.height(6.dp))
                    // Shrinks to fit rather than clipping at a large system text size.
                    val labelStyle = typo().labelMedium
                    androidx.compose.foundation.text.BasicText(
                        preset.label,
                        style =
                            labelStyle.copy(
                                fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                                color = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            ),
                        maxLines = 1,
                        autoSize =
                            androidx.compose.foundation.text.TextAutoSize.StepBased(
                                minFontSize = 8.sp,
                                maxFontSize = labelStyle.fontSize,
                            ),
                    )
                }
            }
        }
    }
}
