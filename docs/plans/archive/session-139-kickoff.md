# S139 kickoff — BUILD THE GENERATOR

> **The plan is [`web-generator-kmp`](../web-generator-kmp.md) §2 — build it as written.** S138's record:
> [`session-138`](../../dev-logs/sessions/session-138-the-web-plan.md).
> **Scope: the generator and the mask-miss count. Not the module split, not the page** (S140, S141).

## 0 · Settled by S138 — do not re-derive

- **`generator/` is a JVM app on `projects.shared`.** F4 found no app-side dependency; `shared` changes only
  by what §2 lists.
- **Apple is the only writer.** `--writer` accepts `apple`. No Bonsai writer until asked.
- **The arm is `armRailsNamed(null)!!`, explicitly.** `buildGameSession` still defaults to `BASELINE`.
- **F7's read was OK** (user). The writer stands.

## 1 · Build

§2's table, and the four things the S138 review added, which are the easy ones to lose:

1. **`FmWriterNarrator` moves to `generator/`;** `HeadlessGameRead` loses its `wendFmWriter` branch and stays
   the fake-writer check.
2. **Timeouts are `n × 5 min`** for capture and for generate.
3. **Completion counts written records against captured anchors.** `runLadders` reaches `BATCH_DONE` through
   per-game failures, so fewer records than anchors prints which and exits non-zero, keeping what was written.
4. **A fresh draw refuses an `--out` holding `ab-anchors.json`.** Capture reaches `BATCH_DONE` on a failed write.

**Exit:** `wend-gen --writer apple --fm-writer <binary> --n 2` writes two records on a fresh draw; the key-diff
against F7's record is empty wherever an array is non-empty on both sides, **read from the output**.
The 824 / 783 / 780 suites still pass, read from the XML reports.

## 2 · Then, before any real batch

**Count the mask's misses** (*Dorrigo Rainforest Centre*, the accented *Santo Niño de Cebú*): read-only, over
the S133/S136 Apple records. *Probe the data before picking the fix*; until the count says otherwise the
review gate rejects them.

## 3 · Carried, not this session

macOS 27 deprecations (app and `fm-writer` move together, by differential) · the grapheme vs UTF-16 cap (note
only) · sizing the off-anchor stop (only if the user asks) · the §3f count for sprawling cities and big parks (S141).
