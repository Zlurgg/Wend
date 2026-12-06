package uk.co.zlurgg.game

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import uk.co.zlurgg.EngineLoadState
import uk.co.zlurgg.harness.FeedArm
import uk.co.zlurgg.harness.PinPlacement
import uk.co.zlurgg.narrator.BonsaiPrompts

/**
 * S62 game surface — a split screen: the map pane on top (a fixed sibling that owns its own gestures,
 * S60 fix) and Pip's chat thread below (the only scroller). The two are composed by [GameFrame]; the
 * map is [MapPane] (MapGuessSurface.kt), the thread is [ChatThread] (ChatThread.kt). Dev/status/error
 * screens keep the older padded-column layout.
 */
@Composable
fun GameScreen(
    engineLoadState: EngineLoadState,
    session: GameSession,
) {
    val state by session.state.collectAsState()

    // S63 — auto-start on launch: the moment the engine is Ready, if we're still on the (now dev-only)
    // IDLE state, just start a game (default ROTATE sense-lens) — no landing screen. Keyed on the load
    // state so it fires once when Ready arrives; the phase guard stops it re-firing after the game begins
    // (a rotation re-runs the effect, but phase is no longer IDLE by then).
    LaunchedEffect(engineLoadState) {
        if (engineLoadState is EngineLoadState.Ready && session.state.value.phase == Phase.IDLE) {
            session.startNewGame()
        }
    }

    var showDev by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PAPER)
            .systemBarsPadding(),
    ) {
        when (engineLoadState) {
            is EngineLoadState.Loading -> StatusScreen(headline = "Waking Pip up…", detail = null)
            is EngineLoadState.Failed -> StatusScreen(
                headline = "Pip won't wake up.",
                detail = "Engine load failed: ${engineLoadState.message}",
                isError = true,
            )
            is EngineLoadState.Ready -> GameBody(state, session)
        }

        // S63 — the dev tools (baseline batch + sense-lens) moved off the front door. A hidden long-press
        // hotspot in the top-start corner opens them; the default path is launch → playing.
        //
        // S128 — **and the arm badge lives in it**, in the corner iOS puts its own (`.topBarLeading`,
        // `GameScreenView.swift`). Android had none at all, on the platform that turned out to be
        // playing a different arm from the one every recent decision was taken on — a playtest here
        // could not have been read against the wrong arm because there was nothing to read.
        //
        // `switches`, not `label`, for S125's reason: the full label puts `default` and `path askpip`
        // on screen as the same truncated `v11_…`, and a badge that cannot separate the two arms it
        // watches is not a check. Taken from [GameSession.arm], so it is the session's own value and
        // not a second copy that can disagree with the game underneath it.
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(56.dp)
                // S128 — **no indication.** This hotspot is deliberately invisible, and with no
                // `MaterialTheme` in this app `LocalIndication` falls back to Compose's debug
                // indication — a flat grey box over the composable's whole 56.dp. It drew itself
                // across the map's top-left corner the moment the badge gave the Box content to
                // focus. An affordance whose entire design is *not visible* must not paint.
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                    onLongClick = { showDev = true },
                ),
            // S128 — **the CORNER, not the centre of the hotspot.** Centred in 56.dp it landed at
            // y≈28dp, which is exactly where `PaddedScreen`'s "Wend — Pip's grand day out" header
            // sits, and the two overprinted as `deWend` on the first emulator launch. The hotspot has
            // always been an invisible 56.dp square over that header; putting something visible in it
            // is what made the overlap show up.
            contentAlignment = Alignment.TopStart,
        ) {
            BasicText(
                text = session.arm.switches,
                style = TextStyle(fontSize = 9.sp, color = MUTED, fontFamily = FontFamily.Monospace),
                // The chip is for the PLAYING screens, where this sits over the map rather than over
                // paper and unbacked grey on satellite tiles would not be readable at 9sp.
                modifier = Modifier
                    .padding(start = 2.dp, top = 1.dp)
                    .background(PAPER, RoundedCornerShape(3.dp))
                    .padding(horizontal = 3.dp, vertical = 1.dp),
            )
        }
    }

    if (showDev) DevDialog(session = session, onDismiss = { showDev = false })

    // Session 40 — on game-end (correct guess OR give up), pop a modal with the answer + next round.
    // Dismissable to browse the reveal (map + transcript) underneath. Keyed on opener text to re-arm.
    val opener = state.opener
    // S94 — never during an auto-played batch: ten games would pop ten modals, and a headless run
    // that needs ten dismissals is not headless.
    if (state.phase == Phase.REVEALED && opener != null && !state.autoPlaying) {
        var dismissed by remember(opener.text) { mutableStateOf(false) }
        if (!dismissed) {
            RevealDialog(
                // S63 — a country win counts, even when they revealed via "Show me" without nailing the town.
                correct = state.correctGuess || state.winReached,
                anchorLabel = opener.anchorLabel,
                onNextRound = { session.playAgain() },
                onDismiss = { dismissed = true },
            )
        }
    }
}

@Composable
private fun GameBody(state: GameState, session: GameSession) {
    when (state.phase) {
        // S63 — IDLE is transient now (auto-start flips it to LOADING_OPENER on engine Ready). Show a
        // heading-out status rather than the old dev landing so there's no flash of dev buttons.
        Phase.IDLE -> StatusScreen(headline = "Pip is heading out…", detail = null)
        Phase.LOADING_OPENER -> StatusScreen(headline = "Pip is heading out…", detail = state.loadingDetail)
        Phase.ASKING -> AskingBody(state, session)
        Phase.REVEALED -> RevealedBody(state, session)
        Phase.ERROR -> PaddedScreen { ErrorBody(state, session) }
        // S128 — **the headline named an arm, and this session made that name false.** It said
        // "Running baseline…" because until now it was true: this app took `GameSession`'s parameter
        // default and really did play `ArmRails.BASELINE`. Pointing it at the resolver moved the arm
        // and left the claim behind — S110's rule, *a label that names a model is a claim about the
        // model*, one layer over. It now reads the arm off the session, so it cannot go stale again.
        Phase.BATCH -> StatusScreen(
            headline = "Running ${session.arm.switches}…",
            detail = state.loadingDetail,
        )
        Phase.BATCH_DONE -> PaddedScreen { BatchDoneBody(state, session) }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// The play surface: map pane + chat thread + fixed action bar.
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun AskingBody(state: GameState, session: GameSession) {
    if (state.opener == null) return
    GameFrame(
        mapPane = { mod ->
            MapPane(
                guessPin = state.guessPin,
                answerPin = null,
                // S63 — a tap just PLACES the pin (silent); Commit spends the guess and fires the verdict.
                onTap = { lat, lng -> session.placePin(lat, lng) },
                modifier = mod,
                // S95 — the board narrows to the finest unit the player has established. Null until
                // they land the country, which is the whole world and needs no framing.
                fitFrame = state.boardFrame,
                // S106 — and returns to it whenever a pin is refused, so "that's outside Iowa" is
                // followed by the board actually showing Iowa.
                refitToken = state.pinRefusals,
            )
        },
        thread = { mod ->
            ChatThread(
                items = state.toChatItems(),
                modifier = mod,
                // S109 — a tap on a blurred item photo, recorded while the place is still a secret.
                // The reveal screen deliberately does not wire this: by then the record is written.
                onReveal = session::recordImageReveal,
            )
        },
        actionBar = { AskingActionBar(state, session) },
    )
}

@Composable
private fun RevealedBody(state: GameState, session: GameSession) {
    val opener = state.opener ?: return
    // S68 — the postcard is part of the opener (always shown, via toChatItems), so no reveal-time append.
    val items = state.toChatItems()
    GameFrame(
        mapPane = { mod ->
            // S124 — the reveal is the only surface that draws the great-circle path, and
            // `guessPathSegments` is what enforces that: it needs BOTH pins, and the answer pin
            // exists nowhere else. Drawing it during play would give away the exact spot.
            val answerPin = LatLng(opener.jitteredCoord.lat, opener.jitteredCoord.lng)
            MapPane(
                guessPin = state.guessPin,
                answerPin = answerPin,
                onTap = null,
                modifier = mod,
                pathSegments = guessPathSegments(state.guessPin, answerPin, state.guessPathLine),
            )
        },
        thread = { mod ->
            Column(mod) {
                RevealSummary(state)
                ChatThread(items = items, modifier = Modifier.fillMaxWidth().weight(1f))
            }
        },
        actionBar = { RevealedActionBar(session) },
    )
}

/**
 * S62 — the split frame. Map top / thread bottom in portrait (map left / thread right in landscape),
 * with a draggable [ResizableSplit] between them (default 55% map / 45% thread, clamped 30–80%). The
 * map and action bar are fixed; only the thread scrolls. [splitFraction] survives rotation.
 */
@Composable
private fun GameFrame(
    mapPane: @Composable (Modifier) -> Unit,
    thread: @Composable (Modifier) -> Unit,
    actionBar: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val landscape = maxWidth > maxHeight
        // S62 — start with the map at its MIN size: on first read the chat is what you want space for;
        // you drag the divider down to enlarge the map once you're ready to guess. Clamp 30–80%.
        var splitFraction by rememberSaveable { mutableStateOf(0.30f) }
        val totalPx = with(LocalDensity.current) { (if (landscape) maxWidth else maxHeight).toPx() }
        val onDrag: (Float) -> Unit = { delta ->
            splitFraction = (splitFraction + delta / totalPx).coerceIn(0.30f, 0.80f)
        }
        if (landscape) {
            Row(modifier = Modifier.fillMaxSize()) {
                mapPane(Modifier.fillMaxHeight().weight(splitFraction))
                ResizableSplit(landscape = true, onDrag = onDrag)
                Column(modifier = Modifier.fillMaxHeight().weight(1f - splitFraction)) {
                    thread(Modifier.fillMaxWidth().weight(1f))
                    actionBar()
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                mapPane(Modifier.fillMaxWidth().weight(splitFraction))
                ResizableSplit(landscape = false, onDrag = onDrag)
                thread(Modifier.fillMaxWidth().weight(1f - splitFraction))
                actionBar()
            }
        }
    }
}

private val SPLIT_GRAB = 16.dp

@Composable
private fun ResizableSplit(landscape: Boolean, onDrag: (Float) -> Unit) {
    val sizeMod = if (landscape) {
        Modifier.fillMaxHeight().width(SPLIT_GRAB)
    } else {
        Modifier.fillMaxWidth().height(SPLIT_GRAB)
    }
    Box(
        modifier = sizeMod
            .background(PAPER)
            .pointerInput(landscape) {
                if (landscape) {
                    detectHorizontalDragGestures { _, dragAmount -> onDrag(dragAmount) }
                } else {
                    detectVerticalDragGestures { _, dragAmount -> onDrag(dragAmount) }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val grip = if (landscape) Modifier.width(3.dp).height(36.dp) else Modifier.height(3.dp).width(36.dp)
        Box(grip.background(DIVIDER, RoundedCornerShape(2.dp)))
    }
}


@Composable
private fun AskingActionBar(state: GameState, session: GameSession) {
    // S63/S94 — three guesses at the rung you are on. Primary row: Commit the placed pin (spends one;
    // the verdict is Pip-voiced). Enabled only when a FRESH pin is placed (moved since the last
    // commit), guesses remain at this rung, and no verdict is mid-flight ([GameState.canCommit]).
    val commitLabel = when {
        state.verdictPending -> "Pip is thinking…"
        // S97 — the clue is a real generation now (~15 s), and [GameState.canCommit] holds the
        // button while it runs so two guesses cannot resolve concurrently. Saying why beats a button
        // that has silently gone dead.
        state.clueRequested -> "Pip is finding you a clue…"
        state.guessPin == null -> "Tap the map to place a pin"
        state.guessPin == state.committedPin -> "Move the pin to guess again"
        else -> "Commit guess · ${state.guessesRemaining} left"
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PAPER)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        // S94 — during an auto-played batch, which game of how many. The played game renders live
        // underneath, which is the useful part of watching a ladder batch run.
        state.loadingDetail?.takeIf { state.autoPlaying }?.let {
            BasicText(
                text = "⚙ $it",
                style = TextStyle(fontSize = 12.sp, color = ACCENT, fontWeight = FontWeight.Medium),
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }
        // S94 — the ladder's position, stated. The playtest's question is whether the ladder reads as
        // progress, and a player who cannot see which rung they are on cannot answer it.
        LadderStatus(state)
        OutlinedButton(label = commitLabel, enabled = state.canCommit) { session.commitGuess() }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            // S128 — **the button renders, and the ARM decides whether it can ever light up.**
            //
            // It was behind a hardcoded `CLUES_AVAILABLE = false` since S81, whose comment left the
            // question open — *"whether the player should be able to ask as well is a playtest
            // question for S96"*. S124 asked it, and [ArmRails.clueOnDemand] is the answer that
            // merged into the default at S125 after its playtest. A compile-time `false` sitting
            // over a merged rail is not a switchable affordance any more, it is a rail that cannot
            // fire on this platform — so the constant goes and the gate is the state's, as on iOS.
            OutlinedButton(
                // S98 — [GameState.clueAvailable], not "is anything queued". Pre-generation
                // fills the queue at game start, so the old rule would have handed the player
                // every town clue before their first guess.
                label = if (state.clueAvailable) "Ask Pip for a clue" else "No clue waiting",
                // S128 — `clueRequested` joins the gate to match `ChatThreadView`'s. A generation
                // holds it for ~15 s and `askForClue` already returns early inside that window
                // (GameSession.kt:3016), so this changes no behaviour — it stops the button
                // *inviting* a tap that does nothing.
                enabled = state.clueAvailable && !state.clueRequested,
                modifier = Modifier.weight(1f),
            ) { session.askForClue() }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(label = "Show me", modifier = Modifier.weight(1f)) { session.giveUp() }
        }
    }
}

/**
 * S94 — one line naming what the player is currently hunting, and how far down the chain they are.
 * Never names the answer: a rung's [Rung.name] is the secret until it is revealed, so only the
 * *kind* is shown.
 */
@Composable
private fun LadderStatus(state: GameState) {
    val rung = state.currentRung ?: return
    // S114 — the mapping moved to `RungKind.huntingQuestion` when the iOS port showed why it must be
    // shared: reaching for `rung.name` here would print the ANSWER. Same words, one definition.
    val hunting = rung.kind.huntingQuestion
    BasicText(
        text = "$hunting  ·  step ${state.rungIndex + 1} of ${state.chain.size}",
        style = TextStyle(fontSize = 12.sp, color = MUTED),
        modifier = Modifier.padding(bottom = 6.dp),
    )
}

@Composable
private fun RevealSummary(state: GameState) {
    // S115 — WHAT the reveal says is [GameState.revealCopy], shared with the iOS front-end; this
    // composable only decides how it looks. The headline rule (S63's country win) and the
    // closest-guess line (S62's bestGuessResult, not the last guess) moved there unchanged.
    val copy = state.revealCopy() ?: return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PAPER)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        BasicText(text = copy.headline, style = TextStyle(fontSize = 13.sp, color = MUTED))
        BasicText(
            text = copy.anchorLabel,
            style = TextStyle(fontSize = 22.sp, color = INK, fontWeight = FontWeight.Bold),
        )
        // S116 — the landmark line sits ABOVE the distance, because it is what explains the two pins
        // being far apart; the distance underneath then reads as a fact rather than a contradiction.
        copy.foundVia?.let { line ->
            Spacer(Modifier.height(2.dp))
            BasicText(text = line, style = TextStyle(fontSize = 12.sp, color = INK))
        }
        copy.closest?.let { line ->
            Spacer(Modifier.height(2.dp))
            BasicText(text = line, style = TextStyle(fontSize = 12.sp, color = MUTED))
        }
    }
}

@Composable
private fun RevealedActionBar(session: GameSession) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PAPER)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        OutlinedButton(label = "Play again (dev)") { session.playAgain() }
        BasicText(
            text = "Daily-cadence persistence isn't in 13a — this button is for playtest iteration only.",
            style = TextStyle(fontSize = 11.sp, color = MUTED),
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Dev / status / error screens — the older padded-column layout.
// ─────────────────────────────────────────────────────────────────────────────

// Session 46/48/51 — how many random places one dev baseline batch generates + records.
private const val BATCH_COUNT = 10

// S107 — the CLUE-ONLY batch gets its OWN count, and it is deliberately not [BATCH_COUNT].
//
// S107's first run measured 36.9 s per anchor against a played game's ~340 s, and at ten anchors it
// could not read its own pre-registered rows: the invented-figure counter has a 4.8% base rate over
// the two rungs this batch generates, so ten anchors expects 0.6 events and a zero is unreadable
// either way. Thirty is ~18 minutes and moves that expectation to ~1.9 while roughly tripling every
// clue-side denominator (12 → ~36 served clues).
//
// It is a SEPARATE constant because the buttons that play a game share [BATCH_COUNT], and thirty
// played games is ~2.8 hours — the count that makes this batch affordable makes those unrunnable.
private const val CLUE_ONLY_COUNT = 30

@Composable
private fun PaddedScreen(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        BasicText(
            text = "Wend — Pip's grand day out",
            style = TextStyle(fontSize = 14.sp, color = MUTED, fontWeight = FontWeight.Medium),
        )
        Spacer(Modifier.height(16.dp))
        content()
    }
}

@Composable
private fun StatusScreen(headline: String, detail: String?, isError: Boolean = false) {
    PaddedScreen { StatusBlock(headline = headline, detail = detail, isError = isError) }
}

// S63 — the dev tools, moved off the front door (auto-start replaced the S48 landing screen). Reachable
// only via the hidden top-start long-press. Runs a baseline batch (the ~10-game playtest read) at the
// chosen sense-lens, or restarts a game. Launching a batch flips to Phase.BATCH (full-screen status);
// BATCH_DONE offers "Back to playing". The batch runner is preserved verbatim — it's how playtest reads
// are generated ([[feedback-good-clue-not-no-defects]]).
@Composable
private fun DevDialog(session: GameSession, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DIVIDER, RoundedCornerShape(12.dp))
                .background(PAPER, RoundedCornerShape(12.dp))
                .padding(20.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                StatusBlock(headline = "Dev tools", detail = "Baseline batch + sense-lens (playtest reads).")
                Spacer(Modifier.height(12.dp))
                // S128 — **the mask, on fixed content, first in the list.** The pill is a Compose
                // draw override, which is the change this project has learned a green build says
                // nothing about; and a covered term shows in only 3 of 12 played games, so watching
                // for one is a wait with no bound rather than a check. See [MaskedBubblePreview].
                MaskedBubblePreview()
                Spacer(Modifier.height(16.dp))
                // S94 — THE LADDER BATCH, first in the list because it is the only button here that
                // exercises anything BELOW the opener. Every batch above generates an opener and
                // stops, so the verdict, the rung routing, reveal-and-advance and the clue have never
                // been run headlessly. This plays each game to a real ending through the same
                // `resolveGuess` a tap goes through — scripted/peek, injected by lat/lng, never faked
                // taps (the parked S63 automated-playtest design).
                // S110 — THE ARM SELECTOR, above the batch buttons because it changes what every
                // one of them measures. Two buttons rather than a toggle, for the S83 reason: a
                // toggle is state you can forget you set, and every record here is labelled by the
                // generator that wrote it, so the arm must be a deliberate act.
                OutlinedButton(label = "ARM: Bonsai 4B (baseline)") {
                    session.armBonsai()
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(label = "ARM: Gemini Nano (platform, S110)") {
                    session.armNano()
                }
                Spacer(Modifier.height(6.dp))
                // S110 — the SEED row, pre-registered and cheapest-first. Two generations on one
                // prompt with the caches dropped between them; if the pair is not identical, every
                // place-matched A/B in the roadmap is off the table and the bench cannot replay.
                OutlinedButton(label = "Nano PROBE — status, version, seed ×2") {
                    session.runNanoProbe(); onDismiss()
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(label = "Run LADDER batch (×$BATCH_COUNT, plays each game)") {
                    session.runLadderBatch(BATCH_COUNT); onDismiss()
                }
                Spacer(Modifier.height(6.dp))
                // S100 — the CLUE-ONLY batch. The upper rungs' clues with no opener, no town clues
                // and no guessing: ~4× faster than a played game (60–90 s against 340 s), which is
                // what makes iterating on new upper-rung material affordable. It is a GENERATION
                // read, not a ladder read — run the button above afterwards for that.
                OutlinedButton(label = "Run CLUE-ONLY batch (×$CLUE_ONLY_COUNT, country + region only)") {
                    session.runClueOnlyBatch(CLUE_ONLY_COUNT); onDismiss()
                }
                Spacer(Modifier.height(6.dp))
                // S66 — the place-matched prompt-review A/B. Capture 10 random real-Wikivoyage places
                // ONCE (persisted to ab-anchors.json), then Replay runs the SAME places through the
                // opener + clue pipeline — run it on the baseline prompts and again on the rewrite.
                OutlinedButton(label = "Capture $BATCH_COUNT random anchors (A/B)") {
                    session.captureAnchors(BATCH_COUNT); onDismiss()
                }
                Spacer(Modifier.height(6.dp))
                // S132 — the web game's generation run: whole games over ab-anchors.json (captured
                // here, or pushed from the iOS capture), every clue generated before play, the fetch
                // frozen so the arms meet the same place.
                OutlinedButton(label = "GENERATE whole games over captured anchors (web game)") {
                    session.generateCapturedLadders(); onDismiss()
                }
                Spacer(Modifier.height(6.dp))
                // S83 — the typed-fields A/B is TWO buttons, not a toggle. A toggle is state you can
                // forget you set, and the whole value of a place-matched A/B is knowing which arm a
                // record came from; each button names its arm and each record carries it.
                OutlinedButton(label = "Replay — arm A (name — description)") {
                    session.replayCapturedBatch(FeedArm.A_DESCRIPTION); onDismiss()
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(label = "Replay — arm B (+ address & hours)") {
                    session.replayCapturedBatch(FeedArm.B_TYPED_FIELDS); onDismiss()
                }
                Spacer(Modifier.height(6.dp))
                // S84 — arm C keeps arm B's button rather than replacing it. B is rejected, but the
                // A/B/C comparison is only legible if the rejected arm can still be re-run on the
                // same anchors; deleting it would make "we checked" unreproducible.
                OutlinedButton(label = "Replay — arm C (+ hours only)") {
                    session.replayCapturedBatch(FeedArm.C_HOURS_ONLY); onDismiss()
                }
                Spacer(Modifier.height(6.dp))
                // S88 — the near-pin arm. Arm A's menu shape plus ONE extra line, the fetched
                // landmark, placed first. Its baseline is the arm-A button directly above, run over
                // the same captured anchors — that pairing is the whole design of this A/B, and S86
                // is why the anchors must come from `ab-anchors.json` rather than a re-draw (three
                // sessions of "place-matched" runs turned out never to have been menu-matched,
                // [[feedback-verify-the-control-is-held]]).
                OutlinedButton(label = "Replay — near-pin FIRST (arm A + fetched pin)") {
                    session.replayCapturedBatch(FeedArm.A_DESCRIPTION, withNearPin = true); onDismiss()
                }
                Spacer(Modifier.height(6.dp))
                // S90 — THE GATE. The pair is the two buttons above/below: identical anchors, identical
                // menu, the pin lines moved out of the primacy slot. If naming holds, the pin is doing
                // real work; if it collapses, S88 measured list position, not recognisability.
                OutlinedButton(label = "Replay — near-pin MID-MENU (S90 gate)") {
                    session.replayCapturedBatch(
                        FeedArm.A_DESCRIPTION,
                        withNearPin = true,
                        pinPlacement = PinPlacement.MIDDLE,
                    )
                    onDismiss()
                }
                Spacer(Modifier.height(6.dp))
                // S90 #1 — the SUBTRACTION arm. v11 minus the duplicated weather clause, nothing
                // else. Its baseline is the "near-pin FIRST" button above, over the same anchors.
                // The read is one number: does the wind still open 47 openers out of 47.
                OutlinedButton(label = "Replay — minus the weather clause (S90 #1)") {
                    session.replayCapturedBatch(
                        withNearPin = true,
                        angle = BonsaiPrompts.OpenerAngle.PLAIN,
                    )
                    onDismiss()
                }
                Spacer(Modifier.height(6.dp))
                // S90 #2 — the ROTATION. Five attention-domain cells, round-robined one per game, on
                // top of #1. Menu-matched so it can be read against #1 rather than against a redraw.
                OutlinedButton(label = "Replay — rotating angles (S90 #2)") {
                    session.replayCapturedBatch(withNearPin = true, angle = null); onDismiss()
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(label = "Run baseline batch (×$BATCH_COUNT, random)") {
                    session.runBatch(BATCH_COUNT); onDismiss()
                }
                Spacer(Modifier.height(6.dp))
                // S89 — the same random batch WITH pins, which is what the played game now feeds. The
                // Replay buttons above are the menu-matched A/B and need a captured anchor list; this
                // one draws FRESH ([[feedback-fresh-anchors-each-pass]]) and exists to produce a SET
                // OF TEN OPENERS TO READ, which is a different question from "which arm names more".
                OutlinedButton(label = "Run batch WITH pins (×$BATCH_COUNT, random)") {
                    session.runBatch(BATCH_COUNT, withNearPin = true); onDismiss()
                }
                Spacer(Modifier.height(6.dp))
                // S90 — the same fresh-anchor read under the rotation. The replay buttons answer
                // "did the tic move on the same ten places"; this one answers the question the
                // rotation actually exists for — do ten DIFFERENT days read as ten different days
                // ([[feedback-fresh-anchors-each-pass]]).
                OutlinedButton(label = "Run batch — rotating angles (×$BATCH_COUNT, random)") {
                    session.runBatch(BATCH_COUNT, withNearPin = true, angle = null); onDismiss()
                }
                Spacer(Modifier.height(6.dp))
                Spacer(Modifier.height(6.dp))
                OutlinedButton(label = "Restart a game") { session.startNewGame(); onDismiss() }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(label = "Close") { onDismiss() }
            }
        }
    }
}

@Composable
private fun BatchDoneBody(state: GameState, session: GameSession) {
    StatusBlock(headline = "Baseline done.", detail = state.loadingDetail)
    Spacer(Modifier.height(16.dp))
    OutlinedButton(label = "Run another baseline (×$BATCH_COUNT)") { session.runBatch(BATCH_COUNT) }
    Spacer(Modifier.height(6.dp))
    OutlinedButton(label = "Back to playing") { session.startNewGame() }
    BasicText(
        text = "Pull the recordings with: adb pull …/files/game-sessions/",
        style = TextStyle(fontSize = 11.sp, color = MUTED),
        modifier = Modifier.padding(top = 6.dp),
    )
}

@Composable
private fun ErrorBody(state: GameState, session: GameSession) {
    // S115 — the typed copy is shared, so both front-ends say the same thing about a failure.
    val (headline, detail) = state.errorCopy()
    StatusBlock(headline = headline, detail = detail, isError = true)
    Spacer(Modifier.height(12.dp))
    OutlinedButton(label = "Try again") { session.startNewGame() }
}



// ─────────────────────────────────────────────────────────────────────────────
// Shared atoms.
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun RevealDialog(
    correct: Boolean,
    anchorLabel: String,
    onNextRound: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DIVIDER, RoundedCornerShape(12.dp))
                .background(PAPER, RoundedCornerShape(12.dp))
                .padding(24.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BasicText(
                    text = if (correct) "You got it! 🎉" else "Pip made it home.",
                    style = TextStyle(fontSize = 18.sp, color = INK, fontWeight = FontWeight.SemiBold),
                )
                Spacer(Modifier.height(10.dp))
                if (!correct) {
                    BasicText(
                        text = "Pip went to…",
                        style = TextStyle(fontSize = 13.sp, color = MUTED, textAlign = TextAlign.Center),
                    )
                    Spacer(Modifier.height(4.dp))
                }
                BasicText(
                    text = anchorLabel,
                    style = TextStyle(
                        fontSize = 26.sp,
                        color = INK,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    ),
                )
                Spacer(Modifier.height(6.dp))
                BasicText(
                    text = if (correct) "Nicely done." else "That one was tricky. Ready to send Pip out again?",
                    style = TextStyle(fontSize = 13.sp, color = MUTED, textAlign = TextAlign.Center),
                )
                Spacer(Modifier.height(20.dp))
                OutlinedButton(label = "Next round") { onNextRound() }
                Spacer(Modifier.height(6.dp))
                BasicText(
                    text = "See the reveal",
                    modifier = Modifier.clickable { onDismiss() }.padding(8.dp),
                    style = TextStyle(fontSize = 13.sp, color = ACCENT, fontWeight = FontWeight.Medium),
                )
            }
        }
    }
}

@Composable
private fun StatusBlock(headline: String, detail: String?, isError: Boolean = false) {
    Column {
        BasicText(
            text = headline,
            style = TextStyle(
                fontSize = 18.sp,
                color = if (isError) ERROR_RED else INK,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        detail?.let {
            Spacer(Modifier.height(6.dp))
            BasicText(
                text = it,
                style = TextStyle(fontSize = 14.sp, color = if (isError) ERROR_RED else MUTED),
            )
        }
    }
}

@Composable
private fun OutlinedButton(
    label: String,
    enabled: Boolean = true,
    modifier: Modifier = Modifier.fillMaxWidth(),
    onClick: () -> Unit,
) {
    val bg = if (enabled) BUTTON_BG else BUTTON_BG_DISABLED
    val textColor = if (enabled) INK else MUTED
    Box(
        modifier = modifier
            .background(bg, RoundedCornerShape(6.dp))
            .border(1.dp, DIVIDER, RoundedCornerShape(6.dp))
            .let { if (enabled) it.clickable { onClick() } else it }
            .padding(vertical = 12.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = label,
            style = TextStyle(
                fontSize = 14.sp,
                color = textColor,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            ),
        )
    }
}
