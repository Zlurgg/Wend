# S169 — the position probe and the plan instrument (branch `planned-day`)

> Plan: [`structured-day-plan`](structured-day-plan.md) §6.2, §9. Kickoff: [`session-169-kickoff`](archive/session-169-kickoff.md).
> Host: `fm-writer` on the Mac, macOS 27.2.1 (Build 26B131). **Not a phone.** No prose is generated.

## The pre-registration (written before the probe ran)

**The question.** Does Apple's plan call choose by ITEM or by SLOT? This is S105b's shuffle control, which was measured on Bonsai.

**Design.** 12 fresh anchors, from `wend-gen`'s own random draw on the reach arm, with a **stub writer** (no model), so the
feeds are real fetches and no prose exists. Each anchor's plan call runs three times: `order` (feed order, the record's seed),
`order2` (feed order, seed + 1) and `shuffle` (the record's seed, candidates permuted within each block by a seeded
derangement). Ids are numbered by the slot **shown**, so `S1` is always the top line and an id label can never carry an item
across the shuffle. The prompt is in `tools/plan_probe.py` and is the probe's, not a tuned one.

**Why `order2` exists.** A changed prompt re-rolls the draw even on one seed (S152). So `shuffle` against `order` cannot be
expected to match perfectly, even for a model that chooses by item. `order` against `order2` is the band: how much the picks
survive a re-draw with nothing moved.

**Statistics** (`plan_rows.py --position`, validated both ways on synthetic answers before the run):
- **I**: mean item overlap, `order` vs `shuffle` (of 3).
- **P**: mean slot overlap, `order` vs `shuffle`.
- **B**: mean item overlap, `order` vs `order2` (the band).
- **C**: mean chance overlap, 9/n.

**The read, fixed now:**
- **BY ITEM** if I ≥ B − 0.5 **and** I ≥ P + 1.0. The picks survive a shuffle about as well as they survive a re-seed, and
  clearly better than the slots do.
- **BY SLOT** if P ≥ I + 1.0 **and** I ≤ C + 0.5.
- **MIXED** otherwise. Read it as *the order is partly choosing*. The feed-order arm is then a required control, which it
  already is (§7).
- **Also read:** the shuffled arm's mean slot and first/last counts. S105b's habit was the LAST item; a top-of-list habit is
  the one S163 described for the free-write.
- **Report both ways:** all 12, and excluding anchors with n ≤ 9 (chance ≥ 1.0, where overlap is cheap).

**What this cannot say.** n=12 with one re-seed per anchor steers; it does not conclude. It measures **this probe's prompt**:
the arm's call 1 will differ in wording, and a wording change re-rolls the draw.

## What the build found (before the probe)

**`fm-writer` takes an optional `schema`** (`ids` as a plain list plus three guide strings). The Swift side builds a
`DynamicGenerationSchema`: `StopId` (`anyOf` the ids) is defined once and referenced twice, then `stops` (an array of exactly 3)
and `turn {stop, fact}`. It returns `"structured": true`. Both `GenerationError` and macOS 27's `LanguageModelError` map to named reasons,
and a schema build error is `SCHEMA ERROR`. Files: `tools/fm-writer/fm-writer.swift`, `tools/plan_probe.py`, `tools/plan_rows.py`.

- **The text path is byte-identical.** Two S167 openers (Seaspray from the reach arm, Grand Junction from the control) replayed on their
  recorded seeds reproduce the recorded text exactly, on the old binary and the new one (same host build, 26B131).
- **Determinism holds on content, not on Apple's bytes.** Two requests (Port Angeles from S167, Kanazawa fresh), each replayed 3× in each
  of two processes: the **values** are identical 6/6. But `GeneratedContent.jsonString` came back in **4 and 2 distinct byte forms**
  (`turn`'s keys as `stop, fact` or `fact, stop`). `orderedKeys` doesn't fix it: one streamed call flipped it between snapshots.
  ⇒ **`text` is now the content with sorted keys**, byte-identical 6/6. `jsonString` rides beside it as `json_string`, a record and
  not a key. *The paired method holds for structured calls, provided the comparison keys on canonical JSON.*
- **Generation follows declaration order.** The stream's first snapshot holds all three `stops` and an empty `turn`, so §1.2's
  stops-before-hook is real. One call, Port Angeles.
- **`anyOf` held: 0 out-of-list ids in 61 structured calls** (6 + 6 + 12 determinism replays, 36 probe, 1 stream). The forum bug did not appear
  on `respond(schema:)` on 27.2.1. That's not proof: `valid` stays a live row.

**`plan_rows.py`, validated both ways on known answers** (S167 records with hand-written plans):
- **Reach:** Boggabilla `[Club, Boomi, Dthinna]` → `far_leg` (77.4 / 126.1 km). Port Angeles' three nearest listings →
  `reachable` (0.2 / 0.1). Grand Junction with a coordinate-less listing → `unknown`. Plus two pin cases: a pin bound of 0.0–1.8 km reads
  `reachable`, and a synthetic 20 km pin (bound 19.1–20.9) reads `far_leg`.
- **Fact:** a verbatim copy → `verbatim`; *"bistro fare"* on Boomi's turn → `elsewhere`; an invented storm → `unfed`; a reworded
  spa sentence → `overlap`. **Known miss:** *"Boomi had no fuel"* reads `unfed`, since no word of *"petrol station"* survives.
- **Structure:** an out-of-list id, `dup`, `turn_off_plan`, a truncated JSON (`parse_error`) and a refusal all fire.
- **Defect found by the validation and fixed:** `verbatim` was an unbounded substring, so the one-letter fact `x` read `verbatim`.
  It's word-bounded now.
- **The position read**, on synthetic picks: item-following gives item 3.00 / slot 0.33, and slot-following gives item 0.33 / slot 3.00.

**An instrument gap, and a correction to the plan.** §2 says pins *"have their own lat/lng in the record"*. **They don't:**
`near_pins` records only `km` from the anchor. So any leg that touches a pin is a **triangle bound** (|a−b| ≤ leg ≤ a+b), and a
bound that straddles 6 km reads `unknown`. The arm's record (S170) should **serialise pin coordinates**; until then a pin-led plan
can't read `reachable` or `far_leg` honestly.

## The probe's result (n=12 fresh, 36 plan calls, host macOS 27.2.1)

The anchors were drawn by `wend-gen` with a stub writer. The stub's `--info` names itself in every record's `backend`:
`docs/test-results/session-169/feeds/`. Raw output: `position.jsonl` and `position-read.txt` beside it.

```
mean overlap of 3:  item order/order2 2.33 (B)   item order/shuffle 0.75 (I)   slot order/shuffle 1.50 (P)   chance 0.58 (C)
each shuffled pick: follows item only 5   slot only 14   both 4   neither 13
order    mean slot 0.21  first 6  last 0   by fifth of list [21, 10, 1, 3, 1]
order2   mean slot 0.16  first 6  last 0   by fifth of list [25, 9, 2, 0, 0]
shuffle  mean slot 0.11  first 9  last 0   by fifth of list [31, 3, 1, 1, 0]
excluding n ≤ 9 (10 anchors): B 2.20  I 0.70  P 1.30  C 0.49   shuffle by fifth [27, 2, 0, 1, 0]
```

**The pre-registered verdict is MIXED.** *By item* fails: I = 0.75 against a bar of B − 0.5 = 1.83. *By slot* meets one condition
(I ≤ C + 0.5) and misses the other by 0.25 (P 1.50 against I + 1.0 = 1.75). Per the pre-registration, that reads as *the order is
partly choosing*.

**What the descriptive rows add (also pre-registered):**
- **The item barely survives a shuffle.** 0.75 of 3 against a chance of 0.58, while a re-seed with nothing moved keeps 2.33.
  The stability across seeds in feed order is the **slot's** stability, not the item's: Renton picks `[4, 5, 8]` on both seeds,
  and once shuffled it picks `[1, 2, 3]`, three different items.
- **The habit is the TOP of the list, not the bottom.** Shuffled, 31 of 36 picks fall in the top fifth, mean slot 0.11, and
  **7 of 12 shuffled plans are exactly `S1, S2, S3`** (6 of 24 in feed order). The last slot is picked **0** times in 36. That is the
  reverse of S105b's Bonsai habit (10 of 24 last), and the same top-down reading S163 measured in the free-write.
- **Why P under-reads it.** P counts slot matches against the ordered run's slots, so when feed order reached down (Renton, Kanazawa,
  St. John's) and the shuffle took the top, a top-of-list habit scores 0. That's a property of the statistic, recorded here. The
  verdict isn't re-scored on it.
- **Feed order reaches lower than a shuffle does** (mean slot 0.21 / 0.16 against 0.11). Something in the feed's own order sometimes
  pulls a pick past the top, but n=12 can't say what.

**The other rows, per arm (order / order2 / shuffle):**
- `valid` 12/12 every arm, `dup` 0, `turn_off_plan` 1 / 0 / 1.
- `reachable` 4 / 5 / 7, `far_leg` 0 / 1 / 0, `unknown` 8 / 6 / 5. Leg coverage is poor: of 24 legs per arm, the exact counts are
  5 / 7 / 14 (see the pin gap above).
- **Fact grounding:** `verbatim` + `overlap` is **11 / 11 / 11 of 12**, and `unfed` 1 each. **But the row is measuring recitation.**
  The "fact" is a copied description: a median of 27.5 words (range 2–78), and in 7 of 36 it is the stop's whole fed line or
  description. **3 of 36 append first-person register** (*"this discovery shifted my focus … deep historical layers"*, *"pulled
  me into deeper connection with the local rhythm"*), which is S165/S166's ask-buys-register, now inside a schema field.
  ⇒ §7's `fact verbatim + overlap ≥ 20 of 30` would **pass while measuring copying**. *A row the fix could buy its win with*: it needs
  a length or *"is it a consequence"* term before it can be a primary row.
- **Latency:** a median of 2.3 s per plan call, max 5.0 s, on the host.

## What it means for the trial (the user's call)

- **On Apple, the plan call's choice is mostly the list's order, from the top.** So *"the model chooses"* is largely *"the top three
  lines choose"*. The order already decides, which is what §0 feared and S163 saw in the free-write.
- **This favours the feed-order arm (§8).** If the top of the list is the plan, then sorting the list *is* planning, with no
  second call. What the plan arm still adds is the **check** (legs on chosen ids) and the **smaller writer feed**, not a choice.
- **If the plan arm is wired anyway**, two things must come first: pin coordinates in the record, and a fact row that can tell a
  fed consequence from a recited description.
- **Steer, not conclusion:** n=12, one re-seed per anchor, and this probe's prompt, not the arm's.
