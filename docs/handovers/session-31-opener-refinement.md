# Session 31 handover — opener refinement: prompt-fixable vs E2B-floor (the last E2B squeeze)

> **Cold-pickup for a clean session.** The S30 readable openers
> ([`session-30-openers-readable`](../test-results/session-30-openers-readable.md)) surfaced three
> residual issues. This session's real job is **not "fix all three"** — it's to **pin which are
> prompt-fixable vs E2B model-floor**, because that classification is (a) breakpoint-map deliverable
> evidence and (b) the exact baseline we'll measure Apple's hosted model against in the planned iOS
> pivot. Time-box it; do not grind reflexes already shown to be the floor.

## Framing (user's call — don't relitigate)

- **Length is NOT a problem.** A long opener is fine — if the reader isn't interested or has already
  worked it out, they just guess; the premise is that they *want* to read it. Length only *flags*
  the model's preferences (stone + holding). Do not add a length cap to "fix" this.
- **The value of this session is classification, not polish.** For each issue: is it prompt-fixable
  (→ fix it, on-device-win) or E2B-floor (→ log it as a breakpoint-map data point + an Apple
  comparison vector)? That is the deliverable.

## The three candidates

1. **Wrong-place landmark bleed (the genuinely prompt-fixable one — start here).** The writer injects
   famous landmarks **not in the picked menu**: Fez openers name **Djemaa el-Fna** + **Koutoubia
   Mosque** (both *Marrakech*); Salvador j3 *"stepped off the bus near the Battery"* (Charleston/NYC).
   Constrained-RAG leak past the picks (#2 / #11 — parametric knowledge overriding the menu). It
   **hurts guessability** (wrong-place clues). Candidate fix: a positive writer directive to stay on
   the picked items + the place actually around Pip, never reach for a famous landmark that isn't in
   the picks (condition-shaped, #16; same family as the inland-tide #10 suppression). Measure-first
   (#23): count wrong-place named landmarks per opener before/after.

2. **The "[texture] under my [body-part]" gesture tic (likely E2B-floor — classify, don't grind).**
   S30 proved it model-deep (persists internationally, re-skinned: *"the wood of the Kiyomizu-dera
   steps was hot under my worn shoes"*). **Audited clean — no `hold`/`touch` directive enforces it**
   (only Magpie's want invites handling, 1/5 cells by design). Now it's the dominant *within-opener*
   repetition (5–6× per 500-word piece). Candidate probe: one light prompt nudge (e.g. "don't reach
   for the same touch-and-feel gesture every time") — **if it doesn't move, that's the finding**:
   E2B-floor, a breakpoint-map data point + the cleanest single vector for the Apple-model comparison.
   Do NOT add output suppression ([[feedback-ai-driven-choices]]); prompt nudge or log-and-move.

3. **REVERSE_CHRONO recap-tail — the S30 fix is PARTIAL.** It held on the UK eyeball cells but Fez j2
   still ends *"I started the day by just being there…"* — the exact redundant recap the fix targets.
   Consistent with S22's "reverse is a coin-flip even at 4B" warning. Candidate: tighten once more, or
   **drop REVERSE_CHRONO** (3 forms × 5 appetites stays coprime; dropping is an acceptable outcome and
   was always on the table). Decide by inspection (#23), not an overlap delta.

## Method

- Re-use the harness ② APPETITE × FORM arm (8 UK × 4) + the ③ probe (6 non-UK × 5) — the bleed (1)
  and the gesture tic (2) show up most on the international anchors, so run both arms.
- Arbiter = **human read of the openers** ([[feedback-judge-content-not-shape]]) + targeted counts
  (wrong-place landmarks; gesture-per-opener), not a cross-run overlap delta (#23).
- `tools/pull-results.sh` moves batches off the device (pull + delete) — use it.

## What this session is NOT

- Not a length fix (user's call — length is a signal, not a defect).
- Not output suppression / hardcoding ([[feedback-ai-driven-choices]]) — prompt-side only.
- Not the iOS pivot or the clue-refinement pass — those are the *following* sessions (see the roadmap
  in the dev-log S30 entry / CLAUDE.md). This is the last E2B opener squeeze before the pivot.

## After this — the pivot roadmap (agreed, refined; the canonical record)

The E2B exploration is treated as **done** after this session's classification. The roadmap (user +
review, agreed):

1. **A light clue-round pass** (the other half of the product; barely touched since S12–13). Apply the
   opener lessons, but **don't over-invest E2B clue work** — the clue prompts carry the same
   small-model scaffolding (lens gate, multi-candidate, leak suppression) that *sheds* on a bigger
   model, so heavily tuning E2B clues right before re-baselining on AFM is polishing what you'll
   replace. Real clue tuning happens on the AFM side (step 4).
2. **GATE the whole pivot with a one-hour manual AFM probe — before porting anything.** AFM runs from a
   tiny Swift command-line tool on a Mac (macOS 26+). Paste our menu + writer prompt, read one opener —
   the S12.8 Claude-probe pattern. **If AFM doesn't visibly beat E2B on the gesture-tic (2) + the
   landmark bleed (1), the pivot's premise is weak and you've learned it in an hour, not a sprint.**
   Watch specifically for the inversion: a bigger model with deeper world-knowledge will likely **leak
   place-names harder** (#21 — the Marrakech-into-Fez bleed is the preview), so AFM may write
   beautifully *and* leak constantly — that's a real finding, not a footnote.
3. **If the gate passes — port the THINNEST slice, not "the harness".** The first AFM test needs **no
   data layer**: feed AFM the menus/picks our Kotlin batches **already produced** (they're in the
   batch JSON), run **only the writer stage** on AFM, and reuse the existing **Python analysis tools
   unchanged** (`readable_openers.py`, the reflex scans — they read JSON, language-agnostic). Isolates
   "is AFM a better writer?" from "can I re-implement the pipeline?" — days, not weeks. New branch, new
   (minimal) app. Port more (distiller/planner/clues/recorder) **only if AFM wins**.
4. **Then a refine/measure cycle like this one** on AFM — including the real clue tuning. The framework
   splits: the **portable core** transfers (constrained-RAG menu, the loop, appetite×form,
   honest-failure, the data layer, the eval instrument); the **small-model patch layer** sheds
   (two-stage gating, multi-candidate, reflex suppression) — but **leak hygiene + honest-failure
   likely EXPAND** (bigger model leaks more, #21). Finalise the deliverable (Parts 1–3 + this session's
   prompt-fixable-vs-floor classification) at this point.
5. **A PoC app only if it has legs** — after the AFM change/test cycle shows the workflow + the bigger
   model land a genuinely better experience.

**Parked behind the pivot line (still live):** widen-the-corpus + gold-corpus capture + the
explicit-only guesser-eval; Lever 2 (tune Pip).

## Read-first

- [`session-30-openers-readable`](../test-results/session-30-openers-readable.md) — the openers the
  three issues come from (Fez = the bleed; everywhere = the gesture tic; Fez j2 = the recap tail).
- [`session-30-opener-polish`](../test-results/session-30-opener-polish.md) — the S30 measurement.
- `androidApp/.../harness/Prompts.kt` — `GUESS_OPENER_STANCE`, `buildOpenerWriteUserMessage`,
  `OPENER_FORM_SHAPES["REVERSE_CHRONO"]`.
- Principles: #2 constrained-RAG, #10/#11 leak-vs-confab, #16 conditions-not-examples, #23
  measure-first; [[feedback-ai-driven-choices]], [[feedback-judge-content-not-shape]],
  [[project-forms-packaging-not-mode]].
