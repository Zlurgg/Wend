# S122 · the MASK arm WITH the diacritic fold — 9 whole games

`tools/run_ios_arm.sh ladder mask 10` — **9 games landed**, no `batch-failures.json`. Unpaired by the
mode's nature (`ladder` always draws fresh, no replay — user, S94). **n=9 steers.**

Read against [`../ladder-mask`](../ladder-mask) (the same arm before the fold) and the prior corpus.

---

## 1 · THE HOLES STAY GONE

| | fed slices holed | served texts holed |
|---|---|---|
| prior corpus (strip ON) | 122 / 1,105 — 11.0% | 62 / 1,048 — 5.9% |
| batch 1 — mask, no fold | 0 / 48 | 0 / 37 |
| **batch 2 — mask + fold** | **0 / 37** | **0 / 31** |

## 2 · EACH BATCH SURFACED EXACTLY ONE HOLE — AND THEY ARE DIFFERENT HOLES

| batch | the clue | why the scan was blind |
|---|---|---|
| 1 | *"a sign that said **"Centre d'histoire de Montréal.""*** | **diacritics** — `Montréal` never matched `Montreal` (S117) |
| 2 | *"A sign on the sidewalk read **"Bayreuth Shop"**."* | **handed name** — `detectLeak` scrubs every fed name before scanning (S81) |

**The fold closed the first.** `MaskPolicyTest` pins that exact clue, plus the reverse direction and
the length invariant on both platforms.

**But this draw held ZERO anchors with a diacritic in the label**, so the field did not exercise the
fix — it is verified by test, not by this batch. *A small draw can MISS a failure* (S118); the fold's
field evidence is still outstanding.

## 3 · THE SECOND HOLE REOPENS A DECISION THAT WAS CLOSED

*"Bayreuth Shop"* prints in the clear at the TOWN rung. Today that is **correct by policy**: naming a
handed venue is accepted and unpreventable, a handed name that embeds the town is a CLUE, and
recognising it is the game ([[feedback-answer-leak-definition]], S81/S106/S116/S117).

**What has changed is the reason the alternative was rejected.** S116 built handed-name stripping and
S117 reverted it, and the ground was **mush**: excision turns `Køge Market` into `Market`, `Bayreuth
Shop` into `Shop` — *"I'd rather it have leaks and sometimes games are just easy, than they just
become mush"* (user, S116-close).

**A mask does not make mush.** `███ Shop` keeps the sentence, keeps the clue, and reads as a word
deliberately hidden. So the option that was struck out is available again on terms it never had.

**NOT built.** It contradicts a standing user preference, it is one observation, and *do not change
on one finding* ([[feedback-no-change-on-one-finding]]). Registered here as a decision the user now
has, not as a recommendation.

## 4 · NOTHING ELSE MOVED

Openers leaking **2/9** (batch 1: 3/10). Clue prose holds the batch-1 shape: specific where the source
is rich — *"The Margrave Fountain… its equestrian statue in the centre, surrounded by sculpture
groups"*, *"Sacsayhuamán sits at an altitude of 3,701 meters"*, *"the Devon County War Memorial,
designed by Sir Edwin Lutyens"*, *"the raised bank of the Limes Germanicus"* — and **still empty at
the same rate**: *"I saw a monkey."*, *"I saw a statue of Christ in white."*

Two runaway openers (Bayreuth 1,300 w, San Francisco/Southeast 1,769 w). Pre-existing and unrelated
to this arm.

---

## A CORRECTION TO THE BATCH-1 WRITE-UP

[`../ladder-mask/README.md`](../ladder-mask/README.md) §2 said *"1 of 37 served clue texts needs a
block (Montreal's "Welcome to Canada" at the REGION rung)"*. **The count was right and the clue was
wrong.** A clue served at the REGION rung means the country is already resolved, so `Canada` is
revealed by the rung rule and needs no block — my reader had the comparison inverted. The one clue in
that batch that genuinely needed a block was the **Montréal** case, which §3 of that file identified
correctly by hand. The conclusion is unchanged.
