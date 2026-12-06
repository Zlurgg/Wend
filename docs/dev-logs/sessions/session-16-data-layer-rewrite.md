### Session 16 — Data-layer rewrite: Wikivoyage-primary, place-unit

**Thread D of the post-14b roadmap (the largest).** Dropped Overpass from the game path and made **Wikivoyage the primary data source**, shifting the unit of a day from a *jittered coordinate* to a *place*. The reliability problem (Overpass 504s) dissolves; the "Edinburgh = 10 pubs" bland-menu problem dissolves; the question becomes whether named guidebook activities are enough to make a place guessable *and* varied at the A1 tier. Plan: [`docs/plans/archive/session-16-data-layer-rewrite.md`](../../plans/archive/session-16-data-layer-rewrite.md). Handover: [`session-16-data-layer-rewrite`](../../handovers/session-16-data-layer-rewrite.md).

#### What was built

- **`WikivoyageFetcher.kt`** — `WikivoyagePrimaryFetcher : MenuFetchSource` replaces S14a's decorator-over-Overpass. Pipeline: resolve article (**label-search primary**, geo-search fallback — flips S14a, because geo drifts on natural features: Mt Fuji→Fujiyoshida, Hallstatt→Salzkammergut) → fetch extract with `exsectionformat=wiki` → `splitSections` (level-2 split, level-3 folds into parent, lead→Understand) → `buildWeightedSlice` → distil round → named menu lines. Two-stage opener unchanged downstream.
- **Section weighting (the headline data decision).** Broad section set, weighted at the *input* (structural, stays inside [[feedback-ai-driven-choices]] — our code allocates how much of each section the model sees; the model picks which items): See/Do high, Understand/Buy/Get-around medium, **Eat/Drink capped**, logistics dropped. Counters the model's Eat/Drink pull ([[feedback-postcard-action-first]]; S14a "end-on-a-drink") at the source rather than fighting it in the prose.
- **Distiller reframe** — flipped S14a's "described particulars, names removed" to **"the named, specific things a guidebook lists — keep the names, they are the clues"** + "favour see/do over eat/drink". Per the place-name policy ([[feedback-answer-leak-definition]]): a name inside a feature/dish is a clue, not a leak.
- **Per-play seed variation** — without jitter, fixed seeds would make every same-anchor game byte-identical. The distiller seeds with `Random.nextInt()` per call; `GameSession` passes a per-game random seed base into the planner/writer offsets.
- **Thin TTL article cache** (`WikivoyageCache.kt`) — disk-backed, 7-day TTL, serves last-good stale on fetch failure. Decision #1: variety lives in the model pass, so caching the static article costs zero variety.
- **Harness cleared to one button.** Removed Generate / Regenerate Openers / framing-probe / Probe 5h/6/6b and deleted the orphaned `FramingGeneratorSpike.kt`. The single button runs the Wikivoyage opener pipeline over **all 8 anchors × 3 repeats** (1 writer pass each — the most sensitive variance detector; production ships best-of-3).
- Wiring: `WendApplication` game path → `wikivoyageFetcher`. `overpass`/`liveFetcher` retained but unwired (no longer used by anything — left as harmless rather than a deep purge).

#### Place-name policy — confirmation task

Hand-classified the V2b batch (`session-14b-v2b-…json`) LEAK (bare locational naming) vs CLUE (name-in-feature): **0/16 true bare-naming leaks** — the V2b "5–7/16" count was over-counting clues (Strand, Charing Cross, San Marco, Lake Kawaguchi are all name-in-feature). Per #23, 0/16 gives no evidence to justify a `GUESS_OPENER` change → **the writer's leak directive is left untouched.** The policy's data-side half (distiller keeps names) is what changed.

#### The measurement — 8 anchors × 3, all on CPU emulator

`session-16-wikivoyage-openers-all-anchors-20260619-1600.json` — 24 cells, **0 errors** (every anchor resolved + generated end-to-end).

**1. Data layer: clear win.** Menus are rich, named, guidebook-grade — *Llechwedd Slate Mines / Snowdon Mountain Railway / Tryfan / Llanberis Path* (Snowdonia); *York Minster / Shambles / Jorvik / Wensleydale cheese* (York); *Banksy / Bristol Blue Glass / Pirate Walks* (Bristol) — versus the old OSM amenity tags. **The See/Do weighting bit**: Eat/Drink is capped to 0–2 trailing items everywhere (York's two food items; Cambridge's lone café). The S13a "not enough detail to guess" gap is closed at the data level.

**2. Per-day variety: adequate but bounded.** Full-opener word-overlap across the 3 repeats:

| anchor | similarity (lower = more variety) | read |
|---|---|---|
| Bristol / Lake District / Whitstable / Snowdonia / York / Cambridge / Edinburgh | **0.23–0.29** | good — ~75% of words differ run-to-run; macro-arc bends to the picks |
| **Cornwall / St Ives** | **0.37** | **collapse** — same 4 picks (Tate / Hepworth / Leach Pottery / Porthmeor) all 3 runs, near-identical prose end-to-end |

The bound is **landmark-monodominant anchors**: when an article's See/Do is a small fixed must-see cluster, the planner picks the same set every run and the writer narrates the same day — no seed can select what isn't there. St Ives is the clean failure; York & Edinburgh are borderline (headline landmark always leads, bodies vary). Multi-attraction anchors vary well because distiller+planner seeds have a deeper pool to reshuffle.

**3. Leaks: 1/24** — "started at Llanberis" (Snowdonia j1). The known writer-side honest-failure path (the writer is handed *"Today you are in Snowdonia / Llanberis"*), not the data layer. Consistent with the V2b 0/16 read; acceptable per S10.5.

#### What it means / next levers

- **The data premise is fully validated** (richness + reliability + correct weighting). Thread D's core goal is met.
- **The variety residual is precise and points at roadmap threads already queued:**
  - **Thread B (V5 form-rotation)** is the natural fix for the landmark case — it varies the *telling* (list / letter / single-moment) even when the picks are forced-identical, so St Ives becomes a different day without needing different attractions.
  - **District-slice data-variety** (the deferred lever) is the data-side complement (St Ives one day, wider Cornwall another).
  - Did **not** prompt-fiddle the planner to vary picks (N=3, #23) — the structural levers above are the right place.

#### New direction seeded — the guesser-eval loop

A bigger idea surfaced at close: **we have no efficient feedback signal for prompt/framework improvement.** We can't train the model, but we can *mimic* training — run a **guesser** (Claude, or the model itself) against the generated opener (+ clues), having it honestly try to identify the place from the text alone (no data lookup), mimicking a real player. The guess-correct rate is the loss signal; the guesser's *reasoning about why it couldn't tell* is the gradient that targets the next framework iteration. Even with no prompt win, it yields a documented-limitation metric (Q1/Q3). Closes the long-standing #14 gap (scorer-novel ≠ user-extractable) by making user-extraction *measurable*. Captured as [`session-17-guesser-eval-loop`](../../handovers/session-17-guesser-eval-loop.md); a methodology-principle candidate.

#### Methodology touch
- #9 (design for what the user extracts), #14 (scorer-novel ≠ user-extractable), #24 (strict tallies under-count) — all three are about the missing user-extraction signal; the guesser-eval loop is the instrument that supplies it.
- Refines the data half of Path C ([`data-enrichment-direction`](../../notes/data-enrichment-direction.md)): richer data closes clue-quality, but per-day variety is gated by article attraction-diversity, not just the model pass.

#### Verification
- `assembleDebug` green; **184 unit tests pass** (9 new for `splitSections`/`categoryFor`/`buildWeightedSlice`; also fixed a stale `PromptsTest` assertion red since S14b's V2b prompt reword).
- Live run: 24/24 cells generated, 0 errors, batch JSON in `docs/test-results/`.

#### Not in scope / follow-ups
- The rare fetch-failure path still surfaces as "Overpass down" (shared runner stage string) — cosmetic, low priority.
- Attribution (Wikivoyage CC-BY-SA → About page): no About screen yet.
- District-slice data-variety + thread B (V5) remain queued.
