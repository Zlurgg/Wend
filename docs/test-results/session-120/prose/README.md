# S120 — the PROSE arms. Five arms, n=12, paired on `seeded-rotate`

**A SCREEN, not a conclusion.** Four arms with no prior on any; the project's sizing rule is *n=12
steers, n≈30 concludes*. Deliberately smaller than the kickoff's n=30, because these rows are
**distributional** (monotony, length, grounding, the human grade) rather than rare-event rates, and 60
openers can be read in full where 150 would force sampling — which `reading-results.md` forbids.

Base is **`seeded-rotate`**, not `seeded`: rotate is the better arm on grounding (S119, p = 0.0156) and
the open question is what improves the writing **on top of** it. Every arm is a **subtraction**, the
only design that establishes cause ([[feedback-removal-establishes-cause]]).

## The controls

| control | result |
|---|---|
| `feed identical` | 12/12 on all four |
| `task identical` | **12/12** — the rails live in the SYSTEM prompt |
| `system identical` | **0/12** — the arm's declared variable |
| **`angles used`** | **5 on every arm** — the rotation is held constant, not varied |

## THE COUNTERS

| row | base | ban-plain | minimal | no-scoping | **no-short-note** |
|---|---|---|---|---|---|
| words, median | 94 | 101 | 90 | **72** | **122.5** |
| words, max | 274 | **820** | 242 | 144 | 257 |
| worst sentence repeat | 1 | **66** | 2 | 1 | **1** |
| RUNAWAY | 0 | **1** | 0 | 0 | **0** |
| `ends_clean` | 12/12 | 11/12 | 12/12 | 12/12 | **12/12** |
| fed items named, median | 2.5 | 3.0 | 2.0 | 2.0 | **3.0** |
| frame 3×+ | 1/12 | **3/12** | 0/12 | 1/12 | **0/12** |
| named a pin >5 km | 4/12 | 3/12 | **6/12** | 2/12 | **2/12** |

**The monotony row is UNREADABLE at this n and that is a fact about the screen, not the arms.** The
same base arm scored **24** shared 5-grams at n=30 (S119) and **0** here — the *3+ games* threshold is
far harder to hit at 12. A baseline on a different denominator is not a baseline (S107). **Monotony
cannot be screened at n=12**; it is the n=30 confirm's job.

## THE HUMAN READ — all 60, four axes, one sitting

| arm | good | flawed | **broken** |
|---|---|---|---|
| **base `seeded-rotate`** | 6 | 6 | **0** |
| **no-short-note** | **7** | 4 | **1** |
| ban-plain | 3 | 7 | **2** |
| minimal | 4 | 5 | **3** |
| no-scoping | 1 | 9 | **2** |

## WHAT EACH SUBTRACTION ACTUALLY DID

**`ban-plain` — HARMFUL, and it re-earns a rail S92 found inert on Bonsai.** Bangkok ran to **820
words** of *"I walked there because it was the right thing to do."* ×14, and Liepāja produced *"I didn't
eat there."* three times. S92 measured this removal at **no effect on Bonsai** and reverted it only
because the read did not earn it; **on this model it costs a runaway.** A leak rate is a property of
the (prompt × model) pair (S111) — so is a length rail.

**`no-scoping` — HARMFUL, and it makes the thinness worse.** Shortest median in the pass (72 words). It
**recites**: Buckingham reproduces *"built in 1780 and significantly altered and extended in the 1860s
by Sir George Gilbert Scott"* verbatim. And it produced the pass's clearest nonsense — Bangkok's
*"Victory Monument. It's a big building, and it looks like a monument. I thought it was a monument, but
it's just a building."* — plus a **wrong-town** day: *"Today was a beautiful day in Goondiwindi"* on a
**Boggabilla** anchor.

**`minimal` — HARMFUL, and it is the recitation arm.** Gillette reproduced the Wikivoyage listing
including its **editorial voice**: *"It's Walmart, but it has to be listed because everyone, including
all the locals extolling the virtues of buying local still go here… If you enter the Heritage Center on
the door next to the Energy Hall directly on the left are pamphlets, maps…"* That is the guidebook
speaking, not Pip. It also **ungrounds** — `named a pin >5 km` **6/12** against the base's 4 — and
produced three broken games.

**`no-short-note` — the only candidate, and the prediction held.** The short-note framing is Bonsai's
anti-florid rail, written for a model whose failure is *won't-stop*; this model's failure is now a
42-word errand, so it is a compensation rail hindering the arm it was ported into
([[feedback-subtract-dont-port-for-new-model]]). Removing it: **median 94 → 122.5 words**, fed items
named **2.5 → 3.0**, frame 3×+ **1/12 → 0/12**, off-anchor pins **4/12 → 2/12**, and **no repetition or
truncation cost**.

**And the double-duty check came back clean**: `ends_clean` held at **12/12**, so the short-note framing
was *not* holding it up — the closing *"Keep it tight and finish your sentences"* is a separate clause
this arm does not remove ([[project-directives-do-double-duty]], asked and answered).

**Its cost is VARIANCE, not thinness.** San Pedro 205w, Pyin U Lwin 257w, Bangkok 257w and Dharamsala
210w are the richest openers in the pass — but Kumamoto came back **49 words** of *"I walked around X"*
three times, and Mount Rainier 49w. The median rises and the spread widens.

## VERDICT

**Three of four subtractions are harmful, and that is the finding: the v11 scaffold's rails are
load-bearing on THIS model.** They were written for Bonsai and the standing suspicion has been that
they are compensation rails hindering a different model — for the enumerated ban, the scoping rule and
the whole prompt, that suspicion is now **measured false**. Removing them costs runaways, recitation
and grounding. **A removal the read does not earn goes back** ([[feedback-removal-establishes-cause]]):
`ban-plain`, `no-scoping` and `minimal` stay OFF, and now with evidence rather than caution.

**`seeded-rotate-no-short-note` earns an n≈30 confirm** against `seeded-rotate`, and it is the first
arm in the arc aimed at the prose that has not made things worse. **It is a STEER**: broken 0 → 1 at
n=12 is noise, `good` is not comparable across sittings, and **the monotony row — the one the user's
complaint actually turns on — could not be read at this n at all.**
