# S158 — the own-words confirm: pre-registration (written before the batch)

> Kickoff: [`session-158-kickoff`](archive/session-158-kickoff.md). The screen it confirms: [`session-157-clue-screen`](session-157-clue-screen.md)
> (n=12, one reader: own words led every human row; fact value saturated at 40/44 on every arm). **n≈30 on fresh anchors, two
> blind readers.** Runs on the S157 feed (`4868d20`) with S157's seeded clues.

## The arms (only the clue SYSTEM prompt varies; `ClueRail`)

| arm (`wend-gen --arm`) | clue system prompt |
|---|---|
| `seeded-default-joined-past-trim-onway` (**control**) | `CLUE_SYSTEM_V1`, byte-exact |
| `…-clue-ownwords` | V1 + *"Tell it in your own words, keeping names as given."* |
| `…-clue-placebo` | V1 + *"It goes in the notebook along with all the others."*: a declarative about the notebook (S157) |
| `…-clue-placebo2` (**new**) | V1 + *"Kick off your boots and hang your coat on the peg."*: an **imperative**, like own words, about coming home |

All three added clauses are 50 characters, in the same slot (end of the system prompt), pinned by `ClueArmsTest`, and neither
placebo says anything about the writing. **Two placebos because no clause is neutral** (S118/S119), and S157's first one was not:
it moved voice A 15 → 25 and invention 10 → 16. Its construction differed from own words (declarative vs imperative), so the
second one matches own words' construction and changes only the content.

**Pairing** is as in S157 § Pairing. Run one fresh `wend-gen --n 30` on the control, then each subject replays that
`ab-anchors.json` with the control's `itinerary-context.json` copied in. **The control row is read first: the opener must be
byte-identical across all four arms.** Any anchor whose opener differs is dropped and named. A clue whose `fed_slice` differs from
the control's (upper rungs are fetched live) is not paired and is named. A clue row that leaked on every attempt in one arm drops,
and its rung's pool re-deals. Expect roughly 110 paired clues (S157 paired 44 of 51 at n=12).

**The between-arm SPREAD is what gets read** (S152): one clause re-rolls the draw. For each row, the **placebo band** is the
larger of the two placebos' movements from the control. Own words counts only where it moves past that band.

## Rows, fixed before the batch

### Verdict rows: human read, blind to arm, per clue

1. **voice**: is it Pip (first person, something done or met), the article reworded, or mixed? Graded Pip / mixed / article. **Read on the Pip count.**
2. **invented**: is there a fact in the clue that is not in its `fed_slice`, or a feed fact that was changed? Graded 0 / 1, with
   a note. Welds across listings and small swaps (*School St* for *Fisk St*) count.

Ranks are also reported, overall and against the control: mean rank, ranked 1st, above control. They are reported but are
not verdict rows.

### Veto row, the row the win could be bought with: narrowing (S158, replaces *fact value*)

**Why fact value moved from a verdict to a veto.** S157's *useful / weak / none* read 40/4/0 on every arm. A re-cut was tested
on S157's 176 clues before this batch: a fresh blind reader saw the clue text and rung only, with the fed slice withheld
(it names the place, and a reader who knows the answer rates everything useful; methodology #25). The re-cut was **"at this rung,
how far could a player narrow the place from this clue alone?"**

| arm (S157 batch) | sharp / some / none | vs control, above / tie / below (narrowing-only rank) |
|---|---|---|
| control | 31 / 10 / 3 | — |
| −CS2 −CS4 | 35 / 9 / 0 | 12 / 26 / 6 |
| own words | 32 / 11 / 1 | 8 / 28 / 8 |
| placebo | 34 / 7 / 3 | 6 / 32 / 6 |

Two planted rows (shuffled into the packet, unknown to the reader) graded correctly in **both directions**. *Pierogi / złoty* and
*the 140 m water jet* were graded sharp. *Pleasant weather*, *a bench by a church* and *a registry number* were graded none. So the
instrument reads, **but the arms do not move it**: in 22 of 46 rows all four clues tied. That is structural, not a wording
problem. The USER message picks the item (every arm at a TOWN rung gets the same handed Dyce stones), so the system prompt
changes how a thing is told (voice, invention) and not what it gives the player. A **verdict** on an axis no arm can move is a
bar no arm can pass. As a **veto** it catches what own words could cost: a paraphrase that tells the named thing away, which is
mush. (User, S158: *"make it a veto"*.) Record: `docs/test-results/session-158/factrow-validation/` (local).

**The veto read:** per clue, **S** (narrows to one place or a handful at this rung) / **M** (rules out a lot, many left) / **N**
(fits almost anywhere at this rung, or only a number or date a player cannot use). Each row is labelled with what the player
already knows at that rung.

### Counters (`post_batch_check.py`; reported, not targets)

named (TOWN), thin, unit named, guardrail, length (median/max words), *"I saw"* openings, first person, recited ≥6 (recitation
is not a target, user S156), clue rows refused for leaking. The answer-word flag is reported with S157's known false fail
(*Siam*) marked as such.

## The read: two blind readers, two passes each

**Four fresh subagents, no key, no counters, no access to the repo or the records.** Letters are shuffled per row with
`random.Random(158)`, the same shuffle for both readers.

1. **Narrowing pass first, fed-free packet** (clue text + rung + what the player knows, nothing else), with **two planted rows**
   (one at COUNTRY, one at TOWN, one sharp and one or more none in each) shuffled in. **Planted rows misgraded ⇒ that reader's
   narrowing read is void and is reported as failed**, not published (S117).
2. **Quality pass, full packet** (fed slice + four clues): voice, invented, rank. It goes to a separate agent, because a reader who
   has seen the fed slices cannot do the narrowing pass blind.

Each reader's counts are reported separately, with the agreement between the two (per clue, voice and invented). S118 says two
reads disagree on about 2 of 12.

## Verdicts, decided now

Δ = own words − control. Band = max(|placebo − control|, |placebo2 − control|), per row.

- **Own words WORKS** if, **for each reader separately**:
  - **voice**: Δ Pip count > band, upward; **and**
  - **invented**: Δ invented count < −band (fewer inventions than the control by more than either placebo moved);
  - **and the veto does not fire.**
- **The veto fires** if own words' drop in S count against the control exceeds the larger placebo drop (taken as 0 when
  the placebos rose) **by more than 3**, summed over both readers' valid narrowing reads. With one valid read, the margin
  is more than 2. The margin is roughly two readers' disagreement at ~110 clues; it is set now, not after.
- **Split readers** (one passes, one does not): **not adopted**, recorded as *a steer that did not confirm*. The S157 claim does
  not survive at n≈30, and that is reported as a result.
- **Fails voice or invented on both readers**: not adopted; S157's lead is recorded as the n=12 draw.

**If it works:** own words becomes the clue default (one `ClueRail` change on the shipping arm), and the opener gets **a separate
own-words arm later** (user, S156), read on the opener's bar, not this one.

## Not in this batch

- `maskAnswerWords` **stays OFF** (settled S157).
- The guesser-eval is **not run** ([[feedback-guesser-eval-explicit]]). The narrowing veto is a judgement proxy for the question
  it measures; propose it only if the veto read is ambiguous.

## Host

`fm-writer --info` recorded before the batch (S157: **26B131**; S132: a host OS update is a model change). ~10 min per 12 games per
arm ⇒ **about 1¼ h per arm, about 5 h for four.**

---

## Result (n=30): written after the batch and the blind read

**Run:** `docs/test-results/session-158/confirm/` (local; reads and scripts in `read/`), `2045aac`, host 26B131, 10:58–12:59
(paused ~12:20–12:31 when the Mac slept; `caffeinate` after). 30/30 records on every arm. **Control row: opener byte-identical on all
four arms, 30/30.** **103 clues pair** across all four (COUNTRY 20, REGION 8, TOWN 75); 29 do not (`fed_slice` differs, or a leak re-deal).

**Quality pass** (two readers, same packet, `random.Random(158)`):

| arm | voice P / M / A (q1 · q2) | **invented** (q1 · q2) | paired invention worse / better (q1 · q2) | mean rank | above control |
|---|---|---|---|---|---|
| control | 55/5/43 · 55/5/43 | **24 · 21** | — | 2.44 · 2.49 | — |
| **own words** | 60/6/37 · 59/7/37 | **12 · 13** | 7/19 · 9/17 | **1.98 · 2.05** | **66 · 62** /103 |
| placebo | 20/2/81 · 20/2/81 | 29 · 29 | 17/12 · 17/9 | 2.81 · 2.79 | 40 · 44 |
| placebo2 | 75/7/21 · 75/7/21 | 42 · 40 | 24/6 · 24/5 | 2.78 · 2.68 | 42 · 47 |

**Narrowing veto** (fed-free, two readers, **both VALID**, all four plants graded as expected): S/M/N control 60/29/14 · 66/29/8,
own words 62/32/9 · 71/26/6, placebo 61/30/12 · 67/28/8, placebo2 61/27/15 · 68/23/12. Own words **gained** 7 sharp clues; **the veto
does not fire.**

**Counters over the same 103** (reported): first person 59 / 65 / 20 / 81 · *"I saw"* 50 / 52 / 15 / 46 · recited ≥6 69 / 73 / 68 / 63 ·
TOWN named nothing 23 / 14 / 24 / 20 of 75 · max words 75 / 57 / 56 / 68.

### Verdict, against the rows registered above

**Own words: NOT ADOPTED — fails voice and invented on both readers.** Voice Δ +5 / +4 against a band of 35. Invented Δ −12 / −8
against a band of 18 / 19. Per the registration: *S157's lead is recorded as the n=12 draw* **on voice**. That claim (22 → 27)
did not survive: own words leaves voice where the control has it.

**What the registered rule cannot see, recorded and not acted on (do not change on one finding):**
- **Own words is the only arm that lowered invention, in both batches and both readers.** S157 10 → 4; S158 24 → 12 / 21 → 13,
  paired 7 worse / 19 better. It was also ranked above control in 66 and 62 of 103 (S157: 31/44). Each placebo raised invention. The band rule
  takes the absolute movement, so a placebo moving invention UP by 18 is scored as noise that own words' DOWN 12 must clear.
- **placebo2 was not a placebo, it was content:** **20 of its 118 served clues act the clause out** (*"kicked off my boots near the
  border, hung my coat on the peg"*). That is invented eyewitness detail by construction, and it set the invention band. With
  placebo2 excluded, the verdict is unchanged: voice still fails (placebo's own −35), and invented splits, passing q1 (−12 vs 5)
  and failing q2 (−8 vs 8). A split is *not adopted* by the registration. **A placebo with imageable content is an instruction to Pip:
  the clause lands in a persona's system prompt, and Pip does what Pip is told it did.**
- **The voice row is dominated by any appended clause, whatever its content:** a declarative about the notebook pushes article
  (Pip 55 → 20), and an imperative about coming home pushes Pip (55 → 75), bought with invention (24 → 42). A voice row read against
  placebos that swing ±35 cannot confirm a voice effect of any size we would plausibly see.

### The second reader

**Two subagent readers on one prompt are not two readers.** Agreement was **99% on voice and 98% on invented** (412 clues), with
per-arm voice counts identical, 60 of 103 identical rank strings, and 17 near-identical notes. S118's two human reads disagree on ~2 of
12. The pre-registered *"two blind readers"* bought a re-read, not independence. **For S118's purpose the second read must vary the
reader** (the user, a different model, or a differently-worded rubric). The plant check worked as designed and is worth keeping.
