package io.github.anshuly315.gunjan.ui.screen.radio

import androidx.compose.runtime.Composable

/** What the player's heart means for the item playing, when it is not the YouTube song like. */
class SourceFavourite(
    val isFavourite: Boolean,
    val toggle: () -> Unit,
)

/**
 * The heart for a phone file (My Music › Favourites) or a live station (Radio › Favourites), or null
 * for a YouTube song or a podcast episode, which keep the app's own like.
 */
@Composable
expect fun rememberSourceFavourite(mediaId: String?): SourceFavourite?

/** The Now Playing ⋯ menu for a live station, with [playerRows] (sleep timer) added. */
@Composable
expect fun StationMenuHost(
    mediaId: String,
    onDismiss: () -> Unit,
    playerRows: List<LocalMenuRow>,
)

/**
 * The heart outside the player (mini player, fullscreen lyrics): [rememberSourceFavourite] for a
 * phone file or a station, the app's own like ([liked], [toggleLike]) for everything else.
 */
@Composable
fun rememberPlayerHeart(
    mediaId: String?,
    liked: Boolean,
    toggleLike: () -> Unit,
): Pair<Boolean, () -> Unit> {
    val fav = rememberSourceFavourite(mediaId)
    return if (fav != null) fav.isFavourite to fav.toggle else liked to toggleLike
}
