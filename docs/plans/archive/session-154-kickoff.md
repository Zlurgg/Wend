# S154 kickoff — the process work, on the settled prompt

> **Seeded at S153.** The prompt is settled for now: the process arm is **`seeded-default-joined-past-trim-onway`**
> (S153 [`anatomy-arms`](../session-153-anatomy-arms.md); every screened clause has an Apple status in
> [`prompt-anatomy.md`](../../notes/prompt-anatomy.md) §4b). This is the work deferred from S152, so the batch measured here is a
> baseline: [`session-152-kickoff`](session-152-kickoff.md) §2–§5 **is the brief, unchanged**. Read it there. This
> file adds only what S153 changed.

## What S153 changed in that brief

- **§5's arm is now `seeded-default-joined-past-trim-onway`**, not `seeded-default-joined-past`. Compare the yield with S150's
  14/15 as planned, and **say the prompt moved twice since then** (`-trim` at S152, `-onway` at S153), so it is not a
  like-for-like comparison of the prompt, only of the process.
- **§2, the mask gap, has fresh cases from S153's own reads.** Every broken opener but one across 257 was a mask miss, in two
  shapes `count_mask_misses.py` should be checked against before the fix is built:
  - **a spelling variant:** *"Iguazú"* on an *"Iguaçu Falls"* anchor (×3);
  - **the answer inside a compound or possessive:** *"Pyeongtaekho Lake"*, *"Danyanggang Jando Trail"*, *"St. Mary's"* on
    St. Marys, *"El Malpais Visitor Center"* on El Malpais (×3).
  The records are `docs/test-results/session-153/{pass,confirm}/` (local). **The phrase mask was built for the phrase; these are
  word-inside-a-word and spelling cases**, so validate the fix both directions on the corpus before reading any rate (S102/S103).
- **§3's check gains a row S153 found worth having:** the `bearing` row now in `story_rows.py`, and **recitation**
  (openers copying ≥10 six-word spans of the feed; it lived in S153's scratch, so serialise it this time).
- **§3 also gains a THIN row**, from the user's S153 bar (*"trimming too much gets us back to just 3 statements"*): openers
  ≤85 words and any stop with nothing Pip did there. S153's three-bare-names Canberra shipped on attempt 1 because
  `ends_clean` is the only gate it failed. **Whether the viability gate should catch it** is a question for the record, not a
  change on one finding.

## Carried from S153, not for S154 unless the process work runs short

- **The `-trim2` bisect.** Its system half (S12, S14, S8, S2+S6, S4's list) read like `-trim` in the Canberra probe and is the
  cheap candidate for its own n=30 arm. The task/user half (U14, U15, U16, U1, U9) thins when composed and needs splitting.
- **U18's target does double duty** (focus AND the stock close, ~45 in 167). A rewording that keeps the first job is the
  same shape of fix `-onway` was for *"how you got there"*.
- **`-onway`'s caveat:** blind rank 12–18 against `-trim` (p = 0.36, not pre-registered). The S154 batch read is its next check.

**Host:** macOS 27.2.1 (26B131) through S148–S153. Read `fm-writer --info` first; **a macOS update is a model change** (S132).
