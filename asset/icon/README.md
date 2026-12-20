# Goonj app icon (v2, 2026-12-20)

`gen.py` writes every file here and the Android resources from one set of numbers (108dp adaptive grid):

- `goonj-icon-*.svg`: source layers (foreground, background, monochrome, full) and the 512px Play Store crop.
- Android: `androidApp/src/main/res/drawable/ic_launcher_{foreground,background,monochrome}.xml` (vectors),
  `mipmap-anydpi-v26/ic_launcher(_round).xml`, legacy PNGs in `mipmap-*dpi/` (unused at minSdk 26, kept for tools),
  `drawable/ic_stat_goonj.xml` (white notification glyph).

Rules followed: layers 108dp, logo (G plus echo arcs) 66dp wide, kept to the 66dp safe zone, no shadows or masks baked in,
monochrome layer for Android 13+ themed icons, Play icon 512x512 full-square sRGB PNG with no pre-rounded corners.
