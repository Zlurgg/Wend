# Session 79 — the E2B→Bonsai pipeline review, stage by stage

**Date:** 2026-08-07
**Type:** review + measurement session ([[feedback-session-separation]] — no product code written)
**Branch:** `end-to-end-spike`
**Harness:** `~/StudioProjects/quant-spike/` (`ab_feed_width.py` new; `draw_anchors.py` gained
`--full-menu`) + throwaway probes in the session scratchpad
**Device:** none — host-side Metal, `llama-server`, Bonsai-4B-Q1_0, temp 0.5

## What this session was

Test 2 was queued as "build the bench ladder and play it". Before building, the user asked to
**map the E2B pipeline against the Bonsai one and step through it stage by stage, deciding what is
worth keeping.** That review is the session. It produced two docs and five measurements, and it
grew Test 2's scope for defensible reasons.

- [`e2b-vs-bonsai-workflow-map`](../../plans/e2b-vs-bonsai-workflow-map.md) — both pipelines end to
  end, the diff on personas / lenses / data / call-count, then a decision section per stage.
- [`test-2-ladder-build`](../../plans/test-2-ladder-build.md) — the build order that falls out, in
  five phases, with a measured-vs-assumed register.
- [`session-80-continent-check-and-narrator-bringup`](../../plans/archive/session-80-continent-check-and-narrator-bringup.md)
  — the next session.

## The scope change, stated plainly

Test 2 is now **narrator swap + data-layer rebuild + ladder + playtest**, and it is several
sessions. Two reasons, both structural rather than preference:

1. **The ladder cannot be built on the E2B clue architecture.** Every clue today is prefetched off
   the opener *before any guess exists*; the ladder fires a clue in response to a failed guess at
   the altitude it went wrong. That altitude is unknowable until the pin lands.
2. **It cannot be read on E2B clues.** The tiers were proven on Bonsai (S76), and step 2 of the road
   is a place-matched agentic A/B *against step 1's baseline* — an E2B baseline would confound it.

## What was measured

Five probes, all on random draws from the real pool, never picked
([[feedback-dont-curate-anchors]]).

**1 · `IsPartOf` resolves 20/20.** Mean **5.3 usable rungs**, min 3, max 7 — min 3 holds at the
strictest material floor. The narrowing ladder is *already in the data*:
`Asia ⇒ Southeast Asia ⇒ Philippines ⇒ Visayas ⇒ Negros ⇒ Dumaguete`. Consequences: country →
region → town is the **floor, not the design**; the country level is identifiable without a country
list (every chain passes it once, and P17 names it); **rung selection must be content-driven, not
hop-count-driven** — roughly half of *immediate* parents are empty administrative shells (Bangkok
Metropolitan Area 0, Canyon Country 0, Shefa 0). Degrade case measured: Canberra → Australia →
Oceania, 1/20. Underscore normalisation needed (`United_States`).

**2 · Listing field census, 1,168 listings / 15 articles.** We parse a full typed record and keep
three fields. Binned: **`address` 78% · `lat`/`long` 67% · `directions` 43% · `hours` 41% ·
`price` 35% · `alt` 17% · `wikidata` 9%.** The QID hypothesis is **refuted** — 9%, heavily skewed,
a bonus not a foundation. The real find is `address`/`lat`/`long`, three times more available and
directly locating. Sharpened by a measured failure: S77's residuals were **invented signage and
addresses**; we hold real ones on 78% of listings and discard them.

**3 · The upper rungs have no listings — but that is not "no information".** Town anchors: median
**45** listings, 6,691 chars prose. Rungs above: median **1** listing (35/71 have zero), **8,900**
chars prose. The upper rungs carry *more* information, in the wrong **shape**. That is what
Wikivoyage is — regions are prose, towns are records. ⇒ **S76's California weld was not bad luck**:
it was a region-tier weld, and the region tier is the one tier with nothing but blob. Adding rungs
*multiplies* blob exposure.

Wikidata at those altitudes (n=10 entities) gives a **reliable but thin, generic skeleton** —
P1082 population, P2046 area, P625, P31, P47 borders, P610 highest point, P36 capital, P1549
demonym, P1705 native label, P421 timezone, P150/P131 (a ladder fallback). **None of S76's region
wins were Wikidata claims** (Louisiana crawfish, Grünkohl, Queensland mango — all prose). ⇒ the
design is **typed anchors + a bounded prose slice**, not typed-replaces-prose. A weaker claim than
"structure solves the weld", said now rather than discovered in Test 2.

**4 · The distiller is faithful — and deleted anyway.** 120 recorded menu lines re-checked against
their source articles: **1 untraceable (<1%)**, and that one is a rewording. *(A first pass said 5%
because listing descriptions were left out of the haystack — unfair, the distiller is shown them.)*
It is deleted because it **rewrites**: its output is model-generated text with no identity, so
`address`/`lat`/`long`/`hours` can never be joined back to it. **Whatever selection we ever want
must return references, not rewritten text.**

**5 · Native script IS reachable, via the listing not the town.** `alt=` on **132/770 listings
(17%), 45% of them non-Latin**, concentrated exactly where it matters (Listvyanka 27/28 all
non-Latin · Slyudyanka 20/23 · Bangkok 11/37 · Wolmyeongdong 2/2 · Poipet វត្ត​ម៉ុងចិន; Cologne 28
alts, 0 non-Latin because German is Latin script). Wikidata P1705 at town level: 6/14, present
exactly where it means something. **The listing route is the right one** — the town's native name
*is the answer*, but `alt=` gives native names for the **venues Pip visits**, which is literally
S77's ideal. Tie-back: S77's `Thai Life Permanent Exhibition Hall` had its description emptied by
the leak rail (~10 forbidden terms); its `alt=` หอไทยนิทัศน์ carries no forbidden Latin token, so
the rail cannot empty it. ⇒ **P1705 earns its keep as a leak-rail input** (the Latin-token check
cannot see a native-script bare-name).

## The one A/B run — feed width

Single variable (`t4.STOP_CAP`), **10 fresh anchors**, identical v9 scaffold / sampler / live
weather, best-of-3 → 60 generations. `ab_feed_width.py`; read in `out/ab_feed_width_s79ab.md`.

| arm | stops fed | ends_clean | leaks | next_day | ungrounded numbers | ungrounded propers | named (abs) | words |
|---|---|---|---|---|---|---|---|---|
| **A** cap 4 (a shuffle chooses) | 4 | 25/30 | 8/30 | 0/30 | 8 | 10 | 1.7 | 261 |
| **B** full menu (the model chooses) | ~16 | 25/30 | 6/30 | 0/30 | **6** | **6** | 2.7 | 219 |

**The S77-derived worry is refuted** — widening was predicted to *raise* invented specifics (S77:
ungrounded numbers 13→7 when the list was stripped). It fell. Termination untouched.

**Human read — 2 of 3 to B, not a rout.** *Exeter* B better (A invents a live pig at The Fat Pig;
B recites "17 km/h"). *Ijevan* B better (A names **zero**, inventing a weaving pattern "Tavush" —
the province name). *Copenhagen/Christiania* **A better** — B went vaguer, ran short, garbled
"half-finished, half-finished".

**ADOPTED: B, on the honest grounds** — not "B wins" (n=10, and naming is not an axis we decide on:
~20pp noise floor; B names 2.7/16 = 17% where A names 1.7/4 = 43%, absolute up / fraction down).
The grounds: **it costs nothing measurable and it replaces a seeded shuffle with the model
choosing.** **Watch, don't act on:** B runs shorter and occasionally thin.

## Decisions taken (user)

- **Adopt arm B** — *"the goal is the small model doing as much work as it can be tuned to"*; us
  doing that work in the codebase fits the investigation worse.
- **Give the model the richest possible data, then let it do what it wants with it** — recorded with
  the measured qualification that **"rich" means STRUCTURE, not VOLUME** (every time 1-bit was fed
  more *prose* it got worse — S71 L2, the fat weather block, the Lake Tahoe caption; every time it
  was fed more *typed fact* it got better).
- **Use every ladder rung available**, at whatever granularity the place affords — the continent
  included.
- **Distance bands operate WITHIN the current rung**; the rung carries cross-rung feedback. This
  **supersedes** the carried-forward "split the FROZEN band" item — nothing has to live at
  5,000–20,000 km any more.
- **Delete `GIANT_COUNTRIES`** — the win unit is read from **P2046 area**. Standing rule: *avoid
  hardcoding whenever the data can supply it*, which extends [[feedback-ai-driven-choices]] past
  content judgement to our own reference constants.
- **Carry geocoding into the Track-B plan** — Nominatim fires once per guess under a 1 req/sec
  policy; bench-fine, product-not.

## Stage verdicts, in one line each

1. **Anchor pick** — keep whole (and `draw_anchors.py` is a port of it, so changing it would
   invalidate the tuning).
2. **Menu fetch** — delete both distiller calls; un-flatten `Listing`; `menu` becomes
   `List<Listing>`; the fetcher stops needing an `engine` at all.
3. **Itinerary context** — five channels to three: `getAround` **deleted** (zero live consumers),
   `climate` **deleted** (live weather replaces it), eateries **merged into the menu**.
4. **Opener** — `SYSTEM_V9`/`TASK_V9`, temp **0.5**, `senseLens` deleted, leak rail re-based +
   P1705, and **port the host picker** (the app's tiers ignore termination, so it can prefer a
   candidate that trails off over one that finishes — the axis v9's adoption rests on).
5. **Clue path** — the biggest deletion, **≈1,000 lines**: the prefetch rotation, `CLUE_LENSES`,
   `MultiCandidateClueCellRunner`, `ClueCellScorer`, `LENS_VIABILITY_GATE`, `fetchClueEnrichment`.
   `namedInOpener` survives. Clue latency stops being hidden ⇒ **speculative prefetch of the next
   rung is required, not optional.**
6. **Guess/verdict** — geometry keeps whole; bands re-scoped within-rung; the giant list goes.

**After stages 2+3 the data layer makes ZERO model calls.** E2B's made two, both distillers.

## Not done / carried

- **Continent-rung clue quality is unproven** — it sits where the region tier sat before S76.
  Cheapest open item; it is Piece 1 of S80.
- **Bonsai's handling of non-Latin script at 1-bit is untested** — gates the `alt=` channel.
- **Wikidata's typed skeleton is measured for availability, not usefulness** (n=10).
- **Ladder depth may be unplayable** — 7 rungs × 3 guesses = 21 guesses; no capping rule chosen.
- **No product code was written.** Deliberate: the host-side read was the cheap gate, and building
  the data layer before stages 3–6 were reviewed would have meant rework.

## Corrections banked

- My "the distiller fabricates" suspicion was **wrong** (<1% untraceable) — and my first pass
  measuring it was itself wrong for excluding descriptions from the haystack.
- My "listings hand us Wikidata QIDs nearly free" hypothesis was **wrong** (9%).
- I initially said "we don't get the region" — we do (`GeoLookup.region`, Nominatim admin-1, already
  used for the giant win check). The gap is narrower: no route from that name to a Wikivoyage
  *article*.
- I framed deleting the distiller as "handing the choice to the model"; it actually hands it to a
  **shuffle** unless the feed also widens — which is what made the A/B necessary rather than
  optional.
