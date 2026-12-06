# S113 run 4 — a terminal event in the task. **No improvement, and the pass had no power to find one.**

`pass 12 … sampled sampled-home` · both arms sampled at t=0.5 · the only difference is one added
sentence: *"After the third stop you went home."*

**One anchor failed in BOTH arms** — Salalah, *"No usable itinerary"*, 5,840 / 5,876 prompt chars.
Identical failure on both sides, so it is a data property, not an arm's. n=11.

## Controls

`feed identical` 11/11 · `system identical` 11/11 · `task identical` **0/11** — an angle arm, exactly
as pre-registered.

## The result

| row | sampled | sampled-home | predicted |
|---|---|---|---|
| games that RUN | 11/12 | 11/12 | — |
| RUNAWAY | **0** | **1** | falls |
| words, max | 536 | **732** | falls |
| worst sentence repeat | 15 | 12 | falls |
| `ends_clean` | 11/11 | 11/11 | **stays** ✓ |
| fed items named, median | 3 | **2** | must not fall ✗ |
| openers leaking | 3/11 | 4/11 | flat ✓ |

**The prediction failed on both rows it could fail on, and the cost row moved the wrong way.**

**The pass had no power on RUNAWAY, and this was stated in advance.** The pre-registration said the
sampled baseline is ~8% so the control would draw about one, and *you cannot measure a fall from
one*. It drew **zero**. That is the pre-registered outcome, not a surprise — and it is why the
readable rows were named as `words, max` and `worst sentence repeat` before the batch ran.

`words, max` rose and `worst sentence repeat` fell. **No direction.**

**The cost row is the one real signal:** `fed items named` median 3 → 2, and Lanesborough went 308w
n8 → 109w n1. A model told the day ends spends fewer stops — [[project-directives-do-double-duty]],
which the pre-registration named as the row to watch. The sentence buys nothing and costs grounding.

## Verdict: the fourth lever is spent, and none of the four moved the failure

| run | lever | result |
|---|---|---|
| 1 | `.greedy` → `.random(top: 20, seed:)` | loops flat 3/12 → 3/12; **shape changed**, runaways stopped being cut |
| 2 | temperature 0.5 → 1.0 | **p=1.00**, nothing |
| 3 | fixed angle → rotation | RUNAWAY 0 → 1, leak 2/12 → 5/12 |
| 4 | a terminal event in the task | RUNAWAY 0 → 1, `named` 3 → 2 |

**Only the decoder change was worth keeping**, and only for termination — not for repetition.
