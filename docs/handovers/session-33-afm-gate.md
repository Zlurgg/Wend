# Session 33 handover — the AFM pivot gate (one-hour manual probe, before any port)

> **Cold-pickup for a clean session.** The E2B exploration is **done**: the opener is settled
> (S29 appetite×form + S30 polish + S31 classification) and the clue prompts are as tuned as is worth
> doing on E2B (S32). This session is the **pivot gate** — the decision rung of the roadmap. Read the
> "pivot roadmap" section of [`session-31-opener-refinement`](session-31-opener-refinement.md)
> alongside this; this is rung 2 of it. The superseded S32 handover
> ([`session-32-clue-pass-and-afm-gate`](session-32-clue-pass-and-afm-gate.md)) covered the clue pass
> (now done) + an earlier draft of this gate — this doc is the focused, current version.

## The one rule

**Gate before you port.** Do NOT re-implement the pipeline in Swift first. The first AFM test needs
no data layer and no app — it answers one question in an hour: **is AFM a visibly better writer than
E2B on the specific things E2B couldn't fix?** If the answer is no, the pivot premise is weak and you
have saved yourself a sprint. This is the S12.8 Claude-probe pattern (paste, read, decide), not a
build.

## How to run it

1. AFM (Apple Foundation Models) runs from a tiny **Swift command-line tool on a Mac (macOS 26+)** —
   no device, no Xcode project needed beyond a single-file executable target. (Free for our dev scale;
   see `docs/notes/manufacturer-hosted-tiers.md` for the tier framing — this is the A2 on-device tier
   / AFM 3 Core; the writer prompt is small so Core is fine.)
2. **Pull a real menu + picks from any batch JSON** — the Kotlin batches already produced them. Good
   thin-place candidates for the bleed test: **Fez** (S30/S31 — the model bled Marrakech's Jemaa
   el-Fnaa into it) and **Salvador**. Good rich/varied: Kyoto, Venice. Each cell in a
   `session-3*-opener-appetiteform-*.json` / `session-31-probe-*.json` carries the system instruction,
   the planner picks, and the user message — paste the **writer** system instruction
   (`GUESS_OPENER_STANCE`) + the writer user message (`buildOpenerWriteUserMessage` output) verbatim.
3. Read one opener per place. Small N is the point (S12.8 ended at one anchor when the shape was clear).

## The arbiter — the floor vectors we already collected (human read, [[feedback-judge-content-not-shape]])

These are the exact things E2B *couldn't* do, so they are the cleanest discriminators:

**Opener vectors (S30/S31):**
- **Wrong-place landmark bleed on thin places** — does AFM, given a thin Fez menu, name *real Fez*
  (Al Quaraouiyine, Bou Inania) rather than reaching for Marrakech's Jemaa el-Fnaa / Koutoubia? E2B
  bled because its street-level Fez knowledge ran out (knowledge-density floor). A model with deeper
  place-knowledge should stop bleeding — that's the whole premise.
- **Sensory-register variety** — does the *"[texture] [material] under my [body-part]"* gesture tic
  (model-deep on E2B, ~⅓ of cells) disappear / vary?

**Clue vectors (NEW, S32):**
- **Do the weak lenses lift?** On E2B, the clue load was carried by WALKER / ARCHITECT / FORAGER;
  **LINGUIST / SOUND / WATCHER were weak more often than not.** Specifically: does **SOUND** produce a
  *locating* sound (not generic clang/bell)? does **WATCHER** find *distinctive* clothing/carry (not
  the "man in a dark coat reading a folded paper" reflex)? does **LINGUIST** reliably *write the actual
  non-Latin characters* (E2B often described the marks instead)? (To test clues you'd paste `CLUE_VOICE`
  + a `buildClueCellUserMessage` from a batch — optional for the gate; the opener vectors decide it.)

## The predicted inversion — watch for it (#21)

A bigger model with deeper world-knowledge will likely **leak the place-*name* harder** even as it
*bleeds less* — it may write beautifully **and** leak the city/country constantly (the Fez→Marrakech
bleed is the preview of how strong its place-priors are). **That is a real finding, not a footnote** —
it means the on-device leak-suppression scaffolding doesn't shed on the bigger model, it *expands*
([[feedback-answer-leak-definition]]: the leak vector is fame/knowledge). Note it explicitly.

## If the gate passes — port the THINNEST slice (not "the harness")

- Feed AFM the **menus/picks the Kotlin batches already produced** (they're in the batch JSON), run
  **only the writer stage** on AFM, and reuse the existing **Python analysis tools unchanged**
  (`readable_openers.py`, the reflex scans — they read JSON, language-agnostic). Isolates "is AFM a
  better writer?" from "can I re-implement the pipeline?".
- New branch, new **minimal** app. Port more (distiller / planner / clues / recorder) **only if AFM
  wins** the writer comparison.
- Then a refine/measure cycle like S29–S32 on AFM — **including the real clue tuning** (the S32 weak
  lenses are the first target; the clue scaffolding that sheds is the lens gate / multi-candidate /
  leak suppression).

## The framework split (carried-forward; don't re-derive)

The **portable core** transfers: constrained-RAG menu, the loop, appetite × form, honest-failure, the
Wikivoyage data layer, the eval instrument. The **small-model patch layer** sheds: two-stage gating,
multi-candidate, reflex suppression. But **leak hygiene + honest-failure likely EXPAND** on the bigger
model (#21).

## What this session is NOT

- Not more E2B work (opener closed S31, clues as-tuned-as-worth S32).
- Not the full Swift port — only the writer-stage slice, and only if the gate passes.
- Not pilot training / the model fork (portable, parked); not gold-corpus capture (parked); not the
  explicit-only guesser-eval ([[feedback-guesser-eval-explicit]]).

## Read-first

- [`session-31-opener-refinement`](session-31-opener-refinement.md) — the pivot roadmap + the two
  opener floor vectors.
- S32 dev log [`session-32-clue-round-pass`](../dev-logs/sessions/session-32-clue-round-pass.md) — the
  good-clue read + the clue AFM-vectors.
- `docs/notes/manufacturer-hosted-tiers.md` — AFM tiers + the Probe 1f framing.
- `androidApp/.../harness/Prompts.kt` — `GUESS_OPENER_STANCE` + `buildOpenerWriteUserMessage` (the
  writer prompt to paste); `CLUE_VOICE` + the lenses (if testing clues).
- Principles: #2 constrained-RAG, #16 conditions-not-examples, #21 compound-name leak at hosted scale,
  #23 measure-first; [[feedback-judge-content-not-shape]], [[feedback-answer-leak-definition]],
  [[feedback-ai-driven-choices]].
