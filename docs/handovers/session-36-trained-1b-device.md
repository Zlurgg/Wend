# Session 36 handover — the trained 1B on-device (the "small as possible" rung)

> **Cold-pickup for a fresh implementation session.** Android PoC Phase 1 (model gate) settled the
> bigger-model rungs in S35: **E4B tested → out** (marginal edge, leaves the gesture floor, +41%
> size); **Gemma 3 4B → capable but undeployable** on our stack. The one open rung is the genuine
> *small as possible* candidate: the **trained Gemma 3 1B** (S24), never run on-device (S25 skipped).
> This session finishes that and settles the three-way. Read first:
> [`session-35-android-poc-model-gate`](../dev-logs/sessions/session-35-android-poc-model-gate.md) +
> S24 [`session-24-smallest-usable-1b`](../dev-logs/sessions/session-24-smallest-usable-1b.md).

## The question (and the bar)

**Is the half-size trained 1B good enough to ship in the showcase instead of E2B?** Bigger is always
better, so the 1B will *not* beat E2B on quality — the decision is whether its quality drop is
**acceptable for halving the install** (E2B int4 2.59 GB → 1B int8 **1.2 GB**). This is the *good as
possible, small as possible* trade, pointed at the smaller end.

**Decision bar (set before reading):** adopt the 1B **only if its content through the real pipeline is
good-enough for a showcase**; otherwise E2B holds. Judge **content, not shape**
([[feedback-judge-content-not-shape]]) — coherent / grounded / recognisable / not looping-confabulating-
garbling. S24 baseline expectation: 1B content is *usable-floor* (coherent, correct landmarks —
Greyfriars Bobby, Tate St Ives; no confab post-training), i.e. expect **usable but below E2B**.

## The bundle + the wiring (one small code step — left for this session per session-separation)

- **Bundle (ready):** `tools/pilot/litertlm-out-1b-fixed/model.litertlm` (int8, 1.33 GB on disk). Use
  the **`-fixed`** one — the unfixed S24 bundle ships no stop token and runs away on-device
  ([[project-pilot-training-toolchain]]).
- **Wiring:** `ModelStaging` already has `PILOT_MODEL_FILE = "gemma-3-1b-pilot.litertlm"` +
  `PILOT_SIDELOAD_PATH`. **Step 1:** add the pilot to the `CANDIDATES` list in `resolveModel()` (next
  to the E4B / G3-4B entries) with display name e.g. `"Gemma 3 1B (trained)"`, so the 1B AVD
  auto-resolves to it. That's the only code change — `WendApplication` + the harness already drive off
  `resolveModel()`/`modelDisplayName`. Compile + tests.

## Env (clone-AVD-per-model — [[feedback-isolated-model-envs]])

- **User:** clone the existing 4B/E4B AVD → a fresh **`Wend_1B`** AVD, toss the old one (same as before).
- **Assistant (setup, not button-driving):** push `tools/pilot/litertlm-out-1b-fixed/model.litertlm`
  → `/data/local/tmp/llm/gemma-3-1b-pilot.litertlm` (= `PILOT_SIDELOAD_PATH`); delete inherited bundles
  + `pm clear uk.co.zlurgg` to free disk; verify the data partition has headroom + the harness header
  reads `model=Gemma 3 1B (trained)`.
- **User:** rebuild/install, run the arms, pull the JSONs.

## How to run it FAIRLY — the load-bearing caveat

The trained 1B learned **bare FORM tokens** (`PILOT_SYSTEM`), **not** the product appetite×form /
`GUESS_OPENER_STANCE` stack. So the ①②③ buttons feed it **off-distribution** prompts. That's *fine* and
is the right test, because:
- **Primary = content through the REAL pipeline.** Run ② (appetite×form) — accept off-distribution —
  and read whether a 1.2 GB model produces **usable, grounded, recognisable** openers vs E2B. That's
  the product-relevant question ("is half-size good enough for the showcase?"). Its underlying 1B base
  content was usable-floor (S24), so expect usable prose even if it ignores some appetite/form steering.
- **Secondary (don't over-read):** form-obedience. It may be *lower* than S24's host 71% precisely
  because the prompts are off-distribution — so a low form-obedience number is **not** disqualifying;
  the content read decides. (If we ever wanted on-distribution form numbers, that's its native
  `FormRotationRunner` pilot rig on gold menus — optional sanity, not the product test.)
- **Watch for:** clean halting (the `-fixed` bundle fixed the runaway host-side; the device is a new
  surface — confirm it stops), and content-floor failures (loops / confab / garble) that would
  disqualify it regardless of size.

## After the run — settle the three-way + close Phase 1

With E2B / E4B / trained-1B all read, **pick the showcase model** (likely E2B unless the 1B's
content is surprisingly good-enough to justify the shrink). Then:
- Update the **breakpoint-map** ([`part-2-breakpoint-map`](../deliverable/archive/part-2-breakpoint-map.md)) with
  the A1-internal finding (scaling within self-bundled: bigger doesn't fix the floors; smaller trades
  quality for size; the 4B deployability wall) — the final Phase-1 deliverable update.
- Update the **plan OUTCOME** ([`android-showcase-poc`](../plans/android-showcase-poc.md)) + the
  [[project-android-poc-interim]] memory with the chosen model.
- **Then Phase 2 (clue refinement)** on the chosen model — clues were never measured on the current
  S16/S29 pipeline (S32 was light + stale data).

## What this session is NOT

- Not re-opening E4B (out) or 4B (undeployable) — both documented in S35.
- Not re-training the 1B on the product prompts (a bigger lift; only if the off-distribution content
  read is borderline-but-promising and worth the investment — decide after reading).
- Not the iOS/PCC track (parked on the entitlement grant).

## Read-first

- [`session-35-android-poc-model-gate`](../dev-logs/sessions/session-35-android-poc-model-gate.md) — what's settled.
- S24 dev log — the trained-1B build (content usable-floor, gate-2 proven host-side, the stop-token fix).
- `androidApp/.../harness/ModelStaging.kt` (`PILOT_*` constants, `CANDIDATES`/`resolveModel`),
  `WendApplication.kt` (`resolvedModel`), `HarnessActivity.kt` / `HarnessScreen.kt` (①②③).
- Principles/memories: [[feedback-judge-content-not-shape]] (the decider), [[feedback-isolated-model-envs]],
  [[feedback-harness-driving]], [[project-pilot-training-toolchain]] (the stop-token gotcha), #23 (N=1 = hypothesis-grade).
