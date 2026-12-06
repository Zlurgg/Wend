# On-device Bonsai bring-up — the gating viability test (S72 plan · S73 build · S74 test → decide)

> **Seed doc, written S71-close (2026-07-30).** This is the *input* to the S72 planning session, not the
> finished plan ([[feedback-session-separation]] — planning is S72's job). It carries the agreed 3-session
> structure, the current on-device research, and the pass criteria, so S72 resolves open questions rather
> than re-discovering the landscape. **The gating question the whole Bonsai plan hinges on: does
> Bonsai-4B-Q1_0 (572 MB) run *acceptably* on a real Android device?** Until that's answered, all other
> Bonsai work (clue pipeline, verdict voice, Track-B) is potentially wasted.

Read alongside: [`extreme-quant-model-spike`](extreme-quant-model-spike.md) (the runtime-swap concept),
[`session-71`](../dev-logs/sessions/session-71-information-sufficiency.md) (why the opener is derisked and
on-device is now the gate), [[project-extreme-quant-model-options]], [[project-emulator-litertlm-constraints]].

> **Framing reminder (S72):** this whole repo is the **bench / dev piece** — a research artefact, never
> productionised. The S72–74 on-device work all happens **here**, in the bench `androidApp`, as a throwaway
> spike. The *new product app* is a separate, later build, planned only **after** all open design questions
> (this on-device gate included) are resolved; it inherits the methodology + lessons, not this code.

## S74 results (2026-08-03 — GPU tier measured; the borderline verdict flips → GO-leaning)

**Built** the Adreno OpenCL GPU backend for the spike (see
[`session-74`](../dev-logs/sessions/session-74-gpu-opencl-bringup.md)): OpenCL toolchain
**cross-compiled clean on macOS** (Khronos headers + ICD-loader via the NDK — the handover's flagged
Linux-ism risk did NOT bite; GitHub Actions fallback never needed; captured as
`androidApp/opencl-setup.sh`); `GGML_OPENCL` behind a **`-PwendOpencl`** opt-in that **fails loudly**
if the prefix is missing (no silent CPU-only downgrade); GPU offload + tier detection in the JNI
wrapper; the runner now runs **GPU then CPU in one session** for a controlled A/B.

**The gotcha (vendor-driver resolution):** first run fell back to CPU
(`ggml_opencl: platform IDs not available`) because `libggml-opencl.so`'s `NEEDED libOpenCL.so` bound
to **LiteRT's bundled 80 KB ICD-loader `libOpenCL.so`**, which found no platforms (no
`/vendor/etc/OpenCL/vendors` manifest on this device). Fix: **exclude LiteRT's `libOpenCL.so` under
`-PwendOpencl`** → the name resolves to the vendor Adreno driver (`/vendor/lib64/libOpenCL.so`, in
`public.libraries.txt`, loaded via `<uses-native-library>`, self-enumerating). Then: Adreno 750
enumerated, 36/36 layers on GPU.

**Gate answer — RUNS ACCEPTABLY on a flagship: YES (GPU).** SD8 Gen 3, 10 v4 openers:

| Tier | Mean gen tok/s | Prefill (500–650 tok) | Opener wall-clock |
|---|---|---|---|
| **GPU (Adreno OpenCL)** | **15.14** (10.95–18.58) | **3.5–6.5 s** | **~21–35 s** |
| CPU (same session) | 5.27 | 63–86 s | ~85–134 s |

**2.87× gen** same-session, **~2×** vs S73's best CPU ~7.4, **prefill ~18× faster** (the Q1_0 general
kernel makes CPU prefill *slower* than gen; GPU near-instant) → the felt opener latency collapses from
~85 s to ~25 s. **Quality holds on GPU** (unchanged v4 profile). **⇒ the S73 "borderline" flips to
GO-leaning on the user's GPU-first / CPU-fallback design.** The Q1_0-general-kernel caveat (S72) stands
— GPU wins comfortably *through* the general path, so an optimised kernel would only widen the gap.

**Old-device datapoint — OnePlus 6T (SD845 / Adreno 630, Android 11) = UNUSABLE on CPU.** GPU tier did
NOT engage (old Adreno driver → `no GPU backend registered`; **our fallback logic degraded correctly**),
6 GB RAM held the model (loaded 685 ms, no OOM), but **CPU is unusable**: opener 1 = **1.21 tok/s gen +
309 s prefill = ~8 min/opener** (killed after 1, conclusive). ⇒ **the "wide CPU compat / any arm64
Android 8+" hope is DEAD for usable UX** — on-device Bonsai-4B-Q1_0 is **gated on a modern GPU** (recent
Adreno + OpenCL driver); CPU-fallback is a correctness safety net, not a viable tier on weak silicon. So
the GO is **device-range scoped to recent flagships** (~2022+ Snapdragon 8-series), not mid/old.

**Formal S74 DECIDE = GO (scoped).** Reproducible build: `bash androidApp/opencl-setup.sh` →
`./gradlew :androidApp:assembleDebug -PwendOpencl`.

## S73 results (2026-07-31 — BUILD done, the spike RUNS; CPU is the throttled floor)

**Built** (all in the bench `androidApp`, throwaway — see [`session-73`](../dev-logs/sessions/session-73-on-device-bonsai-bringup.md)):
NDK r28c + CMake 3.31.6 toolchain; a lean hand-written JNI wrapper (`src/main/cpp/wend_llama.cpp`) over
mainline llama.cpp (jinja chat template + `common_sampler` matching the host harness exactly); CPU-only CMake
(`GGML_BACKEND_DL`+`CPU_ALL_VARIANTS` → 7 runtime-selected CPU variants); a `:bonsai`-process runner replaying
the **byte-identical v4 opener** over the 10 S71 anchors. Gotchas fixed: `useLegacyPackaging=true` (else the
backend dir-scan finds no `.so`), `android:configChanges` (rotation race). Release build clean (32 MB APK).

**Gate answer — RUNS: ✅.** Emulator (arm64-on-M-series): load 814 ms, **8.62 tok/s mean** over 10 openers,
**quality holds** (same v4 character/termination/leak-profile as host-side). The runtime swap LiteRT-LM →
mainline llama.cpp is proven end-to-end. **ACCEPTABLY on a real flagship: borderline.** SD8 Gen 3 (OnePlus
SM8650) CPU: ~5–6 → **~7.4 tok/s optimized** (Flash-Attn off = +43% prefill; 6 threads = +22% gen). Two
stacked limiters: **(1) fundamental** — Q1_0 uses llama.cpp's *general* un-optimized kernel (the SD8's i8mm
can't engage — S72 predicted it); **(2) device policy** — the OnePlus governor pinned cores at ~1.9 GHz vs
~3.3 GHz peak even under sustained load (unfixable in-app; if it boosted, ~7.4 → ~12–13). So **~7.4 tok/s is
the CPU-*fallback* floor** (~85 s/opener incl. prefill = borderline UX).

**Design pivot (user): fastest accelerator first, CPU as fallback** (the `GemmaEngine` GPU-first shape). ⇒
the **Adreno OpenCL GPU** is the next tier to measure (S72: Q1_0 now OpenCL-supported via the general kernel).
Deferred — needs a Linux-ish build. Options + costs: [`on-device-gpu-opencl-build`](on-device-gpu-opencl-build.md)
(try native Mac cross-compile → free GitHub Actions runner → Colima; **no Docker Desktop needed**).

**Not done:** GPU measurement · mid-range device (only the SD8 was connected) · S74 DECIDE. **Next: build +
measure the Adreno OpenCL tier, then S74 DECIDE with both numbers — OR S74 DECIDE on the CPU floor alone**
(~7.4 tok/s throttled flagship is a valid no-go/reorient input).

## S72 resolutions (2026-07-31 — decisions + live-docs verification)

**Decisions locked this session:**
- **Spike home (Q3):** the **bench `androidApp`** — reuse the existing Gradle/NDK/staging setup, throwaway
  after the go/no-go. No worktree isolation, no clean scaffolding ([[feedback-engineering-bar]]).
- **Speed threshold (Q4):** **measure first, set the bar in S74** — don't pre-commit a tok/s number; S73
  measures CPU (and optionally OpenCL) tok/s, then we judge the real opener UX against it.
- **Test devices (Q5):** **SD8 Gen 3 (flagship, best case + the OPENCL.md-verified device) + a mid-range
  arm64 device** — the mid-range is where the "wide CPU compat" claim actually gets stress-tested; that's
  the real question mark. Emulator (x86 CPU) is a functional smoke test only.

**Live-docs verification (Q2 — the landscape MOVED since the S71 seed):**
- **Q1_0 is now GPU-supported on the Adreno OpenCL backend.** The current
  [`OPENCL.md`](https://github.com/ggml-org/llama.cpp/blob/master/docs/backend/OPENCL.md) lists supported
  data types as `Q1_0, Q4_0, Q4_1, Q5_0, Q5_1, Q8_0, Q4_K, Q5_K, Q6_K, MXFP4, IQ4_NL` — **Q1_0 is on the
  list.** This overturns the S71 seed's "OpenCL Adreno = Q4_0-only → CPU-bound" assumption. **Nuance:** only
  `Q4_0/Q4_1/Q4_K/MXFP4` have Qualcomm's *optimized* prebuilt MUL_MAT kernels — **Q1_0 runs via the general
  path** (functional, not hand-tuned-fast). Verified on SD8 Gen 3 / 8 Elite; OpenCL build wants
  `-DANDROID_PLATFORM=android-28` (Android 9) + an Ubuntu-22.04 host.
- **`llama.android` is still the recommended route** — the repo's pre-built Kotlin/JNI module, CMake
  `arm64-v8a`, CPU multithread + Vulkan. The **CPU build is host-agnostic (Mac-buildable)**; the OpenCL
  build wants Linux.
- **BitNet.cpp / T-MAC do NOT apply.** Their 1.37–5.07× ARM speedups require **BitNet-*architecture*
  (b1.58 ternary) models**; Bonsai-4B-Q1_0 is a Qwen3-derived model quantized to Q1_0, so it runs on stock
  llama.cpp CPU/GPU kernels — don't pull BitNet.cpp in.
- **Hexagon NPU is out of scope** — real perf (Llama-3.2-1B Q4_0 ~51 tok/s gen) but **Q4_0 only, no Q1_0**.
- **PAD bundling de-risked (Q6):** install-time asset-pack ceiling is 1–4 GB depending on source; **572 MB
  clears both.** Confirm exact staging-to-app-storage mechanics during the build.

**Net effect on the plan:** three viable on-device paths now exist (was "CPU-bound only"), in ascending
build cost — **(1) CPU arm64 NEON** (always works, Mac-buildable, the functional-smoke + baseline path),
(2) Vulkan (skip on Adreno), **(3) OpenCL Adreno** (now runs Q1_0, general kernel, a *stretch measurement*
if CPU disappoints). ⇒ **S73 is CPU-first; OpenCL is an optional second measurement on the SD8 Gen 3, not
a prerequisite.**

## S73 build plan (the throwaway viability spike — CPU-first)

Target: prove Bonsai-4B-Q1_0 **loads, runs the v4 opener, and yields a CPU tok/s number** on real silicon.
Sequence emulator (functional) → SD8 Gen 3 → mid-range. All in the bench `androidApp`, throwaway.

1. **Integrate `llama.android` into the bench `androidApp`.** Pull the module (or hand-build the `.so` +
   thin JNI wrapper), CMake `arm64-v8a` / `android-26` (CPU) / Vulkan-off, ship the `.so` in `jniLibs`.
   Wire it behind a minimal Kotlin call surface — **no `PlaceNarrator`/expect-actual seam yet** (that's
   Track-B; the spike just needs a callable path).
2. **Stage the 572 MB `.gguf` to app-owned storage** for mmap (the [[project-emulator-litertlm-constraints]]
   staging lesson — copy from asset/adb-push to `filesDir`, set the working dir). For the spike, adb-push
   is fine; PAD wiring is a Track-B concern, only *confirm the size ceiling* here.
3. **Emulator smoke test** — x86/CPU. Confirms load + a generation completes end-to-end (functional only;
   ignore perf — no real silicon).
4. **Real device — SD8 Gen 3.** Run the **v4 opener scaffold** (same prompt as the S71 L1 host-side reads)
   on-device. Capture: (a) loads without OOM (watch the ~1.5–2 GB working set), (b) tok/s (generation),
   (c) the actual opener text for a quality-holds read vs host-side.
5. **Real device — mid-range arm64.** Same run; this is the wide-compat stress test.
6. **(Optional stretch) OpenCL Adreno on the SD8 Gen 3** — only if CPU tok/s disappoints. Linux host build,
   `android-28`, Q1_0 general kernel. A second measurement, not a gate.

## S74 test → decide

Run the pass criteria below (thresholds set from the S73 measurements, per the measure-first decision).
Then the fork: **rebuild the pipeline around Bonsai** (go) — which kicks off the *new product app* plan —
**or re-orient + write the investigation up** (a genuine no-go is a valid deliverable/breakpoint).

## The three sessions (agreed S71)

1. **S72 — PLAN.** Resolve the open questions below; produce the S73 build plan (integration approach
   chosen, task breakdown, exact pass thresholds). No code.
2. **S73 — BUILD.** Stand up llama.cpp + Bonsai-4B-Q1_0 on-device: **emulator first (functional smoke
   test), then real device.** A **throwaway viability spike** in the bench app or a minimal harness —
   **NOT** the Track-B clean build ([[feedback-engineering-bar]]; don't invest in production scaffolding
   before the green light).
3. **S74 — TEST → DECIDE.** Run the pass criteria on a real device. Then: rebuild the pipeline around
   Bonsai (if go), or re-orient and write the investigation up (a genuine no-go is a valid deliverable).

## What S71 research already established (verify against live docs in S72 — landscape moves fast)

**The runtime "how":**
- **Base:** the official **`llama.android`** module (llama.cpp's own JNI/Kotlin bindings) is the
  recommended path. Build from source with NDK/CMake: `-DANDROID_ABI=arm64-v8a
  -DANDROID_PLATFORM=android-26`, ship the `.so` in `jniLibs` (arm64-v8a only).
- **Arch/quant already proven:** mainline llama.cpp runs Bonsai-Q1_0 today (it's what the S69/S70/S71
  host-side loop uses — homebrew `llama-server`). Android is a cross-compile of the same code; the arch
  + Q1_0 quant load. The Android-specific risk is **GPU backend + perf**, not "will it load."
- **KMP:** there is **no KMP-native binding**. Wrap `llama.android`'s JNI on the Android side, expose it
  through the `PlaceNarrator` seam via `expect/actual` (Android `actual` = JNI wrapper).
- **Bundling 572 MB:** cannot go in the base APK (200 MB download cap) → ship as an **install-time asset
  pack** (present at launch, no first-run fetch; clears the ~1–4 GB install-time ceiling). This *is* the
  bundle prize; confirm the current PAD mechanics in S72.

**The catch — Q1_0 is CPU-bound on mobile (decision-shaping):**

> **⚠️ Partly SUPERSEDED by S72 live-docs verification (see "S72 resolutions" above).** Q1_0 is now on
> the Adreno OpenCL supported-types list — GPU is no longer "won't load," it's "runs via the general
> (un-optimized) kernel, unknown whether it beats CPU." The rest of this section still holds as the
> *conservative* baseline: treat the spike as CPU-first, GPU as an optional stretch measurement.

- **Vulkan** (generic Android GPU backend) is **broken/poor on Adreno** (Qualcomm/Snapdragon — most
  flagships): models "fail to load."
- Qualcomm's **OpenCL Adreno backend** exists and is optimized for Snapdragon 8 Gen 1/2/3/Elite — **but
  the docs say it supports/optimizes `Q4_0` only.** Our **`Q1_0` would not GPU-accelerate there.**
- ⇒ on mainstream Android, Bonsai-4B-Q1_0 runs on the **CPU** (arm64 NEON; Hexagon NPU is a separate
  experimental path). **S74's real measurement is CPU tokens/sec for a 1-bit 4B.**
- **Silver lining:** CPU-bind removes the GPU-driver gate → **wider device compatibility** (any arm64
  Android 8+ device, older ones included; the 572 MB weights help RAM). The tradeoff is **usability by
  SoC tier** — see the map.

## Device-capability map (Bonsai-4B-Q1_0 via llama.cpp)

| Path | Needs | Runs our Q1_0? | Speed reality |
|---|---|---|---|
| **CPU (arm64-v8a)** | Android 8+ (API 26), ~4 GB RAM min / 6–8 GB comfortable | **Yes — the target** | Flagship (8 Gen 3 / Elite): cited on-device tests ~10 tok/s for a 3B, ~5 tok/s for 8B → a 4B lands high-single-digits. 1-bit may bandwidth-win but ARM 1-bit kernels are less optimized than Q4_0 — **must measure** |
| **Vulkan GPU** | Android 9/10+, Vulkan 1.1+ | Broken on **Adreno**; OK-ish Mali/Xclipse | Not reliable on Qualcomm — don't count on it |
| **OpenCL GPU (Adreno)** | Snapdragon 8 Gen 1+, recent driver | **No — Q4_0 only today** | Would need Q4_0 (bigger → hurts the bundle) |
| **Hexagon NPU** | Snapdragon HTP backend | Experimental/separate | Out of scope for the spike |

**Reach floor:** any modern arm64 Android phone, **Android 8+, ~6 GB RAM, CPU inference.** Compatibility
is wide *because* we're CPU-bound; the variable is **speed by SoC**, and mid-range is the question mark
S74 answers. (Emulator is x86/CPU, no Adreno → functional smoke test only; judge perf on real silicon.)

## S74 pass/fail criteria (set thresholds in S72)

1. **Loads** — 572 MB GGUF + llama.cpp runtime, no OOM (watch RAM on the ~1.5–2 GB working set).
2. **Runs the opener on-device** — the v4 scaffold, real device (not just Mac).
3. **Speed** — CPU tok/s vs the **E2B on-device baseline** we already have
   (`BenchmarkInfo.lastDecodeTokensPerSecond`). A ~350-token opener at <~3 tok/s (>2 min) likely fails
   the UX; pick the threshold in S72.
4. **Opener quality holds on-device** — same prompts as the L1 reads; does output match the host-side
   quality or shift on-device.

## Open questions for S72 to resolve — RESOLVED (see "S72 resolutions" above)

- **Q1 integration approach** → `llama.android` module (or hand-built `.so` + thin JNI), CPU-first, no
  seam yet. **Q2 mobile-backend reality** → verified: Q1_0 now Adreno-GPU-supported (general kernel),
  BitNet.cpp N/A, Hexagon out of scope. **Q3 spike home** → bench `androidApp`. **Q4 speed threshold** →
  measure-first, set in S74. **Q5 test devices** → SD8 Gen 3 + a mid-range + emulator smoke. **Q6 PAD** →
  572 MB clears the 1–4 GB ceiling; confirm staging mechanics at build time.

_Original question list (kept for reference):_

1. **Exact integration approach** — `llama.android` as a Gradle module vs a hand-built `.so` + JNI
   wrapper; how it sits behind `PlaceNarrator`/`expect-actual`. Verify current best practice
   ([[feedback-verify-current-standards]]) against live llama.cpp Android docs.
2. **Confirm the mobile-backend reality** against live `docs/backend/OPENCL.md` + `snapdragon/README.md`
   (is Q1_0 still Q4_0-gated on GPU? any new CPU 1-bit/ternary kernels — BitNet.cpp / T-MAC — worth
   pulling in?).
3. **Where the spike lives** — bench `androidApp` vs a fresh minimal harness. Throwaway either way.
4. **Speed threshold** — what tok/s counts as "acceptable" for the opener UX (and later clues).
5. **Test device(s)** — which real device(s) (the SD8 Gen 3 from prior sessions?) + an emulator smoke run.
6. **PAD bundling mechanics** — confirm current install-time asset-pack limits + how the `.gguf` is
   staged to app-owned storage for llama.cpp to mmap ([[project-emulator-litertlm-constraints]] staging
   lesson).
