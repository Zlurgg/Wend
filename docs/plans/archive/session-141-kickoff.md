# S141 kickoff — THE POLYGON RULES

> **The plan is [`web-generator-kmp`](web-generator-kmp.md) §3c, and §3g's S141 row is the exit.** S140's record:
> [`session-140`](../dev-logs/sessions/session-140-the-split.md).
> **Scope: the polygon test, `GeoLookup` from the polygons, the pin refusal. Not the exporter (S142), the page
> (S143) or recording (S144).** §3c's *the exporter must prove the answer is inside its own polygon* is S142's.

## 0 · Settled — do not re-derive

- **The pin refusal is a rules difference from the app, decided** (user, S138): win discs first, then a free
  refusal showing no distance. Open water is refused once a unit is established, where the app allows it.
- **It goes in `game-rules` commonMain**, so it runs under `commonTest` on every target, js included.
- **`WebRules.kt` holds the only `@JsExport`s and flattens to primitives and arrays.** A yes/no is a real
  `Boolean`, never a string: `"false"` is truthy to the page (S140's review).

## 1 · Build

§3c's first three items. The easy ones to lose:

1. **Read what `tools/export_web_game.py::polygon_for` writes before choosing the input shape.** The facade takes
   what the game JSON holds.
2. **Keys are lowercase, and only the guess side is lowercased** (§3c). A mixed-case key never matches, silently.
3. **The fixtures are §6.3's:** Palau, the antimeridian pair, a pin just off a coastline. Multipolygons included.
4. **The four deferred calls land here:** `failureAltitude`, `firstKnownOutside`, `describedAltitude`,
   `outsideEstablishedUnit`. Remove the deferral note from `WebRules.kt`'s KDoc and from §3b.
5. **The polygon is on the ladder step as raw GeoJSON** (`step["polygon"]`, `Polygon` or `MultiPolygon`). Only the
   kinds the exporter gives one to can answer: read which, before assuming a lookup covers every rung.

**Exit:** §3g's S141 row, read from the output, and `tools/check_web_bundle.py` still passing.

## 2 · Carried, not this session

The mask's head-word miss (S139 §4: the review gate rejects them, no fix chosen) · `wend-gen`'s `git_commit`
caveat (`tools.md`) · macOS 27 deprecations (app and `fm-writer` together, by differential) · the grapheme vs
UTF-16 cap (note only) · the off-anchor stop (only if the user asks) · what writes `review.json` (S145).
