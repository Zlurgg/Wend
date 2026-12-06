# Plan — shippable Android PoC (self-bundled A1 showcase)

> **Planned 2026-06-29 (S33.5 follow-on), for fresh implementation sessions.** The iOS/PCC ideal
> (full pivot to Apple's free off-device large model) is blocked on the PCC entitlement grant. This
> plan is the **what-we-can-do-now** path: a **shippable Android PoC on the self-bundled (A1) model**,
> as a showcase artefact for the whole investigation (portfolio-positioned per `wend-v1.md`). It is a
> *demo of the research*, not the foundation of the future product (which is still the iOS/PCC thing).
> Read first: the S33.5 dev-log entry (the tier research that fixed the frame).
>
> **Presentation + close-out framing:** this plan is the *build*; how the whole body of work is
> **presented** (framework + breakpoint map + pilot as the value) and the **roadmap to "done"** (three
> finish lines) live in [`showcase-closeout`](showcase-closeout.md). Read it for the "where are we
> headed / when is this finished" picture.

## Frame (settled)

- **Tier = A1 self-bundled.** The only viable Android path now — manufacturer on-device (A2) is
  fragmented/flagship-only/version-non-uniform and the *same Gemma 4 family* anyway (S33.5). There is
  no better Android model to graduate to; the genuine upgrade is iOS→PCC, which is blocked.
- **Model = E2B vs E4B** (the smaller pilots are the *size-win* route, not quality — out for a
  showcase). E4B is the one untested A1 option; the S22 proxy (Gemma 3 4B) suggested a bigger model
  crosses the variety floor prompt-only and writes with more capacity. **User decision: test E4B
  first, then pick.**
- **Scope = playable end-to-end for testing**, not store-ready. Store-hardening (onboarding, model
  download UX, crash reporting, store assets) is Phase 4, deferred.

## Phase 1 — model gate: E4B-vs-E2B on-device

> **OUTCOME — S35 (2026-06-29, on-device emulator CPU + research). Decision spread settled to E2B vs
> E4B vs trained-1B; E2B holds the bar; trained-1B is the open rung.** Full write-up:
> [`session-35-android-poc-model-gate`](../dev-logs/sessions/session-35-android-poc-model-gate.md).
> - **Reframe (user):** goal is *good as possible, **small** as possible* → the test is "does a bigger
>   model cross a floor E2B *can't*, and is it worth the size?", not "is bigger better" (trivially yes).
> - **Infra built:** per-AVD model auto-resolve (`ModelStaging.resolveModel` — one APK, each clean AVD
>   loads its sideloaded bundle; clone-AVD-per-model [[feedback-isolated-model-envs]]). 197 tests green.
> - **E4B (3.66 GB, +41%): TESTED → OUT.** 0 errors, no 4096 cap; cleared the S31 landmark-bleed floor
>   (correct deep-cut Fez landmarks, no Marrakech bleed) and did *not* trigger the #21 leak inversion —
>   but did **not** clear the gesture tic, and the win is marginal (E2B's S31 prompt-patch already
>   closed most of its bleed → an edge, not a floor E2B can't reach). Same Gemma-4 family, not a tier
>   change; +1.07 GB not worth it for a showcase whose quality-graduate is iOS→PCC. User confirmed the
>   E2B comparison by read.
> - **Gemma 3 4B (the "same size, more capable" rung): CAPABLE (S22 host) but UNDEPLOYABLE on our
>   stack.** No stock `.litertlm` (only deprecated MediaPipe `.task`); can't self-convert a functional
>   int4 (embedding-table floor + litert-torch nightly rejects mixed precision) → int8 ≈ 5 GB kills
>   size-parity; MediaPipe route rejected (deprecated, runtime-confounded, non-actionable). A
>   breakpoint-map deployability finding.
> - **Trained Gemma 3 1B (−54% size, the "small as possible" candidate): TESTED → OUT (S36).** Staged
>   through the real app, run through the current S29 appetite×form pipeline (off-distribution by design
>   — the 1B learned bare FORM tokens; the run tests **content through the real pipeline**, the
>   product question). **Base-capacity content floor** breaks in ways E2B never does: catastrophic
>   decode loops (Snowdonia repeats a phrase ~20×; St Ives loops a paragraph 6×; a 710w runaway),
>   `<pad>`/stray tokens in prose, foreign-script garble (Bengali/Arabic), confabulated geography
>   (Bristol "tube"/"Oxford Street"). ~6/32 passable (the trained appetite/form skill partially
>   transfers even off-distribution), but ~8/32 catastrophic = disqualifying. **Decisive:** the floor
>   is *base-capacity decode breakdown, not off-distribution-prompt artifact* — the BASELINE arm shows
>   the identical floor on a different off-distribution prompt, and off-distribution prompting can't
>   cause loops/pad/garble. → the **S23/S24 split on-device: FORM/appetite control is trainable; CONTENT
>   coherence is base-capacity** → **retraining the 1B on appetite×form is NOT worth it** (fixes the
>   trainable axis, not the disqualifying untrainable one).
>
> **PHASE 1 CLOSED — E2B holds the showcase.** E4B out (+41%, marginal), 4B undeployable, **1B out
> (−54%, content floor).** Scaling within self-bundled A1 is a wall in **both** directions — bigger
> doesn't fix the floors, smaller breaks down past the 270M↔1B cliff, same-size-more-capable is
> undeployable. This is the measured on-device close of "go smaller via training" (the skipped S25 run),
> confirming S23/S24/S33.5. Breakpoint-map + memory updated. Data + full read:
> [`session-36-trained-1b-device`](../test-results/session-36-trained-1b-device.md); dev log:
> [`session-36-trained-1b-device`](../dev-logs/sessions/session-36-trained-1b-device.md).

**Goal:** pick the best A1 model on evidence, not assumption.

- **De-risked:** a stock `.litertlm` bundle exists — [`litert-community/gemma-4-E4B-it-litert-lm`](https://huggingface.co/litert-community/gemma-4-E4B-it-litert-lm)
  — so this is **download + stage**, not a conversion fight (contrast the *fine-tuned* E2B→LiteRT-LM
  wall noted S21; we run **stock, prompt-only**, untrained, like the S26 E2B form check + the S22
  proxy).
- **Build:** add an E4B staging path (mirror the S23/S26 pilot `ModelStaging` + dedicated engine
  pattern) and an E4B arm to the form-rotation / opener runner. Bigger download than E2B (~2.6 GB+);
  fine for a PoC — Android already does a separate first-run model download regardless.
- **Run (user drives the harness — [[feedback-harness-driving]]):** the same opener + form-rotation
  A/B used for E2B (S26/S29), on the UK anchors, E4B vs E2B.
- **Judge by content, not shape ([[feedback-judge-content-not-shape]]):** read the openers. Does E4B
  *visibly* beat E2B — better prose, fewer of the E2B reflexes (watched-stranger, the
  "[texture] under my [body-part]" gesture tic, the variety floor)? Watch the #21 inversion (a bigger
  model may write better *and* leak place-names harder — the S33 AFM preview).
- **Decision bar (set before reading):** adopt E4B **only if it's a clear win worth re-tuning the
  prompt stack for** (the appetite×form + reflex-suppression stack was shaped for E2B's failure
  modes). Otherwise **stay on refined E2B** — openers are already as-tuned-as-worthwhile (S29–S31).
  Either way, record the result (this is the long-deferred Probe-10-adjacent measurement, on the A1
  bigger-model sub-tier).

## Phase 2 — clue refinement (against E2B) ← **CLOSED (S37)**

> **OUTCOME — S37 (2026-06-30, on-device Wend_E2B + host fixture tooling; 197 tests green).** Clues
> measured on the current pipeline for the first time, then refined to a **reserve-grounded, name-first
> 4-lens set: FORAGER + ARCHITECT (reserve-gated) + TRANSIT (data-fired from Get-around) + LINGUIST
> (non-English gated, sign-reading).** WATCHER + SOUND dropped (no reserve home → invented mush);
> WALKER → TRANSIT. Key findings: the locating power is the **named reserve feature**, not the sensory
> dressing; **section-grounding works only for concrete-noun sections** (Get-around yes, Talk no →
> LINGUIST reverted to sign-reading); **the clue-gate principle** ([[project-clue-gate-principle]]) —
> gate on data-in-hand / rock-solid recall, never sparse recall (TRANSIT ungated). Quality (eyeballed):
> FORAGER + LINGUIST strong, ARCHITECT good-when-named, TRANSIT marginal-but-clean. **#3 reserve
> richness checked (data-level) and CONFIRMED — folded into Phase 3.** Also closed the model-gate
> footgun (E2B-only resolution; 1B/E4B AVDs deleted). Full write-up:
> [`session-37-clue-refinement`](../dev-logs/sessions/session-37-clue-refinement.md). Phase 3 handover:
> [`session-38-game-integration`](../handovers/session-38-game-integration.md).

> **Pickup for the next session.** Phase 1 is closed (E2B holds — S36). The full cold-pickup is
> [`session-37-clue-refinement-e2b`](../handovers/session-37-clue-refinement-e2b.md); this section is
> the plan-level summary. **The session has a sharpened direction** (user-proposed, S36-follow-on):
> reframe clues as **non-chosen activities** drawn from the reserve, not generated sensory detail.

**Goal:** the clue rounds actually work on the model that ships (E2B — Phase 1 closed). **This is the
meatiest remaining refinement** — openers are done (S29–S31), clues are not.

- **Why it's reopened:** S32 was *deliberately light* and premised on *"don't over-invest E2B clues,
  real tuning happens AFM-side."* **That premise is void** — there's no AFM in this plan; E2B/E4B is
  what ships in the PoC, so the clues have to be good on it. And S32 read **old-pipeline data (S13.2
  Probe 6)** — **there is no clue output from the current S16/S29 pipeline.**
- **The clue path is already wired** (`GameSession` → `MultiCandidateClueCellRunner` + gate + the S32
  Forager fix, current `CLUE_LENSES`). So this is **measure + refine**, not build: run clues through
  the current pipeline (current opener + Wikivoyage reserve menu) against the chosen model, read them
  with the guesser question ([[feedback-good-clue-not-no-defects]]).
- **The sharpened direction — clues as non-chosen activities (constrained-RAG #2 applied to clues).**
  Reframe a clue from "a generated sensory observation" to "a real non-chosen activity, surfaced as an
  alternative path" (*"I didn't make it to the slate mines, but I want to go back"*). Half-built already
  — clues consume `reserveMenu = menu − pickedItems`; the shift is *narrate a real reserve item* not
  *invent*. Gives both clue requirements free: novel-by-construction + locale-grounded-by-construction;
  the viability gate becomes deterministic (no reserve item of this kind → no clue).
- **The reserve-kind diagnosis (why it works):** map each lens to "does it correspond to a reserve item
  kind (See/Do/Buy/Eat/Drink)?" and the six split **exactly along S32's strong/weak line** — strong
  **FORAGER/ARCHITECT/WALKER** ground in real items (they were half-doing constrained-RAG); weak
  **WATCHER/LINGUIST/SOUND** have no menu item (people/script/sound are *attributes*, not listings) so
  they're forced to invent. Same lesson as the S32 Forager "who brought it" fix, generalised.
- **Per-lens verdicts (decide on the read, #23):** keep+sharpen FORAGER/ARCHITECT into reserve-selectors;
  **re-point WALKER** off transit (confabulates — [[project-transit-confabulates-e2b]]) onto a passed
  reserve feature; **SOUND** drop-candidate, **WATCHER** on probation, **LINGUIST** the keeper of the
  three (script ≈ region — orthogonal high-value signal no reserve item supplies). A/B the reserve-
  grounded model vs the current six-lens model, per-lens. **Draw on the opener-persona experience**
  (S29–S31): persona = appetite/domain not tone; a lens bites only if it forces a non-default action
  (#12/#4 — the S29 Watcher→Talker recut is the template). Keep #16 (conditions not examples),
  answer-leak definition ([[feedback-answer-leak-definition]]: named features are clues, not leaks — no
  name-stripping). Type-balance lives at the menu build (`balanceListings`), not the planner — but check
  **reserve** balance, it isn't guaranteed.
- **Arbiter:** the explicit-only guesser-eval ([[feedback-guesser-eval-explicit]]) is the proper
  judge of "is it guessable?" — run it only on explicit go; the cheap human good-clue read is the
  default.

## Phase 3 — wire up the full game (the config gap, not a rewrite)

> **OUTCOME — S38 (2026-07-01, on-device Wend_E2B emulator; built + first playtest read; 201 tests
> green).** The playable loop now runs the current best pipeline end-to-end.
>
> **Wired (the handover's gaps, all closed):** (1) opener runs **appetite×form** — one appetite × one
> form per game via `GameSession.pickAnchor`/`generateOpener` (single-cell rotation lists +
> `PROMPT_STRATEGY_OPENER_WRITER_V4_APPETITE_FORM`); (2) **TRANSIT grounding** — new
> `WikivoyagePrimaryFetcher.fetchClueEnrichment` fetches the "Get around" section → `OpenerFixture.getAround`
> so TRANSIT fires instead of skipping; (3) **#3 richer reserve** — same enrichment runs a **separate
> clue distill** (relaxed Eat/Drink cap 2→5, bigger candidate set, minus the opener menu), so FORAGER/
> ARCHITECT get distinctive food + iconic buildings without changing the opener menu; runs in
> `startPrefetch` (hidden behind reading, S13.3), best-effort fallback to plain menu−picks; (4) menu
> source verified (Wikivoyage-primary injected; Overpass off the game path).
>
> **Also this session (playtest-driven):** removed the **honest-failure leak-END from the clue loop**
> (the S37 lenses are DESIGNED to name features → bare-token `detectAnchorLeak` can't tell "York Minster"
> from a location statement; kept as a recorded flag only, [[feedback-answer-leak-definition]]); **clue
> button shows only when a clue is buffered** (skipped lenses produced nothing → the old fixed-count
> ask hung on "still looking…"); **anti-repeat anchor guard** (`pickAnchor`; frequency-weighting parked
> for the product); **game points at the full 14-anchor corpus** (8 UK + Kyoto/Lyon/Fez/Salvador/New
> Orleans/Sydney — internationals are the only anchors where LINGUIST fires); **display-only
> markdown-emphasis strip** (E2B italicised `*beignet*`/`*moqueca*` in FORAGER; format-only, recorder
> keeps raw).
>
> **First playtest read (14 games, incl. 3 internationals — the load-bearing findings):**
> - **S38 wiring validated by the data.** TRANSIT strong on internationals (*Elevador Lacerda* Salvador,
>   streetcar NOLA, *TCL* Lyon); **LINGUIST unlocked on Lyon** (French signage *"Musée urbain Tony
>   Garnier"*), correctly gated out for English/UK (rare — ~1/14, non-English only); enrichment reserve
>   surfacing distinctive clues (*Mur des Canuts* Lyon ARCHITECT). Clues generally good on the read
>   ([[feedback-good-clue-not-no-defects]]). Typical game = 3 clues (FORAGER+TRANSIT+ARCHITECT); +LINGUIST
>   on non-English. One minor **distinctiveness miss** — Lyon FORAGER surfaced "Pitaya Thaï Street Food"
>   (relaxed-cap noise, not a chain); watch for recurrence, tighten the clue distiller's favour-distinctive
>   if it persists.
> - **The stock-beat armature RECONFIRMED on internationals** — Lyon/Salvador/NOLA all show the
>   "[texture] under my [body-part]" gesture (Lyon *"stones rough under my worn shoes"*, Salvador *"heat
>   radiating up into my hands"*) + the sit/stand-and-watch(-at-water) closer (all three). Strong evidence
>   it's **base-model-deep, not prompt/place-fixable** — the S30/S31 gesture-armature finding, now on
>   Kyoto-scale variety; E4B didn't clear it either (S35). **The appetite still bites underneath** (Lyon
>   TALKER = overheard talk, NOLA MAGPIE = small objects, Salvador FORAGER = the moqueca). Stays an
>   **AFM/PCC comparison vector**, not a PoC fix — [[project-forms-packaging-not-mode]].
>
> Data: `/tmp/wend-games/game-sessions/*.json` (14 games; `docs/test-results/` is gitignored — local
> only). Next: keep playtesting, then close the spike + write the S38 dev-log entry.

**Goal:** the playable app uses the current best pipeline, end-to-end.

- **The actual gap (confirmed in code, GameSession.kt:249–259):** the game drives the right runners
  but calls the opener in **BASELINE config** — it omits `openerForms` / `openerAppetites`, so the
  live game runs the plain S28-era `GUESS_OPENER` and gets **none of S26/S29/S30/S31**. Fix: pass an
  **appetite×form rotation into the game's `TwoStageOpenerRunner` call** (one appetite×form per game —
  decide the per-day rotation/seed strategy; the crew is hidden, never surfaced to the user per
  [[project-persona-voice-only]]).
- **Verify the menu source:** confirm `WendApplication` injects the **S16 Wikivoyage-primary**
  `MenuFetchSource` into `GameSession` (the GameSession comment still says "live Overpass" — stale;
  the injected source is what matters). Overpass is dropped from the game path.
- **Verify the full loop is playable:** anchor → Wikivoyage menu → appetite×form opener →
  prefetched clues (current path) → guess → reveal → play again. The recorder (S13b) already captures
  it — use the JSON to read real game sessions.
- **If E4B won Phase 1:** point `GameSession` at the E4B engine/bundle (the `ModelStaging` + engine
  wiring from Phase 1).

## Parked idea — a third variety axis: grammatical/structural-device rotation (S38, user-raised)

> **For a future opener-variety session (not Phase 3 scope).** Note it in the S38 handover.
> **→ Scoped into a full spike plan (S38-close): [`opener-style-lever-spike`](opener-style-lever-spike.md)**
> — the grammatical-device axis + opening-line/DOING-LED + conditional distinctiveness-selection, with a
> kill criterion. This section is the seed; that plan is the pickup.

**The idea:** rotate a **writing-style axis alongside appetite × form** to add more per-day variance —
a third rotation dimension in `TwoStageOpenerRunner` (parallel to `openerForms`/`openerAppetites`,
its own `OPENER_ROTATION_*` list, injected into the writer user message, coprime-sized to decorrelate
the triples).

**Crucial framing (settled with the user):** this is **grammatical/structural devices, NOT voice/tone.**
Voice-as-a-directive is *already explored and measured to collapse at E2B* — Session 2/4's voice-only
test found a shared tonal register acts as a gravity well pulling every persona to one "warm-diarist"
voice ([[project-persona-voice-only]]); that's why voice is an emergent OUTPUT of appetite×form, never
an instruction. A tone-rotation axis would re-introduce exactly that, so it stays a **bigger-model
lever** (E4B/PCC hold a register far better) and is out of scope here.

**What DOES look promising at E2B — concrete grammatical/structural devices** (they're *more form*, not
voice): present-tense "happening now", second person, all-short-sentences vs one long unspooling
sentence, fragments, etc. S22's evidence supports it — concrete **"shape" forms were bulletproof
prompt-only** (LIST/NOTEBOOK/CAPTION 20/20) while *conceptual* ones (hold-a-moment, tell-it-backwards)
were coin-flips. Tense/person/sentence-rhythm are concrete rules the model can obey → should bite like
the shape forms.

**The litmus test (#12/#4, the S29 Watcher→Talker recut):** an axis bites IFF it forces a concrete
**non-default behaviour**, not a **mood to hold**. "Write it all in present tense" = behaviour (obeys);
"be wry" = mood (collapses). Pick devices on the behaviour side of that line.

**Measure** the usual way: per-anchor opener overlap + a read ([[feedback-judge-content-not-shape]]);
gated guesser-eval explicit-only ([[feedback-guesser-eval-explicit]]). Watch the length confound (S29)
and that a device doesn't dilute the appetite (the load-bearing content lever).

## Parked idea — pre-warm the NEXT game while the model is idle (S40, user-raised)

> **Cheap PoC-shaped win; note for Phase 4.** After a game's opener + all clues are generated, the
> engine goes **cold/idle** — the user is reading/guessing and we don't (yet) allow live questions, so
> the model has nothing to do. Use that idle window to **pre-generate the next game in the background**
> (pick next anchor → opener → prefetch its clues), so "play again" is instant instead of ~14–38 s of
> opener latency (S19). Fits the existing prefetch shape (S13.3 already generates clues behind reading).
> Care: don't pre-warm before the current game's clues finish (one conversation at a time — LiteRT-LM
> 0.12.0); tear down / discard the pre-warmed next-game if the anchor pool or config changes.

## Parked idea — live Q&A: the user asks Pip questions (S40, user-raised) — "truly using the AI"

> **→ DROPPED from the PoC — S42 (2026-07-03). PARKED for PCC / post-PoC.** The S41 "viable" verdict
> was a harness-battery result; taking it toward the game (S42) surfaced the real shape: organic Q&A is
> *reachable* on E2B (the not-organic playtest behaviour was our clue-voice scaffolding, not a floor),
> but **grounded** Q&A — which the game requires — **leaks the bare location** (salience, not overload;
> unfixable in the prompt, and the clues themselves carry the name — York Minster / Fez el-Bali) and the
> model **can't referee** a guess. The honest fix is a deterministic where-router + honest-failure — a
> lot of infrastructure for a showcase — while **the base loop (opener → guess → ask-for-a-clue →
> reveal) already IS "ask Pip," and it works.** So: ship the working loop; Q&A revisits when the model is
> PCC (withholds/reasons better). Findings + architecture: [`live-qa-game-integration`](live-qa-game-integration.md)
> (FINDING boxes + the where-router diagram); [[e2b-voice-not-referee]]. The raw-chat probe instrument
> (harness ⑧) is a keeper.

> **→ SPIKE DONE (S41): VIABLE.** [`live-qa-constrained-spike`](live-qa-constrained-spike.md) (see its
> OUTCOME box + [`session-41-live-qa-spike`](../dev-logs/sessions/session-41-live-qa-spike.md)) — proved
> constrained live Q&A works on E2B **single-call, light-touch**: a deterministic location pre-filter +
> one grounded answer call + a one-sentence shrug nudge; the gate the plan assumed was the *wrong*
> mechanism (it over-shrugged) and was dropped. **Two follow-ons planned:** wiring it into the game via a
> **shared guess/question input box** ([`live-qa-game-integration`](live-qa-game-integration.md)), and a
> **fresh-session hot/cold "Marco Polo" closeness spike**
> ([`guess-closeness-spike`](guess-closeness-spike.md)). The paragraph below is the original seed.
>
> **The more ambitious version of the idle-model observation above, and arguably the most AI-native
> feature.** Instead of (or alongside) fixed prefetched clues, let the user **ask Pip free-form
> questions** ("what did you eat?", "was it by the sea?") and answer live through the model — the clue
> lenses become a *fallback / hint menu*, not the only path. This is what would make the guess loop feel
> like really interrogating an AI companion rather than revealing canned clues. Real design work: prompt
> the model to answer *from the day's material only* (constrained-RAG #2 — never invent, [[project-transit-confabulates-e2b]]),
> keep the answer-leak honesty (don't state the location, [[feedback-answer-leak-definition]]), latency
> per question (~decode time), and a guard against the user simply asking "where are you?". Product-app
> shaped; a spike could test it on the current pipeline.
>
> **Pie-in-the-sky companions to it (S40, user-raised):** **(a) voice-to-text** — the user *speaks*
> their question to Pip (on-device STT → the Q&A above); **(b) TTS reading** — Pip's opener/clues read
> aloud. Both are platform features (Android SpeechRecognizer / TextToSpeech), not model work — they
> dress the AI-companion feel around the live-Q&A core. Post-PoC / v1.1.

## Parked idea — frequency-weighted anchor selection (S38, user-raised)

> **For the real product (Phase 4 / v1), not now.** S38 added a cheap **anti-repeat guard** to the
> game (`GameSession.pickAnchor` — never draw the same anchor twice in a row; the pool is only 8, so
> uniform-random repeats often). That's enough for playtesting. For the **shipped** product, replace
> it with **frequency-weighted selection over a persisted per-anchor play count** — bias the pick
> toward anchors the user has played *less* (or not at all), so variety holds across their whole
> history, not just consecutive games. Needs a small persisted counter (SQLDelight per `wend-v1.md`)
> keyed by anchor; the weight is `1 / (playCount + 1)`-ish. Composes with the eventual wider anchor
> corpus — or is largely dissolved by random anchor selection (next).

> **S65 — measured COUNTRY skew + weight the pick by country (user-raised).** With the random-Wikivoyage
> pool live, a second, bigger skew showed up: **~30% of games land in the USA** (measured over 174 games /
> 158 unique places — 50 US, ~44 after trimming the Canada/Mexico border cities a bbox over-counts; the US
> is *by far* the most over-represented country, nothing else close). Cause: the pool is picked **uniformly**
> from en.wikivoyage's Guide/Star place categories, and English Wikivoyage is English-and-US-heavy, so the
> flat pick inherits the skew. Fix (parked with the above): **weight the pick DOWN by country frequency** so
> we stop drawing the same few countries — bias by `1 / (countryCount)`-ish over the pool (or a per-session
> country anti-repeat, like the anchor anti-repeat), so a US-heavy corpus doesn't mean US-heavy *games*. This
> is distinct from the per-anchor play-count above (that's variety across a user's history; this is evening
> the **country** distribution of the corpus itself) and from [[feedback-dont-curate-anchors]] (not
> hand-picking rich *places* — just flattening the country histogram). Data-layer, so it's **Track-B / the
> portable core**, not endgame. Load-bearing context: the US is a giant, so 30%-US games is *also* why the
> giant/state-win + "right country, wrong state" work (S64/S65) carries real weight.

## Random Wikivoyage anchor selection (S39 idea → S45 build plan; roadmap-C step 1)

> **Build-ready plan (S45): [`random-wikivoyage-location`](random-wikivoyage-location.md)** — the
> prerequisite to the graded guess ladder (the ladder barely bites on the curated corpus; S18 measured
> the country rung *saturated* there). Design rationale in
> [`random-anchor-selection`](random-anchor-selection.md). Replace
> the curated anchor list with a **truly random Wikivoyage pick** for the game (curate a *filter*, not a
> *list* — [[feedback-dont-curate-anchors]]). Needs a **type filter** (`articleSpecificity`, have it) +
> a **quality filter** (random from the Guide/Star status categories — most random towns are thin stubs).
> **The reframe (user-raised): activity/topic/itinerary articles are a DIFFERENTIATOR, not junk** — Pip's
> day *doing* something (diving a named site, walking a named trail) with local landmarks, guessable at
> region/country. Keep the curated list for the **bench** (reproducible A/B). Complements the graded
> guess ladder (below) — random pulls obscure/activity answers that are region/country-level.

## Gap — guess granularity: game is binary today; the graded "Marco Polo" ladder is unbuilt (S38)

> **The playable game requires the (town-level) correct answer — binary win/lose.** `matchesGuess`
> (`GuessMatching.kt`) accepts a guess iff it contains a place-name token from the anchor label
> ("york" for York; "Cornwall"/"St Ives" for Cornwall / St Ives), generic words stripped. **No partial
> credit, no country/region rungs, no hot/cold.**

- **What we planned (and where it lives):** S17.5/S18 settled the guess target as **country, scored as
  a graded ladder country → region → town** — Geoguessr-faithful, "the first rung of eventual hot/cold
  scoring." At country granularity, naming a town/region becomes a *clue* (you must *know* Cornwall is
  UK), which declaws the copy-the-printed-name leak. **But that ladder was designed for the
  guesser-eval INSTRUMENT (thread E), not the game — and even there only Steps A+B ran; the scoring
  runner (Step C) was never built.** The game's `matchesGuess` was never upgraded from binary.
- **Now sharper because the game runs the full corpus (S38):** a casual player may reach "Japan" from
  Kyoto or "France" from Lyon but not the town → currently a **loss**, exactly the case the
  country-granularity ladder was meant to reward. Binary town-matching gets *harder* with internationals.
- **Two routes, by cost:**
  - **Text graded ladder (cheap, no map):** country → region → town partial credit via label matching
    against bundled country/region facts ([`location-data-api-options`](../notes/location-data-api-options.md)
    already scopes the fact bundle + similarity primitives). Buildable in-PoC if we want graded scoring
    without a map.
  - **Map-picker + true hot/cold ("Marco Polo" ideal, significant dev):** the truest mechanic, but real
    UI work — **best done on the actual product app**, or, if we want to de-risk the approach first, as
    a **separate spike testing an external map dependency** (a map SDK / picker), not folded into this
    PoC. Explicitly post-v1 in `wend-v1.md` ("Hot/cold feedback… requires the map-picker").
- **Decision for the PoC:** leave the game binary for now (it's a working loop); the graded ladder /
  map-picker is a product-app concern. Revisit if binary-on-internationals reads as too punishing in
  playtest.

## Parked idea — district-slice for sub-place variety (S16 lever, re-noted S38)

> **The Wikivoyage-native replacement for the dropped coordinate jitter.** S16 removed jitter: a "day"
> is now a **place** (anchor label → one Wikivoyage article), and per-play variety comes from the seed
> (distiller/planner/writer) + appetite×form — *not* from landing somewhere different. So the same
> anchor always draws the same article → variety is a different *telling* of the same place, not a
> different *corner* of it. That's the S16 landmark-monodominant issue (St Ives: same picks every game).

- **The fix (if same-place sameness bites in playtest):** resolve big/multi-district anchors to a
  **district-level article** per play (London → Camden / Soho / South Bank; each a real Wikivoyage
  destination article), so different games surface genuinely different sub-places. This is "jitter" at
  the place-unit level — the honest way to get sub-place variety back, vs coordinate jitter which the
  Wikivoyage path can't use (it's article-per-place, not point-query).
- **How:** Wikivoyage districted cities link their district articles from the parent; `resolveArticle`
  could, for an aggregate/city article with districts, pick a district sub-article per play (seeded).
  Structural + source-metadata-driven ([[feedback-ai-driven-choices]]) — no place→district map.
- **Scope:** a variety lever, not core-loop. Most current anchors are already place-level (York,
  Whitstable) where this doesn't apply; it matters for large multi-district cities. Composes with the
  wider anchor corpus + frequency-weighted selection. Measure via per-anchor overlap + read.

## Wikivoyage-for-production checklist (S38 research — before any commercial ship)

> **Investigation/playtest use is fine as-is.** We hit the **public** MediaWiki Action API on
> `en.wikivoyage.org/w/api.php` (`WikivoyageClient` — `action=query`/`parse`), free, no key. Our usage
> is ~2 `search` + 1 `parse` per game, and article wikitext is cached after an anchor's first play —
> trivial. These are the flags for a **commercial ship**, not for the PoC.

- **Rate limits (WMF 2024 global limits):** unidentified clients **10 req/min**; with a compliant
  `User-Agent` (name + contact — we already send one) → **200 req/min**. Per-IP/identity (= per
  device), concurrency ≤3, over-limit = `429` + `Retry-After`. Our per-device volume is far inside
  this. ([rate limits](https://www.mediawiki.org/wiki/Wikimedia_APIs/Rate_limits))
- **Commercial path = Wikimedia Enterprise, not the public API.** WMF policy explicitly asks commercial
  reusers to use **Wikimedia Enterprise** (50k req/mo free tier → paid, with SLA) rather than the
  community API. Technically the public API works at our volume, but Enterprise is the "correct"
  commercial route; 50k/mo free covers a lot of games at ~2 reads each. ([usage guidelines](https://foundation.wikimedia.org/wiki/Policy:Wikimedia_Foundation_API_Usage_Guidelines))
- **Licensing = CC BY-SA 4.0 (the load-bearing one, applies to EITHER API):** (a) **attribution** —
  credit Wikivoyage in an About/credits screen (easy, already in `wend-v1.md`); (b) **share-alike** —
  our openers/clues are model-narrated *from* Wikivoyage text, arguably a derivative → the generated
  text may itself need to carry CC BY-SA. Whether AI-transformed output is a "derivative work" is
  genuinely unsettled → **a real legal check before a commercial launch**; safe assumption is
  attribute + share-alike the displayed text. ([Wikivoyage:Copyleft](https://en.wikivoyage.org/wiki/Wikivoyage:Copyleft))
- **Minor code tidy (non-urgent):** S38's `fetchClueEnrichment` re-runs `resolveArticle` (an extra
  `search` per game; the `parse` hits cache) — could reuse the opener's already-resolved title if call
  volume ever matters.

## Parked idea — article images on the Reveal screen (S38 research; Phase-4 feature)

> **A nice reveal-screen enhancement, not core loop.** Wikivoyage articles carry images (hosted on
> **Wikimedia Commons**), reachable from the API we already use.

- **Fetch:** lead image via `prop=pageimages` (one extra param on a call we already make → thumbnail +
  original URL); all page images via `prop=images` → `prop=imageinfo&iiprop=extmetadata` for URL +
  **author + license + attribution string per file**. ([PageImages](https://www.mediawiki.org/wiki/Extension:PageImages) · [Imageinfo](https://www.mediawiki.org/wiki/API:Imageinfo))
- **Only on the Reveal screen** — an image during the guess phase gives the answer away.
- **Per-image attribution is the cost:** each file is separately CC BY / CC BY-SA / GFDL / public-domain,
  each needing its own file-specific credit (author + license + link), retrievable via `imageinfo`
  `extmetadata`; WMF gives no warranty so each must be verified. Heavier than the blanket text
  attribution — a per-image credit UI. Public-domain files need no legal credit (recommended anyway).
  ([Commons: reusing content](https://commons.wikimedia.org/wiki/Commons:Reusing_content_outside_Wikimedia))

## Phase 4 — PoC-shippable polish (deferred, later)

Out of immediate scope; named so it isn't forgotten. Per `wend-v1.md` production-hygiene: onboarding
+ tutorial round, the model-download UX (the ~2.6 GB+ first-run download with progress), crash
reporting, privacy policy, store-listing assets. Only after the loop reads well (Phases 1–3).
Two S38-researched items feed this phase: the **Wikivoyage-for-production checklist** (Enterprise
tier + CC BY-SA attribution/share-alike) and **article images on the Reveal screen** — both above.

## Sequence + working notes

1. **Phase 1 (model gate)** — gates everything: it sets which model Phases 2–3 refine/ship against.
2. **Phase 2 (clue refinement)** — against the Phase-1 winner.
3. **Phase 3 (game integration)** — wire the current opener config + winner model into the playable loop.
4. **Phase 4 (polish)** — later.

Each phase is its own fresh-context session ([[feedback-session-separation]]); the user drives the
harness/device, I prep + analyse ([[feedback-harness-driving]]). Build/tests green at each close.

## Carried facts (don't re-derive)

- **Stock E4B `.litertlm` exists** (`litert-community/gemma-4-E4B-it-litert-lm`) — Phase 1 is
  download+stage. E4B failed *host-side* (S22, mlx loader can't load the E-series) but **on-device via
  LiteRT-LM is unaffected** — it just runs the bundle, like E2B.
- **The game is baseline-config, not drifted** — plumbing intact (TwoStageOpenerRunner +
  MultiCandidateClueCellRunner + prefetch + recorder); the gap is the omitted appetite×form params.
- **Openers done for E2B** (S29–S31 closed the E2B opener exploration); **clues never measured on the
  current pipeline** (S32 = light + stale data).
- **"Go smaller to broaden reach" is measured-closed** (S23/S24) — 1B int8 = 1.2 GB floor; sub-1GB
  content-dead. So the smaller pilots are not a quality option for the showcase.
- Don't relitigate: A1 tier (only Android option), user-data-locality is the load-bearing constraint,
  no output suppression (prompt-side directives only, #22), AI-driven choices ([[feedback-ai-driven-choices]]).

## Read-first (for the implementation sessions)

- `androidApp/.../game/GameSession.kt` (the config gap), `WendApplication.kt` (DI / menu source),
  `androidApp/.../harness/TwoStageOpenerRunner.kt` (the `openerForms`/`openerAppetites` axes),
  `MultiCandidateClueCellRunner.kt`, `Prompts.kt` (`GUESS_OPENER_STANCE`, `Appetite`, `CLUE_VOICE`,
  lens prompts), `ModelStaging` + the S23/S26 pilot-engine pattern (for the E4B path).
- Dev log: S26 (E2B form check + integration), S29 (appetite×form), S31 (opener close), S32 (clue
  pass), S33.5 (the tier research that set this frame).
