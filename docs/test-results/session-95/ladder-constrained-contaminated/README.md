# S95 — the CONTAMINATED constrained batch. Do not cite its numbers.

Kept because it is the evidence for a harness bug, not because it measures anything. The clean re-run
is `../ladder-constrained`.

## What was wrong

The first version of the auto-player's response to a refused pin halved a `reach` multiplier — and
**kept it halved for the rest of the game**. So every refusal dragged all of that game's later guesses
closer to the answer:

| game | refusals | first town guess | intended | outcome |
|---|---|---|---|---|
| Singapore/Chinatown | 4 | **12 km** | 200 km | bullseye, game over in 4 guesses |
| Lenti | 5 | **6 km** | 200 km | bullseye, game over in 4 guesses |
| Pacsa | 3 | 25 km | 200 km | — |

The batch reported **7 wins / 3 losses** and a **median of 5 guesses** against the unconstrained run's
5/5 and median 6, which reads as "the constrained game is easier and shorter" — the exact
pre-registered risk the run existed to test. It was manufactured by the harness.

## The lesson, which is not "reset the variable"

The correction chose the wrong dial. **The script's DISTANCES are the experiment** — they are what
spreads the within-rung bands and what "has the town hunt become trivial?" is measured in. The
**bearing is arbitrary**. Shrinking destroyed the measurement to fix a targeting problem that rotating
solves.

So the fixed script rotates through six bearings at the intended distance first, and only halves when
every bearing has been refused — at which point the unit genuinely is smaller than the guess (Singapore
is 719 km²) and shrinking is the honest reading rather than a shortcut. Both dials reset per guess.

**The general form: when a harness has to correct for a constraint, check which axis the read depends
on before choosing which one to move.** A correction on the measured axis produces a clean-looking
batch that answers the question wrongly, and nothing downstream can detect it — the S95 numbers were
internally consistent, plausible, and pointed exactly the way the pre-registration warned they might.

## What is still true here

The refusals themselves are real and correctly attributed (22 across 10 games, 17 COUNTRY / 5 REGION),
and the wrong-country scoring result holds. Only the *outcome* statistics — win rate, guesses per game,
earned-vs-conceded, and every band below the country rung — are contaminated.
