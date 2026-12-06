# S112 raw records — what is tracked and why

`docs/test-results/` is gitignored; these are force-added, per the convention in `.gitignore`.

**Tracked**, because each is the evidence for a headline claim:

- `arm-baseline` — v11, every rail on. The 5/20 degenerate loops live here (Legian's 1,954 words with
  one sentence repeated 145 times; Torquay's 2,094).
- `arm-minimal` — the bracket. Loops 5/20 → 1/20, and the leak set with 9 of 10 anchors changed side.
- `arm-baseline-bonsai-cap-400` — the same arm under Bonsai's 400-token cap. **The evidence that a
  borrowed constant is a rail**: max 343 words, zero over 600, three openers cut mid-sentence.
- `window-repro` — Bilbao and Washington D.C./Shaw, the two games S111 could not run, playing with the
  feed untouched, plus `batch-failures-BEFORE-the-cap.json` recording their prompt sizes.
- `ab-anchors.json` — the 20 captured anchors every arm replays.

**NOT tracked:** `arm-no-retries`. Its entire content is *byte-identical to `arm-baseline` on all
twenty anchors*, which is the finding; the records themselves add nothing a reader could not
reconstruct from `arm-baseline` and that sentence.
