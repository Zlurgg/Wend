# S170 — the sort built, the batch paused: the feed-order arm, OFF, pre-registered (2026-11-26, branch `planned-day`)

> Kickoff: [`session-170-kickoff`](../../plans/archive/session-170-kickoff.md). Plan: [`structured-day-plan`](../../plans/structured-day-plan.md) §7–§8.
> **The pre-registration and the handover:** [`session-170-feed-order`](../../plans/session-170-feed-order.md).
> Host: `fm-writer` on the Mac, macOS 27.2.1 (Build 26B131), the same build as S164–S169.
>
> **Done:**
> - **The user chose feed-order only** (recommended), over the plan arm.
> - **The arm is built, tested and left OFF:** `…-distanceplan-reach-feedorder` = `reachArm().copy(feedOrder = true)`.
>   - Lines go by distance band within each block: pins by sitelinks first, then listings in menu order, then items with no coordinates.
>   - Food is banded under its own heading, and nothing is added or removed.
> - **The real call site was checked with the stub writer** (no model): same lines, re-ordered, 4 of 4.
> - **Fixed a `route_rows.py` defect before any batch.** Its `top3` assumed pins came first. It now orders by the fed `user_message`,
>   and was validated both ways.
> - **Ran a feed-only check on 14 stub pairs:** pins in the top 3 went 20 → 5.
> - **Pre-registered and committed before the batch** (`75f8579`).
> - **The paired n=12 batch was started and the session paused** with control at 11 of 12 and feed-order not started. The handover is `282bd42`.
>
> **Tests: 952** (29 `androidApp` + 923 Android-host), **908 Native, 906 JVM, 15 `generator`**. All ran this session (`2026-11-26 19:45–19:46`).
> **js 129 did not run** (`game-rules` is untouched, dated S165 `2026-11-25 11:54`). Per `tools/test_totals.py`. The +7 is 6 builder tests
> and 1 arm test.
>
> Next: [`session-171-kickoff`](../../plans/archive/session-171-kickoff.md). Finish the batch, then read it.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session"* | asked for the arm, since the kickoff left it to the user |
| 2 | (chose) *"Feed-order only (Recommended)"* | §1–§3 |
| 3 | *"whats your read once it lands"* | said it had not landed, and gave the read's order and what it would watch hardest |
| 4 | *"anyway we can pause here and handover to another session?"* | the handover section and this close |

## 1 · The arm

**Code:**
- `buildItineraryUserMessage(feedOrder =)` and `stopDistanceBand` (`Prompts.kt`).
- `ArmRails.feedOrder` (`feed_order`; the label token is `feedorder`).
- Wired at `GameSession`'s one opener call site.

**What the sort does and doesn't do:**
- It's inert without distance tags. The arm's rail has them, and a test says so (*an arm can fire while inert*, S106 → S119).
- `PinPlacement` places nothing under the sort, because the band is the placement.

**`OpenerSlice` is not touched.** It's not a measured path and has no arm.

## 2 · The instrument defect

`route_rows.py` built feed slots from `menu` and `near_pins` and assumed S88's pins-then-sights. On this arm, `top3` would have read the
control's slots, and that's the row the arm exists to move. That is *a defect that pushes toward the expected answer* (S105) in mirror image:
it would have hidden the mechanism.

**`fed_order`:**
- It orders by the bullet each item owns in the recorded `user_message`. A bullet belongs to an item when it is the name exactly, or the name
  followed by ` (` or ` —`. Each bullet is claimed once.
- Anything with no bullet keeps the old order, after the found ones.

**Validated both ways:**
- 406 of 406 records from S163–S169 give the identical order.
- 16 feed-order stub records: the order moves on 15. The 16th is Mexico City, where no listing has coordinates. Bands never go down within
  a block, 16 of 16.

## 3 · The feed before the batch

**14 pairs:** 4 fresh anchors, plus S169's 12 re-run on reach so both arms share a fetch.

**Excluded:**
- **Two pairs, because the pin fetch itself drifted:** Munich came back with no pins on one run, and Mexico City with 1 pin against 2.
  *A control arm's job is to come back identical.* That's why the batch replay copies `itinerary-context.json`.
- **The weather lines,** which changed in the hour between runs.

**Top of the *saw and did* block:**
- Pins **20 → 5**.
- *Close by* items 10 → 33.
- Top-3 overlap 15 of 42.

The sorted tops run from Kanazawa's Kenroku-en and castle to Quirindi's supermarket, bowling club and pharmacy. So the **fame veto** and a new
pre-registered **co-op row** (the first named stop is a shop or service) are the arm's likeliest failures.

## Carried

- **The batch:** control at 11 of 12 at the close, and feed-order not started. If either arm is short, re-run both from scratch
  (never top up a draw). Steps are in the handover.
- **From S170:** the stub-feed method has a new use, the arm's feed diff, and needs its `tools.md` line updated. The S169 feeds can't be
  a matched control hours later, because the pin fetch drifts.
- **From S169:**
  - Pin coordinates are not in the record.
  - The fact row measures recitation.
  - `AppleNarrator` has no schema path. All three are parked with the plan arm.
- **From S167:**
  - `looping` misses Baltimore's loop.
  - Pinless days run at 35%.
  - The blind pages are unplayed.
- **From S166:** the prompt echo, timetable openers.
- **From S164/S165:** wrong-place far-pin clues, pinless suburbs as mush, clue-side recitation, back-and-forth, °C recited.
