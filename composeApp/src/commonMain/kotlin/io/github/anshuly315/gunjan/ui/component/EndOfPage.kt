package io.github.anshuly315.gunjan.ui.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Room at the end of a list, so its last row clears the mini player and the tab bar.
 *
 * It used to print the app's name, version and "Built on SimpMusic by maxrave-dev" under every
 * list, the queue included. Credits belong in one place (Settings › About and the Credits screen,
 * which keep the GPL-3.0 attribution), not at the foot of content. [withoutCredit] is kept so
 * callers need no change.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun EndOfPage(withoutCredit: Boolean = false) {
    Spacer(Modifier.fillMaxWidth().height(280.dp))
}
