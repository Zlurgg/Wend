# Handover → next session: build + measure the Adreno OpenCL (GPU) tier

**Goal:** produce ONE number — **Adreno OpenCL tok/s for Bonsai-4B-Q1_0 on the SD8 Gen 3** — and compare it
to the S73 **CPU-optimized ~7.4 tok/s** baseline. If GPU lifts the model into comfortable-UX territory, the
go/no-go swings to GO on a GPU-first / CPU-fallback design; if it doesn't, S74 decides on the CPU floor.

**Primary path: native macOS NDK cross-compile. Fallback: GitHub Actions Ubuntu runner.** (The "Ubuntu 22.04"
in llama.cpp's `OPENCL.md` is just their test env — the NDK cross-compiles from macOS; the one unknown is a
possible Linux-ism in the ICD-Loader build. If it bites, jump to the fallback — don't grind on it.) Full
cost/impact rationale: [`on-device-gpu-opencl-build`](../plans/on-device-gpu-opencl-build.md).

> **Verify every flag against the LIVE `~/StudioProjects/llama.cpp/docs/backend/OPENCL.md` first**
> ([[feedback-verify-current-standards]] — this backend moves fast; the steps below are the S73-era shape,
> not gospel).

## Reproducible build (added end of the S74 build session)

The GPU tier is wired and **reproducible from a clean clone**:

1. **One-time setup:** `bash androidApp/opencl-setup.sh` — NDK-cross-compiles the Khronos OpenCL ICD
   loader + headers into a sibling `../opencl-android/opencl` prefix. Idempotent; runs on macOS (no
   Linux host needed — the primary-path cross-compile worked, the GitHub Actions fallback was NOT
   needed). Verified clean on macOS with NDK r28c.
2. **Build the GPU APK:** `./gradlew :androidApp:assembleDebug -PwendOpencl`.
   - The `-PwendOpencl` flag is **required** to include the GPU backend. Without it the build is
     pure-CPU (so IDE sync / CPU-only builds need no OpenCL deps).
   - **Fails loudly** if `-PwendOpencl` is set but the prefix is missing (tells you to run the setup
     script) — a GPU-requested build can never silently downgrade to CPU-only.
3. Confirms in the APK: `libggml-opencl.so` (2.5 MB) packaged next to the 7 CPU variants. Runtime
   library chain `libggml-opencl.so → libOpenCL.so → vendor Adreno driver` — the `libOpenCL.so` is
   LiteRT's full Khronos ICD loader (proven reaching this SD8 Gen 3's GPU in S14b); we ship no loader.

## What's already in place (reuse, don't rebuild)

- The whole CPU spike: `androidApp/src/main/cpp/{CMakeLists.txt,wend_llama.cpp}`, `bonsai/BonsaiLlama.kt`,
  `bonsai/BonsaiStaging.kt`, `bonsai/BonsaiSpikeActivity.kt` (the `:bonsai`-process runner), the baked
  `assets/bonsai-opener-prompts.json`. **The runner + measurement harness need no changes** — only the
  build config + a GPU-layers flag + a fallback.
- The sibling **`~/StudioProjects/llama.cpp`** clone (already present).
- The manifest already declares `<uses-native-library android:name="libOpenCL.so" required="false" />`
  (added for LiteRT) — the app can dlopen the device's **vendor** Adreno OpenCL driver. Reusable as-is.
- Toolchain: NDK **r28c** (`28.2.13676358`) + CMake **3.31.6** installed. `ANDROID_STL=c++_shared` already set.
- Test device: OnePlus **SM8650 / SD8 Gen 3**, wireless-adb serial
  `adb-1c4ce27-Th1ZU7._adb-tls-connect._tcp` (re-pair if it changed). Adreno 750 — OpenCL-capable, Android 14+.

## Primary path — native macOS OpenCL cross-compile (steps to try)

1. **OpenCL headers + ICD loader for Android** (cross-compile with the NDK toolchain):
   - `git clone https://github.com/KhronosGroup/OpenCL-Headers` → install headers to a prefix.
   - `git clone https://github.com/KhronosGroup/OpenCL-ICD-Loader` → CMake configure with
     `-DCMAKE_TOOLCHAIN_FILE=$NDK/build/cmake/android.toolchain.cmake -DANDROID_ABI=arm64-v8a
     -DANDROID_PLATFORM=android-28 -DOPENCL_ICD_LOADER_HEADERS_DIR=<headers-prefix>/include` → build
     `libOpenCL.so`. **This is the step most likely to have a Linux-ism** — if it fails on macOS, go to the
     fallback.
2. **Rebuild llama.cpp+our JNI with OpenCL on.** In `androidApp/src/main/cpp/CMakeLists.txt`, add (guarded to
   arm64): `set(GGML_OPENCL ON …)`, `set(GGML_OPENCL_USE_ADRENO_KERNELS ON …)`, point CMake at the
   OpenCL headers + the built `libOpenCL.so` (per OPENCL.md — likely `CMAKE_PREFIX_PATH` / `OpenCL_INCLUDE_DIR`
   / `OpenCL_LIBRARY`). Keep the CPU variants too (fallback tier). Bump the externalNativeBuild
   `ANDROID_PLATFORM`/minSdk considerations for android-28 if needed.
3. **Offload to GPU in `wend_llama.cpp`:** set `mp.n_gpu_layers = 99` in `nativeLoadModel` (make it a param).
   `ggml_backend_load_all_from_path` will register the OpenCL backend from `jniLibs`; llama offloads.
4. **GPU-first / CPU-fallback** (the user's design): try load with `n_gpu_layers=99`; if the OpenCL backend
   isn't registered or load fails, retry with `n_gpu_layers=0`. Log which tier won (like `GemmaEngine`'s
   GPU→CPU fallback). Surface it in the spike report.
5. **Package check:** confirm `libggml-opencl.so` (+ the ICD loader if bundled) land in the APK's
   `lib/arm64-v8a/` (they should, via externalNativeBuild + `useLegacyPackaging=true` — already set).

## Fallback path — GitHub Actions Ubuntu runner

If step 1/2 hits a macOS wall: add a `.github/workflows/opencl-android.yml` on an `ubuntu-22.04` runner that
runs the exact documented Linux build and `actions/upload-artifact`s `libggml-opencl.so`. Download it, drop
into `androidApp/src/main/jniLibs/arm64-v8a/`, and switch the CMake to *not* rebuild ggml-opencl (consume the
prebuilt `.so`). ~5 min/build in the cloud, $0, zero local machine impact. One-and-done for the spike.

## Run + measure (unchanged from S73)

```
adb -s <DEV> install -r -g androidApp/build/outputs/apk/debug/androidApp-debug.apk
adb -s <DEV> shell mkdir -p /data/local/tmp/llm
adb -s <DEV> push ~/StudioProjects/models/Bonsai-4B-Q1_0.gguf /data/local/tmp/llm/Bonsai-4B-Q1_0.gguf
adb -s <DEV> logcat -c
adb -s <DEV> shell am start -n uk.co.zlurgg/.bonsai.BonsaiSpikeActivity   # force-stop first if a stale run exists
# watch: WendLlama backend line should now say an OpenCL/Adreno backend loaded (not just CPU);
# capture tok/s + which tier won; pull the report from /sdcard/Android/data/uk.co.zlurgg/files/bonsai-spike/
```

**CLEAN UP after (personal device):** `adb -s <DEV> shell rm -rf /data/local/tmp/llm` + `adb -s <DEV>
uninstall uk.co.zlurgg` + verify. ([[feedback-clear-device-records-after-pull]].)

## Also still owed

- **Mid-range arm64 device run** (the wide-compat stress test — S73 only had the flagship). Same spike; on a
  mid-range the CPU fallback tier is what matters most (older/weaker GPU may not have a usable OpenCL driver).
- **S74 DECIDE** — once GPU (and ideally mid-range) numbers are in: rebuild the pipeline around Bonsai (GO →
  new-product-app plan) or re-orient + write the investigation up (a genuine no-go is a valid breakpoint).

## Watch-outs

- Adreno OpenCL runs Q1_0 via the **general (un-optimized) kernel** (S72) — GPU is "runs, unknown if it beats
  CPU." A *disappointing* GPU number is a real possible outcome, not a build bug.
- OpenCL backend needs Android 9+ (`android-28`) and a working vendor `libOpenCL.so` — fine on the SD8, not
  guaranteed on every mid-range.
- The spike stays **throwaway** (no `PlaceNarrator` seam) — production GPU-first/fallback is Track-B.
