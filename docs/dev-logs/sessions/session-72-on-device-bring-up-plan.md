# Session 72 — On-device bring-up: the plan (+ live-docs verification that moved the landscape)

**Type:** planning session (no code — [[feedback-session-separation]]). Produces the S73 build plan.

**The gate (unchanged):** does Bonsai-4B-Q1_0 (572 MB) run *acceptably* on a real Android device? The
opener is derisked host-side (S70 v4 lock, S71 L1 info-sufficiency), but it's 1 of 3 generation surfaces
and everything so far is on a Mac. On-device viability is the fork before any pipeline rebuild / Track-B.

## Framing re-confirmed

This whole repo is the **bench / dev piece** — a research artefact, never productionised. The S72–74
on-device work all happens **here**, in the bench `androidApp`, as a **throwaway spike**. The *new product
app* is a separate, later build, planned only after all open design questions (this gate included) are
resolved; it inherits the methodology + lessons, not this code.

## Live-docs verification (open Q2) — the landscape MOVED since the S71 seed

Re-verified against current llama.cpp docs ([[feedback-verify-current-standards]]):

- **Q1_0 is now GPU-supported on the Adreno OpenCL backend.** Current `OPENCL.md` lists supported types as
  `Q1_0, Q4_0, Q4_1, Q5_0, Q5_1, Q8_0, Q4_K, Q5_K, Q6_K, MXFP4, IQ4_NL` — **Q1_0 is on the list**, which
  overturns the S71 seed's "OpenCL Adreno = Q4_0-only → CPU-bound" assumption. **Nuance:** only
  `Q4_0/Q4_1/Q4_K/MXFP4` have Qualcomm's *optimized* prebuilt MUL_MAT kernels — Q1_0 runs via the **general
  (un-optimized) path**. So GPU is "runs, unknown if it beats CPU," not "won't load." Verified on SD8 Gen 3
  / 8 Elite; OpenCL build wants `-DANDROID_PLATFORM=android-28` (Android 9) + an Ubuntu-22.04 host.
- **`llama.android` is still the recommended route** — the repo's pre-built Kotlin/JNI module, CMake
  `arm64-v8a`, CPU + Vulkan. **CPU build is host-agnostic (Mac-buildable)**; OpenCL build wants Linux.
- **BitNet.cpp / T-MAC do NOT apply** — their 1.37–5.07× ARM speedups need **BitNet-*architecture* (b1.58
  ternary) models**; Bonsai-4B-Q1_0 is a Qwen3-derived model quantized to Q1_0, so it runs on stock
  llama.cpp kernels. Don't pull BitNet.cpp in.
- **Hexagon NPU out of scope** — real perf (Llama-3.2-1B Q4_0 ~51 tok/s gen) but **Q4_0 only, no Q1_0**.
- **PAD bundling de-risked (Q6)** — install-time asset-pack ceiling is 1–4 GB depending on source; **572 MB
  clears both.** Confirm exact staging mechanics at build time.

**Net effect:** three viable on-device paths now (was CPU-only) — (1) CPU arm64 NEON (always works,
Mac-buildable, the baseline path), (2) Vulkan (skip on Adreno), (3) OpenCL Adreno (now runs Q1_0, general
kernel, a *stretch measurement*). ⇒ **S73 is CPU-first; OpenCL is an optional second measurement.**

## Decisions locked

| Open Q | Decision |
|---|---|
| **Q3 spike home** | Bench `androidApp` — throwaway, reuse existing Gradle/NDK/staging; no worktree, no clean scaffolding ([[feedback-engineering-bar]]). |
| **Q4 speed threshold** | **Measure first, set the bar in S74** — no pre-committed tok/s number. |
| **Q5 test devices** | **SD8 Gen 3** (flagship best-case + the OPENCL.md-verified device) **+ a mid-range** arm64 (the wide-compat stress test) + emulator smoke. |
| **Q1 integration** | `llama.android` module (or hand-built `.so` + thin JNI), CPU-first, **no `PlaceNarrator` seam yet** (that's Track-B). |

## S73 build plan (throwaway, CPU-first, in the bench `androidApp`)

1. Integrate `llama.android` (CMake `arm64-v8a`/`android-26`/Vulkan-off, `.so` in `jniLibs`) behind a
   minimal Kotlin call surface.
2. Stage the 572 MB `.gguf` to app-owned storage for mmap ([[project-emulator-litertlm-constraints]]
   staging lesson); adb-push fine for the spike, only *confirm* the PAD ceiling here.
3. Emulator smoke test (x86/CPU) — load + a generation completes (functional only).
4. SD8 Gen 3 — run the **v4 opener scaffold**; capture load-without-OOM, tok/s, and the opener text for a
   quality-holds read vs host-side.
5. Mid-range arm64 — same run (the wide-compat stress test).
6. *(Optional stretch)* OpenCL Adreno on the SD8 Gen 3 if CPU tok/s disappoints — Linux host, `android-28`.

## S74 (next-next) — test → decide

Set the tok/s bar from S73's numbers, run the pass criteria (loads / runs the opener / speed / quality
holds), then the fork: **rebuild the pipeline around Bonsai** (go → kicks off the new-product-app plan) or
**re-orient + write the investigation up** (a genuine no-go is a valid breakpoint deliverable).

## Artifacts

- Plan doc updated with all of the above: [`on-device-bring-up`](../../plans/on-device-bring-up.md)
  (S72-resolutions block + S73 build plan; the stale "Q4_0-only" catch flagged as partly superseded).
- Memory corrected: [[project-extreme-quant-model-options]] (Q1_0-now-GPU-supported note appended).
