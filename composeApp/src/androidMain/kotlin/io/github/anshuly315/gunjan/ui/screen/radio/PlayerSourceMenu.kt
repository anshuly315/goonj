package io.github.anshuly315.gunjan.ui.screen.radio

import androidx.compose.runtime.Composable
import io.github.anshuly315.gunjan.radio.ui.SourceMenu
import io.github.anshuly315.gunjan.ui.component.PlayerMenuCard
import io.github.anshuly315.gunjan.ui.component.PlayerMenuItem

/** Draws a phone song's or a station's menu as the player's card. */
@Composable
internal fun PlayerSourceMenu(
    menu: SourceMenu,
    onDismiss: () -> Unit,
) = PlayerMenuCard(
    art = menu.art,
    title = menu.title,
    subtitle = menu.subtitle,
    detail = menu.detail,
    groups = menu.groups.map { group -> group.map { PlayerMenuItem(it.icon, it.text, it.tint, keepsOpen = it.keepsOpen, onClick = it.onClick) } },
    onDismiss = onDismiss,
)
