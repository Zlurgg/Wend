# S118 kickoff — THE QUALITY INSTRUMENT, THEN THE FEED. Paste this to start.

> **S117** settled the generation policy and ran no prompt arm. Read:
> [`session-117`](../../dev-logs/sessions/session-117-the-decoder-and-the-near-pin-defect.md).

**S117's finding, in one line: every counter this harness owns measures a DEFECT, and four of twelve
games were broken with all of them green.** The prompt arms are still wired and still unrun — but
running them now means judging them on the counters that just failed.

---

## STEP ZERO

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest \
          :shared:testAndroidHostTest :shared:iosSimulatorArm64Test
```

**Expect 637 tests, 0 failures — 21 `androidApp`, 616 shared, 605 on Native.**

Then **read twelve openers** before reading any table:
`docs/test-results/session-117/decoder/arm-seeded/` (tracked for this purpose).

---

## 1. THE HARNESS HAS NO QUALITY INSTRUMENT — and that is the blocker

User, S117: *"make sure we are doing human reads of the results, its not just about leaks — do they
guide a user, are they interesting, well written, factually correct."*

Measured that session: **~3 good, 5 flawed, 4 broken of 12**, and **all four broken are clean on every
counter**. Worse, `named` — the nearest thing to a quality proxy — has now run **inverse** to quality
three sessions running (S113, S116, S117): the recitation and list-mode openers score n7, the three
good ones n2, n2, n4.

**Two failures a counter provably cannot see, both re-measured in S117:**

- **A repeated FRAME.** Parramatta says *"nice"* 13 times — *"a nice, cool day, and to go to a nice,
  cool X"* ×3 — and `worst sentence repeat` is **2**, because the sentences differ by one word. S115
  found this on the clue ladder; it is on the opener too.
- **A wrong-place day.** Eastleigh's *"I spent the day in Southampton"* records `leaked: []`,
  `ends_clean`, `named 0`.

**A harness must not be weaker than the thing it measures** (S101). **Build the instrument before the
arms**, or every arm after it is scored on the thing that just failed.

### THE INSTRUMENT IS ALREADY DESIGNED, AND MOSTLY BUILT — find this before building anything

**S117's close found it orphaned.** [`methodology-principles`](../../notes/methodology-principles.md) —
**not referenced from CLAUDE.md until now** — carries the answer, written ~100 sessions ago:

- **#5** *single failure modes will defeat single quality metrics; write the failure mode that breaks
  each metric.* S117 rediscovered this the expensive way.
- **#14** *scorer-novel ≠ user-extractable* — the qualitative read is load-bearing, not a formality.
- **#25** *substitute a knowledge-stratified guesser spread for eyeballed user-extraction.* **Run the
  downstream task at two knowledge tiers and read the SPREAD.** One judge cannot work: an omniscient
  one solves everything and **cannot separate a giveaway from a clue**. Both tiers ⇒ giveaway.
  Neither ⇒ mush. Ceiling only ⇒ the sweet spot. **And the spread is RUNG-DEPENDENT** — the country
  rung saturated at 24/24 in S18; discrimination sat at the town rung.

**The runner exists — `tools/guesser_eval/`** (runner, scoring, prompts, corpus, tests), now written up
in [`tools.md`](../../notes/tools.md). **It has never driven a session**, so its first run is instrument
validation, not a result.

**BUT IT IS EXPLICIT-REQUEST ONLY** ([[feedback-guesser-eval-explicit]]) — heavy and billable, never
standard work. **So this is the user's call, and asking is step one.** If the answer is no, §1 still
stands: the cheap version is [`reading-results.md`](../../notes/reading-results.md), applied to every arm.

**Read [`reading-results.md`](../../notes/reading-results.md) when any batch lands** — the four axes, the
method, and the measured list of what the counters cannot see.

## 2. THE NEAR-PIN CHANNEL — the biggest measured defect in the app

Counted over **697 pin-bearing games / 2,115 pins**
([`NEARPIN-CORPUS`](../../test-results/session-117/NEARPIN-CORPUS.md)):

- median fed pin **7.0 km**; **68% of games carry a pin >10 km**; median *farthest* pin **12.0 km**.
- **The distance is NOT the defect.** The channel is built for the CLUE ladder — *fame rises with
  distance* is a standing rule and ranking by band is deliberate. **A 12 km pin is right as a clue and
  wrong as a lunch stop**, and the opener folds the same pins into *"Things you saw and did today"* at
  **primacy**, with nothing telling the model which it is holding. ⇒ **DO NOT SHRINK THE RADIUS** —
  that breaks the ladder. The fix is in the FRAMING or the split.
- **The taxonomy has no liveness or visitability test.** Every shipwreck is an `archaeological site`
  (**42/2,115 = 2.0%**, a lower bound — no naval prefix, not caught); `White City`, demolished 1934,
  is a `tourist attraction`. **Wikidata is right; the mapping is wrong.**
- **A different-town rate was attempted and FAILED validation** — it counts `Marin County`,
  `Nada-ku`, the bare word `District`. **Its 42%/72% must not be quoted.** If the town question is
  wanted, it needs a real instrument.

## 3. CARRIED, UNCHANGED

1. **The three prompt arms have STILL never run** — `ban-plain`, `no-short-note`, `no-scoping`. Wired
   since S112. **Match them on `seeded`** (S112: *match the arms on generation policy*).
2. **`seeded` is a STEER, not adopted.** n=12 and left OFF. **n≈30 concludes.** Runaways 2 → 0, worst
   repeat 52 → 2, ends_clean 12/12, half the wall clock, and it makes every retry rail live for the
   first time on this arm.
3. **`seeded-nucleus` is DEAD** — measured worse than greedy. Kept in the arm table as a recorded
   negative; do not re-propose it.
4. **The clue path is untouched, and its caps are still Bonsai's** — `CLUE_MAX_TOKENS = 200` (from
   `read_clues.py`) and `VERDICT_MAX_TOKENS = 120`. `OPENER_MAX_TOKENS` was un-borrowed at S112 and
   these never were. **The clue side also has no paired instrument** (S117 §7 of the S117 kickoff).
5. **The leak rail is diacritic-blind** — `anchorOwnNames`/`detectLeak` match ASCII while
   `namedInOpener` folds. Not fixed; §8 forbade adding leak rails and the filter is reverted.
6. **~2 stranded excisions per game on the SHIPPING path** — `"a monument located in , Latvia"`, from
   the near-pin redaction. 23 hits in 12 games, present on both arms.
7. **The main line is still RESERVED** — the run store + backfill
   ([`session-roadmap`](../session-roadmap.md)).
8. **[`model-voiced-responses`](../model-voiced-responses.md)** — the user's own proposal, still its own
   session.

## 4. WHAT NOT TO DO

- **Do not run a prompt arm before §1**, unless the user says to — it would be scored on the counters
  that just failed.
- **Do not shrink the near-pin radius.** It is the clue ladder's supply.
- **Do not quote the failed different-town rate.**
- **Do not tune on S117's 24 openers** — they are the illustration, not the sample.
