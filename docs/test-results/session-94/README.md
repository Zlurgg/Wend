# Session 94 test results

## `broken-reset-run/` — the ladder batch's first run, and why it is kept

Ten games from the **first** `runLadderBatch`, plus the two manual games that preceded it (Adelaide,
El Hierro). **The batch was broken**, and this is the evidence for the finding rather than a usable
read: it entered each game with `_state.update { it.copy(phase = ASKING, …) }` instead of a fresh
`GameState`, so `rungIndex`, `guessesAtRung` and `chain` carried across. Nine of ten games were
routed against game 1's chain (`United States → California → Point Reyes`) and played a single guess
each.

Read it with the reader, which flags the signature by name:

    python3 tools/read_ladder.py docs/test-results/session-94/broken-reset-run

    !! 11 game(s) resolved NO chain
    !! 10 game(s) played <=1 guess — check the per-game reset (S94 beginGame)

**Two things in here are still worth reading**, because they predate or survive the bug:

- **`game-*-point-reyes-national-seashore.json`** — game 1, the one game that ran correctly. A full
  3-rung descent: three wrong-country misses, reveal-and-advance, an earned advance into the region
  rung, an earned advance into the town rung, then a bullseye. The within-rung bands spread properly
  at `span=3134`.
- **`game-*-el-hierro.json`** — 323 words, `ends_clean=false`. The truncation case that prompted
  `trimToLastSentence`; every truncated attempt in the whole corpus sits at 303–343 words.

The fix (`GameSession.beginGame`) and its regression tests (`LadderBatchTest`, which fails 5 of 7
when the bug is reintroduced) landed the same session. A clean batch has not been run yet.
