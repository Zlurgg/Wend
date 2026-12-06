# Session 50 handover — write the Track-B clean-build plan

> **Planning session, no code ([[feedback-session-separation]]).** The E2B bench work has reached a
> natural close: the itinerary content pivot is validated (S47) and the opener is finalised (S48–49,
> ROTATE-v2 sense-lens wired as default). The next move — long agreed as "Track B" — is to **plan the
> clean, separate product build** the bench seeds. This session **writes that plan**; it does not build.
> Read first: this handover, then [`wend-product-vision.md`](../plans/wend-product-vision.md) (Track B),
> the S49 dev-log entry, and CLAUDE.md's two-track framing.

## The two tracks (don't blur them)

- **This repo = the bench.** An E2B research artefact. Everything here is tuned to one small on-device
  model's failure modes. Keep it; don't gut it.
- **The product = a clean, separate build**, seeded by planning docs (this is the deliverable shape,
  acknowledged S13.3). It **inherits the principles + the validated design, not the code.**

## The load-bearing principle this plan must encode (S49, user-surfaced)

**Separate the portable core from the model-adaptation layer.** This session's sense-lens work made it
concrete: a large fraction of the bench's opener code is *E2B-compensation scaffolding* that a bigger
model (the product target — PCC/AFM) needs **none of**, and it's currently entangled with the general
pipeline. The clean build must keep them apart so swapping the model = **deleting a layer, not
untangling one**.

**Portable core (model-agnostic — transfers to any tier):**
- The data layer: random Wikivoyage place selection, article resolution, structured-listing distill,
  `PlaceContext` (Wikidata P17→P37 country/language), Commons postcard image, the eateries/get-around
  reserve.
- The pipeline shape: fetch place → context → stops/reserve → **generate** → leak-pick → present.
- The game loop: opener → guess → clue/hint → reveal; **the map-pin + Haversine guess mechanic** (see
  product-vision — distance IS closeness; the model never referees; `GuessMatching.kt` is removed; the
  graded ladder is a distance-derived scoring overlay).
- The evaluation instruments: the recorder, the batch runner, the guesser-eval.
- The **methodology** findings (these are the deliverable): constrained-RAG name-first; *judgement is
  data, the model is the voice*; **the model is the voice, but you can pick/weight which of its
  voices** (the S49 sense-lens finding, register edition).

**E2B model-adaptation layer (swappable — sheds on a bigger model):**
- The sense-lens ROTATE-v2 register knob; the touch/gesture reflex (which the layer would suppress if
  we chose to — we decided *not* to on E2B); appetite × form; the form shapes; the two-stage
  planner/writer gating; the multi-candidate + leak-pick machinery; the various `#16`-driven prompt
  conditions. **All of it compensates for E2B's single-register, low-reasoning default** — S33's AFM
  gate showed the bigger model needs none of it (0 gesture tic, fixes the floors).

The plan should propose a **concrete module boundary** (e.g. a `RegisterAdapter` / prompt-scaffolding
interface the generate step calls, with an `E2BAdapter` impl now and a `PccAdapter`/`no-op` impl later)
so the product's general pipeline is written once and the model layer is pluggable — the "one-line
model swap" S33 promised, made real at the code boundary too.

## Where the CLUE work sits (the user's S49 question — answered)

**After Track-B, in the clean build, using the finalised opener as the base — not a separate E2B
tuning pass.** Reasoning:

1. The opener work's transferable lessons **already apply to clues** — the S37 clue set was *reserve-
   grounded, name-first* (constrained-RAG #2), which is the same discipline the opener's agency finding
   restated. So the clue prompts don't need re-discovering; they need **reconciling** with (a) the
   itinerary pipeline (S46–49 changed the opener + added `PlaceContext`/eateries/get-around — the clue
   lenses consume the same reserve) and (b) the **map-pin role** (with distance-as-closeness, clues
   become *hints that narrow location*, and the model-as-referee is off the critical path — so clue
   design is downstream of the product-vision guess mechanic, not the old binary-match one).
2. Clues share the opener's **data layer + model-adaptation layer**, so they should be built on the
   **same clean architecture** — the opener is built first (it's the proven, finalised piece and it
   establishes the portable-core/adapter split), then **clues are the next component in the same clean
   build, reusing that architecture**, not a bolt-on. The sense-lens register knob is opener-specific
   (multi-stop narrative); a single-observation clue doesn't have the register-sameness problem, so the
   clue adapter is lighter — but it lives in the same layer.
3. So the sequence is: **Track-B plan (architecture) → clean-build the opener on it (proves the split)
   → clues as the next component on the same base**, reconciled to the itinerary pipeline + map-pin.
   Clue *tuning* is its own read pass (guesser-eval, explicit-only [[feedback-guesser-eval-explicit]]),
   but it inherits the pattern rather than re-litigating it.

Record this in the Track-B plan as an explicit component + sequencing, so it isn't re-decided.

## What the plan should cover (scope checklist)

- The portable-core / model-adapter boundary (above) — the spine.
- The **map-pin guess mechanic** as core-v1 (from product-vision): map pin + Haversine, distance-band
  scoring overlay (right-country / right-region / bullseye), `GuessMatching.kt` removed, model-as-
  referee off the critical path.
- The opener = the validated itinerary pipeline (S47) + ROTATE-v2 (as the E2B adapter's opener
  register), with country/language/image.
- Clues = next component on the same base (above), reconciled to the map-pin role.
- The random-worldwide substrate (S46) as the anchor source.
- What to **carry vs drop** from the bench (an explicit inventory: portable core carries; the E2B
  adaptation layer is re-implemented behind the adapter interface, not copied verbatim).
- The model target + platform question (PCC/AFM entitlement status; the adapter makes the build
  model-agnostic so it isn't blocked on the grant — build against E2B-adapter now, flip later).
- Production hygiene deferred to its own later phase (Wikivoyage Enterprise + CC BY-SA, onboarding,
  store assets — per `wend-v1.md`, not this plan).

## What this session is NOT

- Not building anything (planning only).
- Not re-tuning E2B (the opener is finalised; further E2B squeezing is bench-polishing the product
  model erases — S49 close).
- Not the deliverable write-up (Parts 1–3 exist; a later fold-in session adds the S48–49 register
  finding + the judgement axis is already in).

## State at pickup (all committed)

- Opener finalised: itinerary pipeline + ROTATE-v2 sense-lens (`GameSession.senseLens = ROTATE`).
  De-tic reverted, RegisterBreak spike removed, `BATCH_COUNT = 20`. Tests + `assembleDebug` +
  `installDebug` green.
- S48–49 arc: [`session-49-sense-lens-finalise`](../dev-logs/sessions/session-49-sense-lens-finalise.md);
  reads `docs/test-results/session-49-sense-lens/` (gitignored).
- Product-vision (the map-pin pivot + Track A/B split): [`wend-product-vision.md`](../plans/wend-product-vision.md).
- The itinerary spike plan (backlog done): [`itinerary-opener-spike.md`](../plans/itinerary-opener-spike.md).

See [[feedback-session-separation]], [[feedback-ai-driven-choices]], [[feedback-judge-content-not-shape]],
[[e2b-voice-not-referee]], [[project-clue-gate-principle]], [[project-forms-packaging-not-mode]],
[[feedback-guesser-eval-explicit]], #2, #16.
