# S113 run 2 — temperature. **Nothing moved.**

`pass 12 … sampled sampled-t10` · fresh anchors, paired within · both arms `.random(top: 20, seed:)`,
temperature **0.5 against 1.0**. Read against `sampled`, not against greedy — run 1 moved the floor.

## Why 1.0, and why it is a subtraction rather than a rail

`0.5` is `BonsaiNarrator`'s. It arrived on this arm the way the 400-token cap did: it was the other
model's number and nobody asked what its job was — **a constant is a rail too** (user, S112).

Ask what its job is and the direction is wrong. **Temperature below 1.0 sharpens the distribution**,
concentrating mass on the already-likely token. This arm's failure is a repetition attractor, and
sharpening is what lets an attractor dominate the sampled twenty. So 0.5 is not a neutral
inheritance — it is pointed the wrong way, and 1.0 is the model's own distribution with Bonsai's
sharpening removed ([[feedback-subtract-dont-port-for-new-model]]).

## Controls

`feed identical` 12/12 · `system identical` 12/12 · `task identical` 12/12 — a pure decoder arm.

## The result

| row | t=0.5 | t=1.0 | paired discordant | p |
|---|---|---|---|---|
| games that RUN | 12/12 | 12/12 | — | — |
| RUNAWAY | 2 | 1 | 2 / 1 | **1.00** |
| `ends_clean` | 10/12 | 12/12 | 0 / 2 | 0.50 |
| openers leaking | 1/12 | 3/12 | 0 / 2 | 0.50 |
| words, median | 113 | 159 | — | — |
| fed items named, median | 2.0 | 2.0 | — | — |

**No row moves.** The runaway row is p=1.00 — as flat as a row can read. The leak went the *wrong*
way, which is the cost the arm was written to watch for (a flatter distribution confabulates more),
and at 1 → 3 on n=12 it is not evidence of that either.

**Temperature is not the lever.** With the sampler and the temperature both measured, the decoder is
off the table: `GenerationOptions` exposes `sampling`, `temperature` and `maximumResponseTokens`, and
**Apple offers no repetition penalty at all**. Two of the three dials are now measured and the third
is a truncation, not a fix. That is a breakpoint-map entry: **on this platform the usual
anti-repetition lever does not exist, and the two that do exist do not substitute for it.**

## …and t=1.0's one long opener is not the same failure

`Richmond Hill (Ontario)` — 1,666 w, repeat ×27, and **`ends_clean = True`**. It reaches an ending
(*"I headed home. The weather was terrible… I couldn't believe my luck."*). The RUNAWAY row counts
it because the row is a length-and-repeat threshold, and here the threshold over-counts: this one
finished. Worth stating rather than quietly correcting — **the row is a shortlist to read, not a
count to quote** (the S107 discipline for `MISATTRIBUTION`).
