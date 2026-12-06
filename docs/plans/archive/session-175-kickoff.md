# S175 kickoff: the no-figure steer on `APPLE_DEFAULT` (on `main`)

> Last session: [`session-174`](../dev-logs/sessions/session-174-the-trial-closes-into-main.md) — the trial closed into `main` (`0eb8a0b`), arms OFF.
> The user's call (S174): **no-figure reaches `APPLE_DEFAULT`, reach does not** — once it is measured on the default itself.

## Why a steer, not a flip

No-figure was concluded on **reach's** base (`…-distanceplan-reach-nofigure` vs reach: °C 4 → 0 at n≈30, every veto held), and its one
unregistered cost, the stock end frame **8 → 15 of 30**, came on that base too, under distance + plan wording the default does not carry.
*Matched on one axis is not matched.* The BENEFIT half is concluded (the mechanism is the fed figure, and the default feeds it beside the
same "not recited" line); this run checks the COST half on the default, which *can ship on one well-exercised run* (S106).

## The steps

1. **Build it OFF.** A new `OpenerRail` = the default's `V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE` plus `weatherNoFigure = true`,
   and nothing else. Arm `seeded-default-joined-past-trim-onway-onefigure-nofigure`, **derived from `APPLE_DEFAULT`** so it cannot drift
   (S111 → S125); check first that the `…-onefigure` bench name resolves to rails equal to `APPLE_DEFAULT`, or the control is not the default.
   Tests: only the rail differs from the default; `LiveFactsEdgeTest` already pins *only the bullet moves*. Bonsai untouched (S162).
   Then `tools/test_totals.py`.
2. **Pre-register** in `docs/plans/session-175-default-nofigure.md`, copying S173's rows ([`session-173-celsius-arm`](session-173-celsius-arm.md)
   §Rows), **plus the end frame as a VETO** this time (*pre-register the close on every opener arm*, S173): S162's between-arm spread was 9–16
   of 30, so set the n=12 line before the batch, and read `stock` (`day_beats.py`) beside it. °C is read-only at n=12 (~1 expected on the control).
3. **Run** paired n=12 on a fresh draw: control `wend-gen --n 12 --arm …-onefigure`, the arm replaying its `ab-anchors.json` with
   `itinerary-context.json` copied in. `fm-writer --info` first (26B131 last; a macOS update is a model change). **Wiring 12/12**: the
   `user_message` differs only by `- N°C now`. Short of 12 → delete and re-run both.
4. **Read** the rows, then by eye. **If no veto trips, the user decides the flip**: `APPLE_DEFAULT` takes the new rail, the `ArmRailsTest`
   assertion *"no default drops the figure"* is turned round, tests, totals, and `settled.md`'s no-figure line loses *pending*.
   If the end frame trips, the n≈30 decides, not the steer.

## After it

The agentic probe: plan it in its own session ([`agentic-day-probe`](agentic-day-probe.md)), on a branch cut from `main`. Then the clue pass
([`web-game-and-site`](web-game-and-site.md) §0.1).
