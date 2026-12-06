# S121 · The retry rail's rescue rate — the row that had never had a number

**Instrument:** `tools/retry_rescue.py` (validated both directions before use — see below)
**Source:** the whole Apple corpus, 683 openers. **No new batch was needed.**

---

## The question, and why the old answer was unreadable

The opener has three retry rails — the leak gate, the viability gate, best-of-N. S112 measured
**"0 of 3 rescued"** and the arc has quoted it since. **3 is a denominator nobody checked**, and
*check a control is EXERCISED before reading it* (S106).

The mechanism the number is really about: under **greedy**, attempt N+1 is the same forward pass as
attempt N. The seed moves (S120 watched 836670 → 836672) and the decode does not, so the retry
returns **byte-identical text**. The gate fires, the retry runs, the seconds are spent, and nothing
can change.

## The result

| | games | retries fired | **INERT** | 1st-attempt leaks | **rescued** | persisted |
|---|---|---|---|---|---|---|
| **GREEDY** | 177 | 52 | **52 (100%)** | 46 | **0** | 46 |
| **sampled** | 506 | 255 | **0 (0%)** | 226 | **88 (39%)** | 138 |

**Under greedy the retry rail is 100% inert — 52 retries fired, every single one byte-identical, 0
rescues from 46 opportunities.** It is not a weak rail; it is a rail that *cannot act*, and it is
pure cost: every one of those 52 retries paid a full generation to re-derive the same answer.

**Under sampling it works: 88 of 226 leaked openers come back clean, 39%.**

The n moves from **3 to 226**. **This is one input to the S121 decision, not the decision** — it says
what the retry rails do under each decoder, and says nothing about what the openers READ like. The
human read and the ladder batches are still outstanding; no default changes on this row.

### And the rescue is mostly a real win, not a trade

S120's Bangkok game rescued a `Thai` leak by picking an **820-word runaway**, so a rescue rate that
cannot see the trade would report a win that isn't one:

| of the 88 rescues | |
|---|---|
| pick was CUT (`ends_clean` false) | 3 |
| pick was >2× the length of attempt 0 | 16 |
| **rescued BUT broke it** | **16 (18%)** |
| **clean rescues** | **72 (82%)** |

**82% of rescues are clean.** The trade is real but it is the minority case.

## Validation — both directions, before publishing (S102/S103)

`--validate` runs on two known answers and refuses the number if either fails:

- **POSITIVE** — S120 Bangkok/Pratunam: attempt 0 leaked `Thai`, the pick moved to attempt 1 which did
  not leak but ran to 820 words. Must read **RESCUED** *and* **rescued-but-broke-it**. ✓
- **NEGATIVE** — S113's greedy retries: **6/6 byte-identical** across a moving seed. Must read INERT
  and must report no rescue. ✓

## What this cannot see

- **It is a corpus roll-up, not a paired comparison.** The greedy and sampled rows come from
  different sessions, arms and anchor draws, so *the rescue RATE* (39%) carries all of that variance.
- **But the 100% / 0% inert split is structural, not statistical.** Greedy returning identical text
  on a re-run is a property of the decoder, not a sample — which is why that half of the row does not
  need the paired pass to be believed.
- **`leaked` is the recorded gate's own verdict** (S83 put it in the record so an offline script
  would not re-derive it). This counter inherits whatever that gate can and cannot see — including
  [[feedback-answer-leak-definition]]'s player-relative definition, and S120's open question that
  **nothing separates a FED leak from a RECALLED one**.
