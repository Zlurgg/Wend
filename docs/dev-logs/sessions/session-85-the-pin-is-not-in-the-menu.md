# Session 85 — the pin is not in the menu

> Plan: [`session-85-resolvable-and-readable`](../../plans/archive/session-85-resolvable-and-readable.md).
> **Host-side only, no device, no model runs.** Everything below is measured on records already
> pulled (S83 + S84, 90 candidates over 20 anchors) and on two live Wikidata passes. Instruments are
> off-repo in `~/StudioProjects/quant-spike/`: `repick.py`, `wikidata_coverage.py`, `wikidata_near.py`.

## The headline

**The resolvable pin exists for every anchor we have ever tested — it is just never in the menu we
feed.** Of the listings actually fed to the model, **22% resolve to a Wikidata item** (85/388). Of
the anchors, **20/20** have a resolvable entity within 15 km. Those two numbers are the session:
no re-ranking of the menu can guarantee a pin, because most menus contain none; and no new fetch is
needed to *find* one, because the geo index has it and we have never asked.

The clean case is Yangon. The menu of 18 held `Ferris Wheel`, `7 Joint Bar`, `Barbecue food stalls`.
**Shwedagon Pagoda — 200 m away, 54 sitelinks — was not on it.**

| anchor | what we fed | within 8 km, never fetched |
|---|---|---|
| Yangon | Ferris Wheel, 7 Joint Bar, barbecue stalls | **Shwedagon Pagoda** — 0.2 km, 54 sl |
| Abbots Langley | Tesco Express, Budgens, Spar, Domino's Pizza | **Warner Bros. Studios, Leavesden** — 1.4 km, 23 sl |
| Mount Rinjani | 12 trek-organiser businesses | Lake Segara Anak · the 1257 Samalas eruption |
| Amed | 20 dive shops | Pura Penataran Agung Lempuyang — 6.4 km |

## Measurement 1 — every leak we have ever counted is a term we handed over

Provenance of all 22 leak flags across the 90 recorded candidates, classified against the exact
message each was generated from (`repick.py` §1):

| provenance | flags |
|---|---|
| in a handed listing name (+ description / typed field) | 10 |
| in a fed description only | 7 |
| in a handed name + fed description | 4 |
| in the prompt's own steering rail | 2 |
| **reached from recall** | **0** |

**Zero bare-town-name recall leaks in 90 candidates.** `detectLeak` strips handed names
*positionally*, so the moment the model re-uses a fed word in a new sentence — `the MVG Museum in
Munich`, where `Munich` came from `TSV 1860 Munich` and from the MVG description — it flags. The two
apparent exceptions are `French` on Paris, supplied by the rail that forbids it: *"Signs here are in
French… never name the language."*

This matters because `clean` sits at the **top** of the pick key: we have been hard-gating candidates
on exposure we caused. It also re-reads S84's noise-floor headline — the `leaks 1/30 → 7/30` swing is
fed-exposure tracking anchor composition, which is what S84 concluded ("composition, not chance") now
with the mechanism named.

**The rail question the user raised, answered as far as records can.** The prompt carries two rails:
`Never write "Germany" or the town name` and `Signs here are in German… never name the language`.
The second is in direct contradiction with the plan's §5, which wants native script *because*
recognising it puts a casual player in the right country — precisely the reason the rail forbids it.
Its visible cost here is Grand-Bassam's *"the old French governor's palace"*, architecture rather
than a language claim, taken from the fed description, failing the `clean` gate. Whether the rail
also *suppresses* material cannot be read off records — it needs a rail-off arm on the device.

## Measurement 2 — narrowing the leak gate barely moves selection

Offline re-pick over the same 90 candidates, comparing the shipped key against one where only a
**recalled** term gates:

| | shipped | provenance-split |
|---|---|---|
| picks changed | — | **1 of 40 anchor-runs** |
| S84 arm A: attempt 0 passes | 6/10 | 7/10 |
| S84 arm A: best-of-3 passes | 7/10 | 8/10 |
| S83: attempt 0 / best-of-3 | 16/20 · 19/20 | 16/20 · 19/20 |

So plan item (c) is real but **small**, and it is not what discarded the better openers S84 found:
those lose on naming count or termination, not on the leak rail. Selection rests entirely on the
naming term — which is why the fame signal had to be measured before anything was built.

Retry economics, unchanged by the split: attempt 0 passes **22/30 games**, retry-on-failure reaches
best-of-3's pass rate at ~1.35–1.7 attempts. Nothing here argues for selection-on-quality.

## Measurement 3 — how the model names things (474→1,986 pairs)

- **When it names something it writes the full proper name 83% of the time** (269/324 mentions).
  "Full placenames" is therefore not a *shortening* problem — it is a selection problem.
- **But long names are avoided**, monotonically above three words: 1–3 words 16–21%, 4 words 13.7%,
  5 words 14.7%, 6 words 9.0%, **7+ words 0/8**.
- **Signals it already leans on:** a listing carrying a `wikidata` id is named **23.4%** vs 14.7%
  without (1,986 pairs — replicates S84's direction on 4× the sample). A `description` present
  16.7% vs 14.5%.
- **`alt` present → named 13.7%, *less* than without (17.2%)** — worth knowing before building on it.
- **`alt` coverage is better than the plan assumed: 173/662 listings (26%), 96 of them non-Latin** —
  `황간 호두 판매소`, `松尾川温泉`, `Bảo tàng Dân tộc học Việt Nam`, `Bosco Sacro di Erice`. The `alt=`
  gate still has to run; this only says the material is there. Note `Bosco Sacro di Erice` also shows
  `alt` carrying the town name, i.e. it is a leak vector in Latin script and an invisible one in
  Thai or Korean.

## Measurement 4 — §1: Wikidata coverage of the fed menus (the gate)

Search accepts a hit only within 2 km of the listing's own coordinate, which is what makes it a
measurement rather than a name-collision count.

- **85/388 listings resolve = 22%** — on-listing `wikidata` 64 (16%), search adds 21.
- **The radius is not the limit:** 22% at 2 km, 22% at 25 km. **200 of 227 unresolved listings have
  no coordinate-bearing hit at any distance.** They are not in Wikidata.
- **Fame of what does resolve is low:** median 3 sitelinks, p75 8, p90 14, max 38. Only **35/388
  (9%)** sit in a 5–60 band, and **8 of 20 anchors have nothing in band at all**.
- **Four anchors resolve 0%** (Abbots Langley 0/14, Amed 0/26, Mount Rinjani 0/23, plus Clarence 1/26
  and Yeongdong 1/25) — the thin places, exactly where the guarantee was most needed.

**What the coordinate filter saved us from is itself a finding.** Abbots Langley's menu contains
`Spar`. Name-and-fame ranking resolves that to the Dutch retail multinational, **37 sitelinks** — it
would have been that menu's guaranteed "most resolvable pin". The coordinate check rejects it.

⇒ **the plan's §2 cannot be built as specified.** No ranking policy manufactures a pin from a menu of
Tesco Express, Budgens and two play areas.

## Measurement 5 — §1b: the pins are next door

Inverting the question — not "is this listing in Wikidata" but "is anything resolvable near where Pip
is" — over the same 20 anchors, 15 km, ≥5 sitelinks:

- **20/20 anchors return hits; 20/20 have at least two items at ≥10 sitelinks.** Even the thinnest
  (Amed, Miyoshi, Yeongdong) have one or two.
- **Yangon's working pin argues the scale is right and the source is wrong.** `Bahadur Shah Zafar
  Grave` — the pin the guesser-eval resolved Yangon from — carries **2 sitelinks**, below any
  sensible band, because it resolves through the *person* it references. Shwedagon, 200 m away,
  carries 54. Fame-of-the-listing was never going to find the first; the geo query finds the second.

Two constraints the data itself imposed on any fetch built from this:

1. **Exclude the anchor and its administrative parents.** In **13 of 20** anchors the most-linked
   thing within 15 km *is the answer* (Saintes 73, Erice 69, Newcastle 99, Yangon 149, Paris 365).
2. **Filter by type, and do it by inclusion, not exclusion.** The geo index tags far more than
   places: Paris/10th's nearest high-fame hits are the November 2015 attacks (101), the Paris
   Agreement (87) and the 2024 Olympics; San Francisco's is the **Osborne 1 computer**, tagged where
   it was designed. **Exclusion by superclass fails on Wikidata's class graph, measured:
   Shwedagon Pagoda is excluded via `work`** (Buddhist temple inherits from it — architecture is a
   creative work in that ontology), while battles and air crashes survive, because Wikidata's event
   root is `occurrence` (Q1190554), not `event` (Q1656682). An inclusion test at a high node
   (geographic entity / architectural structure / natural feature) is the next short experiment.

## What this changes

**The pin becomes a FETCH, not a re-ranking** — a `get(category, anchor)` call in the S78 data-layer
shape, retrieved and never hand-authored ([[feedback-ai-driven-choices]]). Difficulty stays a dial on
retrieved data, which is where S76–S79 kept independently concluding the levers live; the dial is
just cut from a different source than the plan assumed.

**Rank on retrieved fame, filter on distance** (user, this session). Sitelink count is a
recognisability proxy that maps onto S84's guesser tiers directly — Shwedagon 54 (casual-resolvable)
against the grave's 2 (expert-only) is the tier spread the pilot found by hand. **Distance is a
filter — could Pip have stood there — never the sort key**, which the Paris and San Francisco hits
prove.

**The model-ranker question stays open and is now cheap to settle.** The plan pre-rejected a second
model pass on the argument that picking a clue is a fame judgement and 1-bit recall is the failure
mode. That is inference; a ranking call is ~30 names in and an ordering out, nothing like the
1,276-token opener prefill. It needs the retrieved ranker first, as the baseline it has to beat.

## Measurement 6 — the rails against the data they police (the rail audit gets its evidence)

Asked at session end: does anything in the prompts contradict the goal? Two answers are
**measured on the fed corpus** (331 listings, 17 anchors), and they are the same finding twice.

- **18% of fed descriptions contain a banned town phrase.**
- **10% contain a banned judgement word** (`amazing`, `best`, `lovely`, …).

The message says *"Stay to what you were given"* and *"Do not invent anything else"*, then bans the
town name and bans judging. For roughly a quarter of what we hand over, those instructions cannot all
be obeyed: the model can quote it and break a rule, **paraphrase it and lose the pin**, or drop the
stop. Paraphrase is the measured failure mode, and dropping is a large part of the 19% naming rate.

**Paris/10th is this in miniature, and it explains the Venice result.** Its 8-line menu — the
thinnest of the draw — carries exactly two quotable lines, and both are booby-trapped:

- `Promenade Canal St. Martin — …viewing **amazing** sunsets over the canal…`
- `Du Pain et des Idées — One of the **best** new bakeries in **Paris**.`

Both were paraphrased away. The canal became "the canal" and sent the casual guesser to **Venice**.
The bakery became a lavender croissant. **The rails did not delete the names directly** — S84 was
right that the leak rail bans only country/town/language — **they made the two richest lines
unusable as given**, and paraphrase was the model's way out.

Three more that are argument rather than measurement, each cheap to test as a single variable:

1. **We invite sign-quoting and feed no signs.** `Prompts.kt:867` says *"Signs here are in X. You may
   show the real words on signs"* while `BonsaiPrompts.kt` bans invented signage — and no sign text
   is fed at all. That is a standing invitation to invent, against an explicit rail, which is the
   residual S77 marked as "likely the 1-bit floor". **We hold the real material and discard it:
   `alt` on 26% of listings, 96 of them non-Latin.**
2. **The rails name the things they forbid.** `Prompts.kt:863`/`:867` write *"You are in France…
   Signs here are in French"* in the same message that bans both; `French` is one of only two flags
   in 90 candidates not traceable to menu material ([[feedback-prompts-instruct-not-explain]]).
3. **"Open on something other than the place name"** is ambiguous between the *town* name and a
   *venue* name. Read the second way it bans opening on the pin — the highest-value position, since
   menu lines 1–3 are named ~2× lines 7+.

**Not a contradiction, worth noting:** the naming instruction already exists with force in the system
instruction (*"Name the real places below, by their names — that is enough"*, `BonsaiPrompts.kt:38`).
Plan item (a) is therefore not "add force" but "resolve the competition" — it sits immediately above
three `never` rules.

## Not done

The `@600` ceiling run and the `alt=` script gate — both still owed, both need a device or host model
runs. The type-inclusion experiment above. The naming-instruction A/B (plan item (a)).

## Instrument notes

- `repick.py` **ports `namedInOpener` and verifies the port against the app's own recorded `named`
  count on every candidate before reporting anything**, aborting on drift. It reproduced all 90. It
  deliberately does *not* re-implement the leak detector — it partitions the app's own output, which
  is the rule `read_s83.py` set.
- The host harness `fetch_context.py` was still sending the pre-S83 User-Agent
  (`Wend/0.1 (bench; on-device AI research)`) — the non-compliant string that put S83's anchor picker
  in Wikimedia's lowest rate-limit class and 429'd it. Now carries the same contact identity as
  `WEND_USER_AGENT`.
- Coverage figures are over the **union** of listings fed across the runs at each anchor (388 unique
  over 20 anchors), not a single menu — a place-matched replay records the same menu per arm and
  counting it twice would inflate coverage with copies.
