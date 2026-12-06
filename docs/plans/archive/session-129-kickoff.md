# S129 kickoff — A PLANNING SESSION: HOW WE MOVE FORWARD

> **This session makes a plan, and the plan comes from the user** (S129 request, S128 close). The
> ideas are theirs to bring; this document's only job is to make the board legible before the
> discussion starts, so the plan is made against what is actually true rather than against what was
> true eighteen sessions ago.
>
> **Do not arrive with a recommended plan.** Arrive with the board, the open decisions, and the
> constraints that must not be re-litigated. [[feedback-session-separation]] — planning gets its own
> fresh-context session, and this is it.

**STEP ZERO, LIGHT.** No batch, no arm, no device run unless the discussion asks for one. Just prove
the tree is where the record says: expect **811 tests, 0 failures** — **29 `androidApp` + 782 shared
= 811**, and **773 of the 782 run on Native** (9 are JVM-host only). *Say which number is which.*

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest --rerun \
          :shared:testAndroidHostTest --rerun :shared:iosSimulatorArm64Test --rerun
```

---

## 1 · WHERE THE BOARD ACTUALLY STANDS

**The branch has landed.** `on-device-model-test` merged into `main` at the S128 close (`2294cc3`),
closing the exploration branch S109 opened. **Work is on `main` again.**

| | state |
|---|---|
| **Apple `SystemLanguageModel`** | works, measured — [`the verdict`](../../notes/apple-foundation-model-verdict.md) |
| **Bonsai / llama.cpp** | works on Android, and on older iOS in principle (no build exists) |
| **Android on-device (ML Kit/AICore)** | **blocked on hardware**, externally — [`android-on-device-fork`](../android-on-device-fork.md) |
| **the two front-ends** | now play the **same arm** (S128), so they differ by the model alone |
| **the main line** | the run store + backfill, **reserved at S109 and never started** |
| **Track B** | a plan, not a build — [`track-b-clean-build`](../track-b-clean-build.md) |
| **[`carried.md`](../../notes/carried.md)** | **live again** after eighteen parked sessions |

## 2 · THE SCOREBOARD IS STALE, AND IT IS THE FIRST THING TO FIX

[`investigation.md`](../../investigation.md)'s *Research-question status* is the table that says whether
this project has answered its own questions. **It predates the arc that just closed.**

- **Q1, Q2, Q3** are all scored **on E2B** — the model *deleted from the build at S80*.
- **Q5** reads *"iOS unmeasured"*. S111–S128 measured Apple extensively.
- **Q4** — the hosted breakpoint — is still *"single anchor, medium confidence"* from S12.8.

**A plan for moving forward cannot be made against a scoreboard five model-generations out of date.**
Whatever else S129 decides, re-scoring Q1–Q5 against what is now known is the cheapest high-value
thing on the board, and it is a **read, not a batch** — the evidence is already in `arc-map.md`, the
verdict doc and the session files.

**And it may change the answer to the question the whole project exists to ask.** Path 3 in
[`investigation.md`](../../investigation.md) — *"a negative finding, still publishable"* — was named at
the start as a legitimate outcome. So was Path 2, the breakpoint map. **Deciding which path this work
is actually on is a planning decision, not a measurement one.**

## 3 · THE OPEN DECISIONS — QUESTIONS, NOT ANSWERS

Laid out so the discussion can settle them. **None of these is pre-decided here.**

**(a) What does *done* mean for the investigation?** The stated deliverable is *answers* — "a reusable
methodology, a breakpoint map, or a *don't bother yet, here's what works instead*"
([[project-feasibility-investigation]]). Which of the three, and what has to be true before it can be
written?

**(b) When does Track B start, and does the bench keep running beside it?** The break is re-affirmed
and unchanged (user, S109): Track A is this repo and is *not* being cleaned into a product; Track B is
a separate clean build seeded by planning docs. **What form the app takes was left OPEN at S109, and
the exploration branch was named as the thing that would close it.** The branch has now closed. So:
does it close the question, and if so, what shape?

**(c) The main line's reserved work.** The run store + backfill was *"the obvious next point"* (user,
S109) and is what makes the app playable, because today a run costs a generation the player sits
through. It has waited eighteen sessions. Is it next — or has the answer changed now that Apple's
model generates in seconds rather than minutes?

**(d) The measurement backlog — finish, park, or drop?** See §5. Each item is real; none is obviously
worth a session on its own; and *"is this still worth measuring"* is exactly what a planning session
should settle rather than let the backlog decide by inertia.

**(e) The blocked route.** Android on-device is blocked on hardware, not on effort. Does it stay on the
board (Device Streaming to a real Pixel 9, with its costs and its three warnings), or is it written up
as *blocked, and here is what we know* — which is a legitimate answer, not a gap?

## 4 · WHAT IS ALREADY DECIDED — DO NOT RE-LITIGATE

The plan is free to change direction. It is **not** free to silently re-open closed questions, which is
how a planning session turns into a re-run of old arguments.

- **[`settled.md`](../../notes/settled.md)** — the closed parameters and mechanics. Read before changing one.
- **The design axioms in CLAUDE.md** — *derive, don't hand*; the model never referees; anchors are a
  filter, not a curated list; rails must be earned on THIS model's evidence.
- **The thin clue needs no fix** (S126) and **the resident register is accepted** (user, S126). Both
  measured, both decided, both marked *do not re-open*.
- **The strip is gone from the default; the mask covers instead** (user, S125).
- **The bench/app break** (user, S78, re-affirmed S109) — Track A is not becoming the product.

## 5 · THE MEASUREMENT BACKLOG, AS AN INPUT TO (d)

**Listed so the plan can decide their fate, not so the session works through them.**

- **Prereg row 4 — the locale refusal.** S127 found Apple's blank clue is
  `unsupportedLanguageOrLocale`, **6 of 6**, clustered on Košice and Tykocin. S128 ran ten Apple and
  nine Bonsai games and got **zero on both sides** — a null on a cell nobody visited, because neither
  draw held a Slavic-Latin-script anchor. Needs a **stratified** draw, and a stratified rate is not a
  corpus rate. *Arguably the most publishable item here: "the framework refuses by locale on
  proper-noun-dense non-English feeds, and llama.cpp does not" is an answer about on-device narrative
  AI, not a Wend bug.*
- **The demonym mask's compound mush** — never counted. *"I saw Native ███ artifacts"*. A read over
  records, not a batch, since `masked_text` sits beside the raw.
- **The opener's leak GATE still counts a shared language as a leak** — the mask's copy was fixed at
  S126, the gate was not. The row it could buy its win with is the opener leak rate, **31%**.
- **`looptrim` has no paired read** — `pass 30 <out> default looptrim`, safe to pair.
- **The served/dropped merge** — never joined on real data; no batch has served a refusal-adjacent row.
- **Mixed attempt pairs unobserved** — 0 in twelve, 0 in nineteen more. Not evidence they never happen.

## 6 · HOW TO RUN THIS SESSION

- **The user talks first.** The ideas are theirs; the job here is to listen, then help shape them into
  something with an order and a set of checks.
- **Plans go in `docs/plans/`** ([[feedback-plan-location]]), and this session's output should be a
  plan doc, not a paragraph in CLAUDE.md.
- **Do not build.** If the discussion produces something worth building, that is S130 with its own
  fresh context ([[feedback-session-separation]]).
- **A user request is not a finding** ([[feedback-no-change-on-one-finding]]) — but a user *decision*
  is a decision, and this session is for making them. Record which is which.
- **If the plan changes what *done* means, say so out loud in the plan doc.** That is the one thing
  that quietly moves the goalposts when left implicit — and *"hitting the ceiling and being able to
  say exactly where it is IS the result"* ([`session-roadmap`](../session-roadmap.md)).

## 7 · THE CONTEXT BUDGET — AND THIS KICKOFF IS ITSELF THE ARGUMENT

Measured, not recalled. **`CLAUDE.md` 44.0 KB + this kickoff 9.7 KB ≈ 54 KB** against a ≈ 40 KB
target, with `MEMORY.md` ≈ 6.9 KB watched separately. **The real test passes** — no section of
`CLAUDE.md` duplicates a file that exists.

**And this kickoff is why the denominator is wrong, not just the number.** A technical kickoff runs
6–7 KB; this one is **9.7 KB** because a planning session needs the whole board rather than one row.
That is the kickoff doing its job, and a budget that counts it against a fixed ceiling penalises the
session type that most needs the context.

**S120 already made this move once** — it took `MEMORY.md` out of the capped total on the grounds that
capping it created pressure to forget an instruction. **The same argument applies to the kickoff: it
is written fresh every session and sized by that session's needs, while `CLAUDE.md` is the half that
regrows on its own.**

**So the recommendation for S129 to decide is a denominator, not a number:**

| | proposal |
|---|---|
| **`CLAUDE.md` alone** | **cap at ≈ 45 KB** — the half that accumulates, and the half the copy test polices |
| the `@`-imported kickoff | **watched, not capped** — 6–9 KB depending on session type |
| `MEMORY.md` | unchanged: watched, not capped (S120) |

The 40 KB total was set at S106 with **83** standing rules against today's ~160, and S120 declined to
compress them further because the trailing clause is what makes a trigger recognisable. **Decide it
here and stop re-opening it at every close.**
