# Session 8 Handover — Probe 1: Gemma 3 1B → Gemma 4 E2B

## What this session is

The first Phase 2 measurement probe. Session 7 ([Probe Infrastructure](session-7-probe-infrastructure.md)) stood up the fixture-replay path and verified it byte-identically reproduces Session 6's menus. This session does the actual model swap and measurement.

**Probe 1 asks**: does Gemma 4 E2B — a like-for-like install-tier successor to Gemma 3 1B — materially improve on the three Session 6 findings (length-loops, `imagined` leak, reflex pool) without crossing a hardware-floor boundary?

This is a tightly-scoped session by design. All the infrastructure work (`FixtureReplayFetcher`, `reflex_pool_check.py`, `batchIdPrefix` parameterisation) is done. Session 8 is push-model, run-batch, analyse, decide.

## Read first (in order)

1. [`docs/handovers/session-7-probe-infrastructure.md`](session-7-probe-infrastructure.md) — what's now in place.
2. [`docs/dev-logs/sessions/session-7-probe-infrastructure.md`](../dev-logs/sessions/session-7-probe-infrastructure.md) — verify the verification batch passed and `reflex_pool_check` matched the ad-hoc count.
3. [`docs/test-results/session-5-batch-foundation-20260607-1614-results.md`](../test-results/session-5-batch-foundation-20260607-1614-results.md) — the baseline this probe compares against.
4. [`docs/test-results/session-5-batch-foundation-20260607-1614-postcards.md`](../test-results/session-5-batch-foundation-20260607-1614-postcards.md) — verbatim Pattern-N winners from baseline; Probe 1's postcards doc compares cell-by-cell.
5. [`project-1b-reflex-pool`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-1b-reflex-pool.md) — the framing for question #3 (reflex pool).

## Why E2B specifically (and not Gemma 3 4B)

The original Session 5/6 plan was Gemma 3 4B. Gemma 4 shipped between Session 5 planning and Session 6 close, with `litert-community/gemma-4-E2B-it-litert-lm` (1.22M downloads at time of check) as the new same-install-tier option.

| | Gemma 3 1B (baseline) | **Gemma 4 E2B (this probe)** | Gemma 3 4B (held in reserve) |
|---|---|---|---|
| Disk (CPU `.litertlm`) | 557 MB | **2.59 GB** | ~2 GB |
| Runtime resident (mobile Q4_0 text-only) | ~600 MB | **~840 MB** | ~2.5 GB |
| Architecture | Dense | **PLE (Per-Layer Embeddings)** | Dense |
| API surface | LiteRT-LM 0.12.0 | **identical** | identical |
| Hardware-floor crossing? | n/a | **No** — same mobile tier | Yes — needs ~2023+ devices |

The reasoning baked into the probe choice: if E2B materially improves on 1B at marginal install-tier cost, that's a clean Path-2 finding (the [investigation's breakpoint-map deliverable](../investigation.md#path-2--bounded-process--breakpoint-map)) — "the on-device sweet spot for narrative is E2B-class," no hardware-floor break needed. If E2B doesn't move the findings, Session 9 jumps to Gemma 4 E4B (which crosses a memory-floor boundary but stays in the Gemma 4 family).

## Pre-flight (~5 min)

- **Branch:** `prototype-llm`. Pull latest.
- **Session 7 verification batch result should be sitting in the Session 7 dev log** — confirm replay produces identical menus, no Overpass calls during run.
- **Build:** `./gradlew :androidApp:testDebugUnitTest` should still be green. All foundation + replay tests should pass.
- **Device:** emulator (Pixel_8 AVD) OR Pixel SD8 Gen 3+ hardware. See "Wall-clock decision" below.

## Wall-clock decision — emulator vs Pixel

Gemma 4 E2B on emulator CPU is the constraint. Emulator was ~12× slower than Pixel hardware on Gemma 3 1B (Session 6: ~3.5 hr emulator vs Session 4's ~17 min hardware). E2B per-token is ~1.3–1.5× slower than 1B (PLE overhead). Estimates:

| Path | Matrix | Wall-clock |
|---|---|---|
| **Pixel hardware, full matrix** | 4 × 4 × 1 × 3 = 48 | **~45 min** |
| **Emulator, full matrix** | 48 | **~4.5–5 hr** |
| **Emulator, reduced matrix** | 4 × 4 × 1 × **1** = 16 | **~1.5–2 hr** — drops Pattern N column, keeps headline raw stats + 16 postcards |

**Recommendation:** if Pixel hardware is available, use it. Otherwise reduced matrix on emulator — sacrifices Pattern N column but preserves the questions Probe 1 actually answers (loops, `imagined`, reflex pool are all measurable from 16 single-shot samples).

## Five items in order

### Item 1 — Push Gemma 4 E2B + update model path (~10 min)

```sh
# Download (one-time)
mkdir -p ~/Downloads/gemma-4-e2b && cd ~/Downloads/gemma-4-e2b
curl -L -o gemma-4-E2B-it.litertlm \
  https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm/resolve/main/gemma-4-E2B-it.litertlm

# Push to device (keeps Gemma 3 1B in place — useful for re-baselining if needed)
adb shell mkdir -p /data/local/tmp/llm
adb push gemma-4-E2B-it.litertlm /data/local/tmp/llm/gemma-4-E2B-it.litertlm
adb shell ls -la /data/local/tmp/llm/
```

Disk: 2.59 GB. Loopback transfer to emulator is seconds; USB-3 to a real Pixel ~10–30s.

**Variant choice**: use the generic `gemma-4-E2B-it.litertlm` (CPU build). Hardware-specific variants (`_Google_Tensor_G5`, `_qualcomm_sm8750`, etc.) only matter for production deployment to specific chips — for this probe the generic CPU build is correct on both emulator and Pixel (emulator GPU init fails; CPU fallback works as it did for Gemma 3 1B).

**Update `HarnessActivity.kt:8`** to point MODEL_PATH at the new file, OR add a second `MODEL_PATH_GEMMA4_E2B` const and swap which one's wired. Don't over-engineer a model picker UI; this is a probe, not a product feature.

### Item 2 — Update strategy label + wire fixture replay (~5 min — most of the scaffolding already lives in HarnessActivity from Session 7)

- Add `PROMPT_STRATEGY_GEMMA4_E2B = "gemma4-e2b-temp08-150-300"` to `Prompts.kt`. The strategy string lands in batch JSON — it should distinguish this run from the Session 6 baseline at a glance.
- The fixture is already bundled at `androidApp/src/main/assets/session-5-fixture.json` (Session 7). The asset-loading + `parseMenuFixture` call is already in `HarnessActivity.onCreate`, building `verifyBatchRunner`. Use that as the template.
- **Add a third `BatchRunner` instance** in `HarnessActivity.onCreate` — call it `probe1BatchRunner` (or similar). Same `FixtureReplayFetcher(parseMenuFixture(fixtureJson))` source, but with the **full Session 6 matrix**:
  - `anchors = SESSION4_ANCHORS` (all four)
  - `jittersPerAnchor = SESSION4_JITTERS_PER_ANCHOR` (4)
  - `samplesPerCell = SESSION4_SAMPLES_PER_CELL` (3)
  - `batchIdPrefix = "session-8-batch-probe-1-gemma-4-e2b"`
  - everything else (persona, sampler, etc.) unchanged from the existing Session 6 defaults
- **Add a fourth button to `HarnessScreen`** ("Run Probe 1 (48, fixture)") modelled on the verify button. Reuse the same `batchRunning` / `batchProgress` state. Same wiring pattern as Items 2/5 of Session 7.
- Update `HarnessActivity.kt:8` `MODEL_PATH` to point at the Gemma 4 E2B `.litertlm` from Item 1, OR add a second const and swap which is used (don't build a runtime model picker — this is a probe).

### Item 3 — Run the probe (~45 min Pixel / 1.5–5 hr emulator)

Launch the harness, kick off the batch. **Eyeball the first 4–6 samples** to catch any issue early:

- Does E2B inference complete? (If it OOMs or crashes — back off to reduced matrix or Pixel hardware.)
- Does the prose look qualitatively different from Session 6? Note first impressions for the writeup.
- Are the same menus appearing? (Verify via the batch JSON's `menu_lines` field for cell 0.)
- Is `reflex_pool_check`-relevant vocabulary changing? (Even at 4–6 samples you can see if E2B uses the same "old/weathered/quiet" register.)

If the first 6 samples look broken, kill the run and diagnose. Don't burn 4 hours on a known-broken batch.

### Item 4 — Analysis (~60 min)

Standard probe-output set:

```sh
tools/pattern_n_eval.py docs/test-results/session-8-batch-probe-1-gemma-4-e2b-<timestamp>.json
tools/postcards_from_batch.py docs/test-results/session-8-batch-probe-1-gemma-4-e2b-<timestamp>.json \
  > docs/test-results/session-8-batch-probe-1-gemma-4-e2b-<timestamp>-postcards.md
tools/reflex_pool_check.py docs/test-results/session-8-batch-probe-1-gemma-4-e2b-<timestamp>.json
```

**The five questions Probe 1 answers** (compare numbers against Session 6 baseline — already captured in [`session-5-batch-foundation-20260607-1614-results.md`](../test-results/session-5-batch-foundation-20260607-1614-results.md)):

| Q | Baseline (1B) | E2B (this probe) | Verdict |
|---|---|---|---|
| 1. Loops (combined) at 150–300 | 5/48 (10.4%) | ? | length-loop fixed by E2B? |
| 2. Hard-banned `imagined` | 4/48 (8.3%) | ? | conceit-leak fixed? |
| 3. Reflex pool — `old/weathered` | 12/16 picks | ? | pool broken? |
| 3. Reflex pool — `stone/metal` | 10/16 picks | ? | pool broken? |
| 3. Reflex pool — `quiet/calm` | 9/16 picks | ? | pool broken? |
| 4. Wall-clock per generation | ~5–10s hardware est. | ? | E2B viable for daily-postcard cadence? |
| 5. Voice register (qualitative) | chippy, enumeration-drift, confabulates | ? | cell-by-cell postcard diff |

Write `docs/test-results/session-8-batch-probe-1-gemma-4-e2b-<timestamp>-results.md` with the headline table populated and a decision tree for Session 9 (see below).

### Item 5 — Dev log + Session 9 handover (~30 min)

- `docs/dev-logs/sessions/session-8-probe-1-gemma-4-e2b.md` — same voice as 5/6/7. Headline + per-question finding + qualitative read of the postcards + what Session 9 should do.
- One-line entry in `docs/dev-logs/wend-devlog.md`.
- `docs/handovers/session-9-<probe>.md` — name based on the decision tree below.

## Decision tree for Session 9

Sketch in Probe 1's results doc, with numbers populating each branch:

- **E2B fixes loops + `imagined` + breaks the reflex pool**: "PLE-class small model is the answer." **Session 9 = Probe 2 (hardware floor)** — does E2B run cleanly on a mid-range SoC (SD7 Gen 3 or similar)?
- **E2B fixes loops + `imagined`, but pool persists**: lexical-pool problem is small-model-scale-resistant. **Session 9 = prompt-axis probe** — daily-rotation hint OR persona-as-domains-of-attention (see [`project-1b-reflex-pool`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-1b-reflex-pool.md) lever 1 / 2). Cheaper than E4B and orthogonal to model choice.
- **E2B fixes nothing**: model-size-within-Gemma-4-small is not the lever for these findings. **Session 9 = Gemma 4 E4B** (bigger jump in same family — known available at `litert-community/gemma-4-E4B-it-litert-lm`) OR Probe 4 (few-shot exemplars). Recommendation: E4B first.
- **E2B mixed**: decision is per-finding. The results doc should explicitly say which findings E2B moves and which it doesn't; Session 9 picks the probe that addresses the unaddressed findings.
- **Length-loops persist at E2B too**: strong signal that **length is the dominant lever across at-least-2-orders-of-Gemma-magnitude**, not model size. Roll back to 80–150 or cap at 250; re-run as a length-rollback probe at 1B.

## Verification — session is "done" when

- Gemma 4 E2B `.litertlm` on device at the harness's expected path.
- `HarnessActivity.kt` wired with `FixtureReplayFetcher` against the Session 6 fixture, new strategy label, `batchIdPrefix` set.
- `docs/test-results/session-8-batch-probe-1-gemma-4-e2b-<timestamp>.json` exists; batch ran without crash.
- `pattern_n_eval` + `postcards_from_batch` + `reflex_pool_check` output captured.
- `docs/test-results/session-8-batch-probe-1-gemma-4-e2b-<timestamp>-results.md` with all five questions answered, comparison table populated, decision tree for Session 9.
- `docs/test-results/session-8-batch-probe-1-gemma-4-e2b-<timestamp>-postcards.md` exists.
- Dev log entry written for Session 8.
- Session 9 handover names the next probe based on Probe 1's findings.

## What NOT to do this session

- **Don't run live Overpass.** If `FixtureReplayFetcher` throws on a missing key, fix the fixture or the BatchRunner wiring — do not silently fall back to live. Drift would invalidate the comparison.
- **Don't change scorer, post-processor, picker, prompts, length band, sampler.** Foundation is locked. One variable per probe.
- **Don't pre-emptively run E4B in the same session.** Session 9 decides; the decision needs Probe 1's data to be informed.
- **Don't implement `RecordingFetcher`.** Still no consumer. Build it the next time the foundation re-runs.

## If something blocks

- **E2B push fails or device OOMs.** Verify AVD `hw.ramSize=6144` is enough (E2B runtime ~840 MB, should be plenty). Check `adb shell df /data/local/tmp` has > 3 GB free. Worst case fall back to Gemma 3 4B (`litert-community/Gemma3-4B-IT`) — same probe scope, known-viable, just a different model file.
- **E2B inference is unworkable on emulator (>6 hr).** Pixel hardware or reduced matrix (Item 3 already covers this).
- **Replay fetcher throws on missing key.** The matrix being run doesn't match the fixture's coverage. Verify `BatchRunner` constructed with same `anchors` / `jittersPerAnchor` as Session 6 (4 / 4).
- **`reflex_pool_check.py` on E2B shows 0 pool words.** Almost certainly text-quoting or tokenisation difference. The Session 7 verification step should have caught this — but if it surfaces here, grep the postcards file directly to confirm the words really are absent (a real finding!) vs the tool miscounting (a bug).

## After Session 8

Phase 2 has its first data point. Session 9 direction is dictated by Probe 1's findings — see decision tree.
