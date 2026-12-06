# S164 — far pins to the clues: the reach arm (2026-11-24, branch `planned-day`)

> Kickoff: [`session-164-kickoff`](../../plans/archive/session-164-kickoff.md). **Done:** the kickoff's three open questions answered
> on S163's records before building, the **reach arm** built OFF (`…-distanceplan-reach`: the opener is fed only near-pins within 6 km,
> the rest go to the clue reserve), a fresh-agent review that caught **an instrument that would have faked the win**, and an n=30 paired
> batch: **PASSES, no veto** (`far` 18 → 11, flips 7 / 0). The reach arm is the trial's current best and S165's control.
> **941 tests** (29 `androidApp` + 912 Android-host), **897 Native, 895 JVM, 15 `generator`** (shared 16:34–16:38, `androidApp` and
> `generator` 16:34); **`game-rules` did not run** (unchanged; 129 js and its other suites are S162's, 2026-11-23).
> Commits: `b4ec6df` (arm + instruments + pre-registration), `7911805` (result). Next:
> [`session-165-kickoff`](../../plans/archive/session-165-kickoff.md), **on `planned-day`**.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"alright whats our next session"* · *"go ahead"* | the S164 kickoff, starting with the questions answerable on records |
| 2 | *"do we have anyway of knowing of if a clues is at the level of country, reigon or town at run time?"* | §2: the rung yes, the material's level no; a distance route ruled out |
| 3 | *"ok let me know when it lands"* | §4 the batch |
| 4 | *"reminder that we are looking for it to read well - interesting and tell a story while giving clues to the location · not just facts · sounds good so far"* | the bar for every read on the trial (§5); into the S165 kickoff and the opener-goal memory |

## 1 · The three open questions, answered on records (no batch)

- **The cap:** distance takes precedence and far pins are uncapped. `CLUE_RESERVED_PINS` protects the opener's floor, which the arm sets
  aside. The review then showed uncapping **buys the clues nothing**: the deal leads 3 slices of `CLUE_POOL_SIZE = 2` with the first three
  pins and queues the rest behind the menu fill. The reserve just records honestly.
- **No near pin:** over **361 unique anchors** (S140–S163) the opener gets no pin in **35%** against **10%** today; **25% newly lose every
  pin**. S163's 30: 7 (every one keeping 8–18 menu sights). The mush veto's case, not mitigated in code (*do not tune the edge cases*).
- **The clue side:** of S163's 48 far pins, 17 (control) / 22 (distance + plan) already reached TOWN clues through the unnamed fed pins;
  none leaked; the read was mixed — rivers as recitation, leads that put Pip elsewhere (*"on the island of Ishigaki"* for Taketomi), S105b's
  *fame rises with distance*.
- **A confound, counted and kept:** the OLDEST and WATER angle cells key on the FED pins, so 14 of S163's 30 games change their viable set.
  Pointing viability at unfed pins would ask about water Pip was not given; the read splits by angle changed vs held instead.

## 2 · Can a clue's level be known at run time?

**The rung, yes, by construction:** `cluePoolsFor` branches on `rung.kind` (TOWN: pins + menu via `dealTownCluePools`; COUNTRY/REGION:
the unit's own article via `buildUpperRungCluePool`), and each record carries `clue_reveals[].rung`. **The material's own level, no:**
nothing classifies whether a TOWN clue is really about the town. **A distance route to the REGION rung was checked and ruled out:** TOWN
`span_km` is empty on every record, REGION exists on 8 of 30 ladders and spans 23–2,500 km, and every far pin is 6–15 km out, so distance
cannot tell regional from neighbouring. Far pins stay TOWN material.

## 3 · The arm, the review, and the instrument it saved

`ArmRails.pinsWithinReach` (a recorded field, not an `OpenerRail`: the prompt does not change), `splitOpenerPinsWithinReach` in
`OpenerPins.kt` (partition at `STOP_FURTHER_KM`, then S98's split on the near pins), wired in `GameSession`'s one split site; the arm is
`distancePlanArm().copy(pinsWithinReach = true)`, tested equal to its control in every other field. Tests pin it on S163's real pins
(Sarajevo's mixed seven, Carrollton's all-far seven).

**The fresh-agent review found three things, all true:**
1. **`route_rows.py` matched only FED pins**, so a far pin the reach opener still named (from the article or recall) would vanish from
   `far` on the arm alone. **Validated both ways after the fix:** on a synthetic reach arm (S163's records with far pins moved to the
   reserve, text untouched) the old instrument read **13 → 8 with 5 control-only flips — exactly the pre-registered adopt bar, on identical
   text**; fixed, **13 → 13**, and S163's four arms unchanged. *A defect that pushes toward the expected answer is what an audit must catch*
   (S105) — caught before the batch because the reviewer read the instrument, not the arm (S103).
2. The cap reasoning overstated what uncapping buys (above).
3. **In newly pinless games far pins take every TOWN lead** — nearest-first cannot help when every pin is far — so the clue veto rows
   were split by newly pinless vs not.

New tool: `tools/clue_far_pins.py` (far pins through opener and clues; reproduces S163's 17 and 22).

## 4 · The batch: PASSES, no veto

n=30 paired on a fresh draw, fm-writer 26B131; wiring 30/30 (system, seed, pin sets identical; no reach opener fed a pin past 6 km). The
control read `far` 18 against S163's 13 — a draw with more far pins (55 against 48); the pairing is the control. Six angles changed, each
traced to the fed pins (Adelaide: Belair 13.9 km out, River Torrens 2.1 km in, so WATER became viable).

**`far` 18 → 11** (flips 7 / 0; angle held 14 → 9, newly pinless 6 → 3, rest 12 → 8), `maxkm` 6.4 → 3.5, opener leaks 1 → 0, `named` 4 / 4,
ends_clean 30 / 30, no runaways or loops, words 142 → 122, tense / timetable / recite 0 / 0 / 0. Far pins served in TOWN clues 17 → 27,
clue leaks 0 / 0. **Wrong place 0 → 2** against a line of +3 (Mataró's *"hermitage in Dosrius"*; Falmouth's carousel *"moved to the
island"*, i.e. Martha's Vineyard). **The mush read on the 7 newly pinless:** better 2 (London stops walking to Richmond Park; Falmouth's
control leaked), level 2, worse 3 (Concord a clear mush and out of order; Rømø thin without Marsk Tower; Bangkok marginal) — under the
line of 4. Full table: [`session-164-reach-arm`](../../plans/session-164-reach-arm.md) §Result.

**Limits:** one reader on the mush and wrong-place rows; wrong place one short of its line; the cost lands on suburbs whose only pins are
far.

## 5 · The bar, restated by the user

*"we are looking for it to read well — interesting and tell a story while giving clues to the location · not just facts."* It corrects
part of this session's read: the far-pin clues called *"good"* were judged on whether they identify the place, and several are bare
facts lifted from a description (*"272 steps — 141 ascending and 131 descending"*, *"139 kilometres long, draining an area of 2,622 km2"*).
**S165's reactions arm is aimed at exactly this:** a reaction that is a story beat and a clue at once, never a generic feeling and never a
recited figure. Every read on the trial now asks *does it read well and tell a story with clues in it?* before the counters.
