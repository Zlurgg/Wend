# S95 — one human-played game, after the batch (Koror, Palau)

Not part of any batch. Found on the device at session close, timestamped after the constrained run was
pulled; the guess distances (3,133 · 2,216 · 1,017 · 279 · 282 · 6 km) are nothing like the script's
fixed table, so a person played this.

Kept because a single real game turned out to say more about two S96 findings than the batch did.

## It is the extreme case of the bullseye cliff

**Palau is 465 km², so its town-rung span is 21.6 km — smaller than the 25 km bullseye radius itself.**
Every within-rung threshold therefore sits under the bullseye and can never fire:

| band | threshold | vs the 25 km bullseye |
|---|---:|---|
| HOT | 1.1 km | unreachable |
| WARM | 3.2 km | unreachable |
| LUKEWARM | 7.6 km | unreachable |
| COLD | 15.1 km | unreachable |

So the town rung has **two outcomes, not six**: ≤25 km is BULLSEYE, anything else is FROZEN. The game
shows it happening —

    3. TOWN  FROZEN  279km   📍 Sonsorol, Palau
    4. TOWN  FROZEN  282km   📍 Sonsorol, Palau
    5. TOWN  BULLSEYE  6km   📍 Airai, Palau

Two guesses 3 km apart in quality, both told the same thing, and no signal anywhere between 25 km and
the far side of the country. **This is S68's owed *"scale the bullseye by country size"*, and Palau is
the reductio**: the bullseye is not merely wider than WARM here, it is wider than the entire search
space the bands are scaled to.

## It is also weak evidence that the camera works

**Zero pins refused**, despite the player having been given Palau at guess 2 and then placing three
more. Every one landed inside the country — including **Sonsorol**, a Palau state ~600 km southwest of
Koror, which is a hard place to hit by accident on a world map.

That is consistent with the camera having fitted Palau's bounding box on the reveal, but it is not
proof: a player who knows where Palau is would pin inside it anyway. **It does not discharge S96's
first finding** — the camera still needs someone watching the map at the moment a rung is conceded.

## The rest, for completeness

`COUNTRY → TOWN` (465 km² is far below the 2.5M region-rung threshold), country conceded by
reveal-and-advance after three wrong-country guesses, 3 clues served at the town rung, ended
`GUESSED_CORRECTLY` on the last available guess.
