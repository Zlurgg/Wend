# S159 — own words on invention alone: pre-registration (written before the batch)

> Kickoff: [`session-159-kickoff`](archive/session-159-kickoff.md). The confirm it follows: [`session-158-own-words-confirm`](session-158-own-words-confirm.md)
> (n=30: not adopted on its registered rule; **the only arm to lower invention in both batches and on both readers**, 24 → 12 / 21 → 13).
> **n≈30 on fresh anchors.** Runs on the S157 feed with S157's seeded clues, same as S158.

## The question

**Does *"Tell it in your own words, keeping names as given."* lower invented facts past a placebo band set by placebos that work?**
Invention is the **one** verdict row. Voice is dropped as a verdict, because any appended clause swings it ±35 (S158) and no plausible
effect clears that. Voice is still read and reported.

## The arms (only the clue SYSTEM prompt varies; `ClueRail`)

| arm (`wend-gen --arm`) | clue system prompt |
|---|---|
| `seeded-default-joined-past-trim-onway` (**control**) | `CLUE_SYSTEM_V1`, byte-exact |
| `…-clue-ownwords` | V1 + *"Tell it in your own words, keeping names as given."* |
| `…-clue-placebo` | V1 + *"It goes in the notebook along with all the others."* (S157, declarative) |
| `…-clue-placebo3` (**new**) | V1 + *"Accept that every prime past two is an odd number."* (imperative) |

All three added clauses are 50 characters and sit in the same slot. `ClueArmsTest` pins the length and the slot, and the negative invariant
now covers three placebos and two more words (*recall*, *remember*). **placebo2 (*"Kick off your boots…"*) is retired**: Pip acted it out in
20 of 118 clues (S158).

**How placebo3 was chosen.** Three drafts were checked against S158's lesson (*an imageable clause in a persona's prompt is something Pip does*):

- *"Recall that every prime past two is an odd number."* Rejected: there is nothing to see, but *Recall* invites Pip to reach into memory,
  and memory is the very thing the invention row measures.
- *"Keep in mind that every prime above two is an odd."* Rejected: ungrammatical, and *keep in mind* drifts back toward memory.
- ***"Accept that every prime past two is an odd number."*** Chosen. It is an imperative, like own words, built on a mental verb that
  permits nothing. Its content is abstract arithmetic, so Pip cannot perform it or see it, and it says nothing about the writing.

**Pairing** is S158's, unchanged. Run one fresh `wend-gen --n 30` on the control. Each subject then replays that `ab-anchors.json`, with
the control's `itinerary-context.json` copied in. **The control row is read first: the opener must be byte-identical on all four arms.**
Any anchor where it differs is dropped and named. Clues pair on (anchor, rung, `fed_slice`) across all four arms, and every unpaired
clue is counted.

## Before any number: the VOID row for placebos

A placebo is **void** if its content words appear in more than **5 percentage points more** of its served clues than the same grep matches
on the control's served clues. "Served" means every non-empty clue the arm wrote, paired or not, because acting the clause out is a
property of the arm. The excess over the control is used because a content word can occur naturally in a feed.

| placebo | grep (case-insensitive, word-bounded) |
|---|---|
| placebo (notebook) | `\bnotebooks?\b` |
| placebo3 (primes) | `\bprimes?\b\|\bodd\b` |

A void placebo's numbers are reported, but they do not set the band. **If both placebos are void, there is no band and no verdict.** That
gets reported as a failed instrument (S117), and the clue side stays on V1 as the kickoff's *if it fails*.

## The verdict row: invented, per clue, blind to arm

*Is there a fact in the clue that is not in its `fed_slice`, or a feed fact that was changed?* It is graded 0/1 with a note. A weld across
listings or a small swap (*School St* for *Fisk St*) counts.

### Two readers, varied on model AND rubric (user, S159)

S158's two subagents shared a model and a prompt, and they agreed 99% / 98%: that was one reader. Here the second reader differs on both
model and method.

- **q1: the default model, S158's rubric**, unchanged (voice P/M/A, invented 0/1 with a note, rank), so it stays comparable with S158.
- **q2: Sonnet (`Agent` with `model: sonnet`), a reworded rubric that decomposes each clue into claims.** For each clue, list every
  factual claim it makes. Mark each claim *supported* (stated in the source), *altered* (in the source but changed: a name, number,
  place, or two items merged) or *absent* (not in the source). The clue is invented = 1 if any claim is altered or absent. The reader
  is not shown voice or rank, and is not told the word "invented".

Both readers get the same shuffled packet (`random.Random(159)`), with no key, no counters and no access to the repo or the records.

**Independence check, pre-registered:** per-clue agreement on invented **over 95% ⇒ the two are reported as ONE read**. One read cannot
adopt anything: a pass on it is recorded as a single-reader pass, and the decision goes to the user.

## The band, and the verdict

Δ = own words − control, the invented count over paired clues, per reader.

- **Band (absolute, RULES; user, S159):** band = max |placebo − control| over the placebos that are **not void**. This is S158's rule.
- **Own words WORKS** if, **on each reader separately**, Δ < −band, **and the narrowing veto does not fire**, and the readers pass the
  independence check.
- **Split readers ⇒ not adopted**, recorded as a steer that did not confirm.
- **Fails on both ⇒ not adopted.** The clue side closes on V1, and *~1 in 5 V1 clues invents a fact* goes on record as what V1 costs.

**The signed alternative, reported beside it, decides nothing:** band_signed = max(0, max(control − placebo)) over the non-void placebos,
i.e. only a placebo that *lowered* invention counts toward the band. It is reported because S158's absolute band scored a placebo moving
invention UP by 18 as noise that own words' DOWN 12 had to clear. **The absolute rule was chosen before the batch** (user), because
switching to the signed rule after S158 nearly passed under it is what pre-registration exists to stop.

## The veto row: narrowing (carried from S158 as registered)

The fed-free packet (clue text + rung + what the player knows) gets two planted rows, the same plants as S158. Per clue, **S** (narrows
to one place or a handful at this rung) / **M** / **N**. **n1 is the default model and n2 is Sonnet**, on the same narrowing prompt. A
misgraded plant voids that reader's narrowing read. **The veto fires** if own words' drop in S count against the control exceeds the
larger drop among the non-void placebos (0 if they rose) **by more than 3**, summed over both valid reads, or by more than 2 with one
valid read.

## Reported, not verdict rows

Voice (q1), rank, mean rank, above-control, paired invention worse/better per arm, and `post_batch_check.py` counters (first person,
*"I saw"*, recited ≥6, TOWN named nothing, max words; *Siam* is a known false fail). The placebo grep on **own words and the control**
too, as a check that the grep isn't picking up a feed word.

## Host and run

`fm-writer --info` recorded first (S158: 26B131). Four arms at **~27 min each, about 1h50 in all.** Run the batch under
`caffeinate -is -w <runner pid>` with the lid open. Out: `docs/test-results/session-159/confirm/` (local).

---

## Result (n=30): written after the batch and the blind read

**Run:** `docs/test-results/session-159/confirm/` (local; scripts and reads in `read/`), `1f0579a`, host 26B131, 13:54–16:00, on AC
under `caffeinate`, with no sleep. 30/30 records on every arm, every arm exit 0. **Control row: opener byte-identical on all four arms,
30/30.** **102 clues pair** across all four (COUNTRY 19, REGION 4, TOWN 79); 20 do not.

**Void row: both placebos VALID.** The notebook grep matched 0 served clues on every arm. `prime|odd` matched 1 clue on control, own
words and placebo3 alike (excess +0.0%). Neither clause was acted out, so both set the band.

| arm | invented q1 · q2 | paired worse / better vs control (q1 · q2) | voice P/M/A (q1) |
|---|---|---|---|
| control | **21 · 19** | — | 59/1/42 |
| **own words** | **16 · 15** | 9/14 · 11/15 | 66/0/36 |
| placebo (notebook) | 28 · 31 | 17/10 · 19/7 | 27/3/72 |
| placebo3 (primes) | 19 · 24 | 8/10 · 12/7 | 61/2/39 |

**Independence: 90.4%** agreement on invented over 408 clues (q1 the default model on S158's rubric, q2 Sonnet on the claim rubric), so
the two are **independent reads**. S158's same-model, same-prompt pair agreed 98%. **q2 deviated from its method:** it abbreviated the
claim lists to the claim that triggered the flag, instead of listing every claim. Its 0/1 flag, the registered output, is intact and
carries a concrete note on each of its 89 flags.

**Narrowing veto:** both reads are VALID, with all four plants graded as expected. S counts: control 67 · 63, own words 74 · 72, placebo
69 · 57, placebo3 72 · 66. Own words **gained** 16 sharp clues summed over the two reads, so **the veto does not fire.**

### Verdict, against the rows registered above

**Own words: NOT ADOPTED. It fails invention on both readers.** q1 Δ −5 against a band of 7; q2 Δ −4 against a band of 12. Both bands
are set by the notebook placebo, which raised invention. **The signed alternative passes on both** (bands 2 and 0). It was registered
as deciding nothing, and that rule holds. Per the kickoff, **the clue side closes on V1.**

**What V1 costs, on record:** **21 and 19 of 102** control clues invent a fact on the two independent readers, **about 1 in 5**, the same
rate as S158 (24 · 21 of 103).

### Recorded, not acted on

- **The direction is stable and the size is not.** Own words lowered invention in all three batches and on all five reads (S157 10 → 4;
  S158 24 → 12 · 21 → 13; S159 21 → 16 · 19 → 15). But S159's step is under half of S158's, and it sits inside the movement of a clause
  that means nothing.
- **Placebos mostly raise invention.** 8 of the 9 placebo reads across three batches moved it up (S157 notebook 10 → 16; S158 notebook
  24 → 29 and boots 24 → 42; S159 notebook 21 → 28 · 19 → 31, primes 19 → 24 on q2). The one exception is primes on q1, 21 → 19.
  Appending a clause to V1's system prompt tends to cost grounding, and own words is the one clause that hasn't. That is a finding
  about V1's tail slot, not a case for own words.
- **The notebook clause pushes article voice again** (Pip 59 → 27). Primes leaves voice near the control (61), so the voice swing is
  the clause's content, not the act of appending one.
