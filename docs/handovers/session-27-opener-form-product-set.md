# Session 27 handover — the PRODUCT form set (a day-story, not a controllability test)

> **Continues the S26 line.** S26 proved the form-rotation variety lever works on the shipped
> E2B (step 1 fork + step 2 A/B), then probed length (long-form). This session makes the call
> S26 deferred to the guesser-eval: **which forms belong in the *product*** — re-chosen for "a
> readable, guessable *story* of Pip's day," not for "did the knob move?" Read-first:
> [`session-26-opener-formrot-ab`](../test-results/session-26-opener-formrot-ab.md),
> [`session-26-e2b-form-check`](../test-results/session-26-e2b-form-check.md), and the readable
> dumps under `docs/test-results/readable/session-26-opener-*.md`.

## The load-bearing reframe (this session's spine)

**The pilot's 6 forms were chosen to prove CONTROLLABILITY — that a knob exists and the model
obeys it.** A numbered **LIST** is the *best test shape* precisely because obedience is
unambiguous (numbered lines or not?). But **the product opener is a *story of someone's day*,
and a list is not a story.** So the forms inherited from the pilot are a *test* set, not a
*product* set. This session re-chooses the form set from the product question — **what are the
varied ways to *tell the story of a day* that stay a note a friend reads and a guesser can work
from** — and **LIST is dropped** (its job was testing the knob; it's done).

- This generalises: every pilot form should be re-judged as *story-or-not*, not *obeyed-or-not*.
  - **CHRONO** — the natural day-story (flowing, in order). **Keep** (it's the spine).
  - **NOTEBOOK** — jotted fragments; reads as a personal diary note. Story-adjacent — **judgment
    call** (does terse-jotted still read as Pip's day, or as a data dump?).
  - **SNAPSHOTS** — titled vignettes; narrative moments. **Probably keep** (varies telling, stays
    story).
  - **LIST** — numbered enumeration. **Drop** — not a story.
  - (LETTER, CAPTION already dropped in S26 — framing / length.)
- **The open design task:** what *replaces* the variety LIST gave? Candidates that vary the
  *telling* while staying a day-story: reverse-chronology, a single held MOMENT (one scene), a
  through-thread (the day via what Pip ate / who Pip met / how Pip moved), second-person address
  (sans letter framing). These are S27 design hypotheses — **let the guesser-eval + a read decide,
  not taste** ([[feedback-judge-detail-by-fit]]).

## What S26 established (don't re-derive)

- **Fork decided: E2B prompt-only.** The shipped E2B obeys forms prompt-only on rich named menus
  (step 1: 6 distinct shapes/anchor, content clean). Variety is free on the shipped model — no
  LoRA, no +1.2 GB, no iOS pivot. Trained-1B + 4B-prompt-only are documented alternatives.
- **Variety lever works (step 2):** mean opener word-overlap 0.269 → 0.234, 6/8 anchors more
  varied; the S16 landmark-monodominant collapse cases improved most (St Ives 0.342 → 0.290). The
  thread-B/S16 fix landed.
- **Letter-bleed + `FORM:` echo are gone** on the de-shaped product `GUESS_OPENER` (0/32 both
  arms) — they were `PILOT_SYSTEM` artifacts.
- **`pickBest` guards (loop + grounding) are already on** in the product path — step-3 was the
  *pilot* harness's gap, not this one's.
- **Wiring (all behind harness toggles, baseline unchanged):** FORM injects at
  `buildOpenerWriteUserMessage(..., form, lengthBand)`; planner picks via
  `buildOpenerPlanUserMessage(..., pickHint)`; both threaded through `TwoStageOpenerRunner.run(...,
  openerForms, lengthBand, plannerPickHint, batchIdSuffix)`. Subset + rotation in
  `OPENER_FORM_SHAPES` / `OPENER_ROTATION_FORMS` (Prompts.kt). Harness buttons ①–④ in
  HarnessScreen.

## The length finding (long-form: mostly a dead end, with one live branch)

S26 probed "longer openers" (③, band 350–500). **Length is structure-bound, and longer ≠
better:**

- **Only CHRONO scales** (208 → 348 w) — and the extra words are *texture, not new clues*
  (same 4 landmarks, more prose → clue-density-per-word drops).
- **LIST pads by *inventing*** (4 picks → 10 items; items 8–10 fabricated-but-plausible) — the
  constrained-RAG (#2) failure: output demand > grounded material → fall back to the parametric
  prior. (Another nail in LIST's coffin for the product.)
- **NOTEBOOK / SNAPSHOTS ignore the word target** — structure caps their length (SNAPSHOTS even
  *shrank*).
- **Variety basically unchanged** (long 0.228 vs short 0.234).

**The user's diagnosis — CONFIRMED by ④ (LONG + more material, planner picks 6–8):**
- **Invention collapsed.** Old plain-long: LIST made **8–15 items from 4 picks** (mostly
  fabricated). ④: **7–11 items from 6–7 picks**, and they read *grounded* (Bristol LIST: 7 picks →
  items 1–8 all real — Banksy / Bristol Blue Glass / Ferry Boat Co. / Pirate Walks / Broadmead /
  Cabot Circus / Aerospace Bristol). More material → the writer narrates real clues instead of
  inventing filler. **This is the constrained-RAG fix: feed enough grounded material for the output
  you ask for.**
- **The surprise: it did NOT get longer.** Median **248 w** (④) vs 283 (plain-long) vs the 350–500
  target — **E2B self-caps length**; given more picks it covers them *tersely* rather than padding.
  → **the word target is a weak lever; "more material" buys grounding + clue density, not length.**
- **Product takeaway:** the lever for *richer* openers is **more clues (pick more items)**, not a
  higher word target — and more named clues = better guessing. The cost is **variety** (picking 6–8
  of 8 eats the reserve), so the follow-on lever is **richer menus** (`WikivoyageFetcher
  maxMenuLines` 8→~14) → pick 6–8 *and* keep reserve. **S27 should measure ④'s per-anchor variety**
  (expect a dip) to confirm the richer-menu lever is needed.
- Data: `session-26-opener-formrot-long-more-20260625-2142.json`; readable dump at
  `docs/test-results/readable/session-26-opener-formrot-long-more-*.md`
  (regen: `python3 tools/readable_openers.py <file>`).

## S27 tasks (proposed order)

1. **Length question — mostly answered by ④** (more material → invention gone, but length
   self-caps; word target is a weak lever, "more clues" is the real one). The one remaining
   measurement: **④'s per-anchor variety** (expect a dip from picking 6–8 of 8) — if it dips,
   that's the trigger for the **richer-menu lever** (`maxMenuLines` 8→~14, pick more *and* keep
   reserve). Run that variety check + decide the richer-menu lever.
2. **Re-design the product form set** from the day-story question — **drop LIST**; confirm CHRONO,
   adjudicate NOTEBOOK, likely keep SNAPSHOTS; **propose 1–2 story-preserving replacements** for
   the variety LIST gave (reverse-chrono / held-MOMENT / through-thread / second-person). Wire the
   new subset into `OPENER_ROTATION_FORMS`.
3. **The guesser-eval is the arbiter** — gated/explicit-only ([[feedback-guesser-eval-explicit]]).
   It's what decides the final subset: does each candidate form help the median guesser's
   country→region→town ladder-climb vs CHRONO, or does it thin clue density? Run it (with an
   explicit go) over the chosen forms.
4. **Optional:** richer-menu lever (if ④ shows variety dips from picking 6–8 of 8) — a second
   `WikivoyagePrimaryFetcher(maxMenuLines = ~14)` so more named clues surface *and* reserve is
   preserved.

## What S27 is NOT

- Not more pilot training (the model thread is closed; this is product-form selection).
- Not the clue-round forms (opener only).
- Not the <300 MB int4 lever / S25 physical-device latency run (deferred, unchanged).

## Read-first / pointers

- `androidApp/.../harness/Prompts.kt` — `GUESS_OPENER` (de-shaped voice), `OPENER_FORM_SHAPES` +
  `OPENER_ROTATION_FORMS` (the subset to re-cut), `buildOpenerWriteUserMessage` (form + lengthBand),
  `buildOpenerPlanUserMessage` (pickHint).
- `androidApp/.../harness/TwoStageOpenerRunner.kt` — `run(openerForms, lengthBand, plannerPickHint,
  batchIdSuffix)`, the seed plumbing, `pickBest` guards.
- `tools/readable_openers.py` — batch JSON → readable markdown for sanity reads.
- Methodology: #2 (constrained RAG — the long-form invention is #2 biting), #9 (design for what
  the USER extracts), #16 (conditions-not-examples), #14/#23/#25 (guesser-eval hygiene), Probe 4
  (the de-shaping that makes the opener a note, not an artefact).
