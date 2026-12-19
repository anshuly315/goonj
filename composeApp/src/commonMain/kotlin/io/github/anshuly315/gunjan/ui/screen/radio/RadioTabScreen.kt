package io.github.anshuly315.gunjan.ui.screen.radio

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable

/** The Radio tab. Real on Android; the desktop build shows a short notice. */
@Composable
expect fun RadioTabScreen(innerPadding: PaddingValues)

/** The Local tab: music files stored on the phone. Real on Android; the desktop build shows a short notice. */
@Composable
expect fun LocalTabScreen(innerPadding: PaddingValues)

/** Opens Settings; the tab banners show a gear for it. Null where there is nowhere to go. */
val LocalOpenSettings = androidx.compose.runtime.staticCompositionLocalOf<(() -> Unit)?> { null }

/** The Khoj bar for the top of a tab (Radio, My Music), handed to those tabs by the nav graph. */
val LocalTabKhojBar = androidx.compose.runtime.staticCompositionLocalOf<(@Composable () -> Unit)?> { null }

/**
 * Khoj: one search across My Music, Radio, YouTube and Settings. Real on Android; the desktop
 * build keeps the YouTube search.
 */
@Composable
expect fun KhojTabScreen(
    innerPadding: PaddingValues,
    navController: androidx.navigation.NavController,
)
