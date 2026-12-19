<div align="center">

<img src="docs/goonj-icon.png" width="112" alt="Goonj icon">

# Goonj · गूंज

**Your own music, YouTube Music and world radio, in one player.**

[![Latest build](https://img.shields.io/github/v/release/anshuly315/goonj?include_prereleases&label=latest%20build)](https://github.com/anshuly315/goonj/releases/tag/latest-debug)
[![Licence: GPL-3.0](https://img.shields.io/badge/licence-GPL--3.0-blue)](LICENSE)
![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84)

</div>

Goonj ("echo" in Hindi) plays the music on your phone, streams YouTube Music, and tunes in to about 50,000 radio stations from around the world. All three go through one player, one mini player and one search bar, and the player changes to suit what is playing: a song gets lyrics and a seek bar, a station gets a LIVE strip and its stream details.

## Screenshots

<p align="center">
  <img src="docs/screenshots/my-music.png" width="24%" alt="My Music">
  <img src="docs/screenshots/radio.png" width="24%" alt="Radio">
  <img src="docs/screenshots/player.png" width="24%" alt="Player">
  <img src="docs/screenshots/genres.png" width="24%" alt="Radio genres">
</p>
<p align="center">
  <img src="docs/screenshots/station-filters.png" width="24%" alt="Station filters">
  <img src="docs/screenshots/search.png" width="24%" alt="Search">
  <img src="docs/screenshots/arrange.png" width="24%" alt="Arranging tiles">
  <img src="docs/screenshots/youtube.png" width="24%" alt="YouTube Music">
</p>

## Features

### One player for everything
- Phone files, YouTube Music and radio share one player, one mini player and one notification.
- The player and its ⋮ menu follow the source: stations get no seek bar, shuffle, repeat or lyrics; phone files get file actions; YouTube songs get YouTube actions.
- Five player layouts and two lyrics looks.
- Hearts go to the right place: a station's heart saves it to Radio favourites, a file's heart to My Music favourites.

### My Music
- Songs, Albums, Artists, Album artists, Genres, Years, Folders, Playlists, Favourites and Recent, as a grid of tiles you can fold and **rearrange by dragging**.
- A folder browser over the real folder tree, with folders you can hide.
- Pinch to resize lists and grids.
- **ReplayGain** for your files (track gain, falling back to album gain; ID3, Vorbis, MP4 and Opus R128 tags).
- **Vybe**: describe a mood ("rainy evening", "workout") and get matching songs from your own library, worked out on the phone by an on-device model.

### World radio
- About 50,000 stations from the [Radio Browser](https://www.radio-browser.info/) directory.
- Featured, Most loved, Trending, Near me, Countries (with flags), Languages, Genres, Podcasts and All stations.
- Filter station lists by minimum quality (64 / 128 / 192 kbps), format (MP3, AAC, OGG, FLAC) and **several genres at once**, matching any or all of them.
- Add your own stream by link (direct, `.pls`, `.m3u`, `.m3u8`).
- If a station's stream fails, Goonj retries it and then tries the station's other links from the directory.
- Eight presets on one screen, favourites, recently played, sleep timer and recording.
- Mood search over radio, too.

### YouTube Music
- Browse, search and play YouTube Music, with synced lyrics, an equaliser and crossfade (from SimpMusic).

### Search
- One search bar on every tab, with filters for All, My Music, Radio, YouTube and Settings.
- Searching settings finds rows as you type.

## Install

Download **Goonj-debug-arm64.apk** from the [latest build](https://github.com/anshuly315/goonj/releases/tag/latest-debug) and install it on an arm64 Android phone. Each push to `master` replaces that build.

To build it yourself, see [BUILD_RADIO.md](BUILD_RADIO.md).

## Status

[GOONJ-CHECKLIST.md](GOONJ-CHECKLIST.md) lists every planned feature with what works, what is partly done and what has not been tested on a phone yet. [HANDOVER-goonj.md](HANDOVER-goonj.md) has the history and the to-do list.

## Built on

Goonj is free software under the [GPL-3.0](LICENSE), built from:

- [SimpMusic](https://github.com/maxrave-dev/SimpMusic) by maxrave-dev: the app's base, YouTube Music, lyrics and the player. Its original README is kept in [docs/SimpMusic-README.md](docs/SimpMusic-README.md).
- [erhu](https://github.com/lochanpthakke/erhu) by Lochan Thakke and Kshitij Kekunnaya: the local library and the Vybe mood search.
- [RadioDroid](https://github.com/segler-alex/RadioDroid): reference for the radio logic.
- [Radio Browser](https://www.radio-browser.info/): the station directory.

Goonj does not bypass DRM or download restrictions.
