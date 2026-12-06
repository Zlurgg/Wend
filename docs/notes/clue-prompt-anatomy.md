# Clue prompt anatomy — every clause of the shipping clue prompts, and what earned it

> **Built at S156**, step 2 of the clue arc ([`session-156-kickoff`](../plans/archive/session-156-kickoff.md)): the clue-side twin of
> [`prompt-anatomy.md`](prompt-anatomy.md), which mapped the opener at S152. Same status key, same columns.
>
> **The short answer.** The clue prompts are **5 system clauses and 4–7 task clauses per rung**, and **every one of them is
> INHERITED**: S76's Bonsai read (`read_clues.py`), ported byte-exact at S97–S100, plus one S107 clause added on Bonsai. **No
> clue clause has ever been removed, added or alt-tested on Apple.** S114 took the only Apple clue baseline and deliberately
> did not run its planned bracket (*"it would measure the wrong variable"*); S126's `seam` was a FEED arm; S133's strong arm
> reused these prompts on another model. So the removal queue in [§5](#5--the-removal-queue-proposed-for-s157) is the whole
> prompt, ranked, not a residue.
>
> **And two of S154's three clue symptoms are not the prompt.** *"part of U."* is a FEED cut in `capStopDescription`, which
> never got S107's abbreviation fix (§4, F1); the garbled US country clue is a FEED weld from `capAtSentence`'s word-boundary
> fallback (F2). Only the recited figures are plausibly the prompt's, and recitation's cost is still the open half.
> **Both FIXED at S157** (§4): every splitter now uses `rungSentences`, which also learned the decimal point and the degree
> sign. Stop cap: abbreviation fragments 134 → 0, decimal 103 → 0 of 2,777 capped descriptions. Upper rungs: welded feeds
> 148 → 0 of 651. **The opener's menu moved too** (271 of 544 S150+ feeds), so no pre-S157 batch is a baseline for either surface.

## 0 · What ships, and the record it is pinned to

**The call:** `GameSession.generateRungClue` → `narrator.clue(CLUE_SYSTEM_V1, clueUserMessageFor(kind, pool), seed = seedBase + n)`
(`GameSession.kt:2301`). Apple receives `system` as `LanguageModelSession(instructions:)` and `user` as the prompt, fresh per call
(`AppleNarrator.swift:129`). **The decoder is the opener's** (seeded top-k 20, temperature 0.5, from `ArmRails`), capped at
`CLUE_MAX_TOKENS = 200` (`PlaceNarrator.kt:51`).
- **System:** `BonsaiPrompts.CLUE_SYSTEM_V1`, one string for all three rungs.
- **Task:** `clueTaskFor(kind)` (`GameSession.kt:738`): `CLUE_TASK_COUNTRY_V3`, `CLUE_TASK_REGION_V2`, `CLUE_TASK_TOWN_V1`.
- **Heading:** `clueHeadingFor(kind)`: `ABOUT_THE_COUNTRY`, `ABOUT_THIS_CORNER`, `SAW_AND_DID` (`Prompts.kt`).
- **Shape:** TOWN is `buildClueUserMessage` (heading, `- name — description` bullets, blank line, task); the upper rungs are
  `buildUpperRungClueUserMessage` (heading, one prose slice, blank line, task).

**Pinned to:** `docs/test-results/session-154/batch/game-20261117-110008-san-francisco-mission.json` (`git_commit 9032888`, Apple,
macOS 27.2.1 host). `fed_slice` **is** the user message (`fedSlice = userMsg`, S132). `git diff 9032888 HEAD` on `BonsaiPrompts.kt`,
`Prompts.kt`, `UpperRung.kt`, `GameSession.kt` and `WikivoyageFetcher.kt` is empty: **this is the shipping text.**

### The assembled prompts (SF/Mission, verbatim; the output follows each)

**System (all rungs):**
```
You are Pip. You really go out into the world, then come home and jot it down — never "imagined" or "dreamed". You were there.

Stay to what you were given below. Name real things from it; never invent dishes, signs, prices, or history. Never judge a thing ("lovely", "amazing", "the best").
```

**TOWN:**
```
Things you saw and did today:
- Pink Triangle Park — The Pink Triangle Park is a triangle-shaped mini-park located in the Castro District of San Francisco, California. The park is less than 4,000 square feet (370 m2) and faces Market Street with 17th Street to its back. The park sits directly above the Castro Street Station of Muni Metro, across from Harvey Milk Plaza.
- Precita Eyes Murals — Can be found all around the Mission neighborhood, especially on 24th Street, east of Mission Street.

Using only the details below, pick one thing and write a sentence or two about what you saw — real specifics, no invented details, no generic scene-setting. Never write the name of the town. Then stop.
```
> *Pink Triangle Park faces Market Street with 17th Street to its back. It sits directly above the Castro Street Station of Muni
> Metro, across from Harvey Milk Plaza.* (recited 15 words; no Pip, no *I*)

**COUNTRY** (the slice abridged to its weld):
```
A little about the country you were in:
The Great Plains are dry, flat and grassy, … some also offer Spanish-language signs and information, particularly in areas with large Spanish-speaking American cuisine is far more than the McDonald's-and-Coca-Cola monolith … excellent camping spots.

Using only the details below, write a sentence or two — real specifics, no invented details, no generic scene-setting. Never write the name of the country, the region, or the town. Never state of the country what belongs to one place inside it. Then stop.
```
> *The dry, flat grassy land turns into desert in the Far West and Mediterranean along the coast. Public facilities offer
> information in English, some with Spanish-language signs in areas with large Spanish-speaking cuisine.* (the weld, fused)

**REGION:** as COUNTRY, heading *"A little about this corner of the country:"*, the ban *"the region or the town"*, the scope
clause worded to the region.

## 1 · The status key

As [`prompt-anatomy.md` §1](prompt-anatomy.md#1--the-status-key): **REMOVED-LB · SCREENED · ADDED · ALT-TESTED · INHERITED ·
UNTRACED · INVARIANT.** Sizing: **n=12 steers, n≈30 concludes**; two human reads of one batch disagree on ~2 of 12.

**The Apple baseline these rows cite** (all Apple clue text since the S132 host change, S133's three-arm session excluded;
the prompt did not move in that span): **TOWN 187 · COUNTRY 62 · REGION 22.** First person TOWN **136/187**, COUNTRY **18/62**,
REGION **1/22**. Opens *"I saw"*: TOWN **119/187 (64%)**. Judge words (*lovely/amazing/the best/beautiful/stunning/…*): TOWN
**8/187**, COUNTRY 1, REGION 0. Median words 30 / 33.5 / 27.5, max 58. Recitation ≥6 words on S154: **COUNTRY 9/14, REGION
3/8, TOWN 26/38** (`post_batch_check.py`; every text row, served and unserved, since the web serves both).

## 2 · The system prompt, in order

| # | clause (verbatim) | the job it does | evidence: session · **model** | Apple status | what removing it risks |
|---|---|---|---|---|---|
| CS1 | *You are Pip. You really go out into the world, then come home and jot it down — never "imagined" or "dreamed". You were there.* | the conceit | the premise | **INVARIANT** | — |
| CS2 | *Stay to what you were given below.* | grounding | S76 · **Bonsai**; **S157 Apple: removed with CS4, invention 10 → 28 of 44** | **REMOVED-LB** (composed, S157) | **a duplicate**: the task's *"Using only the details below"* and *"no invented details"* carry the same job (S153: a duplicate is inert alone because its twin carries it) |
| CS3 | *Name real things from it;* | naming → the town gate | S76 · **Bonsai**; `MIN_CLUE_NAMED = 1` keys on it at TOWN | **INHERITED** | named-nothing ↑ → more retries → more thin clues (S126: *a retried clue is ~3× as likely to be thin*). The one system clause a GATE depends on |
| CS4 | *never invent dishes, signs, prices, or history.* | anti-invention, by enumeration | S76 · **Bonsai**; **S157 Apple: see CS2** | **REMOVED-LB** (composed, S157) | duplicate of *"no invented details"*. **S114, Apple: a fabricated sign shipped anyway**, so it does not bind alone |
| CS5 | *Never judge a thing ("lovely", "amazing", "the best").* | verdict-word ban | S76 · **Bonsai**. **S97's own note names it the first subtraction to try:** S86 removed the same ban from the opener on Bonsai (0/60, and it made fed lines reading *"one of the best…"* look unusable) | **INHERITED** | judge words. Baseline **with** the ban: 8/187 TOWN |

## 3 · The user message, in order

### 3a · Heading (per rung)

| # | clause | job | evidence | Apple status | risk |
|---|---|---|---|---|---|
| H-T | *Things you saw and did today:* | frame the bullets as Pip's day | S76/S97 · **Bonsai**, byte-exact with the opener's | **INHERITED** | the frame; with T3 it is the likely source of the **64% "I saw"** opening (a heading steers vocabulary, S118) |
| H-C | *A little about the country you were in:* | frame the slice | S100 · **Bonsai** (`read_clues.py`) | **INHERITED** | S107: the block's *about the country* contract is what invites the wrong-unit scope (fixed in the task, not here) |
| H-R | *A little about this corner of the country:* | frame the slice | S100 · **Bonsai** | **INHERITED** | as H-C |

S119's placebo pass (opener, Apple): **a heading's words did nothing, its structural split did everything.** If a heading arm is
ever run, bracket it with two same-length placebos.

### 3b · The feed (not prose we wrote, but its cutters are ours) — see §4 for the defects

TOWN: `CLUE_POOL_SIZE = 2` items, each `name — capStopDescription(description)` (≤500 chars / 3 sentences). Upper rungs: one
slice, `RUNG_SECTION_CAPS` Eat 340 / Climate 220 / Talk 200 / Understand 320, total `RUNG_CONTEXT_CAP = 900`, rotated over
`MAX_SECTION_WINDOWS = 3` windows (S101/S102), each section cut by `capAtSentence`.

### 3c · The task (per rung; the clauses in order)

| # | clause | rungs | job | evidence | Apple status | risk |
|---|---|---|---|---|---|---|
| T1 | *Using only the details below,* | all | grounding rail, part 1 | S76 · **Bonsai**: the rail that *"kills the confabulation and the vagueness at once"* | **INHERITED** | invention. **Note: it sits AFTER the details**, so *below* points at nothing (S123: a system prompt and its user message can disagree). It is S76's order byte-exact and Apple grounds anyway (recitation 63%), so this is an observation, not a defect |
| T2 | *pick one thing* | TOWN | stop a tour-dump of the menu | S76 · **Bonsai**, against a menu of ~20 | **INHERITED** | **its premise moved:** the town pool has been `CLUE_POOL_SIZE = 2` since S98's deal. S99 dropped this clause from the country task for exactly that reason (*"the pool is one or two items … there is nothing here to dump"*) |
| T3 | *and write a sentence or two about what you saw* (TOWN) · *write a sentence or two* (upper) | all | length bound + register. TOWN: the narrate-the-thing frame | S76 · **Bonsai**: *"point at this place"* invented origin myths; *"write what you saw there"* narrated faithfully ([[project-clue-task-framing-steers-confab]]). Upper: S100 removed S99's *"what it was like to be there"* (it invited scene-setting) | **INHERITED** | TOWN: origin confabulation, the reason it exists. **It does double duty**: the likely source of 64% *"I saw"* openings. A reword arm, not a removal |
| T4 | *— real specifics, no invented details, no generic scene-setting.* | all | grounding rail, part 2 | S76 · **Bonsai** | **INHERITED** | invention and mush. With T1, CS2 and CS4 this is **four grounding clauses**: whether their composed pressure is what drives 55–68% recitation is untested |
| T5 | *Never write the name of the town.* · *…of the country, the region, or the town.* · *…of the region or the town.* | per rung | the leak rule, scoped as `forbiddenAtOrBelow` | S97/S100 | **INVARIANT** | — (the rail refuses a leaking attempt; corpus raw text names a still-secret unit **0** times, S156) |
| T6 | *Never state of the country / region what belongs to one place inside it.* | COUNTRY, REGION | the wrong-unit scope | **ADDED at S107 on Bonsai**, four sightings in three batches | **INHERITED** | Iqaluit's 12 °C stated of Canada. **One Apple sighting of it holding** (S154 Vancouver: *"the capital of the northern area"*), n=1 |
| T7 | *Then stop.* | all | termination | S76 · **Bonsai** | **INHERITED** | runaway / list mode. S119 saw a 164-word list-mode clue on Apple before the seeded default; since S132 the max is **58 words**, and `CLUE_MAX_TOKENS` bounds it too |

## 4 · The parts that are not prose

| part | value | evidence | status |
|---|---|---|---|
| `CLUE_MAX_TOKENS` | 200 | Bonsai budget | **INHERITED** — a constant is a rail too (S112); Apple's max since S132 is 58 words, so it has not been reached |
| `MIN_CLUE_NAMED` / `CLUE_GENERATIONS_MAX` | 1 / 2 | S97; S126 found the thin clue **is** this gate's reject | settled ([`settled.md`](settled.md)); thin is *do not re-open* |
| leak refusal | `forbiddenAtOrBelow` + `typedForbidden` | S97/S102/S106 | the invariant |
| decoder | seeded top-k 20, T 0.5 | S117/S121, on the opener | shared with the opener; never measured on clues separately |

**F1 — the stop-description cut (feed defect, measured S156).** `capStopDescription` (`WikivoyageFetcher.kt:1364`) splits on
`SENTENCE_RE = [^.!?]*[.!?]+|\S+$`, the pattern S107 replaced in `UpperRung.kt` because *a dotted abbreviation is not a sentence end*.
It never got the fix. It cuts **town clue bullets AND opener menu lines**: *"designated as part of U."*, *"the city of St."*,
*"in Washington, D."* (in a Washington D.C. game). **S150+: 119 of 544 opener feeds and 6 of 79 town clue feeds carry a cut line — but the
opener figure is clumped** (71 of the 119 are S153's arms replayed over one anchor set): **26 of 149 distinct anchors (17%),
90 of 436 distinct feeds.** Picked openers copy the fragment **0** times (188 cut lines S140+); town clues copied it **8** times corpus-wide: *"part of U."* ×4 (one Lombard Street listing, four SF games), *"Trinity
Lavra of St."*, *"philanthropist Kate S."* ×2, *"Harriet F."*; and at least one the counter cannot see (Oulu, Bonsai: *"architect
J. It stands…"*, a copy followed by a new sentence reads as completed).
**The kickoff named a different site, and both are live.** `RUNG_SENTENCE_BOUNDARY` (`UpperRung.kt:680`, `[.!?]\s+`, no
abbreviation guard) picks where an upper-rung WINDOW STARTS in `sliceWindow`, so a window can open just after `St. ` or
`U.S. `; S107's fix went into `rungSentences` (the cap), not here. `slice_cuts` reads line ENDS and cannot see a bad window
start; it is uncounted. The SF/Mission *"part of U."* itself is `capStopDescription`'s. The fix is a deterministic
transform (route `capStopDescription` through `rungSentences`), so *a deterministic transform needs no batch*: run the real
function over the corpus for its input effect.

**F1 FIXED at S157**, with the real function over every raw description in the record (`StopCapCorpusRead`, 3,173 records,
13,580 distinct descriptions, 2,777 over the 500-char budget): `capStopDescription` → `rungSentences`. **472 change**, 438 longer
and 34 shorter (a trailing fragment whose sentence no longer fits drops out whole). Fragments ending on an abbreviation **134 → 0**.
**A second defect surfaced in the diff:** a DECIMAL POINT was also a sentence end (*"It covers an areas of 16."*, *"$21,435."*),
**103** capped descriptions, as common as the abbreviation and never counted; `rungSentences` now skips digit-dot-digit, **103 → 0**.
From S150 on, **271 of 544 recorded opener feeds and 76 of 149 anchors** would get a different menu, mostly near-pin lines.
The window start (`RUNG_SENTENCE_BOUNDARY`) was counted on today's articles (below) and **routed through `rungSentences` too**:
3 real mid-sentence starts in 926 (*"e.g."* ×2, *"Northern U.S. winters."*); most of its 13 disagreements were `rungSentences`
itself wrong — S107's single letter read the `C` of *"35 °C."* as an initial and merged every Climate sentence ending on a
temperature. A letter after `°` is now a unit.

**F2 — the section weld (feed defect; ONE instance at S156, 23% of feeds when counted at S157).** When a section's first sentence overruns its cap, `capAtSentence` falls
back to a word-boundary cut with no terminal punctuation, and the next section is joined on with `" "`: *"areas with large
Spanish-speaking **American cuisine** is far more…"*. The clue fused it (*"Spanish-speaking cuisine"*). `read_ladder.weld_suspects`
cannot see this shape (a space sits in the weld). Not yet counted: it needs the section boundaries, which the record does not keep.
**Counted and FIXED at S157** (`UpperSplitCorpusRead`): today's articles for the 143 of 150 served units that resolve without the
IsPartOf walk, every (section, window) and every recorded town's seed. **81 of 1,476 section windows fed a word-cut fragment, and
148 of 651 whole-rung feeds (23%) carried one, clumped on 34 units** — one long opening sentence fires on every game in its unit.
Fix (user, S157): the stop cap's own rule, bounded — the first sentence is kept whole up to **2× the section cap**, and a later
window that cannot fit even that reads the section HEAD. **After: 2 windows (bullet lists with no terminator), 0 feeds.** Median
whole-rung slice 705 → 718 chars; the 900 total holds (max 899); the longest section fed is 1.77× its cap. *Today's text, not the
recorded games' — the articles move.*

## 5 · The removal queue, proposed for S157

> **S157 screen (n=12): −CS2 −CS4 REJECTED** (invention 10 → 28); **+own words led every human row but saturated fact value**
> (invention 10 → 4, Pip voice 22 → 27, ranked above control 31/44) — a steer to an n≈30 confirm. Record:
> [`session-157-clue-screen`](../plans/session-157-clue-screen.md).

Ranked by how weak the clause's Apple evidence is against how much it could be costing. **Each pre-registers the row its win
could be bought with** (CLAUDE.md, S121). Replay is within-opener only (S133); the clue prompt is in every record, so each arm
runs through `fm-writer` against held openers. **Clear removals with a COMPOSED arm** too (S153), since three of these are
duplicates.

| rank | arm | why first | primary row | the row it could buy its win with |
|---|---|---|---|---|
| 1 | **−CS5** (judge ban) | S97 named it; S86 measured the twin harmful | judge words (8/187 with the ban) | none expected; read the human axis for gush |
| 2 | **−T2** (*pick one thing*) | its premise (a 20-item menu) is gone | named = 2 (both items in one clue) | recitation ↑, length ↑ |
| 3 | **−CS2 −CS4** (the duplicated grounding) | duplicates of T1/T4; CS4 already fails alone (S114) | invention, by the human read | recitation, either direction |
| 4 | **T3 reword** (keep narrate-the-thing, lose *"saw"*) | 64% one opening | *"I saw"* openings | origin confabulation (S76's reason for T3) |
| 5 | **−T7** (*Then stop*) | a cap backs it up | max words, ends clean | a runaway costs a clue, not a game |
| — | **kept, not queued** | CS1, T5 (invariants); CS3 (the gate keys on it); T6 (one Apple sighting holding, Bonsai-earned) | | |

**Recitation is not a removal target on its own.** The open half is whether it matters (carried.md), and that is the user's
call before anyone tunes for it: the Pink Triangle clue above is grounded, correct and not Pip.
