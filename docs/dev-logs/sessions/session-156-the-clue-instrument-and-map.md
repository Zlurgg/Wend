# S156 — the clue instrument and the map (2026-11-17)

> Kickoff: [`session-156-kickoff`](../../plans/archive/session-156-kickoff.md). **Done:** clue rows in `post_batch_check.py`
> (`f50a785`) and the clause map [`clue-prompt-anatomy.md`](../../notes/clue-prompt-anatomy.md) (`307edea`). **No model ran,
> no Kotlin changed, no prompt moved.** **897 tests** (29 `androidApp` + 868 Android-host), **855 Native, 852 JVM, 15
> `generator`, 121 js — every report is S155's (12:11 today); no suite ran this session**, since nothing compiled changed.
> Next: [`session-157-kickoff`](../../plans/archive/session-157-kickoff.md) — **the clue removal screen**.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session"* | §1 the instrument, §2 the map, a fresh-subagent review, §3 its fixes |
| 2 | *"so these fixes were to the clues? … we haven't done the clue refinement using the lessons learned in the opener work?"* | Answered: the fixes were to the instrument and the write-up; the prompt is byte-identical; the refinement is S157 |
| 3 | *"leave it for s157"* | The `capStopDescription` fix deferred to S157, first item |
| 4 | *"commit and show me the recitation sample"* | `f50a785`, `307edea`; ten recited S154 clues, seeded draw (§4) |
| 5 | *"a reciting is fine - if we have b and c"* | **Decided: recitation is not a target.** Clues are judged on Pip's voice (b) and the clue value of the facts (c) |
| 6 | *"say it in your own words … so pip's voice is present in opener and clues (if it works for clues we can back work it into opener)"* | Designed as a four-arm screen for S157 (§5) |

## 1 · The instrument: clue rows, each imported from its owner

One row per text clue, served or not (image rows carry no words and leave first, S108):
- **unit named**: `read_ladder.leak_hit` (the port of `leakRegex`) over `masked_text`, for REGION/COUNTRY names at or below the
  clue's rung, split as `forbiddenAtOrBelow` splits them. A unit above it is resolved (user, S121). **Flag.**
- **recited**: `read_ladder.longest_shared_run ≥ 6`, carried.md's definition. **Reported only.**
- **slice cut**: a fed line ending on an abbreviation dot (a single letter, or `St/Mt/Ft/Dr/Ave/Rd/Blvd/Sr/No`, the abbreviations
  that precede a name). **Flagged only when the clue copied the fragment**; `opener_feed_cuts` scans the opener's feed.
- **thin**: `read_thin_clues.THIN_WORDS`. **Reported only** (*do not re-open*).
- **guardrail**: now tagged by surface; curly apostrophes were missed (`I’m`), fixed.

**Validated both ways.** Rung-scoping fixtures on a real record (8/8, including the known-blind demonym and `U.S.`); the six S154
cuts fire and `Jr.`/`etc.` do not; the S123 refusal strings match and four clean sentences do not. **Corpus 0 for unit named is
the rail holding, not a blind row**: raw text names a still-secret unit 0 times in 2,273 clues, and the app's own broader verdict
frames find 0 clue refusals. **S154: 60 text rows · unit named 0 · guardrail 0 · copied a cut 1 · fed a cut 6 · thin 0 ·
recited≥6 COUNTRY 9/14 REGION 3/8 TOWN 26/38** (upper 12/22, on carried.md's 55–60%). S150's opener rows reproduce.

**Measured blind spots:** an abbreviated or demonym unit; a single word of a multi-word unit (*Korea* for South Korea: 13 of 923
upper-rung clues, 10 of them NSW's `South`/`Wales` — an edge case, not tuned).

## 2 · The map

[`clue-prompt-anatomy.md`](../../notes/clue-prompt-anatomy.md), pinned to S154 SF/Mission (`9032888`; `git diff` to HEAD empty on
every clue file). **5 system clauses and 4–7 task clauses per rung, every one INHERITED** from S76's Bonsai read or S107; **none
has been removed, added or alt-tested on Apple** (the reviewer could not falsify it). The Apple baseline since S132 (S133
excluded): TOWN 187 · COUNTRY 62 · REGION 22; **first person 136 / 18 / 1**; **TOWN opens *"I saw"* 119/187 (64%)**; judge
words 8/187 under the ban; max 58 words. *"pick one thing"* was written for a ~20-item menu; the town pool has been 2 since S98.

**Two of S154's three symptoms are the feed.** F1: **`capStopDescription`** (`WikivoyageFetcher.kt:1364`) still splits on the
pre-S107 `[^.!?]*[.!?]+|\S+$`, cutting town clue bullets **and opener menu lines** (*"part of U."*, *"the city of St."*, *"in
Washington, D."*). S150+: 119 of 544 opener feeds carry a cut, **clumped** (71 are S153's replays): **26 of 149 anchors, 90 of
436 distinct feeds**. Openers copy the fragment 0 times; town clues 8 times corpus-wide. F2: `capAtSentence`'s word-boundary
fallback plus a `" "` join welded *"Spanish-speaking American cuisine"* (a 202-char sentence on a 200 cap), fused by the clue.
Vancouver's garble is a paraphrase of S107's own Iqaluit sentence, **and the scope clause held**.

## 3 · The review, and what it corrected

A fresh subagent ran `check()` on all 3,395 records (no crash) and fact-checked the map. Six defects, all fixed:
1. **`copied_cut` undercounted**: its capital lookahead sat under `re.I`, and a three-word tail missed *"by Harriet F."*. Now a
   case-sensitive capital test on a two-word tail: **8 copies, not 7**. Known miss: *"architect J. It stands…"*.
2. **"The kickoff named the wrong cutter" was false.** `RUNG_SENTENCE_BOUNDARY` (`UpperRung.kt:680`) is unguarded too; it picks
   where an upper window STARTS. S107 fixed `rungSentences`, not it. Uncounted: the row reads line ends.
3. Mask-arm rows without `masked_text` (175, S122–S132) scanned `""`; now the raw text. 39 rows with `rung: None` are unscanned.
4. The guardrail row has no clue/opener positive anywhere; S123's four were verdicts. Said in the docstring.
5. The 22% opener-cut rate was clumped (above).
6. `SENTENCE_RE` misquoted; recitation figures include unserved rows (labelled).

## 4 · The recitation sample, and the decision

Ten of S154's 38 recited clues, `random.Random(156)`, 3 COUNTRY / 2 REGION / 5 TOWN. **Copying is not what goes wrong**: the
longest copy (Utah's scones, 18 words) is the best clue in the sample. What goes wrong beside it is three things: **not Pip**
(the upper-rung clues are reworded encyclopedia, no *I*), **low-value facts** (*"Historic Site of South Korea No. 34 on January
21, 1963"*), and **one clue twice** (the two US games fed the same leading section). **User: recitation is fine if the clue
has Pip's voice and useful facts.** It stays a reported row and is never targeted.

## 5 · The S157 design: "in your own words"

The user asked whether Pip can be told to use the information without repeating it. **It is an ACTION, not a register**
(*voice is an output, never an instruction*, S4), so it is worded as one, with names kept as given (the naming gate and win
discs key on them). Four arms over held openers: **control · −CS2 −CS4** (the duplicated grounding, since only removal shows
whether the stacked grounding causes the copying) · **+own words** · **a same-length placebo** (S119). Risk row: wrong or
invented facts. Back-porting to the opener is a separate arm afterwards.

## 6 · Carried

- `capStopDescription` → `rungSentences` before the screen (user: S157). `RUNG_SENTENCE_BOUNDARY`'s window start, uncounted.
- The word mask (`maskAnswerWords`) is still to settle in this step. The app's paragraphing on a phone. S153–S154's carries.
