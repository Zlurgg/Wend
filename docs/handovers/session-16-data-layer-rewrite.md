# Session 16 Handover — Data-layer rewrite: Wikivoyage-primary, place-unit (+ place-name policy)

> **A parallel post-14b thread** ([`post-14b-roadmap`](post-14b-roadmap.md)). The largest. **Reframed 2026-06-19**, then **absorbed former thread C** (answer-leak) because they are two halves of one *place-name policy*. Single architectural move: **drop Overpass, make Wikivoyage the primary data source, shift the unit of a day from a *coordinate* to a *place*.** The reliability problem dissolves (no Overpass → no 504s); richness becomes the whole session.

## The core move

Today a "day" is a **jittered coordinate**: jitter a point in an anchor radius, query Overpass for nearby OSM features, build a ~10-line menu of amenity tags. Wikivoyage was bolted on as a *decorator over the Overpass fetch* (fires only on a successful Overpass call; silently falls back to OSM-only on a 504).

The rewrite makes a "day" a **place**: pick an anchor (which already has a name and a Wikivoyage article), pull the article's curated *things to do here*, build the menu from those. For a **guess-the-place** game, place-unit is the honest grain, and a guidebook's See/Do/Eat listings are inherently more guessable than OSM amenity tags ("the slate caverns + the mountain railway + a famous trout dish" beats "a café, a car park, a bus stop").

This collapses the old two problems into one: reliability (Overpass 504s) is **gone**; the "Edinburgh = 10 pubs" bland-menu problem is **gone**; what remains is the real question — **are named guidebook activities enough to make a place guessable *and* varied at the A1 tier?**

## Coverage audit — DONE (2026-06-19), Wikivoyage-only is viable

Ran the live `en.wikivoyage.org` MediaWiki API (geosearch by coord + label-search) against all 8 game anchors and 14 diverse global anchors. **Every anchor resolved, all with See/Do/Eat listings.**

| Set | Result |
|---|---|
| **UK game anchors (8)** | 8/8 resolve. 7 by coordinate; **Cambridge resolves by label-search only** (no geo-tagged article at coord). Sizes 7 KB (Llanberis) → 190 KB (York). All have See/Do/Eat/Drink/Buy. |
| **Global (14, incl. remote)** | 14/14 resolve — *including* Ittoqqortoormiit (Greenland, 2 KB) and Mestia/Svaneti. Big cities resolve to districts via geo (Cairo/Downtown, Mexico City/Centro, Venice/San Marco). |

**Two resolution rules the audit forces:**
1. **Label-search is primary; geo-search is a district-refiner.** Geo-search *drifts on natural features* — Mt Fuji → "Fujiyoshida" (a town 5 km off), Hallstatt → "Salzkammergut" (parent region) — and *misses entirely* on Cambridge. The curated anchor *label* corrects all three. Use the label as the primary resolver; accept the geo result only when it agrees or adds district granularity for a city. (S14a had geo primary + label fallback — flip that.)
2. **Slice to the listing sections — big articles blow the 4096-token cap.** London 313 KB, York 190 KB, Bristol 144 KB are far over a ~2.5k-token slice. Parse and feed only See / Do / Eat / Drink (+ optionally Understand); never the whole article. Thin ones (Llanberis 7 KB, Fuji 4 KB) fit whole.

→ **Verify-item #2 (coverage) is closed: no thin-anchor fallback source needed for the curated list.** The remaining open verify-item is #1 (per-day variety).

## Distiller reframe — keep the names, weight See/Do over Eat/Drink

Two changes to S14a's distiller brief, both raising clue quality:

1. **Keep the names (the highest-leverage change).** S14a stripped place-names to "described particulars" ("a narrow-gauge railway", "the smell of slate dust") *to avoid leaks* — which kills the clue ("a narrow-gauge railway" is everywhere; "the **Snowdon** Mountain Railway" triangulates). The **place-name policy** below removes the reason to strip: a name *inside a real feature name* is a clue, not a leak. → Flip the brief from "described sensory particulars, names removed" to **"the named, specific things a guidebook lists as *what you do here*"** — keep the names, because the names are the clues.

2. **Weight the menu toward See/Do, cap Eat/Drink.** The model gravitates to eat/drink (the S14a "end-on-a-drink every time" stock beat), so a balanced menu still comes out food-heavy. Counter it at the *input*: pull more lines from **See/Do**, cap **Eat/Drink** at one or two. This is **section-level weighting (structural), not content filtering** — our code chooses *how many lines from which section*; the model still picks *which* items are distinctive. Stays inside `feedback-ai-driven-choices`; same counter-bias as `feedback-postcard-action-first` applied to see/do over eat/drink.

AI-driven still: our code fetches the article, parses its listing-section structure, and weights by section; the model renders the distinctive items as clean menu lines. Less invention than S14a's evocative-description brief — closer to "parse the guidebook into a weighted activity menu."

## Place-name policy (folds in former thread C — the leak half)

There is exactly **one** kind of leak: **bare locational naming** — Pip *stating where he is* ("today I'm in Snowdonia", "arrived in York"). Everything else that *contains* a place-name is a **clue, and is wanted**: a name inside a real feature / street / venue / dish / building name ("walked down **York** Road", "the **Snowdon** Mountain Railway", "the stones of **San Marco**"). Forbidding name-in-feature collapses clues to generic mush. Judge leaks by whether Pip makes a *locational statement*, not by whether a string contains the name. Memory: [[feedback-answer-leak-definition]]. (Sharpens principle #15; the *opposite* of hosted-scale #21 — at A1 we accept compound forms as clues.)

This policy has **two enforcement points, decided together**:
- **Distiller (data side):** *keep* named features — they are the clues (above).
- **Writer (`GUESS_OPENER`):** Pip must not *state his location*. The directive already exists ("Do not name the city or country"); the only possible tweak is a light-touch clarification distinguishing "don't state where you are" from "real street / venue / dish names are fine." **Light touch only — one line at most, no lists, no menu filtering, no post-processing/redaction.** Trust the model; bare-naming slips are the ceiling (honest-failure, S10.5).

**Small confirmation task (was thread C's diagnostic):** the V2b run logged "5–7/16 leaks" but that count over-counts name-in-feature *clues* as leaks. Before touching `GUESS_OPENER`, hand-classify the V2b batch (`docs/test-results/session-14b-v2b-purpose-plainvoice-opener-two-stage.json`) as LEAK (bare naming) vs CLUE (name-in-feature) and report the true bare-naming rate. The user's read: it's probably near zero — confirm before adding any prompt line (#23: no commit on N=1).

## Pipeline after the rewrite

```
pick anchor (has name + wiki article)
  → resolve article: label-search primary, geo-search district-refiner
  → fetch + slice to See/Do/Eat/Drink sections (~2.5k-token budget)
  → distiller: weight See/Do > Eat/Drink → named activity menu lines (names kept)
  → planner: pick 3–5 activities
  → writer: narrate picked activities; must not state location
  → clue cells: reserve = menu − picked
```

**Collapse opportunity:** with Wikivoyage the only source, distiller and planner are adjacent runs over the same data — consider whether one run ("parse + pick 3–5 distinctive activities") replaces two. Measure whether the separate planner still earns its place; don't force it.

**Dropped with Overpass:** the jitter mechanic, the Nominatim reverse-geocode (the anchor carries its name), the OSM `buildMenu` path. **Kept:** the two-stage opener + lens-gate + multi-candidate clue framework (model-handling structure, orthogonal to the data source).

## The one thing left to verify — per-day variety (do NOT assume)

Jitter *was* the "Bristol harbour vs Clifton vs outskirts" variety mechanism. Without it, every Bristol day draws from one article. **The variety now comes from the *fresh model pass* — the distiller rendering a different selection + the planner picking a different 3–5 of ~N activities each time + sampler + the V5 form-rotation (thread B) — not from re-fetching** (the article is ~static per play). For a daily app you revisit a given anchor rarely, so this is *probably* enough — but **prove it, don't assume.** Measure repeat-visit distinctiveness via the S13b game-session recorder.

**Future lever (NOT this session) — district-slice as a *data* variety axis.** If model-pass variety proves insufficient, reintroduce something like the old jitter at the *data* level: pull a different district / nearby Wikivoyage sub-article within the anchor's region per play (London → Soho one day, Greenwich another), or a different section subset. This makes the *data* vary day-to-day on top of the model pass. Deferred — only build it if the verify-item above shows the model pass alone is too samey.

## Hard constraints

- **`.litertlm` context cap = 4096 tokens** — feed a ~2.5k-token slice of the listing sections, never the whole guidebook (16k chars threw `INVALID_ARGUMENT` → silent fallback). A1-tier limit; eases on A2/B.
- **AI-driven only** — no regex distiller, no keep-list, no place→fact map. Code retrieves + parses structure (incl. the section weighting); the model makes every semantic choice (`feedback-ai-driven-choices`).
- Wikivoyage API is **zero-auth public MediaWiki** (`en.wikivoyage.org/w/api.php`) — no key for the spike.

## Decisions needed before coding

1. **Fetch timing — DECIDED: runtime.** Fetch the article at game-start, not bundled at build time. Reasoning: (a) the anchor *list* grows via app version bumps (curated labels + coords — tiny), but the article *content* is fetched fresh, so data isn't frozen into releases; (b) **the per-day variety does not come from re-fetching** — the London article is ~static (edits land weekly, not per play), so each fetch returns ~the same bytes; the variety comes from the **fresh distiller + planner pass** over that article, which is free either way. (c) Wikivoyage's API is robust (audit: 60+ calls, zero failures — not the Overpass problem). **A TTL cache is allowed and is *not* a "fixed database"** — because variety lives in the model pass, caching the raw article (refetch when stale, fall back to last-good offline) costs zero variety while buying offline-resilience + fewer API calls. Build the runtime fetch first; the cache is a thin resilience layer on top.
2. **One model run or two** (collapsed distiller+planner vs separate) — measure, don't pre-decide.
3. **See/Do : Eat/Drink ratio** — start ~3:1, tune from game records.
4. **Attribution surface** — Wikivoyage CC-BY-SA; credit on the About page.

## Explicitly NOT in scope

- **Country-scope** (deferred — [`session-14-country-scope`](session-14-country-scope.md)); the bundled country-facts asset belongs there.
- **iOS.**
- The opener armature / V5 form-rotation — thread B.
- **District-slice data-variety axis** (the future-jitter lever above) — deferred; build only if per-day model-pass variety proves too samey.
- Re-adding Overpass "just in case" — only if per-day variety proves insufficient.

## Read-first

- [`session-14a-path-c-enrichment-spike`](../dev-logs/sessions/session-14a-path-c-enrichment-spike.md) — the `WikivoyageEnrichment.kt` baseline this reframes (decorator → primary).
- [`data-enrichment-direction`](../notes/data-enrichment-direction.md) — Path C framing, model-tier landscape, why this stays A1 for the investigation.
- [`location-data-api-options`](../notes/location-data-api-options.md) — Wikivoyage API specifics + the option matrix if a fallback is ever needed.
- [[feedback-answer-leak-definition]] · [[feedback-ai-driven-choices]] · [[feedback-postcard-action-first]].
- `WikivoyageEnrichment.kt` (reframe to primary), `OverpassClient.kt` (`UkAnchors.seed` + the Overpass path being dropped), `Prompts.kt` (`GUESS_OPENER` + `buildOpenerWriteUserMessage`), `WendApplication` (fetcher wiring), `GameSession` (consumes `MenuFetchSource`), the S13b game-session recorder (the measurement instrument).
- Methodology principles #2 (constrained RAG — Wikivoyage satisfies it, arguably better), #9 (design for what the user extracts), #15/#16 (leak definition; conditions not examples), #23 (no commit on N=1).
