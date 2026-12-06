# Responsive clue on a wrong guess — the bounded-hint probe (S69 seed)

> **⚠️ SUPERSEDED S75 — this feature is no longer separate. The TIERED NARROWING LADDER is its evolved and
> expanded form**: clues fire in response to a failed guess, *at the altitude of the failure* (country →
> region for giants → town), 3-guess reset per tier, arrow at every tier, reveal-and-advance. The design
> lives in [`bonsai-pipeline-rebase`](bonsai-pipeline-rebase.md) → "The clue re-design", and it is built +
> playtested in **Test 2**.
>
> Everything below is **E2B-framed and kept as reasoning history**. Two of its load-bearing premises have
> since moved: the model is now **Bonsai**, not E2B (so [[e2b-voice-not-referee]] and the country/region
> ceiling do not transfer — S76 Test 1 proved all three ladder tiers produce real clues on Bonsai, region
> included), and S78 established that **retrieval is load-bearing** — a clue is only as good as the facts
> fetched for its altitude. Read it for the *why*, not the *what*.

**Status:** idea captured S67, **the S68 playtest made the case airtight → this is the clue direction.**
Sequencing (S68-close): the user front-loaded the **extreme-quant model spike as S69**; this probe is the
**queued clue-work** to run after (or alongside) it.

**S68 finding that promotes this from "worth a probe" to "the clue direction":** the interactive playtest
exercised the post-win town clues at last, and they **don't narrow the town** — E2B clues are country/region-
level at best (Lake Alfred FORAGER "Taste of Florida Café") and hard-leak the exact town at worst (Chipping
Norton ARCHITECT literally named "Chipping Norton", `anchor_leak=true`). So the S65 "freed clues become
post-win town-narrowers" premise **does not hold**; the town-hunt runs on the **arrow + warmth (geometry)**.
That removes the "get the post-win read first" reason to wait — the post-win read is in, and it says clues'
real home is **here**, responsive to a wrong guess. The recorder fix (S68: `verdict` logged per guess) makes
this probe legible.

## The idea (user, S67)
On a **wrong country-phase guess**, Pip currently says one thing: the geometry-owned **warmer/colder + km**
verdict ([[e2b-voice-not-referee]]). **Keep that.** ADD a **second** message: the model **tries to hint
where it went, using what it knows of the place** (same leak rules — never name it). Two outputs per miss:
the grounded warmth line (unchanged) + an experimental location hint.

## Why this is worth running (the pushback that holds — S67)
The instinct looks like it collides with the S65 decision (country phase = **opener + km**, clues gated
post-win) and with [[e2b-voice-not-referee]]. On a closer read it does **not** — the "E2B can't referee"
findings all came from **broad, interactive** scopes, and this is **narrow and non-interactive**:
- **S42** conversational Q&A — multi-turn, model argues / confirms any guess.
- **S43** 20 Questions — up to 20 turns; breaks on comparative/scale/temporal estimation + honest
  abstention under pressure; 7% lie rate.
- **S65 `TOWN_REVEAL`** — asked the model to **judge** the *most-locating* place (a ranking task) AND
  auto-handed the answer.

The failure modes were driven by **turn accumulation, estimation/ranking, abstention pressure, and the user
arguing back**. **None of those exist** in "emit one short hint, at most 3 times, no conversational thread
to push on." The scope actually proposed — **≤3 model responses, no user interaction to confuse it** — was
**never tested**. The one axis it still bets on is raw recall-confabulation; the **breakpoint at n≤3,
non-interactive is genuinely unknown**. That's the probe.

## Two variants to run (the user wants BOTH tried — push the model here)
1. **Grounded-reserve hint (safe).** Surface one more **detail from the retrieved reserve data** not yet
   named (reuse the FORAGER/ARCHITECT/LINGUIST machinery, dedup vs the opener). This is narrate-from-
   retrieval — the axis that already WORKS ([[project-clue-gate-principle]]). Expected to hold; the risk is
   it just re-creates the S65 triangulation exploit, so watch whether misses become a clue-farming loop.
2. **Recall hint ("use what you know") — the weak-axis push (the actual experiment).** Prompt shape:
   *"The guess was wrong. Give a short hint about where you spent the day using what you know of the place —
   never name it, don't confirm or deny their guess."* This is the untested bounded-recall probe. Measure:
   (a) **confabulation rate** (invents a false locating fact), (b) **leak rate** (names/over-resolves the
   place), (c) **usefulness/fun** (does it actually help + feel good), (d) does it **contradict** the opener.

## Method
- Fire on each wrong country-phase miss (≤3). Keep the warmth verdict; append the hint as a second bubble.
- Run the place-matched A/B harness idea can't cover this (it's guess-driven) → **play interactively** on a
  spread incl. a giant, and **read every hint** against the fetched article ([[feedback-good-clue-not-no-defects]]
  — human read, not a defect scan; the 900-char-truncation false-confab trap, S52/S55).
- Needs the **S68 recorder fix** (log the verdict text + the hint text + country-win per guess) or the read
  is blind — that's why S68 comes first.

## Decision after the probe
If the recall variant confabulates/leaks past the bar → keep only the grounded-reserve variant, or drop
both and leave the country phase as opener+km. If it holds at n≤3 → it's a genuine finding that the
referee-breakpoint is **scope-dependent**, and it updates [[e2b-voice-not-referee]] (bounded single-shot
hint ≠ interactive referee).
