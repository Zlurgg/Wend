# S115 — the first human game on iOS, and what six green builds could not see

**604 tests** (21 `androidApp`, 583 shared, **572 on Native**), 0 failures.

The kickoff's argument was S106's: *the playtest that paid for itself in one game* — two human games
found three defects that five sessions of clue-only batches had reported clean. **Nobody had played
on iOS at all.** This session played it.

**The count: eight defects, and not one was reachable from a passing build.** Six green iOS builds
and 604 green tests shipped, among other things, a game that could not be finished.

---

## 0. STEP ZERO, AND A NUMBER THAT WAS NEVER RIGHT

Green: 21 `androidApp` + 573 shared (562 Native). **That is 594, not the 593 CLAUDE.md claimed.** The
three components were right and the total was a slip — carried forward for a session because nobody
adds the row up. Corrected here rather than propagated again.

---

## 1. THE MAP IS MAPLIBRE ON BOTH ARMS

`maplibre-gl-native-distribution` **6.29.0**, on Android's own style URL —
`https://tiles.openfreemap.org/styles/liberty`. The point is not the renderer, it is that **two arms
now share one basemap**, so a map observation carries between them instead of being confounded by
Apple's cartography differing from OSM's (user, S114).

Its own commit, build verified either side, because `project.pbxproj` is what the S112–S114
measurement harness runs on. The edit is five parts (`XCRemoteSwiftPackageReference`,
`XCSwiftPackageProductDependency`, a `PBXBuildFile`, `packageReferences`, `packageProductDependencies`)
and `plutil -lint` validates the result. **`Package.resolved` is committed and pins by revision** — an
unpinned `upToNextMajorVersion` would let the renderer move underneath a measurement run silently.

`GuessMapView` kept its S114 interface — one input, one callback — so the swap touched no caller.

### The constant that does not travel

Android's `WORLD_START` is a flat zoom `0.4`. Lifting the number put **Australia and most of the
Pacific off-screen while the status bar asked "Which country?"**, because a MapLibre zoom is only
meaningful against a viewport size and Android's map pane is 55% of a tall phone where this one is a
strip above the action bar.

**A constant is a rail too** (user, S112): what travels is the constant's *job* — "fit the world" —
not its value. The zoom is computed from the laid-out width, and applied only when **both** the
viewport and the style have arrived. A camera set before the style loads is discarded, which cost one
build to learn.

### MapLibre Native iOS will not go below zoom 0

`minimumZoomLevel = -2` notwithstanding. Two builds rendered at zoom 0 while the **centre** set in the
same call took effect — so the request reached the map and only the zoom was clamped. Measured by
reading longitudes off the render, not assumed.

Consequence: **the whole world cannot fit a phone width** — about 280° visible, and the player pans
for the rest. That is parity rather than a shortfall; Android's floor is 0 too and it opens narrower
still at 0.4. Nothing in the game has ever assumed the board shows all of it.

---

## 2. THE SURFACES S114 LEFT BEHIND — AND THE ONE THAT WAS NOT ON THE LIST

The kickoff enumerated two as **needed**: `RevealSummary` (the reveal said only "Play again") and
`errorCopyFor` (iOS printed the raw `errorDetail`). Both are ported, into `commonMain` as
[`RevealCopy.kt`](../../../shared/src/commonMain/kotlin/uk/co/zlurgg/game/RevealCopy.kt), because
**a second hand-written copy is a second chance to pick the wrong field** (S114) and this is the exact
surface that rule was written for — S62 already shipped that mistake once on Android, where the
reveal's "closest guess" line rendered the *last* guess.

Two arities rather than one default argument: **a Kotlin default does not cross the ObjC seam**, so
Swift would have seen only `revealCopy(usesMiles:)` and the iOS front-end would be naming the unit
itself — a second place for the platforms to disagree about S104's one-rule-one-unit.

Ten new tests. Two of them exist for the wrong fields that still read perfectly: a headline that
denies the country win `winReached` records, and a distance line taken off the wrong result.

### …and the third surface, which the table did not have

**Fit-on-advance, and the re-fit on a refused pin (S95/S106).** `boardFrame` and `pinRefusals` were
already on shared `GameState`; the S114 port simply did not read them. **iOS had been playing without
the board ever narrowing to the unit just earned.**

S106 measured what that costs: a player told *"it was Iowa"*, who pinned Tennessee, Michigan and
Arkansas in sixty seconds, was refused three times with nothing ever bringing the board back, and gave
up four seconds later.

⇒ **AN ENUMERATED LIST OF SURFACES IS ONLY AS GOOD AS WHAT WAS PUT ON IT.**
[[feedback-port-every-surface]] says to enumerate every surface and diff each against its source. The
enumeration happened; this was not in it, because it is not a *view* — it is two fields threaded from
state into a view's parameters, which is exactly the shape an inventory of screens does not see.

---

## 3. THE PLAYTEST — FIVE DEFECTS FROM THE SCREEN

### 3a. THE REVEAL CRASHED ON EVERY GAME

`SIGABRT`, and the backtrace names it exactly:

```
swift_beginAccess → fatalError
Coordinator.mapView(_:viewFor:)          ← reads answerAnnotation
MapLibre  (addAnnotation, synchronously)
Coordinator.replace(_:with:title:on:)    ← holds &answerAnnotation inout
Coordinator.sync(guessPin:answerPin:on:)
```

`MLNMapView.addAnnotation` calls `mapView(_:viewFor:)` back **synchronously**. The `inout` on the
stored property was therefore still held exclusively when the delegate ran, and the delegate read that
same property to decide the pin's colour. Swift's exclusivity check traps on the overlap.

It fires when the **answer** pin is added — so "it crashed on my second guess" was the guess that
ended the game, and **every reveal there has ever been on iOS would have crashed.**

Fixed twice over, deliberately: `replace` returns instead of writing through an `inout`, so nothing is
held across a call that re-enters; and the role travels **on** the annotation (`RolePointAnnotation`),
so `viewFor` reads nothing the coordinator owns. Neither obvious alternative was safe — the title is
display copy, and identity-against-a-stored-property is what crashed.

⇒ **A RE-ENTRANT CALLBACK MAKES AN `inout` ON A STORED PROPERTY A CRASH, NOT A STYLE CHOICE.** No test
here could have caught it and no build could either: it needs a real `MLNMapView` to do the
re-entering.

### 3b. THE ZOOM BUTTON'S TAP TARGET WAS THE GLYPH

Reported as *"zoom controls seem to overlap with the pin sometimes so they seem unresponsive"*. They
were not overlapping anything. A `.plain` button hit-tests its **label**, an `Image` hit-tests the
shape it **draws**, and the rounded-rect background had been applied to the `Button` from the outside
— so 36 pt of visible chrome wrapped a `+` a few points across, and **every tap that missed the
strokes fell through to the map and dropped a pin.** Which is precisely what "overlaps with the pin"
looks like from the player's side.

`contentShape` on the label, background inside it, 44 pt — the minimum touch target this had been
failing by a wide margin.

⇒ **A USER'S DESCRIPTION OF A SYMPTOM IS EVIDENCE ABOUT THE SYMPTOM, NOT ABOUT THE CAUSE.** "Overlaps
with the pin" was an accurate report of what the screen did and a wrong theory of why, and both halves
were useful.

### 3c. THE OPENER STARTED HALFWAY DOWN ITSELF

Reported as *"it looks like the text goes under"*. Two causes, and only one of them was the divider.

Android does **not** scroll on the initial 0 → N fill, deliberately, with the reason written down at
S62: *"the opener arrives as several bubbles at once and auto-scrolling to its last line would hide
the start of the opener — the thing you most want to read first."* The S114 port dropped the guard, so
iOS landed the player mid-opener with a bubble clipped at the map edge.

The seed goes in `onAppear`, not only `onChange`: the view is built with the opener already in hand,
so `onChange` never fires for the first fill and a naive guard would have swallowed the first *clue*
too.

⇒ **A MECHANICAL PORT'S FAILURE MODE IS A VALUE THAT CHANGES AND STILL COMPILES** (S111) — **and a
dropped guard is that with nothing left to compile at all.** The Compose original carried its
justification in a comment; the Swift had neither the guard nor the comment, so nothing on the iOS
side recorded that a decision had been made.

### 3d. THE ONE REQUEST PATH IN THE APP WITH NO USER-AGENT

Reported as *"pic didn't load for this one, reason?"*.

`grep WEND_USER_AGENT iosApp/` returns **nothing**. Every Kotlin fetcher sets `WEND_USER_AGENT`;
Android's Coil pipeline sets `WEND_USER_AGENT_OKHTTP` and has since S57/S62, when Commons 403'd Coil's
default. **`AsyncImage` cannot carry a header at all**, so the S114 port shipped the postcard sending
URLSession's default — a string with no contact address, which is the lowest rate-limit class under
Wikimedia's own policy and precisely the condition S83 hit as a 429.

`RemoteImageView` replaces it with a `URLSession` carrying `WEND_USER_AGENT_URLSESSION` and a disk
cache.

**Causation NOT established, and said so.** A sweep of all 42 recorded Commons URLs came back 429 — but
**the sweep sent no agent itself and tripped the limit, so it measured its own probe**; a paired retest
a minute later returned 200 on every agent including URLSession's. The missing agent is a real defect
against a documented policy with two sessions of prior evidence, and it is fixed. Whether it is what
emptied that bubble is unproven.

⇒ Which is why the second half matters more. **An image channel fails invisibly** (S108) and S114's
*"picture didn't load"* is the only reason this was noticed at all — but a bare "didn't load" cannot be
diagnosed afterwards: it is equally a 429, a 404, a timeout, or **an SVG no decoder here can read**,
and that last one is live, since most Commons flags are SVG (`UnitImage.kt`) and `UIImage` can no more
decode one than Coil could. The label now carries the reason. **The next one names itself instead of
being reconstructed from a screenshot.**

### 3e. THE BOUNDARY, THE RESIZE AND THE GOING-UNDER WERE ONE FIX

*"no clear break between map and text"*, *"no way of resizing map"*, *"it looks like the text goes
under"*. A one-pixel `Divider` answers none of them; a 26 pt bar with a grip and a rule top and bottom
answers all three, because it **reads** as a hard edge, it **says** drag me, and it **is** what does
the dragging.

That settles the kickoff's `ResizableSplit` **decide** — it listed a fixed 260 pt map as maybe right
and said the playtest would say. It said.

The map stays at the **bottom** (user: not against it once the boundary reads as a boundary), and the
split **opens at its floor** (user: *"start the map at min size to give most respect to the part the
user will need to play"*) — the writeup is what the player works from and is the first thing on
screen, so it gets everything the clamp allows and the board takes the minimum. Pulling the map up is
one drag, made at the moment the player knows how much board they want.

**Kept unchanged on the user's word:** the Ask Pip / counter / Commit bar, and the game options under
`…`.

---

## 4. WHAT THE RECORD SAID THAT THE SCREEN DID NOT

One completed game, `game-20260904-173228-ko-lipe.json` — **Ko Lipe, Thailand, `OUT_OF_GUESSES`**, four
guesses, one pin refusal (so the S106 re-fit was **exercised**, not merely present).

### 4a. THE FACT CHECK PASSES, AND THE FACT IS A CLUE

*"today was a rainy Saturday — fact check this. It's a great clue if it's actually the correct day of
the week in the location."*

Fed to the model: **`Today is Saturday 5 September 2026.`** and `slight rain showers over the day`.
The device's own date was Friday 4 September. `LiveFacts.localDate` is *the local date **at the
place*** — Open-Meteo returns it in the anchor's own timezone — and Ko Lipe is UTC+7, so at 18:29 UTC
it was already Saturday there.

**Correct, localised, and faithful to the feed.** And it is a real derivable signal: the thread shows
Pip's day as Saturday 5th while the player's own phone says Friday 4th, which says *Pip is far east of
me* without handing anything over. **Derive, don't hand**, working as designed — and the only clue
channel this session that did.

### 4b. "YOU GOT IT!" ON A GAME THE ENGINE KNOWS WAS LOST

The reveal told a player who ran out of guesses that they had won, then gave them the answer.

`winReached` does **not** mean *won the game*. Its own docstring: *"the player reached the town rung by
guessing, having cleared every rung above it."* It is a **position on the ladder**. The game is won by
`correctGuess`, a bullseye.

In this game: guess 1 landed Thailand → advanced to TOWN → `winReached = true`. Three town guesses
missed (FROZEN 724 km, LUKEWARM 230 km, WARM 100 km), `matched: false` on all four, outcome
`OUT_OF_GUESSES`. The headline is `correctGuess || winReached` ⇒ **"You got it!"**

S63's justification was *"a country win counts, even when they revealed via **Show me** without nailing
the town"* — and that reason assumes the player **chose** to be shown. It does not hold for running out
of guesses, and the condition in the code does not carry the condition the reason assumed.

⇒ **A JUSTIFICATION'S SCOPE IS PART OF THE RULE** (S109), re-earned on a surface nothing measures.
**This is an ANDROID defect too**, inherited verbatim when the copy moved to `commonMain` — live since
S63 and survived every batch since, because **a batch never reads the reveal headline.**

### 4c. THE MODEL REFEREED, AND CONTRADICTED THE GEOMETRY

The fourth guess: band **WARM**, **100 km**, `matched: false`. Its verdict text:

> ☀️  Ah, so you've got it right on the money! I'm glad you've got it so close. It's a nice, warm
> spot, and I'm glad you've guessed it correctly.  ·  ~63 mi away

The emoji and the distance are geometry and are right. **The prose asserts a verdict the geometry
denies** — a direct breach of [[e2b-voice-not-referee]], *a good VOICE, an unreliable REFEREE; geometry
decides, the model narrates*. The player is told twice in one game that they were right when they were
not, by two independent mechanisms.

### 4d. THE TOWN CLUES NAMED NOTHING, THREE TIMES, IN ONE SENTENCE SHAPE

*"clue 1st one what was that given to prompt that, same with 2nd."* Verbatim from the record:

| # | fed (lead of the slice) | clue | `named` |
|---|---|---|---|
| 1 | **Ko Adang** — *"the second biggest island within Tarutao National Marine Park, in Thailand… 6 km long and 5 km wide"* | "I saw a group of people diving into the water." | **0** |
| 2 | **Castaway Divers** — *"night diving, PADI, SDI and freediving courses… small intimate groups"* | "I saw a group of people on a speedboat, diving." | **0** |
| 3 | **Davy Jones Locker**, **Satun Dive** — *"all PADI courses from beginner to divemaster… best dive sites around Ko Lipe"* | "I saw a group of people sitting on a bench, talking and laughing." | **0** |

Three things at once, and each is separately reportable:

- **`named: 0` on all three.** Handed a named island inside a named national park, and three named
  dive operators, the model named none of them. This is **opener thinness at the clue rung and worse
  than the opener's own median** — carried item 2 of the kickoff's backlog, and here it is at zero.
- **One sentence shape three times** — *"I saw a group of people…"*. The newness rules (S57/S97/S98)
  key on **output** and these are lexically distinct enough to pass, so **the rail is blind to a
  repeated FRAME**. That is a new failure mode for the dedup rule, not a known one.
- **A monotonous MENU makes a monotonous clue set.** Every fed item at this rung is a dive shop,
  because Ko Lipe's Wikivoyage listings are dive shops. The third clue escapes into "sitting on a
  bench" — an invention — rather than repeat the topic a fourth time.

And the **COUNTRY** clue, pre-generated and never served because the game ended first:

> "I arrived at the airport, the air thick with anticipation and the scent of exotic spices. The taxi
> ride to my hotel was a blur of neon lights and honking horns…"

Fed slice: Thailand's **Climate** section, about peak-season flight prices and Malay dialects in the
south. The output shares nothing with it. **Not recitation this time — pure confabulation**, in
travel-brochure register, in first person. S114 called the upper rung *encyclopedia*; this is the same
rung failing in the opposite direction, which strengthens rather than weakens that finding: **the
upper-rung feed does not constrain the output at all**, and whether the model recites it or ignores it
is a coin flip.

---

## 5. WHAT WAS NOT DONE, AND WHY

- **No prompt was tuned**, per the kickoff. The clue findings in §4d are recorded, not acted on.
- **No leak rail**, per the kickoff. It leaked as expected — *"Today was a rainy Saturday in Port
  Fairy"*, *"a rainy Saturday in Canberra"*, *"the streets of Bilbao"*, and one strip residue reading
  as a place name (*"Museo del Origami in **del Sacramento**"* — Colonia del Sacramento with
  `Colonia` excised).
- **The Bonsai arm is untouched**; `deterministicSeed` and `loopAwarePick` remain OFF.
- **One runaway seen** (Bilbao, repeating its three stops verbatim) — the known ~8% under sampling.
- **The four §4 findings are deferred to S116 by the user** — *"some work to do… good place to write
  up the session and do these fixes next time."*
- **No cost figure.** Everything here is simulator on an M3.
- **Landscape and `RevealDialog`** — still not built, and now with a reason rather than a shrug: the
  reveal is a band above the thread on iOS and a modal would sit on top of the two pins, which are the
  payoff.

---

## 6. THE SESSION'S OWN LESSON

Six iOS builds went green and 604 tests passed while the app contained: a reveal that crashed every
time, a zoom control that could not be pressed, an opener that opened halfway down itself, an image
request violating a mandatory policy, and a reveal screen congratulating a player who lost.

**Every one was found by a person using it, and none was reachable from any check we own.** S106 said
this and S115 is the larger replication: *the playtest that paid for itself in one game* is now the
playtest that paid for itself in five defects before the first game finished — and then the finished
game's **record** paid again, with three more that the screen alone would not have shown.
