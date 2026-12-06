# S167 — the reach arm beside the control: prepared blind, not merged; next, a structured plan (2026-11-25, branch `planned-day`)

> Kickoff: [`session-167-kickoff`](../../plans/archive/session-167-kickoff.md). Trial: [`planned-day-trial`](../../plans/planned-day-trial.md).
>
> **Done:**
> - Ran a fresh 15-game draw on the control (`…-onefigure`, the Apple default's bench twin), with the reach arm replaying it.
> - Checked the wiring, ran the counters, exported both arms, and served them blind as pages A and B, shuffled per day.
> - Read every opener side by side (unblinded).
> - Traced the user's fame worry through the code and the feed.
> - **The user decided: no merge, stay on the branch.** The next step is a more structured approach. *"Letting it be unplanned opens up
>   to randomness"*, and a fix cannot be per place.
>
> **Tests: 945** (29 `androidApp` + 916 Android-host), **901 Native, 899 JVM, 15 `generator`, 129 js**. **None ran this session:**
> no code changed, and every date is S166's (12:05) or S165's (`game-rules`, 11:54).
>
> **Commits:** the close only. The batch and pages are under `docs/test-results/session-167/play/` (gitignored, local).
>
> Next: [`session-168-kickoff`](../../plans/archive/session-168-kickoff.md), a planning session on `planned-day`.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session"* | the kickoff's step: both batches, export, blind pages |
| 2 | *"whats our take on the work done in this branch so far … is there anything we can take from it"* | §3 |
| 3 | *"whats your read on the 2 arms"* | §2, kept place-free so the user's play stayed blind |
| 4 | *"one of the reason we pinned certain activies to the top was because they were more famous … my worry … I went to the co-op … rather than I saw the effiel tower … the idea … was that it would self select the best most intersting (well known) things"* | §4 |
| 5 | *"whcih link was pinless (and is pinless just where we allow the model to use any activity its given not limited to realistic range)"* | §4: pinless means no Wikidata pins; the menu is never distance-cut |
| 6 | *"what would you do to get from where we've got to … to where we want to end up?"* | §5 |
| 7 | *"no merge continue in branch for now · I think letting it be unplanned opens up to randomness · we can't fix it on a per place baisis its meant to fit any random place we get dropped · lets close … and plan the next one adressing this more structured approach"* | the close; the S168 kickoff |

## 1 · The batch

- `fm-writer --info`: 26B131, the same build as S164–S166 (`host.txt`).
- Control: `wend-gen --n 15 --arm seeded-default-joined-past-trim-onway-onefigure`, a fresh draw.
- Reach: `…-distanceplan-reach`, replaying `ab-anchors.json` with `itinerary-context.json` copied in. Both exit 0, 15/15, at `704bf4b`.

**Wiring, 15/15:**
- **Identical across the arms:** seed, menu, system prompt and the union of fed + reserved pins.
- **The angle moved on 4 anchors** (Paldiski, Baltimore, Grand Junction, Padang Bai). This is expected: reach changes which pins are fed,
  and the angle's viable set follows the pins (S164 split `far` by it and found no confound).

**Counters** (`route_rows.py`, `post_batch_check.py`):

| | control | reach |
|---|---|---|
| `far` | 6 | 3 (flips 4 / 1) |
| max-km median | 4.8 | 1.9 |
| pins named / fed | 18 / 38 | 12 / 23 |
| `named` median | 4 | 4 |
| words median | 132 | **168** (×1.27) |
| timetable | 1 | 3 |
| end frame | 3 | 5 |
| °C / recitation ≥ 10 | 0 / 0 | 1 / 1 |
| `ends_clean` / looping | 15 / 0 | 15 / 0 |
| counter FAILs | 2 | 2 |

- **The counter FAILs are the same on both arms**, all the known `maskAnswerWords`-off gap: *Grand* in a Grand Junction clue, and
  *South*/*Shore* for Chicago, where the answer is Chicago, not the district.
- **`looping` 0 on the control misses a real loop:** Baltimore, 312 words, circles Fort McHenry and Federal Hill four times. That's an
  instrument gap for `tools.md`, recorded here first.

**Export.** `export_web_game.py` wrote 30 of 30 with no holds. Pages A and B are on `127.0.0.1:8745` and `:8746` (`?day=1–15`). The
arm is shuffled per day with `SystemRandom`, and the key is in `play-key.json`. Day 1 rendered on both pages (`drive_page.mjs`, no
console errors).

## 2 · My read (unblinded, one reader, n=15)

- **Reach wins about 4 games clearly.**
  - Three district anchors where the control left the neighbourhood: Chicago went to Northerly Island (88 words, thin), Buffalo to
    Amherst, and Boggabilla across to Goondiwindi.
  - Baltimore, where the control loops and reach reads well.
- **The control wins about 3.**
  - Recitation on reach: Lalsk's −4 °C twice plus a date range, and Paldiski's conservation-area listing.
  - Paldiski also returns to a stop it has already visited, with an echo: *"not to repeat, but to go further"*.
  - Reach's Boggabilla strings two menu listings at 58 and 77 km into one day.
- **Neither arm has *how it went* or reactions** beyond about two near-beats. The rest is atmosphere.
- **Net:** reach's wins fix broken games; the control's wins are polish. It's a modest edge, and the reach openers are 27% longer.
- **The user did not play the pages before deciding.** The decision rests on the design argument (§5), not on a blind read.

## 3 · The branch so far (the take, as given)

- **Earned:**
  - The model reads the feed top-down, so order works as an instruction.
  - Distance words are the lever (S163).
  - Far pins belong in the clues (S164).
  - The opener/clue split is a design result.
- **Not a lever:**
  - Three ask-arms, three nulls.
  - On this model, instructions buy voice, not events.
  - The only bar beats are the feed handing over a consequence.
- **Method:**
  - A reader's preference rode on uncounted shape (S166's 20–10).
  - Absolute counts move with the reader's rubric (register base 9 → 16), so only within-batch pairs carry.

## 4 · The fame worry, traced

- **Pins are the fame channel.** They are Wikidata places within ~15 km, sitelinks-ranked, at the top of the feed. The menu is
  Wikivoyage listings, round-robin shuffled, with no fame order.
- **The control already holds the most famous pins back for the clues** (`splitOpenerPins`, S98: surplus above 3, best-first, up to 3).
  In this batch: Buckingham Fountain and Shedd (Chicago), Walters (Baltimore), Niagara River (Buffalo).
- **Reach cuts pins at 6 km (`STOP_FURTHER_KM`), then runs S98's split on the near ones.** Less surplus means less is held back, so reach
  fed *more* fame on three anchors: the Niagara River (67) in Buffalo, the Gunnison River in Grand Junction, the Basilica in Baltimore.
- **Pinless on reach:** Boggabilla (day 1) and Puncak (day 8); Lalsk (day 4) on both arms.
- **The menu is never distance-cut, on either arm.** It carries *close by / further out / a long way out* plus *"Plan a day you could
  really do"*.
  - Boggabilla's menu leads with listings at 77 and 58 km, and with no pins above them the model took both. It is S163's top-down
    reading, moved from pins to listings.
  - The *"invented"* horse was fed: the national park's listing says *Horse riding trails*.
- S164's count stands: **35% of openers go pinless under reach, against 10% today.**
- **The premise *"the model self-selects the most interesting"* is what S163 undercut.** It selects by position.

## 5 · The path proposed, and the user's call

**Proposed:**
- A feed-order arm: distance bands first, fame within each band, nothing removed.
- Then plan-then-write: a structured first call picks the stops plus one fed fact that changed the day; a second call writes it.
- Reactions ride on that, or the trial writes up *"story beats exist only where the data hands over a consequence."*

**The user:** no merge, and stay on the branch. An unplanned day is open to randomness, and any fix must fit any random place, so it
cannot be per place. **S168 plans the structured approach** in a planning session (session separation).

## Carried

- From S167:
  - `looping` misses Baltimore's loop.
  - Far menu listings are never cut or ordered.
  - Pinless days at 35%.
  - The blind pages are unplayed.
- From S166: the prompt echo, timetable openers.
- From S164/S165: wrong-place far-pin clues; pinless suburbs as mush; clue-side recitation; back-and-forth; °C recited.
- On `main`: the clue-half arm, phone paragraphing, `post_batch_check.py`'s *Siam* false fail, the stale `ArmRails.kt:1014` comment.
