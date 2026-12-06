# S176 — the stock close, attempted and accepted (2026-12-01, `main`)

> Kickoff: [`session-176-kickoff`](../../plans/archive/session-176-kickoff.md). Plan and record: [`session-176-stock-close`](../../plans/session-176-stock-close.md).
>
> **Done:**
> - **Probed first** (kickoff step 1): `story_rows` + `day_beats` over all **113** default-base openers (S162 `fixes/onefigure` + `default/batch`, S163
>   `plan/control`, S167 `play/control`, both S175 arms), and all 113 last lines read by eye. End frame 27, home 13, stock 27. The closes **echo the
>   prompt**: *"one day going by"* comes back as "the day" as subject (~35), and U18 comes back literally (*"the last detail:"*, *"the last thing I felt"*
>   ~15, a narrated stop ~15).
> - **Re-picked the arms against the record.** The system's *"one day going by"* removal was already S153's `-noday` (3 → 2, with weather refilling the
>   slot), and *"something you saw"* had `saw` echoed 43/60 (S91). So the user chose **A′ `-nolast`** (*"your last sentence"* → *"every sentence"*), and
>   B became **`-placedetail`** (*"one detail **of a place you went**"*). Built OFF from `APPLE_DEFAULT`, with tests (`3619915`).
> - **Pre-registered** the stock-close union (end frame ∨ home ∨ `day_beats` stock, paired) as the primary, with U18's other job as the vetoes.
> - **n=12** (`1437447`): `26B131`, wiring 12/12 on both. `-nolast` went **7 → 0** but was **vetoed three ways**: words ×0.64, thin 2 → 8, ~9 stop-per-line
>   stacks. `-placedetail` went 7 → 4 (net 3, exactly on the line) with every veto holding.
> - **n≈30** (`5b5418c`): `-placedetail` **15 → 7** (net 8, concludes). Every veto held **except fame**: pins named **38 → 29** against a −6 to −7.5 line,
>   at the edge of S162's one-clause spread (−6 to −7). By eye the day frame goes ~13 → 4, but part of it moves into *"I finished there."*.
> - **The user: leave it OFF and accept the stock close** (`9d36a58`). `APPLE_DEFAULT` is unchanged and both arms stay reachable by name.
>
> **Commits:** `3619915`, `1437447`, `5b5418c`, `9d36a58`, and the close. **Not pushed.**
> **Tests** (`tools/test_totals.py`, all `shared`/`androidApp`/`generator` suites ran this session at `2026-12-01 09:06`): **957** (29 `androidApp` +
> 928 Android-host), **913 Native, 911 JVM, 15 `generator`**. `game-rules` did not run (untouched; 129 per platform, js included, from `2026-11-25`).
>
> Next: [`session-177-kickoff`](../../plans/session-177-kickoff.md): plan the agentic day probe (a planning session; its branch is cut in the one after).

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"go ahead"* | step 1, the probe |
| 2 | *"could we feed it more prose? or would that just make it default to the fed prose…"* | answered from the record: a longer feed buys recitation (S114/S169/S173), not a close; example prose is copied (S148/S149) and rotation is curation. Deferred as the "attempted" fallback |
| 3 | *"go ahead with A and B"* → chose **A′ drop "last"** when A turned out to be S153's `-noday` | the two arms as built |
| 4 | *"which do we think reads better?"* | a slightly better last line, a wash on the body, and it trades the recognisable pins the game runs on. Leaned towards OFF |
| 5 | *"leave it off, accept the stock close"* | recorded: plan doc, `carried.md`, opener memory |

## 1 · What the probe found

The default's prompt says *day* three times (*"jot down the day"*, *"one day going by"* ×2) and closes on *"Close on one detail, then stop — with your
last sentence finished."* The last lines return those words. Removal establishes cause ([[feedback-removal-establishes-cause]]), so the arms were
removals or retargets of echoed words. Before building, both kickoff candidates were checked against the record. One had been run (S153 `-noday`),
and the other's natural wording (*"something you saw"*) carried a measured echo (S91). **The rule held again: grep the old arms before building a new one.**

## 2 · `-nolast`: the termination clause is the target

The clean 7 → 0 was the most informative result of the session, and it was a veto. Without *"your last sentence"* Apple writes one sentence per stop
and stops, so the closing sentence and the body go together. **New trigger** in `tuning-rules.md`, derivation in `lessons.md`. `story_rows` scored the
stacks as clean (they open on *"I"*, not a fed name), and that caveat went to `tools.md`.

## 3 · `-placedetail`: a better last line, fewer famous stops

At n≈30 it concluded on the primary, held length, `named`, story, thin, recitation and health, and read better 6 / worse 5. The pin loss is spread
(12 of 14 changed pairs lose one). A plausible mechanism: the control's stock line often follows the last, most recognisable stop. The user
weighed it against S171's *recognisable beats realistic* and kept the stock close.

**Instruments:** two scratchpad scripts, not committed. A wiring diff (per anchor, inputs equal and `user_message` differs only by the span), validated on
S175's known pair (11 `°C` diffs + 1 identical). A primary union that imports `story_rows`/`day_beats`, validated by reproducing S175's 6 → 4 / 1 → 2 / 4 → 1.
The last-line shape regex was written after the read and is a shortlist only.

## Carried

- **S177: plan the agentic day probe** ([`agentic-day-probe`](../../plans/agentic-day-probe.md)): a planning session, then its branch. After it, the clue pass.
- Example prose for the close was discussed and not built. It is moot now that the close is accepted.
- `docs/test-results/session-176/` is gitignored and local only, like every batch.
