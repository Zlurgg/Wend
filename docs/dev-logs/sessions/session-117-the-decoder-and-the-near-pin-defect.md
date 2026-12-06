# Session 117 — the decoder, and the defect no counter can see

**635 → 637 tests** (21 `androidApp`, 616 shared, 605 on Native), 0 failures. iOS BUILD SUCCEEDED.
Nine commits. Two paired 12-anchor passes on the iOS simulator, one corpus sweep over 697 games.

**The session was scoped as *dedicated tuning for the Apple model* and it did the GENERATION-POLICY
half. No prompt arm ran.** What displaced them is in §4: a feed defect that breaks a third of games
and is invisible to every counter the harness owns.

---

## 1. The revert, and the read the user asked for

S116 built `withoutAnchorNamedItems` and shipped it. It is against a standing preference
([[feedback-answer-leak-definition]]), restated at that close: *"I'd rather it have leaks and
sometimes games are just easy, than they just become mush."* Reverted in `b567200`, and CLAUDE.md's
S106 *"⇒ the fix belongs in SELECTION"* re-scoped in the same commit so a later session cannot rebuild
it from a rule.

**The user's instruction turned the revert into a measurement**: *"make sure we are comparing runs pre
and post reversions."* That needed the filter back as `ArmRails.menuFilter`, default OFF (`dfbebe5`) —
two binaries would have made the arms differ by a rebuild rather than one flag (S111).

**Checked before designing the arm, not after:** the menu is NOT in the frozen replay context
(`itinerary-context.json` holds place context, image, live facts, near-pins), so a place-matched
replay re-fetches it and the flag is genuinely the only thing that moves.

**And the reader would have called the pass invalid.** `compare_arms.py` documents `feed identical` as
*"the row that must read n/n on every arm, always"* — but this is the first arm whose declared
variable lives INSIDE the feed. `f49a0dd` splits the menu out at the prompt builder's own seam:
`feed−menu identical` is the drift check, `menu identical` is the axis. Exactly S113's task-line split,
one seam further in.

### The result — `a4dc805`, full read in [`README`](../../test-results/session-117/README.md)

Gate passed: `feed−menu` 12/12, `system` 12/12, `task` 12/12; the anchor's own name went from the fed
menu in **11 of 12** baseline games to **0 of 12** filtered. Determinism held — the one place with
nothing to drop came back byte-identical.

**Leaks 5/12 → 3/12, and that is the least interesting number in it.**

**EVERY LEAK IN BOTH ARMS WAS FED VERBATIM** — 9 of 10 leaked terms are in the fed menu. S116's Tromsø
game was an illustration; this is the same result on a fresh 12-place draw.

**The tenth is the finding: the leak rail is diacritic-blind and the model is not.** Riga leaked
`Riga` with its name gone from every item the filter could see — because the menu still held **`Rīga
City Day`** and **`Rīgas Lāzertags`**. `anchorOwnNames` matched ASCII, dropped the ASCII siblings, left
`Rīga` standing, and the model folded the diacritic itself. **`foldDiacritics` already exists and
`namedInOpener` uses it**, so the grounding check and the leak rail disagree about what counts as the
same word — *a rail with two matching rules*, on a new axis. Not fixed: §8 forbids adding leak rails
and the filter is reverted. Recorded so nobody re-derives it as "recall".

**The mechanism cannot be separated from reshuffling, by construction.** All three rescues are openers
that got much shorter and named far fewer items (Fall River `1068w n10 LEAK` → `110w n2`); the filter
also CREATED a runaway (Minot `115w n3` → `1610w n9`) and a leak (Nanao).

**A residue check came back negative and is recorded because it looked positive.** `"located in ,
Latvia"` reads as the filter's excision damage; baseline has **23** hits and the filtered arm **22**.
It is the NEAR-PIN redaction, on both arms ⇒ a **pre-existing defect on the shipping path**.

---

## 2. The decoder — `78906ec`, [`DECODER-README`](../../test-results/session-117/DECODER-README.md)

`pass 12 baseline seeded seeded-nucleus`. Controls perfect: feed, menu, system, task all 12/12.

| | baseline (greedy) | **seeded** (top-k 20) | seeded-nucleus (p 0.9) |
|---|---|---|---|
| RUNAWAY | 2 | **0** | **3** |
| worst sentence repeat | 52 | **2** | 52 |
| ends_clean | 10/12 | **12/12** | 10/12 |
| words, max | 1504 | **218** | 2087 |
| leaking | 4/12 | **1/12** | 2/12 |
| seconds | 137 | **73** | 215 |

**Two things this repo believed, corrected.**

1. CLAUDE.md asserted *"TOP-K DOES NOT UNLOOP IT — flat 3/12 → 3/12"* (S113). **Here it does: 3 → 0.**
   The difference is the **stable seed** — S113's sampled arms drew `Random.nextInt` per run and
   carried sampling variance they could not remove. Scoped, not deleted (`4b20aca`).
2. **The nucleus hypothesis was this session's own and it was WRONG.** `b6725dc` argued an adaptive
   threshold should escape an attractor a hard top-20 cannot. It is the **worst arm measured**.
   `top: 20` is a borrowed Bonsai constant that is **right** — now established rather than assumed,
   which was the whole point of making it an arm.

**`seeded` is a STEER, not a conclusion.** n=12; *n≈30 concludes*; left OFF and pre-registered.

---

## 3. The human read, and it does not agree with the table

User, mid-session: *"make sure we are doing human reads of the results, its not just about leaks — do
they guide a user, are they interesting, well written, factually correct."*

Twelve `seeded` openers read end to end: **~3 good, 5 flawed but usable, 4 broken.**

- **Good** — Dar es Salaam (Nutcracker Man's skull, the laetoli footprint cast), Svoboda (*"It was
  interesting to me, even though I didn't eat anything"*), DC (*"stopped by Fatty's Tattoos & Piercings
  for a quick tattoo"*).
- **Sydney/Parramatta says "nice" 13 times** — *"a nice, cool day, and to go to a nice, cool X"* ×3 —
  and its `worst sentence repeat` is **2**, because the sentences differ by one word. **S115's
  repeated-FRAME blindness, on the opener.**
- **Port Campbell is a guidebook with *"I drove to"* prefixed six times**, wiki grammar intact.
- **`named` is INVERSE to quality for the third session running.** The recitation and list-mode
  openers are n7; the three good ones are **n2, n2, n4**.

**All four broken games score clean on every counter the harness owns.**

Also from the menu-filter arm: **Minot narrates attending the North Dakota State Fair on 5 September**,
reciting the fed line *"runs 9 days, from the second-to-last Friday in July"*. Verified fed ⇒
recitation, a **feed** problem (S114). Two suspected confabulations were checked and were **fed**:
Riga's "Riga Rhythms Festival" and Indianapolis's 34°C.

---

## 4. The finding that displaced the prompt arms: **the wrong place is a FEED defect**

Eastleigh's opener: **"I spent the day in Southampton."** **All three arms open it at the Port of
Southampton** — the menu is identical across arms, so no decoder and no prompt can reach it.

Counted across the corpus (`0f46d98`,
[`NEARPIN-CORPUS`](../../test-results/session-117/NEARPIN-CORPUS.md)). Denominator checked first:
1,616 records on disk, **697 carry fed near-pins**, **2,115 pins**, S89–S117.

**The distance figure is exact and reframes the anecdote.** Median fed pin **7.0 km**; **68% of games
(410/603) have a pin over 10 km from the anchor**; median *farthest* pin per game **12.0 km**.
Eastleigh's Port of Southampton is **7.8 km — below the median farthest pin.** The failure is the
ordinary case, not the tail.

**And the distance is not the defect. The FRAMING is.** The channel is built for the **clue ladder**,
where *fame rises with distance* is a standing rule and ranking by distance band is deliberate — a
famous landmark 12 km away is a **good clue**. The opener folds those same pins into *"Things you saw
and did today"* with **the pin lift at primacy**, so the model builds the day around them. **A 12 km
pin is right as a clue and wrong as a lunch stop, and nothing tells the model which it is.** ⇒ the fix
direction is **not** shrinking the radius; that breaks the ladder.

**The taxonomy has no liveness or visitability test.** `category` is a curated 8-value set. **Every
shipwreck lands in `archaeological site`: 42 of 2,115 pins (2.0%)** — `SS City of Rio de Janeiro`,
`USS Philadelphia`, `HMS Endeavour`, `M/V Material Service` — **a lower bound**, since a wreck without
a naval prefix is not caught. **`White City`, demolished in 1934, is a `tourist attraction`**; baseline
narrated *"I saw the Ferris wheel"*. Wikidata is right in both cases; **the mapping is wrong.
Geo-located is not visitable-today.**

**An instrument FAILED and is recorded rather than published.** A different-town rate built on the
`redactedFor` residue counts `Marin County`, `Franconia`, `Nada-ku` (a ward of the anchor) and the bare
word `District` as different towns. Validating both directions caught it (S102/S103). **Its 42%/72%
appear in no table and must not be quoted.**

---

## 5. What this session did NOT do

- **No prompt arm ran.** `ban-plain`, `no-short-note`, `no-scoping` — wired since S112, still unrun.
  §1 existed to unblock them and now has.
- **The clue path is untouched**, including `CLUE_MAX_TOKENS = 200` and `VERDICT_MAX_TOKENS = 120`,
  both raw Bonsai imports. `OPENER_MAX_TOKENS` was un-borrowed at S112; these never were.
- **The harness still has no QUALITY instrument.** Every counter measures a defect. Four broken games
  were green on all of them, and `named` ran inverse to quality a third time. *A harness must not be
  weaker than the thing it measures* (S101) — and it is.

**Tracked records:** `decoder/arm-seeded` only (436 KB) — the twelve openers §3's read is built on,
and the evidence for the claim that the counters cannot see a broken game. Everything else stays local
per the S95 rule; the READMEs carry the conclusions.
