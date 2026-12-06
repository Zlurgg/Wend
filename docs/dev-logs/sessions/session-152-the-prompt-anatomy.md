# S152 — the prompt anatomy: every clause mapped, nine removed on Apple, three gone (2026-11-16)

> Kickoff: [`session-152-kickoff`](../../plans/archive/session-152-kickoff.md). Arms + both reads:
> [`session-152-anatomy-arms`](../../plans/session-152-anatomy-arms.md). The map: [`prompt-anatomy.md`](../../notes/prompt-anatomy.md).
> Results (gitignored, local): `docs/test-results/session-152/` (`pass/` n=12, `confirm/` n=30, the blind file + key + my calls).
> **The shipping opener prompt was taken apart clause by clause, 32 clauses with their job, their evidence and which model
> earned them. 10 had Apple evidence, 20 were inherited. Six inherited clauses were then removed one at a time on Apple and
> three went to a pre-registered n=30 confirm.**
> **Result:** *"rather than a list of places"* is load-bearing; *"Lean into…"* leans load-bearing; *"how you got there"* does
> double duty; three clauses are inert and **gone from the process arm, now `seeded-default-joined-past-trim`**.
> **874 tests** (29 `androidApp` + 845 Android-host), **833 Native, 830 JVM**, 15 `generator`, 116 js. `shared` ran today on all
> three; `androidApp`, `game-rules` and `generator` did not (11-12/11-13).
> Next: [`session-153-kickoff`](../../plans/archive/session-153-kickoff.md) — anatomy part 2, the other 15 inherited clauses.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"whats our next session"* · *"yes"* | The kickoff summarised; `prompt-anatomy.md` built from the code, pinned to an S150 record. |
| 2 | *"has this highlighted any improvements… is there any part of the logic not understood — if so we should check the effect they have"* | Corpus rows taken first (invented bearings 0/~700 without the carry sentence); six removal arms built OFF, pre-registered, run at n=12. |
| 3 | *"lets focus that in this session — we want to make sure we know what and why each piece is used"* | **Scope moved:** kickoff §2–§5 (mask gap, post-batch check, pass bar, batch) deferred to S154. |
| 4 | *"commit now"* | `c94aa66`. |
| 5 | *"the read isn't the goal of this session… if you think we have any improvements say, I'm happy to be led by you"* | **Delegated.** `-trim` built (the three n=12 inerts composed); the n=30 decision pass pre-registered with `-noroute`. |
| 6 | *"do we need to learn the effect the inherited ones have on apple… is it worth a session"* | Yes: about half the clauses tested on both models transfer and half do not, and which ones cannot be predicted. |
| 7 | *"yes commit, and make S153 anatomy part 2"* | `1ef3f67`, `24a4331`. |

## 1 · The anatomy

[`prompt-anatomy.md`](../../notes/prompt-anatomy.md): 14 system clauses + 18 user-message clauses. Each has its job, the
session and **model** behind it, its Apple status (REMOVED-LB / SCREENED / ADDED / ALT-TESTED / INHERITED / UNTRACED /
INVARIANT) and what removing it risks.
- **The arm was resolved through `armRailsNamed`, never a constant.** The assembled text equals the S150 Bisbee record, and
  `git diff 828c4e3` showed the shipping strings unmoved.
- **The answer to the S151 question:** reasoned per change, not as a whole.
- **What the build found before any arm ran:**
  - two short-note leftovers survived S120's removal of ¶2;
  - *"Lean into what is particular to here"* has **no origin anywhere in the record**;
  - six things are said twice or more;
  - the task names its own failure mode (*"a list of places"*);
  - the carry sentence asks *"how you got there"* about a channel nothing feeds.
- **The verdict's §b** (*"no prompt arm has ever run on this model"*) was false from S120 on, and is corrected.

## 2 · The corpus row that needed no batch

The carry sentence (S148) asks *"how you got there"*; no route or bearing is fed. **Compass bearings (*"I walked east"*): 0 of
~700 openers without the carry sentence, ~21% with it, in every carry arm.** S148's own paired arm B was 4/12 against 0.
Read in full, nearly every hit is *"walked east"*, and one walked to an island (*"walked north… and reached Lyø"*).

## 3 · The n=12 pass — six removals from joined-past

Wiring **83/83** (each recorded prompt equals the control's minus exactly its clause, on the same seeds). One guardrail
refusal (`-noenough` at Bayreuth). The full table and calls are in the plan.
- **`-nolist`: LOAD-BEARING.** `Name —` stacks 1 → **13 over 5 anchors**, blind lists 1 → 5, and one fourth-wall bleed
  (*"because the list said to come here"*). **Naming the failure mode suppresses it.**
- **`-nolean`: leans load-bearing.** Blind story 8 → 5; counters flat.
- **`-noroute`:** bearings 2 → 0 (the six arms that keep the phrase show 2–4); story 8 → 6, at the noise line.
- **`-noeat`, `-noshorttrue`, `-noenough`: inert.**
- **The row that taught the read:** *did not eat* was 3/12 on the control and **0/12 on four arms that KEEP the eat clause**.
  A one-clause change re-rolls the draw, so the comparison is against the between-arm spread, not the control alone.

## 4 · The n=30 decision pass — pre-registered, user-delegated

Wiring **60/60**, 90 of 90.
- **`-trim` ADOPTED as the process arm.**
  - What it removes: *"A short true note…"*, *"— that is enough"* and the task's eat-rule copy.
  - Every guard row within 3/30: leaks 3 → 4, end frame 6 → 7, `named` 3 and `ends_clean` 30/30 held, stacks 0.
  - **Meals at a non-eatery 1 → 0**, *did not eat* 3 → 0.
- **`-noroute` NOT adopted.** Bearings 5 → 1, **but the stock end frame 6 → 11** (8 anchors gained it, 2 lost it; p ≈ 0.11),
  over the pre-registered line. ⇒ ***"how you got there"* does double duty**: it invents bearings AND keeps the piece moving
  instead of summing up. The defect stays, priced; a fix must keep the second job.

**Adoption means `wend-gen --arm seeded-default-joined-past-trim`.** `ArmRails.DEFAULT` is unmoved, as at S149/S150.

## 5 · Transfer — what Bonsai's evidence predicts on Apple

| clause | Bonsai | Apple | transfers? |
|---|---|---|---|
| short-note ¶2 | essential (S70) | harmful (S120) | no |
| invent-ban's noun list | inert (S92) | harmful when removed (S120 screen) | no |
| *"A short true note…"*, *"— that is enough"* | part of the termination fix (S70) | inert (S152) | no |
| *"three stops"* · *"Keep it tight"* · *"rather than a list of places"* · scoping | load-bearing | load-bearing | yes |

**About half.** The Bonsai evidence says what a clause was for, not whether Apple needs it. That is why S153 measures the
other 15 instead of reasoning about them.

## What this session got wrong

- **I called the eat clause's *"did not eat"* bleed its measured cost** in the anatomy before the pass. The pass showed the
  bleed swinging 0–3 across arms that all keep the clause. Corrected in the doc and said to the user.
- **The anatomy's first tally was 8/22, written before the rows were counted;** the rows said 10/20. Fixed before commit.
- **A python edit asserted after writing earlier files**, so the source half of `-trim` landed and the test half did not, and
  the suite went red. Caught by the run, fixed. The edit helper should assert every anchor before writing any file.

## Tests

874 (29 + 845 Android-host), 833 Native, 830 JVM (`tools/test_totals.py`). New: the joined-past task pinned to a pre-change
record, a round trip per anatomy arm (task side, system side, country line), `-trim` = the three removals and nothing
else, and the registry entries. One S149 test was widened: the joined-past family carries `PAST`.
