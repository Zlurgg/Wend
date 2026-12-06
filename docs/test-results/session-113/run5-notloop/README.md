# S113 run 5 — the harness arm. **The pass could not read it, and finding out why is the result.**

`pass 12 … sampled sampled-notloop` · same prompt, same decoder, same anchors. The only difference is
which of the model's outputs the harness keeps.

## The control row said something impossible

| row | reads |
|---|---|
| `feed identical` | 12/12 |
| `system identical` | 12/12 |
| `task identical` | 12/12 |
| **`identical to baseline`** | **0/12** |

**Every input the model received was byte-identical on both arms, the decoder settings matched — and
the two arms agreed on nothing.** The pre-registration expected them to differ on 2–4 games and be
byte-identical on the rest.

## `Random.nextInt` — the seed is drawn per run

```kotlin
val seedBase = Random.nextInt(0, 900_000)   // GameSession.kt, the opener
```

The recorded seeds confirm it: **0 of 12 anchors got the same seed in both arms.**

| anchor | `sampled` | `sampled-notloop` |
|---|---|---|
| Somerville | 401563 | 468869 |
| Stuttgart | 421019 | 401315 |
| Brownsville | 424407, 424409 | 530680, 530682 |

**The S113 kickoff states the opposite** — *"Both arms of a pass get the same anchors **and the same
seeds**, which is as matched as this can be"*. That claim is false, and it was load-bearing.

## What this does to runs 2–5

**Pairing removed place variance — the largest noise term — and left sampling variance entirely
untouched.** Every sampled-against-sampled pass this session is **two independent draws**, not one
draw with one variable changed, and each carries the full ~20pp noise floor a paired replay was
supposed to buy off.

Which is exactly the reading those runs invite in hindsight:

| run | arm | RUNAWAY, control → arm |
|---|---|---|
| 3 | rotation | 0 → 1 |
| 4 | home | 0 → 1 |
| 5 | notloop | 0 → 2 |

Three arms, three controls that drew **zero**, three arms that drew one or two. Against a base rate
of 8% on n=12 that is what noise looks like. **None of the three "the arm made it worse" readings is
attributable to the arm**, and this document is the reason they are not reported as if they were.

Run 1 is the exception and survives: `.greedy` ignores the seed, so the baseline arm was deterministic
and the comparison was always across decoders by design.

**It is the S112 lesson one turn further on.** A place-matched replay is not input-matched; a
**prompt**-matched replay is not **seed**-matched. Each time, the fix was to freeze the thing nobody
had thought to look at, and each time the control row is what said to look.

## So run 5's numbers are not reported

RUNAWAY 0 → 2, `worst sentence repeat` 1 → 147, Stuttgart 103 w → 1,569 w. **Two arms that never saw
the same generation cannot be compared on the shape of their generations.** The rows are in the batch
for the record and none of them is a finding.

**The remedy is built** — `ArmRails.deterministicSeed`, seed derived from the place by FNV-1a, off by
default so the Bonsai baseline keeps the seeds every prior number was measured under. Arms `seeded`
and `seeded-notloop`. Run 6 is the re-measurement.
