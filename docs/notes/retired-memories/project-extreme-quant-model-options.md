---
name: project-extreme-quant-model-options
description: "Bonsai 1-bit/ternary GGUF sizes + the two options (upgrade-at-weight / ship-bundled) they open, and the prose-read gate that decides them"
metadata: 
  node_type: memory
  type: project
  originSessionId: 8b0499fe-1302-4f15-876f-0fb3a7aafc4c
---

> **RETIRED S82 — not wrong, no longer in live use.** **The decision it existed to inform is made** — S74 GO, Bonsai-4B-Q1_0 bundled at 572 MB, one llama.cpp narrator for both platforms. Retained as the record of *why* that model, and of the sizes if bundling is ever re-costed.


Research pass 2026-07-27 (triggered by *Bonsai 27B*, PrismML) into breaking the E2B armature floor
and/or escaping fetch-at-first-run. Bonsai = 1-bit (Q1_0) / ternary (Q2_0) post-training quants of
Qwen3.6, shipped as **mainline-llama.cpp GGUFs** (Q1_0 merged upstream; Q2_0 on CPU/Metal/Vulkan).

**Verified `prism-ml` HF file sizes:** Bonsai 4B Q1_0 = **572 MB**; Bonsai 8B Q1_0 = **1.16 GB**;
Ternary 4B Q2_0 = **1.07 GB**; Ternary 8B Q2_0 = **2.18 GB**. (BF16 4B = 8.05 GB, 8B = 16.4 GB.)

**Two options this opens (vs our Gemma 3 E2B int4 ~1 GB / LiteRT / fetched):**
- **A — upgrade at ~our download weight:** Bonsai 8B Q1_0 (1.16 GB, 8B-class) or Ternary 4B (1.07 GB).
- **B — ship bundled, no fetch:** Bonsai 4B Q1_0 (572 MB) clears the **1 GB Play install-time
  asset-pack** ceiling (raw APK limit is 200 MB — nothing LLM fits there; install-time pack = shipped
  with install, present at launch). It's ½ our download AND a bigger param-class than our 2B.

**Why:** both are a runtime swap off LiteRT-LM to llama.cpp (or Cactus / RunAnywhere-QHexRT on Hexagon
v75, which our SD8 Gen 3 has). Gemma 4 E4B int4 (3.66 GB, same LiteRT) is the *no-swap* capacity
control but too big to bundle.

**How to apply:** the gate is a **host-side human prose read**, NOT benchmarks — "Bonsai 8B" at 1-bit
is not 8B-quality (param-class ≠ quality; retention numbers are MMLU-style; below 2 bits "learns
different representations"). Our floor is prose-shaped, which no benchmark touches
([[feedback-judge-content-not-shape]], [[feedback-good-clue-not-no-defects]]). Cheapest-first:
E4B control on the existing bench → Mac llama.cpp read on the S66 `ab-anchors.json` set → device →
bundle mechanics. It's a new `PlaceNarrator` adapter, so it de-risks a Track-B model choice
([[project-android-poc-interim]]). Full plan: `docs/plans/extreme-quant-model-spike.md`.

**S69 read DONE (host-side, 4B + 8B Q1_0 vs E2B on the 10-place set; Q1_0 is mainline llama.cpp, NO
fork; Ternary Q2_0 needs the PrismML fork — mainline won't load it, tensor-offset mismatch).** Result:
**4B Q1_0 (572 MB) = best PROSE** (real voice, day-as-story) **but confabulates wrong-for-place +
never terminates**; **8B (1.16 GB) = more grounded but LEAKS the answer** (names country/city/language)
+ geography confab ("St. Louis" for DC); **8B did NOT beat 4B** (param-class ≠ quality, live). **Neither
is a drop-in win — but the prose is richer, not worse; they fail on truth + not-leaking, the two things
our harness protects.** **Reframe (user): much of the badness is our E2B-tuned harness NOT transferring**
(single-shot, no best-of-N/leak-pick, E2B-era rails) — failures split into instruction-following (leaks →
tunable) vs confabulation (maybe 1-bit ceiling), NOT yet separated. **The prize is the 4B BUNDLE** (572 MB
fits the pack, kills first-run fetch) — bankable only if the 4B is made reliable → **next = a Bonsai-4B
tuning pass** (port E2B levers, answer fixable-vs-ceiling): `docs/plans/bonsai-4b-tuning-pass.md`. Host-side
harness reusable at `~/StudioProjects/quant-spike/`; on-device tier is **Gemma 4** E2B (not 3).

**S70 tuning pass DONE — mostly a HARNESS gap, not a 1-bit ceiling; go-leaning on the 572 MB bundle.**
Built `~/StudioProjects/quant-spike/tune_opener.py` (best-of-5, temp locked 0.5). **v4 LOCKED** produces
terminating + ~0-leak + paints-BETTER-than-E2B + mostly-grounded days at 572 MB. The winning move was
**SUBTRACTION, not more E2B levers** ([[feedback-subtract-dont-port-for-new-model]]): v3 stripped the E2B
richness-push (*"paint every sense"* = an instruction to over-generate) + framed the artifact as a **short
note** → **termination SOLVED** (self-terminates once purpose gives it a model of "done"; picks 10/10 clean,
410w→243w). v4 killed the two *invited* confab classes (no sign-quote invitation; food-from-eateries-only) +
belt-and-suspenders `--jinja`/`top_k 20`/`<|im_end|>` stop. v5 (describe-don't-assert) = whack-a-mole →
**v4 is the floor of what prompt buys; the rest is the model** (Bonsai's S57-armature-floor). **Residual =
low-frequency factual-recall confab about landmarks** (Kaaba-as-red-sandstone) = the **info-gap** 1-bit
residual (research: 1-bit degrades recall/instruction-following ≫ fluency — arxiv 2506.09104, BitNet JMLR;
no higher-bit 4B exists, control = stock Qwen3-4B Q8).
See `docs/dev-logs/sessions/session-70-bonsai-4b-opener-tuning.md`.

**S71 information-sufficiency DONE — the info-gap is REAL and structured facts close it; opener "go" firmer.**
Host-side (`fetch_context.py` re-fetches the SAME 10 anchors by title + byte-ports `parseListings`/`cleanWikitext`;
byte-identical v4 scaffold). **L1** = each picked stop + its listing **description** (the field the app strips
to a bare name): the marquee Kaaba red-sandstone confab → **5/5 corrected** to black-cloth (facts lifted from
the fed text), broad faithful use (Hadrian's mausoleum, Lincoln's Emancipation draft, black rice, Verona flint
arrowheads — verified against source), leak-cost **neutral-to-better** (Mecca 3/5→0/5), termination intact,
**reproduced 10/10 clean**. **L2** (+ Understand prose) = **no faithful gain, leaks up 7/10 + confab-elaboration
(invented signage)** → **structured wins at 1-bit; feed listing DESCRIPTIONS, not raw article prose** (Track-B
data-layer spec; flavour-B/[[agentic-retrieval-pcc]] retrieval should return structured facts). Breakpoint:
*at 1-bit, prose survives, faithful use of provided **structured** facts survives, faithful use of **prose** does
not.* Leaks-vs-clues correction encoded in the leak-check ([[feedback-answer-leak-definition]]). Live-facts
lever ([[project-live-facts-lever]]). See `docs/dev-logs/sessions/session-71-information-sufficiency.md`.

**Model swap is NOT decided — ON-DEVICE viability is the gate (S71 research).** Only the OPENER (1 of 3
generation surfaces) is validated, all host-side on a Mac. Before more Bonsai work: does 572 MB Q1_0 run
*acceptably* on a real device? Runtime = official **`llama.android`** JNI (arm64-v8a, NDK/CMake); mainline
llama.cpp **already runs Bonsai-Q1_0** (Android = cross-compile — arch/quant load, GPU+perf is the risk); **no
KMP-native binding** (wrap JNI behind `PlaceNarrator`/`expect-actual`); **572 MB → install-time asset pack**
(base APK capped 200 MB — corrects the old "1 GB ceiling" note: the ceiling is the *asset-pack* one, ~1–4 GB).
**Decision-shaping catch: Q1_0 is CPU-BOUND on mobile** — Vulkan broken on Adreno, Qualcomm's OpenCL Adreno
backend = **Q4_0-only** → no GPU accel for 1-bit → runs on the CPU. Silver lining: CPU-bind removes the GPU-driver
gate → **wider device compatibility** (any arm64 Android 8+, ~6 GB RAM, older devices included); the tradeoff is
usability-by-SoC (flagship ~high-single-digit tok/s for a 4B; mid-range = S74's open question). **Plan: S72 PLAN
→ S73 BUILD (emulator→real device, throwaway spike NOT Track-B) → S74 TEST → DECIDE** (rebuild pipeline around
Bonsai, or re-orient + write it up). Seed doc: `docs/plans/on-device-bring-up.md`. Verify the mobile-backend
facts against live llama.cpp docs in S72 ([[feedback-verify-current-standards]] — landscape moves fast).

**S72 PLANNING DONE (2026-07-31) — the "Q4_0-only" catch above is PARTLY OUTDATED (verified against live docs).**
Current `OPENCL.md` lists supported types as `Q1_0, Q4_0, Q4_1, Q5_0, Q5_1, Q8_0, Q4_K, Q5_K, Q6_K, MXFP4,
IQ4_NL` — **Q1_0 IS now Adreno-GPU-supported** (moved since the S71 seed). Nuance: only Q4_0/Q4_1/Q4_K/MXFP4
have Qualcomm's *optimized* prebuilt MUL_MAT kernels; **Q1_0 runs via the general (un-optimized) path** — so
GPU is "runs, unknown if it beats CPU," not "won't load." Other verified facts: **`llama.android` still the
route** (CPU build Mac-buildable, OpenCL build wants Linux + android-28); **BitNet.cpp/T-MAC N/A** (need
BitNet-*architecture* b1.58 models, not our Qwen3-derived Q1_0); **Hexagon = Q4_0-only, out of scope**; **PAD
ceiling 1–4 GB, 572 MB clears it**. **Decisions locked:** spike in the **bench `androidApp`** (throwaway);
**measure-first** on tok/s (bar set in S74); devices = **SD8 Gen 3 + a mid-range** + emulator smoke. ⇒ S73 is
**CPU-first**, OpenCL an optional stretch measurement. Build plan written into `docs/plans/on-device-bring-up.md`.

**S73 BUILD DONE (2026-07-31) — the spike RUNS; CPU is a throttled ~7.4 tok/s floor → pivot to GPU.** Built in
the bench `androidApp` (throwaway): NDK r28c + CMake 3.31.6; a **lean hand-written JNI wrapper**
(`androidApp/src/main/cpp/wend_llama.cpp`, ~160 lines over llama.cpp's C API — jinja chat template +
`common_sampler` matching the host harness exactly, NOT the heavier upstream `com.arm.aichat` module); CPU-only
CMake (`GGML_BACKEND_DL`+`CPU_ALL_VARIANTS` → 7 runtime CPU variants); a `:bonsai`-process runner replaying the
byte-identical v4 opener over the 10 S71 anchors. Gotchas: **`useLegacyPackaging=true`** (else the backend
dir-scan finds no `.so`) + **`configChanges`** (rotation race). **Gate = RUNS ✅**: emulator 8.62 tok/s mean over
10, load 814 ms, **quality HOLDS** (same v4 character/termination/leak-profile as host-side; runtime swap
LiteRT-LM→llama.cpp proven). **Acceptable on a real flagship = BORDERLINE**: SD8 Gen 3 (OnePlus SM8650) CPU
~5–6 → **~7.4 tok/s optimized** (Flash-Attn off +43% prefill; 6 threads +22% gen), ~85 s/opener. Two stacked
limiters: **(1) fundamental** — Q1_0 uses llama.cpp's *general* un-optimized kernel (the SD8's i8mm/`MATMUL_INT8`
only accelerates Q4_0-family — S72 predicted it); **(2) device policy** — OnePlus governor pinned cores at
~1.9 GHz vs ~3.3 GHz peak even under load (unfixable in-app; if boosted, ~7.4→~12–13). So ~7.4 is the
**CPU-*fallback* floor**. **Design pivot (user): fastest accelerator first, CPU fallback** → the **Adreno OpenCL
GPU** is the next tier (S72: Q1_0 now OpenCL-supported via general kernel); deferred (needs a Linux-ish build —
options + cost/impact/recurrence in `docs/plans/on-device-gpu-opencl-build.md`: **try native Mac cross-compile →
free GitHub Actions runner → Colima; no Docker Desktop needed**). **Not done: GPU measurement, mid-range device,
S74 DECIDE.** See `docs/dev-logs/sessions/session-73-on-device-bonsai-bringup.md`.

**S74 GPU tier DONE (2026-08-03) — the borderline flips to GO-leaning; the GPU wins decisively.** Built the
Adreno OpenCL backend for the spike: the OpenCL toolchain (Khronos headers + ICD-loader) **cross-compiled
clean on macOS via the NDK** — the flagged Linux-ism risk did NOT bite, **GitHub Actions fallback never
needed** (captured as `androidApp/opencl-setup.sh`). `GGML_OPENCL` behind a **`-PwendOpencl`** opt-in that
**fails loudly if the cross-compiled prefix is missing** (no silent CPU-only downgrade); with
`GGML_BACKEND_DL` on, ggml-opencl builds as a loadable `libggml-opencl.so`. JNI gained `n_gpu_layers` +
`nativeFreeModel` + `nativeBackendInfo`; the runner runs **GPU then CPU in one session** (shared thermal → a
controlled A/B). **The one gotcha — vendor-driver resolution:** first run fell back to CPU (`ggml_opencl:
platform IDs not available`) because `libggml-opencl.so`'s `NEEDED libOpenCL.so` bound to **LiteRT's bundled
80 KB ICD-loader `libOpenCL.so`** (finds no platforms — no `/vendor/etc/OpenCL/vendors` manifest on-device).
**Fix: exclude LiteRT's `libOpenCL.so` from the APK under `-PwendOpencl`** so the name resolves to the vendor
Adreno driver (`/vendor/lib64/libOpenCL.so`, in `/vendor/etc/public.libraries.txt`, loaded via the manifest's
`<uses-native-library>`, self-enumerating) → Adreno 750 enumerated, 36/36 layers on GPU. **Result (SD8 Gen 3,
10 v4 openers): GPU 15.14 tok/s vs same-session CPU 5.27 = 2.87×; ~2× vs S73's best CPU ~7.4; prefill ~18×
faster** (Q1_0 general kernel makes CPU prefill *slower* than gen — 500–650 tok in 63–86 s — vs 3.5–6.5 s GPU)
**→ opener wall-clock ~25 s (was ~85 s); quality HOLDS on GPU** (unchanged v4 profile; compute-backend swap
doesn't touch output). **⇒ on the GPU-first / CPU-fallback design, Bonsai-4B-Q1_0 runs comfortably on a
flagship.** The S72 general-kernel caveat stands (GPU wins *through* it; an optimized kernel widens the gap).
Reproducible: `bash androidApp/opencl-setup.sh` → `./gradlew :androidApp:assembleDebug -PwendOpencl`. **Old-device
datapoint — OnePlus 6T (SD845 / Adreno 630 / Android 11) = UNUSABLE on CPU:** GPU didn't engage (old Adreno
driver; the GPU-first→CPU-fallback logic degraded correctly), 6 GB RAM held the model (685 ms load, no OOM), but
CPU = **1.21 tok/s gen + 309 s prefill = ~8 min/opener** (killed after 1). ⇒ **the "wide CPU compat / any arm64
Android 8+" hope is DEAD for usable UX — on-device Bonsai-4B-Q1_0 is GATED ON A MODERN GPU** (recent Adreno +
working OpenCL driver — `OPENCL.md` verifies SD 8 Gen 1/2/3, 8 Elite, X Elite); CPU-fallback is a correctness
safety net, not a viable tier on weak silicon. **⇒ formal S74 DECIDE = GO, device-range SCOPED to recent
flagships/premium** (~2022+ Snapdragon 8-series). Next = rebuild the pipeline around Bonsai behind the Track-B
`PlaceNarrator` seam (GPU-first/CPU-fallback narrator, `GemmaEngine` shape) → new-product-app plan; the
device-range scoping is a Track-B target-device input (min spec ≈ SD 8 Gen 1). Only the OPENER is validated on
Bonsai (1 of 3 surfaces); clue+verdict still need the host→device treatment as the pipeline ports. See
`docs/dev-logs/sessions/session-74-gpu-opencl-bringup.md`.

## Detail carried in the index (moved here S82)

Bonsai 1-bit/ternary GGUF sizes (4B Q1_0=572MB bundleable, 8B Q1_0=1.16GB) → upgrade-at-weight / ship-bundled; gate = host-side prose read. **S70: v4 LOCKED, opener paints ≥E2B at 572MB via SUBTRACTION. S71: info-sufficiency proven — L1 (structured listing DESCRIPTIONS) closes the recall-confab (Kaaba 5/5 corrected), used faithfully, reproduced 10/10 clean; L2 (raw prose) = the boundary (more leaks, no gain) → feed structured facts not prose. Opener "go" firmer. BUT model swap NOT decided — only opener (1/3 surfaces) validated, all host-side → ON-DEVICE viability is the gate: S72 PLAN→S73 BUILD→S74 TEST→decide. Q1_0 is CPU-bound on mobile (Vulkan broken on Adreno, OpenCL=Q4_0-only) = wider device compat but CPU tok/s is the S74 measure; `llama.android` JNI; 572MB=install-time asset pack. S72: Q1_0 now Adreno-OpenCL-supported (general kernel). S73 BUILD: spike RUNS, flagship CPU borderline ~7.4 tok/s (Q1_0 general kernel + governor throttle) → pivot to GPU. S74 GPU tier: OpenCL cross-compiled clean on Mac (no CI fallback needed); gotcha = LiteRT's bundled libOpenCL.so ICD-loader shadowed the vendor driver → excluded it under `-PwendOpencl` → Adreno 750 enumerates. GPU 15.14 vs same-session CPU 5.27 tok/s (2.87×), prefill ~18× faster, quality holds. Old-device 6T (SD845/Adreno 630): GPU didn't engage (fallback worked), 6GB held model, but CPU ~1.2 tok/s + 5-min prefill = ~8min/opener UNUSABLE → "wide CPU compat" hope DEAD; gated on modern GPU. **Formal S74 DECIDE = GO, device-range SCOPED to recent flagships (~2022+ SD8-series). Next = rebuild pipeline around Bonsai behind Track-B PlaceNarrator seam (GPU-first/CPU-fallback) → new-product-app plan; only OPENER validated on Bonsai, clue+verdict still owed.**
