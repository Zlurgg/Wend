# S104 kickoff — play a game. Paste this to start.

> **S103 fixed the instruments and answered both supply questions, on no device.** Everything it
> touched is now readable and nothing it touched has been *run*.
>
> Read: [`session-103`](../../dev-logs/sessions/session-103-the-instruments-and-the-supply.md) ·
> evidence: [`session-103/image-supply`](../../test-results/session-103/image-supply/read.md).

---

## 0. The one-line version

**Nobody has played a game since S100.** Every batch since is clue-only, which is a *generation* read
by construction and structurally cannot say whether a clue helps a player. That is this session's job,
and almost everything else on the list is downstream of it.

---

## 1. The end-to-end read

`runLadderBatch` on device, a fresh random draw ([[feedback-fresh-anchors-each-pass]]). The questions
are the road's own — *does each rung's clue help · does the ladder read as progress · is the tap-fest
gone · is reveal-and-advance fair · is clue latency tolerable* — and they are human-read questions,
not counters.

**Pre-registered, and carried from S102 because no batch has been able to answer them:**

| row | last measured | watch |
|---|---|---|
| recitation ≥6 words | **11/16, longest 14w** (was 7/15, 10w) | **moved the wrong way at S102.** Plausibly the mid-section windows leaving less narrative context. Unproven — different draw, n=16, not place-matched. `MAX_SECTION_WINDOWS` is the dial |
| clue words | median 63, **max 134** | two clues over 100 at S102 |
| dangling punct / orphan `'s` in the feed | 0/16 · **1/16** | S103 fixed the possessive; the STRIP RESIDUE row now counts both, so this is checkable rather than hand-scanned |
| welds fed / reaching a player | 0/16 · 0/16 | the detector was recalibrated at S103 and fires on exactly three known truncations across S99–S102 |
| **`typed_forbidden`** | **unreadable** | now on the record. The row prints *fired / breached*, and *"every rung supplied an empty typed set"* is reported as **unexercised, not passed** |

**The rail widening is still UNEXERCISED.** It fires on a rung with its own P36/P38 — Hawaii and
Hungary are the two the corpus has drawn — and neither has come up since it was built. If this batch
draws neither, say so; do not read a green row as a pass.

**Things the record still cannot show**, so watch a screen: the reveal's lead-in (it appends when the
clue lands, so a bubble already read gains a line a beat later), the clamped frame, and the S68 debts
in [`test-2-ladder-build`](../test-2-ladder-build.md) → Phase 4 that keep getting scheduled and not done.

**And FIRST on that list, because it is new and unexercised:** S103 ported the map surface to
maplibre-compose 0.15.0 and it is **compile-verified only**. Check on the first screen that the **OSM /
OpenFreeMap attribution renders** (0.15.0 made ornaments an opt-in overlay, so losing it is a licence
problem, not a cosmetic one), that the scale bar is ours and reads km, and that pan and zoom work while
rotate and tilt stay locked — the arrow is drawn assuming a north-up 2D map.

---

## 2. Leak by fame — the decision S102 found and S103 deliberately left alone

*Hershey* · *New York* · *the Kaaba*. **The chain hole cannot be closed by enumeration**: the unit's
own article names the unit's famous things, and for every class enumerated (capital, currency,
neighbour) it supplies another.

**This belongs here or in front of here, and it wants a probe before it wants a fix.** The options,
none obvious:

- a **model-side check** — ask the narrator whether the clue names a place, which reintroduces the
  model as referee ([[e2b-voice-not-referee]]);
- a **Wikidata sitelink fame threshold** — typed, cheap, and the same shape as `statesSharing`; the
  question is whether a threshold exists that separates *Hershey* from *a chocolate factory*;
- **accept it under *derive, don't hand*** — the player working the answer out of a named thing is the
  game, and exposure is an accepted cost;
- **rule that an unearned upper rung tolerates it**, because the player has not been given the unit.

Ten minutes of probing has changed the question three times out of four in this project (S96). **Probe
first — and there is deliberately NO plan doc for this yet**, because a design written before the
probe is the thing S96 taught us not to do.

### What the probe measures, in this order

**(1) Are the leaking terms WIKILINKED in the fed section, or bare prose?** This is mechanical, costs
minutes against the cached articles, and **it decides which of the four options are even available**.
If *Hershey*, *New York* and *the Kaaba* are `[[links]]`, a rail can resolve each one to a Wikidata
entity and score it — no NER, no model, and it runs on the INPUT where every other rail already
lives. If they are bare text, the link route is dead and only the model-side check or acceptance
remain. **Ask this before arguing about thresholds.**

**(2) Does a sitelink count separate a leak from a good clue?** Score the three known leaks against
terms already settled as *good* — Louisiana crawfish, Grünkohl, poutine, ceebu jen, som tam, miang
kham, bush tucker. **If *Hershey* and *Grünkohl* sit in the same range, there is no threshold and that
option dies**, which is a result worth ten minutes. Watch S96b's rule: a threshold that separates a
corpus by each item's worst case does not separate every case.

**(3) What would it COST?** How much of the fed prose does a firing threshold remove? S99 measured a
country rung fed one bare fact writing 113 words of invention, and S101 measured the model reaching
past a thin lead — **a cure that guts the feed is worse than the leak**, and this is the number that
would kill an otherwise-working rail.

Only after those three does the choice between the four options above mean anything. **If the probe
kills all four, "accept it under *derive, don't hand*" is a legitimate finding, not a failure** — the
player working the answer out of a named thing is the game, and exposure is an accepted cost.

---

## 3. What S103 leaves ready, and what it leaves unbuilt

**Ready.** `read_ladder.py` gained STRIP RESIDUE and TYPED FORBIDDEN rows, a corrected weld detector, a
rotation-distinctness check on `fed_slice` and a separate leader-collision warning. `redactForbidden`
no longer strands a possessive. `LadderBatchTest` asserts the whole material→record projection, so the
next field added to `ClueGeneration` fails loudly if it does not reach disk.

**Unbuilt, and deliberately.** Both image channels. S103 answered *can they serve*; neither answer is a
build order:

- **The pin channel** — mean supply **0.98** named images per game, **44% zero**. The cap dissolves and
  the fallback is the design problem. Do not build the 2–3 cap; if a cap is wanted back, the lever is
  **primacy in the opener's feed**, which is a change to a surface S92 declared finished — a decision,
  not a tuning pass.
- **The unit channel** (flag as an upper-rung clue) — **P41 at admin-1 is 94%**, 85% non-US, and all
  four identifiable arrow-only units have a flag. **Placement is the open question and it needs a
  player**, which is why it sits behind §1 rather than beside it. Build on the **QID**, never the
  label. Its read criteria are not our text counters — recitation, welds, grounding and the leak scan
  all have nothing to scan — so *does it resolve the unit* and *does it resolve it too fast* have to be
  written down as human-read rows before the batch, not after.

---

## 4. Still owed, and what NOT to re-open

**Both lists live in CLAUDE.md and are not repeated here** — this doc is `@`-loaded beside it (S103),
so a copy would be two auto-loaded files saying the same thing, which is the exact defect the S103
prune removed five of.

- **Still owed** → CLAUDE.md → *Carried, unresolved*. The ones this session can actually touch are the
  **caption weld**, the **dropped negation** and **`CLOSE_S99_LENGTH`** (built, unrun, and it cannot
  ride a clue-only batch — so this is its first chance).
- **Do not re-litigate** → CLAUDE.md → *Standing rules* → *Do not re-litigate*, which is now the one
  list. The item most likely to be re-opened by a bad playtest read is **the sampler**; it is settled.
- **`CLOSE_S99_LENGTH` is the one owed item that is also a pre-registered row**, so put it in §3's
  table when the batch runs rather than discovering it afterwards.

## After this

**S105** Track-B. The live table is in
[`session-93-the-clue-surface`](../session-93-the-clue-surface.md) — read that, not any ordering restated
elsewhere.
