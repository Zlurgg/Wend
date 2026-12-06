# S146 — the user plays (2026-11-12)

> Kickoff: [`session-146-kickoff`](../../plans/archive/session-146-kickoff.md). Plan: [`web-game-and-site`](../../plans/web-game-and-site.md) §7.
> Serve → the user plays → their read recorded → page items fixed. **One page item, fixed and looked at; one plan written.**

## Served

`./gradlew :web:jsBrowserDistribution`, the dist + `docs/test-results/session-143b/games/` copied into the scratchpad,
`python3 -m http.server 8743 --bind 127.0.0.1`. All three `?day=N` pages and their JSON returned 200. `PAGE_VERSION`
is still `s145`, so anything the user recorded with the box ticked landed as `ver` `s145`, as the kickoff said.

## The user's read

| # | the user's words | goes to | what was done |
|---|---|---|---|
| 1 | *"3rd game the opener is odd always starts with the place name"* | **tuning** | Read the JSON. On day 3 every paragraph is a **heading line**: `"Coop  \n"`, `"Saint Anne Round Church  \n"`, `"Mediterrán Restaurant  \n"`, then prose. Day 1 does a milder version, with the landmark as each paragraph's subject (*"Santa Lucia Range ran hard along the coast."*). **One game, so not changed** (no change on one finding): count it on the S147 batch. |
| 2 | *"we are due a session tuning the apple model correct?"* | **plan** | Yes. S143b's wiki-prose tuning and blind review are carried with no session booked. Proposed: the S147 batch is the measurement; the user decides the sequencing. |
| 3 | *"distances seem off in the 3rd game - reported as 97 miles away but seemed further not this session but we should check"* | **carried** | Not checked (user: not this session). |
| 4 | *"no scale on the web map"* | **page** | **Fixed and looked at** (below). |
| 5 | *"I like the map with good level of detail"* / *"what choices do we have for it"* | **keep** | Answered: other OpenFreeMap styles (`bright`, `positron`, `fiord`) as a one-line swap; self-hosted Protomaps PMTiles (free, no third-party tiles, more to host); keyed providers (MapTiler, Stadia), not recommended under no-spending. **Recommended: keep `liberty`**, and decide on Protomaps with the carried *CDN or vendored* question. |
| 6 | *"on the apps when we pin we get a zoom to the pin — lets do a check for and compare behavior between the two — make no changes in this session plan for the next session to do this"* | **plan** | [`map-camera-parity`](../../plans/map-camera-parity.md) written; **no code changed for it.** |

## The scale bar (item 4)

- `maplibregl.ScaleControl` with **its unit from `wendUsesMiles()`**, a new `@JsExport` in `WebRules.kt` returning
  `deviceUsesMiles()`. That is the same rule `wendFormatDistance` uses, so the bar and *"~97 mi away"* cannot disagree.
  It is one door, not a second hand-written copy (S114).
- **The first placement, `bottom-left`, was invisible.** The screenshot showed the bottom sheet covering the map's
  lower edge. On the first shot the intro card hid it too, which is why the game has to be started before shooting. It
  moved to **`top-left`**.
- **Looked at** with `drive_page.mjs` at 390×844, started, pinned near Zalaszentgrót: **dark at zoom 9 reads "5 mi",
  light at zoom 3 reads "500 mi"**. The only console output was the `liberty` style's own `circle-11` sprite warning.
- `check_web_bundle.py web/build/dist/js/productionExecutable`: **PASS**, controls 49/49 (the new export among them).

## The camera, as the code reads (item 6)

From searching all three front-ends for camera calls; nothing has been looked at on screen yet. **No front-end moves the
camera on a plain tap.** The only real difference found is the **S106 refit on a refused pin**: both apps re-fit the
established unit, the page only says the refusal. The reveal with no pair to frame is zoom 3 on both apps and 9/11
on the page. Which moment the user saw is **not identified**. The plan starts with the user naming it.

## Not done

- **The S145 note row** (*"S145 driver test note"*, day 3) is still unread. The user did not report the console check.
- The test rows in the live table are still there (pre-launch delete).

## Tests

`tools/test_totals.py`: **854 (29 `androidApp` + 825 Android-host), Native 813, JVM 810, `generator` 14, js 116.**
**Only `game-rules` ran this session** (2026-11-12 17:49, forced with `--rerun-tasks` because Gradle had it
up-to-date). The Kotlin change is in `web`, which has no test suite; `game-rules` holds `deviceUsesMiles`. The
other suites are S143's (2026-11-10).
