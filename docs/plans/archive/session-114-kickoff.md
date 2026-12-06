# S114 kickoff — PORT THE LADDER, THEN MEASURE A CLUE. Paste this to start.

> **S113** answered the opener and found the harness was the problem. Read:
> [`session-113`](../../dev-logs/sessions/session-113-the-four-levers-and-the-picker.md) ·
> [`results index`](../../test-results/session-113/README.md) ·
> [`the-picker-selects-the-list`](../../test-results/session-113/the-picker-selects-the-list.md).

**The branch's question is unchanged — *can this model serve the game?* — and it cannot be answered
from openers alone.** This session makes the other half measurable.

---

## THE FACT THAT SETS THE SESSION

```
ladder: []          guesses: []
clue_reveals: []    image_reveals: []
```

That is **every Apple-arm record written before S114.** Across S111–S113 this model produced **80+
openers and zero clues.**

### ⚠ CORRECTED IN SESSION — THERE IS NO PORT TO DO

**This kickoff originally said every iOS entry point routes to an opener path and that the session's
job was to port the ladder. Both are false, and the correction is the session's first finding.**

`-batch N` → `runBatch` → **`GameSession.runLadderBatch`** — the S94 scripted/peek auto-player — and
it has been wired on iOS **since S111**. `buildGameSession` already supplies every collaborator the
ladder needs: `upperRungMaterial`, `unitImageFor`, `itemImageFor`, `reverseGeocode`, `anchorPicker`.
The button labelled *"Ladder batch ×3"* was accurate.

**Nothing was blocked. It was never run.** S112 and S113 used `-capture` / `-replay` / `-openers`
exclusively, so three sessions of tuning measured the game's opening move and nothing below it.

A one-game smoke confirms it end to end: `São Paulo/Paulista`, **`GUESSED_CORRECTLY`, 3 rungs, 6
guesses, 7 clue reveals**, and `read_ladder.py` reads every row of it — clues by rung, recitation,
welds, strip residue, misattribution, the unit-image degrade chain, placement.

**So the session is a MEASUREMENT, not an engineering job.** The only thing built is
`tools/run_ios_arm.sh ladder <arm> <n> <outdir>`, so the batch is repeatable and self-reading.

### …and the port question surfaced a REAL gap, which is the session's open design problem

**`runLadderBatch` has no place-matched replay, deliberately** (user, S94): the ladder measures
*structure* — does the chain build, does routing fire, do the bands spread — and that is near
deterministic given a place, so matching buys no signal and costs what
[[feedback-fresh-anchors-each-pass]] prevents.

**That reasoning does not cover a clue PROMPT arm.** A prompt arm is exactly the case S86 and S112
built place-matching for, and the largest noise term is the place. So **`ladder` vs `ladder-minimal`
cannot be paired as the harness stands** — it would be two independent draws carrying the full ~20pp
floor, which is the mistake S113 spent a session diagnosing one layer up.

**Decide this before running a prompt bracket, not after.** Either pair the ladder batch for prompt
arms (the anchor list is the easy half; the *clue* inputs are dealt from the opener's own fetch, so
freezing them is not free), or accept an unpaired bracket and **say so in the read**.

## STEP ZERO

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest \
          :shared:testAndroidHostTest :shared:iosSimulatorArm64Test
```

**Expect 584 tests, 0 failures — 21 `androidApp`, 563 shared, 552 of them on Native.**

## WHAT CHANGED UNDER YOU: THE A/B FINALLY WORKS

Every sampled A/B before S113 run 6 was **two independent draws** — `seedBase` was `Random.nextInt`
per run, 0 of 12 seeds matched between arms. Runs 2–5 carry the full ~20pp noise floor and their
results are **"no signal", never "no effect".**

`ArmRails.deterministicSeed` fixes it; run 6 came back **`identical to baseline` 12/12**.

1. **Use the `seeded*` arms for everything.** A pass that is not seed-matched is not a pass.
2. **`identical to baseline` is a live control row again** — it should read n/n minus the games the
   arm actually touched. **0/n means something is still moving.**
3. **Power is far better than S113's sizing table implies**, because that table assumed unpaired
   binomials. A seed-matched pair isolates the variable exactly.

## 1. THE BASELINE — there has never been one

Run `tools/run_ios_arm.sh ladder seeded <n> <dir>` and **read `read_ladder.py`'s own output, not a
summary of it** (S98/S101). n≈10 to start; a ladder game is many generations and slower than an
opener batch.

**Do NOT port the map, the chat thread, or the guess surface.** They answer nothing and the roadmap
puts them after the verdict.

## 2. THE PROMPT QUESTION, AND IT IS NOT EITHER/OR

The design question is *"separate prompts with the fed activities preserved, the way Bonsai gets them
— or no framework at all, and see what it does?"* **The answer is: port the mechanics, bracket the
prompt, and get both in one pass.** The two halves are not the same kind of thing.

### PORT — these are SURFACE DEFINITIONS, and a surface definition travels (S112)

They define what a clue *is*. Without them you do not have clues, you have more prose, and a batch
cannot say whether the model serves *the game*.

| mechanism | what it is | why it is not a rail |
|---|---|---|
| the **ladder** — rungs, altitude, 3-guess reset, reveal-and-advance | the game | settled since S75 |
| **one task per rung** (`CLUE_TASK_TOWN_V1` / `_COUNTRY_V3` / `_REGION_V2`) | a country clue and a town clue are **different questions at different scopes** | not a variant of each other — user, S99 |
| **`buildRungSlice` / `buildTownCluePool`** — dealt once into disjoint slices | **supply**: each clue gets material no other clue has | S98; model-independent |
| **reserved pins** (`splitOpenerPins`) | holds famous pins back from the opener so a clue leads with something recognisable | supply, not compensation |
| **`namedInOpener`** at the opener↔clue boundary | newness is **player-facing** — they just read the opener | S57/S98 |

### BRACKET — these are COMPENSATIONS, measured on Bonsai, untested here

`CLUE_SYSTEM_V1`'s *"never invent dishes, signs, prices, or history"* and *"never judge a thing"*; the
grounding rail in the task (*"no invented details, no generic scene-setting"*); *"Then stop"*.

**So run two arms from the very first batch**, which costs one extra arm now that pairing works:

- **`ladder`** — the measured Bonsai recipe, byte-exact. `CLUE_SYSTEM_V1`'s own doc already argues
  for this: with no clue baseline at all, *prove the channel is used before optimising which variant
  to send* ([[feedback-validate-channel-before-refining]]), and a bad first read is then the
  **recipe's**, not an untested edit's.
- **`ladder-minimal`** — the rung's question and the fed material, nothing else. The same `minimal`
  bracket that worked for openers at S112: it cannot attribute anything, and it says **how much there
  is to find** before a session is spent finding it.

**S111's mistake was running only the first of these and reading the result as a fact about the
model.** S112 spent a whole session correcting that. Running both is the correction, and it is now
one command.

### …and ONE Bonsai rail already passes the transfer test on THIS model's evidence

**`"pick one thing"`** exists because *"without it the model tour-dumps every fed listing, which reads
as an inventory rather than a clue"* — [[feedback-list-vs-story-5050]], measured on Bonsai.

**That is precisely the failure S113 measured in Apple's openers**: 12 runaways, one shape, a fixed
frame walked down the menu until it refills its own slot, naming 8–16 fed items where a normal opener
names 2. **A rail whose justification is a failure this model demonstrably has is not an inherited
rail — it is an indicated one.** Keep it in both arms, and say out loud that it is the first Bonsai
clue rail to survive [[feedback-subtract-dont-port-for-new-model]] on evidence rather than on habit.

## 3. READ IT AS A CHARACTERISATION FIRST

**The first batch is not an A/B result, it is a baseline.** There has never been one. Pre-register the
rows before running, and read `read_ladder.py`'s output, not a summary of it (S98/S101):

- **does a clue fire at all**, at each rung, and what is the denominator
- **recitation** — does the clue repeat the opener
- **welds** — two classes are not lexically detectable and stay a **human read**; MISATTRIBUTION's
  flags are a shortlist to hand-read, **never a count** (S107)
- **leak**, per rung — expected present; **do not add a rail**, four measurements say the prompt does
  not control it
- **both image channels** — they **fail invisibly**, no text counter can see them (S108)

## 4. WHAT NOT TO DO

- **Do not run an unseeded sampled A/B.** That was S113's methodological finding.
- **Do not port the map, chat thread or guess surface.**
- **Do not tune the decoder.** `sampling`, `temperature`, `maximumResponseTokens` is the whole API
  surface; two are measured and the third is a truncation. **Apple exposes no repetition penalty.**
- **Do not adopt `loopAwarePick`** — see below.
- **Do not touch the Bonsai arm.** `deterministicSeed` is OFF by default to keep it that way.
- **Do not claim a cost number.** Simulator on an M3.

## 5. CARRIED

1. **`seeded-notloop` is built and has NEVER FIRED.** Run 6 drew twelve games where no retry offered a
   loop-vs-non-loop choice. Its condition held on **14 of 68 games ≈ 21%**, so a 12-game batch will
   often show it zero times — run it at **n≈30** and **report the denominator first**. The finding
   behind it is p=0.057 and the price is grounding on a model already measured thin.
2. **Thinness is untouched** — `named` median **2 of ~18 fed**, and S113 run 4 moved it the wrong way.
   It is the last opener question. **Do not reach for a "name more things" instruction**; that is the
   enumeration failure's own recipe.
3. **The three S112 prompt arms have still never run** — `ban-plain`, `no-short-note`, `no-scoping`.
   Cheap now that pairing works, but they answer an opener question and this session is the clue side.
4. **No iPhone cost figure**, and none is obtainable from the simulator.
5. **The Android platform arm is blocked on hardware** (S110).
6. **The main line is RESERVED** — the run store + backfill ([`session-roadmap`](../session-roadmap.md)).
