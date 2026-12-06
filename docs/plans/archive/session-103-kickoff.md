# S103 kickoff — three instrument fixes, then the image channel. Paste this to start.

> **S102 built the rail and the rotation ceiling and read two device batches. The fixes held — and the
> batch produced a finding that outranks both of them.**
>
> Read: [`session-102`](../../dev-logs/sessions/session-102-the-rail-and-the-ceiling.md) · evidence:
> [`session-102/clue-only`](../../test-results/session-102/clue-only) (before) and
> [`clue-only-rail`](../../test-results/session-102/clue-only-rail) (after).

---

## 0. FIRST — three instrument defects, all introduced in S102, all cheap

**None of these is optional and none is a design question.** Each one makes a row of the next batch's
read either wrong or uncomputable, and all three were found by reading a batch rather than by testing.
Do them before anything else; together they are well under an hour.

| # | defect | why it blocks |
|---|---|---|
| 1 | **`typedForbidden` never reaches the record** | *Did the rail widening fire* is **unverifiable offline**. The rung's capital and currency are fetched, excised and forbidden — and leave no trace. Third time this class of hole was dug in one session; the other two were `fed_slice` and the rotation fields |
| 2 | **the weld row over-reports** | It read *2/16 reached the player* when the truth is **0**: Andorra's `II` is *World War II*, Fox Glacier's `th` is a quoted phonetic. Add Roman numerals and quoted single/double letters to `SHORT_WORDS`, or require the token to be adjacent to a capitalised word |
| 3 | **the rotation-distinctness warning judges the wrong key** | It printed *"United States: ⚠ ONLY 2 distinct of 3"* while the feeds differed. It compares `(lead, leadWindow)`; the slice is now decided by **five** windows. Compare the `fed_slice` strings, or record every window |

**Defect 3 has a real half underneath the wrong one.** Pittsburgh and Chicago both drew `Climate+1`,
opened on the same source sentence and produced the same falsehood (*"the Mediterranean coast"* of the
USA). **The leader dominates even when the tail differs**, so a leader collision is worth warning about
— just not as "the same slice".

---

## 1. The finding this session has to sit with

Batch two produced three leaks by definition and **not one is catchable by anything S102 built**:

- **Pennsylvania:** *"the candy company headquartered in the eponymous town of **Hershey**"*
- **USA:** *"in major urban centers like **New York**"*
- **Saudi Arabia:** *"the **Kaaba** is generally seen as a vast desert expanse with scattered oil wells"*

None is a capital, a currency or a neighbour. ⇒ **THE CHAIN HOLE CANNOT BE CLOSED BY ENUMERATION.** The
unit's own article names the unit's famous things, and for every class we enumerate the article supplies
another. P36 and P38 were worth adding because they were *measured*; adding P47, then P1376, then a
brand list is a treadmill.

**Do not open this in S103.** It is a design question, not a patch, and the options are not obvious —
a model-side check, a fame threshold from Wikidata sitelink counts, accepting it under *derive, don't
hand*, or deciding the upper rungs tolerate it because the player has not earned the unit yet. It wants
its own session with a probe in front of it ([[feedback-probe-the-data-before-picking-the-fix]] in
spirit: S96 went against three of four recommended fixes, every time because ten minutes of probing
changed the question). **Name it in the S104 slot and leave it.**

---

## 2. Then the image channel — the scheduled work, moved right twice

[`image-channel`](../image-channel.md), **and its own first task is re-measuring supply** — read that doc,
not this summary of it. Its live trap is stated in it.

**Two things S102 adds to it.**

**(a) The image channel loads the same rail** that just turned out to be uncloseable by enumeration,
and a caption is exactly where the S100/S102 weld defects live. Budget for that rather than
discovering it.

**(b) The Commons credit line under the photo is GONE from the play surface** (user, S102 close). It
leaked: `Artist` is free text — a username, a self-description, a *"Photo by X, near Y"* — so it can
name a famous thing that is not the answer's own name, which is precisely what no enumerable rail can
reach. S63's redactor was keyed on the answer's names and was the wrong shape for the field.

⇒ **Attribution is a CC BY-SA obligation and it is currently owed nowhere.** It is owed to the viewer,
not to a screen, so the place for it is the **reveal** — the answer is already known there and nothing
it prints can leak. Bench-acceptable to leave for now ([[feedback-engineering-bar]]); **name it in the
image-channel work so it does not become a surprise at Track-B**, and note that any new image surface
S103 adds inherits the same rule: **no free text next to a live secret.**

**(c) A SECOND image channel is now on the plan** — *unit* imagery (a flag, or something else the unit
alone looks like) as an upper-rung clue served **instead of** the text clue, some of the time (user,
S102 close). Written up in [`image-channel`](../image-channel.md) → *A SECOND CHANNEL*. **It does not
replace the pin channel**, which keeps enriching openers and clues as planned.

**Only one piece of it belongs in S103**, and only because it is the same kind of question with the
same tooling as the supply re-measure above: **probe P41 flag coverage over the units the corpus
actually draws**, plus P94/P237 as fallbacks. One SPARQL query. **Measure admin-1, not countries** —
country coverage is near-total and the region rung is both where it will strain and where the
arrow-only hole is (5 of 27 admin-1 units have no usable article and currently say nothing).

**The build is NOT S103.** Placement-on-the-rung is a question about a player — a flag is a very
high-resolution clue and probably belongs late — so it needs the S104 end-to-end read in front of it.

---

## 3. Pre-register these, because one moved the wrong way

| row | S102 batch 1 | S102 batch 2 | watch |
|---|---|---|---|
| clues served | 15 (10 C / 5 R) | 16 (10 C / 6 R) | 0 dropped both times |
| dangling `" ."` in the feed | 1 reached a player | **0/16** | must stay 0 |
| lowercase→uppercase weld in the feed | 1 (`brunchesAustralian`) | **0/16** | must stay 0 |
| **recitation ≥6 words** | 7/15, longest 10w | **11/16, longest 14w** | **moved the wrong way** |
| clue words | median 60, max 81 | median 63, **max 134** | two clues over 100 |

**The recitation/length rise is the pre-registered question.** Plausible mechanism: a window opening
mid-section gives the model less narrative context, so it lifts more verbatim and pads more. **Unproven**
— different draw, n=16, and the two batches are not place-matched. If it holds on a third batch it is a
real cost of the ceiling fix and `MAX_SECTION_WINDOWS` is the dial.

---

## 4. Still owed, and unchanged by this session

- **The caption weld** — a raw-section extractor. Now a **rail** defect as well as a prose one (S101:
  a weld carries a forbidden term past a boundary-anchored strip), and S102 caught it reciting *"Public
  lands map"* verbatim to a player.
- **The dropped negation** — five consecutive batches. No counter catches it.
- **The region's AREA is still not fetched**, so bands under a giant scale to the country.
- **`CLOSE_S99_LENGTH`** — built, unrun, and it cannot ride a clue-only batch.
- **Nobody has played a game.** Every batch since S100 is clue-only, which is a **generation** read by
  construction and cannot say whether a clue helps a player. That is S104's job.

## Do not re-litigate

*Which source* — measured and settled at **do not swap** (S101). · **P47 neighbours** — excluded on
purpose; they leaked only in the rejected Wikipedia arm. · The sampler · `ITINERARY_ATTEMPTS = 1` /
`VERDICT_ATTEMPTS = 1` / `CLUE_GENERATIONS_MAX = 2` · dedup by OUTPUT at the opener↔clue boundary ·
**no continent rung** · the camera and the clamp · the ladder batch is a fresh random draw while a
prompt/feed arm is place-matched.

## After this

**S104** the end-to-end read — *and the leak-by-fame question from §1 belongs here or in front of it* ·
**S105** Track-B. The live table is in
[`session-93-the-clue-surface`](../session-93-the-clue-surface.md) — read that, not any ordering restated
elsewhere.
