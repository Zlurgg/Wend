# S122 · mask arm, THIRD ladder batch — 10 whole games

Run after the session close, to put a third sample on the runaway question. Unpaired (`ladder` always
draws fresh — user, S94).

## The holes stay at zero — and the detector has a false positive

`fed 0/43`, `served 1/32` — **and the one flagged served text is NOT a hole**:

> `The Great Synagogue is the largest in Europe.  \nThe Széchenyi Medicinal Bath is the largest in Europe.`

That is a trailing double space before a line break. Both sentences are complete; nothing was excised.
My `[ ]{2,}` clause catches formatting as damage. **The true count is 0/43 and 0/32**, consistent with
the first two batches — but the corpus baselines (11.4% / 5.9%) were computed with the same clause, so
they are very slightly overstated in the same direction. The gap between 11.4% and 0 is far larger than
the error; the direction of the finding is unaffected.

## The runaway row — three samples, and the draw dominates

| batch | runaways |
|---|---|
| ladder-mask (no fold) | **0 / 10** |
| ladder-mask-fold | **3 / 9** |
| ladder-mask-b (this) | **1 / 10** |
| **pooled** | **4 / 29** |

The 3-of-9 that prompted this run did **not** repeat. Pooled 4/29 against 0/10 and 1/10 either side of
it is the shape of draw variance, which is what the code already said: the only delta between batches
1 and 2 was the diacritic fold, and **a fold that runs after generation cannot change what the model
writes**.

**What is still missing is the comparison, and it should be said plainly.** The 1/30 and 1/29 quoted
against these are **opener passes replaying a frozen context** — a different mode over different
places. **No ladder batch on the control arm exists**, so the mask arm's runaway rate has nothing
matched to read it against. Anyone wanting that number must run `ladder` on
`seeded-rotate-no-short-note` and compare like with like.
