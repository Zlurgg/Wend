# S115 kickoff — FINISH THE GAME, THEN PLAY IT. Paste this to start.

> **S114** took the first clue baseline and put the game on iOS. Read:
> [`session-114`](../../dev-logs/sessions/session-114-the-clue-baseline-and-the-game-on-ios.md) ·
> [`results`](../../test-results/session-114/README.md).

**The session's job: make the iOS game good enough to playtest, then playtest it.** That is roadmap
step 1's **Phase 4 — the only phase of Test 2 still open**, paused since S109.

**Why it outranks more measurement.** S106 is the precedent and it is emphatic: *"the playtest that
paid for itself in one game"* — **two human games** exposed three defects that **five sessions of
clue-only batches had reported clean**, because nobody had played since S100. Nobody has played on
iOS at all. S114 already reproduced that in miniature: two UI defects were found by looking at a
screenshot and were invisible to a passing build and 593 tests.

---

## STEP ZERO

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest \
          :shared:testAndroidHostTest :shared:iosSimulatorArm64Test
```

**Expect 593 tests, 0 failures — 21 `androidApp`, 573 shared, 562 of them on Native.**

Then play one game: `xcrun simctl launch <sim> uk.co.zlurgg.Wend -play`. **Before changing anything.**

## 1. THE MAP — the one decision already made and not yet done

**MapLibre Native iOS on `https://tiles.openfreemap.org/styles/liberty`** — Android's own style URL,
so the two arms look alike and a map observation carries between them (user, S114).

It needs an **SPM package added to `iosApp.xcodeproj`**, which means hand-editing `project.pbxproj`.
**That file is what the S112–S114 measurement harness runs on**, so:

- do it as **its own commit**, with the build verified before and after;
- `GuessMapView` is deliberately **one input and one callback** — the swap touches no caller;
- if it goes wrong, `git checkout iosApp/iosApp.xcodeproj` is the whole recovery.

The project uses `PBXFileSystemSynchronizedRootGroup`, so **new Swift files need no pbxproj edit** —
only the package reference does.

## 2. THE SURFACES S114 DID NOT PORT

Enumerated at the time rather than discovered now ([[feedback-port-every-surface]]):

| Android | what it is | verdict |
|---|---|---|
| **`RevealSummary`** | where Pip was and how close you got | **needed** — the reveal currently just says "Play again" |
| **`errorCopyFor`** | typed copy per `ErrorKind` | **needed** — iOS shows the raw `errorDetail` |
| `ResizableSplit` | draggable map/thread split, 55/45, clamped 30–80% | **decide** — a fixed 260 pt map may be right on iOS; the playtest says |
| landscape layout | map left / thread right | **decide** — same |
| `RevealDialog` | the reveal as a dialog | **probably not** — the reveal is a whole surface on iOS |
| `DevDialog` | dev tools | **done differently** — the bench sheet is the iOS equivalent |

**Do not port what the playtest does not ask for.** Native front-ends exist so each platform can be
itself (user, S114); a 1:1 port would spend the freedom that was the reason for choosing them.

## 3. THEN PLAY IT, AND WRITE DOWN WHAT HAPPENS

**The user drives** ([[feedback-harness-driving]]) — I prep the build and read the records. `-play`
sends Pip out on launch; a plain launch shows the start screen.

Play **at least two full games to the reveal.** Write the read up as a session doc, not as scrollback.
The rows S106 found this way were: *the map never comes back*, *a fed item whose NAME is the answer*,
*a caption weld reaching the player*.

**Known before you start, so it is not "discovered":**

- **The opener leaks.** S114's ladder batch ran **5/10**, and the first iOS game screenshotted said
  *"Basilica de Santa Maria in **Castelló d'Empúries**"*. Four measurements say the prompt does not
  control it — **do not add a leak rail** — but a playtest is the first read of *what it feels like*.
- **The upper-rung clue is encyclopedia** — 60% recitation at COUNTRY, first person in 6 of 10.
- **~8% of openers run away** and ~25% under greedy; the game arm runs `seeded` (sampled).

## 4. WHAT NOT TO DO

- **Do not tune a prompt this session.** The playtest's job is to find what is broken, and S106's
  lesson is that a session which starts by building spends itself before it looks.
- **Do not add a leak rail.**
- **Do not touch the Bonsai arm**, and note `deterministicSeed` and `loopAwarePick` are OFF by default
  precisely to keep it still.
- **Do not port the map, chat or guess surface to a NEW platform.** Two front-ends is the design.
- **Do not claim a cost number.** Everything so far is simulator on an M3.

## 5. CARRIED — the measurement backlog, deliberately NOT this session

1. **The upper-rung FEED** — the biggest measured content problem and model-independent: recitation
   60% at COUNTRY, encyclopedia voice, S107's wrong-unit noun. It is a **feed** job (slices, not
   prompts) and wants its own session.
2. **Opener thinness** — `named` median **2 of ~18 fed**, never had an arm. **Do not reach for a
   "name more things" instruction**; that is the enumeration failure's own recipe.
3. **`seeded-notloop` has NEVER FIRED** — run 6 drew twelve games with no loop-vs-non-loop choice. Its
   condition holds on **~21%** of games, so **n≈30**, and **report the denominator first**.
4. **The three S112 prompt arms have still never run** — `ban-plain`, `no-short-note`, `no-scoping`.
5. **No iPhone cost figure**; the Android platform arm is blocked on hardware (S110).
6. **The main line is RESERVED** — the run store + backfill ([`session-roadmap`](../session-roadmap.md)).
