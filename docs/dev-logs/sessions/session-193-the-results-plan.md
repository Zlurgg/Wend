# S193 — the results plan: two readers, one page, and a source for every cell (2026-12-21, `main`)

> Kickoff: [`session-193-kickoff`](../../plans/archive/session-193-kickoff.md). Output: [`results-writeup`](../../plans/results-writeup.md),
> **signed off by the user**.
>
> **Done:** goal 2 planned. Planning only; no code, no batch, credits 0. Commit `32ba583` (the plan, pushed), plus this close.
>
> **Tests:** no Kotlin was changed, so no suite ran this session. `tools/test_totals.py` reports S191's run:
> ```
> androidApp:testDebugUnitTest           29 run    0 failed  2026-12-14 17:24
> game-rules:testAndroidHostTest        129 run    0 failed  2026-12-08 11:58
> generator:test                         35 run    0 failed  2026-12-14 17:06
> shared:iosSimulatorArm64Test          866 run    0 failed  2026-12-14 17:06
> shared:jvmTest                        865 run    0 failed  2026-12-14 17:06
> shared:testAndroidHostTest            881 run    0 failed  2026-12-14 17:06
>
> androidApp 29 + (shared ∪ game-rules) Android-host 1010 = 1039 (the headline count)
> Native 866 · JVM 865 · generator 35 · js 0 (each separate, never added in)
> ```
>
> Next: [`session-194-kickoff`](../../plans/archive/session-194-kickoff.md): **the routes table**, every cell cited (goal 2, session 1).

## What the plan settles

1. **Two readers.** The hiring reader gets the top of one page in about 2 minutes: the question, a three-sentence answer,
   the routes table, one line on method, the play link. The AI developer follows each figure's link to its session.
2. **The verdict page is `docs/deliverable/README.md`** (user), with eight headings, each naming the one line it must
   answer and where that line comes from. No prose was written.
3. **The routes table**: one row per route (Apple, Bonsai, AICore, the strong model as reference), the same columns for
   each, a source per cell, and about a dozen cells marked LOOKUP where no source was found. **Earlier models stay
   visible** (user) in a tried-and-dropped table: Gemma 3 1B, Gemma 3 4B, Gemma 4 E2B, and a check on Llama 3.2 3B.
4. **Parts 1–3** (user agreed): refresh Part 1, fold Part 2 into the verdict page and keep its C axis and judgement axis,
   archive Part 3.
5. **Four implementation sessions**, each with a done-condition a review subagent can check.

## Read from the record

- **Parts 1–3 are older than the kickoff assumed:** written S19–S20, the judgement axis added S44, nothing folded in since.
  They predate Bonsai, E2B's removal (S80), the whole Apple arc, *rails must be earned*, one arm per route, the writer
  decision and the agentic probe. An Explore subagent produced the section-by-section inventory now in the plan's §4. **Two of
  its claims were spot-checked and both held** (E2B fully removed at S80 per `arc-map`; Bonsai 572 MB at S69); the rest is
  re-read in session 3/4 before it is acted on.
- **Two traps written into the plan.** The cost column mixes units: Apple per opener on a Mac (S136, and simulator per
  verdict §d), Bonsai per whole ladder game on a phone (S110), Gemma per opener on a phone (S19). No speed ranking can be
  read from it. And S135's broken counts are one judge sitting across all three writers; S136b re-read Bonsai in another,
  so it is the check on S135, not a fourth column.
- **An unsourced claim caught in the plan's own draft:** I wrote that AICore runs on *Pixel-class only*. Nothing in the
  record says so; it became a LOOKUP. Likewise *Bonsai on older iOS* is stated only in `project-goals` and CLAUDE.md, so
  whether it was ever built is a LOOKUP.

## Aside: the GitHub contribution graph

Commits authored as `zlurgg.marq@gmail.com` link to the account (`author.login = Zlurgg` via the API), and `32ba583`
appeared on the graph. **The historic Wend commits do not**: GitHub never rebuilt its stored contributions after the
public snapshot (2026-12-06). Only Support can rebuild it; the user chose not to ask.

## Memory

None new. `project-goals-and-end` still holds.
