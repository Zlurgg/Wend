# S64 handover — build the post-win clue, then one combined playtest

**Next session = BUILD endgame decision #3 (a town-narrowing clue on win) FIRST, then ONE combined
device playtest covering all three (#1 win-unit scaling, #2 km-for-country-phase, #3 the new clue).
#1/#2 shipped un-played, but they don't collide with #3 — no reason to test them in a separate pass
before #3 lands. Then the parked automated-playtest scoping, then the planning session → Track-B.**

## State at S64 close
Two of the four S64 endgame decisions are BUILT (compile clean, 278 unit tests green) but **NOT yet
playtested on-device**:
1. **Win unit scales with country size** — country for normal nations, admin-1 **state/province** for
   the ~9 giants (`GIANT_COUNTRIES` = ru/ca/us/cn/br/au/in/ar/kz). Cape Canaveral now needs Florida,
   not "USA".
2. **km back for the first-3 (country-finding) guesses** — `voiceMiss` appends `· ~N km away`; km still
   hidden once you win.

Decisions #3 (post-win town clue) and #4 (soften FROZEN voice) are DESIGNED but NOT built. Full write-up
+ evidence: [`endgame-geoguessr-scoring`](../plans/endgame-geoguessr-scoring.md) ("S64 decisions"
section); the read that drove them: [`session-64`](../dev-logs/sessions/session-64-endgame-playtest-tune.md).

## Build first — decision #3, a town-narrowing clue unlocked on win
The grind's fun problem: on win we give no new info, so accuracy only improves by repeated guessing.
Fix: reserve a clue that unlocks *after* the win — Pip leans on an already-named opener stop ("remember
the launch complex? Look east on the coast"), leak-risky before the country but fair after.
**Design questions to settle in-build:**
- How many post-win clues (one? a small queue?).
- Do they cost a "clue ask" (the existing `askForClue` mechanic) or auto-surface on win?
- How to pick *which* named stop — the most locating one? A menu item not yet used?
- How to phrase so it narrows the town without pasting the guidebook (the S55 own-words pattern).
- Interaction with #1: for a giant, winning the state already shortens the hunt — is a post-win clue
  even needed there, or only for small/spread-out countries?

## Then ONE combined playtest — covers #1, #2, and #3 together
#1/#2 shipped un-played, but they don't collide with #3, so there's no reason to test them in a
separate pass first — fold everything into a single read after #3 is built (human read is the arbiter,
[[feedback-good-clue-not-no-defects]]; user drives — [[feedback-harness-driving]]). Install the debug
APK, play ~8–10 games (mix giant + small countries), pull `game-sessions/game-*.json`, read:
1. **Giant countries need the right state (#1).** Deliberately guess the right country / wrong state in
   the US/China/Canada/Australia — it should **NOT** win; getting the actual state should. Does the win
   message name the region ("that's Florida!")? Does a null region (ocean-edge, sparse geocode) fall
   back cleanly to country-win rather than soft-locking?
2. **Post-win nail-phase still feels right (#1)** for a giant — after winning the state, a guess in
   another state should still get the arrow/warmth, not a "wrong country" miss.
3. **km on the first-3 misses (#2)** — does the appended `~N km away` actually help you reason
   ("Spanish + 7,000 km = South America, not Spain")? Is it gone once you win (arrow only)?
4. **Small countries unchanged (#1)** — Hungary/Greece still win on country; no regression.
5. **The post-win clue (#3)** — does it turn the after-win grind into read-then-place? Does it narrow
   the town without re-leaking / pasting the guidebook?

Likely tuning knobs: the `GIANT_COUNTRIES` set / the implicit ~2.5–3M km² threshold (add/remove a
country if the read shows a giant slipping through or a mid-size nation feeling too hard); the km
wording/format in `voiceMiss`; `DistanceBand` thresholds if the bands still feel miscalibrated at
region scale; the #3 clue's phrasing / which-stop pick.

## Still parked (from S63) — the automated-playtest scoping
Unchanged and still deferred: build two **LLM-free, controllable** auto-players behind the DevDialog/
intent for an **end-to-end test that drives the real app for full logs** (NOT the billing-heavy offline
guesser) — (1) scripted/peek, (2) blind hill-climber (doubles as a band-triangulation exploit check).
Inject guesses by lat/lng via a test hook into `placePin`/`commitGuess`, don't fake finger-taps. The
LLM clue-reader + offline guesser-eval stay parked ([[project-guesser-eval-loop]],
[[feedback-guesser-eval-explicit]]). Full scoping in [`session-63-endgame-remaining`](session-63-endgame-remaining.md).

## Then
Planning session → Track-B clean build ([`track-b-clean-build`](../plans/track-b-clean-build.md)). The
endgame DECISIONS (country/region-win, geometry-referees, arrow-as-direction, km-in-country-phase-only)
feed Track-B; the clean build inherits the decisions, not this bench code.
