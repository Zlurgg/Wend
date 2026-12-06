# The planned-day trial (branch `planned-day`, S163→S173) — CLOSED into `main` at S174

> **Closed (S174, merge `0eb8a0b`, arms OFF).** The user kept **no-figure** for `APPLE_DEFAULT`, pending a paired n=12 steer on the default
> itself (it was measured on reach only): S175. **Reach stays OFF** (S167's *no merge* stands). The lessons are in [`lessons.md`](../notes/lessons.md)
> (S163 → S173), the closed questions in [`settled.md`](../notes/settled.md), the open ones in [`carried.md`](../notes/carried.md).

> **A trial, kept off the main docs until its results earn them** (user, S163: *"we are trying out 'if' we can improve in this way …
> before we change any main docs lets see what results we get"*). `main` keeps `APPLE_DEFAULT` unchanged. Apple route only: Bonsai's
> default is frozen and never takes an Apple finding. Small focused sessions with handovers, as usual.

## The goal, in the user's words

*"Pip doing a planned day out describing it, what it did where and how it went — alongside its reactions (as if a person was doing
it) — is better than what we have currently."* Four parts, each a column in every read:

| part | where it stood at S163 |
|---|---|
| **planned** — a day that could really be done | moved by distance + plan (`far` 23 → 13 of 30); **S164 reach: 18 → 11 on a fresh draw, no veto** |
| **what it did where** | held on every arm |
| **how it went** | untouched: no arm asks for it · **S165: asking buys register, not events** (both arms fail); the working beats come from fed hooks |
| **its reactions, as a person** | untouched; rare in every arm · **S165: 1 clear in 180; asking doubles generic-only reactions** |

**And the split that makes it work** (user, S163): *"we can use the famous landmarks for clues · treat clues and other things to see
that don't have to fall into the openers day (they've always been this way they are clues about the country / region / place at those
levels) rather than part of the opener we serve."* The opener is Pip's day and gets only what fits a day there; the far famous
landmarks are clue material.

## What S163 established (the evidence, not to be re-derived)

[`session-163`](../dev-logs/sessions/session-163-the-route-probe-and-the-distance-arm.md), [`session-163-distance-arm`](session-163-distance-arm.md):
- The impossible days are the **near-pins**: median 6.7 km against the menu's ~1 km, named ~64% against ~16%, from feed slots 1–3
  (28 of 51 named stops). The model reads the list top-down.
- **Distance words are the lever; the plan sentence only sharpens it** (plan alone 24, distance 17, both 13).
- Its costs: the far famous landmark dropped (→ this trial moves it to clues), more food stops, more back-and-forth, more recited
  temperatures, and the **leak veto tripped at its line** on distance + plan (4 vs 2, all fed names carrying the country, masked on the page).
- Kept: *Pip did this* — future tense 0 on every arm.
- Arms (OFF, on `main` too): `seeded-default-joined-past-trim-onway-onefigure-{distance,plan,distanceplan}`. Instrument: `tools/route_rows.py`.

## The session sequence (one focused step each; each closes with a handover)

1. **S164 — far pins to the clues.** The opener's pin feed keeps only pins a day there could reach; the far ones go to the clue
   reserve (`splitOpenerPins` holds surplus back today by fame; this holds back by distance). Built OFF on top of distance + plan.
   Kickoff: [`session-164-kickoff`](archive/session-164-kickoff.md).
   **Result:** PASSES, no veto (`far` 18 → 11, flips 7 / 0; wrong place 0 → 2 against a line of +3; 3 of 7 newly pinless openers worse,
   Concord the clear mush). `…-distanceplan-reach` is the current best. [`session-164-reach-arm`](session-164-reach-arm.md) §Result.
2. **S165 — how it went and reactions** ([`session-165-kickoff`](archive/session-165-kickoff.md); bar restated by the user at S164: *read well, tell a story, give clues, not just facts*). First count them in the S163 corpus (an instrument, validated both ways, no batch), then one
   arm. Reactions are CONTENT Pip has (what surprised, pleased or annoyed it, and why), never a voice register to hold (persona =
   appetite, never tone; S2/S4's collapse into one warm diarist). Generic feeling (*"I felt at peace"*) is mush; the target is a
   reaction that is also a clue (*"the queue for the cable car was an hour, so I walked up and was glad"*).
   **Result (S165):** both arms FAIL; clear beats 3 → 3 / 4, generic-only reactions 9 → 16 / 17 (register veto). [`session-165-how-it-went`](session-165-how-it-went.md).
   **S166 (user chose):** point the carry at the fed hooks, not at feelings ([`session-166-kickoff`](archive/session-166-kickoff.md)).
   **Result (S166):** FAILS; clear beats 2 → 4, generic-only reactions 16 → 21 and `stock` 12 → 17 (both veto). Three ask-arms, three
   nulls: how it went is not a prompt lever on this model. [`session-166-hook-arm`](session-166-hook-arm.md).
3. **S167 — compose, then the user plays** ([`session-167-kickoff`](archive/session-167-kickoff.md); the composite is the reach arm alone, since nothing else earned). One arm with everything that earned its place, a fresh batch exported to the page beside
   the control. **The user's read decides** whether the trial merges to `main` and into `APPLE_DEFAULT`.

   **Result (S167):** n=15 paired, served blind as pages A/B. Reach fixes the broken games (wrong district, a loop) at 1.27× length and
   more recitation. The menu is never distance-cut, so a far listing at the top still becomes the day (Boggabilla, 77 km).
   **The user: no merge, stay on the branch.** *"Letting it be unplanned opens up to randomness … it's meant to fit any random
   place."* [`session-167`](../dev-logs/sessions/session-167-reach-played-not-merged.md).
4. **S168 — plan the structured day** ([`session-168-kickoff`](archive/session-168-kickoff.md)). A planning session: a structured plan call
   (stops, order, one fed fact that changed the day) that the code can check, then the write. Output: `structured-day-plan.md`.
   **Result (S168):** [`structured-day-plan`](structured-day-plan.md). Three arms (reach / feed-order / plan-on-feed-order). A plan call
   is a pick from a list (S105b), so **S169 first probes whether Apple picks by slot or by item**, and whether a structured call is
   deterministic on a seed. [`session-168`](../dev-logs/sessions/session-168-the-structured-day-planned.md).
5. **S169 — the position probe and the plan instrument** ([`session-169-kickoff`](archive/session-169-kickoff.md)). No arm is wired until the
   probe is read.
   **Result (S169):** **the order plans the day.** Shuffled, the plan call's items survive 0.75 of 3 (chance 0.58, re-seed band 2.33), and 7 of 12
   shuffled plans are exactly the top three lines; the last slot is never picked. Pre-registered verdict MIXED, the habit the TOP slot (Bonsai's was
   the last). Structured calls are deterministic on content (sorted-key JSON). The fact row measures recitation; pins have no coordinates in the record.
   [`session-169-position-probe`](session-169-position-probe.md), [`session-169`](../dev-logs/sessions/session-169-the-order-plans-the-day.md).
6. **S170 — the user chooses the arm** ([`session-170-kickoff`](archive/session-170-kickoff.md)): feed-order only (recommended), or the plan arm after pin
   coordinates and a better fact row.
   **Chosen (S170): feed-order only.** Built OFF and pre-registered ([`session-170-feed-order`](session-170-feed-order.md)); before any model
   ran, pins in the feed's top 3 fell 20 → 5 of 14 pairs, so the fame veto and the co-op row are the ones to watch.
7. **S171 — the paired n=12 steer, reach vs feed-order** ([`session-171-kickoff`](archive/session-171-kickoff.md)); n≈30 blind if it steers well.
   **Result (S171): feed-order tried, NOT merged; the plan arm stays unbuilt; reach stays the trial's arm.** The n=12 steered (the
   co-op row was redefined by the user as *foothold*, since it had measured a shop's category). The paired n=30
   ([`session-171-feed-order-confirm`](session-171-feed-order-confirm.md)) passed every distance row, with maxkm 2.4 → 1.9 and *planned*
   better 9, worse 1. **Two vetoes tripped:** fame (openers naming a pin 12 → 8) and *interesting day* (worse 11, better 5, on my read).
   Foothold held, 0 vs 0. **The user's blind read couldn't pick a side.** **The user's call:** *"making places more recognisable at the
   potential cost of someone going 'hang on, you can't get from x to y in a day' is the correct call."* So **a recognisable place beats
   a realistic route.** A future arm doesn't buy distance with fame; the only distance failure that vetoes is a beat in the wrong town (S165).

8. **S172 — the carried items, then the close** (user chose, S172). The user's calls on each carried item:
   - **Food stops: the defect is a day built from generics, not food.** A named local place with a local dish fits the story and is a
     clue. A global chain serving global food carries no place, and a day can't be built around such stops: *"the items need to fit the
     narrative."* Count it first in the S171 reach corpus (n=30, no batch, read by eye with no list of chains: [[feedback-ai-driven-choices]]).
     It gets an arm only if the count shows it's frequent.
     **Result (S172): 0 of 30 days are built from generics.** 3 have a chain stop (Rétság, Bonn, Tagbilaran), each beside 3 or more
     place-specific stops. About 10 have a local dish or craft that is itself a clue. **Closed, no arm.**
     [`food-stops-read`](../test-results/session-172/food-stops-read.md).
   - **Loops and illogical routes: accepted, closed.** *A recognisable place beats a realistic route* (S171). The plan arm was never built,
     and S169 showed the model plans by taking the feed's top slots, so routing only ever limited the stops. The only distance veto is a
     beat in the wrong town, and that's now reach's only job. The anchor-vs-menu-centre ruler falls with it.
   - **Recited °C: the one clear fix.** It gets an arm: built OFF on top of reach, a paired steer, then a confirm.
     **First widen the counter.** `\d+\s?°C` missed Rétság's *"one degree"*, so reach reads 3 by eye against the counter's 2. Validate
     the new counter both ways before the baseline.
     **Result (S173):** the counter widened (8 more recitations found over 1,526 openers, none lost; reach 3/30 as by eye). The arm
     `…-reach-nofigure` stops feeding the temperature, and nothing else. **°C 4 → 0 at n≈30 (1 → 0 at n=12), 0 invented, every pre-registered
     veto holds.** Unregistered cost: end frame 8 → 15 of 30, length ×1.18. **User (S173): drop the number, kept for the close** (*"you'd just say
     the weather"*). The end frame is carried as a row to watch. [`session-173-celsius-arm`](session-173-celsius-arm.md).
   - **Leaks: accepted, closed.** They're masked on the page, and the fame left over is good clue material. The player gets no free name
     (*derive, don't hand*).

   **Then the close:** bring the decisions kept from this branch (whichever arm or arm parts earn it), the instruments and the lessons
   into `main`. **After it:** the agentic probe ([`agentic-day-probe`](agentic-day-probe.md)) is planned, then built, on its own branch
   cut from the newly merged `main`. Then `main`'s road resumes at the clue pass ([`web-game-and-site`](web-game-and-site.md) §0.1
   step 2), unless the probe changes what the opener is fed (a clue's slice depends on its opener, S133).

## Rules that bind every step

- Paired n=30 on a fresh draw per comparison; control = the trial's current best arm; pre-register the row the fix could buy its
  win with; the read is the benefit half.
- *Clauses inert one at a time are not inert together* (S153): the composite (S166 or S167) is its own batch.
- **Nothing on this branch edits CLAUDE.md, `settled.md`, `lessons.md` or the default** until the user's read of the composite; findings go to
  this doc, the session records and the pre-registrations.
