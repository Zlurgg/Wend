# S139 — THE GENERATOR: `wend-gen` WRITES WHOLE GAMES, AND THE MASK'S MISS IS NOT THE ACCENT

> **Built and committed** (`f80ca76`, `021a533`). The plan is
> [`web-generator-kmp`](../../plans/web-generator-kmp.md) §2, built as written apart from §3 below. Next:
> [`session-140-kickoff`](../../plans/archive/session-140-kickoff.md) — the `game-rules` split and js(IR).

---

## 1 · What was built

`generator/`, a JVM application on `projects.shared`, installed as `wend-gen`:

```
wend-gen --writer apple --fm-writer <binary> --n 15 --out <dir> [--anchors <ab-anchors.json>]
```

- **The arm is `armRailsNamed(null)!!`**, explicitly, on both `buildGameSession` calls; no flag for it.
- **`FmWriterNarrator` moved to `generator/`.** `HeadlessGameRead` lost its `wendFmWriter` branch and is the
  fake-writer check; `shared` lost the matching system-property forwarding and changed in no other way.
- **Timeouts** are `n × 5 min` for capture and for generate.
- **Exit 0** needs `BATCH_DONE`, a random draw, and a record with at least one clue for every anchor.
  **Exit 1** prints `NOT DRAWN:`, `MISSING:` or `NO CLUES:` and keeps what was written. **Exit 2** is a refusal.

## 2 · The exit check, read from the output

On the final code, `--n 2` on a fresh draw:

```
anchors: 2 of 2 requested
generate: BATCH_DONE — Ladder batch complete — 2/2 games played to game-sessions/.
wrote .../game-20261109-163142-ingolstadt.json
wrote .../game-20261109-163232-ravello.json
records: 2 of 2 anchors
exit 0

key-diff against F7's record, excusing only a path under an array empty on one side:
  ingolstadt  paths 186 vs 186  excused 0   ONLY IN NEW: []  ONLY IN F7: []
  ravello     paths 190 vs 186  excused 10  ONLY IN NEW: []  ONLY IN F7: []
arm_rails equal to F7's: both · resolvedTitle set on both · one backend string, macOS 27.2 (26B123)
```

`git_commit` reads `3502c27`, `HEAD` at the run, which predates the generator's own commit. Records are in
`docs/test-results/session-139/exit-final/` (untracked). An earlier pass (`exit/`, San Francisco/SoMa and
Paris/3rd) also passed, before the review's changes, and took **2 m 17 s** for capture and both games with the
test suites running beside it.

```
androidApp:testDebugUnitTest           29 run    0 failed  2026-11-09 15:09
generator:test                         14 run    0 failed  2026-11-09 16:31
shared:iosSimulatorArm64Test          783 run    0 failed  2026-11-09 15:10
shared:jvmTest                        780 run    0 failed  2026-11-09 15:09
shared:testAndroidHostTest            795 run    0 failed  2026-11-09 15:09
shared:wasmJsBrowserTest              779 run    0 failed  2026-11-07 16:10

androidApp 29 + shared Android-host 795 = 824 (the headline count)
Native 783 · JVM 780 · wasmJs 779 (each separate, never added in)
```

**wasmJs did not run this session;** its date is S137's. The `shared` and `androidApp` reports predate the
review's changes, which touched only `generator/`, `tools/` and docs.

**Exercised on the real binary:** a wrong writer, a stale `ab-anchors.json`, a missing binary and a malformed
`--anchors` (all exit 2), and a stub writer failing every call (0 of 1 records, `MISSING: London/Covent Garden`,
exit 1; run before the review's changes). **`NOT DRAWN:` and `NO CLUES:` are unit-tested only;** nothing has
produced either on a real run.

## 3 · The review (fresh agent, code against plan)

| finding | outcome |
|---|---|
| A failed fetch falls back to the curated list, so a "fresh draw" could be curated and exit 0 | **Fixed:** `resolvedTitle == null` stops the run, exit 1 |
| Clue failures are caught per attempt, so a game whose clues all failed counted as complete | **Fixed:** `NO CLUES:`, exit 1. One surviving clue still passes; that is the review gate's to see |
| A label listed twice needed only one record | **Fixed:** the count is a multiset |
| A malformed `--anchors` or an unreadable record threw past `exitProcess` | **Fixed:** refused before copying; a catch-all exits 1 |
| The mixed-backend check could not fire: one `--info` value per process, earlier records refused | **Removed.** The backend string is printed at the start |
| `git_commit` is the working directory's `HEAD`, and a stale `installDist` misnames itself | **Documented** in `tools.md`, not fixed |
| The timeout scaled on captured count, not `n` | **Fixed** |
| `count_mask_misses.py`: no writer filter, game count by label, an inaccurate docstring | **Fixed** |

**One addition to the plan:** an `--out` already holding `game-*.json` is refused on both paths, so a re-run
after a failure takes `--anchors` and a new directory. Otherwise the same anchors would double in one directory.

## 4 · The mask's misses

`tools/count_mask_misses.py`, read-only, opener and every clue row, served or not, over S133's 19 Apple games
(`arm-apple` + replacements; S136's blind read was of these same games, and no separate S136 Apple records exist):

```
19 Apple games on the mask arm · 90 surfaces scanned
lowercase word hits: 3 (['city', 'old', 'park'])
capitalised hits: 3, in 2 games
  Dorrigo National Park [TOWN] Dorrigo    …postcards from the Dorrigo Rainforest Centre…
  Cebu City             [TOWN] Cebú       …the image of the Santo Niño de Cebú was rediscovered…
  Cebu City             [TOWN] Cebu       …crossed by the Cebu–Cordova Link Expressway…
```

- **The accent is not the mechanism**, as the plan and S136b had it: the unaccented `Cebu` survives too.
  `anchorOwnNames` splits a label only on `/ , ( )`, so a multi-word label is one phrase, and its head word on
  its own is never covered.
- **The same shape appears earlier:** `Yeongdong County` (S126), `Altai Tavan Bogd National Park` (S126, S128).
  The earlier batches' `PHRASE` hits (`milan`, `bath`, `mission`) are substring matches and were **not read**.
- **No fix chosen; the review gate rejects these** (kickoff §2). 2 of 19 is one draw of a small sample: it sizes
  the gate's work at a game or two per batch of 15, and is no rate to quote.

## 5 · Also

`.claude/skills/close-session` and the two hooks landed in `3502c27`, before this session's code.
