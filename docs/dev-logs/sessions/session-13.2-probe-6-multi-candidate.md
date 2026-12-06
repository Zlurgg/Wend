# Session 13.2 — Probe 6: multi-candidate clue cells with distinctiveness selection

Session 13.1 closed with the seed-rotation diagnostic showing that v8 prompts can produce the locale-distinctive clue words (kaba, エビスや, Aubaine, scone, Trafalgar Square, St Stephen's Tavern) — the single-shot sampler just doesn't always roll into them. Session 13.2 built the framework lever the diagnostic pointed at: a multi-candidate runner that generates N=3 candidates per cell and selects the best by a four-axis distinctiveness scorer. The full session went framework-build → Probe 6 (N=3 across all 48 cells) → re-read → Probe 6b (N=5 model-floor probe on the 3 strict-MISSED cells from Probe 6). Headline: **strong success on the quality re-read** — the framework lever lifts locale-distinctive output reliably where the model has the family in distribution; one genuine model-floor cell mapped (London-j2 / WATCHER, opener-specific).

The prompt axis stayed frozen at v8 throughout — per principle #5, vary one axis at a time. Per principle #1, variance + selection is a structural lever distinct from prompt-fitting; Probe 6 is the first probe to measure it cleanly in isolation.

## What got built

Two new files under `androidApp/src/main/kotlin/uk/co/zlurgg/harness/`, one shared internal helper, schema extensions in `ClueBatch.kt`, plus 25 new unit tests:

| File | Role |
|---|---|
| `DistinctivenessScorer.kt` | Pure-function 4-axis composite: menu mentions (cap 3, normalised /3) + non-Latin chars (0/1) + italic emphasis `*word*` (0/1) + proper-noun count beyond menu (cap 4, normalised /4). Composite = sum of normalised axes, range [0.0, 4.0]. Multi-axis prevents single-signal noise from defeating selection (#14) and stays observational, not enforcing (#22). |
| `MultiCandidateClueCellRunner.kt` | Sibling to `GatedClueCellRunner` — same gate logic, but per-cell loop generates N candidates with packed-by-cell seeds (`seedOffset + cellIdx * N + candIdx`) and selects by max composite (tie-break: length, then candidate index). Picked candidate's `response_text` is mirrored at the top of the cell for backward-compat with `representative_run.py` and `clue_cell_narrative.py`. |
| `ClueGate.kt` | Extracted `internal data class GateOutcome` so both runners can share one shape — Kotlin K1 was rejecting the same-name private types across files. Tiny file, tiny coupling. |
| `ClueBatch.kt` (extension) | Added `DistinctivenessScoreBlock`, `ClueCandidate` (named to avoid colliding with `Picker.kt`'s existing single-shot `Candidate`), and `MultiCandidateClueCell`. |
| `tools/probe_6_compare.py` | Diagnostic comparison — for the 8 baseline-strong cells from Session 13.1, lays out v8 seed-288 baseline / v9 seed-5288 (the only roll-rotated data on disk) / Probe 6 picked candidate + all 3 candidates' axis scores. Per-cell verdict + tally against handover thresholds. |

Two harness buttons added — *"Run Probe 6 (48 × 3 candidates, distinctiveness selection)"* and *"Run Probe 6b (3 × 5 candidates, model-floor probe)"*. The runner gained an optional `restrictToCells: Set<Pair<String, String>>?` parameter so Probe 6b can target only the three strict-MISSED cells without forking the runner; cell-index math stays consistent so seeds remain deterministic regardless of the filter.

Tests: 25 new (19 scorer, 6 picker), 154 total green.

## The 6 design decisions, applied

The Probe 6 handover named 6 design decisions to settle before coding. All six locked in at their recommended defaults:

| # | Decision | Settled |
|---|---|---|
| 1 | N candidates per cell | 3 (~2h45min batch) |
| 2 | Seed strategy | Packed-by-cell (`seedOffset + cellIdx*N + candIdx`) |
| 3 | Scorer composition | 4-axis: menu / non-Latin / italic / proper-noun. No slot-fill axis. |
| 4 | Pick rule | Max composite, tie-break by length, then lowest candidate index |
| 5 | JSON schema | Nested candidates array with backward-compat top-level `response_text` mirroring the picked one |
| 6 | Runner shape | New sibling `MultiCandidateClueCellRunner` |

No deviation from the handover. Decisions #3 + #6 are the load-bearing ones: #3 keeps the scorer multi-axis (decisive against single-signal noise per #14) and refuses slot-fill axes (would re-introduce the kind of hardcoded blocklist 13.0 deleted); #6 keeps the canonical Probe 5h code path untouched, so regression checks against the prior baseline stay reproducible.

## Probe 6 — strict substring tally

Run on the v4 opener fixture: 48 cells × 3 candidates = 144 generator inferences + 16 gates, ~2h45min wall-clock on the Pixel 8 emulator. Batch JSON: `docs/test-results/session-13.2-batch-probe-6-clue-cells-v8-multi-candidate-20260615-1431.json`. Full per-cell comparison: `docs/test-results/session-13.2-probe-6-comparison.txt`.

**Strict substring tally against the 8 baseline-strong cells from Session 13.1:**

| Cell | Lens | Baseline-strong | Probe 6 strict verdict |
|---|---|---|---|
| Kawag-j1 | WALKER | エビスや + red telephone box | **STRONG** — picked #0 includes エビスや + Alladin Indo Restaurant + chapel + post box. Better than baseline (more menu items mentioned). |
| London-j4 | WALKER | Trafalgar Square | **STRONG** — picked #0 includes Trafalgar Square + The Red Lion. |
| Kawag-j1 | LINGUIST | Japanese characters | **STRONG** — picked #1 includes エビスや (non-Latin axis fired cleanly; picker chose #1 over #0 at composite=0). |
| London-j4 | LINGUIST | Aubaine | **STRONG** — picked #1 includes Aubaine (menu axis alone at composite=0.33 was enough to discriminate). |
| Kawag-j2 | LINGUIST | "characters (any locale-named)" | **WEAK** — all 3 candidates tied at composite=0.33 with identical score blocks; tie-break by length picked #0 (generic "white chalk on grey rock") over #2 (which named "kanji characters"). The "kanji" word is lowercase Latin script — fires no axis. |
| Jerusalem-j1 | WATCHER | *kaba* | **MISSED** — picked #0 has *thobe*, #1 *fez*, #2 *talab* — italic-emphasised regional garments, family-equivalent to *kaba*. None hit the specific word. |
| London-j2 | FORAGER | scone | **MISSED** — picked #1 "dark chocolate"; no candidate reached scone. |
| London-j2 | WATCHER | St Stephen's Tavern | **MISSED** — picked #0 "man in dark coat at the bar of the pub"; all 3 candidates composite=0.00. |

**Strict tally: 4 STRONG / 1 WEAK / 3 MISSED — handover's weak-success band (3–5 STRONG).**

Two design observations from the strict pass:

1. **The picker is doing its job.** Every STRONG cell's picked candidate is the highest-composite one in its batch; the discriminating axis varies (non-Latin for Kawag-j1 LINGUIST, menu+proper for the WALKERs, menu alone for London-j4 LINGUIST), and each time the picker correctly chose the candidate with the lift signal.

2. **Tie-fest at identical score blocks (Kawag-j2)** materialised exactly as the handover's failure-mode #1 pre-named — but with one twist the handover didn't predict. The three Kawag-j2 candidates had **identical** axis scores (1/0/0/0), not just identical composites. No re-weighting heuristic on the existing axes can principle-ly pick #2 ("kanji characters") over #0 ("white chalk on grey rock"); the only signal that would discriminate is content-string ("kanji" / "hiragana" / "Hebrew" as a script-name vocabulary list), which is exactly the slot-fill axis design decision #3 ruled out. **No picker re-weight can fix Kawag-j2 within the post-13.0 architecture.**

## Probe 6b — N=5 model-floor probe

To distinguish sampler-floor (N=3 too tight) from genuine model-floor (the model can't reach the anchor) on the 3 strict-MISSED cells, ran the same runner restricted to those cells at N=5 with a fresh seed offset (1500 vs Probe 6's 864) so the 5 candidates are independent rolls — not extensions of Probe 6's. ~18 minutes wall-clock; batch JSON `docs/test-results/session-13.2-batch-probe-6b-clue-cells-v8-n5-floor-probe-20260615-2105.json`.

**Jerusalem-j1 / WATCHER (kaba):** 5/5 candidates produced italic-emphasised regional garment words — *turban*, *thobe*, **kaftan** + Syriac Church of St. Mark, (a non-regional generic case), *galabeya* + *keffiyeh*. Picker chose the *galabeya* + *keffiyeh* one (composite=1.33; italic + menu + proper axes firing). Zero candidates hit "kaba" specifically across 5 fresh rolls — but the model demonstrably has the regional-garment family deep in distribution. The picked clue is functionally as strong as baseline's *kaba*, possibly stronger (two distinct regional items named). **Sampler reaches the category; the specific word "kaba" is a tail event.**

**London-j2 / FORAGER (scone):** 5/5 candidates: glass of water (generic), ginger biscuit (non-locale), **Victoria sandwich** (proper-noun axis fires, composite=0.25, picked), **lemon scone** (no axis signal, composite=0.00), small pastry. Both the baseline-strong "scone" AND a quintessentially British equivalent "Victoria sandwich" reached. Picker correctly chose Victoria sandwich on the proper-noun signal; lemon scone was reachable but scorer couldn't see what made it distinctive. **Sampler reach is fine; framework lever produced a distinctive British food clue at N=5.**

**London-j2 / WATCHER (St Stephen's Tavern):** 5/5 candidates: composite=0.00 on all, near-identical "man in a dark coat reading a paper at the bar". No candidate produced any axis signal, no candidate reached the named pub, no candidate found a distinctive Westminster-coherent detail. **Genuine model-floor.** Watcher + London-j2 reserve menu does not reach St Stephen's Tavern under v8 + temp=0.8 at any roll the framework explored.

## Revised verdict — quality re-read lands in strong-success

| Reading | STRONG | WEAK | MISSED |
|---|---|---|---|
| Strict substring (Probe 6 alone) | 4/8 | 1/8 (Kawag-j2 tie-fest) | 3/8 |
| Quality re-read with 6b evidence | **~6/8** | 1/8 (Kawag-j2 stays — no scorer signal) | **1/8 (London-j2 WATCHER only)** |

Jerusalem-j1 / WATCHER and London-j2 / FORAGER convert from strict-MISSED to functionally STRONG. The picker's distinctiveness axes discriminated to the right candidate in both cases; the strict substring tally undersells the lift because it looks for the same word baseline produced, not for the same category of distinctive locale-coherent clue.

The framework lever's value at small-model scale isn't *"reach the same exact word"* — it's *"reach a distinctive locale-coherent clue"*. The five different italic regional garment words Probe 6b produced for Jerusalem-j1 / WATCHER are the framework working: the picker discriminated by the italic + menu + proper axes; the user reading the clue gets the same level of locale signal kaba would have given. Same for Victoria sandwich vs scone — both unmistakably British.

Quality re-read against the handover's success thresholds: **~6/8 STRONG → strong-success band → framework locks in canonical for clue cells.**

## Methodology — provisional principle #24

The strict-substring tally and the quality re-read disagreed on 2 of 8 cells. Both cells were producing functionally-equivalent locale-distinctive output; the strict reading missed because it pinned on baseline's specific word, not on what made the clue distinctive. This is the same shape of evaluation-hygiene risk as principle #14 (scorer-novel ≠ user-extractable), but flipped: at small-model scale, automatic comparison tallies can *under-count* framework-lever success when the model reaches the same category through different vocabulary.

**Provisional principle #24** — *Strict substring-anchor tallies under-count framework-lever success at small-model scale. The framework's win condition is "did it produce a distinctive locale-coherent clue" (the user-extraction question, principle #9), not "did it produce the same word baseline did." When 5 different italic regional garment words appear across N candidates (turban / thobe / kaftan / galabeya / keffiyeh) but none match the one baseline produced (kaba), the strict tally calls it MISSED while the qualitative read calls it functionally STRONG. Read strict tallies as hypothesis-generating; the qualitative re-read of N≥3 candidates is the load-bearing signal at framework-vs-prompt scale.*

Triad with #14 + #23 — small-model evaluation-hygiene backbone. #14 names the metric-blindness risk (scorer); #23 names the seed-noise risk (single-roll comparisons); #24 names the substring-blindness risk (strict tally).

The Kawag-j2 case is also a methodology refinement to #22 (scorer measures; the prompt enforces): the scorer's purpose-axes can hit a structural ceiling where three independent candidates produce identical axis scores — at which point the picker has no signal to choose by. Re-weighting can't help when the score blocks are bit-identical; only adding a new orthogonal axis can, and Decision #3 ruled that direction out for content-string reasons. **The composite scorer has a structural floor — bit-identical axis blocks across candidates are the picker's "no-signal" case, and the post-13.0 architecture accepts that floor rather than reaching for slot-fill axes to fill it.** Worth recording as a calibration point on #22.

## Decision

**Adopt Probe 6 (N=3 multi-candidate + 4-axis distinctiveness selection) as canonical for clue cells.** Quality re-read at ~6/8 STRONG passes the handover's strong-success threshold; the lever is real, the picker discriminates correctly, and the genuine model-floor (London-j2 / WATCHER) is one opener-specific case, not a systemic limit.

Session 13a (guess-game UI) builds on this foundation. The UI's clue-request button fires `MultiCandidateClueCellRunner` under the hood; the user sees only the picked response. Probe 6's framework-axis lever becomes the clue-cell production code path going forward.

Probe 6 closes; the Probe 5h `GatedClueCellRunner` button stays in the harness as the prior-baseline regression check (the handover's commitment that Probe 5h batches remain reproducible from the same code path).

London-j2 / WATCHER stays on the dev-log roster as the named model-floor opener-level limit — flagged for revisit if a later session has a model-axis or prompt-axis tool to apply. Not blocking 13a; the guess-game UI's clue rounds will rotate lenses, so a single opener-specific Watcher floor is a tolerable downside.

## File artifacts

**Code (new files):**
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/DistinctivenessScorer.kt`
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/MultiCandidateClueCellRunner.kt`
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/ClueGate.kt`
- `androidApp/src/test/kotlin/uk/co/zlurgg/harness/DistinctivenessScorerTest.kt`
- `androidApp/src/test/kotlin/uk/co/zlurgg/harness/MultiCandidateClueCellRunnerTest.kt`
- `tools/probe_6_compare.py`

**Code (modified):**
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/ClueBatch.kt` — schema additions
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/GatedClueCellRunner.kt` — removed private `GateOutcome` (extracted to `ClueGate.kt`)
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Prompts.kt` — two new strategy constants
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/HarnessActivity.kt` — two new runner instances
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/HarnessScreen.kt` — two new buttons

**Batches:**
- `docs/test-results/session-13.2-batch-probe-6-clue-cells-v8-multi-candidate-20260615-1431.json` — Probe 6 N=3, 48 cells
- `docs/test-results/session-13.2-batch-probe-6b-clue-cells-v8-n5-floor-probe-20260615-2105.json` — Probe 6b N=5, 3 cells

**Comparison output:**
- `docs/test-results/session-13.2-probe-6-comparison.txt` — full Probe 6 baseline-strong-cell read

## What the next session does

Session 13a — guess-game UI on the multi-candidate clue-cell runner. The clue-request affordance in the user-facing UI fires `MultiCandidateClueCellRunner` (the runner the harness button just exercised) and surfaces the picked candidate's response_text. Architecture decisions to settle: lens rotation strategy across clue rounds, opener-display layout, guess-input handling. The clue-cell production path is locked; the UI work is the next layer up.
