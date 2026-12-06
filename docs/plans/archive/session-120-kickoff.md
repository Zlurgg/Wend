# S120 kickoff — THE PROSE ARMS, THE DEFAULT, AND THE BUDGET

> **S119** ran the placebo (the words do nothing), wrote the verdict, and found the app plays an arm
> nobody has measured since S116. Read:
> [`session-119`](../../dev-logs/sessions/session-119-the-placebo-the-playtest-and-the-verdict.md) ·
> [`the verdict`](../../notes/apple-foundation-model-verdict.md) ·
> [`rotation`](../../test-results/session-119/rotation/README.md).

## STEP ZERO

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest \
          :shared:testAndroidHostTest :shared:iosSimulatorArm64Test
```

**Expect 695 tests, 0 failures — 21 `androidApp`, 641 shared, 633 on Native.**
**Check they actually RAN**: an all-`UP-TO-DATE` pass reports the previous session's XML. `--rerun`
binds to the *preceding* task only, so it takes `:a --rerun :b --rerun :c --rerun`.

---

## 1. THE PROSE ARMS — the half the rotation did not fix

The rotation fixed **grounding** (`named a pin >5 km` 12/27 → 5/27, p = 0.0156) and left the **prose**
where it was: broken 4 → 3, monotony 29 → 24 shared 5-grams, and a new **thinness** failure at the
`EATEN`/`BOUGHT` cells. **The user's stated complaint is the prose, and it is unaddressed.**

Four arms are now registered seeded and have **never run**: `seeded-ban-plain`, `seeded-no-short-note`,
`seeded-no-scoping`, `seeded-minimal`. They subtract scaffold clauses, which is the lever
[[feedback-prompt-tuning-beat-baseline]] and [[feedback-removal-establishes-cause]] describe — **only
removing an element proves it caused a tic.**

**Run them paired against `seeded-rotate`, not against `seeded`** — rotate is the better base on
grounding and the question is now what improves the writing on top of it. One fresh draw, n=30,
`run_ios_arm.sh pass 30 <out> seeded-rotate seeded-rotate-ban-plain …` (they need composing with
ROTATE first; today each is `CALLER` + one rail).

**Pre-register on the rows that matter and NOT on the defect counters** — S117 scored four broken
openers clean on every counter we own. The rows: **corpus monotony** (shared 5-grams, and the worst
frame's game count), **words median** (thinness is a real cost), **grounded/named**, and the **human
four axes with BROKEN quoted**.

## 2. THE DEFAULT — the app still plays greedy

`armRailsNamed(null)` returns `ArmRails.BASELINE`, which is `sampled = false`. Consequences measured
in S119: greedy's repetition signature, and **the leak/viability retry rails are inert** because every
retry is byte-identical without a seed (S111).

**This is a decision, not a fix.** Promoting `seeded` (or `seeded-rotate`) re-attributes every future
record, so do it deliberately, say so in the record, and keep the greedy baseline reachable by name.
The evidence is S112 + S117 (paired n=12) plus three sessions of use — but the formal greedy-vs-seeded
comparison is **still only n=12**, and that is worth saying out loud before changing a default.

## 3. THE CONTEXT BUDGET — now the largest owed item

S118 owed it, S119 added two docs and did not compress. The discipline is
[`session-close.md`](../../notes/session-close.md)'s: **compress each rule to one line, then verify every
trigger survives** in CLAUDE.md or [`lessons.md`](../../notes/lessons.md) before committing the cut.
**Do not archive by surface** — S103's audit found that category nearly empty and archiving would have
unloaded live lessons.

## 4. IF THERE IS ROOM

- **The phone.** No Apple number has ever been measured on hardware. Install, replay a captured anchor
  list, diff against the simulator records. **Byte-identical ⇒ determinism transfers and the quality
  findings hold; different ⇒ the paired-A/B method is simulator-only.** Plus the real per-game cost and
  the thermal curve. **Needs the user and their device.**
- **The clue gate accepts an ungrounded retry** — it detects *named nothing fed* (9 of 21, then 9 of
  23) and keeps it anyway. Refusing the second costs a clue; serving the Leaning Tower of Pisa costs
  the game.
- **The diacritic-blind leak rail** (`LeakPolicy.kt:204`), live and unexercised, one line.

## 5. WHAT NOT TO DO

- **Do not read a batch rate as a property of the arm.** One fixed arm gave 0/12, 0/12, 8/30, 1/30 on
  runaways. Pair on the anchor; never quote the batch rate alone.
- **Do not report an arm from its table.** S119's rotation table implies a collapse and the human read
  says broken 4 → 3.
- **Do not quote `good` across sessions** — only BROKEN has been stable.
- **Do not trust a cost figure** until something has run on a phone.
- **Do not run the guesser-eval** unless the user asks ([[feedback-guesser-eval-explicit]]).
