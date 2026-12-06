# S98 kickoff — pre-generate, reserve, lock. Paste this to start.

> **S97 built the town clue, played it, and the read reshaped the session.** 22 of 23 clues served,
> all grounded, no leak — the channel works. What failed is *newness*, and the fix is architectural,
> not a prompt.
> Previous: [`session-97`](../../dev-logs/sessions/session-97-the-town-clue.md) ·
> read: [`session-97/README`](../../test-results/session-97/README.md).

---

## The three decisions this session implements (user, S97 close)

1. **Reserve the top-ranked pins for the clues** — the hold-back, taken deliberately over "take what
   the opener left".
2. **Two items per clue.**
3. **Architecture only, then read.** The clue-angle rotation is **S98b**, against a clean baseline.

## Why architecture and not a prompt

**The pool head is sticky: 9 of 13 consecutive clues in a game were fed the same lead item.** The
newness rule subtracts what has been **named** (S57's dedup-by-output), and a clue can spend an item
by **describing** it, after which the item survives the subtraction and returns to the *primacy slot*
of the next pool. Boston told the Saugus Iron Works story twice; Puerto Vallarta described the same
pier twice. ⇒ **A newness rule keyed on OUTPUT only works if the output always names what it spent.**

And the S79 note that forbade partitioning — *"don't reserve listings up front, partitioning starves
the opener"* — was written before anyone counted. **Measured on the S97 batch: median 20 items fed,
the opener names 2, median 17 spare** (minimum 4). There is no starvation to protect against.

## Build A — pre-generate, so nobody waits

**The queue already exists for this.** S94's own comment says it stays *"because a real generation can
take ~20 s, at which point a queued-but-unrevealed clue becomes possible again"* — we have been using
it as a pass-through. Measured cost of the pass-through: **median 33 s per clue, in game, with the
Commit button held.**

1. After `beginGame` and `ensureChain`, launch a background job that generates the town rung's clues
   and pushes each into `queuedClues` as it lands. The chain must resolve first — `forbiddenAtOrBelow`
   needs to know whether a COUNTRY rung exists, because a degraded chain still forbids the country.
2. `serveRungClueIfDue` **drains the queue**. If the queue is empty it **joins the prefetch job**
   rather than racing it — otherwise the scripted batch, which plays instantly, would generate every
   clue on demand and measure the old architecture. Only if the job finished and produced nothing does
   it generate inline (the current path, kept as the degrade).
3. Cancel the prefetch on `endGame`, `playAgain` and batch cancel.

**Two things this dissolves rather than solves**, both of them "decisions" the S97 read handed over:
the **retry's 32%-cost / 14%-rescue** stops mattering when nobody is waiting, and the **Commit lock**
(`clueRequested` in `canCommit`) stops firing in practice. Keep both; they are the degrade path.

## Build B — reserve and partition, so an item is spent once

**The reserve.** `NearPinFetcher` returns pins **best-first by sitelinks**. After
`withoutMenuDuplicates` (so we never reserve a pin the menu already carries), split the head off:

```kotlin
CLUE_RESERVED_PINS = 3   // the user's hold-back; the pre-registered variable of this session
```

> **CORRECTED MID-SESSION (user, S98): the opener is fed FIRST.** The hold-back above is
> unconditional, and costed at *the opener left with no pin at all in 7 of 10 games* — the wrong way
> round, because **the opener is the surface every game has and the clue is the surface some games
> reach.** The reserve now takes only the **surplus** above `OPENER_MIN_PINS = 3`, best-first. On the
> S97 distribution that means a non-empty reserve in **3 of 10** games, the opener never below 3
> pins, and *"opener left with no pin"* stays at **2/10** — the two anchors that had none anyway.
> Where there is no surplus the clues run on unnamed fed pins and menu listings, which is what S97
> fed throughout; **8 of 10 S97 games would still have had a pin leading a clue.** The pre-registered
> table below is unchanged except for its last row, which was predicting the wrong thing.

The head goes to the clue reserve, carried on `OpenerInfo` as its own field so it **cannot** reach
`buildItineraryUserMessage`; the tail goes to the opener exactly as today.

**The menu is not ranked and cannot be held back the same way** — `balanceListings` dedups, groups by
section type, shuffles within type and round-robins across types. It is a balanced shuffle. So the
reserve is pins-only, topped up from the menu when there are not enough (two of ten games had **zero**
pins, and those are the thin anchors already worst served).

**The partition.** `buildTownCluePool` stops being re-derived per clue and becomes a deal:

- build the ordered candidate list **once**, after the opener: reserved pins first, then menu items the
  opener did not name, SEE/DO before the rest, blank descriptions dropped;
- deal it into `GUESSES_PER_RUNG` slices of `CLUE_POOL_SIZE = 2`, **disjoint by construction**;
- pair each clue with **one reserved pin + one menu item** where the pins allow it, so every clue is
  led by something a player might recognise — which is the whole point of the hold-back.

`namedInOpener` still filters opener↔clue. It **no longer decides clue↔clue**, which takes its ~9%
false-alarm rate (`Canal Lighthouses` vs *"the Canal Light"*) off the critical path. That was decision
3 of the S97 read; it is dissolved too.

## The pre-registered read — write this down BEFORE the batch

S95 threw away a whole batch because the harness corrected on the axis the read depended on. The
reserve is a **change to the opener's feed**, on a surface S92 declared finished, so its check is
pre-registered here and not argued afterwards.

| check | S97 baseline | S98 must |
|---|---|---|
| **opener naming** (`pick_key.named`, menu-only) | median **2** of ~18 | not fall materially |
| **the viability gate** (`namedFedItems >= 2`) | fired ~~0/10~~ **1/10** (see below) | stay near 1 — if it starts firing more, the reserve is too big |
| **consecutive clues fed the same lead item** | **9 of 13** | **0 by construction**; anything else means the partition is wrong |
| **clue served without a wait** | 0/22 (median 33 s) | most games |
| clue words | median 57 | watched, not gated — 2 items should shorten it |
| grounded (named ≥1 fed item) | 16/22 | not lower |

**Baseline correction, made BEFORE the batch (S98):** the gate row said 0/10. Computed off the S97
records it is **1/10** — Sturgeon Bay, whose first attempt named 0 of 14 and whose retry named 2 and
was kept; `ITINERARY_ATTEMPTS = 1`, so a second attempt exists only because the gate spent its retry.
`tools/read_ladder.py` now prints this row, and its baseline, itself. Corrected here rather than in
the read afterwards — **a baseline is a measurement, and moving one after the fact is how a
pre-registration stops meaning anything.**

**The revert is named in advance:** if opener naming collapses or the viability gate starts firing,
drop `CLUE_RESERVED_PINS` to **1** (which leaves the opener a pin in 8 of 10 games instead of 3) and
re-run. Do not tune it to a third value on one batch — that is fitting the sample.

**The number that made this a real risk, measured:** reserving 3 pins unconditionally leaves the
opener with none in **7 of 10 games**. S88 measured a fed pin named ~3× as often as an ordinary
listing and S90 measured 60% naming at menu position 1–3 against 11% at 7+, so that was spending the
opener's strongest lever on the clues. **This is the number the mid-session correction above was
made against**, and with the floor it falls to *the opener loses a pin in 3 of 10 games and never
drops below 3*. The opener check stays the first row of the table regardless, because the feed still
changes in those three.

## Then, only if there is time — the playtest that is still owed

Both are ten-minute jobs and both have been owed for two sessions. **Nobody has looked at a screen.**

- **The clamped frame.** `MAX_FRAME_EDGE_KM = 3,400` has only ever been verified by a batch reporting
  the box it was handed. One game — S97 drew 7 bulk-only frames, so almost anything works. Does a loose
  frame read as *"zoomed out too far"* or as *broken*?
- **The clue in the thread.** Placement, and whether the pre-generated clue now arrives instantly.
- **The S68 debts**, never exercised: the giant Ask-Pip path (`countryReached` split from
  `countryWon`) · postcard-in-opener · no "Follow the arrow" · arrow over distance · image relates to
  content · map zoom centres on pin. ~~bullseye scaled by country size~~ — **done S96**.

## S98b — the clue's flavour (NOT this session)

The read's fourth finding, and the user's own: **the clue reads exactly like the opener.** The reason
is structural — **the clue has no attention-domain axis at all.** Decision #9 deleted `ClueLens`
because *"the rung axis replaces the attention-domain axis"*, but **the rung axis has no resolution
within a rung**: all three town clues sit at the same altitude, under one constant task, which by
S90's own rule is a constant tic. The opener has `OpenerAngle` rotating on a gated typed channel; the
clue has nothing.

The lever is measured and the gate is free: Probe 5 found persona-as-*want* biting at exactly this
surface (Walker 8/8) where persona-as-*voice* collapses, and `Listing.type` (SEE/DO/BUY/EAT/DRINK) and
`NearPin.category` mean **the item's own type picks the question** — a clue about an EAT listing asks
what you ate, a DO listing what you took part in. Gated by construction, which is S90's requirement
for a rotating cell. Held back to S98b so it reads against a clean baseline rather than being
confounded by the architecture change.

## Carried in

- **Two shapes named at S97, not fixed.** *Washington, D.C./National Mall is structurally clueless* —
  every attempt leaked and had to, because the town **is** Washington. And **the pool reaches outside
  the town, once outside the country**: Brownsville's contained *Our Lady of Refuge Cathedral,
  **Matamoros***, in Mexico. The reserve makes the second one *more* likely, since pins are exactly
  the far-reaching channel — worth a look on the batch.
- **Invented detail is on the clue surface too and the enumerated ban did not stop it** (two invented
  street addresses, a sign, a showtime — consistent with S92). The one-clause removal of *"never judge
  a thing"* stays queued and is now better supported.
- **The scripted player oscillates at the town rung** — a wasted third guess is now a wasted third clue.
- **The bands still scale to the country, not the region** (S94) — fixed by S99's fetch, untouched.
- **`buildClueCellUserMessage` and `ClueLens` are still in the tree** — E2B-shaped, no live callers.
  Decision #9 says delete; it is a trap for S99.
- **CLAUDE.md is ~47 KB against a ~40 KB budget.** The next prune has to *remove* a section.

## Do not re-litigate

`ITINERARY_ATTEMPTS = 1` and `VERDICT_ATTEMPTS = 1` — **best-of-N is a ranker and we only gate
failure** · the opener prompt itself (settled S92 — the *reserve* changes its feed, not its words) ·
the camera and the clamp · point-in-polygon for the map rule (Track-B) · any multiple of `sqrt(area)`
as a camera constant · **no continent rung** until the `IsPartOf` walk · the ladder batch is always a
fresh random draw · **dedup by output** at the opener↔clue boundary (partitioning refines what
"output" means *within* the clue set; it does not reopen how the opener is fed).

## After this

**S98b the clue angle · S99 upper rungs · S100 the image channel · S101 the end-to-end read ·
S102 Track-B.** The live table is in
[`session-93-the-clue-surface`](../session-93-the-clue-surface.md).
