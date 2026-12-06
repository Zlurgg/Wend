# S117 — the decoder pass, and the human read that outranks it

`tools/run_ios_arm.sh pass 12 docs/test-results/session-117/decoder baseline seeded seeded-nucleus`

Controls perfect on both arms: `feed identical 12/12`, `feed−menu` 12/12, `menu` 12/12, `system`
12/12, `task` 12/12. **Only the decoder moved.**

## 1. The counters — `seeded` wins outright

| row | baseline (greedy) | **seeded** (top-k 20) | seeded-nucleus (p 0.9) |
|---|---|---|---|
| RUNAWAY (>600w AND rep 3x+) | 2 | **0** | **3** |
| openers over 600 words | 2 | **0** | 3 |
| worst sentence repeat | 52 | **2** | 52 |
| ends_clean | 10/12 | **12/12** | 10/12 |
| words, max | 1504 | **218** | 2087 |
| openers leaking | 4/12 | **1/12** | 2/12 |
| seconds, all attempts | 137 | **73** | 215 |

**Two corrections to things this repo believed.**

1. **CLAUDE.md says *"TOP-K DOES NOT UNLOOP IT — loops flat 3/12 → 3/12"* (S113).** Here it does:
   3 → 0, with the worst repeat falling 52 → 2 and the longest opener 1,504w → 218w. The difference
   from S113 is the **stable seed** — S113's sampled arms drew `Random.nextInt` per run, so its
   comparison carried sampling variance it could not remove. **Do not treat this as settled at n=12**
   (*n=12 steers, n≈30 concludes*), but the S113 line cannot stand as written either.
2. **The nucleus hypothesis was WRONG, and it was mine.** `b6725dc` argued an adaptive threshold
   should escape an attractor a hard top-20 cannot. It is the **worst** arm: 3 runaways to baseline's
   2, a 2,087-word opener, 215 s against seeded's 73. Keeping a fat tail is what lets it ramble.
   **`top: 20` turns out to be a good borrowed constant** — which is the answer to "is Bonsai's number
   right for Apple?" being *yes, this one*, established rather than assumed.

## 2. The human read — and it does NOT agree with the table

*Absence of defects is not value* ([[feedback-good-clue-not-no-defects]]). Twelve `seeded` openers,
read as a player would read them: **does it guide, is it interesting, is it well written, is it
true?**

| anchor | verdict |
|---|---|
| Dar es Salaam | **good** — Nutcracker Man's skull, the laetoli footprint cast. Specific, true, distinctive |
| Svoboda | **good** — has a voice: *"It was interesting to me, even though I didn't eat anything"* |
| Washington DC | **good** — *"stopped by Fatty's Tattoos & Piercings for a quick tattoo"* is a real beat |
| Évora | facts right; *"a sense of awe at the beauty of it"* **three times**, near-identical |
| Monument Valley | guides well; *"happy and satisfied"* ×4, and Pip *"went home"* three times mid-day |
| Visegrád | list-mode; **ends the day three times**; leaks `Hungarian` |
| Indianapolis | plain but sound. `34°C` is fed, not confabulated |
| Port Campbell | **recitation** — a guidebook with *"I drove to"* prefixed ×6, wiki grammar intact |
| Sydney/Parramatta | **unreadable** — *"nice"* 13 times, *"a nice, cool day, and to go to a nice, cool X"* ×3 |
| **Eastleigh** | **WRONG TOWN** — *"I spent the day in Southampton."* Every stop is Southampton |
| **San Francisco** | **IMPOSSIBLE** — walks from the Castro to **Lake Merritt, which is in Oakland** |
| **Chicago** | **IMPOSSIBLE** — visits **White City**, an amusement park demolished in 1934 |

**Roughly 3 good, 5 flawed-but-usable, 4 broken.** Every one of the four broken games scores
**clean on every counter we own** — no leak, `ends_clean`, no runaway, respectable `named`.

**`named` is inverse to quality again.** Port Campbell n7 is recitation, Monument Valley n7 is
repetitive, Visegrád n7 is list-mode. The three good openers are **n2, n2, n4**. That is
[[feedback-list-vs-story-5050]] measured a third time.

**And the loop counter cannot see a repeated FRAME.** Parramatta's `worst sentence repeat` is **2**,
because the sentences differ by one word. S115 found this on the clue ladder; it is on the opener too.

## 3. The finding that matters most: **the wrong place is a FEED defect**

The three broken games are not decoder failures. **The same error appears in every arm**, because the
menu is identical across arms:

| anchor | baseline | seeded | seeded-nucleus |
|---|---|---|---|
| Eastleigh | "the Port of Southampton" | "I spent the day in Southampton" | "the Port of Southampton" |
| San Francisco | Castro District | Castro → Lake Merritt | (avoided) |
| Chicago | "White City Amusement Park… the Ferris wheel" | White City | (avoided) |

**3 of 3 arms open Eastleigh at the Port of Southampton.** No decoder and no prompt can fix this,
because it is what we handed the model:

    Eastleigh near-pins:  Port of Southampton · Titanic Engineers' Memorial · SeaCity Museum · Cheesefoot Head
    San Francisco:        Pink Triangle Park (Castro) · Lake Merritt (OAKLAND) · SS City of Rio de Janeiro
    Chicago/Far SE Side:  Fountain of Time (Hyde Park) · Lake Calumet · White City (GONE SINCE 1934) · M/V Material Service

Three separate defects in one channel, and **the pin lift is primacy** — pins are fed FIRST, so the
model builds the whole day around them:

1. **The pins can be a DIFFERENT TOWN.** Three of Eastleigh's four are Southampton, so the writeup is
   about Southampton. The player is being asked to find Eastleigh from a Southampton day.
2. **The pins can be UNREACHABLE from each other.** Castro → Lake Merritt is a bay and ~20 km apart,
   and the model narrated *walking* it. The radius admits pins that cannot be one day.
3. **The pins can be THINGS THAT NO LONGER EXIST, or are not places at all** — `White City`
   (demolished 1934, narrated with *"the old rides still looked cool"* and a Ferris wheel),
   `SS City of Rio de Janeiro` and `M/V Material Service` (both **shipwrecks**). The channel is
   geo-located Wikidata entities, and *geo-located* is not *visitable today*.

**This is the sharpest kind of finding this investigation exists to produce**: no prompt wording and
no decoder setting can make a model write a true day out of a false one, and **no counter in the
harness can see it** — a Southampton day for Eastleigh is `leaked: []`, `ends_clean`, `named 0`.

## 4. What this does and does not settle

- **Adopt `seeded` as the Apple arm's generation policy? A strong STEER, not a conclusion.** It wins
  every counter and it makes the retry rails live for the first time (§1). n=12; *n≈30 concludes*,
  and **DO NOT CHANGE ON ONE FINDING** — build it, leave it off, pre-register.
- **`seeded-nucleus` is dead.** Measured worse than the baseline it was meant to beat.
- **The near-pin channel is the next session's work, and it is a bigger prize than any prompt arm.**
