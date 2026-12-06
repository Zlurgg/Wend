# S122 · draw 2 and the POOLED verdict — the leak-severity gate

Pre-registered in [`leak-prereg-draw2.md`](leak-prereg-draw2.md), written before the run. Draw 1 is
[`leak-read.md`](leak-read.md). Pass: [`leakrank-b/`](leakrank-b), **29 of 30** — Putrajaya failed
with `REFUSED — unsupported language or locale` on both arms, so it is missing from both and the
pairing holds.

---

## FIRST — an INSTRUMENT correction, because draw 2 reported a false FAIL

Draw 2's control row came back **13/14** with `Paris/2nd arrondissement: switched on a game that
never leaked`. **The code was right and the reader was wrong.**

```
Paris/2nd arrondissement   attempt 0  off 0  104w  named 1  leaked []
                           attempt 1  off 1  179w  named 3  leaked ['Paris']    ← viability retry, PICKED
                           attempt 2  off 2   52w  named 5  leaked ['France']   ← leak retry
```

The **viability gate moves the pick before the leak gate runs**, so a game with a clean attempt 0 can
still reach the leak gate with a leaking incumbent. My control row keyed on attempt 0; the leak gate's
incumbent is *the attempt the viability gate settled on*.

Fixed by keying on **the seed offset** — `generate(n)` uses `seedBase + n`, so offset 1 is the
viability retry and offset 2 is the leak retry. The control set is **the games no offset-2 attempt
exists for**, i.e. the ones the leak gate never ran on. *Check the code before fixing the data*
(S102). Recomputed, **both draws PASS**:

| | draw 1 | draw 2 |
|---|---|---|
| games the leak gate NEVER ran on | 14 | 13 |
| …byte-identical across the arms | **14/14** | **13/13** |
| games the gate RAN on | 16 | 16 |
| …the arm switched | 4 | 4 |
| …**switches landing on the leak retry** | **4/4** | **4/4** |

Draw 1's published `15/15` was computed on the wrong key. The verdict does not change; the number
does, and it is corrected here rather than left standing.

---

## ROW 4 · THE TOWN ROW — **draw 1's finding did not replicate**

Draw 1 said the retry re-derived the town **5 times in 5**, and the read called that *"a severity
ladder cannot fix a name the model says twice"*. **Draw 2 says 3 of 6.**

| draw 2 | shipped | retry | |
|---|---|---|---|
| Tutuala | `['Tutuala']` | `['Timor-Leste']` | better — **blocked by the viability bar**, retry named 1 |
| Entebbe | `['Entebbe']` | `['Uganda']` | **switched** |
| Paris/2nd | `['Paris']` | `['France']` | **switched** |
| Seville | `['Sevilla']` | `['Sevilla']` | town again |
| Valletta | `['Valletta']` | `['Valletta','Malta']` | worse — refused |
| Kununurra | `['Kununurra']` | `['Kununurra']` | town again |

Pooled **8 of 11**. **ONE DRAW IS NOT A BAND** (S107), and 5-of-5 was the small-draw version of
8-of-11. `town` shipped, pooled: **11 → 9**.

Tutuala is the one case where a valid severity win was **correctly** declined: the retry cleared the
leak ladder and failed `MIN_OPENER_NAMED`. *The retry must clear BOTH bars* (S99) — working as built.

## ROW 2 · THE COST ROW — **the pre-registered proxy was the wrong instrument**

The rule said: pooled runaway-per-switch ≥ 1 in 5 → not adoptable; ≤ 1 in 10 → noise. **Pooled it is
1 of 8 = 12.5%, which lands in the band I pre-registered as UNDECIDED.**

Except that reading is worthless, and draw 2 is why. Draw 2's switches produced **no runaway at all**
— median words went *down*, 132 → 124 — and the arm's openers are still worse:

| draw 2 | control | arm |
|---|---|---|
| runaways (>600 w) | 1/29 | 1/29 |
| `ends_clean` | 28/29 | 28/29 |
| words, median | 132 | **124** |
| **frame 3x+** (`read_quality`) | **2/29** | **4/29** |
| openers repeating a line 3x+ | 2 | **3** |

**A cost row keyed at 600 words cannot see a 52-word thin opener.** S121 learned that *a length row
cannot see a good short opener*; this is the same blindness pointing the other way, and I registered
the proxy anyway. The damage in draw 2 arrives as **thinness and frame repetition**, and the
pre-registered row is blind to both.

## ROW 5 · HUMAN READ — draw 2 is the mirror image of draw 1

26–25 of 30 openers are byte-identical, so only the four switches are readable. **Draw 1: 3 wins, 1
wash. Draw 2: 0 wins, 3 losses, 1 wash.**

- **St. Augustine — LOSS.** Control is 203 words of real material (Ponce de Leon's Fountain of Youth,
  the animatronic teacher at the Oldest Wooden Schoolhouse, the Schooner Freedom). The arm's 130 words
  carry ***"I felt a sense of wonder" / "of pride" / "of peace"*** — the arc's signature tic three
  times in one opener — plus *"I took a tour of the building, and I learned about its history"* twice.
  Bought for `['United States','American']` → `['United States']`: **one term, same tier.**
- **Paris/2nd — LOSS on prose, real WIN on leak.** Control is the best opener in either arm (Little
  Seoul, Passage Choiseul, the Louis XIV statue at Place des Victoires) and it names **Paris**. The
  arm ships 52 words of flat list — S121's thin-cell failure — and names France instead.
- **Ashland (Nebraska) — LOSS.** 242 readable words → 354 words of *"I went to X. I also went to Y."*
  seven times. Region → demonym, bought with list mode.
- **Entebbe — WASH.** Control is 132 fluent words that put **skyscrapers** in Entebbe and leak the
  town; the arm is 53 telegraphic words that paste *"It was a dump, but the food was authentically
  good"* out of the listing. Town → country is a real win; neither is good prose.

**BROKEN on the changed set: draw 1 was 1 → 1. Draw 2 is 1 → 4.**

---

## THE POOLED VERDICT — **KEEP IT OFF. It is not adoptable as built.**

| pooled, 2 draws, 59 games | control | arm |
|---|---|---|
| control row (gate never ran) | — | **27/27 byte-identical** |
| switches | — | 8 |
| **`town` leaks shipped** | **11** | **9** |
| leak rate | 23/59 | 23/59 |
| switches landing on a runaway | — | 1/8 |
| **human read of the 8 switches** | — | **3 wins · 4 losses · 2 washes** |

**The mechanism is correct and the benefit is real but small: two town leaks in fifty-nine games.**
Every live refusal was right — Kraków, Valletta, Cheongsong County, and Tutuala on the viability bar
— and a gate ranking on list length would have got them wrong.

**What sinks it is a structural fact I did not state before running, and should have:** *the leak
retry is just another sample.* Nothing makes it better prose than the attempt it replaces. The gate's
whole effect is to **take that sample more often**, so it inherits the sampler's variance in
everything except the leak — which is exactly what two draws show: +3/−0, then +0/−3. **Draw 1 was
not evidence the prose improves; it was one draw.**

### What would make it adoptable, and the tension in it

The gate would have to rank the retry on **severity AND prose**, not severity alone — a words floor
and a frame-repetition check, i.e. `OpenerPickKey`. **That is best-of-N by the back door**, and this
project settled the opposite: *best-of-N is a ranker and we only gate failure* (S89/S94). So the
honest options are:

1. **Leave it OFF and accept the leaks** — consistent with *prefer leaks to mush*, and the pooled
   prose cost says mush is exactly what the gate buys.
2. **Re-open the best-of-N decision deliberately**, on the grounds that sampling changed the premise:
   the S89/S94 ruling was made when a retry was byte-identical and a ranker had nothing to rank.
   **That is a real argument and it is a separate session's question**, not a caveat on this arm.

Option 1 is where this leaves it. The 42-of-43 defect is real, the fix for it is correct, and **the
fix is not worth its cost at the prose level.** Recorded, not adopted.
