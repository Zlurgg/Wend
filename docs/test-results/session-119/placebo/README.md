# S119 — the PLACEBO pass. Four arms, n=30, paired and seed-matched

Fresh 30-anchor draw, never S118's list. Read against
[`the pre-registration`](../../../plans/archive/session-119-prereg-placebo.md).

| arm | heading | chars |
|---|---|---|
| `seeded` | *(pins folded into the stops — the control)* | — |
| `seeded-passedpins` | `Landmarks you passed today:` | 27 |
| `seeded-placebo-tight` | `Landmarks and sights today:` | **27** |
| `seeded-placebo-wide` | `Other things for today:` | 23 |

## The pairing is as tight as S118's

| control | result |
|---|---|
| `feed−menu identical` | 29/29 · 30/30 · 30/30 |
| `system identical` | 29/29 · 30/30 · 30/30 |
| `task identical` | 29/29 · 30/30 · 30/30 |
| **first-attempt seed identical** | **29/29 · 30/30 · 30/30** |
| `menu identical` / `identical to baseline` | **4/30** — exactly the four anchors fed **no pins** |

Churchill, Filadelfia, Gillette and Inuvik were fed no pins and came back **byte-identical on all four
arms**, word for word. The unit test's *"no pins ⇒ every framing is identical"* is the observed
behaviour, four times over. Each pair differs by its heading and a blank line, at a matched seed, over
a frozen fetch.

`seeded-passedpins` lost **Budapest** to `REFUSED — guardrail violation`; the other three ran all 30.

---

## THE HEADLINE: THE CONTROL DID NOT MISBEHAVE, SO HALF THE READ IS VOID

**S118's runaway row cannot be tested on this draw.**

| | S118 draw | **S119 draw** |
|---|---|---|
| `seeded` RUNAWAY (>600w AND rep 3x+) | **8/30 (27%)** | **1/30 (3%)** |

S118 measured `8/30 → 0/30` and called it suppression at ≈1-in-10,000. That inference needed the
control's 27% rate. **This control ran at 3%.** With one runaway in the baseline there is nothing to
suppress, and the row is *unexercised*, not *null* (S106, re-earned for the third time).

What actually happened to the long outputs, game by game:

| | `seeded` | `passedpins` | `placebo-tight` | `placebo-wide` |
|---|---|---|---|---|
| runaways | 1 (Luang Prabang) | 1 (Stuttgart) | **0** | 2 (Cooch Behar, Siem Reap) |
| words, max | 1,221 | 1,648 | **212** | 1,694 |

**The framed arms fixed one runaway and created three.** Luang Prabang's *"I went to the temple
again"* ×15 is gone on all three; Stuttgart, Cooch Behar and Siem Reap are runaways the control did
**not** have. On this draw the framing does not suppress list mode — it **relocates** it.

The one row that survives is `placebo-tight`'s: **no output above 212 words in 30 games**, where every
other arm produced at least one over 1,200. That is a distributional fact, not a rate — it rests on 0
events against 1–2, and at those counts it is a lead, not a finding.

**The honest summary of the runaway question after two draws: `seeded` has produced 0/12, 0/12, 8/30
and 1/30 on comparable inputs.** It is violently anchor-correlated, and **no n=30 draw can measure a
suppression effect on it.** S118's paired 8→0 stands as a fact about those thirty anchors and does not
generalise on this evidence.

---

## THE ROW THAT DID MOVE — and the placebos move it identically

`named a pin >5 km`, paired on the **25 anchors that ran on all four arms with no runaway anywhere**:

| row (25 paired) | `seeded` | `passedpins` | `placebo-tight` | `placebo-wide` |
|---|---|---|---|---|
| **games naming a pin >5 km** | **11/25 (44%)** | 7/25 (28%) | **6/25 (24%)** | 7/25 (28%) |
| games naming ANY pin | 12/25 | 9/25 | 7/25 | 8/25 |
| **COST · pins named, total** | 20 | 13 (−35%) | **9 (−55%)** | 12 (−40%) |
| menu items named, total | 57 | 68 | 63 | 68 |
| words, median | 130 | 134 | **95** | 107 |

Over all 30 games the instrument agrees: `named a pin >5 km` **13/30 → 8/29 · 6/30 · 7/30**, and
`>50% off-anchor` **6/30 → 1/29 · 2/30 · 2/30**.

**McNemar, exact, paired:**

| comparison | fixed / broke | p |
|---|---|---|
| `seeded` → `passedpins` | 5 / 1 | 0.219 |
| `seeded` → `placebo-tight` | 7 / 2 | 0.180 |
| `seeded` → `placebo-wide` | 5 / 1 | 0.219 |
| **`passedpins` vs `placebo-tight`** | 3 / 2 | **1.000** |
| **`passedpins` vs `placebo-wide`** | 1 / 1 | **1.000** |
| `placebo-tight` vs `placebo-wide` | 2 / 3 | 1.000 |

**No framed arm separates from the control at n=30, and no framed arm separates from another at all.**
The direction replicates S118 (50%→18% there, 44%→28% here) and the magnitude is roughly half.

**This is the pre-registered Row-2 outcome that was called *surprising*:** the placebos do not merely
fail to fix the place — they fix it exactly as well as the real heading. **On the only row that moved,
the words did nothing.**

---

## THE HUMAN READ — all 120 openers, four axes, one sitting

| | good | flawed | **broken** |
|---|---|---|---|
| `seeded` | 10 | 16 | **4** |
| `seeded-passedpins` | 11 | 14 | **4** |
| `seeded-placebo-tight` | 6 | 20 | **4** |
| `seeded-placebo-wide` | 6 | 14 | **10** |

**BROKEN is flat at 4/4/4 and `placebo-wide` more than doubles it.** S118's broken count went 12 → 1;
**that does not replicate here.** Same floor effect as the runaway row — this control was graded 4
broken where S118's was graded 12, so there was little to remove.

`good` is not comparable across sessions (S118) and is barely comparable across arms here; the broken
column is the one to quote.

**What `placebo-wide` did to earn 10.** Its heading was pre-registered as *possibly re-merging the
block it splits*, and the failure it produced is worse than that: **verbatim frame repetition**.
Dublin — *"It was a working X, and most interiors were off-limits to tourists. You can visit the
Chapel near the front (west) gate of the College."* three times, applied to a distillery and a
shopping centre. Cheshire — *"I also went to X … I also saw a sign that said that …"* twelve times in
565 words, under the runaway threshold and invisible to it. Cooch Behar — *"I saw a lot of shops."*
×100. **The pre-named risk was real and the arm should not be run again.**

**Conversions worth naming, in both directions:**
- **Luang Prabang** — the control's 1,221-word *"temple again / market again / bookstore again"* loop
  becomes a clean day on all three framed arms.
- **Halifax** — the control opens *"I spent the day in Halifax, Canada"*, handing the answer over in
  seven words. All three framed arms write the Old Burying Ground, Spring Garden Road, Maud Lewis.
- **Rietvlei Nature Reserve** — the control spends the whole day at three pins 12–15 km away and never
  enters the reserve; every framed arm goes to Marais Dam and a night game drive.
- **…against Suwon**, where the S118 cost reproduces: the control writes King Jeongjo, Crown Prince
  Sado and the walls of **Hwaseong Fortress** — the best opener in the batch — and the framed arms
  give a department store and 42 words. They still *name* Hwaseong, which S118's arm did not.
- **Travemünde** — `placebo-tight` spends the entire day on two pins **14.7 and 15.0 km** away. The
  framing does not prevent a wrong-place day; it only makes one less likely.

**A shared defect none of the counters see, and the control does not have.** All three framed arms
write **"Daylight International Peace Museum"** at Dayton; the control writes **"Dayton"**. One token,
and it destroys the guess — the town's name is the museum's name. Three arms, one error, one anchor:
a lead, not a finding, but it is the kind of thing only a human read reaches.

---

## THE REFUSAL ROW

| arm | games that RUN | lost |
|---|---|---|
| `seeded` | 30/30 | — |
| `seeded-passedpins` | **29/30** | Budapest — `REFUSED — guardrail violation` |
| `seeded-placebo-tight` | 30/30 | — |
| `seeded-placebo-wide` | 30/30 | — |

Across S118 and S119, **`passedpins` has now lost two games and every other arm has lost none — and
both were Hungarian anchors** (Gyenesdiás at S118, `unsupported language or locale`; Budapest here,
`guardrail violation`). Edelény, also Hungarian, ran on all four arms. **Two events is not a rate**,
and the two refusal reasons differ, so this is a flag for any future prompt arm on this model rather
than a measured cost. It remains true that **the guardrail fails closed and costs the whole game.**

---

## VERDICT

1. **The placebo answered its question, and the answer is that the words do nothing.** On the only row
   that moved — the wrong-place day — a semantically empty heading of identical length performed
   exactly as well as *"Landmarks you passed today:"* (p = 1.000, paired). Under the pre-registered
   table this is row one: **the split is the mechanism; the wording is decoration.**
2. **The runaway half of S118's result could not be tested**, because the control ran at 3% where
   S118's ran at 27%. The framed arms fixed one runaway and created three. **S118's 8→0 does not
   generalise on this evidence** and must not be quoted as a general property of the arm.
3. **The broken count did not move** — 4/4/4 — so S118's 12→1 does not replicate either.
4. **`placebo-wide` is harmful** and is retired: 10 broken games, 2 runaways, and the verbatim-frame
   failure its own pre-registration predicted.
5. **Nothing is adopted.** `PinFraming` stays `STOPS`. The effect that survives both draws is a
   modest, not-individually-significant reduction in wrong-place naming that **any** heading produces,
   bought with a 35–55% cut in pin naming and a shorter opener. **Given that the landmark is often the
   guess (Suwon, twice), that trade is not obviously worth making**, and it is certainly not worth
   making on the strength of specific words that have now been shown not to matter.

**What would settle it:** the wrong-place row is the one real effect, and at ~44%→~28% it needs
**n≈80–100 paired anchors** to clear significance, not 30. That is the honest sizing, and it is a
different session's worth of device time.
