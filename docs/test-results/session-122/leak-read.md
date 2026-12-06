# S122 · the leak-severity pass — the read

**The pre-registered rows are in [`leak-prereg.md`](leak-prereg.md), written before this ran.**
Pass: `docs/test-results/session-122/leakrank`, n=30 fresh anchors, **paired and seeded**.

| arm | rails |
|---|---|
| control | `seeded-rotate-no-short-note` — `ArmRails.DEFAULT` + `deterministicSeed` |
| test | `seeded-rotate-leakrank` — the same, **plus `leakSeverityGate`** |

Verified by the reader: **`arm_rails` differ by exactly `['leak_severity_gate']`.** Both arms drew the
same seeds and generated the same attempts, so the only thing that can differ is **which attempt is
picked** — the experiment is the gate and nothing else.

---

## ROW 3 · THE CONTROL — **PASS**

| | |
|---|---|
| games whose attempt 0 did NOT leak | 15 |
| …byte-identical across the arms | **15 / 15** |
| games whose attempt 0 DID leak | 15 |
| …byte-identical anyway (the gate agreed with the old rule) | 11 / 15 |
| …**the arm SWITCHED** | **4** |

`26 / 30 identical to baseline` in `compare_arms.txt` independently. Nothing reached further than
intended.

**⇒ THE REAL DENOMINATOR IS 4, NOT 30.** The batch is n=30; the arm's effect is measured on the four
games it changed. **That is a steer, not a conclusion** — every row below is n=4.

## ROW 1 · PRIMARY — the mechanism is right and the effect is small

| shipped leak | control | arm |
|---|---|---|
| **town** | **5** | **5** |
| region | 1 | 0 |
| country | 3 | 2 |
| demonym | 1 | 3 |
| none | 20 | 20 |

**Leak rate is unchanged at 10/30 — this arm was never going to move it.** It changes *which* attempt
ships, not whether one leaks.

**`town` did not move, and the reason is the finding.** Of the five town-leaking games, **the retry
re-derived the town name in five of five**:

| anchor | shipped | the retry |
|---|---|---|
| Rochester (New York) | `['Rochester']` | `['Rochester']` |
| Buffalo | `['Buffalo']` | `['Buffalo']` |
| Columbia (South Carolina) | `['Columbia']` | `['Columbia']` |
| Oulu | `['Oulu', 'Finland']` | `['Oulu']` — taken, fewer terms, same tier |
| Kraków | `['Kraków']` | `['Kraków', 'Poland']` — **worse, correctly refused** |

**A severity ladder cannot fix a name the model says twice.** The gate is doing its job; the job is
smaller than the defect. That is the honest limit of this change and it should be stated wherever the
42-of-43 figure is quoted.

**Two REFUSALS on live data, which is the direction a fix is easiest to get wrong:** Kraków above,
and Cheongsong County, where the shipped `['Korean']` (demonym) beat a retry leaking `['South
Korea']` (country). A gate ranking on list length would have taken both.

## ROW 2 · COST — the counters fire, the human read does not

| | control | arm |
|---|---|---|
| runaways (>600 w AND rep 3x+) | 1 | **2** |
| openers over 600 words | 1 | **2** |
| openers repeating a line 3x+ | 2 | **3** |
| worst sentence repeat | 4 | **6** |
| words, median | 95 | 102 |
| `ends_clean` | 29/30 | 29/30 |
| named a pin >5 km | 12/30 | **11/30** |

**Every one of those moves is Bangkok/Phahonyothin, and it is one game.** The arm traded a
`['Thailand']` country leak for a `['Thai']` demonym leak and took a **35-word attempt → 781 words**
to do it.

**But the human read says the control's Bangkok was BROKEN too** — *"I visited the Democracy
Monument… I also visited the Dusit Zoo… I also visited the Children's Discovery Museum"*, 35 words,
one named item: S121's thin-cell failure exactly. The arm's replacement is list mode with 16 named
items and *"It was a fun day, and I learned a lot"* three times. **Two broken openers; the counter
can see one of them and not the other** (S117: a counter that measures defects cannot see a broken
game).

## ROW 4 · HUMAN READ — only four pairs exist to read

26 of 30 are byte-identical, so the four axes are identical by construction on those. On the four
that differ: **3 clear prose wins for the arm, 1 wash.**

- **Oulu — WIN, and on both counts.** Control is a 227-word brochure closing *"I'll definitely be
  back to visit this beautiful city again"*. The arm's is 104 words and concrete: the Automobile
  Museum's truck for a dam company, *"the largest car ever built in the Nordic countries"*.
- **Franklin (Pennsylvania) — WIN.** Control pastes three Wikivoyage chunks, one of which reads *"a
  large boulder in the northwestern part of the U.S. state of Pennsylvania"* — the leak arrives
  inside an encyclopedia weld. The arm's version drops it and narrates.
- **Mexico City/Chapultepec — WIN.** Control opens cold on *"The Basilica … was an awe-inspiring
  sight"*; the arm has the drizzle, the market, tacos al pastor.
- **Bangkok/Phahonyothin — WASH.** BROKEN either way, thin against runaway.

**BROKEN on the changed set: 1 → 1.** The counter row moved; the human row did not.

---

## VERDICT — **KEEP IT OFF, and it is not a rejection**

Not adopted, on three grounds:

1. **n=4.** The pairing that makes the control row clean is the same thing that shrinks the effect
   set to four games. *A rate that is 1/4 is not a rate.*
2. **The primary row did not move.** `town` 5 → 5, and the mechanism cannot move it, because the
   model re-derives the town name on the retry 5 times in 5.
3. **The cost row fired on the counters** — one game, already broken, but the trade it made
   (thin → 781-word list) is the failure S113 named and S121's floor arm was rejected for.

Not rejected either: the gate behaved **exactly as designed on every live case**, including the two
refusals that a length-ranking rule would have got wrong, and the three switches it did make are all
better prose than what shipped.

**What would decide it** — in rough order of value:

- **A second draw.** 1-of-4 cannot size a runaway trade; the offline replay's 8-of-63 says it is real
  and the S121-arm slice of that replay said 0-of-12. Those three numbers do not yet agree.
- **A `ends_clean` / length bar on the retry.** On this batch it keeps Oulu, Mexico City and Franklin
  and refuses Bangkok — turning the pass into a clean win at zero measured cost. **It is a new rail
  and must be earned**: build it, leave it OFF, pre-register it. `ends_clean` alone would not be
  enough (it is only *does it end on a full stop*, and Bangkok's 781-word runaway ends clean).
- **The town half needs a different instrument entirely.** Five in five is not a gate problem.
