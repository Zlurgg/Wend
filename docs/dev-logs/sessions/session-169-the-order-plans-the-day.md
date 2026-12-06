# S169 — the order plans the day: Apple's plan call takes the top of the list (2026-11-26, branch `planned-day`)

> Kickoff: [`session-169-kickoff`](../../plans/archive/session-169-kickoff.md). Plan: [`structured-day-plan`](../../plans/structured-day-plan.md).
> **The read:** [`session-169-position-probe`](../../plans/session-169-position-probe.md) (pre-registration, build findings, result).
> Host: `fm-writer` on the Mac, macOS 27.2.1 (Build 26B131). **Not a phone.** No prose was generated.
>
> **Done:**
> - **`fm-writer` takes an optional `schema`.**
>   - The ids go in as a plain list, and the schema is built in Swift: `StopId` `anyOf`, `stops` ×3, `turn {stop, fact}`.
>   - `text` is sorted-key JSON, and Apple's `jsonString` is recorded as `json_string`.
>   - Both `GenerationError` and `LanguageModelError` map to named reasons.
> - **`tools/plan_probe.py`:** call 1 built from a record's own bullets, in `determinism` and `position` modes.
> - **`tools/plan_rows.py`:** the §6.1 rows plus the position read, validated both ways on known answers. The validation found one defect, now fixed.
> - **12 fresh feeds from `wend-gen` driven by a stub writer** (no model; it names itself in `backend`). Then the 36-call position probe.
>
> **Tests: 945** (29 `androidApp` + 916 Android-host), **901 Native, 899 JVM, 15 `generator`, 129 js**. **None ran this session:**
> no Kotlin changed (Swift and Python only). Every date is S166's (`2026-11-25 12:05`) or S165's (`game-rules`, `11:54`), per `tools/test_totals.py`.
> The text path's byte-identity was checked by replay instead (below).
>
> Next: [`session-170-kickoff`](../../plans/archive/session-170-kickoff.md). The user chooses the arm.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session"* | asked for the scope, since S168 left it a recommendation |
| 2 | (chose) *"Probe + instrument (Recommended)"* | the whole session |

## 1 · Determinism under a schema: on content yes, on Apple's bytes no

- **The text path is unchanged.** Two S167 openers (Seaspray reach, Grand Junction control) reproduce byte-exact on their seeds, on the
  old and new binaries alike.
- **Two plan requests, each replayed 3× in two separate processes: the values are identical 6/6.** But `jsonString` came back in 4 and 2 distinct byte
  forms, because `turn`'s key order moves. `orderedKeys` moves too: one streamed call flipped it between snapshots.
  **Sorted-key `text` is byte-identical 6/6**, so the paired method holds for structured calls if comparisons key on canonical JSON.
- **The fields generate in declaration order.** The stream's first snapshot holds all 3 stops and an empty `turn`.
- **`anyOf` held: 0 out-of-list ids in 61 structured calls** on 27.2.1. It stays a live row.

## 2 · The position probe: MIXED by the pre-registration, and the habit is the TOP

12 fresh anchors. Each was planned three times: `order` (its seed), `order2` (seed+1, the between-draw band) and `shuffle` (same seed, a derangement within each block,
with ids numbered by the shown slot).

| | mean overlap of 3 |
|---|---|
| item, order vs order2 (band) | 2.33 |
| **item, order vs shuffle** | **0.75** |
| slot, order vs shuffle | 1.50 |
| chance (9/n) | 0.58 |

- **The verdict is MIXED.** *By item* fails (0.75 against a bar of 1.83). *By slot* meets I ≤ C + 0.5 and misses P ≥ I + 1.0 by 0.25.
- **It is the top of the list:**
  - Shuffled, 31 of 36 picks fell in the top fifth, with mean slot 0.11.
  - **7 of 12 shuffled plans are exactly `S1, S2, S3`.**
  - The last slot was picked 0 times in 36. That is the reverse of S105b's Bonsai (10 of 24 last) and the same as S163's free-write.
- **The P statistic under-reads it.** It matches against the ordered run's slots. Renton picks `[4, 5, 8]` on both seeds in feed order and `[1, 2, 3]`
  shuffled, so it scores P 0 and I 0. The seed-to-seed stability is the slot's, not the item's. This is recorded as a property of the statistic, and the verdict is not re-scored.
- Excluding the anchors with n ≤ 9 leaves the read unchanged: B 2.20, I 0.70, P 1.30, C 0.49.

## 3 · The other rows, and what they cannot see

- **Per arm (order / order2 / shuffle):**
  - `valid` 12 / 12 / 12, `dup` 0, `turn_off_plan` 1 / 0 / 1.
  - `reachable` 4 / 5 / 7, `far_leg` 0 / 1 / 0, `unknown` 8 / 6 / 5.
  - The plan call takes a median 2.3 s (max 5.0) on the host.
- **The fact row measures recitation.**
  - `verbatim` + `overlap` is 11 / 11 / 11.
  - But the fact is a copied description: a median of 27.5 words, up to 78, and 7 of 36 copy the whole line or description.
  - 3 of 36 append first-person register (*"pulled me into deeper connection with the local rhythm"*). That is S165/S166's finding again, inside a schema field.
  - So §7's *fact ≥ 20 of 30* would pass while measuring copying.
- **A correction to the plan doc:** pins carry **no lat/lng** in the record, only `km` from the anchor.
  - A pin-touching leg is therefore a triangle bound, and exact legs are only 5 / 7 / 14 of 24.
  - The plan arm needs pin coordinates serialised before its reach row means much.

## 4 · What it means

**On Apple the plan call's choice is mostly the list's order, from the top.** That makes the feed-order arm (§8), which sorts what sits at the top, the
likelier design. The plan arm would add the leg check and a smaller writer feed, not a choice. It is a steer: n=12, one re-seed, and the probe's prompt, not the arm's.
**The user chooses at S170:** feed-order only, or the plan arm with pin coordinates and a better fact row.

## Carried

- From S169:
  - Pin coordinates are not in the record.
  - The fact row can't tell a consequence from a recited line.
  - *"Boomi had no fuel"* reads `unfed`, a known miss.
  - `AppleNarrator` has no schema path and no host↔sim byte-check (plan §9 step 4), both deferred until an arm needs them.
  - The stub-feed method (`wend-gen` with a no-model writer) is new and unlisted outside this record and `tools.md`.
- From S168: the `anyOf` bug's status on 27.x is now 0 in 61 calls, which is not proof.
- From S167:
  - `looping` misses Baltimore's loop.
  - Far menu listings are never cut or ordered.
  - Pinless days run at 35%.
  - The blind pages are unplayed.
- From S166: the prompt echo, timetable openers.
- From S164/S165: wrong-place far-pin clues, pinless suburbs as mush, clue-side recitation, back-and-forth, °C recited.
- On `main`:
  - The clue-half arm.
  - Phone paragraphing.
  - `post_batch_check.py`'s *Siam* false fail.
  - The stale `ArmRails.kt:1014` comment.
