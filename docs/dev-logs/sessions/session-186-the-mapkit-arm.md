# S186 — the MapKit arm: built OFF, paired, and it wins on a list it mostly reads from the top (2026-12-10, `agentic-day`)

> Kickoff: [`session-186-kickoff`](../../plans/archive/session-186-kickoff.md). Output: [`mapkit-arm`](../../plans/mapkit-arm.md) (the build,
> the review, the smoke, the pre-registration, the batch).
>
> **Done:** the MapKit arm built OFF (`agentic-mapkit`, code `6e4357a`); an adversarial review (four fixes); a two-anchor smoke run twice;
> the pre-registered paired n=12 against main; two blind subagent reads; the S187 kickoff (`efa8e57`). **35 Tavily credits** (smoke 3 + 3,
> batch 26, the probe 0); the account not read. Pushed (`cabc379`).
>
> **Tests:** `tools/test_totals.py` (shared, generator ran this session; `androidApp` and `game-rules` did not, untouched):
> ```
> androidApp:testDebugUnitTest           29 run    0 failed  2026-12-08 12:37
> game-rules:testAndroidHostTest        129 run    0 failed  2026-12-08 11:58
> generator:test                         38 run    0 failed  2026-12-10 11:20
> shared:iosSimulatorArm64Test          859 run    0 failed  2026-12-10 11:23
> shared:jvmTest                        857 run    0 failed  2026-12-10 11:20
> shared:testAndroidHostTest            874 run    0 failed  2026-12-10 11:20
>
> androidApp 29 + (shared ∪ game-rules) Android-host 1003 = 1032 (the headline count)
> Native 859 · JVM 857 · generator 38 · js 0 (each separate, never added in)
> ```
>
> Next: [`session-187-kickoff`](../../plans/archive/session-187-kickoff.md): **pull the win apart: source, narrowing, or the planner?**

## The build

- **`fm-writer` `harness` requests:** one recorded fetch, no model: `mapkit_reverse`, `mapkit_search` (`regionPriority = .required`),
  `wiki_search` (search results with coordinates and the intro), `web_search` (Tavily, the same function `WebSearchTool` now calls). A
  MapKit throttle, and since the review any MapKit error but `placemarkNotFound`, is a HARNESS FAULT. Pass 1 takes `tools: "none"`.
- **`ListDay.kt`:** Kotlin decides every call and owns every number. The list (10 sights, 6 eats; a search with fewer is widened once, 5 →
  15 km, near places kept on top); pass 1 on the S185 spike's line with the place named (no `where()` to call); each stop matched to its list
  line (the slot is the position row); detail from the first Wikipedia hit within 1 km of the stop that shares a word of its name, else the
  web; web markup stripped at the fetch; a `what` sentence with a digit dropped whole. Recorded as `AgenticRecord.list`.
- **The join had to be geometric:** MapKit says *Notre-Dame Cathedral*, Wikipedia's title is *Notre-Dame de Paris* (0.0 km apart); a name
  match would miss the most famous stop. *Au Vieux Paris* searched to *Jardin de Tivoli, Paris* 2.9 km off, so the bound is 1 km.
- **Adversarial review** (fresh subagent, diff + plan): no blocker; four fixed (a café could be fed the landmark beside it; a short list name
  matched too loosely; MapKit errors read as an empty list; widening replaced the near places). Carried: digits-only `what` check, a web
  snippet that only mentions the stop, two stops on one list line.
- **Smoke** (Bromo, Paris; twice): the first run found web markup fed as text (`# Au Vieux Paris d'Arcole Share ##`, `#Malang`); stripped.

## The batch (records in the ignored `docs/test-results/session-186/paired/`)

Fresh n=12 drawn by the arm: Great Barrier Island · Sandwich (MA) · Derby · Putnok · Buffalo · Swakopmund · Salzburg · Ho Chi Minh City ·
Cheshire (MA) · Provincetown · Tel Aviv · Penticton. Main on the copied anchors, frozen context byte-identical (`cmp`). The records stamp
`0e412cf`: they ran on the uncommitted tree, saved as `code-at-batch.diff` (sha256 `25005c8c…`), identical to `6e4357a`.

| row | arm | main |
|---|---|---|
| wrong-town vetoes (primary, ≤ 1/12) | **0/12**; furthest stop 4.2 km | **3/12** (Baradla Cave, Lammerklamm, Dune 7) |
| games lost | 0 | 0 |
| figure in the opener | 1/12 (a street address via the web) | 1/12 |
| food stop | 12/12 | — |
| cost | 26 credits; pass 1 2–3 s | 0 |
| position | 28 of 36 stops `see1`/`see2`/`eat1`; none below `see5` | — |
| detail source | Wikipedia 10 · web 19 · none 7 | — |
| opener words (median) | 94 | 118 |
| stops fed / named | 3 / 3 (2 twice) | 10–21 / 0–5 (strict counter) |

**Blind reads** (pairs, key unseen): Sonnet arm 9 · main 2 · tie 1; Opus arm 9 · main 3; agree on 9 of 12. Both put every wrong-town flag on
main (it reached 15–50 km past the town for a bigger attraction). **The user's read: not given** (open in `blind-read.md`).

**The arm's defects, all through the web fallback:** *"218 Martin Street"* recited (Penticton; the debris rule has no address case; the
reader's "wrong brewery" was wrong, MapKit places BNA's Penticton branch 0.1 km from the pin); Falafel Hakosem fed as *"in Bnei Brak,
Israel."* (an Apple Maps page for another listing); site chrome (*"Popular Links Alerts"*, *"BŐVEBBEN/ÉPÜLET OLDAL"*). Wikipedia was clean.

## The user's calls (S186)

- **The read's frame:** pass 1 plans from MapKit, pass 2 writes; X vs Y is the arm's story vs main's on the same place.
- **Licensing:** MapKit cannot be the web game's source (storing, derived data); so the next question is whether the win needs MapKit.
- **Travel times / a doable day:** not now (the next step agreed is the decomposition; the 5 km box already keeps legs mostly under 2 km).
- **S187:** one fresh n=12, four arms (MapKit + planner; MapKit + a position pick; main's open data narrowed to the same radius and three
  stops; main), split reads by the variable.

## Rule added

- **Join two place sources by coordinates, not by name** (tuning-rules; derivation in `lessons.md`).

## Carried

- The web fallback's debris (addresses, wrong-branch pages, site chrome); S187 decides it before the batch.
- From S184: the Tokyo `REPLAY MISMATCH` printing identical lists.
- The user's blind read of S186's batch.
