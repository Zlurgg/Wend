---
name: project-afm-gate-criterion
description: "SUPERSEDED S75 as the iOS plan (one llama.cpp/Bonsai narrator now serves both platforms, PCC off critical path). Retained: PCC cloud model (PrivateCloudComputeLanguageModel) is dev-accessible, free, entitlement-gated + needs Xcode 27 — a possible later premium tier"
metadata: 
  node_type: memory
  type: project
  originSessionId: e7564af0-8d67-41d2-8ded-fc2503f752bb
---

**⚠️ SUPERSEDED AS THE iOS PLAN (S75, 2026-08-04).** With the on-device gate answered (S74 GO for Bonsai-4B-Q1_0 on mainline llama.cpp) and Bonsai runnable on iOS via llama.cpp's Swift bindings, the user decided **one llama.cpp narrator serves BOTH Android + iOS** — the LiteRT-Android + PCC-iOS split collapses into a single `:narrator-bonsai` (`expect/actual` JNI/Swift). **PCC + this pending entitlement are OFF the critical path** — a possible *later premium tier* behind the same `PlaceNarrator` seam, not the iOS story. The entitlement application (below) still stands as an option; it's just no longer a blocker. See [`bonsai-pipeline-rebase`](../../plans/bonsai-pipeline-rebase.md) + [[project-extreme-quant-model-options]]. The rest of this memory is the (now-optional) PCC ground truth.

**Ground truth (S33):** Apple's PCC developer model **IS** dev-accessible — `PrivateCloudComputeLanguageModel` (WWDC 2026 / iOS 27) backs a `LanguageModelSession`; switching on-device→PCC is a **one-line change**. ~**32K context** (vs 4096 on-device), reasoning, **no API keys / no token cost**, metered to the END-USER's iCloud (daily per-user cap). `docs/notes/manufacturer-hosted-tiers.md` was RIGHT about this — the earlier mid-session "PCC isn't dev-accessible" was MY error (I grepped the Xcode 26.5 / iOS-26 SDK, which predates the API → the symbol is absent there, not absent from Apple's stack).

**Access chain (all required):** paid Apple Developer Program (~£99/yr UK — the only cost + the prerequisite) → App Store Small Business Program (free) → **PCC entitlement** (free, manual Apple grant via request form) → **Xcode 27 + iOS/macOS 27** to build against the API. Requirements doc for the account holder: `docs/notes/afm-pcc-access-requirements.md`. **User applied for the entitlement 2026-06-28; waiting on Apple.**

**Why PCC over on-device AFM (user's call):** network is already required (Wikivoyage) so offline isn't a real constraint; PCC is bigger (the quality lift the premise wanted), 32K dissolves our context-cap problem, server-side widens device reach beyond the A17 Pro+ on-device floor, and PCC enclaves keep user data private (tier B2).

**S33 on-device gate read (NOT the ship target — it tested AFM 3 Core, the small 4096-ctx on-device model, on an E2B-tuned prompt):** Core fixed both E2B floors (no wrong-place bleed, no gesture tic) but wrote blander + recited prompt scaffolding into output + named the place outright (#21) + 3/6 cells exceeded 4096. Not representative of PCC; the real gate runs once access lands.

**Pre-access work (non-blocked, mostly model-agnostic since the swap is one line):** build the Swift writer-stage slice on on-device AFM now → one-line flip to PCC later; reuse the Python analysis tools; install Xcode 27. See `docs/handovers/session-34-ios-writer-slice.md`. See [[feedback-judge-content-not-shape]], [[feedback-answer-leak-definition]], [[project-ios-cloud-tier]].

## Detail carried in the index (moved here S82)

**SUPERSEDED S75 as the iOS plan**: one llama.cpp/Bonsai narrator now serves BOTH platforms (Android JNI + iOS Swift bindings), so the LiteRT+PCC split collapses to a single `:narrator-bonsai`; PCC + its pending entitlement are OFF the critical path (a possible *later* premium tier behind the same seam). Retained facts: PCC (`PrivateCloudComputeLanguageModel`, WWDC2026/iOS27) is free, 32K ctx, one-line swap, entitlement-gated (Developer Program ~£99/yr → Small Business → PCC entitlement → Xcode 27; applied 2026-06-28).
