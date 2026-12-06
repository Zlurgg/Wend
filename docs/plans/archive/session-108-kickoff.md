# S108 kickoff — the images, and nothing in front of them. Paste this to start.

> **S107 verified S106's fix and then spent itself on instruments.** Five clue-only batches, four fixes,
> and a row that had printed *"clean"* for four sessions over a 30–45% defect.
> Read: [`session-107`](../../dev-logs/sessions/session-107-the-rows-that-said-clean.md) ·
> [`findings.md`](../../test-results/session-107/findings.md).

---

## 0. The ORDER, and this time the order is the whole point

**Build the image channel. It has slipped FOUR sessions** — S103 measured its supply, S105 settled that
images are revealed by default, S106 spent itself on a playtest, S107 on the clue surface. Every one of
those was a defensible call and the cumulative result is that the only unbuilt *channel* in the game
has never been tried.

1. **Build the unit channel** (§1). Supply is measured, the QID is the key, nothing blocks it.
2. **Batch it, and read it against §1's rows** — which are **not** the text counters.
3. **Play a game.** Placement cannot be answered any other way, and S106 is the standing proof that
   two human games find what five clue-only batches miss.
4. Only then §2.

**Do not let a fifth thing in front of it.** If a clue defect surfaces mid-session, write it down and
keep building — §2 is where it goes.

---

## 1. The image channel

**Revealed by default** (user, S105). Read [`image-channel`](../image-channel.md) — both S103 supply
answers are in it.

**The unit channel (a flag as an upper-rung clue).** P41 at admin-1 is **29/31 (94%)**, 11/13 non-US,
and all four identifiable arrow-only units have one. **Build on the QID, never the label** — the
figures are a floor and *Tierra del Fuego* label-matches the wrong entity. Served *instead of* the text
clue some of the time, at COUNTRY and REGION.

**Placement is the open question, and S106 gave it two inputs that point opposite ways:**
- the upper rungs are where the clue is weakest — the country rung went 0-for-2 in the played games;
- but a flag is **knowledge-gated exactly like the text**. Iowa's flag would not have saved the player
  who knew nothing of Iowa. **It is a different clue, not a stronger one.**

**Its read criteria are not our text counters.** Recitation, welds, grounding and the leak scan have
nothing to scan on an image and would every one report a clean pass on a failing channel.

| row | what it asks |
|---|---|
| **resolves the unit** | after seeing the flag, could a player name the country/region? |
| **resolves it TOO FAST** | does it end the game on the spot, before the ladder descends? |
| **placement** | which rung did it fire on, and had that rung anything else to say? |
| **the arrow-only rung** | did it fill a rung that had NOTHING? (**projected, not observed**) |
| **repeat** | same flag twice in a game, or across a batch? |
| **degrade** | a unit with no P41 — does it fall back cleanly? (~1 game in 16) |

**The first two point opposite ways deliberately**: one measurement at two thresholds, and a channel
scoring well on the first and badly on the second is worse than no channel.

**The pin channel.** Mean supply **0.98** named images per game, **44% zero** — the 2–3 cap is measured
away and **the fallback is the design problem**.

---

## 2. The clue surface, in the order the evidence supports — AFTER the images

Each of these has sightings and none has a counter. **Do not start one before §1 has a batch and a
played game.**

1. **A negation dropped — seven consecutive batches, no counter.** *"many are **not** that proficient in
   the language"* → *"has a **significant population of English-speaking individuals**."* **The only
   carried defect that INVERTS a fact rather than garbling one**, which is why it is first: a garbled
   clue is unhelpful, an inverted one sends the player the wrong way. Build the counter before the fix.
2. **Family-membership becomes co-location — 3 sightings.** *"the Finno-Ugric family includes Finnish
   and Hungarian"* → *"spoken alongside Finnish and Hungarian"*; the same for Romance (Madrid) and for
   Hungarian itself (Miskolc, which is also factually wrong about the country's language).
3. **A qualitative claim becomes a quantity — 2 sightings.** *"nearly every country in the world"* →
   *"150 restaurants … 100 different countries"*; *"April is already the hottest month"* → *"38 °C"*.
   The gap-fill mechanism **with no gap to point at**, so nothing shipped in S106 or S107 touches it.
4. **A rendered figure altered — 2 sightings.** `100 °F` → *"102 °F"*; `100/115 °F` → *"above 90°F"*.
5. **The wrong unit noun — 5 of 150 COUNTRY clues say "the city"**, including *"The city has a diverse
   population, with over 340 million people."*
6. **The clue narrates Pip — 3 of 162**, with an invented person and invented dialogue.

**Mechanism (b) non-numeric still fires** (Rochester) and **is not a prompt problem** — S107's clause
is kept as costing nothing and proving nothing. Do not add a second sentence to that task.

---

## 3. What S107 shipped, so it is not re-derived

| | |
|---|---|
| **the value template is VERIFIED** | four independent games drew the exact S106 sentence; all four state the fed figures. **0 invented figures / 50** |
| **a headless sentence is dropped, not tidied** | residue in a feed **47% → 8%**; the survivors are the `CAP/2` guard; **no measurable cost to feed length** |
| **a dotted abbreviation is not a sentence end** | `the U.S.` no longer terminates a span. Denominator held, **0 truncations / 10 abbreviation-carrying feeds** |
| **the scope clause** | kept, **unproven**, free |
| **`read_ladder.py`** | two residue shapes + a MISATTRIBUTION audit column |

**Do not re-open** — the length "regression" (draw variance: the pre-clause band is 58–75 and the arm
finished at 60) · the recitation "rise" (the kickoff's baseline was all-rungs; the right one is 60%).

---

## 4. Three rules S107 earned, and the trigger is all that belongs in CLAUDE.md

- **A ROW CAN REPORT CLEAN BECAUSE THE FIX BEFORE IT MADE THE DEFECT LOOK GRAMMATICAL.**
- **A BASELINE COMPUTED ON A DIFFERENT DENOMINATOR IS NOT A BASELINE** — check the rungs, not just the n.
- **ONE DRAW IS NOT A BAND** — get the between-draw spread before calling an arm a regression.

Derivations are in [`lessons.md`](../../notes/lessons.md); the instrument caveats are in
[`tools.md`](../../notes/tools.md).
