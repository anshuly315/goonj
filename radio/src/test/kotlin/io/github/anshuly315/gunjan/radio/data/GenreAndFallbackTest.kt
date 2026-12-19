package io.github.anshuly315.gunjan.radio.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GenreFilterTest {
    private fun st(tags: String) = RadioStation(uuid = tags, name = tags, streamUrl = "http://x", tags = tags)

    @Test
    fun anyAndAll() {
        val jazzChill = st("Jazz, chill")
        val jazz = st("jazz")
        val rock = st("rock")
        val any = GenreFilter(setOf("jazz", "chill"))
        assertTrue(any.matches(jazzChill))
        assertTrue(any.matches(jazz))
        assertFalse(any.matches(rock))
        val all = any.copy(all = true)
        assertTrue(all.matches(jazzChill))
        assertFalse(all.matches(jazz))
    }

    @Test
    fun nothingPickedShowsEverything() {
        assertTrue(GenreFilter().matches(st("")))
    }

    @Test
    fun toggleAddsAndRemoves() {
        val f = GenreFilter().toggle("jazz").toggle("rock").toggle("jazz")
        assertEquals(setOf("rock"), f.picked)
    }

    @Test
    fun commonestFirstAndOnlyGenres() {
        val list = listOf(st("jazz,usa"), st("jazz,rock"), st("rock,jazz"), st("news"))
        val g = commonGenres(list, isGenre = { it != "usa" })
        assertEquals(listOf("jazz" to 3, "rock" to 2, "news" to 1), g)
    }
}

class StreamFallbackTest {
    @Test
    fun ownUnresolvedLinkFirstThenTwinsByVotes() {
        val own = StreamEntry("a", url = "http://s.example/listen.pls", resolved = "http://s.example:8000/live", votes = 5, ok = true)
        val twins =
            listOf(
                StreamEntry("b", "http://b.example/live", "http://b.example/live", votes = 10, ok = true),
                StreamEntry("c", "http://c.example/live", "", votes = 50, ok = true),
                StreamEntry("d", "http://d.example/live", "", votes = 99, ok = false),
                own,
            )
        val links = fallbackStreams(own, twins, failed = "http://s.example:8000/live")
        assertEquals(listOf("http://s.example/listen.pls", "http://c.example/live", "http://b.example/live"), links)
    }

    @Test
    fun sameStreamOverHttpsOrWithSlashIsNotTriedTwice() {
        val own = StreamEntry("a", "https://s.example/live/", "http://s.example/live", 0, true)
        assertEquals(emptyList<String>(), fallbackStreams(own, emptyList(), failed = "http://S.example/live"))
    }

    @Test
    fun noEntryNoLinks() {
        assertEquals(emptyList<String>(), fallbackStreams(null, emptyList(), null))
    }
}
