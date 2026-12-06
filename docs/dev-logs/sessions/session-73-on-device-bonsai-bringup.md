# Session 73 — On-device Bonsai bring-up: BUILD (the throwaway CPU-first viability spike)

**Type:** build session. Executes the S72 plan: stand up mainline llama.cpp + Bonsai-4B-Q1_0 (572 MB)
on-device in the bench `androidApp` (throwaway, no seam — [[feedback-engineering-bar]]) and measure whether
it runs *acceptably*. **Answer to the gate: it RUNS (emulator + real device, load + correct-quality output +
termination) — but the CPU speed on a real flagship is throttled/limited, so the go/no-go now hinges on the
GPU tier (deferred) or accepting a CPU-fallback floor.**

## What got built (all in the bench `androidApp`, throwaway)

- **Toolchain:** installed NDK **r28c** (`28.2.13676358`, 16 KB-page default) + **CMake 3.31.6** via a
  freshly-installed `cmdline-tools`/`sdkmanager` (none were present).
- **Native JNI wrapper** — hand-wrote a lean `src/main/cpp/wend_llama.cpp` (~160 lines) over mainline
  llama.cpp's C API (modeled on `examples/simple` + the `llama.android` example), NOT the upstream
  `com.arm.aichat` module (heavier: KleidiAI, minSdk 33, datastore). One blocking `generate()` that applies
  the model's **jinja chat template** (`common_chat_templates_apply`, `use_jinja=true`) + a `common_sampler`
  matching the host harness exactly (temp 0.5 / top_p 0.9 / top_k 20 / min_p 0), returns text + prompt/gen
  token counts + timings.
- **CMake** (`src/main/cpp/CMakeLists.txt`) — `add_subdirectory` a sibling `~/StudioProjects/llama.cpp`
  clone (path passed as `-DLLAMA_DIR` from Gradle), CPU-only (`GGML_VULKAN=OFF`/`GGML_OPENCL=OFF`),
  `GGML_BACKEND_DL=ON` + `GGML_CPU_ALL_VARIANTS=ON` (runtime-selected CPU variant so one APK runs a fair
  kernel on both flagship + mid-range), OpenMP/KleidiAI off (packaging simplicity), `c++_shared`.
- **Kotlin surface** `bonsai/BonsaiLlama.kt` (external funs + suspend `generate`), `bonsai/BonsaiStaging.kt`
  (stage the GGUF into app-owned no-backup storage — the [[project-emulator-litertlm-constraints]] lesson),
  and `bonsai/BonsaiSpikeActivity.kt` — a throwaway runner in its **own `:bonsai` process** (so
  `WendApplication`'s eager 2.5 GB E2B load is skipped, keeping the Bonsai RAM/tok-s measurement clean) that
  replays the **byte-identical v4 opener scaffold** over the 10 S71 anchors (`assets/bonsai-opener-prompts.json`,
  baked from the host `tune_opener.py` `SYSTEM`+`rebuild_user`) and writes a markdown report + logcat.
- **Two build-integration gotchas fixed** (both would silently fail):
  1. `ggml_backend_load_all_from_path` found no backend → **`useLegacyPackaging = true`** (AGP default
     `extractNativeLibs=false` leaves the `.so`s inside the APK, not as files the dir-scan can dlopen).
  2. Config-change (rotation) recreated the activity mid-stage → race → **`android:configChanges`** on the
     spike activity.

**All native `.so`s package + survive a release build** (assembleRelease, 32 MB unsigned APK): `libwendllama`,
`libllama`, `libllama-common`, ggml base + **7 runtime CPU variants** (armv8.0→armv9.2), `libc++_shared`.

## Measurements

| Env | Load | Gen tok/s | Prefill tok/s | Notes |
|---|---|---|---|---|
| **Pixel emulator** (arm64-on-M-series) | 814 ms | **8.62** mean (7.58–9.28, 10 openers) | ~11 | functional; fast *because* it runs on the Mac's cores, not real silicon |
| **SD8 Gen 3** (OnePlus, SM8650) — CPU baseline | ~fast | ~5–6 | ~9 | 4 threads, FA on |
| **SD8 Gen 3** — CPU **optimized** | | **~7.4** (Igls 7.73 / Wash 7.09) | **~13** | FA-off + 6 threads → gen +22%, prefill +43% |

**Quality holds on-device** (the key criterion): the emulator's 10 openers read as the **same v4 character**
as host-side — grounded in the given places, terminating ("I head home." / "Calm."), same leak profile (no
bare town/country in Pip's voice), same residuals (occasional invented signs; 3/10 single-shot hit the
400-tok cap where host's best-of-5 picks the terminating one). **The runtime swap LiteRT-LM → mainline
llama.cpp is proven end-to-end.**

## The finding that shapes the decision

**Emulator > phone is expected** (the arm64 emulator runs on the Mac's fast cores). The *phone* number is
limited by two stacked causes:
1. **Fundamental — Q1_0 general kernel.** The SD8 loaded `armv8.6` with `MATMUL_INT8=1`/`DOTPROD=1`, but
   those optimized integer kernels only apply to **Q4_0-family** quants; **Q1_0 runs the general,
   un-optimized path** (S72 predicted exactly this) — the tell is prefill barely faster than generation.
2. **Fixable-ish — device power policy.** The OnePlus governor pinned the perf cores at **~1.9 GHz vs the
   ~3.3 GHz peak** (one core parked at 672 MHz) even under sustained foreground load — OnePlus/Oppo are
   known for aggressive per-app throttling. Unfixable from inside the app without root. If the cores hit
   peak, ~7.4 tok/s extrapolates to ~12–13 — comfortable.

So ~7.4 tok/s CPU-optimized (a ~270-tok opener ≈ 85 s incl. prefill) is a **borderline-UX floor**, and it's
the *fallback* tier. The user's design call: **fastest accelerator first, CPU fallback** → the **Adreno
OpenCL GPU** is the next tier to test (S72: Q1_0 now supported via the general OpenCL kernel). Building that
needs a Linux-ish host — options + costs written up in [`on-device-gpu-opencl-build`](../../plans/on-device-gpu-opencl-build.md)
(recommendation: try a native macOS cross-compile first; else a free GitHub Actions runner — no Docker
needed; Colima only if a local Linux loop is wanted).

## Housekeeping / cleanliness

The SD8 is the user's **personal** device — cleaned fully afterward: `rm -rf /data/local/tmp/llm` (removed
the pushed 572 MB gguf **and** a leftover 2.5 GB `gemma-4-E2B-it.litertlm` from a prior session, ~3.1 GB
total) + `adb uninstall uk.co.zlurgg` (removes the staged copy + reports + all app data). Verified: model
gone, app + data gone, no residue. ([[feedback-clear-device-records-after-pull]] extended to the whole app.)

## Status vs the S74 pass criteria

1. **Loads** ✅ (emulator + SD8, no OOM). 2. **Runs the opener on-device** ✅. 3. **Speed** — measured:
CPU floor ~7.4 tok/s on the flagship (throttled); the *number for the go/no-go* is really the **GPU** one,
unmeasured. 4. **Quality holds** ✅ (emulator read; SD8 text not fully captured — runs stopped early to
spare the personal device, but per-opener behavior matched).

## Not done / deferred

- **GPU (Adreno OpenCL) measurement** — the user's "fastest" tier; deferred (needs the Linux-ish build).
  Plan: [`on-device-gpu-opencl-build`](../../plans/on-device-gpu-opencl-build.md).
- **Mid-range device** — the wide-compat stress test; only the SD8 was connected.
- **S74 DECIDE** — pending the GPU number (or an explicit decision to go/no-go on the CPU floor alone).

**Next: either (a) build + measure the Adreno OpenCL GPU tier (then S74 DECIDE with both numbers), or
(b) S74 DECIDE on the CPU floor alone** (~7.4 tok/s throttled flagship = borderline; a valid no-go/reorient
input) + the mid-range run.
