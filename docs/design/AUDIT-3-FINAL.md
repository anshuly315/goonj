# Goonj — third audit and final report, 2026-12-21

The brief asked for an audit, fixes, a second audit, then a last pass and a report. Audit 1 is
[AUDIT-1-BEFORE.md](AUDIT-1-BEFORE.md), audit 2 and its round-2 decisions are
[AUDIT-2-AFTER.md](AUDIT-2-AFTER.md). This round finishes the brief's remaining list. Everything
below was checked on the emulator (Medium Phone, API 37) and, where marked, on the phone.

## 1. What this round changed

| Area | Change | Checked |
| --- | --- | --- |
| Settings | The 20 groups now sit in six sections under small headings (Look and feel, Your music, Listening, YouTube, Your data, Advanced), with About last. Groups in a section join like the rows of one list: big corners outside, small ones where two meet. A search or a scope chip breaks the sections up again so a match never sits under the wrong heading. The separate "Advanced" heading item is gone; the section carries it (`SettingItem.kt`, `SettingSections`). | ✅ `after/settings-sections*.png` |
| Customisation | **Quick looks** at the top of Appearance: Goonj, Glass, Minimal, AMOLED. One tap sets style, background, glass and player layout together; the tile that matches the current mix is lit, and every part stays adjustable below (`LookPresets.kt`). | ✅ AMOLED applied and lit, Goonj re-applied after |
| AMOLED | Pages under AMOLED black still carried the tabs' colour glows. AMOLED now turns them off, as Flat does (`Theme.kt`). | Build 56 |
| Duplicates | Playlists no longer shows "+ New" above its own "Create playlist" button when empty; Favourites and other empty song pages no longer print "0 songs" above the empty state (`LocalHome.kt`). | ✅ `after/playlists-empty.png`, `after/favourites-empty.png` |
| Wording | Quick settings said "Equaliser"; everywhere else says "Equalizer". | ✅ |
| Missing artwork | Settings › Local music › **Album covers** counts albums whose files carry no cover ("10 albums (18 songs) have no cover" on the emulator). A tap looks them up on MusicBrainz and the Cover Art Archive (album and artist names only, nothing until tapped) and keeps the covers in the app; files are never changed. "Covers found online" removes them again (`LocalArtwork.kt`). | ✅ detection; lookup method proven (see §3) |
| Lyrics | Word-by-word highlighting for phone songs. It already worked for any `.lrc` or embedded lyrics with word times (`<mm:ss.cc>` before each word): proven with a test file, the highlight was in "Each" at 0:05 and at "up" at 0:08. Plain line-timed lyrics stay line by line; Goonj does not invent word times a file does not have. | ✅ `after/lyrics-words-*.png` |
| Per-output EQ | "Saved for Phone speaker" on the phone (was the model code on the emulator). | ✅ phone |
| Bars | Bottom bar and mini player no longer let page text through. | ✅ phone |
| Icon | New app icon (v2) everywhere: launcher, themed icon, notification, desktop, store. Sources in `asset/icon-source`. | ✅ build installed on the phone |

## 2. Criteria from audit 1, checked again

| # | Criterion | State now |
| --- | --- | --- |
| M1 | Text contrast ≥ 4.5:1 | Met on every banner since round 1. |
| M3 | Icon-only controls labelled | Met on the player; the new Quick looks tiles announce "Goonj look: Warm colours, plain pages, Frosted player". |
| M4 | Touch targets ≥ 48 dp | Scanned My Music, Radio, YouTube and the player. Only three controls *draw* smaller: YouTube's shelf chevron (28 dp) and "Play all"/"More" (38 dp tall), and two player buttons (42 dp). Compose widens the touch area of anything under 48 dp, so all of them still take a 48 dp tap; left as they are. Everything else flagged was a row cut off at the screen edge. |
| M5 | Glass only on the floating layer | Met since round 2. |
| M6 | One meaning per colour | Met (pale discs, round 2). |
| M10 | No duplicate controls | Met for the two the first audit listed that were still open (Playlists, Favourites). |

## 3. Things measured, not assumed

- **MusicBrainz was busy during the test.** Its global limit answered 503 (`X-RateLimit-Zone:
  global`) to every request for a while, and the first build reported that as "No covers found".
  Now it retries as `Retry-After` asks, and says "MusicBrainz is busy or out of reach. Try again in
  a few minutes" when it still cannot get an answer. On the second try the same query found
  *Thriller* (score 100) and the archive answered 307, the "cover exists" reply the app checks
  for. On the emulator, with MusicBrainz still busy, the retried run went through all 10 albums in
  78 s and found a cover for one (the count fell to "9 albums (17 songs) have no cover" and the
  cover shows in Albums); the rest are narrations and WhatsApp clips with no entries. The phone's
  library is the real test.
- **Gap between songs: about 0.12–0.15 s** (end of stream 34.742 → next track playing 34.861 on
  the emulator log). Not gapless; true gapless needs the player to hold the whole queue as one
  playlist, a large change to the playback core that was not attempted.

## 4. Scores (out of 10)

| Screen | Audit 1 | Audit 2 | Now | Why it moved |
| --- | --- | --- | --- | --- |
| My Music home | 6/6/5/6 | 8/7/7/7 | 8/7/7/7 | — |
| Album page | 5/4/5/5 | 7/8/7/7 | 7/8/7/7 | — |
| Radio home | 7/7/6/7 | 8/7/7/7 | 8/8/7/8 | RECONNECTING state, Your stats |
| Station page | 7/8/7/8 | 7/8/7/8 | 8/8/8/8 | Your listening card, honest live state |
| YouTube home | 6/7/5/7 | 7/7/7/7 | 7/7/7/7 | — |
| Full player | 6/6/6/6 | 8/7/8/8 | 8/8/8/8 | Edit lyrics, per-output EQ |
| Settings | 5/6/4/6 | 6/6/6/6 | 7/8/8/7 | Sections, Quick looks, About last |

(Visual / Use / Consistency / Interaction.)

## 5. Against the reference apps

| Reference | Where Goonj now stands |
| --- | --- |
| Poweramp | Matches its per-output EQ idea (speaker, wired, each Bluetooth device). Short of it on gapless (~0.13 s gap) and has no DVC/hi-res output path. |
| Apple Music | Same grouped-settings pattern and word-by-word lyrics when the file has word times. Apple times lines it has no word data for by its own service; Goonj shows them line by line. |
| SimpMusic | Its YouTube side is kept whole; Goonj adds phone music and radio around it under one player. |
| RadioDroid / Radio Browser | Station directory, filters and fallback match; per-station listening report and reconnect status go beyond them. |

## 6. Left open

1. **Gapless playback**: one-player playlist mode; a playback-core change, needs its own plan.
2. **Compact layout and corner radius** options from the customisation list: not built; Quick
   looks covers the "presets" part.
3. **MANGORADIO** still shows in Radio's "Jump back in", because it is in listening history.
4. **Per-output EQ** switching between outputs: only checkable with earbuds on the phone.
5. **Album covers on the real library** (phone, build 58): 48 albums had no cover. MusicBrainz
   found 2, Apple's iTunes search (added as the second source) 4 more; 42 remain, almost all
   spiritual talks, Art of Living bhajans and call/voice recordings that neither catalogue lists.
   Matching was checked by hand: "Gurudev" and "Jagadambe" are accepted, "Golmaal Returns" is
   rejected for "Golmaal 3".
