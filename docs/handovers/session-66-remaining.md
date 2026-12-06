# S66 handover — S67 = pass-3 (structural length cap) + finish the prompt review, then the restructure playtest

**The S66 prompt-review tuning loop ran two passes and is MID-FLIGHT. Prompts are committed at the pass-2
state. Pass-3 is a clean pick-up: fix the opener LENGTH structurally (the last big lever), keep every pass-2
win, re-run the same 10. Then the still-owed interactive restructure playtest.** Full detail:
[`session-66`](../dev-logs/sessions/session-66-prompt-review-ab-harness.md).

## Where pass-2 landed (what's committed)
Wins to KEEP (don't relitigate): verdict-suppression restored, FORAGER picks the distinctive local dish +
names the eatery, ARCHITECT gives a concrete described detail (not a verdict), LINGUIST untouched (it won),
and the **linking lever** produces grounded multi-stop paragraphs with **no confabulated transport**.

The one unsolved problem: **openers are too long (6–9 stops) and spill into "the next day" (4/10).** Length
+ multi-day are the same issue, and it's **structural** — too much input material handed to the writer, so
it can't stay inside four-to-six stops / one day no matter what the prompt says (S47: cap the input).

## Pass-3 — do this first (structural, small, high-leverage)
1. **Cut `ITINERARY_STOP_CAP` 6 → ~4** (`Prompts.kt`) — hand the writer fewer see/do stops.
2. **Cap the eateries handed** to `buildItineraryUserMessage` (currently all of `ctx.eateries`) — e.g.
   take ~2. The eateries channel is a big part of why openers reach 8–9 stops.
   (Both are INPUT caps — the lever the S47 finding preferred over more prompt words.)
3. **Keep a firm explicit backstop** in the opener prompt: *"It all happens in one day — never write 'the
   next day' or 'the next night'."* (the pass-2 "It is one day out" alone didn't hold; the structural cap
   should do most of the work, this is the belt-and-braces).
4. **Re-run the SAME 10** and read pass-2 → pass-3: did the opener come down to 4–6 stops, did the multi-day
   bleed stop, did the linking + clue wins survive the shorter opener?

**Residual weak spots to eyeball (base-capacity noise, not obviously prompt-fixable):** Tokyo FORAGER
"fantastic sushi" (generic); Rome FORAGER skips (no_food); LINGUIST place-name-ish slips (Tokyo 東京, Rome
"Vaticano"); ARCHITECT Soltau "climbing volcano" garble / NOLA skip.

## How to run the A/B (the harness — reproducible)
Device = emulator or real device; **launch `WendActivity` (the GAME), not `HarnessActivity`** (the legacy
S29 rig A/Bs the wrong prompts). Dev tools = **hidden long-press the top-left corner** (no visible header).
1. `ab-anchors.json` (the fixed 10) is committed at `docs/dev-logs/sessions/s66-ab-artifacts/` — push it to
   the device so replay hits the same places:
   `adb push ab-anchors.json /sdcard/Android/data/uk.co.zlurgg/files/game-sessions/`
   (or Capture a fresh 10 if you want a new set).
2. Long-press corner → **"Replay A/B batch (captured)"** → wait for *"Baseline complete — 10/10"*.
3. `adb pull …/files/game-sessions/`, then `adb shell rm -f …/game-sessions/game-*.json` (keep
   `ab-anchors.json`) — [[feedback-clear-device-records-after-pull]].
4. Compare: the read scripts that built `compare-baseline-vs-pass1.md` / `compare-pass1-vs-pass2.md` are in
   the S66 session file's method; re-run with the new records folder.

**Test discipline:** don't re-add hardcoded-prose assertions ([[feedback-dont-unit-test-prompt-prose]]) —
test structure/logic/negative-invariants; prose is judged by the read.

## Then — the still-owed interactive restructure playtest (S66 brief #3, NOT done)
The whole session went to the prompt A/B (the batch path: opener + clues, no guessing). The S65 restructure
was never played interactively. Owe: **is the opener alone enough to reach the country/region** (country
phase = opener + km, no clues)? Do the **freed post-win lens clues** narrow the town and feel like a hunt?
Does the giant **"right country, wrong state"** message read right? (Play real games on the pass-3 build.)

## Parked (recorded, not S67)
- **Country-weighting the anchor pick** — confirmed ~30% USA this session (3/10). Weight down by country.
  Track-B/data-layer.
- **Prune the dead launcher activities** (`HarnessActivity`, `TwentyQActivity`) so there's one game icon.

## Then
Planning session → Track-B clean build ([`track-b-clean-build`](../plans/track-b-clean-build.md)) — inherit
the endgame + restructure DECISIONS + the simplified prompt set (the pass-N winners), not this bench code.
