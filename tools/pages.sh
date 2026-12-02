#!/usr/bin/env bash
# Assembles the GitHub Pages source into <out-dir>: docs/ plus the en-US and ar Play screenshots, the store icon and
# feature graphic, and the web fonts (with their OFL texts) that the site links to. Used by .github/workflows/pages.yml
# and `mise run pages`; the output is git-ignored.
set -euo pipefail
out=${1:?usage: tools/pages.sh <out-dir>}
root=$(cd "$(dirname "$0")/.." && pwd)
meta=$root/fastlane/metadata/android
fonts=$root/app/src/main/res/font
licences=$root/app/src/main/assets/licenses
rm -rf "$out"
mkdir -p "$out/assets/img" "$out/assets/fonts"
cp -R "$root/docs/." "$out/"
for locale in en-US ar; do
  mkdir -p "$out/assets/screenshots/$locale"
  cp "$meta/$locale/images/phoneScreenshots/"[1-8].png "$out/assets/screenshots/$locale/"
done
cp "$meta/en-US/images/icon.png" "$out/assets/img/icon.png"
cp "$meta/en-US/images/featureGraphic.png" "$out/assets/img/feature-graphic.png"
cp "$fonts"/{inter_regular,inter_medium,inter_bold,ibm_plex_sans_arabic_regular,ibm_plex_sans_arabic_medium,ibm_plex_sans_arabic_bold,marhey_bold,rakkas_regular}.ttf "$out/assets/fonts/"
cp "$licences"/{Inter,IBMPlexSansArabic,Marhey,Rakkas}-OFL.txt "$out/assets/fonts/"
