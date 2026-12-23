# Goonj — fourth audit: the player after the 22 Dec changes

Method: the Apple Design Skill (`apple-design`, review mode), as in audits 1–3. This round looks
only at what changed since [AUDIT-3-FINAL.md](AUDIT-3-FINAL.md): the frosted polaroid Cards
player, the taller edge-faded Classic cover, the removal of the Waveform layout, the visualizer
modes and the player gestures. Screens were captured on the vivo phone (1216×2640). Contrast was
computed from sampled pixels (WCAG relative luminance), so every ratio below is an estimate from a
screenshot, not a value read from code.

Pages read: `accessibility.md` (Vision, text sizes, contrast), `color.md`, `typography.md`,
`materials.md`, `layout.md`, `branding.md`.

Scope: Goonj is Android-only, so Apple's foundations apply (accessibility, colour, type, layout,
materials) and iOS-only conventions do not.

## Summary

Rating before fixes: **Critical issues** (one Critical, two High), all about contrast in the Cards
player. Classic passes comfortably. The Cards player's thesis is clear and memorable — the song as
a frosted polaroid in a fanned hand of cards — and that is worth keeping; the problems were in how
its glass and secondary text behaved on pale covers.

## Critical

- **What**: On a bright cover (Bryan Adams, *Waking Up the Neighbours*, a white sleeve) the
  polaroid's frosted frame turned near-white, and its white artist and album lines measured
  **1.96:1** and **1.76:1**.
- **Why**: `accessibility › Vision`: "Up to 17 pts … 4.5:1"; `materials › Liquid Glass`: use the
  regular variant "when background content might create legibility issues".
- **Fix (done)**: the black laid over the blurred cover now follows the cover's brightness (lower
  60 % of a 32×32 sample, the part the text sits over — its 75th percentile, not its mean, so a
  bright patch beside dark ones still counts): at least 22 %, deep enough that the frame's luma
  stays near 0.30 under the white veil (`ErhuPalette.frameTintFor`). A dark cover keeps the old
  look.

## Improvements

- **High — times under the seek bar**: 3.7:1 (white at 55 % on the page). `accessibility › Vision`.
  **Fix (done)**: the Cards player's secondary text is white at 78 %.
- **High — Queue tab captions** ("Now Playing", "Tap a card to play it", "Endless queue"):
  2.9–3.5:1 over the artwork-coloured page. **Fix (done)**: same 78 % white; a 20 % black wash
  over the blurred-artwork page (the backdrop the Cards player actually uses); and "Endless
  queue", a control's label, at 92 % white. The mesh backdrop's scrim went from 6→30 % to 20→40 %,
  and the tiny stream-quality caption from 45 % to 70 %.
- **Medium — the In-cover visual is square in a rounded cover.** The visualizer draws on a
  SurfaceView, which Compose cannot clip, so its corners stay square inside the polaroid's 16 dp
  cover and Classic's side fade does not reach it. Left as is: rounding it means moving the
  visualizer onto a TextureView, a larger change.
- **Low — the output chip switches on a tap.** A tap moves playback to the next output (Buds ↔
  phone speaker); the list opens on a long press. Easy to trigger by accident. Kept, since it is
  the quick switch the owner chose; worth revisiting if it bites again.

## Checked and fine

| Item | Result |
| --- | --- |
| Classic: eyebrow, artist, times | 9.0 / 7.8 / 7.8 :1 |
| Cards output chip | 5.6:1 |
| Cards lyric strip, unsung words | 3.9:1 (large text, 3:1 applies) |
| Icon-only controls on Cards | Labelled ("Blurred artwork background", "Stack the cards", "Visualizer: <mode>") |
| Back key | Closes the full player |
| Idle cost | Paused Cards player 2–3 % CPU, 0 frames (was 85–100 %, ~70 frames/s) |
| Visualizer modes | In cover, Faded controls and Full screen all work on Cards |

## After the fixes (builds 93–95)

Measured the same way, on the same screens.

| Text | Before | After | Where |
| --- | --- | --- | --- |
| Cards artist line, white cover (Bryan Adams) | 1.96 | 4.53 | phone, build 93 |
| Cards album line, white cover | 1.76 | 4.84 | phone, build 93 |
| Cards artist line, yellow cover (Golmaal 3) | 3.64 | 6.46 | emulator, build 95 |
| Cards elapsed time | 3.7 | 7.3 | phone, build 93 |
| Cards output chip | 5.6 | 6.7 | phone, build 93 |
| Queue "Now Playing" | 2.9 | 5.7 | phone, build 93 |
| Queue "Tap a card to play it" | 3.25 | 9.7 | phone, build 93 |
| Queue "Endless queue" | 3.5 | 4.46 → 7.7 at 92 % white | phone 93 / emulator 94 (dark page) |

Build 93 still averaged the cover, which is why the Golmaal card failed on the emulator; build 95
switched to the 75th percentile. Build 95 has not been on the phone yet (the phone was taken away),
so the white-cover figures above are from 93; 95 can only tint a white cover the same or darker.

## Scores (Visual / Use / Consistency / Interaction)

| Screen | Audit 3 | Audit 4 |
| --- | --- | --- |
| Full player, Classic | 8/8/8/8 | 8/8/8/8 |
| Full player, Cards | — | 8/8/8/8 |
| Cards queue tab | — | 8/7/8/8 |

Rating after fixes: **Solid**, no open Critical or High items.

## 22 Dec 2026, builds 105–110

- Classic: curved top fade; the in-cover visualizer follows the same curve from its first frame.
- Tag and cover edits show at once in the player, mini player, queue and lists, without touching playback. The notification keeps the old cover until the song next starts.
- Theme and Equalizer are sheets (`SettingsSheets`), opened from Quick settings, search and the player. All settings lists neither.
- ⋮ menus are tiles: about two-thirds of the screen instead of nearly all of it.
- Mini player ring: the wave travels for 8 s, then rests (emulator: ~24 then ~4 redraws a second).

## 23 Dec 2026, builds 113–116

- ⋮ opens a floating card tinted by the cover (`PlayerMenuCard`), light or dark with the theme, for phone songs, YouTube and radio. Each source lists only what it can do.
- Holding the cover opens `CoverMenu`: large cover, full screen, change, save, share, tags, album, lyrics, visualizer. It is the default for the long press gesture.
- Title opens the album, artist opens the artist; the top line opens the queue in Classic and Tonal.
- Tag editor: all fields, own picture, matches from Apple Music, YouTube Music and MusicBrainz. Only changed fields are written.
- A disabled `clickable` still takes touches. On the Classic and Tonal pages it kept double tap and hold from the gesture layer; it is now added only over a canvas.
- Light mode: the volume track, the red menu items and the editor's status bar icons are readable.

Checked on the emulator: hold in Classic, Tonal and Frosted; card on all three sources; saving an own picture, an online match and a typed field. Checked on the phone (114, Frosted): card and hold. Cards hold still switches the card layout, by design.

## 23 Dec 2026, builds 117–121

- Album page: the cover fades into the page itself. The old scrim used a page colour that is transparent under the gradient look and came out black, so light mode had dark text on black. The top buttons have their own shade.
- Classic's Lyrics and details cards take the colour that stands out on the cover (`getCoverCardColor`), at least 8.7:1 under white. Yellows become amber, since deep yellow reads as olive.
- A YouTube title with no album says so. "Extract source" shows for YouTube only.
- Checked on the emulator: Remove cover, Deny, title and artist on YouTube, title on radio, Classic with YouTube, radio and a song without lyrics.
- Build 122: a song without a cover gives the Lyrics card a neutral grey, and Classic's "Now playing" lines have a soft oval behind them for covers with lettering at the top.

## 23 Dec 2026, builds 123–126

- Lyrics card brighter: the most vivid colour covering at least 3% of the cover, with white text at about 6:1. This replaces the darker 8.7:1 card. Coming lines are see-through white on it, not grey.
- About shows the build number and can update the app from this project's releases page. Tested on the emulator from 125 to 126.
