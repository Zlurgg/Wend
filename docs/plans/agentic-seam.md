# `agentic-seam`: drop two arms, put the rest behind one seam, fast-forward `main` (planned S189; built S190)

> Planned with the user at S189, after the branch write-up ([`agentic-day-findings`](../notes/agentic-day-findings.md)). **This
> session plans; a fresh session builds** (user, S189). Branch `agentic-day`; main has nothing the branch lacks.

## Built (S190)

Steps 0–3 as below; commits `f600fb9` (step 1) and `4296fd9` (step 2), fixture and differential in `docs/test-results/session-190/`
(gitignored, as every batch is). Where the build departed from this plan, and why:
- **`harness/OpenData.kt` stays in `harness`.** It holds `OpenPin`, which `harness.Anchor.open` is typed by, and the settlement
  lookup; moving it would point `harness` at `game.agentic`. The agentic package imports from it instead.
- **The acceptance grep** returns, beside the record fields (`OpenerCell.agentic`, `BatchFailure.agentic`) and the batch end: the
  package's three imports and comments naming the arms. No `ArmRails.agentic*` read is left in `GameSession`.
- **`dayFeedFor` refuses `agenticDay` with neither `agenticList` nor `agenticOpen`** at build (an `error`), where the old `when` fell
  to the web planner. No named arm reaches it (`DayFeedTest`).
- **One message moved:** *"no place harness wired"* is now *"no place source wired"*. `PlaceHarness` stays as the name of the
  transport `MapKitPlaceSource` fetches through (`fm-writer`'s `harness` request).
- **The result:** `diff.py` on main and `agentic-open-position`, before vs after step 1 and before vs after step 2: **12 of 12
  byte-identical each time** (opener, masked opener, fed `user_message`, system line, near-pins, `agentic` on shared keys; the
  clues too), 0 search credits on the open arm. **The MapKit smoke after did not match the smoke before, and MapKit is why:** the
  same `restaurant` search returned *Taberna Espanola* where it had returned *Bar Nacional*, so pass 1 was fed another list. A live
  smoke cannot be byte-identical on a moving source, so the arm was exonerated by replay instead: `ListDayReplay` (jvmTest, gated)
  answers each call with the before-record's own output and pass 1 with its own plan, and the new `MapKitPlaceSource` +
  `planFromList` give the record back byte for byte (validated both ways: one fed byte changed fails it).
- **Adversarial review** (a fresh agent on the diff and this plan): no contract break; five stale-doc nits, fixed (`78d7709`).
- **The before-run is the fixture, not S189's records:** on the 12-row subset the angle rotation lands on different cells (the
  `k=1` rows were games 0, 3, 6… of S189's 36), so 7 of 12 main rows differ from S189 in the task line's opening clause alone, and
  every open row in `open.replayed` (true when the frozen blob is read). No other byte moved.

## Decisions (user, S189)

1. **Merge as a fast-forward, every arm OFF.**
2. **One seam:** main's method reads without the agentic code; the arms plug in at one point.
3. **Keep warm: a travel-style arm on both platforms.** iOS: MapKit's list + the tool-free planner (S186's `agentic-mapkit`, the one
   input that beat main). Android: the same arm with **an alternative place source for MapKit**. Not built now; the seam must take it.
4. **Drop before the merge:** the web planner (`agentic-day`, and `agentic-day-research` built on it) and `agentic-open-planner`.

## What is there today (read S189)

- `GameSession` takes five agentic parameters (`dayPlanner`, `stopResearcher`, `planReplay`, `placeHarness`, `openData`), and
  one `when` picks the feed (`GameSession.kt:~4343`): `agenticOpen → planOpenTheDay`, `agenticList → planFromTheList`, else
  `planTheDay` (the web planner). Downstream reads only `agentic?.fedStops()` (an `AgenticRecord`), so **the seam already exists in
  shape**; it is just spread across switches.
- Other `armRails.agentic*` / `pinCentre` reads in `GameSession`: the centred near-pins (`:~4051`), the open-day freeze
  (`open-day.json`, `:~1231`), the open arm's centred sights (`:~4866`), and a search-key failure that ends the batch (`:~3320`;
  the open arm's food research is Tavily too, so **this stays**). In `WikivoyageFetcher`: the coverage pin (`anchor.open`) and
  `orderFromCentre`. In `GameEngine`: the arm names and `menuOrdersFromCentre`.
- **Shared, not web-only:** `DayPlanner` (the MapKit arm's tool-free pass 1), `StopResearcher` (the open arm's food research).
  **Web-only:** `planTheDay`, `planReplay`, `ArmRails.agenticResearch`, `generator` `plan-spike` and `hit-count`.

## S190, in order

### 0. Before touching code: the baseline and a differential to hold

- The suites and `tools/test_totals.py`, quoted.
- **The differential** (S111 → S119: exonerate by differential, not argument; S125: fixtures measured before the change). Two runs
  on S189's frozen inputs, **before** the refactor, kept as the fixture:
  - `main`: the 12 `k=1` rows of `docs/test-results/session-189/ab-anchors.json`, `--pair-with` S189's `main` (frozen context,
    seeded writer) ⇒ 12 openers.
  - `agentic-open-position`: the same 12 rows, `--pair-with` S189's `open` (frozen food, 0 credits; the sights are re-fetched from
    Wikidata, so a drift there is a moving input, not the refactor: read the fed `user_message` first, S112).
  The bar after each step: **every opener and every fed `user_message` byte-identical** to the fixture. Check first that the
  "before" run matches S189's own records; if it does not, the moving input is found before any code changes.
  `agentic-mapkit` needs `fm-writer`'s MapKit harness live: one smoke game before and after, fed message compared, no batch.

### 1. Drop (before the seam, so it has fewer cases)

- The arms `agentic-day`, `agentic-day-research`, `agentic-open-planner` (`GameEngine` names); `planTheDay`, `planReplay`,
  `ArmRails.agenticResearch` and the research-on-plan path; `OpenPicker.PLANNER` and `LIST_PLANNER_SYSTEM`'s open use (check the
  MapKit arm's own system prompt is separate before deleting).
- `generator`: `plan-spike` (`PlanSpike.kt`), `hit-count` (`HitCountMain.kt`) and their tests. `stop-distance`: keep only if it
  reads a MapKit or open record (check; it was built for the planner's stops).
- **Kept, deliberately:** `fm-writer`'s pass-1 tool sets (`web`, `wiki`) and `research` in Swift: the S177–S184 instrument, outside
  the Kotlin, and `tools: none` shares the code. `tools.md` says no arm calls `web`/`wiki` any more.
- Old records: check `ArmRails` decodes with the removed field (`ignoreUnknownKeys`); a record stores values, not the arm name (S125).
- Tests for the dropped paths go with them; the totals will fall, so say by how much and why.

### 2. The seam

- **`interface DayFeed { suspend fun plan(anchor: Anchor, coord: JitteredCoord, ctx: ItineraryContext): AgenticRecord }`**, in a
  package of its own (`uk.co.zlurgg.game.agentic`, with `AgenticDay`/`ListDay`/`OpenDay` and the harness's `OpenData` moved in).
  Two implementations: **`ListDayFeed`** (place source + `DayPlanner`; MapKit today) and **`OpenDayFeed`** (open data +
  `StopResearcher`, position picker, the optional centre).
- `GameSession` takes **one** `dayFeed: DayFeed? = null` in place of the five parameters; the `when` becomes `dayFeed?.plan(…)`.
  Null is main.
- **One factory builds it from `ArmRails`** (S111: the wiring is part of the experiment), where `GameEngine` builds the rest.
- The other touchpoints move behind it too, or are named as the seam's explicit exceptions with a reason: the open-day freeze
  (a `DayFeed` hook for frozen data), the centred near-pins / sights, the coverage pin in `WikivoyageFetcher`.
- **Acceptance:** `grep -n "agentic" GameSession.kt` returns only the `dayFeed` call, the record field and the key-failure batch end.
- **Shaped for decision 3:** the list arm's place source is the interface a platform implements (`PlaceHarness` today, spoken through
  `fm-writer`'s host MapKit). Rename it to say that (e.g. `PlaceSource`), and keep the MapKit-specific parts (region search, the 1 km
  Wikipedia join) on the implementation side, so an Android source is a second implementation, not a fork of the arm.

### 3. Verify

- The suites, `tools/test_totals.py` quoted; the differential (step 0) after each of steps 1 and 2; the MapKit smoke.
- **Adversarial review** (fresh subagent on the diff + this plan) before calling it done.

### 4. Docs, then the merge

- `agentic-day-findings` (decisions folded in), `tools.md` (dropped subcommands, `fm-writer`'s unused tool sets), `code-rules.md` if
  the seam is a cross-route fact, the plans README.
- **Merge:** `git checkout main && git merge --ff-only agentic-day`. **The user says when**, and pushes are the user's call.

## The travel-style arm (decision 3): parked, the shape only

- **iOS:** `agentic-mapkit` as S186 built it: a region-bounded MapKit list, pass 1 with no tools, the harness fetching each stop's
  detail. In-app it would be an `actual` MapKit source instead of `fm-writer`. Licensing (MapKit output cannot feed the web game) is
  parked by the user.
- **Android:** the same arm, another source. **Unchosen** and unmeasured; what is known: S187's Wikidata + OSM inside 5 km lost on the
  story where the wiki is and was empty on most land pins; a billed places API meets the no-spending rule. Pick by step 0 as S185
  did (famous-first ordering inside a bounded region, cost, licence), before any arm.
- What carries from the branch: the list order is the agent's choice (S177/S186), an empty list is where invention starts (S187), and a
  distance-bounded list removed wrong town (S186).

## Not this plan

Building the Android source or the in-app MapKit source. Pin variety again (stays OFF; S189). The planner as a product
([`planner-feasibility`](planner-feasibility.md), parked). Any default change.
