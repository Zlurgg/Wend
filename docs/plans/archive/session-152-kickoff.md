# S152 kickoff — the prompt anatomy, then a process that makes ten games consistently

> **Seeded at S151** (user: *"next session, add it to the kickoff"*). S151 record:
> [`session-151`](../dev-logs/sessions/session-151-the-g3-read.md).
>
> **THE GOAL MOVED AT S151 (user):** *"we aren't looking to use these 10 — we are looking to refine the process of
> creating them so it's consistent and replicable for future use."* And the arc: *"master doc, then continue to refine
> till we are happy we can produce a set of games consistently (we can allow for creating more and discarding iff we
> need to)."* **The S150 batch is a MEASUREMENT, not a shipment** — nothing is exported. Its yield is the baseline:
> **14/15 pass** (`docs/test-results/session-150/g3/review.json`; openers 7 story · 5 in between · 3 list, all passing
> the S151 bar; the one fail is a clue leak).

## 1 · The prompt anatomy — `docs/notes/prompt-anatomy.md` (first, in a fresh context)

**The user's question (S151):** *"we've done a lot of tweaking and changes to the prompt (for Apple) — do we have a
master doc / understanding of what each part of the prompting achieves, is our work a reasoned one?"*

**The answer at S151: no master doc, and reasoned per change but not as a whole.** Every change since S117 was a
paired, pre-registered A/B, but the prompt being changed is **v11, built for Bonsai (1-bit) and ported**. Most of the
system half has never been tested by REMOVAL on Apple, against our own *subtract, don't port* and *rails must be earned
on THIS model*. *"Keep it tight"* was the example: a Bonsai length control that, on Apple, produced the short list-like
draws (S151).

**Build:** every clause of the **shipping** opener prompt, both halves, in order: system prompt (`BonsaiPrompts`
parts as assembled for the shipping rail) **and** the user message (country line, the fed blocks and their headings,
weather and its instruction, the angle cell's task). For each clause, one row:

| clause (verbatim) | the job it does | evidence: session + **which model** (Bonsai / Apple) | earned on Apple? (removal-tested / added-and-tested / inherited) | what removing it risks |

**Sources:** the KDoc on each part in `BonsaiPrompts.kt` and `ArmRails.kt` (`OpenerRail`) · [`lessons.md`](../notes/lessons.md)
· [`tuning-rules.md`](../notes/tuning-rules.md) and `tuning-memories/` (*directives do double duty*) · [`the verdict`](../notes/apple-foundation-model-verdict.md)
· `arc-map.md` → session files. **Read the CODE for what ships** (resolve the shipping arm through `armRailsNamed`,
never a constant: *the arm you measure may not be the arm the app plays*), and pin the assembled text to a record.

**Also owed:** the verdict's §b *"Prompt — STILL UNKNOWN… No prompt arm has ever run on this model"* is stale
(S120 no-short-note, S148–S151 story arms). Correct it to point at the anatomy doc.

**Out of it:** the inherited, untested clauses become the **list of removal candidates**, ranked by what each one
could cost if it is load-bearing. That list is the next arm queue, not this session's work.

**Include S151's two results as rows:** *"Keep it tight"* is load-bearing on Apple, both ways: it makes the short
list-like draws AND holds back filler (removal gave *"I was there."* closes ×2, °C recited ×2, a loop; story 10 → 8
blind, n=12). And joined-past on a fresh draw read **10/12 story**, so G3's lists were mostly a draw plus one place.

## 2 · The mask gap — a process defect, measured on the corpus (not a game to drop)

Day 1's served TOWN clues say *"the **Daintree** Discovery Centre… the **Daintree** River"*, the answer being
**Daintree Rainforest**: `maskForbidden` covers the label as a whole PHRASE, so a word of a multi-word answer inside
ANOTHER name survives. S151's pass had the same thing (*"the Chavín site"*). `count_mask_misses.py`: 1 of 15 games.

- **A deterministic transform needs no batch** (S125): run `count_mask_misses.py` over **every Apple mask-arm record
  we hold**, not 15 — that is the rate.
- **Build the fix OFF** (a rail, *do not change on one finding*): mask a distinctive word of the answer's label inside
  other names. **Validate both directions on the corpus** (S102/S103): answer words now covered, AND ordinary words
  wrongly covered (`Park`, `River`, `Rainforest`, `Island`). Read [`tuning-rules.md`](../notes/tuning-rules.md) first —
  `leakRegex` is shared with `detectLeak`, so *a leak rail and a grounding check must normalise the same way*.

## 3 · A post-batch check that needs no human

S151 ran `count_mask_misses.py` and `story_rows.py` by hand, because they were remembered. For a replicable process,
one command after `wend-gen` prints **per game**: unmasked answer words (opener AND every clue row, served or not),
the `Name —` stack, °C recited, prompt bleed (*"listed"*, *"I did not eat"*), `looping`, `ends_clean`, words. The human
then reads only what counters cannot see: **is it a good game** (*a counter that measures defects cannot see a broken
game*, S117). Validate it on the S150 batch (it must flag day 1) and on a known-clean game.

## 4 · Write the pass bar down

The S151 rulings live only in the session record. Put them in [`web-game-and-site`](web-game-and-site.md) §2.2 / §4 so
every future read uses one bar and yields compare across batches:
- an **infrequent** list or `Name —` stack **passes** — variety reads better than one shape (user);
- **short passes** unless broken — usually the input's limit (user);
- **an answer word left unmasked in a served clue fails** (S151, day 1);
- §2.2's broken list as before (wrong landmark, loop, leak resolving the place, refusal as voice).

## 5 · Then: one fresh batch through the whole process

`wend-gen --arm seeded-default-joined-past --n 12` (or the size the yield supports), the §3 check, the human read on
the §4 bar, `review.json` — and compare its yield with S150's 14/15. **Over-generate and discard only if the measured
yield needs it** (user). Read `fm-writer --info` first: **a macOS update is a model change** (S132), and record it.

## Carried from S151

- **The arm stays `seeded-default-joined-past`.** `seeded-default-joined-past-loose` is built, tested, OFF, **not
  adopted** (S151 blind read). Records: `docs/test-results/session-151/pass/`, blind key beside them.
- **Display formatting:** single-block openers are *"a hard read"* (user); the list-like ones are the paragraphed ones,
  so asking the model for paragraphs risks the list. A display-side paragraph break is the candidate — recorded beside
  the raw (S115/S123).
- **The flat last line** (*"The rain stayed."*, *"I stayed."*, *"I left no more."*) recurs ~4/15 — note, not a fix.
- **Reproducibility is a stated property:** the replay (`fm-writer`, recorded system+user+seed) is **byte-exact
  18/18**; what moves is the INPUT (fetch, weather) and the host model — freeze and record both with every batch.
- The replay script and the 50 repeat runs are in `docs/test-results/session-151/repeat/` (local); if it is needed again, promote it to `tools/` (a `replay` mode).
