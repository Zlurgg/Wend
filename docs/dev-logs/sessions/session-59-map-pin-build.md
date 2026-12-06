# Session 59 — Map-pin guess mechanic: BUILT on the bench

**Date:** 2026-07-15
**Branch:** `end-to-end-spike`
**Arc:** Part A of [`bench-spike-game-loop-playtest`](../../plans/bench-spike-game-loop-playtest.md) — the
settled-but-unbuilt map-pin + Haversine + distance-band guess. Sequencing: climate axis (S58) → **this build
(S59)** → testing/debug (S60) → planning → Track-B.

## What this session did

Built the **map-pin guess mechanic** on the bench — the single biggest unvalidated *core* product feature
(CLAUDE.md "Settled, don't relitigate" described it as intent; the bench still had the S13a place-name
text-match). It compiles, unit-tests pass, and installs — but is **not yet playtested on-device** (that's
S60, deliberately split off as a testing/debug session per [[feedback-session-separation]]).

### 1. Answer coordinate made load-bearing (commit `c1383ee`)

The map-pin scores against the anchor's real coordinate, so it had to become real and non-null, not the
prior "cosmetic recorder coord" with a `(0,0)` fallback.

- **Geo-coverage audit** (live en.wikivoyage, the 8 `PLACE_CATEGORIES` = 1,107-title pool, 200-title random
  sample): **~100% coverage** (157/158). The one "miss" (Tarra-Bulga NP) actually HAS coords — but as
  `{{geo|zoom=13|lat|long}}`, a **leading named param** that defeated the old position-locked regex.
- **`parseGeo` hardened** — capture the `{{geo|…}}` body, drop any param containing `=` (zoom=, layer=, id=),
  take the first two bare numerics. Recovers the zoom-first variant + any `mapframe`-style sibling.
- **`(0,0)` fallback killed** — no parseable coord → `return@repeat` (repick within `MAX_REROLL`), never a
  `(0,0)` anchor (would drop Pip in the Atlantic, break Haversine). Given ~100% coverage this near-never fires.
- **On-device verified** (batch ×10, same `RandomWikivoyageAnchorPicker` the game uses): 5/5 pulls got real,
  correct coords on attempt 1 — zero `(0,0)`, zero repicks (Zalaszentgrót, Baku, New Orleans/Algiers, Munich
  district, Rauma). Districts (~21% of the pool) resolve their own precise coords.

### 2. Deterministic scoring (commit `8e9dd9e`)

- **`game/GuessScoring.kt`** — `haversineKm` + a 6-rung `DistanceBand` ladder (Bullseye ≤25km, Hot ≤100,
  Warm ≤500, Lukewarm ≤1500, Cold ≤4000, Frozen >4000) + `scoreGuess` → `GuessResult(distanceKm, band)`.
  Pure Kotlin; geometry referees, never the model ([[e2b-voice-not-referee]]). 5 unit tests (London–Paris
  ~344km, London–NYC ~5570km, band boundaries, symmetry) — green.

### 3. Map dependency + UI (commits `8e9dd9e`, `ce80203`)

- **Dependency chosen against CURRENT (mid-2026) library state, not memory** (the plan deliberately deferred
  this — "CMP map options move fast"): **MapLibre Compose `org.maplibre.compose:maplibre-compose:0.13.0`** —
  Compose Multiplatform, default demo tiles, **no API key / no billing**, Android+iOS ~90% (carries to the
  Track-B iOS port). Beat Google Maps Compose (billing), osmdroid (View-based, Android-only), and a
  static-image stand-in (a fake map undercuts the "does a pin feel good?" read). Resolves against Kotlin
  2.4.0 + CMP 1.11.1 with **no version bump**.
- **`game/MapGuessSurface.kt`** — `GuessMap`: world map; tap → drop guess pin (red CircleLayer); reveal shows
  the answer pin (green). Pins are GeoJSON `CircleLayer`s (no icon asset). API verified against the 0.13.0
  docs/demo (`MaplibreMap`, `onMapClick`, `rememberCameraState`/`CameraPosition`, `Position`,
  `rememberGeoJsonSource`, `CircleLayer`, `const`).
- **State + session** — `GameState.guessPin`/`guessResult`; `GameSession.dropPin` (place) + `submitPinGuess`
  (Haversine to the hidden `opener.jitteredCoord`; bullseye wins, else a warmer/colder verdict, game
  continues).
- **`GameScreen`** — `MapGuessForm` replaces the text `GuessForm` in ASKING (map + submit + band verdict);
  reveal shows both pins + the closest-guess distance. The old `GuessMatching.kt` text-match is now unused
  (Track-B deletes it).

### 4. Overpass tidy (part of `c1383ee`)

Added DEV/HARNESS-ONLY markers to `OverpassClient` + its `WendApplication` construction — Overpass is off the
game path (random-Wikivoyage since S14a), kept only for the harness batch button; Track-B shouldn't port it.

## Kinks for S60 (built but UNVERIFIED on-device)

1. **Vulkan-on-emulator render** — 0.13.0 defaults to Vulkan on Android; the CPU emulator may render blank →
   OpenGL fallback via `MapOptions(renderOptions=…)` (repo `RenderOptionsDemo.android.kt`). **#1 thing to check.**
2. **`rememberGeoJsonSource` dynamic update** — does re-tapping actually MOVE the red pin, or stick to the
   first drop?
3. **Distance-band thresholds** — first-pass; tune against real global-pool games.
4. **Show exact km?** — currently shows `~340 km away`; may over-inform. Band-only vs band+km — decide in playtest.
5. **Reveal camera** — static world view; consider `camera.animateTo` to frame both pins.
6. Then the **end-to-end coherence playtest** (~5–8 games).

## Method notes

- **Checked current library standards live** rather than trusting a Jan-2026 cutoff (user prompt) — MapLibre
  Compose has matured into a genuine near-1.0 CMP option since; six months ago I'd have defaulted to Google Maps.
- Human read remains the arbiter for S60 (UX/feel, [[feedback-good-clue-not-no-defects]]); the build here is
  just the instrument.
