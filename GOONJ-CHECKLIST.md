# Goonj feature checklist

Goonj (गूंज) measured against the "Ultimate unified Android music player" master prompt.
Branch `master` (github.com/anshuly315/goonj). Last updated 2026-12-20. GitHub is in step with the laptop (cloud Vybe fix merged).

The prompt's own rule applies here: *a feature is not complete just because the UI exists.*
So every row says how its status is known.

| Mark | Meaning |
|---|---|
| ✅ | Works, and was checked on the phone (vivo V2537) in the December 2026 rounds |
| 🟡 | In the code and wired up, but not checked on the phone in these rounds |
| ◐ | Partly there; the note says what is missing |
| ❌ | Not built |
| ⏸ | Left out on purpose (Anshul's choice) |

---

## 1. One player for three sources

| Feature | Status | Notes |
|---|---|---|
| Local, YouTube Music and radio through one player | ✅ | One Media3 player, one mini player, one notification |
| Radio treated as a live stream | ✅ | LIVE strip, no seek bar, no shuffle or repeat |
| Player and ⋮ menu change with the source | ✅ | All 5 player layouts checked with a YouTube song, a phone file and a station |
| Hearts follow the source | ✅ | Station heart = Radio favourites, file heart = My Music favourites |
| Lock screen and notification controls | 🟡 | Inherited from SimpMusic |
| Bluetooth buttons | 🟡 | Not tested |
| Android Auto | 🟡 | Media library service is there; not tested in a car |
| Home-screen widgets | 🟡 | Three: Turntable, Playlists, Insights |
| Separate source adapters (local / YouTube / radio) | ◐ | Sources are told apart by media id (`radio:`, `radio:local-`, `radio:local-pod-`), not by three adapter classes |

## 2. Unified search (Khoj)

| Feature | Status | Notes |
|---|---|---|
| One search bar on every tab | ✅ | |
| Filter by source: All, My Music, Radio, YouTube, Settings | ✅ | |
| Mood search ("describe a mood") over your own music | ✅ | Vybe, on-device EmbeddingGemma |
| Mood search over radio | ✅ | Checked: workout, sleep, party, bollywood, news, calm jazz. Nonsense finds nothing. "Focus while coding" finds nothing either (known) |
| Settings search | ✅ | Fixed 2026-12-19: finds rows while typing letter by letter |
| Vybe one-time setup from search | 🟡 | Card shows only before the model is downloaded; the phone already has the model |
| Search countries, languages, genres | ✅ | |

## 3. Queue

| Feature | Status | Notes |
|---|---|---|
| Play next, add to queue, remove, clear | 🟡 | SimpMusic queue |
| Drag to reorder | 🟡 | |
| Shuffle, repeat | ✅ | Added to the main player; hidden for stations |
| Save queue as a playlist | 🟡 | |
| Queue survives a restart | 🟡 | Mixed local + YouTube queues not tested |
| One shared history and favourites list across sources | ◐ | Each source keeps its own |

## 4. World radio

| Feature | Status | Notes |
|---|---|---|
| Radio-Browser directory, about 50k stations | ✅ | |
| Home: Featured, Most loved, Trending, Jump back in, genres, presets | ✅ | Mangoradio hidden from Featured / Most loved |
| Near me | 🟡 | |
| Countries with flags, Languages, Genres | ✅ | Pinch to resize the lists. Multi-word genres ("Classic Rock") fixed 2026-12-19 |
| Favourites, recently played | ✅ | |
| 8 presets on one screen | ✅ | |
| Minimum quality filter (64 / 128 / 192 kbps) | ✅ | 192 kbps: 161 of 1000 stations |
| Format filter (MP3, AAC, OGG, FLAC) | ✅ | |
| Several genres at once (any / all) | ✅ | Rock + 80s: 94 with any, 10 with all |
| Reliability filter: "Checked today" and "Plays reliably" | 🟡 | Both on the phone: 982 of 1000 on All stations. "Plays reliably" also hides stations that failed for you; no failure recorded yet, so that part is unit-tested only |
| Add your own stream link (direct, .pls, .m3u, .m3u8) | ✅ | Groove Salad from a .pls link played |
| Song titles from the stream (ICY) and a log of songs heard | 🟡 | |
| Codec and bitrate shown | ✅ | |
| HLS streams | 🟡 | |
| Automatic reconnect | 🟡 | Up to 12 tries; network loss not tested |
| Recording | 🟡 | |
| Sleep timer, alarm | 🟡 | |
| Share station, vote, hide broken station | 🟡 | |
| Choose between a station's stream qualities | ✅ | Quality chip on the station page; kept per station. France Inter: AAC 192 picked while playing, the phone switched to an AAC decoder; back to default went back to MP3. 27 of the 100 most-played stations offer more than one |
| Automatic fallback to another stream | 🟡 | Other links from the directory after 2 failed retries; 24 of the top 60 stations have one. The switch itself not seen on the phone |
| Report a station to Radio-Browser | ❌ | Hiding it is the only option |
| Listening statistics for radio | ❌ | |
| Podcasts | 🟡 | |

## 5. My Music (local)

| Feature | Status | Notes |
|---|---|---|
| Songs, Albums, Artists, Genres, Folders, Playlists, Favourites | ✅ | Tile grid, 10 tiles in 2 rows of 5, folds to one row |
| Recently played | ✅ | Recent tile, Jump back in |
| Recently added, mixes | ✅ | "Made for you" |
| Most played | 🟡 | |
| Years | ✅ | Newest first |
| Album artists | ✅ | Split on commas; "Simon & Garfunkel" kept whole |
| Composers | ✅ ⏸ | Page works; its tile was removed at Anshul's request |
| Folder browser over the real folder tree | ✅ | Hide folders with a long press |
| Pinch to resize lists and grids | ✅ | |
| Tag editor, album-art finder, delete, set as ringtone | 🟡 | |
| Duplicate finder | ⏸ | Not wanted |
| Missing artwork detection | ❌ | |

## 6. Audio

| Feature | Status | Notes |
|---|---|---|
| ReplayGain for your files | ✅ | Track gain, falling back to album gain; ID3, Vorbis, MP4 and Opus R128 tags; +4 dB preamp. Checked: −5.5 dB applied to a tagged copy, 0 to an untagged file |
| Volume levelling for YouTube | 🟡 | Uses YouTube's loudness value |
| Normalisation follows the playing session | ✅ | Fixed: it used to stay on the previous track's session after a crossfade |
| 10-band equaliser, AutoEq headphone profiles | 🟡 | |
| Bass, treble, balance, stereo width, limiter, 8D | 🟡 | Settings › Sound › Tone & stereo. Stereo width stands in for a virtualiser |
| Delay and reverb | 🟡 | |
| Crossfade | 🟡 | |
| Gapless | 🟡 | Media3 default; not tested with a gapless album |
| Speed and pitch | 🟡 | |
| Choose audio output | 🟡 | |
| Sleep timer with fade | 🟡 | |

## 7. YouTube Music

| Feature | Status | Notes |
|---|---|---|
| Home, Explore, Charts, search, artist / album / playlist pages | 🟡 | From SimpMusic |
| Playback | ✅ | Checked with Blinding Lights |
| Radio and mixes, related songs | 🟡 | |
| Sign-in, history, liked songs | 🟡 | |
| Downloads where allowed, quality choice | 🟡 | No DRM is bypassed |
| Clear failure when YouTube changes something | 🟡 | Three extraction tiers |

## 8. Lyrics

| Feature | Status | Notes |
|---|---|---|
| LRCLIB, SimpMusic, BetterLyrics; lyrics inside your files | 🟡 | |
| Synced line by line and word by word | 🟡 | |
| Pick a different lyrics source, add lyrics by hand | 🟡 | |
| Translation, romanisation (12 languages), timing offset | 🟡 | |
| Full-screen lyrics | 🟡 | |
| Edit existing lyrics | ❌ | |
| Karaoke mode | ❌ | Closest is the "Soft focus" lyrics look |
| No fake lyrics for radio | ✅ | Lyrics greyed out for stations |

## 9. Look and customisation

| Feature | Status | Notes |
|---|---|---|
| Light, dark, AMOLED, accent colours, dynamic colour | 🟡 | |
| App looks, backgrounds, glass strength | 🟡 | |
| Fonts, animation speed | 🟡 | |
| 5 player layouts, 2 lyrics looks | ✅ | |
| Navigation: 3 tabs + search bar | ⏸ | Prompt asks for 5 tabs; 3 tabs is Anshul's choice |
| Rearrange My Music and Radio tiles | ✅ | Arrange, or long-press a tile; drag; order saved per grid |
| Hide or reorder tabs, reorder home sections | ❌ | |
| Corner radius, compact / spacious setting | ❌ | |

## 10. Smoothness

| Item | Status | Notes |
|---|---|---|
| Mini player → full player | ✅ | 2026-12-19: about 0.45 s with a slow creep before, about 0.13 s now |
| Scrolling | ✅ | No dropped frames measured while opening the player |
| Tablets, foldables, landscape, split screen | 🟡 | Not tested |

## 11. Not yet tested on the phone

The prompt's testing list, still open:
- Bluetooth buttons
- Incoming call
- Network loss and stream reconnection
- Screen off for a long session
- Rotation and large screens
- App restart with a mixed local + YouTube queue
- Lyrics sync over a whole song

## 12. Paperwork the prompt asks for

| Item | Status |
|---|---|
| This checklist | ✅ |
| Repository comparison report | ❌ |
| Architecture document | ◐ (CLAUDE.md, BUILDING.md) |
| Build and install steps | ◐ (BUILDING.md) |
| Development log | ◐ (commit messages) |

## Rules that hold throughout

- Audio and reliable playback come before looks.
- No whole GitHub projects merged; borrowed code keeps its licence (Zenith's PlayerPanel, GPL-3.0, is credited in the file).
- No credentials in code or logs.
- No DRM or download limits bypassed.
