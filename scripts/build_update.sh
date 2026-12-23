#!/usr/bin/env bash
# Builds and signs one numbered Goonj build on this laptop.
# Usage: scripts/build_update.sh 125 [output folder]
set -euo pipefail
cd "$(dirname "$0")/.."
N="$1"; OUT="${2:-build/updates}"; mkdir -p "$OUT"
[[ "$N" =~ ^[0-9]+$ ]] || { echo "The build number must be a whole number"; exit 1; }
export JAVA_HOME="${GOONJ_JAVA_HOME:-C:/Program Files/Android/Android Studio1/jbr}"
SDK="${ANDROID_HOME:-$LOCALAPPDATA/Android/Sdk}"; BT="${SDK//\\//}/build-tools/37.0.0"
rm -f androidApp/build/outputs/apk/release/*-unsigned.apk
./gradlew.bat :androidApp:assembleRelease -PgoonjBuild="$N" -x lintVitalAnalyzeRelease -x :kotlinYtmusicScraper:lintVitalAnalyzeAndroidMain > "$OUT/build-$N.log" 2>&1 \
  || { grep -E "^e: |went wrong" -A2 "$OUT/build-$N.log" | head -30; echo "BUILD FAILED"; exit 1; }
# The same key as every Goonj build so far; another key would mean uninstalling first.
for abi in arm64-v8a x86_64; do
  apk="$OUT/Goonj-$N-$abi.apk"
  "$BT/zipalign.exe" -f -p 4 "androidApp/build/outputs/apk/release/androidApp-$abi-release-unsigned.apk" "$apk"
  "$BT/apksigner.bat" sign --ks androidApp/gunjan-debug.keystore --ks-pass pass:android --key-pass pass:android --ks-key-alias androiddebugkey "$apk" 2>/dev/null
  "$BT/aapt2.exe" dump badging "$apk" | head -1
done
echo "BUILD SUCCESSFUL $N"
