# S180 — the research pass planned, and the map opened (2026-12-04, `agentic-day`)

> Kickoff: [`session-180-kickoff`](../../plans/archive/session-180-kickoff.md). Plan: [`agentic-day-probe`](../../plans/agentic-day-probe.md) **§1d–§1f** (new).
>
> **A planning session: no code and no batch.** No Tavily credits were spent (11 of 1,000 used in December).
>
> **Done:**
> - **§1d, the research pass:** one fresh session per stop, *"You're going to {stop} in {town} today. Find out what there is to do, see, eat or
>   buy there."* Tools are `web_search` + `fetch` only, cap 8, plus a batch credit ceiling. It returns notes as text, fed under each stop as
>   *"You found out: …"* through the debris filter. **It describes the stop and never changes the plan.**
> - **The S179 number re-read by eye:** of the 24 stops in S178's 8 plans, ~9 of the 17 "unprovenanced" are **real places in the right town that
>   the model recalled**. The defects are 8: **7 of the 8 food stops** plus one invented *"University of Kingston"*. So pass 1's sights are
>   mostly good, and the research pass is aimed at the food stop.
> - **§1e, the user's widening:** *more places* (any pin on land, not only where an article exists) and *more stops* (an open-count pass 1).
> - **§1f, the order reviewed against the end point:** measure pass 1 before building research. S181 = land-pin drawer + open-count spike,
>   pass 1 only. Clues from research named as a session. Credits per game stated as a feasibility answer. Request rate checked.
>
> **Tests** (`tools/test_totals.py`; **none ran this session**, since no code changed; every date is S179's or older):
> ```
> androidApp:testDebugUnitTest           29 run    0 failed  2026-12-03 13:17
> game-rules:iosSimulatorArm64Test      129 run    0 failed  2026-12-03 13:08
> game-rules:jsBrowserTest              129 run    0 failed  2026-11-25 11:54
> game-rules:jvmTest                    129 run    0 failed  2026-12-03 13:08
> game-rules:testAndroidHostTest        129 run    0 failed  2026-12-03 13:08
> generator:test                         18 run    0 failed  2026-12-03 13:17
> shared:iosSimulatorArm64Test          807 run    0 failed  2026-12-03 13:17
> shared:jvmTest                        805 run    0 failed  2026-12-03 13:17
> shared:testAndroidHostTest            822 run    0 failed  2026-12-03 13:17
>
> androidApp 29 + (shared ∪ game-rules) Android-host 951 = 980 (the headline count)
> Native 936 · JVM 934 · generator 18 · js 129 (each separate, never added in)
> ```
>
> Next: [`session-181-kickoff`](../../plans/archive/session-181-kickoff.md): **the land-pin drawer and spike A (pass 1 only).**

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"whats our plan for this session"* / *"yes"* | the kickoff's six questions; plan §1d drafted |
| 2 | *"previously we got the stop locations from the wiki (limited by what was there) … all we need to do is drop a map pin somewhere and let it research and create a day out there"* | the anchor pool can be any land pin; proposed a coverage probe, unpaired, plan + research only |
| 3 | *"we should maximise the gains we get from this different style … yes agreed to above … I mean both — more places and more potential stops in them building the day narrative"* | §1e; §1d's four calls taken as agreed |
| 4 | *"lets review if the order of our planned sessions is optimal and if we should be adding anything else in now we have the shape of our ideal end point"* | §1f: measure pass 1 first, land pins in the first spike, clues from research, credits per game as an answer |
| 5 | *"estimate how many tokens one full day would take of the 1000"* | ~5–10 credits a day (pass 1 ~1.25 measured; research ~1–2 a stop, unmeasured) ⇒ ~90–250 days a month |
| 6 | *"do we need to rate limit our requests so we don't get flagged for hammering the api"* | no for the agent loop (self-paced, sequential); yes for the land-pin drawer (offline ocean mask, Nominatim at 1/s); a Tavily 429 is a harness fault |

## 1 · The by-eye read of S178's 24 stops

| class | n | examples |
|---|---|---|
| real, right town, fetched | 7 | Fort Henry, Rideau Canal, Arusha NP, Bay Cities Italian Deli |
| real, right town, recalled | ~9 | Széchenyi Thermal Bath, Santa Monica Pier (seed 143342), Budapest Castle District, Kingston Waterfront |
| invented or generic | 8 | Café Maasai, Arusha Coffee Plantations, Local Diner, Café du Monde (Kingston), The Santa Monica Beach Grill, Restaurants along the Danube, Restaurants in Pest, University of Kingston |

One reader, one look: a shape, not a rate. **What it changes:** exact-name provenance stays as the instrument, not the verdict. A
recalled-real place in the right town is not a defect (S165, S171); an invented or wrong-town place is. **The row the research pass could buy its
win with is LAUNDERING:** research "finding" an invented stop through a same-name hit elsewhere. It is pre-registered; ≥ 2 laundered vetoes the
provenance claim. Putting the town in research's prompt is the guard against it.

## 2 · Decisions (plan §1d–§1f)

- Research **describes, never re-plans**; notes **as text**, not lists (*a tool that returns a list is a list*, S177).
- **Replay** is built so the research arm runs on the no-research arm's exact plans: the two differ only by research.
- **Three-stop vs open-count** is decided plan-only in spike A, so the paired n=12 changes only the research pass.
- **The coverage probe cannot be paired** (the control needs a feed). It runs plan + research only, read by population band, and its output is the
  breakpoint map. On a free pin **the answer is where Pip went, not the pin**: S179's `where()` item becomes a rule the build decides.
- **The order:** S181 drawer + spike A → S182 research build → S183 spike B → S184 paired n=12 → S185 answer rule + coverage probe → S186 clues
  from research. ~195 credits through S184.

## 3 · Cost and rate

- **Credits per day:** pass 1 ~1.25 (S178: 10 credits over 8 runs); research ~1–2 a stop (a guess, measured at S183); fetch, `where()` and
  weather are free. 3 stops ≈ 4–7, 5 stops ≈ 6–11; the cap's worst case is 32 / 48. **~90–250 days a month on the free tier, less what testing
  spends.** A search-only cap per research session is the lever if S183 runs hot. It is not built.
- **Rate:** the agent loop makes a few requests a minute, sequentially, with the identifying User-Agent. The land-pin drawer is the one new way
  to hammer a service (S115), so oceans are masked offline before any Nominatim call.
