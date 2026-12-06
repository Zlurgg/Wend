# Session 99 — the prune, and the language that resolves two games in five

> **403 tests green** (was 376). Five items, in the order the kickoff set. Two of them came out
> different from the way the kickoff specified them, both times because counting first changed the
> question — **and then an eleven-game batch ran and answered the one the build was made to ask.**
>
> **THE READ IS IN: [`session-99/README`](../../test-results/session-99/README.md).** The country rung
> speaks, no leak reached a player, and **the country clue works once in three** — the two failures
> are generic scene-setting that share an opening sentence, which is what **one fed fact** produces.
> S76 fed language *and* national dish; we shipped half on purpose to find out whether half was
> enough. **It is not**, and that is the answer this build existed to produce.
>
> Kickoff: [`session-99-kickoff`](../../plans/archive/session-99-kickoff.md) ·
> previous: [`session-98`](session-98-pregenerate-reserve-lock.md).

---

## The headline

**The country clue's blocker was decided by a count, and the count inverted the decision.** The
kickoff proposed taking the language out of the clue's forbidden set — *"one line, decided before any
prompt is written"* — on the reasoning that a language *narrows* where a demonym *resolves*: *French*
is Senegal, Belgium, Canada, Switzerland, the DRC. Counted against the corpus first, that is true of
most games and **false of a large minority**. Over the 79 recorded games with a country rung, counting
only **currently existing** states:

| | |
|---|---|
| **narrows** — 47 games (59%) | English (58 states), French (27), Arabic (25), Spanish (21), German (6), Italian (4), Malay (3), Dutch (3), Russian (3) |
| **RESOLVES** — 32 games (41%) | Hungarian, Estonian, Slovene, Armenian, Indonesian, Luxembourgish, Amharic, Thai, Bokmål, Standard Chinese, Standard Taiwanese Mandarin, Finnish, Australian English, Brazilian Sign Language, **Korean (2)**, **Japanese (2)** |

So *"the language is free"* would have leaked in **two games in five**, in exactly the way the demonym
ban exists to stop. **The rule adopted is the qualified one — free only when the language is official
in at least three currently existing states** — and the qualifier needs a number nothing carried, so
it costs one SPARQL `COUNT` on the place-context cache.

> **These are the corrected figures.** The first pass measured 32% / 68% on a query that counted
> **defunct** states, which put *Finnish* on the wrong side of the line; the threshold was also 2 until
> the two boundary cases were looked at. Both were caught by the adversarial review — see below,
> because how they were caught matters more than the numbers.

⇒ **A relaxation written before anyone counted is not a relaxation.** S79's *"reserving listings
starves the opener"* was a constraint that dissolved on measurement (S97); this is the same error with
the sign flipped, and it would have shipped a leak.

**And the split turned out to be sharper than "language vs demonym".** Writing the degraded-chain test
surfaced it: the country's **name** is withheld because the player has not *earned* it — a fact about
the chain, which is why S96's Baku still forbids it with no country rung — while a demonym and a
one-country language are withheld because they **resolve the answer**, a fact about the *term*, true in
every chain. A shared language is neither. The two reasons had been collapsed since S81 and they
disagree in exactly one place, the degraded chain.

## Two data faults the probe fell over on the way

`labelAndFirstClaim(countryQ, "P37")` takes the **first** P37 statement, which is not the principal
language: **Brazil's is "Brazilian Sign Language"** and **Australia's is "Australian English"**. Both
are what `PlaceContext.language` holds today, so both already steer the opener. Recorded, not fixed —
it is a data-layer question and the country clue does not depend on it (both are unique-to-country, so
both fall on the safe side of the new rule anyway).

---

## 1. The prune — **108 KB → 60 KB**, and it is structural

Nobody had counted what a session loads. Measured: CLAUDE.md 50 KB + two `@`-imported plan docs 48 KB
+ `MEMORY.md` 10.5 KB ≈ **108 KB ≈ 27k tokens before a word of work**, and the `@`-imports had never
been in the budget ⇒ **a budget audited on one file is not a budget.**

Editing had failed three times (S95 → 40 KB, S97 47, S98 50). It failed because four sections were
**copies of files that already existed**, and a copy regrows every time its original does. Each was
removed rather than trimmed:

| was | now | saved |
|---|---|---|
| *Earlier arcs* | [`docs/dev-logs/arc-map.md`](../arc-map.md), pointed at from CLAUDE.md | 13.4 KB |
| the next-session brief's findings | the kickoff doc, pointed at | ~9 KB |
| *Standing rules*' derivations | one line + a session citation each | ~4 KB |
| `bonsai-pipeline-rebase.md` `@`-import | a plain path, un-`@`-ed with its closed arc | 25.7 KB |

**One thing the kickoff's plan did not know:** the devlog's per-session "one-line hook" index entries
are **4–12 KB each** (S98's is 11 KB). So every session existed at three resolutions — session file,
devlog entry, CLAUDE.md row — and only the session file is the record. `arc-map.md` is now explicitly
the index, the devlog explicitly long-form capture, and the close-of-session rule says which gets what.

`MEMORY.md` went 10.5 → 6.6 KB at the same 45 entries, because several hooks carried the memory's
**body** rather than a label — the same disease, and only the index is always loaded.

**Two contradictions the prune surfaced**, both stale for many sessions: the prompt patterns still said
*"generate twice, score, pick better"* (reversed at S89/S94 — *best-of-N is a ranker and we only gate
failure*), and the LLM section still documented **LiteRT-LM as the Android stack**, deleted from the
build at S80 with 7,170 lines. ⇒ **check for contradictions across sections, not just for length** —
S95 found one the same way.

**Deliberately not done:** `test-2-ladder-build.md` stays `@`-loaded as the live build spine, and it is
the whole remaining 20 KB over the 40 KB target. It carries the same defect this file had — a STATUS
table and five phase bodies describing the same five phases — and is the next prune's target.

## 2. The bubbles — the kickoff was half right, and the half it got wrong made this smaller

*"Every message is one bubble"* is **false for the opener**: `openerParagraphs` has split it since S62,
on `\n\n` and then into 3-sentence chunks. It is **true for the clue**, which reached the thread as a
single `ChatItem.PipText` however long it ran. So the fix is not a new mechanism, it is applying the
one that exists.

One real gap: `PARAGRAPH_BREAK` is `\n\s*\n`, and Travemünde's clue is two messages joined by a
**single** `\n`. Renamed `messageParagraphs`, added a single-newline tier — **on for the clue, off for
the opener**, because the opener's rendering has a baseline and the tier would move the postcard (it
is slotted after paragraph 0, and a stray newline can make paragraph 0 a one-line fragment).

**The reveal now leads into its clue.** `revealAndAdvance` cannot know whether one is coming —
`serveRungClueIfDue` runs after it and may serve nothing — but the *projection* can, because by then
both events are on the timeline. So it is a render-time join, like the paragraphing, and touches no
surface with a measured baseline. **Known caveat, left for a playtest:** the lead-in is appended when
the clue *arrives*, so a bubble already on screen gains it a beat later.

## 3. "📍 Here?" — the distinction is real, the copy it was meant to license is not

`lookupPoint` collapsed *"Nominatim answered and there is no address"* into *"the lookup failed"*, both
`null`. Split: `GeoLookup.UNRESOLVED` for the first, `null` for the second, with
`lookupAnswerPoint` guarded on `isResolved` so S96's Baku zoom-8 fallback is not silently undone.

**But the copy the kickoff wanted — *"that's open sea"* — cannot ship, and S96 is why.** Central
**Baku** returns `address: null` at zoom 3 *and* zoom 5, deterministically. A city of two million. So
an unresolved point means *"we cannot place this at this zoom"*, never *"there is water here"*, and the
guess path deliberately does not re-ask at a finer zoom (it is the critical path S95 moved the geocode
onto). **Silence is not evidence** — the same rule `firstKnownOutside` already runs on. The distinction
is now available for a batch to count, which is what has to happen before any copy changes.

## 4. The opener leak gate — built, and it can only reduce

**4 of 10 shipped openers name the answer**, the same rate as S97, with every handed listing name
stripped before the scan. `openerPickKey.leaked` was computed, logged and recorded while **gating
nothing**, because with `ITINERARY_ATTEMPTS = 1` there was no second candidate to prefer.

The gate is the sanctioned shape already running twice on this path: one question, one retry, and on a
second failure keep the first. **An opener cannot be silent**, so a second leak ships the leaking
opener — this *reduces* the rate rather than eliminating it. Pre-registered: **~4/10 → ~2/10, not 0.**

**Kept separate from the viability gate rather than merged into one condition.** A merged gate would
let a leaking retry lose to a non-viable first opener, which silently changes the rescue rate S94
measured and validated. Two gates cost two retries on the ~4% of games that fire both; that is the
price of leaving a working instrument alone.

## 5. The opener's length — one arm rejected without running it, one built and unrun

**Lowering `OPENER_MAX_TOKENS` is rejected a priori.** A token cap is a hard stop, so lowering it can
only move the cut *earlier*: it shortens the shown text by amputating more of the day, and
`trimToLastSentence` then hides the amputation behind a clean full stop. The mechanism is
deterministic; it needs no batch.

`CLOSE_S99_LENGTH` is built and **not run** (the constant still selects `CLOSE_MIN`). It gives the
close a **position** — *"Close on one detail from your last stop"* — rather than adding a count,
because S92 already ran the count class and it lost in both directions (*"Short sentences"* took stops
23 → 32, detonating healthy openers and rescuing thin ones) with the conclusion *do not try a third
phrasing*. One clause changes and the **verb is held**, which is the single-variable discipline S91's
arm 2 failed. Its pre-registered read is in its own doc.

## 6. The country clue

**Why it is the session's real work:** 42 of 67 guesses are spent above the town rung and **not one
earned a clue**; 24 of 30 country-rung guesses read FROZEN. The opening minutes were the emptiest part
of the game.

- **Its own prompt** (`CLUE_TASK_COUNTRY_V1`), not the town task with a word swapped. *"what you saw"*
  → *"what it was like to be there"*, because at country altitude there is no thing on a list and
  asking for a scene the model was not given is the framing that steers Bonsai into confabulation.
  *"pick one thing"* is dropped (nothing to dump). The grounding rail and *"Then stop"* are
  byte-identical, because S76 measured them at all three altitudes.
- **Its pool is one item wide**, and that is deliberate. S76's Test 1 fed the language **and the
  national dish**; we have the language and not the dish, and the kickoff's instruction was explicit —
  *do the version that needs nothing first, read it, and let that say whether the fetch is worth
  building.* So it ships half-fed and the read decides.
- **The ~32% with a resolving language get an empty pool** and stay arrow-only, recorded as
  `POOL_EMPTY`.

### The hole that opened the moment a second rung served

The clue queue was a flat FIFO, and that was safe for exactly as long as one rung served. With the
country rung serving, a plain `first()` pops a **town** clue for a player who has not found the
country — and that is a **leak**, not a non-sequitur: a town clue's forbidden set is computed at the
town rung, where the country name is *already free* because the player was told it. Served three rungs
early it hands over the thing they are hunting.

Closed with `GameState.queuedClueHere`, matching on the clue's own rung rather than on queue position
— which also makes the pre-generation order irrelevant, and it now generates coarsest-first because the
country rung is where the player starts. `awaitQueuedClue` and the inline degrade take the same rung.

⇒ **A structure that is safe because only one case exists stops being safe the moment you add the
second**, and the flat queue read as correct for five sessions.

### And a second one, from the same cause — a 45-second stall that serves nothing

`servesClues = true` on the country rung is a statement about the **chain**; whether the rung has
anything to say is the **pool's** question, and for ~32% of games the answer is no. Nothing joined
those two up, so a country-rung miss in one of those games would: raise `clueRequested` (showing *"Pip
is typing…"* and **holding the Commit button**), call `awaitQueuedClue(COUNTRY)` for a clue that is
never coming — whose only other exit is the prefetch job finishing, i.e. **generating all three town
clues first, ~45 s on device** — and then serve nothing.

Before this session the country rung failed the `servesClues` test and returned instantly, so this is
a regression the second serving rung introduced rather than a hole that was already there. Closed with
a `rungHasMaterial` check *before* the flag goes up. It deliberately answers `true` for the town rung
unconditionally: the town's material depends on what has already been named, and re-dealing to test
emptiness would race the queue and throw away a perfectly good pre-generated clue.

⇒ **"Allowed to speak" and "has something to say" are different questions, and a flag raised between
them is paid for by the player.**

---

## What the tests found

**Four existing tests failed on the intended change and two on an unintended one**, which is the
harness doing its job:

- Four S98 partition tests asserted over a flat list of **all** rungs. The partition is a *within-rung*
  property — the town's deal — so they were **scoped to the town rung**, not weakened. The country
  rung repeats its single item across slices on purpose: there is nothing to partition, and a repeat
  there is a repeat of the only fact we hold rather than S98's sticky head.
- `Ask Pip does not hand out a clue the ladder has not earned` broke on a **real consequence**: a state
  with **no chain** now offers no clue, because `queuedClueHere` cannot show the queued clue belongs
  here. Conservative and correct — the fixture needed a chain.
- The leak-refusal test asserted every dropped clue records a leaked term; a **pool-empty** drop
  legitimately records neither term nor pool, and there are real ones now.

**And one new test failed against my own expectation, correctly** — the degraded-chain case above. The
code was right and the assertion carried the old conflation.

Two new files: `CountryClueTest` (the rule, the pool, the task, the rung-aware queue) and
`ChatProjectionTest` (the projection had no tests at all).

## The adversarial review, and the leak it found in the fix for the leak

**Run against the finished diff, and it earned its keep twelve times over.** The three that mattered:

**1 — the SPARQL count included DEFUNCT states, so the rule leaked.** The query filtered on
`P31 = sovereign state` and nothing else, and Wikidata's sovereign states include historical ones:
the **Russian Empire** has Finnish and Polish as official languages. So *Finnish* came back as **2**
and *Polish* as **3**, `languageIsShared` went true for both, and the country clue would have named
the language of Finland and Poland outright — **the exact failure the 32% count was run to prevent**.
The first draft of my probe had `FILTER NOT EXISTS { ?c wdt:P576 ?end }`; it 502'd, I re-ran without
it, and the omission propagated into both the shipped query *and* the measurement. **The 32% figure
was wrong** — Finland was classified as *narrows*.

⇒ **A measurement that decides a rail has to be audited as carefully as the rail.** Re-run with the
filter, the split is **59% shared / 41% resolving**, and the corpus has exactly two languages at the
boundary — *Korean* `{North Korea, South Korea}` and *Japanese* `{Japan, Palau}`, where Palau lists it
as official for one village. Both plainly resolve. So **the threshold moved from >1 to ≥3**: a
language official in exactly two states nearly always has one dominant state, and three is the
smallest count at which the term genuinely fails to point. Cost of the tightening, measured before
taking it: **5 of 79 games**, 66% → 59%.

**2 — the handed-name scrub disabled the country-name rail for Malaysia.** `detectLeak` strips handed
names as raw substrings so a listing embedding the town reads as a clue (S86). At the country rung the
handed name *is the language* — and Malaysia's is **"Malay"**, a substring of "Malaysia", so a clue
writing *"Malaysia"* was scrubbed to *" sia"* and the country-name check found nothing. The rail was
silently disabled on the surface it had just been extended to. ⇒ **the country rung scrubs nothing**:
its one handed item is a term already outside the forbidden set, so there was never a false positive
to suppress.

**3 — the fed heading contradicted the task.** `buildClueUserMessage` always wrote *"Things you saw
and did today:"*, one line above a task that deliberately drops *"what you saw"* to avoid asking for a
scene the model was not given. The heading is now per-rung too.

**And three regressions of my own:** the extraction of `pregenerateRungClues` narrowed S98's identity
guard from *abort the prefetch* to *skip this rung*; `awaitQueuedClue` reinstated the whole-job
`join()` S98 deleted, one level up (a town-rung player waiting out the country's generation), fixed
with a per-rung `cluePrefetchDone`; and the single-newline tier was changing the **opener's**
rendering, which has a baseline and slots the postcard after paragraph 0 — so it is now on for the
clue and off for the opener.

**The country pool also went 3 slices → 1**, for two reasons found here: three generations of an
identical prompt serialise on the narrator's one mutex behind the town's prefetch, and **any rung can
serve at most two clues anyway** — the third miss reveals-and-advances before the clue fires. Fixing
that surfaced a fourth bug of mine in a failing test: with nothing to subtract, the inline degrade
**regenerated the same language clue on every later miss**. The rung's one fact is now spent once,
keyed on the rung having served rather than on the text — because a clue can spend a fact by
describing it, which is the S97 finding behind S98's partition.

**Two documentation defects too**, both of the kind the Workflow section warns about: the plan index
still marked the S99 kickoff **NEXT**, and this write-up claimed the arc table was moved *verbatim*
when 14 of its rows were rewritten and shortened. Both corrected; the provenance note now lives in
`arc-map.md`.

**Knowingly left:** the reveal's lead-in is appended when the clue *arrives*, so a bubble the player
has already read gains *"Here's something to go on:"* a beat later. The end state is correct and the
mutation happens while "Pip is typing…" is on screen, which arguably reads as *hold on, here it comes*
— but it is a screen question and **nobody has looked at a screen**, so it goes on that list rather
than being guessed at.

## The read — eleven games, and the build's own question answered

Full read: [`docs/test-results/session-99/README.md`](../../test-results/session-99/README.md).

| check | S98 | **S99** | |
|---|---|---|---|
| clues served at COUNTRY | **0** | **3** | ✅ the rung speaks |
| country-rung leak reaching a player | — | **0** | ✅ the hard invariant |
| opener leaks shipped | 4/10 | **1/11** | ⚠️ **not the gate** — it rescued 0 of 1 |
| `ends_clean` · naming | 9/10 · median 2 | **11/11** · median 2 | ✅ |
| town grounded · repeats | 20/25 · **0** | 16/22 · **1** | ✗ one real repeat |
| clue served with no wait | 25/25 | 19/25, median 0.0 s | ✅ |
| `📍 Here?` split | — | **UNREAD** | ✗ no instrument |

**The headline is a negative result, and it is the one the build was designed to produce.** The
kickoff's instruction was *do the version that needs nothing first, read it, and let that say whether
the fetch is worth building.* Read: **the country clue works once in three.** Subang Jaya's is
genuinely good — *"a vendor called out in a soft, rhythmic Malay, using a phrase about 'sambal' and
'kacang tanah'"* — while Quebec City's and St. Christoph's are generic scene-setting that invent
everything and **open with the same sentence** (*"The street(s) were lined with narrow alleys…"*).

⇒ **One bare fact is not material, and the model fills the gap with invention.** S76's *"prose AND
grounded is gated on data density, not the prompt"*, arriving exactly where it predicted. The town
rung is fed two described items; this rung is fed one noun — and its clues are **twice as long**
(median 113 words vs 59), because thinner material makes them longer, not shorter.

**Four things the read found that the build did not anticipate:**

- **The grounding gate is wrong at this rung, structurally.** St. Christoph's clue *uses* German
  (*"Guten Morgen"*, *"Nicht heute"*) and never writes the word, so `named = 0` and the retry fired.
  At an altitude where naming the country is forbidden and the fed item is a language, **demonstrating
  it is more natural than naming it** — so the proxy and the goal point opposite ways in 2 of 3 cases.
  S98 saw this once; here it is the majority.
- **The inline degrade still has S97's sticky head.** S98's partition governs the pre-generated path
  only, so a re-deal put `Highest place on the Arlberg pass` back at the head and served it twice.
- **Quebec City was fed `English`** — Canada's first P37 claim, in a French-speaking city. The
  `labelAndFirstClaim` fault already recorded for Brazil and Australia, now observed changing what a
  real game said.
- **Virgin Gorda's country rung is named `United Kingdom` and scored on `vg`**, carrying Britain's
  242,495 km² to scale the bands and bullseye for a 21 km² island. Name from Wikidata P17, key from
  Nominatim; for an overseas territory they disagree. It played **0 guesses** and gave up.

**Coverage is 36% and correct.** Seven of eleven games had no pool: 3× USA (no usable P37 at all —
every statement P518-scoped) and 4× a resolving language. Feeding a dish would improve the games that
speak; it would not change how many do.

**The reader was wrong before it was right — again.** Its first pass printed *"the partition is
BROKEN"* for Quebec City, where the same slice was attempted and **refused twice** for leaking
`Québec`: nothing reached a player, and the leak rail was working. It was counting dropped rows.
Scoped to served clues, with wasted generations reported separately as cost; S97 still prints 19, S98
still holds. ⇒ **a check scoped to the wrong set reports red on a healthy build**, and that is twice in
two sessions the instrument needed fixing before the result could be trusted.

## Still owed

- **`📍 Here?`** — the code splits no-address from lookup-failed and **nothing records it**, so the row
  is unread rather than unchanged. Flagged before the batch, which does not make it less of a miss.
- **The opener leak gate is unproven in both directions** — one firing, no rescue. It needs a batch
  with more first-attempt leaks before the number means anything.
- **A human playtest.** The batch is the scripted player; nobody has watched the country clue arrive
  in a thread, and the reveal's lead-in appends when the clue *lands*, so a bubble already on screen
  gains it a beat later. That is a screen question and no screen has been read.
