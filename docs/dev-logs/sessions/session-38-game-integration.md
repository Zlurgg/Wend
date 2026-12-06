### Session 38 — Phase 3: game integration (+ #3 reserve enrichment) + first playtest read

**On-device (Wend_E2B emulator, CPU); built + first real playtest; 201 tests green.** Phase 3 of the
Android self-bundled (A1) PoC ([[project-android-poc-interim]]): bring the current best pipeline —
appetite×form opener (S29–S31) + the S37 reserve-grounded 4-lens clue set — out of the harness and
into the **playable game loop**, then read real games from the recorder. The game had drifted to
BASELINE opener config (S28-era) with no appetite/form and no clue grounding; this session closed that
and the loop is now playable end-to-end. Read first: the Phase 3 **OUTCOME** box in
[`android-showcase-poc`](../../plans/android-showcase-poc.md); handover:
[`session-38-game-integration`](../../handovers/session-38-game-integration.md).

#### What was wired (the handover's five gaps, all closed)

- **Opener = appetite×form.** `GameSession.generateOpener` now draws **one appetite × one form per
  game** (`OPENER_ROTATION_APPETITES.random()` / `OPENER_ROTATION_FORMS.random()`, single-element
  rotation lists since the game is one cell) and runs the `…-v4-appetite-form` writer strategy. The
  game gets S29–S31; the crew stays hidden ([[project-persona-voice-only]]).
- **TRANSIT grounding.** New `WikivoyagePrimaryFetcher.fetchClueEnrichment` fetches the article's
  **"Get around"** section (same resolved article as the opener) → `OpenerFixture.getAround`, so the
  data-fired TRANSIT lens fires instead of deterministically skipping ([[project-clue-gate-principle]]).
- **#3 richer reserve (the food/iconic-building lever).** The same enrichment runs a **separate clue
  distill** — relaxed Eat/Drink cap (2→5) over a bigger candidate set, minus the opener menu — so
  FORAGER/ARCHITECT get distinctive food + iconic buildings the opener didn't use, **without changing
  the opener menu**. Keeps the distiller's junk-curation ([[feedback-ai-driven-choices]]); names kept
  ([[feedback-answer-leak-definition]]). Runs in `startPrefetch` (hidden behind the user reading the
  opener, S13.3), best-effort with fallback to the plain menu−picks reserve.
- **Menu source verified** — Wikivoyage-primary injected; Overpass off the game path (stale KDoc fixed).

#### Playtest-driven fixes (surfaced live, not in the handover)

Three real bugs the first games exposed:

- **Honest-failure leak-END removed from the clue loop.** A "Yorkshire pudding" FORAGER clue **ended
  the game** — `detectAnchorLeak` substring-matched "york" inside "yorkshire" and fired `ANCHOR_LEAK_END`.
  The deeper collision: the S37 lenses are **designed** to name distinctive features (York Minster,
  Elevador Lacerda), and a bare-token leak detector can't tell a named feature from Pip stating his
  location ([[feedback-answer-leak-definition]]: named features are clues, not leaks). User's call:
  **clues never end the game** — kept `detectAnchorLeak` as a recorded measurement flag only.
- **Clue button only shows when a clue is buffered.** The 3rd-clue request **hung on "still looking…"**
  forever — skipped lenses (LINGUIST gated out for English/UK, TRANSIT with no Get-around) produce
  nothing, but the UI promised `totalLensRounds` (4) asks. Now the button appears only when a clue is
  queued; muted "Pip is finding a clue…" while prefetch runs, "that's all Pip's clues" once drained.
  Added `GameState.prefetchComplete`.
- **Anti-repeat anchor guard.** 8-anchor uniform-random gave York 3 of 4 games; `pickAnchor` now never
  draws the same anchor twice running. (Frequency-weighted selection over a persisted play count parked
  for the product.)

Plus two user-requested changes: the game now points at the **full 14-anchor corpus** (`MultiCountryAnchors.corpus`
— 8 UK + Kyoto/Lyon/Fez/Salvador/New Orleans/Sydney; the internationals are the only anchors where
LINGUIST fires), and a **display-only markdown-emphasis strip** (E2B italicised `*beignet*`/`*moqueca*`
in FORAGER clues; `stripMarkdownEmphasis` on the display copies only — format normalisation, the
recorder keeps raw text so analysis stays honest).

#### The first playtest read (14 games, incl. 3 internationals)

- **S38 wiring validated by the data.** TRANSIT strong on internationals (*Elevador Lacerda* Salvador,
  streetcar NOLA, *TCL* Lyon — the Get-around grounding works); **LINGUIST unlocked on Lyon** (French
  signage *"Musée urbain Tony Garnier"*), correctly gated out for English/UK (rare — ~1/14, non-English
  only); the enrichment reserve is feeding distinctive clues (*Mur des Canuts* Lyon ARCHITECT). Clues
  read generally good ([[feedback-good-clue-not-no-defects]]); typical game = 3 clues (FORAGER+TRANSIT+
  ARCHITECT), +LINGUIST on non-English. One minor **distinctiveness miss** — Lyon FORAGER surfaced
  "Pitaya Thaï Street Food" (relaxed-cap noise, not a chain); watch for recurrence.
- **The stock-beat armature RECONFIRMED on internationals — the headline read.** Lyon/Salvador/NOLA all
  show the **"[texture] under my [body-part]"** gesture (Lyon *"stones rough under my worn shoes"*,
  Salvador *"heat radiating up into my hands"*, NOLA *"amber glass rough and cool against my palm"*) +
  the **sit/stand-and-watch(-at-water) closer** (all three end that way). Strong evidence it's
  **base-model-deep, not prompt/place-fixable** — the S30/S31 gesture-armature finding, now reproduced
  at Kyoto-scale variety; E4B didn't clear it either (S35). **The appetite still bites underneath** (Lyon
  TALKER = overheard talk, NOLA MAGPIE = small objects, Salvador FORAGER = the moqueca), so the content
  layer works; only the sensory gesture + closing beat are stuck. Stays an **AFM/PCC comparison vector**,
  not a PoC fix — [[project-forms-packaging-not-mode]].

#### Parked for the product (all captured in the plan)

Six items surfaced/confirmed this session, all noted in `android-showcase-poc.md`: (1) a **grammatical/
structural-device variety axis** (present-tense/second-person/sentence-rhythm — *more form*, obeys like
S22's shape forms; NOT voice, which collapses at E2B — [[project-persona-voice-only]]); (2) **frequency-
weighted anchor selection** (persisted play count, bias to less-played); (3) **district-slice** sub-place
variety (the Wikivoyage-native replacement for the dropped S16 coordinate jitter); (4) the **graded
"Marco Polo" guess ladder** (game is **binary town-matching today**; country→region→town partial credit
was designed S17.5/S18 but eval-only/unbuilt; true hot/cold needs a map-picker = product-app / separate
spike); (5) the **Wikivoyage-production checklist** (public API fine for playtest; commercial ship →
Wikimedia Enterprise + CC BY-SA attribution/share-alike, a real pre-ship legal check); (6) **article
images on the Reveal screen** (Commons, per-image attribution; Phase-4 feature).

#### Verdict

Phase 3 done — the playable loop runs the current best pipeline (appetite×form opener + the S37 4-lens
clue set with TRANSIT grounding + enriched reserve), validated on 14 real games including internationals.
The clues work and the internationals unlock the full lens set; the one persistent negative — the
stock-beat armature — is the **known base-model floor**, reconfirmed and re-filed as a bigger-model
(AFM/PCC) vector rather than a PoC fix. Remaining PoC work is **Phase 4 polish** (onboarding, model-download
UX, store assets). Data local: `/tmp/wend-games/game-sessions/*.json` (`docs/test-results/` gitignored).
See [[project-android-poc-interim]], [[feedback-answer-leak-definition]], [[feedback-ai-driven-choices]],
[[project-clue-gate-principle]], [[project-forms-packaging-not-mode]], [[feedback-good-clue-not-no-defects]],
[[project-persona-voice-only]], #2, #16, #23.
