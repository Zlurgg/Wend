# Session 4 Handover — Close the persona verdict, then wire Pattern 3

## Why this exists

Session 3 ran the persona measurement experiment but stopped before calling the verdict — the blind-read step was prepared but not done. This handover captures what Session 3 *did* produce, the unresolved finding (Surveyor loops), and the smallest scope that gets Session 4 to a verdict and a working safety net.

## What Session 3 produced (the data)

Two batch artefacts live in `docs/test-results/`:

- **`session-3-batch-20260604-1623.json`** — baseline, 18 samples (3 anchors × 3 personas × 2). **Broken**: every "sample 2" is byte-identical to "sample 1". Root cause: never passed `SamplerConfig`, so the engine ran greedy. Useful only as a "do not regress to this state" reference.
- **`session-3-batch-20260604-1850.json`** — decode-params, 48 samples (4 anchors × 3 personas × 4). Sampler `topK=64 topP=0.95 temperature=0.8 seed=sampleIndex`. **47/48 unique outputs** — sampler confirmed working.

Auto-scored results from the 48-sample batch:

| Criterion | Score | Notes |
|---|---|---|
| Menu grounding | **48/48 ✓** | No hallucinated places. The RAG-style architecture holds. |
| Banned phrases | 4/48 ✗ | 2 are the one duplicate pair, 1 is a benign idiom ("spices I've only dreamed about"), 1 is a real "Here's my postcard:" intro failure at idx 47. |
| Length band (70–170 words) | 41/48 ✗ | 7 misses. 2 are borderline (67/68 words). 3 are Surveyor catastrophic. |
| 5-gram loops | 4/48 ✗ | **3 catastrophic Surveyor loops (indices 4, 5, 18) — all in Bristol or Cambridge, none in Snowdonia or York.** |

**Headline finding:** Surveyor's "Numbers appear in most sentences" rule is itself a loop attractor in dense-urban anchors. Gemma latches onto a number ("six") and repeats. Temperature=0.8 did not break it.

The blind-read file is ready but ungraded:

- `docs/test-results/session-3-batch-20260604-1850.blind.txt` (48 samples, persona/anchor labels stripped, deterministic shuffle).
- `docs/test-results/session-3-batch-20260604-1850.reveal.json` — reveal key.

## What Session 4 needs to do

Two threads, in this order. The first is mandatory; the second is the safety net that Session 3's data made obviously needed.

### 1. Close the persona verdict (90 min cap)

Pick one path and commit:

- **(a) Do the blind read.** Open the `.blind.txt`, guess E/S/N for each of 48 samples, score against the reveal key. Apply the handover's pre-locked criteria scaled to 48 (≥37 pass, 28–36 partial, ≤27 scope-cut).
- **(b) Skip blind read, call partial-with-Surveyor-issue now.** Justified by: auto-criteria alone block "pass overall" (4 loops, 4 banned, 7 length misses), and Surveyor's failure mode is structural not stochastic. Lock the verdict at **Eavesdropper + Enthusiast pass, Surveyor needs rewrite or cut**.

Either way, propagate the verdict:

- Update `androidApp/.../harness/Prompts.kt` (drop or rewrite Surveyor).
- Update `docs/specs/wend-v1.md` Personas section.
- Update `CLAUDE.md` Persona Discipline with the verdict line.

**If rewriting Surveyor rather than cutting:** the rule to test is *"varied measurements — heights, prices, times, distances. Never repeat the same number."* That fights the loop directly. Re-run one focused 8-sample Surveyor-only batch on Bristol + Cambridge to verify.

### 2. Wire Pattern 3 (generate-twice-score-pick-better)

A 6%+ catastrophic-loop rate is unshippable in v1 product code regardless of persona verdict. Pattern 3 was the deferred default for Session 4 and is now load-bearing.

- `GemmaEngine.generate()` × 2 with different seeds (e.g., `seed=Random.nextInt()` and `seed=Random.nextInt()`).
- Score both with the existing `Scorer.score()` (menu / length-band / banned / 5-gram).
- Pick higher-scoring. Tie-break: longer-within-band, then later seed.
- Add a thin wrapper (`GemmaEngineWithSafetyNet` or similar) — don't bake it into `GemmaEngine`; the harness still needs raw single-shot for diagnostic batches.

Verification: re-run a small batch (2 anchors × locked personas × 2 displayed samples, so 8 generations under the hood) with Pattern 3 on. Catastrophic-loop rate visible-to-user should drop toward 0.

### 3. Session 3 dev log entry + Session 5 handover (last 45 min)

Session 3 owes a dev log entry that was never written. Fold it in here:

- Create `docs/dev-logs/sessions/session-3-persona-test.md`. Cover: the broken-baseline lesson (always pass `SamplerConfig`), the decode-params results, the Surveyor anchor-correlated loop finding, the verdict (whichever path Session 4 took), and Pattern 3's wiring.
- Add one-line index entry to `docs/dev-logs/wend-devlog.md`.
- Quotable samples for the writeup: at least one good per locked persona, the "six → six → six" Surveyor failure for the technical-honesty section.
- Write `docs/handovers/session-5-<topic>.md`. Likely candidates: Nominatim reverse-geocoding (deferred since Session 2) or iOS llama.cpp bring-up (the long pole). Pick based on what feels next.

## Explicitly out of scope (defer further)

- Real-device perf on OnePlus 12.
- iOS llama.cpp bring-up.
- `expect/actual` abstraction.
- Preference profile (Pattern 2).
- Mystery toggle UI, anchor list expansion to 50–100, share-card affordance.
- Crash reporting, analytics, store assets.

## Known-good config (don't re-discover)

- **LiteRT-LM 0.12.0 sampling.** `SamplerConfig(topK=64, topP=0.95, temperature=0.8, seed=Int)` via `ConversationConfig.samplerConfig`. Discovered via `javap` on the cached AAR. *Must* be passed — without it, every sample is byte-identical.
- **Overpass `.de` mirror.** 3 anchors with 30s cooldown is well within fair-use. Don't query tighter.
- **Emulator (`sdk_gphone16k_arm64`, Android 17, CPU+XNNPACK)** is the harness target. `BenchmarkInfo.lastDecodeTokensPerSecond` returns -1 (`Benchmark not enabled`). Don't yak-shave the opt-in.
- **HarnessActivity is the only LAUNCHER** — MainActivity was deleted. Studio Run starts HarnessActivity directly.

## Files to read first (in order)

1. `docs/handovers/session-3-harden-and-refine.md` — the experiment design Session 4 inherits.
2. `docs/test-results/session-3-batch-20260604-1850.json` — read `samples[*].response_text` for the Surveyor loops (indices 4, 5, 18).
3. `CLAUDE.md` Persona Discipline + Tonal note.
4. `androidApp/src/main/kotlin/uk/co/zlurgg/harness/{Prompts.kt, Scorer.kt, BatchRunner.kt, GemmaEngine.kt}`.

## Done when

- Persona verdict captured in `Prompts.kt`, `wend-v1.md` Personas, and `CLAUDE.md`.
- Pattern 3 wrapper exists and a Pattern-3 batch artefact shows catastrophic loops dropping.
- `docs/dev-logs/sessions/session-3-persona-test.md` written and indexed.
- `docs/handovers/session-5-*.md` written.

---

**Note to the agent picking this up:** Session 3 stopped mid-procedure (blind read prepared, not done). The first decision of Session 4 is whether to spend 45 minutes on the blind read or accept that the auto-criteria already block "pass overall" and call partial-with-Surveyor-issue now. Both are defensible. The user has explicitly accepted that a scope cut / partial verdict is a valid outcome — don't optimise for "make 3 personas work" if the data doesn't support it.
