# Session 32 handover — light clue-round pass, then the AFM gate

> **Cold-pickup for a clean session.** S31 closed the E2B *opener* exploration (classify done:
> REVERSE fixed; landmark-bleed residual + gesture tic = model knowledge-density floor). This session
> is the **other half of the product (clue rounds), touched lightly**, then the **pivot gate**. The
> governing instruction is restraint: **do not over-invest E2B clue work** — the scaffolding sheds on
> a bigger model. Read the S31 handover's "the pivot roadmap" section alongside this
> ([`session-31-opener-refinement`](session-31-opener-refinement.md)); this is the next rung of it.

## Where we are

- The opener is settled (appetite × form, S29 + S30 polish + S31 classification). E2B opener work is
  **done** — further squeezing hits the model-data floor (S31).
- The **clue rounds** (CLUE_VOICE + the 6 `ClueLens` + the lens viability gate) have barely been
  touched since S12–13.2. They work, but predate every opener lesson since.
- The two S31 floor findings (knowledge-density landmark bleed + the gesture tic) are the **AFM-
  comparison vectors** — the specific things to watch a bigger model on.

## The job (in order)

1. **A LIGHT clue-round pass.** Apply the transferable opener lessons to the clue prompts — the
   lead-with-the-bit stance, the stay-on-the-picks / knowledge-density discipline (#2/#11), conditions-
   not-examples (#16), no output suppression / no hardcoding ([[feedback-ai-driven-choices]]). Read a
   batch of clue cells first ([[feedback-judge-content-not-shape]]) to see what's actually wrong before
   editing. **Stop early.** The clue prompts carry small-model scaffolding (lens gate, multi-candidate,
   leak suppression) that *sheds* on a bigger model — heavily tuning E2B clues right before
   re-baselining on AFM is polishing what you'll replace. Real clue tuning happens AFM-side (step 3).
2. **GATE the pivot with a one-hour manual AFM probe — before porting anything.** AFM runs from a tiny
   Swift command-line tool on a Mac (macOS 26+). Paste our menu + writer prompt, read one opener — the
   S12.8 Claude-probe pattern. **The arbiter is the two S31 vectors:** does AFM (a) stop bleeding on
   thin places (Fez → real Fez, not Marrakech's Jemaa el-Fnaa?), and (b) vary the sensory register
   (does the "[texture] under my [body-part]" tic disappear)? **Watch the predicted inversion (#21):**
   a bigger model with deeper world-knowledge will likely **leak the place-*name* harder** even as it
   bleeds *less* — it may write beautifully AND leak constantly. If AFM doesn't visibly beat E2B on
   those vectors, the pivot premise is weak and you've learned it in an hour, not a sprint.
3. **If the gate passes — port the THINNEST slice.** Feed AFM the menus/picks our Kotlin batches
   **already produced** (they're in the batch JSON), run **only the writer stage** on AFM, reuse the
   **Python analysis tools unchanged** (`readable_openers.py`, the reflex scans — language-agnostic).
   New branch, new minimal app. Port more (distiller/planner/clues/recorder) **only if AFM wins.**
   Then a refine/measure cycle like S31 (incl. the real clue tuning) + finalise the deliverable.

## Carried-forward facts (don't re-derive)

- **The framework splits at the pivot:** the **portable core** transfers (constrained-RAG menu, the
  loop, appetite × form, honest-failure, the Wikivoyage data layer, the eval instrument); the
  **small-model patch layer** sheds (two-stage gating, multi-candidate, reflex suppression) — but
  **leak hygiene + honest-failure likely EXPAND** on the bigger model (#21).
- **S31 floor findings:** landmark bleed tracks knowledge density (model names only *correct* landmarks
  for well-documented places; bleeds only where its detail runs thin → falls back to the nearest strong
  prior). The gesture tic is model-deep (a light nudge moved it 0%). Neither is prompt-fixable on E2B.
- **The leak/bleed duality:** the *leak* vector is fame/knowledge ([[feedback-answer-leak-definition]]);
  the *bleed* vector is its inverse (thin knowledge → famous-but-wrong prior). A bigger model shifts
  both — measure, don't assume.
- **Lever 3 (REVERSE final-sentence tightening)** is a portable prompt win — should carry to AFM.

## What this session is NOT

- Not more E2B *opener* work (closed S31) and not heavy E2B *clue* tuning (sheds on AFM — keep it light).
- Not the full harness port — only the writer-stage slice, and only if the gate passes.
- Not pilot training / the model fork (portable, parked); not the gold-corpus capture (parked).

## Read-first

- [`session-31-opener-refinement`](session-31-opener-refinement.md) — the pivot roadmap (this is rung 1).
- `androidApp/.../harness/Prompts.kt` — `CLUE_VOICE`, the `ClueLens` enum (6 lenses + viability
  questions), `buildClueCellUserMessage`, `buildLensViabilityUserMessage`, `parseYesNo`.
- S12–13.2 sessions for the clue-round design rationale (two-stage gating #18, purpose-framing #19,
  multi-candidate selection #24) — the scaffolding that sheds.
- `docs/notes/manufacturer-hosted-tiers.md` — AFM tiers + the Probe 1f framing for the gate.
- Principles: #2 constrained-RAG, #16 conditions-not-examples, #18/#19 clue gating/framing, #21
  compound-name leak at hosted scale, #23 measure-first; [[feedback-ai-driven-choices]],
  [[feedback-judge-content-not-shape]], [[feedback-guesser-eval-explicit]].
