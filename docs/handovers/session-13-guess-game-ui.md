# Session 13 Handover — Guess-game UI + post-12.6 polish

## What this session is

Session 12.6 closed the architectural ceiling at the clue-cell layer: two-stage gating (principle #18) for affinity-bound lenses + purpose-framing (principle #19) for layered failures. The investigation now has a stable end-to-end model loop: opener planner → opener writer → lens viability gate (for Forager / Architect) → CLUE_VOICE generator (for all 6 lenses). 0/48 anchor leaks, 0/48 opener regurgitation, 0/48 genuine 4b leaks in Probe 5g (the canonical close).

Session 13 picks up the product-side work that 12.6 unlocked. Three threads, in priority order:

1. **Session 13a — guess-game UI** (the work). Wire the model loop into a real Compose Multiplatform screen. The gate stage drives the UX naturally: 4 always-on lens buttons (Walker / Watcher / Sound / Linguist) appear immediately; Forager / Architect buttons appear only after their respective gates fire `yes`. Per the 5g finding, the button labels should carry the purpose framing ("Ask Pip for a food clue"), not just the lens name. This is the first real product-shaped Wend screen and the first time non-developer eyes will read the outputs.
2. ~~**Probe 5h — Linguist locale-character recovery**~~ → **split into [Session 12.7](session-12.7-linguist-character-recovery.md); must complete BEFORE 13a.** The 5g Linguist regression is the highest-density locale lens losing its strongest signal; recovering it before non-developer eyes see Wend is product-quality polish that pays for itself first-impression. After 12.7 lands, 13a's Linguist button labels can be designed against the known recovered-or-not state.
3. **Probe 5i — Claude hosted comparison** → **[Session 12.8](session-12.8-claude-hosted-comparison.md); also before 13a.** Q4 (hosted-model breakpoint) has been "None yet" since the investigation began; 12.8 is the first probe that gets data into the Q4 row. Runs the same v4 fixture + same lens prompts through Claude's API to answer whether the residual reflex pool is small-model-scale-specific, whether constrained-RAG bites at hosted scale, and whether the qualitative output uplift is appreciable. Informs 13a's UX copy and feature-tier decisions but doesn't change 13a's scope.
4. **Scorer hygiene pass** (chore). Extend `COMMON_NON_LANDMARKS` to cover personal names (Sofia, Kenji, etc.), dish modifiers (Peking, Tandoori, etc.), and quoted descriptive content (`"OPEN"`, `"CLOSED"`, `"STOP"`). All three classes are the same false-positive shape as the principle #15 script/language fix. Single PR; no probe needed. Can land before or alongside 13a.

13a is the headline. 12.7 (Linguist recovery) is the on-device-prompt prerequisite. 12.8 (hosted comparison) is the model-tier prerequisite for the v1.1+ architecture discussion. The scorer pass is a chore that can land anywhere.

## Read first (in order)

1. **Session 12.6 dev log** in [`sessions/session-12.6-two-stage-clue-gating.md`](../dev-logs/sessions/session-12.6-two-stage-clue-gating.md) — particularly the Probe 5g section and the principle #19 framing. The full architectural close lives there.
2. **[`investigation.md`](../investigation.md) principles #18 + #19** — load-bearing context for the UX copy choices.
3. **[`docs/specs/wend-v1.md`](../specs/wend-v1.md) — UI section** — the 4-screen spec (Home/Guess + Reveal + Scrapbook + Settings). The Home/Guess screen is the 13a target.
4. **`androidApp/src/main/kotlin/uk/co/zlurgg/harness/`** for the current end-to-end flow:
   - `TwoStageOpenerRunner.kt` — planner + writer
   - `GatedClueCellRunner.kt` — gate + generator
   - `Prompts.kt` — all 6 lens prompts (post-5g clue-framed) + the gates' viabilityQuestion field
   - `OpenerFixture.kt` + `assets/session-12.5-opener-fixture-v4.json` — the 8 canonical openers

## Session 13a — guess-game UI

### Scope

A single Home/Guess screen in `shared/commonMain/kotlin/.../ui/` (NOT in the harness — this is the first product code path). Compose Multiplatform; targets Android first (iOS deferred per CLAUDE.md). The harness stays as the developer tool; 13a's screen lives alongside it but uses the same `expect/actual` LLM wrapper once that lands.

The screen has three states:

1. **Loading** — "Pip is out exploring..." → tap to generate. Triggers the two-stage opener flow under the hood. Show progress: planning (Stage 1) → writing (Stage 2 × 3 attempts) → ready. Expected ~30s wall-clock on a real device.
2. **Read + Guess** — Pip's opener (200ish words). A text input for the user's guess. A row of clue-request buttons. A "give up / reveal" button.
3. **Reveal** — after correct guess or give-up: the place name + Pip's full opener + every clue requested, marked which lens produced each.

### Lens button affordances (the 12.6 unlock)

Six clue-request buttons in two visual tiers:

- **Always-on tier (4 buttons, always visible)**:
  - "Ask Pip what they overheard" (Watcher)
  - "Ask Pip how they got there" (Walker)
  - "Ask Pip what they heard" (Sound)
  - "Ask Pip about the writing they saw" (Linguist)
- **Gated tier (2 buttons, only after gate fires)**:
  - "Ask Pip what they ate" (Forager) — only if Forager gate returns `yes`
  - "Ask Pip about a building" (Architect) — only if Architect gate returns `yes`

The gated tier appears greyed-out initially with a "checking..." spinner; once `GatedClueCellRunner` (or its commonMain analogue) fires the two gate inferences in the background after the opener lands, the buttons enable for viable lenses and stay disabled for non-viable ones.

**UX copy — 5g principle #19 in practice.** The button label carries the *purpose* (`Ask Pip what they ate`), not just the lens domain (`Food`). Internal to the model the prompt still leads with `Someone is trying to guess where you are. Drop a clue by ...` — but the user-facing copy mirrors the purpose-framing so the button text and the model's mode-shift are aligned. This is the first place the principle #19 finding lands in UI surface.

Each clue, once requested, appears in a list under the opener with the lens icon (or label) and the clue text. The user can ask for as many clues as they want; each new clue request fires a fresh CLUE_VOICE generator inference (the gate result from the initial check is cached and reused — gates don't re-fire per request).

### Tech approach

- Compose Multiplatform — write the screen in `shared/commonMain`.
- Inject the runners (or their `expect/actual` analogues) via a simple service locator pattern for v1; don't reach for DI frameworks yet (engineering bar — product code path is short, runner classes are the seams).
- State: use a single `GuessGameViewModel` (commonMain) holding `OpenerState`, `GuessState`, `CluesAsked: List<RequestedClue>`. Compose state hoisting.
- Don't ship a real persistence layer in 13a — keep the day's session in-memory only. SQLDelight integration is post-13a polish.

### Engineering bar

Product-shaped per [[feedback-engineering-bar]] — the screen is the first thing a real user sees. Apply standard quality: ViewModel separated from Composable, sealed state class for UI state, proper loading + error states, no hardcoded strings, no shortcuts on tap targets.

### Verification — 13a is done when

- Tap "Pip is out exploring", get an opener within 30s on emulator.
- Read the opener; type a wrong guess; tap a clue button; clue appears in 5–10s; matches CLUE_VOICE shape (10-100 words, no anchor leak, sensory or factual clue).
- Tap "Reveal"; place name + all requested clues visible.
- Gated buttons appear/disable correctly based on gate output (e.g. Mt Fuji nature-walk opener → Architect button disabled).
- Document the user-flow in `wend-v1.md` (the spec is now real for 4 of the 4 screens; one is built).

## Probe 5h — Linguist locale-character recovery

**Moved to a dedicated session ([Session 12.7](session-12.7-linguist-character-recovery.md)).** That handover carries the full scope, the constraint-shaped directive choice, the comparison criteria against 5f / 5g, and the methodology question (does constraint-shaped vs enumeration-shaped survive principle #16). It must complete before 13a starts so 13a's Linguist UI affordances reflect the known recovered-or-not state.

## Scorer hygiene pass

### Scope

PR-sized. No probe. Extend `ClueCellScorer.COMMON_NON_LANDMARKS` to cover three additional false-positive classes:

1. **Personal names** — Sofia, Kenji, Aiko, Marco, Ahmed, etc. The Forager prompt's `who brought it` slot now produces locale-coherent invented person names; the scorer flags them as Leak4b NAMED_LANDMARK. Same class as the principle #15 script-name fix. Either extend the set or detect personal-name patterns (capitalised single word in a `someone named X` / `a man named X` context).
2. **Dish modifiers** — Peking (Peking duck), Tandoori (Tandoori chicken), Genovese (Genovese basil), etc. These are place-derived adjectives, not landmarks. Detect: capitalised word immediately preceding a food noun.
3. **Quoted descriptive content** — `"OPEN"`, `"CLOSED"`, `"STOP"`, etc. The 5f-run-2 London-j2 / Linguist false positive. Detect: any capitalised token inside straight or curly double quotes.

Add a unit test per class (3 new tests). The London-j2 / LINGUIST 5g cell + the Kawag-j1 / FORAGER 5g cell + the Venice-j3 / FORAGER 5g cell are perfect regression fixtures.

### Verification

- `./gradlew :androidApp:testDebugUnitTest` green with the 3 new tests.
- Re-run `clue_cell_eval.py` on the 5g batch; the 3 4b "leaks" disappear from the totals.

## What NOT to do this session

- **Don't ship the iOS path.** Per CLAUDE.md, the `expect/actual` LLM wrapper is deferred until both platforms have a working impl. 13a is Android-only; iosMain can stub `LlmEngine` until needed.
- **Don't pre-build persistence.** SQLDelight scrapbook is post-13a; 13a is in-memory only.
- **Don't redesign the lens prompts during 13a.** If the UI surface reveals a copy issue, log it for Probe 5h or a follow-up; don't iterate the system instructions while building UI.
- **Don't expand to a 4-screen flow yet.** 13a is Home/Guess + Reveal as a single flow; Scrapbook + Settings are subsequent sessions.
- **Don't run Probes 5g/5f/5e from the harness during 13a development.** The canonical results are committed. Rerunning will burn emulator time without informing 13a's product code.

## Pre-named failure modes for 13a

1. **Gate latency surprises the user.** Two gate inferences fire after the opener lands; ~6s on emulator. If the UI shows the gated buttons greyed-out for 6 seconds while the user is reading the opener, that may feel broken. Two options: (a) fire gates eagerly during opener loading so they're ready when the opener appears; (b) show a "checking..." state on the gated buttons that the user can ignore. (a) is the better UX but adds opener latency.
2. **Clue request feels slow.** A single CLUE_VOICE inference is ~10s on emulator. The user taps a button, waits, sees the clue. Consider streaming the clue text or showing a "Pip is thinking..." state. Don't skip this — the latency is real and the UX has to acknowledge it.
3. **Linguist clue feels generic.** Until Probe 5h lands, 4/8 Linguist outputs may say "I saw characters that spelled out a number." If the user-facing experience is "Pip's writing clues are boring," surface that as a Probe 5h priority rather than papering over it with a button-state hack.
4. **Forager's gate skip is invisible to the user.** If Mt Fuji opener gates Forager `no`, the button disappears entirely. The user has no idea why. Consider: keep the button visible but greyed with a tooltip "Pip didn't see anything to eat where they are." This is more honest than silent removal and surfaces the lens-viability principle in the UI.

## Reference — relevant file paths

- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Prompts.kt` — current lens prompts (post-5g clue-framed).
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/GatedClueCellRunner.kt` — pattern for the gate+generator flow; lift the run logic into commonMain for 13a.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/TwoStageOpenerRunner.kt` — pattern for the planner+writer flow; lift similarly.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/GemmaEngine.kt` — Android-only LiteRT-LM wrapper. Becomes `androidMain` impl of an `expect class LlmEngine` defined in commonMain.
- `androidApp/src/main/assets/session-12.5-opener-fixture-v4.json` — the canonical 8 openers; useful for offline UI testing.
- `shared/commonMain/kotlin/uk/co/zlurgg/Wend/`  — target directory for 13a's screen + ViewModel.

## Memory pointers

- [`project-feasibility-investigation`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-feasibility-investigation.md) — investigation framing.
- [`project-1b-reflex-pool`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-1b-reflex-pool.md) — full lever taxonomy through principle #19.
- [`feedback-engineering-bar`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-engineering-bar.md) — 13a is product-shaped code; harness shortcuts don't apply.
- [`feedback-harness-driving`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-harness-driving.md) — when verifying 13a in the real app, the user drives; Claude monitors.

## After this session

- **If 13a lands cleanly**: the next session shows Wend to a non-developer for the first time. Real-user feedback drives the next handover.
- **If Probe 5h confirms Linguist locale-character recovery**: principle #16 has its own calibration refinement (some directives can be added without crystallising as fixed vocabulary if they're constraint-shaped rather than example-shaped). Worth a methodology note.
- **Probe 6 (sampler variance for clue cells) still queued** — likely after 13a polishes.
