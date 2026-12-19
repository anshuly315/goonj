package io.github.anshuly315.gunjan.ui.navigation.destination.search

import kotlinx.serialization.Serializable

/** YouTube Music's own search, opened from Khoj with what was typed there. */
@Serializable
data class YouTubeSearchDestination(
    val query: String = "",
)
