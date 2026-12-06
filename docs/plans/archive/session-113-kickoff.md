# S113 kickoff — ONE-SHOT TUNING: make Apple's model serve the game. Paste this to start.

> **S112** measured the Apple arm's failure modes with the inputs finally held still. Read:
> [`session-112`](../../dev-logs/sessions/session-112-the-loop-and-the-two-drifting-inputs.md) ·
> [`apple-rails-subtracted`](../../test-results/session-112/apple-rails-subtracted.md).

**The question: can this model be made to write something that serves the game?** Not *is it better
than Bonsai* — that comparison is answered enough to be unhelpful now. If the answer is no after this
session, the branch has its verdict and the platform-model route closes with evidence.

---

## THE THREE RULES OF THIS SESSION (user, S112-close)

### 1. USE THE LESSONS. DO NOT COPY THE RAILS.

> *"make sure that we don't just blindly apply the bonsai rails to the prompts for the apple model —
> it's the lessons learned we use not copy pasting"*

S112 proved this is not a caution but a measurement. The 400-token cap looked like plain harness
alignment and **cut 3 of 20 openers off mid-sentence**; the rails as a whole leave the leak rate
untouched. Every prompt change here must name **which measured Apple failure it addresses**, and a
rail whose Bonsai justification does not apply to a failure this model actually has does not go in.

**The test before writing any prompt line:** *what did we measure that this fixes?* If the answer is
"it helped Bonsai", stop.

**The lessons that DO transfer, as mechanisms rather than text:**

| lesson | mechanism | applies here because |
|---|---|---|
| S70 — purpose-framing terminates | the model emits EOS once *"done"* has a shape | **it has a termination failure**, just a different one (loops, not florid drift) |
| [[project-rotate-gated-cells]] — a constant directive becomes a constant tic | rotate the slot | the loop text is a **template**, and *"three stops, two or three sentences each"* is where it comes from |
| [[feedback-prompts-instruct-not-explain]] | drop the reasoning, keep the directive | untested on this model |
| [[feedback-levers-are-partial]] | prefer the weakest wording that moves the mechanism | always |

**The lessons that do NOT transfer:** the leak rails (four measurements say the prompt does not
control the leak), the anti-florid framing as a *length* instruction, and any enumerated ban.

### 2. SMALL TARGETED CHANGES, FAST RUNS

> *"small targeted changes fast runs to check"*

**One variable per pass. n=12 to steer, n≈30 to conclude.** A fast pass reads **direction only** — it
says *keep going* or *stop*, never *adopted*. Do not batch three prompt edits into one arm and then
argue about which did it.

Fast passes are a *sequence*, and a sequence of checks is iteration — which is safe here **only
because rule 3 draws new places every time.** You cannot fit what you have never seen twice.

### 3. FRESH ANCHORS PER COMPARISON, PAIRED WITHIN IT

> *"make sure we are using random selection of locations / data each time — don't repeat runs on the
> same ones (same as when we do ladder batches on the bonsai)"* … **→ fresh anchors per comparison,
> paired within it.**

```sh
tools/run_ios_arm.sh pass 12 docs/test-results/session-113/<name> <armA> <armB>
```

**`pass` is the unit of work, not the run.** It draws its own anchor list, replays every arm over that
one list, stores the list and the frozen fetch beside the records, and **never uses that list again.**

The two halves are separable and both matter:

- **Fresh per comparison** is what stops the sample being fitted. Re-using anchors across tuning
  passes is the thing [[feedback-fresh-anchors-each-pass]] forbids, and S112's place-matched method
  was a standing invitation to it.
- **Paired within** is what removes **place variance, the largest noise term by a distance** — Legian
  and Awashima differ from each other far more than any prompt rail differs from another. Throwing
  pairing away as well would cost resolution the arm has no other way to buy.

**What pairing does NOT remove once the decoder samples.** With `.random(top:20)` one seed is one draw
from a distribution, so pairing kills place variance but not sampling variance. Both arms of a pass get
the same anchors *and* the same seeds, which is as matched as this can be — and it is still one draw.

**Sizing, stated in advance** (binomial on the 25% loop row, gap in sd of the difference):

| | 25%→5% | 25%→10% | 25%→15% |
|---|---|---|---|
| **n=12** | 1.4 sd | 1.0 sd | 0.6 sd |
| **n=20** | 1.8 sd | 1.3 sd | 0.8 sd |
| **n=30** | 2.3 sd | 1.6 sd | 1.0 sd |

So **n=12 is a go/no-go on a near-total effect only** — which the sampler run should be, since if
greedy is the cause the loops go to ~0 and 0/12 against an expected 3 is unambiguous. **Anything
claimed or adopted needs n≈30.** A prompt arm moving the loop row 3/12 → 1/12 has measured nothing;
do not report it as if it had.

---

## 0. STEP ZERO

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest \
          :shared:testAndroidHostTest :shared:iosSimulatorArm64Test
```

**Expect 561 tests, 0 failures — 21 `androidApp`, 540 shared JVM, 529 of them on Native.**

Then read one batch you did not produce:
`python3 tools/compare_arms.py docs/test-results/session-112/arm-*`.

## 1. The three measured failures, in the order they cost the game

| # | failure | measured (n=20, paired) | diagnosis |
|---|---|---|---|
| **1** | **DEGENERATE LOOPS** | **5/20 openers, 1,527–2,094 words, one sentence ×145** | **argmax has no exit from a repetition attractor** — a decoder problem wearing a prompt problem's clothes |
| **2** | **THE LEAK** | **5–6/20, and 9 of 10 leaking anchors change side between arms** | a property of **(model × feed)**; four measurements say the prompt does not control it |
| **3** | **THINNESS** | named median 2–3 of 18 fed; S111 median 103 words vs Bonsai's 213 | untested — every prior length number was taken under a cap that truncated the tail |

## 2. RUN 1 IS NOT A PROMPT — MATCH THE SAMPLER

`BonsaiNarrator` runs `temp 0.5, top_k 20, top_p 0.9`; the Apple arm runs `.greedy`, and S111's
stated reason — *"`GenerationOptions` has no seed"* — **is factually wrong.**

```swift
GenerationOptions(sampling: .random(top: 20, seed: UInt64(seed)),
                  temperature: 0.5,
                  maximumResponseTokens: cap)
```

Highest value available, and it costs nothing that matters: it is **the** known fix for repetition
loops (25% of games), it **matches the arms** on the axis larger than any prompt rail, it **honours
the `seed` the interface already passes** so the retry rails stop being inert, and with a fixed seed
each generation is still reproducible.

Built and recorded: `ArmRails.sampled`, so every record says which decoder produced it. Arms
`sampled`, `sampled-no-retries`, `sampled-ban-plain`, `sampled-no-short-note`, `sampled-no-scoping`,
`sampled-minimal` all resolve. **Retries come back ON under sampling** — a varying seed makes attempt
*N+1* a genuinely different generation for the first time on this arm, so leaving them off would keep
the rails inert for a reason that no longer holds.

### …and a two-game smoke test already says sampling is NOT sufficient

Run at the S112 close, `n=2`, so **it is not a rate** — but it is a existence proof and it changes what
this run may pre-register:

```
Newcastle (NSW)   1,726w   worst sentence repeat = 52
   "...I then took a taxi to the suspension espresso, where I saw the coffee. I then took a taxi to
    Glee Coffee Roasters, where I saw the coffee. I then took a taxi to the suspension espresso..."
Churchill           143w   worst sentence repeat = 1
```

**A 52× loop survived `.random(top: 20)` at temperature 0.5.** Top-k does not help when the
distribution is peaked enough that the attractor still dominates the sampled twenty — and **Apple
exposes no repetition penalty at all**, which is a breakpoint-map entry in its own right: the
platform API gives you `sampling` and `temperature` and nothing else.

**So pre-register a DIRECTION, not an elimination:** loops **fall from 5/20**, `ends_clean` rises,
leak **unchanged**. If loops merely halve, sampling is necessary and not sufficient and the ladder
below is the session.

### The ladder, in order, one pass each

1. **`sampled`** — matched to Bonsai's `top_k 20`. Run alone; it moves every other arm's baseline, so
   run it as `pass 12 <dir> baseline sampled` and re-measure greedy on the same fresh anchors rather
   than comparing against S112's.
2. **Temperature.** The only other dial the API offers. 0.5 is Bonsai's, and Bonsai does not have this
   failure — so it is not a value to inherit, it is a value to measure ([[feedback-subtract-dont-port-for-new-model]]).
3. **The prompt template.** If the decoder cannot break the loop, the loop's *seed* is the remaining
   target — and the loop text is plainly a template (*"I then took a taxi to X, where I saw the Y"*).
   That is [[project-rotate-gated-cells]] exactly: a constant directive becomes a constant tic, and
   *"three stops, two or three sentences each"* is the constant. `OpenerAngle.ROTATION` is built and
   has never run on this arm.

**Run it alone** — it moves every other arm's baseline.

## 3. Then, one at a time, only what the diagnosis asks for

Re-baseline first — every S112 number was taken under greedy.

- **`ban-plain`, `no-short-note`, `no-scoping`** are built, tested and pre-registered but **never
  run**. One command each. Their S112 baseline no longer applies.
- **A length rail that is a rail, not a truncation** — S70's mechanism (purpose-framing), only if
  sampling has not already cleared the loops.
- **Rotate the opener angle.** `OpenerAngle.ROTATION` exists and has **never run on this arm**; the
  loop is a template, and rotation is the built answer to a template.
- **Nothing aimed at the leak.** Four measurements say it will not work
  ([[feedback-no-change-on-one-finding]] in reverse — do not act *against* four findings either).

## 4. PRE-REGISTER THE READ

| row | S112 baseline (n=20, paired, greedy) | note |
|---|---|---|
| games that RUN | 20/20 | must not fall |
| **openers repeating a line 3×+** | **5/20 = 25%** | **the session's headline row** |
| `ends_clean` | 15/20 | |
| openers leaking | 5/20 | expected flat; a fall needs the per-anchor set, not the count |
| words, median | 188 | |
| fed items named, median | 3.0 | do not lose this to a shorter prompt |
| generations / seconds | 26 / 308 s | `retries = false` is free — 20 / 249 s |

**One thing changes once the decoder samples.** `identical to baseline` stops being an input-drift
check: two arms will differ wherever the prompt differs even with the fetch frozen, so verify the
inputs by **diffing the prompts directly** (`compare_arms.py` reports it) rather than by expecting
byte-identity. Per-anchor flips stay readable, because a pass is still paired.

## 5. What NOT to do

- **Do not re-use an anchor list across passes.** Each `pass` draws its own and discards it.
- **Do not un-pair a comparison.** Both arms replay the same fresh draw, or place variance eats it.
- **Do not batch prompt edits.** One variable per pass.
- **Do not report an n=12 result as adopted.** It steers; n≈30 concludes.
- **Do not add a leak rail.** Four measurements say it will not work.
- **Do not change the Bonsai arm.** It is the baseline.
- **Do not claim a cost number.** Simulator on an M3.
- **Do not port the map, chat thread or guess surface to iOS.**
- **Do not re-litigate the window** — [`the-window-was-never-the-feed`](../../test-results/session-112/the-window-was-never-the-feed.md).

## 6. Carried — do NOT start here

1. **No iPhone cost figure**, and none is obtainable from the simulator.
2. **No clue-side rows on this arm since S111** — recitation, welds, both image channels. They need a
   **ladder** batch, and one should be run on whatever configuration wins, once.
3. **The rest of the backlog is in [`carried.md`](../../notes/carried.md)** — Bonsai arm and clue side,
   untouched by this branch.
4. **The Android platform arm is blocked on hardware** (S110).
5. **The main line is RESERVED** — the run store + backfill ([`session-roadmap`](../session-roadmap.md)).
