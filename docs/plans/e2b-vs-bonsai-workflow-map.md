# E2B (bench, today) vs Bonsai (host-side, S70–S78) — the workflow map

> Written S79-open, before any Test-2 code. The purpose is to see **exactly what changes** when
> Bonsai replaces E2B in the bench: which prompts survive, which machinery deletes, what data moves,
> and how many model calls a game costs. Everything below is read off the live code —
> `androidApp/src/main/kotlin/uk/co/zlurgg/` for E2B, `~/StudioProjects/quant-spike/` for Bonsai.

---

## 1 · E2B — the bench game, start to finish

Engine: `GemmaEngine` (LiteRT-LM 0.12.0, Gemma 4 E2B int4, one `Conversation` at a time).
Orchestrator: `GameSession.kt`. Prompts: `Prompts.kt`.

```
startNewGame()
│
├─ 1. ANCHOR PICK ................................ network only
│     RandomWikivoyageAnchorPicker → category pool → random title
│     → validate (has {{geo}}, ≥4 listings, not an aggregate)
│
├─ 2. MENU FETCH — WikivoyagePrimaryFetcher.invoke() ....... ① MODEL CALL
│     resolveArticle → wikitext
│     parseListings → balanceListings(seed)      ← deterministic
│     extractSection("Understand") capped
│     renderDistillInput(understand, candidates)
│     ► engine.generate(WIKI_DISTILL_SYS, …)     ← THE DISTILLER
│       output = ≤ maxMenuLines "menu lines" — BARE NAMES, descriptions stripped
│
├─ 3. ITINERARY CONTEXT — fetchItineraryContext() .......... network only
│     Wikidata P17 (country) → P37 (language)
│     Commons leadImage → postcard (+ deLeakAttribution)
│     extractSection("Get around")  capped
│     extractSubsection("Climate")  capped        ← CLIMATOLOGICAL PROSE
│     eateries = EAT/DRINK listings, opener-excluded, shuffled
│
├─ 4. OPENER ............................................ ②③④ UP TO 3 CALLS
│     system = Persona.GUESS_ITINERARY
│     user   = buildItineraryUserMessage(
│                stops[≤4], eateries[≤2], getAround, climate, placeContext)
│              + senseLensInstruction(ROTATE)     ← E2B register knob
│     temp 0.8 · ITINERARY_ATTEMPTS = 3
│     pick = tiered (3 = no leak AND ≥2 named stops · 2 = no leak · 1 = leaks),
│            early-break on tier 3                ← deterministic
│
├─ 5. CLUE PREFETCH (background) ................... ⑤…⑭ UP TO 10 CALLS
│     enrichForClues → fetchClueEnrichment(): reserveLines / getAround /
│       eateries / buildings, each deduped against the opener TEXT (S57)
│     for lens in CLUE_LENSES.shuffled() = [FORAGER, ARCHITECT, LINGUIST]:
│       ► gate call (FORAGER only — the one lens with a viabilityQuestion)
│           system = Persona.LENS_VIABILITY_GATE  → yes/no
│       ► 3 candidate calls (candidatesPerCell = 3)
│           system = Persona.CLUE_VOICE
│           user   = buildClueCellUserMessage(… + lens.promptText)
│                    · FORAGER/ARCHITECT → "Around you:" reserve + country steer
│                    · LINGUIST          → language grounding + "Earlier you wrote:"
│       ► ClueCellScorer picks              ← deterministic, no model
│     queued; "Ask Pip" pops one — no new call at reveal time
│
└─ 6. GUESS ......................................... ⑮ 1 CALL PER WRONG-COUNTRY MISS
      placePin() silent → commitGuess()
      Haversine + DistanceBand                      ← code
      reverse-geocode guess + answer (Nominatim) → ISO country, admin-1 region
      GIANT_COUNTRIES ⇒ win needs same region too
      • wrong country      → ► Persona.GUESS_VERDICT (band gloss only, no km)
      • right country/win  → deterministic strings, NO model call
      clues unlock at countryReached; arrow at countryWon
```

**E2B model calls per game: 1 distill + ≤3 opener + ≤10 clue + ≤3 verdict ≈ up to 17.**

---

## 2 · Bonsai — what was actually run host-side (S70–S78)

Engine: mainline `llama.cpp` (`llama-server`, OpenAI-shaped `/v1/chat/completions`), stateless
system+user per call. On-device the JNI `nativeGenerate(system, user, …)` is the same shape.
Sampler locked everywhere: **temp 0.5 · top_p 0.9 · top_k 20 · min_p 0 · stop `<|im_end|>`,
`<|endoftext|>`**.

```
draw_anchors.py — the DATA path (mirrors the app, minus one thing)
│
├─ category pool → random title → reject aggregate / <4 listings / no {{geo}}
├─ Wikidata P17 → P37
├─ parse_listings → balance_listings(eatDrinkCap=2, max=18)     ← byte-ported from Kotlin
├─ stops = non-eat/drink [:4]   eats = eat/drink [:2]
│    ⚠ WITH DESCRIPTIONS — "name — description" (the S71 L1 win)
│    ⚠ NO DISTILLER CALL. The model never compresses the menu.
└─ fetch_live.py: Wikivoyage prop=coordinates → Open-Meteo current + daily
     → lean live block: real date + condition word + rounded temps + wind
     ⚠ REPLACES the Climate prose entirely (feeding both = a contradiction)

OPENER — tune_opener_v5.py, scaffold v9
│  system = SYSTEM_V9 (= v4 with the scripted "head home" close → "one day going by")
│  user   = country/language steer
│           + "Things you saw and did today:"  stops[≤4] WITH descriptions
│           + "Places you could eat and drink:" eats[≤2]
│           + ⚠ "How people get around here:" DROPPED (S70 v3 — length + confab driver)
│           + ⚠ Climate section DROPPED, live block appended
│           + TASK_V9
│  best-of-N (N=3 A/B, N=5 locked tune) · pick = non-leaking + ends_clean + most named
│                                                  ← deterministic nav aid, not the verdict

CLUES — read_clues.py, THREE TIERS (not lenses)
│  ONE shared SYSTEM for all three (short Pip + stay-to-what-you-were-given + no-judge)
│  per-tier TASK — the grounding rail; town adds "pick one thing"
│  ├─ country  ← country Wikivoyage article, sections in EAT-FIRST order (primacy fix),
│  │             names at-or-below the tier stripped, capped
│  ├─ region   ← parent-region article, same treatment           ← THE HINGE, proven S76
│  └─ town     ← up to 3 fresh listings WITH descriptions, opener-deduped, SEE/DO first
│  best-of-3 per tier → 3 calls per tier

VERDICT — read_verdict.py, v6
│  system = SYSTEM_V6 (2nd person restored · no-landscape · no-agree · no-promise · 2 sentences)
│  user   = "The guess is the wrong country. The warmth reading is <BAND — gloss>.
│            React to that warmth."          ← the gloss is load-bearing DATA, not decoration
│  1 call
```

**Bonsai calls for the equivalent work: 3–5 opener + 3 per tier asked + 1 per miss ≈ 8–15, and
zero gate/distiller calls.**

---

## 3 · The diff, on the axes that matter

### Personas / system prompts

| | E2B | Bonsai |
|---|---|---|
| Enum size | `Persona` has 10 entries | — |
| **Used on the game path** | 4 + the distiller's `WIKI_DISTILL_SYS` | **3** |
| | `GUESS_ITINERARY` (opener) | opener `SYSTEM_V9` |
| | `CLUE_VOICE` (clue) | clue `SYSTEM` (one, shared by all tiers) |
| | `LENS_VIABILITY_GATE` (gate) | **— deleted** |
| | `GUESS_VERDICT` (verdict) | verdict `SYSTEM_V6` |
| | `WIKI_DISTILL_SYS` (menu) | **— deleted** |
| Dead on both | `GUESS_OPENER`, `GUESS_OPENER_STANCE`, `OPENER_PLANNER`, `QA_GATE`, `QA_VOICE` | |

### Lenses → tiers (the biggest structural change)

E2B's clue axis is **attention-domain**: 3 lenses (`FORAGER`, `ARCHITECT`, `LINGUIST`), each with
its own `promptText`, its own grounding channel, country/region steering, and (FORAGER) a model
gate. All three fire at **town altitude** — which is exactly why S68 found them lateral, not
narrowing.

Bonsai's clue axis is **altitude**: country / region / town, one shared system prompt, the task
varying only in *which names are forbidden* and (at town) "pick one thing". **The lens set does
not port.** It is replaced, not translated.

### Data — what, when, where

| | E2B | Bonsai |
|---|---|---|
| Stop lines | model-distilled, **bare names** | parsed listings, **name — description** |
| Stop cap / eatery cap | 4 / 2 | 4 / 2 *(deliberately identical)* |
| Weather | Wikivoyage `Climate` **prose** | **live Open-Meteo** + real date; Climate prose dropped |
| Get around | fed to opener + TRANSIT lens | **dropped** (length + confab driver) |
| Country / language | Wikidata P17→P37, steer-only | same |
| Postcard image | Commons `leadImage`, de-leaked | **never handled host-side — a gap** |
| Country-tier data | none | country article, eat-first section order |
| Region-tier data | none | parent-region article, name-stripped |
| Clue newness | dedup vs opener **text** (S57) | dedup vs opener stop names; altitude separation does most of it |

### Model calls / session shape

| | E2B | Bonsai |
|---|---|---|
| Per game (max) | ~17 | ~8–15 |
| Distiller | 1 | 0 |
| Gates | 1 | 0 |
| Opener attempts | 3 (temp 0.8) | 3–5 (temp 0.5) |
| Clue candidates | 3 per lens + scorer | 3 per tier + gate |
| Conversation | LiteRT `Conversation`, one at a time, system in `ConversationConfig` | stateless system+user per call |
| Sampler | temp 0.8 opener / 0.8 default | temp 0.5, top_p 0.9, top_k 20, min_p 0 — **locked** |

### Leak checking

- **E2B:** `detectBareLocationLeak(text, anchorLabel)` + a country-name regex, applied in the
  opener pick only.
- **Bonsai:** `forbidden_terms` = the label's own **phrases** (split on `/`, `,`, parens — so
  "Norfolk Island" isn't reduced to *island*) + country + language + surface variants. Per-tier
  at clue time: names at-or-below the tier.

---

## 4 · What this means for the Test-2 build

**Deletes** (E2B compensation, `[[feedback-subtract-dont-port-for-new-model]]`):
the distiller model call, `LENS_VIABILITY_GATE`, `ClueLens` + `ClueCellScorer` +
`MultiCandidateClueCellRunner`, `SenseLens`/ROTATE, `GUESS_OPENER*`/`OPENER_PLANNER`/`QA_*`.

**Ports as-is** (model-agnostic core): the anchor picker, `parseListings`/`balanceListings`,
Wikidata P17→P37, Commons image, `GuessScoring` geometry, `ReverseGeocoder`, `GIANT_COUNTRIES`,
the recorder, the capture/replay A/B harness.

**Ports as tuned text**: `SYSTEM_V9` + `TASK_V9`, the clue `SYSTEM` + three tier tasks,
`SYSTEM_V6` + the band glosses.

**New build**: the `get(category, anchor)` data layer (S78), the live-facts fetch (Open-Meteo +
`prop=coordinates`), the country + region article fetches with name-stripping and eat-first
ordering, the ladder flow itself, and the JNI narrator wired into `GameSession`.

**Known gaps carried in** — none of this was tested host-side: the postcard image, the ladder
flow, cross-tier dedup in Kotlin, the "Ask Pip" surface, and whether a leak rail holds through a
loop (the S78 probe deliberately carried none).

---

## 5 · The ladder is already in the data — `IsPartOf` (measured, n=20 random pool draws)

Walked `{{IsPartOf|…}}` up from 20 titles drawn at random from the real pool (never picked —
[[feedback-dont-curate-anchors]]). **Resolves 20/20.** Mean 5.3 usable rungs, min 3, max 7 — and
min 3 holds even at the strictest material floor.

```
Dumaguete           Asia ⇒ Southeast Asia ⇒ Philippines ⇒ Visayas ⇒ Negros ⇒ Dumaguete
Buffalo/East Side   North America ⇒ United States ⇒ Mid-Atlantic ⇒ New York (state)
                                  ⇒ Niagara Frontier ⇒ Buffalo ⇒ Buffalo/East Side
Zhuhai              Asia ⇒ East Asia ⇒ China ⇒ South China ⇒ Guangdong ⇒ Pearl River Delta ⇒ Zhuhai
Trondheim           Europe ⇒ Nordic countries ⇒ Norway ⇒ Trøndelag ⇒ Trondheim
Canberra            Oceania ⇒ Australia ⇒ Canberra                        ← the degrade case, 1/20
```

**⇒ Use every level, at whatever granularity the place affords** (user, S79). Consequences:

- **country → region → town is the FLOOR, not the design.** Nobody drops below 3 rungs; most give
  5–6. The ladder gets richer for free where the data is richer.
- **The `GIANT_COUNTRIES` special case leaves the clue path.** Adaptive depth stops being a
  hardcoded 9-country list and becomes a property of the place. (The giant list still earns its
  keep for the *win unit* — do not fold the two together.)
- **The sub-continental rung is a free band of narrowing** between "which continent" and "which
  country" — the hardest jump in the current game. Southeast Asia 29,354 · East Asia 25,945 ·
  Nordic countries 25,453 · Mid-Atlantic · New England · Visayas · Iberia.
- **Selection is content-driven, not hop-count-driven.** Roughly half the *immediate* parents are
  administrative shells with no prose at all (Bangkok Metropolitan Area 0 · Canyon Country 0 ·
  West Coast (Malaysia) 0 · Shefa 0). Walk up until a level has material.
- **The country level is identifiable without a country list** — every chain passes through it
  exactly once and we already resolve the name from Wikidata P17.
- **Normalise underscores** — `IsPartOf` values arrive as `United_States`, `Greater_Boston`,
  `South_Korea`. (This bit the analysis script before it could bite the app.)

**ANSWERED (S80) — the continent rung FAILS; the ladder starts at the sub-continent where one
exists, otherwise at the country.** Measured on a fresh 10-anchor draw, every rung generated
(`read_rungs.py`), then a single-variable follow-up (`read_rungs_nocap.py`). It fails **both** ways,
so neither branch is inference:

- **Captions kept → confidently wrong about the wrong part of the continent.** A continent article is
  *about* the name we strip, so stripping leaves subjectless wreckage ("Most of has a temperate
  climate", "Most languages belong to the Indo- language family") and the only intact concrete
  material left is image captions — which at that altitude name a **different place from the answer**.
  Europe returned the same *Paphos, Cyprus* caption to **4 of 5** anchors, including
  **Nuuksio National Park (Finland, 60°N), which got a Mediterranean coastal clue**; North America
  gave Mexico City *permafrost* and Banff *pre-Columbian Mexican chocolate*.
- **Captions stripped → the predicted stereotype collapse.** Europe becomes "temperate climate
  moderated by the Gulf Stream… Indo-Indo language family… 745 million inhabitants".

⇒ **This is S76's California weld one altitude higher, and it generalises: name-stripping degrades in
proportion to how central the stripped name is to the article.** Town listings barely notice; country
articles mostly survive; continent articles collapse.

**CORRECTION (same session, user) — the finding is "don't FEED the article at this rung", not "drop
the rung".** The reads above were graded against *does it narrow toward the answer*, which is the
wrong bar for this rung. **Its job is to move a player who guessed the wrong continent onto the right
one** — the player clicks Canada because the opener had French in it, the answer is in France, and
the clue's job is *Europe*, not *France*. Under that bar:

- **The rung does not need Wikivoyage at all** (user). A recall-only probe (`probe_continent_recall.py`,
  no article fed) shows the model holds continent-identifying content: words appearing for one
  continent and no other are *acacia / antelope / savanna / barefoot* (Africa), *bakery / bread /
  cheese / archway / cart* (Europe), *banana leaves / buns / bridge* (Asia), *terraced / maize /
  beans / deltas* (South America), *coral / crabs / birdsong* (Oceania). **Stereotype is the wrong
  register for narrowing and the RIGHT one for identifying a continent.**
- Recall-only also **removes the name-stripping collapse outright** — that failure existed only
  because we fed the article — and has **zero leak surface** (the generator is never told the answer),
  zero fetch and zero rate-limit cost.
- **What it needs is a TASK change, not a data change.** As generated, the signal is buried: within-
  continent overlap 0.146 vs cross-continent 0.095 is a **1.53× ratio** because all six continents
  share one purple-prose register — ~100 words of interchangeable atmosphere carrying ~5 identifying
  words. The fix is the S76 clue recipe at a new altitude: ask for food, signage and what people are
  doing, in Pip's short grounded register, not landscape mood. **Phase 3 work.**
- **Two things to watch when it is built.** **North America is the weak case** — its unique markers
  came out as *diesel / gas / industrial / bike / chimneys*, which could be anywhere developed. And
  if stereotype is the *mechanism* rather than a bug, **Africa resolves to savanna, mud-brick huts and
  barefoot children every game** — a product problem, not a quality one.
- The **anchor-aware** variant (tell it the real place, ask for a wider-world clue) is **not** the
  route: it stops writing at continent altitude and invents a town instead — "the clock tower chimed
  at 10:03 a.m.", a Paris bakery sign reading *"Boulangerie des Petites"* — puts **Madrid on a coast**
  and **Nuuksio in mountains**, and drifts into country-identifying detail the rung leak-check cannot
  see ("I walked along the Seine").

**Two consequences beyond dropping the rung:**

- **Caption policy is PER-ALTITUDE.** S76's keep-captions rule was tuned at country/region, where
  captions carry the concrete gold (buffalo wings, Duden/Zuse). At continent they are the misdirection
  vector. At sub-continent they cut both ways — they gave Southeast Asia its durian and the Nordic
  countries their salmon-on-rye, *and* gave Britain and Ireland a confabulated fast-food chain called
  "McDonal Wales", which stripping them fixed.
- **Above the country the clue is PLACE-INDEPENDENT** — the fed article is identical for every game on
  that continent, so it repeats *across games*, not just within one.

**The sub-continent rung PASSES but is thin cover:** 4/4 narrow genuinely (Southeast Asia, Nordic
countries, Iberia, Britain and Ireland), but **only 4/10 chains have one** — the "free band of
narrowing" is missing from more than half. And the middle band's failures track **article size, not
altitude**: Alberta Rockies (609 chars) → "the car-park is about 300 metres from the main trailhead";
Buckinghamshire (1,196) → "many country pubs, serving excellent food". **Filter rungs on material; a
character floor is a usable proxy** (200 chars of built context here; the qualitative failures sit
under ~1,500 chars of source).

**Open:** we can only *test* a guess at altitudes Nominatim gives us (country + admin-1). Lean =
serve clues at testable altitudes but **draw material from the finer rungs** as you descend, so the
intermediate rungs are extra clue supply rather than extra gates. The alternative (resolve the
guess's own chain per guess) costs a lot more network.

**Open:** ladder depth. With the continent rung dropped (S80) it is ~4.9 usable rungs × 3 guesses
≈ 15, not 21 — smaller, still probably too long. Cap depth, or spend fewer guesses per rung as you
descend. Pick a starting rule; don't discover it.

**Rate limits are a design input.** Wikimedia 429s a burst hard (the probe needed
`draw_anchors.with_retry`). The lazy per-tier fetch was already specified on cost grounds; it is
*also* a rate-limit requirement. Upper-rung articles should be cached with a long TTL — unlike town
articles they are **shared across games** (every US game wants the same `United States` article).

---

## 6 · How the data is organised — and what we throw away

**The categories are the SOURCE'S, not ours.** Listing `type` comes from the template name
(`{{see}}`/`{{do}}`/`{{eat}}`/`{{drink}}`/`{{buy}}`) or the `type=` param on generic
`{{listing}}`/`{{marker}}`; the section headings are Wikivoyage's own. We invent no taxonomy —
right side of [[feedback-ai-driven-choices]], keep it. But we **discard** the structure that
arrives with them.

### 6a · At town level we parse typed records, then flatten them to strings

`parseOneTemplate` builds a full param map and keeps three fields:

```kotlin
val params = HashMap<String, String>()
for (p in parts.drop(1)) { params[key] = value }   // every named field parsed
…
return Listing(name, type, description)             // 3 of ~15 kept
```

then `renderListingLine` flattens the survivors to `"name — description"`. **Field census, 1,168
listings over 15 random town articles:**

```
KEPT    name          100%      BINNED  address        78%   ← real street address
KEPT    content        85%      BINNED  url            67%
                                BINNED  lat / long     67%   ← per-listing coordinates
                                BINNED  phone          65%
                                BINNED  directions     43%   ← "500m east of the station"
                                BINNED  hours          41%
                                BINNED  price          35%
                                BINNED  wikidata        9%   ← NOT a foundation
```

**`wikidata=` is only 9%** and heavily skewed (Zurich 30/165, Seattle 17/100; Bangkok districts 0,
Kununurra 0, Hyden 0) — a bonus where present, never something to design around. The hypothesis
that listings hand us QIDs nearly free is **refuted**.

**The real find is `address` (78%), `lat`/`long` (67%), `directions` (43%).** Three times more
available than the QID route, typed, unweldable, directly locating — and binned today. This
attacks a *measured* failure: S77's residual was **invented signage and invented addresses**
("1899 — Still in business", a sign reading *kopi lemak*, "Mill Lane"). We hold real addresses on
78% of listings and discard them, then watch the model fabricate replacements.

### 6b · Above town level there are no listings at all

| | listings (min/med/max) | prose (median) |
|---|---|---|
| **Town anchors** (n=20) | 2 / **45** / 160 | 6,691 |
| **Rungs above town** (n=71) | 0 / **1** / 68 | **8,900** |

**35 of 71 upper rungs carry zero listings; only 3 carry ≥20.** Utah 0 · Guangdong 0 · Asia 0 ·
Catalonia 1 · Massachusetts 1 · New York (state) 1 · United States 6.

**"No listings" ≠ "no information."** The upper rungs carry *more* prose than the towns. Utah has
11,945 characters of real, specific material — it is simply all in sentences, not in records. The
upper rungs are not information-poor, they are **shape-poor**. That is what Wikivoyage *is*:
regions are written as prose, towns as listings.

⇒ **The S76 California weld was not bad luck.** It was a *region-tier* weld, and the region tier is
the one tier with nothing but blob. Adding rungs (§5) **multiplies** blob exposure, because every
new rung is above the town.

### 6c · Is the blob worse? Measured yes — twice

- **S71** — L1 (structured listing descriptions) corrected the Kaaba confab 5/5; L2 (+ raw
  `Understand` prose) gave no faithful gain, **more** leaks (7/10) and confab-elaboration.
- **S77 Bangkok** gives the mechanism: a description packing 7+ entities into flowing prose fused
  three listings into one object and stapled a theatre's `2007` onto a skating rink. **Typed fields
  cannot do this** — `inception=2007` either belongs to a record or is absent.
- **S78** closes the other end: labels alone also fail (the model invents attributes it can't
  recall). Target = **typed fields**, not labels, not blobs.

### 6d · What Wikidata can and cannot supply above the town (n=10 entities)

Reliable surface, after stripping the cross-reference IDs (Britannica/GeoNames/VIAF/Freebase/…):

| property | present | |
|---|---|---|
| P1082 population · P2046 area · P625 coordinates · P31 instance of | 10/10 | quantitative |
| P47 **shares border with** · P610 **highest point** · P36 capital | 9/10 | locating |
| P30 continent · P17 country · P2936 language used | 9/10 | ladder / steer |
| P1549 **demonym** · P1705 **native label** · P421 timezone | 8/10 | naming |
| P150 contains admin entity · P131 located in admin entity | 9/10 · 8/10 | **ladder fallback** |

`P1705 native label` is [[project-linguist-signs-data-not-prompt]]'s want, at region altitude.
`P150`/`P131` give a Wikidata fallback for the ladder when `IsPartOf` is missing or useless.

**But be straight about what this is: a thin, generic skeleton.** ~8–10 usable facts per entity,
mostly quantitative or nominal. Now compare what actually made S76's region tier work — *Louisiana
bayou/gumbo/crawfish · Lower Saxony North-Sea/Grünkohl-kale · Queensland sugarcane/mango/tropical*.
**None of those are Wikidata claims.** They all came out of the prose.

⇒ **Wikidata does not replace the region prose.** The design is **typed anchors + a bounded prose
slice**: the typed facts are unweldable fixed points the prose cannot corrupt, and the prose
supplies the character we then *manage* rather than eliminate. That is a weaker claim than
"structure solves the weld" — say it now rather than discover it in Test 2.

*(Caveats: 6a is n=1,168 listings, solid. 6d is n=10 entities and measures **availability, not
usefulness** — the ID junk was filtered by eye, and "present" ≠ "makes a good clue".)*

---

## 7 · The standing principle for the data layer (user, S79)

> **Give the model the richest possible data we can, then let it do what it wants with it.**

This is the positive half of [[feedback-ai-driven-choices]] — that memory says *don't filter,
don't pre-select, don't judge on our end*; this says *actively go and get more*. It reaffirms the
S76 steer (not against new/deeper data — the opposite; use the model's upper capacity) and it is
what §6 argues for: we are currently **discarding structure we have already fetched**.

**The one measured qualification — "rich" means STRUCTURE, not VOLUME.** Every time we fed 1-bit
more *prose*, it got worse; every time we fed it more *typed fact*, it got better:

| more of… | result |
|---|---|
| structured listing descriptions (S71 L1) | confab **fixed** 5/5, leaks neutral-to-better |
| raw `Understand` prose (S71 L2) | no gain, leaks **7/10**, confab-elaboration |
| a fat live-weather block (S77) | precise figures **recited** — the lean block won |
| one stray vivid caption (S76 California) | **hijacked the whole picture** |
| the stops list alongside a specifics clause (S77) | ungrounded numbers 13 → 7 when stripped |

So the principle in the form the evidence supports: **maximise the number of typed, addressable
facts; keep prose bounded and lead it with the distinctive sections.** "Let it do what it wants"
= we hand over the whole record and never pre-select which field matters — the model chooses
([[feedback-ai-driven-choices]]) — not that we pour in more text.

**Immediate consequences for `get(category, anchor)`:**

1. **Stop flattening listings.** Return the record — `name`, `type`, `description`, **`address`,
   `lat`/`long`, `directions`, `hours`, `price`**, and `wikidata` when present. Rendering to a
   string is a *narrator* concern, not a data-layer one.
2. **Delete the distiller** (§1 step 2). It spends a model call to compress typed records into
   bare names — the exact lossy step S71 and S78 both argue against.
3. **Upper rungs = typed claims + bounded prose**, prose led by the distinctive sections
   (eat-first, the S76 primacy fix), never the whole article.
4. **The listing's own `lat`/`long` is a second geometry source** we already hold — worth knowing
   it exists before the ladder needs per-venue distance.

---

## 8 · Stage 2 decided — the distiller goes, and the feed widens (S79, measured)

### 8a · The distiller does NOT invent — that argument is dead

Suspicion checked against 120 recorded menu lines, re-fetched and matched to the source article:
**1 untraceable (<1%)**, and that one ("Olympian Sliding Centre" at Igls) is a rewording of the
real bobsleigh track. *(A first pass said 5% because listing **descriptions** were left out of the
haystack — unfair, the distiller is shown them.)* The distiller is faithful. It is not deleted for
lying.

### 8b · It is deleted because it REWRITES, and a rewrite has no key

The distiller's output is model-generated text with no identity — "Olympian Sliding Centre" is not
the listing's name, so nothing can be joined back to the record. **Therefore `address`, `lat`,
`long`, `directions`, `hours` can never reach the narrator while the distiller is in the path.**
§6/§7 and the distiller are mutually exclusive.

Supporting: it is **two** calls, not one (opener menu *and* clue reserve); every tuned Bonsai
scaffold was built without it; and the same file already does it the other way for `eateries` and
`buildings` (pure type-filter, no model call, model chooses at write time) — deleting it makes the
opener path consistent with the two channels beside it.

⇒ **Whatever selection we ever want must return REFERENCES, not rewritten text.** (If junk becomes
a problem in playtest, the fallback is a selection call returning **record indices** — keeps the
judgement *and* the key. Not needed yet.)

### 8c · The feed-width A/B — arm B adopted

Single variable (`t4.STOP_CAP`), one draw of **10 fresh anchors** ([[feedback-fresh-anchors-each-pass]]),
identical v9 scaffold / sampler / live-weather, best-of-3 → 60 generations.
Harness: `~/StudioProjects/quant-spike/ab_feed_width.py`; read: `out/ab_feed_width_s79ab.md`.

| arm | stops fed | ends_clean | leaks | next_day | ungrounded numbers | ungrounded propers | named (abs) | words |
|---|---|---|---|---|---|---|---|---|
| **A** cap 4 (a shuffle chooses) | 4 | 25/30 | 8/30 | 0/30 | 8 | 10 | 1.7 | 261 |
| **B** full menu (the model chooses) | ~16 | 25/30 | 6/30 | 0/30 | **6** | **6** | 2.7 | 219 |

**The S77-derived worry is REFUTED.** Widening the list was predicted to *raise* invented
specifics (S77: ungrounded numbers 13 → 7 when the list was stripped). It fell — 8 → 6 numbers,
10 → 6 propers. More material made it invent *less*. Termination untouched.

**Human read (the verdict, [[feedback-good-clue-not-no-defects]]) — 2 of 3 to B, not a rout:**
*Exeter* B better (names 4 vs 3; A invents a live pig at The Fat Pig — "a real, snuffling thing";
B recites "17 km/h", the known S77 class). *Ijevan* B better (A names **zero**, inventing a weaving
pattern called "Tavush" — the province name). *Copenhagen/Christiania* **A better** — B went vaguer
("the iron workshop" vs A's Qsmedien / Café Nemoland), ran short, and garbled "half-finished,
half-finished".

**ADOPTED: B — on the honest grounds.** Not "B wins": at n=10 the gaps are small and naming is not
an axis we decide on (~20pp noise floor; note B names 2.7 of 16 = 17% where A names 1.7 of 4 = 43%
— absolute up, fraction down). The grounds are **(1) B costs nothing measurable, and (2) it replaces
a seeded shuffle with the model choosing.** Keeping A would preserve an arbitrary chance-based
selection for no measured benefit.

**The deciding principle (user, S79):** *the goal is the small model doing as much work as it can be
tuned to* — us doing that work in the codebase fits the investigation worse. Same argument as
[[feedback-ai-driven-choices]]: substituting our heuristics for the model's judgement both
contaminates the finding and builds the wrong product.

**Watch, don't act on (n=1):** B runs shorter (219 vs 261 words) and occasionally thin — the
Copenhagen candidate reads truncated. Track it across the next draw.

### 8d · The Kotlin change this specifies (queued, not yet written)

1. **`Listing`** — carry `address`, `lat`, `lng`, `directions`, `hours`, `price`, `wikidata`
   alongside `name`/`type`/`description`. Add with defaults so existing construction sites hold.
2. **`parseOneTemplate`** — populate them (the params are already parsed into the map and dropped).
3. **Delete both `engine.generate(WIKI_DISTILL_SYS, …)` calls** (`invoke` + `fetchClueEnrichment`),
   plus `WIKI_DISTILL_SYS` / `buildWikiDistillUserMessage` / `renderDistillInput` / `parseLines`
   once unused. **`WikivoyagePrimaryFetcher` then no longer needs its `engine` param** — the data
   layer stops depending on the model at all. Ripples into DI (`WendApplication`).
4. **`MenuFetch.Success.menu: List<String>` → `List<Listing>`**, so the record survives to the
   narrator. Ripples into `GameSession` (stops / `OpenerInfo.pickedItems` / `countNamedMenuItems` /
   `namedInOpener`), `buildItineraryUserMessage`, and the recorder (`TwoStageOpenerCell.menu` needs
   `@Serializable` on `Listing`). **Rendering a record to a string becomes a NARRATOR concern.**
5. **Drop `ITINERARY_STOP_CAP`** from the opener feed (arm B). `EAT_DRINK_CAP = 2` inside
   `balanceListings` already caps eateries in both arms — leave it.

---

## 9 · Stage 3 decided — the itinerary context collapses to three channels

`fetchItineraryContext` already makes **no model call**. Five channels in, three out:

| channel | verdict | why |
|---|---|---|
| `placeContext` (P17 → P37) | **Keep** | in the Bonsai path; feeds both steering lines |
| `image` (Commons + `deLeakAttribution`) | **Keep as-is** | UI only, not a generation input; the credit de-leak is a real leak surface |
| `getAround` | **DELETE** | zero live consumers |
| `climate` | **DELETE → live weather** | S77: feeding both is a contradiction (Igls's August snow) |
| `eateries` | **MERGE into the menu** | one parse, one balance; the narrator splits by type |

**`getAround` has no consumers left.** S70 v3 dropped it as "a length + a confabulation driver"
([[project-transit-confabulates-e2b]]) and the host `rebuild()` filters it out — so every tuned
Bonsai result was produced without it. Its only other consumer was the TRANSIT lens, and
`CLUE_LENSES` is now `[FORAGER, ARCHITECT, LINGUIST]`. Remaining references are `QaSpikeRunner`
(parked) and `RawChatScreen` (dev harness) — nothing on the game path.

**We can skip a network call the host harness needs.** `fetch_live.py` fetches Wikivoyage
`prop=coordinates` first; the app already holds the coord (`parseGeo` reads `{{geo}}` during the
anchor pick and it rides on the `Anchor`). Straight to Open-Meteo.

**The eateries channel disappears rather than changes.** Post-distiller there is one balanced
candidate list already containing up to 2 EAT/DRINK, so the second `parseListings` pass, the
`excludeItems` filter and the double cap all go. Keeping the exclude would be actively *wrong* —
`menu` now contains eat/drink listings, so "exclude what the opener's menu used" would filter out
the eateries themselves. **Honesty note:** the §8c A/B widened **stops only** (eateries stayed at 2
in both arms). Widening eateries is a separate, untested knob — leave it at 2.

⇒ `ItineraryContext` collapses to `(placeContext, image, weather)`; `resolveArticle` runs once, not
twice. **After stages 2 + 3 the data layer makes ZERO model calls** (E2B's made two). That is the
`get(category, anchor)` shape — pure retrieval, all judgement at generation time.

### 9a · Native script IS reachable — and it's the LISTING channel, not the town one

Probed at both levels, 14 random pool titles / 770 listings:

| route | coverage | useful? |
|---|---|---|
| **Town** — Wikidata **P1705** native label | 6/14 present, 5 differ from en, **4 non-Latin** | present exactly where it means something (Bangkok ถนนรัชดาภิเษก, Slyudyanka Слюдянка, Köln, 香港); absent for Anglophone places — correct, not a gap |
| **Listing** — the `alt=` param | **132/770 (17%), 45% of them non-Latin** | Listvyanka 27/28 all non-Latin · Slyudyanka 20/23 · Bangkok 11/37 (9 non-Latin) · Wolmyeongdong 2/2 · Poipet វត្ត​ម៉ុងចិន |

**The listing route is the right one.** The town's native name *is the answer* and can never be
printed; `alt=` gives native names for **the venues Pip visits** — exactly what Pip should be
naming. This is literally S77's ideal (a real phrase in the local language, language never named),
and it is **available today and discarded**: `parseOneTemplate` uses `alt` only as a *fallback* when
`name` is missing.

Tie-back to a measured failure: S77's `Thai Life Permanent Exhibition Hall` description was ~10
instances of forbidden Thai/Thailand/Thais, so the leak rail **emptied the page's richest listing**.
Its `alt=` is หอไทยนิทัศน์ — no forbidden Latin token, so the rail cannot empty it.

**⇒ P1705 earns its keep as a LEAK-RAIL input, not a clue input.** The leak check is Latin-token
based, so native script passes untouched — a feature for `alt`, a hole if a listing's alt
bare-names the town in script. Add the town's P1705 to `forbidden_terms`.

**UNTESTED and important:** whether Bonsai renders Thai / Cyrillic / Korean faithfully at 1-bit.
Non-Latin tokenisation at Q1_0 is unmeasured and may garble. Check it during stage-4 tuning before
committing the channel.

---

## 10 · Stage 4 decided — the opener generation

| piece | verdict |
|---|---|
| `Persona.GUESS_ITINERARY` | **Replace** with `SYSTEM_V9` |
| `buildItineraryUserMessage` | **Replace** with the v9 shape (steer + records + live block + `TASK_V9`); the getAround and climate blocks go |
| `senseLensInstruction(ROTATE)` | **DELETE** — the E2B register knob, on the S75 shed list, absent from the Bonsai path |
| `ITINERARY_TEMPERATURE = 0.8` | **→ 0.5.** Non-negotiable: 0.8 was an E2B sweep result; every Bonsai scaffold is tuned at temp 0.5 / top_p 0.9 / top_k 20 / min_p 0 |
| `leaksLocation` | **Re-base** to the host's phrase-split `forbidden_terms` + venue-stripping `leak_check`, **plus P1705** (§9a) |
| `MIN_NAMED_STOPS = 2` | **Keep as a pick GATE, never as a tuning axis** (~20pp noise floor) |

**The picker has a real gap.** The app tiers on leak + named-count only; the host picks on
`(clean, ends_clean, named, -words)`. It includes **termination** — the one axis v9's adoption
actually rests on (`ends_clean` 22/30 → 29/30, replicated on held-out anchors). **As it stands the
app can prefer a candidate that trails off mid-sentence over one that finishes cleanly.** Port the
host picker.

**Best-of-N stops being free.** Host-side it cost nothing; on device each attempt is a full
~21–35 s generation, so N=3 is 60–105 s before the player sees anything. Take that as a deliberate
Track-B decision (N=2, or N=1 with retry-on-fail) rather than inheriting N=3 from a harness where
latency did not exist.

---

## 11 · Stage 5 decided — the clue path is the biggest deletion

### The structural incompatibility

**Every clue today is generated before any guess exists** — the whole rotation is prefetched off
the opener in a background job. The ladder's premise is that a clue fires *in response to a failed
guess, at the altitude the guess went wrong*. That altitude is unknowable until the pin lands.

⇒ This is not a tuning change. **The batch-prefetch-then-pop architecture is what the ladder
replaces.**

| piece | verdict |
|---|---|
| the prefetch rotation (`startPrefetch`) | **DELETE** — inverted to guess → failure altitude → fetch rung → generate |
| `CLUE_LENSES` (FORAGER/ARCHITECT/LINGUIST) | **DELETE** — all three fire at *town* altitude, which is exactly why S68 found them lateral not narrowing. The rung axis replaces the attention-domain axis |
| `MultiCandidateClueCellRunner` (384 ln) | **DELETE** — a batch-harness abstraction (fixture sets, cell indices, batch IDs, seed offsets) that `GameSession` instantiates *per lens, per clue* |
| `ClueCellScorer` (306 ln) | **DELETE** |
| `LENS_VIABILITY_GATE` + `runGate` | **DELETE** — S76's tiers need no gate |
| `fetchClueEnrichment` (~70 ln) | **DELETE** — all four channels are gone (distiller / getAround / eateries-merged / buildings-with-its-lens) |
| `Persona.CLUE_VOICE` | **Replace** with S76's shared clue `SYSTEM` + one task per rung |
| `askForClue` gated on `countryReached` | **REPLACE** — clues stop being a locked toolkit and become the response to a failed guess. Supersedes the S65/S68 unlock structure |
| `totalLensRounds` / `prefetchComplete` | **DELETE** — the ask-cap was lens-count; under the ladder it is guesses-per-rung |
| `namedInOpener` | **KEEP** (below) |
| `RevealedClue` / `TimelineEvent.ClueRevealed` | **Keep**, plus the rung it came from |

The replacement for the runner is ~20 lines: build the rung's user message, best-of-3,
deterministic pick. S76 proved one shared system prompt + a per-tier task carries all three
altitudes. **Net ≈ 1,000 lines deleted from the clue path.**

### What genuinely survives

**`namedInOpener`** — the S57 newness mechanism (accent/`&`-normalised full-name match plus a
conservative ≥2-distinctive-token subset, so "Compañia"/"Compañía" match and "Nic et Pic Café" is
caught by nic+pic, while "Central Cafe" survives an opener's "Central Station"). Model-agnostic and
worth carrying — extended to dedup each rung against the opener **and** previously revealed clues.

It matters less than it did: S76 found **altitude separation gives newness almost for free**
(Berkeley's three altitudes didn't overlap). Residual risk is *within* a rung, across its ≤3 clues.

### The thing to design for, not discover

**Prefetching was hiding clue latency.** On-demand generation after a failed guess makes the player
wait a full generation (~20 s+) at the exact moment they are stuck.

But the altitude is largely **predictable** — before any guess the likely first failure is "wrong
country"; after a wrong-continent guess the next rung is known. So **speculatively prefetch the
coarsest un-served rung in the background.** The plan lists this as "optionally background-prefetch
the next tier"; treat it as **required**, not optional.

### New and unbuilt

`get(category, anchor)` for the continent/country/region rungs · the `IsPartOf` chain walk + rung
selection (§5) · the **failure-altitude computation** from the guess's Nominatim country/admin-1 ·
reveal-and-advance · the 3-guesses-per-rung reset.

---

## 12 · Stage 6 decided — the guess + verdict path

| piece | verdict |
|---|---|
| `haversineKm` · `DistanceBand` · `bearingDegrees` | **Keep whole** — portable core ([[e2b-voice-not-referee]]) |
| `ReverseGeocoder` | **Keep** — the only source of the guess's country/admin-1 |
| `bestGuessResult` vs `guessResult` | **Keep** (the S62 closest-vs-last fix) |
| `voiceMiss` | **Keep**, re-based to `SYSTEM_V6` |
| the 5 message branches | **Re-map to rungs** — one divergence computation replaces five booleans |
| `MAX_GUESSES = 3` | **Per-rung, with reset** |
| `GIANT_COUNTRIES` | **DELETE — becomes data-driven** (below) |

### 12a · Distance operates WITHIN the current rung (decided, user)

The ladder makes one 6-band global scale do two jobs badly. Once the chain gives continent →
country → region, a wrong-continent guess is **categorically** identifiable, and "wrong continent"
is strictly more useful to a player than "FROZEN".

⇒ **Bands measure closeness *inside* the rung you are on; the rung itself carries cross-rung
feedback.** Warmth says how close within the country; the ladder says you are on the wrong
continent.

**This supersedes the carried-forward "split the FROZEN band" item.** That item existed because
`FROZEN` spans 5,000 km → ∞ (max great-circle ≈ 20,015 km) and S64's two real cases —
Mexico-guessed-as-Argentina **7,017 km** and Mexico-guessed-as-Italy **10,237 km** — read
identically. Precision on what was actually broken: S64 had *already* rescued the information by
appending `· ~N km away`, so the player could tell them apart; what was identical was **the band
handed to the model**, i.e. a **voice-variety** problem with a band-granularity cause. Re-scoping
bands to within-rung removes the 5,000–20,000 km range entirely, so nothing has to live there and
the split is no longer needed.

### 12b · The giant list becomes data-driven (decided, user)

The win unit still needs to scale — a dart anywhere on the USA landmass shouldn't win (S64: Cape
Canaveral "won USA" from West Virginia, 1,214 km). Today that is nine hardcoded ISO codes, defended
in-code as "reference geography, like the Earth-radius constant — NOT a content filter".

**That defence doesn't hold once the data can supply it.** §6d found **P2046 `area` on 10/10**
country/region entities — already fetched. So "is this country big enough to need a region win?"
is **read**, not enumerated.

**Standing rule (user, S79): avoid hardcoding whenever the data can supply it** — this extends
[[feedback-ai-driven-choices]] past *content* judgement to our own reference constants and lists.

*Honest caveat:* an area threshold is still a number we choose, so this is a softer win than it
looks. It earns its keep by generalising to every country instead of nine, and by never going
stale.

### 12c · Geocoding is a Track-B problem

Nominatim fires **once per guess**, under a usage policy of 1 req/sec with a required UA. Fine for
a bench playtest; a shipped product needs its own geocoding plan. **Carried into Track-B**
(user) — decide it there rather than discover it at scale.
