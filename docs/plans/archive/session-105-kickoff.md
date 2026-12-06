# S105 kickoff — play a game. Paste this to start.

> **S104 fixed the two crashes S103's compile-only port was hiding, and never reached the batch.**
> The build now survives its own first screen; that is what S104 bought.
>
> Read: [`session-104`](../../dev-logs/sessions/session-104-the-port-that-compiled.md).

---

## 0. The one-line version

**Nobody has played a game since S100 — and that is now two sessions of saying so.** Every batch since
is clue-only, a *generation* read by construction, which structurally cannot say whether a clue helps
a player. **Run the batch first, before anything else in this document.** S104 proves the failure mode:
a session that opens on something else does not get to it.

---

## 1. The end-to-end read — DO THIS FIRST

`runLadderBatch` on the emulator (**the platform of record — S100 and both S102 batches all ran there
on the CPU backend; this is not gated on hardware**), a fresh random draw
([[feedback-fresh-anchors-each-pass]]). Long-press the hidden top-start corner → Dev tools → the first
button. ~10 games, budget an hour.

The questions are the road's own — *does each rung's clue help · does the ladder read as progress · is
the tap-fest gone · is reveal-and-advance fair · is clue latency tolerable* — and they are human-read
questions, not counters.

**Pre-registered, carried unchanged from S102 → S104 → here, because no batch has been able to answer
them:**

| row | last measured | watch |
|---|---|---|
| recitation ≥6 words | **11/16, longest 14w** (was 7/15, 10w) | **moved the wrong way at S102.** Plausibly the mid-section windows leaving less narrative context. Unproven — different draw, n=16, not place-matched. `MAX_SECTION_WINDOWS` is the dial |
| clue words | median 63, **max 134** | two clues over 100 at S102 |
| dangling punct / orphan `'s` in the feed | 0/16 · **1/16** | S103 fixed the possessive; the STRIP RESIDUE row counts both, so this is checkable rather than hand-scanned |
| welds fed / reaching a player | 0/16 · 0/16 | detector recalibrated at S103; fires on exactly three known truncations across S99–S102 |
| **`typed_forbidden`** | **never yet read** | on the record since S103. Prints *fired / breached*; *"every rung supplied an empty typed set"* is **unexercised, not passed** |
| **`CLOSE_S99_LENGTH`** | **built, never run** | cannot ride a clue-only batch, so this is still its first chance. Put it in the table before the batch, not after |

**The rail widening is still UNEXERCISED.** It fires on a rung with its own P36/P38 — Hawaii and
Hungary are the two the corpus has drawn — and neither has come up since it was built. If this batch
draws neither, **say so**; do not read a green row as a pass.

**Watch a screen, because the record cannot show these:** the reveal's lead-in (it appends when the
clue lands, so a bubble already read gains a line a beat later), the clamped frame, and the S68 debts
in [`test-2-ladder-build`](../test-2-ladder-build.md) → Phase 4.

**The map surface is newly changed and only partly exercised** (S104). Confirmed working: it renders,
attribution shows as a collapsed ⓘ, the library scale bar reads `2,000 mi / 5,000 km` on en-US, and a
pane resize no longer crashes. **Not confirmed:** that pan/zoom feel right and **rotate/tilt are still
locked** under `GestureOptions.RotationLocked` — the arrow is drawn assuming a north-up 2D map, so a
rotate that works is a wrong arrow, not a cosmetic bug. Check it on the first screen.

---

## 2. Leak by fame — three options left, not four

S104 ran the probe's first question and **killed the link route**:

```
TOTAL   1 entity-linked · 1 media-embed · 5 bare   (7 occurrences)
```

with the decisive case being *Hershey*, where **both forms sit in one sentence** — a link-based rail
strips `[[Hershey]]` and leaves the bolded, line-leading `'''Hershey's Chocolate'''`, removing the
citation and keeping the leak. **Do not re-open a link-based rail.** Re-run
`tools/probe_leak_by_fame.py` to re-argue it; read its entry in [`tools.md`](../../notes/tools.md) first.

**What remains, and none is obvious:**

- a **model-side check** — ask the narrator whether the clue names a place, which reintroduces the
  model as referee ([[e2b-voice-not-referee]]);
- a **Wikidata sitelink fame threshold** — typed, cheap, same shape as `statesSharing`;
- **accept it under *derive, don't hand*** — the player working the answer out of a named thing is the
  game, and exposure is an accepted cost;
- **rule that an unearned upper rung tolerates it**, because the player has not been given the unit.

### The two probe steps S104 did not reach

**(2) Does a sitelink count separate a leak from a good clue?** Score the known leaks against terms
already settled as *good* — Louisiana crawfish, Grünkohl, poutine, ceebu jen, som tam, miang kham,
bush tucker. **If *Hershey* and *Grünkohl* sit in the same range there is no threshold and that option
dies**, which is a result worth ten minutes. Watch S96b: a threshold that separates a corpus by each
item's worst case does not separate every case.

**(3) What would it COST?** How much of the fed prose does a firing threshold remove? S99 measured a
country rung fed one bare fact writing 113 words of invention, and S101 measured the model reaching
past a thin lead — **a cure that guts the feed is worse than the leak.**

**A new constraint on all three, from S104:** the source moves. *New York* and *Kaaba* left their fed
sections within **eight days**, and *New York* now appears in **~32 sections** of the US article. A
rail tuned to today's prose is tuned to a moving target, and a threshold validated on one snapshot
should be re-run on another before it is trusted.

**If the probes kill everything, "accept it under *derive, don't hand*" is a legitimate finding, not a
failure.**

---

## 3. What S104 leaves ready, and what it leaves alone

**Ready.** The build survives its first screen and a pane resize. `449 tests`. `Units.kt` +
`UnitsTest` pin the display-unit rule to the library's own; `tools/probe_leak_by_fame.py` exists and
its instrument defect is fixed.

**Unbuilt, deliberately — unchanged from S104, both image channels.** S103 answered *can they serve*;
neither answer is a build order.

- **The pin channel** — mean supply **0.98** named images per game, **44% zero**. The cap dissolves and
  the fallback is the design problem. Do not build the 2–3 cap; if a cap is wanted back the lever is
  **primacy in the opener's feed**, a change to a surface S92 declared finished — a decision, not a
  tuning pass.
- **The unit channel** (flag as an upper-rung clue) — **P41 at admin-1 is 94%**, 85% non-US. **Placement
  is the open question and it needs a player**, which is why it sits behind §1. Build on the **QID**,
  never the label. Its read criteria are not our text counters — recitation, welds, grounding and the
  leak scan all have nothing to scan — so *does it resolve the unit* and *does it resolve it too fast*
  have to be written down as human-read rows **before** the batch.

---

## 4. Still owed, and what NOT to re-open

**Both lists live in CLAUDE.md and are not repeated here** — this doc is `@`-loaded beside it, so a
copy would be two auto-loaded files saying the same thing.

- **Still owed** → CLAUDE.md → *Carried, unresolved*. The ones this session can actually touch are the
  **caption weld**, the **dropped negation** and **`CLOSE_S99_LENGTH`**.
- **Do not re-litigate** → CLAUDE.md → *Standing rules* → *Do not re-litigate*. The item most likely to
  be re-opened by a bad playtest read is **the sampler**; it is settled. **Newly on that list: the
  link-based leak rail** (S104).

## After this

**S106** Track-B. The live table is in
[`session-93-the-clue-surface`](../session-93-the-clue-surface.md) — read that, not any ordering restated
elsewhere.
