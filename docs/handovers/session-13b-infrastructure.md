# Session 13b Handover — Infrastructure cleanup before Session 14

## What this session is

A half-day infrastructure session that lands three cross-cutting cleanups *before* Session 14 (Path C city-scope data enrichment) runs the next research probe. The goal is to remove three frictions that compound across every probe regardless of research direction — none of them are research-shaped on their own, but each pays back many-fold over subsequent sessions.

This is **not** a research session. No prompt changes, no new data sources (Wikivoyage layer ships in S14, not here), no model-tier changes. Just plumbing.

## Read first (in order)

1. [Session 13a dev-log close](../dev-logs/sessions/session-13a-end-to-end-spike.md) — what the playtest surfaced, especially the 504 frequency observation and the per-session-recorder need.
2. [`data-enrichment-direction.md`](../notes/data-enrichment-direction.md) — Path C framing that S14 will build on. S13b doesn't implement Path C, but is shaped to make S14's data-enrichment land cleanly.
3. [`location-data-api-options.md`](../notes/location-data-api-options.md) — Geoapify decision (decision 1 below) is grounded here.
4. The harness's existing `OverpassClient.kt` + `MenuRetry.kt` — understand the integration surface before changing the endpoint.
5. `TwoStageOpenerCell` and `MultiCandidateClueCell` data classes — the per-session recorder writes these verbatim, so know the shapes you'll be writing out.

## What's already in place

- `WendApplication` + `GameSession` (S13a) — the obvious place to hook the per-session recorder.
- `OverpassClient` (existing harness code) — the obvious place to swap the API.
- `MenuRetry.fetchMenuWithRetry` — the abstraction that lets us switch the underlying fetch without touching the runners.
- `LiveOverpassFetcher` — wraps the client in the `MenuFetchSource` contract that runners consume.

All the integration surface for both work items already exists. S13b is small-surface-area work against well-defined seams.

## What's NOT in place

- A Geoapify client or any non-Overpass `MenuFetchSource` implementation.
- Per-session JSON serialisation for game runs (the harness has batch JSON for probes — game sessions are currently fire-and-forget).
- A documented place to file the recorded JSONs (the harness writes to `externalFilesDir/test-results/`; we may want a sibling folder).

## Design decisions for sign-off

Five decisions to settle before coding. Same decision-doc format as the S13a handover.

### 1. Overpass replacement — Geoapify vs self-host vs do-nothing

- A: **Geoapify Places API.** Swap `OverpassClient.nearbyFeaturesDetailed` to call Geoapify's `/v2/places` endpoint. Free tier: 3,000 credits/day (~90k/mo), no credit card required. Code change: ~20-30 lines, mostly new endpoint URL + response-shape mapping. **Recommended.**
- B: **Self-hosted Overpass.** Deploy Overpass against the UK extract on Oracle Cloud Free Tier (4 OCPU + 24 GB ARM forever-free) or Hetzner (~€5/mo). Endpoint becomes our own URL. Bigger commitment; bigger reward at scale.
- C: **Do nothing** — keep public `overpass-api.de`, accept the 504 risk on probes + playtest.

A is recommended because (i) zero cost, (ii) ~30 lines vs setting up a VPS, (iii) Geoapify SLAs are vastly better than public Overpass, (iv) if we ever exceed free tier (90k/mo) the upgrade path to self-host is one config change in `WendApplication`. The investigation will not approach 90k Overpass queries/month at any realistic rate.

Sub-decision: do we keep the `OverpassClient` name or rename to `PlaceClient` / similar? Recommendation: keep `OverpassClient` for now and rename only if the abstraction proves wrong during S14 — premature rename costs commits with no value.

### 2. Per-session game recorder — shape

- A: **One JSON file per game session**, written at game-end (correct guess, give up, or anchor-leak end). Captures the full game lifecycle as one structured artefact. **Recommended.**
- B: One JSONL file per game, line-per-event (opener written / clue revealed / guess submitted / reveal). Better for streaming analysis; worse for per-session re-reading.
- C: One JSON file *appended to* a per-day or per-week aggregate. Worse — harder to extract individual games and easier to corrupt the aggregate.

A is recommended because the analysis pattern that motivated the recorder is "what did *this game* produce, can we re-read this opener and the 6 clues together?" — that's a per-session question, not a per-event question. JSONL is a real option but the simpler shape is easier to use with `jq` and Python scripts.

### 3. Per-session recorder — schema

The proposed schema captures everything the harness records about a probe-shaped run plus the user-side interactions:

```json
{
  "session_id": "session-13a-spike-2026-06-16T13-22-15Z-Whitstable",
  "session_label": "session-13b-onwards-game-runs",  // promptStrategy equivalent
  "started_iso": "2026-06-16T13:22:15Z",
  "ended_iso": "2026-06-16T13:42:08Z",
  "outcome": "GUESSED_CORRECTLY | GAVE_UP | ANCHOR_LEAK_END",
  "device": { ... DeviceInfo verbatim },
  "model": { ... ModelInfo verbatim },
  "git_commit": "...",
  "anchor_label": "Whitstable",
  "jittered_coord": { "lat": 51.36, "lng": 1.03 },
  "lens_rotation": ["WATCHER", "FORAGER", "WALKER", "ARCHITECT", "SOUND", "LINGUIST"],
  "opener_cell": { ... full TwoStageOpenerCell verbatim },
  "clue_cells": [ ... list of full MultiCandidateClueCell verbatim ],
  "guesses": [
    {"text": "Margate", "submitted_iso": "...", "matched": false},
    ...
  ],
  "clue_reveals": [
    {"lens": "WATCHER", "revealed_iso": "...", "anchor_leak": false},
    ...
  ]
}
```

Recording everything verbatim (no transforms) means the recorder can be a thin glue layer, and analysis scripts read the same data classes the harness already understands.

### 4. Per-session recorder — storage location

- A: **`getExternalFilesDir("game-sessions")`** alongside the harness's `getExternalFilesDir("test-results")`. Easily extracted via `adb pull` for analysis. App-scoped (no `READ_EXTERNAL_STORAGE` permission needed). **Recommended.**
- B: `getFilesDir()` (internal, app-only). Requires `adb shell run-as` to pull. Inconvenient.
- C: Upload to a remote server. Violates the privacy-of-user-data constraint and isn't needed at this stage.

A keeps the privacy posture clean (no network) and matches the harness convention.

### 5. Benchmark log noise cleanup

The current `GemmaEngine.generate` warns once per call: `BenchmarkInfo unavailable: ... Benchmark is not enabled.` We verified mid-S13a that 0.12.0 has no public API to enable it (verified via `javap` on the AAR). Three options:

- A: **One-time WARN at engine load**, suppress per-call warnings. Replace the per-call `Log.w` with a flag + per-engine-load warning. **Recommended.**
- B: Silence entirely. Simpler but loses the signal that we *can't* get tokens/sec.
- C: Leave as-is. Accept the log noise; do nothing.

A balances honesty with noise reduction. Once 0.12.0+ ships an EngineSettings.BenchmarkParams field, we revisit and enable properly.

## Decisions summary table

| # | Decision | Recommended default | Alt to consider |
|---|---|---|---|
| 1 | Overpass replacement | **Geoapify Places API (free tier)** | self-host on Oracle Cloud / Hetzner |
| 2 | Recorder shape | **One JSON per game session, written at game-end** | JSONL line-per-event |
| 3 | Recorder schema | **Verbatim TwoStageOpenerCell + MultiCandidateClueCell + interactions** | (no real alternative) |
| 4 | Recorder storage | **`externalFilesDir/game-sessions/`** | internal `filesDir` |
| 5 | Benchmark log | **One WARN at engine load, suppress per-call** | silence entirely / leave noisy |

## Implementation order

About 4-5 hours, plus a quick verification playtest. No emulator-only steps.

1. **Geoapify integration** (~1.5 hr).
   - Sign up at `geoapify.com`, generate an API key. Add to `local.properties` (gitignored).
   - Add `GEOAPIFY_API_KEY` BuildConfig field via Gradle. **Do not commit the key.**
   - Add a new `GeoapifyClient.kt` in `harness/`, structured to fulfil the same `nearbyFeaturesDetailed(lat, lng): Result` shape the existing `LiveOverpassFetcher` calls. (Sibling class, not a replacement, so the old `OverpassClient` is reachable for comparison if needed.)
   - Make `WendApplication.liveFetcher` parameterised on which client. Default to Geoapify; keep Overpass swappable for a one-line switch.
   - Add unit tests covering the response-shape mapping (one happy path + one rate-limit case).

2. **Per-session recorder** (~2 hr).
   - New file `androidApp/src/main/kotlin/uk/co/zlurgg/game/SessionRecorder.kt`.
   - `GameSession` accumulates the recordable state (opener cell, clue cells as they prefetch, guesses, clue reveals) as part of its existing `GameState` or alongside it.
   - On game-end (`endGame` or anchor-leak), serialise the full record to `externalFilesDir/game-sessions/{session_id}.json`.
   - Schema as decision 3.
   - Unit test: feed a fake completed-game GameSession state, verify the JSON file written matches a golden fixture.

3. **Benchmark log noise cleanup** (~15 min).
   - In `GemmaEngine`, add a `@Volatile var benchmarkAvailable: Boolean? = null` field.
   - First time `getBenchmarkInfo` fails, set the flag and emit the single WARN.
   - Subsequent failures: silent.

4. **Verification playtest** (~30 min).
   - Run 1-2 games end-to-end on the OnePlus.
   - Confirm: no 504s (Geoapify reliability), session JSON files written to externalFilesDir, no per-call BenchmarkInfo warnings after the first.

## What stays the same

- All runners (`TwoStageOpenerRunner`, `MultiCandidateClueCellRunner`, `GatedClueCellRunner`).
- All prompts and prompt-strategy strings.
- The model (Gemma 4 E2B, A1 tier — S14 may move to A2 measurement but S13b doesn't).
- The harness and its activity / probe buttons.
- `GameScreen` UI (no visible changes from S13b).
- Game mechanic and game flow.

## What success looks like

- A run-to-completion game with **zero 504 retries** (because Geoapify isn't a free community instance).
- After the game ends, a single `session-13b-…json` file at `/sdcard/Android/data/uk.co.zlurgg/files/game-sessions/`, fetchable via `adb pull`, containing the verbatim opener cell + 6 clue cells + guess history + clue reveal history.
- Logcat for the game shows the `BenchmarkInfo unavailable` line exactly once at engine load and never again per-call.
- All existing unit tests still pass (74+ tests across the harness + game suites).

The session closes with a dev-log entry that:
- Documents the Geoapify swap and notes any response-shape surprises.
- Includes the JSON of one playtest game session for the record.
- Confirms (or refutes) "Geoapify response shape is rich enough for the current prompt" — the existing prompts assume Overpass-shape menus, so the structural difference (if any) needs to be confirmed before S14 builds on top.

## What's NOT in scope

- **No Wikivoyage integration** — that's S14, not S13b.
- **No bundled country-facts asset** — S14, not S13b.
- **No prompt changes** — S13b validates the data path; S14 validates the content.
- **No new lens prompts** — same 6 lenses, same prompts.
- **No model-tier change** — A1 (Gemma 4 E2B) stays for S13b. Probe 10 (A2 measurement) is its own session.
- **No UI changes** — recorder runs invisibly.
- **No iOS work** — Android only.
- **No analytics / telemetry / phone-home of any kind** — recorder writes to the device only.
- **No self-hosted Overpass** — only if Geoapify free-tier proves binding, which it won't at investigation scale.

## Failure modes pre-named

1. **Geoapify response shape doesn't map cleanly to OSM tags.** Geoapify returns categorised JSON instead of raw OSM `tags=`. Mitigation: write a small adapter that produces the same `OsmElement.tags` shape the existing `buildMenu` consumes. If categorisation loses information our existing prompt depends on, document and surface — that's a real S14 concern.
2. **Geoapify API key checked in by mistake.** Mitigation: `local.properties` is `.gitignore`d already; BuildConfig field, not a string constant in source; add a pre-commit check for `geoapify` in any staged file if we want belt-and-braces.
3. **Per-session recorder writes during prefetch coroutine cancellation.** When the user taps Play again or game-end is triggered mid-prefetch, we want a partial recording (showing what *was* generated) not an exception. Mitigation: write defensively — if `clue_cells` has 3 entries when the game ended, the recording has 3 entries.
4. **JSON file written while game is in progress (intermediate state).** Decision 2 says write at end — so no, but worth verifying the implementation doesn't write incrementally.
5. **External files dir permission on Android 14+.** Newer Android versions are stricter about external storage. App-scoped `externalFilesDir` is exempt — no permission needed. But if we mistype the path, we hit a permission error.
6. **Benchmark info eventually gets supported in LiteRT-LM 0.13+.** Then our "WARN once and silence" hides actual progress. Mitigation: the WARN says explicitly "0.12.0 doesn't expose this" so the next dev knows to revisit. Low risk.

## What this does NOT do

- **Does not advance the investigation.** All work is infrastructure. The research question (data-thinness gap closing under Path C) is S14's job.
- **Does not change the model behaviour or prompts in any way.** S14 may, but S13b doesn't.
- **Does not change the UX visibly.** Recorder is invisible; Geoapify is a backend swap.
- **Does not introduce KMP UI or cross-platform code.** Android-only.

## After S13b

- **S14 — Path C city-scope data enrichment.** The headline investigation session. Wikivoyage integration, bundled country-facts asset, Probe 11-equivalent across the v4 fixture anchors (or live Geoapify menus) to measure whether richer data closes the S13a "not enough detail" gap.
- **Probe 10 — AFM / AICore measurement.** Device-gated; runs when devices are available.
- **S14-alt (country-scope) returns** only if S14 (Path C) concludes data enrichment alone isn't enough.

## Decisions needed from you

For each of the 5 decisions above, the summary table below repeats. Sign-off here unblocks coding.

| # | Decision | Recommended default | Alt to consider |
|---|---|---|---|
| 1 | Overpass replacement | **Geoapify Places API (free tier)** | self-host on Oracle Cloud / Hetzner |
| 2 | Recorder shape | **One JSON per game session, written at game-end** | JSONL line-per-event |
| 3 | Recorder schema | **Verbatim TwoStageOpenerCell + MultiCandidateClueCell + interactions** | (no real alternative) |
| 4 | Recorder storage | **`externalFilesDir/game-sessions/`** | internal `filesDir` |
| 5 | Benchmark log | **One WARN at engine load, suppress per-call** | silence entirely / leave noisy |
