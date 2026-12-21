package io.github.anshuly315.gunjan.visualizer

/**
 * The live audio the visualiser draws from: the player's final PCM, as interleaved stereo floats.
 *
 * The player writes from its audio thread and the visualiser drains from its render thread. While
 * no visualiser is open, [listening] is false and [write] returns at once, so playback pays one
 * volatile read per buffer and nothing else.
 */
object VisualizerFeed {
    private const val CAPACITY_FRAMES = 16_384

    @Volatile
    var listening: Boolean = false
        private set

    private var viewers = 0

    /** A view starts drawing; the feed stays on while any view is open (two can overlap mid-switch). */
    @Synchronized
    fun attach() {
        viewers++
        listening = true
    }

    @Synchronized
    fun detach() {
        viewers = (viewers - 1).coerceAtLeast(0)
        listening = viewers > 0
    }

    private val lock = Any()
    private val ring = FloatArray(CAPACITY_FRAMES * 2)
    private var writePos = 0 // in frames
    private var available = 0 // frames written since the last drain, capped at capacity

    /** Called by the player for each processed buffer; [samples] holds [frames] stereo frames. */
    fun write(
        samples: FloatArray,
        frames: Int,
    ) {
        if (!listening || frames <= 0) return
        synchronized(lock) {
            var i = 0
            while (i < frames) {
                ring[writePos * 2] = samples[i * 2]
                ring[writePos * 2 + 1] = samples[i * 2 + 1]
                writePos = (writePos + 1) % CAPACITY_FRAMES
                i++
            }
            available = minOf(CAPACITY_FRAMES, available + frames)
        }
    }

    /**
     * Copies the newest frames written since the last call into [dst] (stereo, interleaved) and
     * returns how many frames that was — at most `dst.size / 2`.
     */
    fun drain(dst: FloatArray): Int {
        synchronized(lock) {
            val frames = minOf(available, dst.size / 2)
            var src = (writePos - frames + CAPACITY_FRAMES) % CAPACITY_FRAMES
            for (i in 0 until frames) {
                dst[i * 2] = ring[src * 2]
                dst[i * 2 + 1] = ring[src * 2 + 1]
                src = (src + 1) % CAPACITY_FRAMES
            }
            available = 0
            return frames
        }
    }

    fun clear() {
        synchronized(lock) { available = 0 }
    }
}
