# S121 · Instrument A — the place-matched opener pass, n=30, three arms

**`tools/run_ios_arm.sh pass 30 … baseline sampled sampled-rotate-no-short-note`**
30 anchors, one fresh draw, replayed across all three arms. **90 openers, 0 failures.**

> **NO DECISION IS RECORDED HERE.** The deciding row is the human read across four axes over openers
> **and clues**, and the clues come from instrument B, which is still running. These are the
> mechanical rows only. ([[feedback-good-clue-not-no-defects]] — absence of defects is not value.)

Raw: [`compare_arms.txt`](compare_arms.txt) · [`read_quality.txt`](read_quality.txt) ·
[`retry_rescue.txt`](retry_rescue.txt) · the draw: [`ab-anchors.json`](ab-anchors.json)

## The controls held — read these before any other row

| control | result |
|---|---|
| `feed identical` (the frozen fetch: menu, weather, near-pins) | **30/30 on both arms** |
| `system` / `task identical` — `sampled` (same prompt as baseline by design) | 30/30 |
| `system` / `task identical` — composite (different opener rail by design) | 0/30 ✔ expected |
| `angles used` | 1 · 1 · **5** — `ROTATE` genuinely fired, not inert (S119) |
| `identical to baseline` | 0/30 on both — sampling changed every output |

## The rows

| row | `baseline` (greedy) | `sampled` | composite |
|---|---|---|---|
| games that RUN | 30/30 | 30/30 | 30/30 |
| **openers leaking** | **16/30** | **8/30** | 11/30 |
| `ends_clean` | 26/30 | 28/30 | 28/30 |
| words, median | 130.5 | 156.0 | 131.5 |
| **words, max** | **2020** | 1101 | 1362 |
| openers over 600 words | 4 | 3 | 2 |
| **worst sentence repeat** | 52 | **202** | **14** |
| **RUNAWAY** (>600w AND rep 3x+) | 4 | 3 | **2** |
| **frame 3x+** (repeated phrase in one opener) | 13/30 | 11/30 | **3/30** |
| worst frame in the batch | 132 | **201** | **88** |
| **named a pin >5 km away** | 14/30 | 13/30 | **8/30** |
| openers >50% off-anchor | 6/30 | 9/30 | **4/30** |
| **5-grams shared by 3+ games** | **60** | 31 | **17** |
| fed items named, median | 3.0 | **2.0** | 3.0 |
| COST · pins named, total | 39 | 40 | **26** |
| COST · menu items named, total | 128 | **69** | 98 |
| seconds, ALL attempts | 388 | 323 | **270** |

## The retry rails — the paired version of the corpus row

| | retries fired | **INERT** | 1st-attempt leaks | rescued |
|---|---|---|---|---|
| `baseline` | 16/30 | **16/16 (100%)** | 16 | **0** |
| `sampled` | 14/30 | 0/14 | 13 | 5 |
| composite | 17/30 | 0/17 | 16 | 5 |

**Every one of baseline's 16 retries returned byte-identical text**, including Budapest re-deriving
the same **2,020-word** runaway and Tallinn the same **1,479-word** one. This reproduces, on a
place-matched draw, what the corpus roll-up found at n=226 ([`retry-rescue.md`](../retry-rescue.md)).

## What is NOT settled by these rows

- **`sampled` alone is not uniformly better than greedy.** Its worst sentence repeat is **202
  against baseline's 52**, its grounding median drops **3 → 2**, menu naming nearly halves
  (128 → 69), and it is the worst arm on `>50% off-anchor` (9/30). *A rate and a set are different
  findings* (S112) and *a counter that measures defects cannot see a broken game* (S117).
- **The composite has not been shown to be the sum of its parts.** It wins most mechanical rows, but
  an interaction is exactly what a composite hides, and it names **fewer** things overall
  (pins 26 vs 39, ANY pin 17/30 vs 21/30) — which may be a grounding loss dressed as a monotony win.
  [[feedback-list-vs-story-5050]]: a falling `named` count is not automatically a gain either way.
- **`i felt a sense of` did not move.** 6/30 baseline, **9/30 on BOTH sampled arms** — and S121's
  backend diff found it at 25.1% under full v11 rails and 25.0% with the prompt stripped to
  `MINIMAL`. **Prompt, decoder and composite have now all failed to touch it**
  ([`backend-tics.md`](../backend-tics.md)).
- **The human read has not happened.** Every row above is a defect counter, and S117 scored four
  broken games green on every counter we own.
