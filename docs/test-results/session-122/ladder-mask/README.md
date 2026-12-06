# S122 · the MASK arm — 10 whole games, `run_ios_arm.sh ladder mask 10`

**UNPAIRED, and that is a property of the mode, not an oversight.** `ladder` always draws fresh and
has no replay (user, S94), so this is 10 games on the mask arm against the *corpus*, not against a
matched control. **n=10 steers.** The one row that does not need pairing is the hole count, which is
structural.

---

## 1 · THE PRIMARY ROW — the holes are gone

| | fed slices holed | served clue texts holed |
|---|---|---|
| prior corpus (strip ON) | **126 / 1,105 — 11.4%** | **62 / 1,048 — 5.9%** |
| this batch (`mask`) | **0 / 48 — 0.0%** | **0 / 37 — 0.0%** |

Zero by construction, but *verified* rather than assumed. Nothing strips the input any more, so there
is no hole for the model to copy — which is how the defect reached the player in the first place
(Canberra/Hall: *"a suburb of the Australian capital city of ."*).

## 2 · WHAT THE MASK ACTUALLY HAS TO COVER — far less than predicted

**1 of 37 served clue texts** needs a block (Montreal's *"Welcome to Canada"* at the REGION rung).
**Openers leak 3 of 10**, against 10/30 and 13/29 for the default arm on this session's two draws.

I expected the clean feed to make the model reach for the real name much more often. **On this batch
it did not** — the clue prompt still says *"Never write the name of the town"*, and that instruction
was apparently doing the work the input strip was being credited with. n=10, so this steers only.

## 3 · **A LIVE FAIL-OPEN — the mask misses `Montréal`**

> served at the TOWN rung, `leaked = []`, `anchor_leak = false`:
> **`I saw a building with a sign that said "Centre d'histoire de Montréal."`**

The anchor is `Montreal/Old Montreal`. **`detectLeak` does not fold diacritics** (S117: `Rīga` passed
a filter built for `Riga`), so `Montréal` never matches `Montreal`, nothing is flagged, and
[maskForbidden] covers nothing. **The answer prints on the player's screen, in the clear, at the town
rung.**

**It is NOT a regression** — clue text is model output and the strip only ever touched input, so this
exact clue shipped identically before. **But the design has changed whose job it is.** *"If we can't
trust the model we do it ourselves"* — and here we didn't. Under the strip a rail miss left a name in
a feed; under the mask it puts the answer on screen.

**The fix is one change to the single matching rule: fold diacritics inside `leakRegex`.** That keeps
`detectLeak`, `redactForbidden` and `maskForbidden` sharing one rule (S81/S101/S102) instead of
giving the mask a private one. It is **not free** — it raises detected leak counts across the whole
corpus, so every leak number moves and moves *correctly*. Not done here: it is a change to the rail
every prior number was measured on, and it needs its own read.

## 4 · THE HUMAN READ — the prose improvement is real, and the empty clue is untouched

**Specific and grounded — the majority.** These are the shape the strip used to hole:

- *"Phra Sumen Fort was a tower that I saw in Santichaiprakan Park. It was one of two remaining towers
  of the historic city wall… fourteen of these watchtowers, but twelve of them…"*
- *"The Monumento a la India Catalina is a tall, white monument dedicated to and named after the
  city's founder Pedro de Heredia's native translator Catalina."*
- *"The Mon King Manuhar built this temple from the money he made selling his jewelry after he was
  released from prison."*
- *"The Charles River… doubles back on itself several times and travels through 23 cities and towns
  before reaching the Atlantic Ocean."* — specific, and it never says Boston.
- *"The 36 towers of the city wall stood tall."* · *"an amusement park with 40 attractions."*

Complete sentences with checkable facts, and **not one of them carries a gap**.

**Serving nothing — roughly 9 or 10 of 37, and this change does not touch it:**

- *"I took a walk in the park, and the trees were full of leaves."* (Mount Buller, COUNTRY)
- *"I've seen people sit at tables with forks and knives, and use napkins. They eat with their mouths
  open, and sometimes they make funny faces."* (Stratford, COUNTRY — mush)
- *"I walked down to the beach on a warm day."* (Ashford, REGION)
- *"I sat on a bench by the lake… feeling a sense of peace and tranquility."* (Salzburg, COUNTRY)

That is the **carried** defect — *one clue reveal in three serves NOTHING*, supply-side and
arm-independent — arriving at the same rate as before. **A clean feed fixes damaged sentences; it
does not fix an empty one.**

**One frame collapse:** Boston's Freedom Trail clue opens specific (2.5 miles, 16 stops) then runs
*"Some people were walking with their children / their dogs / their friends…"*.

---

## WHAT THIS BATCH CANNOT SEE

**The record stores RAW text; the mask happens at `toChatItems()`, which nothing records.** So no
batch can confirm a `███` ever rendered — S115's *a surface no batch reads keeps its defects*,
arriving somewhere new. It is covered by the 18 unit tests (including the round trip: mask with what
the scan flags, re-scan, find nothing) and by a screenshot of the running app.

Closing it properly means recording the masked copy beside the raw, the same shape as S121's
`displayWordCap`. Not done here — it needs a rebuild and a re-run.
