# The structured day — plan, then write (branch `planned-day`, S168 plan → S169 build)

> **A planning doc, S168. No batch, no code.** Kickoff: [`session-168-kickoff`](archive/session-168-kickoff.md). Trial:
> [`planned-day-trial`](planned-day-trial.md). Last result: [`session-167`](../dev-logs/sessions/session-167-reach-played-not-merged.md).
> Apple route only. Nothing here edits a main doc or `APPLE_DEFAULT`.

## 0 · The idea, and the rule it walks into

**The idea** (S167 §5, the user's *"more structured approach"*): split the opener into two calls.

1. **Plan:** one structured call returns the day as data: which stops, in what order, and one fed fact that changed it.
2. **Write:** the opener, written from that plan.

The model still chooses (*AI-driven*), and the code can now **read** the choice before any prose exists. Geometry decides, and the
model never referees.

**The rule it walks into:** *DO NOT ASK THE MODEL TO PICK FROM A LIST — it answers by position* (`tuning-rules.md`; S105b,
`lessons.md` §S105b). With a shuffled menu, 10 of 24 picks took the last item shown and the rank histogram was flat. A plan
call **is** a pick from a list. Two things make this design go ahead anyway, and one thing it has to measure first:

- **The free-write already picks by position** (S163: 28 of 51 named stops came from slots 1–3; S167: Boggabilla's 77 km listing
  at the top became the day). Splitting the call does not add a positional pick; it **exposes** the one we already have, where
  a counter can read it.
- **S105b was Bonsai.** On Apple it is a hypothesis to re-measure, not a setting ([[feedback-one-arm-per-model]]).
- **So the first thing S169 measures is the position probe (§6.2), before any prose.** If the plan's picks follow position, then
  *"the model chooses"* means *"the order chooses"*, and **the order is the design**. That is why the feed-order arm (§8) is
  not an optional rival: it is the control the plan arm has to beat.

## 1 · The schema

**Verified against Apple's current docs:** see §1.3.

### 1.1 · Stops by id, not free text

**Stops are picked by id from the fed items, constrained at decode time.** Every candidate line in call 1 carries a short id
(`S1`…`Sn`), and the schema's stop field is an `anyOf` over exactly those ids. Then:

- **A name cannot be invented**, and a hallucinated or misspelt name cannot reach the plan. Free text would need a fuzzy
  matcher to map it back, and *a check keyed on a string test inherits its blindness* (S109).
- **The code knows each stop's coordinates, type and fame from the id**, so the reach check (§2), the fame row (§4) and the
  writer's feed (§3) are lookups. They aren't matches.
- **Cost:** the ids are a new token in the prompt that the model can echo into prose. That's harmless in call 1, since
  nothing there is served. Call 2 never sees an id (§3).

### 1.2 · The fields

| field | type | why it is there |
|---|---|---|
| `stops` | array of **exactly 3** ids, `anyOf` the fed ids, in visiting order | The task already says *"three stops"*; the count is the bound (S148). **The array order is the order**, so there is no separate field to disagree with it. |
| `turn.stop` | one id, `anyOf` all fed ids (a schema can't refer to the stops just chosen, §1.3) | The stop where the day changed. The instrument checks it is one of the three (`turn_off_plan`). |
| `turn.fact` | free text, short (`@Guide` description: *"the fact from that stop's line that changed the day"*) | **Free text, not an id.** An id would force a second pick from a list of ~40 sentences, which is S105b again. The instrument checks it against the feed (§6.1). |
| ~~`reaction`~~ | **not in the first arm** | Three ask-arms gave three nulls (S165, S166): on this model an ask buys register, not events. A schema field is one more ask. *Rails must be earned:* it's absent by default and gets added as its own arm only if `turn` lands real beats. |

**Order of generation:** `stops` first, then `turn`, so the stops are chosen before any hook bends them. The reverse
(hook first, plan around it) is a plausible second arm. It is not the first, because `stops` is the primary row and must not
ride on a free-text field generated before it.

**Duplicates:** the schema can't forbid the same id twice, so a repeated stop is an instrument row (`dup`), never repaired by code.

### 1.3 · What Apple's guided generation supports

Checked at S168 against Apple's docs and the local Xcode 27.1 SDK interface. Nothing was run.

- **A runtime schema is supported, so the ids can be per game.** `DynamicGenerationSchema(name:anyOf: [String])` constrains a string
  to a list known only at runtime. Apple's own example is *"pick from menu options"*. Wrap it in
  `DynamicGenerationSchema(arrayOf:minimumElements: 3, maximumElements: 3)` for the stops, and use `Property(name:description:schema:)`
  for the fields. Convert with `GenerationSchema(root:dependencies:)` and call `session.respond(to:schema:includeSchemaInPrompt:options:)`.
- **The output comes back as JSON text:** `GeneratedContent.jsonString`. `fm-writer` can return it in its `text` field unchanged.
- **Decoding is constrained** (*"constrained sampling … prevents the model from producing malformed output"*). Every schema overload
  takes the same `GenerationOptions`, so seeded top-k, temperature and the cap carry over. **How sampling interacts with the
  constraint is undocumented**, so the byte-determinism the method rests on (the verdict §a.1) has to be **re-measured for
  structured calls**: replay one plan request three times and expect identical JSON.
- **Properties generate in declaration order** (documented), so §1.2's `stops`-then-`turn` is a real choice and the reverse is a real arm.
- **The schema counts against the context window**, and `includeSchemaInPrompt` (default `true`) injects it. Keep it `true` and
  count the schema's characters in `headroomCap`'s input. **`maximumResponseTokens` can cause malformed output**, but the opener's cap
  is the window's headroom, far above a three-id plan.
- **A schema can't refer to a value generated earlier**, so `turn.stop` can't be restricted to the three chosen ids. It is `anyOf` all
  fed ids, and the instrument checks it is one of the stops (`turn_off_plan`).
- **`anyOf` is not trusted.** Apple Developer Forums thread 812501 (iOS/macOS 26.2) has an Apple engineer reproducing `.anyOf` emitting
  values outside the list, in tool-call arguments, and calling it a framework bug. Whether `respond(schema:)` does the same is
  undocumented. So `plan_rows.py`'s `valid` row is **a live check, not a formality**. An out-of-list id counts as `plan_fallback`,
  never as a repair.
- **The errors moved at iOS 27.** `LanguageModelSession.GenerationError` (it has `.decodingFailure`) is deprecated at 27.0. The new
  `LanguageModelError` adds `.timeout` and `.unsupportedCapability` and has **no `decodingFailure`**. The host is macOS 27.2 and the sim is
  iOS 27.1, so both `describe` functions must map **both** enums (`#available`) or a structured failure lands as *"NON-GENERATION
  FAILURE"*, unnamed (S127).
- **The guardrail covers *"content in a prompt or the response"*** and nothing exempts structured output. Assume call 1 can refuse
  like any other call. That is why the fallback exists (§5).
- **Not verified anywhere:** whether `GenerationSchema`'s `Codable` init accepts plain JSON Schema (so **build it from parts in Swift,
  with the ids passed as a plain list**, not a schema string), whether the `anyOf` bug is fixed on 27.x, and the latency a schema adds.

## 2 · Where reach lives

Three places it could live, judged against *geometry decides, the model never referees* and *rails must be earned*:

| option | verdict |
|---|---|
| **(a) The code orders or cuts the candidates before call 1** | **Ordering:** yes, as the feed-order arm (§8). It is geometry and removes nothing. **Cutting the menu:** no. It is a rail nobody has earned yet, and on rural anchors (Boggabilla: 3 listings ≤ 1 km, 2 beyond 58 km) it leaves a day of a club and a pub. The pin cut stays, because S164 earned it. |
| **(b) The code hands the model distances between candidates** | **No.** A pairwise table is ~n² numbers, and *a precise figure in a fed block gets recited wherever it sits* (S77 → S123). It also asks the model to do geometry, which makes it the referee. |
| **(c) The code checks the plan's stops against each other after the call** | **Yes, as the instrument.** It's a pairwise haversine on the chosen ids. It is *geometry decides*, and it is the only option that sees **leg** length. S163's `far` row measures from the anchor, and *"two far items in opposite directions read the same"* (`route_rows.py`, WHAT IT MISSES). |

**So reach is (a-order) + (c-check):** the code sorts, the model picks, the code measures.

**A plan that fails the check ships** in S169. The reasons:

- `ITINERARY_ATTEMPTS = 1`, and *best-of-N is a ranker, we only gate failure* (`settled.md`). An unreachable day is a
  quality judgement, not a hard failure like a refusal or a blank.
- A re-ask with the far stop removed is a second sample, so *"a leak retry is just another sample"* (S122) applies word for word.
- The code swapping in the nearest unused candidate would be the code choosing content (*AI-driven*, [[feedback-ai-driven-choices]]).
- **The gate is the thing to earn later.** If S169's unreachable-plan rate is high *and* the read says those games are broken,
  a one-shot re-ask on that hard failure is a separate, pre-registered arm. It is not part of this one.

**Two holes in the geometry, named before the batch:**
- **Listings without coordinates.** In S167's reach batch, 185 of 225 menu items had lat/lng; Grand Junction had **4 of 18**.
  A plan stop with no coordinates is `unknown`, counted separately and never as reachable. Print the coverage table
  (*a null on a cell nobody visited is not a null*, S123).
- **Pins at `km` 0.0** (a missing WDQS distance, 9 of 2,450) have their own lat/lng in the record and are measured from those.
  **⚠ Corrected at S169: they do not.** `near_pins` records only `km` from the anchor, so a pin-touching leg is a triangle bound
  (|a−b| ≤ leg ≤ a+b) in `plan_rows.py`, and the arm's record must serialise pin coordinates before its reach row means much.

**The threshold** is `STOP_FURTHER_KM` (6 km) per leg. That's S163's edge of *"further out"* and the same edge reach cuts pins at,
so the plan check and the feed agree. It is a walking-scale number. Rural anchors where everything is a drive will fail it
honestly, and the **raw** max leg is reported beside it, so the read can tell *a 7 km drive* from *a 77 km one*.

## 3 · What the writer sees

**Recommendation: the plan's three stops' lines (name, distance word and description, exactly as call 1 had them), the fact,
the weather block and the writer's task. Not the rest of the menu, and not the ids.**

- **Not the whole feed.** With the full menu back in view, the writer reads top-down again (S163) and the plan becomes a
  suggestion. That would measure call 2 ignoring call 1, which is a row (`off-plan named`) but not a design.
- **Not the plan alone.** The writer needs the descriptions, or *"real specifics from what you were given"* has nothing behind it.
- **The fact is fed as a line of its own**, in the user message, stated plainly (*"What changed the day: …"*). It is a fact, not
  an instruction to feel something (persona = appetite, never tone).

**The risk this buys, pre-registered as rows:**
- **A thin surface makes the model write MORE and reach PAST what it was led with** (S99/S101). Three stops instead of ~20 items
  could raise length or add **off-plan names from recall**. Rows: `words` median (reach is 168, ×1.27 the control), and
  `off-plan named`: proper names in the opener that weren't among the three fed stops.
- **Recitation could go either way.** Fewer descriptions may mean less to recite, or each one recited more fully. Row: verbatim
  lifts ≥ 10 words from the three fed lines, read per stop, against reach's lifts from its whole feed.

**The writer's system prompt is the reach arm's, unchanged.** The task line keeps *"three stops"* and *"plan a day you could
really do"* (the plan already did; *clauses inert one at a time are not inert together*, so removing it is a later arm).

## 4 · The famous landmarks

- **The fame order goes into call 1's candidate order**, within each distance band (§8): near-pins by sitelinks first, then
  menu listings. The menu has no fame signal (`balanceListings` is a balanced shuffle), so it keeps its shuffle inside the band.
  That sorts by data; it doesn't curate it.
- **S98's hold-back runs before call 1, unchanged.** The reserve is cut by `splitOpenerPinsWithinReach` and never enters the
  plan's candidates, so a plan can't spend a clue's landmark.
- **The opener↔clue boundary stays keyed on OUTPUT** (*dedup by OUTPUT*, `settled.md`). `dealTownCluePools` leads with the reserve
  and then the fed pins the opener didn't **name**. A planned stop the writer didn't name is still clue material, which is the
  rule's whole point. The plan's ids are recorded beside it, and **not** used to dedup.
- **The co-op worry (user, S167)** becomes a row, not a rail: **fame of named stops** is fed pins named / fed, plus the sitelinks
  of each planned pin, per arm. A drop against reach is the thinning the user named. *Prefer leaks to mush* applies: a famous
  near stop is wanted.
- **Pinless days stay pinless** (35% under reach). The plan arm can't add fame that isn't fed. Row: `pinless mush`, the S164
  read of the pinless openers, paired.

## 5 · The infrastructure (the S169 build)

| piece | change |
|---|---|
| **`tools/fm-writer`** | The request gains an optional `schema` field. When present, build the schema (§1.3), call `respond(to:schema:options:)` with the same `GenerationOptions` (seeded top-k, temperature, cap), and return the content as JSON text in `text` plus `"structured": true`. **Text requests stay byte-identical** (re-run one S167 opener: same seed, same bytes). |
| **`AppleNarrator.swift`** | The same call, same schema builder, so host and sim agree. **Byte-check host against the iOS 27.1 sim on one frozen plan request** (S137 F5's check, redone for the new call). |
| **`PlaceNarrator`** | New `suspend fun plan(system, user, schemaJson, seed): NarratorResult`, with a **default that throws `UnsupportedOperationException`**. Bonsai inherits it and is never called: its route is untouched and its default frozen. |
| **`FmWriterNarrator`** | Implements `plan`, cap = `headroomCap`, same lock. |
| **Shared (`GameSession` / `OpenerSlice`)** | New `ArmRails` flag `plannedDay` (OFF). When on: build call 1's candidate list with ids (the same lines the opener feed renders), call `plan`, parse, run the reach check, build call 2's feed from the chosen ids. One factory for both arms (*the wiring is part of the experiment*, S111). |
| **The record** | `opener_cell.plan`: `system`, `user`, `schema`, the raw JSON, `seed`, `duration_ms`, the parsed `stops` (ids **and** names), `turn`, the candidate list with ids in fed order, and the instrument's fields (legs km, `unknown`, `dup`, the fact's grounding). *A counter computed and never serialised is a defect nobody can count* (S125). Call 2's prompt is the existing `user_message`. |
| **Failures** | A refusal or a decoding failure in call 1 is **logged with its named reason** (*a framework names its own refusal kind*, S127) and the game **falls back to the reach arm's single call**, recorded as `plan_fallback`. The guardrail fails closed and would cost the whole game; the fallback keeps it, and the rate is a row. |

**Latency** is measured, not asserted: `plan.duration_ms + attempts[0].duration_ms` per game, against reach's one call. **It's measured
on the host** (`fm-writer` on macOS 27.2, the Mac's silicon) and labelled so. No Apple number in this project has run on a phone
(the verdict §0b), and this one won't either.

## 6 · The instrument before the arm

### 6.1 · `tools/plan_rows.py`, which reads call 1 and nothing else

Per plan:
- `valid`: every id is in the fed list. It should be true by construction, but `anyOf` has a reported framework bug (§1.3), so this
  row is a live check.
- `dup`: the same id twice. `turn_off_plan`: the turn's stop is not one of the three.
- `legs`: haversine km of stop 1 → 2 and 2 → 3, from the record's coordinates. `unknown` if either end has none.
- `reachable`: every leg ≤ 6 km and none unknown. `far_leg`: any leg > 6 km. The raw max leg is printed beside both.
- `fact`: **`verbatim`** (a normalised substring of the turn stop's description), **`overlap`** (≥ 60% of its content words in
  that description), **`elsewhere`** (it matches another fed line, not the turn stop's), **`unfed`** (none of these). `unfed` is not a veto,
  since invented events are fine (S165, [[feedback-let-the-model-speculate]]), but it means the plan didn't hand over a *fed*
  consequence, which was the point.
- `position`: each chosen id's slot in the candidate list, as a histogram per arm (§6.2).

### 6.2 · Validate both directions, on known answers

- **Reach:** hand-written plans over real S167 records. Boggabilla `[Club, Boomi Spa, Dthinna Park]` (0.3 → 77 → 58 km) must
  read `far_leg`. Port Angeles' three nearest listings must read `reachable`. A Grand Junction plan with a coordinate-less listing
  must read `unknown`, not reachable.
- **Fact:** a fact copied from the stop (*"there is no petrol station in Boomi"*) reads `verbatim`; a paraphrase (*"Boomi had
  no fuel"*) reads `overlap` or is recorded as a known miss; a fact from another stop reads `elsewhere`; an invented one reads `unfed`.
- **The position probe** (the S105b control, on Apple). **Plan calls only, no writer:** n=12 fresh anchors, each planned twice
  with the same seed, once in feed order and once with the candidates shuffled (permutation recorded). Read the mean slot and
  the slot histogram against the item identity. The result decides §0:
  - **Picks follow the item across the shuffle** → the model is choosing, and the plan arm is worth its second call.
  - **Picks follow the slot** → the order is choosing. The plan arm's value is then only the check and the smaller writer feed,
    and the feed-order arm (§8) is the likelier winner.

  It costs about 24 short calls and no prose. **This probe runs first and is read before the full arm runs.**

## 7 · The run (S169 build, S170 steer, S171 conclude)

**Arms, all `…-distanceplan-reach` plus:**
1. **Control:** reach, unchanged.
2. **Feed-order:** reach with candidates sorted by distance band, fame within each band (§8). One call.
3. **Plan:** feed-order + the plan call + the writer on the three stops. **Built on feed-order**, so arm 3 − arm 2 isolates the
   second call and arm 2 − arm 1 isolates the sort. Without arm 2, the plan's win could be the sort's (*a control row must separate
   the arm's variable*).

**n=12 steer, paired, fresh draw.** Does the plan call pick reachable stops and a fed fact? Is the opener readable? Then **a paired
n=30 on a fresh draw** to conclude, read blind by the user as S167 was. *n=12 steers, n≈30 concludes.*

### Draft pre-registration (S169 fixes the numbers before the batch)

**Primary rows (the claim):**
| row | instrument | the plan arm passes if |
|---|---|---|
| `far` (opener names a fed item > 6 km from the anchor) | `route_rows.py` | ≤ feed-order's, and below reach's |
| `far_leg` on the plan | `plan_rows.py` | ≤ 2 of 30 (no comparator: only arm 3 has legs) |
| fact `verbatim` + `overlap` | `plan_rows.py` | ≥ 20 of 30 |
| clear **went** beats in the opener | `day_beats.py` + the read | above reach's (S167: about 2 near-beats in 15) |

**Rows it could buy its win with (vetoes, each against reach on the same anchors):**
| row | veto if |
|---|---|
| **lifted fact:** the turn fact recited verbatim in the opener | in more than half the openers (a fed line copied is recitation, not a beat) |
| **echo:** the prompt's own phrases (*"what changed the day"*, *"close by"*) in the opener | any rise over reach (`recite` row + a grep for the new line) |
| **register:** `mood` / `stock` sentences | above reach by the S165/S166 veto margin |
| **length:** words median | above reach's (168 at S167); the writer's feed is smaller, so length should fall |
| **off-plan named:** names not among the three fed stops | ≥ 3 of 30 (thin-surface reach, S99) |
| **pinless mush:** the read of pinless openers | worse on more pairs than better |
| **fame of named stops:** fed pins named / fed, sitelinks of planned pins | a drop against reach (the co-op worry) |
| **wrong place / leak veto** | the S164 lines, unchanged |
| **`plan_fallback`** (call 1 refused or failed) | > 1 of 30; a fallback is a reach game and dilutes the arm |

**Cost, measured:** host wall clock per opener for both calls, against reach. No veto, because a demo writes offline, but it gets
quoted with its hardware.

## 8 · The cheaper rival: feed order

**Yes, the feed-order arm is a baseline the plan arm must beat, and it runs in the same pass** (arm 2 above). The case for it:

- S163, S164 and S167 all show the model **reads top-down**. If the top of the feed is near and famous, the free-write may plan a
  reachable day on its own, with no second call, no schema and no Swift.
- It is **geometry, and removes nothing**: bands by `stopDistanceWords` (close by, further out, a long way out), near-pins by
  sitelinks first within a band, then the menu's own shuffle. Items with no coordinates go **after** the banded items, since an
  unknown distance shouldn't outrank a known near one.
- **It needs one rule settled first.** Pins and menu render in separate blocks today (*"Things you saw and did"* /
  *"Places you could eat and drink"*). The sort happens **within each block**, so the headings and the eat/drink split, which
  carry the angle cells (`EATEN`, `BOUGHT`), stay as they are. A single merged list would be a second variable.
- If arm 2 matches arm 3 on the primary rows, **the second call hasn't earned its place**, and the trial writes up the sort.

## 9 · The S169 build step

1. **Read §1.3's sources again at build time**, and probe `fm-writer` with a 3-id schema on one S167 record. Does it decode? Is the
   response the JSON expected? Is it byte-identical across three replays on one seed? Does any id fall outside the list?
2. Build the feed-order sort and the `plannedDay` arm, OFF, with tests for structure only (the id list and feed match, the
   writer's feed is exactly the chosen lines, Bonsai's `plan` throws, the text path is byte-identical).
3. Build `plan_rows.py` and validate it both ways (§6.2) **before** any batch.
4. Byte-check host against sim on one plan request.
5. **Run the position probe** (§6.2) and read it. It decides whether arm 3 runs as designed or the trial goes to feed-order only.
6. Write the pre-registration's numbers. The n=12 steer is S170's.

## Sources

Checked 2026-11-26 (S168), with signatures confirmed in the Xcode 27.1 `FoundationModels.swiftinterface`:
- Guided generation: https://developer.apple.com/documentation/foundationmodels/generating-swift-data-structures-with-guided-generation
- `GenerationGuide`: https://developer.apple.com/documentation/foundationmodels/generationguide
- `DynamicGenerationSchema`: https://developer.apple.com/documentation/foundationmodels/dynamicgenerationschema
- `GeneratedContent`: https://developer.apple.com/documentation/foundationmodels/generatedcontent
- `GenerationSchema`: https://developer.apple.com/documentation/foundationmodels/generationschema
- `respond(to:schema:includeSchemaInPrompt:options:)`: https://developer.apple.com/documentation/foundationmodels/languagemodelsession/respond(to:schema:includeschemainprompt:options:)
- `GenerationOptions`: https://developer.apple.com/documentation/foundationmodels/generationoptions
- Errors: https://developer.apple.com/documentation/foundationmodels/languagemodelsession/generationerror · https://developer.apple.com/documentation/foundationmodels/languagemodelerror
- The `anyOf` bug: https://developer.apple.com/forums/thread/812501
