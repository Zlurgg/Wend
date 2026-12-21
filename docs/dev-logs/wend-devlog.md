# Wend Dev Log

Working post title: ***Using AI to build on-device AI in KMP***

A living document. Each session, capture decisions, learnings, gotchas, and material the eventual writeup will draw on. Refined and posted later — don't try to write a publishable post in real time, just capture honestly.

## How this log is organised

This file is the **index**. Each session's full entry lives in its own file under [`sessions/`](sessions/) — read the relevant one on demand rather than loading everything every session. Keep the index thin (one-line hook per session) so it stays context-cheap.

When writing a new session entry: create `sessions/session-N-<topic>.md`, then add a one-line entry to the index below.

## Intended publishing targets

To decide later. Candidates: personal blog, dev.to, Medium, Hashnode, kotlinlang.org's blog, possibly cross-posted. Worth picking before the post is written so format/tone can be tuned.

## Tone and angle

**Voice — written as Pip.** The narrative blog writeup is told from Pip's first-person perspective: postcards from a small character about being designed, named, and brought into existence by its dev. The technical reference ([on-device AI notes](../notes/on-device-ai-notes.md)) stays in straight technical voice. This deliberate split:
- Lets the brand and the content travel together — every reader sees Pip's voice before they see the technical content
- Preserves SEO-strong technical depth in the reference guide for devs searching "KMP on-device LLM"
- Avoids the trap of letting character voice obscure substance — substance lives in the linked reference

**Structural idea worth considering:** the post itself is structured as a sequence of postcards from Pip during the build. Mirrors the app's format, gives the post a visually distinctive layout, naturally enforces tight per-section writing. E.g. *"Postcard 1: I think I might be a wanderer," "Postcard 2: They tried to call me Outpost," "Postcard 3: I went to Rome today (or did I?)."*

**Self-referential framing** is part of the hook: AI (Claude) helped a solo dev build an on-device AI (Gemma 3 1B) that powers a character (Pip) who writes the blog about being built. Honest about all four layers — don't pretend Pip is sentient, don't pretend the dev did it alone, don't pretend the AI did it all. The layered honesty is the interesting part.

**Audience:** mobile devs curious about on-device LLMs, KMP devs wanting to see real shared-UI apps, indie devs interested in solo-dev workflows. Pip's voice should be charming to non-technical readers too — friends might share even if they don't code.

**Tone cautions:**
- *Don't* lean into AI clichés ("I, an artificial mind…") — tired. Pip is more like a tiny diarist than a Black Mirror gimmick.
- *Don't* let whimsy obscure substance. Each postcard from Pip should carry a real decision, learning, or technical insight. Pretty voice with nothing underneath fails the technical audience.
- *Don't* hide the technical depth too deep behind charm — link generously to the on-device AI notes for readers who want the deeper material.

**Technical honesty:** show the wrong turns alongside the right calls. Wrong turns are the most useful thing for a reader — and they fit Pip's voice naturally ("the dev called me Outpost for a day before realising outposts stay put").

---

## Session index

> One-line hook + link per session. Full detail lives in each linked `sessions/session-N-*.md` — read on demand.

- [Session 1 — Scoping, naming, wizard config](sessions/session-1-scoping.md) — three ideas → Pocket Neighbor; named Wend; KMP wizard; portfolio positioning locked.
- [Session 1.5 — MediaPipe → LiteRT-LM pivot](sessions/session-1.5-litertlm-pivot.md) — caught MediaPipe deprecation pre-code; switched to LiteRT-LM; `systemInstruction` first-class.
- [Session 1.6 — Architecture collapse](sessions/session-1.6-osm-collapse.md) — Foursquare → OSM Overpass+Nominatim; three modes collapsed; "Pip reads a menu, doesn't recall world knowledge."
- [Session 1.7 — Lock break: one mode](sessions/session-1.7-lock-break.md) — dropped Local; persona voice-only; real Overpass in the PoC; LiteRT-LM 0.12.0 API verified.
- [Session 2 — On-device measurement](sessions/session-2-measurement.md) — Gemma 3 1B viable conditional on Pattern 3; SD845 unusable, SD8 Gen 3 snappy; constrained-RAG framing surfaces.
- [Session 3 — Personas under sampler](sessions/session-3-persona-test.md) — greedy-default sampler bug; 8% catastrophic-loop rate; persona verdict deferred until Pattern 3.
- [Session 4 — Single persona + Pattern N](sessions/session-4-pattern-n.md) — collapsed to one Pip; 0/48 scored loops, 1 true sub-token loop the scorer missed; investigation framing crystallises.
- [Session 5 — Foundation code](sessions/session-5-foundation.md) — scorer + post-processor + picker + retry + length bump; 72 tests green.
- [Session 6 — Foundation baseline batch](sessions/session-6-foundation-baseline.md) — char-substring loop detector works; length-bump loop attractor; `imagined` 8.3% floor; Phase 1 locked.
- [Session 7 — Probe infrastructure](sessions/session-7-probe-infrastructure.md) — FixtureReplayFetcher + reflex_pool_check + parameterised batch IDs; Phase 2 locked.
- [Session 8 — Probe 1: Gemma 3 1B → Gemma 4 E2B](sessions/session-8-probe-1-gemma-4-e2b.md) — both 1B hard floors fall; reflex pool *shifts* rather than breaking.
- [Session 9 — Probe 2: message-type rotation](sessions/session-9-probe-2-message-types.md) — 7/16 broke shape; constant prompt elements crystallise; varying input shape moves but doesn't break attractors.
- [Session 10 — Probe 3: personas-as-domains](sessions/session-10-probe-3-personas-as-domains.md) — asymmetric bite (Watcher 23/23, Walker 7/23); lever bites IFF it contrasts the model's default.
- [Session 10.5 — Product reframe: verbal Geoguessr](sessions/session-10.5-product-reframe.md) — Mystery becomes the whole app; personas split dual-role (opener vs clue); #9.
- [Session 11 — Probe 4: opener refinement](sessions/session-11-probe-4-opener-refinement.md) — 14/16 pass; air/atmosphere 70%→6% under direct suppression; #10 + #11.
- [Session 11.5 — Bare-baseline diagnostic](sessions/session-11.5-bare-baseline-diagnostic.md) — 9/9 directives earned; menu-walking is model-default, not prompt-induced.
- [Session 11.7 — Clue-round diagnostic](sessions/session-11.7-clue-round-diagnostic.md) — separate CLUE_VOICE; 1 round/lens; lens variation is the novelty mechanism; realistic Probe 5 matrix = 24.
- [Session 12 — Probe 5: clue cells](sessions/session-12-probe-5-clue-cells.md) — 22/24 novel, 0/24 leaks; Walker 8/8 (P3 inversion); #12 + #13. (12.5–12.7 sub-entries in this file + 12.6.)
- [Session 12.6 — two-stage clue cells + viability gate](sessions/session-12.6-two-stage-clue-gating.md) — gate dissolves the Forager regression; Linguist always-on; #18 + #19; 12.7 Linguist recovery (#16 refinement).
- [Session 12.8 — Probe 5i: Claude hosted comparison](sessions/session-12.8-claude-comparison.md) — first real Q4 answer; hosted patches on-device structural imitations; #20 + #21 provisional (single anchor).
- [Session 13.0 — Foundation cleanup](sessions/session-13.0-foundation-cleanup.md) — scorer measures, prompt enforces; ~3,400 lines deleted; #22.
- [Session 13.1 — Multi-seed diagnostic](sessions/session-13.1-prompt-multi-seed-diagnostic.md) — single-seed wins don't survive rotation; revert v9→v8; #23.
- [Session 13.2 — Probe 6: multi-candidate clue cells](sessions/session-13.2-probe-6-multi-candidate.md) — N=3 + 4-axis distinctiveness selection adopted; #24.
- [Session 13.3 — Handover refinement](sessions/session-13.3-handover-refinement.md) — live Overpass baseline + background clue prefetch at opener-render.
- [Session 13a — End-to-end product-loop spike](sessions/session-13a-end-to-end-spike.md) — loop works; "not enough detail to guess" → constraint reframe opens Path C (Wikivoyage). Headline find: Wikimedia Enterprise Wikivoyage API.
- [Session 13b — Infrastructure cleanup](sessions/session-13b-infrastructure.md) — per-session game recorder + GameSession helper refactor; the analytical instrument S14 needs.
- [Session 14a — Path C enrichment spike](sessions/session-14a-path-c-enrichment-spike.md) — data layer works; bottleneck moves to the model's fixed narrative armature; 4096-token cap (not 32k).
- [Session 14b — Opener armature: prescribed-vs-floor](sessions/session-14b-armature-prompt-diagnostic.md) — armature is *mostly prescribed*, not a floor (→ on-device-fixable); GPU had always run CPU on the emulator.
- [Session 14b follow-up — GPU acceleration](../handovers/session-14b-gpu-acceleration.md) — first accelerated load once the model is staged to app-owned storage + cacheDir set (SD8 Gen 3); Q5 latency left open.
- [Session 16 — Data-layer rewrite: Wikivoyage-primary](sessions/session-16-data-layer-rewrite.md) — dropped Overpass; a "day" = a place; data win, but per-day variety bounded (landmark-monodominant anchors collapse). Seeds the guesser-eval loop.
- [Session 17 — Guesser-eval Step 0](sessions/session-17-guesser-eval-step0.md) — the leak is *fame*, not the name; needs a knowledge-stratified spread (ceiling vs median); #25 candidate.
- [Session 17.5 — S18 planning](sessions/session-17.5-s18-planning.md) — guess granularity = country, scored as a graded ladder; country Step-0 comes before the runner.
- [Session 18 — Steps A+B: multi-country corpus + country guesser](sessions/session-18-step-ab-country-guesser.md) — country rung *saturated* (both tiers 24/24); G2 copy-to-win dissolved; graded ladder mandatory; global-median persona validated.
- [Session 19 — Deliverable gap-audit + Q5 latency](sessions/session-19-deliverable-gap-audit.md) — write the deliverable now (pilot is the pre-registered open branch); drafted Part 1; Q5 measured (14.3s GPU / 38.0s CPU per opener, prefill 8.3× / decode 2.2×).
- [Session 20 — Deliverable Parts 2+3 + pilot kickoff](sessions/session-20-part-2-breakpoint-map.md) — breakpoint map (honestly-uneven, per-tier evidence grades) + planning doc; two forward paths (iOS platform move vs controllability pilot).
- [Session 21 — Controllability pilot, gate 1](sessions/session-21-pilot-gate1.md) — form-obedience 41%→91% (trained Llama-1B); the variety floor is crossable by training; the bottleneck is fine-tune → on-device *conversion*.
- [Session 22 — Path-1 prompt-only variety](sessions/session-22-path1-prompt-only-variety.md) — Gemma 3 4B obeys forms prompt-only ~81% (no training); form-set locked (drop MOMENT+REVERSE); training's value = the on-device size win.
- [Session 23 — Gate 2: trained 270M → `.litertlm`](sessions/session-23-gate2-270m-conversion.md) — conversion verified through the real runtime on the Mac, but 270M content = nonsense (base-capacity, not int8); FORM trainable / CONTENT base-capacity.
- [Session 24 — Smallest content-usable: Gemma 3 1B](sessions/session-24-smallest-usable-1b.md) — 1B trained + converted (int8 1.2 GB), smallest content-usable base; cliff is between 270M and 1B.
- [Session 26 — Form-rotation into the real opener](sessions/session-26-form-integration.md) — shipped E2B obeys forms prompt-only; variety up (0.269→0.234); fork decided = E2B prompt-only.
- [Session 27 — Form-set re-cut + the menu-gate finding](sessions/session-27-form-set-and-menu-gate.md) — dropped LIST (not a story); the real gate is the activity menu; two constraints locked (one model; menu organic + uncached).
- [Session 28 — Activity-menu rework](sessions/session-28-activity-menu-rework.md) — structured typed listings + type-balance; variety 0.269→0.161; forms vary *packaging* not *mode* (tour-log, not adventure).
- [Session 29 — Appetite-personas × forms: the opener gets a stance](sessions/session-29-appetite-personas-forms.md) — persona-as-want bites at the opener; orthogonality is the discipline (Watcher→Talker recut); crew locked.
- [Session 30 — Transit dropped + opener polish + continent/stone probe](sessions/session-30-opener-polish.md) — transit-as-means is an E2B wall; place dissolves the stone reflex; the sensory-gesture armature is model-deep.
- [Session 31 — Opener refinement: prompt-fixable vs E2B-floor](sessions/session-31-opener-refinement.md) — landmark bleed tracks knowledge density; gesture tic is model-deep; REVERSE fixed. Closes the E2B opener exploration.
- [Session 32 — Light clue-round pass](sessions/session-32-clue-round-pass.md) — clues as-tuned-as-worth on E2B (drop Forager's "who brought it"); the load is WALKER/ARCHITECT/FORAGER; then the AFM gate.
- [Session 33 — The AFM gate → PCC target](sessions/session-33-afm-gate.md) — AFM fixes both E2B floors but writes blander; ship target relocated to Apple's PCC cloud model; entitlement applied.
- [Session 33.5 — Android on-device tier (A2)](sessions/session-33.5-android-tier-research.md) — Android AICore fragmented/flagship-only, same Gemma-4 family; E2B is a decent proxy; the genuine graduate is iOS→PCC.
- [Session 35 — Android PoC model gate](sessions/session-35-android-poc-model-gate.md) — E4B out (+41%, marginal); Gemma 3 4B undeployable; E2B holds.
- [Session 36 — Trained 1B on-device: OUT](sessions/session-36-trained-1b-device.md) — base-capacity content floor (loops/pad/garble/confab); Phase 1 closed — scaling within A1 is a wall both ways.
- [Session 37 — Clue refinement: reserve-grounded name-first 4-lens set](sessions/session-37-clue-refinement.md) — FORAGER + ARCHITECT (reserve-gated) + TRANSIT (data-fired) + LINGUIST (non-English gated); clue-gate principle.
- [Session 38 — Phase 3: game integration + playtest](sessions/session-38-game-integration.md) — appetite×form + 4-lens wired into the playable loop; stock-beat armature reconfirmed on internationals.
- [Session 39 — Opener style-lever spike](sessions/session-39-opener-style-lever.md) — armature holds (base-model-deep); tense/person become controllable variety knobs; drop second person.
- [Session 40 — Style levers into the game + reveal UX](sessions/session-40-style-levers-in-game.md) — person pinned to first (genderless + clue-consistent); progressive reveal + win/give-up dialogs; two playtest bug-fixes.
- [Session 41 — Constrained live Q&A spike](sessions/session-41-live-qa-spike.md) — viable single-call, light-touch (location pre-filter + one grounded answer + shrug nudge); the gate was the wrong mechanism.
- [Session 42 — Q&A dropped from the PoC; two base-game fixes](sessions/session-42-qa-dropped-clue-opener-fixes.md) — E2B is a voice, not a referee; FORAGER eateries reserve + bare-location leak-pick; 20Q spike planned.
- [Session 43 — 20 Questions breakpoint spike](sessions/session-43-twentyq-breakpoint.md) — E2B referees bounded category/property yes/no (~95% RAG) but breaks on comparison + honest abstention (7% lie); STOP.
- [Session 44 — Deliverable fold-in: the judgement axis](sessions/session-44-deliverable-judgement-axis.md) — S41–S43 folded into Parts 1 & 2 as a capability axis; judgement is data, the model is the voice.
- [Session 45 — Plan C step 1: random-Wikivoyage-location build plan](sessions/session-45-random-location-plan.md) — the ladder needs a random worldwide substrate first; promoted to a build-ready plan.
- **Session 46 — Random-location BUILT + the pivot to a placeable itinerary** — swap `pickAnchor()` only (pool 1,107 titles); playtest → map-pin core-v1 + data-fired country/language; two tracks (bench vs clean build). Plan: [`itinerary-opener-spike`](../plans/itinerary-opener-spike.md).
- [Session 47 — The placeable itinerary opener](sessions/session-47-itinerary-opener-spike.md) — built + validated over three baseline batches; content pivot validated (structured/handed-context beats free narrative on E2B).
- [Session 48–49 — The sense-lens register knob](sessions/session-49-sense-lens-finalise.md) — ROTATE-v2 (per-stop, agency-biased) is the game default; the model is the voice, but you can pick/weight *which* voice by naming channels.
- [Session 50 — The Track-B clean-build plan](sessions/session-50-track-b-clean-build.md) — portable-core / E2B-adapter split; the `PlaceNarrator` seam makes the build non-blocked on the PCC entitlement. Plan: [`track-b-clean-build`](../plans/track-b-clean-build.md).
- [Session 51 — Bench clue-tuning arc: country/region steering + ARCHITECT rework](sessions/session-51-clue-country-steer-architect.md) — FORAGER country-steer + region-steer for English places + ARCHITECT prefer-landmark/lead-with-form + a `PlaceContext` cache-version fix. Remaining: [`session-52-clue-arc-remaining`](../handovers/session-52-clue-arc-remaining.md).
- [Session 52 — clue arc: ARCHITECT grounding + LINGUIST tightens; the full-read process lesson](sessions/session-52-clue-arc-architect-grounding.md) — data-fired `buildings` channel (See listings + descriptions) so ARCHITECT narrates from the note not the shape-word pool; LINGUIST source-language/town-name tightens (solid); killed the "note" echo + forced name-from-list. Lesson: scripted single-lens reads gave a false positive (Aarhus confab) — human-read the full result vs its material; the residuals are documented floors (grey-stone armature S30/31; confab×steer S31/S51; gate skips = S37 TRANSIT-ungate precedent). Remaining: [`session-53-clue-arc-remaining`](../handovers/session-53-clue-arc-remaining.md).
- [Session 53 — clue read + repairing the context diet](sessions/session-53-clue-read-and-context-fix.md) — ARCHITECT ungated (S37 TRANSIT precedent; all cells fired, zero false-skips) + 4-lens loosening (reviewed → keep). Diagnosed the fluency drop: `d946dbd` un-`@`'d 44 docs → active context stopped auto-loading; fix = re-`@`-import the active arc + an un-`@`-at-close convention. Read (`READ-ungate.md`) → 6 findings (ARCHITECT confabs an unlisted famous building 4/10; new building-name-leaks-town gap; uniform length/one-template monotony). Found the clue arc never loaded the opener's **variety engine** (S28–S49) → wired it in + drafted the **length-tracks-material** lever (fixes monotony AND the bare-name confab). Remaining: [`session-54-clue-arc-remaining`](../handovers/session-54-clue-arc-remaining.md).
- [Session 54 — the length-tracks-material lever](sessions/session-54-clue-length-lever.md) — replaced the flat "keep it short" length *target* with a material-*tracking* directive across all 4 lenses + `CLUE_VOICE` (length is an OUTPUT of the listing; the fixed quota was what FORCED the bare-name confab). 2 device batches, full comparative reads: length now tracks material (ARCHITECT 2–25w), pad-invention gone, and the per-lens opening-template monotony (S53 #6) substantially broke — **more than the "E2B floor" prediction** (FORAGER `I had…` the one holdout). Batch-1 exposed an over-terse honest-out (`Agate House.` dropped a distinctive feature) → tightened ARCHITECT (described feature MANDATORY, bare line only when the listing gives nothing) → batch-2: reduced not eliminated, zero confabs. S52 discipline load-bearing again (8 truncation-driven false-confabs cleared vs full material). Next (undecided): the `leaksLocation` candidate penalty for anchor/major-place leaks (`Cape Cod Rail Trail`, `Sentosa Express`) — obscure features stay clues.
- [Session 55 — clue de-cap + regurgitation: Pip narrates the one thing in his own words](sessions/session-55-clue-decap-regurgitation.md) — the frame: a good clue is Pip narrating the ONE distinctive thing in his own words — not a starved fragment (S54 "…Level 1."), not the guidebook pasted (batch-4 "Real Alcázar. It is a beautiful palace in Mudéjar style…"). Two levers over 5 device batches, zero confabs: **de-cap** (off S54's one-thing cap → rich listings surface their detail, floor 3w→11w) + **regurgitation** (CLUE_VOICE "the one thing that stood out most, told the way you'd tell a friend, not a line read off a page" + ARCHITECT/TRANSIT "in your own words rather than copied") → batch-5 "The Smith Tower, it's a tall building built back in nineteen fourteen". Reverted: the Tier-1 leak guard (name-embedded leaks ACCEPTED, mush is worse — [[feedback-answer-leak-definition]]) and the opener-drop (the opener MODELS Pip's voice + is LINGUIST's real-sign source). Process lesson reinforced: human-read not grounding-check (900-char truncation false-flagged ~20 confabs, all grounded on the full read). Commit `17f4019`. Remaining ([`handover`](../handovers/session-55-clue-arc-remaining.md)): FORAGER dish/steer (B) + LINGUIST under-grounding, via the ARCHITECT own-words pattern.
- [Session 56 — FORAGER known-dish + LINGUIST greeting-reframe + TRANSIT walking-last-resort](sessions/session-56-forager-linguist-transit.md) — carried S55's own-words pattern to the two weak lenses + added TRANSIT, **all three validated over 4 device batches**. FORAGER: name a real dish, stay on food, **known dishes welcome for variety** (user reframe — [[feedback-judge-detail-by-fit]]; Natty Boh/birria/goheimochi land, steer soft on generic picks — accepted). LINGUIST: **greetings are fine, just don't DEFAULT** (user reframe) + always-gloss + place-name guard tightened ("spells OR CONTAINS the name … not even inside a greeting" — closed the Klaksvík "Velkomen til Klaksvík" leak); the under-grounding is the confirmed ceiling → opener-sign grounding **parked for Track-B**. TRANSIT: **walking is a last resort even when commonest** → distinctive modes surface (Vaals *groenfietsen*, Alishan Forest Railway, El Hierro hitchhiking); residual opener-bleed left un-chased. ARCHITECT unchanged/clean. Both reframes overturned my initial "defect" framing — the human read, not the metric, was the arbiter.
- [Session 57 — clue newness (dedup + opener-drop + TRANSIT dropped), image-as-clue + 403 fix, data probes](sessions/session-57-clue-newness-and-probes.md) — the session's focus became **clue newness** (user principle: named things ARE the clue, E2B adds flavour, can't make new info from the *same* thing → new-or-skip): hard-dedup clue channels vs what the opener NAMED (`namedInOpener`, accent/`&`/token-subset), **dropped TRANSIT** (7/9 verbatim opener-bleed, unfixable), **removed the opener text from FORAGER/ARCHITECT** (the S55 opener-drop re-tested under dedup+descriptions+regurgitation → voice HELD, the opposite result), + opener no longer names the language. Validated over 3 device batches → FORAGER/ARCHITECT ~9–10/10 fresh, voice intact. **Methodology milestone: the residual floor is now the E2B armature, not the pipeline** — locked in. Also: Part B LINGUIST-signs reverted (translation-in-data wall = Track-B, [[project-linguist-signs-data-not-prompt]]); Part C image-as-clue built + silent 403 image bug fixed (Coil UA) + private email scrubbed from UAs; probes → famous-people DON'T build ([[project-famous-people-events-probe]]), climate/weather IS the axis → its own session ([[project-climate-weather-axis]]). Part A (map-pin + Haversine + end-to-end playtest) split into its own session.
- [Session 58 — Climate/weather data axis (opener-integration) + agentic-retrieval parked](sessions/session-58-climate-axis.md) — fed the real Wikivoyage "Climate" prose into the opener so Pip's weather is grounded, not confabulated (Palenque "humidity thick as soup" vs baseline "guitar riff vibrated in the air"). **Fetch fix that mattered:** Climate is a level-3 `===Climate===` subsection under Understand, not a level-2 section → needed `extractSubsection` (first batches showed `climate=—` for all). Present ~5–6/10 (gates out cleanly), E2B USES it felt-not-recited, and **leak held on the prompt alone** (Iqaluit's prose named "Iqaluit" ~4× + a File-caption → opener echoed none) → **validated NOT code-stripping the data** ([[feedback-ai-driven-choices]] S58 steer); climate doubles as a variety lever. "Weather needn't lead" nudge = partial (broke the rigid frame; weather still gravitates to open). Venue-name place leaks (Montserrat/El Hierro) = accepted, the map-pin mechanic declaws them ([[feedback-answer-leak-definition]]). Parked: **model-driven/agentic retrieval** as a PCC-tier concept ([`agentic-retrieval-pcc`](../plans/agentic-retrieval-pcc.md)) — not worth the held-data+fetch layer on E2B (bets on its weakest axis; the model already self-selects; lean-prompt is free by feeding less).
- [Session 59 — Map-pin guess mechanic: BUILT on the bench](sessions/session-59-map-pin-build.md) — built the settled-but-unbuilt map-pin + Haversine + distance-band guess. (1) Answer coord made load-bearing: geo-coverage audit (~100%, 157/158), `parseGeo` hardened for the `{{geo|zoom=…|lat|long}}` variant, `(0,0)` fallback killed → repick; on-device-verified (5/5 real coords). (2) `game/GuessScoring.kt` — Haversine + 6-rung `DistanceBand` ladder, 5 unit tests green; geometry referees not the model ([[e2b-voice-not-referee]]). (3) MapLibre Compose 0.13.0 (chosen over Google Maps/osmdroid/static-image after checking CURRENT library state — no key/billing, carries to the iOS port) + `game/MapGuessSurface.kt` (`GuessMap`, tap→drop pin, reveal shows both pins) wired into `GameScreen`. Compiles + installs; **NOT yet playtested on-device** → S60 testing/debug session (kinks: Vulkan-on-emulator render, pin-move, band tuning, show-km, reveal camera). Commits `c1383ee`/`8e9dd9e`/`ce80203`.
- [Session 60 — Map-pin playtest → the finding is a screen redesign](sessions/session-60-map-pin-playtest-redesign.md) — played the S59 mechanic on-device: it **works** (map renders — no Vulkan-blank — pins drop, Haversine bands score), but the ASKING screen is **one flat `verticalScroll` `Column`** (image/opener/map/clues/buttons stacked) — "a bit of a mess" AND the root of the gesture bug (the parent scroll eats the map's pan/pinch; only double-tap zoom-in works, no zoom-out). Three findings folded: verdict text is 6 hardcoded `DistanceBand` strings (geometry referees, [[e2b-voice-not-referee]]); "closest guess" actually shows the *last* guess (`GameScreen.kt:397`); one image per place (`leadImage` `prop=pageimages`). **Decision (user): redesign the screen** — map top-half (non-scrolling, owns gestures, `+/-` zoom buttons) + a **chat-thread** bottom-half folding openers/clues/guess-responses into one conversation with Pip; image always-present-but-blurred, click-to-reveal (reserves space, no wait). No code changed; plan written → [`game-screen-redesign`](../plans/game-screen-redesign.md) (next session's active-work). Then planning, then Track-B.
- **Session 61 — Game-screen redesign: DESIGN LOCKED (no code — design/refinement session)** — resolved the redesign into a build-ready spec ([[feedback-session-separation]]). Settled with the user: **map top / resizable-divider (default 55/45) / chat-thread bottom**, everything (opener whole up-front, clues, verdicts) as **messenger bubbles**; the **postcard folded into the clue rotation** (photo bubble via "Ask Pip" — **reverses** the S60 blur idea); **"Pip is typing…"** on a pending clue; **"📍 Here?"** player bubble per guess; **band-only verdict in-thread** (km on reveal). Load-bearing state addition: an ordered `timeline` log on `GameState` (parallel `revealedClues`/`guesses` can't reconstruct interleave order) + `bestGuessResult` (fixes the S60 "closest = last guess" bug). Verified maplibre-compose 0.13.0 `camera.position.copy(zoom=…)` for the `+/−` buttons (hoist `CameraState`, no gesture dep). Deferred (NOT this pass): model-chosen emoji in Pip's messages (user idea). Full implementation handover = the **"S61 — DESIGN LOCKED"** section atop [`game-screen-redesign`](../plans/game-screen-redesign.md); CLAUDE.md brief → S62 = the build.
- [Session 62 — Game-screen redesign BUILT + playtest fixes + the end-game finding](sessions/session-62-game-screen-build-and-endgame-finding.md) — implemented the S61-locked map-pane/chat-thread split (two components + a root: new `GameColors.kt`/`ChatThread.kt`, `MapPane`+`+/−` zoom in `MapGuessSurface`, `timeline`+`bestGuessResult` state), adversarially reviewed (no bugs), then iterated live over a device playtest: **map tap = the guess** (no submit button), Ask-Pip "Pip is thinking…" state, chat starts at the opener (no premature auto-scroll), map at min size, no clue/attempt counts, **reverse-geocoded "📍 France?" player bubble** (new `ReverseGeocoder`, Nominatim), verdict **emotes + km back + Pip's-voice** rewrite, **OpenFreeMap "liberty"** style (towns/cities/POI) + an **always-km scale bar** (built-in reads miles), postcard 429 retry. **The session's real yield: the end-game finding** — read 10 games; clues reach country/region but the win is a 25 km bullseye, so the endgame is a triangulation tap-fest (Sydney won in 1 [famous] vs Ouro Preto in 26 [grind]; Shimla 42→gave-up at 50 km). Decision: rework to **Geoguessr one-shot + distance-graded score** → [`endgame-geoguessr-scoring`](../plans/endgame-geoguessr-scoring.md) (S63).
- [Session 63 — Endgame rework: best-of-3 → country-win + Pip-voiced temperature](sessions/session-63-endgame-rework.md) — reworked the S62 "25 km bullseye = win" tap-fest into a levelled, clue-first game across two device reads. The **WIN is getting the right COUNTRY** (ISO country-code match via `ReverseGeocoder.lookup` — actual country size, not a radius), best-of-3 to reach it, then an **unlimited bonus town-hunt** guided by an in-**chat** direction **arrow** (↑ rotated to the geographic bearing; map+chat both north-up, so it points the way you'd drag — map rotate/tilt **locked** to keep it true) + warmth band. Pip **VOICES** the warmer/colder (`Persona.GUESS_VERDICT`, geometry owns the band — [[e2b-voice-not-referee]]; hardcoded string = fallback). **Exact km is reveal-only** — removed from the live thread because the OnePlus read (6/7 won, Yellowknife in 8, Tangier in 7) showed people **triangulating the number** instead of reading clues (1–2 clues/game). Retuned `DistanceBand` for country-scale + regraded the voice to scale-terms (no number, no direction). **Opener content gate** (pick the attempt that names ≥2 stops, not just the non-leaking one) fixes the Tangier "generic mood-filler naming none of 12 handed stops" bug. **Postcard-credit de-leak** (`deLeakAttribution` redacts the answer from the Wikimedia Artist field). **Auto-start on launch** + dev tools to a hidden long-press dialog. 278 tests green; built + played on emulator (CPU) and OnePlus (GPU). **Items 5–7 shipped un-playtested → S64 = TESTING on/off device + tune.** User idea captured: **automate playtests** — leverage is the offline **guesser-eval** over recorded game JSONs ([[project-guesser-eval-loop]], explicit-ask-only [[feedback-guesser-eval-explicit]]), NOT UI automation. Handover: [`session-63-endgame-remaining`](../handovers/session-63-endgame-remaining.md).
- [Session 64 — Endgame playtest read → win-unit scaling + km-for-country-phase](sessions/session-64-endgame-playtest-tune.md) — read 10 games on the S63 build, settled four endgame decisions with the user, BUILT the two small ones. **What held:** km-removal DID land on screen (the log km is only the recorder's serialization), best-of-3-to-country works (Mexico/Ambon correctly OUT), the opener content gate works; **retracted** the "opener leak" call (Kennedy Space Center / Zócalo are recall-clues, not country-statements — the Mexico player didn't resolve them, [[feedback-answer-leak-definition]]). **#1 win unit scales with size (BUILT):** flat country-win is trivial for giants — Cape Canaveral "won USA" from West Virginia (1,214 km), Shenyang "China" from Gansu (1,898 km) — so the ~9 giants (`GIANT_COUNTRIES` ru/ca/us/cn/br/au/in/ar/kz) now require the same admin-1 **state/province** (`GeoLookup.region` exposed, `answerLookup` cached, `reachedWin = sameCountry && (!isGiant || sameRegion)`; degrades safe to country-win on null region). **#2 km back for the first-3 country-finding guesses (BUILT):** S63's km-removal was right for the after-win phase (triangulation exploit) but over-applied to the 3-guess country phase where it can't be exploited but disambiguates partial knowledge (Mexico's Italy 10,237 km / Argentina 7,017 km both read identical FROZEN — km shows Argentina is warmer → the Americas); `voiceMiss` appends `· ~N km away` deterministically ([[e2b-voice-not-referee]] holds). **#3 post-win town clue** (DESIGNED not built) + **#4 soften FROZEN voice** (parked). 278 tests green; **NOT yet playtested** → S65 tests #1/#2, builds #3. Handover: [`session-64-endgame-remaining`](../handovers/session-64-endgame-remaining.md).
- [Session 65 — Clue restructure (post-win town toolkit) + de-friend the prompts + endgame fixes](sessions/session-65-clue-restructure-defriend.md) — built decision **#3** (`TOWN_REVEAL` auto-clue on win) → first playtest (Nuremberg) killed it: it **auto-hands the location** ("the game just told me where it was"; `picked_items` literally contain the town) and picking *the most-locating* place is a **judgment** E2B can't do ([[e2b-voice-not-referee]]) → **DROP in S66**. The real fix is the **restructure (user):** clues gated **post-win** (`askForClue` needs `countryWon`; country phase = **opener alone** + km), pre-win **leak rails lifted** from `CLUE_VOICE` + FORAGER/ARCHITECT/LINGUIST → freed post-win **town-narrowers** (retrieval-not-judgment, opt-in via "Ask Pip"), 3 `PromptsTest` leak assertions flipped to regression guards. **De-friended the prompts** (user: "drop all this your-friend stuff — Pip doesn't address the user") — invented recipient stripped from `GUESS_VERDICT`/`GUESS_ITINERARY`/`CLUE_VOICE`/`GUESS_OPENER_STANCE`/`TOWN_REVEAL` + user-messages, **reworded to keep tuned behavior** (anti-recital lever held). **Giant "right country, wrong state" fix** — a right-country/wrong-state guess used to read as *wrong country* (leave the US you just nailed); now "✅ Right country — that's the United States! … Find the right region" (not a win; deterministic + warmth + km). **Measured the anchor skew: ~30% of games land in the USA** (uniform pick over US-heavy en.wikivoyage Guide/Star categories) → parked **country-weighting** the pick (Track-B/data-layer). 278 tests green; restructure **barely playtested** (~3 games) — this session's prompts are the **A/B baseline**. **S66 = full prompt review (simple/clear/no-justifications/apply-lessons) + drop `TOWN_REVEAL` + test the restructure.** Handover: [`session-65-remaining`](../handovers/session-65-remaining.md).
- [Session 66 — Place-matched A/B harness + prompt-review tuning loop (baseline → pass-1 → pass-2)](sessions/session-66-prompt-review-ab-harness.md) — built a **place-matched A/B harness** (the session's reusable yield): `captureAnchors(n)` picks N random real-Wikivoyage places → persists `ab-anchors.json` (with `resolvedTitle` for exact re-fetch), `replayCapturedBatch()` reruns the SAME places through the real `generateItinerary`+`generateAllClues` pipeline (game flow **minus the guess**) → the playtest JSON; two DevDialog buttons; runs on **`WendActivity` (the game), not the legacy `HarnessActivity`** (which A/Bs the deprecated S29 pipeline). Ran prompt tuning as a **training cycle** ([[feedback-prompt-tuning-beat-baseline]], human read = the loss signal) over a fixed 10 (also confirmed the **~30% USA skew**). **Pass-1 (simplify hard):** LINGUIST won (greeting→real signage) but FORAGER regressed to the national STEREOTYPE (Kaiserschmarrn→Sachertorte) + ARCHITECT drifted VAGUE (lost "built 1845") + opener verdicts returned + multi-day bleed — one root: I'd cut the "narrate the SPECIFIC-from-source, not a stereotype/verdict" grounding. **Pass-2 (restore + linking):** verdict-suppression + FORAGER + ARCHITECT grounding **all recovered**; the new **linking lever** produced grounded multi-stop paragraphs with **no confabulated transport** (guardrail held) — partial win; but **openers still too long (6–9 stops) and multi-day got WORSE (4/10)** → diagnosed **structural** (too much input material → spills to "the next day"; S47 cap-the-input lesson). Also: **dropped `TOWN_REVEAL`** (clean deletion, [[e2b-voice-not-referee]]) and **de-brittled the prompt tests** ([[feedback-dont-unit-test-prompt-prose]] — 13 hardcoded-wording asserts → structure/logic/negative; caught 2 real bugs: shape-word "list", `CLUE_VOICE` re-adding the S65-lifted leak rail). 278 tests green; prompts committed at **pass-2**. **S67 = pass-3 (structural length cap: `ITINERARY_STOP_CAP` 6→~4 + cap eateries) then the still-owed interactive restructure playtest.** Handover: [`session-66-remaining`](../handovers/session-66-remaining.md).
- [Session 67 — prompt-review pass-3: the structural length cap (closes the tuning loop)](sessions/session-67-prompt-review-pass3-length.md) — cut the opener's INPUT (`ITINERARY_STOP_CAP` 6→4, new `ITINERARY_EATERY_CAP=2`) + a one-day backstop line — the S47 cap-the-input lever, not more prompt words. Re-ran the SAME 10 through the A/B harness (confirmed on-device the caps applied): **multi-day bleed 4/10 → 0/10, stops down to ~5**, and on the **human read** ([[feedback-good-clue-not-no-defects]]) **7/10 openers read as a genuinely better story of a day** — the tighter input bought a morning→evening→home *arc* + a closing *beat* where pass-2 covered stops then stopped dead (Igls' *"the sky turned a deep, cold grey as I drove back down"*; DC's rooftop-beer dusk; Mecca's metro bookends make the 8-para "outlier" a *fuller* day, not a longer list). **Every pass-2 win survived** — FORAGER even self-fixed Tokyo "fantastic sushi"→*tsukemen*; ARCHITECT 9/10 concrete; LINGUIST untouched; no confabulated transport. Residuals = E2B floor (Mecca's transit-framing paras with `get-around` empty = the last length leak; Soltau list-march; Soltau "delicio" garble; Tokyo 東京タワー place-name). **Prompts committed at pass-3 — the tuning loop is closed.** 279 tests green. **NOT done: the interactive restructure playtest** (owed since S66 brief #3). Next discussed: how to push openers further (transit-framing + list-march levers). Handover: [`session-67-remaining`](../handovers/session-67-remaining.md).
- [Session 68 — Recorder gap fix → interactive playtest → clues unlock on country-match](sessions/session-68-recorder-fix-playtest-clue-unlock.md) — fixed the recorder blind-spot (`GuessRecord` now serializes the country phase: `reached_win`/`country_won`/resolved guess place/Pip's `verdict`, via a synchronous-add + async-patch), then ran the owed interactive playtest (~18 games). **THE finding: E2B clues are country/region-level at best and can hard-leak the town at worst** (Chipping Norton ARCHITECT named "Chipping Norton"; Lake Alfred FORAGER "Taste of Florida Café") → the S65 "freed clues = post-win town-narrowers" premise **does not hold on E2B**; the town-hunt runs on the **arrow + warmth (geometry)**, not clues. Built off the read: **clues unlock on country-*reach* not country-*win*** (`GameState.countryReached` split from `countryWon` — a giant's right-country/wrong-state guess now opens Ask-Pip mid region-hunt; arrow still gated on the real win), the **postcard moved into the opener** (always-visible unblurred visual break, off the clue rotation — user call), and dropped **"Follow the arrow"** copy. Verdict-voice floor on the record ([[e2b-voice-not-referee]]): ocean confabulation (El Malpais "the great blue expanse" on a land guess), LUKEWARM garble (Shimla), far-band sameness (Nanao 16k≈4k). Q#3 giant "right country, wrong state" reads correctly. Positive kept: the descriptive first paragraph ("hard but interesting, makes me want to find out more"). **Direction (user): clues' real home is a responsive-hint-on-guess → S69.** Handover: [`session-68-remaining`](../handovers/session-68-remaining.md).
- [Session 69 — Extreme-quant host-side read: Bonsai 1-bit vs E2B](sessions/session-69-extreme-quant-read.md) — ran the spike's Phase-1 host-side prose read (llama.cpp/Metal, no fork — Q1_0 is mainline) of three Bonsai 1-bit GGUFs vs E2B on the committed 10-place set. Built a reusable host-side harness (`~/StudioProjects/quant-spike/`): the `GameSessionRecord` already serialises both prompt inputs AND E2B outputs, so one bench replay → `extract.py` → `run_read.py` feeds the *identical* strings to each GGUF and lays them side-by-side (presenter, not judge). **Read:** **Bonsai-4B Q1_0 (572 MB) = best prose** (real voice, day-as-story) but **confabulates wrong-for-place** (Goldbichl-as-a-sweet, "Old Courthouse built 1181") + **never terminates**; **8B (1.16 GB) = more grounded but leaks** (names country/city/language — the forbidden rail) + geography confab ("St. Louis, MO" for DC) + bold-garble; **both smaller than E2B (2.4 GB)**; **8B did NOT beat 4B** (param-class ≠ quality at 1-bit). **Reframe (user):** much of the unreliability is our **E2B-tuned harness not transferring** (single-shot, no best-of-N/leak-pick, E2B-era rails) — failures split into instruction-following (tunable) vs confabulation (maybe 1-bit ceiling), not yet separated. Ternary-4B Q2_0 wouldn't load on mainline (tensor-offset mismatch → **needs the PrismML fork**). **Strategic prize (user): the 4B bundles at 572 MB** (install-time asset pack, no first-run fetch) — but only bankable if it can be made reliable. **Decision: S70 = a Bonsai-4B tuning pass** (port our E2B lessons → does the bundle candidate become shippable, or is it a 1-bit ceiling?); the features session is **deferred to after the model investigation** (it's a model-dependent tuning session). Plan: [`bonsai-4b-tuning-pass`](../plans/bonsai-4b-tuning-pass.md).
- [Session 70 — Bonsai-4B opener tuning: v4 locked, the info-gap direction](sessions/session-70-bonsai-4b-opener-tuning.md) — ported our E2B lessons to a host-side Bonsai tuning loop (`~/StudioProjects/quant-spike/tune_opener.py`, best-of-5, temp swept→locked 0.5, no device) and answered the load-bearing question: **the S69 "unshippable" symptoms were a harness gap, not a 1-bit ceiling — and the fix was SUBTRACTION.** Arc: v1 (prose beats E2B but won't terminate) → v2 (closing-beat + temp sweep FAILED termination 5/150; temp 0.5 best; **reclassified leaks** — town inside a real venue name = allowed *activity leak*, only bare announcements flag, [[feedback-answer-leak-definition]]) → **v3 the breakthrough** (strip the E2B richness-push — an instruction to elaborate forever — + frame as a *short note* → **termination SOLVED, picks 10/10 clean, 410w→243w**; the model self-terminates once purpose gives it a model of "done" — user's Q2 clearer-purpose + Q3 E2B-lessons-hindering both landed) → **v4 LOCKED** (kill the sign-quote invitation + food-from-eateries-only + drop the transit ask + research belt-and-suspenders `--jinja`/`top_k 20`/`<|im_end|>` stop → the two *invited* confab classes killed, prose held, ~0 leaks) → v5 (describe-don't-assert killed the worst recall-confab but **whack-a-mole** — signs crept back, prose flattened → **v4 is the floor of what prompt buys; the rest is the model**, Bonsai's S57-armature-floor equivalent). Confab sorts by cause: invented-signs (we invited) + dish-from-non-food (we let food roam) = harness/killed; **factual-recall about the monument (Kaaba-as-red-sandstone) = the info-gap 1-bit residual**. Parallel research (verified): non-termination is a known Qwen3 EOS/template issue (purpose fixed it anyway); 1-bit degrades instruction-following+recall disproportionately to fluency (arxiv 2506.09104, BitNet JMLR); no higher-bit 4B exists (control = stock Qwen3-4B Q8). **Go-leaning on the 572 MB bundle prize.** **User insight = the session's key output: the residual is an info-gap, not prose — retrieval substitutes for recall; we already fetch the full article, we just cap it.** Two queued sessions: (1) **information-sufficiency** (fatter context / gated tool-use — next, my rec) then (2) **responsive-clue-on-miss** (the big-upside capability probe). Then plan → Track-B.
- [Session 71 — Information sufficiency: L1 closes the recall-confab, L2 is the boundary; on-device is the gate](sessions/session-71-information-sufficiency.md) — tested the S70 info-gap hypothesis host-side (new `fetch_context.py` re-fetches the SAME 10 anchors by title + byte-ports `parseListings`/`cleanWikitext`; same byte-identical v4 scaffold). **L1** (each picked stop + its listing **description** — the field the app strips): the marquee Kaaba red-sandstone confab → **5/5 corrected** to black-cloth (facts lifted from the fed text), broad faithful use (Hadrian's mausoleum, Lincoln's Emancipation draft, black rice, Verona flint arrowheads — all verified against source), leak-cost **neutral-to-better** (Mecca 3/5→0/5), termination intact, **reproduced 10/10 clean**. **L2** (+ Understand prose): **no faithful gain, leaks up 7/10 + confab-elaboration** (invented signage — the S68 "a sign that said…" reflex) → **structured wins at 1-bit; feed listing descriptions, not raw prose** (Track-B data spec; flavour-B retrieval → structured facts). **THE answer: info-sufficiency via structured descriptions closes the opener's last weakness → firmer 572 MB bundle "go."** Breakpoint: *at 1-bit, prose survives, faithful use of provided structured facts survives, faithful use of prose does not.* **Leaks-vs-clues correction banked** ([[feedback-answer-leak-definition]] — conflated twice): only *bare-naming the place in the model's own voice* is a leak; famous landmarks + given-name stops ("Igls") = clues/accepted → encoded in the leak-check (Igls 5/5→0/5). Two product metrics reframed (user): readability (fixable "head home" endings + opener-echo) + guessability country→place (guesser-eval; town-as-stop data lever). **Model swap NOT decided — only the opener (1/3 surfaces) validated, all host-side → the on-device viability gate is next: S72 PLAN → S73 BUILD (emulator→device, throwaway spike) → S74 TEST → DECIDE.** Current research (verify live S72): `llama.android` JNI, mainline runs Bonsai-Q1_0, no KMP-native binding, 572 MB → install-time asset pack, **Q1_0 CPU-bound on mobile** (Vulkan broken on Adreno, OpenCL Adreno = Q4_0-only) → wider device compat but CPU tok/s is the S74 measurement. Live-facts lever captured ([[project-live-facts-lever]]). Seed: [`on-device-bring-up`](../plans/on-device-bring-up.md).
- [Session 72 — On-device bring-up: the plan (live-docs verification moved the landscape)](sessions/session-72-on-device-bring-up-plan.md) — planning session (no code) that resolved the S72 open questions and wrote the S73 build plan. **Live-docs verification overturned the S71 seed's key assumption: Q1_0 is now GPU-supported on the Adreno OpenCL backend** (current `OPENCL.md` lists `Q1_0, Q4_0, …` — was "Q4_0-only → CPU-bound"). Nuance: only Q4_0/Q4_1/Q4_K/MXFP4 have Qualcomm's *optimized* MUL_MAT kernels, so **Q1_0 runs via the general path** — GPU is "runs, unknown if it beats CPU," not "won't load." Also verified: `llama.android` still the route (CPU build Mac-buildable, OpenCL wants Linux+android-28); **BitNet.cpp/T-MAC N/A** (need BitNet-arch b1.58 models, not our Qwen3-derived Q1_0); Hexagon = Q4_0-only, out of scope; **PAD ceiling 1–4 GB, 572 MB clears it**. **Decisions locked:** spike in the **bench `androidApp`** (throwaway), **measure-first** on tok/s (bar set in S74), devices = **SD8 Gen 3 + a mid-range** + emulator smoke, **no `PlaceNarrator` seam yet**. ⇒ **S73 is CPU-first**, OpenCL an optional stretch measurement. 6-step build plan + pass criteria written into [`on-device-bring-up`](../plans/on-device-bring-up.md); memory corrected ([[project-extreme-quant-model-options]]).
- [Session 73 — On-device Bonsai bring-up: BUILD the CPU-first viability spike](sessions/session-73-on-device-bonsai-bringup.md) — executed the S72 plan: stood up mainline llama.cpp + Bonsai-4B-Q1_0 (572 MB) on-device in the bench `androidApp` (throwaway, no seam). Built the toolchain (NDK r28c + CMake 3.31.6 via a fresh `cmdline-tools`), a lean hand-written JNI wrapper (`wend_llama.cpp`, ~160 lines over llama.cpp's C API — jinja chat template + `common_sampler` matching the host harness exactly, NOT the heavier upstream `com.arm.aichat` module), CPU-only CMake (`GGML_BACKEND_DL`+`CPU_ALL_VARIANTS` → 7 runtime CPU variants), a `:bonsai`-process runner replaying the **byte-identical v4 opener** over the 10 S71 anchors. Two silent-fail gotchas fixed: **`useLegacyPackaging=true`** (else `ggml_backend_load_all_from_path` finds no `.so` — AGP's `extractNativeLibs=false`) + **`configChanges`** (rotation recreated the activity mid-stage → race). Release build clean (32 MB). **THE gate — does it run acceptably? RUNS: yes** (emulator 8.62 tok/s mean over 10, load 814 ms, **quality holds** = same v4 character/termination/leak-profile as host-side; the runtime swap LiteRT-LM→llama.cpp proven). **ACCEPTABLY on a real flagship: borderline** — SD8 Gen 3 (OnePlus SM8650) CPU ~5–6 → **~7.4 tok/s optimized** (FA-off +43% prefill, 6 threads +22% gen). Two stacked limiters: (1) **fundamental** — Q1_0 uses llama.cpp's *general* un-optimized kernel (the SD8's i8mm can't engage — S72 predicted it), (2) **device policy** — the OnePlus governor pinned cores at ~1.9/3.3 GHz peak even under load (unfixable in-app; if it boosted, ~7.4→~12–13). So ~7.4 tok/s is the *CPU-fallback floor* (borderline UX, ~85 s/opener). **User design call: fastest accelerator first, CPU fallback → the Adreno OpenCL GPU is the next tier** (S72: Q1_0 now OpenCL-supported via the general kernel) — deferred (needs a Linux-ish build; options+costs in [`on-device-gpu-opencl-build`](../plans/on-device-gpu-opencl-build.md): try native Mac cross-compile → free GitHub Actions runner → Colima, no Docker Desktop needed). Personal device cleaned fully afterward (removed the pushed gguf + a leftover 2.5 GB E2B from a prior session + uninstalled). **Not done: GPU measurement, mid-range device, S74 DECIDE** (pending the GPU number, or an explicit go/no-go on the CPU floor). Plan: [`on-device-bring-up`](../plans/on-device-bring-up.md).
- [Session 74 — On-device Bonsai bring-up: the Adreno OpenCL (GPU) tier, measured → GO-leaning](sessions/session-74-gpu-opencl-bringup.md) — built the Adreno OpenCL GPU backend for the throwaway spike and measured it on the SD8 Gen 3. **The OpenCL toolchain cross-compiled clean on macOS** (Khronos OpenCL-Headers + ICD-Loader via the NDK — the handover's flagged Linux-ism risk did NOT bite, so the GitHub Actions fallback was never needed; captured as `androidApp/opencl-setup.sh`). Wired `GGML_OPENCL` behind a **`-PwendOpencl`** opt-in (fails loudly if the prefix is missing — no silent CPU-only downgrade); with `GGML_BACKEND_DL` on, ggml-opencl builds as a loadable `libggml-opencl.so`. JNI gained `n_gpu_layers` + `nativeFreeModel` + `nativeBackendInfo`; the runner now runs **GPU then CPU back-to-back in one session** (shared thermal state) and reports both + the speedup. **The one gotcha — vendor-driver resolution:** first run fell back to CPU (`ggml_opencl: platform IDs not available`) because `libggml-opencl.so`'s `NEEDED libOpenCL.so` bound to **LiteRT's bundled 80 KB ICD-loader `libOpenCL.so`**, which found zero platforms (this device has no `/vendor/etc/OpenCL/vendors` ICD manifest). Fix: **exclude LiteRT's `libOpenCL.so` from the APK under `-PwendOpencl`** so the name resolves to the vendor Adreno driver (`/vendor/lib64/libOpenCL.so`, listed in `public.libraries.txt`, loadable via `<uses-native-library>`, self-enumerating) → `selected platform: 'QUALCOMM Snapdragon(TM)'`, `device: 'Adreno 750'`, 36/36 layers on GPU. **Result (SD8 Gen 3, 10 v4 openers): GPU 15.14 tok/s (min 10.95, max 18.58) vs same-session CPU 5.27 = 2.87×; ~2× vs S73's best CPU ~7.4; prefill ~18× faster (500–650 tok in 3.5–6.5 s GPU vs 63–86 s CPU) → opener wall-clock ~21–35 s vs ~85–134 s; quality HOLDS on GPU** (same v4 character/termination). **The S73 borderline verdict flips → GO-leaning on the GPU-first / CPU-fallback design.** Device cleaned on-and-off ([[feedback-clear-device-records-after-pull]]). **Old-device datapoint — OnePlus 6T (SD845 / Adreno 630 / Android 11) = UNUSABLE on CPU:** GPU didn't engage (old Adreno driver; fallback logic degraded correctly), 6 GB RAM held the model (loaded 685 ms, no OOM), but CPU = **1.21 tok/s gen + 309 s prefill = ~8 min/opener** (killed after 1). ⇒ **the "wide CPU compat / any arm64 Android 8+" hope is DEAD for usable UX — on-device Bonsai-4B-Q1_0 is gated on a modern GPU** (recent Adreno + OpenCL driver); CPU-fallback is a correctness safety net, not a tier. **Formal S74 DECIDE = GO, device-range scoped to recent flagships** (~2022+ Snapdragon 8-series). Next = rebuild the pipeline around Bonsai behind the Track-B `PlaceNarrator` seam (GPU-first/CPU-fallback narrator) → new-product-app plan. Session: [`session-74`](sessions/session-74-gpu-opencl-bringup.md).
- [Session 75 — Re-base plan: putting Bonsai in place (beat-1 planning, no code)](sessions/session-75-bonsai-rebase-plan.md) — resolved the S74-close seed [`bonsai-pipeline-rebase`](../plans/bonsai-pipeline-rebase.md) into a plan: five open questions answered, tuning arc sequenced. **Two headline decisions (user): (1) re-base HOST-SIDE FIRST** — tune clue + verdict on Bonsai in `~/StudioProjects/quant-spike/` (the opener's proven read/tune → on-device arc) *then* Track-B; **(2) ONE llama.cpp narrator serves BOTH platforms → the cross-platform fork COLLAPSES** — Bonsai on llama.cpp runs on Android (JNI, S73/74) and iOS (Swift bindings), so the LiteRT-Android + Apple-PCC-iOS split is dropped for a single `:narrator-bonsai` behind an `expect/actual` load-path (weights + tuned scaffolds + leak policy in `commonMain`); **PCC + its pending entitlement come OFF the critical path** ([[project-afm-gate-criterion]] superseded as the iOS plan). Seam = unchanged `PlaceNarrator`; **sheds** the E2B compensation stack (sense-lens, appetite×form, two-stage gating, multi-candidate+leak-pick, clue-lens gates — [[feedback-subtract-dont-port-for-new-model]]), **survives** the leak policy + data layer + pipeline shape + map-pin/Haversine + eval instruments. **Responsive-clue-on-miss is no longer a separate feature — the tiered narrowing ladder IS its evolved form.** Beat-2 sequence: **Test 1** (host-side clue-gen read on Bonsai, the region row the hinge — town proven S71-L1, country + region unproven) + a folded verdict/opener-polish read → **Test 2** (bench ladder build + playtest, verify the S68 builds) → **Track-B** (single `:narrator-bonsai`). `track-b-clean-build` re-base note updated (single-narrator, `:narrator-pcc` superseded). **Next = Test 1** (implementation, not planning).
- [Session 76 — Test 1: clue-generation read on Bonsai (all three tiers GO)](sessions/session-76-clue-generation-read.md) — the beat-2 gate: does each ladder tier (country → region → town) HAVE real clues on Bonsai-4B-Q1_0? Host-side (`~/StudioProjects/quant-spike/read_clues.py`), each tier = a Wikivoyage article at that altitude stripped of at-or-below names, best-of-3. **GATE ANSWERED — all three tiers produce real clues, zero leaks.** Country 5/5 (cuisine/language/climate narrate faithfully); **region THE HINGE = YES 4/4** (stripped parent-region article → genuine narrowing: Louisiana bayou/gumbo, Lower Saxony North-Sea/Grünkohl, Queensland sugarcane/tropical, California once fixed) → **Tier 2 has clues, not arrow-only**; town 5/5 (S71-L1 holds; Roppongi uses the killifish-bred-in-space fact). Two findings: **(1) 1-bit latches onto the most vivid fed detail** (California→one Lake-Tahoe caption→whole-state alpine confab) → lead the feed with distinctive sections (data-curation lever; validates "richer data → agentic viable on Bonsai"); **(2) task framing steers confab** ("point at this place"→invented town-origin; "write what you saw there"→faithful) → keep clue tasks in the narrate-the-thing register. User steer banked: NOT against new/deeper/on-demand data — use the model's upper capacity → revived multi-source curated-resource + agentic retrieval; queued a Bonsai tool-use capability probe as its own session. **Next = verdict + opener-polish host-side read, then Test 2 (bench ladder build).**
- [Session 77 — Opener polish + verdict re-base on Bonsai, and a methodology correction](sessions/session-77-opener-verdict-rebase.md) — beat-2 step 2: the last two generation surfaces re-based E2B → Bonsai, host-side. **New keyless live-facts source** (`fetch_live.py`: Wikivoyage `prop=coordinates` + Open-Meteo; only decode is the WMO enum) — it **killed the Igls August-snow confab** (v4 had Pip walking home through "snow falling softly" in August, off the climate prose). **OPENER v4→v5→v6→v7→v9:** dropping the scripted "head home" close **solved ending variety** (6/10 → 0/10 closing on going home) and **IMPROVED termination** (22/30 → 29/30 — it was *costing* it), but the close was doing **double duty** (ending *and* story-arc) so v5 became a gazetteer; **v6** fixed the shape but **naming collapsed 80%→56%** (Berkeley named 0/4 — prose with nothing named is mush, the named things ARE the clue). **Diagnosis excluded three mechanisms** (leak-rail bleed **refuted and inverted**; name length reversed; list position flat) leaving a **uniform ~15–20pp drop across every cut = REGISTER** ⇒ **shape and register are separate knobs and I'd been moving them together**; v5's "real specifics" clause is a register instruction in disguise. **v9** (v6 shape + v5 clause) recovers naming with zero list-shape, and shows **the invented specifics were largely the LIST's doing** (13 → 7 ungrounded numbers, same clause). **VERDICT v1→v6:** the no-landscape rail fixes the ocean confab (5/30→1–2/30); **LUKEWARM garble did not reproduce** (E2B artefact); **far-band sameness is a BAND-GRANULARITY problem, not a prompt one** — feeding the real km *raised* cross-band overlap ⇒ split FROZEN (5,000 km→∞) in `GuessScoring.kt`. Two revisions: **the second person is load-bearing for CORRECTNESS** (subtracting the voice directive removed the addressee → Bonsai made *itself* the subject, inverting who is far off; S65's de-friending over-applied here) and **the band gloss is load-bearing DATA** (stripped → every band collapsed to "far off", including HOT). **THE METHODOLOGY CORRECTION (user, the session's most important output):** the whole v4→v9 lineage had only ever seen the same ten anchors ⇒ **[[feedback-fresh-anchors-each-pass]] — every pass draws a NEW random set; fixes general, never tailored/hardcoded.** Built **`draw_anchors.py`** (mirrors the app's real path, drawn never picked). **Held-out read on 10 unseen anchors: v9 better-or-equal on every axis → ADOPTED — but the naming advantage does NOT replicate** (78 vs 75% = noise): the three iterations chasing v6's collapse were fitting the sample; what replicates is the first change (ending variety + termination). Fresh data also surfaced **a leak-detector flaw** (label tokenization made "the island" a leak for Norfolk Island — **fixed structurally, not with a stop-list**) and **the language name leaking**, which the user reframed as **not a defect: the ideal is a real phrase in the local language, unnamed** — a data-layer want ([[project-linguist-signs-data-not-prompt]]), not a rail. Correction banked: the "Berkeley confabulates the Golden Gate Bridge" claim was wrong — it is in the fed data. **First application of the new rule (a second fresh draw): the wind-as-Beaufort-word change is NOT adopted** — km/h recited 1/50 numeric vs 0/50 Beaufort, wind still narrated either way ⇒ its premise was itself inferred from two sentences on the fixed set. **And the noise floor: the same v9 scaffold names 73/78/58% across three draws (~20pp from the draw alone) while v4 and v9 name identically on the tuning set ⇒ at n=10 anchors treat any naming difference under ~20pp as nothing; don't tune on naming.** v9's adoption stands on ending variety + termination, which replicated. **Closing read (v9 on draw B): the naming failure RECURS on fresh data (Bangkok 0/4, York 1/4, Las Palmas 1/4) but tracks the LISTINGS DRAWN, not the scaffold — York drew outlet-mall listings and Pip wrote an outlet-mall day ⇒ naming reframes as a DATA problem for the multi-source layer.** Also carried: one outright scaffold break (Las Palmas present tense + second person), invented signage surviving an explicit rail (likely the 1-bit floor), temperature recitation at 1/10, and **detail-stapling from list adjacency** — Bangkok fused three listings into one object ("a faded sign: SFX Cinema – 2007": cinema + ice rink share a sentence in the mall listing, 2007 is a different listing's opening year); a known class (S57's FORAGER stapling, E2B base capacity) **reproducing on Bonsai**, vulnerable because that description packs 7+ entities into flowing prose. **THE CONVERGENCE: three instances of one problem — prose blobs where discrete facts were needed** (S76 California weld · Bangkok's rail-emptied Thai-saturated listing · Bangkok's adjacency weld) ⇒ the clearest case yet for the multi-source structured data layer the agentic probe gates. Next = the Bonsai agentic capability probe, then Test 2.

- [Session 78 — the Bonsai tool-use / agentic capability probe (and the pure-recall floor)](sessions/session-78-agentic-capability-probe.md) — the gate from [`agentic-retrieval-pcc`](../plans/agentic-retrieval-pcc.md), host-side, no device, on 10 **fresh** anchors ([[feedback-fresh-anchors-each-pass]]). Two mechanisms (hand-rolled ReAct text **R** vs native Qwen3 tool-calling **T**) × three levels (L0 format · L2 decide+pick · L3 multi-hop+terminate). **Capability verdict: (A) is viable — but only via the native format with a lenient parser.** (1) **Bonsai never emits the opening `<tool_call>` tag** — 40/40, payload otherwise perfect ⇒ a strict OpenAI-style client drops **100%** of its calls, a lenient one recovers 100%; route A must own its parser. (2) **Don't hand-roll a text protocol**: R selects `activities` **0/30** and runs away **8/10** (re-asking the same category, ignoring the served answer), fabricating wrongly when it declines to ask (Dayton→"a restaurant in Chicago", Dilijan→khachapuri, a Georgian dish). T: L2 36/40, L3 **18/20 terminated in exactly 2 hops**. (3) The 2/20 runaways were **re-asks of already-served categories** ⇒ bound the loop by the **menu** (each category once), not a hop counter (user). (4) **Faithful use survives the loop** (S71-L1 holds in an agentic setting — Igls's fed "thunderstorm with heavy hail over the day" narrated verbatim). Three confounds checked against my own instrument: menu **primacy refuted**, lexical-"today" **refuted**, and a **scorer bug found** (arguments-only calls miscounted as termination) that alone moved T's L3 7/10→18/20. **The pure-recall floor (user's question): zero retrieval FAILS at 1-bit** — 6/20 named nothing, and where it names it is wrong (Xi'an → Great Wall + Temple of Heaven + Forbidden City, **all in Beijing**; Igls → Lauterbrunnen, in *Switzerland*), 1/20 genuine local hit, and **7/20 leaked the town name despite an explicit rail** — which **measures** the leak-explosion the plan doc had rejected that branch on a priori. ⇒ **retrieval is load-bearing, not an accuracy upgrade: the model can be the narrator, never the source.** **The NAMES-ONLY rung** (user's sharpening — "'you're in New York, write a day' or 'you're in Central Park, write an activity'?"): a real venue name given, model narrates it. Single-variable (descriptions stripped vs the full control) — **much better, no relocated landmarks**, but it **invents the attributes it can't recall** (Medan's Sun Plaza, a large mall, becomes a street stall with a sign reading *kopi lemak*) and **writes AROUND names it knows nothing about** (Dayton **0/6** — "the old factory", "the building with the red sign" — vs the control's Hoover Block / a B-2 / the Cheesecake Factory's neon sign); the 27%-vs-39% naming fraction is **inside the noise floor at n=1 and not claimed**. ⇒ ladder end-to-end: **nothing (fails) → names-only (specifics invented) → names + structured descriptions (faithful) → + raw prose (worse)**, so **`get(category, anchor)` must return STRUCTURED FACTS, NOT LABELS**. **The ABSTENTION probe** ("why can't it just look it up if it doesn't know?"): **it ALWAYS asks — 139/140, including for things nothing could answer** — the ask is triggered by the tool's *presence*, not by detected ignorance. Serving the irrelevant thing it asked for (n=30): **invents API surface that doesn't exist 10/30** (`{"category":"facts"}`, `"buildings"`, `"people"` — signalling "I need something else" by hallucinating an endpoint, incl. the leak warning shot `{"category":"person","name":"José Manuel Belgrano"}`), **fabricates ~11/30** ("The Old School House in Portsmouth, **Massachusetts**"; *"the person standing next to you was called **'John'**"*), **abstains 3/30**. The two it got right were **both in the served text** ⇒ **it cannot tell a GAP from a FACT** ([[e2b-voice-not-referee]] measured inside a working loop). **Two rules ours to enforce: ENFORCE THE ENUM and never answer an unserviceable request with SILENCE.** **Regimes:** zero-retrieval **fails**; names-only **half-works**; model-directed over a **closed menu works** (needs no place knowledge — only that it is *somewhere*), but cannot detect its own gaps; open-agentic is **ruled out by the leak invariant, not by capability**. **Design conclusion — the A/B fork partly dissolves:** build the multi-source layer **category-addressed** (`get(category, anchor)`) so **B calls it in a fixed order and A lets the model call it**, making the choice a *narrator* change later rather than a data-layer rebuild. Cost correction: hops are **~36 gen + ~68 prefill tokens** with KV reuse, not "another full ~25 s generation" — conditional on the narrator keeping the cache across turns. Next = Test 2.

- [Session 79 — the E2B→Bonsai pipeline review, stage by stage](sessions/session-79-pipeline-review.md) — Test 2 was queued as "build the ladder"; the user asked to **map both pipelines and step through them stage by stage first**. Two docs out ([`e2b-vs-bonsai-workflow-map`](../plans/e2b-vs-bonsai-workflow-map.md), [`test-2-ladder-build`](../plans/test-2-ladder-build.md)) and five measurements on random pool draws. **`IsPartOf` resolves 20/20** (mean 5.3 rungs, min 3) ⇒ **the narrowing ladder is already in the data** and country→region→town is the *floor, not the design*; rung selection must be content-driven (half the immediate parents are empty admin shells). **Field census (1,168 listings): we parse a full typed record and keep 3 fields** — binning `address` 78%, `lat`/`long` 67%, `directions` 43%, `hours` 41%; the QID hypothesis **refuted** (9%). **The upper rungs have no listings but MORE prose** (median 1 listing / 8,900 chars vs the town's 45 / 6,691) ⇒ they are **shape-poor, not information-poor**, and S76's California weld was a region-tier weld, not bad luck; Wikidata supplies a reliable but **thin generic skeleton** (none of S76's region wins were claims) ⇒ **typed anchors + a bounded prose slice**, not typed-replaces-prose. **The distiller is faithful (<1% untraceable) and deleted anyway** — it *rewrites*, so no key survives to attach typed fields ⇒ **any future selection must return references, not text**. **Native script IS reachable via the LISTING not the town**: `alt=` on 17% of listings, **45% non-Latin**, concentrated exactly where it matters — the town's native name *is* the answer, so P1705 becomes a **leak-rail input** instead. One A/B run (**feed width**, 60 gens, 10 fresh anchors, single variable): widening 4→16 stops cost nothing (ends_clean 25/30 both) and **refuted** the S77-derived worry that a longer list raises invented specifics (8→6 numbers, 10→6 propers); human read 2-of-3 to B. **ADOPTED B on the honest grounds** — no measured cost, and it replaces a seeded shuffle with the model choosing (*"the goal is the small model doing as much work as it can be tuned to"*). Decisions: **richest data but "rich" = STRUCTURE not VOLUME** · **use every rung** · **bands operate WITHIN the rung** (supersedes "split FROZEN") · **delete `GIANT_COUNTRIES`, read the win unit from P2046 area** (*avoid hardcoding when the data can supply it*) · **carry geocoding into Track-B**. Stage verdicts: ≈1,000 lines delete from the clue path (the prefetch rotation is structurally incompatible with a guess-responsive ladder), and **after stages 2+3 the data layer makes ZERO model calls**. Test 2's scope grew to **narrator swap + data layer + ladder + playtest**, several sessions. No product code written (deliberate). Next = [`session-80`](../plans/archive/session-80-continent-check-and-narrator-bringup.md): the **continent-rung clue check** (unproven, cheapest open item) then **Phase 0** narrator bring-up.

- [Session 80 — the continent rung, Phase 0, and the full E2B removal](sessions/session-80-continent-check-and-narrator-bringup.md) — two planned pieces plus a scope correction from the user. **Piece 1 — the continent rung: don't FEED it an article; it works from recall.** New host-side `read_rungs.py` on a **fresh** 10-anchor draw, rungs **resolved from `{{IsPartOf}}` rather than hand-listed** (10/10 resolve, 5–7 rungs), a clue generated at **every** rung so the S76-proven rows act as an in-place control, and **forbidden names supplied by the data** — label phrases plus **Wikidata P1549 demonyms** (American/Thai/Finnish/Chicagoan/Madrilenian/Banfite, nothing hardcoded). The leak rail holds at every altitude (2/59, both benign). **Feeding it the article fails, with a mechanism:** a continent article is *about* the name we strip, so stripping leaves subjectless wreckage ("Most of has a temperate climate") and the only intact concrete material is **image captions, which at that altitude name a different place from the answer** — **Europe returned the same *Paphos, Cyprus* caption to 4 of 5 anchors, including Nuuksio National Park, a Finnish forest at 60°N**; North America gave Mexico City *permafrost* and Banff *pre-Columbian Mexican chocolate*. The single-variable follow-up (`read_rungs_nocap.py`, captions stripped) shows it fails **either** way — the predicted stereotype mush. ⇒ **name-stripping degrades in proportion to how central the stripped name is to the article** (town listings barely notice, country articles mostly survive, continent articles collapse), and **caption policy is per-altitude**. **THE CORRECTION (user): I graded the rung against the wrong bar** — I measured *does it narrow toward the answer*, but its job is to move a player who guessed the **wrong continent** onto the right one (clicks Canada off the French in the opener; answer is France; the clue's job is *Europe*). Re-measured with `probe_continent_recall.py`, no article fed: **it does not need Wikivoyage** — *acacia/antelope/savanna* (Africa), *bakery/bread/cheese/archway* (Europe), *banana leaves/buns/bridge* (Asia), *terraced/maize/beans* (South America), *coral/crabs/birdsong* (Oceania) ⇒ **stereotype is the wrong register for narrowing and the right one for identifying a continent**, with zero fetch and **zero leak surface**. **But the signal is buried** (within-continent overlap 0.146 vs cross-continent 0.095, a 1.53× ratio — ~100 words of interchangeable atmosphere carrying ~5 identifying words) ⇒ a **task** fix for Phase 3. Watch North America (weakly identifiable) and **Africa** (savanna/mud-brick-huts every game — a product problem). The anchor-aware variant is **not** the route: told the real place it drops to town altitude and invents one ("the clock tower chimed at 10:03 a.m."; Madrid on a coast; Nuuksio in mountains). Sub-continent passes 4/4 but exists for only 4/10 chains; the middle band is the real find (mean 4.9 usable rungs) and its failures track **article size, not altitude**; town 10/10. **Piece 2 — Phase 0, then the FULL E2B removal (−7,170 lines).** `PlaceNarrator` (opener/verdict/clue + backend + cancel) · `BonsaiNarrator` over the S73/S74 JNI, GPU-first/CPU-fallback, sampler locked at temp 0.5/top_p 0.9/top_k 20/min_p 0 · `BonsaiPrompts` with `SYSTEM_V9`/`TASK_V9` **verified byte-exact by diff, not by eye** · `GameSession` takes the narrator. Then, on the user's challenge (*"wasn't the purpose to REPLACE e2b with bonsai?"* — fair: the first pass left the E2B path alive and justified the split as architecture, which is Track-B product reasoning imported into a throwaway bench), the removal was taken all the way: **the distiller is deleted** (Phase 1's first item, pulled forward — the only remaining thing on the game path wanting LiteRT), so the menu is now the balanced listings rendered as `name — description`, **the same shape the host harness feeds**, and **the data layer makes zero model calls**; `GemmaEngine`, `ModelStaging`, the harness activities/screens, four batch runners, the whole `twentyq` package, the clue-scoring stack and the `litertlm` dependency all go. **Preserved deliberately: the leak policy** (extracted to `harness/LeakPolicy.kt` with its tests) — portable core, it belongs to the game not the model — plus `namedInOpener` for Phase 3's rung dedup. The record was **slimmed rather than ported** (`OpenerCell`, no always-null planner fields). **186 tests green**; the `-PwendOpencl` APK has **zero LiteRT files** and dropped 32 MB → 28 MB ⇒ the coexistence risk this session was written to watch for no longer exists. **The on-device check is still OWED — no device was attached.** **Closed with a live emulator run:** the game plays on Bonsai end to end (staging → `narrator ready on CPU` → 13 distiller-free menu lines → three v9 attempts → map/postcard/opener/pin), and the timing question is answered — `prefill 894 tok in 80–96 s = ~10 tok/s` vs `gen ~8 tok/s`, i.e. **prefill is 63–71% of the wall clock and barely faster than decode**, the S73 Q1_0-general-kernel signature, which S74 already measured GPU fixing ~18×. ⇒ **not a Bonsai-vs-E2B regression; the emulator is a correctness loop, not a speed loop; prompt size is now a latency lever.** The run also exposed that **the swap is not the rebuild**: `ITINERARY_STOP_CAP = 4` still caps the feed (13 lines fetched, 4 fed — S79's adopted arm B never implemented), `getAround` is still fed and got narrated ("Zone A"), and the picker took a leak-free opener naming 1 stop over leaking ones naming 4. Next = [`session-81`](../plans/session-81-ui-and-content-refinement.md), UI + content refinement on this base.

- [Session 81 — the pipeline conversion (Phase 1 + Phase 2)](sessions/session-81-pipeline-conversion.md) — S80 swapped the **model**; this session converted the **pipeline**. The distinction is the point: after S80 the game ran entirely on Bonsai, but the *message* was still E2B-shaped — 4 of 13 fetched stops, Get-around and climate prose, no live weather, picked by a tier scheme that ignored termination. Every item below was decided and measured in S76–S79 and none had been implemented. **No tuning, deliberately** — fitting a scaffold to a structure that is about to move is S77's overfitting error one level up ([[feedback-fresh-anchors-each-pass]]); the order is convert → read → tune, and the read is next session's, because only now does the app feed what the host harness fed. **What landed:** `getAround` + `climate` **deleted** from the message (zero live consumers, and the S80 Madrid opener narrated Get-around back at us — "Zone A") · **live weather + the real LOCAL date** (new `harness/LiveFacts.kt`, ported from `fetch_live.py`: Open-Meteo on the anchor's own coordinates, keyless, one call, the only decode being the **WMO enum** — the tuned **lean** block, condition-first, rounded, no clock times or decimals, because the fat one got *recited*) · **`ITINERARY_STOP_CAP` deleted — arm B adopted properly** (S79 ran the A/B, arm B won, was adopted, and the code never followed; the cap was built for an *E2B* failure that did not reproduce on Bonsai) with eateries **merged into the one balanced menu**, split by type at render · **`Listing` un-flattened** onto the fields the S79 census measured us binning (address 78%, lat/long 67%, hours 41%, alt 17% …) while S77 watched the model *fabricate replacements* for exactly that material — `MenuFetch.Success.menu` is now `List<Listing>`, so **typed fields cannot weld** and **identity survives** to the recorder; deliberately NOT fed to the model yet, since which fields reach the prompt is a content change wanting a measurement · **the host picker ported** — `(clean, ends_clean, named, -words)`, replacing tiers that ignored **termination**, the axis v9's adoption actually rests on · **`ITINERARY_ATTEMPTS` 3→2** on latency (an attempt is ~21–35 s on GPU, ~2:15 on the CPU fallback; also a partial rail subtraction, flagged so the later audit doesn't double-count) · **the leak rail re-based** — phrases not tokens (slash/comma/parens), **handed-name stripping replacing the adjacency heuristic** (adjacency asked whether a name *looks* like a feature; stripping asks whether we *gave* it, and catches the recalled landmark adjacency silently cleared — `detectBareLocationLeak` deleted rather than left as a second contradictory answer), plus **P1549 demonyms + P1705 native label** from Wikidata, replacing the host's hardcoded America/Britain table ([[feedback-ai-driven-choices]]) and closing a hole a Latin-token scan cannot see · **the UI stopped advertising clues that do not exist** (hidden behind one flag, not relabelled) · **`SenseLens` deleted**. **Verified: 197 tests green, `-PwendOpencl` APK clean, and a live emulator run on random anchor Awashima shows every item at once** — `12 menu lines (typed: 6 address, 12 coord, 6 hours, 10 alt)`, `weather=clear sky 24, date=2026-08-10` (the local date in Japan while it was still the 9th here — the property the date change exists for), 12 of 12 stops fed, both attempts `clean=true ends_clean=true` so the third key term decided it, and an opener naming the Itabi at Kanon-ji, Kamaya Beach and Shop Kinbei with **no Get-around drift and no leak**. **One observation, not a claim: the prompt SHRANK while feeding 3× the stops** (793 tok vs S80's 894) — different places, so it wants a real measurement, but prompt size is now a latency lever (prefill was 71% of wall clock). **Out of scope by decision:** the real-hardware GPU check (user — the conversion doesn't depend on it and the emulator is a correctness loop), the rail audit (can't judge a rail while the model is fed the wrong shape), and tuning of any kind. Plan: [`session-81`](../plans/archive/session-81-pipeline-conversion.md). **CLOSED with a full played game** ([`record`](../test-results/session-81-game-awashima-20260809.json) — Awashima, `GUESSED_CORRECTLY`, 52 min, 8 guesses, **`clue_reveals: []`**): Thailand 4,640 km → **Japan on guess 2, country won** → Hokkaido 501 → 377 → 158 → 45 → **66** → 21 km bullseye. **The country was never the hard part** — the opener's Kanon-ji / Kamaya Beach / Shop Kinbei read as Japan immediately, so the ladder's *upper* rungs had nothing to do and **six of eight guesses went below the country, where there is no information at all**; the trajectory regresses twice, because a warmth band and an arrow give nothing to reason *from*. The S62/S63 tap-fest, intact ⇒ the clearest argument yet for the ladder, and a hint that **it earns its keep below the country, not above it** (n=1 on an unusually legible anchor, so the honest claim is that *which rung strands the player is anchor-dependent* — itself an argument against a fixed ladder shape). Also exposed a live **verdict-voice defect**: a 4,640 km COLD guess voiced *"You're not far off"* — the prose contradicting the band it is voicing, the same class as S77's inversion. ⇒ the user called the next session: **design the clue setup** ([`session-82`](../plans/session-82-clue-design.md)), pushing the read to [`session-83`](../plans/archive/session-83-the-read.md). **Branching also changed: work is on `main` from here** — the spike-branch structure did not hold, because this app has become the testing harness for the real thing.

- [Session 82 — the port audit: getting ALL of the Bonsai work into the game](sessions/session-82-port-audit.md) — called by the user at S81 close: *"if we still have work we've not ported over that's our 1st concern"*. S80 was "the model swap" and S81 "the pipeline conversion"; both were true of the **opener path** and quietly assumed true of the **game**. Walked all 15 surfaces/stages against the spike artefact that tuned each, **diffing rather than eyeballing**. **Three gaps, all closed.** **(1) The VERDICT was still the E2B persona** — `systemInstructionFor(Persona.GUESS_VERDICT)` is `read_verdict.SYSTEM_V1`, the baseline S77's arc was measured *against*; v6 was tuned on Bonsai in S77 and never ported. Now `BonsaiPrompts.VERDICT_SYSTEM_V6`, byte-exact, and it was **the last E2B prompt on the game path**. Re-read v1-vs-v6 over 7 band cases best-of-5, with the S81 game's own case added (`COLD @ 4,640 km`): **the observed contradiction is gone** — v6 says "far off" 5/5 where v1 softened it and confabulated landscape ("buried in snow", "icy corner"), and v1's LUKEWARM line reads *warmer* than its WARM line. **Honest cost recorded:** v6's far bands collapse (FROZEN pair word-overlap 0.75 vs v1's 0.17) — not a regression but S77's *far-band sameness*, a **band-granularity** problem, and **wider than FROZEN**: COLD's and FROZEN's glosses are near-synonyms, so the verdict has nothing to differentiate them with. **(2) The STOP DESCRIPTION BUDGET** (not on the plan's list, and the biggest): the app cut **every** description at a flat 160 chars mid-word; the harness cut **stops** at a sentence boundary under 500 chars / 3 sentences and kept 160 for **eateries only** — `fetch_context.py` names the case in a comment (*the Kaaba's "Covered in black cloth" sits at char ~152, cut at 160*), i.e. the app was running at the cut the S71-L1 finding exists to replace. **Measured on the adopted arm-B feed: 78% of 139 stop descriptions were >160 chars, median 267, max 496** ⇒ the model was getting ~60% of its tuned material, severed mid-word. Ported as `capStopDescription` + a separate `renderEateryLine`. **(3) A DISTILLER-ERA CEILING:** `DEFAULT_MAX_MENU_LINES = 13` was the distiller's *output* ceiling; the distiller went in S80 and the number stayed, capping the adopted arm-B menu — **arm B fed 18 lines**. The cap MOVES to `MAX_LISTING_CANDIDATES`, as the Eat/Drink cap did in S81. **Deliberate divergences recorded** so nobody "fixes" a decision: `ITINERARY_ATTEMPTS = 2`, no verdict picker (one generation vs the harness's best-of-5), leak-phrase floor >=3 vs >=4, live-block halves gated independently. **Not applicable today, owed at Phase 3:** the `alt=`-strip/keep-captions cleanup and section order/caption policy are **article-prose** concerns and the app feeds the model none. **Verified:** 202 tests green, `-PwendOpencl` clean, all three scaffolds diffed byte-exact, and an emulator run on random anchor **Kingston (Ontario)** shows both data fixes at once — **18 menu lines** where the cap would have fed 13, and a **1,401-token prompt** against S81's 793–894. **The cost is real and measured: prefill is now ~88% of CPU wall clock** (123 s of 140), which is exactly the lever **S83 measures** — bigger now, not smaller. **Then a fourth, caught by the user's push (*"what is the reluctance to make the change?"*): the VERDICT'S BEST-OF-N.** I had filed *"the verdict has no picker"* as a deliberate divergence; it never was — the app took ONE unfiltered sample where the harness reads **best-of-5 and chooses**, so every played verdict was systematically worse than the read that adopted v6, for reasons unrelated to model or prompt. It sat beside `ITINERARY_ATTEMPTS = 2` and inherited its framing — **the same leftover-that-looks-like-a-decision as `DEFAULT_MAX_MENU_LINES`**. Raising N is **alignment, not tuning**, and unaligned setups mean later reads get confounded or **re-derive Bonsai work already done**. **`VERDICT_ATTEMPTS = 3` with a picker**, keying the harness's `(clean, endsClean, brief, -words)` but sourcing `clean` from the **data-supplied leak rail** + a `\d` scan rather than the harness's hardcoded landscape/direction vocabularies (its own docstring: *"never a filter in shipped code"*). Affordable because the verdict is not prefill-bound (~20 s CPU / ~2 s GPU vs an opener's ~140 s) ⇒ **per-surface generation policy, not one global N**. **Otherwise no tuning** — every other change restores something measured elsewhere.

- [Session 83 — THE READ: the app against the host-side v9 baseline](sessions/session-83-the-read.md) — the comparison the S81 conversion existed to make honest, deferred twice on purpose and run at last on **real hardware** (OnePlus CPH2581, SD8 Gen 3 / Adreno 750), which also closed the **GPU check owed since S74** (`ggml devices: GPUOpenCL (GPU);CPU (CPU)` → loaded on the GPU tier in *this* build, in the main process, not inferred from S74's separate one). **THE HEADLINE: the app now produces what the harness produced.** Like-for-like against S79's feed-width arm B — same feed shape, same v9, same N, all-candidate, fresh anchors — `ends_clean 26/30 vs 25/30 · leaks 1/30 vs 6/30 · next_day 0/30 both · ungrounded numbers 5 vs 6 · named 2.1 vs 2.7 · words 245 vs 219`. Every axis that replicated matches ⇒ the S76–S79 scaffold work transfers to the product and tuning can resume on the app. **Two traps cleared first, either of which manufactures a false gap:** naming **cannot be compared as a percentage** (the v9 tuning read ran at `STOP_CAP = 4`, so its 73% is 3-of-4 where the app divides by ~18 — counts only, and it is report-only regardless), and **picked-attempt figures are not comparable to the harness's all-candidate totals** (the picker exists to surface the clean candidate, so scoring only the picked one measures model *and* picker against a number that never had one). **THE BLOCKER, and it was NOT us: Wikimedia rate-limiting.** Two runs died with `You are making too many requests` — the picker 429'd on all five rerolls, fell through to a **curated anchor** (which would have broken the fresh-draw rule invisibly), then failed that fetch too. Root cause checked against the **live** policy ([[feedback-verify-current-standards]]): contact information is **mandatory** in the User-Agent and non-compliant clients *"fall to the lowest class of rate limits"*; ours carried a name and version and nothing reachable. Not caused by anything this repo changed (S82's 13→18 widened listings-per-article, not articles-fetched), not volume in absolute terms (the anonymous ceiling is 100 req/s; a capture burst is ~20 over five seconds), and **not mobile** — the phone was on wifi sharing the Mac's public IP, whose own curls succeeded. Fixed as **one shared `WEND_USER_AGENT`**, not five literals — five copies is how three of them ended up carrying a personal address that had been committed since `55061ce` and going out to Nominatim, Open-Meteo and Commons on every run ([[feedback-project-contact-address]]; still in history, not rewritten). **`ITINERARY_ATTEMPTS` 2→3, as a PORT not a tuning:** S81 cut it on *CPU-fallback* latency and the device check removed that premise; both harnesses this read compares against run **N=3** (`tune_opener_v5.py` produced the v9 baseline, `ab_feed_width.py` is the A/B arm B extends), so at N=2 part of any gap would have been N — the S82 verdict error one surface over ([[feedback-port-every-surface]]). **MEASUREMENT 2 — prompt size, answered:** mean **1,303 tokens, range 706–1,899** (S82's lone 1,401 sat near the top, not the middle); on the GPU tier prefill is **15.4 s of a 38.6 s attempt (40%)** against the emulator's 88% — **~9.6× faster prefill**, where S74 predicted ~18×, so the shortfall is recorded. **Prompt size is a real cost but not a design constraint; it was a CPU-fallback problem.** Do not quote a single prefill percentage — it moves inversely with generation length (14% to 66% across anchors), and a single first attempt (Wernigerode, 27 s) under-read the 38.6 s mean by a third. **MEASUREMENT 3 — the typed-fields A/B is REJECTED**, on the criterion the plan registered *in advance* (*"a wash that raises prefill is not a wash"*): arm B's fabrication gains are real but small (ungrounded numbers 5→3, propers 8→6) and the one sizeable delta is naming, the axis we are bound not to decide on, against **+23% prompt tokens and +45% attempt latency (38.6→55.9 s)**. Three things carried: the extra truncation is **confounded, not a quality regression** — 13 of 14 non-terminating candidates stopped at exactly `gen_tokens = 400`, the `OPENER_MAX_TOKENS` ceiling, which **matches the harness's** (checked — not a fourth port gap), so arm B is written *longer* (321 vs 294 mean gen tokens) rather than worse; **recitation did NOT happen** — the fed addresses are used as places Pip walked past (*"I walked past Gallows Hill Lane"*), the plan's own definition of *not* recitation; and **addresses introduce a street-name route to the town name** (`Fox Glacier Access Rd`, `Jl Raya, Amed`). ⇒ **arm C next: `hours` only** — address is 62% coverage and disproportionately token-expensive (a per-field estimate said ~101 tokens for address+hours; the measured delta was 297), so dropping it removes ~all the cost and all four street-name leaks while keeping the field that targets S82's open question (does a seasonal condition survive as a typed field when it demonstrably gets dropped from prose). **THE TOWN-NAME EXPOSURE, measured for the first time and BY DESIGN: 5/30 candidates wrote the anchor town outright and 2/10 games shipped it** — *"I jumped from the plane at Skydive Fox Glacier"*, *"The Hanoi Museum had a section on the lower floor"* — because both `detectLeak` and the harness's `leak_check` scrub handed names on purpose. I wrote this up as a silent hole in the rail; **it is the policy, not a hole**, and the user's correction is the frame to keep: *"we have to accept the risk of the answer leaking if it's just a part of the activity — the goal is to GUIDE the user to the answer, not to stump them. We can prevent them answering easily — just turn it into purple prose mush and strip all detail. We don't want that."* ([[feedback-answer-leak-definition]], updated with the measurement and a third drift-warning.) **Watch-list on 10 unseen anchors:** weekday bleed **0/10** (S82's Deventer defect did not reproduce) · recited weather figures **0/10** (the lean block held) · **contradicts** fed weather **1/30** (new counter — Zhuhai wrote "a heavy coat" against a fed 30 °C / feels-like 36 °C) · the S77 **weld is alive** (Abbots Langley rendered `The Compasses`, a fed *pub*, as "a plastic cup labeled 'The Compasses'") · **invented dialogue is alive** (Zhuhai — so S80's Madrid case was **not** merely junk-fed descriptions). Both the weld and the contradiction **survived the picker**, which sees only leak/termination/next_day. **BEST-OF-N IS BUYING LESS THAN IT LOOKS LIKE** (input to the rail audit, not actioned): attempt 0 was already clean **9/10**, N rescued an unusable first roll **1/10**, and the picker chose attempt 0 in only 4/10 — the other swaps were on the **noise-floor naming tiebreak**. A generate-one-then-retry-on-failure shape would average **~43 s against 116 s**, at the cost of the order-dependence S81 removed the early break to avoid. **Three instrument corrections made mid-read**, each of which would have produced a false finding: address recitation first over-counted (a listing whose `address` is the bare town "Washington" matched a fed trail *name*), then under-counted (exact-string matching missed partial use; token matching found 12, but in context they are natural place references — the honest answer was neither 0 nor 12), and picked-only was being compared against all-candidate. Two shell bugs also reported falsely — `grep` under `set -e`/`pipefail` (a legitimate zero-match, and `grep -q` SIGPIPE-ing its upstream), and `adb shell` merging device stderr into local stdout; **the teardown script reported the app removed while it was still installed**, so the device was verified clean independently afterwards. **Verified: 208 tests green** (was 202) · `-PwendOpencl` clean · run on real hardware on the GPU tier · **all 20 records + the anchor file pulled BEFORE teardown** ([`session-83/`](../test-results/session-83/)) · **device restored** — app, sideloaded GGUF and external app data all removed and independently confirmed absent, with the maintainer's four other `uk.co.zlurgg.*` apps untouched (they share the prefix, so teardown must name the exact package, never a glob). Plan: [`session-83`](../plans/archive/session-83-the-read.md); next: [`session-84-typed-fields-arm-c`](../plans/archive/session-84-typed-fields-arm-c.md).
- **Session 84a — arm C setup (no device, no runs)** — a short bench session that built and *verified*
  S84's instrument so the next session starts at the device rather than at the keyboard. **Arm C
  (`C_HOURS_ONLY`) is live end to end** — S83 rejected arm B, but that arm **confounded "typed
  structure" with "address"**: address carried +23% prompt tokens, +45% latency, 9/30 candidates into
  the 400-token ceiling and all four street-name routes to the town name, while the fabrication gains
  were small and the one sizeable delta was naming. C is B minus that field, the single variable S83
  could not isolate. Two shape fixes went in with it: the **arm→fields mapping moved INTO
  `renderListingFacts`** (S83 split it across two files — the function chose the fields, the caller
  chose whether to call it — which is how a third arm feeds something nobody intended), and
  `runBatch`'s label became an **exhaustive `when`** (the `if/else` defaulting to "arm A: baseline"
  would have mislabelled arm C's entire batch, and that label is what the operator reads on screen).
  **The plan's claim that `read_s83.py` "needs a new enum value and nothing else" was CHECKED and is
  half wrong — the arm split generalises, three other things do not**, two of them silently: the
  decision paragraph was hard-gated to `len(sums) == 2 and "B_TYPED_FIELDS" in sums`, so an A-vs-C
  run printed **no token delta and no criterion at all**; hours recitation was unmeasurable because
  the haystack keyed on `address`, so arm C would have scored zero **by construction**; and two arm-A
  draws — which is *exactly* what a noise-floor measurement is — **merge into one bucket** and report
  the mean of two draws where the point was the variance between them, with output that looks
  perfectly normal (now warned loudly + `--by-dir`). **The self-test against S83's own records found
  TWO MORE instrument bugs**, same class as the three S83 caught mid-read: **latency was read off the
  PICKED attempt** — the pick key ranks on `-words` and generation time scales with tokens generated,
  so it was selected *on a correlate of the thing being measured* (that way arm B reads **+33%**; over
  all candidates **+45%**, the figure S83 computed by hand — the instrument now reproduces 38.6 →
  55.9 s exactly) — and **the recitation haystack came off the recorded MENU, not the built message**,
  so arm A, which feeds no hours at all, scored `0/10` and read as clean where nothing had been
  measured (now parsed from `user_message`, printing **`n/a`** when the arm fed nothing). **One free
  retro-finding: re-read with the new counter, S83's arm B did not recite the fed hours either —
  0/9.** Recitation was already known not to have happened for addresses; now it is measured for
  hours. That is arm C's prior, measured rather than assumed. Also added the **weather rail** to the
  rail-audit candidate list — `LiveFacts.kt:116`'s *"Let the weather be something you felt at one
  stop, not recited"* has never been subtracted, though S77 attributed the recitation fix to the
  **data** shape; S83's 0/10 recited figures is consistent with either explanation, so it is not
  evidence the rail works. Kept explicitly separate from **contradicts-fed-weather** (1/30), which is
  adherence against correct typed data and which no typed field fixes. **Verified: 212 tests green**
  (was 208) · `-PwendOpencl` APK builds · reader self-tested against `session-83/` and reproducing
  every S83 figure. **No device, no runs, nothing tuned.** Plan:
  [`session-84-typed-fields-arm-c`](../plans/archive/session-84-typed-fields-arm-c.md).
- [Session 84 — the noise floor of our own pipeline, arm C rejected, and the guesser pilot](sessions/session-84-noise-floor-and-arm-c.md) — ran on the OnePlus CPH2581 GPU tier (`ggml devices: GPUOpenCL (GPU);CPU (CPU)`, loaded on GPU in-build, in the main process): one fresh capture, then **arm A @ 400** and **arm C @ 400** place-matched. **HEADLINE 1 — the between-draw noise floor, measured on this pipeline for the first time, is larger than any arm effect S83 measured.** One unchanged scaffold, one unchanged arm, ten different anchors: `ends_clean 26/30 → 19/30 · leaks 1/30 → 7/30 · cap-hits 4/30 → 11/30 · ungrounded propers 8 → 14`. **The cost axes did not move** — prompt tokens 1,303 → 1,276 (−2%), prefill 42% → 40%. So the axes S83 *decided* on are the reproducible ones and the axes it *described* on are not: **its quality comparison against the S79 harness was unpaired and therefore carried no discriminating power**, while the arm-B rejection stands, better founded than when it was made. It is **composition, not chance** — four of the ten are district slices (Munich/East, Canberra/Gungahlin, Paris/10th, SF/Civic Center) where the parent city sits inside the venue names, and six of the seven leaks come from those four. One S83 sentence takes a direct hit: arm B "was written longer, 321 vs 294 mean gen tokens" — our arm A writes **320 with 11/30 cap-hits and no typed fields at all**. **HEADLINE 2 — arm C is REJECTED and the pre-registered negative lands.** Place-matched, all-candidate: `ends_clean +1 · leaks +3 · ungrounded numbers −3 · ungrounded propers +5 · recited hours 0/9`, at **+81 prompt tokens (+6%) and −1% latency**. The plan's cost prediction held exactly — **`address` carried arm B's +23%/+45%**, and dropping it leaves a change that costs almost nothing and does nothing. Aigüestortes fed **zero** listings with hours, making it a built-in null control. ⇒ **typed-field feeding is done as a lever for the opener**; both arms rejected for different reasons, B on cost and C on effect, which closes the question rather than parking it. **SEED VARIANCE, measured for the first time and courtesy of a flat battery:** the interrupted first arm-C run left seven anchors that the restart re-ran at fresh seeds — same arm, same places, seeds the only variable — giving **±1–2 counts per 21 candidates ⇒ ~±2–3 at n=30**. That is the error term **pairing does not remove**, so it is the one that applies to A-vs-C; against it every arm-C delta is noise **except ungrounded propers +5**, which is above the band and points the wrong way. **Do not reuse the between-draw floor as the error bar for a paired A/B** — it is 2–3× larger. **WHICH FED ITEMS GET NAMED (474 item×candidate pairs):** overall **19%**, Wikidata-tagged **27.5%** vs 15.8% without, `SEE` **25%** vs `EAT` **3%**, menu lines 1–3 **~31%** vs lines 7+ **15%**, short names 21% vs 16% at 4+ words — every direction replicated on S83's 60 candidates. **That 19% is compliance, not refusal:** the prompt asks for *"three stops"* against a mean menu of **15.8 items**. The gap is that **nothing tells it which three are clues**. The obvious ranking signal does not cover the corpus — `wikidata` is present on **0–79%** of listings depending on the place and **zero for six of S83's ten anchors** — so ranking on the field we already hold would silently no-op where it is most needed; the signal has to be *fetched*. **THE GUESSER-EVAL PILOT** (run in-session as fresh-context subagents, all reporting `TOOLS_USED: none`; three anchors × two tiers, ~39k tokens each): **Yangon 3/3 both tiers** · **Newcastle expert 3/3, casual → UK/Cumbria/Whitehaven (wrong hemisphere)** · **Paris expert → Versailles, casual → Venice**. It reproduced the human ranking and sharpened it twice: Newcastle's pins *are* in the shipped opener and are simply unresolvable at median knowledge (maximum tier spread — exactly what S18 built the metric for), and **a paraphrased pin becomes a FALSE pin** — the unnamed *Palais des Glaces* rendered as "the grand hall of the palace… the mirrors" sent an expert to the **Hall of Mirrors at Versailles**, the unnamed Canal St-Martin sent a casual player to **Venice**, both from correctly-fed data. **The fabrication counters score every one of those sentences clean.** ⇒ user's call at close: **"we are stripping useful clues down to vague mush… we can just have the Louvre"** — which is **enforcement of the S83 policy, not a change to it** ([[feedback-answer-leak-definition]]) — and the two issues are **selection** (leak is a hard gate at the top of the pick key, naming is the last tiebreak scored as a flat count, and a parent city inside a venue name is wrongly scored a leak on district anchors) and **realisation** (19% named; open whether the ceiling is instruction or a 1-bit cost of copying exact multi-word strings). **The leak rail did NOT cause the Paris failure** — that prompt bans only country, town and language, and in the same message says *"Name the real places you went."* **Instrument notes:** this phone's OEM log flow-control (`OPLUS_LOG_LOAD: LOGS OVER PROC QUOTA`) silently throttles the app's logcat, so mid-batch it looks like a stopped app — poll the records directory instead; and the app's auto-started first game failed because five random pulls hit the fetcher's own **15 s timeout** while the **16.5 s model load** held the process, then fell through to a **curated anchor** — the same silent corruption of the fresh-draw rule S83 hit from a different cause, checked and cleared (pool built fine; a burst carrying `WEND_USER_AGENT` returned 200s at 0.2–0.4 s). **Session cost, on a Claude Max login: not billed** — the readout's ~$31 is an API-equivalent estimate, ~89% of it context re-reads, with the six-agent pilot ~5% and the on-device runs free ([[feedback-session-cost-ceiling]]). **NOT DONE: the `@600` ceiling run and the `alt=` script-rendering gate.** Records (gitignored, local only): `docs/test-results/session-84/`. Plan: [`session-84-typed-fields-arm-c`](../plans/archive/session-84-typed-fields-arm-c.md); next: [`session-85-resolvable-and-readable`](../plans/archive/session-85-resolvable-and-readable.md).
- [Session 85 — the pin is not in the menu](sessions/session-85-the-pin-is-not-in-the-menu.md) — **host-side only, no device, no model runs**: everything measured on the 90 already-pulled candidates (S83 + S84, 20 anchors) plus two live Wikidata passes, with three new off-repo instruments (`repick.py`, `wikidata_coverage.py`, `wikidata_near.py`). **HEADLINE — the resolvable pin exists for every anchor we have tested and is never in the menu we feed.** §1 answered and it is the number that re-shapes the plan: **22% of fed listings resolve to a Wikidata item** (85/388 — on-listing 16%, search adds 5pp), and **the radius is not the limit** (22% at 2 km, 22% at 25 km; **200 of 227** unresolved listings have no coordinate-bearing hit at *any* distance — they are simply not in Wikidata). What does resolve is obscure: **median 3 sitelinks**, p90 14, only **9%** in a 5–60 band, **8 of 20 anchors with nothing in band at all**, and **four anchors at 0%** (Abbots Langley 0/14, Amed 0/26, Mount Rinjani 0/23) — the thin places, exactly where the guarantee was most needed. What the coordinate filter saved us from is its own finding: Abbots Langley's `Spar` resolves by name-and-fame to the Dutch retail multinational at **37 sitelinks**, which would have been that menu's guaranteed "most resolvable pin". ⇒ **"guarantee a pin from the menu" cannot be built.** But the **inverted** question — is anything resolvable *near* the anchor — returns hits for **20/20**, at least two at ≥10 sitelinks each: **Shwedagon Pagoda sits 200 m from the Yangon anchor at 54 sitelinks and was never on the menu** (which held `Ferris Wheel`, `7 Joint Bar`, barbecue stalls), **Warner Bros. Studios Leavesden 1.4 km from Abbots Langley** (menu: Tesco Express, Budgens, Spar, Domino's), Lake Segara Anak beside Mount Rinjani's twelve trek-organiser listings. ⇒ **the pin becomes a FETCH, not a re-ranking** — a `get(category, anchor)` call in the S78 data-layer shape. **Rank on retrieved fame, filter on distance** (user's call): sitelinks map onto S84's guesser tiers directly (Shwedagon 54 casual-resolvable vs the Bahadur Shah Zafar grave's **2**, expert-only — and the grave resolves through the *person*, which is why fame-of-the-listing was never going to find it), while distance as a sort key returns the November 2015 Paris attacks, the Paris Agreement and the **Osborne 1 computer** tagged where it was designed. Two constraints the data imposed: **exclude the anchor's own admin chain** (in **13 of 20** anchors the most-linked thing within 15 km *is* the answer) and **type-filter by INCLUSION** — exclusion by superclass is *measured* to fail, dropping **Shwedagon via `work`** (Buddhist temple inherits from it) while battles and air crashes survive because Wikidata's event root is `occurrence` (Q1190554), not `event` (Q1656682). **SECOND HEADLINE — every leak flag we have ever counted is a term we handed over: 22/22, ZERO reached from recall in 90 candidates** (10 in a handed listing name, 7 in a fed description only, 4 in both, 2 from the prompt's own rail — `French` on Paris, supplied by the very line that forbids it). `detectLeak` strips handed names *positionally*, so `the MVG Museum in Munich` flags because the model re-used a fed word in a new sentence; `clean` sits at the **top** of the pick key, so we have been hard-gating candidates on exposure we caused, and S84's `leaks 1/30 → 7/30` swing is fed-exposure tracking anchor composition. **But splitting the gate on provenance moves the pick in only 1 of 40 anchor-runs** (pass rate 6/10 → 7/10 on S84 arm A, unchanged on S83) — the better openers S84 identified lose on naming count or termination, not on the leak rail, so **selection rests entirely on the naming term**, which is why the fame signal had to be measured first. **REALISATION, sharpened:** when the model names anything it writes the **full proper name 83%** of the time (269/324 mentions), so "full placenames" is not a shortening problem — it *avoids* long ones, monotonically above three words (1–3 words 16–21%, 6 words 9%, **7+ words 0/8**); a `wikidata`-carrying listing is named **23.4% vs 14.7%** (1,986 pairs, replicating S84's direction on 4× the sample); `alt` present → named *less* (13.7% vs 17.2%), though `alt` coverage is better than the plan assumed at **173/662 listings (26%), 96 non-Latin**. **The rail question the user raised**, answered as far as records can: the second rail (`Signs here are in German… never name the language`) is in direct contradiction with the plan's §5, which wants native script *because* recognising it puts a casual player in the right country; its visible cost is Grand-Bassam's *"the old French governor's palace"* — architecture, from the fed description — failing the `clean` gate. Whether it also **suppresses** material cannot be read off records and needs a rail-off arm. **Instrument discipline:** `repick.py` ports `namedInOpener` and **verifies the port against the app's own recorded count on every candidate before reporting anything** (reproduced all 90), and deliberately does *not* re-implement the leak detector — it partitions the app's own output. Also fixed: the host harness was still sending the pre-S83 non-compliant User-Agent that put S83's anchor picker in Wikimedia's lowest rate-limit class. **NOT DONE: the `@600` run, the `alt=` gate, the naming A/B, the rail-off arm.** Plan: [`session-85-resolvable-and-readable`](../plans/archive/session-85-resolvable-and-readable.md); next: [`session-86-rails`](../plans/archive/session-86-rails.md), then [`session-87-near-pin-fetch`](../plans/archive/session-87-near-pin-fetch.md).
- [Session 86 — the rails come out, and the control was never held](sessions/session-86-the-rails-and-the-unheld-control.md) — planned as one narrow arm (scope the town ban, permit the listing name, read it against S84); **widened mid-session by the user** — *"strip out all the tuning that was for E2B; it's not relevant to Bonsai and is actively hindering us… simple is better, let the model do the work"* — into a **de-E2B subtraction arm**, then produced a finding neither version was looking for. **HEADLINE — every "place-matched A/B" this arc has run was place-matched but NOT menu-matched.** `WikivoyageFetcher.kt:92` drew a fresh `Random.nextInt()` per fetch and re-balanced the listing menu with it, so replaying an anchor re-drew *which listings it fed*: **0 of 9** anchors matched across S86's v9/v11 arms and **0 of 10** across S83/S84's arm A vs arm C. Quirindi's two arms shared an anchor and almost no stops (`Royal Theatre` / `Burning Mountain Nature Reserve` vs `Quirindi RSL Golf Club` / `Quirindi Swimming Centre`). This lands directly on **naming**, the axis those A/Bs were read on and the one thing already known to track *the listings drawn* rather than the prompt — so the pairing removed *place* variance and left *listing* variance untouched while the read assumed both were controlled. It reaches backwards: neither earlier rejection flips (arm B went on prompt-token cost, menu-independent; arm C on a null, and menu noise pushes toward nulls) but *"we checked and it did nothing"* was weaker than it read. **The seed was vestigial** — it existed to vary what the *distiller* saw, and S80 deleted the distiller ("the menu IS the balanced listings. No model round"); **fixed** to `seed = title.hashCode()`. **THREE E2B RAILS SUBTRACTED, each measured inert-or-harmful on the 60 S84 candidates BEFORE removal and confirmed after on a fresh held-out draw:** (1) `never write "the next day"` — 0/60 before plus 0 on four paraphrases, **0/30 after**; (2) `never judge it ("lovely","amazing","the best")` — 0/60 before, and 0 for **eleven unbanned synonyms** with controls firing normally (`the` 60/60, `quiet` 37), **worse than inert** since the arm *with* the ban emitted `great` twice and the arm without emitted nothing; (3) `Signs here are in X. You may show the real words on signs` — **the harmful one**: we feed **no sign text at all**, so the invitation could only be met by invention, and the S84 records carry 21 sign sentences with **8 of 9 quoted inscriptions fabricated** — invented slogans (`Golf & Green`, `Cold Brew, 100% Real`), an invented street address on a signboard (`Waldstraße 12 – Einkaufsraum für alle`), and an invented street corner naming streets from **the wrong district of the right city** (Rue des Abbesses, Montmartre, on a Paris/10th anchor) — i.e. a **false pin**, the same failure class S84's guesser-eval found paraphrase producing. **RESULT, v9 vs v11 on ten fresh anchors:** `ends_clean 13/27 (48%) → 23/30 (77%)` · `clean 12/27 → 16/30` · **latency 55.5 s → 40.7 s (−27%)** · prompt 1,293 → 1,226 tok · sign sentences **17 → 7** · **ungrounded quoted inscriptions 10 → 3 (−70%)** · judgement words `great`×2 → none. **Nothing measured worse anywhere**, and termination is the axis v9's own adoption rested on. **The transferable prompt lesson:** the judgement ban began as a *stance* ban on E2B (*"never a verdict **on it**"*, examples framed as utterances — *"it was lovely"*, *"a good meal"*); **S70's compression to three bare quoted words turned it into a VOCABULARY ban**, so a fed description reading *"One of the best new bakeries"* contained a forbidden *string* and the whole line looked unusable — a rewording silently converting a prompt rule into a data filter. **NOT ESTABLISHED — naming is VOID** (town-trapped 19% → 15%, `no-desc` control 17% → 16%, clean flat, 5 of 9 anchors down): against a 6pp target and unquantified menu-draw variance this distinguishes nothing, so **the scoping half of v11 is unmeasured** — kept because it costs nothing observable, not validated — as are the two changes that rode along (dropping the task's `Open on something other than the place name`, and the user message's duplicate town ban). **SECOND HARNESS DEFECT, found and fixed:** a cancellation race ate an anchor outright. `record` is one shared field; a cancelled `startNewGame` caught `CancellationException` in its generic `catch (t: Throwable)` and called `finalizeRecord`, which wrote **the replacing run's** builder as `ABANDONED_PRE_OPENER` with zero attempts and nulled the field, after which the batch's own finalize found null and **silently wrote nothing** — the batch reported 9/10 with no error and Kathmandu's generated opener was lost. `runBatch` had always guarded this; `startNewGame` had not. **First diagnosis (a session-id collision) was wrong** — the two games started 25 s apart — and the stub's `started_iso` is what distinguishes the hypotheses. **HUMAN READ:** Quirindi v9 (named 1/18) invented two shop signs, a lavender flavour and a 5,500-year number and gave a guesser nothing; v11 on the same anchor (named 4/18) wrote Chaffey Dam, the Quirindi RSL Golf Club, Who'd A Thought It Lookout and the Peel River valley — real findable pins, same voice, same texture: **the atmosphere did not die when the fabrication did**. Counterweight: **Sheki v11, the richest and best-named opener of the batch, ran off the end** at *"I saw the Silk Factory at"* — `ends_clean` is partly measuring budget exhaustion, so the openers that name most are likeliest to be guillotined at 400 tokens, a concrete argument for the deferred `@600` run. **METHOD CHANGE (user, S86-close): stop re-running a fixed anchor set — draw fresh anchors and judge each run INDEPENDENTLY**, *"so as not to get fixated on the shape of one set of data"*; the consequence to hold is that the surviving error bar is the between-draw floor (~20pp on naming at n=10), so **naming is not readable at this n** and the axes that survive are termination, fabrication, leaks and the human read. **Instrument discipline:** `pair_s86.py` caught two of its own errors before they reached a conclusion — a judgement word list wider than the prompt's actual ban produced a striking `0/21` that was pure artefact, and conflating markdown italics with quotation over-counted v11's residual fabrication threefold. **Verified: 212 tests green** · `-PwendOpencl` APK builds · both fixes land. **NOT DONE: the `@600` run, the `alt=` script gate (still unrun — now the natural successor to the signs strip, since the honest version feeds REAL `alt` text), the naming A/B.** Records: `docs/test-results/session-86/`. Plan: [`session-86-rails`](../plans/archive/session-86-rails.md); next: [`session-87-near-pin-fetch`](../plans/archive/session-87-near-pin-fetch.md).
- [Session 87 — the ranker was the unknown, not the filter](sessions/session-87-the-ranker-was-the-unknown.md) — **host-side only: no device, no model runs, no Kotlin**; everything measured against Wikidata's geo index and the Wikimedia pageviews API on the 20 cached anchors (S83 + S84 arm A) plus a **fresh draw of 10** (9 unseen), with three new off-repo instruments (`wikidata_rank.py`, `rank_roots.py`, `near_pin.py`). **HEADLINE — the plan named "one real unknown" (the type filter, to be settled by INCLUSION at a high ontology node) and it was the wrong one. Four assumptions went in; three came out overturned, and the filter was not among the important ones.** **THE RANKER REVERSED:** S85 assumed sitelink count as the fame measure and it is **backwards**, because bots mass-created commune and township articles across dozens of wikis — around **Saintes**, eight commune stubs sit at the top of the pool at **35–39 sitelinks each pulling 20–37 views/month**, while the **Arch of Germanicus** (a first-century Roman arch, the one thing a visitor photographs) sits at **14 sitelinks and 190 views**, and Saintes Cathedral at 13/154; the `fr` column rules out an Anglophone artefact (landmarks 508/431 vs communes 85–291) and the pattern recurs at Clarence NY. So sitelinks picks *Chermignac* where pageviews picks a Roman triumphal arch, and October Mountain's real pin — **Alice's Restaurant** (7 sl, 9,727 pv) — ranks below Tanglewood (17 sl, 2,874 pv) on the old key. ⇒ **rank on PAGEVIEWS**, sitelinks demoted to a *retrieval arm* (the only fame proxy expressible in SPARQL, since pageviews live in a different Wikimedia service). **THE TITLE TRAP, which nearly reversed the finding:** a first probe scored `Warner Bros. Studios, Leavesden` at **165 views/month**, last of nineteen, and that number was written up as the decisive case *against* pageviews — it is the Wikidata **label**, with a comma; the article is `Warner Bros. Studios Leavesden`, no comma, at **5,555**. A label/title mismatch **does not error, it silently returns some other article's traffic**, so every lookup must resolve through the item's **enwiki sitelink title**. Redirect-summing was tested as the fix and **rejected** (1.0–1.1× lift, ~30 extra calls each — search engines resolve to the canonical title before the view is logged). **THE POOL MUST BE A UNION** — both single sorts measured, both failing oppositely: `DESC(?sl) LIMIT 60` (S85's) **bound on 19 of 20 anchors** and cut the Studio Tour (`Q27924395`, 12 sl, 3,768 pv, coordinates present), i.e. it truncated on the metric under test; `?dist` collapsed the disc for dense anchors — **Paris/10th reached 0.5 km of the intended 15**, SF 0.7, Hanoi 1.4, Munich 1.8 — making Abbots Langley's top pin the **M10 motorway** because St Albans, Watford and Leavesden all fell outside 4.6 km. ⇒ nearest-N ∪ most-linked-M (+94 candidates at Abbots Langley, +99 at Paris/Munich, every anchor reaching 14.2–15.0 km). **The `sl>=5` floor is GONE**, on the evidence of what sat beneath it: **Hanoi Train Street** (4 sl, **5,356 pv**), Mitchell Brothers O'Farrell Theatre (3, 3,011), Orpheum (3, 1,072), Glide Memorial Church (3, 996), **Karaweik** — Yangon's royal barge — (3, 592). **THE FILTER IS CHOSEN ON OUTPUT, after both list shapes failed.** Six variants scored against 35 hand-written *must-live* / 39 *must-die* sentinels: inclusion at place roots (**variant D**) scored 32/34 · 39/39 and beat the blanket hybrid, which recovered two live sentinels but admitted nine non-places (Max Planck Society, Osborne 1, Mrs. Doubtfire, **French the language**, three empires) that no downstream band removes. Two roots earned honestly: **`body of water` (Q15324)**, since a river is `watercourse → body of water` and never passes through `landform` (variant A dropped the Komoé and the Hunter), and **`occurrence` (Q1190554), never `event` (Q1656682)** — that wrong root is exactly why battles, air crashes and terror attacks survived S85's filter while Shwedagon was dropped via `work`. **The targeted root search then OVER-FIT and the failure is the lesson:** it selected **`artificial physical object`** (roughly *any human-made thing*), which passed "admits zero" only because the 39-item die list held no manufactured objects and which made the **Bakerloo line** — a tube line 13.8 km away that does not serve Abbots Langley — that anchor's top pin; and **`megacity`**, selected because a sentinel QID was mine and wrong (**`Q1861` is Bangkok**, not Bogyoke Aung San Stadium). ⇒ **a search scored against a list its author wrote can only confirm that author's priors** ([[feedback-watch-creeping-curation]], written this session). **The user's reframe** — *"we are trying to be too exact — a user is very unlikely to get Abbots Langley… they can get UK and London though; the model most likely won't use the clues how you expect as it has different training data to your own"* — identified that the filter was enforcing **geometric truth** where the game is scored on **regional evocativeness**, and that judged at the player's resolution *Mrs. Doubtfire* is a fine nudge toward San Francisco. That argued for a minimal exclusion-only filter, which was adopted, **written up and committed — and then actually run, which reversed it again**: it returns **`French` for Paris/10th** and **`Pinterest`** for San Francisco where D returns **Notre-Dame** and the **Golden Gate Bridge** (13/20 anchors identical; of the 7 differing, D wins 4 decisively, losing only Alice's Restaurant). ⇒ **variant D, not tuned further.** **THE BAND IS REJECTED** — top-pin traffic across 29 anchors runs min 21 · p25 2,166 · median 3,464 · p75 5,999 · max 58,752, and neither cut earns its keep: a **floor** deletes a thin anchor's only pin rather than upgrading it (Arch of Germanicus 190, Komoé 140, Twofold Bay 335), and a **ceiling** does not make famous places harder, since Paris's top six are Notre-Dame 58,752 · Arc de Triomphe 51,215 · Louvre 48,515 · Panthéon 26,410 · Champs-Élysées 23,316 · Père Lachaise 22,596 and SF is identical (Golden Gate → Alcatraz → Candlestick) — **famous cities will be easy, which is what the ladder already decided when it chose engagement over beating the player**. The ranking's real use is the **clue-reserve vs opener split** (user): routing, not discarding. **NAME-LEAK EXCLUSION ADOPTED instead** — the fresh draw showed **3 of 10 top pins were airports**, which carry the name of the city they serve (**Tunis–Carthage International Airport** beat Carthage itself), and across both draws **8 of 29 top pins contain their own anchor's name**, ~6 genuinely; the rule strips generic type-nouns from the anchor label then rejects candidates containing a remaining distinctive token (**the strip is required** or "Fox Glacier" rejects "Franz Josef Glacier" over the shared word *Glacier*). It is the admin-chain rule by a second route and it **selects among retrieved candidates** rather than redacting fetched text — the distinction from the S58 strip [[feedback-ai-driven-choices]] reverted. **Its cost is recorded honestly because it is larger than "free":** every anchor keeps a pin but four keep a worse one (**Erice** loses Monte Erice for a local stadium 326→189; **Newcastle** loses its Sports Centre for a hospital 2,166→898; **Rinjani**→Lake Segara Anak; **Iya Valley**→Chiiori), and **Paris's eligible pool collapses 130 → 15** since a city's name appears in many nearby labels — fine for the opener's one pin, possibly not for the clue ladder, which needs several. **THE FRESH DRAW GENERALISES** (Bagan, Tunis, Mungo NP, Stevenage, Markham, Baltimore/South, Beowa NP, Ștefănești, Pittsfield, Zhuhai): **Ananda Temple at 0.5 km** for Bagan, **Lake Mungo**, **Francis Scott Key Bridge**, Tanglewood, Pitești prison — no collapse on unseen places. Weak and left weak: Yeongdong → Hwanggan Station (18 pv), Miyoshi → Chiiori (160 pv), Newcastle → a hospital — **thin anchors have thin pins and no filter fixes that**. **METHOD NOTE — the pattern was proposing before measuring, and two of the three reversals came from the user's pushback rather than my own checking:** pageviews was the user's suggestion, and *"I don't think we actually did a run to check the final form we decided on"* caught a filter agreed, written up and committed on the strength of a **different configuration's output** — the same control failure as [[feedback-verify-the-control-is-held]], one session after it was named. The corrective is cheap and was used repeatedly once adopted: the pool JSON is cached, so testing a variant costs **no API calls at all** — **run the configuration you are about to adopt, on the output you are about to ship.** **THE SETTLED PIPELINE:** union pool → variant D → admin/settlement exclusion → name-leak exclusion → rank by pageviews via the enwiki sitelink title; no floor, no band; reference impl `near_pin.py` (off-repo), which the Kotlin mirrors. **NOT DONE: the Kotlin, the device read (the pin has never been fed to Bonsai, so "does the model use it" is entirely unmeasured — that was the plan's second half), the extent problem** (Macau International Airport for Zhuhai at 13.1 km across a border, London Luton for Stevenage — a point coordinate cannot say whether Pip could plausibly have been there, ⇒ the **model-ranker A/B**, moved this session from optional to the natural next step), **the `alt=` script gate and the `@600` ceiling run**. Records (gitignored, local only): `docs/test-results/session-87/`. Plan: [`session-87-near-pin-fetch`](../plans/archive/session-87-near-pin-fetch.md) — §1 settled, §2 next.
- [Session 88 — the channel works, and the pipeline that proved it is not the one we built](sessions/session-88-the-channel-works.md) — planned as a port of S87's settled near-pin pipeline; the port landed and was verified, then the user's question reframed the arc. **HEADLINE — THE MODEL USES THE PIN, and this is the question two sessions had not asked.** Place- *and* menu-matched by construction (one fresh draw of 8 anchors, one menu per anchor seeded `java_hash(title)` like the app, arms differing only in which pin lines are prepended — [[feedback-verify-the-control-is-held]]): a fed landmark is named in **5/7** openers under the S87 pipeline and **6/8** under per-category, against a **19%** baseline for an ordinary fed listing (23.4% carrying a Wikidata id) — **~3× lift, far outside the ~20pp naming noise floor** — and it does not merely get mentioned but repeatedly *opens* the piece (*"I walked to the Great Mosque of Central Java…"*, *"I walked across the Golden Gate Bridge at dawn…"*, *"I walked down Lombard Street…"*, *"I walked up Bergisel…"*), with several used at once (3 of 6 at Spokane, 4 of 5 at Semarang). **THE PORT: 17/20 agreement, every agreeing row matching on sitelinks and distance to the decimal**, the three misses being two sub-10-views/day noise pairs and Paris's intermittent fetch failure — and it surfaced **five failures that produce plausible wrong output with no error**: (1) **`prop=pageviews` paginates on a cold cache** — the 50-title limit is what you may *ask* for, cold about 16 return data and the rest arrive as ordinary page objects with an empty map and no error, so it is a **first-play-only** failure invisible on every re-run; without the continuation loop agreement was **9/20** with 108 of Amed's candidates tied on zero including Mount Agung at a true ~5,000/mo, with it **18/20**; (2) **the reference's retry was not ported**, and returning `[]` on failure makes a dead query indistinguishable from a genuine negative — Yangon lost Shwedagon Pagoda (0.2 km, 54 sl) to one failed classification batch and Zhuhai returned no pin to a dead pool query, both looking exactly like the filter working, now retried and then **thrown**; (3) **`DESC(?sl)` truncates mid-tie and SPARQL does not define tie order** — Newcastle's 705-item disc has the `?dist` arm reaching 2.0 km of 15 and the sitelink arm cutting at exactly 3, John Hunter Hospital's count, so it moved in and out of the pool with no code change, fixed with `?item` as a stability key while the boundary itself is deliberately left alone ([[feedback-watch-creeping-curation]]); (4) a **45 s client timeout** killing queries WDQS would have answered at 58 s, raised to 65 against the service's own 60 s cap; (5) **unlabelled items surface as a bare QID** — a fresh draw returned **`Q125335943`** as Mangshi's top pin, which scores zero views and has no extract so nothing downstream catches it. **The 60-day window is answered:** over all 531 cached candidates `pvipdays=60` reproduces the 12-month ranking **18/20** (45d/21d also 18, 14d→17, 7d→16), median beating sum, so it is carried rather than merely caveated. **THREE ARCHITECTURES PROPOSED AND KILLED BY THEIR FIRST MEASUREMENT.** The kickoff's **fold** (type filter into the pool SPARQL, to reach ~5 calls/game) 504s on Paris and Munich and runs 2–5× slower elsewhere — measured *interleaved*, after a first pass ran the arms minutes apart and WDQS load moved underneath it (the same Abbots Langley query at 0.5 s and 9.9 s). The **geosearch pivot** (user) — Wikipedia's own geosearch answers Paris in **0.8 s** where WDQS takes 58 s and fails half the time, and returns article titles directly — prototyped over the same 20 anchors before any Kotlin scored **8/20 at ~21 calls per anchor**, on two structural causes: `gsradius` caps at **10 km** against a pipeline measured at 15 (Mount Agung 14.7, Franz Josef 14.6, Parliament House 13.9, Tanglewood 11.6, Allianz Arena 10.7 all unreachable) and the 500-cap has **no fame ordering**, so Paris's 500 nearest reach 2.2 km and Arc de Triomphe at 4.8 becomes *Palais Garnier*, SF's reach 1.8 km and Golden Gate becomes the *Transamerica Pyramid* — **S87's `?dist`-only failure reproduced at a larger limit, so the sitelink arm is load-bearing and this corroborates S87 rather than contradicting it.** The **density-adaptive radius** (user) kept 19/20 pins but **lost San Francisco the Golden Gate Bridge** (radius 4.3 km, bridge at 6.8) and Paris took **55 s at 5.5 km** having taken ~35 s at 15 — radius is not the cost driver. **THE DENSE-CITY PROBLEM IS REAL AND UNSOLVED:** fourteen major city centres timed cold, **13 of 14 hit the 500-article cap inside 10 km** and the densest cores run **33–49 s against a 60 s ceiling** (London 33/32, New York 49/7, Rome 38/11, Paris 35/34, a 429 at Berlin, a 502 at Istanbul); Paris's own diagnosis is HTTP 500 with a SPARQL-timeout body at 60.6 s then 58.4 s and 100 rows on retry — **not rate-limiting, the query genuinely completes at 58–59 s against a 60 s cap**. A WDQS result cache underlies most of the session's timing variance (an identical repeat returns in 0.1 s), which is itself the argument for a stable query text. **THE REFRAME (user): *"I'm worried the last few sessions have created a hole we are now trying to dig out of"* — correct.** Two sessions had gone into ranking *which* landmark to fetch with nobody checking whether a fed landmark gets used at all; and the first read of this session fed the pin as a **bare name**, the one variant whose negative would be uninterpretable, on a precaution inherited from S87 (*"its description is optional and is the part that can carry the town"*) that was never a finding. The user's own expected design — rank the Wikivoyage listings we already hold by recognisability, keep the descriptions — remains unbuildable for the reason S85 measured (**22% resolve, Abbots Langley 0 of 14**, median fame 3 sitelinks, and `Spar` resolving to the Dutch retail multinational at 37): **ordering a list of shops does not produce a landmark.** **PER-CATEGORY SEARCH (user) WINS** — one narrow query per category instead of one pool ranked globally, measured on **five fresh anchors** because the session had been re-probing the same five places: the unfiltered pool returns **an airline** (Avion Express, Vilnius), two historical states, a standards body (W3C, Boston) and — at Dalton MA and Birmingham AL — **nothing but administrative units in its top four**, while per-category returns visitable places on all five (National Museum of Lithuania, Old North Church, Arrowhead, Cathedral of Saint Paul). It is **structurally simpler**, since the category *is* the filter and subsumes both the variant-D allow-list and the admin exclusion — a county cannot win the "museum" slot — and it answers the curation objection by replacing one hand-tuned allow-list scored on its own outputs with eight independent searches each rooted at a single ontology node. **The type-first speed hypothesis failed** (Blazegraph did not start from the type index; summed, eight categories cost 2–5× one global query) **but they are independent, so the honest cost is the slowest single query run concurrently** — 4.7–13.8 s on four of five, with Boston *improving* on the global query (33 s → ~14 s). Head to head against the ported pipeline: naming cannot separate them (5/7 vs 6/8, inside the floor) but everything else can — median fetch **12.2 s vs 14.4 s**, worst case **20.4 s vs 82 s then failed**, **0 vs 1** anchors with no pin, Semarang's **Great Mosque of Central Java vs its airport**, San Diego's **Cabrillo National Monument vs Snapdragon Stadium**. **⇒ pivot to CAT**, whose own weakness is coverage (**Neuland returned zero pins**, Mungo one). **THE NEW COST — feeding descriptions imports town-name leaks: 5 of 15 arm-runs wrote the town name into the opener**, in 4 of them because the fed pin's description carried it (Gonzaga University's intro reads *"in Spokane, Washington"* and the opener said Spokane), with v11's *"if its description names the town… leave that part out"* ignored about a third of the time ⇒ fix on the **data** side by stripping the known town before feeding, which is redacting a *known answer* from *our own input* as `deLeakAttribution` already does for the postcard credit, not the S58 text-redaction pass. **METHOD:** the session broke the fresh-anchor rule before catching itself, and one of my own conclusions (that the `?item` tiebreak cost Paris its query budget) was **n=1 and wrong** — re-run interleaved at n=3 it is 2/3 for both arms. **Verified: 225 tests green · `assembleDebug` builds.** **NOT DONE: the CAT fetch is not built in Kotlin** (`NearPin.kt` still carries the NEAR pipeline), the app has not been run with pins, **nobody has played a game with a pin in it**, the extent problem is untouched (Wembley Stadium for the City of London at 13.7 km; **Aachen Cathedral for Vaals at 4.8 km across a national border**, pointing a guesser at Germany when the answer is the Netherlands), and the `alt=` gate and `@600` run remain queued. Records (gitignored, local only): `docs/test-results/session-88/`. Next: [`session-89-kickoff`](../plans/archive/session-89-kickoff.md).

- [Session 89 — per-category lands, and everything unmeasured comes out](sessions/session-89-per-category-and-the-subtraction.md) — planned as a build (port `cat_pins`, solve the town leak, play a game); all three landed, and then **four batches on real hardware removed every intervention that could not show its working** — two of them added by this session an hour earlier. **The fetch is built and verified**: eight narrow SPARQL queries, one per root, **concurrent**, 20 s per-category drop, deduped by QID, sitelinks-ranked, one batched `prop=extracts`; the union pool, `PLACE_ROOTS`/`ADMIN_ROOTS`, `rootsFor` and the whole `PageviewClient` deleted with it. Port-check against live Wikidata: **8/8 anchors return a pin, 8/8 overlap the reference, median 5.3 s** (bench 12.2 s), San Francisco returning **6 where the reference got 3** (Alcatraz Island, the Golden Gate). **HEADLINE — the leak is in the MENU, not the pins**: Dunedin leaked its own name with **9 mentions in listing *names*** (Dunedin Town Hall, Dunedin Prison…) against 1 in a pin, and Hancock's *"near Hancock"* came out of the handed *"Hancock Shaker Village"* — while the pin channel leaks **less than no pins at all** (9/30 attempts on the S86 no-pin baseline vs 7/30 and 3/21 with them). It cannot be fixed on the data side without deleting the clue. **The town strip was designed by measurement and then cut back to the minimum**: excision beats sentence-dropping (which removes the identity sentence of **25 of 27** pins), but the **country term and eight repair regexes were unmeasured additions** — 9 scarred descriptions were fed across 30 attempts and **no opener reproduced the damage**, 6 of the 9 scars came from the country term, and it never worked anyway (batch 1 leaked *Senegal* twice **while stripping Senegal**); both removed at no measured cost. **Best-of-3 does not earn its keep — 102 s → 29 s per game**: over 19 games the picker split **7/5/7**, rescued a bad opener **2 of 19 times**, gained +1 named stop, and cost **~68 s of ~102 s**, so `ITINERARY_ATTEMPTS` **3 → 1** (batch 4: 29 s median, **1/10** gate failures) on the user's rule, now beside the constant — ***we cannot code for "best", only gate failure***. **A native crash killed two batch runs and it was ours**: `n_batch = 2048` under `n_ctx = 4096` with a one-shot prefill, so `n_batch` was a hard ceiling and Edmonton/South Central (18 long listings + pins) crossed it into `GGML_ABORT` — stale rather than a trade-off, since prompts were ~1,300 tokens when it was set and are 1,600–2,000+ now; fixed to 4096 plus a guard, plus **`__ERROR__` handling that had no Kotlin end at all** (a failed context init would have been rendered to the player as Pip's writing). **"I walked…" is v11, not the data** — 9/10 with pins, 9/10 *without*, against v9's ~51% over 39 openers, and counted independently at **8/8** by the off-cycle [`big-model-control-read`](../plans/big-model-control-read.md). **Three failures did NOT replicate at n=10 and were deliberately not built for** (continent-scale pins, em-dash headers, the still-unrated neighbouring-town relocation) after the user stopped a fix being written off n=2. **Verified: 232 tests green** (was 225) · `-PwendOpencl` APK builds with the fix confirmed in the shipped `.so` · **30 anchors recorded across four device batches** in `docs/test-results/session-89/`. Next: [`session-90-opener-refinement`](../plans/archive/session-90-opener-refinement.md), gate first — **the S88 pin result may be primacy, not recognisability**.
- [Session 90 — the gate falls, and a constant directive becomes a constant tic](sessions/session-90-the-gate-and-the-rotating-key.md) — six batches on the emulator CPU tier over the same ten captured anchors, 60 openers. **HEADLINE 1 — THE GATE COLLAPSED: the S88 pin lift was PRIMACY, not recognisability.** Moving the pin lines out of position 1 into the middle of the menu, one variable, menu-matched: **pins named 44% → 19%** and **listings named 11% → 25%** — both halves moving by the same factor in opposite directions, with a demoted pin landing on exactly the 19% S88 measured for an *ordinary* listing. Resolved by position over both arms (335 lines): **1–3 = 60%, 4–6 = 28%, 7+ = 11%**, while being a pin rather than a listing is worth **~4pp at every band**, inside the noise floor. The model does not recognise the fetched landmark; **it names whatever leads**. The fetch survives with a different justification — the lead slot is named ~60% of the time whatever sits in it, and S85 measured only 22% of fed listings resolving at all, so a pin is a better *occupant*; what dies is the assumption under the ranker, and **feeding all six pins is waste** (a pin at 7+ is named 14%). Also found: **6 of 10 anchors feed the same place twice**, pin and listing, undeduped. **HEADLINE 2 — the wind was never the prompt.** Wind is in **47 of 47** openers across four draws; we were stating "feel the weather" twice, and of the five fed bullets wind is the only one that is both *felt* and not a number. Both instructions were removed in separate arms and **wind stayed 10/10 both times** — the task's copy was redundant (kept out), the block's line cost **+15% words and one `ends_clean`** for nothing (put back). What the round trip did establish is that it is **not** "every fed fact gets used": per bullet, **wind 10/10, condition word 6–7/10, a temperature figure 0–1/10**. Wind is privileged — plausibly the only weather fact that can *act* in a sentence — so **dropping the bullet is S91's first arm**. **HEADLINE 3 — the ROTATING KEY is adopted**, the user's design from the session's own evidence (*a hint is used verbatim every time, so the key must change per game*). v11's emphasis clause was measured **inert** first (biggest paragraph a median **37%** against 33% for a perfectly even day — it cannot work, "two or three sentences each" fixes the length two clauses earlier), so the slot was spent on **where the piece starts**, the position the gate had just proved dominant: **opens "I walked" 9/10 → 3/10, `clean` 5→8, leaks 4→1, named 21→25, breath 12→2**, and the directive is obeyed rather than surfaced. **Every cell is GATED on a typed channel** (`WikiSection`, `NearPin.category`) because an ungated cell is an instruction to invent a stop — which **cut two drafted cells outright** (*made*, *people* have no channel at all); 0 of 40 recorded games fall back, median 4 cells viable. **HEADLINE 4 — the lean task was built, run and REJECTED** (`clean` 8/10 → 3/10, leaks 1 → 6, one opener naming 8 of 8 listings and truncating), and paid for itself twice: **removal, not presence, establishes cause** — removing "close on something you saw" halved `saw` 14→6 while removing "write it in the past" moved `past` 6→7, i.e. the scaffold contains the word in every prompt so a presence test only ever shows correlation ([[feedback-removal-establishes-cause]]) — and **the close's TARGET was the load-bearing half**, keeping the piece pointed at one concrete thing; without it openers became inventories (named 25→38) and inventories leak town names, because listing names carry them. **Verified: 248 tests green** (was 232) · code left in the exact configuration of the best-measured batch, with `WEATHER_V11`, `PLAIN` and the rejected lean base all byte-exact so every arm is re-runnable · six batches in `docs/test-results/session-90/`. Next: [`session-91-opener-quality`](../plans/archive/session-91-opener-quality.md) — the wind bullet, a meta-worded close target, and the untouched **simile engine**.
- [Session 91 — the wind was never ours, and the close's verb was doing the work](sessions/session-91-the-wind-and-the-verb.md) — five batches on the emulator CPU tier across **three independent fresh draws**, 50 openers, plus two host-side measurements over S90's 60 records; two arms answered, one arm rejected and re-run correctly, two structural changes adopted, and **the form confirmed on ten unseen places**. **HEADLINE 1 — the wind bullet is out and THE WIND STAYED.** With `- wind N km/h` dropped and nothing else changed, wind is still in **7/10** openers against a baseline 8/10 (*"just the wind and the echo of footsteps"*, *"the wind howled through the ancient kiva"*), reproduced at 7/10 on the confirmation draw — both weather instructions had already been measured out in S90, so with the data out too **wind is the model's own register, the same answer `walk` gave: no data change will ever touch it, only a structural one.** What the drop earns is small and real — the fed figure can no longer be recited (1/59 in S90, 1/9 here: *"The wind was light—just one km/h—like something brushing past the edges of the trees"*, a median-9 km/h non-fact) — and a `clean` 9→5 / leaks 0→5 swing in the same arm was **checked and not attributed**, because seeds are drawn per game (menu-matched is not sample-matched) and 4 of the 5 leaked terms were in fed names the scaffold's own first rule permits writing. **HEADLINE 2 — the close: the arm was wrong, the re-run was right, and THE VERB was the variable.** Which word to hand over was measured first over 80 openers whose prompts all carried the same close: `saw` is fed 60/60 and echoed **43/60** (58 uses), `real` 9/60, `things` 1/60, `last` 1/60, and **`detail` fed 60/60 and echoed 0/60** — a word that can only be read as an instruction cannot be echoed as prose, which is also why *"with your last sentence finished"* survives verbatim. But the arm built from it changed **two** things, the object *and* the verb (*"Close on something you saw"* → *"End on one detail"*), and it blew the piece open — **words 1,425 → 2,236 (+57%), stops 24 → 40**, Sendai to eight paragraphs and truncating, Newport to six, Puerto Vallarta into comma-spliced listing entries with prices — while **`saw` did not move** (5→5), so the thing it existed to stop was not happening in the baseline either. Rejected, and the mistake bought the finding: `Close` is itself a termination word sitting next to *"then stop"*, and the re-run holding the verb — **"Close on one detail"** — gives words 1,544 vs 1,425, stops 27 vs 24, `ends_clean` 10/10, similes 24 vs 29, and **`saw` 5 → 1**. **Adopted.** *An arm that cannot attribute its own result is not an arm.* **HEADLINE 3 — THE SIMILE ENGINE IS MEASURED, NOT BUILT**, the plan's gating question answered before any lever: 177 similes across 60 openers, one per ~2.9 sentences, in 59 of 60, of which **72% sit in a trailing clause after the last comma (unbroken to the full stop), 20% mid-sentence, 7% in a main clause — 93% require a comma in front of them**, and the pattern holds inside all three families (appositive `like a…` 47%, other 33%, sensory-verb 20%); only 12% land in the last sentence, so it is not the close's doing ⇒ **sentence shape is a plausible lever and a word-level ban is not** (S86: the last prohibition was ignored 27/60), with the caveat stated that position shows where they live, not that constraining shape kills them. **HEADLINE 4 — the pin dedup lands at 52%, and the rule that must NOT ship was measured too**: over 110 recorded pin-bearing games a pin's own name is already a listing name in **57 (52%)**, spending the slot the gate proved is worth ~60% naming on a line the model already has — fixed with **exact match only**, because a containment rule would drop 35 more including *Golden Gate, **Vladimir*** and *Dormition Cathedral, **Vladimir*** on account of a listing called *Vladimir* ([[feedback-watch-creeping-curation]]), and pinned by a test asserting those survive; meanwhile the plan's other pin item **died on contact with the data** — *"feed 2–3 not six"* assumed a tail that does not exist (median 3 pins, only 4/40 games at six or more). **THE FINAL FORM, CONFIRMED ON A FRESH DRAW** (user's steer mid-session: *"we should make sure we are randomising the places between runs — danger of overtuning creeping in"*): close = *"Close on one detail, then stop — with your last sentence finished"* · wind bullet **out** · pins **deduped** · `WATER` re-phrased to *"starting at the water's edge"* (it had produced *"The water tower"*, a listing). Ten unseen places: **31 stops, 206 mean words** (historical band 172–228), **`ends_clean` 9/10**, similes 24, `detail` echoed 0, wind 7/10 with nothing fed; Hamamatsu opened *"I stood at the edge of Lake Hamana"* and Kununurra's only pin was also a listing so it correctly fed **zero**. The read: **five strong, three flawed, two failures** — Valletta closing on *"a small notebook from the Meli Bookshop — leather binding, with a faded blue cover — and left it on the bench"*, against Crawford inventing **three documents in one opener** (a sign reading *"Crawford Co-op, 1909"*, a diary quoting *"We lost the horse at the mill"*, a playbill for *"Summer Revue: August 20"*) and Washington D.C./East End producing **75 words, one stop, one place named** off an 18-item menu — the thin failure being **sampling, not prompt** (San Diego produced 58, 231 and 44 words across three closes on the identical menu). **Verified: 252 tests green** (was 248) · `CLOSE_V11`, `CLOSE_S91`, `CLOSE_MIN`, `FEED_WIND`, `WEATHER_V11`, `PLAIN` and the rejected lean base all byte-exact so every arm is re-runnable · five batches, three draws, records local only in `docs/test-results/session-91/` (gitignored). Next: [`session-92-the-voice`](../plans/archive/session-92-the-voice.md) — the simile shape lever, **the enumerated ban** (the prompt forbids *"no made-up dishes, signs, notices, dates, addresses, prices, or history"* and the openers invent them in that order), and a viability-gate retry for the thin opener.
- [Session 92 — the voice would not move, the ban was never the lever, and the gate is a failure test](sessions/session-92-the-voice-and-the-inert-ban.md) — five batches on the emulator CPU tier (`Wend_Bonsai`, API 37) across **four independent fresh draws**, 50 openers, plus host-side measurements over the 100 records now carrying the shipping prompt. **Both prompt arms were rejected and no opener wording changed**; what the session produced is a corrected diagnosis, a measured noise floor that retires a class of future arm, and the one structural change the data supported. **HEADLINE 1 — THE SIMILE ENGINE NEVER MOVED, and S91's position measurement was descriptive only.** Arm 1a (*"Short sentences — one thing in each"*) halved sentence length (22.1 → 13.3 w) and looked like a win at one simile per 4.2 → 7.7 sentences — but **measured per 100 words, the rate a reader actually meets, similes ran 1.09 → 0.97 on draw 1 and 1.26 → 1.34 on draw 2**: opposite signs, both small. The apparent win was an artefact of cutting the same prose into more sentences. ⇒ **do not read a per-sentence rate as a per-prose rate when the instruction changes sentence length**, and 72%-in-a-trailing-clause describes where similes live, not what puts them there. The arm also changed **two** things (sentence LENGTH and one-thing-per-UNIT, with *"each"* ambiguous between sentence and **stop**) and blew the piece open — Helsinki to nine stops, truncated, leaking the town name outright (*"The building is in the centre of Helsinki"*), Ventura to eleven and listing the menu flatly (*"I didn't eat at the Sushi House. The fish were fresh"*), Gothenburg shrinking from a concert hall, a river and Liseberg to 52 words about a sausage. The single-variable re-run (*"Short sentences."*) — the weaker instruction, the right direction under the freedom-vs-form tension — gave the **decisive test on identical menus: Johor Bahru 3 → 7 stops and truncated, Kanazawa 3 → 6**, while Canberra's thin 1-stop baseline went 1 → 3, with `clean` 7/9 → 3/9 and leaks 2 → 5. **The clause pushes stop count in BOTH directions — it rescues thin openers and detonates healthy ones** — so **form-enforcement at this model's floor costs the day's structure whatever the wording**; taken as the answer, **no third phrasing tried**. **HEADLINE 2 — the enumerated ban is INERT, and the target was misdescribed.** Run at **n=20 on two fresh draws** against every prior record carrying the enumeration (**n=100**) — a *declared* departure from fresh-anchors-both-sides, because for an event this rare a 10-record paired baseline is weaker than a 100-record multi-draw corpus: any invented artefact **31% → 25%**, invented document 21% → 15%, invented content 12% → 15%, expected 6.2 flagged records and **observed 5**. No effect and no cost ⇒ **reverted** ([[feedback-removal-establishes-cause]] applies symmetrically). But hand-checking every hit against the prompt that produced it showed the model **is not inventing facts — it is inventing DOCUMENTS to carry true fed ones**: `1945`, `1738`, `1956`, `1886`, `Quaker Oats`, `The Oldest House`, `manatee` and `Kayak fishing` were all **fed**, and what is made up is the carrier (*"a wooden plaque said '1738 – First free black settlement in America'"*, *"the academy sign, the one that said 1956"*). **Genuinely invented content runs at 12%, not the 31% a naive regex reports**; the real target is the framing device at ~21%, and it needs an arm sized for that. **HEADLINE 3 — THE STYLISTIC-COUNT NOISE FLOOR, measured incidentally and the most reusable output of the session**: the two arm-2 batches ran the **identical prompt** on consecutive fresh draws and produced **17 then 28 similes** per ten openers, a **65% swing** — so *any* future opener arm resting on a count of a stylistic feature at n=10 is unreadable by construction, which retires the class and independently confirms arm 1's 18 → 13 was inside the noise. The same two batches ran **5/10 then 0/10** on the invention counters. **HEADLINE 4 — the viability gate is BUILT, and it is a failure test rather than a ranker.** `ITINERARY_ATTEMPTS` stays **1**: the gate asks one yes/no question — *did it write a day at all* — and spends a second generation only on a no, **keeping the first opener if the retry also fails**, so nothing is ever chosen on a quality proxy (*we cannot code for "best", only gate failure*). Threshold read off 100 records: the stop distribution is sharply bimodal at **14 · 1 · 73** for 1, 2 and 3 stops, the gate fires **15/100 = 15%** against best-of-3's ~67% of generation time, and **all 15 are `ends_clean`** — the model finished its sentence and stopped after one paragraph, which is why `clean` and `ends_clean` both pass on a 75-word unplayable opener. The plan's proposed test was **wrong on both halves**: the 44–117 word range overlaps healthy openers so `words < 100` misses a 1-stop opener at 117 w, and `named < 2` would retry **seven full-length three-stop openers** (Sendai 189 w, Little Rock 184 w) — a quality ranking. At n=70 nothing sat at 2 stops, making `< 3` and `< 2` look interchangeable; **the hundredth record (St. Louis, 2 stops, 171 w) is precisely what `< 2` would have missed.** `stopCount` counts **non-blank LINES, not blank-line-separated blocks** — the distinction corrupted this session's own arm-1 read before it was caught (Visegrád and Vienna wrote three stops on single newlines and a block count scored them as one), which under the gate would fire on healthy openers and burn a generation. **Also new: a pin-set drift can change the ANGLE, not just the menu** — `OpenerAngle.rotating` filters cells by viability before the round-robin, so an anchor losing its pins between runs gets a different cell (Bedugul, excluded from the arm-1b read); menu-matched control checks must now compare `opener_angle` too ([[feedback-verify-the-control-is-held]]). Two user rules adopted: **a list is good for guessing but isn't telling a story — a 50:50 split between content and style** ([[feedback-list-vs-story-5050]]), and **levers won't always work; looking for 10/10 will disappoint**, with the freedom-vs-form tension named explicitly ([[feedback-levers-are-partial]]). **Verified: 260 tests green** (was 252; +7 `StopCountTest`, +1 ban invariant) · `SHAPE_S92`, `SHAPE_MIN`, `SHAPE_NONE`, `BAN_ENUMERATED`, `BAN_PLAIN` all byte-exact so every arm is re-runnable, with the shipping prompts byte-identical to S91's adopted form (the only source change is where the concatenation splits) · records in `docs/test-results/session-92/`. **Open: the gate has not yet been observed firing on device** — built and unit-tested, no batch run since it landed.
- [Session 93 — the gate fires on paragraphs, and the clue surface is empty exactly as designed](sessions/session-93-the-clue-surface.md) — one batch on the emulator CPU tier, ten openers on a fresh draw, plus a code audit and two scope decisions; **deliberately short, nothing built**, and it opens the Test-2 arc. **The S92 viability gate was observed firing on device on BOTH branches** — 2 firings in 10 (vs the 15/100 estimate), log and record agreeing: Buenos Aires `retry FAILED → keeping the first` (`attempts=2, picked=0`), Nusa Penida `retry PASSED: 3 stops` (`attempts=2, picked=1`). **But the gate measures PARAGRAPHS, not stops** — `stopCount` counts non-blank lines, all eight non-firing openers have exactly 3, and both firings were single-paragraph. Buenos Aires attempt 0 was a **complete day in one paragraph** (a fed menu item, a fed near-pin and the correct river, 84 words) scored as 1 stop, so the gate burned a ~76 s generation on an opener that had already worked; the retry it discarded welded two fed menu items into a false location (Confiteria Ideal placed *in* San Fernando) but was rejected on line count, not on the weld — alignment, not detection. The one true rescue (Nusa Penida, genuinely 1 stop) reached three stops with **broken chronology** (drizzle after noon → the sun rising → morning at Atuh Beach) and a number confab against its own first attempt. **⇒ the gate is safe and stays, but at n=2 has not earned its ~15% latency; the fix is to count NAMED FED ITEMS rather than lines** — deferred to S95, not built here. **The clue-surface audit confirmed the preliminary finding:** `narrator.clue(` has zero callers, `queuedClues` is drained but never written, `clue_reveals` is `[]` in 60/60 S92 records — **by design** (decision #9, executed S80), held shut by three independent belts (`CLUES_AVAILABLE = false`, `totalLensRounds` never assigned, `startPrefetch` short-circuiting). The seam, the drain path, the timeline, the button and the S57 dedup all survive; **`buildClueCellUserMessage` is confirmed E2B-shaped** (pre-S81 `List<String>` menu, deleted grounding sources, nine test-only callers) and must not be ported; **`BonsaiPrompts` has no clue prompt at all**. One thing the plan missed: **`OpenerInfo` carries no `nearPins`** — the pins reach the recorder and die there. **Two decisions taken (user):** build the ladder **SKELETON first and serve only the town rung**, upper rungs degrading to arrow-only — *structure problems invalidate content work done underneath them* — and the **near-pins join the clue pool** alongside the un-named menu items, keyed by the same `namedInOpener` match turned from a `count` into a `filter`.
- [Session 94 — the ladder skeleton, and the harness that found its bug](sessions/session-94-the-ladder-skeleton.md) — **THE LADDER IS PLAYABLE, AND THE THING THAT PROVED IT ALSO BROKE IT.** Phase 3's skeleton built and verified on device unprompted on the first real game (`COUNTRY(Australia) → REGION(South Australia) → TOWN` off a live **P2046** read, `span=2773` = √7,692,024, failure-altitude routing, two earned advances, the win) — `GIANT_COUNTRIES` **deleted** for a Wikidata area read, five interacting booleans collapsed into one `failureAltitude`, bands **scoped within the rung** with the bullseye left absolute, arrow at every rung. **The gate's unit re-derived, not carried:** named fed items, threshold `< 2` off the same 130-record corpus (the Python port reproduces the app's `pick_key.named` **130/130**) — fires **9%** vs the old 15–20%, **preserves the one true S93 rescue, stops burning ~76 s on Buenos Aires, and catches what paragraph-counting structurally could not** (Cancún: 191 words, three paragraphs, **naming nothing** of 18 listings + 3 pins). **Best-of-N left the verdict too** (user) — `brief`/`-words` are quality proxies, the ladder tripled how often the ~36 s was paid, and all six device attempts scored identically; the concurrency question was answered properly (thread-parallel is useless — compute-bound; **shared-prefix batched decode** is the real prize and is worth more on the opener, whose **prefill is 82% of wall clock at 2,031 tokens**). **The 'openers have become run-ons' report was measured and REFUTED** — every metric has improved monotonically (shipped `ends_clean` 85–95% → 93–100%, median words 242 → 194, `lines≥4` 40% → 0%), the N=3 picker *was* rescuing truncation (+15/+15/+21pp) but by S89 only **+3pp** was left because raw attempt-level `ends_clean` had gone **68% → 94%**; truncation is a **pure length cliff**, all 18 cases at **303–343 words** against a 400-token cap, fixed by `trimToLastSentence` (**81/81**, median 13 words, display-only so `ends_clean` stays honest) rather than a retry (**56%**, a whole generation). **Then the ladder BATCH — a scripted/peek auto-player — found on its first run that it inherited the previous game's ladder**: nine of ten games routed against game 1's chain, one guess each, because the batch used `copy()` where `startNewGame` assigns a fresh state. **That bug class is structurally invisible to an opener-only batch.** Fixed to one `beginGame`; `LadderBatchTest`'s first version **passed on the buggy code** and was rewritten to assert on records until it failed **5 of 7** — verified by actually reintroducing the bug. Plus `tools/read_ladder.py`, the first reader of anything below the opener. **300 tests green.** Two late decisions: the ladder batch **never gets a place-matched replay** (user — *"it avoids the trap of tuning / changing for the same spot"*; the parameter was **deleted, not left unwired**, and this is where S86's matched-control rule and [[feedback-fresh-anchors-each-pass]] resolve — matching is for **prompt/feed** arms with a ~20pp noise floor, not for **structure**, which is near deterministic given a place), and **`tools/pull_records.sh`**, written after a bare `rm` destroyed a live 25-minute batch before it was pulled — the pull and the clear are now one operation that refuses when there is nothing to pull. **No clean ladder batch was read this session**; that is S95's first job. **The clean batch was then run and read, and it found a GAME bug.** The reset fix held — 10/10 chains, median 6 guesses/game against the broken run's 1, both endings, 25 clues all at TOWN, bands spreading at both sub-country rungs, `COUNTRY→TOWN ×6` / `COUNTRY→REGION→TOWN ×4` off P2046 — **but 10 of 25 below-country verdicts went to pins in another country**, Kazincbarcika telling a pin in *Poland* "you're a long way off, but still in the right place". The rung is monotonic, which is right for the guess COUNTER, but the same rung drove the verdict's wording and the band's scale: **the counter follows the player, the description should follow the guess.** The user's fix is structural rather than textual — **narrow the map to the unit the player has established**, zoom to fit and refuse a pin outside — and it is cheap because **Nominatim already returns `boundingbox`** on the call we fire every guess and discard, with the camera hoisted since S62; bbox drives the CAMERA, the geocode drives the RULE, point-in-polygon stays Track-B. **That precedes the clue content by S93's own principle**, so **S95 becomes the map constraint + verdict fix and the town clue moves to S96**, every later row shifting one. Two harness limits recorded and now printed by the reader: **earned advances 2 against 12 conceded** (fixed bearings seldom land in the answer's own region — the path a player takes is the one the batch least exercises) and the **COUNTRY rung only ever showing COLD/FROZEN**.
- [Session 95 — the board narrows, and the harness puts its thumb on the scale](sessions/session-95-the-narrowed-board.md) — the second **building** session of the Test-2 arc: both S95 builds landed and were read on the emulator's CPU tier (arm64 host, `narrator ready on CPU`, ~111 s/opener and ~14 s/guess, ~40 min a batch). **318 tests green** (was 300). **BUILD 2 — the counter follows the player, the description follows the guess.** S94's bug was one variable doing two jobs: the rung index is monotonic, which is right for the guess COUNTER (a later wrong-country pin must not cost a player the country they earned) and wrong for the DESCRIPTION. Both the verdict's wording and the band's span moved to `chain[failureAltitude]` ⇒ **15 wrong-country pins, 15 voiced at COUNTRY, 0 misdescribed** against S94's 10 of 25, with **16 of 61 guesses** failing above where the player stood. Worst case **Dilijan**: Armenia is 29,743 km², so its town span was 172 km and a pin 200 km away *in Turkey* scored FROZEN **within Armenia**. The band now re-derives after the geocode, which is only safe because **the bullseye is span-independent by construction** (25 km absolute at every altitude) — pinned by its own test. **Mid-build, a measurement changed the design: 42% of guesses (26 of 61) resolve to no country at all**, because a pin 12,000 km from a random anchor lands in water; routing those on failure altitude would have told 42% of the batch "the guess is the wrong country" on no evidence, and Piton de la Fournaise ran its *whole* game on that path. ⇒ **denying credit and denying the attempt need different burdens of proof** — `failureAltitude` stops where it cannot *confirm*, `firstKnownOutside` acts only on a positive *contradiction*. **BUILD 1 — the map constraint, and the bbox was already on the wire**: Nominatim returns `boundingbox` on the reverse-geocode we fire every guess and only `address` was ever parsed. **bbox drives the CAMERA, geocode drives the RULE**; point-in-polygon stays out (Nominatim's box for the USA contains most of Canada, so a box-based *rule* fails both ways); a refused pin **costs nothing — no guess, and no distance, band or arrow**, which forced the geocode ahead of the record, because bouncing after the bubble leaves the km on screen and free distances from outside the country is a worse exploit than the state being fixed. **39 pins refused** over 10 games (20 COUNTRY, 19 REGION), **8 of 63 scored guesses wrong-country and all 8 at rung 0** ⇒ **no scored below-country wrong-country verdict at all**. **The pre-registered risk did NOT land** — median 6 guesses and 5/10 wins, identical to the unconstrained run: the board narrows without the hunt shortening. **THE SESSION'S BEST LESSON IS THE BATCH THAT WAS THROWN AWAY.** The first constrained run reported **7 wins/3 and a median of 5** — the game getting easier and shorter, exactly as pre-registered — and it was false, and mine: the auto-player halved a `reach` multiplier on a refusal and **kept it halved for the rest of the game**, so Singapore's first town guess became **12 km** instead of 200 and bullseyed instantly, Lenti's **6 km**. **The error was not the missing reset — it was correcting on the MEASURED axis.** The script's distances *are* the experiment; the bearing is arbitrary. It now rotates six bearings at the intended distance and only halves when every bearing is refused. ⇒ **when a harness must correct for a new constraint, check which axis the read depends on before choosing which one to move**: the contaminated batch was internally consistent, plausible, and pointed exactly the way its own pre-registration warned — *the false result was more believable than the true one*. Findings carried, and the user gave them their own session (S96), pushing the town clue to S97: the **camera is unverified** (records prove the rule fired, not that the map zoomed), **overseas territories defeat the country constraint** (Norfolk Island under Australia, Piton de la Fournaise under France — twice in twenty games, and the obvious camera fix leaks), the **auto-player guesses at one fixed scale** (2 of 10 games `GAVE_UP` at the refusal cap; scale to the unit's bbox, don't raise the cap), and **1 game in 10 resolves no chain at all**.
- [Session 96 — the camera was pointing at the globe, and the retry was the wrong fix](sessions/session-96-the-camera-and-the-four-findings.md) — the **findings session**: each of S95's four findings got a decision, and **three of them went against the fix the kickoff recommended**, every time because probing the data first changed the question. **338 tests green** (was 318); no device attached, so **the on-device camera check is still owed**. **HEADLINE — S95's map constraint is two features and only one was verified.** The **rule** reads the geocode (39/39 correct); the **camera** read a *bounding box*, and probed at `COUNTRY_ZOOM` the USA's and France's boxes run **−180…+180** (Alaska and French Polynesia wrap the antimeridian), so a fit frames **the globe** — from a world start, indistinguishable from the camera never firing. Australia 9,015 km E–W, Chile 3,860 (Easter Island; real ≈ 350). **⇒ finding 1 was not "twice in twenty games": 7 of the 10 constrained-batch games would have framed a globe or a hemisphere**, which is most of why it could be read off neither the records nor a casual play. **⇒ RE-FRAME THE BOARD TO THE LEVEL OF THE GUESS THEY JUST GOT RIGHT** (user): centre on the **unit**, never the guess, and zoom so **the whole of it is visible** — at the region rung too. **It does not leak**, and that correction is what got the design right: the player has *just been told* this country, so its extent is information they already hold, and the harmful frame is the too-tight one that hides legitimate places to pin. My first pass sized a **square** to `1.8 × sqrt(area)`, and a square is the wrong shape for most countries — Chile's stopped ~1,700 km short of Atacama, Japan's cut off Hokkaido and Okinawa, **Palau's was 39 km of open sea with no land in it at all**. **⇒ the unit's own bounding box is the frame**, because it is the only thing that *contains* the unit, rejected only when it is an **artefact rather than a description**: nothing real is 300° wide, so the USA and France fall back while Australia's 96° and China's 61° are honest and kept. Four tiers: **whole unit** · the **bulk**, with the record saying so · **centre-only** · globe. Measured over the corpus's 17 countries, **15 frame whole**; the USA falls back and still contains Denver, France falls back to metropolitan France and **Piton de la Fournaise on Réunion is off screen** — inherent, because the frame is answer-agnostic and consulting the answer to fix it *is* the leak. The centre still beat **Wikidata P625 on safety**: P625 for a small country is its capital, and **Palau's *is* Koror, the answer**. **THE BULLSEYE SCALES, AND ITS PREMISE WAS STALE**: the kickoff carried the radius as tied to answer-coord jitter, but **there is no jitter** (`jitterRadiusKm = 0.0`, the raw `{{geo}}` point), so `min(25, max(5, 0.05 × sqrt(area)))` — unchanged above ~28,000 km², **Palau two reachable outcomes → four**, and Palau's real winning 6 km pin now correctly misses (6 km from Koror is Airai). It **broke an S95 invariant and buying it back is the lesson**: the band is read twice per guess and that is safe only because both readings agree on the win, so the radius comes from the **country's area** (fixed all game), never the routed span ⇒ **before scaling a constant, check what was resting on its being constant**. **THE RETRY WOULD HAVE BOUGHT NOTHING**: Baku's dead chain is a **coverage hole**, not a flaky network — `address: null` at zoom 3 *and* 5, deterministically, resolving at **zoom 8** — so the fix is a zoom, with **the fallback's geometry stripped**, because at zoom 8 the matched unit is the answer's own town and its centroid *is* the answer; Baku gets its constraint back and stays on the globe. Answer side only; the guess path keeps zoom 5 so S95's control holds. **THE HARNESS WAS THE LAST PLACE USING ABSOLUTE DISTANCES** (2 of 10 games hit the refusal cap): the mid-range guesses are now fractions of the **established unit's** span, calibrated to reproduce 600/200 km at a USA-sized span so US games play the identical script, floored above the bullseye so the batch cannot manufacture its own win. **AND THE BATCH FAKE HAD GONE VACUOUS THE MOMENT THE FIX LANDED** — it modelled a country as a circle **centred on its own answer**, the one shape that cannot produce a border crossing; harmless against fixed 600 km guesses, fatal once the script scaled, and the constraint-is-wired test failed with *"the constraint never fired"* ⇒ **a fake that is only accurate enough for today's inputs goes vacuous silently when the inputs change**. Records now carry the frame per rung and a `chain_degraded` flag; `read_ladder.py` reports `CAMERA framed / centre-only / unframed` and treats pre-S96 records as **UNREAD, not clean**.
- [Session 96b — the clamp, and the edge that was not a wrap](sessions/session-96b-the-clamp-and-the-edge-that-was-not-a-wrap.md) — **the on-device camera check S96 owed, and it found the bug on its fourth game.** **344 tests green** (was 341). S96 framed the board on the unit's own bounding box, rejecting it only as an *artefact* when `east − west ≥ 300°` — a true statement about antimeridian wraps that is **blind along the other axis**. **Norway framed POLE TO POLE while reporting "whole unit"**: its box runs Bouvet Island (54°S) to Svalbard (81°N), 135.7° of latitude, **15,061 km tall, 187× the country's own area**, and its *width* is a perfectly honest 44.4°. Germany in the same four games framed at 1.6× its area, which is the design working; Norway is the *test* failing. **⇒ probe first** (S96's own rule, which went 3-for-4 against its kickoff): 26 countries reverse-geocoded at the camera's own zoom, every box edge measured from the centroid. **Every artefact is ≥3,620 km from the centre and every honest extent ≤3,239 (China)**, so one absolute distance separates a country from its territories — and **no multiple of `sqrt(area)` can**, because Germany needs 0.8× and **Palau 14×**, Palau being 466 km² scattered over a 590 km archipelago whose worst edge is only **336 km** in absolute terms. Three findings no game had produced: **the Netherlands has been broken all along** (77° wide, 5,159 km to Bonaire, for a country ~300 km across), **the wrap set is four not two** (NZ 358°, Russia 360°), and **Australia's box was never honest** — CLAUDE.md called its 96° honest while the *same file* three paragraphs earlier cited its 9,015 km E–W as an artefact. **⇒ a per-edge clamp at `MAX_FRAME_EDGE_KM = 3,400`, replacing the 300° test rather than supplementing it** (a wrapped box has enormous edges by definition). **Clamping beats rejecting because it keeps the SHAPE** — Chile clamped keeps its whole 4,300 km ribbon and loses only Easter Island, where the square stopped 1,700 km short of Atacama; the square survives only for a **missing** box. **What it knowingly does not fix, all accepted by the user on one argument** — the frame is a hint, the country is *named in the chat beside it*, and a loose frame costs **a wasted guess and a clue round**: Norway stays ~5,700 km tall because Svalbard is real Norway; **Australia keeps two artefact edges at 3,391 and 3,373 km**, 9 and 27 km under the threshold, and lowering the constant cannot rescue them (the clamp pulls an edge *to* R, so 3,391 → 3,300 moves the frame 91 km; cutting Macquarie needs R ≈ 2,100, which would take 1,100 km off China) ⇒ **a threshold that separates a corpus by each item's WORST case does not separate every case**; three sub-threshold artefacts (Azores, Prince Edward, Galápagos, plus Taiwan's Spratly islands at ~1,473 km) sit *below* China's honest 3,239 and are structurally unreachable; and the USA is slightly looser than S96's square. **The ten-game batch then passed every pre-registered check**: `GAVE_UP` **2/10 → 0**, `chain_degraded` **1/10 → 0**, camera fired **10/10** (`whole-unit 5 · bulk-only 5 · centre-only 0 · unframed 0` — five, not the predicted two, *because* Australia and Russia now clamp), and the two numbers S95 threw a whole batch away over — **median 6 guesses and 5/10 wins — both unchanged**. The bullseye scaling is visible and visibly costs: Alishan won on a **9.5 km** bullseye, Budaörs reached 30 km twice against a **15.2 km** one and ran out. **The refusal path was finally exercised** — four refusals in Staraya Russa (Belarus, Latvia, Sweden, Finland), all correct, which the hand-played games never reached. **`read_ladder.py` was itself reporting a clean result on unreadable data**: two pre-frame records scored as `centre-only` because the discriminator was `centre_lat`, a key they carry — **the honest one is the `frame` key**, always written and explicitly `null` when the camera had nothing to fit, so the two states were distinguishable on disk all along and the reader was asking the wrong question. One harness limit recorded for S98: **the scripted player oscillates at the town rung**, re-pinning its first guess as its third (Budaörs 30 → 57 → 30, Paris 51 → 152 → 51), so `OUT_OF_GUESSES` there is partly the script rather than difficulty. **Carried: nobody has watched the clamped frame render** — the bug was found by a human looking at a map and no human has looked at one since the fix.
- [Session 97 — the town clue: the ladder serves content at last](sessions/session-97-the-town-clue.md) — **the first content the ladder has ever served.** **365 tests green** (was 344); **no device attached, so nothing here has been played**. The stub at the town rung becomes a generation off a pool that was already in hand: **(fed menu ∪ near-pins) minus everything already named**, by the opener *and* by every clue this game has served, rendered as the same `name — description` lines the opener's menu uses, against S76's recipe ported **byte-exact** from `read_clues.py` — **no fetch**, one generation, one retry, never best-of-N. **DECISION 1 — ship the recipe INCLUDING the clause we have already measured inert.** S76's clue system ends *"never judge a thing (‘lovely’, ‘amazing’, ‘the best’)"*, word for word the ban S86 removed from the opener after measuring it **0/60** on Bonsai plus eleven unbanned synonyms, and after finding it does harm (a fed description reading *"one of the best new bakeries"* contains a forbidden *string*). The argument transfers on its face and it stays anyway: **[[feedback-validate-channel-before-refining]] — prove the channel is used before optimising which variant to send**, so a disappointing first read belongs to the recipe rather than to an untested edit made before anyone had read one clue. Written up as the queued one-clause arm. **DECISION 2 — the forbidden set is scoped to the RUNG, not to the answer**, because at the town rung the country is not a secret: the player was told it, in the chat, several bubbles up, and `forbiddenPhrases` would refuse clues for repeating the game. **A self-review of the diff found the hole in my own first draft**: it read the ban off chain MEMBERSHIP, and **a degraded chain has no country rung at all** (S96's Baku), so the player stands on a bare town rung having been told nothing while the test frees the country name — exactly the game where it is still the whole secret. The rule is now the map constraint's own question, *is there a COUNTRY rung ABOVE where they stand* ⇒ **a scoping rule keyed to what is in the structure is not the same as one keyed to what the player has been told, and they diverge precisely where the structure degrades.** **DECISION 3 — the record had no text field, so the read this session exists for was impossible offline.** `ClueRevealRecord` carried a rung, a timestamp and a leak flag — enough to prove *a* clue fired, nothing about what it said. It now carries `text`, `fed_items` (the pool after every subtraction, without which "grounded?" and "new?" have no denominator), `leaked`, `named`, `attempts`, `duration_ms`, and **`served: false` rows for a clue attempted and not delivered**, because a rung that silently serves nothing is indistinguishable on disk from one never asked — S96b's reader lesson, one session later at another surface. **TWO FAILURES, TWO RULES**: a **leak** is a rule breach ⇒ refuse, and if both attempts leak serve **nothing** (no deterministic fallback exists for a clue, and a silent rung beats handing over the town); **naming nothing fed** is a viability failure ⇒ retry once then keep the first non-leaking attempt, which is what stops it becoming a ranking. The second gate is not fussiness: a clue naming nothing is mush, or a **paraphrase** of a fed place, and S84 measured a paraphrased pin becoming a **false pin**. **THE KICKOFF CONFLATED TWO ALTITUDES**: *eat-first section order* and the *`alt=`-strip / keep-captions* cleanup are rules for assembling **prose article sections**, which is what the COUNTRY and REGION rungs feed — S76's own town-tier rule is the opposite one, **SEE/DO first**, so the pool is **near-pins, then SEE/DO, then the rest**, and an item with a blank description is dropped rather than fed as a bare name. **A CONCURRENCY HOLE OPENED BY THE STUB BECOMING REAL**: `clueRequested` now goes up *before* the generation and joins `canCommit`, because a ~15 s clue let a player commit a second guess and race two `resolveGuess` coroutines on the rung counters — the one thing `verdictPending` has always protected the verdict's own window from ⇒ **making a stub real can open a hole the stub's speed was hiding.** **AND THE BATCH TEST WAS PASSING WHILE ASSERTING NOTHING**: its fixture fed three listings and its fake opener named all three, so the moment the pool subtracted them it was **empty in every game** and the clue assertions passed on data that could not produce a clue. The fixture now feeds six and the fake narrator reads the first fed name out of its own user message; every new gate was **mutation-checked** rather than assumed to bite, and the leak test needed a second pass because its first version was being caught by the *grounding* gate instead. `read_ladder.py` prints every clue in full with its pool and refuses to answer on pre-S97 records. **AND THEN IT WAS PLAYED** (user's call, mid-session — the right one, because it changed what S98 is): ten games, fresh random draw, **23 clues attempted, 22 served**, every one grounded in fed material, **no leak reached a player**, the ladder unchanged (median 6 guesses, 5/10 won, camera 10/10). S76's first two pass criteria hold; **the third fails, structurally.** **THE POOL HEAD IS STICKY — 9 of 13 consecutive clues in a game were fed the same lead item**, because the newness rule subtracts what has been NAMED and a clue can spend an item by DESCRIBING it, after which the item survives and returns to the *primacy slot* of the next pool: Boston told the Saugus Iron Works story twice, Puerto Vallarta described the same pier twice ⇒ **a newness rule keyed on OUTPUT only works if the output always names what it spent.** **"Pick one thing" is not obeyed** — median **57 words** against *a sentence or two*, max 135, three clues covering all three fed items at once, which is a gazetteer entry ([[feedback-list-vs-story-5050]] scores it half) and spends the rung's whole pool in one go. **The grounding gate reads 16/22 and by hand is ~18/22**: two of the six "named nothing" are the MATCHER's fault, since `namedInOpener` wants every distinctive token, so `Canal Lighthouses` misses *"the Canal Light"* and `Saugus Iron Works National Historic Site` misses *"Saugus Iron Works"*; the other four are genuine paraphrases (La Victoria del Viento as *"a monument at Bicentennial Plaza"*), which is the false-pin risk the gate exists for. **The retry rescued 1 of 7** — a double generation on 32% of clues for a 14% rescue, an honest cost line rather than a win. **Invented detail is on this surface too and the enumerated ban did not stop it** (consistent with S92): two invented street addresses, an invented sign, an invented 6:30 PM showtime, and a 2,257 ft mountain with alpine plants *"above the 6,000-foot elevation"*. Two shapes named rather than fixed: **Washington, D.C./National Mall is structurally clueless** (every attempt leaked and had to — the town *is* Washington), and **the pool reaches outside the town and once outside the country** (Brownsville's contained a cathedral in Matamoros, Mexico). Median **33 s per clue** on the emulator's CPU tier. One instrumentation gap closed in-session: a **drop row now records the leaked terms and the pool**, because "every attempt leaked" could not say whether the refusal was structural. Read: `docs/test-results/session-97/`. **AND THE READ RESHAPED S98** (decided with the user at close): **pre-generate the clues in the background** once the opener lands — the queue was built for this and we had been using it as a pass-through, at a measured median 33 s per clue *in game* — which **dissolves** two of the four decisions the read handed over (the retry's 32%-cost/14%-rescue, and `namedInOpener`'s false alarms) rather than solving them; **reserve the top-ranked pins out of the opener's feed for the clues** (user's hold-back), settled by two facts — **the menu is not ranked at all** (`balanceListings` is a balanced shuffle by section type; only pins are ranked, best-first by sitelinks) and **the S79 note forbidding reserves was written before anyone counted** (median 20 items fed, opener names 2, **17 spare**) ⇒ **a constraint written before anyone counted is not a constraint** — with the risk measured and pre-registered, since reserving 3 leaves the opener no pin in **7 of 10 games** on the channel S88/S90 measured as its main naming lever; and **partition the pool into disjoint 2-item slices** ⇒ **S57's dedup-by-output still holds at the opener↔clue boundary, but within a set of clues generated together, partition beats it.** **S98b takes the flavour**, which is structural: **the clue has no attention-domain axis at all** — decision #9 deleted `ClueLens` because the rung axis replaced it, but **the rung axis has no resolution WITHIN a rung**, so three town clues run one constant task, a constant tic by S90's own rule; `Listing.type` and `NearPin.category` gate a per-clue question by construction, and Probe 5 measured that mechanism biting at this exact surface.
- [Session 98 — pre-generate, reserve, lock](sessions/session-98-pregenerate-reserve-lock.md) — **the three S97-close decisions, built. 376 tests green** (was 365); **no batch run, nobody has played it.** **BUILD A — pre-generate, so nobody waits.** A background job resolves the chain and generates the town rung's clues the moment the opener lands; `serveRungClueIfDue` stops generating and starts **draining**, and when the queue is empty it waits for the **first** clue to land rather than joining the job — a plain `join()` would be wrong in exactly the case that matters (the queue is empty *because* the job is on clue 1) and would make a player who needs one clue wait for three, which is the failure the session exists to fix. Measured cost of the S97 pass-through it replaces: **median 33 s per clue, in game, with the Commit button held.** The inline path survives as the degrade, so the retry's 32%-cost/14%-rescue and `canCommit`'s clue hold are **dissolved rather than deleted** — a degrade nobody exercises is a degrade nobody has tested. One ordering cost named rather than hidden: `BonsaiNarrator` serialises on one `generateMutex`, so a verdict committed mid-prefetch queues behind it — a wash on the first guess, a straight win after. **BUILD B — reserve and partition.** `buildTownCluePool` → `dealTownCluePools`: one ordered candidate list dealt into `GUESSES_PER_RUNG` slices of `CLUE_POOL_SIZE = 2`, **disjoint by construction**, each led by a pin, filled **round-robin to the emptiest slice** (greedy would give clue 1 the two best items and leave clue 3 the fourth-best — the ladder's *last* clue at its *hardest* rung). `namedInOpener` still decides the **opener↔clue** boundary, which is genuinely a question about output; it no longer decides clue↔clue ⇒ **S57 refined, not overturned: partition beats dedup-by-output only *within* a set generated together, where we control every member's inputs.** **THE RESERVE WAS CORRECTED MID-SESSION BY THE USER AND THE CORRECTION INVERTED THE RISK.** The first draft took the best three pins unconditionally — the version the kickoff costed at *the opener left with no pin at all in 7 of 10 games*, on the channel S88/S90 measured as its strongest naming lever. Wrong way round ⇒ **feed the surface every game HAS before the surface some games REACH.** `OPENER_MIN_PINS = 3` is a floor and only the **surplus** above it is reserved: replayed on the S97 batch the reserve is non-empty in **3/10**, the opener never drops below 3, and *"opener left with no pin"* stays at **2/10** — the two anchors that had none anyway. And the clues are far less starved than the arithmetic suggests, because the deal leads its slices with the reserve *and then with the fed pins the opener did not name*, and the opener names a median of 2 items of ~20: **8 of 10 S97 games would still have had a pin at the head of a clue** ⇒ **the reserve buys CERTAINTY that the best pin reaches a clue, not the pins themselves.** Confirmed with the user: with no surplus the clues run on what is left rather than the rung going silent. **FINDINGS THE BUILD TURNED UP.** (1) **The partition check reproduces the S97 finding retrospectively — 19 items, not a handful.** `read_ladder.py` now asks *was any item fed to two clues in one game*, 0 by construction under the deal; run over `session-97/ladder-batch` it prints **19**, with Boston's Adams National Historical Park and Boston Athenæum fed **3×** each and Puerto Vallarta's pier **3×** ⇒ **the check that proves a fix works should first be run against the batch that showed the problem** — otherwise a green result cannot be told from a blind instrument. (2) **The kickoff's pre-registered baseline was wrong**: it said the viability gate fired **0/10** on S97; computed off the records it is **1/10** (Sturgeon Bay — attempt 0 named 0 of 14, retry named 2, kept; `ITINERARY_ATTEMPTS = 1`, so a second attempt exists only because the gate spent its retry). Corrected **before** the batch ⇒ **a baseline is a measurement, and moving one after the fact is how a pre-registration stops meaning anything.** (3) **Two of the six pre-registered checks had no instrument at all** — opener naming and the gate lived only in host-side opener readers, and `read_ladder.py` read nothing above the first guess, on the session whose revert hangs on exactly those two numbers ⇒ **a pre-registered check nobody can compute is not a check** (S96b's lesson, one session later). It gains an OPENER section printing naming and its distribution, gate firings by anchor, pins **fed vs reserved**, and each row's S97 baseline beside it; `reserved_pins` joined the record because without it *an anchor with no pins* and *an anchor whose pins all went to the clues* are the same `near_pins: []`, and they are opposite findings. (4) **Pre-generation lights up an affordance nobody meant to change**: `askForClue`'s rule was *"is anything queued"*, an adequate proxy for *"are you owed a clue"* only because the queue was empty except during a generation — fill it at game start and the same rule hands the player **all three town clues before their first guess**, deleting the ladder's own mechanism ⇒ **a proxy that holds because of a timing accident stops holding the moment you fix the timing.** Now `GameState.clueAvailable` = queued **and** `cluesAtRung < guessesAtRung`, which keeps the button as dark as it was before and the two batches comparable. (5) **A prefetch can outlive its game and `narrator.cancel()` cannot stop it** — the S86 record-corruption class at another surface: the JNI decode loop runs to completion inside one native call and `_state.update` is not a suspension point, so the record builder is **captured at launch** and the state push is **identity-guarded** on `opener`; neither is belt-and-braces. (6) **A pre-generated clue that never reaches the player has to leave a row**, or the denominator moves silently — S97 wrote one row per clue *attempted*, and pre-generation would otherwise write one per clue *delivered*, so a batch would read as **cheaper** while the generation count rose ⇒ `endGame` writes `served: false` / *"pre-generated, never reached the player"* and the reader counts those apart from the failures. (7) **Two callers were each spending the rung's clue budget** — survivable while only one could fire; with `askForClue` live an early return would strand the budget and the Commit button, so the increment moved into the single writer of a delivered clue, which is what its own doc already claimed the rule was. **THEN IT WAS RUN, AND EVERY PRE-REGISTERED ROW PASSED** (ten games, fresh draw, CPU-tier emulator): repeats **19 → 0** · clue wait **33 s → 0.0 s on 25 of 25**, all 25 pre-generated with no game falling to the inline degrade · opener naming **median 2, unchanged** · viability gate **0/10** · grounded **73% → 80%** · **no opener left pinless**, the reserve still live in 5 of 10 games · ladder untouched (5 won / 5 out of guesses, median 6 guesses, 8/8 wrong-country pins voiced at COUNTRY, 3 correct refusals). Cost: **3 clues pre-generated and never reached a player** across 10 games. **One expectation REFUTED** — two items per clue was meant to shorten it and the median went **57 → 67 words** (only the tail came in, 135 → 104) ⇒ **the pool size was never what made the clue long.** **AND THE FINDINGS ARE ALL SOMEWHERE ELSE.** (a) **The rung where every guess is spent serves no clues**: 42 of 67 guesses go above the town rung (COUNTRY 30, REGION 12) and **not one earns a clue**, with 24 of the 30 country-rung guesses reading FROZEN — the game's opening minutes are its emptiest stretch, which is S93's skeleton-first decision working as designed and the first batch to measure what it costs. (b) **The clue RECITES its fed description**: it opens like the opener — *"I saw…"*, *"I walked…"* — and then stops sounding like anything after the first clause (*"approximately 1086 kilometers from its source in the highlands of the Central African Republic"*, and the Senegal rises in **Guinea**; *"an impact crater from the Proterozoic era, around 640 million years old, with a diameter of 6 kilometres"*), against the ones that work, which are scenes (*"a small rusted plaque with the words 'Ravenna Park – Charles Burns'"*) ⇒ **the failure is RECITATION, not sameness**, which moves S98b's target, and **the recitations are where the false facts are.** (c) **4 of 10 shipped openers name the answer** (`Saint-Louis`, `Seaspray`, `Travemünde`, `Finnish`) — **the same 4/10 as S97**, so a standing level nothing was measuring rather than a cost of the reserve; the asymmetry is the fix, because **the clue refuses a leak, the verdict refuses a leak, and the opener SHIPS it** — `openerPickKey.leaked` is computed, logged and recorded, and gates nothing. (d) **Nothing has ever capped the opener's length**: *"three stops"* is prompt text, the token cap is the only wall and the viability gate is a floor, so one game ran **six stops over 304 words** into the wall and stopped mid-word. (e) **Every message is one bubble however long it runs** (median opener 176 words, max 304; one clue already contains a hard line break and is drawn as one anyway). (f) **The grounding gate and the goal have come apart** — five clues named nothing they were fed, two are the mush the gate exists for, and one is the best-written clue in the batch ⇒ **naming is a proxy for grounding and they diverge on exactly the clue we would most want to keep.** **S99 takes all of it in the user's order** ([`session-99-kickoff`](../plans/archive/session-99-kickoff.md)), **led by the PRUNE, which S98 proved has to be structural**: this session removed two paragraph-sized blocks from CLAUDE.md and it still finished at **50 KB** against a ~40 KB budget, the third editing pass in a row to lose — and counting what a session actually loads for the first time says why, because CLAUDE.md **plus the two `@`-imported plan docs at 48 KB** plus `MEMORY.md` at 10.5 KB is **≈108 KB ≈ 27k tokens before a word of work**, and the `@`-imports have never been in the number ⇒ **a budget audited on one file is not a budget**, and the test of a prune is not the byte count on the day but whether any section is still a copy of a file that exists. Then: split the bubbles · cap the opener · gate the opener on leaks · **then the COUNTRY clue as a SEPARATE FLOW** (user) — its own prompt, fed country-level facts, asked for clues that do not name the country, pre-generated into the queue S98 built. Measured at S76 with zero leaks and needing **no new fetch**, so the `IsPartOf` walk defers; **its blocker is our own rail**, which forbids the **language** at the country rung alongside the name and demonyms though a language *narrows* where a demonym *resolves* ([[feedback-answer-leak-definition]]). Read: `docs/test-results/session-98/`.
- [Session 99 — the prune, and the language that resolves a third of the time](sessions/session-99-the-prune-and-the-country-clue.md) — **403 tests green** (was 376); **no device, no batch, nobody has played it.** Five items in the kickoff's order, and **two came out different because counting first changed the question.** (1) **The prune, done structurally rather than as a fourth editing pass.** Nobody had counted what a session loads: CLAUDE.md 50 KB + two `@`-imported plan docs 48 KB + `MEMORY.md` 10.5 ≈ **108 KB ≈ 27k tokens before a word of work**, and the `@`-imports had never been in the budget ⇒ **a budget audited on one file is not a budget.** Editing had failed three times because four sections were **copies of files that already existed**; each was *removed*, not trimmed — the arc table to `docs/dev-logs/arc-map.md`, the brief's findings to the kickoff, the standing rules' derivations to one line + a session citation, and `bonsai-pipeline-rebase.md` un-`@`-ed with its closed arc. **108 → 60 KB.** One thing the plan did not know: the devlog's own "one-line hook" entries are **4–12 KB each**, so every session existed at three resolutions and only the session file is the record. Two stale contradictions surfaced on the way — the prompt patterns still said *"generate twice, score, pick better"* (reversed S89/S94) and the LLM section still documented **LiteRT-LM**, deleted from the build 19 sessions earlier. (2) **The bubbles: the kickoff was half right.** The opener has been split since S62; it is the **clue** that rendered as one bubble however long it ran, and `PARAGRAPH_BREAK` is `\n\s*\n` so Travemünde's single `\n` never matched. One function now serves both, with a single-newline tier. A conceded rung that is about to be followed by a clue now **leads into it** — a render-time join, because `revealAndAdvance` cannot know whether one is coming but the projection can. (3) **"📍 Here?" — the distinction is real, the copy it was meant to license is not.** `GeoLookup.UNRESOLVED` now separates *Nominatim answered with no address* from *the call failed*; `lookupAnswerPoint` guarded on `isResolved` so S96's Baku fallback is not silently undone. But **"that's open sea" cannot ship**: central Baku returns `address: null` at zoom 3 *and* 5, a city of two million ⇒ an unresolved point means *we cannot place this*, never *there is water here*. **Silence is not evidence.** (4) **The opener gets a LEAK GATE.** `openerPickKey.leaked` was computed, logged and recorded while gating nothing. One question, one retry, and on a second failure **keep the leaking opener** — an opener cannot be silent — so this *reduces* 4/10 to a predicted ~2/10, **not 0**. Kept separate from the viability gate rather than merged, because a merged condition would silently change the rescue rate S94 validated. (5) **Length: arm 1 rejected without running it** — a token cap is a hard stop, so lowering it shortens by *amputation* and `trimToLastSentence` hides the amputation. `CLOSE_S99_LENGTH` built and unrun, giving the close a **position** rather than a count, because S92 ran the count class and it pushed stops both ways. (6) **The country clue, and the count that inverted its own decision.** The kickoff proposed freeing the language at the country rung outright — *French* is 27 states. Counted over the 79 recorded games with a country rung, **the language this pipeline feeds is unique to its country in 32 (41%)**: *Hungarian*, *Estonian*, *Thai*, *Armenian*, *Amharic*, *Luxembourgish*, *Bokmål*, *Finnish*. The blanket rule would have leaked in two games in five ⇒ **free it only when official in ≥3 CURRENTLY EXISTING states**, one SPARQL `COUNT` on the place-context cache. **The adversarial review caught the first version of this counting DEFUNCT states** — the Russian Empire has Finnish and Polish as official languages, so both came back 'shared' and would have leaked, and my own 32% figure was measured on the same contaminated query ⇒ **a measurement that decides a rail has to be audited as carefully as the rail.** It also found the handed-name scrub disabling the country rail for **Malaysia** (*Malay* ⊂ *Malaysia*), the fed heading still saying *'Things you saw'* above the task that drops it, and three regressions of mine: S98's identity guard narrowed by an extraction, `awaitQueuedClue` reinstating the whole-job join one level up, and the single-newline tier changing the OPENER's rendering. ⇒ **A relaxation written before anyone counted is not a relaxation** — S79's starves-the-opener with the sign flipped. Writing the degraded-chain test sharpened it further: the country's **name** is withheld because it is *unearned* (a fact about the chain), a demonym and a one-country language because they **resolve** (a fact about the term) — collapsed since S81, and they disagree in exactly one place. Two data faults fell out: **Brazil's first P37 is "Brazilian Sign Language"**, Australia's is *"Australian English"* — `labelAndFirstClaim` takes the first statement, not the principal language. **And making a second rung serve opened a leak the flat queue had been hiding**: a town clue popped at the country rung carries a forbidden set computed where the country was already free, so it can hand over the thing the player is hunting ⇒ `queuedClueHere` matches on the clue's own rung. The country rung's pool is **one item wide and deliberately half-fed** (S76 fed language *and* dish; the dish needs the deferred fetch), so the read decides whether to build the other half. Six existing tests failed on the change and **one new test failed against my own expectation, correctly**. `read_ladder.py` gained the rung split — its partition check would otherwise have printed **"the partition is BROKEN" on a healthy batch**, the S98 blind-instrument lesson with its sign flipped; it still reproduces S97's 19 repeats and S98's 20/25 exactly. **THEN THE BATCH RAN — 11 games, and it answered the question the build was made to ask.** Pre-registered rows: clues served at COUNTRY **0 → 3**, country-rung leaks reaching a player **0** (the hard invariant; two attempts leaked `Québec` and were refused), `ends_clean` **11/11**, opener naming median **2** unchanged, clue wait median **0.0 s**. **The headline is a negative result and it is the useful one: the country clue works ONCE IN THREE.** Subang Jaya's is genuinely good — *"a vendor called out in a soft, rhythmic Malay, using a phrase about 'sambal' and 'kacang tanah'"* — while Quebec City's and St. Christoph's are generic scene-setting that invent a bus number, a woman in a grey coat, red brick and boiled cabbage on an Austrian alpine pass, and **open with the same sentence** (*"The street(s) were lined with narrow alleys…"*). ⇒ **one bare fed fact is not material, and the model fills the gap with invention** — S76's *prose AND grounded is gated on data density, not the prompt*, arriving exactly where it predicted; the country clue is **twice as long** as the town's (median 113 w vs 59) because thinner material makes it longer. S76 fed language **and national dish** and we shipped half deliberately to find out whether half was enough; **it is not**, which earns the deferred upper-rung fetch by measurement rather than assumption. **Four things the read found that the build did not anticipate:** the **grounding gate is wrong at this rung structurally** — St. Christoph's clue USES German (*"Guten Morgen"*) and never writes the word, so `named = 0` and the retry fired, so proxy and goal point opposite ways in 2 of 3 · **the inline degrade still has S97's sticky head** (partition governs only the pre-generated path, so a re-deal served `Highest place on the Arlberg pass` twice) · **Quebec City was fed `English`**, Canada's first P37, in a French-speaking city · **Virgin Gorda's country rung is named `United Kingdom` and scored on `vg`**, carrying Britain's 242,495 km² to scale the bands for a 21 km² island, and it played **0 guesses**. **Coverage is 36% and correct** (3 USA games have no usable P37 at all, 4 have a resolving language) — a dish would improve the games that speak, not how many do. **The opener leak fell 4/10 → 1/11 and the gate did not do it**: it fired once and rescued none, so the drop is the anchor draw and the gate is unproven in both directions. **And the reader was wrong before it was right, again** — its first pass printed *"the partition is BROKEN"* for Quebec City, where the same slice was attempted and **refused twice** for leaking `Québec`: nothing reached a player and the rail was working, it was counting dropped rows ⇒ **a check scoped to the wrong set reports red on a healthy build**, the second instrument correction in two sessions. Read: `docs/test-results/session-99/`.
- [Session 100 — the upper-rung fetch, and the recipe that was not what we thought it was](sessions/session-100-the-upper-rung-fetch.md) — **421 tests green** (was 403); **built, run on device, and read.** **(0) The correction that changed the build before a line of it was written.** The kickoff's frame — carried in CLAUDE.md, in the kickoff, and in two KDoc blocks I wrote at S99 — was *S76 fed the country **language + dish***. Reading `read_clues.py`, the harness that produced that result: its `COUNTRY_READS` feeds **the country's own Wikivoyage article**, Eat / Climate / Talk / Understand, capped `340/220/200/320`, name-stripped, 900 chars, under one prose heading. **The döner kebab and the *Deutsch* came OUT of the prose; nobody handed Bonsai a dish.** "Language + dish" is a description of what the model *wrote*, promoted to a description of what it was *fed*, and carried for two sessions — including into S99's build note, which shipped the country rung *"deliberately half-fed"* against a half that never existed. Two further divergences fell out: **S99's country task added *"about what it was like to be there"***, which the measured task does not have — and S99's read then found its two failures were **generic scene-setting** — and **S99's ban named one altitude where the rail forbids three**. ⇒ **a measured result is the HARNESS, not the sentence someone wrote about it afterwards.** So the session ported the recipe byte-exact rather than assembling the kickoff's typed channels: the prose **subsumes** them (the Talk section IS the language, the Eat section IS the dish) and leaves the semantic choice with the model, while the share-count probe stays where it is load-bearing — on the **rail**, generalised to `statesSharing(property, value)`. **(1) Built.** A **clue-only batch** (`runClueOnlyBatch`, `CLUE_ONLY_SAMPLE`): country + region generations, no opener, no town clues, no guessing — possible only because the upper rungs do not depend on the opener, which is why it must **not** be generalised downward. **Measured 8.1 min for 10 anchors against S99's 60 min for 11 — ~7×.** `UpperRungFetcher`: the `{{IsPartOf}}` walk (a title read off a real article's parent link **cannot** be a disambiguation page) → `Unit (Country)` → `Unit (state)` → bare → search, the walk accepted only when it names the rung's own unit because **the rung wins** — it is what the guess is scored against; a **1,500-char floor on raw sections** that catches thin articles *and* the 3 corpus disambiguation pages with **one guard, two failure modes**; captions kept (S80's strip rule is sub-continent-and-above); the rung-scoped forbidden set applied to **our own input**. The REGION rung serves clues at last (45% of games; S76 called it *the hinge*). Five carried fixes: the **grounding gate becomes a TOWN gate** and `named` is not computed above it — the fed "item" up there is a source article whose name is the answer, so a naming count could only ever reward a leak; **every P37 value read**, each counted, **most-shared wins**, unshared losers joining both rails (Brazil stops being fed *Brazilian Sign Language*); **Virgin Gorda** cross-checked on P297 so a 21 km² island cannot carry Britain's 242,495; the **sticky head** partitioned on what was FED rather than named; `geocode_resolved`. Also **one entity read, many properties** — the country resolve was making three identical `wbgetentities` calls. **(2) The read — 10 anchors, 15 clues, and every pre-registered row moved the right way.** Country coverage **27% → 100%**, region **0 → 5/5**, **0 leaks · 0 drops · 0 retries — every clue passed first attempt**, generic scene-setting 2-of-3 → **0 of 15**, and the material hypothesis held where it was pre-registered to be refutable: **more material made the clue SHORTER, 113 w → 59**, landing on the town's own median. Real clues: *"A 'smashed avo' toast…"* (Australia), *"king crab, known as centolla… the name was derived from Ferdinand Magellan's observation of fires along the coastline"* (Tierra del Fuego — which explains the region's own name **without writing it**). **(3) And then the read found the real problem, which is two findings that are one.** **12 of 15 clues opened on FOOD.** Measured over the batch's 13 units, **Eat is 35% of everything fed and it is fed FIRST** (Argentina 49%, Malaysia 46%); S90 measured position 1–3 named 60% against 11% at 7+. The eat-first order is **S76's own primacy fix**, adopted to stop an image caption buried in Understand hijacking the clue — **it fixed that by making food the hijacker instead**, and was never read as *does food dominate*. And **both USA games opened with the identical sentence** (*"Buffalo wings are served with celery and blue cheese"* — the same sentence S76's own USA cell produced), because one article, one pool, only the seed varies, and ~30% of games are USA. ⇒ **the same defect: we feed a fixed head of a fixed article, so the primacy slot is a constant** — constant in topic across places and constant in wording within a place. **(4) Three defects the fed prose caused.** The per-section caps cut **mid-word** and the model does not treat a fragment as noise — it treats it as a noun and builds a sentence around it: Morocco's Eat ended *"limited to the ha"* and Talk began *"Road sign in Arabic…"*, output *"the **ha Road sign** is used in Arabic, Berber, and French"*; Malaysia got *"Langkawi and **Pe**"* out of *Penang*; D.C. got *"Dupont **C**."* recited verbatim. **4 of 15 — S76's "Wetsuits cuisine" arriving through the CAP rather than the name-strip, and the more common of the two because a cap fires on every section of every article.** Fixed in-session (`capAtSentence`: whole sentences, else the last **word** boundary, never a raw cut) at the honest price of ~25% shorter slices. **It does not fix the caption weld**: `Beavertail with sugar and cinnamon, [[Ottawa]]` has no full stop and runs into the next paragraph, and the model **recited the weld verbatim, printing *Ottawa***, which resolves the country as surely as a demonym. And **`D.C.` is never stripped** — `answerTokens` keeps runs of ≥3 letters, so an abbreviation yields no tokens and the DC region article went in with the answer's name intact, twice; same for `U.S.`/`USA` ⇒ **a rail built on word tokens cannot see an abbreviation**, and the fix is a table, which is curation, so it is a decision not a patch. One more, worth watching because no counter catches it: **a dropped negation turned *"an undeservedly bad reputation"* into *"a reputation for being harsh"***. **(5) The source question (user), which is the real one.** A Wikivoyage **country** article is written for someone who has **already chosen** the destination — its job is *get in, get around, stay safe, sleep, eat*, not to identify the country, because the reader already knows which one it is; hence the fed tail *"Politics and government… 12 regions. Name transcriptions."* **We inherited the source from the TOWN rung, where it is right** (Wikivoyage's listings *are* named things in this town), and nobody asked one rung up ⇒ **a source is not right because it is the one already wired up.** **(6) And the step that was skipped.** Zero-data recall is measured at **TOWN** (S78: fails — Xi'an → the Great Wall, in Beijing) and at **CONTINENT** (S80: fails — stereotype mush) and **never at country or region**, the two rungs this session built, which sit exactly between the two failures; S80's own docstring refused to extrapolate. Its arm B is suggestive — told the real place with no article it wrote *"I walked along the Seine"* for Paris and fish sauce and temple bells for Bangkok, and generic city for Chicago: **true and specific where the place is famous, mush where it is not.** ⇒ close decision (user): **probe recall at country and region before touching the fetch again** — host-side minutes, since the gguf and `llama-server` are both on the machine — because it decides whether the article is **load-bearing** or an **accuracy upgrade**, and if recall works, the food monoculture and the per-country repetition **dissolve without a line of feed-tuning**. The slice rotation that would fix them directly was deliberately **not** done: tuning a feed before knowing whether it is needed is what this session already did once. **Honest register:** I chose to port the recipe because it had a baseline, and that answered *"can we reproduce S76"* rather than *"what is the best country clue"* — I substituted one question for the other and the user named it. `read_ladder.py` learned the mode, learned that a null `named` means *the question does not apply* rather than zero, and **crashed on the first real run** — `GUESSES/GAME` divided by an empty sequence, because for the first time in the project no record in the batch was played. Read: `docs/test-results/session-100/`. Next: [`session-101-kickoff`](../plans/archive/session-101-kickoff.md).

- [Session 101 — what the model knows, and the source we never compared](sessions/session-101-what-the-model-knows.md) — **435 tests green** (was 421); three questions answered because each one made the next askable, and **the rotation has never run on device**. **(1) The recall probe.** Four arms host-side, 250 generations, 4.7 minutes: the unit's name only, anchor-aware with no article, each under two *rails* (the measured task says *"using only the details below"* when there are none — S78 re-pointed rather than deleted that clause, so running both made the choice a measurement instead of a confound), plus the S100 fed slice as a control under two *cuts*. **Zero-data recall fails at country and at region**, and not by interpolating between S78's town (*specific and false*) and S80's continent (*true and useless*): **both failures appear in the same unit, run to run.** Morocco gives the Atlas Mountains in one run and a generic medina in three others; Quebec pulls *Place des Vosges* and the port of *Le Havre* across the Atlantic and makes Montreal the capital twice; the USA becomes *"the state"* with *"a population of 32 million"*; Israel pays in *Israeli pounds*. All 13 units produced a confident falsehood, and the only reliably TRUE cells were the reliably EMPTY ones. **The counters could not have decided it** — arm A's run-to-run overlap (0.04–0.23) and cross-place overlap (0.02–0.06) both sit inside or below the range of the continent arm S80 declared unusable, because low overlap is what mush looks like when the wording moves and the content does not. **Arm B answers a different question** (told the town, it writes a first-person town scene, not a clue) and **its leak counter is structurally blind**: 0/30 picks on chain names while printing the National Mall, the Harbour Bridge, Kuala Lumpur and the Everglades — recall produces LANDMARKS and the rail is built from the CHAIN. Winter Park, Florida came back as an ice rink and children in deep snow. **(2) The slice rotation, unblocked and built** — two dials off one seed (which distinctive section leads × how many sentences in), Understand never in the primacy slot, the seed FNV-1a over the town title so two games in one country differ while a replay reproduces, an offset that refuses rather than thins, and `fed_slice` (the user message verbatim) added at all four record sites. Checked against the batch that showed the problem: the feed's primacy slot diversified completely and the identical USA opening is gone, **but food moved only 11/15 → 9/15**, three of four holdouts reaching past what they were led with — **S100's causal reading was too strong**. One regression, and it is a rail defect rather than a quality one: a caption weld (`brunchesAustralian`) **carries a demonym through the name-strip**, because the strip is boundary-anchored and a weld is the absence of a boundary. **(3) Wikipedia against the incumbent** — three arms, 90 generations, everything held but the source and its order. **A split, and a structural one: Wikivoyage's schema is a TEMPLATE and Wikipedia's is proportional to NOTABILITY**, so Wikipedia wins Canada, Quebec and Australia on facts (*poutine, tourtière, 93%*; *bush tucker, macadamia, kangaroo*) and loses Florida, NSW and Tierra del Fuego by **having no Cuisine section at all** — it thins out exactly where the rung needs help most, and `District of Columbia` redirects onto `Washington, D.C.`, collapsing the region rung onto the answer. **The property that makes it better is the property that makes it leak** (*bordered by Maryland to the north, Virginia to the south*), and it **scrambles parenthetical statistics** into confident wrong numbers. **Do not swap**; the lead is the strongest unfed channel and a hybrid is blocked on the rail, not on plumbing. Food across the three arms — **12/15, 6/15, 0/15** — then corrected the rotation finding: **the model does not prefer food, it takes the DENSEST thing it was given**, and in a Wikivoyage article that is always Eat. **(4) What the session really opened: the leak rail** — three new holes, whose root is that the input strip (token-based, ≥3 letters, minus a GENERIC list that turns *New South Wales* into *New South*) and the output scan (phrase-based, letter lookarounds) are **two matching rules for one policy question**, which is the mistake S81 deleted `detectBareLocationLeak` to avoid, reappeared inside a single rail.

- [Session 102 — the rail and the ceiling, and what enumeration cannot reach](sessions/session-102-the-rail-and-the-ceiling.md) — **442 tests green** (was 435); **two device batches with a build between them**, and the first device run of S101's rotation. **BATCH ONE.** The plumbing worked — rotation fired with Understand never leading, `fed_slice` landed, the new reader rows computed, and the per-country repetition fix was **exercised for the first time** (USA ×3, Australia ×2, all distinct). Then four findings. **The rotation had a CEILING and the batch measured it**: the two Australia clues came from different leaders and said the same things — *25 million · sixth largest · 3,000 hours of sunshine · smashed avo* — and Arches drew `Eat+0`, which IS `ROTATION_OFF`, and returned Buffalo wings verbatim. The arithmetic: per-section caps total **1,080 against a 900 budget**, so every section is fed every game and a leader-only sentence offset was **reordering a fixed set of facts**. **Two leaks the rail could not see** — Hawaii's region clue wrote *"Oahu, the largest island and home to Honolulu"* (and Oahu is not the largest), Hungary's spent half of 81 words on prices in *Ft*; both resolve their unit, neither is in the chain, the rail said 0. And **two defects in one Utah clue**: *"invented by Don Carlos at his Bar-B-Q restaurant **in .**"* plus *"**Public lands map** Dixie is a low-lying area"* — an image caption welded to the next sentence and recited verbatim, the class the reader's own NOTE says it cannot detect, firing on the first batch under that reader. **BUILT.** The rail's root was **two matching rules for one policy question** — a token-based input strip and a phrase-based output scan — which is the mistake S81 deleted `detectBareLocationLeak` to avoid, reappeared inside a single rail. Both halves now share one `leakRegex` and **`LeakPolicyTest` asserts the invariant** (*nothing the strip passes can be flagged by the scan*), so `D.C.`, `New South Wales`→*New South* and the welded demonym close as consequences rather than as patches; a first cut lowercased the pattern but not the haystack, so **`D.C.` survived the very function written to catch it**. The rung's own Wikidata adds **P36 capital** (always forbidden — a capital resolves by definition) and **P38 currency + P5061 symbol + P498 ISO** under S99's shared treatment, so the forint is forbidden while the euro and the Australian dollar stay free; **P47 neighbours deliberately excluded**, because they leaked only in the rejected Wikipedia arm. I nearly rebuilt a Wikidata filter S51 already wrote, because my probe was not replicating the code it probed ⇒ **check the code before fixing the data**. The ceiling fix gives **every section its own window**, seeded from the rotation seed mixed with the section's heading so they slide independently, bounded at three because a Wikivoyage Eat section stops naming dishes well before its end. **BATCH TWO.** Strip defects gone — 0/16 dangling punctuation, 0/16 welds — and no two feeds alike. **And the finding that outranks both fixes: THE CHAIN HOLE CANNOT BE CLOSED BY ENUMERATION.** *Hershey*, *New York*, *the Kaaba* — none a capital, currency or neighbour. The unit's own article names the unit's famous things, and for every class enumerated the article supplies another. Also: **three instrument defects, all mine, all from today** — the weld row over-reported (Roman numerals and quoted phonetics), the rotation warning judges on the leader's window when five decide the slice, and `typedForbidden` never reached the record, so the rail widening is **unverifiable** as well as unexercised. Recitation moved the wrong way (7/15 → 11/16, longest 14w) and length with it (max 81 → 134), plausibly because a window opening mid-section leaves less context — unproven, and pre-registered.

- [Session 103 — the instruments, and the supply that dissolved a cap](sessions/session-103-the-instruments-and-the-supply.md) — **444 tests green** (was 442); **no device, no batch** — three instrument fixes, a fourth found while validating one of them, and both image-channel supply questions answered host-side. **(0) The build did not compile when the session opened.** An uncommitted dependency bump in the working tree — the user's own, made between sessions — took maplibre-compose **0.13.0 → 0.15.0**, which deletes `OrnamentOptions` and renames six `GestureOptions` flags. My first move was to propose reverting it as out-of-brief and the user corrected me: it was work, not stray state, and the response to a deliberate upgrade is to port the code. **The port had a licence in it.** 0.15.0 moved the scale bar, compass, logo and attribution out of `MapOptions` and into a composable `MapOverlay`; `MapOverlay.None` would have compiled, looked right, and **silently dropped the OSM / OpenFreeMap attribution the tiles are served under**. The overlay drawn is `Default` minus the scale bar (off since S62b because its unit follows the device locale while the game speaks km), and S63's six hand-written gesture flags become the one preset that IS that policy, `GestureOptions.RotationLocked`. ⇒ **a dependency bump that only breaks compilation is the easy kind**; this one also moved an obligation from a default into something you have to write down, and the compiler had nothing to say about it. **(1) `typed_forbidden` reaches the record.** S102 fetched each upper rung's P36 capital and P38 currency (+ symbol, + ISO), excised them from the feed, added them to the output scan — and recorded none of it, so *did the rail widening fire* was unanswerable offline; the **third** field this arc has had to add after the fact, after `fed_slice` and `lead_section`. Null now means *the question does not apply* (TOWN has no rung material) and an empty list means *it ran and found nothing* — different facts. **The test is deliberately not a test of this field**: it asserts the whole material→record projection, and every fixture field is now non-default, because at `""`/`0`/`[]` a projection that drops them produces a record indistinguishable from a correct one, which is exactly how this shipped unverifiable. **Three occurrences in one arc is a missing test, not three mistakes.** With the terms on disk beside `fed_slice` both halves become checkable — a typed term must appear in **neither** the feed nor the clue — and the reader's scan is a port of the app's own `leakRegex`, letter lookarounds rather than `\b`, because **a harness must not be weaker than the thing it measures**. **(2) The weld row over-reported, and the kickoff undercounted it.** S102 named two false positives; re-running the detector across S99–S102 found **five** — `II` (*World War II*), `th` (a quoted phonetic), `Te` (*Te Waka-a-Māui*), `Si` (*Wat Si Muang*), `KL` (*KL Sentral*) — plus `kr` and `et`, which are the currency and conjunction classes the word list already holds. Three shape rules replace an enumeration: ALL-UPPERCASE is a numeral or an initialism (every observed truncation is lowercase `ha` or Capitalised `Pe`), quoted is a token being *mentioned*, and Capitalised-followed-by-Capitalised is a name particle. All three **exclude**, so the failure mode is a missed weld rather than a false alarm. Validated in both directions until it fires on exactly the three known truncations and nothing else, 12/12 on direct cases including `a plot of 5 ha`. **(3) The rotation warning judged the wrong key.** It printed *"United States: ⚠ ONLY 2 distinct of 3"* over three different feeds, because it compared `(lead, window)` while S102 gave every section its own window — **a check on the input to a fix, phrased as a check on the fix.** Distinctness now compares `fed_slice`; the batch reads *3 distinct feeds*. **The wrong half was hiding a right one**: Pittsburgh and Chicago drew the same leader, opened on the same source sentence and produced the same falsehood from different feeds, so a leader collision is now its own warning. **(4) A fourth defect, found by reading the flagged contexts by hand** — which is what validating in both directions costs. `New Zealand's` strips to a sentence opening on a stranded **`'s`**, because the phrase ends *before* the apostrophe so the letter lookahead matches and the possessive survives; S102's dangling-punctuation pass is the same defect one character to the left and never reached it. Fixed, and now **counted**: the S102 read's *"must stay 0"* row was a hand-scan of sixteen feeds, and the new STRIP RESIDUE row reproduces it exactly (7/15 fed before the rail fix, 1 reaching a player; 1/16 after) while finding the case the hand-scan missed. **(5) The pin channel's cap dissolves.** [`image-channel`](../plans/image-channel.md)'s own first task, forking the way the doc predicted it might. Its 93%-coverage / median-3 arithmetic counts **every fed pin**; the S93 amendment keys images on what the opener **NAMED**. Over 390 recorded openers (S83–S99): median named pins **1**, mean images per game **0.98**, distribution `0:172 · 1:102 · 2:76 · 3:33 · 4:6 · 5:1` ⇒ **44% of games can serve no image and only 30% could serve two or more.** In the doc's own words, *"if named supply is around 1, there is no cap to design."* The fallback is the design problem, the 5% edge case is a 44% common case, and the honest description of the channel becomes *"sometimes upgrade the town photo to a named-stop photo"*. **Supply is lost at the NAMING step, not at Wikidata** — 267/289 named QIDs (92%) carry a P18 — so the lever, if a cap is ever wanted back, is where pins sit in the feed (primacy: 60% named at position 1–3 against 11% at 7+), which is a change to the opener S92 declared finished, i.e. a decision. The port was checked before its numbers were used: `named_in_opener` reproduces the app's recorded `pick_key.named` **390/390**, printed at the top of the read rather than the bottom. **(6) The unit channel has supply, and it reaches the units that say nothing.** Over the **32 admin-1 units this corpus actually draws**: **P41 flag 29/31 (94%)**, non-US **11/13 (85%)**, any of flag/arms/seal 30/31. The denominator is the corpus on purpose and it cuts both ways — 56% are US states, whose flags are universal, hence the non-US column beside every figure. **The cross-tab the channel was proposed on lands**: all four of S100's five arrow-only units identifiable by name — *Washington*, *Victoria*, *New York*, *Novgorod Oblast* — have a flag, so it can speak exactly where the text rung cannot. Two hedges: the figures are a **floor**, because the probe resolves by NAME while the app can take the QID from the article's sitelink (*Tierra del Fuego* label-matches an archipelago and a territory, neither the province — the S100 disambiguation class again) ⇒ **build on the QID, never the label**; and the hole is **projected, not observed** — since the region rung gained a voice at S100, 16 region rungs spoke and **0** stayed silent, because the thin units have not been drawn. **Honest register: my own probe had the session's defect twice.** Its first run reported *"Minas Gerais (Q39109, Q39109)"* as ambiguous **between an item and itself** — a SPARQL row is one combination of the OPTIONALs, so an item with two flags answers twice — dropping two units out of the denominator because the instrument reported its own shape as a finding; and its first arrow-only row read **16 spoke / 40 silent**, a 71% silence rate that is entirely an artefact of pooling builds from before the region rung had a voice. ⇒ **four defects fixed, three of them mine from one session, and the fourth found by checking one of the three** — the pattern is that a fix and the instrument that reads it get written in the same sitting, so nothing independent ever looks at the instrument. **Leak by fame deliberately not opened** (S104's, or in front of it). Read: [`session-103/image-supply`](../test-results/session-103/image-supply/read.md). Next: [`session-104-kickoff`](../plans/archive/session-104-kickoff.md).
- [Session 104 — the port that compiled, and the route that died](sessions/session-104-the-port-that-compiled.md) — **449 tests green** (was 444); **the batch did not run.** S104's job was to play a game — nobody had since S100 — and it never got there, because S103's map port, committed as *"compile-verified only; no device ran this session"*, was hiding **two fatal crashes**. **(0) A correction first, which unblocked the session before it started.** CLAUDE.md said *"No device, no batch"* and the kickoff said the batch runs *"on device"*; only an emulator was attached, so the session opened believing it was gated on hardware. Checked rather than assumed: all 30 records of the last three batches carry `('Google sdk_gphone16k_arm64', 'CPU')` — **the emulator IS the platform of record** and has been since at least S100. The original sentence was true (S103 ran no batch) but it was a fact about one session written where a standing condition goes ⇒ **a status line about one session becomes a constraint when it is read in the next.** **(1) The renderer was never in the APK.** First map composition: `UnsatisfiedLinkError: dlopen failed: library "libmaplibre-native-c.so" not found: needed by libjniMaplibreNativeC.so`. Tracing it — the `maplibre-native-ffi-android` AAR ships **only** the JavaCPP shim, its module metadata declares nothing that could supply the renderer, and Maven Central carries separate `-runtime-opengl-*` / `-runtime-vulkan-*` / `-runtime-metal-*` artifacts — **0.15.0 did not just move the ornaments, it split the render backend out of the library**, and the library's own getting-started page says so: *"Alongside the library, add a runtime for one render backend."* The 13 MB `libmaplibre-native-c.so` lives there. Fixed with `runtimeOnly(maplibre-compose-runtime-opengl-android)` — OpenGL rather than the docs' Vulkan example, because minSdk is 24, the bench is an emulator and MapLibre's Android renderer has always been GL. **S103 could not have caught this by compiling**: the dependency is `runtimeOnly` *by nature* — nothing references it from Kotlin, its entire job is to put an `.so` in the APK, so there is no call site for a compiler to fail to resolve. **(2) Then a pane resize killed it, and the memory was not ours.** `OutOfMemoryError: physicalBytes (838M) > maxPhysicalBytes (768M)` at `MlnFfiMapSession.retargetBorrowedTexture`. From `Pointer.java`: JavaCPP caps the **whole process's** physical memory at `maxBytes + 3 * Runtime.maxMemory()`, and the emulator's 192 MB heap growth limit makes that 192+576 = **768 MB**, exactly the number in the trace. That heuristic assumes a process's native memory is essentially JavaCPP's own allocations; **in this app it is not** — the Bonsai GGUF is **572 MB** resident, allocated by llama.cpp, and JavaCPP never touched a byte of it, so the model alone is ~75% of a cap it is not accounted in and the first texture retarget tips the total past it, on a device with **3.9 GB available**. `maxPhysicalBytes > 0` gates the check, so 0 disables it; `maxBytes` stays because that one bounds JavaCPP's *own* allocations and is real. The user's detail — *"user action was pulling the map down to increase size"* — is what made it diagnosable in one pass, and the user's own re-test is what verified it, since a scripted swipe of mine missed the divider entirely and would have "passed" without exercising anything. ⇒ **the corollary to S103's own rule**: a dependency bump that only breaks compilation is the easy kind, and **the parts that break NOTHING at compile time are the ones that take the app down** — a `runtimeOnly` artifact has no call site, a memory heuristic has no type, and a port marked *compile-verified* was verified against the one class of failure that could not occur. **(3) The scale bar, reversed the other way.** S62b drew our own always-km bar because the library's follows the device locale while the game spoke km; the user's call was to use the library's and **make the game speak the device's unit** so the two agree. The rule is the **library's** rule, mirrored from its own sources because *"so they match"* is only true if we compute the same answer — ICU measurement system on API 28+, its region lists below (minSdk 24), and **`UK` maps to miles**, the case intuition gets wrong. Only the two player-facing strings moved: the question *does the reader depend on this?* was checked against a real record first (`read_ladder.py` parses `text` and reads `band[2]` as the distance; the record holds `pin(7.1973,149.8681) FROZEN 12000km`, built separately from the chat line), so **records, scoring, bands and `MAX_FRAME_EDGE_KM` stay km** — a locale-varying record would make the instrument depend on a device setting. Attribution collapsed to its **ⓘ**, which is compliant: OSM/OpenMapTiles require attribution *present and reachable*, not permanently expanded, and tap-to-open is what MapLibre and Mapbox both ship. **(4) Leak by fame — the link route is dead.** The kickoff puts one question ahead of every threshold argument, and the answer is **1 entity-linked · 1 media-embed · 5 bare**. The ratio is not the finding: *Hershey* carries **both forms in one sentence** (`'''Hershey's Chocolate''' — … the eponymous town of [[Hershey]]`), so a link rail strips the citation and leaves the **bolded, line-leading** leak — exactly what the 1-bit vivid-detail hijack says the model reaches for. **Not partial coverage; perverse on the one case that has both** ⇒ the cheapest of the four options is out. Two caveats the probe reports rather than hides: **its own first read was wrong in the direction that keeps a dead option alive** (a `[[File:…]]` caption scored as a linked occurrence of *New York* — the **fifth** reader defect of the S102–S104 run, again caught by hand-reading the output), and **two of four cases cannot be scored at all** because the articles moved within eight days, with *New York* now spread across ~32 sections of the US article ⇒ **the source moves under any rail tuned to it**. Next: [`session-105-kickoff`](../plans/archive/session-105-kickoff.md).
- [Session 105 — The pick that was a position](sessions/session-105-the-pick-that-was-a-position.md) — rail widening fires at last (Hungary) and clue latency lands at 0.0 s; leak-by-fame CLOSES as accepted (sitelinks cannot separate *Procambarus clarkii* from The Hershey Company, both 32); a model-picks-the-clue arm looked like 22/22 beating our ranking and the shuffle control proved it was **list position** — do not pay a model to choose from a list; the ranking fix it found by accident ships (distance band, not fame).

## S106 — the playtest that paid for itself in one game (2026-09-01)

Scheduled to build the image channel. Played two games first, because the kickoff insisted playing was
an *input* to that build rather than a chore, and never got to the images — the two games produced
three defects that had been costing real players real games while five sessions of clue-only batches
reported clean. **Nobody had played since S100.**

The shape of the session is the argument for playing. Every one of the user's three complaints —
*"the clues don't help"*, *"re-orientate the map for them"*, *"fed the answer? or was just plain
confusing"* — turned out to have an exact mechanism sitting in the record, and two of the three were
invisible to every counter the reader prints. The map bug does not appear in any text row at all; the
`San Francisco Opera` leak appears as a clue the scan marked **clean**, correctly and by design.

The third is the one worth remembering. `The Appalachian Mountains in Georgia` is an image caption in
the United States article that welded onto the next paragraph, and the model made it the subject of a
sentence about the country's climate — so a player hunting San Francisco was handed **invented
geography naming the wrong state**. That class has been the top carried item since S101 and had never
been seen reaching a player. Fixing it needed the parse to change *before* the generic wikilink rules,
because those consume the `]]` that marks where a caption ends: after that point nothing downstream
can tell where the caption was. That is what "needs a raw-section extractor" had meant all along.

Two methodological notes, both of which cost something.

The first: a pre-registered check that **could not have failed**. The blast-radius argument for fixing
this in shared parsing rested on *108 recorded openers were fed the literal token `thumb|`* — a correct
count over the whole corpus, and entirely sessions 40–56. Every session from 83 on is zero, because
the opener stopped feeding raw article prose. The verification row came back 0, and so did the previous
session's batch. What actually stood up was a controlled comparison: the identical caption from the
identical section, no longer the sentence's subject.

The second, from the user, and it stopped a change already committed: **do not make changes on one
finding — there are too many possible outcomes for that.** The batch found that terminating a caption
does not make it prose (`Cepelinai or "Zeppelins"` became *"the local airship, used for transport"*; it
is a potato dumpling) — 2 confabulations in 4 caption-fed clues. Real, and n=4. The drop is built,
unit-tested and switched off, and a second batch exists to decide it because the revert was source-only
and never installed. Worth writing down what the rule does *not* cover: a user request is not a
finding, and neither is a structural count, or the map fix and the weld fix would both have been
blocked by it.

And one probe that changed a decision by being run at the right constant. Two refusals survived the
scripted-miss fix, and the obvious next move was to narrow the bearing spread. Measured at the distance
the script actually uses — 200 km, not the 595 km a first pass assumed — *every* spread from −36° to
+36° lands in Ontario, **including 0°**: due west of Letchworth is the north shore of Lake Erie. Aiming
at a centroid is not a proof of staying inside a non-convex unit. No change made. The first pass
reported every spread safe, which is precisely the answer that stops you looking.

**The value template, and why it could ship on the day it was found.** The second batch's human read
turned up something bigger than the caption question it was run to settle. `RE_TEMPLATE_FLAT` deleted
every `{{…}}`, which is right for `{{isbn}}` and `{{see also}}` and wrong for `{{f|100}}` — so the US
article's *"Temperatures over `{{f|100}}` sometimes invade the Midwest… records as high as
`{{f|115}}`"* reached the model as a sentence with its frame intact and its numbers gone, and the clue
supplied *"exceeding 90°F"*, *"105°F or higher"*, *"120°F"*. None of them in the article. It is the
caption lesson in a second costume: the model does not read a gap as absence, it reads it as something
to supply.

This one shipped the same day it was found, which is worth explaining given the rule that stopped the
caption drop. It is a **structural count**, not a behaviour generalised from a handful of observations
— 199 of 387 templates deleted from the fed sections of 40 articles carry a number, `{{c}}` ×56 and
`{{f}}` ×44 being half. The load-bearing part of the fix is what it does *not* do: the real templates
render both units (`{{c|20}}` is `20 °C (68 °F)`), and this same batch produced *"evenings remained
cool and fell between 20°C and 68°F"* — one temperature read as a range. Rendering the conversion would
have fixed a confabulation by supplying a different one, so we emit the primary value and stop.
Currency was excluded on purpose and said out loud rather than quietly included: S102 measured a clue
spending half its words on a forint price list.

**And the context budget, which four sessions had deferred.** It stood at 69.9 KB against a ~40 KB
target, and this session was responsible for 11 KB of that before it did anything about it. S103's
closing note had already named the shape of the answer — the next cut is *a decision about what stops
being loaded*, not another prune — and the reason that matters is that pruning demonstrably does not
hold: S95 took it to 40 and it was 47 by S97, 50 by S98.

So four categories came out: a close checklist whose every instruction fires once per session at the
end, a plans lookup table, the tools list's caveats (already in `tools.md`), and a *Next session brief*
that restated an auto-loaded kickoff — CLAUDE.md's own duplication test, failed by this session earlier
in the same day. The largest single lever was not a deletion at all: 83 standing rules had drifted to a
242-byte mean against a stated convention of *one line and a session citation*, so compressing them was
enforcement rather than a cut, made safe by the trigger/evidence split S103 had already built. 69.9 →
42.2 KB, with 71 of 72 triggers verified still present, and nothing archived by surface — S103's audit
had shown that category was nearly empty and archiving by it would have unloaded live lessons.

---

## S107 — the rows that said clean

The session was meant to be one batch and then the images. The batch did its job on the first try:
S106's value-template fix had shipped unread, and the draw handed back **four independent games
carrying the exact sentence that had failed** — *"Temperatures over `{{f|100}}` sometimes invade the
Midwest and Great Plains, with all time records as high as `{{f|115}}`"*. At S106 those holes produced
invented *90 °F, 105 °F, 120 °F*; now all four clues state the fed figures. That is a verification, and
it is worth being clear about why: the invented-figure counter on its own sits at p ≈ 0.09 and proves
nothing. What proves it is four controlled recurrences of the originating sentence, which nobody
designed — it is the United States article being drawn four times in thirty.

Then the instruments fell over, three times, and that is what the session is actually about.

**The first one had been wrong for four sessions.** `STRIP RESIDUE` reported *"none on either side —
every excision closed up after itself"* on batch after batch, and the real rate is 30–45% of feeds. Its
two shapes both require the excision to have left the whitespace behind — a dangling ` .`, a spaced
`'s` — and where the space collapsed with the noun, the scaffolding stands flush against its
punctuation or its verb and nothing matches. It was found by hand, off the one clue that reached a
player: *"At the federal level, and English are the official languages of, serves as the lingua franca
of."*

The uncomfortable part is that S102's own fix is inside the mechanism. `ORPHAN_PUNCT` turns
*"a restaurant in ."* into *"a restaurant in."* — it removed the visible artefact and left the broken
sentence, which now reads as finished. The residue did not stop at S102; it stopped looking like
residue, and every row we have pointed at since has been counting the wrong thing. So the fix this
session is not more tidying: a sentence the excision left headless is **dropped**, refusing rather than
thinning on the threshold `sliceWindow` already uses. Feed-side residue went 47% → 8%, the three
survivors are the guard doing its job, and the cost I predicted in the commit message did not happen —
median fed body across four batches is 732, 707, 743, 726 characters, because `capAtSentence` refills
from a budget that was over-subscribed anyway.

**The second instrument lesson is about baselines.** The kickoff pre-registered recitation against
*16/39 (41%), longest 11w* and called it the counter most likely to move, since the template fix hands
the model quotable digits. That baseline is all-rungs. A clue-only batch generates COUNTRY and REGION
only, and on those rungs the pre-fix rate is **25/42 (60%), longest 18w**. Measured against the right
denominator the arm never moved: 58%, 45%, 57%, 53%. This is S98's rule — *when an architecture changes
what gets counted, the denominator moves silently* — firing on the baseline rather than on the result,
which is a place nobody had thought to look.

The same shape caught me again on clue length. After one arm batch I reported COUNTRY clues getting
longer, 58 → 67, and flagged it as the S99 axis. Against all five pre-clause batches the between-draw
spread is 58–75, and two batches later the arm came in at 60 with REGION at 47 — the bottom of both
bands. There was no effect. I had compared against the lowest of five draws, which is exactly what the
workflow rule about between-draw variance exists to stop, and it took two more batches to undo.

**The third is about an instrument built in the same sitting as its fix.** The misattribution audit
column exists because Toronto's clue — *"The country has an average summer temperature of 12 °C"*, from
**Iqaluit's** July maximum — is green on recitation, green on the leak scan and green on the figure
grep. Three green rows on a false clue, in a game answered by Toronto. The first draft of the column
anchored on a shared word run between clue and feed; it raised ten false positives in thirteen and
missed Toronto outright, because the model paraphrased and shared no n-gram. Re-keyed on the figure,
which survives paraphrase, it works — and it still raised a false positive on every single batch it
ran on, always the same shape, a capitalised word opening a sentence that is not a place:
`Archaeological`, `Nation-wide`, `These`, `Around`. Four patches, four recurrences. The honest close is
not a fifth stoplist entry but a line in `tools.md` saying the flags are a shortlist to hand-read.

**What shipped besides the drop.** A scope clause on the two upper-rung tasks, on four sightings across
three batches of a place's statistic being handed to the unit. It went in the task rather than the rail
because `Iqaluit` was never forbidden in that game — the model could have named it and chose the unit
instead — and because *one northern town's July maximum is 12 °C* is good clue material. Two batches
later the numeric row is clean across 23 opportunities and the human read still finds the mechanism
firing, so it is kept as costing nothing and proving nothing.

And, last and with a batch of its own, the sentence splitter. `RUNG_SENTENCE_RE` was `[^.!?]*[.!?]+`,
so `the U.S.` ended a sentence, `capAtSentence` cut there, and the fragment *"In addition to
independent restaurants, the U.S."* went into a feed. The model does not read a fragment as noise; it
reads it as a noun. What it wrote was *"The city has over 150 restaurants that serve food from at least
100 different countries"*, plus four invented temperatures, from a feed that contained no digits at
all. The repo already knew this class from the other end — `leakRegex` uses letter lookarounds rather
than `\b` because a word-boundary rail is blind to every dotted abbreviation, which is S102 fixing
`D.C.` in the leak rail. The same character, one layer down, never fixed. Its verification batch held
the denominator: ten of forty-four feeds carry an abbreviation, the same rate as always, and none of
them truncated.

**Two things the counters cannot see, found by reading clues.** The clue sometimes narrates Pip — *"Pip
found himself at a small seaside tavern… a local man handed him a smoked salmon fillet and said, 'This
is the best we have'"* — an invented person and invented dialogue against a task that forbids both. And
it sometimes picks the wrong unit noun: *"The city has a diverse population, with over 340 million
people."* Mechanism (b)'s mirror image, and a one-word error that makes the whole sentence absurd.

The image channel slipped a fourth session. That was decided out loud twice, and it is the first item
of the next one.

---

## S108 — the channel, and the key (2026-09-02)

The image channel had slipped four sessions, each time for a defensible reason, and the cumulative
result was that the only unbuilt *channel* in the game had never been tried. It got built this time,
and it worked. What is worth writing down is not that, though — it is the two ways the session found
out that a number it was standing on had been measured for a different question.

**The first one nearly put a swastika in the game.** S103 had answered *do these units have flags* —
94% at admin-1 — and the answer is correct. It was obtained with `wdt:P41`, which is Wikidata's
*truthy* predicate: it collapses rank and qualifiers and hands back one row per value. That is exactly
what you want for a coverage count and exactly what you must not build a **selection** on. Germany's
item carries seven P41 statements. One is `preferred` and is the current flag; the other six carry
P582, an end time, and one of them is `Flag of Germany (1935-1945).svg`.

So before writing the picker I measured the pick, over the eighty-six corpus units that resolve.
Three of them get a different answer from a first-statement read than from a rank-and-history filter,
and one of the three is the **United States, the most-drawn unit in the corpus at ninety-eight games**,
whose first statement is the forty-nine-star flag of 1959. A third of the bench's games would have
flown the wrong flag, on a number nobody had reason to doubt. The filter that fixes it was already in
the file — `SUBNATIONAL_QUALIFIERS`, written for the official-language rail at S51 — because *a former
flag is a former value* is the same fact P582 already encodes for a former language.

**The second one is quieter and, I think, the more useful lesson.** The channel's whole silent-failure
risk turned out to be a query parameter. Most flags on Commons are SVG; Coil has no SVG decoder wired
up; `Special:FilePath` serves the original bytes unless you ask it for a width, in which case it
rasterises. Get that wrong and the bubble renders empty, the error goes to a log nobody reads, and
**every single text counter reports a clean pass** — because recitation, welds, residue, the leak scan
and the word count all take a string, and this channel has none. That property is why the reader's
image rows are branched out at the very top of the clue loop, before `clue_rungs` and before anything
appends to `clues_served`. Dropped in with the others an image row does both available harms at once:
it gets counted by instruments that cannot see it, and it drags the text channel's denominators —
recitation would have read 22/84 instead of 22/42.

Reading the code to decide placement turned up something the kickoff did not know. It had asked for
the flag *"instead of the text clue some of the time"*, and it turns out **an upper rung serves at most
one clue**: `buildUpperRungCluePool` returns one pool and then refuses to regenerate, so a rung with
three guesses in it speaks once and is silent for the other two misses. There was nothing to displace.
The rule that shipped is the plan's own two recommended shapes unioned — the image is the rung's first
and only clue where the article was too thin to speak, and its second where the article spoke — and it
is one line, because the per-rung queue is a FIFO. Later, pricing the town rung, the same reading
produced the correction: there are **two** servable slots per rung, not three, because on the third
miss `resolveGuess` reveals and advances *before* it serves. So the flag's entire value window is the
rung's last guess. It either turns a guess that was one miss from concession into an **earned**
advance, or it changes nothing at all, because the rung was about to be given away regardless.

**The batch said the channel works and its founding argument has never been tested.** Forty-two upper
rungs across thirty games, forty-two flags, pick unique in every one, and the text channel completely
undisturbed. And **zero of the forty-two rungs were silent**. The case for building this thing was that
it speaks where the rung says nothing — S100's five-of-twenty-seven thin admin-1 units — and not one
of those units was drawn. So what the channel actually did, forty-two times out of forty-two, was add
the highest-resolution clue in the game to a rung that already had something to say, which is the
*resolves it too fast* risk with nothing diluting it. That remains the open question and it needs a
player.

It got one, briefly. Two played games cleared the country in fewer than two misses and saw no flag at
all; the third deliberately missed twice, the Australian flag rendered two seconds later, and the next
guess earned the rung. n=1 with a player who already knew the answer, so what is confirmed is the
mechanics — fetch, queue, serve at the second miss, rasterise, render — not that a flag teaches
anybody anything.

**Then a question found a bug in what had shipped that morning.** *What about other images, not
flags?* Answering it properly meant enumerating every image-valued property on the corpus's unit
entities **by datatype** rather than by has-a-value, and that is when P237 fell over: it is
`wikibase-item` in sixty-two of sixty-two cases. Germany's is Q133018, an item *describing* the seal
rather than a file. The degrade chain I had shipped as `P41 → P94 → P237` was two rungs wearing three,
and the batch could not possibly have caught it, because all forty-two units answered on P41 and the
fallback was never exercised. S106's rule — check a control is exercised before reading it — has a
second edge here: an unexercised control can be not merely unproven but *impossible*, and only the
datatype tells you which. The replacement, P158, rescues **zero** units, because P94 already reaches
everything it would; it is a rung that *can* fire replacing one that cannot, and the doc says so
rather than showing a green forty-two out of forty-two.

The same enumeration disqualified most of the alternatives on structural grounds rather than taste.
Locator maps, relief maps, satellite imagery and nighttime views are all the unit's **outline** —
not leak-by-fame, which we accept, but the answer drawn as a diagram. P1766, *place name sign*, is a
photograph of a sign bearing the name, which is the exact opposite of derive-don't-hand. What survives
is **P948, page banner, at a hundred per cent of both country and region**: a wide characteristic
photo — Thailand's is Railay Beach, limestone karst and longtail boats — and it is a different kind of
clue from a flag in precisely the way this batch exposed. A flag is knowledge-gated; you know it or
you don't, and Iowa's would not have saved the player who quit at S106. A banner is **derivable**. It
is unbuilt, on one finding, pre-registered as an arm.

**And then the key moved.** The user settled two things: the opener image stays, because it breaks up
a four-hundred-token wall of prose and nothing else is doing that job — which rejects the inversion
the plan doc had been proposing since S91 — and the new imagery goes on the **town** rung, blurred to
reveal. The moment the surface moved, the number moved with it. S103's *mean 0.98, forty-four per cent
of games with nothing* is keyed on what the **opener named**, because at S93 the image was going in the
opener; it is right about the opener and wrong here. Keyed on what a **town clue is fed** the same
measurement gives **2.45 and twenty per cent**, and the difference is structural rather than a kinder
draw. A clue is dealt menu listings as well as pins, and a `Listing` carries a `wikidata` id — a
quarter of the fed items, invisible to a pin-only count. And a clue is dealt the **complement** of what
the opener named, because `dealTownCluePools` partitions away from what the opener spent. The old
figure subtracted twice. Three supply numbers are now in circulation, all three correct, all three
subsets of one pool selected by wherever the image was going to be shown at the time; they live in one
table with their keying beside them so this does not happen a fourth time.

**The user's reframe is the part I would keep if I kept one sentence.** *If a clue comes with an image
we ship it — isn't that the natural connection between image and activity we were hoping the model
would make, given for free?* The image is a **property of a fed item**, not a channel with a selection
problem. The clue is written about fed items, so *does the image relate to the content* — the Test-2
item this entire plan doc grew out of — is satisfied by construction rather than by a rule. That
dissolves three open questions in one move: which pins get an image (no selection exists), the two-to-
three cap (the rung serves two clues, so the ceiling is already two), and the zero-image fallback (the
clue is text, exactly as today).

The one real choice left is which fed item, and splitting it changed the answer. A clue is dealt two
items and writes about one. Fifty per cent name an item that has an image. Eight per cent name
**nothing** the string test can see — which is not a failure but `namedInOpener` being a string test,
the same thing S99 measured when St. Christoph's clue *used* German without ever writing the word.
Five per cent name the **other** item, and that is the only true mismatch. So the rule is *the named
item's image, or the fed item's if the clue named nothing*: fifty-nine per cent coverage with zero
mismatches, against sixty-five and fifteen for keying on fed alone.

Two things closed on the way. There is no headroom left in Wikidata — every other image-valued
property on those two hundred and twenty-six items moves supply from 2.45 to 2.46, because they all
sit on items that already have P18. And Commons geosearch, which has real supply (seventy per cent of
the QID-less listings carry coordinates, and two thirds of those have a photo within two hundred and
fifty metres), returns *what is near the point* rather than *what the thing looks like*: KitTea Cat
Lounge comes back as a photograph of bread. Paired with a clue naming the venue that is a mismatch
**we** manufactured, on our side of the line, and no rail of ours would flag it. A town-level channel,
not an item-level one.

Last, a trap worth carrying: `Modifier.blur` is API 31+ and this app's `minSdk` is 24, where it is a
**silent no-op that renders the sharp photograph**. Asking Commons for `?width=40` instead costs 837
bytes, reads as exactly the heavy blur the plan asks for — biome, palette, built-versus-wild — and has
the property the plan had conceded away: the sharp bytes are genuinely not on the device until the
player asks for them.

---

## S109 — the common noun

The town image was built first and its first item was the one that fails silently. `RevealedClue`'s
contract had been *exactly one of text or image* since S62, and the chat projection tested for the
image **first** — so a clue carrying both would have rendered the photograph and dropped the words,
with the text still sitting on the record where every counter reads it. Only a player looking at the
screen would ever have known. The same coincidence lived in the reveal lead-in, which asked *is there
no image* when it meant *is there text*, and would have stripped the lead-in from precisely the clues
with the most to go on.

Keying it took nothing new. `namedInOpener` has run at the town rung since S100 for the grounding gate
and has always thrown away *which* items it matched; keeping that list is the whole change. The
identity rides on `ClueItem` — a pin's QID from S89, and a listing's `wikidata` from S81, a field
parsed and recorded for twenty-eight sessions and read by nothing at all. It answered six of the
thirteen pictures the batch served.

Then the batch, and the supply figure landed exactly on the projection: thirteen of twenty-two served
town clues arrived with a picture, fifty-nine per cent against a predicted fifty-nine. What did not
land was the row the plan had pre-registered at zero. The rule serves the named item's picture, or —
when the clue named nothing — the item it was fed, and the plan justified that second branch by saying
no mismatch is possible because there is no other item it wrote about instead. That sentence is true
only when there is no other item, and the code applied the branch at any pool size. Figueres was
handed a basilica and a typewriter museum, wrote about *"the museum"*, and was served the basilica.
Oakland was handed San Francisco Bay and a redwood park, wrote about the trail and the redwood trees,
and was served the bay.

The mechanism is a common noun. `namedInOpener` matches names, so a clue describing its subject as
*"the museum"* scores zero, and reading that zero as *wrote about nothing in particular* substitutes
one question for another. Case C arriving through case B's door, on the one rule chosen to close it.
The probe had measured case B's frequency correctly and assumed its safety — frequency was computable
from the records and safety was not, and nothing marked the difference. Sixty-four of two hundred and
sixty-eight served town clues named nothing, and thirty-three of those were fed exactly one item,
which is where the argument is literally true; the branch is now restricted to that, which keeps about
half of it and makes the code do what its own sentence said.

The other half of the session went looking at the ceiling. Gemini Nano through ML Kit's Prompt API and
Apple's Foundation Models are both real surfaces now, and three of the four objections raised against
them before anyone read the documentation were simply wrong: seed is exposed and documented as giving
deterministic results, system instructions exist on both, and the opener — the largest prompt this app
sends, at a measured median of fifteen hundred tokens against a four-thousand-token budget — uses half
the room. What survives is different in kind. A model the operating system keeps current is a model
that moves underneath a baseline, and every number this bench carries between sessions assumes a fixed
generator. Apple's guardrail cannot be turned off and is reported to fire on ordinary material, which
lands on the opener, the one surface with no fallback.

And the hardware problem turned out to be ours. The emulator has no AICore, and one thousand one
hundred and fifty-eight of the twelve hundred and fifty-six recorded games are on it. The same table
re-read a number quoted into this session's own design conversation: the two hundred and seventy-three
seconds per run that the backfill arithmetic rests on is an emulator-CPU figure, and there is no
device-GPU cost-per-run number anywhere in the corpus. The question *can generation keep up with a
player* was being argued on the slowest hardware we own.

Last, the thing a player would have noticed before any of it. Rome/Vatican took fourteen pin refusals
and ended in a give-up, because once the country rung is established the map constraint refuses every
pin outside it and the country is half a square kilometre. Every guess in Rome came back as Lazio,
Italy, outside country. The carried overseas-answer class inverted: an enclave small enough that the
ladder's own constraint makes the game unwinnable.

---

## S110 — the capability check

The first branch session, and it began with one command against a phone. Plug in the OnePlus, ask
whether AICore is there, and the session forks. AICore was there. Not merely installed: enabled,
updated to a July build, declaring a system feature naming this exact silicon — `AICORE_QC_SM8650` —
with its bind permission open to any ordinary app and a locked bootloader satisfying the one exclusion
the documentation named. Every check the kickoff had written passed. So the arm got built.

Before that, though, the phone was doing something more useful, and it produced the session's real
result. There has never been a device-GPU cost-per-run figure in this repository. Every timing the
bench carries was measured on an emulator, and the run-store design — pre-generate games overnight,
backfill as the player works through them — rests entirely on one of those numbers. Two hundred and
seventy-three seconds per run. The user ran the ten-game ladder batch on the handset instead, and the
median came back at a hundred and twenty seconds.

The comparison that matters is not against the two hundred and seventy-three. That figure is a median
over seventy-five games spanning many sessions and many architectures, and this repository already
knows what to do with such a number: break it down by session, because a corpus-wide count can
describe a dead architecture. S109's own ten-game ladder batch, same code, same instrument, ran at
three hundred and fifty seconds. So the honest speedup is 2.92×, and the backfill argument had been
conservative in two directions at once — measured on the slowest hardware we own, and against a
corpus median below what the current architecture actually runs at. A daily game is two minutes of
decode, not five.

Two things corroborate it independently. S74 measured the Adreno tier at 15.14 tokens per second
against 5.27 on CPU, a ratio of 2.87, by a completely different instrument three sessions earlier;
the two agree to within two percent. And the tail collapses. The emulator's worst game took
twenty-four minutes — Rome and the Vatican, fourteen pin refusals and a give-up — where the device's
worst took four.

The phone is the user's own, not a bench device, and that turned out to be a measurable condition
rather than a courtesy. By the end of the batch it had reached thermal status three, severe, the
platform doing everything it can to shed power. The throughput held anyway: the first five games ran
at a hundred and sixteen seconds and the last five at a hundred and twenty-four, a seven percent
drift, with the ninth game faster than the first. So the figure stands for a twenty-minute run and
for nothing longer, which matters because the thing the run store would actually depend on is an
overnight one.

Then the arm. A second narrator behind the seam S75 built for exactly this, a switchable delegate so
both generators go through the same ladder button rather than through two builds that would differ by
everything, a probe for the two rows S109 pre-registered, and a version field on the record. That
last one was not tidying. The record's model name was a constant and its path a constructor
parameter, chosen when there was only one narrator, so a game generated by Gemini Nano would have
been written down as Bonsai 4B Q1_0 — the arm silently mislabelled in the one field a reader would
trust to tell the two apart.

The arm compiled, and compiling was itself a finding. The published documentation describes a newer
artifact than the released one. There is no system-instruction channel in 1.0.0-beta2 at all: the
class the docs show does not exist, the builder takes a single text part, and S109's read had
recorded the opposite — that our clue system prompt had somewhere to go. It does not. It would have
to be concatenated into the one prompt, where Bonsai gets a real system role through llama.cpp's chat
template, and that is a structural difference between the arms rather than a formatting one. Nor is
there a thinking flag. Nor, more consequentially, is there a safety value among the finish reasons —
they are stop, max tokens, and other — so a guardrail refusal is not directly observable and the
refusal row S109 pre-registered needs a proxy rather than a field. And among the error codes sit two
that land on the main line rather than this branch: background use blocked, and per-app battery use
quota exceeded. The run store's whole feasibility argument is that a phone does this overnight on
charge without noticing. The platform API has explicit refusals for exactly that, which makes the
backfill argument Bonsai-only until someone measures it.

Then the probe ran, and the answer was that none of it matters on this handset. Error 606,
feature not found, feature 636 is not available. AICore had started, bound, and answered — the
failure was that the Prompt API feature is not provisioned here. The OnePlus 12 is not on Google's
supported-device list, which carries Pixel, Samsung, Honor, POCO, and OPPO's Find and Reno lines.
OPPO is on it. OnePlus, the same parent company, is not.

That is the session's method finding, and it is worth more than the negative result. Step zero was a
two-way fork and the device is in a third state neither branch covers: present in every sense a
package can be present, and incapable. Every check passed and none of them was a capability check.
Only a runtime call distinguishes the two, and this one does not even answer politely — the documented
four-state status enum has no value for present-but-not-provisioned, so that state arrives as a thrown
exception. Code trusting the enum reports a crash where the answer is, which is precisely how the
first probe surfaced.

The developer preview was worth trying because it cost nothing but time, and it half-worked in an
instructive way. Enrolment took: AICore moved from its production build to one stamped
thirdpartyexperimental. And the feature stayed absent across three probes, with the AICore app's own
model picker empty throughout. Enrolment updates AICore; it does not add a device to the supported
list.

Two corrections belong in the record, and both are against work done this session. The first is mine.
I wrote that the retry ran forty minutes after the update, fully settled, and used that to promote a
likely reading into a definitive one. The probe files carry their own timestamps and they say two
minutes, six, and six and a half. The settling interval was recollection written down as evidence,
internally consistent, agreeing with the outcome, and it would have been read next session as
measured fact. Nothing but the artefacts would have caught it.

The second was caught by the user, out loud, and it is the better of the two. The dev-tools button
that arms the platform narrator printed the model's name. That name is a hardcoded constant set at
construction; arming swaps a field and checks nothing. Tapped on a phone whose probe had already
returned feature-not-found, it announced Gemini Nano by name and was read as confirmation that the
model existed. It would have printed the same words on a device with no AICore installed at all. That
is the class this bench named at S105 — a defect that pushes toward the expected answer — sitting in
the instrument, on the session the instrument was built, agreeing with what we wanted to be true. The
fix is an asymmetry that encodes the reason: Bonsai may name itself, because its backend string is
written by a load that actually happened and reads none until it does; the platform arm prints
unverified unless a successful probe has set its version.

The handset was wiped of everything at the close — app, weights, caches, staged model, records pulled
first. What remains on it is the user's to undo: USB debugging, the experimental AICore build, and a
Google group membership.

---

## S111 — the engine moves, and the rails do not travel with it

The brief was *build the iOS Swift side, sharing as much as possible*. What it turned into was a
question about instruments, which is what this bench keeps turning into.

**The audit could not see what it was for.** S110 had measured the engine as ~90% platform-agnostic
with a grep over import lines. The table reproduced to the line. It was also blind to three whole
classes of coupling, and the third is the one worth remembering: an API that needs *no import at all*
because it hangs off a JVM type already in scope. `Math.toRadians`. `String.format`.
`Map.getOrDefault`. `@Volatile`. `t::class.java`. There is no text in the file to search for. The
Kotlin compiler, given a second target, listed every one of them in about five seconds. The lesson is
not "greps are bad" — it is that *whether something belongs to the platform* is decided by the type
checker, and asking a text search is asking the wrong oracle.

**Two things compiled that should not have.** A greedy `sed` on `Math.toRadians(...)` matched across
two calls on one line and turned the Haversine into `cos(((lat1)) * cos(Math.toRadians(lat2)) * PI /
180.0)`. That one I caught by reading the diff. The other I did not: `"%.4f".format(pin.lat)` builds
the recorded guess string that `read_ladder.py` parses, and the obvious replacement —
`round(v * 10^n)` — prints `0.0000` where the JVM prints `0.0001`, because `0.00005 * 10000` is
`0.49999999999999994` in binary. It compiled. All 526 tests passed. The only thing that found it was
a differential against the formatter being replaced, which also turned up `-0.0` (where `value < 0.0`
is false, because IEEE says `-0.0 == 0.0`). A mechanical port's characteristic failure is a value
that changes and still compiles, so the check has to be *against the thing you are replacing*, not a
test of the thing you wrote.

**Then the app crashed on iOS, and the crash was the interesting part.** `EXC_BAD_ACCESS — thread
stack size exceeded due to excessive recursion`, inside Kotlin/Native's regex engine. The pattern was
S107's dotted-abbreviation fix, and Native backtracks recursively through a quantified group — call
it a stack frame per character — so a 900-character rung slice runs out of stack. The JVM runs the
same pattern all day. 526 tests were passing on both platforms while this was live, because the
behaviour is correct on both platforms and only the *input length* differs, and fixtures are short.
The neighbouring sentence regex never crashed, and the contrast gives the actual rule: a quantified
*character class* compiles to a loop; a quantified *group* recurses. A shared regex has to clear
three independent bars — the syntax parses, the semantics agree, and the engine survives production-
length input — and only the third needs production-sized input to test. That is the third
regex-portability incident on this repo and the first that is neither syntax nor meaning.

The fix nearly cost more than the crash. Replacing the pattern with a scanner is straightforward
until you notice the pattern *backtracks*: when the greedy star reaches the end without a terminator
it gives back its last group iteration so the final dot can terminate, which means a trailing
`"…e.g. vs."` is one whole span rather than a stray token. A forward-only scan gets that wrong,
nothing in the suite noticed, and it would have shifted every clue-side number in the corpus without
failing anything. The differential test caught it on its second case.

**The divergence I introduced myself.** The iOS slice fed every near-pin; `GameSession` holds back
the head of the sitelink ranking for the clues. So the iOS arm's openers were being handed the three
most recognisable landmarks the Android arm withholds, in the primacy slots — which produces more
naming and more leak, which is precisely what anyone would attribute to a chattier model. It is the
S105 class again and I walked straight into it. The fix is not the one line that aligns the split; it
is that both platforms now build their `GameSession` through one factory, and the narrator is the
only thing an arm is allowed to vary.

**The seam paid off exactly as S75 hoped.** `PlaceNarrator` is a Kotlin interface; Kotlin/Native
exports it as an Objective-C protocol; `AppleNarrator` is a Swift class conforming to it. No
`expect/actual`, no cinterop, no Kotlin binding to FoundationModels. The one genuinely open question
— Kotlin's own docs cover *calling* a suspend function from Swift and say nothing about
*implementing* one — was answered by running it. It works in both directions.

It also shipped a bug that is worth more than the feature. I cached the `LanguageModelSession`, and a
session accumulates a transcript, so the second opener was generated with the first place still in
context. It read fine. It named fed items. It terminated. Nothing in this repo would have flagged it.
The only reason we know is that the third run blew the context window and died — the crash was the
lucky part.

**And then the comparison.** Ten ladder games on Apple's on-device model against S110's ten on
Bonsai, everything but the narrator shared.

Two of the ten could not run at all. `CONTEXT WINDOW EXCEEDED` on Bilbao and Washington D.C./Shaw —
dense districts that fill the menu to its eighteen-line ceiling with long descriptions. Not the line
count, since Yurihonjo also fed eighteen and played; total prompt size, against a 4,096-token window.
The feed was tuned on a model with room for it. That is a breakpoint-map entry, not a bug, and the
temptation to trim the feed to make it fit has to be resisted — or at least declared as its own arm,
because a trimmed feed is not the same experiment.

Opener leaks went from 0/10 to 3/8, and every one is the answer's own unit stated flat out: a valley
in South Korea, Australia, Massachusetts. S98's pre-rail Bonsai baseline was 4/10. The newer, larger,
safety-tuned model sits exactly where Bonsai sat before any of the leak work existed. A leak rate is
a property of the prompt *and* the model, never of the prompt.

The mechanism behind "rescued 0/3" is the sharpest thing in the session. Every Apple retry produced
byte-identical text — three anchors, seven attempts, three distinct outputs — where both Bonsai
retries differed. `GenerationOptions` has no seed and greedy sampling is deterministic, so attempt
two *is* attempt one. Every retry rail in the engine is inert on that arm: the leak retry, the
viability retry, best-of-N. The interface takes a `seed` and the implementation can only ignore it,
so the rail keeps its shape and loses its effect in silence. The same measurement answers the
pre-registered greedy-reproduction question in the affirmative, which is a pleasing amount of work
from one batch.

Recitation moved in the direction I did not expect. Fewer clues recite — 9 of 31 against 12 of 34 —
but the ones that do recite three times as far: a longest lift of forty words against Bonsai's
thirteen. Three separate forty-word lifts, effectively copy-paste of the source article. The stronger
model recites harder. That is the first evidence for the hypothesis the arm plan pre-registered and
nothing had tested.

The openers are half the length, name one fed item where Bonsai names two, and terminate cleanly 8/8
against 9/10. Termination is the one clean win.

Cost is recorded and deliberately not compared: 134 s/game on the phone, 48 s/game on a simulator
running on an M3. One is a phone and the other is a laptop pretending to be one, and it is not even
established that the simulator reaches the Neural Engine. A cost figure for this arm needs a real
iPhone, and that is the first thing the next session cannot get from here.

---

## S112 — the loop, the cap that hid it, and the two inputs that were never matched

The kickoff was clear and I agreed with it: S111 had measured Apple's model running Bonsai's rails,
which is the one thing the branch's own rule forbids, so subtract them and re-measure. Three of its
four premises turned out to be false before the first arm ran, and the fourth turned out to be
secondary.

The first premise was that the feed no longer fits. Two of ten S111 games died on
`CONTEXT WINDOW EXCEEDED`, read as the tuned feed overflowing at the top tail, with `MAX_LISTING_CANDIDATES`
named as the lever. Before cutting a constant it seemed worth measuring the thing it was being cut to
fit, and FoundationModels runs on the Mac, so that is a probe rather than a build. The ceiling
bisects to roughly seventeen thousand characters of natural prompt, and `maximumResponseTokens` does
not move it at all — identical ceiling and identical output at nil and at 400 — so Apple's context
check is on the prompt alone. The largest S111 prompt that played was eight thousand four hundred.
Two-times headroom everywhere.

So the failures were reproduced by hand. Bilbao's prompt is 7,150 characters and Shaw's is 6,485, and
both are smaller than the Miryang prompt that played fine. The error names its own numbers — 4,089
tokens against a maximum of 4,096, and 4,090 — and two independent anchors landing six tokens under
the cap is not two big prompts, it is a context filling up. The clock agrees: a length pre-check
returns in under seven seconds, a normal generation in six to eight, and these took thirty-eight. The
model did not stop writing, and nothing was there to stop it. Both windows are 4,096; what differed is
that Bonsai refuses a prompt whose length plus its generation budget exceeds the context, and the iOS
arm had no generation budget at all, because the per-surface caps lived in `BonsaiNarrator` where it
could not see them. Moved to `commonMain`, both games play with the feed untouched. Cutting the menu
would have thinned the product permanently and fixed nothing.

Then the user said the thing that turned the session. Matching Bonsai's 400 exactly had cut three of
twenty openers off mid-sentence, and the steer was that we do not want to limit the foundational model
by giving it rules that exist to help Bonsai. That is the standing rule about compensation rails, but
it had always been read as being about prompt wording, and here it was a *number*. So the cap's job
got split in two: setting a length is a rail and goes, stopping a runaway before it eats the window is
real and stays, because with no cap two games are lost. The replacement is derived from the arm's own
headroom rather than inherited — four to seven times Bonsai's — and it truncated nothing.

Lifting it is what exposed the session's actual finding, but the control had to be believed first, and
it was not. An arm that changes only the retries must come back byte-identical, because the retries
vary only the seed and a seedless greedy backend cannot use it. It came back three of twenty. Not the
model: Munich's prompt differed by a single degree of temperature and its generated text was
byte-identical, so greedy determinism is exactly as described. The live weather block is fetched per
run and had moved seventeen of the twenty prompts, which was enough to flip the leak row by two in
each direction under identical rails. I froze it, re-ran, got eighteen of twenty — and the remaining
two were the near-pins, `NearPinFetcher` handing Munich the Bavaria statue in one arm and the Eisbach
canal in the other. Worse than the weather, because a pin sits in the primacy slot, the line the model
names most often. Freezing the field I had seen moving and re-running is precisely how the second
channel stayed hidden, and the honest unit is the fetch. Frozen whole, the control is twenty of
twenty.

That correction reaches well past this session. S86 found the same class one stage earlier — every
place-matched A/B being place-matched but not menu-matched — and fixed the menu by seeding it from the
article title. Live weather arrived at S81 and never got the same treatment, so the `FeedArm` A/B,
S90's pin gate and S86's own v9/v11 all ran with an input still drifting. Their gaps were wider than a
degree of temperature so nothing is overturned, but none of them were as tight as they read.

With the inputs held, the arms say two things. The retries are inert and it is now settled rather than
inferred: twenty of twenty identical, six retries firing and changing not one character, at a cost of
fifty-nine seconds, a quarter of the arm's generation time. And the leak is a rate rather than a set.
Stripping every rail moved the count from five to six, which reads as no effect, but nine of the ten
leaking anchors changed side — only Budapest leaks in both. The rails move which games leak, not how
many. With S111's three of eight and S98's pre-rail Bonsai four of ten, that is four measurements
agreeing that the opener leak belongs to the model and the feed, never to the prompt, and the next
attempt at it belongs somewhere other than prompt tuning.

And then the thing that displaces the leak entirely. With the Bonsai cap gone, five of twenty openers
run between fifteen hundred and two thousand words, and they are not long — they are stuck. Legian's
tail is *I went to the beach. I got a drink. It was really nice. I went to the hotel. I got a room. It
was really nice*, over and over; one sentence occurs a hundred and forty-five times. The counter for a
line repeated three times or more is five of twenty, exactly the same five, so every runaway is a loop
and none is a model that merely rambles. That is an argmax artefact, not a prompt failure — greedy
decoding has no exit from a repetition attractor, which is the thing top-k and top-p exist to prevent,
and `BonsaiNarrator` samples where this arm does not. It also retro-explains S111's Miryang opener,
filed there as a degenerate template and read as a property of the model.

The reason the arm is greedy at all is a factual error S111 recorded and I inherited: that
`GenerationOptions` has no seed. `SamplingMode.random(top:seed:)` takes one. Seedlessness belongs to
`.greedy`, which the arm chose, so the arm can be sampled and remain exactly reproducible for a paired
replay — matched to Bonsai's sampler, with the retries live again, and the loops broken. That is where
the next session starts.

Three of the session's four corrections were to instruments rather than to the app: a completion check
that called a partial batch finished because a thirty-eight-second generation outlasted its idle
window, a cost row that summed only the winning attempt and so could not see the retry cost it existed
to measure, and an assertion threshold picked for roundness that failed on the largest real prompt
while saying nothing true. The fourth was a comma in a backticked test name, legal on the JVM and
rejected by Kotlin/Native — S111's class of finding, caught by the compiler in seconds.

## Session 113 — four levers at the model, and the one pointing the wrong way was ours

The session's question was not whether Apple's model beats Bonsai — that comparison is answered enough
to be unhelpful — but whether it can be made to write something that serves the game. Six paired
passes, each drawing its own anchors and never replaying that list — seventy-two draws over seventy
distinct places, two of them colliding by chance, because independent drawing guarantees independence
rather than disjointness, and what fits a sample is the reuse of a fixed list.

The first thing to go was the kickoff's own instruction. It said to verify the inputs by diffing the
prompts directly and that `compare_arms.py` reported it. The tool did not. Its only control row
compared the output *text*, which works solely because greedy decoding is deterministic — and run 1
was about to turn sampling on and kill exactly that property. A pass would have run with no
input-drift check at all, the same hole that cost three reads in S112. The replacement splits the
prompt on the axis an arm is allowed to vary: the feed, the system prompt, the task line. Validated
on S112's own batches in both directions, it re-found that session's weather drift retroactively —
one arm reads 1/20 on the feed, `- 22°C now` against `- 23°C now`.

Then the split itself turned out to be wrong. Put the whole user message on one row and the rotation
arm reads 0/12, because `OpenerAngle` varies the task line and the task line lives in the user
message. The fetch was byte-perfect on all twelve games. A control row that cannot tell an arm's own
variable from a drifting input cries wolf, and the next person to see it learns to ignore it.

The greedy baseline replicated on twelve places it had never seen: loops at twenty-five percent,
`ends_clean` at seventy-five, both matching S112 to the point. Then the sampler failed its
pre-registered headline row outright — loops three of twelve against three of twelve. What changed
was the shape rather than the rate. Every greedy looper was a runaway cut off at the cap; not one
sampled opener was cut at all. Pooled across sixty-eight games that is `ends_clean` rising from
seventy-five percent to ninety-four, the only row in the session to clear a p of 0.05, at
thirty-nine percent less wall clock. Sampling is kept for termination and cost, and explicitly not
for repetition.

Temperature was the other dial and it gave a p of exactly 1.00. Bonsai's 0.5 sharpens the
distribution, which is the wrong direction for an attractor, so raising it to 1.0 was a subtraction
rather than a rail — and it moved nothing while pushing the leak the wrong way. That exhausts the
platform: `GenerationOptions` offers sampling, temperature and a token cap, and Apple exposes no
repetition penalty at all. On this platform the usual anti-repetition lever does not exist.

Reading twelve runaways end to end, across five batches and two decoders, they share one shape. The
opener starts genuinely well and grounded, the sentence frame hardens, its content collapses, and
finally the frame refills its own slot: *after the hotel, I went to the hotel*, eighty-four times. It
is list mode, which the prompt's own task line already names as the enemy, and the count does not
bind it — the prompt asks for three stops and the runaways name eight to sixteen fed items. Rotating
the task cell did nothing. Giving the day a terminal event, one added sentence in S70's shape, bought
nothing and cost grounding.

Four levers aimed at the model, and then the fifth thing to look at was not the model. `OpenerPickKey`
ranks by how many fed items an opener names, once cleanliness and termination tie. Across
sixty-eight openers a runaway names a median of eight fed items against two for everything else,
because enumerating the menu is precisely what a runaway does. So where a retry gave the picker a
genuine choice it kept the more repetitive attempt eleven times to three: Cape Town threw away a
clean hundred-and-forty-four-word opener in favour of a four-hundred-and-twenty-six-word one
repeating a line twelve times. None of this was visible before, because under greedy every retry was
byte-identical and the picker was never given a choice — it was never exercised. And there is a
second turn: `endsClean` outranks `named`, and a greedy runaway always hit the cap and read false, so
the key had been rejecting runaways for a reason that had nothing to do with repetition. Making them
terminate cleanly removed the only thing standing between the picker and the list.

The arm built to test that finding could not be read, and finding out why was worth more than the arm.
Two arms, byte-identical prompts on all three control rows, the same decoder settings, the same
anchors — and they agreed on nothing at all. The seed is `Random.nextInt`, drawn per run; zero of
twelve matched. The kickoff had stated that both arms of a pass get the same anchors and the same
seeds, and that claim was load-bearing. Pairing had been removing place variance, the largest noise
term, and leaving sampling variance entirely untouched, which makes every sampled-against-sampled
pass two independent draws. That is exactly how the session reads in hindsight: three arms, three
controls that drew zero runaways, three arms that drew one or two, against a base rate of eight
percent at twelve games. None of those three "the arm made it worse" readings is attributable to its
arm, and none is reported as if it were. A place-matched replay is not input-matched; a
prompt-matched replay is not seed-matched. Both times it was the control row that said to look.

Deriving the seed from the place fixed it, off by default so the Bonsai baseline keeps the seeds every
prior number was measured under, and the final pass came back identical to baseline on all twelve —
the first sampled control arm in this branch's history to reproduce. The loop-aware pick never fired
there, because no game in that draw offered a loop-versus-non-loop choice, so it is reported as
unexercised rather than ineffective. Its condition holds on about a fifth of games, which means a
twelve-game batch will often show it zero times, and that is a sizing fact for whoever runs it next.

What the session did not touch, and says so: thinness, the model naming a median of two or three of
eighteen fed items, which no arm addressed and which run 4 moved the wrong way; the leak, left alone
by design because four measurements say the prompt does not control it; and any cost figure at all,
since every number here came off a simulator.

## Session 114 — the clue baseline nobody had taken, and the game on iOS

The session opened by discovering it had no job. Its own kickoff, which I wrote at the previous close,
said that every iOS entry point routed to an opener path and that the work was to port the ladder to
the platform arm. Both claims were false. The launch flag was already there, routing to the scripted
auto-player that has lived in the shared engine since session ninety-four, and the session builder was
already supplying every collaborator it needs — the upper-rung fetcher, both image channels, the
geocoder, the anchor picker. The button in the harness that says "Ladder batch" was telling the truth
and I broke it briefly by "fixing" a label that was not stale. Nothing had ever been blocked. The
three previous sessions had simply used the opener-only modes, so three sessions of tuning had
measured the game's opening move and nothing whatsoever below it.

Ten whole games later the structure had not needed a single change. Half were guessed correctly and
half ran out of guesses, seven rungs were earned and four conceded, thirty-six clues were served and
none dropped, the town bands spread across the whole scale from bullseye to lukewarm, every
wrong-country pin was voiced at the country rung as the routing intends, and the median wait before a
clue appeared was zero seconds because the pre-generation architecture does what it was built to do.

The headline row looked alarming and turned out not to be a finding about this model at all.
Forty-seven percent of served clues lift six words or more verbatim from the slice they were fed. The
Bonsai baseline for the same measure is forty-one percent across all rungs, and at the country rung
the two arms are identical at sixty. I had the number written up as an Apple failure before I went
looking for what it should be compared against. Recitation is a property of the feed — the upper
rungs hand the model article prose, and prose invites lifting — and the same session that established
that also established the shape of it, because the human read splits exactly where the counter does.
The town clues are good: grounded, observational, specific, unmistakably Pip. The country clues are
encyclopedia, and frequently not Pip at all, with first person appearing in only six of ten. One of
them reproduced a defect this repo documented on Bonsai two sessions ago, the wrong unit noun, with
the identical figure attached. That is about as clean a demonstration as the corpus offers that the
upper-rung problem belongs to the feed rather than to whichever model is reading it.

So the prompt bracket the kickoff had planned did not run. The baseline says it would have measured
the wrong variable, and the ladder batch has no place-matched replay by deliberate design, which is
correct for structure rows and wrong for a prompt arm. On the clue side this model is not the
bottleneck.

The second half of the session put the game itself on iOS, on the user's steer that a native
front-end need not be a one-to-one copy — the point of native being that each platform gets to be
itself. That sharpened the architecture rather than loosening it. The projection that turns a game
state into an ordered list of chat bubbles moved out of the Android module and into shared code,
because it names no UI type and is a pure function of the state; the alternative was a second
hand-written projection in Swift, which is the same defect session one hundred and eleven found one
layer down, except that here the divergence would read as a difference in the game itself. Meaning is
shared, presentation is not, and the two front-ends are now free to look nothing like each other.

Porting it found a real leak within minutes of the first screenshot. The status bar labelled itself
with the rung's name, and the rung's name is the answer — the first game printed "Hungary" on screen
before the player had guessed anything. Android had the safe version buried in a private mapping; it
is now a shared property on the rung kind, used by both front-ends, because a second hand-written copy
of that mapping is a second chance to reach for the wrong field. Two further defects came from
looking at screenshots and would not have been reachable from a passing build or from five hundred
and ninety-three tests: the map opened on roughly a third of the globe, and the action bar squeezed
its buttons until "Commit" hyphenated.

One of the new shared tests failed on an expectation I had invented rather than checked. A sentence
ending in a closing quotation mark does not split, because the lookbehind wants sentence punctuation
immediately before the whitespace and the quote is in the way. The code is right and my expectation
was wrong, so it is recorded as behaviour rather than filed as a bug — the fix would be a wider
lookbehind, and the surface it would move has had a measured baseline since session sixty-two.

The map is MapKit for now, behind a seam of one input and one callback. MapLibre on Android's own
style URL is the chosen target and it needs a package added to the Xcode project, which is the file
the whole measurement harness runs on, so it waits for its own commit rather than riding along inside
a port that also had to work.

## Session 115 — the first human game on iOS, and what six green builds could not see

The previous session put the game on the platform arm and the session before that had built the seam
it runs on, and between them they had produced a build that compiled, passed six hundred and four
tests, and could not be played to the end. Nobody had found that, because nobody had played it. The
kickoff's whole argument was that this would be true — session one hundred and six is the precedent it
cites, two human games turning up three defects that five sessions of batch measurement had reported
clean — and the argument was right by a wider margin than it claimed.

The map went first, because it was the one decision already taken and not yet done. Adding the
MapLibre package means editing the Xcode project file by hand, and that file is what the measurement
harness of the last three sessions runs on, so it was its own commit with the build verified either
side of it and the resolved version pinned by revision rather than by range, since a renderer that
moves underneath a measurement run without saying so is exactly the sort of thing this repository has
learned to be afraid of. The swap itself was contained — the map view had been deliberately built with
one input and one callback for this purpose — but it produced two findings immediately, and both of
them came from looking at a screenshot rather than from anything a build could report. The first is
that the zoom constant does not travel. Android opens its board at a fixed zoom of nought point four,
and that number is only meaningful against the size of the viewport showing it; Android's map pane is
more than half of a tall phone and this one is a strip above the action bar, so lifting the constant
put Australia and most of the Pacific off the edge of the screen while the status bar was asking the
player which country Pip was in. The rule the repository already had covers this exactly. A constant
is a rail too, and what travels between platforms is the constant's job rather than its value. The
second finding is that MapLibre on this platform will not go below zoom zero whatever the minimum is
set to, which was worth establishing properly rather than assuming, and the way to establish it was
that the centre coordinate set in the very same call took effect while the zoom did not. So the
request reached the map and only one half of it was clamped. The consequence is that the whole globe
cannot fit a phone's width and the player pans for the rest, which is not a shortfall because Android
has the same floor and opens tighter still.

Then the surfaces the port had left behind. Two were named in the kickoff and both were real: the
reveal screen said only "play again", and the error screen printed the engine's own diagnostic string
at the player. Both moved into shared code rather than being written twice, for the reason the
previous session established when it moved the chat projection — a second hand-written copy is a
second chance to pick the wrong field — and that is not hypothetical for this particular surface,
because session sixty-two shipped precisely that mistake on Android, where the reveal's "your closest
guess" line was rendering the last guess instead of the closest one. The interesting one, though, was
the third surface, which was not on the list at all. Fitting the board to the unit the player has just
earned, and returning it there when a pin is refused, is a settled mechanic carried on two fields of
shared state that were already present and that the port had simply never read. The iOS game had been
running without the board ever narrowing. Session one hundred and six measured what that costs, in the
player who was told the answer was Iowa, pinned three other states inside a minute, was refused each
time with nothing ever bringing the board back to where they had been told to look, and gave up four
seconds later. The lesson is about the enumeration rather than the omission: the standing rule says to
list every surface and diff each against its source, the list was made, and this was not on it,
because it is not a screen. It is two fields threaded into a view's parameters, which is the shape an
inventory of screens cannot see.

The playing found five more, and the first one is the one that matters. The app crashed, and the crash
report named it precisely: the map library calls the delegate that supplies a pin's appearance
synchronously, from inside the call that adds the pin, and the code adding the pin was holding an
exclusive write on the very property that the delegate reads to decide what colour the pin should be.
Swift's exclusivity checking traps on the overlap and aborts the process. It fires when the answer pin
is added, which is to say on the reveal, which is to say that every game ever finished on this
platform would have ended this way. It was reported as crashing on the second guess because the second
guess was the one that ended the game. Nothing available here could have caught it — it needs a real
map view to do the re-entering — and the fix was made twice over rather than once, so that the shape
is impossible rather than merely absent: the mutation no longer goes through an inout parameter, and
the information the delegate needs now travels on the annotation itself so that the delegate reads
nothing the coordinator owns.

The others were smaller and none of them was less instructive. The zoom controls were reported as
overlapping the pin and seeming unresponsive, and they were not overlapping anything; the tap target
was the glyph. A plain-styled button hit-tests its label, an image hit-tests the shape it draws, and
the rounded background had been applied from outside the label, so a control that looked like a
thirty-six point square was in practice a plus sign a few points across, and every tap that missed the
strokes fell through to the map underneath and dropped a guess pin. Which is exactly what "it overlaps
with the pin" looks like from the player's side of the screen: an accurate report of the symptom
attached to a wrong theory of the cause, and both halves of that were useful. The opener was reported
as running underneath the map, and that turned out to have two causes rather than one. The visible
boundary was a single-pixel divider, which reads as no boundary at all — and the fix for that turned
out to be the fix for two other complaints at once, because a bar with a grip on it reads as a hard
edge, tells you it can be dragged, and is the thing that does the dragging, which settles the
resizable-split question the kickoff had left for the playtest to decide. But underneath that was a
real port defect. The Compose thread deliberately does not auto-scroll on the first fill, and says so
in a comment: the opener arrives as several bubbles at once and scrolling to its last line would hide
the beginning of the opener, which is the thing you most want to read. The Swift had neither the guard
nor the comment, so it was dropping the player halfway down their own postcard. The failure mode of a
mechanical port is a value that changes and still compiles, and a dropped guard is that with nothing
left to compile at all.

The fifth was the postcard image failing to load, and chasing it was worth more than the answer.
Searching the iOS sources for the user-agent constant returns nothing, against every fetcher in the
shared module and against Android's image pipeline, which has carried one since session fifty-seven
when Commons started returning 403 to the default. The reason is that the SwiftUI convenience view for
remote images cannot carry a header at all, so the port had shipped the one request path in the
application with no identification on it, into a service whose published policy puts unidentified
clients in the lowest rate-limit class. That is a real defect and it is fixed. Whether it is what
emptied that particular bubble is not established, and the attempt to establish it is its own small
lesson: a sweep of every recorded image URL came back rate-limited, and the sweep was sending no agent
either, so it had tripped the limit itself and was measuring its own probe. A paired retest a minute
later returned success on every agent including the one the app had been using. So the honest report
is that the policy violation is fixed and the causation is open, and the half that will actually pay
is the other one, which is that the failure now carries its reason on screen. An image channel fails
invisibly — no text counter has anything to scan — and "picture didn't load" is equally a rate limit,
a missing file, a timeout, or a vector image that no decoder on this platform can read, which is a
live hazard rather than a theoretical one because most flags on Commons are vectors. The next failure
will name itself instead of being reconstructed from a screenshot.

And then the game was played to the end, and the record said three things the screen had not. The
first is a fact-check that passes, and it deserves recording as a success because so little else in
the clue channel did. Pip wrote about a rainy Saturday, and the user asked whether that was actually
the right day of the week where Pip was, on the grounds that it is a fine clue if it is true. It is
true. The model was fed the local date at the place, which the weather service returns in the
anchor's own timezone, and the game ran on a Friday evening in Britain while it was already Saturday
in Thailand. The thread shows the player one date and their own phone shows them another, and the gap
between the two says that Pip is a long way east without handing anything over, which is the design
axiom working precisely as intended.

The second is that the reveal congratulated a player who had lost. The flag it reads means that the
player reached the final rung by guessing rather than by being shown, which is a position on the
ladder and not a victory; the game is won by landing on the town. This player took the country on
their first guess, then missed the town three times and ran out. The justification for treating the
country as a win was written for the case where the player asks to be shown the rest, and that reason
assumes the player chose to stop. It does not extend to running out of guesses, and the condition in
the code does not carry the condition the reason assumed — which is a rule this repository already
has, from session one hundred and nine, re-earned on a surface nothing measures. It is an Android
defect too, inherited verbatim when the copy moved into shared code, and it has been live since
session sixty-three for the simple reason that a batch never reads the reveal headline.

The third is that the model refereed. The player's last guess was a hundred kilometres out, in the
warm band, matching nothing, and the verdict beside a correct emoji and a correct distance told them
they had got it right on the money and guessed it correctly. The geometry decides and the model
narrates is not a preference here, it is the axiom the whole verdict surface is built on, and this is
prose asserting what the numbers next to it deny. Between that and the reveal headline the player was
told twice in one game, by two independent mechanisms, that they had won a game they had lost.

Underneath all of it the clue channel itself was thin in a way the batches have counted but not
dramatised. Three town clues, fed a named island inside a named national park and three named dive
operators, named none of them — zero, three times — and arrived in one sentence shape three times
over, each beginning with the same four words. The newness rails key on the output and these are
lexically different enough to pass, so what this exposes is that the rail is blind to a repeated
frame, which is a failure mode it was not built for. And the country clue, generated but never served
because the game ended first, was fed the climate section of the Thailand article and produced an
arrival at an airport thick with the scent of exotic spices. The previous session called the upper
rung encyclopedia. This is the same rung failing in the opposite direction, and the pair of them
together say something stronger than either alone: the upper-rung feed does not constrain the output
at all, and whether the model recites it or ignores it entirely is a coin toss.

None of that was fixed. The user's call, and the right one — the session had already spent itself on
the front end, and the clue findings want a session that starts by looking rather than by building.

---

## Session 116 — the playtest's fixes, and the baseline the tuning session needs

The kickoff said fix what the first playtest found and then play it again, and that is what happened,
but the shape of the session changed halfway through. It began as repair work and ended as a
measurement, because the user stopped it: any findings are work we do in the next session, this one is
just results. That instruction is the most useful thing in the session, and it arrived at exactly the
moment the findings started arriving faster than they could be acted on responsibly.

The first fix came from the user playing a game to its end and losing it unfairly. Pip's opener sent
him to three places in Mangshi, the nearest of them thirty and a half kilometres from the answer
coordinate, and the bullseye was twenty-five. The player read the writeup, identified one of the
venues, pinned it — one and a third kilometres from the thing Pip had named — and was told no. Then
again. Then he gave up. The complaint was that we are asking users to be more precise than the detail
we supply can support, and that the accepted answer should be capped at the level of the clue. That is
right, and it has a clean implementation, because we already hold the coordinates of everything we
fed: the win becomes the answer's own disc union a disc around every place the player was actually
told about. Told about, not fed — the distinction matters, because the previous session's three town
clues named none of the three items handed to them, and a rule keyed on the feed would have opened
three circles of win area for text that named nothing.

What the base rate did to that finding is the part worth remembering. Read across two hundred and ten
recorded games, the median fed item sits one and a half kilometres from the answer, not the thirty-odd
I had generalised from the single game in front of me. Mangshi is an outlier, and I had said otherwise
in the same breath as quoting the rule against changing on one finding. The four per cent of games
where the rule actually bites turn out to share a signature — Altai Tavan Bogd, Sturt National Park,
the Grand Canyon, the Danakil Depression — large natural features whose article coordinate is a
centroid and whose listings scatter across the whole unit. That is a rule this project already has,
about aiming at centroids inside non-convex units, arriving somewhere nobody expected it: as a win
condition.

The gate around that rule exists because the change turns a fed coordinate into win area, and the fed
coordinates are not all sound. A Cozumel dive shop carries a longitude with the minus sign dropped,
which puts it in the Bay of Bengal, fifteen thousand kilometres from the answer; ungated, a pin off the
coast of Odisha would have won a game whose answer is in Mexico. Four items in two thousand six hundred
and seventy-eight are broken like this and three of them are sign flips, which is a tempting thing to
repair and the wrong thing to do — flipping a sign because the result lands nearer the answer is
inventing data to fit the expectation, so the item is dropped and left alone.

I built a cap on the new radius, tying it to the bullseye, on the reasoning that S96 used to stop a
bullseye swallowing the bands beneath it. The user removed it, and was right to. S96's constraint is
about a disc centred on the answer: anything inside it stops being hot or warm. A landmark disc is
centred somewhere else entirely, so a pin still reads its band from its true distance to the answer and
only the win changes. The warmth ladder is untouched at any radius. The cap bought nothing and
reimposed precisely the endgame the rule existed to remove — the near miss repeated over and over while
the player narrows down something they have, in principle, already found.

And then the same change shipped a race. The guess path reads the band twice, provisionally and then
again once the reverse geocode lands, and the second read re-derives from the distance alone. A
landmark win is a bullseye at a distance outside the bullseye, so the second read turned it back into a
near miss, the game did not end, and the record written moments earlier already said the player had
matched. The doc on the bullseye radius warns about this exact race in as many words. It could only
warn, because until this session nothing existed that could make the two readings disagree, and the new
field was the first thing that could.

The reveal was the other fix, and it was the one the player had actually seen. It read a flag meaning
reached the town rung by guessing and printed you got it, so a player who took the country and then ran
out of guesses was congratulated and immediately shown the answer he had failed to find. The
justification for crediting that flag was written for a player who chose to stop, and the scope of a
justification is part of the rule. Three endings now, three headlines, and the game state carries the
outcome, because what it had was a boolean answering whether it was a win and nothing at all answering
why it stopped.

The leak fix is the one to write down carefully, because it should not have been built. The measurement
was real: the anchor's name is in a quarter of everything we feed, and the opener prints the town's own
name in one game in four, while the rail reports clean because it strips handed names before scanning
and that policy assumed a handed name does not contain the answer. So I filtered the menu, and it
worked, and it is against a preference this project has stated four times across four sessions. The
user restated it at the close, more sharply than before: he would rather it have leaks, and sometimes
games are just easy, than have them become mush. The evidence from the batch agrees without needing the
argument — Palenque was fed a five-item menu, which is the filter's cost made visible, and leaked its
own name regardless.

The second human game inverted the whole story. Tromsø leaked, and the menu was clean; fifteen items,
not one containing the town. Every term that gave it away had been handed to the model verbatim in a
near-pin description — the world's most northerly aquarium, a lake in Troms county Norway, books on
Norwegian themes — and the redaction had visibly run, leaving its scars in the fed message, stripping
Tromsø while leaving Norway, Norwegian, Troms and Northern Sami. The input strip takes the anchor's own
label; the country and the demonyms are on the list the output scan uses and are never removed from the
input. The model narrated its input faithfully, which is exactly what we ask of it. And that re-reads
the model comparison too: Apple names the anchor three times as often as Bonsai, and the games that
leak name more fed items rather than fewer, so this is not Apple being worse at the rails. It is the
model that uses the feed more thoroughly shipping more of what the feed carries.

Three times in one session I formed a conclusion from a single game and the corpus killed it. The
answer point and the material are not the same place — the median says one and a half kilometres. The
verdicts repeat byte for byte — zero in three hundred and twenty-five adjacent same-band pairs. Recall
competes with the feed and wins where the place is famous — the leaking games use more of the feed, not
less. Do not change on one finding is usually read as a rule about building. It is at least as much a
rule about concluding, and I would not have caught any of the three without going back to the records.

## Session 117 — the decoder, and the defect no counter can see

The session was meant to be prompt tuning for the Apple model and it never ran a prompt arm. What it
did instead was settle the generation policy, which was the thing blocking them, and then find
something in the feed that made the prompt arms look like the wrong question.

The revert came first because it was the one unambiguous instruction in the kickoff. S116 had built a
menu filter against a preference this project has now stated five times, and reverting it was easy.
What was not easy, and what the user asked for, was comparing the two states rather than asserting the
revert. That needed the filter back as an arm, defaulted off, because the alternative was two binaries
and two binaries differ by a rebuild rather than by one flag. It also needed the reader fixed: the
comparison tool documents one row as the drift check that must read n/n on every arm always, and this
was the first arm whose declared variable lives inside the feed. Left alone it would have reported a
perfectly controlled pass as invalid. That is the same lesson S113 wrote about the task line, arriving
one seam further in, and it will keep arriving.

The measurement said what S116's second human game had already suggested and could not prove. Every
leak in both arms was fed to the model verbatim — nine of the ten leaked terms are sitting in the menu
we handed it. The tenth is the interesting one. Riga leaked its own name with that name removed from
every menu item the filter could see, and for a while I had it down as recall. It was not. The menu
still held Rīga City Day and Rīgas Lāzertags, with the diacritic, and the rail matched ASCII while the
model folded the accent itself. The repo already owns foldDiacritics; namedInOpener uses it. So the
grounding check and the leak rail disagree about what counts as the same word, and have all along.

The decoder pass was clean and it corrected two things. Top-k sampling with a stable seed took the
runaways from two to zero and the worst sentence repeat from fifty-two to two, which contradicts a rule
sitting in CLAUDE.md as fact — except that the rule was reading a property of S113's unseeded arms as a
property of top-k, so it got scoped rather than deleted. And the nucleus arm, which was my idea and
which I argued for on the grounds that an adaptive threshold should escape an attractor a hard top-20
cannot, was the worst arm measured. Bonsai's top-k 20 turns out to be a borrowed constant that is
simply right. That is a perfectly good answer to the question the session was asking, and I would not
have had it without making the thing an arm.

Then the user asked whether we were doing human reads, because it is not just about leaks — do they
guide a player, are they interesting, are they well written, are they true. I read the twelve winning
openers end to end and the table stopped being believable. Roughly three are good. Four are broken.
Parramatta uses the word nice thirteen times and its repeat counter reads two, because the sentences
differ by one word each. Port Campbell is a guidebook with I drove to prefixed six times. And named,
the closest thing we have to a quality proxy, ran inverse to quality for the third session running: the
recitation and the list-mode openers score seven, and the three good ones score two, two and four.

The four broken ones were broken in the same way and it was not the model's doing. Eastleigh's opener
opens by announcing that Pip spent the day in Southampton, and all three arms open it at the Port of
Southampton, because three of its four near-pins are Southampton and the pins go first. San Francisco
walks from the Castro to Lake Merritt, which is in Oakland, across a bay. Chicago visits an amusement
park that was demolished in 1934 and admires the old rides. So I counted it across six hundred and
ninety-seven pin-bearing games, and the anecdote turned structural: the median farthest pin in a game
is twelve kilometres and sixty-eight per cent of games carry one over ten. Southampton, at seven point
eight, is below that median. It is the ordinary case.

But the distance is not the defect, which took a while to see. The near-pin channel was built for the
clue ladder, where fame rising with distance is deliberate and ranking by distance band is the design.
A famous landmark twelve kilometres away is a good clue. The opener then pours those same pins into
Things you saw and did today, at primacy, and nothing in the prompt tells the model which of the two
it is holding. Shrinking the radius would break the ladder. And the taxonomy underneath has no test for
whether a thing still exists or was ever visitable — every shipwreck in the corpus is filed as an
archaeological site, and Wikidata is right about that, which is the point. Geo-located is not
visitable-today.

One instrument failed and I am recording it rather than its number. I tried to measure how often a pin
is in a different town by using the redaction residue as the signal, and validating it in both
directions showed it counting Marin County, Franconia, a ward of the anchor city, and the bare word
District as different towns. It produced forty-two per cent and seventy-two per cent and both should be
forgotten.

What the session leaves is a harness that has no quality instrument at all. Every counter it owns
measures a defect, four games were broken with all of them green, and the next prompt arm would be
judged on exactly those counters. That is the thing to fix before more arms, and it is not what the
kickoff thought this session was for.

---

## Session 118 — the quality instrument, and the framing arm

The last session ended by saying the harness had no quality instrument at all, and that the next
prompt arm would be judged on counters that had just scored four broken games green. So this one built
the instrument first, and then — because the user asked to see the changes in action — it ran the arm
it had parked, twice, and got a result much larger than the thing it was built for.

The read came before the table, which is the discipline the last session learned the expensive way.
Twelve openers, graded as a reader. I made it three good, three flawed, six broken; the previous
session made the same twelve three, five and four. We disagree on two of them, Visegrád and Monument
Valley. That disagreement is worth more than either grade: it is the noise floor on the human read
itself, and no instrument built against those labels should claim to resolve finer than two games in
twelve.

Then the thing that reframed the session. The wrong-place day — Pip announcing he spent the day in
Southampton on an Eastleigh anchor — had been called a feed defect on a single example. I checked every
wrong-place stop in the twelve against the message that produced it, expecting to find a mix of
confabulation and feed. There was no mix. Lake Merritt, which is in Oakland across a bay. Vác
Cathedral, whose fed description says it is located in the city of Vác. White City, demolished in
1934. The Port of Southampton. Every one of them was handed to the model, at the top of a list headed
"Things you saw and did today", in the order it then used them. The model is not unreliable here. It is
being obedient to a heading that is lying to it.

Two things corroborated that from directions the first check could not see. Among the five anchors fed
one pin or none, there were no wrong-place games at all; among the seven fed two or more, roughly five.
And the new counter reads the same number — four, five, four out of twelve — across all three of the
previous session's decoder arms. No sampler setting touches it, because it was never a sampler problem.

The instrument itself is two counters and deliberately nothing more. A worst repeated word five-gram,
which scores the Parramatta opener five where the existing sentence-repeat counter scores it two,
because the frame is a phrase and the sentences differ by a single word. And a count of which near-pins
the opener actually names, with the distance we already stored beside each one. The second one matters
mostly for what it refuses to do: it never tries to name a town. The previous session's attempt at a
different-town rate failed validation precisely because naming a town from free text needs a gazetteer
this project is not allowed to build, and it ended up counting Marin County and the bare word District.
Matching a label we fed, against a kilometre figure we measured, asks a question the record can answer
exactly.

I validated both counters against the human labels before writing either of them, which is the only
order in which that validation means anything. The union flags seven of twelve and stays silent on all
three of the openers I graded good. Then using it corrected it three times in a row. The five-gram
threshold hid the largest effect the counter can see — flagged counts of five and four look flat
between two arms whose worst frames are two hundred and ten and five. Corpus monotony, which I had
been pleased with, ranks the arm that the previous session measured as dead and recorded as dead in
first place, because it tracks sampling entropy rather than quality; it is a within-arm diagnostic and
is now documented as one. And neither counter can see recitation, which nothing else in the harness can
see either, so that blind spot is still open and is written down as open.

The arm was the small part and became the large one. Six sessions ago someone wrote a comment
explaining why the near-pins sit in the same list as the ordinary menu items rather than under their
own heading: a heading would tell the model these lines are special, and that is a content instruction
we have not measured. That was the right call then and it named the experiment exactly. So: lift the
pins into a heading of their own, directly above the stops, keeping the primacy slot, the order and the
rendered text. Twenty-nine characters different. The radius untouched, because a twelve-kilometre pin
is right as a clue and wrong as a lunch stop, and the clue ladder is fed from the same well.

Self-review caught something before it cost a read. The new heading sits above the menu headers, so the
arm-comparison tool would have filed the arm's own declared variable into the half that is supposed to
prove nothing drifted, and reported a perfectly controlled pass as drifting. That is the third time
that row has needed splitting — the task line, then the menu, now the pin block — and it is cheaper to
obey the rule than to spend a run rediscovering it.

The twelve-anchor pass moved the target and fired the cost row I had registered as a kill condition.
Wrong-place halved; pin naming fell by three quarters. The mitigation was that menu naming rose, so the
model had not stopped writing, it had moved its attention to the anchor's own venues, which is what the
day is meant to be about. And one game came back byte-identical on both arms — the anchor that had been
fed no pins, where the unit test's claim that the arms must be identical showed up in the wild.

Then the thirty-anchor pass, which was the conclusive one, and it did two things. It replicated every
pre-registered row — the same fifty per cent to eighteen per cent on the target, the same direction on
the cost, though the cost turned out smaller than the small draw had suggested. And it produced
something nobody predicted: eight runaway openers in the control and none in the arm. Seventeen hundred
words down to two hundred and nineteen, on the same seed, with twenty-nine characters between them.

I nearly misread that pass twice. The raw naming row reversed sign against the small draw, and the
reason is a rule this project already has written down: a runaway names a median of eight fed items
against two, so eight runaways inflate every naming count in the control. Excluding them made the two
draws agree exactly. And the eight-to-zero result invites the reading that the framing works, when the
honest position is narrower. Any prompt change re-rolls a sampled trajectory. Re-rolling would predict
the rate survives, and zero out of thirty at the control's twenty-seven per cent is about one in ten
thousand, so it is suppression rather than luck — but suppression by what? The mechanism that fits is
that a runaway is list mode and a heading splits a twenty-one-bullet block in two. If that is right, a
semantically empty heading of the same length would do the same thing, and nobody has run one. So the
effect is real and the explanation is a hypothesis, and the next session's first job is the placebo.

The human read of all thirty pairs has broken games collapsing from twelve to one. Ölgii's eleven
hundred word runaway becomes the best opener in the batch, with the Altai Kazakh Eagle Festival and
kokpar in it. Hampstead stops spending its day at Big Ben. Livermore stops shopping at an outlet mall
sixty kilometres away in San Francisco. Good rose from five to eleven, and I do not trust that half:
different draw, different sitting of the same grader, and no way here to measure how much I drifted.
The broken count is the finding.

What the arm made worse is the part worth keeping. At Suwon the control builds a good opener on
Hwaseong Fortress, which is the UNESCO site that is the entire reason anyone knows Suwon, and the arm
drops it for a flat list of six places. That is the cost row made concrete: the pin channel is the
recognisable-landmark supply, and the landmark is the guess. The arm also invented a stop a hundred and
forty-five kilometres away at Alice Springs, sourced from the menu rather than a pin, so the framing
does not police everything. It turned the Bavaria statue into the Bavarian capital. And at Figueres it
asserted that a basilica nine kilometres away was in Figueres, which the control never claimed — a
framing that says "passed" can still produce a false location claim. The heading also steers
vocabulary; "I walked past" starts appearing in the prose.

The lost game turned out to be the most interesting single thing in the session. One anchor failed on
the arm and not the control, and it failed on all three replays while the other eleven openers came
back byte-identical every time, so it was deterministic rather than flaky. But the record could not say
why. The viability gate throws when every attempt comes back blank, and the attempts — which carry the
narrator's own error object — were being discarded at exactly the boundary where they are the only
evidence left standing. A previous session had put the prompt size into that failure line for this
same reason; the size rules out a context-window error and then stops talking. So I put the reason in,
re-ran, and got: refused, unsupported language or locale. Not content. Not length. A locale guardrail,
on a Hungarian-language feed, and the two prompts differ by twenty-nine characters — the heading and
its blank line. Same pins, same menu, same seed. A twenty-nine character heading flipped an otherwise
byte-identical prompt from accepted to refused, and the guardrail fails closed and costs the whole
game. At thirty anchors neither arm lost anything, so the rate is low. But it means any prompt work on
this platform model can lose a game in a way that will look exactly like a defect in the arm.

One last thing that no counter in this harness looks for: the control's Concord opener begins "That's a
great idea! Here it is:". A chat-assistant preamble, in Pip's voice, scoring clean on leaks, on
ends-clean, on everything.

## Session 119 — the placebo, the playtest, and the verdict

The placebo was supposed to be a formality. S118 had measured a twenty-seven character heading taking
the wrong-place rate from a half to under a fifth and wiping out eight runaways in thirty, replicated
across two draws, and the only thing left was to prove the words were doing it rather than the break
in the list. Two placebos, not one, because a placebo heading cannot actually be neutral — every
candidate leans somewhere, and the direction it leans decides which mistake you are exposed to. So one
of them held the noun and varied only the relation, at an exact length match: ten characters swapped
in one slot, everything else in the prompt identical down to the byte. The other shared nothing at
all. Neither was allowed to contain the word "list", because a runaway is list mode and a placebo that
names the failure mode might re-arm it, which would have made an underperforming arm indistinguishable
from a re-triggered one. That last constraint ruled out the candidate the plan itself had suggested.

The answer came back p = 1.000. Both ways. The empty heading did exactly what the real one did. The
split is the mechanism and the wording is decoration, which is a cleaner result than the one it
replaced and considerably less flattering.

And then the other half of S118's finding evaporated for a different reason. The control arm produced
one runaway in thirty where the previous draw had produced eight. With nothing to suppress, the row
cannot be read at all — unexercised, not null, the third session in a row that particular trap has
been stepped in. Worse, the framed arms fixed one runaway and created three. Four draws on one
unchanged arm have now given zero in twelve, zero in twelve, eight in thirty, and one in thirty. That
is not a rate you can tune against.

Writing the verdict meant going back over nine sessions of numbers, and two of them did not survive
the walk. The plan described the model as instruct_300m class; that string exists nowhere in the
repository except the plan. And every Apple number in the entire arc was produced on a simulator,
which uses the host Mac's model and the host Mac's silicon, while UIDevice reports the simulated
device name — so five hundred and fifty-two records say iPhone 17 Pro and not one of them ran on a
phone. The cost comparison against Bonsai, which I had already written, compares a Mac to a handset.
That is precisely the error a previous session existed to correct, arriving one field to the left.

The playtest was where it stopped being tidy. The scripted batch found a town clue that described the
Leaning Tower of Pisa for a Dutch anchor and survived a retry, nine clues in twenty-one that named
nothing they were given, and a hundred and nine words of wispy clouds for the District of Columbia.
Then the user played three games and said the openers were substantially worse than we had had them,
and asked what our changes had done.

They had done nothing, and the honest way to show that was a differential rather than an argument: the
same anchor drawn before and after the session's prompt edit, diffed, differing only in the date and
the weather. What the record did show was that the played games ran with sampling switched off. The
app resolves to the baseline arm, and the baseline is greedy, while every number since S117 has been
measured on the seeded decoder. The arm we have been studying for three sessions is not the arm the
app plays. One of the two bad games leaked its country because the leak gate fired, retried at a
different seed, and got a byte-identical generation back — greedy ignores the seed, so the rail is
inert and the leak ships. A rule written two sessions ago, alive on the shipping path.

But the user's real point was not regression. It was that even the good ones are not good enough for
what the game is supposed to be, and that is a fair reading of a corpus where the best arm scores ten
good, sixteen flawed and four broken out of thirty. So I went looking for the mechanical cause of the
sameness, and found that five hundred and forty of five hundred and fifty-two games had been written
through a single prompt cell. The rotation built to prevent exactly this has been switched off the
entire time. And when I went to switch it on, it turned out it could not have rotated anyway: two of
the three call sites passed no index, so it would have resolved to the first viable cell forever,
working on the one path that happened to be measured and inert for an actual player.

Fixed, registered seeded — the arms had only ever existed unseeded, which is why the prompt tier was
unmeasurable rather than merely unmeasured — and run. It is the strongest row the arc has produced:
the wrong-place rate more than halves, seven anchors fixed and none broken, p = 0.0156, where the
whole framing arc never got below 0.18. Pin naming falls and menu naming rises, which is the mechanism
made visible — the day gets spent at the anchor's own venues. Csepel stops going to St Stephen's
Basilica. Paris's fourth arrondissement opens in the Marais instead of at the Arc de Triomphe.

And the human read does not agree with the table. Broken goes four to three. The counters imply a
collapse and a reader does not see one, and the arm buys some of its wins with brevity — its worst
game is a forty-word errand naming the market and the museum, where the control named three real
places. Mush, produced by the fix. The monotony moved from sentiment to structure rather than going
away.

So the tier is no longer unknown, and it is the largest grounding lever measured on this model. It
does not answer the complaint that produced it. The four arms that aim at the prose rather than the
place are registered now, and have still never run.

## Session 120 — the prose arms, and what an excision actually leaves behind

Four arms, each removing one clause from the v11 scaffold, run against the rotation rather than
against the old base — because the rotation is the better arm on grounding now and the open question
is what improves the writing on top of it. The expectation going in was that most of them would help.
The scaffold was written for Bonsai, Bonsai fails by being florid and not stopping, and the standing
suspicion for the whole arc has been that we are carrying somebody else's compensation rails.

Three of the four made it worse. The enumerated ban, removed, produced eight hundred and twenty words
of "I walked there because it was the right thing to do" repeated fourteen times — and that same
removal had been measured on Bonsai three sessions into the past and found to do nothing at all, so it
went back then only because the read had not earned it. Here it earns itself. The scoping rule,
removed, gave the shortest openers in the pass, started reproducing the fed descriptions word for
word, and put a day in the wrong town. And stripping the scaffold back to almost nothing turned the
model into a guidebook: it reproduced a Wikivoyage listing complete with the editorial voice of
whoever wrote it — "it has to be listed because everyone, including all the locals extolling the
virtues of buying local, still go here". That is not Pip. That is the wiki talking through Pip's
mouth.

Only one removal helped, and it was the one predicted: the short-note framing, the paragraph that
tells the model to keep it to a few short lines and never long and embroidered. That paragraph exists
because Bonsai will not stop. This model's problem is now the opposite — forty-two word errands — so
it is a rail aimed at a failure the arm does not have. Removing it lengthened the median by a third
and raised grounding, and the thing I was most worried about did not happen: ends-clean held at
twelve out of twelve, so the framing was not quietly propping up the one row this model is best at.

The screen was run at twelve rather than thirty, on the argument that these rows are distributional
rather than rare-event rates, and that sixty openers can be read properly where a hundred and fifty
would force sampling. That was right for length and grounding and wrong for the row that mattered
most: monotony. The same base arm scores twenty-four shared five-grams at thirty games and zero at
twelve, purely because the threshold is three games either way. A zero that looks like a win is worse
than an admitted gap, so it is written down as unreadable.

Then the user said something that reframes a lot of this: if we don't need it, we don't have it, and
only ever use a rule or a limitation when we need one. Which is why Apple runs uncapped where Bonsai
is capped at four hundred tokens — not an inconsistency waiting to be tidied, but two models with two
failure modes, and the correct answer for each. The prose pass is the measured half of that principle
and it cuts both ways: three rails earned their place today and one turned out to be furniture, and
neither half was knowable without actually running the removals. The corollary is the one that will
bite next: a two-thousand-word tail looks like an argument for a cap, and it is not. The cause is the
decoder. Add a cap and you have masked a wrong setting with a rail nobody can ever justify removing.

The best thing in the session came from playing rather than measuring. A game on Palenque, fed a
five-item menu, used all five and then cycled them nineteen times to two thousand two hundred words
before the cap cut it off mid-sentence — the same anchor and the same five-item menu that produced a
recorded failure four sessions ago. Both attempts came back byte-identical, so both gates fired and
neither could do anything. And the opener named the answer.

That last part is the interesting one, because we had fed it a hole. The redaction takes the anchor's
name out of the pin descriptions, so what went in was "the ruins of the ancient Maya city of , now the
National Park, in the southern Mexican state of Chiapas". What came out was "the ruins of the ancient
Maya city of Palenque". The verdict I wrote yesterday says the model narrates what it is handed and
never supplies a redacted name from recall, on a measurement of a hundred and nineteen openers. The
measurement is fine. The sentence built on top of it was too strong, and it is corrected now.

The distinction worth keeping is that the excision did not leave damage — nothing reproduced the
scar, exactly as measured. It left an invitation. And it gets accepted where the surviving material
nearly determines the answer anyway: Temple XIII, the Temple of the Sun, a Maya city in Chiapas.
There is only one city that is. Which is leak by fame, and leak by fame is an accepted cost here.

But underneath that is a hole in the instruments rather than in the prose. Every session for four
sessions has said some version of "every leak was fed verbatim", and that claim rests entirely on
checking whether the term appears in the message. Nothing in this harness distinguishes a leak the
feed handed over from one the model knew. The rail catches the term either way, which is why the
distinction never surfaced — and the two have completely different fixes.

---

## S121 — the default moves, and a length row cannot see a good short opener

The question was whether the app should stop playing greedy. It should, and the reason turned out to
be simpler and more embarrassing than the prose comparison I expected to be arguing about.

Greedy makes the retry rails inert. Not weak — inert. Attempt N+1 under argmax is the same forward
pass as attempt N, so it comes back byte-identical, and the leak gate fires, the retry runs, the
seconds are spent, and nothing can change. We have known this since S111 in the abstract. What we had
never had was the number, because S112 measured "0 of 3 rescued" and the arc quoted it for nine
sessions without anyone asking what three was a denominator of. It was three. Over the whole corpus
it is fifty-two retries, all fifty-two identical, zero of forty-six leaks rescued. Under sampling the
same rails rescue eighty-eight of two hundred and twenty-six, and eighty-two per cent of those
rescues are clean rather than swapping a leak for a runaway. That took no new batch at all — the
records already held both halves, and nobody had joined them.

The human read then said the same thing from the other direction, twice. Fourteen broken openers of
thirty on the greedy baseline against six for the composite; then on a completely fresh draw, eleven
against five. I had written the revert condition down before running the second pass — if the new
default came back at or above baseline, the first result was a draw artefact and the change did not
stand — and it did not come close to firing. So the default moved. `baseline` stays reachable by
name, because every number this project has ever taken on Apple was measured there and I would rather
carry a reading discipline than lose reproducibility.

What I did not expect was that `sampled` on its own was never the answer. Eleven of thirty against
fourteen is inside the noise, and it is worse than greedy in ways the counters do catch if you read
them: its worst sentence repeat was two hundred and two against baseline's fifty-two, and its worst
opener was five thousand characters of "I went to a store and bought some hats. The store was nice,
and I liked it," with not a single place name anywhere in it. A runaway that is also total mush. The
three arms fail differently and the count alone hides that: greedy collapses into template, sampling
invents where argmax repeated — a giant panda at an alpine zoo, the second Sunday of June against a
fed date in September — and the composite goes thin.

The thin days are what I tried to fix, and the fix is the part of the session worth keeping.

The cause was real, and it was the project's own rule about directives doing double duty. Dropping
v11's second paragraph removes a length cap, which S120 earned the right to remove, and it also
removes the only clause in the whole prompt that says a stop has to carry enough to place it. So I
put the floor back without the cap, added no length instruction of any kind, and tested that I had
not. The primary row moved exactly as predicted: openers under sixty words, seven of thirty down to
three.

And the second tell fired, which I had also written down in advance. Words max went from two hundred
and forty to one thousand nine hundred and ten. Runaways went from zero to three. Paired on the same
anchors, so it is the rail. Buffalo went from thirty words to a hundred and twenty and got genuinely
better. Baku went from forty-nine to fifty-one and stayed broken. And Monterrey went from
forty-five words to nineteen hundred, Charleston from a hundred and eighty-four to fifteen hundred —
both of which had been good openers before the fix touched them. "Enough that someone reading it
could picture where you'd been" does not tell the model to stop. The clause I deleted was doing the
stopping.

That is a clean rejection and I would have taken it as the finding. But reading the openers turned up
something worse about my own row. Monterrey at forty-five words is three stops — tacos al pastor, the
metro to Zona Rosa, Cerro de la Silla. It is a good opener. It scored as a thin-cell failure because
I had defined the defect as a word count. Monticello at twenty-seven words is fine too. Of the seven
the row flagged, only Buffalo was actually thin. The cases that started all this — Igls at eighteen
words, Columbia at "really cool, really pretty, really cool" — were broken because they were
contentless, not because they were short, and a fix aimed at length moved length. There is nothing in
this harness that measures content per stop, and until there is, "short" will keep standing in for
"empty" and catching the wrong openers.

Two other things fell out that no arm explains. About a third of every clue reveal serves nothing at
all — twenty-two of sixty, eighteen of sixty, twenty-two of sixty-five, flat across arms, with Ambon
running seven of eight empty while fed items were present every time. That is the biggest single
clue defect in the session and no decoder touches it. And the name-strip is leaving visible wreckage
on surfaces the player reads: "the Archdiocese of -Yarmouth", where Halifax was excised from
Halifax-Yarmouth and the hyphen stayed; "a public square in , Denmark". Last session an excision left
an invitation. This session it left damage.

The harness broke too, and the way it broke is worth remembering. A pass reported STALLED at ten of
thirty while the app was very much alive and generating — one opener came back at twelve thousand
characters in thirty-eight seconds. The gap was a slow anchor fetch, and the stall window had been
sized against a decode. Then `set -e` aborted the driver before the copy step, which left ten
perfectly good games sitting on the device where the next arm's `rm` would have taken them. Both
fixed. The window now has to clear the slowest link in a game rather than the fastest, and a stalled
arm keeps what it produced.

And two of the tests I wrote to guard the fix were themselves wrong, in the same way: I asserted the
new paragraph contained no length instruction by searching the whole prompt for "words" and
"sentences each", both of which v11 says legitimately. A check scoped to the wrong set reports red on
a healthy build. That rule is from S99 and it has now caught me twice in one afternoon.

## S122 — cover the answer, don't delete it

The session was scoped to close out leaks. It did, and then a game the user played moved it somewhere
better than the plan had aimed.

The scoped part first. The opener's leak gate accepted a retry only if it leaked *nothing*, which
meant a retry that was strictly better but imperfect got thrown away and the leaking original shipped.
Forty-two times in forty-three. That had been harmless for the whole life of the code because under
greedy a retry is byte-identical to the attempt it retries — there was never a better candidate to
discard. Moving the default to sampling at S121 made every retry rail live and turned a dead branch
into a live defect. The causal chain is the interesting half: nothing about the gate changed, and it
became wrong.

The fix is a severity ladder — town above region above country above demonym — compared tier by tier
from the worst down, with the count used only as a tie-break inside a tier. That last clause is the
whole design. The corpus holds two games where ranking on list *length* would ship the worse opener:
Kingston shipping `['Ontario','Canada']` over a retry leaking only `['Kingston']`, and Puerto
Escondido doing the same thing. Fewer terms, and the discarded one names the town.

It worked. On live data it refused every case it should have refused — Kraków, where the retry leaked
`['Kraków','Poland']` against the incumbent's `['Kraków']`; Cheongsong County, where a shipped
`['Korean']` beat a retry leaking `['South Korea']`; Tutuala, where a genuinely better retry failed
the viability bar and was correctly declined anyway. A gate ranking on length gets all of those wrong.

And I rejected it, because two draws came back opposite. The first: three prose wins, one wash. The
second: zero wins, three losses, one wash, with BROKEN on the changed set going one to four. Pooled,
the benefit is two town leaks removed across fifty-nine games, bought with a St. Augustine opener
carrying *"I felt a sense of wonder"*, *"of pride"*, *"of peace"* — the arc's signature tic three
times in one opener — in exchange for one fewer term at the same tier.

The reason is structural and I should have written it down before running rather than after. **A leak
retry is just another sample.** Nothing about it makes it better prose than the attempt it replaces.
The gate's entire effect is to take that sample more often, so it inherits the sampler's variance in
everything except the leak. Draw one was not evidence that the prose improves. It was one draw.

My pre-registered cost row was also the wrong instrument, which is more annoying than the result.
I registered runaways-per-switch with a decision rule attached, and pooled it landed at one in eight,
inside the band I had declared undecided. That reading is worthless, because draw two produced no
runaway at all — the median word count actually *fell* — and the openers still got worse. The damage
arrived as thinness and frame repetition. A row keyed at six hundred words cannot see a fifty-two-word
opener. S121 learned that a length row cannot see a good short opener; this is the same blindness
pointing the other way, and I registered the proxy anyway.

Then the user played a game and asked me to pull it.

Canberra/Hall. The feed we handed the model contained *"Aboriginal people have been living in for at
least 65,000 years"* and *"an artificial lake in the centre of , the capital of Australia"*, and the
model did the obvious thing with prose in that register: it copied one of the holes straight through
into a clue the player read. *"a suburb of the Australian capital city of ."* Across the whole corpus,
one clue fed-slice in nine carries a hole and one served clue text in seventeen does.

We had been reading the excision as a cost paid on our side of the wall. It isn't. It breaks the
sentence, it teaches the model that broken sentences are the register, and it reaches the player
unchanged.

The user's fix was better than anything in the kickoff: if we're going to remove words, cover them, so
it's obvious that's what we've done — and if we can't trust the model, do it ourselves. Feed the
article whole, let the model write from coherent source, and mask the terms on the surface the player
reads. Reveal them as the ladder falls: the country when they get inside that band, everything at the
end. Fixed-width blocks, because the length of a word is information.

It went in at the chat projection rather than into the stored string, which is what makes the reveal
free — the projection is a pure function of state and re-runs on every change, so a rung advance
un-covers everything that rung earned across the entire thread at once, including messages already on
screen. Only Pip's prose is masked; the verdict and ladder lines are our own copy and would otherwise
print *"You're in ███!"* at the moment of the win.

Two ladder batches took the hole counts to zero on both rows. The prose improvement is real where the
source is rich, and the empty clue is exactly where it was — about nine in thirty-seven reveals still
serve nothing, *"I saw a monkey."* A clean feed fixes a damaged sentence. It does nothing for an empty
one.

The cost I predicted didn't arrive either. I expected the model, fed the real names, to reach for them
constantly. One clue in thirty-seven needed a block. It turns out the clue prompt's *"never write the
name of the town"* had been doing work the input strip was being credited with.

What did arrive was the fail-open. Batch one served *"a sign that said 'Centre d'histoire de
Montréal'"* at the town rung, with the leak scan reporting nothing, because `detectLeak` has never
folded diacritics — S117 found that hole and left it, correctly, because back then the consequence was
a term left in a feed. Under a mask the consequence is the answer printed on the player's screen. The
design changed whose job it was and nobody moved the rail.

Folding it turned out to be more interesting than expected. The mask has to match on folded text and
hand back the *original* characters, so every index has to survive the fold — and the two platforms
implement folding differently, NFD-then-drop-marks on Android against Foundation's diacritic-
insensitive on iOS. A whole-string fold could shift every later index on one and not the other. So it
folds one character at a time and keeps the result only when it is itself one character, which makes
length equal by construction whatever either platform decides `ø` is. `UpperRungTest` caught my first
draft, where the welded pass returned the folded string and ate the umlaut in `döner kebab` — the
strip's tests earning their keep while the strip was being replaced.

Batch two then surfaced a second hole, and this one reopens something. *"A sign on the sidewalk read
'Bayreuth Shop'"* is invisible to the scan because handed names are scrubbed before scanning, which is
policy and has been since S81. S116 built handed-name stripping and S117 reverted it, and the ground
was mush: excision turns `Køge Market` into `Market`. But a mask turns it into `███ Market`, which is
not mush at all. The option that was struck out is available again on terms it never had. I registered
it and didn't build it.

The methodological finding of the session came from a pass that measured nothing. I ran the mask arm
paired against its control, thirty anchors, seeded — and got `identical to baseline 30/30`, every row
equal to the digit, while the records correctly stamped the flag as false against true. The pass
replays a frozen `itinerary-context.json`, and the strip lives inside the fetch that a replay never
calls. The freeze that makes a place-matched replay a controlled comparison is the same freeze that
removes this arm's variable. Every arm the bench has ever run varied the prompt or the decoder, both
downstream of the freeze; this was the first one upstream of it, and the harness reported it as a
flawless null. I only caught it because I had pre-registered the line *"byte-identical would mean the
arm never fired"*, which I wrote because the leak gate's control row had the opposite expectation.

Two of my instruments were wrong before any of the code was. The leak gate's control row keyed on
attempt zero, when the viability gate moves the pick *before* the leak gate runs — so a game with a
clean attempt zero can reach the gate with a leaking incumbent, which is exactly what Paris did. The
seed offset identifies which retry is which. The same reader also had the rung rule inverted, counting
a country named at the region rung as needing cover, when reaching the region rung means the country
was already won.

And one thing the batches structurally cannot see: nothing records the masked render. The record holds
raw text, so no batch can confirm a block ever appeared on screen. That is S115's rule about a surface
no batch reads, arriving somewhere new.

The session ended with the user playing a game that took twenty-four seconds instead of four. Gillette,
1,353 words, 271 sentences, 8 distinct, *"I looked at the paintings."* two hundred and sixty-one times.
The repetition attractor, still there, with no lever on this model — Apple exposes no repetition
penalty at all. It ran on `mask_answer_terms: false`, because tapping the app icon in the Simulator
drops the `-arm` argument, which is a trap worth writing down.

---

## Session 123 — the mask held its first human read, and everything around it failed

The session was scoped as a playtest of the mask, and the mask was the only thing that passed.

Thirty games, in the end: five played by hand, then three more, then ten scripted, then two more by
hand, then ten scripted again. Zero rail misses across all of them. Where the block fires it reads as
what it is — *"I was in ███. The Pantheon was still a church, and it was still silent."* — and the
sentence around it survives, which was the whole premise. Two partials turned up, and they are a
different kind of thing from a miss: `Kret` printing inside *"the city of Pak Kret"* against the
answer Ko Kret, `glacier` against Fox Glacier. The answer's own distinctive word surviving inside some
other name. No rail was ever going to catch those. The Ko Kret game also printed *"the Big Bangkok
Canal"* and was won on the first guess with a pin in central Bangkok, which is the leak-by-fame policy
working exactly as written and still costing a game.

One thing I could not test, and it is worth being plain about: across forty-eight served clue rows in
the confirming batch, **not one carried a block**. The kickoff asked whether a covered clue is still
playable. It has no answer, because no covered clue has ever been served to anyone.

Everything else the day produced came from a person reading a thread. Nine defects, and not one of
them was visible to any counter that existed when the session started.

The worst was the verdict. The user found it before I did and named the mechanism in one line — *"the
guess response isn't recognising the shape of the game."* The message handed the model the band name
and a gloss and ended *"React to that warmth."*, so it read the temperature metaphor literally and
wrote about weather. But the real failure was structural. A pin in Île-de-France against Switzerland
is a country miss that happens to be 416 km away, which bands WARM, so the message said both *"they
pinned the wrong country"* and *"they have the right corner of the world"* — and the model resolved
the contradiction in favour of the compliment. *"Oh, you're right. I'm glad you guessed the right
corner of the world."* A pin in Finland against Norway, 1,336 km out, got the same. The player is told
they have it when they have not.

The fix was not better wording. It was separating what the ladder says from what the distance says.
The ladder state leads and is categorical — a wrong country is wrong at any distance — and the
distance is a bare magnitude with every evaluative word taken out. The word "right" is not in the
message at any band or any rung now, and a test walks all twenty-four combinations to keep it out.
Then a rail on top, because a prompt is not the place to bet this: a verdict that calls a wrong guess
right is refused, beside the leak refusal, and for the reason that code already gave — it is a false
statement about the state of the game rather than a judgement about quality.

And then the batch caught me having changed half of it. It produced *"Getting warm — that's about the
right sort of distance"* with the band nowhere in the user message, because the system prompt still
said *"you are told how warm the guess is — freezing, cold, lukewarm, warm, or hot."* A promise of an
input that no longer arrives, which is a false claim about the model's own message. It also asserted
*"a guess for which country you went to, and it's the wrong one"* at every rung, so a player who had
won the country was still being told the country was wrong. That is the S94 bug, and it had been
sitting in the system prompt the entire time.

The same batch turned up something worse than any of it. Four verdicts in forty-eight were the model's
own guardrail, served to the player as Pip. *"Oh, I'm sorry, but I'm afraid I can't help you with
that. I'm just a bot, and I don't…"* — in a game whose entire conceit is that Pip really goes. Apple's
guardrail fails closed and nothing downstream was reading the result for it. I wrote a rail from the
four refusals that batch happened to produce, and the confirming batch walked one straight through it:
*"I cannot help you with this request."* Closure by enumeration, on a rail, one session after writing
down that a leak rail cannot be closed that way.

The date took three attempts and the third one is the finding. As its own line at the head of the fed
block it was copied verbatim into three openers in five. Demoted to a bullet, the datelines stopped
and Mataró came back as a three-day diary with three invented dates, the weekday wrong and the day
count wrong, because a list invites enumeration and because the old sentence had quietly been holding
the trip to one day with nothing else doing that job. Moved onto the heading line it still opened
three openers in ten. It was never the position. This block already had the rule written down: it
rounds every temperature, bans clock times and forbids decimals, on the measured grounds that exact
figures get recited rather than felt. The full date was the last precise figure left in it. Fed as *"a
Tuesday in September"* it is nought in ten, and it plays woven — *"I ate at Macey's. It was a Tuesday
in September. I bought a soft-serve cone."*

That middle attempt also broke the weather, and it broke it by changing two things at once. Moving the
date into the bullet list moved the heading with it, and the heading is what tells the model the
bullets are weather. It vanished from two openers in three. I had written the rule about directives
doing double duty into my own memory and then walked into it twice in one edit.

Four of my instruments were wrong before any of the code was, and all four were caught before a number
went anywhere. The mask reader scanned for the word *the*, because it split the anchor label into
words and kept everything over two characters, so an article inside *Land of the Red Rocks* matched
ordinary English. It was also conflating two genuinely different findings — a whole town name
surviving a render is a rail miss, one of its words surviving inside another name is a partial that no
rail was going to catch. The verdict reader scored our own *"You've got it — Switzerland!"* advance
message as an affirmation and reported four failures on a batch with two. The weather fed-rate was
keyed on the heading string, which I had moved twice that day, so it read zero-of-three fed and blamed
the fetch for my own edit. And the date row stopped matching the complaint entirely: against the lean
feed it scored *"It was a drizzly Tuesday in September."* — the date and the weather in concert, which
is exactly what was asked for — as a failure.

The last of those is the one I want to remember, because fixing it looks identical to tuning a counter
until it says what you want. The defence is that the definition moved for a reason that can be stated
without reference to the result: a dateline is identified by its figures, we no longer feed a day
number or a year, so any that appears is the model formalising a date it was never given. And both
rows print, the loose one as an observation and the strict one as the bar, so nobody has to take my
word for which is which.

The confirming read came back with the dateline gone, no affirmations in forty-nine, no entities, no
false wins, no multi-day openers and no rail misses. It also came back with a caveat I could not fix
by running it again: the country rung never banded WARM in either batch, and that is the exact cell
that failed in play. The zero is real and it does not include the cell that broke. What covers that is
the unit test over twenty-four combinations, not the field, and the reader prints its coverage table
so the next person cannot read a clean row as more than it is.

The session ended on a fact check. *"There are ski fields in the Snowy Mountains."* — true, and fed
verbatim from the New South Wales article, so neither confabulation nor leak. Three things are wrong
with it anyway. It breaks the clue prompt's own rule that a region clue must not state what belongs to
one place inside the region, and nothing enforces that clause. Its fed slice welds Climate to Eat to
History under one section heading, which is the S106 weld class arriving on the upper rungs where
nobody had looked. And it is not in Pip's voice at all — the same encyclopaedia register that produced
*"under the control of the Habsburg family"* in Luxembourg and *"Gillespies Beach is a black
sand/quartz pebble beach"* at Fox Glacier. Three anchors, one register, so a pattern rather than a
draw. The weld is the data bug and it has to be measured first, because fixing the prompt would hide
it.

## Session 124 — the map, the button, and the rung with no rail

Three arms built and left off, two defects fixed, and one rail found to have been missing a whole
rung since the rung existed. 758 tests, 729 on Native. Four commits, one four-game playtest, one new
instrument. The baseline was verified first — 735 tests with fresh XML mtimes, not an all-`UP-TO-DATE`
pass reporting the previous session's results.

**The feed welds across sections in every game, and nobody had ever counted.** The kickoff called this
the data bug and the one to measure first, so it was measured first: `read_sections.py` over the whole
recorded corpus finds **652 of 654 upper-rung fed slices spanning two or more article sections — 100%**,
modally three, with only two rows ever feeding one, and the rate is flat from S102 to S123. That last
part is what makes it interesting: it is not a regression anyone introduced, it is what the upper rungs
have always done. `buildRungSlice` joins each section's window with a bare space, so one Provo country
slice runs *"The variety of restaurants throughout the U.S. is remarkable"* into *"much of the
contiguous U.S. has climates ranging between subtropical"* into *"Meetup.com is the most popular
website listing many of these groups"* into *"Its only land borders… are shared with Canada"*. Four
topics, no seams, handed to the model as one description of one thing.

The reader reports a deliberate lower bound and says so in its own output — the record stores assembled
prose rather than per-section lengths, so the section count is derived from the caps and every tie
resolves toward fewer sections. A row reported at two may have spanned three; a row at one spanned
exactly one. That asymmetry is why "100% cross" is safe to state and "modally three" is the softer
claim, and it is in `tools.md` alongside the other three things the tool is blind to — including the
fact that it cannot read the arm it motivated, because the seam changes no length.

The arm itself gives each section its own line and adds no words at all. Not a heading, because a
heading is a token the model can recite onto a player surface; not a bullet, because a bullet invites
list mode and list mode is what a runaway is. A line break is the weakest mark that still says *these
are separate*.

Two bugs turned up inside that one-line change. `dropHeadlessSentences` rejoins its kept sentences with
a flat space and fires on a quarter of all feeds, so it would have silently welded the sections back
together on exactly those — an arm firing while its mechanism sits inert, which is the failure S119
spent a session tracing, and nothing would have recorded that it happened. The repair for that then had
its own defect: attaching each separator to the sentence that follows it loses the seam whenever the
sentence that gets dropped is the one carrying it. A dropped sentence now hands its seam on. A test
caught the second bug, which is the only reason it is not sitting in a batch waiting to be
misinterpreted.

**The arrow was always right and reads wrong.** `bearingDegrees` is the initial great-circle bearing.
From a near-antipodal guess it points north because the shortest path runs over the pole — Mangshi to
New Orleans is nine degrees great-circle against eighty-eight rhumb — and at the country rung that
arrow is the only spatial feedback the player has. A player who reads it as "go east" is not misreading
a bad number; they are reading a good one on a projection that hides what it means. So the fix draws
the path and leaves the bearing entirely alone: `greatCirclePath` walks `destinationPoint` out along
the very number the arrow uses, which is the only way to guarantee the line and the arrow cannot
disagree, and splits at the antimeridian so no renderer streaks a line back across the whole map.

Where it may be drawn turned out to matter more than how. A path drawn to the answer while the answer
is still hidden hands over the exact spot — an arrow gives a direction, a line gives a destination — so
it draws only at the reveal, and `guessPathSegments` is where that is guaranteed, in shared Kotlin,
rather than in two view files that could drift apart. Showing it during play is not a smaller version
of this feature; it is a different one, and it leaks.

The scale bar was an open question rather than a task, and the answer is that the two front-ends
disagree: Android has carried a permanent one since S104 and iOS has none anywhere. Checked, reported,
not built.

**Ask Pip has never once been live.** `clueAvailable` asks whether a guess was spent at this rung that
no clue answered, and `serveRungClueIfDue` answers every miss immediately, so the two counters are level
at every single moment a player could tap the button. The label has read "No clue waiting" for the
entire game since S98. Neither rule is wrong on its own; together they leave nothing. The costing was
the user's call from three, and the middle one won: pressing spends the rung's clue budget but not a
guess, keeping the per-rung ceiling so the pool stays bounded. The risk is not infinite clues, it is
emptying the rung in ten seconds with every guess still unspent.

**Then four played games found two defects that had nothing to do with any of it.** The first opener
served *"I visited the Canyonlands National History Association Bookstore in Moab, Utah"* and recorded
no leak at all. That is not a near-miss: `PlaceContext` carried country, language, demonyms and native
label, and no region whatsoever, so the term was never in the set the scan looks for. The retry even
fired correctly on the first attempt for *United States* and then served an attempt naming the state
instead. The asymmetry is the whole argument — the clue's rail walks the chain and forbids every rung
name at or below it, so a clue has never been able to name the region, while the opener's rail had the
town and the country and nothing in between. By the severity order the repo already ranks on, the
region is the second-worst thing an opener can say and it was the only one of the four with no rail at
all. Eight of 142 corpus games with a region rung name it outright with the scan reading clean.

The fix walks P131 up from the town's own Wikidata item and forbids every hop, because one hop is often
not the rung: Arches National Park's parent is Grand County and Utah is the hop above it, and a county
resolves the region as surely as a state does. It cannot cause mush, which is the thing worth being
sure about — `forbiddenPhrases` feeds the opener's output scan and the mask's hidden set and nothing
else, so a term added there makes the retry fire and never excises a character from the feed.

The second defect was the ending. Gaspé finished on *"So warm! You're almost right on me"* and Amed on
*"It's a bit further north than you thought, and a little bit closer to the sea"* — the second being
worse than merely reading like play continues, since it is directions for a guess that can never
happen, handed out at the one moment they are worthless. The cause was ordering rather than wording:
`spentAfter` was computed after the verdict had already been generated and shown, so the model was
asked to react to a guess without being told it was the final one. Structurally that is every one of
the 155 out-of-guesses games in the corpus. A lexical probe flags 59 of them, and that number is a
floor and a shortlist rather than a count — it missed Gaspé's own line. `endsTheGame` is now the single
definition, asked by the verdict before it speaks and by the ladder ninety lines later.

Two more things were seen and deliberately not acted on. Oulu's opener repeated *"I looked at the old
guns"* four times in fifty words while scoring clean on every counter we own, and named the answer
inside *Oulu Castle* with the scan reading empty — the documented class where a handed name swallows
the forbidden phrase inside it. Apple exposes no repetition penalty, so there is no lever, and one case
is not a finding.

What this session did not do is run a batch. All three arms have zero batch reads. Worse — and this is
the thing S125's merge has to state out loud — `path` and `askpip` **cannot** be read by a ladder batch
at all: one is a render and the other needs a person to press it. They are playtest-only instruments,
and only `seam` is a batch question.

---

## Session 125 — the loop nobody could count, and three arms come home

This was supposed to be the merge-and-clean-up session, and it was, but the thing worth writing down
is what turned up while looking for something else.

The clean-up went first and immediately contradicted its own brief. The kickoff's rule was *"a deleted
arm is a number nobody can reproduce"*, and that is half right in a way that decides how much you can
throw away. A session record does not store the arm's **name**. It stores the resolved field values —
`opener_rail`, `sampled`, `angle_policy`, and so on — and there is no `arm_label` key anywhere in the
corpus. So every record stays completely readable after its arm's name is deleted; the provenance is
*in* the record. What a deletion actually breaks is a doc that says *"run `-arm seeded-passedpins`"*,
which is the **re-run**, not the **read**. Once that was clear the mitigation became obvious and
cheap: write the `copy(...)` line for every removed arm into an archive file and delete freely. The
second premise did not survive either. The brief wanted `ArmRails` fields deleted because the label
*"grows a token per field"* — but the label appends only fields that are **set**, and the longest live
label in the whole table is 48 characters. Deleting a field would have moved the record schema to buy
nothing. So that half was dropped, and said so.

Then the playtest, and the real finding. Four games came back with two of them collapsed into
repetition — one opener saying *"I felt like I had seen a lot of things. I felt like I had learned a
lot."* about sixty times over 2,700 words. The obvious reading is a regression. It is not. A fresh
n=29 batch on the shipping arm put runaways at 7% and openers repeating a sentence three or more times
at 10%, and a per-session sweep of the whole Apple corpus put that rate between 5% and 20% **flat from
S111 to S125**. Two in four was an unlucky draw.

What makes it worth a session is *why nobody knew*. `looping` — one sentence occurring three or more
times — has been computed in the opener pick key since S113. It was never serialised. Fourteen
sessions of records, roughly one opener in ten repeating itself, and not a single batch reader could
count it, because the field never left the process that computed it. This is the S115 class in a new
place: a surface no batch reads keeps its defects. The first commit of the fix was one line adding
`looping` to `OpenerPickScore`.

The gates cannot catch it and the reason is instructive. There are two — viability (does the opener
name enough fed items) and leak (does it give the answer away) — and both answer the same way, by
generating again. A runaway passes both: Washington D.C. shipped 1,750 words with one sentence
repeated **82 times**, leaked nothing, named five fed items, and got **one attempt**, because nothing
asked for a second. And where a gate did fire, it made things worse: Copenhagen's leak gate generated
a 151-word retry that ends cleanly and leaks one fewer term, then discarded it, because the gate
accepts only a *perfectly clean* retry. That is S121's measured rule — 42 of 43 strict improvements
ship the worse opener — arriving in a live game. `looping` does exist in the pick key, but only as a
**ranking** term, and 15 of 29 openers had exactly one attempt, which makes every ranking term inert.

The fix is a trim rather than a third gate, and the argument for that is worth keeping. Apple exposes
no repetition penalty, so there is no generation-side lever at all on this route; and a retry, as S122
established for leaks, is just another sample — it would loop at the same rate. A trim is
deterministic and costs no generation, which matters on a surface a player waits for. The question was
whether throwing the tail away throws anything good away, and that turned out to be measurable: the
words *before* the first repetition were 377 for Washington D.C., 724 for Copenhagen, 288 for
Sallandse, 129 for Munga-Thirri — against a corpus median opener of 138 words. Every one of them is a
normal opener with a broken tail welded on.

The evaluation is the part I would repeat. A deterministic transform does not need a batch. Rather
than spend thirty minutes learning the firing rate of a pure function, the real Kotlin function was
run offline over all 1,769 Apple openers in the corpus: inert on 87%, fires on 12%, after-trim median
155 words. That read also fired the pre-registered risk row — 41 of 214 firings leave under 60 words —
and reading it correctly changed the design. Those openers never *had* more than 60 words of content;
the loop starts early and the trim exposes a thin opener rather than causing one. But it exposed a
genuine flaw: the gates were judging the raw text while the player sees the trimmed text. Washington
D.C. names five fed items across 1,750 words and sails through viability; trimmed, it may name none.
So the trim moved **above** both gates, and the existing viability gate now catches the degenerate
cases and buys a retry. No third gate was needed — the machinery already existed, and the change only
stopped it being lied to.

Two smaller things from the playtest are worth recording because both are instruments failing at their
one job. The first two attempts to play the `path-askpip` arm ran on `default`, because launching from
the icon drops the `-arm` argument — the same failure S123 hit on ten records out of ten. The badge
that exists to prevent exactly that was rendering the full 44-character label in a toolbar slot that
fits about five, so both arms displayed as `v11_…`. An instrument that cannot separate the two arms it
is watching is not a check. And the game still did not end cleanly: S124 hoisted `spentAfter` so the
verdict would *know* it was the last guess and told the model so, and the model still produced *"Well,
you were close, but not quite there"* at 857 km, after *"I've been trying to keep my distance from
you… I'm sure you'll find me eventually"* — Pip as a hider, which the conceit forbids outright.
Telling the model is not the same as not asking it. The two terminal lines the playtest had no
complaint about were the two that were already deterministic, so the last guess is no longer asked of
the model at all.

The session ended with three arms merging into the default on the user's call: the great-circle path,
Ask Pip, and the mask. The mask is the one that matters. Its argument is a single played game —
San Francisco/SoMa — where the strip removed the town from the fed prose, leaving *"which sailed
between and various Asian Pacific ports"* and *"the entry to Bay"* for the model to copy verbatim onto
the player's screen, **and** left the town standing in a handed item name three lines later, where
`detectLeak` is structurally blind to it. The excision paid the full cost and bought nothing. Under
the mask the feed's forbidden list goes empty, the article arrives whole, and the terms are covered at
the projection by a block that keeps its slot — and the cover reaches inside handed names, which is
the swallow the scan cannot see. There is already a record in the corpus showing `Rochester Institute
of Technology` rendered as `███ Institute of Technology`. What shipped unread is the clue side: a
covered clue has never once been served, 0 of 48 rows, so the first one a player sees is the read.

One last thing the merge taught. `seeded-rotate-no-short-note` had quietly been doing two jobs — S120's
closed prose arm, and the live bench control for the default — and they were identical only for as
long as the default happened to equal that composite. The merge broke the coincidence silently: the
default gained rails and its own control did not. They are two names now, and the control is derived
from the default rather than rebuilt beside it, so it cannot drift again. The thing that caught it was
a label-stability test written one commit earlier from labels **printed before** the refactor, which
failed the moment the merge moved them. Fixtures written by reading the code would not have caught the
change the code was about to make.

## Session 126 — the usable build, and the numbers that were not

The session was ordered by measured defect rate rather than by which arm was next in the queue, which
meant the first job was re-measuring the rates. Three of the four came back where they were. The
fourth was wrong by about seven times, and it was wrong in a way the standing rules already name.

The carried figure said that around 35% of served clue rows were empty or eight words or fewer. It is
5.1%. The counter behind the 35% scanned every served row for its word count, and 258 of the 1,601
served rows carry no words at all — because they are image clues, a different channel that has never
had any text to count. S108's own rule says a new channel's rows must leave the old reader before its
counters run, and specifies the condition: only if they carry no words. That is exactly the condition
these rows satisfy, and the rule failed in the session the image channel landed. It is also why the
defect appeared to have a birthday at S108. Take the image rows out and S108, S109 and S110 are all
zero, and the S111 line — where the generator goes Bonsai to Apple — stands alone and cleaner than
before: nothing in 717 Bonsai rows against 68 in 626 Apple ones. Still confounded, because the
front-end, the harness and the prompt all moved at S111 too.

Two things about that correction are worth keeping. The first is that reading the 68 kills the lead
the session was handed. Refusal-adjacent minimal compliance — *I was there.* — describes two of them.
The rest are specific and grounded: *I saw a mastodon skull*, *Sacsayhuamán sits at an altitude of
3,701 meters*, *I ate Mopane worms and Seswaa*. Those are good clues that happen to be short, and two
of them arguably leak. A length row is blind in both directions and this is the blind end of it.

The second is that the reader I wrote to fix the mistake made the mirror of it. I excluded the image
channel by keying on the image fields — but the channel is defined by carrying no words, which is what
the rule actually says, and 171 rows carry an image *and* text because a picture gets attached to the
clue that named a fed item. The denominator came out 15% short. Every conclusion survived and one row
got better: the fed-slice comparison came back at 142 against 150 words, almost exactly the 142
against 151 the kickoff had carried, so that figure had been right on the correct denominator all
along and mine was the one that moved. Generalise by what makes a rule true, not by the shape that
satisfied it — the same sentence, fired on the reader written to obey it.

What the corrected set gave instead of a lead was a mechanism. A retried clue is about three times as
likely to be thin, 16.9% against 7.5%, p=0.0003, with the median falling from 25 words to 17. And no
served row in the corpus carries a leak at all — 0 of 626 — so every clue retry is fired by the naming
bar and never the leak bar. `MIN_CLUE_NAMED` is 1, and 30 of the 56 gated thin rows named nothing. A
short clue names fewer fed items, so it fails the bar, becomes the fallback, and is served anyway when
the retry cannot beat it. The thin clue is the gate's own reject, handed to the player. Nothing was
built on it: the section said diagnose, and the fix's read is pre-registered, including the row it
could buy its win with — a longer kept candidate has more surface to leak from, and that surface is
currently perfect.

The real empty clue turned out to be somewhere else entirely. It is not a served row at all, it is a
drop: *every attempt came back blank*, 36 times on Apple against once on Bonsai, and entirely at the
TOWN rung — zero at REGION, zero at COUNTRY. Two hypotheses died quickly. `trimToLastSentence` cannot
be eating unpunctuated clues, because it returns its input unchanged when there is no terminal
punctuation. Sampling cannot be the cause, because top-k at 0.5 was already the default at S118 and
S119, which recorded no blanks in 94 generations. And then the wall, which is the finding: the clue
loop catches a throwable into `null`, so a guardrail refusal, a context-window error and a genuinely
empty completion are one indistinguishable row on disk, written as *every attempt came back blank* —
which is not a measured reason but the else-branch of *did anything leak*. Log the reason at the
boundary that destroys it. The rate is real, Apple-only and TOWN-only; the cause is not in the corpus
and no amount of re-reading will put it there.

Step zero's own number was wrong, and it is the nicest small example the session produced. The kickoff
said to expect 777 tests and showed its working: 777 = 21 + 756, add them up. The sum is exact. The
operand is not — 756 is the Native count being used as the shared count, and shared is 765, with
Native running 756 of them because nine are JVM-host only. CLAUDE.md had it right the whole time, so
the two documents disagreed by exactly those nine, and the check that exists to catch a miscount could
not see it, because the check is *does it add up*. Add the components up names the operation, not the
operands.

The loop trim's control row turned into a proof. `trimAtLoop` decides whether to cut by counting one
way and where to cut by walking another, and only the first half is character-for-character the
detector's notion — if the walk never re-finds the sentence the count found, the function returns the
text unchanged and a looping opener ships whole, indistinguishable in the firing-rate report from a
healthy one. S125 measured the rate and never the agreement. Measured now over 1,774 recorded openers
it is zero and zero in both directions, which settles the pre-registered control — *on a non-looping
opener the arm must be byte-identical to default* — statically over 1,560 openers, rather than
sampling about 26 of them in a batch. A deterministic transform needs no batch; its control needs one
even less.

Which was fortunate, because the batch could not answer its own rows. The trim fired once in thirty.
And the comparison it was supposed to be read against is invalid: S125's default batch was taken with
`mask_answer_terms` off, and the mask merged into the default at S125, so the two batches differ by
the trim *and* the feed. The one firing did exactly its job — Ózd, 2,288 raw words down to 208 shown,
well clear of the 60-word floor — and neither of the two openers that came in under 60 words was
trimmed at all.

The clue batch is where the session earned its keep. The first covered clue ever served arrived in the
first ladder game: Ottawa, *The ███ and French languages are the only official languages in the
country*, with the clue's own scan reporting no leak. The block is over **English**, and French — the
more identifying of the two by a distance — is left standing. There are deliberately two language
rails and the code says so in its own words: the clue's rail frees a language shared widely enough not
to resolve the country, the opener's forbids it outright, *same term, two surfaces, opposite answers*.
The mask built its hidden set from the opener's rail and applied it to a clue. The record proves the
disagreement without any argument at all, since the same word is cleared by one rail and covered by
the other in the same game on the same surface. `PlaceContext.languageIsShared` was already the single
definition; the mask had simply never asked it.

`seam` is the session's cleanest example of reading a table wrong. Row by row it looks like a win with
one bad row: no thin clues at all where the default had four, a median eight words longer, no leak
drops — bought with a blank rate that doubles, and not significantly at that n. But a thin clue and a
blank drop are the same event, *the model produced nothing usable*, separated only by which side of
the naming bar it landed on. Four plus three is seven of 67; zero plus seven is seven of 58. Seam does
not reduce the failure. It moves it across the gate, from a thin clue the player reads to a rung that
says nothing. Which of those is better for a player is a real question, and it is not one a counter
can answer.

The playtest produced the session's sharpest lesson, and it is about me rather than the model. Two UI
changes were committed with a green build and 791 passing tests, and both were wrong on screen. The
mask's `TextRenderer` was correct and never ran, because `.textSelection(.enabled)` sat on the whole
bubble and a selectable Text renders through a path that never reaches a custom renderer — and I had
introduced that line myself, "fixing" a typecheck error by making the modifier unconditional when the
conditional version was the point. Behind it, a second fault: the blur filter was added to a context
and then a bare fill was issued, so nothing ever crossed the filter. And the flag's covering blur
existed only in the KDoc I had written describing it; the actual mechanism was a 64-pixel thumbnail,
which is precisely the mistake that same commit's comment warns about, made one size smaller. A
doc comment describing a mechanism is not evidence the mechanism exists.

Verifying it needed the check to be made deterministic. Seven `-play` launches produced no masked
opener, because the mask only fires when the model names the answer, and a pixel detector written to
screen the screenshots kept catching photographs — a dark photo and a dark bar differ by shape, not by
darkness. A temporary demo screen rendering a fixed covered paragraph and two flags settled all of it
in one shot, including the row nothing else tests: a picture with no `revealUrl` must stay sharp, and
it does. The honest limit went into the record beside the fix. Blur cannot make Japan anonymous — one
red disc on white becomes a pink wash with no shape, but it is still a pink wash, because colour is a
flag's content and blurring does not remove colour. The reveal gate is what makes it the player's
choice; the blur only stops it being free.

The last decision was the user's. Pip wrote *I'm proud to be from Buffalo*, which breaks the conceit
outright — Pip visits, Pip is not from anywhere. Measured across 1,244 openers it is eight hits, one
of them a false positive, so about 0.6%, always the same frame. The prompt lead was there for the
taking: the user message opens *You are in United States*, a state of being that sits ambiguously
between visiting and residing, directly beside an instruction to lean into local particularity. It was
accepted rather than fixed. It is what feeding retrieved prose costs, the source being written from a
resident's vantage, and it sits with leak-by-fame and prefer-leaks-to-mush as a known, measured,
priced cost rather than a defect awaiting a rail. CLAUDE.md carries the line so that no future session
spends a batch re-opening it.

## Session 127 — the instrument, and the refusal nobody predicted

The session had one job and the kickoff was blunt about it: 4% of TOWN clues drop with no
recoverable cause, so build the instrument before touching anything else. The defect was
known and small. A clue attempt runs inside a `try`; the `catch` returns `null`; a completion
that normalises to nothing also becomes `null`; and downstream a single `if` writes *"every
attempt came back blank"* whenever no leaked term was recorded. A guardrail refusal, a
context-window error and an empty completion were one row on disk. Thirty-six Apple drops in
the corpus, all of them TOWN, none of them diagnosable.

What the kickoff did not know is that the collapse ran in both directions. The variable
holding the leaked terms was assigned only on a non-blank attempt, which means a first
attempt that leaked followed by a second that came back empty was written down as *"every
attempt leaked"*, with the first attempt's terms and no trace of the second. The blank
vanished and the drop was attributed to a term the last attempt never produced. So the
number that motivated the session — thirty-six of eight hundred and ninety-eight — is a
ceiling on two mixed populations at once, and there is no way to separate them after the
fact, because the reason was destroyed at the boundary. That is the whole argument for
recording per attempt rather than summarising: a summary variable cannot describe a mixed
pair. It can only describe whichever attempt wrote to it last.

The instrument is a list of six outcomes, one entry per attempt, in order, on every clue row
— dropped and served alike. Threw, with the throwable's type and message. Returned empty.
Blank after normalisation, which is ours and not the model's, and is kept separate for
exactly that reason. Leaked, with the terms. Named nothing, with the score. Served. The drop
row's human-readable note is now derived from that list instead of from a variable, and it
stays deliberately low-cardinality because the reader groups drops by it. Null means the row
cannot answer — every record written before this session, and a pool-empty drop, which never
reaches the generation loop and so has no attempt to describe.

Reviewing my own diff before committing turned up two defects, and the first is the more
instructive. The leaked terms were being packed into the detail field with `joinToString()`
and split back out on `", "`. That string is the separator and it is also a substring of
`Washington, D.C.` — which is the exact anchor whose drop row made S97 record the leaked
terms in the first place. A field that corrupts the one case it was built for is worse than
not having the field. They are a list now, and the regression test uses that anchor.

Three things then looked like findings and were mine. Before spending a batch I checked the
instrument was actually in the installed binary, because this project has been caught twice
by a green build that changed nothing. `strings` found none of it, which reads exactly like
the code did not ship. Kotlin/Native stores string literals as UTF-16LE; searching both
encodings found everything, and found the old wording gone. Three backticked test names
contained commas, which the JVM accepts and Kotlin/Native rejects outright — the Android host
run was green on all of them. And when a planted validation fixture disagreed with the reader
about a count, the reader was right: the fixture had overwritten the note on a *never reached
the player* row and promoted it out of one bucket into another. Checking that rather than
explaining it away took one command.

Then the batch, and the answer was on nobody's list. Six of six throws are
`unsupportedLanguageOrLocale` — Apple's own named generation error, mapped faithfully in the
narrator — and zero are guardrail violations. The kickoff had carried the guardrail as the
live hypothesis since S123 caught it shipping as the persona, and the pre-registered read
named it as the thing to look for. It is not there.

What makes the result sharp is the contrast inside it. The refusals are two anchors, Košice
and Tykocin, one Slovak and one Polish. Ten of the twelve anchors threw nothing at all, so
the 9.4% that falls out of three-of-thirty-two is not a rate: it describes a uniform failure
that is not happening. And the openers on those same two anchors were fine — twenty-one
opener attempts across the whole batch, zero errors, Košice writing a hundred and seventy-two
words and then two hundred and fifteen. Same model, same session, same place: the model
refuses the TOWN clue and writes the opener. So it is not that the place is unsupported. What
differs is the prompt, and the TOWN clue's feed is the shortest and the most proper-noun-dense
of any rung. Hanoi's fed items carry `Hoàn Kiếm` and did not refuse, so it is not simply
non-ASCII either.

That is a hypothesis and it went into the record as one. The pre-registration written before
the batch says explicitly that a result neither branch describes is a finding to write down
and not a licence to pick whichever fix the numbers happen to favour, and nothing was changed
on one batch of twelve. The two branches it did offer — refusals meaning one defect with one
fix, empty completions meaning a decoder problem — are both wrong in their particulars, which
is the most useful thing a pre-registration can do.

The instrument itself read clean, and the one row worth noting is the one that carries no log
at all. Twelve of sixty-three clue rows have none, and all twelve are the unit image channel:
country rung, no text, a flag, no generation. Null, correctly, rather than an empty list
claiming a loop ran and did nothing. That distinction is the fourth or fifth time this arc has
had to draw it, and it is the same one that `typed_forbidden` and `named` already carry.

The session closes with the Android front-end four model-agnostic commits behind iOS — the
mask's rendering, the antimeridian camera fix, the deterministic ending, and S115's playtest
four — and with a comparison the next session wants that has a confound worth naming in
advance. iOS runs Apple and Android runs Bonsai, so a side-by-side game varies the front-end
and the model together. There is no Bonsai route on iOS to control it with. The comparison is
worth running as a UX comparison and worth refusing to read as a content one.

## Session 128 — the arm the app played

The session was scoped as a port. Bring Android level with iOS, then play both at once and see
what the two front-ends feel like side by side. The kickoff had audited the divergence with a
symbol grep and found two concrete player-visible gaps — no mask rendering on Android, and a
reveal camera that never calls `revealBounds` — plus S115's four interaction items that were
never carried across. It also said, in bold, that a symbol grep is blind and every row should
be confirmed by running the app rather than by re-running the grep.

Running the app is what turned the session into something else.

`GameSession` takes its rails as a constructor parameter, and that parameter has a default of
`ArmRails.BASELINE`. The default is not sloppiness; it is load-bearing and the class doc
explains why. A default-constructed `ArmRails` is byte-exact with what S111 ran, so the Bonsai
baseline is untouched by construction and no record can be misattributed to an arm it did not
run. Every argument for having that default is a good one.

`WendApplication` never passed an arm. iOS does, by a different route — `OpenerView` resolves
`armRailsNamed(nil)`, and S121 pointed the null case at `ArmRails.DEFAULT` when it moved what
an unnamed launch plays. So S121 moved the default and one of the two front-ends followed it.
The other kept taking the parameter default, silently, for seven sessions, on the platform
nobody had opened since S124.

Five rails were dark because of it, and they are not obscure ones. The mask that S125 merged
after a played game. The great-circle path from S124. The Ask Pip button, which S124 had
established was structurally dead and S125 had fixed. The rotating opener angle. And
`V11_NO_SHORT_NOTE`, the opener rail that removes the anti-florid paragraph. A sixth, `sampled`,
is in the diff between the two arms and is inert on this platform, because `BonsaiNarrator`
hardcodes its top-k and top-p and never reads the rails at all — naming it as a change would
have been a claim about Bonsai that is false, and the write-up says so rather than counting six.

What makes this worth more than a one-line fix is what it did to the kickoff's audit. Three of
the four rows in that table were right about the symptom and wrong about the cause. The mask
does not render on Android — true, on the arm it was playing — but `maskForbidden` is applied
in `commonMain`, inside `toChatItems`, which the Compose front-end has called since S114. The
render was there the whole time. The reveal camera does not call `revealBounds` — true, and the
consequence is not the one the kickoff named. Android never framed an antimeridian pair the
long way round because Android never framed a pair at all; it centres on the answer at a fixed
zoom, with an S62 comment saying the box fit was deferred as a playtest polish. And two of
S115's four interaction items turned out to be already present, the draggable split and the
zoom buttons.

That is a failure mode worth naming, because it is not the one the standing rule about symbol
greps describes. The known blindness is that a grep misses an inline fully-qualified use or an
API needing no import — it fails to find something that is there. This was the other direction:
it correctly found nothing, and the nothing meant *present but switched off* rather than
*absent*. Both produce a real defect on screen. Only one of them is fixed by writing code. Had
the session opened by writing the two renders the table asked for, it would have shipped
duplicate implementations of things that already existed and left the actual cause in place.

The fix is at the call site, and deliberately not by naming `ArmRails.DEFAULT` in
`WendApplication`. Naming the constant works today and reproduces exactly this drift the next
time the default moves. Routing through `armRailsNamed` leaves one place the decision can move
from, and lifting the value to a top-level `val` makes it assertable — which mattered, because
the original failure was invisible from every direction available at the time. The build
passed. Seven hundred and ninety-nine tests passed. The symbol grep found the capabilities
present in shared code. And the app had no badge naming its arm, so a playtest could not have
been read against the wrong arm because there was nothing to read.

Three independent confirmations, none of them the grep. The badge prints `default`. The
prompt log reports `Opener angle for Cape Town: EATEN` and later `Dhilba Guuranda–Innes
National Park: WATER`, where `BASELINE` gives `CALLER` and therefore the same weather cell every
game — which incidentally answers S119's worry that `ROTATE` collapses to `viable[0]`, since it
plainly rotated. And the system prompt logs at 923 characters, which is `V11_NO_SHORT_NOTE`
assembled from its nine constituent parts, against 1198 for `V11`; the difference is the
275-character short-note paragraph. Reading the diff would have been an argument. Assembling
both rails from source and comparing against what the device printed is a differential.

The batches then said the same thing in the records. Eleven of twelve pulled games carry
`V11_NO_SHORT_NOTE mask path askpip` in `arm_rails`. The twelfth carries no `arm_rails` at all,
which turned out to be a stray from an older build sitting in the emulator's storage — a
reminder that a pulled directory is not the same as a batch, and that the denominator wants
checking before the numbers do.

The second half of the session was the two covered states, and both were saying something
untrue to the player.

The hint under a covered picture said *tap to look closer* whatever was underneath. That is the
right sentence for a photograph of a thing a clue named. It is the wrong one for the unit rung's
flag, and the user's instruction was to make it explicit — say what is being offered. The noun
is now decided in `commonMain` rather than per platform, for the same reason
`RungKind.huntingQuestion` lives there: the unit channel degrades P41 to P94 to P158, and a
front-end mapping that itself is a second chance to call a coat of arms a flag. The fallback
exists so an unrecognised property degrades to the sentence that is true of any picture instead
of guessing.

The mask drew on Android as three solid block glyphs — a hard black bar. S126 had already
replaced that on iOS with a frosted rounded block, on the reasoning that a black bar reads as
the text having been destroyed, which is precisely the impression the mask exists to avoid,
since the entire argument for covering rather than excising is that the sentence survives. The
port carries the meaning and not the drawing: Compose has no cheap backdrop blur below API 31,
so the softness is a wider low-alpha halo behind the block. The glyphs are never painted at all
— the run is styled transparent and the pill replaces it, because a translucent fill drawn over
a black bar shows the bar. And the block is drawn over the run's own laid-out bounds, which is
what keeps the fixed-width property: three characters however long the covered phrase was, so
the pill cannot leak the length of the answer.

Then the flag, which is the finding the session did not expect twice over. The preview renders
the real Commons URL at `UNIT_IMAGE_BLUR_WIDTH`, and the South African flag came back
completely legible. Chevron, hoist triangle, four colours, under a caption offering to reveal
it. S126 had taken the width from 64 to 12 precisely so the source would carry barely more than
its colour fields, and its own KDoc says why that alone is not enough: *neither alone was
enough, and the width is the half that can be decided here*. The other half is a render-side
blur. iOS has one. Android does not. Colour survives any downscale — which is S126's own stated
reason the raster could never be the covering mechanism — so on Android the cover did nothing
whatsoever, and a flag resolves the country outright. The whole design argument for the covered
state is that a flag should be the player's choice rather than an announcement, and on one
platform it was an announcement.

That is the arm finding one layer down, and the same rule fires on it: a constant is a rail
too, and 12 was tuned against a render only one front-end has. The fix is `Modifier.blur` at
42.dp, matching iOS's radius, applied to the covered raster rather than the sharp image so the
sharp bytes still never reach the device until the player asks. The interesting part is the
floor underneath it. `Modifier.blur` needs API 31 and `minSdk` is 26, so on three API levels it
does nothing at all, and a scrim tuned to sit on top of a blur would leave those levels looking
straight at the flag. So the scrim branches — light where the blur runs and it is frosting,
heavy where it does not and it is the entire cover. Two different jobs, two values, rather than
one compromise number that is too weak on one side and too opaque on the other. And the old
comment's fear about `Modifier.blur` — that below 31 it silently renders the sharp photograph —
does not apply here, because the covered source was never the sharp image.

The radius was picked by looking, twice. At 20.dp the chevron and the dark hoist triangle still
read clearly. At 42.dp the shape is gone and what is left is a colour wash.

Which is the other methodological thread of the session. S126's entry in the standing rules says
a defect only running it can find is not reachable from a passing build, and adds that waiting
on a draw which fires about half the time is an unbounded gamble. Measured here, a covered term
appears in three of twelve played games, and a game costs about seven minutes on emulator CPU.
So the drawing gets fixed input: a preview at the top of dev tools with a covered bubble, an
uncovered one, and a covered flag, built by running the real `maskForbidden` rather than by
typing block characters — because a hand-typed block would keep rendering happily after the
policy stopped producing one.

That preview earned its keep immediately by killing an assertion I had written and believed.
`ChatThreadView.swift` gives two reasons for matching on the mask glyph rather than on the
three-character block string. The second is sound: a change to the block's length cannot
silently stop the match finding anything. The first says an adjacent pair of covered phrases
still reads as one run — and `maskForbidden` cannot produce an adjacent pair, because
`leakRegex` is word-boundary anchored, so `RomeTurin` masked with `Rome` and `Turin` comes back
untouched, zero blocks rather than two. The merge branch is defensive, which is fine, and the
test now says that on a hand-built string rather than implying the policy makes them.

Two batches ran, ten games on Apple and nine on Bonsai, both on the default arm, both fresh
draws. The structural rows are healthy on both and hold the interesting comparison at arm's
length: the band scale spreads below the country rung on both, every wrong-country pin on both
was voiced at the country rung so the S95 routing holds on Bonsai as well, and Android's
pre-generation is working — nineteen of thirty-five clues served without a wait, median zero
seconds, against the S97 baseline of none out of twenty-two at a median of thirty-three.

The row the session was supposed to answer is still unanswered, and the reason is worth
recording carefully. S127 left prereg row 4 — Apple against Bonsai, per outcome — as S128's
first row, with the prediction that llama.cpp has no locale guard and would throw none of the
refusals S127 found on the Apple side. Bonsai threw none. So did Apple. Zero
`unsupportedLanguageOrLocale` and zero guardrail violations across both batches, with every
single drop on both platforms being a leak that never cleared. That is not a confirmation, it is
a null on a cell nobody visited: S127's refusals clustered on Košice and Tykocin, and neither of
these draws contained a Slavic-Latin-script anchor at all. Kazincbarcika came closest and played
through cleanly. The row needs a draw that actually contains the anchor type, and saying so is
better than quoting a zero.

The Android batch is nine of ten, and the missing game is mine. I wrote the completion condition
as ten games started plus a record count that had stopped moving. Game ten had started, which
satisfied the first half, and had not written anything yet, which is why the count was still —
so the monitor fired, I pulled the records and cleared the device, and then force-stopped the
app for an install while it was still playing. The tool in this repo that does the same job
carries a comment describing this exact failure, from the session where it truncated an arm to
three of twenty games, and states the correct condition: a batch is done when every anchor has
produced either a record or a failure. Key on what is written, not on what has started.

## Session 130 — the options session: the game goes up before the app

S129 laid the board out and S130 was meant to choose from it: seven routes, from a blog post and
call it, through a hosted daily game, to a fully on-device app in the store. The kickoff asked for
four external facts to be checked first, because every route rested on at least one of them, and
two had moved since anyone last looked.

Apple had opened its Private Cloud Compute model to third-party apps in iOS 27. A bigger model,
free at our size, metered against each player's own iCloud account rather than ours, reachable by
what is reportedly a one-line change from the on-device session. Of everything on the board this
was the route most clearly unblocked — and the only thing still standing between it and us was a
£99-a-year account and a form. On Android the built-in model had reached Beta with a long device
list, but it now refuses to run unless the app is the foreground app, which rules out the overnight
generation S109's run store was designed around.

The user's answer to the unblocked route was not to take it. The reasoning was a product judgment,
not a technical one: the idea is not novel or good enough to justify spending money just to find
out. That reframed the whole session. The question underneath every option was never *which model*
or *which store* — it was whether the game is any fun, and in 129 sessions nobody who did not
already know the answer has played it.

So the decision collapsed onto the cheapest thing that could answer that. Ten pre-generated games,
written host-side by a strong model from the same retrieved place data the bench feeds, served as a
static page on GitHub Pages, played by people who do not know where Pip went. It is O4's hosted
shape — which reverses S109's insistence on unique per-player runs, and is recorded as reversing it
— at the size of a test rather than a product. The user's own phrase for it was two birds with one
stone: the fun test is also the public demo of the game.

It lives in a separate small public repository. The bench repository is private and stays that
way; the user's point was that the public face can show the game, and later the write-up, without
handing over the method that produced it.

And the bench stops. S129 had named the drift plainly — 108 sessions extending instruments after
the write-up was last touched — and the decision this time is that no new instrument, rail or
reader gets built. The backlog in `carried.md` becomes a list of open questions for the write-up
rather than the default answer to *what next*. What the session did not do is schedule the write-up
itself, and that is worth saying, because an unscheduled write-up is exactly the gap the last drift
came through.

## Session 131 — planning the web game: the demo, and the test that rides along

The session was meant to plan a fun test, and the user turned it into something slightly different
partway through. Asked how testers' results should get back without a backend, the answer was to
just store them — and then: *"we are focused on testers but really this is just a demo of the product
that the blog post describes."* That reframe matters more than it sounds. A fun test that fails comes
down; a demo whose test fails stays up and tells a different story in the blog. So the
pre-registered stop criterion survived, but what it now decides is the write-up's conclusion, not
the site's existence.

The other choice that widened the plan was the blind read. The kickoff offered one on-device model
against a strong one; the user asked for both on-device routes. That makes the read three columns —
Apple on the simulator, Bonsai on the phone, and a strong model replaying the exact prompts Apple's
records already carry — which is fair on input for one pair by construction and, for Bonsai, only as
fair as the bench's place-matched capture turns out to be on Android. The tie-break goes to Bonsai,
because if anything gets built after this it is an Android app, and the story should run on the
route that would ship.

Two things surfaced from simply looking at records. A game record has grown from the 3.2 KB S109
measured to about 45 KB, nearly all of it method — so the export copies fields in by name and nothing
else. And the batch that writes whole games only records the clues its automatic player happened to
ask for, which a hosted game cannot live with. If the records cannot supply every rung's full set,
the bench needs one generation mode, and the plan names that as the only change it allows.

The neatest idea in the plan is the smallest: a static page cannot reverse-geocode a pin, but it
never needed to. The game only ever asks whether the pin is inside the answer's country or region, so
each game ships the answer's own boundary and the browser does the rest.

## Session 132 — the generation run: three facts, one mode, and a model that moved

The plan said to read three facts from records before building anything, and all three moved the
work. The worry that the records kept only the clues the automatic player asked for turned out to be
wrong — every generated clue is written down — but a different hole sat right beside it: when a game
ends on a bullseye, clue generation is cancelled mid-flight, and half the won games had lost their last
town clue. The clue prompts the plan said would have to be rebuilt were already on disk, byte for byte.
And the place-matched replay the three-way comparison depended on had only ever replayed openers; no
platform could play a whole game over a list it was handed. So the plan's single allowed bench change
became one generation mode that does both jobs.

The Apple arm then failed every game. Nothing in the code or prompts had changed — the Mac had. The
iOS simulator does not run Apple's model itself; it hands every request to the host's, and after the
host's operating-system update the old simulator runtime asked for a prompt template the new model no
longer had. A newer runtime worked first time. The practical consequence is a quiet one with a long
reach: the Apple numbers from here on are a different model from the one every earlier Apple result
was measured on, and nothing in the app can see that, because it cannot read the model's version on a
simulator.

Starting the export found two more things, both the same shape. Clues that were generated and never
shown had always been recorded without their mask, and the win area was not recorded at all — neither
had mattered, because nothing before the web game ever served those rows. Both are written down now by
the same Kotlin the game uses, so the page copies them rather than re-implementing the rules. The
Apple arm ran again on the fixed build, all fifteen games, every clue carrying what the page needs.

## Session 133 — the three arms: one country each, and a strong arm dealt against the wrong opener

The session generated the rest of the comparison the web game rests on: the same fifteen places written
three ways — by Apple's on-device model, by the small Bonsai model running on an Android emulator, and by
a strong cloud model given exactly the prompts Apple was given. Before that, the user changed the places
themselves. Fifteen random draws had produced three American towns, two Canadian and two Australian,
and in a guessing game a repeated country is a repeated answer. The later repeats were dropped and
replaced, slot for slot, by walking fresh random draws in order and taking the first new country each
time — so the set stayed drawn rather than chosen.

The strong arm turned up the session's real finding. The plan had already noted a wrinkle: the town
clues are cut from a pool of places that leaves out whatever the opener mentioned, so that a clue never
repeats it, and the strong model was being handed clue material cut around *Apple's* opener rather than
its own. Counting where that bit showed it was not a footnote. In nine of the fifteen games a clue
described exactly what the strong model's own opener had just said, which would have made its games
read as dull and repetitive in the blind comparison — an error that leaned toward the answer the project
would find most comfortable. Running the app's real clue dealer over the strong openers fixed it, but it
also showed that the problem could not be patched game by game: one returning place shifts every clue
cut after it, so most games changed, not just the broken ones. Every strong game was re-dealt, the way
the app would deal any writer.

The rest was plumbing, and most of it was self-inflicted. The Android emulator could not read the input
files because the folder had been made from the command line rather than by the app; the permission
change that fixed that silently removed the bit that lets the computer read files back, and three and a
half hours of generated games sat locked on the emulator until the app itself was taught to leave its
records readable. Two smaller things would have spoiled a blind read without anyone noticing: the
strong model's habit of bold headings, which would have named it on sight, and two of its openers naming
the town through a museum or a café — which the user chose to leave in, so the read counts them as the
mistakes they are.

## Session 134 — the tidy-up: the rule written before the read

Nothing was generated or built. The session did two things the read depends on and one the project
depends on. The first was to write down, before anyone had read a single game, how the read would be
decided. The user had leaned towards the fast writers at the last close, then changed their mind at the
start of this one: the most refinement had gone into the small on-device model, so whichever writer
reads best should win, however long it takes. The rule now treats all three writers as equals and
decides on broken and good counts alone, with margins set by how much two honest readings of the same
batch disagree; only a genuine tie looks at speed. Writing it first is the point — a rule written after
the read can always be made to agree with it.

The second was the read file itself: forty-five games, three versions of each place side by side with
the writers hidden, and three short notes about where the inputs differ so that a difference in the
material is not mistaken for a difference in skill. One of those notes cannot help giving something
away — only two of the writers ever had words covered up, so a covered word tells the reader who did not
write it — but the covering is on the page either way.

The third was housekeeping with a reason. The project's working instructions had grown up around tuning
a test bench, and the bench stopped four sessions ago. Ninety-six rules that only matter when someone
changes a prompt or a filter were moved, word for word, into a file to be read when that happens again,
and the instructions that load in every session shrank by more than a third. Old session plans went into
an archive, and the eleven remembered facts that only matter to tuning were parked in the repository
rather than deleted, because the memory store is not under version control and the repository is.

## Session 135 — the read: the writer decided on the product, and the facts checked for the reader

The read was meant to pick the writer. It ended up doing something more useful, because the user made
the real decision before the answer key was opened, and made it for a reason the read could never have
supplied. Nobody doubts that a large model can write these games, and the game on its own is not novel
enough to be worth showing. What is worth showing is a small model on a phone doing it. So the writer
has to be one of the two on-device models — Apple's, or the little open model the project spent most of
its year on — and the question became which of those two, and whether either is good enough.

The second change came from the user being honest about what a human reader can see. A sentence that
puts a Roman road next to the Pantheon reads perfectly well; you only catch it if you happen to know
Rome. So the read was split: the user judges whether a game reads well and makes sense, and the facts
are checked by machine — every flagged claim set against the very text that writer was given, so an
error could be traced either to the writer inventing it or to the source handing it over.

That split turned out to be the finding. Judged only on what spoils a game — a giveaway, a loop, the
model talking about itself — the three writers tied. On facts they did not. The small open model
invents: it takes two true things it was told and welds them into one false one, so a Civil War site
acquires a Halloween crowd in uniform and a Mexican colonial town grows saguaros. Apple's model mostly
repeats what the search handed it, and the search sometimes hands it a garden fifteen kilometres from
the place. One of those is a writer problem; the other is a plumbing problem, and plumbing can be fixed.
Apple came out clearly ahead — with the caveat, written down before it is tested, that the open model
was run on settings tuned for Apple rather than for itself. That gets a fair re-run in parallel.


## Session 136 — the harness decision: the app and the web game come apart

The session opened with a check that took five seconds and settled more than it looked like it would:
does Apple's on-device model still answer on this Mac, after a system update broke it inside the
iPhone simulator last week? It does. Handed one of last batch's real prompts, it wrote back a Chapel
Hill opener in five and a half seconds — and its first two sentences were word for word what the
simulator had written days earlier, which is about as close as you can get to "same model" without
pinning the dice.

That turned a technical choice into a product one. The web game needs a fresh batch of ten games every
so often, and the question was what should make them. The simulator works, but it means booting a fake
iPhone for every batch and trusting that the next macOS update leaves its model alone. The user cut it
short: the app and the web game are two different things. An app that exists only to manufacture web
content is a detour. What the web game wants is a plain batch job — run it, get ten games.

And rather than spin that job off into its own repository, the user wanted Wend itself to grow a third
shape. It is already Kotlin Multiplatform: one shared core, an Android app and an iPhone app on top.
Now the same core gets a desktop target, which runs the generator, and a web target, which runs the
game's rules in the browser. The scoring the web page was going to re-implement by hand in JavaScript
— a second copy, the kind that drifts — becomes the same code the apps run. The model behind it is a
plug: Apple's, through a tiny Swift program; or the small open model, through llama.cpp on the Mac.

Nothing was built. The plan's first step is a list of seven things that each have to be true, written
down with what "true" looks like before anyone tries them — and the next session's whole job is to try
them.

## Session 137 — the feasibility checks: the same code on four machines

Last session drew a picture: one Kotlin core that already runs the Android app and the iPhone app,
grown two more ways — onto the Mac as a batch job that writes the web game's content, and into the
browser as the game's rules. This session's job was to find out whether the picture was true before
anyone built on it. Seven checks, each with its pass line written down in advance.

The first one could have ended the plan, and didn't: the shared core compiled for a plain desktop JVM
on the first try. Nothing in it turned out to secretly need Android. The second check ran the real game
pipeline on the Mac — the same Wikivoyage fetches, the same prompt builder — with a fake writer, and
the record it wrote had the same shape as one the iPhone simulator wrote a week ago. The prompt was
identical to the byte. The only thing that differed was the weather, which had changed.

The third was the one the whole idea rests on. Apple's on-device model is reachable on the Mac through
a tiny Swift program, but is it the *same* model the iPhone uses? Handed last batch's Chapel Hill
prompt and the exact random seed the simulator had used, it wrote back the same 656 characters, three
times out of three. Change the seed by one and it parted ways nine characters in. So the Mac and the
iPhone are the same writer rolling the same dice, and every number the project has taken on the
simulator can be re-run on the desktop.

Then the real thing: a whole game, chosen at random and written by Apple's model, end to end on the
Mac. Covent Garden, in a minute and five seconds. The leak gate caught one clue that named the answer
and the retry came back clean. Whether it is a *good* game is a person's call, not a counter's — that
read is still owed.

The browser half was the surprise. The entire shared module — network client, pipeline and all —
compiled to WebAssembly and passed all 779 of its tests in headless Chrome, and the scoring came out
identical to the last decimal place. But the check that mattered most here was the leak check, because
the public site must not carry the method: the prompts, the persona, the rails. And WebAssembly kept
every top-level text constant in the module, whether anything used it or not — old strategy labels,
clue headings, a couple of canned lines. Not the live prompt, but the furniture around it. The older
JavaScript compiler stripped all of it, but it broke 135 tests, because browsers read some of the
pipeline's regular expressions differently from Java. Both roads lead to the same fix: give the page
its own small module that contains only the rules, so there is nothing there to leak.

The last check put the small open model, Bonsai, on the Mac's GPU — every layer of it on the M3,
read off the server's own log rather than assumed. About seven seconds an opener, against two minutes
on a phone.

So the generator can be built, and the page can be built — once the page has a module of its own.
That is the next session's to plan.

## Session 138 — the web plan: where the rules live, and what the game is asking

No code this session. It was the planning sitting the last one had earned, and most of it went the way the
checks had pointed: the web page gets a small module of its own holding only the rules of the game, so
there is nothing in it to leak. The compiler choice flipped. The previous session had leaned on WebAssembly
because the whole pipeline ran there; but once the page holds only rules, the older JavaScript compiler has
nothing left to fail on, comes out a fraction of the size, and is what JetBrains recommends when the
interface is plain web.

The best moment was a question about the game rather than the build. Reading the Covent Garden game, the
user wondered whether the goal should just be London: the clues name things around the city, and they get
you to the city, not to one district of it. The code turned out to have got there already. A pin anywhere
within about 25 km wins in Britain. The scoring had been asking for London for dozens of sessions; only the
words still said Covent Garden. So the fix is the words.

Then the check of what that does to everything that isn't a city district. National parks have no district
to drop. But Singapore does something funny: name the city and you have named the country you already found,
so there the district stays, and the radius there really is district-sized. One rule, no list of places.

An independent review of the plan found eight things that would have failed on contact. The most
interesting was a rule hiding in a port. The app politely refuses a pin outside a country you have already
found, and it lets open water through because its map lookup finds nothing there. The page has no lookup,
only the outline of the right answer, so to the page the sea is simply *outside*. It is the same rule,
with a different answer, because of what each side can see.

## Session 139 — the generator: a machine that says when it hasn't finished

The web game's content now has a way to be made. One command on the Mac draws places at random, has Apple's
on-device model write Pip's day and the clues, and leaves whole games in a folder. It is mostly the code the
feasibility checks had already proved, moved out of the test directory and given a front door. The first two
games it wrote came back with exactly the shape of the record a person had already read and passed.

The interesting work was in the question of what "finished" means. The pipeline underneath is built to keep
going: a game that fails is noted and the batch moves on, and the batch still announces that it's done. That's
right for a harness and wrong for something that feeds a public page. So the generator counts what is actually
on disk against what it was asked for. An independent review then found two ways that count could still be
fooled. If a web request failed at the wrong moment, the "random" draw quietly fell back to an old hand-written
list of places, and the run reported success. And a game whose clues had all failed still wrote a record, so it
counted as a game. Neither had happened. Both would have looked like a clean batch.

Then a small count with a better result than expected. Two names had slipped through the mask and spoiled games
for both writers, and the note from the time blamed an accent: *Cebú*. Counting them properly showed plain
*Cebu* getting through as well. The accent was a coincidence. The mask covers an answer's name as a single
phrase, so "Cebu City" is hidden and "Cebu" alone is not. Two games in nineteen. Nothing has been changed yet: a
human reads every game before it ships, and that reader can turn these away.

## Session 140 — the split: moving the rules, and the file nobody asked for

The rules of the game now live in their own small box, and the box compiles for a web page. Until today the
scoring sat in the same module as the prompts and the whole pipeline, so a web build had to be trusted not to
carry the method along with it. Now the page can only reach the rules, because that is all it can see. A browser
downloads 45 KB, and it scores a guess the same as the phone does, to within a rounding error about the width of an
atom.

It was meant to be a plain move, and the way to prove that was to count. Every test's name before, every test's
name after, nothing lost and nothing invented, across three kinds of machine. Then a fake game through the real
wiring, before and after, on the same place, and the same prompts came out. The plan had said one test file could
move whole. The compiler disagreed: a few of its cases reached back into the pipeline. So the compiler's complaints
decided which half each case belonged to.

The interesting find was a file nobody had thought about. The new check on the web bundle stopped on one word,
*Pip*. The bundle itself was clean. But the build had quietly produced a companion file for debugging, and that file
contained the original source code, every comment included, which in this project means the working notes. It would
have gone to the public repository alongside the game. The check was only looking for prompts and caught it by luck,
so now any such file fails outright.

An independent review found the best small bug. The web side was handing back "did you win?" as the word *false*,
and to JavaScript a word is true. Every wrong guess would have been a victory. Nothing had played a game yet, so
nothing had noticed.

Before any of that, a question about whether the road ahead had really been checked. Partly, it turned out. And a
correction worth keeping: I had described one session turning into two as a risk. It isn't. Lots of small, aimed
sessions is how this gets done, so the one big page session became four.

## Session 141 — the polygon rules: where is the pin, and where does the sea start

The page can now tell whether a pin is inside a country. On the phone, that question goes to a geocoding service
every time you drop a pin. A static web page has no such service, so each game will carry the outline of its own
country and region, and a few dozen lines of geometry decide. The rule the phone already had comes with it: once
you know the country, a pin outside it is turned away for free. On the page it is now checked after the win, so a
pin that lands in the winning circle is never refused because a simplified border happened to cut through it.

To test it honestly, the test outlines are the ones the exporter really produces, fetched from the same map
service and coarsened by the same code. The right answers come from a separate geometry library rather than from
the code being tested. Palau, because it is a scatter of tiny islands. Fiji, because it sits on the date line. Alaska,
because its far end crosses it. South Africa, because it has a country inside it with a hole cut out.

The outlines held a surprise. A country's border on the map extends into the sea along its coast. Palau's outline is one
smooth shape around the whole archipelago, so a pin a few kilometres off the beach counts as Palau. The plan had
assumed the opposite and worried that pins near a coast would be wrongly turned away. They won't. The refusal only
bites out in open ocean.

The referee needed refereeing too. The separate library treats the world as flat, and the first test it helped
build put a pin just across the date line and called it outside Fiji. It was inside. The code under test had it
right and would have been marked wrong. Pins now stay off that line.

The review found a real gap, though. Borders between countries on land have no sea margin, and the exporter
coarsens outlines until they fit a size budget. Coarsen enough and a pin just inside France reads as outside it.
I'd written that the near-the-edge case does not arise. True for coasts, not for land. That went to the next
session, along with the user's question about best practice: simplify to a set accuracy rather than a file size,
keep neighbours' shared borders together, and consider a fixed dataset instead of asking a live service per game.


## Session 142 — the exporter: what the player is told, and how sharp the border needs to be

Two small questions about the file that carries a game from the bench to the web page. The first was what to call the
answer. The bench names places by their travel-guide article, and for big cities the article is a district: "London/Covent
Garden". A player who reads the clues and works out London has done the game right, so the page now says London. The
exception is a city that is already the country, like Singapore. There, "Singapore" tells the player nothing they didn't
know, so the district stays. Running the rule over every place the bench has ever drawn gave 179 cities and 9 districts.

Then a check that the rename costs nobody a win. If the page says "Copenhagen", a player pins the middle of Copenhagen,
and the winning circle is drawn round the district's point. In the records that misses once in 169: Copenhagen's
northern suburbs sit 11 km out, just past Denmark's 10 km circle. I first reported zero. The reviewer found I'd given
old records with no country size the largest possible circle, which was exactly what hid that miss.

The second question was the outlines. Each game carries its country's border, coarsened to keep the file small, and
the last session left a worry: on land, with no sea margin, a coarse border could turn away a pin that was really inside
France. Measuring first changed the picture. The size budget was not the problem almost anywhere. It only bit on the
USA and France, France because its outline carries every overseas island, and there it coarsened the border to about
9 km. A pin 5 km inside France near Germany was misread. Setting a fixed accuracy instead, about a kilometre, makes every
pin a kilometre inside a border read right, and the biggest outline is 69 KB.

One of the measurements was wrong in an instructive way. Drawn on a flat projection, the US–Canada border looked 100 km
off. It wasn't. The 49th parallel is a straight line in latitude and longitude, which is how the page reads it, and a
straight line on the projection bows away from it. The remaining misreads on that border never moved whatever the
accuracy, and they were all in one patch of sea off Maine where the map's own US and Canada overlap. That one is the
source data, not us.

The user's best-practice questions resolved quickly once measured. Keeping neighbours' shared borders in step only
matters if anything compares two neighbours, and a game only ever carries its own country. And the outlines keep coming
from the live map service rather than a fixed dataset, because the fixed one is land-only and would bring back the
coastal refusals the last session found weren't happening.

## Session 143 — the page: playing a real game in a browser, and what a fallback becomes when it is all there is

The rules have lived in the browser for three sessions without a screen. This session built the page around them: a
map that fills the phone, Pip's writeup in a panel over it, a button to ask for a clue, and a pin to drop. Nothing on
the page decides anything. Every judgement (how far, which rung, is this pin allowed, has the game ended) goes back
to the same compiled rules the app uses, in the same order the app asks them.

Two questions had sat unanswered since the web plan was written. Which map library version: the newest was three days
old, so the page pins the one before it, and that release turned out to ship only as a modern module, which changed how
the page loads it. And whether the app caps clues separately from how many it has: it does, three per rung, and the
count starts again each time the player moves down a rung. The page now does the same.

Then the part the rules say cannot be skipped: looking at it. A small script drove a real browser at phone size and
played the London game from the first line to the reveal, tapping the map and the buttons as a player would, with a
screenshot at each step. Every test was green before it started, and the screenshots still found three things. Every
clue had a large blank gap under it. At the end, the reveal pushed the winning line out of sight. And giving up
centred the answer's pin under the panel, where it couldn't be seen. None of these can fail a test, because nothing
was wrong with the logic, only with what the player would see. That is the fourth time a front end has taught this.

The reviewer's best catch was a change of meaning, not a bug. In the app, the model writes the reaction to each guess,
and it is told first, categorically, whether the player has the country. A set of plain stock lines is kept for the rare
time the model fails. The page has no model, so those stock lines are now every reaction. Some of them are warm by
design: "So warm! You're almost right on me." That's fine at the right rung, but a pin near Calais in a London game
would get it, and a player told they are almost right, in the wrong country, has been misled. The app learned this the
hard way at S123. So every miss on the page now opens by saying where the player stands ("Not this country.")
before the stock line gives the distance. A backup that is fine when rare can be wrong once it is the only voice.

## Session 143b — playing it at home: three new games, start to finish, on one laptop

Until now the page had only ever played one game, the London one built by hand for testing. Before anything goes
public, the whole chain had to run for real on this Mac: Apple's own on-device model writing three brand-new games
about places picked at random, a script turning each game into the files the page reads, a tiny local web server,
and a person playing them in a browser.

It worked first time, which is worth saying because each link had only ever been tested on its own. The three
places were the Big Sur coast in California, El Hierro in the Canary Islands, and a small Hungarian town called
Zalaszentgrót. The California game was the useful one: it was the first to have a middle step (which state?) between
country and town, and it carried the whole outline of the United States, the largest shape the page has had to draw.

The player's verdict was that the games "are looking alright", and then a list. Two items were about the page
itself, so they were done on the spot. A start screen, so that someone landing on it knows what they're looking at
and what to do. And a dark theme that follows the phone or laptop setting, map included. A small lesson came with
the dark mode: the tool that takes screenshots of the page quietly copies the computer's own light or dark setting,
so the first "light" screenshots were dark. It now has to be told which one to show.

The other two items were bigger and were written down rather than rushed. The first is a score: start at 100, lose
points for each clue, guess or giving up, and be told how you did against everyone else that day. The player
suggested a free cloud database that stores only the scores, nothing about who played. That runs into a decision
the next session was about to make anyway. The plan was to collect results through a Google Form, which can take
data in but cannot hand it back, so it could never tell you that you beat 87% of players. The second is the honest
one about the experiment itself: Pip's stories from Apple's model "sometimes just read as literally wiki articles".
A small model given an encyclopedia article tends to hand it back, lightly reworded. That is a finding about small
on-device models, the thing this project exists to learn about, and it gets its own session with fresh places
rather than a quick fix tuned to three games.

## Session 144 — keeping score: where the results go, and asking first

The page could play a game but forgot it the moment the tab closed. This session gave it a memory. Each finished
game is now saved as one anonymous row: which day, how many clues, how many guesses, how close the best pin got.
The rows are what will show whether strangers enjoy the game.

The plan had been a Google Form, the cheapest possible sink. But the player had asked for something a Form can't
do: tell you how you did against everyone else that day. A Form takes answers in and never hands them back. So the
results now go to Firebase, Google's hosted database. Its free tier needs no card, and when a free allowance runs out
it simply stops rather than sending a bill. The interesting part is what a static page can and can't do. There's no
server: the visitor's own browser writes the row straight to Google. The database's own rules are the only guard.
They accept a row only if it has exactly the right fields of the right types, never let anyone edit or delete one,
and stamp each row with Google's clock rather than the visitor's. They cannot stop someone typing a fake perfect
score into their browser's developer tools. No serverless design can. For a demo, that is accepted.

The rules were tested in both directions: every valid write accepted, every bad write refused. Once deployed, the
first run refused everything, including reads the rules plainly allow. That looked like a broken rule. It was the
new rules not yet in force: a minute later the same run passed in full. When every case fails the same way, look at
the environment before the logic.

The privacy question turned out more interesting than expected. The player's reaction was fair: why ask permission
if we take no personal details? The answer is that the law here is about the visitor's device, not their name. To
know whether someone came back on day two, the page has to leave a random tag in the browser. Storing anything there
that the page doesn't strictly need to work requires asking first, whatever the tag contains. So the box starts
unticked. Untouched, the page sends nothing at all. That was checked by watching every request the browser made, not
by reading the code.

Two things changed course on the player's word. A Wordle-style share line was built and then removed: "a simple demo
of the concept of the app and the small model used as a game engine" doesn't need one. And the game got a score out
of 100. Half is for distance, and hitting the mark counts as a full half, because a win is a win. The other half is
for clues: each one costs an equal share. The best possible game finds Pip from the opening letter alone.

## Session 145 — how you did today, and what counts as help

The page could keep a score; now it can tell you how that score sits against everyone else who played the same day.
And it asks, at the end, whether you have anything to add.

The ranking came with a small lesson in how hosted databases work. Counting "how many games today scored below
yours" means filtering on two fields at once, and the database won't do that until it has been told to keep an index
for exactly that pair. The first attempt was refused, with a link to build one. Building it took about four minutes,
during which the same question got a polite *not yet*. There's also an ordering problem. If the page asks for the
count before your own game has been saved, the total is one short and your percentile is wrong. So the page waits
for its write to succeed and only then asks. If the write fails, it says nothing rather than something false. And the
first player of the day gets the only honest answer available: *you're the first to finish today*.

The bigger change was to the score itself, and it came from the player. The score had charged for every clue. But a
clue shows up after every wrong guess whether you asked or not, so "clues used" was really "guesses made" twice
over. And the clues are not equal: one might name the river, another just the weather. Charging the same for each
was measuring nothing. So clues are gone from the score. It is now distance and number of guesses. One rule was
added to stop a loophole: only a win earns the guess points. Without it, dropping one far-off pin and giving up
would beat a hard-won game on the ninth guess.

As before, everything was checked in both directions by watching what the browser actually sent. With the box
unticked, the page made no requests at all. With it ticked, it saved the game, made the two counts, and showed
"better than 25%", which was right for the rows it found. The one thing that could not be checked from here is the
note itself. By design, nothing can read notes back except the project's owner, in the console. The play-test, where
the player sits down and plays it fresh, gets its own session next.

## Session 146 — handing it over: the first real play-test of the web game

This was the session where the game stopped being driven by scripts and was played by a person. Three days were
served from a laptop, and the player read Pip's letters, dropped pins and said what they noticed.

The first thing they noticed was about the writing, not the page. On the third day every paragraph of Pip's letter
began with a bare place name on a line of its own (*Coop*, then *Saint Anne Round Church*, then *Mediterrán
Restaurant*), each followed by what Pip did there. It reads like a list of stops pretending to be a letter. The first
day has a quieter form of the same habit, with each paragraph opening on a landmark. It is a real pattern in how the
on-device model writes. But one game is one game, and the project's rule is not to change a prompt on a single
sighting. So it waits to be counted across the next batch of ten.

The one thing fixed on the spot was that the map had no scale. A pin dropped "97 miles away" means nothing if you
can't see what 97 miles looks like on the map. Adding a scale bar takes one line. The two details that mattered took
longer. The bar has to use the same units as the distance message, so it asks the same rule rather than guessing
again. And it has to be visible: the first version sat in the bottom corner, exactly where the game's sliding panel
covers the map, and only a screenshot showed that. It moved to the top.

The last observation was a difference between the phone apps and the page: on the apps, dropping a pin seems to
bring the camera in. The player asked for it to be compared properly next time, not patched now. Reading the code
for all three versions turned up a surprise. None of them zooms on a plain tap. What the apps do have, and the
page doesn't, is a habit of bringing the map back when a pin is refused for being outside the area you've already
worked out. Whether that is what the player saw is for the next session to find out, by watching both side by side.

## Session 147 — which comes first: the games, or the writing

This session was meant to produce the first real set of games for the site. It ended with a decision not to, yet.

It began with the comparison the player had asked for: on the phone apps, dropping a pin seemed to bring the camera
in, and the page might not. The app went up on the simulator beside the page, and the player tried both. The answer
was short: the zoom behaved as they expected. Nothing to port.

They noticed something else instead. A guess at San Luis Obispo for a game set in Big Sur was "86 miles away",
and with a 20-mile scale bar on screen that felt too close. Checking it meant replaying the same guess on a
headless copy of the page and doing the arithmetic by hand. Both the page and the scale bar were right. The catch
is what "Big Sur" means to a game: it is ninety miles of coastline, and the game measures to a single point roughly
in its middle, about ten miles south of the village most people picture. From the village, San Luis Obispo is 94
miles away; from Bixby Bridge, which the clue had named, about 105. Your sense of the place and the game's single
point are simply different, and neither number is a bug.

The real turn came when the plan for the batch was laid out. The order on paper was: generate ten games, review
them, launch them, and then spend a session tuning how the on-device model writes. The player asked the obvious
question: if we are about to change the writing, why launch ten games written the old way? The reason on paper
was that the batch would serve as the "before" picture for the tuning. But the tuning method already makes its own
before picture, running old and new prompts side by side on freshly drawn places. So the order flipped. Next comes
a session on making Pip tell a story around each fact, rather than listing *place name, fact; place name, fact*.
Then the launch games get written by whichever version wins.

## Session 148 — teaching Pip to tell the day, not list it

The complaint going in was the player's: Pip's openers read like *place name, fact; place name, fact*, and on one
game every paragraph began with the place's name on a line of its own, like a heading in a guidebook. The session
started by agreeing what "story" would mean on the page: the stops joined rather than stacked, a reason for the day,
facts turned into things Pip did, and no paragraph per place. By the end of it, the player had added the sentence that
the four points are for: the writing should give you a clear picture of a place without handing you its name. You
should want to work it out, not be told.

The first attempt removed the instruction that asked for *"three stops, two or three sentences each"*. The result was
a surprise in the wrong direction. With nothing limiting it, the model walked through the entire list of places it
had been given — eighteen in one Soho opener, a cascade of *"the Apollo Theatre's curtain rose, Clonezone's racks
stretched wide, Gielgud Theatre's stage glowed"*. The player liked one of these, a snowy Buffalo day that set out and
came home, and they were right about why: it was the only version that felt like a day out. But it was a list read
aloud, and every extra name is another famous name handed to the player. The second attempt, a sentence asking Pip to
let something carry them from one stop to the next, joined the stops beautifully when it worked and still wrote one
paragraph per place.

The second round split the difference, and that is where the finding came from. Keeping *"three stops"* but dropping
*"two or three sentences each"* made the stacking vanish: across twenty-four openers on two fresh sets of places, no
heading lines at all, almost no paragraph opening on a name, and the same number of places named as before. The quota,
not the count, had been building the paragraphs — a slot for each stop, filled in turn. The count was what kept the
list short.

It brought its own tic. The new wording asked for a day *"from setting out to coming home"*, and every opener
dutifully ended *"I came home"*. This project has seen exactly that before, seventy sessions ago,
with a different line about heading home: a fixed instruction becomes a fixed ending. Removing those words fixed it —
one in eleven — but the ending found a new home of its own, *"The day ended with the sound of waves against the
shore"*. Once a piece of writing has a shape, the model wants to close it, and it will find the frame.

The best line of the day was a Copenhagen opener from that last version: *"the fountain where the oxen stood still,
the goddess watching."* It never names the Gefion Fountain. It gives you exactly enough to see it, and to know it if
you know Copenhagen — which is the whole game in one clause. Eleven openers are not enough to call it, so the next
session runs thirty against the current writing before anything ships.

## Session 149 — the long check, and where the ending came from

The previous session had left a favourite and not a winner: a version of Pip's opening note, called "joined", that
walked the day instead of stacking it, judged on eleven places. Eleven is enough to steer by and not enough to
conclude, so this session ran it against the shipping writing on thirty fresh places, the same places for both, with
the same random seed so that the only difference was the words of the instruction.

First the measuring stick had to be rebuilt. The little script that counted headings and paragraphs opening on a
place's name had lived in a scratch folder and was gone. Writing it again, and checking it against the old results
line by line, turned up something mildly embarrassing: the old count had missed about a third of the shipping
version's stacked paragraphs. The control had been worse than recorded, which made the case for the new version
stronger, not weaker. It is a small example of why the project insists on checking a new instrument in both
directions before trusting a number from it.

The thirty-place run was decisive on structure. The shipping writing put a place name at the head of a paragraph
forty-two times across fourteen of the thirty places. Joined did it three times, all in one place. Of the shipping
version's ninety paragraphs, forty-nine opened on a name; for joined it was four of forty-six. And it did this
without going vague: it named a median of three real places, inside the band set beforehand — not so few that the
picture blurs, not so many that it becomes an inventory. Reading all thirty, the difference is the one the player
asked for. The shipping notes are three postcards that each say a place was damp. Joined walks: buns on a bridge in
Chengdu, then the Tibetan shops, then the cathedral; in Helsinki, an old cinema, the river, and *"the fountain where
the statue watched the dark water"*.

It had one obvious cost. Twenty-six of the thirty ended on the same kind of line — *"The day ended there"*, *"The day
folded shut"*, *"The day was done"*. One of them reads fine. Ten in a row read like a form being filled in. The player
chose to spend one more short round on it before the batch rather than ship it as a known flaw.

The cause turned out to be sitting in plain sight. Every version of the instruction, shipping included, says *"The
day is done: write it in the past."* — words added seventy-odd sessions ago, on a different model, to stop Pip writing
in the present tense and to give the day a shape. The shipping writing never echoed it, because each of its three
little postcards ended on its own detail. But once the note became one continuous walk, the model had a single end
to write, and it wrote the instruction back: the day is done. Keeping *"write it in the past"* and dropping only *"the
day is done"* cut those endings from seven in twelve to three, with nothing else getting worse and no new stock
phrase taking their place. The notes now end on a bunker in the dunes, a cup of tea finished, a view *"sharp and real"*.

The player also asked the wider question: can the stock phrases be tuned out altogether? Counting them on both
versions gave a clear answer. The ending was ours — an instruction the model was obeying. The rest is the model's own
voice, and it is the same whatever we ask: *"I passed the"*, *"the weight of"*, the drizzle forever clinging to Pip's
coat. Apple's model offers no way to penalise repetition, and the repetition is across games rather than within one,
so no single note knows it is repeating the last. Banning phrases only teaches it synonyms. If it matters, the
levers are changing what Pip pays attention to, or catching repeats across a batch — and the honest first step is to
see whether it grates over ten games before spending anything on it.

The new ending has been tried on twelve places, so, by the project's own rule, it runs on thirty before anything
ships. That is the next session.

## Session 150 — the second long check, and the first ten games

The new ending had been tried on twelve places, which by the project's own rule steers but does not conclude. So
this session ran it the long way: thirty fresh places, the same thirty for the old version and the new, the same
random seed for both, so the only difference was the five words taken out of the instruction.

The ending held. Seventeen of the old version's thirty notes closed on some form of *"the day ended"* or *"the day
folded shut"*; the new one did it nine times, and reading all thirty, nothing new had crept in to take the empty
slot. Notes now end on a burger at a bar in San Sebastián, a park on the river in Plasencia, *"I stepped back into
the quiet"* in Copenhagen. The structure stayed as good as before, the number of real places named stayed at three,
and nothing ran away or broke off mid-sentence.

One number went the wrong way, and it is worth telling honestly because it shows what a single count can hide. Before
the run, the session wrote down that the new version must not give the place away more often. It did: seven notes
named something that points at the answer, against four. But the game has a safety net — when a note gives the place
away, it writes another and keeps the clean one. Split that way, the new instruction's *first* tries gave the place
away less often than the old one's, seven against eleven. What differed was luck on the second try: the old version's
retries happened to come back clean seven times, the new one's none. And two of the three extra slips were the
mildest kind — the word *Swiss* inside a shop called *Swiss Made*, *American* inside the *National Museum of American
Illustration* — and every one is blacked out on the player's screen anyway. Whether that is good enough was not mine
to decide: the rule written beforehand had been broken, so the player chose, and chose the new version.

A quieter finding: the Mac had installed a small system update that morning, and because Apple's model lives in the
operating system, that is a model change. Nothing broke, so nothing announced it; three sessions had run on it and one
record named the wrong version. It turned up only because a little tool prints the build number when it starts.

Then, at last, the batch: fifteen whole games written by the new version, every one exported to the web game's format
without a single problem. A first read finds nothing broken by the plan's definition. The flaws are small and
specific — one game still opens with three name-headed paragraphs, the very habit this whole arc removed; one ends
on *"The rain stayed."*; one clue reads *"a municipal unit with an area of 50"*. The model's own voice is still there
too: *"the weight of"* in six of fifteen, the silence in seven, and almost every note begins *"I walked"* or *"I stood"*.
Whether that grates across ten days is the player's call, and it is the next session: play the games, give each a
verdict, and choose the ten that go out.

## Session 151 — playing the games, and finding out what we were really making

The plan was simple: play the fifteen games, give each a verdict, choose ten for the web game. The player started
reading and pushed back almost at once. Day one was the habit this whole arc had removed: three paragraphs, each
headed with a place name. It wasn't a story of a day, just three statements of place and activity. A few of the
others were the same. And the good ones had their own problem: one solid block of text, hard to read.

Lining the verdicts up against the notes turned up something simple. Every note the player called a list was short,
85 words or fewer, and every one called a story was 113 or more. Under about a hundred words there isn't room to get
from one stop to the next, so the model just states each one.

The player then asked the best question of the session: what if we take one place and run it again and again? It
turned out to be cheap. The little process that talks to Apple's model can be handed the exact prompt a game was
written from, and on the recorded seed it reproduced every one of the eighteen recorded notes byte for byte. So ten
new seeds on five places measured the model's own variation and nothing else. The answer was striking: for a given
place, the model writes almost the same note every time. Same first stop, same opening sentence (eight times out of
ten, word for word), same route. The place decides what is written; the seed mostly decides how long it runs. Day
one's headed paragraphs belonged to the place: seven times in ten it opened on the café's name and stacked, and the
three times it opened *"I sat at…"* it became a real walk. The two other lists were bad luck: run again, they came
back longer and joined up.

The obvious suspect was three words in the instruction, *"Keep it tight"*, which asks for exactly the short version.
So we built a version without them, changing nothing else, and ran it against the current one on twelve fresh places,
shuffled so neither reader knew which was which. The mechanics moved as predicted: the headed paragraphs were gone,
there were fewer short notes, and nothing ran away. But the blind read didn't favour it, ten stories against eight.
Without "tight", the model filled the extra room with new filler. Two notes ended on *"I was there."*, the
instruction's own *"You were there"* handed back as a closing line. Two read out the temperature. One walked back to
where it started. Those three words were doing two jobs, keeping notes short and keeping the padding out, and you
can't remove one without the other. The current version, on its fresh twelve, read ten stories out of twelve. The
first batch's lists had been mostly a bad draw.

Before exporting anything, a scan for answer words the black-out had missed found one. Day one's last clue says
*"the Daintree Discovery Centre"*, and the answer is *Daintree Rainforest*. The mask hides the answer's whole name,
not one word of it sitting inside another name.

Then the player reframed the whole thing: *"we aren't looking to use these 10 — we are looking to refine the process
of creating them so it's consistent and replicable."* That changes what a bad game is. It isn't something to swap
out; it's a defect in the process, to be counted and fixed. The fifteen became a measurement (fourteen pass), and the
next steps follow from that. Write down what each part of the prompt is actually for. It was built for a different,
much smaller model and carried over, and most of it has never been tested on Apple's. Measure the mask gap across
every game we hold. Build a check that runs after each batch without a person. Write down today's pass bar. Then make
one fresh batch and see whether the yield holds.

## Session 152 — taking the instructions apart

The question from the last session was a fair one: after months of adjusting the prompt that tells Apple's model how to
write Pip's day, does anyone actually know what each part of it does? The honest answer was no. Each change had been
tested properly, one at a time, against a control. But the prompt being changed had been written for a different and
much smaller model, then carried across, and most of it had never been tested on Apple's at all.

So the session started by taking it apart. There are thirty-two instructions, from *"You are Pip"* to *"Close on one
detail, then stop"*. For each one we wrote down what it is for, which session put it there, and which model that evidence
came from. Ten had been earned on Apple's model. Twenty had only ever been justified on the old one. A few surprises
fell out of just writing it down. One line, *"Lean into what is particular to here"*, has no recorded reason anywhere:
nobody knows why it is there. Two scraps of an instruction removed months ago for being harmful were still sitting in
the prompt. And one sentence asks Pip to say *"how you got there"* between stops, when we never give the model any
information about routes.

That last one could be checked without running anything new. Across about seven hundred notes written without that
sentence, Pip never once says which way it walked. With it, about one note in five says *"I walked east"*. Every
direction is invented, because there is nothing to base it on, and once Pip walked north to an island.

Then the real test, the one that establishes cause: remove one instruction, change nothing else, and run it on the
same twelve places as the current prompt. Six instructions, six versions. Two of the ones we did not understand turned
out to matter. Without *"rather than a list of places"*, the notes collapsed into exactly the headed-paragraph lists
the whole story arc had been fighting: one place's worth became five. Telling the model the name of the thing to avoid
was keeping it away, not inviting it. Without *"Lean into what is particular to here"*, fewer notes read like stories.
The line nobody could explain is apparently earning its keep. Three others made no difference at all.

The player handed the decision over: *"if you think we have any improvements, say — I'm happy to be led by you."* So
the next step was the larger check, thirty fresh places, with the rules for adopting or rejecting written down before
it ran. Two candidates went in. The three do-nothing instructions, removed together, came through clean: nothing got
worse, and a Pip that ate lunch at a garden stopped doing so. They are gone. Dropping *"how you got there"* did stop the
invented directions, but it brought back a habit from two sessions ago, the stock *"and the day folded shut"* ending,
which jumped from six notes to eleven. The sentence was doing two jobs: inventing directions, and keeping Pip moving
from place to place instead of summing up. It stays until something can do the second job without the first.

The finding worth keeping goes beyond any single line. Of the instructions tested on both models, about half behave
the same way and half do not, and there is no telling in advance which. Evidence from the small model tells you what
an instruction was for. Only removing it on the new model tells you whether it is still needed. The next session tests
the fifteen inherited instructions that remain, the same way.

## Session 153 — the instructions that only work in pairs

The last session took Pip's writing prompt apart and found that twenty of its thirty-two instructions had only ever been
justified on the old, smaller model. This session tested the rest of them on Apple's.

The method was the same as before. Take the current prompt, remove one instruction and nothing else, and run it on the
same twelve places with the same random seeds. Twelve instructions, twelve versions, plus the current one as the control.
One more version rode along: a rewording of the line that asks Pip *"how you got there"* between stops. That phrase was
making Pip invent compass directions, *"I walked east"*, when we never give it any directions to go on.

Most of the twelve made no visible difference. Some of those were obvious duplicates, things said once in the setup and
again in the task. Some were more surprising. The old model needed telling *"Write it in the past"*, or it drifted into
the present tense like a guidebook. Apple's model, told nothing, wrote every sentence of every note in the past. *"Real
specifics from what you were given"* once cost the old model a fifth of its place names when it was taken out. Here it
cost nothing.

One instruction mattered a great deal, and in two directions at once: *"Close on one detail, then stop."* Without it the
notes fell apart into lists, and some turned into copied guidebook text: *"built in 1856 by Michael Decker in gratitude
for his recovery from an injury"*. But without it, the flat stock endings vanished as well, the *"I went home"* and
*"That was the end"* lines a reader spots after three notes. The same sentence that keeps Pip focused on one thing is
what makes Pip end so dully. It stays for now, and finding wording that keeps the first job without the second is a
problem for later.

Then the obvious next step: if ten instructions each make no difference, remove all ten together and see whether the
prompt can be that much shorter. Before running it, the user put the goal in one sentence. The point is the story of
Pip's day out, with the clues carried by the places and by what Pip did at each one, and *"trimming too much gets us back
to just 3 statements."* That went into the test as a veto: if the shorter prompt ever produced a note that was just three
bare statements, it failed, whatever the other numbers said.

It did. For one place, a national park outside Canberra, the shortened prompt produced the entire note as three lines:
*"Naas River. Bimberi Peak. Corin Forest Mountain Resort."* No story, nothing Pip did, three names. On the full prompt
the same place got a hundred and thirty words.

Running that one place again ten more times showed it was a rare bad draw, not something the place always does. But
swapping the two halves of the prompt between the long and short versions found where the thinning came from. It was
the task's closing sentences, the ones about tense, about specifics and about naming the places. Each of them was
harmless to remove alone, because the others were still there. Removed together, the task lost most of its body and the
notes got thin.

That is the lesson of the session, and it is a general one about small models: **testing instructions one at a time
cannot find an instruction that only matters as part of a group.** A duplicate looks useless because its twin is still
doing the job. The one-at-a-time test is good for finding candidates. Only taking them out together can say whether they
can go.

The rewording did pass: *"what happened on the way"* in place of *"how you got there"*. Invented directions fell by
about forty percent, and the flat endings did not come back, which is what had sunk the previous attempt. It is now part
of the prompt used to make games.

Put the two sessions side by side and there is a clean answer to the question behind them: how much of a prompt written
for one small model survives the move to another? Of the eight instructions with a real verdict on both models, four
carried over and four did not. The ones that carried over shape the note: three stops, keep it tight, a day rather than
a list, close on one thing. The ones that did not were patches for the old model's particular weaknesses, and Apple's
model does not have those weaknesses. Which instruction is which cannot be read off the page. It takes one cheap round of
removals to find the candidates, and one round with them taken out together to clear them.

## Session 154 — making the games the same way twice

Three sessions ago the user changed what the project was for. The ten games we had made were not going to be shipped. The
point was the process: a way of making a set of games that works every time, and that someone else could run. This
session was that work, done in four pieces.

The first piece was a hole in the mask. When Pip's writing names the place we are hiding, the game covers the name with a
black block before the player sees it. It covered the name as a whole phrase, and a phrase can be dodged. *"Daintree
Rainforest"* was hidden, but *"the Daintree River"* was not, because that is a different name containing one of the same
words. Going back through everything we had made turned up three more ways through. The model wrote *Pyeongtaekho* for
Pyeongtaek, with the answer glued to the front of a longer word. It wrote *Iguazú* for Iguaçu, the Spanish spelling of a
Portuguese name. It wrote *St. Mary's* for a town called St. Marys, with an apostrophe the real name does not have.

The fix covers single words of the answer as well as the whole name, and it was tested the way every fix here is tested
now. Run it over every game already on disk, look at every word it would cover, and count both kinds of mistake: answer
words it now catches, and ordinary words it covers by mistake. Across 930 old games it would have hidden 116 answer words
in 58 of them, about one game in seventeen. It would also have hidden 19 words that were not the answer, most of them
*Falls* on two waterfall games. A second, fresh look at the code found one more gap: a place with an apostrophe in its own
name, like Xi'an, produced nothing to hide at all, which looked exactly like having nothing to hide. That was fixed. The
fix itself is switched off, as every change is until a batch has been read with it on.

The second piece was a checker. Until now, after each batch someone had to remember which small scripts to run. Now one
command runs all of them, game by game, and writes the results to a file. It knows only what a script can know: an answer
word showing, a list-shaped note, temperatures copied out of the weather report, an opener too short to tell a story,
long stretches copied from the source text. What it cannot know is whether a game is any good, and it says so. Tested on
two old batches where the right answers were already known, it flagged the one game the user had failed, and the
three-bare-names note from the last session.

The third piece was the bar a game has to clear, written down in one place so that two batches read months apart are
judged the same way. Most of it was the user's rulings from earlier sessions. Two things changed while writing it.
Reading the export code showed that the web game serves every clue Pip wrote, not only the ones the app used, so an answer
word in any clue is a fail, not just in the ones shown first. And the user ruled that an answer word showing in the
opener fails too, since it is the first thing the player reads.

The fourth piece was the real test: fifteen new games, made on the current prompt, put through the whole process. They
took fifteen minutes to make and seconds to check. The checker found nothing that fails. The user read all fifteen as a
player would see them and passed all fifteen. The batch before this one passed fourteen of fifteen, three of them
list-shaped notes. This one had none. Fifteen games is too few to say the process got better, and the prompt changed
twice between the two batches. What it does say is that the process runs the same way twice and gives an answer.

One game raised a new kind of question. The answer was Gyenesdiás, a Hungarian village whose name is two older village
names joined, and Pip wrote about *"the Beach in Gyenes"* and *"the Beach in Diás"*. No check could see that, because
neither word is the answer. The user passed it: to put the pieces together you would need to know Hungary.

The read ended with two decisions about what comes next. Pip has a habit of ending notes with *"the day ended"* or *"the
day done"*, six times in fifteen, and those lines could be swapped for others after the fact. The user would rather not:
what the model writes is what the player reads, and a fix, if there is one, belongs in the instructions. The other
decision was that what most needs improving is how the text looks. Every note in the batch was one block of text, and *"a
blob of text isn't that nice to read and doesn't make for a good game."* That is not the model's problem. The app already
breaks long notes into paragraphs and the web page never learned to, so that is the next session.

## Session 155 — breaking up the wall of text

The last session ended with the user saying what most needed to change, and it was not the writing. Every note Pip wrote
in the batch came out as one long paragraph, and the web page showed it that way: a single grey box of up to 226 words,
on a phone, under a map. *"A blob of text isn't that nice to read and doesn't make for a good game."* The user had also
ruled that nobody edits what the model writes. So this session could change where the words sit, and not which words
appear.

The odd thing was that the app had solved this years ago in project time. Since session 99, when a note arrived as one
block, the app cut it into groups of three sentences and showed each group as its own chat bubble. The web page had been
written later, from the rules up, and the rule for paragraphs was never carried across. So the obvious fix was not to
write a new rule but to make the page use the app's. That meant moving the function into the part of the code that both
the app and the page are built from. Now there is one rule, and the two cannot drift apart.

Moving it meant looking at it again, and it had two old flaws. It decided where a sentence ended by looking for a full
stop followed by a capital letter, so *"St. Thomas Church"* was two sentences. One of the fifteen games had exactly that,
and on the page the cut would have left *"walked back to St."* ending one bubble and *"Thomas Church"* starting the next.
And it took sentences three at a time, so a four-sentence note became three sentences and then one sentence alone. Four
of the fifteen notes ended like that. Both were fixed: a short abbreviation no longer ends a sentence, and the groups are
now evened out, so four sentences become two and two.

The tests found something that only showed up because the rules are tested on four different systems. The new
abbreviation check passed on three of them and failed in the browser. JavaScript's version of the matching function gives
up on a pattern with two alternatives after trying the first, where the other systems try both. So *"U.S."* would have
been cut on the web page and nowhere else. A second, fresh reading of the code found a smaller version of the same
problem: the browser treated a no-break space as a space and the app did not, so one note could have broken in different
places on the two. The project has a standing rule that a shared pattern has to be checked on every system that runs it,
written after an earlier session was caught out the same way. This time the rule did its job.

The proof was pictures, not tests. An earlier session had shipped two interface changes that passed every test and changed
nothing on screen. So the page was run in a phone-sized browser on the same fifteen games as before, and each was
photographed. Every note now shows as two to five bubbles, the counts matching what the rule should give, and *"St.
Thomas Church"* is in one piece.

Seeing it split up, the user asked to keep going, and the second half of the session was looks. Clues now have a warm tint
and an orange edge, so they no longer look like part of the opening note. The bubbles of one note sit close together and
share their corners, so they read as one message. Pip's writing is a little larger and more widely spaced than the buttons
around it. The plan had put styling later, after the clues are fixed, because their length decides part of the layout. It
may get revisited then. The app uses the new rule too, but nobody has looked at it on a phone yet.

## Session 156 — what the clues are made of

The clues had been left alone for twenty sessions, and this was the session that looked at them properly. The opener had
been taken apart clause by clause over the previous month, and the plan was to do the same for the clues: first build a way
to score a batch of them, then write down what every sentence of their instructions is for.

The scoring came first. The after-batch check now reads every clue as well as the opening note. It asks whether a clue names
the region or country while the player is still hunting it, how many words it copied straight from what it was fed, whether
it is the model's safety refusal speaking instead of Pip, and whether it was fed a sentence cut off in the middle. Each
question is answered by an existing tool that already defined it, rather than a fresh copy, and each was tried on cases with
known answers in both directions before its numbers were trusted. Several came back zero across the whole archive. A zero can
mean the problem is absent or that the check is blind, so the session checked which: the game's own rule already refuses any
clue that names a place still being hunted, and the raw text bore that out. The check is a guard against that rule breaking.

Then the map. Every sentence of the clue instructions turned out to have been inherited from the earlier, smaller model, and
not one had ever been tested on Apple's. Reading what the clues actually say showed a pattern nobody had counted: nearly two
thirds of the town clues begin *"I saw"*, which is what the instructions and the heading above them both say. The higher-level
clues hardly ever sound like Pip at all; they read like a guidebook.

The more surprising finding was that two of the three faults seen in the last batch were not the model's. *"…designated as
part of U."* came from a piece of code that trims each place's description to a few sentences. It thinks a full stop ends a
sentence, so it cut *"U.S. Route 101"* after the *U*, and the clue copied the stump. The same mistake had been fixed in a
sibling function months ago and never in this one, and it also trims the lists the opening note is built from. The other
fault, a clue about *"Spanish-speaking cuisine"*, was two sections of a country article glued together mid-sentence.

A second, independent reading of the new check found real mistakes in it, including one that hid copies and one claim in
the write-up that was simply false. Both were fixed before anything was kept. That review step is in the method because a
check and its own validation, written by the same hand in one sitting, have not been read by anyone else.

The user then made the session's one decision. Ten clues that copied heavily were put side by side, and copying turned out
not to be what made them bad. The best clue in the set, Utah's deep-fried scones and a milkshake *"so thick it can stand up
in your cup"*, was the one that copied most. The bad ones were bad because they did not sound like Pip, or because what they
copied was a registry number nobody can reason from. So copying is fine, provided the clue has Pip's voice and facts worth
having. The user asked whether the model could simply be told to put things in its own words. That is the next session's
test: the instruction added, the duplicated rules removed, and a do-nothing sentence of the same length, all on the same
games, so that whatever moves can be traced to what caused it.


## Session 157 — cutting text at the right place, then asking Pip to use its own words

The session started with the fault the last one found: a piece of code that trims each place's description to a few sentences,
and thought *"U.S."* ended a sentence. The fix was to make it use the same sentence-finder the rest of the app already used,
which knew about abbreviations. Rather than test it on a handful of examples, it was run over every description the project had
ever recorded, more than thirteen thousand of them, before and after. That is when the second fault appeared. Comparing the two
runs showed descriptions ending *"It covers an area of 16."* — the code had been treating the dot in *16.6* as the end of a
sentence. Nobody had counted that one, and it was as common as the abbreviation. Fixed the same way.

The other fault from last time, two sections of a country article glued together mid-sentence, had been seen once. Counting it
properly meant fetching every country and region article the game had used (about 270 pages, slowly, one a second) and running
the real code over them. Seen once turned out to mean almost a quarter of all country and region clue inputs. When the first
sentence of a section was longer than the room allowed, the code cut it at a word and the next section ran straight on. The
fix borrows a rule the project already had for place descriptions: a long first sentence is kept whole, within a limit, because
half a fact is worse than a long one. Along the way the count also caught the sentence-finder itself wrong about temperatures:
it read the *C* in *"35 °C."* as someone's initial. An independent review of the changes found a new bug in the first version,
fixed before anything was kept.

Then the experiment the user asked for. Four versions of the clue instructions ran on the same twelve fresh places: today's;
one with the two duplicated "don't make things up" sentences removed; one with *"Tell it in your own words, keeping names as
given."* added; and one with a same-length sentence that says nothing about the writing, to show how much any change moves
things by chance. Pip's opening note came back word-for-word identical on all four, which is what makes the clues comparable.
A separate reader, who did not know which version wrote which clue, judged each one.

Removing the "don't make things up" sentences nearly tripled the made-up details — so the rules that look redundant are doing
work on this model. *"In your own words"* did the opposite of what anyone might fear: fewer invented details than today's
instructions (4 against 10), more clues that sound like Pip, and it was ranked best in 24 of 44 cases. The do-nothing sentence
made things worse, not neutral, which is exactly why it was there. Twelve places and one reader is a direction, not an answer,
so the next session runs it on thirty places with two readers before anything changes.

## Session 158 — checking the "own words" result, and finding out what a check can see

Last session, adding one sentence to Pip's clue instructions, *"Tell it in your own words, keeping names as given,"* looked better
on every count one reader made. Twelve places and one reader is a hint, so this session repeated it on thirty fresh places, with two
readers and a second "do-nothing" sentence to measure how much any change moves things by chance.

First the measuring stick. Last time, a question about whether each clue gave the player something useful came back "yes" for
almost every clue on every version, so it could not tell versions apart. A sharper question was tried on last session's clues
before anything new was run: from this clue alone, how far could a player narrow down the place? To check that the reader judged
fairly, two made-up rows were slipped in, with obvious answers, and the reader got them right. The question still could not tell the
versions apart, and the reason turned out to be structural. Which place a clue talks about is decided before Pip writes a word, so
every version writes about the same stone or temple. The instructions only change *how* it is told. So the question became a
safety check instead: the new wording must not make clues vaguer.

The batch ran for two hours (with a pause when the laptop went to sleep on battery). The answer was no: under the rule written
down beforehand, *"own words"* did not earn its place. Its effect on how much the clues sound like Pip was tiny, while the two
do-nothing sentences swung that by a huge amount in opposite directions. One of them, *"Kick off your boots and hang your coat on
the peg,"* turned out not to be a do-nothing sentence at all: in twenty clues, Pip kicked off its boots. Tell a character something
it did, and it says it did it.

Two things survived. *"Own words"* was the only version that cut the made-up details, roughly in half, in both sessions and for both
readers. About one clue in five invents something on today's instructions, so that is worth one more careful look, measured on its
own. And the "two readers" were two copies of the same AI with the same instructions. They agreed on 99% of clues, where two people
disagree on about one in six. So that was one reader twice, and next time the second reader has to be genuinely different.

## Session 159 — one last look at "own words", and closing the clue side

The open question from last session was narrow. About one clue in five makes something up, a detail that isn't in what Pip was
given. Adding *"Tell it in your own words, keeping names as given"* to Pip's instructions had cut that roughly in half, twice. But
both times the check was muddied: one of the "do-nothing" comparison sentences turned out to be something Pip acted out, and the two
"independent" readers were really the same AI asked the same way, agreeing on 99% of clues.

So this session fixed both before running anything. The new do-nothing sentence had to be something Pip couldn't do or see. It ended
up as a fact about prime numbers. A first draft began *"Recall that…"* and was thrown out, because asking Pip to recall things is
exactly the behaviour being measured. The second reader was a different AI model, given a differently built task: break each clue
into its individual claims and check each one against the source. This time the two readers agreed on about 90% of clues. That is
lower, and it is the sign that they really were two separate reads.

The result was clear and a little disappointing. *"Own words"* still cut the made-up details, for the third session running, on
every reader. But this time the cut was small: 21 down to 16 on one reader, 19 down to 15 on the other. Meanwhile one of the
do-nothing sentences pushed invention *up* by more than that. Under the rule written down beforehand, an effect smaller than what a
meaningless sentence does is not an effect, so the instructions stay as they were.

What's worth keeping is a pattern across all three sessions. Almost every extra sentence tacked onto the end of Pip's clue
instructions made Pip invent more, eight times out of nine. The one sentence that didn't was "own words". That isn't enough to
change anything. The honest summary for the clue side is this: the current instructions make something up about one time in five,
and that cost is now measured. Next comes the look of the game itself.

One coda. The clue side was closed on numbers the AI readers produced, and nobody had actually sat down and read the clues as a
player since the batch two sessions before the text-cutting fix. So before the game's look gets designed around them, the next
session is just that: read them, and see how they've changed.

## Session 160 — reading the clues as a player

The clue side had been closed on numbers that AI readers produced, and nobody had read a clue as a player in six sessions. So this
session was a read. Thirty current games and fifteen from before the text-cutting fix went into one page, each laid out the way the
game shows it: Pip's write-up broken into chat bubbles, then the clues in order, with the answer hidden behind a click. The verdict was
short: *"they look good."* My own read, kept sealed so it wouldn't steer that one, found two clues out of ninety-three that were
actually broken. One was a sentence with a hole where a hidden name used to be, the same fault the older batch had in its *"part of
U."*, now in a different spot.

Reading as a player turned up something the counters never could. In five games set in Hungary, every country clue led with the
same sentence about temperatures between −20 and 39 °C. The code does rotate which part of the country's travel guide comes first.
But it feeds every part every time, so rotation only reshuffles the same facts, and the AI picks the most concrete one wherever it
sits. Running the real code over all 93 countries in the records showed 18 of them putting one sentence in at least nine games out of
ten. Feeding fewer sections, and drawing them from a wider set, gets that to zero and doubles the variety. The check also caught me
out: I had told the user Hungary's sentence was in every game, and the measurement said seven in ten.

The other thing the read raised was length. Pip is given about 890 words and eighteen places for the write-up and uses three of them
in 135 words, because the instructions say *"three stops … keep it tight"*. The clues use about a fifth of what they're fed. The user
wanted to take the cap off and let Pip talk. Two of the reasons they remembered for the cap didn't survive checking: clues still draw
from the same list of places, so a write-up that names more leaves less for the clues. And the cap had been re-tested on the current
model, where removing it turned the write-up into a list read aloud. But that test was small, the instructions have changed since,
and the user's read now says the write-ups are too thin. So it goes in as a proper experiment after the next session: remove the
count and nothing else, and decide beforehand what would count as it going wrong.

## Session 161 — what the game looks like, and the first time anyone played it

This was the session about appearance. The rule was to look before changing anything, so the first thing made was a sheet of
screenshots: two existing games, every stage from the opening card to the reveal, in light and dark, at phone width. The user's
read went straight past the details. The dark theme's map was *"a black mass"*: the map service's dark style draws land and sea in
nearly the same black. Four alternatives went side by side, and the winner was the light map, dimmed. Then came a bigger question:
could it feel more like a game now that the engine works? Nine ideas came back. The user took the four that only *show* what the
game already knows: a progress track (country, region, place), dots for guesses left, pins on the map marked with the hot-or-cold
emoji of their verdict, and Pip's stops drawn at the reveal. The other five (a shareable result, clues that cost points, streaks,
a passport of countries, an archive) were judged real changes to the game, to be scoped properly later.

Building them taught the usual lesson again: the build cannot see the screen. The first version gave a guess that had just found
the right country an ice-cube emoji, because the game re-measures distance at the next level's scale, while the message beside it
said *"Right — Australia!"*. Pip's stops were drawn underneath the answer marker, so the caption pointing at them pointed at
nothing. A fresh reviewer found the case where moving up a level says 🎉, not ✅. Each was fixed and looked at again. The stops
stayed as dots, not a route, because the data lists them in the order they were offered to the AI, not the order Pip went.

Then the user played five brand-new games, and play found what screenshots had not. Running out of guesses on the country felt
like the end, yet the game kept going and kept giving clues. That was a rule carried over from the phone app, where Pip "gives you
that one" and you carry on. On the web page, running out now ends the game, and moving on becomes the player's choice ("just tell
me the country"). The progress track had been showing "Region" from the first second, which quietly says the country is a big one,
so now it only shows levels you've reached. The user preferred the look of the clue boxes to Pip's opening write-up, so the
write-up now wears the same dress. And all five write-ups had the same three-paragraph shape, one per stop, because that is what
the AI is told to write. That goes into the next session's experiment, which takes the "three stops" instruction away to see what
Pip does with everything it is given.

## Session 162 — letting Pip off the count, fixing what play found, and one arm per model

The session opened on the experiment S161 had queued: take the instruction "three stops" out of the write-up's prompt and see what
Pip does with everything it is given. The first thing found was that the plan was aimed at the wrong prompt. It said to compare
against the default because the default had "since been joined" into one flowing day. It had not. The default still told the AI to
write two or three sentences per stop, which is exactly why every S161 write-up came out as three paragraphs. The tuned prompt
everyone had been measuring since S153 lived in a separate "process" arm that the games never used. So the experiment was re-aimed
at that, written down before running, and run on 30 fresh places. The answer was clear: without the count, Pip lists. Names per
write-up nearly doubled, half the write-ups named six or more places, and because clues can't reuse what the write-up already
named, six games ran short of town clues. "Three stops" stays. It was earning its place.

The page got two display changes. The user wanted the write-up to read like someone messaging, so instead of cutting every three
sentences, each message bubble now takes one to four sentences, mostly two or three, drawn the same way every time for the same
text so the app and the page agree. Then, after playing five fresh games, the user found bubbles that were walls of text, so a
bubble now closes before it would pass 60 words, always at the end of a sentence. The user was firm that the fix belonged on the
page and not in the prompt: telling the AI to write shorter sentences would cost the prose and push it back to reciting facts.

The same play turned up three things in the writing itself: temperatures copied word for word from the weather feed ("0°C now,
feels like -3°C"), stock endings ("The day ended there"), and invented compass directions ("I walked east"). Each got a one-phrase
experiment, all three run together against one control on 30 fresh places. Two did nothing. Removing "then stop" from the closing
instruction left the stock endings where they were, and the batch showed why: the count of stock endings swings from 9 to 16 out of
30 across versions that never touch the ending at all. It belongs to the draw, not to a phrase. Removing "on the way" barely moved
the compass directions, and reading them showed several were real, taken from the place descriptions. Feeding only one temperature
did no harm and the copied double-figure line vanished, so that one went in.

Then the user stepped back. Rather than a pile of experimental versions, there should be one finished version per AI model: one for
the web game and the iPhone, which share Apple's model, and one for Android's smaller model. And what works for one model is only a
starting guess for another. That is now how the code is built. Each platform asks for "the default for my model", Apple's default
carries everything learned on Apple's model, and Android's stays exactly as it was until its own model gets its own testing. Fifteen
new games were made on the new Apple default and the user started playing. Two page fixes came straight out of it: the map no
longer zooms a player out after a right answer they made zoomed in, and the country's flag now arrives with a line like "I kept
seeing this flag" so the player knows what they're uncovering. The user's last idea, more back-and-forth around each clue and a
lead-in before the write-up, was saved for the next session.

## Session 163 — why Pip's days wandered, and the start of a planned day out

The session opened on the user's read of the fifteen games made on the new Apple default. Both readers liked them: "overall much
improved." The write-ups were the stronger half. The clues had more problems, the worst being Pip claiming to have seen things from
another century ("I saw the two lanterns … illuminated on April 18, 1775"). But one thing in the write-ups kept coming up: days no one
could actually walk. Chicago went from Uptown to the lakefront to a park in Oak Park and back to Buckingham Fountain. San Francisco
went from Lombard Street to Muir Woods, across the bridge, and back again.

The user's ask was simple: get the AI to plan a day out that works for the place instead of just talking down a list, and don't lose
the sense that Pip really did it. Before choosing a fix, the session measured where the far stops came from, using the fifteen
games' own records. The answer was narrower than expected. The ordinary list of places is local, about a kilometre from where Pip
went, and nearly nine in ten listings carry map coordinates. The far stops are the handful of famous landmarks fed at the top of
that list, a median 6.7 km away, and the AI uses them about four times as often as an ordinary listing, mostly because they come
first. It reads the list from the top. Those landmarks are there on purpose, since they are where the recognisable places come from.
So the fix couldn't be to drop them. The AI had to be told where things are.

Three versions were built and run on thirty fresh places. One labelled every place "close by", "further out" or "a long way out", in
words because figures get copied into the prose. One added a sentence asking for "a day you could really do". One did both. The
sentence on its own did nothing: asking for a plannable day without saying where anything is changed nobody's route. The labels on
their own brought the day home in six more games. Both together did best, cutting write-ups with a stop more than 5 km away from 23
to 13. But that version also tripped a limit set before the run: four write-ups named a place carrying the country's name
("Guyana National Museum"), against two in the control. The page covers those names, but the rule was written in advance, so it was
reported as tripped. Reading all 120 write-ups showed the price. The day stays local and reads planned, but the famous far landmark
is often what gets dropped, eating stops multiply, and Pip doubles back more.

Partway through the run the user put the bigger idea into words: Pip doing a planned day out, describing what it did where, how it
went, and how it felt about it, the way a person would. The user was careful to call this a trial, not a new rule. The model has
needed compromises before, so nothing goes into the main documents until results earn it. The results earned a next step. The user
saw the answer to the dropped landmarks immediately: famous places don't have to be part of Pip's day at all, because the clues have
always been about the country, the region and the town. So the trial now has its own branch, `planned-day`, and a three-step plan:
move the far landmarks into the clues, then work on "how it went" and Pip's reactions, which no version touched yet, then put it
together for the user to play.


## Session 164 — moving the famous landmarks out of Pip's day and into the clues

The first step of the planned-day trial was the one the user had already pictured: famous places a long way off stop being stops on
Pip's day and become clue material instead. The machinery existed, since a small reserve of landmarks has been held back for the clues
since session 98, chosen by fame. This version chooses by distance. Anything more than about 6 km out goes to the clues. Everything
closer stays available for the day.

Before building anything, the session answered the open questions from the records already on disk. Most of them changed shape once
counted. Holding the far landmarks back leaves a third of write-ups with no landmark to work from at all, against a tenth today, so
the risk was always going to be "mush", a day with nothing recognisable in it. The far landmarks were also already reaching the clues
whenever the write-up didn't use them, so the clue side would change less than expected, except in games where every landmark is far.
And the user asked a good question mid-way: does a clue know whether it is about the country, the region or the town? The game knows
which level it is asking at. Nothing knows what level the material is about, and distance can't tell you either: a landmark 10 km away
might be next door or in another town.

The most useful moment came from a reviewer agent reading the code with fresh eyes. The tool that measures far stops only looked for
names in the list the AI was given. Move the far landmarks out of that list, and a write-up that still named one, from memory or from
the town's article, would simply stop being counted. Tested on old write-ups with the landmarks moved on paper and not one word
changed, the old tool reported a drop from 13 to 8: exactly the improvement the pre-registered bar asked for, out of nothing. It was
fixed before the run.

The run itself, on thirty fresh places, passed. Write-ups with a stop more than 5 km away fell from 18 to 11, and none went the other
way. London stopped walking out to Richmond Park and back. The costs stayed inside the limits set beforehand, but they were real.
Concord, a suburb whose only landmarks were far, became a shopping centre, a golf course and a drive-in. Two clues placed Pip in the
wrong town, including a carousel "moved to the island" that is on Martha's Vineyard, not in Falmouth.

The user's response set the bar for the rest of the trial: it has to read well, interesting and telling a story while giving clues
to the location, not just facts. That also corrected the session's own read of the clues, several of which were figures copied out of
a description ("272 steps", "139 kilometres long"). The next step aims straight at it: how Pip's day went and what Pip made of it,
written so that each reaction is also a clue.

## Session 165 — asking Pip how the day went, and getting a mood instead

The trial's next two columns were the ones no version of the prompt had ever touched: how Pip's day actually went (a queue, a closed
door, a change of plan) and what Pip made of it. Before writing a word of prompt, the session counted how often they already happen.
A tool that labels each sentence went through 180 existing write-ups, and a second AI read every one of them without seeing the tool,
to catch what a word list misses. The answer was almost never: nine real events and one real reaction in 180. That reaction was the
one that showed what the target looks like, from the Australian outback: *"the green grass there surprised me — so alive in the dry
stretch."* It is a feeling and a clue at once.

Along the way the user made a call that loosened the rules. The small model will have to make up most of these events, since a
Wikivoyage paragraph rarely mentions a queue. The question was whether made-up facts about the place should count against it. The
user's answer was to let the model speculate. Only a beat that puts Pip in the wrong town still counts as a failure, because that
misleads the guess itself.

Two variations were tried on thirty fresh places. One simply asked Pip to *"say how it went and what you made of it."* The other also
removed the instruction that had always told the model not to invent anything, in case that was what held the events back. A third AI
read all ninety write-ups shuffled, with no idea which was which. Both variations failed, and in an instructive way. Real events didn't
rise at all: three write-ups in thirty had one before, and three or four did after. What rose was mood. The model answered "what you
made of it" with *"the weight of the day"*, *"that was enough"*, *"I made of it the clarity after the storm"*. Write-ups whose only
reactions were of that generic kind nearly doubled. Removing the don't-invent rule released no events either; it added a strange new
habit of insisting the day was real, *"it felt real, not imagined."*

That is the oldest lesson in the project arriving from a new direction. Back in the first sessions, asking a small model to hold a tone
of voice collapsed every character into the same warm diarist, while giving it an appetite, something to pay attention to, worked.
Asking for reactions is asking for a tone. The good beats in every version, including the unchanged one, came from things the model had
actually been handed: a beach still closed for radiation screening, a park shuttle that only runs April to October, a path to a tower
that was hard to find. About two thirds of the material Pip is given already contains something like that. So the next attempt points
the model at those, rather than at its feelings.

One practical note: this session's batch outlived the previous conversation, which ended with one arm three-quarters done. Re-running
the whole arm brought back the first 26 games word for word, a useful confirmation that the seeded setup really is deterministic.

## Session 166 — pointing Pip at what it was told, and getting the mood back

The last session found the good moments in Pip's days all came from things Pip had been handed: a closed beach, a seasonal shuttle, a
path that was hard to find. So this session tried the gentlest possible nudge toward them. One sentence went into the instructions:
*"Let something you were given change the plan."* It asked for no feelings, gave no examples, and named no kind of thing to look for.

Thirty fresh places were written twice, with and without the sentence, from identical inputs. Every input was checked identical apart
from that one sentence before anything was read. The read was done by a different AI from last time, with a different scoring sheet,
because one reader on one prompt is really just one reader. It quoted every candidate moment before deciding whether each counted, and
never knew which version was which.

It failed in the same way as before, only less sharply. Real "how it went" moments rose from two write-ups in thirty to four, nowhere
near the eight-point bar set in advance. What rose instead was the same stock language: *"drawn by"*, *"the warmth pulled me in"*, *"the
weight of the day settling"*. The model reads "change the plan" as an invitation to explain why it went places, and the small model's
vocabulary for why is a mood. One write-up did exactly what was hoped. At Narrabri in Australia, the guidebook's note that a mountain
track gets slippery when wet became *"the path … made slippery by the drizzle, so I turned back the way I came."* It is a real event,
taken from the input, with a consequence in Pip's day. The other new moments were muddled: Pip leaving a Munich beer hall *"when the
photo-ID request came — someone needed proof"*.

The reader preferred the new version two to one overall, as last session's reader also mildly preferred its new version. That
preference seems to come from the layout: the new write-ups broke into paragraphs, and several of the old ones went round in circles.
It is not the thing being tested.

Three attempts across two sessions, three nulls. For this model, asking for how the day went is not something a prompt sentence can buy.
The trial now goes to its decision point: the one change that did earn its place, keeping Pip's day to places it could actually reach,
gets played by the user beside the current version, and the user decides whether it comes back to the main build.

## Session 167 — the planned day held up beside today's, and the user chose structure over a merge

The trial reached its decision point. Fifteen fresh places were written twice from identical inputs: once by today's version, once by
the version that keeps Pip's day to places it could actually reach. Both were put on the game page as two blind pages, with which
version sat on which page shuffled day by day. Reading all thirty side by side, the reach version fixed the worst failures. In three
city-district games today's version had wandered off to another part of the city or a neighbouring town, and one of today's write-ups
went round the same two stops four times. Its own costs were smaller: it runs about a quarter longer, and it recites more often (a
temperature twice, a protected-area listing word for word).

The user raised the worry that started the trial's design. The famous places sat at the top of what Pip was given precisely because
they were famous. Cut them, and would the day thin out to "I went to the co-op, then the bookshop, then the café"? Tracing it through
the code mostly settled it. Today's version already holds the most famous nearby landmark back for the clues, and the reach version
sometimes feeds a more famous one, because it holds back less. But it exposed something the trial had not seen. The guidebook listings
are never limited by distance, on either version. In one Australian town, with no landmarks left above them, the two listings at the
top were 77 and 58 km away, and the model made them the day. It does not pick the most interesting thing it is given. It picks the
first.

That turned the decision. The user did not merge. A day left for the model to assemble from whatever sits at the top of a list is open
to chance, and nothing can be fixed place by place when the game drops Pip anywhere. The next step is a structured one: let the model
make the plan as a decision first (which stops, in what order, and one thing it was told that changed the day), which the code can
check, and only then write it.

## Session 168 — planning a day the code can read, and the question that has to come first

This was a planning session, and its output was a design rather than a result. The idea from S167 was to split Pip's write-up into two
steps: first the model makes the plan as data (which three stops, in what order, and one thing it was told that changed the day), and
only then writes the day from that plan. Each stop is chosen by a tag from the list Pip was given, which Apple's framework can enforce
while the model is still writing. That way Pip can't name a place that wasn't handed over, and the code can measure how far apart the
chosen stops really are before a word of prose exists. Distances never go to the model, because figures it is fed get recited back.
The code sorts, the model chooses, the code checks.

Planning it ran straight into one of the project's own rules: don't ask a small model to pick from a list, because it picks by
position. Sixty sessions ago, shuffling a list showed the older model taking whatever sat last almost half the time. A plan step is
exactly that kind of pick. The argument for building it anyway is that the one-step version already picks by position (S167's 77 km day
came from the top of the list), so the plan only makes the pick visible. But that cuts both ways. If Apple's model also picks by slot,
then "the model plans the day" really means "the order of the list plans the day", and a simple sort would do the same job with no
second call. So the first thing the next session measures is not the plan arm at all. It is a probe: the same planning call made twice
on twelve fresh places, once in order and once shuffled, to see whether the choices follow the places or the positions. It also checks
whether a structured call still gives byte-identical output on a fixed seed, which the whole paired method depends on and Apple's
documentation does not promise.

## Session 169 — the list plans the day

S168 had named the question that had to come before any of the planned-day machinery: when Apple's model is asked to choose three stops
from a list, is it choosing the places or the positions? This session asked it as cheaply as possible. Twelve fresh places were drawn,
and their real fetched material was gathered by running the game generator with a stand-in writer that produces no prose at all, so
nothing was spent on writing. Then each place's planning call was made three times: in the list's own order, in the same order with a
different seed, and with the list shuffled. If the model were choosing places, the same places should survive the shuffle about as well
as they survive a new seed. They did not. With nothing moved, a new seed kept about two and a third of the three picks; a shuffle kept
three quarters of one, barely above what random picking would give. Seven of the twelve shuffled plans were simply the first three
lines. The last line was never picked once in thirty-six plans, which is the mirror image of the older model's habit sixty-four sessions
ago, when it took whatever sat at the bottom. The pre-registered rule called the result mixed, by a quarter of a point, and the session
left that verdict standing rather than re-scoring it once the numbers were in; but the plain description is that the top of the list is
the plan. The consequence is that a sort may do everything the second call was meant to do.

Two things about the tooling are worth keeping for the writeup. First, Apple's structured output is deterministic in what it says but
not in how it spells it: the same seed gave the same stops and the same fact every time, while the framework's own JSON text came back
with its keys in different orders, so the comparison has to be made on a canonical form. A streamed call also confirmed that the fields
are written in the order the schema declares them, which the design had assumed from the documentation. Second, the instrument caught
itself before it was trusted: checked against hand-written answers, it scored a one-letter "fact" as a verbatim quote, because it matched
inside words. And the fact the model hands back is mostly a copied sentence from the place's description, sometimes with a line of
borrowed feeling stapled on, so a row that counts "grounded facts" would have passed while measuring recitation.

## Session 170 — sorting the list instead of asking for a plan

Session 169 had found that Apple's model, asked to choose three stops from a list, mostly takes the first three. Given that, the user had
two roads: build the planned-day machinery anyway, with a second model call, a schema and a way to check the legs, or simply put the list in
an order a real day could follow and let the habit do the planning. They chose the sort. It is pure geometry: within each block of what the
model is shown, close things come first, then things further out, then far things, then anything whose position is unknown. Among the
fetched landmarks in a band, the better-known one leads. Nothing is added or removed. Only the order changes.

What deserves keeping for the writeup is what the sort did before any prose was written. Running the real game path with a stand-in writer
over fourteen places showed that the top of the list changes a lot, and mostly in one direction. Landmarks had led the list simply because
they were rendered first; under the sort a close-by listing outranks a landmark two kilometres further out. Landmarks in the top three fell
from twenty to five. In Kanazawa that means the garden, the museum and the castle, because the famous things happen to be close. In a
small Australian town it means a supermarket, a bowling club and a chemist. That is exactly the worry the user raised two sessions earlier:
a day at the co-op instead of the Eiffel Tower. So the cost the arm is most likely to pay was visible, and written down as a veto, before
the model saw a single prompt.

Two quieter lessons. The tool that counts which list positions the opener used had been rebuilding the order from the record and assuming
landmarks came first. On this arm it would have scored the wrong slots, and so hidden the one effect the arm exists to produce. It now reads
the order from the prompt actually sent, checked both ways: unchanged on four hundred and six old games, and correct on every sorted one.
And comparing fresh feeds against the previous session's, a few hours old, failed for a reason that had nothing to do with the sort. The
landmark lookup itself returned a different set, once returning none at all. A control rebuilt later is not the same control, which is why
the paired runs freeze the fetched context. The session paused with the batch half run, handing the read to the next one.

## Session 171 — a nearer day is not a better game

Session 170 had sorted the list Pip is shown, so that close things come first and the model, which takes the top of the list, would
write a day a person could actually walk. This session read what that did, first on twelve paired places and then on thirty, with the user
playing the thirty blind on two shuffled pages.

The sort did exactly what it was built to do. The furthest stop in a day came in from 2.4 to 1.9 kilometres on the median. Openers reaching
more than five kilometres out fell from six to four, and on a read for whether the day could really be done it was better on nine places and
worse on one. And yet the user, playing blind, could not pick a side. Reading the pairs side by side shows why. The landmarks the sort pushed
down the list were the things that made a day worth reading: Bathhouse Row in Hot Springs, the goat races in a small Australian town, the
lake temple at Bedugul, Alcatraz and the cable-car museum in San Francisco. The sorted days were not empty, and every one still gave the
player something to start guessing from. They were flatter. Openers naming a famous landmark fell from twelve to eight. The user's verdict
is the finding worth keeping: recognisable places are worth the occasional "you couldn't get from there to there in a day". Route realism is
nearly invisible to someone playing, and recognition is the game. The only distance failure that still counts is a day that wanders into
the wrong town.

There was a smaller lesson about measurement on the way. The worry the sort was expected to trigger had been written down as "the first stop
is a shop". The user's actual worry was a day with nothing distinctive in it. A shop name can identify a village, and a café can be pure
filler without being a shop. The row was redefined in the user's terms before the larger batch, read by eye with no list of chains or
categories, and with no pretence of covering every case. And at the end the user raised the project's oldest idea again: drop a pin and let
an agentic model go and find the day for itself, rather than handing it a list. That was set aside for its own session.

## Session 172 — what a bad lunch actually is

The trial of a fuller opener had four loose ends: food stops creeping into the day, routes that double back, a temperature recited from
the weather feed, and famous national museums leaking the country. This session was meant to tidy them before closing the trial, and three
of the four turned out not to need fixing once the user said what they meant.

Food was the instructive one. The worry had been written down as "more food stops", which is a count. The user's actual concern was
different: a lunch at a named local place serving a local dish is good, because it is both part of the story and a clue. The bad case is a
day built out of global chains selling global food, which tells the player nothing about where Pip is. Read that way, across thirty days
from the trial's best arm, not one day was built from generics. Three had a single chain stop (a Hungarian Coop, a German supermarket snack
bar, a Philippine mall), each beside three or more stops that could only be in that place. About ten had a local dish or craft that was
itself a clue: coal-grilled lamb in Harbin, a Sicilian chicken dish in Alcamo, lacquerware in Bagan.

Routes that double back were accepted on the strength of the previous session. Recognisable places matter more than a walkable route, and
the attempt to make the model plan a route had only ever limited which places it named. Leaked museum names were accepted too: the page
masks the place name, and what remains is the kind of fame a player can reason from. The recited temperature is the one real fix, and
reading for it found that the counter only caught digits with a degree sign, so "one degree" spelled out in words slipped past. That goes
first in the next session, before the arm that tries to remove it.

The user also set the shape of what comes after: close the trial and bring back what was kept along with the lessons, then test the
project's oldest idea on a branch of its own (drop a pin and let the model fetch what it wants), and only then return to the clues.

## Session 173 — you'd just say the weather

The trial's last loose end was a temperature read straight off the weather feed: *"the temperature dropping to 9°C now"*, with the
feed's own bullet copied word for word. About one opener in ten did it. The first job was to look at what the model was given, and the
answer explained the failure. The weather block already told the model to let the weather be felt rather than recited, and the number sat
on the line right above that instruction. Asking more firmly was never going to work. The number had to go.

Before removing it, the counter had to see the failure properly. It only matched digits with a degree sign, so *"one degree"* in a
Hungarian town slipped past. Widened to catch numbers in words and checked against every opener since S150, it found eight more cases and
lost none. It also stayed clear of the four *"360-degree views"* and of a Buenos Aires street named *Humberto 1°*.

The arm removed the number and nothing else. On thirty fresh places, paired, the recitations went from four to zero, and the model made
up no temperatures in their place. The fear going in was that the number was the model's only sense of how cold it was. It wasn't: the
weather words carry that, and openers that got the warmth wrong went from two to one. Something unplanned did move, though. With the
number gone, the stock ending (*"the day folded tight"*, *"I walked home"*) nearly doubled, from eight openers to fifteen.

The user's reason for keeping the change was simpler than any of the counts. Pip is telling you about its day, and nobody tells a friend
it was nine degrees. They say it was cold and drizzly. The stock ending goes on the list to watch. With that, every loose end of the trial
is either fixed or accepted, and the next session brings what it kept back into the main line.

## Session 174 — what the trial kept

Eleven sessions of trying to make Pip's day read as a planned day out ended with a short list of what to keep. The user's instinct was
to take one thing into the default: stop feeding the temperature, since nobody tells a friend it was nine degrees. The bigger idea, feeding
the opener only the places a day there could reach, stays on the shelf. It fixed some broken games, but it bought a walkable route at the
cost of the famous places that make a mystery guessable, and the user had already ruled that a recognisable place beats a realistic route.

Even the one keeper doesn't go straight in. The temperature was measured on top of the shelved idea, never on the default the app plays,
and the one surprise it brought (Pip's stock ending nearly doubling) came on that other base. So the change waits for one more small run,
on the real default, with the ending pre-registered as the thing that could sink it.

The more durable result isn't an arm at all. Across the trial, from four directions, the same fact kept turning up: Apple's model builds
the day from whatever sits at the top of the list it is given. It doesn't pick the most interesting stop; it picks the first ones. Shuffle
the list and the plan follows the shuffle. Bonsai, the small open model, did the opposite and favoured the last line. That one finding
explains the impossible routes the trial started with, the famous stops that vanished when the list was re-sorted, and why a planning
step would have planned nothing. The other lasting answer is a negative one: asking the model for how the day went, or how Pip felt about
it, three different ways, bought a warmer voice and no more events. The only moments that read like a real day came from the source
material handing over a consequence: a slippery path, so Pip turned back.

Those findings, the rulings that closed the rest, and the instruments built along the way went back into the main notes, and the branch
merged with every experiment switched off but still reproducible by name.

## Session 175 — the default says the weather

The last session left one change waiting at the door. The temperature figure had been dropped from Pip's weather on top of an
experiment that was then shelved, and it had never been tried on the version the app actually plays. Its one surprise, Pip's stock
ending (*"and the day folded into the quiet"*) nearly doubling, had also come on that shelved version. So the change got one more small
run, on the real default, twelve fresh places, with the ending written down beforehand as the thing that could sink it.

It didn't. On the default the stock ending went down, six openers to four, and the other stock phrasing went from four to one. Nothing
else moved past its line, and no opener made up a temperature to fill the gap. The cleanest check in the batch came by accident. One
place, Cebu, had no temperature in its weather feed at all, so both versions got exactly the same prompt, and the model wrote exactly
the same opener, word for word. The only thing that differed anywhere was the line being tested.

The doubling at the last session, then, was never about the number alone. It came from the number going missing next to the shelved
experiment's extra wording about distances and planning a doable day. That's the project's old lesson about matched comparisons showing up
in a small way: a change measured on one base is a guess on another.

The model did pay for the change in one small way. With only "overcast" to go on, it sometimes adds weather of its own: rain at Ravello, fog
over the port in Bahrain. The user's ruling was short: it adds flavour, it isn't ideal, it's accepted. The default now says the weather the
way a person would, without the number. The stock ending, which turns up in a third to a half of openers whatever is changed around it,
is owed a session of its own, and gets the next one.

## Session 176 — the ending stays

Pip has a habit of ending a day by announcing it: *"and the day folded into the quiet"*, *"That was the end of the day."* The user wanted one honest
attempt at getting rid of it, and this session was that attempt.

The first step was to read every ending on hand, 113 of them, before touching anything. They turned out to be quoting the instructions back. The
prompt tells Pip, three different ways, that this is *the day*, and it ends with *"Close on one detail, then stop — with your last sentence finished."*
The endings come back as *the day* doing something, as *"the last thing I felt"*, as *"the last detail"*, and as Pip literally stopping:
*"I stayed there."*

Two small changes were tried, each touching only that closing instruction. The first dropped the word *last*, so the instruction asked for *every*
sentence finished. The stock ending disappeared completely, seven openers to none. So did most of the writing. Without a final sentence to build
towards, the model wrote one flat line per stop and quit, and the openers shrank by a third. That's the session's real finding: on this model the
words that tell it to finish properly are also what it writes the whole piece towards. The ending and the body hang off the same clause.

The second change kept that clause and pointed the closing detail at *a place you went*. At thirty places it halved the stock endings and left the
writing just as long and just as much a story. It also named fewer of the famous nearby landmarks, 29 against 38, and a few endings simply turned
into a flatter *"I finished there."* By eye it gave a slightly better last line, about the same day, and fewer of the recognisable stops the guessing
game runs on.

The user's call was short: leave it off, accept the ending. It counts as a result. The tic is understood now, it's measured on every future change,
and it isn't worth a famous stop.

## Session 177 — let the model plan the day

The project began with an idea that got shelved: drop a pin and let the model build the day itself, looking things up as it went, instead of the
harness fetching everything and handing it over. The feed grew because a small model needed it. This session asked whether Apple's model still
needs it, and planned the test.

The user's design is plain. First, ask the model the way anyone would ask an assistant: *plan me a day out here, today*. Give it the pin and the date,
nothing more, and some tools to look things up. Then hand what it found to a fresh copy of Pip, who writes the day as the guessing game. The
user's reason: *"I want to see how much we can let the model work."*

I got the first spike wrong. I gave the model a tool that returned the whole of today's feed as a list and asked it to choose. It chose the top two
items every time, on every seed, and when the list was reversed it chose the new top two. That is a real result: hand this model a list and the list's
order does the choosing. But it wasn't the user's idea, and they said so: *"we aren't asking it here's a list, pick."* The model is supposed to do the
looking itself.

So the second spike did that, live, against the encyclopedia, the travel guide and a weather service. Given just a name, the model guessed where the
place was, got it wrong every time, and once spent twenty-three lookups planning a day of metro stations. Given the pin's coordinates and the date,
it looked up the weather first, searched around the spot, read a few pages and planned real days in about fifteen seconds. Bilbao got its
cathedral, its old town and its Basque museum. It also drifted from Ravello to the next town along the coast, never named a real place to eat,
probably invented an airport café in Gunnedah, and lost Miryang outright. It had searched up a hospital fire, and the safety filter refused what
came back.

So the plan is a ladder. The model starts with as much freedom as it can take, and a piece of help comes back only when a measured row says it's
needed, and only that piece. The answer to *"how much can it do"* is the highest rung that still makes a good game.

## Session 178 — whose sources?

The build started well. The planner went into the host writer without touching the path that writes today's games: twelve old openers came back
letter for letter. A plan the model made live could be replayed from its own record to the identical plan, which matters because the web moves and a
re-run is otherwise a new draw. Then a small spike asked whether letting the model jump to a guide's *Eat* section would get a real restaurant into the
day. It didn't. The model barely opened the travel guide at all.

The user read that and asked the right question: *"why is it reading wiki? are we feeding it what to read?"* We were. Every tool I had built went to
Wikipedia or Wikivoyage, and three of them leaned to Wikipedia. The search gave it more slots, the reader defaulted to it, and the "what's near me"
list came only from it. So "it rarely opens the guide" was partly a fact about my tools. The user had wanted something else from the start: *"I
wanted the agent to make its own travel plan without being given sources."*

That led to a better conversation about what an agent is. No model has the internet. When I search the web, or when Google's AI plans a day in
Málaga, the program around the model runs the search and hands back text, and the model decides what to ask next. Apple's small model can run
exactly that loop. What it lacks is a search engine (Google's index is the expensive part, and it isn't the model), room to read (8,192 tokens
against a page that can be 25,000), and the judgment that comes with size. So we gave it a real search engine. Google's API is closed to newcomers
and Brave wants a card, so it's Tavily's free tier, plus a tool to read any page and one that names where the pin is, the user's pick.

On four fresh places it planned all eight days from sources it chose itself: travel blogs, tour operators, a city tourism site. When it asked where
to eat, it found a real deli in Santa Monica. Mostly it didn't ask. It invented the lunch, once putting New Orleans' Café du Monde in Kingston,
Ontario. That's the question the real run will count.


## Session 179 — the plan is the day

The build itself was plumbing, and plumbing done carefully. The planner from last session now runs inside the generator as an arm of its own,
switched off. It gets the pin, today's date, a tool that names where it is and the weather in words. Pip, the second model, writes from what it
planned. Pip's prompt is the control's, word for word, except for the block listing the day's stops. Each stop arrives with the sentence a fetched
page wrote about it. The user made one call before any code: the phone numbers, opening hours and coordinates that web pages carry don't go in.
A precise figure gets recited, and none of that was ever in the old feed.

Two things caught what the tests didn't. The first was running the real code over last session's eight recorded plans before anything new ran.
Fort Henry and the Rideau Canal were both being described by Britannica's opening lines about Kingston, because the cut kept the start of a long
paragraph and the mention came later. The second was a fresh reviewer reading the diff cold. It found that the sentence splitter I borrowed
returns only the last word of any text that doesn't end in a full stop. Most search snippets end in "…", so a description of the Rideau Canal
would have reached Pip as one word: "Ottawa". Every test I'd written ended its sentences properly, and all of them passed.

Then the user asked whether Pip could research too: "I went here, what can I do there?" The honest answer was that the evidence wasn't about Pip
at all. Pip had never run on this arm. What we had was the planner: 17 of the 24 stops it chose appear in nothing it looked up, and it searched for
somewhere to eat once in eight days. Some of those stops are real places it simply knew, and some are inventions like Café du Monde in Kingston,
Ontario. The user took that in a sentence: *"if the day it produces is good, all the second model is doing is re-writing it to be about its day
out."* So the next build goes between the two: a research step for each planned stop, which looks the place up the way a person would before
going. The writer stays exactly as it is.

## Session 180 — the map opens

Last session ended on a number: of the 24 stops the planner chose, 17 appear in nothing it looked up. This session started by reading those 17
instead of counting them. About nine are places any traveller would name: Széchenyi Baths in Budapest, the pier in Santa Monica. The model knew
them and didn't need to search. The real failures are narrower and almost all one kind. Seven of the eight food stops are made up or are only a
category: *"Local Diner"*, *"Restaurants in Pest"*, a Café du Monde in Kingston, Ontario. The planner is good at sights and bad at lunch. So the
research step gets a precise job. Look up each stop in its town, and come back with what there is to eat, see or buy there. It also gets a
precise way to cheat: "finding" an invented café by turning up one with the same name somewhere else. That is written down as the thing to check
before anyone believes it worked.

Then the user saw what the arm actually changes. The old game could only be played where an encyclopedia had an article, and only with the stops
that article listed. This one needs a pin. *"We should maximise the gains we get from this different style … more places and more potential stops
in them building the day narrative."* That makes the deliverable bigger than "is it better than the feed?" It becomes a map of where a small
on-device model with a search box can build a day out at all: in a city, in a town, in the countryside, in the middle of nowhere. A pin in empty
country plans in the nearest town, so the answer to the game has to become the place Pip actually went, not the dot that was dropped.

The last hour was the order of work, and the order changed for a familiar reason: measure before building. Both new questions, how many stops to
ask for and what happens on a pin no article covers, can be answered with the planner that already exists. Answering them first decides what the
research step costs and what "the town" in its prompt means. Cost was a number worth having too. A day looks like five to ten searches, so the free
tier holds somewhere around a hundred days a month. For a demo that spends nothing, that is a finding about feasibility, not a footnote.

## Session 181 — tell it the town

The plan was to measure before building: ask the planner for a day at four drawn places and four random dots on land, once for three stops and
once for "as many as you like", and read what came back. The random dots were their own small lesson. Of 27 points thrown at the globe, 22 were
sea and one was Antarctica. The four left were a village in rural Anhui, desert near Al Ahsa, the Hadramaut in Yemen, and the Isthmus of
Tehuantepec in Oaxaca. That is what "anywhere on land" mostly looks like: nowhere famous.

The first run looked interesting and was wrong twice. The "as many as you like" plans all had exactly three stops, because the structure the
model fills in still said three. And the three-stop plans for Zsámbék went to Budapest and Sturbridge's went to Boston, because the tool that
tells the model where it is standing was asking the map at a zoom level that returns the county. The planner was told "Hungary" and planned
Hungary's most famous day out. Both were in the harness, not the model, and both were found by reading the plans before believing any count.

Fixed and run again on the same places, the three-stop days moved home: Old Sturbridge Village, the ruined abbey at Zsámbék, the Cyprus Museum
and the Selimiye Mosque in Nicosia. Wrong-town stops went from about ten in 24 to none. What didn't move was lunch. Not one of the eight anchor
days names a real place to eat. That is the gap the next step, researching each stop, was planned to fill, and a second draw says the plan was
aimed right.

The open version, finally running open, did something nobody predicted. It planned one stop, and the stop was a restaurant: real, named,
in the right town, with a dish. Asked for "a day out … with somewhere to eat or drink" and no number, the model heard "find me lunch", and it is
very good at that. My pre-registration had been written to catch the open version cheating by planning too much, and none of its rules fired, so
on paper it won. It is not a day, and that hole in the rules is in the record as a failure of the rules.

The dots on land answered a question for later. Where the map has a town near the pin, the plan stays there, thin but honest. Where it has none,
the model goes to the region's famous centre: Dammam for the Saudi desert, Oaxaca City for a pin 250 km away. So a game built on free pins has to
score where Pip went, not where the pin fell, or the answer is always the provincial capital. Spike A cost 73 searches, under a tenth of the
month's free allowance.

## Session 182 — what it found out

A building session, and the cheapest kind: nothing ran against the web, so nothing was spent. The day planner already picks three stops. Now,
for each one, a fresh conversation with the same small model is told the stop and the town and asked to find out what there is to do, see,
eat or buy there. Whatever it writes back is trimmed and slipped under the stop as "You found out: …" for the writer to use. It can describe a
stop; it can't change the plan. That was the user's rule from two sessions ago, and it is what keeps the experiment about one thing.

Most of the work was making the comparison honest. The research version has to run on exactly the plans the plain version made, or a better
day might just be a luckier plan. So the plans are replayed from the record, and the replay refuses to carry on if anything differs: a different
stop, a lookup with no recorded answer, even the same stop described in different words. The review found that my first version checked only
the stop names, which is precisely the kind of matched-on-one-axis comparison this project has been burned by before. It also found the
replayed batch would have fetched fresh weather beside a frozen plan. Seven things in all, every one behind a green test suite.

The smoke test, run with no search key so it could spend nothing, turned up the first thing to watch. With nothing found, the model wrote
"Unable to find specific activities at Fort Henry", and the harness would have dutifully told the writer "You found out: Unable to find…".
One artificial case, so it's a row for the next read, not a fix.

Then the user asked the obvious money question: how do we stop paying for searches that find nothing? Last session's records gave a first
answer. About three in four paid searches fed something into the plan, and the gap was about the town, not the planet: with the town named,
84%; without, 67%. The research pass always names the town. The bigger idea is a heatmap: score every dot on the map for how much there is
there, for free, before spending anything, then plot how often research actually finds a day against that score. Where the curve falls off is
where the game stops drawing pins. It goes in as counters first, a map second, and a filter only once the map has earned it.

## Session 183 — can it actually do it?

The plan for the day was all instruments: a counter for wasted searches, a score for how busy a place is, then a careful spike with a
pre-registered gate. The user cut through it twice. First the scope: the only question is whether the model, given a place's name and the
open web, can plan a day out and write Pip's opener from it, on the same places the current game uses. Clues can follow later; random
pins on the map can wait. Then the method: stop pre-registering and just look. *"We've not even seen the plans."*

So we looked. Four places came out of the draw: Cologne, Boston's South End, Port Angeles, Chicago's Near West Side. Two of the four days
were in the wrong place, and neither was the model's fault. The lookup that tells the planner which town it is in had timed out, and the
game had quietly fallen back to the state's name. Told to plan a day in Illinois, the model planned one in Springfield, three hundred
kilometres from Chicago, and the opener walked Pip around Lincoln's home. Asking the same lookup by hand a minute later answered *Chicago*
at once. The other thing the first plans showed was the town itself as a stop: "Cologne", then a café, then a brewery. The user put it
plainly: Pip is visiting a place and telling you about the day there; the place isn't a stop.

Both fixed, the same four places again: every day in the right city, no towns as stops. Cologne's generic "Cologne Brewery" came back from
research as Früh am Dom, blue-jacketed waiters and all, which is exactly the job research was built for. The openers read well. They are
also noticeably more famous than the game's current ones: the cathedral, the Tea Party ships, the Bean, where the Wikipedia-fed game finds
a neighbourhood market and a brewhouse round the corner. Easier games, probably. Whether that is better or worse is what the next session's
side-by-side is for. One opener ended with Pip taking the ferry to Victoria, in another country, because research on a national park came
back about the town and its ferry. One instance, so it's counted, not fixed.

The counter built earlier in the day had its own lesson. Last session's headline was that searches with the town named fed the plan 84% of
the time, against 67% without. Run properly, a chunk of that was searches "feeding" a stop that was just the town's own name. Corrected,
it's 68 against 66: the town barely matters. And a distance check, bolted on at the end so the record can say how far each planned stop is
from the pin, caught both of the morning's wrong-place days, and then caught itself: its fallback search cheerfully matched the invented
"Port Angeles Cafe" to a real taproom down the road. A check that launders is no check, so it now counts only a match on the name.

The user also floated the bigger idea that this could be a real app, a day planner for wherever you're standing. It went into a planning
doc and onto the shelf until the probe answers. But it gave a second reason to care about the open web: if the agentic version works, the
game can drop Wikipedia entirely, and one town could give several different days out.

## Session 184 — about as good, and further away

The question was a single one: give the planner nothing but where it is, let it search the web and plan its own day, hand that to the
same writer the game already uses, and see whether the openers hold up against the game's own, which are built from Wikipedia articles
about things near the pin. Twelve fresh places, from Yerevan to a silver town in Chihuahua. The plain agentic version, a version with an
extra research step per stop, and the game's current design, all fed the same weather and the same pins, so that the plan was the only
thing that moved.

The research step went first, and quietly. With the same three stops and an extra paragraph of findings about each, two independent readers
couldn't reliably tell which opener had it: five to three, five to four, the rest ties. Three search credits a game and two lost games for
something nobody can see. It goes on the shelf.

Then agentic against the game. The user read them and called it split. The readers leaned to the game's version, but once you took out the
three where Pip's day wandered off, it was five to four. The prose was about even, which is what you'd expect: it's the same writer. The
user put the real point plainly: we know how well this model writes, so what we're actually comparing is how the day gets fed to it. The
Wikipedia version takes the nearest articles first and stays local. The agentic one finds the famous things, and the famous things are
sometimes eighty kilometres away.

That raised a question nobody had pinned down: what counts as the wrong place? The two readers disagreed about exactly those stops. The user's
answer: the opener isn't a real itinerary, it's a flavour of the area for someone to guess from, so whether you could actually do the day
doesn't matter. What matters is whether a stop would pull your pin away. Provins, from Paris, would: anyone who recognises it pins Provins.
Zihuatanejo, ten minutes from Ixtapa, wouldn't.

Reading the three failures back through the planner's own calls showed none of them was the model not knowing where things are. In Paris
the address lookup said "Ile-de-France", the model put the region in its search, and got guides to the whole region. In Fortaleza, Frommers
itself says the city's main attractions are the beaches outside it, and named the two it picked. And at Bromo, a pin in a national park
came back as just "East Java": the planner never knew it was at the volcano and planned a tour of the province. It has no way to see where
anything it finds actually is.

So the user didn't want to call it yet. The next idea is to give the planner what the Wikipedia version gets for free: Apple's own map data,
places around the pin and how far each is from you and from each other, and let the model plan a day from that, with Pip writing it up
afterwards as now. First job next session: find out whether MapKit can do that from where the generator runs, and what it costs.

Along the way the blind test itself needed fixing twice. Showing all three openers together gave the game away, because the two agentic ones
share a plan and the odd one out was obviously the game's. Splitting it into two separate questions, one variable each, was the fix.

## Session 185 — the map knows where things are

Last session ended on a diagnosis: when the planner sent Pip somewhere eighty kilometres off, it wasn't because it didn't know the area, it
was because it had no way to see where anything was. It got a pair of coordinates and a region name and searched the web from there. The
idea for this session was to hand it what a phone already has: Apple's map data, the places around the pin and how far each one is.

The first question was whether that's even possible from where the generator runs, a little command-line program on a Mac, not an app. It
is, with no key, no account and no setup. Ask for "things to do" inside five kilometres of the pin and you get back what a guidebook would
lead with: Notre-Dame and Sainte-Chapelle in Paris, the Templo Mayor beside Mexico City's Zócalo, Pancho Villa's museum in Parral. And
because the search is fenced to the area you give it, nothing from the next province can come back. The national park at Bromo needed a
wider fence, fifteen kilometres, and then it found the crater and the sunrise viewpoint. Asked to name the pin, the map said "Bromo Tengger
Semeru National Park", where the old lookup had said "East Java". The other way of asking for places, by category near a point, was useless:
it lists whatever is closest, which in a city means an ATM and a translation agency.

The costs were mostly good news. It's free. It throttles at about fifty requests a minute per program, and a game needs three or four. It
doesn't know opening hours, it only gives public transport times in some countries, and in Armenia it gives no directions at all. And
Apple's terms limit storing its map data, which matters for a website built from it. The user's call on that was the right one for an
investigation: see if it works before worrying about who owns it.

So we tried it: the same planner from last session, the same twelve places, the same random seeds, with the map's list added to its
request. Where it came back with a plan, every stop was on the list and within about a kilometre. No wrong towns at all, against three of
twelve before. But five of the twelve never came back. Handed sixteen named places, the model set about looking each one up on the web, and
kept going: the limit on lookups only tells it to stop, it doesn't stop it. At Dunedin it made eighty-five calls, mostly fetching the same
page over and over, until its memory for the conversation was full and the game was lost.

The user asked whether three stops was the problem. It isn't; the days that came back were exactly what a day out should be. The problem is
asking one small model to both choose and research. So the next shape splits it: the model plans the day from the map's list alone, which is
short and fits easily, and the program then fetches the detail for the three places it chose. The model chooses, the code fetches. That gets
built next.

## Session 186 — three stops off the top of the list

The shape was decided last session: the model chooses, the code fetches. This session built it. The map hands over a list of real places
near the pin with how far away each is; the model, with no way to look anything up, picks three, one of them somewhere to eat; then the
program fetches a description of each from Wikipedia, or from the web if Wikipedia has nothing, and the same writer as always turns them into
Pip's day. The distances stay with the planner. Pip never sees a number.

Joining the map to Wikipedia was the first surprise. Apple calls the cathedral "Notre-Dame Cathedral"; Wikipedia calls it "Notre-Dame de
Paris". Match on names and you miss the most famous building in the city. What the two agree on is where it is, so the program searches
Wikipedia for the name and takes the first article that sits within a kilometre of the map's own pin for that place. A kilometre, because a
restaurant called Au Vieux Paris searched its way to a garden on the other side of the Seine, three kilometres off.

Then twelve fresh places, the new way and the current way side by side, the same weather and the same everything else. The new way played
all twelve and never once sent Pip to the wrong town; the current way did it three times, reaching for something famous a few dozen
kilometres out: a cave over the border from a small Hungarian town, a gorge forty minutes from Salzburg, a sand dune by the next port down
from Swakopmund. Two separate readers, each shown the pairs with no labels, preferred the new way nine times out of twelve.

It's a good result and it's not yet an explanation. Twenty-eight of the thirty-six stops were the map's top two sights and its top
restaurant, so the planning step may be doing almost nothing a line of code wouldn't. The days are compact because the map only looks five
kilometres out, not because anyone planned a route. Every flaw the readers found came in through the web searches, not Wikipedia: a street
address recited word for word, a falafel shop described as being in the wrong city because the search found another branch, a council
website's menu read out as if it were prose. And Apple's terms mean a website can't be built on its map data anyway.

So the next question is sharper than "does it work": which part of it works? Next session runs four versions on one fresh set of places: the
map with the model planning, the map with code simply taking the top three, the game's own open data cut to the same small radius and the
same three stops, and the game as it is. If the open-data version holds up, the map was never the point, and the licensing problem
disappears with it.

## Session 187 — nothing within five kilometres

The map had won, last time, and the trouble was that nobody could tell why, and Apple's licence means its map can't feed the website anyway.
So this session took the lessons and left the map behind: a short list of real things near the place, the model planning from the list
with no way to look anything up, the program fetching the detail. The list came from open data instead: Wikidata's famous things with a
Wikipedia article, inside five kilometres. For lunch, one quick web search for a well-loved local place, checked against OpenStreetMap's
restaurants and cafés so that it really was in town. And because open data doesn't need a travel guide to have written about a place, it
could go anywhere: drop a pin on any land, find the nearest village, and play.

It went to twelve places the travel guide knows and twelve random points on land. Against the game as it is, on the places both could do,
two separate readers preferred the old way eight and nine times out of eleven. Five kilometres of Wikidata is thin, even in a city: San
Diego's Old Town had nothing, Saariselkä nothing, a Hungarian steel town nothing. And handed nothing, the planner did what a model does: it
made places up. One of them was an Arctic Circle viewpoint two hundred and fifty kilometres south of the town it was supposedly in.

The random points were worse. Most land is a long way from anything with a Wikipedia article. Of twelve pins, nine villages had nothing
famous and no named café within five kilometres, and the three that did made days nobody would want to play: a hamlet's kebab shop, a
park that doesn't exist, a museum that doesn't either.

Lunch was its own small lesson. Ask a search for a well-loved place to eat in Dzika Wola and it finds one in Gdańsk; in a Sudanese village,
one in Khartoum; in Saariselkä it finds a real café, which was nice. The check against the map caught the strays, but it had its own blind
spot. São Paulo has a bar called City, Sarajevo a restaurant called Central and San Diego one called The Mission, so notes that mentioned
"the city", "the central market" and "Mission Valley" each matched a restaurant the search had never heard of. A real local pick turned up
three times in eleven.

So the answer, for now: where the travel guide goes, the travel guide is better, and where it doesn't go, there isn't much of anything.
The wiki was never the narrow part.

## Session 188 — the same day, every time

The game has always put Pip at one exact point per place: the coordinate the travel guide gives for the town. Last session's idea was
that this is why a town plays the same day every time, so move the point around inside the town and the day should change with it.

Reading the code first turned that over. For the game as it ships, the point barely matters. The list of things Pip can do is the travel
guide's own listings, and they come out in the same shuffled order every time, because a long run of experiments wanted a re-run to see
exactly the same list. The famous landmarks nearby are picked by fame within fifteen kilometres, and moving the centre a kilometre or
two doesn't change which castle is the most famous. Only the experimental branch's short list, everything famous inside five
kilometres, really hangs off the point.

So the change became: let the point decide the order. Pick one of the guide's own listings as the day's centre (a café, a bridge, a
museum: always in town, always on land) and put the nearest of each kind first. The model plans from the top of its list, so the top
is what matters. Dunedin, from three different centres, opens on the Town Hall, the cinema and a pharmacy; on the art gallery, the
cinema and a second-hand bookshop; on a church, the swimming pool and a mall. Today it opens on the same three every time.

Measured before writing a word of story: across three centres, the first three things Pip is handed overlap about a quarter as much as
they do now, while most of the rest of the list stays. The experimental short list changes too, but it empties: in a third of the
centres there's less than two things to see within five kilometres. Whether a different list makes a different day, and whether it
costs the famous stops that make a place guessable, is next session's question, and the model's.

## Session 189 — the same town, three ways

Last session moved Pip's starting point around inside each town, so the list Pip plans from would start somewhere different each time.
This session let the model write the days. Twelve towns, three starting points each, and beside them the game as it is: the same town
three times from the one fixed point.

The first surprise was the control. The game as it is already varies a lot: across three days in one town from the same point, only
about a third of the named stops repeat. The model's own randomness does most of the work we thought was missing. Moving the start
point took that down to about a quarter, a real change, and in some towns a welcome one: Asunción's days reached the old colonial core,
Santa Fe's found the cathedral and the plaza.

But two readers, shown one day from each without knowing which was which, both preferred the fixed point, seven to five and nine to
three. Ordering by distance puts whatever is nearest at the top, and the nearest thing is often a shop. In Hiroshima the moved days went
to Costco and a bowling alley where the fixed ones went to the Peace Bell. And in Edelény, whose travel-guide page covers its whole
district, a start point twenty-five kilometres out built the whole day in another village. Variety, bought with the things that make a
place guessable.

That closed the experiment the branch was cut for. Fourteen sessions of letting the model plan its own day, from the open web, from
Apple's map search, from open map data, from a moved point. The answer is the same each time: the model plans from the top of whatever
list it's given and makes things up when the list is empty, so the day is only as good as the list. Only Apple's map search beat the
travel guide, and it can't be used on the web. What's left is a merge: the experiments switched off and tucked behind one door, the dead
ends removed, and the map-search idea kept for a phone app someday, with Android needing its own map source.

## Session 190 — one door

The experiments were done; this session put them away. Three of the ways we had let the model plan Pip's day came out entirely: planning
from the open web, the extra research pass on each stop, and the open-data planner. The two left, Apple's map search and the open-data
list read in order, now plug into the game through a single door. The game itself asks one question, "is there a day feed?", and for
the game everyone plays the answer is no. The map-search idea is shaped so that an Android phone could supply its own list of places
through the same door, without copying the rest.

A refactor like this is meant to change nothing, so the bar was that nothing changed, byte for byte. Twelve days were written before
the change and again after each half of it, on the same frozen inputs, and all twelve came back identical, every time, for the game as
it is and for the open-data arm. The map-search game did not, and the reason was Apple's map, not the code: asked the same question an
hour apart, it handed back a different restaurant. So instead of asking the map again, the test replays the map's recorded answers into
the new code and checks the whole day comes back the same. It does, and one changed character makes it fail.

What merging would change for the game people play: one small fix from weeks ago, a numbered list in a travel guide no longer ending a
sentence at "2.", which touched about one description in eight hundred. Everything else stays switched off. The merge itself waits for
the next session.

## Session 191 — back through the door

The experiment branch came home. Thirteen sessions of trying to let the model plan Pip's day from maps, the open web and open data
were folded into the main line in one step, with every one of those experiments switched off, the same way the last branch came back.
Nothing had to be reconciled: the main line had not moved while the branch was out, so the merge was a fast-forward, and the tests
came back to the same counts they had on the branch.

For the game people play, the only difference is the small fix from weeks earlier, where a numbered list in a travel guide no longer
cuts a sentence short at "2.". What the main line gains is the door built last session: the map-search day and the open-data day sit
behind it, ready to be switched on for a phone that can supply its own places. What comes next is not decided yet; for the first time
in a while there is nothing queued.

## Session 192 — the finish line

For the first time in nearly two hundred sessions, the question was not what to test next but when to stop. The experiment branch had
come home, nothing was queued, and the user drew the line: this was done to see what a small model on a phone or a laptop could
achieve, and it is not worth more time unless continuing has a clear gain.

So the remaining work is about showing what was learned. First, the answers written up on one page: how far a small on-device model can
carry a story-driven game, where each of the three routes broke (Apple's built-in model, a small open model running on an Android phone,
and Android's own on-device model, which never got past the hardware), and what works instead. Then the game itself goes live on the
web, where anyone can play the day's game, with the repository's front page rebuilt so a visitor sees the game first. A blog post sits
beside the game, telling the story. Last comes a decision on whether any of it deserves a life of its own: the lessons about working
with small models, the tools, or the ideas for other apps.

The work also has a second audience now. It is a record of what was built over months of self-employment, so the write-ups are aimed at
someone who might hire the person behind it first, and at a developer checking the evidence second.

## Session 193 — two readers

Writing up the results starts with a question about who reads them. One reader has two minutes and wants to know what was asked, what
the answer was, and whether the person who did it can be trusted with the work. The other is a developer who will pick one claim and
follow it all the way down to the record it came from. So the page is built for both: the answer and a table of the models that were
tried sit at the top, and every number in it links to the session where it was measured.

Laying out that table showed how easily a number can slip in from nowhere. Drafting it, I wrote down which phones run Android's own
on-device model, and nothing in the record says so. That cell became a question to look up rather than a fact. A dozen others did too.
The table also mixes units that look alike and are not: one model's speed was timed per story on a laptop, another's per whole game on a
phone. The plan says so in advance, so the page cannot rank them.

The early write-ups turned out to be older than anyone remembered. They were written around the twentieth session, when the project ran a
different model through a different library. Everything since, including the switch to a one-bit model on the phone, Apple's built-in
model on the web, and the finding that each model needs its own rules, came later. One part will be refreshed, one folded into the new
page, and one archived. The models that were tried and dropped stay visible, because what did not work is part of the answer.

## Session 194 — a source for every cell

The table of models was the first part of the write-up to be built, and the rule for it was simple: every cell names
where it came from, and a cell the record cannot fill says so. Following that rule turned up things nobody had written
down. The small open model was meant to cover older iPhones as well as Android, and it never ran on an iPhone at all.
Android's own on-device model was tried once, on a phone that could not run it, and never again. One model the early plan
listed as a candidate was never tried.

The record also held more than the plan expected. Nine models were tried and set aside on the way, not three: some were
too big to ship, two were too small to write sense, and one could not be built small enough for a phone even though it
wrote well on a laptop.

Then a second reader checked the table against the sources, without being told what to expect. It found two cells that
said more than their sources did. One claimed a model had been tried on a phone when it had only ever run on a laptop.
The other called an emulator a device. Both were small, and both were the kind of error that makes a careful reader stop
trusting the rest of the page. Fixing one of them, I made the same mistake again, writing a claim one step further than
the source went. Reading the source a second time caught it.

## Session 195 — the answer, in three sentences

The table of models was built; this session wrote the page around it. The question at the top is the one the project
started with: can a model that runs on the phone itself write a story worth reading? The answer under it is *yes, within
bounds*. Apple's built-in model writes a playable day out, as long as it only tells the story: code scores the guess and
hides the answer, because a small model asked to judge a guess makes things up. The small open model that runs on Android
invents facts, and Android's own model never ran on the phone that was tried.

Checking that answer against the record turned up something odd. At the very start the investigation named three ways it
could end, and in almost two hundred sessions nobody ever wrote down which one it had reached. One planning session asked
the question and left it open. So the page says which it thinks, and says that this is its own reading.

Two readers checked the page without being told what to expect. The first was given only the top half, the part a busy
reader sees, and asked what the question was, what the answer was, which model won and why, and one reason to doubt it. It
got all four, and then pointed out words the page used as if everyone knew them. The second checked every number against
its source. It found one claim cited to sessions that never mentioned it, and three that said slightly more than their
sources did. The most interesting was a line saying Apple's model never takes a town's name from memory. The record says
that held for 119 stories and then, in one later game, did not.

## Session 196 — clearing out the old write-up

The first write-up of this project was three documents, made around session twenty: a method, a map of which kind of
model is worth paying for, and a plan for what to build next. Nobody had touched them since session forty-four, and in
the hundred and fifty sessions after that the model they were built on was removed, Apple's model arrived, and every
plan in the third document was carried out. This session put the map and the plan in an archive, each with a note at the
top saying it is out of date and where the current answer lives.

Two parts of the map were still worth keeping. One was about the data: what the model is handed matters more than which
model it is. The other was about judgement: a small model can tell the story but cannot be trusted to decide whether a
guess is right. Both were rewritten from the later sessions and moved into the method document. The data half gained
things the old text never knew: the famous landmark is usually missing from the list a travel guide gives you, so it has
to be fetched on its own; and the model mostly picks the first three things it is given, so the order of the list
quietly plans Pip's day.

A reader then checked every number against its source. All of them were there. One, though, was the right number from the
wrong row: *six of eight* belonged to the arm beside the one the sentence described. That is a mistake a writer who
knows the record makes easily and a cold reader catches, which is why the cold reader is there.

## Session 197 — the method, brought up to date

The method document was written around session twenty, when the project ran Google's small Gemma models on an Android
phone. It said three things the next hundred and seventy sessions overturned. It said the model was the least important
part; it is not, because the same prompts and safeguards that kept one model from giving the answer away let another
one give it away three games in eight. It said the strongest move was to generate several versions and keep the best;
on a model that always writes the same thing for the same input, every extra version is a copy. And it closed on a
limit it could not see past: the small model wrote every day in the same shape and could not be talked out of it.

That limit had already been crossed, three times, within a few sessions of being written down: a trained model, a
bigger model and finally the same model all wrote in different shapes once each shape was spelled out. The document
never heard. So the new version says so, and ends on what really did not move: the model cannot judge a guess, one
model makes up facts about what it is handed, and Apple's model refuses some places outright with no way to switch that
off.

The biggest change is the order of the levers. The old text ranked them. The new one lists them and says the ranking
depends on the model: on Apple the setting that decides how the model picks its words mattered most, and the prompt
mattered most for keeping Pip in the right town. A rule that held one model in check did nothing on another, and the
reverse. Rules are earned on the model in use.

Two small things caught on the way: a figure cited to a session that did not hold it, and a sentence that dropped the
"obscure" from "wrong on 7 of 100". Both were right in spirit and wrong on the page, which is the gap a source check
closes.
