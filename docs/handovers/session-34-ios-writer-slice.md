# Session 34 handover — the iOS writer-stage slice (pre-PCC-access prep)

> **Cold-pickup for a clean session.** S33 ran the AFM gate, relocated the ship target to **Apple's
> PCC cloud model** (`PrivateCloudComputeLanguageModel`), and the **PCC entitlement has been applied
> for — we're waiting on Apple's grant**. This session is the **non-blocked prep** to do while
> waiting. Read first: S33 dev-log [`session-33-afm-gate`](../dev-logs/sessions/session-33-afm-gate.md)
> + the access requirements [`afm-pcc-access-requirements`](../notes/afm-pcc-access-requirements.md).

## The one idea that makes this worth doing now

Apple made **on-device → PCC a one-line change** (the model handed to `LanguageModelSession`). So
**almost everything we build against the on-device model now swaps straight onto PCC** the day the
entitlement lands. The pre-access work is real, not throwaway — and it also runs on on-device AFM as
the tier-A2 fallback if PCC never comes through.

## What to build (in order)

1. **The model-agnostic Swift writer-stage slice** — a small CLI or minimal app that:
   - reads a **Kotlin batch JSON** (the menus + planner picks our Android batches already produced —
     e.g. `tools/afm-gate/gate-input.json`, or extract fresh from any `docs/test-results/session-*.json`),
   - runs **only the writer stage** through `LanguageModelSession` (system = `writer_system_instruction`,
     user = `writer_user_message`, both pulled verbatim from the cell),
   - writes the opener back out as **JSON in the same schema our Python tools read**.
   - **Structure the model as one swappable line** — `let model: any = SystemLanguageModel.default`
     now; `PrivateCloudComputeLanguageModel` later. Isolate it so the swap is a single edit.
   - The S33 gate CLI (`tools/afm-gate/gate.swift`) is the seed — extend it from "print side-by-side"
     to "emit a results JSON".
2. **The Python analysis bridge** — make the Swift run emit JSON that `readable_openers.py` + the
   reflex scans consume **unchanged** (language-agnostic — they read JSON). Confirm a full run →
   readable openers + reflex counts with no tool edits. This is the measurement rig, ready for the
   real PCC gate.
3. **Install Xcode 27 + a macOS/iOS 27 test environment** — required to even *compile* against
   `PrivateCloudComputeLanguageModel`. Can be done anytime (big download; no entitlement needed to
   install). Once installed, write the PCC code path so it's **compiled and ready to flip** — it just
   won't *run* PCC until the entitlement is granted. (This is item "c" the user deferred into this
   session — do it if/when convenient; it doesn't block items 1–2 on the current Xcode 26.5.)

## When the PCC entitlement lands (the real gate, a later session)

Flip the one model line to `PrivateCloudComputeLanguageModel`, re-run the same cells, and read against
the **S31/S32 floor vectors** — this time on the model we'd actually ship:
- **Quality vs E2B** — does it write *better* (the on-device Core wrote blander)?
- **#21 place-name leak** — on-device Core named the place outright; does the bigger model leak
  *harder* (the predicted inversion)? This is the one risk that could undercut the pivot.
- **32K context** — confirm the cap problem is gone (3/6 cells exceeded 4096 on-device).
- The **clue lenses** (S32 weak ones: SOUND / WATCHER / LINGUIST) once the writer slice proves out.

## Caveats / decisions already made (don't relitigate)

- **Don't heavily tune the prompt on on-device Core** — it's the wrong target (PCC is a different,
  bigger model; a prompt tuned to coax 3B Core won't be what PCC needs — it'll likely need *less*
  scaffolding). An **AFM-native prompt is a step AFTER PCC access**, not now. (The S33 blandness +
  prompt-scaffolding-leak are partly our E2B-tuned prompt misfiring — a confound, not a verdict.)
- **PCC is the target, not on-device AFM** — chosen because network is already required (Wikivoyage),
  PCC is bigger + 32K + wider device reach + still private (B2). See [[project-afm-gate-criterion]].
- **The branch** — this is real iOS code; it belongs on `ios-afm-spike` (the user is creating it),
  not the Android `end-to-end-spike` branch.

## What this session is NOT

- Not the real PCC quality gate (blocked on the entitlement grant).
- Not an AFM-native prompt rewrite (deferred to post-access).
- Not porting the distiller / planner / clues / recorder — **writer stage only** first; port more only
  if PCC wins the writer comparison.
- Not Android work — E2B exploration stays closed (S31/S32).

## Read-first

- [`session-33-afm-gate`](../dev-logs/sessions/session-33-afm-gate.md) — the gate run + the pivot.
- [`afm-pcc-access-requirements`](../notes/afm-pcc-access-requirements.md) — the access chain + cost.
- [`manufacturer-hosted-tiers`](../notes/manufacturer-hosted-tiers.md) — S33 update box (PCC specifics).
- `tools/afm-gate/gate.swift` + `gate-input.json` — the seed to extend.
- The Python analysis tools (`readable_openers.py`, reflex scans) — reuse unchanged.
- Principles: #21 compound-name/place leak at bigger scale, #23 measure-first;
  [[feedback-judge-content-not-shape]], [[feedback-answer-leak-definition]].
