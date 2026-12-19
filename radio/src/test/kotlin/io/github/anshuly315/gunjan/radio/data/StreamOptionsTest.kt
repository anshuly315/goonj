package io.github.anshuly315.gunjan.radio.data

import org.junit.Assert.assertEquals
import org.junit.Test

class StreamOptionsTest {
    private val station = RadioStation(uuid = "own", name = "France Inter", streamUrl = "http://a/inter-midfi.mp3", codec = "MP3", bitrate = 128)

    private fun twin(
        uuid: String,
        url: String,
        codec: String,
        kbps: Int,
        ok: Boolean = true,
    ) = StreamVariant(uuid, url, codec, kbps, isHls = false, ok = ok)

    @Test
    fun highestFirstUnknownLastOwnMarked() {
        val options =
            streamOptions(
                station,
                listOf(
                    twin("own", "http://a/inter-midfi.mp3", "MP3", 128),
                    twin("t1", "https://a/inter-hifi.aac", "AAC", 192),
                    twin("t2", "http://a/inter-lofi.mp3", "MP3", 32),
                    twin("t3", "http://a/inter.m3u8", "UNKNOWN", 0),
                    twin("t4", "http://a/broken", "AAC", 320, ok = false),
                ),
            )
        assertEquals(listOf("AAC · 192 kbps", "MP3 · 128 kbps", "MP3 · 32 kbps", "Unknown quality"), options.map { it.label })
        assertEquals(listOf(false, true, false, false), options.map { it.own })
    }

    @Test
    fun sameLinkOrSameQualityOnlyOnce() {
        val options =
            streamOptions(
                station,
                listOf(
                    twin("t1", "HTTPS://a/inter-midfi.mp3/", "MP3", 128),
                    twin("t2", "http://b/other.mp3", "MP3", 128),
                    twin("t3", "ftp://a/x", "AAC", 64),
                ),
            )
        assertEquals(1, options.size)
        assertEquals(true, options.single().own)
    }

    @Test
    fun labels() {
        assertEquals("AAC+ · 64 kbps", qualityLabel("AAC+", 64, false))
        assertEquals("HLS", qualityLabel("", 0, true))
        assertEquals("OGG", qualityLabel("OGG", 0, false))
        assertEquals("Unknown quality", qualityLabel("UNKNOWN", 0, false))
    }
}
