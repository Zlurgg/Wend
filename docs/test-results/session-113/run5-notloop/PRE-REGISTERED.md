# S113 run 5 — pre-registered BEFORE the batch returned

`pass 12 … sampled sampled-notloop` · both arms sampled at t=0.5, same prompt, same decoder.
**The only difference is which of the model's outputs the harness keeps.**

Runs 1–4 all varied the model's inputs. This varies ours.

## ⚠ WHAT THIS ARM CAN AND CANNOT MOVE, STATED FIRST

The `notLooping` term can only act on a game where **all three** hold:

1. a retry fired at all (the viability or leak gate), **and**
2. the attempts produced genuinely different text, **and**
3. exactly one of them loops.

Across runs 1–4 that conjunction held on **14 of 68 games ≈ 21%**. At n=12 the arm is therefore
expected to differ from its control on **two or three games**, and to be byte-identical on the rest.

**So the batch-level RUNAWAY row cannot move enough to read, and no claim will be made from it.**
This is stated in advance rather than discovered afterwards (S98/S101).

## What IS readable, with a denominator that can be computed

| row | the read |
|---|---|
| **games where the two arms differ at all** | the denominator — how often the choice arises in the wild |
| **of those, did `notloop` keep the less repetitive attempt** | **must be all of them** — the unit test says the comparator does this, and this is the check that it fires on a real device rather than only in a test |
| **`fed items named`** | **the price, and it is paid by construction** — the discarded attempt names more, always. The question is how much |
| `ends_clean`, leak | must not move; the term sits *below* both in the key |

**The mechanism is already proven and is not what this run tests.** `OpenerPickKeyTest` pins the
ordering on the recorded Cape Town case in both directions. What a device run adds is that the rail
is *reached* — a compile-verified change is verified against the one failure that cannot occur (S104).

## The prediction

- The arms differ on **2–4 of 12** games.
- On **every** differing game, `notloop` holds the less repetitive attempt.
- **`fed items named` falls** on those games. That is the trade, not a defect: a rising `named` count
  can still be a loss ([[feedback-list-vs-story-5050]]) is the whole basis of the change.
- `ends_clean` and the leak are unchanged.
- `feed identical` 12/12, `system identical` 12/12, `task identical` 12/12 — **no input moves at all**;
  this is the first arm of the session where the model is fed byte-identical prompts on both sides.

## What this run is NOT

**Not an adoption.** [[feedback-no-change-on-one-finding]] — the finding is one session old, the
sign test behind it is p=0.057, and the price is grounding on a model already measured thin. Built,
tested, left OFF, pre-registered, and handed to the next session with a number attached.
