### Session 50 — the Track-B clean-build plan: the portable-core / model-adapter split

**Planning session, no code, no device run ([[feedback-session-separation]]).** The E2B bench reached
its natural close (itinerary content pivot validated S47; opener finalised S48–49, ROTATE-v2 sense-lens
as game default). This session **writes the plan for the clean, separate product build** the bench
seeds — the deliverable shape acknowledged S13.3 (*"the future product inherits the methodology and the
lessons, not the code"*). Output: [`track-b-clean-build`](../../plans/track-b-clean-build.md). Read
first were the handover, [`wend-product-vision`](../../plans/wend-product-vision.md) (the map-pin game
shape), [`itinerary-opener-spike`](../../plans/itinerary-opener-spike.md) (the validated opener), and
the current entanglement in `game/GameSession.kt` + `harness/`.

#### The spine — separate the portable core from the E2B model-adaptation layer

S49's sense-lens work made the principle concrete: a large fraction of the bench's "opener code" is
**E2B-compensation scaffolding** a bigger model (PCC/AFM) needs **none of** (S33's AFM gate: 0 gesture
tic, both floors fixed), and it's **entangled** with the general pipeline — `game/GameSession.kt`
imports the data layer *and* the prompt stack (`Persona`, `SenseLens`, `senseLensInstruction`,
`buildItineraryUserMessage`, `Appetite`, the clue runner, the Wikivoyage fetcher) undifferentiated from
one `harness/` namespace. The plan's load-bearing rule: **keep them apart so swapping the model is
deleting a layer, not untangling one.** Two strata specified with a carry/re-implement/drop inventory:
*portable core* (data layer, pipeline shape, map-pin+Haversine guess mechanic, leak *policy*, eval
instruments, the methodology findings) vs *E2B adaptation layer* (ROTATE-v2, appetite×form, the form
shapes, two-stage gating, multi-candidate + leak-pick, the `#16` conditions, the clue-lens gates).

#### The refinement I made to the handover's boundary proposal

The handover suggested *"a `RegisterAdapter` / prompt-scaffolding interface the generate step calls."*
I **moved the seam up a level** — to the *narrative product*, not the *register string* — and argued
why: the register knob is only one of the things that sheds; the multi-candidate loop, the leak-pick
enforcement, the sense-lens, the gates, and the two-stage gating **all shed together and are
interdependent** (the leak-pick exists *because* E2B leaks; a PCC narrator may do N=1 with no pick). A
`RegisterAdapter` that returns only a register string leaves the multi-candidate loop + gates stranded
in the "portable" core — back to untangling. So the boundary is a **`PlaceNarrator`** interface
(`opener` / `clue` / `explainGiveaway`) that the `:core` pipeline depends on, with `E2BNarrator`
containing the *entire* adaptation stack and a later near-empty `PccNarrator` (plain prompt, one call,
no sense-lens). This is also the natural `expect/actual` line (narrators are platform+model specific),
and it makes the build **non-blocked on the PCC entitlement** — build against `E2BNarrator` now, add
`:narrator-pcc` and flip the wiring when Apple grants access (the "one-line model swap" made real at the
code boundary). Proposed a KMP module split (`:core` / `:narrator-e2b` / `:narrator-pcc` / `:app`).

#### The CLUE-work question (S49) — answered in the plan so it isn't re-decided

**Clues sit after the opener, in the clean build, on the finalised opener base — not a separate E2B
tuning pass.** The S37 clue set is already *reserve-grounded, name-first* (constrained-RAG #2 — the same
discipline the opener's agency finding restated), so the clue prompts need **reconciling** with (a) the
itinerary pipeline (the lenses consume the same `PlaceContext`/eateries/get-around reserve) and (b) the
**map-pin role** (clues become location-narrowing hints; model-as-referee off the critical path), not
re-discovering. Clues are the **next component on the same `PlaceNarrator` base**, viability gate inside
the impl ([[project-clue-gate-principle]]); the register knob is opener-specific (multi-stop) so the
clue adapter is lighter. Sequence recorded: architecture → opener (proves the split) → clues → the "what
gave it away"/guesser-eval instrument.

**Re-sequenced mid-session (user call): a bench clue-tuning arc runs BEFORE the clean build.** The
handover's default was "build clues clean, reconcile there"; the user reversed it — the opener didn't land
in one clean pass (S37→S49 was a dozen iterative read/tune sessions), so clues deserve the **same iterative
bench validation on the finalised itinerary pipeline before porting**. The gap that justifies it: the S37
4-lens set was *tuned* on the OLD Overpass-era pipeline and only *observed* on the itinerary pipeline since
(S46–49) — never a dedicated quality read-pass on the finalised opener + random-worldwide places. Output:
[`clue-bench-tuning`](../../plans/clue-bench-tuning.md) — a bench arc (baseline `runBatch` read → the
**country-steering lever** [the opener's own S46 fix: hand `PlaceContext.country` to FORAGER/ARCHITECT/TRANSIT
as steering-never-print, not just LINGUIST] → iterate), judged by how much a clue narrows location (the
map-pin role); arbiter = human good-clue read + guesser-eval (explicit-only). The validated set is what
`E2BNarrator.clue` re-implements. Track-B sequencing updated (step 0 = the bench clue arc, before scaffolding).

#### Also folded in

The map-pin guess mechanic as core-v1 (`GuessMatching.kt` deleted, graded ladder → distance-band scoring
overlay, referee probe off the critical path); the random-worldwide substrate (S46) as the place source;
images as a graded clue tier + postcard; the model-target/platform question (PCC/AFM entitlement pending,
adapter makes it non-blocking); production hygiene deferred to its own phase. Open questions carried from
product-vision (image clue-safety selection, curated/random mix, difficulty model, progression, data
posture).

**Next: begin the build — scaffold `:core` + `:narrator-e2b` + the `PlaceNarrator` seam + the ported
data layer** (a fresh implementation session in the new, separate product codebase). See
[[feedback-session-separation]], [[feedback-ai-driven-choices]], [[feedback-judge-content-not-shape]],
[[e2b-voice-not-referee]], [[project-clue-gate-principle]], [[project-forms-packaging-not-mode]],
[[feedback-guesser-eval-explicit]], #2, #16.
