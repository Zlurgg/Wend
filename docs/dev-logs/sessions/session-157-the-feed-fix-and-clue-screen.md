# S157 — the feed fix and the clue screen (2026-11-17)

> Kickoff: [`session-157-kickoff`](../../plans/archive/session-157-kickoff.md). **Done:** every feed splitter on `rungSentences`
> (`4868d20`); the four-arm clue screen built and run (`f8731d3`); its result (`e4fb53a`,
> [`session-157-clue-screen`](../../plans/session-157-clue-screen.md)).
> **913 tests** (29 `androidApp` + 884 Android-host), **869 Native, 866 JVM, 15 `generator`, 121 js** — `shared`, `androidApp` and
> `generator` ran today on this session's code; **`game-rules` (12:11) did not run**, nothing in it changed.
> Next: [`session-158-kickoff`](../../plans/archive/session-158-kickoff.md) — the own-words confirm at n≈30.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session"* | §1 the feed fix: the abbreviation fix, run over the corpus before and after |
| 2 | decimal cut → *"Fix it now"* · upper count → *"Refetch, rate-limited"* | §1 the decimal rule; §2 the upper-rung refetch |
| 3 | F2 → *"Keep the long sentence whole"* · splitters → *"Both"* | §2 the overrun, the head fallback, `°`, the window start |
| 4 | *"commit and run the screen here"* | `4868d20`; §3 the arms, seeded clues, the pre-registration, the batch |
| 5 | *"ping me when the batch lands"* · *"how's the batch going?"* | progress from the record count |
| 6 | *"I think you'd need very niche knowledge to know that was the answer from the district name"* | **Siam is not a leak** ⇒ the word mask's only cover was wrong; `maskAnswerWords` stays OFF |
| 7 | *"fresh session close this one here"* | this close |

## 1 · The stop cap (F1), and the decimal nobody had counted

`StopCapCorpusRead` (new) ran the REAL `capStopDescription` over every raw description the records kept: **3,173 records, 13,580
distinct descriptions, 2,777 over the 500-char budget**, once before the change and once after. Routing it through `rungSentences`
took fragments ending on an abbreviation **134 → 0**. The diff showed a second false terminator in the same function: **a decimal
point**, *"It covers an areas of 16."*, **103** capped descriptions, as common as the abbreviation and never counted. `rungSentences`
now skips digit-dot-digit: **103 → 0**. Together **472 descriptions change** (438 longer, 34 shorter — a trailing fragment whose
sentence no longer fits drops out whole), and **271 of 544 S150+ opener feeds (76 of 149 anchors)** would get a different menu, so
no pre-S157 batch is a baseline for either surface. Pinned by St. Ursula, Burrows Park and Festningen, real records with their
`before` measured by the read.

## 2 · The upper rungs: window start and F2, counted on today's articles

`UpperSplitCorpusRead` (new) fetched today's article for each served unit (**143 of 150** resolve without the IsPartOf walk; 268
requests at 1/s, cached) and ran every (section, window) and every recorded town's seed.
- **Window start:** 13 of 926 disagreements with `rungSentences`, but only ~3 real mid-sentence starts (*"e.g."* ×2, *"Northern U.S.
  winters."*). **Most were `rungSentences` wrong**: S107's single letter read the `C` of *"35 °C."* as an initial. A letter after `°`
  is now a unit, and the window start keys on `rungSentences`' sentence ends.
- **F2 was not one instance: 81 of 1,476 windows fed a word-cut fragment, 148 of 651 whole-rung feeds (23%)**, clumped on 34 units.
  The fix (user): the stop cap's own rule, bounded — the first sentence whole up to 2× the section cap, else the section's head
  window. **After: 2 windows (bullet lists with no terminator), 0 feeds.** Median slice 705 → 718 chars; the 900 total is hard.
- **The fresh review caught a regression in the first draft**: the window search keyed on the NEXT span's start opened mid-word
  before an unterminated tail; also an oracle mismatch after `°` and a total that could overrun 900. All fixed and pinned.

## 3 · The clue screen

`ClueRail` on `ArmRails` picks the clue system prompt; three arms derived from the process arm. **A seeded arm now seeds its clues**
(before S157 every clue on a `seeded-*` arm was an independent draw — no clue A/B had ever been paired on the seed). Pre-registered
before the batch. 12 fresh anchors × 4 arms, **opener byte-identical 12/12**, 44 clues paired. Blind read by a fresh subagent:

| arm | voice P/M/A | invented | mean rank | above control |
|---|---|---|---|---|
| control | 22/7/15 | 10 | 2.27 | — |
| −CS2 −CS4 | 18/12/14 | **28** | 3.30 | 10/44 |
| **own words** | **27**/2/15 | **4** | **1.68** | **31/44** |
| placebo | 12/7/25 | 16 | 2.75 | 15/44 |

- **−CS2 −CS4 REJECTED**: its lower recitation (20 vs 27) was bought with invention, the registered risk row. CS2/CS4 → REMOVED-LB.
- **own words** led every human row, but **fact value saturated (40/44 U on every arm)**, so the registered *both axes* bar is not
  met; recitation rose 27 → 34 (not a target). **A steer to an n≈30 confirm.** The placebo was not neutral.
- **The word mask:** one cover in the batch, *Siam* (Bangkok/Siam Square). **User: not a leak** ⇒ a wrong cover ⇒ **stays OFF**.
  `post_batch_check.py` FAILs the same word, a false fail.

## 4 · What it adds to the deliverable

- **A fix to a splitter surfaces the next false terminator** — the decimal was found only by diffing the real function's output over
  the corpus, not by reading the code. And a count of **one instance** (F2) was 23% of feeds once anyone counted.
- **A seeded arm that seeds one stage is unseeded downstream.** The opener was paired since S113; the clues never were.
- **The duplicated grounding is load-bearing on Apple**: the first clue clause with an Apple verdict, and it is the opposite of the
  opener's S153 result for its duplicates (inert one at a time there, tripled invention composed here).

## 5 · Carried

- The own-words confirm (S158): a fact-value row that discriminates, a second placebo, two blind readers.
- `post_batch_check.py`'s answer-word false fail on unresolvable district words. The app's paragraphing on a phone (S155).
