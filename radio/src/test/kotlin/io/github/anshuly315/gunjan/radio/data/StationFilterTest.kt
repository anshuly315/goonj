package io.github.anshuly315.gunjan.radio.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StationFilterTest {
    private fun st(codec: String, bitrate: Int) = RadioStation(uuid = "u", name = "n", streamUrl = "http://x", codec = codec, bitrate = bitrate)

    @Test
    fun anyFilterKeepsEverything() {
        val f = StationFilter()
        assertFalse(f.isActive)
        assertTrue(f.matches(st("UNKNOWN", 0)))
    }

    @Test
    fun bitrateIsAFloorAndUnknownIsLeftOut() {
        val f = StationFilter(minBitrate = MinBitrate.K128)
        assertTrue(f.matches(st("MP3", 128)))
        assertTrue(f.matches(st("MP3", 320)))
        assertFalse(f.matches(st("MP3", 96)))
        assertFalse(f.matches(st("MP3", 0)))
    }

    @Test
    fun formatMatchesTheDirectorysFreeText() {
        assertTrue(StreamFormat.Aac.matches("AAC+"))
        assertTrue(StreamFormat.Aac.matches("aac,h.264"))
        assertTrue(StreamFormat.Mp3.matches("MP3"))
        assertFalse(StreamFormat.Mp3.matches("AAC"))
        assertTrue(StreamFormat.Ogg.matches("OGG"))
        assertTrue(StreamFormat.Ogg.matches("Opus"))
        assertFalse(StreamFormat.Flac.matches("UNKNOWN"))
    }

    @Test
    fun bothChoicesMustHold() {
        val f = StationFilter(MinBitrate.K192, StreamFormat.Aac)
        assertTrue(f.matches(st("AAC", 256)))
        assertFalse(f.matches(st("MP3", 256)))
        assertFalse(f.matches(st("AAC", 128)))
    }

    @Test
    fun customStreamFromALink() {
        val s = CustomStreams.station("  https://stream.example.com/live.m3u8 ", "")
        assertNotNull(s)
        assertEquals("stream.example.com", s!!.name)
        assertTrue(s.isHls)
        assertTrue(CustomStreams.isCustom(s))
        assertEquals("https://stream.example.com/live.m3u8", s.streamUrl)
        assertEquals(s.uuid, CustomStreams.station("https://stream.example.com/live.m3u8", "Other name")!!.uuid)
        assertEquals("My station", CustomStreams.station("http://www.radio.org:8000/stream", "My station")!!.name)
    }

    @Test
    fun notAStreamLink() {
        assertNull(CustomStreams.station("", "x"))
        assertNull(CustomStreams.station("radio.org/stream", "x"))
        assertNull(CustomStreams.station("ftp://radio.org/stream", "x"))
        assertNull(CustomStreams.station("https://", "x"))
        assertNull(CustomStreams.station("not a link at all", "x"))
    }
}

class PlaylistFileTest {
    @Test
    fun recognisesPlaylistFilesButNotHls() {
        assertTrue(CustomStreams.isPlaylistFile("http://radio.org/listen.pls"))
        assertTrue(CustomStreams.isPlaylistFile("http://radio.org/listen.M3U?x=1"))
        assertFalse(CustomStreams.isPlaylistFile("http://radio.org/live.m3u8"))
        assertFalse(CustomStreams.isPlaylistFile("http://radio.org:8000/stream"))
    }

    @Test
    fun readsTheFirstStream() {
        val pls = "[playlist]\nNumberOfEntries=2\nFile1=http://a.example:8000/live\nTitle1=A\nFile2=http://b.example/live\nVersion=2\n"
        assertEquals("http://a.example:8000/live", CustomStreams.firstStreamIn(pls))
        val m3u = "#EXTM3U\n#EXTINF:-1,Station\nhttps://c.example/stream.mp3\n"
        assertEquals("https://c.example/stream.mp3", CustomStreams.firstStreamIn(m3u))
        assertNull(CustomStreams.firstStreamIn("#EXTM3U\n"))
    }
}
