# Small on-device LLMs for narrative products — a methodology

> **Deliverable, Part 1 of 3.** The reusable process distilled from the Wend
> investigation (18 sessions, Gemma 3 1B → Gemma 4 E2B on Android via LiteRT-LM).
> Parts 2 (breakpoint map) and 3 (future-product planning) build on this.
> Companion canonical reference: [`methodology-principles.md`](../notes/methodology-principles.md)
> (the 24 numbered principles, cited here by `#N`). Technical/how-to material:
> [`on-device-ai-notes.md`](../notes/on-device-ai-notes.md).
>
> Voice: straight technical reference (the narrative dev-log writeup is a separate
> artifact). Audience: mobile / KMP / indie devs evaluating a small on-device LLM
> for a feature that produces text a user then reads, guesses from, or acts on.

## What this answers

*Can you build a reliable narrative feature on a self-bundled ~1–2B on-device LLM,
and if so, how?* The short answer the investigation reached: **yes, but the model
is the least important part of the system.** The reliability comes from the
*framework* you wrap around it — retrieval, sampling, selection, staged prompting,
and an evaluation instrument that doesn't lie to you. This document is that
framework, generalised off Wend (a "read a writeup, guess where the character
went" game) into a process that transfers to any narrative subtask.

The single most important reframe: **a small model is a narrator, not a knowledge
source, and not a reasoner.** Every pattern below is a way of supplying — from
outside the model — the facts, the variety, the structure, and the judgement that a
larger model would supply from within. (Stated as principle #20: *the on-device
framework substitutes structure for reasoning.*)

## The problem class this applies to

Use this methodology when **all** of these hold:
- The output is **narrative text** (prose, a writeup, a description), not a
  classification or a structured extraction.
- The text is **consumed by a downstream task** — a user reads it, guesses from it,
  decides from it. (If prose quality is the end in itself, the bar is different; see
  #9.)
- You want it **on-device** for a real reason — privacy (user data stays local),
  offline capability, or per-call cost. (Distinguish *user-data-locality*, which is
  usually the load-bearing constraint, from *everything-locality*; see Part 2.)
- The model is **small** (~1–4B). At this scale the failure modes below are the
  binding constraints; a hosted frontier model dissolves most of them (Part 2's Q4).

## The process nucleus

Eight steps, each earned against a measured failure. This is the spine; the
sections after it are the levers and instruments that make each step work.

1. **Identify the narrative subtask and the world-knowledge it secretly needs.**
   Wend's opener "writes about a day out" — which silently requires knowing what's
   actually *in* a place. Name that hidden knowledge requirement explicitly; it's
   what step 2 replaces.

2. **Replace "ask the model for facts" with "retrieve real facts, hand them over as
   a constrained menu."** (#2 — *constrained RAG > free generation.*) The model
   picks from a list and narrates; it never has to *know* what exists. This removes
   the world-knowledge requirement entirely and is the difference between a model
   that hallucinates plausible-but-wrong places and one that can't. In Wend this
   evolved from OSM/Overpass features to a richer Wikivoyage-derived menu (Part 2's
   C lever) — but the pattern is invariant: **ground-truth retrieval is your job;
   narration is the model's.**

3. **Generate N candidates with explicitly varied sampling — never the framework
   default.** (#1, #7.) LiteRT-LM 0.12.0 runs *greedy* (temperature 0, byte-identical
   output) when you don't supply a `SamplerConfig` — and no tutorial flags this. Set
   it explicitly and vary the seed per call. Without N≥3 selection, ~8% of Gemma 3 1B
   outputs are catastrophic loops; with it, the user-visible loop rate goes toward
   zero. This is the single most important *architectural* lever.

4. **Score every candidate against a deterministic rubric, then pick the best.**
   Length band, menu-grounding (does it mention something from the menu?), loop
   detection — and crucially **character-level sub-token loop checks, not just
   whitespace-tokenized n-grams** (#5: a hyphen-glued `-mura` loop repeated 1,243×
   and the n-gram check reported `loop_detected=false`). Pick by multi-criterion
   tiebreak.

5. **Post-process the winner deterministically.** Regex strips, sentence-boundary
   trims, a sanity cap. Cheap insurance on top of selection.

6. **Log every rejection with structured reasons** so the rubric tunes over time and
   you can stratify failures.

7. **Stratify failure rates per input context, not just per model.** (#6 — *failure
   modes are anchor-correlated.*) Cambridge attracts English-token loops; Kawaguchiko
   attracts sub-token loops on transliterated suffixes; Venice over-writes. A global
   failure rate hides input-correlated ones. Measure per-anchor / per-context.

8. **Treat the framework as a higher leverage point than the prompt.** (#3 — *the
   sanity-check framework matters more than the prompt at small scale.*) A simple
   scorer + multi-criterion picker + deterministic post-processor recovers more
   user-visible quality than ~3 sessions of prompt iteration. **Build the instrument
   before tuning the input.**

## The leverage hierarchy — four levers, ranked

At small-model scale the levers are not interchangeable. Ranked by leverage and
mapped to the layer they act on:

1. **The framework (output + retrieval layer)** — #3. Selection (#1) and
   constrained-RAG (#2) live here. Highest leverage. Build it first.

2. **Variance + selection (sampler layer)** — #1, #7. Three *distinct* sub-axes,
   often conflated:
   - **Sampler variance** (Pattern N, varied seed) handles *loops, length, and
     per-call token choice* — but it does **not** move attractors.
   - **Input variance** (different message shapes, different attention-domains) moves
     *attractors* but does not dissolve them.
   - **Direct suppression** (a system-instruction clause) *dissolves* a named
     attractor.
   Knowing which sub-axis a problem needs is the difference between fixing it and
   spinning. (Probes 1c/1d/4 established the split.)

3. **Constrained RAG (prompt-input layer)** — #2. Covered in the nucleus; restated
   here because it's a lever you reach for whenever the model is inventing facts.

4. **Direct prompt suppression (system-instruction layer)** — #10. Naming an
   attractor ("Do not describe the air or the atmosphere as a subject of its own")
   *dissolves* it (Wend: `air/atmosphere` from ≥70%-per-persona to 6% on the first
   try). The cost is **redirect, not eliminate** — the residual pool relocates to the
   next unnamed attractor (`metal/stone` rose to fill the gap). So: *the
   prompt-designer chooses which attractor lives in the output, but cannot drain the
   pool.* The pool's *existence* is family-deep; its *contents* are prompt-controllable.

**The reflex-pool finding underneath all four:** at ≤~2B scale, prompt elements
crystallise into a residual *reflex pool* — recurring lexical, positional, and
structural tics. Lexical and positional reflexes dissolve under direct suppression
(lever 4); **structural reflexes (e.g. menu-walking, the day's stock-beat armature)
are model-default and survive bare prompts** — they need architectural levers (next
section) or a different model entirely. A practical corollary (#16): **never list
concrete examples in a prompt** unless you want exactly those words in the output —
the model treats example words as approved vocabulary and defaults to the most
generic ones ("stucco" appeared in 8/8 outputs including locales where it makes no
sense; the "exotic" examples in the same list appeared 0/8). Use **aspect prompts**
("words that fit the place"), or **conditions** ("if the writing is in another
language, write the exact characters you see") — conditions name what enumeration
cannot (#16 refinement).

## The evaluation-hygiene backbone

The most expensive small-model mistakes are *measurement* mistakes — reading noise
as signal and committing to it. Three principles guard against this; together they
are the backbone (#14 + #23 + #24), with a fourth emerging (#25).

- **#14 — Scorer-novel ≠ user-extractable.** A scorer signal (novelty, no-leak,
  coherence) is necessary but not sufficient. Wend's Walker clue scored "novel" while
  producing "I walked on pavement" — true and useless as a guess clue. The fix is a
  sharper *prompt directive* (demand culturally-anchored specifics), not a smarter
  detector. When output feeds a downstream task, **keep a qualitative read of "would
  the user actually extract value from this?" load-bearing.**

- **#23 — Single-seed comparisons can't attribute output differences to the prompt.**
  At temperature 0.8, a single output is one sample from a wide distribution;
  within-distribution variance is comparable to between-prompt variance. A prompt
  rewrite that looked like "7 wins / 8 regressions" on one seed turned out, under seed
  rotation, to be **0/7 wins survived; only 5/8 regressions were real** — the rest was
  sampler roll. **Never commit a prompt change on N=1 evidence;** N≥2 seeds minimum,
  3 for cells that look like wins or regressions.

- **#24 — Strict substring tallies under-count framework-lever success.** Pinning on
  the baseline's *exact* word ("did the new framework also produce 'scone'?")
  under-counts a lever that reaches the same *category* through different
  *vocabulary* ("Victoria sandwich" — equally British, scored MISSED by substring,
  STRONG by re-read). The framework's win condition is "distinctive locale-coherent
  clue," not "same word as baseline."

  All three say the same thing: **read automatic tallies as hypothesis-generating,
  not decisive; the qualitative re-read across N≥3 candidates is the load-bearing
  signal.** Build the per-cell qualitative panel into the tool from the start; the
  strict tally is a navigation aid, not the verdict.

- **#25 (candidate) — Substitute a knowledge-stratified guesser spread for eyeballed
  user-extraction.** The cleanest way to measure "is this output useful to the
  downstream task" is to *run the downstream task* — for Wend, run no-lookup guessers
  at two knowledge levels (an omniscient *ceiling* and a casual *median* player) and
  read the **spread**. An all-knowing judge returns a flat 100% and can't separate a
  giveaway from a clue; the *gap between knowledge levels* is what distinguishes them.
  This closes #14's gap by making user-extraction measurable. (Pending corroboration
  on a second corpus before promotion to a numbered principle — per #23.)

## The architectural patterns

These are the structural moves that handle what the prompt and sampler can't — the
*structural* reflexes and the small model's missing reasoning.

- **Two-stage opener: planner → writer** (#17). Stage 1 picks 3–5 menu items from the
  full menu; stage 2 narrates *only those*. The writer literally cannot fabricate
  items it never saw, so pure fabrication becomes structurally impossible — which in
  turn lets you *delete* the "do not invent places" prompt constraint and trust the
  model's locale prior for richer contextual expansion. (General pattern: **every
  architecture change, sweep the prompt for constraints earned against the old
  architecture's failure surface and drop the now-redundant ones.**)

- **Lens-viability gate** (#18). Before generating a focused output (a "clue"), ask
  the model a yes/no viability question ("Is there a food or drink the character could
  try from what's around?") and skip the lens if no. This extends constrained-RAG to
  the generation layer: **the model is also a viability judge, not a deterministic
  rules engine** — you don't need a hand-maintained affinity table; the model is the
  affinity table. Drives UI naturally (offer only viable affordances; the user never
  sees an empty response).

- **Judgement is data; the model is the voice — compute open-ended verdicts, don't ask
  for them** (S41–S43). Constrained-RAG (#2) extends past *facts* to *verdicts*. This
  refines the viability gate above: the gate works because it is a *bounded* judgement
  (is there a food here? — yes/no over the menu in hand), and the model is also a
  reliable *voice* for a verdict handed to it (free-form Q&A grounded on retrieved
  material is honest single-call at E2B — the constraint substitutes for the reasoning a
  gate would need). But the model is **not** a reliable *source* of an open-ended
  verdict: asked to judge how close a guess is, an arbitrary comparison ("bigger than a
  car?"), or whether to abstain over an unbounded claim, E2B confabulates confidently and
  inconsistently — and grounding *worsens* abstention (the retrieved text licenses
  over-reading onto things it doesn't state). **Compute what you can — guess-match,
  haversine closeness, category lookup — and let the model phrase it; reserve the model
  for narration and bounded judgement.** The dividing line (reducible-to-computation vs
  irreducibly-open-ended reasoning) is where refereeing becomes a move-up-a-tier trigger
  ([the judgement](#the-judgement-the-model-narrates-code-referees-the-player-derives)).

- **Purpose-framing the prompt** (#19). Tell the model what the output is *for*
  ("someone will try to recognise where you are from the details alone") without
  breaking the fourth wall in the output. This steers output mode toward
  distinctive, extractable detail independently of the content directives — a
  separate lever from "what to look at." It's the opener-level application of #9
  (design for what the user extracts).

- **Separate-task system instructions, shared voice** (#13). When one persona must
  produce two structurally different outputs (a long writeup and a one-sentence
  answer), sharing the system instruction misfires — the model reads the short task
  through the long task's shape directives. **Give one persona two system
  instructions when it must do two structurally different jobs;** keep the voice
  clauses in both.

- **Persona-as-domain bites IFF orthogonal to the model's active output mode in that
  turn** (#4, #12). Voice-coded personas collapse to one register at ~1B. But
  *attention-domain* personas ("notice people" / "notice textures") bite at E2B — *if*
  the domain contrasts against the model's default for that turn. The same domain
  ("movement/distance") is a dead lever at opener time (the default IS chronological
  walking) and a strong lever at clue time (the default is now question-answering).
  **Audit the task framing, not just the persona content.**

- **Scorer measures; the prompt enforces** (#22). Once the levers above are in place,
  framework-side *content-string* gates (banned-phrase lists, incoherence blocklists)
  can be demoted to logged observations — the prompt already enforces. Keep
  *structural* detectors (loop, length, menu-mention) enforcing; they catch shape
  failures no prompt absorbs. Two traps this avoids: **hardcoded allowlists scale into
  walls** (make the metric pure-structural and let the qualitative read filter false
  positives), and **asymmetric measurement is a methodology bug** (if you can't write
  the check for every input, don't write it for any — partial coverage silently
  compares different metrics across cells).

## The feed and the judgement

> Kept from Part 2 (the C axis and the judgement axis, S20/S44) and refreshed at S196; the rest of Part 2 is
> [archived](archive/part-2-breakpoint-map.md). Both are independent of which model runs. The rest of this Part is
> refreshed separately.

### The feed: what the model is given, and in what order

- **Fetch the place at game time.** Only a place name or coordinate leaves the device. A Wikivoyage article as the
  primary source gave rich, named stops over 8 anchors × 3 runs with 0 errors
  ([S16](../dev-logs/sessions/session-16-data-layer-rewrite.md); first tried in
  [S14a](../dev-logs/sessions/session-14a-path-c-enrichment-spike.md)).
- **The recognisable thing is usually not in the listings; fetch it separately.** Only 22% of fed listings (85 of 388)
  resolved to a Wikidata item, while 20 of 20 anchors had one within 15 km: Yangon's menu held a Ferris wheel and
  missed Shwedagon Pagoda, 200 m away ([S85](../dev-logs/sessions/session-85-the-pin-is-not-in-the-menu.md)). Fed
  first in the message, a single near-pin was named on 5 of 7 anchors and per-category pins on 6 of 8, against 19% for
  an ordinary listing, and one query per category returned visitable places where a single ranked pool returned counties and an airline
  ([S88 §5–§6](../dev-logs/sessions/session-88-the-channel-works.md)).
- **Check that the channel is used before refining it.** Two sessions went into ranking which landmark to fetch before
  anyone checked whether a fed landmark reached the opener ([S88 §4](../dev-logs/sessions/session-88-the-channel-works.md)).
- **The order of the feed plans the day.** 28 of 51 named stops sat in the first three slots
  ([S163 §3](../dev-logs/sessions/session-163-the-route-probe-and-the-distance-arm.md)). On Apple, a shuffled feed's plan
  was exactly the top three lines in 7 of 12, and the last slot was picked 0 times in 36
  ([S169 §2](../dev-logs/sessions/session-169-the-order-plans-the-day.md)). Order is a lever with a price: re-ordering
  the feed by distance band kept routes local but cut openers naming a near-pin from 12 to 8, and the user kept the
  recognisable place over the realistic route
  ([S171 §3](../dev-logs/sessions/session-171-a-recognisable-place-beats-a-realistic-route.md)).
- **A list of forbidden terms cannot close the leaks.** The place's own article names its famous things (*Hershey*,
  *New York*, *the Kaaba*), and for every class of term you enumerate it supplies another
  ([S102 §3.1](../dev-logs/sessions/session-102-the-rail-and-the-ceiling.md)).

### The judgement: the model narrates, code referees, the player derives

- **The model voices a verdict; it does not make one.** Grounded Q&A was honest: with no guards, 30 of 30 nonsense questions
  stayed in character; a code pre-filter then deflected 20 of 20 leak-bait questions. A model-side *"is the answer here?"*
  gate shrugged at about 90% of legitimate ones ([S41](../dev-logs/sessions/session-41-live-qa-spike.md)). Asked to
  judge a guess, the model told a player who guessed *China* for Kyoto *"you've got the country!"*, and grounded answers
  named the hidden town on the first question (*"Yes, I was in Bristol"*)
  ([S42](../dev-logs/sessions/session-42-qa-dropped-clue-opener-fixes.md)). Yes/no refereeing on unfamiliar things held
  at 95% on direct questions, fell to about 50–60% on comparisons, and was confidently wrong on 7 of 100 decisive answers
  ([S43](../dev-logs/sessions/session-43-twentyq-breakpoint.md)). So the guess is a map pin scored by distance in code.
  All of this was measured on E2B, an earlier model than any route in use (S41–S43).
- **Mask the answer on screen; do not cut it from the feed.** Cutting the town left holes the model copied to the
  screen (*"the entry to Bay"*) and missed it inside a handed name. The mask feeds the article whole and covers each
  answer term on display, including inside names (*███ Institute of Technology*), with the terms derived per anchor
  from Wikidata ([S125 §5](../dev-logs/sessions/session-125-the-loop-nobody-could-count.md)). A strip that removed
  *Tromsø* left *Norway*, *Norwegian* and *the world's most northerly aquarium* standing
  ([S116 §4](../dev-logs/sessions/session-116-the-playtest-fixes-and-the-baseline.md)).
- **Prefer leaks to mush.** The anchor's name was in 26.1% of fed items; filtering them out left Palenque a 5-item menu,
  and it leaked *Palenque* anyway. The user: *"I'd rather it have leaks and sometimes games are just easy, than they
  just become mush"* ([S116 §2](../dev-logs/sessions/session-116-the-playtest-fixes-and-the-baseline.md)); the filter
  was reverted ([S117 §1](../dev-logs/sessions/session-117-the-decoder-and-the-near-pin-defect.md)). Working the answer
  out of a named thing is the game.

## The one floor the framework cannot cross

Honesty about the limit (this is the hinge into Parts 2 and 3): the levers above
dissolve *lexical* and *positional* reflexes and supply the missing *facts*,
*variety-state*, and *bounded judgement* (viability gates; verdicts the model only
voices). They do **not** supply *open-ended* judgement — an irreducible comparison or
abstention must be computed or moved up a tier ([the judgement](#the-judgement-the-model-narrates-code-referees-the-player-derives)), not
prompt-engineered — and they do **not** cross the small model's **structural
floor** — at E2B, the model has one dominant writing mode it collapses into and
resists external steering (asked to self-generate variety, it recursed to a single
moodboard angle; fed variety as an external condition, it only partly obeyed). The
result is day-to-day sameness in a fixed "stock-beat armature." Most of that armature
turned out to be *prompt-prescribed* (and therefore on-device-fixable), but a genuine
residue remains a capability limit. **Whether that residue is fundamental or
crossable by training a controllable small model is the investigation's open Path-2/3
hinge** — pre-registered as the controllability pilot, weighed in Part 3. The
methodology's honest closing line: *at this scale you can substitute structure for
the model's missing reasoning, but not for its missing range — that's where the
breakpoint map (Part 2) begins.*

## What this methodology is and isn't

- **Is:** a transferable process for narrative subtasks on small on-device LLMs,
  framework-first, with an evaluation discipline that survives small-model variance.
- **Isn't:** a guarantee of prose quality (it's a reliability + extractability
  toolkit), and not a claim that the model is the lever — it is emphatically *not*.
- **Transfers up-tier:** the principles and structural patterns are about handling
  small-model limitations; they lift cleanly to more capable tiers (a larger model
  needs fewer of them, not different ones). Part 2 maps where each tier earns its cost.
