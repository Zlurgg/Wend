# Lessons — the evidence behind the standing rules

> **Read on demand. CLAUDE.md carries the TRIGGER, this file carries the WHY.**
>
> Created S103, and the split is the point. CLAUDE.md's *Standing rules* said, of itself, *"one line
> and a session citation — if a rule needs a paragraph, the paragraph belongs in the session file"*,
> and then drifted: forty-odd rules had grown to three and four lines each, carrying their whole
> derivation into a file that is auto-loaded every session.
>
> **Every rule stays loaded as a trigger** — the trigger is what makes you stop and check — and its
> evidence is one file-read away. **Nothing here was deleted from CLAUDE.md; it was moved.**
>
> **Why not an archive of closed-surface rules,** which is what this file was first asked for: the
> audit found that category nearly empty. Earlier prunes had already done it — the opener's settled
> points are one line in *Do not re-litigate*, the continent rung likewise, and the E2B / lens /
> LiteRT material was deleted from the build at S80 and from the file at S99. What remains in
> Standing rules governs live surfaces, so unloading it would be unloading live lessons.
>
> **When a rule is added to CLAUDE.md, its derivation belongs here**, not in the one-liner.

---

## On measuring

**Run the check against the batch that showed the problem, and read the OUTPUT.**
S98 established that a green result from an instrument nobody has exercised is indistinguishable from
a blind one. S101 sharpened it to which *end* you read: the rotation's feed histogram moved perfectly
(Understand led 0 of 15 games, exactly as designed) while the clue-level food number barely moved,
11/15 → 9/15. The fix worked on the input and the output did not follow, and only one of those two
numbers is the thing anyone cares about.

**A baseline is a measurement, so get it wrong *before* the batch (S98).**
A baseline computed after the fact is fitted to the result it is supposed to judge.

**A test is blind along every axis it does not measure (S96b).**
S96's artefact test asked `east − west ≥ 300°`, which is a true statement about antimeridian wraps and
a silent one about latitude. Norway then framed pole-to-pole on the first real game: 44° wide, and
12,855 km *south* to Bouvet Island. The test was not wrong; it was answering a different question.

**A threshold that separates a corpus by each item's WORST case does not separate every case (S96b).**
Directly relevant to any future fame threshold: separating *Hershey* from *Grünkohl* on sitelinks is
the same shape of claim, and it fails the same way if the ranges overlap anywhere.

**When an architecture changes what gets counted, the denominator moves silently unless you move it
on purpose (S98).**
Seen twice more since: S100's clue-only batches removed the opener from the denominator, and S103's
first arrow-only row pooled builds from before the region rung had a voice and reported a 71% silence
rate that was pure build history.

**When a harness must correct for a constraint, check which axis the READ depends on before choosing
which one to move (S95).**
The contaminated batch was internally consistent, and **the false result was more believable than the
true one** — which is why it survived a read.

**A fake that is only accurate enough for today's inputs goes vacuous silently when the inputs change
(S96).**
The ladder batch modelled a country as a circle centred on its own answer. That is the one shape that
cannot produce a border crossing: every pin at a given radius is equidistant from the border, so a
guess is either always inside or always outside and bearing never matters. It was a cosmetic
inaccuracy until the script scaled its guesses to the established unit, at which point the test that
proves the map constraint is wired went quietly vacuous.

**A measured result is the HARNESS, not the sentence written about it afterwards (S100).**
*"S76 fed the country language + dish"* was carried in CLAUDE.md, in a kickoff and in two KDoc blocks.
Reading `read_clues.py` — the harness that produced the result — showed it fed **the unit's own
Wikivoyage article**: Eat / Climate / Talk / Understand, capped, name-stripped, 900 characters. The
döner kebab and the *Deutsch* came **out** of the prose; nobody handed Bonsai a dish. A description of
what the model *wrote* had been promoted to a description of what it was *fed*, and S99 shipped a rung
"deliberately half-fed" against a half that never existed.

**A COUNTER can sit inside the range of the arm it was built to separate (S101).**
The country-recall probe's run-to-run overlap was 0.04–0.23 against the continent mush S80 killed at
0.10–0.20. The counter could not have decided the question, because **low overlap is what mush looks
like when the wording moves and the content does not.**

**A harness must not be weaker than the thing it measures (S101).**
The off-repo `read_rungs.scan_terms` matched on `\b` and read *"D.C. was established"* as clean. `\b`
cannot fire after a trailing `.`, so a word-boundary rail is blind to every dotted abbreviation — and
the app's own `detectLeak` catches it. S103 ported the app's rule into `read_ladder.py` for the same
reason.

**Check the CODE before fixing the DATA (S102).**
A probe reported P36/P38 returning *Melbourne* and *pound sterling*, which looked like a data problem
worth a filter. The readers already drop `P582`-qualified (former-value) statements, added at S51. The
probe was not replicating the code it probed.

**A NEW instrument is an unread instrument (S102/S103).**
S102's weld detector reported 2 welds reaching a player; the truth was 0 — Andorra's `II` is *World
War II*, Fox Glacier's `th` is a quoted phonetic. S103 re-ran it across four sessions and found
**five** false positives, not the two the kickoff named, adding `Te` (*Te Waka-a-Māui*), `Si` (*Wat Si
Muang*) and `KL` (*KL Sentral*). **And hand-reading the contexts it flagged is where the session's
fourth defect came from** — the stranded possessive — so validating in both directions is not a
formality, it is where the next finding lives.

**A fix and the instrument that reads it get written in the same sitting (S103).**
Nothing independent ever looks at the instrument. That is the root of four defects across S102 and
S103, every one of them in a reader rather than in the app.

**A check on the INPUT to a fix is not a check on the fix (S103).**
The rotation-distinctness warning compared `(lead, window)` — what was *chosen* — when five per-section
windows decide what is actually *sent*. It reported "ONLY 2 distinct of 3" over three different feeds.

---

**A COMPILE-VERIFIED PORT IS VERIFIED AGAINST THE ONE FAILURE THAT CANNOT OCCUR (S104).**
S103 ported the map surface to maplibre-compose 0.15.0 and committed it *"compile-verified only; no
device ran this session"*. It hid **two fatal crashes**, and the reason neither could be caught by
compiling is structural rather than unlucky:

- the missing renderer was a **`runtimeOnly` artifact** — nothing references it from Kotlin, because
  its whole job is to put an `.so` in the APK, so there is no call site for a compiler to resolve;
- the `OutOfMemoryError` was a **memory heuristic** — a number computed at runtime from the device's
  heap limit, which has no type and no symbol.

S103's own rule reads *a dependency bump that only breaks compilation is the easy kind*. This is its
corollary and the expensive half: **the parts that break NOTHING at compile time are the ones that
take the app down.** The half of the 0.15.0 bump that broke compilation (`OrnamentOptions`,
`GestureOptions`) was found and fixed in a session with no device; both halves that broke nothing were
found in the first ninety seconds of running it.

---

## On deciding

**A LEAK RAIL CANNOT BE BUILT ON WIKILINKS (S104).**
The cheapest of the four leak-by-fame options was to resolve `[[links]]` in the fed section to
Wikidata entities and score them — no NER, no model as referee, and it runs on the INPUT where every
other rail already lives. Measured over the sections the records say each clue was fed from:
**1 entity-linked · 1 media-embed · 5 bare**, of 7 occurrences.

The ratio is not the finding. **Where the split falls is.** *Hershey* carries both forms in one
sentence:

    '''Hershey's Chocolate''' — The iconic candy company is
    headquartered in the eponymous town of [[Hershey]].

A link-based rail strips `[[Hershey]]` and leaves the **bolded, line-leading** `'''Hershey's
Chocolate'''` — which is precisely what [[project-1bit-vivid-detail-hijack]] says the model reaches
for. It removes the citation and keeps the leak. **Not partial coverage: perverse on the one case that
has both.**

**And the source moves under any rail tuned to it.** Two of the four known cases could not be scored
at all — *New York* left `United States/Climate` and *Kaaba* left `Saudi Arabia/Talk` within the
**eight days** since S102 — while *New York* now appears in **~32 sections** of the US article. A
threshold validated on one snapshot of Wikivoyage is validated against a moving target.

---

**A STATUS LINE ABOUT ONE SESSION BECOMES A CONSTRAINT WHEN READ IN THE NEXT (S104).**
CLAUDE.md said **"No device, no batch"** and the S104 kickoff said the batch runs *"on device"*. Both
read as a hardware gate, and S104 opened believing it was blocked. All 30 records of the last three
batches carry `('Google sdk_gphone16k_arm64', 'CPU')`: **the emulator is the platform of record** and
has been since at least S100. The original sentence was true — S103 ran no batch — but it was a fact
about that session written where a standing condition goes.

---

**Probe the data before picking the fix (S96).**
S96 went against three of its own kickoff's four recommended fixes. Every time, ten minutes of probing
changed the question rather than answering it.

**A constraint written before anyone counted is not a constraint — and neither is a RELAXATION
(S79 vs S97; S99).**
S99's kickoff proposed freeing the language at the country rung outright, reasoning that a language
*narrows* where a demonym *resolves*. Counted over the 79 recorded games with a country rung, the
language this pipeline feeds is unique to its country in 32 of them — *Hungarian*, *Estonian*,
*Thai*, *Armenian*, *Amharic*, *Luxembourgish*, *Bokmål*. The blanket relaxation would have leaked in
a third of games.

**Know WHY a term is withheld: because it is unearned, or because it resolves (S99).**
The country's own *name* is withheld because nothing has been established — a fact about the chain. A
demonym and a one-country language are withheld because they resolve — a fact about the term. Those
had been collapsed since S81, and they disagree exactly where the chain degrades.

**Before scaling a constant, check what was resting on its being constant (S95→S96).**

**Denying credit and denying the attempt need different burdens of proof (S95).**
`failureAltitude` stops where it cannot *confirm* (it is withholding a reward). `firstKnownOutside`
acts only on a positive *contradiction* (it is taking something away). 42% of pins resolve to no
country at all, so this is the common case rather than an edge.

**Feed the surface every game HAS before the surface some games REACH (S98).**
The clue reserve held the best-ranked near-pins back unconditionally and cost the opener its pin in 7
games of 10. The clue has a fallback; the opener has none. Corrected mid-session by the user, to a
floor.

**A source is not right because it is the one already wired up (S100).**
Wikivoyage is the right source at the TOWN rung — its listings *are* named things in this town — and
was inherited upward unasked. A Wikivoyage **country** article is written for someone who has already
chosen the destination: its job is get in, get around, sleep, eat, not to identify the country,
because the reader already knows which one it is.

**A source is not right because it is written to DESCRIBE, either (S101).**
Wikipedia was the obvious challenger and the A/B split. Wikivoyage's schema is a **template** and
Wikipedia's is proportional to **notability**, so the challenger thins out exactly where the rung
needs help most: no Cuisine section at all for Florida, New South Wales, Tierra del Fuego or Canada.
`District of Columbia` also redirects onto `Washington, D.C.`, collapsing the region rung onto the
answer. ⇒ **do not swap**; the open question is the hybrid.

**The property that makes a source better is the property that makes it LEAK (S101).**
Wikipedia identifies because it is written to — *bordered by Maryland to the north, Virginia to the
south* — and none of that is in the chain, so no chain-built rail can see it.

**Specificity is where a falsehood becomes both detectable and damaging (S101).**
Wikipedia's failures are confident wrong numbers — a scrambled statistic list, an invented succotash.
Wikivoyage's are vagueness. The second is a worse clue and the first is a worse lie.

**A LEAK RAIL CANNOT BE CLOSED BY ENUMERATION (S102).**
Batch two leaked *Hershey*, *New York* and *the Kaaba* — none a capital, a currency or a neighbour.
The unit's own article names the unit's famous things, so for every class enumerated the article
supplies another. P36 and P38 were worth adding because a batch **measured** them; adding P47, then
P1376, then a brand list is a treadmill. The class as a whole needs a different mechanism.

**Build the rail for the failure on the SHIPPING path (S102).**
P47 neighbours leaked only in the rejected Wikipedia arm, so they are excluded on purpose.

**Measure the channel you are KEYING ON, not the one you are fetching (S103).**
The image cap's entire design rested on *every fed pin* — 93% coverage, median 3 a game — while S93
had keyed images on what the opener **named**. Keyed correctly: mean **0.98** images a game, 44% of
games zero. **Supply was lost at the naming step, not at the source** (92% of named pins have a P18).

**A dependency bump that only breaks compilation is the easy kind (S103).**
maplibre-compose 0.15.0 deleted `OrnamentOptions` and reshaped `GestureOptions`, which the compiler
says loudly. It also moved the scale bar, compass, logo and **attribution** into an opt-in
`MapOverlay`, so `MapOverlay.None` would have compiled, looked right, and silently dropped the OSM /
OpenFreeMap attribution the tiles are licensed under. **And a deliberate upgrade is work, not stray
state** — port to it rather than reverting it.

---

## On the code

**A newness rule keyed on OUTPUT only works if the output always NAMES what it spent (S57/S97/S98).**
S57's dedup-by-output holds at the opener↔clue boundary. *Within* a set generated together it fails:
a clue can spend an item by **describing** it without ever writing its name, so the item survives a
name-keyed subtraction and returns to the *primacy slot* of the next pool — the slot a 1-bit model
reads loudest. Played, that gave 9 of 13 consecutive clues the same lead item, and Boston told the
Saugus Iron Works story twice. ⇒ partition within a set, dedup across the boundary.

**A scoping rule keyed to what is in the STRUCTURE is not one keyed to what the PLAYER HAS BEEN TOLD,
and they diverge precisely where the structure degrades (S97).**

**A proxy that holds because of a timing accident stops holding the moment you fix the timing (S98).**
`durationMs` and the player's actual wait were the same number under S97's pass-through and came apart
under pre-generation, where the common case is ~0.

**Making a stub real can open a hole the stub's SPEED was hiding (S97).**

**A structure that is safe because only one case exists stops being safe when you add the second
(S99).**
The clue queue was a flat FIFO for five sessions and became a leak the day a second rung served: a
town clue popped at the country rung carries a forbidden set computed where the country was already
free, so it can hand over the thing the player is hunting.

**"Allowed to speak" and "has something to say" are different questions, and a flag raised between
them is paid for by the player (S99).**
The country rung held the Commit button for ~45 s to serve nothing.

**A check scoped to the wrong set reports red on a healthy build (S99).**
The blind-instrument rule with its sign flipped, and it fired twice in one session: the partition
check counted across rungs, then across *dropped* clues, so a slice refused twice for leaking read as
a broken partition when nothing had reached a player and the rail was working.

**A thin surface makes the model write MORE, not less — and reach PAST what it was led with
(S99/S101).**
One fed fact gave the country rung 113-word clues against the town's 59, because the model fills what
it was not given with invention. And three of four food holdouts were led with climate or talk and
went to food anyway, so a replacement has to be as dense as what it replaced.

**`named` is a proxy for grounding and they diverge where naming is unnatural (S98/S99/S100).**
St. Christoph's clue **used** German — *"Guten Morgen"* — without ever writing the word, scored
`named = 0`, and the retry fired on the best clue in the batch. It is systematic at the country rung:
at an altitude where naming the unit is *forbidden*, demonstrating the material is more natural than
naming it. S98 saw it once and read it as luck. **S100 scoped the gate to the TOWN rung**, where the
fed items have names worth saying.

**The model does not treat a fragment as noise — it treats it as a NOUN and builds a sentence around
it (S100).**
Morocco's Eat section ended *"limited to the ha"* and Talk began *"Road sign in Arabic…"*; the output
was *"the **ha Road sign** is used in Arabic, Berber, and French"*. Malaysia got *"Langkawi and Pe"*
out of *Penang*; D.C. got *"Dupont C."* recited verbatim. 4 of 15. ⇒ a cap must land on a sentence.

**A rail built on word tokens cannot see an abbreviation (S100).**
`answerTokens` keeps runs of ≥3 letters, so `D.C.` yields no tokens at all and the DC region article
went in with the answer's name intact, twice. **Fixed at S102 for the shipping rail** by the shared
`leakRegex`; `redactKnownPlace`, the near-pin path, still has it and is unmeasured.

**Feeding a fixed head of a fixed article makes the primacy slot a CONSTANT (S100).**
Constant in topic across places — food led 12 of 15 clues — and constant in wording within a place:
both USA games opened on *"Buffalo wings are served with celery and blue cheese"*, the same sentence
S76's own USA cell produced. S101 rotated it and **only half the defect moved.**

**The model does not prefer a TOPIC, it takes the DENSEST thing it was given (S101).**
Food ran 12/15, 6/15 and 0/15 across Wikivoyage, Wikipedia-shape-matched and Wikipedia-lead-first. The
monoculture is a joint property of **source and order**, and neither dial alone reaches it.
[[project-1bit-vivid-detail-hijack]] stated properly.

**A RAIL WITH TWO MATCHING RULES HAS TWO ANSWERS TO ONE POLICY QUESTION (S101/S102).**
The input strip was token-based (`answerTokens`, minus a `GENERIC` list); the output scan was
phrase-based with letter lookarounds. That asymmetry is why `D.C.` passed one and not the other, and
why *New South Wales* stripped to **New South** — which a player completes instantly and which the
scan cannot see either. **S81 deleted `detectBareLocationLeak` for this exact reason** and it had
reappeared inside a single rail. Both halves now share `leakRegex`, with an invariant test.

**A weld defeats the name-strip, not just the reader (S101/S102).**
A boundary-anchored rule cannot see the absence of a boundary, so `brunchesAustralian` carried a
forbidden demonym straight through; the model then un-welded it, wrote *"Australian cuisine"*, and the
clue was refused. The strip needs a second pass keyed on the weld's own signature — a phrase welded to
the end of a lowercase word. ⇒ the raw-section extractor is a RAIL fix, not a tidy-up.

**A leak rail built from the CHAIN cannot see what RECALL produces (S101).**
Landmarks, neighbours, straits and areas resolve the answer and are in no chain. Seen twice: the
recall probe's arm B printed the National Mall, the Harbour Bridge, Kuala Lumpur and the Everglades
while its leak counter read 0/30.

**REORDERING IS NOT VARYING (S102).**
The per-section caps total 1,080 characters against a 900 budget, so *every section is fed every game*
and rotating the leader changed the order of a **fixed** set of facts. Two Australia clues from
different leaders said the same things — 25 million, sixth largest, 3,000 hours of sunshine, smashed
avo — and Arches drew `Eat+0`, which **is** `ROTATION_OFF`. ⇒ vary the *window*, not the sequence.

**The LEADING slice dominates the clue even when the tail differs (S102).**
Pittsburgh and Chicago drew the same leader, opened on the same source sentence and produced the same
falsehood — *"the Mediterranean coast"* of the USA — out of feeds whose tails were different.

**An excision leaves residue that the model reads as prose (S102/S103).**
A dangling ` .` reached a player (*"restaurant in ."*), and a stranded `'s` reached a feed: the phrase
ends **before** the apostrophe, so the letter lookahead matches, the name goes, and the possessive
survives as its own word — *"(the canoe of Māui). 's economic, social…"*, a sentence opening on a
possessive. Both are now counted by `read_ladder.py` rather than hand-scanned.

## S105b — do not pay a model to choose from a list; it answers by POSITION

**The arm.** Offer the town clue's whole ranked menu (6 items, against the shipping 2), ask the model
in a separate cheap generation *"which one of these would tell someone the most about where this
place is?"*, then narrate the winner with `CLUE_TASK_TOWN_V1` byte-identical. Two stages rather than a
clause, specifically so S76's merged "build around the most distinctive thing" failure — over-stripped
prose, confabulated specifics — could not recur: stage 1 can only emit a number.

**The first read looked like a strong positive.** 22/24 picks parsed and **22/22 chose over our
ranking**, repeatedly rejecting a famous-but-wrong lead (Alcatraz Island for *Castro*-Noe Valley,
Saint John for Jost Van Dyke).

**The shuffle control killed it.** With the menu shuffled and the permutation recorded, position and
rank become independent:

```
n=24   mean POSITION on page 0.68   mean RANK in our deal 0.55   (0.50 = no preference)
position {1:1, 2:4, 3:1, 4:6, 5:2, 6:10}      rank {1:1, 2:5, 3:5, 4:4, 5:6, 6:3}
```

**10 of 24 picks took the last item shown** (uniform is 4); the rank histogram is near flat. The model
was choosing *where a thing sat on the page*. Unshuffled, our lead always sat at position 1 — the one
position it almost never picks — so a positional habit read as a judgement about our ranking.

The instrument was checked before the verdict was believed: the deal's lead reached the last position
**twice in 24 menus** while the model picked last **ten times**, so the shuffle worked against the
effect rather than producing it.

⇒ **A small model asked to select from an enumerated list is answering a position question.** Any
result from such a prompt is uninterpretable without an order control, and the control is one line.
It also cost a generation per clue — median clue wait **0.0 s → 21.9 s** — against the session's
biggest known weakness. Removed at S105b.

## S105b — sitelink rank puts the FAMOUS thing FURTHEST AWAY

Near-pins were ranked best-first by sitelinks. Measured over 29 recorded games, **the lead was not the
nearest available pin in 17 of the 19 games that had a choice**:

| anchor | led with | sat unused in the same pool |
|---|---|---|
| San Francisco/**Castro**-Noe | Alcatraz Island 7.4 km (65 sl) | **Pink Triangle Park 0.2 km** |
| **Mykonos** | Delos 7.9 km (80 sl) | **Paraportiani 0.4 km** |
| **Karachi** | Mazar-e-Quaid 3.5 km | **Masjid e Tooba 0.0 km** |
| **Heerlen** | Aachen 13.8 km (143 sl) — another **country** | Kasteel Hoensbroek 6.0 km |
| **Basel** | Goetheanum 9.1 km — another **town** | Dreiländereck 2.5 km |

**The mechanism is not a sort bug, it is what sitelinks measure.** Fame rises with distance, because a
wider net catches bigger fish, so *most famous inside the radius* trends toward *somewhere else*. Same
finding `probe_sitelink_fame.py` reached from the other side: sitelink count tracks fame, not local
identifying power.

⇒ **The clue lead is ranked by DISTANCE, sitelinks as tiebreak** (S105b). No new constant: every pin
has already cleared a category slot and an enwiki article, so among things that are all recognisable
the nearest is the one Pip could have gone to — the conceit, not a heuristic. **Scoped to the clue
lead**; the opener still feeds the fetcher's order, and re-ordering a surface S92 declared finished
wants its own read.

## S105b — a name-keyed dedup cannot see one place under two languages

Paris/1st was offered the Louvre **twice**: `Louvre Museum` (pin) and `Musée du Louvre` (listing). The
two strings share no token, so neither `placeKey` normalisation nor the title fallback could equate
them, and the duplicate spent one of three clue slots on a repeat. Fixed by also matching
`NearPin.qid` against `Listing.wikidata`.

**This does not reopen the containment rule S91 rejected.** A QID *is* identity, so it is a **stricter**
test than the name match, not a looser one — it cannot delete *Golden Gate, Vladimir* because some
listing is called *Vladimir*. Surfaced only because the removed arm printed the whole menu it was
offered: **an instrument built for one question found a defect in another.**

## S106 — a corpus-wide count can be true of the CORPUS and false of the BUILD

The case for fixing File-link handling inside `cleanWikitext` rather than downstream rested on a
number: **108 recorded openers were fed the literal token `thumb|`**. The count was correct. It was
also **entirely sessions 40–56** — every session from 83 onward is zero, because the opener stopped
feeding raw article prose and now feeds structured listings and pins.

So the pre-registered check written to verify the fix (*"image-param residue in anything fed to the
model"*) came back 0 — and **the previous session's batch came back 0 too**. The check could not have
failed. The evidence that actually stood up was a controlled comparison (the identical caption from
the identical section, no longer the sentence's subject) and the live on-device slice.

**The rule:** a count over `docs/test-results/**` spans every architecture the project has ever had.
Before quoting one as a present-tense fact, **break it down by session** — the shape of the record
changes underneath it, and a field that no longer exists reads as a clean zero rather than as an
absence. This is the blind-instrument rule (S96b) with the axis being *time*.

## S106 — do not change on one finding (user)

*"There are too many possible outcomes for that."* Said of the caption drop, which rested on **four**
caption exposures in a single batch, two of which confabulated. The change was built, unit-tested, and
**left switched off** pending a second batch.

**The distinction that makes this actionable** — the other three S106 changes were not one-finding
changes and were kept:

| change | what it rested on |
|---|---|
| the name-hand demotion | 1,044 games, 343 clues, 16 reaching a player |
| the caption **weld** (terminate) | S101, S102 (twice) and S106, plus 53 of 65 File links in one article |
| the map re-fit | one game — but a **user request** with an unambiguous mechanism |

⇒ **a user asking for something is not a finding**, and a structural count is not one either. What the
rule bites on is *behaviour observed a handful of times and generalised*.

## S106 — the aim was not the fault, and measuring the failing case said so

The scripted player's misses were re-aimed at the established unit's centre, and two refusals survived
at Letchworth State Park. The obvious next move — narrow the bearing spread — was measured before it
was made: at the distance the script **actually used** (200 km, `SCRIPT_NEAR_FRACTION`, not the 595 km
of `SCRIPT_FAR_FRACTION` a first pass assumed), *every* spread from −36° to +36° lands in Ontario,
including **0°**. Due west of Letchworth is the north shore of Lake Erie.

**Aiming at a centroid is not a proof of staying inside a non-convex unit**, and the United States is
concave around the Great Lakes. The retry loop remains the authority. Two lessons in one probe: the
fix would have done nothing, and **the first measurement used the wrong constant and looked fine** —
it reported every spread safe, which is the answer that stops you looking.

## S106 — the second batch answers the half n=4 cannot: the COST

The caption drop was held back under *do not change on one finding* — 2 confabulations in 4
caption-fed clues. What shipped it was not more evidence of the **benefit**; it was a measurement of
the **cost**, which the original finding could not speak to at all:

| | captions kept | captions dropped |
|---|---|---|
| captions reaching a feed | 4 clues fed one, 2 confabulated | **0 of 83, across 8 articles** |
| clues served / dropped | 36 / 5 | **39 / 4** |
| COUNTRY · REGION · TOWN served | 9 · 3 · 24 | 10 · 5 · 24 |
| grounded | 21/24 | 21/24 |

**The two halves of the decision have different evidence bars, and that is what makes the rule
workable.** *Does removing this help?* needs replication, because a behaviour seen four times has too
many candidate causes. *Does removing this cost anything?* is answerable from **one** well-exercised
run, because it has a large denominator (83 captions available, 0 arriving) and a null result is the
whole answer. A change whose cost is measured at zero is cheap and reversible even when its benefit is
still n=4.

**Check the exercise first, or the cost read is the vacuous one.** "0 captions reached a feed" is only
a result because 83 were available to reach it; on a draw of caption-free articles the identical number
would mean nothing — the S102–S105 *green means unexercised* rule, applied to the control rather than
the arm.

**And what the second batch cannot buy:** recitation (56% → 41%) and welds (3 fed/1 reaching → 1/0)
both moved favourably and **neither is claimable**, because a fresh random draw changes the anchors and
the articles. Say so rather than banking them.

## S106 — the model fills a hole, so deleting a value is not neutral

`RE_TEMPLATE_FLAT` deleted every `{{…}}`, which is right for `{{isbn}}`, `{{infobox}}` and
`{{see also}}` and wrong for `{{f|100}}`. The United States article's *"Temperatures over `{{f|100}}`
sometimes invade the Midwest… with all time records as high as `{{f|115}}`"* arrived as

```
Temperatures over  sometimes invade the Midwest and Great Plains, with all time records as high as .
```

and the clue supplied *"exceeding 90°F"*, *"105°F or higher"*, *"120°F"* — **none of them in the
article**. Same lesson as the isolated caption in another costume: *the model does not read a gap as
absence, it reads it as something to supply.* It is also part of the *dangling punct* row — `as high
as .` is what a deleted value leaves behind.

**Rendering ONE unit is the load-bearing half.** The real templates render both — `{{c|20}}` is
`20 °C (68 °F)` — and the same batch produced *"evenings remained cool and fell between 20°C and
68°F"*, which is **one temperature read as a range**. Feeding the conversion would have traded a hole
for a fake range, i.e. fixed the confabulation by supplying a different one.

**And it is not a one-finding change**, which is what let it ship the same session it was found:
across the fed sections of 40 articles, **199 of 387 deleted templates carry a number**, `{{c}}` ×56
and `{{f}}` ×44 being half. A property of the source is not a behaviour generalised from a handful of
observations — see [the one-finding rule](#s106--do-not-change-on-one-finding-user).

**What was deliberately left deleted, and why saying so matters:** currency (`{{sek}}` ×3,
`{{eur}}`/`{{€}}` ×2). S102 measured a clue spending half its words on a forint price list, and a
currency symbol is a typed forbidden term at some rungs — seven instances is not worth that risk. A
silent inclusion would have been the easy mistake.

---

## S107 — a row can report CLEAN because the fix before it made the defect look grammatical

`STRIP RESIDUE` printed *"none on either side — every excision closed up after itself"* for four
sessions while the real feed-side rate was **30–45%**. Both S103 shapes require the excision to have
left the **whitespace** behind (` .`, a spaced `'s`); where the space collapsed with the noun, the
scaffolding stands flush against its punctuation or its verb and nothing matched. Found by hand, off
the one clue that reached a player:

> *"At the federal level, and English are the official languages of, serves as the lingua franca of."*

**The uncomfortable half: S102's own fix is inside the mechanism.** `ORPHAN_PUNCT` turns
*"a restaurant in ."* into *"a restaurant in."* It removed the visible artefact and left the broken
sentence — which now reads as **finished**, so the model recites or repairs it rather than skipping it,
and the repairs corrupt facts (twice in one batch, turning family-membership into co-location). The
residue did not stop at S102; it stopped looking like residue.

Re-read with two shapes added, the archived batches report **5/40 (S105)**, **12/36** and **9/39**
(S106) rather than the near-zero they showed at the time. **Any S102–S106 claim resting on that row
being 0 is unread, not verified.**

So the S107 fix is not more tidying: a sentence the excision left headless is **dropped**, refusing
rather than thinning on the threshold `sliceWindow` already uses. Residue in a feed went **47% → 8%**,
and the predicted cost did not occur — median fed body 732/707/743/726 across four batches, because
`capAtSentence` refills from a 1,080-char section budget capped at 900.

**The generalisation:** when a fix removes a defect's *signature* rather than its *cause*, every
detector keyed on that signature goes quiet, and the quiet reads as success. Ask what the fix made
invisible, not just what it removed.

---

## S107 — a BASELINE computed on a different denominator is not a baseline

The kickoff pre-registered recitation against **16/39 (41%), longest 11w** and named it *the counter
most likely to move*, since the value-template fix hands the model quotable digits. That figure is
**all-rungs**. A clue-only batch generates COUNTRY and REGION and nothing else, and the TOWN rung
recites less — so on the rungs actually being compared the pre-fix rate is **25/42 (60%), longest
18w**.

Measured against the right denominator the arm never moved: **58%, 45%, 57%, 53%**, longest 17w, 12w,
18w, 10w. The row I reported as a rise after batch one was the wrong comparison, not a result.

This is [S98's denominator rule](#s98--when-an-architecture-changes-what-gets-counted-the-denominator-moves-silently)
fired on the **baseline** rather than on the result, which is a place nobody had thought to look. A
pre-registration is only as good as the number it registers against, and that number needs its own
provenance check: *which rungs, which batches, which architecture*.

---

## S107 — ONE DRAW IS NOT A BAND

After the first arm batch I reported COUNTRY clue length as moving the wrong way — 58w pre-clause
against 67w with the clause — and flagged it as the S99 *"a thin surface makes the model write MORE"*
axis. Against **all five** pre-clause batches the medians are **61, 75, 60, 63, 58**: a between-draw
spread of **17 words**, with the arm sitting inside it, and the batch I had compared against being the
**lowest of the five**. Two batches later the arm finished at **60w** (REGION **47w**) — the bottom of
both bands.

There was no effect. The workflow rule already says to check between-draw variance against
between-scaffold variance before tuning on a metric ([[feedback-fresh-anchors-each-pass]], S77's
~20pp vs 0–3pp measurement for opener naming), and the same discipline applies to reading a
regression, not just to chasing an improvement. **A single-batch comparison can only tell you a metric
moved; it cannot tell you the arm moved it.**

---

## S108 — A COVERAGE COUNT IS NOT A SELECTION RULE

S103 asked *does this unit have a flag* and answered 94% at admin-1, using `wdt:P41`. That is the
**truthy** predicate: it flattens rank and qualifiers away and returns one row per value. Perfect for
counting whether a property is populated; useless for deciding **which value to use**.

Q183 (Germany) carries **seven** P41 statements. One is `preferred` — the current flag. Six carry
P582 (end time), and one of those is `Flag of Germany (1935-1945).svg`.

Measured over the 86 corpus units that resolve (`tools/probe_unit_flag.py`), **three get a different
flag from a first-statement read than from a rank + historical filter**, and one of the three is the
**United States at 98 draws** — its first statement is the 49-star `Flag of the United States
(1959–1960).svg`. Roughly a third of games would have flown a wrong flag on a number that was
correct about coverage.

The filter that fixes it was already in the repo: `SUBNATIONAL_QUALIFIERS` (P1001 / P518 / **P582**),
written for the official-language rail at S51. *A former flag is a former value* is the same fact P582
already encodes for a former language. After it the pick is unique for 83 of 86.

**The general form: when a property is multi-valued, "has a value" and "which value" are different
questions, and a probe that answered the first does not license building on the second.**

---

## S108 — CHECK A PROPERTY'S DATATYPE, NOT JUST ITS COVERAGE

The unit channel shipped with a degrade chain of `P41 → P94 → P237`, built on S103's table, which
showed P237 present on 23% of admin-1 units. Enumerating the corpus's own entities **by datatype**
rather than by has-a-value:

> **P237 is `wikibase-item` in 62 of 62 corpus cases.** Germany's is Q133018 — an item *describing*
> the seal, not a filename. A string read of it is always null.

So the third rung was **structurally incapable of firing**, not merely rarely needed, and the chain
was two rungs wearing three. The image-valued property is **P158 seal image**. Swapping it in rescues
**0** units — P94 already reaches everything P158 would — so the fix is correctness, not coverage,
and the doc says that rather than showing a green 42/42.

**The batch could not have found it.** All 42 units answered on P41, so the fallback was never
exercised — [S106's rule](#s106--check-a-control-is-exercised-before-reading-it) with a second edge:
an unexercised control can be not merely unproven but *impossible*, and only the datatype says which.

`wdt:` tells you a value exists. It does not tell you the value is a file.

---

## S108 — A NEW CHANNEL'S ROWS MUST LEAVE THE OLD READER BEFORE ITS COUNTERS RUN

`read_ladder.py`'s clue counters — recitation, welds, header residue, strip residue, misattribution,
the leak scan, the word count, the grounding gate — every one of them takes a **string**. An image
clue has none.

Dropped into the same loop, an image row does **both** available harms at once:

- it is **counted** by instruments that cannot see it, so a batch reports a clean pass on a channel
  none of them measured (the S96b blind-instrument rule);
- and it **drags the text channel's own denominators**, because a 0-word clue that recited nothing is
  indistinguishable on paper from a 0-word clue that recited nothing. Recitation would have read
  22/84 instead of 22/42.

So the row is branched out at the top of the loop, before `clue_rungs` and before anything appends to
`clues_served`, and the channel gets its own section with its own rows — of which two (*does it
resolve the unit*, *does it resolve it TOO FAST*) are printed as material for the human read and
**named as not computable**, because both are questions about a player.

**The denominator is the control** ([[feedback-verify-the-control-is-held]]): a new channel that
shares a reader with an old one must not change what the old one is dividing by.

---

## S108 — AN ANCHOR LABEL IS NOT A GAME IDENTIFIER

The unit-image reader's first run on real data reported *"the same file served twice in one game:
Bangkok/Yaowarat and Phahurat — Flag of Thailand.svg"*. It was two **separate games**:
`anchorPicker.pick(lastAnchorLabel)` only avoids the *immediately previous* label, so an anchor can
recur inside one 30-game batch.

The repeat detector was keyed on `anchor_label`, and so — latently — was the placement join. Both are
on `session_id` now.

Cheap to say and easy to repeat: **a record's most human-readable field is rarely its identity.** Any
per-game aggregation keyed on the place rather than the game will silently merge two games the moment
the draw repeats, and the draw repeats about once in thirty.

---

## S108 — WHEN THE SURFACE MOVES, THE KEY MOVES, AND THE SUPPLY FIGURE MOVES WITH IT

Three image-supply figures are in circulation and **all three are correct**:

| measured | keyed on | mean | zero |
|---|---|---|---|
| S89–S91 | every **fed** pin | 3.1 | 5% |
| S103 | pins the **opener named** | 0.98 | 44% |
| S108 | items a **town clue was fed** | 2.45 | 20% |

The photographs never changed. **Each figure is a different subset of one pool, selected by wherever
the image was going to be shown at the time it was measured** — and S103's, which drove
`image-channel.md`'s headline decision (*"the cap is not the design problem, the fallback is"*),
subtracted **twice**: it counted pins only, missing the 24% of fed items that are menu listings with
a `wikidata` id, and it counted only what the opener *named*, when a town clue is dealt the
**complement** of what the opener spent.

Move the image from the opener to the clue and the decision flips back.

This is [S98's denominator rule](#s98--when-an-architecture-changes-what-gets-counted-the-denominator-moves-silently)
in the design direction rather than the reading one: **a supply measurement is only valid for the
surface it was keyed for, and a decision inherited from it expires when the surface moves.** Keep the
old row with its keying beside it — it is not superseded, it is answering a different question.

---

## S109 — A JUSTIFICATION'S SCOPE IS PART OF THE RULE

The town image is keyed *named, else fed-when-it-named-nothing*, and the plan justified the second
branch like this:

> **B is not a failure, it is `namedInOpener` being a string test.** … **no mismatch is possible** —
> there is no other item it wrote about instead.

**True only when there is no other item.** The code applied the branch at **any pool size**, and a
two-item pool obviously has another item the clue could be about. The first batch found it twice in
three rows: Figueres was fed a basilica and a typewriter museum, wrote about *"the museum"*, and was
served the basilica; Oakland was fed San Francisco Bay and a redwood park, wrote about *"the trail …
redwood trees"*, and was served the bay.

**The condition was in the sentence and never in the code.** Nobody removed it — it was never
transcribed, because a justification reads as an explanation rather than as a specification.

⇒ **when a rule ships with a reason, check the code applies the condition the reason assumed.** The
fix is not tuning; it is the same shape as S108 swapping P237 for a property that can actually fire —
making the code do what its own argument said.

Sized before it was changed: over 268 served town clues, 64 named nothing and **33 (52%) were fed
exactly one item**. Half the branch, so the restriction is not an edge-case trim
([[feedback-no-change-on-one-finding]] wants the number before the change, and this one had it).

## S109 — A CHECK KEYED ON A STRING TEST INHERITS THE STRING TEST'S BLINDNESS

The mechanism behind the above, and the more general half. `namedInOpener` matches **names**. A clue
that writes *"the museum"*, *"the trail"*, *"redwood trees"* is describing a fed item **by common
noun**, so the match scores 0 — and any rule that reads that 0 as *"it wrote about nothing in
particular"* has silently substituted its own question for the string test's.

The probe measured case B's **frequency** correctly (23/266) and **assumed** its safety. Frequency was
measurable from the records; safety was not, and nothing marked the difference.

This is [S107's rows-that-said-clean](#s107--a-row-can-report-clean-because-the-fix-before-it-made-the-defect-look-grammatical)
on a new surface: the instrument reported exactly what it measures, and the conclusion drawn from it
was about something else.

⇒ **before building on a test's output, write down what the test cannot see.** For `namedInOpener`
that is: a pronoun, a paraphrase, and a common noun.

## S109 — A COST FIGURE INHERITS THE HARDWARE IT WAS MEASURED ON

The run store and backfill design turns on **273 s median per run**, and the figure was quoted into a
design conversation before anyone asked where it came from. Every one of the 75 games behind it is
`sdk_gphone16k_arm64 / CPU` — **the emulator**, on the CPU fallback, at roughly a third of the GPU
path's speed. The corpus holds 98 games on a real handset and they are S86-era, predating the ladder,
so **there is no device-GPU cost-per-run figure at all.**

The backfill arithmetic — *can generation keep up with a player* — was therefore being argued on the
slowest hardware we own, which biases toward *no*, which is the answer that changes the product.

⇒ same family as [S106's probe run at the wrong constant](#s106--a-probe-run-at-the-wrong-constant-reports-the-answer-that-stops-you-looking):
**a number carries its conditions, and a cost number carries its hardware.** Stamp it, or a design
decision inherits an emulator.

## S109 — A NEW CHANNEL'S ROWS LEAVE THE OLD READER ONLY IF THEY CARRY NO WORDS

S108's rule is *an image row must leave the text reader before its counters run* — correct there,
because a unit image is a photograph and nothing else, and letting it fall through would both report a
clean pass on a channel with no string to scan and drag the text channel's denominators.

Applied unchanged to the town image it becomes **the projection bug, in the instrument.** A town clue
carries text **and** a picture, so `if image_url: … continue` would drop a real clue's words out of
`clue_rungs`, `clues_served`, recitation, welds, residue and the leak scan — the same silent
word-eating the app's own `toChatItems` was fixed for, one layer out.

And the discriminator matters as much as the branch. Keying it on *text presence* would work today and
only today: it is true by coincidence of the shipped shape, and the day an image ships without words
the reader re-files every row without saying so. It is keyed on `image_item` / `image_property`
instead — fields that exist because the channels genuinely differ.

⇒ **generalise a reader rule by what makes it true, not by the shape that happened to satisfy it.**


## S110 — A PACKAGE-PRESENCE CHECK IS NOT A CAPABILITY CHECK

S110's step zero was three `adb` commands and a documentation page, and it forked the whole session:
**present ⇒ build the arm, absent ⇒ different hardware.**

The handset came back *present*, emphatically. `com.google.android.aicore` installed, enabled and
updated. The **SoC-specific** system feature `com.google.android.feature.AICORE_QC_SM8650` — not the
generic one, the one naming this silicon. The bind permission at `prot=normal`. A locked bootloader,
satisfying the one exclusion the docs named. An AICore process that starts, binds and answers.

**Every one of those passed, and the device still cannot run the Prompt API.** The arm's first
runtime call returned `606-FEATURE_NOT_FOUND: Feature 636 is not available`.

⇒ **presence is a property of the package; capability is a property of the provisioning**, and only a
runtime call distinguishes them. Worse, the call does not answer politely: the documented four-state
`FeatureStatus` — AVAILABLE / DOWNLOADABLE / DOWNLOADING / UNAVAILABLE — **has no value for "present
but not provisioned"**, so that state arrives as a thrown `GenAiException`. **Code that trusts the
enum reports a crash where the answer is**, which is how S110's first probe surfaced: as a stack
trace, not a finding.

Same family as [S104's compile-verified port](#s104--a-compile-verified-port-is-verified-against-the-one-failure-that-cannot-occur):
a check that runs everywhere except where the failure lives.

## S110 — A UI LABEL THAT NAMES A MODEL IS A CLAIM ABOUT THE MODEL

The Dev-tools **arm** button printed `nanoNarrator.modelName`. That is a **hardcoded constant**, set
at construction; arming swaps one field and verifies nothing. Tapped on a handset whose probe had
already returned FEATURE_NOT_FOUND, it printed

> `ARMED: Gemini Nano (ML Kit Prompt 1.0.0-beta2) — run the probe before a batch`

and was read on-device as **confirmation that the model existed**. It would have printed the same
words on a device with no AICore installed at all.

**This is [S105's class](#s105--a-defect-that-pushes-toward-the-expected-answer) — a defect that
pushes toward the expected answer — sitting in the instrument, on the very session the instrument was
built, agreeing with the outcome we were hoping for.** It was caught by the user reading the label out
loud, not by anything in the harness.

The fix is an **asymmetry**, and the asymmetry is the lesson: Bonsai may name itself, because
`backend` is set by a load that actually happened and reads `none` until it does. The platform arm
prints **UNVERIFIED** unless `modelVersion` is non-null, which only a successful probe can make true.

⇒ **print what has been verified, or say that nothing has.** A label that states a fact it did not
check is an unread instrument with a confident voice.

## S110 — AN ASSERTED INTERVAL IS NOT A MEASURED ONE

S110's own write-up recorded the platform retry as *"at +40 min, fully settled"*, and used it to
promote a likely reading to a definitive one: *the preview build does not provision this device.*

**The probe files' timestamps say +2.0, +6.2 and +6.6 minutes.** Every retry landed inside seven
minutes of the AICore update. The settling interval was recollection, written down as evidence.

The artefacts caught it because they carry their own `ran_iso`. Nothing else would have — the claim
was internally consistent, agreed with the outcome, and would have been read next session as a
measured fact.

⇒ **when a conclusion turns on elapsed time, take the interval from the artefacts, not from the
account of what happened.** Same shape as [S107's baseline on a different denominator](#s107--a-baseline-computed-on-a-different-denominator-is-not-a-baseline):
the number was real, what it was a number *of* was not checked.

## S111 — A COUPLING AUDIT KEYED ON IMPORTS CANNOT SEE THREE WHOLE CLASSES OF COUPLING

S110 measured the engine as ~90% platform-agnostic with a grep for
`^import (android|androidx|java\.…)`. The table reproduced exactly. It was still wrong, because an
import list is not the set of platform dependencies — three classes never appear in one:

- **a platform-only artefact behind a portable name** — `io.ktor.client.engine.okhttp.OkHttp` is an
  import, but not one the pattern matched; 546 lines were counted as zero-abstraction.
- **a fully-qualified INLINE use** — `android.util.Log.w(...)`, `java.net.URLDecoder.decode(...)`,
  `java.text.Normalizer.normalize(...)`. No import line exists to find.
- **an API that needs no import at all**, because it hangs off a JVM type already in scope —
  `Math.toRadians`, `Map.getOrDefault`, `String.format`, `System.nanoTime`, `t::class.java`,
  `@Volatile`, `RegexOption.DOT_MATCHES_ALL`, `String.toByteArray(charset)`.

Every one compiles on Android. Every one fails only when a second target is added. The compiler
enumerated all of them in five seconds.

⇒ **when the question is "does this belong to the platform", the type checker is the instrument and
a text search is a guess.** The general form of [S110's package-presence check](#s110--a-package-presence-check-is-not-a-capability-check):
a property that is only decided at build or run time cannot be read off the source.

## S111 — A QUANTIFIED REGEX GROUP RECURSES ON KOTLIN/NATIVE

The iOS ladder batch crashed with `EXC_BAD_ACCESS — thread stack size exceeded due to excessive
recursion`, inside `kotlin.text.regex`. The pattern was S107's dotted-abbreviation fix,
`(?:\b[A-Za-z]\.|\b(?:St|Mt|…)\.|[^.!?])*[.!?]+|\S+$`. Native's engine backtracks recursively through
a quantified **group** — about a stack frame per character — so a 900-char rung slice runs out of
stack. The JVM runs the identical pattern without complaint.

**526 tests passed on both platforms while this was live.** The behaviour is correct everywhere; only
the INPUT LENGTH differs, and fixtures are short. It took a real batch on a real article.

The neighbouring `SENTENCE_RE` never crashed, and the contrast is the rule: `[^.!?]*` is a quantified
**character class**, which Native compiles to a loop. It is the quantified **group** that recurses.

Third instance of the regex-portability hazard on this repo — after the Android ICU class-init crash
([[project-android-icu-regex]]) and `DOT_MATCHES_ALL` — and the first that is neither syntax nor
semantics but **stack depth**.

⇒ **a regex is portable in three independent ways and a shared one has to clear all three**: the
syntax must parse, the semantics must agree, and the engine must survive the input at production
length. Only the third needs a production-sized input to test, which is why no unit test has it.

**And the replacement nearly changed the feed.** The old pattern BACKTRACKS: when the greedy `*`
reaches the end with no terminator it gives back its last group iteration until `[.!?]+` can match, so
an abbreviation's dot at the END of a run stops being an abbreviation and becomes the terminator —
`"…e.g. vs."` is one whole span, not a trailing token. A forward-only scanner gets that wrong, the
existing suite did not notice, and the differential test against the old pattern caught it on its
second case. **A crash fix that quietly changes what gets fed moves every downstream number without
failing anything**, so the check is a differential against the thing being replaced.

## S111 — A FRONT-END THAT ASSEMBLES ITS OWN INPUTS IS A SECOND ARM NOBODY DECLARED

`OpenerSlice` (the iOS front-end) fed every deduped near-pin. `GameSession` applies S98's hold-back,
which reserves the **head** of the sitelink ranking — the most recognisable pins — for the clues.

Measured, opener pins fed, iOS vs Android: Whitstable 8 vs 5, Bristol 6 vs 3, Sydney 5 vs 3.

Pins occupy the primacy slots, the strongest naming lever the opener message has (a fed pin named in
5–6 of 8 openers against 19% for an ordinary listing, S88/S90). So the iOS arm's openers would have
named more and leaked more — **and that is exactly what a reader expects from a chattier model.** The
[S105 class](#s105--a-defect-that-pushes-toward-the-expected-answer): a defect pushing toward the
answer you were already inclined to believe.

⇒ **when two arms exist to be compared, the wiring is part of the experiment.** One factory, and the
generator is the only thing an arm may vary — enforced by construction, not by two call sites staying
in step.

## S111 — A RETRY RAIL ASSUMES THE SEED VARIES THE SAMPLE

The opener leak gate fired on 3 of 8 Apple games and rescued **none**. Bonsai's fired once and
rescued it. The reason is not that the model is stubborn:

| arm | anchors retried | retries producing DIFFERENT text |
|---|---|---|
| Bonsai | 2 | **2 of 2** |
| Apple | 3 | **0 of 3** — 7 attempts, 3 distinct outputs |

`GenerationOptions` has no seed and `sampling: .greedy` is deterministic, so attempt *N+1* is the
same generation as attempt *N*. **Every retry mechanism in the engine is inert on that arm** — the
leak retry, the viability retry, and best-of-N alike. The interface accepts a `seed` parameter and
the implementation can only ignore it, so the rail looks armed and does nothing.

⇒ **a rail built on re-rolling needs a source of variation the backend actually offers**; check for
it when a generator is swapped, because the rail keeps its shape and loses its effect silently.

The same measurement answers the pre-registered **greedy reproduction** row in the affirmative — one
run settling two questions and explaining a third.

## S111 — RAILS ARE TUNED TO A MODEL AND DO NOT TRAVEL WITH THE PROMPT

Opener leaks shipped: Bonsai **0/10**, Apple **3/8**, on the same prompts, the same feed and the same
rails. S98's **pre-rail** Bonsai baseline was 4/10 — so the newer, larger, safety-tuned model sits
where Bonsai sat *before* any of the leak work existed.

All three leaks are the answer's own unit stated outright: *"a valley in South Korea"*, *"Australia"*,
*"Massachusetts"*.

⇒ **a leak rate is a property of the (prompt × model) pair, never of the prompt.** The measured form
of [[feedback-subtract-dont-port-for-new-model]]: rails carried to a new model are unproven there, and
the honest default is that the tuning does not transfer.

Recitation moved the same way and in the more surprising direction — **fewer** clues recite (9/31 vs
12/34) but the ones that do recite **three times as much** (longest 40w against 13w). The stronger
model recites harder, which is the first evidence for the arm plan's pre-registered hypothesis that a
safety-tuned model may be **worse** at this task.

## S111 — A SESSION-BASED API BREAKS A STATELESS CONTRACT WHILE CONFORMING TO IT

`AppleNarrator` conformed to `PlaceNarrator` correctly and cached its `LanguageModelSession`. A
session accumulates a TRANSCRIPT, so three defects followed at once and only the last was visible:

1. **contamination** — run 2's opener was generated with run 1's place still in context. It still
   read fine, still named fed items, still terminated. No counter here would have caught it.
2. **the window** — the transcript passed 4,096 tokens and run 3 failed outright.
3. **the wrong system prompt** — `instructions` are fixed at construction, so a later `clue()` would
   have run under the OPENER's system prompt.

The crash was the lucky part; without it the contaminated openers would have been read as results.

`PlaceNarrator` passes `system` and `user` on **every** call precisely because each generation is
self-contained, and `BonsaiNarrator` is stateless. The contract was in the signature and nothing
enforced it.

⇒ **when a seam is implemented against a stateful API, statelessness has to be re-established in the
implementation** — and the failure is silent contamination, not an error.

---

# S112 — the loop, the cap that hid it, and the two inputs that were never matched

## A FAILURE THAT WRITES NO RECORD IS A MEASUREMENT YOU DO NOT HAVE

Both batch loops discard a failed game's record (*"don't pollute the baseline with a half-run"*),
which is right for the corpus and wrong for the read. S111's headline row was **8 of 10 games ran**,
and the two that did not left **nothing on disk** — so the cause was inferred from console scrollback
and the inference was wrong.

The instruments that settle it are trivial and now exist: the prompt's **size logged before the call**,
and one `BatchFailure` line per lost game (anchor, error, prompt chars). The partial record still goes
nowhere.

## A CONTEXT-WINDOW ERROR DOES NOT SAY WHICH SIDE FILLED IT

`exceededContextWindowSize` fires whether the **prompt** was too long or the **generation** ran to the
wall, and the fix is opposite in each case — cut the feed, or cap the output.

**The elapsed time separates them.** Measured on this arm:

| | |
|---|---|
| prompt-too-long pre-check | **0.9–6.6 s** (immediate) |
| normal generation | 5.8–8.5 s |
| **runaway hitting the wall** | **~38 s** |

Bilbao reported *"Content contains 4089 tokens… maximum 4096"* and Shaw 4090 — **two independent
anchors landing six tokens under the cap.** That is not two big prompts; it is a context filling up.
Their prompts were 7,150 and 6,485 chars, both **smaller** than the 8,416-char prompt that played.

## A CONSTANT IS A RAIL TOO (user)

The compensation-rail rule had always been read as being about **prompt wording**. `BonsaiNarrator`
caps the opener at **400 tokens** — a number from the harness that tuned a model whose failure mode is
*florid-and-won't-stop*. Matching it looked like plain harness alignment. On 20 place-matched anchors
it **cut 3 of 20 openers off mid-sentence.**

**Ask what the number's JOB is.** A *surface definition* travels — a warmer/colder line is one sentence
on any model. A *compensation constant* does not: replace it with the same job computed for the new
arm. Here the cap's real job is *stop a runaway before it eats the window*, not *set a length*, so
`headroomCap = window − prompt/3.0 − 128` gives **1,163–2,815 tokens, 2.9–7×** Bonsai's, and truncates
nothing. The divisor is deliberately below the measured 4.18–4.23 chars/token: an **under**-count sets
too generous a cap and the runaway returns.

## A PLACE-MATCHED REPLAY IS NOT INPUT-MATCHED

The control — an arm changing only the retries, which vary only the seed a greedy backend ignores —
must come back byte-identical. It came back **3/20**.

Not the model: Munich's prompt differed by one degree of temperature and its text was **byte-identical**.
Two channels were moving:

1. **The weather.** `renderLiveBlock` is fetched per run: **17 of 20 prompts differed**, enough to
   change generated text and to flip the leak row **±2/20 under identical rails**. Frozen → **18/20**.
2. **The near-pins.** `NearPinFetcher` fed Munich the `Bavaria` statue in one arm and the `Eisbach`
   canal in the other; New Orleans lost `Industrial Canal`. **Worse than the weather**, because a pin
   sits in the primacy slot — named ~60% at position 1–3 against 11% at 7+.

**The mistake worth carrying: I froze the field I had SEEN moving and re-ran, which is exactly how the
second channel stayed hidden.** The honest unit is the **fetch**, not the field. Frozen whole →
**20/20**.

**It reaches back 31 sessions.** S86 found the same class one stage earlier — *"every place-matched A/B
this arc has run was place-matched but not menu-matched"* — and fixed the menu by seeding it from the
article title. Live weather arrived at S81 and never got the same treatment, so the `FeedArm` A/B,
S90's pin gate and S86's own v9/v11 all ran with an input still drifting. Their gaps were wider than a
degree of temperature, so nothing is overturned — **none of them were as tight as they read.**

**Corollary: THE TIGHTER THE METHOD, THE SMALLER THE DRIFT IT CANNOT TOLERATE.** A ±10pp input wobble
is invisible under a 20pp noise floor and fatal to a paired design.

## A RATE AND A SET ARE DIFFERENT FINDINGS

Stripping every rail moved the leak count **5/20 → 6/20**, which reads as *unchanged*. The per-anchor
view says something much stronger:

```
both arms:      Budapest/Belváros
baseline only:  La Tuque · Seattle/Capitol Hill · Tromsø · Tykocin
minimal only:   Boston/South Boston · Munich · Nantucket · New Orleans/Bywater · Torquay
→ 9 of 10 leaking anchors changed side
```

**The rails move WHICH games leak, not how many.** *Unchanged* would mean the rails do nothing;
*uncontrolled* means the prompt is not the variable at all. With S111's 3/8 and S98's pre-rail Bonsai
4/10, four measurements agree the opener leak is a property of **(model × feed)**, so the next attempt
belongs on the feed or the game — not on prompt tuning.

## GREEDY DECODING LOOPS — a decoder problem wearing a prompt problem's clothes

With Bonsai's cap lifted, **5 of 20 openers ran 1,527–2,094 words.** They are not long, they are stuck:

> *"I went to the beach. I got a drink. It was really nice. I went to the hotel. I got a room. It was
> really nice. I went to the beach…"* — Legian, 1,954 words, **one sentence repeated 145 times**

The *repeats-a-line-3×+* counter is **5/20 — exactly the same five.** Every runaway is a loop; none is
a model that merely rambles. A word count cannot tell them apart, and the fix differs: **prompt** for
rambling, **sampler** for a loop.

Argmax has no exit from a repetition attractor — it is what top-k/top-p exists to prevent, and
`BonsaiNarrator` samples (`temp 0.5, top_k 20, top_p 0.9`) where this arm does not. It retro-explains
S111's Miryang opener (*"I saw the valley, and I felt the cold… I saw the stream, and I felt the
cold…"*), filed there as a model property.

**And the reason the arm was greedy at all is a factual error:** S111 recorded *"`GenerationOptions`
has no seed"*. `SamplingMode.random(top:seed:)` **takes one** — seedlessness belongs to `.greedy`,
which the arm chose. So the arm can be **sampled and still exactly reproducible**, matched to Bonsai's
sampler, with the retry rails live again.

## MATCH THE ARMS ON GENERATION POLICY, SUBTRACT ONLY THE RAILS

Two axes, and only one of them gets aligned. **Generation policy** — token budgets, sampler, decoding
— must be shared or the comparison measures the harness. **Compensation rails** — prompt text,
retries — are what an arm subtracts. S111 had the arms unmatched on both budgets and decoder while
carefully matching the wiring.

## A PROMPT-MATCHED REPLAY IS NOT SEED-MATCHED (S113)

S112 froze the whole fetch and got a control arm back at 20/20 identical. S113 turned the sampler on
and the same design broke again one layer down.

Run 5 ran two arms whose *only* difference was which of the model's outputs the harness keeps. Every
input row read 12/12 — `feed identical`, `system identical`, `task identical` — and
`identical to baseline` read **0/12**. Two arms fed byte-identical prompts agreed on nothing.

```kotlin
val seedBase = Random.nextInt(0, 900_000)   // the opener
```

**0 of 12 anchors got the same seed in both arms.** The S113 kickoff had stated the opposite —
*"both arms of a pass get the same anchors **and the same seeds**"* — and it was load-bearing.

**Pairing removed PLACE variance, the largest noise term, and left SAMPLING variance untouched.**
Every sampled-against-sampled pass in S113 is therefore two independent draws carrying the full
~20pp noise floor, not one draw with one variable changed. And it shows: three arms, three controls
that drew **zero** runaways, three arms that drew one or two, against an 8% base rate at n=12. None
of those three "the arm made it worse" readings is attributable to its arm.

**Fixed:** `ArmRails.deterministicSeed` — FNV-1a over the anchor label, chosen over `String.hashCode()`
because the built-in hash is not specified to agree across Kotlin/Native and the JVM (S111's class of
defect: a value that changes and still compiles). Off by default so the **Bonsai** baseline keeps the
seeds every prior number was measured under. Run 6 came back **12/12 identical** — the first sampled
control arm in this branch's history to reproduce.

**The generalisation, which is the third turn of the same screw:** freeze the thing nobody thought to
look at, and each time it was the *control row* that said to look. Place → whole fetch → seed.

## A QUALITY PROXY BUILT FOR THE OLD FAILURE SELECTS THE NEW ONE (S113)

`OpenerPickKey` ranks `{ clean }, { endsClean }, { named }, { -words }`. **Repetition is not in it.**

Across 68 recorded openers a **RUNAWAY names a median of 8 fed items against 2 for everything else** —
enumerating the menu is exactly what a runaway does. So `named`, the deciding term once the first two
tie, is *maximised by the failure*. Where a retry gave the picker a genuine choice it kept the **more
repetitive attempt 11 times to 3** (sign test p = 0.057); Cape Town discarded a clean 144-word opener
for a 426-word one repeating a line ×12.

**Why nobody could have seen it before.** Under greedy every retry was byte-identical (S111: 3
anchors, 7 attempts, 0 differing), so the picker was never given a choice — *check a control is
EXERCISED before reading it* (S106). S111 and S112 both recorded the retries as inert and moved on;
they were right, and **turning them on is what revealed the thing they feed is pointed the wrong way.**

**And the second-order version, which is the sharper lesson.** `endsClean` outranks `named`, and a
*greedy* runaway always hit the cap and read `endsClean = false` — so the key had been rejecting
runaways **for a reason that had nothing to do with repetition.** Sampling made runaways terminate
cleanly, which removed the accidental guard. **Fixing the truncation removed the only thing standing
between the picker and the list.** A fix that removes a symptom can remove a filter that was keying
on it.

This is [[feedback-list-vs-story-5050]] as a mechanism rather than an observation: a rising `named`
count is not merely *able* to be a loss, it is the term deciding the pick.

## A CONTROL ROW MUST SEPARATE THE ARM'S OWN VARIABLE FROM A DRIFTING INPUT (S113)

S113's first version of the input-drift check put the whole user message on one row. The rotation arm
read **0/12** on it — and the fetch was byte-perfect on all twelve games. `OpenerAngle` varies the
opener's **task line, which lives in the user message.**

**A control row that cannot tell an arm's own variable from a drifting input cries wolf, and the next
reader learns to ignore it.** Split where the arm actually varies: `feed` (must be n/n on every arm,
always), `system` (a prompt-rail arm), `task` (an angle arm) — plus `angles used`, so *"we ran a
rotation"* is verifiable rather than asserted.

## A RE-ENTRANT CALLBACK MAKES AN `inout` ON A STORED PROPERTY A CRASH, NOT A STYLE CHOICE (S115)

`MLNMapView.addAnnotation` calls `mapView(_:viewFor:)` back **synchronously**, from inside the add.
S115's map coordinator did this:

```swift
replace(&answerAnnotation, with: pin, …)     // exclusive access opens here
  → map.addAnnotation(annotation)
      → mapView(_:viewFor:)                  // reads answerAnnotation to pick the colour
```

Swift's exclusivity check traps on the overlap and the process aborts. It fires only when the
**answer** pin is added — which is the reveal — so **every reveal ever reached on iOS would have
crashed**, and it was reported as *"crashed on my second guess"* because the second guess ended that
game.

**Neither of the two obvious repairs is sufficient alone**, which is why S115 made both: `replace`
returns its result rather than writing through an `inout`, so nothing is held across a call that
re-enters; **and** the discriminator travels on the annotation (`RolePointAnnotation`) so the delegate
reads no coordinator state at all. Keying the colour on the annotation's *title* was rejected — the
title is display copy, and a rail keyed on display copy breaks when the copy is edited (S114).

Generalise by the property that makes it true, not by the API: **any callback a framework may invoke
synchronously from inside a mutating call is a re-entrancy hazard, and no test or type check here can
see it.** It needed a real `MLNMapView`. See also *a defect only running it can find*.

## A DROPPED GUARD IS A PORT DEFECT WITH NOTHING LEFT TO COMPILE (S111 → S115)

S111 gave the rule that a mechanical port's failure mode is **a value that changes and still
compiles**, answered by differencing against the thing replaced. S115 found the degenerate case.

Android's chat thread deliberately does **not** auto-scroll on the initial 0 → N fill, and says why:
*"the opener arrives as several bubbles at once, and auto-scrolling to its last line would hide the
start of the opener — the thing you most want to read first"* (S62). The Swift port had neither the
guard nor the comment, so iOS opened every game halfway down the player's own postcard. Reported as
*"it looks like the text goes under"*.

**A differential cannot see this**, because there is no value on the iOS side to compare: the decision
left no trace. What catches it is reading the source composable for its *reasons* rather than its
*behaviour* — a comment explaining why something is NOT done is exactly the part a port drops.

The re-implementation needed one thing the original did not: the seed goes in `onAppear` as well as
`onChange`, because the view is constructed with the opener already in hand, so `onChange` never fires
for the first fill and a naive guard would have swallowed the first **clue** too.

## AN ENUMERATED LIST OF SURFACES IS ONLY AS GOOD AS WHAT WAS PUT ON IT (S115)

[[feedback-port-every-surface]] says to enumerate every surface and diff each against its source, and
S114 did exactly that, listing `RevealSummary`, `errorCopyFor`, `ResizableSplit`, landscape,
`RevealDialog` and `DevDialog` with a verdict against each. All six were real. **Fit-on-advance was
not on the list**, and it is the one that changed how the game plays: `boardFrame` and `pinRefusals`
were already on shared `GameState`, and the port simply never read them, so iOS had been playing with
the board never narrowing to the unit the player had just earned — the S106 failure (Iowa: three
refusals in sixty seconds, then gave up) reintroduced wholesale.

**Why the enumeration missed it: it is not a view.** It is two fields threaded from state into a
view's parameters. An inventory of *screens* cannot see a mechanic that lives in an argument list, so
the enumeration must be driven by **what the game DOES** — the settled-mechanics list in CLAUDE.md is
already that list — and not by what the source directory contains.

## A SURFACE NO BATCH READS KEEPS ITS DEFECTS (S115)

The reveal headline is `correctGuess || winReached`. `winReached` means *"reached the town rung by
guessing"* — a **position on the ladder**, not a victory. A player who takes the country and then runs
out of guesses at the town is therefore told **"You got it!"** and shown the answer.

S63's justification was *"a country win counts, even when they revealed via **Show me** without nailing
the town"*, and **that reason assumes the player chose to stop.** It does not extend to
`OUT_OF_GUESSES`. This is *a justification's scope is part of the rule* (S109) on a new surface.

**The point worth carrying is why it survived twelve sessions of measurement.** It is an **Android**
defect, live since S63, through every ladder batch since — and `runLadderBatch` never renders a reveal
headline, so no counter has ever had anything to read. `tools/read_ladder.py` reads clues, bands,
images and outcomes; the *thing the player is finally told* is not a row anywhere.

⇒ When a surface exists only at the end of a human game, its correctness is a **playtest** obligation,
and no amount of batch volume substitutes.

## A SWEEP THAT VIOLATES THE POLICY IT IS TESTING MEASURES ITS OWN PROBE (S115)

S115 found that `AsyncImage` cannot carry a header, so the iOS postcard was the one request path in
the app with no `User-Agent` — against every Kotlin fetcher and against Android's Coil pipeline, which
has set one since Commons 403'd the default at S57/S62.

To test whether that was what emptied a bubble, all 42 recorded Commons URLs were swept. **Every one
came back 429** — and the sweep was itself sending no agent, which is the lowest rate-limit class by
the same policy. It had tripped the limit and was reading its own footprint. A paired retest a minute
later returned **200 on every agent, including URLSession's default**.

So the honest report is split: the missing agent is a real defect against a mandatory policy with two
sessions of prior evidence and it is fixed; **whether it caused the observed failure is unproven.**

⇒ Generalises past User-Agents: **a probe that shares the failure mode it is probing for cannot
distinguish the two.** Give the probe the compliant configuration, or pair it, before reading a rate.

**And the durable half is instrumentation, not the fix.** An image channel fails invisibly (S108), and
*"picture didn't load"* is undiagnosable after the fact — it is equally a 429, a 404, a timeout, or an
SVG no decoder here can read, which is live because most Commons flags are SVG. The label now carries
the reason.

## A USER'S SYMPTOM REPORT IS EVIDENCE ABOUT THE SYMPTOM, NOT ABOUT THE CAUSE (S115)

Reported: *"zoom controls seem to overlap with the pin sometimes so they seem unresponsive"*. The
controls overlapped nothing. A `.plain` button hit-tests its **label**, an `Image` hit-tests the shape
it **draws**, and the rounded-rect background had been applied to the `Button` from outside — so a
control that looked like a 36 pt square was a `+` a few points across, and **every tap that missed the
strokes fell through to the map and dropped a guess pin.**

Which is precisely what *"it overlaps with the pin"* looks like from the player's side. The report was
an accurate description of what the screen did and a wrong theory of why, and **both halves were
useful**: the theory pointed at the pin, the description pointed at the tap. Chase the description.

## A NEWNESS RAIL KEYED ON OUTPUT IS BLIND TO A REPEATED FRAME (S115)

The clue-newness rules (S57/S97/S98) dedup by **output** at the opener↔clue boundary and partition
within one generated set. Ko Lipe's three town clues:

> "I saw a group of people diving into the water."
> "I saw a group of people on a speedboat, diving."
> "I saw a group of people sitting on a bench, talking and laughing."

Lexically distinct enough to pass, and one sentence three times to read. **The rail measures token
overlap; what repeats here is the frame.** A new failure mode for that rail rather than a known one —
and it wants a **counter** before it wants a fix, because n=1.

Alongside it, the same three clues scored `named` **0, 0, 0**, having been fed **Ko Adang** (*"the
second biggest island within Tarutao National Marine Park"*) and three named dive operators. That is
carried item 2 — opener thinness — one rung down and at its floor. **Do not answer it with a "name
more things" instruction**; that is the enumeration failure's own recipe.

## A RE-READ THAT RE-DERIVES A DECISION CAN UNDO IT (S116)

`resolveGuess` reads the band twice — provisionally at the player's rung, then again once the
reverse-geocode lands and the described altitude is known (S95). The second read exists to fix the
band's SCALE, and it re-derived from the distance alone:

```kotlin
val result = provisional.copy(
    band = DistanceBand.forDistance(provisional.distanceKm, span, bullseyeKm),
)
```

S116's landmark win is a **BULLSEYE at a distance outside the bullseye** — 30.0 km in the game that
forced it. So the re-read returned HOT, `result.isCorrect` went false, **the game did not end**, and
the record written synchronously off `provisional` already said `matched: true`. The player wins and
keeps playing.

`bullseyeRadiusKm`'s own doc had warned about exactly this — *"a bullseye that moved with the routing
would make a 20 km pin in Luxembourg a win under one reading and a miss under the other, decided by a
race"* — and S96 could only warn, **because until S116 nothing existed that could make the two
readings disagree.** The new field was the first thing that could, and it walked straight in.

⇒ **When a value carries a DECISION as well as a description, a later recompute of the description
silently re-decides.** The rule now lives in one place (`GuessResult.rebandedAt`): the win is decided
by the first read, and the second may only change how a MISS is described. Its second test asserts a
miss is *still* rescaled — otherwise the fix degrades into "return early and stop rebanding".

## A LEAK CAN BE FED VERBATIM, AND THE STRIP AND THE SCAN POLICE DIFFERENT SETS (S116)

The S116 human game (Tromsø) leaked the country, and tracing it inverted the obvious reading. Every
term that leaked was **handed to the model in the input**: `Polaria — "It is the world's most northerly
aquarium"` and `Prestvannet (Norwegian) … in Troms county, Norway` came from **near-pin descriptions
verbatim**, and *"books on Norwegian themes"* from a **menu description verbatim**.

The redaction visibly ran — `"situated in in Troms, Norway"` and `"The city of is located on the 21."`
are its scars — and it stripped **Tromsø** while leaving **Norway, Norwegian, Troms, Northern Sami**.
`redactKnownPlace` takes the anchor's own label; `forbiddenPhrases` adds the country, demonyms and
languages **for the OUTPUT SCAN only**. So the input strip and the output scan police different sets,
and the gap is exactly where the leak lives.

⇒ **The model narrated its input faithfully, which is what we ask of it.** No prompt wording stops a
model repeating a sentence we hand it — *a surface with no facts cannot be fixed by prompt* (S76) has
a converse. **Read the fed message before concluding anything about the model.**

## THE MODEL THAT USES THE FEED MORE, LEAKS MORE (S116)

Over 217 recorded games, the opener names the anchor in **8/33 = 24%** of Apple games against
**14/184 = 8%** of Bonsai's — three times the rate on the same prompts, which reads as Apple being
worse at the rails. It is not. Games that leaked named **more** fed menu items, not fewer (mean 3.12
against 2.20, both models). Combined with the verbatim finding above: **the feed carries the leak, and
the model that quotes the feed more thoroughly ships more of it.**

This is S111's *a leak rate is a property of the (prompt × model) pair* with the mechanism named.

**A hypothesis formed from one game and killed by the corpus, recorded so it is not re-derived:**
Tromsø named four places of which only one was fed, suggesting *recall competes with the feed and wins
where the place is famous.* The corpus does not support it — leaking games use **more** of the feed.
The other three were near-pins, i.e. also fed. **Three separate n=1 reads were killed by the corpus in
this one session** (this, the byte-identical verdict at 0/325 same-band pairs, and "the answer point
and the material are not the same place" at a 1.6 km median). *Do not change on one finding* is
usually about building; it is at least as much about **concluding**.

## KOTLIN/NATIVE REJECTS A COMMA IN A BACKTICKED TEST NAME (S116)

`fun \`the landmark radius is a boundary, inclusive\`()` compiles and runs on the JVM and fails
`compileTestKotlinIosSimulatorArm64` with *"Name contains illegal characters: ','."*. Cost two build
cycles in one session because `:shared:testAndroidHostTest` is the faster loop and passes first.
⇒ **Run the Native target before believing a new test file**, and keep commas out of test names.

## A COUNTER THAT MEASURES DEFECTS CANNOT SEE A BROKEN GAME (S117)

Every counter the harness owns names a **defect**: `leaked`, `ends_clean`, runaway length, sentence
repeat, `named`. None of them asks the four questions a player actually applies — *does it guide me,
is it interesting, is it well written, is it true* (user, S117).

Measured on the winning arm's twelve openers, read end to end: **~3 good, 5 flawed but usable,
4 broken — and all four broken scored clean on every counter.**

- **Eastleigh** opens *"I spent the day in Southampton."* Record: `leaked: []`, `ends_clean`, `named 0`.
- **San Francisco** walks from the Castro to **Lake Merritt, which is in Oakland**, across a bay.
- **Chicago** visits **White City**, demolished in 1934, and admires *"the old rides"*.
- **Sydney/Parramatta** says *"nice"* **13 times** — *"a nice, cool day, and to go to a nice, cool X"*
  ×3 — and its `worst sentence repeat` is **2**, because the sentences differ by one word.

**And the nearest thing to a quality proxy runs backwards.** `named` was inverse to quality for the
third session running (S113, S116, S117): the recitation and list-mode openers score **n7**, the three
good ones **n2, n2, n4**. A proxy built for the old failure selects the new one (S113) — this is that,
one more turn on, and it now has three sessions of evidence rather than one.

⇒ **A harness must not be weaker than the thing it measures** (S101). Until something scores quality,
a prompt arm is scored on the counters that just failed.

## A CHANNEL BUILT FOR ONE SURFACE IS WRONG ON ANOTHER (S117)

The near-pin channel exists for the **clue ladder**, where **fame rises with distance** is a standing
rule (S105) and ranking by distance BAND then fame is the deliberate design. Measured over 697
pin-bearing games / 2,115 fed pins: median pin **7.0 km**, **68% of games carry a pin over 10 km**,
median *farthest* pin per game **12.0 km**.

The opener then folds those same pins into **"Things you saw and did today"** (`Prompts.kt`), and
**the pin lift is primacy** — so the model builds the whole day around them, and nothing in the prompt
tells it which of the two jobs the pin is doing.

**A 12 km pin is right as a clue and wrong as a lunch stop.** Eastleigh's Port of Southampton is
**7.8 km — below the median farthest pin**, so *"I spent the day in Southampton"* is the ORDINARY case,
not a tail. All three decoder arms produced it, because the menu is identical across arms.

⇒ **Do not shrink the radius**: that is the ladder's supply, and cutting it would fix the opener by
breaking the surface the channel was built for. **The defect is the framing, and the framing is where
the fix goes.**

## GEO-LOCATED IS NOT VISITABLE-TODAY (S117)

`NearPin.category` is a curated **8-value** taxonomy — landform, park/protected area, body of water,
religious building, monument, museum, archaeological site, tourist attraction. It has **no liveness
test and no visitability test**, so things land in an allowed bucket and are fed as somewhere Pip
spent an afternoon:

- **Every shipwreck is an `archaeological site`** — `SS City of Rio de Janeiro`, `USS Philadelphia`,
  `HMS Endeavour`, `SS Ayrfield`, `M/V Material Service`. **42 of 2,115 fed pins = 2.0%**, on a naval
  label-prefix match, and therefore **a lower bound**: a wreck without a prefix is not counted.
- **`White City` is a `tourist attraction`** — an amusement park demolished in 1934. The greedy arm
  narrated *"I saw the Ferris wheel"*; the sampled arm, *"the old rides still looked cool."*

**Wikidata is right in both cases** — a wreck genuinely is an archaeological site. **The mapping is
what is wrong**, which is why this cannot be fixed by picking a better source.

## A LEAK RAIL AND A GROUNDING CHECK MUST NORMALISE THE SAME WAY (S117)

Riga leaked **`Riga`** with the anchor's name removed from every menu item the filter could see. It
looked like model recall and it was not: the menu still held **`Rīga City Day`** and **`Rīgas
Lāzertags`**. `anchorOwnNames` matched ASCII `Riga`, dropped the ASCII siblings, left `Rīga` standing —
and the model folded the diacritic itself.

**The repo already owns the fix and does not apply it here.** `foldDiacritics` is an `expect/actual`
pair, and `namedInOpener` (`GameSession.kt`) normalises through it. So the **grounding check** and the
**leak rail** disagree about what counts as the same word — *a rail with two matching rules has two
answers to one policy question* (S81/S101/S102), on a new axis.

Not fixed at S117: the filter was reverted and the kickoff forbade adding leak rails. **Recorded so the
next reader does not re-derive it as recall**, which is what the first reading of it was.

## A FAILED INSTRUMENT'S NUMBER IS NOT PUBLISHED (S117)

Asked *"how often is a fed pin in a different town?"*, S117 built a discriminator from the code's own
behaviour: `NearPin.redactedFor` strips the anchor's name, so a same-place pin leaves residue (`"a
museum in , England"`) while a different-town pin keeps its own name.

**Validating it in both directions killed it** (S102/S103: *a new instrument is an unread
instrument*). It classified as "a different town": `Marin County` (a county), `Franconia` (a region),
`Nada-ku` (a ward **of the anchor city**), `Thailand` (a country), and the bare word `District`.
Excluding every rung of the game's own ladder fixed some — `Hungary`, `British Columbia` — and left the
rest.

It produced **42% of pins / 72% of games**, and those numbers appear in no table. **The distance
figures answered the same question exactly and needed no parsing.** Publishing a failed instrument's
output is worse than having no number, because the next session inherits it as a measurement.

## A COUNTER'S THRESHOLD CAN HIDE ITS OWN LARGEST EFFECT (S118)

`read_quality.py` was built with one headline row, `frame 3x+`. Over S117's three decoder arms it
reads **5/12, 4/12, 4/12** — flat, and it would have been reported as "the frame counter does not
discriminate arms". I said exactly that before looking further.

The worst frame in each batch is **210, 5, 174**. The 210 is the greedy-baseline Parramatta opener;
the 5 is the seeded one. **The counter discriminates enormously; the threshold was throwing it away**,
because *a threshold separating a corpus by each item's worst case does not separate every case*
(S96b) and the converse is also true — a threshold that separates every case can flatten the corpus.

The `WORST` row ranks the arms baseline < nucleus < seeded, which is the human read's order and S117's
own order from its runaway rows. **Print the extreme beside the count.**

## A RUNAWAY CONTAMINATES EVERY NAMING ROW (S113, re-earned S118)

S113 established that *a runaway names a median 8 fed items against 2*. S118 then read an n=30 pass
where the control had 8 runaways and the arm had none, and `menu items named, total` came out
**130 → 91** — a fall, where the n=12 draw had shown a **rise** (31 → 40). The reversal read as a real
disagreement between draws.

Excluding the 8 runaway games: **53 → 64**, a rise, median 2 → 3. The two draws agree exactly. The
whole apparent contradiction was eight enumerating openers inflating the control's numerator.

**Any comparison of a naming row must exclude the runaways first**, and an arm that removes runaways
will otherwise look like it removes naming.

## A FAILURE'S SIZE IS NOT ITS REASON (S112, extended S118)

S112 added `prompt_chars` to `BatchFailure` because S111's two lost games left nothing on disk. That
was right and it is not enough: the size **rules out** a context-window error and then stops.

S118 lost Gyenesdiás on the framing arm, reproducibly, three times. The failure line said
*"No usable itinerary"* and 5,427 chars. The viability gate throws when every attempt is null or blank
— and the attempts **already carry the narrator's own `SampleError`**, which was being discarded at
the exact boundary where it is the only evidence left, because the partial record deliberately goes
nowhere.

With the reason recorded: **`REFUSED — unsupported language or locale`**. Not content, not length.
**Log the reason at the boundary that destroys it, not only the quantity you thought to log last time.**

## A GUARDRAIL THAT FAILS CLOSED COSTS THE WHOLE GAME — AND 29 CHARACTERS CAN TRIP IT (S118)

Gyenesdiás's two prompts differ by **5,398 against 5,427 characters** — exactly
`"Landmarks you passed today:"` plus its blank line. Same pins (Lake Hévíz, Festetics Palace, Keszthely
Synagogue), same menu, same seed, same everything else. The control was accepted; the arm was
**refused for locale** on a Hungarian-content feed.

At n=30 neither arm lost a game, so the rate is low and this is **not** a systematic cost of that arm.
What it is, is a property of the platform model that any prompt work inherits: **the locale guardrail
is sensitive to perturbation anywhere in the prompt, it fails closed, and the failure looks exactly
like a defect in whatever arm happened to trip it.**

## A PERTURBATION AND A MECHANISM LOOK IDENTICAL WITHOUT A PLACEBO (S118)

`seeded-passedpins` took runaways **8/30 → 0/30** at matched seeds, 29 characters of heading apart.

Under sampling every prompt change is a different trajectory, so the first question is whether the arm
merely re-rolled eight unlucky draws. **It did not**: re-rolling predicts the rate survives, and 0/30
at the control's 27% is ≈ 1 in 10,000. It is suppression.

**But suppression by WHAT is untested.** The mechanism that fits is S113's *a runaway is list mode* —
the heading splits one undifferentiated 21-bullet block in two. If that is the mechanism, **a
semantically empty heading of the same length does the same thing**, and the words are decoration.
Nobody has run one. ⇒ **the effect is measured, the explanation is a hypothesis, and a placebo arm is
what separates them.**

## A RATE THAT IS 0/12 TWICE CAN BE 8/30 (S118)

`seeded` produced **zero** runaways at n=12 in S117's draw and **zero** at n=12 in S118's, then
**8/30** on the conclusive draw — on comparable inputs (prompt chars median 6,405 / 6,080 / 6,750;
menu 17/18/18, so the feed is not the moving part).

At a constant 27% rate, two independent zero-of-twelve draws have probability ≈ 0.0007. The
reconciliation is methodology principle #6, **failure modes are anchor-correlated**: the runaway rate
is not a property of the arm alone but of (arm × the places drawn).

⇒ **a small draw does not merely widen the interval on a rate, it can miss the failure entirely** —
and *n=12 steers, n≈30 concludes* is a statement about which failures a draw can even contain.

## TWO HUMAN READS OF ONE BATCH DISAGREE ON ~2 OF 12 (S118)

S117 read its twelve `arm-seeded` openers as **3 good / 5 flawed / 4 broken**. S118 read the same
twelve, blind to nothing, as **3 / 3 / 6**, moving Visegrád and Monument Valley from flawed to broken.

Neither read is wrong; the axes fail independently and "flawed" and "broken" are a judgement about how
much a defect costs. **That disagreement is the label noise on the human read**, which is the ground
truth every counter here is validated against. ⇒ **no instrument validated on those labels may claim
finer resolution than about two games in twelve**, and a `good` count is not comparable across
sessions — S118's arm read 2/11 good at n=12 and 11/30 at n=30, partly grader drift. **The BROKEN
count was stable across both draws and is the half to quote.**

## S119 — the placebo, the playtest, and the arm the app does not play

**A PLACEBO SEPARATES A MECHANISM FROM A PERTURBATION.** S118 measured `PinFraming.PASSED` taking
wrong-place naming 50% → 18% and runaways 8/30 → 0/30, and offered a mechanism: *"passed"* reframes a
near-pin. Under sampling, **any** prompt change is a different trajectory, so any change produces an
effect. Two placebos were run — `PLACEBO_TIGHT` at an exact 27-character length match differing by ten
characters in one span, and `PLACEBO_WIDE` sharing nothing — and **arm against placebo came back exact
McNemar p = 1.000 both ways**. The split is the mechanism; the wording is decoration. Generalises past
Wend: prompt-engineering results on small models are perturbation results until a same-length,
semantically-empty control has run.

**ONE PLACEBO CANNOT CARRY A READ.** No heading is neutral. `PLACEBO_TIGHT` held the noun and leaned
toward `STOPS` (conservative, but licenses only a claim about the relational clause);
`PLACEBO_WIDE` shared nothing (broader claim, but risked re-merging the block it split — which it did,
producing 10 broken games and the verbatim-frame failure its own pre-registration predicted). Which way
a control leans decides which error the read is exposed to, so bracket it.

**A CONTROL THAT DID NOT MISBEHAVE CANNOT SHOW SUPPRESSION.** `seeded` produced **1/30** runaways where
S118's draw produced **8/30**. With one runaway in the baseline there is nothing to suppress, and the
framed arms fixed one and created three. Four draws on one unchanged arm: **0/12, 0/12, 8/30, 1/30**.
Pair on the anchor; never quote the batch rate.

**A RECORD FIELD THAT NAMES HARDWARE IS A CLAIM ABOUT IT.** Apple states *"simulators use the host
Mac's model and ML stack for inference"* (WWDC25). `run_ios_arm.sh` drives `xcrun simctl` throughout
and `UIDevice.currentDevice.name` returns the **simulated** device, so all **552** Apple games recorded
`iPhone 17 Pro` and none ran on a phone — while the cost comparison against Bonsai's device-GPU 120 s
was being written from them. S110's *a UI label that names a model is a claim about the model*, one
field to the left. Fixed: `(Simulator)` on `build`, the host asset named in `backend`, and
`model_version` from `null` to explicit **UNVERIFIED**.

**A FIGURE THAT ENTERS AT A PLANNING DOC GETS LAUNDERED INTO THE DELIVERABLE.** The S119 kickoff
described the model as *"`instruct_300m` class"*. The string appears nowhere else in the repository and
`model_version` was null. It would have shipped in the verdict as a measured property.

**EXONERATE A CHANGE BY DIFFERENTIAL, NOT BY ARGUMENT.** Asked whether the session's edits had degraded
the openers, reading the three-line diff and reasoning that `STOPS` was unaffected was not enough — S111
already says a mechanical port's failure mode is a value that changes and still compiles. The answer
was the same anchor drawn before and after, diffed: differing only in date and weather, every
structural line identical.

**THE ARM YOU MEASURE MAY NOT BE THE ARM THE APP PLAYS.** `-play` passes no `-arm`, so
`armRailsNamed(null)` returns `ArmRails.BASELINE`, which is `sampled = false`. Every number since S117
was measured on `seeded`. Two consequences on the shipping path: greedy's repetition signature, and
**every retry rail inert** — the leak gate fired on `Nepal`, retried at seed 836670 → 836672, and got a
**byte-identical** generation, so the leak shipped (S111 made live).

**AN ARM CAN FIRE WHILE ITS MECHANISM STAYS INERT.** `AnglePolicy.ROTATE` was registered and would have
been recorded as firing, but `OpenerAngle.rotating()` takes an index and **`startNewGame` and
`runLadderBatch` passed none**, defaulting to 0 — `viable[0]`, i.e. `EATEN` for almost any menu. The arm
would have worked on the one path that happened to be measured and been inert for a real player. S106's
*check a control is exercised* one layer down: the arm fires, the rotation does not, and the null reads
as *the idea does not work*.

**AN UNSEEDED ARM CANNOT ANSWER A PROMPT QUESTION.** All five prompt arms existed only as `sampled-*`.
A sampled replay is paired only if the seed is too (S113 run 5), so running them would have measured
sampling variance alongside the prompt with no way to split the two. The tier was **unmeasurable**, not
merely unmeasured — which is why the verdict had to record it as UNKNOWN.

**THE PROMPT TIER IS THE LARGEST GROUNDING LEVER ON THIS MODEL — AND IT FIXES THE PLACE, NOT THE
PROSE.** `seeded-rotate` took `named a pin >5 km` from 12/27 to 5/27, **exact p = 0.0156, 7 fixed and 0
broken**, where the entire framing arc never beat p ≈ 0.18. Pins named fell 26 → 15 while **menu items
named rose 68 → 74** — the day gets spent at the anchor's own venues. But the human read gave **broken
4 → 3**, monotony moved from sentiment to structure rather than going away (29 → 24 shared 5-grams),
and the `EATEN`/`BOUGHT` cells produced a new failure: a 42-word errand, and at Listvyanka outright
mush — *"the market … the museum"*, one nameable thing, where the control named three real places.

## S120 — rails must be earned (user)

**"If we don't need it we don't have it. Always only use rules / limitations if we need them."**

Stated on the opener cap: Apple runs on `headroomCap` (the whole remaining window) where Bonsai runs
on `OPENER_MAX_TOKENS = 400`. That asymmetry is **correct behaviour, not an oversight** — Bonsai's cap
treats Bonsai's florid-and-won't-stop failure, and Apple does not have that failure mode.

The measured half is S120's prose pass, which ran the removals rather than reasoning about them:
**three of four v11 rails, removed, made Apple worse** (the enumerated ban re-earned itself with an
820-word runaway; the scoping rule with recitation and a wrong-town day; the whole scaffold with
verbatim guidebook voice). **The fourth, the short-note framing, removed made it better** — median
94 → 122.5 words with `ends_clean` holding 12/12 — because it is Bonsai furniture on a model that is
already terse. Both halves only became knowable because the removals were run
([[feedback-removal-establishes-cause]]).

**And the corollary is about symptoms.** Apple's 2,118-word tail looks like an argument for a cap. It
is not: the cause is the decoder, and `seeded` takes the longest opener from 1,504 words to 218
(S117). **Prefer fixing the cause to adding a rail that masks it** — a rail added to compensate for a
wrong setting becomes furniture nobody can later justify or remove.

## S120 — an excision does not leave damage, it leaves an INVITATION

S119 measured **0 of 119** seeded openers naming an anchor town that was absent from the feed, and
concluded the model narrates its feed and never supplies a redacted name from recall. **A played game
on Palenque falsifies the universal form of that claim.**

Fed, after `redactKnownPlace` took the answer out:

> *"…located inside Temple XIII in the ruins of the ancient Maya city of **,** now the National Park,
> in the southern Mexican state of Chiapas."*

Written:

> *"It was a burial chamber inside Temple XIII in the ruins of the ancient Maya city of **Palenque**."*

**Both halves matter and they are different.** S89's excise-don't-repair decision still holds — the
model did **not** reproduce the scar, exactly as measured (0 of 119, and 47 of those games were fed
one). What it did instead was **fill the gap**, which S106 already wrote down and which no counter in
this harness looks for: `detectLeak` catches the term, but nothing distinguishes *fed verbatim* from
*supplied by recall*, and the whole S116/S117/S119 line of "every leak was fed verbatim" rests on a
check that only ever asked whether the term was in the message.

**It bites where the surviving material nearly determines the answer** — Temple XIII, the Temple of
the Sun, a Maya city in Chiapas. That is **leak by fame**, an accepted cost under *derive, don't hand*
(user, S105). The finding is not that the rail failed; it is that **a leak's PROVENANCE is a separate
question from its presence, and we have never measured it.**

**Two more things the same specimen shows**, both already-known rules arriving together on the
shipping path: a **5-item menu** exhausted at speed and then cycled — the same anchor and the same
5-item menu as S116's recorded Palenque case, replicated a session later — running to **2,262 words**
with a 19× repeat, stopped only by the headroom cap doing exactly the job S112 gave it (*stop a
runaway, not set a length*); and **both attempts came back byte-identical** at seeds 80816 and 80818,
so the leak gate and the viability gate both fired and neither could do anything, because the arm is
greedy (S111).

---

# S121 — the default, and the row that could not see a good short opener

## A LENGTH ROW CANNOT SEE A GOOD SHORT OPENER

The S121 thin-cell fix was aimed at a defect defined as *openers under 60 words*. The human read
found the row counted **good openers as failures**:

| anchor | words | what it actually was |
|---|---|---|
| **Monterrey** | 45 | three stops — tacos al pastor, the metro to Zona Rosa, Cerro de la Silla. **Good.** |
| Monticello (MS) | 27 | coherent, two real stops. Fine. |
| **Buffalo/West Side** | 30 | genuinely thin. **The only real defect of the seven.** |

The cases that motivated the fix — Igls (*"I ate at X. The food was good. I walked to Y."*) and
Columbia (*"really cool… really pretty… really cool"*) — were broken because they were
**CONTENTLESS**, not because they were **short**. So a fix aimed at word count moved word count:
under-60w went 7/30 → 3/30 while runaways went 0 → 3.

**Nothing in this harness measures content per stop**, so *short* keeps standing in for *empty* and
flagging the wrong openers. Same family as S117's *a counter that measures defects cannot see a broken
game*, arriving from the other side: a counter that measures a SHAPE cannot see a good instance of it.

## A RESTORED CLAUSE IS NOT NECESSARILY THE CLAUSE THAT WAS DOING THE WORK

[[project-directives-do-double-duty]], one level deeper. v11's ¶2 carries two jobs:

- a **cap** — *"a few short lines… briefly told… Short and true, never long and embroidered"*;
- a **floor** — *"just enough that someone reading it could picture where you'd been"*.

`V11_NO_SHORT_NOTE` drops both. `V11_PICTURE_FLOOR` restored the floor and kept the cap out, on the
reasoning that the floor was the half stopping an 18-word errand. **Measured, paired, n=30:**

| | `default` | `floor` |
|---|---|---|
| openers under 60 words | 7/30 | **3/30** ✅ |
| words, max | **240** | **1910** ❌ |
| RUNAWAY | **0** | **3** ❌ |

Buffalo 30w → 123w (fixed). Baku 49w → 51w (**still broken**). **Monterrey 45w GOOD → 1,910-word
runaway. Charleston 184w GOOD → 1,522.**

⇒ ***"enough that someone reading it could picture where you'd been"* does not tell the model to
STOP.** The deleted cap was doing the stopping, and the floor is a one-way instruction to write more.
**Before restoring half of a subtracted directive, ask which half was load-bearing for the failure you
are NOT trying to reintroduce.**

The rail is registered and **OFF** — a restoration the read does not earn goes back
([[feedback-removal-establishes-cause]]), the same standard applied to a removal.

## A SECOND PRE-REGISTERED TELL IS WHAT STOPS A WIN BEING RATIONALISED

The floor arm **passed its primary row**. Had the pre-registration named only that row, S121 would
have shipped a rail that triples the runaway rate. `PREREG.md` named the tail as well —

> *"if the floor arm's tail grows instead, it has bought length at the runaway end, which is the
> opposite trade"*

— and that is the row that decided it. **Pre-register the row the fix could BUY its win with, not
only the row it is meant to move.**

## A DENOMINATOR NOBODY CHECKED CAN SURVIVE NINE SESSIONS

S112 measured **"0 of 3 rescued"** and the arc quoted it through S120. **Three was the whole
denominator**, and nothing else had ever been counted. Over the full Apple corpus:

| | retries fired | INERT | 1st-attempt leaks | rescued |
|---|---|---|---|---|
| **GREEDY** | 52 | **52 (100%)** | 46 | **0** |
| **sampled** | 255 | **0** | 226 | **88 (39%)** |

Under greedy a retry is the same forward pass, so it returns **byte-identical text**: the gate fires,
the retry runs, the cost is paid, nothing can change. The 100%/0% split is **structural, not
statistical** — a property of argmax, not of a sample — which is why that half needed no paired pass.

**No new batch was required. The records held both halves the whole time and nobody had joined them.**

## A DISPLAY TRIM BEFORE THE PICK BLINDS THE GATE KEYED ON IT

`endsClean` is exactly `text.trimEnd().lastOrNull() in TERMINAL_PUNCTUATION_CHARS` — *does it end on a
full stop*, nothing more. So trimming a runaway to a clean boundary **anywhere before the pick** sets
it true on every runaway, and the viability gate, the retry rail and the pick key are all keyed on it.
S113's *a fix that removes a symptom can remove a filter keyed on it*, with the filter named.

⇒ `capForDisplay` runs in the shared projection **after** the pick. The record, the pick key and every
offline counter see the raw generation; only the string handed to the thread is bounded.

**And `ends_clean` is weaker than its numbers suggest**: Chicago/Loop scored `ends_clean = true` at
**1,060 words** — 46 paragraphs ending on a period. It caught 8 of 9 S121 runaways and the one it
missed was the worst (4,986 chars, no place name in it).

**Also: a paragraph cap is not a cut-away fix.** `trimToLastSentence` has repaired mid-sentence cuts
since S62. What nothing bounds is LENGTH — S99's *"a clean cut and a day with no ending"*.

## A STALL WINDOW MUST CLEAR THE SLOWEST LINK, AND A STALL MUST NOT DESTROY THE BATCH

`run_ios_arm.sh` reported `STALLED at 10/30` while the app was **alive and generating** — one opener
returned 12,341 chars in 37.8 s. The gap was a slow anchor **fetch**; the log showed TLS handshakes,
not model calls. The window had been sized against a decode.

Worse, `set -e` then aborted the driver **before the `cp`**, stranding ten good games on the device
where the next arm's `rm` would have taken them. *A failure that writes no record is a measurement you
do not have* (S112) — and this is [[feedback-clear-device-records-after-pull]] from the other side.

**The pass was resumed, not restarted**: the app was still mid-arm and `ab-anchors.json` plus the
frozen `itinerary-context.json` were untouched, so the pairing survived.

## THE NAME-STRIP LEAVES VISIBLE RESIDUE ON A PLAYER-FACING SURFACE

S120 established that an excision leaves an *invitation*. S121 found it also leaves **damage**, twice,
on surfaces the player reads:

- a clue: ***"the Archdiocese of -Yarmouth"*** — `Halifax` removed from *Halifax-Yarmouth*, hyphen kept;
- an opener: ***"a public square in , Denmark"*** — on the greedy baseline arm.

The S102/S107 rule says an excision's leftover sentence is **dropped, not tidied**, because tidying
makes it read as finished. Neither of these is a leftover *sentence* — they are leftover
**punctuation inside a name**, which that rule does not reach.

## ONE CLUE REVEAL IN THREE SERVES NOTHING, AND IT IS ARM-INDEPENDENT

Across the three S121 ladder batches: **22/60, 18/60, 22/65 reveals EMPTY** — flat across arms, so it
is not the decoder. Ambon ran **7 of 8 clues empty with fed items present each time**. It is the
largest clue defect in the session and it is a **supply** problem: the reserve takes only the surplus
above `OPENER_MIN_PINS = 3`, and half of all games reserve nothing.


## A LEAK IS RELATIVE TO THE RUNG THE PLAYER HAS RESOLVED — and leaks have a SEVERITY ORDER

**User, S121 close**, on reading four played games:

> *"Saying in Mongolia after the user has got that they are in Mongolia is not a problem — same with
> states / regions. If they get named in a clue that is the rung below them they aren't an issue."*

Reaching the TOWN rung **means** the country was won, so a town-rung clue naming the country gives
away nothing. ⇒ **do not count a unit at or below the player's current rung.** Ulaanbaatar's town
clues saying *"in Mongolia"* are correctly `anchor_leak = false`, and the clue path recording the
flag without acting on it (S38) remains correct.

**The corollary is an ordering that no code knows:**

> **town name > region > country > demonym / language**

`detectLeak` returns a list of terms and every consumer treats it as a boolean. **`GameSession.kt`
~4054 accepts a leak retry only when `retryLeak.isEmpty()`**, so any partial improvement is discarded:

| sampled games, attempt 0 leaked AND retry leaked | |
|---|---|
| retry leaked **fewer** terms | **43** |
| …**shipped attempt 0 anyway** | **42** |
| retry leaked the same count | 89 |
| retry leaked more | 32 |

| shipped | discarded |
|---|---|
| `['Ulaanbaatar', 'Mongolia']` | `['Mongolian']` |
| `['Chipping Norton', 'English', 'United Kingdom']` | `['United Kingdom']` |
| `['American', 'Americans', 'Chicago']` | `['Americans']` |

**A COUNT IS NOT A SEVERITY.** Kingston (Ontario) shipped `['Canada','Ontario']` and discarded
`['Kingston']` — **fewer terms, but the discarded one names the TOWN.** A fix ranking on list length
ships the worse opener there.

**Why it only surfaced now.** Under greedy a retry is byte-identical, so there was never a better
attempt to throw away — the branch was dead. **The S121 default change made retries live and turned a
dead branch into a live defect.** The aggregate leak rate went DOWN at the same time (7/30 against
19/30), which is why the symptom read as *"leaking more"* while the counter said otherwise: **the rate
improved and the severity of what ships did not.**

---

## S122 — a place-matched replay cannot test an arm that changes the FETCH

The paired opener pass on `maskAnswerTerms` came back **`identical to baseline 30/30`, `feed identical
30/30`** — every row equal to the digit, while the records correctly stamped `mask_answer_terms` false
against true. The flag travelled; the feed did not.

`run_ios_arm.sh pass` captures once and then **replays a frozen `itinerary-context.json`**.
`stripKnownNames` lives inside `fetchItineraryContext`, which a replay never calls: the frozen pins
were stripped at capture and both arms replayed the same stripped text. The other half of the arm
(`forbidden = emptyList()` on the rung slice) only touches CLUES, and an opener pass generates none.

**The freeze that makes the replay a controlled comparison is the same freeze that removes the arm's
variable.** Every arm the bench had run varied the PROMPT or the DECODER — both downstream of the
freeze. This was the first one upstream of it, and the harness reported it as a flawless null.

Caught only because the row was pre-registered as *"byte-identical would mean the arm never fired"*.
⇒ for anything that moves the FEED, use `ladder` or `fresh` and say out loud that it is unpaired.

## S122 — an excision's damage is fed back to the model AS THE REGISTER

The Canberra/Hall game fed *"Aboriginal people have been living in for at least 65,000 years"* and
*"an artificial lake in the centre of , the capital of Australia"*, and the model **copied a hole
verbatim** into a clue the player read: *"a suburb of the Australian capital city of ."*

Corpus-wide: **127 of 1,105 clue fed-slices (11.4%) carry a hole; 62 of 1,048 served clue texts
(5.9%)**. So the strip does three things at once — breaks the sentence, teaches the model that broken
sentences are the register, and reaches the player unchanged. Feeding clean and masking the OUTPUT
took both rows to **0** across two ladder batches.

**A MASK IS NOT A STRIP, and the difference reopens a closed decision.** S116 built handed-name
stripping and S117 reverted it on the ground that excision makes **mush** — `Køge Market` → `Market`,
`Bayreuth Shop` → `Shop`. A mask makes `███ Shop`, which keeps the sentence and the clue. The
struck-out option is available again on terms it never had.

## S122 — a leak retry is just another sample

The severity gate was correct on every live case, including four refusals a length-ranking rule gets
wrong (Kraków, Valletta, Cheongsong County, and Tutuala on the viability bar). It was still rejected.

Two draws, the same arm, opposite results: the human read of the switches went **3 wins / 1 wash**,
then **0 wins / 3 losses / 1 wash**, with BROKEN on the changed set **1 → 4**. Pooled benefit: `town`
leaks **11 → 9** over 59 games.

**Nothing makes the retry better prose than the attempt it replaces.** The gate's whole effect is to
take that sample more often, so it inherits the sampler's variance in everything except the leak.
Draw 1 was not evidence the prose improves; it was one draw. ⇒ ranking a retry on quality as well as
severity is **best-of-N by the back door** — and S89/S94 settled that when a retry was byte-identical
and a ranker had nothing to rank, a premise sampling has since changed.

## S122 — the gate's incumbent is NOT attempt 0

The control row for the leak gate reported a false FAIL: `Paris/2nd arrondissement` switched on a game
whose attempt 0 was clean. **The viability gate moves the pick before the leak gate runs**, so a game
with a clean attempt 0 reaches the leak gate with a leaking incumbent.

Fixed by keying on the **seed offset** — `generate(n)` uses `seedBase + n`, so offset 1 is the
viability retry and offset 2 is the leak retry, and the control set is *the games with no offset-2
attempt*. The same reader also had the **rung rule inverted**, counting a country named at the REGION
rung as needing cover when reaching REGION means the country was won. **Check the code before fixing
the data** (S102), and check the reader before either.

## S122 — a shared fold must not move an index, and the two platforms fold differently

`detectLeak` never folded diacritics (S117). Under the strip that was *a term left in a feed*; under
the mask it is **the answer printed on the player's screen** — `"Centre d'histoire de Montréal"` served
at the TOWN rung with `leaked = []`.

Folding inside the one matching rule means the rewriters (`redactForbidden`, `maskForbidden`) match on
folded text and must hand back **original** characters, so **every index has to survive the fold**.
Android is NFD-then-drop-marks; iOS is Foundation's `diacriticInsensitive` — a whole-string fold could
shift every later index on one platform and not the other. Folding **one character at a time, keeping
the result only when it is itself one character** makes length equal by construction on both.

`UpperRungTest` caught the first draft, where the welded pass returned the folded string and ate the
umlaut in `döner kebab`. **The strip's tests earned their keep while the strip was being replaced.**

## S125 — a counter computed and never serialised is a defect nobody can count

`OpenerPickKey.looping` — one sentence occurring [OPENER_LOOP_REPEATS]+ times — has been computed on
every opener **since S113**. `toScore()` never carried it into `OpenerPickScore`, so it died inside the
process that produced it.

The consequence is fourteen sessions long. A fresh n=29 draw on `default` put **runaways at 7%** and
**openers repeating a sentence three or more times at 10%**, worst case **one sentence 82 times in
1,750 words** — and a per-session sweep of the entire Apple corpus put that rate at **5–20%, flat from
S111 to S125**. It never got worse; **no batch reader could see it**, because the field was never in a
record. S115's rule in a new place: *a surface no batch reads keeps its defects*.

**The tell to generalise:** a value the code computes in order to make a decision is a value some
future read will want. Serialising it costs one line and a default; not serialising it costs the
ability to ever ask.

## S125 — a deterministic transform needs no batch, and the corpus beats the draw

The loop trim is a pure function. The instinct was to measure it with a `fresh` batch, which would
have cost thirty minutes to learn the firing rate of something computable exactly. Instead the **real
Kotlin function** was run offline over **1,769 Apple openers already on disk**: inert 87%, fires 12%,
after-trim median 155 words.

Two parts of that matter beyond this fix. **Run the real function, never a reader's copy of it** — a
Python reimplementation would have been a second chance to get the policy wrong (S114). And **n=1,769
is not n=30**: the corpus read surfaced the sub-60-word population that the pre-registered risk row was
about, which a 30-game draw would very likely have missed entirely.

**Match the instrument to the fix:** batches for anything that moves generation, corpus reads for pure
functions.

## S125 — a display transform must sit ABOVE the gates that judge it

First cut applied the loop trim at the display, below the viability and leak gates. The gates then
judged the raw generation while the player saw the trimmed one, and the corpus read exposed what that
costs: **41 of 214 firings leave under 60 words**. Washington D.C. names five fed items across 1,750
words and passes viability comfortably; trimmed to its clean head it may name none.

Read correctly those openers **never had** more than 60 words of content — the loop starts early and
the trim *exposes* a thin opener rather than causing one. But the fix is the same either way: move the
trim above the gates so they judge **the string the player will actually see**, and the existing
viability gate catches the degenerate cases and buys a retry. **No third gate was needed** — the
machinery already existed, and the change only stopped it being lied to.

The general form: **any transform between the model and the player belongs above every rail that asks
a question about what the player gets.**

## S125 — a control rebuilt beside its subject drifts; derive it

`seeded-rotate-no-short-note` was assembled from `BASELINE` to mirror `ArmRails.DEFAULT` by hand, and
was doing **two jobs at once**: S120's **closed** prose arm (`seeded-rotate` plus one subtracted rail)
and the **live** bench control for the shipping arm. They were identical only for as long as the
default happened to equal that composite.

The S125 merge broke the coincidence **silently** — the default gained three rails and its own control
gained none, so the "control" was no longer controlling anything. Split into two names, and the live
one is now `seeded-default = DEFAULT.copy(deterministicSeed = true)`: **derived, not rebuilt**, so it
tracks by construction. S111's rule, one level up: *when two arms exist to be compared, the wiring is
part of the experiment.*

**And the thing that caught it was a fixture measured before the change.** `ArmLabelStabilityTest` was
written one commit earlier from labels **printed** from the running code, not read off it, and it
failed the instant the merge moved them. A fixture transcribed from source cannot catch the change the
source is about to make.

## S125 — the message that ENDS the game is a statement of fact, not a piece of voice

S124 hoisted `spentAfter` so the verdict would *know* it was the last guess, and told the model so in
the user message. Necessary, and not sufficient — a playtest still ended on:

> *"Well, you were close, but not quite there."* — at **857 km**

after *"I've been trying to keep my distance from you… I'm sure you'll find me eventually"*: Pip as a
hider, which the conceit forbids outright, and an invitation to a guess that can never happen.

**Telling the model is not the same as not asking it.** The two terminal lines the same playtest had no
complaint about — the win and the advance — were the two that were already deterministic. So the last
guess is no longer asked of the model at all; it takes one fixed line, with the emote and the distance
the caller appends carrying the geometry.

**One line, not a per-band set**, deliberately: a per-band variant is a second thing that can disagree
with the distance printed beside it, which is the defect it exists to fix.

Refusing to call is free here, and that is what makes the change small: the deterministic band line was
**already** this surface's failure path for a leak, a wrong-guess affirmation and a guardrail refusal
(S94/S123). The last guess is a fourth case of an existing rule, not a new mechanism.

## S125 — a badge that cannot separate the two arms it watches is not a check

The iOS toolbar rendered `ArmRails.label` — 44 characters — in a slot that fits about five. `default`
and `path-askpip` both displayed as `v11_…`.

That badge exists for exactly one reason: to stop a playtest being read against the wrong arm. It has
now failed at it **twice** — S123 found 10 of 10 records on the wrong arm, and S125's first two
playtest attempts ran on `default` because launching from the icon drops `-arm`. Fixed with
`ArmRails.switches`, which renders the switch tokens alone (or the arm's own name for `DEFAULT` and
`BASELINE`) and is built in shared Kotlin, because trimming the label in a view would be a second copy
of the naming policy on the surface that exists to prevent that class of mistake.

## S125 — a camera box built from raw min/max cannot cross the antimeridian

The iOS reveal framed both pins from `min`/`max` of the two longitudes. For a guess at −170° against an
answer at +170° — a **~2,200 km miss** — that produces `west = −272, east = 272`: a **544° span with
both edges outside the legal range**, framing the long way round and then some. `frameTheReveal` never
checked `isUsable`; that guard exists only in `fit`.

**It is not an exotic case.** The S123 Mangshi/New Orleans pair — the near-antipodal reveal the `path`
arm exists to explain — is itself a crossing: 98.36°E against 90.07°W is 188.43° apart the ordinary
way, so the short way is 171.57° across the Pacific.

`revealBounds` lives in `commonMain` for the same reason `guessPathSegments` does, and its `east` is
allowed past 180 **on purpose** — that is how a crossing bound is expressed, and clamping it in the
view would restore the bug. `GeoBounds` could not be reused: `isUsable` requires `east <= 180`, and
relaxing it would loosen the check for every other caller.

**The control row is the first test**: every non-crossing pair comes back byte-identical, differenced
against a transcription of the old Swift rather than a paraphrase of it. Without that the change is a
new framing policy rather than a repair, and no playtest could tell which it was reading.

## S125 — a record stores field values, not the arm's name

The S125 kickoff's clean-up rule was *"a deleted arm is a number nobody can reproduce"*. A session
record stores the **resolved field values** — `opener_rail`, `sampled`, `angle_policy`, … — and there
is **no `arm_label` key anywhere in the corpus**.

So deleting a name **orphans no number**: every record stays fully readable, because the provenance is
*in* it. What a deletion breaks is a doc instruction — *"run `-arm seeded-passedpins`"* — which is the
**re-run**, not the **read**. Archiving each removed arm's `copy(...)` line is therefore the entire
mitigation, and it cost one file.

The same audit killed the other half of that brief: `ArmRails.label` appends only fields that are
**set**, so the longest live label is **48 characters**. Deleting an `ArmRails` field buys nothing on
the label and **would** move the record schema. Measured before cutting, and the measurement said don't.

## S126 — add the components up, and it names the OPERATION, not the OPERANDS

The kickoff said to expect **777 tests (21 `androidApp` + 756 shared, 747 on Native)** and showed its
working: *"777 = 21 + 756. **Add them up.**"*

The sum is exact. The operand is not. **756 is the NATIVE count being used as the SHARED count** —
shared is 765, and Native runs 756 of them because nine are JVM-host only. CLAUDE.md's own state line
had 786 / 765 / 756 right the whole time, so the two documents disagreed by exactly those nine.

**The check that exists to catch a miscount could not see it, because the check is *does it add up*,
and it did.** The rule had fired twice before (S115, S120) and both times on a wrong *total*; this is
the first time it fired on a correct addition over a mislabelled input. Say which number is which.

## S126 — the empty clue was a second channel, and the reader written to fix it made the mirror mistake

The carried figure was **~35% of served clue rows empty or ≤8 words** — the second-largest number in
the session's priority table. **258 of the 1,601 served rows carry no words at all**, because they are
**image clues**. A word-count scan over every served row was reading a second channel as an empty
first one.

That is **S108's own rule** — *a new channel's rows must leave the old reader before its counters run,
and only if they carry NO WORDS* — failing **in the session the image channel landed**, which is also
why the defect appeared to have a birthday at S108. Excluded, S108–S110 are 0% and the S111
Bonsai→Apple line stands alone: **0 of 717 against 68 of 626**, still confounded.

**Then the fix repeated the fault in mirror image.** `read_thin_clues.py` excluded the image channel
by keying on the **image fields** — but the channel is defined by carrying **no words**, which is what
the rule says, and **171 rows carry an image *and* text** because a picture is attached to the clue
that named a fed item. The denominator came out 15% short.

Every conclusion survived, and one row got *better*: the fed-slice comparison came back at 142 against
150 words — almost exactly the *142 against 151* the kickoff carried, so that figure had been right on
the correct denominator and mine was the one that moved. **Generalise by what makes a rule true, not
by the shape that satisfied it** (S109), fired on the reader written to obey it.

## S126 — a gate that cannot be satisfied serves its own reject

Over the corrected set, a **retried** clue is about three times as likely to be thin — **16.9%
(38/225) against 7.5% (30/401)**, z=3.63, **p=0.0003** — with the median falling 25 → 17 words. And
**0 of 626 served rows carry a leak**, so every clue retry is fired by the **naming** bar and never
the leak bar.

`MIN_CLUE_NAMED = 1`, and **30 of the 56 gated thin rows named nothing**. A short clue names fewer fed
items ⇒ fails the bar ⇒ becomes `fallback` ⇒ **is served anyway** when the retry cannot beat it.

**The thin clue is not a generation failure, a supply failure or a guardrail. The gate identifies these
clues correctly and then serves them.** The obvious fix — prefer the longer candidate when both fail —
is best-of-N by the back door, so the read is pre-registered rather than the change made.

## S126 — a fix that moves a failure across a gate has not removed it

`seam` reads as a win with one bad row: **thin clues 4 → 0**, median clue **21 → 29 words**, no leak
drops — bought with a blank-drop rate that doubles (3/67 → 7/58, p=0.119, underpowered).

But a thin clue and a blank drop are **the same event** — *the model produced nothing usable* —
separated only by which side of `MIN_CLUE_NAMED` it landed on:

```
default   4 thin + 3 blank = 7 of 67
seam      0 thin + 7 blank = 7 of 58
```

**Seven, and seven.** Every per-row rate moved and the set is the same size. Which side is better for a
player is a real question — a silent rung is survivable by design, a thin clue is at least something —
and it is not one any counter owns.

## S126 — a failure whose reason is destroyed at the catch

The real *empty clue* is not a served row, it is a **drop**: *"every attempt came back blank"*, **36
of 898 on Apple against 1 of 964 on Bonsai**, and **entirely at the TOWN rung** (0 at REGION, 0 at
COUNTRY). Two hypotheses died fast — `trimToLastSentence` returns its input unchanged when there is no
terminal punctuation, and sampling was already the default at S118/S119 with **0 blanks in 94**.

Then the wall:

```kotlin
val raw = try { narrator.clue(...).text } catch (t: Throwable) { Log.w(...); null }
val text = raw?.let { … }?.takeIf { it.isNotBlank() } ?: continue
```

**A throw and an empty string become the same `null`**, and the drop row is written *"every attempt
came back blank"* — which is not a measured reason but the `else` branch of *did anything leak*. A
guardrail refusal, a context-window error and an empty completion are one indistinguishable row.

The rate is real, Apple-only and TOWN-only; **the cause is not in the corpus and no amount of
re-reading will put it there.** Log the reason at the boundary that destroys it (S112 → S118 → S126).

## S126 — a doc comment describing a mechanism is not evidence the mechanism exists

Two UI changes were committed with a green build and **791 passing tests**, and both were wrong on
screen. The user found them by looking.

**The mask's `TextRenderer` was correct and never ran.** `.textSelection(.enabled)` sat on the whole
bubble, and a selectable `Text` renders through a path that never reaches a custom renderer — so
SwiftUI drew the raw `███` glyphs, pixel-identical to the thing being replaced. Worse, the first cut
had `.textSelection(isMasked ? .disabled : .enabled)` — the right instinct — which failed to typecheck
because the two are different types, and **the compiler error was "fixed" by making it
unconditional**, which is what broke the feature. Behind it, a second fault: `addFilter` followed by a
bare `fill` sets a filter nothing ever crosses, because a `GraphicsContext` filter applies to a
**layer's** contents.

**The flag's covering blur existed only in the KDoc describing it.** The commit's own words were
*"what covers it is the render-side blur the front-end applies while a picture is un-revealed"* — and
no such blur was written. The whole mechanism was a 64 px thumbnail, which is exactly the mistake that
same commit's comment warns about, **made one size smaller**.

Both faults are one shape: the reasoning was right, was written down as though implemented, and the
implementation was missing or inert.

**Verifying it required making the check deterministic.** Seven `-play` launches produced **no masked
opener at all** — the mask only fires when the model names the answer — and a pixel detector written
to screen the screenshots kept catching **photographs**, because a dark photo and a dark bar differ by
shape, not by darkness. A temporary fixed-content demo screen settled everything in one shot,
including the row nothing else tests: a picture with **no** `revealUrl` must stay sharp, and it does.

**An honest limit, recorded beside the fix:** blur cannot make every flag anonymous. Japan is one red
disc on white; at radius 42 over a 12 px source it is a pink wash with no shape — but it is still a
*pink* wash, because colour is a flag's content. The reveal gate is what makes it the player's choice;
the blur only stops it being free.

## S126 — the thin clue needs no fix, because every candidate mechanism fails its own risk row

S126 diagnosed the thin served clue as **the gate's own reject** — a short clue names fewer fed items,
fails `MIN_CLUE_NAMED`, becomes `fallback`, and is served anyway when the retry cannot beat it — and
pre-registered a fix. **At the close the fix was dropped.** Two reasons, and the second is the
reusable one.

**First, reading the 68 kills most of the row.** *'I saw a mastodon skull.'* · *'Sacsayhuamán sits at
an altitude of 3,701 meters.'* · *'I ate Mopane worms and Seswaa.'* · *'I saw the golden-domed
Ukrainian Catholic church.'* These are **good clues that happen to be short**, and two of them
arguably leak. The genuinely broken rows are **`'I was there.'`, twice — 2 of 1,343 = 0.15%**, which
does not earn a rail ([[feedback-rails-must-be-earned]]). A length row is blind in both directions
(S121/S122) and this is the blind end of it.

**Second, every way of building the fix fails a row that was pre-registered against it:**

| the fix | why it dies |
|---|---|
| prefer the LONGER of two failed candidates | **best-of-N by the back door** — S89/S94 reversed it on cost, and S122 only re-opened the premise; nothing has settled it |
| rank the failures on `named` | **impossible by construction**: `MIN_CLUE_NAMED = 1`, so failing the bar *means* `named == 0` and both candidates are tied at zero |
| a length floor on the gate | **a length row is blind in both directions** — it would reject the good short ones, which are the majority |
| serve nothing when both attempts fail | **exactly `seam`'s trade**, already measured: **7 of 67 against 7 of 58**. A relocation, not a removal |

⇒ **the thin clue was never the defect.** It is the visible tail of a gate working correctly, plus a
handful of guardrail rows.

**What survives is a MERGE.** `'I was there.'` (served) and *"every attempt came back blank"*
(dropped) are the same suspected behaviour landing either side of a threshold — refusal-adjacent
minimal compliance, the class S123 caught shipping as the persona. Both are Apple-only; both
concentrate at TOWN. **If the S127 instrument shows the drops are refusals, the two are one defect at
~4% with one fix. If it shows they are empty completions, they are a decoder problem and the served
rows are unrelated.** Nothing can choose between those today.

**The reusable half:** *pre-register the row the fix could buy its win with* (S121) has a corollary,
and this is its first case — **when EVERY candidate mechanism fails that row, the answer is not a
smaller fix, it is no fix.** Dropping it is the result, and it is written down so the 5.1% figure does
not summon it back.

## S127 — a summary variable cannot describe a mixed pair

The clue loop held `var lastLeaked: List<String>` so a drop row could say which term refused it. It
was assigned **only on a non-blank attempt**, and the drop reason was `if (lastLeaked.isEmpty())
"every attempt came back blank" else "every attempt leaked: …"`.

So the reason was wrong in **both** directions, and only one was known:

| what happened | what was written | why |
|---|---|---|
| every attempt threw | *every attempt came back blank* | the `catch` returned `null`, no leak recorded ⇒ the `else` fired |
| every attempt returned empty | *every attempt came back blank* | same row, different failure |
| attempt 0 leaked, attempt 1 came back blank | ***every attempt leaked: \<attempt 0's terms\>*** | `lastLeaked` still held attempt 0; **the blank vanished** |

The kickoff had the first two. **The third is the one that moves rows between buckets**, so S126's
*36 of 898 came back blank* is a ceiling on two populations at once — some unknown share of the
mixed pairs were counted as *leaked* instead. **The corpus cannot be re-read to fix it**, because the
reason was destroyed at the boundary. That is the whole argument for a list over a summary: a
variable can only describe whichever attempt wrote to it last.

⇒ **record per attempt, in order, and DERIVE the summary from the list.** `note` stays
low-cardinality because `read_ladder.py` groups drops with `Counter(note)`; the detail rides on the
list. A mixed set gets its own bucket naming the kinds rather than being reported as one of them.

## S127 — a framework names its own refusal kind, and it may not be the one you expected

The kickoff carried the guardrail as the live hypothesis for two sessions, on good evidence: S123
caught this model's guardrail shipping as the persona (*"I'm just a bot"*, 4 of 48), so a refusal
arriving as a throw was the obvious candidate. The pre-registered read named it as the thing to look
for.

First batch, `ladder default 12`, Apple:

```
6 of 6 throws   ObjCErrorException: REFUSED — unsupported language or locale
0 of 6 throws   guardrail violation
```

`unsupportedLanguageOrLocale` is Apple's own `LanguageModelSession.GenerationError` case, mapped in
`AppleNarrator.describe`, so the cause is the framework's and not our string. **The hypothesis was
reasonable, well-sourced, and wrong** — and no amount of reasoning about it would have produced the
right answer, because the framework's own enumeration is the only thing that carries it.

**And the sharper half: it is the PROMPT, not the place.** The refusals are Košice (Slovak) and
Tykocin (Polish), and **the openers on those same two anchors succeeded** — 21 opener attempts across
the batch, **zero errors**, Košice at 172 and 215 words. Same model, same session, same anchor: it
refuses the TOWN clue and writes the opener. The TOWN feed is the shortest and most
proper-noun-dense of any rung (`Východoslovenské múzeum`, `Felső-Magyarországi Muzeum`, `Kiermusy –
Dworek nad Łąkami`), and **Hanoi's fed items carry `Hoàn Kiếm` and did not refuse**, so it is not
simply non-ASCII.

⇒ **map every named error case the framework exposes and record the case, not a generic string** —
`AppleNarrator.describe` already did, which is the only reason this was one command away once the
clue side stopped throwing the throwable at a `null`.

## S127 — a failure clustered on two anchors is not a rate

3 of 32 TOWN clue rows threw = **9.4%**, against S126's 4.0% corpus figure. Quoting that number
describes a uniform per-clue failure, and there is not one:

```
Košice   1 of 3 TOWN rows        the other ten anchors:  0
Tykocin  2 of 4 TOWN rows        every one of them
```

It is an **anchor-level** effect — two places refuse most of their clues, ten refuse none. A rate
implies a draw where every clue carries the same risk, and the fix that a rate suggests (retry more,
soften the prompt) is not the fix an anchor cluster suggests (find what those two places share).

⇒ **before quoting a rate, check whether the numerator is spread or clumped.** Same family as *check
the denominator before reading the number* (S106/S119/S121), one level up: the denominator was right
and the *shape* was the lie.

## S127 — three things that looked like findings and were mine

Recorded together because the pattern is one thing: **a verification tool that reports absence needs
its own check before the absence is believed.**

- **`strings` found none of the new instrument in the installed app binary**, which reads exactly
  like *the code did not ship* — the failure this project has been caught by twice (S115, S126).
  **Kotlin/Native stores string literals as UTF-16LE.** Searching both encodings found every new
  literal and confirmed the old wording gone. ⇒ **a literal search in the wrong encoding reports
  absent.**
- **Three backticked test names contained commas.** Green on the JVM host run, **fatal on
  Kotlin/Native** (`Name contains illegal characters: ","`). Same family as the Android ICU regex
  strictness already in memory: the JVM is not the target. ⇒ **run both platforms before believing a
  green suite.**
- **A planted validation fixture disagreed with the reader about a count.** The reader was right:
  the fixture had overwritten the `note` on a *"never reached the player"* row, promoting it out of
  `clues_unused` into `clues_dropped`. ⇒ **when a fixture and the instrument disagree, suspect the
  fixture** — and check it rather than narrating an explanation, which took one command here.

## S127 — a round-trip through a joined string corrupts the case it was built for

The first draft of `ClueAttempt` packed the flagged leak terms into `detail` with `joinToString()`
and split them back out on `", "`.

That separator is also a substring of **`Washington, D.C.`** — which is the anchor whose drop row
made S97 put the leaked terms on the record in the first place ("*the record said 'every attempt
leaked' with no way to tell whether the term was `Washington`, a structural refusal, or something
incidental*"). The round-trip would have split the one term the field exists for into two.

⇒ **store structured data structurally.** A joined string is a display format; the moment something
parses it back, the separator becomes a value constraint nobody declared. `terms: List<String>`, and
the join happens only where a human reads it.

## S128 — a correct default is still a decision nobody made at the call site

`GameSession(armRails: ArmRails = ArmRails.BASELINE)`. That default is **not** an oversight, and
removing it would break something real: `ArmRails()` is byte-exact with what S111 ran, which is what
lets the class doc promise *"the Bonsai baseline is untouched by construction"* and stops a record
being misattributed to an arm it did not run.

`WendApplication` never passed one. iOS reaches the same decision by a different route —
`armRailsNamed(nil)` — and **S121 pointed the null case at `ArmRails.DEFAULT`**. So S121 moved what
an unnamed launch plays and only one of the two front-ends followed. Seven sessions, five dark rails
(the mask, the path line, `clueOnDemand`, `ROTATE`, `V11_NO_SHORT_NOTE`), on the platform nobody had
opened since S124.

Nothing could see it. The build passed, 799 tests passed, a symbol grep found every "missing"
capability present in `commonMain`, and Android had **no arm badge at all** — so a playtest could not
have been read against the wrong arm, because there was nothing to read.

⇒ **fix it at the CALL SITE, and route through the resolver rather than naming the constant.**
`armRails = ArmRails.DEFAULT` in `WendApplication` would work today and re-create the drift the next
time the default moves; `armRailsNamed(null)` leaves one place the decision can move from. And lift
the value somewhere a test can assert it — the check is not *does it compile*, it is **what value
does this platform hand the engine**.

## S128 — a symbol grep is blind in BOTH directions, and the second one is worse

The standing rule (S111) says a symbol audit misses an inline fully-qualified use or an API needing
no import — it fails to find something that is there. S128 found the other direction: the grep
correctly found **nothing**, and *nothing* meant **present but switched off**, not absent.

Three of the S128 kickoff's four rows were right about the symptom and wrong about the cause:

| audit said | the truth |
|---|---|
| the mask does not render, "the Compose thread never asks" | `maskForbidden` runs in `commonMain` inside `toChatItems`, called by Android since S114 — the **arm** had it off |
| the reveal can frame an antimeridian pair the long way round | it never framed a pair **at all** — `REVEAL_ZOOM = 3.0` on the answer, box fit deferred at S62 |
| S115's playtest four were never ported | two were already there (the draggable split, the zoom buttons) |

Both directions put a real defect on screen. Only one of them is fixed by writing code. **Had the
session opened by writing the two renders, it would have shipped duplicate implementations and left
the actual cause in place.**

⇒ **run it before you write it.** An audit that finds a capability unused has not distinguished
*missing* from *disabled*, and the fix is different for each.

## S128 — a constant tuned against one front-end's render is wrong on the other

`UNIT_IMAGE_BLUR_WIDTH` went 64 → 12 at S126 so the covered flag's source would *"carry barely more
than its colour fields"*, and its KDoc is explicit that the width is only half the mechanism:
*"the front-end's blur then takes the shape away; **neither alone was enough**, and the width is the
half that can be decided here."*

iOS has the other half (`.blur(radius: 42)`). **Android has no render-side blur** — `Modifier.blur`
is API 31+ and was deliberately avoided. So Android ran with the width and nothing else, and **colour
survives any downscale**, which is S126's own stated reason the raster could never be the covering
mechanism. The South African flag rendered completely legible — chevron, hoist triangle, four colours
— underneath a caption offering to reveal it. A flag resolves the country outright; the whole design
argument for the covered state is that it should be the player's **choice** rather than an
announcement.

Same family as *a constant is a rail too* (user, S112): ask what a borrowed number's JOB is. Here the
number was not borrowed from another model, it was **tuned against a renderer one platform does not
have** — and the KDoc's own reasoning was the evidence, sitting in the file the whole time.

⇒ **when a cover is two mechanisms, check both are present on every surface that ships it.** And
⇒ **fill the version hole rather than leaving it silent**: `minSdk` is 26, blur needs 31, so the
scrim branches (0.38 as frosting where the blur runs, 0.88 as the entire cover where it does not)
rather than taking one compromise value that is too weak on one side and too opaque on the other.

## S128 — a compile-time `false` over a merged rail is not a switchable affordance

`private const val CLUES_AVAILABLE = false` sat above the Ask Pip button since S81, with a comment
that left the question open: *"whether the player should be able to ask **as well** is a playtest
question for S96, so the affordance is left switchable rather than deleted."*

S124 asked it. `ArmRails.clueOnDemand` is the answer, and it **merged into the default at S125** after
its playtest. The constant then stopped being a parked question and became a rail that cannot fire on
one platform — the merged decision reached the engine and could not reach the screen.

⇒ **when a rail merges, grep for the parked switch it supersedes.** A comment describing an open
question is evidence about the day it was written, not about today.

## S128 — a completion condition must key on what is WRITTEN, not what has STARTED

The S128 Android batch is **9 of 10**. The monitor waited for *ten games started* plus *a record count
that had stopped moving*. Game ten had started — satisfying the first half — and had written nothing
yet, which is exactly why the count was still. The monitor fired, the records were pulled and the
device cleared, and the app was force-stopped for an install while game ten was still playing.

`tools/run_ios_arm.sh` carries a comment describing this identical failure from the session where it
*"silently truncated an arm to 3 of 20 games"*, and states the correct rule: **a batch is done when
every anchor has produced either a record or a failure — that number is known, so use it.**

⇒ an idle window is a **failure** signal, never a completion one. And a started-work counter is not
progress toward a finished-work total.

## S128 — a defensive branch can describe a case the policy cannot produce

`ChatThreadView.swift` gives two reasons for matching the mask on the **glyph** rather than on
`MASK_BLOCK`. The second holds: a change to the block's length cannot silently stop the match finding
anything. The first says *"an adjacent pair of covered phrases still reads as one run"* — and
`maskForbidden` **cannot make an adjacent pair**, because `leakRegex` is word-boundary anchored:
`"RomeTurin"` masked with `Rome` and `Turin` comes back untouched, **0 blocks, not 2**.

The branch is still worth having — a run-finder that could not merge is fragile for no gain — but the
test that pins it now says so on a hand-built string, rather than on a fixture implying the policy
produces them.

⇒ **check whether the case a defensive branch names can actually occur**, and if it cannot, assert
the property where it is honest. A test whose fixture asserts an unreachable state is agreeing with
itself.

## S132 — the simulator's model is the HOST's, so a host OS update is a model change

The Apple arm had run on the iOS 26.5 simulator since S111. After the host Mac moved to macOS 27.2 /
Xcode 27.1, the same device failed **15 of 15** openers — `GenerationError -1`, which only the system
log names: `HostInferenceProvider … promptTemplateNotFound`. Nothing in the code, the prompts or the
build had changed; the iOS 27.1 runtime played the same frozen inputs 15/15. The record could never
have caught it, because the app cannot read the model's version on a simulator.

⇒ **a failure uniform across every anchor is the environment before it is the prompt** — check the
host OS against the simulator runtime first; and **an Apple number taken either side of a host update
is two models**, whatever the arm name says.

**S150 — the quiet version of the same rule.** macOS **27.2.1** installed at 09:24 on 2026-11-13, before S148's first
run. Nothing failed, so nothing said so: S148, S149 and S150 all ran on it, and S149's record says *"macOS 27.2"*. It
surfaced only because `fm-writer --info` prints the build. A point update that keeps working is invisible to the uniform-
failure check above, so **read `fm-writer --info` (or `sw_vers`) at every session start that generates**, and write the
build into the record.

## S132 — a row no consumer served carried only the fields its readers needed

`endGame` wrote the queue's leftovers — clues generated and never reached — with `text` and no
`masked_text`, from S123 (when the mask arrived) until S132. Every reader so far counted those rows as
*supply*, and supply needs only the raw text. The web game is the first consumer to SERVE them, and a
served clue needs the display copy. The same session found the win area (`named_landmarks`) on no row
at all: the game computed it live and nothing ever needed it written down.

⇒ **when a new consumer starts serving rows the old ones only counted, audit every field the new use
needs on every row it will serve** — S115's *a surface no batch reads keeps its defects*, one level
down, at the row.


## S133 — a stage keyed on an upstream OUTPUT cannot be replayed across arms

The strong arm replayed Apple's prompts byte for byte, and the plan called that *matched on the input by
construction*. For the opener it was. The town clues were not, because their input is not a constant: the
dealer (`dealTownCluePools`) cuts each slice from a pool that EXCLUDES what the opener named
(`alreadyNamed = opener.text`). Replaying Apple's clue prompts handed the strong arm slices cut around
APPLE's opener, so **11 of its clues, in 9 of 15 games, described what its own opener had already said**
— Apple's overlap, by construction, was 0. The defect pushed AGAINST the strong arm, toward the answer
the project would most like (S105's audit-column rule, from the other side).

The fix had a second lesson in it. Re-running the real dealer (validated 45 of 45 byte-exact on Apple)
against the strong openers moved **31 of 45 slices across 13 games** — not the 9 with a repeat. One item
returning to the pool shifts every slice dealt after it, so "re-deal only the broken games" would have
produced a hybrid that matched neither arm.

⇒ **before replaying a recorded prompt into another arm, ask which of its inputs were computed from an
EARLIER OUTPUT of the arm being replayed** — those are not inputs, they are that arm's state. Re-run the
stage, don't copy its product, and **re-run it for every row, because a dealt sequence does not localise
a change.** Related: *a newness rule keyed on OUTPUT* (S57/S97), *matched on one axis is not matched*
(S112).

## S133 — a fix on the device can change a bit you did not look at

A records directory made with `adb shell mkdir` was `shell`-owned `2770` and the app could not enter it;
`readBlob` folded *unreadable* into *absent* and the screen said only *"Something went wrong."* The
`chmod 777` that fixed it also **cleared setgid** — and files under `Android/data/<pkg>` reach adb's shell
only by inheriting `ext_data_rw` through that bit. Every record then took the app's private group, and a
3½-hour batch was denied 15 of 15 on pull, with no root on a Play Store image.

⇒ **list the whole mode before and after a permission change, not the bit you meant to change**; and an
app's records should not depend on who made their directory — `SessionRecorder` now makes its own files
readable. Same shape as *a failure that writes no record* (S112): the read failure had no log line until
this session added one.

## S137 — dead-code elimination is not a leak check

F3 grepped the built wasm bundle for 353 prompt probes on the assumption written into the plan: *DCE
should drop unreferenced code; check, do not assume.* The check was worth it. The page's entry point
referenced only scoring, and DCE dropped every function and every nested string — but **Kotlin/Wasm kept
all 44 top-level `const val String`s in commonMain, referenced or not, and 0 of 10 nested in objects**.
What shipped was the method's furniture (strategy labels, clue headings, canned QA lines), not the live
system prompt — still the thing the public repo must not hold. js(IR) dropped all 44, but fails 135/779
tests on Java regex syntax, so neither compiler is the fix. The fix that does not need every future
`const` to remember a rule is a module that never contains the method.

⇒ **a bundle's contents are a measurement, not a property of the compiler**; keep the method out of the
page by STRUCTURE (a module boundary), and grep every export anyway. The instrument was validated both
ways (S102): band names and exports were found, so a 0 on js(IR) means absent, not unsearchable.
Related: *a doc comment describing a mechanism is not evidence the mechanism exists* (S126).

## S143 — a fallback that becomes the only path inherits the primary's job

The app voices each miss with the model, after `buildVerdictUserMessage` tells it the LADDER first (S123: a
wrong country is wrong at any distance). `fallbackVerdictLine` (the bands' stock strings) covers the rare
attempt the model fails, so its warm lines (*"So warm! You're almost right on me."*) almost never reached a
wrong-country pin. The web page has no model, so it ported the fallback, and the fallback became EVERY verdict.
The S123 guard lived in the primary's prompt, not in the fallback, so it did not come across. A pin near Calais
in a London game would have been told it was almost right. Every test and every screenshot passed: the strings
were exactly the bench's, and the F7 playthrough never pinned a near-miss across a border. The fresh review
caught it by asking what `voiceMiss` normally does before it falls back.

⇒ **when a degrade path is promoted to the only path, list what the primary guaranteed and re-earn each
guarantee there.** A fallback's copy was judged at its frequency. The page now leads every miss with a
categorical ladder line, as site plan §2.3 had already said. Related: *a justification's scope is part of the
rule* (S109); *the arm you measure may not be the arm the app plays* (S119).

## S148 — a per-item quota is a template, and a count is a bound

The shipping opener said *"Three stops, two or three sentences each"*, twice. The complaint was structural, with one
paragraph per place and, at worst, the place's name as a heading line. Three paired passes (n=12 each, seeded, fresh
anchors) separated the clause's two jobs. **Dropping the whole clause** inventoried the feed: `named` median 2 → 10,
up to 18, *"Sondheim Theatre's lights blinked, Apollo Theatre's curtain rose…"*. **Dropping only the quota** and keeping
*"three stops"* (arc-three) took heading lines from 20 over 9 control anchors to **0 of 24 openers**, and name-led
paragraphs from 33/62 to 2/47, with `named` held at 2–2.5. That replicated on two independent draws. *"A few stops"* in
place of three inventoried again (median 8).

⇒ **a per-item quota is a slot template: the model fills one block per slot. The count is what bounds the list.**
Subtract the quota, keep the count. Corollary from the same session: the arc phrase *"from setting out to coming home"*
closed 12/12 on home, and removing it (1/11) moved the close to *"The day ended with…"* (7/11). Once a piece has a
shape the model frames its end, and a scripted endpoint only picks which frame
([[project-rotate-gated-cells]], S77's "head home"). And **guard `named` in both directions**: §5 guarded only a fall,
and the failure was an inventory.

## S149 — a stated end state becomes the last line once the piece is one arc

*"The day is done: write it in the past."* entered at S77 (Bonsai) to restore the arc and the tense after *"head
home"* was cut. It sat in the shipping task through every Apple session and the shipping opener never echoed it:
end frame **9/30** at S149, because three stacked vignettes each close on their own detail. S148's joined arm made
the opener ONE arc and the same sentence became its last line — **26/30** close on *"The day ended there / folded
shut / was done"* (n=30, paired, seeded). Removing only the state and keeping the tense (*"Write it in the past."*,
joined-past, fresh n=12 paired) took it **7/12 → 3/12**, with structure, `named`, leaks, tense and `next_day` all
held and **no new constant ending** in the read. A steer, n≈30 concludes (S150).

⇒ **a directive that NAMES a state is narrated back as that state wherever the output has exactly one place to put
it.** S148's corollary (*a scripted endpoint only picks which frame*) was half right: the frame that survived the
endpoint's removal was the prompt's own words, not the arc. Before blaming the shape, grep the prompt for the
state the tic describes. **Removal established it** ([[feedback-removal-establishes-cause]]); the counter that
measured it was a regex written after the read that found the tic, so its numbers are a shortlist until S150
counts them pre-registered.

## S151 — repeat seeds on one frozen input separate the place from the draw

The G3 read called 3 of 15 openers lists. Nothing in the record's inputs separated them: pin placement, framing,
feed and menu size were identical across all 15. A replay through `fm-writer` with the record's own system, user
and seed reproduced **18/18 recorded attempts byte-exact**, so 10 NEW seeds on the same frozen input measure the
decoder's variation and nothing else. Over 5 inputs × 10 seeds: the output is **near-identical per place** (same
first stop, the same opening sentence 8/10 verbatim). **Day 1's `Name —` stack is the place** (7/10 seeds stack;
the 3 that open *"I sat at…"* flow), and **days 3 and 14 were the draw** (0/10 stack each, longer and joined).

⇒ **a defect seen once is either the place or the draw, and a paired arm comparison cannot tell which.** Before
building a fix for a per-game failure, replay that game's input on ~10 seeds. A place-driven defect will not move
with a retry or most prompt changes; a draw-driven one moves with both. Validate the replay byte-exact on the
recorded seeds first (*a new instrument is an unread instrument*).

The arm built on the draw-driven half (*"Keep it tight"* removed) moved the mechanism and lost the blind read
(story 10 → 8): the clause was also holding back filler, *"I was there."* closes and recited °C
([[project-directives-do-double-duty]]).

## S152 — a one-clause change re-rolls the draw; a clause naming its failure can be the thing holding it off

**The spread.** Six arms each removed ONE clause from joined-past and ran paired at n=12, same seeds. *did not eat* read
**3/12** on the control and on `-noshorttrue`, and **0/12** on `-noroute`, `-nolist`, `-noenough` and `-nolean`. All four keep
the eat clause. So `-noeat`'s 0/12, the row it was built to move, could not be credited to the removal. Bearings ran 2–4 on
every arm keeping *"how you got there"*, and `named` 2–3 across all seven. ⇒ **under seeded sampling, any change to the
prompt text re-rolls every sample after the first changed token.** With several arms on one draw, the noise floor of a row
is its range across the arms, and an arm is read against that range, not against the control alone. The n=30 bracket
confirm is what decides. `-trim`'s *did not eat* 3 → 0 at n=30 is consistent with the clause, but still not proof of it.

**The naming rule cut the wrong way.** S119 kept *list* out of placebo headings (*a runaway is list mode*), and the S90 cells
dropped contrasts because *a contrast gets echoed back*. By that rule, *"as one day going by rather than a list of places"*
should arm the failure it names. Removed: `Name —` stacks **1 → 13 over 5 anchors**, blind lists 1 → 5, and one fourth-wall
bleed (*"because the list said to come here"*). **It suppresses the shape.** A naming heuristic is a prior; only removal says
which way a clause cuts ([[feedback-removal-establishes-cause]]).

**And a defect can be one job of a load-bearing clause.** *"how you got there"* invents compass bearings: 0/~700 openers
without the carry sentence, ~21% with it, and 5 → 1 when removed at n=30. But removal also lifted the stock close (*"the day
folded"*) 6 → 11, with 8 anchors gaining it and 2 losing it. Deleting the phrase would trade a mild invention for the S149
close. ⇒ a fix has to keep the movement and lose the invention ([[project-directives-do-double-duty]]).

## S153 — clauses inert one at a time are not inert together; a counter never serialised gets published wrong

**The composition.** Twelve single removals from `-trim` ran at n=12; ten read inert, every guard row inside the between-arm
spread. Composed into `-trim2` at n=30, the arm wrote Canberra as *"Naas River / Bimberi Peak / Corin Forest Mountain
Resort"* (8 words; control 132) and leaned worse on every shape row: list 2 → 4, stacks 5 → 8 over 2 → 4 anchors, `named`
3 → 2, ranked below the control in 19 of 30 places. A repeat-seed probe on Canberra (record replayed byte-exact, then 10 seeds ×
4 crossings of the halves) found 0/10 bare lists in every crossing, so the list was a low-rate draw, and the TASK/USER half
(U14, U15, U16, U1, U9) gave the shortest openers (median 87 vs 113), the system half none. ⇒ **a duplicate reads inert
because its twin carries the job, and three closing sentences each read inert because the others remain; a single-removal
screen cannot see a cost that needs two removals.** The screen finds candidates; a composed arm clears them. Pre-registering
the user's thinness row as a veto is what caught it: the counters alone sat at or inside their lines.

**The counter.** S152 published *"bearings 5 → 1"* for `-noroute` from a regex it never saved. Re-derived at S153 (movement verb
+ lowercase compass word), it reproduces 7 of S152's 10 counts exactly and every miss ran LOW: `-noroute` is **5 → 3**. The
decision stood (it was rejected on the end frame), but the published number did not. ⇒ the S125 rule again, in its
cheapest form: a counter that lives only in a session's scratch is a number nobody can re-count. It now lives in
`tools/story_rows.py`.

## S156 — a fix to one splitter leaves its siblings

S107 found *"In addition to independent restaurants, the U.S."* feeding six invented figures and fixed it where it was found:
the upper-rung sentence pattern, later the `rungSentences` scanner (S111). The repo had **three** places that decide where a
sentence ends on fed text, and the fix reached one. `capStopDescription` (`WikivoyageFetcher.kt`) still splits on
`[^.!?]*[.!?]+|\S+$`: it trims every town clue bullet and every opener menu line, and S154 served *"designated as part of U."*
from it. S150+ it cut feeds for **26 of 149 anchors** (119 of 544 games, clumped by S153's replays); town clues copied the stump
**8** times in the corpus, openers **0 of 188**. `RUNG_SENTENCE_BOUNDARY` (`[.!?]\s+`) still picks where an upper window
starts. The S156 kickoff named that one as the cause of *"part of U."*, and S156's first draft then called it fixed: both wrong,
one in each direction, caught by a fresh review. ⇒ **when a defect is a property of a character (`.` after an abbreviation),
grep every function that splits on that character before calling it fixed**, and name each site's job: a cap, a description
trim and a window start fail differently.

## S157 — a fix to a splitter surfaces the next false terminator, and a one-instance defect is a count nobody took

Routing `capStopDescription` through `rungSentences` (the S156 finding) was checked the S125 way: `StopCapCorpusRead` ran the REAL
function over all 13,580 recorded raw descriptions before and after. The abbreviation fragments went 134 → 0 as intended — and the
diff showed **103 more fragments ending on a decimal point** (*"It covers an areas of 16."*), produced by the same character in the
same function, never counted and as common as the defect being fixed. Reading the code would not have found it; the regex was
correct about what it claimed. Counting the upper rungs the same way (`UpperSplitCorpusRead`, today's articles) found S156's
*"one instance"* weld in **148 of 651 whole-rung feeds (23%)**, and that most of the window-start disagreements were the S107
splitter itself misreading *"35 °C."*. ⇒ when fixing a false terminator, diff the real output over the corpus and read what ELSE
moved; and a defect seen once is a count nobody took, not a rate of one.

## S157 — a seeded arm that seeds one stage is unseeded downstream

`deterministicSeed` (S113) seeds the opener from the anchor so arms pair on the draw. `generateRungClue` kept `Random.nextInt` — so
on every `seeded-*` arm since S113 the clues were independent draws, and a clue A/B could not have answered a prompt question (S113
run 5's own rule). Found while wiring the S157 clue screen, before the batch. The clue seed now keys on anchor | rung | handed items,
so arms holding the same opener get the same seed per clue. ⇒ when an arm property is meant to pair a comparison, check it reaches
every stage the comparison reads, not the one it was written for.

## S158 — a verdict row the arm cannot move is a bar no arm can pass

S157 registered *both voice and fact value* as own words' bar; fact value read 40/4/0 U/W/N on every arm. S158 re-cut it as rung-
relative narrowing (S/M/N, fed-free so the reader does not know the answer, two planted rows graded right in both directions) and
ran it on S157's 176 clues before the batch: S 31/35/32/34, all four tied in 22 of 46 rows. The instrument read; **the axis is
set upstream** — the user message picks the item, so every arm at a TOWN rung tells the same Dyce stones, and a system-prompt clause
changes only the telling. At n=30 the veto form (own words must not lose sharp clues past the placebos) was computable and did not
fire (+7). ⇒ before registering a row as a verdict, ask whether the variable under test can move it at all; if it cannot, it is a
guard on what the win could cost, not a bar.

## S158 — two subagent readers on one prompt are one reader

The S158 pre-registration asked for *two blind readers* for S118's reason (two human reads disagree on ~2 of 12). Two fresh
subagents with the same prompt and packet returned **identical per-arm voice counts**, 99% per-clue voice agreement, 98% on invented,
60 of 103 identical rank strings and 17 near-identical notes. Same model, same rubric, same text: the second read sampled the same
judgement. ⇒ a second reader buys independence only if something about the reader differs — the user, another model, or a reworded
rubric — and agreement should be checked against a threshold before the two are counted as two.

## S158 — an imageable placebo in a persona's prompt is an instruction

S118/S119: no clause is neutral, so bracket with two placebos. S158's second, *"Kick off your boots and hang your coat on the peg."*,
was chosen to match own words' imperative form with no content about the writing. The clue prompt opens *"You are Pip. You really go
out into the world, then come home and jot it down"* — so a clause describing an action reads as something Pip did, and **20 of 118
served clues** said so (*"kicked off my boots near the border, hung my coat on the peg"*), raising invention 24 → 42 and setting the
band own words had to clear. The S157 notebook placebo appeared in 0. ⇒ a placebo in a persona prompt must carry nothing the persona
could do or see, and its words should be grepped in the outputs as a void check before its numbers set a band.

## S159 — a clause appended to V1's clue prompt tends to raise invention; and a varied second reader is measurably independent

**The placebo direction.** Across S157–S159, every placebo read of invention but one moved it UP: S157 notebook 10 → 16; S158
notebook 24 → 29 and boots 24 → 42; S159 notebook 21 → 28 · 19 → 31, primes 19 → 24 (q2), with the exception primes 21 → 19 (q1).
That is 8 of 9. Own words lowered invention on all five of its reads (−6, −12, −8, −5, −4). Under the absolute band (max |placebo −
control|), an upward placebo sets the bar that a downward subject must clear, so own words failed at S158 and S159. Under the signed
band it passed both times. ⇒ on this prompt, the absolute band is mostly measuring how much appending costs grounding. Pick the rule
before the batch (S159 did: absolute, user), and report the other one beside it.

**The second reader.** S158's two subagents (same model, same rubric) agreed 98% on invented. S159's q2 was Sonnet on a
claim-decomposition rubric (supported / altered / absent, never told the word *invented*), and it agreed **90.4%** over 408 clues.
S118's two humans disagree on ~2 in 12. ⇒ varying model AND rubric buys a measurable step toward independence. Check the agreement
against a threshold registered before the read. q2 also abbreviated its claim lists against the instruction; its registered output
(the 0/1 flag) was intact, so read the output's shape before trusting a subagent's method.

## S162 — one default arm per model route (user)

**Trigger (CLAUDE.md, *The three routes*):** each route has its own default arm. **Evidence:** until S162 one `ArmRails.DEFAULT` served
Android (Bonsai) and iOS (Apple) alike, and the prompt it carried was the old per-stop quota, while every Apple finding from S148 to
S162 lived in a bench "process" arm no launch played. The S162 kickoff was itself built on the doc's description (*"since joined"*)
rather than the rail, and had to be corrected before its batch. Moving DEFAULT to the tuned Apple prompt would have moved Bonsai too,
on no Bonsai evidence ([[feedback-subtract-dont-port-for-new-model]]). The fix is structural: `armRailsFor(route, name)`,
`armRailsNamed(null)` returns null so a caller must name its model, and `buildGameSession` lost its silent `BASELINE` default. The user:
*"we can create a new arm for a new model and use the lessons learned to tailor it - but we acknowledge that what works for one
doesn't work for another"*.


## S163 → S171 — on Apple, the order of the feed plans the day

**Trigger (`tuning-rules.md`, *On deciding*; the verdict's standing rules).** **Evidence, four ways.** S163's route probe on S162's
15 default games: **28 of 51** named stops came from feed slots 1–3, and those slots were the near-pins (`PinPlacement.FIRST`), so the
impossible days were the pins (median 6.7 km against a ~1 km menu). S167: with no pins above them, Boggabilla's menu led with listings
at 77 and 58 km and the model took both. S169's position probe (12 fresh anchors, plan call only): shuffled within each block, item
overlap fell to **0.75 of 3** against a re-seed band of 2.33 and chance 0.58; **7 of 12** shuffled plans were exactly `S1, S2, S3`, and the
last slot was picked **0 of 36** times — the REVERSE of S105b's Bonsai (10 of 24 last). S171: sorting the feed by distance band made the
day nearer (`maxkm` 2.4 → 1.9) by moving the famous pins down, and openers naming a pin fell 12 → 8. ⇒ the premise *"the model picks the
most interesting stop"* is false on this model: **what sits at the top of the feed is what the day is made of**, so ordering the feed is
an instruction, and a position habit is a property of the MODEL (top on Apple, last on Bonsai), never a transferable setting.

## S163 — an instruction the model has no data to obey is a null; feed the data

**Trigger (`tuning-rules.md`, *On deciding*).** **Evidence:** S163's paired n=30, `far` (openers naming a stop > 5 km out): control 23,
**plan sentence alone 24** (*"Plan a day you could really do"*: null), **distance words alone 17**, both 13. The model cannot know Muir
Woods is across a bridge; told the distance in words (*close by / further out / a long way out*), it plans. The plan sentence only
sharpens a lever the data already gave it. Words, not figures, because a fed figure is recited (S77 → S123).

## S164 / S170 — an instrument keyed on the CONTROL's feed reads the control on the arm built to move it

**Trigger (`tuning-rules.md`, *On measuring*).** **Evidence, twice in one trial, in opposite directions.** S164: `route_rows.py` matched
only FED pins, so a far pin the reach opener still named (from the article or recall) vanished from `far` on the arm alone. On a synthetic
reach arm (S163's records, far pins moved to the reserve, TEXT UNTOUCHED) it read **13 → 8 with 5 control-only flips — exactly the
pre-registered adopt bar, on identical text.** A fresh-agent review caught it before the batch by reading the instrument, not the arm (S103).
S170: `route_rows.py` rebuilt feed slots from `menu` + `near_pins` assuming S88's pins-then-sights; on the feed-order arm `top3` would have
read the CONTROL's slots — hiding the one mechanism the arm existed to move. Fixed by reading the order from the recorded `user_message`
(406/406 earlier records unchanged). ⇒ when an arm changes what is fed or where, run the instrument on a synthetic arm whose TEXT is the
control's: it must read no change (S105's defect that pushes toward the answer, and its mirror).

## S165 / S166 — on Apple, asking for events or reactions buys register, not events

**Trigger (`tuning-rules.md`, *Persona discipline*; the verdict).** **Evidence: three ask-arms, three nulls.** S165 *"Say how it went and
what you made of it"*: clear beats 3 → 3 (line +8), generic-only reactions 9 → 16 (veto), `stock` 6 → 13, words ×1.31. Dropping the
grounding lines (*"leave it out"*) released nothing (3 → 4, generic 17). S166 pointing the carry at the fed hooks: clear beats 2 → 4,
generic 16 → 21, `stock` 12 → 17 (both veto). Every working beat in every arm came from the FEED handing over a consequence (Staten Island's
closed beach, Zion's closed shuttle, Narrabri's *"slippery when wet"* → *"so I turned back"*). This is the warm-diarist collapse (S2/S4)
measured on Apple — *persona = appetite, never tone* — and it reappeared inside a schema field at S169 (3 of 36 plan facts appended
*"pulled me into deeper connection"*). ⇒ events are a FEED property; an instruction for them is an instruction for a voice.

## S165 / S171 — a batch is re-run whole, never topped up

**Trigger (`tuning-rules.md`, *On measuring*).** **Evidence:** S165's arm died at 26/30; resuming the 4 missing games alone restarted the
angle rotation, which is keyed on batch POSITION, so they would have run another task cell. Re-run whole, the 26 came back byte-identical
(seeded determinism confirmed). S171 found a feed-order arm killed at 6/12 by a session close; both arms re-ran (22 min). ⇒ a draw is a
unit; topping it up changes the inputs of the games you add.

## S166 — a reader's base moves with its rubric; only the pair within a batch carries

**Trigger (CLAUDE.md, *TWO HUMAN READS*).** **Evidence:** S165's blind reader put generic-only reactions on the control at 9; S166's
(Sonnet, a claim rubric) put a fresh control at 16. Same model, same arm family, different rubric. S166's reader also preferred the arm
20–10 on paragraphing and the control's looping twins, which no row counted. ⇒ absolute reader counts are not comparable across sessions
or rubrics, and a *better of two* rides on whatever shape is most visible; read the registered rows.

## S169 — a grounding row built on overlap scores a copy as grounded

**Trigger (`tuning-rules.md`, *On measuring*).** **Evidence:** the plan call's `turn.fact` read 11 of 12 grounded (`verbatim` + ≥60%
`overlap`) because the facts were copied descriptions — median 27.5 words, up to 78, 7 of 36 the whole line. The plan's pre-registered
*fact ≥ 20 of 30* would have passed while measuring recitation; a genuine paraphrase (*"Boomi had no fuel"*) read `unfed`. ⇒ a grounding
row must also bound the copy, or it rewards the defect next to the one it guards.

## S169 — compare a structured output on canonical JSON, never Apple's bytes

**Trigger (the verdict's standing rules).** **Evidence:** two plan requests ×3 in two processes gave identical VALUES 6/6 but 4 and 2
distinct `jsonString` byte forms (`turn`'s key order moves; `orderedKeys` flipped between stream snapshots of one call). Sorted-key JSON is
byte-identical 6/6. Fields generate in declaration order. `anyOf` held 0 out-of-list in 61 calls on 27.2.1 (not proof; it stays a row).

## S171 — a category row stands in for a meaning and misses both ways

**Trigger (`tuning-rules.md`, *On measuring*).** **Evidence:** S170 turned the user's *"I went to the co-op … rather than I saw the Eiffel
Tower"* into *the first stop is a shop or service*. It tripped at exactly +3 (2 → 5) on one call (is a farmers market a shop?). It counted
Taüll Orgànics (names the village) and Maxima (a Baltic chain, itself a clue) and missed Hollywood Tavern and Pizzería Girasoles (generic,
not shops). Re-scored on the user's meaning — *does the day give a foothold to start guessing?* — it read 0 vs 0. ⇒ register the
player-facing question as the row and read it by eye; a category list is curation by the back door ([[feedback-ai-driven-choices]]).

## S171 — a nearer day is not a better game (user)

**Settled (`settled.md`).** **Evidence:** feed-order passed every distance row at n=30 (`far` 6 → 4, *planned* better 9 / worse 1) and
tripped fame (pins named 12 → 8) and *interesting day* (worse 11, better 5): it cost Bathhouse Row, Alcatraz, Pura Ulun Danu Bratan. The
user's blind read could not pick a side. The user: *"making places more recognisable at the potential cost of someone going 'hang on, you
can't get from x to y in a day' is the correct call."* The only distance failure that vetoes is a beat in the wrong town (S165).

## S173 — a "not recited" instruction beside a fed figure does not stop the recitation; removing the figure does

**Trigger (`tuning-rules.md`, *A PRECISE FIGURE IN A FED BLOCK*).** **Evidence:** the weather block fed `- N°C now` beside S153's *"Let
the weather be something you felt at one stop, not recited."* Removing the figure and nothing else: recited temperatures **4 → 0** at
n≈30 (1 → 0 at n=12), 0 invented, every pre-registered veto held. The counter had to be widened first: `\d+\s?°C` missed Rétság's *"one
degree"* (+8 over 1,526 openers, 0 lost). The fourth move behind S77 → S123's rule, and the first by removal ([[feedback-removal-establishes-cause]]).
The user's test for any fed fact: *"you'd just say the weather."*

## S173 — pre-register the close on every opener arm

**Trigger (`tuning-rules.md`, *On measuring*).** **Evidence:** the no-figure arm changed nothing but the weather line, and the stock end
frame went **8 → 15 of 30** with length ×1.18 — the largest move in the batch, on a row nobody had registered (S162's between-arm spread
was 9–16, so it may be noise; it is carried as a watch row). It is S121's *pre-register the row the fix could buy its win with* on a row
nobody thought a weather line could reach: a removal that changes length moves the ending.

## S176 — on Apple, the termination clause is the piece's target

**Trigger (`tuning-rules.md`, *On deciding*).** **Evidence:** the default's close is *"Close on one detail, then stop — with your last sentence
finished."* A read of 113 default-base last lines found 15 *"the last thing I felt / saw"* or *"the last detail:"*. So the arm swapped only *"your last
sentence"* for *"every sentence"* (paired n=12, wiring 12/12). The stock close went **7 → 0** (7 flips, none new), and the piece went with it: words
**×0.64**, thin **2 → 8**, and **~9 of 12 openers became stop-per-line stacks** (*"I walked… / I moved… / I stopped…"*; Havana was seven bare sentences).
`ends_clean` held at 12/12. S77 had measured the clause as termination on Bonsai (`ends_clean` 22/30 → 29/30). On Apple it is also what the model
writes *towards*: without a final sentence to build to, Apple writes one per stop and stops. The stock close and the full opener sit on one lever, so
a fix aimed at the close's wording has to leave *"last sentence"* in place. The sibling arm, which did leave it (*"one detail of a place you went"*),
kept length and story and took stock **15 → 7** at n≈30. It lost recognisable pins (38 → 29), and the user accepted the stock close instead.

## S177 — a tool that returns a list is a list

**Trigger (`tuning-rules.md`, *On deciding*, beside S105).** **Evidence:** a Foundation Models tool-calling spike on `26B131` replayed one S176 control
record (Bilbao, 19 sights + 2 food) through `listPlaces(kind)` (names) and `readPlace(name)`, with the default's decoder. **Feed order: 9 of 9 plans were
sights S1 + S2 + food F1. Reversed: 7 of 7 were S19 + S18 + F1**, across 6 seeds. The 3 reads were always the 3 stops it then planned, so reading never
informed choosing. `weather()` was called 0 of 20 times. S169's plan call over the feed kept the top three on 7 of 12; through tools it is total. So
an "agent" whose tools hand over the harness's list adds nothing over the harness's order. Its choice has to live in what it ASKS, and S177's
second spike (search / read / nearby from the pin alone) followed what `nearby` returned on all 3 anchors it planned (n=3, a shape)
([`agentic-day-probe`](../plans/agentic-day-probe.md) §2).


## S179 — a splitter's documented quirk is a contract the next caller misreads

**Trigger (`tuning-rules.md`, *On deciding*, beside S157).** **Evidence:** the agentic arm's passage code split fetched text with `rungSentences`,
whose KDoc says a trailing run with no terminator yields only its final whitespace-delimited token (the old regex's `\S+$`, reproduced on purpose
for S107's differential). The new caller computed *"the tail after the last span"* and so always got nothing: a 300-character Tavily snippet cut
with "…" (most of them) was fed as `Fort Henry is a restored fort.museum…`, and an unpunctuated list item, *"Rideau Canal – a UNESCO World
Heritage Site running to Ottawa"*, as **`Ottawa`**, another town's name as the stop's description. **Every fixture ended on a full stop, so 23
tests passed**; an adversarial review reproduced it against the built classes. Fixed by keeping only the terminated spans and cutting the tail
from the text. Before that, running the real functions over S178's 8 recorded plans had already found two other defects no fixture held (a
start-anchored cap feeding the city's intro; an undecoded `&#x27;`), the S125 rule *a deterministic transform needs no batch* firing again
([`session-179`](../dev-logs/sessions/session-179-the-arm-in-the-generator.md) §3–4).

## S181 — two rules fired on spike A ([`session-181`](../dev-logs/sessions/session-181-land-pins-and-spike-a.md))

**A harness must not be weaker than the thing it measures (S101), again: a request string is not the instrument.** The open-count arm was
*"a string in the request"* in S180's plan. The string changed; `fm-writer`'s `DayOut` still carried `@Guide("three stops…", .count(3))`, so
16 of 16 open plans came back with exactly 3 stops, and the run looked like a clean null on stop count. Found by reading the plans before the
rows (*every* plan had 3). And the fix had its own copy of the trap: Swift's `Decodable` ignores an unknown key, so a binary built before the
new `stops` field takes *"open"* silently and decodes `.count(3)` again. **The binary now echoes the schema it ran**, and a missing or
different echo is a harness fault. A new request field to a separately built binary needs an echo, not trust.

**Pre-register the row the fix could buy its win with (S121) — in BOTH directions.** S181 pre-registered against the open count winning by
planning MORE (more stops ⇒ more invented), as S180 expected. It won by planning LESS: a median of one stop, the meal. Invented share fell,
no lists, no lost plans, more food named, so no reject condition fired and the rule as written picked it. A one-stop day is not a day. The
corollary: when the arm moves a COUNT, guard the count from both sides (here: a minimum story-able stop count) before the run.

**Also measured, not a rule:** the instrument's zoom was a silent input. S178's smoke test asked Nominatim at zoom 10 (the town); S179's arm
moved to the game's zoom 8 (the county), and nothing compared them. 3 of 4 anchors lost their town and planned the region's famous city.
*A control row must separate the arm's variable from a drifting input* (S113) — the input drifted between the spike and the build.

**A blind read leaks through any stage the arms share (S184).** Three arms on one anchor (main, agentic, agentic + research with
`--replay-plans`) were shown as a shuffled set of three. Research replays pass 1's plan, so the two agentic openers named the same stops and
main was the odd one out: the user identified it on Paris from the stops alone. The fix tried next (two parts of pairs) leaked the other way:
the same agentic text appeared in both parts, so text seen twice was agentic. **Split the read by the variable:** read 1 compared the two arms
that differ only in research (truly blind; the shared plan is the control), read 2 the winner vs main, where the plan IS the variable and
being identifiable by it is unavoidable, so the read is framed as which day makes the better game. The general form: before shuffling, list
what each arm shares with each other arm; anything shared by a subset is a label.

**A cap that answers in text is not a cap (S185).** `fm-writer`'s planner tools never throw (a throw fails the whole `respond`, S177 §2a), so
the cap of 8 is a sentence: *"No more lookups today. Plan the day from what you have found."* S183 carried *"the cap is text"* as harmless,
and with S184's input it was: the planner had little to chase and stopped on its own. S185 appended a MapKit list of 16 named places to the
same request, same seeds, and the model looked up each one: Dunedin 85 calls (one page re-fetched ~70 times past the cap), Bromo 39,
Fortaleza 56, Mexico City 53, Poblet 23, and those five filled the 8,192-token window and were lost (S184's pass 1 lost 0). The cap held
only while the input happened to give few targets. **A limit the model is asked to respect is an instruction, and an instruction is a
lever, not a bound** (cf. *a request string is not the instrument*, S181). The fix taken (user): pass 1 gets the list and no tools, so the
window holds only what the harness put in it.

## S186 — join two place sources by coordinates, not by name ([`session-186`](../dev-logs/sessions/session-186-the-mapkit-arm.md))

**Join two place sources by coordinates, not by name (S186).** The MapKit arm needed each planned stop's Wikipedia article. MapKit names the
cathedral *Notre-Dame Cathedral*; the article is *Notre-Dame de Paris*, and no title within 2 km of it contains MapKit's name or is contained
by it, so a name join would have fed the city's most famous stop nothing. Probed live on the S184 Paris list: a Wikipedia search on the
MapKit name, keeping the first result whose coordinates sit near the stop's MapKit coordinates, found Notre-Dame, Tour Saint-Jacques and the
Institut du monde arabe at 0–0.5 km. The same search for the restaurant *Au Vieux Paris* returned *Jardin de Tivoli, Paris* 2.9 km away, so a
3 km bound would have fed a garden as a lunch stop; 1 km keeps the first three and drops it. The adversarial review then found the residual
case geometry cannot see: a café beside a landmark shares the landmark's coordinates, so a hit must also share a word of the stop's own name
(not a category word, and since the smoke run not a town word: *Paris* is in every *"…, Paris"* title). On the batch the Wikipedia path fed
10 of 36 stops and none was flagged by either reader. The general form: two sources agree on where a thing is more reliably than on what it
is called; bound the join tight and keep a name word as the check.

## S187 — two rules from the open-data arm ([`session-187`](../dev-logs/sessions/session-187-open-data-off-the-wiki.md))

**A name join cannot tell a place called *City* from the city (S187).** The open arm's food stop joined one research session's notes to a
named OSM food place inside 5 km. The smoke caught a one-word join (*The Book Shop* → *Balance Vegetarian Shop and Tea Room*) and the rule
was tightened to a whole name or a proper-name phrase; the batch caught a café named *a* on the article. Read by eye after the batch, **3 of
the 6 remaining joins were still false**: OSM places literally named *City* (São Paulo; the notes named Mocotó and "the city"), *Central*
(Sarajevo; "central market") and *The Mission* (San Diego; "Mission Valley"). Each passed every structural test, because the name *is* the
whole OSM name and it *is* in the notes. A word-level instrument cannot tell a proper name built from ordinary words from the words. The
general form: a join on names needs a second key (coordinates, a distinguishing token, the notes' own place name) whenever the source
can hold names that are also prose; and the join is an instrument, so read its output by eye before quoting its rate.

**An empty list is an instruction to invent (S187).** The planner had no tools and the list as its only source. On the three paired pins
whose list held 0 sights (San Diego Old Town, Saariselkä, Ózd) and the coverage games (0, 0, 1 sights), it planned two named stops anyway,
every time: *Old Town San Diego State Historic Park*, *Balboa Park*, *Ózd Thermal Baths*, *Local Museum*, *Dzika Wola Park*, *Arctic Circle
Viewpoint*, the last ~250 km from Saariselkä and the arm's one wrong-town veto. `-position`, given the same empty list, wrote *"at the
second stop… the third place"*. Neither picker can make a day out of nothing; asked to plan three stops, the model fills the slots. The
bounded list (S186's lesson 1) only bounds when it is not empty: refuse the pin, or widen the source, before the planner is called.
