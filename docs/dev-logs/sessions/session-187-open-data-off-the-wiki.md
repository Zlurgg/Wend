# S187 — open data, off the wiki: built OFF, run on both halves, and it loses where the wiki is and cannot play where it is not (2026-12-11, `agentic-day`)

> Kickoff: [`session-187-kickoff`](../../plans/archive/session-187-kickoff.md) (re-scoped by the user before any build). Output:
> [`agentic-open`](../../plans/agentic-open.md) (decisions 1–6, the build's calls, the review, the smoke, the pre-registration, the batch).
>
> **Done:** the `agentic-open` arm built OFF with two pickers from one factory (`0845079`); an adversarial review (five fixes); a two-pin
> smoke (a false food join fixed, `b5ddbc7`); the planner pair's read pre-registered to real choices (user, `443d48a`); the draw and the
> batch on both halves, two more fixes on the way (`ea1178f`, `efde99c`); two blind subagent reads; the result (`e6b7f11`).
> **Credits: 39** (smoke 2, a stopped paired run 7, the coverage half 13, the paired re-run 13, failed starts and retries 4). **Tavily read
> before the draw: 242 of 1,000.** Not pushed.
>
> **Tests** (`tools/test_totals.py`; shared, generator and androidApp ran this session, game-rules did not, untouched):
> ```
> androidApp:testDebugUnitTest           29 run    0 failed  2026-12-11 13:11
> game-rules:testAndroidHostTest        129 run    0 failed  2026-12-08 11:58
> generator:test                         41 run    0 failed  2026-12-11 14:56
> shared:iosSimulatorArm64Test          886 run    0 failed  2026-12-11 14:56
> shared:jvmTest                        884 run    0 failed  2026-12-11 14:56
> shared:testAndroidHostTest            901 run    0 failed  2026-12-11 14:56
>
> androidApp 29 + (shared ∪ game-rules) Android-host 1030 = 1059 (the headline count)
> Native 886 · JVM 884 · generator 41 · js 0 (each separate, never added in)
> ```
>
> Next: [`session-188-kickoff`](../../plans/archive/session-188-kickoff.md): **the user's call on the branch, then pin variety.**

## The user's calls (S187)

- **The re-scope, before any build:** the four-arm MapKit split dropped; the MapKit lessons taken to open data, off the wiki, on any pin
  on land. Decisions 1–5 (settlement answer, 5 km, food by research bounded by OSM, band = OSM `place=`, courtesy and the 120-credit ceiling).
- **Decision 6, at the build:** a coverage pin is off the wiki end to end. The game's menu came from a Wikivoyage article, and a pin with
  none would have label-searched and fallen back to the nearest article: another place's menu and clues. So its menu is the arm's open data.
- **After the smoke:** the planner pair is read only where the planner had a choice (3+ sights with food, 4+ without).

## The build

- **`OpenDay.kt` / `OpenData.kt`:** the sights are main's own near-pin fetcher at 5 km (now carrying `?loc` for the planner's direction
  word; the same rows); food is one research session (*"You're eating in {town}, {country} today…"*) joined to a named OSM food place inside
  5 km, else the nearest by name; `-planner` (S186's pass 1, no tools) and `-position` (`see1, see2, eat1`) from one `planOpenDay`, no plan
  line on either. The shared data freezes to `open-day.json`; `wend-gen --pair-with` copies it with the frozen context.
- **`wend-gen settle-pins`:** a land pin's nearest OSM settlement within 20 km (one Overpass query, the country from `is_in`), a counted
  rejection otherwise, a duplicate settlement rejected; names in OSM's own romanisation when it has one.
- **Review (fresh subagent):** the variants were not paired at all (nothing copied the freeze), a WDQS outage read as an empty town, the
  research had no country, kind-word joins, label collisions. All five fixed.
- **Smoke** (Penticton + S181's Anhui pin): pairing held byte for byte; *The Book Shop* joined *Balance Vegetarian **Shop** and Tea Room* on
  one word (fixed: a join needs a name, never a word); Penticton's list was 2 sights, so the planner could only read it top down; 溪沸
  made no game.

## The batch

**Coverage** (seed 717442950; 12 of 20 land pins settled): **3 of 12 made a game, 0 playable** (both readers). Lists 0, 0 and 1 sights;
the planner invented the rest; every food stop the nearest OSM place, the research having found Gdańsk, Khartoum and Crimea.

**Paired** (12 fresh anchors; main 12/12; the open arms re-run whole after an Overpass 504 stopped them at game 6 and a café named *a*
joined Mexico City's notes): `-planner` 11/12, `-position` 10/12.

| row | `-planner` | main |
|---|---|---|
| blind preference (11 pairs) | Sonnet 2 · Opus 1 | **Sonnet 8 · Opus 9** (1 tie; agree on 10 of 11) |
| wrong town | 1 (*Arctic Circle Viewpoint*, an invented stop, ~250 km) | 0 firm, 2 borderline |
| sights inside 5 km | 0–5 (three places 0) | — |
| food: a real research pick | **3 of 11** (and 3 false joins: OSM names *City*, *Central*, *The Mission*) | — |
| planner ≠ position | 1 of 4 choice pins (Riga, order only) | — |

## Rules added

- **A name join cannot tell a place called *City* from the city** (tuning-rules; derivation in `lessons.md`).
- **An empty list is an instruction to invent** (tuning-rules; derivation in `lessons.md`).

## Carried

- The user's blind read of S187; the branch question (S188 opens on both).
- Pin variety (queued by the user; in the S188 kickoff).
- Not fixed, the arm not going forward: generic-name false joins; research runs before the list is known to be empty.
