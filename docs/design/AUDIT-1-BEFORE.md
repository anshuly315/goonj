# Goonj — first audit (before changes), 2026-12-21

Method: the Apple Design Skill (`apple-design`, review mode), run on the running app. Screens were
captured on the vivo phone (1216×2640, 872 songs) and on the emulator Medium_Phone_API_37
(1080×2400, 46 songs). Screenshots are in `docs/design/before/`.

Pages loaded from the skill: `accessibility.md`, `layout.md`, `typography.md`, `color.md`,
`designing-for-ios.md`, `cross-platform.md`, `tab-bars.md`, `materials.md`, `liquid-glass.md`
(review checklist), `dark-mode.md`, `playing-audio.md`, `motion.md`, `loading.md`.

Scope, as the skill sets it: Goonj is an Android-only app, so Apple's principles and foundations
apply (accessibility, colour, type, layout, writing, materials), but iOS-only conventions do not.
Where the user's brief asks for something Apple advises against (an in-app theme switch, an
AMOLED mode), the brief wins and the trade-off is named.

## 1. Architecture, in one paragraph

Kotlin, Compose Multiplatform. `composeApp` holds the shell, the YouTube Music screens, Settings
and the five Now Playing layouts; `radio` holds My Music (local library), Radio, Khoj search and
Vybe; `core/media/media3` holds **one** Media3 ExoPlayer behind `CrossfadeExoPlayerAdapter`
(crossfade, EQ, ReplayGain, sleep fade, station reconnects and link fallback); `core/data` and
`core/domain` hold Room, repositories and the hooks the radio module fills in at start-up
(`LocalLyrics`, `LocalGain`, `StationFallback`, `StationHealth`). Phone files, YouTube songs and
stations all go through that one player, one media session and one notification. There is no
second engine to remove.

## 2. Feature inventory

The full row-by-row inventory against the brief is `GOONJ-CHECKLIST.md` (✅ checked on the phone,
🟡 in the code but not fully checked, ❌ missing). In short:

| Area | Works | Missing or unchecked |
| --- | --- | --- |
| Player | One player for three sources, 5 layouts, crossfade, EQ (10 band), delay/reverb, ReplayGain, speed/pitch, sleep timer, output picker | Bluetooth buttons, call interruption, long screen-off: not tested |
| My Music | Songs, Albums, Artists, Album artists, Genres, Years, Folders, Playlists, Favourites, Recent; tag editor; Vybe mood search | Missing-artwork detection |
| Radio | ~50k stations, countries, languages, genres, presets, recording, filters (quality, format, genres, reliability), own links, quality choice, link fallback | Station report, listening stats |
| YouTube | SimpMusic's home, search, artist/album pages, playlists, lyrics | — |
| Lyrics | Embedded, LRC, synced, providers, offset, sharing | Editing, karaoke |
| Customisation | Themes, colours, 5 players, tile order | Tabs, home sections, corner radius, density |

## 3. Reference projects

| Reference | Licence / access | What Goonj takes | Decision |
| --- | --- | --- | --- |
| SimpMusic (maxrave-dev) | GPL-3.0, source | The whole base: YouTube Music, lyrics, player, Settings | Kept, credited |
| erhu (lochanpthakke) | GPL-3.0, source | Local library, Vybe on-device mood search | Kept, credited |
| RadioDroid | GPL-3.0, source | Radio Browser logic (reference only) | Adapted |
| Radio Browser | Public API | Station directory | Used |
| Poweramp | Closed source | Feature list only: EQ depth, ReplayGain, gapless, output handling | Ideas only, no code |
| Zenith | — | Earlier player-style ideas (removed later at the owner's request) | Rejected |
| Non Stop Radio, Radiojar | Closed / service | Reconnect behaviour, recording | Ideas only |

No second playback engine and no new library was added for any of these.

## 4. Measurable design criteria (the bar for the second audit)

| # | Criterion | Source |
| --- | --- | --- |
| M1 | Every text pair ≥ 4.5:1 below 18 sp, ≥ 3:1 at 18 sp+ or bold | `accessibility.md › Vision` |
| M2 | Text ≥ 11 sp; body 15–17 sp | `accessibility.md`, `typography.md` |
| M3 | Every icon-only control has a screen-reader label | `accessibility.md › Vision` (VoiceOver → TalkBack) |
| M4 | Touch targets ≥ 48 dp (Android) / 44 pt | `accessibility.md › Mobility` |
| M5 | Glass only on the floating layer (bars, mini player, sheets), never on list rows or cards | `materials.md › Liquid Glass`, `liquid-glass.md` checklist 1–2 |
| M6 | One colour means one thing; no rainbow of section colours | `color.md › Best practices` |
| M7 | One header pattern for every page | `layout.md › Visual hierarchy`, Familiarity principle |
| M8 | Content never collides with a bar; scroll edges fade | `layout.md › Visual hierarchy`, checklist 6 |
| M9 | No engineering jargon or data that doesn't apply to the item | Lens 5, `writing.md` |
| M10 | Empty states invite the next action; no duplicate controls | Lens 4–5 |

## 5. Findings

### Critical

1. **Album page: the main button is an empty white pill** (phone, `before/mm-album.png`). No icon, no
   label — it is the Play button with its content missing. Breaks M3 and Purpose.
2. **Player controls have no screen-reader labels.** On the emulator's accessibility tree only
   Favourite, Audio output and Add to playlist are labelled; Collapse, ⋮, Shuffle, Previous,
   Play/Pause, Next, Repeat, Info and Queue announce as unlabeled buttons. Breaks M3.
3. **Banner text fails contrast.** White on the page banners, measured from pixels:
   My Music subtitle 2.47:1, title 2.68:1; Radio subtitle 2.73:1; Settings subtitle 3.55:1;
   YouTube subtitle 4.13:1. The subtitles are ~12 sp and need 4.5:1; the bold titles need 3:1.
   Breaks M1.
4. **Song info shows YouTube internals for a phone file** (`before/pl-info.png`): Itag, Mime type,
   Codec, Bitrate, BPM, Key, Scale, Extract source, Play/View count, Like — all "Unknown". Breaks M9.

### High

5. **Every page header is a different colour** (Songs green, Albums gold, Favourites pink, Years
   blue, Settings lavender, YouTube pink) and the home tiles use ten different disc colours. Colour
   carries no meaning here. Breaks M6, M7.
6. **Glass in the content layer.** Settings is 15 separate glass cards, each with its own coloured
   disc; station rows, tiles and banners are glass too. Breaks M5 (`materials.md`: "Don't use
   Liquid Glass in the content layer").
7. **Content collides with the status bar** when Radio's home scrolls (`before/rd-home3.png`:
   "1364 stations" under the clock). Breaks M8.
8. *(Re-assessed in the second audit: the lyrics card shows whenever lyrics are found.)* **Lyrics are not discoverable in the default player.** With no lyrics loaded there is no lyrics
   button; "Choose lyrics" is buried in ⋮. Purpose: lyrics are a headline feature.
9. **Queue ends with an app-credits footer** ("Goonj v2.6.0 · Built on SimpMusic by maxrave-dev").
   Credits belong in About. M9.
10. **Tile labels truncate**: "Album arti…" at 11 sp. M2 is met at the floor but the label is lost.

### Medium

11. Duplicates: "Jump back in" appears as the top card and again as a shelf; Playlists has "+ New"
    and "Create playlist"; Favourites says "0 songs" above its own empty state. M10.
12. Capitalisation is mixed: "Now Playing" / "My music" (player header) / "My Music" (tab). Lens 5.
13. With 9 tiles (no history yet) the grid falls 5 + 4. The 10/12 rule only holds once Recent appears.
14. YouTube home repeats the "Easy Evenings" shelf twice (`before/yt-home2.png`).
15. Radio genre cards use five saturated colours side by side. M6.

### What works (keep)

- One player, one mini player, one search bar for three sources; the player adapts to stations.
- The floating three-tab bar with a lit current tab; the mini player above it.
- Radio's station page, filter chips and quality menu; Countries with flags and continents.
- The ⋮ menu sheet: grouped, labelled sections, a clear destructive action at the bottom.
- Empty states for Playlists and Favourites that say what to do next.
- List and player text contrast: 7.8–12:1.

## 6. Scores (out of 10)

Visual = visual quality, Use = usability, Cons = consistency, Inter = interaction quality.

| Screen | Visual | Use | Cons | Inter | Main reasons |
| --- | --- | --- | --- | --- | --- |
| My Music home | 6 | 6 | 5 | 6 | Banner contrast, rainbow tiles, duplicate Jump back in |
| Album page | 5 | 4 | 5 | 5 | Blank Play button |
| Songs / lists | 6 | 7 | 6 | 7 | Fine rows; header colour differs per page |
| Radio home | 7 | 7 | 6 | 7 | Strong content; banner contrast, status-bar collision, genre colours |
| Station page | 7 | 8 | 7 | 8 | Good; glass chips in content |
| YouTube home | 6 | 7 | 5 | 7 | Pink banner, duplicate shelf |
| Search | 7 | 8 | 7 | 7 | Clear sources; Vybe card fine |
| Full player | 6 | 6 | 6 | 6 | Plain; unlabeled controls; lyrics hidden |
| Queue | 5 | 6 | 5 | 6 | Credits footer; plain |
| Song info | 3 | 3 | 4 | 5 | Irrelevant fields |
| Settings | 5 | 6 | 4 | 6 | 15 coloured glass cards |

## 7. Fix order

Accessibility first, then conventions, then craft (the skill's order):

1. Critical 1–4.
2. High 5–7: one neutral header and tile style, glass only on floating layers, scroll edge fade.
3. High 8–10 and the Mediums.
4. Second audit on the running app, with before/after screenshots.
