package com.maxrave.media3.audio

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import io.github.anshuly315.gunjan.visualizer.VisualizerFeed
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Last stage of the chain: passes audio through untouched and, only while a visualiser is open,
 * copies it to [VisualizerFeed] as stereo floats (mono is doubled, extra channels dropped).
 */
@UnstableApi
class VisualizerTapAudioProcessor : BaseAudioProcessor() {
    private var scratch = FloatArray(0)

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat =
        if (inputAudioFormat.encoding == C.ENCODING_PCM_16BIT || inputAudioFormat.encoding == C.ENCODING_PCM_FLOAT) {
            inputAudioFormat
        } else {
            AudioProcessor.AudioFormat.NOT_SET
        }

    override fun queueInput(inputBuffer: ByteBuffer) {
        if (!inputBuffer.hasRemaining()) return
        if (VisualizerFeed.listening) copyToFeed(inputBuffer.duplicate().order(ByteOrder.nativeOrder()))
        val output = replaceOutputBuffer(inputBuffer.remaining())
        output.put(inputBuffer)
        output.flip()
    }

    private fun copyToFeed(buffer: ByteBuffer) {
        val channels = inputAudioFormat.channelCount
        if (channels <= 0) return
        val isFloat = inputAudioFormat.encoding == C.ENCODING_PCM_FLOAT
        val bytesPerSample = if (isFloat) 4 else 2
        val frames = buffer.remaining() / (bytesPerSample * channels)
        if (frames <= 0) return
        if (scratch.size < frames * 2) scratch = FloatArray(frames * 2)
        for (f in 0 until frames) {
            val base = buffer.position() + f * channels * bytesPerSample
            val l = sample(buffer, base, isFloat)
            val r = if (channels > 1) sample(buffer, base + bytesPerSample, isFloat) else l
            scratch[f * 2] = l
            scratch[f * 2 + 1] = r
        }
        VisualizerFeed.write(scratch, frames)
    }

    private fun sample(
        buffer: ByteBuffer,
        index: Int,
        isFloat: Boolean,
    ): Float = if (isFloat) buffer.getFloat(index) else buffer.getShort(index) / 32768f
}
