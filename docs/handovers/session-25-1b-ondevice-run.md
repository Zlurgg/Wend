# Session 25 Handover — land the trained Gemma 3 1B on-device (emulator → device)

> **Picked up from S24.** Gate-2 for the 1B is **proven host-side, end-to-end** — trained
> FORM-LoRA (stock 7/24 → tuned 17/24, 71%), fused → int8 `.litertlm` → **verified through the
> real LiteRT-LM runtime at 17/24 = no degradation from conversion**, content usable + clean
> stopping. The 1B is the **smallest content-USABLE base** (270M = nonsense; content is
> base-capacity, [[feedback-judge-content-not-shape]]). Read-first:
> [`session-24-smallest-usable-1b`](../test-results/session-24-smallest-usable-1b.md) +
> [`session-24-smallest-usable-model`](session-24-smallest-usable-model.md) (RESOLVED banner) +
> [[project-pilot-training-toolchain]] (the convert gotcha).

> **STATUS (S25) — emulator step DONE, content sanity-check next; device deferred (latency-only).**
> Repointed the harness to `gemma-3-1b-pilot.litertlm`, pushed the fixed bundle, ran on the
> emulator (CPU): **stock 7/24 → tuned 16/24 (67%), within sampling noise of the host 17/24, no
> runaway** (`<end_of_turn>` absent everywhere — the stop-token fix carried through the real app).
> Content coherent + grounded; one blemish (m3 CAPTION `and-pink…` loop, a 1B wobble). Verbatim
> openers for review: `tools/pilot/runs/g3-1b-ondevice-emulator/openers-readable.md`; numbers in
> [`session-24-smallest-usable-1b`](../test-results/session-24-smallest-usable-1b.md) (Result 6).
> **Output is backend-invariant → the physical-device run changes only SPEED, not quality** — so
> sanity-check content on the emulator FIRST; the CPH2581/GPU run (Step 3) is a **latency-only**
> datapoint, deferred until the content checks out ([[project-emulator-litertlm-constraints]]).

## The device-ready artifact (use the FIXED bundle)

- **`tools/pilot/litertlm-out-1b-fixed/model.litertlm`** — int8, **1.2 GB**, stop-token correct.
- **Do NOT use `tools/pilot/litertlm-out-1b/model.litertlm`** (the *unfixed* one) — it ships no
  valid stop token and **runs away on-device too** (coherent body → garbage tail to max-decode).
- Regenerate if missing: author `merged-g3-1b/generation_config.json` with `eos_token_id:[1,106]`,
  then `litert-torch export_hf merged-g3-1b litertlm-out-1b-fixed …` (recipe in the S24 data doc;
  pin `litert-torch-nightly==0.10.0.dev20260623`).

## The plan (user's sequencing)

1. **Emulator first — does it land cleanly?** (CPU; GPU is impossible on the emulator —
   [[project-emulator-litertlm-constraints]].) Stage the fixed bundle to app-owned storage, load
   via the pilot `GemmaEngine`, run the FORM-rotation harness button. Goal = the bundle loads +
   runs through the *real Wend app* path without runaway/crash, exactly as the 270M did at S23.
2. **Sanity-check the results.** `adb pull` the per-menu JSON, score with `ab_score.py` vs the host
   stock, and **read the content** (not just the shape — the S23 lesson). Expect ≈ the host
   **17/24 (71%)** + coherent grounded bodies. Confirms stage → load → generate didn't degrade.
3. **Physical device (CPH2581, GPU).** Same bundle, GPU auto-selected on real hardware. Confirm the
   A/B + grab the **latency** datapoint (per-form decode tok/s + per-opener wall-clock) — the 1B
   should beat the S19 E2B **14.3 s GPU/opener**; fills the last Q5 comparison for a usable tiny model.

## The wiring is already built (S23) — just repoint it to the 1B

The on-device FORM-rotation harness exists and is committed; the 270M ran through it at S23. To run
the 1B, change the pilot model identity (small, mechanical):

- `androidApp/.../harness/ModelStaging.kt` — `PILOT_MODEL_FILE` / `PILOT_SIDELOAD_PATH` are
  `gemma-3-270m-pilot.litertlm`. Point them at a 1B filename (e.g. `gemma-3-1b-pilot.litertlm`).
- `androidApp/.../harness/FormRotationRunner.kt` — `modelName` / `batchId` default to the 270M
  strings; bump to `gemma-3-1b-pilot` / `session-25-form-rotation-1b`. `PILOT_SYSTEM`,
  `PILOT_LOCKED_FORMS`, `PILOT_GOLD_MENUS` are model-agnostic — leave them.
- Push: `adb push tools/pilot/litertlm-out-1b-fixed/model.litertlm /data/local/tmp/llm/gemma-3-1b-pilot.litertlm`
  (the staging path copies it into app-owned `noBackupFilesDir` on first run — the S14b
  GPU-storage shape; do not load straight from `/data/local/tmp`).
- Install the debug APK, open the harness, tap the FORM-rotation button. `adb pull` the JSON from
  `…/files/test-results/`.

## Expected outcome / what would surprise

- **Expected:** ≈17/24, coherent bodies, clean stop (the host-runtime API is 1:1 with Android). The
  emulator pass de-risks the device run (same artifact, same code path).
- **Watch for:** any runaway tail (would mean the stop-token fix didn't carry — but the host runtime
  already halts cleanly, so the bundle is correct). Memory pressure: 1.2 GB int8 is ~3× the 270M's
  435 MB — fine on the CPH2581, watch the emulator (CPU, app-owned storage; the S14b swap-starvation
  caveat applies if the data partition is full).

## What this session is NOT

- Not the product fine-tune / E2B port (the 1B is the smallest-usable de-risk; E2B is a later port).
- Not the <300 MB size lever (int4 hits the same embedder-floor gibberish as 270M — separate
  follow-up: per-op mixed precision or smaller-vocab retrain).
- Not guessability (gated, explicit-only — [[feedback-guesser-eval-explicit]]).
- Not the content-checker build (deprioritized — the 270M-vs-1B read was decisive; build it lean
  only to calibrate the cliff for the deliverable).

## Read-first

- [`session-24-smallest-usable-1b`](../test-results/session-24-smallest-usable-1b.md) — full S24
  numbers (Results 1–5) + the reproducible convert recipe + the stop-token fix.
- [[project-pilot-training-toolchain]] — the missing-`generation_config.json` gotcha (would bite
  on-device); convert recipe; embedder int4 floor.
- [[project-emulator-litertlm-constraints]] + the S14b GPU-acceleration handover — staging to
  app-owned storage + `cacheDir`; emulator CPU-only; real-device GPU works.
- [`session-24-gate2-ondevice-run`](session-24-gate2-ondevice-run.md) — the 270M device push/install/
  score mechanics (same shape, swap the model name).
