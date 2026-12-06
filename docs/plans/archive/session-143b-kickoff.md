# S143b kickoff — PLAY IT LOCALLY: A FRESH GAME, FROM THE MAC'S MODEL TO THE PAGE

> **A b-session of S143** (user, 2026-11-10): before anything is public, run the whole real pipeline on this Mac
> and play the result in a browser. S143's record: [`session-143`](../dev-logs/sessions/session-143-the-page.md).
> **Scope: generate 3 → export → serve → the user plays them in a browser ON THIS MAC → adjust the page from their
> feedback → re-play.** Get it right locally before the next step (user). Not recording (S144), not the batch (S145),
> and nothing goes to `Zlurgg/where-pip-went`.

## 0 · Settled — do not re-derive

- **The page plays pre-packaged games only.** No model runs at play time (site plan §2.3); the model writes the game
  beforehand. Playing live against the model is the iOS app (the iOS 27.1 *iPhone Duo* sim, `WEND_SIM`).
- **The pipeline:** `wend-gen` (Apple's on-device model through `tools/fm-writer`) → a game record →
  `tools/export_web_game.py` → `games/NNN.json` + `games/img/` → the page (`web/build/dist/js/productionExecutable`).
- **Only F7's London export has been played** (S143). Nothing generated since S139 has been through the page.

## 1 · The steps

1. **Build the writer:** `swiftc -O -parse-as-library tools/fm-writer/fm-writer.swift -o <scratch>/fm-writer`, then
   `<scratch>/fm-writer --info` must say AVAILABLE (the macOS 27.2 model). If it does not, stop: that is the environment,
   not the code (S132).
2. **Generate a small draw, fresh anchors:** `./gradlew :generator:installDist`, then from the checkout run
   `generator/build/install/wend-gen/bin/wend-gen --writer apple --fm-writer <scratch>/fm-writer --n 3 --out <scratch>/gen`.
   **n = 3**: this is a play test, not a batch (read `tools.md`'s `wend-gen` caveats; a re-run needs a new `--out`).
3. **Export each one:** `tools/export_web_game.py <record> --id N --out <scratch>/serve` (ids 1–3; Nominatim plus
   Commons per game, so run them one at a time). **A held game (the answer outside its polygon) is a finding**: record it.
4. **Serve:** copy the built dist into `<scratch>/serve`, run `tools/check_web_bundle.py` on it, then
   `python3 -m http.server 8743 --bind 127.0.0.1 -d <scratch>/serve`. The user plays `http://127.0.0.1:8743/?day=1`,
   `?day=2`, `?day=3` **in a browser on the Mac** (user: that is fine, so there is no phone/LAN step). The page is mobile-first;
   at desktop width the sheet becomes a side panel (`style.css` ≥ 720 px), which no one has looked at yet.
5. **The user plays; I prep and read.** Don't drive the harness for them ([[feedback-harness-driving]]).
   `tools/drive_page.mjs` is for my own screenshot checks, not for the play test.

## 2 · What to read off it

- **The user's read is the result:** fun, solvable, confusing, where it broke. Write down their words, not a score.
- **What only a fresh game can show:**
  - a REGION rung (F7 has none);
  - a landmark win (F7's landmarks sit inside its bullseye);
  - a country with a big polygon (the USA at 69 KB);
  - mask blocks (`███`) on screen;
  - clue pools with fewer than 3 clues.
- **Defects go to S143's list:** a bug in the page is fixed here (and looked at); a generation defect is the review
  gate's (S145) and goes in the record, not into a rail ([[feedback-no-change-on-one-finding]]).

## 3 · Adjust, then re-play (user: before we deploy)

- **Take the feedback as a list, in the user's words**, and sort each item: **page** (copy, layout, flow: change it
  here) or **generation** (what Pip wrote, or which clue: the review gate's, recorded, not railed).
- **Page changes:** edit `web/src/jsMain/resources/`, rebuild with `jsBrowserDistribution`, re-copy, run
  `check_web_bundle.py`, look with `drive_page.mjs`, then hand it back to the user to re-play.
  - **A rules change** (anything a `wend*` call decides) is not page copy. It needs a `game-rules` test and the suite.
  - **The page's copy is the user's**, and S143 §5 lists what is open.
- **Keep the 3 exports** (copy them out of the scratchpad, e.g. to `docs/test-results/session-143b/`). They are the
  fixtures for the re-play, and replaying the SAME games is what makes a page change comparable.

**Exit:** the user has played all 3 fresh games to the reveal on the Mac; their feedback is written in the session file
in their words; the page changes it asked for are made, looked at and re-played; and anything left for later is listed.
