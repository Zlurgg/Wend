# S162 kickoff — the no-count opener arm

> **Seeded at S160 (user), placed after S161's step 3.** S161 played five fresh games and the user saw it at once: *"all games have
> the same 3 paragraph opener pattern"*. All five were exactly three `\n\n` blocks, one per stop
> ([`session-161`](../dev-logs/sessions/session-161-the-look-and-first-play.md) §5). The page lays the paragraphs out; the model
> writes them.

> **S162 — premise corrected, arm built OFF (`df49a11`), pre-registered:
> [`session-162-no-count-arm`](session-162-no-count-arm.md).** DEFAULT is NOT joined. It still carries the per-stop quota, which writes
> 3 blocks in 70 of 75 openers, and S161 ran DEFAULT. So the arm and its control are the **process arm**, not DEFAULT. Read the
> pre-registration, not §The arm below.

## The question

**What does the opener do when it is not told how many stops to write?** The user: *"if it doesn't need a hard cap we should let it
speak"*; *"both the openers and clues could do more with all the info they are being given"*. It is fed ~890 words and 18 menu items
and writes **135 words naming 3** (S160).

## The arm

**Remove `"Three stops,"` and change nothing else.** Only removing the element can show what it does
([[feedback-removal-establishes-cause]]). Build it as a named arm **derived from DEFAULT** (S111 → S125: a control rebuilt beside
its subject drifts), leave it OFF, and pair it with DEFAULT on fresh anchors, n≈30 (`wend-gen --arm`, same `--anchors`).

**The count is earned, not unearned.** S148 dropped it on Apple and the opener inventoried (`named` 2 → 10, *"a list read aloud"*,
n=12, arms A and arc-few). That was on an older prompt (since joined, plus the S157 feed fix), and the user's read now points the
other way, so a re-test is legitimate. **Premises checked at S160:** clues are NOT out of the opener's pool. They dedupe on what the
opener NAMED (`alreadyNamed`, `GameSession.kt:563`), so every extra name is one fewer town clue.

## Pre-register, both directions, before the batch

- `named`: the leak (*a picture without giving it away*, [[feedback-opener-picture-not-answers]]).
- List mode, runaways, words max: S113 says *the count does not bind a runaway*; S121 says *a deleted cap was doing the stopping*.
- **Town-clue supply after the dedup:** the row the arm could buy its win with.
- **Paragraph shape (S161, user):** count per opener, and whether every opener has the same one.
- The human read: story vs list, and *does it do more with what it is given*.

**The clue half** (*"two or three sentences"*) is a separate arm, with INVENTION as its risk row (S159: ~1 in 5 already invent).
It runs after this one, never folded in with it.

## Carried

- **The game-mechanics step** (S161, user: *"scoped and done properly"*): a share card, visible clue cost, streak/stats, passport,
  archive. Its own kickoff and its own "done". **Place it against this arm and the playtest when it is scoped**
  (`web-game-and-site` §0.1).
- **The app's paragraphing on a phone** (S155), user-driven. `post_batch_check.py`'s *Siam* false fail. `maskAnswerWords` stays OFF.
- **Then step 4, the playtest**, with "done" written down before playing.
