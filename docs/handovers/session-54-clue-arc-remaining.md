# Session 54 handover — resume the clue arc (with the full context loaded)

> **Cold-pickup for a fresh session** ([[feedback-session-separation]]). Continues the bench clue-tuning
> arc ([`clue-bench-tuning`](../plans/clue-bench-tuning.md)). **This handover exists because the S53
> stretch was worked partly WITHOUT the opener's variety context loaded** — the `d946dbd` "context diet"
> un-`@`'d ~40 docs, so active-work context stopped auto-loading (that's the fluency drop we chased down
> this session). The fix is wired; **this handover's #1 job is to make sure you actually START with
> everything loaded.** Two-track unchanged: bench game path + clue runners only; harness untouched; one
> model (E2B).

## 0. LOAD FIRST — verify these are in context before you touch a clue

The whole reason this handover is heavy on loading: the last stretch of clue work was done without the
opener variety engine in context. **Before starting, confirm each of these is actually loaded — if any is
missing, STOP and read it.**

- **Auto-loaded via `@`-import in CLAUDE.md** (confirm they're present in your context):
  - this handover
  - [`clue-bench-tuning`](../plans/clue-bench-tuning.md) — the arc plan; now carries the **"Opener variety
    toolkit"** section + the **length-tracks-material lever draft** (both added S53).
  - [`pip-personas-and-forms`](../plans/pip-personas-and-forms.md) — the opener's appetite×form variety design.
- **The read with findings (read it — the arbiter is the human good-clue read):**
  `docs/test-results/session-53-clue-arc/READ-ungate.md` — first-pass verdicts (Claude's; human-confirm) +
  the 6-finding synthesis. Gitignored/local.
- **On-demand (load when working monotony/length — listed in the plan's Read-first):** S28
  (length-tracks-material, lever E), S49 (sense-lens register knob), S29/S39 (appetite×form / tense-person),
  S31 (the structural-armature **E2B floor**).
- **Memories:** [[project-1b-reflex-pool]], [[project-forms-packaging-not-mode]], [[project-clue-gate-principle]],
  [[feedback-good-clue-not-no-defects]], [[feedback-ai-driven-choices]], [[feedback-answer-leak-definition]].
- **Convention to maintain:** CLAUDE.md `@`-imports the *current arc's* docs; when this arc closes, un-`@`
  them and `@` the next arc's (keeps the diet without starving live work — see CLAUDE.md's convention note).

## 1. Working-tree state (COMMITTED — S54 landed it)

> **RESOLVED (S54):** the reviewed S53 checkpoint is **already committed** — code as `bd37271`
> (`feat(clue): ungate ARCHITECT + loosen the 4-lens recipe (S53)`), docs as `67fde1b`
> (`docs: repair the context diet + wire the opener variety toolkit into the clue arc (S53)`).
> Working tree is clean. The "decide whether to commit first" step below is done — start straight
> on the levers (§4). The inventory is kept for the record.

- **S53 code — ungate + loosening** (`harness/Prompts.kt`, `harness/MultiCandidateClueCellRunner.kt`,
  `harness/PromptsTest.kt`):
  - **ARCHITECT ungated** — data-fired on the `buildings` channel (`architectHasNoBuilding` skip when
    empty), applying the S37 TRANSIT precedent ([[project-clue-gate-principle]]). Confirmed working: all
    ARCHITECT cells FIRED in the S53 batch, zero false-skips.
  - **All 4 lenses loosened** — dropped the step-by-step recipe + the fixed "two or three sentences" count
    (they had crystallised the one-skeleton-per-lens template); **kept every rail** (listed-only,
    never-invent, no-leak, grounding, honest-out).
  - **REVIEWED THIS SESSION → KEEP.** Rails intact, `PromptsTest` green (79 tests, 0 failures), no
    regression. The loosening didn't *cause* the confabs (those are the pre-existing steer×recall issue).
- **Docs — the context-diet fix + toolkit wiring:** `CLAUDE.md` (`@`-imports + the convention),
  `clue-bench-tuning.md` (toolkit section + length lever), this handover, and `READ-ungate.md` (verdicts
  filled in).

## 2. What S53 established (the record — full detail in the dev-log entry)

- **Diagnosed the fluency drop:** commit `d946dbd` ("context diet") stripped `@`-import markers from 44
  docs → active-work context stopped auto-loading. Re-`@`-imported the active-arc docs + wrote the
  un-`@`-at-close convention.
- **Reviewed S52/S53 — NOT rolled back.** The premise "they went wrong for lack of context" didn't hold:
  they read the plain-path handover and stayed on-plan; rails intact. Fix forward, don't discard.
- **First-pass read of the ungate batch** → 6 findings (below).
- **Found the real gap:** the clue arc had loaded the opener's *country-steering* (S46) + *armature floor*
  (S31) but NOT its **variety engine** (S28–S49) → wired it into the plan + drafted the length lever.

## 3. The findings (from `READ-ungate.md` — prioritized; human-confirm the verdicts)

1. **ARCHITECT confabulates a famous UNLISTED building (4/10: Capitol Records, Bell Tower, Yamagata Castle,
   Sto Domingo).** The `listed-only` rail is present but the country/region **steer overpowers it** (S31
   knowledge-density bleed). Fix = steer×name-first reconciliation (harden name-from-list — the plan's
   `leaksLocation` candidate-penalty — and/or soften the steer to "choose among the listed"). **NOT a gate
   fix** (the ungate is confirmed working).
2. **NEW rail gap — the building name leaks the town** (Khujand Fortress · Yamagata Castle · Arusha …Centre).
   Add the LINGUIST-style "don't name a building that spells the place" guard to ARCHITECT. Cheap, high-value.
3. **TRANSIT recites itinerary stops on walk/car places** (LA, Oaxaca). The honest-out must bite harder when
   the only modes are walk/drive. Strong only where a distinctive named mode exists (daladala, Volánbusz).
4. **LINGUIST — 2 slips:** Yamagata 山形 spells the place; Khujand produced non-Tajik Cyrillic garble
   (minority-language confab). 5/7 fired cells clean.
5. **FORAGER — same steer weakness as #1** (generic/chain picks + 2 unlisted confabs). Same fix.
6. **Length uniform + structure same-y per lens** (ARCHITECT 9/10 "I walked past X. It has Y."; LINGUIST
   7/7 "I saw X which means Y. I also saw Z."). The clue-level twin of the opener's S48 armature — the
   **structural skeleton is an E2B floor** (AFM/PCC vector, not an E2B iteration target).

## 4. Immediate next action (in order)

1. **(Optional but recommended) commit the reviewed S53 ungate+loosening checkpoint** so new levers start clean.
2. **Apply + batch the `length-tracks-material` lever** (drafted in the plan's toolkit section). It is the
   priority because it fixes **two findings at once**: #6's uniform length AND the #1/#2 bare-name confab —
   the fixed 2–3-sentence count is what *forces* the pad-invention (Arusha "dark wood and painted beams" was
   manufactured to fill sentence 2 of a name-only listing). Edit: the four `ClueLens.promptText` "keep it
   short" clauses + `CLUE_VOICE` + the `PromptsTest` brevity assertions → then a device batch → read
   length-vs-material per cell (does a bare name now yield ONE line? does a rich listing lengthen? does the
   confab drop?).
3. **Then #1 / #2** — ARCHITECT steer-confab (harden name-from-list) + the building-name-leak guard. Highest-
   value prompt fixes; consider the `leaksLocation` candidate-penalty (the plan's reuse checkpoint) so it
   also catches FORAGER.
4. **Then #3 (TRANSIT honest-out) and #4 (LINGUIST slips)** as cleanup.
5. **Record #6's structural skeleton as an AFM/PCC comparison vector** (a floor). At most ONE register-
   rotation experiment (the sense-lens knob, orthogonal to the "I walked past" default) before recording it.

## 5. Method (carried — don't drift)

- **#23 measure-first:** one lever → device batch → **full human read of every cell vs the material it
  saw** → one tweak → re-batch. Never commit on one read.
- **The S52 process lesson (load-bearing):** scripted single-lens extracts **false-pass confab** (the
  Aarhus "Rådhuset" that wasn't in the material). The `_read*.py` extractor + `READ*.md` are a navigation
  aid, not the verdict — the qualitative full-cell read is the signal ([[feedback-good-clue-not-no-defects]]).
- **Arbiter:** human good-clue read (default); the guesser-eval is **explicit-only** ([[feedback-guesser-eval-explicit]]).
- One model (E2B); constrained-RAG #2 name-first/never-invent; narrate-from-retrieval not judge-from-recall
  ([[project-clue-gate-principle]]); two-track. User drives the device ([[feedback-harness-driving]]); prep + read here.

## 6. How to run + read (the loop)
1. `./gradlew :androidApp:installDebug`, launch Wend, tap **Run baseline batch (×10) (dev)** (`GameScreen.kt`).
2. Pull + clear (move-not-copy): device dir `/sdcard/Android/data/uk.co.zlurgg/files/game-sessions`; land in
   `docs/test-results/session-54-clue-arc/raw/` (gitignored); verify pulled==device count BEFORE `rm`.
3. Adapt `docs/test-results/session-53-clue-arc/_read_ungate.py` (point RAW/OUT at the S54 dir) → then
   **human-read the full `READ.md`, all 4 lenses, every cell vs its material.**

## Output → Track-B
The validated/tuned set is the reference `E2BNarrator.clue` re-implements in the clean build
([`track-b-clean-build`](../plans/track-b-clean-build.md)). This arc de-risks that component.
