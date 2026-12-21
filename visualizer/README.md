# visualizer

MilkDrop-style visualiser for Goonj.

- **Engine:** [projectM](https://github.com/projectM-visualizer/projectm) 4.1.8, vendored unmodified from the
  release tarball in `src/main/cpp/projectm` and built as its own shared library (`libprojectM-4.so`).
  Licence: GNU LGPL 2.1 (`LICENSE-projectM.txt`). Because it is a separate shared library, it can be
  replaced with any compatible build.
- **Presets:** 248 presets chosen from projectM's
  [cream-of-the-crop](https://github.com/projectM-visualizer/presets-cream-of-the-crop) pack (about 25 from each
  group, only ones that need no extra texture images), in `src/main/assets/visualizer/<group>/`.
  See `src/main/assets/visualizer-presets-LICENSE.md` for their terms.
- **Audio:** the player's final PCM reaches `VisualizerFeed` through `VisualizerTapAudioProcessor` (media3
  module), and only while a `VisualizerView` is on screen.
