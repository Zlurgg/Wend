### Session 47 — the placeable itinerary opener: built + validated over three baseline batches

**On-device (Wend_E2B emulator, CPU); built the content pivot on the game path + three 20-run baseline
batches + reads + a batch-runner tool; tests + `assembleDebug` + `installDebug` green throughout.** The
S46 plan ([`itinerary-opener-spike`](../../plans/itinerary-opener-spike.md)): stop asking E2B to tell a
*varied story* (the stock-beat armature buries the locating signal — S46), keep the day AS an itinerary,
and hand the model the one thing we were withholding — the **country + language** — plus the data-fired
channels (food / transit / sign-language) + a **postcard image**. Two-track guardrail: this changes the
**game path**; the harness/research bench is untouched ([`wend-product-vision`](../../plans/wend-product-vision.md)).

#### What was built (code)

- **`PlaceContext` (country + language)** — `WikivoyageFetcher.kt` + a new `WikidataClient`: article →
  `wikibase_item` → **P17** (country) → **P37** (official language) → English labels. One article
  resolve (a cache hit on the game path — the random picker already carries `resolvedTitle`), positive-
  only cached. Sub-national + historical statements are skipped (**P1001** "applies to jurisdiction",
  **P518** "applies to part", **P582** "end time") so a country resolves to its *national* language.
- **`PostcardImage`** — Commons lead image (`pageimages` `original` + `imageinfo` `extmetadata`) + a
  one-line attribution (HTML stripped from the author). Shown on the opener + reveal via Coil 3
  `AsyncImage`. Clue-shaped for obscure places, a giveaway only for famous ones (fame-relative,
  [[feedback-answer-leak-definition]]).
- **The itinerary opener** — `GUESS_ITINERARY` persona + `buildItineraryUserMessage` (`Prompts.kt`) +
  `GameSession.generateItinerary`: ONE data-rich generation (reusing the existing distiller for the
  stops), N=2 with a light leak-pick rejecting the bare town **and** the country name. A synthetic
  `TwoStageOpenerCell` keeps the recorder capturing the opener verbatim.
- **LINGUIST data-fired** — `ClueGrounding.LANGUAGE` replaces the S37 recall gate ("is this place
  non-English?", which failed on obscure places and gated LINGUIST out of 4/5 foreign places in S46).
  Now handed the written language (non-English only; `contains("English")` also skips "Australian/British
  English") → it surfaces a real sign instead of gating itself out ([[project-clue-gate-principle]]:
  narrate-from-retrieval). Carried into `tools/build_clue_fixture.py` so harness fixtures data-fire too.
- **Baseline batch runner** — `GameSession.runBatch(count)` + `Phase.BATCH`/`BATCH_DONE` + a "Run
  baseline batch ×20" dev button: drives the SAME pipeline (random anchor → itinerary → full clue
  rotation) headlessly N times, one `BATCH_SAMPLE` JSON per run, no guessing — so we read a *baseline*
  over many random pulls instead of one game at a time. The instrument this session ran on.

An adversarial review (fresh agent) before the first batch caught two real fidelity items, both folded
in: the harness fixture builder now carries `language` (else the shared LINGUIST change silently
disabled harness LINGUIST), and PlaceContext caches positive results only (a transient empty no longer
disables steering for the TTL).

#### The tuning arc (three 20-run batches — the reads are the work)

- **Run 1** — the reframe **worked for signal** (named stops + food + transit + LINGUIST all locating,
  more guessable than the old story opener) **but the opener read as a flat equal-weight checklist** with
  filler verdicts: *"it was incredible / a real feast / hit the spot"*. We'd traded the stock-beat
  *story* armature for a stock-beat *list* armature. (User's own read, spot on.)
- **Run 2 — A + B.** A = four-to-six **weighted** stops (one the focus); B = **concrete reactions**, a
  banned filler list (#10 direct suppression). Result: filler **0/20**, avg 5 stops — but *"let one be
  the heart of the day"* **crystallised into a fixed phrase** (~18/20 openers literally wrote "The heart
  of the day was at…"). **#16 again**: I named the *weighting concept* with a *phrase* and the small
  model adopted the phrase verbatim. One bug surfaced: **Homer (Alaska) → language "Hawaiian"** →
  LINGUIST confabulated *"Aloha"/"Mahalo"* for Nebraska/Alaska (the P37 sub-national-qualifier leak; the
  first P1001-only fix missed it because on the USA item English is *deprecated* and Hawaiian/Spanish
  carry **P518**, not P1001 — hence the P518 addition).
- **Run 3 — de-seed + C.** De-seed = weighting as a nameless condition (no phrase to crystallise); C =
  **permit the snapshot-heading shape + suppress the then/next/later march**. Result: *"heart of the
  day"* **0/20**, march-words **~0.5/opener** (most 0), filler **0/20**, and the **snapshot-heading
  style became dominant** — place as a heading, then one concrete observed thing: *"Angkor Wat. The
  stone blocks were so finely carved, the way the sunlight hit the upper reaches made the grey sandstone
  glow a deep ochre."* / *"Le Roi du Pot-au-Feu. The pot-au-feu had a rich, dark broth, and the meat was
  so tender it fell apart with the fork."* Reads like a traveller's notebook. The US language bug
  cleared (Port Townsend/Manhattan/Vegas → no language → LINGUIST correctly skipped).

**Verdict: the content pivot is validated and the opener is close to done.** The three levers compounded
— B gives each stop a real observed detail, de-seed removed the formulaic focal phrase, C replaced the
time-march with varied openings. **D (a light stance) was held and is not needed** — the voice comes
from the concrete specifics, not a stance. This is the intended **Path-2 finding**: *structured /
itinerary output + handed context beats free narrative on a small on-device model* — and it sidesteps
the long-chased stock-beat armature (S30/S31/S38) rather than fixing it.

#### The methodology beat, twice: #16 in the negative

Both A and the fix showed the **example-crystallisation principle (#16)** in a new light — it isn't only
about *content* vocabulary. A *shape* instruction phrased with a memorable noun ("the heart of the day")
crystallises into that exact phrase just as a content example does. The fix is the same as always:
express the intent as a **condition**, not a named thing. C is the complementary move — *direct
suppression* of a structural tic (the then/next/later march) works at E2B (#10), where the beat armature
itself never did.

#### Refinement backlog (recorded in the plan for the next session)

The opener is close; small residuals, none needing D — each a quick tweak measured by another 20-batch:
1. **LINGUIST: stop NAMING the language** (user call) — the meta-label *"written in French script"* is
   too much of a giveaway; render the words + a gloss and let the guesser recognise the language:
   *"'Selamat Datang' on a wooden plank. It meant 'Welcome.'"*, not *"'Boissons'… written in French
   script."*
2. **Place-name-in-feature leak** (user question) — we reject bare-location + country leaks but
   *deliberately allow* town-name-bearing feature names (*"Grand-Bassam Beach"*) as clues
   ([[feedback-answer-leak-definition]]). For random/obscure places that first-paragraph feature hands
   the town to anyone who'll type it; the map-pin/distance mechanic is the real defuser, but whether the
   *first stop* should avoid it is an open call for the clean build.
3. `***` horizontal-rule separators the model sometimes emits between stops (display strip).
4. Length overrun — "four to six" not strictly held (Paris 11, Grand-Bassam 9 paragraphs).
5. Watch-list: "I noticed / I watched" creeping in as the observation verb; ~2–3/20 still revert to the
   march (Tunis).
6. Carried: multilingual countries get the country's *first national* P37 (can mismatch the town); the
   default `WikidataClient` client isn't closed; re-run `build_clue_fixture.py` for harness LINGUIST.

#### Verdict + next

Content approved. **Next (fresh session):** work the refinement backlog (LINGUIST-don't-name-language +
the leak reconsideration first), then write the **Track-B clean-build plan** (map pin + distance
scoring, images as a graded clue tier, the validated itinerary + channels, `GuessMatching.kt` removal).
Data (gitignored): `docs/test-results/session-47-itinerary-batch/` (run1 + `run2/` + `run3/` + the
`session-47-run{2,3}-review.md` reads). See [[feedback-ai-driven-choices]], [[feedback-answer-leak-definition]],
[[project-clue-gate-principle]], [[feedback-judge-content-not-shape]], [[feedback-good-clue-not-no-defects]],
[[project-forms-packaging-not-mode]], [[feedback-session-separation]], #10, #16, #23.
