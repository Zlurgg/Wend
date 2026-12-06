# Session 26 Handover — integrate form-rotation into the real product opener

> **Planning doc (scope only — no code yet).** Picked up from S25. The model/training thread is
> answered: form-control is trainable (gate 1+2), and **Gemma 3 1B is the smallest content-USABLE
> base** — but the S25 read showed the pilot openers are **short + thin because they're pilot
> fixtures** (place-agnostic 7–8-line menus + a "write a *short* account" prompt), not the product.
> This session brings the **form-rotation variety lever out of the pilot and into the real S16
> opener pipeline** (rich named menus + story-length two-stage opener) — and decides whether it
> survives contact with the guess-mode framing, and on which model. Read-first:
> [`session-24-smallest-usable-1b`](../test-results/session-24-smallest-usable-1b.md) (Result 6 +
> the content read), [`session-22-path1-gemma3-4b-variety`](../test-results/session-22-path1-gemma3-4b-variety.md)
> (4B obeys forms prompt-only), and `Prompts.kt` + `TwoStageOpenerRunner.kt`.

## What's already in place (don't rebuild)

- **The two-stage product opener** (`TwoStageOpenerRunner.kt`): planner (`OPENER_PLANNER`) picks
  3–5 items from the menu → writer (`GUESS_OPENER`) narrates them, **N attempts per cell with
  distinct seeds → `pickBest`**. Already targets **150–280 words** (`buildOpenerWriteUserMessage`) —
  so the product opener is *already* story-length; the pilot's shortness was a fixture artifact.
- **Rich, named data layer** (S16 `WikivoyagePrimaryFetcher`): guidebook menus with real names
  ("York Minster", "Tate St Ives"), See/Do weighted up, Eat/Drink capped. This is what the model
  *should* be fed — not the gutted pilot menus.
- **The form mechanism + trained models** (pilot): the bare `FORM` token + the S22-locked 6 forms;
  a trained Gemma 3 1B LoRA that obeys them (`tools/pilot/adapters-g3-1b`, fused bundle
  `litertlm-out-1b-fixed`); evidence that **Gemma 3 4B obeys forms prompt-only** (S22, ~6/8).
- **The framework safety net** (methodology #4/#5): a charSubstring **loop detector** + grounding
  scorer. The pilot harness doesn't run them; `pickBest` is the place they belong (the S25 m3
  CAPTION 169 s pink-loop is exactly what a loop-scorer in `pickBest` would reject + retry).

## The load-bearing tension (the real design question)

The product opener and the form-rotation lever were built in **opposite directions** and this
session has to reconcile them:

- **`GUESS_OPENER` was deliberately DE-SHAPED (Probe 4, S11):** no shape word ("postcard / letter /
  list / story" prime the reader to treat it as a *saveable artefact* rather than a note), "Begin
  directly. No introduction, no label." The current writer is effectively a fixed **CHRONO**
  ("write 150–280 words … going through these places").
- **Form-rotation deliberately IMPOSES shapes** — LIST (numbered), LETTER ("Dearest …/— Pip"),
  CAPTION (photo-caption) are exactly the shaped/labelled artefacts Probe 4 found harmful for the
  guess-mode read, and several add **no clue value** (a greeting/sign-off carries no locale signal).

So the integration is **not** "inject the FORM token." It's deciding **which forms vary the
*telling* without breaking the note-framing or thinning the clue density** — i.e. reconciling the
*variety* goal with the *guessability* goal. The honest hypothesis: the product form set is a
**subset** of the pilot's 6 (the shapes that stay a recognisable "note" and keep clue density —
likely CHRONO / NOTEBOOK / SNAPSHOTS / LIST), dropping the ones that prime the artefact-read or add
greeting/caption filler (LETTER, maybe CAPTION). **Let the guesser-eval decide, not taste.**

## The integration design (where forms inject)

- **Inject FORM at the writer stage only.** Keep the planner unchanged (it picks items from the
  rich menu). In `buildOpenerWriteUserMessage`, add the rotated FORM token + its condition; the
  picked items + place-label framing stay. The planner→writer split is what lets the *same picked
  clues* be told in a different shape each day (the variety lever S16 wanted for
  landmark-monodominant anchors — vary the telling when the picks are forced-identical).
- **Reconcile length.** The pilot forms were tuned for short openers (CAPTION ~50 w). The product
  wants 150–280 w. CHRONO / LIST / NOTEBOOK scale up cleanly; CAPTION / SNAPSHOTS are inherently
  short → either re-scale their condition text for the product length band or drop them. A 150–280 w
  numbered LIST or fragment NOTEBOOK is fine; a 50 w CAPTION is not a full opener.
- **Turn the framework guards back on** in `pickBest`: loop detector + menu-grounding, so the 1B's
  confabulation (S25: "furry haggis", "cheap bicycles") and loops (the pink cell) are caught +
  retried across the N attempts rather than shipped.

## The model fork (decide with measurement, not first principles)

The pilot earned the *knob*; this is a product-engineering choice of which base to put it on:

| Option | Form obedience | Content quality | Size | Notes |
|---|---|---|---|---|
| **Trained 1B + LoRA** | installed (71%) | borderline — confabulates/loops (S25), needs the loop guard | ~1.2 GB int8 | the size-win route; only one that shrinks the install |
| **Gemma 3 4B prompt-only** | ~6/8 prompt-only (S22) | cleaner prose, untrained | ~2.5 GB | ~E2B size = no size win (Path 1′); blessed convert family |
| **E2B prompt-only** (current prod) | UNKNOWN on forms — gate-1 milestone-0 showed stock collapsed; needs a check | the shipped baseline | ~2.6 GB | if E2B won't obey prompt-only, it needs the LoRA too |

The first real task is cheap: **does E2B obey the FORM token prompt-only on rich menus?** (host or
device). If yes, the product gets variety for free on the model it already ships. If no, the fork is
trained-1B-with-guards (size win, content risk) vs 4B-prompt-only (clean, no size win) — the
deliverable's standing Path-1′ question, now decided on real product output.

## Measurement — the guesser-eval is the fitness function

Variety is only worth it if it **helps the guess game** (or at least doesn't hurt). Score with the
thread-E guesser-eval (knowledge-stratified spread, country→region→town ladder): does form-rotation
change the median guesser's ladder-climb height vs the fixed-CHRONO baseline? Plus the content
sanity check (coherent/grounded/no-loop, host-side, the S23/S25 lesson) and form-obedience. **A
form that varies the shape but lowers guessability is anti-product** — that's how the subset gets
chosen. (Guesser-eval is gated/explicit per [[feedback-guesser-eval-explicit]] — offline `--mock` +
a real run only on explicit ask.)

## Steps (proposed)

1. ~~**Cheap model check first:**~~ **DONE (2026-06-25)** — does E2B obey the FORM token
   *prompt-only on a rich named menu*? **YES.** On 4 live-Wikivoyage anchors × 6 forms (emulator
   CPU), E2B produced 6 distinct skeletons every time — strict ab_score 4/6, content read ~5/6
   (NOTEBOOK obeys-but-letter-wrapped; SNAPSHOTS the one soft miss), content clean + grounded.
   **Fork decided: E2B prompt-only** (variety free on the shipped model; trained-1B + 4B are the
   documented alternatives). Two prompt-side artifacts to fix in step 2: letter-bleed (a
   `PILOT_SYSTEM` artifact — the product `GUESS_OPENER` is de-shaped) + a `FORM:` echo on CAPTION.
   Data: [`session-26-e2b-form-check`](../test-results/session-26-e2b-form-check.md).
2. **Wire FORM into the writer stage** (`buildOpenerWriteUserMessage` + a rotation source) behind a
   harness toggle; keep the planner + rich Wikivoyage menu path intact. Run on the **product
   `GUESS_OPENER`** (de-shaped) — expect the letter-bleed + `FORM:` echo to clear. Re-scale/subset
   the forms to the 150–280 w band. **Drop LETTER** (Probe-4 artefact-framing, no clue value); keep
   CHRONO/LIST/NOTEBOOK/SNAPSHOTS/CAPTION pending the guesser-eval cut.
3. **Turn on the loop + grounding guards in `pickBest`** (the pilot's missing safety net — catches
   slips like the step-1 Coney-Street → "beach" confusion).
4. **Run the rich-menu A/B:** fixed-CHRONO baseline vs form-rotation, on the real S16 anchors. Read
   content; score form-obedience; **guesser-eval the variety** (does it help the median guesser?).
5. **Decide the product form subset** from the measurement, and write it up.

## What this session is NOT

- Not more pilot training (the model thread is answered — this is *integration*, not modelling).
- Not the <300 MB size lever or the device latency run (deferred, unchanged).
- Not a commitment to the 1B — the model fork is decided *by this session's measurement*, against
  the deliverable's Path-1′ (4B prompt-only) and A2 (manufacturer) options.
- Not a rewrite of the guess game / clue rounds — opener only.

## Read-first

- `androidApp/.../harness/Prompts.kt` — `GUESS_OPENER` (the de-shaped voice, Probe 4),
  `buildOpenerWriteUserMessage` (the 150–280 w writer), `OPENER_PLANNER`.
- `androidApp/.../harness/TwoStageOpenerRunner.kt` — planner→writer→`pickBest`, the seed plumbing.
- [`session-24-smallest-usable-1b`](../test-results/session-24-smallest-usable-1b.md) Result 6 + the
  content read (the 1B's wobbles); [`session-22-path1-gemma3-4b-variety`](../test-results/session-22-path1-gemma3-4b-variety.md)
  (4B prompt-only forms); [[project-pilot-training-toolchain]]; methodology #4/#5 (loop/grounding),
  #14/#23/#25 (guesser-eval hygiene), Probe 4 / S11 (the de-shaping finding).
