# S133 kickoff — FINISH G1 (BONSAI, THEN THE STRONG ARM), THE FIXTURE, THEN THE PAGE

> **The plan is still [`web-game-and-site`](../web-game-and-site.md).** S132's record:
> [`session-132`](../../dev-logs/sessions/session-132-the-generation-run.md). This kickoff carries only
> what has to happen next, in order.

## 1 · Fixed: do not re-open

Everything fixed at S131/S132 holds. **Plus, from S132:** the public repo is
**`Zlurgg/where-pip-went`** (created, one commit, Pages off); the **15 anchors are drawn** and their
roles are fixed by draw position (1–5 blog, 6–15 game candidates) in
`docs/test-results/session-132/g1/ab-anchors.json`; **the Apple arm runs on the iOS 27.1 simulator** and
is the **macOS-27.2 host model**, not the one behind the S110–S128 numbers (verdict §0c).

## 2 · In hand

- `docs/test-results/session-132/g1/arm-apple/` — the Apple arm, 15 games, on the fixed build (mask
  and `named_landmarks` on every row). **`arm-apple-premask/` is the earlier run and is NOT
  exportable**; keep it as the record of what the fix changed. `itinerary-context.json` beside each is
  the frozen fetch.
- `tools/export_web_game.py`, `tools/blind_read.py`, and `run_ios_arm.sh generate` — what each is
  wrong about is in [`tools.md`](../../notes/tools.md) under S132.

## 3 · In order

1. **Bonsai arm** ([[project-handset-is-personal]]: 15 games, then clean up). Install the current build
   (`2a64b99` onward has the mode; `39fae2e` the record fixes). Push **both** inputs:
   `adb push docs/test-results/session-132/g1/ab-anchors.json docs/test-results/session-132/g1/arm-apple/itinerary-context.json /sdcard/Android/data/uk.co.zlurgg/files/game-sessions/`.
   **The user presses** *GENERATE whole games over captured anchors* ([[feedback-harness-driving]]).
   Pull with `tools/pull_records.sh docs/test-results/session-132/g1/arm-bonsai`. Read the count and
   the reported backend before anything else (CLAUDE.md: OpenCL failure is SILENT).
2. **The strong arm — an OPEN design question, settle it before generating.** Claude replays each
   Apple record's opener (`system_instruction` + `user_message`) and each clue (`CLUE_SYSTEM_V1` +
   `fed_slice`, byte-exact — S132 confirmed no rebuild is needed). Two things are not solved:
   - **its win discs.** `named_landmarks` comes from Kotlin's `landmarksNamedIn`; a strong text needs
     the same function run over it. A host-side harness over the shared module, not a Python port.
   - **its town clues are dealt against APPLE's opener** — the material excludes what Apple named, not
     what the strong opener named. Say so in the read's notes; do not fix it by re-dealing.
   The strong arm ships **unmasked** (plan §3), so its records set `mask_answer_terms` false.
3. **The fixture** — never one of the ten. `tools/run_ios_arm.sh ladder default 1 <dir>` (a fresh
   draw; it does not touch `ab-anchors.json`), check it is not one of the 15, then
   `tools/export_web_game.py <record> --id 0 --out ~/StudioProjects/where-pip-went/fixture`.
4. **Export all three arms** with `--id` = draw position into `g1/export-<arm>/`, then
   `tools/blind_read.py g1/blind-read.md apple=… bonsai=… strong=…`. **The read itself is G2 — the
   user's.**
5. **Then the page** (plan §6), against the fixture: verify the Google Form POST and the current
   MapLibre GL JS version first; port scoring with JS fixtures from the Kotlin tests' own values
   (Palau, the antimeridian pair); verify at phone width on fixed content.

**Watch:** a single Apple generation stalled ~900 s twice at S132 (cause unread). A slow `generate` is
not a hung one until `wait_for_batch` says so.
