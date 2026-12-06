# S169 kickoff — the position probe and the plan instrument (branch `planned-day`)

> **On branch `planned-day`.** Plan: [`structured-day-plan`](structured-day-plan.md) (read it whole, especially §0, §1.3, §6 and §9).
> Trial: [`planned-day-trial`](planned-day-trial.md). Last session: [`session-168`](../dev-logs/sessions/session-168-the-structured-day-planned.md).
> Nothing touches the main docs or `APPLE_DEFAULT`. Bonsai's route is untouched.

## Scope (recommended at S168, not yet the user's decision; confirm at the start)

**The probe and the instrument, not the arm.** Two cheap measurements decide whether the plan arm is worth wiring:
1. **Is a structured call byte-deterministic on a seed?** The paired method rests on it, and Apple doesn't document it.
2. **Does the plan call choose by item or by slot?** This is S105b's shuffle control, on Apple. If it chooses by slot, the order is
   doing the choosing, and the trial goes to the feed-order arm (plan §8).

## Steps (plan §9, steps 1, 3 and 5, plus what they need)

1. **Re-read §1.3's sources** (the docs move).
2. **`fm-writer` gains an optional schema request.** The ids are passed as a plain list. The Swift side builds a
   `DynamicGenerationSchema`: `stops` is an array of exactly 3 `anyOf` ids, then `turn {stop, fact}`. It returns `jsonString`.
   - **Text requests must stay byte-identical:** re-run one S167 opener on its seed.
   - Map both `GenerationError` and iOS 27's `LanguageModelError` to named reasons.
3. **A probe script, not the arm:** build call 1's candidate list from S167 records' `user_message` bullets, with ids, and call `plan`.
   - **Determinism:** one request × 3 replays, expecting identical JSON.
   - **`anyOf`:** count any id outside the list.
4. **`tools/plan_rows.py`** (plan §6.1): `valid`, `dup`, `turn_off_plan`, legs (haversine, `unknown`), `reachable` / `far_leg` with the raw max
   leg, the fact's grounding (`verbatim` / `overlap` / `elsewhere` / `unfed`), and the position histogram.
   - **Validate both ways on known answers first** (plan §6.2: Boggabilla's far plan, Port Angeles' near one, Grand Junction's `unknown`,
     and the four fact cases).
5. **The position probe:** 12 fresh anchors (`draw_anchors.py`), each planned twice on one seed, in feed order and shuffled, with the
   permutation recorded. Read the mean slot and the slot histogram against item identity. **Write the read before deciding.**
6. **Report to the user:** deterministic or not, by slot or by item, and the fact-grounding rate. The user decides between wiring the plan
   arm (S170) and going to feed-order only.

## Cost

About 24 short plan calls plus 3 replays, and no prose generation. The host is `fm-writer` on macOS 27.2: label it as such, and print
`fm-writer --info` into the results.

## Read first

- [`structured-day-plan`](structured-day-plan.md), whole.
- [`tuning-rules.md`](../notes/tuning-rules.md), whole (it fires on `fm-writer.swift`).
- `lessons.md` §S105b: the shuffle control and how it was read.
- [`the Apple verdict`](../notes/apple-foundation-model-verdict.md) §a.1 (determinism) and §0c (the host model).

## Carried

The same list as [`session-168`](../dev-logs/sessions/session-168-the-structured-day-planned.md) §Carried.
