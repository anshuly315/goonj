package io.github.anshuly315.gunjan.radio.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp

/**
 * The app's corner scale (Settings → Appearance → Corners) for My Music and Radio. The app module
 * owns the setting and passes it here through MainActivity, since this module cannot see the app.
 */
object AppCorners {
    var scale by mutableFloatStateOf(1f)
}

/** A rounded corner of [size] at the chosen corner style. */
fun appRounded(size: Dp): RoundedCornerShape = RoundedCornerShape(size * AppCorners.scale)
