#!/usr/bin/env bash
# Pull harness batch JSONs off the device, then DELETE them from the device.
#
# The device's test-results dir is write-only scratch — we pull what we want, then
# it's just tech debt. So pulling is a MOVE, not a copy: every pulled file is removed
# from the device. (docs/test-results/ is gitignored — these are local-only artifacts.)
#
#   tools/pull-results.sh            # pull all *.json → docs/test-results/, then delete from device
#   tools/pull-results.sh --purge    # delete ALL device files WITHOUT pulling (already have what we need)
#
set -euo pipefail

PKG="uk.co.zlurgg"
DEVICE_DIR="/sdcard/Android/data/${PKG}/files/test-results"
LOCAL_DIR="$(cd "$(dirname "$0")/.." && pwd)/docs/test-results"

ADB="$(command -v adb || true)"
[ -z "$ADB" ] && [ -x "$HOME/Library/Android/sdk/platform-tools/adb" ] && ADB="$HOME/Library/Android/sdk/platform-tools/adb"
[ -z "$ADB" ] && { echo "adb not found"; exit 1; }

# bash 3.2 (macOS default) has no mapfile — read line by line instead.
FILES="$("$ADB" shell "ls $DEVICE_DIR/*.json 2>/dev/null" | tr -d '\r' || true)"
if [ -z "$FILES" ]; then
  echo "no batch JSONs on device ($DEVICE_DIR)"; exit 0
fi

mkdir -p "$LOCAL_DIR"
while IFS= read -r remote; do
  [ -z "$remote" ] && continue
  name="$(basename "$remote")"
  # </dev/null on every adb call: adb reads stdin and would otherwise swallow the
  # here-string feeding this loop, so only the first file would be processed.
  if [ "${1:-}" = "--purge" ]; then
    "$ADB" shell "rm '$remote'" </dev/null && echo "purged $name"
  else
    "$ADB" pull "$remote" "$LOCAL_DIR/$name" </dev/null >/dev/null && "$ADB" shell "rm '$remote'" </dev/null && echo "pulled + removed $name"
  fi
done <<< "$FILES"
echo "done — device test-results dir is now clear."
