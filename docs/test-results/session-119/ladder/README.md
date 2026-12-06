# S119 §2 — the playtest. Ten whole games on `seeded`, iOS

`tools/run_ios_arm.sh ladder seeded 10`. **Every number here is the OPENER's arm** (`seeded` = sampled,
top-k 20, stable seed, `PinFraming.STOPS` — the placebo read licensed no adoption).

**This is the scripted/peek auto-player (S94), not a human.** It reaches every surface — opener, each
clue rung, both image channels, guesses at known distances, the reveal — and its *guess* behaviour is
a bot's. **`runLadderBatch` has no place-matched replay by design**, so nothing here is a paired
comparison and no clue number below may be read as one.

Outcomes: **5 guessed correctly · 4 out of guesses · 1 gave up.** Chains: 4 `COUNTRY→REGION→TOWN`,
6 `COUNTRY→TOWN`. 35 clues served, 1 dropped.

---

## 1. THE ONE THAT WOULD END A GAME — the Leaning Tower of Pisa, in Deventer

Deventer's town clue was fed **`Lebuinuskerk · Waag`** — a Dutch church tower and a weigh house — and
served:

> *"The Leaning Tower of Pisa is a tall, white bell tower, leaning at an angle of about 4.5 degrees.
> The tower has eight stories, with a spiral staircase on the right side."*

**Named 0 of 2. Wrong country. And the gate kept it after a retry.** A player working from this goes
to Italy. It is the wrong-place day (S117/S118) arriving on the clue surface, where it is worse: the
opener at least sits next to a menu, and a clue is served alone as *help*.

This is not an isolated slip. **9 of 21 town clues named nothing they were fed, all of them kept after
a retry:**

| anchor | fed | served |
|---|---|---|
| Deventer | Lebuinuskerk · Waag | *the Leaning Tower of Pisa* |
| Plasencia | New Gothic Cathedral of St. Mary · Puente de San Lázaro | *"The bridge was quite narrow."* (5w) |
| Tenterfield | Currys Gap SCA · Border Mountains Tourist Drive | *"There was a rock pool, and there were birds."* (9w) |
| Cork | Fota Wildlife Park · Páirc Uí Chaoimh | *"There was a crowd of people at the stadium."* (9w) |
| Quebec City | Notre-Dame Basilica-Cathedral · Notre-Dame-des-Anges | 62w on *"the Basilica"*, never named |
| Quebec City | Parc Linéaire… · Cathédrale de la Sainte-Trinité | 45w on *"the park"*, never named |

**Grounding is 12/21 at the town rung**, and the failures are not neutral — they are contentless
(*"the bridge was quite narrow"*) or actively misleading (Pisa). **The clue gate's retry does not fix
an ungrounded clue; it accepts the second one.**

## 2. A CLUE RAN AWAY, AND BONSAI'S BORROWED CAP IS WHAT STOPPED IT

Plasencia's third town clue, **164 words**:

> *"…I saw a few people sitting on benches, reading books. … reading newspapers. … reading magazines.
> … reading novels. … reading poetry."* — sixteen times.

**List mode (S113) on the clue surface**, the failure the whole opener decoder arc was about. The
kickoff carries `CLUE_MAX_TOKENS = 200` as a borrowed Bonsai constant *"never un-borrowed"*.
`AppleNarrator.swift:84-87` already gives the reason it was kept — the verdict and clue are **surface
definitions** (*a warmer/colder line is one sentence*), not compensation for a model that rambles,
which is the S112 *a constant has a job* rule applied correctly.

**The empirical answer is that the clue side does have Bonsai's failure mode, and the cap is the only
thing bounding it.** 164 words against a 200-token cap is at the wall. The cap is not idle, and
un-borrowing it upward would let this clue run as far as the opener's did.

## 3. THE UPPER RUNGS ARE UNGROUNDED BY DESIGN, AND HALF OF THEM ARE MUSH

`[COUNTRY] grounding n/a (nothing nameable was fed)` — 10 served, 5–48 words. What came out splits
hard:

**Working, and genuinely derivable:**
- Netherlands — *"stamppot … with endive and bacon … hutspot, which was made with carrots and onions."*
- Spain — *"people spoke Catalan, Basque, and Galician. There were bilingual road signs everywhere."*
- Australia — *"dishes that are more familiar to those from the UK."*

**Mush, and the enemy by the design axioms:**
- Canada — *"The landscape is vast and varied, with a mix of urban and rural areas. The economy is
  diverse, with a strong focus on natural resources."*
- Ireland — *"The food was mostly fish."* (five words)
- Australia (other draw) — *"a country with a large population, a diverse culture, and a wide variety
  of climates."*

**And the REGION rung is worse.** District of Columbia got **109 words naming nothing at all** —
*"the sky a soft blue with a few wispy clouds … the scent of blooming flowers and freshly cut grass"* —
which is true of half the planet. Illinois got *"**Chicagoland is a mostly flat plains state**, with
the majority being farmland…"*: **26 words lifted verbatim** with the subject swapped, and Chicagoland
is not a state. **Recited and wrong at once.**

## 4. RECITATION IS RUNNING AT 8/35 — AND ONE STANDING CLAIM IS TOO BROAD

`read_ladder.py` has carried a verbatim-lift detector since S101 and it reports **8 of 35 clues lift ≥6
words verbatim, longest 26, median 7.**

CLAUDE.md says of S118's instrument *"it cannot see RECITATION, and nor can anything else here."* The
first half is right; **the second half is not** — it is true of the OPENER instruments and false for
the clue ladder, which has measured recitation for eighteen sessions. **Correct the scope, don't drop
the rule.**

## 5. THE TAP-FEST IS ALIVE FOR A SMALL UNIT

Washington, D.C./West End: **14 refused pins, 13 of them at the REGION rung**, eleven of those the
single word *Maryland*. DC is a 177 km² unit ringed by Maryland and Virginia, so nearly every pin a
reasonable player places is *outside REGION* and is refused rather than scored. The game ended
`GAVE_UP`.

The bot is not a person and repeats itself in a way a human would not. **But the geometry it is
hitting is real**, and it is the S96 tap-fest question arriving at the one unit shape that defeats
the answer: a region small enough that its neighbours are the obvious guesses.

Its town rung then served **`⊘ NOTHING SERVED — pool empty — everything fed was already named`** — the
player asked for help and got none. That is downstream of the same opener, which **named 18 of 18 fed
items in 776 words**: the enumeration signature (S113 — a runaway names 8–16), here at the ceiling.
It emptied the clue pool by spending it.

## 6. WHAT IS WORKING, AND SHOULD BE SAID

- **Pre-generation has removed the wait.** `WAITED median 0.0s`, **25 of 35 clues served in under a
  second**, against S97's baseline of median 33 s and 0/22 instant. This is the architecture doing
  exactly what it was built for, and it is the largest player-facing improvement in the batch.
- **The strip and the scan agree.** No typed forbidden term reached a fed slice or a clue —
  the invariant the shared `leakRegex` exists to make structural, holding across 13/14 rungs that
  supplied terms.
- **Strip residue is fed but never propagates: 13/35 feeds carry it, 0/35 reached the player.** Same
  result as the opener side, where 47 of 119 games were fed a scar and none reproduced it.
- **The partition holds** — no served item was fed to two clues in one game.
- **Image keying is exact**: all 8 town images were of the item the clue NAMED (case A), 0 of the
  fallback case. 12 of 14 unit images served.

## 7. CARRIED DEFECTS — one retired, one still live, one re-scoped

- **RETIRED: the stranded excision.** Across the S119 opener pass, **47 of 119 games were fed a scarred
  near-pin description and 0 reproduced it**; here, 13/35 clue feeds carry residue and 0 reached the
  player. And the sharper form is negative too: of every game naming its anchor town, **0 of 119 had
  the town absent from the feed** — the model never supplied a redacted name from recall. S89's
  decision to excise rather than repair holds on this model.
- **STILL LIVE, UNEXERCISED: the diacritic-blind leak rail.** `detectLeak` lowercases without folding
  (`LeakPolicy.kt:204`) while `namedInOpener` folds — S117's finding, unchanged. It did **not** fire in
  this batch (0/119 openers wrote a folded form the rail missed). Real, rare, one line.
- **RE-SCOPED: the repeated FRAME.** S115 found it on the clue ladder and it is here, but as an
  *intra*-clue failure (Plasencia's sixteen benches) rather than the cross-clue one S115 saw. The
  cross-clue case did not recur in this batch.

## 8. THE TRIPWIRE THAT IS RED, AND WHY IT CANNOT BE READ YET

The reader prints its own alarm: **`viability gate fired 5/10 (S97 baseline: 1/10 — if it starts
firing more, the reserve is too big)`**, and `OPENER LENGTH median 116, max 776` against S98's
`median 176, max 304`.

**Do not act on this.** S97 and S98 are **Bonsai-era, greedy, pre-`seeded`** figures — a baseline
computed on a different denominator is not a baseline (S107). What the row honestly says is that
**the ladder path has no Apple-era baseline for the gate or for opener length**, and until one exists
5/10 is a number without a comparison. Establishing it is one `ladder` batch on the shipping arm.

---

## VERDICT ON THE PLAYTEST

**The clue ladder is the weakest surface in the app, and its failures are the ones the opener work
already diagnosed.** Nine of 21 town clues named nothing they were fed; one described a landmark in
the wrong country and survived a retry; one ran to 164 words of list mode; the region rung produced
109 words of weather. **These are FEED and GATE problems, not decoder problems** — the same conclusion
S114 reached on recitation, arriving from a different direction.

**The two cheapest real fixes this batch points at**, neither taken here:
1. **The clue gate accepts an ungrounded retry.** It already detects *named nothing fed* — 9 times —
   and keeps it anyway. Refusing the second one costs a clue; serving Pisa costs the game.
2. **The upper-rung feed does not constrain the output** (S115's finding, reproduced). A country slice
   of Climate prose yields *"the economy is diverse"* as readily as it yields *stamppot*.

**Nothing was changed.** This is the playtest's report, and what to do about it is the next decision.
