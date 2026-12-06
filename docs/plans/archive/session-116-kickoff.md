# S116 kickoff — THE FOUR THE PLAYTEST FOUND, THEN PLAY IT AGAIN. Paste this to start.

> **S115** played the first human game on iOS and found eight defects, none reachable from a passing
> build. Read: [`session-115`](../../dev-logs/sessions/session-115-the-first-human-game-on-ios.md).

**The session's job: fix what the first playtest found, then play it again.** The user deferred these
explicitly — *"some work to do… good place to write up the session and do these fixes next time."*

**The front end is now good enough that the findings moved to the GAME.** S115's first five defects
were all presentation and all fixed; the last three came from the *record* of one finished game and
are about what the game says and what the model writes. That is the whole difference in where to look.

---

## STEP ZERO

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest \
          :shared:testAndroidHostTest :shared:iosSimulatorArm64Test
```

**Expect 604 tests, 0 failures — 21 `androidApp`, 583 shared, 572 of them on Native.**
*(S115 corrected a long-standing arithmetic slip: the old "593" was 21 + 573 = **594**.)*

Then build and play one game to the reveal:

```sh
cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp \
  -destination 'platform=iOS Simulator,id=E3DE9F18-C106-40DB-89F9-BC19F7482F11' build
xcrun simctl launch E3DE9F18-C106-40DB-89F9-BC19F7482F11 uk.co.zlurgg.Wend -play
```

**The reveal has still never been SEEN.** S115 fixed the crash that killed every one of them and
verified it statically and by build, but the session ended before a human reached one. **That is step
zero's real job**: the reveal band, the two pins framed together, and the "Play again" path.

---

## 1. THE TWO THAT TELL THE PLAYER THEY WON WHEN THEY LOST

These are one defect from the player's side and two in the code, and **both are ANDROID defects too**.

### 1a. `winReached` is a ladder position, not a win

`GameState.winReached` means *"reached the town rung by guessing"*. `revealCopy` reads
`correctGuess || winReached` and prints **"You got it!"** — so a player who took the country and then
ran out of guesses at the town is congratulated and then shown the answer.

S63's justification is *"a country win counts, even when they revealed via **Show me** without nailing
the town"*, and **that reason assumes the player CHOSE to stop.** It does not extend to
`OUT_OF_GUESSES`. *A justification's scope is part of the rule* (S109).

- The evidence is `game-20260904-173228-ko-lipe.json` — `outcome: OUT_OF_GUESSES`, `matched: false` on
  all four guesses, `win_reached: true` on all four.
- **Decide what the reveal should say for each of the three endings** — bullseye, gave-up-after-a-rung,
  ran-out — rather than patching the boolean. There are three outcomes and currently two headlines.
- It is shared, so **fixing it fixes both front-ends**, and `RevealCopyTest` already has the headline
  cases to extend.

### 1b. The model refereed, and contradicted the geometry beside it

A **WARM**, **100 km**, `matched: false` guess drew:

> ☀️ Ah, so you've got it right on the money! I'm glad you've got it so close… · ~63 mi away

The emoji and the distance are geometry and correct. The prose asserts what they deny — a straight
breach of [[e2b-voice-not-referee]] (*a good VOICE, an unreliable REFEREE*).

- **Check the verdict prompt before touching it**: does it hand the model the band, and is the model
  being asked to *narrate* it or to *judge*? S76's rule stands — a surface with no facts cannot be
  fixed by prompt.
- **The cheap rail is not a prompt rail.** The band is known host-side; a verdict whose text claims
  correctness at a non-BULLSEYE band can be rejected or replaced with the band's own line, which
  already exists (`DistanceBand.verdict`).
- Get a **base rate** first — how often does this happen? One instance is one instance
  ([[feedback-no-change-on-one-finding]]), and `runLadderBatch` produces verdicts by the dozen.

## 2. THE CLUE CHANNEL, WHICH IS THE REAL PRIZE

S115's one game is not a measurement, but it is a very sharp illustration of the two things the
backlog already names.

**`named: 0` on all three town clues.** Fed **Ko Adang** (*"the second biggest island within Tarutao
National Marine Park"*) and three named dive operators, the clues named nothing:

| fed | clue | `named` |
|---|---|---|
| Ko Adang, Tarutao National Marine Park | "I saw a group of people diving into the water." | 0 |
| Castaway Divers | "I saw a group of people on a speedboat, diving." | 0 |
| Davy Jones Locker, Satun Dive | "I saw a group of people sitting on a bench, talking and laughing." | 0 |

**And one sentence FRAME three times.** They are lexically distinct enough to pass the S57/S98
output dedup ⇒ **the newness rail is blind to a repeated frame.** That is a new failure mode for that
rail, not a known one, and it is worth a counter before it is worth a fix.

**Do NOT reach for a "name more things" instruction** — that is the enumeration failure's own recipe
(carried item 2). And **do not tune on n=1**: `tools/run_ios_arm.sh ladder <arm> 10 <outdir>` is the
instrument, `tools/read_ladder.py` reads it, and S114's baseline is the comparison.

## 3. THE UPPER RUNG, STILL THE BIGGEST MEASURED CONTENT PROBLEM

S115 added the other half of S114's finding. S114: COUNTRY clues are **encyclopedia**, 60% recitation.
S115's COUNTRY clue was fed Thailand's **Climate** section and produced *"I arrived at the airport, the
air thick with anticipation and the scent of exotic spices"* — **pure confabulation, sharing nothing
with the slice.**

⇒ **The upper-rung feed does not constrain the output at all**, and recite-vs-ignore is a coin flip.
It is a **feed** job (slices, not prompts) and it still wants its own session.

## 4. WHAT NOT TO DO

- **Do not touch the Bonsai arm**; `deterministicSeed` and `loopAwarePick` stay OFF.
- **Do not add a leak rail.** It still leaks (*"a rainy Saturday in Port Fairy"*, *"the streets of
  Bilbao"*) and four measurements say the prompt does not control it.
- **Do not claim a cost number.** Everything is simulator on an M3.
- **Do not port the map, chat or guess surface to a NEW platform.** Two front-ends is the design.

## 5. CARRIED — unchanged from S115 except where it says otherwise

1. **The upper-rung FEED** — §3, and now with two failure directions rather than one.
2. **Opener thinness** — `named` median **2 of ~18 fed**, never had an arm; §2 is the same problem one
   rung down and worse.
3. **`seeded-notloop` has NEVER FIRED** — its condition holds on ~21% of games ⇒ **n≈30**, and
   **report the denominator first**.
4. **The three S112 prompt arms have still never run** — `ban-plain`, `no-short-note`, `no-scoping`.
5. **No iPhone cost figure**; the Android platform arm is blocked on hardware (S110).
6. **The main line is RESERVED** — the run store + backfill ([`session-roadmap`](../session-roadmap.md)).
7. **Landscape and `RevealDialog` on iOS** — still not built, and now with a reason: the reveal is a
   band above the thread and a modal would sit on the two pins, which are the payoff.
