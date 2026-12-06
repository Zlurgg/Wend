# Session 88 — the channel works, and the pipeline that proved it is not the one we built

Planned as a port: take S87's settled near-pin pipeline, mirror it in Kotlin, check it returns the
same pins, feed a few openers. The port was done and verified. Then the session went somewhere else,
because the user asked the question two sessions had not: **is any of this improving the openers?**

## 1. The port — done, verified 17/20, and it found five silent failures

`NearPin.kt` mirrors `near_pin.py`: union pool → variant D → admin exclusion → name-leak exclusion →
rank by pageviews through the enwiki sitelink title. `NearPinPortCheck` runs the shipped class against
live Wikidata and Wikipedia over the 20 cached anchors and diffs against the reference.

**17/20 agree, and every agreeing row matches on sitelinks and distance to the decimal.** The three
that differ: Erice (6 vs 9 views/day) and Yeongdong (0 vs 1) are noise at the bottom of a range whose
bench minimum was 18/month; Paris/10th intermittently fails to fetch at all.

Getting there surfaced five failures that produce **plausible wrong output with no error** — which is
the whole reason a port-check is worth more than a green test suite:

1. **`prop=pageviews` paginates on a cold cache.** The 50-title limit is what you may *ask* for; cold,
   about 16 come back with data and the rest arrive as ordinary page objects with an empty map and no
   error. Warm, all 50 return. So it is a **first-play-only** failure — invisible on any re-run,
   wrong on every fresh anchor. Without the continuation loop, top-pin agreement was **9/20** and 108
   of Amed's candidates tied on zero including Mount Agung at a true ~5,000/mo. With it, **18/20**.
2. **The reference's retry was not ported**, and returning `[]` on failure makes a dead query
   indistinguishable from a genuine negative. Yangon lost Shwedagon Pagoda (0.2 km, 54 sitelinks)
   because one classification batch failed and every candidate in it fell out as "wrong type";
   Zhuhai returned no pin because a pool query died. Both looked exactly like the filter working.
   Fixed by retrying and then **throwing** — `fetchItineraryContext` catches it so a game still runs.
3. **`ORDER BY DESC(?sl)` truncates mid-tie and SPARQL does not define tie order.** Newcastle's
   15 km disc holds 705 items; the `?dist` arm reaches 2.0 km of 15 and the `DESC(?sl)` arm cuts at
   exactly 3 sitelinks — John Hunter Hospital's count. Two runs put it inside the pool and outside it
   with no code change between. Fixed with `?item` as a stability key; the boundary itself is left
   alone deliberately ([[feedback-watch-creeping-curation]]).
4. **A 45 s client timeout** was killing queries WDQS would have answered at 50–58 s. Raised to 65,
   matching the service's own 60 s cap.
5. **Unlabelled items surface as a bare QID.** `wikibase:label` falls back to the QID when an item has
   no `en`/`mul` label; a fresh draw returned **`Q125335943`** as Mangshi's top pin, which would have
   been fed to the model as a place Pip went. It scores zero views and has no extract, so nothing
   downstream catches it.

**The 60-day window question is answered.** `pvipdays` caps at 60 against the 12-month median every
S87 threshold was cut from, spot-checked on 8 items but never a full anchor. Over all 531 cached
candidates: **18/20** same top pin, and the two disagreements are the 6-vs-9 and 0-vs-1 pairs above.
45d/21d also score 18/20, 14d drops to 17, 7d to 16. Median beats sum (sum picks The Venetian Macao
for Zhuhai where median matches the reference). 60 kept.

## 2. Three architectures proposed and killed by their first measurement

**The kickoff's fold** — push the type filter into the pool SPARQL to reach ~5 calls/game. Timed
**interleaved** (a first pass ran the arms minutes apart and WDQS load moved underneath it — the same
Abbots Langley query at 0.5 s and 9.9 s), it 504s on Paris and Munich and runs 2–5× slower elsewhere.
It fails on exactly the dense anchors the union exists to serve. Two-phase kept.

**The geosearch pivot** (user) — Wikipedia's own geosearch answers Paris in **0.8 s** where WDQS takes
58 s and fails half the time, and returns article titles directly, killing the title trap at source.
Prototyped over the same 20 anchors before any Kotlin: **8/20 agreement, ~21 HTTP calls per anchor
against 6–8.** Two structural causes — `gsradius` caps at **10 km** against a pipeline measured at 15
(Mount Agung 14.7, Franz Josef 14.6, Parliament House 13.9, Buffalo Niagara 12.1, Tanglewood 11.6,
Allianz Arena 10.7 all unreachable), and the 500-cap has **no fame ordering**, so Paris's 500 nearest
reach 2.2 km and Arc de Triomphe at 4.8 km becomes *Palais Garnier*, SF's reach 1.8 km and Golden Gate
becomes the *Transamerica Pyramid*. That is S87's `?dist`-only failure reproduced at a larger limit.
**The sitelink arm is load-bearing** — which corroborates S87 rather than contradicting it.

**The density-adaptive radius** (user) — probe density free via geosearch, shrink the radius for dense
anchors. **19/20 kept their pin but San Francisco lost the Golden Gate Bridge** (radius 4.3 km, bridge
at 6.8), and Paris took **55 s at 5.5 km** having taken ~35 s at 15 km. Radius is not the cost driver.

## 3. The dense-city problem is real and unsolved

Fourteen major city centres, timed cold: **13 of 14 hit the 500-article cap inside 10 km**, and the
densest cores run **33–49 s against a 60 s ceiling** — London 33/32, New York 49/7, Rome 38/11, Paris
35/34, with a 429 at Berlin and a 502 at Istanbul. Paris's own diagnosis: HTTP 500 with a
SPARQL-timeout body at 60.6 s, then 58.4 s and 100 rows on the retry. **Not rate-limiting; the query
genuinely completes at 58–59 s against a 60 s cap.** A WDQS result cache sits under all of it — an
identical repeat returns in 0.1 s, which is most of the session's timing variance and the reason a
tiebreak that makes the query text stable is worth having.

The user's precomputation objection stands and is recorded: a shipped per-anchor table makes the app a
renderer for a static corpus, *"at that point we may as well just write the openers here and ship
them"*. Counter-fact worth carrying: **the app is already "same place → same data"** by deliberate
S86 decision (`seed = title.hashCode()`), so precomputation would add no staticness that is not
already there — but the maintenance artefact and the build cost are real.

## 4. The reframe: we had been optimising the wrong thing

The user's read, and it was correct: *"I'm worried the last few sessions have created a hole we are
now trying to dig out of."* Two full sessions had gone into ranking *which* landmark to fetch, and
**nobody had checked whether a fed landmark gets used at all.**

Their expected design — rank the Wikivoyage listings we already have by recognisability, keep the
descriptions, feed the top ones and reserve a few as clues — is not buildable, and S85 measured why:
**22% of fed listings resolve to a Wikidata item, Abbots Langley 0 of 14**, median fame 3 sitelinks,
and name-resolution actively inverts (`Spar` → the Dutch retail multinational, 37 sitelinks).
**Ordering a list of shops does not produce a landmark.** That inference stands.

But the sequencing was wrong, and one more error rode on top: the first read fed the pin as a **bare
name**, the one variant whose negative result would be uninterpretable — a 1-bit model handed a proper
noun with nothing true to say about it either skips it or confabulates around a real place. Feeding a
bare name was a **precaution** inherited from S87 (*"its description is optional and is the part that
can carry the town"*), never a finding.

## 5. Per-category search — the user's design, and it wins

*"Why can't we search for only the things we want… or more refined, separate search, i.e. top 1
transport, top 1 museum."*

One narrow query per category instead of one pool ranked globally. Measured on **five fresh anchors**
(Vilnius, Verőce, Boston/Back Bay, Dalton MA, Birmingham AL) precisely because the session had been
re-probing the same five places — which is how a filter gets fitted to a sample:

| anchor | global pool, top 4 | per-category |
|---|---|---|
| Vilnius | Grand Duchy of Lithuania · Užupis · Kingdom of Lithuania · **Avion Express** (an airline) | National Museum of Lithuania · Vilnia · Verkiai Regional Park · Three Crosses |
| Boston | Harvard · MIT · **Cambridge** · **W3C** | Old North Church · Charles River · Freedom Trail |
| Dalton (MA) | Pittsfield · Berkshire County · Cheshire · Lanesborough — **all four settlements** | **Arrowhead** · Housatonic River · October Mountain State Forest |
| Birmingham (AL) | Jefferson County · Hoover · Homewood · Vestavia Hills — **all four admin** | Cathedral of Saint Paul · Edgewood Lake |

**The unfiltered pool returns non-places on every anchor and nothing but administrative units on two
of five.** Per-category returns visitable places on all five — and is **structurally simpler**: the
category *is* the filter, subsuming both the variant-D allow-list and the admin exclusion, because a
county cannot win the "museum" slot. It also answers the curation objection: one hand-tuned allow-list
scored on its own outputs becomes eight independent searches each rooted at a single ontology node.

**The type-first speed hypothesis failed** — leading with the type pattern did not make Blazegraph
start from the type index. Summed, eight categories cost 2–5× one global query. **But they are
independent, so the honest cost is the slowest single query, run concurrently** — 4.7–13.8 s on four
of five, and Boston improves on the global query (33 s → ~14 s).

## 6. THE HEADLINE — the model uses the pin

Place- **and** menu-matched by construction: one fresh draw of 8 anchors, one menu per anchor (seeded
`java_hash(title)` like the app), one weather fetch; the arms differ *only* in which pin lines are
prepended ([[feedback-verify-the-control-is-held]]).

| arm | opener names a fed pin |
|---|---|
| **NEAR** — S87 pipeline, 1 pin | **5/7** anchors that got a pin (71%) |
| **CAT** — per-category, 1–6 pins | **6/8** (75%) |
| CAT, top-ranked pin only | 5/8 (63%) |
| *baseline: an ordinary fed listing* | **19%** (23.4% with a Wikidata id) |

**~3× the baseline, far outside the ~20pp naming noise floor.** And it does not merely mention them —
the pin repeatedly *opens* the piece: *"I walked to the Great Mosque of Central Java…"*, *"I walked
across the Golden Gate Bridge at dawn…"*, *"I walked down Lombard Street, the fog pressing in…"*,
*"I walked up Bergisel…"*. The primacy placement works. CAT gets several used at once — 3 of 6 at
Spokane, 4 of 5 at Semarang.

**Naming cannot separate the arms** (5/7 vs 6/8 is inside the floor). Everything else can: median
fetch 12.2 s vs 14.4 s; worst case 20.4 s vs **82 s then failed**; 0 vs 1 anchors with no pin;
Semarang's Great Mosque of Central Java vs its **airport**; San Diego's Cabrillo National Monument vs
Snapdragon Stadium. **⇒ pivot to CAT.** Its own weakness: **Neuland returned zero pins**, Mungo one —
eight narrow queries can all come back empty.

## 7. The new cost — feeding descriptions imports town-name leaks

**5 of 15 arm-runs wrote the town name into the opener**, and in 4 the fed pin's description contained
it: Gonzaga University's intro reads *"in Spokane, Washington"* and the opener said Spokane. v11
already carries *"If its description names the town, write the place and leave that part out"* and the
model ignored it about a third of the time. Fix on the **data** side — strip the known town from the
description before feeding. Not the S58 text-redaction pass: this redacts a *known answer* from *our
own input*, as `deLeakAttribution` already does for the postcard credit.

## Method notes

- **Fresh anchors, and the session broke its own rule before catching it.** Five places were probed
  repeatedly; the per-category result only became trustworthy on a fresh draw
  ([[feedback-fresh-anchors-each-pass]]).
- **Run the configuration you are about to adopt.** Three architectures were proposed with a rationale
  and killed by their first measurement. One of my own conclusions — that the `?item` tiebreak cost
  Paris its query budget — was **n=1 and wrong**; re-run interleaved at n=3 it is 2/3 for both arms.
- **Measure the channel before refining it.** The cheapest decisive question was left until session
  three of the arc.

## Verified

225 unit tests green · `assembleDebug` builds · port-check 17/20 with its table written to
`docs/test-results/session-88/port-check.md` (gitignored). Evidence:
`docs/test-results/session-88/README.md`. Off-repo instruments: `pin_opener.py`, `pin_simple.py`,
`pin_bycat.py`, `pin_ab.py` in `~/StudioProjects/quant-spike/`.

## Not done

The CAT fetch is **not built in Kotlin** — `NearPin.kt` still carries the NEAR pipeline. The app has
not been run with pins. Nobody has **played** a game with a pin in it. The extent problem is untouched
(Wembley Stadium for the City of London at 13.7 km; Aachen Cathedral for Vaals at 4.8 km **across a
national border**, pointing a guesser at Germany when the answer is the Netherlands). The `alt=` gate
and the `@600` run remain queued. Next: [`session-89-kickoff`](../../plans/archive/session-89-kickoff.md).
