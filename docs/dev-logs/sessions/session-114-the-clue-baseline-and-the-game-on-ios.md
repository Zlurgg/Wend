# S114 — the clue baseline nobody had taken, and the game on iOS

**593 tests** (21 `androidApp`, 573 shared, **562 on Native**). Two arcs, and the first one's finding
is that it had no job to do.

---

## 1. THE LADDER WAS NEVER MISSING

The kickoff — written by me at the S113 close and approved — said every iOS entry point routes to an
opener path and that the session's work was to **port the ladder**. **Both false.**

`-batch N` → `runBatch` → **`GameSession.runLadderBatch`**, the S94 scripted/peek auto-player, wired
on iOS **since S111**. `buildGameSession` already supplied `upperRungMaterial`, `unitImageFor`,
`itemImageFor`, `reverseGeocode` and `anchorPicker`. The button labelled *"Ladder batch ×3"* was
accurate; I "fixed" it as stale, broke its `running`/`status` handling, and reverted.

**Nothing was blocked — it was never run.** S112 and S113 used `-capture` / `-replay` / `-openers`
exclusively, so three sessions measured the game's opening move and nothing below it. The only thing
built was `tools/run_ios_arm.sh ladder`, so the batch is repeatable and reads itself.

### The structure worked first time, with no changes

n=10 whole games: 5 `GUESSED_CORRECTLY` / 5 `OUT_OF_GUESSES`, **earned 7** rung moves and 4
reveal-and-advance, **36 clues served, 0 dropped**, town bands spreading BULLSEYE→LUKEWARM, all 6
wrong-country pins voiced at COUNTRY, median wait **0.0 s**, town image 52% against a 59% projection.

### RECITATION IS A FEED PROPERTY, NOT A MODEL PROPERTY

**17/36 = 47%** of served clues lift ≥6 words verbatim. Beside its baseline that is not a finding
about this model:

| | Apple (S114) | Bonsai (S107) |
|---|---|---|
| all rungs | **47%** | **41%** |
| COUNTRY | **60%** | **60%** (COUNTRY+REGION, pre-fix) |

I nearly reported the 47% as an Apple failure before checking. *A baseline computed on a different
denominator is not a baseline* (S107) — the all-rungs and COUNTRY-only figures differ by 13–16 pp on
**both** arms, so they are quoted separately.

### The human read splits by rung, and says the same thing

**TOWN is good** — grounded 23/25, observational, Pip's voice: *"The crypt of Notre-Dame
Basilica-Cathedral was full of people, mostly men."*

**COUNTRY is encyclopedia**, and often not Pip at all — first person in **6 of 10** COUNTRY clues
against 15 of 25 at TOWN. It reproduced **S107's wrong-unit-noun defect with the same figure** —
*"over 340 million people"* — found there on Bonsai. Two clues invented outright from thin upper-rung
slices, including a **fabricated sign** the clue prompt explicitly bans.

**So the planned `ladder` vs `ladder-minimal` bracket was NOT run.** The baseline says it would
measure the wrong variable: the town rung works under that prompt and the upper rungs fail under it
in ways already documented on Bonsai. It is also not a clean A/B — `runLadderBatch` has no
place-matched replay **by design** (user, S94), right for structure rows and wrong for a prompt arm.

**On the clue side the Apple model is not the bottleneck.** The upper-rung FEED is, and it is
model-independent and predates this branch.

---

## 2. THE GAME, ON iOS

User's steer: *"it doesn't need to be 1:1 — the beauty of using native UI is that we can have the
best of both."* That sharpened the architecture rather than loosening it.

**Shared MEANING, native PRESENTATION.** `ChatItem` and `toChatItems()` moved from `androidApp` into
`commonMain`: `ChatItem` names no UI type and the projection is a pure function of `GameState` — it
was Compose-adjacent by accident of where it was written. The alternative was a second hand-written
projection in Swift, **the S111 defect one layer up**, where the difference would read as a
difference in *the game*. Bodies byte-identical, so every measured Android baseline is untouched.

Four SwiftUI files: `GameModel` (an `@Observable` holding one `GameState` and forwarding intent, with
**no game logic at all**), `ChatThreadView`, `GuessMapView`, `GameScreenView`. `ContentView` routes
`-autorun` to the bench harness and everything else to the game — **one binary, two faces**, which is
what *the app IS the test bench* means.

### The port found a real leak, and the fix is shared

The iOS status bar labelled itself with **`Rung.name`** and printed **"Hungary" on screen before the
first guess** — `name` is the ANSWER at that rung. Android had the safe mapping in a private `when`;
it is now **`RungKind.huntingQuestion`** in `commonMain` and both front-ends use it, because a second
hand-written copy is a second chance to pick the wrong field. Android's rendered string is unchanged.

### A test caught my own wrong expectation

The shared tests run on Kotlin/Native, which is not a formality: `messageParagraphs` splits on a
**lookbehind** and a shared regex must clear the ENGINE at production length (S111), so one case is a
real 188-word opener. And one case failed — **a sentence ending in a closing quote does not split**,
because the lookbehind wants `[.!?]` immediately before the whitespace and `spoke."` ends on the
quote. Recorded as behaviour, not filed as a bug: the fix is a wider lookbehind and the surface it
would move has a baseline since S62.

### Two defects the screenshots showed, that no test would have

The map opened on about a third of the globe — neither `MKCoordinateRegion` nor `MKMapRect.world`
gives the world, because both are re-fitted to the viewport's aspect ratio and the map is a short
landscape strip. An explicit `MapCamera` distance is the one form MapKit does not re-fit. And the
control bar squeezed three flexible items until *"Commit"* hyphenated to *"Com-mit"*; the rung status
is an overlay now.

**Running it is what found both.** Neither is reachable from a passing build.

### What is deliberately NOT done

**The map is MapKit, and the chosen target is MapLibre** on Android's own `openfreemap/liberty`
style. Adding the SPM package means hand-editing `project.pbxproj`, and the iOS build is what the
S112–S114 measurement harness runs on — breaking it would take the bench down with it. The surface is
one input and one callback, so the swap touches no caller.

**Unported Android surfaces, enumerated rather than discovered later:** `RevealSummary`,
`ResizableSplit` (the draggable map/thread split), the landscape layout, `RevealDialog`, and
`errorCopyFor`'s typed per-`ErrorKind` copy. `DevDialog` has an iOS equivalent in the bench sheet.
