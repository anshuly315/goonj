package io.github.anshuly315.gunjan.utils

import android.app.Activity
import android.content.pm.ActivityInfo

/**
 * Phones stay upright; tablets and unfolded foldables turn freely.
 *
 * Every screen is laid out for a tall window. On a phone turned sideways the mini player and the
 * tab bar took about 40% of the height and the player pushed its controls off the screen, while a
 * tablet's landscape window is tall enough. Fullscreen video still turns to landscape on its own
 * and hands back to this rule when it closes.
 */
fun Activity.applyAppOrientation() {
    requestedOrientation =
        if (resources.configuration.smallestScreenWidthDp < 600) {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
}
