package io.github.anshuly315.gunjan.radio.local

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalGroupsTest {
    private var next = 0L

    private fun song(
        title: String,
        year: Int = 0,
        composer: String? = null,
        albumArtist: String? = null,
        album: String = "",
        track: Int = 0,
    ) = LocalSong(
        id = next++, title = title, artist = "A", album = album, albumId = 0, durationMs = 60_000, addedAt = 0, uri = "",
        year = year, track = track, composer = composer, albumArtist = albumArtist,
    )

    @Test
    fun yearsNewestFirstAndBrokenYearsLeftOut() {
        val g = byYear(listOf(song("a", 1999), song("b", 2021), song("c", 0), song("d", 21), song("e", 1999)))
        assertEquals(listOf("2021", "1999"), g.map { it.name })
        assertEquals(2, g[1].songs.size)
    }

    @Test
    fun composersAreSplitAndMergedAcrossCase() {
        val g =
            byComposer(
                listOf(
                    song("a", composer = "John Lennon, Paul McCartney"),
                    song("b", composer = "john lennon"),
                    song("c", composer = "John Lennon"),
                    song("d", composer = "A.R. Rahman / Gulzar"),
                    song("e"),
                ),
            )
        assertEquals(listOf("A.R. Rahman", "Gulzar", "John Lennon", "Paul McCartney"), g.map { it.name })
        assertEquals(3, g.first { it.name == "John Lennon" }.songs.size)
    }

    @Test
    fun slashInsideANameIsKept() {
        assertEquals(listOf("AC/DC"), splitComposers("AC/DC"))
    }

    @Test
    fun albumArtistsAreNotSplitAndSongsFollowTheAlbum() {
        val g =
            byAlbumArtist(
                listOf(
                    song("z", albumArtist = "Simon & Garfunkel", album = "Bookends", track = 2),
                    song("y", albumArtist = "Simon & Garfunkel", album = "Bookends", track = 1),
                    song("x", albumArtist = "A. R. Rahman, Chinmayi", album = "Hits"),
                    song("v", albumArtist = "A.R. Rahman", album = "Roja"),
                    song("w", albumArtist = "  "),
                ),
            )
        assertEquals(listOf("A. R. Rahman", "Chinmayi", "Simon & Garfunkel"), g.map { it.name })
        assertEquals(2, g[0].songs.size)
        assertEquals(listOf("y", "z"), g.first { it.name == "Simon & Garfunkel" }.songs.map { it.title })
    }

    @Test
    fun junkFromDownloadSitesIsLeftOut() {
        val g =
            byComposer(
                listOf(
                    song("a", composer = "(melodydel.com)"),
                    song("b", composer = "[ By @shwant ]"),
                    song("c", composer = "[ MyBia2Music.Com ]"),
                    song("d", composer = "@JonUdoka"),
                    song("e", composer = "@#\$%^ ~ HP ~^*"),
                    song("f", composer = "www.songs.pk"),
                    song("g", composer = "Pritam"),
                ),
            )
        assertEquals(listOf("Pritam"), g.map { it.name })
    }

    @Test
    fun spellingsOfOneNameAreMerged() {
        val g = byComposer(listOf(song("a", composer = "A. R. Rahman"), song("b", composer = "A. R. Rahman"), song("c", composer = "A.R. Rahman")))
        assertEquals(1, g.size)
        assertEquals("A. R. Rahman", g[0].name)
        assertEquals(3, g[0].songs.size)
    }

    @Test
    fun slashBetweenRealNamesSplits() {
        assertEquals(listOf("A. Dodd", "Adam Watts"), splitComposers("A. Dodd/Adam Watts"))
        assertEquals(listOf("Vishal", "Shekhar"), splitComposers("Vishal / Shekhar"))
    }
}
