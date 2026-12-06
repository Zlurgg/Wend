# S127 — the pre-registered read for the clue-drop instrument

> **Written before the batch that will be read with it**, which is the only time a read row means
> anything ([`session-124-prereg`](session-124-prereg.md) for the same discipline, and S121 for the
> case that motivates it: the floor arm passed its primary row and tripled runaways).
>
> The instrument is **`attempt_outcomes`**, a per-attempt log on every clue row —
> `ClueAttempt(outcome, detail, terms)` in `GameRecord.kt`, written by `generateRungClue` in
> `GameSession.kt`, read by `read_ladder.py` under **WHY A DROP DROPPED**.

## What it replaces, and why the old number cannot be re-used

A throw, an empty completion and a completion our own normaliser erased were the same `null` at one
`catch`, so the drop row said *"every attempt came back blank"* — **the `else` of *did anything
leak*, not a measured reason**. A guardrail refusal, a context-window error and an empty completion
were one row on disk.

The collapse also ran the other way: `lastLeaked` was assigned **only on a non-blank attempt**, so a
first attempt that leaked followed by a second that came back blank was written down as *"every
attempt leaked: <terms>"* — attributing the drop to a term the last attempt never produced, and
erasing the blank entirely.

**So the S126 figure is a ceiling on two populations at once.** *"36 of 898 on Apple, 1 of 964 on
Bonsai, 100% TOWN"* counts every row whose note said *blank*, and some unknown share of the
mixed-pair rows were miscounted into *leaked* instead. **The corpus cannot be re-read to fix this**
— the reason was destroyed at the boundary, which is the entire reason the instrument exists. Every
row below is computed on the NEXT batch, against a denominator taken from that batch.

## The rows, before the batch

**Denominator.** Clue rows with `attempt_outcomes != null` — *not* all drops. A `pool empty` drop and
every pre-S127 record carry `null` and are **UNREAD, not zero** (S95). `read_ladder.py` prints the
two counts side by side and this read quotes both.

| # | row | prediction | what would falsify it |
|---|---|---|---|
| 1 | **the three-way split of drops** — `THREW` / `RETURNED_EMPTY` / `BLANK_AFTER_TRIM` | no prediction; this is the measurement | — |
| 2 | **is it the guardrail?** — the `detail` on `THREW`, grouped | *live hypothesis*: a recognisable refusal type dominates | the throws are transport or context-window errors, or there are no throws at all |
| 3 | **does the TOWN concentration survive the split?** | the S126 100%-TOWN figure holds within **each** outcome | one outcome is TOWN-only and another spreads — then they were never one defect |
| 4 | **Apple vs Bonsai, per outcome** | the ~40× arm gap (4.0% vs 0.1%) is carried by ONE outcome, not spread evenly | the gap is even across outcomes ⇒ it is not a model-behaviour story |
| 5 | **the mixed pairs** — drop shapes of length 2 with two different outcomes | non-zero; these are the rows S126 counted in the wrong bucket | zero, and then the old *leaked*/*blank* split was honest after all |
| 6 | **retried-and-served shapes** — served rows with more than one attempt | both `NAMED_NOTHING→SERVED` (the gate serving its own reject) and `LEAKED→SERVED` (the retry rescuing a leak, S121's 88-of-226 at the opener) appear | a served row whose own `leaked` is non-empty — the leak gate is fail-open on a clue, which by construction it is not |

## The decision this batch is FOR

From the S127 kickoff §2, unchanged and stated here so it cannot be re-decided after the numbers
land:

- **If the drops are refusals** — `THREW` with a guardrail-shaped `detail`, or `RETURNED_EMPTY`
  concentrated on Apple at TOWN — then the served `'I was there.'` rows (2 of 1,343) and the ~36
  dropped rows are **one defect with one fix and a ~4% rate**.
- **If they are empty completions with no refusal signature**, they are a **decoder problem** and the
  served rows are **unrelated**; the thin clue stays dropped (S126) and does not come back.

**No third reading is pre-registered.** If the split shows something neither branch describes, that
is a finding to write down and NOT a licence to pick whichever fix the numbers happen to favour.

## What this instrument still cannot see

Stated up front, because a test is blind along every axis it does not measure (S96b):

- **It does not say what the model was asked**, only what came back. A refusal caused by the fed
  slice and one caused by the task line are the same `THREW`; separating them needs the arm split
  in row 4, not this field.
- **It cannot recover a reason from a row that predates it.** The corpus's 36 drops stay
  undiagnosable for good.
- **`BLANK_AFTER_TRIM` is OUR failure, not the model's** — it means the completion had no sentence
  end in it and `trimToLastSentence` returned nothing. Reading it as model behaviour would be the
  S123 mistake of scoring our own deterministic transform as model output.
- **Row 6 is underpowered on any batch that does not retry much.** Quote the count, never a rate — and note that `LEAKED→SERVED` is the clue side of a rescue rate nobody has measured, so it is a NEW number rather than a check on an old one.
