# Idea — the yes/no "locate Pip" quiz as the help mechanic

> **Captured 2026-07-08, to feed a product-direction session (roadmap C).** Not a build plan — a
> self-contained design note so a fresh-context direction session inherits a crisp artifact, not a
> transcript ([[feedback-session-separation]]). It is a **guess-help mechanic** proposal: it early-answers
> the open refereeing question already carried by the graded-ladder plan
> ([`random-wikivoyage-location`](random-wikivoyage-location.md) → the eventual ladder), so weigh it
> there. Rests on the S41–S43 judgement axis (summarised below so this stands alone).

## The idea

Replace the fixed clue rounds with a **yes/no-only "where is Pip?" quiz.** After the opener is written,
give the model a **fresh context** holding only the Wikivoyage material it used + the rules of the game.
The user then interrogates Pip to locate the place, and **Pip answers yes/no only** (not the open-ended
questions that caused the S41/S42 problems). This merges the "ask Pip a question" round with a
20-Questions structure.

**Motivation (the real driver):** binary town-matching is too hard for a casual player — sharpened once
the game runs obscure/random places (S45 adversarial review: random obscure places on the still-binary
`matchesGuess` crater the casual win rate). A yes/no quiz is *progressive help* — a way to interrogate
your way toward the answer instead of being handed canned clues or a pass/fail.

## What it rests on (S41–S43 judgement axis — condensed)

- **S41** — constrained *open* Q&A is viable single-call, light-touch (location pre-filter + one grounded
  answer + a shrug nudge; the planned gate was the wrong mechanism).
- **S42** — open Q&A **dropped from the PoC**: E2B **cannot judge geography** (confabulates, plays along
  with any guess, argues when corrected → the verdict must be deterministic code, model only voices it
  [[e2b-voice-not-referee]]); and **open** Q&A **leaks the bare location by salience** ("is this the UK?"
  → "Yes, I was in Bristol" on turn 1).
- **S43** — the pure 20Q referee probe. E2B **can** referee **bounded category/property** yes/no (DIRECT +
  INFERENTIAL hold **~95% with RAG** even on unfamiliar entities — it reads the article's category and
  reasons from it). It **breaks** on **comparative/scale/temporal estimation** (coin-flip; RAG doesn't
  help / hurts) and **honest abstention** (RAG makes over-read confabulation worse). Game-safety: **7%
  confident-wrong "lie" rate** on obscure entities (0% on famous) — disqualifying where one wrong answer
  poisons the round.

## Why yes/no-only is *more* viable than the dropped open Q&A

1. **It dissolves the S42 salience leak.** The leak was an *open-question* failure — Pip volunteering the
   town. In a yes/no format, a "yes" to "is it in the UK?" **is the mechanic, not a giveaway** (the user
   still has to know/guess "UK"). The single biggest reason Q&A was dropped doesn't apply here.
2. **Fresh context + only the article = the clean-RAG regime S43 validated at ~95%.**
3. **Real places aren't S43's obscure regime.** The 7% lie rate was on obscure entities with comparative
   questions mixed in; the *famous* battery was 0 lies. Wikivoyage guide articles are real, structured,
   guessable places — closer to the famous end for the questions that matter.

## The risk (unchanged from S43) and the architecture that answers it

A location quiz *invites* the two classes E2B fails at — **comparative/geographic reasoning** ("further
south than Paris?", "bigger city than York?", "northern hemisphere?") — and a **confident-wrong yes/no is
worse than a weak clue** (it actively misleads a trusting user, and compounds over ~10–20 questions).

The winning shape is the S44 rule — **judgement is data; the model is the voice; compute what reduces to
computation.** Route by question type:

- **Geography / facts → deterministic, no model.** Country, continent, hemisphere, climate, coastal /
  landlocked, language, currency, island. Fetchable already: `prop=categories` gives country/region
  ground-truth (S45 exploration); a bundled country-facts asset gives climate / language / hemisphere /
  continent ([`location-data-api-options`](../notes/location-data-api-options.md)). These are the
  **highest-value locating questions *and* the ones the model is worst at** → pull them out of the model
  entirely. (Also sidesteps the two-sided grading crux from S45: it's a fact lookup, not "resolve where
  the user's concept is.")
- **Place-detail → bounded model reads the article** (seafood? mountains? a cathedral? a market?) — the
  DIRECT/INFERENTIAL ~95% band E2B genuinely does.
- **Comparative / reasoning → deterministic (haversine / latitude compare) or decline** — never let the
  model estimate size/distance/"further south."

Net: the model is left doing only the bounded checks it passed at ~95%; the disqualifying-lie risk is
concentrated where we compute the truth.

## Guardrails before any wiring (our discipline)

- **Probe-first, harness-first, kill-criterion driven** (like S43) — but with a **place-specific
  battery**, not the reused generic 20Q one: real Wikivoyage articles × the yes/no questions a locating
  player actually asks, RAG vs deterministic, measuring the **effective lie rate on the model-routed
  questions only**.
- **Deterministic backstop on the disqualifying class** — one confident-wrong answer on a
  country/hemisphere question poisons the round, so those must never touch the model.
- Persona rules from [[e2b-voice-not-referee]] still apply (confirm-on-correct; don't quiz the user back).

## What a direction session should decide

1. **Does this replace clues, complement them, or replace the graded ladder's "grade the guess" with
   "interrogate your way in"?** It's the sibling mechanic to the ladder — same refereeing question, opposite
   interaction (user drives with questions vs system grades a guess). Pick one, or sequence them.
2. **Is it worth a probe** (shares one measurement with the ladder's open refereeing question), or parked
   as a documented alternative?
3. **Scope** — PoC showcase mechanic, or product-app (v1.1) feature?

## Read-first

- [`random-wikivoyage-location`](random-wikivoyage-location.md) — the roadmap-C substrate + the ladder's
  open refereeing question this shares.
- Deliverable judgement axis: [`part-2-breakpoint-map`](../deliverable/archive/part-2-breakpoint-map.md) ("The
  judgement axis"), the S44 fold-in.
- Sessions: [`session-41-live-qa-spike`](../dev-logs/sessions/session-41-live-qa-spike.md),
  [`session-42-qa-dropped-clue-opener-fixes`](../dev-logs/sessions/session-42-qa-dropped-clue-opener-fixes.md),
  [`session-43-twentyq-breakpoint`](../dev-logs/sessions/session-43-twentyq-breakpoint.md).
- Memory: [[e2b-voice-not-referee]], [[project-clue-gate-principle]], [[feedback-answer-leak-definition]],
  [[feedback-dont-curate-anchors]]; principles #2 (constrained RAG), #20 (structure-substitutes-reasoning),
  #23 (measure-first).
