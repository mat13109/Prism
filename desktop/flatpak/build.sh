#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/../.."
if [[ $(uname -sm) != 'Linux x86_64' ]]; then
    echo 'Build the Prism Flatpak on x86-64 Linux.' >&2
    exit 1
fi

./gradlew -p desktop createDistributable
cd desktop
out=build/flatpak
mkdir -p "$out"
flatpak-builder --user --force-clean --state-dir="$out/state" --repo="$out/repo" \
    "$out/app" flatpak/com.prism.music.yml
flatpak build-bundle --runtime-repo=https://flathub.org/repo/flathub.flatpakrepo \
    "$out/repo" "$out/Prism.flatpak" com.prism.music
echo "Built $PWD/$out/Prism.flatpak"
