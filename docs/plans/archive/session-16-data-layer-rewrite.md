# Session 16 — Data-layer rewrite: Wikivoyage-primary, place-unit

## Context

S13a's headline playtest finding: **"there isn't enough real detail for a user to guess the place accurately."** S14a then proved the *data* premise — zero-auth public Wikivoyage carries described, recognisable clues down to the village scale — but bolted it on as a **decorator over the Overpass fetch**, so it only fired on a successful Overpass call and silently fell back to OSM-only on a 504. The public Overpass instance also returns 504s under load (`location-data-api-options.md`).

Thread D (the largest post-14b thread; roadmap order D → B → A) collapses both problems into one move: **drop Overpass from the game path, make Wikivoyage the primary source, and shift the unit of a day from a jittered coordinate to a place.** Reliability dissolves (no Overpass); the "Edinburgh = 10 pubs" bland-menu problem dissolves; a guidebook's See/Do/Buy listings are inherently more guessable than OSM amenity tags. The coverage audit (handover, 2026-06-19) confirmed all 8 game anchors + 14/14 diverse global anchors resolve with See/Do/Eat.

Decisions locked this session:
- **Section set — broad, weighted:** See/Do high; Understand/Buy/Get-around medium; Eat/Drink capped at 1–2 lines; logistics (Get in/Sleep/Learn/Go next/etc.) dropped. Counters the model's well-documented Eat/Drink pull (S14a "end-on-a-drink", `feedback-postcard-action-first`) **at the input** via per-section budget — structural weighting, model still picks *which* items (`feedback-ai-driven-choices`).
- **Static weighting now**; per-play section-emphasis variation deferred to the district-slice lever (handover) — build only if model-pass variety proves too samey.
- **Place-name policy:** the only leak is **bare locational naming** (Pip stating where he is). A name inside a real feature/street/dish ("the Snowdon Mountain Railway", "stones of San Marco") is a **clue, kept**. Confirmed by hand-classifying the V2b batch: **0/16 true bare-naming leaks** — the "5–7/16" count was over-counting clues. → **No `GUESS_OPENER` change** (per #23, 0/16 gives no evidence to justify one). The policy's data-side half (distiller *keeps* names) is implemented below.

## Approach

### 1. `WikivoyageEnrichment.kt` → reframe decorator to primary fetcher (rename file → `WikivoyageFetcher.kt`)

**`WikivoyageClient`** (keep the class; adjust):
- `extract(title)` — add `exsectionformat=wiki` so the plaintext keeps `== Heading ==` / `=== Sub ===` markers (verified live: clean prose + splittable headings, one API call, no per-section round-trips).
- Keep `searchArticleTitle` (now **primary**) and `nearestArticleTitle` (now geo **fallback**). Resolution order **flips** vs S14a: label-search first (corrects the natural-feature geo-drift the audit found — Fuji→Fujiyoshida, Hallstatt→Salzkammergut — and the Cambridge miss), geo only if label-search returns nothing. No place→title map (stays organic).

**New pure functions (unit-testable, no network/engine):**
- `splitSections(extract): List<Pair<String,String>>` — split on level-2 `== Heading ==`; accumulate level-3 `=== Sub ===` content under its parent level-2; lead text before the first heading buckets into "Understand".
- `categoryFor(heading): Category?` — case-insensitive map: See→SEE, Do→DO, Understand→UNDERSTAND, Buy→BUY, "Get around"→GET_AROUND, Eat→EAT, Drink→DRINK, else→null (dropped).
- `buildWeightedSlice(sections, budgetChars ≈ 9000): String` — allocate the ~2.5k-token budget across categories by weight (See/Do ~25% each, Understand/Buy/Get-around ~12–15% each, Eat ~8% ≈ 1–2 items, Drink ~3% ≈ 1 item), truncate each section to its share, assemble as labelled blocks so the distiller knows what each is. The small Eat/Drink budget *is* the cap. Weights live as named constants for easy tuning from game records.

**`WikivoyagePrimaryFetcher : MenuFetchSource`** (replaces `WikivoyageEnrichingFetcher`; drops the `delegate` param):
```
invoke(anchor, jitterIdx):                     // jitterIdx now unused (no jitter)
  title = client.searchArticleTitle(anchor.label) ?: client.nearestArticleTitle(anchor.lat, anchor.lng)
  if null → MenuFetch.Failure("no wikivoyage article")     // no OSM fallback now; audit says rare
  extract = cache.getOrFetch(title) { client.extract(title) }
  slice   = buildWeightedSlice(splitSections(extract))
  distilled = engine.generate(WIKI_DISTILL_SYS, buildWikiDistillUserMessage(slice),
                              DEFAULT_SAMPLER_BASE.withSeed(Random.nextInt()))   // per-play variation
  lines = parseLines(distilled.text).take(maxLines)
  if empty → MenuFetch.Failure
  MenuFetch.Success(coord = JitteredCoord(anchor.lat, anchor.lng),     // base coord, no jitter
                    query = "wikivoyage:$title", rawExcerpt = slice.take(2048),
                    elementCount = lines.size, menu = lines)
```
- **Distiller reframe (`WIKI_DISTILL_SYS`):** flip from S14a's "described particulars, names removed" to **"the named, specific things a guidebook lists as what you can see and do here — keep the names, they are the clues"**; reinforce "favour what there is to see and do over food and drink" (belt-and-braces on the input-side cap); keep #16 conditions-not-examples. `parseLines` (structure-only line/bullet stripping) is reused unchanged.

### 2. Per-play seed variation (so the model pass actually varies without jitter)

Today the game's planner/writer seeds are fixed (1000 / 2000…, cellIdx=0); variety came only from jitter. Removing jitter would make every same-anchor game byte-identical. `TwoStageOpenerRunner` already accepts `plannerSeedOffset`/`writerSeedOffset` params.
- **`GameSession.generateOpener`**: pass a per-game random base (e.g. `Random.nextInt(...)`) into those offsets so picks + prose vary per play.
- **Distiller**: seeded with `Random.nextInt()` per call (above) — precedent: `HarnessScreen.kt:152`.

This is what gives the handover's "variety comes from the fresh model pass" a real chance — and makes the verify-item measurable rather than trivially zero.

### 3. Thin resilience cache (Decision #1 — allowed, not a fixed DB)

Small disk-backed TTL cache of the raw extract, keyed by title (`filesDir/wikivoyage-cache/<sanitised-title>.txt` + timestamp; TTL ~7 days; on fetch failure serve last-good stale). Variety lives in the model pass, so caching the static article costs zero variety while buying fewer API calls + offline-resilience. Kept deliberately minimal (`feedback-engineering-bar`).

### 4. Wiring — `WendApplication.kt`

- Replace `enrichedFetcher` (decorator over `liveFetcher`) with `wikivoyageFetcher = WikivoyagePrimaryFetcher(wikivoyage, engine, cache)`; `gameSession` uses it.
- **Keep** `overpass` + `liveFetcher` — still used by the **harness** (`HarnessActivity.kt:85` live-Overpass batch button). Only the *game* moves off Overpass.
- `GameSession` ctor param `liveFetcher: MenuFetchSource` → rename to `menuFetchSource` (cosmetic honesty; type already generic since S14a).

### 5. Tests

New unit suite for the pure functions: `splitSections` (level-2/level-3 nesting, lead bucketing), `categoryFor` (mapping + drops), `buildWeightedSlice` (budget allocation, Eat/Drink cap, dropped sections absent). Deterministic, no network/engine — matches the existing harness test pattern (`PromptsTest`, `OverpassClientTest`). The distiller/fetcher (engine-coupled) is verified by playtest, not unit test.

## Out of scope / follow-ups
- **Attribution** (Wikivoyage CC-BY-SA → About page): no About screen exists yet; note as follow-up, don't block.
- **Distiller+planner collapse** into one run: handover says measure, don't pre-decide — keep two-stage.
- Per-play section-emphasis variation (district-slice lever), country-scope, iOS, V5 form-rotation (thread B).

## Verification
1. `./gradlew :androidApp:testDebugUnitTest` — new section/weighting suite + existing 175 green.
2. `./gradlew :androidApp:assembleDebug` — compiles.
3. Emulator playtest (user-driven per `feedback-harness-driving`): start a game on a UK anchor, confirm the opener loads from Wikivoyage with no Overpass call, reads with guessable named detail. Play the **same anchor 2–3×** to eyeball repeat-visit distinctiveness (the handover's one open verify-item).
4. `adb pull` the game-session JSON(s) from `externalFilesDir/game-sessions/`; confirm the menu is Wikivoyage-derived named activities (not OSM tags), Eat/Drink are ≤1–2 lines, and the planner picked/writer narrated See/Do items. Compare repeat-visit records row-by-row for distinctiveness.
5. Dev-log entry + update the data-enrichment-direction note with the variety verdict.
