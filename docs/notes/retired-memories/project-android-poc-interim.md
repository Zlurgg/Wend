---
name: project-android-poc-interim
description: Settled target — Track-B IS the Android app (E2B fetched at first-run); iOS is a later KMP→PCC port
metadata: 
  node_type: memory
  type: project
  originSessionId: 92989de1-460c-4320-9484-20ebce8e9412
---

> **⚠️ STALE — checked S82.** This memory records: *Track-B = Android app, E2B fetched at first run*. **What is true now:** Both halves are gone. **E2B is deleted from the codebase (S80)** and the model is **Bonsai-4B-Q1_0, 572 MB, BUNDLED** (S74 GO) — not a ~1.5 GB first-run fetch. And iOS is no longer a later PCC port: **one llama.cpp narrator serves both platforms** (S75), so the fork collapsed. What survives: Android is still the first build.


**Updated 2026-07-13 (S56 close).** The Android build is no longer framed as an "interim PoC" — it is
**the real product**: **Track-B builds the Android app**, with the **current model (E2B) FETCHED as part
of the first-time run** (NOT bundled in the APK — keeps the download small, pulls the ~1.5 GB model on
first launch). **iOS is a LATER port:** if/when the Apple PCC entitlement lands, port what KMP allows and
**swap E2B → the PCC hosted models** ([[project-afm-gate-criterion]], [[project-ios-cloud-tier]]) — the
`PlaceNarrator` seam is exactly what makes that a layer-swap, not a rewrite. So iOS/PCC is not a blocker
on shipping Android; it's a future upgrade path. Sequencing agreed S56: **bench spike (this branch) →
planning session once happy → Track-B Android build.**

(Historical, 2026-06-29 framing:) the active work was a shippable Android PoC on the self-bundled (A1)
model while the iOS/PCC ideal was blocked on the entitlement grant (applied 2026-06-28). The model-gate
findings below still hold; the "interim/showcase" framing is superseded by the settled target above.

**Why Android self-bundled (A1):** manufacturer on-device (A2) is the only alternative and it's a
non-starter for an indie — fragmented/flagship-only/version-non-uniform on Android, and the *same
Gemma 4 family* as our E2B anyway (S33.5 research). There's no better Android model to graduate to; the
genuine upgrade is iOS→PCC, blocked. "Ship a smaller model to broaden reach" is measured-closed
(S23/S24: 1B int8 = 1.2 GB floor, sub-1GB content-dead).

**The plan (3 phases + deferred polish):** (1) **model gate** — pick the A1 model on evidence.
(2) **clue refinement** — clues are wired but never measured on the current S16/S29 pipeline; S32's
"don't over-invest E2B clues, tune AFM-side" premise is **void** now (the model ships), so refine the
weak lenses (LINGUIST/SOUND/WATCHER). (3) **game integration** — the game is baseline-config (omits
appetite×form), not drifted; wire the current opener config in. Full plan:
`docs/plans/android-showcase-poc.md`.

**Phase 1 CLOSED (S35–S36) — E2B holds the showcase. Goal (user reframe): good as possible, SMALL as
possible** → the test is "does a bigger model cross a floor E2B *can't*, worth the size?", not "is
bigger better." Per-AVD model auto-resolve infra (`ModelStaging.resolveModel`/`CANDIDATES`; one APK,
clean AVD per model — [[feedback-isolated-model-envs]]). The three-way:
- **E4B (3.66 GB, +41%): OUT (S35)** — cleared the S31 landmark-bleed floor + no #21 leak inversion,
  but left the gesture tic; marginal edge (same Gemma-4 family, not a tier change), +1.07 GB not worth it.
- **Gemma 3 4B ("same size, more capable"): UNDEPLOYABLE (S35)** — capable host-side (S22) but no stock
  `.litertlm` (only deprecated MediaPipe `.task`), can't self-convert a functional int4 (embedding floor
  + nightly rejects mixed precision), int8 ≈ 5 GB kills size-parity.
- **Trained Gemma 3 1B (1.2 GB, −54%): OUT (S36)** — the skipped S25 run, finally done on-device. Run
  through the current S29 appetite×form pipeline (off-distribution: it learned bare FORM tokens), tested
  **content through the real pipeline**. **Base-capacity content floor**: catastrophic decode loops,
  `<pad>`/stray tokens, foreign-script garble, confabulated geography (~8/32 catastrophic; ~6/32
  passable). **Decisive — the floor is base-capacity, NOT off-distribution prompting** (the BASELINE arm
  shows the identical floor on a different prompt; off-distribution can't cause loops/pad/garble) → the
  **S23/S24 split on-device: FORM/appetite control is trainable, CONTENT coherence is base-capacity** →
  **retraining the 1B on appetite×form is NOT worth it** (fixes the trainable axis, not the disqualifying
  untrainable one).

**Net:** scaling within self-bundled A1 is a wall in BOTH directions — bigger doesn't fix the floors,
smaller breaks down past the 270M↔1B cliff, same-size-more-capable is undeployable. The measured
on-device close of "go smaller via training" (S23/S24/S33.5 confirmed). Docs:
`docs/dev-logs/sessions/session-36-trained-1b-device.md`, breakpoint-map + plan OUTCOME updated.

**NEXT = Phase 2: clue refinement on E2B.** Clues were **never measured on the current S16/S29 pipeline**
— S32 was a *light* pass on stale S13.2 data, premised on a now-void "tune AFM-side." Bring them up to
the opener's standard (weak lenses LINGUIST/SOUND/WATCHER per S32), judged with the guesser question
([[feedback-good-clue-not-no-defects]]). Then Phase 3 (game integration — wire the appetite×form opener
+ clue config into the playable loop), finish the spike, build the PoC.

**Note:** CLAUDE.md's "Next session brief" still says build the iOS writer slice — superseded by this
direction until PCC access lands. See [[feedback-judge-content-not-shape]],
[[feedback-good-clue-not-no-defects]], [[project-pilot-training-toolchain]], [[project-ios-cloud-tier]].

## Detail carried in the index (moved here S82)

Track-B builds the Android app with E2B **fetched at first-run** (not bundled); iOS is a LATER KMP→PCC port (swap the model via the PlaceNarrator seam), not a blocker. Sequencing (S56): bench spike → planning → Track-B build. Model-gate closed (E2B holds; scaling a wall both ways).
