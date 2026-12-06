### Session 10 — Probe 3: Personas-as-domains stacked on 6-shape rotation, 6 anchors, live Overpass + OSM name normalisation

**Headline.** Third Phase 2 measurement probe. Three attention-domain personas (Watcher / Forager / Walker), stacked on a reduced 6-shape rotation (POSTCARD, LETTER, LIST, MOMENT, NOTEBOOK, STORY — CAPTION + QUICK_NOTE dropped after Session 9 review), across 6 anchors (the 4 from Probes 1+2 plus Edinburgh Old Town + Marrakech Medina), live Overpass with new English-first name normalisation. 216 generations → 69 picks (one (persona, cell) lost to Overpass HTTP 504 at Kawag j3). **Partial win with asymmetric bite + lexical displacement** — the two failure modes the Session 10 handover pre-named. **Watcher owns its signal in 23/23 cells. Forager 21/23. Walker only 7/23** because Walker's domain ("the day is a route") overlaps with the model's *default* mode (chronological menu-walking), so it can't discriminate against the baseline. The lexical attractor `air/atmosphere` *displaces* per persona (each persona produces it in its own voice) but doesn't shrink — every persona's coverage rises ≥70%. **New methodology principle:** a persona-as-domain lever bites IFF the domain contrasts against the model's baseline output mode; domains that overlap with default amplify the baseline rather than discriminate against it.

**Why this session matters for the writeup.** Probe 3 is the first probe that decouples persona from voice and tests persona as content discrimination instead. The Session 2-4 collapse to single-persona was a *retreat* from voice-coded personas because the model can't hold style registers at this scale. Probe 3 asks whether the model can hold *what to notice* — a coarser discrimination — and the answer is: yes for two-thirds of the personas, and even where it fails (Walker) the failure is *informative* (the model is already in Walker mode by default). The result feeds the methodology nucleus with a sharper rule than "personas don't work at 1B": they DO work, but only when the persona prompt is asymmetric against the model's default mode. The Gemma-family-deep hypothesis the handover pre-named also survives this probe — the dominant lexical attractor displaces but doesn't dissolve, two probes in a row.

---

#### Session shape (~3 hr including ~52 min batch wall-clock)

##### Pre-flight (~10 min)

Three checks plus one small cleanup:
- Branch up to date (Session 9 commit at HEAD).
- Pixel 8 emulator running with Gemma 4 E2B model file already at `/data/local/tmp/llm/gemma-4-E2B-it.litertlm`. No re-push needed.
- Overpass-api.de reachable (HTTP 200 status + a real POST returned 36KB of London amenities in <2s).
- Cleanup: dropped the stale `"Gemma 3 1B IT"` default on `BatchRunner.modelName` since the harness ran Gemma 4 E2B everywhere since Session 8 and every call site already passes the name explicitly. Compiler now enforces explicit choice for new runners.

##### Item 1 — OSM name normalisation (~50 min)

Added `displayName(tags)` to `OverpassClient.kt` with preference order `name:en → int_name → name`, followed by two pipeline stages:
- `stripLeadingCategoryPrefix` — strips a leading ALL-CAPS word that names the category we'd already prepend in `toMenuPhrase` (RESTAURANT / CAFE / PUB / BAR / BAKERY / MUSEUM / etc), but only if (a) it's all-uppercase ASCII, (b) there's something after it. Conservatively scoped — mixed-case "Cafe Olé" is left alone, "CAFE" alone passes through untouched, "BBC Studios" passes through because "BBC" isn't in the category set.
- `tameShoutyRuns` — `[A-Z]{4,}(?:'[A-Z]+)?` matches and title-cases. The `(?:'[A-Z]+)?` swallows the possessive cluster so "TONY'S DINER" → "Tony's Diner" not "Tony'S Diner". Short acronyms (≤3 chars: BBC, V&A) preserved.

The regex hit a subtle bug on first run — "TONY'S DINER" came out "Tony'S Diner" because the original `[A-Z]{4,}` matched "TONY" alone and the `'S` stayed as a single uppercase letter (1 char, doesn't meet the 4+ threshold). Fixed by extending to absorb a trailing possessive. Caught by test, fixed in 5 min.

`OverpassClientTest.kt`: 14 tests covering each documented fixture from the handover (Hebrew→English on Dung Gate / Burnt House, Japanese→English on Fuji Omuro Sengen Shrine, shouty Japanese RESTAURANT-prefix on いこい, shouty CAFE Bar Arsenale, BBC Studios preserved, TONY'S DINER tamed, Persian کافه ایران kept as-is when no name:en, and two end-to-end `toMenuPhrase` calls confirming `displayName` flows into the menu line correctly).

##### Item 2 — 6-shape rotation (~20 min)

`Prompts.kt` kept all 8 `MessageType` entries (for Probe 2 reproducibility and Session 11+ revisiting short-form). Added `PROBE3_SHAPES = [POSTCARD, LETTER, LIST, MOMENT, NOTEBOOK, STORY]` and `messageTypeForProbe3(a, j) = PROBE3_SHAPES[(a + 2j).mod(6)]`. Across 6×4 = 24 cells this lands each shape in exactly 4 cells with London-j0 preserved as POSTCARD baseline for cross-probe spot-checks. Added `PROMPT_STRATEGY_PERSONAS_AS_DOMAINS`.

Five `PromptsTest` additions: PROBE3_SHAPES excludes CAPTION + QUICK_NOTE, the rotation covers 6 shapes evenly, matches the handover's spot-check table (London-j0 POSTCARD, Edinburgh-j0 NOTEBOOK, Marrakech-j0 STORY, etc), and never returns CAPTION or QUICK_NOTE. Plus a regression that `MessageType.entries.size == 8` (the existing 8-shape `messageTypeFor` for Probe 2 reproducibility must stay intact).

##### Item 3 — Three persona-as-domain system instructions (~25 min)

Added `Persona.WATCHER / FORAGER / WALKER` to the enum (BASE kept for Probe 1/2 reproducibility — no `@Deprecated` annotation; it's still a valid persona, just not one Probe 3 uses). Factored the shared prompt frame into a `probe3Prompt(attentionParagraph: String)` helper so the three personas only differ in the one paragraph. Frame differs from BASE in three small ways: "notes" not "postcards" (shape-neutral), no catch-all "ordinary things" sentence (replaced by per-persona attention paragraph), "Begin directly" not "Begin directly with the postcard" (shape-neutral). All other framing (Pip really goes, real verbs of doing, pick from list, no introduction) preserved verbatim. Added `PROBE3_PERSONAS = [WATCHER, FORAGER, WALKER]`.

##### Item 4 — PROBE3_ANCHORS + probe3BatchRunner + UI button (~25 min)

`BatchRunner.kt`: `PROBE3_ANCHORS` list of 6 entries. The 4 existing anchors kept in the original order (so cross-probe cell-coord stability holds for London / Kawag / Jerusalem / Venice); Edinburgh Old Town and Marrakech Medina appended. Edinburgh's lat/lng/radius copied from the `UkAnchors.seed` list — already curated. Marrakech centred on Jemaa el-Fnaa with 1km jitter.

`HarnessActivity.kt`: cloned the `probe2BatchRunner` construction. The two non-default args are `anchors = PROBE3_ANCHORS`, `personas = PROBE3_PERSONAS`, `messageTypeFor = ::messageTypeForProbe3`, and `batchIdPrefix = "session-10-batch-probe-3-personas-as-domains"`. **Notably no `menuFetchSource` override** — runs against live Overpass with the default 30s cooldown.

`HarnessScreen.kt`: 5th button "Run Probe 3 (216, live, 6 anchors × 6 shapes × 3 personas)" added at the bottom of the column.

##### Item 5 — `reflex_pool_check.py --persona` filter (~15 min)

Added `--persona NAME` argument. Filters samples to one persona before grouping into cells. Crucially: changed the cell key from `(anchor, jitter)` to `(persona, anchor, jitter)` so that even *without* `--persona`, a multi-persona batch counts each persona's pick per cell rather than collapsing all 3 picks into one. For single-persona batches (Sessions 4-9, all "Pip") this preserves byte-identical output — verified by diffing against the saved Session 9 reflex file.

Mid-stream realised `postcards_from_batch.py` had the same single-persona assumption and would only show 1 pick per cell for Probe 3. Refactored it similarly: cell key includes persona, the legacy single-persona format is preserved when `len(matrix.personas) == 1`, the multi-persona format adds a `#### {persona}` subheading per pick under each (anchor, jitter) cell so the 3-way triple reads side-by-side. Also added a `— *postcard*` shape annotation to the picker-winner heading — small extra context useful for Probe 2+ batches. Verified the Session 9 batch still renders the same picks (different formatting, but the picks are stable).

##### Tests + build (~5 min)

Full test suite green: 89 → ~100 tests (added 5 Probe-3 rotation tests + 14 OverpassClient tests). APK assembled, installed.

##### Run + analysis (~70 min wall-clock)

Tapped "Run Probe 3 (216, live, 6 anchors × 6 shapes × 3 personas)" at 12:19:45 BST. Batch finished at 13:12:02 — **~52 min wall-clock**, on the high end of the handover's 45–55 min estimate. Live Overpass and the natural-area anchors (Kawag with 3km radius, Marrakech with 1km in a dense souk) made the Overpass leg of each cell slower than fixture replay, which is why this ran longer than Probe 2's 20 min.

One real failure: **Kawaguchiko j3 hit Overpass HTTP 504 after 3 retries** (the server was busy/timing out on the specific jittered coord). All 9 samples for that cell carry `error: { stage: "overpass" }`. The other 23/24 cells ran clean. Net: 207/216 raw samples → 69/72 picks (23 cells × 3 personas).

Analysis pipeline produced the standard four artefacts plus three per-persona reflex slices:
- `pattern_n_eval` — 0/207 raw catastrophic failures (same floor as Probes 1+2), 5/207 raw out-of-band (all STORY cells slightly under the 400w target). Pattern N drains to 0/69.
- `postcards_from_batch` — 1526-line markdown showing 3-way persona triples for all 23 cells.
- `reflex_pool_check` — aggregate + per-persona slices (Watcher / Forager / Walker).
- Custom signal-ownership analysis — for each cell, does each persona own its own signal-word density? This is the persona-fidelity quantification that lets us claim "Watcher 23/23, Forager 21/23, Walker 7/23."

Cell-by-cell qualitative review took ~25 min. The full per-cell fidelity table is in the [results doc](../../test-results/session-10-batch-probe-3-personas-as-domains-20260609-1211-results.md); the qualitative read is best illustrated by London-j1 POSTCARD where the same 10-item menu produced three visibly different days — a Watcher day of overheard pub talk, a Forager day of warm crust and cold metal, a Walker day of sloping pavements and winding-down streetlights.

#### Three findings worth carrying forward

**1. Persona-as-domain bites — asymmetrically.** Watcher and Forager own their respective signals in nearly every cell. Walker fails to discriminate because the model's default output mode IS Walker-shaped (chronological menu walking). This is the asymmetric failure mode the handover named, but it's *informative* asymmetry: it tells us that the lever bites IFF the persona's domain is *orthogonal* to the model's baseline mode. Walker isn't orthogonal; Watcher (people-foreground) and Forager (texture/taste) are.

**2. The dominant lexical attractor doesn't dissolve — it displaces per persona.** `air/atmosphere` survives at ≥70% coverage in every persona's slice (vs Probe 2's 50%), but the air-bearing sentences differ per persona ("the air was damp" / "the smell hung in the air" / "the air smelled like X"). The handover's pre-named **Gemma-family-deep hypothesis** survives this probe. We've now run two probes (Probe 2 + Probe 3) where input-side variation moved attractors but didn't dissolve them. That's two probes' worth of evidence that the residual reflex pool is small-LLM-prior-deep, possibly family-deep.

**3. OSM name normalisation worked at the live-Overpass interface.** Hebrew place names render as English where `name:en` exists ("Dung Gate", "Burnt House", "Al-Yaqoubi Mosque"). French-script Moroccan names came through clean. The two Japanese-only Kawag j4 names that survive ("葡萄屋kofuハナテラスcafé" and "山梨県産生乳使用ソフトクリームカフェ T's cafe") are the documented known limitation — OSM doesn't store transliteration for those POIs and we don't synthesize. Not a regression.

#### Open question carried into Session 11

Two finalist probes, both informed by these findings:

1. **Manufacturer-foundational model probe** (Gemini Nano via AICore on a Pixel 8 Pro). Direct test of the Gemma-family-deep hypothesis. If air/atmosphere persists across model families, the residual is small-LLM-deep, not Gemma-deep. If it shifts, the residual is family-specific. Either outcome is publishable and feeds the breakpoint argument the investigation is building toward.

2. **Replace Walker with a default-orthogonal domain** (Listener — sounds and rhythm; or Time-keeper — when, sequence, transitions). Tests whether the asymmetric bite is Walker-specific or a structural limit on persona-as-domain. Cheaper, lower information yield.

Probe 1 was a model-tier probe within the small-model regime; Probe 2 was a shape-rotation probe; Probe 3 was a persona-as-domain probe. The natural next escalation is **model family** — the manufacturer-foundational route. Drafted as the Session 11 direction in the handover.

#### Side tasks not done

- `BenchmarkParams` for real tokens/sec — the warning *"BenchmarkInfo unavailable: Failed to get benchmark info: INTERNAL: Benchmark is not enabled. Please make sure the BenchmarkParams is set in the EngineSettings"* shows up ~200 times per batch in logcat. Still 15 min of work to wire; still not blocking.
- Cell-level Pattern N picker logging — would let the batch JSON carry per-cell "why this won, why these lost." Still bookmarked, still ~30 min.

#### What got committed

Modified files:
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/OverpassClient.kt` — name normalisation pipeline.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Prompts.kt` — three new personas + 6-shape rotation function + new strategy label.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/BatchRunner.kt` — `PROBE3_ANCHORS`, modelName default dropped.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/HarnessActivity.kt` — probe3BatchRunner construction.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/HarnessScreen.kt` — 5th probe button.
- `androidApp/src/test/kotlin/uk/co/zlurgg/harness/OverpassClientTest.kt` — new, 14 tests.
- `androidApp/src/test/kotlin/uk/co/zlurgg/harness/PromptsTest.kt` — extended.
- `tools/reflex_pool_check.py` — `--persona` filter, persona-aware cell key.
- `tools/postcards_from_batch.py` — multi-persona output mode, shape annotation.

New artefacts:
- `docs/test-results/session-10-batch-probe-3-personas-as-domains-20260609-1211.json` (1.5 MB).
- `docs/test-results/session-10-batch-probe-3-personas-as-domains-20260609-1211-pattern-n.txt`.
- `docs/test-results/session-10-batch-probe-3-personas-as-domains-20260609-1211-postcards.md` (1526 lines).
- `docs/test-results/session-10-batch-probe-3-personas-as-domains-20260609-1211-reflex-all.txt`.
- `docs/test-results/session-10-batch-probe-3-personas-as-domains-20260609-1211-reflex-watcher.txt`.
- `docs/test-results/session-10-batch-probe-3-personas-as-domains-20260609-1211-reflex-forager.txt`.
- `docs/test-results/session-10-batch-probe-3-personas-as-domains-20260609-1211-reflex-walker.txt`.
- `docs/test-results/session-10-batch-probe-3-personas-as-domains-20260609-1211-results.md`.
- `docs/dev-logs/sessions/session-10-probe-3-personas-as-domains.md` (this file).
- `docs/handovers/session-11-manufacturer-foundational.md`.
