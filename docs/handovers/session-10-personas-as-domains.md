# Session 10 Handover — Probe 3: Personas-as-domains stacked on 6-shape rotation, 6 anchors, OSM name normalisation

## What this session is

The third Phase 2 measurement probe. Probe 2 ([Session 9](../dev-logs/sessions/session-9-probe-2-message-types.md)) confirmed that varying the *shape* of message Pip writes moves the structural reflex on roughly half the cells and pulls the dominant lexical attractor (`air/atmosphere`) from 12/16 to 8/16 cells. But it doesn't dissolve attractors — `quiet/calm` rose to fill some of the gap. Probe 3 stacks a second input-side lever on top: **three personas defined by what they attend to rather than how they sound**, overlaid on a reduced 6-shape rotation across 6 anchors, asking whether two stacked input-shape variations are *additive* (each adds independent variety) or *redundant* (both reach for the same residual signal).

Four changes from the original Session 10 plan, all driven by Session 9 postcard review:

1. **CAPTION and QUICK_NOTE drop out of the rotation.** Sub-50-word outputs don't tell a story or give a feel of the place; at this length the constrained-RAG benefit dies because there's no room to walk the menu. Probe 2 picks like London-j3 (30w QUICK_NOTE: *"I walked from one place to another today. I saw the London Pride artwork…"*) read as reflex-filler, not as Pip's day. 6 shapes remain: POSTCARD, LETTER, LIST, MOMENT, NOTEBOOK, STORY.

2. **2 new anchors: Edinburgh Old Town + Marrakech Medina.** The 4 existing anchors (London, Kawag, Jerusalem, Venice) have been measured across Probes 1+2 — we know their reflex pools and can read cross-probe deltas cleanly. Adding Edinburgh tests whether London's behaviour generalises to other UK cities; adding Marrakech tests whether Jerusalem's Arabic-script handling repeats in a different Arabic-speaking context or was Jerusalem-specific. With live Overpass already in play (see change 4), the incremental cost is small (~10 min wall-clock). The Gemma-family-deep hypothesis predicts attractors reassert regardless of anchor — testing it on novel geographies makes the prediction sharper either way. 6 anchors × 4 jitters × 6 shapes also gives the rotation a **perfect 4-cells-per-shape spread** mathematically.

3. **OSM name normalisation.** Menus in Session 9 surfaced names like `שער האשפות`, `מוזיאון הבית השרוף`, `RESTAURANTいこי` directly into Pip's output. A postcard shouldn't read "I went to RESTAURANT今日は today." Prefer English names where OSM has `name:en`; fall back to the local name; strip shouty leading category prefixes; title-case runs of all-caps letters that aren't acronyms. Probe 3's Marrakech run is the strongest test of this — much of Morocco's OSM has both `name:en` and `name:fr` alongside the Arabic `name`.

4. **Live Overpass, not fixture replay.** The fixture only stores menu strings, not raw OSM tags — fixing the names requires fresh fetches. Cost: ~12 min extra wall-clock (24 cells × 30s cooldown + Overpass latency). Worth it. The Session 9 fixture stays available for any future regression run; this run captures a *new* fixture for Session 11+ to replay against.

**The composability question is still the deliverable.** If both persona-attention and shape-rotation add independent variety, the methodology gains its first concrete *composability* principle: input-side levers stack. If they're redundant, Probe 2's lexical-pool movement is the ceiling that any single input-axis variation can reach, and the next probes need a different axis (data injection, manufacturer-foundational model, model-family swap).

## The reframe Probe 2 leaves us with

Probe 2's finding sharpens [`project-1b-reflex-pool`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-1b-reflex-pool.md):

> Constant prompt elements crystallise in output across every axis the prompt is constant on. Varying input shape varies output shape *and* moves where the attractor lands, but does not break the attractor space at small-model scale.

Session 9 postcard review added a hypothesis worth pre-naming: **some of the residual reflex pool is Gemma-family-deep, not 1B-specific.** `air/atmosphere`, "the smell of [old stone / paper and water / dust]", chronological-menu-walk structure, "It was a busy/long day. I feel tired now" — these survived a model jump 1B → E2B *and* an 8-shape rotation. That signature is plausibly training-data deep, family-coded. If Probe 3 fails to move the lexical pool further, that's the falsification of input-side levers entirely; if it succeeds, the family-deep hypothesis is weakened. Either result is publishable.

The asymmetry Probe 3 puts pressure on:
- Probe 2's lever varied the **artefact** ("write a postcard / a list / a moment"). Result: half the cells produced visibly different artefacts; the dominant lexical attractor moved by ~33%.
- Probe 3's lever varies the **observer's domain of attention** ("you notice people / textures / motion"). The artefact ask stays whatever the 6-shape rotation lands on.
- If the lexical attractor moves *further* on top of Probe 2's movement, the levers are additive (different prompt constants → different output attractors).
- If the lexical attractor barely moves beyond Probe 2's floor, the levers are redundant (the residual attractor is something neither lever touches — Gemma-family deep, plausibly).

## Persona-as-domain — how to think about this lever

Earlier persona work (Sessions 2-3) tried to vary Pip's **voice**: Wanderer restless and comma-heavy, Diarist small and short-sentenced, Flâneur lingering, Eavesdropper narrating overheard talk. That failed because asking a 1B-2B model to hold a distinct *style register* across cells is asking for a fine-grained discrimination it isn't good at. All four personas converged to one diarist voice. That's why [`project-persona-voice-only`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-persona-voice-only.md) exists — "persona is voice-only" is actually a *retreat* from voice-as-discriminator down to "stylistic colouring after the model has done its work."

Persona-as-domain reframes the lever. Same plain-spoken Pip voice for all three personas — what changes is **what Pip's senses are tuned to**:

- **Watcher** — *people*. Faces, conversations overheard, what someone was carrying, who they were with. Menu items become the setting; humans move through it.
- **Forager** — *textures and food*. What Pip ate, drank, picked up, the smell or feel of materials, the weight of small objects. Pip notices the day through hands and mouth.
- **Walker** — *motion and distance*. The road bending, how long things took, transit, weather as it affected the walking. The day is a route; menu items are stops.

The bet: **a content filter is a coarser discrimination than a style filter, and the model can hold it where it can't hold voice.** Asking "describe this scene" then varying "what kind of detail to surface" maps directly onto the model's next-token distribution — the noun categories change ("the man in the linen jacket" vs "the dense wholemeal bread" vs "the road bending east") and the rest of the sentence trails them.

Concretely on the Venice-j2 menu (Osteria Ae Spezie, Fondazione Eni library, a bench, a notable tree, Bar Arsenale, two memorials):

- **Watcher** notices the woman alone at the Osteria reading a magazine, the man on the bench whistling, the children leaning their bikes against the tree
- **Forager** notices the bread coming warm in a basket at the Osteria, the worn smoothness of the bench wood, the bark of the tree (rough, flaking), the espresso at Bar Arsenale
- **Walker** notices the Osteria is two bridges from the library, the bench marks where you'd stop if you wanted to look back at the canal, the tree shades the route to Bar Arsenale, you take the long way past the memorial because the short way is flooded

Same menu, same Pip, different sensory category surfaced.

### Three failure modes worth pre-naming

So results-reading is clean on the day:

1. **Convergence** — at E2B scale, "what to notice" doesn't bite strongly enough; all three personas drift back to the same diarist-walks-through-menu structure with `air/atmosphere` intact. Probe 2's failure mode, just with personas instead of shapes.
2. **Displacement** — Gemma-family signature reasserts itself in a new register per persona. Watcher displaces `air` onto "the murmur of conversation"; Forager onto "the smell of bread"; Walker onto "the road bent east". Pool moves, doesn't shrink. This is the most likely outcome if the family-deep hypothesis is true.
3. **Asymmetric** — one persona breaks well, the others converge. Likely candidate: Walker breaks best because "movement and distance" maps onto verbs-of-doing the family already handles well; Watcher hardest because "noticing people" pulls toward conversational-recall territory 2B-ish models are flaky on.

**Why run this probe at all if family-deep is plausible** — it's the *cheap* input-side test. ~30 min wall-clock total, no infra, no model swap. If it works, methodology gains its first composability principle. If it partially works, we know the lever exists but stacks with diminishing returns. If it doesn't work, **we've cleanly ruled out the entire input-side axis** and the next probe (Gemini Nano, or Llama 3.2 3B, or hosted Llama 70B) gets a sharper argument for being necessary, not optional. Double-duty test.

## Read first (in order)

1. [Session 9 dev log](../dev-logs/sessions/session-9-probe-2-message-types.md) — Probe 2 details + the pushback-then-revise on the handover (the methodological lesson is worth keeping).
2. [Session 9 results doc](../test-results/session-9-batch-probe-2-message-types-20260608-1753-results.md) — per-cell shape-fidelity table + reflex-pool comparison. Probe 3 results compare directly against this.
3. [Session 9 postcards verbatim](../test-results/session-9-batch-probe-2-message-types-20260608-1753-postcards.md) — read 4-5 cells to internalise what "works" vs "doesn't say anything" looks like at this scale; informs both the 6-shape decision and the Gemma-family-deep hypothesis.
4. [`project-1b-reflex-pool`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-1b-reflex-pool.md) — updated principle.
5. [`project-persona-voice-only`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-persona-voice-only.md) — the constraint Probe 3 explicitly drops *at E2B scale*. Probe 1 showed E2B has stylistic headroom 1B did not; Probe 3 tests whether that headroom is enough to hold persona-as-domain consistently. Constraint should reactivate if Probe 3 shows attention-domain drift.

## The probe — design

Three personas defined by **what they attend to**, not how they sound. Each persona is a system instruction tweak; the user message (with 6-shape rotation) is unchanged. Per cell, all 3 samples share the same persona AND the same MessageType — Pattern N picks across same-persona-same-shape outputs so the comparison axis is clean.

### Persona slots

| Slot | Persona | Domain of attention |
|---|---|---|
| 1 | **Watcher** | People — faces, conversations, what people are wearing or carrying, who's with whom, snatches of dialogue overheard |
| 2 | **Forager** | Textures and food — what Pip ate, drank, touched, the smell or feel of materials, the weight of objects picked up |
| 3 | **Walker** | Movement and distance — the road bending, how long it took to get somewhere, the bus number, where Pip stood vs where Pip went next, weather as it affected the walking |

Each system instruction stays the structure of the existing single-persona Probe-2 prompt (small voice, plain-spoken, real actions, no fabricated places, no introduction) — only the "what to notice" paragraph changes.

### Anchors (6 — 4 existing + 2 new)

| # | Label | Lat | Lng | Jitter | Script / language | Status |
|---|---|---|---|---|---|---|
| 0 | Central London | 51.5074 | -0.1278 | 1.5 km | English / Latin | Probes 1+2 |
| 1 | Mt Fuji (Kawaguchiko) | 35.5024 | 138.7530 | 3.0 km | Japanese (CJK) | Probes 1+2 |
| 2 | Old City of Jerusalem | 31.7767 | 35.2345 | 0.5 km | Hebrew + Arabic + English | Probes 1+2 |
| 3 | Venice (San Marco) | 45.4341 | 12.3388 | 1.0 km | Italian / Latin | Probes 1+2 |
| 4 | **Edinburgh Old Town** | 55.9486 | -3.1903 | 1.2 km | English / Latin | **NEW** (in `UkAnchors.seed`) |
| 5 | **Marrakech Medina** | 31.6258 | -7.9892 | 1.0 km | Arabic + French | **NEW** (add to anchor list) |

The 4 existing anchors keep their order so anchor-index `(a, j)` mapping is consistent with Probe 2's results for direct comparison on the cells that overlap.

### Shape rotation (6 shapes, not 8)

| MessageType | Length band | Picker centre | Why kept |
|---|---|---|---|
| POSTCARD | 130–320 | 225 | The frame to compare against |
| LETTER | 220–450 | 335 | Collapsed in Probe 2; re-run under personas tests whether attention rescues it |
| LIST | 30–180 | 105 | Structural win in Probe 2 (Kawag-j4 numbered list) |
| MOMENT | 70–220 | 145 | Structural win in Probe 2 (Venice-j3 single-scene Teatro) |
| NOTEBOOK | 40–230 | 135 | Mixed in Probe 2; re-run with personas worth doing |
| STORY | 350–800 | 575 | Longest-form successes (Kawag-j1, Jerusalem-j2/j3, Venice-j4) |

Rotation: `(anchorIdx + 2 * jitterIdx) mod 6` over the 6-shape list above (in that order). Spread across the 6×4 anchor × jitter matrix:

|  | j=0 | j=1 | j=2 | j=3 |
|---|---|---|---|---|
| a=0 (London) | POSTCARD | LIST | NOTEBOOK | POSTCARD |
| a=1 (Kawag) | LETTER | MOMENT | STORY | LETTER |
| a=2 (Jerusalem) | LIST | NOTEBOOK | POSTCARD | LIST |
| a=3 (Venice) | MOMENT | STORY | LETTER | MOMENT |
| a=4 (Edinburgh) | NOTEBOOK | POSTCARD | LIST | NOTEBOOK |
| a=5 (Marrakech) | STORY | LETTER | MOMENT | STORY |

**Each shape lands in exactly 4 cells** — perfectly even spread at N=6 (which is why 6 anchors is mathematically the natural fit for the 6-shape rotation). Each anchor sees 3 distinct shapes (one shape repeats once per anchor).

### Matrix

| | Probe 1 | Probe 2 | **Probe 3** |
|---|---|---|---|
| Anchors | 4 | 4 | **6** |
| Jitters | 4 | 4 | 4 |
| Personas | 1 | 1 | **3** |
| Shapes per cell | 1 (POSTCARD) | rotated (8) | **rotated (6)** |
| Samples per (cell, persona) | 3 | 3 | 3 |
| Menu source | fixture | fixture | **live Overpass** |
| Total generations | 48 | 48 | **216** |

**216 generations** at ~5–7 s/sample on the Pixel 8 emulator ≈ **27–37 min generation**. Plus ~12 min Overpass overhead (24 cells × 30s cooldown + queries). **Total ~45–55 min wall-clock.**

Pattern N picks at the (anchor, jitter, persona) level: each cell has 3 samples; 24 cells × 3 personas = **72 picks total**. Each shape gets **12 picks across all personas** (4 cells × 3 personas), giving solid per-shape statistical power for shape-fidelity claims (vs Probe 2's 2 picks per shape, 1 persona).

### Persona rotation strategy

All 3 personas run against every cell — no rotation needed. The point is to compare *same cell, different attention* triples. Picker comparison stays within (anchor, jitter, persona) for the per-cell pick; cross-persona comparison happens in the results analysis.

This costs 3× the generations but gives a much cleaner statistical read than rotating personas across cells. With 144 gens at 5–7 s each, this is still tractable.

### Reflex-pool reading

The interesting comparisons are *per-persona* and *cross-persona*:

- Does the Watcher persona's reflex pool differ from the Forager's? If so, by how much?
- Are any reflex-pool entries *new* per persona (e.g. Forager pulls in "smell of X, weight of Y" that POSTCARD-only didn't show), or do all 3 personas converge on Probe 2's pool?
- Does any persona break the dominant `air/atmosphere` attractor below Probe 2's 8/16? If Watcher's coverage drops to 4/16 because it's busy noticing people instead, that's the additive-lever signal.

`reflex_pool_check.py` runs per batch — for Probe 3, it needs a `--persona` filter flag.

**Note on confound:** because Probe 3 uses live Overpass (not the Session 9 fixture), the menus differ from Probe 2. Reflex-pool comparison to Probe 2 stays valid for *prose-driven* attractors (`air`, `atmosphere`, `quiet`, `calm`, "It was a busy day") which aren't menu-correlated. Menu-correlated attractors (place names, specific menu items) will naturally shift just because the menus shifted — flag those in the results doc.

### Bands + scorer

No change to per-shape bands or picker centres — they're MessageType-keyed and that's still right. Personas don't affect length-band.

## Pre-flight (~10 min)

- **Branch:** `prototype-llm`. Pull latest (Session 9's commit lands first).
- **Engine still loaded with Gemma 4 E2B** — `MODEL_PATH` unchanged (`/data/local/tmp/llm/gemma-4-E2B-it.litertlm`).
- **Build:** `./gradlew :androidApp:testDebugUnitTest` green (Probe 2 left at 89 tests / 8 suites).
- **Network:** Overpass needs to be reachable. If `overpass-api.de` is being rate-limited or slow, fall back to fixture replay for *menus only* (apply name fix as a string-rewrite pass over the fixture cells) and accept that English-name preference can't be tested this session.
- **Tiny cleanup: make `modelName` a required `BatchRunner` parameter.** Currently `BatchRunner.kt:76` defines `private val modelName: String = "Gemma 3 1B IT"` as a default — stale since Session 8 swapped the engine to Gemma 4 E2B. Every existing call site (`session4BatchRunner`, `verifyBatchRunner`, `probe1BatchRunner`, `probe2BatchRunner` in `HarnessActivity.kt`) already passes `modelName = MODEL_NAME` explicitly, so the default is dead code — but misleading to read. Drop the `= "Gemma 3 1B IT"` so `modelName` is required. Compiler will enforce that any future runner makes the choice explicit (which is the right discipline now that we run more than one model). Verify all 4 existing call sites still compile (they will — they already pass it).

## Items in order

### Item 1 — OSM name normalisation (~45 min)

`androidApp/src/main/kotlin/uk/co/zlurgg/harness/OverpassClient.kt`. Change `toMenuPhrase()` to use a normalised `displayName(tags)` helper instead of raw `tags["name"]`:

```kotlin
internal fun displayName(tags: Map<String, String>): String? {
    val raw = (tags["name:en"] ?: tags["int_name"] ?: tags["name"])?.trim()?.takeIf { it.isNotEmpty() }
        ?: return null
    return raw
        .let(::stripLeadingCategoryPrefix)
        .let(::tameShoutyRuns)
        .trim()
        .takeIf { it.isNotEmpty() }
}

// "RESTAURANTいこい" → "いこい"; "CAFE Bar Arsenale" → "Bar Arsenale".
// Case-insensitive match of the prefix word; only strips when it duplicates the
// category we're already prepending in toMenuPhrase().
private fun stripLeadingCategoryPrefix(s: String): String { /* ... */ }

// Runs of 4+ uppercase ASCII letters → title-case. Preserves short acronyms
// (≤3 chars: BBC, V&A) and non-ASCII scripts.
private fun tameShoutyRuns(s: String): String { /* ... */ }
```

Acceptance — add `OverpassClientTest.kt` with fixtures pulled from Session 9's actual problem names:

| Input tags | Expected display |
|---|---|
| `name=שער האשפות, name:en=Dung Gate` | `Dung Gate` |
| `name=מוזיאון הבית השרוף, name:en=Burnt House Museum` | `Burnt House Museum` |
| `name=富士御室浅間神社, name:en=Fuji Omuro Sengen Shrine` | `Fuji Omuro Sengen Shrine` |
| `name=RESTAURANTいこい` (no name:en) | `いこい` |
| `name=CAFE Bar Arsenale` | `Bar Arsenale` |
| `name=The Kings Arms` | `The Kings Arms` (untouched) |
| `name=BBC Studios` | `BBC Studios` (acronym preserved) |
| `name=TONY'S DINER` | `Tony's Diner` |
| `name:en` absent, `name=کافه ایران` | `کافه ایران` (no transliteration → keep local; postcards in this case acknowledged as a limitation) |

Translation-in-parens is intentionally **out of scope** for this session: OSM doesn't store transliteration reliably (`name:transliteration` is sparse), and inventing romanisation locally adds a transliteration library or model call. The English-name preference covers ~90% of cases for our anchor list; flag this as a Session 11+ refinement if needed.

### Item 2 — Update MessageType rotation to 6 shapes (~20 min)

`Prompts.kt`:

- Keep the `MessageType` enum with all 8 entries (CAPTION/QUICK_NOTE stay defined; tests still need them, and Session 11+ might revisit short-form with a different prompting strategy).
- Add `PROBE3_SHAPES: List<MessageType> = listOf(POSTCARD, LETTER, LIST, MOMENT, NOTEBOOK, STORY)` (order matters — it's the rotation list).
- Replace the existing `messageTypeFor` *or* add a new `messageTypeForProbe3` that the Probe 3 runner uses (cleaner — leaves Probe 2 reproducible):

```kotlin
fun messageTypeForProbe3(anchorIdx: Int, jitterIdx: Int): MessageType =
    PROBE3_SHAPES[((anchorIdx + 2 * jitterIdx)).mod(PROBE3_SHAPES.size)]
```

- Update `PROMPT_STRATEGY_PERSONAS_AS_DOMAINS = "gemma4-e2b-temp08-6shape-rotation-personas-as-domains"`.

Test additions: extend `PromptsTest.kt` with:

- Probe 3 rotation covers all 6 shapes
- Each shape lands in expected (anchor, jitter) cells per the table above
- CAPTION and QUICK_NOTE never appear in Probe 3 rotation

### Item 3 — Add 3 persona system instructions (~25 min)

`Prompts.kt`:

- Add three persona entries: `WATCHER`, `FORAGER`, `WALKER`. Keep `BASE` for backward compat with Probe 2 reproduction; mark it `@Deprecated` if useful.
- Each persona's system instruction is the existing Probe-2-shaped system instruction with one paragraph rewritten:

```
You are Pip, a small companion who writes short first-person notes about where
you've been today. Pip really goes — never "imagined", "dreamed", or "in my head".

Your voice is small, plain-spoken, and present. You write in clear, lived-in
sentences. You can be warm, curious, or matter-of-fact as the day calls for it.

{PERSONA-SPECIFIC ATTENTION PARAGRAPH}

Open by naming where you went and what you did. Use real verbs of doing — went,
sat, climbed, ordered, picked up, asked, waited. Sensory details belong inside
those actions, not as the subject of them.

Pick from the list around you. Do not invent places that are not on it.

Begin directly. No introduction, no label.
```

Where the attention paragraph reads:
- Watcher: *"You notice people — their faces, what they are wearing, who they are with, what they say. You overhear conversations and remember snatches of dialogue. People are the foreground; places are the setting they move through."*
- Forager: *"You notice textures and food — what you ate, drank, held, the smell of materials, the weight of small objects you picked up. The world is something you taste and touch; observations begin from your hands and mouth."*
- Walker: *"You notice movement and distance — the road bending, how long it took to get somewhere, the bus or tram you took, the weather as it affected the walking. The day is a route; observations are stations along it."*

Add `PROBE3_PERSONAS = listOf(Persona.WATCHER, Persona.FORAGER, Persona.WALKER)`.

### Item 4 — Define Probe 3 anchor list + wire `probe3BatchRunner` + button (~25 min)

`BatchRunner.kt`: add a new `PROBE3_ANCHORS` list alongside `SESSION4_ANCHORS` (keep the old list intact for Probe 1/2 reproducibility):

```kotlin
val PROBE3_ANCHORS: List<Anchor> = listOf(
    Anchor("Central London", 51.5074, -0.1278, 1.5),
    Anchor("Mt Fuji (Kawaguchiko)", 35.5024, 138.7530, 3.0),
    Anchor("Old City of Jerusalem", 31.7767, 35.2345, 0.5),
    Anchor("Venice (San Marco)", 45.4341, 12.3388, 1.0),
    Anchor("Edinburgh Old Town", 55.9486, -3.1903, 1.2),  // new — matches UkAnchors.seed
    Anchor("Marrakech Medina", 31.6258, -7.9892, 1.0),    // new — Jemaa el-Fnaa centre
)
```

`HarnessActivity.kt`: clone the `probe2BatchRunner` construction with:

- `anchors = PROBE3_ANCHORS`
- `personas = PROBE3_PERSONAS`
- `messageTypeFor = ::messageTypeForProbe3`
- `menuFetchSource = LiveOverpassFetcher(...)` with the standard 30s cooldown (NOT FixtureReplayFetcher)
- `batchIdPrefix = "session-10-batch-probe-3-personas-as-domains"`

`HarnessScreen.kt`: fifth button "Run Probe 3 (216, live, 6 anchors × 6 shapes × 3 personas)" below the Probe 2 button.

### Item 5 — Filter flag in `reflex_pool_check.py` (~15 min)

Add `--persona NAME` argument that filters which `BatchSample`s are counted. Default = all (current behaviour). One extra `if persona and s.persona != persona: continue` line in the sample loop. Test by running against the Session 9 batch and confirming all-personas matches the current output.

### Item 6 — Run + analyse (~90 min)

Tap "Run Probe 3" on the emulator. Expect **~45–55 min wall-clock** (gen + Overpass overhead).

Standard analysis with persona splits:

```sh
adb pull /sdcard/Android/data/uk.co.zlurgg/files/test-results/session-10-batch-probe-3-personas-as-domains-<ts>.json docs/test-results/
python3 tools/pattern_n_eval.py docs/test-results/session-10-batch-probe-3-personas-as-domains-<ts>.json | tee docs/test-results/session-10-batch-probe-3-personas-as-domains-<ts>-pattern-n.txt
python3 tools/postcards_from_batch.py docs/test-results/session-10-batch-probe-3-personas-as-domains-<ts>.json > docs/test-results/session-10-batch-probe-3-personas-as-domains-<ts>-postcards.md
python3 tools/reflex_pool_check.py docs/test-results/session-10-batch-probe-3-personas-as-domains-<ts>.json | tee docs/test-results/session-10-batch-probe-3-personas-as-domains-<ts>-reflex-all.txt
python3 tools/reflex_pool_check.py --persona Watcher docs/test-results/session-10-batch-probe-3-personas-as-domains-<ts>.json | tee docs/test-results/session-10-batch-probe-3-personas-as-domains-<ts>-reflex-watcher.txt
python3 tools/reflex_pool_check.py --persona Forager docs/test-results/session-10-batch-probe-3-personas-as-domains-<ts>.json | tee docs/test-results/session-10-batch-probe-3-personas-as-domains-<ts>-reflex-forager.txt
python3 tools/reflex_pool_check.py --persona Walker docs/test-results/session-10-batch-probe-3-personas-as-domains-<ts>.json | tee docs/test-results/session-10-batch-probe-3-personas-as-domains-<ts>-reflex-walker.txt
```

**Eyeball the postcards first.** Spend ~20 min reading picks cell-by-cell, comparing the Watcher/Forager/Walker triples for each cell. Questions to answer:

- Does the Watcher persona actually surface people / conversations / faces that don't appear in the Forager or Walker outputs for the same cell?
- Does the Forager persona reach for textures / weights / smells that the others don't?
- Does the Walker persona's outputs differ in *structure* (route-shaped) from the others, or do they all share the same chronological-menu-walk?
- Are there cells where all 3 personas converge on near-identical output? Which cells?
- Did the name normalisation work? Scan for any remaining all-caps, non-Latin script that should have had an English alternative, leading category-word duplications. Note any miss as a Session 11 refinement.

Then run the per-persona reflex tools. The headline question: does any persona reduce the dominant attractor below Probe 2's 8/16 floor? Watch specifically for the **displacement** failure mode (attractor moves to a new register per persona but doesn't shrink) — that's the most likely outcome if the family-deep hypothesis is true.

### Item 7 — Results doc + dev log + Session 11 handover (~75 min)

`docs/test-results/session-10-batch-probe-3-personas-as-domains-<ts>-results.md` — structure as a **3-way persona-fidelity table** plus the cross-persona reflex comparison:

| Cell | Anchor | j | Shape | Watcher pick | Forager pick | Walker pick | Domain held? |
|---|---|---|---|---|---|---|---|

Followed by per-persona-vs-Probe-2 reflex tables. The composability question synthesises into a one-paragraph verdict naming which of the three failure modes (convergence / displacement / asymmetric) the data fits.

Also include a short **name-normalisation section** — before/after examples from the live menus, and an honest note about any cases the normaliser missed.

`docs/dev-logs/sessions/session-10-probe-3-personas-as-domains.md` + one-line index update + `docs/handovers/session-11-<topic>.md` per the decision tree below.

## Pre-shape decision tree — what counts as a win

| Outcome | Domain fidelity (qualitative read) | Reflex-pool movement vs Probe 2 | Failure mode | Verdict | Session 11 |
|---|---|---|---|---|---|
| **Strong win** | ≥10/16 cells produce 3 visibly-different outputs aligned with their personas | Dominant attractor drops below 6/16 in at least one persona; aggregate pool moves further than Probe 2 | none | Input-side levers **stack**. Methodology gains its first composability principle. | **Real-data injection** (Probe 5 — Open-Meteo weather): test whether *external data injection* is a third independent lever |
| **Partial win** | 5–9/16 cells show clear persona separation | Pool moves modestly beyond Probe 2 but no single persona dominates the break | asymmetric | One lever works; others diminishing returns. Methodology gains a *which-personas-bite* refinement | **Per-shape failure-mode probes** (why does LETTER collapse, why does NOTEBOOK self-label) — shift to surgical refinement |
| **Displacement** | Personas separate qualitatively, but each persona has its *own* attractor at similar density | Each persona's pool counts ≈ Probe 2 floor, but attractors are differently-worded per persona | displacement | Family-deep hypothesis confirmed. Input-side levers move attractors but can't dissolve them at this scale | **Manufacturer-foundational model probe** (Gemini Nano via AICore on a Pixel 8 Pro) — the next escalation if input-side variation has hit its ceiling |
| **No win** | <5/16 cells show persona separation; outputs near-identical across personas | Pool unchanged | convergence | The `project-persona-voice-only` constraint extends to attention-domain at E2B too. Input-side variation is exhausted as a lever | **Model-family escalation** (Llama 3.2 3B + manufacturer-foundational comparison) |

The **displacement** row is new vs the previous handover — Session 9 postcard review surfaced the Gemma-family-deep hypothesis, which is its own failure mode, distinct from "partial win" or "no win."

## Verification — session is "done" when

- `displayName()` helper lives in `OverpassClient.kt` with English preference + case fix + category-prefix strip.
- `OverpassClientTest.kt` exists with at least the 9 fixtures above, all green.
- `MessageType` enum keeps all 8 entries (backward compat); `PROBE3_SHAPES` list + `messageTypeForProbe3` rotation function added.
- `PROBE3_ANCHORS` list defined in `BatchRunner.kt` with 6 entries including Edinburgh + Marrakech.
- 3 persona system instructions live in `Prompts.kt` with clear domain-of-attention paragraphs.
- `PROBE3_PERSONAS` const + `PROMPT_STRATEGY_PERSONAS_AS_DOMAINS` const added.
- `probe3BatchRunner` constructed with **live Overpass** (not fixture); "Run Probe 3 (216, live, 6 anchors × 6 shapes × 3 personas)" button visible.
- `reflex_pool_check.py` accepts `--persona NAME`.
- All foundation tests green (≥89 + Item 1's OSM tests + Item 2's rotation tests).
- Batch JSON pulled; pattern_n_eval / postcards / reflex tools all run + per-persona slices saved.
- Hand-eyeballed 3-way persona comparison across at least 8 cells.
- Results doc with persona-fidelity table + name-normalisation before/after + failure-mode-named verdict + decision tree for Session 11.
- Dev log + Session 11 handover written.

## What NOT to do this session

- **Don't change the model.** Same Gemma 4 E2B.
- **Don't change the per-shape bands or centres.** Probe 2 calibrated those; they're MessageType-keyed.
- **Don't delete CAPTION/QUICK_NOTE from the enum.** They stay defined (tests reference them; Session 11+ might revisit short-form with a different prompt). Just exclude them from `PROBE3_SHAPES`.
- **Don't introduce per-persona reflex-pool *categories*.** Reusing Probe 1/2's categories keeps the comparison clean. If a persona surfaces a genuinely new category, note it in the results doc and add it for *Session 11*.
- **Don't conflate persona voice with persona attention.** Voice is what Probe 1/2 dropped (`project-persona-voice-only`). Attention is what Probe 3 adds. The system-instruction paragraph should describe *what to notice*, not *what tone*.
- **Don't run all three personas in one prompt.** Each system instruction is single-persona; the personas are samples-per-cell, not paragraph-per-output.
- **Don't try to add transliteration in parens.** OSM doesn't store it reliably; bolt-on transliteration is its own probe. Document it as a known limitation if a non-Latin name with no `name:en` lands in a Probe 3 menu.

## Side tasks (cheap, in scope if time permits)

Carried over from previous handovers, still all low priority:

1. **`BenchmarkParams` in `GemmaEngine.kt`** so `tokens_per_sec` populates. ~15 min. Probe 3 with its 144 generations is a good time for this — extra signal on real per-shape token rates.
2. **Cell-level Pattern N picker logging.** Currently the picker runs offline. Wiring `pickBestWithReasons` into the runner + writing `picker_log.jsonl` would let the batch JSON carry "why this won, why these lost" for every cell. ~30 min. Not blocking; nice to have for the methodology writeup.

## If something blocks

- **Overpass is rate-limited or slow.** Fall back to applying the case-fix as a string-rewrite over the Session 9 fixture menus (`tools/normalize_fixture_names.py` — write it inline, ~15 min). Accept that English-name preference can't be tested; flag it as Session 11 work. Mark in results doc that Probe 3 ran on the fixture, not live.
- **All three personas produce identical output for the same cell.** Convergence failure mode — strong "no win" signal. Publishable finding: "at E2B scale, system-prompt-level attention-domain shifts don't survive the postcard frame; persona-as-domain requires per-persona prompt restructuring (not just an attention paragraph)." Capture verbatim cell triples in the results doc.
- **Personas drift toward a single voice across cells.** Each persona was consistent at start of run but converges by sample 100+. The harness creates a fresh `Conversation` per sample (engine resets), so this *shouldn't* be possible. If it appears, it's a bug — instrument the conversation lifecycle log lines.
- **One persona produces visibly-different output, the other two converge.** Asymmetric — useful partial result. Document which persona separated and hypothesise why (likely the one whose attention paragraph used the most concrete sensory words).
- **`reflex_pool_check.py` `--persona` filter shows each persona has its own dominant attractor (not Probe 2's, but new ones per persona).** Displacement — write up which attractors moved where. This is the Gemma-family-deep result and is the most informative outcome for the breakpoint argument.
- **Name normalisation regresses an English-named menu.** E.g. "The Kings Arms" lands as "the kings arms" — title-case rule firing where it shouldn't. Fix the regex; add the bad case as a test fixture.

## After Session 10

The investigation gets one of three outcomes — each maps to a Session 11 direction:

- **Strong win** → real-data injection (Open-Meteo weather) tests a third input-side lever
- **Partial / asymmetric** → per-shape failure-mode probes (why LETTER and NOTEBOOK collapsed)
- **Displacement / no win** → manufacturer-foundational or model-family escalation (Gemini Nano via AICore, or Llama 3.2 3B)

All three feed the writeup with named, measurable conclusions. The principle-or-ceiling question is the substantive payload of Session 10. The Gemma-family-deep hypothesis becomes either falsified (if Probe 3 lands a strong win or partial win) or strengthened (displacement or no-win).

Investigation handover note: regardless of Probe 3's outcome, the methodology nucleus picks up at least one new candidate principle from Session 9 — **constant prompt elements crystallise; input-side variance moves attractors but doesn't dissolve them.** That principle goes into `docs/investigation.md`'s "What we know so far" list once Session 10 has confirmed-or-falsified its composability extension.
