# S196 — Parts 2 and 3 archived, and two of Part 2's sections kept in Part 1 (2026-12-21, `main`)

> Kickoff: [`session-196-kickoff`](../../plans/archive/session-196-kickoff.md). Plan: [`results-writeup`](../../plans/results-writeup.md) §4–§5.
>
> **Done:** goal 2, session 3. Parts 2 and 3 moved to [`docs/deliverable/archive/`](../../deliverable/archive/) with
> superseded banners; the C axis and the judgement axis rewritten as Part 1's *The feed and the judgement*. Documentation
> only; no code, no batch, credits 0. Commit `a706db2`, plus this close.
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
> Next: [`session-197-kickoff`](../../plans/archive/session-197-kickoff.md): **refresh Part 1** (goal 2, session 4).

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session"* | Both parts archived, the two sections refreshed and placed, links re-pointed, the audit run and its fixes applied, committed. |
| 2 | `/close-session` | This close. |

## What moved, and where

- **Archive:** `part-2-breakpoint-map.md` and `part-3-planning.md` → `docs/deliverable/archive/`, by `git mv`. Each opens
  with an *Archived at S196, superseded* banner linking the verdict page and `project-goals`; Part 2's also says where
  its kept sections went. Their own relative links were rewritten one level deeper; a script confirmed each resolves.
- **Placement — Part 1, not a short Part 2.** Part 1 already carried the judgement axis as an architectural-patterns
  bullet (S41–S43), so a separate file would have repeated it with a header of its own. The new section is 54 lines
  against ~140 in the two originals.
- **Links:** every link to the old paths re-pointed: the verdict page, three plans (`yes-no-locate-quiz`,
  `track-b-clean-build`, `showcase-closeout`), a handover (S36) and three session files (S20, S33.5, S44). `grep`
  finds only `session-20-part-2-breakpoint-map.md`, a session's own filename. The verdict page's section 7 no longer
  says Part 2 is *"folded into this page"*. Part 1's two *"Part 2's judgement axis"* mentions now link the new section.

## What the kept sections say, and from where

Every source was re-read first: S14a, S16, S41, S42, S43, S85, S87, S88, S89, S102, S116, S117, S125, S163, S169, S171
and `planned-day-trial`.

- **The feed:** fetch at game time (S14a/S16); the recognisable thing is usually not in the listings, so fetch it
  separately — 22% of fed listings resolve to Wikidata while 20/20 anchors have one within 15 km (S85), and a fed pin
  is named on 5/7 to 6/8 anchors against 19% for a listing (S88); check the channel is used before refining it (S88 §4);
  the feed's order plans the day — 28 of 51 named stops in slots 1–3 (S163), 7 of 12 shuffled Apple plans exactly the
  top three (S169) — and re-ordering it by distance cost fame 12 → 8, which the user would not pay (S171); enumeration
  cannot close leaks (S102).
- **The judgement:** the model voices a verdict, it does not make one (S41–S43, scoped to E2B); mask, do not strip
  (S125, S116 §4); prefer leaks to mush (S116 §2, reverted at S117).
- **Dropped, not refreshed:** the Wikimedia Enterprise API *"headline find"* and the 4096-token context cap. The first
  is not in the sources §4 names, the second belonged to a removed model.

## The check

| check | result |
|---|---|
| **Both archived files carry a banner linking the verdict page** | Yes. |
| **`grep` finds no link to the old paths** | Yes (only the S20 session filename matches). |
| **A review subagent, given the kept section and the repo** | **No uncited figure**; 19 claims verified, every link resolves. Four precision fixes, all applied: *6 of 8* was the per-category arm, so the single near-pin's *5 of 7* now stands beside it; S41's 30/30 (no guards) and 20/20 (pre-filter on) came from different runs; *"Gemma 4"* is not in S41–S43 (now *E2B*); the S171 cite gained its §3. |

**The audit's first finding is the useful one to carry:** a number can be right, in the cited file, in the cited
section, and still belong to the neighbouring arm in the same table.

## Carried

- Part 1's other plain-text mentions of Parts 2 and 3 (lines 5, 40, 42, 59, 305, 318, 321, 331) — session 4's.
- The architectural-patterns judgement bullet now overlaps the new section — session 4's.
- From S195: the Apple verdict's one-paragraph answer still says *never invents a place from recall (0/119)* without
  its scope.
