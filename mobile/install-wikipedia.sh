#!/usr/bin/env bash
set -euo pipefail

adb="${ANDROID_HOME:-$HOME/Android/Sdk}/platform-tools/adb"
if [[ ! -x "$adb" ]]; then adb=adb; fi
device=()
if [[ -n "${1:-}" ]]; then device=(-s "$1"); fi
"$adb" "${device[@]}" get-state

dir=$(mktemp -d)
trap 'rm -rf "$dir"' EXIT
apk=wikipedia-2.7.50492-r-2024-06-11.apk
curl --fail --show-error --location --proto '=https' --retry 2 \
    "https://releases.wikimedia.org/mobile/android/wikipedia/stable/$apk" -o "$dir/$apk"
"$adb" "${device[@]}" install -r "$dir/$apk"
"$adb" "${device[@]}" shell pm path org.wikipedia
