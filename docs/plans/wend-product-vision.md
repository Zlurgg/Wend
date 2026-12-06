# Wend — product vision (the full game)

> **Written 2026-07-08. A Track-B product-design doc, not a research deliverable.** This is the
> convergence point for two sessions that turned out to be working the same thing from different ends:
> **(a)** this session — a strategic reframing of the end-game game shape (map-pin, images-as-clue,
> "what gave it away", the two-track split), prompted by comparing an external "ScoutAI" geo-guessing
> blueprint against Wend; and **(b)** the parallel **random-Wikivoyage-location** session (build +
> playtest of `random-wikivoyage-location.md`), whose live finding — *random obscure places are hard
> to guess* — is exactly the problem this vision resolves. Read this alongside that session's playtest
> notes; they are two halves of one design.
>
> This doc says *what game we build with the investigation's lessons, and why*. It is the sibling of
> the research deliverable ([`deliverable/`](../deliverable/) Parts 1–3, the breakpoint map). The
> research doc says *what's possible on-device and where it breaks*; this doc turns those lessons into
> a product.

## The two tracks (and why the code is separate)

The project has always been two things running in one repo:

1. **The research / dev investigation** — on-device vs off-device model limits, the methodology, the
   breakpoint map, the judgement axis. Largely *done* (deliverable Parts 1–3; S44 folded in the
   judgement axis). This codebase is its **bench**.
2. **The product — Wend the app** — the portfolio piece the research demos.

CLAUDE.md already commits to the split: *"research/dev piece, then crystallise into planning docs that
seed a **new** product… the future product inherits the methodology and the lessons, **not the
code**."* This repo is spikes — no product conventions, styles, or architecture. **The real Wend is a
clean, separate build**, and this doc is one of the planning docs that seeds it. Nothing here is a
request to refactor the bench; it's the target the clean build aims at.

**The portfolio narrative that makes this strong:** the game mechanic is *derived from* the on-device
limitation, not bolted on. The investigation found the small model **cannot referee** a guess (S42/S43
judgement axis) → so the product makes the verdict **deterministic geometry** (a map pin + distance),
and the model does only what it's measured to be good at: *voice*. The design is the research,
applied.

## The core loop (end to end)

1. **Pip goes somewhere** — a curated anchor *or* a random worldwide Wikivoyage location
   (`random-wikivoyage-location.md`).
2. **You read the opener** — appetite × form, progressive paragraph-by-paragraph reveal (S39/S40).
3. **You drop a pin on a map** — distance to the true location + a score. *No naming, no hard fail,
   always playable.*
4. **Stuck? Ask for clues** — the 4-lens set (FORAGER / ARCHITECT / TRANSIT / LINGUIST, S37) and/or a
   **postcard image** (below); each clue spends score — clues as currency.
5. **Final guess / give up → reveal** — the place name, **Commons photos of the place**, and a
   **"what gave it away"** breakdown (what located it, what you missed).
6. **Scoring & progression** — distance-based (Haversine), clue budget, optionally streaks /
   collection / persona unlocks.

Every verdict in that loop is deterministic geometry; the model is **only ever a voice** (opener,
clues, explanation). That's the breakpoint map's *"compute the verdict, let the model phrase it"*
turned into a product.

## The keystone — the map pin dissolves the referee problem

This is the load-bearing decision, and it resolves the deepest open tension in the whole project.

- The judgement-axis arc (S42→S43→S44, [[e2b-voice-not-referee]]) landed on: **E2B cannot referee a
  guess; the verdict must be deterministic code, the model only voices it.**
- S45 then spent real effort reconciling *"the user wants to try letting the model referee"* against
  that wall, and surfaced the genuine crux: grading is **two-sided** — even grounding the *answer*
  (Kyoto→Japan) doesn't help the model resolve *where the user's guess is* ("Manchester"→UK), which is
  parametric geography on the guess side — the exact S42 danger zone.

**The map pin deletes all of it.** The guess *is* a coordinate; the answer *is* a coordinate (anchors
carry `lat/lng`; random Wikivoyage articles expose coordinates via the same fetch, `prop=coordinates`).
The verdict is **Haversine on two points** — pure geometry, zero model, the most deterministic possible
verdict. Consequences:

- **The model-as-referee probe (S45) is off the critical path.** You don't need the model to judge if
  distance is geometry. (It could stay an *optional* flourish, not a dependency.)
- **`GuessMatching.kt` and its whole complexity go away** — no synonym lists, no two-sided guess
  resolution, no binary town-matching.
- **It cures the paralysis and the random-location hard-fail** (the parallel session's live problem).
  Naming a random obscure place is a *binary* skill — you either know it or you're stuck. A pin turns
  *"I don't know"* into *"pin the Mediterranean, score 847 km off."* A thin opener that only conveys
  "somewhere warm and Latin" is **still playable and still satisfying**. The random-location finding —
  *hard to guess* — was predicted (S45: "low casual win rate until the ladder lands, not a bug"); the
  pin is the actual fix, not more opener tuning.

**Roadmap consequence: the map pin is core-v1, and it replaces the graded ladder.** S45's
country→region→town ladder was the *no-map substitute for continuous closeness*. With a map, **distance
IS the closeness**, continuously — so the ladder collapses into, at most, a **readable scoring overlay**
(band the distance into "right country / right region / bullseye" for friendly feedback). Design the
bands so they *derive from* distance rather than needing separate ground-truth. Historically the
map-picker was parked as "post-v1, needs a map SDK" — that prioritisation was wrong; it's load-bearing.

## Images — a graded clue tier and part of Pip's postcard, not reveal-only

Earlier framing ("a photo of York gives it away, so images are reveal-only") was a **binary-naming-era
reflex** and is corrected here.

- **Leaks are fame-relative** ([[feedback-answer-leak-definition]]) — and that applies to images too. A
  Commons photo of a narrow timber-framed street says "old English city," not "York," to a casual
  player: a **clue**, like a named-but-obscure feature. Only a *world-famous* shot (Eiffel Tower,
  Sydney Opera House) is a giveaway; a tannery dye-pit, a fishing harbour, a tram, a doorway, a market
  stall is not.
- **The map pin makes images safer than the text case.** Under binary naming a recognisable image =
  instant win = broken. Under distance scoring it's *graded*: an expert who recognises the place and
  pins it well **earned** that score with knowledge (the game working, not cheating); a casual player
  gets "England," pins the UK, scores partial. The pin absorbs the leak risk and makes the image a
  graded clue, exactly as it does for the opener.
- **The narrative point is the strongest.** Pip really goes and writes a *postcard* — and a postcard
  has a picture. *"Here's the view from where I sat"* is in-conceit and deepens the "Pip really went"
  fiction. Images belong in the *narrative/clue* flow, not only the payoff screen.
- **The player does the seeing, not a model.** We *show a curated photo to interpret* — we do **not**
  run a vision model on a panorama to generate clues. That is the key line that keeps Wend clear of
  both GeoGuessr *and* the B-tier vision cost: the image is a clue the **human** decodes, at zero model
  cost. (Vision-analysis-of-a-panorama-as-the-mechanic was deliberately avoided — GeoGuessr exists.)

**Two levers this opens:**

1. **Crop is a giveaway dial.** Even a hero shot becomes a graded clue if cropped to a detail (a sign,
   a texture, a rooftop line), with more of the frame revealed as a progressive/postcard element or a
   budgeted "look closer" clue. Tight crop = strong-but-not-giveaway; full frame = reveal. Any image
   is usable at a chosen difficulty.
2. **Images as budgeted clues / progressive postcard reveal** — parallel to the lens clues and the S40
   progressive opener reveal.

**Free, from the API we already hit** (S38 research): lead image via `prop=pageimages`; all images via
`prop=images` → `prop=imageinfo&iiprop=extmetadata` for URLs **+ per-image author/license/attribution**
(Wikimedia Commons). The only cost is a **per-image attribution UI** (each file is separately licensed
— CC BY / CC BY-SA / PD).

**Open design question (for the clean build, not solved here):** *which* images are clue-safe vs
giveaway is a **semantic judgment** — and per [[feedback-ai-driven-choices]] that's the model's call
(rank an article's images by giveaway-level), not a hardcoded filter. A Wikivoyage article's image set
is mixed (lead = often iconic; body = more clue-shaped). Options to weigh: model-ranked, crop-based, or
a difficulty tier that simply accepts the risk. Flagged, not decided.

## "What gave it away" — one idea, two uses

- **As a product feature:** a reveal-screen narration — *"you had southern Europe from the
  architecture, but the coast pointed further south than Rome."* Safe for E2B: it's handed the answer +
  the clues and merely *voices the connection* — the good side of the judgement axis (voice, not
  refereeing).
- **As a RAG / opener-quality instrument (the reframe that matters):** run as a spike it measures
  **opener/clue locating-density** — it *is* the guesser-eval loop (thread E, [[project-guesser-eval-loop]],
  #25) seen from the other end:
  - **Guesser-eval** (no answer): can a fresh reader *locate* this from the opener? → does signal exist?
  - **"What gave it away"** (with answer): given the truth, can the model *point to* anything in the
    opener that locates it? → the same gap, cheaper, and it produces the product feature as a
    by-product.

  This targets the exact problem the parallel session is hitting — **openers that are vague and carry
  no locating signal** — and turns "the opener feels unhelpful" into a number to tune the RAG against.
  It's the honest fix for opener *quality*, distinct from the map pin (which makes thin openers
  *playable*, not *good*). You want both: **the pin makes it function; the instrument makes it worth
  playing.**

**Caveat for the random-location session:** don't block that spike on winnability. It measures *does a
random pull resolve rich, guessable-in-principle, varied, clued?* — not *can a casual win?*. The
hard-to-guess result is expected; the fix lives in the guess mechanic (pin) + the opener instrument,
both separate work. Let it close on its own terms.

## What this reshapes (roadmap deltas)

- **Map pin → core-v1.** Was parked as post-v1 stretch; it's load-bearing (it dissolves refereeing +
  paralysis + random-location hard-fail).
- **Graded ladder (S45 step 2b) → downgraded** to a distance-derived scoring overlay, or dropped. It
  was the no-map substitute; the map supersedes it.
- **Model-as-referee probe → off the critical path** (optional flourish, not a dependency).
- **`GuessMatching.kt` → removed** in the product (distance replaces name-matching).
- **"What gave it away" / guesser-eval → its own spike** — the opener-RAG-quality instrument.
- **Images → clue tier + postcard**, not reveal-only.

## What stays vs what's rebuilt clean

- **Stays (the lessons, ported):** constrained-RAG menu, appetite × form opener, the 4-lens clue set,
  progressive reveal, honest-failure hygiene, the Wikivoyage data layer, the evaluation instrument,
  the "compute the verdict / model is voice" discipline. These are the transferable core (Part 1).
- **Rebuilt clean (Track B, a separate codebase):** the app itself — product architecture, conventions,
  the map/pin UI, scoring, progression, image + attribution UI. This repo's spike code is not its base.

## Open design questions (parked, for the clean build)

1. **Image clue-safety selection** — model-ranked vs crop-based vs difficulty-tiered (above).
2. **Curated vs random anchor mix** — curated for onboarding/daily, random for open play; where's the
   line, and does difficulty pick between them?
3. **Difficulty model** — clue budget, crop tightness, and famous-vs-obscure anchor selection are all
   difficulty dials; how do they compose? **A text-redaction "blur" dial belongs here too (S47 idea):**
   locate the answer-word (the town / a town-name-bearing feature) in the opener + clues and redact its
   letters, with an opt-in "uncover" the player can spend. It's the *text* analogue of "crop is a
   giveaway dial" for images — and it's only safe *because* of the map pin: under distance scoring a
   named place-word isn't a hard answer (you still must locate it), so redaction is a difficulty
   flourish, not a leak fix. This is also why the S47 leak call is **leave named features as-is**
   (defer to the pin) — the blur is the optional harder mode layered on top, not a reason to strip
   signal from the text.
4. **Progression / gamification** — streaks, country-collection, persona unlocks (note: the internal
   appetite crew is hidden authoring; *user-facing* collectible personas would be a separate, additive
   layer — [[project-persona-voice-only]]).
5. **Production data posture** — Wikivoyage public API is fine for a PoC; a commercial ship needs
   Wikimedia Enterprise + CC BY-SA attribution/share-alike, plus per-image Commons attribution
   (S38 checklist in `android-showcase-poc.md`).

## Convergence note

This doc is the merge target for the random-location session. That session's contribution is the live
playtest evidence — *random pulls resolve rich/varied but are hard to win under binary naming* — which
is the empirical case **for** the map pin and the opener-quality instrument described here. When the two
are read together: the data says "binary naming on random worldwide places doesn't work," and the
vision says "that's why the verdict becomes a pin + distance, and why we measure and lift opener
locating-density." Same problem, two ends.
