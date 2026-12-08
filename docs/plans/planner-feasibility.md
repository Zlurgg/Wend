# Planner feasibility: is there an app beside the game? (proposed 2026-12-08, during S183; **parked until after S185**)

> **Status: a question, not a pivot.** Raised by the user at S183. Nothing here is built, and nothing in
> S183–S185 changes because of it. It re-opens after the agentic probe's evidence is in (the paired n=12 at S184,
> the coverage probe at S185), because that evidence is what this evaluation reads. It sits with the other parked
> app shapes ([`README`](README.md), *Parked*), and like them it re-opens only if a read earns it.

## 1. The idea (user, S183)

The user drops a pin, which could be where they actually are. The agentic planner lays out a day out from there,
**aware of the local time**: asking at 1pm gives a different day from asking at 9am. The day has to be **actually
doable**: the places are real, open when you'd arrive, and joined by transport that works. That would be a
product for a user, not a game. It would be iOS-only, because it needs Apple's on-device model.

## 2. What changes from the game: the bar flips

The game tolerates what a planner cannot:

| | game (now) | planner |
|---|---|---|
| invented stop / event | accepted flavour ([[feedback-let-the-model-speculate]]) | **failure** |
| route realism | recognisable beats realistic ([[feedback-recognisable-beats-realistic-route]]) | **failure** if a leg cannot be made |
| laundering (research makes an invented fact look sourced) | a provenance row | **the main way it fails** |
| time of day | absent | an input, and every stop must be open when you'd arrive |
| hit rate ~73% of paid searches feed a stop (S181) | enough | a quarter of searches wasted is cost, not a defect |
| the cap is text, not a stop (1 of 64 plans ran 63 calls past it, S181) | a carried note | a cost and latency defect on a user's phone |

So the probe's numbers transfer as **hypotheses**, not results: no game metric measures "doable".

## 3. The data source: Tavily cannot ship

The probe searches with the user's own Tavily key. A shipped app has three options:

1. **A backend paying for search:** a running cost for every user; breaks the no-spending stance.
2. **Users bring their own key:** not a consumer app.
3. **Apple's own stack (lead candidate):** MapKit local search (places near a point, by category), MapKit
   directions (travel times between legs), plus Wikipedia (the game already uses it, with its courtesy delay).
   Free, on-device or Apple-served, no key, and the app is iOS-only anyway.

**Unverified, check first (web-check current docs, [[feedback-verify-current-standards]]):** whether MapKit
exposes **opening hours** for a place, and whether **transit** directions return steps or only an ETA. If
neither is available, "doable" falls back to walking/driving times and "probably open", and that weaker claim
is part of the answer.

## 4. The evaluation: most of "doable" is checkable by code

The model plans and the code checks: geometry decides, the model narrates ([[e2b-voice-not-referee]]). For
a pin `p` and a local time `t`, each plan is scored on:

| row | check | needs |
|---|---|---|
| **exists** | every stop resolves to a real place (MapKit / OSM / Wikipedia hit) | a resolver |
| **near** | every stop lies within the band of `p` | Haversine |
| **open** | each stop is open at its planned arrival time | hours data (§3) |
| **legs fit** | travel time between consecutive stops ≤ the gap the plan allows | a directions API |
| **time-aware** | the same pin at 9am and 1pm gives days that differ and both start after `t` | two runs per pin |
| **no laundering** | a stop the research did not find is not presented as found | the §1d provenance check |
| **cost** | tool calls and wall time per plan, on device | the run record |

None of these needs a human reader, so a small n gives sharp numbers. Fresh anchors, paired within (the
standing method), and the anchors drawn where people live, not over the whole map.

**Pre-register before any run:** what fraction of plans must clear *exists + near + legs fit* for this to be worth
a build, and what counts as "don't bother yet".

## 5. The answer it can give

- **Worth a build:** the on-device planner clears the rows above on Apple's own data, at a cost a phone can
  carry. The product is then a separate clean build ([[feedback-session-separation]]), seeded from this.
- **Don't bother yet:** it fails on *exists* or *legs fit*, and the record says why (model, data, or cost), and
  which of those a bigger model or a richer free source would fix.
- **Either way, the competition question:** Google Maps and general chatbots already plan itineraries with
  far larger models and live data. The only distinct angle is **on-device, private, free**. The evaluation
  should say whether that difference is enough, not only whether the thing works.

## 6. Inputs it will read (from the agentic probe)

- [`agentic-day-probe`](agentic-day-probe.md) §1d (provenance, laundering), §1h (hit rate, activity score).
- S184's paired n=12: does planning-by-tool beat the fed default at all.
- S185's coverage probe: where in the world the tools find enough to plan a day (hit rate × activity).
- **S183 additions:** `wend-gen stop-distance` (the *exists* and *near* rows at Nominatim precision, built as a game row:
  [`agentic-day-probe`](agentic-day-probe.md) §1j). The user's game-side reason for the same MapKit check: if the agentic arm works,
  Wikipedia leaves the agentic game entirely and map pins come another way, so one town can give several days out in different parts.
