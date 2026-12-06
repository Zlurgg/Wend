# S95 — the verdict-routed ladder batch (10 games, fresh random draw)

Build 2 only: the verdict's wording and the band's span routed on **this guess's** failure altitude,
with the guess counter left monotonic. The map constraint was **not** in this build — which is what
makes it the baseline the constrained run is read against.

    python3 tools/read_ladder.py docs/test-results/session-95/ladder-verdict-routed

## The S94 finding is closed

**15 wrong-country pins, 15 voiced at COUNTRY, 0 misdescribed** — against S94's 10 of 25 misdescribed.
**16 of 61 guesses had `altitude < rung`**, i.e. failed above where the player was standing; every one
of those was described at the wrong altitude under S94.

Las Vegas is the whole change in one game — same player rung, three different verdict altitudes
according to where the pin actually was:

    5. REGION  WARM     199km  EARNED → rung 2   📍 Nevada, United States      ↑TOWN
    6. TOWN    LUKEWARM 600km  spent 1/3         📍 Utah, United States        ↑REGION
    7. TOWN    WARM     200km  spent 2/3         📍 Arizona, United States     ↑REGION
    8. TOWN    LUKEWARM 600km  OUT OF GUESSES    📍 Baja California, Mexico    ↑COUNTRY

**Dilijan is the case the bug hurt most.** Armenia is 29,743 km², so its town-rung span was 172 km:
under S94 a pin 200 km away in Turkey scored FROZEN *within Armenia* and was told "about as far from me
as you could get and still be close by". All three of its below-country pins were in Turkey or Georgia;
all three now read WARM at world scale with "the guess is the wrong country".

## The measurement that changed the design

**26 of 61 guesses (42%) resolved to no country at all.** Routing those on failure altitude would have
told 42% of the batch "the guess is the wrong country" on no evidence — a pin 12,000 km from a random
anchor usually lands in water. Piton de la Fournaise ran its *entire* game on that path, because
Réunion is ~70 km across.

That is why the description drops to a coarser rung **only on positive evidence** and otherwise speaks
from the player's own rung. Denying credit (`failureAltitude`) and denying the attempt are different
acts and carry different burdens of proof.

## The harness limits from S94, both fixed here

**Earned advances 5 vs 7 conceded** (S94: 2 vs 12), after half the games were switched to earn the
ladder with a near guess rather than concede it.

**The COUNTRY rung's warm end finally appears** — `HOT:3 WARM:4 LUKEWARM:1` in the voiced-at table,
against S94's COLD/FROZEN only. It came from the **routing**, not the script: any wrong-country pin is
now voiced at COUNTRY on the global table, so an ordinary mid-range guess supplies a warm country-rung
reading whenever it crosses a border. San Pedro de Atacama's 119 km pin crossed into Bolivia and
scored `COUNTRY HOT 119km` — the near-miss-but-wrong-country case S94 could not produce at all.
