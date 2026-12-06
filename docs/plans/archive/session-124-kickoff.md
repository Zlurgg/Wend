# S124 kickoff — THE MAP, AND THE THREE THINGS S123 LEFT ON THE TABLE

> **S123 played 30 games and the mask was the only thing that passed.** 0 rail misses; every other
> defect was in the game around it — the verdict, the win line, the date, the guardrail. Read:
> [`session-123`](../../dev-logs/sessions/session-123-the-mask-held-the-rest-did-not.md).

**STEP ZERO** — expect **735 tests, 0 failures** (21 `androidApp` + 714 shared, **706 on Native**).
*(735 = 21 + 714. **Add them up** — S123 published 734 in five places, right in every component.)* **Check the XML mtimes** — an all-`UP-TO-DATE` pass reports
last session's results. Then rebuild and install; the arm is new since any installed binary.

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest --rerun \
          :shared:testAndroidHostTest --rerun :shared:iosSimulatorArm64Test --rerun
cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp \
  -destination 'platform=iOS Simulator,id=E3DE9F18-C106-40DB-89F9-BC19F7482F11' build
xcrun simctl install E3DE9F18-C106-40DB-89F9-BC19F7482F11 <path>/Wend.app
xcrun simctl launch  E3DE9F18-C106-40DB-89F9-BC19F7482F11 uk.co.zlurgg.Wend -arm mask
```

**Tapping the app icon does NOT carry `-arm mask`** — check `arm_rails.mask_answer_terms` in a record
before reading any played game (S122 lost one to this; S123 found 10 of 10 prior records on the wrong
arm). Readers: [`read_mask.py`](../../../tools/read_mask.py) (what the screen showed) ·
[`read_verdict_health.py`](../../../tools/read_verdict_health.py) (S123's six pre-registered bars, each
printing its own denominator and the rung×band coverage).

---

## 1 · THE MAP — the great-circle path (user, S123)

**Build it, leave it OFF, pre-register the read — and the read is human**: *does the player understand
the direction?* No counter can answer it.

The arrow is `bearingDegrees`, the great-circle **initial** bearing, and it is **correct**. From a
near-antipodal guess it points north because the shortest path runs over the pole: Myanmar → New
Orleans is **4.7° (N)** great-circle against **86.7° (E)** rhumb, and at the COUNTRY rung the arrow is
the *only* spatial feedback there is. **A reading defect, not a maths one.**

⇒ Sample the route with [`destinationPoint`](../../../shared/src/commonMain/kotlin/uk/co/zlurgg/game/GuessScoring.kt)
(S94 built it; the exact inverse of `bearingDegrees`) and render as a MapLibre line layer. On Mercator
that draws the arc bending toward the pole, which **explains itself**. Two hazards: **split it at the
antimeridian** or the renderer streaks a straight line back across the map, and **do not unlock
rotation** — the arrow assumes north-up and gestures are `RotationLocked` for that reason (S63).

**NO GLOBE, and do not re-open it.** MapLibre **Native** is Web Mercator only; Globe View is an
unfunded roadmap item with no timeline; globe shipped in **GL JS v5**, the *web* renderer, a different
codebase. Android `maplibre-compose` **0.15.0**, iOS `maplibre-gl-native-distribution` **6.29.0** —
**there is no version to bump.** GL JS means a WebView for the guess surface; MapKit's globe is
iOS-only and breaks the one-basemap parity S114 built.

**The scale bar — an open question, not a task** (user, S123): should iOS carry Android's? **Check
what each front-end shows today before proposing anything.** It matters because the verdict quotes a
distance in the player's own units and S104 added `formatDistance` precisely so that number and the
map would agree.

## 2 · "ASK PIP" IS DARK BY CONSTRUCTION (user, S123)

Not a broken button. `GameState.clueAvailable` is
`queuedClueHere != null && cluesAtRung < minOf(guessesAtRung, GUESSES_PER_RUNG)` — *a guess spent at
this rung that no clue answered* — and `serveRungClueIfDue` answers every miss immediately, so the
counters stay level and **the condition can never be true**. Its own doc says so.

The user wants it to serve a clue at the current rung **as if a guess had been failed**. The build is
small; **what it COSTS is the decision, and it has to be made before it is built:**

- **free** — bounded anyway, since a rung only ever deals `GUESSES_PER_RUNG` slices. The risk is not
  infinite clues, it is emptying the rung in ten seconds with guesses still unspent.
- **spends a guess** — symmetrical with the failure it imitates, and the harshest.
- **spends the rung's clue budget only** — the middle, and what the user's phrasing describes.

Either way **the button must go dark honestly when the pool is dry** (the `queuedClueHere` half,
already working), and the read is human — *does having it change how the rung is played?* `clue_index`
and `wait_ms` already distinguish an asked-for clue from a served one offline.

## 3 · THE UPPER-RUNG SLICE WELDS ACROSS SECTIONS — measure this first

Sydney/Parramatta, REGION rung (New South Wales): *"There are ski fields in the Snowy Mountains."*
**Fact-checked TRUE and fed verbatim** — not confabulation, not a leak. Three things are wrong with it
and **they must not be fixed as one change**:

1. **The clue prompt's own rule is unenforced** — *"Never state of the region what belongs to one
   place inside it."* The Snowy Mountains are one place inside NSW. It asks the model to filter its
   own input, and it steers the player at alpine NSW for a warm September day in suburban Sydney.
2. **THE FED SLICE WELDS ACROSS SECTIONS.** `lead_section: Climate`, and it runs climate → *"It's the
   best place in the state to seek out both gourmet food and international cuisine."* (Eat) → *"Later
   the colonies of Van Diemen's Land and New Zealand were separated…"* (History). **The S106 weld
   class on the upper rungs, where nobody has looked.**
3. **It is not in Pip's voice** — no "I", no day. Same register as S123's Luxembourg (*"under the
   control of the Habsburg family"*) and Fox Glacier (*"Gillespies Beach is a black sand/quartz pebble
   beach"*): three anchors, one register, so a pattern rather than a draw.

**(2) is the data bug and the one to measure first** — if the slice stopped crossing sections, (1) and
(3) may follow, and fixing the prompt first would hide it.

## 4 · IF THERE IS ROOM

- **A covered clue has never been served.** 0 of 48 clue rows in S123's confirming batch carried a
  block, so the kickoff question *is a covered clue still playable* is **unanswered**, not answered.
- **The empty clue** — 17 of 48 served rows are ≤8 words or nothing. The biggest clue defect in the
  corpus, supply-side rather than decoder.
- **Pip in the third person** — 3 of 49 (*"They have a good sense of direction."*). Not a false claim,
  so no rail; V7 strengthened the clause instead.
- **The repetition attractor found the new phrase** — *"in September"* ×3 in one opener. Apple exposes
  no repetition penalty, so there is still no lever.

## 5 · CARRIED, NOT THIS SESSION

The leak-severity gate stays **OFF** (measured, rejected, S122) · handed-name masking is live again on
terms the S117 revert never had, still **not built** · best-of-N, whose settling premise sampling
changed · **no Apple number has ever run on a phone.**

## THE DEFAULT, FOR THE RECORD

`armRailsNamed(null)` is **sampling + `ROTATE` + `V11_NO_SHORT_NOTE`** since S121, with
**`maskAnswerTerms` and `leakSeverityGate` both OFF**. `baseline` and `v11` stay reachable by name, and
**every Apple number before S121 was taken on `baseline`** — say which arm when quoting one.

**A PLACE-MATCHED REPLAY CANNOT TEST AN ARM THAT CHANGES THE FETCH** — `pass` replays a frozen
`itinerary-context.json`, so an arm upstream of it comes back inert as a flawless null (S122). For
anything that moves the FEED use `ladder` or `fresh`, and say out loud that it is unpaired.
