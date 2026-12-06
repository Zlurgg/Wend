# Session 95 — the board narrows, and the harness puts its thumb on the scale

> **The second building session of the Test-2 arc.** Both S95 builds landed and were read on device:
> the verdict routed on the failure altitude, and the map constrained to the unit the player has
> earned. **318 tests green** (was 300 at S94 close). Three batches, ten games each — one of which has
> to be thrown away, for a reason worth more than the batch was.
>
> Kickoff: [`session-95-kickoff`](../../plans/archive/session-95-kickoff.md). Batches:
> [`ladder-verdict-routed`](../../test-results/session-95/ladder-verdict-routed/README.md) ·
> [`ladder-constrained`](../../test-results/session-95/ladder-constrained/README.md) ·
> [`ladder-constrained-contaminated`](../../test-results/session-95/ladder-constrained-contaminated/README.md).

---

## Build 2 — the counter follows the player, the description follows the guess

S94's clean batch found Pip telling a pin in **Poland** that it was "a long way off, but still in the
right place", and measuring it against **Hungary's** 305 km span. **10 of 25 below-country verdicts**
went to pins in another country.

The cause was one variable doing two jobs. The rung index is **monotonic** — a later wrong-country
guess must not cost a player the country they earned — which is right for the guess **counter** and
wrong for the **description**, because a pin in Poland is a wrong-country pin whatever the player has
achieved. So the verdict's wording and the band's span moved to `chain[failureAltitude]`, and the
counter kept `rungIndex`.

**Result: 15 wrong-country pins, 15 voiced at COUNTRY, 0 misdescribed.** 16 of 61 guesses had
`altitude < rung` — every one of them described at the wrong altitude under S94.

**Dilijan is the case it hurt most,** and it shows why small countries suffer worst: Armenia is
29,743 km², so its town-rung span was 172 km, and a pin 200 km away *in Turkey* scored FROZEN **within
Armenia** — "about as far from me as you could get and still be close by."

### The ordering knock-on, and the one thing that made it safe

The band is measured inside the space the guess failed in, so it can no longer be computed before the
reverse-geocode. Distance stays synchronous; the band is re-derived after the geocode and patched into
the timeline, the record and `bestGuessResult`.

That is only safe because **the bullseye is span-independent by construction** — 25 km absolute at
every altitude — so no win, advance, arrow or game ending depends on which reading arrived first.
There is a test pinning exactly that, because it is the kind of invariant that gets quietly broken by
someone tuning band thresholds two sessions later.

### The measurement that changed the design mid-build

**42% of guesses (26 of 61) resolved to no country at all.** A pin 12,000 km from a random anchor
usually lands in water. `failureAltitude` answers 0 for those — correctly, because the **counter** must
not credit a rung it cannot verify — but routing the *description* there too would have told 42% of the
batch "the guess is the wrong country" on no evidence. Piton de la Fournaise ran its entire game on
that path; Réunion is ~70 km across.

**Denying credit and denying the attempt are different acts and need different burdens of proof.**
`failureAltitude` stops where it cannot *confirm*; `firstKnownOutside` acts only on a positive
*contradiction*. That distinction was drawn here and then immediately paid for itself in Build 1.

---

## Build 1 — narrow the board to the rung you earned

Two jobs, two sources, as the kickoff specified:

| job | source | why |
|---|---|---|
| **camera** — fit the unit on advance | the **bbox** | approximate is fine, it is a view |
| **rule** — refuse a pin outside | the **geocode we already fire** | exact, and already the rung's own source |

**The bbox was already on the wire and being discarded** — the reverse-geocode fires on every guess and
only `address` was ever parsed. The country's box needs a coarser zoom than the admin-1's, so it is one
extra lookup **per game**, on the prefetch, off the guess path. Point-in-polygon stays out: Nominatim's
box for the USA contains most of Canada, so a box-based *rule* would refuse legitimate guesses and
accept illegitimate ones. The type's own docs say camera-only, in those words.

**A refused pin costs nothing — no guess, and no distance, band or arrow.** That last part forced the
geocode ahead of the record: bouncing *after* posting the bubble would leave the km on screen, and an
unlimited supply of free distances from outside the country is a worse triangulation exploit than the
state the constraint was built to prevent.

**Fit-on-advance, not clamped panning.** Clamping reads as the map fighting you, and the commit check
already catches anyone who pans away — so the clamp buys friction and nothing else. It is the
escalation if a playtest says the constraint is not legible, not the starting point.

### It works

**39 pins refused** across 10 games — 20 COUNTRY, 19 REGION, every one correct. **8 of 63 scored
guesses were in the wrong country and all 8 were at rung 0**, where nothing is established and any pin
on Earth is legal. So **no scored guess was a below-country wrong-country verdict**: S94's state is
unreachable when the geocode resolves, rather than described correctly.

Build 2 remains load-bearing underneath, and not as insurance: a pin the geocode cannot place is
deliberately let through, and the wording rule is what covers that path.

### The pre-registered question, answered

The brief registered the risk in advance — *"the tap-fest is gone" and "the game is trivial" look alike
in a playtest and are not the same result.*

| | unconstrained | constrained |
|---|---|---|
| guesses/game | min 5 · **median 6** · max 9 | min 5 · **median 6** · max 9 |
| wins | 5/10 | 5/10 |
| earned vs conceded | 5 vs 7 | 6 vs 8 |

**Nothing moved.** The board narrows without the hunt shortening.

---

## The batch that had to be thrown away

The first constrained run reported **7 wins / 3 losses** and a **median of 5 guesses** — the game
getting easier and shorter, exactly as pre-registered. It was false, and the cause was mine.

The auto-player's response to a refused pin halved a `reach` multiplier and **kept it halved for the
rest of the game**, so every refusal dragged all later guesses toward the answer:

    Singapore  ⊘ ×4  → first town guess 12 km (intended 200)  → bullseye, game over in 4
    Lenti      ⊘ ×5  → first town guess  6 km (intended 200)  → bullseye, game over in 4

**The error was not the missing reset. It was correcting on the measured axis.** The script's
**distances** are the experiment — they are what spreads the within-rung bands and what "has this
become trivial?" is measured in. The **bearing** is arbitrary. Rotating solves the targeting problem
without touching the measurement; shrinking solved it by destroying the measurement.

The script now rotates through six bearings at the intended distance and only halves when every bearing
has been refused — at which point the unit genuinely is smaller than the guess (Singapore is 719 km²)
and shrinking is the honest reading. Both dials reset per guess.

**⇒ When a harness has to correct for a new constraint, check which axis the read depends on before
choosing which one to move.** A correction on the measured axis produces a clean-looking batch that
answers the question wrongly, and nothing downstream can catch it: these numbers were internally
consistent, plausible, and pointed exactly the way the pre-registration warned they might. That last
property is what makes it dangerous — the contaminated result was *more* believable than the true one.

---

## Findings carried to the next session

**Overseas territories defeat the country constraint — twice in twenty games.** Norfolk Island (country
rung = *Australia*, answer ~1,600 km offshore, all three town guesses in open ocean) and Piton de la
Fournaise (country rung = *France*, answer in the Indian Ocean). The rule still holds — mainland
Australia *is* Australia — but it constrains nothing useful, and the camera would frame a box spanning
hemispheres. This is a **camera** problem more than a rule problem, and the obvious fix leaks: framing
the answer's own island tells the player which island.

**The auto-player guesses at one fixed scale in a game that now has several.** Two of ten games ended
`GAVE_UP` at the 14-refusal cap — Vianden (Luxembourg, 2,586 km²) and Lijiang. Reaching the inside of
an 80 km-wide country from a 600 km start needs more attempts than the cap allows. **The fix is not a
bigger cap:** the script's distances should scale to the established unit, whose bounding box is on the
rung already.

**The camera is unverified.** `pin_refusals` proves the rule fired; nothing in a record proves the map
zoomed. It needs a human on a real game — and it is the half where the overseas-territory problem does
its damage.

**One game in ten resolves no chain at all** (Baku: `chain: TOWN(Baku)`). The answer's own geocode
failed, so there is no country rung and no constraint. Degrades safely; worth knowing the rate.

**The town-rung span under a giant is still the whole country's** (`span=3134` for a hunt inside
Nevada). Known S94 caveat, degrades in the safe direction, fixed by S97's upper-rung fetch. Recorded so
it is not mistaken for something new.

---

## Instruments built this session

`GuessRecord` gains `failure_altitude` and `verdict_rung`; `RungRecord` gains `match_key` (without it a
reader can see a pin landed in Poland but has nothing to compare it to, which is why S94's finding had
to be worked out by hand). `GameSessionRecord` gains `pin_refusals`.

`read_ladder.py` prints bands **twice** — by the rung the player stood on and by the rung the guess was
voiced at, which are the same table only when nothing ever failed above the player's position — plus a
wrong-country check and a refusal summary. On S94's own records it refuses to answer: *"NOT CHECKED for
10 of 10 games: no `match_key`… these records predate S95."* Reporting "none" there would have been a
clean result on data it cannot read.

**The regression tests were verified by reintroducing the bug**, per S94's rule that a test which
passes on the buggy code is decoration. Reverting the one routing line failed both end-to-end tests
with the S94 signature exactly: `a pin in zz was voiced at TOWN expected:<COUNTRY>` and `599 km in zz
was graded FROZEN — that is the answer country's scale (span 742 km), not the world's`. To make that
possible the fake narrator **echoes its user message**, so the record carries the prompt the model
actually received — asserting on the recorded `verdict_rung` alone would have passed on the buggy code.
