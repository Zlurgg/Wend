# S189 — pin variety step 1: variety bought with the story, stays OFF; the branch written up and its merge planned (2026-12-14, `agentic-day`)

> Kickoff: [`session-189-kickoff`](../../plans/archive/session-189-kickoff.md). Output: [`pin-variety`](../../plans/pin-variety.md)
> (*Step 1, read*), [`agentic-day-findings`](../../notes/agentic-day-findings.md) (the branch, S177–S189),
> [`agentic-seam`](../../plans/agentic-seam.md) (the merge work, planned for S190).
>
> **Done:** `fm-writer` rebuilt from `3357197` (26B131, before and after); Tavily read before the draw (277 of 1,000); a fresh
> `vary-pins` draw; the four-arm batch (143 of 144 games); the rows, the wrong-town read by hand and two blind subagent reads
> (`b6fdd4b`); the branch write-up and, with the user, its merge planned (`c2f5e09`). **13 credits** (the open control's food; its pair
> replayed). Not pushed.
>
> **Tests:** no Kotlin changed, so **no suite ran this session**; `tools/test_totals.py` reports S188's runs (all dated 2026-12-14,
> before this session; game-rules 2026-12-08, untouched):
> ```
> androidApp:testDebugUnitTest           29 run    0 failed  2026-12-14 11:51
> game-rules:testAndroidHostTest        129 run    0 failed  2026-12-08 11:58
> generator:test                         43 run    0 failed  2026-12-14 11:55
> shared:iosSimulatorArm64Test          901 run    0 failed  2026-12-14 12:11
> shared:jvmTest                        899 run    0 failed  2026-12-14 12:10
> shared:testAndroidHostTest            916 run    0 failed  2026-12-14 12:10
>
> androidApp 29 + (shared ∪ game-rules) Android-host 1045 = 1074 (the headline count)
> Native 901 · JVM 899 · generator 43 · js 0 (each separate, never added in)
> ```
>
> Next: [`session-190-kickoff`](../../plans/archive/session-190-kickoff.md): **build `agentic-seam` in a fresh session.**

## The user's calls (S189)

- After the read: commit it, then write up the branch.
- **On the write-up's four questions:** (1) fast-forward merge, every arm OFF; (2) one seam, planned; (3) keep warm a travel-style arm on
  both platforms: iOS on MapKit, Android the same arm with an alternative to MapKit; (4) drop the web planner and `-planner`.
- **This session only plans the merge work; a fresh session builds it.**

## The batch

`vary-pins --n 12 --k 3 --seed 81308118`: Asunción, Lausanne, Santa Fe (NM), Hiroshima, Koror, Perpignan, La Macarena, Edelény,
Vonyarcvashegy, Belfast, Mui Ne, Karakol; 36 rows, 0 fallbacks. Run order as pre-registered (`docs/test-results/session-189/run.sh`):
`main` (exit 1: Hiroshima `k=3`, `REFUSED — guardrail violation`), `main-pin --pair-with main`, `open`, `open-pin --pair-with open`,
credit ceiling 40.

**Reader:** `docs/test-results/session-189/pin_rows.py` (ignored), on `tools/route_rows.py`'s matcher, keyed `(anchor_label,
pin_centre.k)`. **One defect of mine caught in the read:** a moved arm's near-pin `km` is recorded from the CENTRE, and the first `far`
list quoted it as km from the answer; every distance is now recomputed from coordinates.

**Control check:** 28 of 36 open-arm rows had the control's sights list, and all 28 openers came back byte-identical; the centre moved
the sights on 8 rows.

## The read

The table is in `pin-variety.md`. In short: main's stop overlap 0.38 → 0.25 (lower on 10 of 12), named stops down (15 rows fewer, 7
more), both blind readers to the fixed pin (Sonnet 7–5, Opus 9–3; agree on 10 of 12). Wrong town 1/12 on each arm, both Edelény, a
district article: the control keeps Edelény's church and palace in every game, the moved arm's far centres (12.4, 25.5 km) build the
whole day in Rakacaszend and Szendrő. Mush where nearest-first heads the feed with a shop (Hiroshima: *Costco*, *Round One*). The open
arm: 4–3 and 3–4 on its 8 moved rows; four anchors empty at every centre. **Stays OFF; not a reason for n≈30.**

**What it adds to the method:** the sampler's own spread was most of the effect's room (0.38, where the plan's table assumed ~1.0 for
"the fixed arms"); step 0 compared the moved arm against a fixed list, step 1 against fixed-pin *games*, and only the second is the
baseline (S98, again).

## The branch write-up and the plan

[`agentic-day-findings`](../../notes/agentic-day-findings.md): no agentic arm beat main's story except MapKit, which cannot feed the
web game; the day's quality is the input and its order. Reading the diff for the merge: **one change reaches main's own games**,
`rungSentences`' list-number fix (S183, corpus diff 20 of 15,691); everything else is behind switches OFF on both routes.

[`agentic-seam`](../../plans/agentic-seam.md): step 0 a differential on S189's frozen inputs (main and `-position`, 12 `k=1` rows,
byte-identical openers and fed messages, checked against S189's own records first); drop the web planner and `-planner`; one `DayFeed`
interface (`ListDayFeed`, `OpenDayFeed`) replacing `GameSession`'s five agentic parameters, its place source shaped for an Android
implementation; review; docs; the user's fast-forward.
