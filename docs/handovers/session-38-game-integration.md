# Session 38 handover — Phase 3: game integration (+ #3 reserve enrichment)

> **STATUS — S38 done (2026-07-01, on-device Wend_E2B; 201 tests green).** All 5 gaps below closed +
> playtest-driven fixes. Full write-up in the Phase 3 **OUTCOME** box of
> [`android-showcase-poc`](../plans/android-showcase-poc.md); this note is the quick state.
> **Built:** appetite×form in the game opener (gap 1); TRANSIT Get-around grounding via new
> `WikivoyagePrimaryFetcher.fetchClueEnrichment` (gap 2); #3 richer reserve = a separate clue distill,
> relaxed Eat/Drink cap, run in `startPrefetch` behind reading (gap 3); menu source verified (gap 4);
> loop playable + read from recorder JSON (gap 5). **Playtest fixes:** removed the honest-failure
> **leak-END from the clue loop** (S37 lenses name features by design — [[feedback-answer-leak-definition]];
> kept as a recorded flag); **clue button only when a clue is buffered** (skipped lenses → old fixed
> count hung); **anti-repeat anchor guard**; game points at the **full 14-anchor corpus** (internationals
> unlock LINGUIST); **display-only markdown-emphasis strip** (`*beignet*`→`beignet`, recorder keeps raw).
> **Read (14 games):** wiring validated (TRANSIT/LINGUIST/enrichment all producing distinctive clues);
> the **stock-beat armature reconfirmed on internationals** = base-model floor, an AFM/PCC vector, not a
> PoC fix ([[project-forms-packaging-not-mode]]); one minor Lyon-FORAGER distinctiveness miss (relaxed-cap
> noise). **Parked for the product** (all in the plan): grammatical-device variety axis, frequency-weighted
> anchor selection, district-slice sub-place variety, graded "Marco Polo" guess ladder (game is binary
> today), Wikivoyage-production checklist (Enterprise + CC BY-SA), images-on-reveal. **Next:** finish
> playtest → close the spike + S38 dev-log entry; then Phase 4 (polish) is the remaining PoC work.


> **Cold-pickup for a fresh implementation session.** Android PoC **Phase 1 closed** (E2B holds) and
> **Phase 2 closed** (S37 — the reserve-grounded, name-first 4-lens clue set). **Phase 3 is game
> integration**: make the playable loop use the current best pipeline end-to-end. Read first: the
> Phase 3 section of [`android-showcase-poc`](../plans/android-showcase-poc.md) + the S37 dev log
> [`session-37-clue-refinement`](../dev-logs/sessions/session-37-clue-refinement.md).

## What's locked (don't re-open)

- **Model = E2B** (Phase 1). Resolution is E2B-only; the 1B/E4B AVDs are deleted.
- **Opener = appetite×form** (S29–S31), settled.
- **Clues = the S37 4-lens set:** FORAGER + ARCHITECT (reserve-gated, name-first) + TRANSIT (data-fired
  from the Get-around section, ungated, honest-out) + LINGUIST (non-English model-gated, sign-reading +
  leak guard). WATCHER/SOUND dropped. `CLUE_LENSES` already = these four.

## The gaps to close (verified in code, `GameSession.kt`)

1. **Opener runs BASELINE config (`GameSession.kt:249–259`).** The game's `TwoStageOpenerRunner` is
   built **without `openerForms` / `openerAppetites`** → it runs the plain S28-era opener, none of
   S29–S31. **Fix:** pass an **appetite×form rotation into the game's opener call** (one appetite × one
   form per game — decide the per-day seed/rotation; the crew is hidden, never surfaced to the user
   [[project-persona-voice-only]]). Mirror the harness `OPENER_ROTATION_APPETITES` / `OPENER_ROTATION_FORMS`
   + `PROMPT_STRATEGY_OPENER_WRITER_V4_APPETITE_FORM`.

2. **TRANSIT has NO grounding in the live game (`GameSession.kt:291–301`) — a NEW S37 gap.** The
   in-game `generateClue` builds an `OpenerFixture` but **never populates `getAround`** → TRANSIT's
   grounding is null → the runner **deterministically skips TRANSIT every game** (`groundingMissing`).
   **Fix:** fetch the **"Get around" section** for the anchor (the same prose `tools/build_clue_fixture.py`
   fetches host-side — but in-game via `WikivoyageClient`/`WikivoyagePrimaryFetcher`) and set it on the
   `OpenerFixture.getAround`. Without this, the game has only 3 lenses. (LINGUIST needs no extra data —
   its non-English gate is a model judgment from the place name.)

3. **#3 reserve richness — the food/iconic-building lever (CONFIRMED S37, implement here).** The clue
   reserve is currently the distilled, `EAT_DRINK_CAP=2`-capped menu minus picks → it **starves FORAGER
   on UK** (often no food → gate skips) and leaves **ARCHITECT obscure buildings** (the iconic ones got
   picked into the opener). S37 dry-ran the fix at the data level: building the reserve from the **raw
   uncapped Wikivoyage listings** (minus opener-mentioned, kind-balanced) **restores food on every UK
   anchor, surfaces iconic buildings (Cambridge colleges), even surfaces punting** (a "Do" listing —
   the mode TRANSIT structurally misses). **Implement properly, not as the host-side raw-listing hack:**
   the raw listings carry ~15-20% chain junk (Cabot Circus, John Lewis) that the **S28 distiller exists
   to curate**. So the right fix is a **pipeline change** — give the clue path a **richer, food-inclusive
   distilled reserve** (raise/relax `EAT_DRINK_CAP` for clues, or a clue-specific distill over a bigger
   candidate set), keeping the distiller's junk-curation. Measure-first ([[feedback-judge-content-not-shape]]):
   does FORAGER now fire + name distinctive UK food, and does ARCHITECT name iconic buildings, **without
   naming chains**? If chains leak, the distiller curation needs tightening. (Keep names — they're the
   clues, [[feedback-answer-leak-definition]]; no name-stripping.)

4. **Verify the menu source.** Confirm `WendApplication` injects the **S16 Wikivoyage-primary**
   `MenuFetchSource` into `GameSession` (the GameSession comment may still say "live Overpass" — stale;
   the injected source is what matters). Overpass is off the game path.

5. **Make the loop playable + read a real game.** anchor → Wikivoyage menu → appetite×form opener →
   prefetched clues (the 4-lens set, with Get-around wired) → guess → reveal → play again. The S13b
   recorder already writes one JSON per game to `externalFilesDir/game-sessions/` — use it to read a
   real session end-to-end ([[feedback-good-clue-not-no-defects]] — read the clues with the guesser
   question, not just "no errors").

## Principles / constraints (don't relitigate)

- **One model (E2B), all prompts; no output suppression** (#22). Prompt-side directives only.
- **AI-driven choices** ([[feedback-ai-driven-choices]]) — fetch + parse structure (the Get-around
  section, the listings); the model makes every semantic call. No hardcoded place→transit/food maps.
- **The clue-gate principle** ([[project-clue-gate-principle]]) — gate on data-in-hand or rock-solid
  recall; narrate-from-retrieval, not judge-from-recall. (Why TRANSIT is data-fired, not gated.)
- **Guesser-eval is explicit-only** ([[feedback-guesser-eval-explicit]]) — the real arbiter, but
  agent/billing-heavy; the cheap human good-clue read is the default. Don't run it without an explicit ask.
- **Run on Wend_E2B** (the only AVD now). Build/tests green at close.

## What this session is NOT

- Not re-opening the model gate (Phase 1 closed) or the lens set (Phase 2 closed).
- Not the iOS/PCC track (parked on the entitlement grant).
- Not Phase 4 (store-hardening — onboarding, model-download UX, crash reporting, store assets).

## Read-first

- `androidApp/.../game/GameSession.kt` — `:249` (opener config gap), `:291–301` (the OpenerFixture
  build — where `getAround` must be set), `:308` (clue runner), `:284`/`:297` (reserve plumbing).
- `androidApp/.../WendApplication.kt` — DI / menu source.
- `androidApp/.../harness/WikivoyageFetcher.kt` — `balanceListings` + `EAT_DRINK_CAP` (where #3's
  distiller-curation change lives); the section-fetch for Get-around.
- `androidApp/.../harness/Prompts.kt` — `ClueLens` (the 4 lenses + `ClueGrounding.GET_AROUND`),
  `Appetite`, `OPENER_ROTATION_*`, `GUESS_OPENER_STANCE`.
- `tools/build_clue_fixture.py` — the host-side Get-around fetch + the #3 raw-listing dry-run (reference
  for what the in-game fetch + reserve enrichment should produce).
- Principles: #2 constrained-RAG, #16 conditions-not-examples, #23 measure-first;
  [[feedback-ai-driven-choices]], [[feedback-good-clue-not-no-defects]], [[project-clue-gate-principle]],
  [[feedback-answer-leak-definition]], [[feedback-harness-driving]].
