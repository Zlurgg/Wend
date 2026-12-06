### Session 42 — live Q&A dropped from the PoC; two base-game fixes; 20Q breakpoint spike planned

**On-device (Wend_E2B emulator, CPU); raw-chat probe + two playtest-driven fixes + a planning close;
220 tests green; 4 commits.** The session began as the planned live-Q&A **game integration** (S41), but
taking it toward the game surfaced that Q&A doesn't belong in the E2B PoC — so it was **dropped and
parked for PCC**, and the playtest that surfaced it drove two base-game quality fixes instead. Closed by
scoping a **separate** 20 Questions breakpoint spike for the next session. Read first: the FINDING boxes
in [`live-qa-game-integration`](../../plans/live-qa-game-integration.md) and the new
[`twenty-questions-breakpoint-spike`](../../plans/twenty-questions-breakpoint-spike.md).

#### 1. Live Q&A → the game: DROPPED (voice, not referee)

Wiring the S41 constrained Q&A into the playable loop read *not-organic* in a live playtest (asked "is it
Japan?", Pip surfaced a material detail instead of engaging). A cheap on-device **raw-chat probe** (new
harness ⑧: bare E2B + a light persona, **no RAG**) isolated the real shape — a **voice/judgement split**:
- **The "not-organic" behaviour was our SCAFFOLDING, not an E2B ceiling.** `QA_VOICE` inherits the
  clue-lens "name the specific concrete things you saw" directive → it dumps material instead of
  conversing. With a plain conversational persona and no material, E2B engages the question, deflects the
  giveaway, contrasts Osaka vs Kyoto correctly — genuinely good **voice**. Two behavioural reflexes
  surfaced and were prompt-fixed (wouldn't confirm a correct guess; reversed roles and quizzed the user).
- **BUT E2B cannot JUDGE geography — the decisive finding.** Handed the judgement, it confabulated
  confidently and inconsistently ("southern hemisphere?"→yes wrong; "china?"→"you've got the country!";
  "europe?"→yes, then **doubled down and told the user THEY were mistaken** when corrected). It plays
  along with *any* guess because it can't compare the guess to the true place even with "Kyoto, Japan" in
  its own prompt. → **the win/closeness verdict must be deterministic code; the model only voices it**
  (the same conclusion the closeness spike pre-registered, and [[project-clue-gate-principle]]).
- **And grounded Q&A LEAKS the bare location, by SALIENCE not overload.** Full-material Bristol leaked on
  turn 1 ("is this the uk" → "Yes, I was in Bristol"); stripping the opener didn't fix it (2/3 lean runs
  leaked the bare town on the FIRST question). Unfixable in-prompt, and the clues themselves carry the
  name — so free Q&A needs a deterministic where-router + honest-failure, a lot of infrastructure for a
  showcase.

**Decision:** the base loop (opener → guess → ask-for-a-clue → reveal) **already is "ask Pip," and it
works** — so ship that; **Q&A is dropped from the PoC and parked for PCC** (which withholds/reasons
better). Captured as [[e2b-voice-not-referee]]; the raw-chat probe (⑧) is a keeper. This also
early-answered the guess-closeness spike's load-bearing question (architecture B — deterministic judge,
model as voice).

#### 2. FORAGER clue reserve → real eateries (commit `37c9df5`)

The playtest also exposed a clue bug: a FORAGER clue said *"pies at Heffers"* — a real bookshop, invented
food — because FORAGER shared one flat reserve with ARCHITECT and, told to "name a food," latched onto the
nearest named item. **Fix:** give FORAGER a **food-only reserve** built from the typed **Eat/Drink**
Wikivoyage listings (`WikivoyagePrimaryFetcher.fetchClueEnrichment` → `ClueEnrichment.eateries`; a pure
structural type-filter, no model call — Wikivoyage's own editor typing is the "is this an eatery?"
judgment, [[feedback-ai-driven-choices]]); `OpenerFixture.menuForLens` routes FORAGER to it, and the
runner **skips FORAGER deterministically when a place has no eateries** rather than confabulate
([[project-clue-gate-principle]]). Reworked the prompt to **lead with naming one of the LISTED eateries +
the food it's known for**, forbidding invented dishes/places. Legacy fixtures (null eateries) fall back to
the general reserve unchanged. **Verified on device:** every fired FORAGER named a real eatery + fitting
dish (Square Orange/pizza, Timberyard/haggis, Wheeler's Oyster Bar/oysters, Maison Fassi/tagine);
Kyoto/Snowdonia/New Orleans (eateries=0) correctly **skipped**. (The single "sourdough at the cafe" miss
that motivated the prompt tweak was N=1 — a later Whitstable run named Wheeler's oysters on the *un*-tweaked
build, sampler variance; #23.) See [[feedback-good-clue-not-no-defects]].

#### 3. Bare-location leaks skipped in the opener picker (commit `d7f240d`)

A playtest Whitstable opener leaked the town outright — *"…step off the ferry **in Whitstable**."* The
user drew the load-bearing distinction: this is **Pip stating where it is**, categorically different from a
**named feature that contains the town** (*"Whitstable Castle"*, *"Llanberis Lake Railway"*, *"Tate St
Ives"*) — the latter is a **clue**, per [[feedback-answer-leak-definition]]; only the bare statement is a
zero-knowledge giveaway. **The smoking gun:** the game generates **3** opener attempts and `pickBest` was
**leak-blind** (loop / menu / length only) — the Whitstable game's three attempts were [Whitstable Castle
(feature), *"in Whitstable"* (bare leak, **PICKED**), no-mention (clean)]; the model *already wrote clean
openers*, the picker just chose the leak. **Fix (selection, not suppression):** a `detectBareLocationLeak`
detector (a place phrase is a bare leak only when it's a **standalone proper noun** — no capitalised word
immediately before/after; an internal-capital continuation like *"el-Bali"* marks a feature, a sentence
boundary still leaks) + a **new dimension in `pickBest`** ranked below loop / above menu+length, threaded
through `pickWriterAttempt(anchorLabel)`. Nothing is stripped; named-feature clues are kept. **Verified on
device:** 5/6 re-test openers clean, **Keswick was the direct proof** (a leaking attempt skipped for a
clean sibling); the one Fez flag was *"Fez el-Bali"* (the medina — a feature), fixed by the internal-capital
refinement (unit-verified both ways: "Fez el-Bali" no longer flags, "in Whitstable. I climb" still does).
Honest caveat: if **all** attempts leak (no clean sibling), the picker can't route around it — a *prompt*
directive would be the next lever, held off until it actually bites (#23).

#### 4. The next session — a 20 Questions breakpoint spike (planned, separate)

User idea: a 20Q game on free-tier Wikipedia (pick a topic → random article → model answers yes/no from
it → guess → win), on the smallest model + the training harness, "to see what the little model can do."
**Pushed back and reframed** (user agreed): 20Q is a pure **yes/no-JUDGMENT** task — exactly the S42
voice-not-referee wall, with **no deterministic-judge crutch** (unlike guess-closeness) — and "smallest
model + training" is the *hardest* framing (smaller = worse judgment; training installs FORM not JUDGMENT,
S23/S24). So scope it as a **breakpoint PROBE, not a shippable game**: a batch runner over a hand-authored
**ground-truth battery** (curated entities × yes/no questions tagged DIRECT / INFERENTIAL / COMPARATIVE /
UNKNOWN × RAG-vs-parametric) → a per-type **% correct** table + the S42 confabulation signatures; **E2B
first** (the ceiling), kill-criterion driven; smaller models + interactive UI only if it clears the bar;
training a later rung. **A separate app surface** (own package `uk.co.zlurgg.twentyq` + a third LAUNCHER
activity; reuses `QaSpikeRunner`/`GemmaEngine`/`ModelStaging`/`parseYesNo` + a new `WikipediaClient`
mirroring `WikivoyageClient`; touches no game/harness-runner code) so concerns don't mix. Expected outcome:
negative-but-publishable — sharpens the voice-not-referee line with a number. Plan (self-contained):
[`twenty-questions-breakpoint-spike`](../../plans/twenty-questions-breakpoint-spike.md); CLAUDE.md
next-session brief repointed.

#### Commits + verification

`2932cc1` (S42 live-Q&A findings + drop Q&A from PoC), `c950264` (raw multi-turn chat probe ⑧ +
persistent ChatSession), `37c9df5` (FORAGER eateries), `d7f240d` (opener bare-location leak). 220 unit
tests green; both fixes verified through the real game on the Wend_E2B emulator. Game JSONs local
(`docs/test-results/` gitignored). See [[e2b-voice-not-referee]], [[feedback-answer-leak-definition]],
[[project-clue-gate-principle]], [[feedback-ai-driven-choices]], [[feedback-good-clue-not-no-defects]],
[[feedback-judge-content-not-shape]], [[project-android-poc-interim]], #2, #16, #23.
