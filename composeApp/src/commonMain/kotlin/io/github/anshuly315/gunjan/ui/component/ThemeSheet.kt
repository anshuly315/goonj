package io.github.anshuly315.gunjan.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maxrave.domain.manager.DataStoreManager
import gunjan.composeapp.generated.resources.Res
import gunjan.composeapp.generated.resources.animated_artwork_info
import gunjan.composeapp.generated.resources.cancel
import gunjan.composeapp.generated.resources.change
import gunjan.composeapp.generated.resources.custom_color
import gunjan.composeapp.generated.resources.enable_animated_artwork
import gunjan.composeapp.generated.resources.enable_liquid_glass_effect
import gunjan.composeapp.generated.resources.enable_liquid_glass_effect_description
import gunjan.composeapp.generated.resources.lyrics_style
import gunjan.composeapp.generated.resources.lyrics_style_apple_music
import gunjan.composeapp.generated.resources.lyrics_style_classic
import gunjan.composeapp.generated.resources.now_playing_style
import gunjan.composeapp.generated.resources.now_playing_style_apple_music
import gunjan.composeapp.generated.resources.now_playing_style_erhu_cards
import gunjan.composeapp.generated.resources.now_playing_style_m3_expressive
import gunjan.composeapp.generated.resources.now_playing_style_spotify
import gunjan.composeapp.generated.resources.requires_android_12
import gunjan.composeapp.generated.resources.theme_color
import gunjan.composeapp.generated.resources.theme_color_custom
import gunjan.composeapp.generated.resources.theme_color_default
import gunjan.composeapp.generated.resources.theme_color_wallpaper
import gunjan.composeapp.generated.resources.theme_mode_dark
import gunjan.composeapp.generated.resources.theme_mode_light
import gunjan.composeapp.generated.resources.theme_mode_system
import io.github.anshuly315.gunjan.Platform
import io.github.anshuly315.gunjan.expect.ui.isLyricsBlurSupported
import io.github.anshuly315.gunjan.expect.ui.isWallpaperDynamicColorSupported
import io.github.anshuly315.gunjan.getPlatform
import io.github.anshuly315.gunjan.ui.screen.player.PLAYER_COVER_ZOOM_KEY
import io.github.anshuly315.gunjan.ui.screen.player.PlayerGestureSettings
import io.github.anshuly315.gunjan.ui.theme.AppBackground
import io.github.anshuly315.gunjan.ui.theme.AppFont
import io.github.anshuly315.gunjan.ui.theme.AppLook
import io.github.anshuly315.gunjan.ui.theme.CornerStyle
import io.github.anshuly315.gunjan.ui.theme.GlassLook
import io.github.anshuly315.gunjan.ui.theme.LayoutDensity
import io.github.anshuly315.gunjan.ui.theme.MotionSpeed
import io.github.anshuly315.gunjan.ui.theme.PLAYER_TITLE_SCROLL_KEY
import io.github.anshuly315.gunjan.ui.theme.appRounded
import io.github.anshuly315.gunjan.ui.theme.parseThemeColorHex
import io.github.anshuly315.gunjan.ui.theme.typo
import io.github.anshuly315.gunjan.viewModel.SharedViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/** The settings that open as a sheet over whatever is on screen instead of living in All settings. */
enum class SettingsSheet(val title: String, val summary: String, private val words: String) {
    THEME(
        "Theme",
        "Colours, background, fonts, glass and the player",
        "theme appearance look style colour color dark light amoled background font corners layout glass animation speed " +
            "now playing player layout lyrics style animated artwork scroll long titles cover zoom gesture double tap long press",
    ),
    SOUND(
        "Equalizer",
        "Bands, presets, tone, delay, reverb and 8D",
        "equalizer equaliser eq effects bands preset tone stereo bass treble balance mono limiter delay echo reverb 8d system equalizer",
    ),
    ;

    /** Every typed word has to begin one of this sheet's words. */
    fun matches(query: String): Boolean {
        val typed = query.trim().lowercase().split(' ').filter { it.isNotBlank() }
        val known = words.split(' ')
        return typed.isNotEmpty() && typed.all { t -> known.any { it.startsWith(t) } }
    }
}

/** Which settings sheet is open. One host in App draws it, so any page can open one. */
object SettingsSheets {
    var open by mutableStateOf<SettingsSheet?>(null)

    /** Opens the sheet that holds the setting called [name], or answers false: it is in All settings. */
    fun openFor(name: String?): Boolean {
        open =
            when (name) {
                "Theme", "Player layout", "Animated artwork", "Glass effect", "Font" -> SettingsSheet.THEME
                "Equalizer", "Delay" -> SettingsSheet.SOUND
                else -> return false
            }
        return true
    }
}

@Composable
fun SettingsSheetsHost() {
    when (SettingsSheets.open) {
        SettingsSheet.THEME -> ThemeSheet { SettingsSheets.open = null }
        SettingsSheet.SOUND -> PlayerEffectsSheet(onDismiss = { SettingsSheets.open = null })
        null -> Unit
    }
}

/**
 * Everything about how Goonj looks, in two parts: the app and the player. Each choice applies the
 * moment it is tapped, so the sheet itself shows the result.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSheet(onDismiss: () -> Unit) {
    var player by rememberSaveable { mutableStateOf(false) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Theme",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)).padding(4.dp),
            ) {
                listOf(false to "App", true to "Player").forEach { (isPlayer, label) ->
                    val on = player == isPlayer
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (on) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable(role = Role.Tab) { player = isPlayer }
                            .semantics { selected = on }
                            .padding(horizontal = 20.dp, vertical = 9.dp),
                    ) {
                        Text(
                            label,
                            color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
        androidx.compose.runtime.key(player) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (player) PlayerThemeOptions() else AppThemeOptions()
            }
        }
    }
}

@Composable
private fun AppThemeOptions(
    shared: SharedViewModel = koinInject(),
    store: DataStoreManager = koinInject(),
) {
    val scope = rememberCoroutineScope()
    val themeMode by remember { shared.getThemeMode() }.collectAsStateWithLifecycle(DataStoreManager.THEME_MODE_DARK)
    val colorSource by remember { shared.getThemeColorSource() }.collectAsStateWithLifecycle(DataStoreManager.THEME_COLOR_DEFAULT)
    val customHex by remember { shared.getCustomThemeColor() }.collectAsStateWithLifecycle(DataStoreManager.DEFAULT_THEME_COLOR_HEX)
    val look by remember { shared.getAppLook() }.collectAsStateWithLifecycle(AppLook.GUNJAN)
    val background by remember { shared.getAppBackground() }.collectAsStateWithLifecycle(AppBackground.PLAIN)
    val font by remember { shared.getAppFont() }.collectAsStateWithLifecycle(AppFont.LOOK)
    val corners by remember { shared.getCornerStyle() }.collectAsStateWithLifecycle(CornerStyle.ROUND)
    val density by remember { shared.getLayoutDensity() }.collectAsStateWithLifecycle(LayoutDensity.COMFORTABLE)
    val glassStored by store.enableLiquidGlass.collectAsStateWithLifecycle(DataStoreManager.FALSE)
    val glass = glassStored == DataStoreManager.TRUE
    val playerStyle by remember { shared.getNowPlayingStyle() }.collectAsStateWithLifecycle(DataStoreManager.NOW_PLAYING_STYLE_APPLE_MUSIC)
    var pickColor by rememberSaveable { mutableStateOf(false) }

    fun setGlass(on: Boolean) {
        scope.launch { store.setEnableLiquidGlass(on) }
    }

    ThemeCard {
        LookPresetsRow(
            current = LookPreset.entries.firstOrNull { it.matches(look, background, glass, playerStyle) },
            onApply = { preset ->
                shared.setAppLook(preset.look)
                shared.setAppBackground(preset.background)
                setGlass(preset.glass)
                if (preset.glass) shared.setGlassLook(preset.glassLook)
                shared.setNowPlayingStyle(preset.player)
                // Pure black only shows on the dark theme.
                if (preset == LookPreset.AMOLED && themeMode == DataStoreManager.THEME_MODE_LIGHT) {
                    shared.setThemeMode(DataStoreManager.THEME_MODE_DARK)
                }
            },
        )
    }
    ThemeCard {
        ThemeChoice(
            title = "Light or dark",
            options =
                listOf(
                    DataStoreManager.THEME_MODE_SYSTEM to stringResource(Res.string.theme_mode_system),
                    DataStoreManager.THEME_MODE_LIGHT to stringResource(Res.string.theme_mode_light),
                    DataStoreManager.THEME_MODE_DARK to stringResource(Res.string.theme_mode_dark),
                    DataStoreManager.THEME_MODE_AMOLED to "AMOLED black",
                ),
            current = themeMode,
            onPick = shared::setThemeMode,
        )
        ThemeChoice(
            title = stringResource(Res.string.theme_color),
            options =
                buildList {
                    add(DataStoreManager.THEME_COLOR_DEFAULT to stringResource(Res.string.theme_color_default))
                    if (isWallpaperDynamicColorSupported()) {
                        add(DataStoreManager.THEME_COLOR_WALLPAPER to stringResource(Res.string.theme_color_wallpaper))
                    }
                    add(DataStoreManager.THEME_COLOR_ARTWORK to "Playing song")
                    add(DataStoreManager.THEME_COLOR_ARTWORK_GRADIENT to "Song gradient")
                    add(DataStoreManager.THEME_COLOR_CUSTOM to stringResource(Res.string.theme_color_custom))
                },
            current = colorSource,
            onPick = {
                shared.setThemeColorSource(it)
                if (it == DataStoreManager.THEME_COLOR_CUSTOM) pickColor = true
            },
        )
        if (colorSource == DataStoreManager.THEME_COLOR_CUSTOM) {
            Row(
                Modifier.fillMaxWidth().clickable { pickColor = true }.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(Res.string.custom_color),
                    style = typo().labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Text("#${customHex.takeLast(6)}", style = typo().bodySmall)
                Box(
                    Modifier.padding(start = 12.dp).size(28.dp).clip(CircleShape).background(parseThemeColorHex(customHex) ?: Color.Gray),
                )
            }
        }
        ThemeChoice(
            title = "Style",
            options =
                listOf(
                    AppLook.GUNJAN to "Goonj · colours from your theme",
                    AppLook.ERHU to "Graphite · calm greys, no colour",
                    AppLook.ZENITH to "Midnight · plain pages with one accent colour",
                ),
            current = look,
            onPick = shared::setAppLook,
        )
        ThemeChoice(
            title = "Background",
            options =
                listOf(
                    AppBackground.PLAIN to "Plain · the theme's page colour",
                    AppBackground.SONG_GRADIENT to "Song gradient · from the playing song's colours",
                    AppBackground.ACCENT_GRADIENT to "Accent gradient · from the theme colour",
                    AppBackground.AMOLED to "AMOLED black · pure black pages, tabs and sheets (dark theme)",
                    AppBackground.FLAT to "Flat · no colour glows on My Music, Radio and YouTube",
                ),
            current = background,
            onPick = shared::setAppBackground,
        )
    }
    ThemeCard {
        ThemeChoice("Font", AppFont.entries.map { it to it.label }, font, oneLine = true, onPick = shared::setAppFont)
        ThemeChoice("Corners", CornerStyle.entries.map { it to it.label }, corners, onPick = shared::setCornerStyle)
        ThemeChoice("Layout", LayoutDensity.entries.map { it to it.label }, density, onPick = shared::setLayoutDensity)
        if (getPlatform() == Platform.Android) {
            val motion by remember { shared.getMotionSpeed() }.collectAsStateWithLifecycle(MotionSpeed.SYSTEM)
            ThemeChoice("Animation speed", MotionSpeed.entries.map { it to it.label }, motion, onPick = shared::setMotionSpeed)
        }
    }
    ThemeCard {
        SettingItem(
            title = stringResource(Res.string.enable_liquid_glass_effect),
            subtitle = stringResource(Res.string.enable_liquid_glass_effect_description),
            smallSubtitle = true,
            switch = (glass to ::setGlass),
        )
        if (glass) {
            val glassLook by remember { shared.getGlassLook() }.collectAsStateWithLifecycle(GlassLook.LIQUID)
            ThemeChoice("Glass look", GlassLook.entries.map { it to it.label }, glassLook, onPick = shared::setGlassLook)
            val stored by remember { shared.getGlassStrength() }.collectAsStateWithLifecycle(0.5f)
            var strength by remember(stored) { mutableFloatStateOf(stored) }
            ChoiceHeading("Glass strength", "${(strength * 100).toInt()}% · from clear to frosted")
            Slider(
                value = strength,
                onValueChange = {
                    strength = it
                    GlassTuning.strength = it
                },
                onValueChangeFinished = { shared.setGlassStrength(strength) },
                modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp).semantics { contentDescription = "Glass strength" },
            )
        }
    }
    if (pickColor) CustomColorDialog(customHex, shared) { pickColor = false }
}

@Composable
private fun PlayerThemeOptions(
    shared: SharedViewModel = koinInject(),
    store: DataStoreManager = koinInject(),
) {
    val scope = rememberCoroutineScope()
    val style by remember { shared.getNowPlayingStyle() }.collectAsStateWithLifecycle(DataStoreManager.NOW_PLAYING_STYLE_APPLE_MUSIC)
    val lyricsStyle by remember { shared.getLyricsStyle() }.collectAsStateWithLifecycle(DataStoreManager.LYRICS_STYLE_CLASSIC)
    val animatedArtwork by store.amAnimatedArtwork.collectAsStateWithLifecycle(DataStoreManager.FALSE)
    val titleScroll by remember { store.getString(PLAYER_TITLE_SCROLL_KEY) }.collectAsStateWithLifecycle(null)
    val coverZoom by remember { store.getString(PLAYER_COVER_ZOOM_KEY) }.collectAsStateWithLifecycle(null)
    // The blur these two are built on does nothing below Android 12, so the option says so.
    val requiresAndroid12 = " · " + stringResource(Res.string.requires_android_12)

    ThemeCard {
        ThemeChoice(
            title = stringResource(Res.string.now_playing_style),
            options =
                listOf(
                    DataStoreManager.NOW_PLAYING_STYLE_SPOTIFY to stringResource(Res.string.now_playing_style_spotify),
                    DataStoreManager.NOW_PLAYING_STYLE_M3_EXPRESSIVE to stringResource(Res.string.now_playing_style_m3_expressive),
                    DataStoreManager.NOW_PLAYING_STYLE_APPLE_MUSIC to stringResource(Res.string.now_playing_style_apple_music) + requiresAndroid12,
                    DataStoreManager.NOW_PLAYING_STYLE_ERHU_CARDS to stringResource(Res.string.now_playing_style_erhu_cards),
                ),
            // The old separate Glass style is the Cards style's blurred background now.
            current = if (style == DataStoreManager.NOW_PLAYING_STYLE_ERHU_GLASS) DataStoreManager.NOW_PLAYING_STYLE_ERHU_CARDS else style,
            onPick = shared::setNowPlayingStyle,
        )
        if (isLyricsBlurSupported()) {
            ThemeChoice(
                title = stringResource(Res.string.lyrics_style),
                options =
                    listOf(
                        DataStoreManager.LYRICS_STYLE_CLASSIC to stringResource(Res.string.lyrics_style_classic),
                        DataStoreManager.LYRICS_STYLE_APPLE_MUSIC to stringResource(Res.string.lyrics_style_apple_music),
                    ),
                current = lyricsStyle,
                onPick = shared::setLyricsStyle,
            )
        }
    }
    ThemeCard {
        SettingItem(
            title = stringResource(Res.string.enable_animated_artwork),
            subtitle = stringResource(Res.string.animated_artwork_info),
            smallSubtitle = true,
            switch = ((animatedArtwork == DataStoreManager.TRUE) to { on: Boolean -> scope.launch { store.setAMAnimatedArtwork(on) } }),
        )
        SettingItem(
            title = "Cover zooms with play",
            subtitle = "The cover grows a little when the song plays and shrinks back when it stops",
            smallSubtitle = true,
            switch = ((coverZoom != "false") to { on: Boolean -> scope.launch { store.putString(PLAYER_COVER_ZOOM_KEY, on.toString()) } }),
        )
        SettingItem(
            title = "Scroll long titles",
            subtitle = "A song title too long for the player scrolls slowly while the song plays, then rests for 30 seconds",
            smallSubtitle = true,
            switch = ((titleScroll != "false") to { on: Boolean -> scope.launch { store.putString(PLAYER_TITLE_SCROLL_KEY, on.toString()) } }),
        )
    }
    // What a double tap and a long press on the open player do.
    ThemeCard { PlayerGestureSettings() }
}

@Composable
internal fun ThemeCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(appRounded(20.dp))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            .padding(vertical = 4.dp),
        content = content,
    )
}

@Composable
private fun ChoiceHeading(title: String, note: String?) {
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
        Text(title, style = typo().labelMedium, color = MaterialTheme.colorScheme.onSurface)
        if (note != null) Text(note, style = typo().bodySmall, modifier = Modifier.padding(top = 2.dp))
    }
}

/**
 * One choice as a set of chips, applied on tap. A label may read "Name · what it does": the chip
 * carries the name, and the line under the title explains the one in use.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun <T> ThemeChoice(
    title: String,
    options: List<Pair<T, String>>,
    current: T,
    oneLine: Boolean = false,
    onPick: (T) -> Unit,
) {
    val now = options.firstOrNull { it.first == current }?.second.orEmpty()
    ChoiceHeading(title, now.substringAfter(" · ", "").takeIf { it.isNotEmpty() }?.replaceFirstChar { it.uppercase() })
    val chips: @Composable () -> Unit = {
        options.forEach { (value, label) ->
            FilterChip(
                selected = value == current,
                onClick = { if (value != current || value == DataStoreManager.THEME_COLOR_CUSTOM) onPick(value) },
                label = { Text(label.substringBefore(" · "), fontFamily = typo().labelMedium.fontFamily) },
                shape = RoundedCornerShape(50),
                colors =
                    FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                border = null,
            )
        }
    }
    if (oneLine) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) { chips() }
    } else {
        FlowRow(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) { chips() }
    }
}

/** Eight ready-made accents and a hex field. */
@Composable
private fun CustomColorDialog(
    current: String,
    shared: SharedViewModel,
    onDismiss: () -> Unit,
) {
    val presets =
        listOf(
            "1ED760" to "Green",
            "FF5500" to "Orange",
            "FA243C" to "Rose",
            "FF0000" to "Red",
            "A238FF" to "Violet",
            "3668FF" to "Blue",
            "FFA200" to "Amber",
            "1DA0C3" to "Teal",
        )
    var pendingHex by rememberSaveable { mutableStateOf(current.takeLast(6)) }
    val parsed = parseThemeColorHex(pendingHex)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.custom_color), style = typo().titleSmall) },
        text = {
            Column {
                presets.chunked(4).forEach { row ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        row.forEach { (hex, name) ->
                            val on = pendingHex.equals(hex, ignoreCase = true)
                            Column(
                                Modifier.weight(1f).clip(appRounded(12.dp)).clickable { pendingHex = hex }.padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(parseThemeColorHex(hex) ?: Color.Gray)
                                        .border(
                                            width = if (on) 3.dp else 0.dp,
                                            color = if (on) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = CircleShape,
                                        ),
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    name,
                                    style = typo().bodySmall,
                                    color = if (on) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                TextField(
                    value = pendingHex,
                    onValueChange = { pendingHex = it.removePrefix("#").take(8).uppercase() },
                    label = { Text("HEX") },
                    prefix = { Text("#") },
                    singleLine = true,
                    isError = parsed == null,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = parsed != null,
                onClick = {
                    shared.setCustomThemeColor("FF${pendingHex.takeLast(6).uppercase()}")
                    shared.setThemeColorSource(DataStoreManager.THEME_COLOR_CUSTOM)
                    onDismiss()
                },
            ) { Text(stringResource(Res.string.change)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) } },
    )
}
