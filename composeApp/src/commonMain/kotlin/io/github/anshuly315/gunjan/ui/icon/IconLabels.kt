package io.github.anshuly315.gunjan.ui.icon

import androidx.compose.ui.graphics.vector.ImageVector

/**
 * What a screen reader should say for an icon-only button, read off the icon itself.
 *
 * Buttons whose glyph flips with state (play/pause, subtitles on/off, liked/not) name the action
 * the tap will take, because the label is re-read from the icon each time it changes. Icons that
 * are only decoration answer null, which TalkBack skips.
 */
fun iconLabel(icon: ImageVector): String? =
    when (icon.name) {
        "PlayArrow", "PlayCircle" -> "Play"
        "Pause", "PauseCircle" -> "Pause"
        "SkipPrevious", "FastRewind" -> "Previous"
        "SkipNext", "FastForward" -> "Next"
        "Shuffle" -> "Shuffle"
        "Repeat" -> "Repeat"
        "RepeatOne" -> "Repeat one"
        "MoreVert", "MoreHoriz" -> "More options"
        "Replay5" -> "Back 5 seconds"
        "Forward5" -> "Forward 5 seconds"
        "Subtitles" -> "Show subtitles"
        "SubtitlesOff" -> "Hide subtitles"
        "Fullscreen" -> "Full screen"
        "FullscreenExit" -> "Exit full screen"
        "CheckCircle" -> "Remove from YouTube liked songs"
        "AddCircleOutline" -> "Add to YouTube liked songs"
        "Favorite" -> "Remove from Favourites"
        "FavoriteBorder" -> "Add to Favourites"
        "Info" -> "Song info"
        "KeyboardArrowDown", "ArrowForwardIos", "ArrowBackIosNew", "Close" -> "Close player"
        "Lyrics" -> "Lyrics"
        "QueueMusic" -> "Up next"
        "PlaylistAdd" -> "Add to playlist"
        "Headphones" -> "Audio output"
        "Groups" -> "Listen together"
        "Timer" -> "Sleep timer"
        "Share" -> "Share"
        else -> null
    }
