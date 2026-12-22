package io.github.anshuly315.gunjan.radio.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/** One action the player's menu offers for a phone song or a station. */
class SourceMenuItem(
    val icon: ImageVector,
    val text: String,
    val tint: Color? = null,
    val keepsOpen: Boolean = false,
    val onClick: () -> Unit,
)

/** What the player's menu card shows for a phone song or a station; the app draws the card. */
class SourceMenu(
    val art: @Composable (Modifier) -> Unit,
    val title: String,
    val subtitle: String,
    val detail: String,
    val groups: List<List<SourceMenuItem>>,
)
