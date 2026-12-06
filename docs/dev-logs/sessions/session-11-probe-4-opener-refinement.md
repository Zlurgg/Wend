### Session 11 — Probe 4: Opener refinement for guess-mode framing

**Headline.** First probe under the post-Session-10.5 verbal-Geoguessr framing. New unified `Persona.GUESS_OPENER` with no shape word, no guess-headline, explicit coherence-policing, direct suppression of `air/atmosphere` and the closing-day-summary reflex, length-target tightened to 150–280. SESSION4 matrix (4 anchors × 4 jitters × 1 persona × 3 samples = 48 raw → 16 Pattern-N picks), live Overpass with the Session 10 OSM name-normalisation pipeline. **14/16 picks pass all five Session 11 success criteria** — above the 12/16 threshold the handover named. Two failures, both Venice, both manifestations of the model's strong Venice prior (Venice-j2 echoed "San Marco" from the user-message header; Venice-j4 hallucinated "Rialto" from training data). Catastrophic-floor metrics held at 0/48 raw across the board.

**Why this session matters for the writeup.** Probe 4 is the first probe that demonstrates **direct prompt suppression of a named lexical attractor dissolves it at E2B scale**. Prior probes (1c shape rotation, 1d personas-as-domains) only showed that input-side *variation* moved attractors; the conclusion was tracking toward "the residual reflex pool is family-deep, not breakable at the prompt layer." Probe 4 reframes that: `air/atmosphere` collapsed from Probe 3's ≥70%-per-persona to 1/16 (6%) under a single direct prompt clause ("Do not describe the air or the atmosphere as a subject of its own"). `sensory/scent` collapsed alongside it on the same clause. The closing-day-summary reflex dropped to 0/16. **The model honours a named-attractor suppression directive when it's stated as a constraint, not just attempted as an indirect lever via input variation.** This adds a 5th lever-shape to the [process nucleus](../../investigation.md#reusable-methodology--process-nucleus-under-construction): direct suppression complements input rotation, persona-as-domain, and model scale.

The cost shows up immediately: `metal/stone` rose to 13/16 cells, 22 mentions, becoming the apparent new dominant attractor. The methodology refinement: direct suppression *redirects* the pool rather than draining it — you get to choose which attractor lives in your output. That's a meaningfully different kind of lever than "model scale doesn't help" (Probe 1) or "input variation moves the pool" (Probes 2-3). For guess-mode framing the redirection is a clear win; for prose-quality framing it would only be a partial win.

A second writeup-grade finding emerged during the session read, driven by the user's product-design observation: **distinguishing "good leaks" (model adds locale-coherent detail) from "bad leaks" (model invents) is structurally difficult at small-model scale.** Venice-j2's "San Marco" and Venice-j4's "Rialto" both register as criterion-4 failures under the strict reading, but they're not equivalent — one is small-model prompt-echoing (mild, possibly even useful as a guess clue), the other is training-data hallucination (severe, breaks the guess-game premise). The session-end fixture for Session 12 captures this as a proposed 4a/4b split for the clue-round scorer.

---

#### Session shape (~3 hr including 15:36 batch wall-clock)

##### Pre-flight (~10 min)

- Branch `prototype-llm` at `dd731da` (Session 10.5 reframe), clean working tree.
- Test suite green: 108 tests / 9 suites.
- Overpass-api.de reachable (`/api/interpreter` returned a real London cafe in <2s; the `/api/status` 406 was an Accept-header artefact — the live POST was healthy).
- adb at `~/Library/Android/sdk/platform-tools/adb`; Pixel 8 emulator already running with `gemma-4-E2B-it.litertlm` (2.6 GB) at `/data/local/tmp/llm/` from Session 10.
- Two memory updates the handover's Item 0 named (`project-persona-voice-only`, `project-1b-reflex-pool`) had already happened in Session 10.5 (the doc-only reframe session). Confirmed in place; not re-edited.

##### Item 1 — `Persona.GUESS_OPENER` + `buildGuessOpenerUserMessage` (~25 min)

Added `Persona.GUESS_OPENER` to the enum (BASE/WATCHER/FORAGER/WALKER untouched for Probe 1-3 reproducibility). New system instruction with five named directives:

1. The conceit clause: `Pip really goes — never "imagined", "dreamed", or "in my head"` (regression marker — load-bearing across every persona, dropped tests catastrophic-leak floor).
2. Voice: small, plain-spoken, present, lived-in sentences.
3. **Locale-coherent specificity**: notice food/drink, things held/touched, one or two people briefly, transit between stops; "details should be the kind that would actually be there"; explicit contrastive examples (Welsh coastal village = no palm trees; Moroccan medina = no ski racks).
4. **Real verbs of doing** (went, sat, climbed, ordered, picked up, asked, waited) — same as BASE/Probe-3, the "action-first" principle from `feedback-postcard-action-first` memory.
5. **Direct attractor suppression**: "Do not describe the air or the atmosphere as a subject of its own. Sensory details belong inside things you did, not as scene-setting between them." This is the new lever.
6. **End-on-specific-detail**: "End on a specific detail — something you held, something you noticed, what you ordered at the last stop. Do not close with a summary of the day." Directly targets the Probe 1's 13/15 "long day, tired" closer rate at the worst possible position for guess-mode (the last line is the last thing the user reads before guessing).
7. Begin directly, no introduction.

`buildGuessOpenerUserMessage(placeLabel, menuItems)` — shape-neutral ask line: "Pick what fits you and write 150–280 words about the day. Choose from what's around you — do not invent places that are not there." Tighter than POSTCARD's 150-300 because guess-mode openers don't need long-form. Scorer band stays POSTCARD's 130-320 — prompt asks tighter than scorer rejects, so good output isn't dropped at the boundary.

`PROMPT_STRATEGY_GUESS_OPENER = "gemma4-e2b-temp08-guess-opener-v1"`.

Eight new `PromptsTest` cases. **First run caught a real ambiguity**: the test "GUESS_OPENER system instruction contains no shape word" failed on the literal token `list` because the handover-draft prompt had "Pick from the list around you. Do not invent places that are not on it." The handover is explicit ("no 'list'") and the test correctly enforces that. Rephrased the prompt to "Pick from what's around you. Do not invent places that are not there." across both the system instruction and the user message. BASE keeps the original "Pick from the list around you" wording for Probe 1/2 reproducibility — confirmed by a new byte-identical regression test against BASE's system instruction. Re-run: 116 tests / 9 suites green.

##### Item 2 — `probe4BatchRunner` + 7th harness button (~20 min)

`BatchRunner` gains a constructor param:

```kotlin
private val userMessageBuilder: (String, List<String>, MessageType) -> String = ::buildUserMessage,
```

Default preserves Probes 1-3 byte-for-byte (no test churn). Used at the one place the user-message is built:

```kotlin
val userMsg = userMessageBuilder(anchor.label, success.menu, messageType)
```

Probe 4's runner wires `{ label, menu, _ -> buildGuessOpenerUserMessage(label, menu) }` — the cell's resolved `messageType` (POSTCARD by default since `messageTypeFor = null`) is still used for the scorer's length band; the ask line itself ignores it. JSON `messageType` field will read "postcard" for all Probe 4 cells — chose to accept this rather than introduce a new label-only `MessageType.GUESS_OPENER`. The `promptStrategy` field is the disambiguator (`gemma4-e2b-temp08-guess-opener-v1`).

`probe4BatchRunner` in `HarnessActivity`: SESSION4 anchors, `personas = listOf(Persona.GUESS_OPENER)`, live Overpass (no fixture override), `batchIdPrefix = "session-11-batch-probe-4-guess-opener"`. Total samples = 48 (same as Probes 1+2).

7th button on `HarnessScreen`: "Run Probe 4 (48, live, guess-opener)". Tests green + APK assembled (66 MB).

##### Item 3 — Guess game screen scaffolding — *deferred*

Asked the user; they chose to skip and push straight to Item 4. Reasoning: the scaffolding is pure UI plumbing with no ambiguity in the handover spec — Session 12 can pick it up first thing without screen-refactor churn.

##### Item 4 — Run + analyse (~25 min, 15:36 of that being the batch)

Tapped "Run Probe 4 (48, live, guess-opener)" at 09:48:17 BST. Batch finished at 10:03:53 — **15:36 wall-clock**, inside the handover's 12-15 min estimate (E2B at ~7-9 s/gen × 48 gens + 30s cooldown × 15 cells ≈ 7 min gens + 7.5 min cooldowns = 14.5 min, plus 1 min Overpass overhead).

Zero failures in logcat — no Overpass timeouts, no engine errors, no anchor-exhausted. Live Overpass was healthy throughout. The Session 10 OSM name-normalisation pipeline handled all four anchors cleanly (Japanese script preserved on Kawag j1+j4 where `name:en` didn't exist; English used where available).

Analysis pipeline produced the standard three artefacts:
- `pattern_n_eval.py` → 0/48 raw catastrophic on all four metrics (loops, banned, no-menu), 1/48 raw out-of-band drained to 0/16 picks.
- `postcards_from_batch.py` → 442-line markdown of all 16 picks + rejected losers.
- `reflex_pool_check.py` → the attractor table that drove the headline.

**Manual qualitative read** (~25 min) scored all 16 picks against the five success criteria. 14/16 passed. Both fails were Venice anchor-prior leaks — the failure mode the handover *didn't* pre-name, but that we now know to expect from this model family.

##### The criterion 4 grey zone (mid-session insight, user-driven)

The strict reading marked Venice-j2 (named "San Marco") and Venice-j4 (named "Rialto") both as criterion-4/5 failures. Mid-results-read the user pushed back:

> there is an argument that San Marco would work as a clue unless the user is very familar with venice but that would be hard to nail down as a feature without allowing places to creep into the story

This is a real product-design wrinkle. San Marco is the model echoing the user-message header `Today you are in Venice (San Marco)` — small-model prompt-echoing behaviour. The user-facing effect on the guess game might be benign or even useful (most casual guessers don't immediately associate "San Marco" with Venice; it reads as a guessable-difficulty Italian-saint clue). Rialto is the opposite: the model invented a Venice landmark not in the menu and not in the prompt — training-data hallucination. Same surface symptom (named place not in menu), different path-to-failure, different severity.

**Hard-to-encode constraint named this session:** gating "good leaks" from "bad leaks" without giving the model permission to invent freely is structurally difficult at small-model scale. A blanket "don't name the city or famous landmarks" directive risks suppressing the useful San-Marco-as-clue effect; a permissive prompt risks the Rialto-invention failure mode.

Carried forward to Session 12 as a proposed scoring split in `session-11-opener-fixture.md`:
- **4a — User-message header echo** (mild): model names a place that was in the prompt's `placeLabel`. Detect-but-don't-redact; flag in JSON. Doesn't end the clue round alone.
- **4b — Out-of-menu world-knowledge invention** (severe): model names a place not in the menu and not in the prompt. Detect-but-don't-redact; flag higher. Ends the clue round.

Decided not to iterate the prompt to v2. 14/16 is well above the 12/16 threshold; both fails are at the criterion boundary the strict reading was already noting; the right lever for both is at Session 12's scoring design, not at the opener prompt.

##### Item 5 — Opener fixture for Session 12 (~30 min)

Eight verbatim openers captured as [`session-11-opener-fixture.md`](../../test-results/session-11-opener-fixture.md) — two per SESSION4 anchor (London-j2/j4, Kawag-j1/j2, Jerusalem-j1/j2, Venice-j1/j3). Each entry carries the OSM menu the prompt saw, the opener verbatim, and a hand-curated list of locale-specific clues a guesser could plausibly extract. Session 12's clue-round probe uses these as fixed input so the variable under test is *clue generation*, not *opener variability*.

The fixture's footer documents:
- The 4a/4b criterion split (above).
- Anchor-name leaks already in the fixture ("Lake Kawaguchi" in Kawag-j2 — from menu, not header, so 4a-clean).
- The "core 4" subset (London-j2, Kawag-j1, Jerusalem-j1, Venice-j1) if eight is too many for Session 12.

##### Item 6 — Results doc + dev log + Session 12 handover (~60 min)

Results doc: [`session-11-batch-probe-4-guess-opener-20260610-0903-results.md`](../../test-results/session-11-batch-probe-4-guess-opener-20260610-0903-results.md). Full per-cell pass/fail table, Probe-4-vs-Probe-3 reflex comparison, the seven "I held [object]" closing-line samples that prove the end-on-specific-detail directive landed, the verbatim "best opener" call-outs.

Session 12 handover: [`session-12-clue-round-generation.md`](../../handovers/session-12-clue-round-generation.md). Scopes the stateful-multi-turn clue-round probe with three persona-derived under-the-hood lenses.

Investigation.md probe table updated: Probe 4 → **Done (Session 11)**. Process nucleus gains Lever 5 (direct attractor suppression). Q-table updates: Q3 now sharpens to "Strong at E2B with Pattern N + direct suppression; the residual is *redirectable* at small-model scale."

This dev log entry. Index line in `wend-devlog.md`.

#### Four findings worth carrying forward

**1. Direct prompt suppression of a named attractor dissolves it at E2B scale.** This is a genuinely new lever-shape vs Probes 1-3. The methodology now has a 5th lever the writeup can name: *direct attractor suppression* alongside model scale, input rotation, persona-as-domain, and post-gen rewrite. Cost: the pool redirects to the next unnamed attractor (`metal/stone` rose to 13/16 cells). Benefit: the prompt designer chooses which attractor lives in their output. For guess-mode where `metal/stone` reads as concrete-noun ground (textures of held objects), that's a useful pool to have. For other product framings the choice would be different.

**2. The end-on-specific-detail directive worked perfectly.** 0/16 cells closed with the Probe-1's 13/15 (or Probe-3's 4/16) "long/busy day, tired" reflex. The directive converged on "I held [small object]" in 7/16 cells — a mild new reflex but at the right position (last line) and the right register (specific, holdable, audit-able). This is the cheapest finding-to-state in the writeup: one prompt clause completely eliminated the worst-positioned reflex.

**3. The model's anchor-prior leaks asymmetrically and in two distinct ways.** London / Kawaguchiko / Jerusalem held 12/12 cells clean (no anchor leaks, no world-knowledge invention). Venice produced 2/4 leaks — both inside the criterion-4 grey zone but via distinct mechanisms. This is the first probe where a single anchor concentrated failures — every prior probe was either anchor-neutral (Probe 1) or per-anchor-stratified (the Kawag `mura` loop, Session 4). The hypothesis is **strong-prior anchors leak preferentially** — Venice is one of the most-Wikipedia'd cities in the model's training corpus; Jerusalem and London have plenty of Wikipedia presence too but their menus are more historically dense (memorials, gates, religious sites) which the model can ground on. Worth a probe later: do other strong-prior places (Paris, Tokyo, NYC) leak at Venice rates?

**4. The menu-walking structural reflex survived intact.** All 16 openers narrate as "I went to X first. Then I went to Y. Next, I went to Z…" — a near-mechanical sequential walk through the menu. Not a criterion failure for guess-mode (clue density is high, user can extract clues regardless), but worth flagging as the *next* attractor to suppress if a future probe wants to push opener naturalness higher. The lever-shape would be Lever 5 again (named suppression: "do not list every place — pick the moments that fit the day"), with the same expected outcome: it would work, and surface a new attractor below it.

#### Open questions carried into Session 12+

1. **Does the clue-round scorer's 4a/4b split bite?** The hypothesis is that 4a leaks (header echoes) happen at a steady rate across all anchors but don't break the user's guess experience; 4b leaks (world-knowledge inventions) are rare but catastrophic when they happen. The split lets us measure both without conflating them. If the data shows 4a and 4b correlate strongly, the split was wrong and we collapse back to one criterion.
2. **Is `metal/stone` actually new, or just not measured in Probe 3?** The Probe 3 reflex script didn't include a `metal/stone` slice. Worth a retroactive measurement on Probe 3's 69 picks to see whether Probe 4's 13/16 is a Probe-4-specific shift or a baseline that's been quietly present.
3. **The Venice-prior hypothesis.** Does the model leak more on cities with strong Wikipedia presence than on cities with strong historical-menu presence? Testable but not headline-priority; bookmarked.
4. **Whether direct-suppression of the menu-walking reflex works.** Probe 4 demonstrated suppression on one named attractor; whether it generalises to *structural* reflexes (the menu-walking sequence) as well as *lexical* reflexes (air/atmosphere) is open.

#### Side tasks still not done

Same as Session 10:
- `BenchmarkParams` for real tokens/sec — the warning *"BenchmarkInfo unavailable"* fired 48 times this batch too. Still ~15 min of work, still bookmarked.
- Cell-level Pattern N picker logging — would let the batch JSON carry per-cell "why this won, why these lost." Still ~30 min.
- Guess-game screen scaffolding (deferred Item 3) — Session 12 picks this up first thing.

#### What got committed

Modified files:
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Prompts.kt` — new `Persona.GUESS_OPENER`, system instruction, `buildGuessOpenerUserMessage`, `PROMPT_STRATEGY_GUESS_OPENER` constant.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/BatchRunner.kt` — new `userMessageBuilder` constructor param defaulting to `::buildUserMessage` (Probes 1-3 byte-identical).
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/HarnessActivity.kt` — `probe4BatchRunner` construction; new HarnessScreen call site.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/HarnessScreen.kt` — 7th button + new constructor param.
- `androidApp/src/test/kotlin/uk/co/zlurgg/harness/PromptsTest.kt` — 8 new tests for GUESS_OPENER + buildGuessOpenerUserMessage.
- `docs/investigation.md` — probe table + Q-table updates, Lever 5 added to process nucleus.
- `CLAUDE.md` — next-session pointer updated to `session-12-clue-round-generation.md`.
- `docs/dev-logs/wend-devlog.md` — index entry for this session.

New artefacts:
- `docs/test-results/session-11-batch-probe-4-guess-opener-20260610-0903.json` (374 KB).
- `docs/test-results/session-11-batch-probe-4-guess-opener-20260610-0903-pattern-n.txt`.
- `docs/test-results/session-11-batch-probe-4-guess-opener-20260610-0903-postcards.md` (442 lines).
- `docs/test-results/session-11-batch-probe-4-guess-opener-20260610-0903-reflex.txt`.
- `docs/test-results/session-11-batch-probe-4-guess-opener-20260610-0903-results.md`.
- `docs/test-results/session-11-opener-fixture.md`.
- `docs/dev-logs/sessions/session-11-probe-4-opener-refinement.md` (this file).
- `docs/handovers/session-12-clue-round-generation.md`.

Removed:
- `docs/handovers/session-11-opener-refinement.md` — this session's handover, now consumed.
