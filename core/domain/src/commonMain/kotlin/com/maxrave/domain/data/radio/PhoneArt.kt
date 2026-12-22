package com.maxrave.domain.data.radio

/**
 * The address of a phone album's cover. Android keeps the same address when the picture in a file
 * is replaced, so an image already on screen never asks again; [changed] gives the album a new
 * address (the query is ignored by Android) for the rest of this run.
 */
object PhoneArt {
    const val PREFIX = "content://media/external/audio/albumart/"

    private var versions: Map<Long, Int> = emptyMap()

    fun url(albumId: Long): String = PREFIX + albumId + (versions[albumId]?.let { "?v=$it" } ?: "")

    fun changed(albumId: Long) {
        versions = versions + (albumId to (versions[albumId] ?: 0) + 1)
    }
}
