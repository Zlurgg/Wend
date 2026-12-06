# S122 · the CONTROL ladder batch — `default`, 9 of 10 games

Run after the close to fill the gap the third mask batch named: the mask arm's runaway rate had
nothing matched to read it against, because the 1/30 and 1/29 quoted at it were **opener passes over
a frozen context** — a different mode, different places.

**`default` is `mask` minus exactly `maskAnswerTerms`.** (`seeded-rotate-no-short-note` would have
added `deterministicSeed` as a second difference.) Same mode, same n, one flag apart — though
`ladder` draws fresh, so this is matched on ARM and MODE, never on place.

---

## 1 · THE FED-SLICE ROW — now matched, and it is the session's cleanest result

| | fed slices holed |
|---|---|
| **CONTROL `default` (strip ON)** | **9 / 42 — 21.4%** |
| mask batch 1 | 0 / 48 |
| mask batch 2 | 0 / 37 |
| mask batch 3 | 0 / 43 |
| **mask, pooled** | **0 / 128** |

**21.4% against 0 of 128.** Until now this rested on comparing one arm's batches against a corpus
baseline computed across many arms and sessions; it is now like-for-like. Zero is by construction —
nothing strips the input on the mask arm — so the value of this row is the CONTROL half: it confirms
the defect is live on the shipping arm at the rate claimed, in the mode being measured.

**The control's 21.4% is HIGHER than the corpus's 11.4%**, and the likely reason is the mode: `ladder`
plays every rung of every game, so it is dense in the upper-rung slices where the strip does most of
its damage, while the corpus mixes in opener-only batches that generate no clue slices at all.

## 2 · THE RUNAWAY ROW — no effect, and the 3-of-9 is settled as noise

| | runaways (>600 w AND a sentence 3x+) |
|---|---|
| **CONTROL `default`** | **1 / 9** |
| mask pooled | **4 / 29** (0/10, 3/9, 1/10) |

11% against 14%, indistinguishable at these n. **The mask arm does not cause runaways.** The spike
that prompted the extra batches was draw variance, which is what the code always implied: the only
delta between mask batches 1 and 2 was the diacritic fold, and a fold that runs after generation
cannot change what the model writes.

## 3 · THE SERVED-TEXT ROW DID NOT REPRODUCE — say so plainly

**The control served 0 of 32 holed clue texts**, against the corpus's 5.9%. At n=32 the corpus rate
predicts about two, so zero is unremarkable — but it means **this batch does not independently confirm
that a hole reaches the player.** That claim still rests on the corpus (62 of 1,048) and on the
Canberra/Hall game, where a fed hole was copied verbatim into a served clue.

⇒ **The fed-slice row is confirmed matched; the served row is not.** The mask still removes the cause
either way, and the fed rate is what the model reads.

*(Detector note: the `[ ]{2,}` clause is dropped from these counts — S122 found it flags a trailing
double space before a line break as damage. Every number on this page uses the corrected pattern.)*
