# S121 · Pre-registered read — the thin-cell fix

**Written before the pass returned.** `tools/run_ios_arm.sh pass 30 … baseline default sampled-rotate-floor`
— **fresh anchors**, because the S121 default pass's draw is spent
([[feedback-fresh-anchors-each-pass]]).

## The arms

| arm | what it is |
|---|---|
| `baseline` | greedy, v11 — **the control**, and what the app played before this session |
| `default` | the new default: sampling + `ROTATE` + `V11_NO_SHORT_NOTE` |
| `sampled-rotate-floor` | `default` with **one rail swapped**: `V11_PICTURE_FLOOR` |

`V11_PICTURE_FLOOR` is v11's ¶2 with the length **cap** removed and the sufficiency **floor** kept.
It adds **no length instruction** — asserted by test, scoped to the new paragraph.

## Why — the cause, not the symptom

`NO_SHORT_NOTE` drops v11 ¶2 whole, and that paragraph did two jobs
([[project-directives-do-double-duty]]):

- **cap** — *"a few short lines"*, *"briefly told"*, *"Short and true, never long and embroidered"*.
  S120 earned the right to drop this (median 94 → 122.5 words).
- **floor** — *"just enough that someone reading it could picture where you'd been"*. **Nothing else
  in the prompt says a stop must carry enough to place it.**

The default's medians were healthy **by cell** (BOUGHT 134, DID 147, EATEN 118, OLDEST 166, WATER 195).
The failure is a **tail**: `EATEN` 18 / 27 / 43 and `DID` 36 / 63. Mush is the enemy, so the tail is
what matters.

## THE PRIMARY ROW — decided in advance

**Openers under 60 words.** In the S121 default pass: **5 of 30** (18, 27, 36, 43, 63).
`baseline`: 1 of 30 (42). **Prediction: the floor arm cuts this toward baseline's rate without
restoring the cap.**

## THE ROWS THAT MUST NOT REGRESS

The floor arm inherits the default's wins or the fix is not worth having. Against the default's
S121 numbers — **on a different draw, so these are references, not thresholds**:

| row | `default` (S121 pass 1) |
|---|---|
| frame 3x+ | 3/30 |
| 5-grams shared by 3+ games | 17 |
| named a pin >5 km away | 8/30 |
| RUNAWAY | 2 |
| `ends_clean` | 28/30 |
| BROKEN (human read) | 6/30 |

## THE FAILURE MODE THIS FIX COULD HAVE — name it now

**The floor could act as a cap.** Restoring any part of ¶2 risks bringing back the terseness S120
measured away. **The tell is the MEDIAN**: if the floor arm's median words falls materially below the
default's (131.5 in pass 1), the clause is capping, not flooring, and the fix must be reverted
([[feedback-removal-establishes-cause]] — a restoration the read does not earn goes back too).

**The second tell is `words max`.** If the floor arm's tail grows instead, it has bought length at the
runaway end, which is the opposite trade.

## THE CONTROL

`baseline` is on this pass to say whether the DRAW moved, not to be re-litigated. In pass 1 it gave
BROKEN 14/30, leaks 16/30, frame 3x+ 13/30. **If it comes back far from that on fresh anchors, place
variance dominates this pass and every other row is read with that in mind** (S112: a control arm's
job is to come back identical; here it cannot, so its job is to size the noise).

## WHAT WOULD MAKE ME REVERT THE DEFAULT

Stated in advance so it is not rationalised later: if `default` on THIS draw comes back with BROKEN
at or above `baseline`'s, the pass-1 result (14/30 → 6/30) was a draw artefact and the default change
does not stand.
