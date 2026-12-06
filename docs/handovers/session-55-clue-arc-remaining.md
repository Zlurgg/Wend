# Clue-arc handover — post-S55, resume for S56 (FORAGER dish/steer + LINGUIST, via the ARCHITECT own-words pattern)

> **Cold-pickup for a fresh session** ([[feedback-session-separation]]). Continues the bench clue-tuning
> arc ([`clue-bench-tuning`](../plans/clue-bench-tuning.md)). S55 landed **two validated levers on the clue
> voice** (de-cap + regurgitation, commit `17f4019`). Two-track unchanged: bench game path + clue runners
> only; harness untouched; one model (E2B). User drives the device ([[feedback-harness-driving]]); prep +
> read here. **This file kept its name so the CLAUDE.md `@`-import doesn't move — the pointers stay as-is.**

## 0. LOAD FIRST — verify these are in context before you touch a clue

- **Auto-loaded via `@`-import in CLAUDE.md** (confirm present): this handover · [`clue-bench-tuning`](../plans/clue-bench-tuning.md) · [`pip-personas-and-forms`](../plans/pip-personas-and-forms.md).
- **The S55 reads (local/gitignored — the arbiter is the human comparative read).** Five device batches in `docs/test-results/session-55-clue-arc/`, archived so you can compare the arc:
  - `raw-batch1-precap/` + `READ-batch1-precap.md` — the S54 baseline (starved fragments; thin bare names).
  - `raw-batch2-decap/` + `READ-batch2-decap.md` — de-cap (richer, voice intact, but recitation seed).
  - `raw-batch3-openerdrop/` + `READ-batch3-openerdrop.md` — opener-drop (REVERTED — flat voice, broken LINGUIST).
  - `raw-batch4-decap-openerback/` + `READ-batch4-decap-openerback.md` — de-cap only (recitation surfaced).
  - `raw/` + `READ.md` — batch-5, the regurgitation lever (the current-best; Pip paraphrases in his own words).
- **Memories:** [[feedback-good-clue-not-no-defects]] (**the load-bearing lesson of S55** — read every cell AS A HUMAN, not a grounding-check; the 900-char extractor truncation false-flagged confabs ~20 times this session, every one grounded on the full read), [[feedback-answer-leak-definition]] (a place name carried by a REAL venue/route/building name is an ACCEPTED risk — mush is the worse enemy; only a gratuitous bare "in Tallinn" is a leak), [[feedback-ai-driven-choices]], [[project-clue-gate-principle]], [[project-1b-reflex-pool]], [[feedback-prompts-instruct-not-explain]], [[feedback-guesser-eval-explicit]], [[e2b-voice-not-referee]].

## 1. State (clean — start here)

> **S56 CLOSED the per-lens content work (2026-07-13).** Carried S55's own-words pattern to FORAGER +
> LINGUIST and added a TRANSIT lever; **all three validated over 4 device batches**
> ([`session-56`](../dev-logs/sessions/session-56-forager-linguist-transit.md)):
> - **FORAGER** — name a real dish, stay on food, **known dishes welcome for variety** (user reframe: a
>   fitting dish the model KNOWS adds variety, [[feedback-judge-detail-by-fit]] — the confab-suppressing
>   honest-out was DROPPED; the one real defect was the "coins for the pianist" non-food drift). Residual:
>   the local-speciality steer is soft on the odd generic pick (accepted per the reframe).
> - **LINGUIST** — **greetings are fine, just don't DEFAULT** (user reframe) + always-gloss + place-name
>   guard tightened ("spells OR CONTAINS the name … not even inside a greeting" — closed the Klaksvík
>   "Velkomen til Klaksvík" leak). The one CEILING is confirmed: **under-grounding** (only the language name
>   as material → greeting / odd free-generation) — the reliability lever is **opener-sign grounding, PARKED
>   for Track-B** (a data change, not a prompt tweak).
> - **TRANSIT** — **walking/bus/car a last resort even when commonest** → distinctive modes surface (Vaals
>   *groenfietsen*, Alishan Forest Railway, El Hierro hitchhiking). Residual: opener-bleed (right mode,
>   borrowed detail) — left un-chased (§3C) to avoid re-flattening.
> - **ARCHITECT** — unchanged, no regression.
>
> **What remains of the whole clue arc** (all parked / Track-B, none active-bench): (1) LINGUIST opener-sign
> grounding (Track-B); (2) the whole-prompt cleanup pass (instruct-not-explain A/B,
> [[feedback-prompts-instruct-not-explain]]); (3) the `leaksLocation` candidate-penalty follow-up (S54). The
> bench 4-lens content is DONE — next active work is the **Track-B clean build**
> ([`track-b-clean-build`](../plans/track-b-clean-build.md)); flip the CLAUDE.md `@`-imports from this arc to
> Track-B when starting it (the un-`@`-at-close convention).

- **Working tree clean; last commit = the S56 commit** (dev-log index). `PromptsTest` green (79 tests).
- (Historical) S55 landed on `17f4019` `feat(clue): narrate the one distinctive thing in Pip's own words (S55)`.
- **What S55 established (the frame that matters):** a good clue is **Pip narrating the ONE distinctive thing in his own words** — not a starved fragment (S54 "National Alpine Museum Level 1."), and not the guidebook pasted verbatim (batch-4 "Real Alcázar. It is a beautiful palace in Mudéjar style, built in the 12th century by the Almohad Caliphs…"). Two levers got us there, over 5 device batches, zero confabs:
  - **De-cap** — CLUE_VOICE/FORAGER/ARCHITECT/TRANSIT no longer cap at "the one thing and stop"; a rich listing surfaces its distinctive detail instead of a weak fragment.
  - **Regurgitation** — CLUE_VOICE "the one thing that stood out most, told the way you'd tell a friend, not a line read off a page" + ARCHITECT/TRANSIT "in your own words rather than copied from what you were given". Batch-5 result: "The Smith Tower, it's a tall building that was built back in nineteen fourteen"; "I saw the Glyptothek… King Ludwig I wanted to make the place like Athens".
- **Tried + REVERTED this session (don't re-attempt without the finding):**
  - **Tier-1 leak guard** (TRANSIT: don't leak the anchor inside a route name) — user ruled name-embedded leaks ACCEPTED ([[feedback-answer-leak-definition]]); suppressing real proper names makes mush.
  - **Opener-drop** (remove "Earlier you wrote:" from the clue message) — it flattened Pip's voice (the opener MODELS the first-person-doing voice) AND starved LINGUIST of its real signs. The opener stays. (Cost of keeping it: opener-bleed, below.)

## 2. STATE OF ALL CLUE PROMPTS (the map — where each stands, post-S55)

All in `harness/Prompts.kt`. Path: gate/skip → `MultiCandidateClueCellRunner` → `pickBestCandidate`. `CLUE_LENSES` = FORAGER, ARCHITECT, TRANSIT, LINGUIST. The clue user message = place → steering → reserve/section → **opener ("Earlier you wrote:")** → lens prompt.

| Prompt | Grounding / fire | Steered? | S55 change | Current status / known issue |
|---|---|---|---|---|
| **FORAGER** | reserve of real eateries; model viability gate | country (S51) | de-cap only (untouched by regurgitation lever) | Pip-voiced ("I went to X and had Y") + zero confabs. **Its two live issues, both for S56:** (1) names a **cuisine not a dish** ("French cuisine", "Austrian cuisine", "ramen", "pastries"); (2) **steer misses** — picks a foreign/generic option over the listed local speciality (lever B). |
| **ARCHITECT** | data-fired `buildings` channel; ungated (S53) | country (S51) | **de-cap + regurgitation** (the validated pattern) | **The model to copy.** Batch-5: names the landmark + paraphrases its one distinctive fact in Pip's words. Residual: occasional too-faithful paraphrase ("King Ludwig I *wanted*…" reads as an odd aside); ~40% lead with "I saw", ~60% "The X had…" (both read as Pip now). |
| **TRANSIT** | data-fired `GET_AROUND` | no | **de-cap + regurgitation** | Solid, Pip-voiced ("I took the tram"). Timetable-recitation (Salzburg StadtBus) broke. Residual: opener-bleed (copies the opener's transit line — Melbourne "tram rattled along Swanston Street", Canyonlands "White Rim Road stretched out" — over the Get-around section). |
| **LINGUIST** | data-fired `LANGUAGE` (P37) | n/a | **untouched** | The weakest lens now. **Under-grounded** — its only material is the language name, so it leans on an opener sign WHEN present (Piton "Entrée/Entry"; Budapest "Kiválasztás/selection on a sign") and otherwise defaults to a **generic greeting** ("Bitte schön", "Selamat Datang", "안녕하세요/Hello") or a **proper-noun mis-gloss** ("Doka Pica meant Dock Pica"). Occasional named-language slip ("…in Latvian", S55 batch-3). |
| **CLUE_VOICE** (system) | — | — | **de-cap + regurgitation** | The shared voice. "the one thing that stood out most, told the way you'd tell a friend, not a line read off a page." Note: the anti-copy line lives in the LENS prompts, NOT here — LINGUIST must render EXACT sign words, which a shared "don't copy" would break. |
| **Gates** | FORAGER food gate; runner data-fired skips | — | unchanged | Working. Don't re-introduce recall gates ([[project-clue-gate-principle]]). |

## 3. Next-session (S56) work — apply the ARCHITECT own-words pattern to the weak lenses

**The through-line (the user's call):** ARCHITECT came out well; FORAGER and LINGUIST haven't had the same treatment. Use the proven pattern — *"take the one thing that stands out most and say it as Pip saw it, in your own words rather than copied from what you were given"* — on them.

**A. FORAGER — name a DISH, in Pip's words (folds in lever B).**
- Problem: "some French cuisine", "traditional Austrian cuisine", "ramen", "pastries" — a cuisine/region or a bare category, not a *specific dish said as Pip tasted it*. AND the S51 steer still misses (foreign/generic over the listed local speciality).
- Apply the pattern: reword the FORAGER food clause toward "the one dish that stood out, named and said as Pip tasted it" (you can't "taste a cuisine"), and tighten the "prefer the local speciality" clause. Constrained-RAG — choose among the LISTED, never invent (Cadí "vermouth" was the one S55 confab, on a bare-name reserve). Prompt-only → re-batch → **human read** whether FORAGER now names a real dish in-voice.

**B. LINGUIST — a real sign, in Pip's words; and confront the under-grounding.**
- The prompt fix (cheap): strengthen "a real sign you actually saw" + the "one sign, own-words gloss, NEVER name the language/script" rails, to cut the generic-greeting reflex and the "…in Latvian" slip.
- The real question (decide on evidence): LINGUIST's grounding is only the language name, so it free-generates when the opener has no sign. Worth investigating a **real sign source** — e.g. feed it a foreign proper noun from the listings/opener to render — but that's a data/grounding change, not just a prompt. Measure the prompt fix first; if greetings persist, it's the under-grounding, not the wording.

**C. Opener-bleed (residual, lower priority).** The model sometimes copies the *opener's* Pip-voiced sentence instead of narrating the listing/section (Melbourne, Canyonlands TRANSIT). Milder than guidebook-recitation (the opener is Pip-voiced), but it drops the listing's locating fact. If chased: point the lens at "the LISTING's distinctive thing, not what you wrote earlier" — carefully, so it doesn't re-flatten. Don't drop the opener (S55 proved that costs more than it fixes).

**Deferred (still valid, from the pre-S55 handover — not done):**
- **Extractor hardening** — auto-flag any named pick NOT in the FULL `user_message` (a `⚠ pick-not-in-material` marker) so the 900-char truncation stops tempting false-confab calls (it did ~20× this session). Nav-aid only; the human full-read stays the verdict.
- **Famous-people / events as a clue source** — the data+feasibility probe (P793 "significant event" forward claims; reverse P19/P20 SPARQL for notable people). Data investigation first, not a build. Full brief was in this file's prior version (git history) + the arc plan.

## 4. Method (carried — the S55 lesson is load-bearing)
- **HUMAN READ, not a grounding-check.** S55's repeated failure was verifying "is the string in the material?" instead of reading "does this work as a clue, is Pip present, does it read well." The extractor + `READ.md` is a NAV AID; its 900-char truncation false-flags confabs (every S55 "confab" was grounded on the full read). Read the full cell vs its FULL material, comparatively ([[feedback-good-clue-not-no-defects]]).
- **#23 measure-first:** one lever → device batch → full human read → one tweak → re-batch. Never commit on one read. Archive the raw + READ between batches (see §0) so the arc stays comparable.
- **Arbiter:** human good-clue read (default); guesser-eval explicit-only ([[feedback-guesser-eval-explicit]]).
- One model (E2B); constrained-RAG #2 name-first/never-invent; two-track (don't gut the harness).

## 5. How to run + read (the loop)
1. `./gradlew :androidApp:installDebug`, launch Wend, tap **Run baseline batch (×10) (dev)** (`GameScreen.kt`). User drives ([[feedback-harness-driving]]); prep + pull + read here.
2. Pull + clear (move-not-copy): device dir `/sdcard/Android/data/uk.co.zlurgg/files/game-sessions`; archive the prior batch first, land the new one in `docs/test-results/session-55-clue-arc/raw/` (gitignored); verify pulled==device BEFORE `rm` (quote the device glob: `adb shell "rm $DEV/*.json"`). `adb` at `~/Library/Android/sdk/platform-tools/adb`.
3. Run `docs/test-results/session-55-clue-arc/_read.py` (adapt its header per lever) → **human-read the full `READ.md`, all 4 lenses, every cell vs its material**, comparatively.

## Output → Track-B
The validated/tuned set is the reference `E2BNarrator.clue` re-implements in the clean build
([`track-b-clean-build`](../plans/track-b-clean-build.md)). S55 de-risked the clue VOICE (narrate-the-one-
thing-in-own-words); FORAGER dish/steer + LINGUIST grounding are what remain before the set is done.
