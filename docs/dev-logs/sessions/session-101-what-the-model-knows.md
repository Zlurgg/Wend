# Session 101 — what the model knows, and the source we never compared

> **The kickoff asked one question and the session answered three, because each answer made the next
> one askable.** Zero-data recall **fails at country and at region**, so the upper-rung fetch is
> **load-bearing** rather than an accuracy upgrade. That unblocked the slice rotation, which was
> deliberately deferred at S100 — **built, 435 tests** (was 421). And that made *which source* a live
> question rather than a hypothetical, so Wikipedia was finally run against the incumbent.
>
> **The answer to all three is less tidy than any of them was expected to be, and the through-line is
> the leak rail** — three new holes in it, all found by arms that were looking at something else.
>
> Evidence: [`session-101/recall-probe`](../../test-results/session-101/recall-probe) —
> `read.md` (the recall probe), `rotation.md` (the fix, checked against the batch that showed the
> problem), `source_ab.md` (Wikipedia vs Wikivoyage).

---

## 1. The recall probe — the two untested cells, filled

Four arms host-side, 250 generations, 4.7 minutes: **A** the unit's name only, **B** anchor-aware with
no article, each under two *rails*; **C** the S100 fed slice as the control, under two *cuts*.

**The rail was the session's first real design decision and the kickoff did not address it.** The
measured task opens *"Using only the details below"* — in arms A and B there are no details below, so
the prompt forbids the thing the arm exists to measure. S78 hit this and did **not** delete the clause;
`probe_pure.py` re-pointed it at the place, because deleting it also drops the register
([[project-directives-do-double-duty]]). Running both rails made the choice a measurement instead of a
confound.

### The verdict

**Recall fails at both, and not the way the map predicted.** The two known failures — S78's town
(*specific and false*) and S80's continent (*true and useless*) — do not interpolate across the middle.
**Both appear at these altitudes, in the same unit, run to run.** Morocco gives *"the sun dipped low
over the Atlas Mountains"* in run 1 and a generic medina of cumin, pottery and a brass clock tower in
runs 2, 3 and 5.

Every one of the 13 units produced a confident falsehood, most in the majority of runs:

- **Quebec imports France.** *Place des Vosges* (Paris), the port of *Le Havre*, *"its capital is
  Montreal"* twice, the St. Lawrence and the Atlantic inverted, a 300-metre clock tower on Place
  Jacques-Cartier. The francophone association pulls French geography across the Atlantic — S78's
  Xi'an → Great Wall, one rung up and worse.
- **The United States is *"the state"* with *"a population of 32 million"*** in three runs of five.
- **Israel**: *"the local currency is the Israeli pound"* (replaced 1980), *"bordered by the Levant"*,
  *"the capital, Tel Aviv"*, a coastline of 3,000 and then 7,000 km (it is ~273).
- **Malaysia**: *"its high-speed rail network"*, *"the capital city is located on the island of
  Penang"*, *"a white crescent and a red star"*, *"bordered by Indonesia to the north"*.
- **Canada**: *"the northern lights can be seen … June through August"* — the one window they cannot.

The only cells that were reliably *true* were reliably *empty*: Tierra del Fuego and Canada-strict are
true because generic.

### The counters could not have decided it, and that is the first finding

| | S80 continent (**declared unusable**) | S101 country | S101 region |
|---|---|---|---|
| run-to-run overlap | 0.10 – 0.20 | 0.04 – 0.19 | 0.07 – 0.23 |
| cross-place overlap | 0.09 – 0.11 | 0.04 – 0.05 | 0.02 – 0.06 |

Arm A repeats itself **less** than the arm S80 killed and varies across places **more**. On the numbers
it passes. It does not pass — low overlap is what mush looks like when the wording moves and the
content does not.

⇒ **A counter can sit inside the range of the arm it was built to separate.** The blind-instrument rule
(S98) with the blindness in the *metric* rather than the code.

### Arm B answers a different question, and its leak counter is structurally blind

Told the town and asked for a *country* clue, the model writes **a town scene in the first person** —
an opener, not a clue — at both rungs. The failures are the town-rung failures:

- **Winter Park, Florida → an indoor ice hockey rink, children in deep snow, boots caked with snow.**
  It read the name and wrote *winter*.
- **Tel Aviv → *"the sun set behind the Mount Hermon."*** 200 km away, wrong direction, and the sun
  sets over the Mediterranean.
- **Quebec City → *Rue du Château*, a café called *Le Petit Gâteau*** — narrows to France.
- **Washington D.C. → *"stopped at the South China Sea Hotel."***

It reads 0/30 picks leaked and 8/30 cells leaked in at least one candidate — while seeing only chain
names and demonyms. It does **not** see *the National Mall*, *the Lincoln Memorial*, *the U.S.
Capitol*, *the Harbour Bridge*, *the Sydney Opera House*, *Kuala Lumpur*, *the Everglades*, several of
which name **another anchor's answer town**.

⇒ **Recall-mode generation has a leak surface the rail cannot police, because the rail is built from
the CHAIN and recall produces LANDMARKS.** Arm B is unadoptable on that alone.

### The rail arm, and the sentence cut

`repointed` is more specific and **more false** — an invented *"Everdell River"* in 3 of 5 Florida runs,
two different invented Israeli coastlines. It also ran long (139 words at the DC region cell, one UK
run hitting the token cap unfinished), so *"using only the details below"* was doubling as a **length
brake**. A probe treatment, not a lever.

**The sentence cut was read for the first time and is good** — the mid-word welds are gone at ~25% less
material, no visible quality cost. It corrects S100 on one point: Florida's *"A typical orange grove
near Sebring **has cuisine influenced by**…"* welded although **the caption has a full stop**. S100
filed the caption weld as a missing-terminator problem; a terminator is not sufficient.

### One design error the run exposed

Arm A was specified as *"zero leak surface — it is never told the answer."* True at the country rung,
**false at the region**, where the unit *is* most of the answer: District of Columbia named itself 5/5,
Quebec 5/5. Recorded so the claim is not carried the way *"language + dish"* was.

---

## 2. The slice rotation — built, and it corrects S100's diagnosis

`buildRungSlice` — two dials off one seed, decomposed mixed-radix: **which distinctive section leads**
(the topic monoculture) × **how many sentences into it the slice starts** (the wording repetition).
Rotating order alone leaves two games in one country colliding on the leader a third of the time, and a
collision means Buffalo wings again.

- **Understand never leads.** Eat-first is S76's measured primacy fix against a caption buried in
  Understand hijacking the clue, and S100 measured Understand's tail as politics boilerplate and
  transcription tables. Rotating over `{Eat, Climate, Talk}` keeps the protection; handing the slot to
  Understand would swap a known-good leader for a known-bad one.
- **The seed is the town article's title**, FNV-1a rather than `hashCode` (specified only on the JVM).
  Two games in one country always differ — always different towns — while a replay of one anchor
  reproduces, which `replayCapturedBatch` needs. `ROTATION_OFF = 0` reproduces the S100 slice
  byte-for-byte, pinned by a test.
- **The offset refuses rather than thins**: a skip leaving under two sentences does not happen. S99
  measured what a thin surface does — the model writes *more*, filling what it was not given with
  invention. **Different-but-invented is worse than repeated-but-true.**
- **`fed_slice` on the clue record** — the user message verbatim, at all four write sites. Discharges
  S100 §3.6, and without it the rotation would have shipped unverifiable: a read cannot say a slice
  rotated if the slice is not on disk.

### The check against the batch that showed the problem

| check | S100 | before | after |
|---|---|---|---|
| clues opening on food | 12/15 | 11/15 | **9/15** |
| the two USA clues open identically | yes | — | **no** |
| leaks | 0 | 0 | **1** |

The feed's primacy slot diversified completely (climate 6, eat 5, talk 4, **Understand 0**) and the USA
repetition is fixed. **But food moved only two cells, and three of the four holdouts were fed something
else first and reached past it.**

⇒ **S100 read *"we put food in the primacy slot and it came back in the primacy slot"* as causation.
Moving the slot showed the causation is weak.** Had the fix not been run against the batch, the feed
histogram — which moved perfectly — would have booked it as solved.

### The regression, and it is a rail problem

**Sydney leaked *Australian***. The feed: `…a staple of brunchesAustralian cuisine is hard to pin
down` — a caption weld, and **the weld carried the demonym through the name-strip**, because
`redactKnownPlace` is boundary-anchored and a weld is precisely the absence of a boundary. The app
refuses and retries, so it costs a generation rather than reaching a player.

⇒ **A caption weld does not only get recited — it defeats the strip.** S100 filed it as prose quality;
it is also a rail defect, which makes the raw-section extractor load-bearing.

**One non-finding, recorded:** the DC clue printed *"D.C. was established…"* while the table said
`leaks=none`. That is the **host harness** being weaker than the app — `read_rungs.scan_terms` matches
on `\b`, which cannot fire after a trailing `.`; the app's `detectLeak` uses letter lookarounds and does
catch it. Verified both ways. ⇒ **a harness must not be weaker than the thing it measures.**

---

## 3. Wikipedia against the incumbent — the comparison S100 argued for

Three arms, 90 generations, same anchors, caps, budget, strip, heading, task, sampler and server,
**rotation off in all three**: **V** Wikivoyage · **W** Wikipedia in V's shape (Cuisine / Climate /
Languages / lead) · **L** Wikipedia with the **lead first**, which is the arm that actually tests the
hypothesis, since the thing written to identify a place is the lead.

| | V | W | L |
|---|---|---|---|
| leaks (app rule) | 0 | 0 | 0 |
| median words | 62 | 56 | 53 |
| **opens on food** | **12/15** | **6/15** | **0/15** |

**It is a split, not a winner, and the split is structural.**

**Wikipedia wins where the unit is large and its identity is factual** — Canada (*54%/19%, Atlantic to
Pacific to Arctic, 10M km², an 8,000 km border*) against V's *"food is commonly served with sugar and
cinnamon"*, which is Beavertail caption residue; Quebec (*French sole official, 93%, **tourtière, pâté
chinois, poutine, St. Catherine's taffy***) against V's *"a solid French culinary base"* whose closing
clause about federal bilingualism is **wrong for Quebec**; Australia's *bush tucker, macadamia,
kangaroo meat*.

**Wikivoyage wins where the unit is small or obscure**, and the reason is not taste: **Wikivoyage's
schema is a template and Wikipedia's is proportional to notability.** Wikivoyage has Eat in all 37
country articles; Wikipedia has no Cuisine for Florida, New South Wales, Tierra del Fuego or Canada, no
Climate for Malaysia, no Languages for the District of Columbia or Tierra del Fuego. Tierra del Fuego
fed **368 characters against V's 749**, and king crab, *centolla* and Magellan's fires beat *"subpolar
oceanic, Cfc, 3,000 mm"* comfortably.

⇒ **The source thins out exactly where the rung needs help most.** And `District of Columbia` redirects
to `Washington, D.C.` — Wikipedia has no separate article, so at the region rung the region and the
**town** collapse onto one page, and that page is the answer.

### The property that makes it better is the property that makes it leak

*"bordered by Maryland to the north, Virginia to the south"* (DC) · *"borders Queensland to the north,
Victoria to the south, and South Australia to the west"* (NSW) · *"across the Strait of Magellan"* ·
*"13 states and three federal territories… on the island of Borneo"* · *"an 8,000 km border with the
United States"*. **None caught by the rail**, because it is built from the chain and these are
neighbours, straits and counts. Not a fixable detail of the arm — the hypothesis coming true and
carrying its cost.

### A failure class it has and the incumbent does not

Wikipedia is dense with parenthetical statistics and **the model scrambles them.** Fed *"29.5% of
people in New South speak **a language other than English** at home with Mandarin (3.4%), Arabic
(2.8%)…"*, both arms returned *"29.5% speak **Mandarin** at home, while **3.4% speak Arabic**"* — the
category dropped and every figure shifted one slot. **W** also invented a definition (*"succotash, made
from turkey, sweet potatoes, corn, squash, and maple syrup"* — it is corn and beans) and led Israel on
**kugel and borscht**, which reads as Eastern Europe.

⇒ **Wikipedia buys specificity, and specificity is where a falsehood becomes both detectable and
damaging.** Against [[project-clue-gate-principle]] that is the wrong direction to trade.

### The food result corrects §2

**12/15 → 6/15 → 0/15.** After the rotation run this session concluded the residual monoculture was
*"the model's own preference, not our ordering"*. **That was wrong.** Rotation moved food out of the
primacy slot but the replacements — Wikivoyage's Climate and Talk — are thin, so the model reached back
to the most vivid thing in the slice. Wikipedia's lead is not thin, and food goes to zero.

⇒ **The model does not prefer food. It takes the densest thing it was given** —
[[project-1bit-vivid-detail-hijack]] stated properly — and in a Wikivoyage article that is always the
Eat section. **A joint property of source and order; neither dial alone reaches it.**

### Verdict: do not swap

Wikivoyage keeps the rungs fed uniformly and wins at the obscure end, which is the end that matters,
while Wikipedia thins out there, leaks by construction and scrambles numbers. What the arm *does*
support, none of it built: **Wikipedia's lead is the strongest single unfed channel** and a hybrid
appending it to the Wikivoyage slice is the obvious next arm — **blocked on the leak rail, not on
plumbing.** Also: **`L` beat `W` on truth** while feeding the same sections, so leading with the summary
appears to steer the model away from welding fragments of what follows.

---

## 4. What this session actually broke open: the leak rail

Three of these four are new, and all four are on the shipping path.

| hole | found | half |
|---|---|---|
| `D.C.` / `U.S.` / `USA` invisible to a ≥3-letter token rail | S100 | input strip |
| a weld removes the boundary the strip needs (`brunchesAustralian`) | **S101** | input strip |
| `GENERIC` eats the visible words: `New South Wales` → **`New South`** | **S101** | input strip |
| landmarks, neighbours, straits, areas — never in the chain | **S101** | output scan |

Underneath them is one fault: **the rail has two matching rules for one policy question.** The input
strip is token-based (`answerTokens`, ≥3 letters, minus `GENERIC`); the output scan is phrase-based with
letter lookarounds. That asymmetry *is* why `D.C.` passes one and not the other, and why *New South
Wales* is half-stripped. **S81 deleted `detectBareLocationLeak` for exactly this reason** — *"keeping
both detectors would have left two contradictory answers to one policy question"* — and it has
reappeared inside a single rail.

---

## 5. Honest register

**What I got wrong, mid-session and corrected by my own next arm.** After the rotation check I reported
the residual food monoculture as the model's fixed preference. The Wikipedia arm refuted it two hours
later. The error was reading one arm's null result as a property of the model rather than of the
alternatives that arm had available — which is the same shape as S100's *"language + dish"*: a fact
about the *harness* promoted to a fact about the *world*.

**Measured this session:** zero-data recall fails at 13/13 units · overlap 0.04–0.23 against S80's
0.10–0.20 · arm B 8/30 cells leaked on chain names alone, with landmarks uncounted · the sentence cut
read for the first time · rotation: feed primacy climate 6 / eat 5 / talk 4 / Understand 0, food 11→9,
the USA repetition gone, 1 refusal · Wikipedia: food 12/6/0, section coverage 9/13 Cuisine, 12/13
Climate, 11/13 Languages · 435 tests (was 421).

**Assumed, and worth naming:** the Wikipedia section mapping is mine and a different picker would move
cells (every matched heading is recorded) · n=15 cells and 2 generations in the A/B, one reader · the
rotation has **never run on device** — it is verified by unit tests and a host probe using the same
model and sampler, so the integration (seed threading, live fetch, floor, cache, the new record fields)
is untested · `fed_slice` has never been written by a real batch.

**Not done:** the caption weld · the abbreviation table · the `GENERIC` hole · the negation drop (now
four batches) · widening the rail to P47 neighbours · the Wikipedia-lead hybrid · `CLOSE_S99_LENGTH`.
