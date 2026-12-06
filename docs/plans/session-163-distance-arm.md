# S163 — the planned day: distance words and a plan sentence (pre-registration)

> The user read S162's 15 default games (*"overall much improved"*) and asked for the opener to read as a day **planned** for the
> place, *"more than just randomly talk"*, without losing *Pip did this*. The route probe
> ([`session-163`](../dev-logs/sessions/session-163-the-route-probe-and-the-distance-arm.md) §3) found the impossible days are the
> **near-pins** (median 6.7 km against the menu's ~1 km), taken because they sit in feed slots 1–3 (28 of 51 named stops), and that the
> model has **nothing to plan with**. Option 1, as the user chose it: **tell the model how far each place is, in words, and ask for a
> day it could really do.** Apple route only; Bonsai's default is untouched.

## The arms: the Apple default's bench twin, plus one part or both

| arm | `--arm` | the change |
|---|---|---|
| **control** | `seeded-default-joined-past-trim-onway-onefigure` | `APPLE_DEFAULT`'s opener, seeded |
| **distance** | `…-onefigure-distance` | every fed line with coordinates gets its distance from the anchor after its name: `(close by)` ≤ 2 km, `(further out)` ≤ 6 km, `(a long way out)` beyond. Pins use their recorded `km`; listings use haversine on their lat/lng; a listing with none is fed untagged |
| **plan** | `…-onefigure-plan` | the task gains *"Plan a day you could really do: stops close enough to get between."* after *"rather than a list of places."*; no distances |
| **distance + plan** | `…-onefigure-distanceplan` | both: option 1 as chosen |

**Why three arms, not one:** an arm that changes the information *and* the ask cannot say which did the work (S91). If distance alone
moves the row, the plan sentence is not earned (*only use a rule if we need it*). **Why words:** a precise figure in a fed block gets
recited wherever it sits (S77 → S123). **Why no transport mode:** *"a bus ride"* is false on an island and an invitation to invent one.

**Not built:** a hidden plan stage (a second call, and the model picks from a list by position, S105); dropping or capping far pins in
code (it buys routes with fame: the pins tripled landmark naming, S88, and *prefer leaks to mush*); reordering the feed (S88's pin lift
*is* primacy). Each is the fallback if this arm fails a veto.

**Known limit:** distance is from the **anchor**, the same point the pins' `km` is from. On district anchors the menu can sit off it (S162:
San Francisco/Golden Gate's menu median 4.4 km, Boston/Dorchester's food 5 km), so a whole menu can read *further out*. The model still
gets the relative order; the pins carry no coordinates, so a menu-centred ruler would need a fetch change. A pin whose WDQS distance
was missing is recorded at 0.0 km and would be tagged *close by*: 9 of 2,450 recorded pins (0.4%), some genuinely on the anchor. A name
already ending in a parenthetical gets a second one (*San Gervasio (Maya site) (close by)*).

## The run

- `fm-writer --info` first; a different build than 26B131 is a model change (S132).
- **Control:** a fresh `wend-gen --n 30` draw on the control arm. **Each arm** replays its `ab-anchors.json` with its
  `itinerary-context.json` copied in (the arm changes no fetch, so the freeze holds the comparison, S122).
  Out: `docs/test-results/session-163/plan/{control,distance,plan,distanceplan}/`. ~28 min per arm, ~2 h, under `caffeinate`, no `set -e`.
- Then `post_batch_check.py` per arm, `tools/route_rows.py control distance plan distanceplan --show`, `tools/play_fix_rows.py` (close,
  bearing, temperature) and `story_rows.py`.

## Before any row: wiring and the control

1. **Diff the recorded prompts, 30/30 per arm.** System identical to control and seed identical on every game. **distance:** `user_message`
   with the three tags removed equals control's, and at least one tag on every game that has a coordinate. **plan:** the task differs by
   exactly the one sentence, the feed is identical. **distance + plan:** both.
2. **The control lands in band** — S162's fixes control on `route_rows.py`: `far` 24/30, `maxkm` median 11.3, pins named 45/73, `top3` 57/117,
   `named` median 4, `tense` 0, `timetable` 1, `recite` 0, words median 130; `ends_clean` ≥ 29/30, 0 runaways. Outside it, find the
   moving input first.

## The instrument

`tools/route_rows.py`, built off the probe and **validated before the batch, both ways**: on S162's 15 default games it reproduces the
probe exactly (`far` 9, `top3` 28/51, pins 14/25) and on S162's fixes control it reads `far` 24/30; on planted sentences *"I planned to"*,
*"I wanted to"*, *"I was going to"*, *"I would"*, *"I'll"* (both apostrophes) count as tense and *"I walked"*, *"The planned route"*, *"He would
sing"* do not; *"First,"*, *"Next"*, *"Finally,"*, *"After that"* count as timetable and *"Then I turned"*, *"At first light"*, *"I finally sat"*
do not; *"close by"*, *"further out"*, *"a long way out"* count as recited and *"close to"*, *"further on"*, *"a long way down"* do not. Its
docstring lists what it misses: naming is a literal floor, distance is from the anchor, untagged items can never be far.
**A fresh-agent review** then found naming over-counted nested names (`Garfield Park` inside `Garfield Park Conservatory`, 16 pairs in
45 records), `maxkm` scored a no-distance opener as 0, and an unpaired run printed *0 flips*; all three fixed and re-validated before
any batch (the control band above is the re-validated one).

**Written in the same sitting as the arm** (S103: *a fix and its instrument written in one sitting means nothing independent read the
instrument*). Its primary row keys on the recorded `km` and coordinates, not on the arm's tags, and its threshold (5 km) is not a band
edge the arm feeds (2 and 6), so it does not count the arm obeying its own label. The read is the independent half.

## The rows, thresholds fixed now

| | moves (the row it is for) | adopt if | veto (the row it could buy its win with) |
|---|---|---|---|
| every arm | `far` (openers naming an item > 5 km out) | `far` ≤ control − **6** of 30, **or** far flips ctl-only ≥ 6 and arm-only ≤ 1 | **mush:** pins named falls below **half** the control's *and* the read finds the landmark gone (the fame the pins carry is the game; S88, *prefer leaks to mush*) · **thin:** `named` median ≤ control − 2, or the read finds a 3-statement opener (S153 veto) on ≥ 3 more anchors · `ends_clean` < 29, runaways or looping ≥ 2 where the control has none · words median ≥ control × 1.25 · leaks ≥ control + 2 |
| distance, distance + plan | — | — | **recite:** the tag words in ≥ **3** openers (read each hit: *close by* is ordinary English) |
| plan, distance + plan | — | — | **tense:** ≥ **3** openers with a plan on the page (*"I planned to"*, read each hit), the user's *Pip did this* · **timetable:** ≥ control + **3** openers |

**n=30 limits:** the control's `far` base is ~24/30, so a drop of 6 is a clear move; a null is "the information did not change the
choice". **The read is the benefit half**, and the user's question is not on any counter: *does the day read as planned, does it still
read as something Pip did, and is there more of a lead-in.* Read the four arms' openers side by side on the same anchors.

**Added before any arm's opener was read** (control landed and was counted on `route_rows.py` only; no opener text read): the user
floated a fuller opener mid-batch, **as a trial kept separate from the main docs** (*"we are trying out 'if' we can improve in this way
… before we change any main docs lets see what results we get"*): *"Pip doing a planned day out describing it, what it did where and how it went — alongside its reactions
(as if a person was doing it) — is better than what we have currently"*, and called it *"quite a big shift"*. So the read scores each
opener on those four: **planned**, **what it did where**, **how it went**, **reactions**. This batch only varies the first; the other
three are read for **does no harm** here (the plan sentence must not turn the day into logistics and squeeze out what happened and how
Pip felt), and they set up the next arm.

**If more than one arm passes:** the cheapest passing arm wins (distance needs no instruction). distance + plan is adopted over distance only
if the read finds the planned day is *better*, not just walkable. **Into `APPLE_DEFAULT` only on the user's read** of a fresh batch
on it (the S162 pattern: confirm by play).

## Result (n=30): distance PASSES; distance + plan moves the row most but trips the leak veto; plan alone is a null

**Run:** `50531b4`, host 26B131, under `caffeinate`. Control 14:07 → 14:36 (fresh draw), distance → 15:04, plan → 15:31, distance + plan
→ 15:58. **30/30 on every arm.** Records in `docs/test-results/session-163/plan/` (local).

**Wiring: exact.** Every arm's `user_message`, with its change removed (the tags stripped; the plan sentence removed), equals the
control's: **30/30 · 30/30 · 30/30**; every distance game carried at least one tag (30/30); system prompt and first seed identical on
every game. **Control: in band** — `far` 23 (24), `maxkm` 11.4, `named` median 4, `tense` 0, `timetable` 1, `ends_clean` 30/30, 0
runaways; pins 38/69 and words median 119 a little under S162's, a fresh draw.

| arm | far >5 km | far >6 km | far flips (ctl-only, arm-only) | maxkm med | pins named | named med | leaks | words med | °C | end frame | tense / timetable / recite |
|---|---|---|---|---|---|---|---|---|---|---|---|
| control | 23 | 20 | — | 11.4 | 38/69 | 4 | 2 | 119 | 2 | 9 | 0 / 1 / 0 |
| distance | **17** | 16 | 8, 2 | 8.8 | 29/69 | 4 | 3 | 130 | 1 | 13 | 0 / 0 / 1 |
| plan | 24 | 22 | 2, 3 | 10.8 | 34/69 | 4 | 3 | 144 | 3 | 11 | 0 / 1 / 1 |
| distance + plan | **13** | 12 | **11, 1** | **4.8** | 27/69 | 4 | **4** | 143 | 5 | 13 | 0 / 0 / 0 |

- **distance: PASSES** on the first criterion (17 ≤ 23 − 6). No veto: pins 29 ≥ half of 38; `named` level; words < 149; leaks control + 1.
- **plan: NULL.** Asking for a plannable day with nothing to plan with moves nothing (24), and the openers run longer (one Hong Kong
  plan opener is a ~400-word tour of six places).
- **distance + plan: the row's biggest move and a VETO as written.** `far` 23 → 13, flips 11 to 1, the median furthest stop 11.4 →
  4.8 km. **The leak veto fires at exactly its line** (4 = control + 2): *Guyana National Museum*, *Acuario Nacional de Cuba* (in every
  arm), *National Museum of Bosnia and Herzegovina*, *Finnish Statue of Liberty*. All four are fed place NAMES carrying the country,
  covered on the page by `maskAnswerTerms` (*a handed name swallows the forbidden phrase*, S106 → S125). The mechanism is plausible —
  the local listings near a capital's centre are the national museums — but the veto was set before the batch and is reported tripped.
- **The plan sentence does work only WITH the distances:** alone 24, with tags 13 against tags alone 17. The information is the
  lever; the ask sharpens it.

**The read** (all 120 openers side by side, against the four parts of the trial):
- **Planned — yes, with distances.** The day stays in one place: Bangkok's control went cabaret → Dusit Zoo → temple, distance + plan
  stays Lumphini → Ren → Bang Rak Market; Kristiansand stays on the seafront; Vaasa and Encs stay in town. **Costs seen:** the
  famous far landmark is often the thing dropped (Kristiansand's *Karlsruhe*, Sarajevo's *Igman* for the national museum, Pine City's
  state forest for a scrapbook shop, a garage bar and a Mexican grill: mush); **more food and drink stops** (food is fed and local,
  so it is *close by*: Havana becomes a bar and a paladar, Rome adds *"I ate at Alfredo e Ada"*); **more back-and-forth** (*"returned to
  the cathedral"*, Guanajuato, San Ignacio, Quy Nhon), the plan showing as loops; recited temperatures up (*"the air felt like -1°C"*,
  *"four degrees"*).
- **What it did where — held** on every arm.
- **How it went, and reactions — not moved by any arm**, as expected: nothing here asks for them. Reasons appear more with the plan
  (*"because the fog clung to the lake"*, *"not because I had to"*), sometimes nonsense (*"because the river rose fast, and I needed to
  be near the bank"*); a felt reaction is rare in all four (*"the rain still fell, but I was dry"*, *"something I hadn't seen in years"*).
- **Pip did this — held.** `tense` 0 on every arm; no plan reached the page as a plan.
- **Distance alone, two oddities:** Snowdonia's opener loops on *"the drizzle kept falling"*; Yakutsk's echoes a name as a tag
  (*"—Permafrost Kingdom."* ×3).

**Not adopted into anything.** By the pre-registration the cheapest passing arm is distance; distance + plan reads more planned but
trips its own veto. **Both are a trial (user: *"we are trying out 'if' we can improve in this way"*), so nothing moves into
`APPLE_DEFAULT` or a main doc.** The open questions for the trial: whether the fame loss is the price of a plannable day, and
the half of the premise no arm touched yet — how it went and Pip's reactions.
