# S119 — the ROTATION pass. `seeded` vs `seeded-rotate`, n=30 paired

The first prompt-tier arm ever run on this model. Fresh 30-anchor draw, never reused.

**Why it was run:** the S119 playtest found the app's openers same-y, and the corpus said why —
**540 of 552 Apple games ran the single cell `WEATHER_V11`**. `AnglePolicy.ROTATE` cycles five cells
each gated on a typed channel ([[project-rotate-gated-cells]]) and had been switched off the whole
time.

## The controls, and the one that proves the arm fired

| control | result |
|---|---|
| `feed identical` | **29/29** — the rotation changes the TASK, never the feed |
| `system identical` | 29/29 |
| `task identical` | **0/29** — the arm's declared variable |
| **`angles used`** | `seeded` **1** · `seeded-rotate` **5** |
| cells drawn | EATEN 8 · DID 8 · BOUGHT 9 · OLDEST 2 · WATER 2 |

**Both arms lost the same anchor** (29/30 each), so no arm-correlated refusal.

**The rotation nearly did not fire at all.** `OpenerAngle.rotating()` takes an index; `runBatch`
passes the loop counter but **`startNewGame` and `runLadderBatch` passed nothing and took 0**, which
resolves to `viable[0]` — `EATEN` for almost any menu. The arm would have worked on the one path that
happened to be measured and been inert for a real player. Fixed before the run; S106 one layer down.

## THE COUNTERS

| row | `seeded` | `seeded-rotate` |
|---|---|---|
| **worst sentence repeat** | **125** | **3** |
| words, max | **2,094** | 328 |
| RUNAWAY (>600w AND rep 3x+) | 2/29 | **0/29** |
| openers over 600 words | 2 | **0** |
| `ends_clean` | 27/29 | **29/29** |
| words, median | 142 | 106 |
| seconds, all attempts | 301 | **188** |
| openers leaking | 8/29 | 7/29 |

### The target row — and it is the strongest result the arc has produced

Paired on the 27 anchors with no runaway on either arm:

| row | `seeded` | `seeded-rotate` |
|---|---|---|
| **games naming a pin >5 km** | **12/27** | **5/27** |
| pins fed | 68 | 68 |
| pins NAMED | 26 | 15 |
| **menu items NAMED** | 68 | **74** |

**McNemar exact: 7 fixed, 0 broken, p = 0.0156.** The framing arc never got below p ≈ 0.18 on this
row. And the cost runs the right way — pin naming falls while **menu naming rises**, i.e. the arm
substitutes the anchor's own venues for distant landmarks. That is the mechanism: cells like *"start
with the stop where you ate"* point at a MENU item, and the menu is the anchor.

### Monotony — improved, and changed in kind rather than removed

Shared 5-grams (3+ games): **29 → 24**; worst frame **9 games → 6**.

| `seeded` | | `seeded-rotate` | |
|---|---|---|---|
| "i felt a sense of" | 9 | "finally i went to the" | 6 |
| "felt a sense of awe" | 5 | "i learned a lot about" | 5 |
| "sense of wonder as i" | 4 | "next i went to the" | 4 |
| "and i felt a sense" | 4 | "i ended my day at" | 4 |

**The sentiment cluster collapses and is replaced by itinerary connectives.** The arm trades
*sentiment* monotony for *structural* monotony. That is a real improvement and it is not a solution.

## THE HUMAN READ — and it does NOT agree with the table

All 29 pairs, four axes, one sitting.

| | good | flawed | **broken** |
|---|---|---|---|
| `seeded` | 11 | 12 | **4** |
| `seeded-rotate` | 12 | 12 | **3** |

**Broken goes 4 → 3.** The counters imply a collapse (repeat 125 → 3, runaways 2 → 0) and the human
read does not see one. **Never report an arm from its table alone** — this is that rule earning itself
again, in the direction that costs the arm rather than flatters it.

**What the arm genuinely fixes, and it is the thing the game is about:**
- **Budapest/Csepel** — `seeded` spends the day at St Stephen's Basilica and Margaret Island, in
  central Budapest. The arm goes to the **Market of Csepel**, the Skyward wind tunnel, the Csepel
  Tesco. It stays in the district.
- **Copenhagen/Christiania** — `seeded` goes to Grundtvig's Church and Kongens Nytorv. The arm goes to
  Indkøbscentralen and Galleri Leonard, both in Christiania.
- **Paris/4th** — `seeded` opens at the **Arc de Triomphe** (8th) via the Champs-Élysées. The arm opens
  at **Mariage Frères in the Marais**, which is the 4th.
- **Hamilton** — Locke Street South, Chedoke, the Hamilton Farmers Market: local enough to work from.
- **The two catastrophes go.** Quito **1,411 words** of *"I then headed to X. I was looking for a Y,
  and I found the perfect one"* becomes 78 clean words. Saariselkä **2,094 words** of *"I wondered if
  they had ever seen the view from the top of the fell"* ×7 becomes 108 words naming Saariselän
  Panimo, Magnetic Hill and Rumakuru.

**What the arm makes worse — a NEW failure mode, not a milder old one:**
- **Thinness.** Nanao **42w**, Nusa Penida **44w**, Arches **42w**, Quito 78w. The `BOUGHT` and `EATEN`
  cells in particular produce a short errand rather than a day.
- **Listvyanka is mush and it is the arm's worst game.** *"I went to the Kalinka to buy some food …
  Then I went to **the market** … Finally, I went to **the museum**."* One nameable thing in the whole
  piece. `seeded` named the Angara, Pribaikalsky National Park and the Retro-Park/Osipov Museum.
  **A player cannot work from the arm's version.** Mush is the enemy, and this is the arm producing it.
- **Arches** repeats *"The sky was clear. The air felt warm."* verbatim in 42 words.
- **Baltimore is broken on both arms** — `seeded` says *"It was cool."* six times; the arm says *"I went
  to X. It was Y, and there were lots of Z."* eleven times. Neither is a day.

## VERDICT

**Adopt-worthy on grounding, not on prose.** The wrong-place row is the first statistically significant
movement the arc has measured (p = 0.0156, 7 fixed / 0 broken), the runaways go, and the model spends
the day at the anchor's own venues instead of a landmark 12 km away. **That is the game working better.**

**It does not answer the complaint that prompted it.** The openers are still not good: 12 of 29 good by
the same grader in the same sitting, against 11, and the arm buys its wins partly with brevity —
`EATEN` and `BOUGHT` can yield a 42-word errand. **Monotony moved from sentiment to structure rather
than going away.**

**What this establishes for the record:** the prompt tier is **not** unknown any more, and it is the
tier with the largest grounding effect measured on this model — larger than the feed arm and aimed at
a different defect from the decoder. The remaining four prompt arms (`ban-plain`, `no-short-note`,
`no-scoping`, `minimal`) are now registered seeded and have still never run; they target the *prose*,
which is the half the rotation did not fix.
