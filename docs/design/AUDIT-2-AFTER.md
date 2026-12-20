# Goonj — second audit (after the first round of fixes), 2026-12-21

Checked on the emulator (Medium_Phone_API_37, 1080×2400, x86_64 release builds 37 and 38). The
before images are in `before/` and the after images in `after/`; the first audit is
`AUDIT-1-BEFORE.md`.

## What changed

| # | Finding (first audit) | Fix | Checked |
| --- | --- | --- | --- |
| C1 | Album Play button was an empty pill | Its icon and text were drawn in the page colour `Bg`, which is transparent with the gradient look. New `OnInk` colour for anything on an Ink fill (`RadioScreen.kt`, used in `LocalHome.kt`) | ✅ "Play" shows (`after/album.png`) |
| C2 | Player buttons had no screen-reader labels | Labels on Shuffle on/off, Previous, Play/Pause, Next, Repeat off/all/one (`PlayerControlLayout.kt`); Close player, More options, Song info, Queue, Full screen, ±5 s, subtitles, Add to playlist (`NowPlayingContentSpotify.kt`) | ✅ all 12 buttons announced in the accessibility tree |
| C3 | Banner text 2.5–4.1:1 | One rule for every banner: a light accent keeps its colour and takes dark type; a mid-tone accent is deepened until white reaches 4.5:1 at the sheened end (`bannerColors` in `GlassTiles.kt` and `RadioHome.kt`). Summary 13 → 14 sp, no text shadow needed | ✅ My Music 13.4:1, Radio 12.4:1, YouTube ≥ 4.56:1 at the lightest pixel |
| C4 | Song info listed YouTube fields as "Unknown" for phone files | Each field shows only when it has a value; the YouTube link and "Save this song" only for YouTube songs (`ModalBottomSheet.kt`) | ✅ phone file shows Title and Artists only |
| H7 | Rows scrolled under the clock | A short fade under the status bar on every Radio and My Music page (`StatusBarEdge` in `RadioScreen.kt`) | ✅ `after/radio3.png` |
| H9 | App credits under every list, the queue included | `EndOfPage` is now plain space; the GPL credit stays in Settings › About and the Credits screen | ✅ |
| M11 | "Jump back in" twice | The shelf below the card starts from the second song and is called "Recently played" | ✅ |
| M12 | "My music" vs "My Music" | Queue name now "My Music" everywhere | ✅ player header |
| M13 | 9 tiles fell 5 + 4 on a new library | Recent tile always shown, with an empty state ("Nothing played yet") | ✅ 10 tiles, two rows of five |

Re-assessed rather than fixed:

- **H8 lyrics "hidden"** — wrong call in the first audit. The default player shows a lyrics card
  under the controls whenever lyrics are found; the test song had none. A "Find lyrics" card for
  songs without lyrics is still worth adding (Low).
- **M14 YouTube shelf twice** — two different YouTube shelves that happen to share a title; this
  is YouTube's data, not the app's layout.

## Left for the owner to decide

These go against choices Anshul made himself (recorded 2026-12-12/13), so they were not changed:

1. **Colour per section (H5).** Each tile and page header has its own colour, and Settings has a
   coloured disc per group. Apple's guidance is one meaning per colour (`color.md › Best
   practices`). Option: keep the tab colours (gold, amber, rose) and make tiles and headers inside
   a tab use that tab's colour only.
2. **Glass in the content layer (H6).** Settings groups, station rows and tiles are glass cards.
   Apple keeps glass for the floating layer (`materials.md › Liquid Glass`). Option: plain tinted
   cards for content, glass only for the tab bar, mini player, search bar and sheets.
3. **Tile label "Album arti…" (H10)** truncates at 11 sp in five columns. Options: the label
   "Artists (album)", two lines, or four columns.

## Scores after this round

| Screen | Visual | Use | Cons | Inter | Change |
| --- | --- | --- | --- | --- | --- |
| My Music home | 7 | 7 | 6 | 6 | Readable banner, even grid, no duplicate shelf |
| Album page | 7 | 8 | 6 | 6 | Play visible |
| Songs / lists | 6 | 7 | 6 | 7 | — |
| Radio home | 8 | 7 | 6 | 7 | Banner contrast, scroll edge |
| Station page | 7 | 8 | 7 | 8 | — |
| YouTube home | 7 | 7 | 6 | 7 | Banner contrast |
| Search | 7 | 8 | 7 | 7 | — |
| Full player | 6 | 7 | 6 | 7 | All controls labelled |
| Queue | 6 | 6 | 6 | 6 | Credits footer gone |
| Song info | 6 | 7 | 6 | 6 | Only real fields |
| Settings | 5 | 6 | 4 | 6 | Waits on owner decision 1–2 |

Consistency stays the lowest column on every screen, and it is the one the owner's colour and
glass decisions control. The next round:

1. The owner's answers on decisions 1–3.
2. The Now Playing screen as the signature experience (brief Part 4): artwork-led colour,
   a larger cover, and lyrics in reach without scrolling.
3. Then a third audit on the phone itself, with the user's real library.

---

## Round 2 (same day): the owner's decisions, the player styles and the opening animation

### Decisions

1. **Colour per section — the middle option (Anshul).** Every section keeps its colour, but as a
   pale disc with the icon in that colour, instead of a bright filled disc, white icon and coloured
   glow; the wash behind tiles and page headers is fainter and the coloured shadows are gone.
   One rule, `SoftTint`, in `RadioScreen.kt` (Radio, My Music, page headers) and `GlassTiles.kt`
   (YouTube tiles), also used by the Settings group discs (`SettingItem.kt`).
   Images: `after/home-soft.png`, `radio-soft.png`, `yt-soft.png`, `settings-soft.png`.
2. **Glass only on the floating layer (my pick, as asked).** New `Modifier.card()` for content:
   tiles, the Jump back in card, list cards, presets, station page cards and tags, filter chips,
   country circles, Khoj mood rows and the Vybe card (21 places). Glass stays on the search fields,
   header buttons, sort pills, the banner buttons and the floating selection bar.
3. **Long tile labels (my pick).** A label may wrap to two lines ("Album / artists") instead of
   "Album arti…"; icons are top-aligned so a row stays level; the tile grew 66 → 70 dp.

### Player styles

All five checked on the emulator (`after/player-*.png`): Classic, Tonal, Frosted, Waveform, Cards.

- **Fixed: Frosted and Cards used a star for Favourite**, every other place a heart. Now a heart,
  with a screen-reader label (`AppleMusicShared.kt`).
- **Fixed: a phone song restored after a restart was treated as a video.** Its cover had no size,
  which `Track.toGenericMediaItem()` read as a video, so the cover was cropped to 16:9 (Classic,
  Tonal) and the crossfade checks treated it as a video. Ids starting `radio:` (phone files and
  stations) are now always songs (`AllExt.kt`).

### Opening the player from the mini player

Recorded with animations slowed 5× (`after/open-before.png`, `after/open-after.png`).

- **Before:** the panel opened, then the cover, title and controls slid down into place over
  several frames, and the background faded from black to the cover's colour after opening.
- **Cause 1:** Classic and Tonal work out the gap above the cover from measured parts in an effect
  that runs after the first frames, starting from 0 on every opening. Now the gap is kept for the
  app's lifetime per layout and screen height (`PlayerGapMemory`), the cover's height is one of its
  inputs, and on the first opening after a start the contents stay hidden until the gap is known
  (at most 300 ms, inside the existing fade-in).
- **Cause 2:** the cover colour started from black on every opening. The last colour is now kept
  for the current cover (`PlayerColorMemory` in `NowPlayingScreen.kt`).
- **After:** the player appears in its final layout and colour; only the cover's flight from the
  mini player moves.
- **Not measurable on the emulator:** frame smoothness. It draws in software (median frame 150 ms
  for every app), so dropped frames must be checked on the phone with `dumpsys gfxinfo`.

### Scores after round 2

| Screen | Visual | Use | Cons | Inter |
| --- | --- | --- | --- | --- |
| My Music home | 8 | 7 | 7 | 7 |
| Album page | 7 | 8 | 7 | 7 |
| Radio home | 8 | 7 | 7 | 7 |
| YouTube home | 7 | 7 | 7 | 7 |
| Full player (Classic) | 7 | 7 | 7 | 8 |
| Full player (Frosted) | 8 | 7 | 8 | 8 |
| Settings | 6 | 6 | 6 | 6 |

Still open: the same check on the phone with the real library (smoothness, light theme), and a
"Find lyrics" card for songs that have none.
