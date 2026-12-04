# S181 — the land-pin drawer and spike A, pass 1 only (2026-12-04, `agentic-day`)

> Kickoff: [`session-181-kickoff`](../../plans/archive/session-181-kickoff.md). Plan: [`agentic-day-probe`](../../plans/agentic-day-probe.md) §1d–§1g.
>
> **Done:** the land-pin drawer (`tools/draw_land_pins.py`) and a pass-1-only runner (`wend-gen plan-spike`); spike A run twice on one draw
> (4 anchors + 4 land pins × 2 seeds × {three, open}), **73 Tavily credits** (84 of 1,000 in December). Run 1 found **two harness defects**,
> both fixed on the user's call and re-run: the schema's `.count(3)` under the open line, and `where()` at zoom 8 naming the county, not the
> town (3 of 4 anchors). **With the town, wrong-town anchor stops went ~10 of 24 → 0; the food stop is still the defect (0 of 8 named); the open
> count plans ONE stop, the meal, so pass 1 stays three-stop; a free pin with no town plans the region's centre, 150–250 km off.**
> Commits `48b5a7d` (pre-registration, before the draw) and `40ded4d`, not pushed.
>
> **Tests** (`tools/test_totals.py`; shared, generator and androidApp ran this session; game-rules did not, untouched):
> ```
> androidApp:testDebugUnitTest           29 run    0 failed  2026-12-04 12:49
> game-rules:iosSimulatorArm64Test      129 run    0 failed  2026-12-03 13:08
> game-rules:jsBrowserTest              129 run    0 failed  2026-11-25 11:54
> game-rules:jvmTest                    129 run    0 failed  2026-12-03 13:08
> game-rules:testAndroidHostTest        129 run    0 failed  2026-12-03 13:08
> generator:test                         20 run    0 failed  2026-12-04 12:53
> shared:iosSimulatorArm64Test          809 run    0 failed  2026-12-04 12:53
> shared:jvmTest                        807 run    0 failed  2026-12-04 12:53
> shared:testAndroidHostTest            824 run    0 failed  2026-12-04 12:53
>
> androidApp 29 + (shared ∪ game-rules) Android-host 953 = 982 (the headline count)
> Native 938 · JVM 936 · generator 20 · js 129 (each separate, never added in)
> ```
>
> Next: [`session-182-kickoff`](../../plans/archive/session-182-kickoff.md): **build the research pass.**

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session"* | S181 per the kickoff: drawer, open-count line, pre-registration committed before the draw, spike A run 1 |
| 2 | *"Fix both, re-run"* (choosing among: fix both and re-run ~40 credits · fix only the schema · stop) | `DayOutOpen` + `stops`, `PLANNER_WHERE_ZOOM` = 10, run 2 on the same points and seeds |
| 3 | `/close-session` | this file, the arc-map row, the devlog, the S182 kickoff |

## 0 · Pre-registration (written and committed BEFORE any point was drawn or planned)

**The run.** 4 fresh anchors (`draw_anchors.py`) + 4 land pins (`tools/draw_land_pins.py`) × seeds {778422, 143342} × {three, open}
= **32 plans, pass 1 only, no writer**, through `wend-gen plan-spike` (the game's own geocodes, forecast, date and `agentic-day` decoder;
only the user line varies). Pairs: same point, same seed, prompt differs.

**The read, per stop, by eye (one reader: a shape, not a rate):** **real & right town** / **real elsewhere** / **invented** / **generic**
(a category, not a place: *"Local Diner"*, *"Restaurants in Pest"*). The town is the anchor's for an anchor; for a land pin it is the place
`where()` names (its locality, or its region when it has none), since that is all the planner was told. Plus **fame** (recognisable, S171),
**food stop named** (a named real place), and on the open prompt the **stop count**.

**Open count is chosen over three unless it shows a cost.** Leaving the number out is the default (§1e: *rails must be earned*), so a tie
goes to open. Open is **rejected** if any of:
1. its **invented + generic** share of stops is more than **10 points** above three's, over the 16 pairs;
2. **the row it could buy its win with — more stops ⇒ more invented ones:** of the stops past the third in open plans, **more than half**
   are invented or generic;
3. **list, not story:** more than **4 of 16** open plans have **over 6 stops**;
4. it loses more plans (no plan / error) than three does;
5. food stop named in **fewer** open plans than three plans.

Reported beside it, not gating: credits, calls and tokens per plan; the median open stop count (if it is 3, open and three are the same
request in practice, and open still wins the tie on the default).

**Land pins: descriptive, no gate** (they feed S185's answer rule): what `where()` said, which town the plan is in, how far that is from
the pin, and whether it found anything real. The population band is the drawer's rule, fixed in its docstring before the draw.

**`where()` count (deterministic, anchors only):** the zoom-8 locality at the anchor's coordinate ≠ the anchor's town, how often (n = 4:
a count, not a rate).

## 1 · Run 1 (`docs/test-results/session-181/spike-a/`, 32 plans, **38 credits**): two harness defects found before any by-eye read

Drawn: anchors Zsámbék · Sturbridge · Liepāja · Nicosia (`draw_anchors.py` seed 1796386404). Land pins (seed 1386077544): 27 draws ⇒
**22 water** (mask, no request) · **1 unresolved** (Antarctica, −80.05, −49.80) · 4 kept: rural Anhui (Yuexi County), Saudi desert (Al Ahsa
Governorate), Yemen (Tarim District, Hadramaut), Mexico (Matías Romero, Oaxaca). The mask was validated first on 12 known points, 12 right.

**The band rule ran as fixed, and is wrong on 2 of 4 by eye:** it reads Nominatim's ADMIN keys, not settlement size. *"city"* = Al Ahsa
*Governorate* (a desert locality), *"town"* = Changpu, a Chinese township (镇), the pin itself in a village. Recorded, not refit after the draw.

**Defect 1 — the open prompt never ran open.** `fm-writer`'s `DayOut` has `@Guide("three stops, in the order of the day; one is somewhere to
eat or drink", .count(3))`. The open user line was decoded into a forced three-stop schema: **16 of 16 open plans have 3 stops**. The open
half cannot answer the stop count (*a harness must not be weaker than the thing it measures*). S180's plan called the open count *"a string
in the request"*; it is a string and a schema.

**Defect 2 — `where()` names no town on 3 of 4 anchors (the pre-registered count).** The arm's locality lookup is at zoom 8, which Nominatim
matches to the COUNTY: *Pest* / *Worcester County* / *Nicosia Municipality*, no `city`/`town` key. So the planner was told *"Hungary"*,
*"Massachusetts, United States"*, *"Cyprus"*; only Liepāja (a state city) came through. **Zoom 10 names the town on all three** (checked
directly). S178's smoke test used zoom 10; S179's arm moved to the game's zoom 8 and nothing compared them. It shows in the plans: Zsámbék
plans Budapest (Szimpla Kert, City Park, Buda Castle), Sturbridge plans Boston / New York / Harvard, Nicosia (seed 143342) plans Paphos
and Cape Greco. **The kickoff's *"jittered pin in a suburb"* worry was the wrong one**: the game uses the article's coordinate unjittered;
the town is lost at the zoom, not the pin.

**Also, one each (recorded, not acted on):** Yemen refused **2 of 2** on the three-stop prompt (and planned on 2 of 2 open: a guardrail on
the exact wording, n=2). One open plan (Sturbridge 778422) **ignored the cap** for 64 calls, fetching *"best restaurants in Massachusetts"*
pages, and overflowed the window: the cap is text, not a stop.

**Land pins, three-stop (where() = region only):** the planner goes to the region's famous centre. Oaxaca ⇒ Oaxaca City + Monte Albán,
~250 km from a pin at Matías Romero. Anhui ⇒ Huangshan / Xidi / Hongcun (right province, famous) once, and Zhangjiajie (Hunan) once.
Saudi ⇒ Dammam, plus Al Qassim (another province) and *"Al Qahirah"*. This is S185's answer-rule evidence: **where Pip went can be
hundreds of km from the pin.**

## 2 · Run 2 (user: *"Fix both, re-run"*): same 8 points, same seeds, **35 credits** (`plans-r2.jsonl`)

**Fixes:** `fm-writer` gains `DayOutOpen` (the same guide, no `.count`), chosen by the request's `"stops": "open"`, which the open user line
always carries (`PLANNER_STOPS_OPEN`); `where()`'s town moves to **zoom 10** (`PLANNER_WHERE_ZOOM`, in the arm's `planTheDay` too; the reveal
keeps zoom 8). Tests: 982 (29 + 953), Native 938, JVM 936, generator 20.

**Review (fresh subagent, code only):** no significant bug; `plan-spike` builds `planTheDay`'s request bar the user line, `stops` and seed.
Its first finding was acted on, because it is run 1's defect again: Swift's `Decodable` drops unknown keys, so a binary built before
`stops` would take *"open"* silently and decode `.count(3)`. **`fm-writer` now echoes the schema it ran** (`planner.stops`), and a
missing or different echo is a `HARNESS FAULT` (`checkStopsEcho`). Checked on the real binary at cap 0, no credits: *"open"* echoed,
an unknown value refused before the session. (Run 2's own evidence it ran open: 16 of 16 plans had ≠ 3 stops.) Nits left: a Nominatim
429 ends `plan-spike` and loses the drawer's partial draw.

**The control held:** Liepāja and Oaxaca, whose `where()` did not change, gave **byte-identical three-stop plans** in both runs, and so did
Liepāja's open seed 143342's first stop. The moved rows are the fix, not the draw.

**`where()` count: 4 of 4 anchors now name the town** (was 1 of 4). Zoom 10 also named the Anhui pin's township (*Changpu*); the Saudi,
Yemen and Oaxaca pins still get only the region, since there is no settlement there at zoom 10.

### The three-stop plans, by eye (one reader; anchors 8 plans / 24 stops)

| | run 1 (zoom 8) | run 2 (zoom 10) |
|---|---|---|
| real, right town | ~9 | **19** (4 are the town itself; 1 a duplicate: the abbey twice) |
| real, elsewhere | ~10 (Budapest, Boston, NYC, Paphos) | **0** |
| invented / generic | 5 | 5 (*Café Central*, *OSV Café*, *OSV (dining option)*, *A local café*, *tavernas on Ledra Street*) |
| food stop a named real place | ~1 of 8 | **0 of 8** (and 3 plans have no food stop at all; *Selimiye Mosque* is fed as the meal) |

Fame is good where the town has it (Old Sturbridge Village, Cyprus Museum, Selimiye, Famagusta Gate, Zsámbék's abbey). **The food stop is
still the defect** (S180's read, replicated on a fresh draw): the research pass is aimed at the right thing. Zsámbék 778422 wrote its plan in
German after fetching a German page.

### The open count, by eye (16 plans / 19 stops)

**It plans a median of ONE stop** (1 × 13, 2 × 3), and that stop is the meal: Notte Trattoria and Hegyalja (Zsámbék), Annie's Country
Kitchen (Sturbridge), Parka Paviljons (Liepāja), Mattheos (Nicosia), Criollo and Itanoní (Oaxaca), Em Sherif and Al Sanbok (Dammam / Al
Khobar). 17 of 19 stops provenanced; **0 invented or generic; 4 elsewhere** (*Isabellas*, a New York restaurant, for Liepāja; *Anhui Hotel*
in Hefei, twice; *Hadramout Restaurant* in Aden). Lost plans: 0 (three-stop lost 2).

**Read against the pre-registration: no reject condition fires** (invented/generic lower, no stops past a third, no lists, fewer lost, more
food named), **so the rule as written picks open. It should not be taken.** The pre-registration guarded only the direction S180 expected
(more stops ⇒ more invented ones) and has no row for fewer: a one-stop "day" is not a day the writer can tell. **This is a failure of the
pre-registration, recorded as such** (*pre-register the row the fix could buy its win with*: here it bought its win by planning less).
What the open line actually measured: **"…with somewhere to eat or drink" with no count is read as a food request**, and as a food request it
is the best food-finder this probe has run. That bears on S182: the food stop gets named when food is what is asked for.

### Land pins (where Pip would go; S185's evidence)

| pin | `where()` | three-stop plans | open |
|---|---|---|---|
| Anhui (rural, Yuexi County) | *Changpu, Anhui, China* | Changpu, its river, *"Restaurants in Changpu Township"*, *"Local area"*: right place, thin | Anhui Hotel (Hefei, ~150 km) ×2 |
| Saudi (desert, Al Ahsa) | *Eastern Province* | Dammam / Corniche / Al-Khobar / Dammam Souq, **~150–200 km away** | Al Khobar / Dammam restaurants |
| Yemen (Tarim District) | *Hadramaut Governorate* | **REFUSED 2 of 2, both runs (4 of 4)** | Wadi Hadhramaut ×2 (planned 4 of 4) |
| Oaxaca (Matías Romero) | *Oaxaca, Mexico* | Oaxaca City / Monte Albán, **~250 km away**; once the Tehuantepec Valley (near) | Oaxaca City restaurants |

**Where a pin has a town at zoom 10, it plans there, and thinly. Where it has none, it plans the region's famous centre, 150–250 km from the
pin.** So for a free pin the answer has to be where Pip went (§1e), or the region's capital is the game. **Yemen's three-stop refusal is
the wording**: the open line planned there 4 of 4.

### Cost and calls (run 2)

Three-stop: **1.19 credits**, 4.6 calls, ~2,044 tokens (max 3,472), ~11 s a plan. Open: 1.00 credit, 3.8 calls, ~1,693 tokens, ~8 s.
Spike A total **73 credits** (38 + 35); **84 of 1,000** used in December.

## 3 · What S182 inherits

- **Pass 1 stays three-stop** for the research build; the open count as worded is not a day request. A re-worded open line (a count left
  open but the day asked for) is a new arm, pre-registered with a **fewer-stops** row, if the user wants it.
- **The two fixes are on the arm** (zoom 10, `stops`), so S182's research prompt can name the town `where()` names.
- **A free pin with no zoom-10 town plans the region's centre.** S185's answer rule has its first evidence.
- Unacted, one each: the cap is text not a stop (1 plan of the 64 across both runs made 64 calls past it); a plan in the fetched page's language (1); a duplicate stop (1).
