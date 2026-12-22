package io.github.anshuly315.gunjan.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.anshuly315.gunjan.Platform
import io.github.anshuly315.gunjan.extension.greyScale
import io.github.anshuly315.gunjan.getPlatform
import io.github.anshuly315.gunjan.ui.theme.LocalIsDarkTheme
import io.github.anshuly315.gunjan.ui.theme.typo
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.size
import io.github.anshuly315.gunjan.ui.icon.Layers
import io.github.anshuly315.gunjan.ui.icon.Album
import io.github.anshuly315.gunjan.ui.icon.Radio
import io.github.anshuly315.gunjan.ui.icon.PlayArrow
import io.github.anshuly315.gunjan.ui.icon.Tune
import io.github.anshuly315.gunjan.ui.icon.Lyrics
import io.github.anshuly315.gunjan.ui.icon.SmartDisplay
import io.github.anshuly315.gunjan.ui.icon.Download
import io.github.anshuly315.gunjan.ui.icon.MusicNote
import io.github.anshuly315.gunjan.ui.icon.FastForward
import io.github.anshuly315.gunjan.ui.icon.TipsAndUpdates
import io.github.anshuly315.gunjan.ui.icon.Groups
import io.github.anshuly315.gunjan.ui.icon.RssFeed
import io.github.anshuly315.gunjan.ui.icon.History
import io.github.anshuly315.gunjan.ui.icon.DownloadForOffline
import io.github.anshuly315.gunjan.ui.icon.Smartphone
import io.github.anshuly315.gunjan.ui.icon.Sync
import io.github.anshuly315.gunjan.ui.icon.Sensors
import io.github.anshuly315.gunjan.ui.icon.Info
import io.github.anshuly315.gunjan.ui.icon.LogoDev
import io.github.anshuly315.gunjan.ui.icon.Settings
import io.github.anshuly315.gunjan.ui.icon.Search
import io.github.anshuly315.gunjan.ui.icon.ArrowForwardIos
import io.github.anshuly315.gunjan.ui.icon.SimpIcons
import androidx.compose.ui.semantics.clearAndSetSemantics

@Composable
fun SettingItem(
    title: String = "Title",
    subtitle: String = "Subtitle",
    smallSubtitle: Boolean = false,
    isEnable: Boolean = true,
    onClick: (() -> Unit)? = null,
    switch: Pair<Boolean, ((Boolean) -> Unit)>? = null,
    otherView: @Composable (() -> Unit)? = null,
) {
    // isEnable only greys the row out; it deliberately writes nothing.
    //
    // There used to be an onDisable callback fired from a LaunchedEffect(isEnable) here, to clear a
    // login-gated child flag when its gate went false (#2157, #2064). It was wrong twice over. The
    // gate is a StateFlow filled asynchronously from DataStore, so the FIRST composition always sees
    // its "not loaded yet" value and read it as "signed out" — sync_follow_to_youtube was erased on
    // every visit to Settings. And it only ever ran if the user opened Settings and scrolled to the
    // row at all, so it could not do the job it existed for. Clearing a child flag now belongs to the
    // logout that invalidates it (SettingsViewModel: setSpotifyLogIn, logOutDiscord, logOutLastfm,
    // setUsedAccount, logOutAllYouTube, setAIApiKey), which is a real event and cannot misfire.
    // Settings search: while a query is typed, a row that does not match draws nothing, and a
    // matching one tells its group so the group can show itself.
    val query = SettingsSearch.query.trim()
    val group = LocalGroupSearch.current
    // A row outside a group is on a sheet, which the Settings search does not filter.
    if (query.isNotEmpty() && group != null) {
        val hit = group.titleMatches || title.contains(query, true) || subtitle.contains(query, true)
        // Keyed on the group too: each keystroke gives the group a fresh GroupSearch, and a row that
        // matched before and still matches must report itself to the new one, or the group sees no
        // match and hides. ("Normalise" typed letter by letter found nothing, 2026-12-19.)
        DisposableEffect(hit, title, group) {
            if (hit) group.matched.put(title, Unit)
            onDispose { group.matched.remove(title) }
        }
        if (!hit) return
    }
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    // The disabled colour the sheets use (SurfaceDarkColors.disabled). TextStyle.greyScale() alone
    // left a disabled title as bright as an enabled one, because the title passes its own colour,
    // and an enabled subtitle is already grey.
    val disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
    Box(
        Modifier
            // Rows separate themselves: a hairline along the top, from where the text starts to the
            // card's far edge (mirrored right-to-left). SettingGroup leaves the first row's undrawn,
            // so a row hidden by a condition never leaves a stray line at the top of the card.
            .drawBehind {
                val y = SettingDividerThickness.toPx() / 2
                val inset = SettingRowPaddingHorizontal.toPx()
                val rtl = layoutDirection == LayoutDirection.Rtl
                drawLine(
                    color = dividerColor,
                    start = Offset(if (rtl) 0f else inset, y),
                    end = Offset(if (rtl) size.width - inset else size.width, y),
                    strokeWidth = SettingDividerThickness.toPx(),
                )
            }.then(
                if (onClick != null && isEnable) {
                    Modifier.clickable { onClick.invoke() }
                } else if (switch != null && isEnable) {
                    // A switch row toggles as one control, so TalkBack reads the title with its
                    // on/off state, and the whole row is the touch target, not only the switch.
                    Modifier.toggleable(
                        value = switch.first,
                        role = androidx.compose.ui.semantics.Role.Switch,
                        onValueChange = { switch.second.invoke(it) },
                    )
                } else {
                    Modifier
                },
            ).then(
                if (!isEnable) {
                    Modifier.greyScale()
                } else {
                    Modifier
                },
            ),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = 12.dp,
                        horizontal = SettingRowPaddingHorizontal,
                    ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = title,
                    style = typo().labelMedium,
                    color = if (isEnable) MaterialTheme.colorScheme.onSurface else disabledContentColor,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = if (smallSubtitle) typo().bodySmall else typo().bodyMedium,
                    color = if (isEnable) Color.Unspecified else disabledContentColor,
                    // No maxLines: with a cap and no overflow set, Compose defaults to Clip and cut
                    // the second line through the middle of the glyphs, with no ellipsis to show
                    // anything was missing. A settings list scrolls vertically anyway, and these
                    // descriptions are translated — German and Vietnamese run longer than the
                    // English they were sized against, so any fixed cap just moves the problem to
                    // another language.
                )

                otherView?.let {
                    Spacer(Modifier.height(16.dp))
                    it.invoke()
                }
            }
            if (switch != null) {
                Spacer(Modifier.width(10.dp))
                val rowToggles = onClick == null
                Switch(
                    modifier =
                        Modifier.wrapContentWidth().then(
                            if (rowToggles) Modifier else Modifier.semantics { contentDescription = title },
                        ),
                    checked = switch.first,
                    onCheckedChange =
                        if (rowToggles) {
                            null
                        } else {
                            { switch.second.invoke(it) }
                        },
                    enabled = isEnable,
                )
            }
        }
    }
}

/**
 * One group of the Settings screen, laid out the way Apple Music groups its settings: a small
 * header above, the rows on one rounded card, and an optional note under the card ([footer]).
 */
/** Which part of the app a settings group belongs to. */
enum class SettingsScope(val label: String) {
    Local("My Music"),
    Radio("Radio"),
    YouTube("YouTube"),
    General("General"),
}

/** What the Settings screen is filtering by: the typed query and the chosen part of the app. */
object SettingsSearch {
    var query by mutableStateOf("")
    var scope by mutableStateOf<SettingsScope?>(null)

    /** The group open as its own page, by title; null shows the list of groups. */
    var page by mutableStateOf<String?>(null)
}

internal class GroupSearch(val titleMatches: Boolean) {
    val matched = mutableStateMapOf<String, Unit>()
}

internal val LocalGroupSearch = compositionLocalOf<GroupSearch?> { null }

/** The search box and the Local / Radio / YouTube / General filter at the top of Settings. */
@Composable
fun SettingsSearchBar(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(top = 8.dp)) {
        OutlinedTextField(
            value = SettingsSearch.query,
            onValueChange = { SettingsSearch.query = it },
            placeholder = { Text("Search settings") },
            singleLine = true,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth(),
            // The tabs' frosted search pill rather than a bare outline.
            leadingIcon = { Icon(SimpIcons.Search, null, modifier = Modifier.size(20.dp)) },
            colors =
                androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                    focusedContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                    focusedBorderColor = Color(0xFF9B8CFF).copy(alpha = 0.7f),
                ),
            trailingIcon = {
                if (SettingsSearch.query.isNotEmpty()) {
                    Text(
                        "✕",
                        modifier = Modifier.clickable { SettingsSearch.query = "" }.clearAndSetSemantics { contentDescription = "Clear search" }.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            },
        )
        LazyRow(
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 8.dp),
        ) {
            item {
                FilterChip(
                    selected = SettingsSearch.scope == null,
                    onClick = { SettingsSearch.scope = null },
                    label = { Text("All") },
                    shape = RoundedCornerShape(50),
                    colors =
                        androidx.compose.material3.FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                            selectedContainerColor = Color(0xFF9B8CFF).copy(alpha = 0.3f),
                        ),
                    border = null,
                )
            }
            SettingsScope.values().forEach { sc ->
                item {
                    FilterChip(
                        selected = SettingsSearch.scope == sc,
                        onClick = { SettingsSearch.scope = if (SettingsSearch.scope == sc) null else sc },
                        label = { Text(sc.label) },
                        shape = RoundedCornerShape(50),
                        colors =
                            androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                                selectedContainerColor = Color(0xFF9B8CFF).copy(alpha = 0.3f),
                            ),
                        border = null,
                    )
                }
            }
        }
    }
}

/**
 * Theme and Equalizer are sheets, not Settings pages, so Settings lists neither. Searching for
 * something they hold still leads there. Desktop has no Quick settings, so it always shows both.
 */
@Composable
fun SettingsSheetShortcuts() {
    val desktop = getPlatform() == Platform.Desktop && SettingsSearch.query.isBlank()
    SettingsSheet.entries.filter { desktop || it.matches(SettingsSearch.query) }.forEach { sheet ->
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .clip(io.github.anshuly315.gunjan.ui.theme.appRounded(22.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                .clickable { SettingsSheets.open = sheet }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                if (sheet == SettingsSheet.THEME) SimpIcons.Layers else SimpIcons.Tune,
                null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
            )
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(sheet.title, style = typo().titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(sheet.summary, style = typo().bodySmall)
            }
            Icon(SimpIcons.ArrowForwardIos, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
        }
    }
}

/**
 * One group of the Settings screen, laid out the way Apple Music groups its settings: a small
 * header above, the rows on one rounded card, and an optional note under the card ([footer]).
 * The header folds the group away (tap it); a search opens every group that has a match.
 */
@Composable
fun SettingGroup(
    title: String,
    modifier: Modifier = Modifier,
    scope: SettingsScope = SettingsScope.General,
    collapsible: Boolean = true,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cardColor = settingGroupColor()
    val query = SettingsSearch.query.trim()
    val searching = query.isNotEmpty()
    val chosen = SettingsSearch.scope
    val groupSearch = remember(query, title) { GroupSearch(title.contains(query, true)) }
    // A group opens as a page of its own, the way iOS Settings does: the list shows only the
    // groups' tiles, and tapping one shows that group alone under a back button.
    val page = SettingsSearch.page
    val onPage = collapsible && page != null && !searching
    if (onPage && page != title) return
    val pageOpen = onPage && page == title
    val open = !collapsible || searching || pageOpen
    val inScope = pageOpen || chosen == null || chosen == scope
    if (!inScope) return
    val hide = searching && !groupSearch.titleMatches && groupSearch.matched.isEmpty()
    // Groups sit in sections, joined like the rows of one list: big corners on the outside of a
    // section, small ones where two groups meet. A search or a scope chip breaks the sections up,
    // so then every group stands alone and no headings show.
    val filtering = searching || chosen != null || pageOpen
    val placed = remember(title, filtering) { if (filtering) null else settingSectionPlace(title) }
    val spot = placed?.second ?: SectionSpot.Alone
    Column(
        modifier
            .fillMaxWidth()
            .then(
                if (hide) {
                    Modifier.layout { measurable, constraints ->
                        measurable.measure(constraints)
                        layout(0, 0) {}
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        // Each group opens from a tile in the tabs' style: a lit disc in the group's own colour,
        // its name, and a chevron that turns as it opens.
        if (!hide && placed != null && (spot == SectionSpot.First || spot == SectionSpot.Alone)) {
            SettingSectionHeading(placed.first)
        }
        val (groupIcon, groupTint) = settingGroupLook(title)
        val dark = LocalIsDarkTheme.current
        // On its own page the group's name is the page title, so the tile is not drawn.
        if (!pageOpen) Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = if (open) 8.dp else 2.dp)
                .clip(sectionShape(spot, open))
                .background(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        listOf(groupTint.copy(alpha = SoftTint.wash(dark)), MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f)),
                    ),
                ).border(
                    1.dp,
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = if (dark) 0.14f else 0.6f), Color.White.copy(alpha = if (dark) 0.04f else 0.2f)),
                    ),
                    sectionShape(spot, open),
                ).clickable(enabled = !searching && collapsible) { SettingsSearch.page = title }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(SoftTint.disc(groupTint, dark)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(groupIcon, null, tint = SoftTint.glyph(groupTint, dark), modifier = Modifier.size(20.dp))
            }
            Text(
                text = title,
                style = typo().titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f).padding(start = 14.dp),
            )
            if (!searching && collapsible) {
                Icon(
                    SimpIcons.ArrowForwardIos,
                    contentDescription = "Open",
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        if (open) {
            CompositionLocalProvider(LocalGroupSearch provides groupSearch) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(settingGroupShape())
                            .background(cardColor.copy(alpha = 0.5f))
                            .drawWithContent {
                                // The first row's hairline would sit on the card's own edge, so that strip is
                                // left undrawn. Clipped rather than painted over: the card is translucent.
                                clipRect(top = SettingDividerThickness.toPx()) { this@drawWithContent.drawContent() }
                            },
                    content = content,
                )
            }
            if (footer != null && !searching) {
                Box(Modifier.padding(start = SettingRowPaddingHorizontal, end = SettingRowPaddingHorizontal, top = 8.dp)) {
                    footer()
                }
            }
            androidx.compose.foundation.layout.Spacer(Modifier.height(14.dp))
        }
    }
}

internal enum class SectionSpot { Alone, First, Middle, Last }

private class SettingSection(val name: String, val caption: String?, val members: List<String>)

// The order here is the order on the page. A group missing on this platform or build is left out
// before positions are worked out, so the section still has a first and a last.
private val SettingSections =
    listOf(
        SettingSection("Your music", null, listOf("local music", "radio")),
        SettingSection("Listening", null, listOf("playback", "lyrics")),
        SettingSection("YouTube", null, listOf("youtube", "streaming quality & downloads")),
        SettingSection("Your data", null, listOf("listening history", "storage", "backup & restore")),
        SettingSection("Advanced", "Connected services and tools for tinkerers", listOf("last.fm", "sponsorblock", "ai", "network", "developer")),
        SettingSection("General", null, listOf("language", "about")),
    )

private fun settingGroupPresent(key: String): Boolean =
    when (key) {
        "local music", "storage" -> getPlatform() == Platform.Android
        "last.fm" -> org.simpmusic.lastfm.isLastfmAvailable()
        else -> true
    }

private fun settingSectionPlace(title: String): Pair<SettingSection, SectionSpot>? {
    val key = title.trim().lowercase()
    for (section in SettingSections) {
        val here = section.members.filter(::settingGroupPresent)
        val i = here.indexOf(key)
        if (i < 0) continue
        val spot =
            when {
                here.size == 1 -> SectionSpot.Alone
                i == 0 -> SectionSpot.First
                i == here.lastIndex -> SectionSpot.Last
                else -> SectionSpot.Middle
            }
        return section to spot
    }
    return null
}

private val SectionOuter = 22.dp
private val SectionInner = 6.dp

/** Big corners on a section's outside edge, small ones where two groups meet. An open group's
 *  tile keeps small bottom corners: its own card follows straight under it. */
private fun sectionShape(spot: SectionSpot, open: Boolean): RoundedCornerShape {
    val scale = io.github.anshuly315.gunjan.ui.theme.AppCorners.scale
    val top = (if (spot == SectionSpot.Alone || spot == SectionSpot.First) SectionOuter else SectionInner) * scale
    val bottom = (if (!open && (spot == SectionSpot.Alone || spot == SectionSpot.Last)) SectionOuter else SectionInner) * scale
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

@Composable
private fun SettingSectionHeading(section: SettingSection) {
    if (section.name.isEmpty()) {
        androidx.compose.foundation.layout.Spacer(Modifier.height(22.dp))
        return
    }
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 8.dp)) {
        Text(
            section.name.uppercase(),
            style = typo().labelMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = androidx.compose.ui.unit.TextUnit(1.2f, androidx.compose.ui.unit.TextUnitType.Sp)),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (section.caption != null) {
            Text(section.caption, style = typo().bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
        }
    }
}

// One step off the page the card sits on. Android's page is the theme background (black, or
// #FAFAFA); Desktop's is a panel, and its light panel is already surfaceContainer — the card's
// own colour — so there the card lifts to white instead.
@Composable
private fun settingGroupColor(): Color =
    if (getPlatform() == Platform.Desktop && !LocalIsDarkTheme.current) {
        MaterialTheme.colorScheme.surfaceContainerLowest
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }

/** 20dp as before; erhu's 16dp cards under its look, a continuous corner under Zenith's. */
@Composable
private fun settingGroupShape() =
    when (io.github.anshuly315.gunjan.ui.theme.currentAppLook) {
        io.github.anshuly315.gunjan.ui.theme.AppLook.ERHU -> io.github.anshuly315.gunjan.ui.theme.appRounded(16.dp)
        else -> io.github.anshuly315.gunjan.ui.theme.lookCornerShape(20.dp)
    }
private val SettingRowPaddingHorizontal = 16.dp
private val SettingDividerThickness = 0.5.dp

/** A Settings group's icon and colour, matched from its title, in the tabs' palette. */
private fun settingGroupLook(title: String): Pair<androidx.compose.ui.graphics.vector.ImageVector, Color> {
    val t = title.lowercase()
    return when {
        "language" in t -> SimpIcons.Lyrics to Color(0xFFC9A2FF)
        "local" in t || "my music" in t -> SimpIcons.Album to Color(0xFFFFD36B)
        "radio" in t -> SimpIcons.Radio to Color(0xFFFFB25E)
        "playback" in t -> SimpIcons.PlayArrow to Color(0xFF6EE7C8)
        "lyric" in t -> SimpIcons.Lyrics to Color(0xFFFFD36B)
        "youtube" in t -> SimpIcons.SmartDisplay to Color(0xFFFF7A90)
        "stream" in t || "download" in t -> SimpIcons.Download to Color(0xFF8EC5FF)
        "spotify" in t -> SimpIcons.MusicNote to Color(0xFF7FD6A5)
        "sponsor" in t -> SimpIcons.FastForward to Color(0xFFFFB25E)
        t == "ai" || "ai " in t -> SimpIcons.TipsAndUpdates to Color(0xFFC9A2FF)
        "discord" in t -> SimpIcons.Groups to Color(0xFF8EC5FF)
        "last.fm" in t || "lastfm" in t -> SimpIcons.RssFeed to Color(0xFFFF7A90)
        "history" in t -> SimpIcons.History to Color(0xFF6EE7C8)
        "storage" in t -> SimpIcons.DownloadForOffline to Color(0xFFFFB25E)
        "device" in t -> SimpIcons.Smartphone to Color(0xFF8EC5FF)
        "backup" in t || "restore" in t -> SimpIcons.Sync to Color(0xFF7FD6A5)
        "network" in t || "proxy" in t -> SimpIcons.Sensors to Color(0xFFFFD36B)
        "about" in t -> SimpIcons.Info to Color(0xFFE9DCCB)
        "developer" in t -> SimpIcons.LogoDev to Color(0xFFB8B0A6)
        else -> SimpIcons.Settings to Color(0xFFE9DCCB)
    }
}
