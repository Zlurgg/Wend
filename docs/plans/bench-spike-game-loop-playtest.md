# Bench spike — end-to-end game-loop playtest (+ LINGUIST grounding), before Track-B

> **Planned S56-close (2026-07-13) for a fresh implementation/playtest session ([[feedback-session-separation]]).**
> Sequencing agreed with the user: **bench spike (this branch) → planning session once happy with results
> → Track-B Android build.** The clue-tuning arc closed (S56 — FORAGER/LINGUIST/TRANSIT levers validated);
> before committing to the clean-build architecture we spike-test the *proposed features* on the bench,
> where the harness already exists, so any feasibility gap is found here (cheap) rather than mid-clean-build.
> Track-B target is settled: **Android app, E2B fetched at first run**; iOS a later KMP→PCC port via the
> `PlaceNarrator` seam ([[project-android-poc-interim]]).

## Why this spike (the decision, recorded)

The clue arc validated clue **quality in isolation** (headless `runBatch`). We have **not** recently
playtested whether the whole thing **hangs together and is fun as a game** — opener → guess → ask for
clues → reveal. That is a *product-feasibility* question the clean-build architecture cannot answer; the
bench is the only place with the instruments to answer it cheaply. Two content add-ons ride along because
the harness is already here (rebuilding them fresh in Track-B would be wasteful): **LINGUIST opener-sign
grounding** (the one parked clue item) and **images-on-reveal** (already present — verify, don't rebuild).

## DECISIONS LOCKED (S56-close conversation, 2026-07-14)

The plan below was reviewed with the user; the open decisions are now settled:

1. **Guess mechanic → Option B: BUILD the map-pin spike here** (not defer). The playtest must test the
   *real* map-pin + Haversine + distance-band mechanic, not the current text-match. First sub-task:
   check whether the anchor's lat/long is already fetched (random-Wikivoyage); if not, that's step one.
2. **Execution order → B, then C, then A** (not the doc's original A-first):
   - **Part B (LINGUIST grounding) FIRST.** User's stated hypothesis: *the wall is translation-in-data* —
     if the pipeline doesn't hold the translated/glossed sign string, E2B can't render it, it'll
     confabulate ([[project-clue-gate-principle]] narrate-from-retrieval-not-recall). So Part B's real
     test is **"is the sign + gloss actually in the fetched data?"** If not → the honest finding is
     "needs a dedicated sign source = a Track-B data item," not a prompt fix.
   - **Part C (images) SECOND — a BUILD, not just a verify** (see revised Part C): images become a
     **click-to-reveal additional clue**, pulled out of the always-on view. We've never eyeballed the
     images — check them visually here too.
   - **Part A (end-to-end playtest) LAST** — once B + C + the map-pin mechanic are in place, play the
     full loop (~5–8 rounds), **iterate (change → re-read → repeat) till satisfied, then LOCK IN.**
3. **After lock-in → end session.** Next is a **planning session for the real build** (clean dev/product
   split as a plan), then a separate **build-new-app session**.

## KEY FINDING from the code map — the guess mechanic is NOT the "settled" one (RESOLVED → Option B above)

The docs (CLAUDE.md "Settled, don't relitigate") describe the guess mechanic as a **map pin + Haversine
distance** with a graded distance-band scoring overlay, and say `GuessMatching.kt` is *deleted in the clean
build*. **But the bench today does none of that** — the current guess is **plain place-name text-matching**:

- `game/GuessMatching.kt` — `matchesGuess(guess, anchorLabel)` extracts tokens from the anchor label
  (full label + slash-split halves + words ≥5 chars, minus stop words) and returns true if the typed guess
  substring-contains any token. **No map, no pin, no distance.** (GameScreen shows a text input, not a map —
  `GameScreen.kt` ~282–287.)
- So the **map-pin + Haversine + distance-band mechanic is a settled-but-UNBUILT, NEVER-PLAYTESTED feature.**

**This is the plan's first decision (recommend confirming at session start):**

- **Option A — playtest the current text-match loop only.** Cheap. Validates opener→clue→reveal *flow,
  coherence, readability, fun*, but the **guess step tested is not the final mechanic** (so guess-UX
  findings are of limited Track-B value).
- **Option B (RECOMMENDED) — also build a minimal map-pin + distance spike on the bench and playtest THAT.**
  The map-pin/distance mechanic is the single biggest unvalidated *core* product feature, and it fits the
  user's stated goal exactly ("test proposed features before committing to Track-B"). A minimal spike (a
  tappable map, drop a pin, Haversine to the anchor lat/long, show a distance-band verdict at reveal)
  de-risks the mechanic before the clean build commits to it. Cost: a map dependency + the anchor's
  coordinates in the pipeline (check whether lat/long is already fetched — the anchor comes from
  random-Wikivoyage; if coords aren't in hand, that's the first sub-task).
- **Decision owner: the user.** → **RESOLVED: Option B (build the map-pin spike here).** See DECISIONS LOCKED.

## Part A — game-loop coherence playtest + map-pin — ⏩ MOVED to its own session (S57-close, 2026-07-14)

> **Deferred out of the S57 spike.** The clue work ran deeper than expected (Part B finding, Part C image
> build + 403 fix, the whole clue-newness arc: dedup + opener-drop + TRANSIT dropped), so the user split
> Part A — **the map-pin + Haversine + distance-band guess mechanic AND the end-to-end playtest** — into
> its **own session**, slotting **after the weather/climate session** ([`climate-weather-axis`](climate-weather-axis.md)).
> Revised sequencing: S57 spike (clue-newness lock-in) → climate session → **this map-pin + playtest
> session** → planning session → Track-B. The Option-B decision (BUILD the map-pin here, don't defer) and
> all the Part A notes below still stand — they're just executed in that dedicated session.

## Part A — map-pin BUILT (S59), testing + kinks = NEXT SESSION (S60)

### START HERE — what we're testing & what you'll see

**What this session tests:** the **map-pin guess mechanic**, end-to-end, as a real game. The question is
NOT "is the code correct" (it compiles + unit-tests pass) — it's **"does dropping a pin on a map and getting
a warmer/colder distance verdict feel like a good guess?"** plus **"does the whole loop hang together and is
it fun?"** ([[feedback-good-clue-not-no-defects]] — a UX/feel read, not a defect scan).

**What you should SEE, step by step (drive the emulator yourself — [[feedback-harness-driving]]):**
1. **Start a game** (IDLE screen → "Start a game" button; NOT the dev batch button). Pip picks a random
   worldwide place and writes the opener (slow on the CPU emulator — wait for it).
2. **ASKING screen** — you should see: the opener text (progressive reveal), a "Reveal today's postcard"
   button, then **"Where do you think Pip went? Tap the map to drop a pin."** with **a world map below it**.
   *(The map rendering at all is the #1 thing to confirm — see kink 1.)*
3. **Tap the map** → a **red pin** drops where you tapped. The "Submit guess" button enables.
4. **Submit guess** → a **warmer/colder verdict** appears — e.g. *"Warm — the right area. (~340 km away)"* —
   graded by real distance (Haversine) to where Pip actually went. A bullseye (≤25 km) wins; anything else,
   you can re-tap to move the pin, ask Pip for a clue, or give up.
5. **Reveal** (on a win or "Give up") — the place name, then a map showing **both pins: green = where Pip
   went, red = your closest guess**, and the distance between them, plus the postcard + opener + clues used.

**Expected feel to judge:** is the map guess more satisfying than typing a place name? Does the band verdict
land ("warm/cold" + km)? Is a global map the right scale, or too zoomed-out to place a small town? Would you
play a second round?

> **Status (S59-close, 2026-07-15).** The map-pin mechanic is now **BUILT on the bench** (was
> settled-but-unbuilt). The next session is a dedicated **testing / debug** session — run the end-to-end
> playtest AND work the kinks below ([[feedback-session-separation]]: debug gets fresh context).

**What S59 built (committed `c1383ee`, `8e9dd9e`, `ce80203`):**
- **Answer coord made load-bearing** — `parseGeo` hardened (handles `{{geo|zoom=…|lat|long}}`), `(0,0)`
  fallback killed → repick; audit shows ~100% coverage; verified on-device (5/5 real coords). The answer
  pin = `opener.jitteredCoord` (already in state).
- **Deterministic scoring** — `game/GuessScoring.kt`: `haversineKm` + 6-rung `DistanceBand` ladder
  (Bullseye ≤25km → Frozen >4000km) + `scoreGuess`; 5 unit tests green. Model never referees.
- **Map UI** — `game/MapGuessSurface.kt` (`GuessMap`, MapLibre Compose 0.13.0, free demo tiles, no key):
  tap → drop pin (red); reveal shows answer pin (green). `GameSession.dropPin` / `submitPinGuess`;
  `GameScreen.MapGuessForm` (ASKING: map + submit + warmer/colder band verdict) + reveal map with both
  pins. Compiles + installs; the text-match `GuessForm`/`GuessMatching.kt` are now unused (Track-B deletes).

**KINKS to work next session (built but UNVERIFIED on-device):**
1. **Vulkan-on-emulator render** — maplibre-compose 0.13.0 defaults to Vulkan on Android; the CPU emulator
   may render blank. If so, flip to OpenGL via `MapOptions(renderOptions = …)` (see the repo's
   `RenderOptionsDemo.android.kt`). FIRST THING to eyeball — does the map tile-render at all?
2. **`rememberGeoJsonSource` dynamic update** — unverified that re-tapping actually MOVES the red pin
   (does the source update when the JSON key changes, or stick to the first drop?). Watch on first playtest.
3. **Distance-band thresholds** — first-pass guesses; tune against real global-pool games (does "Warm ≤500km"
   feel right?).
4. **Showing exact km** — currently shows `~340 km away`; may over-inform (lets the user triangulate). Decide
   band-only vs band+km during playtest.
5. **Reveal camera** — currently static world view; consider animating to fit both pins (`camera.animateTo`).
6. THEN the actual **end-to-end coherence playtest** (~5–8 games) per the read-for list below.

**Entry points** (`game/GameScreen.kt`, Phase.IDLE ~172–212): **"Start a game"** → `session.startNewGame()`
(the real loop) — NOT the "Run baseline batch (×10) (dev)" button (that's the headless read instrument).

**The loop to walk** (`game/GameSession.kt` state machine, docstring ~73–90):
1. **Start a game** → `startNewGame()` (~141–191): anchor picked (avoid-repeat), `generateItinerary()`
   (~420–518: menu + ItineraryContext country/language/image/food/transit, 2 attempts + leak-pick),
   Phase → ASKING, `startPrefetch()` kicks the clue queue.
2. **ASKING** (`GameScreen.kt` ~229–264): Commons postcard image → OpenerCard (progressive per-paragraph
   reveal ~460–499) → revealed clues → GuessForm ("Where do you think Pip went?") → "Ask Pip for a clue" /
   "Give up" row. Clues prefetch via the shuffled lens rotation (`generateClue` per lens ~535–587, queued).
3. **Guess** → `submitGuess` (~193–205) → `matchesGuess` (text match) → correct ends game.
4. **REVEALED** (`GameScreen.kt` ~360–412) + RevealDialog (~106–168): answer, clues-used count, image, full
   opener, all clues with lens labels. "Next round"/"Play again (dev)".

**What to READ FOR (human read, [[feedback-good-clue-not-no-defects]] — this is a UX/feel read, not a
grounding check):**
- Does the **opener read as an inviting puzzle** (not a headline that gives it away, not a tour-log)? Is the
  progressive reveal helping or fiddly?
- **Clue cadence:** when you *ask for a clue*, does the lens rotation deliver useful, varied narrowing hints
  in a sensible order? Does asking feel rewarding, or slow (prefetch latency)?
- **Guess → feedback:** with the built map-pin mechanic, does the **distance-band verdict** ("warmer/colder",
  how far off) land better than a flat "Pip says no"? Is dropping a pin on a map a satisfying guess action?
- **Reveal:** does it land — image + answer + the clues you used? Does it feel like a satisfying close?
- **Whole-loop feel:** would you play a second round? Where does it drag or confuse?
- Playtest ~5–8 real games across varied anchors (the random pool is worldwide); capture notes per game.

**User drives the device ([[feedback-harness-driving]]); prep + install + read here.**

**Map-pin sub-task (when we reach it — Part A prep, don't scope earlier):** the map library is NOT the first
blocker and is deliberately un-scoped until this point (CMP map options move fast — verify live then, don't
pick from memory).

> **Two-pin design (decided S58).** The mechanic has TWO pins — keep them distinct:
> 1. **The answer pin — Pip's true location.** We derive it from the wiki `{{geo}}` coordinate and lock it
>    in **at generation time** (when the anchor is picked / the itinerary is built), held **hidden** as the
>    scoring target. Deterministic, no model involvement — the whole point of the map-pin design
>    ([[e2b-voice-not-referee]]: the model never referees a guess; geometry does).
> 2. **The guess pin — where the *user* thinks Pip went.** The player drops this at runtime; it's their
>    input, we don't create it.
>
> **Scoring = `Haversine(guessPin, answerPin)`.** Pre-computing the answer pin is what makes the guess
> *scorable*: without a locked-in target, the user drops a pin and there is nothing to measure against
> ("nothing happens"). So the build is: **capture the answer pin at game start, guaranteed non-null**, and
> score the user's guess pin against it.
>
> **Non-null guarantee is load-bearing** (see the pre-answer below): the current `(0,0)` fallback is now a
> bug, not a cosmetic default — it would place "Pip's true location" in the Atlantic and score every guess
> as thousands of km. Rule: **no coordinate → repick the anchor** (or fetch it from a second source —
> Wikidata P625 / Wikivoyage coordinates API), **never `(0,0)`.** (Simplification: the random-Wikivoyage
> path sets `jitterRadiusKm = 0.0`, so the "jittered coord" already IS the true point — no jitter to
> unwind; the answer pin is just the anchor's real coordinate.)

Answer in order:
1. **Is the anchor's lat/long already fetched?** (random-Wikivoyage.) If not, adding it is the true first
   step — the library is downstream of having coordinates at all.
   > **Pre-answered S58 (handover):** YES but best-effort + **cosmetic only**. `Anchor` carries
   > `lat`/`lng` (`OverpassClient.kt:25`); `AnchorPicker.kt:74–76` sets them from the article's `{{geo}}`
   > template via `parseGeo` (`AnchorPicker.kt:129–138`) — but with a **`(0.0, 0.0)` fallback** when the
   > template is missing, and the code marks the coord *"Cosmetic — recorder coord only."* So the real
   > first step is **promote the coord from cosmetic→the load-bearing pin target + audit `parseGeo`
   > coverage across the worldwide pool** (the silent `(0,0)` fallback would put the answer off West
   > Africa and break Haversine — needs a real "no coord → skip/repick" path, not `(0,0)`).
2. **Map surface: real map library vs. cheaper stand-in.** A full slippy-map (tap-to-drop-pin, tiles + a
   dependency) may be more than a *feasibility* spike needs — a static world image + tap→coordinates →
   Haversine may answer "does pin + distance-band feel good?" without the dependency. Decide then.

## Part B — LINGUIST opener-sign grounding spike (the parked S56 content item)

## Part B — DONE (S57, 2026-07-14) → FINDING: the wall is DATA, not prompt. Reverted.

**Built, batched, read, reverted.** Threaded the real listing names (`buildings + reserveMenu + eateries`,
foreign-script ordered first) into LINGUIST's grounding + a "prefer a real listed sign, best in its own
script" prompt lever. Ran a 10-place device batch. **4 fired** (non-English gate), 6 skipped (correct).

**Result — the user's translation-in-data hypothesis is CONFIRMED, hard:**
- The grounding lever *mechanically* worked — **0/4 confabulated a greeting** (was 4/6 S56); the model
  rendered a *seen listed string* every time. But the strings are the wrong kind.
- **Every fired place's fetched listing names are romanized/English** — zero non-Latin script, precisely for
  the places where the script IS the clue. Results: HK "Gloucester Road meant that road" (nonsense gloss),
  Ko Tao "Roctopus Dive. It means octopus diving" (English pun, not Thai), Trondheim "Trondheim
  folkebibliotek…" (**place-name LEAK** — S56 guard regression), Valle de Guadalupe "Viñedos Malagón =
  Malagón Vineyards" (the one good one — *because Spanish is Latin-script, the romanized name IS the sign*).
  → **3/4 bad; only the Latin-script-language case works.**

**Data probe (live en.wikivoyage + Wikidata):**
- The native script is **absent from the fetched data entirely** — not in `name`, not in `alt`. Ko Tao: **8
  Thai chars in 67k**, all in the article's own name gloss (*"Ko Tao (เกาะเต่า)"* — the forbidden place name).
  So the "prefer/append `alt`" idea is **dead** (alt is English too). The script was never dropped at parse;
  it was never there.
- **P282 "writing system" IS data-reachable** (P37 language → P282): Spanish/Norwegian → *Latin script*;
  Thai → *Thai script*; Mandarin/Standard Chinese → *Chinese characters*. Cleanly gates Latin vs non-Latin.

**Two Track-B notes recorded** (memory [[project-linguist-signs-data-not-prompt]]):
1. *(data item)* a reliable foreign-script LINGUIST sign needs a **dedicated native-script source** —
   th/zh Wikivoyage, OSM `name:th`/`name:zh`, or Wikidata native labels. No prompt reaches it.
2. *(design)* gate the sign-feed on **P282 = Latin script** — fire for Spanish/Norwegian, skip Chinese/Thai.
   Even Latin wins are thin (1 good, 1 leak).

**Decision (user, 2026-07-14): REVERTED to the S56 baseline** — a language-signalling greeting beats a
confabulated non-sign/leak — recorded the finding, moved on. The spike answered the feasibility question
(that's its job); building the native-script data pipeline is Track-B, not bench work
([[feedback-session-separation]]). Raw batch: `game-20260714-104404…` → `…105531` (10 places).

---

**Current grounding** (`game/GameSession.kt` ~556): LINGUIST is data-fired on the **language NAME only**
(`opener.placeContext.language`, non-English gate), handed via `buildClueCellUserMessage`
(`harness/Prompts.kt` ~549: `"The language written on signs here:\n{language}"`). It also already receives
the **opener text** ("Earlier you wrote: …"), which S55 showed is its real source of *seen* signs — but
when the opener carries no sign, it free-generates (S56 batch-3: 4/6 greetings; the confirmed under-grounding
ceiling).

**The lever (the S56-parked "feed opener/listing sign strings"):** hand LINGUIST the **real listing names**
already fetched in the pipeline as candidate sign strings, so it renders a *seen* real name rather than a
generic greeting. Material already in hand (agent-confirmed, `game/GameState.kt` / `OpenerFixture.kt`):
- `OpenerInfo.eateries`, `OpenerInfo.buildings` (real venue/landmark names, some carrying local script) —
  currently fed to FORAGER/ARCHITECT, **not** LINGUIST.
- `OpenerFixture.reserveMenu` / `pickedItems` (See/Do listings).
- The opener text (already passed).

**Build:** thread the reserve/eatery/building names into LINGUIST's clue material (a "signs you passed:"
block alongside the language name), then re-batch via the `runBatch` read instrument + human-read whether
LINGUIST now renders a **real listed sign** (with own-words gloss) instead of a greeting. Keep the S56 rails
(greeting-fine-but-don't-default, always-gloss, never-name-the-language, place-name guard). Constrained-RAG
#2 — render a real listed string, never invent. **Measure-first (#23):** one change → batch → read → iterate.

> **Caveat:** many listing names are romanized (Latin script) — the LINGUIST value is a *foreign-script or
> foreign-word* sign. So prefer feeding names that carry the local script (and the opener's own foreign
> strings). If romanized names dominate, the honest finding may be "the pipeline lacks real foreign-script
> signs → the reliable fix is a dedicated sign source, genuinely a Track-B/data item." That's a valid
> outcome to record, not a failure.

## Part C — image as a click-to-reveal CLUE (a BUILD — revised 2026-07-14)

**Revised from "verify only" → a real build.** The Commons postcard image is currently shown always-on in
ASKING (`GameScreen.kt` ~234–237) and in REVEALED (~384–386). The change: **make the image an additional
clue the user unlocks by clicking** — pull it out of the always-on ASKING view and gate it behind a
tap (a clue-style reveal), so seeing the image *costs a clue* like the lens clues do. It stays shown in
REVEALED.

- **We have never eyeballed the images visually** — so this is also the first visual check: do the Commons
  postcards actually look right / help / mislead? Is attribution handled? Does a missing image degrade
  gracefully?
- Fits the loop's economy: opener (free) → ask for text clues (cost) → **unlock the image (cost)** → guess.
  Read whether the image-as-clue feels like a fair, rewarding hint or gives too much away.

## Clue-newness build (S57, 2026-07-14) — the session's actual focus

Mid-spike the user reframed the session focus: **clues must be NEW info, not the opener reworded.** The
S57 opener-vs-clue read found 4 near-verbatim bleeds (HK FORAGER, Innes TRANSIT + ARCHITECT, Provo
TRANSIT). The user's principle (recorded): **the named activities/places ARE the location clue; E2B only
adds flavour, and it isn't strong enough to say something genuinely new about the SAME thing — so a clue
reusing an opener item is worthless; better a lens SKIPS.** Build:
- `GameSession.enrichForClues` now HARD-dedups the clue channels (FORAGER eateries, ARCHITECT buildings,
  reserve) against **what the opener actually named** (`namedInOpener` — full-name match on the opener
  text), dropping the `ifEmpty { opener.reserveMenu }` fallback so an emptied channel makes the lens SKIP
  (foragerHasNoFood / architectHasNoBuilding) instead of restating the opener's own stops. **Reverses the
  S52 "buildings NOT deduped" choice** — re-naming an opener building adds no new location info.
- TRANSIT (section-grounded, can't list-dedup) got a prompt nudge: "if you already wrote about how you got
  around, don't repeat it — pick a different way or keep it to a single line."
- **Being measured** on a fresh device batch (opener-vs-clue read): verbatim-bleed gone? clues surface new
  named things? thin places skip rather than restate? Iterate till satisfied.

## Side-probe (S57) — famous people / events as a clue source → DON'T build a Wikidata lens

The user's parked idea, live-probed on the 10 spike anchors ([[project-famous-people-events-probe]]):
- **Notable people (reverse P19 "born here", heavy SPARQL):** data exists but it's the **wrong signal** —
  the famous are usually not BORN there (Cambridge MA → a dogsled musher, not Harvard/MIT), and it's
  **leak-or-obscure** with no middle + **district-mismatched** (P19 on the city, our anchors are districts).
- **Events (P793, cheap forward claim):** essentially empty (Ko Tao's only one: "Koh Tao murders").
  Recurring **festivals** live in **Wikivoyage prose**, which we already parse — not Wikidata.
- **Verdict:** don't build it. The conceit-safe good version already flows through channels we fetch —
  **statues/memorials via the buildings channel** (ARCHITECT narrates them today) and **festivals via
  Wikivoyage listings**. "I saw a celebrity" openers are out (breaks the conceit + confabulation). Folds
  into the planning session as a recorded finding, not a build.

## Arbiter & method (carried)
- **Human read is the arbiter** — Part A is a UX/feel read; Part B uses the good-clue read
  ([[feedback-good-clue-not-no-defects]]). Guesser-eval stays explicit-only ([[feedback-guesser-eval-explicit]]).
- **#23 measure-first** for Part B (one lever → batch → read → iterate). One model (E2B). Two-track: this is
  bench work; the harness stays intact.
- **Output:** feed the results into the **planning session** that follows (the user's sequencing) — confirm
  the bench has answered its product-feasibility questions, then scaffold Track-B.

## Files
- `game/GameScreen.kt` — the playable UI (IDLE/ASKING/REVEALED phases, entry buttons, guess form, reveal).
- `game/GameSession.kt` — state machine (`startNewGame`, `generateItinerary`, `startPrefetch`, `generateClue`
  ~535–587, `submitGuess`, `giveUp`, `enrichForClues` ~373–390). LINGUIST grounding at ~556.
- `game/GuessMatching.kt` — the CURRENT text-match guess. **Spike replaces this with a map-pin + Haversine
  + distance-band path (Option B, locked).** First check: is the anchor's lat/long already fetched? If not,
  add it to the pipeline (the anchor comes from random-Wikivoyage).
- `game/GameState.kt` / `harness/OpenerFixture.kt` — `OpenerInfo`/`OpenerFixture` fields (eateries, buildings,
  reserveMenu, getAround, placeContext) = the material available to feed LINGUIST.
- `harness/Prompts.kt` — `buildClueCellUserMessage` (~533–560), `ClueLens.LINGUIST` (~437), `ClueGrounding`.

## Read-first
- [`session-56`](../dev-logs/sessions/session-56-forager-linguist-transit.md) — the closed clue arc (the
  validated 4-lens set + LINGUIST under-grounding parked = this spike's Part B).
- [`track-b-clean-build`](track-b-clean-build.md) — where the validated bench work lands after the planning
  session; the `PlaceNarrator` seam + portable-core/adapter split.
- [`post-14b-roadmap`](../handovers/post-14b-roadmap.md) — the open-threads roadmap to reconcile in the
  planning session (map-pin/distance mechanic, images-on-reveal, anchor selection, etc.).
- CLAUDE.md "Settled, don't relitigate" — the map-pin + Haversine intent (note: NOT yet built on the bench,
  per the KEY FINDING above).
