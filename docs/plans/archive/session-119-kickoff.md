# S119 kickoff — THE PLACEBO, THE PLAYTEST, AND THE VERDICT ON THE FOUNDATION MODEL

> **S118** built the quality instrument and measured the framing arm to a conclusion. Read:
> [`session-118`](../../dev-logs/sessions/session-118-the-quality-instrument-and-the-framing-arm.md) ·
> the n=30 read: [`framing-n30`](../../test-results/session-118/framing-n30/README.md).

**This session ends the Apple-model arc.** Three phases, in order, and the third is the deliverable.

---

## STEP ZERO

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest \
          :shared:testAndroidHostTest :shared:iosSimulatorArm64Test
```

**Expect 647 tests, 0 failures — 21 `androidApp`, 626 shared, 615 on Native.**

Then read `docs/test-results/session-118/framing-n30/README.md` **before** running anything, and
[`reading-results.md`](../../notes/reading-results.md) when any batch lands.

---

## 1. THE PLACEBO ARM — the one control the S118 result needs

**The finding it must defend:** `seeded-passedpins` took runaways **8/30 → 0/30** on matched seeds,
and the wrong-place rate **50% → 18%**, replicated across two independent draws. The mechanism offered
is S113's *a runaway is list mode* — the heading splits a 21-bullet block in two.

**The alternative that has not been excluded:** *any* structural break in the list would do it, and the
words `"Landmarks you passed today:"` are doing nothing. Under sampling, a 29-character change is a
different trajectory. **The 0/30 rate argues against pure re-rolling (≈1 in 10,000 at the control's
27%), but not against "a heading — any heading — breaks the enumeration".**

**Build `PinFraming.PLACEBO`:** the pins in their own block at the same position, under a heading of
comparable length that carries **no relational information** — it must not say the pins were passed,
seen, near, or anything about their relation to the day. Something deliberately empty
(`"Also on the list today:"` is a candidate and is not a recommendation — pick it in the session and
say why). **Same length band, same position, same order, same rendered text.**

**Pre-register before running** ([[feedback-no-change-on-one-finding]]), and the read is a three-way:

| outcome | reading |
|---|---|
| PLACEBO kills runaways **and** fixes wrong-place | the heading's WORDS do nothing; the split is the whole mechanism |
| PLACEBO kills runaways, does **not** fix wrong-place | **the expected result** — structure fixes list mode, semantics fixes the place |
| PLACEBO does neither | the specific wording is load-bearing; unexpected, and worth saying loudly |

**Run it paired against `seeded` AND `seeded-passedpins` on one fresh draw** — three arms, one anchor
list, `run_ios_arm.sh pass 30 <out> seeded seeded-passedpins seeded-placebo`. n≈30, because S118
established that **n=12 under-estimates the runaway rate** (0/12 twice, then 8/30).

**Then the SPLIT, only if the placebo read licenses it.** Close pins stay stops, distant ones are
framed — this is what would keep **Hwaseong Fortress** at Suwon while still losing **Big Ben** at
Hampstead. It needs a distance constant, and **a constant needs a job** (user, S112): the job is *"is
this pin in the same settlement as the anchor"*, which S117's instrument failed to answer and nothing
has answered since. **Do not pick a number off S118's 30 anchors** — that is tuning on the read.

---

## 2. THE PLAYTEST — play games, not batches

Every number in S118 is the **opener**. The clue ladder, the map, the reveal and the endgame have not
been touched since S115/S116, and **a defect only running it can find is not reachable from a passing
build** — S114 found two, S115 found eight including a reveal that crashed every game.

- Play whole games on iOS, with the best arm the placebo read supports, and **read as a player**, not
  as a scorer.
- **The clue caps are still Bonsai's** — `CLUE_MAX_TOKENS = 200`, `VERDICT_MAX_TOKENS = 120`, never
  un-borrowed. `OPENER_MAX_TOKENS` was un-borrowed at S112 and the clue side never was.
- **The clue side has no paired instrument**, and `runLadderBatch` has no place-matched replay **by
  design** (S94). Say so rather than reading an unpaired clue comparison as matched.
- Carried defects worth watching for: ~2 stranded excisions per game on the shipping path
  (`"a monument located in , Latvia"`), the diacritic-blind leak rail, and the repeated-FRAME
  blindness on the clue ladder (S115).

---

## 3. THE VERDICT — close out the foundation-model question

**This is the deliverable** ([[project-feasibility-investigation]]: *the answers are the product*).
Write it against the evidence in the record, not from impressions, and answer the user's questions in
their words:

### a. Can we use it?
Bring together what is already measured: it runs on-device, it is **byte-deterministic per (place ×
prompt × seed)** — 11/11 and 30/30 identical replays — which is a property Bonsai does not have and
which is worth a paragraph on its own, because it is what makes a paired A/B possible at n=12 instead
of n≈30. Against that: the **locale guardrail fails closed and costs a whole game** (S118), the
surface is `sampling`/`temperature`/`maximumResponseTokens` and **exposes no repetition penalty**
(S113), and it is `instruct_300m` class.

### b. Can we tune it?
The honest answer has three tiers and the record supports all three:
- **Decoder — YES, and it is the biggest lever found.** `seeded` (top-k 20 + stable seed) took
  runaways 2→0 and worst repeat 52→2 (S117). Nucleus p=0.9 is **worse than greedy** — a recorded
  negative.
- **Feed — YES, and larger than expected.** One heading took runaways 8→0 and wrong-place 50%→18%
  (S118), pending the placebo.
- **Prompt — UNKNOWN, because no prompt arm has ever run** on this model. Three are wired since S112.
  If the session has room after §1 and §2, run them on `seeded` and this is where they go.

### c. Can it work? Where? How much?
**Split by surface, because the record does.** The opener is where the model was measured and where it
responds to tuning. The **clue ladder's failures are FEED problems, not model problems** — recitation
is 47% Apple against 41% Bonsai and **identical at 60% at the COUNTRY rung** (S114), and the
upper-rung feed does not constrain the output at all (S115). Quantify with the counters that exist and
**name what no counter can see** — recitation, and the GUIDE axis, which is still eyeballed.

### d. Compare it with Bonsai
The comparison the branch exists to make. Material already in the record:
- **A LEAK RATE IS A PROPERTY OF THE (PROMPT × MODEL) PAIR** — Bonsai's rails leave Apple at its
  pre-rail baseline (S111).
- **THE MODEL THAT USES THE FEED MORE, LEAKS MORE** — Apple 24% anchor-naming vs Bonsai 8%, and
  leaking games name MORE fed items (S116). That is not "Apple is worse at rails".
- **Recitation is level at the country rung** (S114).
- Cost: Bonsai is **120 s/run device-GPU** (S109/S110, and the 273 s figure was emulator-CPU).
- **Bonsai samples and cannot be seed-matched the same way**; every Bonsai arm clears a ~20pp noise
  floor at n=10 ([[feedback-verify-the-control-is-held]]). **Say what that costs an experiment.**

### e. Anything else
Candidates the record already carries, to include or explicitly set aside: the **29-character
guardrail flip** as a portability warning for any prompt work on platform models; **determinism as a
methodology asset**; and the fact that **every counter this harness owned measured a defect** until
S118, which is a lesson about evaluating small models generally, not about Wend.

**Where it goes:** this is Track-B and write-up material
([`session-93`](../session-93-the-clue-surface.md) holds the write-up split). It is *answers*, so it
belongs in `docs/notes/on-device-ai-notes.md` or its own doc — decide in the session and say which.

---

## 4. OWED — the context budget is OVER, and the cause is measured

**52.5 KB auto-loaded against a ≈40 KB target** (CLAUDE.md 37.1 + this kickoff 8.6 + `MEMORY.md` 6.9).
S118 measured the cause rather than guessing at it:

| | S106 close | now |
|---|---|---|
| standing rules | **83** at ~80 B mean = 6.6 KB | **141** at **119 B** mean = **16.9 KB** |

**The rules section alone is 54% of CLAUDE.md.** This is precisely the regrowth
[`session-close.md`](../../notes/session-close.md) predicts, and its prescribed move is **compression,
not archiving** — the *trigger* stays loaded, the *derivation* is already in
[`lessons.md`](../../notes/lessons.md).

**Do it deliberately, not at a session close.** S103's audit is the warning: asked to archive
"closed-surface" rules it found that category nearly empty, so **archiving by surface would have
unloaded live lessons**. The discipline is S106's — compress each rule to one line, then **verify
every trigger survives** in CLAUDE.md or `lessons.md` before committing the cut.

**S118 added 8 rules and did not compress**, which is honest about the direction of travel and is the
reason this is written down rather than left to the next byte count.

## 5. WHAT NOT TO DO

- **Do not adopt `PinFraming` before the placebo.** The mechanism is unproven even though the effect
  is not.
- **Do not pick the split's distance constant from S118's anchors** — that is tuning on the read.
- **Do not pool the two S118 draws.** They replicate; that is stronger than pooling.
- **Do not quote `good` counts across sessions as if they were calibrated** — 2/11 then 11/30 is
  partly grader drift, and only the **broken** count has been stable.
- **Do not read a lost game as a prose defect.** It is a locale refusal with a different fix.
- **Do not run the guesser-eval** unless the user asks ([[feedback-guesser-eval-explicit]]).
