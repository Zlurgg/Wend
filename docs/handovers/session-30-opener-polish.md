# Session 30 handover — opener polish (pull-tic + REVERSE_CHRONO) + the continent/stone probe

> **Cold-pickup for a clean session.** The S29 appetite×form opener is a validated, reproduced win.
> The S30 transit lever was spiked and **dropped** (E2B confabulates transport — see below); this
> handover is the *rest* of the planned S30 work, which the spike never touched. Baseline is clean
> (spike reverted to the S29 commit; 188 tests + assembleDebug green).

## Read first

- [`opener-transit-and-polish`](../plans/opener-transit-and-polish.md) — the plan (OUTCOME box at top:
  transit struck; the pull-tic / REVERSE / probe sections are still live).
- [`session-30-transit-spike`](../test-results/session-30-transit-spike.md) — why transit was dropped
  + the kept extraction-shape takeaways.
- [`session-29-appetite-form-ab`](../test-results/session-29-appetite-form-ab.md) +
  [`session-29-openers-readable`](../test-results/session-29-openers-readable.md) — the baseline the
  polish improves on; the three reader-level levers it surfaced.

## What transit taught us (don't relitigate)

- **Transit-as-a-means is an E2B wall** — pushed past the material the model fabricates transport
  (hallucinated bus #13, invented ferry). Only an explicitly-rideable picked item (heritage railway)
  narrates cleanly — which already worked. [[project-transit-confabulates-e2b]]. **Do not re-attempt.**
- **Menu shape is settled:** the structured `{{listing}}` parse is right; the lever is section
  *selection*, and the **S29 set (See/Do/Buy/Eat/Drink) is correct** — `go`/`sleep` add logistics/
  accommodation junk. **Prose-mining is not needed.** No menu work required for this session.

## The work (all prompt-only on E2B, positive-steering, [[feedback-ai-driven-choices]])

Two clean, *promptable* tics — both visible all over the S29 + spike runs, both unlike transit
(they're over-narration, not a capability wall):

1. **The pull-tic (lever C from the plan).** The `GUESS_OPENER_STANCE` voice over-narrates Pip's own
   motive: *"the pull toward the old was strong"*, *"the pull was the movement"*, *"the whole day was
   about the transition"*. Add a **show-don't-tell** line to `GUESS_OPENER_STANCE` (in `Prompts.kt`)
   that keeps the lead-with-the-bit stance but **enacts** the pull instead of stating it. Don't undo
   the stance; just stop it naming the thesis.
2. **REVERSE_CHRONO ramble (lever B).** Still pads + tacks on the redundant *"I started the day by…"*
   restart tail (`OPENER_FORM_SHAPES["REVERSE_CHRONO"]` in `Prompts.kt`). **Tighten once** (forbid the
   recap/restart tail explicitly); **drop it** if the fix doesn't hold (3 forms × 5 appetites stays
   coprime — pairs still decorrelate). S22 flagged reverse-tellings as coin-flips even at 4B, so drop
   is an acceptable outcome.

Both apply to **both A/B arms** (quality fixes, not the variable) — verify by **direct inspection of
the new output** (is the tic gone? is the tail gone?), not a confounded cross-run overlap delta (#23).

## Forward framing — the appetite is the engine for what Pip *does* (S30)

Keep this in view when you reach the appetite×form A/B (and any crew refinement): the Wikivoyage menu
(See/Do/Buy/Eat/Drink) is a **tourist's consumption checklist** — venues to visit — and it's *narrower
than "what Pip can do."* It has no listing for talking to a fisherman, finding a small object,
wandering, getting rained on, or just being somewhere. That gap is why S28 read the openers as a
**"tour log, not an adventure."** The **appetite is the mechanism that adds the non-menu dimension of
*doing*** (Talker → overheard talk, Magpie → small finds, Rambler → the journey — none are listings):
**the menu says *where* Pip is; the appetite says *what Pip does there* beyond touristing.**

Consequence: **"more things Pip can do" = extend the CREW, not the menu taxonomy.** Those doings aren't
fetchable, and S30 proved pushing the model to do something *not in the menu* confabulates (the transit
"bus #13" — [[project-transit-confabulates-e2b]]). So the appetite is the only *safe* breadth-of-
activity lever (a lens on real material, not invented incident). If the read motivates it, grow the
crew (candidates: a **Maker** / **Tracker** / **Loafer**), each passing the orthogonality test (#12/#4:
forces a non-default action — Watcher failed, Talker bit); low-agenda wants (Drifter/Loafer) are the
riskiest (collapse to tour-log). Full framing in
[`pip-personas-and-forms`](../plans/pip-personas-and-forms.md) ("the appetite is the engine for *what
Pip does*" + the crew-growth note).

## Measurement

- **Re-run the appetite×form A/B** (① S28-baseline-writer vs ② appetite×form, the S29 setup) over 8 UK
  anchors × 4, user drives ([[feedback-harness-driving]]) — confirm the polish didn't dent the
  appetite character (the load-bearing win) and the tics are gone on read.
- **Then the continent/stone probe** (plan §D, transit-caveat line now moot): one city per continent +
  the Lyon stone control (Kyoto/Fez/Salvador/New Orleans/Sydney/Lyon — New Orleans + Sydney need a
  live resolve-check; add to `MultiCountryAnchors.corpus`), `jittersPerAnchor = 5`, the appetite×form
  arm. Reads: (a) place-as-variety; (b) the **UK-stone hypothesis as a gradient** (does the
  stone/grey-damp reflex persist off UK material — wood Kyoto, zellij Fez, brick New Orleans? persists
  in stone-Lyon but not the non-stone cities → grounded-in-stone; persists everywhere → model-deep).
  **No-hardcoding guardrail:** the material palettes are the *read-expectation*, never prompt input.
- **Gated guesser-eval** — explicit-only ([[feedback-guesser-eval-explicit]]); the proper arbiter for
  whether the appetites help the median guesser. Not run by default.

## Parked (unchanged)

- **Gold-corpus capture** (Lever-2 training set) — still deferred until the opener settles.
- **Lever 2 (tune Pip)** — parked; the want + interiority work prompt-only on E2B.
- **The inland-tide reflex** + the menu **chain-junk** residual — small measure-first items, not this
  session's focus.

## Files

- `androidApp/.../harness/Prompts.kt` — `GUESS_OPENER_STANCE` (pull-tic line); `OPENER_FORM_SHAPES`
  (`REVERSE_CHRONO` tighten/drop) → `OPENER_ROTATION_FORMS`.
- `androidApp/.../harness/OverpassClient.kt` — add New Orleans + Sydney to `MultiCountryAnchors.corpus`
  (verify resolve) for the probe.
- `androidApp/.../harness/HarnessActivity.kt` / `HarnessScreen.kt` — the A/B buttons + a probe button
  (`jittersPerAnchor = 5`).
- `androidApp/src/test/.../PromptsTest.kt` — assert the pull-tic show-don't-tell line; update the
  REVERSE_CHRONO shape test if dropped.
