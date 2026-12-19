package io.github.anshuly315.gunjan.radio.local

import java.io.File
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.flac.FlacTag
import org.jaudiotagger.tag.id3.ID3v24Frame
import org.jaudiotagger.tag.id3.ID3v24Tag
import org.jaudiotagger.tag.id3.framebody.FrameBodyTXXX
import org.jaudiotagger.tag.mp4.Mp4Tag
import org.jaudiotagger.tag.mp4.field.Mp4TagReverseDnsField
import org.jaudiotagger.tag.vorbiscomment.VorbisCommentTag
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Each format keeps ReplayGain in its own place; [LocalTagEditor.gainOf] must find all of them. */
class ReplayGainTagTest {
    @Test
    fun mp3TxxxFrameSurvivesAWriteAndRead() {
        val file = File.createTempFile("rgain", ".mp3")
        try {
            file.writeBytes(silentMp3(frames = 40))
            val audio = AudioFileIO.read(file)
            val tag = ID3v24Tag()
            val frame = ID3v24Frame("TXXX")
            frame.body = FrameBodyTXXX(0.toByte(), "REPLAYGAIN_TRACK_GAIN", "-7.25 dB")
            tag.setFrame(frame)
            audio.tag = tag
            audio.commit()
            assertEquals(-7.25f, LocalTagEditor.gainOf(AudioFileIO.read(file).tag)!!, 0.001f)
        } finally {
            file.delete()
        }
    }

    @Test
    fun flacVorbisComment() {
        val vorbis = VorbisCommentTag.createNewTag()
        vorbis.setField(vorbis.createField("REPLAYGAIN_TRACK_GAIN", "-3.10 dB"))
        assertEquals(-3.1f, LocalTagEditor.gainOf(FlacTag(vorbis, emptyList()))!!, 0.001f)
    }

    @Test
    fun albumGainStandsInForAMissingTrackGain() {
        val vorbis = VorbisCommentTag.createNewTag()
        vorbis.setField(vorbis.createField("replaygain_album_gain", "+1.50 dB"))
        assertEquals(1.5f, LocalTagEditor.gainOf(vorbis)!!, 0.001f)
    }

    @Test
    fun opusR128IsMovedToTheReplayGainLevel() {
        val vorbis = VorbisCommentTag.createNewTag()
        // -1280 / 256 = -5 dB against -23 LUFS, which is 0 dB against ReplayGain's -18 LUFS.
        vorbis.setField(vorbis.createField("R128_TRACK_GAIN", "-1280"))
        assertEquals(0f, LocalTagEditor.gainOf(vorbis)!!, 0.001f)
    }

    @Test
    fun m4aITunesField() {
        val tag = Mp4Tag()
        tag.setField(Mp4TagReverseDnsField("----:com.apple.iTunes:replaygain_track_gain", "com.apple.iTunes", "replaygain_track_gain", "-2.50 dB"))
        assertEquals(-2.5f, LocalTagEditor.gainOf(tag)!!, 0.001f)
    }

    @Test
    fun untaggedFileHasNoGain() {
        assertNull(LocalTagEditor.gainOf(VorbisCommentTag.createNewTag()))
        assertNull(LocalTagEditor.gainOf(null))
    }

    /** MPEG-1 Layer III, 128 kb/s, 44.1 kHz frames of silence: 417 bytes each, header FF FB 90 64. */
    private fun silentMp3(frames: Int): ByteArray {
        val frame = ByteArray(417).also { it[0] = 0xFF.toByte(); it[1] = 0xFB.toByte(); it[2] = 0x90.toByte(); it[3] = 0x64.toByte() }
        return ByteArray(417 * frames).also { out -> repeat(frames) { i -> frame.copyInto(out, i * 417) } }
    }
}
