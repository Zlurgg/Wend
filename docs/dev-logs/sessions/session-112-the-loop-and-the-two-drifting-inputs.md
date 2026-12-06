# S112 — the loop, the cap that hid it, and the two inputs that were never matched

**The session the kickoff asked for was "subtract Bonsai's rails from the Apple arm and re-measure".
It got done, and three of its four premises turned out to be false before the first arm ran.**

Branch: `on-device-model-test`. **561 tests** (547 carried + 14 new), **529 on Kotlin/Native**, 0
failures. Everything below is the iOS arm; the Bonsai arm is untouched by construction.

Results: [`apple-rails-subtracted`](../../test-results/session-112/apple-rails-subtracted.md) ·
[`the-window-was-never-the-feed`](../../test-results/session-112/the-window-was-never-the-feed.md) ·
[`the-weather-was-never-matched`](../../test-results/session-112/the-weather-was-never-matched.md) ·
[`pre-registered-read`](../../test-results/session-112/pre-registered-read.md).

---

## 0. Step zero, and a correction to the count

`544 tests` expected, **547** measured (21 `androidApp` + 526 shared JVM, 515 of them on Native).
Clean tree at `679571d`, so nothing moved — the S111 close reused its own carried figure as the
whole-suite total. Recorded here rather than argued: **a test count is a measurement too.**

## 1. THE TWO UNRUNNABLE GAMES WERE A RUNAWAY, NOT AN OVERSIZED FEED

The kickoff's first action item was to cut `MAX_LISTING_CANDIDATES` because *"the tuned feed does not
fit at the top tail"*. It fits with room to spare.

`tools/fm-probe/window.swift` — FoundationModels runs on the Mac, so the ceiling is measurable in
seconds — bisects to **~17,100 chars of natural prompt**, and `maximumResponseTokens` does not move it
(identical ceiling and identical outputs at nil and 400): **Apple's context check is on the prompt
alone.** The largest S111 prompt that *played* was 8,416 chars. Two-times headroom in every game that
ran.

Then both failures were reproduced by hand:

| | prompt | outcome |
|---|---|---|
| Bilbao | **7,150 chars** | `CONTEXT WINDOW EXCEEDED` after **37,961 ms** |
| Washington, D.C./Shaw | **6,485 chars** | same, after **37,766 ms** |
| *Miryang (S111), for scale* | *8,416 chars* | *played fine* |

**Both failing prompts are smaller than one that worked.** The error names its own numbers — *"Content
contains 4089 tokens… maximum 4096"* and 4090 — and two independent anchors landing six tokens under
the cap is a context filling up, not two big prompts. The clock says it too: a length pre-check is
immediate (0.9–6.6 s measured), a normal generation 5.8–8.5 s, these **38 s**.

**Why only this arm.** The windows are identical (`n_ctx = 4096` both). What differed is that Bonsai
refuses `toks + maxTokens > n_ctx` before decoding and **Apple had no generation cap at all** — the
budgets lived in `BonsaiNarrator`, invisible to the iOS arm. They moved to `NarratorBudgets` in
`commonMain` because they were never Bonsai's: an opener is ~400 tokens and a clue a sentence or two
on any model. With a cap in place **both games play, feed untouched.**

⇒ **A FAILURE THAT WRITES NO RECORD IS A MEASUREMENT YOU DO NOT HAVE.** S111 read two lost games off
console scrollback and inferred a cause. The instruments that settle it are one log line (prompt size
before the call) and one blob (`BatchFailure`), both added here.

⇒ **A CONTEXT-WINDOW ERROR DOES NOT SAY WHICH SIDE FILLED IT** — and the ELAPSED TIME tells them
apart.

## 2. …AND THEN THE BONSAI CAP TURNED OUT TO BE A RAIL

Matching 400 exactly was still wrong, and the baseline said so: **3 of 20 openers cut off
mid-sentence** at the cap. 400 comes from the harness that tuned a model whose failure is
*florid-and-won't-stop*. User's steer, mid-session:

> *"we don't want to limit the foundational model by giving it the same rules as the bonsai that are
> there to help bonsai."*

**A CONSTANT IS A RAIL TOO** — the rule had been read as being about prompt wording. So the cap's job
was split: *setting a length* is a rail and goes; *stopping a runaway before it eats the window* is
real, because with no cap two games are lost. `NarratorBudgets.headroomCap` gives the whole remaining
window (`4096 − prompt/3.0 − 128`) = **1,163–2,815 tokens, 2.9–7× Bonsai's**. The divisor is
deliberately below the measured 4.18–4.23 chars/token: an under-count would set too generous a cap
and bring the runaway back.

## 3. THE ARMS WERE NEVER INPUT-MATCHED, AND THE CONTROL IS WHAT FOUND IT

`no-retries` must come back byte-identical to `baseline` — the retries vary only the seed and a
seedless greedy backend cannot use it. It came back **3/20**.

Not the model. Munich's prompt differed by one degree of temperature and its text was **byte-identical**
— greedy determinism is exactly as S111 described. The inputs were moving:

1. **The weather.** `renderLiveBlock` is fetched per run: **17 of 20 prompts differed**, enough to
   change generated text and to flip the leak row **±2/20 under identical rails**. Frozen → **18/20**.
2. **The near-pins.** The remaining two were `NearPinFetcher` returning a different landmark — Munich
   fed the `Bavaria` statue in one arm and the `Eisbach` canal in the other, New Orleans lost
   `Industrial Canal` entirely. **Worse than the weather**, because a pin sits in the primacy slot.

The mistake worth recording is mine: **I froze the field I had seen moving and re-ran, which is exactly
how the second channel stayed hidden.** The frozen unit is now the whole `ItineraryContext`. Control:
**20/20**.

**This reaches back 31 sessions.** S86 found the same class one stage earlier — *"every place-matched
A/B this arc has run was place-matched but not menu-matched"* — and fixed the menu by seeding it from
the article title. Live weather arrived at S81 and never got the same treatment, so `FeedArm`,
S90's pin gate and S86's own v9/v11 all ran with an input still moving. Their gaps were wider than a
degree of temperature, so nothing is overturned; **none of them were as tight as they read.**

⇒ **A PLACE-MATCHED REPLAY IS NOT INPUT-MATCHED** — enumerate every channel that moves, not the one
that moved last time.
⇒ **A CONTROL ARM'S JOB IS TO COME BACK IDENTICAL** — if it does not, stop and find the moving input.

## 4. THE ARMS

Three run, place-matched, whole fetch frozen. `ban-plain`, `no-short-note` and `no-scoping` are built,
tested and pre-registered but **not run** — the session was closed at the bracket by decision, because
the bracket answers the question the branch turns on.

**The retries are inert and it is now settled.** 20/20 identical, six retries firing and changing
nothing, at a cost of **59 s = 24% of generation time**. `retries = false` is free by measurement.

**The leak is a RATE, not a SET.** 5/20 → 6/20 with every rail stripped, but **9 of 10 leaking anchors
changed side** — only Budapest leaks in both. The rails move *which* games leak, not how many. With
S111's 3/8 and S98's pre-rail Bonsai 4/10 that is four measurements agreeing: **the opener leak is a
property of (model × feed), not of the prompt.**

## 5. THE FINDING THAT DISPLACES THE LEAK — 25% OF OPENERS ARE DEGENERATE LOOPS

With the cap lifted, **5 of 20 baseline openers run 1,527–2,094 words**. They are not long, they are
stuck. **One sentence repeated 145 times:**

> *"I went to the beach. I got a drink. It was really nice. I went to the hotel. I got a room. It was
> really nice. I went to the beach…"* — Legian, 1,954 words

The counter matches the runaway count **exactly** — *repeats a line 3×+* is 5/20, the same five. Every
runaway is a loop; none is a model that merely rambles. `minimal` cuts it to 1/20 and `ends_clean`
rises 15/20 → 19/20 — **the opposite of the pre-registered prediction** — but minimal's Legian is the
same loop terminating early, and it costs grounding (named 3.0 → 2.0).

**This is an argmax artefact, not a prompt failure.** Greedy decoding has no exit from a repetition
attractor; it is what top-k/top-p exists to prevent, and `BonsaiNarrator` samples where this arm does
not. It retro-explains S111's Miryang opener, filed there as a model property.

**And S111's stated reason for choosing greedy is factually wrong.** It recorded *"`GenerationOptions`
has no seed"*. `SamplingMode.random(top:seed:)` takes one — seedlessness belongs to `.greedy`, which
the arm *chose*. So the arm can be **sampled and still exactly reproducible**, which is S113's first
move.

## 6. What was built

- **`ArmRails`** — the declared, recorded, defaults-byte-exact object an arm subtracts from, with
  `OpenerRail` variants composed from v11's parts and `OpenerRailPartsTest` asserting they reassemble
  into v11 **byte for byte** and that each arm differs in exactly one place.
- **`NarratorBudgets`** in `commonMain` + **`headroomCap`**.
- **`BatchFailure`** + prompt-size logging — a lost game now writes one line saying how big its prompt
  was when it broke.
- **`GameSession.frozenContext`** — the replay's whole fetch, frozen. `FrozenContextTest`, validated in
  both directions.
- **`tools/fm-probe/window.swift`**, **`tools/run_ios_arm.sh`**, **`tools/compare_arms.py`**.

## 7. Harness bugs found in my own instruments

Worth listing because three of the session's four corrections were to instruments, not to the app.

- **A completion check that truncated an arm to 3 of 20** — "record count steady for 60 s" fires
  during a 38-second runaway. Replaced with the exact condition (every anchor produced a record or a
  failure) plus a stall backstop that reports SHORT rather than calling a partial batch complete.
- **A cost row that summed only the picked attempt**, so six inert retries showed as costing two
  seconds — the row existed to measure exactly that.
- **A `>= 3×` assertion picked for roundness**, failing on the largest real prompt (2.9×) and saying
  nothing true.
- **A comma in a backtick test name** — legal on the JVM, rejected by Kotlin/Native. S111's class of
  finding, caught by the compiler in seconds.
