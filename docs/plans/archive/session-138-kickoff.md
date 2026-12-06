# S138 kickoff — PLAN THE WEB PART: THE GENERATOR, THE GAME-RULES MODULE, THE PAGE

> **The plan is [`web-generator-kmp`](../web-generator-kmp.md) — §1's results are in; this session writes
> §2 (the generator) and §3 (the page) as buildable steps.** S137's record:
> [`session-137`](../../dev-logs/sessions/session-137-the-feasibility-checks.md).
> **The order the user set (S136):** S137 checks → **S138 plans the web part** → S139+ implements.
> **Planning only — do not build the generator, the module split or the page here.**

## 0 · Settled by S137 — do not re-derive

- **`shared` runs on the JVM and in the browser.** `jvm()` + `wasmJs` + `webMain` are committed and green:
  795 Android-host / 783 Native / 780 JVM / 779 wasmJs / 29 `androidApp`.
- **The Apple generator is buildable with no change to `shared`** (F1 + F4 + F5). `tools/fm-writer` is
  byte-exact with the iOS 27.1 sim on a recorded seed — **host and sim are one model, seed-paired.**
  `HeadlessGameRead` + `FmWriterNarrator` (jvmTest) are the working proof; step 2 lifts them into a CLI.
- **The game flow is kept (user)** — the page plays opener → guess → clues → reveal, never dumps the record.
- **Bonsai runs on Metal** (F6) — fallback/blog only; Apple is the writer (S136b).

## 1 · First, before planning

**The F7 read — the user's.** `docs/test-results/session-137/f7/game-20261107-155251-london-covent-garden.json`:
broken / OK / good. My notes, **unscored and not a read**: the COUNTRY and Elizabeth Tower clues read as
recitation; Big Ben is off-anchor (Westminster, not Covent Garden — S135's off-anchor stop again); one
verdict says *"feels like a dream"* (the conceit — but verdicts are bench-only, the web uses plain copy);
no region rung was dealt. **If the read says broken, that is a writer/pipeline finding for step 2, not a
reason to stop the plan.**

## 2 · The decisions the plan must make

1. **The `game-rules` module (F3's answer).** wasm ships every top-level `const val String` (44/44);
   js(IR) leaks nothing but fails 135/779 on Java-syntax regex. A module holding only what the page
   needs — `GuessScoring`, rungs, verdict copy, polygons — removes both by structure. **Decide its
   boundary from the page's call list (§6.2's states), not from a guess at what is "rules".** Then pick
   wasm vs js(IR) *for that module* — re-run F2/F3 on it is step-3 work, not this session's.
2. **The generator CLI's shape** — `wend-gen --writer apple --n 10 --out <dir>`: where it lives
   (`generator/` JVM app vs `shared` jvmMain), **passes the arm explicitly** (`buildGameSession`
   defaults to `BASELINE`; S137 F4), writes `sw_vers` and the writer's backend into every record (§2).
3. **The js-joda import** — ktor-js pulls `kotlinx-datetime`, so the loader imports `@js-joda/core`
   bare. The `game-rules` split may remove ktor from the page entirely; check that before solving it.
4. **The review gate and export** — `web-game-and-site`'s G-steps stand; F3's grep runs on every export.

## 3 · Carried into the plan, not decided here

- **Writer-independent defects (S136b):** the mask missed *Dorrigo Rainforest Centre* and the accented
  *Santo Niño de Cebú*; off-anchor stops broke both writers. They belong in step 2's scope or the review
  gate — size them on the corpus first (*probe the data before picking the fix*).
- **macOS 27 deprecations** (`GenerationOptions.init(sampling:)`, `GenerationError`) — app and
  `fm-writer` move together, by differential. **Grapheme vs UTF-16 cap** — a runaway cap, note only.
- **G3** and **sizing the off-anchor stop** — only if the user asks.
