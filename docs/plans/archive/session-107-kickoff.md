# S107 kickoff — the verification run, then the images. Paste this to start.

> **S106 was the first playtest in five sessions.** Two games, both `GAVE_UP`, and all three of the
> user's complaints had a mechanism in the record. Four fixes shipped.
> Read: [`session-106`](../../dev-logs/sessions/session-106-the-playtest-that-paid.md).

---

## 0. The ORDER

**Run the verification batch first — 10–15 minutes, and it answers three things at once. Then build
the image channel.**

S106 changed what every upper-rung clue is **fed** and no generation has seen it, and it left two
mechanisms deliberately unchanged at one batch each. **One clue-only batch reads all three.**

1. **Clue-only batch ×10** (§1) — verifies the value-template render, and supplies the **second batch**
   the two unchanged mechanisms need before anything may be changed on them.
2. **Build the unit channel** (§2). Supply is measured; the QID is the key.
3. **Batch, and read it against the human-read rows in §2.**
4. **Play a game.** Two games found three defects that five clue-only batches reported clean, and the
   flag channel's *placement* question cannot be answered any other way.

**The image channel has slipped two sessions. Do not let a fourth thing in front of it.**

---

## 1. The verification run — pre-registered, because it is the only honest kind

**Clue-only ×10** (dev tools → *Run CLUE-ONLY batch*). Right instrument: the value template lives in
the article prose feeding COUNTRY and REGION, and clue-only is ~4× faster than a played game. It is
**blind to the town rung**, which is fine — nothing shipped there.

**Check the run is EXERCISED before reading any row**: at least one fed slice must carry a rendered
unit (a number followed by °C, °F or km). On a draw of articles with no unit templates every row below
is vacuously green — S106 published a pre-registered row that could not have failed, so this is not a
formality.

### (i) What shipped: `renderValueTemplates`

`{{f|100}}` used to be deleted like `{{isbn}}`, leaving *"Temperatures over  sometimes invade… as high
as ."* — and the clue invented *"90°F"*, *"105°F"*, *"120°F"*. It now renders `100 °F`.

| row | baseline | why |
|---|---|---|
| **invented figure** | — | does any clue state a number **not in its `fed_slice`**? Grep it; do not eyeball |
| **recitation** | **16/39 (41%), longest 11w** | we just handed the model quotable digits — the counter most likely to move |
| **the fake range** | — | *"between X°C and Y°F"* should be **structurally impossible** (we render one unit). A hit means the prose carries dual-unit figures of its own and the class is wider than templates |
| **dangling punct** | 7/36 | part of that row was `as high as .`, so it should fall |

### (ii) The second read on the two mechanisms NOT changed

Both are one batch, and **must not be acted on until this run agrees** (user, S106). Ten games give
~20 upper-rung clues — a real second sample. Neither has a fix pre-chosen, on purpose.

- **A window opening on a pronoun.** Count fed slices whose first sentence begins with a pronoun or a
  bare definite (*they*, *it*, *The dish*) with no antecedent in the slice, and read what the clue did.
  Vianden's became *"The dish is typically served…"* and never named the dish.
- **A city's statistic given to the unit.** Count clues attributing a figure to the unit that the slice
  attributes to a **named place inside** it. Florida's *"Miami is most notable, where nearly 80%…"*
  became *"The state is home to… nearly 80%"*.

**Settled at S106, do not re-open:** captions are dropped at the upper rungs (two batches — 2-of-4
confabulating, then 83 captions → 0 reaching a feed at **no cost**, 39 clues served against 36).

---

## 2. The image channel — its third scheduling

**Revealed by default** (user, S105); blur-to-reveal is a later refinement, off the critical path.
Read [`image-channel`](../image-channel.md) — both S103 supply answers are in it.

**The unit channel (flag as an upper-rung clue).** P41 at admin-1 **29/31 (94%)**, 11/13 non-US, and
all four identifiable arrow-only units have one. **Build on the QID, never the label** — the figures
are a floor and *Tierra del Fuego* label-matches the wrong entity. Served *instead of* the text clue
some of the time, at COUNTRY and REGION.

**Placement is the open question, and S106 gave it two inputs:**

- **The upper rungs are where the clue is weakest** — the country rung went 0-for-2 in the played
  games. That is the hole a flag fills.
- **But a flag is knowledge-gated exactly like the text.** The Iowa game failed because the player
  knew nothing of Iowa; Iowa's flag would not have saved them, California's would. **It is a different
  clue, not a stronger one.**

**Its read criteria are not our text counters** — recitation, welds, grounding and the leak scan have
nothing to scan on an image and would every one report a clean pass on a failing channel. Revise these
before the batch:

| row | what it asks |
|---|---|
| **resolves the unit** | after seeing the flag, could a player name the country/region? |
| **resolves it TOO FAST** | does it end the game on the spot, before the ladder descends? |
| **placement** | which rung did it fire on, and had that rung anything else to say? |
| **the arrow-only rung** | did it fill a rung that had NOTHING? (**projected, not observed**) |
| **repeat** | same flag twice in a game, or across a batch? |
| **degrade** | a unit with no P41 — does it fall back cleanly? (~1 game in 16) |

**The first two point opposite ways deliberately**: they are one measurement at two thresholds, and a
channel scoring well on the first and badly on the second is worse than no channel.

**The pin channel.** Mean supply **0.98** named images per game, **44% zero** — the 2–3 cap is measured
away and **the fallback is the design problem**.

---

## 3. What S106 shipped, so it is not re-derived

| | |
|---|---|
| **the board returns on a refusal** | Davenport was told *"it was Iowa"*, pinned Tennessee/Michigan/Arkansas in 60 s, quit — **told the region and unable to find it** |
| **a fed item naming the town is the last resort** | `San Francisco Opera` handed the answer and the scan cleared it *by design*. Demoted, not dropped (a drop empties 4.1% of pools). **8.5% → 1.5%, 2 → 0** |
| **a File link is its caption, terminated — then dropped at the upper rungs** | the Georgia weld, proven by a controlled comparison; then two batches on the drop |
| **a value template renders one unit** | `{{f\|100}}` → `100 °F`. **199 of 387 deleted templates carry a number** |
| **the scripted miss aims into the established unit** | guesses/game **8 → 6** |

**Do not re-open the refusal count** — 3 → 2 is noise at n=10, and it was measured: at Letchworth
*every* bearing spread including **0°** lands in Ontario, because the US is concave around the Great
Lakes. The retry loop is the authority.

---

## 4. Still owed, and what NOT to re-open

Both lists are in CLAUDE.md (*Carried, unresolved* and *Standing rules*) and are not repeated here.
**Newly on the do-not-relitigate list:** do not change on one finding (user) · the cost half of a
decision can ship on one well-exercised run, the benefit half cannot · a corpus-wide count can describe
a dead architecture.

## After this

**The opener's pin ranking** — the same distance-band fix S105 shipped for the clue lead, not applied
because S92 declared that surface finished and it wants its own measured read. Then **the split** —
Track-B and the write-up; the live table is in
[`session-93-the-clue-surface`](../session-93-the-clue-surface.md).
