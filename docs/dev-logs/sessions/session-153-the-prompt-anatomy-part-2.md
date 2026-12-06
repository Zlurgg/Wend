# S153 — the prompt anatomy, part 2: the inherited clauses on Apple, and why one-at-a-time was not enough (2026-11-16)

> Kickoff: [`session-153-kickoff`](../../plans/archive/session-153-kickoff.md). Arms + both reads:
> [`session-153-anatomy-arms`](../../plans/session-153-anatomy-arms.md). The map: [`prompt-anatomy.md`](../../notes/prompt-anatomy.md) §4b.
> Results (gitignored, local): `docs/test-results/session-153/` (`pass/` n=12 × 14 arms, `confirm/` n=30 × 3). The blind files,
> keys and labels and the Canberra probe are in the session scratchpad and were not kept.
> **Twelve inherited clauses were each removed once from the process arm at n=12, the ten that read inert were composed for
> an n=30 confirm, and the carry-sentence fix rode along.**
> **Result:** *"Close on one detail, then stop"* is load-bearing and does double duty. **The ten inerts composed thinned the
> opener to three bare names and were rejected** on the user's pre-registered thinness veto. **`-onway` adopted: the process
> arm is now `seeded-default-joined-past-trim-onway`.**
> **881 tests** (29 `androidApp` + 852 Android-host), **840 Native, 837 JVM**, 15 `generator`, 116 js. `shared` ran today on all
> three; `androidApp` (11-13), `generator` (11-13) and `game-rules` (11-12) did not.
> Next: [`session-154-kickoff`](../../plans/session-154-kickoff.md) — the process work deferred from S152, on the settled prompt.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session"* | Kickoff §1 built as 13 arms from `-trim` (12 removals + `-onway`), tests pinned to the pre-change S152 record, pre-registered, `b87baa9`; one n=12 pass. |
| 2 | *"ok, ping me when the batch lands"* · *"how's the batch going?"* | Progress from the record count; first-look counters when it landed. |
| 3 | *"do you have the context or do you want a fresh session for that"* | Kept here; **the blind read went to a fresh subagent**, because I had seen the counters and would read anchored. |
| 4 | *"go ahead"* | Targeted reads by me; blind read by the subagent; unshuffled; `5fc2a80`. |
| 5 | *"run it here — remember the goal is the story of the day out with the clues in it via the locations + details (activity done there), so trimming too much gets us back to just 3 statements"* | **Pre-registered as a VETO row** on the bracket (≤85w, shortest, per-stop *did Pip do something*). Saved to [[feedback-opener-picture-not-answers]]. It is what rejected `-trim2`. |

## 1 · The arms

Each one is `seeded-default-joined-past-trim` with one clause removed. `plainTask`'s closing sentences became `TaskStory` slots
(specifics, naming, close), `assemble` took the rules header, and the rail gained `countryName`/`weatherFelt`. All defaults
are byte-exact: `-trim` is pinned to `session-152/confirm/…-apsley-falls.json`, and the S132 and S150 pins hold. App rebuilt,
dylib `cmp`-identical, arm names grepped in UTF-16LE with a nonsense control. Host macOS 27.2.1 (26B131).

## 2 · The n=12 screen (167/168, wiring 167/167)

The full table is in the plan.
- **U18's target is load-bearing, and double duty.** Story 9 → 5, list 0 → 4, recitation max 29 copied six-word spans. But the
  stock close goes (end frame 3 → 0).
- **Ten read inert:** S2+S6, S4's list, S8, S12, S14, U1, U9, U14, U15, U16. Present tense was **zero on every arm**, and no
  arm invented a name, number or quote. The name counter was checked on four planted names first.
- **Scoping was held out** against its pre-registered verdict. Its one failure (Narrabri reciting trail specs) is the one it
  exists for, and it matches S120's.
- **The determinism check passed by itself.** Chicago/Loop had no weather block, so `-nofelt`'s prompt was identical to the
  control's, and its opener came back byte-identical.
- **All 4 blind-broken openers are mask misses** (*"Iguazú"* ×3, *"St. Mary's"*).

## 3 · The n=30 confirm (90/90, wiring 60/60)

- **`-trim2` REJECTED.** Canberra: *"Naas River / Bimberi Peak / Corin Forest Mountain Resort"*. List 2 → 4, stacks 5 → 8,
  `named` 3 → 2, ranked below the control in 19 of 30 places (the rank was not pre-registered).
- **The Canberra probe** (`fm-writer`): the record replays byte-exact, then 10 seeds × 4 half-crossings. **0/10 bare lists
  anywhere**, so it is a low-rate draw. **The task/user half thins the openers** (median 87 vs 113); the system half does not.
- **`-onway` ADOPTED.** Bearings 12 → 7, end frame 11 → 12, every guard inside 3. The blind rank leans against it (12–18,
  p = 0.36), so it is a caveat, not a gate.
- **Mask misses again:** El Malpais ×3, *"Pyeongtaekho Lake"*, *"Danyanggang Jando Trail"*.

## 4 · What it adds to the deliverable

- **Clauses inert one at a time are not inert together.** It is a new tuning rule; the evidence is in `lessons.md`.
- **The transfer table** (anatomy §4b). Of eight clauses with a verdict on both models, four transfer and four do not. **The
  structure transfers** (count, length bound, arc contrast, the close's focus). **The compensations do not** (florid length,
  tense drift, thin naming, weather recitation).
- **S152's *"bearings 5 → 1"* is 5 → 3.** Its regex was never saved. The bearing row now lives in `story_rows.py`.

## 5 · Commits

`b87baa9` arms + pre-registration · `5fc2a80` screen read, `-trim2`, confirm pre-registered, the bearing row · `aaa3f67` confirm
read, anatomy §4b, lesson + tuning rule · this close.
