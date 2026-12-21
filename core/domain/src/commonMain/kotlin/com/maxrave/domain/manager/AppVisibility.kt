package com.maxrave.domain.manager

/**
 * Whether any Goonj screen is started (visible). Set by the Android activity; the player uses it
 * to tick its position less often while nothing is on screen to show it.
 */
object AppVisibility {
    @Volatile
    var onScreen: Boolean = true
}
