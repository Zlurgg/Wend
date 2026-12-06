# S94 — the clean ladder batch (10 games, fresh random draw)

The first read of anything below the opener. Run on the fixed build after `beginGame` closed the
per-game reset bug; pulled with `tools/pull_records.sh`, read with `tools/read_ladder.py`.

    python3 tools/read_ladder.py docs/test-results/session-94/ladder-clean

## The reset fix held

10/10 chains resolved, each its own. **min 5 guesses/game, median 6** (the broken run's median was 1).
Both endings present by design — odd games bullseye, even games run out: 5 `GUESSED_CORRECTLY`,
5 `OUT_OF_GUESSES`. 25 clues served, **all at TOWN**, none at an upper rung, capped at 3 per rung.

Chain shapes `COUNTRY→TOWN ×6`, `COUNTRY→REGION→TOWN ×4` — P2046 picking Canada (9.98M), the USA
(9.83M) and Argentina (2.78M) out of ten random places, from data rather than a table.

Within-rung bands spread as designed: `REGION` WARM:7 LUKEWARM:2 COLD:1 · `TOWN` BULLSEYE:5 WARM:3
LUKEWARM:5 COLD:5 FROZEN:7.

## The finding: a below-country verdict for a pin in another country, 10 of 25

    Kazincbarcika (Hungary)    pin in Lesser Poland Voivodeship, Poland
       -> "You're a long way off, but still in the right place."
    Sallandse Heuvelrug (NL)   pin in England, United Kingdom       -> town-rung near-miss
    Villa la Angostura (AR)    pin in Los Lagos Region, Chile       -> "You're close, but not quite"
    Victoria (BC, Canada)      pin in Washington / Oregon, USA      -> "You're near"

The rung is monotonic — a later wrong-country guess never demotes you — which is right for the guess
COUNTER but was also used for the verdict's wording and the band's scale. So a wrong-country pin is
told it is "in roughly the right area" and measured against Hungary's 305 km span.

Two things shared one variable and should not: the **counter** follows the player's progress
(monotonic); the **verdict wording and band span** should follow *this guess's* failure altitude.

## Two harness limits, now printed by the reader itself

- **Earned advances: 2, against 12 conceded rungs.** The script's mid-range guesses use fixed
  bearings, so they seldom land in the answer's own region — Mesa Verde's three region-rung guesses
  went Arizona, Nevada, Utah, never Colorado. **The earned path is the one a player takes, and this
  batch barely exercises it.**
- **The COUNTRY rung only ever shows COLD/FROZEN**, because the script only guesses far (12,000 /
  8,000 / 3,000 km). Its warm end is untested.

A reader bug was fixed mid-read: three spent at the **last** rung is the game ending, not
reveal-and-advance. Conflating them had inflated the reveal count 17 → 12, by exactly the number of
`OUT_OF_GUESSES` games.
