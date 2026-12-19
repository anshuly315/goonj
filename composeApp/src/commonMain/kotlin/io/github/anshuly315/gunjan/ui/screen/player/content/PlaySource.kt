package io.github.anshuly315.gunjan.ui.screen.player.content

import com.maxrave.domain.data.radio.RadioStreams

/**
 * What the player has on now. Every Now Playing style asks the questions below instead of reading
 * the media id itself, so a YouTube song, a phone file, a live station and a podcast episode get
 * the same controls in every style.
 */
internal enum class PlaySource { YOUTUBE, PHONE, STATION, PODCAST }

internal fun playSourceOf(mediaId: String?): PlaySource =
    when {
        RadioStreams.isPodcast(mediaId) -> PlaySource.PODCAST
        RadioStreams.isPhoneSong(mediaId) -> PlaySource.PHONE
        RadioStreams.isStation(mediaId) -> PlaySource.STATION
        else -> PlaySource.YOUTUBE
    }

internal fun NowPlayingContentState.playSource(): PlaySource = playSourceOf(videoId)

/** YouTube-only extras: comments, like/dislike on YouTube, add to YouTube liked, video, canvas, share link. */
internal fun NowPlayingContentState.isYouTube(): Boolean = playSource() == PlaySource.YOUTUBE

/** Lyrics exist for songs (YouTube or phone), not for stations or podcast talk. */
internal fun NowPlayingContentState.hasLyrics(): Boolean = playSource().let { it == PlaySource.YOUTUBE || it == PlaySource.PHONE }

/** A live stream has no order to shuffle and no end to repeat. */
internal fun NowPlayingContentState.canShuffleRepeat(): Boolean = playSource() != PlaySource.STATION

/** Playlists hold songs. */
internal fun NowPlayingContentState.canAddToPlaylist(): Boolean = hasLyrics()

/** Comments are YouTube's, and only shown when the shell found a video for them. */
internal fun NowPlayingContentState.showComments(): Boolean = isYouTube() && commentsAvailable

/** A podcast episode has nowhere to be saved: no YouTube like, no favourites list. */
internal fun NowPlayingContentState.showHeart() = playSource() != PlaySource.PODCAST
