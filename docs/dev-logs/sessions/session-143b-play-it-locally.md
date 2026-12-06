# S143b — play it locally (2026-11-10)

> A b-session of [S143](session-143-the-page.md). Kickoff: [`session-143b-kickoff`](../../plans/archive/session-143b-kickoff.md).
> Generate 3 on the Mac's model → export → serve on `127.0.0.1:8743` → the user plays → adjust the page.

## The pipeline, run end to end

- **Writer:** `fm-writer --info` → `AVAILABLE — macOS Version 27.2 (Build 26B123)`.
- **Generator:** `wend-gen --writer apple --n 3` at `c41bb3b`, exit 0, 3 of 3 anchors with records:
  **Big Sur** (USA → California → place), **El Hierro** (Spain → place), **Zalaszentgrót** (Hungary → place).
- **Export:** none held. Big Sur carries the kickoff's two unvisited cells: a **REGION rung** and the **USA polygon
  (68.7 KB, 55/55 parts)**. Spain kept 15/17 parts at the 0.01° tolerance; El Hierro's answer is inside.
- **Bundle:** `check_web_bundle.py` PASS before and after the page changes.
- **Fixtures kept:** [`docs/test-results/session-143b/`](../../test-results/session-143b/) holds the 3 exports
  (`games/`) and their raw records (`records/`), so a re-play is on the SAME games. **Local only:** `docs/test-results/` is gitignored.

## The user's read — their words

> okay games are looking alright no the answers not imporant as we are testing ui

The answers were spoilt (I printed the anchor names after generation); the user ruled it irrelevant to a UI test.

| # | the user's words | sort | where it goes |
|---|---|---|---|
| 1 | *"games of this nature (web based rank users vs other users score, maybe we can in the future do this daily guesser points start at 100 hundred reduce score based on number of clues, guesses, point at which they gave up etc, just a simple you are in the >10% of users today"* | **rules + infrastructure** | later. The score is a `wend*` rules change (a `game-rules` test and the suite); a percentile needs somewhere to pool scores, and the site is static with no spending (site plan). Its own plan. |
| 1a | *"cheap solutiion for scoring - firebase, free database nothing about users but we could just put the scores in there and calc vs number of users to get the result"* | **infrastructure** | the user's answer to #1's pooling question. Sketch: Firebase Spark (no card, so a quota hit stops rather than bills; re-check the quotas at plan time); the reveal writes `{day, score}` and nothing else; two Firestore server-side count queries (below mine, total) give the percentile; REST via `fetch`, no SDK in the bundle; the score itself is a `game-rules` function. **Accepted limits:** spoofable (rules check shape, not honesty), a replay counts twice past a local flag, and the browser talks to Google, which the site's privacy note must say. |
| 2 | *"Pips story from the apple model seems weak - sometimes just reads as literally wiki articles, lack of story prose we should schedule a session where we attempt a bit more model tuning using our works on other"* | **generation** | later, a tuning session. Read [`tuning-rules.md`](../../notes/tuning-rules.md) and [the verdict](../../notes/apple-foundation-model-verdict.md) first; it is a fresh-anchors, paired pass, not a fix on this draw ([[feedback-no-change-on-one-finding]]). |
| 3 | *"maybe a launch page with a button to start game on making it more odvious what is going on"* | **page** | **done here** (below). |
| 4 | *"dark mode"* | **page** | **done here** (below). |
| 5 | *"take an object look at it - maybe we do a review session with an independent agent blind testing it"* | **review** | its own fresh-context session ([[feedback-session-separation]]): an agent that has not read this code plays the served page via `drive_page.mjs` and reports. |

## Page changes

- **Launch card** (`index.html`, `style.css`, `game.js`): an overlay over the map before the sheet, a title, one
  paragraph saying what the game is, and **Start Day N**. Shown on every load (no storage). **The copy is a draft and
  the user's to rewrite:** *"Pip went somewhere today and wrote about the trip. Read what Pip saw, then drop a pin on the
  map where you think Pip went. Stuck? Ask Pip for a clue."* It is the PAGE's voice, not Pip's, so it does not break the
  conceit's *"never headline the guessing"* — that rule is about what Pip writes.
- **Dark mode** (`style.css`, `game.js`): follows the system (`prefers-color-scheme`); the colour tokens are redefined
  and the map takes OpenFreeMap's `dark` style instead of `liberty`. **The map style is chosen once at load**: a live
  `setStyle` would drop the reveal's path layer, so flipping the system theme mid-game changes the sheet, not the map.
- **`drive_page.mjs` gained `WEND_SCHEME=dark|light`.** Headless Chrome inherits the HOST's appearance, and this Mac
  is in Dark, so my first "light" screenshot was dark: an unset run looks at whichever theme the host is in.

**Looked at** (390×844, both schemes): the launch card, the sheet after Start, a served clue, and the reveal (day 2,
gave up). No console errors. **Not yet looked at:** the desktop side panel (≥ 720 px) in either theme, and a pin on the
dark map.

**Open for the user:** the dark map is very dark — borders and land are low-contrast against the sheet. Whether that
plays is the user's call on the re-play.

## Status

**Exit met.** The user played the 3 games and gave the read above; the two page changes are made and looked at; the
user re-played them on the changed page: *"re-played, dark map is fine"* — the low-contrast worry is closed.

**Left for later:** scoring and the daily percentile (#1/#1a, its own plan), the story-prose tuning session (#2), the
independent blind review (#5), and the launch copy is still a draft the user may rewrite. The desktop side panel
(≥ 720 px) is still unlooked-at by me.
