---
paths:
  - "shared/src/commonMain/kotlin/uk/co/zlurgg/game/ArmRails.kt"
  - "shared/src/commonMain/kotlin/uk/co/zlurgg/game/OpenerPins.kt"
  - "shared/src/commonMain/kotlin/uk/co/zlurgg/harness/Prompts.kt"
  - "shared/src/commonMain/kotlin/uk/co/zlurgg/harness/WikivoyageFetcher.kt"
  - "shared/src/commonMain/kotlin/uk/co/zlurgg/narrator/BonsaiPrompts.kt"
  - "shared/src/commonMain/kotlin/uk/co/zlurgg/slice/OpenerSlice.kt"
  - "iosApp/iosApp/Narrator/AppleNarrator.swift"
  - "tools/fm-writer/fm-writer.swift"
---

# Tuning rules — the standing rules that fire only when a generation arm is TUNED

These rules fire when someone changes a prompt, a rail, a gate, a fetch or a front-end port: opener,
clue, rail and prompt mechanics and port details. **Read this whole file before tuning any arm.** The
evidence for each lives in [`lessons.md`](lessons.md); rules that fire on generating, exporting, reading
or building the web game live in CLAUDE.md. **The tuning-only memories** (11 facts) are in
[`tuning-memories/`](tuning-memories/README.md) — read them too.

## Standing rules (tuning-only)

*On measuring:*
- **A compile-verified port is verified against the one failure that cannot occur** (S104).
- **A result from an enumerated list is unreadable without an order control** (S105).
- **A row can report clean because the fix before it made the defect look grammatical** (S107).
- **A coverage count is not a selection rule** — `wdt:` flattens rank and qualifiers (S108).
- **A new channel's rows must leave the old reader before its counters run** (S108) — **only if they carry no words**; generalise by what makes the rule true, not by the shape that satisfied it (S109). **Fired twice at S126** — the *~35% empty clue* was 258 wordless image rows, and the reader written to fix it keyed on pictures rather than words and lost 171 more.
- **A package-presence check is not a capability check** — only a runtime call answers, and it may throw rather than return a status (S110).
- **A coupling audit keyed on imports is blind** to an inline fully-qualified use and to an API needing no import — the type checker is the instrument (S111).
- **A mechanical port's failure mode is a value that changes and still compiles** ⇒ differential against the thing replaced (S111).
- **A shared regex must clear three bars** — syntax, semantics, and the engine at production length; only the third needs a production-sized input (S111).
- **A context-window error does not say which side filled it** — the elapsed time separates a length pre-check from a runaway (S112).
- **A cap that answers in text is not a cap** — it tells the model to stop and does not stop it; handed 16 named places, the planner made 85 calls on one anchor and lost 5 of 12 to the window. Bound the session by its inputs (no tools), or end it (S185).
- **Join two place sources by coordinates, not by name** — MapKit's *Notre-Dame Cathedral* is Wikipedia's *Notre-Dame de Paris* (0.0 km); a name join misses the most famous stop, and too wide a radius feeds a neighbour (*Au Vieux Paris* → *Jardin de Tivoli*, 2.9 km): bound the distance tight and keep a name word as a check (S186).
- **A name join cannot tell a place called *City* from the city** — OSM food places named *City*, *Central* and *The Mission* joined notes about "the city", "central market" and Mission Valley: 3 of 6 joins false; a name drawn from ordinary words needs a second key (S187).
- **An empty list is an instruction to invent** — handed 0 sights, the no-tools planner made up two stops every time (*Local Museum*, *Arctic Circle Viewpoint*, ~250 km off: the arm's one wrong-town veto); refuse or widen the source, never plan on nothing (S187).
- **A cost row that sums only the winner cannot see a retry** — the row existed to measure exactly that (S112).
- **A threshold merging a tic with a runaway measures neither** — split the game-costing row out and read it as a shortlist (S113).
- **A gate that cannot be satisfied serves its own reject** — the thin clue is the naming bar's fallback, shipped when the retry cannot beat it (S126).
- **A fix that moves a failure across a gate has not removed it — add the columns up** — `seam` traded 4 thin clues for 3 extra blanks: **7 of 67 against 7 of 58** (S126).
- **A counter's threshold can hide its own largest effect** — `frame 3x+` flat 5/12 vs 4/12; the worst frame was 210 vs 5 (S118).
- **A runaway contaminates every naming row** — exclude them before reading one, or an arm that removes runaways looks like it removes naming (S113 → S118).
- **A failure's size is not its reason** — log the reason at the boundary that destroys it (S112 → S118); the clue `catch` collapsed *threw* and *returned empty* into one `null` (S126), **fixed at S127**.
- **A summary variable cannot describe a mixed pair — record per attempt** — `lastLeaked` was set only on a non-blank attempt, so leak-then-blank was written as *"every attempt leaked"* and the blank vanished; derive the summary from the list (S127).
- **A literal search in the wrong encoding reports absent** — Kotlin/Native stores literals as UTF-16LE, so `strings` on the app binary reads exactly like *the code did not ship* (S127).
- **A backticked test name's legal characters differ by platform** — a comma is green on the JVM and fatal on Native; run both before believing a suite (S127).
- **A symbol grep is blind in both directions** — *absent* and *present but switched off* look identical, and only one is fixed by writing code; run it before you write it (S111 → S128).
- **A defensive branch can describe a case the policy cannot produce** — `maskForbidden` cannot make an adjacent pair; assert it where it is honest or the fixture agrees with itself (S128).
- **A length row is blind in both directions** — a good 45-word Monterrey scored as a thin-cell defect, and a row keyed at 600 words could not see a 52-word opener; *short* is not *empty* and long is not *runaway* (S121/S122).
- **A place-matched replay cannot test an arm that changes the fetch** — the freeze that controls the comparison removes the variable; `pass` reported an inert arm as a flawless 30/30 null (S122).
- **The gate's incumbent is not attempt 0** — the viability gate moves the pick first; key on the seed offset (+1 viability, +2 leak) (S122).
- **An instrument written against today's feed stops matching the complaint when the feed moves** — the date row scored the desired output as a failure (S123).
- **A counter that scores our own deterministic copy as model output reports double** — an earned advance is not an affirmation (S123).
- **A leak's provenance is not its presence** — nothing separates FED from RECALLED, so four sessions of *"every leak was fed verbatim"* rest on an unasked question (S120).
- **Repeat seeds on one frozen input separate the place from the draw** — replay the record's own prompt (byte-exact on its seed first), then ~10 new seeds: day 1's stack was the place 7/10, two other lists were the draw (S151).
- **A one-clause change re-rolls the draw — read the between-arm spread, not one arm against the control** — *did not eat* ran 3/12 on the control and 0/12 on four arms that all kept the eat clause (S152).
- **An instrument keyed on the control's feed reads the control on the arm built to move it** — run it on a synthetic arm with the control's text and it must read no change: fed-only matching read `far` 13 → 8 on identical text, exactly the adopt bar (S164); a rebuilt slot order would have hidden the feed-order arm's mechanism (S170).
- **A batch is re-run whole, never topped up** — the angle rotation is keyed on batch position; the re-run 26 came back byte-identical (S165/S171).
- **A grounding row built on overlap scores a copy as grounded** — 11/12 plan facts "grounded" at a median 27.5 copied words (S169).
- **A category row stands in for a meaning and misses both ways** — register the player's question (*foothold*), read it by eye, no lists: the co-op row tripped at +3 and read 0 vs 0 on the meaning (S171).
- **Pre-register the close on every opener arm** — a weather-line removal moved the stock end frame 8 → 15, the batch's largest move, unregistered (S173).

*On deciding:*
- **Before scaling a constant, check what was resting on its being constant** (S95→S96).
- **A per-item quota is a template; the count is the bound** — *"two or three sentences each"* stacked a paragraph per stop; drop the quota, keep *"three stops"*, or it inventories (`named` 2 → 10). A scripted endpoint becomes a constant close (12/12 *home*) (S148).
- **A stated end state becomes the last line once the piece is one arc** — *"The day is done"* sat in the shipping task unechoed for 70 sessions, and joined closed **26/30** on *"The day ended / was done"*; drop the state, keep the tense: **7/12 → 3/12** (S149).
- **A clause that names the failure mode can be what suppresses it** — *"rather than a list of places"* removed: stacks 1 → 13 over 5 anchors. Test by removal, never by the naming rule; and a clause can do two jobs, one of them a defect (*"how you got there"*: invented bearings and no stock close) (S152).
- **Clauses inert one at a time are not inert together** — ten single removals read inert at n=12; composed, the opener thinned to *"Naas River / Bimberi Peak / Corin Forest Mountain Resort"*. A duplicate is inert because its twin carries the job; clear removals with a composed arm, and pre-register the user's thinness bar as a veto (S153).
- **On Apple the termination clause is the piece's target** — *"with your last sentence finished"* → *"every sentence"* took the stock close 7 → 0 and the opener with it: words ×0.64, thin 2 → 8, ~9/12 stop-per-line stacks; keep *"last sentence"* when tuning the close (S176).
- **Denying credit and denying the attempt need different burdens of proof** (S95).
- **Feed the surface every game has before the surface some games reach** (S98).
- **A source is not right because it is wired up, nor because it is written to describe** ⇒ do not swap; the hybrid is open (S100/S101).
- **Do not tune a feed before knowing whether it is needed** (S100).
- **The property that makes a source better is the property that makes it leak** (S101).
- **Fame rises with distance** ⇒ the clue lead ranks by distance band, then fame (S105).
- **A leak rail cannot be closed by enumeration, nor built on wikilinks** — and the source moves (S102/S104).
- **Leaks have a severity order — town > region > country > demonym — and no code knows it**; the gate takes only a perfectly clean retry, so **42 of 43** strict improvements ship the worse opener. **Rank on the order, never on list length** — one case discarded `['Kingston']` for `['Canada','Ontario']` (S121).
- **A leak retry is just another sample** — nothing makes it better prose, so a gate taking it more often inherits sampling variance; ranking it on quality is best-of-N by the back door, and sampling has re-opened that premise (S122).
- **A correct default is still a decision nobody made at the call site** — Android took `GameSession`'s `ArmRails.BASELINE` for seven sessions; route through the resolver, never name the constant (S121 → S128).
- **A compile-time `false` over a merged rail is not a switch** — when a rail merges, grep for the parked switch it supersedes; `CLUES_AVAILABLE` held a question S124 had already answered (S81 → S128).
- **Do not ask the model to pick from a list** — it answers by position (S105). **A tool that returns a list is a list** — the feed through `listPlaces`: top two + first food, 16/16, flipped by reversal; let the model's choice be its queries (S177).
- **On Apple the order of the feed plans the day — from the top** (Bonsai's habit was the last slot): 28/51 named stops from slots 1–3 (S163), 7/12 shuffled plans exactly `S1, S2, S3`, last slot 0/36 (S169); a position habit is the model's, never a setting to port.
- **An instruction the model has no data to obey is a null — feed the data** — *"plan a day you could really do"* alone: `far` 23 → 24; distance in words: 17 (S163).
- **Aiming at a centroid is not a proof of staying inside a non-convex unit** (S106).
- **When the surface moves, the key moves — and the supply figure with it** (S108).
- **An image is a property of a fed item, not a channel with a selection problem** (user, S108).
- **Build the rail for the failure on the shipping path** (S102).
- **Measure the channel you are keying on, not the one you are fetching** (S103).
- **A retry rail assumes the seed varies the sample** — greedy gave **52 of 52 inert retries, 0 of 46 leaks rescued**; sampling rescues 88 of 226. **Fixed by the S121 default** (S111/S120/S121).
- **A decoder problem wears a prompt problem's clothes** — check repetition before tuning a length rail (S112).
- **…and a decoder problem can still not be a decoder fix** — sampling changed the loop's shape, not its rate (S113).
- **A fix that removes a symptom can remove a filter keyed on it** — `endsClean` was rejecting runaways for an unrelated reason (S113).
- **A perturbation and a mechanism look identical without a placebo** — and no heading is neutral, so bracket it with two; S118's words tested at p=1.000 (S118/S119).
- **An imageable placebo in a persona's prompt is an instruction** — *"Kick off your boots…"*: Pip kicked off its boots in 20 of 118 clues; grep the outputs for the placebo's words (S158).
- **A clause appended to V1'S clue prompt tends to raise invention — so a placebo band on invention is mostly upward movement** — 8 of 9 placebo reads (S157–S159); own words fell five times running and never cleared it. Decide absolute vs signed before the batch (S159).
- **An arm can fire while its mechanism stays inert** — `ROTATE` resolved to `viable[0]` on 2 of 3 call sites; a null then reads as *the idea does not work* (S106 → S119).
- **A framework names its own refusal kind, and it may not be the one you expected** — the blank clue is `unsupportedLanguageOrLocale` **6 of 6**, not the guardrail; and the opener on the same anchor succeeded, so it is the prompt, not the place. Map every named error case and record the case (S127).
- **A rail closed by enumerating the object lets the next object through** — *"can't help you with that"* missed *"with this request"*; key on the frame (S102 → S123).
- **A rail can be missing a whole rung and look complete** — the clue's rail forbids every rung at or below; the opener's had town and country and nothing between, 8 of 142 (S124).
- **A downstream normaliser silently undoes an upstream fix** — `dropHeadlessSentences` rejoins with `" "` on 25% of feeds (S124).
- **A separator belongs to the boundary, not to the sentence beside it** — drop that sentence and the boundary goes with it (S124).
- **A channel built for one surface is wrong on another** — near-pins are right as clues and wrong as lunch stops ⇒ fix the framing, never the supply (S117); the mask judged a clue with the opener's language rail and covered a word that surface calls free (S126).
- **A fix to one splitter leaves its siblings** — S107's *a dotted abbreviation is not a sentence end* went into `rungSentences` only; `capStopDescription` (town bullets and opener menus) and `RUNG_SENTENCE_BOUNDARY` (window start) kept it — grep every splitter on the same character (S107 → S156).
- **A splitter's documented quirk is a contract the next caller misreads — and fixtures that all end on a full stop cannot see it** — `rungSentences` keeps only the last word of an unterminated tail; a new caller assumed the tail and fed a cut snippet as `fort.museum…` and a list item as *"Ottawa"*, 23 tests green (S179).
- **A fix to a splitter surfaces the next false terminator — diff the real function over the corpus, and count a one-instance defect** — the decimal point (103 stop descriptions) appeared only in the before/after diff; F2, *"one instance"* at S156, was 148 of 651 upper feeds (S157).
- **A seeded arm that seeds one stage is unseeded downstream** — `deterministicSeed` paired the opener from S113; every clue stayed `Random.nextInt` until S157, so no clue A/B had been paired on the draw (S113 → S157).
- **`/*` inside a KDoc opens a nested comment** and swallows the rest of the file; the compiler reports 322 unresolved references and no syntax error where you look (S124).

*On the code:*
- **A restored clause is not necessarily the one that was doing the work** — the floor does not tell the model to stop; the deleted cap did (S121).
- **A display transform must sit above the gates that judge it** — they judged the raw generation while the player saw the trimmed one; 41 of 214 trims left under 60 words (S125).
- **A badge that cannot separate the two arms it watches is not a check** — `v11_…` for both, and it cost two playtests (S123 → S125).
- **A display trim before the pick blinds the gate keyed on it** — `ends_clean` is only *does it end on a full stop*, and it already misses a 1,060-word runaway (S113 → S121).
- **A shared fold must not move an index** — the rewriters match folded and return original characters, and the two platforms fold differently ⇒ fold per character (S122).
- **A system prompt and its user message can disagree** — one stopped naming the band, the other still promised it, and the model filled the gap (S123).
- **A precise figure in a fed block gets recited wherever it sits** — the date moved three times; position was never the variable (S77 → S123) — **and a *"not recited"* line beside it does not stop it; removing the figure does**, °C 4 → 0 (S173).
- **A newness rule keyed on output needs the output to name what it spent** — dedup across the opener↔clue boundary, partition within one generated set (S57/S97/S98).
- **A rule keyed to structure is not one keyed to what the player was told** (S97).
- **"Allowed to speak" and "has something to say" are different questions** (S99).
- **A thin surface makes the model write more and reach past what it was led with** (S99/S101).
- **`named` is a proxy for grounding**; S100 scoped it to the TOWN rung (S98/S99/S100).
- **The model does not treat a fragment as noise — it treats it as a noun**, so a cap must land on a sentence (S100).
- **…and it does not read a gap as absence either — it fills it** (S106).
- **A rail built on word tokens cannot see an abbreviation** (S100; still live in `redactKnownPlace`).
- **A fixed head of a fixed article makes the primacy slot a constant, and the model takes the densest thing** — source × order (S100/S101). [[project-1bit-vivid-detail-hijack]]
- **A rail with two matching rules has two answers to one policy question** (S81/S101/S102).
- **A weld defeats the name-strip, not just the reader** (S101/S102).
- **A leak rail built from the chain cannot see what recall produces** (S101).
- **Reordering is not varying** — vary the window, not the sequence (S102).
- **The leading slice dominates the clue even when the tail differs** (S102).
- **A handed name swallows the forbidden phrase inside it**, so the output scan reads clean while the
  answer is on screen — a detection fact, and selection was never the fix (S106/S116/S117). **The mask
  covers inside handed names and closes it** — `Rochester Institute of Technology` → `███ Institute of
  Technology` (S125).
- **A caption's meaning lives in a picture we do not feed** ⇒ dropped at the upper rungs (S106).
- **A template that renders a value is not one that renders nothing** — render one unit, never the conversion (S106).
- **A dotted abbreviation is not a sentence end** — `the U.S.` cut a span and the fragment invented six figures (S107).
- **Check a property's datatype, not just its coverage** — P237 could never fire (S108).
- **A check keyed on a string test inherits its blindness** — `namedInOpener` cannot see a common noun (S109).
- **A session-based API breaks a stateless contract while conforming to it** — re-establish it in the implementation; the failure is silent contamination (S111).
- **The window was never the feed** — S111's 2 lost games were a runaway; both prompts were smaller than one that played, and the arm had no generation cap (S111 claim, S112 correction).
  **seeded top-k does**: runaways 2 → 0, worst repeat 52 → 2, longest 1,504w → 218w (S117, n=12 — a steer,
  n≈30 concludes). **Nucleus p=0.9 is worse than greedy** — 3 runaways to 2, 2,087w, 3× the wall clock;
  `top: 20` is a borrowed Bonsai constant that is right, now measured rather than assumed (S117).
- **A quality proxy built for the old failure selects the new one** — a runaway names a median 8 fed items against 2, and `named` is the pick key's deciding term (S113).
- **A runaway is list mode, and the count does not bind it** — *three stops* against 8–16 named (S113).
- **A re-entrant callback makes an `inout` on a stored property a crash**, not a style choice (S115).
- **A re-read that re-derives a decision can undo it** — the post-geocode reband threw away a landmark win (S116).
- **A leak can be FED verbatim** — the input strip takes the anchor label, the output scan also has country/demonyms; the gap is the leak (S116).
- **A newness rail keyed on output is blind to a repeated frame** — three clues, one sentence shape, all passing (S115).
- **Geo-located is not visitable-today** — every shipwreck is an `archaeological site`, `White City` (razed 1934) a `tourist attraction`; Wikidata is right, the mapping is wrong (S117).
- **A leak rail and a grounding check must normalise the same way** — `namedInOpener` folds diacritics, `detectLeak` does not, so `Rīga` passed a filter for `Riga` (S117).

## Persona discipline

Personas have **two distinct roles** — keep them separate:

1. **Opener: a hidden crew of appetite-personas, rotated** (S28-close, superseding the old "unified
   single Pip" rule; see [`pip-personas-and-forms`](../plans/pip-personas-and-forms.md)). Each is an
   **appetite** — what Pip is into today (the Forager, the Watcher, the Rambler) — composed with the
   rotating **forms** (`appetite × form`). The user **never sees a persona name**; the crew is an
   internal authoring device. Appetite is also the *menu-independent* variety engine: it changes what
   Pip foregrounds, so the same thin place reads fresh under a different appetite.
2. **Clue rounds: personas as attention-domain prompts** (S12+). The model is asked a focused question
   ("what did you eat there?", "describe one person you saw"). The user just sees the clue. Probe 3
   showed this lever bites **iff orthogonal to the model's default mode**, and a clue request
   implicitly defines orthogonal.

**Persona = appetite / attention-domain, never tone — at both levels.** Asking a small model to *hold
a voice register* is flaky (Session 4's voice-only collapse); asking it to write through a focused
appetite works (Probe 5, Walker 8/8). **Voice is an output** of (what Pip foregrounds × how it is
structured), never an instruction. Memorised as [[project-persona-voice-only]].

**Measured on Apple (S165/S166): asking for events or reactions buys register, not events** — three ask-arms (*say how it went*, the
same without grounding, *point at the hooks*), three nulls, every one tripping the generic-reaction or `stock` veto. The only beats came
from the feed handing over a consequence (*"slippery when wet"* → *"so I turned back"*). Events are a feed property.

**And no shared tonal background across the crew** — each appetite stands alone with its own
structural rule and register. A shared warmth acted as a gravity well pulling all four personas into
one warm-diarist voice (S2). **Tolkien is never referenced explicitly anywhere.**

## Small-model prompt patterns

Apply consistently whenever touching prompt code (detail in docs/notes/on-device-ai-notes.md):
1. **Real places, not free invention** — feed retrieved places so Pip never invents one (a good food stop is a
   named local place, S172). A pick from a fed list is **position, not choice** (*do not ask the model to pick
   from a list* and *on Apple the order of the feed plans the day*, above), so the feed's order is part of the
   arm; under the agentic arm the model's choice is its queries (S177).
2. Structured profile, not history-in-context
3. **Generate once, test it, retry only on a hard failure** — *was* "generate twice, score, pick
   better", and S89/S94 reversed it on cost: **best-of-N is a ranker and we only gate failure.**
4. Persona as system prompt, not character history
