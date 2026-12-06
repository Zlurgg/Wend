# S117 — the menu filter, pre and post revert

**Written and committed BEFORE the batch returned.** A pre-registered check nobody can compute is not
a check (S98/S101), and a read invented after seeing the table is not a read.

## What is being compared, and why it needed an arm

S116 built `withoutAnchorNamedItems` — drop menu items named after the anchor, excise the anchor from
the descriptions that survive — and wired it into the fetcher unconditionally. S117 reverted that
(`b567200`): it is against a standing user preference, restated at the S116 close as *"I'd rather it
have leaks and sometimes games are just easy, than they just become mush."*

**A revert nobody runs is an assertion.** The user's instruction: *"make sure we are comparing runs
pre and post reversions."*

**Every S116 number is the filter-ON side, verified rather than inferred:** 0 of 278 fed items across
`ladder-baseline-10` and `-10-b` carry the anchor's name. Nothing sits on the OFF side.

`dfbebe5` puts the filter behind `ArmRails.menuFilter`, default `false`, so both states run from one
binary. Two binaries would make the arms differ by a rebuild — *when two arms exist to be compared,
the wiring is part of the experiment* (S111).

    tools/run_ios_arm.sh pass 12 docs/test-results/session-117/menu-filter baseline menu-filter

Both arms GREEDY: matched on generation policy, only the rail subtracted (S112).

## The pre-registered read

### 1. Validity, before any scored row

| row | required | if it fails |
|---|---|---|
| `feed−menu identical` | **12/12** | an input drifted; nothing below is readable |
| `system identical` | **12/12** | the arm moved the prompt and is not this arm |
| `task identical` | **12/12** | same |
| `menu identical` | **< 12/12** | the filter never fired — *unexercised*, not *ineffective* (S106) |

### 2. The denominator is NOT 12

The claim is over the places whose menu the filter actually changed: **12 − `menu identical`**. S116's
corpus says the anchor's name is in some item name in 61% of games, so ~7 of 12 is the expectation.
**Fewer than 4 exercised ⇒ the pass is underpowered and this file says so instead of reading it.**

### 3. The finding is a SET, not a rate

Apple openers are byte-deterministic per (place × prompt) — 15 of 15 over three replays
([`REPEAT-README`](../session-116/REPEAT-README.md)) — so **any place that flips is a real difference**
and n sizes the generalisation, not the signal. Read *which places flip*, never the rate (kickoff §7).

- **clean → LEAK** when the filter is removed: what the revert costs.
- **LEAK under both**: the filter did not buy the leak off — S116's own Palenque case, where a 5-item
  filtered menu leaked "Palenque" anyway.
- **LEAK → clean**: the filter working as designed.

### 4. The other half of the trade

`menu items fed, median` and `fed items named, median`. A filter that drops a town's eponymous venues
pays in items the player never gets to work from. Both halves on one table or only one is visible.

### 5. What would change the decision — stated in advance

The revert is the **user's call on a design preference**, not a hypothesis, so a result cannot
overturn it by itself. What the batch can do is say what the preference costs:

- **Filter removes leaks on most exercised places, cheaply** ⇒ report that the preference has a real
  price, and hand the number to the user. Do not re-ship it.
- **Leaks survive the filter** (Palenque's shape) ⇒ the filter was never the mechanism; §3 of the
  kickoff already says the leak is fed verbatim as the country and the demonym, which
  `anchorOwnNames` deliberately excludes.
- **Filter costs items and removes nothing** ⇒ the revert is free and the S106 ⇒ was simply wrong.

**Not in scope:** a new leak rail, and leak enumeration (kickoff §8).

---

# RESULTS — `pass 12`, `baseline` vs `menu-filter`, 2026-09-05

Raw records: `arm-baseline/`, `arm-menu-filter/`, with `ab-anchors.json` and the frozen
`itinerary-context.json` beside them. Read with `python3 tools/compare_arms.py
docs/test-results/session-117/menu-filter/arm-*`.

## 1. Validity — the pre-registered gate, passed

| row | required | got |
|---|---|---|
| `feed−menu identical` | 12/12 | **12/12** |
| `system identical` | 12/12 | **12/12** |
| `task identical` | 12/12 | **12/12** |
| `menu identical` | < 12/12 | **1/12** |

**The arm is well exercised: 11 of 12 places had their menu changed** (expectation was ~7), and the
anchor's own name went from the fed menu in **11 of 12** baseline games to **0 of 12** filtered ones.
The filter did mechanically what it claimed to do.

**Determinism held.** No game had an identical menu and different text. `Tarra-Bulga National Park` —
4 menu items, nothing to drop — came back **byte-identical on both arms**, which is the control this
pass gets for free. So every difference below is real, and n sizes the generalisation.

## 2. The headline, and it is not the leak count

| row | baseline (OFF) | menu-filter (ON) |
|---|---|---|
| openers leaking | 5/12 | 3/12 |
| **menu items fed, median** | **18.0** | **15.0** |
| fed items named, median | 2.0 | 2.0 |
| RUNAWAY (>600w AND rep 3x+) | 2 | 2 |
| ends_clean | 11/12 | 10/12 |
| words, median | 132.5 | 177.0 |

**EVERY LEAK IN BOTH ARMS WAS FED TO THE MODEL VERBATIM.** Traced term by term against the actual
prompt: 9 of the 10 leaked terms across both arms appear in the fed menu. This is S116's Tromsø
finding reproduced at n=12 on a fresh draw — **no prompt wording stops a model repeating a sentence
we hand it**, and it is now a corpus result rather than an illustration.

## 3. The tenth term is the finding: **the rail is diacritic-blind and the model is not**

`Riga` under the filter leaked **`Riga`** — its own name — with the name removed from every menu item
the filter could see. It is not model recall. The menu still held:

    - Rīga City Day — Traditional weekend of celebrating a city…
    - Rīgas Lāzertags

`anchorOwnNames` matched ASCII `Riga`, dropped those items' ASCII siblings, and **left `Rīga`
standing**. The model folded the diacritic itself and wrote *"Today was a rainy Saturday in Riga."*

**The repo already owns the fix and does not apply it here.** `foldDiacritics` is an `expect/actual`
pair used by `namedInOpener` (`GameSession.kt`) — so **the grounding check and the leak rail disagree
about what counts as the same word**. That is *a rail with two matching rules has two answers to one
policy question* (S81/S101/S102), on a new axis.

**Not fixed in this session.** The filter is reverted, so the live surface is narrow, and the kickoff
forbids adding leak rails (§8). Recorded so the next reader does not re-derive it as "recall".

## 4. What the filter actually bought, and what it cost

Anchor-own-name leaks **3 → 1**; country and demonym leaks **3 → 3**, exactly as designed
(`anchorOwnNames` excludes them). The two arms' remaining leaks are `American`, `Japan`, `Latvia` —
terms the filter is built not to touch.

**But the mechanism cannot be separated from reshuffling, by construction.** The filter's only way to
act is to change the prompt, and a changed prompt re-rolls a greedy generation wholesale:

| anchor | baseline | menu-filter |
|---|---|---|
| Fall River | **1068w n10 LEAK** | 110w n2 |
| Melbourne/Eastern | 440w n11 LEAK | 88w n2 |
| Sydney/Darling Harbour | 122w n5 LEAK | 74w n2 |
| **Minot** | **115w n3** | **1610w n9 cut** |
| Nanao (Japan) | 80w n1 | **214w n1 LEAK** |

All three rescues are openers that got dramatically **shorter and named far fewer items** — consistent
with *the model that uses the feed more, leaks more* (S116). And the filter **created a runaway**
(Minot, 115w → 1610w) and **created a leak** (Nanao). The runaway *rate* is 2 either way; the *set*
moved — Fall River out, Minot in. *A rate and a set are different findings* (S112).

**The cost is the median 3 menu items S116 predicted** — 18 → 15 — with Sydney losing 6 of 21 and
Santa Monica 4 of 15.

## 5. A residue check that came back NEGATIVE, recorded because it looked positive

Filtered menus contain *"a monument located in , Latvia"*. That looks like the filter's excision
residue (S102/S103). **It is not.** Baseline **23** residue hits across 9/12 games, menu-filter **22**
across 8/12 — the filter is not the source. It comes from the near-pin redaction, which runs on
**both** arms, so it is a **pre-existing defect on the shipping path**: ~2 stranded excisions per game
in what the model is handed. Not this session's, and now on the record.

## 6. Verdict against §5 of the pre-registration

**Outcome (b), with (a) partly true.** Leaks do survive the filter in Palenque's shape — Riga printed
its own name through it. The filter does move anchor-name leaks 3 → 1, so the preference is not free;
but it buys that by reshuffling every generation, costs a median 3 fed items, and in this draw it
manufactured one runaway and one new leak.

**The revert stands** — it was a design call, not a hypothesis, and nothing here overturns it. What
this batch adds is the price tag and, more usefully, the diacritic finding in §3.
