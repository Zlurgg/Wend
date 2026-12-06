# Bench clue-tuning arc — reconcile the 4-lens set to the itinerary pipeline (before Track-B)

> **Planned S50 (2026-07-10) for fresh implementation session(s) ([[feedback-session-separation]]).**
> Sequenced **before** the Track-B clean build ([`track-b-clean-build`](track-b-clean-build.md)) at the
> user's call: the opener didn't land in one clean pass (S37→S49, a dozen iterative read/tune sessions),
> so clues get the **same iterative bench validation on the finalised itinerary opener before they're
> ported** — proving they work on the new pipeline before committing them to the clean build's
> `E2BNarrator.clue`. A bench arc, not one session — however many read/tune passes it takes.

## Why bench-first (the decision, recorded)

The Track-B handover's default was "build clues clean, reconcile there." The user reversed it: the
opener got a real bench validation arc (S37 4-lens set → S38 grounding → S46/47 data-fired LINGUIST →
reads), and clues deserve the same *before* porting, because clue quality on the **finalised itinerary
pipeline + random worldwide places has never had a dedicated tuning read-pass**. De-risks the clean
build (prove clues, then port a validated set) at the cost of one more bench arc the clean build partly
re-does. This is the honest asymmetry the Track-B plan flagged, resolved in favour of validation.

**Two-track, unchanged:** work the **bench game path** (`game/` + the `harness/` clue runners); don't
gut the harness; E2B stays. The output is a *validated reference*, not code the product copies verbatim.

## Current state (accurate, S50)

- **Set:** `CLUE_LENSES` = FORAGER + ARCHITECT (reserve-grounded) + TRANSIT (`GET_AROUND` data-fired) +
  LINGUIST (`LANGUAGE` data-fired — words + gloss, never names the language, non-English gate; S46–48).
  WATCHER + SOUND dropped S37 (no reserve home → invented mush).
- **Runs** in the game path via `MultiCandidateClueCellRunner` (gate → gen, viability gates inside);
  the headless `runBatch` dev button generates the whole lens rotation per pull (the read instrument).
- **The gap:** the S37 *tuning* was on the **old** pipeline (Overpass-era menus, pre-itinerary opener,
  curated anchors). Since then the opener became a voiced itinerary, `PlaceContext` (country/language)
  arrived, the reserve became stops + a fresh enrichment distill, and places went random-worldwide.
  Clues have been *observed* on this (S46–49 playtests) but never *tuned* against it.

## What the arc does

Mirror the opener arc: baseline read → hypothesis → one lever at a time → re-batch (#23, measure-first).

1. **Baseline read (the S47-run-1 equivalent).** `runBatch` over ~15–20 random worldwide pulls; read
   the clue sets with the guesser question — *does this clue get a reader closer to the place?*
   ([[feedback-good-clue-not-no-defects]]) — per-lens good/weak/bad, as the opener reads did. Establishes
   where each lens actually bites on random-worldwide places (vs the curated UK/international corpus S37
   used).

2. **The prime lever — country steering, the opener's own fix applied to clues.** `PlaceContext`
   (country/language) now exists but only **LINGUIST** consumes it. The itinerary opener's headline
   finding (S46) was that *withholding country context made the output generic* (FORAGER's "pizza"
   red herring). **Strong hypothesis: clues have the same latent problem.** Test handing the country as
   *steering* (never to print — the opener's discipline, [[feedback-ai-driven-choices]]) to FORAGER /
   ARCHITECT / TRANSIT so they surface *the country's* dish / building style / transit, not a generic
   one. This is the single most likely quality lift; it's the reason to do the arc at all.

3. **Reconcile the read to the map-pin role (design, not built here).** Under the clean build's distance
   scoring a clue is a **location-narrowing hint**, not a name-giveaway — so the bar shifts from
   "defect-free" to "narrows the region," and the leak posture is already relaxed (named features are
   clues, [[feedback-answer-leak-definition]]). Judge clues by *how much they narrow location*. The pin
   itself is clean-build; here it only shapes the read.

4. **Reconsider the lens set on the evidence.** S37 dropped WATCHER/SOUND for lack of a reserve home.
   With `PlaceContext` now available, is a country-fired lens worth adding, or is 4 the right set? Open —
   decide on the baseline read, don't pre-commit.

5. **Iterate.** Expect multiple passes (the opener took many). Each pass = a batch + read + one
   prompt/grounding tweak + re-batch; never commit a change on one read (#23).

## Arbiter

- **Default:** the cheap human good-clue read ([[feedback-good-clue-not-no-defects]], [[feedback-judge-content-not-shape]]).
- **Formal:** the guesser-eval — **explicit-only** ([[feedback-guesser-eval-explicit]]); run
  `tools/guesser_eval` / the Step-B agent pass only on an explicit user go.

## Reuse-from-openers checkpoint (the point of the arc — S51)

This arc **improves clues by applying the opener sessions' proven mechanisms — check against that work,
don't recreate it.** Verified reuse points (S51):
- **`PlaceContext`** (P17 country / P37 language, S46) — the clue path threads `opener.placeContext.*`,
  the opener's already-resolved context. No parallel resolver, no re-fetch.
- **The P518/deprecated-rank language filter** (S47 Hawaiian→Alaska fix) lives in the shared
  `WikidataClient`; the S51 cache-version bump (invalidates the stale "US → Hawaiian" entry) is a
  *continuation* of it. Data-layer fixes here fix the **opener too** (Winter Haven's opener was also fed
  "Hawaiian").
- **"Hand country as steering, never print it"** — the S51 clue steering line mirrors the opener's
  `buildItineraryUserMessage` discipline ("lean into what is specific to here, but never write it"),
  not a new pattern.
- **Open reuse to fold in:** the opener's deterministic `leaksLocation(text, anchorLabel, country)`
  guard (it rejects/re-picks a country-leaking opener attempt). The clue picker (`pickBestCandidate`)
  relies only on the prompt for leaks — it could reuse `leaksLocation` as a candidate penalty (the
  "Dutch/Italian" adjective slips are what it would catch). Do this rather than a new clue-only guard.

## Opener variety toolkit (S28–S49) — the length/monotony engine the clue arc hadn't loaded

**Why this section exists (S53):** the clue arc had loaded the opener's *country-steering* (S46) and its
*gesture-armature floor* (S31), but NOT the opener's **variety engine** (S28–S49). The S53 read
(`docs/test-results/session-53-clue-arc/READ-ungate.md`, finding #6) showed the clues are a uniform 2–3
sentences with **one template per lens** (ARCHITECT 9/10 open "I walked past X. It has Y."; LINGUIST 7/7
"I saw X which means Y. I also saw Z."; cross-lens, all open "I [verb] [past/at/to] [named thing]"). That
is the clue-level twin of the opener's S48 armature problem — and the opener already worked it. **Apply
the engine; don't re-derive it** (the pre-config-diet sessions had these `@`-loaded; the diet un-`@`'d them).

**What the opener arc found (two halves — keep them separate):**
- **Content/register variety IS prompt-achievable** — appetite×form (S29), tense×person (S39), and the
  **sense-lens register knob** (S49): a register bites IFF **orthogonal to the model's default**
  (visual-tactile) — SOUND/SMELL/TALK/TASTE/ACTION move it, SIGHT reinforces it. Move register
  **positively, by naming a channel — not by "write differently"** (the ABSTRACT nudge = null;
  constrained-RAG #2 extended from facts → register).
- **Structural armature is an E2B FLOOR** — the beat/snapshot skeleton survived every lever
  (S30/S31/S39/S49). So finding #6's *structural* skeleton ("I walked past X" frame) is a floor too — an
  **AFM/PCC comparison vector, NOT an E2B iteration target.**

**What maps to clues (and what doesn't):**
- **Appetite → already the lens.** FORAGER/ARCHITECT/TRANSIT/LINGUIST *are* the appetite/attention-domain
  axis (the opener lifted this UP from the clue level). Cross-*lens* variety is already designed; the gap
  is *within-lens* sameness + uniform length.
- **Length-tracks-material (S28 lever E) → the prime transferable lever.** Unapplied to clues; highest-value.
- **Sense-lens/register rotation → the one experiment.** A per-clue register knob (orthogonal to the
  "I walked past" visual-tactile default) is worth ONE attempt; expect it to move register (content) but
  not the structural skeleton (the floor).

### Lever — length-tracks-material for clues (the #2 draft, S53)

**Problem — fixed length does DOUBLE damage:** clues are a fixed 2–3 sentences regardless of how much the
listing describes. (a) Uniform length = the monotony of finding #6. (b) **It CAUSES the bare-name confab**
(findings #1/#2): a listing that is only a name (Arusha "Cultural Heritage Centre", no description) still
gets padded to 2 sentences, so the model *invents* a second-sentence feature ("dark wood and painted
beams") to fill the slot. **Fixed length manufactures confabulation** — the honest-out can't win against a
sentence quota.

**Fix (S28 lever E, applied to clues):** make length an **output of the material**, not a target. Replace
the "keep it short" anchor (in each data-fired lens prompt + the CLUE_VOICE system instruction) with a
material-tracking directive, e.g.:

> *Say as much as the listing actually describes, and no more. If it's described in detail, give the one
> distinctive thing. If it's only a name, one line is right — name it and stop. Never pad, never invent to
> fill it out.*

This unifies lever E with the honest-out: the honest single line becomes the *natural* length for a
bare-name listing, not a fallback the quota fights.

**Expected read signal (re-batch, #23 — one lever, then read):** a bare-name listing yields ONE line (no
invented 2nd sentence); a richly-described listing lengthens with grounded detail; the Arusha-class confab
drops. Length now varies with the place. **Does NOT touch the structural skeleton** (that's the #6 floor /
the register experiment) — this lever is length + de-confabulation only.

**Files:** `harness/Prompts.kt` — the four `ClueLens.promptText` "Keep it short" clauses + `CLUE_VOICE`
system instruction; update `PromptsTest` (the "keep it short" / brevity assertions) to match. Then batch.

## Constraints (carried)

- **One model (E2B), all clue prompts.** Constrained-RAG #2 — name-first, reserve/section-grounded,
  **never invent** (the "pies at Heffers" bookshop-food + "pizza" failures are the anti-pattern). #16
  conditions-not-examples. [[project-clue-gate-principle]] — gate on data-in-hand / rock-solid recall,
  narrate-from-retrieval (the S46 LINGUIST data-fire is the template; don't re-introduce recall gates).
- **Two-track** — bench game path + clue runners only; harness batch button + fixtures stay.

## Parked follow-up — a prompt-cleanup pass (after this arc)

The clue prompts have accreted reasoning/justification clauses over the sessions ("…that gives it away
just as much", "…because the country's cuisine is too broad"). **After the clue arc**, do a dedicated
pass over ALL prompts (opener + clue) stripping the *why* — instruct, don't explain
([[feedback-prompts-instruct-not-explain]]) — and **A/B-test that a leaner prompt doesn't regress
results** (#23; a shorter prompt can shift behaviour). Not now — it's a cross-cutting hygiene pass, and
folding it into active tuning would confound the read. (S51-flagged.)

## Output → Track-B

The reconciled/tuned 4-lens set (+ any country steering, + any set change) is the **validated reference
`E2BNarrator.clue` re-implements** in the clean build (Track-B "clue component"). This arc de-risks that
component and settles its content before the clean architecture is committed to it.

## Files
- `harness/Prompts.kt` — `ClueLens` defs / `promptText`, `buildClueUserMessage`, `ClueGrounding` (add a
  COUNTRY steering channel if the read supports lever 2), `CLUE_LENSES`.
- `game/GameSession.kt` — `generateClue` / `enrichForClues` (thread `PlaceContext.country` into the clue
  material if lever 2 lands), the `runBatch` dev button (the read instrument — already set up).
- `harness/MultiCandidateClueCellRunner.kt` / `ClueGate.kt` — the gate→gen shape (unchanged unless a
  gate needs the country).
- `tools/build_clue_fixture.py` — re-run if harness (non-game-path) clue measurement is wanted.

## Read-first
- [`session-37-clue-refinement`](../dev-logs/sessions/session-37-clue-refinement.md) — the 4-lens set +
  the reserve-grounded / data-fired split + [[project-clue-gate-principle]].
- [`itinerary-opener-spike`](itinerary-opener-spike.md) — the opener arc this mirrors; the country-steering
  reframe (S46) that lever 2 borrows.
- [`track-b-clean-build`](track-b-clean-build.md) — where the validated set lands (the clue component).
- **Opener variety engine (S53 — the "Opener variety toolkit" section above; load these when working monotony/length):**
  - [`pip-personas-and-forms`](pip-personas-and-forms.md) — appetite×form design (the clue lens IS the appetite). `@`-imported for the arc.
  - [`session-28-activity-menu-rework`](../dev-logs/sessions/session-28-activity-menu-rework.md) — **length-tracks-material (lever E)**: length as an OUTPUT of the material, not a fixed target. The prime transferable clue lever.
  - [`session-49-sense-lens-finalise`](../dev-logs/sessions/session-49-sense-lens-finalise.md) — the sense-lens **register knob** (ROTATE-v2); a register bites IFF orthogonal to the visual-tactile default. The clue register experiment.
  - [`session-29-appetite-personas-forms`](../dev-logs/sessions/session-29-appetite-personas-forms.md) · [`session-39-opener-style-lever`](../dev-logs/sessions/session-39-opener-style-lever.md) — appetite×form + tense/person; #16 (a grammar/shape directive needs its concrete example).
  - [`session-31-opener-refinement`](../dev-logs/sessions/session-31-opener-refinement.md) — the **structural-armature E2B floor** (why #6's skeleton is an AFM/PCC vector, not an E2B target).
