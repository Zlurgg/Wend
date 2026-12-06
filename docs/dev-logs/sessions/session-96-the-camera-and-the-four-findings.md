# Session 96 — the camera was pointing at the globe, and the retry was the wrong fix

> S96 is the **findings session** the user inserted at S95 close. S95's two builds landed and hold;
> what it *found* is what needed a session. Kickoff: [`session-96-kickoff`](../../plans/archive/session-96-kickoff.md).
>
> **338 tests green** (was 318 at S95). Every decision below was taken by the user against measured
> evidence; the measurements are on this page.

---

## The headline: the rule and the camera take their inputs from different places

S95 shipped the map constraint as one feature and it is really two. The **rule** — a pin outside an
established unit is refused — reads the geocode's country match, and the S95 batch proved it fired 39
times, all correct. The **camera** — the board narrows to the unit you earned — reads a *bounding box*,
and nothing on disk said whether it had one.

They failed independently, and only one of them was verified.

**Nominatim's country box is unusable as a frame for the countries this corpus draws most.** Probed at
`COUNTRY_ZOOM = 3`, the exact call `ensureChain` makes, for every country in the S95 corpus:

| country | box N–S | box E–W | what the camera framed |
|---|---:|---:|---|
| **United States** | 9,585 km | **35,146 km** (−180…+180) | the globe |
| **France** | 11,269 km | **38,925 km** (−178…+172) | the globe |
| **Australia** | 5,132 km | 9,015 km | a hemisphere |
| China | 4,983 | 5,823 | honest |
| Chile | 4,354 | **3,860** (Easter Island; real E–W ≈ 350 km) | an empty Pacific square |
| Spain | 1,838 | 2,072 (Canaries) | wide |
| Palau | 645 | 443 | honest |
| Hungary · Estonia · Slovenia · Armenia | 162–316 | 248–512 | honest |
| Luxembourg | 82 | 57 | tight |

The USA and France wrap the antimeridian — Alaska and French Polynesia — so their boxes span the whole
longitude range. **Fitting that from a world start is visually identical to the camera never firing.**

**⇒ Finding 1 was not "overseas territories, twice in twenty games". It was the majority case.**
Seven of the ten constrained-batch games (5 US + 2 AU) would have framed a globe or a hemisphere. At
most Vianden would have shown a visibly narrowed board. This is also why the S95 camera could not be
read off the records *or* off a casual play: on the most likely draw, working and broken look the same.

### What the camera is FOR, and the correction that got it right (user)

The camera **re-frames the board to the level of the guess the player just got right**: centre on the
unit — the country, never the guess — and zoom so that **the whole of it is visible**, the zoom
therefore following the unit's size. Same treatment at the region rung for countries that have one.

**And it does not leak, which is the part I had wrong.** I had been protecting against a frame that
told the player too much. There is nothing to protect: they have *just been told* this country or
region, so showing its extent is information they already hold. What a too-tight frame does instead is
worse — it hides legitimate places to pin.

That correction changed the answer. My first pass sized the frame to `1.8 × sqrt(area)` around the
centroid, and a square is the wrong shape for most countries:

| unit | what the sqrt-sized square did |
|---|---|
| Chile | stopped ~1,700 km short of Atacama — a 4,300 km ribbon in an 870 km square |
| Japan | would have cut off Hokkaido and Okinawa |
| **Palau** | **39 km of open sea, ~250 km from Koror — no land in frame at all** |

**⇒ The unit's own bounding box is the frame**, because it is the only thing that *contains* the unit.
The box is rejected only when it is an **artefact rather than a description**: the USA's and France's
run −180…+180 because Alaska and French Polynesia cross the antimeridian, and nothing real is 300°
wide. Australia's 96° and China's 61° are honest descriptions of enormous countries and are kept.

**The degrade ladder:**

1. the unit's box, when it is not a wrap → **the whole unit**
2. its box is a wrap → a `1.8 × sqrt(area)` square around the centroid → **the bulk, and the record
   says so** (`whole_unit: false`)
3. no usable box or span → **centre only** — pan to the unit, leave the zoom alone
4. no country at all → stay on the globe

Measured over the 17 countries in the S95 corpus: **15 frame the whole unit.** The USA falls back and
still contains Denver; France falls back to metropolitan France and **Piton de la Fournaise, on
Réunion, is off screen**.

### The centre still matters, and it beat the alternative on safety

Nominatim returns the matched unit's centroid on the same response — the same "it was on the wire the
whole time" story the box had at S95. Wikidata `P625` agrees closely for big countries but on a small
one it is the capital:

| | Nominatim centroid | Wikidata P625 |
|---|---|---|
| United States | 39.78, −100.45 | 39.83, −98.58 |
| Chile | −31.76, −71.32 (mainland) | −33.00, −71.00 |
| **Palau** | **5.38, 132.91 (~250 km from Koror)** | **7.47, 134.55 — that *is* Koror** |

P625 would have handed the answer over in exactly the countries small enough for it to matter.

The box still goes to MapLibre — `animateTo(boundingBox)` knows the viewport and the padding. The
choice is *which* box, and that decision (`rungFrame`) lives in `Ladder.kt`, not in the composable, so
it is unit-testable without a Compose runtime.

### The residual, named: an overseas answer under a globe-spanning country

**Piton de la Fournaise is the one case left.** Its country rung is France, France's box spans the
planet, so the camera frames metropolitan France and the answer is off screen until the player zooms
out. It is inherent rather than an oversight: **the frame is answer-agnostic by construction**, and
the only way to guarantee the answer is on screen is to consult the answer when choosing the frame —
which is the leak. The rule is unaffected; the pin is still legal.

---

## Finding 4 — the bullseye scales with the country, and its stated premise was stale

**The kickoff's premise was wrong and it mattered.** It carried the radius as "tied to the answer-coord
jitter, so it cannot shrink freely". There is no jitter: `AnchorPicker` sets `jitterRadiusKm = 0.0` and
`WikivoyagePrimaryFetcher` reports `JitteredCoord(anchor.lat, anchor.lng)` — the article's raw `{{geo}}`
point. Nothing tied the radius down. What 25 km actually buys is that the player is asked for the right
*town* and never for a street.

**Adopted:** `bullseyeKm = min(25, max(5, 0.05 × sqrt(area)))` — never wider than the HOT band, never
under 5 km, never over the tuned 25.

| country | span | bullseye | bands reachable below the country |
|---|---:|---:|---|
| United States | 3,135 | 25.0 | all six (unchanged) |
| France | 743 | 25.0 | all six (unchanged) |
| Hungary | 305 | 15.3 | five |
| Luxembourg | 51 | 5.0 | five (was three) |
| **Palau** | **21.6** | **5.0** | **four (was TWO)** |

**The named cost:** the real Palau game's winning 6 km pin becomes a near miss. That is the rule
working — 6 km from Koror is Airai, genuinely the next town over.

### It broke an S95 invariant, and buying it back is the interesting part

S95's scoring path reads the band **twice** per guess — provisionally at the player's rung, then again
at the described altitude once the reverse-geocode lands — and the comment in `resolveGuess` says why
that is safe: *"the only thing it settles synchronously is the BULLSEYE, and that is span-independent
by construction"*.

A bullseye derived from the routed **span** would not be. `rungSpanKm` returns null at the country rung
and `sqrt(area)` below it, so a 20 km pin in Luxembourg would be a **win** against the country rung's
global table and a **miss** against the town rung's 51 km span — and which the player got would depend
on which reading landed first.

So the radius is derived from the **country's area**, which is fixed for the whole game, not from the
per-guess span. `bullseyeRadiusKm(countryAreaKm2)` is computed once in `resolveGuess` and passed to
both readings. Pinned by a test that sweeps every (area, span) pair.

**⇒ Before scaling a constant, check what was resting on its being constant.** The invariant was
free at S95 and is now bought deliberately.

---

## Finding 3 — the retry was the wrong fix, and the probe said so before it was built

Baku resolved to `chain: TOWN(Baku)` — no country rung, therefore no constraint, no
reveal-and-advance and no ladder — in 1 game of 10. The kickoff asked whether a retry was warranted,
and **the recommended option was a retry. It would have bought nothing.**

    zoom  3: address=None
    zoom  5: address=None
    zoom  8: {'city': 'Baku', 'country': 'Azerbaijan', 'country_code': 'az'}
    zoom 10: {'city_district': 'Nərimanov rayonu', 'city': 'Baku', …}

**It is deterministic, not flaky.** Central Baku has no address at the coarse zooms — a coverage hole,
not a network failure — so a second ask at the same zoom fails identically every time. It is a **zoom**
problem.

**Adopted:** re-ask at `FALLBACK_ZOOM = 8` when the coarse lookup returns no address at all. Zoom 8 is
a strict superset of what we read at zoom 5 — Denver still gives `state: Colorado`, Lijiang still
`state: Yunnan` — so nothing about the ladder degrades by going finer.

**The fallback's geometry is dropped, and that is the whole safety argument.** At zoom 8 the matched
unit is the answer's own *town*, so its centroid **is** the answer; taking it as a "country centre"
would frame a few hundred km squarely around the place the player is hunting. The fallback contributes
what unlocks the ladder — the country code and the admin-1 name — and contributes nothing the camera
can point at. **Baku gets its constraint back and stays on the globe.**

**Answer side only.** The guess path keeps its single zoom-5 lookup: it sits on the critical path S95
deliberately moved the geocode onto, 42% of pins land in open water where no zoom helps, and changing
it would move the input S95's batch was measured against ([[feedback-verify-the-control-is-held]]).

---

## Finding 2 — the harness was the last place still using absolute distances

2 of 10 games ended `GAVE_UP` at the 14-refusal cap — Vianden (Luxembourg, 2,586 km²) and Lijiang
(established unit: Yunnan). A 600 km guess cannot land inside an 80 km-wide country however many
bearings you rotate through.

**Adopted:** express the two mid-range guesses as fractions of the **established unit's** span —
`establishedRung(chain, rungIndex).spanKm` — rather than absolute km. The fractions (0.19 / 0.064) are
chosen to *reproduce* 600 km and 200 km at a USA-sized span, so US games — 5 of the S95 batch's 10 —
play exactly the script they played before and the two batches stay comparable on everything but the
thing that changed.

Floored at **twice the bullseye**, because a scripted guess that lands inside the bullseye manufactures
a win, and answering "has the constrained hunt become trivial?" with a manufactured win is precisely
S95's contaminated batch.

`Rung.spanKm` is the unit's **own** width with no camera margin in it — the camera widens it by 1.8,
the script scales to it, and those two want different numbers.

---

## What the records can now say, and the fake that had gone quietly vacuous

`RungRecord` gains `centre_lat` / `centre_lng` / `span_km`, and `GameSessionRecord` gains
`chain_degraded`. `tools/read_ladder.py` reports `CAMERA framed / centre-only / unframed`, flags
degraded chains by name, and prints the per-game bullseye when it has scaled.

It reports **pre-S96 records as UNREAD rather than clean** — the same rule the S95 reader already
applied to `match_key`. Run against the S95 batch it says exactly that, and it correctly finds Baku's
degraded chain in the contaminated run.

**And the batch test's own fake had a fidelity bug that only the fix exposed.** `LadderBatchTest`
modelled each country as a circle **centred on its own answer** — the one shape that cannot produce a
border crossing, because every pin at a given radius is equidistant from the border and bearing never
matters. It did not matter while the script fired fixed 600 km guesses. The moment the script scaled to
the unit, every scaled guess landed inside by construction, the refusal path became unreachable, and
the test that proves the constraint is wired at all **failed with "the constraint never fired"**.

The fake now offsets each country's centre 300 km north of its answer. Real answers sit wherever they
sit — often near a border, which is *why* a mid-range pin crosses out at some bearings and not others.
The rotate-before-shrink correction is exercised again.

**⇒ A fake that is only accurate enough for today's inputs will go vacuous silently when the inputs
change.** It failed loudly here only because a sibling assertion happened to guard against emptiness.

---

## Still owed — the camera check itself

**The on-device check has not been run.** No device was attached this session. What changed is that it
is now both *interpretable* and *cheap to fail*:

- **Draw a country whose frame is honest.** On a US or French game a working camera and a broken one
  looked identical; that is fixed at the source, but the check is still clearest on Hungary, Estonia,
  Slovenia, Armenia, Luxembourg or South Korea.
- **The log line now prints the frame** — centre, span, or "none — stays on the globe" — so a camera
  that did not fire can be told apart from one that had nothing to point at.
- **Every future batch records it**, so this question never again needs a human watching the screen.

Sequence: pin absurdly ×3 → reveal-and-advance → **watch the board narrow** → pin just over a land
border (should bounce, cost nothing, show no distance/band/arrow) → pin ~15% of √area away (should read
WARM).

## Carried

- **An overseas answer under a globe-spanning country is off screen** (Piton de la Fournaise under
  France). Inherent: the frame is answer-agnostic, and consulting the answer to fix it is the leak.
  1 of 17 units in the corpus.
- **The bands still scale to the country, not the region** — S94's known caveat, unchanged here. A town
  hunt inside Texas is scaled to the whole USA. Fixed by the S97 upper-rung fetch that was already
  planned; deliberately not touched, because it would move what every band means mid-arc.
- Everything else on the S95 carried list is untouched.
