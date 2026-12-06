# Game-screen redesign — chat-thread + map, one engaging surface

> **Planned S60-close (2026-07-16) for a dedicated design/implementation session ([[feedback-session-separation]]).**
> The S60 map-pin testing pass played real games and found the ASKING screen is "a bit of a mess of
> different things" — image, opener, map, clue list, buttons all stacked in **one scrolling `Column`**
> (`GameScreen.kt:64-69`, `.verticalScroll`). That single container is *also* the root of the gesture bug
> (the parent scroll eats the map's pan/pinch drags). So the fix isn't a patch — it's a screen redesign.
> This plan is the design brief; the next session builds it, then we resume the coherence playtest on the
> redesigned surface.

## S61 — DESIGN LOCKED, ready to implement (2026-07-16)

> **Handover for a fresh implementation session.** S61 was a design/refinement session
> (`[[feedback-session-separation]]`): decisions below are settled with the user; the next session
> builds them, then resumes the S60 coherence playtest on the redesigned surface. The design brief that
> follows this section (unchanged) is the "why"; this section is the "what to build".

### Locked decisions

- **Split:** map pane top, chat thread below. Map is **user-resizable** via a draggable divider,
  default **55% map / 45% thread**. Map is FIXED (non-scrolling, owns its gestures) with `+/−` zoom
  buttons; only the thread scrolls. Landscape = side-by-side (`Row`, map left).
- **Messenger thread:** opener, clues, guess-verdicts all render as bubbles — Pip left, player right —
  one running conversation.
- **Opener arrives whole, up-front** as Pip's bubble(s) at game start (NOT progressive — the S40
  "Read on · N more" reveal + guess-early bonus is dropped; it no longer scores anything now the map is
  the guess mechanic). Retire the progressive branch of `OpenerCard`; keep `openerParagraphs()`.
- **Photo = one of the clues in the rotation.** No separate reveal button, no blur. Delivered as a photo
  bubble via the normal "Ask Pip for a clue" flow.
- **"Pip is typing…" bubble** at the thread tail when a clue is requested but not yet ready (prefetch
  still running) — replaces the muted "Pip is finding a clue…" hint.
- **Player action bubble:** each *submitted* guess shows a small right-aligned "📍 Here?" bubble, then
  Pip's verdict bubble.
- **Distance = temperature band only in the thread** (e.g. "Warm — the right area!"), NO km. Exact km
  stays on the REVEALED screen only.
- **Verdict text stays the deterministic band strings** — geometry referees, never the model
  (`[[e2b-voice-not-referee]]`).

### Verified facts (checked S61)

- **maplibre-compose 0.13.0:** `CameraState.position` is a synchronous var (`getPosition`/`setPosition`);
  `CameraPosition.copy(zoom = …)` exists. `+/−` buttons drive
  `camera.position = camera.position.copy(zoom = (z ± 1).coerceIn(0.0, 18.0))` — no gesture dependency
  (emulator-pinch-proof). Suspend `animateTo(pos, durationMs)` exists for smooth zoom (optional polish).
- **Clue rotation** = `FORAGER / ARCHITECT / LINGUIST` (`Prompts.kt:511`); the image is currently a
  *separate* `revealImage()`/`imageRevealed` path being folded into the rotation.
- The map-in-scroll gesture conflict resolves for free once the map is a fixed *sibling* of the thread,
  not a *child* of the scroller.

### Implementation

**1. State (`GameState.kt` / `GameSession.kt`) — small, load-bearing.** The current state can't
reconstruct interleave order (`revealedClues` and `guesses` are two parallel append-only lists), so add
one ordered log:
- `GameState`: add `timeline: List<TimelineEvent> = emptyList()` with
  `sealed interface TimelineEvent { data class ClueRevealed(val clue: RevealedClue); data class GuessScored(val result: GuessResult) }`.
  Opener is NOT logged (always first, from `state.opener`). The "📍 Here?" player bubble is *synthesized*
  from each `GuessScored`.
- Fold photo into rotation: extend `RevealedClue` →
  `data class RevealedClue(val lens: ClueLens?, val text: String? = null, val image: PostcardImage? = null)`.
  In `startPrefetch`, when `opener.image != null`, enqueue one photo `RevealedClue` once at a
  pseudo-random slot. **Delete** `revealImage()`, the `imageRevealed` flag, and the "Reveal today's
  postcard" button.
  - **`lens` nullable ripples to 3 sites — guard all:** `ClueRow`/`PipBubble` display (`clue.lens?.name`),
    the recorder write in `tryFulfillClueRequest` (`head.lens?.name`), and `detectAnchorLeak(head.text,…)`
    (skip when `text == null` — a photo can't leak the anchor name).
- Append points: `tryFulfillClueRequest()` → `ClueRevealed(head)`; `submitPinGuess()` → `GuessScored`.
  Keep existing `guesses`/recorder writes (timeline is additive).
- **Fix "closest guess" bug** (`GameScreen.kt:397` shows LAST, not closest): add
  `bestGuessResult: GuessResult? = null`; keep the min-distance result in `submitPinGuess()`. REVEALED
  reads `bestGuessResult`; live thread keeps `guessResult` (last).

**2. Camera (`MapGuessSurface.kt`).** Change `GuessMap` to accept `camera: CameraState` (instead of
creating it internally); drop the hardcoded `.fillMaxWidth().height(300.dp)`, apply only the passed
`modifier`. Move the default first position to the caller's `rememberCameraState(...)`.

**3. Screen (`GameScreen.kt`) — bulk.** New private composables:
- `GameFrame` — `BoxWithConstraints`; `landscape = maxWidth > maxHeight`; `Column` (portrait) / `Row`
  (landscape); holds `var splitFraction by rememberSaveable { mutableStateOf(0.55f) }`.
- `MapPane(guessPin, answerPin, onTap, camera, modifier)` — `Box { GuessMap(matchParentSize); ZoomButtons(align TopEnd) }`; owns `rememberCameraState(firstPosition = CameraPosition(target=Position(25.0,5.0), zoom=0.4))`.
- `ZoomButtons(camera)` — stacked `+`/`−`, mutate `camera.position` (verified idiom above).
- `ResizableSplit` — ~16.dp grab strip; `Modifier.pointerInput` + `detectVerticalDragGestures`
  (portrait) / `detectHorizontalDragGestures` (landscape);
  `splitFraction = (splitFraction + drag/totalPx).coerceIn(0.30f, 0.80f)` using `maxHeight`/`maxWidth` px.
- `ChatThread(items, listState)` — the ONLY scroller; `LazyColumn`,
  `LaunchedEffect(items.size){ animateScrollToItem(last) }`, left/right alignment.
- Bubbles: `PipBubble` (left), `PlayerBubble` (right, "📍 Here?"), `PhotoBubble` (reuse the framed-Box +
  `AsyncImage` + failure-placeholder extracted from `PostcardImageCard`), `VerdictBubble` (band only, no
  km), `PipTypingBubble` (left, "Pip is typing…").
- `ActionBar` (FIXED) — Ask Pip (enabled when `queuedClues.isNotEmpty()`; exhausted-clue hint stays as
  muted bar text; the *pending* hint becomes the `PipTypingBubble` in-thread), Submit pin (enabled when
  `guessPin != null`), Give up. Move the dev "Run baseline batch" button out of the play frame.
- Projection `GameState.toChatItems(): List<ChatItem>` (pure): ALL opener paragraphs first (each →
  `PipBubble`), then `timeline` in order (`ClueRevealed` → `TextClue`/`Photo`; `GuessScored` →
  synthesized `PlayerPin` + `Verdict(result.band)`); finally, when `state.clueRequested`, append a
  `Typing` item → `PipTypingBubble`.
- REVEALED keeps the same split: map shows both pins (`answerPin = opener.jitteredCoord`, read-only) +
  **exact km** + closest-guess line (from `bestGuessResult`); thread shows the full transcript + reveal
  summary (`anchorLabel`, clues used); action bar → single "Play again (dev)". `RevealDialog` unchanged.
- Retire in-scroll `MapGuessForm`, `ClueAndGiveUpRow`, `GuessHistory`, and progressive `OpenerCard`;
  **keep** `openerParagraphs`, `OutlinedButton`, and the extracted framed-image Box.

**Sequencing:** (1) state changes → (2) hoist camera → (3) `GameScreen.kt` UI (projection → bubbles →
`ChatThread` → `MapPane`/`ZoomButtons` → `ResizableSplit`/`GameFrame` → `ActionBar` → rewire
`AskingBody`/`RevealedBody` → landscape).

### Deferred — NOT this pass

- **Model-chosen appropriate emoji** in Pip's messages (a prompt-side E2B voice change, gated + read like
  any voice axis) — park until the redesigned surface is playtested. *(User idea, S61.)*
- Divider snap-to-extents + double-tap collapse/expand toggle (clamp + drag ships this pass).
- Voice-*dressing* the deterministic band verdict (kept flat/canned — `[[e2b-voice-not-referee]]`).

### Verification (implementation session)

- **Build:** `./gradlew :androidApp:assembleDebug` (+ `:androidApp:testDebugUnitTest`) pass.
- **Device playtest** (user drives — `[[feedback-harness-driving]]`), ~5–8 games, human read
  (`[[feedback-good-clue-not-no-defects]]`): map pans (out of scroll) + `+/−` zoom in AND out + tap
  drops pin; divider drags (default 55/45, survives rotation); thread interleaves opener → pin → verdict
  → clue in order; verdict band-only (no km); photo arrives as a Pip photo bubble via "Ask Pip";
  "Pip is typing…" shows on a pending clue; auto-scrolls to newest; reveal shows both pins + exact km +
  genuine closest (not last) guess; landscape side-by-side holds. Findings feed Track-B planning.

## Context — why redesign, not patch

The map-pin mechanic works (Haversine + bands, S59), but the *screen* doesn't sell it. Findings from the
S60 playtest:

1. **Everything is in one vertical-scroll `Column`.** Map, opener, blurred image, clue list, buttons —
   a flat undifferentiated stack. Reads as a form, not a game.
2. **The map can't be operated.** Because it lives inside the parent scroll, vertical drags belong to the
   scroll, not the map — so pan/pinch don't reach it; only double-tap (zoom-in) works, with no way to zoom
   out. Fixing gestures *requires* pulling the map out of the scroll.
3. **The guess verdict is six canned strings** (`GuessScoring.kt` `DistanceBand.verdict`), shown as a flat
   line. Functional but not conversational.
4. **The reveal says "Your closest guess" but shows the *last* guess** (`GameScreen.kt:397` reads
   `state.guessResult`, overwritten every submit). Mislabel to fix in passing.
5. **One image per place** (`WikivoyageFetcher.leadImage`, `prop=pageimages` — single curated lead).
   So the image is a single fixed asset — good for a reserve-its-space, no-wait treatment.

## The vision (user, S60) — a conversation with Pip over a map

Combine opener + clues + guesses into **one chat thread**, so it feels like Pip is really talking to you,
paired with an always-present map you guess on directly.

### Layout

- **Split screen. Map = top half; chat thread = bottom half.**
  - **Map (top):** its own **non-scrolling** region (owns its gestures — fixes the drag conflict).
    Tap to drop the guess pin. **`+/-` zoom buttons** on the map (sidesteps emulator pinch entirely and
    the scroll fight for zoom). Portrait = top half; **landscape = left/side half-screen.**
  - **Chat thread (bottom):** the scrollable part. Pip's messages as **chat bubbles**, interleaved with
    the player's actions, as one running conversation.
- **Guessing = tap the map → drop pin → Pip replies in a bubble.** The warmer/colder verdict arrives as a
  chat message, not a static label. So the thread reads:
  `opener bubble → (user drops pin) → Pip's response-to-guess bubble → next clue bubble → …`
  i.e. **opener 1, response to your guess, opener/clue 2** — openers, clues, and guess-feedback all one
  stream.
- **Image: always present but blurred, click-to-reveal.** Load it in immediately so it **reserves its
  space** (no layout shift, no wait) and the blur makes it obviously an unlockable clue. Revealing it
  still costs a clue (keep the S57 economy — counted in the tally). Unblurred on reveal.

### Why this shape

- **Map out of the scroll** = the gesture fix falls out of the layout, not a separate hack.
- **Chat framing** turns the flat opener/clue/verdict stack into Pip "talking to you" — leans into the
  conceit (Pip writes to a friend who knows where they are) without headlining the guess.
- **Blurred-image-in-place** kills the load wait and the layout jump, and reads as a clear "spend a clue"
  affordance.

## Open design decisions (resolve early in the session, before building)

- **Guess verdict as a bubble — still the 6 canned band strings, or authored per-bubble?** Keep them
  deterministic (geometry referees — [[e2b-voice-not-referee]]); the question is only tone/wording and
  whether the E2B voice later *dresses* the flat verdict. Recommend: keep canned for now, richer strings,
  revisit voice-dressing post-redesign.
- **Show exact km in the bubble, or band-only?** ("~340 km away" over-informs / aids triangulation —
  carried kink from S59.) Recommend band-only in the live thread, exact km on reveal.
- **"Ask for a clue" affordance in a chat UI** — a button below the thread, or a tap on a "Pip is
  typing…"-style prompt? Where do the *action* buttons (ask clue, unlock image, give up, submit-less pin
  guess) live relative to the map and thread?
- **Split ratio + landscape** — exact portrait split (50/50? map slightly smaller?), and the landscape
  side-by-side. Does the map stay fixed while only the thread scrolls?
- **Reveal screen** — does the same split persist (map shows both pins up top, thread shows the summary),
  or is reveal a distinct layout? Fold the "closest vs last guess" relabel in here.
- **Fixed bits vs scroll** — confirm: map fixed, action buttons fixed, only the message thread scrolls.

## Build shape (once design is agreed)

- Restructure `game/GameScreen.kt` ASKING (and likely REVEALED) from one `verticalScroll` `Column` into a
  **fixed map pane + scrollable chat pane** (e.g. `Column { MapPane(Modifier.weight); ChatThread(...) }`
  with the thread as the only scroller; landscape via `Row`). New composables: a `ChatThread` +
  `PipBubble`/`GuessBubble`, a `MapPane` wrapping `GuessMap` with zoom controls.
- **Zoom buttons:** drive the existing `rememberCameraState` (nudge `zoom`) in `MapGuessSurface.kt` — no
  gesture dependency. Confirm the `CameraState`/`CameraPosition` zoom-set idiom against maplibre-compose
  0.13.0 live ([[feedback-verify-current-standards]]).
- **Map gesture ownership:** with the map out of the scroll the drag conflict should resolve; verify pan
  works, keep zoom on the buttons regardless (emulator pinch = ⌥/Cmd-drag, unreliable).
- **Blurred image:** render the image immediately in a fixed-size slot with a blur modifier; tap → unblur
  + count the clue (reuse the existing `revealImage()` path, `GameSession.kt`; the image is already
  fetched up-front so there's no wait).
- **Message model:** the thread needs an ordered list of typed items (opener paragraph(s), each revealed
  clue with its lens, each guess-response). Derive from existing `GameState` (`opener`, `revealedClues`,
  `guessResult`/`guesses`) — likely a small `List<ChatItem>` projection, no new persistence.
- **Fix in passing:** "Your closest guess" → either track the min-distance guess of the round or relabel
  "Your last guess" (`GameScreen.kt:397`, `GameSession.kt` `submitPinGuess`).

## Files
- `game/GameScreen.kt` — the redesign lands here (ASKING → map pane + chat thread; REVEALED; landscape).
- `game/MapGuessSurface.kt` — `GuessMap` + new zoom `+/-` controls; map now owns its gestures.
- `game/GameSession.kt` / `game/GameState.kt` — a `ChatItem` projection for the thread; verdict/closest
  fixes; reuse `dropPin`/`submitPinGuess`/`revealImage`.
- `game/GuessScoring.kt` — verdict strings only if we retune tone (mechanic unchanged).

## Method / arbiter
- **Design-first:** agree the layout (split ratio, chat model, affordance placement, landscape) *before*
  code — sketch/mock, react, then build.
- **Human read is the arbiter** — after building, resume the S60 coherence playtest on the new surface
  (~5–8 games): does it feel like talking to Pip, is guessing-on-the-map satisfying, does the blur-reveal
  land ([[feedback-good-clue-not-no-defects]]). User drives the device ([[feedback-harness-driving]]).
- **Two-track:** still the bench. Findings + the redesigned surface feed the Track-B planning session; the
  clean build inherits the *layout decisions*, not this code.

## Read-first
- `docs/plans/bench-spike-game-loop-playtest.md` "Part A" — the S60 testing brief this grew out of (the
  map-pin mechanic, kinks list, what-you'll-see walkthrough).
- CLAUDE.md "Settled, don't relitigate" — map-pin + Haversine intent; guess is geometry, model never
  referees.
