# Goonj (गूंज) — Handover (2026-12-20)

## What it is
Android music app combining local music, YouTube Music and world radio, with a glass UI, automatic lyrics and heavy customisation. Repo: github.com/anshuly315/goonj (laptop: D:\Repos\goonj), single branch `master` (forked from erhu; SimpMusic base + radio module). All sources GPL-3.0 — keep attribution. SimpMusic appears only in credits. Package id `io.github.anshuly315.gunjan`; backup folder still "Gunjan". Icon (v2, Dec 2026): adaptive vector in androidApp/src/main/res (drawable/ic_launcher_*.xml); sources and every place it is used in asset/icon-source/README.md.

Feature status against the master prompt, row by row: `GOONJ-CHECKLIST.md` in the repo.

## History: what we did
- 2026-11: Merged SimpMusic (base), erhu (local library), RadioDroid (logic reference); Non Stop Radio is a closed feature reference only.
- 2026-12-09: Kept the SimpMusic base and de-branded it (own package, no official-build check, no SimpMusic update/review/blog dialogs, no RSS, no Sentry/telemetry).
- 2026-12-09/10: Named Swar, then Gunjan. Zenith-style Now Playing and App look setting.
- 2026-12-12: Renamed to Goonj (गूंज).
- 2026-12-13: Khoj search bar on every tab, 3-tab bottom bar, "live bars" settings button, radio browse restyle, radio recording.
- 2026-12-18/19:
  - Player and its ⋮ menu follow the source (YouTube song, phone file, station, podcast) in all 5 layouts; Shuffle + Repeat on the main player.
  - Vybe mood search for radio; Mangoradio removed from favourites and hidden from Featured / Most loved.
  - ReplayGain for phone files; volume levelling follows the playing session.
  - Settings search fixed (finds rows letter by letter).
  - Radio: quality and format filters, several genres at once (any / all), add a stream by link, fallback to a station's other links when its stream fails. Fixed: multi-word genres/languages/countries ("Classic Rock") returned nothing.
  - My Music: Years, Album artists (and Composers, page only) pages; Recent tile; 10 tiles in 2 rows of 5 that fold to one row; Vybe tile and Folders shelf removed; Vybe's one-time setup moved to the search page.
  - Smaller tiles on My Music and Radio.
  - Full player opens in about 0.13 s instead of 0.45 s with a slow creep (PlayerPanel spring 150 → 500).
- 2026-12-20:
  - My Music and Radio tiles can be rearranged by dragging ("Arrange", or long-press a tile). Order saved per grid.
  - Merged the cloud session's Vybe crash fix (`claude/project-thread-51fwsf`) into `swar-zenith-player`; pushed to GitHub.
  - All branches combined into `master` (erhu's old master kept in its history); other branches deleted, old PRs closed; repo renamed `anshuly315/goonj`. New README with phone screenshots; BUILD_RADIO.md renamed BUILDING.md.
  - D:\Repos clean-up: old Goonj folders `gunjan-test` and `musicapp-src` deleted (their content is in git history or out of date). `_scratch/goonj-dev-backup` kept.
  - Laptop folder renamed D:\Repos\erhu → D:\Repos\goonj.

## Decisions (Anshul)
- No duplicate finder.
- 3 tabs + search bar, not the master prompt's 5 tabs.
- No Composers tile (its page stays).
- Phone counts as free only after 40–60 s with no touches; check Goonj is the front app before every tap.

## To do
- Radio: reliability and "recently checked" filters, choosing between a station's stream qualities, reporting a station, radio listening statistics.
- My Music: missing-artwork detection.
- Lyrics: edit existing lyrics; karaoke mode.
- Customisation: hide or reorder tabs, reorder home sections, corner radius, compact / spacious.
- Not yet tested on the phone: Bluetooth buttons, incoming call, network loss and reconnection, long screen-off session, rotation and tablets, restart with a mixed local + YouTube queue, the stream-fallback switch itself.
- "Focus while coding" radio mood finds nothing.
- Older: better genre icons, final icon in the Play Store listing, Waveform LIVE strip edge padding, phone re-setup (re-hide folders, re-heart Birch Street Radio).
- Repository comparison report the master prompt asks for.
- Clean-up of unused folders and notes in D:\Repos is still unapproved; nothing deleted.
- On GitHub, `master` is the separate upstream erhu project (238 commits of its own, different contributors) and is deliberately not merged.

## Building
See BUILDING.md, "Build and install on the phone".

## Working rules
Inspect code first; small changes; build and test on a device; never claim a feature works until tested; no mock data without labelling; priority: reliable playback > local music > radio > online > lyrics > glass design > customisation > performance.
