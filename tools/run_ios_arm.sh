#!/usr/bin/env bash
# S112 — run one Apple arm over the captured anchors and pull its records.
#
# The arm's economy: Apple's backend is seedless and greedy, so one draw per prompt is EXACT. A
# place-matched replay over the same `ab-anchors.json` makes two arms differ by the prompt alone,
# with no repeated sampling to average — the thing Bonsai cannot do.
#
#   tools/run_ios_arm.sh pass <n> <outdir> <armA> <armB> ...   # THE DEFAULT — one comparison
#   tools/run_ios_arm.sh fresh <arm> <n> <outdir>              # one arm, fresh, unpaired
#   tools/run_ios_arm.sh capture <n> / <arm> <outdir>          # the two halves of `pass`, by hand
#   tools/run_ios_arm.sh ladder <arm> <n> <outdir>             # S114 — WHOLE GAMES, not openers
#   tools/run_ios_arm.sh generate <arm> <outdir>               # S132 — whole games over the CAPTURE, every clue
#
# **`pass` is the unit of work: fresh anchors PER COMPARISON, paired WITHIN it** (user, S112-close).
# Those are separable concerns and the strongest design keeps both. Re-using anchors across tuning
# passes is what fits the sample ([[feedback-fresh-anchors-each-pass]]); pairing inside ONE comparison
# is what removes place variance, which is the largest noise term by a distance — Legian and Awashima
# differ from each other far more than any prompt rail differs from another.
#
# So every `pass` draws its own list, replays each arm over it, and the list is never used again.
#
# Arm names are resolved by `armRailsNamed` in commonMain, so both platforms name an arm identically
# and an unknown name is fatal rather than a silent fall back to the baseline.
set -euo pipefail

# S132 — the iOS 27.1 "iPhone Duo", the only device type that runtime accepts. The S111 device
# (E3DE9F18-…, iOS 26.5) stopped reaching the model after the host moved to macOS 27.2 / Xcode 27.1:
# the simulator forwards inference to the HOST's model and every call failed `promptTemplateNotFound`.
SIM="${WEND_SIM:-7B4CC044-44CA-4C64-86B8-DC8E12127519}"
BUNDLE=uk.co.zlurgg.Wend
DATA=$(xcrun simctl get_app_container "$SIM" "$BUNDLE" data)
RECORDS="$DATA/Documents/game-sessions"

wait_for_batch() {
    # **Wait on the EXACT completion condition, not on the app going quiet.**
    #
    # This polled for "record count held steady for 60 s" and it silently truncated an arm to 3 of 20
    # games: under the headroom cap a single opener can run to ~2,800 tokens, which is far longer than
    # the idle window, so a slow generation read as a finished batch. A batch is done when every
    # captured anchor has produced either a record or a failure — that number is known, so use it.
    #
    # The idle backstop stays, but as a FAILURE signal rather than a completion one: if nothing moves
    # for 10 minutes the arm is stuck and the run says so instead of reporting a short batch as good.
    local expected
    expected=$(python3 -c "import json,sys;print(len(json.load(open(sys.argv[1]))))" "$RECORDS/ab-anchors.json")
    local last=-1 stalled=0
    while :; do
        local n f done_n
        n=$(ls "$RECORDS" 2>/dev/null | grep -c '^game-' || true)
        f=$(python3 -c "import json,os,sys;p=sys.argv[1];print(len(json.load(open(p))) if os.path.exists(p) else 0)"             "$RECORDS/batch-failures.json" 2>/dev/null || echo 0)
        done_n=$((n + f))
        [ "$done_n" -ge "$expected" ] && { echo "  … $n records + $f failures = $expected, complete"; return 0; }
        if [ "$done_n" = "$last" ]; then stalled=$((stalled + 1)); else stalled=0; last=$done_n; fi
        # S121 — **40 was too tight, and it fired on the FETCH rather than the model.** A greedy arm
        # ran 11 of 30 with generations still landing (one at 12,341 chars / 37.8 s) while a slow
        # anchor fetch left a >10-minute gap between records. The window has to clear the SLOWEST
        # link in a game, and that is the network, not the decode.
        if [ "$stalled" -ge 120 ]; then
            echo "  !! STALLED at $done_n/$expected after 30 min — reporting SHORT, not complete"
            return 1
        fi
        sleep 15
    done
}

case "${1:-}" in
    pass)
        # One comparison: a fresh anchor draw, then every arm replayed over that same draw.
        n="${2:?usage: run_ios_arm.sh pass <n> <outdir> <arm> [<arm>...]}"
        out="${3:?usage: run_ios_arm.sh pass <n> <outdir> <arm> [<arm>...]}"
        shift 3
        [ "$#" -ge 1 ] || { echo "pass needs at least one arm"; exit 1; }
        mkdir -p "$out"
        "$0" capture "$n"
        # Keep the draw beside its results: a comparison whose anchor list is not stored next to the
        # records it produced cannot be re-read later, and S112 needed exactly that twice.
        cp "$RECORDS/ab-anchors.json" "$out/ab-anchors.json"
        for a in "$@"; do
            "$0" "$a" "$out/arm-$a"
        done
        # The frozen fetch is the proof the arms were paired — keep it with them.
        cp "$RECORDS/itinerary-context.json" "$out/itinerary-context.json" 2>/dev/null || true
        echo "── pass complete → $out"
        python3 tools/compare_arms.py "$out"/arm-* || true
        ;;
    capture)
        n="${2:?usage: run_ios_arm.sh capture <n>}"
        # Delete the OLD list first: `until [ -f ... ]` on a file that already exists returns
        # instantly and reports the previous capture as this one's result. It did exactly that once.
        # A new anchor list invalidates the frozen context keyed to the old one.
        rm -f "$RECORDS"/game-*.json "$RECORDS"/batch-failures.json "$RECORDS"/ab-anchors.json \
              "$RECORDS"/itinerary-context.json
        xcrun simctl terminate "$SIM" "$BUNDLE" 2>/dev/null || true
        xcrun simctl launch "$SIM" "$BUNDLE" -autorun -capture "$n" >/dev/null
        until [ -f "$RECORDS/ab-anchors.json" ]; do sleep 5; done
        # captureAnchors writes the file once, at the end — but the anchor pool fetch is slow, so
        # give it a beat to settle before reporting the count.
        sleep 5
        python3 -c "import json,sys;a=json.load(open(sys.argv[1]));print(f'captured {len(a)}');[print(' ',x['label']) for x in a]" \
            "$RECORDS/ab-anchors.json"
        xcrun simctl terminate "$SIM" "$BUNDLE" 2>/dev/null || true
        ;;
    ladder)
        # S114 — **whole games, not openers.** `-batch N` drives `GameSession.runLadderBatch`, the S94
        # scripted/peek auto-player: opener, every clue rung, both image channels, guesses at known
        # distances, and the record `tools/read_ladder.py` reads.
        #
        # It has been wired on iOS since S111 and was never run — S112 and S113 used `-capture` /
        # `-replay` / `-openers` exclusively, which is why every Apple record carries `ladder: []`.
        #
        # **ALWAYS a fresh random draw, and there is deliberately no replay mode** (user, S94): the
        # ladder measures STRUCTURE — does the chain build, does routing fire, do the bands spread —
        # which is near deterministic given a place, so place-matching buys no signal here and costs
        # what [[feedback-fresh-anchors-each-pass]] exists to prevent. **A CLUE PROMPT arm is a
        # different question and would need pairing this mode does not provide** — say so out loud
        # rather than reading an unpaired prompt comparison as if it were matched.
        arm="${2:?usage: run_ios_arm.sh ladder <arm> <n> <outdir>}"
        n="${3:?usage: run_ios_arm.sh ladder <arm> <n> <outdir>}"
        out="${4:?usage: run_ios_arm.sh ladder <arm> <n> <outdir>}"
        mkdir -p "$out"
        rm -f "$RECORDS"/game-*.json "$RECORDS"/batch-failures.json
        xcrun simctl terminate "$SIM" "$BUNDLE" 2>/dev/null || true
        echo "── LADDER · arm '$arm' · n=$n → $out"
        xcrun simctl launch "$SIM" "$BUNDLE" -autorun -batch "$n" -arm "$arm" >/dev/null
        last=-1; stalled=0
        while :; do
            got=$(ls "$RECORDS" 2>/dev/null | grep -c '^game-' || true)
            [ "$got" -ge "$n" ] && { echo "  … $got games"; break; }
            if [ "$got" = "$last" ]; then stalled=$((stalled + 1)); else stalled=0; last=$got; fi
            # A ladder game is many generations, so the stall window is wider than the opener modes'.
            [ "$stalled" -ge 60 ] && { echo "  !! STALLED at $got/$n — reporting SHORT"; break; }
            sleep 15
        done
        cp "$RECORDS"/game-*.json "$out"/ 2>/dev/null || true
        xcrun simctl terminate "$SIM" "$BUNDLE" 2>/dev/null || true
        echo "  arm '$arm': $(ls "$out" | grep -c '^game-' || true) games"
        python3 tools/read_ladder.py "$out" || true
        ;;
    generate)
        # S132 — **the web game's generation run**: whole games over the CAPTURED anchors, every clue
        # generated before play (`GameSession.generateCapturedLadders`). Run `capture <n>` first; a
        # second arm over the same capture meets the same frozen fetch, so keep both files.
        arm="${2:?usage: run_ios_arm.sh generate <arm> <outdir>}"
        out="${3:?usage: run_ios_arm.sh generate <arm> <outdir>}"
        [ -f "$RECORDS/ab-anchors.json" ] || { echo "no ab-anchors.json — run 'capture' first"; exit 1; }
        mkdir -p "$out"
        rm -f "$RECORDS"/game-*.json "$RECORDS"/batch-failures.json
        xcrun simctl terminate "$SIM" "$BUNDLE" 2>/dev/null || true
        echo "── GENERATE · arm '$arm' over ab-anchors.json → $out"
        xcrun simctl launch "$SIM" "$BUNDLE" -autorun -generate -arm "$arm" >/dev/null
        wait_for_batch || echo "  (kept the partial batch — read the count below before using it)"
        cp "$RECORDS"/game-*.json "$out"/ 2>/dev/null || true
        cp "$RECORDS/batch-failures.json" "$out"/ 2>/dev/null || true
        cp "$RECORDS/ab-anchors.json" "$RECORDS/itinerary-context.json" "$out"/ 2>/dev/null || true
        xcrun simctl terminate "$SIM" "$BUNDLE" 2>/dev/null || true
        echo "  arm '$arm': $(ls "$out" | grep -c '^game-' || true) games"
        python3 tools/read_ladder.py "$out" || true
        ;;
    fresh)
        # S113 — **a FRESH random draw every run.** No captured list, no replay, no two runs sharing a
        # place (user, S112-close). This is the mode the tuning session uses; `capture`/replay stays for
        # the rare case that genuinely needs a paired comparison, and saying which one a batch used is
        # part of reporting it.
        arm="${2:?usage: run_ios_arm.sh fresh <arm> <n> <outdir>}"
        n="${3:?usage: run_ios_arm.sh fresh <arm> <n> <outdir>}"
        out="${4:?usage: run_ios_arm.sh fresh <arm> <n> <outdir>}"
        mkdir -p "$out"
        rm -f "$RECORDS"/game-*.json "$RECORDS"/batch-failures.json
        xcrun simctl terminate "$SIM" "$BUNDLE" 2>/dev/null || true
        echo "── FRESH draw · arm '$arm' · n=$n → $out"
        xcrun simctl launch "$SIM" "$BUNDLE" -autorun -openers "$n" -arm "$arm" >/dev/null
        # No captured list to count against, so the expected total is the argument.
        local_expected="$n"
        last=-1; stalled=0
        while :; do
            got=$(ls "$RECORDS" 2>/dev/null | grep -c '^game-' || true)
            fai=$(python3 -c "import json,os,sys;p=sys.argv[1];print(len(json.load(open(p))) if os.path.exists(p) else 0)" \
                  "$RECORDS/batch-failures.json" 2>/dev/null || echo 0)
            done_n=$((got + fai))
            [ "$done_n" -ge "$local_expected" ] && { echo "  … $got records + $fai failures = $done_n"; break; }
            if [ "$done_n" = "$last" ]; then stalled=$((stalled + 1)); else stalled=0; last=$done_n; fi
            [ "$stalled" -ge 40 ] && { echo "  !! STALLED at $done_n/$local_expected — reporting SHORT"; break; }
            sleep 15
        done
        cp "$RECORDS"/game-*.json "$out"/ 2>/dev/null || true
        cp "$RECORDS/batch-failures.json" "$out"/ 2>/dev/null || true
        xcrun simctl terminate "$SIM" "$BUNDLE" 2>/dev/null || true
        echo "  arm '$arm': $(ls "$out" | grep -c '^game-' || true) records"
        ;;
    *)
        arm="${1:?usage: run_ios_arm.sh <arm> <outdir>}"
        out="${2:?usage: run_ios_arm.sh <arm> <outdir>}"
        [ -f "$RECORDS/ab-anchors.json" ] || { echo "no ab-anchors.json — run 'capture' first"; exit 1; }
        mkdir -p "$out"
        # Clear the RECORDS ONLY. `ab-anchors.json` and `itinerary-context.json` are what make the arms
        # comparable — the anchor list fixes the places, the frozen context fixes every part of the
        # fetch that moves between runs — the weather AND the near-pins. Deleting either turns a paired comparison into two
        # independent draws without saying so.
        rm -f "$RECORDS"/game-*.json "$RECORDS"/batch-failures.json
        xcrun simctl terminate "$SIM" "$BUNDLE" 2>/dev/null || true
        echo "── arm '$arm' → $out"
        xcrun simctl launch "$SIM" "$BUNDLE" -autorun -replay -arm "$arm" >/dev/null
        # S121 — **`|| true`, because `set -e` used to abort HERE and throw the records away.** A
        # stalled arm still produced games, and the copy below is the only thing that preserves them;
        # aborting before it turned a SHORT batch into no measurement at all. The short count is
        # reported by the line at the end, so a truncated arm is still visible — it is just no longer
        # destroyed ([[feedback-clear-device-records-after-pull]] is the same lesson from the other side).
        wait_for_batch || echo "  (kept the partial batch — read the count below before using it)"
        cp "$RECORDS"/game-*.json "$out"/ 2>/dev/null || true
        cp "$RECORDS/batch-failures.json" "$out"/ 2>/dev/null || true
        xcrun simctl terminate "$SIM" "$BUNDLE" 2>/dev/null || true
        echo "  arm '$arm': $(ls "$out" | grep -c '^game-' || true) records, \
$(python3 -c "import json,sys;print(len(json.load(open(sys.argv[1]))))" "$out/batch-failures.json" 2>/dev/null || echo 0) failures"
        ;;
esac
