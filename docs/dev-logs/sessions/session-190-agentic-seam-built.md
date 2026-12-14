# S190 — `agentic-seam` built: the web planner dropped, one `DayFeed` seam, byte-identical by differential (2026-12-14, `agentic-day`)

> Kickoff: [`session-190-kickoff`](../../plans/archive/session-190-kickoff.md). Plan: [`agentic-seam`](../../plans/agentic-seam.md)
> (*Built (S190)* holds the deviations and the result). Findings: [`agentic-day-findings`](../../notes/agentic-day-findings.md).
>
> **Done:** step 0 (suites, the differential fixture on S189's frozen inputs, the before-runs, a MapKit smoke); step 1, the drop
> (`f600fb9`); step 2, the seam (`4296fd9`); the differential after each step; an adversarial review (`78d7709`, nits); docs and
> `ListDayReplay` (`d0ce101`). **Not merged, not pushed: the user's call, moved to S191 for context.** Credits: 3 (the MapKit
> smokes' web fallback; the open arm replayed its frozen food, 0).
>
> **Tests** (all ran this session, game-rules untouched):
> ```
> androidApp:testDebugUnitTest           29 run    0 failed  2026-12-14 17:06
> game-rules:testAndroidHostTest        129 run    0 failed  2026-12-08 11:58
> generator:test                         35 run    0 failed  2026-12-14 17:06
> shared:iosSimulatorArm64Test          866 run    0 failed  2026-12-14 17:06
> shared:jvmTest                        865 run    0 failed  2026-12-14 17:06
> shared:testAndroidHostTest            881 run    0 failed  2026-12-14 17:06
>
> androidApp 29 + (shared ∪ game-rules) Android-host 1010 = 1039 (the headline count)
> Native 866 · JVM 865 · generator 35 · js 0 (each separate, never added in)
> ```
> From 1074 / 901 / 899 / 43: step 1 removed 38 shared tests (the planner's, the research pass's, `-planner`'s; two generic session
> tests ported onto `agentic-mapkit`) and 8 generator tests (`plan-spike`, `stop-distance`, `replayJson`, the replay flag); step 2
> added `DayFeedTest` (3); `ListDayReplay` is one gated JVM test that prints *skipped* without its flag.
>
> Next: [`session-191-kickoff`](../../plans/session-191-kickoff.md): **the fast-forward, if the user says so.**

## The user's calls (S190)

- "next session": build it per the kickoff; the plan approved in plan mode.
- At the end: **what does a merge change for main's three routes?** Answered from `git diff main..agentic-day` (below).
- **Close here; merge in a fresh session**, for context.

## What was built

- **Dropped:** `agentic-day`, `agentic-day-research`, `agentic-open-planner`; `ArmRails.agenticResearch`; the plan replay, the research
  pass, the planner prompts, provenance and clue reserve, and the `AgenticRecord` fields only they wrote; `wend-gen plan-spike`,
  `hit-count`, `stop-distance`, `--replay-plans`. **Kept on purpose:** `StopResearch`/`ResearchRequest`/`HitCount` whole (the open
  arm's `open-day.json` is decoded by the strict `BatchJson` inside a `runCatching`, so a dropped field would un-freeze S189's food
  silently), `fm-writer`'s Swift tool sets, `"replay": null` on the wire.
- **The seam:** `game/agentic/` (`DayFeed.kt`, `AgenticDay.kt`, `ListDay.kt`, `OpenDay.kt`). `GameSession(dayFeed: DayFeed? = null)`
  replaces five parameters and reads no `ArmRails.agentic*` flag; `dayFeedFor(rails, …)` is the one factory. `OpenDayFeed` owns the
  frozen `open-day.json` through `beginRun`. The list arm's source is `PlaceSource` (`list`, `detail`); `MapKitPlaceSource` holds the
  MapKit specifics over the `PlaceHarness` transport, so an Android source is a second implementation.
- **Deviations** (in the plan): `harness/OpenData.kt` stays in `harness` (`Anchor.open` is its `OpenPin`); `dayFeedFor` refuses
  `agenticDay` with no feed named, where the old `when` fell to the web planner; *"no place harness wired"* → *"no place source wired"*.

## The verification

- **The fixture is the before-run, not S189's records:** on the 12 `k=1` rows the angle rotation lands on other cells than in S189's
  36-row batch (`rotationIndex = rotationCounter++`), so main's task line differs from S189 on the opening clause alone; no other byte.
- **Differential** (`docs/test-results/session-190/diff.py`, barred: system, user message, opener, masked opener, near-pins, `agentic`
  on shared keys): main and `agentic-open-position` **12/12 byte-identical after step 1 and after step 2**, clues too; the open arm
  spent 0 credits (its frozen food decoded).
- **The MapKit smoke moved, and MapKit moved it:** the same `restaurant` search returned *Taberna Espanola* where an hour earlier it
  returned *Bar Nacional*, so pass 1 was fed another list and chose another eat. A control on a moving source cannot come back
  identical (S112), so the arm was exonerated by replay: **`ListDayReplay`** feeds the before-record's own calls (name and query
  checked) and plan through `MapKitPlaceSource` + `planFromList` and gets the record back byte for byte; the after-record too;
  one `fed_text` byte changed fails it on the list assertion.
- **Adversarial review** (fresh agent, the diff and the plan): the freeze ordering, the strict-decode fields, `MapKitPlaceSource`
  parity call by call, progress lines and the log tag, the POSITION record, the factory, the readers of removed fields, all clean;
  five stale KDoc nits fixed.

**Defects of mine caught on the way:** a global replace took `replay_misses` out of `StopResearch` (would have silently un-frozen
the open arm's food; restored before any run); `RESEARCH_TOOLS` cut while still used; a debris fixture joined on a space the
splitter does not split; moving `OpenData.kt` would have pointed `harness` at `game.agentic`; a co-author trailer on step 1's first
commit (amended out).

## What a merge changes for main (the answer at the close)

From `git diff main..agentic-day` on main's path: **one text change** — `rungSentences` no longer ends a sentence at a list number
(S183; 20 of 15,691 descriptions moved, 4 dangling numbers gone, 0 new fragments), the only change to what the writer is fed on either
route, and the one item not re-measured here since both sides of S190's differential had it; the near-pin query also selects `?loc`
(already bound; same rows); records gain OFF/null fields (`arm_rails.agentic_*`, `open_picker`, `pin_centre`; `opener_cell.agentic`,
`pin_centre`). Everything else is behind switches OFF on `APPLE_DEFAULT` and `ArmRails.DEFAULT`; `androidApp/`, `iosApp/`, `web/`
untouched. Offered: a paired `main` vs merged batch to measure the list-number fix.
