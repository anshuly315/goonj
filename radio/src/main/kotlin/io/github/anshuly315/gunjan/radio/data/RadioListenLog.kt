package io.github.anshuly315.gunjan.radio.data

import android.content.Context
import com.maxrave.domain.data.radio.RadioStreams
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.mediaservice.handler.SimpleMediaState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * How long, and how often, each station has been listened to: the numbers behind the station
 * report and Radio stats. A second counts only when the stream really moved, so time spent
 * reconnecting is not listening. Kept on the device in SharedPreferences, like the rest of radio.
 */
object RadioListenLog {
    data class Stats(
        val seconds: Long = 0,
        val plays: Int = 0,
        val firstMillis: Long = 0,
        val lastMillis: Long = 0,
    )

    private const val PREFS = "radio_listening"
    private const val FLUSH_EVERY_S = 30
    private var prefs: android.content.SharedPreferences? = null
    private val _all = MutableStateFlow<Map<String, Stats>>(emptyMap())

    /** Every station listened to, by uuid. */
    val all: StateFlow<Map<String, Stats>> = _all

    @Volatile private var started = false

    /** When the playing stream last moved: shared, so a page opened mid-stall knows at once. */
    @Volatile var movedAt = 0L
        private set

    /** Playing, but the stream has not moved for more than 4 s: the player is reconnecting. */
    fun isStalled(playing: Boolean): Boolean = started && playing && System.currentTimeMillis() - movedAt > 4_000

    /** Starts counting. Safe to call from every RadioPlayer: only the first call does anything. */
    fun start(
        context: Context,
        handler: MediaPlayerHandler,
    ) {
        if (started) return
        synchronized(this) {
            if (started) return
            started = true
        }
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p
        _all.value = p.all.mapNotNull { (k, v) -> (v as? String)?.let(::decode)?.let { k to it } }.toMap()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        var lastPosition = -1L
        scope.launch {
            handler.simpleMediaState.collect { state ->
                if (state is SimpleMediaState.Progress && state.progress != lastPosition) {
                    lastPosition = state.progress
                    movedAt = System.currentTimeMillis()
                }
            }
        }
        // A play or resume starts a fresh 4 s grace period.
        scope.launch {
            handler.controlState.collect { if (it.isPlaying) movedAt = maxOf(movedAt, System.currentTimeMillis()) }
        }
        scope.launch {
            var counted: String? = null
            var unsaved = 0
            while (true) {
                delay(1_000)
                val mediaId = handler.nowPlayingState.value.mediaItem.mediaId
                val station = mediaId.takeIf { RadioStreams.isStation(it) }?.removePrefix(RadioStreams.PREFIX)
                val now = System.currentTimeMillis()
                val playing = handler.controlState.value.isPlaying && now - movedAt < 2_500
                val current = station?.takeIf { playing }
                if (current == null) {
                    if (unsaved > 0) flush()
                    unsaved = 0
                    // Paused or reconnecting is the same play; another item playing starts a new one.
                    if (station == null) counted = null
                    continue
                }
                val before = _all.value[current] ?: Stats(firstMillis = now)
                val newPlay = counted != current
                counted = current
                _all.value = _all.value + (current to before.copy(seconds = before.seconds + 1, plays = before.plays + if (newPlay) 1 else 0, lastMillis = now))
                if (newPlay || ++unsaved >= FLUSH_EVERY_S) {
                    flush()
                    unsaved = 0
                }
            }
        }
    }

    fun stats(uuid: String): Stats? = _all.value[uuid]

    /** Forgets the listening numbers (Radio stats › Clear). */
    fun clear() {
        _all.value = emptyMap()
        prefs?.edit()?.clear()?.apply()
    }

    private fun flush() {
        val p = prefs ?: return
        val edit = p.edit()
        _all.value.forEach { (k, s) -> edit.putString(k, encode(s)) }
        edit.apply()
    }

    private fun encode(s: Stats) = "${s.seconds},${s.plays},${s.firstMillis},${s.lastMillis}"

    private fun decode(v: String): Stats? {
        val f = v.split(',').mapNotNull { it.toLongOrNull() }
        if (f.size < 4) return null
        return Stats(f[0], f[1].toInt(), f[2], f[3])
    }
}
