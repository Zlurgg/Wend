# Session 62 — Game-screen redesign BUILT + playtest fixes + the end-game finding

**Date:** 2026-07-16
**Branch:** `end-to-end-spike`
**Outcome:** The S61-locked game-screen redesign is built, playtested, and iterated on live; the
session's real yield is a **design finding about the end-game** (the win condition is mismatched with
the resolution the clues can reach) → S63 will rework it to Geoguessr-style graded scoring.

## What got built (the S61 design, implemented)

Split the old one-`verticalScroll`-`Column` ASKING screen into a **map pane + chat thread** surface,
structured as **two components + a root** (user's call — also keeps each file small enough to dodge an
output content-filter that tripped on a single huge file write):

- **`GameColors.kt`** (new) — the palette, extracted `internal` so all three game UI files share it.
- **`MapGuessSurface.kt`** — the map component: `GuessMap` (camera hoisted to the caller) + **`MapPane`**
  (owns `CameraState`, `+/−` zoom buttons driving `camera.position.copy(zoom=…)` — no gesture dep, so
  zoom works on the emulator where pinch is unreliable).
- **`ChatThread.kt`** (new) — the chat component: `ChatItem` + `GameState.toChatItems()` projection,
  `ChatThread` (the only scroller), and the bubbles (Pip left / player right / photo / verdict / typing).
- **`GameScreen.kt`** — the root: `GameFrame` (portrait `Column` / landscape `Row`, resizable divider),
  `ResizableSplit`, phase dispatch, action bar, reveal summary, dev/status screens, `RevealDialog`.
- **State (`GameState.kt` / `GameSession.kt`)** — the load-bearing bit: an ordered `timeline:
  List<TimelineEvent>` (the parallel `revealedClues`/`guesses` lists can't reconstruct interleave order)
  + `bestGuessResult` (fixes the S60 "closest guess showed the *last* guess" bug). Photo folded into the
  clue rotation at a pseudo-random slot (`startPrefetch`); `revealImage`/`imageRevealed` deleted; nullable
  `RevealedClue.lens/text` guarded at all sites.

Adversarial review (fresh subagent vs diff + locked plan) → **no correctness bugs** across the six risk
areas (photo-slot fires exactly once, timeline interleave correct, `bestGuessResult` true-min, ask-cap
never strands the photo, split math always-positive, nullable reads guarded). Build + unit tests green;
installed + launched clean.

## Playtest iteration (user drove the device — [[feedback-harness-driving]])

Fixes folded in live, each build-installed:

- **Reveal camera** — lands zoomed on the answer (mid zoom) instead of the whole globe, so the
  guess-vs-answer payoff is visible without hunting. (Framing *both* pins exactly = deferred polish.)
- **"Ask Pip" states** — greyed **"Pip is thinking…"** while the next clue generates; **"No more clues"**
  once the rotation is spent; enabled **"Ask Pip for a clue"** when ready.
- **Auto-scroll** — thread no longer scrolls on the initial opener load (was hiding the opener's top);
  only scrolls when a *new* clue/guess arrives.
- **Map starts at min size** (30% map / 70% chat) — read the chat first, drag the divider down to guess.
- **No "Guess here" button** — a **map tap IS the guess** (`guessAt`), scores immediately, verdict fires
  into the thread. Action bar → **Ask** + **Show me** (friendlier than "Give up").
- **No clue/attempt counts** anywhere (button, reveal summary, reveal dialog).
- **Where-you-guessed** — new async `ReverseGeocoder` (Nominatim) → the player bubble reads
  "📍 France?" (falls back to "📍 Here?"); fired *after* the verdict so it never blocks. Labels the tap,
  not the answer.
- **Emotes** on verdict bubbles (🎯🔥☀️🤔🥶🧊).
- **km back on verdicts** (reverses the S61 "band-only in-thread") — band alone was too coarse to
  converge (you could be "warm" over 400 km of coast); the km lets the player narrow. User accepted the
  triangulation.
- **Verdict voice** rewritten to Pip's first person ("Getting warm — you've the right corner of the
  world." / "about 340 km from me") so the hot/cold reply matches how Pip talks — still deterministic,
  geometry referees ([[e2b-voice-not-referee]]), we just voice it in character.
- **Map now has place labels** — base style → **OpenFreeMap "liberty"** (full OSM vector: towns/cities/
  roads/POI, free, no key), replacing the countries-only demo tiles.
- **km scale bar** — the built-in maplibre bar has no metric override (reads device locale → miles), so
  it's turned off and we draw our own always-km scale bar (computed from camera zoom+latitude, updates
  live). Attribution kept (OSM licence).
- **Postcard 429** — Coil image UA now carries a contact (Wikimedia throttles far less) + retry-on-429
  with backoff.

## The finding — the end-game is a tap-fest because the WIN is mismatched with the CONTENT

Read the 10 games played today (`adb pull …/game-sessions/`). The pattern the user flagged is stark:

| Game | Outcome | Guesses | Closest |
|---|---|---|---|
| Sydney / The Rocks | won | **1** | 10 km |
| Ouro Preto | won | **26** | 14 km |
| Shimla | gave up | **42** | 50 km |
| Xiamen / Gulangyu | gave up | 15 | 246 km |
| Ko Tao | gave up | 10 | 43 km |
| Candidasa / Charleston / N.Vancouver / Inuvik | gave up | 1–6 | 326–3871 km |

**Diagnosis.** The clues are *good* — but only to the resolution E2B can reach: **country, usually
culture/region.** Ouro Preto's feijoada + "Bom dia" + cobbled streets + baroque churches → unmistakably
colonial Minas, Brazil; Shimla's नमस्ते + chai + The Ridge + Viceregal Lodge → northern-India hill
station; Candidasa's "Selamat siang" + Legong dance → Bali. A player gets the **region** every time. But
the **win is a 25 km bullseye** — town-level pinpointing — and *nothing in the clues bridges region →
exact town* for a non-famous place (that gap is the E2B armature floor, base-model capacity, not a prompt
fix). So the only way to close it is triangulating the km readout — the tap-fest (Ouro Preto 26 taps;
Shimla 42 and still failed at 50 km). The two wins are the tell: **Sydney in 1** (you already *know* The
Rocks) vs **Ouro Preto in 26** (grind) — the win condition rewards *prior fame*, not *reading the clues*.
The km readout (added earlier this session to escape "stuck at warm") turned the endgame into a solver.

**Decision (user):** align the win with the achievable resolution → **Geoguessr one-shot + distance-graded
score.** Commit ONE guess (kills the tap-fest structurally), scored by distance on a points curve —
right-region = good score, town-exact = perfect. The km becomes a post-guess reveal, not a live solver;
"I got Brazil but not the town" becomes a satisfying near-win instead of a 26-tap grind or a give-up. Plan:
[`endgame-geoguessr-scoring`](../../plans/endgame-geoguessr-scoring.md).

## Verification

`./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest` green throughout; installed +
launched on the E2B AVD, no crashes; user playtested ~10 games on-device (the finding above).

## Files
- New: `game/GameColors.kt`, `game/ChatThread.kt`, `harness/ReverseGeocoder.kt`
- Changed: `game/GameScreen.kt` (bulk), `game/MapGuessSurface.kt`, `game/GameSession.kt`,
  `game/GameState.kt`, `game/GuessScoring.kt`, `WendApplication.kt`

## Next
S63 — build + playtest the Geoguessr graded end-game ([`endgame-geoguessr-scoring`](../../plans/endgame-geoguessr-scoring.md)),
then the Track-B planning session, then the Track-B clean build.
