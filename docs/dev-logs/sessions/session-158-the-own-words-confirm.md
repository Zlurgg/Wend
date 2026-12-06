# S158 — the own-words confirm (2026-11-18)

> Kickoff: [`session-158-kickoff`](../../plans/archive/session-158-kickoff.md). **Done:** the fact-value row tested on S157's batch and
> made a veto; a second placebo arm; the pre-registration (`2045aac`); the n=30 four-arm batch and four blind reads; the result
> (`f06c780`, [`session-158-own-words-confirm`](../../plans/session-158-own-words-confirm.md)).
> **914 tests** (29 `androidApp` + 885 Android-host), **870 Native, 867 JVM, 15 `generator`, 121 js**. `shared` ran today on this
> session's code (10:53). **`androidApp`, `generator` (17 Nov 15:27) and `game-rules` (17 Nov 12:11) did not run**; nothing in them changed.
> Next: [`session-159-kickoff`](../../plans/session-159-kickoff.md), own words on invention alone, then step 3.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"whats our next session"* · *"yes"* | §1 the fact-value re-cut, tested on S157's packet |
| 2 | *"yes, make it a veto and write the pre-registration"* | §1 the veto; §2 the second placebo, the pre-registration |
| 3 | *"yes, commit and start the capture"* | `2045aac`; §3 the batch |
| 4 | *"is it done yet"* | the Mac had slept mid-arm; `caffeinate` attached |
| 5 | *"yes, commit it"* | §4 the result, `f06c780` |
| 6 | *"what are we writing up as the next session plan?"* · *"B, then A"* | the S159 kickoff: invention alone, then step 3 |
| 7 | `/close-session` | this close |

## 1 · Fact value: tested before the batch, and no arm can move it

S157's *useful / weak / none* read 40/4/0 on every arm. The re-cut was tested on S157's own 176 clues: a fresh reader saw **only the
clue and the rung**. The fed slice was withheld because it names the place, and a reader who knows the answer rates everything
useful (#25). The question was *"at this rung, how far could a player narrow the place from this clue alone?"* (S/M/N), plus a
narrowing-only rank with ties allowed. **Two planted rows** (pierogi/złoty and a 140 m water jet as sharp; weather, a bench and
a registry number as none) graded right in both directions, so the instrument reads. It **still did not separate the arms**: S
31/35/32/34, and all four clues tied in 22 of 46 rows. **Cause: the user message picks the item**, so every arm at a TOWN rung
gets the same Dyce stones. The system prompt changes how a thing is told, not what the player gets from it. **User: make it a
veto**, guarding the win that own words could buy by paraphrasing a name away.

## 2 · The second placebo and the pre-registration

`ClueRail.PLACEBO_2` / `-clue-placebo2`: *"Kick off your boots and hang your coat on the peg."* It is 50 chars, in the same slot,
and an imperative like own words (S157's placebo was a declarative). `ClueArmsTest` pins the length and the slot, plus a new
negative invariant: neither placebo says anything about the writing. The pre-registration's verdict rows were voice (Pip count)
and invented, each to beat the larger placebo movement **on each reader**, plus the narrowing veto. Two readers × two passes,
narrowing first and fed-free with plants; a misgraded plant voids that read.

## 3 · The batch

30 fresh anchors × 4 arms. Each arm took **~27 min**, not the 1¼ h estimate. **The Mac slept ~12:20–12:31 on battery mid-placebo2**
and resumed cleanly; the JVM's thread clock showed a minute of life against 12 of wall time, which is what gave it away. **Opener
byte-identical 30/30; 103 clues pair** (COUNTRY 20, REGION 8, TOWN 75).

## 4 · The result

| arm | Pip voice | invented (q1 · q2) | above control |
|---|---|---|---|
| control | 55 | 24 · 21 | — |
| own words | 60 · 59 | **12 · 13** | **66 · 62** /103 |
| placebo | 20 | 29 · 29 | 40 · 44 |
| placebo2 | 75 | 42 · 40 | 42 · 47 |

**Own words NOT ADOPTED**: voice Δ +5 against a band of 35, invented Δ −12 / −8 against 18 / 19. The veto did not fire, since own
words *gained* 7 sharp clues. **Recorded, not acted on:** own words is the only arm to lower invention, in both batches and on
both readers (paired 7 worse / 19 better). **placebo2 acted its clause out in 20 of 118 clues** (*"kicked off my boots near the
border"*). With it excluded the verdict stands: voice fails, and invented splits (q1 passes, q2 equals the band).
**The two subagent readers agreed 99% on voice and 98% on invented**, a re-read and not two readers.

## 5 · What it adds to the deliverable

- **A verdict row the arm cannot move is a bar no arm can pass.** What a clue gives the player is set upstream of the clause under
  test; guard it as a veto, and test the instrument on the batch that showed the problem before re-registering it.
- **In a persona's system prompt, an imageable placebo is an instruction**: Pip did what the clause said it did.
- **Any appended clause swings clue voice ±35**, in a direction set by its form (a declarative about the notebook pushes article;
  an imperative about coming home pushes Pip, bought with invention). Voice cannot confirm a small clause effect against placebos.
- **Two LLM readers on one prompt are one reader.** Independence has to be built in: a different reader, model or rubric.

## 6 · Carried

- S159: own words on invention alone; a placebo with nothing to act out; a void row for placebos; a real second reader; decide
  the signed vs absolute band before the batch. **Then step 3.**
- `post_batch_check.py`'s *Siam* false fail. The app's paragraphing on a phone (S155).
