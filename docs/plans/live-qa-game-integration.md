# Plan — wire constrained live Q&A into the game (shared guess/question input)

> **DECISION — S42 (2026-07-03): Q&A is DROPPED from the PoC. PARKED (revisit on PCC / post-PoC).**
> The S42 probes (below) established that: (1) organic Q&A is *reachable* on E2B — the not-organic
> playtest behaviour was our clue-voice scaffolding, not a model floor; but (2) once grounded in the
> day's real material (which the game requires), E2B **leaks the bare location** (salience, not
> overload — unfixable in the prompt), and (3) it **can't referee** a guess. The honest architecture
> (a deterministic where-router + honest-failure, below) works but is a lot of infrastructure for a
> showcase — and the base game (opener → guess → ask-for-a-clue → reveal) **already is "ask Pip," and
> it works.** So for the PoC: **ship the working loop**, do the small base-game fix it surfaced
> (**filter FORAGER's clue reserve to actual eateries** — the "pies at Heffers" slip: real venue,
> invented food, because the reserve wasn't food-filtered), and move to **Phase 4 polish**. The
> findings + the raw-chat probe instrument stand; Q&A returns as a candidate when the model is PCC
> (which withholds/reasons better) or post-PoC. The architecture + findings below are the pre-registered
> record for that revisit. See [[e2b-voice-not-referee]], [[project-android-poc-interim]].

> **Planned S41 (2026-07-03), for a fresh implementation session.** The S41 spike proved constrained
> live Q&A is **viable on E2B, single-call, light-touch** (a location pre-filter + one grounded answer
> call + a one-sentence shrug nudge; no gate). See the spike dev log
> [`session-41-live-qa-spike`](../dev-logs/sessions/session-41-live-qa-spike.md) and the closed plan
> [`live-qa-constrained-spike`](live-qa-constrained-spike.md). This plan brings it out of the harness
> into the playable loop. **NOT** the hot/cold closeness idea — that's a separate spike
> ([`guess-closeness-spike`](guess-closeness-spike.md)).

> **FINDING — S42 (2026-07-03), raw-chat probe. This plan's "primary loop" framing was premature;
> the real lesson is a voice/judgement split.** The wired Q&A read *not-organic* in a live playtest —
> asked "is it Japan?" Pip surfaced a material detail ("the silk of an obi…") instead of engaging the
> question. A cheap on-device probe (harness ⑧ RAW CHAT: bare E2B, a light persona, **no RAG**, added
> S42) isolated the cause:
> - **The "not-organic" behaviour is our SCAFFOLDING, not an E2B ceiling.** `QA_VOICE` inherits the
>   clue-lens directive *"name the specific concrete things you saw"* → it emits material instead of
>   conversing. With a plain conversational persona and no material, E2B engages the question, deflects
>   the giveaway, contrasts Osaka vs Kyoto correctly — genuinely good **voice**. Two behavioural
>   reflexes surfaced and were fixed prompt-side: it wouldn't **confirm** a correct guess (over-deflect),
>   and it **reversed roles** — quizzing the user about the place as if *they* went. A revised persona
>   ("YOU give the clues from your own day; never ask them what they remember; confirm when they get it")
>   killed both.
> - **BUT E2B cannot JUDGE geography — the decisive finding.** With judgement handed to the model it
>   confabulates confidently: "southern hemisphere?"→yes (wrong), "china?"→"you've got the country!"
>   (wrong), "hong kong"→"you won!", "europe?"→yes then **doubles down and tells the user THEY're
>   mistaken** when corrected. It plays along with *any* guess because it can't compare the guess to the
>   true place even with "Kyoto, Japan" in its prompt. → **the win/closeness VERDICT must be
>   deterministic code; the model only voices it.** This is the same conclusion the closeness spike
>   pre-registered ([`guess-closeness-spike`](guess-closeness-spike.md), architecture B) and the
>   clue-gate principle (narrate-from-retrieval, never judge-from-recall — [[project-clue-gate-principle]]).
>
> **So this plan is revised:** Q&A into the game means (1) a **conversational** persona, not the
> `QA_VOICE` clue-dump; (2) grounded in the day's real material for the **content** (concrete
> details/landmarks the persona-only probe lacked); (3) **guess judgement stays in code** (`matchesGuess`
> today; the graded/closeness layer later) — the model never referees. Next test before any game wiring:
> re-run Q&A on the harness *with the opener/normal RAG in front* + the conversational persona, to see if
> grounded-conversational Q&A keeps the organic quality while gaining the concrete data. See
> [[feedback-judge-content-not-shape]], [[project-clue-gate-principle]], #2, #16, #23.

> **FINDING (cont.) — S42: grounded Q&A LEAKS the bare location on E2B, and it's SALIENCE not
> overload — so free-Q&A leak-suppression can't be won in the prompt.** Ran the grounded conversational
> Q&A on the harness (⑧, `day (RAG)` presets over real Bristol/York/Fez fixtures). Full-material
> Bristol leaked on turn 1 ("is this the uk" → *"Yes, I was in Bristol"*). Stripping the opener (the
> "too much context?" hypothesis) did **not** fix it: **2/3 lean runs leaked the bare town name on the
> FIRST question** (York "where are you" → *"I was in York today!"*; Fez "where did you go" → *"I went
> to Fez!"*), and Bristol (whose menu items happen not to contain "Bristol") held 3 turns then leaked on
> **"is it near the sea"** → *"Yes, I went to Bristol harbourside."* Two things this nails:
> 1. **It's salience, not length.** The place name being *present* is the driver; the model volunteers
>    it on ANY question (Bristol leaked on a *sea* question, not a "where" one) → no keyword guard can
>    catch every opening from the model side.
> 2. **You can't strip the name out — the clues carry it.** York's items ARE "York Minster / York Food
>    Festival"; Fez's is "Fez el-Bali." The name rides in on the very features that make good clues
>    (the systemic clue-vs-fame tension, S38). Removing the header helps only places whose items don't
>    repeat the name (Bristol), not York/Fez.
> **So there is no prompt that makes E2B reliably withhold a location that's in its material** (bigger
> models don't either — AFM leaked the place name outright, #21). Withholding the location is the same
> class of failure as judging a guess: **anything about WHERE-IT-IS can't live in the model when the
> answer is in its context** → it moves to code. The answer is structural, and both halves already
> exist in the investigation: a **deterministic guard** on location/guess questions (they never reach
> the model) + **honest-failure** for any slip (S10.5 — a leak ends the round and reveals, not fought).
> Chasing a name-free prompt is a partial, place-dependent patch and is off the table. See
> [[e2b-voice-not-referee]], [[feedback-answer-leak-definition]], #21.

## Architecture the probes point to (S42) — a deterministic router owns "where"; the model is the voice for content

The three S42 findings (referee → withholding → salience) converge on one shape: **the model can't be trusted with anything about WHERE it is, so a deterministic layer owns all of it, and the model only voices content.** A guard/router sits in front of the model on the shared box:

```
user submits (shared box)
        │
        ▼
┌─ GUARD / ROUTER (deterministic, code) ──────────────────────────┐
│ 1. Names a place?  (matchesGuess / geocode)  → GUESS  → code judges win / hot-cold;
│                                                          model only VOICES the verdict.
│ 2. Asks WHERE?  (where / is it {X} / what country / whereabouts) → LOCATION PROBE →
│                                                          code deflects; model never sees it.
│ 3. else                                       → CONTENT → grounded model answers (VOICE).
└─────────────────────────────────────────────────────────────────┘
        │ content answers only
        ▼
   leak-check the reply → bare-location slip → HONEST-FAILURE (round ends + reveal, S10.5)
```

- **Routes 1 & 2 never reach the model** — the two things E2B can't do (judge a guess, withhold a location) are exactly what the guard intercepts.
- **Route 1 IS the closeness engine** — "is it Scotland / did you mean Edinburgh / warmer, further south" all reduce to *geocode guess → compare to anchor coord*. The guard's guess-branch and the [`guess-closeness-spike`](guess-closeness-spike.md) are the **same deterministic layer** — build once.
- **Route 2 is the S41 pre-filter, broadened** to the yes/no forms it missed (`is it the UK`, `is it Japan`, `whereabouts`, `is this X`).
- **The output leak-check is a coarse backstop** — it inherits the S38 clue-vs-fame problem (a substring check can't tell *"I was in York"* from *"York Minster"*), so it's a light net; some slips just become the honest-failure beat.

## Open question for the spike — is the shared box worth it? (the "mess" tension, S42)

**The complexity above is real, and almost all of it traces to ONE decision: routing guess-vs-question through a single shared input box.** That merge is what forces the classifier + the location guard + the guess-judge into the Q&A path. Worth weighing the simpler alternative *first* next session, before building the router:

- **Un-merge the box.** Keep the existing **guess field** exactly as it is (code judges the guess — no change). Add a **separate "ask Pip" affordance** that only ever takes **content** questions (what did you eat / any buildings / how'd you get around). Then Q&A needs **no guard, no classifier, no closeness coupling** — location questions aren't its job, and a stray bare-location slip is just the honest-failure beat (S10.5). The closeness/graded-guess mechanic stays its own separate spike on the guess field.
- **Trade-off:** you lose the *"one organic box that feels like really talking to Pip"* UX (a real part of the appeal) in exchange for a feature that's simple, shippable, and doesn't need the whole router. The shared-box version is more magical but drags in the entire deterministic-where layer.

So the spike's **first** question is not "how do we build the guard" but **"do we even want the shared box, or is a content-only 'ask Pip' the 80/20?"** — and, one level up, **whether free-form Q&A earns its complexity for the PoC at all**, given the base game (opener + clues) still has its own unaddressed quality issues (openers naming marquee landmarks; clues confabulating — the S38-era game recordings). Decide Q&A's worth against those, not in isolation.

## The design (user-raised) — one input box, organic interaction

Today the ASKING screen has a guess field + an "ask for a clue" button (fixed prefetched clues in a
rotation). The change: **the guess field also takes free-form questions**, so the player interacts with
Pip organically — *"is it coastal?"*, *"were you near mountains?"*, *"what did you eat?"* — in the same
box they type their guess into. Pip answers from the day's material (the S41 pipeline). Clues become a
**fallback hint button**; **organic Q&A is the primary loop.**

## Routing — guess vs question (the one real decision)

On submit of the shared box, route the text:

1. **Guess** — if `matchesGuess(text, anchorLabel)` (existing `GuessMatching.kt`) → the existing
   `submitGuess` win/lose path. A player who *names the right place*, however they phrase it (*"were you
   in York?"*), has effectively guessed it — treat as a correct guess. This is acceptable and even nice.
2. **Question** — otherwise → the **Q&A pipeline**: location **pre-filter** (`isLocationQuestion`) →
   canned deflect, else one **answer call** (`QA_VOICE` on the broad day-material) → append Pip's answer
   to a running thread on the screen.

**Guess-first ordering** is correct: naming the answer should win, not get answered as a question.

**Known edge (pre-existing, not new): `matchesGuess` is substring-based**, so *"were you near the
Yorkshire moors?"* contains "york" → counts as a correct York guess (false-positive win). That's the S38
substring-leak tension in `guessTokens`, not introduced here — note it; a stricter word-boundary match is
a separate small fix if it bites in playtest (#23 — measure first).

## The material the game Q&A grounds on

The **broadest honest fact set for the day** — the same as the spike: the full menu (picks + reserve) +
the Get-around enrichment + the opener prose. In the game this all already exists on the `OpenerInfo` /
prefetch path (the opener menu, the S38 `fetchClueEnrichment` Get-around + reserve). Assemble it once at
opener time and hand it to every Q&A call. (The clue path uses the *curated reserve*; Q&A wants
*everything* — don't reuse the reserve, use the full material.)

## What to build

- **`GameSession`** — a `submit(text)` (or extend `submitGuess`) that routes guess-vs-question; an
  `askQuestion(text)` that runs pre-filter → `engine.generate(QA_VOICE, buildQaAnswerUserMessage(...))`
  and appends the answer. Reuse the S40 `generateMutex` (Q&A calls serialise behind any in-flight
  prefetch — one conversation at a time; a question may briefly queue, show "Pip is thinking…").
- **`GameState`** — a running `List<QaExchange>(question, answer)` + a `thinking` flag; the ASKING screen
  renders the opener (progressive reveal, S40) with the Q&A thread beneath it.
- **`GameScreen`** — the shared input submits to `submit(text)`; the "ask for a clue" button stays as the
  fallback hint. Existing paper/`OutlinedButton` style, no new deps.
- **Recorder** — extend `GameSessionRecord` to capture the Q&A exchanges (question + answer + whether the
  pre-filter tripped) alongside the opener/clues/guesses, so real games are analysable (S13b instrument).
- **Prompts** — reuse `QA_VOICE` + `buildQaAnswerUserMessage` + `isLocationQuestion` verbatim (they're
  already in `Prompts.kt` from the spike; the runner-only `QaSpikeRunner` stays harness-side).

## Latency / UX

Each question is **one answer call** (~decode-bound, a few sentences → faster than an opener; ~5–15 s on
a real device by the S19 shape, longer on the CPU emulator). Show "Pip is thinking…"; the answer streams
in when ready. Questions serialise behind clue prefetch via the mutex — acceptable; consider pausing/te
deprioritising clue prefetch while a question is in flight if it feels slow in playtest.

## Scope / NOT

- **NOT** the hot/cold "warmer/colder" closeness judgement — separate fresh-session spike
  ([`guess-closeness-spike`](guess-closeness-spike.md)); this plan keeps the **binary** guess (a guess
  either matches the anchor or doesn't) and adds free-form Q&A alongside it.
- **NOT** voice-to-text / TTS (platform dressing around a working Q&A core — post-PoC, parked in
  [`android-showcase-poc`](android-showcase-poc.md)).
- **NOT** replacing the lens clues — they stay as the fallback hint button.
- Keep it light-touch (the spike's whole lesson): no gate, just pre-filter + one answer call.

## Arbiter

A playtest read ([[feedback-good-clue-not-no-defects]], [[feedback-judge-content-not-shape]]): does the
shared box feel organic? Do questions get grounded answers + clean shrugs? Does the guess/question routing
surprise the player? Does Q&A + clues together make the place more guessable without giving it away
([[feedback-answer-leak-definition]])?

## Read-first

- `androidApp/.../game/GameSession.kt` (`submitGuess`, `askForClue`, `startPrefetch`, `OpenerInfo`),
  `GuessMatching.kt` (`matchesGuess`/`guessTokens`), `GameScreen.kt`, `GameState`,
  `SessionRecorder`/`GameSessionRecord`.
- `androidApp/.../harness/Prompts.kt` — `Persona.QA_VOICE`, `buildQaAnswerUserMessage`,
  `isLocationQuestion`, `QA_DEFLECT`.
- Spike: [`session-41-live-qa-spike`](../dev-logs/sessions/session-41-live-qa-spike.md).
