# S90 — refining the opener

> **Two inputs, deliberately.** [`session-89`](../../dev-logs/sessions/session-89-per-category-and-the-subtraction.md)
> built the fetch and ran four batches on device; [`big-model-control-read`](../big-model-control-read.md)
> ran a frontier model over the same prompts off-cycle. They were produced independently and they
> **agree on the things that matter**, which is why this plan leads with the convergences.
>
> Setup is finished. Everything here is a refinement of the *opener surface*, on Bonsai, single-variable.
> Clues are the session after ([[feedback-session-separation]]).

## Where the two reads converge

| finding | S89 (device, 30 anchors) | big-model read (4 anchors + census) |
|---|---|---|
| **"I walked…" opens almost everything** | 9/10 with pins, 9/10 without, v9 ~51% | **8/8** |
| **the fix belongs in the DATA, not another rail** | country strip + 8 repairs removed, no cost | food rail contradicted by the fed data; day-arc is a data-order problem |
| **rails should be subtracted, not extended** | 8 repairs removed, measured inert | ban list "reads as exhaustive" — extend it and you license the omissions |
| **welds / confabulation persist** | *"the Skywalk in the world"*, *Guayaberas* as a place | yellow fish → bird, red fox in South Africa, skier in August |

Two independent runs reaching the same conclusion is as close to a replicated result as this project
gets. **The opener's problems are data-shaped and prompt-shaped; none of them is a model-size problem**
— the frontier model on identical input produced the same shape and its *best-written* arm was its
*least guessable*.

## THE GATE — do this first, and it can kill the whole fetch arc

**Result 2 of the big-model read: the S88 pin result may be PRIMACY, not recognisability.**

The pins are prepended **first**. [[project-1bit-vivid-detail-hijack]] already establishes that the
leading section dominates a 1-bit model's output. So S88's arms differed in **two** ways at once —
pin present vs absent, *and* what sits at the top of the menu. The 3× naming lift everything since has
rested on cannot distinguish them.

**The run:** same anchors, same menu seed, same sampler, one variable — **move the pin lines from
position 1 into the middle of "Things you saw and did today"** and re-measure naming against the pin
labels.

- naming **holds** ⇒ the pin is doing real work. The arc stands.
- naming **collapses** ⇒ S88 measured list position. The fetch has been tuned against the wrong
  mechanism, and per-category concurrency is a latency fix pointed at the wrong target.

No new fetch code, no new draw, one arm, and it is now cheap in wall-clock: at `ITINERARY_ATTEMPTS = 1`
a ten-anchor batch is **~8 minutes**. **Nothing else in this plan should be built before this answers.**

*(S89 note: the big-model read said "do this before building CAT" and CAT was built first. That is not
wasted — CAT is faster, simpler and strictly better-sourced than what it replaced — but the gate is
still open and still gates the same question.)*

## Then, in order of cheapness

### 1. The ban-list subtraction A/B

`SYSTEM_V11` bans *"dishes, signs, notices, dates, addresses, prices, or history"*. **Ungrounded smells
are the commonest invention** (sandalwood, woodsmoke, old books, turpentine, coconut oil) and are not
on the list.

**Do not extend the enumeration.** The hypothesis is that a short general statement outperforms a long
one *because the enumeration licenses everything it omits* — and it fits the measured grain: S86 got
`ends_clean 48% → 77%` and ungrounded inscriptions 10 → 3 by **subtracting** rails. One variable, one
batch.

### 2. Food language in non-eats listings — data-side

`SYSTEM_V11` says *"eat only at the places listed to eat"*, and Semarang's **stops** section contains
*"a restaurant serves ikan bakar"* and *"there's a place to eat"*. **Bonsai ate at the stop in both
attempts.** A rail policing data that argues against it — the class S85 established.

Fix in the same place as the S89 town strip: either strip food language out of non-eats listings, or
promote a listing whose description advertises food into the eats bucket. Cheap, general, no new rail.

### 3. The opening frame — the *"I walked"* tic

Now attributable: it is v11, not the data, and both reads agree. Copenhagen is the one opener in twenty
that broke it, opening on the **place as subject** (*"Tivoli Gardens smelled of wet concrete and old
popcorn"*) — and it is also the shortest, the only one with a person doing something in every paragraph,
and the only one reciting no fed numbers.

**Four properties co-occur in one sample.** Do not assume the frame is the cause. The single-variable
arm is the frame alone; the rest are candidates for later arms, not one big rewrite.

### 4. Time does not advance — data-side, and resist the prompt version

`TASK_V11` asks for "one day going by" and gets three independent arrivals: sun low at stop 1 and last
light at stop 2; one closes on *"the sun had just begun to rise"* after a morning. The frontier arm's
day-arc came entirely from **connective tissue** ("…until it passed", "at the end of the afternoon")
which Bonsai never produces.

Candidate fix: **feed the stops in a plausible day order, or tag them with a time of day.** Explicitly
**do not** add a "make time pass" instruction — S77 showed a scripted arc instruction homogenises the
close ([[project-directives-do-double-duty]]).

## Carried in, measured, and NOT to be re-litigated

- **`ITINERARY_ATTEMPTS = 1`.** 7/5/7 pick split, 2-in-19 rescue rate, 102 s → 29 s per game. *We
  cannot code for "best", only gate failure* — sharpen the gate, don't restore the ranker.
- **The town strip is the minimum and stays that way.** Country term and eight repair rules were removed
  and measured to cost nothing. Re-add only on a leak the record actually shows.
- **The leak lives in the MENU, not the pins** (Dunedin 9 listing-name mentions vs 1 pin; Hancock out of
  *"Hancock Shaker Village"*). The pin channel leaks *less* than no pins at all (9/30 baseline). Any
  leak work starts from the listing names — and cannot delete them without deleting the clue.
- **Three failures did not replicate at n=10** — continent-scale pins, em-dash headers, and (still
  unrated) the neighbouring-town relocation. Do not build for them without a rate.

## Known-unresolved, carried forward

- **The extent problem.** Biatorbágy drew four Budapest landmarks (14.2 km); one fixed 15 km disc is
  applied to a village and a city district alike. S87's position is a model-ranker; an untested cheaper
  candidate is the pin's **P131** administrative parent against the anchor's.
- **Coverage.** 1 anchor in 10 gets no pin (Narrabri, Tarra-Bulga).
- **Does naming a pin move a PLAYER?** The real question and the expensive one. On the big-model read's
  blind pass it did **not** — 4/4 the reader resolved on *category* words (mosque, zebra, alps), not on
  proper nouns, and skipped a genuine city-name leak it had no map for. This is the guesser-eval and it
  is **explicit-request-only** ([[feedback-guesser-eval-explicit]]).
- **The leak rail and guessability are in direct tension.** Holding the rail, the frontier model wrote
  *"the old railway headquarters, the one everybody calls the thousand doors"* rather than *Lawang Sewu*
  — mush, produced by a careful writer obeying the rules. "Derive, don't hand" needs something nameable
  to derive *from*.
- **Live facts don't suppress an associated scene.** A skier, in August, at 18 °C, in the rain, with the
  real date and live weather both fed. [[project-live-facts-lever]] displaces a *recited* wrong fact, not
  an imagined one.

## The road after this

1. **S90 — refine the opener** (this plan), gate first.
2. **Test the refined openers** — fresh anchors, single-variable, on device.
3. **S91 — refine the clues.** Untouched since S76's Test-1 read; the ladder still needs building
   ([`test-2-ladder-build`](../test-2-ladder-build.md)).
4. **Test full games — opener + clues together**, played, not just instrumented.
