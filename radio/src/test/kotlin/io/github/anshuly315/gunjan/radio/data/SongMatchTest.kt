package io.github.anshuly315.gunjan.radio.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SongMatchTest {
    private fun song(id: Long, path: String, title: String = "t$id", artist: String = "a", ms: Long = 200_000) = SongRef(id, id * 10, path, title, artist, ms)

    private fun ids(old: List<SongRef>, here: List<SongRef>) = matchSongs(old, here).mapValues { it.value.id }

    @Test fun `ids that were handed to other songs are not trusted`() {
        val old = listOf(song(1, "Music/a.mp3"), song(2, "Music/b.mp3"))
        val here = listOf(song(1, "Music/b.mp3"), song(2, "Music/a.mp3"))
        assertEquals(mapOf(1L to 2L, 2L to 1L), ids(old, here))
    }

    @Test fun `a moved file is found by name and length`() {
        assertEquals(mapOf(1L to 9L), ids(listOf(song(1, "Music/a.mp3")), listOf(song(9, "Download/A.mp3", title = "x", ms = 201_000))))
    }

    @Test fun `a renamed file is found by title and artist`() {
        assertEquals(mapOf(1L to 9L), ids(listOf(song(1, "Music/a.mp3", "Tum Ho")), listOf(song(9, "Music/z.mp3", "tum ho"))))
    }

    @Test fun `two that fit equally well are left out`() {
        val here = listOf(song(8, "X/a.mp3", "p"), song(9, "Y/a.mp3", "q"))
        assertTrue(ids(listOf(song(1, "Music/a.mp3")), here).isEmpty())
    }

    @Test fun `another recording with a different length is not taken`() {
        assertTrue(ids(listOf(song(1, "Music/a.mp3", "Song")), listOf(song(9, "Other/a.mp3", "Song", ms = 260_000))).isEmpty())
    }

    @Test fun `one song here is given out once`() {
        val old = listOf(song(1, "Music/a.mp3", "Song"), song(2, "Music/copy.mp3", "Song"))
        assertEquals(mapOf(1L to 9L), ids(old, listOf(song(9, "Music/a.mp3", "Song"))))
    }
}
