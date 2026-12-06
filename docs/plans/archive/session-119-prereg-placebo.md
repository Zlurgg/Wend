# S119 — the pre-registered read for the PLACEBO pass

**Written before any of the four arms has run**, which is the whole point: *a pre-registered check
nobody can compute is not a check* (S98/S101), and the placebo exists precisely because
*a perturbation and a mechanism look identical without one* (S118).

Read with [`the S118 n=30 result`](../../test-results/session-118/framing-n30/README.md) and
[`S118's own pre-registration`](session-118-prereg-pinframing.md).

## The finding under test

At n=30, paired and seed-matched 30/30, `seeded-passedpins` returned:

| row | `seeded` | `passedpins` |
|---|---|---|
| RUNAWAY (>600w AND rep 3x+) | **8/30** | **0/30** |
| named a pin >5 km (22 non-runaway) | 11/22 (50%) | **4/22 (18%)** |
| BROKEN, human read | 12/30 | **1/30** |
| COST · pins named | 23 | 10 (−57%) |

The mechanism offered is S113's *a runaway is list mode*: the heading splits one undifferentiated
~21-bullet block in two. **0/30 at the control's 27% is ≈1 in 10,000, so it is suppression and not a
re-rolled sample** — but that argues only against luck. It does not separate *"these words work"*
from *"any structural break works"*.

## Why there are TWO placebos

**A placebo heading cannot be neutral.** Every candidate leans somewhere, and which way it leans
decides which error the read is exposed to. One placebo answers one question and hides the other, so
the pass brackets it:

| arm | heading | chars | what it holds constant | its lean, stated in advance |
|---|---|---|---|---|
| `seeded` | *(pins folded into the stops)* | — | the control | — |
| `seeded-passedpins` | `Landmarks you passed today:` | 27 | — | the arm under test |
| `seeded-placebo-tight` | `Landmarks and sights today:` | **27** | the noun; varies only the relational clause | toward **STOPS** — conservative |
| `seeded-placebo-wide` | `Other things for today:` | 23 | nothing but register and *"today:"* | toward **re-merging** the split |

`placebo-tight` is a byte-exact length match: the two prompts differ by **ten characters in one
span** (*"you passed"* → *"and sights"*), so total length is not a variable at all. Its lean is the
conservative one — if it still kills runaways, the split is the mechanism and there is no escape
hatch — but sharing *"Landmarks"* means a positive result licenses *"the relational clause does
nothing"*, not the broader *"the words do nothing"*.

`placebo-wide` carries the broader claim and takes the opposite risk: *"Other things"* is additive and
echoes `Things you saw and did today:`, so it may semantically re-merge the block it structurally
splits. **That risk is named here, before the run, so a wide-fails result is readable rather than
explained away afterwards.**

**Neither contains the word *list*.** S113 established that a runaway IS list mode, so a placebo
naming the failure mode could re-arm it and an underperforming arm could not be told apart from a
re-triggered one. That is what ruled out the otherwise-obvious `"Also on the list today:"`.

## How it runs

```sh
tools/run_ios_arm.sh pass 30 docs/test-results/session-119/placebo \
    seeded seeded-passedpins seeded-placebo-tight seeded-placebo-wide
```

**One fresh 30-anchor draw, never S118's list** ([[feedback-fresh-anchors-each-pass]]); every arm
replayed over it against a frozen `itinerary-context.json`; all four seeded, so the arms differ by
the heading alone ([[feedback-verify-the-control-is-held]], S112, S113 run 5).

**n=30 and not n=12**, because S118 established that a small draw *under-estimates* the runaway rate:
`seeded` gave 0/12 twice before giving 8/30 on comparable inputs.

**Do not pool with either S118 draw** — they replicate, which is stronger than pooling.

## THE CONTROL ROWS — read these before any result row

Exactly as S118, and a failure in any of them voids the pass rather than being reported alongside it:

- `feed−menu identical`, `system identical`, `task identical`, **first-attempt seed identical** — all
  must be **30/30 on every arm**.
- The anchors fed **no pins** must come back **byte-identical on all four arms** (S118: three of
  thirty did, and the unit test's *"no pins ⇒ the arms are identical"* is now asserted for every
  framing).
- `compare_arms.py` has been taught all four headings. **This is the fourth time that row has needed
  splitting** (S113 task line, S117 menu, S118 pin block, S119 placebos) — without it a perfectly
  controlled pass reports drift on each arm's own declared variable.

## THE PRE-REGISTERED READ

### Row 1 — RUNAWAYS. The structural question.

| `placebo-tight` | `placebo-wide` | reading |
|---|---|---|
| ≈0 | ≈0 | **the words do nothing; the split is the whole mechanism for list mode** |
| ≈0 | ≈ control | the split works, but a heading that echoes `SAW_AND_DID` re-merges it — **the pre-named risk, and it is a finding about headings, not a get-out** |
| ≈ control | ≈0 | falsifies the lean analysis above; would mean sharing the noun matters. Unexpected — say so loudly |
| ≈ control | ≈ control | **the specific wording is load-bearing.** Unexpected, and the most interesting outcome in the pass |

### Row 2 — `named a pin >5 km`. The semantic question.

**The expected result is that the placebos do NOT fix this**: the wrong-place day is the model
obeying *"Things you saw and did today"*, so only a heading that says something different about the
relation should move it. Control ~50%, `passedpins` ~18%.

- **Placebos ≈50%** ⇒ two mechanisms, cleanly separated: structure fixes list mode, semantics fixes
  the place. This is the outcome the kickoff predicts.
- **Placebos ≈18%** ⇒ the split alone is enough, i.e. the model treats a separately-headed block as
  not-the-day whatever the heading says. Surprising, and it would make the cheapest heading the right
  one.

### Row 3 — COST, `pins named`. **A placebo may WIN, and that is a real outcome.**

`passedpins` costs −57% pin naming, and Suwon showed what that buys and sells: it drops **Hwaseong
Fortress**, the UNESCO site that IS the guess. If a placebo delivers the same benefit at a lower
cost — pins still named, runaways still gone — **then the placebo is the better arm and should be the
one carried forward.** Registering this now, because finding it afterwards would look like tuning.

### Row 4 — the human read. BROKEN is the row that counts.

All 120 openers, four axes, graded as a reader ([`reading-results.md`](../../notes/reading-results.md)).
**Only the BROKEN count is comparable** — S118 measured that two human reads of one batch disagree on
~2 of 12, and `good` moved 5 → 11 partly through grader drift. Report `good` and `flawed`; compare
`broken`.

### Row 5 — the locale refusal. `games that RUN`, per arm.

S118 lost Gyenesdiás on the arm at n=12 (`REFUSED — unsupported language or locale`, on a Hungarian
prompt differing by 29 characters) and lost none at n=30. **120 games across four arms is the best
estimate of that rate this project will have.**

- Similar losses on all arms ⇒ a MODEL property for the breakpoint map, not an arm cost.
- Systematically more on the framed arms ⇒ headings perturb prompts across the refusal boundary, and
  that is a **real cost** of any prompt work on this model.
- **Do not read a lost game as a prose defect** — different failure, different fix.

## What would make me abandon the framing entirely

Stated in advance so it cannot be softened later: **if both placebos reproduce `passedpins` on every
row, then `PinFraming.PASSED` is not a content finding at all** — it is a structural one, the S118
write-up's mechanism paragraph is wrong as stated, and what gets carried into Track-B is *"break the
menu block up"*, not *"tell the model it passed them"*.
