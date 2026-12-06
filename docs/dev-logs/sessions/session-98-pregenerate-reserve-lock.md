# Session 98 — pre-generate, reserve, lock

> **Built AND read.** The three S97-close decisions are implemented, the suite is green at **376
> tests** (was 365), and a ten-game batch ran on the emulator. **Every pre-registered row passed** —
> and the findings are all somewhere else.
> Kickoff: [`session-98-kickoff`](../../plans/archive/session-98-kickoff.md) · read:
> [`session-98/README`](../../test-results/session-98/README.md) · next:
> [`session-99-kickoff`](../../plans/archive/session-99-kickoff.md) · previous:
> [`session-97`](session-97-the-town-clue.md).

## The read, in one table

| check | S97 | **S98** | |
|---|---|---|---|
| an item fed to two clues in one game | **19** | **0** | ✅ the partition holds |
| opener naming (menu-only) | median 2 | **median 2** | ✅ held |
| viability gate fired | 1/10 | **0/10** | ✅ |
| clue served without a wait | 0/22 | **25/25** | ✅ |
| pre-generated | — | **25/25** | ✅ no game hit the degrade |
| grounded | 73% | **80%** | ✅ |
| opener left with no pin | 2/10 | **0/10** | ✅ the floor holds |
| clue words | median 57 | **67** | ✗ **went UP** |

**The one refuted expectation is the useful one.** Two items per clue was *"watched, not gated — 2
items should shorten it"*; the median rose and only the tail came in (max 135 → 104). ⇒ **the pool
size was never what made the clue long.** It is long because it recites the fed description, and
halving the descriptions just meant more room per description.

**What the read actually found** — none of it about the three things built, all of it now
[`S99`](../../plans/archive/session-99-kickoff.md):

- **The rung where every guess is spent serves no clues.** 42 of 67 guesses go above the town rung
  (COUNTRY 30, REGION 12) and **not one earns a clue**; 24 of the 30 country-rung guesses read FROZEN.
  The game's opening minutes are its emptiest stretch. This is S93's skeleton-first decision working
  as designed, and the first batch to measure what it costs.
- **The clue is a scene or an encyclopedia entry, and the split is stark.** It *opens* like the opener
  — *"I saw…"*, *"I walked…"* — then hands the fed description back with the dates and dimensions in
  (*"approximately 1086 kilometers from its source in the highlands of the Central African
  Republic"* — the Senegal rises in **Guinea**). ⇒ **the failure is RECITATION, not sameness**, which
  moves S98b's target, and **the recitations are where the false facts are**.
- **4 of 10 shipped openers name the answer** (`Saint-Louis`, `Seaspray`, `Travemünde`, `Finnish`) —
  **the same 4/10 as S97**, so it is a standing level nothing was measuring, not a cost of the reserve.
  The clue refuses a leak; the verdict refuses a leak; **the opener ships it**, because with
  `ITINERARY_ATTEMPTS = 1` there is no candidate to prefer and `openerPickKey.leaked` gates nothing.
- **Nothing has ever capped the opener's length** — *"three stops"* is prompt text, the token cap is
  the only wall, the viability gate is a floor. One game ran **six stops over 304 words** and stopped
  mid-word.
- **Every message is one bubble however long it runs.** Median opener 176 words, max 304. One clue
  already contains a hard line break and is drawn as a single bubble anyway.
- **The grounding gate and the goal have come apart.** Five clues named nothing they were fed; two are
  the mush the gate exists for, but Kurjenrahka's *"coffee roasted with pine needles and served in
  ceramic cups"* is the best-written clue in the batch and scored **0**. ⇒ *naming is a proxy for
  grounding and they diverge on exactly the clue we would most want to keep.*

Everything else held: wrong-country routing **8/8 voiced at COUNTRY**, bands spread within the rung,
3 correct pin refusals, camera 6 whole-unit / 4 bulk-only (the known clamp cases), 5 won / 5 out of
guesses at a median of 6 guesses — **unchanged from S97**. Cost of pre-generation: **3 clues generated
and never reached a player, across 10 games.**

---

## What this session was for

S97 built the town clue, played it, and the read said the channel works: 22 of 23 clues served, all
grounded, no leak reached a player. What failed was **newness**, and the fix was architectural rather
than a prompt. Three decisions were taken at S97 close (user) and this session implements all three:

1. **Pre-generate the clues in the background**, so nobody waits.
2. **Reserve the top-ranked pins** out of the opener's feed for the clues.
3. **Two items per clue**, dealt into disjoint slices — an item is spent once.

---

## Build A — pre-generate, so nobody waits

`GameSession.pregenerateTownClues` runs in a background job launched the moment the opener lands and
the chain resolves. The chain has to come first: `forbiddenAtOrBelow` needs to know whether a COUNTRY
rung has been **established**, and a degraded chain (S96's Baku) still forbids the country.

`serveRungClueIfDue` stops generating and starts **draining**, with three paths in order:

1. a clue is queued → deliver it, `wait_ms` ≈ 0;
2. the queue is empty and the prefetch is running → `awaitQueuedClue`, which returns the moment the
   **first** clue lands. A plain `job.join()` would be wrong in exactly the case that matters — the
   queue is empty *because* the job is still on clue 1 — and would make a player who needs one clue
   wait for three, which is the failure this session exists to fix;
3. the prefetch finished with nothing → generate inline. S97's path, kept as the degrade, re-dealing
   against the opener **plus every clue already revealed**.

The scripted batch commits instantly, so it takes path 2 almost always. That is deliberate: racing
the prefetch would have the batch generate every clue on demand and measure the S97 architecture
([[feedback-verify-the-control-is-held]]).

**Two S97 decisions this dissolves rather than answers**, and both are kept because they are the
degrade path: the clue gate's retry (32% of generations for a 14% rescue) stops mattering off the
critical path, and `canCommit`'s clue hold stops firing in practice.

**One ordering cost, named rather than hidden.** `BonsaiNarrator` serialises on one `generateMutex`,
so a verdict committed while the prefetch is mid-clue waits behind it. On the *first* guess that is
roughly a wash against S97 (which paid the clue's ~33 s after the verdict instead of before it); on
every guess after it, it is a straight win.

## Build B — reserve and partition, so an item is spent once

**The reserve, and the opener is fed first.** `withoutMenuDuplicates` runs, then — *only if there is
surplus above `OPENER_MIN_PINS = 3`* — the head of the sitelink ranking splits off, up to
`CLUE_RESERVED_PINS = 3`, into `OpenerInfo.cluePins`. `cluePins` is its own field precisely so it
**cannot** reach `buildItineraryUserMessage`; a reserve living in the same list as the fed pins is one
careless call site from being fed anyway. `pins` keeps its meaning through the rest of
`generateItinerary` — *what the opener was fed* — so the viability gate, the angle rotation and the
record all keep counting the same list and none can credit the opener for something it never had.

**The floor is a mid-session correction from the user, and it inverted the risk.** The first draft
took the best three unconditionally, which is the version the kickoff costed: *the opener left with
no pin at all in 7 of 10 games*, on the channel S88 and S90 measured as its strongest naming lever.
That is the wrong way round — **the opener is the surface every game has and the clue is the surface
some games reach.** Replaying the floor over the S97 batch:

| | S97 | with the floor |
|---|---|---|
| reserve non-empty | — | **3/10** (the games with 4–5 pins) |
| opener loses a pin | — | the same 3, and never below 3 |
| opener left with no pin | 2/10 | **2/10, unchanged** — both anchors had none to begin with |
| ≥1 pin available to the clues | — | **8/10** |

**The clues are far less starved than the arithmetic suggests**, and that is what makes the floor
cheap: `dealTownCluePools` leads its slices with the reserve *and then with the fed pins the opener
did not name*, and the opener names a median of 2 items of ~20. Eight of ten S97 games would still
have had a pin at the head of a clue; the two that would not are the two whose anchor had no pins at
all. **The reserve buys certainty that the best pin reaches a clue, not the pins themselves.**

Confirmed with the user: when there is no surplus the clues **run on what is left** — unnamed fed
pins, then menu listings — rather than the rung going silent. That is exactly what S97 fed all the
way through, and 22 of its 23 clues were grounded in it.

**The partition.** `buildTownCluePool` → `dealTownCluePools`: one ordered candidate list, dealt into
`GUESSES_PER_RUNG` slices of `CLUE_POOL_SIZE = 2`, disjoint by construction. A reserved pin leads each
slice; menu items fill, SEE/DO first, **round-robin to the emptiest slice** rather than greedily —
a greedy deal gives clue 1 the two best items and leaves clue 3 the fourth-best, which is the ladder's
*last* clue at its *hardest* rung. Leftover pins join the fill rather than being wasted.

`namedInOpener` still decides the **opener↔clue** boundary, which is genuinely a question about
output because we cannot know in advance which listings the opener will use. It no longer decides
clue↔clue, which takes its ~9% false-alarm rate off the critical path.

**S57 is refined, not overturned:** partition beats dedup-by-output only *within* a set generated
together, where we control every member's inputs.

---

## What the session found on the way

### 1. The partition check reproduces the S97 finding retrospectively — 19 items, not a handful

`read_ladder.py` now asks *was any item fed to two clues in the same game*, which is 0 by
construction under the deal. Run over `docs/test-results/session-97/ladder-batch` it prints **19**:

```
Boston/Back Bay-Beacon Hill: 'Adams National Historical Park'        fed 3×
Boston/Back Bay-Beacon Hill: 'Boston Athenæum'                       fed 3×
Boston/Back Bay-Beacon Hill: 'Saugus Iron Works National Historic Site' fed 2×
Puerto Vallarta:            'Muelle de Playa Los Muertos'            fed 3×
Sturgeon Bay:               'Door Peninsula'                         fed 3×
… 14 more
```

S97 read the stickiness by hand and reported *9 of 13 consecutive clues fed the same lead item*. This
is the same finding computed, over the whole batch, by the instrument that will report **0** on the
S98 batch. ⇒ **the check that proves a fix works should be run against the batch that showed the
problem first** — it is the only way to know the instrument can see it at all.

### 2. The kickoff's pre-registered baseline for the viability gate was wrong

The kickoff pre-registered *"the viability gate fired 0/10"* on the S97 batch. Computed off the
records it is **1/10** — Sturgeon Bay, whose first attempt named **0 of 14** and whose retry named 2
and was kept. `ITINERARY_ATTEMPTS = 1`, so a second attempt exists only because the gate spent its
retry; the count is unambiguous.

Corrected in the reader **before** the batch runs, and written down here rather than folded into the
read afterwards. ⇒ **a baseline is a measurement; moving one after the fact is how a pre-registration
stops meaning anything.**

### 3. Two of the six pre-registered checks had no instrument at all

Rows 1 and 2 of the read table — opener naming (`pick_key.named`) and the viability gate — lived only
in host-side opener readers. `read_ladder.py` is the only reader of a played batch and it read
*nothing above the first guess*. The reserve is a change to the **opener's feed**, on a surface S92
declared finished, so those are precisely the two numbers the revert hangs on.

`read_ladder.py` gains an OPENER section: naming per game and its distribution, gate firings by
anchor, pins **fed vs reserved**, and how many games left the opener with no pin at all. Each prints
its S97 baseline beside it so the comparison is not from memory.

`reserved_pins` had to join the record for the same reason: without it an anchor with **no pins** and
an anchor whose pins **all went to the clues** are the same `near_pins: []`, and they are opposite
findings.

⇒ **A pre-registered check nobody can compute is not a check.** Same failure as S96b, where the
reader reported a clean result on data it could not read.

### 4. Pre-generation lights up an affordance nobody meant to change

`askForClue`'s enable rule was *"is anything queued"*. That was an adequate proxy for *"are you owed
a clue"* only because the queue was empty except during a generation — `serveRungClueIfDue` pushed
and drained in one go. Fill the queue at game start and the same rule hands the player **all three
town clues before their first guess**, deleting the ladder's own mechanism: a clue is **earned by a
failed guess, at the failure's altitude**.

`GameState.clueAvailable` is now *queued **and** `cluesAtRung < guessesAtRung`* — a guess has been
spent at this rung that no clue answered. Under the normal flow the two counters stay level and the
button stays dark, which is the behaviour a player saw before this session and what keeps the two
batches comparable.

⇒ **A proxy that holds because of a timing accident stops holding the moment you fix the timing.**

### 5. A prefetch can outlive its game, and `narrator.cancel()` cannot stop it

The S86 record-corruption class, one surface later. `PlaceNarrator.cancel` is a no-op on the
llama.cpp JNI — the decode loop runs to completion inside one native call — so a cancelled coroutine
can still be ~30 s from its next suspension point, and `_state.update` is not one. Two guards, and
neither is belt-and-braces:

- **the record builder is captured at launch** and every write goes to it, so a late write lands on a
  detached object instead of appending this game's clue to the *next* game's record;
- **the state push is identity-guarded** on `opener`, so a stale clue cannot be delivered to a player
  who is now somewhere else entirely.

### 6. A pre-generated clue that never reaches the player has to leave a row

S97 wrote one row per clue **attempted**. Pre-generation would otherwise write one per clue
**delivered** — so a batch would read as *cheaper* than S97 while the generation count actually rose.
`endGame` now writes a `served: false` row, noted *"pre-generated, never reached the player"*, for
whatever is left in the queue, and the reader counts those apart from the failures. ⇒ **when an
architecture changes what gets counted, the denominator moves silently unless you move it on
purpose.**

### 7. Two callers were each spending the rung's clue budget

`serveRungClueIfDue` and `askForClue` both incremented `cluesAtRung` before calling the drain.
Survivable while only one of them could fire; with `askForClue` live, an early return inside
`tryFulfillClueRequest` would leave the budget spent, `clueRequested` stuck true and the Commit button
dead for the rest of the game. The increment moved into the single writer of a delivered clue, which
is what its own doc already claimed the rule was.

---

## The pre-registered read — unchanged except for the corrected baseline

| check | S97 baseline | S98 must |
|---|---|---|
| **opener naming** (`pick_key.named`, menu-only) | median **2** (0–6 over 10) | not fall materially |
| **the viability gate** | **1/10** *(kickoff said 0/10 — corrected, finding 2)* | stay near 1 |
| **an item fed to two clues in one game** | **19** | **0 by construction** |
| **clue served without a wait** | 0/22 (median 33 s) | most games |
| clue words | median 57 | watched, not gated — 2 items should shorten it |
| grounded (named ≥1 fed item) | 16/22 | not lower |
| opener left with no pin | 2/10 (had none) | **2/10** — the floor means only an anchor with no pins at all |
| reserve non-empty | — | ~3/10, and the opener never below 3 |

**The revert is named in advance:** if opener naming collapses or the gate starts firing more, drop
`CLUE_RESERVED_PINS` to **1** and re-run. Not to a third value on one batch — that is fitting the
sample. (The `OPENER_MIN_PINS = 3` floor has already taken most of the risk out of this: the opener's
feed now changes in ~3 games of 10 rather than all of them.)

Run it with:

```
python3 tools/read_ladder.py <pulled>/game-sessions
```

---

## Owed, and not done here

- **A read on the Adreno tier.** The batch ran on the CPU-tier emulator, where everything serialises
  on one `generateMutex`, so `wait_ms` measured contention rather than the architecture. It still came
  back **0.0 s on 25 of 25**, which is the structural claim; the absolute latency claim is not made.
- **Nobody has looked at a screen** — still true, three sessions running. S99's first two items are
  exactly this.
- **The S68 debts**, never exercised: the giant Ask-Pip path, postcard-in-opener, no "Follow the
  arrow", arrow over distance, image relates to content, map zoom centres on pin.

## Handed to S99 ([`session-99-kickoff`](../../plans/archive/session-99-kickoff.md))

In the order the user set: **the prune · split the bubbles · cap the opener · gate the opener on
leaks · the COUNTRY clue as a separate flow** — its own prompt, fed country-level facts, asked for
clues that do not name the country, pre-generated into the queue this session built.

**The prune leads, and S98 is why it has to be structural.** This session removed two paragraph-sized
blocks from CLAUDE.md and the file still finished at **50 KB** against a ~40 KB budget — the third
editing pass in a row to lose. Counting what a session actually loads for the first time says why:
CLAUDE.md 50 KB **plus the two `@`-imported plan docs at 48 KB** plus `MEMORY.md` at 10.5 KB is
**≈108 KB ≈ 27k tokens before a word of work**, and the `@`-imports have never been in the number.
⇒ **A budget audited on one file is not a budget.** It is measured (S76, zero
leaks) and needs **no new fetch**, so the `IsPartOf` walk defers.

**The blocker is our own rail**: `forbiddenAtOrBelow` bans the country's **language** at the country
rung alongside its name and demonyms. A demonym *resolves* the answer; a language *narrows* it —
*French* is Senegal, Belgium, Canada, Switzerland, DRC. By our own definition
([[feedback-answer-leak-definition]]) they are not the same thing, and we have been treating them as
one because they arrived in the same commit.

**S98b is folded in and its target moved**: the failure is recitation, not sameness.

## Standing rules this session earned

- **Feed the surface every game has before the surface some games reach.** The reserve was drafted as
  an unconditional hold-back and costed at *the opener loses its pin in 7 of 10 games*; the floor
  inverts the priority and the cost falls to 3 of 10, because the clue's fallback (unnamed fed pins,
  then menu listings) is the thing S97 measured working and the opener's is nothing.

- **The check that proves a fix works should first be run against the batch that showed the problem.**
  Otherwise a green result cannot be told from a blind instrument.
- **A baseline is a measurement.** The kickoff's 0/10 was wrong; correcting it before the batch is
  legitimate, correcting it after would not be.
- **A pre-registered check nobody can compute is not a check.**
- **A proxy that holds because of a timing accident stops holding the moment you fix the timing.**
- **When an architecture changes what gets counted, the denominator moves silently unless you move it
  on purpose.**
- **A newness rule keyed on OUTPUT only works if the output always NAMES what it spent** (S97's rule,
  now discharged): within a set generated together, partition beats dedup.
