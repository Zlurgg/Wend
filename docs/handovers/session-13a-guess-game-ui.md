# Session 13a Handover — Guess-game UI on the multi-candidate runner

## What this session is

The first user-facing screen of Wend **and the first end-to-end concept spike of the whole product loop**. Until now the only entry point has been `HarnessActivity` — the prototype probe console, focused purely on model output measurement. Session 13.2 closed Probe 6 by adopting the N=3 multi-candidate clue cell runner as canonical; Session 13a wires that runner under a real game screen *driven by live Overpass*, exercising the full pipeline from anchor selection through OSM retrieval through inference to UI for the first time.

This is the first time the investigation's output (a working clue-cell production path) crosses from harness into product code, and the first time the OSM / Overpass / Nominatim path runs outside a probe fixture. The engineering bar shifts accordingly — per [[feedback-engineering-bar]], the game screen is product-shaped: SRP, named state, tests for the non-trivial logic. The runner + scorer + engine layer underneath is already product-shaped from S13.2.

## Read first (in order)

1. **Session 13.2 dev log** ([`sessions/session-13.2-probe-6-multi-candidate.md`](../dev-logs/sessions/session-13.2-probe-6-multi-candidate.md)) — the framework lever you're now building on; understand what "picked candidate" means before consuming it.
2. **Wend test bench design — guess loop section** ([`specs/wend-v1.md`](../specs/wend-v1.md#core-loop-post-reframe)) — the loop shape the UI implements.
3. **`HarnessScreen.kt`** — the existing Compose surface that drives the runner from buttons; the wiring patterns (engine load, runner.run with progress callback, error display) transfer directly to the game screen.
4. **`MultiCandidateClueCellRunner.kt` + `ClueLens`** — the runner you'll call per clue round and the 6 lens prompts that get rotated.
5. **`TwoStageOpenerRunner.kt`** — the opener path (planner → writer) the game will call once per day for the live opener.
6. **`OverpassClient.kt` + menu builder** — the live OSM path. Wend's first non-harness Overpass use; understand the menu shape and the retry-on-thin-menu behaviour before wiring it under the UI.

## What's already in place

- `MultiCandidateClueCellRunner` (N=3, 4-axis distinctiveness selection) — canonical for clue cells.
- `TwoStageOpenerRunner` (planner + writer) — canonical for openers.
- `LENS_VIABILITY_GATE` — gates Forager + Architect; always-on for Walker / Watcher / Linguist / Sound.
- `UkAnchors.seed` — the curated UK anchor list for opener locations.
- `OverpassClient` + menu builder — live Overpass path that returns the OSM menu for any jittered coordinate.
- `GemmaEngine` (LiteRT-LM 0.12.0 wrapper) — loads the model once; one-conversation-at-a-time API contract.
- v4 opener fixture (`session-12.5-opener-fixture-v4.json`) — 8 pre-generated openers + reserve menus, used by every clue-cell batch and a clean source for UI iteration.

## What's NOT in place

- Anything in `shared/commonMain` beyond the wizard default — `App.kt` is still the Compose Multiplatform greeting/click-me scaffold.
- `expect/actual` boundaries — the engine and runners are Android-only. Per [`CLAUDE.md`](../../CLAUDE.md) ("Don't generalize to `expect/actual` until both platforms have a working impl"), keep them Android-only this session.
- Persistence (SQLDelight, SharedPreferences) — nothing stored on disk.
- A non-harness launcher activity.
- Any guess-matching logic.

## Design decisions for sign-off

Nine decisions to settle before coding. Each names a recommended default + the trade-off; same decision-doc format as the 13.2 handover.

### 1. Where the game UI lives in the app

- A: **Add a new `WendActivity` as a separate launcher, alongside `HarnessActivity`.** Both ship in the debug APK; the game is the primary launcher, the harness is reachable from the launcher list. (Recommended.)
- B: Replace `HarnessActivity` as launcher; harness becomes accessible only via `adb am start`.
- C: Add the game screen as another tab inside `HarnessScreen`.

A keeps the dev loop intact (probes still one-tap from the app drawer) without polluting the user experience. The harness can be stripped from store builds later via a build-flavor or manifest-condition.

### 2. Screen count

- A: **One screen, two states (asking + revealed).** No NavHost yet. (Recommended.)
- B: Two screens (Home/Guess + Reveal) with a NavHost.
- C: Full v1 four-screen NavHost (Home / Reveal / Scrapbook / Settings).

The loop's bones are one screen — opener at top, clue history below, guess input + "ask for a clue" + "give up" at the bottom. Reveal is the same screen with the anchor name shown + input disabled. NavHost is over-engineering before the loop is proven; Scrapbook + Settings are 13b/13c work.

### 3. UI code location — `shared/commonMain` or `androidApp`

- A: **`androidApp/.../game/`**, Android-only Compose. (Recommended.)
- B: `shared/commonMain` Compose Multiplatform.

The runners + engine are Android-only by deliberate choice; pulling the UI into common would force the runner abstraction prematurely (per CLAUDE.md). Build the screen Android-only this session; lift to `commonMain` when iOS llama.cpp is wired and the runner can go through an `expect/actual`.

### 4. Opener source — live Overpass or fixture replay

- A: **Live Overpass — every opener is the real pipeline (pick anchor from `UkAnchors.seed` → jitter → Overpass query → Nominatim reverse-geocode → menu build → two-stage opener).** (Recommended — this session is the end-to-end concept spike, not a UI iteration session.)
- B: Fixture-backed default with a live toggle.
- C: Fixture-only — `WendActivity` plays through the 8 v4 openers in sequence.

A adopted on user direction: the harness has answered the model question; 13a's job is to prove the real loop works end-to-end. The v4 fixture stays reachable from `HarnessActivity` for prompt-iteration work but doesn't appear in the game path. Live Overpass + jitter + reverse-geocode add ~5–10s on top of opener inference; the wait is part of the conceit ("Pip is getting there").

### 5. Clue generation timing — background prefetch vs on-demand

- A: **Background prefetch starting the moment the opener renders.** Lens rotation is fully determined at opener time (anchor + reserve menu + `lenses.shuffled()` order all fixed); nothing the user types changes any clue. Start generating clue 1 as soon as the opener appears, then clue 2 as soon as clue 1 finishes, etc. By the time the user has read the opener and typed a guess (~30–60s), clue 1 is usually ready. (Recommended.)
- B: On-demand per tap — each "ask Pip" fires the runner from cold.
- C: Pre-generate all 6 upfront before showing the opener.

The LiteRT-LM one-conversation-at-a-time constraint (S12.6) forces serial generation, but serial-in-the-background is the right shape regardless. Compared to on-demand (B), this trades the 3-4 min per-tap wait for ~0s in the common case + occasional brief catch-up if the user is faster than generation. Compared to upfront (C), it doesn't make the user wait 20 min before reading the opener. Cancel the prefetch queue on game end (correct guess / give up); wasted inference on early-give-up is acceptable cost.

Sub-decision: how many cells ahead to keep generating.

- 5a: **All 6 cells — fire-and-forget the full queue, cancel on game end.** Simpler state machine. ~20 min of background inference per game; ~10–15 min wasted on average. (Recommended for 13a.)
- 5b: At-most-1-ahead — only run the next cell while user is reading the current one. Conservative on battery; user waits briefly if they ask faster than generation.

5a is the right pick for the spike — the wasted CPU is invisible to the user and the state machine is one queue + one cancel. 5b is a v1 polish concern, not a 13a one.

### 6. Lens rotation strategy

- A: **Pre-shuffle all 6 lenses at opener time; present in shuffled order.** Maximum 6 clue rounds per opener; no lens repeats. (Recommended.)
- B: Random pick per round, with replacement.
- C: Round-robin starting random; cycle if user asks for >6 clues.

Pre-shuffle (A) is deterministic per opener (good for debug), guarantees variety (each lens fires at most once), and caps the game naturally at 6 rounds. The cap matters — without it the user can wait through 30 min of inference per game.

### 7. Persistence

- A: **In-memory only.** App kill → state lost. Open the app → generate a fresh opener. (Recommended.)
- B: SharedPreferences for "today's game in progress".
- C: SQLDelight for the full scrapbook.

13a is the loop's first end-to-end test; persistence is 13b/13c. In-memory keeps the surface minimum.

### 8. Guess matching

- A: **`guessTokens(anchorLabel)` sibling function in `androidApp/.../game/`** + unidirectional "guess.lowercase() contains token.lowercase()" match. Token rules: (i) split label on `/` so `"Lake District / Keswick"` becomes `["Lake District", "Keswick"]`; (ii) keep each split half as a full-token; (iii) also add single-word tokens with length ≥ 5 that are not in an extended stop-list (`town`, `lake`, `district`, `park`, `square`, `harbour`, `harbourside`, `old`, `new`, `city`, `the`, `and`, `of`). (Recommended.)
- B: Reuse `anchorTokens()` as-is with the scorer's bidirectional match.
- C: Exact-match against the full anchor label.
- D: Approximate (Levenshtein distance).

B (the original recommendation) is **broken** for the current seed list along two axes:
- `anchorTokens("Edinburgh Old Town")` returns `["Edinburgh Old Town", "Edinburgh", "Town"]` — combined with the scorer's bidirectional `cl in it || it in cl` match, a guess of "Town" or "town" wins (because "town" is contained by "Edinburgh Old Town"). Same problem with "Lake" on `Lake District / Keswick`.
- The scorer's `anchorTokens()` was designed for **leak detection** (flagging anchor mentions in clue text, where over-matching is acceptable conservatism), not for guess validation. Reusing it conflates two different use cases.

A fixes both axes:
- Unidirectional `guess.contains(token)` (not the bidirectional `in` chain) means "Town" no longer wins on Edinburgh — `"town"` doesn't contain `"Edinburgh"`, `"Edinburgh Old Town"`, or anything else in the token list.
- Stop-list + length ≥ 5 drops "Lake", "Town", "District" before they enter the token list at all.
- Split-on-`/` keeps natural multi-word guesses working — guess "Lake District" still wins on `Lake District / Keswick` because `"lake district"` contains the split-half token `"lake district"`.

Trace through the seed list under A:

| Anchor | `guessTokens` returned | Match examples |
|---|---|---|
| Bristol harbourside | ["Bristol harbourside", "Bristol"] | ✓ "Bristol", ✓ "Bristol harbourside"; ✗ "harbourside" |
| Edinburgh Old Town | ["Edinburgh Old Town", "Edinburgh"] | ✓ "Edinburgh"; ✗ "Town" |
| Snowdonia / Llanberis | ["Snowdonia", "Llanberis"] | ✓ "Snowdonia", ✓ "Llanberis" |
| Lake District / Keswick | ["Lake District", "Keswick"] | ✓ "Lake District", ✓ "Keswick"; ✗ "Lake" |
| Whitstable | ["Whitstable"] | ✓ "Whitstable" |
| York | ["York"] | ✓ "York" (4-char anchor — full label always kept regardless of length rule) |
| Cornwall / St Ives | ["Cornwall", "St Ives"] | ✓ "Cornwall", ✓ "St Ives"; ✗ "Ives" alone |
| Cambridge | ["Cambridge"] | ✓ "Cambridge" |

Note the length-≥-5 rule applies to *additional single-word tokens*, not to the full-label / split-half tokens. "York" stays matchable.

D is over-engineering; the anchor list is 8 entries (50-100 post-prototype), typos can re-try. C breaks the natural "Lake District" → `Lake District / Keswick` read.

### 9. Stretch — single thorough playtest, plus variance notes via app-restart

The product is **one daily round per game**. Multiple back-to-back games in one session contradicts the daily-cadence design and is not part of 13a's success criteria.

If 13a closes early:
- Playtest one game thoroughly. Capture qualitative notes on (a) the lens that landed strongest, (b) live-Overpass + jitter behaviour on the chosen anchor, (c) Overpass / Nominatim latency and any error rates, (d) UX rough edges 13b should pick up.
- If anchor variance is wanted, **restart the app** to draw a different anchor (no persistence means cold launch = new opener). Two or three restarts is fine for a quick variance sanity-check — but each is its own playtest, not a continuous session.

The "Play again" button in step 7 of the implementation order is a **13a-only dev convenience** for playtesting iteration, not product behaviour. 13b/13c will remove it when daily-cadence persistence lands (today's-game-already-played gate).

## Decisions summary table

| # | Decision | Recommended default | Alt to consider |
|---|---|---|---|
| 1 | UI location in app | **WendActivity as new launcher, harness alongside** | replace harness as launcher |
| 2 | Screen count | **1 screen, 2 states** | NavHost over 2–4 screens |
| 3 | Code location | **`androidApp/.../game/`** | `shared/commonMain` |
| 4 | Opener source | **Live Overpass — real pipeline every game** | fixture / fixture-with-toggle |
| 5 | Clue timing | **Background prefetch, all 6 cells, cancel on game end** | on-demand / upfront wait |
| 6 | Lens rotation | **Pre-shuffle once, cap at 6 rounds** | random / round-robin |
| 7 | Persistence | **In-memory only** | prefs / SQLDelight |
| 8 | Guess match | **New `guessTokens()` + unidirectional contains + stop-list** | reuse `anchorTokens()` / exact / approximate |
| 9 | Stretch | **One thorough playtest; variance via app-restart only** | defer to 13b |

## Implementation order

About 5–6 hours of work + an emulator playtest. Steps that can run in parallel are flagged.

1. **`GameState` data class + `GameSession` process-scoped singleton** — held by `WendApplication` (subclass of `android.app.Application`, registered in the manifest). Exposes `StateFlow<GameState>` consumed by the Composable; owns the `GemmaEngine`, the in-flight `Conversation`, and the prefetch coordinator (step 5). **Not an Android `ViewModel`** — the engine + in-flight conversation must survive activity recreation (rotation, config change), which `ViewModelScope` does not guarantee cleanly with native long-running calls. `GameState`: opener, picked-anchor index, list of (lens, clue text) pairs *already revealed*, list of (lens, clue text) pairs *queued in prefetch*, list of guesses, game phase (Loading / Asking / Revealed). In-memory only. ~45 min.
2. **`GameScreen` Composable** — opener at top, revealed-clue history below, guess input + buttons at bottom. Read-only until state changes. ~1 hr.
3. **Live opener load path** — `UkAnchors.seed.random()` → jitter → `OverpassClient.query()` → `Nominatim.reverseGeocode()` → menu build → `TwoStageOpenerRunner.run()` → display. Handle thin-menu retry + Overpass timeout / network failure with a user-facing error state ("Pip couldn't find anywhere today — try again"). ~1.5 hr.
4. **Guess-match handler** — new `guessTokens(anchorLabel)` function in `androidApp/.../game/` (rules per decision 8) + unidirectional `guess.lowercase().contains(token.lowercase())` match → flip phase on success. Includes unit tests covering the seed-list trace table (Edinburgh "Town" doesn't win, Lake District/Keswick "Lake" doesn't win, "Lake District" wins on the half-token). ~30 min including tests.
5. **Background prefetch coordinator** — coroutine launched on opener-render that iterates the pre-shuffled lens list, fires `MultiCandidateClueCellRunner` per cell serially, pushes each result onto the queue, cancels on game end. ~1 hr. *(Can run in parallel with step 4.)*
6. **Ask-for-clue handler** — pops the head of the prefetched queue (or shows "Pip is still looking…" if not ready yet) and appends to revealed history. ~30 min.
7. **Reveal state** — anchor name + clue count + clue history visible; input disabled; **dev-only "Play again" button** cancels any in-flight prefetch and reseeds opener. Per decision 9, this button violates the daily-cadence design and exists for 13a playtest iteration only; 13b/13c will remove it when persistence + the today's-game gate land. ~30 min.
8. **`WendActivity` + manifest update** — new launcher; harness stays as a secondary activity. ~20 min.
9. **Manual playtest on emulator** — fire opener (live Overpass), wait for clue 1 to land in queue, ask 2–3 clues, guess wrong, give up, reveal. Verify queue cancels on game end. ~45 min iteration + retries.

Total: ~5.75–6.25 hr + ~45 min playtest. (Earlier estimate was 5–6 hr; +15 min for the guess-match tests and the more explicit `GameSession` singleton wiring; the spike's first-end-to-end-loop nature still means this is on the optimistic side — 7–8 hr is realistic if Overpass / Nominatim surfaces anything unexpected on first live use.)

## What stays the same

- `MultiCandidateClueCellRunner` + `TwoStageOpenerRunner` — production-shaped from S13.2; the game just calls them.
- `HarnessActivity` + `HarnessScreen` — the probe console stays. Probe 5h + Probe 6 + Probe 6b buttons remain reachable.
- All scorers, the engine wrapper, Overpass client — untouched.
- v8 prompts — unchanged. The framework lever locked in; no prompt-axis movement this session.

## What success looks like

A playable loop driven entirely by live data:

1. Launch the app → "Waking Pip up…" while engine loads → "Pip is heading out…" while Overpass + Nominatim resolve and the two-stage opener runs (~45–60s total) → opener appears.
2. Read the opener. Background prefetch has already started on clue 1. Type a guess. See "no, try again" or tap "ask Pip for a clue".
3. Tap "ask Pip for a clue" → in the common case clue 1 is already ready (instant reveal); otherwise "Pip is still looking…" until the prefetch coroutine pushes it on the queue.
4. Type another guess. Repeat. Each tap pops the next prefetched lens.
5. Eventually guess correctly OR tap "give up — show me where Pip went". Reveal shows the anchor name + clue count. Background prefetch cancels cleanly.
6. Tap "play again" → step 1 with a different anchor.

A working playtest with **live Overpass + live inference** is the load-bearing deliverable. This is the first end-to-end run of the real product loop; the harness has been proving the inference layer in isolation up to now.

The session log entry that closes 13a will document: (a) whether the live opener pipeline survived a multi-game playtest (Overpass / Nominatim error rates, thin-menu retry behaviour in the wild), (b) whether background prefetch kept ahead of typical user pace, (c) which lenses landed strongest across the playtest, (d) UX rough edges 13b should pick up.

## What's NOT in scope

- Scrapbook (saved games).
- Settings screen.
- Map display for reveal.
- Hot/cold guess feedback.
- Persistence of any kind.
- Daily cadence / "you already played today".
- iOS UI.
- Pulling runners into `commonMain` with `expect/actual`.
- Onboarding flow (Pip name, tutorial round).
- Persona picker (deferred indefinitely per S10.5 reframe).
- Live Overpass coverage beyond the UK seed list.

If 13a ends with persistence or scrapbook urges still bubbling, the answer is "13b". Scope this session at one playable loop, well.

## Failure modes pre-named

1. **Engine load takes 5–10s on emulator launch — blank screen reads as broken.** Mitigation: explicit loading state ("Waking Pip up…") between activity start and first opener. The harness already shows this; copy the pattern.

2. **Live Overpass / Nominatim slow or down.** First live use outside the harness. Mitigations: a) honour the existing `OverpassClient` retry-on-thin-menu behaviour; b) explicit timeout (10s Overpass, 5s Nominatim — confirm against the existing client config); c) user-facing error ("Pip couldn't find anywhere to go today — try again") with a retry button; d) consider Nominatim's 1 req/sec hard limit if the user spams "play again". Document any error rate seen during playtest in the closing log.

3. **User asks for clue 1 before prefetch finishes it (~3-4 min).** Most common in the first round if the user reads the opener fast. Mitigation: a) "Pip is still looking…" progress UI showing the in-flight stage; b) disable the button while waiting; c) framing copy ("Pip is going to look — be a moment"). Less painful than full on-demand because subsequent clues are usually ready instantly.

4. **Anchor-leak in a clue (probe 6 measured ~0% but it can happen).** Per [S10.5 design principle "honest-failure mode for clue leakage"](../dev-logs/sessions/session-10.5-product-reframe.md): if the clue text contains the anchor name substring, the round ends — the game reveals automatically. No post-processing. Detection reuses `detectAnchorLeak` from the scorer. Apply on each clue *as it's revealed*, not at prefetch time — a leaked clue that the user never sees because they already guessed correctly doesn't end the game.

5. **The user asks for >6 clues.** Cap at 6 (one per lens) — after the last lens, the "ask for a clue" button becomes "guess or give up". Don't recycle lenses; the model produces near-duplicates on round 2 of the same lens (S11.7 measurement).

6. **Configuration change (rotation) loses the prefetch queue.** A running `MultiCandidateClueCellRunner.run` call holds a `Conversation` that doesn't survive activity recreation. Mitigation: keep the engine + runner + prefetch coordinator in a process-scoped `GameSession` singleton (e.g. via `WendApplication`); the Composable observes its `StateFlow`. Already-prefetched clues survive; the in-flight cell may need to restart from scratch. Acceptable for v1.

7. **OOM on emulator under sustained inference.** The Pixel 8 emulator runs ~3.5 GB RSS during inference; rotation + image loading on top could OOM. Mitigation: nothing image-heavy in the UI for 13a (no map, no icons beyond what's already loaded).

8. **User gives up early; ~15 min of prefetch is wasted.** Expected cost of Decision 5a. Mitigation: explicit cancel on game end (the prefetch coordinator must check `gameEnded.value` between cells and bail). Worth verifying in the playtest that the cancel actually frees the engine before "play again" reuses it — `Conversation.cancelProcess()` exists in LiteRT-LM 0.12.0.

## What this does NOT do

- **Does not change any of the LLM stack.** No prompt edits, no scorer changes, no runner changes beyond instantiation. The runner is locked from S13.2.
- **Does not change the Overpass / Nominatim client.** First non-harness consumer of `OverpassClient`; if anything surfaces during playtest worth changing in the client itself, capture it for 13b — don't fix it inline.
- **Does not introduce KMP UI.** Stays in `androidApp/`. Cross-platform is a later session's problem.
- **Does not introduce persistence.** "Today's game" lives in process memory only.

## After 13a

**Reframed (Session 13.3 close).** The investigation has shifted from "build Wend the app" to **"crystallise learnings into planning docs that seed a future product"** — see [`CLAUDE.md`](../../CLAUDE.md) and [`investigation.md`](../investigation.md). The spike (13a) is research output, not the foundation of a v1 product; Wend-this-codebase is a research artefact. With that framing, the post-13a fork is:

- **Path A — close the investigation, write planning docs.** If 13a's playtest validates the loop end-to-end (live Overpass → two-stage opener → background-prefetched clue cells → guess match → reveal works in the wild), the answer to Q1–Q3 is fully evidenced and the next move is to write the planning docs (informed by the methodology principles, the dev log, the on-device-AI reference notes, and the spike's playtest evidence). Those docs seed a future product; that product's architecture is informed by — but not derived from — Wend's code.

- **Path B — iterate the spike to answer remaining questions.** If 13a surfaces specific unanswered questions worth a session each, follow-up spikes might address them:
  - **Persistence on the constrained engine** — does adding storage + a today's-game gate disturb the inference path or memory footprint?
  - **Cross-platform parity** — iOS llama.cpp `expect/actual` boundary; the cross-platform question is a separate research thread, currently the largest unknown.
  - **Onboarding + model download UX** — research material on the cold-start experience for on-device-AI products.
  - **Anchor-leak observability** — the honest-failure mode (failure mode 4) deserves its own session of measurement if it fires non-trivially in playtest.

These are framed as **possible research spikes, not product-roadmap steps**. None of them are committed; each gets weighed against "would a planning doc be richer with this evidence, or are we already ready to write?"

The previous version of this section listed 13b/13c/13d/14 as v1-product roadmap steps. That framing is superseded — it predates the Session 13.3 explicit acknowledgement that the project is research-focused and that the product seed comes from planning docs, not from continuing to build on this codebase.

## Decisions needed from you

For each of the 9 design decisions above, the table below summarises. Sign-off here unblocks coding.

| # | Decision | Recommended default | Alt to consider |
|---|---|---|---|
| 1 | UI location in app | **WendActivity new launcher, harness alongside** | replace harness as launcher |
| 2 | Screen count | **1 screen, 2 states** | NavHost over 2–4 screens |
| 3 | Code location | **`androidApp/.../game/`** | `shared/commonMain` |
| 4 | Opener source | **Live Overpass — real pipeline every game** | fixture / fixture-with-toggle |
| 5 | Clue timing | **Background prefetch, all 6 cells, cancel on game end** | on-demand / upfront wait |
| 6 | Lens rotation | **Pre-shuffle once, cap at 6 rounds** | random / round-robin |
| 7 | Persistence | **In-memory only** | prefs / SQLDelight |
| 8 | Guess match | **New `guessTokens()` + unidirectional contains + stop-list** | reuse `anchorTokens()` / exact / approximate |
| 9 | Stretch | **One thorough playtest; variance via app-restart only** | defer to 13b |
