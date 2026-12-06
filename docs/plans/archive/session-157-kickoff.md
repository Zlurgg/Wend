# S157 kickoff — the clue prompts, part 2: the feed fix, then the removal screen

> **Seeded at S156.** Step 2 of the road to G3 ([`web-game-and-site`](web-game-and-site.md) §0.1). S156 built the instrument
> (clue rows in `post_batch_check.py`) and the map ([`clue-prompt-anatomy.md`](../notes/clue-prompt-anatomy.md): every clause
> inherited from Bonsai, none ever removed on Apple). Record: [`session-156`](../dev-logs/sessions/session-156-the-clue-instrument-and-map.md).
> **Read [`tuning-rules.md`](../notes/tuning-rules.md) whole before changing a prompt or a fetch** (its paths load it).

## The bar (user, S156)

**Recitation is fine if the clue has Pip's voice and useful facts.** Two axes, both mainly the human read:
- **voice**: Pip, or the article? (counter help: first person, the *"I saw"* opening; TOWN 119/187 open with it)
- **fact value**: something a player can reason from, or a registry number / date string?

Recitation stays a reported row and is **not** a target.

## Order

1. **Fix the feed first** (user: *"leave it for s157"*), so no arm is read through damaged inputs:
   - `capStopDescription` (`WikivoyageFetcher.kt:1364`) → split with `rungSentences`' abbreviation rule. A deterministic
     transform: run the REAL function over the corpus (S125) and report how many feeds change and how; it also changes the
     **opener's** menu lines (26 of 149 anchors S150+), so say so. Pin with fixtures measured before the change.
   - `RUNG_SENTENCE_BOUNDARY` (`UpperRung.kt:680`, window start): count it first; fix only if it fires.
   - F2, the section weld: count first (needs section boundaries the record lacks), then decide. One instance so far.
2. **The screen** — fresh anchors, a fresh opener batch, then clue arms replayed through `fm-writer` **within each opener**
   (never across, S133). n=12 steers.
   - **control** — today's prompts
   - **−CS2 −CS4** — the duplicated grounding (`Stay to what you were given below.` + `never invent dishes, signs, prices, or
     history.`), composed (S153); only removal shows whether stacked grounding causes the copying
   - **+own words** — the user's ask, worded as an ACTION not a register, names kept: e.g. *"Tell it in your own words, keeping
     names as given."* Never *"don't repeat verbatim"* (naming the failure, S152)
   - **placebo** — a same-length empty clause (S119)
   - **Pre-registered risk row: wrong or invented facts** (human read); plus named, thin, unit named, length.
   - The map's other queue items (−CS5 judge ban, −T2 *pick one thing*, T3 reword, −T7) follow if time allows.
3. **If *own words* works on clues**, it becomes a separate OPENER arm later (user), read on its own bar.

## Constraints on the record

- **No rewriting of model prose** ([[feedback-no-rewriting-model-prose]]): a clue fix goes in the prompt or the feed.
- **Settle the word mask in this step** (`maskAnswerWords`, built OFF S154; risk row: wrong covers per game, sentence-initial covers).
- **Host:** read `fm-writer --info` before any batch (S132).

## Carried, not blocking

- The app's paragraphing on a phone (S155). The page styling may move once clue shape is known (S155 §4).
- S153–S154: the `-trim2` system-half bisect, a U18 rewording, the fused answer (note only).
