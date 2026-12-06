# S123 kickoff — PLAYTEST THE MASK: does covering the answer read as the game?

> **S122 built two rails and adopted neither.** The leak-severity gate was measured over two draws and
> **rejected** (the retry is just another sample). The **mask** — cover the answer instead of deleting
> it — fixed a real defect on every structural row and **has never been played**. Read:
> [`session-122`](../../dev-logs/sessions/session-122-cover-dont-delete.md) ·
> [`mask read`](../../test-results/session-122/ladder-mask-fold/README.md).

**This session is PLAYTESTS.** Not a batch, not a new rail. The mask changes what a person sees on
screen, and **every number so far is structural** — hole counts, leak counts, unit tests. Nobody has
read a thread.

---

## STEP ZERO

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest --rerun \
          :shared:testAndroidHostTest --rerun :shared:iosSimulatorArm64Test --rerun
```

**Expect 721 tests, 0 failures — 21 `androidApp` + 700 shared, 692 of them on Native.**
*(721 = 21 + 700. **Add them up.**)* **Check they RAN** — verify the XML mtimes; an all-`UP-TO-DATE`
pass reports the previous session's results.

Then **rebuild and install** — the arm is new since any installed binary:

```sh
cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp \
  -destination 'platform=iOS Simulator,id=E3DE9F18-C106-40DB-89F9-BC19F7482F11' build
xcrun simctl install E3DE9F18-C106-40DB-89F9-BC19F7482F11 <path>/Wend.app
```

## 1 · LAUNCH IT ON THE RIGHT ARM — and this is a real trap

```sh
xcrun simctl launch E3DE9F18-C106-40DB-89F9-BC19F7482F11 uk.co.zlurgg.Wend -arm mask
```

**Tapping the app icon in the Simulator does NOT carry `-arm mask`.** It launches
`armRailsNamed(null)` = the plain default. S122 lost a playtest game to exactly this: the Gillette
runaway was read as a mask problem and the record said `mask_answer_terms: false`.

⇒ **BEFORE reading any played game, check `arm_rails.mask_answer_terms` in its record.** A game on the
wrong arm is evidence about something else.

## 2 · WHAT THE PLAYTEST IS FOR — four questions, none of them a counter

1. **Does `███` read as a hidden word or as a bug?** The whole premise is that covering is *legible*
   where deleting was not. If a player reads it as breakage, the design fails on its own terms and no
   hole count saves it.
2. **Does the reveal land?** Country un-covers when you get inside that band, **across the whole
   thread at once**, and everything at game end. Watch a message you have already read change.
3. **Is a covered clue still playable?** A block sits in the middle of a sentence the model wrote from
   clean source. Is the sentence still a clue, or did the block take the load-bearing word?
4. **Is the prose better?** S122 says yes on structure — complete sentences, real facts — and says the
   **empty clue is untouched** (~9 of 37: *"I saw a monkey."*). Confirm both by reading, not counting.

## 2b · A SECOND SHAPE OF THE SAME PROBLEM — the arrow is RIGHT and reads WRONG

From an S122 playtest: guessed Thailand (geocoded **Magway, Myanmar**, 20.695 N 94.196 E) against
**New Orleans** (29.964 N −90.037 E). The player is basically due WEST of the answer and **the arrow
pointed north**.

It is correct. `bearingDegrees` is the great-circle **initial** bearing, and two things compound:

| | bearing |
|---|---|
| great-circle initial — what the arrow shows | **4.7° (N)** |
| rhumb line — what a flat map suggests | **86.7° (E)** |

The shortest path from Myanmar to Louisiana runs **over the Arctic**, so you set off north. And the
longitude difference is **184°** — just past the antipode — so the east and west components nearly
cancel and the north–south term dominates, which is why it is almost exactly N rather than NE.

**Register it as a READING defect, not a maths one.** Near-antipodal guesses are exactly where the
compass stops matching the player's mental map, and at the COUNTRY rung the arrow is the *only*
spatial feedback there is. It is the same shape as the mask finding — **a correct behaviour that reads
as breakage** — which is precisely what a playtest session is for and what a counter can never see.

## 2c · CAN THE MAP LOOP VERTICALLY? — no, and the reason names the real fix

Asked at the S122 close: the map wraps horizontally, can it wrap north–south too?

**It cannot, and it is topology rather than a missing setting.** Both front-ends render MapLibre on
`openfreemap/liberty`, a **Mercator** projection — the globe unrolled onto a rectangle:

- **longitude is periodic** — +180° *is* −180°, the same meridian, so the left edge genuinely joins
  the right and the horizontal wrap is seamless;
- **latitude is bounded and the poles are singular** — infinite y in Mercator, which is why web maps
  clamp near ±85°.

The clamp is not the obstacle. **There is nothing to join the top edge to:** going north past the pole
brings you back down the *far side* of the globe, at longitude 180° from where you started, now
heading south. A vertical "wrap" would have to jump you half the world sideways and reverse your
direction — a seam, not a loop. Wrapping a rectangle both ways makes a torus, and the Earth is not one.

### The globe would deliver it, and our stack cannot render one — VERIFIED, not assumed

| | pinned | globe? |
|---|---|---|
| Android — `org.maplibre.compose:maplibre-compose` | **0.15.0** | **no** |
| iOS — `maplibre-gl-native-distribution` | **6.29.0** | **no** |

**MapLibre *Native* supports Web Mercator and nothing else.** Globe View is a **roadmap item on
MapLibre Native, seeking funding, with no timeline** — and the project's own architecture notes say the
renderer has no separation for multiple projections, so it is a large undertaking rather than a flag.
Globe shipped in **MapLibre GL JS v5**, which is the *web* renderer and a different codebase.

⇒ **there is no version to bump.** The alternatives all cost the architecture: GL JS means a WebView
for the guess surface, and MapKit's globe is iOS-only and would break the one-basemap parity S114
deliberately built (both arms on the same style URL, so the map is not a variable between them).

### What the request is actually about, and the cheap thing that addresses it

The wrap question and §2b's arrow both come from **one cause: we draw spherical geometry on a
cylinder.** The player is not asking to visit the pole; they are asking why the direction makes no
sense. So the candidate is **not** a globe:

**Draw the great-circle PATH, not just a bearing arrow.** Sample the route with
[`destinationPoint`](../../../shared/src/commonMain/kotlin/uk/co/zlurgg/game/GuessScoring.kt) — S94 built
it, it is the exact inverse of `bearingDegrees` — and render the samples as a MapLibre line layer. On
Mercator that draws the familiar arc bending toward the pole, which **explains itself**: the player
sees *why* north is the answer. It needs no new geometry, no new dependency and no projection change.

**Watch two things if it is built.** The arrow assumes north-up 2D and gestures are
`RotationLocked` for exactly that reason (S63) — a path does not care, but anything that unlocks
rotation breaks the arrow. And a great circle crossing the antimeridian must be **split into two line
segments**, or the renderer draws a straight streak back across the whole map.

**NOT A DECISION.** One playtest observation. **Build it, leave it OFF, pre-register the read** —
and the read is a human one: *does the player understand the direction?* No counter can answer it.

## 3 · THE TWO KNOWN HOLES — look for them, do not fix them mid-playtest

- **A handed venue name that embeds the town is NOT covered** — *"A sign on the sidewalk read
  "Bayreuth Shop"."* Policy today (S81, [[feedback-answer-leak-definition]]). **S122 registered that
  the mask reopens this**: excision made `Bayreuth Shop` → `Shop`, which is mush, but a mask makes
  `███ Shop`, which is not. **Decide it from play**, not from the corpus.
- **A miss PRINTS the answer.** The strip was fail-safe; the mask is fail-open. The diacritic hole is
  closed (S122) but the rail has others. **If a town name appears in the clear, record the exact word
  and where** — that is the highest-value observation this session can produce.

## 4 · WHAT THE RECORD CANNOT TELL YOU

**Nothing stores the masked render.** `clue_reveals[].text` is RAW — it shows `Canberra` where the
screen showed `███`. So **a pulled record cannot confirm what was displayed**, and a leak in the raw
text is not a leak on screen.

If the playtest wants that settled, the fix is to **record the masked copy beside the raw** — the same
shape as S121's `displayWordCap`, where the record keeps the raw generation and only the display copy
is bounded. Small change; needs a rebuild, so decide before playing rather than halfway through.

## 5 · IF THERE IS ROOM

- **The empty clue** — ~1 in 3 reveals serves nothing, unmoved by the clean feed, **the biggest clue
  defect in the corpus** and supply-side rather than decoder.
- **The repetition attractor** — S122 played a 1,353-word Gillette opener, *"I looked at the
  paintings."* **×261**, 24 s against a ~4 s median. Apple exposes **no repetition penalty**, so there
  is no lever; the `EATEN` cell is a repeat offender.
- **Recording the masked render** (§4).

## 6 · CARRIED, NOT THIS SESSION

**The leak-severity gate stays OFF** — measured, rejected, recorded; do not re-open it without the
best-of-N question, which sampling has re-opened on its own (S89/S94 settled it when a retry was
byte-identical and a ranker had nothing to rank) · **no Apple number has ever run on a phone**.

## A METHOD NOTE THAT WILL BITE

**A PLACE-MATCHED REPLAY CANNOT TEST AN ARM THAT CHANGES THE FETCH.** `run_ios_arm.sh pass` replays a
frozen `itinerary-context.json`, and `stripKnownNames` lives in the fetch — so the S122 paired pass
came back `identical to baseline 30/30` and the arm was **inert**. For anything that moves the FEED,
use `ladder` or `fresh` and say out loud that it is unpaired.

## THE DEFAULT, FOR THE RECORD

`armRailsNamed(null)` is **sampling + `ROTATE` + `V11_NO_SHORT_NOTE`** since S121, with
**`maskAnswerTerms` and `leakSeverityGate` both OFF**. `baseline` and `v11` remain reachable by name,
and **every Apple number before S121 was measured on `baseline`** — say which arm when quoting one.

---

**Carried to S124 — the map, "Ask Pip", and the upper-rung weld — moved to
[`session-124-kickoff`](session-124-kickoff.md).**
