# S63 handover — endgame remaining + the automated-playtest question

**Next session = TESTING (on + off device) of the km-removed / country-win / arrow build, then tune from
what the read shows. Plus: scope the user's automated-playtest idea.**

## State at S63 close
All eight items in [`session-63-endgame-rework`](../dev-logs/sessions/session-63-endgame-rework.md)
are BUILT + installed on the OnePlus (CPH2581, real GPU) and the emulator. 278 unit tests green.
**Items 5–7 (km removed from the live thread, bands retuned, voice regraded, opener content gate,
postcard de-leak) shipped but were NOT yet playtested** — that's the first job.

## Test first (the arbiter is the human read — [[feedback-good-clue-not-no-defects]], user drives the
## device — [[feedback-harness-driving]])
Pull ~8–10 games (`adb -s <dev> pull /sdcard/Android/data/uk.co.zlurgg/files/game-sessions`) and read:
1. **Is the game now clue-first?** With no live km, can you still triangulate the *country* by probing
   band edges, or do you actually have to read Pip? (The whole point of item 5.)
2. **Does the warmth voice read as graded** — can you feel "right continent" vs "wrong side of the world"
   from the model's line? Is the band calibration (thresholds in `GuessScoring.kt`) right at country scale?
3. **Openers name their stops** (the Tangier fix, item 6) — do vague mood-filler openers still slip
   through? Check logcat `tier=… leak=… named=…` per attempt.
4. **The in-country arrow** — does ↑-rotated-to-bearing point the right way against the (now
   rotation-locked) map, and does arrow+warmth get you to the town without the number?
5. **Postcard credits** — any place still leaking through the attribution?
6. **Nail-phase feel** — is best-of-3-then-bonus a *game* now, not a solver? Yellowknife/Tangier were an
   8/7-guess grind on the OLD km build; confirm the arrow+band version isn't.

Likely tuning knobs from the read: `DistanceBand` thresholds, the `GUESS_VERDICT` prompt wording,
`MIN_NAMED_STOPS` / `ITINERARY_ATTEMPTS`, the `deLeakAttribution` stoplist.

## The automated-playtest idea (user, S63 — refined at close)
**Framing the user landed on:** an **end-to-end test that drives the real app for many repeats and
captures full logs** — NOT the billing-heavy offline guesser (parked). The worry the user raised —
"replicating a human-style guesser" — dissolves once you separate two conflated goals:

- **(A) End-to-end integration test (what we're building):** drive the real app through many games →
  full logcat (`tier=…`, the verdict flow) + `game-sessions/*.json`; catch integration/latency/geocode/
  verdict bugs, exercise every path. **For this you do NOT need a human-like guesser — you need a
  CONTROLLABLE one.** Realism is the wrong target here; coverage + determinism are.
- **(B) Guessability measurement (PARKED):** "does a naive no-lookup player reach the country from the
  clues" — this is the one that needs the human-like LLM clue-reader + is billing-heavy
  ([[project-guesser-eval-loop]], explicit-ask-only [[feedback-guesser-eval-explicit]]). The "human
  guesser is hard" problem lives ENTIRELY here, and (B) is deferred.

**Three guesser tiers — build the two LLM-free ones for (A):**
1. **Scripted / peek.** The harness may read the answer coord (it's a test) and drive chosen paths
   deterministically: a deliberate wrong-country guess (→ voiced miss), then a right-country guess (→
   country-win + arrow), then step toward the answer (→ nail). Exercises every code path; full logs;
   repeatable. This IS the end-to-end test.
2. **Blind hill-climber.** Plays using only what a human sees — the warmth band + the arrow — ignores the
   clues, moves warmer each guess. No LLM. Doubles as an **adversarial exploit check**: if a blind climber
   that never reads a clue still reaches the COUNTRY by band-probing, the band-edge-triangulation exploit
   S63's km-removal was meant to kill is still open.
3. **LLM clue-reader (PARKED = goal B).** Reads opener+clues → picks a country like a human. The billing
   one; defer.

**Mechanics — don't fake finger-taps.** Skip geo→screen conversion + `adb input tap`. Add a **dev/test
hook that injects a guess by lat/lng** straight into `placePin`/`commitGuess` (an intent extra, or an
auto-play dev button). The tap isn't the interesting part; everything downstream (scoring, reverse-geocode,
country-win, the voiced verdict, the arrow) runs for real and lands in the logs.

**Next-session shape:** build the scripted + hill-climber auto-player behind the DevDialog (or an intent),
run it over N random places headlessly, read the logs for bugs + the exploit check. Keep tier 3 (and the
offline guesser-eval) parked until the user explicitly wants the guessability metric.

## Then
Planning session → Track-B clean build ([`track-b-clean-build`](../plans/track-b-clean-build.md)). The
endgame DECISIONS (country-win, geometry-referees, arrow-as-direction, km-on-reveal-only) feed Track-B;
the clean build inherits the decisions, not this bench code.
