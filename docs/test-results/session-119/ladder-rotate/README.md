# S119 — openers + clues on `seeded-rotate`. Ten whole games, iOS

The batch the rotation read licensed. **Scripted/peek auto-player (S94)** — every surface is reached,
the GUESS behaviour is a bot's, and `runLadderBatch` has no place-matched replay **by design**, so
nothing here is paired and no clue number may be read as a comparison.

Outcomes: **5 guessed correctly · 5 out of guesses · 0 gave up** (the previous batch gave up once).

## THE LEAK CHECK

**4 of 10 openers shipped a leak** — Luang Prabang → *"Luang Prabang, Lao"* · Basel → *"Basel"* ·
Khabarovsk → *"Khabarovsk"* · Heerlen → *"Heerlen, Netherlands"*. The gate fired 5/10 and **rescued
1**. That is exactly S98's baseline of 4/10, so the rotation neither helps nor hurts here.

Every one is the anchor's own name. Under the standing axiom this is **accepted** — *prefer leaks to
mush* ([[feedback-answer-leak-definition]]) — and worth restating that the arm's own worst game in the
paired pass was mush, not a leak.

## THE CLUE SIDE

| row | this batch | previous (`seeded`) |
|---|---|---|
| town clues grounded (named ≥1 fed item) | **14/23** | 12/21 |
| clues naming nothing they were fed | 9 | 9 |
| recitation ≥6 words verbatim | 8/35 | 8/35 |
| **longest verbatim lift** | **40 words** | 26 words |
| strip residue fed / reached the player | 9/35 / **0** | 13/35 / 0 |
| welds fed / reached the player | 2/35 / **0** | 3/35 / 0 |
| misattribution | 0 | 0 |
| `WAITED` median | **0.0 s**, 25/35 under a second | same |

**No Pisa-class defect this batch** — nothing described a landmark in the wrong country. That is the
single worst failure the previous batch produced and it did not recur; **one batch is not a rate.**

**The 9 ungrounded clues fail differently from last time.** They *describe the fed item without naming
it*: *"The museum was huge."* · *"Inside the castle, I saw a staircase leading to the roof."* · *"I saw
a huge obelisk."* `namedInOpener` is a string test and cannot see a common noun (S109), so `named 0`
is partly a false negative — the clue IS about the right thing. **It is still a GUIDE failure**: a
player cannot work from *"the museum was huge"*, whatever the counter thinks.

**Recitation got worse at the top.** Khabarovsk's COUNTRY clue lifted **40 words verbatim** on Russian
cuisine; Basel's TOWN clue lifted 31 on the Birs. The upper-rung feed still does not constrain the
output (S115), and the rotation does not touch the clue side at all.

## OTHER ROWS

- **Only 4 pins refused, all at COUNTRY** (the previous batch had 14, 13 of them at REGION). Washington
  D.C. was not drawn; **the tap-fest is a property of small units, not of the batch.**
- One `⊘ NOTHING SERVED — pool empty` at a REGION rung.
- One opener still ran to **1,161 words** — the rotation reduces runaways, it does not eliminate them.
- The **viability gate fired 5/10 again**, against an S97 baseline of 1/10 that is Bonsai-era and
  therefore not a baseline (S107). The ladder path still has no Apple-era baseline for it.
- Town image keying **exact on all 9** (case A). One pick had two current P18s and chose arbitrarily.
- All unit images answered on P41, so the P94/P237 degrade chain remains **recorded but unexercised**.
