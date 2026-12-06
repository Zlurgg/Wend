# S122 — COVER THE ANSWER, DON'T DELETE IT

**721 tests** (21 `androidApp`, 700 shared), **692 on Kotlin/Native**. Two n≈30 paired opener passes,
three ladder batches, one new instrument, two rails built and left OFF, one shipped rail corrected.

**The session was scoped to close out leaks and it did — then a played game moved it somewhere better.**

---

## 1 · The leak gate cannot take a partial win — real, fixed, and NOT adopted

`GameSession` accepted a leak retry only when it leaked **nothing**, so a strictly better retry was
discarded and the leaking original shipped — **42 of 43 strict improvements** across the sampled
corpus. Harmless under greedy (52 retries, 52 byte-identical); the S121 default change made retries
live and turned a dead branch into a live defect.

Built `LeakSeverity` — **town > region > country > demonym** — compared tier by tier from the most
severe down, count only a tie-break *within* a tier. `ArmRails.leakSeverityGate`, default OFF.

**It ranks on the ORDER, never on length**, and the corpus holds **two** cases where those disagree:
Kingston (Ontario) shipped `['Ontario','Canada']` over `['Kingston']`, and Puerto Escondido shipped
`['Mexican','Spanish']` over `['Puerto Escondido']` — shorter lists that name the TOWN.

### Two draws, and the second inverted the first

| | draw 1 | draw 2 |
|---|---|---|
| control row (gate never ran) | 14/14 identical | 13/13 identical |
| switches | 4 | 4 |
| `town` shipped | 5 → 5 | 6 → 4 |
| human read of the switches | **3 wins, 1 wash** | **0 wins, 3 losses, 1 wash** |

Draw 1's *"the retry re-derives the town 5 times in 5"* did not replicate — draw 2 is 3 of 6, pooled
8 of 11. **ONE DRAW IS NOT A BAND**, again.

**Every live refusal was right** — Kraków (`['Kraków']` vs a retry leaking `['Kraków','Poland']`),
Valletta, Cheongsong County (`['Korean']` beating `['South Korea']`), and Tutuala where the retry
cleared the leak ladder and failed `MIN_OPENER_NAMED`. A length-ranking gate gets all of them wrong.

### Why it is not adopted, and the reason is structural

**The leak retry is just another sample.** Nothing makes it better prose than the attempt it
replaces; the gate's whole effect is to *take that sample more often*, so it inherits the sampler's
variance in everything except the leak. +3/−0 then +0/−3 is exactly what that looks like.

Benefit pooled over 59 games: **`town` 11 → 9**. Cost: draw 2's BROKEN on the changed set went
**1 → 4**, with St. Augustine carrying *"I felt a sense of wonder / of pride / of peace"* — the arc's
signature tic three times in one opener — bought for **one fewer term at the same tier**.

Making it adoptable means ranking the retry on severity **and prose**, which is best-of-N by the back
door (S89/S94 settled the opposite). **That ruling was made when a retry was byte-identical and a
ranker had nothing to rank; sampling changed the premise.** A separate session's question.

### And my pre-registered cost row was the wrong instrument

The rule was *runaway-per-switch ≥ 1 in 5 → not adoptable*. Pooled it is 1 of 8, the band I had
declared undecided — **and that reading is worthless**, because draw 2 produced no runaway at all
(median words *fell*, 132 → 124) and the openers still got worse. The damage arrived as **thinness
and frame repetition** (`frame 3x+` 2/29 → 4/29), and a row keyed at 600 words is blind to a 52-word
opener. S121 learned *a length row cannot see a good short opener*; this is the same blindness
pointing the other way, and I registered the proxy anyway.

## 2 · The instrument was wrong before the code was — twice

**Draw 2 reported a false control FAIL.** `Paris/2nd arrondissement` switched on a game whose attempt
0 was clean. The code was right: **the viability gate moves the pick BEFORE the leak gate runs**, so a
game with a clean attempt 0 reaches the leak gate with a leaking incumbent. My control row keyed on
attempt 0; the incumbent is whatever the viability gate settled on.

Fixed by keying on the **seed offset** — `generate(n)` uses `seedBase + n`, so offset 1 is the
viability retry and offset 2 is the leak retry. The control set is *the games with no offset-2
attempt*. Both draws then PASS. **Check the code before fixing the data** (S102).

The same reader also had the **rung rule inverted** — it counted a country named at the REGION rung as
needing cover, when reaching REGION *means* the country was won. Published number was right by
coincidence, pointing at the wrong clue.

## 3 · THE MASK — cover the answer, don't delete it (user)

**From a played game, not a batch.** Canberra/Hall fed the model:

> *"Aboriginal people have been living in for at least 65,000 years."*
> *"an artificial lake in the centre of , the capital of Australia."*

and the model **copied the damage verbatim** into a clue the player read:

> *"a suburb of the Australian capital city of ."*

Measured across the corpus: **127 of 1,105 clue fed-slices (11.4%) carry a hole, and 62 of 1,048
served clue texts (5.9%)**. The excision does three things at once — breaks the sentence, teaches the
model that broken sentences are the register, and reaches the player unchanged.

**The user's design, and both halves were their call:**

- **the feed goes in CLEAN** — *"if we can't trust the model we do it ourselves"*
- **cover at the player surface** with a **fixed-width block**, because length is information
- **un-cover as the rungs fall** — country when they are inside that band, everything at game end

`ArmRails.maskAnswerTerms`, default OFF, arms `mask` and `seeded-rotate-mask`.

**Where it lives is the design.** `maskForbidden` runs in `toChatItems()` — the shared projection,
a pure function of `GameState` that both front-ends call — so a rung advance un-covers everything that
rung earned **across the whole thread at once**, with no stored string to migrate. Only Pip's prose is
masked; the verdict and ladder lines are our own copy, already written to respect the rung, and
covering them would print *"You're in ███!"* at the moment of the win.

**Measured, two ladder batches:**

| | fed slices holed | served texts holed |
|---|---|---|
| prior corpus (strip ON) | 122 / 1,105 — 11.0% | 62 / 1,048 — 5.9% |
| mask, no fold | **0 / 48** | **0 / 37** |
| mask + fold | **0 / 37** | **0 / 31** |

**The prose improvement is real** where the source is rich — *"one of two remaining towers of the
historic city wall… fourteen of these watchtowers, but twelve of them…"*, *"the city's founder Pedro
de Heredia's native translator Catalina"*, *"designed by Sir Edwin Lutyens"*. Complete sentences,
checkable facts, no gaps.

**And the empty clue is untouched** — *"I saw a monkey."*, *"I took a walk in the park, and the trees
were full of leaves."* at ~9 of 37. **A clean feed fixes a damaged sentence; it does nothing for an
empty one.** The carried supply defect is exactly where it was.

**The predicted cost did not arrive.** I expected the clean feed to make the model reach for the real
name far more often. **1 of 37 clues** needed a block; openers leaked 3/10 and 2/9 against the default
arm's 10/30 and 13/29. The clue prompt's *"never write the name of the town"* was doing work the input
strip was being credited with.

## 4 · The diacritic fold — the S117 hole becomes load-bearing and closes

Batch 1 served, at the TOWN rung, with `leaked = []`:

> *"I saw a building with a sign that said "Centre d'histoire de **Montréal**.""*

`detectLeak` never folded diacritics (S117: `Rīga` passed a filter for `Riga`). Under the strip that
was *a term left in a feed*; **under the mask it is the answer printed on the player's screen.** Not a
regression — clue text is model output and the strip only touched input — but the design changed whose
job it is.

Folded inside **the one matching rule**, so `detectLeak`, `redactForbidden` and `maskForbidden` share
it rather than the mask getting a private one.

**The fold has to preserve every index**, because the rewriters must hand back ORIGINAL characters
while matching on folded text. The two platforms implement `foldDiacritics` differently — NFD-then-
drop-marks on Android, Foundation's `diacriticInsensitive` on iOS — so a whole-string fold could shift
every later index. It folds **one character at a time and keeps the result only when it is itself one
character**: length equal by construction on both platforms, asserted rather than trusted, ASCII
short-circuited.

**`UpperRungTest` caught my first version** — the welded pass returned the folded string and ate the
umlaut in `döner kebab`. The strip's tests earned their keep while the strip was being replaced.

## 5 · The second hole reopens a decision that was closed

Batch 2 served *"A sign on the sidewalk read "Bayreuth Shop"."* — `detectLeak` scrubs every handed
name before scanning (S81), so a town name inside a handed venue is invisible, and the mask covers
nothing.

**That is correct by policy today.** But the ground on which the alternative was rejected has moved:
S116 built handed-name stripping and S117 reverted it because excision makes **mush** — `Køge Market`
→ `Market`, `Bayreuth Shop` → `Shop`, *"I'd rather it have leaks… than they just become mush"*.

**A mask does not make mush.** `███ Shop` keeps the sentence and the clue. The struck-out option is
available again on terms it never had. **Not built** — it contradicts a standing preference and it is
one observation.

## 6 · A PLACE-MATCHED REPLAY CANNOT TEST AN ARM THAT CHANGES THE FETCH

The paired opener pass on `mask` came back **`identical to baseline 30/30`, `feed identical 30/30`** —
every row equal to the digit, while the records correctly showed `mask_answer_terms` false vs true.

`pass` captures once then **replays against a frozen `itinerary-context.json`**. `stripKnownNames`
lives inside `fetchItineraryContext`, which a replay never calls: the frozen pins were stripped at
capture and both arms replayed the same stripped text. The rung-slice half only touches CLUES, and an
opener pass generates none.

**The freeze that makes the replay a controlled comparison is the same freeze that removes this arm's
variable.** Every arm the bench has run varied the PROMPT or the DECODER — both downstream of the
freeze. This is the first one upstream of it, and the harness reported it as a flawless null.

**Caught only because the row was pre-registered as *"byte-identical would mean the arm never
fired"*.** Without that line it reads as a perfect control.

## 7 · What the record cannot see

**The mask is display-only, and nothing records the masked render.** `clue_reveals[].text` holds raw
text, so **no batch can confirm a `███` ever appeared** — S115's *a surface no batch reads keeps its
defects*, in a new place. Covered by 18 unit tests (including a round trip: mask with what the scan
flags, re-scan, find nothing) and by the app itself. Closing it means recording the masked copy beside
the raw, the same shape as S121's `displayWordCap`. Not done.

## 8 · The attractor is still there, and it was on neither arm

A played Gillette game took ~24 s against a ~4 s median: **1,353 words, 271 sentences, 8 distinct**,
*"I looked at the paintings."* **×261**, after *"I ate pizza with my hands."* ×4. `ends_clean` false.

`mask_answer_terms: false` — **relaunching from the Simulator home screen drops `-arm mask`**, so it
ran the plain default. It is evidence about the repetition attractor (S113, S117), not about this
session's change. Apple exposes **no repetition penalty at all**, so nothing is aimed at it.

The `EATEN` cell is a repeat offender: *"Pizza Carrello. I ate there. I ate pizza."* is the frame
refilling its own slot — a template with no exit, not a sampling artefact.

## 9 · A third ladder batch, after the close

Runaways across the three mask ladder batches: **0/10, 3/9, 1/10 — pooled 4/29.** The 3-of-9 did not
repeat, which is what the code already implied: the only delta between batches 1 and 2 was the
diacritic fold, and **a fold that runs after generation cannot change what the model writes**.

**The comparison is still missing.** The 1/30 and 1/29 quoted against these are *opener passes over a
frozen context* — a different mode, different places. **No ladder batch on the control arm exists**,
so this rate has nothing matched to read it against.

**And the hole detector has a false positive.** Batch 3 flagged one served text; it is a trailing
double space before a line break, not an excision — both sentences complete. True count 0/43 and 0/32.
The corpus baselines (11.4% / 5.9%) use the same clause and are overstated in the same direction by
the same small amount; the gap to 0 is far larger than the error.

## 10 · The control ladder batch — the matched comparison, after the close

`default` is `mask` minus exactly `maskAnswerTerms`. Same mode, same n, one flag apart.

| | fed slices holed | runaways |
|---|---|---|
| **CONTROL `default`** | **9 / 42 — 21.4%** | 1 / 9 |
| mask, pooled over 3 batches | **0 / 128** | 4 / 29 |

**The fed-slice row is now like-for-like**, where before it compared one arm's batches against a
corpus baseline spanning many arms and sessions. The control's 21.4% beats the corpus's 11.4% because
`ladder` plays every rung and is dense in exactly the slices the strip damages.

**Runaways: 11% against 14%, no effect.** The 3-of-9 spike is settled as draw variance.

**But the served-text row did not reproduce** — the control served **0 of 32** holed texts against the
corpus's 5.9%, which at n=32 predicts about two. So this batch does **not** independently confirm that
a hole reaches the player; that still rests on the corpus (62 of 1,048) and on Canberra/Hall.

## Carried

**The empty clue** — ~9 of 37, unmoved by a clean feed; supply-side and the biggest clue defect in the
corpus · **the repetition attractor**, with no lever on this model · **handed-name masking**, now a
live option rather than a closed one · **recording the masked render** so a batch can read it ·
**best-of-N**, whose settling premise sampling has changed · **no Apple number has ever run on a
phone**.
