# Session 87 — the ranker was the unknown, not the filter

**Host-side only. No device, no model runs, no Kotlin.** Everything measured against Wikidata's geo
index and the Wikimedia pageviews API, on the 20 cached anchors (S83 + S84 arm A) plus a fresh draw
of 10. Three new off-repo instruments: `wikidata_rank.py`, `rank_roots.py`, `near_pin.py`.

Plan: [`session-87-near-pin-fetch`](../../plans/archive/session-87-near-pin-fetch.md). Results (gitignored,
local): `docs/test-results/session-87/`.

## Headline — the plan named one unknown and it was the wrong one

[`session-87-near-pin-fetch`](../../plans/archive/session-87-near-pin-fetch.md) said: *"Its one real unknown
is the **type filter** — settle it host-side on the 20 cached anchors before writing Kotlin."* Four
assumptions went in. **Three came out overturned, and the type filter was not among the important
ones.**

| plan said | measured |
|---|---|
| rank on **sitelinks** | **REVERSED** — sitelinks is backwards on real data |
| type-filter by **inclusion** at a high ontology node — *the one real unknown* | the wrong question; both list shapes fail, choose on **output** |
| **band, don't maximise** | **REJECTED** — neither a floor nor a ceiling earns its keep |
| exclude the anchor's admin chain | held, and **extended** — pins *named after* the answer leak too |

The ranker — assumed by the plan, never scheduled for testing — is what changed everything
downstream, including every number the band was cut from.

## 1. Sitelinks is backwards, and bots are why

S85 adopted sitelink count as the fame measure. Around **Saintes**, eight tiny communes sit at the
top of the pool at **35–39 sitelinks each** and pull **20–37 views a month**; the **Arch of
Germanicus** — a first-century Roman arch on the riverbank, and the one thing a visitor photographs —
sits at **14 sitelinks** and pulls **190**. Saintes Cathedral: 13 sitelinks, 154 views.

The cause is structural, not incidental: bots mass-created French commune and US township articles
across dozens of wikis, so **sitelinks measures editorial coverage, not recognition**. The `fr`
column rules out an Anglophone artefact (landmarks 508/431 against communes at 85–291), and the
pattern recurs at Clarence NY.

Under sitelinks, Saintes' near-pin is **Chermignac**. Under pageviews it is a Roman triumphal arch.
Elsewhere: October Mountain's best pin is **Alice's Restaurant** (7 sl, 9,727 pv), which sitelinks
ranks below Tanglewood (17 sl, 2,874 pv).

**Sitelinks survives only as a retrieval arm** — the sole fame proxy expressible in SPARQL, since
pageviews live in a different Wikimedia service. Never as the score.

### The title trap, which nearly reversed the finding

A first probe scored `Warner Bros. Studios, Leavesden` at **165 views/month** — dead last of nineteen
candidates, below Croxley Green — and that single number was written up as the decisive case
*against* pageviews. It is the Wikidata **label**, with a comma. The article is `Warner Bros. Studios
Leavesden`, no comma: **5,555 views**.

A label/title mismatch does not error. It silently returns some other article's traffic. **Every
pageview lookup must resolve through the item's enwiki sitelink title.** The failure is quiet, hits a
minority of candidates, and fabricated a counterexample convincing enough to have changed the design.

Redirect-summing was tested as the fix and **rejected**: 1.0–1.1× lift across every candidate, ~30
extra API calls each. Search engines and Wikipedia's own search resolve to the canonical title before
the view is logged, so redirects carry almost no traffic.

## 2. Neither sort covers the disc — the pool must be a union

Both single-sort pools were measured, and both fail in opposite directions:

- **`DESC(?sl) LIMIT 60`** (S85's): Abbots Langley returned exactly 60 rows, so the cap bit and the
  **Studio Tour** (`Q27924395`, 12 sl, 3,768 pv, coordinates present) fell below the cut. It
  truncates on the metric under test, which decides the test.
- **`?dist LIMIT 120`** (the first fix): collapses the disc for dense anchors. **Paris/10th reached
  0.5 km of the intended 15**; San Francisco 0.7, Hanoi 1.4, Munich 1.8, Newcastle 2.5. Abbots
  Langley's top pin became the **M10 motorway**, because St Albans, Watford and Leavesden were all
  outside 4.6 km. **The cap bound on 19 of 20 anchors.**

**Union of nearest-N ∪ most-linked-M**, merged by QID. Every anchor then reaches 14.2–15.0 km; the
second arm adds +94 candidates at Abbots Langley, +99 at Paris and Munich. One extra query per anchor.

## 3. The sitelink floor was discarding the best tier

`sl >= 5` removed on the evidence of what sat beneath it: **Hanoi Train Street** (4 sl, 5,356 pv),
Mitchell Brothers O'Farrell Theatre (3, 3,011), Orpheum Theatre (3, 1,072), Glide Memorial Church
(3, 996), **Karaweik** — Yangon's royal barge — (3, 592), Kings Langley Palace (3, 630).

The floor can only come off because something else removes the noise beside them (`Real World:
Ex-Plosion`, `Krispy Krunchy Chicken` sit in the same band).

## 4. The type filter — chosen on output after two failed list shapes

Six variants scored against 35 hand-written *must live* / 39 *must die* sentinels. Inclusion at place
roots (variant **D** — architectural structure · landform · body of water · park · protected area ·
archaeological site · monument · tourist attraction · museum) scored **32/34 live · 39/39 die**.

The blanket hybrid — keep place-rooted items, rescue the unclassified unless hard-excluded — scored
*worse*: 34/34 live but only 30/39 die, admitting Max Planck Society, Osborne 1, Mrs. Doubtfire,
*French the language* and three historical empires. None is removable downstream: all have high
traffic at short distance.

Two roots the sentinels earned honestly: **`body of water` (Q15324)**, because a river is
`watercourse → body of water` and never passes through `landform` (variant A dropped the Komoé and
the Hunter); and **`occurrence` (Q1190554), never `event` (Q1656682)** — that wrong root is precisely
why battles, air crashes and terror attacks survived S85's exclusion filter while Shwedagon Pagoda
was dropped via `work`.

### The root search over-fit, and the failure is the lesson

`rank_roots.py` enumerated the real ancestors of the pins D drops and greedily selected roots that
rescued something while admitting nothing. It selected three, of which **two are unusable**:

- **`artificial physical object` (Q8205328)** — roughly *any human-made thing*. It passed "admits
  zero" only because the 39-item die list contained no manufactured objects. Effect on the live pool:
  Abbots Langley's top pin became the **Bakerloo line**, a tube line 13.8 km away that does not serve
  Abbots Langley.
- **`megacity`** — selected because a sentinel QID was wrong: **`Q1861` is Bangkok**, not Bogyoke Aung
  San Stadium.

**A search scored against a list its author wrote can only confirm that author's priors.** Recorded
as [[feedback-watch-creeping-curation]].

### The reframe that settled it (user)

> *"we are trying to be too exact — a user is very unlikely to get Abbots Langley unless they happen
> to have local knowledge. They can get UK and London though… the model most likely won't use the
> clues how you expect as it has different training data to your own."*

The filter was enforcing **geometric truth** (is this a point Pip could stand at?) where the game is
scored on **regional evocativeness**. Judged at the resolution the player actually plays at, *Mrs.
Doubtfire* is a fine nudge toward San Francisco — and it was on the must-die list.

That argued for a minimal exclusion-only filter, which was adopted — **and then actually run, which
reversed it again.** It returns **`French` for Paris/10th** (a language, and a country leak),
**`Pinterest`** for San Francisco and the **Bakerloo line** for Abbots Langley, where D returns
**Notre-Dame**, the **Golden Gate Bridge** and **St Albans Cathedral**. 13/20 anchors get the same
pin either way; of the 7 that differ **D wins 4 decisively** and loses one good pin (Alice's
Restaurant). D's two sentinel misses do not bind at the top-pin level.

**Adopted: variant D**, chosen on the pins it returns rather than on sentinels, and **not tuned
further**.

## 5. The band is rejected

Top-pin traffic across 29 anchors: **min 21 · p25 2,166 · median 3,464 · p75 5,999 · max 58,752.**

**No floor.** A thin anchor's best pin *is* the low-traffic one — Arch of Germanicus 190, Komoé River
140, Twofold Bay 335. A floor deletes it rather than upgrading it; a weak pin beats no pin.

**No ceiling.** It does not make famous places harder. Paris's top six are Notre-Dame 58,752 · Arc de
Triomphe 51,215 · Louvre 48,515 · Panthéon 26,410 · Champs-Élysées 23,316 · Père Lachaise 22,596 —
any cut swaps one instantly-recognisable landmark for another. San Francisco is identical (Golden
Gate → Alcatraz → Candlestick Park). **Famous cities will be easy**, consistent with the ladder's own
decision that the objective is engagement, not beating the player.

What the ranking *is* for is the **clue-reserve vs opener split** (user, this session): route the
top-N to the ladder, the remainder to the opener. Routing, not discarding.

## 6. The fresh draw, and the name-leak exclusion

Ten fresh anchors ([[feedback-fresh-anchors-each-pass]]): Bagan, Tunis, Mungo NP, Stevenage, Markham,
Baltimore/South, Beowa NP, Ștefănești, Pittsfield, Zhuhai — **9 unseen** (Zhuhai repeats).

**The pipeline generalises**: Ananda Temple at 0.5 km for Bagan, Lake Mungo, Francis Scott Key
Bridge, Tanglewood, Pitești prison. No collapse on unseen places.

It also exposed a systematic defect the cached set only hinted at: **3 of 10 top pins were airports**,
and airports carry the name of the city they serve — **Tunis–Carthage International Airport** beat
Carthage itself.

**Across both draws, 8 of 29 top pins contain their own anchor's name**, ~6 genuinely
(Tunis–Carthage, Newcastle International Sports Centre, Yeongdong Station, Notre-Dame de Paris, Monte
Erice, Rinjani). **Rule adopted:** strip generic type-nouns from the anchor label, reject candidates
containing a remaining distinctive token. The strip is required — without it "Fox Glacier" rejects
"Franz Josef Glacier" over the shared word *Glacier*.

This is the admin-chain rule ("a pin that is the answer is not a pin") by a second route, and it
selects among **retrieved candidates** rather than redacting fetched text — the distinction from the
S58 strip that [[feedback-ai-driven-choices]] reverted.

**Its cost is larger than "free", and is recorded as such.** Every anchor keeps a pin; four keep a
worse one:

| anchor | dropped | fell back to |
|---|---|---|
| Erice | Monte Erice (326) | Stadio Polisportivo Provinciale (189) |
| Newcastle (NSW) | Newcastle Int'l Sports Centre (2,166) | John Hunter Hospital (898, 3 sl) |
| Mount Rinjani | Rinjani (5,001) | Lake Segara Anak (722) |
| Miyoshi/Iya Valley | Iya Valley (642) | Chiiori (160, 2 sl) |

Paris's eligible pool also collapses **130 → 15**, since a city's name appears in many nearby labels.
The pin is unaffected, but the *pool the clue ladder draws from* is much thinner for city anchors.
Whether the trade is right at the weak end is a judgement, not a measurement.

## The settled pipeline

Union pool (nearest-100 ∪ most-linked-100) → **variant D** allow-list → admin/settlement exclusion →
**name-leak exclusion** → rank by **pageviews via the enwiki sitelink title**. No floor, no band.
Reference implementation: `near_pin.py` (off-repo) — the Kotlin mirrors it.

Sample output: Shwedagon Pagoda (0.2 km), Ananda Temple (0.5 km), Ho Chi Minh Mausoleum, Golden Gate
Bridge, Allianz Arena, Arch of Germanicus, St Albans Cathedral, Lake Mungo, Francis Scott Key Bridge.

Weak and left weak: Yeongdong → Hwanggan Station (18 pv), Miyoshi → Chiiori (160 pv), Newcastle → a
hospital. **Thin anchors have thin pins and no filter fixes that.**

## Method note — the pattern was proposing before measuring

Every reversal this session came from running the thing rather than reasoning about it, and **two of
the three came from the user's pushback rather than from my own checking**: the pageviews alternative
was the user's suggestion, and *"I don't think we actually did a run to check the final form we
decided on"* caught a filter that had been agreed, written up and committed on the strength of a
**different configuration's output** — the same control failure as
[[feedback-verify-the-control-is-held]], one session after it was named.

The cheap corrective is already available and was used repeatedly once adopted: the pool JSON is
cached, so testing a filter variant costs no API calls at all. **Run the configuration you are about
to adopt, on the output you are about to ship.**

## Not done

- **No Kotlin.** The build is specified but unwritten.
- **No device read.** The pin has never been fed to Bonsai; whether the model *uses* it is unmeasured,
  and that was the plan's second half.
- **The extent problem is untouched** — Macau International Airport for Zhuhai (13.1 km, across a
  border) and London Luton for Stevenage survive every rule, because a point coordinate cannot say
  whether Pip could plausibly have been there. Goes to the **model-ranker A/B**, which this session
  moved from optional to the natural next step.
- **The `alt=` script gate** and the **`@600` ceiling run** — still carried, neither started.
