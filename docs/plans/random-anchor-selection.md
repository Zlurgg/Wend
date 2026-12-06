# Parked idea — random Wikivoyage anchor selection (curate a filter, not a list)

> **Promoted S45 (2026-07-07) → build-ready plan: [`random-wikivoyage-location`](random-wikivoyage-location.md).**
> This note is the design *rationale* (the *why*); the executable build lives there. It's roadmap-C
> step 1 — the prerequisite to the graded guess ladder.

> **Parked product idea, raised S39 (2026-07-01) while the style-lever spike ran. Not this spike; a
> product-shaped direction for the real app.** Replace the curated anchor list (`UkAnchors.seed` /
> `MultiCountryAnchors.corpus`) with a **truly random pick from Wikivoyage** for the *game* — the
> anti-curation principle ([[feedback-dont-curate-anchors]]) taken to its end: curate a *rule*, not a
> *place list*. Fits the conceit best of all (Pip really could go anywhere).

## Why it's attractive

- **Kills the curation burden.** No hand-maintained list; the whole world is the pool.
- **Variety problem largely dissolves** — the anti-repeat guard + the parked frequency-weighting become
  near-moot at world scale.
- **The conceit is strengthened** — "Pip really goes somewhere" is truest when it's *anywhere*.

## The catch — two filters are needed (grounded in a live sample)

30 random main-namespace Wikivoyage titles (sampled S39): Richmond, Montesano, Oakville, Joetsu, Playa
Carrillo, Berlin/East, Yueyang, Gołuchów, Lakewood, Haapsalu, **West Afghanistan**, Wooler, Kemaman,
**Diving the Cape Peninsula and False Bay/Southwood's Corner**, Wanaka, **Nueva Vizcaya**, Inglewood,
Wustrow, **Central Bohemia**, Llanfair Caereinion, Black Rock, Berchtesgaden, Cabot, Hardin, **Manchu
phrasebook**, Prostějov, Tabuk, Rakhiv, Grantsville, Ko Nang Yuan.

Two problems visible in the raw feed:

1. **Wrong article *type* (~20%).** The main namespace isn't all "day-out places": **too-broad regions/
   aggregates** (West Afghanistan, Nueva Vizcaya, Central Bohemia — the category-aggregation bias
   S16/S28 fought), a **phrasebook** (Manchu phrasebook), **disambiguation** pages. These are genuine
   rejects.
2. **Wrong *quality* — the bigger one.** Most of the *right-type* picks are tiny outline/stub towns
   (Montesano, Grantsville, Cabot, Hardin, Llanfair Caereinion) with 1–3 listings → the distiller
   returns "no usable listings" → a dead game. **The curated list's real job was never picking places —
   it was guaranteeing *rich* ones.**

## The design — filter, don't curate

- **Type filter — we already have it.** `articleSpecificity` (`WikivoyageFetcher`, S28) reads
  Wikivoyage's status template (`{{guidecity}}`/`{{outlinepark}}` = specific vs `{{guideregion}}` =
  aggregate). Extend it to also reject phrasebook/disambiguation/travel-topic-that-isn't-a-day (see the
  reframe below). No place names — pure source-metadata ([[feedback-ai-driven-choices]]).
- **Quality filter — via the status categories.** Instead of `list=random` over everything (and
  re-rolling ~5× through stubs), pick randomly from the **quality maintenance categories** —
  `Category:Guide articles` / `Category:Star articles` (the few thousand richest articles) — then
  type-filter. Guarantees rich + specific, truly random, zero place-curation. That's the elegant version:
  **curate a filter, not a list.** (Alternative: `list=random` + re-roll on type/quality reject; simpler
  but many wasted fetches + latency.)

## The reframe (S39, user-raised) — activity days are a DIFFERENTIATOR, not junk

I first flagged "Diving the Cape Peninsula…" as junk. **Wrong call.** Wikivoyage's *travel-topic /
itinerary / activity* articles (Diving X, Hiking the Y trail, a scenic railway, the cuisine of Z) are a
**genuine product differentiator** if reframed: not "a day *in* a place" but **"Pip's day *doing*
something"** — Pip went diving today at a named site, saw a named reef/wreck/landmark; Pip walked a
named coast path past named features. Most guess-the-place apps do "a city"; Pip doing a *specific
activity day* with local sites highlighted is fresh, and still **guessable** (the named sites locate it,
at region/country granularity).

So the type filter is **not** "destinations only" — it's:
- **Accept:** place-level destinations (city/town/district/park) **AND** activity/topic/itinerary
  articles **that carry concrete named sites/landmarks** (real `{{see}}`/`{{do}}`/`{{listing}}` entries,
  not pure prose reference).
- **Reject only** the genuine non-day-out types: phrasebooks, disambiguation, pure-reference topics
  (visa policy, "Talk"), and too-broad regions/countries/continents (aggregate bias).

**Implementation nuance to note (not solve now):** the current distiller parses `{{see}}/{{do}}/{{eat}}`
listings — activity/topic articles vary (some carry dive-site/route listings we can lift; some are
prose, which we deliberately don't mine, S30 [[project-transit-confabulates-e2b]]). So "accept activity
articles" depends on them having liftable structured sites; the quality-category filter helps (Guide/Star
topics are the structured ones). There's also a nice synergy with the **appetite** system — an activity
article is effectively a place that arrives pre-loaded with what Pip's "into" that day.

## Caveats

- **Keep the curated list for the bench.** Every A/B (the style-lever spike, all past opener/clue runs)
  needs a *fixed* anchor set to compare arms on the same places — random anchors would make the
  measurement noise. So: **random for the game, curated `UkAnchors.seed` / `MultiCountryAnchors.corpus`
  for the harness.** Two different needs, not in conflict.
- **Sharpens the guess-granularity gap** (see `android-showcase-poc.md` → the "Marco Polo" ladder). Truly
  random pulls obscure towns (Grantsville, Utah?) that are **unguessable at town-granularity** — the
  binary-town-matching gap. Random anchors and the graded country→region→town ladder are
  **complementary**: random maximises variety; the ladder keeps obscure places (and activity days,
  whose answer is naturally a region) winnable. Activity days in particular argue for region/country
  scoring.

## Not now

- Product-shaped, **post-spike** (and downstream of the guess-granularity ladder for the obscure-place
  case). The current session is the style-lever spike; this is captured so it isn't lost.
- No place-name curation, no hardcoded type/quality maps — the filter reads Wikivoyage's own status +
  category metadata ([[feedback-ai-driven-choices]]).

## Read-first (when picked up)

- `androidApp/.../harness/WikivoyageFetcher.kt` — `articleSpecificity` / status-template parse (the type
  filter to extend), `WikivoyageClient` (add a random-from-category resolver), the distiller (activity-
  article listing handling).
- `docs/plans/android-showcase-poc.md` — the guess-granularity gap (the complementary ladder) + the
  district-slice parked note (related sub-place lever).
- [[feedback-dont-curate-anchors]], [[feedback-ai-driven-choices]], [[project-transit-confabulates-e2b]].
