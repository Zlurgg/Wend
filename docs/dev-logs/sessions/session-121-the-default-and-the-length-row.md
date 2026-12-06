# S121 — THE DEFAULT MOVES, AND A LENGTH ROW CANNOT SEE A GOOD SHORT OPENER

**686 tests** (21 `androidApp`, 665 shared), **657 on Kotlin/Native**. Four commits. Two n=30
place-matched passes, three ladder batches, two new instruments, and one rail built, measured and
rejected by its own pre-registered tell.

**The session answered its question: the app stops playing greedy.**

---

## 1 · The default moves off greedy — and it replicated

`armRailsNamed(null)` now resolves to `ArmRails.DEFAULT` — sampling + `ROTATE` + `V11_NO_SHORT_NOTE`.
`baseline` and `v11` stay reachable **by name**, so every pre-S121 number is still reproducible.

**Human read, four axes, BROKEN quoted** (the only count stable across sittings, S118):

| | `baseline` | `default` |
|---|---|---|
| pass 1 (n=30) | **14/30** | **6/30** |
| pass 2 (n=30, fresh anchors) | **11/30** | **5/30** |

The pre-registered revert condition — *default at or above baseline* — was not met on either draw.
Pass 2's supporting rows: leaks 19/30 → **7/30**, `ends_clean` 25/30 → **30/30**, words max
**2155 → 240**, runaways **4 → 0**, worst sentence repeat **76 → 2**, wall clock 421 s → **201 s**.

**The controls held on both passes**: `feed identical` 30/30, `angles used` 1 / 1 / **5–6** so `ROTATE`
fired rather than sitting inert (S119's failure mode), `identical to baseline` 0/30.

**The three arms fail DIFFERENTLY, and that mattered more than the count.** `baseline` collapses into
template — *"which was interesting"* ×12 at Semarang, *"I also saw a horse riding a horse"* — plus
7,000-character runaways reciting Wikivoyage down to *"monster of concrete"*. `sampled` trades the
template for repetition attractors (*"I saw a stingray."* ~60 times) and **new factual breaks**: a
**giant panda at the Alpenzoo**, *"the second Sunday of June"* against a fed date of 6 September, a
river with crashing surf 100 km off-anchor. The composite fails on **thin days** from the
`EATEN`/`BOUGHT` cells.

**`sampled` alone was never the answer** — 11/30 broken against baseline's 14/30 is inside noise, its
worst sentence repeat was **202 against baseline's 52**, and its worst case was a 4,986-char runaway
containing **not one place name**.

## 2 · The retry rails were 100% inert under greedy, and nobody had the number

The leak gate, the viability gate and best-of-N have never had a rescue rate. S112 measured **"0 of
3"** and the arc quoted it for nine sessions; **3 was a denominator nobody checked** (S106).

`tools/retry_rescue.py`, run over the whole Apple corpus — **no new batch needed**:

| | retries fired | **INERT** | 1st-attempt leaks | **rescued** |
|---|---|---|---|---|
| **GREEDY** | 52 | **52 (100%)** | 46 | **0** |
| **sampled** | 255 | **0** | 226 | **88 (39%)** |

Under greedy a retry is the same forward pass, so it returns byte-identical text. **The rail cannot
act**, and it is pure cost. Pass 1 reproduced it paired: **16 of 16 inert, 0 of 16 rescued**, with
Budapest re-deriving the same **2,020-word** runaway and Tallinn the same 1,479-word one. Of the 88
sampled rescues, **82% are clean** rather than trading a leak for a runaway.

**n moved from 3 to 226.** Validated both directions before publishing (S102/S103).

## 3 · `i felt a sense of` is untouched by prompt, decoder AND composite

`tools/backend_tics.py`. The corpus holds **485 Bonsai openers and 683 Apple**, and the tic
vocabularies are **near disjoint**:

| Apple-leaning | Apple | Bonsai | | Bonsai-leaning | Apple | Bonsai |
|---|---|---|---|---|---|---|
| `i felt a sense of` | **24.7%** | 0.0% | | `the wind carried the scent` | 0.0% | **18.1%** |
| `today was a clear day` | 11.3% | 0.0% | | `the air thick with the` | 0.3% | 18.6% |

⇒ **the monotony is a property of THIS model, not a small-model floor.** And it is direct evidence for
[[feedback-subtract-dont-port-for-new-model]]: every Bonsai-era rail policing *"the air was thick
with"* is chasing a phrase Apple says **0.3%** of the time.

**The control that decides it** — the same model under `V11` (n=606) and `MINIMAL` (n=32):

- **`i felt a sense of`: 25.1% → 25.0%.** The strongest tic in the corpus did not move when the prompt
  was stripped to almost nothing.
- **The day-arc scaffold IS prompt-reachable, and v11 SUPPRESSES it** — `i started my day at` runs
  10.4% under v11 and **34.4%** under `MINIMAL`. Another entry for S120's *subtractions are harmful*.
- Then S121's own passes: `i felt a sense of` at 6/30 on baseline and **9/30 on BOTH sampled arms**.

**Prompt, decoder and composite have now all failed to touch it.** If it is to move, it is not by any
lever this arc has pulled.

## 4 · The thin-cell fix — built, measured, REJECTED by its own pre-registered tell

**The cause was real and it is [[project-directives-do-double-duty]].** `V11_NO_SHORT_NOTE` drops
v11's ¶2 whole, and that paragraph did two jobs: a length **cap** (*"a few short lines… briefly
told… never long and embroidered"*, the half S120 earned the right to drop) and a sufficiency
**floor** (*"just enough that someone reading it could picture where you'd been"* — the only clause
saying a stop must carry enough to place it). The diagnostic was word count **by cell**: medians were
healthy (BOUGHT 134, DID 147, EATEN 118, OLDEST 166, WATER 195) and the failure was a **tail** —
`EATEN` 18 / 27 / 43, `DID` 36 / 63.

`V11_PICTURE_FLOOR` keeps the floor, drops the cap, and adds **no length instruction** (asserted by
test, scoped to the new paragraph; a round-trip test proves swapping ¶2 back yields v11 byte-exact).

**Its primary row moved the right way** — openers under 60 words **7/30 → 3/30**, median 95 → 123.

**And the SECOND pre-registered tell fired.** `PREREG.md`, written before the pass: *"if the floor
arm's tail grows instead, it has bought length at the runaway end, which is the opposite trade."*

| | `default` | `floor` |
|---|---|---|
| words, max | **240** | **1910** |
| RUNAWAY | **0** | **3** |

Paired on the same anchors, so it is the rail and not the draw:

| anchor | `default` | `floor` | |
|---|---|---|---|
| Buffalo/West Side | 30w — thin | **123w — richer, three real stops** | fixed |
| Havelock Island | 46w | **120w** | fixed |
| Baku | 49w — BROKEN | 51w — **still BROKEN** | not fixed |
| **Monterrey** | **45w — GOOD** | **1910w — runaway** | **destroyed** |
| **Charleston (SC)** | **184w — GOOD** | **1522w — runaway** | **destroyed** |

**It traded three acceptable openers for three runaways to fix three thin ones**, and two it destroyed
were among the better openers in the arm. *"Enough that someone reading it could picture where you'd
been"* **does not tell the model to STOP** — the deleted cap was doing the stopping. A restoration the
read does not earn goes back ([[feedback-removal-establishes-cause]]); the rail stays registered and
**OFF**.

### The methodological half is the bigger finding

**The primary row was a BAD PROXY.** *Openers under 60 words* counted good openers as failures:

- **Monterrey, 45 words** — three stops, tacos al pastor, the metro to Zona Rosa, Cerro de la Silla.
  **A good opener**, scored as a thin-cell defect.
- **Monticello, 27 words** — coherent, two real stops. Fine.
- **Buffalo, 30 words** — genuinely thin. **Only this one was the defect.**

The pass-1 cases that motivated the fix (Igls *"I ate at X. The food was good."*; Columbia *"really
cool… really pretty… really cool"*) were broken because they were **contentless**, not because they
were **short**. Word count was not the defect, so a fix aimed at word count moved word count.
**Nothing in the harness measures content per stop.**

## 5 · The display cap — built, OFF, and now without a question

Asked whether a paragraph-boundary cap would stop cut-aways. **It would not, because that is already
done**: `trimToLastSentence` has repaired mid-sentence cuts since S62. What nothing bounds is
**length** — S99 named it, *"a clean cut and a day with no ending"*.

`capForDisplay` runs in the shared projection **after the pick**, so the record, the pick key,
`ends_clean`, the leak gate and every offline counter see the raw generation. **Trimming any earlier
would set `ends_clean` true on every runaway** and blind the gate that rejects them — S113's *a fix
that removes a symptom can remove a filter keyed on it*, and `ends_clean` **is** that filter
(`text.trimEnd().lastOrNull() in TERMINAL_PUNCTUATION_CHARS`, nothing more).

Checked against the nine real runaways before building: **seven trim to 578–599 words**. No floor is
applied — Bangkok's six coherent paragraphs followed by the stingray loop cut to **61 words**, and a
floor would pull the stingrays back in. The one-oversized-paragraph fallback is **exercised only by
test**; no real runaway reached it.

**It was built to bound the floor arm's runaways, and the floor arm was rejected. It needs a new
question before it earns a pass.**

## 6 · Defects the batches surfaced that no arm explains

- **`"the Archdiocese of -Yarmouth"`** (Halifax clue) — the name-strip removed `Halifax` from
  *Halifax-Yarmouth* and **left the hyphen on the page**. S120 found an excision leaves an
  *invitation*; this is the same excision leaving **visible damage**, on a surface the player reads.
  `"a public square in , Denmark"` is the same defect on the baseline arm's Copenhagen opener.
- **Roughly one clue reveal in three serves NOTHING** — 22/60, 18/60, 22/65, **equal across arms**,
  with Ambon running **7 of 8 empty** while fed items were present each time. No decoder touches it;
  it is supply, and it is the largest clue defect in the session.
- **`ends_clean` already misses its worst runaway.** Chicago/Loop scored `ends_clean = true` at
  **1,060 words** — 46 paragraphs ending on a period. It catches 8 of 9, and the one it misses is the
  4,986-char generic list with no place names in it.

## 7 · The harness broke, and how

The floor pass reported `STALLED at 10/30` while the app was **alive and generating** — one opener at
12,341 chars in 37.8 s. The gap was a slow anchor **fetch**; the log showed TLS handshakes, not model
calls. Two defects, both fixed:

- **the window measured the wrong link** — 10 minutes clears a decode, not a network round trip.
  Now 30. A stall window has to clear the **slowest** link in a game.
- **`set -e` aborted the driver BEFORE the copy**, stranding ten good games where the next arm's `rm`
  would have taken them. The copy now always runs and the short count is still reported.

The pass was **resumed rather than restarted** — the app was still mid-`baseline` and `ab-anchors.json`
and the frozen `itinerary-context.json` were untouched, so the pairing survived.

## 8 · Two of my own tests were wrong, in the same way

`assertFalse(arm.contains("words"))` and `contains("sentences each")` — but v11 legitimately says
*"in your own plain words"* and *"two or three sentences each"*. **A check scoped to the wrong set
reports red on a healthy build** (S99, and now twice more). Rescoped to the new paragraph; the
round-trip test is what proves nothing else moved.

Kotlin/Native also rejects **commas in backtick test names**, which the JVM run passed straight
through — the same shape as [[project-android-icu-regex]].

## 9 · FROM PLAYING — the leak gate cannot take a partial win

**Four games played on the new default, at the session's end.** All four `GUESSED_CORRECTLY`, and the
user's read was *"we've made it leak too much"*. The rate had in fact gone **down** (7/30 against
baseline's 19/30). The defect is **severity**, and it is a live bug the default change created.

**`GameSession.kt` ~4054 accepts a leak retry only when it leaks NOTHING:**

```kotlin
if (retryText != null && retryLeak.isEmpty() && named(retryText) >= MIN_OPENER_NAMED) { … }
```

**Ulaanbaatar** shipped an opener naming `['Ulaanbaatar', 'Mongolia']` — *the answer* — and discarded
a retry that leaked only `['Mongolian']`. Across the sampled corpus, of the games where attempt 0
leaked and the retry also leaked:

| | |
|---|---|
| retry leaked **fewer** terms | **43** |
| …of those, **shipped attempt 0 anyway** | **42** |

| shipped | discarded |
|---|---|
| `['Chipping Norton', 'English', 'United Kingdom']` | `['United Kingdom']` |
| `['American', 'Americans', 'Chicago']` | `['Americans']` |
| `['Bandung', 'Indonesia']` | `['Indonesia']` |

**The rule was harmless under greedy** — a retry was byte-identical, so there was never a better
attempt to discard. **The S121 default change made retries live and turned a dead branch into a live
defect.** It is the cleanest example this arc has of a fix exposing a rule written for the old world.

**And the user settled what a leak IS**, which narrows the target and rules out most of what looked
like clue leaks:

> ***"Saying in Mongolia after the user has got that they are in Mongolia is not a problem — same with
> states / regions. If they get named in a clue that is the rung below them they aren't an issue."***

⇒ **a leak is relative to the rung the player has already resolved.** Ulaanbaatar's TOWN-rung clues
naming Mongolia are correctly `anchor_leak = false`; the clue path records and never acts (S38) and
**that stays right**. What follows is a **severity order — town > region > country > demonym** — which
no code knows. **A count is not a severity**: Kingston (Ontario) shipped `['Canada','Ontario']` and
discarded `['Kingston']`, so ranking on list length would ship the worse opener there.

Records: [`played/`](../../test-results/session-121/played/). **S122 is the leak session.**

## Carried

- **The clue supply problem** — one reveal in three serves nothing, and it is arm-independent.
- **The display cap** needs a question.
- **`i felt a sense of`** has resisted every lever; it is a decoder-or-nothing question now.
- **The leak-provenance counter** still does not exist (S120).
- **No Apple number has ever run on a phone.**
- **The name-strip leaves visible residue** on a player-facing surface, twice in one session.
