package io.github.anshuly315.gunjan.ui.theme

import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.basicMarquee
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * How many times a label too long for its space scrolls before it rests at its start, as
 * Poweramp's long labels do. An endless marquee repaints the window on every display frame for as
 * long as it is on screen, which on a phone cost a third of a CPU core with nothing else moving.
 */
const val MARQUEE_ITERATIONS = 3

/** Settings → Now Playing → "Scroll long titles", stored as "true"/"false" (absent = on). */
const val PLAYER_TITLE_SCROLL_KEY = "player_title_scroll"

/** Whether the player's song title scrolls when it is too long; provided by the Now Playing shell. */
val LocalPlayerTitleScroll = compositionLocalOf { true }

// A long title scrolls once a song starts, then rests 30 s between passes. A pass of a title one and
// a half times its space takes about 5 s at 30 dp/s, so the title is moving about a seventh of the
// time; between passes nothing redraws. The constant marquee that stops after three passes (above)
// left most long titles cut off for the rest of the song.
private const val PLAYER_TITLE_REST_MS = 30_000
private const val PLAYER_TITLE_START_DELAY_MS = 1_500

/**
 * The scroll for a player's song title. Only while [playing] (a paused player stays still and the
 * title ends in "…" — give the Text `overflow = TextOverflow.Ellipsis`, which only applies while the
 * title is not scrolling) and only when the setting is on. A title that fits never moves.
 */
@Composable
fun Modifier.playerTitleMarquee(playing: Boolean): Modifier =
    if (playing && LocalPlayerTitleScroll.current) {
        basicMarquee(
            iterations = Int.MAX_VALUE,
            animationMode = MarqueeAnimationMode.Immediately,
            repeatDelayMillis = PLAYER_TITLE_REST_MS,
            initialDelayMillis = PLAYER_TITLE_START_DELAY_MS,
            velocity = 30.dp,
        )
    } else {
        this
    }
