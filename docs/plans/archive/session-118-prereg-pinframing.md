# S118 — the pre-registered read for `PinFraming`

**Written before the arm has ever run**, which is the whole point: *a pre-registered check nobody can
compute is not a check* (S98/S101), and *"do not change on one finding"* means **build it, test it,
leave it OFF, pre-register the read** ([[feedback-no-change-on-one-finding]]).

The arm is `ArmRails.pinFraming` — `STOPS` (S88–S117, the default) against `PASSED`, which lifts the
near-pins out of *"Things you saw and did today:"* into *"Landmarks you passed today:"* directly
above it. **The heading is the only thing that moves.** Same pins, same order, same
`renderNearPinLine` text, same primacy slot.

## The finding it is built on

S117 read *"I spent the day in Southampton"* on an **Eastleigh** anchor and called it a feed defect
on n=1. S118 checked every wrong-place stop in the twelve `arm-seeded` openers against the message
that produced it:

| anchor | the stop it opened on | fed? | km |
|---|---|---|---|
| Eastleigh | Port of Southampton | **fed** | 7.8 |
| Visegrád | Pilis Mountains, then Vác Cathedral | **fed** | 6.8, 12.3 |
| San Francisco / Union Square | Pink Triangle Park, then Lake Merritt (Oakland) | **fed** | 4.2, 12.7 |
| Chicago / Far Southeast Side | Fountain of Time, then White City (demolished 1934) | **fed** | 12.0, 11.4 |

**Every one fed, none recalled, all at primacy, used in pin order.** `pin_placement: FIRST` in all
twelve. The pin descriptions name the wrong town themselves — *"located in the city of Vác"*, *"in
East (Andrews) Park, Southampton"* — so the model is being obedient, not unreliable.

Two independent corroborations:

- **Dose response.** 0 wrong-place games among the five anchors fed **one pin or none**; roughly five
  among the seven fed **two or more**. The pins used safely sat at 0.2 and 0.7 km; every pin used
  wrongly sat at 4.2 km or beyond.
- **Decoder invariance.** `tools/read_quality.py` reads `named a pin >5 km` as **4/12, 5/12, 4/12**
  across `baseline`, `seeded` and `seeded-nucleus`. No decoder setting touches it, because it is not
  a decoder problem.

## How to run it

**Paired, fresh anchors, both arms on `seeded`** — *match the arms on generation policy, subtract only
the rails* (S112), and `seeded` is what makes a replay seed-matched (S113). `run_ios_arm.sh pass`
draws its own list and never reuses it ([[feedback-fresh-anchors-each-pass]]).

**n=12 steers, n≈30 concludes.** Apple is byte-deterministic per (place × prompt), so **any place that
flips is a real difference** — read *which* places flip, never the rate (S116/S117).

## The rows, and what each one would have to show

Read the control rows **first**. Nothing below them is readable until they pass.

| row | tool | pre-registered expectation |
|---|---|---|
| `feed−menu identical` | `compare_arms.py` | **12/12.** The country line, date and weather must not move. |
| `menu identical` | `compare_arms.py` | **0/12 by design** — the pin block is this arm's declared variable and now sits inside the menu split. 12/12 here would mean the arm did not fire. |
| `system identical` | `compare_arms.py` | **12/12.** This is not a prompt arm. |

**The primary read:**

| row | tool | what would count |
|---|---|---|
| `named a pin >5 km` | `read_quality.py` | The arm's target. It is flat at 4–5 of 12 across every decoder arm; **PASSED moving it down is the result.** |
| **which places flip** | the records | Named, not counted. Eastleigh, Visegrád, SF and Chicago are the four that motivated it. |
| the human read, four axes | `reading-results.md` §1 | **Full, comparative, and reported as good/flawed/broken counts.** The counters are new and neither of them sees recitation. |

**The cost read — the rows that would kill it:**

| row | tool | the failure it would show |
|---|---|---|
| **pins named at all** (`pins` column) | `read_quality.py` | **The channel going dark.** A pin merely *passed* may stop being named. S88 measured a fed pin named in 5–6 of 8 openers against a 19% baseline for an ordinary listing; that lift is the channel's entire value. **A large drop here is a worse outcome than the defect** — mush is the enemy ([[feedback-answer-leak-definition]]), and the clue ladder is fed from the same pins. |
| `fed items named, median` | `compare_arms.py` | Grounding falling away generally, not just on pins. |
| `openers leaking` | `compare_arms.py` | A landmark reframed as *passed* is still a fame leak, and **that is accepted** (user, S105) — recorded, not a veto. |

## What would falsify the hypothesis

- Wrong-place stops **persist under PASSED at the same places**. Then the heading is not what the
  model is keying on, and the next candidate is the split by distance — which needs a constant, and
  a constant needs a job (user, S112).
- Wrong-place stops fall **and pin naming collapses with them**. That is not a fix; it is the channel
  being switched off by another name. The honest read would be that the pins cannot serve both
  surfaces from one block, and the split becomes the live option.

## Known limits of this read, stated in advance

- **Neither new counter sees recitation.** Port Campbell is near-verbatim guidebook prose and scores
  clean on both. `reading-results.md` §3 names it and **nothing in this harness measures it.**
- **`off-anchor %` is the weaker row** — it misses Visegrád, whose share is diluted by seven menu
  items named after the three out-of-town pins. **Read `farthest`, not the share.**
- **Corpus monotony must not rank the arms.** It orders `seeded-nucleus` best, and nucleus is
  recorded dead. It tracks sampling entropy, not quality.
- **The GUIDE axis stays eyeballed this session.** The guesser-eval was offered and declined
  ([[feedback-guesser-eval-explicit]]), so `reading-results.md` §1–§3 is the whole instrument for it.

---

# Addendum — the n≈30 pass, registered before it was read

The n=12 pass **steered**: the target row moved 6/12 → 2/11 and the human read went 6 broken → 0.
`n=12 steers, n≈30 concludes`, so this is the conclusive draw. **Fresh anchors** — the n=12 list is
never reused ([[feedback-fresh-anchors-each-pass]]).

**The two draws are judged INDEPENDENTLY, not pooled.** Replication across two independent draws is
stronger evidence than one pooled n=41, and the standing rule is to judge each draw on its own. The
question this pass answers is *"does the n=12 result reproduce?"*

## The numbers to beat, stated before the run

| row | n=12 `seeded` | n=12 `seeded-passedpins` |
|---|---|---|
| named a pin >5 km | 6/12 | 2/11 |
| pins named, total | 16 | 4 |
| menu items named, total | 31 | 40 |
| human read | 2 good / 4 flawed / 6 broken | 2 / 9 / 0 |
| games lost | 0 | 1 |

**Predicted, so it can be wrong:** the target row reproduces (the arm roughly halves or better the
rate of naming a distant pin); the cost row also reproduces (pin naming falls by more than half); the
human read shows fewer broken games on the arm but no more good ones. **If the target moves and the
cost does not, that is a better result than n=12 gave and it changes the recommendation.**

## THE NEW ROW — the locale refusal, and whether it is arm-correlated

S118's n=12 lost **one** game on the arm and **none** on the control, and the diagnosis is
`REFUSED — unsupported language or locale` on a Hungarian-content prompt whose only difference from
the accepted control was **29 characters of heading**. The guardrail fails CLOSED and costs the whole
game.

**This is a platform property, not obviously an arm property, and n=12 cannot tell the difference.**
One loss against zero is exactly what an independent ~3% refusal rate looks like at n=12.

**Pre-registered:**

- **`games that RUN`, both arms.** If both lose a similar number, the refusal is a property of the
  MODEL on multilingual feeds and belongs in the breakpoint map, not in this arm's cost.
- **If the arm loses systematically more**, the heading is perturbing prompts across the refusal
  boundary and that is a **real cost of the arm**, which the n=12 read could not charge it.
- **Which anchors refuse, on which arm.** A refusal on an anchor whose feed is not in English is the
  hypothesis; a refusal on an English-language anchor would falsify it.

**Do not read a lost game as a defect in the prose.** It is a different failure with a different fix,
and merging them is the threshold error S96b/S113 keep re-teaching.
