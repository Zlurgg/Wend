# S113 run 1 — the sampler. **The pre-registered prediction failed on its headline row.**

`tools/run_ios_arm.sh pass 12 … baseline sampled` · fresh anchors, paired within · n=12
`.greedy` against `.random(top: 20, seed:)` at temperature 0.5, every other input frozen.

## Read the control rows first

| row | reads | means |
|---|---|---|
| **`user msg identical`** | **12/12** | the frozen fetch held — menu, weather, near-pins identical on every anchor |
| **`system identical`** | **12/12** | a decoder-only arm; the prompt did not move |
| `identical to baseline` | 0/12 | expected, and no longer a drift check — sampling changes text by design |

The comparison is clean. **This is the check the kickoff said `compare_arms.py` already reported and
it did not** — see [`pre-registered-read`](../pre-registered-read.md).

## The greedy baseline replicates on 12 places it has never seen

| row | S112 (n=20, its own draw) | run 1 (n=12, fresh) |
|---|---|---|
| openers repeating a line 3×+ | 5/20 = **25%** | 3/12 = **25%** |
| `ends_clean` | 15/20 = **75%** | 9/12 = **75%** |
| words, median | 188 | 186.5 |

**The 25% loop rate is not a property of S112's anchor list.** That is worth as much as anything
below: the failure this session exists to fix is real and reproducible on unseen data.

## The result

| row | greedy | sampled | pre-registered | verdict |
|---|---|---|---|---|
| games that RUN | 12/12 | 12/12 | must not fall | **held** |
| **openers repeating a line 3×+** | **3/12** | **3/12** | **falls** | **✗ FAILED** |
| `ends_clean` | 9/12 | **12/12** | rises | rose |
| openers leaking | 6/12 | 3/12 | flat | fell, n.s. |
| **RUNAWAY** (>600 w AND rep 3×+) | **3** | **1** | — | fell, n.s. |
| words, median | 186.5 | 154.5 | — | — |
| fed items named, median | 2.0 | 3.5 | must not fall | **see below** |
| seconds, all attempts | 196 | **120** | — | −39% |

**Nothing here is statistically conclusive at n=12, and the pre-registration said so in advance.**
The run was a go/no-go on a *near-total* effect — if greedy were the cause, loops go to ~0. Paired
sign tests on the discordant pairs:

| row | discordant | p |
|---|---|---|
| `ends_clean` | 3 → 0 | 0.25 |
| leak | 5 → 2 | 0.45 |
| RUNAWAY | 3 → 1 | 0.63 |
| fed items named | 4 up / 6 down | 0.75 |

**`fed items named` did not improve.** The median moved 2.0 → 3.5 and the **paired** comparison is 4
up, 6 down. A median across a moving distribution is not a paired read, and on this row the two
disagree — take the paired one.

## What DID change is the SHAPE of the failure, and that needs no statistics

**Every greedy looper was a runaway cut off at the cap. Not one sampled opener was cut at all.**

| anchor | greedy | sampled |
|---|---|---|
| Törökbálint | **1,845 w ×21**, cut | 98 w ×1 |
| Canberra/Civic | **1,010 w ×9**, cut | 395 w ×3, finished |
| Adelaide | **1,031 w ×8**, cut | 182 w ×2 |
| Budakeszi | 214 w ×1 | **1,996 w ×13**, finished |
| Bandung/North | 147 w ×1 | 104 w ×3, finished |

`ends_clean` was 9/12 because **exactly the three runaways were the three cuts**; sampled is 12/12
with an empty cut list. Under greedy the loop runs to the context wall and the opener arrives
truncated and unplayable. Under sampling the model gets out, and mostly gets out early.

### …which is why the headline row is the wrong row, and it has been split

`repeat ≥3` counts *"I felt like I was in a different time"* ×3 inside a 104-word opener and *"I
spent a few hours walking around and then headed back to the bus stop"* ×13 across 1,996 words as
the same event. **They are different failures with different fixes** — one is a tic, the other is a
game that cannot be played. *A threshold separating a corpus by each item's worst case does not
separate every case* (S96b). `compare_arms.py` now reports **RUNAWAY (>600 w AND rep 3×+)** beside it.

## And the loop SET is uncontrolled, exactly like the leak

Greedy loops on {Törökbálint, Canberra, Adelaide}; sampled loops on {Budakeszi, Bandung, Canberra}.
**One anchor in common; two change side each way.** Budakeszi is the sharpest case — 214 w ×1 under
greedy, 1,996 w ×13 under sampling. Sampling does not remove the repetition attractor, it **moves
which places fall into it**.

That is S112's finding shape a second time: **a rate and a set are different findings.** Four
measurements now say the leak is (model × feed); this says the loop is too.

## Verdict

**Sampling is NECESSARY AND NOT SUFFICIENT** — the fallback the kickoff pre-registered.

It is adopted as the floor for every arm below it, on three grounds that do not need n≈30: it costs
**39% less wall clock**, it **ends every opener cleanly** where greedy truncated a quarter of them,
and it makes the retry rails non-inert for the first time on this arm. It is **not** a fix for
repetition, and no claim is made that it moved the leak.

**Next: temperature.** 0.5 is Bonsai's borrowed constant, and temperature below 1.0 *sharpens* the
distribution — which is the wrong direction for an attractor that the sampled twenty could not
escape. Run 2 removes the sharpening rather than adding a rail.
