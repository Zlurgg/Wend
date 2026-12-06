# S158 kickoff — the clue prompts, part 3: the own-words confirm

> **Seeded at S157.** Step 2 of the road to G3 ([`web-game-and-site`](web-game-and-site.md) §0.1). S157 fixed the feed (every
> splitter on `rungSentences`) and ran the n=12 clue screen: **−CS2 −CS4 rejected** (invention 10 → 28), **+own words led every
> human row** (invention 10 → 4, Pip voice 22 → 27, ranked above control 31/44) **but fact value saturated (40/44 on every arm)**,
> so it did not meet its registered bar. Record: [`session-157`](../dev-logs/sessions/session-157-the-feed-fix-and-clue-screen.md) ·
> result: [`session-157-clue-screen`](session-157-clue-screen.md). **Read [`tuning-rules.md`](../notes/tuning-rules.md) whole first.**

> **Pre-registration written (S158): [`session-158-own-words-confirm`](session-158-own-words-confirm.md)** — fact value tested
> on S157's batch, still saturated (arms cannot move it), **now a veto** (user); second placebo `-clue-placebo2` built.

## The question

**Does *"Tell it in your own words, keeping names as given."* hold at n≈30 on fresh anchors?** One reader, n=12 is a steer.

## Before the batch

1. **Re-cut the fact-value row so it can discriminate** — U/W/N read 40/4/0 on every arm. Candidate: *could a player narrow the
   place from this clue alone?* (yes / a little / no), or a rank on fact value alone. Pre-register it with the rest.
2. **A second placebo** (S118/S119: no clause is neutral; S157's *"It goes in the notebook along with all the others."* pushed
   voice toward the article, A 15 → 25, and invention 10 → 16). Same length (50), same slot, a different construction.
3. Pre-register: verdict rows, the invention risk row, and **two blind readers** (S118: two reads disagree on ~2 of 12).

## The run

`wend-gen` as S157 (`docs/plans/session-157-clue-screen.md` § Pairing): fresh `--n 30` on the control
(`seeded-default-joined-past-trim-onway`), then `-clue-ownwords`, `-clue-placebo`, the second placebo, replaying its
`ab-anchors.json` + `itinerary-context.json`. Read the control row (opener byte-identical) before anything else. ~10 min per 12
games per arm ⇒ ~1¼ h per arm at n=30. `fm-writer --info` first (S157: **26B131**).

## If it holds

It becomes the clue default (one `ClueRail` change), and **a separate OPENER arm later** (user, S156), read on the opener's bar.

## Carried

- `post_batch_check.py`'s answer-word row FAILS a district word the player cannot resolve: *"Siam"* in Bangkok/Siam Square
  (user, S157: *"you'd need very niche knowledge"*). A false fail, not a leak.
- `maskAnswerWords` **stays OFF** — settled S157: its one cover in the batch was *Siam*, which the user judged not a leak.
- The app's paragraphing on a phone (S155); the page styling once clue shape is known.
