# Session 74 — On-device Bonsai bring-up: the Adreno OpenCL (GPU) tier (measured → GO-leaning)

**One line:** built the Adreno OpenCL GPU backend for the throwaway spike (native macOS NDK
cross-compile — the GitHub Actions fallback was NOT needed), measured it on the SD8 Gen 3, and it
**decisively beats the CPU floor: 15.14 tok/s GPU vs 5.27 same-session CPU (2.87×), ~2× vs S73's best
CPU ~7.4, prefill ~18× faster, quality holds.** The S73 borderline verdict flips → **GO-leaning on the
GPU-first / CPU-fallback design.** Still owed before a formal DECIDE: an old/weak-device CPU-fallback
run (a OnePlus 6T / SD845 / Adreno 630 is the next connect).

Context: the runtime "how" and the S73 CPU result are in [`on-device-bring-up`](../../plans/on-device-bring-up.md);
the build handover is [`session-74-gpu-opencl-bringup`](../handovers/session-74-gpu-opencl-bringup.md);
the cost/impact rationale is [`on-device-gpu-opencl-build`](../../plans/on-device-gpu-opencl-build.md).

## What got built (all in the bench `androidApp`, throwaway)

- **OpenCL toolchain cross-compiled on macOS.** `KhronosGroup/OpenCL-Headers` +
  `OpenCL-ICD-Loader`, built with the NDK r28c toolchain (`arm64-v8a`, `android-28`) into a sibling
  `../opencl-android/opencl` prefix. **The handover's flagged risk (a Linux-ism in the ICD-loader
  build) did NOT materialise** — it compiled clean on macOS, so we stayed on the primary path and
  never touched the GitHub Actions fallback. Captured reproducibly as `androidApp/opencl-setup.sh`
  (idempotent).
- **`GGML_OPENCL` wired into the CMake + Gradle build.** `CMakeLists.txt` gains a `WEND_OPENCL`
  option (Adreno kernels + embedded kernels on); `build.gradle.kts` opts in via **`-PwendOpencl`**,
  passing `OpenCL_INCLUDE_DIR`/`OpenCL_LIBRARY` as cache vars to bypass `find_package`'s search (the
  NDK toolchain scopes `CMAKE_FIND_ROOT_PATH` to the sysroot). With `GGML_BACKEND_DL` on, ggml-opencl
  builds as its own loadable `libggml-opencl.so`, dlopened at runtime next to the CPU variants.
- **GPU offload + tier detection in the JNI wrapper.** `wend_llama.cpp`: `nativeLoadModel` takes
  `n_gpu_layers`, plus `nativeFreeModel` (reload between tiers in one process) and `nativeBackendInfo`
  (enumerate ggml devices → report the tier). The runner (`BonsaiSpikeActivity`) now runs a **GPU pass
  (n_gpu_layers=99) then a CPU pass (0) back-to-back in the same session**, so the SD8 governor/thermal
  state is shared and the two means are directly comparable; reports both + the speedup.
- **Reproducibility guardrails** (added because the OpenCL prefix was a manual, off-repo prerequisite):
  `-PwendOpencl` **fails loudly** if the prefix is missing (points at `opencl-setup.sh`) — a
  GPU-requested build can never silently downgrade to CPU-only. Flagless builds stay pure-CPU (IDE sync
  + CPU-only builds need no OpenCL deps).

## The one real gotcha — the vendor-driver resolution

First on-device run **fell back to CPU**: `E/WendLlama: ggml_opencl: platform IDs not available.` →
`backends: CPU (CPU)`. Cause: `libggml-opencl.so`'s `NEEDED libOpenCL.so` resolved to **LiteRT's
bundled 80 KB `libOpenCL.so`** (a Khronos ICD *loader*, shipped by `litertlm-android:0.12.0`), which
enumerates platforms via ICD manifests the app sandbox can't see — and this device has **no
`/vendor/etc/OpenCL/vendors` manifest** → zero platforms.

Fix: the real Adreno driver is `/vendor/lib64/libOpenCL.so`, and it's listed in
`/vendor/etc/public.libraries.txt` (loadable by name via the manifest's `<uses-native-library>`). So
under `-PwendOpencl` we **exclude LiteRT's `libOpenCL.so` from the APK** (`jniLibs.excludes +=
"**/libOpenCL.so"`) — nothing shadows the name, and `NEEDED libOpenCL.so` resolves to the vendor driver
that self-enumerates. Re-run: `ggml_opencl: selected platform: 'QUALCOMM Snapdragon(TM)'`,
`device: 'QUALCOMM Adreno(TM) 750'`, `backends: GPUOpenCL (GPU);CPU (CPU)`, 36/36 layers on GPU
(6577 MiB free). (The `:bonsai` spike process never loads LiteRT, so dropping its loader is free here.)

## Measurements (SD8 Gen 3 / OnePlus CPH2581, Adreno 750, SDK 36, 10 v4 openers, single-shot)

| Tier | Mean gen tok/s | Range | Prefill (500–650 tok) | Opener wall-clock |
|---|---|---|---|---|
| **GPU (Adreno OpenCL)** | **15.14** | 10.95–18.58 | **3.5–6.5 s** | **~21–35 s** |
| CPU (same session) | 5.27 | 5.20–5.42 | 63–86 s | ~85–134 s |

- **2.87× gen speedup** same-session; **~2×** even vs S73's best optimized CPU (~7.4).
- **Prefill is the bigger win — ~18×.** On CPU the Q1_0 general kernel makes prefill *slower* than gen
  (500–650 tok in 63–86 s); on GPU it's 3.5–6.5 s. That's what collapses the *felt* latency of a full
  opener from ~85–134 s to ~21–35 s.
- The same-session CPU (5.27) is **below** S73's 7.4 because it ran **after** the GPU pass (SoC already
  warm/throttled) — a conservative CPU baseline; the 2.87× is on shared thermal state.
- **Quality holds on GPU** — identical v4 character, grounded stops (Patscherkofel, Heiligwasser
  Pilgrimage Church, Rock Creek Cemetery, Saint John Paul II National Shrine), clean self-termination
  ("I'm home."). The runtime swap to the OpenCL compute backend changed nothing about output (expected:
  same model + sampler, different compute). Report pulled to the scratchpad `gpu-cpu-report.md`.

## The finding that shapes the decision

**On the GPU-first / CPU-fallback design (the user's S73 call), Bonsai-4B-Q1_0 runs *comfortably* on a
flagship.** ~15 tok/s + near-instant prefill = a ~300-token opener in ~20–25 s (streamable), well
clear of the CPU floor's borderline ~85 s. The S73 "borderline" verdict flips to **GO-leaning.** The
Q1_0-general-kernel caveat from S72 stands (no Qualcomm-optimised MUL_MAT for Q1_0) — the GPU still
wins comfortably *through the general path*, so an optimised kernel would only widen the gap.

## Housekeeping / cleanliness

Device cleaned per the on-and-off rule ([[feedback-clear-device-records-after-pull]]): pre-cleaned
before the run (uninstall + `rm -rf /data/local/tmp/llm`), and after (pulled the report → removed the
572 MB gguf → uninstalled `uk.co.zlurgg`). The user's other `zlurgg.*` apps (solemate, mybookshelf,
thedayto, marq) left untouched.

## Status vs the S74 pass criteria

1. **Loads** — yes, GPU + CPU, no OOM (6577 MiB free on the 12 GB device).
2. **Runs the opener on-device** — yes, both tiers, real device.
3. **Speed** — GPU **15.14 tok/s** clears the borderline CPU floor comfortably (S74's measure-first bar).
4. **Quality holds on-device** — yes, unchanged v4 profile on GPU.

## Old/weak-device run — OnePlus 6T (SD845 / Adreno 630, Android 11) = UNUSABLE on CPU

Ran the same spike on a **OnePlus 6T (ONEPLUS A6013, SD845 / Adreno 630, SDK 30)** — the wide-compat /
old-device datapoint. Three findings, all as predicted:

1. **GPU tier did NOT engage** — `backends: CPU (CPU)`, `⚠️ no GPU backend registered — CPU only`. The
   Adreno 630's old driver doesn't expose a usable OpenCL platform (llama.cpp `OPENCL.md` Known Issues:
   A6xx phone GPUs with old drivers). **Our GPU-first→CPU-fallback logic degraded correctly** — skipped
   the GPU pass, went straight to CPU.
2. **6 GB RAM holds the model** — loaded in **685 ms, no OOM** (mmap, 306 MiB compute buffer). Loading
   is not the constraint.
3. **CPU is UNUSABLE on 2018 silicon** — opener 1: **1.21 tok/s gen**, and **prefill 652 tok in 309 s
   (>5 min)** → **~8 min for one opener.** Structural (weak CPU × Q1_0 general kernel), not warm-up.
   Killed the run after opener 1 — conclusive, no value grinding 10× ~8 min. Device cleaned after.

**Implication:** the "wide CPU compat, any arm64 Android 8+" hope from the CPU-bound era is **dead** for
usable UX. On-device Bonsai-4B-Q1_0 is **gated on a modern GPU** (recent Adreno + working OpenCL driver
— `OPENCL.md` verifies SD 8 Gen 1/2/3, 8 Elite, X Elite); CPU-fallback produces correct output but
unusably slowly on weak silicon — it's a *safety net, not a tier*. The GO is real but **device-range
scoped to recent flagships/premium** (roughly 2022+ Snapdragon 8-series), not the mid/old range.

## S74 DECIDE (formal) → next

- GO-leaning stands, now **scoped**: GO on recent-flagship GPU; the old/mid range is out (6T proved it).
  If GO: rebuild the
  pipeline around Bonsai (kicks off the new-product-app plan) with a GPU-first/CPU-fallback narrator
  (the `GemmaEngine` shape) behind the Track-B `PlaceNarrator` seam.
- **Production packaging** — the spike stays throwaway (adb-push staging, `:bonsai` runner, no seam).
  A production APK ships the model via an install-time asset pack + signing + the seam; the vendor
  OpenCL driver is loaded via `<uses-native-library>` (proven here).
