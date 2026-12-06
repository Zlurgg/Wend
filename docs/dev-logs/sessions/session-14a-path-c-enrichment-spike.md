### Session 14a — Path C data-enrichment spike (Wikivoyage)

**First live test of Path C** ([`data-enrichment-direction.md`](../../notes/data-enrichment-direction.md)): does feeding the on-device model real locale data from a public API close the S13a "not enough detail to guess" gap? Spike-grade (`feedback-engineering-bar`) — one new file + two wire edits, run end-to-end against the live game loop. No harness probe; evidence is pulled game-session JSONs (the S13b recorder, used exactly as it was built to be).

Headline: **the data layer works and the reframe lands — but the spike surfaced that the binding limit isn't data, it's the model's fixed narrative armature.**

#### What was built

`WikivoyageEnrichment.kt` — a `MenuFetchSource` decorator over `LiveOverpassFetcher`. On a successful Overpass fetch it resolves a Wikivoyage article for the jittered coordinate, runs it through a **distil prompt round**, and appends the resulting lines to the menu. The two-stage opener then runs unchanged — prompts untouched, the model just has more to go off. Wired in `WendApplication` (`liveFetcher` → `enrichedFetcher`); `GameSession`'s param widened `LiveOverpassFetcher` → `MenuFetchSource`.

- **Resolution:** Wikivoyage geosearch by coordinate (7/8 anchors resolve <1km; gives district granularity for cities), with a Wikivoyage **search** fallback over the anchor label (closes the Cambridge gap — its article has no geo-tag). Both are API calls, not a map on our end.
- **Source:** the free public MediaWiki Action API on `en.wikivoyage.org` — zero auth, zero key. Lower-friction than the Wikimedia Enterprise tier the planning doc assumed.

#### The journey: regex → AI-driven → reframed

The distiller went through three versions in-session, and the path is the lesson:

1. **v1 regex distiller** — section keep-list + sentence-trim + token-strip. Failed in both directions at once: over-stripped real words ("St Ives" → "St", "West Cornwall" → "West") *and* under-stripped real leaks ("near Penzance", "Tesco in Carbis Bay"), plus listing junk ("open M-Sa - , Su -", postcodes, population). Regex has no idea what's a distinctive clue vs junk vs a leak.
2. **v2 AI-driven** — deleted the regex/keep-list/curated-map; hand the model the raw article (neutrally truncated) and let it judge. This crystallised a standing principle (`feedback-ai-driven-choices`): **our code retrieves + parses structure; the model makes every semantic choice.** No hardcoded selection, no filter pass, no place→fact table.
3. **v3 reframe** — v2 still grabbed *landmark proper nouns* ("York Minster", "Shambles", "York city walls" — 4/5 lines named York). Two problems collapsed into one: naming leaks, and stripping the name makes the clue generic ("a large Gothic cathedral" — anywhere). User reframe: stop fighting the names; pull **described particulars a player recognises without being handed the answer**. Phrased as a condition, no place-specific examples (#16 — example lists crystallise).

#### Findings

**1. Wikivoyage carries guess-useful signal to the thin end of the anchor list.** Not just York — Llanberis (a 4.8k-char Welsh-village article) yields slate-dust heritage, a narrow-gauge railway, a fortress ruin, Welsh confectionery. Keswick: Borrowdale trout, Cumberland sausage. The S13a gap is a *data* gap, and this data fills it.

**2. The reframe works at the distillation layer.** York under v2 ("distinctive things") → landmark names. Llanberis under v3 ("described particulars"):

```
Rough-hewn stone walls forming the ruins of an old fortress.   (Dolbadarn — un-named)
A narrow-gauge railway track winding through a valley.         (Snowdon Mtn Rly — un-named)
The smell of damp earth and slate dust in the air.            (slate-quarrying heritage)
A small shop selling thick, dark Welsh candies.               (mild leak: "Welsh")
```

Described, recognisable, mostly non-naming. The slate-dust line is a genuinely strong triangulating clue.

**3. The enrichment reaches the opener.** The planner picked 3 of 6 Wikivoyage lines for Llanberis, and the writer narrated them verbatim-ish: *"the smell of damp earth and slate dust was strong here,"* *"stone walls… rough… crumbling,"* *"the forest ended and a sharp, rocky peak showed up."* Pipeline works end to end.

**4. The real limit is the model's narrative armature — and it's two layers.** Across four openers (St Ives / York / Edinburgh / Llanberis) and three seeds within one cell, the model writes the **same day**, and the spike pinned down the structure of "same":

- **Macro-arc — bends to the menu/data.** Town anchors (pub/café menus) → stroll-and-drink. Mountain anchor (peak/forest/ruins menu) → a *hike* ("I woke up and put on my boots… climbed loose scree… deeper into the forest"). The macro-shape tracks the menu composition, so **data diversity does buy macro-structural variety.**
- **Stock beats — invariant.** Underneath every macro-arc, the same reflexes fire regardless of setting: a **reading-stranger** ("older man on a bench, reading a book" — present in *all four* openers, seaside/city/pub/mountain), an **end-on-a-drink** (pastry / stale bread / ale / hot tea), **object-handling** ("held the edge of a cold stone"), the **"*small* ___" tic** on nearly every noun.

Crucially, **three seeds in one cell produced bit-identical armature** — only the surface noun in each slot reshuffles (orange / wool / stone). So variance + selection has nothing structurally novel to select from; the candidate distribution is collapsed onto one program. This kills *sampling* as a lever for structural novelty at E2B (refines the structural-reflex floor in `project-1b-reflex-pool`).

**Caveat raised at session close — the stock beats may be prescribed, not a floor.** The beats map almost 1:1 onto what `GUESS_OPENER` literally asks for: *"what you ate or drank, something you held or touched, one or two people you saw briefly and what they were doing"* + *"End on … something you held … what you ordered."* So "capability floor" is an over-claim until tested. Resolving prescribed-vs-floor (and the purpose-framing gap — the opener never tells the model what the writeup is *for*, #19 never applied at opener level) is the first job of [`session-14b`](../../handovers/session-14b-armature-prompt-diagnostic.md).

**5. Context cap is 4096 tokens, not 32k.** The `.litertlm` build caps *total* tokens (input + generated) at 4096. Feeding 16k chars tipped a dense article (Edinburgh: 4138 > 4096) over the limit — the distil round threw, the menu fell back to OSM-only, and that run silently tested nothing. Dropped the input budget to ~9k chars. This is a real Path C constraint at the A1 tier: we can hand the model a ~2.5k-token *slice* of the article, never the whole guidebook — exactly the limit that eases on bigger-context tiers (A2/B).

**6. Bland menus make bland days — an OSM-data problem orthogonal to enrichment.** Edinburgh Old Town jittered into a pub-dense block; `buildMenu` returned 10 pubs and nothing else → an inevitable pub crawl. Enrichment helps here too: the described-particular lines give the planner non-pub things to build a day from. Menu monotony is its own lever on the macro-arc.

#### What it means for the direction

- **Path C's data premise is validated** — richer described clues are available, fetchable zero-auth, and flow through to the opener. Clue-noun quality is no longer the bottleneck.
- **The bottleneck moved** onto the **stock beats**: invariant connective tissue (reading-stranger, end-on-a-drink, hold-a-small-object, "small ___") that no data or seed changes. **Whether that's a capability floor or just prompt-prescription is unresolved** — `GUESS_OPENER` prescribes those exact beats, so it may be entirely prompt-induced. [`session-14b`](../../handovers/session-14b-armature-prompt-diagnostic.md) tests it (V0 baseline vs V1 beat-strip on the deterministic fixture). If floor → Path-2/3 (A2/B, or a procedural day-shape generator with the LLM as narrator); if prescribed → on-device-fixable.
- **The macro-arc *is* movable via data** — menu diversity (OSM + enrichment) demonstrably varies the day's shape. A live lever for "novel unique day"; S14b also tests purpose-framing (#19 at opener level) and a model-generated on-the-fly framing as further levers.

#### What this spike does NOT settle / NOT do

- Doesn't touch the opener-leak path: the writer is still handed `"Today you are in <anchor>"` and names the place in the opener (St Ives leaked in line 1, York named the Minster). Separate from enrichment; honest-failure mode (S10.5) still applies.
- Not measured at scale — 4 anchors, single games. Findings are strong-signal but spike-grade, not probe-grade tallies.
- No leak-detection on enrichment lines (by design — we stopped fighting names; "Welsh" slipped through and that's fine per the reframe).
- No build-time vs runtime split decision, no Geoapify/self-host reliability swap (still S14-proper), no iOS.

#### Methodology touch

- `feedback-ai-driven-choices` (new memory): the model makes the semantic choices; our code retrieves + parses structure only. Distinct from `feedback-engineering-bar` (code lifespan) — this is about *where the intelligence lives*.
- Refines `project-1b-reflex-pool`: the structural reflex is two-layer — macro-arc (data-movable) vs stock beats (invariant across seed, location, and data). Sampling variance reshuffles slot-nouns, never the armature.
