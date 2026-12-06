# S113 — the pre-registered read, written before run 1 returned

**The session's question:** can the Apple model be made to write something that serves the game?
Not *is it better than Bonsai*. If the answer is no after this session, the platform-model route
closes with evidence.

## The method, and what it buys

`tools/run_ios_arm.sh pass <n> <dir> <armA> <armB>` — **a pass is the unit of work, not a run.** It
draws its own anchor list, replays every arm over that one list, stores the list and the frozen fetch
beside the records, and never uses that list again.

- **Fresh per comparison** stops the sample being fitted ([[feedback-fresh-anchors-each-pass]]).
- **Paired within** removes place variance, the largest noise term by a distance.
- **It does not remove sampling variance.** Under `.random(top: 20)` one seed is one draw. Both arms
  get the same anchors *and* the same seeds, which is as matched as this can be — and still one draw.

**Sizing, stated in advance** (binomial on the 25% loop row, in sd of the difference):

| | 25%→5% | 25%→10% | 25%→15% |
|---|---|---|---|
| **n=12** | 1.4 sd | 1.0 sd | 0.6 sd |
| **n=30** | 2.3 sd | 1.6 sd | 1.0 sd |

**n=12 steers, n≈30 concludes.** An arm moving the loop row 3/12 → 1/12 has measured nothing.

## The control check changed shape, so the instrument did too

S112's control row was `identical to baseline` on the **output text**, which worked only because
greedy is deterministic. **Once the decoder samples that row is dead as a drift check** — two arms
differ wherever the prompt differs *and* wherever the sample landed, and the row cannot say which.

The kickoff said `compare_arms.py` reports a prompt diff. **It did not.** So a pass would have run
with no input-drift check at all — the exact hole that cost S112 three reads. Added, split on the
axis an arm is allowed to vary:

| row | what it is | must read |
|---|---|---|
| **`user msg identical`** | the **frozen fetch** — menu, weather, near-pins | **n/n on every arm, always** |
| **`system identical`** | **the arm** | n/n for a decoder arm, 0/n for a prompt arm |

**Validated on known answers, both directions** (S102/S103), against S112's batches:
`no-retries` → 20/20 · 20/20 (same rail, frozen fetch) · `minimal` → 20/20 user, **0/20** system
(prompt arm). And it independently re-detected S112's drift: `baseline-bonsai-cap-400` reads
**1/20** on the user message — `- 22°C now` against `- 23°C now`. That arm was never input-matched,
which is what S112 concluded the long way round.

## Run 1 — the sampler. `pass 12 run1-sampler baseline sampled`

`.random(top: 20, seed:)` against `.greedy`. It is the largest single difference between the arms,
it honours the seed the interface already passes, and it is the known fix for a repetition loop.

**Baseline is re-measured on the same fresh anchors** — every S112 number was taken under greedy on
a different draw, so the S112 column is context, not a control.

### The prediction is a DIRECTION, not an elimination

A two-game smoke test at the S112 close found a **52× loop surviving `.random(top: 20)` at
temperature 0.5** (Newcastle NSW, 1,726 w). n=2 is not a rate, but it is an existence proof, and it
says top-k alone may not clear this. **Apple exposes no repetition penalty at all** —
`GenerationOptions` offers `sampling`, `temperature`, `maximumResponseTokens`, and nothing else.
That is a breakpoint-map entry in its own right.

| row | S112 (n=20, greedy, different draw) | predicted, sampled |
|---|---|---|
| games that RUN | 20/20 | **must not fall** |
| **openers repeating a line 3×+** | **5/20 = 25%** | **falls** — the headline row |
| `ends_clean` | 15/20 | rises |
| openers leaking | 5/20 | **flat** — (model × feed), four measurements |
| words, median | 188 | no prediction |
| fed items named, median | 3.0 | **must not fall** |

**Read as go/no-go on a near-total effect only.** If greedy is the cause, loops go to ~0 and 0/12
against an expected 3 is unambiguous. **If loops merely halve, sampling is necessary and not
sufficient, and the ladder below is the session.**

## The ladder, one variable per pass, in order

1. **`sampled`** — run 1. It moves every other arm's baseline, so it runs alone.
2. **Temperature** — the only other dial the API offers. 0.5 is Bonsai's, and Bonsai does not have
   this failure, so it is a value to **measure**, not to inherit
   ([[feedback-subtract-dont-port-for-new-model]]).
3. **The prompt template** — the loop text is plainly a template (*"I then took a taxi to X, where I
   saw the Y"*), and *"three stops, two or three sentences each"* is the constant that seeds it.
   That is [[project-rotate-gated-cells]] exactly. `OpenerAngle.ROTATION` is built and has **never
   run on this arm**.

Then, and only re-baselined: `ban-plain`, `no-short-note`, `no-scoping` — built, tested,
pre-registered, never run, and their S112 baseline no longer applies.

**Nothing aimed at the leak.** Four measurements say the prompt does not control it.
