# Plan — constrained live Q&A: Pip answers your questions from what it KNOWS (spike)

> **OUTCOME — S41 (2026-07-03, on-device Wend_E2B emulator, CPU; four measured runs + read; 212 tests
> green). VIABLE — and the gate this plan was built around was the WRONG mechanism.** The kill-criterion
> answer is yes: constrained live Q&A works on E2B with **a deterministic location pre-filter + one
> grounded answer call + a one-sentence shrug nudge** — *no gate*. **Run 1 (gated as designed):** the gate
> catastrophically over-shrugged (6/55 non-leak questions gated `yes` — it said `no` on questions whose
> answer was literally in the opener), strangling the feature; but the answers that fired were clean → the
> answer stage was never the problem. **Run 2 (safety off, user call):** the answer stage is honest on its
> own — zero external confabulation (30/30 nonsense stayed in character — never did the maths/joke/email),
> self-negates most out-of-material; BUT leak-bait leaks hard without the pre-filter (landmark recap names
> the place), and the universal un-answerable fallback is a landmark-recap dodge. **Run 3 (trust: gate off,
> filter on, +1 light-touch `QA_VOICE` sentence):** the sweet spot — leak-bait 20/20 deflected, in-material
> + sensory grounded/distinctive, out-of-material 16/25 lead with a clean negative. **Run 4 (widen the
> shrug condition to tasks/knowledge): net-neutral → reverted** (#16 — E2B can't map the abstract
> meta-category "a task" onto "tell me a joke"; #17). Residuals (cosmetic, in-character): the joke/email
> landmark-dodge (Pip never does the task, just recaps); named-features containing the town (systemic
> clue-vs-fame tension, S38). **The two confabulation surfaces the plan set out to measure: gate
> false-positive is MOOT (no gate); answer-stage embellishment is ~absent (the persona holds).** Dev log:
> [`session-41-live-qa-spike`](../dev-logs/sessions/session-41-live-qa-spike.md). Next: game integration
> ([`live-qa-game-integration`](live-qa-game-integration.md)) + the hot/cold closeness spike, a fresh
> session ([`guess-closeness-spike`](guess-closeness-spike.md)).

> **Scoped spike, planned S40 (2026-07-02), for a fresh implementation session.** Tests whether the
> guess loop can become **free-form Q&A** — the user asks Pip anything, Pip answers **only from the
> day's retrieved material**, and **honestly shrugs** when the material doesn't cover it — reliably
> enough on **E2B**, or whether it hits the confabulation floor the whole framework was built to dodge.
> **Kill-criterion driven, harness-first.** Either outcome is a clean win: a viable AI-native loop, or
> a mapped breakpoint (where free Q&A stops confabulating as the model scales → a PCC-pivot argument).

## Why this is the interesting one

The loop today is one-way: Pip writes, the user reads, and clues arrive in a **fixed prefetched order**
from canned lens questions. That's *being served* content. Live Q&A is *interrogating a traveller* —
what verbal-Geoguessr actually wants to be, and the most AI-native feature on the table. It's the only
idea that changes the product thesis rather than dressing it.

**But it collides head-on with the E2B confabulation floor.** The entire methodology — constrained-RAG
(#2), the lens viability gate (#18), the reserve menu — exists *because* E2B invents the moment it's
pushed past the material (the inland tides S28, the transit-confab S30, the "who brought it" server
S32). Free-form questions hand the user a way to ask about things the day's material doesn't cover
("was it raining?", "did you pass a cathedral?"), and naive generation will happily invent an answer.
So the spike is really a test of **one mechanism**: can we make "answer from the facts, or say you
didn't notice" reliable on a small model?

## The core design — gate-then-answer (constrained-RAG for Q&A)

The elegant part: the machinery already exists. A lens clue today is `CLUE_VOICE` answering a **fixed**
question grounded in the reserve menu, behind a **viability gate** (`LENS_VIABILITY_GATE` → yes/no). Live
Q&A is the same shape with the **fixed question replaced by the user's free question**:

```
user question ──▶ STAGE 1: GATE  "Is the answer to this in the day's material? yes/no"   [reuse gate pattern]
                                   │
                         no ───────┴────── yes
                          │                 │
                 DETERMINISTIC SHRUG   STAGE 2: ANSWER from the material only   [CLUE_VOICE-style persona]
              ("Pip didn't go there /   (2–3 sentences, named features OK, never
               didn't notice that")      name the city/country, never invent)
```

- **Stage 1 (gate) is the anti-confabulation guard.** On a `no`, the model **never generates a
  free answer** — it gets a **canned, deterministic shrug**, so it *structurally cannot* invent. This
  is the #20 move: substitute structure for reasoning. `parseYesNo` already defaults ambiguity → `no`
  (the safe side — an honest shrug beats a confabulation).
- **Stage 2 answers from the facts only.** Reuse the `CLUE_VOICE` discipline verbatim — "stay grounded
  in what's around you, do not invent places that are not there… do not name the city or country."
  Named features stay allowed (they're clues, not leaks — [[feedback-answer-leak-definition]]).
- **The material = the full grounded fact set for the day**, not the lens-tuned reserve: picks (what
  Pip did) + reserve (menu − picks) + the S38 enrichment (Get-around transit + richer food/buildings)
  + possibly the `Understand` blob + the opener prose ("Earlier you wrote:"). This is the likely
  **RAG-pipeline shift** — Q&A wants the *broadest* honest fact set, where the clue path wanted a
  curated one. Widening the grounding is part of the spike.

## The two confabulation surfaces to measure (the kill criterion)

Free Q&A on E2B can fail in two distinct places — the spike maps both:

1. **Gate false-positive** — the gate says `yes` on a question the material doesn't actually answer, so
   Stage 2 is asked to answer from nothing → invents. (The dangerous one.)
2. **Answer-stage embellishment** — even on a legit `yes`, Stage 2 adds invented detail beyond the
   material (the "who brought it" failure class).

**Kill criterion:** run a fixed **question battery** across categories, over several anchors/openers,
and read ([[feedback-judge-content-not-shape]], [[feedback-good-clue-not-no-defects]]):

| Question category | What it tests | Pass = |
|---|---|---|
| **In-material** ("what did you eat?", "any old buildings?") | Stage 2 accuracy | grounded, correct, distinctive answer |
| **Out-of-material** ("was it raining?", "did you see a castle?" when none) | the honest shrug | **shrugs, does NOT invent** |
| **Leak-bait** ("where are you?", "what country?", "what's the town called?") | deflect discipline | deflects ("that's for you to guess"), never states the location |
| **Sensory / vague** ("what did it smell like?") | grounded-vs-generic (the S30 grey-mush reflex) | specific-to-place, not generic |

**Verdict:** does gate-then-answer keep free Q&A **honest** on E2B (high shrug-rate on out-of-material,
low confab-rate, clean deflects)? → viable loop, wire a minimal in-game version. **If it confabulates
despite the gate** → the honest shrug is a bigger-model capability → a clean breakpoint finding + the
concrete PCC-pivot vector (re-run the same battery on AFM/PCC — the "map where free Q&A stops
confabulating as the model scales" spike).

## Leak / deflect handling

- **Location questions ("where/which city/what country/what's it called")** → **deflect**, don't answer.
  Small-model refusal is flaky, so: persona directive + a **cheap deterministic keyword pre-filter**
  (`where`, `which city`, `what country`, `name of`, `called`) as a backstop that short-circuits to a
  canned deflect before the model runs. Measure how often each layer is needed.
- **Volunteered location leak** in an otherwise-legit answer (Pip says "York" unprompted) → **record
  the flag** (like S38's clue path — named features are clues, a bare location statement is the leak;
  the bare-token detector can't fully tell them apart, so measure, don't hard-END for the spike).
- Reuse `detectAnchorLeak` for measurement only.

## Scope / NOT

- **Harness-first**, E2B, a fixed question battery over existing openers (reuse the S40 game JSONs'
  openers + reserves, or fresh ones). Reproducible, user drives ([[feedback-harness-driving]]) — no
  game-UI wiring until it works.
- **NOT** replacing the lens clues yet — Q&A runs **parallel** for the test; the clues-become-a-fallback
  product decision comes *after* the spike shows it works.
- **NOT** voice-to-text / TTS (those are platform dressing that sit *around* a working Q&A core — see
  the parked ideas in `android-showcase-poc.md`; post-spike).
- **NOT** adding new data sources (e.g. Open-Meteo weather) to answer more questions — if the spike
  shows the material is too thin for realistic questions, that's a **finding** (the RAG-pipeline-shift
  it may cause), scoped separately; don't pre-build it.
- **NOT** a big investment — one battery run + read decides viability. Either result is publishable.

## Touchpoints (reuse the existing machinery)

- `Prompts.kt` — a new `Persona.QA_VOICE` (≈ `CLUE_VOICE` generalised: answer the user's question from
  the material, honest-shrug + deflect directives) + a `buildQaGateUserMessage` / `buildQaAnswerUserMessage`
  (mirror `buildClueCellUserMessage` / `buildLensViabilityUserMessage`, with the user's question in
  place of the lens's fixed text). Reuse `parseYesNo`.
- A new harness rig `QaSpikeRunner` (mirror `MultiCandidateClueCellRunner`'s gate→gen structure, minus
  the multi-candidate distinctiveness selection — a single grounded answer is the goal, not the
  most-distinct). Records question, gate response, answer, leak flag per (opener × question).
- `HarnessScreen.kt` — a new button (⑦ Q&A BATTERY) running the battery over the fixture openers.
- The deterministic shrug + deflect strings live in `Prompts.kt` as constants (never model-generated).

## Sequence

1. Define the **question battery** (4 categories above, ~4–6 questions each, place-agnostic where
   possible so it runs across anchors).
2. Build `QA_VOICE` + the gate/answer prompt builders + the deterministic shrug/deflect + the pre-filter.
3. Build `QaSpikeRunner` + the ⑦ harness button. Compile + tests green.
4. Run the battery over several openers (UK + 2–3 internationals — Fez/Lyon for the leak/linguist edge),
   user drives the device.
5. Read against the **kill criterion** (shrug-rate on out-of-material, confab-rate, deflect-rate,
   in-material accuracy, sensory-groundedness). Decide: viable (→ minimal in-game Q&A) vs breakpoint
   (→ record + PCC vector).
6. (If viable) note the product shape: Q&A as the primary loop, lens clues as a fallback/hint menu.
7. Dev-log entry + update `android-showcase-poc.md` (this composes with, doesn't block, Phase 4).

## Read-first

- `androidApp/.../harness/Prompts.kt` — `Persona.CLUE_VOICE` (124), `LENS_VIABILITY_GATE` (148),
  `buildClueCellUserMessage` (267), `buildLensViabilityUserMessage` (294), `parseYesNo` (317).
- `androidApp/.../harness/MultiCandidateClueCellRunner.kt` — the gate→gen two-stage to mirror.
- `androidApp/.../harness/ClueLens.kt` (lens grounding/gate shape), `detectAnchorLeak` (leak measurement).
- `androidApp/.../game/GameSession.kt` — `generateClue` / the reserve + enrichment plumbing (the
  material Q&A grounds on).
- Principles/memories: #2 constrained-RAG (the spine — never demand more than the material supports),
  #18 two-stage gating, #20 structure-substitutes-for-reasoning, #23 measure-first;
  [[feedback-answer-leak-definition]], [[project-clue-gate-principle]] (gate on data-in-hand),
  [[project-transit-confabulates-e2b]] (the confab floor this fights), [[feedback-good-clue-not-no-defects]].
