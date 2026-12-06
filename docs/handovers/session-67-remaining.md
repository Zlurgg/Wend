# S68 pickup — (b) fix the recorder gap, then (a) the proper interactive playtest

**The prompt review is CLOSED (pass-3 committed, S67). S67 then ran a first interactive playtest — but it
only HALF-answered the owed questions, and exposed a recorder gap.** S68 = do the small instrumentation fix
first so the read is legible, then play the games that actually exercise the post-win town-hunt + the giant
message. Full S67 detail: [`session-67`](../dev-logs/sessions/session-67-prompt-review-pass3-length.md).

## Why the S67 playtest was only half a test
6 games played (Gorongosa, Yaoundé, Guildford, Biatorbágy, Entebbe, Copenhagen — 3 in Africa, **0 USA**,
n=6 noise not a skew change). Findings:
- **`clue_reveals = 0` in ALL SIX** — the freed **post-win town-hunt clues were never exercised.** The 4
  losses never won the country (clues stay gated until `countryWon`); the 2 wins (Guildford, Biatorbágy)
  nailed the *exact town* (≤25 km bullseye) immediately, so there was no town-hunt to clue. **Still unseen.**
- **No giant came up** → "right country, wrong state" still **untested**.
- **Opener→country (Q#1) looks GOOD where the player has the knowledge:** openers gave placeable grounded
  specifics (Yaoundé: *Place du 20 Mai*, yellow shared taxi, Monument de la Réunification; Copenhagen got
  the player to Berlin/WARM 389 km). The 4 failures were **player knowledge, not clue-poverty** (user's own
  read: "more a lack of knowledge than a lack of clues"; francophone-Africa French-clue misdirect is a fair
  player trap, not a defect). Entebbe "Chinese fried rice" = **grounded** (real Entebbe venues), one mild
  FORAGER dish-venue staple ("Ugali at a Thai restaurant").

## (b) FIRST — the recorder gap (small, high-value: makes the next read legible)
The guess record's `matched` field = `result.isCorrect` = the **25 km bullseye ONLY** (`GuessScoring.kt:65`).
The **country-win** (`GameSession.commitGuess` → `wonNow` / `countryWon`) and the **verdict text Pip
actually said** are **NOT serialized**. So offline we're blind to: did a same-country guess fire the "Right
country!" phase? what did the warmth line read? (Couldn't verify Biatorbágy guess-1 Hungary/55 km → country
win from the record.) Fix `SessionRecorder` / `GuessRecord` to also log, per guess:
- `countryWon` / `reachedWin` (did this guess win the country / region),
- the resolved `label` + `countryCode` + `region` from `lookupPoint`,
- the **verdict message text** (Pip's voiced line) and any **hint text** (feeds the S69 probe),
- keep `matched` (exact win) as-is.
Add a small serialization test; don't assert prose ([[feedback-dont-unit-test-prompt-prose]]).

## (a) THEN — the interactive playtest that actually reaches the owed questions
Rebuild+install (picks up the S67 **de-friend fix** to `GUESS_VERDICT` — Pip no longer says "my friend" on
a miss; verify it live). Then play to force the two untested phases:
1. **Win the country but NOT the town** — deliberately guess the *right country, wrong city* for places you
   can localize to a country but not pinpoint → this fires the **post-win town-hunt**: does **Ask Pip**
   surface useful **town-narrower** clues? does the **arrow + warmth** feel like a hunt (Q#2)?
2. **Force a giant** — replay until a USA/CA/RU/CN/… lands → does **"right country, wrong state"** read
   right, not as *wrong country* (Q#3)?
3. Confirm Q#1 again on the legible records (opener alone → country).

## Captured for S69 (NOT S68) — responsive clue on a wrong guess
User idea + the pushback that holds: keep the hot/cold verdict, ADD a second model message that hints where
Pip went. The narrow scope (**≤3 responses, no user interaction**) was **never tested** — the
[[e2b-voice-not-referee]] findings are all from broad interactive scopes (S42 conversational, S43 20Q,
S65 judgment). Two variants (grounded-reserve = safe; "use what you know" = the weak-axis push we WANT to
probe). Full seed: [`responsive-clue-on-miss`](../plans/responsive-clue-on-miss.md). **S69, after S68's
post-win read is in hand** (needs the recorder fix to be legible).

## Parked
- **Country-weighting the anchor pick** — still ~30% USA (measured). User's design: keep a **per-country
  play-count, nudge the pick toward lower counts** (soft weight, not hard exclude — self-corrects both the
  corpus skew AND runs of one continent). Needs persistence + a weight. Data-layer/Track-B.
- **Prune the dead launcher activities** (`HarnessActivity`, `TwentyQActivity`) → one game icon.
- **`CLUE_VOICE` "the way you'd tell a friend"** — a tone simile, not addressing the user; left as-is
  (tuned anti-recital lever). Watch it if "friend" ever surfaces in a clue.

## Candidate arc — extreme-quant model spike (planned 2026-07-27)
A research pass (triggered by *Bonsai 27B*, PrismML) found two concrete moves against the E2B armature floor
+ the fetch-at-first-run deploy: **A)** upgrade at ~our download weight (Bonsai 8B Q1_0 = 1.16 GB, 8B-class /
Ternary 4B = 1.07 GB), **B)** ship *bundled* (Bonsai 4B Q1_0 = **572 MB**, clears the 1 GB Play install-time
asset-pack ceiling → no first-run fetch). All mainline-llama.cpp GGUFs (runtime swap off LiteRT-LM). Gate =
a **host-side prose read** (param-class ≠ quality at 1-bit; sub-2-bit prose unmeasured). Sequencing:
Gemma-4-E4B capacity control on the existing bench → Mac llama.cpp read on the S66 anchor set → device →
bundle. Full plan: [`extreme-quant-model-spike`](../plans/extreme-quant-model-spike.md). Not blocking S68/S69;
slots alongside the planning session, de-risks a Track-B model choice.

## Then
Planning session → Track-B clean build ([`track-b-clean-build`](../plans/track-b-clean-build.md)) — inherit
the endgame + restructure DECISIONS + the pass-3 prompt set, not this bench code.
