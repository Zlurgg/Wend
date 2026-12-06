# Session 63 — End-game rework: best-of-3 → country-win + Pip-voiced temperature

**Build session (design settled S63-open). Reworked the endgame from the S62 "25 km bullseye = win"
(a triangulation tap-fest) into a levelled, clue-first game: get the COUNTRY to win, then nail the town
as a bonus. Built on the bench, playtested on the emulator AND the OnePlus (real GPU). Iterated live
across the session as the device read exposed problems.**

## What shipped (in the order it was built + iterated)

### 1. Best-of-3 + silent placing (the initial settled design)
- Split `guessAt` → `placePin` (moves the pin, **silent**, no score/no timeline event) + `commitGuess`
  (scores once, caps guesses, fires the verdict). A **Commit** button; placing gives no feedback until
  you commit. Structurally kills the S62 free-re-tap triangulation.
- `GameState`: `guessesUsed`, `committedPin`, `canCommit`, `verdictPending` (derived), `MAX_GUESSES=3`.

### 2. Pip VOICES the temperature (replacing the 6 hardcoded `DistanceBand` strings)
- `GemmaEngine.generate` call, `Persona.GUESS_VERDICT`, fed the computed band; the model improvises the
  warmer/colder wording. **Geometry still owns the band** ([[e2b-voice-not-referee]] — E2B is coin-flip
  on scale); the hardcoded band string is the timeout/failure **fallback** only. Behind `generateMutex`,
  typing indicator while it thinks.
- **First device read caught a leak in the prompt:** the model gave *directional* hints ("head north")
  it can't possibly know from distance alone → tightened the prompt to forbid all direction (no compass,
  no "towards the coast"), warmth-only.

### 3. Levels of winning — the WIN is the COUNTRY, not the town (user reframe from the playtest)
The pulled games showed the win (a 25 km bullseye) is mismatched with what the clues reach (country /
region), so people either lost or ground out the exact spot on the km readout. **User decision: getting
the right COUNTRY is the win; nailing the exact town is a bonus.**
- Country match = the guess pin's ISO country code == the answer's (both from Nominatim, so no
  "USA" vs "United States" mismatch). **Actual country size, not a fixed radius** (Vatican and Russia
  both work). `ReverseGeocoder.lookup` now returns `GeoLookup(label, countryCode)`; the answer's code is
  reverse-geocoded once per game and cached.
- On a country hit: an **explicit deterministic** "🎉 You've got it — that's <Country>!" message (green
  bubble), the guess cap **lifts**, and the game stays open for the bonus town-hunt.
- Exact spot (≤ bullseye) → "🎯 Spot on"; miss all three without the country → reveal (lost).

### 4. In-country direction ARROW — in the CHAT, not on the map (user idea)
Once you've got the country, each in-country guess's reply carries a **↑ arrow rotated to the exact
bearing** from your pin to Pip's spot. Because map and chat are both **north-up 2D**, the arrow points
the same way you'd drag the pin. `bearingDegrees` (pure geometry, code-owns direction). Chose the chat
arrow over a MapLibre `SymbolLayer`/`LineLayer` — far simpler, no projection/sprite work.
- **Locked map rotate + tilt** (`GestureOptions`) so north-up holds and the arrow can't desync; pan +
  zoom stay on.

### 5. Remove km from the live thread + retune bands + regrade the voice (second device read)
The OnePlus games (6/7 won, but Yellowknife in **8** guesses, Tangier in **7**, Logroño in **5**) showed
people **triangulating the km number** instead of reading the clues — 1–2 clues revealed per game, the
distance readout doing all the work. User call, agreed:
- **No exact km anywhere in the live thread** — pre-country misses, country-win, nail nudges. Exact km is
  **reveal-only** now. You can't binary-search a country you can't measure → you must read Pip.
- **Nail phase = arrow + band, no km** — in-country misses read "🔥 Red hot — still the right country,
  follow the arrow", warmth from the band, direction from the arrow.
- **Retuned `DistanceBand`** for country-scale (HOT ≤150, WARM ≤600, LUKEWARM ≤2000, COLD ≤5000) and
  **regraded the `GUESS_VERDICT` prompt** to pitch to warmth in scale terms ("right continent", "same
  corner of the world", "wrong side of the world"), never a number, never a direction. Still model-voiced.

### 6. Opener content gate (the Tangier "no activities" bug)
Tangier's opener was generic mood-filler ("a little bar… a spot where seafood was served") naming **none**
of its 12 handed stops (Kasbah, Hercules Caves, Café El-Hafa…). Cause: the opener pick only rejected
**leaks**, and a nameless opener trivially can't leak → accepted on the first attempt. **Fix:** the pick
now scores each attempt by tier — 3 = doesn't leak AND names ≥2 menu stops; 2 = doesn't leak but vague;
1 = leaks — takes the best of 3, breaks early on a tier-3. `countNamedMenuItems` reuses `namedInOpener`.
The "generate twice, pick better" pattern, now gating on **content presence**, not just leak-absence.

### 7. Postcard credit de-leak (device read)
The Wikimedia **Artist** attribution sometimes named the place (usernames like "Kyotofan99", "Photo by X,
Malaysia"). `deLeakAttribution` redacts any credit segment naming the answer (country / anchor / title, or
their word-tokens) → "Unknown author"; license + "via Wikimedia Commons" untouched. Substring match (a
word-boundary check missed exactly the username-embed case). Deterministic, known-answer-only — same
discipline as the opener's leak pre-filter ([[feedback-answer-leak-definition]]).

### 8. Auto-start + dev tools relocated
Engine `Ready` + `Phase.IDLE` → auto `startNewGame()` (default ROTATE); the S48 dev landing is gone.
The baseline-batch + sense-lens tools moved to a hidden `DevDialog` (long-press top-start corner) — the
batch runner is preserved (it generates the playtest read).

## Verification
- Compiles; **278 unit tests green** (added band-retune-compatible bearing tests + 4 `deLeakAttribution`
  tests; existing band assertions still hold under the new thresholds).
- Installed + played on the **emulator (CPU)** and the **OnePlus CPH2581 (real GPU)**. Model confirmed on
  device: `gemma-4-E2B-it.litertlm`, 2.59 GB, E2B.
- Two device reads drove items 2→5 and 6→7 live. See the pulled games in
  `scratchpad/s63-device/` (Tangier/Yellowknife/Nishiawakura + the 07-17 emulator set).

## The methodology note
The endgame arc is a **mechanic-design** loop, not a model-capability loop — every model call here is
either geometry-refereed (the verdict voice) or content-gated (the opener pick). The load-bearing
guardrail throughout: **geometry/data decides; the model only voices** ([[e2b-voice-not-referee]]).
The open question the session *didn't* answer — is the game now genuinely clue-first, or still solvable
by band-edge probing? — needs a fresh device read on the km-removed build (items 5–7 shipped but were NOT
yet playtested).

## Open / next (see handover)
- **Playtest the km-removed build** on + off device — is it clue-first now? Does the warmth voice read as
  graded? Do openers name their stops (Tangier-type)?
- **Automated playtesting** — the user's idea: drive many repeat games so the results feed iterative
  tuning. Captured in the handover: the cheap version is the offline **guesser-eval** over the recorded
  game JSONs ([[project-guesser-eval-loop]]), not UI automation.
- Then the **planning session**, then **Track-B**.
