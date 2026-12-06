# S95 kickoff — paste this to start

> ## DONE at S95. Outcome in [`session-95`](../../dev-logs/sessions/session-95-the-narrowed-board.md).
>
> Both builds landed and were read on device. **The Build 1 shape held exactly as specified** —
> bbox→camera, geocode→rule, no point-in-polygon, a refusal costing nothing — and its **open choice
> was settled as `fit`**. Its **pre-registered risk did not land**: median guesses and win rate are
> unchanged against the unconstrained run.
>
> **Two things it could not have anticipated.** *42% of pins resolve to no country at all*, which
> forced the rule separating denying credit from denying the attempt; and the **overseas-territory**
> case (Norfolk Island under *Australia*, Piton de la Fournaise under *France*), which its "the player
> already knows the country, so probing the boundary leaks nothing" reasoning does not cover.
>
> **One line below is now wrong: the town clue moved again, to S97**, because S95's findings earned
> their own session. Live map: [`session-93-the-clue-surface`](../session-93-the-clue-surface.md).
>
> ---
>
> The handoff written at S94-close, **rewritten after the clean ladder batch was read**. That read
> found a game bug and the user's reading of it re-ordered the road: **S95 is the map constraint and
> the verdict fix; the town clue moves to S96.** Session numbering follows the work, as it did at S93.
>
> No separate S95 plan doc, deliberately — the build is Phase 3 of
> [`test-2-ladder-build`](../test-2-ladder-build.md) (`@`-loaded) plus what is specified here.

---

**S95 — narrow the board to the rung you have earned.** S94 built the ladder and it plays; the clean
batch (`docs/test-results/session-94/ladder-clean/`, read it, it has its own README) showed it
routing, conceding, spreading its bands and serving its stub. It also showed Pip telling players they
were "in roughly the right area" about pins in **another country**.

## The finding this session exists to fix

**10 of 25 below-country verdicts went to pins in a different country.**

```
Kazincbarcika (Hungary)   pin in Lesser Poland Voivodeship, Poland
   → "You're a long way off, but still in the right place."
Villa la Angostura (AR)   pin in Los Lagos Region, Chile   → "You're close, but not quite"
Sallandse Heuvelrug (NL)  pin in England, United Kingdom   → a town-rung near-miss
Victoria (BC, Canada)     pin in Washington / Oregon, USA  → "You're near"
```

**Cause.** The rung is monotonic — a later wrong-country guess never demotes you — which is right for
the guess **counter**, because the player keeps their progress. But S94 used the same monotonic rung
for the **verdict's wording** and the **band's scale**, so a pin in Poland is described against the
town rung and measured against Hungary's 305 km span. Two things shared one variable: *the counter
follows the player, the description should follow the guess.*

## Build 1 — narrow the map to the established unit (the user's design)

> *"once the user has landed country / region we narrow the scope of where they can guess to only be
> in the country and zoom into a point where the whole country / region is visible … so if they try to
> put a map pin in Canada having got USA correct it won't work."*

Make the bad state **impossible** rather than correctly described — the move that has already worked
twice in this codebase (`beginGame`, `pull_records.sh`). It is also a far better answer to *does the
ladder read as progress* than a text line: **the board visibly shrinking IS the progress.**

**Two facts make it much cheaper than it sounds, both verified at S94:**

- **Nominatim already returns `boundingbox`** — on the reverse-geocode we fire every guess and
  discard. At `zoom=5` it is the admin-1 unit; the **country** bbox needs a lower zoom, so one extra
  lookup per game at chain-build time, not per guess.
- **The camera has been hoisted since S62** (`CameraState` / `rememberCameraState`, driven by the
  `+/−` buttons). Retargeting it is not architectural work.

**The recommended split — and it matters which half does which job:**

| job | source | why |
|---|---|---|
| **camera** — fit the unit on advance | the **bbox** | approximate is fine, it is a view |
| **rule** — refuse a pin outside | the **geocode we already fire** | exact, and already the source that decides the rung |

**Point-in-polygon is the truly hard constraint and is Track-B scale** — `polygon_geojson` is
megabytes for Canada or Russia, plus on-device PIP and caching. Don't.

**An out-of-unit guess must cost nothing** (don't spend a guess; bounce it with "that's not in
Spain"). Not exploitable: the player already knows the country, earned or revealed, so probing the
boundary leaks nothing they do not have. **And it makes reveal-and-advance materially valuable** —
conceding the country now shrinks the board rather than only informing, which is a better answer to
*is reveal-and-advance fair*.

**Open choice: fit-on-advance vs hard-clamping the pan.** Clamping is more forceful but can feel like
fighting the map, and MapLibre's bounds behaviour needs checking. Fitting is gentler and probably
enough, since the commit-reject catches anyone who pans away.

## Build 2 — the verdict fix, which the constraint does NOT replace

Route the **verdict's wording and the band's span** on *this guess's* failure altitude
(`chain[altitude]`), not the player's current rung (`chain[fromRung]`). Leave the counter monotonic.

**Do it even with the constraint in place**, because the constraint only makes it rare: a pin can sit
inside the bbox and outside the country, and a **failed geocode** (ocean, timeout, 429) must let the
guess through — at which point the wrong-rung verdict fires again.

**One knock-on to plan for:** the band is currently computed *before* the geocode (so the record shows
what the player was shown). Altitude needs the geocode, so the band moves after it. Distance is pure
geometry and can stay synchronous; only the band need be patched in.

## Pre-registered — watch for this, don't discover it late

Constrained country + arrow at every rung + 3 guesses may make the town hunt **trivial** for small
countries. **"The tap-fest is gone" and "the game is trivial" look alike in a playtest and are not the
same result.** Hungary constrained is already near bullseye scale.

Note the balance that falls out for free: 6/10 chains are `COUNTRY→TOWN`, so most games' only
constraint is the country — tight for Hungary, still enormous for Canada. But Canada *earns* a region
rung from P2046, so its tight constraint arrives one rung later. The threshold that decides the region
rung also balances the constraint.

## Two harness limits to fix while you are here

Both are now printed by `read_ladder.py` itself:

- **Earned advances 2, against 12 conceded.** The script's mid-range guesses use fixed bearings
  (`67° × n`), so they seldom land in the answer's own region — Mesa Verde went Arizona, Nevada, Utah,
  never Colorado. **The earned path is the one a real player takes and the batch least exercises.**
  Aim at least one mid-range guess *at* the answer's own admin-1 (the script already peeks the coord).
- **The COUNTRY rung only ever shows COLD/FROZEN**, because the script only guesses far. Its warm end
  is untested — add a near-miss-but-wrong-country guess.

## Then, and only then: S96 takes the town clue

Moved out of this session on S93's own principle — *structure problems invalidate content work done
underneath them*. Halving the search area underneath a tuned clue would invalidate the read. When it
comes: **`BonsaiPrompts` has no clue prompt at all**, the pool is (menu items the opener did not name)
∪ (near-pins it did not name), and the one line to replace is the stub in
`GameSession.serveRungClueIfDue`.

## Standing rules that bite here

- **Best-of-N is a ranker and we only gate failure.** Both attempt counts are 1. A *failure gate* —
  generate one, test it, retry once on a hard failure — is the sanctioned shape.
- **The ladder batch is always a fresh random draw**, no matched replay, by decision (user, S94).
  Read each run independently.
- **Never a bare `rm` on `game-sessions/`** — `tools/pull_records.sh` pulls then clears as one step.
  The two halves got separated once and it destroyed a live 25-minute batch.
- **The opener prompt is settled**; the "run-ons" report was measured and refuted at S94.

## Ends when

A game played on device cannot place a pin outside the unit it has established, the map shows that
unit, and a wrong-country pin — where one still gets through — is described as wrong-country rather
than as a near miss. Read on a fresh ladder batch.

## Available when a session wants it, not scheduled

**Shared-prefix batched decode** in `wend_llama.cpp` — prefill once, `llama_kv_cache_seq_cp` into N
sequences, decode all N per step. Applies to every surface (identical prompts, differing seeds) and is
worth most on the opener, whose **prefill is 82% of wall clock at 2,031 tokens**. It would make a
failure gate with a free retry nearly free. Native work, ~3× KV cache, the S89 `GGML_ABORT` landmine
adjacent. **Its own session.**
