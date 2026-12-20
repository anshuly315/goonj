# Goonj icon (v2, December 2026)

Gradient G with a play mark and echo waves (गूंज = echo) on dark navy.

- `goonj-icon-*.svg`: the adaptive-icon layers (background, foreground, monochrome) and the full icon.
- `gen.py`: writes the Android resources from those shapes.
- The master render is `asset/store/goonj_master_1024x1024.png`.

Where it is used:
- Android launcher: `androidApp/src/main/res/mipmap-anydpi-v26` and `drawable/ic_launcher_*.xml`; PNG fallbacks in `mipmap-*`.
- Themed icon and Android Auto: `drawable/ic_launcher_monochrome.xml`, `drawable/monochrome.xml`.
- Notifications and in-app logo: `drawable/mono.xml` (androidApp, core/media/media3, composeApp), same shape as `ic_stat_goonj.xml`.
- Desktop: `composeApp/icon/circle_app_icon.*` and `rounded_app_icon.*`, cut from the master.
- Store: `asset/store/*`, `fastlane/metadata/android/*/images/icon.png`; README: `docs/goonj-icon.png`.
