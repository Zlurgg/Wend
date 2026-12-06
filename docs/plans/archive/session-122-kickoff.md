# S122 kickoff — CLOSING OUT LEAKS: the gate is binary and the leaks are not

> **S121** moved the default off greedy (BROKEN 14/30 → 6/30, replicated 11/30 → 5/30) and made the
> retry rails live for the first time. **The first thing that exposed is that the leak gate cannot
> take a partial win.** Read:
> [`session-121`](../../dev-logs/sessions/session-121-the-default-and-the-length-row.md) ·
> [`human-read`](../../test-results/session-121/human-read.md).

**The session closes out leaks.** It comes from four games the user played on the new default, not
from a batch.

---

## STEP ZERO

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest --rerun \
          :shared:testAndroidHostTest --rerun :shared:iosSimulatorArm64Test --rerun
```

**Expect 686 tests, 0 failures — 21 `androidApp` + 665 shared, 657 of them on Native.**
*(686 = 21 + 665. **Add them up.**)* **Check they RAN** — verify the XML mtimes; an all-`UP-TO-DATE`
pass reports the previous session's results, and `--rerun` binds to the *preceding* task only.

---

## 1 · WHAT A LEAK IS — settled by the user at the S121 close, and it narrows the target

> ***"Saying in Mongolia after the user has got that they are in Mongolia is not a problem — same with
> states / regions. If they get named in a clue that is the rung below them they aren't an issue."***

**A leak is relative to the rung the player has already resolved.** Reaching the TOWN rung *means* the
country was won, so a town-rung clue naming the country gives away nothing.

⇒ **Do not count a unit at or below the player's current rung.** Ulaanbaatar's town clues saying *"in
Mongolia"* are correctly `anchor_leak = false` and **need no fix**. The clue path records the flag and
never acts on it (S38) — **that is still right**, and this session must not change it.

**The corollary is the whole session: leaks have a SEVERITY ORDER.**

> **town name > region > country > demonym / language**

Nothing in the code knows that order. `detectLeak` returns a list of terms and every consumer treats
the list as a boolean.

## 2 · THE DEFECT — 42 of 43 strict improvements are discarded

`GameSession.kt` (~4054) accepts a leak retry **only when it leaks nothing at all**:

```kotlin
if (retryText != null && retryLeak.isEmpty() && named(retryText) >= MIN_OPENER_NAMED) { … }
```

So a retry that is **strictly better** but not perfect is thrown away and the original ships.
Measured across the sampled corpus — games where attempt 0 leaked and the retry also leaked:

| | |
|---|---|
| retry leaked **fewer** terms (strict improvement) | **43** |
| …of those, **shipped attempt 0 anyway** | **42** |
| retry leaked the same count | 89 |
| retry leaked more | 32 |

| shipped | discarded |
|---|---|
| `['Ulaanbaatar', 'Mongolia']` | `['Mongolian']` |
| `['Chipping Norton', 'English', 'United Kingdom']` | `['United Kingdom']` |
| `['American', 'Americans', 'Chicago']` | `['Americans']` |
| `['Bandung', 'Indonesia']` | `['Indonesia']` |
| `['Cheshire', 'Massachusetts']` | `['Massachusetts']` |

**The rule was harmless under greedy** — a retry was byte-identical, so there was never a better
attempt to discard. **The S121 default change made retries live and turned a dead branch into a live
defect.** That is the causal chain to state in the record.

## 3 · THE CARE THIS NEEDS — and it is where the session could go wrong

- **A COUNT IS NOT A SEVERITY.** *Kingston (Ontario)* shipped `['Canada','Ontario']` and discarded
  `['Kingston']` — **fewer terms, but the discarded one names the TOWN.** A fix that ranks on list
  length would ship the worse opener there. **Rank on the ORDER in §1, not on `size`.**
- **The rate is already DOWN, and the problem is severity.** The new default leaks **7/30** against
  baseline's 19/30. Do not "fix" a rate that improved; fix which leak ships when one does.
- **PREFER LEAKS TO MUSH** ([[feedback-answer-leak-definition]]) — the enemy is mush and exposure is
  an accepted cost. **Never menu-filter, never name-strip**; S116 built exactly that and S117 reverted
  it. This session changes *which attempt is chosen*, not what the model is allowed to say.
- **`detectLeak` and `namedInOpener` normalise differently** — `Rīga` passed a filter for `Riga`
  (S117). Any severity classifier inherits that, so **fold diacritics on both sides**.
- **Build it, test it, leave it OFF, pre-register the read** ([[feedback-no-change-on-one-finding]]).
  A user report plus a structural count are not a finding.

## 4 · THE PRE-REGISTERED READ

Write it before running.

1. **The primary row: severity of the SHIPPED leak**, not the count. `town` shipped when a
   lower-severity alternative existed should go to **0** by construction — verify it does.
2. **The cost row: does the arm ship a WORSE opener to avoid a leak?** Accepting a partial retry means
   accepting its prose. Watch `words`, `ends_clean`, `named` and the runaway count — S121's floor arm
   bought its primary row at the tail and only a pre-registered second row caught it.
3. **The control: openers that leaked NOTHING must be untouched.** The gate only runs when attempt 0
   leaked, so ~23 of 30 games should be byte-identical to the default arm. **If they are not, the
   change is reaching further than intended.**
4. **Human read, four axes, BROKEN quoted.** A leak fix that flattens the prose is a loss.

## 5 · IF THERE IS ROOM

- **The leak-provenance counter** (S120) — nothing separates a leak the FEED handed over from one the
  model RECALLED, and four sessions of *"every leak was fed verbatim"* rest on the unasked question.
  The records hold both halves. **Validate both directions before publishing a number.**
- **The name-strip leaves visible residue on a player surface** — *"the Archdiocese of -Yarmouth"*
  (`Halifax` cut from *Halifax-Yarmouth*), *"a public square in , Denmark"*. The S102/S107 rule covers
  a leftover **sentence**; these are leftover **punctuation inside a name**, which it does not reach.

## 6 · CARRIED, NOT THIS SESSION

Pointers only — the evidence is in
[`session-121`](../../dev-logs/sessions/session-121-the-default-and-the-length-row.md) §5–6 and
[`carried.md`](../../notes/carried.md); do not restate it here.

**One clue reveal in three serves NOTHING** (supply, arm-independent — the biggest clue defect in the
corpus) · **does the opener tell a DAY or an itinerary** (`EATEN`/`BOUGHT` produce a receipt; no
instrument sees it) · **`i felt a sense of`** resists prompt, decoder and composite alike · **the
display cap** is built and OFF **with no question** — give it one or park it out loud · **no Apple
number has ever run on a phone**.

## THE DEFAULT, FOR THE RECORD

`armRailsNamed(null)` is **sampling + `ROTATE` + `V11_NO_SHORT_NOTE`** since S121. `baseline` and `v11`
remain reachable **by name**, and **every Apple number before S121 was measured on `baseline`** — say
which arm when quoting one. The bench keeps `deterministicSeed` for paired passes; the product does not.
