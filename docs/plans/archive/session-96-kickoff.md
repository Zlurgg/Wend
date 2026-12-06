# S96 kickoff — paste this to start

> Written at S95 close. **S96 is a findings session, inserted by the user** — S95's two builds landed
> and hold, but they surfaced enough that the findings earn their own slot, and everything below moves
> down. Live map: [`session-93-the-clue-surface`](../session-93-the-clue-surface.md) → "The session map".
>
> No separate S96 plan doc, deliberately — the findings *are* the plan, and they are below.

---

**S96 — confirm the constraint on a real game, then decide its edges.** S95 narrowed the board and
routed the verdict, and the batches say both work: **39 pins refused**, **0 scored below-country
wrong-country verdicts**, and the pre-registered "is it trivial now?" risk did not land (median 6
guesses and 5/10 wins, unchanged). What is left is the half a record cannot see, and four edges the
batch found by drawing places nobody would have chosen as test cases.

## Do this first: ten minutes, and it gates the rest

**The camera is unverified.** `pin_refusals` proves the *rule* fired 39 times. **Nothing in any record
proves the map ever zoomed.** Fit-on-advance is a `LaunchedEffect(fitBounds)` calling
`camera.animateTo(boundingBox, padding)`, and if it is silently not firing, every other constraint
decision this session is aimed at nothing.

Play one game and **watch the map at the moment a rung is conceded**:

1. Pin somewhere absurd ×3 → reveal-and-advance, country given away.
2. **Watch.** Does the board visibly shrink to fit that country?
3. Pin just over a land border → should bounce with *"I didn't leave X"*, cost no guess, show **no
   distance, band or arrow**.
4. Pin inside, ~15% of √area away → should read WARM, confirming the within-rung scale is live.

**Draw a big country if you can.** A small one will not show you a warm band at all — see finding 4.

There is one game already on disk that hints the camera works
([`post-batch-manual`](../../test-results/session-95/post-batch-manual/README.md) — a human played Palau,
placed three post-reveal pins and had **none** refused, including one ~600 km away in Sonsorol). It is
suggestive and **not proof**: someone who knows where Palau is would pin inside it anyway.

## Finding 1 — overseas territories defeat the country constraint

**Twice in twenty games.** Norfolk Island (country rung = **Australia**, answer ~1,600 km offshore, all
three town guesses in open ocean) and Piton de la Fournaise (country rung = **France**, answer in the
Indian Ocean, its *entire* game on the failed-geocode path).

The **rule** is not wrong — mainland Australia *is* Australia — but it constrains nothing useful, and
the **camera** would frame a box spanning hemispheres. **The obvious fix leaks:** framing the answer's
own island tells the player which island.

Options, none obviously right:
- **Accept the wide view.** Honest, rare, zero work. The rule still excludes 99% of the globe.
- **Cap the framed span** at some multiple of the answer-country's *contiguous* extent.
- **Treat a disjoint or absurdly large bbox as "no usable frame"** and stay on the globe — the same
  safe-degrade `establishedBounds` already does when a box is missing.

## Finding 2 — the auto-player guesses at one fixed scale in a game that now has several

**2 of 10 games ended `GAVE_UP`** at the 14-refusal cap: **Vianden** (Luxembourg, 2,586 km²) and
**Lijiang**. Reaching the inside of an 80 km-wide country from a 600 km start needs more rotate-then-
shrink attempts than the cap allows.

**The fix is not a bigger cap.** Scale the script's mid-range distances to the **established unit**,
whose bounding box is already on the rung (`Rung.bounds`). This is the same lesson that produced
`rungSpanKm` at S94: *a fixed global scale stops meaning anything once the search space is the thing
that varies.* The harness is now the last place in the codebase still using absolute distances.

## Finding 3 — one game in ten resolves no chain at all

Baku: `chain: TOWN(Baku)`. The answer's own reverse-geocode failed, so there is **no country rung,
therefore no constraint, no reveal-and-advance, and no ladder** — the game silently degrades to the
pre-S94 three-guess bullseye hunt. It degrades *safely*, which is exactly why it went unnoticed until
the reader printed chain shapes.

Decide: is a retry warranted (one extra Nominatim call on a path that already has a courtesy delay), or
is 10% acceptable for a bench?

## Finding 4 — the bullseye swallows the warm bands in small countries

The 25 km bullseye is **absolute** by S94's decision (*a fact about the answer, not the search space*)
while the bands below the country are fractions of `sqrt(area)`. A threshold under 25 km can never
fire, so **WARM dies below ~28,000 km² and LUKEWARM below ~5,100 km²**.

| country | span | bands actually reachable below the country |
|---|---:|---|
| United States | 3,135 | all six |
| France | 743 | all six |
| Hungary | 305 | five (no HOT) |
| Slovenia | 142 | four |
| Luxembourg | 51 | three |
| **Palau** | **21.6** | **two — and the span is smaller than the bullseye itself** |

**Palau is the reductio and it was played for real** — two guesses 279 and 282 km apart both read
FROZEN, with no signal anywhere between 25 km and the far side of the country. See
[`post-batch-manual`](../../test-results/session-95/post-batch-manual/README.md).

**This is S68's owed *"scale the bullseye by country size"*, now quantified.** It is a genuine tension
rather than an oversight: the bullseye radius is tied to the answer-coord jitter, so it cannot shrink
freely — decide what the floor actually is before choosing a rule.

## Then S97 takes the town clue

Unchanged from the S95 brief that deferred it. **`BonsaiPrompts` has no clue prompt at all** (S93
audit); the pool is (menu items the opener did not name) ∪ (near-pins it did not name), reachable via
`OpenerInfo.nearPins` and the top-level `namedInOpener`; the one line to replace is the stub in
`GameSession.serveRungClueIfDue`. **One attempt with a failure gate — not best-of-N** (the
`test-2-ladder-build` line that said best-of-3 was corrected at S95 close).

## Standing rules that bit at S95 and will bite again

- **When a harness must correct for a constraint, check which axis the read depends on before choosing
  which one to move.** S95's contaminated batch was internally consistent, plausible, and pointed
  exactly the way its own pre-registration warned. *The false result was more believable than the true
  one.*
- **Denying credit and denying the attempt need different burdens of proof.** `failureAltitude` stops
  where it cannot confirm; `firstKnownOutside` acts only on positive contradiction. **42% of pins
  resolve to no country**, so this is the common case, not an edge.
- **A regression test that passes on the buggy code is decoration** (S94, re-verified S95 by
  reintroducing the routing bug).
- **The ladder batch is always a fresh random draw**, no matched replay (user, S94).
- **Never a bare `rm` on `game-sessions/`** — `tools/pull_records.sh` pulls then clears as one step.

## Do not re-litigate

The opener prompt (settled S92; the run-on report **measured and refuted** at S94) · `ITINERARY_ATTEMPTS
= 1` and `VERDICT_ATTEMPTS = 1` · **point-in-polygon** for the map rule (Track-B scale; and the bbox is
a *camera* input by design — Nominatim's box for the USA contains most of Canada) · **clamped panning**
(fit-on-advance is the decision; clamping is the escalation only if a playtest says the constraint is
illegible) · the simile shape lever · the enumerated ban · the close, the wind bullet, the pin dedup ·
the leak lives in the **menu** · the pin lift is **primacy** · **don't optimise for CPU** · **no
continent rung** until the `IsPartOf` walk.

## Ends when

The camera is confirmed or fixed on a real game, and each of the four findings has a decision written
down — implemented where cheap, deliberately parked where not.
