# Plan — activity-menu quality: same-model on-device distiller rework

> **OUTCOME — S28 (2026-06-26, built + measured; emulator CPU).** Implemented levers 0/A/C/B/D/E
> within all the constraints below; A/B over 8 UK anchors × 4. **The rework lands:** per-anchor
> opener overlap **0.269 (S26) → 0.195 (S28 menu alone) → 0.161 (stacked form-rotation)**; the
> structured-listing parse (A) eliminated the prose-mining junk class; 7/8 resolve to specific
> articles (0; Snowdonia = accepted national-park floor); type-balance (C) broke the railway-pull;
> length now tracks material (D+E). Residuals as predicted: chain junk still slips the E2B distiller
> occasionally (planner usually drops it); Snowdonia stays the region article. The read also
> surfaced the **next** lever — the forms vary *packaging* not *mode* (tour-log, not adventure) → a
> forms / writer-stance session. Full results:
> [`session-28-opener-menu-rework`](../test-results/session-28-opener-menu-rework.md); dev log:
> [`session-28-activity-menu-rework`](../dev-logs/sessions/session-28-activity-menu-rework.md).

> **Planned in the S27 session (2026-06-26), for a fresh implementation session.** The S27
> form-set re-cut surfaced (and the user confirmed) that the real gate on opener quality and
> variety is **upstream of the writer**: the *activity menu* the opener is built from. This
> plan lifts menu quality **within the load-bearing architecture constraints** — it does NOT
> change the model, the on-device posture, or the organic-per-play fetch.

## Why (the gate, with evidence)

The activity set is decided by two model rounds, **both the shipped on-device E2B**:
1. **Distiller** (`WIKI_DISTILL_SYS` in `WikivoyageFetcher.kt`) — pulls "6 to 8 things" from a
   weighted slice of the Wikivoyage article. Live every play, fresh seed (not cached). Capped at
   `maxMenuLines = 8`.
2. **Planner** (`OPENER_PLANNER`) — picks 3–5 of those 8.

The S26 menus are largely strong (Banksy, York Minster, Shambles, Jorvik, Tate St Ives, Barbara
Hepworth, Llechwedd Slate Mines) but show real, fixable defects:
- **Category over-pull / redundancy.** Snowdonia's 8 lines were **6 railways** (Snowdon Mtn /
  Bala Lake / Corris / Ffestiniog / Talyllyn / Llanberis Lake) — Snowdon-the-mountain wasn't even
  in the menu. This redundancy is a direct cause of the **landmark-monodominant variety collapse**
  (St Ives, Cambridge) thread B/S16/S26 has been fighting.
- **Junk through the net:** "Bristol Blue A3 tourist maps", "Ride Cornwall Ranger" (a bus ticket),
  "1 Bristol Blue Glass" (leaked listing number), Whitchurch Airport (weak).
- **Hard 8-line cap** → caps the reserve, which caps both clue density and variety.
- **The ④ finding (S27 task 1, confirmed):** more grounded picks (6–7 of 8) kills invention but
  **dips variety** (overlap 0.141 → 0.171, below baseline) because picking 6–7 of 8 eats the
  reserve. "More clues + keep reserve" is impossible at an 8-line menu — it needs a richer menu.

A better menu round is therefore the highest-leverage lever available: it improves clue density,
removes junk, breaks monodominance, and unlocks the more-clues-keep-reserve route.

## Hard constraints (load-bearing — the plan must honour all)

0. **General framework, not one-offs.** Every lever must be a general rule that works for *any*
   anchor — never tuning for a particular place. The places in the spike were only probes to find
   the mechanism; nothing place-specific (no place→article map, no per-place weights, no
   hand-listed "junk" tokens) enters the code. The deliverable is the *method*, not a place set.
1. **One model, both queries, on-device (or hosted — but consistently).** The distiller and the
   opener run on the **same** model. No mixed-model architecture (no big off-device distiller +
   small on-device narrator). *(User decision, S27.)* → rules out the "precompute menus with a big
   model and cache" idea entirely. If a bigger model is ever wanted, the **whole pipeline** moves
   to it (the documented model fork — Path 1′ / A2), not just the distiller.
2. **Menu stays organic + uncached per play.** The activity list is re-distilled live every play
   with a fresh seed; not cached. This gives per-play activity variance **and** zero-setup new
   anchors (a new label resolves + fetches live on first use). *(User decision, S27.)* The
   menu-quality lift must live **inside** this live round — no precomputed/bundled lists.
   - The existing `WikivoyageCache` caches **only the raw article text** (7-day TTL), which is
     variance-neutral (the distiller re-rolls over it) and doesn't block new anchors. **Keep it**
     (resilience, fewer API hits) unless the user wants literal zero-cache — a one-line flip.
3. **AI-driven choices; code does structure only** ([[feedback-ai-driven-choices]]). The model
   makes every *semantic* call (what's distinctive, what's junk, what's redundant). Our code only
   *retrieves / parses / allocates / caps lines*. → redundancy-avoidance and junk-dropping are
   expressed as **distiller-prompt conditions** + **input-side section weights**, NEVER a code
   category-cap, keep-list, or content filter. (A per-category output cap would require the code to
   classify items = a content judgment = forbidden.)
4. **Keep names** ([[feedback-answer-leak-definition]]) — a named railway/market/dish/building is
   the clue, not a leak. Already in the distiller prompt; preserve.
5. **Conditions, not example lists** (#16) — any new directive is a property/condition, not an
   enumeration of values (else it crystallises as fixed vocabulary).

## Spike (2026-06-26) — general findings (NOT place-specific tuning)

A read-only spike over a handful of live Wikivoyage articles. The point is the **general
mechanism**, not any one anchor — the goal is a menu round that works for *any* place
([[feedback-ai-driven-choices]]; no place→article maps, no per-place handling).

1. **Menu diversity is governed first by WHICH article we resolve to.** Region / aggregate
   articles carry a **category-aggregation bias**: they list one-of-each-kind across all their
   sub-places, so one category can dominate (a resolved region article's primary section was
   ~half railways). The *place-level* article for the same anchor was diverse and grounded (castle
   / museum / a hike / local cafés). General property: **region articles aggregate by category;
   place articles are specific but thinner.** → the single highest-leverage lever is resolving to
   the **most specific destination article**, using Wikivoyage's own article-type/status templates
   as the structural signal (source metadata, AI-driven-safe — not a place map).
2. **There is a genuine richness floor, also general.** A real small-town article had only ~5
   See + 1 Do after Sleep is dropped and Eat/Drink capped. No distiller prompt manufactures
   variety from a thin source. For thin articles, variety must come from *telling* (form rotation)
   or *widening material* (district/neighbour slice) — **never ask the distiller to fix article
   thinness.**
3. **Structured typed listings are cleanly parseable and better — generally.** A multi-line
   `{{listing}}`-template parser pulled clean `name`+`type`+`section` across region / town / coast
   alike; types are explicit (→ structural type-balance + count-cap) and far less junk than prose
   flattening. **Decision (#2 resolved): adopt structured listings.** Cost = the multi-line
   template parse (depth-track `{{`/`}}`; handle `[[wikilink]]` names + nested templates), shown
   tractable in the spike.

## Design philosophy — match output to material (flexibility over targets)

The opener writes about **what Pip can actually do in this place.** A well-structured day of
*natural* length:
- **Length and pick-count are OUTPUTS of the material, never inputs.** Never pad or invent to hit a
  word/pick target — that is exactly the ④/long-form failure (constrained-RAG #2: output demand >
  grounded material → fall back to the parametric prior and confabulate). The S26 long-form run
  proved a raised word target just buys invention or self-capped padding.
- **Long is preferred when the material supports it** (a real, full day); **short is fine and
  realistic when the place is quiet.** A thin place → an honest short day; a rich place → a fuller,
  longer day. The writer adapts.
- **Accept the richness floor.** Some places genuinely have few attractions (the spike's
  single-headline case). We don't manufacture activities. Per-day *variety* for thin places comes
  from the **telling** (form rotation, the kept S27 lever), not from the menu round.

This reframes every length/count lever below from "force more" to "surface what's there, write it
at its honest length."

## The levers (all inside the live, same-model distiller round)

### 0. Resolve to the most SPECIFIC destination article (highest leverage; general)
`searchArticleTitle(label)` takes the top search hit, which for some labels returns a **region /
aggregate** article — and those carry a category-aggregation bias (one-of-each-kind across many
sub-places → one kind can dominate). Prefer the most specific destination article so the menu
reflects *one place's actual day*, using Wikivoyage's structural article-type/status template
(bottom-level city/town/park vs region) as the signal to down-rank aggregate hits. General +
source-metadata-driven (no place map). A more specific article also tends to carry **more genuine
do-able material** → enables the fuller real day the philosophy prefers. Validate across the
**whole anchor set**.

### A. Fetch STRUCTURED typed listings, not the prose extract (#2 — adopted)
Replace `prop=extracts` (flattened prose) with the typed `{{listing}}`/`{{see}}`/`{{do}}`/`{{eat}}`
templates (name + type + description). Enables **structural type-balance + count-based Eat/Drink
cap** (type is source metadata, same basis as today's section weighting — allowed under
[[feedback-ai-driven-choices]]) and hands the distiller a clean typed candidate list ("render the
distinctive ones") instead of mining names from uneven prose (where the junk class leaks in).
Multi-line template parse required (spike-validated). Keep names ([[feedback-answer-leak-definition]]).

### B. Distiller prompt rework (`WIKI_DISTILL_SYS` + `buildWikiDistillUserMessage`)
As **conditions** (#16), all general:
- **Spread across kinds.** "Cover a range of *different kinds* of things — don't return many
  near-duplicates of one kind." (Breaks single-category domination without a code category-cap.)
- **Prefer the distinctive; don't over-drop.** Favour what *points at this specific place* over
  generic/chain/ticket/product items — but keep what's genuinely there rather than aggressively
  trimming to nothing (a thin place should still yield its real handful). Condition-shaped, no
  example list.
- **Return what's there, not a fixed count.** "Give up to N things" (a ceiling), not "give N" — a
  quiet place legitimately returns fewer (the flexibility philosophy).
- Keep: keep-the-names, favour See/Do over Eat/Drink, no opening-hours/prices/addresses, don't
  announce the town/country. (Note the tension: *spread* can pull more food to diversify — keep the
  favour-See/Do directive alongside it so they balance.)

### C. Type balance + Eat/Drink cap on the typed list (structural; supersedes prose char-weighting)
With structured listings (A), balance is done **structurally on the typed candidate list** — ensure
non-dominant types are represented and cap Eat/Drink **by item count** (source-metadata, allowed).
This largely replaces the prose-era `buildWeightedSlice` char-weighting; keep the section/type
concept, drop the char-budget mechanics where the typed list makes them redundant. Tune from the
re-run, not by guess (#23). Keep the surviving `splitSections`/`categoryFor` tests meaningful or
retire+replace them with typed-listing parse tests.

### D. `maxMenuLines` is a CEILING, not a target — raise to ~12–14
Surface up to the cap; do not pad to it. A richer ceiling means rich places can offer a fuller real
day (philosophy); thin places still return their honest few.
- **Context-budget check (hard limit):** the `.litertlm` build caps **total** tokens (input +
  output) at **4096**, not 32k. Budget: input candidate list ≤ ~2.2k tok, output ≤ ~600, system ≤
  ~250 → ~3k, safe. Verify the distiller returns cleanly at the higher ceiling on E2B (S14a hit
  silent `INVALID_ARGUMENT` fallbacks when the feed was too big).

### E. Planner + writer: pick + write to the material, flexibly
- **Planner picks what honestly fits a day from what's there — a flexible count, not a fixed 6–8.**
  Rich menu → more picks → fuller day; thin menu → fewer picks → honest short day. (`PLANNER_PICK_
  HINT_MORE` exists but should be phrased as a soft "what fits a day", not a hard count.) Also
  measure **planner pick-variance across plays** — the planner is the second gate; for famous
  anchors it can converge on the same must-sees even with a rich menu.
- **Writer writes the natural-length day from the picks** — no hard word target (or only a wide,
  soft band). Length follows the picks. Reserve (menu − picked) still feeds the clue cells —
  a richer menu = more clue material downstream, free.

## Out of scope (explicitly)
- No second model / no off-device distiller (constraint 1).
- No menu caching / no bundled or precomputed activity lists (constraint 2).
- No code content-filter, keep-list, category-cap, or place→fact map (constraint 3); no place-
  specific tuning of any kind (principle 0).
- No forced length/pick targets / no padding to hit a number (design philosophy).
- Not the model fork itself (E2B vs bigger on-device vs hosted) — this rework is **model-agnostic**
  and portable; it improves menus on whatever single model the pipeline runs.
- Not the deferred district/neighbour-article *widening* lever — the floor is accepted for now;
  widening is the future option if a thin place ever needs a longer day than its article supports.
- Not the S27 form-set guesser-eval (gated, explicit-only) — separate, composes downstream.

## Measurement (the arbiter)
1. **Isolate the menu's contribution first:** a **fixed-form (CHRONO-only) old-menu vs new-menu**
   run — otherwise form-rotation's shape-variety confounds the menu-driven variety. (#23.)
2. Then the full opener A/B (① baseline / ② form-rotation) on the improved menus, 8 anchors ×
   repeats, emulator, user drives ([[feedback-harness-driving]]).
3. **Menu read** ([[feedback-judge-content-not-shape]]) — does single-category domination drop?
   junk gone? coverage broader? **and does length now track material** (rich place → longer day,
   thin place → honest short day, no padding/invention)?
4. **Variety** — per-anchor overlap (same calc as the S26 doc), holding form constant for the
   isolated run.
5. **Gated guesser-eval** ([[feedback-guesser-eval-explicit]]) — explicit go only; final arbiter of
   whether the improved menus help the median guesser's ladder-climb.

## Files + tests
- `androidApp/.../harness/WikivoyageFetcher.kt` — article resolution (0), structured-listing fetch
  + parse (A), distiller prompt (B), type-balance/cap (C), `maxMenuLines` ceiling (D).
- `androidApp/.../harness/Prompts.kt` — planner pick phrasing → "what fits a day" (E); writer
  length → soft/none (E).
- `androidApp/.../harness/WikivoyageActivity`/`HarnessActivity` wiring — only if a new param is
  threaded.
- `androidApp/src/test/.../WikivoyageFetcherTest.kt` — the prose `splitSections`/`buildWeightedSlice`
  tests will change with the structured-listing rewrite (C); replace with typed-listing parse +
  type-balance/cap tests; keep `parseLines`-equivalent green.

## Risks / open questions
- **Spread-across-kinds may not bite at E2B.** If the one on-device model can't curate a balanced
  menu even from a clean typed list, that's itself a **breakpoint-map data point** (the menu round
  hits an E2B capability floor, like the narrative) → strengthens the documented bigger-on-device /
  hosted model fork. Measure before concluding (#23). Note: levers 0 + A + C attack the problem
  *structurally* (right article, typed balance, count-cap), so much of the fix doesn't depend on
  E2B's curation at all — the prompt (B) is the only model-dependent part.
- **Context cap at the higher ceiling** — verify no silent `INVALID_ARGUMENT` fallback (D).
- **Per-play variance** — article is ~static; variance comes from distiller seed + planner picks +
  the telling (forms). For thin places, telling-variety is the accepted source.

## Sequence (for the implementation session)
1. 0 + A first (article resolution + structured fetch) — the structural backbone; then C
   (type-balance/cap on the typed list), B (prompt), D (ceiling). Tests updated alongside.
2. Isolated CHRONO-only old-vs-new menu run (user drives) → menu read + isolated variety.
3. Full opener A/B on improved menus; decide planner/writer flex phrasing (E) from the run.
4. (Explicit-only) guesser-eval over the improved menus + the S27 form subset.
5. Write up; update `data-enrichment-direction.md` (the menu-is-the-gate finding + article-
   specificity + flexibility) + `wend-devlog.md`.

## Carried-forward from S27 (don't re-derive)
- Form set re-cut is **done in code** (parked): dropped LIST; kept CHRONO/NOTEBOOK/SNAPSHOTS; added
  REVERSE_CHRONO + THROUGH_THREAD as candidates in `OPENER_FORM_SHAPES`/`OPENER_ROTATION_FORMS`
  (compiles clean). Still need an on-device obedience check + gated guesser-eval to cut — composes
  with this menu rework in the same A/B. Form rotation is the **variety source for thin places**.
- ④ confirmed: raising the word target without material just buys invention / self-capped padding —
  which is *why* the philosophy is "write to material, flexible length," not "force longer."
