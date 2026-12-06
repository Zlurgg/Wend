# S121 · Instrument B (the ladder batches) — what the arms can and cannot differ on

**Written BEFORE the batches ran**, from the code rather than from the results.

## Which arm fields reach which generation

`AppleNarrator` takes `sampled` / `temperature` / `nucleus` at **construction** (`OpenerView.swift`
`Engine.narrator`), and `generate()` is the single path behind `opener`, `clue` and `verdict`. So:

| field | opener | clue | verdict |
|---|---|---|---|
| `sampled`, `temperature`, `samplingMode` | ✅ | ✅ | ✅ |
| `retries` (gates `CLUE_GENERATIONS_MAX`, `GameSession.kt:2109`) | ✅ | ✅ | ✅ |
| `openerRail` (`V11_NO_SHORT_NOTE`) | ✅ | ❌ | ❌ |
| `anglePolicy` (`ROTATE`) | ✅ | ❌ | ❌ |

## The consequence — and it is a limit on ONE comparison only

- **`baseline` vs the two sampled arms**: the clue path genuinely differs — different decoder, and
  the clue's second generation goes from inert to live. A clue difference here is readable.
- **`sampled` vs `sampled-rotate-no-short-note`**: **IDENTICAL on the clue path.** Both sample at
  temperature 0.5, `top: 20`, retries on. Their two differences are opener-only.

⇒ **Any clue difference between arms 2 and 3 is NOT a clue-rail effect.** It can only be
  (a) the different opener moving the opener↔clue dedup boundary (S57/S98), or (b) place variance —
  and `runLadderBatch` has no place-matched replay by design (S94), so these are **three independent
  draws** and (b) is large.

**Do not read arm 2 vs arm 3 clue quality as an arm effect.** That is the shape of S119's
*an arm can fire while its mechanism stays inert*, arriving one level down.

## What instrument B is FOR, then

Structure and defects on whole games — does the chain build, does routing fire, do the bands spread,
does the reveal work, what do the clues actually say — plus the only exercise of **the pin reserve**
(the surplus above `OPENER_MIN_PINS = 3`; 348/690 games reserve nothing). Read it for **clue quality,
structure and defects — never as a scored arm comparison** (kickoff §B).
