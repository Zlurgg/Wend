# S150 — the confirm: joined-past holds the close at n=30, and the leak row is the gate's draw (2026-11-13)

> Kickoff: [`session-150-kickoff`](../../plans/archive/session-150-kickoff.md). Results (gitignored, local):
> `docs/test-results/session-150/confirm/`.
> **`seeded-default-joined-past` against `seeded-default-joined`, fresh draw, n=30 paired.** End frame **17/30 → 9/30**
> with no new constant; structure, `named`, runaways, `ends_clean`, `next_day` held. **Picked leaks 4 → 7, which
> misses its pre-registered row on the raw count**; first attempts leak **11 → 7** the other way, and the paired
> difference is 4 discordant against 1 (exact p = 0.375).

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session"* | The kickoff, in order: build, binary check, sim check, the run, the rows, the read. |
| 2 | *"how's it going?"* | Progress: 20/30 on arm 1 at 16:11, ~2½ min/game (S149 ran ~1½). |

## Before the run

- **Build:** `xcodebuild -scheme iosApp -destination id=7B4CC044-… -derivedDataPath <scratchpad>/dd` at `828c4e3`,
  installed, and the installed `Wend.debug.dylib` `cmp`-identical to the build. **The build command was in no doc** —
  S149 built into its own scratchpad, so the only trace was a stale DerivedData path; it is written here now.
- **Binary (UTF-16LE):** `seeded-default-joined-past` 1, `Write it in the past.` 1, a nonsense name 0.
- **Leftover sim records:** 12/12 byte-identical to S149 `close/arm-seeded-default-joined-past`, anchors identical,
  before `capture` cleared them.

**THE HOST MOVED TO macOS 27.2.1 (26B131) AT 09:24 TODAY** (`system_profiler SPInstallHistoryDataType`), found when
`fm-writer --info` printed it. Every record up to S143b says `27.2 (Build 26B123)`. **S148 (from 12:44), S149 and S150 all
ran after it**, so the three story sessions share one host model and compare with each other. S149's *"macOS 27.2
host model"* is wrong by a point release. Anything from S147 back (including the S145/S146 batches) is the other side
of the line, and a comparison across it has to say so (S132).

## The run

`run_ios_arm.sh pass 30 … seeded-default-joined seeded-default-joined-past`, seeded, **macOS 27.2.1** host model via the iOS
27.1 sim, 15:18 → ~18:00. **Wiring:** system **30/30** identical, task **0/30** (the arm), feed / feed−menu / menu
**30/30**. **Guardrail: 0 losses on either arm** — every denominator below is 30.

| row (pre-registered) | joined | joined-past | holds? |
|---|---|---|---|
| **end frame, last two sentences** (`story_rows.py`) | **17/30** | **9/30** | **yes** — halved; S149 cycle 4 was 7/12 → 3/12 |
| a frame that MOVES (new constant last line) | — | none in the read | **yes** — the 9 are the leftover *"day folded / ended with the…"*, joined's own shapes |
| heading + inline | 0 + 1, one anchor (Addis) | 0 + 3, one anchor (Addis) | yes — clumped on the anchor joined also inlines |
| name-led | 2/47 over 2 (+ at-led 1) | 3/38 over 1 (+ at-led 1) | yes — the same Addis stack |
| `named` median | 3 | 3 | yes |
| **leaks (picked)** | **4/30** | **7/30** | **NO on the raw count** — below |
| runaways · `ends_clean` · worst repeat | 0 · 30/30 · 1 | 0 · 30/30 · 1 | yes |
| `next_day` (picked / any attempt) | 0 / 0 | 0 / 0 | yes |
| home close · *"did not eat"* · *"listed"* · °C | 4 · 4 · 0 · 1 | 3 · 3 · 1 (Davenport) · 2 | reported, not gates |
| words median (max) | 122 (184) | 121 (199) | reported |
| paragraphs per opener | 1.6 | 1.3 | reported |

Joined's end frame was **26/30 at S149 and 17/30 here** on a fresh draw — the same arm, so the row's between-draw
spread is ~30 pp and only the paired difference is readable.

### The leak row, split by attempt

| | joined | joined-past |
|---|---|---|
| attempts | 41 | 38 |
| attempts that leaked | 15 | 13 |
| **first attempts that leaked** | **11/30** | **7/30** |
| picked openers that leaked | 4/30 | 7/30 |

- **Shared (3):** Walt Disney World → *Florida*, Spokane, Ko Lipe — both attempts leak on both arms.
- **joined-past only (4):** Del Valle Regional Park (town, both attempts), **Bronzeville** (town — the clean retry
  named **1**, under the viability bar, so the gate kept attempt 0: the gate, not the arm), Wengen → *Swiss* (the fed
  shop **Swiss Made** and a *"Swiss Army knife"*, both attempts), Newport → *American* (the fed **National Museum of
  American Illustration**, both attempts).
- **joined only (1):** Gjakova (town, both attempts).

**Read:** the prompt's own leak rate (first attempt) is **lower** on joined-past; the picked count is higher because
the retry rescued 7 of 11 on joined and 0 of 7 here (one clean retry, Bronzeville, lost to the viability bar). *A leak retry is just another sample* (S122). Paired, 4
discordant against 1 is **p = 0.375**. By severity the extra is **+1 town, +2 demonym**, and two of the four are fed
names that carry the term. Every one is masked on screen.

## The read — all 30 joined-past openers masked, joined's closes beside them

**Do I learn what the place is LIKE, and is any line a free answer?**

- **Yes, on most, and as well as joined.** Gjakova's Hadum Mosque → Tabak Bridge → Terzi Bridge → qebaba at Hani i
  Haraçisë; Khujand's plov by the Syr Darya under the fortress; Copenhagen's 400 steps up Vor Frelsers Kirke then the
  kayak past the old ships; Milford Sound's falls given in metres from the boat; Monterrey's Chipinque climb to the
  Obispado. Paragraphs do not open on names.
- **The close.** Endings are a detail or an action — San Sebastián *"the day narrowed to that one taste"*, Plasencia
  on the River Jerte, Copenhagen *"stepped back into the quiet"*. The remaining frames are *"folded shut / into
  the dark"* (5) and *"ended with the sound of…"* (3), the same family joined uses, at half its rate. Nothing new
  recurs.
- **Broken: 0.** **Addis Ababa is the nearest** — three `Name —` paragraphs, a thin stack (joined opens the same
  anchor with `Bantyiketu —` and then walks). One anchor, like S149's Bundarra.
- **Flawed:** Kununurra *"ate at the Leisure Centre's outdoor 6-lane 25 m swimming pool"* (recited spec as a meal);
  Davenport *"the places listed to eat"* (conceit break) and the Dillon Memorial passed then stopped at; Singapore/
  Riverside *"eat from the shelves"* and a negation run; Pilsen *"to let the kids run"* (an invented companion) and a
  home close; Wengen 59 words on Interlaken pins. **Wrong-place pins are on both arms** (Universal City's tar pits,
  Manhattan's Prospect Park, Hyde Park's Northerly Island, Csepel's Margaret Island), so they are the feed.
- **Free answers:** none beyond the leak-gated ones above; Del Valle's *"Lake Del Valle Marina"* survives the mask (a
  fed name that only partly matches the term) and joined serves the same name unflagged.

**Not blind:** I knew the arms. The structure and frame rows are mechanical; the read's job here was to look for a
moved frame and a free answer, and it found neither.

## Decision

**joined-past — the user's call (row 3 below).** On the delegated goal — *a clear picture of the place without giving it away* — joined-past
is the better close at equal picture. The one row it misses is the picked leak count, and the evidence says that is the
retry's draw, not the prompt: first attempts leak less, p = 0.375, two of the extra three are demonyms in fed names. That
is an argument for overriding a pre-registered row, so it is the user's call rather than mine.

## The user's decisions

| # | the user's words | what was done |
|---|---|---|
| 3 | *"joined-past"* (asked: which arm for the batch, given the leak row) | **joined-past is the batch arm**; the leak miss is read as the retry's draw. `wend-gen --arm seeded-default-joined-past --n 15`. |
| 4 | *"okay lets do that next session - we start with loading up the game and doing the checks then we can make the decions you want while we have context"* | The 15 exports kept in `docs/test-results/session-150/g3/` (gitignored); the S151 kickoff is the G3 read. |

## The batch — `wend-gen --arm seeded-default-joined-past --n 15`

`fm-writer` built here (`swiftc -O -parse-as-library`), `--info` → **AVAILABLE — macOS Version 27.2.1 (Build 26B131)**.
`./gradlew :generator:installDist`, then `wend-gen --writer apple --fm-writer <scratchpad>/fm-writer --arm
seeded-default-joined-past --n 15 --out docs/test-results/session-150/batch`, at `828c4e3` with a clean tree (the
session file was the only untracked path). 18:05 → 18:18, **exit 0, 15 of 15 anchors**, every record
`V11_NO_SHORT_NOTE_JOINED_PAST`.

**Staged for the G3 read:** `jsBrowserDistribution`, `check_web_bundle.py` **PASS** (49/49 controls), then all 15 exported
in record order as `001`–`015` to a scratchpad copy of the dist, **none held**. Served on `127.0.0.1:8743`, `?day=N`.

| rows (`story_rows.py`) | batch, n=15 |
|---|---|
| heading + inline · name-led | 0 + 3 · 3/28, **all Daintree** |
| end frame · home · *did not eat* · *listed* · °C | 3 · 0 · 0 · 0 · 0 |
| picked leaks | 2 (Lalsk, Seville → *Sevilla*), both masked |

**My read (a proposal: G3's verdicts are the user's).** Against §2.2's *broken* list (wrong landmark, loop, a leak
that resolves without knowledge, a refusal as voice): **0 broken.**
- **Flawed:** **Daintree** opens on the three-`Name —` stack, the S146 defect (it's on game 001); Bangkok's *"I crossed
  because… I stayed because… I left because"* template and *"The rain stayed."*; Hilo, 203 w, goes back to the Wailuku
  River at the end; Poros starts in Methana, and its TOWN clue *"a municipal unit with an area of 50 on the
  Peloponnese"* is garbled recitation; Daintree's *"a headland with a population of 123"* is the same kind of thing.
- **Good:** Yuzhno-Sakhalinsk, Lalsk, Alishan, Taos, Seville, Tallinn, Rotterdam; Boston walks Old North Church →
  Breed's Hill (the answer is the city, S142) and Easter Island hands *Moai* (fame, accepted).
- **The register** (kickoff §5) across 15 openers: *"the weight of"* 6, *silence* 7, *cold pressing/bit* 6, *drizzle*
  5, *"I passed"* 4, *hush* 4, *coat* 3, *steam rising* 3. Openings: `I walked/stepped/stood/bought/drank` on 14 of
  15. S149 found this arm-independent; whether it grates across the 10 is the user's read.

## Next session (user: *"we start with loading up the game and doing the checks then we can make the decisions"*)

1. **Load the game:** `./gradlew :web:jsBrowserDistribution`, copy `web/build/dist/js/productionExecutable/*` and
   `docs/test-results/session-150/g3/games/` into one scratchpad dir, `python3 -m http.server 8743 --bind 127.0.0.1 -d
   <dir>`, then `http://127.0.0.1:8743/?day=1` … `?day=15`. The exports are kept (gitignored), so it is the SAME 15 games;
   re-export only if the dist changed the game format.
2. **The checks:** the user plays/reads each day against §2.2's broken list; my proposals above go beside them.
3. **The decisions:** per-game verdict → `review.json` (anchor, verdict, reason) in `Wend`; whether Daintree's stack
   fails it (if so, 011 joins the ten); whether the stock register grates; then export the first 10 that pass, renumbered
   `001`–`010`.

## Tests

**No Kotlin changed and no suite ran this session.** `tools/test_totals.py`: **867 (29 `androidApp` + 838
Android-host), Native 826, JVM 823, `generator` 15, js 116** — `shared`/`androidApp`/`generator` dated 2026-11-13 (S149),
`game-rules` 2026-11-12 (S146).

## What this session got wrong

- **Progress note:** I said the retry left *6 of 7* leaking on joined-past; it was 7 of 7 (Bronzeville's clean retry
  lost to the viability bar). Corrected in chat and above.
- **The leak row was decided by argument, not by a pre-registered test.** The split by attempt is a differential and
  it was computed, but the row was written as *picked leaks not worse* and it was worse; the user made the call.
- **The batch read is not blind:** I printed the anchors while reading, so the session file spoils the 15 for the user.
