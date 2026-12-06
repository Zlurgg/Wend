# Spike plan — the placeable itinerary opener (voiced stops + data-fired country/language + postcard image)

> **BACKLOG WORKED + OPENER FINALISED (S48–49, 2026-07-09/10).** The refinement backlog below is done
> and the opener is finalised. **Items 1/3/4 landed** (LINGUIST renders words + gloss, never names the
> language; `***` stripped on display; see/do stops capped at 6 — `ITINERARY_STOP_CAP`). **Item 2**
> resolved as-is (map-pin defuses the town-in-feature leak). **Item 5/5b:** the then/next march + the
> observation-verb creep were addressed by the **D-stance** (varied stop lead-ins — kept, the finalise
> opener) — D was *run*, not just held, and it helps; temperature settled at **0.8** (variety is
> promptable there, higher temp trades coherence). **The headline S48–49 work — the sense-lens register
> knob:** chasing the sensory-register sameness ("caveat 2"), a forced-suppression spike proved E2B has
> **more than one native register**, productised as **ROTATE-v2** — an agency-biased, weighted-accent,
> per-stop sensory rotation, now the **game default** (`GameSession.senseLens = ROTATE`). 20-batch
> validated (opens on agency not smell, accents 1.8/opener, reflex 1.6 < NONE 2.4, venues + doing
> preserved). Residual = the base-model gesture creep (~1.6, the S30/S31/S38 armature floor — not
> sense-lens-fixable, vanishes on the product model). Full arc:
> [`session-49-sense-lens-finalise`](../dev-logs/sessions/session-49-sense-lens-finalise.md); reads:
> `docs/test-results/session-49-sense-lens/`. **Next: the Track-B clean-build plan**
> ([`session-50-track-b-clean-build`](../handovers/session-50-track-b-clean-build.md)) — the sense-lens
> / touch-suppression / appetite×form are an **E2B model-adaptation layer** to lift out of the general
> pipeline.
>
> **BUILT + VALIDATED (S47, 2026-07-08) — content approved; refinement backlog below for a fresh
> session.** The spike is built on the game path (harness untouched, two-track) and validated over three
> 20-run baseline batches on Wend_E2B. **The content pivot works:** the itinerary opener reads like a
> traveller's notebook, the country is reachable, the data-fired channels (food / transit / language)
> out-locate the old story opener, and LINGUIST now fires on every foreign place. Build green throughout
> (`compileDebugKotlin` + 249 unit tests + `assembleDebug` + `installDebug`). Data (gitignored):
> `docs/test-results/session-47-itinerary-batch/` (run1 raw + `run2/` + `run3/` + the `session-47-run{2,3}-review.md` reads).
>
> **What landed (code):** `PlaceContext` (Wikidata P17→P37, sub-national P1001/P518 + historical P582
> statements skipped so a country resolves to its *national* language) + `PostcardImage` (Commons lead
> image + attribution) + `fetchItineraryContext` in `WikivoyageFetcher.kt` (new `WikidataClient`, one
> resolve, no extra model call, positive-only cached); `GUESS_ITINERARY` persona +
> `buildItineraryUserMessage` in `Prompts.kt`; **LINGUIST data-fired** via `ClueGrounding.LANGUAGE`
> (recall gate removed; non-English gate via `contains("English")` so "Australian/British English" skip
> too) — carried into `tools/build_clue_fixture.py` (**re-run it to restore harness LINGUIST**);
> `GameSession.generateItinerary` (one generation, N=2 light leak-pick rejecting town + country name;
> synthetic `TwoStageOpenerCell` for the recorder); Coil 3 `AsyncImage` postcard on the opener/reveal;
> **baseline batch runner** (`GameSession.runBatch` + `Phase.BATCH`/`BATCH_DONE` + a "Run baseline batch
> ×20" dev button) that drives the same pipeline headlessly N times, one `BATCH_SAMPLE` JSON each.
>
> **The tuning arc (the reads):** run 1 = the reframe worked for *signal* but the opener read as a flat
> equal-weight checklist with filler verdicts ("it was incredible"). **A** (4–6 weighted stops) + **B**
> (concrete reactions, filler banned) → run 2: filler gone 0/20, avg 5 stops, but "let one be the heart
> of the day" *crystallised into a fixed phrase* (~18/20, #16 again). **De-seed** (weighting as a
> nameless condition) + **C** (permit the snapshot-heading shape, suppress the then/next/later march) →
> run 3: "heart of the day" 0/20, march-words ~0.5/opener, filler 0/20, snapshot-heading dominant
> (*"Angkor Wat. The stone blocks were so finely carved…"*). **D (a light stance) was held and is not
> needed — the voice comes from the concrete specifics, not a stance.** See the **Refinement backlog**
> section for the small residuals to pick up next.


> **Written 2026-07-08 for a fresh-context build session ([[feedback-session-separation]]).** The
> content half of the Wend product pivot. Read alongside its sibling [`wend-product-vision.md`](wend-product-vision.md)
> (the guess-mechanic half — the map pin) and [`random-wikivoyage-location.md`](random-wikivoyage-location.md)
> (the substrate — random worldwide places, built S46). **This plan is the next session's build
> target.** The two halves in one line: **the map pin makes a thin opener *playable*; this itinerary
> makes it *worth playing*.**

## Why (the S46 playtest evidence, condensed)

S46 built random worldwide Wikivoyage selection and playtested 7 places (Zalaegerszeg/Hungary,
Senggigi/Indonesia, 3× Mexico, Runcorn/UK, a Canberra district). **Only 1 was winnable** — and only
because a clue literally said *"Parliament House **of Australia**."* Two findings drove the pivot:

1. **The story format plays to the model's weakness.** E2B can't tell *distinctly different* stories, so
   the appetite × form × tense × person variety machine produces the same stock-beat armature everywhere
   (*"rough stone under my palm"*) and **buries** the locating signal. The tell: the distiller's
   structured output for Zalaegerszeg (*Göcsej Museum, National Game Stew Festival, Bevásárlóközpont*)
   carried **more locative signal than the entire opener it fed** — we spend the model's effort turning
   signal into mood-wash.
2. **We withhold the one input the model needs to be distinctive — the country/cultural context** — for
   leak-avoidance. That single omission caused all three failures observed: the generic opener; FORAGER
   surfacing *"Margherita pizza"* (a red herring) when local venues were listed; and **LINGUIST — the
   one lens built to signal "which country" — gating itself out of 4 of 5 foreign places** because it
   judges from recall (*"is this place non-English?"*), which the model can't answer for obscure places.
   The one time LINGUIST fired (Puerto Morelos) it produced the batch's best clue: *"a sign that read
   'Espada Artesanal'"* → Spanish → Latin America. And TRANSIT — which is **data-fired** (handed the
   "Get around" text) — consistently out-located it (*peso/combi* → Mexico, *bemo* → SE Asia).

**The reframe:** stop asking the model to do what it's bad at (varied sustained prose); lean on what it's
good at (constrained extraction + a concrete reaction). Pip's day *is* an itinerary — keep it as one.
**Frame, don't script:** hand the model rich specific data (the distinctive stops, the local food, the
way-around, **the language**) + the country as *steering* + a clear purpose, and give it room to be Pip.
Expression and grounding pull the same way here — the stock phrases came from the model having *nothing
specific to say*, not from freedom. Variety now comes from the *place* (genuinely random), so the variety
machinery is dead weight. This also sidesteps the long-chased stock-beat armature (S30/S31/S38) rather
than fixing it, and is a clean Path-2 finding: *structured/itinerary output beats free narrative on a
small on-device model.*

**The core insight that drives the design:** hand the model the **country + language as steering context**
(to inform what it foregrounds, never to print), keep the leak rule (*don't name the place*). The model
can then lean Hungarian — a Hungarian sign, the local dish — without naming Hungary. This is
[[feedback-ai-driven-choices]] exactly: we supply data + direction, the model does the work; no hardcoded
cuisine lists, no per-place maps, no enforcement.

## Guardrail — this is a BENCH SPIKE, not the product

Per [`wend-product-vision.md`](wend-product-vision.md), the product is a **clean, separate build**; this
repo is the bench (*"nothing here is a request to refactor the bench"*). So this spike **changes the game
path to prove the approach** and **does not gut the harness** or rebuild the product. The map pin,
`GuessMatching.kt` removal, images-as-graded-clue-tier, and the substantial cleanup belong to the clean
build (a later session), not here. The spike keeps the current text-guess (give-up is free) — validation
is about *content*, not the guess mechanic.

## The spike

### 1. `PlaceContext` — country + language (`WikivoyageFetcher.kt` / `WikivoyageClient.kt`)
Article → `prop=pageprops` `wikibase_item` → Wikidata `wbgetentities` **P17 (country — take the
preferred-rank statement; one place returned a historical value)** → country item **P37 (official
language)** → English labels. **Confirmed working** (Zalaegerszeg→Hungary→Hungarian; Senggigi→Indonesia→
Indonesian; Puerto Morelos/Runcorn resolved too). ~2–3 calls, cached in a `WikivoyageCache` instance.
Returns `PlaceContext(country?, language?)`, both nullable → the itinerary degrades gracefully if absent.
*(This is also the eventual ground-truth the clean build's distance-band overlay wants — built once here.)*

### 2. Postcard image (`WikivoyageClient.kt`)
`prop=pageimages&piprop=original|name` → the article's **lead image** → `prop=imageinfo&iiprop=url|extmetadata`
→ URL + license + artist. **Use the lead image**: it's curated (skips the map/GPX/banner/logo junk that
`prop=images` returns) and is clue-shaped for obscure places (Zalaegerszeg = a town square; Senggigi =
fishing boats — clues, not giveaways; leaks are fame-relative, [[feedback-answer-leak-definition]]).
Returns `PostcardImage(url, attribution)`, nullable. **Model-ranked clue-safety selection is deferred**
(the vision's open question); the lead image is the spike choice. Strip HTML from the Commons `Artist`
field for the attribution line.

### 3. The itinerary opener (`Prompts.kt` new persona + builder; game path replaces the two-stage story)
One data-rich generation, **reusing the existing distiller** (the strength — `parseListings` /
`balanceListings` / the distill round). Hand the model, as **data**: the distilled distinctive stops; the
local food (eateries), the way-around (getAround), and **the language** (from PlaceContext); and the
country/region as **steering only** (*"you were in <country> — lean into what's specific to here: the
words on signs, the food it's known for, how people get around — but never name the place"*). Direction:
*write the day as a short **itinerary** — a handful of voiced stops, each a real distinctive thing you
did, saw, ate, or read, in your own voice; someone will try to work out where you were, so foreground
what's specific to this place.* Target **voiced-stops feel** (user's pick): one short voiced line/short
para per stop — a distinctive thing + Pip's concrete reaction (charm lives in the reaction, not a
narrative arc). The four channels (see/do, eat, transit, language) are the model's **palette**, not
scripted slots. Small N + a light pick, or N=1 (we trust the model more now — less machinery). A new lean
generator (or fold into `GameSession.generateItinerary`); **leaves `TwoStageOpenerRunner` in the repo for
the harness** (don't delete — two-track).

### 4. Data-fire LINGUIST (`Prompts.kt` `ClueLens.LINGUIST`)
Replace the recall gate (*"is this place non-English?"* — the measured failure) with the PlaceContext
language, exactly as TRANSIT is section-fired: hand it *"the written language here is Hungarian"* → it
surfaces Hungarian signage instead of gating out. The clearest, cheapest evidenced fix ([[project-clue-gate-principle]]:
narrate-from-retrieval, not judge-from-recall). The rest of the clue system stays as-is for the spike.

### 5. Game UI (`GameSession.kt` / `GameState.kt` / `GameScreen`)
`generateItinerary` replaces `generateOpener`; `startPrefetch` fetches PlaceContext + image + channel data
behind the reveal (as it already does for S38 enrichment). The opener screen shows the **itinerary + the
postcard image + a small attribution line** (add Coil `AsyncImage` — a new dependency). Progressive
stop-by-stop reveal reuses the S40 progressive reveal. Guess / reveal / recorder unchanged.

## Validation (on-device, user drives the emulator — [[feedback-harness-driving]])
Replay the S46 random places (Zalaegerszeg, Senggigi, Monterrey, Morelia, Runcorn, Puerto Morelos) +
fresh pulls; read the recorder JSONs + observe the images. Judge content, not shape
([[feedback-judge-content-not-shape]], [[feedback-good-clue-not-no-defects]]):
- Is the **country reachable** by a reasonable player (the bar — the pin handles the rest)?
- Is the **language surfaced** (a Hungarian sign, not gated out)?
- Is the **food distinctive** (not "pizza")?
- Is the itinerary **varied place-to-place and voiced** (charm intact, not stock armature)?
- Is the **image a clue, not a giveaway**?

Informal A/B against the old story opener. Build + `assembleDebug` + surviving tests green.

## Refinement backlog (S47 close — the next session picks these up)

Small residuals from the run-3 read; the opener is close to done, none need a stance (D). Each is a
quick prompt/code tweak — measure with another 20-run batch (the dev button + review-md flow is set up).

1. **LINGUIST — stop NAMING the language; show words + meaning (user call, S47).** The lens currently
   labels the script ("It was written in French script", "in the Latin alphabet") — that meta-label is
   too much of a giveaway. Better: render the words and their meaning and let the guesser recognise the
   language themselves. **Want:** `I saw the words "Selamat Datang" on a wooden plank. It meant
   "Welcome." Then I saw "Makan" written on a small board.` **Not:** `I saw a sign with the word
   "Boissons"… It was written in French script. I also saw a menu with "Poisson frais".` Fix in
   `ClueLens.LINGUIST.promptText` — forbid naming/labelling the language or script; keep the words (own
   letters/script if non-Latin) + a short gloss; keep the "don't transcribe a sign that just spells the
   place name" leak guard.
2. **Place-name-in-feature leak — reconsider for random/obscure + the map pin (user question, S47).**
   Today `leaksLocation` rejects Pip *stating* the bare town + rejects the *country* name, but
   deliberately ALLOWS a named feature that embeds the town (*"Grand-Bassam Beach"*, *"University of
   Coimbra"*, *"Tunis Clock Tower"*) as a clue ([[feedback-answer-leak-definition]]). For an obscure
   random place that town-name-bearing feature in **paragraph 1** hands the answer to anyone who'll type
   it. **Open call for the next session / the clean build:** the real defuser is the map-pin + distance
   mechanic (you still must know *where* the town is), so this may be fine — but consider whether the
   *first stop specifically* should avoid the town-name-bearing feature, or whether the fame-relative
   rule needs a granularity tweak now that places are random-worldwide. Don't gut named features (they're
   the best signal); it's a first-line-hygiene question, not a blanket strip.
   **RESOLVED (S47-follow-up): leave `leaksLocation` as-is — no code change.** Under the map pin the
   guess *is* a coordinate, so a place-word in the text is not a hard answer (you still have to locate
   it) → named features stay the best signal, and the real defuser is the distance mechanic in the clean
   build. A future optional **text-redaction "blur" difficulty dial** (redact the answer-word in
   opener/clues, opt-in uncover) is the harder-mode layer on top — recorded in
   [`wend-product-vision.md`](wend-product-vision.md) open-question 3, not built here.
3. **`***` separator artifact (display bug, S47).** The model sometimes inserts literal `***`
   horizontal-rule lines between stops (Paris, Grand-Bassam in run 3) → they render as `***` in the app.
   Strip them on the display copy (extend `stripMarkdownEmphasis` or add a horizontal-rule strip);
   recorder keeps the raw text.
4. **Length overrun (minor, S47).** "Four to six stops" isn't strictly held — rich places over-list
   (Paris 11, Grand-Bassam 9, Montseny 8 paragraphs in run 3). Tighten the cap if it reads long, or cap
   the `stops` handed to the itinerary builder.
5. **Watch, don't fix yet:** "I noticed / I watched" is creeping in as the go-to observation verb (run
   3); the occasional opener still reverts to the then/next march (~2–3/20, e.g. Tunis). Note for the
   next read; only act if they crystallise.
5b. **Exploratory — try option D (a light stance) once 1/3/4 have landed (user call, S47-follow-up).**
   S47 held D and judged it "not needed" (the voice comes from the concrete specifics), but never
   actually *ran* it. After the three tweaks above land and we've read their effect, do one 20-run
   batch **with a light Pip stance added** purely to observe what it does — does it add charm, dilute
   the specifics (the S30 appetite-dilution risk), or crystallise? Measure-driven curiosity, not a
   committed change; keep the no-D version as the baseline to compare against (#23).
6. **Carried from the build (not blocking):** multilingual countries (CH/BE/CA/IN) still get the
   country's *first national* P37 language, which can mismatch the town; the default `WikidataClient`
   HttpClient isn't closed (app-lifetime). Re-run `tools/build_clue_fixture.py` if harness LINGUIST
   measurement is wanted (existing committed fixtures lack the `language` field).

## After validation (later sessions, not this build)
- Write the **Track-B clean-build plan**, folding in: the map pin + distance scoring, images as a graded
  clue tier + postcard, the validated itinerary + data-fired channels, `GuessMatching.kt` removal, the
  substantial cleanup. The product build itself is its own session.

## Out of scope (explicit)
Map pin / distance scoring / `GuessMatching` removal; harness deletion / substantial cleanup; the clean
product rebuild; model-ranked image selection; the graded ladder + model-as-referee probe + the yes/no
quiz (parked / other sessions — see [`yes-no-locate-quiz.md`](yes-no-locate-quiz.md)). No new model —
the shipped E2B stays.

## Files
- **Change:** `WikivoyageFetcher.kt` / `WikivoyageClient.kt` (PlaceContext + image fetch), `Prompts.kt`
  (new itinerary persona + builder; data-fire `ClueLens.LINGUIST`), `GameSession.kt` (`generateItinerary`),
  `GameState.kt` (itinerary/PlaceContext/image fields), `GameScreen` (image + attribution + stop reveal),
  `androidApp/build.gradle.kts` (Coil).
- **Add:** `PlaceContext` / `PostcardImage` types; a lean itinerary generator; tests (PlaceContext parse,
  itinerary builder shape, image-attribution HTML strip).
- **Keep untouched:** the whole harness / research bench (two-track), `wend-product-vision.md`.
