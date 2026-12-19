package io.github.anshuly315.gunjan.radio.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class TileOrderTest {
    private val tiles = listOf("Songs", "Albums", "Artists", "Genres", "Recent")

    @Test
    fun savedOrderFirstThenTheRestInUsualOrder() {
        val saved = listOf("Genres", "Songs")
        assertEquals(listOf("Genres", "Songs", "Albums", "Artists", "Recent"), TileOrder.apply(tiles, saved) { it })
    }

    @Test
    fun namesNoLongerShownAreIgnored() {
        assertEquals(listOf("Albums", "Songs", "Artists", "Genres", "Recent"), TileOrder.apply(tiles, listOf("Vybe", "Albums")) { it })
    }

    @Test
    fun moveForwardAndBack() {
        assertEquals(listOf("Albums", "Artists", "Songs", "Genres", "Recent"), TileOrder.move(tiles, 0, 2))
        assertEquals(listOf("Recent", "Songs", "Albums", "Artists", "Genres"), TileOrder.move(tiles, 4, 0))
        assertEquals(tiles, TileOrder.move(tiles, 1, 9))
    }
}
