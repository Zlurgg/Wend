# S141 — THE POLYGON RULES: THE PAGE CAN TELL WHERE A PIN IS, AND THE COAST IS OUT AT SEA

> **Built and committed** (`7e3357e`). The plan is [`web-generator-kmp`](../../plans/web-generator-kmp.md) §3c,
> whose *Results (S141)* subsection carries the detail; this file is the record. Next:
> [`session-142-kickoff`](../../plans/archive/session-142-kickoff.md), the exporter.

---

## 1 · What was built

- **`game-rules/…/Boundary.kt`** (commonMain, so it runs on every target):
  - `Boundary`: an even-odd ray cast over GeoJSON `Polygon`/`MultiPolygon`, holes included. A pin is normalised to
    −180..180 and tried a world either way; a ring that jumps the seam is unwrapped, and its holes against it.
  - `BoundaryLadder`: the chain with fixed lowercase keys (`inside`) and a lookup answering `inside`/`outside` per
    unit. A rung with no polygon gets no key, which every rule reads as silence.
  - `refusedPin`: the win from the pin's own `GuessResult` first, then `outsideEstablishedUnit`.
- **`RungCopy.buildPinRefusalMessage`:** the refusal line moved out of `GameSession`. The app's string is
  byte-identical and pinned; the page passes no place label and the clause drops.
- **`WebRules.kt`:** `wendIsInside`, the four deferred calls (`wendFailureAltitude`, `wendFirstKnownOutside`,
  `wendDescribedAltitude`, `wendOutsideEstablishedUnit`), `wendRefusedPin`, `wendPinRefusalMessage`. Each ladder
  step's `polygon` goes in as parsed, in a third parallel array; a rung comes back as its index.
- **`tools/make_polygon_fixtures.py`** (new): fetches each boundary the way `polygon_for` does, runs the exporter's
  own `simplify_to_fit`, and takes the expected answers from `shapely`.

## 2 · The exit, read from the output

```
androidApp:testDebugUnitTest           29 run    0 failed  2026-11-10 10:13
game-rules:iosSimulatorArm64Test      106 run    0 failed  2026-11-10 10:13
game-rules:jsBrowserTest              106 run    0 failed  2026-11-10 10:13
game-rules:jvmTest                    106 run    0 failed  2026-11-10 10:13
game-rules:testAndroidHostTest        106 run    0 failed  2026-11-10 10:13
generator:test                         14 run    0 failed  2026-11-10 10:13
shared:iosSimulatorArm64Test          697 run    0 failed  2026-11-10 10:13
shared:jvmTest                        694 run    0 failed  2026-11-10 10:13
shared:testAndroidHostTest            709 run    0 failed  2026-11-10 10:13

androidApp 29 + (shared ∪ game-rules) Android-host 815 = 844 (the headline count)
Native 803 · JVM 800 · generator 14 · js 106 (each separate, never added in)
```

Every suite ran this session, after the review's fixes. Each is S140's count plus the 20 cases of `BoundaryTest`.
The iOS framework links (`linkDebugFrameworkIosSimulatorArm64`); the app was not built in Xcode, since no Swift changed.

**§3g's S141 row:**

| exit | read |
|---|---|
| polygon fixtures pass under `commonTest` on every target, js included | `BoundaryTest` 20/20 on Native, js, JVM, Android host. 37 fixture pins on four boundaries, ≥10 each way |
| the refusal never fires inside a win disc | on all four edge pairs, a pin outside the polygon but inside the bullseye, or a landmark disc, is not refused; **the control is exercised**: `outsideEstablishedUnit` alone refuses it |
| `check_web_bundle.py` still passes | 0/233 probes · 0/31 rail/persona · 0/2 banned · 0 maps · **46/46 controls** (the new exports and the refusal line among them) · 53 KB |

**The instrument, both ways:** deleting the hole test, the ring unwrap, the win-first guard, or the holes'
unwrap-against-the-outer each turns tests red (the unwrap also breaks the ladder tests, whose USA box crosses the seam). **The facade in a real JS runtime:**
every export called in node against the built bundle on Fiji's fixture: right answers, real booleans, real
`null`s; `null` and `undefined` polygon entries both read as no boundary.

## 3 · What the fixtures found

| what | outcome |
|---|---|
| **OSM's coastal boundary is the MARITIME one.** Palau ships as a single 453-byte hull over the whole archipelago (2.6–8.4°N); Fiji's is buffered; South Africa's includes the Prince Edward Islands at 47°S | **A pin just off a coast reads inside.** §3c expected the opposite, so the refusal costs less than it said: only sea beyond territorial waters. The *pin just off a simplified coast* fixture became a pin ~100 m either side of a real shipped edge |
| **Nominatim splits antimeridian units at ±180** (Fiji, Alaska) and no shipped ring jumps the seam | The unwrap is covered by hand-written rings only. The fixture script refuses a jumping ring, because shapely would answer it wrong |
| **shapely is planar.** Fiji's longest edge IS the seam, so the first edge-pin draw put a pin at −180.001 and shapely called it outside; it is 179.999, in Fiji | Edge pins keep off the seam. **The oracle had its own blind axis, and the Kotlin, which was right, would have been marked wrong** |
| **The bundle checker's literal reader dies on a string nested inside `${…}`** | The refusal line rewritten without nesting; the reader unchanged. `tools.md` |
| **`jsBrowserProductionWebpack` writes no `dist/`**, and the check read 0 files | It reported a broken instrument rather than a pass, as designed. Build with `jsBrowserDistribution`. `tools.md` |

## 4 · The review (fresh agent, diff against plan)

**Nothing serious.** Pin normalisation, the half-even `round`, vertices on ±180, Russia's span, the lowercase keys,
the REGION semantics and the app's string all checked clean.

| finding | outcome |
|---|---|
| **A hole was unwrapped on its own**, so in a seam-jumping ring it could sit 360° from its outer ring and never be tested there: a pin in the hole read inside | **Fixed:** holes unwrap against the outer's first vertex; a test with a hole east of the seam, mutation-checked |
| `wendRefusedPin` took `distanceKm` and `wonOnLandmark` and read neither (`isCorrect` is the band, and a landmark win is already `BULLSEYE`) | **Dropped** from the signature |
| **A land border has no maritime buffer.** `simplify_to_fit` coarsens towards ~2° to hit 20 KB, so a pin a few km inside France can be refused and a pin in Germany credited with France; the edge fixtures sit 100 m from the SHIPPED edge and cannot show it | **Carried to S142**, measured before anything is decided. My first results note overclaimed (*"does not arise"*) and was corrected |
| `wendIsInside(null)` throws | Documented in the KDoc |

## 5 · Best practice, asked by the user

*"How tailored are we making this to the wiki data … are we able to swap the backend … have we followed best
practice?"* The polygons are OSM through Nominatim, not wiki data. **The Kotlin rules take standard GeoJSON and are
not tied to the source**; the fixtures are custom on purpose, since they test what ships. The coupling is in
`polygon_for` and one assumption: the page's polygon is the unit the bench's geocoder named. A swap is about half
a session, mostly matching admin-1 names, and a land-only source would undo the maritime finding.

**Three exporter practices fall short and went into S142** (user): simplify to an error bound rather than a byte
budget; simplify topology-aware rather than ring by ring; prefer a versioned static dataset to a live call per
game (the user's call; 10 games is within Nominatim's policy). The hand-rolled ray cast stays: no geometry library
covers every KMP target, and the shapely oracle covers the risk.
