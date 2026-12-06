# Session 17 Handover — The guesser-eval loop (mimic-training feedback signal)

> **STATUS (2026-06-22): Step 0 PoC DONE — this handover's *build framing* is superseded.** Step 0 ran and corrected a core assumption: the leak is **player-relative (fame, not naming)**, and the metric is a **knowledge-stratified guesser spread (ceiling vs median)**, not a single guesser. For the build phase read [`session-18-guesser-eval-runner`](session-18-guesser-eval-runner.md) and [`session-17-guesser-eval-step0`](../dev-logs/sessions/session-17-guesser-eval-step0.md) **first**. The sections below remain accurate for the *why* (mimic-training rationale) but the calibration/leak framing predates the Step 0 correction — trust session-18 where they differ.

> **Seeded at S16 close, 2026-06-19.** A new direction, not a data/prompt tweak. The problem it solves: **we have no efficient feedback signal for improving the prompt/framework.** Every prior session judged "is this guessable?" by eyeball (hence the recurring #14 / #24 friction — scorer-novel ≠ user-extractable, strict tallies under-count). We can't fine-tune the on-device model, but we can **mimic training**: build an evaluation loop whose *loss signal* is "did a guesser identify the place?" and whose *gradient* is "the guesser's reasoning about why it couldn't." That gradient is what we hand-apply to the framework.

## The idea (user's framing)

> Run, against the generated results, a **guesser** that honestly tries to work out where Pip is — from the opener (+ clues) alone, like a real player, **no data lookup**. Use the outcome to feed back on what's causing failures and improve the framework. Either way it gives documented limitations.

So: Pip's opener (and clues, revealed one at a time) → a guesser LLM → `{guess, confidence, reasoning}` → scored against the ground-truth anchor. Aggregate over the S16-style batches / recorded games.

## Why this is the right lever now

- **It closes the #14 gap by making user-extraction measurable.** "Distinctive locale-coherent clue" (#9/#24) stops being a qualitative re-read and becomes a number: guess-correct rate.
- **It's a true feedback loop.** The guesser's wrong-answer *reasoning* ("seaside art town with a pottery and a Tate gallery — could be St Ives or a couple of others") names exactly what signal is missing or ambiguous. That's the iteration target — far more efficient than eyeballing 24 openers.
- **It produces a publishable metric regardless of whether it yields prompt wins** — "the A1 opener is solvable by a knowledgeable player in N clues X% of the time" is a direct Q1/Q3 answer.
- **It composes with the S16 finding.** S16 showed variety is bounded by article attraction-diversity; the guesser will show whether *guessability* has the same bound (e.g. does St Ives's repetitive day still solve reliably? does a multi-attraction anchor's variety help or hurt guessability?).

## Guesser choice — Claude primary, model-as-guesser as a comparison

- **Claude (hosted) is the sensible primary** (user's call). It's a fair proxy for the target user — a *knowledgeable, well-travelled player* — and gives an honest reasoned attempt. **Hard constraint: no data lookup / no web search** — it answers from the opener text + its own world knowledge only, like a player with no internet. (Precedent for hosted-in-the-loop: Probe 5i / Session 12.8 ran Claude via the Workbench.)
- **The on-device model as guesser** is a cheaper, fully-automated variant and a useful *comparison* (does the same model that wrote it recognise it?), but it's weaker and slightly circular — keep it secondary.
- **Calibration caveat — Claude is strong.** It will instantly recognise on-the-nose names ("York Minster" → York). So **distinguish two success modes** in scoring: *solved-by-triangulation* (inferred from described detail) vs *handed-the-answer* (a name in the text uniquely pins it). The second is the place-name-leak surface from the player's side — interesting in its own right (it tells us a "clue" is actually a giveaway), but it must not be counted as "the framework produced a guessable-by-skill opener." Report both.

## Metrics

Per opener, and per clue-round (reveal clues one at a time, re-ask):
- **opener-only guess** (correct? at what admin granularity — exact anchor / right city / right region / wrong).
- **clues-to-solve** distribution (how many lens clues until correct).
- **confidence** (self-reported) vs correctness — is the guesser well-calibrated?
- **failure-reason bucket** (qualitative, from the reasoning): *too generic* / *ambiguous between similar places* / *misleading detail* / *solved only via a leaked name* / *genuinely unsolvable*.

The failure-reason buckets are the deliverable that drives the next framework iteration.

## Step 0 — proof-of-concept (run FIRST, before any build)

Validate the loop and get a first guessability read on data we already have, before writing any runner. Decided at S16 close as the opening move of this session.

- **Input:** the S16 batch `docs/test-results/session-16-wikivoyage-openers-all-anchors-20260619-1600.json` — 8 anchors × 3 runs. Start with the **picked opener per anchor** (8 items; expand to all 24 if signal warrants).
- **Method:** for each opener, **spawn a fresh-context guesser** (an Agent given ONLY the opener text — it has none of the answer-bearing context, so no leakage) with the guesser prompt: *"You're a well-travelled player. From this note alone — no web lookup — where do you think this is? Give your best guess (place + country), your confidence, and the 1–2 specific details you keyed on."*
- **Score (by hand off the returned reasoning):** guess vs ground-truth anchor at region/city/exact granularity; **mark triangulation vs handed-the-answer** using the cited details (a uniquely-pinning name = handed); bucket the failures.
- **Output:** a small table (anchor → guess → correct? → keyed-on → triangulation/handed → failure-bucket) + a one-paragraph synthesis of the failure reasons. That synthesis is the first framework-iteration target **and** the evidence for whether/how to build the automated runner (options 1/2 below).
- **Scope:** opener-only (clues are the follow-on); fully offline; ~30 min. No code. Keep it AI-driven — the guesser sees only opener text, our scoring only grades guess-vs-truth.

This de-risks the whole thread: if fresh-context Claude solves most openers by triangulation, the loop is viable and we build the runner; if it can't, the failure buckets already tell us what to fix first.

## Implementation options (decide in the planning step)

The inputs already exist — S16 batch JSONs (`docs/test-results/session-16-…json`) and the S13b per-game recorder JSONs both carry verbatim openers + clue cells + ground-truth anchor.

1. **Offline eval over pulled JSON (recommended first cut).** A guesser prompt + scoring rubric run over a batch's openers. **Fresh context per item — the guesser must see only the opener text, never the anchor label, menu, or this conversation** (no answer leakage). Cheapest path to a first read.
   - *In-harness-session variant:* spawn a fresh-context guesser (e.g. an Agent given only the opener text) — clean because it has none of the answer-bearing context. Good for a proof-of-concept this session or next.
   - *Workbench/API variant:* paste openers into Claude with the guesser system prompt (Probe 5i shape). Manual but zero-build.
2. **On-device guesser pass (automated).** A new runner that feeds each recorded opener to the model under a guesser system prompt; fully offline, no hosted dependency. Secondary.

Keep it **AI-driven** ([[feedback-ai-driven-choices]]): no answer-key, no string-matching the anchor into the prompt; the guesser reasons, our code only scores guess-vs-truth (which *can* be a fuzzy name match, since that's grading an output, not making a semantic choice).

## Open design questions for the planning step

1. **Guess-match rule** — exact anchor vs city vs region; synonym handling ("UK"/"Britain", "St Ives"/"Cornwall"). The 13a `matchesGuess` + the S14-country-scope guess-match notes are starting points.
2. **Opener-only vs progressive-clue** — both, or start opener-only? Progressive needs the clue cells too (the recorder has them).
3. **Granularity scoring** — binary correct, or graded (region/city/exact)?
4. **Leak detection from the guesser side** — how to mark "solved via a handed name" vs triangulation (maybe ask the guesser to cite the 1–2 details it keyed on).
5. **Which corpus** — re-run a fresh batch, or evaluate the existing S16 batch first?
6. **Methodology principle** — if the loop reliably surfaces actionable failure reasons, it's a #25 candidate (an *evaluation* principle: substitute a guesser-judge for eyeballed user-extraction at small-model scale).

## Relationship to the roadmap

- Slots into [`post-14b-roadmap`](post-14b-roadmap.md) as a new thread (alongside B = V5 form-rotation, A = Q5 GPU latency). It is **upstream of efficient prompt/framework iteration** — once it exists, B and any future prompt work get a real fitness function instead of eyeballing.
- Directly serves Q1 (reliable narrative results) and Q3 (reliability ceiling) with a user-facing outcome metric the investigation has lacked.

## Read-first
- [`session-16-data-layer-rewrite`](../dev-logs/sessions/session-16-data-layer-rewrite.md) — the batch + variety finding this evaluates.
- [`session-12.8-claude-hosted-comparison`](session-12.8-claude-hosted-comparison.md) — the hosted-in-the-loop (Workbench) precedent.
- Methodology principles #9, #14, #24 (the user-extraction gap this instrument fills).
- `GameSession.matchesGuess` + the S13b recorder (`SessionRecorder.kt`) — the ground-truth + scoring starting points.
