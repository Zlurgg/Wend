# S156 kickoff — the clue prompts, part 1: the instrument and the map

> **Seeded at S155.** Step 2 of the road to G3 ([`web-game-and-site`](web-game-and-site.md) §0.1), which the user laid out at
> S154: text format (S155, done), **then the clue prompts**, then the game's overall appearance, then the playtest. Step 2
> is likely 2–3 sessions (map, removal screen, confirm), the same arc S152–S153 ran on the opener. S155 record:
> [`session-155`](../dev-logs/sessions/session-155-the-text-format.md).

## The question

**Give the clue side the treatment the opener got at S148–S154**: know what every clause in the clue prompts does, remove
what does nothing on Apple, and read clue batches on a written bar. The clue side has been parked since S134 and its prompt
is mostly ported from Bonsai. S154's batch shows the symptoms: a garbled country clue, recited peak heights, and the slicer's
*"part of U."*. The opener's arc is the template: [`prompt-anatomy`](../notes/prompt-anatomy.md) (S152), the removal screen
(S152–S153), and the pass bar (§4.1, S154).

## Order: the instrument comes first

1. **Extend `tools/post_batch_check.py` with clue rows.** Today it is mostly opener rows; for clues it only checks
   answer words (any clue row fails the game, served or not, §4.1 rule 1). The rows to add, each computed by the tool that
   owns its definition (S114), and each validated in BOTH directions on known answers before it is trusted (S102/S103):
   - **recitation**: six-word spans lifted from the clue's fed slice (`fed_slice = userMsg`, serialised since S132). Upper-rung
     recitation is measured at ~55–60% and flat ([`carried.md`](../notes/carried.md)); whether it *matters* is the open half.
   - **rung-relative leak**: a unit named at or below the rung already resolved gives nothing away (user, S121). Count only
     units above it.
   - **guardrail**: *"I'm just a bot"* and the like (S123: 4 of 48).
   - **the slicer's abbreviation cut**: a slice ending on a token like `U.` (S155 fixed the display splitter; the clue slicer is
     `UpperRung.kt`'s `RUNG_SENTENCE_BOUNDARY`, and it still does this).
   - **thin is NOT a row to tune**: 2 of 1,343 genuinely broken, *do not re-open* (CLAUDE.md). Report it; do not chase it.
2. **Map the clue prompts** the way `prompt-anatomy.md` maps the opener: every clause, its job, its evidence, and which model
   the evidence came from. Read [`tuning-rules.md`](../notes/tuning-rules.md) whole and [`the verdict`](../notes/apple-foundation-model-verdict.md) first.
3. **Only then a removal screen**, which is probably S157.

## Constraints already on the record

- **Replay is cheap, and only within an opener.** Each record stores its clue prompt, so clue arms can run through `fm-writer`
  with the opener held fixed. **Never replay across openers**: a clue's slice is cut around its opener, and S133's replay moved
  31 of 45 deals, not 9.
- **Fresh anchors per comparison, paired within it.** n=12 steers, n≈30 concludes.
- **Settle the word mask in this step** (`maskAnswerWords`, built OFF at S154: +116 answer words in 58 of 930 games, 19
  wrong covers in 17, `Falls` ×11). It changes what players see in clues, so it is decided before anyone plays. Pre-register
  the risk row: wrong covers per game, and sentence-initial covers.
- **No rewriting of model prose** ([[feedback-no-rewriting-model-prose]]). A clue fix goes in the prompt, never in a post-edit.
- **Host:** macOS 27.2.1. Read `fm-writer --info` before a batch (S132: a host OS update is a model change).

## Carried from S155, not blocking

- **The app's paragraphing on a phone.** It runs the S155 rule (balanced chunks, no cut after `St.`) and nobody has looked at
  it. The user drives the emulator or handset.
- **The page's styling was done ahead of step 3** at the user's word (S155 §4); step 3 may revise it once the clues' length
  and shape are known.
- **From S153–S154:** the `-trim2` system-half bisect; a U18 rewording that keeps the focus job without the stock close (end
  frame 6/15); and the fused answer (*Gyenes* + *Diás*), note only.
