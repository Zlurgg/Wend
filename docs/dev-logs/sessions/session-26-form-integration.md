### Session 26 — integrate the form-rotation variety lever into the real product opener

**On-device (Wend_E2B emulator, CPU), no host work, no pilot training.** The model/training
thread was answered (gate 1+2; Gemma 3 1B is the smallest content-usable base). S26 brings the
**form-rotation variety lever out of the pilot fixtures and into the real S16 opener pipeline**
(rich named Wikivoyage menus + the 150–280 w two-stage opener) and decides whether it survives
the guess-mode framing, and on which model. Read-first:
[`session-26-opener-form-integration`](../../handovers/session-26-opener-form-integration.md).
Data: [`session-26-e2b-form-check`](../../test-results/session-26-e2b-form-check.md) (step 1),
[`session-26-opener-formrot-ab`](../../test-results/session-26-opener-formrot-ab.md) (step 2).

#### Step 1 — the model fork: does the SHIPPED E2B obey forms prompt-only? **YES.**

The handover's cheap fork-decider. E2B can't run host-side (mlx's gemma4 loader can't load the
E-series), so it ran on the emulator through the real app: `FormRotationRunner` extended for an
E2B path — the shipped E2B engine, **live** Wikivoyage menus (`app.wikivoyageFetcher`, no
hardcoded place content per [[feedback-ai-driven-choices]] — a user catch mid-build, I'd first
pasted a snapshot), and the per-form **condition text** (untrained model → the bare token doesn't
grip; gate-1 milestone-0). 4 anchors × 6 forms, 0 errors.

**E2B does not collapse** — 6 distinct skeletons every anchor; strict ab_score 4/6, content read
~5/6 (NOTEBOOK obeys-but-letter-wrapped — scorer FN; SNAPSHOTS the one soft miss). Content clean,
grounded, correct landmarks (it's the shipped model). Two artifacts, both prompt-side: letter
bleed ("Dearest Friend… Pip") on 4/6 forms (a `PILOT_SYSTEM` artifact — the *product*
`GUESS_OPENER` is de-shaped) + a `FORM:` echo on CAPTION. **Fork decided: E2B prompt-only** —
variety free on the model already shipped; trained-1B (size win, content risk) and 4B-prompt-only
(no size win, E4B won't load) are the documented alternatives. Judge-content-before-shape applied
([[feedback-judge-content-not-shape]]).

#### Step 2 — wire FORM into the real writer + A/B it. **Form-rotation works on E2B.**

Injected FORM at the product writer (`buildOpenerWriteUserMessage(..., form)` on `GUESS_OPENER`),
**product-length** shape directives (not the pilot's short conditions), subset **CHRONO / LIST /
NOTEBOOK / SNAPSHOTS** (LETTER dropped — Probe-4 artefact framing, no clue value; CAPTION dropped
— inherently ~40–60 w). `form == null` keeps the exact V2 writer = a true baseline control.
**Step 3's guards were already on** — the *product* `pickBest` already disqualifies loops +
ungrounded candidates (the "missing net" was the *pilot* harness's, not this path's). A/B over the
8 real UK anchors × 4 repeats (forms cycled per cell), two harness buttons (① BASELINE /
② FORM rotation), 32 cells each, 0 errors.

**Result — the lever lands:**
- **Variety up** — mean opener word-overlap **0.269 → 0.234**, 6/8 anchors more varied; the
  landmark-monodominant collapse cases improved most (**St Ives 0.342 → 0.290**, Cambridge +
  Snowdonia +0.069). The S16 thread-B fix landing — vary the *telling* when the picks are forced
  identical.
- **Forms genuinely obeyed** (variety is shape-driven, not seed noise): LIST 8/8, SNAPSHOTS 8/8,
  CHRONO 6/8, NOTEBOOK good-on-read.
- **Letter-bleed + `FORM:` echo CLEARED 0/32 both arms** — step-1's prediction confirmed; the
  de-shaped product prompt suppresses them.
- **Content clean + clue-dense** — distinctive named landmarks across all forms, grounded, no
  loops/garble.
- **One tuning item:** LIST + SNAPSHOTS run over the 280 w band (med 330 / 319 vs CHRONO 208).
  More clue density for the guess game, but a length knob → motivates the long-form comparison.

**Harness UX fix mid-step:** the two A/B buttons were near-identical and mis-tappable (ran the
wrong arm); regrouped under a header with ①/② labels + unconditional spacing.

#### Step 3 (probe) — long-form: longer ≠ better; length is structure-bound

Probed a raised length band (350–500 w). **Only CHRONO scales** (208 → 348 w) — and with *texture,
not new clues* (clue-density-per-word drops); **LIST pads by inventing** (4 picks → 10 items, 8–10
fabricated — constrained-RAG #2 biting); **NOTEBOOK/SNAPSHOTS ignore the target** (structure-bound;
SNAPSHOTS even shrank). Variety basically flat. **User's diagnosis:** longer failed because the
*word target* rose without the *material* (8-item menu, only 4 picked) → the writer dilutes or
invents. **Corrected experiment wired = ④ LONG + more material** (planner picks 6–8 so the longer
writer has real clues): parameterized `buildOpenerPlanUserMessage(..., pickHint)` + threaded
`plannerPickHint` through `run()`. ④ was running at session-write; **its result is S27's first
read** (does more material kill the invention at length? → if yes, raise menu richness to keep
reserve).

#### The product-form reframe (the session's sharpest output) → S27

**The pilot's forms proved CONTROLLABILITY — that the knob exists and the model obeys.** A numbered
**LIST** is the *best test shape* (obedience is unambiguous) but **the product opener is a *story
of a day*, and a list is not a story.** So the inherited forms are a *test* set, not a *product*
set. **LIST is dropped for the product** (its testing job is done; the long-form invention seals
it). Next session re-chooses the form set from the day-story question — keep CHRONO (the spine),
adjudicate NOTEBOOK/SNAPSHOTS, **propose story-preserving replacements** for the variety LIST gave
(reverse-chrono / held-MOMENT / through-thread / second-person), with the **gated guesser-eval**
([[feedback-guesser-eval-explicit]]) as the final arbiter.

#### Where S26 stands / next

Variety lever **proven on the shipped model** — obeyed, varied (incl. the S16 collapse cases),
clean, zero training/size/iOS cost. Long-form probed (mostly a dead end; ④ is the one live branch).
Handover: [`session-27-opener-form-product-set`](../../handovers/session-27-opener-form-product-set.md)
— read ④, re-cut the product form set (drop LIST), run the gated guesser-eval. Deferred
(unchanged): the S25 physical-device latency run, the <300 MB int4 lever, the E2B convert port.
