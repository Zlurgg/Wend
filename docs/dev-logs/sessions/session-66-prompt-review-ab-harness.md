# Session 66 — place-matched A/B harness + prompt-review tuning loop (baseline → pass-1 → pass-2)

**One line:** built a place-matched A/B harness (capture 10 random real-Wikivoyage places once, replay the
SAME 10 through the real opener+clue pipeline under each prompt version), dropped `TOWN_REVEAL`,
de-brittled the prompt tests, and ran **two tuning passes** — the prompt review is mid-flight, **pass-3 is
the pick-up** (structural length cap). 278 tests green. Prompts committed at the **pass-2** state.

## What got built (harness — reusable, the real yield)
The prompt review needed a clean gradient, not two random samples. So:
- **`GameSession.captureAnchors(n)`** — picks `n` random real-Wikivoyage places via the live picker and
  persists them to `ab-anchors.json` (with each anchor's `resolvedTitle`, so a replay re-fetches the EXACT
  validated article). `Anchor` is now `@Serializable`; `SessionRecorder.outputDir` exposed.
- **`GameSession.replayCapturedBatch()`** — reruns those same places through `generateItinerary` +
  `generateAllClues` (the real game pipeline — opener + all clues — i.e. the game flow **minus the guess**;
  the game prefetches clues regardless) → the same `GameSessionRecord` JSON the playtests read. Reuses
  `runBatch(count, fixed=…)` (new optional deterministic fixed-anchor param).
- **Two DevDialog buttons** (hidden long-press → Dev tools): *"Capture N random anchors (A/B)"* and
  *"Replay A/B batch (captured)"*. The old random baseline button + sense-lens stay.
- **NB — the right screen is `WendActivity` (the game), not the legacy `HarnessActivity`.** The old harness
  runs the DEPRECATED two-stage opener + fixture clues (S29–S31), so it A/Bs the wrong prompts. The A/B
  lives in the game's dev dialog because that's where the live `GameSession` pipeline is. (3 launcher icons
  — game / harness / 20Q — make it easy to land on the wrong one; pruning the dead two is a tidy-up.)

**Workflow (reproducible):** Capture once → `adb pull` `ab-anchors.json` (backup, committed to
`docs/dev-logs/sessions/s66-ab-artifacts/`) → Replay (baseline) → pull records → change prompts, rebuild
(`install -r` keeps the file) → Replay again → pull → compare. Clear `game-*.json` off the device after
each pull ([[feedback-clear-device-records-after-pull]]).

## Method (the frame the user set)
Prompt tuning as a **training cycle** ([[feedback-prompt-tuning-beat-baseline]]): each pass is a hypothesis,
the place-matched batch + **human read** is the loss signal ([[feedback-good-clue-not-no-defects]]), keep
what lowers it. **Go hard** with legible/attributable changes; aim to **BEAT** the current output, not
preserve it; re-add only what the read proves load-bearing. Angle for pass-1 = simplify to the simplest
directive form ([[feedback-prompts-instruct-not-explain]]) and let the read expose what was cut too deep.

## The 10 places (fixed A/B set — random real-Wikivoyage, in `ab-anchors.json`)
Igls (AT) · Washington DC/Brookland-Petworth-Takoma (US) · Mecca (SA, Arabic) · Montserrat (small) ·
Soltau (DE) · Andorra la Vella (small) · Berkeley (US) · Tokyo/Roppongi (JP) · Rome/Vatican (IT) ·
New Orleans/Algiers (US). Good spread: 2 non-Latin scripts, 3 US-giant districts, 2 small countries.
(Also a live confirmation of the **~30% USA skew** — 3/10.)

## Findings

### Pass-1 (simplify hard) — `compare-baseline-vs-pass1.md`
- **Clues, mixed → the user was right, I over-called it.** LINGUIST clearly WON (greeting-default →
  real signage: Guten Tag → "Öffnungszeiten", السلام → "ماء الشرب / Drinking Water"). But **FORAGER
  regressed to the national STEREOTYPE** (Kaiserschmarrn → Sachertorte, Heidschnucke → schnitzel) and
  **ARCHITECT drifted VAGUE/verdict** (lost "built 1845", "undulating wave" → "how old it looks").
- **Opener** read stronger (more active/first-person, more named stops) BUT three regressions: verdict
  words returned ("a good meal", "amazing"), stop-count blew up (Tokyo 9, a list-march), and a new
  **multi-day bleed** ("the next day") in 2 places.
- **Root cause (one lever):** everywhere it got worse I'd cut the *"narrate the SPECIFIC thing from the
  listing/description, not a verdict or a stereotype"* grounding. That grounding was load-bearing.

### Pass-2 (restore grounding + linking) — `compare-pass1-vs-pass2.md`
- **Verdict-suppression: recovered** (re-added the short banned-verdict list — it WAS load-bearing).
- **FORAGER grounding: recovered** — distinctive local dish + named eatery back (Kaiserschmarrn at
  Patscher Alm; Jebben at Al Qasr; po'boy at Dry Dock; escudella at Bar Els Manyos). Weak: Tokyo still
  "fantastic sushi"; Rome skips (no_food).
- **ARCHITECT grounding: recovered** — specific facts back ("consecrated 1286, rebuilt late Gothic";
  "Al-Sakkaf Palace, built 1927"; "undulating wave"; "Passetto di Borgo… fortified corridor"). Regressions:
  Soltau "climbing volcano" (garble), NOLA skipped (lost 1845 — base-capacity noise).
- **Linking (the new bet): PARTIAL WIN, cleanly grounded.** Real multi-stop paragraphs appeared on
  adjacent-landmark places (Tokyo "…Roppongi Hills. **From there, I walked across to** the Roppongi
  Crossing"; Rome "…Ponte Sant'Angelo… **I kept moving towards** Castel Sant'Angelo"). **No confabulated
  transport** — the anti-confab guardrail ("never invent how you travelled between them") held. Inconsistent
  (many stops still one-per-paragraph) and it didn't shorten the openers.
- **One-day rail: FAILED, got WORSE** — "the next day/night" now in 4 places (was 2). Openers still long
  (6–9 stops; "four to six in total" not holding).
- **Diagnosis (the pass-3 lever):** length + multi-day are the SAME problem and it's **structural, not
  prompt** — the model is handed 6 capped stops + eateries + get-around + climate, uses them all, and when
  it has 7–9 things to place it **spills into "the next day"** to fit them. More prompt words don't hold
  against too much input — the S47 lesson (cap the input, don't rely on the prompt to self-limit).

## Also this session
- **Dropped `TOWN_REVEAL`** (clean deletion — persona + `PERSONA_VOICES`, `voiceTownReveal`,
  `buildTownRevealUserMessage`, the `commitGuess` trigger). The freed post-win lens clues supersede it
  ([[e2b-voice-not-referee]] — it asked E2B to JUDGE the most-locating place, which it can't).
- **De-brittled the prompt tests** ([[feedback-dont-unit-test-prompt-prose]]) — the prompt review broke 13
  hardcoded-wording assertions; converted them to structure/logic/negative-invariant form (never assert a
  prompt CONTAINS a good phrase; DO guard shape-words/example-vocab/leak-rails-lifted, message assembly,
  parsing, enum invariants). The tests caught **two real bugs**: the shape-word "list" slipping into
  FORAGER/ARCHITECT, and `CLUE_VOICE` accidentally re-adding the S65-lifted leak rail.

## State at close
Compiles, **278 tests green**. Prompts at **pass-2**. `ab-anchors.json` committed (the fixed A/B set).
**Pass-3 (structural length cap) is the pick-up** — see the handover. **NOT done: the interactive
restructure playtest** (S66 brief #3 — opener-alone reaches country, freed post-win clues narrow the town,
giant "right country wrong state" reads right) — the whole session went to the prompt A/B, which is the
batch path (opener+clues), never an interactive game. That playtest is still owed.
