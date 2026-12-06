# Build plan — random Wikivoyage location for the game (curate a filter, not a list)

> **Build-ready plan, written S45 (2026-07-07) for a fresh implementation session.** Promotes the S39
> parked note [`random-anchor-selection`](random-anchor-selection.md) (the design rationale — read it
> for the *why*, it isn't relitigated here) into an executable build. **This is step 1 of the graded-
> guess-ladder roadmap (C):** the ladder is barely worth building on the curated 14-anchor corpus (S18
> measured the country rung *saturated* there — both guesser tiers 24/24), so Pip must be able to go
> *anywhere* first. Random worldwide selection is what makes "which country?" a real question **and**
> hands the ladder its ground-truth (country/region) from each pulled article's own metadata — no
> hand-annotation. Prove random selection works on-device, then plan + build the ladder on top.

> **OUTCOME — BUILT + PLAYTESTED (S46, 2026-07-08); the roadmap tail is now RECONCILED.** The switch
> shipped as planned (pool = 1,107 Guide/Star place-type titles — cities/districts/parks/rural areas;
> itineraries + dive-guides dropped after a material check; `classifyForRandom` listings floor;
> `GameSession.pickAnchor` only; bench untouched; all 7 playtest pulls accepted first-try). **The
> playtest drove the project pivot:** random pulls resolve rich + varied but are **hard under binary
> naming** (predicted, not a bug) — and reading the games showed the *story opener buries the locating
> signal* and we *withhold the country/language the model needs to be distinctive*. Converged with the
> parallel [`wend-product-vision`](wend-product-vision.md) session:
> - **The graded ladder (the "then plan+build the ladder" below) is DOWNGRADED, not built next.** The
>   product's guess mechanic becomes a **map pin + Haversine distance** → distance IS the continuous
>   closeness, so the ladder collapses into at most a distance-derived **scoring overlay**; the
>   **model-as-referee probe is off the critical path**. The ground-truth it wanted is **Wikidata
>   P17/P37, not `prop=categories`** (the S45 "Ground-truth note" below is superseded — Wikivoyage
>   carries only a region category + single-level `{{IsPartOf}}`).
> - **Next actual build = the content pivot:** [`itinerary-opener-spike`](itinerary-opener-spike.md)
>   (voiced-stops itinerary + data-fired country/language via Wikidata + a postcard image), a *bench
>   spike* seeding the **clean, separate product build** (Track B — do not refactor the bench).
>
> *Everything below is the as-built S46 plan; the forward-looking "ladder / step 3 / `prop=categories`"
> references are superseded by the two bullets above.*

## What this does

Replace the curated-anchor pick in the **game** path — currently `MultiCountryAnchors.corpus.random()`
in `GameSession.pickAnchor()` — with a **random pick from Wikivoyage**, filtered for article *type* and
*quality* so every pull is a rich, specific, guessable place. The **harness/bench keeps the curated
corpus** (A/B needs fixed places). Everything downstream of anchor selection (distiller → appetite×form
opener → 4-lens clues → guess → reveal) is unchanged; only *where the day comes from* changes.

## Settled design (from S39 — do not relitigate)

- **Curate a filter, not a list.** No hand-maintained place list; the world is the pool. The filter
  reads Wikivoyage's own status + category metadata ([[feedback-ai-driven-choices]],
  [[feedback-dont-curate-anchors]]) — no place-name maps, no hardcoded keep-lists.
- **Two filters are needed** (the raw random feed is ~20% wrong-*type* and mostly thin stubs):
  - **Quality filter** — pick randomly from Wikivoyage's status maintenance categories (**Guide** +
    **Star** articles — the few-thousand richest), *then* type-filter. Guarantees rich + specific,
    truly random, zero place-curation.
  - **Type filter** — accept place-level destinations only: **cities / districts / parks / rural
    areas**. Reject aggregate regions/countries/continents, phrasebooks, disambiguation, topics, and
    the activity types (next bullet). Enforced **at the category level** — the pool is pulled from the
    accept-type maintenance categories directly (S46, step 0), so nothing wrong-type ever enters.
- **Activity/itinerary/dive articles are DROPPED (revised S46 — supersedes S39's "differentiator"
  framing).** The core loop is verbal Geoguessr: Pip is dropped on a spot, the base bar is *get the
  country*. A material check (step 0) settled it: **itineraries are prose routes with 0 structured
  listings** (nothing for the distiller to lift → S30 confabulation trap), and **dive guides are
  offshore with no land/clue sections** (no "which country am I standing in", and their see-only
  dive-site listings would fool a naive listings floor → exclude by category, not by floor). The pool
  is land places you could stand in and reason a country from.
- **Keep the curated list for the bench.** `UkAnchors.seed` / `MultiCountryAnchors.corpus` stay as the
  fixed harness anchor set; random is for the **game** only. Two needs, not in conflict.

## Hard constraints (carried from the investigation)

1. **One model, all prompts** — the distiller/planner/writer/clues stay on the single game engine. The
   random resolver is *retrieval*, not a model call. No mixed-model.
2. **No place-name curation / no content databases** — the resolver reads Wikivoyage's category +
   status metadata only; every accept/reject is a structural rule over source metadata.
3. **Bench unchanged** — do not touch the harness runners or their curated corpus. Only `GameSession`
   (the game path) switches to random.
4. **Match output to material** (#2) — the quality filter *is* the guarantee that the material is rich
   enough; never pad a thin place. A place that slips through thin is a re-roll, not a padded day.

## Build status — BUILT S46 (awaiting on-device verification)

Steps 0–4 are implemented; the remaining work is the on-device play-test (Verification, below — user
drives). What landed:
- **`WikivoyageClient.categoryMembers()`** — paged `list=categorymembers` (formatversion=2, `cmcontinue`).
- **`Anchor.resolvedTitle`** (default null) + **`resolveArticle` short-circuit** — a random pull's
  exact validated title skips the fuzzy `list=search` (improvement: no wasted call, no risk of
  re-resolving a different article; also removes the double-search across opener + clue-enrichment).
- **`AnchorPicker`** interface + **`CuratedAnchorPicker`** (default/fallback) + **`RandomWikivoyageAnchorPicker`**
  (`AnchorPicker.kt`): lazy mutex-guarded pool build from `PLACE_CATEGORIES` (the 8 place-type
  categories), 30-day pool cache, random pick → wikitext via the shared article cache → `classifyForRandom`
  floor (aggregate reject + `MIN_LISTINGS=4`) → bounded re-roll (≤5) → curated fallback; `parseGeo`
  reads `{{geo|lat|long}}` (cosmetic recorder coord, verified against real articles).
- **`GameSession`** — `pickAnchor` dropped; injected `AnchorPicker` (default curated → tests unchanged);
  `startNewGame` restructured so the now-suspend pick runs inside the launch, record still built before
  the opener, curated fallback so it never throws.
- **`WendApplication`** — pool cache (30-day) + `RandomWikivoyageAnchorPicker` wired into `GameSession`;
  pool pre-warmed in the background at app start (parallel with model load) so the first game skips the fetch.
- **Tests** — `AnchorPickerTest` (classifier accept/aggregate/floor, `parseGeo`, curated exclude/single,
  and a guard that `PLACE_CATEGORIES` is the 4 place types × {Guide,Star} with no itineraries/dive).
  Full suite + `assembleDebug` green.

## The build (sequenced)

### 0. Probe the maintenance categories (do first, cheap) — **DONE (S46)**
Confirmed the exact en.wikivoyage status-category titles + member counts, and — the win — **the status
categories ARE type-split**, so step 1 pulls the pool from the accept-type categories directly and the
step-2 classifier's *type* job becomes nearly free (its real job is the listings-floor quality check).

**Top-level counts:** `Category:Star articles` 80 · `Category:Guide articles` 1,457 (Usable 11,995 /
Outline 18,173 — the thin tier, correctly excluded).

**Accept-type pool — LOCKED to four place types (pull these directly; ~1,100 titles):**

| type | Guide | Star | verdict |
|---|---|---|---|
| cities | 718 | 27 | ✅ place |
| districts | 204 | 28 | ✅ place (city slice — country-guessable; rich listings, see material check) |
| parks | 95 | 6 | ✅ place (land, single-country; light on eateries — fine, clue-gate skips) |
| rural areas | 28 | 1 | ✅ place (`Category:Guide rural areas` / `Star rural areas` — note the space; the empty `ruralareas` variant is a dead alias, ignore) |
| **itineraries** | 66 | 5 | ❌ **dropped (S46 material check)** — guessable by title but **prose routes with 0 structured listings** → no material to lift → S30 confabulation trap |
| **dive guides** | 95 | 7 | ❌ **dropped** — offshore (no "which country am I standing in"); listings are underwater dive sites with **no Get-around/Eat/land sections** |

**The material check that settled the activity types (S46).** The core loop is verbal Geoguessr — Pip is
dropped on a spot, the model writes from *that spot*, the base bar is "get the country" — so the pool
must be **land places you could stand in and reason a country from, with liftable material**. Fetched
the wikitext of sampled candidates and counted structured listings + clue sections:
- **districts/parks/rural areas = rich + playable** — SF/Haight (see 18 / eat 15 / drink 16, Get-around
  + Eat sections), London/Leicester Square (do 14 / eat 13), Kakadu (see 14), Havelock Island (do 10 /
  eat 7). As strong as cities.
- **itineraries = empty** — all four sampled (*A seaside stroll in Helsinki*, *Dalton Highway*, *Mount
  Kosciuszko summit trails*, *Ruta de los Conventos*) had **0 `{{see}}/{{do}}/{{eat}}` listings** (prose
  routes). The title looks guessable; the *article* gives the model nothing grounded.
- **dive guides = unplayable** — *Diving in South Africa* has **see=22 but no land sections**, so a naive
  "≥N listings" floor would *wrongly accept* it. This is the reason activity types are excluded **at the
  category level** (don't pull them into the pool), not left to the listings floor.

**Exclude entirely (don't even fetch):** itineraries + dive guides (above), countries (6/1), regions
(46/1), continents, phrasebooks (45/2), **topics (135/2 — pure-reference: "Altitude sickness", "American
cuisine")**, airports, events, stations, and the Star workflow cats (`Star potential`, `Star article
nominations` — filtered out anyway by `cmnamespace=0`).

**Step-1 pool fetch =** the **4 place-type categories × {Guide, Star}** via
`list=categorymembers&cmnamespace=0&cmlimit=500` (cities needs 2 pages, the rest 1 each ≈ ~10 one-time
requests), cached long-TTL. Cheaper than paging the flat 1,457-member `Guide articles` + type-filtering.

### 1. Random-article resolver (the new retrieval path)
Add to `WikivoyageFetcher` / `WikivoyageClient` (the harness data layer the game already uses via
`WikivoyagePrimaryFetcher`):

- **Build the pool once, cache it.** Fetch the member titles of the **4 place-type categories ×
  {Guide, Star}** confirmed in step 0 — `Category:{Guide,Star} cities`, `… districts`, `… parks`,
  `… rural areas` — via `action=query&list=categorymembers&cmtitle=Category:Guide cities&cmnamespace=0&cmlimit=500`,
  following `cmcontinue` where needed (cities pages twice; the rest fit one call ≈ ~10 requests total).
  Union the 8 title lists into the pool (~1,100 titles). Cache the pool with a long TTL (mirror the
  existing `WikivoyageCache` article-text caching — the pool changes slowly). This is the elegant
  version: **truly random, guaranteed-rich, type-clean at source, zero place-curation.**
  - *First-game latency:* the pool fetch is one-time and cached, but the *first-ever* game pays the
    ~10 requests. Fetch the pool lazily on first random pick; note a pre-warm option (kick it off at
    app start / behind the menu) if the first-game wait reads badly.
  - *Simpler fallback if the member list proves unwieldy:* `list=random&rnnamespace=0` + re-roll on
    type/quality reject. Rejected in S39 as wasteful (many stub fetches) — keep only as a backstop.
- **Pick + validate with bounded re-roll.** Pick a random title from the cached pool → fetch its
  wikitext (the same `parse&prop=wikitext` call we already make) → run the type/quality classifier
  (step 2) → accept or re-roll. Cap re-rolls (~5); on exhaustion, fall back to a curated anchor
  (defensive — should be rare given the Guide/Star pool). **Log each reject + reason** (and the final
  accepted title) to the game recorder so the read can confirm the filter fires and doesn't over-reject.
- **Return the accepted article's title + wikitext together** so the downstream distiller consumes the
  already-fetched wikitext instead of re-searching + re-fetching (the game normally does a `list=search`
  label→title step; a random pull already *has* the exact title, so skip it). Small refactor: let the
  distill path accept pre-fetched wikitext. (Deferrable — without it we just fetch the wikitext twice;
  wasteful, not fatal.)

### 2. Structured-listings quality floor (within-pool gate)
With the pool already type-restricted at the category level (step 0/1), the classifier's **type** job
is nearly done — the remaining job is a **within-pool quality gate**: run the existing `parseListings()`
and require ≥ N usable `{{see}}/{{do}}/{{eat}}/{{listing}}` entries (tune N on the test run; start ~4).
This catches the rare listing-light Guide place article and *is* the step-3 clue-playability guarantee.
- **Do NOT lean on the floor for type** — the S46 material check showed a dive parent (*Diving in South
  Africa*) has 22 see-listings but no land/clue sections, so a see-count floor would *wrongly accept* an
  unplayable article. Type is handled by the category-level pool selection; the floor is quality only.
- `articleSpecificity` (S28, `WikivoyageFetcher.kt:~127`, reads `{{guidecity}}`/`{{outlinepark}}`) can
  stay as a cheap belt-and-braces reject for any aggregate that somehow slips in, but the pool is the
  primary type gate. Prose-only articles (S30, [[project-transit-confabulates-e2b]]) can't enter the
  pool anyway — the activity types that produce them are excluded up front.

### 3. Wire into the game (game path only — the swap is anchor *selection*)
- The change lives in **`GameSession.pickAnchor()`** — *which place to visit* — **not** the injected
  menu fetcher (which fetches a given title). Replace `MultiCountryAnchors.corpus.random()` with a call
  to the random resolver (the resolver uses the shared `WikivoyageClient` for the pool + validation).
  The anti-repeat guard is trivially satisfied at world scale.
- **The harness is unaffected for free** — it never calls `pickAnchor`; it iterates the curated corpus
  directly. So no DI swap, no `WendApplication` menu-source change — the shared fetcher stays shared.
- **Coords:** confirm the game path no longer reads `anchor.lat/lng` (S16 dropped jitter — a "day" is a
  place resolved by *title*, not a coordinate). If nothing reads them, construct the game's location
  from the resolved **title** alone (title = label = article key); if something still does, derive
  coords from the article's `{{geo}}`/geosearch, or make them optional. Default assumption: **coords
  not needed on the game path** — verify during build.
- Everything else (`generateOpener` appetite×form, `startPrefetch` clues + enrichment, reveal) is
  unchanged — it already keys off the resolved article title.

### 4. Bench stays curated (verify, don't change)
Confirm the harness activities still resolve from `UkAnchors.seed` / `MultiCountryAnchors.corpus`.
No harness edits.

## Verification (on-device, user drives — [[feedback-harness-driving]])

Play ~15–20 games on the Wend_E2B emulator (user drives; I prep + read the recorder JSONs). Judge
([[feedback-judge-content-not-shape]], [[feedback-good-clue-not-no-defects]]):
1. **Every pull resolves to a rich, specific, guessable place** — no dead "no usable listings" games,
   no phrasebooks/disambig/aggregate-regions slipping through (the category-level pool should already
   preclude these). The logged reject reasons confirm the listings floor fires without over-rejecting
   thin-but-usable place articles.
2. **Openers read well** on the random places — the S29–S31 opener quality holds off the curated corpus
   (grounded, distinctive).
3. **A random pull still yields a PLAYABLE CLUE SET** — the load-bearing new check. The S37 lenses are
   section-dependent (TRANSIT ← "Get around", FORAGER ← Eat/Drink eateries, LINGUIST ← non-English),
   and even within the place-type pool some pulls lack Get-around or eateries (e.g. a nature **park** is
   light on eateries → FORAGER skips), so those lenses skip more. Confirm each game still surfaces ≥ a
   couple of usable clues (the clue-gate skips gracefully — [[project-clue-gate-principle]] — but verify
   the result isn't a near-clueless game). Note: worldwide random should make **LINGUIST fire more**
   (more non-English). *(Activity/itinerary/dive articles — which lacked most clue sections — are
   already excluded at the pool level, S46, so this risk is bounded to the sparser place articles.)*
4. **Variety is obviously up** — genuinely different countries/places each game (the whole point).
5. **Latency acceptable** — the pool fetch is one-time/cached; per-game adds only the accept/reject
   re-roll fetches (usually 0–1).

**Expected, NOT a bug — the game gets HARDER until the ladder lands.** This step puts random *obscure*
places on top of the *still-binary* `matchesGuess` (town-only win). A casual can't type "Grantsville,
Utah", so **win rate will crater** — exactly the obscure-place unwinnability the S39 note flags, and
exactly what the graded country→region→town ladder (step 3) exists to fix. Read low winnability here as
*the ladder is now necessary*, **not** as "random selection broke the game." The step-1 success
criterion is *resolves rich + guessable-in-principle + varied + playable clues*, **not** *casually
winnable*.

**Kill criterion:** if a large fraction of Guide/Star pulls still come up thin or wrong-type despite the
filter, or the re-roll loops persistently, or random pulls routinely produce near-clueless games, the
quality/type filter needs rethinking (restrict to Star, raise the listings floor, tighten the type
whitelist) — a finding, not a silent workaround.

## Ground-truth note (for the ladder, step 3 — not built here)
The Wikivoyage check (S45) confirmed the ladder's country/region ground-truth is **fetchable from the
same article, no hand-annotation**: add `prop=categories` to the article fetch and parse
`[[Category:Cities in France]]` / `[[Category:Cornwall]]` / `[[Category:England]]` with a deterministic
regex (categories are reliable; `{{IsPartOf}}` is single-level/sparse — don't use it; natural-park
articles are the one soft spot → intro-prose fallback). **Not built in this plan** — a ladder-step need
— but confirmed available and nearly free (one prop added to a call we already make), so the ladder
session isn't blocked on data.

## Out of scope (explicitly)
- **The graded guess ladder itself** (country→region→town grading, model-as-judge probe) — step 3, its
  own plan, built on this substrate.
- District-slice sub-place variety, frequency-weighted selection, the map-picker/true-hot-cold — all
  parked in [`android-showcase-poc`](android-showcase-poc.md), unaffected.
- Any harness/bench change; any second model; any place-name curation.

## Files + read-first
- `androidApp/.../harness/WikivoyageFetcher.kt` — `searchArticleTitles()`/`nearestArticleTitle()`/
  `parseWikitext()` (the fetch calls), `articleSpecificity()` (the type filter to extend),
  `parseListings()` (the listings floor), the distiller.
- `androidApp/.../harness/WikivoyageClient.kt` — add the `list=categorymembers` pool resolver.
- `androidApp/.../harness/WikivoyagePrimaryFetcher.kt` — the game's fetch entry point (title → distill).
- The `Anchor` data class + `MultiCountryAnchors`/`UkAnchors` (harness data layer, `OverpassClient.kt` /
  `Anchor.kt`) — the game switches off `MultiCountryAnchors.corpus`; the bench keeps it.
- `androidApp/.../game/GameSession.kt` — `pickAnchor()` (the swap), `startPrefetch`/`generateOpener`
  (unchanged; verify coords aren't read), the recorder (log rejects + chosen title).
- Design rationale: [`random-anchor-selection`](random-anchor-selection.md). Caching/cache TTL:
  existing `WikivoyageCache`. Principles: #2 (never demand more than the material supports), #23
  (measure before tuning the filter).

## Sequence in the C roadmap
1. **This plan → build the random-location switch** (fresh session; user drives the on-device test).
2. **Prove it works** (verification above) — rich, guessable-in-principle, varied random pulls with a
   playable clue set. Low casual win rate is expected (the ladder fixes it).
3. **Then → plan the graded ladder** (country→region→town) on the random substrate: ground-truth from
   `prop=categories`; the open question is **whether E2B can referee the guess** (grounded per-rung
   yes/no) — a probe-first breakpoint question, because the S42/S43/S44 judgement axis says the verdict
   may have to be deterministic code ([[e2b-voice-not-referee]]). Progressive-climb UX + ladder-as-
   closeness are already settled (S45).
