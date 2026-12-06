# S145 — the percentile and the box (2026-11-11)

> Kickoff: [`session-145-kickoff`](../../plans/archive/session-145-kickoff.md). Plan: [`web-game-and-site`](../../plans/web-game-and-site.md) §7.
> The percentile → the box → the user plays. **The play-test moved to S146, its own session (user).**

## The user's calls

| # | the user's words | what was done |
|---|---|---|
| 1 | *"clues used count so if user makes a guess misses and it gives a clue thats the same is if they asked for it … We could simplify and just score on number of guesses and distance and ignore info given - lets do that we don't give the same amount of info for each one"* | **Clues dropped from the score** (`14233d6`). The clue half became a guess half. |
| 2 | *"okay move the play test to the next session its own session and we will do it then"* | The play-test is S146; the first batch moves to S147. |

## The score, as rebuilt

`gameScore(won, closestKm, guesses, rungs)`:

- **Distance (50):** unchanged. A win takes all 50; a miss gets 50 · e^(−km/1500) from the closest pin; no pin, 0.
- **Guesses (50), a win only:** `50 · (1 − (pins − 1) / (3 · rungs))`. Three pins per rung is the most the ladder
  allows (`GUESSES_PER_RUNG`, reset on advance, revealed after three). On a three-rung day that is 100 for a
  first-pin win, 94 for a second-pin win and 56 for a win on the ninth pin.
- **My call, not the user's: a miss earns none of the guess half.** Without it, one far pin then *give up* keeps the
  full guess half (~52) and beats a slow win. **The S144 clue score had the same hole**: giving up with no clue
  taken scored 50. With it, the slowest win (56) beats the best miss (50). It is pinned by `any win outscores any
  miss`. It was flagged to the user as a one-line change if they want misses to earn some of it.
- Refused pins are not counted, because only committed pins enter `st.pins`. The row still records `clues`, so the
  Firestore rules are unchanged.
- **Read off the page:** day 1, one wrong-country pin then a pin on Big Sur, showed **"Score 94 / 100"**, as computed.

## The percentile

- **The index was needed**, as the kickoff warned. Live probe: `day ==` alone returned 200, while `day ==` plus
  `score <` returned a **400 with a console link**. Declared in **`web/firebase/firestore.indexes.json`** (`day`↑ `score`↑),
  wired into `firebase.json`, deployed with `firebase deploy --only firestore:indexes`. It served after **~240 s**
  (polled). Before then the same query returned 400 *"That index is currently building"*.
- **`todaysRank`** in `record.js` makes two `runAggregationQuery` counts in parallel: `day == N ∧ score < mine`,
  and `day == N`. It returns null on any failure and does nothing when recording is off.
- **The order:** the reveal awaits `recordGame`'s status, ranks only on **200**, then fills an empty `.rank` line.
  This means the total always includes the player's own row, and a failed write shows no line rather than a short
  denominator.
- **The line:** `below / (total − 1)` over the others, and a tie is not "better than". **n = 1 says *"You're the first
  to finish today."*** (my wording; the kickoff left it open).

## The box

On the reveal, only when recording is on: *"Anything to add?"*, a textarea (max 2000, matching the rules) and Send.
Send stays disabled until there is text. It sends one `notes` row via `recordNote`. On 200 the box becomes *"Thanks —
sent."*; otherwise it offers a retry. The status is exposed as `wendNoted` for the driver.

## Read both ways, off the driver

| run | Firestore requests | result |
|---|---|---|
| unticked, day 1, first-pin win | **none** | `[null, null]`, no rank line, **no box**, score 100 |
| ticked, day 3 (no rows) | commit 200, 2 counts 200 | `{below 0, total 1}` → *"You're the first to finish today."*; note **200**, *"Thanks — sent."* |
| ticked, day 2 | commit 200, 2 counts 200 | score 47; rows below it: one (45) → `{below 1, total 5}` → *"Better than 25%"* = 1/4 |

- **Day 2's denominator holds two S144 rows from before `score` existed.** They count in `total` and can never be
  `below`: test-data residue, gone with the pre-launch delete.
- **The note row is NOT read back.** The rules make `notes` unreadable from the page, and the Firebase CLI has no
  document read. **Owed: the user checks the console** for *"S145 driver test note"*, day 3.
- `PAGE_VERSION` is now `s145`. **Test rows this session:** two games (days 2 and 3) and one note.

## Status

**Built:** the guess-based score, the percentile and the box, all read off the page both ways. **Not done:** the
play-test, moved to S146 by the user. Commits: `14233d6` score, `bc0f82b` percentile + box, `8bb1343` the move.

**Tests** (`tools/test_totals.py`): **854** (androidApp 29 + Android-host 825, `shared` ∪ `game-rules`), **Native
813 · JVM 810 · generator 14 · js 116**. **Only `game-rules` ran** (116 on all four targets, 2026-11-11). It is one
fewer than S144 because `ScoreTest` went from 10 tests to 9. `shared`, `androidApp` and `generator` are S143's
reports (2026-11-10), and no Kotlin there changed. `check_web_bundle.py` **PASS** (48/48 controls).
