# S113 — four levers at the model, and the one that was pointing the wrong way was ours

**The question:** *can the Apple model be made to write something that serves the game?* Not *is it
better than Bonsai*. Five paired passes, **fresh anchors per comparison, paired within it**, n=12
each — **72 draws over 6 passes, 70 distinct places.**

**The method claim, stated precisely.** Every pass draws its own list and discards it, which is what
[[feedback-fresh-anchors-each-pass]] requires — *no pass ever replays a stored list*. It does **not**
guarantee disjoint sets, and it did not deliver them: independent draws collided twice (`Elsinore` in
runs 1 and 3, `São Paulo/Southeast` in runs 2 and 6). **Independent draws, not disjoint sets**, is the
guarantee — and the distinction is the whole point, because what fits a sample is the *reuse of a
fixed list*, not a chance repeat between two independent draws.

**Answer, honestly stated: on termination, largely yes and it already does. On repetition, no lever
found at the model — and the strongest remaining suspect is the harness.**

---

## Step zero, and the instrument that was missing from it

561 tests, 0 failures. Then the kickoff's first instruction — *verify the inputs by diffing the
prompts directly (`compare_arms.py` reports it)* — turned out to be false. **It did not report it.**
The only control row was `identical to baseline` on the **output text**, which works solely because
greedy is deterministic; run 1 was about to turn sampling on and kill it.

So a pass would have run with **no input-drift check at all** — the hole that cost S112 three reads.
Added and validated on S112's known arms in both directions:

| row | what it is | must read |
|---|---|---|
| **`feed identical`** | the frozen fetch | **n/n on every arm, always** |
| `system identical` | a prompt-rail arm's variable | |
| `task identical` | an **angle** arm's variable | |
| `angles used` | did a rotation actually rotate | |

It re-found S112's drift retroactively: `baseline-bonsai-cap-400` reads **1/20** on the feed —
`- 22°C now` against `- 23°C now`. That arm was never input-matched, which S112 concluded the long
way round.

**`feed`/`task` was not the first split.** The first version put the whole user message on one row,
and run 3 read **0/12** — because `OpenerAngle` varies the **task line, which lives in the user
message**. The fetch was byte-perfect on all twelve. **A control row that cannot tell an arm's own
variable from a drifting input cries wolf, and the next reader learns to ignore it.**

## The greedy baseline replicates on unseen places

| row | S112 (n=20) | run 1 (n=12, fresh) |
|---|---|---|
| openers repeating a line 3×+ | 5/20 = **25%** | 3/12 = **25%** |
| `ends_clean` | 15/20 = **75%** | 9/12 = **75%** |

The failure is real and is not a property of S112's anchor list.

## The four levers at the model

| run | lever | result |
|---|---|---|
| **1** | `.greedy` → `.random(top: 20, seed:)` | **loops flat 3/12 → 3/12** — the pre-registered headline row **failed** |
| **2** | temperature 0.5 → 1.0 | **p = 1.00.** Nothing |
| **3** | fixed angle → `ROTATION` (built S90, never run here) | RUNAWAY 0 → 1, leak 2/12 → 5/12 |
| **4** | one added sentence: *"After the third stop you went home."* | RUNAWAY 0 → 1, **`named` 3 → 2** |

**Run 1 is kept anyway, and only for what it actually did.** It did not fix repetition; it changed
the failure's **shape**. All three greedy loopers were runaways *cut at the cap*; not one sampled
opener was cut. Pooled across 5 batches:

| | greedy (n=32) | sampled (n=36) | Fisher |
|---|---|---|---|
| `ends_clean` | 75% | **94%** | **p = 0.038** |
| RUNAWAY | 25% | 8% | p = 0.098 |
| leak | 34% | 17% | p = 0.104 |

…at 39% less wall clock, and it makes the retry rails non-inert for the first time on this arm.
**`ends_clean` is the only row in the session that clears 0.05.**

**Two decoder dials is the whole surface.** `GenerationOptions` offers `sampling`, `temperature` and
`maximumResponseTokens` — **Apple exposes no repetition penalty at all.** A breakpoint-map entry: on
this platform the usual anti-repetition lever does not exist, and the two that do exist do not
substitute for it.

## What a runaway actually is — 12 of them, 5 batches, 2 decoders, one shape

The opener starts *well* and grounded, then the frame hardens, then its content collapses, then the
frame refills its own slot:

> *"After the Beer, I went to the hotel. I saw the hotel, and I thought that it was good. … **After
> the hotel, I went to the hotel.**"* — ×84
>
> *"I saw the shells. I saw the seaweed. I saw the rocks. I saw the sand."* — ×115

**It is list mode**, which v11's task line already names as the enemy (*"as one day going by rather
than a list of places"*), and the count does not bind it: the prompt says *three stops* and the
runaways name **8–16** fed items. Run 4 gave the sequence a terminal event — S70's mechanism, the
weakest wording available — and it bought nothing while costing grounding.

## …and then the thing none of the four levers touched

**`OpenerPickKey` ranks by `named`, and `named` is maximised by the failure.**

```kotlin
compareValuesBy(this, other, { it.clean }, { it.endsClean }, { it.named }, { -it.words })
```

Repetition is **not in the key**. And across 68 recorded openers a **RUNAWAY names a median of 8 fed
items against 2 for everything else** — enumerating the menu is precisely what it does.

So where a retry gave the picker a genuine choice, it kept the **more** repetitive attempt **11 times
to 3** (sign test p = 0.057):

| anchor | KEPT | over |
|---|---|---|
| **Cape Town** | 426 w, n13, **rep ×12** | 144 w, n2, rep ×1 |
| **Chipping Norton** | 732 w, n14, **rep ×12** | 340 w, n9, rep ×1 |
| **Virgin Gorda** | 1,502 w, n16, **rep ×52** | 395 w, n10, rep ×3 |

**Why it could not be seen before this session, twice over.** Under greedy every retry was
byte-identical, so the picker was never given a choice and was never exercised — *check a control is
EXERCISED before reading it* (S106). S111 and S112 both recorded the retries as inert and moved on;
they were. **Turning them on is what revealed that the thing they feed is pointed the wrong way.**

And the second turn of the screw: `endsClean` outranks `named`, and a *greedy* runaway always hit the
cap and read `endsClean = false` — so the key rejected runaways **for a reason that had nothing to do
with repetition.** Run 1 made runaways terminate cleanly, which removed the accidental guard.
**Fixing the truncation removed the only thing standing between the picker and the list.**

Built as `sampled-notloop` — a `notLooping` term directly above `named`, correcting one term rather
than re-ranking the key — with the comparator pinned in both directions on the recorded Cape Town
case. **Left OFF and pre-registered**, per [[feedback-no-change-on-one-finding]]: the finding is one
session old, p = 0.057, and the price is grounding on a model already measured thin.

## And then the arm built to test that finding could not be read — because of a fifth thing

Run 5 ran `sampled` against `sampled-notloop`: **same prompt, same decoder, same anchors, and the only
difference is which output the harness keeps.** `feed`, `system` and `task identical` all read 12/12.
`identical to baseline` read **0/12.**

Two arms fed byte-identical prompts agreed on nothing.

```kotlin
val seedBase = Random.nextInt(0, 900_000)   // the opener
```

**0 of 12 anchors got the same seed in both arms.** The S113 kickoff states the opposite — *"both arms
of a pass get the same anchors **and the same seeds**, which is as matched as this can be"* — and that
claim was load-bearing for every sampled pass in the session.

**Pairing removed place variance, the largest noise term, and left sampling variance untouched.** Runs
2–5 are each **two independent draws**, carrying the full ~20pp noise floor the paired design was
supposed to buy off. Which is precisely how they read in hindsight: three arms, three controls that
drew **zero** runaways, three arms that drew one or two, against a base rate of 8% at n=12. **None of
the three "the arm made it worse" readings is attributable to its arm**, and none is reported as if it
were. Run 1 survives — greedy ignores the seed, so its baseline was deterministic.

**It is the S112 lesson one turn on.** A place-matched replay is not input-matched; a *prompt*-matched
replay is not *seed*-matched. Both times the control row is what said to look.

**Fixed and proven.** `ArmRails.deterministicSeed` — FNV-1a over the anchor label, chosen over
`String.hashCode()` because the built-in hash is not specified to agree across Native and the JVM.
Off by default, so the **Bonsai baseline keeps the seeds every prior number was measured under.**

Run 6, `seeded` vs `seeded-notloop`: **`identical to baseline` 12/12** — the first sampled control arm
in this branch's history to come back byte-exact.

And the `notloop` term **never fired**: worst repeat across the batch was 3, and no game gave the
picker a loop-vs-non-loop choice. It is **unexercised, not ineffective** — a null result needs a
denominator (S106). The conjunction it needs held on 21% of games across runs 1–4, so **n≈12 will
often show it zero times**; measuring it needs a batch selected for the condition.

## Where the session leaves the branch's question

**Under sampling this model already writes a playable opener most of the time** — run 3's control arm
came back 12/12 `ends_clean`, max 195 words, **zero runaways**. Pooled: 94% clean, 8% runaway.

**What is untouched and honest to say so:**

- **Thinness** — the kickoff's failure #3, `named` median 2–3 of 18 fed. **No arm this session
  addressed it**, and run 4 moved it the wrong way. The same model both over-enumerates (runaways,
  n8–16) and under-names (median 2); those are the same axis at opposite ends.
- **The leak** — 17% pooled under sampling, and nothing was aimed at it by design.
- **No iPhone cost figure.** Simulator on an M3, all of it.
