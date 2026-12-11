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

**Branching — work on `main`** (user, S81): this app *is* the testing harness for the real thing, so
there is nothing to isolate a spike from. A genuinely throwaway experiment is the exception and worth
saying out loud.

**The exception has been used three times:** `on-device-model-test` (S110–S128, merged `2294cc3`) and `planned-day` (S163–S173, merged
at S174 with its arms OFF; [`planned-day-trial`](docs/plans/planned-day-trial.md)). The agentic probe is the third: `agentic-day`, cut at S178 from `8d0ccbe`.

Read first: [`project-feasibility-investigation`](memory) and `docs/investigation.md` — they carry the
framing that prevents drift back to ship-thinking. Test bench design: `docs/specs/wend-v1.md` ·
Dev log: `docs/dev-logs/wend-devlog.md` · On-device AI: `docs/notes/on-device-ai-notes.md`.

## Verify

Every meaningful task ends with something runnable: build passes, tests pass, screenshot matches, or a
documented sample (e.g., postcards captured verbatim in the dev log). "Looks done" is not enough.

- `./gradlew :shared:testAndroidHostTest` — the main suite (shared logic, harness, prompts). One class:
  `--tests '<Class>'`; add `--rerun` when Gradle calls it up to date.
- `./gradlew :shared:iosSimulatorArm64Test` (Native) · `:shared:jvmTest` (JVM) · `:generator:test` ·
  `:game-rules:jsTest` (only when `game-rules` changes) · `:androidApp:testDebugUnitTest`.
- `tools/test_totals.py` prints the suite totals from the reports: quote it, never add by hand, and read
  the date beside each suite.
- **A hook blocks a commit of Kotlin with no newer, passing test report** (`.claude/hooks/tests_fresh.py`).
  It proves some suite ran, not all of them; Swift is outside it.

## Current state (S186, 2026-12)

**S186 — the MapKit arm: built OFF, paired, and it wins on a list it mostly reads from the top** (branch `agentic-day`, `6e4357a` `efa8e57`).
`tools/test_totals.py`: **1032 tests** (29 `androidApp` + 1003 Android-host), **859 Native**, **857 JVM**, **38 `generator`** (androidApp and
game-rules not re-run, untouched). Session: [`session-186`](docs/dev-logs/sessions/session-186-the-mapkit-arm.md); output: [`mapkit-arm`](docs/plans/mapkit-arm.md).

- **`agentic-mapkit`:** a MapKit list → pass 1 with no tools → the harness fetches each stop's detail (Wikipedia joined by coordinates, else
  the web) → main's writer. **Paired n=12: wrong town 0/12 (main 3/12), 0 lost, blind reads 9 of 12 to the arm** (two subagents; the user's open).
- **Not yet attributable:** 28 of 36 stops were `see1`/`see2`/`eat1`; every defect came via the web fallback; MapKit can't feed the web game
  (licensing, user).
- **Tavily:** 35 credits this session; the account not read.

**Housekeeping (2026-12-07, unnumbered, done on `main` and merged here):** setup checked against the Claude Code
best-practices reference, then a prompt audit. Guard hooks fail closed (`onFailure: "block"`, crash ⇒ exit 2)
and the commit gate runs only on commits; a Verify block; *On the code* and the cross-route facts moved to
`.claude/rules/code-rules.md` (path-scoped); the doc index folded into one list; `tuning-rules.md`'s stale
header fixed and its roadmap section moved to `session-roadmap.md`. **Resolved (user):** `tuning-rules.md`'s
pattern 1 now keeps the grounding (never invent a place) and says a pick from a fed list is position, not choice. The rule triggers are now bold sentence case (caps only for labels); `/close-session` says so.

## Next session brief (S187) — THE MAPKIT LESSONS ON OPEN DATA, OFF THE WIKI (re-scoped by the user)

**It is the `@`-import below and it is already loaded — [`session-187-kickoff`](docs/plans/session-187-kickoff.md).
Do not restate it here.**

## Standing rules

**The trigger lives here; the evidence lives in [`lessons.md`](docs/notes/lessons.md)** (S103) — one
line and a session citation, nothing more. **The tuning-only rules — opener/clue/rail/prompt mechanics,
persona discipline, prompt patterns — moved to [`tuning-rules.md`](docs/notes/tuning-rules.md) at S134:
read it whole before changing any prompt, rail, gate or fetch; its `paths:` load it beside the main ones, and a file not listed there still owes the read.** **When you add a rule here, its derivation goes there.**

*On measuring:*
- **A pre-registered check nobody can compute is not a check** — run it on the batch that showed the problem, and read the output (S98/S101).
- **A baseline is a measurement**, so get it wrong *before* the batch (S98).
- **A test is blind along every axis it does not measure** (S96b).
- **A blind read leaks through any stage the arms share** — a replayed plan made the pair obvious and main the odd one out; split the read by the variable (S184).
- **A threshold separating a corpus by each item's worst case does not separate every case** (S96b).
- **When an architecture changes what gets counted, the denominator moves silently** (S98, twice since).
- **When a harness corrects for a constraint, check which axis the read depends on** (S95).
- **A fake only accurate enough for today's inputs goes vacuous silently** (S96).
- **A measured result is the harness, not the sentence written about it afterwards** (S100).
- **A counter can sit inside the range of the arm it was built to separate** (S101).
- **A harness must not be weaker than the thing it measures** (S101) — **a request string is not the instrument**: the schema held `.count(3)` under the open line; a new field to a separate binary needs an echo (S181).
- **Check the code before fixing the data** (S102).
- **A counter computed and never serialised is a defect nobody can count** — `looping` since S113, ~10% of openers, invisible for 14 sessions (S125).
- **A deterministic transform needs no batch** — run the real function over the corpus; n=1,769 found what n=30 would have missed (S125).
- **Pin a value with fixtures measured before the change** — labels read off the code cannot catch the change the code is about to make (S125).
- **A new instrument is an unread instrument** — validate both directions on known answers (S102/S103).
- **A fix and its instrument written in one sitting means nothing independent read the instrument** (S103).
- **A check on the input to a fix is not a check on the fix** (S103).
- **A status line about one session becomes a constraint when read in the next** (S104).
- **A defect that pushes toward the expected answer is what an audit column must catch** (S105).
- **A corpus-wide count can describe a dead architecture** — break it down by session (S106).
- **A probe run at the wrong constant reports the answer that stops you looking** (S106).
- **One draw is not a band** — get the between-draw spread before calling an arm a regression (S107).
- **A cost figure inherits the hardware it was measured on** — the 273 s/run was emulator-CPU; device-GPU is **120 s** (S109/S110).
- **The simulator's model is the host's, so a host OS update is a model change** — iOS 26.5 failed 15/15 `promptTemplateNotFound` after macOS 27.2; a failure uniform across every anchor is the environment before the prompt (S132).
- **A UI label that names a model is a claim about the model** — print what was verified, or say nothing was (S110).
- **An asserted interval is not a measured one** — take elapsed time from the artefacts, not the account (S110).
- **A failure that writes no record is a measurement you do not have** — log the size before the call (S112).
- **Matched on one axis is not matched** — place ⇏ input (freeze the whole fetch), prompt ⇏ seed; an unseeded arm cannot answer a prompt question at all (S112/S113/S120).
- **A control arm's job is to come back identical** — if it does not, find the moving input before reading any other row (S112).
- **A rate and a set are different findings** — 5/20 → 6/20 with 9 of 10 anchors changing side is *uncontrolled*, not *unchanged* (S112).
- **A control row must separate the arm's variable from a drifting input — and split again when the variable moves inside it** — four times now: task line, menu, pin block, placebo heading (S113/S117/S118/S119).
- **Check the denominator before reading the number** — a baseline on a different one is not a baseline; a null needs its control exercised (1/30 vs 8/30 voided S118's row); a corpus row at n=12 scores 0 where n=30 scores 24; and **one nobody checked survives nine sessions** — *"0 of 3 rescued"* was quoted S112→S120 and the corpus held **226** (S106/S107/S119/S120/S121).
- **A surface no batch reads keeps its defects** — the reveal headline has been wrong since S63 (S115); **and a row nothing served kept only the fields its counters needed** — the unserved clue had no mask from S123 to S132, when the web game became the first thing to serve it.
- **A sweep that violates the policy it is testing measures its own probe** — the 42-URL 429 was its own footprint (S115).
- **"Do not change on one finding" is also a rule about concluding** — S116 formed three n=1 reads and the corpus killed all three.
- **A counter that measures defects cannot see a broken game** — 4 of 12 wrong-place/unreadable openers scored clean on every counter we own (S117).
- **A failed instrument's number is not published** — record that it failed and why; S117's different-town rate counted `Marin County` and `District`.
- **A failure clustered on two anchors is not a rate** — 3 of 32 TOWN rows is 9.4% and describes a uniform failure that is not there; check whether the numerator is spread or clumped (S127).
- **A completion condition must key on what is written, not what has started** — an idle window is a failure signal, never a completion one; it cost game 10 of 10 (S128).
- **A rate that is 0/12 twice can be 8/30** — a small draw can miss a failure, not just widen its interval (S118).
- **Two human reads of one batch disagree on ~2 of 12** — quote the broken count; `good` is not comparable across sessions (S118); **a reader's base moves with its rubric** (generic reactions 9 vs 16 on fresh controls), so only the pair within a batch carries (S166).
- **Two subagent readers on one prompt are one reader** — 99% voice / 98% invented agreement over 412 clues; vary the reader, model or rubric — Sonnet on a claim rubric read 90.4% (S158/S159).
- **A verdict row the arm cannot move is a bar no arm can pass** — clue fact value is set by the user message, not the clause; guard it as a veto (S158).
- **Pre-register the row the fix could buy its win with**, not only the row it should move — the floor arm passed its primary row and tripled runaways (S121); **guard a count from both sides** — the open count won by planning one stop (S181).
- **A stall window must clear the slowest link** — a fetch, not the decode — **and a stall must not destroy the batch**: `set -e` aborted before the copy (S121).
- **A display-only transform must be recorded beside the raw** — `masked_text`, because the policy is Kotlin and the reader is not (S115 → S123).
- **A null on a cell nobody visited is not a null** — print the coverage table; the country rung never banded WARM in either batch, and that is the cell that broke in play (S123).
- **Add the components up — and it names the operation, not the operands** — S120 carried an inflated total for four commits; S126's *777 = 21 + 756* was arithmetically exact and used the native count as the shared one, so the check could not see it (S115/S120/S126).
- **A record field that names hardware is a claim about it** — 552 games said `iPhone 17 Pro`; none ran on a phone (S110 → S119).
- **A stage keyed on an upstream output cannot be replayed across arms** — replayed clue slices were cut around Apple's opener: 11 strong clues repeated their own opener, and the re-deal moved 31 of 45, not 9 — re-run the stage for every row (S133).
- **A permission fix can change a bit you did not look at** — `chmod 777` cleared setgid and locked a 3½-hour batch on the emulator; list the whole mode before and after (S133).
- **A figure that enters at a planning doc gets laundered into the deliverable** — `instruct_300m` is nowhere in the record (S119); S131's *"clue prompts are not serialised"* was false, `fed_slice = userMsg` (S132).
- **Exonerate a change by differential, not by argument** — diff the same anchor before and after; reading the diff is not a differential (S111 → S119).
- **The arm you measure may not be the arm the app plays** — and **the default moved at S121**, so every Apple number before it was taken on `baseline`; the first host game ran on `buildGameSession`'s `baseline` default (S119/S121/S137). **S162: one default per model route** (`armRailsFor(route, name)`: Apple = web + iOS, Bonsai = Android), and the builder default is gone.
- **A defect only running it can find is not reachable from a passing build** — S114: two layout faults. S115: **eight, including a reveal that crashed every game**, behind 604 green tests. **S126: two UI changes compiled, passed 791 tests and changed nothing on screen** — verify the pixels against fixed content, because waiting on a draw that fires ~half the time is an unbounded gamble.
- **A doc comment describing a mechanism is not evidence the mechanism exists** — the flag's *"render-side blur"* was written in the KDoc and never implemented (S126), **built on both platforms at S128** after it shipped a legible flag.

*On deciding:*
- **Probe the data before picking the fix** — S96 went against 3 of its kickoff's 4 recommended fixes.
- **A constraint written before anyone counted is not a constraint, and neither is a relaxation** (S79/S97/S99).
- **Know why a term is withheld: unearned, or resolving** — they disagree where the chain degrades (S99).
- **Do not tune the edge cases** (user, S105).
- **Specificity is where a falsehood becomes both detectable and damaging** (S101).
- **Leak by fame is accepted** under *derive, don't hand*: get the player to the answer, don't stump them (user, S105).
- **The source's resident register is accepted too** — *"I'm proud to be from Buffalo"*, **0.6%** of openers, is what feeding retrieved prose costs; **filtering it is not worth it** (user, S126). Measured, decided, **do not re-open**.
- **The thin clue needs no fix** — reading all 68 leaves **2 of 1,343** genuinely broken, and every candidate mechanism fails its own risk row: best-of-N by the back door, a tie on `named` that cannot be ranked, a length row blind in both directions, or `seam`'s already-measured 7-and-7 relocation. **It belongs to the guardrail question, not its own** (S126). **Do not re-open.**
- **The stock day-end close is accepted** — tried twice; dropping *"last"* thinned the opener, aiming at *a place* cost famous pins (38 → 29). A row on every opener arm, never a target (user, S176). **Do not re-open.**
- **A leak is relative to the rung the player has resolved** — naming the country in a TOWN-rung clue gives away nothing, so do not count a unit at or below the current rung (user, S121).
- **The default masks answer terms (`maskAnswerTerms`); it does not strip them** (user, S125): excision made mush, fed the damage back as the register, left visible residue on the player's screen and still let a handed name carry the answer through. If the mask is ever turned off, the strip rules in [`lessons.md`](docs/notes/lessons.md) (S102/S103/S106/S107/S120/S121/S122 → S125) apply again.
- **Do not change on one finding** (user, S106) — a user request and a structural count are not findings; build it, test it, leave it OFF, pre-register the read.
- **The cost half of a decision can ship on one well-exercised run; the benefit half cannot** (S106).
- **A control rebuilt beside its subject drifts — derive it** — the default gained three rails and its hand-built control gained none, silently (S111 → S125).
- **The message that ends the game is a statement of fact, not voice** — telling the model it is the last guess is not the same as not asking it (S124 → S125).
- **A record stores field values, not the arm name** — deleting a name breaks the re-run, never the read (S125).
- **A justification's scope is part of the rule** — check the code applies the condition the reason assumed (S109; the reveal's *"Show me"* reason does not cover running out, S115).
- **A dependency bump that only breaks compilation is the easy kind**; a deliberate upgrade is work, not stray state (S103).
- **When two arms exist to be compared, the wiring is part of the experiment** — one factory; the generator is the only thing an arm may vary (S111).
- **A constant is a rail too** — ask what a borrowed number's job is; a surface definition travels, a compensation constant does not (user, S112; a zoom tuned against another viewport, S115).
- **Match the arms on generation policy, subtract only the rails** — an uncapped arm and a capped one measure the harness (S112).
- **A native front-end is not a 1:1 port** (user, S114) — share the meaning of a state, never its presentation; port only what a playtest asks for.
- **Prefer leaks to mush — sometimes games are just easy** (user, S116); **never menu-filter or name-strip** ([[feedback-answer-leak-definition]], and S116 built it anyway).
- **A user's symptom report is evidence about the symptom, not the cause** — chase the description, not the theory (S115).
- **What we know about the Apple model is in [`the verdict`](docs/notes/apple-foundation-model-verdict.md)** (S120) — its decoder surface and what it exposes, the three tuning tiers and which rails are load-bearing, its leak and recitation behaviour against Bonsai, and the guardrail that fails closed. **Read it before tuning this model or quoting a number about it.**
- **The model's guardrail is an output like any other** — read for it, or it ships as the persona: *"I'm just a bot"*, 4 of 48 (S123).
- **A constant justified by a symmetry must compute the symmetry** — the landmark disc claimed the bullseye's radius and hardcoded 25 km (S109 → S123).
- **A count that is flat across every session is the architecture, not a regression** — 652 of 654, S102→S123 (S124).
- **A message generated before the state it describes is blind to it** — the verdict was written before `spentAfter`, so all 155 games invited another guess (S124).
**Do not re-litigate — one list: this file plus *On the code* in [`code-rules.md`](.claude/rules/code-rules.md), which loads when code is touched.**

*Design axioms:* **only use a rule or limitation if we need it** — absence is the default and a rail must be earned on this model's evidence; Apple uncapped is correct behaviour, not a gap ([[feedback-rails-must-be-earned]], user S120) · **derive, don't hand** (user, S85) — the player working the answer out of a named
thing **is** the game; exposure is an accepted cost, mush is the enemy · the guess is a **map pin +
Haversine** and **the model never referees** ([[e2b-voice-not-referee]]) · anchors are a **filter, not
a curated list** ([[feedback-dont-curate-anchors]]) · **rails are checked against the data they
police** ([[feedback-answer-leak-definition]]) · **this repo is the bench; the product is a clean
separate build** ([[feedback-session-separation]]).

*Method:* **fresh anchors per comparison, paired within it** (user, S112-close) — `run_ios_arm.sh
pass` draws its own list, replays every arm over it, and never uses it again. The two halves are
separable and both matter: **fresh per pass** is what stops the sample being fitted
([[feedback-fresh-anchors-each-pass]]; S112's reused list was a standing invitation to it), and
**Paired within** is what removes place variance, the largest noise term by a distance. **Sizing:** a
25%→5% change is 1.4 sd at n=12 and 2.3 sd at n=30 ⇒ **n=12 steers, n≈30 concludes.**

*Settled parameters and mechanics* — **the closed questions, unloaded to [`settled.md`](docs/notes/settled.md)** (S125): the opener prompt's naming and voice, `ITINERARY_ATTEMPTS`/`VERDICT_ATTEMPTS`/`CLUE_GENERATIONS_MAX`, the dedup boundary, the framing and image rules, the pin lift. **Read it before changing one of them.**

## Where things live

Read the one you need on demand; never carry them all.

- **[`lessons.md`](docs/notes/lessons.md)** — the evidence behind every standing rule.
- **[`tools.md`](docs/notes/tools.md)** — what every tool answers and what it is wrong about.
- **[`reading-results.md`](docs/notes/reading-results.md)** — **read when a batch lands**, before writing a
  conclusion: what "good" means, the user's four axes, and what the counters provably cannot see.
- **[`methodology-principles.md`](docs/notes/methodology-principles.md)** — the evaluation-hygiene set
  (#5 single metrics, #14 scorer ≠ extractable, #25 the knowledge-stratified guesser spread).
- **[`arc-map.md`](docs/dev-logs/arc-map.md)** — one row per session; find *which* session answers a
  question, then read that session file. `wend-devlog.md` is long-form capture, not an index.
- **[`session-close.md`](docs/notes/session-close.md)** — how this file stays small and the `@`-import
  convention; the checklist is `/close-session`. Both fire once, at the close (S106).
- **Plans:** [`docs/plans/README.md`](docs/plans/README.md) is the index; closed kickoffs are in
  `docs/plans/archive/` (S134). Live: [`web-game-and-site`](docs/plans/web-game-and-site.md) (S131→) and
  [`web-generator-kmp`](docs/plans/web-generator-kmp.md) (S136→). The old road (run store + backfill,
  agentic A/B, Track-B) is **parked** in [`session-roadmap`](docs/plans/session-roadmap.md) and re-opens only
  if the demo's read says an app is worth building.
- **Carried and parked — [`carried.md`](docs/notes/carried.md)** (S120/S134): the Bonsai arm and the clue
  side; check it when the blind read flags a defect, since most are already named there. Not needed at a
  session start. **The one item with a rule attached:** the guesser-eval is **explicit
  request only** ([[feedback-guesser-eval-explicit]]).
- **Device records:** `tools/pull_records.sh` pulls then clears, as one step — **never run the bare `rm` on
  `game-sessions/`** ([[feedback-clear-device-records-after-pull]]); it destroyed a live batch once. A hook
  enforces it.

**Active `@`-load** (the live arc — exactly one doc; if a second is ever wanted, say why out loud):

@docs/plans/session-187-kickoff.md

## The conceit (load-bearing)

Pip *really goes*. Never "imagined", "dreamed", or "in my head". One mode: Pip's grand day out, anywhere in the world (drawn worldwide; v1's UK limit belonged to a deprecated build). The user guesses where Pip went — that's the loop. **Mystery is the entire app now, not a 10% toggle.** Applies to all generated copy, persona prompts, UI text, and store listing.

**Pip is the user's mini-me — adventuring in their stead, not with them.** Every opener / clue / note Pip writes is implicitly addressed to the user (Pip's "back home"). Prompts must never invite the model to fake intimacy or invent a third-party recipient — no *"someone you miss,"* no *"a friend back home,"* no faux greetings to invented people. The user is the someone. The relationship doesn't need to be named; the implicit address is enough.

**Pip writes for a friend who already knows where Pip is.** Critical for the guess-mode framing — the opener should never *headline* the guessing ("I went somewhere today, can you tell where?"). That gets stale after the first read. Pip writes as if to a friend who knows. The user knows they're playing the game; the prompt doesn't break the fourth wall.

## Workflow

- **Every tuning pass draws fresh random anchors** ([[feedback-fresh-anchors-each-pass]], S77) with
  `~/StudioProjects/quant-spike/draw_anchors.py` (drawn, never picked); fixes are general, never tailored to
  one place. Before tuning on a metric, check its between-draw variance against its between-scaffold
  variance (S77: ~20pp vs 0–3pp), and how often the failure occurs on unseen data.
- **At session close, the user runs `/close-session`:** three things and only three, then swap this file's
  *Current state* and its `@`-import. The `@`-import convention, the context budget and the prune taxonomy
  are in **[`session-close.md`](docs/notes/session-close.md)** — read it at the close, not before.
- When corrected, ask: "should this go in CLAUDE.md?" Update before continuing if yes.
- Plan mode for risky changes (LLM wrapper, `expect/actual`, multi-file refactors). Just do it for
  small/clear scope.
- Adversarial review (fresh subagent vs diff + plan) before claiming non-trivial work done.

## The three routes, and what loads with each (user, S120)

**A narrator is a route, and only the route in use should be loaded.** Three, mutually exclusive per
device, each owning its own doc — **arm-specific findings go to the route's doc, never into this file**:

| route | where it runs | its knowledge |
|---|---|---|
| **Apple `SystemLanguageModel`** | iOS 26+ with Apple Intelligence | [`the verdict`](docs/notes/apple-foundation-model-verdict.md) |
| **Bonsai — llama.cpp via JNI** | Android, **and older iOS with no on-device model** | [`carried.md`](docs/notes/carried.md) · [`on-device-ai-notes`](docs/notes/on-device-ai-notes.md) |
| **Android on-device (ML Kit/AICore)** | blocked on hardware (S110) | [`session-110`](docs/dev-logs/sessions/session-110-the-capability-check.md) |

That is what keeps the standing rules **methodology** — measured: **137 of 144 are arm-independent**.

**Each route has its own default arm** (user, S162): `armRailsFor(route, name)` — Apple = `APPLE_DEFAULT`, Bonsai = `ArmRails.DEFAULT`.
A finding moves into a route's default only on that model's evidence; a new model gets a new arm, tailored from these lessons and
re-earned ([`lessons.md`](docs/notes/lessons.md), S162). **What is true across routes** (OpenCL's silent
failure, the `expect/actual` set) is in [`code-rules.md`](.claude/rules/code-rules.md).
