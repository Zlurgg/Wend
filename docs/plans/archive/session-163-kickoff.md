# S163 kickoff — the 15-game read, then more interaction

> **S162 closed with the user mid-play** on 15 games generated on the new Apple default (`APPLE_DEFAULT`, `ac6ecd4`), exported to
> `docs/test-results/session-162/default/g3/` (local, gitignored). Serve it with
> `python3 -m http.server 8745 --bind 127.0.0.1 -d docs/test-results/session-162/default/g3`, days `?day=1`–`15`.
> Session: [`session-162`](../dev-logs/sessions/session-162-the-no-count-arm-and-one-arm-per-model.md).

## 1 · First: the user's feedback on the 15 games

The play is also the **confirm of the new default**: one-figure weather was read on its own against the process arm, never composed
(S153: *inert one at a time is not inert together*). The counters saw nothing wrong: temperatures 0, closes 4, bearings 2 invented,
no runaways, `ends_clean` 15/15, median 126 words. **The read is the benefit half.** Before changing anything from it, sort each item
as display (page), the model's text (an arm, Apple route only), or the known gaps below.

**Known before the play, so not new findings:**
- **4/15 counter FAILs are one word of a multi-word town name left unmasked** (`maskAnswerWords` OFF, the user's standing call):
  *Prudente Parque Shopping* (day 9), *Hull and District Society* (day 8), *Cheongsong* (day 2), *Genting* (day 3, unserved).
  Days 8 and 9 give the town away. If the user wants it re-opened, it is the mask's word rule, not the arm.
- **The stock close and invented bearings are accepted for now**: S162's nulls; the close is the draw's (9–16 across untouched arms).
- **Tsuyama refused on one-figure** (one anchor, guardrail, seeded). If it reproduces in more batches, it is a cost of the default.

## 2 · More interaction, not a dump (seeded by the user at S162)

The user: *"More interaction with the user would be good … rather than just dumping a clue out · same with the opener - some kind of
preamble"*. **Next session, not S162.**

- **The clue:** today a clue arrives as a bubble the moment it is asked for. S162 added one fixed intro line to the wordless flag
  (*"I kept seeing this flag."*, `f559a5e`), the first step in this direction. The user asked for that kind of thing for every clue.
- **The opener:** some kind of preamble before the opener lands, rather than the whole card arriving at once.
- **Open questions for the session:** fixed page copy or model-written? (The model never referees; a preamble is voice, so either is
  allowed, but page copy costs no generation and no new arm.) Page only, or the app too? (S114: share the meaning, not the
  presentation.) What "done" looks like, written before building.
- **Scope with the game-mechanics step** (S161: share card, visible clue cost, streak, passport, archive), since both change how a
  turn feels.

## Carried

- **The clue-half arm** (*"two or three sentences"* in the clue prompt), INVENTION as its risk row (S159: ~1 in 5 already invent). Now
  an Apple-route arm, derived from `APPLE_DEFAULT`'s bench twin.
- **Bonsai's default has had no pass since S134.** It stays frozen until its own model is tested; never port Apple findings into it.
- **The app's paragraphing on a phone** (S155). `post_batch_check.py`'s *Siam* false fail. A comment in `ArmRails.kt:1014` still points
  at `docs/plans/session-162-kickoff.md`, now in `archive/`.
- **Then step 4, the playtest**, with "done" written down before playing.
