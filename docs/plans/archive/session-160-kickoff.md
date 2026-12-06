# S160 kickoff — read the clues (a small session before step 3)

> **Seeded at S159 close** (user: *"we are probably owed a small session between actually reading some clues to see how they've
> changed"*). The clue side closed on V1 at S159, but on **subagent counts**: invention, voice and narrowing. **Nobody has read a clue as
> a player since S154's batch**, and since then the S157 feed fix moved every splitter (welded upper feeds 148/651 → 0, opener menus
> moved on 271 of 544 feeds) and seeded clues. *Good clue, not no-defects* ([[feedback-good-clue-not-no-defects]]): the counters cannot
> see whether a clue is any good. Step 3 builds layout around these clues, so read them first. **Then S161 is step 3**
> ([`session-161-kickoff`](session-161-kickoff.md)).

## The question

**Read as a player, are V1's clues on today's feed good, and how do they differ from S154's?** This is a human read with the user. No
arm, no verdict row, and no prompt change: the clue side is closed. A defect found here goes to [`carried.md`](../notes/carried.md)
or the S161 layout, unless it is the kind that breaks a game.

## The material: no generation needed for the first half

1. **Now:** the S159 control, `docs/test-results/session-159/confirm/control/`. 30 games, V1, the shipping arm, the current feed.
   Show each game **as the player sees it**: the masked opener broken into its bubbles, then its clues in rung order, using the
   served text (the mask applied), not the raw.
2. **Then (S154):** `docs/test-results/session-154/batch/`, 15 games. S154's named symptoms were the garbled country clue
   (*"12 °C in July, except during the rest of the year…"*), recited peak heights, and SF's *"designated as part of U."*
   (`session-154` §146–152).
3. **Optional, the paired before/after (~15 min):** replay S154's `ab-anchors.json` on the current code with `wend-gen --anchors`. That
   gives the same 15 places, before and after the feed fix. It is not byte-paired: the opener menus moved, and a clue's slice depends
   on its opener (S133). So it answers *"how did these places' clues change"*, not *"what did one change do"*. **Ask the user** whether
   it is worth the run.

## How to read

- Build one readable packet (an artifact or a markdown page): per game, the place hidden behind a click, then the opener and the
  clues. The user reads it. I prep and tally ([[feedback-harness-driving]]).
- Use the user's four axes in [`reading-results`](../notes/reading-results.md). Quote the **BROKEN count** (S118: two human reads
  disagree on ~2 of 12, and `good` is not comparable across sessions).
- **Check S154's three symptoms by name** on the S159 set. Grep where possible (`U\.$`, a temperature clause, a peak in metres), and
  report how many hits there are, not just whether there are any.
- S159 said ~1 in 5 clues invents a fact. Mark the ones the user notices, to see whether a player would.

## Carried

- `post_batch_check.py`'s *Siam* false fail. `maskAnswerWords` stays OFF.
- The app's paragraphing on a phone (S155) goes with S161.
