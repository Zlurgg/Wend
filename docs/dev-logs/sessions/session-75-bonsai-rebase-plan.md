# Session 75 — Re-base plan: putting Bonsai in place (beat-1 planning, no code)

**Date:** 2026-08-04
**Type:** planning session ([[feedback-session-separation]] — no code; leave the plan ready)
**Branch:** `end-to-end-spike`

## What this session was

Beat-1 of the two-beat Bonsai re-base (user, S74-close): **PLAN how Bonsai-4B-Q1_0 replaces E2B across
the pipeline + the Track-B seam**, resolve the seed doc's five open questions, and sequence the tuning
arc. The on-device gate was answered S74 (GO, scoped to ~2022+ SD8 flagships); the model is decided, so
this session settles *how it goes in* and *in what order the tuning runs*. Beat 2 (the actual tuning) is
later sessions.

Seed: [`bonsai-pipeline-rebase`](../../plans/bonsai-pipeline-rebase.md) (written S74-close) — now
resolved into a plan. The clue-ladder design was already settled pre-planning (2026-08-04) as an input.

## Two headline decisions (user)

1. **Re-base HOST-SIDE FIRST.** Tune the clue + verdict surfaces on Bonsai in the bench harness
   (`~/StudioProjects/quant-spike/`) — the opener's proven read/tune → on-device-confirm arc — *then*
   Track-B. Cheapest gate; keeps model-tuning off the architecture-build critical path.

2. **ONE llama.cpp narrator serves BOTH platforms → the cross-platform fork COLLAPSES.** Bonsai-4B-Q1_0
   on mainline llama.cpp runs on Android (JNI, proven S73/74) *and* iOS (llama.cpp Swift bindings). The
   old **LiteRT-Android + Apple-PCC-iOS split is dropped** for a single `:narrator-bonsai` behind an
   `expect/actual` load-path (JNI/Swift); weights + tuned scaffolds + leak policy shared in `commonMain`.
   **PCC + its still-pending entitlement come OFF the critical path** — a possible later premium tier
   behind the same seam, no longer the iOS story ([[project-afm-gate-criterion]] superseded as the iOS
   plan). First hard payoff of the extreme-quant spike's cross-platform prize.

## The five open questions, resolved

1. **Where first →** host-side bench (decision #1).
2. **The seam →** unchanged `PlaceNarrator` interface; single `:narrator-bonsai`. **Sheds** the E2B
   compensation stack (ROTATE-v2 sense-lens, appetite×form, two-stage gating, multi-candidate+leak-pick,
   clue-lens gates — [[feedback-subtract-dont-port-for-new-model]]); **survives** as portable core the
   leak *policy*, data layer, pipeline shape, map-pin/Haversine, eval instruments. Bonsai's tuned
   scaffolds replace the shed stack.
3. **Cross-platform →** collapse the fork (decision #2).
4. **Deferred features →** **responsive-clue-on-miss is no longer separate — the tiered ladder IS its
   evolved form.** The rest attach to the surface they touch: verify the S68 builds during Test 2; the
   captured closed-prompt tuning (verdict-voice; opener "sign that said" — likely already v4-handled;
   weekday bleed → live-facts lever [[project-live-facts-lever]]; ending variety + opener-echo) read
   host-side alongside Test 1.
5. **Portable vs adaptation split →** re-drawn for Bonsai: portable = data + map-pin/Haversine + eval +
   leak policy + pipeline shape; adaptation = Bonsai's tuned scaffolds + the GPU-first/CPU-fallback
   load path. Thinner layer than E2B's (subtraction, not compensation).

## Beat-2 sequencing (the tuning arc — each its own session)

1. **Test 1 — host-side clue-generation read** (`quant-spike/`, THE gate). Confirm each ladder tier
   *has real clues* on Bonsai; the **region row is the hinge** (town proven S71-L1, country + region
   unproven).
2. **Host-side verdict + opener-polish read** (folds alongside Test 1).
3. **Test 2 — bench ladder build + playtest** (its own larger session — the game-structure change;
   verify the S68 builds here).
4. **Then Track-B — the clean product build** with the single `:narrator-bonsai`.

## Changed this session

- [`bonsai-pipeline-rebase`](../../plans/bonsai-pipeline-rebase.md) — seed → resolved plan (headline
  decisions, five questions answered, beat-2 sequencing).
- [`track-b-clean-build`](../../plans/track-b-clean-build.md) — re-base note updated: single-narrator
  decision recorded, the `:narrator-pcc` module + "non-blocked on entitlement" framing marked superseded.

## Next

Beat 2, step 1: **Test 1 — the host-side clue-generation read on Bonsai** (`quant-spike/`), region row
the hinge. An implementation session, not planning.
