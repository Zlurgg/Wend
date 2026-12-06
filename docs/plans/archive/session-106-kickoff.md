# S106 kickoff — the images, and the first game anyone plays. Paste this to start.

> **S105 shipped a ranking fix and killed an experiment with its own control.** The clue lead now
> ranks by distance band rather than fame; a model-picks-the-clue arm turned out to be answering a
> list-position question and was reverted in full.
>
> Read: [`session-105`](../../dev-logs/sessions/session-105-the-pick-that-was-a-position.md).

---

## 0. The one-line version, and the ORDER

**PLAY ONE GAME FIRST. Then build the image channel.** Not in parallel, and not the other way round.

Playing is ~15 minutes and it is **an input to the build**, not a parallel chore: the flag channel's
only open question is *placement*, and placement cannot be decided without having sat through a rung
with nothing to say. S104 and S105 are both proof of the failure mode — **a session that opens on
something else does not reach the thing it was for.**

So, in order:

1. **Play one game to the end.** Long-press the hidden top-start corner is NOT needed — just play.
2. **Write the flag channel's read rows down** (§1 has a draft; revise it, do not skip it).
3. **Build the unit channel.** Supply is measured; the QID is the key.
4. **Batch, and read it against the rows from step 2.**

---

## 1. The images

**Revealed by default** (user, S105). Blur-and-click-to-reveal is a later refinement and is
deliberately not on the critical path — it changes placement from *a thing we serve* to *a cost the
player chooses*, which is a second decision.

Both channels are answered on supply and neither is ordered. Read
[`image-channel`](../image-channel.md) — both S103 answers are in it.

**The unit channel (flag as an upper-rung clue).** P41 at admin-1 is **29/31 (94%)**, 11/13 non-US,
and all four identifiable arrow-only units have one. **Build on the QID, never the label** — the
figures are a floor. **Placement is the open question and it needs a player**: served *instead of*
the text clue some of the time, at COUNTRY and REGION.

**Its read criteria are not our text counters.** Recitation, welds, grounding and the leak scan all
have nothing to scan on an image — every one of them would report a clean pass on a channel that is
failing. So the rows are human-read, and here is the **draft to revise before the batch** rather than
a reminder to invent one:

| row | what it asks | why it is not a counter |
|---|---|---|
| **resolves the unit** | after seeing the flag, could a player name the country/region? | the whole point of the channel |
| **resolves it TOO FAST** | does it end the game on the spot, before the ladder descends? | a flag is far less ambiguous than prose — the risk is the *opposite* of the clue's |
| **placement** | which rung did it fire on, and had that rung anything else to say? | the S103 answer was *supply is fine*; this is the open half |
| **the arrow-only rung** | did it fill a rung that previously had NOTHING? | the projected win, and it is **projected, not observed** |
| **repeat** | same flag twice in one game, or across a batch? | the unit repeats where the corpus is US-heavy |
| **degrade** | a unit with no P41 — does it fall back cleanly to text? | 6% at admin-1, so ~1 game in 16 |

**Two of these point opposite ways and that is deliberate**: *resolves the unit* and *resolves it too
fast* are the same measurement read at two thresholds, and a channel that scores well on the first and
badly on the second is worse than no channel at all.

**The pin channel.** Mean supply **0.98** named images per game, **44% zero** — so the 2–3 cap is
measured away and **the fallback is the design problem**, not the cap. If a cap is ever wanted back
the lever is primacy in the opener's feed, which is a decision about a surface S92 declared finished.

---

## 2. Play a game — and it is no longer optional

**Nobody has played since S100; that is now four sessions.** Every batch since is the scripted
auto-player, which structurally cannot answer *does this help a player*. S105's flag placement
question is blocked on it, so this is not a separate chore — it is an input to §1.

The human-read questions: *does each rung's clue help · does the ladder read as progress · is
reveal-and-advance fair · is clue latency tolerable*. And **watch a screen** for what no record shows:
the reveal's lead-in appending a beat after a bubble is already read, and the clamped frame.

**Two of the old questions are now answered and should not be re-asked:**
- **Clue latency** — COUNTRY ~26 s, everything below it 0.0 s (S105). The first clue costs; the rest
  are free.
- **The tap-fest cannot be eliminated** — settled by the user at S105 as a *finding*: we do not have
  the detail to narrow a player to a town. Do not re-open it as a defect.

---

## 3. Queued, small, and worth doing while the app is open

- **Clamp taps to the unit's bounding box.** Today a pin outside the unit is accepted, geocoded and
  then refused; the box is already computed for the camera, so the hit-test can be local and instant.
  **Keep the "that's outside" feedback** — a tap that silently does nothing reads as a broken map.
  True point-in-polygon stays Track-B.
- **The scripted player should miss INSIDE the country** (user, S105) — near-misses instead of
  12,000 km ones, which cuts guesses/game from a median of 8 toward 5 and shortens every batch.
  **Keep one far guess per game**: the wrong-country routing (5 of 70 guesses at S105, all routed
  correctly) and the FROZEN band are only exercised by a far miss.

---

## 4. Still owed, and what NOT to re-open

**Both lists live in CLAUDE.md and are not repeated here.**

- **Still owed** → CLAUDE.md → *Carried, unresolved*. New at S105: the **orphan possessive** is back
  (Singapore/Orchard, *"one of **'s** largest shopping malls"* — the class S103 fixed, so the fix is
  incomplete or this is a variant); **Iwakuni came out `unframed`**, no centre; and the **weld
  detector's false-positive class** (hyphenated transliterations — `Donghak-sa`).
- **Do not re-litigate** → CLAUDE.md → *Standing rules*. **Newly on that list: asking the model to
  pick from a list** (it answers by position, S105) and **leak by fame** (accepted under *derive,
  don't hand*).
- **Do not tune the edge cases** (user, S105). Madison's Lake Monona → Henry Vilas Zoo and Basel's
  Goetheanum → Birs are known imperfect leads and are **left alone**.

## 4. The context budget — the decision S103 deferred and S105 dodged

**58.4 KB auto-loaded** (CLAUDE.md 43.9 + this kickoff 7.0 + MEMORY.md 6.6) against a stated target of
**~40 KB**. S99 took it 108 → 60, S103 took it 70 → 56 — and both were *prunes*. S103's closing note
was that the next cut is **a decision about what stops being loaded**, not another prune. S104 and
S105 both added to it without making that decision. Make it here.

### Measured first, so this is a decision and not a guess

| section of CLAUDE.md | bytes | share |
|---|---|---|
| **Standing rules** | 14,741 | **34%** |
| **Parked, settled, and the doc index** | 8,966 | **20%** |
| Workflow | 4,330 | 10% |
| The agreed road | 3,445 | 8% |
| Persona discipline | 2,760 | 6% |
| everything else (10 sections) | 9,683 | 22% |

### Free wins — duplication, no decision required

- **The image entries in *Parked, not blocking* are now a COPY of §1 of this file** (P41 94%, mean
  supply 0.98, 44% zero). Two auto-loaded files stating the same numbers is exactly the test CLAUDE.md's
  own *Workflow* names. They are no longer *parked* — they are the live session. **Delete from
  CLAUDE.md, leave a pointer.** (~1.2 KB)

### The actual decision — four candidates, with what each costs to lose

| candidate | bytes | what it is | the risk of unloading it |
|---|---|---|---|
| Standing rules → ***On the code:*** | 2,664 | `named` is a proxy · a rail with two matching rules · a weld defeats the name-strip · abbreviation rails | these fire when **editing the clue/rail code**, not when planning or reading a batch — but S103 found archiving *by surface* nearly unloaded live lessons, so check each one survives in `lessons.md` first |
| The **Plans index** | 2,205 | ~15 plan docs, most `(done)`, each with a description | it is a **lookup table**; move to `docs/plans/README.md` and keep only the live ones inline |
| The **`@`-import convention** blockquote | 1,250 | how this file manages its own imports | needed **at session close only** → a close checklist |
| **Workflow's prune taxonomy + budget prose** | 2,785 | how to prune this file, and the four shapes | same — close-time instructions, carried every session |

**All four ≈ 8.9 KB ⇒ ~49.5 KB.** Add the duplication win and a tools-list compression (2,760 B of
2–4-line entries where `tools.md` already holds the detail) and it lands near **47 KB**.

### The honest part: 40 KB is probably not reachable, so decide the TARGET too

What remains after those cuts is the current state, the brief, the road, the conceit, the persona
doctrine, the carried list and the rules that actually fire — **none of it a copy of anything**. Getting
to 40 KB means unloading something genuinely live, and the candidates are *Carried, unresolved* (3,665)
or *The agreed road* (3,445), both of which exist to stop the project forgetting what it owes.

⇒ **Two options, and it is a user call:**

1. **Accept ~47 KB as the new target.** The number was set at S99 for a smaller project; the file has
   grown because the investigation has genuinely accumulated more settled knowledge, and a budget that
   forces the deletion of live obligations is the wrong budget.
2. **Hold 40 KB and pay for it** — the standing rules become a capped list where **adding one requires
   retiring one**, which forces the decision every session instead of deferring it.

**Do not do a fifth prune instead.** Four sessions have now proved that editing it down does not hold;
only removing a copy or unloading a category does.

## After this

**Then the opener's pin ranking** — the same distance-band fix, deliberately not applied at S105
because S92 declared that surface finished and it wants its own measured read (opener naming, shipped
leaks, length). The case is arguably stronger there: pin order is primacy, so the lead pin decides
what Pip's day is *about*, and leading a Castro game with Alcatraz is a coherence problem and a leak
at once.

**Then the split** — Track-B and the research write-up. The live table is in
[`session-93-the-clue-surface`](../session-93-the-clue-surface.md).
