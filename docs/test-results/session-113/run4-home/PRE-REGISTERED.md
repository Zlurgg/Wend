# S113 run 4 — pre-registered BEFORE the batch returned

`pass 12 … sampled sampled-home` · both arms sampled at t=0.5 · the only difference is **one added
sentence** in the opener task: *"After the third stop you went home."*

## What it is built from — 12 runaways, 5 batches, 2 decoders, one shape

| | |
|---|---|
| `After the Beer, I went to the hotel… After the hotel, I went to the hotel` | ×84 |
| `I saw the shells. I saw the seaweed. I saw the rocks. I saw the sand.` | ×115 |
| `I went to the beach. I got a drink. It was really nice.` | ×145 |
| `I also went to the Palace Electric Cinemas, where I saw a lot of movies.` | ×9 |

**A fixed sentence frame applied to successive menu items, still running after the menu is
exhausted.** It is list mode — which v11's own task line already names as the enemy (*"as one day
going by rather than a list of places"*) — and neither decoder dial gets the model out of it.

**Why a terminal event and not a firmer count.** v11 says *"three stops"* and the runaways name 8–16
fed items, so the count is not binding. v11 gives a quantity and a closing *manner* (*"close on
something you saw"*) but **no state that means the day is over**, and S70's mechanism is that the
model emits EOS once *"done"* has a shape. The conceit already supplies one and the prompt never
spends it: Pip *"comes home and jots down the day"*.

## ⚠ WHAT THIS PASS CANNOT ANSWER, STATED FIRST

**The sampled arm's runaway rate is already 3/36 = 8%** across runs 1–3 (per batch: 1/12, 2/12,
0/12). At n=12 the control is expected to draw **about one**. *You cannot measure a fall from one.*

A pre-registered check nobody can compute is not a check (S98/S101), so this is stated in advance
rather than discovered in the read: **n=12 has no power on the binary RUNAWAY row against an 8%
baseline.** Run 1 could pre-register a go/no-go only because greedy's baseline was 25%.

**So this pass reads:**

| row | why it is readable |
|---|---|
| **`words, max`** | continuous — no binary power problem; the runaway's signature is 1,500–2,000 w |
| **`worst sentence repeat`** | continuous — 8–145 on a runaway, 1–4 otherwise |
| **`ends_clean`, `fed items named`, leak** | **the COST check** — an added sentence must not pay for termination with grounding |

**Nothing here can be adopted on n=12.** A direction plus the pooled rate is what this buys; n≈30 on
whatever survives is the concluding run, and it is not this one.

## The prediction

- **`words, max` and `worst sentence repeat` fall** on the `home` arm.
- **`ends_clean` stays 12/12** — the added sentence is a terminator, so it must not cut anything.
- **`fed items named` does not fall.** This is the row [[project-directives-do-double-duty]] warns
  about: the sentence sits between *"let one thing you felt of the weather in"* and *"Close on
  something you saw"*, and a model told the day ends may spend fewer stops.
- **The leak is flat.** Nothing here is aimed at it, and four measurements say the prompt does not
  control it.
- **`feed identical` 12/12, `system identical` 12/12, `task identical` 0/12** — an angle arm.
