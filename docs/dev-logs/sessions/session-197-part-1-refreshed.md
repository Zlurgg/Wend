# S197 — Part 1 refreshed: three routes, levers by model, and the floor that was crossed (2026-12-21, `main`)

> Kickoff: [`session-197-kickoff`](../../plans/archive/session-197-kickoff.md). Plan: [`results-writeup`](../../plans/results-writeup.md) §4–§5.
>
> **Done:** goal 2, session 4, which **completes goal 2** except the README link (goal 1e).
> [`part-1-methodology.md`](../../deliverable/part-1-methodology.md) refreshed in place, row by row of §4's table, and the
> verdict page's section-7 line on Part 1 updated. Documentation only; no code, no batch, credits 0. Commit `304e999`,
> plus this close.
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
> Next: [`session-198-kickoff`](../../plans/session-198-kickoff.md): **goal 1a, scope the game-mechanics step**.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"nextnsession"* | Every row's source re-read, Part 1 rewritten, links checked by script, the review run and its fixes applied, committed. |
| 2 | `/close-session` | This close. |

## What changed, row by row of §4's table

Sources re-read first: S2, S21, S22, S23, S26, S77, S92, S105, S111, S112, S113, S116–S120, S123, S125, S135, S136b,
S159, S162, S169, the Apple verdict, `settled.md`, `session-close.md` and the lessons entries linked below.

| row | was | now |
|---|---|---|
| header | Gemma via LiteRT-LM, *"Part 1 of 3"* | the three routes, linked to the verdict page; a provenance note; *(E2B)* marks a finding measured only on a removed model |
| what this answers | *"the model is the least important part"* | most reliability is the framework, **but a leak rate is a property of the prompt × model pair** (S111) and Apple's rails were load-bearing (S120). *Narrator, not reasoner* kept |
| problem class | Part 2's locality and Q4 in plain text | linked to the feed section and the archive; the hosted contrast now cites S135 §4 (12 of 15 good, with the answer given away twice) |
| process nucleus | N≥3 selection as the top architectural lever | step 3 is **set the decoder** (greedy loops are a decoder problem, S112; 1,504 → 218 words on Apple); step 4 is **gate failure, don't rank** (S92 §3; best-of-N inert under greedy, S111); step 8 says the largest lever is per model (decoder on Apple; prompt tier the largest grounding lever, S119 §4) |
| leverage hierarchy | four levers, ranked, suppression as a lever | **ordered by layer, not ranked**: feed, decoder, prompt, selection. The prompt carries the placebo caveat (S119 §1) and **an enumerated ban inert on Bonsai (S92) and load-bearing on Apple (S120)**. New subsection *Rails are earned per model* (S120, S162). The reflex pool kept, marked E2B |
| eval-hygiene backbone | #14/#23/#24 at their S13 bar | the bar now: ~20 pp at n=10 (S77), fresh paired anchors (S113), n=12 steers / n≈30 concludes (S113, S118). #23's remedy on a seeded decoder is a matched seed, not more seeds |
| architectural patterns | planner trusted to choose; viability gate as model judgement; the judgement bullet | the plan call **picks by position** (Bonsai last 10/24, S105; Apple top three 7/12 and last 0/36, S169); the gate holds in code, not on the model's say-so (Apple kept 9 of 21 ungrounded clues); **the judgement bullet removed**, now only in *The feed and the judgement* |
| the one floor | a variety floor, left open | *Where the framework stops*: **the variety floor was crossed three ways** (S21 trained 41% → 91%; S22 Gemma 3 4B ≈26/32 prompt-only; S26 E2B prompt-only, overlap 0.269 → 0.234). What held: open-ended judgement, a model that invents what it is fed (Bonsai 10/15, S135; Apple clues ~1 in 5, S159), the platform's guardrail |
| is / isn't | *"lifts cleanly up-tier"* | **method transfers, configuration does not** (S162); a larger safety-tuned model leaked where the rails had stopped Bonsai (S111) |

**Missing from Part 1, now linked, not copied:** the placebo (S118 → S119), determinism as a method asset (S113,
S116–S119), a control comes back identical (S112/S113), a defect scan is not a quality measure (S117/S118), read the fed
message (S116), blind reads leak through shared stages (S184, filed in `lessons.md` under S181's heading), and 137 of
144 rules arm-independent (`session-close.md`, the only place the count is derived).

## The check

| check | result |
|---|---|
| **The header names the three routes** | Yes. |
| **No mention of Part 2 or Part 3 left unlinked or stale** | Yes: each sentence naming them carries a link to the archive or the kept section. |
| **Every link and anchor resolves** | A script, GitHub's slug rule, over both deliverable files: 0 bad. No file elsewhere linked a renamed heading. |
| **A review subagent, given §4's Part 1 table and the edited file** | **Every row and every missing item addressed; 20 cited figures spot-checked against their sources, no mismatch.** Two fixes, both applied: Bonsai's 400-token cap had no cite in its sentence; the S184 link's label did not say the rule is filed under S181. |

**One correction from re-reading the source, not from the review:** the draft cited S116 for *n=12 steers, n≈30
concludes*; S116 does not hold it, S113 does.

**One precision fix in the kept section:** *"confidently wrong on 7 of 100 decisive answers"* now says *about obscure
things (0 of 95 on famous ones)*, as S43 and the verdict page do. The review caught it as outside its brief.

## Carried

- From S195: the Apple verdict's one-paragraph answer still says *never invents a place from recall (0/119)* without
  its scope.
- Goal 2's last step, the README link to the verdict page, is goal 1e.
- `methodology-principles.md` #1 and #23 still state their E2B-era remedies (N≥3 selection, more seeds); Part 1 now
  qualifies both, the principles file was not edited (append-only numbering, and not this session's scope).
