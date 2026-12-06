# Session 124 — the map, the button, and the rung with no rail

> **Three arms built OFF, two defects fixed, and one rail found to have been missing a whole rung
> since the rung existed.** **758 tests** (21 `androidApp`, 737 shared), **729 on Kotlin/Native**.
> Four commits, one four-game playtest, one new instrument.

**Baseline verified before anything moved:** 735 tests (21 + 714), 0 failures, 706 Native, XML
mtimes fresh — not an all-`UP-TO-DATE` pass reporting the previous session.

---

## 1 · THE FED SLICE WELDS ACROSS SECTIONS — AND IT IS NOT AN EDGE CASE, IT IS EVERY GAME

The kickoff called this *"the data bug and the one to measure first"*. Measured first, with
[`read_sections.py`](../../../tools/read_sections.py), before the switch was built:

| | |
|---|---|
| upper-rung fed slices spanning **≥2 sections** | **652 of 654 — 100%** |
| modal case | **three** |
| slices that ever fed **one** section | **2**, both session-108 |
| stable across sessions | S102 → S123, every row 95–100% |

**So it is the architecture, not a regression.** `buildRungSlice` joins each section's window with a
bare `" "` (UpperRung.kt:598). One Provo COUNTRY slice, in order: *"The variety of restaurants
throughout the U.S. is remarkable."* (Eat) → *"much of the contiguous U.S. has climates ranging
between subtropical…"* (Climate) → *"Meetup.com is the most popular website listing many of these
groups"* (Talk) → *"Its only land borders… are shared with Canada"* (Understand). Four topics, no
seams, presented as one description of one thing.

**The count is a deliberate LOWER BOUND**, and the tool says so in its own output: the record stores
assembled prose, not per-section lengths, so the number is derived from the caps and ties resolve
toward FEWER sections. A row reported at 2 may have spanned 3; a row at 1 spanned exactly 1.

`-arm seam` gives each section its own line and **adds no words** — a heading is a token that can be
recited onto a player surface, and a bullet invites list mode, which is what a runaway IS (S113).

### The bug inside the fix, twice

`dropHeadlessSentences` rejoins with a flat `joinToString(" ")` and **fires on 25% of feeds**, so it
would have welded the sections back together on exactly those — *an arm firing while its mechanism
stays inert* (S106 → S119), and nothing would have recorded that it had. Then the first fix attached
each separator to the sentence that followed it, which **lost the seam whenever the dropped sentence
was the one carrying it**. A dropped sentence now hands its seam on. A test caught the second one,
which is the only reason it is not in a batch.

## 2 · THE MAP — the great-circle path, and where it may NOT be drawn

The arrow is `bearingDegrees`, the **initial** great-circle bearing, and it is **correct**. From a
near-antipodal guess it points north because the shortest way runs over the pole: Mangshi → New
Orleans is **9° (N)** great-circle against **88° (E)** rhumb. **A reading defect, not a maths one**,
so the fix draws the path and leaves the bearing alone.

`greatCirclePath` samples with `destinationPoint` along the same number the arrow uses — the two are
already each other's inverse (S94) — so the line and the arrow **cannot disagree**. Split at the
antimeridian, with a vertex interpolated at ±180, or the renderer streaks a line back across the map.

**It draws only at the REVEAL, and that is a rail rather than a detail.** `guessPathSegments`
requires both pins and the answer pin exists nowhere else. A line to a hidden answer hands over the
exact spot: an arrow gives a direction, a line gives the destination. Showing it during play is not a
smaller version of this feature; it is a different one, and it leaks. The rule lives in shared Kotlin
so the two front-ends cannot disagree about it ([[feedback-port-every-surface]]).

**The scale bar, checked rather than proposed** (the kickoff's open question): **Android has a
permanent `ScaleBar` since S104; iOS has none anywhere in `iosApp`.** They differ today. Not built.

## 3 · ASK PIP HAS NEVER ONCE BEEN LIVE

`clueAvailable` is *a guess was spent at this rung that no clue answered*, and `serveRungClueIfDue`
answers every miss immediately — so the counters are level at every moment a player could tap and the
**condition can never be true**. The label has read "No clue waiting" for the whole game since S98.
Neither rule is wrong; together they leave nothing.

**Costing chosen by the user, from three:** ON spends **the rung's clue budget only** —
`cluesAtRung` rises, `guessesAtRung` does not. The gate drops the `guessesAtRung` term and keeps the
`GUESSES_PER_RUNG` ceiling, so a rung still deals at most the slices it always dealt. **It cannot
become a dispenser**; the risk is the opposite one — emptying the rung in ten seconds with every
guess unspent.

## 4 · THE PLAYTEST — four games on `path-askpip`, four findings

Arm confirmed stamped on every record (`guess_path_line=true, clue_on_demand=true`) before anything
was read into them.

### (a) The opener gave up UTAH for free — and the rail could not see it

Served: *"I visited the Canyonlands National History Association Bookstore **in Moab, Utah**…"*,
recorded `leaked: []`. **Not a near-miss.** `PlaceContext` carried country, language, demonyms and
native label and **no region at all**. The retry even fired correctly on attempt 0 for *United
States* and then served an attempt naming the state.

**The asymmetry is the argument.** The CLUE's rail walks the chain and forbids every rung name at or
below (`forbiddenAtOrBelow`); the OPENER's had the town and the country and **nothing between them**.
By the severity order the repo already ranks on — **town > region > country > demonym** (S121) — the
region is the second-worst thing an opener can say and was the only one of the four with no rail.

Measured before changing anything: **8 of 142 games with a region rung (6%)** name it outright with
the scan reading clean — Perth naming *Western Australia*, Halifax *Nova Scotia*, Chicago *Illinois*.
Four further cases where the region sits inside the anchor label (Quebec City / *Quebec*) are a
different thing and were excluded rather than counted.

**Fixed:** `adminParents`, a bounded P131 walk on the town's own item, **every hop forbidden** — one
hop is often not the rung (Arches NP → *Grand County* → *Utah*), and a county resolves the region as
surely as the state does. **It cannot cause mush:** `forbiddenPhrases` feeds the opener's OUTPUT SCAN
and the mask's hidden set and nothing else, so a term added there makes the retry fire and never
excises anything from the feed. Cache version 6 → 7.

### (b) The last guess invited another one

**Gaspé:** *"🔥 So warm! You're almost right on me."* → game over.
**Amed:** *"🥶 Oh, dear, that's not quite right… It's a bit further north than you thought, and a
little bit closer to the sea."* → game over. The second is worse than reading like play continues: it
is **giving directions for a guess that can never happen**.

**The cause was ordering, not wording.** `spentAfter` was computed AFTER the verdict had been
generated and shown, so the model was never told this was the last one. Structurally that is **every
one of the 155 OUT_OF_GUESSES games in the corpus**; a lexical probe flags **59** as explicitly
inviting another go — **a floor and a shortlist, not a count**, since it missed Gaspé's own line.

**Fixed** by hoisting `spentAfter` and adding `endsTheGame`, the ONE definition asked by the verdict
before it speaks and by the ladder ninety lines later — *a rail with two matching rules has two
answers to one policy question* (S81/S101/S102). Every other verdict is byte-identical, pinned across
all six bands and four rungs.

### (c) and (d) — recorded, NOT acted on

**Oulu.** *"I went to the Oulu Castle. I climbed the tower. I looked at the old guns. … I looked at
the old guns. I looked at the old guns. … I looked at the old guns."* — 50 words, `clean: true`,
`ends_clean: true`. Two failures in one opener: a **repetition loop sampling did not catch** (Apple
exposes no repetition penalty, so there is no lever), and it **names the answer** — *Oulu* inside
*Oulu Castle*, with `leaked: []`, which is the documented S106 class where a handed name swallows the
forbidden phrase inside it. **One case is not a finding** ([[feedback-no-change-on-one-finding]]).

---

## What this session did NOT do

- **No batch was run.** All three arms have zero batch reads; the four played games are a steer on
  `path`/`askpip` and say nothing at all about `seam`.
- **`path` and `askpip` cannot be read by a ladder batch at all** — one is a render and the other
  needs a person to press it. They are playtest-only instruments, and S125's merge has to say so.
- The three findings the kickoff listed under *if there is room* — the covered clue never served, the
  17-of-48 empty clue, Pip in the third person — were not touched.

## CLOSED at S125 — where the outstanding work went

**Every item above now has an owner, so this session carries nothing.**
[`session-126-kickoff`](../../plans/archive/session-126-kickoff.md) holds the work and the decision frame;
[`session-124-prereg`](../../plans/archive/session-124-prereg.md) is **unconsumed and still live** — nothing
has read a single one of its rows.

| left open here | where it went |
|---|---|
| `seam` — zero reads | S126 §2, the one batch: `default` · `seam` · `mask` on `ladder`/`fresh`, never `pass` |
| `mask`'s own primary row, and *is a covered clue playable* (`0 of 48`) | S126 §2 — the same batch, which is the only thing that can serve a covered clue |
| `path`, `askpip` — zero reads | S126 §3, playtest-only. **Their two control rows were settled statically at S125** and do not need re-taking |
| *"S125's merge has to say they are playtest-only"* | **done** — [`arm-archive`](../../notes/arm-archive.md) |
| the 17-of-48 empty clue | S126 §4 — **and S125 showed the carried label was wrong**: fed slices are the same size behind short and long clues (142w vs 151w), so it is not supply-side |
| Pip in the third person, 3/49 | S126 §5 — needs a bar before it is worth acting on |
| the Oulu repetition loop | S126 §5 — **no lever exists on this route**; a route-level constraint, not a backlog item |
| the handed-name swallow | S126 §5 — closed unless the batch raises the count; the fix is selection and selection was rejected at S117 |

**What S125 did to this session's own work:** the three arms are untouched and still OFF; the arm
table went 46 → 32 names with the removed ones archived; and the reveal's camera was found to frame
an antimeridian pair the long way round — which mattered here, because **the S123 Mangshi/New Orleans
pair that `path` exists to explain is itself a crossing**.
