# S142 — THE EXPORTER: THE ANSWER IS THE CITY, AND THE BORDER IS GOOD TO A KILOMETRE

> **Built and committed** (`f9c4091`). The plan is [`web-generator-kmp`](../../plans/web-generator-kmp.md) §3c/§3e/§3f,
> whose *Results (S142)* subsection carries every table; this file is the record. Next:
> [`session-143-kickoff`](../../plans/archive/session-143-kickoff.md), the page.

---

## 1 · What was built

- **`display_name(title, upper_names)`** (§3e): `parent/child` → the parent city, unless the parent IS an upper
  rung's name (`East Coast, Singapore`); equality, not substring. The TOWN ladder step's `name` is the same string.
  `anchor_label` and `sources` keep the raw title.
- **The polygon pipeline:** the 20 KB byte budget (`simplify_to_fit`) is gone. `polygon_for` simplifies at a fixed
  **`POLYGON_TOLERANCE_DEG = 0.01`**, refuses a ring that jumps the seam, and **holds the game** (`die`) when the answer
  is outside its own simplified polygon (`contains`: `Boundary.kt`'s per-part rule). It prints tolerance, parts kept
  and size per polygon.
- **`tools/probe_win_area.py`** (§3f, new, read-only): city centre against district point as a multiple of the
  bullseye; Wikidata area against the disc for every no-`/` anchor. Decides nothing.
- `make_polygon_fixtures.py` calls the exporter's function at its bound; `PolygonFixtures.kt` regenerated.

## 2 · The exit, read from the output

```
androidApp:testDebugUnitTest           29 run    0 failed  2026-11-10 10:13
game-rules:iosSimulatorArm64Test      106 run    0 failed  2026-11-10 11:56
game-rules:jsBrowserTest              106 run    0 failed  2026-11-10 11:56
game-rules:jvmTest                    106 run    0 failed  2026-11-10 11:56
game-rules:testAndroidHostTest        106 run    0 failed  2026-11-10 11:56
generator:test                         14 run    0 failed  2026-11-10 10:13
shared:iosSimulatorArm64Test          697 run    0 failed  2026-11-10 10:13
shared:jvmTest                        694 run    0 failed  2026-11-10 10:13
shared:testAndroidHostTest            709 run    0 failed  2026-11-10 10:13

androidApp 29 + (shared ∪ game-rules) Android-host 815 = 844 (the headline count)
Native 803 · JVM 800 · generator 14 · js 106 (each separate, never added in)
```

**The 10:13 rows are S141's runs, not this session's.** No Kotlin outside `game-rules`' test fixtures changed, so
only the four `game-rules` suites were re-run (twice: after the fixture regeneration and before the commit).

**§3g's S142 row:**

| exit | read |
|---|---|
| the real function over every anchor label, table read | **869 labels: 678 no `/` unchanged · 179 → the city · 9 keep the district** (Singapore 4, São Paulo 3, Hong Kong 1, Macau 1) · 3 spaced as before. S138's 172/15 counted by name; six of its fifteen exist only in ladder-less records |
| a real F7 export written | `London/Covent Garden` → **`London`**, 12.1 KB, UK polygon 9.2 KB (5/5 parts). **`wendIsInside` from the built bundle, in node, on 15 pins: 15/15 agree with shapely on the shipped AND the raw polygon**, Strabane/Lifford across the Foyle included |
| 3f's table printed | City/District: **one real miss** (`Copenhagen/Northern suburbs`, 1.09× the disc); Miyoshi to the review gate. Big places: 60 of 538 over the disc, the national parks among them (Simpson Desert 18×, Kakadu 10×, Yellowstone 4.6×) |
| each export's tolerance and boundary error printed, three practices decided | below |

## 3 · The polygon pipeline: measured, then decided

| what the measurement said | decision |
|---|---|
| The budget settled 8 of 13 units at the 0.005° floor, but **the USA and France at 0.084° (~9 km)** (France: 91 overseas parts eat the budget). Pins **5 km inside France/Germany and 10 km inside USA/Canada misread** | **Error bound, not bytes: 0.01°.** Every land pin 1 km inside a border reads right on all five pairs; worst size USA 69 KB / 25 KB gzipped. 0.005° buys the 0.5 km row for +50% bytes |
| A game ships one polygon per rung; no rule compares neighbours | **No topology-aware simplifier**, by structure: a shared border that diverges is never read |
| Live Nominatim keeps OSM's maritime coast and the bench geocoder's unit; a static dataset (Natural Earth) is land-only | **Stay on Nominatim (user).** The exported JSON is the versioned artefact |

**The probe had a blind axis of its own:** a projected Hausdorff read ~100 km on Canada/USA. It was an aeqd chord
under a 2,000 km straight lon/lat edge (the 49th parallel); the page's ray cast is planar in lon/lat, where the
error is ≤ tolerance (checked vertex by vertex). **The USA/Canada residue (3–4 pins at every tolerance) is the
Gulf of Maine, where OSM's raw US and Canadian polygons overlap**: source, not simplification.

**The assert, read both ways:** `contains` agrees with shapely on 39,000/39,000 random pins over 13 units; on Fiji's
real polygon Suva ships and Port Vila is held; after the review's per-part fix the F7 export is byte-identical.

## 4 · The review (fresh agent, diff against plan)

| finding | outcome |
|---|---|
| **The probe gave every pre-S96 record the widest disc**, hiding `Copenhagen/Northern suburbs` (11.3 km vs Denmark's 10.4 km): my *"§3e costs no wins"* was false by one | **Fixed:** areas filled from the record's country, `*` rows counted apart; plan corrected |
| The probe's district set was the `/` shape, not §3e's set (`Singapore/East Coast` keeps its district) | **Fixed:** selected by `display_name` = the city |
| **`contains` ran even–odd over every ring at once**: a hole poking out of its outer read *inside* where `Boundary.kt` reads outside, so the assert could pass a game the page misreads | **Fixed:** per part, outer and not a hole; seam-jumping rings refused |
| `Rome/Vatican` → `Rome` in the country `Vatican City`; the page would refuse a Rome pin with *"I didn't leave Vatican City"* | **Recorded, review gate's** — one anchor, the rule as written |
| P2046 takes the max statement (Sydney 12,145 km²); redirected titles fall to "no area" | Documented in the output and `tools.md` |
| Stale `≤ 20 KB` in `web-game-and-site` and §3c | **Fixed** |

## 5 · Found for S143

- **`sources` names the district** (attribution keeps the raw title), so the page must not show it before the reveal.
- **Commons served the photos at 960 px, not the 640 asked** (455 KB for one): `?width=` snaps to thumbnail steps.
- **The national-park question is parked (user: not now)** — area is an upper bound, and the first batch's pins will say
  whether a park-sized landmark entry is earned.
