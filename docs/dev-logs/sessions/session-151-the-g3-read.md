# S151 — the G3 read: the lists are the short draws, and an arm without "Keep it tight" (2026-11-16)

> Kickoff: [`session-151-kickoff`](../../plans/archive/session-151-kickoff.md). Results (gitignored, local):
> `docs/test-results/session-151/`.
> **The user's G3 read found the lists are the SHORT draws; repeat seeds showed the place fixes the content and the
> seed the length; an arm without *"Keep it tight"* was built, run blind at n=12 and NOT adopted** (story 10 → 8, new
> filler). **The goal moved (user): the batch is a measurement of the PROCESS, not ten to ship** — 14/15 pass, the one
> fail a mask gap in a clue. **868 tests** (29 `androidApp` + 839 Android-host), **827 Native, 824 JVM**, 15 `generator`,
> 116 js — `shared` ran today on all three; `androidApp`, `game-rules` and `generator` did not (11-12/11-13).
> Next: [`session-152-kickoff`](../../plans/archive/session-152-kickoff.md) — the prompt anatomy, then the process.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"aren't we testing the new opener improvements?"* | Yes — all 15 records are `V11_NO_SHORT_NOTE_JOINED_PAST`. G3 is the opener read. |
| 2 | days 1–7 read (below) | Logged; my 8–15 sort offered as a proposal. |
| 3 | *"I'd like it if we could get the ones that we are calling just a list to be the same as the other 2 — or at least understand why"* | Inputs tabulated: nothing in placement, framing, feed or menu size separates them. |
| 4 | *"what if we pick a place and do repeat runs on it as a test"* | 10 seeds × 5 frozen inputs (below). |
| 5 | *"yes build the arm and run n=12"* | `seeded-default-joined-past-loose`, pre-registered below, then `pass 12`. |
| 6 | *"looking better at a glance"*; *"do we have a master doc of what each part of the prompting achieves, is our work a reasoned one"* | No: reasoned per change, not as a whole (v11 is Bonsai's, ported; most of the system half never removal-tested on Apple). |
| 7 | *"next session, add it to the kickoff"* | Seeded [`session-152-kickoff`](../../plans/archive/session-152-kickoff.md) §1: `prompt-anatomy.md`. |

## The G3 read (days 1–7 the user's; 8–15 mine, a proposal)

1 list (`Name —` stack) · 2 story, a lump of text · 3 list · 4 story, a lump · 5 story (*"The rain stayed."* odd) ·
6 in between, ends *"I stayed"* · 7 story, a lump. The user: *variety of styles is much better than three paragraphs
and done; the weak ones are activity + wiki entry.* Mine: 8 story · 9 / 10 / 11 / 12 in between · 13 story · 14 list ·
15 story. **7 story · 5 in between · 3 list.**

**Day 5 is not cut off:** `ends_clean` true, 113 words, no cap, attempt 0. The flat last beat recurs (5, 6, 12, 15).

**Length separates the sort:** list 73–85 words; in between 85–153; story 113–203. Every story ≥ 113, every list ≤ 85.

## The repeat runs — 10 seeds on each of five frozen inputs

Replay (`fm-writer`, top-k 20, t 0.5, `headroomCap`) validated first: **18/18 recorded attempts byte-identical**.

- **Output is near-identical per place** — same first stop, same opening sentence (13: 8/10 verbatim), same route.
  The place fixes the content; the seed moves length and layout.
- **Day 1's stack is the PLACE:** 7/10 open `Dragonfly Cape Trib —` and stack; the 3 opening *"I sat at…"* flow
  (132–139 w). Stacked draws 67–106 w.
- **Days 3 and 14 were the DRAW:** 0/10 stack each; 14's repeats run 101–194 w, mostly one walked block.

## The arm — `seeded-default-joined-past-loose`

`seeded-default-joined-past` with the system close *"Three stops, one day going by. Keep it tight and finish your
sentences."* → *"Three stops, one day going by. Finish your sentences."* Task byte-exact. The count stays as the length
bound (S113 *a runaway is list mode*), *finish your sentences* stays as termination ([[project-directives-do-double-duty]]).
Tests: 868 (Native 827, JVM 824). Installed dylib `cmp`-identical; UTF-16LE: arm name 1, close 1, nonsense 0.

### Pre-registered (written before `pass 12`)

`run_ios_arm.sh pass 12 … seeded-default-joined-past seeded-default-joined-past-loose`, fresh draw, paired. n=12 STEERS.

| row | what moves it | steer reads as |
|---|---|---|
| **primary — the user's story / in between / list**, blind (arms shuffled) | the arm | loose has fewer *list* |
| **short draws, words < 100** | the mechanism | loose fewer |
| **runaways > 250 w** and **`looping`** — what "tight" was holding | the cost | loose ≤ 1 runaway more; looping not up |
| **`named` median** — inventory (S148 no-slots went 2 → 10) | the cost | not doubled |
| **`Name —` stack** · **end frame** (`story_rows.py`) · `ends_clean` · picked leaks | could buy the win | not up by more than 2 |

### Result — the n=12 pass (`docs/test-results/session-151/pass/`, local)

Fresh draw, 12/12 records on both arms, 0 failures. **Wiring:** system 0/12 identical (the arm), task / feed / menu
12/12. Model: macOS 27.2.1 (26B131), iOS 27.1 sim.

| row | joined-past | loose | |
|---|---|---|---|
| short draws < 100 w | 2 | 1 | ✓ |
| median / max words | 124 / 169 | 138 / 188 | |
| runaways · looping | 0 · 0 | 0 · 0 | ✓ |
| `named` median | 3 | 2 | ✓ |
| `Name —` stack (inline · name-led) | 3 · 3/16 | 0 · 0/20 | ✓ |
| end frame · home | 5 · 2 | 5 · 2 | flat |
| picked leaks | 2 | 3 | within +2 |
| °C recited | 0 | **2** | ✗ |

**The primary row — blind read (24 shuffled, key opened after both reads):** the user, *"they look good — nice
variety — even the place-detail ones, so long as they are infrequent"*, *"some are very short but that is most likely
a limitation in the info given"* (not split by arm). Mine, blind (`my-blind-calls.json`): **joined-past 10 story / 1
in between / 1 list; loose 8 / 4 / 0.** Loose's own faults: *"I was there." / "I was here."* closes ×2 (the conceit's
*"You were there"* echoed), one loop back to its first stop, °C ×2, more paragraphed openers.

**Decision: loose NOT ADOPTED.** *"Keep it tight"* is load-bearing both ways ([[project-directives-do-double-duty]]).
**Joined-past on a fresh draw reads 10/12 story**: G3's lists were mostly the draw plus one place that stacks.

### The user's rulings — the pass bar

| # | the user's words | what was done |
|---|---|---|
| 8 | *"day 1 passes, go with your sort for 8-15"* | Day 3 passes on the same bar. A pre-export mask scan found day 1's TOWN clues hand *"Daintree"* (answer: Daintree Rainforest) — `maskForbidden` matches the whole label phrase only. 1 of 15 games. |
| 9 | *"we aren't looking to use these 10 — we are looking to refine the process of creating them so it's consistent and replicable"* | Recommendations re-cut: the batch is a MEASUREMENT; the mask gap is a process defect to measure on the corpus; a post-batch check; write the bar down; size batches by measured yield. |
| 10 | *"yes add them to the kickoff and write review.json — we end this session here… master doc, then continue to refine till we are happy we can produce a set of games consistently (we can allow for creating more and discarding iff we need to)"* | `review.json` written (`docs/test-results/session-150/g3/`, local): **14/15 pass**, day 1 fails on the clue leak. [`session-152-kickoff`](../../plans/archive/session-152-kickoff.md) §1–§5. Nothing exported. |

**The bar, as ruled:** an infrequent list / `Name —` stack passes (variety); short passes unless broken; an answer
word left unmasked in a served clue fails; plus §2.2's broken list.
