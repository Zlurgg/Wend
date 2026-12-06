# S122 · draw 2 — pre-registered, written before the run

Draw 1 is [`leak-read.md`](leak-read.md). **Same two arms, same rows, a FRESH 30-anchor draw**
([[feedback-fresh-anchors-each-pass]]): `seeded-rotate-no-short-note` (control) against
`seeded-rotate-leakrank`. Output: `leakrank-b/`.

**Why a second draw and not a bigger one.** Three numbers about the same question disagree, and none
of them is a band:

| source | switches landing on a runaway |
|---|---|
| offline replay, whole sampled corpus | 8 / 63 |
| …its S121-default slice | 0 / 12 |
| draw 1, live | 1 / 4 |

**ONE DRAW IS NOT A BAND** (S107). Pooling two draws is the cheapest thing that turns 1-of-4 into an
interval worth reading.

---

## THE ROWS — unchanged from [`leak-prereg.md`](leak-prereg.md), in reading order

1. **CONTROL FIRST.** Non-leaking openers must be byte-identical across the arms, and `arm_rails`
   must differ by exactly `leak_severity_gate`. **If this fails nothing else on the page is
   readable** — find the moving input before reading any other row (S112).
2. **THE SWITCH COUNT — state it before any rate.** Draw 1 switched 4 of 30. Every row below is
   against *that* denominator, not against 30.
3. **THE COST ROW IS THE PRIMARY ROW THIS TIME.** Of the switches, how many land on an opener over
   600 words or one that does not end clean? This is the row draw 1 failed and the row the three
   disagreeing numbers above are about.
4. **THE TOWN ROW.** Of the games whose shipped opener leaks the town, how many had a retry that also
   leaked the town? Draw 1: **5 of 5**. If it repeats, *a severity ladder cannot move `town`* stops
   being an observation about one draw.
5. **Human read of the differing pairs only** — 26 of 30 were identical in draw 1, so this is small.
   BROKEN quoted.

## THE DECISION RULE — written now, so the result cannot choose it

Pooled over both draws, let *S* be the total switches and *R* those landing on a runaway.

- **R / S ≥ 1 in 5** → the gate is **not adoptable as built**. It buys severity at the tail, which is
  what S121's floor arm was rejected for. The next move is a length bar on the retry, built and left
  OFF with its own read — **not** an adoption with a caveat.
- **R / S ≤ 1 in 10** → the draw-1 runaway was noise. The arm is then a **modest, real** improvement:
  three prose wins and two tier drops, with `town` untouched.
- **Between the two** → undecided, and it is reported as undecided. No third draw chasing it
  ([[feedback-levers-are-partial]]).

**And in EVERY branch, `town` is the row that decides whether this matters at all.** A gate that
cannot move the worst tier is a small fix however clean its cost row comes back — say so plainly
rather than letting a passing cost row read as a win.
