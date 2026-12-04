# Wend

This repository is an **on-device AI feasibility investigation**, and Wend is the test bench — a
pocket-companion app where Pip goes out each day and writes about the trip, then the user guesses
where Pip went, built KMP + Compose Multiplatform with an on-device LLM. **The deliverable is
*answers*** about what is possible with small on-device AI for narrative products — a reusable
methodology, a breakpoint map, or a "don't bother yet, here's what works instead". **Wend the app is
not the goal; what gets learned on the way is**, and the future product is a separate build seeded by
planning docs derived from this work (S13.3).

**The app is verbal Geoguessr** (pivoted post-Probe-3, S10.5): read Pip's writeup, guess where Pip
went, ask for clues if stuck. The calm-postcard-reader framing is deprecated — see
[the conceit](#the-conceit-load-bearing).

**Branching — WORK ON `main`** (user, S81): this app *is* the testing harness for the real thing, so
there is nothing to isolate a spike from. A genuinely throwaway experiment is the exception and worth
saying out loud.

**The exception has been used twice:** `on-device-model-test` (S110–S128, merged `2294cc3`) and `planned-day` (S163–S173, merged
at S174 with its arms OFF; [`planned-day-trial`](docs/plans/planned-day-trial.md)). The agentic probe is the third: `agentic-day`, cut at S178 from `8d0ccbe`.

Read first: [`project-feasibility-investigation`](memory) and `docs/investigation.md` — they carry the
framing that prevents drift back to ship-thinking. Test bench design: `docs/specs/wend-v1.md` ·
Dev log: `docs/dev-logs/wend-devlog.md` · On-device AI: `docs/notes/on-device-ai-notes.md`.

## Current state (S182, 2026-12)

**S182 — THE RESEARCH PASS, BUILT OFF** (branch `agentic-day`, `f025d09`). `tools/test_totals.py`: **1001 tests** (29 `androidApp` + 972 Android-host),
**957 on Native**, **955 JVM**, **30 `generator`**, **129 js** (S165; game-rules untouched). Session:
[`session-182`](docs/dev-logs/sessions/session-182-the-research-pass-built-off.md). Plan: [`agentic-day-probe`](docs/plans/agentic-day-probe.md) §1d, §1h.

- **Built, 0 credits:** `fm-writer`'s echoed `research` task; arm `agentic-day-research`; `--replay-plans` (misses, plan and fed text checked); `--credit-ceiling`; Tavily 429 ⇒ HARNESS FAULT. Review: 7 defects behind green tests, fixed.
- **Hit rate (user):** S181 ~73% of paid searches fed a stop (84% with the town, 67% without). §1h: counters → heatmap in the coverage probe → a draw filter only once earned. 84 of 1,000 credits used.

## Where the history lives

**[`lessons.md`](docs/notes/lessons.md) — the EVIDENCE behind every standing rule.**
**[`tools.md`](docs/notes/tools.md) — what every tool is WRONG about.**
**[`session-close.md`](docs/notes/session-close.md) — how this file stays small; the close checklist is `/close-session`.**
**[`reading-results.md`](docs/notes/reading-results.md) — READ WHEN A BATCH LANDS**, before writing a
conclusion: what "good" means, the user's four axes, and what the counters provably cannot see.
**[`methodology-principles.md`](docs/notes/methodology-principles.md) — the evaluation-hygiene set**
(#5 single metrics, #14 scorer ≠ extractable, #25 the knowledge-stratified guesser spread).
**[`arc-map.md`](docs/dev-logs/arc-map.md) — one row per session; the index.** Go there to find *which*
session answers a question, then read that session file. `wend-devlog.md` is long-form capture, not an
index. **Read the one you need on demand; never carry them all.**

## Next session brief (S183) — THE HIT COUNTERS, `plan-spike` RESEARCH, SPIKE B

**It is the `@`-import below and it is already loaded — [`session-183-kickoff`](docs/plans/session-183-kickoff.md).
Do not restate it here.**

## Standing rules

**The TRIGGER lives here; the EVIDENCE lives in [`lessons.md`](docs/notes/lessons.md)** (S103) — one
line and a session citation, nothing more. **The TUNING-only rules — opener/clue/rail/prompt mechanics,
persona discipline, prompt patterns — moved to [`tuning-rules.md`](docs/notes/tuning-rules.md) at S134:
read it whole before changing any prompt, rail, gate or fetch; its `paths:` load it beside the main ones, and a file not listed there still owes the read.** **When you add a rule here, its derivation goes there.**
*(S106 re-enforced this: 83 rules had drifted back to a 242-byte mean.)*

*On measuring:*
- **A pre-registered check nobody can compute is not a check** — run it on the batch that showed the problem, and read the OUTPUT (S98/S101).
- **A baseline is a measurement**, so get it wrong *before* the batch (S98).
- **A test is blind along every axis it does not measure** (S96b).
- **A threshold separating a corpus by each item's WORST case does not separate every case** (S96b).
- **When an architecture changes what gets counted, the denominator moves silently** (S98, twice since).
- **When a harness corrects for a constraint, check which axis the READ depends on** (S95).
- **A fake only accurate enough for today's inputs goes vacuous silently** (S96).
- **A measured result is the HARNESS, not the sentence written about it afterwards** (S100).
- **A COUNTER can sit inside the range of the arm it was built to separate** (S101).
- **A harness must not be weaker than the thing it measures** (S101) — **a request string is not the instrument**: the schema held `.count(3)` under the open line; a new field to a separate binary needs an echo (S181).
- **Check the CODE before fixing the DATA** (S102).
- **A COUNTER COMPUTED AND NEVER SERIALISED IS A DEFECT NOBODY CAN COUNT** — `looping` since S113, ~10% of openers, invisible for 14 sessions (S125).
- **A DETERMINISTIC TRANSFORM NEEDS NO BATCH** — run the REAL function over the corpus; n=1,769 found what n=30 would have missed (S125).
- **PIN A VALUE WITH FIXTURES MEASURED BEFORE THE CHANGE** — labels read off the code cannot catch the change the code is about to make (S125).
- **A NEW instrument is an unread instrument** — validate BOTH directions on known answers (S102/S103).
- **A fix and its instrument written in one sitting means nothing independent read the instrument** (S103).
- **A check on the INPUT to a fix is not a check on the fix** (S103).
- **A status line about ONE SESSION becomes a CONSTRAINT when read in the next** (S104).
- **A DEFECT THAT PUSHES TOWARD THE EXPECTED ANSWER is what an audit column must catch** (S105).
- **A CORPUS-WIDE COUNT CAN DESCRIBE A DEAD ARCHITECTURE** — break it down by session (S106).
- **A PROBE RUN AT THE WRONG CONSTANT REPORTS THE ANSWER THAT STOPS YOU LOOKING** (S106).
- **ONE DRAW IS NOT A BAND** — get the between-draw spread before calling an arm a regression (S107).
- **A COST FIGURE INHERITS THE HARDWARE IT WAS MEASURED ON** — the 273 s/run was emulator-CPU; device-GPU is **120 s** (S109/S110).
- **THE SIMULATOR'S MODEL IS THE HOST'S, SO A HOST OS UPDATE IS A MODEL CHANGE** — iOS 26.5 failed 15/15 `promptTemplateNotFound` after macOS 27.2; a failure uniform across every anchor is the environment before the prompt (S132).
- **A UI LABEL THAT NAMES A MODEL IS A CLAIM ABOUT THE MODEL** — print what was verified, or say nothing was (S110).
- **AN ASSERTED INTERVAL IS NOT A MEASURED ONE** — take elapsed time from the artefacts, not the account (S110).
- **A FAILURE THAT WRITES NO RECORD IS A MEASUREMENT YOU DO NOT HAVE** — log the size before the call (S112).
- **MATCHED ON ONE AXIS IS NOT MATCHED** — place ⇏ input (freeze the whole fetch), prompt ⇏ seed; an UNSEEDED arm cannot answer a prompt question at all (S112/S113/S120).
- **A CONTROL ARM'S JOB IS TO COME BACK IDENTICAL** — if it does not, find the moving input before reading any other row (S112).
- **A RATE AND A SET ARE DIFFERENT FINDINGS** — 5/20 → 6/20 with 9 of 10 anchors changing side is *uncontrolled*, not *unchanged* (S112).
- **A CONTROL ROW MUST SEPARATE THE ARM'S VARIABLE FROM A DRIFTING INPUT — AND SPLIT AGAIN WHEN THE VARIABLE MOVES INSIDE IT** — four times now: task line, menu, pin block, placebo heading (S113/S117/S118/S119).
- **CHECK THE DENOMINATOR BEFORE READING THE NUMBER** — a baseline on a different one is not a baseline; a null needs its control EXERCISED (1/30 vs 8/30 voided S118's row); a corpus row at n=12 scores 0 where n=30 scores 24; and **one nobody checked survives nine sessions** — *"0 of 3 rescued"* was quoted S112→S120 and the corpus held **226** (S106/S107/S119/S120/S121).
- **A SURFACE NO BATCH READS KEEPS ITS DEFECTS** — the reveal headline has been wrong since S63 (S115); **and a ROW nothing served kept only the fields its counters needed** — the unserved clue had no mask from S123 to S132, when the web game became the first thing to serve it.
- **A SWEEP THAT VIOLATES THE POLICY IT IS TESTING MEASURES ITS OWN PROBE** — the 42-URL 429 was its own footprint (S115).
- **"DO NOT CHANGE ON ONE FINDING" IS ALSO A RULE ABOUT CONCLUDING** — S116 formed three n=1 reads and the corpus killed all three.
- **A COUNTER THAT MEASURES DEFECTS CANNOT SEE A BROKEN GAME** — 4 of 12 wrong-place/unreadable openers scored clean on every counter we own (S117).
- **A FAILED INSTRUMENT'S NUMBER IS NOT PUBLISHED** — record that it failed and why; S117's different-town rate counted `Marin County` and `District`.
- **A FAILURE CLUSTERED ON TWO ANCHORS IS NOT A RATE** — 3 of 32 TOWN rows is 9.4% and describes a uniform failure that is not there; check whether the numerator is spread or clumped (S127).
- **A COMPLETION CONDITION MUST KEY ON WHAT IS WRITTEN, NOT WHAT HAS STARTED** — an idle window is a FAILURE signal, never a completion one; it cost game 10 of 10 (S128).
- **A RATE THAT IS 0/12 TWICE CAN BE 8/30** — a small draw can MISS a failure, not just widen its interval (S118).
- **TWO HUMAN READS OF ONE BATCH DISAGREE ON ~2 OF 12** — quote the BROKEN count; `good` is not comparable across sessions (S118); **a reader's base moves with its rubric** (generic reactions 9 vs 16 on fresh controls), so only the pair within a batch carries (S166).
- **TWO SUBAGENT READERS ON ONE PROMPT ARE ONE READER** — 99% voice / 98% invented agreement over 412 clues; vary the reader, model or rubric — Sonnet on a claim rubric read 90.4% (S158/S159).
- **A VERDICT ROW THE ARM CANNOT MOVE IS A BAR NO ARM CAN PASS** — clue fact value is set by the user message, not the clause; guard it as a veto (S158).
- **PRE-REGISTER THE ROW THE FIX COULD BUY ITS WIN WITH**, not only the row it should move — the floor arm passed its primary row and tripled runaways (S121); **guard a count from BOTH sides** — the open count won by planning ONE stop (S181).
- **A STALL WINDOW MUST CLEAR THE SLOWEST LINK** — a fetch, not the decode — **and a stall must not destroy the batch**: `set -e` aborted before the copy (S121).
- **A DISPLAY-ONLY TRANSFORM MUST BE RECORDED BESIDE THE RAW** — `masked_text`, because the policy is Kotlin and the reader is not (S115 → S123).
- **A NULL ON A CELL NOBODY VISITED IS NOT A NULL** — print the coverage table; the country rung never banded WARM in either batch, and that is the cell that broke in play (S123).
- **ADD THE COMPONENTS UP — AND IT NAMES THE OPERATION, NOT THE OPERANDS** — S120 carried an inflated total for four commits; S126's *777 = 21 + 756* was arithmetically exact and used the NATIVE count as the SHARED one, so the check could not see it (S115/S120/S126).
- **A RECORD FIELD THAT NAMES HARDWARE IS A CLAIM ABOUT IT** — 552 games said `iPhone 17 Pro`; none ran on a phone (S110 → S119).
- **A STAGE KEYED ON AN UPSTREAM OUTPUT CANNOT BE REPLAYED ACROSS ARMS** — replayed clue slices were cut around APPLE's opener: 11 strong clues repeated their own opener, and the re-deal moved 31 of 45, not 9 — re-run the stage for every row (S133).
- **A PERMISSION FIX CAN CHANGE A BIT YOU DID NOT LOOK AT** — `chmod 777` cleared setgid and locked a 3½-hour batch on the emulator; list the whole mode before and after (S133).
- **A FIGURE THAT ENTERS AT A PLANNING DOC GETS LAUNDERED INTO THE DELIVERABLE** — `instruct_300m` is nowhere in the record (S119); S131's *"clue prompts are not serialised"* was false, `fed_slice = userMsg` (S132).
- **EXONERATE A CHANGE BY DIFFERENTIAL, NOT BY ARGUMENT** — diff the same anchor before and after; reading the diff is not a differential (S111 → S119).
- **THE ARM YOU MEASURE MAY NOT BE THE ARM THE APP PLAYS** — and **the default MOVED at S121**, so every Apple number before it was taken on `baseline`; the first host game ran on `buildGameSession`'s `baseline` default (S119/S121/S137). **S162: one default PER MODEL ROUTE** (`armRailsFor(route, name)`: Apple = web + iOS, Bonsai = Android), and the builder default is gone.
- **A DEFECT ONLY RUNNING IT CAN FIND IS NOT REACHABLE FROM A PASSING BUILD** — S114: two layout faults. S115: **eight, including a reveal that crashed every game**, behind 604 green tests. **S126: two UI changes compiled, passed 791 tests and changed NOTHING on screen** — verify the pixels against FIXED content, because waiting on a draw that fires ~half the time is an unbounded gamble.
- **A DOC COMMENT DESCRIBING A MECHANISM IS NOT EVIDENCE THE MECHANISM EXISTS** — the flag's *"render-side blur"* was written in the KDoc and never implemented (S126), **built on both platforms at S128** after it shipped a legible flag.

*On deciding:*
- **Probe the data before picking the fix** — S96 went against 3 of its kickoff's 4 recommended fixes.
- **A constraint written before anyone counted is not a constraint, and neither is a RELAXATION** (S79/S97/S99).
- **Know WHY a term is withheld: unearned, or resolving** — they disagree where the chain degrades (S99).
- **DO NOT TUNE THE EDGE CASES** (user, S105).
- **Specificity is where a falsehood becomes both detectable and damaging** (S101).
- **LEAK BY FAME IS ACCEPTED** under *derive, don't hand*: get the player to the answer, don't stump them (user, S105).
- **THE SOURCE'S RESIDENT REGISTER IS ACCEPTED TOO** — *"I'm proud to be from Buffalo"*, **0.6%** of openers, is what feeding retrieved prose costs; **filtering it is not worth it** (user, S126). Measured, decided, **do not re-open**.
- **THE THIN CLUE NEEDS NO FIX** — reading all 68 leaves **2 of 1,343** genuinely broken, and every candidate mechanism fails its own risk row: best-of-N by the back door, a tie on `named` that cannot be ranked, a length row blind in both directions, or `seam`'s already-measured 7-and-7 relocation. **It belongs to the guardrail question, not its own** (S126). **Do not re-open.**
- **THE STOCK DAY-END CLOSE IS ACCEPTED** — tried twice; dropping *"last"* thinned the opener, aiming at *a place* cost famous pins (38 → 29). A row on every opener arm, never a target (user, S176). **Do not re-open.**
- **A LEAK IS RELATIVE TO THE RUNG THE PLAYER HAS RESOLVED** — naming the country in a TOWN-rung clue gives away nothing, so do not count a unit at or below the current rung (user, S121).
- **THE STRIP IS GONE FROM THE DEFAULT — THE MASK COVERS INSTEAD** (user, S125): excision made mush, fed the damage back as the register, left visible residue on the player's screen AND still let a handed name carry the answer through. **Four rules closed at once**; they fire again only if `maskAnswerTerms` is turned off, and their evidence is in [`lessons.md`](docs/notes/lessons.md) (S102/S103/S106/S107/S120/S121/S122 → S125).
- **DO NOT CHANGE ON ONE FINDING** (user, S106) — a user request and a structural count are not findings; build it, test it, leave it OFF, pre-register the read.
- **The COST half of a decision can ship on one well-exercised run; the BENEFIT half cannot** (S106).
- **A CONTROL REBUILT BESIDE ITS SUBJECT DRIFTS — DERIVE IT** — the default gained three rails and its hand-built control gained none, silently (S111 → S125).
- **THE MESSAGE THAT ENDS THE GAME IS A STATEMENT OF FACT, NOT VOICE** — telling the model it is the last guess is not the same as not asking it (S124 → S125).
- **A RECORD STORES FIELD VALUES, NOT THE ARM NAME** — deleting a name breaks the RE-RUN, never the READ (S125).
- **A JUSTIFICATION'S SCOPE IS PART OF THE RULE** — check the code applies the condition the reason assumed (S109; the reveal's *"Show me"* reason does not cover running out, S115).
- **A dependency bump that only breaks compilation is the easy kind**; a deliberate upgrade is work, not stray state (S103).
- **WHEN TWO ARMS EXIST TO BE COMPARED, THE WIRING IS PART OF THE EXPERIMENT** — one factory; the generator is the only thing an arm may vary (S111).
- **A CONSTANT IS A RAIL TOO** — ask what a borrowed number's JOB is; a surface definition travels, a compensation constant does not (user, S112; a zoom tuned against another viewport, S115).
- **MATCH THE ARMS ON GENERATION POLICY, SUBTRACT ONLY THE RAILS** — an uncapped arm and a capped one measure the harness (S112).
- **A NATIVE FRONT-END IS NOT A 1:1 PORT** (user, S114) — share the MEANING of a state, never its presentation; port only what a playtest asks for.
- **PREFER LEAKS TO MUSH — sometimes games are just easy** (user, S116); **never menu-filter or name-strip** ([[feedback-answer-leak-definition]], and S116 built it anyway).
- **A USER'S SYMPTOM REPORT IS EVIDENCE ABOUT THE SYMPTOM, NOT THE CAUSE** — chase the description, not the theory (S115).
- **WHAT WE KNOW ABOUT THE APPLE MODEL IS IN [`the verdict`](docs/notes/apple-foundation-model-verdict.md)** (S120) — its decoder surface and what it exposes, the three tuning tiers and which rails are load-bearing, its leak and recitation behaviour against Bonsai, and the guardrail that fails closed. **Read it before tuning this model or quoting a number about it.**
- **THE MODEL'S GUARDRAIL IS AN OUTPUT LIKE ANY OTHER** — read for it, or it ships as the persona: *"I'm just a bot"*, 4 of 48 (S123).
- **A CONSTANT JUSTIFIED BY A SYMMETRY MUST COMPUTE THE SYMMETRY** — the landmark disc claimed the bullseye's radius and hardcoded 25 km (S109 → S123).
- **A COUNT THAT IS FLAT ACROSS EVERY SESSION IS THE ARCHITECTURE, NOT A REGRESSION** — 652 of 654, S102→S123 (S124).
- **A MESSAGE GENERATED BEFORE THE STATE IT DESCRIBES IS BLIND TO IT** — the verdict was written before `spentAfter`, so all 155 games invited another guess (S124).
*On the code:*
- **A CONSTANT TUNED AGAINST ONE FRONT-END'S RENDER IS WRONG ON THE OTHER** — the 12-px flag needs iOS's blur to cover anything; Android had the width and none of it and shipped a legible flag (S126 → S128).
- **A CAMERA BOX FROM RAW `min`/`max` CANNOT CROSS THE ANTIMERIDIAN** — a 2,200 km miss framed as 544° (S125).
- **STORE STRUCTURED DATA STRUCTURALLY** — terms joined and split on `", "` corrupt `Washington, D.C.`, the one anchor the field exists for; a join is a display format (S127).
- **A VERDICT MUST SEPARATE THE RUNG FROM THE DISTANCE** — a wrong country is wrong at any distance, and a positive distance phrase beside it gets read as the verdict: *"Oh, you're right"* (S123).
- **A WIN LINE MUST NOT CLAIM MORE PRECISION THAN THE WIN HAD** — four wins at 14–18 km were told *"exactly where I went"* (S123).
- **AN HTML ENTITY IS TEXT TO THE MODEL** — `10&nbsp;km` was fed, copied and served; decode at the fetch (S123).
- **A FALLBACK PROMOTED TO THE ONLY PATH INHERITS THE PRIMARY'S GUARANTEES** — the page's stock verdict lines skipped S123's ladder-first, which lived in the model's prompt: *"So warm!"* for a wrong country (S143).
- **A proxy that holds by a timing accident stops when you fix the timing** (S98).
- **Making a stub real can open a hole its SPEED was hiding** (S97).
- **A structure safe because only one case exists stops being safe at the second** (S99).
- **A check scoped to the wrong set reports red on a healthy build** (S99, twice).
- **AN IMAGE CHANNEL FAILS INVISIBLY** — no text counter has anything to scan; `?width=` or an empty bubble (S108).
- **A UI LABEL BUILT FROM A RUNG'S `name` PRINTS THE ANSWER** — the question lives on the KIND (`RungKind.huntingQuestion`, S114).
- **A SECOND HAND-WRITTEN COPY IS A SECOND CHANCE TO PICK THE WRONG FIELD** — shared projection, not a per-platform one (S114).
- **A DROPPED GUARD IS A PORT DEFECT WITH NOTHING LEFT TO COMPILE** — read the source for its REASONS, not its behaviour (S111→S115).
- **AN ENUMERATED LIST OF SURFACES IS ONLY AS GOOD AS WHAT WAS PUT ON IT** — a mechanic in an argument list is not a view (S115).
- **DEAD-CODE ELIMINATION IS NOT A LEAK CHECK** — Kotlin/Wasm kept all 44 top-level `const val String`s whether referenced or not; grep the BUNDLE, and keep the method out of the page's module by structure (S137).
**Do not re-litigate — ONE list, and this is it.**

*Design axioms:* **ONLY USE A RULE OR LIMITATION IF WE NEED IT** — absence is the default and a rail must be earned on THIS model's evidence; Apple uncapped is correct behaviour, not a gap ([[feedback-rails-must-be-earned]], user S120) · **derive, don't hand** (user, S85) — the player working the answer out of a named
thing **is** the game; exposure is an accepted cost, mush is the enemy · the guess is a **map pin +
Haversine** and **the model never referees** ([[e2b-voice-not-referee]]) · anchors are a **filter, not
a curated list** ([[feedback-dont-curate-anchors]]) · **rails are checked against the data they
police** ([[feedback-answer-leak-definition]]) · **this repo is the bench; the product is a clean
separate build** ([[feedback-session-separation]]).

*Method:* **FRESH ANCHORS PER COMPARISON, PAIRED WITHIN IT** (user, S112-close) — `run_ios_arm.sh
pass` draws its own list, replays every arm over it, and never uses it again. The two halves are
separable and both matter: **fresh per pass** is what stops the sample being fitted
([[feedback-fresh-anchors-each-pass]]; S112's reused list was a standing invitation to it), and
**paired within** is what removes place variance, the largest noise term by a distance. **Sizing:** a
25%→5% change is 1.4 sd at n=12 and 2.3 sd at n=30 ⇒ **n=12 steers, n≈30 concludes.**

*Settled parameters and mechanics* — **the closed questions, unloaded to [`settled.md`](docs/notes/settled.md)** (S125): the opener prompt's naming and voice, `ITINERARY_ATTEMPTS`/`VERDICT_ATTEMPTS`/`CLUE_GENERATIONS_MAX`, the dedup boundary, the framing and image rules, the pin lift. **Read it before changing one of them.**

**Carried, unresolved — [`carried.md`](docs/notes/carried.md)** — the Bonsai arm and the clue side,
**parked since the bench stopped** (S134); check it when the blind read flags a defect, since most are already named there.

## Parked, settled, and the doc index

**How this file is kept small and the `@`-import convention live in
[`session-close.md`](docs/notes/session-close.md), the checklist in `/close-session`** — every instruction
in them fires once, at the end of a session, so carrying them in every context window was itself the problem (S106).

**Active `@`-load** (the live arc — exactly one doc; if a second is ever wanted, say why out loud):

@docs/plans/session-183-kickoff.md

**Tools — the index moved to [`tools.md`](docs/notes/tools.md)** (S115): what each tool ANSWERS and
what each is WRONG about are one lookup, and a lookup table does not need to be auto-loaded — S106's
own reasoning for moving [`plans/README.md`](docs/plans/README.md), applied to the second one.
**One entry stays here, because it is a warning you need BEFORE you act, not before you believe a
number:** `tools/pull_records.sh` pulls the device's records THEN clears, as one step — **never run
the bare `rm` on `game-sessions/`** ([[feedback-clear-device-records-after-pull]]); it destroyed a
live batch once.

**The live plans are [`web-game-and-site`](docs/plans/web-game-and-site.md)** (S131→) **and [`web-generator-kmp`](docs/plans/web-generator-kmp.md)** (S136→, the generator and web target). The old road — run
store + backfill, agentic A/B, Track-B — is **parked** in [`session-roadmap`](docs/plans/session-roadmap.md)
and re-opens only if the demo's read says an app is worth building.

**Plans — the index moved to [`docs/plans/README.md`](docs/plans/README.md)** (S106): it is a lookup
table, and a lookup table does not need to be auto-loaded. The live docs are the `@`-import above and
the plan; closed session kickoffs are in `docs/plans/archive/` (S134).

**Parked, not blocking — [`carried.md`](docs/notes/carried.md)** (S120), needed when someone asks *what
is parked*, never at a session start. **The one item with a rule attached:** the guesser-eval is
**explicit request only** ([[feedback-guesser-eval-explicit]]).

## The conceit (load-bearing)

Pip *really goes*. Never "imagined", "dreamed", or "in my head". One mode: Pip's grand day out, anywhere in the world (drawn worldwide; v1's UK limit belonged to a deprecated build). The user guesses where Pip went — that's the loop. **Mystery is the entire app now, not a 10% toggle.** Applies to all generated copy, persona prompts, UI text, and store listing.

**Pip is the user's mini-me — adventuring in their stead, not with them.** Every opener / clue / note Pip writes is implicitly addressed to the user (Pip's "back home"). Prompts must never invite the model to fake intimacy or invent a third-party recipient — no *"someone you miss,"* no *"a friend back home,"* no faux greetings to invented people. The user is the someone. The relationship doesn't need to be named; the implicit address is enough.

**Pip writes for a friend who already knows where Pip is.** Critical for the guess-mode framing — the opener should never *headline* the guessing ("I went somewhere today, can you tell where?"). That gets stale after the first read. Pip writes as if to a friend who knows. The user knows they're playing the game; the prompt doesn't break the fourth wall.

## Workflow

- **Every tuning pass draws FRESH random anchors** ([[feedback-fresh-anchors-each-pass]], S77). Never
  iterate scaffolds against a fixed set — that fits the sample, not the problem. Host tool:
  `~/StudioProjects/quant-spike/draw_anchors.py` (drawn, never picked). **Fixes must be general, never
  tailored to what one place did.** Before tuning on a metric, check its between-draw variance against
  its between-scaffold variance — S77 measured ~20pp vs 0–3pp for opener naming, i.e. that metric
  cannot discriminate scaffolds at n=10. And before building a fix for an observed failure, check how
  often it actually occurs on unseen data.
- **At session close, the user runs `/close-session`:** three things and only three, then swap this file's
  *Current state* and its `@`-import. The `@`-import convention, the context budget and the prune taxonomy
  are in **[`session-close.md`](docs/notes/session-close.md)** — read it at the close, not before.
- When corrected, ask: "should this go in CLAUDE.md?" Update before continuing if yes.
- Plan mode for risky changes (LLM wrapper, `expect/actual`, multi-file refactors). Just do it for
  small/clear scope.
- /clear between unrelated tasks. Subagents for codebase exploration when context fills.
- Adversarial review (fresh subagent vs diff + plan) before claiming non-trivial work done.

## Verification

Every meaningful task ends with something runnable: build passes, tests pass, screenshot matches, or a documented sample (e.g., postcards captured verbatim in the dev log). "Looks done" is not enough. **`.claude/hooks/` blocks a commit of Kotlin with no newer, passing test report; `tools/test_totals.py` prints the suite totals, so quote it and do not add by hand.**

## The three routes, and what loads with each (user, S120)

**A narrator is a ROUTE, and only the route in use should be loaded.** Three, mutually exclusive per
device, each owning its own doc — **arm-specific findings go to the route's doc, never into this file**:

| route | where it runs | its knowledge |
|---|---|---|
| **Apple `SystemLanguageModel`** | iOS 26+ with Apple Intelligence | [`the verdict`](docs/notes/apple-foundation-model-verdict.md) |
| **Bonsai — llama.cpp via JNI** | Android, **and older iOS with no on-device model** | [`carried.md`](docs/notes/carried.md) · [`on-device-ai-notes`](docs/notes/on-device-ai-notes.md) |
| **Android on-device (ML Kit/AICore)** | blocked on hardware (S110) | [`session-110`](docs/dev-logs/sessions/session-110-the-capability-check.md) |

That is what keeps the standing rules **methodology** — measured: **137 of 144 are arm-independent**.

**Each route has its own DEFAULT arm** (user, S162): `armRailsFor(route, name)` — Apple = `APPLE_DEFAULT`, Bonsai = `ArmRails.DEFAULT`.
A finding moves into a route's default only on that model's evidence; a new model gets a new arm, tailored from these lessons and
re-earned ([`lessons.md`](docs/notes/lessons.md), S162).

**True across routes:** Bonsai is GPU-first on Adreno OpenCL, and **`-PwendOpencl` failure is SILENT**
(a bundled `libOpenCL.so` shadows the vendor driver ⇒ CPU at ~1/3 speed) — **read the reported backend
on a device run, never infer it** (S75). **LiteRT-LM and MediaPipe are gone** (S80) — never reach for
`tasks-genai` or `litertlm-android`. `AppleNarrator` is a **Swift class conforming to the exported
`PlaceNarrator`**; the `expect/actual` set is `Log`, `foldDiacritics`, `currentDeviceInfo`,
`deviceUsesMiles`, `getPlatform`, and that is the whole list (S111) — **since S140 a new one in `shared` owes
Android, iOS and JVM actuals; `deviceUsesMiles` lives in `game-rules`, which owes js as well.**

## Code style

(populate as patterns emerge — don't pre-emptively guess)
