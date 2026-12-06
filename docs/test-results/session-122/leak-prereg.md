# S122 — the pre-registered read for the leak-severity gate

**Written before the batch runs.** The arm is
[`ArmRails.leakSeverityGate`](../../../shared/src/commonMain/kotlin/uk/co/zlurgg/game/ArmRails.kt),
**default `false`**, built / tested / left OFF ([[feedback-no-change-on-one-finding]]).

---

## What the arm does

`GameSession`'s leak gate accepts a retry only when it leaks **nothing**, so a strictly better retry
is discarded and the leaking original ships. ON, the two attempts are ranked on
[`LeakSeverity`](../../../shared/src/commonMain/kotlin/uk/co/zlurgg/harness/LeakPolicy.kt):

> **town name > region > country > demonym / language**

compared **tier by tier from the most severe down**, with the count used only as a tie-break *within*
a tier. The viability bar (`named >= MIN_OPENER_NAMED`) is unchanged. The ON acceptance set is a
strict **superset** of OFF's, because an empty profile beats every non-empty one.

**It ranks on the ORDER, never on the list's length.** The corpus holds **two** cases where those
disagree and length would ship the worse opener:

| anchor | shipped today | discarded retry |
|---|---|---|
| Kingston (Ontario) | `['Ontario', 'Canada']` | `['Kingston']` |
| Puerto Escondido | `['Mexican', 'Spanish']` | `['Puerto Escondido']` |

*(The S121 kickoff knew about Kingston. Puerto Escondido is the second, found by the instrument.)*

## Why it was harmless until now

Under greedy a retry is byte-identical to the attempt it retries, so **there was never a better
candidate to discard** — S121 measured 52 retries, 52 inert. Moving the default to sampling made
every retry rail live and **turned a dead branch into a live defect**. That is the causal chain.

---

## The instrument

`tools/leak_severity.py` — validated **both directions on hand-checked answers** before any number
below was read (S102/S103): the five measured pairs must be ACCEPTED, the Kingston pair must be
REFUSED, a clean retry must still win, and an unclassifiable term must be excluded rather than binned
into the least severe tier. Output: `leak-severity-validate.txt`. `LeakSeverityTest` (12 tests)
asserts the same table against the Kotlin classifier.

**Known limitations, stated rather than hidden.**

- **97 games are EXCLUDED** for having no frozen `itinerary-context.json`, so every count is a
  subset. The length view reads **41 shorter / 40 shipped-attempt-0-anyway** against the S121 close's
  43 / 42 — the same defect, two games short of the same denominator.
- The record does not say **which gate** produced a second attempt, so the scan compares the *first*
  attempt against the *last*. Same definition the S121 close counted under.
- The classifier is a **second copy of a matching rule** (`LeakPolicy.kt` is the first). Both are read
  against the same external table; that is what keeps them from drifting.

---

## THE ROWS — written before running

### 1 · PRIMARY: severity of the SHIPPED leak, not its count

Both rows keyed on **what actually shipped**, so they are comparable. Offline replay, sampled arms,
n=258 games where attempt 0 leaked and a retry ran:

| | town | region | country | demonym | none |
|---|---|---|---|---|---|
| as the gate ships it today | **95** | 6 | 30 | 26 | 101 |
| under the severity gate | **64** | 7 | 32 | 44 | 111 |

**Pre-registered expectation: `town` falls and nothing else rises above it.** The arm switches
**63 of 258** games and removes **31 town leaks**; 10 more games ship a fully clean opener. Region
and country rise by 1 and 2 — that is the ladder working, trading a town name down, not a regression.

**A leak the gate cannot reach still ships.** An opener whose *only* attempt leaks a town name and
whose retry leaks the same town is untouched. This gate reduces severity; it does not eliminate
leaks, and it must not be read as though it does.

### 2 · COST: does the arm ship a WORSE opener to avoid a leak?

**This is the row S121's floor arm failed** — it passed its primary row and tripled runaways.
*Pre-register the row the fix could buy its win with, not only the row it should move.*

| corpus-wide | |
|---|---|
| switched to an attempt over 600 words | **8 / 63** |
| switched to an attempt that does NOT end clean | **6 / 63** |
| switched to an attempt 2x+ the shipped length | 10 / 63 |

Worst cases: Halifax **37 → 1,289 words**, Winchester (England) **81 → 1,216**, Cheshire
(Massachusetts) **108 → 1,722**. The arm buys a severity win with a runaway there.

**But a corpus-wide count can describe a dead architecture** (S106). Broken down:

| session | games | switched | switched to a runaway |
|---|---|---|---|
| session-113 | 57 | 13 | 2 |
| session-117 | 10 | 1 | 0 |
| session-118 | 41 | 14 | 2 |
| session-119 | 82 | 19 | 3 |
| session-120 | 18 | 4 | 1 |
| **session-121 — the CURRENT default** | **50** | **12** | **0** |

**On the arm the app actually plays, the cost row is 0 of 12 — and n=12 STEERS, it does not
conclude** (a rate that is 0/12 twice can be 8/30, S118). **This is the row to read first on the
batch.** If it fires at n≈30 the gate needs a second bar; if it stays at 0 the runaway cost belongs
to the older arms, not to this change.

### 3 · CONTROL: openers that leaked NOTHING must be untouched

The gate only runs when the picked attempt leaked, and the ON rule accepts everything OFF accepts. So
**every game whose opener did not leak, and every game whose retry came back clean, must be
byte-identical between the two arms.** `LeakSeverityTest` asserts the subset property;
`compare_arms.py` reads it on the batch. **If it does not hold, the change is reaching further than
intended and nothing else on this page is readable.**

### 4 · HUMAN READ — four axes, BROKEN quoted

A leak fix that flattens the prose is a loss. Quote the **BROKEN** count, not `good`
(two human reads of one batch disagree on ~2 of 12, S118).

---

## What this deliberately does NOT do

- **No second axis.** The user's definition also separates *"I went to Lyon"* from *"the Lyon Opera
  House"* — **how** the name appears, not which unit it names. That needs the match's context, which
  `detectLeak` throws away. Unit type alone repairs every measured case; the context axis gets its
  own read on the ladder this builds.
- **No rung relativity.** A leak is relative to what the player has resolved — naming the country in
  a town-rung clue gives away nothing (user, S121) — but the **opener** is generated before anything
  is resolved, so every tier is still above the player. The clue path records the flag and never acts
  on it (S38); unchanged.
- **No menu filter, no name strip.** Prefer leaks to mush. This changes *which attempt is chosen*,
  never what the model is allowed to say.
