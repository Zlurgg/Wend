# Plan — opener style-lever spike (behavioural/structural devices for variety)

> **OUTCOME — S39 (2026-07-01, on-device Wend_E2B; built + two runs + joint read; 207 tests green).**
> **Kill criterion answered: the structural levers DON'T break the beat armature — they re-word it.** The
> broad sensory-gesture armature was **22/32 → 23/32 identical** across baseline / doing-led / device (the
> narrow "under my [body-part]" 20→11 drop was displacement — "under my hand" → "against your jacket").
> Base-model-deep, confirmed a 4th way (S30/S31/S35/S38) → **mode/tone variety is a bigger-model (AFM/PCC)
> job, not an E2B fix.** **This closes the E2B opener exploration.** But the spike turned productive:
> - **Lever A (opening-line/doing-led) KEPT** — a small real win (more in-media-res openings, appetite
>   intact, costless), even though it doesn't break the mode.
> - **Lever B reframed (user-led) into deliberate TENSE × PERSON control** — the model already slips tense
>   uncontrolled + defaults first-person, so control them as variety axes. Result: **person is 100%
>   controllable**; the **conceit is the arbiter** → **SECOND person dropped** (makes the reader the
>   traveller → breaks "guess where PIP went"), **THIRD kept** (charming external narration, keeps the
>   mechanic; cost is only the diary-voice conceit half), **FIRST = default**. **Tense: past 16/16,
>   present 2/16** — a regression (condition-shaping the directive dropped the load-bearing "*climb* not
>   *climbed*" example; **#16 refinement: examples crystallise applies to content vocab, not grammatical
>   form**) → restored person-neutral; present fails benignly.
> - **Locked:** keep Lever A; adopt person {first, third}; keep tense {past, present}; drop second +
>   long-flowing. Axes wired in the harness (`OpenerTense`/`OpenerPerson`), **not yet in the game**.
> - **Next session:** re-run ⑥ corrected (first/third × past/present, present fixed) to confirm, then wire
>   Lever A + tense×person into `GameSession.generateOpener` (per-game draw, crew hidden). Dev log:
>   [`session-39-opener-style-lever`](../dev-logs/sessions/session-39-opener-style-lever.md); data local:
>   `docs/test-results/session-39-style-lever/`.


> **Scoped spike, planned S38-close (2026-07-01), for a fresh implementation session.** Tests whether
> concrete **behavioural/structural** prompt levers add genuine variation to the opener *read* — or
> whether they hit the same base-model **beat-armature floor** the rotation forms did (S28: forms vary
> *packaging, not mode*). **Kill-criterion driven, cheap, prompt-only on E2B.** This is a *spike, not an
> investment* — either outcome (a real lever, or "the armature is deeper than thought") is a clean win.

## The frame (settled — don't relitigate)

The investigation has already mapped most of this ground; the spike lives in the one genuinely-untested gap.

- **Tone/register directives (warm/wry/terse) are OUT of scope.** Measured to **collapse at E2B**
  (Session 2/4 voice-only: a shared register is a gravity well → one warm-diarist voice). Asking a small
  model to *hold a register* is flaky by nature — this is a **bigger-model (AFM/PCC) lever**, not an E2B
  one. [[project-persona-voice-only]].
- **The stock-beat armature is the target, and it's base-model-deep.** The "[texture] under my
  [body-part]" gesture + the sit/stand-and-watch(-at-water) closer survive appetite, form, place, **and
  E4B** (S30/S31/S35/S38). It's the model's data, not a prompt knob — so any style lever must be judged
  against a sobering fact: **it may vary the surface while the beats stay.** [[project-forms-packaging-not-mode]].
- **The forms already proved "packaging not mode" (S28).** A style axis risks being the same class of
  lever. The spike's whole job is to find out if a *more fundamental* device (how a sentence/scene is
  built, where it opens) disrupts the *mode* where paragraph-shape didn't.
- **The litmus (#12/#4, the S29 Watcher→Talker recut):** a lever bites IFF it forces a concrete
  **non-default behaviour**, not a **mood to hold**. Every device below is on the behaviour side of that
  line. "Open on an object" / "present tense" = behaviour (obeys); "be wry" = mood (collapses).
- **E2B confabulates when pushed past the material** (the S28 inland-tide tides, the S30 transit-confab —
  [[project-transit-confabulates-e2b]]). Steer by *foregrounding + restructuring the real material*,
  never by demanding invented incident/stakes.

## Phase 1 — the prompt levers (build + A/B, prompt-only)

Two concrete behavioural/structural sub-levers, composed **with** the existing appetite×form rotation
(not replacing it), injected in the writer stage.

### Lever A — opening-line disruption + DOING-LED (top bet)

Directly targets the tour-log *mode* — the single strongest structural reflex. Nearly every opener
opens "Walked to X" and defaults to passive observation verbs (looked-at / watched / stood-near).

- **Open on a non-movement beat:** forbid opening on travel/arrival ("I walked…", "I headed to…");
  open instead on a concrete **object, person, sound, or action** already in the material.
- **DOING-LED:** lead each beat with an **action verb** (do/handle/climb/haggle/taste), suppress the
  looked-at/watched/stood default ([[feedback-postcard-action-first]], #10). NOT invented incident —
  active *framing of the real menu material*.
- This was scoped in S28 (the proposed "DOING-LED / THE WAY / ONE-BIG-THING" experiential forms) and
  never built — the work went to appetite×form instead. Most likely of the two to move the read.

### Lever B — grammatical-device axis (rotation)

A new rotation axis of concrete **grammatical** constraints, one per game, coprime-sized with
appetite×form so the triples decorrelate. Candidates (concrete rules the model can obey — cf. S22's
bulletproof "shape" forms):

- **present-tense-immediate** ("I climb the steps…" — disrupts the retrospective-tour frame),
- **second person** ("You climb the steps…"),
- **short-declarative** vs **one-long-unspooling-sentence** (sentence-rhythm),
- **fragments**.

Plausibly obeys (concrete) and *might* disrupt the retrospective-tour frame more than paragraph-shape
did. Unknown — that's the test.

### Where it goes (touchpoints)

- `Prompts.kt` — `GUESS_OPENER_STANCE` (Lever A directives), a new `OPENER_ROTATION_DEVICES` list +
  `OPENER_DEVICE_SHAPES` map (Lever B), injected via `buildOpenerWriteUserMessage(..., device)`.
- `TwoStageOpenerRunner` — a new `openerDevices: List<…>?` axis parallel to `openerForms` /
  `openerAppetites` (same `cellIdx % size` rotation).
- **Harness first, not the game.** Extend the ② APPETITE×FORM runner with the style axis so we can A/B
  it against the S38 baseline *before* any game wiring. User drives ([[feedback-harness-driving]]).

## Measurement + the KILL CRITERION (the crux)

Run the style arm vs the **S38 appetite×form baseline**, 8 UK anchors + 2–3 internationals (Lyon/Fez —
where the armature was reconfirmed), read the openers ([[feedback-judge-content-not-shape]]).

**The explicit question is NOT overlap — it's: did the device break the BEAT SEQUENCE, or just re-word
the same beats?**

- **Breaks the mode** (opens differently, different beat order, active not observational) → **real
  lever** → keep + wire the winner into the game (`GameSession.generateOpener`, a device per game).
- **Re-words the same beats** (present-tense the same walk→handle→sit-and-watch tour-log) → **confirmed
  "packaging not mode" again** → the armature is deeper than thought → a **clean breakpoint-map finding**
  that points harder at the bigger model (AFM/PCC). **Kill the lever.**

Secondary signals: per-anchor opener overlap (watch the S29 length confound); **does the device dilute
the appetite** (the load-bearing content lever — must not); any confabulation (E2B pushed past material).

## Phase 2 — multi-candidate distinctiveness selection (CONDITIONAL)

A **framework/selection lever**, not a prompt lever — the proven clue-cell machinery
(`MultiCandidateClueCellRunner` + `DistinctivenessScorer`, S13.2) applied to openers: generate **N**
opener candidates, score each for how *different* it is (word-overlap vs a rolling recent-opener history,
or penalise stock-beat markers), **pick the most distinct**.

- **Why it's appealing:** sidesteps the collapse problem — you don't ask the model to *hold* anything,
  you let sampling variance produce a spread and *select* the outlier.
- **Why it's CONDITIONAL:** selection can only pick from variance that exists, and **S14a found three
  seeds gave bit-identical armature** — so against the deep beat-sequence it has little to bite on (it
  varies *words/picks*, not *mode*). It's a **multiplier on Phase 1's prompt levers, not a standalone
  fix**. Cost: **N× opener latency** (planner + writer per candidate, ~14–38s each) — real in a live game.
- **Only run Phase 2 if Phase 1 produced structural spread worth selecting among.** Then: select the
  freshest-vs-recent opener to maximise game-to-game variety. If Phase 1 killed (armature-deep), Phase 2
  is moot (nothing to select).

## Scope / NOT

- Prompt-only, E2B, **harness-measured before any game wiring**. Kill-criterion driven.
- **NOT tone/register** (bigger-model lever — the honest path to real tone variation is the parked iOS
  AFM/PCC gate, not more E2B prompt-tuning).
- **NOT** the model fork, pilot training, or the deferred district-slice/frequency-weighting levers.
- **NOT** a big investment — one A/B + read decides it. Either result is publishable breakpoint evidence.

## Sequence

1. Build Lever A + Lever B in the harness (extend the ② runner with the device axis). Compile + tests green.
2. A/B vs the S38 baseline, 8 UK + 2–3 internationals; user drives the device.
3. Read against the **kill criterion** (broke the mode vs re-worded the beats?) + secondary signals.
4. Wire the winner(s) into `GameSession` (device-per-game) **if any lever broke the mode**; else record
   the "armature is deeper" finding (breakpoint-map + an AFM comparison vector).
5. (Conditional) Phase 2 distinctiveness-selection only if Phase 1 produced spread.
6. Dev-log entry + update `android-showcase-poc.md` (this composes with, doesn't block, Phase 4 polish).

## Read-first

- `androidApp/.../harness/Prompts.kt` (`GUESS_OPENER_STANCE`, `OPENER_FORM_SHAPES`,
  `OPENER_ROTATION_FORMS`/`_APPETITES`, `buildOpenerWriteUserMessage`, `Appetite`).
- `androidApp/.../harness/TwoStageOpenerRunner.kt` (the `openerForms`/`openerAppetites` axes — mirror for
  `openerDevices`).
- `androidApp/.../harness/MultiCandidateClueCellRunner.kt` + `DistinctivenessScorer` (Phase 2 machinery).
- Dev log: S28 (forms = packaging not mode), S29 (appetite×form), S30/S31 (gesture-armature floor), S38
  (armature reconfirmed on internationals).
- Principles/memories: #12/#4 (bites iff non-default behaviour), #23 (measure-first, no N=1 commits),
  [[project-forms-packaging-not-mode]], [[project-persona-voice-only]], [[feedback-postcard-action-first]],
  [[feedback-judge-content-not-shape]], [[project-transit-confabulates-e2b]].
