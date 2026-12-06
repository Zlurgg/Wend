# S113 — one-shot tuning on the Apple arm. Six passes, 72 draws, 70 distinct places.

**Read [`pre-registered-read.md`](pre-registered-read.md) first**, then the runs in order. Each `pass`
drew its own anchors and never replayed that list ([[feedback-fresh-anchors-each-pass]]). **That is
independent draws, not disjoint sets** — two places came up in two passes by chance (`Elsinore` runs
1/3, `São Paulo/Southeast` runs 2/6). What fits a sample is reusing a fixed list, which no pass did.

| run | arm vs control | what it answered |
|---|---|---|
| [1](run1-sampler/) | `baseline` vs **`sampled`** | **the pre-registered headline row FAILED** — loops flat 3/12 → 3/12. But the failure's *shape* changed: 0 openers cut where greedy cut all 3 loopers. Kept |
| [2](run2-temperature/) | `sampled` vs **`sampled-t10`** | temperature 0.5 → 1.0: **p = 1.00.** Nothing |
| [3](run3-rotation/) | `sampled` vs **`sampled-rotate`** | `OpenerAngle.ROTATION`, built S90, never run here: no signal in the good direction |
| [4](run4-home/) | `sampled` vs **`sampled-home`** | one added sentence giving the day a terminal event: nothing, and `named` 3 → 2 |
| [5](run5-notloop/) | `sampled` vs **`sampled-notloop`** | **could not be read** — and finding out why is the result: `identical to baseline` 0/12 on byte-identical prompts |
| [6](run6-seeded/) | `seeded` vs **`seeded-notloop`** | **`identical to baseline` 12/12** — the seed fix proven; the `notloop` term unexercised |

## The two findings

**[`the-picker-selects-the-list.md`](the-picker-selects-the-list.md)** — `OpenerPickKey` ranks by
`named`, a runaway names a median of 8 fed items against 2 for everything else, and where the picker
got a real choice it kept the more repetitive attempt **11 times to 3** (p = 0.057). Invisible before
this session because greedy made every retry byte-identical, so the picker was never exercised.

**[`run5-notloop/README.md`](run5-notloop/README.md)** — **`seedBase` is `Random.nextInt`, drawn per
run.** The kickoff's claim that both arms of a pass get the same seeds is false; 0 of 12 matched.
Every sampled-against-sampled pass here is two independent draws, which is why runs 3–5 all show a
zero-drawing control against a one-or-two-drawing arm. Fixed and proven in run 6.

## The one row that clears 0.05, pooled across all six passes

| | greedy (n=32) | sampled (n=36) | Fisher |
|---|---|---|---|
| `ends_clean` | 75% | **94%** | **0.038** |
| RUNAWAY | 25% | 8% | 0.098 |
| leak | 34% | 17% | 0.104 |

**Sampling is adopted; nothing else is.** Not for repetition — for termination, cost (−39% wall
clock) and for making the retry rails real.
