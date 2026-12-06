# Session 14b follow-up — GPU acceleration (real-device backend)

> **STATUS — DONE (2026-06-23, Session 19).** GPU enablement (`f5a3913`) **and** the Q5 latency measurement are both complete. Headline (CPH2581 / SD8 Gen 3, GPU vs CPU+XNNPACK, 24 two-stage openers): **per-opener 14.3 s GPU vs 38.0 s CPU = 2.66×**; the GPU win concentrates in **prefill (8.3×)** over **decode (2.2×)**; writer decode ≈ 22 tok/s GPU vs ≈ 10 tok/s CPU; warm GPU load ≈ 3.85 s. Data: [`session-19-q5-gpu-cpu-latency`](../test-results/session-19-q5-gpu-cpu-latency.md); numbers folded into [`on-device-ai-notes`](../notes/on-device-ai-notes.md) "Performance numbers" + the Q5 row in `investigation.md`. Thread A is closed. Below is the historical "still open" framing.

> **Why this is its own session.** Surfaced at S14b close: **every one of the investigation's 35+ batches (Session 3 → 14b) ran on CPU.** GPU had never initialised — silently fell back on the emulator, hard-crashed then cleanly fell back on a real device. Output is backend-invariant (same int4 weights + sampler + seed → same tokens), so **no quality finding is affected** — but **latency/efficiency (Q5) was entirely unmeasured**, and the real-device acceleration path (the actual product runtime) was never validated.

## ✅ RESOLVED 2026-06-19 — GPU works on a real device (commit `f5a3913`)

**Root cause:** the model was sideloaded to shell-owned `/data/local/tmp/llm/`. The app's `untrusted_app` SELinux context can *read* the model there but can't *write* the GPU shader/weight cache beside it (the same write-block Session 2 hit on the XNNPACK cache) → `nativeCreateEngine` couldn't persist its cache → GPU init failed → silent CPU fallback. The cacheDir hypothesis (#1 below) was correct; the OEM-lockdown hypothesis (#2) was **wrong** — no lockdown.

**Fix (two parts, both needed; also the production-correct shape):**
1. **`ModelStaging.kt`** copies the model into app-owned **`noBackupFilesDir/llm/`** on first run — the production "download model on first launch" flow, with a local copy standing in for the network fetch. Atomic (temp + rename), backup-excluded, idempotent.
2. **`GemmaEngine.load(modelPath, cacheDir)`** passes an app-writable `cacheDir = context.cacheDir.path` to `EngineConfig` (the `cacheDir` param **is** present in LiteRT-LM 0.12.0 — confirmed via `javap`: 7th ctor arg). Plus a one-line `INFO` log of the actual backend that won.
3. **Mutex** on `load()` + `ModelStaging.ensureStaged()` — two LAUNCHER activities (WendActivity + a restored HarnessActivity task) raced into concurrent `nativeCreateEngine` and **SIGSEGV'd**; the mutex serialises so the second caller reuses the loaded engine. (This was the crash seen mid-session, not the cacheDir.)

**Verified:**
- **Emulator (`Wend_E2B`, CPU):** staging copies once into app storage; the **788 MB XNNPACK weight cache now persists** to app `cache/` — the write SELinux blocked in Session 2. Clean CPU load, no tombstone.
- **OnePlus CPH2581 (SM8650 / Snapdragon 8 Gen 3, Adreno 750, Android 16):** `engine loaded on GPU backend (cacheDir=…)` — **first GPU-accelerated load in the investigation's history.** `…_mldrift_program_cache.bin` (12.9 MB) + `…_mldrift_weight_cache.bin` written to app cache. Zero crashes.

**Caveat — GPU compute runs, GPU sampler doesn't.** The transformer forward pass is on GPU (program cache = graph compiled), but the top-k *sampler* falls back to CPU: `libLiteRtTopKOpenClSampler.so` (and the WebGPU variant) aren't bundled in the 0.12.0 AAR. Negligible for latency (sampling is a tiny fraction of per-token compute), but it's the one not-fully-GPU piece — if Q5 numbers disappoint, deploying the prebuilt sampler `.so` to `LD_LIBRARY_PATH` is the lever (hypothesis #3-adjacent).

## ⏭️ Still open — the actual deliverable (Q5)

The fix unblocked GPU; the **latency measurement hasn't been taken yet.** Capture on the CPH2581: **prefill + decode tokens/sec, model load time, per-opener / per-clue wall-clock — GPU vs CPU.** The engine loads on GPU on the device any time now (no further setup), so this is a clean, repeatable run whenever picked up.

- `BenchmarkInfo.lastDecodeTokensPerSecond` is **not wired** (BenchmarkParams not exposed in 0.12.0 — `GemmaEngine.generate` logs this once and returns -1). Either enable it or compute a words/sec proxy from the `duration_ms` already in the batch JSON / game-session records.
- To get the CPU comparison, force CPU on the device (temporarily flip the `isProbablyEmulator()` branch or add a debug toggle) and re-run the same fixture.
- Could also try **MTP / speculative decoding** (`ExperimentalFlags.enableSpeculativeDecoding = true`, "universally recommended for GPU"; the model ships the `tf_lite_mtp_drafter` section) as a perf lever once baseline GPU numbers exist.

## Methodology lesson to bank (→ methodology-principles.md)

**Validate the real-device hardware-acceleration path early, even when you're only measuring output.** Output quality is backend-invariant, so it *looks* fine on CPU — which is exactly why a silent CPU fallback hid for the whole investigation. Latency is a first-class research question (Q5), not an afterthought; a backend that never runs accelerated is an unmeasured product risk. The startup log of the *actual* backend (added this session) is the cheap guard. Second lesson: **a "dev convenience" path (`/data/local/tmp`) can silently change behaviour vs the product path** — the shell-owned model dir blocked the cache writes the real app-owned storage allows. Test on the production storage shape, not the adb-push shortcut.

## What's already done (historical — the diagnostic journey)

- **Manifest fix** (`AndroidManifest.xml`): `<uses-native-library libvndksupport.so />` + `libOpenCL.so` (required=false). Took GPU init from hard SIGSEGV → catchable failure; necessary but not sufficient (the cacheDir was the rest).
- **`GemmaEngine.load()` structure**: GPU-first on real devices, CPU on emulators (`isProbablyEmulator()`), CPU as catchable fallback. Unchanged in structure; gained the `cacheDir` param + backend log.
- The hypotheses that were chased: **#1 writable cacheDir — CONFIRMED root cause.** #2 OEM OpenCL lockdown — ruled out. #3 NPU/QNN dispatch — untried (the `No dispatch library found` lines were the NPU path; not needed for GPU). #4 MTP speculative decoding — deferred to the Q5 perf pass.

## Read-first (for the Q5 pickup)

- [`project-emulator-litertlm-constraints`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-emulator-litertlm-constraints.md) memory (updated 2026-06-19: real-device GPU confirmed working via app-owned storage + cacheDir).
- `GemmaEngine.kt` (`load`/`tryLoad` — backend log + cacheDir + loadMutex), `ModelStaging.kt` (the staging copy), `WendApplication.kt` (`modelPath` getter, eager load), `AndroidManifest.xml` (native-lib entries).
- Google official: **Get Started with LiteRT-LM on Android** — `developers.google.com/edge/litert-lm/android` (manifest + cacheDir + MTP).
- GDE deep-dives (Snapdragon + QNN + Gemma E2B): Kartikey Rawat, *"Bringing Multimodal Gemma 4 E2B to the Edge: LiteRT-LM and Qualcomm QNN"* (the sampler `.so` + QNN path, if Q5 needs the perf levers).
