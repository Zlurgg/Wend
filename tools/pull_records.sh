#!/usr/bin/env bash
# Pull the device's game records into a run directory, THEN clear the device.
#
#   tools/pull_records.sh docs/test-results/session-95/ladder-clean
#
# S94 — this exists because the two halves got separated once and it cost a ~25-minute batch. The
# standing rule was already "clear the device AFTER pulling"; the failure was running the `rm` on its
# own, as a "prep for a clean run" step, on a device whose state had been handed to someone else.
#
# So the destructive half is not available separately here. It only runs after a pull that produced
# files, and it refuses outright if there is nothing to pull — an empty pull means the records are
# somewhere else, or already gone, and either way deleting is the wrong move.
#
# `ab-anchors.json` is deliberately left on the device: it is the captured A/B anchor list, not a
# run's output, and re-capturing it costs a batch of its own.
set -euo pipefail

DEST="${1:-}"
DEVICE_DIR=/sdcard/Android/data/uk.co.zlurgg/files/game-sessions

if [[ -z "$DEST" ]]; then
    echo "usage: $0 <destination-dir>" >&2
    exit 2
fi

count=$(adb shell "ls -1 $DEVICE_DIR/game-*.json 2>/dev/null | wc -l" | tr -d '\r[:space:]')
if [[ "${count:-0}" -eq 0 ]]; then
    echo "No game-*.json on the device — nothing to pull, so nothing will be cleared." >&2
    exit 1
fi

mkdir -p "$DEST"
echo "Pulling $count record(s) → $DEST"
adb pull "$DEVICE_DIR" "$DEST" >/dev/null
# adb pull nests the source directory; flatten it so the reader can be pointed straight at $DEST.
if [[ -d "$DEST/game-sessions" ]]; then
    mv "$DEST/game-sessions"/* "$DEST"/ 2>/dev/null || true
    rmdir "$DEST/game-sessions" 2>/dev/null || true
fi

pulled=$(find "$DEST" -maxdepth 1 -name 'game-*.json' | wc -l | tr -d '[:space:]')
if [[ "$pulled" -ne "$count" ]]; then
    echo "Pulled $pulled of $count — NOT clearing the device." >&2
    exit 1
fi

adb shell "rm -f $DEVICE_DIR/game-*.json"
echo "Pulled $pulled record(s) and cleared the device. Read them with:"
echo "    python3 tools/read_ladder.py $DEST"
