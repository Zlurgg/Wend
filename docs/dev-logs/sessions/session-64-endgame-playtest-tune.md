# Session 64 — Endgame playtest read → win-unit scaling + km-for-country-phase

**Testing/tuning session. Read 10 games played on the S63 build (emulator), settled four endgame
decisions with the user, and BUILT the two small ones. The human read was the arbiter throughout
([[feedback-good-clue-not-no-defects]]); the user drove the device, I pulled + analysed
([[feedback-harness-driving]]).**

## The read (10 games, 2026-07-23, emulator)

Pulled `game-sessions/game-20260723-*.json` and read them with the user.

| Place | Reached win-unit? | In-country taps to nail town | Outcome |
|---|---|---|---|
| Tokyo/Roppongi | g1 (nailed instantly) | 0 | won |
| Cape Canaveral | g1 (**US, from West Virginia, 1,214 km**) | 6 | won |
| Albany NY | g1 (US) | 4 | won |
| Mykonos ×2 | g1 (Greece) | 4 / gave up in bonus | won / gave-up |
| Shenyang | g1 (**China, from Gansu, 1,898 km**) | 6 | won |
| Vancouver | g3 (Canada) | 3 | won |
| Putnok | g2 (Hungary) | 8 | won |
| Mexico City | never (Italy / Argentina / Australia) | — | out |
| Ambon | never (wrong continents ×3) | — | out |

Long durations (Shenyang 31 min, Mykonos 30 min) were **front-loaded idle** (app left open), not grind
— ~2 min of real play each. Not a concern.

## What held
- **km-removal landed on screen.** The `pin(...) BAND km` in the session JSON is only the recorder's
  serialization; the live `voiceMiss` handed the model the band alone and appended nothing.
- **Best-of-3-to-country works.** Mexico City and Ambon each guessed the wrong *continent* three times
  and correctly went OUT.
- **The opener content gate works.** Every opener named 3–5 real stops (Kennedy Space Center, Baradla
  Cave, Zócalo, Fuling Tomb, DAMRI bus).
- **The arrow works.** In-country pins converge on the answer.
- **Retracted the "opener leak" call from S64-open.** Kennedy Space Center / Zócalo are recall-clues,
  not country-statements — none names the country, and the Mexico City player *didn't* resolve them,
  which is exactly what a clue-requiring-recall should do ([[feedback-answer-leak-definition]],
  player-relative). "Sometimes too obvious" is a mild tuning note, not a leak.

## The three problems the user named (and the fixes)

### 1. Flat country-win is trivial for giant countries → **win unit scales with size** (BUILT)
The flaw: win difficulty is **inversely proportional to country size**. Cape Canaveral won "USA" on
guess 1 from **West Virginia (1,214 km away)**; Shenyang won "China" from **Gansu (1,898 km)** — a dart
anywhere on the landmass. Meanwhile Putnok (Hungary) and Mykonos (Greece) needed real accuracy. It also
compounds the grind: for a giant the country is a gimme, so the *whole* game becomes the clue-less
town-hunt.

Fix: for the ~9 giants (area ≳ 2.5–3M km² → `GIANT_COUNTRIES` = ru/ca/us/cn/br/au/in/ar/kz) the win
requires the same **admin-1 region** (state/province), not just the country. Cape Canaveral → **Florida**
("space coast → Florida" is knowledge, not a dart); Shenyang → **Liaoning**; Vancouver → **British
Columbia**. Requiring the right *county* for a small nation would be absurd (nobody knows Putnok is in
Borsod-Abaúj-Zemplén), so small countries stay country-level and difficulty evens out.

- `ReverseGeocoder`/`GeoLookup`: expose `region` (the admin-1 `state` Nominatim already returned at
  zoom 5 to build the "Florida, United States" label).
- `GameSession`: cache the **whole** answer geocode (`answerLookup`), not just the code.
- `GIANT_COUNTRIES` static ISO set — reference geography, like the Earth-radius constant, **not** a
  content filter ([[feedback-ai-driven-choices]]).
- `commitGuess`: `reachedWin = sameCountry && (!isGiant || sameRegion)`; the win message names the
  region for giants. **Degrades safe** — a null region falls back to country-win. After the win the
  nail-phase relaxes to same-country (a post-win guess in another state still gets the arrow, not
  "wrong country").

### 2. The warm/cold help is misleading → **km back for the first-3 (country-finding) guesses** (BUILT)
S63's km-removal was right for the *after-country* phase (infinite guesses + arrow → km =
town-triangulation tap-fest, the exploit) but **over-applied to the country phase**, where it can't be
exploited (3 guesses, no arrow, global scale) and genuinely disambiguates partial knowledge.

Evidence from the read: Mexico City's three misses — Italy (10,237 km), Argentina (7,017 km), Australia
(15,076 km) — **all read identical** ("FROZEN / wrong side of the world"), because everything past
5,000 km collapses into one band. But Argentina was 2,000 km closer and same-language — the exact
"Spanish → which continent" signal the coarse band threw away. This IS the "warm/cold is misleading"
complaint (the user genuinely didn't know Zócalo = Mexico City; imperfect recall is the real player).

- `voiceMiss` now appends `· ~N km away`, **deterministically** (not model-derived, so
  [[e2b-voice-not-referee]] holds). Fires only on a wrong-country miss = the country-finding phase; km
  stays hidden once you win (the arrow takes over, where km would be the exploit).

### 3. The after-win town-hunt is a clue-less grind → **town clue unlocked on win** (DESIGNED, NOT BUILT)
On country-win we give **no new information**, so the only way to improve accuracy is repeated spatial
guessing (Putnok = 8 in-country taps). Fix designed but deferred: reserve a clue that unlocks *after*
the win, where Pip leans on an already-named stop ("remember the launch complex? Look east on the
coast") — leak-risky before the country, fair after. Interaction with #1: for a giant, winning the
*state* already puts you close, so #1 partly pre-empts this grind. **Open for the build:** how many
post-win clues; do they cost a "clue ask"; how to pick which named stop; how to phrase without
re-leaking. → next session.

(Also parked, low priority: softening FROZEN's voice so "wrong side of the world" doesn't read as total
failure when you're conceptually close — mostly dissolved by #2.)

## Verification
- `:androidApp:compileDebugKotlin` clean; **278 unit tests green, 0 failures** (unchanged from S63).
- **Not yet playtested on-device** — #1 and #2 shipped un-played → next session tests them (see handover).

## Files
- `androidApp/.../harness/ReverseGeocoder.kt` — `GeoLookup.region` exposed.
- `androidApp/.../game/GameSession.kt` — `answerLookup` cache, `GIANT_COUNTRIES`, `reachedWin` win-unit
  logic in `commitGuess`, km appended in `voiceMiss`.
- `docs/plans/endgame-geoguessr-scoring.md` — the four decisions written up with the evidence.

## Then
Build #3 first, then ONE combined on-device playtest covering #1/#2/#3 (they don't collide, so no
separate #1/#2 pass — user's call at S64 close). Then the automated-playtest scoping (still parked from
S63), then the planning session → Track-B. Handover: [`session-64-endgame-remaining`](../handovers/session-64-endgame-remaining.md).
