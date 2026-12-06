# Session 13 Handover — Probe 5e verification, then resume Session 13 refactor path

## What this session is

Session 12.5 continuation closed with two prompt iterations coded but not measured: Sound's anti-"I saw" guards and the opener writer's light-touch rewrite (heavy "do not invent" closing dropped). These are committed in `Prompts.kt` and covered by tests, but the harness on disk hasn't re-run against them. **Session 13's first ~30 min** is a verification run (Probe 5e) to land that data; the rest of Session 13 then picks up the original Session 13 plan ([`session-13-harness-refactor.md`](session-13-harness-refactor.md)) — harness refactor → guess game UI → Probe 6 (sampler variance for clue cells).

If Probe 5e lands cleanly (Sound to ≥6/8 sound-described; no new fabrication failure modes from the opener writer), this is a wrap on Session 12.5's prompt iteration arc. If it surfaces new failure modes, Session 13's first task is the next prompt tweak before the refactor.

## Read first (in order)

1. **The Session 12.5 continuation dev log entry** in [`sessions/session-12-probe-5-clue-cells.md`](../dev-logs/sessions/session-12-probe-5-clue-cells.md#session-125-continuation--two-stage-opener--reserve-menu--6-lens-clue-cells) — the architectural pivot from single-stage to two-stage, the user audit of Architect's example list, the methodology principles #16 and #17.
2. **[Probe 5d narrative](../test-results/session-12.5-batch-probe-5d-clue-cells-v4-20260611-1625-narrative.md)** — read 2-3 openers end-to-end; the "feel" of the current state. Pay attention to: (a) Sound cells defaulting to "I saw..." in 4/8 cells (the failure mode Session 13's first run targets), (b) Architect's locale-fit per anchor (the principle #16 demonstration), (c) London-j4's Trafalgar Square / National Gallery expansion (the principle #17 grounding).
3. **[`investigation.md`](../investigation.md) methodology principles #16 + #17 + Probe 5e row** — these are the load-bearing prior-session context.
4. **[Session 13 original handover](session-13-harness-refactor.md)** — the post-5e plan. Probe 5e is a tail to Session 12.5; everything from "harness refactor" forward stays as Session 13 originally planned.

## What's already coded for Session 13 to run

All four changes coded with tests, build green, but not yet installed + measured:

- `ClueLens.SOUND` rewritten — leads with "Pip heard", carries "not what Pip saw", "answer only about the sound". (Previous Probe 5d Sound prompt was `"Pip remembers one sound from today. Describe it in two or three sentences — what made the sound, where Pip heard it, how it carried through the place. Use specific words for the sound. Do not name the city or country."`)
- `buildOpenerWriteUserMessage` light touch — heavy "Stay with the places above — do not invent new places that are not here" closing dropped. The remaining directive is: transition naturally between places + use specifics that fit each place + Pip travels the way the place suggests. Trust the model's locale prior; observe.

PromptsTest has both changes as regression markers (Sound's "pip heard" / "not what pip saw" / "answer only about the sound"; writer's `"do not invent" !in out`). Tests are green as of session-end.

## Items in order

### Item 0 — Pre-flight (~10 min)

- Branch `prototype-llm`. Pull latest. Working tree clean modulo whatever you commit at session start.
- Test suite: `./gradlew :androidApp:testDebugUnitTest` — should be ~175 tests / 11 suites green. (The number has grown across 12.5 continuation; exact count in the dev log.)
- Emulator with `gemma-4-E2B-it.litertlm` at `/data/local/tmp/llm/`.
- `~/Library/Android/sdk/platform-tools/adb devices` shows the emulator.
- Probe 5d JSON + narrative present at `docs/test-results/session-12.5-batch-probe-5d-clue-cells-v4-20260611-1625*` — those are the baselines Probe 5e compares against.

### Item 1 — Decide: re-regenerate openers, or run 5e against existing v3 fixture? (~5 min)

Two paths:

**Path A — fixture-replay Probe 5e against the existing v3 fixture.** Sound-only A/B. Tests just the Sound rewrite. Faster (~5 min, 48-cell clue batch). Doesn't test the opener writer light touch.

**Path B — regenerate openers first under the light-touch writer, build v4 fixture, run Probe 5e.** Tests both changes. Slower (~15 min: 64-cell two-stage regen + 48-cell clue batch).

**Recommended: Path B.** The writer change is small enough that both deserve one run together. Total wall-clock is well under one session of work and produces the cleanest documented end state for the principles surfaced in Session 12.5.

If you take Path A, skip Item 2.

### Item 2 — Regenerate openers under the light-touch writer (~7 min wall-clock)

Tap the existing "Regenerate Openers (16 cells, two-stage)" button. The button is wired to `PROMPT_STRATEGY_OPENER_WRITER_V2` already (Session 12.5 continuation fixed the label).

Pull the resulting JSON. The strategy label should read `gemma4-e2b-temp08-opener-writer-v2` and the prompt content should be the light-touch version (no "do not invent" closing). Spot-check 2-3 openers to confirm: (a) places fixed to picks, (b) movement narrated naturally, (c) any geographical context expansion (Trafalgar Square / National Gallery type) reads as locale-anchored rather than pure invention.

Build the v4 fixture: `python3 tools/build_v2_opener_fixture.py docs/test-results/<new-batch>.json androidApp/src/main/assets/session-11-opener-fixture.json > /tmp/v4.json`. Copy to `androidApp/src/main/assets/session-12.5-opener-fixture-v4.json` and `docs/test-results/session-12.5-opener-fixture-v4.json`.

Wire the Probe 5e runner: add a `probe5eClueCellRunner` in `HarnessActivity.kt` that loads `session-12.5-opener-fixture-v4.json` (same falls-back-to-v3 pattern as the existing 5d wiring). Add a "Run Probe 5e (48 ...)" button to `HarnessScreen.kt`. New strategy constant `PROMPT_STRATEGY_CLUE_CELLS_V5 = "gemma4-e2b-temp08-clue-cells-v5"`. Use `seedOffset = 144` so deterministic seeds don't collide with Probe 5 (0..23), 5b (24..63), 5c (48..95), 5d (96..143).

Build + install. Tap.

### Item 3 — Run Probe 5e (~5 min wall-clock)

48 cells (8 openers × 6 lenses). Same shape as Probe 5d. Pull the JSON.

### Item 4 — Read + analyse (~30 min)

Headline questions:
1. **Sound: did the anti-saw guards bite?** Probe 5d had 4/8 cells listing visuals. Read Probe 5e's 8 Sound cells. Target: ≥6/8 actually describe a sound. If still <6/8, the directive isn't strong enough — consider moving the lens prompt structurally first (currently the lens is last in the user message; the "Around you:" section appears before it and dominates the model's attention).
2. **Opener writer light touch: any new fabrication?** Probe 5d's London-j4 expanded George III → Trafalgar Square correctly. Spot-check Probe 5e's openers for: (a) good geographical expansion (matches real-world neighbourhoods), (b) bad pure fabrication (named venue NOT in menu AND NOT a real geographical neighbour). If only (a), light touch is confirmed and the principle #17 finding stands; if (b) appears, soft constraint needed.
3. **Architect locale-fit holds?** Should remain 0/8 stucco / per-anchor regional materials (slate for London etc.) as in Probe 5d.
4. **Forager / Walker / Watcher / Linguist hold?** Should match Probe 5d's 100% / 100% / 88% / 100% novel rates.

Generate the narrative: `python3 tools/clue_cell_narrative.py docs/test-results/<probe-5e>.json docs/test-results/session-12.5-opener-fixture-v4.json > docs/test-results/<probe-5e>-narrative.md`.

Run the baseline diff vs Probe 5d: `python3 tools/clue_cell_eval.py docs/test-results/<probe-5e>.json --baseline docs/test-results/session-12.5-batch-probe-5d-clue-cells-v4-20260611-1625.json`.

### Item 5 — Decision branch (~15 min)

Three possible outcomes:

**A. Both changes work cleanly.** Sound ≥6/8 sound-described, no new pure fabrication. Probe 5e is the final 12.5 result. Document it in `docs/test-results/session-12-batch-probe-5-clue-cells-results.md` (append a Probe 5e section). Move to Item 7.

**B. Sound under-bit.** <6/8 sound-described. Try the structural fix: in `buildClueCellUserMessage`, when the lens is `SOUND`, move the lens prompt BEFORE the "Around you:" section (or drop the "Around you:" section entirely for Sound — it doesn't pick from a menu). Code change in `Prompts.kt` + `ClueCellRunner.kt`; test added; re-run. ~30 min extra.

**C. Opener writer leaked pure fabrication.** Some cell named a venue NOT in the menu AND NOT a real geographical neighbour. Tighten the writer prompt to a softer constraint: e.g. "Stay grounded in the places above; you can mention nearby streets, squares, or neighbourhoods that fit them naturally." Re-run regen + 5e. ~20 min extra.

Don't iterate further than one round in this session — Session 13's main task (harness refactor) is the next priority.

### Item 6 — (only if needed) Iterate per Item 5 decision

Per Item 5. Keep within ~45 min total iteration budget for the prompt arc. If still not landing, document the failure mode and defer the fix to a dedicated Session 13.5.

### Item 7 — Hand off to Session 13's original plan

Once Probe 5e lands cleanly (or once iteration budget is exhausted with the failure mode documented), pick up [`session-13-harness-refactor.md`](session-13-harness-refactor.md) as originally written. The refactor work doesn't depend on 5e's outcome; the harness has plenty of test code already (`HarnessActivity` is north of 200 lines wiring up runners). The refactor consolidates the runners + buttons into a more maintainable shape before adding the guess game UI on top.

### Item 8 — Update CLAUDE.md `Next session brief` pointer

Once Session 13 starts work on the refactor proper (post-5e), update `CLAUDE.md`'s `Next session brief` to point at `docs/handovers/session-13-harness-refactor.md` instead of this handover.

## Verification — session is "done" when

- Probe 5e ran (or its no-op skip is documented).
- A Probe 5e section appears in `session-12-batch-probe-5-clue-cells-results.md` with verdict on Sound + writer changes.
- Either the prompt arc is wrapped, or one further iteration has been run and its outcome documented.
- Test suite green.
- Session 13's refactor work is started (any non-trivial progress) OR the wrap is acknowledged and the refactor scheduled for the next session.

## What NOT to do this session

- **Don't keep prompt-iterating past Item 6 budget.** The architectural floor is in place; the iterations are diminishing-returns refinements. The Session 13 refactor is the higher-leverage work for the investigation as a whole.
- **Don't add new lenses.** 6 is the current set; Probe 6 (sampler variance) is the next probe and uses the existing 6 lenses. New lens additions go in a separate session.
- **Don't touch Probe 5/5b/5c/5d runners.** Pinned for historical reproducibility. Probe 5e gets its own runner; preserves the chain.
- **Don't reintroduce Probe 4's "Stay with the places above — do not invent" without evidence that Probe 5e proved it's needed.** Principle #17 (architectural-change-dissolves-class-of-failure) only stays validated if we don't superstitiously re-add the constraint without data.
- **Don't merge the harness refactor work into the 5e prompt iteration.** Two separate concerns. 5e is documentation/closure; refactor is the next milestone.

## Pre-named failure modes

So Item 4's read is clean:

1. **Sound's "I saw" reflex persists.** Most likely. The directives are explicit but small-model attention is unreliable. Fallback: move the lens prompt structurally first in the user message (drop "Around you:" for Sound entirely). The model can't list a menu it doesn't see.
2. **Opener writer's drop of "do not invent" produces a fabricated venue.** Less likely (the structural pre-trim is the real constraint), but possible. Fallback: soft constraint per Item 5C.
3. **Some other lens regresses unexpectedly.** Watch for Watcher dropping from 7/8 → <7/8, or Architect re-defaulting to stucco. Unlikely but worth checking.
4. **Picker length-band rejection.** With light-touch openers possibly running a touch longer (transition narration can add 20-30 words), some picks might land out of the 130-320 band. Per Probe 5d the writer landed 171-220 words; even +30 stays in band. Should be fine but log if many cells flag out-of-band.

## Reference — relevant file paths

- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Prompts.kt` — `ClueLens.SOUND`, `buildOpenerWriteUserMessage`, `buildOpenerPlanUserMessage`, `parsePlannerPicks`, all strategy constants.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/TwoStageOpenerRunner.kt` — two-stage orchestrator.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/ClueCellRunner.kt` — switches to `opener.reserveMenu` when `pickedItems` non-empty.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/OpenerFixture.kt` — `pickedItems` field + `reserveMenu` derived property.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/HarnessActivity.kt` + `HarnessScreen.kt` — runner construction + button wiring. The pattern for adding Probe 5e mirrors Probe 5d's wiring exactly.
- `androidApp/src/main/assets/session-11-opener-fixture.json` — v1 fixture.
- `androidApp/src/main/assets/session-11-probe-4-menu-fixture.json` — Probe 4 menus for fixture-replay regen.
- `androidApp/src/main/assets/session-12.5-opener-fixture-v2.json` + `-v3.json` — v2 and v3 fixtures (Probe 5c + 5d).
- `tools/build_v2_opener_fixture.py` — builds the next-version opener fixture from a TwoStageOpenerBatchResult.
- `tools/clue_cell_eval.py` — analysis script with `--baseline` arg.
- `tools/clue_cell_narrative.py` — per-opener narrative dump.
- `docs/test-results/session-12.5-batch-probe-5d-clue-cells-v4-20260611-1625.json` + narrative — Probe 5d batch (the baseline).

## Memory pointers

- [`project-feasibility-investigation`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-feasibility-investigation.md) — investigation framing.
- [`project-persona-voice-only`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-persona-voice-only.md) — dual-role personas; Session 12.5 continuation results live here.
- [`project-1b-reflex-pool`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-1b-reflex-pool.md) — three reflex types. Session 12.5 continuation's principles #16 (example lists crystallise) and #17 (rule-additions become over-fitting) are next to add when memory is updated.
- [`feedback-engineering-bar`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-engineering-bar.md) — product vs throwaway tiers.

## After this session

- If Probe 5e lands cleanly, the 12.5 prompt arc is wrapped. Session 13 proceeds to the refactor + guess game UI per the original handover.
- If 5e iteration absorbed Session 13, defer the refactor to Session 13.5. The investigation's macro state is unchanged — Q1 / Q3 are at "high confidence at E2B with the two-stage architecture + lens iteration"; Q2 cost-per-iteration is dropping; the residual question is downstream UI work, not more prompt iteration.
