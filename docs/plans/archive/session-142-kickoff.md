# S142 kickoff — THE EXPORTER

> **The plan is [`web-generator-kmp`](web-generator-kmp.md) §3c, §3e and §3f, and §3g's S142 row is the exit.**
> S141's record: [`session-141`](../dev-logs/sessions/session-141-the-polygon-rules.md).
> **Scope: `tools/export_web_game.py`, and the read-only `tools/probe_win_area.py`. Not the page (S143) or
> recording (S144).** The Kotlin rules take any GeoJSON and need no change.

## 0 · Settled — do not re-derive

- **The answer is the place, not the district** (user, S138): §3e's `display_name` rule, display-only;
  `anchor_label` and `sources` keep the raw title. The ladder's TOWN `name` is set to `answer.name`.
- **OSM's coastal boundary is maritime** (S141): a pin just off a coast reads inside. A source change that is
  land-only undoes this; the refusal's cost then has to be re-read.
- **The pin refusal and its win-first order are built** (S141); the exporter only supplies the polygons.

## 1 · Build, measuring before deciding

1. **§3e:** `display_name` with the upper rungs' names; run the real function over every anchor label in the
   records and read the table (*a deterministic transform needs no batch*).
2. **The polygon pipeline (§3c, S141 results), measure first:** print each export's settled tolerance, and its
   boundary error against the raw polygon, **on a land border, not only a coast** (the review's France/Germany case).
   Then decide, on that output: an error bound in place of the 20 KB budget; topology-aware simplification
   (mapshaper/TopoJSON, or Natural Earth 1:10m); the static dataset is **the user's call**.
3. **§3c's assert:** `polygon_for` proves the answer is inside its own (simplified) polygon and `die`s otherwise;
   a game that fails is held, not shipped. Keep it whatever (2) decides.
4. **§3f:** `probe_win_area.py`, read-only, polite (S115); prints the table and decides nothing.
5. **A real F7 export written**, and the page's polygons re-checked with `wendIsInside` on it.

**If the source changes:** re-run `tools/make_polygon_fixtures.py` (it needs shapely; `tools.md`) and the
Kotlin suites; ISO keys for countries, admin-1 names matched to Nominatim's `state` for the 9 giant countries.

**Exit:** §3g's S142 row, read from the output.

## 2 · Carried, not this session

The mask's head-word miss (S139 §4: the review gate rejects them) · `wend-gen`'s `git_commit` caveat · macOS 27
deprecations (app and `fm-writer` together, by differential) · the grapheme vs UTF-16 cap (note only) · the
off-anchor stop (only if the user asks) · what writes `review.json` (S145).
