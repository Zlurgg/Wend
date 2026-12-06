# Session 14b Handover — Opener armature: prescribed-vs-floor + variety levers

> **Seeded at S14a close.** S14a validated the Path C data layer but found the binding limit isn't data — it's the opener's fixed narrative **armature** (same beats every day). This session resolves the hinge question (are the beats *prescribed by the prompt* or a *model capability floor*?) and tests the levers for per-day novelty + distinctiveness. All prompt text is drafted below — ready to paste.

> **STATUS (cold-pickup, 2026-06-19).** V0 / V1 / V2 / V2b are **DONE** — results in the "Run results" section below; verdict = candidate product opener **V2b**. V3 **dropped** (framing-generator recursed). **The live remaining work is V5 (form-rotation)** — jump to the V5 section + Recommended-sequence step 4. This is one of the parallel post-14b threads; see [`post-14b-roadmap`](post-14b-roadmap.md).

## Where S14a left it

- **Path C data works** — Wikivoyage (zero-auth public API) carries described, recognisable clues to the village scale; the reframed distiller pulls *described particulars* not landmark names; they reach the opener. See [`session-14a-path-c-enrichment-spike`](../dev-logs/sessions/session-14a-path-c-enrichment-spike.md).
- **The bottleneck is the armature, and it's two-layer** (`project-1b-reflex-pool` refinement):
  - *Macro-arc* bends to the menu/data (town menu → stroll; mountain menu → hike). Data diversity buys macro variety.
  - *Stock beats* are invariant across seed, location, and data: a **reading-stranger** (all 4 openers), **end-on-a-drink**, **object-handling**, the **"small ___" tic**. Three seeds in one cell gave *bit-identical* armature.
- **The key realisation at close:** the stock beats map almost 1:1 onto what `GUESS_OPENER` literally prescribes — *"what you ate or drank, something you held or touched, one or two people you saw briefly and what they were doing"* and *"End on … something you held … what you ordered."* **So "capability floor" was an over-claim — it may be entirely prompt-induced.** That's this session's first question.
- **A gap surfaced:** `GUESS_OPENER` never tells the model the **purpose** of the writeup (that a reader will identify the place from distinctive detail). Principle #19 (purpose-framing) was proven at the *clue* level, never applied to the *opener*. Likely the real lever for distinctiveness.

## The instrument

**Harness → "Regenerate Openers (16 cells, two-stage)"** runs `TwoStageOpenerRunner` over `FixtureReplayFetcher(probe4MenuFixture)` — **fixed menus, fixed seeds, no enrichment**. Running it under two prompt variants changes exactly one variable: the system instruction. Writes a batch JSON to `batchOutputDir`; pull with `adb pull` and diff cell-by-cell. (4 locales × 4 jitters = 16 cells, ~8 min/run. Drop `jittersPerAnchor`/`samplesPerCell` in `HarnessActivity` if a faster pass is wanted.)

**Harness → "Test framing generator ×8"** (S14a-built, `FramingGeneratorSpike.kt`) runs the framing-generator prompt 8× across seeds and logs to logcat tag `FramingGenProbe`. This is the cheap gate for V3/V4 (below) — run it *first*.

All variants live in `Prompts.kt` → `PERSONA_VOICES[Persona.GUESS_OPENER]`. Edit, rebuild, reinstall, re-run the button.

## The variants (exact text)

### V0 — baseline (current, prescribed). Run first for reference.
The shipped `GUESS_OPENER`. The prescriptive clauses to watch:
> *"Notice the day through specifics that fit the place: **what you ate or drank, something you held or touched, one or two people you saw briefly and what they were doing**, how you got from one stop to the next… Use real verbs of doing — went, sat, climbed, ordered, picked up…"*
> *"End on a specific detail — **something you held, something you noticed, what you ordered at the last stop**. Do not close with a summary of the day."*

### V1 — beat-strip (tests: are the beats prescribed?)
Remove **only** the enumerations; keep every S11.5-validated suppressor (anti-`imagined`, anti-`surprisingly`, anti-air, coherence, begin-directly):
> *"Notice the day through specifics that fit the place. Details should be the kind that would actually be there — at a Welsh coastal village you would not see palm trees; at a Moroccan medina you would not see ski racks. Use real verbs of doing."*
> *"End on a specific detail, not a summary of the day."*

**Read:** if the reading-stranger / drink-ending / object-handling vanish → prescribed (on-device-fixable). If they persist with nothing prescribing them → real E2B floor.

> **Do NOT strip further than this.** S11.5 already tested the bare baseline: removing the formatting/closing directives reintroduces *known* reflexes (markdown labels — "Postcard from Jerusalem."; closing-day-summary; `imagined`; `surprisingly`; air-as-subject; Pip-as-a-cat; length blow-out). A fuller strip adds tested noise that confounds the beat read.

### V2 — purpose-framing (tests #19 at the opener level)
V0 **plus** one purpose line after the voice line — tells the model what the writeup is *for*, without headlining the guessing (CLAUDE.md: Pip's text must not say "guess where I went"; the *system instruction* knowing the purpose is fine, exactly as #19 did for clues):
> *"These notes are read by someone who knows many places and will try to recognise where you are from the details alone. Let the distinctive specifics of this place come through — the things that would be true here and few other places."*

**Read:** does naming the purpose pull the output toward distinctive, place-identifying detail (vs generic stroll-beats)?

### V3 — meta-prompt / on-the-fly framing (tests: can model-generated framing add structural variety?)
A **framing-generator stage** before the writer. Generator prompt (already in `FramingGeneratorSpike.kt` as `FRAMING_GENERATOR_SYS`):
> *"You set the angle for a short first-person note about a day out. In one sentence, tell the writer how to shape today's note — what to centre it on, what order to move through it, which kind of detail to foreground. Make it different from simply walking through the day in order, one place after the next. Reply with that one instruction only."*

Wiring: add Stage 0 to `TwoStageOpenerRunner` (generator → planner → writer), or prepend the generated line to the writer user message: `"Today's angle: <generated>."`. Per-game seed on the generator.

**GATE:** run "Test framing generator ×8" *before* wiring this. Decision rule — 8 similar → recursion, drop V3; 8 spread across distinct angles → viable, wire it; 8 vague/mushy → tighten the generator prompt first. (Precedent: Probe 2's *hardcoded* shape-rotation broke structure 7/16 — so distinct shapes do move structure; the question is whether the model self-generates distinct vs mushy ones.)

> **GATE RESULT — DROPPED (run 2026-06-18).** All 8 seeds collapsed to one angle: *"centre the day on a single sensory detail, weave around it non-chronologically."* The only variance was surface wording ("centre"/"focus" + which adjective decorated "sensory detail"). Textbook recursion — and worse, the single attractor is *sensory-moodboard* framing, the exact mode we've spent sessions suppressing (`feedback-postcard-action-first`, the air/atmosphere reflex). So a model-generated framing gives the same framing in different adjectives *and* points the wrong way. **V3 dead; V4's meta-prompt half dead with it.** Full output saved at [`docs/test-results/session-14b-framing-generator-probe.txt`](../test-results/session-14b-framing-generator-probe.txt). Reinforces #1 — variety must come from a real external axis, not from asking the model to self-generate it. **V5 below is the working inversion of this idea** (supply the form externally instead of asking the model to invent it).

### V4 — combined candidate product prompt (the real bet)
~~V1 beat-strip **+** V2 purpose line **+** V3 meta-prompt.~~ With V3 dropped (gate failed above), V4 collapses to **V1 beat-strip + V2 purpose line** — free the *beats* (strip), hold the *function* (purpose). Still a meaningful combined candidate; run it after V1 and V2 are individually read. The *form*-variety third leg is now supplied by **V5** (externally-supplied forms) rather than the dead meta-prompt.

### V5 — form-rotation enrichment (the working inversion of V3)
The same principle as the S14a *data* enrichment, applied to *structure*: don't ask the model to generate the variety it can't (V3's failure) — **supply real story/postcard forms as an external axis and assign one per generation.** Constrained RAG (#2) for form, not content. This is *not* speculative — **Probe 2 (Session 9) is direct precedent**: a hardcoded rotation of 8 message-shapes (numbered LIST, 27-word CAPTION, single-scene MOMENT, LETTER, NOTEBOOK…) broke the diarist shape in **7/16 cells**, and the wins were the forms *furthest* from the model's default chronological-diarist mode (#12 — a lever bites IFF orthogonal to the active output mode). It was shelved at the guess-mode pivot, not disproven.

Design (three guardrails earned across sessions):
1. **One form per generation, rotated/sampled across cells — NOT a pick-list.** "Here's 8 forms, pick one" invites exactly V3's collapse (the model picks its favourite attractor every call) and risks #16 crystallisation. Probe 2 worked because it *assigned* one shape per call; variety is across days, not model-chosen.
2. **Feed each form as a structural *condition*, not a named example (#16, refined in 5h).** Not "write it like a telegram" (the model parrots a telegram cliché) — instead the structural rule: *"very short clauses, no connectives, one observation per line."* Conditions name what enumeration can't.
3. **"Look up" needs no API.** Unlike place-facts there's no clean story-format endpoint and none is needed — a curated set of forms is appropriate throwaway scope (`feedback-engineering-bar`). The value is the forms being *real and externally supplied*, not fetched at runtime.

Wiring: a `FORM_VARIANTS` list of structural-condition strings; assign `forms[cellIdx % forms.size]` (or seed-rotate) and prepend to the writer user message (`"Shape today's note this way: <condition>."`), parallel to where V3's angle would have slotted in `TwoStageOpenerRunner`. Per principle #1 the rotation index is the variance axis — hold sampler seeds as-is so the form is the only moving part.

**Read:** does an externally-assigned form move the *macro-structure* (and ideally dislodge the stock beats) where the fixed `GUESS_OPENER` armature does not? Stratify by form-orthogonality — expect diarist-adjacent forms (LETTER) to collapse back and distant forms (LIST/CAPTION/telegram) to bite, matching Probe 2.

**Value is conditional on the V0/V1 result, but non-zero either way:**
- If V1 shows the beats are **prompt-prescribed** → V5 is a strong per-day variety multiplier on top of clean (beat-stripped) prompts.
- If V1 shows they're a **model floor** → V5 is one of the *few* levers that can still move structure (Probe 2 proved external form overrides the default for orthogonal shapes), and "the model needs externally-supplied structure just as it needs externally-supplied facts" is itself the methodology thesis in one line (#20 — substitute structure for reasoning; leans Path-2/3).

## Run results (live log — Session 14b, 2026-06-18)

All runs: Gemma 4 E2B, CPU+XNNPACK, on the fresh `Wend_E2B` AVD (16GB data partition / 8GB RAM — see infra note at bottom). Batches saved in `docs/test-results/session-14b-*.json`.

### V0 baseline → V1 beat-strip — **the hinge, settled: the armature is MOSTLY PRESCRIBED, with one narrow real floor.**

Stock-beat tally over 16 cells (qualitative re-read, not strict regex — #24):

| beat | V0 | V1 | source |
|---|---|---|---|
| watched-stranger (present) | 16 | **15** | **genuine E2B floor** — persists with nothing prompting it |
| reading-stranger (the activity) | 10 | **1** | prompt-crystallised (#16) — strip foregrounding → activity diversifies |
| hold/touch/carry an object | 16 | **7** | substantially prescribed |
| sit-at-venue-and-order | 15 | 14 | **menu-driven** (planner picks eateries), not prompt |
| "small ___" tic | 16 | 16 (46 occurrences) | **persona-seeded** ("a small companion" / "voice is small") |

**Verdict:** S14a's "armature = capability floor" was an over-claim. The armature decomposes into four sources, only one of which is a model floor:
- **Prompt-prescribed → dissolves on strip:** object-handling (halved), and the *reading* activity (10→1). Stripping `"…people you saw briefly and what they were doing"` didn't remove the stranger — it removed the model's default answer to "what were they doing" (always "reading a newspaper"); strangers now do varied things. Classic #16 crystallisation of the *activity*, not the *presence*.
- **Genuine E2B floor → persists:** the watched-stranger *reflex* (15/16 with zero prompting). This is the real, narrow floor.
- **Menu-driven:** sit-and-order (the two-stage planner keeps picking pubs/cafés).
- **Persona-seeded:** the "small" tic.

V1 beat-strip is a **net improvement** (endings varied, reading reflex gone, object-handling halved, coherence/length held) → **on-device-fixable**, a Path-1/2 signal. Files: `session-14b-v0-baseline-opener-two-stage.json`, `session-14b-v1-beatstrip-opener-two-stage.json`.

### V2 — purpose-framing + "small" de-seed + voice-line removal (3 bundled changes vs V1)

Tally added to the column (V0 / V1 / V2): watched-stranger 16/15/**15**, reading 10/1/3, hold-object 16/7/5, sit-order 15/14/12, "small" cells 16/16/13, **"small" total 61/46/18**. File: `session-14b-v2-purpose-framing-opener-two-stage.json`. Read per-axis (#23):

- **"small" de-seed → clean win.** Total "small" 46→18 (~70% below V0); survivors are legitimate ("a small table") not the compulsive diminutive. Tic was **persona-seeded** (confirmed). Keep.
- **Voice-line removal → register drifted *up*, not *varied*.** Dropping "plain-spoken, quiet" moved the baseline into a richer literary travel-writer voice across all cells (not cell-to-cell tonal variety). The voice line **was load-bearing for terseness.** Costs: more atmosphere-seasoning creeping back, and **more answer-location leaks** ("grey London drizzle", "station in Kawaguchiko", "stones of San Marco") — V1's plainer voice leaked the answer less.
- **Purpose-framing → distinctiveness up, floor held.** Watched-stranger **unmoved at 15/16** (now confirmed twice → genuine E2B floor, not purpose-steerable). Locale-identifying texture clearly richer (Jerusalem: minaret / call to prayer / terracotta roofs / limestone; Venice: italic *sarde in saor* / gondolier / tesserae; Fuji: torii gate / Lake Kawaguchi). **Confounded** with the register change — can't attribute the uplift to the purpose line alone.

### V2b — purpose-framing + small-deseed + voice line RESTORED (isolates the voice line)

Ran on the **OnePlus CPH2581 (real device, CPU)** — V0/V1/V2 were on the emulator, so cross-version count deltas are approximate (#23); the large patterns hold. Four-way tally: watched-stranger 16/15/15/**15**, reading 10/1/3/1, hold 16/7/8/**10**, sit-order 15/14/12/14, "small" total 61/46/18/**24**, avg-words 191/197/209/**212**, answer-leaks —/5/7/**6** (of 16). File: `session-14b-v2b-purpose-plainvoice-opener-two-stage.json`.

**Conclusions:**
1. **Watched-stranger = confirmed E2B floor.** 15/16 in V1, V2 *and* V2b, across both hardware. No prompt lever moves it. The one genuinely model-limited beat.
2. **Purpose-framing is the distinctiveness driver, and it survives the plain register.** V2b keeps the locale-rich detail under the restored plain voice (Aperol Spritz, cacciucco, St. Mark's Basilica, terracotta roofs, Temple Mount, Lake Kawaguchi, obsidian). So the V2 distinctiveness uplift was the **purpose line**, not the florid register. **Keep purpose-framing.**
3. **CORRECTION to the V2 read above:** the voice line is **near-neutral**, NOT "load-bearing for terseness." V2 (no voice) and V2b (voice) are the same length (209 vs 212) — the richer/longer register comes from **purpose-framing**, not from dropping the voice line. (This is the comparison most muddied by the emulator-vs-phone confound, but the effect is small either way.)
4. **"small" de-seed works** (61→~20s; residuals legit), **but purpose-framing raises answer-leaks** (5→6-7/16). Tension: surfacing distinctive detail also surfaces the answer name. Leaks cluster in **Fuji** (OSM menu literally contains "Fuji Museum" → menu-driven) and Venice/San Marco; **Jerusalem leaks 0/4** (describes Dung Gate / Cardo / terracotta roofs / Temple Mount without ever naming the city — the ideal).

**VERDICT — candidate product opener = V2b** (beat-strip + purpose-framing + small-deseed, plain voice). Distinctive, tic controlled, armature loosened wherever prompt-controllable. Two separate items remain, neither a prompt-tuning problem: (a) the **watched-stranger floor** = genuine E2B limit → Path-2/3 (A2/B model or procedural day-shape); (b) the **answer-leak path** = the known opener-leak (writer is handed `"Today you are in <anchor>"` + menu with answer-named venues), aggravated by purpose-framing — needs the menu/writer-message fix, not a prompt tweak.

> **Backend caveat (whole session):** every batch ran **CPU** — GPU never initialised (emulator: no OpenCL; OnePlus: SIGSEGV pre-manifest-fix → clean CPU fallback after). Output is backend-invariant so all findings above stand, but **latency/Q5 is unmeasured** — that's the GPU-session job. See [`session-14b-gpu-acceleration`](session-14b-gpu-acceleration.md).

## Recommended sequence

1. ~~**"Test framing generator ×8"** — cheapest, gates V3/V4.~~ **DONE (2026-06-18) → recursion, V3/V4-meta dropped.** See the GATE RESULT under V3.
2. **V0 baseline + V1 beat-strip** — the hinge. Settles prescribed-vs-floor. (If floor → novelty needs A2/B, externally-supplied form (V5), or a procedural day-shape — a Path-2/3 result.)
3. **V2 purpose** — the distinctiveness lever, likely the biggest single win.
4. **V5 form-rotation** — the working variety lever (replaces the dead meta-prompt). Read it stratified by form-orthogonality (Probe 2 pattern).
5. **V4 combined** — V1 + V2 (meta-prompt half dropped); the candidate product opener. Optionally fold in V5's form-rotation once it's read.

Don't run everything blind — read each result before the next. Per #23, single-seed reads are hypothesis-generating; the harness's multi-seed multi-cell batch is the decisive instrument, so prefer it over one-off game runs for committing a prompt change.

## Open risks / things not to forget

- **Recursion** (V3): ~~the generator may collapse~~ **confirmed — it did collapse** (gate run 2026-06-18). Lesson banked: don't ask the model to self-generate structural variety; supply it (V5).
- **Randomness ≠ richness:** a *different* form gives a *different* day, not automatically a more *guessable* one. V5 (form-rotation) moves structure; V2 (purpose-framing) is what aims it at distinctiveness — keep both, they're separate levers.
- **V5 form-orthogonality (#12):** expect diarist-adjacent forms (LETTER) to collapse back to the default and only distant forms (LIST/CAPTION/telegram) to bite. Don't read a collapsed diarist-adjacent cell as "V5 failed" — stratify.
- **"Opener leaks the place" — reframed, mostly a non-issue, own handover.** Earlier flagged as "game isn't playable until addressed", but the V2b leak count over-counts: **the only true leak is bare locational naming** ("today I'm in Snowdonia"), which is probably *not* happening; a place-name living inside a real feature/street/venue name ("walked down York Road", "the Fuji Museum", "San Marco") is a **clue, not a leak** — forbidding it collapses clues to mush. Light-touch only, no lists/hardcoding, trust the model (ceiling = honest-failure, S10.5). It's the writer-half of one place-name policy whose distiller-half is the data layer, so it's **folded into the data-layer session**: [`session-16-data-layer-rewrite`](session-16-data-layer-rewrite.md) → "Place-name policy" section.
- **Bland OSM menus** (Edinburgh = 10 pubs) cap macro-variety independent of prompt — a separate data lever (S14-proper data-layer rewrite).
- `FramingGeneratorSpike.kt` + the harness button are **throwaway** — V3's question is now answered (recursion), so they can be deleted; batch the deletion into the next rebuild (the V1 edit) to avoid a build just to remove them.

## Read-first for the planning/execution session

- [`session-14a-path-c-enrichment-spike`](../dev-logs/sessions/session-14a-path-c-enrichment-spike.md) — what the spike found.
- `project-1b-reflex-pool` memory — the two-layer armature refinement + lever taxonomy (Pattern N, input rotation, purpose-framing #19, direct suppression, architectural levers).
- Methodology principles #1 (variance+selection), #2 (constrained RAG — V5 applies it to form), #12 (lever bites IFF orthogonal — V5 stratification), #16 (conditions not examples — V5 form-as-condition), #19 (purpose-framing), #23 (no commit on N=1).
- Probe 2 / Session 9 ([`session-9-probe-2-message-types`](../dev-logs/sessions/session-9-probe-2-message-types.md)) — the hardcoded shape-rotation that 7/16-broke the diarist shape; V5's direct precedent.
- `Prompts.kt` (`GUESS_OPENER`, `buildOpenerWriteUserMessage`) + `TwoStageOpenerRunner.kt` (where Stage 0 would slot) + `FramingGeneratorSpike.kt`.
