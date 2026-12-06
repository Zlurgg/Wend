# S100 kickoff — the upper-rung fetch, and a clue-only batch to build it against. Paste this to start.

> **S99 answered its own question with a negative result, and this session is what the answer earns.**
> The country rung speaks (3 served, 0 leaks reached a player) and **the clue works once in three**.
> The two failures invent everything in them and **open with the same sentence**; the clue that works
> got there because the language arrived *with* something else. ⇒ **one bare fed fact is not
> material.**
>
> **The job, stated properly (user, S99 close): tell the player something that identifies the country
> — or the region — WITHOUT naming it.** Not "feed it the national dish"; S76's Test 1 used language +
> dish and carrying that forward as *the* recipe narrows the question wrongly. §2 probes the channels
> and finds the selection rule was already written at S99 — **the share-count** — and generalises to
> every one of them.
> Read: [`session-99/README`](../../test-results/session-99/README.md) ·
> session: [`session-99`](../../dev-logs/sessions/session-99-the-prune-and-the-country-clue.md).

---

## The order

**Step 0 first, and it is the reason this session is cheap: build the CLUE-ONLY batch** (user, S99
close). Then the fetch, then the prompts, then read them with it.

1. **A clue-only batch mode** — generate clues at COUNTRY and REGION for N anchors, **no opener, no
   town clues**. Measured below at roughly **4× faster**, and it is what makes iterating on new
   material affordable.
2. **The two fetches** — country and region material from **several channels**, one cache, one
   character floor. Channels admitted by share-count, not by taste.
3. **The two prompts** — separate flows per altitude, hinting at the unit without naming it.
4. **The read**, then the fixes S99's read handed over.

**Both tiers together (user).** They share one fetch and one cache; building them apart builds it
twice. The region rung exists in **36 of 80 recorded games (45%)**, so it is not a corner case.

---

## 1. The clue-only batch — do this first

**The point is iteration speed on a surface with no baseline.** Measured on S99's eleven games, CPU
emulator:

| | median | per game |
|---|---|---|
| opener generation | **112 s** | ×1 |
| clue generation | **41 s** | ×up to 4 |
| **whole game, wall clock** | **340 s** | 60 min for 11 games |

A clue-only upper-rung game is **one country generation plus ~0.45 of a region one**, ≈ **60–90 s**
including fetches — call it **4× faster**, and more once you stop paying for the town's three.

**It is possible because of an architectural fact worth stating out loud: the upper rungs do not
depend on the opener.** `buildCountryCluePool` reads `PlaceContext` only; the town pool subtracts what
the opener *named* and therefore cannot be built without it. So this batch mode is available at the
upper rungs and would **not** be available at the town rung — do not generalise it there later
without re-checking that.

**What it must still do, or the read is not comparable:**

- **Resolve the chain exactly as a game does** — the answer geocode plus the coarse country lookup.
  The forbidden set is `forbiddenAtOrBelow(chain, rungIndex, ctx)`, and a chain built any other way
  changes what is forbidden ([[feedback-verify-the-control-is-held]]).
- **Generate for every rung in the chain**, not only the ones a player would reach. There are no
  guesses here, so rung progression does not apply — and generating all of them is *better* coverage
  than a game gives.
- **Write the same records** — `clue_reveals` with `fed_items`, `named`, `leaked`, `attempts`,
  `text`. `read_ladder.py` already groups by rung; a new record shape would need a new reader.

**What it deliberately cannot answer, and must not be read as answering:**

- **Does the clue read differently from the OPENER.** S98b's carried finding is *the clue reads
  exactly like the opener*, and S99's two failures are generic scene-setting — which is also what a
  bad opener does. With no opener in the batch there is nothing to compare against in-run. Compare
  against the **S99 openers on record** instead, and say so in the read.
- **Does it help a PLAYER.** This is a generation read, the S76 Test-1 shape. The ladder read comes
  after, as a normal batch. **Cheapest gate first**, then the real thing.

---

## 2. The two fetches

**Both altitudes were shown to have real clues in them at S76 (Test 1, zero leaks) — the country on
language + dish, the region on a stripped parent article, and *the region hinge answered YES*.** So
the question is not whether material exists but **which channels supply it safely**, which §2's probe
below answers. The plumbing already exists: `fetchWikitext`, `parseWikitext`, `searchArticleTitle`.

### Which UNIT comes from the rung; which TITLE may need the `IsPartOf` walk

Two separate questions, and the region probe below shows they have different answers.

**Which unit to describe: the rung's, always.** The rungs are built from **Nominatim** (country code
and admin-1) and **the win is scored on those**, so a clue narrowing toward a unit the player is not
being scored on is worse than no clue. The `IsPartOf` walk gives Wikivoyage's own parent chain, which
can disagree, so it must not choose the unit.

**Which article title to fetch: not necessarily the bare name.** The probe found **3 of 27 region
names resolving to a DISAMBIGUATION page** — *Washington*, *Victoria*, *New York* are each a more
famous place on Wikivoyage than the admin-1 Nominatim meant. Two ways out, and they are worth
comparing rather than assuming:

- **disambiguate by country** — Wikivoyage's own convention (*Washington (state)*, *Victoria
  (Australia)*), cheap, and it keeps the unit decision with the rung;
- **read the town article's `{{IsPartOf|…}}`** — which yields a real Wikivoyage title by construction
  and so **cannot land on a disambiguation page at all**. That is a genuine argument for the walk
  that this kickoff did not have before the probe, and it costs nothing extra because the town
  article is already fetched.

⇒ **Use the walk to resolve the TITLE, and the rung to decide the UNIT — and only accept the walk's
title when it names the rung's unit.** Where they disagree, prefer the rung and disambiguate by hand.
Either way, **verify what came back** (the character floor below does this for free) rather than
trusting that a title resolved.

### The three hazards, all measured, none speculative

- **Name-stripping degrades by centrality** ([[project-name-stripping-degrades-by-centrality]]). A
  region article is *about* the region, so its name is everywhere and stripping it fragments the
  prose — S76's California welded a fake **"Wetsuits cuisine"** out of the pieces, and every prose fix
  regressed something else. **This is the region tier's specific risk** and the reason S76 concluded
  the region tier wants **discrete facts from a structured source**, not name-stripped prose.
- **Failure tracks ARTICLE SIZE, not altitude** (S80). Alberta Rockies at 609 chars produced a
  car-park; Buckinghamshire at 1,196 produced country pubs. Use a **character floor** and **degrade to
  arrow-only** below it — an honest silence, recorded, not a retry.
- **Strip image captions at sub-continent and above; keep them at country and below** (S80 — captions
  gave Britain a confabulated *"McDonal Wales"*).

### Cache it with a long TTL

Upper-rung articles are **shared across games** — every US game wants the same *United States*
article, and 43 of 80 recorded games are `COUNTRY→TOWN`. Wikimedia 429s a burst. Bump
`PLACE_CONTEXT_CACHE_VERSION` if the resolution logic changes, for the reason every prior bump exists:
a stale entry deserialises fine and silently changes behaviour.

### The material question, ANSWERED BY A PROBE — and "the dish" was the wrong frame

**The job is not "feed it the national dish". It is: tell the player something that identifies the
country (or region) without naming it** (user, S99 close). S76's Test 1 happened to use language +
dish, and carrying that forward as *the* recipe narrowed the question wrongly. Food is one channel.

**The selection rule already exists — S99's, generalised.** `languageIsShared` asks *how many existing
states share this value*, and that same count decides **any** typed attribute. Probed over every
existing sovereign state:

| channel | values | **resolve one country** | widest values |
|---|---|---|---|
| highest point (P610) | 192 | **186** | Mont Blanc (2) |
| currency (P38) | 154 | **141** | Euro (28), USD (10), CFA franc (8) |
| official religion (P3075) | 12 | 8 | Islam (18) — but only 29 states carry it |
| plug type (P2853) | **14** | **0** | Europlug (126), Schuko (67), BS 1363 (48) |
| driving side (P1622) | **2** | **0** | right (143), left (55) |

⇒ **A channel with about one value per country is structurally a LEAK; a channel with a handful of
values across 200 countries is structurally SAFE.** Currency, highest point, capital, flag and anthem
are all the first kind — *Forint* names Hungary as surely as its demonym does. Driving side, plug
type, script and climate are the second.

**And the safe channels are individually weak but combine hard.** Left-hand drive narrows to 55
countries; left-hand drive **and** BS 1363 plugs **and** English **and** tropical is a very short list.
That intersection is how a Geoguessr player actually reasons, and it is the argument for feeding
**several** cheap facts rather than one strong one — which is also the direct answer to S99's finding
that one bare fact makes the model invent.

**Food, probed separately (37 country articles, all exist, all have an Eat section):** the article is
never the problem, **the parse is**. A naive bold/italic extraction returns real dishes for some
countries (Austria: *Wiener Schnitzel, Knödel, Tafelspitz, Apfelstrudel*; Senegal: *ceebu jen, maafe*;
Estonia: *verivorst, mulgikapsad*) and, for others, **etiquette advice** (*"fork and spoon"*, *"use
only your right hand"* — Malaysia, Singapore, Thailand, Saudi Arabia), **meal or region names**
(Spain's *desayuno/comida*, Mexico's *Northern/Central*, Australia's *Pubs/Clubs/Cafes*), or strings
**carrying the demonym** (*modern German cuisine*, *northern Vietnamese*, *mainland Chinese cuisines*)
which the leak rail would refuse. Wikidata's dish list (`P31/P279* → food`, `P495 → country`) is
cleaner and typed — Hungary: *lángos, fisherman's soup, paprikash*; Senegal: *thieboudienne, yassa,
maafe* — but thins out fast (Laos 4, Palau 3, and Palau's only entry is *Fruit Bat Soup*).

**So the material design is: assemble a per-rung fact set from several channels, each admitted by the
share-count rule, and degrade gracefully as channels run dry** — rather than depend on any one of
them. The etiquette lines the food parse kept returning as junk are, notably, a *good* channel in
their own right: *"use only your right hand"* narrows without naming.

### And the REGION, probed the same way — it is the harder of the two

Probed on the **27 admin-1 rungs the corpus has actually built**, not on names chosen for the probe.

**The article is usually there and the failures are all detectable.** 26 of 27 exist; **22 of 27 (81%)
clear a 1,500-character Understand+Eat+Talk floor**. The five that fail:

| failure | which | what it looks like |
|---|---|---|
| **DISAMBIGUATION page** | **New York, Victoria, Washington** | 344–3,953 chars, **0 Understand, 0 Eat, 0 Talk** |
| missing | Neuquén | no article |
| too thin | Novgorod Oblast | 2,930 total, 665 Understand, **1 char of Eat** |

⇒ **Resolving a region article by its bare name is unsafe, and the corpus contains three live cases.**
Nominatim hands back *Washington*, *Victoria*, *New York* — each of which is a different, more famous
place on Wikivoyage. Disambiguate with the country (Wikivoyage's own convention: *Washington (state)*,
*Victoria (Australia)*, *New York (state)*), and verify what came back rather than trusting the title.

**The good news is that one guard catches both failure modes.** S80 asked for a character floor
because failure tracks article size; a disambiguation page has **zero** Understand/Eat/Talk, so the
same floor rejects it without needing a separate disambiguation test. One check, two failures — and
the honest degrade below it is arrow-only, recorded.

**The typed channels are thinner here than at country level**, and they sort the same way (admin-1
units of the seven countries big enough to earn a region rung):

| channel | values | **resolve one region** | widest |
|---|---|---|---|
| capital (P36) | 253 | **243** | Boa Vista (3) |
| highest point (P610) | 238 | **230** | Mount Elbrus (2) |
| shares border (P47) | 456 | 170 | Ontario (10) |
| body of water (P206) | 139 | 109 | **Pacific (20), Atlantic (17)**, Mississippi (9) |
| timezone (P421) | 105 | 57 | **Moscow Time (47), UTC−03:00 (44)** |

Capital, highest point and neighbours are the near-unique kind — naming them names the region. Only
**timezone** and **ocean-scale** water bodies are structurally safe, and both are weak on their own.

⇒ **The region rung leans on PROSE where the country rung can lean on typed facts** — which is
precisely where the name-stripping hazard lives (S76's California *"Wetsuits cuisine"*), and it is why
this tier is the harder of the two despite being the one S76 called *answered*. Its best channel is
**Talk / dialect**, present in about 15 of the 22 usable articles (Quebec 7,402 chars, Macau 3,021,
Illinois 2,923) — regional speech identifies without naming, and it is the region's analogue of the
country's language.

**What still needs probing in-session:**

## 3. The two prompts

One task per altitude, as at S99 — a separate flow, not one task with the unit substituted in. Carry
forward from the S99 build, which the read did not fault:

- the **grounding rail** and **"Then stop"** stay byte-identical across rungs (S76 measured them at
  all three altitudes);
- the **heading matches the task** — S99's review caught *"Things you saw and did today"* sitting one
  line above a task that deliberately drops it;
- **"Never write the name of the country / the region"**, scoped by `forbiddenAtOrBelow`.

**And the thing to design against, because it is now measured:** with one fed noun the model produced
**113-word** clues against the town's 59, filling what it was not given with invention. More material
should make them *shorter*, not longer. If it does not, the length problem is not material after all
and that is a finding.

---

## 4. What S99's read handed over — fix these, cheapest first

- **The grounding gate is wrong at this rung, structurally.** St. Christoph's clue *uses* German
  (*"Guten Morgen"*) and never writes the word, so `named = 0` and the retry fired. At an altitude
  where naming the unit is forbidden and the fed item is a language, **demonstrating it is more
  natural than naming it**. ⇒ **fix the gate before tightening anything**, or every improvement will
  be scored by an instrument that rejects the clue that worked.
- **`labelAndFirstClaim` takes the FIRST P37 statement, not the principal language.** Quebec City was
  fed *English*; Brazil gets *Brazilian Sign Language*, Australia *Australian English*. This already
  steers the opener, so it is not only a clue problem.
- **The inline degrade still has S97's sticky head** — the partition governs the pre-generated path
  only, so a re-deal served `Highest place on the Arlberg pass` twice.
- **A country rung can be named one country and scored as another.** Virgin Gorda: name from Wikidata
  P17 (`United Kingdom`), match key from Nominatim (`vg`), and Britain's **242,495 km²** scaling the
  bands and bullseye for a 21 km² island. It played **0 guesses**.
- **`📍 Here?` has no record field**, so the no-address/lookup-failed split the code makes cannot be
  computed off a batch. Two lines.
- **`CLOSE_S99_LENGTH`** is built and unrun — flip the `CLOSE` constant when a batch has room.

---

## Pre-registered read

| check | S99 | S100 must |
|---|---|---|
| **clues served at COUNTRY** | 3/11, pool in 4 | **most games** — an article does not depend on a shared language, so coverage should stop being 36% |
| **clues served at REGION** | **0** (empty pool by design) | served wherever the rung exists (**45%** of games) and the article clears the floor |
| **leaks reaching a player** | 0 | **0** — the hard invariant, at both new altitudes |
| **grounded** | 1/3 at COUNTRY | **up** — and read by hand too, because the gate is the thing being fixed |
| **generic scene-setting** | **2 of 3** | **down** — the specific failure this session exists to fix |
| **clue words** | median **113** at COUNTRY | **down toward the town's 59.** More material making them *longer* refutes the material hypothesis |
| **the same opening sentence** | 2 of 3 | gone |
| town rung + opener | 22 served, 1 leak | **untouched** — this session must not move them |

**The trap to pre-register against:** a region article that fragments under name-stripping produces
*confident nonsense*, not silence — S76's "Wetsuits cuisine" read as a fact. So the read must include
**a hand check for invented compounds**, which no counter will catch.

---

## Do not re-litigate

`ITINERARY_ATTEMPTS = 1` / `VERDICT_ATTEMPTS = 1` / `CLUE_GENERATIONS_MAX = 2` — best-of-N is a ranker
and we only gate failure · the opener prompt's naming and voice (S92) · **dedup by OUTPUT at the
opener↔clue boundary** (S57; S99 costed the alternative — an up-front partition takes **60% of
everything the opener names** and leaves 7 of 10 games with no pin it used) · **the shared-language
rule and its ≥3-state threshold** (S99, measured; the two-state cases are Korean and Japanese) · the
camera and the clamp · point-in-polygon (Track-B) · **no continent rung** — S80 measured it failing
both with captions (confidently wrong) and without (stereotype mush) · the ladder batch is always a
fresh random draw.

## After this

**S101** the image channel · **S102** the end-to-end read · **S103** Track-B. The live table is in
[`session-93-the-clue-surface`](../session-93-the-clue-surface.md).
