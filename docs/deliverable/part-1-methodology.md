# Small on-device LLMs for narrative products — a methodology

> **Deliverable, Part 1.** The reusable process distilled from the Wend investigation. The answer it serves is the verdict
> page, [**How far can a small on-device model carry a narrative game?**](README.md), whose routes table this Part does
> not repeat. Parts 2 and 3 are [archived](archive/); Part 2's two living sections are kept below as
> [*The feed and the judgement*](#the-feed-and-the-judgement).
>
> **Three routes, each with its own default arm** ([S162](../dev-logs/sessions/session-162-the-no-count-arm-and-one-arm-per-model.md)):
> **Apple's `SystemLanguageModel`**, the web game's writer, measured on a Mac only; **Bonsai-4B on llama.cpp**, the
> Android route; and **Android's on-device model through ML Kit / AICore**, which never generated on the test phone
> ([verdict page, the routes](README.md#the-routes)).
>
> **Provenance.** Written S19–S20 on Gemma 3 1B and Gemma 4 E2B via LiteRT-LM, both since dropped (E2B removed at S80;
> [tried and dropped](README.md#tried-and-dropped)). Refreshed at S196–S197. A finding marked *(E2B)* was measured on
> that model only and has not been re-run on a current route.
>
> Companion references: [`methodology-principles.md`](../notes/methodology-principles.md) (25 numbered principles, cited
> here as `#N`), [`lessons.md`](../notes/lessons.md) (the evidence behind every standing rule), and
> [`on-device-ai-notes.md`](../notes/on-device-ai-notes.md) (technical how-to).
>
> Voice: straight technical reference. Audience: mobile / KMP / indie devs evaluating a small on-device LLM for a feature
> that produces text a user then reads, guesses from, or acts on.

## What this answers

*Can you build a reliable narrative feature on a small on-device LLM, and if so, how?* The investigation's answer: **yes,
within bounds** ([verdict page](README.md#the-answer)), and **most of the reliability comes from the framework around the
model** — retrieval, the decoder setting, failure gates, staged prompting, and an evaluation instrument that does not lie
to you. This document is that framework, generalised off Wend (a "read a writeup, guess where the character went" game)
into a process that transfers to any narrative subtask.

**But the model is not interchangeable, and the framework's settings do not travel with it.** The same prompts, feed and
rails shipped opener leaks on 0 of 10 Bonsai games and 3 of 8 Apple games: **a leak rate is a property of the
prompt × model pair** ([S111](../notes/lessons.md#s111--rails-are-tuned-to-a-model-and-do-not-travel-with-the-prompt)). Removing rails
from Apple made it worse in three of four cases, and one rail found inert on Bonsai was load-bearing on Apple
([S120 §1](../dev-logs/sessions/session-120-the-prose-arms-and-the-invitation.md)). So the framework is built once and its rails are tuned,
and earned, per model ([rails must be earned](#rails-are-earned-per-model)).

The single most important reframe still holds: **a small model is a narrator, not a knowledge source, and not a
reasoner.** Every pattern below supplies from outside the model the facts, the structure and the judgement that a larger
model would supply from within (principle #20: *the on-device framework substitutes structure for reasoning*).

## The problem class this applies to

Use this methodology when **all** of these hold:
- The output is **narrative text** (prose, a writeup, a description), not a
  classification or a structured extraction.
- The text is **consumed by a downstream task** — a user reads it, guesses from it,
  decides from it. (If prose quality is the end in itself, the bar is different; see
  #9.)
- You want it **on-device** for a real reason — privacy (user data stays local),
  offline capability, or per-call cost. (Distinguish *user-data-locality*, which is
  usually the load-bearing constraint, from *everything-locality*: the feed can be fetched at run time while only a place
  name leaves the device; see [the feed](#the-feed-what-the-model-is-given-and-in-what-order) and the archived
  [Part 2](archive/part-2-breakpoint-map.md#the-tiers-and-the-one-constraint-that-orders-them).)
- The model is **small**. At this scale the failure modes below are the binding constraints. A hosted model dissolves most
  of them: the hosted reference was rated good on 12 of 15 openers where Apple was rated good on none, though with no
  rails it gave the answer away through two unmasked names ([S135 §4](../dev-logs/sessions/session-135-the-read.md)).

## The process nucleus

Eight steps, each earned against a measured failure. This is the spine; the sections after it are the levers and
instruments that make each step work.

1. **Identify the narrative subtask and the world-knowledge it secretly needs.**
   Wend's opener "writes about a day out" — which silently requires knowing what's
   actually *in* a place. Name that hidden knowledge requirement explicitly; it's
   what step 2 replaces.

2. **Replace "ask the model for facts" with "retrieve real facts, hand them over as
   a constrained menu."** (#2 — *constrained RAG > free generation.*) The model
   picks from a list and narrates; it never has to *know* what exists. This removes
   the world-knowledge requirement entirely and is the difference between a model
   that hallucinates plausible-but-wrong places and one that can't. In Wend this
   evolved from OSM/Overpass features to a Wikivoyage article plus separately fetched landmarks
   ([the feed](#the-feed-what-the-model-is-given-and-in-what-order)). On Apple it held: of 119 seeded openers that named
   their town, none took it from recall ([verdict, the opener](../notes/apple-foundation-model-verdict.md#the-opener--yes-this-is-where-it-works)). The pattern
   is invariant: **ground-truth retrieval is your job; narration is the model's.**

3. **Set the decoder explicitly, and never trust the framework default.** (#7.) LiteRT-LM 0.12.0 ran *greedy*
   (temperature 0, byte-identical output) when no `SamplerConfig` was supplied. Greedy decoding loops: with a length cap
   lifted, 5 of 20 Apple openers ran 1,527–2,094 words, every one a repeated sentence, and the fix is the sampler, not
   the prompt ([S112](../notes/lessons.md#greedy-decoding-loops--a-decoder-problem-wearing-a-prompt-problems-clothes)). On Apple, top-k
   sampling with a stable seed took the longest opener from 1,504 words to 218 and is reproducible byte for byte
   ([verdict §b](../notes/apple-foundation-model-verdict.md#decoder--yes-and-it-is-the-largest-lever-found)). **Best-of-N selection was the S2-era answer to
   loops** (#1: ~8% of Gemma 3 1B outputs looped without it), and it is inert on a greedy decoder: every retry is the
   same generation ([S111](../notes/lessons.md#s111--a-retry-rail-assumes-the-seed-varies-the-sample)).

4. **Gate failure; do not rank.** A deterministic check asks one yes/no question (did it write a day at all?) and spends
   a second generation only on a no; if the retry also fails, the first output is kept. The check is read off the corpus:
   a stop count fired on 15 of 100 openers, against the ~67% of generation time best-of-3 cost
   ([S92 §3](../dev-logs/sessions/session-92-the-voice-and-the-inert-ban.md)). Best-of-N is a ranker, and the settled parameters keep one
   attempt per opener ([settled](../notes/settled.md#the-parameters)). Loop checks must be **character-level as well as
   word-level** (#5: a hyphen-glued `-mura` loop repeated 1,243× and the n-gram check reported `loop_detected=false`).

5. **Keep any display transform beside the raw text.** Cover what must not be shown; do not rewrite what the model wrote.
   The answer is masked on screen, not cut from the feed
   ([the judgement](#the-judgement-the-model-narrates-code-referees-the-player-derives)), and a display-only transform is
   recorded beside the raw output, because the policy is code and the reader is not
   ([S123](../dev-logs/sessions/session-123-the-mask-held-the-rest-did-not.md)).

6. **Log every rejection with structured reasons** so the rubric tunes over time and
   you can stratify failures. A counter computed and never serialised is a defect nobody can count: one went unseen on
   about 10% of openers for 14 sessions ([S125](../dev-logs/sessions/session-125-the-loop-nobody-could-count.md)).

7. **Stratify failure rates per input context, not just per model.** (#6 — *failure
   modes are anchor-correlated.*) A global failure rate hides input-correlated ones. One unchanged Apple arm drew 0/12,
   0/12, 8/30 and 1/30 runaways on four draws
   ([S119](../notes/lessons.md#s119--the-placebo-the-playtest-and-the-arm-the-app-does-not-play)). Pair arms on the place; never quote
   the batch rate.

8. **Build the instrument before tuning the input.** (#3.) Which lever is largest depends on the model: on E2B a scorer,
   picker and post-processor recovered more than three sessions of prompt iteration (#3); on Apple the decoder was the
   largest lever ([verdict §b](../notes/apple-foundation-model-verdict.md#decoder--yes-and-it-is-the-largest-lever-found)), and the prompt tier was the largest
   *grounding* lever ([S119 §4](../dev-logs/sessions/session-119-the-placebo-the-playtest-and-the-verdict.md)). Neither was knowable
   without the instrument.

## The levers, and which is largest depends on the model

The levers are not interchangeable, and their order is not fixed. They are listed here by the layer they act on, with
what each did on the routes measured.

1. **The feed (retrieval and its order)** — #2. What the model is given is what it writes: leaked terms were handed to it
   verbatim ([S116](../notes/lessons.md#a-leak-can-be-fed-verbatim-and-the-strip-and-the-scan-police-different-sets-s116)), and on Apple
   the top of the feed is what the day is made of
   ([S163 → S171](../notes/lessons.md#s163--s171--on-apple-the-order-of-the-feed-plans-the-day)). Detail is in
   [the feed](#the-feed-what-the-model-is-given-and-in-what-order).

2. **The decoder** — #7. Set it explicitly (nucleus step 3). On Apple it was the largest lever found, and nucleus `p=0.9`
   was worse than greedy ([verdict §b](../notes/apple-foundation-model-verdict.md#decoder--yes-and-it-is-the-largest-lever-found)).

3. **The prompt** — on Apple, rotating the opener's task line took openers naming a landmark more than 5 km away from 12
   of 27 to 5 of 27 (exact p = 0.0156), where the framing arc before it never beat p ≈ 0.18; it fixed the place, not the
   prose ([S119 §4](../dev-logs/sessions/session-119-the-placebo-the-playtest-and-the-verdict.md)). Two cautions:
   - **A prompt result is a perturbation until a placebo has run.** A same-length, meaningless heading did what the
     proposed mechanism's words were credited with, McNemar p = 1.000 both ways
     ([S119 §1](../dev-logs/sessions/session-119-the-placebo-the-playtest-and-the-verdict.md)).
   - **Suppression is partial and per model.** Naming an attractor dissolved it on E2B (*air/atmosphere* to 6%) but
     relocated the pool to the next one (#10). A clause banning a class of content (*no made-up dishes, signs, notices, dates, addresses, prices, or history*) was
     inert on Bonsai ([S92 §2](../dev-logs/sessions/session-92-the-voice-and-the-inert-ban.md)) and load-bearing on Apple, where removing
     it gave an 820-word runaway ([S120 §1](../dev-logs/sessions/session-120-the-prose-arms-and-the-invitation.md)).

4. **Selection** — #1. Demoted: a gate on failure, never a ranker (nucleus step 4), and live only on a decoder whose
   seed varies the sample.

### Rails are earned per model

**If we don't need it we don't have it** ([S120](../notes/lessons.md#s120--rails-must-be-earned-user)). A rail is added only on the
measured output of the model in use, and a rail carried from another model is unproven there: Apple's
opener is capped only by the remaining context window, not by Bonsai's 400-token cap, because Bonsai's cap treats a failure Apple does not have
([S120](../notes/lessons.md#s120--rails-must-be-earned-user)). Removal is what establishes cause: S120 ran the
removals rather than reasoning about them, and three of four rails earned their place while the fourth, removed, made the
openers better ([S120 §1](../dev-logs/sessions/session-120-the-prose-arms-and-the-invitation.md)). A new model gets a new arm, tailored
from these lessons and re-earned ([S162](../notes/lessons.md#s162--one-default-arm-per-model-route-user)).

### The reflex pool *(E2B)*

At ≤~2B scale, prompt elements crystallised into a residual *reflex pool* — recurring lexical, positional and structural
tics. Lexical and positional reflexes dissolved under direct suppression; **structural reflexes (e.g. menu-walking, the
day's stock-beat armature) were model-default and survived bare prompts**. A corollary that has held since (#16): **never
list concrete examples in a prompt** unless you want exactly those words in the output — "stucco" appeared in 8/8
outputs, including places where it makes no sense, while the "exotic" examples in the same list appeared 0/8. Use
**aspect prompts** ("words that fit the place") or **conditions** ("if the writing is in another language, write the
exact characters you see").

## The evaluation-hygiene backbone

The most expensive small-model mistakes are *measurement* mistakes — reading noise as signal and committing to it.

**The bar, as it now stands.**
- **The noise floor:** at n=10 anchors, a naming difference under ~20 pp was draw-to-draw spread, against 0–3 pp between
  scaffolds ([S77](../dev-logs/sessions/session-77-opener-verdict-rebase.md)).
- **Fresh anchors per comparison, paired within it:** each comparison draws its own random places and runs every arm over
  them; pairing removes place variance, the largest noise term
  ([S113](../dev-logs/sessions/session-113-the-four-levers-and-the-picker.md)).
- **n=12 steers, n≈30 concludes:** a small draw does not merely widen the interval, it can miss the failure entirely —
  0/12 twice, then 8/30 ([S118](../notes/lessons.md#a-rate-that-is-012-twice-can-be-830-s118); [S113](../dev-logs/sessions/session-113-the-four-levers-and-the-picker.md)).

**The principles behind it** (#14 + #23 + #24, with #25 a candidate):

- **#14 — Scorer-novel ≠ user-extractable.** A scorer signal (novelty, no-leak,
  coherence) is necessary but not sufficient. Wend's Walker clue scored "novel" while
  producing "I walked on pavement" — true and useless as a guess clue. **When output feeds a downstream task, keep a
  qualitative read of "would the user actually extract value from this?" load-bearing.**

- **#23 — Single-seed comparisons can't attribute output differences to the prompt.**
  At temperature 0.8 *(E2B)*, a prompt rewrite that looked like "7 wins / 8 regressions" on one seed turned out, under
  seed rotation, to be **0/7 wins survived; only 5/8 regressions were real**. On a seeded decoder the remedy is to match
  the seed across arms, not to multiply seeds: an unseeded arm cannot answer a prompt question at all
  ([S119](../notes/lessons.md#s119--the-placebo-the-playtest-and-the-arm-the-app-does-not-play)).

- **#24 — Strict substring tallies under-count framework-lever success.** Pinning on
  the baseline's *exact* word under-counts a lever that reaches the same *category* through different
  *vocabulary* ("Victoria sandwich" scored MISSED by substring, STRONG by re-read).

  All three say the same thing: **read automatic tallies as hypothesis-generating, not decisive; the qualitative re-read
  is the load-bearing signal.**

- **#25 (candidate) — Substitute a knowledge-stratified guesser spread for eyeballed
  user-extraction.** Run the downstream task: no-lookup guessers at two knowledge levels (an omniscient *ceiling* and a
  casual *median* player), and read the **spread**. An all-knowing judge returns a flat 100% and cannot separate a
  giveaway from a clue. (Pending corroboration on a second corpus before promotion — per #23.)

**Added since S20** — each links its evidence in [`lessons.md`](../notes/lessons.md); none is copied here.

- **A placebo control separates a mechanism from a perturbation** (S118 → S119):
  [the placebo](../notes/lessons.md#a-perturbation-and-a-mechanism-look-identical-without-a-placebo-s118),
  [run](../notes/lessons.md#s119--the-placebo-the-playtest-and-the-arm-the-app-does-not-play).
- **Determinism is a method asset** (S113, S116–S119): a seeded model replays byte-identical, so a paired read works at
  n=12; a replay is paired only if the seed is matched too
  ([seed-matched](../notes/lessons.md#a-prompt-matched-replay-is-not-seed-matched-s113);
  [verdict §a](../notes/apple-foundation-model-verdict.md#a-can-we-use-it)).
- **A control arm's job is to come back identical** (S112/S113): if it does not, find the moving input before reading any
  other row ([input-matched](../notes/lessons.md#a-place-matched-replay-is-not-input-matched);
  [control row](../notes/lessons.md#a-control-row-must-separate-the-arms-own-variable-from-a-drifting-input-s113)).
- **A defect scan is not a quality measure** (S117/S118): four openers read as broken scored clean on every counter, and
  two human reads of one batch disagree on ~2 of 12, so quote the broken count
  ([counters](../notes/lessons.md#a-counter-that-measures-defects-cannot-see-a-broken-game-s117);
  [two reads](../notes/lessons.md#two-human-reads-of-one-batch-disagree-on-2-of-12-s118)).
- **Read the fed message before blaming the model** (S116):
  [fed verbatim](../notes/lessons.md#a-leak-can-be-fed-verbatim-and-the-strip-and-the-scan-police-different-sets-s116).
- **A blind read leaks through any stage the arms share** (S184): list what each arm shares with each other arm before
  shuffling ([lessons, under S181's heading](../notes/lessons.md#s181--two-rules-fired-on-spike-a-session-181dev-logssessionssession-181-land-pins-and-spike-amd)).
- **The rules are methodology, not model knowledge:** measured at S120, 137 of 144 standing rules are arm-independent
  ([session-close, arm-scoped loading](../notes/session-close.md#arm-scoped-loading-user-s120)).

## The architectural patterns

These are the structural moves that handle what the prompt and sampler can't — the
*structural* reflexes and the small model's missing reasoning.

- **Two-stage opener: planner → writer** (#17). Stage 1 picks a few items from the
  full menu; stage 2 narrates *only those*. The writer cannot fabricate items it never saw, which in turn lets you
  *delete* the "do not invent places" constraint. (General pattern: **every architecture change, sweep the prompt for
  constraints earned against the old architecture's failure surface and drop the now-redundant ones.**) **But a plan call
  is a pick from a list, and a small model answers by position:** with the list shuffled, Bonsai took the last item 10
  of 24 times ([S105 §3](../dev-logs/sessions/session-105-the-pick-that-was-a-position.md)), and Apple took exactly the top three in 7 of
  12 plans and the last slot 0 of 36 times ([S169](../dev-logs/sessions/session-169-the-order-plans-the-day.md)). Any result from a
  selection prompt needs an order control; on Apple, the order of the feed is the plan.

- **Gate on failure in code, not on the model's say-so.** On E2B a yes/no viability question before a clue lens worked
  as a bounded judgement (#18); the lens was removed with E2B at S80. On Apple, the clue's gate kept 9 of 21 town clues
  that named nothing they were fed, every one after a retry
  ([verdict, the clue ladder](../notes/apple-foundation-model-verdict.md#the-clue-ladder--no-not-yet-and-the-failures-are-feed-and-gate-not-model)). The gate
  that holds is a structural check computed in code (nucleus step 4). Where the model's judgement ends and code's
  begins is [the judgement](#the-judgement-the-model-narrates-code-referees-the-player-derives).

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
  turn** (#4, #12) *(E2B)*. Voice-coded personas collapse to one register at ~1B. But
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
> [archived](archive/part-2-breakpoint-map.md). Both are independent of which model runs. The rest of this Part was
> refreshed at S197.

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
  at 95% on direct questions, fell to about 50–60% on comparisons, and was confidently wrong on 7 of 100 decisive answers about obscure things (0 of 95 on famous ones)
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

## Where the framework stops

Part 1 used to close on a *variety floor*: at E2B the model collapsed into one writing mode and resisted steering, and
whether that was fundamental was left open. **That floor was crossed three ways.** A LoRA-trained Llama 3.2 1B obeyed a
form token, form obedience 41% → 91% ([S21](../dev-logs/sessions/session-21-pilot-gate1.md);
[S23](../dev-logs/sessions/session-23-gate2-270m-conversion.md)); Gemma 3 4B obeyed the same forms prompt-only, ≈26 of 32
([S22](../dev-logs/sessions/session-22-path1-prompt-only-variety.md)); and E2B itself obeyed them prompt-only once each form was spelled
out as a condition, with opener word-overlap falling 0.269 → 0.234 ([S26](../dev-logs/sessions/session-26-form-integration.md)). Range was
a prompt problem, not a capability limit.

What the framework did **not** cross, on the evidence:
- **Open-ended judgement.** The model cannot referee; code scores the guess and the model voices the result
  ([the judgement](#the-judgement-the-model-narrates-code-referees-the-player-derives)).
- **A model that invents what it is fed.** Bonsai fuses fed items into false claims, 10 of 15 openers broken, and its own
  tuned prompt shortened the prose without cutting the invention ([S135 §4](../dev-logs/sessions/session-135-the-read.md);
  [S136b §5](../dev-logs/sessions/session-136b-bonsai-on-its-own-rail.md)). Apple's clues invent a fact about 1 in 5 times (21 and 19 of
  102, two readers), accepted as the clue design's cost ([S159](../dev-logs/sessions/session-159-the-invention-confirm.md)).
- **What ships with the platform.** Apple's guardrail fails closed and cannot be turned off, and the model moves with the
  OS ([verdict §0](../notes/apple-foundation-model-verdict.md#0-two-corrections-before-any-number-is-used), [§a](../notes/apple-foundation-model-verdict.md#a-can-we-use-it)).

The closing line, revised: *at this scale you can substitute structure for the model's missing reasoning and range, but
not for its faithfulness to what it is fed — so the route is chosen on that, and the
[verdict page](README.md#where-each-tier-breaks) says where each one breaks.*

## What this methodology is and isn't

- **Is:** a transferable process for narrative subtasks on small on-device LLMs,
  framework-first, with an evaluation discipline that survives small-model variance.
- **Isn't:** a guarantee of prose quality (it's a reliability + extractability toolkit), and not a set of settings: the
  process transfers, the tuned values do not ([rails are earned per model](#rails-are-earned-per-model)).
- **Transfers across models as method, not as configuration:** a new model gets a new arm, tailored from these lessons
  and re-earned on its own output ([S162](../notes/lessons.md#s162--one-default-arm-per-model-route-user)). A larger model may need fewer
  rails; which ones is measured, not assumed — the larger, safety-tuned Apple model leaked where the rails had stopped
  Bonsai leaking ([S111](../notes/lessons.md#s111--rails-are-tuned-to-a-model-and-do-not-travel-with-the-prompt)). Where each route earns
  its cost is on the [verdict page](README.md#the-routes).
