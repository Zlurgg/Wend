### Session 13b — Infrastructure cleanup before Session 14

**Pure infrastructure session.** No prompt changes, no model changes, no investigation data. Scope shrank from the handover's five decisions to three after the user pushed back on Decision 1 (Geoapify swap): same OSM source, only solves reliability, not the S13a "not enough detail" finding — folded into S14 where the data-layer rewrite happens anyway. Net: ~3 hours instead of the handover's 4-5.

#### Decision 1 reframed — Geoapify is reliability, not richness

The handover's first decision treated the Overpass swap as a generic infrastructure win. The reframe surfaced what it actually is:

- **Geoapify uses the same OSM source.** It's a hosted instance with a commercial SLA and a JSON wrapper. It doesn't add a single cultural / sensory / locale-distinctive field that the S13a observation calls out as missing.
- **What it does solve is the 504 failure mode** — the public `overpass-api.de` instance going dark mid-game. That's a real UX bug. But it's also a UX bug that S14's Path C work will need to solve anyway (Wikivoyage layer + a sustainable feature source under it).
- **Folding into S14** keeps the data-layer rewrite one coherent edit rather than splitting it: pick the OSM feature source, pick the Wikivoyage layer, design the merged menu shape, all in one session against one fixture. Touching `buildMenu` twice (once in S13b for Geoapify, once in S14 for Wikivoyage) was the alternative.

Self-hosted Overpass was the other live option at this decision point. Same logic — pure reliability swap, no enrichment, fold into S14.

The cleanest framing the conversation surfaced: **the harness-era confusion has been treating "what's our data source" as a reliability question. After S13a, it's a richness question. Anything that only answers the reliability half belongs in the same session as the richness half.**

#### What got built (three items, ~3 hours)

##### 1. Per-session game recorder

The harness has had structured batch JSON since Session 5. Live games have been fire-and-forget — opener + clues generated, displayed, lost. S13b closes that gap with a single per-game JSON written at game-end to `externalFilesDir/game-sessions/`.

Schema is **verbatim runner cells + interactions**:

```
session_id, session_label, started_iso, ended_iso, outcome,
device (DeviceInfo), model (ModelInfo), git_commit,
anchor_label, jittered_coord, lens_rotation (List<String>),
opener_cell (TwoStageOpenerCell or null),
clue_cells (List<MultiCandidateClueCell>),
guesses (List<{text, submitted_iso, matched}>),
clue_reveals (List<{lens, revealed_iso, anchor_leak}>)
```

Verbatim cells means existing harness tooling reads game JSONs the same way it reads probe batch JSONs — no parallel schema to maintain. The recorder is a thin glue layer (one file, ~110 lines including the dataclasses) — the heavy lifting is already inside `TwoStageOpenerRunner` and `MultiCandidateClueCellRunner`.

`GameSession` accumulates the record incrementally as the game progresses — opener cell when `generateOpener` returns, each clue cell as the prefetch loop surfaces it, guesses on submit, reveals on tryFulfillClueRequest. `endGame(outcome)` seals and writes. Game-end mid-prefetch produces a record with N<6 clue cells, not a crash.

Storage path is `externalFilesDir/game-sessions/{session_id}.json` — sibling to harness `test-results/`, app-scoped (no permission required), pullable via `adb pull`.

##### 2. GameSession helper refactor

`generateOpener` and `generateClue` previously extracted just the `OpenerInfo` / `String?` they needed from the runner cells, then discarded the cells. The recorder needs the cells verbatim, so:

- `generateOpener(anchor)`: now returns `Pair<OpenerInfo, TwoStageOpenerCell>`.
- `generateClue(opener, lens)`: now returns `MultiCandidateClueCell?` instead of `String?`. Caller unwraps `.responseText`.

Small change but it lifts a layer-collapse — the cells were the right boundary all along; the harness scope just hadn't surfaced them.

`GameSession` constructor gains optional `recorder`, `modelName`, `modelPath`, `gitCommit` parameters so tests can omit the recorder and the production path stays one call from `WendApplication`.

##### 3. GemmaEngine benchmark log noise

S12.6 surfaced that `Conversation.getBenchmarkInfo()` throws `INTERNAL: Benchmark is not enabled` in LiteRT-LM 0.12.0 because `BenchmarkParams` isn't a public setter on `EngineConfig`. The runners catch the throw, store `-1.0`, and log a WARN per `generate()` call — six per game (one opener writer + five clue cells, give or take).

S13b adds `@Volatile var benchmarkUnavailableWarned: Boolean` to `GemmaEngine` and:
- First failure logs one WARN with the 0.12.0 explanation.
- Subsequent failures silent.

Honest about the limit (tells the next dev where the wall is) without flooding the playtest logcat.

#### Verification snapshot

Pixel 8 emulator, single playtest game:

- **Engine load**: one WARN line at `WendApplication.kt:75` for the GPU backend fallback — pre-S13b behaviour, unchanged.
- **First `generate()` call** (opener writer): one WARN reading `BenchmarkInfo unavailable in LiteRT-LM 0.12.0 (BenchmarkParams not exposed); suppressing per-call warnings. Cause: ...`. Per-cell WARN behaviour has stopped.
- **Subsequent generates** (5 clue cells × 3 candidates ≈ 15 calls): zero new BenchmarkInfo lines. Cleanup works.
- **Game end**: `SessionRecorder: Wrote /storage/emulated/0/Android/data/uk.co.zlurgg/files/game-sessions/game-20260617-091400-cornwall-st-ives.json`.

Pulled the JSON, parsed:

```
session_id:       game-20260617-091400-cornwall-st-ives
outcome:          GAVE_UP
anchor_label:     Cornwall / St Ives
jittered_coord:   {lat: 50.216, lng: -5.492}
lens_rotation:    [WALKER, FORAGER, LINGUIST, SOUND, ARCHITECT, WATCHER]
guesses:          2 entries  ("York" / "cambridge", both matched=false, ISO timestamps)
clue_reveals:     2 entries  (WALKER + FORAGER, both anchor_leak=false)
opener_cell:      full TwoStageOpenerCell preserved (menu, planner, picked_items, writer_attempts)
clue_cells:       6 entries  — full prefetch ran to completion before game-end
file size:        41 KB
```

Tests: 175 unit tests pass (10 new SessionRecorderTest, 165 existing). `assembleDebug` green.

#### Side observation (not a regression, not a finding)

The pulled JSON shows the opener text contains `"in St Ives"` verbatim — the model wrote the city name into the opener. That's the opener-side anchor-leak class that's been present since the S12 architecture: `detectAnchorLeak` runs only on revealed *clues*, not on the opener. The opener is generated whole and shown whole; if it leaks, the user just gets the answer up front.

Mentioned here only to confirm the recorder is capturing the truth — the JSON has `clue_reveals` correctly showing `anchor_leak: false` for both revealed clues, because the leak is on the opener path, not the clue path.

Whether the opener path should run through leak detection is a separate Session 14+ design conversation — Path C will reshape what the model does with locale data, so the leak-detection envelope is going to change anyway.

#### What S13b does NOT do

- No Geoapify or self-host swap. S14 owns the data-layer rewrite end-to-end.
- No Wikivoyage integration. S14.
- No prompt changes. S13b touched no prompt files at all.
- No UI changes. The recorder runs invisibly; the BenchmarkInfo cleanup is logcat-only.
- No leak detection on the opener path. Existing behaviour, not in scope.
- No iOS work. Android-only.

#### What S14 inherits

The recorder is **the analytical instrument** S14 needs. Path C's measurement question is "does richer data close the S13a 'not enough detail' gap?" — answered by reading recorded games against an existing baseline (the pre-S14 game records) and against a Path-C-modified game records, comparing on locale-distinctiveness signals in the opener + clue cells.

Without the recorder S14 would be measuring against playtest impressions. With it, S14 has structured artefacts to compare row-by-row.

The runner-cell shape S13b chose (verbatim, not summary) is load-bearing for this — Path C will likely add new fields to the menu construction step (Wikivoyage prose, country facts), and existing tooling needs to read the new fields without a parallel schema.

#### Methodology principles touched

None directly. S13b is infrastructure — no probes, no measurement, no principle surfaces from this kind of work. The closest thing is the *constraint* it imposes on S14: principle #22 (scorer measures; the prompt enforces) carries over to *the recorder records; the analysis interprets*. Don't bake interpretation into the recorder schema.

#### Headline

The Overpass swap collapsing into S14 was the right call — the framing the conversation surfaced (reliability vs richness) generalises. Anything that only answers the reliability half of a question belongs with the richness half. S13b shipped its narrower scope cleanly: the recorder + the log cleanup are the analytical instrument for S14 and beyond, the playtest verified both, and the cost was three hours instead of the handover's five-with-Geoapify.
