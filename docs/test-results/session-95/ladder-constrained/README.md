# S95 — the constrained ladder batch (10 games, fresh random draw)

Both builds live: the verdict routed on the failure altitude (Build 2) **and** the map constraint
refusing pins outside an established unit (Build 1). Run on the emulator's CPU tier (arm64 host, so
near-native), pulled with `tools/pull_records.sh`, read with `tools/read_ladder.py`.

    python3 tools/read_ladder.py docs/test-results/session-95/ladder-constrained

Read it against its two predecessors in this directory — `ladder-verdict-routed` (Build 2 only) and
`ladder-constrained-contaminated` (**do not cite**, see its README).

## The constraint fires, and the wrong-country verdict is gone

**39 pins refused** across 10 games — 20 at COUNTRY, 19 at REGION. Every one correct.

    Denver (Colorado)      ⊘ Utah, Wyoming, South Dakota, Kansas, Texas,
                             New Mexico, Wyoming, Nebraska        outside REGION
    Sandwich (MA)          ⊘ New Brunswick, Canada                outside COUNTRY
    Vianden (Luxembourg)   ⊘ ×14, see the harness limit below     outside COUNTRY

**8 of 63 scored guesses were in the wrong country, and every one of them was at rung 0** — where the
player has established nothing and any pin on Earth is a legal guess. So **no scored guess this batch
was a below-country wrong-country verdict**: the state S94 found 10 of 25 times is now unreachable
whenever the geocode resolves, rather than merely described correctly.

The verdict routing is still load-bearing underneath it. A pin the geocode cannot place is deliberately
let through (silence is not evidence), and the wording rule is what covers that path.

## The pre-registered question, answered: the game did NOT become trivial

S95's brief registered the risk in advance — *"the tap-fest is gone" and "the game is trivial" look
alike in a playtest and are not the same result.* Against the unconstrained run of the same session:

| | unconstrained | constrained |
|---|---|---|
| guesses/game | min 5 · **median 6** · max 9 | min 5 · **median 6** · max 9 |
| wins | 5/10 | 5/10 |
| earned vs conceded | 5 vs 7 | 6 vs 8 |
| clues served | 25, all TOWN | 25, all TOWN |

Nothing moved. The board narrows without the hunt getting shorter — which is the result the constraint
was supposed to produce and the one it would have been easiest to fake.

Bands still spread, by the rung each guess was **voiced** at:

    COUNTRY  n=25   HOT:2   COLD:3   FROZEN:20
    REGION   n=10   WARM:6  LUKEWARM:3  FROZEN:1
    TOWN     n=28   BULLSEYE:5  HOT:3  WARM:11  LUKEWARM:6  FROZEN:3

## Two findings, neither a bug in the builds

**The harness cannot always find a legal pin — 2 of 10 games ended `GAVE_UP`.** Vianden (Luxembourg,
2,586 km²) and Lijiang both hit the 14-refusal cap. The script aims at a fixed 200/600 km from the
answer and rotates through six bearings before halving, so reaching the inside of an 80 km-wide country
from a 600 km start needs more attempts than the cap allows. **The fix is not a bigger cap: the script's
distances should scale to the established unit** — which is on the rung already, as its bounding box —
because 600 km is not a meaningful guess inside Luxembourg. The game is fine; the auto-player is
measuring at one fixed scale in a game that now has several.

**Overseas territories defeat the country constraint — twice in twenty games.** Norfolk Island here
(country rung = *Australia*, answer ~1,600 km offshore) and Piton de la Fournaise in the unconstrained
run (country rung = *France*, answer in the Indian Ocean). The rule still holds — a pin in mainland
Australia genuinely *is* in Australia — but it constrains nothing useful, and the camera would frame a
box spanning hemispheres. Norfolk Island's three town guesses all resolved to open ocean.

## What this batch cannot show

**The camera.** `pin_refusals` proves the *rule* fired; nothing in a record proves the map actually
zoomed to the unit. Fit-on-advance needs a human on a real game, and it is the half where the
overseas-territory problem does its damage.

**One game in ten resolves no chain at all** — Baku in the contaminated run, `chain: TOWN(Baku)`. The
answer's own geocode failed, so there is no country rung and therefore no constraint. It degrades
safely and it is worth knowing the rate.
