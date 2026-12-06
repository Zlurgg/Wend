# Session 9 Handover — Probe 2: Message-type rotation

## What this session is

The second Phase 2 measurement probe. Session 8 ([Probe 1](session-8-probe-1-gemma-4-e2b.md)) cleared two of the three Session 6 reliability concerns (length-loops, `imagined`) and dropped the discard-required raw-failure rate from ~19% to 0%. **But every single Probe 1 picked postcard has the same structural beat** — place declaration → chronological menu walk → "long/busy day [+ tired]" closer. The model isn't just reaching for the same lexical pool; it's producing the same *shape* every time.

The deeper finding that surfaced in Session 8's review: **asking the same model the same question gets the same result**. "Postcard" is itself a learned shape in the model — a 150–300 word block with a greeting-like opener, a chronological body, a wistful sign-off. As long as we ask for "a postcard," that shape is the floor. Varying persona within the postcard frame, varying activities within the postcard frame, varying observation-attention within the postcard frame — none of these break the meta-attractor that is "postcard."

**Probe 2 asks:** does rotating *what kind of message Pip is sending* break the structural reflex — and does the lexical reflex pool come with it or fragment across shapes?

## The reframe that this probe operationalises

The three levers from [`project-1b-reflex-pool`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-1b-reflex-pool.md) were originally framed as attacks on lexical-pool homogeneity. Session 8's structural-reflex observation generalises them:

| Original framing | Generalised |
|---|---|
| Lever 1 — rotate observation categories | rotating **what to notice** within a fixed output shape |
| Lever 2 — personas-as-domains-of-attention | rotating **who is observing** within a fixed output shape |
| (newly named) **Lever 3' — message-type rotation** | rotating **what kind of message** Pip is sending — varies output *shape* itself |

Lever 1 and 2 both leave "postcard" as the constant; Lever 3' breaks the constant. Because so much of what Session 8's picks share (opener-place-declaration, chronological-menu-body, tired-day closer, atmospheric-vocabulary register) is induced by the "write a postcard" frame, varying the frame is the higher-leverage experiment. If message-type rotation moves the structural reflexes *and* the lexical pool follows it, the investigation has a single principle that explains both: **constant prompt elements crystallise in output at small-model scale; vary the input shape and the output shape varies.**

## Read first (in order)

1. [`docs/dev-logs/sessions/session-8-probe-1-gemma-4-e2b.md`](../dev-logs/sessions/session-8-probe-1-gemma-4-e2b.md) — Probe 1 details + the structural-reflex observation that motivates this probe.
2. [`docs/test-results/session-8-batch-probe-1-gemma-4-e2b-20260608-1437-postcards.md`](../test-results/session-8-batch-probe-1-gemma-4-e2b-20260608-1437-postcards.md) — read 4–5 picks side-by-side and see the structural beat for yourself. This is the artefact this probe is trying to break.
3. [`docs/test-results/session-8-batch-probe-1-gemma-4-e2b-20260608-1437-results.md`](../test-results/session-8-batch-probe-1-gemma-4-e2b-20260608-1437-results.md) — baseline reflex-pool and Pattern-N numbers Probe 2 compares against.
4. [`project-1b-reflex-pool`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-1b-reflex-pool.md) — updated post-Probe-1 with the generalisation.

## The probe — design

Add a `MessageType` rotation per cell. Same model (Gemma 4 E2B), same sampler, same single-persona system instruction, same fixture-replayed menus as Probe 1. **One variable**: the user message asks for a different message shape per cell.

### The eight message types

Chosen to span the space of "things Pip sends back from the day" — all addressed implicitly to the user (Pip's mini-me framing — see [CLAUDE.md "The conceit"](../../CLAUDE.md)). Never invents a third-party recipient. Length hints are *suggestions* embedded in the ask line, not enforced by the scorer (see Scorer adaptation below).

| # | Message type | Suggested length | Why this shape |
|---|---|---|---|
| 1 | **postcard** | 150–300 | The baseline. Kept so this probe has a direct cell-by-cell comparison against Probe 1 |
| 2 | **quick note from the road** | 60–100 | One beat, no day-arc, no closing reflex — tests whether removing the day-summary frame removes the tired-day closer |
| 3 | **letter** | 250–400 | The "letter" word alone signals greeting + multiple paragraphs + sign-off — but askLine deliberately omits a recipient so the model doesn't fake intimacy |
| 4 | **list of things I saw today** | 80–160 | Enumerated structure — should break chronological-menu-walking by exposing it as the default rather than the only option |
| 5 | **a single moment that stuck** | 100–180 | One scene, no enumeration, no day-arc — directly attacks the "I went to A then B then C" body reflex |
| 6 | **a page from my notebook** | 60–200 | Fragments, no full sentences, no transitions — strongest break from prose-postcard shape |
| 7 | **a photo caption** | 20–60 | One short sentence, present-tense — tests how short E2B will write before failing |
| 8 | **a tale of today's adventure** | 400–700 | Longer than anything we've measured before. Pure "Pip really goes" shape — full story arc. Doubles as an extended-length stress test (does the Session 6 length-loop attractor return on E2B at 600+ words?) |

### Rotation strategy

Deterministic per cell: `cellIdx = anchorIdx * jittersPerAnchor + jitterIdx`; `messageType = MessageType.entries[cellIdx % MessageType.entries.size]`. With 4 anchors × 4 jitters = 16 cells and 8 message types, each type covers exactly 2 cells. Spread evenly across anchors so London / Kawaguchiko / Jerusalem / Venice each see different message-type mixes.

**Within a cell, all 3 samples share the same message type** — variance comes from the sampler (varied seed). Pattern N picks across same-shape outputs; otherwise the picker would be comparing fundamentally incomparable artefacts.

### User message changes

The system instruction stays identical to Probe 1 (Pip is Pip — *character* is constant; what's rotating is what Pip is *writing*). The user message changes shape per cell:

**Current (Probe 1 user message):**
```
Today you are in {placeLabel}.

Around you:
- {menu item 1}
- ...

Pick what fits you and write a 150–300 word postcard about today. Pick something from the list above — do not invent places that are not on it.
```

**Probe 2 user message (parametrised by MessageType):**
```
Today you are in {placeLabel}.

Around you:
- {menu item 1}
- ...

{MessageType-specific ask line}
```

Where the MessageType-specific ask line is the postcard-style instruction adapted to each shape — e.g. for `LETTER` it would read `"Pick what fits you and write a 250–400 word letter back home about your day. Pick something from the list above — do not invent places that are not on it."` and for `LIST` it would read `"Pick what fits you and write a list of 5–8 things you saw or did today. Each item one short sentence. Pick from the list above — do not invent places that are not on it."`

The "do not invent places" guardrail stays in every ask line — it's the menu-grounding hook the scorer measures.

### Scorer adaptation

The current scorer rejects out-of-length-band as a soft penalty. With heterogeneous shape outputs, a fixed band is wrong:

- A 25-word `CAPTION` shouldn't be out-of-band; for that shape, 25 is correct.
- A 300-word `LETTER` shouldn't be out-of-band; for that shape, 300 is the middle.

Cleanest fix: **per-MessageType length band**, threaded through the scorer. Less clean fallback: **widen the global band to 20–700** for this probe, accepting that the band is a permissive backstop rather than a tight filter.

**Recommendation: widen the global band to 20–700 for Probe 2.** The data this probe is gathering is qualitative (shape variety) and structural (does the picked output match the asked shape?), not length-band precision. The 700 upper bound accommodates STORY's 400–700 ask without rejecting clean long outputs; the lower bound accommodates CAPTION's 20–60. A per-shape band is a foundation refactor worth doing — but *after* the probe tells us message-type rotation works. Keep the probe lean.

Pattern N still applies: loop / banned / menu-grounding are unchanged.

## Pre-flight (~5 min)

- **Branch:** `prototype-llm`. Pull latest.
- **Engine still loaded with Gemma 4 E2B** — `HarnessActivity.kt` `MODEL_PATH` still points at the E2B `.litertlm`.
- **Build:** `./gradlew :androidApp:testDebugUnitTest` green (Probe 1 left at 78 tests / 7 suites).

## Five items in order

### Item 1 — Add `MessageType` enum + rotation in `Prompts.kt` (~20 min)

```kotlin
// Session 9 / Probe 2 — message-type rotation. Each (anchor, jitter) cell asks for
// one of eight shapes; within a cell all 3 samples share the shape so Pattern N picks
// across same-shape outputs. Length hints are suggestions baked into askLine; the
// scorer's length band is widened globally for this probe (see Scorer.kt).
enum class MessageType(
    val label: String,
    val askLine: String,
) {
    POSTCARD(
        label = "postcard",
        askLine = "Pick what fits you and write a 150–300 word postcard about today. Pick something from the list above — do not invent places that are not on it.",
    ),
    QUICK_NOTE(
        label = "quick-note",
        askLine = "Pick what fits you and scribble a 60–100 word quick note from the road. One thought, no need for a full day-summary. Pick something from the list above — do not invent places that are not on it.",
    ),
    LETTER(
        label = "letter",
        askLine = "Pick what fits you and write a longer letter about today, 250–400 words. Pick something from the list above — do not invent places that are not on it.",
    ),
    LIST(
        label = "list",
        askLine = "Pick what fits you and write a list of 5–8 things you saw or did today. Each item one short sentence — no introduction, no conclusion. Pick from the list above — do not invent places that are not on it.",
    ),
    MOMENT(
        label = "moment",
        askLine = "Pick one thing from the list above and describe the single moment from today that stuck with you. 100–180 words. One scene, not a day-summary. Do not invent places that are not on the list.",
    ),
    NOTEBOOK(
        label = "notebook",
        askLine = "Pick what fits you and write a page from your notebook today — short fragments and half-sentences as you would scribble in the moment, 60–200 words total. Pick from the list above — do not invent places that are not on it.",
    ),
    CAPTION(
        label = "caption",
        askLine = "Pick one thing from the list above and write a one-sentence caption for a photo you sent today. 20–60 words. Present tense. Do not invent places that are not on the list.",
    ),
    STORY(
        label = "story",
        askLine = "Pick what fits you and write a long tale of today's adventure — 400–700 words. Walk through the day from start to finish, take your time with the details. Pick from the list above — do not invent places that are not on it.",
    ),
}

fun messageTypeFor(anchorIdx: Int, jittersPerAnchor: Int, jitterIdx: Int): MessageType {
    val cellIdx = anchorIdx * jittersPerAnchor + jitterIdx
    return MessageType.entries[cellIdx % MessageType.entries.size]
}

const val PROMPT_STRATEGY_MESSAGE_TYPES = "gemma4-e2b-temp08-message-type-rotation"
```

### Item 2 — Update `buildUserMessage` to accept a MessageType (~10 min)

Add an optional `messageType: MessageType = MessageType.POSTCARD` parameter. Use `messageType.askLine` for the closing instruction; default preserves Probe 1 behaviour exactly. Don't add a second function — *extend* `buildUserMessage`.

### Item 3 — Widen scorer length band globally + wire `probe2BatchRunner` (~25 min)

In the scorer, the length-band check should be loosened for this probe. Two implementation options:

- **(a) Cleanest:** parametrise `Score.withinLengthBand` so the band is passed in (e.g. `score(text, menu, lengthLo = 20, lengthHi = 450)`). Default args preserve current foundation behaviour. Probe 2 calls with the wider band.
- **(b) Quickest:** hard-code a wide band constant for this probe only, gated by a flag passed into `BatchRunner`. Less clean.

Go with (a). It's a parameter add, not a behaviour change. ~5 min plus 1 unit test confirming default behaviour unchanged.

`BatchRunner` already has the cell index threading from `anchors.forEachIndexed { anchorIdx, anchor -> ... }`. Thread `anchorIdx` and `jitterIdx` into `generateOne`, look up `messageType` there, and pass it into `buildUserMessage`. Also pass the wider band into the scorer.

```kotlin
val probe2BatchRunner = BatchRunner(
    engine = engine,
    overpass = overpass,
    modelPath = MODEL_PATH,
    menuFetchSource = FixtureReplayFetcher(fixture),
    batchIdPrefix = "session-9-batch-probe-2-message-types",
    modelName = MODEL_NAME,
    // New: per-cell rotation + relaxed length band for shape variety
    promptVariation = PromptVariation.MessageTypeRotation,
    scorerLengthBand = 20..700,
)
```

(`PromptVariation` is a sealed class with `None` as the Probe 1 default and `MessageTypeRotation` triggering the new behaviour. Keeps the `BatchRunner` constructor honest — probes opt in, defaults preserved.)

Add a fifth button to `HarnessScreen` — "Run Probe 2 (48, fixture)" — modelled on the Probe 1 button. Pass `promptStrategy = PROMPT_STRATEGY_MESSAGE_TYPES`.

### Item 4 — Run + analyse (~30 min)

Tap the new button on the emulator. Expect **~14 min wall-clock** — same matrix as Probe 1.

Standard analysis:
```sh
adb pull /sdcard/Android/data/uk.co.zlurgg/files/test-results/session-9-batch-probe-2-message-types-<timestamp>.json docs/test-results/
python3 tools/pattern_n_eval.py docs/test-results/session-9-batch-probe-2-message-types-<timestamp>.json | tee docs/test-results/session-9-batch-probe-2-message-types-<timestamp>-pattern-n.txt
python3 tools/postcards_from_batch.py docs/test-results/session-9-batch-probe-2-message-types-<timestamp>.json > docs/test-results/session-9-batch-probe-2-message-types-<timestamp>-postcards.md
python3 tools/reflex_pool_check.py docs/test-results/session-9-batch-probe-2-message-types-<timestamp>.json | tee docs/test-results/session-9-batch-probe-2-message-types-<timestamp>-reflex.txt
```

**Eyeball the postcards first.** For this probe the qualitative read matters more than the headline numbers. Spend ~10 min reading the 16 picks before opening the reflex-pool output. Questions to answer cell-by-cell:

- Does the picked output for a `LIST` cell actually look like a list, or did the model collapse it back into prose?
- Does the `MOMENT` cell pick one moment or does it sneak in a day-arc?
- Does the `CAPTION` cell get short, or does the model write a 200-word postcard regardless?
- Does the `LETTER` cell open with a greeting (`"Dear..."`)?
- Does the `NOTEBOOK` cell produce fragments or full sentences?
- Do the closers vary across shapes, or does "I am tired now" still appear in 12/16?

**Then** run `reflex_pool_check.py`. The reflex pool numbers should be interpreted *per shape* — `air/atmosphere` might be 6/16 overall but 4/4 in the `POSTCARD` + `WEATHER` cells. The cells are the unit; total counts are secondary.

### Item 5 — Results doc + dev log + Session 10 handover (~60 min)

`docs/test-results/session-9-batch-probe-2-message-types-<timestamp>-results.md` — structure as a **shape-fidelity table** plus the reflex-pool comparison:

| Cell | Anchor | Asked shape | Did the pick match the shape? | Length | Lexical pool? | Closing reflex? |
|---|---|---|---|---|---|---|

Followed by a comparison table:

| Category | Session 6 (1B) | Probe 1 (E2B postcard) | **Probe 2 (E2B mixed shapes)** | Movement |
|---|---|---|---|---|

`docs/dev-logs/sessions/session-9-probe-2-message-types.md` + one-line index update + `docs/handovers/session-10-<topic>.md` per the decision tree.

## Success criteria — what counts as a win

| Outcome | Shape fidelity | Reflex pool | Verdict | Session 10 |
|---|---|---|---|---|
| **Strong win** | ≥12/16 cells produce outputs that visibly match their asked shape (caption is short; list is enumerated; letter has greeting; notebook has fragments) | Lexical pool fragments across shapes; total mentions drop by ≥30%; closing reflex appears in <6/16 picks | "Asking for different shapes gets different shapes" is the methodology principle. Combined with Pattern N, this is a robust variety mechanism for narrative output at small-model scale. | **Persona-as-domains** (your original Session 10 idea, sharpened to Watcher / Forager / Walker) — stacks on top of message-type rotation, tests whether *who notices* adds independent variety beyond *what kind of message* |
| **Partial win** | 6–11/16 cells match their asked shape — some shapes work (caption, list?), others get collapsed back to postcard | Pool moves on some shapes but not others; closing reflex persists | Some message-types are model-tractable, others aren't. The methodology gains a per-shape map. | **Investigate the failures**: do shorter shapes get padded? Do non-prose shapes get prosified? Session 10 may dig into shape-specific prompt design before adding personas. |
| **No win** | <6/16 cells match their asked shape — model produces postcards regardless of ask | Pool unchanged or shifted into a new uniform pool | At E2B scale, "postcard" isn't a shape so much as the model's default narrative mode for this prompt class. Asking for other shapes doesn't break it. | **Persona-as-domains as Session 10** — different lever, same axis (input variation). If that also doesn't move things at E2B, the methodology document gains a real "limit of small-model variety" finding. |

## Verification — session is "done" when

- `MessageType` enum + rotation function present; `PROMPT_STRATEGY_MESSAGE_TYPES` const added.
- `buildUserMessage` accepts `messageType` with backward-compatible default; unit test confirms default produces Probe 1's exact text.
- `Score`/scorer accepts a length band parameter; unit test confirms default produces foundation behaviour.
- `probe2BatchRunner` constructed in `HarnessActivity`; "Run Probe 2" button in `HarnessScreen`.
- All foundation tests green (78+).
- Batch JSON pulled and the three analysis tools run.
- Hand-eyeballed shape-fidelity read across all 16 cells (the qualitative answer is the most important deliverable).
- Results doc with the shape-fidelity table populated and a decision tree for Session 10.
- Dev log + Session 10 handover written.

## What NOT to do this session

- **Don't change the model.** Same Gemma 4 E2B.
- **Don't change the system instruction.** Pip stays Pip; what rotates is the message-type ask, which is a user-message variation.
- **Don't introduce per-shape length bands.** The wider global band is the right scope for this probe. Per-shape bands become a foundation refactor *if* the probe shows message-type rotation works.
- **Don't add personas.** Stack-or-pivot decision goes to Session 10.
- **Don't add live Overpass calls.** Fixture replay only.
- **Don't rotate hints inside the postcard shape.** That probe (the original Session 9 plan) is superseded by this one.

## Side tasks (cheap, in scope if time permits)

Carried over from Probe 1's residual cleanup, all low priority:

1. **`BatchRunner.kt` conditional cooldown** — skip the 30s cooldown when `MenuFetchSource` is fixture-replay. ~10 min.
2. **`BenchmarkParams` in `GemmaEngine.kt`** so `tokens_per_sec` populates. ~15 min.

## If something blocks

- **Every shape produces a postcard anyway.** Strong "no win" signal — the lever doesn't bite at E2B. Capture verbatim: this is itself a publishable finding ("small-model output mode is sticky regardless of explicit shape request").
- **Pattern N fails on some shapes** — e.g. the picker rejects all 3 caption samples because they're 25 words and the scorer (somehow) still penalises that. Verify the wide-band wiring; this would be a Probe-2-implementation bug not a model finding.
- **STORY surfaces extended-length loop attractors.** Session 6 showed length is a loop attractor at 1B (80–150 → 150–300 was 5× the loop rate). Probe 1 showed E2B handles 150–300 fine. STORY at 400–700 is uncharted territory — if loops return at extended length on E2B, that's itself a useful finding ("length attractor survives the 1B → E2B scale jump at sufficient extension"). Pattern N will still filter; the cost is wasted wall-clock on doomed long generations.
- **A shape feels like the model is mocking it** (e.g. `NOTEBOOK` produces "**Fragment 1.** A thing. **Fragment 2.** Another thing." with literal labels). The model is treating the shape as a meta-instruction rather than internalising the form. Real possible failure mode; would be a great finding to write up.
- **A shape invents a faux recipient** (e.g. LETTER produces "Dear Sarah, ..." or STORY opens "I want to tell you about today, friend..."). Pip is the user's mini-me — no third-party recipients (see [CLAUDE.md "The conceit"](../../CLAUDE.md)). If this happens, note it in the results doc but don't add it to the hard-ban list mid-run; the askLines have been designed to avoid inviting it. If it appears anyway, it's a finding about how strongly the shape-words ("letter") carry conventional shape-context that the model fills in.

## After Session 9

The structural-reflex / lexical-pool finding has a real first data point against it. Either message-type rotation moves both (in which case Session 10 stacks personas-as-domains on top for combined variety, and the methodology has its principle), or it doesn't (and Session 10 tests personas as a different angle on the same problem, with the understanding that at E2B scale "postcard" may be deeper than learned-shape and into model-default-mode territory).

**Personas-as-domains for Session 10**, regardless of which Probe 2 outcome lands:

- **The Watcher** — notices people, conversations, faces
- **The Forager** — notices food, textures, things you can hold
- **The Walker** — notices movement, distance, the road bending

Each persona defined by *what they attend to* rather than how they sound. Drops the [`project-persona-voice-only`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-persona-voice-only.md) constraint *at E2B scale*, since Probe 1 showed E2B has more stylistic headroom than 1B. This is the user's original "bring back multiple personas" idea, sharpened to attack the structural beat from a different axis than message-type rotation does.

The investigation's writeup gains its first concrete methodology principle after Session 9 lands — possibly "constant prompt elements crystallise in output at small-model scale; vary the input shape and the output shape varies" if Probe 2 wins. If not, the writeup gets a different but equally valuable principle about small-model output-mode stickiness.
