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

**Unloaded from CLAUDE.md at S134**, when the project stopped being a bench being tuned and became the
web game, the blog and the method behind them (S130). Every rule here is **verbatim** from CLAUDE.md's
*Standing rules* as of the S133 close; they are opener / clue / rail / prompt mechanics and port
details that fire only if someone changes a prompt, a rail, a gate, a fetch or a front-end port again.
**Read this whole file before tuning any arm** — the trigger lives here now, the EVIDENCE still lives in
[`lessons.md`](lessons.md). The rules that fire on generating, exporting, reading or building the web
game stayed in CLAUDE.md. **The tuning-only MEMORIES** (11 facts, still true) are parked beside it in
[`tuning-memories/`](tuning-memories/README.md) — read them too.

## Standing rules (tuning-only)

*On measuring:*
- **A COMPILE-VERIFIED PORT is verified against the one failure that cannot occur** (S104).
- **A RESULT FROM AN ENUMERATED LIST IS UNREADABLE WITHOUT AN ORDER CONTROL** (S105).
- **A ROW CAN REPORT CLEAN BECAUSE THE FIX BEFORE IT MADE THE DEFECT LOOK GRAMMATICAL** (S107).
- **A COVERAGE COUNT IS NOT A SELECTION RULE** — `wdt:` flattens rank and qualifiers (S108).
- **A NEW CHANNEL'S ROWS MUST LEAVE THE OLD READER BEFORE ITS COUNTERS RUN** (S108) — **only if they carry NO WORDS**; generalise by what makes the rule true, not by the shape that satisfied it (S109). **Fired TWICE at S126** — the *~35% empty clue* was 258 wordless image rows, and the reader written to fix it keyed on PICTURES rather than WORDS and lost 171 more.
- **A PACKAGE-PRESENCE CHECK IS NOT A CAPABILITY CHECK** — only a runtime call answers, and it may THROW rather than return a status (S110).
- **A COUPLING AUDIT KEYED ON IMPORTS IS BLIND** to an inline fully-qualified use and to an API needing no import — the type checker is the instrument (S111).
- **A MECHANICAL PORT'S FAILURE MODE IS A VALUE THAT CHANGES AND STILL COMPILES** ⇒ differential against the thing replaced (S111).
- **A SHARED REGEX MUST CLEAR THREE BARS** — syntax, semantics, and the ENGINE at production length; only the third needs a production-sized input (S111).
- **A CONTEXT-WINDOW ERROR DOES NOT SAY WHICH SIDE FILLED IT** — the ELAPSED TIME separates a length pre-check from a runaway (S112).
- **A COST ROW THAT SUMS ONLY THE WINNER CANNOT SEE A RETRY** — the row existed to measure exactly that (S112).
- **A THRESHOLD MERGING A TIC WITH A RUNAWAY MEASURES NEITHER** — split the game-costing row out and read it as a shortlist (S113).
- **A GATE THAT CANNOT BE SATISFIED SERVES ITS OWN REJECT** — the thin clue IS the naming bar's fallback, shipped when the retry cannot beat it (S126).
- **A FIX THAT MOVES A FAILURE ACROSS A GATE HAS NOT REMOVED IT — ADD THE COLUMNS UP** — `seam` traded 4 thin clues for 3 extra blanks: **7 of 67 against 7 of 58** (S126).
- **A COUNTER'S THRESHOLD CAN HIDE ITS OWN LARGEST EFFECT** — `frame 3x+` flat 5/12 vs 4/12; the WORST frame was 210 vs 5 (S118).
- **A RUNAWAY CONTAMINATES EVERY NAMING ROW** — exclude them before reading one, or an arm that removes runaways looks like it removes naming (S113 → S118).
- **A FAILURE'S SIZE IS NOT ITS REASON** — log the reason at the boundary that destroys it (S112 → S118); the clue `catch` collapsed *threw* and *returned empty* into one `null` (S126), **fixed at S127**.
- **A SUMMARY VARIABLE CANNOT DESCRIBE A MIXED PAIR — RECORD PER ATTEMPT** — `lastLeaked` was set only on a non-blank attempt, so leak-then-blank was written as *"every attempt leaked"* and the blank vanished; DERIVE the summary from the list (S127).
- **A LITERAL SEARCH IN THE WRONG ENCODING REPORTS ABSENT** — Kotlin/Native stores literals as UTF-16LE, so `strings` on the app binary reads exactly like *the code did not ship* (S127).
- **A BACKTICKED TEST NAME'S LEGAL CHARACTERS DIFFER BY PLATFORM** — a comma is green on the JVM and fatal on Native; run both before believing a suite (S127).
- **A SYMBOL GREP IS BLIND IN BOTH DIRECTIONS** — *absent* and *present but switched off* look identical, and only one is fixed by writing code; run it before you write it (S111 → S128).
- **A DEFENSIVE BRANCH CAN DESCRIBE A CASE THE POLICY CANNOT PRODUCE** — `maskForbidden` cannot make an adjacent pair; assert it where it is honest or the fixture agrees with itself (S128).
- **A LENGTH ROW IS BLIND IN BOTH DIRECTIONS** — a good 45-word Monterrey scored as a thin-cell defect, and a row keyed at 600 words could not see a 52-word opener; *short* is not *empty* and long is not *runaway* (S121/S122).
- **A PLACE-MATCHED REPLAY CANNOT TEST AN ARM THAT CHANGES THE FETCH** — the freeze that controls the comparison removes the variable; `pass` reported an inert arm as a flawless 30/30 null (S122).
- **THE GATE'S INCUMBENT IS NOT ATTEMPT 0** — the viability gate moves the pick first; key on the SEED OFFSET (+1 viability, +2 leak) (S122).
- **AN INSTRUMENT WRITTEN AGAINST TODAY'S FEED STOPS MATCHING THE COMPLAINT WHEN THE FEED MOVES** — the date row scored the desired output as a failure (S123).
- **A COUNTER THAT SCORES OUR OWN DETERMINISTIC COPY AS MODEL OUTPUT REPORTS DOUBLE** — an earned advance is not an affirmation (S123).
- **A LEAK'S PROVENANCE IS NOT ITS PRESENCE** — nothing separates FED from RECALLED, so four sessions of *"every leak was fed verbatim"* rest on an unasked question (S120).
- **REPEAT SEEDS ON ONE FROZEN INPUT SEPARATE THE PLACE FROM THE DRAW** — replay the record's own prompt (byte-exact on its seed first), then ~10 new seeds: day 1's stack was the place 7/10, two other lists were the draw (S151).
- **A ONE-CLAUSE CHANGE RE-ROLLS THE DRAW — read the between-arm SPREAD, not one arm against the control** — *did not eat* ran 3/12 on the control and 0/12 on four arms that all KEPT the eat clause (S152).
- **AN INSTRUMENT KEYED ON THE CONTROL'S FEED READS THE CONTROL ON THE ARM BUILT TO MOVE IT** — run it on a synthetic arm with the control's TEXT and it must read no change: fed-only matching read `far` 13 → 8 on identical text, exactly the adopt bar (S164); a rebuilt slot order would have hidden the feed-order arm's mechanism (S170).
- **A BATCH IS RE-RUN WHOLE, NEVER TOPPED UP** — the angle rotation is keyed on batch position; the re-run 26 came back byte-identical (S165/S171).
- **A GROUNDING ROW BUILT ON OVERLAP SCORES A COPY AS GROUNDED** — 11/12 plan facts "grounded" at a median 27.5 copied words (S169).
- **A CATEGORY ROW STANDS IN FOR A MEANING AND MISSES BOTH WAYS** — register the player's question (*foothold*), read it by eye, no lists: the co-op row tripped at +3 and read 0 vs 0 on the meaning (S171).
- **PRE-REGISTER THE CLOSE ON EVERY OPENER ARM** — a weather-line removal moved the stock end frame 8 → 15, the batch's largest move, unregistered (S173).

*On deciding:*
- **Before scaling a constant, check what was resting on its being constant** (S95→S96).
- **A PER-ITEM QUOTA IS A TEMPLATE; THE COUNT IS THE BOUND** — *"two or three sentences each"* stacked a paragraph per stop; drop the quota, keep *"three stops"*, or it inventories (`named` 2 → 10). A scripted endpoint becomes a constant close (12/12 *home*) (S148).
- **A STATED END STATE BECOMES THE LAST LINE once the piece is one arc** — *"The day is done"* sat in the shipping task unechoed for 70 sessions, and joined closed **26/30** on *"The day ended / was done"*; drop the state, keep the tense: **7/12 → 3/12** (S149).
- **A CLAUSE THAT NAMES THE FAILURE MODE CAN BE WHAT SUPPRESSES IT** — *"rather than a list of places"* removed: stacks 1 → 13 over 5 anchors. Test by removal, never by the naming rule; and a clause can do two jobs, one of them a defect (*"how you got there"*: invented bearings AND no stock close) (S152).
- **CLAUSES INERT ONE AT A TIME ARE NOT INERT TOGETHER** — ten single removals read inert at n=12; composed, the opener thinned to *"Naas River / Bimberi Peak / Corin Forest Mountain Resort"*. A duplicate is inert because its twin carries the job; clear removals with a COMPOSED arm, and pre-register the user's thinness bar as a veto (S153).
- **ON APPLE THE TERMINATION CLAUSE IS THE PIECE'S TARGET** — *"with your last sentence finished"* → *"every sentence"* took the stock close 7 → 0 and the opener with it: words ×0.64, thin 2 → 8, ~9/12 stop-per-line stacks; keep *"last sentence"* when tuning the close (S176).
- **Denying credit and denying the attempt need different burdens of proof** (S95).
- **Feed the surface every game HAS before the surface some games REACH** (S98).
- **A source is not right because it is wired up, nor because it is written to DESCRIBE** ⇒ do not swap; the hybrid is open (S100/S101).
- **Do not tune a feed before knowing whether it is needed** (S100).
- **The property that makes a source better is the property that makes it LEAK** (S101).
- **FAME RISES WITH DISTANCE** ⇒ the clue lead ranks by distance BAND, then fame (S105).
- **A LEAK RAIL CANNOT BE CLOSED BY ENUMERATION, NOR BUILT ON WIKILINKS** — and the source moves (S102/S104).
- **LEAKS HAVE A SEVERITY ORDER — town > region > country > demonym — AND NO CODE KNOWS IT**; the gate takes only a perfectly clean retry, so **42 of 43** strict improvements ship the worse opener. **Rank on the order, never on list length** — one case discarded `['Kingston']` for `['Canada','Ontario']` (S121).
- **A LEAK RETRY IS JUST ANOTHER SAMPLE** — nothing makes it better prose, so a gate taking it more often inherits sampling variance; ranking it on quality is best-of-N by the back door, and sampling has re-opened that premise (S122).
- **A CORRECT DEFAULT IS STILL A DECISION NOBODY MADE AT THE CALL SITE** — Android took `GameSession`'s `ArmRails.BASELINE` for seven sessions; route through the RESOLVER, never name the constant (S121 → S128).
- **A COMPILE-TIME `false` OVER A MERGED RAIL IS NOT A SWITCH** — when a rail merges, grep for the parked switch it supersedes; `CLUES_AVAILABLE` held a question S124 had already answered (S81 → S128).
- **DO NOT ASK THE MODEL TO PICK FROM A LIST** — it answers by position (S105). **A TOOL THAT RETURNS A LIST IS A LIST** — the feed through `listPlaces`: top two + first food, 16/16, flipped by reversal; let the model's choice be its QUERIES (S177).
- **ON APPLE THE ORDER OF THE FEED PLANS THE DAY — from the TOP** (Bonsai's habit was the last slot): 28/51 named stops from slots 1–3 (S163), 7/12 shuffled plans exactly `S1, S2, S3`, last slot 0/36 (S169); a position habit is the model's, never a setting to port.
- **AN INSTRUCTION THE MODEL HAS NO DATA TO OBEY IS A NULL — FEED THE DATA** — *"plan a day you could really do"* alone: `far` 23 → 24; distance in words: 17 (S163).
- **AIMING AT A CENTROID IS NOT A PROOF OF STAYING INSIDE A NON-CONVEX UNIT** (S106).
- **WHEN THE SURFACE MOVES, THE KEY MOVES — AND THE SUPPLY FIGURE WITH IT** (S108).
- **AN IMAGE IS A PROPERTY OF A FED ITEM, not a channel with a selection problem** (user, S108).
- **Build the rail for the failure on the SHIPPING path** (S102).
- **Measure the channel you are KEYING ON, not the one you are fetching** (S103).
- **A RETRY RAIL ASSUMES THE SEED VARIES THE SAMPLE** — greedy gave **52 of 52 inert retries, 0 of 46 leaks rescued**; sampling rescues 88 of 226. **Fixed by the S121 default** (S111/S120/S121).
- **A DECODER PROBLEM WEARS A PROMPT PROBLEM'S CLOTHES** — check repetition before tuning a length rail (S112).
- **…AND A DECODER PROBLEM CAN STILL NOT BE A DECODER FIX** — sampling changed the loop's SHAPE, not its RATE (S113).
- **A FIX THAT REMOVES A SYMPTOM CAN REMOVE A FILTER KEYED ON IT** — `endsClean` was rejecting runaways for an unrelated reason (S113).
- **A PERTURBATION AND A MECHANISM LOOK IDENTICAL WITHOUT A PLACEBO** — and no heading is neutral, so bracket it with TWO; S118's words tested at p=1.000 (S118/S119).
- **AN IMAGEABLE PLACEBO IN A PERSONA'S PROMPT IS AN INSTRUCTION** — *"Kick off your boots…"*: Pip kicked off its boots in 20 of 118 clues; grep the outputs for the placebo's words (S158).
- **A CLAUSE APPENDED TO V1'S CLUE PROMPT TENDS TO RAISE INVENTION — so a placebo band on invention is mostly UPWARD movement** — 8 of 9 placebo reads (S157–S159); own words fell five times running and never cleared it. Decide absolute vs signed BEFORE the batch (S159).
- **AN ARM CAN FIRE WHILE ITS MECHANISM STAYS INERT** — `ROTATE` resolved to `viable[0]` on 2 of 3 call sites; a null then reads as *the idea does not work* (S106 → S119).
- **A FRAMEWORK NAMES ITS OWN REFUSAL KIND, AND IT MAY NOT BE THE ONE YOU EXPECTED** — the blank clue is `unsupportedLanguageOrLocale` **6 of 6**, not the guardrail; and the OPENER on the same anchor succeeded, so it is the PROMPT, not the place. Map every named error case and record the case (S127).
- **A RAIL CLOSED BY ENUMERATING THE OBJECT LETS THE NEXT OBJECT THROUGH** — *"can't help you with that"* missed *"with this request"*; key on the FRAME (S102 → S123).
- **A RAIL CAN BE MISSING A WHOLE RUNG AND LOOK COMPLETE** — the clue's rail forbids every rung at or below; the OPENER's had town and country and nothing between, 8 of 142 (S124).
- **A DOWNSTREAM NORMALISER SILENTLY UNDOES AN UPSTREAM FIX** — `dropHeadlessSentences` rejoins with `" "` on 25% of feeds (S124).
- **A SEPARATOR BELONGS TO THE BOUNDARY, NOT TO THE SENTENCE BESIDE IT** — drop that sentence and the boundary goes with it (S124).
- **A CHANNEL BUILT FOR ONE SURFACE IS WRONG ON ANOTHER** — near-pins are right as CLUES and wrong as lunch stops ⇒ fix the FRAMING, never the supply (S117); the MASK judged a clue with the OPENER's language rail and covered a word that surface calls free (S126).
- **A FIX TO ONE SPLITTER LEAVES ITS SIBLINGS** — S107's *a dotted abbreviation is not a sentence end* went into `rungSentences` only; `capStopDescription` (town bullets AND opener menus) and `RUNG_SENTENCE_BOUNDARY` (window start) kept it — grep every splitter on the same character (S107 → S156).
- **A SPLITTER'S DOCUMENTED QUIRK IS A CONTRACT THE NEXT CALLER MISREADS — and fixtures that all end on a full stop cannot see it** — `rungSentences` keeps only the last WORD of an unterminated tail; a new caller assumed the tail and fed a cut snippet as `fort.museum…` and a list item as *"Ottawa"*, 23 tests green (S179).
- **A FIX TO A SPLITTER SURFACES THE NEXT FALSE TERMINATOR — diff the real function over the corpus, and COUNT a one-instance defect** — the decimal point (103 stop descriptions) appeared only in the before/after diff; F2, *"one instance"* at S156, was 148 of 651 upper feeds (S157).
- **A SEEDED ARM THAT SEEDS ONE STAGE IS UNSEEDED DOWNSTREAM** — `deterministicSeed` paired the opener from S113; every clue stayed `Random.nextInt` until S157, so no clue A/B had been paired on the draw (S113 → S157).
- **`/*` INSIDE A KDOC OPENS A NESTED COMMENT** and swallows the rest of the file; the compiler reports 322 unresolved references and no syntax error where you look (S124).

*On the code:*
- **A RESTORED CLAUSE IS NOT NECESSARILY THE ONE THAT WAS DOING THE WORK** — the floor does not tell the model to STOP; the deleted cap did (S121).
- **A DISPLAY TRANSFORM MUST SIT ABOVE THE GATES THAT JUDGE IT** — they judged the raw generation while the player saw the trimmed one; 41 of 214 trims left under 60 words (S125).
- **A BADGE THAT CANNOT SEPARATE THE TWO ARMS IT WATCHES IS NOT A CHECK** — `v11_…` for both, and it cost two playtests (S123 → S125).
- **A DISPLAY TRIM BEFORE THE PICK BLINDS THE GATE KEYED ON IT** — `ends_clean` is only *does it end on a full stop*, and it already misses a 1,060-word runaway (S113 → S121).
- **A SHARED FOLD MUST NOT MOVE AN INDEX** — the rewriters match folded and return ORIGINAL characters, and the two platforms fold differently ⇒ fold PER CHARACTER (S122).
- **A SYSTEM PROMPT AND ITS USER MESSAGE CAN DISAGREE** — one stopped naming the band, the other still promised it, and the model filled the gap (S123).
- **A PRECISE FIGURE IN A FED BLOCK GETS RECITED WHEREVER IT SITS** — the date moved three times; position was never the variable (S77 → S123) — **and a *"not recited"* line beside it does not stop it; removing the figure does**, °C 4 → 0 (S173).
- **A newness rule keyed on OUTPUT needs the output to NAME what it spent** — dedup across the opener↔clue boundary, PARTITION within one generated set (S57/S97/S98).
- **A rule keyed to STRUCTURE is not one keyed to what the PLAYER WAS TOLD** (S97).
- **"Allowed to speak" and "has something to say" are different questions** (S99).
- **A thin surface makes the model write MORE and reach PAST what it was led with** (S99/S101).
- **`named` is a proxy for grounding**; S100 scoped it to the TOWN rung (S98/S99/S100).
- **The model does not treat a fragment as noise — it treats it as a NOUN**, so a cap must land on a sentence (S100).
- **…and it does not read a GAP as absence either — it fills it** (S106).
- **A rail built on word tokens cannot see an abbreviation** (S100; still live in `redactKnownPlace`).
- **A fixed head of a fixed article makes the primacy slot a CONSTANT, and the model takes the DENSEST thing** — source × order (S100/S101). [[project-1bit-vivid-detail-hijack]]
- **A RAIL WITH TWO MATCHING RULES HAS TWO ANSWERS TO ONE POLICY QUESTION** (S81/S101/S102).
- **A weld defeats the name-strip, not just the reader** (S101/S102).
- **A leak rail built from the CHAIN cannot see what RECALL produces** (S101).
- **REORDERING IS NOT VARYING** — vary the window, not the sequence (S102).
- **The LEADING slice dominates the clue even when the tail differs** (S102).
- **A HANDED NAME SWALLOWS THE FORBIDDEN PHRASE INSIDE IT**, so the output scan reads clean while the
  answer is on screen — a DETECTION fact, and selection was never the fix (S106/S116/S117). **The MASK
  covers inside handed names and closes it** — `Rochester Institute of Technology` → `███ Institute of
  Technology` (S125).
- **A CAPTION'S MEANING LIVES IN A PICTURE WE DO NOT FEED** ⇒ dropped at the upper rungs (S106).
- **A TEMPLATE THAT RENDERS A VALUE IS NOT ONE THAT RENDERS NOTHING** — render one unit, never the conversion (S106).
- **A DOTTED ABBREVIATION IS NOT A SENTENCE END** — `the U.S.` cut a span and the fragment invented six figures (S107).
- **CHECK A PROPERTY'S DATATYPE, NOT JUST ITS COVERAGE** — P237 could never fire (S108).
- **A CHECK KEYED ON A STRING TEST INHERITS ITS BLINDNESS** — `namedInOpener` cannot see a common noun (S109).
- **A SESSION-BASED API BREAKS A STATELESS CONTRACT WHILE CONFORMING TO IT** — re-establish it in the implementation; the failure is silent contamination (S111).
- **THE WINDOW WAS NEVER THE FEED** — S111's 2 lost games were a RUNAWAY; both prompts were SMALLER than one that played, and the arm had no generation cap (S111 claim, S112 correction).
  **SEEDED top-k does**: runaways 2 → 0, worst repeat 52 → 2, longest 1,504w → 218w (S117, n=12 — a STEER,
  n≈30 concludes). **NUCLEUS p=0.9 is WORSE THAN GREEDY** — 3 runaways to 2, 2,087w, 3× the wall clock;
  `top: 20` is a borrowed Bonsai constant that is RIGHT, now measured rather than assumed (S117).
- **A QUALITY PROXY BUILT FOR THE OLD FAILURE SELECTS THE NEW ONE** — a runaway names a median 8 fed items against 2, and `named` is the pick key's deciding term (S113).
- **A RUNAWAY IS LIST MODE, AND THE COUNT DOES NOT BIND IT** — *three stops* against 8–16 named (S113).
- **A RE-ENTRANT CALLBACK MAKES AN `inout` ON A STORED PROPERTY A CRASH**, not a style choice (S115).
- **A RE-READ THAT RE-DERIVES A DECISION CAN UNDO IT** — the post-geocode reband threw away a landmark win (S116).
- **A LEAK CAN BE FED VERBATIM** — the input strip takes the anchor label, the output scan also has country/demonyms; the gap is the leak (S116).
- **A NEWNESS RAIL KEYED ON OUTPUT IS BLIND TO A REPEATED FRAME** — three clues, one sentence shape, all passing (S115).
- **GEO-LOCATED IS NOT VISITABLE-TODAY** — every shipwreck is an `archaeological site`, `White City` (razed 1934) a `tourist attraction`; Wikidata is right, the MAPPING is wrong (S117).
- **A LEAK RAIL AND A GROUNDING CHECK MUST NORMALISE THE SAME WAY** — `namedInOpener` folds diacritics, `detectLeak` does not, so `Rīga` passed a filter for `Riga` (S117).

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

**Persona = appetite / attention-domain, NEVER tone — at both levels.** Asking a small model to *hold
a voice register* is flaky (Session 4's voice-only collapse); asking it to write through a focused
appetite works (Probe 5, Walker 8/8). **Voice is an OUTPUT** of (what Pip foregrounds × how it is
structured), never an instruction. Memorised as [[project-persona-voice-only]].

**Measured on Apple (S165/S166): asking for events or reactions buys register, not events** — three ask-arms (*say how it went*, the
same without grounding, *point at the hooks*), three nulls, every one tripping the generic-reaction or `stock` veto. The only beats came
from the FEED handing over a consequence (*"slippery when wet"* → *"so I turned back"*). Events are a feed property.

**And NO shared tonal background across the crew** — each appetite stands alone with its own
structural rule and register. A shared warmth acted as a gravity well pulling all four personas into
one warm-diarist voice (S2). **Tolkien is never referenced explicitly anywhere.**

## Small-model prompt patterns

Apply consistently whenever touching prompt code (detail in docs/notes/on-device-ai-notes.md):
1. Real menus, not free invention (Pip picks from real OSM-derived options; never invents a place)
2. Structured profile, not history-in-context
3. **Generate once, test it, retry only on a hard failure** — *was* "generate twice, score, pick
   better", and S89/S94 reversed it on cost: **best-of-N is a ranker and we only gate failure.**
4. Persona as system prompt, not character history

## The shape the road assumed (user, S78-close) — parked with the bench

**Step 1 — the bench ladder build + playtest — is DONE (S93–S115). The live order and every remaining
step are in [`session-roadmap`](../plans/session-roadmap.md)**, and the Android fork's route decision
is in [`android-on-device-fork`](../plans/android-on-device-fork.md).

**Two things about the shape, because they constrain what gets built rather than when:** Track-B is a
KMP shared engine with NATIVE front-ends and **S111 built that shape on the bench**, so it inherits a
proven one ([`track-b-clean-build`](../plans/track-b-clean-build.md)); and **"multi-source data
layer" means STRUCTURE, not breadth** (S78) — almost everything Pip writes comes from *one article's
flowing prose*, the direct cause of every weld, and **typed fields cannot weld**. Retrieved, never
hand-authored ([[feedback-ai-driven-choices]]; [`agentic-retrieval-pcc`](../plans/agentic-retrieval-pcc.md)).
