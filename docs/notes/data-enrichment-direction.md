# Data enrichment direction — Path C

> **Captured mid-S13a playtest, 2026-06-16.** Not yet a probe; named here so it can become one. This note reframes a constraint that has been quietly assumed across the investigation and opens a third architectural path between fully-on-device (Path A) and fully-hosted (Path B).
>
> **Update — S14a spike, 2026-06-17 (see [`session-14a-path-c-enrichment-spike`](../dev-logs/sessions/session-14a-path-c-enrichment-spike.md)).** Path C tested live against the game loop with a Wikivoyage layer (A1 + C). **The data premise holds**: zero-auth public Wikivoyage carries described, recognisable clues to the village scale (slate-dust heritage, narrow-gauge railway, fortress ruins for Llanberis), distilled by a model prompt round (not regex/lookup — see [[feedback-ai-driven-choices]]), and they flow through into the opener. **But the spike found the bottleneck has moved off data and onto the model's narrative armature.** It's two-layer: the *macro-arc* bends to the menu/data (town menu → stroll; mountain menu → hike, so enrichment buys macro variety), but the *stock beats* are invariant across seed, location, and data (a reading-stranger in all four openers, end-on-a-drink every time, object-handling, a "small ___" tic; three seeds gave bit-identical armature). That stock-beat floor looks like a genuine A1 capability limit — a Path-2/3 signal. Two operational findings: the `.litertlm` context cap is **4096 tokens, not 32k** (feed the model a ~2.5k-token *slice* of the article, never the corpus — the limit that eases on A2/B); and bland OSM menus (Edinburgh = 10 pubs) cap macro-variety independent of enrichment.
>
> **Update — S16 data-layer rewrite, 2026-06-19 (see [`session-16-data-layer-rewrite`](../dev-logs/sessions/session-16-data-layer-rewrite.md)).** Wikivoyage promoted from decorator to **primary** source; Overpass dropped from the game path; a "day" is now a *place*, not a jittered coordinate; sections weighted at the input (See/Do high, Eat/Drink capped). Measured over all 8 anchors × 3 repeats (24 cells, 0 errors): **the data premise is fully validated** — menus are rich, named, guidebook-grade with Eat/Drink correctly capped (the S13a detail gap is closed at the data level). **Per-day variety is adequate-but-bounded**: ~0.23–0.29 opener word-overlap (≈75% divergence) for 7/8 anchors, but **landmark-monodominant anchors collapse** (Cornwall/St Ives 0.37 — same 4 picks + near-identical prose all 3 runs; York/Edinburgh borderline). The bound is *article attraction-diversity*, not the model pass: when the See/Do is a small fixed must-see cluster the planner picks the same set every run and no seed selects what isn't there. **This refines the variety claim: richer data closes clue-quality but does NOT by itself buy per-day variety for single-headline places** — that residual feeds thread B (V5 form-rotation, varies the telling with fixed picks) + the deferred district-slice data-variety lever. The S14a "stock-beat armature" floor is the still-open complement (S14b settled it as mostly prescribed → on-device-fixable). New instrument seeded to make all of this measurable rather than eyeballed: the **guesser-eval loop** ([`session-17-guesser-eval-loop`](../handovers/session-17-guesser-eval-loop.md)).
>
> **Update — S28 activity-menu rework, 2026-06-26 (see [`session-28-activity-menu-rework`](../dev-logs/sessions/session-28-activity-menu-rework.md)).** The S16 menu (prose-extract → weighted-slice → distil) was rebuilt: resolve to the **most-specific destination article** (Wikivoyage status template; 7/8 specific, national park = accepted floor), fetch **structured typed `{{listing}}` templates** not prose, **type-balance + Eat/Drink cap**, ceiling-not-target, flexible length. **The menu half of Path C is now done:** the S16 landmark-monodominant collapse is fixed at the data level — opener overlap **0.269 → 0.195 (menu alone) → 0.161 (stacked form-rotation)**; St Ives 0.37→0.278; the prose-mining junk class eliminated; length tracks material. **The bottleneck has moved off the data entirely and onto the *telling*:** with rich, balanced, recognisable menus, the openers still read as a **tour log, not an adventure** — the rotation forms vary *packaging* not *mode* (see [[project-forms-packaging-not-mode]]). So Path C (richer data) is validated and largely closed; the remaining lever is the writer-stance / experiential-forms work, not more data. (Residual data items parked: chain junk occasionally slipping the E2B distiller; the national-park region-article floor; the deferred district-slice widening.)
>
> **Update — S30 transit spike, 2026-06-27 (see [`session-30-transit-spike`](../test-results/session-30-transit-spike.md)).** Tested expanding the structured capture to surface **transit** (un-drop Wikivoyage `type=go` = "Get in/around"). Two findings sharpen the menu-shape picture: **(1) section *selection* is the lever, not the parse mechanism** — `type=go` surfaced mostly **arrival-logistics junk** (airports, park-and-rides, stations), so the **S16/S28 See/Do/Buy/Eat/Drink set was already correct**; `go`/`sleep` are net-negative. **(2) Prose-mining is NOT needed** — the spike was deliberately typed-only and still reached a decisive conclusion; the deferred "prose-mine Get around for modes" increment is **off the table** (it would rebuild the very junk class S28 eliminated, for a lever that doesn't work). *(The deliberate `Understand` prose context-blob is separate and stays.)* The transit *content* lever itself failed: locale-distinctive **transit-as-a-means is an E2B capability wall** — the writer confabulates transport when pushed (11 ridden vehicles vs 0; a hallucinated bus #13) — a breakpoint-map data point, not a data problem ([[project-transit-confabulates-e2b]]). **Net: the data/menu side of Path C stays closed; richer menus need *section selection within structured listings*, never prose-mining.**
>
> **Update — 2026-06-29 (manufacturer-tier research pass; full detail + sources in [`manufacturer-hosted-tiers.md`](manufacturer-hosted-tiers.md)).** The model-tier table below is corrected on two points. **(1) The "A2 + C is the likely v1 config" call must split by platform.** On **iOS** A2 (on-device AFM 3 Core) is genuinely attractive — free, no entitlement, **uniform across ~940M devices** — *but its on-device context is 4096 tokens fixed* (same cap as A1; only PCC/B2 buys the 32K window). On **Android** A2 is **not** a drop-in: free but flagship-only, **version-non-uniform** (Gemini Nano 1/2/v3/4 differ per device, so a tuned prompt stack won't transfer), and the newest tier is **2026-flagship-only** (Nano v3 needs 12 GB RAM; excludes Pixel 9 / Galaxy S25). There is no single resident model an Android app can target. So read the A2 device-reach row as *iOS-broad-and-uniform / Android-narrow-and-fragmented*, not a flat "narrow." **(2) The "self-bundled A1 lets lower-end devices play by downloading the model" intuition is measured-closed (S23/S24)** — the smallest *content-usable* bundle is Gemma 3 1B int8 = **1.2 GB** (~2× < E2B, not <300 MB); 270M is content-nonsense and 1B-int4 is gibberish (the 262k-vocab embedding table is the floor), and whether 1.2 GB even runs on *mid-range* silicon was never tested (S19 latency was flagship-only). **A1's real advantage over A2 is a uniform model you tuned with a floor you control — not broader low-spec reach.**

## The playtest observation

Live end-to-end runs of the post-S13.2 framework (two-stage opener + lens-gate + multi-candidate clue cells, all on-device, fed by live Overpass) surfaced one observation cleanly:

> **There isn't enough real detail for a user to guess the place accurately.**

The model understands the game shape (narrate without naming the place, leave clues for a guesser) and the framework is at its current ceiling for prompt + sampler + selection levers. The bottleneck is *information*: the menu of OSM features around a jittered point in Bristol or York doesn't carry the cultural / sensory / distinctive signals that would make Bristol or York identifiable from prose. The model can't reach for that signal in training data either — small models have shallow parametric knowledge of specific UK villages.

Both ends of the data path are thin: **the data we feed in (Overpass menu)** and **the data the model already knows (training corpus depth)** are each individually insufficient for the guess-game's information requirement.

## The constraint reframe

Across CLAUDE.md, investigation.md, and wend-v1.md, the privacy / locality framing has been *"fully-offline on-device AI"* and *"on-device AI"* used interchangeably. That conflates three separable constraints:

| Constraint | Why it matters | Actually required? |
|---|---|---|
| **User data stays on device** | Privacy, trust, product reason for being | Yes — load-bearing |
| **Model weights live on device** | No per-call cost, runs without network, no model-call privacy issues | Optional value-add |
| **Place/world data lives on device** | (No justification on record — inherited) | No |

The third constraint was never explicitly justified. We're already making Overpass calls over the network for OSM features — the question was never "can we touch the network" but "what for." Calling Wikipedia / Wikivoyage / Wikidata for public facts about a place is the same trust posture as Overpass: no user data leaves the device, just `(lat, lng)` or `placeName`.

Naming this distinction explicitly opens a path the investigation didn't have a name for.

## The model tier landscape, refined

The architecture has more granularity than a single "on-device vs hosted" axis. Pre-existing notes ([`manufacturer-hosted-tiers.md`](manufacturer-hosted-tiers.md)) cover this — the data-enrichment direction needs to sit alongside the tier choice, not collapse it.

Five real model-tier options (4 model + 1 cross-cutting data axis):

| Tier | What | User data local? | Quality | Install friction | Device coverage |
|---|---|---|---|---|---|
| **A1** | Self-bundled on-device (current Wend, Gemma 4 E2B ~2.4 GB) | ✅ | mid | **high** (large download) | broad |
| **A2** | Manufacturer on-device (Apple Foundation Models base, AICore / Gemini Nano) | ✅ | higher | low (no download) | **narrow** (A17 Pro+ / Pixel 8+) |
| **B2** | Manufacturer verified-private cloud (Apple PCC, Google PAIC) | ✅ (architecturally) | high | low | narrow |
| **B1** | Third-party hosted (Claude, GPT-4) | ❌ (prompt content leaves device) | highest | low | universal |
| **C** | Data enrichment (orthogonal to the above) — any model tier + fetched public-API data about places | ✅ | additive | additive | additive |

The privacy-load-bearing constraint (user data stays on device) is satisfied by **A1, A2, and B2** — three of four model tiers. B1 is the only tier that fails it; everything else is on-the-table.

## Path C in this context

**Path C is the cross-cutting data direction**, not a model choice. It's compatible with any of A1, A2, B2 (and with B1, though B1's quality probably makes data enrichment less critical). The S13a observation is that *Path A1 + thin Overpass data* runs out of signal at city-scope precision. Path C addresses that bottleneck without committing to any specific model tier — though it composes best with A1 and A2 because those are the tiers where data thinness is most binding.

Concrete combinations worth thinking through:

- **A1 + C** (current model + enriched data). Closest to the existing codebase. Tests whether enriching the menu is enough to lift signal density for a self-bundled small model. Cleanest investigation experiment.
- **A2 + C** (manufacturer model + enriched data). The likely v1 product configuration. Closer to what real users would see; demands an iOS A17 Pro+ device for testing.
- **A2 alone** (manufacturer model + Overpass-only data). Tests whether manufacturer model quality alone is enough to lift signal density without the data layer. Useful baseline.
- **B2 alone** (manufacturer verified-private cloud + Overpass-only data). Cloud-tier baseline that preserves user-data locality. The high-end privacy-preserving option.

## Investigation vs product context — important distinction

The model tier choice answers different questions in different contexts:

- **For the investigation** (current Wend, `prototype-llm` → `main`, research artefact): A1 is the right choice. The research question is specifically *what is possible on a self-bundled small on-device model* — switching to A2/B2 changes the question being asked.
- **For the v1 product** (future thing seeded from planning docs): A2 + C is almost certainly the right pick. A2 because manufacturer models lift the quality floor while preserving the privacy story and dropping the 2.4 GB install friction. C because place-data thinness is a genuine product-level constraint that doesn't go away with a better model.

These don't conflict. The investigation tells the planning docs *"here's what's possible at the A1 floor"*; the planning docs tell the product *"use A2 + C because that combination clears the bar with less friction."* The principles + framework + structural patterns earned at A1 (constrained RAG, two-stage opener, lens viability gate, multi-candidate selection) transfer to A2 and B2 — they're about how to handle small-model limitations and likely lift cleanly when more capable models are used.

This is also why the Session 14 design choice is sharper than country-scope-vs-data-enrichment alone:

- Country-scope (S14 stub) is investigation-shaped: stays on A1, widens the target.
- Path C (this note) is investigation-shaped too if combined with A1: stays on A1, widens the signal.
- The product question is downstream of both: even if A1 + C works, the product should still probably ship on A2 + C.

## Companion note — which APIs

The "which APIs would we use" question is covered separately in [`location-data-api-options`](location-data-api-options.md) — that note catalogues alternatives to public Overpass for both the reliability problem (which is acute and immediate) and the data-richness problem (which is the Path C lever). The summary below is a starting list; the option matrix is in the companion.

## What "fetched data" could plausibly look like

A non-exhaustive list to seed planning, not a commitment:

- **Wikivoyage / Wikipedia** summaries of the broader region or country containing the jittered point. Cultural notes, regional foods, distinctive architecture. Public, free, no auth needed. License-clean for derivative use.
- **Wikidata structured facts** about administrative regions: language(s) spoken, common script, currency, cuisines, time zone. Highly structured, easy to inject as menu lines.
- **Open-Meteo weather** at the jittered coordinate. Pip's day-fit detail (rainy / sunny / cold) without leaking the place. Was already in the probe menu (Probe 5 — "real weather injection") under Path A framing; lands more naturally under Path C.
- **OSM Wikidata tags / Wikipedia links** on the existing Overpass features. Each OSM POI often carries a `wikidata=` tag pointing at a Wikipedia article — we could follow those links for top-N picked features to get richer per-feature descriptions. Sits between A and C.
- **Wikivoyage country/region listing pages** with hand-curated highlight lists per locale. The closest thing to a "what would a guidebook say about being here" data source.

Variants worth thinking through later:

- Path C-light: stay anchor-list-driven (UK villages), just enrich each anchor with curated facts at *build time* (one-time fetch, bundled in assets). No runtime network beyond Overpass. Trades freshness for predictability.
- Path C-full: fetch at runtime per game. Trades predictability + offline-capability for breadth (any coordinate world-wide can produce a rich menu).
- Path C-mixed: bundled facts for the v1 anchor list + runtime fetch for anchors not in the curation (open-world).

## Relationship to existing methodology principles

Path C interacts with several existing principles:

- **#2 Constrained RAG > free generation** — *strengthens*. Path C is RAG at a larger scale. The principle was earned for city/feature precision; under Path C the menu carries cultural/regional richness as well as feature-level facts.
- **#9 Design prompts for what the USER needs to extract** — re-applies. With richer data on hand, the prompt can ask the model to surface culturally-distinctive details, not just menu-walked features.
- **#15 Characters AS content are clues; only city/country naming is the leak** — extends. With Wikipedia-derived facts, the "leak" risk increases (the source data names the city); the leak directives + scorer hygiene need to handle this gracefully. The compound-form leak class noted in provisional #21 (`Jerusalem limestone`, `Venetian Gothic`) would land at on-device scale here too.
- **#16 Concrete example lists crystallise** — interacts with the new data layer. Wikipedia summary text could become its own example-list-shaped attractor if fed naively; structured Wikidata facts (or aspect prompts on top of summary text) hedge against this.
- **#20 (provisional) Hosted-vs-on-device differential is along five axes; the on-device framework substitutes structure for reasoning** — Path C tests this. If structure + richer data closes the gap measured at Probe 5i, the on-device path validates beyond what either A or B alone showed.

## Relationship to Session 14 (country-scope)

The earlier S14 stub ([`session-14-country-scope`](../handovers/session-14-country-scope.md)) proposed widening the *geographic scope* so the existing data-thin signal is enough for the wider guess target. Path C is the *parallel alternative*: keep the geographic scope as-is and widen the *data feed* so city-scope guessing is enough-detail-supported.

Both addresses the S13a "not enough detail" observation, from opposite directions:

- **S14 country-scope:** make the target broader to match the signal we have.
- **Path C data-enrichment:** make the signal richer to match the target we have.

A more honest framing of Session 14 might be: **the underlying lever is the signal-to-target ratio. Two options for closing the ratio gap.** Probably worth designing the session to test one or the other (not both — too many variables) and being explicit about which side of the ratio we're pulling on.

Light bias toward Path C for one reason: the country-scope reframe drops the "real specific places" feel of the product (the conceit weakens — "Pip went somewhere in France" is less compelling than "Pip went somewhere"). Path C keeps the conceit intact while addressing the actual mechanism.

But this isn't a decision — both deserve thinking-through.

## Open questions for whichever path Session 14 takes

1. **What's the canonical public data source?** Wikipedia? Wikivoyage? Wikidata? OSM-linked Wikipedia? A mix?
2. **How does the data layer compose with Overpass?** Is the menu still 10 OSM-derived lines, or does it become 10 OSM lines + 5 regional-facts lines + N character/script/cuisine lines?
3. **What goes into the prompt** — full summary text, or only structured aspects? (Per #16, structured aspects hedge against crystallisation.)
4. **What's the leak-detection envelope** when source data names the place explicitly?
5. **What's the build-time vs runtime split?** Path C-light (bundled facts at build time) is simpler and more spike-friendly; Path C-full (runtime fetch) is closer to the product story.
6. **Recording** — do we still want per-session recording? (Yes — and the richer data layer makes the recording richer too.)

## What this does NOT change

- The S13.2 framework (two-stage opener, lens-gate, multi-candidate) stays.
- The on-device model choice (Gemma 4 E2B) stays.
- The mechanic shape (Pip writes, user guesses, asks for clues) stays.
- User data still doesn't leave the device — that's the load-bearing constraint and Path C preserves it.

## What this does change

- The framing across CLAUDE.md / investigation.md needs to acknowledge user-data-locality ≠ everything-locality.
- The Session 14 design needs to choose between scope-widening (S14 stub) and data-enrichment (this note) — or to explicitly run both as sibling experiments.
- The eventual planning-docs deliverable inherits a sharper three-path framing: Path A / Path B / Path C, with the breakpoints between them being the actual answer the investigation lands on.
