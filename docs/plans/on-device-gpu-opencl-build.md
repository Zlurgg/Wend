# Building the Adreno OpenCL (GPU) llama.cpp backend for Android — the options, costs, and machine impact

> **Written S73-close (2026-07-31).** S73 proved Bonsai-4B-Q1_0 **runs on-device on CPU** but the SD8 Gen 3
> CPU path is throttled/limited (~7.4 tok/s gen optimized; see [`session-73`](../dev-logs/sessions/session-73-on-device-bonsai-bringup.md)).
> The user's design call — **use the fastest available accelerator, CPU as fallback** — makes the **Adreno
> OpenCL GPU** the next tier to test (S72 verified Q1_0 is now on the OpenCL supported-types list, via the
> general kernel). This doc answers: *how do we build that GPU `.so`, what does it cost (time/money), how
> does it affect this Mac, and is it one-and-done or a recurring dependency?*

## TL;DR recommendation

**You almost certainly do NOT need Docker.** Two cheaper paths come first:

1. **Try a native macOS cross-compile.** The Android NDK is a cross-compiler — it targets Android arm64 from
   *any* host OS (macOS included). The llama.cpp OpenCL docs say "Ubuntu 22.04" only because that's what they
   *tested* on, not because the build is Linux-locked. The OpenCL Android build is: cross-compile
   `OpenCL-Headers` + `OpenCL-ICD-Loader` for android-28 arm64, then build llama.cpp with `GGML_OPENCL=ON`.
   All three steps are pure NDK cross-compilation. **Cost: $0, ~0 machine impact, ~1–2 h of first-time build
   iteration.** Risk: some ICD-Loader CMake step may assume a Linux host (fixable, but the unknown).

2. **If native fails: build the `.so` in GitHub Actions (a free Ubuntu runner), download the artifact.** Zero
   local Linux env, zero machine impact, genuinely **one-and-done** for a throwaway spike — the runner
   produces `libggml-opencl.so` (+ the ICD loader `.so`), you drop it into `jniLibs`, done. **Cost: $0**
   (public repo = unlimited free minutes; private repo = 2,000 free min/month, this build is ~5 min).

**Docker/Colima on the Mac is the *third* choice** — only if you want a local Linux build loop and (1) and
(2) don't fit. Details below because you asked specifically.

---

## Why GPU is worth testing (recap)

- **S72 live-docs finding:** current llama.cpp `OPENCL.md` lists `Q1_0` as a supported type on the Adreno
  OpenCL backend — so our exact model *can* run on the GPU (via the general, un-optimized kernel; only
  Q4_0-family get Qualcomm's hand-tuned MUL_MAT kernels).
- **The CPU ceiling we hit (S73):** Q1_0 can't use the SD8's i8mm hardware (general kernel), AND the OnePlus
  governor pinned the cores at ~1.9/3.3 GHz. The GPU sidesteps both — the Adreno runs the matmuls on its own
  clock domain, not the throttled CPU cores.
- **The design:** production should be **GPU-first, CPU-fallback** (the shape the existing `GemmaEngine`
  already uses for LiteRT). This build produces the GPU tier; the CPU tier is already done.

---

## The three build paths, with your questions answered

### Path A — Native macOS cross-compile (RECOMMENDED first try)

**How:** clone `KhronosGroup/OpenCL-Headers` + `KhronosGroup/OpenCL-ICD-Loader`, cross-compile the ICD loader
with the NDK toolchain (`-DCMAKE_TOOLCHAIN_FILE=$NDK/build/cmake/android.toolchain.cmake -DANDROID_ABI=arm64-v8a
-DANDROID_PLATFORM=android-28`), then rebuild llama.cpp with `-DGGML_OPENCL=ON -DGGML_OPENCL_USE_ADRENO_KERNELS=ON`
pointing at those headers/loader. Output: `libggml-opencl.so` (+ the loader), packaged into `jniLibs` next to
the CPU `.so`s. At runtime the app dlopens the device's *vendor* `libOpenCL.so` (the Adreno driver — the
manifest already declares `<uses-native-library libOpenCL.so required=false>` for LiteRT).

| Question | Answer |
|---|---|
| **Money** | **$0.** Uses the NDK + CMake already installed. |
| **Time** | ~1–2 h first-time (iterating the ICD-loader + OpenCL CMake flags). Subsequent rebuilds ~2–5 min (normal native build). |
| **Machine impact** | Negligible — same toolchain S73 already uses. No VM, no daemon, ~a few hundred MB of extra source. |
| **One-and-done?** | The `.so` is built once for the spike. For production you rebuild it only when bumping llama.cpp. No permanent machine change. |
| **Risk** | The one unknown — an ICD-Loader or OpenCL CMake step *might* assume Linux. If it does, fall to Path B/C. |

### Path B — GitHub Actions Ubuntu runner (RECOMMENDED if A fails)

**How:** a small CI workflow on an `ubuntu-22.04` runner runs the exact documented Linux build, uploads
`libggml-opencl.so` as an artifact. Download it, drop into `jniLibs`. No Linux on your Mac at all.

| Question | Answer |
|---|---|
| **Money** | **$0.** Public repo → unlimited free Actions minutes. Private repo → 2,000 free min/month; this build is ~5 min, so ~400 free runs/month. |
| **Time** | ~30 min to write the workflow once; each build ~5 min in the cloud (you do nothing but wait). |
| **Machine impact** | **Zero.** Nothing installed or run locally. |
| **One-and-done?** | **Yes for the spike** — build the `.so` once, commit/download it, done. For production it becomes a normal CI build step (recurring only in the cloud, never on your Mac). |
| **Risk** | Lowest — it's the exact env the docs support. |

### Path C — Docker / Colima on the Mac (only if you want a *local* Linux loop)

**How it works:** Docker (or the free alternatives) runs a **Linux VM** on the Mac; on Apple Silicon that's
an **arm64 Linux VM** via Apple's Virtualization framework. Inside a `ubuntu:22.04` container you install the
NDK + OpenCL deps and cross-compile, then copy the `.so` out of the container.

| Question | Answer |
|---|---|
| **Money** | **$0 with Colima / Podman / Rancher Desktop** (all free, open-source, run Linux containers on Mac). **Docker Desktop** specifically is free for personal use / small orgs but requires a **paid subscription (~$9–24/user/mo)** for companies >250 employees *or* >$10M revenue — so prefer Colima to avoid the licensing question entirely. |
| **Time** | One-time: install Colima (~15–30 min) + build the container image with NDK+OpenCL (~20–40 min, then cached). Per-build after that: ~2–5 min. |
| **Machine impact** | A background **Linux VM**: consumes **RAM while running** (configurable, ~2–4 GB) + **disk** for the VM image and container layers (~5–15 GB). It's isolated (doesn't touch the host toolchain) and can be **stopped/deleted anytime** (`colima stop` / `colima delete`). It does *not* run unless you start it. |
| **One-and-done?** | The **container image** is built once and cached (reused every future build). The **VM/daemon must be running** *whenever you rebuild the native GPU lib* — so it's a **recurring build-time dependency for OpenCL rebuilds only**. A normal app that doesn't ship the OpenCL backend never touches it. For future *unrelated* apps you'd only spin it up if they too need a Linux-only cross-compile. |
| **Risk** | Low (it's a real Linux env) but the heaviest setup + the only path with ongoing local resource cost. |

---

## Recommendation & sequencing

1. **Try Path A** (native Mac cross-compile) — cheapest, no new deps, and likely works. Timebox to ~90 min.
2. **If A hits a Linux-ism, use Path B** (GitHub Actions) — $0, zero machine impact, one-and-done for the spike.
3. **Reach for Path C (Colima, not Docker Desktop)** only if you specifically want a repeatable *local* Linux
   build loop — accept a background VM + ~10 GB disk as the cost.

**Net answer to "is it one-and-done or every time?":** For *this spike*, it's **one-and-done** on every path
— build `libggml-opencl.so` once, drop it in, measure. A Linux env (Docker/Colima) is a **build-time-only**
tool, needed *only when you rebuild the native GPU library* (i.e., when bumping llama.cpp), and **never** for
running the app or for future apps that don't need a Linux-only cross-compile. The resulting `.so` can be
committed so end-users and most rebuilds never see it.

## Where this slots in

This is the **S74-input GPU measurement** (or a Track-B build step). It does **not** block the S74 decision:
the CPU numbers already characterize the *fallback floor*, and the go/no-go can be made on CPU alone if the
GPU path is deferred. If pursued, the deliverable is one number: **Adreno OpenCL tok/s for Bonsai-4B-Q1_0 on
the SD8 Gen 3**, compared against the ~7.4 tok/s CPU-optimized baseline — the evidence for whether GPU-first
lifts the model into comfortable-UX territory.
