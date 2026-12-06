# S107 — the rows that said clean

> **The verification run found the value template fixed and the instruments broken.** Five clue-only
> batches (10, 30, 30, 30, 30 anchors — 176 upper-rung clues), four fixes shipped, and the session's
> largest finding is that a pre-registered row had been printing *"none on either side"* for four
> sessions over a defect running at 30–45% of feeds.
>
> Full read: [`docs/test-results/session-107/findings.md`](../../test-results/session-107/findings.md).
> **485 tests** (was 479).

---

## 0. What the session was for, and what it turned into

The S107 kickoff scheduled one clue-only batch to verify S106's `renderValueTemplates` and to take a
second read on two mechanisms left deliberately unchanged, then the image channel. The batch
verified the template on the first try. Everything after that came out of the *instruments*.

**The image channel has now slipped four sessions.** That is a decision, taken twice out loud, and it
is the first item of S108.

---

## 1. `renderValueTemplates` — VERIFIED, and the draw handed us a controlled repeat

S106 shipped it unread. The ×30 batch drew **four independent games carrying the exact sentence that
caused the S106 failure** — three US districts and Toronto:

> *"Temperatures over `{{f|100}}` sometimes invade the Midwest and Great Plains, with all time records
> as high as `{{f|115}}`."*

At S106 both templates were deleted, the model read the gap as something to supply, and invented
*90 °F, 105 °F, 120 °F*. Post-fix all four clues state the fed figures. **Invented figures 0/38, and
0/50 across the first two batches**, against a pre-fix upper-rung rate of 2/42 (4.8%).

The counter alone is p ≈ 0.09 and would not carry it. **Four controlled recurrences of the originating
sentence are what make it a verification rather than a null** — and that was luck of the draw, not
design.

**The gate that made it readable is not the one the kickoff specified.** The kickoff said *"a number
followed by °C, °F or km"*, which fires on prose figures that were never templates and is exactly the
vacuous pass it was written to prevent. The separable fingerprint is the load-bearing half of the S106
decision — **the renderer emits one unit and never the conversion** — validated on 205 pre-fix slices
carrying 18 degree figures and zero matches.

---

## 2. The finding: a pre-registered row printing a false clean since S105

Found by hand, off the one clue that reached a player:

> *"At the federal level, and English are the official languages of, serves as the lingua franca of."*

`STRIP_RESIDUE`'s two S103 shapes both require the excision to have left the **whitespace** behind
(` .`, a spaced `'s`). Where the space collapsed with the noun, the scaffolding stands flush against
its punctuation or its verb and nothing matched.

| batch | reported at the time | re-read with two shapes added |
|---|---|---|
| S105/ladder | ~3/40 | **5/40** |
| S106/ladder | ~7/36 | **12/36** |
| S106/ladder-2 | ~6/39 | **9/39** |
| S107 ×30 | — | **17/38 (45%)** |

**Any S102–S106 claim resting on that row being 0 is unread, not verified** — including the 7/36 in
CLAUDE.md's carried list.

**And the S102 fix is part of the mechanism.** `ORPHAN_PUNCT` turns `"a restaurant in ."` into
`"a restaurant in."` — it removed the visible artefact and left the broken sentence, which then reads
as *finished*. That is why the row went quiet at S102: the residue did not stop, it stopped looking
like residue.

Both new shapes were false-positive tested across four batches before shipping, and both lists were
cut to what survived: the unrestricted verb list matched *"the **remains** of Mary Jemison's grave"*,
and admitting `to/by/between/around` cost four more on ordinary idiom.

---

## 3. Four fixes, each with a batch behind it except the last

### (a) The scope clause — keep it, but it is not a fix

Toronto's country slice fed *"**Iqaluit**, the capital of **Nunavut** … the July average maximum is
only 12 °C"*, and the clue served ***"The country has an average summer temperature of 12 °C, with the
capital remaining cold most of the year."*** Every figure fed, no forbidden term written, nothing
invented — **three green rows on a false clue**, in a game answered by Toronto.

Four sightings across three batches (Florida/Miami S106, New York/NYC, Canada/Iqaluit), so not a
one-finding change. **The fix went in the task, not the rail or the selection**, because `Iqaluit` was
**not forbidden** in that game — the model could have named it and chose the unit instead, and
*one northern town's July maximum is 12 °C* is good clue material. The fault is the scope, not the
material.

**Two batches later: the numeric row is 0 true firings across 23 opportunities, and the human read
still finds it firing** (Rochester giving Buffalo's *"beef on weck"* and *"garbage plates"* to *"the
northern part of the country"*). **Costs nothing measurable, unproven, kept.** The next lever is not
another sentence of prompt.

### (b) Drop the sentence an excision left headless — works, and it was free

Three shapes, all measured over 261 archived feeds: a stranded preposition (57 of 80), empty brackets
(13), `the` with no noun (12). None is repairable without inventing the removed noun. **It refuses
rather than thins, reusing `sliceWindow`'s own `RUNG_CONTEXT_CAP / 2`** rather than inventing a
threshold.

**Headless residue in a feed: 47% → 38% → 26% → 8%**, and all three survivors are the guard doing its
job. Cost measured before the code was written: 56 sentences of 1,681 (3.3%).

**And the predicted cost did not occur.** The commit says *"for most feeds this is a real reduction"*,
reasoning from a post-cap measurement. Median fed body across the four batches: **732 / 707 / 743 /
726 characters.** `capAtSentence` refills from the tail, because the section caps total 1,080 against a
900 budget.

### (c) A dotted abbreviation is not a sentence end

`RUNG_SENTENCE_RE` was `[^.!?]*[.!?]+`, so `the U.S.` terminated a span and `capAtSentence` cut there,
feeding *"In addition to independent restaurants, the U.S."* The model reads a fragment as a noun
(S100), and what it built was *"The city has **over 150 restaurants** that serve food from **at least
100 different countries** … **70°F** … **90°F** … **60°F** and **75°F**"* — six invented figures in one
clue, from a feed whose own words were *"nearly every country in the world"* and which contained **no
digits at all**.

**The repo already knew this class from the other end**: `leakRegex` uses letter lookarounds rather
than `\b` because *"a word-boundary rail is blind to every dotted abbreviation"* (S102, for `D.C.`).
The sentence splitter never got the same treatment — the same character, one layer down.

Verified on its own batch with the denominator held: **10 of 44 feeds carry an abbreviation, the same
17–24% as every prior batch, and 0 spans end on one** (was 4, 3, 0, 2).

### (d) Two instrument fixes

`read_ladder.py` gains the two residue shapes above and a **MISATTRIBUTION** audit column. The audit
column **failed both directions on its first draft** — anchored on a shared word run, it produced 10
false positives in 13 and missed Toronto outright because the model paraphrased. Re-keyed on the
figure, which survives paraphrase, plus a discriminator: *if the clue still names the fed sentence's
subject, the attribution was kept, not moved.*

---

## 4. What the instruments still cannot do

**MISATTRIBUTION raised a false positive on every batch it ran on**, always the same shape — a
capitalised sentence-opening non-place: `Archaeological`, `Nation-wide`, `These`, `Around`. Each patch
fixed the instance and the next batch found another. **Its flags are a shortlist to hand-read, not a
count**, and that is now in [`tools.md`](../../notes/tools.md) rather than in a fifth stoplist entry.
Its OPPORTUNITY denominator is the reliable half.

**A baseline can be unreadable because it was computed on a different denominator.** The kickoff
pre-registered recitation against *16/39 (41%), longest 11w* and called it the counter most likely to
move. That figure is **all-rungs**; a clue-only batch generates COUNTRY and REGION only, where the
pre-fix rate is **25/42 (60%), longest 18w**. Measured on the right rungs the arm is 58%, 45%, 57%,
53% — flat throughout. **The S98 denominator rule, fired on the baseline rather than on the result.**

**And a band needs more than one draw.** After batch 1 I reported COUNTRY clue length as moving the
wrong way (58 → 67). Against all five pre-clause batches the between-draw spread is **58–75**, and the
arm's final batch came in at **60**, REGION at **47** — the bottom of both bands. There was no effect;
I had compared against the lowest of five draws. That is the S77 rule and it took two more batches to
undo.

---

## 5. The human read, which found two classes no counter has

- **The clue narrates Pip** — 3 of 162 arm clues. Stockholm: *"**Pip found himself** at a small seaside
  tavern … **a local man handed him** a smoked salmon fillet … **and said, 'This is the best we
  have.'**"* An invented person and invented dialogue, against a task that says *no invented details,
  no generic scene-setting*.
- **The wrong unit noun** — 5 of 150 COUNTRY clues say *"the city"*. Chicago: *"**The city** has a
  diverse population, with **over 340 million people**."* Mechanism (b)'s mirror image — the unit's
  fact given to a place — and a one-word error that makes the sentence absurd.
- **Family-membership becomes co-location**, three sightings: Tallinn (*"spoken alongside Finnish and
  Hungarian"*), Madrid (Romance), Miskolc (*"Finno-Ugric … with Finnish and Estonian as primary
  languages"* — Hungary's language is Hungarian).
- **A rendered figure altered**, two sightings: `100 °F` → *"102 °F"*, and `100/115 °F` → *"above
  90°F"*. Not a hole being filled — a fed number nudged. No counter of its own.
- **A qualitative claim becomes a quantity**, two sightings: *"nearly every country in the world"* →
  *"150 restaurants … 100 different countries"*; *"April is already the hottest month"* → *"38 °C"*.
  The gap-fill mechanism **with no gap to point at**.

And the good ones, because absence of defects is not value: Olomouc's 43-word Boii → Great Moravian
Empire is the best clue of the session, and Sheffield's *"carry a jumper and a raincoat"* leaks the
answer through register rather than fact.

---

## 6. Still owed

- **The image channel** — four sessions. First item of S108.
- **A negation dropped** — now seven consecutive batches, no counter. The only carried defect that
  *inverts* a fact rather than garbling one.
- **Mechanism (b) non-numeric** — still fires; not a prompt problem.
- **The scope clause is unproven** and free; it stays until something reads it properly.
