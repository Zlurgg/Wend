# Session 5 Handover — Foundation, then feasibility probes

## What this branch is actually for

The `prototype-llm` branch is a **feasibility investigation**, not a product implementation. Wend the app is the test bench; the deliverables are *answers* to:

1. **Can a fully-offline on-device AI produce reliable narrative results?**
2. **How much refining does it take?** (and along which axis — model / data / prompt / framework)
3. **How reliable does it get?** (and is that ceiling acceptable for the use case?)
4. **Where's the breakpoint** where on-device stops being viable and a hosted model (Cloudflare Workers AI, Hugging Face Inference, etc.) becomes necessary?
5. **What's the user-device hardware floor** below which the answer becomes "no"?

Every session in this branch produces *data answering one or more of these questions*. Wend gets built well enough to be a credible test bench. Ship-readiness is a side effect, not a gate.

## The four refinement axes (user's framing)

1. **Model choice** — what model gives what quality at what size / speed / footprint
2. **Data / location API** — Overpass coverage, menu construction quality, anchor curation, retry behaviour
3. **Prompt** — system instruction, user-message framing, few-shot exemplars, anti-loop scaffolding
4. **Sanity-check framework** — scorer, picker, post-processor, cross-day signals, failure logging

Most probes live in one axis; some (real weather injection, hosted-model comparison) span two. Tracking which axis each probe tests is part of the writeup material.

## The work splits into two phases

**Phase 1 — Foundation** (this session, ~one session of work): build the sanity-check framework so that subsequent probes all measure on the same instrument. Without this, comparative experiments compare apples to oranges.

**Phase 2 — Probes** (one per session, post-foundation): controlled experiments answering specific research questions. Same matrix shape across all probes (4 anchors × 4 jitters × 1 persona × 3 samples = 48), each varying one thing, each producing a results doc directly comparable to the Session 4 baseline.

## Phase 1 — Foundation scope (in execution order)

### 1. Scorer patch — the sub-token loop fix (~30 min)

`Scorer.kt`'s 5-gram detection is fooled by hyphen-glued repetition (Session 4's Kawaguchiko "mura" loop — 1,243 reps that the scorer reported as `loop_detected=false`). Two complementary fixes:

- Add `-` to the punctuation trim set: `it.lowercase().trim(',', '.', '!', '?', ';', ':', '"', '\'', '-')`.
- Add a character-substring repetition check: flag if any 4-char alphanumeric substring appears > 50 times in the output. Cheap, catches the mura case decisively.

**Unit test** using the verbatim mura-loop text (extract from `docs/test-results/session-4-batch-20260605-1031.json` sample #16). Verify: with patch, `loop_detected=true`. Without, `loop_detected=false`. *Every subsequent "loops X/N" headline depends on this fix.*

### 2. Post-processor — deterministic transforms on the picked output (~60 min)

New file `PostProcessor.kt`:

- **Intro-leak strip** regex (case-insensitive): `^(Okay[,!]?\s*)?Here's my postcard:\s*` and `^Okay[,!]?\s*`.
- **Length trim to band ceiling**: if `wordCount > maxBand`, truncate at the last full sentence boundary (`. `, `! `, `? `) before the cap.
- **Sentence-ending sanity**: if the trimmed output ends mid-sentence (no terminal punctuation), append `…`.

Unit-tested. No model in the loop.

### 3. Picker in Kotlin + selection upgrades (~60 min)

Move the picker into Kotlin (currently only `tools/pattern_n_eval.py`). New `Picker.kt` or extend `Scorer.kt`. Same `pick_best` logic. Plus:

- **Anti-intro penalty in score, not exclusion** — a candidate that *only* failed the intro check shouldn't be dropped; it should be picked then regex-stripped by the post-processor.
- **Cross-day uniqueness signal** — if a candidate's first 3 words match any postcard from the last 5 days, penalise. Adds freshness without asking the model. Requires a small persistent ring buffer.

### 4. Retry-on-thin-menu + anchor validity (~45 min)

`Anchor` schema gains `valid: Boolean = true`. Add a retry layer above `OverpassClient`:

- If `buildMenu(elements).size < 5`, re-jitter and re-fetch (up to 3 attempts on the same anchor).
- If still < 5 after 3 attempts, return `AnchorExhausted(anchor)`. Caller marks `anchor.valid = false` (in-memory in harness; persisted in v1 product code) and selects another anchor.
- Run a probe batch with 8+ anchors to surface how often the re-roll path fires.

### 5. Length budget increase (~15 min)

Update `buildUserMessage`: ask for **150–300 word postcards**. Update Scorer's length band to **130–320** (slight overhang each side). Test with a 16-sample probe — if Venice bloats further, cap the prompt at 250.

### 6. Failure-log JSONL (~30 min)

`picker_log.jsonl` write whenever the picker discards a candidate:

```json
{
  "timestamp": "2026-06-...T...Z",
  "batch_id": "session-5-foundation-...",
  "anchor": "Central London",
  "sample_index": 4,
  "rejection_reasons": ["loop", "out_of_band"],
  "winner_index": 5,
  "winner_reasons": ["clean"]
}
```

Aggregate review tools come later. Just capture.

### 7. Foundation baseline batch (~30 min)

Re-run the Session 4 matrix (4 anchors × 4 jitters × 1 persona × 3 samples = 48) with the full foundation stack engaged. Save as `session-5-batch-foundation-<timestamp>.json`. Run `tools/pattern_n_eval.py`. **This is the reference every Phase 2 probe compares against.**

Capture in the batch: scorer-true-loop rate, intro-leak rate (raw and post-processed), length-band rate (raw and post-trim), retry-on-thin-menu rate.

### 8. Dev log + Session 6 handover (~30 min)

- `docs/dev-logs/sessions/session-5-foundation.md`. One-line index entry.
- Pick the first Phase 2 probe based on what the foundation baseline surfaced as most informative — see *Phase 2 probe menu* below.
- `docs/handovers/session-6-probe-<name>.md`.

## Phase 1 verification — foundation is "locked" when

- `Scorer.kt` patch + unit test covering the Kawaguchiko mura case.
- `PostProcessor.kt` with regex-strip + length-trim + sentence-sanity transforms, unit-tested.
- `Picker.kt` (or extension of `Scorer.kt`) matching `pattern_n_eval.py`, plus cross-day uniqueness + anti-intro penalty.
- Retry-on-thin-menu in `BatchRunner`; `Anchor` gets a `valid` field.
- Length band bumped (150–300 prompt, 130–320 scorer).
- `picker_log.jsonl` write armed.
- Foundation baseline batch JSON exists.

## Phase 2 — Probe menu (one per session, post-foundation)

Each probe varies exactly one thing against the foundation baseline. Same matrix shape; same scorer; same picker; same post-processor. Each produces a `session-N-batch-probe-<name>.md` results doc with raw and Pattern-N stats *directly comparable* to the foundation baseline.

| # | Probe | Research question | Axis | Effort |
|---|---|---|---|---|
| 1 | **Gemma 3 1B → Gemma 3 4B** | Does model size at the small-on-device end materially improve reliability + voice for narrative? At what wall-clock + footprint cost? | Model | ~1 session |
| 2 | **Hardware floor probe** | What's the minimum Android SoC that produces acceptable wall-clock for one postcard a day? | Cross-cutting (hardware) | ~1 session |
| 3 | **Hosted-model breakpoint probe** | What quality does the same matrix get from Llama 3.1 70B via Cloudflare Workers AI? What does that delta look like vs on-device 1B/4B? Where would on-device fail badly enough to require this? | Model + cross-cutting (offline-vs-hosted) | ~1 session |
| 4 | **Few-shot exemplars** | Does 1-2 hand-written exemplar postcards in the system prompt beat instruction-only at this scale? (Strongest known prompt-engineering lever we haven't used.) | Prompt | ~1 session |
| 5 | **Real weather injection** (Open-Meteo, free, no key) | Does grounding real-world inputs measurably reduce confabulation? | Data + Prompt | ~1 session |
| 6 | **Per-anchor `kind` hint** | Does structural framing in the user message produce measurable opening-line variety? | Prompt | ~0.5 session |
| 7 | **N=3 → N=9 candidates per cell** | How much does picker selection range matter? Diminishing returns past N=3? | Framework | ~0.5 session |
| 8 | **Llama 3.2 3B** (optional cross-vendor) | Does a non-Google small model produce noticeably different voice? Needed for iOS anyway. | Model | ~1.5 sessions (more integration) |

**Highest expected information yield first:**

- Probe 1 (model swap to Gemma 3 4B) — single biggest variable, lowest integration friction (same LiteRT-LM API + `.litertlm` format from `litert-community/Gemma3-4B-IT`).
- Probe 2 (hardware floor) — directly answers user research question #5. Run the same foundation batch on progressively weaker devices/AVD configs (Pixel 8 → Pixel 6 → mid-range emulator → SD7 Gen 3 → eventually finds where it falls over). Measures cold load + per-gen wall-clock.
- Probe 3 (hosted breakpoint) — directly answers user research question #4. Hit Cloudflare Workers AI with Llama 3.1 70B on the same 16 menus the foundation batch used; compare. Doesn't require building a real network architecture — just a script that hits the endpoint. Quantifies the "what would we get if we gave up offline" delta.

## On model swap (what changed since the previous draft)

The earlier handover said *"Evaluate Phi-3.5 mini"* as the fallback. That was wrong:

- **Phi-3.5 mini is not a recommended candidate** for narrative postcards. Phi is tuned for instructional / reasoning tasks; its prose is drier and more "AI assistant"-shaped than Gemma's. Likely a sideways move or worse, not an upgrade.
- **Primary candidate: Gemma 3 4B.** Same family, same `.litertlm` format, same `Engine`/`Conversation` API. The model file changes; almost nothing else does. ~2-2.5GB int4. Lowest-friction "is more parameters better?" experiment.
- **Secondary candidate: Llama 3.2 3B.** Stronger narrative voice out of the box (Meta's broader-web training distribution). Mature in llama.cpp — needed for iOS anyway. Doesn't run natively on LiteRT-LM; Android integration is a parallel path.
- **Manufacturer-shipped (Gemini Nano via AICore, Apple Foundation Models): rejected.** Restrict device coverage; kills the universal-offline value proposition.
- **Hosted (Llama 3.1 70B / Llama 3.3 70B via Cloudflare Workers AI, Mistral, DeepSeek): the *breakpoint comparison*, not a fallback.** Probe 3 quantifies what we'd gain by giving up offline-first, so we have a defensible answer to *"why didn't you just use a hosted model?"* in the writeup.

## On the offline-first framing — why it changes which costs matter

The investigation premise is fully offline + private. That reframes trade-offs:

- **Download size** (1B's 600MB vs 4B's ~2.5GB): was "store conversion risk"; now "fine, the value prop is no-data-leaves-the-phone."
- **Inference wall-clock** (5s on 1B vs ~20s on 4B): was "user UX problem"; now "Pip is genuinely exploring; longer wait is *more* convincing not less."
- **Memory footprint**: still real (some devices hard-cap), bias shifts up.
- **Battery**: one generation a day is negligible regardless of model size.

This means Probe 1 (4B model swap) and Probe 8 (Llama 3.2 3B) become *worth running on principle*, not just as fallbacks.

## Out of scope (deferred or rejected)

- **iOS llama.cpp bring-up.** Pure scope. Probe 8 may surface what we need for iOS, but the bring-up itself is its own thread.
- **Preference profile (Pattern 2 extraction).** Comes after narrative quality probes plateau.
- **Mystery toggle UI, share-card affordance, image generation.** v1.x.
- **Nominatim reverse-geocoding, anchor list expansion to 50–100, crash reporting, analytics, store assets.** Build-the-app concerns, not investigation concerns.
- **Streaming + early-stop on loop detection.** Saves wall-clock (the 74s mura time) but adds GemmaEngine complexity. Revisit if the model-swap probe shows the bigger model still loops.
- **User-trainable picker / online learning.** Data won't accumulate fast enough to matter at this scale.

## Files to read first (in order)

1. `docs/test-results/session-4-batch-20260605-1031-results.md` — the data driving Phase 1.
2. `docs/dev-logs/sessions/session-4-pattern-n.md` — the conversation that locked the architecture.
3. The `project-feasibility-investigation` memory — the branch's purpose.
4. `CLAUDE.md` — workflow, Persona discipline (paused at one persona), tonal note.
5. `docs/notes/on-device-ai-notes.md` — model landscape, prompt patterns, LiteRT-LM 0.12.0 API surface.
6. `docs/specs/wend-v1.md` — the product spec the investigation uses as a test bench. (Note: *Personas* section says "4–5 presets"; we paused at 1 in Session 4 — the spec may or may not update post-investigation, depending on the verdict.)
7. Source files: `Scorer.kt`, `BatchRunner.kt`, `OverpassClient.kt`, `GemmaEngine.kt`, `Prompts.kt`, `tools/pattern_n_eval.py`.

## Patterns to apply (CLAUDE.md, restated)

- **Pip really goes** — prompt rule preserved across all probes.
- **Persona = voice only** — paused at one persona; the principle still applies if a probe re-introduces variety.
- **Action-first postcards** — preserved verbatim through the bumped-length prompt.
- **Engineering bar shifts up** for the foundation code path (`Scorer.kt`, `Picker.kt`, `PostProcessor.kt`) — every probe runs on it, so test coverage matters. The batch runner stays throwaway-shaped.
- **Session separation** — Phase 1 is foundation; Phase 2 is probes. Don't mix. A foundation session does *not* simultaneously run a model-swap probe.

## Verification — session is "done" when

- Phase 1 foundation items 1-7 complete (see *Phase 1 verification* checklist above).
- Foundation baseline batch exists and is comparable in shape to the Session 4 batch.
- Dev log entry written for Session 5.
- Session 6 handover picks one of the Phase 2 probes (recommended first: Probe 1 model swap, Probe 2 hardware floor, or Probe 3 hosted breakpoint).

---

**Note to the agent picking this up:** This is a foundation session, not a probe session. The temptation will be to also run the first probe in the same session — resist. Mixing foundation work with the first probe pollutes the measurement (you can't tell whether observed quality changes came from the patched scorer or from the new variable). The probe runs in Session 6 against a *recorded baseline* taken with the foundation stack.
