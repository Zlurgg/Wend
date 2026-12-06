# Session 126 — the usable build, and two carried numbers that were wrong

> **Ordered by measured defect rate — so the first job was re-measuring the rates.** Three of the
> four survived. The fourth was off by **~7×**, and it was wrong in the way the standing rules
> already name. **791 tests** (21 `androidApp`, 770 shared), **761 on Kotlin/Native**.
> *(791 = 21 + 770. **Add them up — and say which number is which.**)*

**Baseline verified before anything moved:** 786 tests (21 + 765), 0 failures, 756 Native, XML mtimes
fresh at 09:30 — executed, not an all-`UP-TO-DATE` pass reporting S125. iOS build green.

---

## 0 · STEP ZERO'S OWN NUMBER WAS WRONG — RIGHT ARITHMETIC, WRONG OPERAND

The kickoff said **777 tests, 0 failures (21 `androidApp` + 756 shared, 747 on Native)** and showed
its working: *"777 = 21 + 756. **Add them up.**"* The sum is exact. The operand is not — **756 is the
NATIVE count being used as the SHARED count**. Shared is **765**; Native runs **756** of them because
9 are JVM-host only.

CLAUDE.md's S125 state line had 786 / 765 / 756 right the whole time, so the two documents disagreed
by exactly those 9 and **the check that exists to catch a miscount could not see it** — because the
check is *does the sum add up*, and it did.

⇒ **ADD THE COMPONENTS UP NAMES THE OPERATION, NOT THE OPERANDS.** Say which number is which, or the
sum re-derives the error with full confidence. This is the third time the rule has fired (S115, S120,
now S126) and the first time it fired on a *correct* addition.

## 1 · THE EMPTY CLUE DOES NOT EXIST. IT WAS THE IMAGE CHANNEL.

The carried figure was **~35% of served clue rows empty or ≤8 words** — the second-biggest number in
the session's own priority table, and the reason §4 existed. Measured over the whole corpus with
`tools/read_thin_clues.py` (2,105 clue rows, 1,540 served):

| the carried claim | measured |
|---|---|
| ~35% of served clue rows are empty or ≤8 words | **5.1%** — 68 of 1,343 served rows that carry words |
| — | **0 truly empty.** The class is THIN, not empty |
| birthday at S111 (Bonsai → Apple) | **survives, and gets cleaner** — 0/717 Bonsai, 68/626 Apple (10.9%) |
| fed slice 142 vs 151 words | **confirmed** — 142 vs 150 median |
| TOWN 9% vs COUNTRY 2% | **confirmed** — TOWN 8.1%, COUNTRY 1.6%, REGION 2.4% |
| lead: refusal-adjacent minimal compliance | **2 of 68.** `'I was there.'`, twice |

**258 of the 1,601 served rows carry no words at all** — the image channel. A word-count scan
over every served row was reading a second channel as an empty first one.

That is **S108's own rule** — *a new channel's rows must leave the old reader before its counters run,
and only if they carry NO WORDS* — failing **in the session the image channel landed**. It is also why
the defect looked like it had a birthday at S108: take the image rows out and S108, S109 and S110 are
all **0%**, and the S111 line stands alone, unmuddied and stronger than before. ⚠ Still confounded —
front-end, harness and prompt all moved at S111 too.

**And the 47 are mostly good.** *'I saw a mastodon skull.'* · *'Sacsayhuamán sits at an altitude of
3,701 meters.'* · *'I ate Mopane worms and Seswaa.'* · *'I saw the golden-domed Ukrainian Catholic
church.'* These are **short clues that work**, and two of them arguably leak. **A length row is blind
in both directions** (S121/S122) and this is the blind end of it.

### What the corrected set exposes instead — a MECHANISM, not a lead

- **A retried clue is ~3× as likely to be thin** — **16.9% (38/225) vs 7.5% (30/401)**, z=3.63,
  **p=0.0003** — and the median falls **25 → 17 words**.
- **0 of 626 served rows carry a leak.** The leak gate is clean at this surface, so **every clue retry
  is fired by the NAMING bar, never the leak bar.**
- `MIN_CLUE_NAMED = 1`, and **30 of the 56 gated thin rows named nothing.** A short clue names fewer
  fed items ⇒ fails the bar ⇒ becomes `fallback` ⇒ **is served anyway** when the retry cannot beat it.

⇒ **THE THIN CLUE IS THE GATE'S OWN REJECT, HANDED TO THE PLAYER.** Not a generation failure, not a
supply failure, not a guardrail. The gate identifies these clues correctly and then serves them.

**Nothing built.** §4 said diagnose, do not build, and the fix's read is pre-registered in the kickoff
— including **the row it could buy its win with**: the clue surface's leak rate is a perfect 0/626,
and a longer kept candidate has more surface to leak from.

## 2 · THE OTHER THREE RATES HOLD

Re-audited over the same corpus before the session used them to order itself, because **a priority
table is a decision** and *check the denominator before reading the number*:

| defect | carried | measured S126 | verdict |
|---|---|---|---|
| a leak reaches the player | 27–37% | **31%** — 368/1,187 Apple, flat S111→S125 | **holds** |
| a runaway >600 words | 7% | **8%** — 95/1,187 | **holds** |
| the opener repeats itself | 10–12% | offline recompute; **only 3 corpus rows carry the field** | holds, *unread* |
| an empty/≤8-word clue | ~35% | **4.1%** | **8× wrong** |

The Apple corpus was checked for duplicates before any of this was read — **1,187 files, 1,187
distinct**. (The corpus as a whole has 75 redundant copies, all in an `_s48_stage` staging directory,
all Bonsai-era, none reaching these counts.)

## 3 · THE TRIM'S TWO TOKENISERS AGREE — AND THAT TURNS A BATCH ROW INTO A PROOF

`trimAtLoop` decides **whether** to cut by counting `split(Regex("[.!?]+"))` segments — character for
character `worstSentenceRepeat`'s notion, so that half provably agrees. It then decides **where** to
cut by walking `Regex("[^.!?]+[.!?]*")` and keying each match through a **different** normalisation.
If the walk never re-finds the sentence the count found, the `for` runs off its end and the function
**returns the text unchanged** — a looping opener served whole by the very arm built to trim it, and
indistinguishable in S125's firing-rate report from a healthy opener.

That is the S117 class, two rails normalising two ways, and **S125 measured the RATE without ever
measuring the AGREEMENT**. Measured now, over 1,774 recorded openers:

```
looping but trim INERT   : 0     <- would ship the runaway anyway
trim fired, NOT looping  : 0     <- would reach past its scope
```

**Both zero.** The second line is S126's pre-registered **control row 3** — *on a non-looping opener
the arm must be byte-identical to `default`* — and it is now **settled statically over 1,560
non-looping openers**, rather than sampled at n=30 by a batch that could only have covered ~26 of
them. S125's rule was *a deterministic transform needs no batch*; the corollary is that **its CONTROL
needs no batch either**.

The read also now prints the distinct-text denominator: **1,774 scanned texts are 1,463 distinct.**
The scan walks `attempts`, and a greedy-era record's second attempt is the same bytes as its first
(S112), so 18% of the rows are one text counted twice — in numerator and denominator both.

## 4 · THE INSTRUMENTS BUILT

- **`tools/read_thin_clues.py`** — the clue read with the image channel out of the denominator.
- **`tools/read_gates.py`** — **which gate fired, and whether it bought anything.** `compare_arms.py`
  prints one merged `generations (retries incl.)` number; the **seed offset** separates the two gates
  exactly (`+1` viability, `+2` leak — S122's rule read backwards, to attribute rather than select).
  `FIRED` and `RESCUED` are separate rows because **a gate that fires and keeps the first attempt
  anyway has spent a generation and changed nothing**, which no count of attempts can see.
  Validated both directions on S125's `fresh-default-30`, against five values already known by other
  means: leak 9/29 = 31%, runaway 2/29 = 7%, median 138 w, max 1750 w, and 11 fired − 2 rescued = 9
  shipped. The negative directions matter as much: `loop trim FIRED` reads **0/29** on an arm with the
  trim off, and `looping (serialised)` reads **0/0, not 0%**, on a batch predating the field.


## 5 · THE FIRST COVERED CLUE EVER SERVED — AND IT COVERS THE WRONG WORD

*Is a covered clue playable?* was unanswerable at S125: **0 of 48 rows had ever carried a block**, and
only a mask run could serve one. The mask merged into `DEFAULT`, so any game can now. **The first one
arrived in the first ladder game of this session:**

```
anchor          Ottawa                    rung  COUNTRY
RAW             'The English and French languages are the only official languages in the country.'
MASKED (shown)  'The ███ and French languages are the only official languages in the country.'
leaked          []
typed_forbidden ['Ottawa', 'Canadian dollar', 'C$', 'CAD$', 'CAD']
```

**Playable — and covering the wrong word.** The block is over **English**, while **French** stands.
French is by far the more identifying of the two: *French + one other official language* narrows to
about four countries, *English + one other* to dozens. The mask covered the weaker term and left the
stronger one, so the clue survives on the strength of what was NOT hidden.

### Why: the mask judges a CLUE with the OPENER's rail

There are deliberately two language rails, and the code says so in its own words:

- **the CLUE's rail** (`forbiddenAtOrBelow`) — `if (!ctx.languageIsShared) ctx.language?.let { out += it }`.
  A language shared by ≥ `MIN_SHARING_STATES` (3) existing states **is free**, because it does not
  resolve the answer. English is shared, so at a COUNTRY rung it is free.
- **the OPENER's rail** (`forbiddenPhrases`) — `ctx.language?.let { out += it }`, unconditional, and
  right to be: *"at the opener the country is the whole secret and there is no rung to scope to, so*
  Finnish *is a leak there whatever it is in a clue. **Same term, two surfaces, opposite answers.**"*

**`hiddenAtRung` → `phrasesHiddenAt` → `forbiddenPhrases`.** The mask builds its hidden set from the
**opener's** rail and applies it to a **clue**. The record proves the disagreement without any
argument: the clue's own scan returned **`leaked: []`** on a text containing *English*, and the mask
covered that same word on the same surface, in the same game.

⇒ **A CHANNEL BUILT FOR ONE SURFACE IS WRONG ON ANOTHER** (S117), and **a rail with two matching rules
has two answers to one policy question** (S81/S101/S102, four times now). The mask is the third
consumer of a set that had two deliberate definitions, and it picked the one for the other surface.

**Cost is mush, which is the enemy** — a block over a free term buys nothing and reads as damage.
`Nature Park Bulgarka` flagged **its own name** `bulgarka`; and in the opener batch, Franklin
(Pennsylvania) shipped ***"I saw Native ███ artifacts"*** on `leaked: ['American', 'Američan']`.

## 6 · THE OPENER BATCH — `fresh looptrim 30`, AND IT CANNOT ANSWER ITS OWN ROWS

30/30 games, arm verified in the record (`loop_trim: true`, `mask_answer_terms: true`).

**The trim fired ONCE.** `looping` 1/30, trim 1/30 — against a corpus rate of ~10–12%. Rows 1 and 2
were pre-registered as comparative and this batch gives them a single event. **Not a null: an
underpowered draw**, and the difference matters (S118 — a rate that is 0/12 twice can be 8/30).

The one firing did exactly its job: **Ózd, 2,288 raw words → 208 shown**, well clear of the 60-word
floor. Neither of the two openers that came in under 60 words was trimmed (`trim=n`), so the trim did
not cause them.

**⚠ And the batch cannot be read against S125's `fresh-default-30`, because that baseline has
`mask_answer_terms = False`.** The mask merged at S125, so the two batches differ by **the trim AND
the feed**. A matched control needs `default` re-taken on the current build. What can be said without
one, unpaired and place-unmatched:

| row | S125 `default` (mask OFF) | S126 `looptrim` (mask ON) |
|---|---|---|
| openers shipping a leak | 9/29 (31%) | 11/30 (37%) |
| leak gate fired | 11/29 (38%) | 17/30 (57%) |
| viability gate fired | 4/29 (14%) | 1/30 (3%) |
| raw words, median | 138 | 115.5 |
| runaway >600 w | 2/29 (7%) | 1/30 (3%) |

**Do not read these as the trim.** The trim touched one game; the mask touched sixteen. The rows that
moved are the mask's feed change, confounded with the draw.

**Row 3 needed no batch** — see §3. The trim is provably inert on exactly the non-looping openers,
0 and 0 over 1,774.

## 7 · THE THIN-CLUE INSTRUMENT HAD THE MIRROR OF THE BUG IT WAS BUILT TO FIX

**Caught by the ladder batch, and worth recording as the finding rather than quietly fixing.**

`read_thin_clues.py` excluded the image channel by keying on **the image fields**. But the image
channel's defining property is that it **carries no words** — which is what S108's rule actually says
(*"only if they carry NO WORDS"*). `withItemImage` attaches a picture to the clue that named a fed
item, so **171 served rows carry an image AND text**, and keying on the field dropped every one of
them. The denominator came out 15% short.

| | first cut | corrected |
|---|---|---|
| denominator | 1,140 | **1,343** rows carrying words |
| thin, all rows | 4.1% | **5.1%** — 68 |
| thin, Apple rows | 10.6% | **10.9%** — 68/626 |
| thin, Bonsai rows | 0/695 | **0/717** |
| TOWN / COUNTRY / REGION | 6.9 / 1.7 / 2.5% | **8.1 / 1.6 / 2.4%** |
| fed slice, thin vs rest | 143 vs 152 | **142 vs 150** |
| retry effect | 17.1% vs 6.3%, z=3.64 | **16.9% vs 7.5%, z=3.63, p=0.0003** |

**Every conclusion survives and the fed-slice row gets better** — 142 vs 150 is almost exactly the
*"142 against 151"* the kickoff carried, so **that figure was right on the correct denominator and
mine was the one that moved.** The 35% → ~5% correction, the S111 line, the TOWN concentration and
the retry mechanism all hold; only the size of the denominator changed.

⇒ **GENERALISE BY WHAT MAKES A RULE TRUE, NOT BY THE SHAPE THAT SATISFIED IT** (S109) — the same
sentence, fired on the reader written to obey it. *A new channel's rows must leave the old reader*
is keyed on **words**, and I keyed it on **pictures**.

## 8 · A CLUE LOOPED, AND THE NAMING GATE PICKED IT *BECAUSE* IT LOOPED

Beowa National Park, TOWN rung, served:

> *"Twofold Bay. A bay. An open oceanic embayment. An embayment. An open oceanic embayment. An
> embayment. …"* — **118 words, one phrase 19 times.**

The rung's first clue (13 w) was rejected by the naming gate at `named 0/2` and retried. The retry is
the runaway — and it passed at `named 1/2`, **because repeating *Twofold Bay* names a fed item.**

⇒ the exact shape of S113's rule — *a quality proxy built for the old failure selects the new one* —
**arriving at a surface nobody had checked it on**. And the repetition machinery is **opener-only**:
`worstSentenceRepeat` and `looping` are opener pick-key fields, `trimAtLoop` is applied in the opener
path alone. **The clue surface has the same defect with no counter and no trim.**

**n=1 — DO NOT CHANGE ON ONE FINDING.** Measured over the corpus, clues repeating a sentence 3+ times
are **1 of 1,343 (0.1%)**, and that one is this one. Recorded, not acted on. What makes it worth
carrying is not the rate but that it is a **known mechanism reaching a new surface**, and that the
gate preferred it.

## 9 · THE REAL EMPTY CLUE IS A **DROP**, NOT A SERVED ROW — AND ITS REASON IS DESTROYED

The ladder batch's drop line is where the carried label actually belonged:

```
⊘ 6 clue(s) attempted and NOT served:
    {'every attempt came back blank': 3, 'every attempt leaked: Ottawa': 1,
     'every attempt leaked: Vietnamese': 1, 'pool empty — everything fed was already named': 1}
```

**An empty clue is not a short served row. It is a rung that got nothing at all.** Over the corpus,
excluding `pre-generated, never reached the player` (those succeeded; the game just ended first):

| | blank drops | rate |
|---|---|---|
| **Apple** | **36** / 898 | **4.0%** |
| **Bonsai** | 1 / 964 | 0.1% |

and it is **entirely one rung**: **TOWN 36/470 = 7.7%, REGION 0/78, COUNTRY 0/350.**

⇒ **§4's guardrail lead was right and was pointed at the wrong rows.** Refusal-adjacency explains 2 of
68 *served* thin clues; it is a far better fit for **36 generations that returned nothing**, on the
thinnest rung, on one route.

### Two hypotheses killed, and then the wall

- **`trimToLastSentence` eating an unpunctuated clue** — no. `if (cut < 0) return text`; it returns
  the input unchanged when there is no terminal punctuation, and never empties a non-empty string.
- **Sampling** — no. `sampled=true, TOP_K, T=0.5` was already the default at S118 and S119, which
  recorded **0 blanks in 94 generations**. The class starts at S121 and no rail that moved there
  correlates with it (2.8% / 4.5% / 8.5% / 0% across every configuration).

**And then it stops, because the record cannot say.** The clue loop is:

```kotlin
val raw = try { narrator.clue(sys, userMsg, seed = seedBase + n).text }
          catch (t: Throwable) { Log.w(TAG, "Clue attempt $n failed…", t); null }
val text = raw?.let { … }?.takeIf { it.isNotBlank() } ?: continue
```

**A throw and an empty string become the same `null`**, and the drop row is written as *"every attempt
came back blank"* — which is not a measured reason but the `else` branch of *did anything leak*. A
guardrail refusal, a context-window error and a genuinely empty completion are one indistinguishable
row on disk.

⇒ **A FAILURE'S SIZE IS NOT ITS REASON — LOG THE REASON AT THE BOUNDARY THAT DESTROYS IT** (S112 →
S118), fired again, on the surface the session was sent to diagnose. **This is the finding.** The 4.0%
is real, Apple-only and TOWN-only; the cause is **not in the corpus and no amount of re-reading will
put it there.**

**Pre-registered for the session that fixes it** — instrumentation first, and it is a measurement, not
a behaviour change: record the throwable's type and message at that `catch`, and distinguish
*threw* / *returned empty* / *blank after normalisation* in the drop row. Only then is *is it the
guardrail?* a question the corpus can answer. **Nothing built this session** — §4 said diagnose.

## 10 · THE FIX — THE MASK NOW ASKS THE CLUE'S QUESTION (user)

`phrasesHiddenAt` builds the mask's hidden set, and the mask covers **clues**. It was built on
`forbiddenPhrases` — **the opener's rail** — so it applied the opener's answer to the clue's surface.
It now filters out a **free shared language** before the reveal-schedule filter runs.

**Not a third definition.** The single definition is `PlaceContext.languageIsShared` and it already
existed; the mask simply never asked it. `freeSharedLanguage` is that question applied at a phrase,
deferring to `languageIsShared` exactly as `forbiddenAtOrBelow` does, so the two cannot drift apart
again — and `forbiddenAtOrBelow` now carries the cross-reference saying so.

**Two guards, both of which are the point rather than trimming:**

- **An unread share count still covers the language.** `languageStates` deserialises to `null` and
  reads as NOT shared. A count we failed to take is not evidence of safety, and every rail here
  degrades toward still-forbidding (S99).
- **A town, region or country whose name IS the language name stays covered.** `leakSeverityOf`
  resolves those tiers before the demonym tier, so requiring `DEMONYM` means this rule can never free
  **the answer**. That failure would be silent and total; it costs one comparison to make impossible,
  and it is tested with an anchor labelled `English`.

**Verified that the fix reaches the observed case, which needed an argument.** The record does not
store `PlaceContext`, so `languageStates` cannot be read back — but **the batch proves the counts were
read**: French never entered the hidden set at all, and French can only leave `otherLanguages` by
being counted as **shared**, while English can only win `principal` by holding the **higher count**.
Both required the count. So `languageIsShared` was true for that game, and the Ottawa clue now
reaches the player whole.

**791 tests** (21 + 770), 0 failures, **761 on Native**. Five new cases: the shared language freed,
the Ottawa sentence whole, a one-country language still covered, an unread count still covered, and
the answer-name guard.

### Still open, deliberately not touched

**The opener's leak GATE still counts a shared language as a leak.** So an opener naming one is still
retried, while its display is no longer masked. The asymmetry is defensible — the gate PREFERS an
opener that does not say it, the mask asks what the player has EARNED — but it is an asymmetry, and
freeing it in `forbiddenPhrases` would move `leaked` across **every arm in the corpus** and the input
strip with it. **Needs its own pre-registered read**, and the row it could buy its win with is the
opener leak rate itself, currently 31%.

**Also carried:** the demonym mask makes mush on compounds — Franklin (Pennsylvania) shipped
***"I saw Native ███ artifacts"*** on `leaked: ['American', 'Američan']`, and `Nature Park Bulgarka`
flagged **its own name**. Those are a *word-token rail cannot see a compound* problem (S100), not the
language rule, and they are untouched by this fix.

## 11 · `seam` — IT DOES NOT REDUCE THE FAILURE, IT RELOCATES IT

**`ladder seam 12`, and it came back SHORT: 11 of 12.** One game stalled past the window and was
never written — *a failure that writes no record is a measurement you do not have* (S112), and this
one is 1/12 of the batch. **Unpaired**, as `ladder` always is (the mode says so out loud: *"a CLUE
PROMPT arm is a different question and would need pairing this mode does not provide"*). Taken on the
pre-mask-fix binary, which does not matter — `seam`'s variable is the fed slice, not the mask.

| row | `default` (12 games) | `seam` (11 games) |
|---|---|---|
| clue generations asked for a player | 67 | 58 |
| served | 61 | 51 |
| **dropped — every attempt blank** | **3 (4.5%)** | **7 (12.1%)** |
| dropped — leaked | 2 | 0 |
| dropped — pool empty | 1 | 0 |
| **served thin (≤8 w)** | **4** | **0** |
| served median words | 21 | **29** |

Read row by row, `seam` looks like a win with one bad row: **no thin clues at all**, a median 8 words
longer, no leak drops — bought with a blank rate that doubles. And the blank row is **not
significant**: 3/67 vs 7/58, **z=1.56, p=0.119**. n=12 steers, n≈30 concludes.

**But add the two failure columns up.** A thin clue and a blank drop are the same event — *the model
produced nothing usable* — separated only by which side of `MIN_CLUE_NAMED` it landed on:

```
default   4 thin + 3 blank = 7 of 67   (10.4%)
seam      0 thin + 7 blank = 7 of 58   (12.1%)
```

**Seven, and seven.** ⇒ **`seam` DOES NOT REDUCE THE FAILURE. IT MOVES IT ACROSS THE GATE** — from a
thin clue the player reads to a rung that serves nothing. **A RATE AND A SET ARE DIFFERENT FINDINGS**
(S112), and here the set is the same size while every per-row rate moved.

Both arms' blanks are **100% TOWN** (3/3 and 7/7), which is the same concentration §9 found across the
whole corpus.

**Which side is better is a real question and this batch cannot answer it.** A silent rung is
survivable by design (*"the clue serves nothing, because a silent rung is survivable"*); a thin clue
is at least something on screen. That is a judgement about the player's experience, not a counter —
and it needs the human read, not another batch.

**Verdict: `seam` — STILL OPEN.** Its one measured effect is a relocation, its headline rows are
underpowered and unpaired, and the batch is short.

## 12 · WHAT THE LADDER SAID ABOUT THE GAME ITSELF

Both batches, and these are the rows that say whether the thing is *playable*:

- **`default` won 6 of 12; `seam` reached OUT_OF_GUESSES more often.** The scripted auto-player is not
  a human, so this is a harness row, not a quality one.
- **The band scale spreads properly below the country rung** — REGION `WARM`/`LUKEWARM`, TOWN
  `BULLSEYE`→`LUKEWARM` in both arms. S95's routing is holding.
- **Every wrong-country pin was voiced at COUNTRY** — 3 of 78 (`default`), 5 of 66 (`seam`). The
  routing that S123 fixed is still correct.
- **Pins refused: 14 (`default`), 3 (`seam`)** — Ottawa alone refused 9, the player pinning Quebec and
  New York over and over. That is the game working as designed, but it is also what an
  `OUT_OF_GUESSES` feels like from inside.

## 13 · THE PLAYTEST — TWO CHANGES MADE, ONE DEFECT ACCEPTED

Four games played on the mask-fix build. Game 2 read clean; game 1 (Buffalo/North Buffalo) produced
one slip and two design notes.

### The slip — measured, then ACCEPTED (user)

```
RAW    "…It was fascinating to learn about the city's history and culture. I'm proud to be from Buffalo."
SHOWN  "…It was fascinating to learn about the city's history and culture. I'm proud to be from ███."
```

**The mask is correct here** — it covered *Buffalo*, which is its job. The defect is the sentence:
**Pip visits, Pip is not FROM anywhere**, and that is the load-bearing conceit.

Measured across **1,244 Apple openers**: **8 hits, one a false positive** (Montevideo, describing
Carlos Gardel rather than Pip) ⇒ **~7 real, 0.6%**. Always one frame — *"a sense of pride in my
city / country / hometown"* or *"proud to be from X"*.

The lead, for the record: the user message opens **`"You are in United States. Lean into what is
particular to here."`** *You are in X* is a state of BEING, ambiguous between visiting and residing,
sitting directly beside an instruction to lean into local particularity.

⇒ **DECIDED: accepted, not fixed** (user). *"It's verbatim and a risk we accept using the Wikidata —
trying to get the model to filter that wouldn't be worth it."* This is what feeding **retrieved prose**
costs: the source is written from a resident's vantage and some of that register comes through. It
sits with *leak by fame is accepted* and *prefer leaks to mush* — a known, measured, priced cost, not
a defect awaiting a rail. **CLAUDE.md carries the line so no future session spends a batch re-opening
it.** ([[feedback-rails-must-be-earned]] — absence is the default, and 0.6% does not earn one.)

### The two changes (commit `07e7e74`) — **BOTH SHIPPED BROKEN. See §14.**

**The flag arrives covered.** `unitImageClue` served the SHARP url while the item channel two hundred
lines above already served `blurUrl` and sharpened on a tap — same bubble, two behaviours, and the
flag needed it more, being the highest-resolution clue the game owns. Now blurred with `revealUrl`
set, so it is the **player's choice** whether to spend it. **The blur width is NOT the item
channel's**: 40 px is mush for a *photograph* and not for a *flag*, whose whole content is colour
fields that survive any downscale — copying 40 would have looked like a fix while showing Japan's flag
perfectly (**a constant is a rail too**, S112).

**The mask is drawn, not typed.** Solid `███` reads as *damage* — the exact impression the mask exists
to avoid, since it replaced the strip **because excision made mush**. A `TextRenderer` now finds the
covered runs after layout and fills their typographic bounds with a rounded, frosted block. Policy
untouched in `commonMain`; presentation only, so Android is free to differ (S114). Two properties kept
deliberately: the pill is drawn over the run's own bounds so it still cannot leak the answer's length,
and matching is on the **glyph** rather than the three-character string.

**Caught by the tests:** the first cut of `unitImageClue` **dropped `rung = kind` and still compiled**,
because `RevealedClue` defaults it. Three `LadderBatchTest` cases failed on a rung that was suddenly
not `COUNTRY`. **A mechanical edit's failure mode is a value that changes and still compiles** (S111),
and the tests were the differential.

## 14 · BOTH UI CHANGES SHIPPED WRONG ON SCREEN, AND ONLY A SCREENSHOT SAID SO

`07e7e74` compiled, passed 791 tests, and changed **nothing the player could see**. The user found
both by looking.

### The mask still drew a solid black bar

The `TextRenderer` was correct and **never ran**. `.textSelection(.enabled)` sat on the whole bubble,
and a selectable `Text` renders through the selectable-text path, which **does not go through a custom
`TextRenderer` at all** — so SwiftUI drew the raw `███` glyphs and the output was pixel-identical to
the thing being replaced.

Worse: the first cut had `.textSelection(isMasked ? .disabled : .enabled)` — the right instinct — and
it failed to typecheck because `.disabled` and `.enabled` are different types. **I "fixed" the
compiler error by making it unconditional, which is what broke the feature.** Selection now lives on
the un-masked branch only.

**A second fault behind it:** `addFilter` followed by a bare `fill` sets a filter that nothing ever
crosses — a `GraphicsContext` filter applies to a **layer's** contents. With only the first fault
fixed the block would have been rounded and hard-edged. The fill is inside `drawLayer` now.

### The flag's blur did not exist

The commit's own KDoc said *"what covers it is the render-side blur the front-end applies while a
picture is un-revealed"* — **and no such blur was ever written.** The entire mechanism was the 64 px
raster, which is the mistake that same commit's comment warns about, **made one size smaller**:
downscaling destroys DETAIL and a flag has almost none, being a few large colour fields that survive
any downscale. Now a real `.blur(radius: 42, opaque: true)` while covered, with
`UNIT_IMAGE_BLUR_WIDTH` **64 → 12** so little structure survives it. `opaque: true` because the
default samples transparency from outside the bounds and fades the picture's own edges away inside the
rounded clip, undoing S125's hairline.

⇒ **A DOC COMMENT DESCRIBING A MECHANISM IS NOT EVIDENCE THE MECHANISM EXISTS.** Both faults are the
same shape: the reasoning was right, was written down as though it had been implemented, and the
implementation was missing or inert. **A UI change is not verified by a passing build** — S115 said
the same thing about eight layout faults behind 604 green tests.

### The verification, and why it had to be deterministic

**Seven `-play` launches produced no masked opener at all.** The mask only fires when the model names
the answer, so waiting on the draw was an unbounded gamble — and a screenshot detector written to
screen them kept catching **photographs** instead, because a dark photo and a dark bar differ by
shape, not by darkness.

So the check was made deterministic instead: a temporary `-maskdemo` screen rendering a **fixed**
covered paragraph and two flags. One shot confirmed four things at once — covered text is a soft
rounded block, the plain paragraph is untouched, the flag **with** a `revealUrl` is an unreadable wash
under *"tap to look closer"*, and the flag **without** one stays sharp. That last row is the case
`revealUrl` exists to distinguish, and nothing else tests it. Scaffold removed after the shot; `-play`
stays, its own comment already noting it exists so the playing surface can be screenshotted without a
human tap ([[feedback-harness-driving]]).

### An honest limit, recorded rather than papered over

**Blur cannot make every flag anonymous.** Japan is one red disc on white; at radius 42 over a 12 px
source it is a pink wash with no shape — **but it is still a pink wash**. Colour is a flag's content
and no amount of blurring removes colour. **The reveal gate is what makes it the player's choice; the
blur only stops it being free.** A neutral placeholder would go further and is a different design,
not taken.

## 15 · THE THIN-CLUE FIX IS DROPPED (decided at close)

§1 pre-registered a fix and its read. **There is nothing to build**, and that is a decision with a
reason rather than an item quietly falling off the list.

**Reading all 68 is what killed it.** *'I saw a mastodon skull.'* · *'Sacsayhuamán sits at an altitude
of 3,701 meters.'* · *'I ate Mopane worms and Seswaa.'* — good clues that are short, two of them
arguably leaking. The genuinely broken rows are **`'I was there.'`, twice**: **2 of 1,343 = 0.15%**,
which does not earn a rail.

**And every candidate mechanism fails its own pre-registered risk row:**

| the fix | why it dies |
|---|---|
| prefer the LONGER of two failed candidates | **best-of-N by the back door** — S89/S94 reversed it on cost; S122 only re-opened the premise |
| rank the failures on `named` | **impossible** — `MIN_CLUE_NAMED = 1`, so failing *means* `named == 0` and both candidates are tied by construction |
| a length floor on the gate | **a length row is blind in both directions** (S121/S122); it rejects the good short ones, which are most of them |
| serve nothing when both fail | **exactly `seam`'s trade**, already measured at **7 of 67 against 7 of 58** |

⇒ **the thin clue was never the defect.** It is the visible tail of a gate working correctly (§1's
mechanism), plus a handful of guardrail rows.

**What survives is a MERGE, not a deletion.** `'I was there.'` served and *every attempt came back
blank* dropped are the same suspected behaviour either side of a threshold — refusal-adjacent minimal
compliance, both Apple-only, both concentrated at TOWN. S127 §2 now owns both sides, and the
instrument is what chooses between them: **if the drops are refusals, it is one defect at ~4% with one
fix; if they are empty completions, it is a decoder problem and the served rows are unrelated.**
Nothing can tell those apart today, which is why the instrument comes first.

**PRE-REGISTER THE ROW THE FIX COULD BUY ITS WIN WITH** (S121) has a corollary this is the first case
of: **when every candidate mechanism fails that row, the answer is not a smaller fix — it is no fix.**
