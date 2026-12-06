# End-game rework — best-of-3 + Pip-voiced temperature (no score)

> **BUILT S63 (2026-07-18) — evolved past this plan during the build via two device reads. What actually
> shipped: the WIN is getting the right COUNTRY (ISO country-code match — actual country size, not a
> radius), best-of-3 to reach it, then an unlimited bonus town-hunt guided by an in-CHAT direction arrow
> (rotated to the bearing) + warmth band; Pip VOICES the warmer/colder (geometry owns the band);
> **exact km is reveal-only** (removed from the live thread — it let players triangulate the country
> instead of reading clues); opener content gate (name ≥2 stops) fixes vague openers; postcard-credit
> de-leak; auto-start + hidden dev dialog. See [`session-63-endgame-rework`](../dev-logs/sessions/session-63-endgame-rework.md)
> for the build order and [`session-63-endgame-remaining`](../handovers/session-63-endgame-remaining.md)
> for what to TEST next (items 5–7 shipped un-playtested) + the automated-playtest scoping. The plan
> below is the S63-open design intent, kept for provenance — the country-win reframe and km-removal
> superseded parts of it.**

## S64 decisions — post-playtest (2026-07-23)

Ten games played on the S63 build (emulator) and read with the user. What the read settled:

**What held.** km-removal DID land on screen (the `pin(...) BAND km` in the session logs is only the
recorder's serialization — `voiceMiss` hands the model the band alone and appends nothing). Best-of-3-
to-country works: Mexico City and Ambon each guessed the wrong *continent* three times and correctly
went OUT. Openers name their stops (the content gate is working — every opener named 3–5 real places).
The arrow works — in-country pins converge on the answer. **Retracted:** the opener "leaks" (Kennedy
Space Center, Zócalo) are recall-clues, not country-statements — none names the country, and the Mexico
City player *didn't* resolve them, which is exactly what a clue-requiring-recall should do
([[feedback-answer-leak-definition]], player-relative). "Sometimes too obvious" is a mild tuning note,
not a leak.

**Four decisions (in priority order):**

1. **Scale the win UNIT to country size — country for normal nations, admin-1 (state/province) for the
   ~9 giants.** The flaw in flat country-win: difficulty is inversely proportional to country size. The
   read proved it — **Cape Canaveral won "USA" on guess 1 from West Virginia (1,214 km away); Shenyang
   won "China" from Gansu (1,898 km)** — a dart anywhere on the landmass. Meanwhile Putnok (Hungary) and
   Mykonos (Greece) needed real accuracy. It also compounds the grind: for a giant the country is a
   gimme, so the *whole* game becomes the clue-less town-hunt. Fix: for a country above a size threshold
   (~2.5–3M km² → RU, CA, US, CN, BR, AU, IN, AR, KZ), the win requires the same **state/province**, not
   just the country. Cape Canaveral → **Florida** ("space coast → Florida" is knowledge, not a dart);
   Shenyang → **Liaoning**; Vancouver → **British Columbia**. Requiring the right *county* for small
   nations would be absurd (nobody knows Putnok is in Borsod-Abaúj-Zemplén), so small countries stay
   country-level. Difficulty evens out across scales. **Feasibility:** the reverse-geocoder already
   fetches `state` at zoom=5 (it builds the "Florida, United States" label) — `GeoLookup` just needs to
   *expose* the region; the giant set is a static ~9-entry ISO list (reference geography, like the
   Earth-radius constant — not content-filtering). Degrades safe: a null region falls back to
   country-win. After the win, the nail-phase relaxes to same-country (a post-win guess in another state
   still gets the arrow, not "wrong country"). **BUILT S64.**

2. **km back for the first-3 (country/region-finding) guesses only.** The S63 km-removal was right for
   the *after-country* phase (infinite guesses + arrow → km = town-triangulation tap-fest, the exploit)
   but over-applied to the country phase, where it can't be exploited (3 guesses, no arrow, global
   scale) and genuinely disambiguates partial knowledge. **Evidence from the read:** Mexico City's three
   misses — Italy (10,237 km), Argentina (7,017 km), Australia (15,076 km) — all read *identical*
   ("FROZEN / wrong side of the world"), because everything past 5,000 km collapses into one band. But
   Argentina was 2,000 km closer and same-language — the exact "Spanish → which continent" signal the
   band threw away. With km the player sees Argentina < Italy and pushes toward the Americas. This is
   also the "warm/cold is misleading" complaint: the far-end bands are too coarse (FROZEN = half the
   planet), so "wrong side of the world" fires when you're conceptually close. km is deterministic
   (appended by us, not model-derived — [[e2b-voice-not-referee]] intact) and shows only on a
   wrong-country miss (= the country-finding phase); once you win, km disappears and the arrow takes
   over. **BUILT S64.**

3. **A town-narrowing clue unlocked on win** — BUILT S65 as `TOWN_REVEAL`, then **superseded → DROP in
   S66.** The grind's fun problem: on country-win we give **no new information**. S65 first built an
   auto-firing town-reveal (hand the model the visited places, it names the single most-locating one).
   Two problems in the first S65 playtest (Nuremberg, won Germany on g1 → town-reveal fired):
   (a) it **auto-hands the location** the instant you win — "the game just told me where it was" (and
   `picked_items` often literally contain the town, e.g. "Nuremberg Dungeons", so it states the town
   outright); (b) picking *the most recognisable/locating* place is a **judgment** task, and E2B
   narrates-from-retrieval but **can't judge** ([[e2b-voice-not-referee]], [[project-clue-gate-principle]])
   — it grabs whatever's salient, often the leakiest. **The restructure (below) supersedes it:** the
   whole clue toolkit is now post-win (freed lens clues, player-asked), which is retrieval-not-judgment
   and a hunt you opt into, not an auto-handed answer. **S66: remove `TOWN_REVEAL` (persona,
   `voiceTownReveal`, `buildTownRevealUserMessage`, the `commitGuess` trigger)** and let the freed lens
   clues be the whole town toolkit. (Recorder gap noted: town-reveal text was never logged — moot once
   dropped.)

   **The restructure (user, S65) — the real fix for the grind, and it makes #3 redundant:** clues are
   gated to unlock only *after* the country/region is won (the country phase is the **opener alone** +
   the km nudge, #2); the pre-win leak rails are **lifted** so the freed lens clues (ARCHITECT names the
   landmark, FORAGER the dish) become genuine **town-locators** instead of country-echoes. Asked one at a
   time via "Ask Pip." BUILT S65 (gate on `countryWon`, leak rails lifted from `CLUE_VOICE` + the three
   lenses, `GameScreen` pre-win hint). **Unplayed** beyond the one Nuremberg game → test in S66.

4. **Optional: soften FROZEN's voice** so "wrong side of the world entirely" doesn't read as total
   failure when you're conceptually close (right continent/language). Mostly dissolved by #2 (km gives
   the real gradient); low priority. NOT built in S64.

## The finding (why — read first)

Ten games read from the device (S62). The clues reliably get a player to **country and usually
region/culture** (feijoada + "Bom dia" + baroque churches → colonial Minas, Brazil; नमस्ते + chai + The
Ridge → N-India hill station) — but the **win was a 25 km bullseye** (town-level), and *nothing in the
clues bridges region → exact town* for a non-famous place. That gap is the E2B armature floor. So the
only way to win was triangulating the live km readout — the tap-fest:

| Game | Outcome | Guesses | Closest |
|---|---|---|---|
| Sydney / The Rocks | won | 1 | 10 km |
| Ouro Preto | won | **26** | 14 km |
| Shimla | gave up | **42** | 50 km |
| Ko Tao | gave up | 10 | 43 km |

The current win rewards *prior fame* (Sydney in 1 — you already know The Rocks), not *reading Pip's
clues* (Ouro Preto in 26 — a grind).

## The decision (user, S63)

Two moves, both aimed at killing the tap-fest while keeping the chat-thread conceit alive:

1. **Bound the guesses: best-of-3, then reveal.** One committed guess at a time, up to three. Silent
   while placing (drag/re-tap freely, no feedback until you commit). This structurally kills the
   free-re-tapping triangulation — you get three informed attempts, not infinite nudges.
2. **Pip voices the temperature.** Today the warmer/colder verdict is **6 hardcoded `DistanceBand`
   strings** (`GuessScoring.kt:41`, rendered flat at `ChatThread.kt:60`) — the S61 "robotic" complaint.
   Replace the flat string with a **live model call**: the model is handed the temperature and
   improvises Pip's line, so every guess gets a fresh, in-character warmer/colder reply in the chat
   thread. **This is the interactivity** — Pip *responds* to each guess.

**No scoring.** The game is just "work out where Pip went." Km is a reveal detail, not points. (This
retires the exp-decay score curve from the prior draft entirely.)

## The referee guardrail (load-bearing — don't relitigate)

**Geometry decides the temperature; the model only voices it.** Haversine + `DistanceBand` compute the
band from the two coordinates, exactly as now. The model is handed **the km gap AND the computed band**
("~340 km away — that's WARM") and improvises only the *wording*. It never derives the temperature from
raw km itself, because [[e2b-voice-not-referee]] found E2B is a **coin-flip on comparative/scale
reasoning** (S43) — left to judge "is 340 km warm?" it miscalibrates run-to-run and the warmer/colder
feels arbitrary. Code owns "how warm is this distance"; the model owns "how does Pip say it this time."
This is the same geometry-referees / model-voices split the codebase already lives by (`GuessScoring.kt`
comment 9–15). Verify calibration on a device batch; loosen toward raw-km-only ONLY if the anchored
version reads too samey.

## Round flow (target)

1. Read Pip's opener (whole, up-front — unchanged).
2. Ask clues to refine country → region (prefetched, unchanged mechanic).
3. Drop a pin — drag / re-tap to reposition, **silent, no feedback** while placing.
4. **Commit** the guess (guess 1 of 3). Code computes band + km; model voices Pip's warmer/colder line
   into the chat thread (typing indicator while it thinks).
5. Land in the close band → found it, go to reveal. Else refine and commit again, up to 3.
6. After the 3rd (or on "show me"), **reveal** — exact spot + your pins + distances, "play again". No
   number-as-score, just the km as a post-hoc detail.

## Settled (from the S63 design pass)

- **Best-of-3, then reveal** (not one-shot, not unlimited).
- **Silent while placing** — verdict only on commit.
- **No score** — retires the distance-graded points curve.
- **Model input = km gap + computed band**; model improvises voice; code owns scale (guardrail above).
- **Interactivity = the voiced verdict**, not model geography. No directional nudges, no "how close is
  <guess-city> to the target" reasoning (that's the scale wall).

## Still open (decide in-build / at playtest)

- **Does the model get any place flavour, or pure temperature?** Start **pure temperature** (band + km
  only — no place data) to avoid re-leaking clues or repeating them; add a teasing hint from unused menu
  items only if the verdicts feel thin. (We hold revealed-clue state if we want to dedup later.)
- **"Show me" (give up)** — keep as an out; = jump to reveal before using all 3.
- **Typing-indicator latency** — each committed guess is now a *live* model call (currently instant). On
  device that's a short "Pip is thinking". Confirm it feels chat-native, not laggy; the `generateMutex`
  already serialises it safely behind any in-flight prefetch (`GemmaEngine.kt:45`).
- **Prompt persona for the verdict voice** — a small dedicated system prompt ("you are Pip, reacting to
  how close your friend's guess landed; you're handed the temperature, just react warmly/teasingly").

## Build shape (architecture confirmed S63)

Grounding (from the code map): clues are **prefetched upfront** into a queue (`GameSession.kt:369`) — a
guess-verdict call can't collide with clue generation; all model calls serialise through `generateMutex`
(`GemmaEngine.kt:45`). All target data (secret name, answer coord, listings, image) is already in memory
in `OpenerInfo` (`GameState.kt:82–102`) — **no extra fetch needed** for the verdict call. Scoring is
already geometry-only (`GuessScoring.kt:24–67`); the verdict string is the only hardcoded piece.

- **`GameSession`** — split the current `guessAt` (scores on every tap) into:
  - `placePin(lat,lng)` — moves the pin only; **no scoring, no timeline event** (silent placing).
  - `commitGuess()` — scores once (Haversine + band as now), increments a guess counter (cap 3), fires
    the model verdict call, appends the `GuessScored` event, and ends the round on band-hit or on the 3rd.
  - Track `guessesUsed` / `guessesRemaining` in `GameState`.
- **The verdict model call** — a new `GemmaEngine.generate(...)` invocation with a Pip-reacting system
  prompt, user message = the band + km ("your friend guessed ~340 km away — WARM"). Returns Pip's line.
  Runs behind `generateMutex`; show a typing indicator on the chat thread while awaiting.
- **`GuessScoring.kt`** — keep Haversine + `DistanceBand`. The 6 hardcoded verdict strings become the
  *fallback* only (if the model call fails/times out, fall back to the flat string — don't block the
  game on the model).
- **`ChatThread` / `TimelineEvent.GuessScored`** — render the model-voiced verdict instead of
  `band.verdict`; a "📍 <place>?" player bubble + Pip's voiced reply (with typing state). Best-of-3
  means up to 3 such exchanges before reveal.
- **`GameScreen` / `MapGuessSurface`** — a **Commit** button (enabled when a pin is placed); placing is
  silent (remove the per-tap verdict). Show guesses-remaining. Reveal shows exact spot + pins + km.

## Also fold in: auto-start (drop the dev landing screen)

Remove the S48 launch landing (`GameScreen.kt:321`, `IdleBody` under `Phase.IDLE`) — its three buttons
("Start a game" / "Run baseline batch (dev)" / "Sense-lens cycle (dev)"). **The app should just start a
game on launch** (auto `startNewGame()` with the default `SenseLens.ROTATE`, as the "Start a game"
button does), skipping the landing — back to the pre-S48 auto-start behaviour. This is part of the same
"make it feel like a game, not a harness" push as the endgame rework.

- **Keep the dev instruments, just move them off the front door.** The baseline-batch runner is how we
  generate the ~10-game read for playtests — don't delete it. Relocate the batch + sense-lens controls
  to a dev-only affordance (e.g. a long-press / debug menu) so the *default* path is launch → playing,
  but the batch tool survives. (If the user would rather bin the dev tools outright, do that instead.)
- **Where:** on engine `Ready`, if `Phase.IDLE`, kick `startNewGame()` once (guard against re-firing on
  recomposition). `Phase.IDLE`/`IdleBody` then only shows for the dev entry point, or is removed.

## Testing / improvements to fold in (S63)

- **Device batch, human read** ([[feedback-good-clue-not-no-defects]], user drives —
  [[feedback-harness-driving]]): do the **voiced verdicts read as Pip** and vary run-to-run? Is the
  **temperature calibration** right (does WARM/HOT land where it should, consistently)? Does best-of-3
  feel like a *game* (deduce → commit → react → refine) rather than a solver?
- **Fallback path** — force a model timeout, confirm the hardcoded band string still shows (game never
  blocks on the verdict call).
- Carry-overs still open from S61/S62: **model-chosen emoji** in Pip's messages (deferred); framing
  *both* pins on reveal (bounding-box animate).

## Method / arbiter
- **Design settled with the user (S63 open);** build to the shape above, then playtest.
- **Human read is the arbiter** — playtest ~10 games, user drives the device.
- **Two-track:** still the bench. The decisions (best-of-3, voiced verdict, geometry-referees) feed the
  Track-B planning session; the clean build inherits the *decisions*, not this code.

## Read-first
- `docs/dev-logs/sessions/session-62-game-screen-build-and-endgame-finding.md` — the finding + the data.
- CLAUDE.md "Settled, don't relitigate" — map-pin + Haversine; geometry referees, model never referees
  ([[e2b-voice-not-referee]]). The temperature is geometry; the model only voices it.
