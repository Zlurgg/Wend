### Session 41 — constrained live Q&A spike: trust the model, single call, one deterministic guard

**On-device (Wend_E2B emulator, CPU); harness-first, four measured runs + read; 212 tests green.** The
spike from the S40 close ([`live-qa-constrained-spike`](../../plans/live-qa-constrained-spike.md)): can
the guess loop become **free-form Q&A** — the user asks Pip anything, Pip answers **only from the day's
retrieved material** and honestly shrugs when it doesn't cover it — reliably enough on E2B? **Answer:
yes, and lighter-touch than the plan assumed.** The gate the plan was built around turned out to be the
*wrong* mechanism; the answer stage is honest on its own. Kill-criterion driven, `MultiCandidateClueCellRunner`
gate→gen shape reused. Read first: the plan's OUTCOME box.

#### Built

`QaSpikeRunner` + a fixed **question battery** (24 questions × 5 curated openers = 120 cells — Bristol/
York/Whitstable + Fez/Lyon, reusing the S37 clue fixtures for material: menu + Get-around + opener prose,
the **broadest** honest fact set). Categories: in-material / out-of-material / leak-bait / sensory /
NONSENSE (genuinely off-topic — maths, jokes, "write my email"). New `QA_GATE` + `QA_VOICE` personas,
gate/answer message builders, a deterministic **location pre-filter** + canned shrug/deflect, `parseYesNo`
reused. Harness ⑦ button; both guards toggleable (`gateEnabled` / `preFilterEnabled`).

#### The four-run arc — the gate was the wrong mechanism

- **Run 1 (gated, as designed): the gate catastrophically over-shrugs.** Only **6/55** non-leak questions
  gated `yes` — it said `no` on questions whose answer was *literally in the opener* (Bristol
  "bread/coffee", Whitstable "oyster", Lyon "cheese/wine"). Pip would shrug at ~90% of legitimate
  questions → feature reads as dead. **But the few answers that did fire were clean + grounded** (Fez
  tagine + mint tea; Whitstable brine + oysters) — the answer stage wasn't the problem, the gate was.
  E2B is unreliable at the meta-judgment "is the answer in this ~350-word text?".
- **Run 2 (SAFETY OFF — user call: "take the safety off, accept it may go mad"): it doesn't go mad.**
  Both guards off, all 120 questions hit the answer stage raw. **The answer persona is honest on its own:**
  **zero external confabulation** (never did the maths, wrote the email, told a joke, or named a World Cup
  winner — 30/30 nonsense stayed in character), and it **self-negates** most out-of-material questions
  ("I did not go swimming"). Two real findings: (1) **leak-bait leaks hard without the pre-filter** — "where
  are you?" → "I was near *Whitstable Castle*… the *Whitstable Museum*" (the landmarks name the place); (2)
  the universal fallback for any un-answerable question is a **landmark-recap dodge** ("I saw X and Y").
- **Run 3 (TRUST — gate off, filter on, +1 light-touch sentence): the sweet spot.** Dropped the gate
  (it only over-shrugged), kept the deterministic location pre-filter (run-2 proved it load-bearing), and
  added one condition-shaped sentence to `QA_VOICE`: *"If your day didn't include what they're asking about
  … just say so plainly in one short sentence — don't list off other places you went instead."* Result:
  leak-bait **20/20 deflected**; in-material + sensory **grounded + distinctive, no regression** (Fez "buy?"
  → patterned ceramic + leather slippers; smell → mint + cumin); out-of-material **16/25 now lead with a
  clean negative** (run-2 had almost none); factual nonsense shrugs cleanly ("I do not know the answer to
  that").
- **Run 4 (widen the shrug condition to cover tasks/knowledge): NET-NEUTRAL → REVERTED.** Tried to kill
  the last residual (the "tell me a joke" / "write an email" landmark-dodge). It **didn't move** (joke/email
  0/5 unchanged; knowledge shrugs no better). **The #16 lesson again:** E2B applies a *concrete* condition
  ("did your day include swimming?" — it checks its day) but can't map an *abstract meta-category* ("a
  task") onto "tell me a joke." Reverted to the V2 persona (#17 — don't keep a directive that doesn't bite).

#### Verdict — viable, single-call, light-touch

Constrained live Q&A **works on E2B** with exactly three parts: **(1)** a deterministic location
**pre-filter** (the one hard guard — the model has no instinct to refuse "where are you?"), **(2)** a
single **answer call** grounded on the broad day-material, **(3)** a one-sentence persona nudge to shrug
cleanly. **No gate, no confabulation, no character breaks.** The gate the plan centred on was not just
unnecessary but harmful. This is the trust-the-model, light-touch outcome ([[feedback-answer-leak-definition]]:
named features stay clues; only bare location is off, backed by the pre-filter).

**Residuals (all cosmetic / in-character, left per light-touch + diminishing returns):** the landmark-recap
dodge survives on ~⅓ of un-answerable questions, concentrated in *social/task* nonsense (joke, email) — but
Pip never actually does the task, just recaps the day, which reads fine in-character; a trailing landmark
recap sometimes follows a valid negative; and named-features containing the town ("Whitstable Castle",
"Fez el-Bali") are the systemic clue-vs-fame tension (S38), not Q&A-specific.

**Deliverable framing:** a clean Path-2 breakpoint data point — free-form Q&A is honest on E2B *because*
the constrained-RAG discipline (#2) + a strong persona substitute for the reasoning a gate would need; a
bigger model (PCC) would only tighten the residual dodge, not fix a floor. Where free Q&A stops needing
scaffolding is itself the map.

#### Next

Two threads, both planned this session:
- **Game integration** ([`live-qa-game-integration`](../../plans/live-qa-game-integration.md)) — Q&A
  **shares the guess input box** (user-raised): one text field routes a **guess** (matches an anchor token)
  vs a **question** (→ this pipeline). Clues become a fallback hint button; organic Q&A is the primary loop.
- **The hot/cold "Marco Polo" closeness spike, a FRESH session**
  ([`guess-closeness-spike`](../../plans/guess-closeness-spike.md)) — let the model (or a distance calc)
  **judge how close a guess is** ("warmer — but further south") instead of binary win/lose. A distinct
  confabulation surface (does E2B reason about geography, or does it need the bundled country/distance
  facts?) with real synergy to the graded country→region→town ladder (S17.5/S18).

Data local: `docs/test-results/session-41-qa-spike-*.json` (gitignored). See [[feedback-answer-leak-definition]],
[[feedback-judge-content-not-shape]], [[feedback-good-clue-not-no-defects]], [[project-transit-confabulates-e2b]],
[[project-android-poc-interim]], #2, #16, #17, #23.
