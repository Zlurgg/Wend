# Session 13.2 Handover — Probe 6: sampler variance + scorer-led selection

## What this session is

The structural-lever response to Session 13.1's seed-rotation finding. Probe 6 was already queued in the probe menu (per `investigation.md`) — Session 13.1 sharpens the design rationale: the model can reach the locale-distinctive output (kaba, エビスや, Aubaine, scone, St Stephen's Tavern, Trafalgar Square) under v8 prompts alone — single-shot generation just doesn't always roll into it. A multi-candidate runner with a distinctiveness scorer should lift those reliably.

Stays on **v8 prompts** (the post-13.0 canonical state) — holds the prompt-axis constant while measuring the framework-axis. Per principle #5: vary one axis at a time.

## Read first (in order)

1. **Session 13.1 dev log** ([`sessions/session-13.1-prompt-multi-seed-diagnostic.md`](../dev-logs/sessions/session-13.1-prompt-multi-seed-diagnostic.md)) — the seed-rotation evidence + provisional principle #23. Load-bearing context.
2. **Principles #1 + #3** in [`investigation.md`](../investigation.md) — the design rationale. Variance + selection beats prompt-fitting; framework matters more than prompt.
3. **`GatedClueCellRunner.kt`** — the existing single-shot runner. Probe 6 either extends this with a `candidatesPerCell` parameter or adds a sibling `MultiCandidateClueCellRunner`.
4. **`ClueCellScorer.kt`** — the existing observational scorer. Probe 6 adds a `DistinctivenessScorer` alongside it (don't conflate — the existing scorer is observational per #22; the new one is *selecting*, which is a different lever).

## Design decisions for sign-off

Six decisions to settle before coding. Each is named with a recommended default + the trade-off.

### 1. N candidates per cell

**Recommended: N=3.**

- N=1: current. Single-shot, no selection. ~55 min per batch.
- **N=3: ~2h45min per batch.** Three chances per cell at the distinctive word; covers the seed-rotation finding's full diagnostic space (2 seeds already showed 3 of 8 baseline-strong cells reachable across seeds).
- N=5: ~4h35min. Diminishing returns past N=3 for the named-anchor recovery case.

If N=3 produces obvious cells where 3/3 candidates miss the distinctive word (model isn't reaching there), the answer isn't N=5 — it's that the cell is at a different ceiling (model floor or prompt floor, not sampler reach). Probe 6's job is to surface that line cleanly.

### 2. Seed strategy

**Recommended: `seedOffset + cellIndex * N + candidateIndex`** (candidates for one cell live in contiguous seed range).

Cleaner for debugging — all 3 candidates for `London-j2 / FORAGER` are seeds `(seedOffset + cellIdx*3, +1, +2)`. Each cell's candidates are independently sampled; no cross-cell seed collision.

Gate seeds stay at the existing pattern (`gateSeedOffset + openerIdx * 10 + gatedLensIdx`) — gates aren't N-multipled; they fire once per cell as before.

### 3. Scorer composition

**Recommended: 4-axis observational composite, no slot-fill axis.**

Per principle #14 + #22 — multi-axis prevents single-signal noise from defeating the selection; observational (not enforcing) keeps it within the post-13.0 architecture; no slot-fill axis (per-lens content-string checks) avoids re-introducing the kind of hardcoded blocklist 13.0 deleted.

| Axis | Signal | Range | Rationale |
|---|---|---|---|
| (a) menu mentions | count of menu items mentioned in response (case-insensitive substring on menu items) | 0–3 (cap, normalised /3) | Constrained-RAG signal — does the candidate root in OSM ground truth? |
| (b1) non-Latin chars | 1 if response contains any CJK / Arabic / Hebrew / Devanagari / Thai / etc. character; else 0 | 0 or 1 | Strong Linguist signal; occasional Forager (エビスや) / Watcher signal |
| (b2) italic emphasis | 1 if response contains `*word*` markdown emphasis on any token; else 0 | 0 or 1 | Cheap proxy for "model thinks this is a foreign word" (e.g. `*kaba*`, `*sardine*`) |
| (c) proper nouns | count of capitalised words after sentence-initial position, minus menu-mention overlap | 0–4 (cap, normalised /4) | Captures named entities the model added beyond the menu (Aubaine, Trafalgar Square) |

**Composite: simple sum of normalised axes (max 4.0).** No weights — equal-axis weight is a starting point. Re-weight only if a probe surfaces consistent miss patterns.

### 4. Pick rule

**Recommended: max composite, tie-break by length (longer = more density proxy).**

If 2 candidates tie on composite, pick the longer response. If still tied, pick the lowest candidate-index (deterministic order from seed).

### 5. JSON schema

**Recommended: nested-candidates schema with backward-compat top-level `response_text`.**

```json
{
  "index": 0,
  "anchor_label": "Central London",
  "opener_cell_id": "London-j2",
  "lens": "FORAGER",
  "system_instruction": "...",
  "user_message": "...",
  "candidates": [
    {
      "candidate_index": 0,
      "seed": 864,
      "response_text": "...",
      "duration_ms": 8234,
      "tokens_per_sec": 14.2,
      "score": {
        "menu_mentions": 1,
        "non_latin_chars": false,
        "italic_emphasis": false,
        "proper_nouns": 2,
        "composite": 0.83
      }
    },
    { "candidate_index": 1, ... },
    { "candidate_index": 2, ... }
  ],
  "picked_candidate_index": 1,
  "response_text": "<copy of picked candidate's response_text>",
  "duration_ms": "<sum of all 3>",
  "lens_was_viable": true,
  "gate_response_text": "yes",
  "gate_duration_ms": 4123
}
```

The top-level `response_text` field keeps the rendering tools (`representative_run.py`, `clue_cell_narrative.py`) working without changes. The `candidates` array enables post-hoc qualitative read of "would I have picked differently?"

### 6. Strategy constant + runner shape

**Recommended: new sibling runner `MultiCandidateClueCellRunner`** — don't conflate with `GatedClueCellRunner`.

Rationale: the existing runner is the canonical single-shot path. Probe 6 introduces a different shape (N candidates per cell, scorer-led selection). Cleaner to have two runners than one with a `if (candidatesPerCell == 1) singleShot() else multiCandidate()` branch. Per [[feedback-engineering-bar]], the foundation code path is product-shaped — keep responsibilities focused.

The harness gets a new button: **`Run Probe 6 (48 × 3 candidates, distinctiveness selection)`** — fourth button in the live surface. Original Probe 5h button stays for regression-validation runs.

New strategy constant: `PROMPT_STRATEGY_CLUE_CELLS_V8_MULTI_CANDIDATE = "gemma4-e2b-temp08-clue-cells-v8-multi-candidate-n3"`.

## What stays the same

Per design decision #6 above:
- v8 prompts unchanged (CLUE_VOICE + lens prompts as committed).
- Gate logic unchanged (`LENS_VIABILITY_GATE` runs once per cell, deterministic).
- Existing `GatedClueCellRunner` preserved — Probe 5h runs from it untouched.
- Existing `ClueCellScorer` preserved — observational fields per #22 unchanged.
- The v4 opener fixture is the input.
- Tests for existing scorers + prompts unchanged.

## Implementation order

1. **`DistinctivenessScorer`** + unit tests (~30 min). Pure function from `(response: String, menu: List<String>)` → `DistinctivenessScore`. 4 axes computed independently. Composite computed last. Test each axis at boundary inputs.
2. **`MultiCandidateClueCellRunner`** (~45–60 min). Mirrors `GatedClueCellRunner`'s structure: same gate logic, same fixture iteration, but the inner generator loop becomes `for candidateIdx in 0 until N { generate(...) ; score(...) }` then pick the max.
3. **Batch JSON schema** — add `Candidate` + `DistinctivenessScore` data classes to `ClueBatch.kt`; update `MultiCandidateClueCellBatchResult` to hold the candidates array per cell.
4. **`HarnessActivity` + `HarnessScreen`** — instantiate the new runner; add the button. ~15 min.
5. **Strategy constant** — new `PROMPT_STRATEGY_CLUE_CELLS_V8_MULTI_CANDIDATE` in `Prompts.kt`. ~2 min.
6. **End-to-end test** — single-cell run on emulator to verify the schema + selection logic. ~5 min.
7. **Full Probe 6 batch run** — ~2h45min wall-clock on emulator.
8. **Render** — `representative_run.py` works as-is on the new schema (top-level `response_text` is preserved).
9. **Diagnostic comparison** — script comparing the 8 baseline-strong cells across {v8 single-shot seed-288} + {v8 single-shot seed-5288} + {Probe 6 N=3 picked}. Expected: Probe 6's picked candidate ≥ the better of the two single-shot seeds on cells where seed-rotation showed reachability.

Total implementation: ~2.5 hours of code + tests. Total session: ~5–6 hours including the batch run.

## What success looks like

**Strong success (Probe 6 stably lifts the named-anchor recovery):**

| Cell | Lens | v8 base seed-288 | v8 base seed-5288 | Probe 6 N=3 picked |
|---|---|---|---|---|
| Kawag-j1 | LINGUIST | "Japanese characters" | "faded blue writing" | ≥ "Japanese characters" or better |
| London-j2 | FORAGER | "scone" | (didn't test) | ≥ "scone" |
| Jerusalem-j1 | WATCHER | *kaba* | (didn't test) | ≥ *kaba* or another distinctive Eritrean/Levantine garment word |
| London-j4 | LINGUIST | "menu at Aubaine" | "menu at Aubaine" | ≥ "menu at Aubaine" |

**Weak success (Probe 6 reaches some but not all named anchors):**

3–5 of the 8 baseline-strong cells lift; 3–5 don't. Tells us where the model's reachable distribution genuinely ends — those cells need a different lever (prompt-axis, model-axis, or accept the floor).

**Failure (Probe 6 doesn't reach the named anchors any more often than single-shot):**

Would mean the named anchors don't live in the model's high-temperature distribution at all — the v8 baseline runs that produced them were genuinely just lucky. Provisional principle #23 would then strengthen to "framework lever also has a ceiling here" and the Q4 breakpoint conversation moves forward. Less likely given the seed-rotation evidence already showed 3 of 8 reachable across seeds.

## What this does NOT do

- **Does not change the prompt.** v8 is canonical; Probe 6 is a framework-only probe.
- **Does not introduce a new enforcing gate.** The distinctiveness scorer is *selecting* between candidates, not rejecting them. Picks the best; never reports "no good candidate."
- **Does not extend to opener cells.** v8 two-stage openers stay single-shot. Probe 6 is clue-cell-only. If Probe 6 lifts cleanly, the natural follow-up is "extend to opener stage 2 (writer)" — that's Probe 7 territory, not Probe 6.
- **Does not retire `GatedClueCellRunner`.** Probe 5h batches remain reproducible from the same code path.

## Failure modes pre-named

1. **Composite tie-fest.** If many candidates score 0 on all 4 axes, the picker degrades to "pick longest." Symptom: pick = candidate 0 or 2 (whichever has the most text), not necessarily the most distinctive. Mitigation: add a small constant to non-zero-score candidates' composite so any-signal beats no-signal cleanly.
2. **Sampler still doesn't reach.** N=3 isn't enough for the hardest cells (e.g. the cell where the model's prior strongly skews to "long dark robe" not "kaba"). Surface this by counting cells where 0/3 candidates score ≥ 0.5 on any axis; those are the model-floor cells.
3. **Italic-emphasis axis (b2) too sparse.** If 0/144 candidates fire (b2), the axis adds nothing. Drop it on the next iteration and re-balance to 3-axis composite. Test by counting non-zero (b2) hits after the first batch.
4. **Proper-noun axis (c) noisy.** If "I" / "And" / "But" at sentence-start aren't excluded properly, the count includes noise. Test fixture: a 3-sentence response containing one proper noun should score (c) = 1, not 3.

## What's NOT in scope

- Opener-stage multi-candidate (out of scope; Probe 7 territory).
- Picker re-weighting based on Probe 6 results (do that in a follow-up probe with explicit measurement, not during Probe 6 implementation).
- Modifying the v4 opener fixture.
- Modifying the gate logic.
- Adding new lenses or changing lens prompts.

## After Probe 6

- **If strong success:** lock the multi-candidate runner as canonical for clue cells; the v8 prompt + Probe 6 framework becomes the baseline for Session 13a (guess-game UI). The UI's clue-request button fires the multi-candidate runner under the hood; user sees only the picked response.
- **If weak success:** identify the model-floor cells, decide per-lens whether to (a) accept the floor, (b) re-attempt prompt change with N=3 evidence each time per #23, (c) escalate to hosted tier for affected lenses.
- **If failure:** Q4 breakpoint conversation moves forward; provisional principle #23 strengthens; revisit the test-bench design for what on-device can actually deliver.

## Decisions needed from you

For each of the 6 design decisions above, the table below summarises. Sign-off here unblocks coding.

| # | Decision | Recommended default | Alt to consider |
|---|---|---|---|
| 1 | N candidates per cell | **3** | 5 (longer runs, diminishing returns) |
| 2 | Seed strategy | **packed-by-cell** (`offset + cellIdx*N + candIdx`) | packed-by-run (less debuggable) |
| 3 | Scorer composition | **4-axis: menu / non-Latin / italic / proper-noun** | 3-axis (drop italic if sparse) |
| 4 | Pick rule | **max composite, tie-break by length** | weighted (later) |
| 5 | JSON schema | **nested-candidates with backward-compat top-level response_text** | flat-with-suffixes |
| 6 | Runner shape | **new `MultiCandidateClueCellRunner`** | extend existing with N param |
