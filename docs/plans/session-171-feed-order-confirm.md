# S171 — the feed-order confirm, paired n≈30 (pre-registration; branch `planned-day`)

> The n=12 steer: [`session-170-feed-order`](session-170-feed-order.md) §Result. It steered toward feed-order on every primary row, and
> the one tripped veto measured the wrong thing. **This batch concludes, and the user reads it blind.** Nothing touches the main docs,
> `APPLE_DEFAULT` or Bonsai's route.

## The arms and the run

The arms are unchanged from S170: control `seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach`, and the same with `-feedorder`.
**It's a fresh draw** (`--n 30`), never the S171 n=12 anchors. Feed-order replays control's `ab-anchors.json` with `itinerary-context.json`
copied in. The commands are S170's handover step 3 with `--n 30`, out to `docs/test-results/session-171/confirm/{control,feedorder}/`.
`fm-writer --info` must say `26B131`. **An arm short of 30 means deleting the folder and re-running both.** Wiring check first, as S170.

## The opener's job, stated by the user (S171): the bar for every read row

> *"An interesting sounding day out in a mystery place that leaves the user with clues as to where the model went, enabling them to start
> guessing. Then with more clues narrow down the location."* A day of *"I went to the Louvre, and after got a coffee at a cafe"*, where the
> cafe is a generic-sounding chain, **is fine**.

- **A generic stop is seasoning, not a defect.** A day fails only when there is nothing in it to start guessing from, or when the generic
  stops ARE the day.
- **Nothing is hardcoded as an exception: no list of chains, categories or shop types**, in the code or in the rubric. The reader judges each
  day as a player would ([[feedback-ai-driven-choices]], [[feedback-watch-creeping-curation]]).
- **The rubric doesn't try to cover every case** (*"we aren't meant to account for all possibilities"*). Judge each day as a whole. An
  odd day the rubric can't place is noted, and it doesn't grow a new rule (*do not tune the edge cases*, user S105).
- **Narrowing is the clues' job**, not the opener's, so the opener rows ask only whether the player can *start*.

## Rows (S170's, fixed before the batch; one replaced)

**Primary (unchanged):** `maxkm` median ≤ control's and lower on more pairs than higher · `far` ≤ control's with flips ctl-only ≥ arm-only
· the read's *planned* column better on more pairs than worse · `top3` read only.

**The co-op row is replaced by two read rows, both judged on the whole day:**

| row | question per opener | veto if |
|---|---|---|
| **foothold** | does the day name or describe at least one thing a player could start guessing from? | footholdless openers ≥ control + 3 |
| **interesting day** | does it read as an interesting day out, or is it carried by generic stops? (paired, side by side) | worse on more pairs than better, by ≥ 3 |

**The other vetoes are unchanged from S170:** fame (openers naming ≥ 1 fed pin ≤ control − 3), thin/mush, length, recitation, went beats,
leak/wrong town, health.

**Two readers, kept apart.** The user plays blind pages A/B (S167's method: `export_web_game.py`, the arm shuffled per day with
`SystemRandom`, the key in `play-key.json`, no read from me before the user's). My read is separate and unblinded, and it's written down before
the key is opened. Where we disagree, quote both (S118: two reads of one batch disagree on ~2 in 12).

**What this can't say:** it's still one draw, and the sort is measured against reach, not the plan arm.

## Result (S171, 2026-11-27): feed-order is not merged

**The run.** 30 of 30 per arm, `26B131`. **Wiring: clean, 30 of 30.** Only `feed_order` differs. The order didn't move on 2 pairs
(Bendemeer, New York City), which have identical openers. Pages A/B were served blind and shuffled per day (`play/play-key.json`). The
counters were held until the user had read.

| row | control | feed-order | |
|---|---|---|---|
| `maxkm` median | 2.4 | 1.9 | ✅ lower 12, higher 9 |
| `far` | 6 | 4 | ✅ flips: ctl-only 4, arm-only 2 |
| *planned* (my read) | | better 9, worse 1 | ✅ |
| `top3` (read only) | 46/119 | 59/122 | the model reads top-down |
| **fame: openers naming ≥ 1 fed pin** | **12** | **8** | **⚠ veto** (pins named 20/42 → 11/42) |
| **foothold: footholdless openers** | 0 | 0 | holds |
| **interesting day** (my read) | | **worse 11 (9 clear), better 5 (3 clear), tie 14** | **⚠ veto** |
| `named` median · words median | 4.0 · 140 | 4.0 · 145 | holds |
| recite · timetable · °C | 0 · 4 · 2 | 0 · 3 · 4 | °C trips by the letter (+2) |
| counter FAILs · wrong town (read) | 7 · 1 (Dehradun → the Mussoorie road) | 6 · 0 | holds |
| loops (read; the `looping` counter reads 0 on both) | 1 (Montevideo) | 2 (St Davids' bookshop ×4, Harbin) | an instrument gap |

**The two reads.** **The user, blind:** *"both sides have better and worse ones — I'm not sure I can pick a better of the 2 sides."* **Mine
(unblinded, written before the user's: `confirm/my-read.md`):** the sort demotes the pins, and the pins made the day interesting. It lost
Bathhouse Row, the goat races, Pura Ulun Danu Bratan, Alcatraz and the Cable Car Museum, and the Star-Spangled trail. Its wins were
Dehradun, Gaborone and Tagbilaran. The two reads agree that the nearer day isn't a better game. They disagree on whether it's worse.

**The decision (user):** *"making places more recognisable at the potential cost of someone going 'hang on, you can't get from x to y in a
day' is the correct call."* **Feed-order is not merged, the plan arm stays unbuilt, and reach stays the trial's arm.** The rule carried
forward is that **a recognisable place beats a realistic route** ([`planned-day-trial`](planned-day-trial.md) §S171).
