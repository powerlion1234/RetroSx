#!/usr/bin/env bash
# Lädt PPSSPP (GPL-2.0-or-later) in ./ppsspp und kopiert Java-Quellen, Ressourcen und Assets in :app.
set -euo pipefail
TAG="${PPSSPP_TAG:-v1.20.4}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

if [ ! -d ppsspp/.git ]; then
  git clone --depth 1 --branch "$TAG" --recurse-submodules --shallow-submodules -j4 \
    https://github.com/hrydgard/ppsspp.git ppsspp
fi

A=ppsspp/android
M=app/src/main
mkdir -p "$M/java" "$M/res" "$M/proto" "$M/assets"
cp -r "$A/src/org" "$M/java/"
cp -r "$A/src/main/proto/." "$M/proto/"
cp -r "$A/src/main/res/." "$M/res/"
cp -r "$A/res/." "$M/res/"
cp -r "$A/normal/res/." "$M/res/"
cp -r ppsspp/assets/. "$M/assets/"
python3 scripts/patch_ppsspp.py
echo "PPSSPP $TAG vorbereitet und angepasst."
