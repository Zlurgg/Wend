# The image channel — location + activity, blurred to reveal

> **STUB.** User idea, 2026-08-21 (between S91 close and S92 start), with the gating coverage question
> measured the same day over the S89–S91 records. **The work splits in two** (user, same day): the
> **fetch + record** half touches nothing the narrator sees; the **presentation** half — blur, reveal,
> cap, ladder placement — is game structure
> ([`test-2-ladder-build`](test-2-ladder-build.md), [`bonsai-pipeline-rebase`](bonsai-pipeline-rebase.md)).
>
> This is the already-owed *"image relates to content"* Test-2 item, upgraded from a UI nicety into a
> retrieval channel — because S89 built the fetch that can serve it, which did not exist when that item
> was written.
>
> ## SCHEDULED AT LAST — S100, BOTH HALVES, ITS OWN SESSION (user, S95 close)
>
> *"After the clue rungs are built we can add them in as a separate session."* The live map is the one
> in [`session-93-the-clue-surface`](session-93-the-clue-surface.md#the-session-map--test-2s-phases-sliced-to-fit).
>
> **This supersedes the original split-by-inertness sequencing below**, which was written to let the
> fetch half ride alongside S92's prompt arms. That window closed: the fetch half was slotted for
> **S94 and dropped** on the user's instruction rather than run the session long, and S93–S95 spent
> their device time on the ladder's structure instead. Nothing was lost — the reason for splitting was
> *"don't perturb a live A/B"*, and there is no live A/B now.
>
> **Why after the clue rungs, and not before.** The images are keyed to what a clue **named**
> (see the S93 amendment below), so the clues have to exist first; and the 2–3 cap is a **budget**,
> which can only be set against a finished ladder rather than a stub. Same principle the session map
> has now been re-ordered on three times — *structure and its content in that order*.
>
> **Still read §Sequencing for the TRAP**, which is unchanged and is the only part of this doc that can
> silently break something else: the P18 lookup must be a **separate query after pin selection**, never
> an `OPTIONAL` inside `byCategory`.
>
> ### The supply re-measure: DONE S103, and the fork went the way that dissolves the cap
>
> **`tools/probe_image_supply.py` · [read](../test-results/session-103/image-supply/read.md).** 390
> recorded openers, S83–S99; the port of `namedInOpener` reproduces the app's own `pick_key.named`
> **390/390**, so this is the app's rule and not an approximation of it.
>
> | | fed pins | pins NAMED | named pins WITH a P18 image |
> |---|---|---|---|
> | median | 3 | **1** | **1** |
> | mean | 2.72 | 1.06 | **0.98** |
>
> Per-game distribution of servable images: **0: 172 · 1: 102 · 2: 76 · 3: 33 · 4: 6 · 5: 1**.
>
> ⇒ **44% of games can serve NO image at all**, and only **30% could serve two or more**. This is the
> branch the question was asked for, in the doc's own words: *"if named supply is around 1, there is
> no cap to design."* It is around 1.
>
> **What changes.** The cap is **not the design problem — the fallback is**. *"Show 2–3 of the 6–7 you
> have"* describes 30% of games; the 5%-zero-image edge case is a **44%** common case. "Which pins get
> the image" stops being a question, because the answer is *the one that was named, if there was one*.
> The P18 hit-rate itself is fine (267/289 named QIDs, 92%, matching the 93% below) — **supply is lost
> at the NAMING step, not at Wikidata.**
>
> **The lever, if a cap is wanted back:** naming is primacy-driven (S90: 60% at menu position 1–3
> against 11% at 7+), so the way to raise named supply is where pins sit in the feed, not which pins
> are fetched. That is a change to the OPENER, which S92 declared finished — so it is a decision, not
> a tuning pass.

## S109 — THE TOWN-RUNG IMAGE, AND TWO USER DECISIONS THAT SETTLE OPEN QUESTIONS IN THIS DOC

> **Scheduled S108-close for S109.** The unit channel shipped at S108 and met a player once; this is
> the other half, and the user's two decisions below **close two of the Open questions §** rather
> than adding to them. Read this section before anything above it: the supply figure that drives the
> old design is measured on a denominator this channel no longer runs on.

### 1. The opener image STAYS (user, S108)

*"I'm happy having the 1 image in the opener — it breaks up the text that's otherwise just a wall."*

⇒ **The inversion under Open questions is REJECTED.** That entry proposed *"stop-level, low-fame,
blurred imagery in the opener; the town's lead image demoted to a late-tier clue or the reveal"* —
the town photo keeps its slot, and it keeps it for a reason the leak argument never weighed: it is
the only thing breaking up a ~400-token wall of prose. Its layout job is real and nothing else is
doing it. **Do not re-litigate.**

The criticisms of it in *"What exists today, and why it is keyed wrong"* still stand as description —
it is the most-resolving image for the place, it is identical every game, it says *town* rather than
*what Pip did* — they are simply **outweighed**, not answered.

### 2. The new imagery goes on the TOWN RUNG, blurred to reveal (user, S108)

*"we need them if we have them, with the text or on their own, for the last rung of the game getting
the town"* · *"I think the blur to reveal works well at that level."*

### 3. The supply figure this doc is designed around is for the WRONG DENOMINATOR

**`tools/probe_town_image_supply.py` · [read](../test-results/session-108/town-image/read.md).**

| keyed on | mean | median | zero |
|---|---|---|---|
| what the OPENER NAMED (S103) | 0.98 | 1 | **44%** |
| **what the TOWN CLUE was fed (S108)** | **2.45** | **2** | **20%** |

The moment the image moves from the opener to the clue, the key moves with it — and the new set is
**strictly larger for two structural reasons, not because the draw was kinder**:

- **it is not just pins.** A town clue is dealt from reserved pins, un-named fed pins **and menu
  listings**, and a `Listing` carries a `wikidata` id too. **24% of fed items are listings with a
  QID** — a quarter of the supply the pin-only measurement could not see;
- **it is what the opener did NOT name.** `dealTownCluePools` partitions *away* from what the opener
  spent, so the clue pool is the **complement** of the set S103 counted, not a subset of it.

⇒ **DECISION 1 AT THE TOP OF THIS DOC FLIPS BACK.** *"The cap is not the design problem, the fallback
is"* was right for the opener keying and is wrong here: at mean 2.45 across 79% of games the 2–3 cap
is a live budget again and the no-image path is a 20% edge case. **S103's number is not superseded —
it is still correct about the opener** — so keep both rows and keep the keying beside each.

The P18 hit rate is **92%** on either keying, so the difference is entirely in *which items are
counted*, not in Wikidata.

### 3b. THE CONNECTION IS FREE, AND IT IS THE POINT (user, S108)

*"If a clue / activity comes with an image we should use it — isn't that the kind of natural
connection between image + activity that we were looking for the model ideally to make, given for
free?"*

**Yes, and it reframes the whole channel.** Every previous cut of this doc treats the image as a
channel with its own selection problem — which pins get one, what the cap is, what the fallback is.
It is not. **The image is a PROPERTY OF A FED ITEM**, and the clue is written about fed items, so
*"does the image relate to the content"* — the original Test-2 item this doc was upgraded from —
is **satisfied by construction rather than by a rule**. No model call, no ranking, no caption, and
nothing to get wrong: the picture is of the thing the sentence is about, or there is no picture.

**What that dissolves**, all of it in §Open questions and §What the measurement decides:

- *"which pins get the image at a cap of 2–3"* — **no selection exists.** It is whatever the clue was
  dealt;
- *the cap itself* — **not needed.** The ladder serves two town clues, so the ceiling is two whatever
  the supply is (§4). Do not write a budget for a ceiling the rung already imposes;
- *"the zero-image path needs a defined behaviour"* — it already has one: **the clue is text, exactly
  as it is today.** There is nothing to design;
- *"does a blurred image read as a clue"* — still open, still a UI read (§7).

### 3c. DECIDED (user, S108): if an activity has an image, we ship it — WITH the text

*"Sounds like these would enrich the text. If an activity has an image we ship it."*

⇒ **No cap, no budget, no gate.** The image rides **with** the clue that describes the item, not
instead of it — shape (a) in §4, which costs no clue slot and cannot make the rung quieter. The only
question left is which fed item's image, and it is smaller than it first looked.

### 3c-i. FED or NAMED — and the gap is 5%, not 15

The clue is dealt `CLUE_POOL_SIZE = 2` items and the model usually writes about one of them. So
"the item the clue came with" has two readings, and they are not the same set:

| key | clues with an image | per game | zero |
|---|---|---|---|
| the clue was **FED** an item with an image | **65%** (173/266) | 1.65 | 20% |
| the clue **NAMED** an item with an image | **50%** (135/266) | 1.29 | 30% |

**The 15-point gap is two different things and only one of them is a defect**, so splitting it is
what decides the rule:

| | clues | | |
|---|---|---|---|
| **A** | 135 (**50%**) | named an item that has an image | perfect — the picture is of the sentence's own subject |
| **B** | 23 (**8%**) | named **nothing** the string test could see, but was fed an image | ⚠ **WRONG — see §3c-ii.** True only when it was fed ONE item |
| **C** | 15 (**5%**) | named the **other** fed item | **the only true mismatch** |

**B is not a failure, it is `namedInOpener` being a string test.** S99 measured exactly this at the
country rung: St. Christoph's clue *used* German — *"Guten Morgen"* — without ever writing the word
and scored `named = 0`. A town clue can describe a lake without printing its name.

⇒ **THE RULE (as first written, and CORRECTED at S109 — see §3c-ii): the named item's image; if the
clue named nothing, the fed item's.**

| rule | coverage | true mismatches |
|---|---|---|
| FED | 65% | **15** |
| NAMED | 50% | 0 |
| **NAMED, else fed-when-it-named-nothing** | **59%** | **0** |

Six points cheaper than *fed* and it can never show a photograph of the item the clue passed over.

It costs nothing to compute: `namedInOpener` already runs at the town rung for the grounding gate
(`generateRungClue`, `gateOnNaming`). It counts how many fed items the clue named and throws away
**which** — recording that is the whole change.

⇒ **Three town clues in five arrive with a picture of what they are describing, for free.** That is
the number to hold, not 2.45. *(S109 measured 59% exactly, then took some of it back — §3c-ii.)*

### 3c-ii. S109 BATCH: case B's justification was a claim about POOL SIZE, applied without restricting pool size

**`docs/test-results/session-109/town-image-batch/read.md`.** 10 games, 22 served town clues,
**13 with a picture — 59% on the nose.** Sources split pin 7 / listing 6, so `Listing.wikidata` is
carrying nearly half the channel. The keying split **10 case A / 3 case B**, and case A held: reading
all ten, nine are of the item the clue is actually about.

**Case B was 1 right and 2 wrong**, which is the row §3c-i pre-registered at zero.

| anchor | fed | picture served | the clue is about |
|---|---|---|---|
| **Erice** | salt-pan reserve + winery | the reserve | the salt pans ✓ |
| **Figueres** | Basilica + typewriter museum | **the Basilica** | *"I saw **the museum** … antique typewriters"* ✗ |
| **Oakland** | San Francisco Bay + redwood park | **the Bay** | *"the trail … **redwood trees** … a hawk"* ✗ |

**The clue names its subject with a COMMON NOUN** — *"the museum"*, *"the trail"* — so `namedInOpener`
scores 0 and the rule reads that as *"it wrote about nothing in particular"* when it means *"it wrote
about one of these without using its name"*. **Case C arriving through case B's door**, on the one
rule chosen to close it. The probe measured case B's frequency correctly and **assumed** its safety: a
check keyed on a string test inherits the string test's blindness.

**The fix, chosen by the user from three costed options: serve the unnamed case only when the pool
held ONE item.** Over 268 served town clues, 64 named nothing and **33 (52%) were fed exactly one
item** — half the branch, not an edge case — and there the argument is literally true. It is not a
tuning change; it makes the code match the sentence written to justify it, the same shape as S108
swapping P237 for a property that can fire.

**Pre-registered for the next batch: coverage 45–55%, mismatches 0.** The corpus (keeps 52% of case B)
and this batch (all three case-B rows were fed two items, so it keeps none) disagree at n=3, and that
spread is the read.

**Also carried out of this batch:** **P18 itself can be a satellite image** — `Bay Area by Sentinel-2`
for San Francisco Bay, 1 of 13. S108 disqualified satellite and locator views while enumerating the
*other* image properties, so that exclusion never covered the one we ship on. Not enumerable away
([[feedback-watch-creeping-curation]]); a counter is wanted.

### 3d. Where the supply figures come from, so the ladder is not re-litigated a fourth time

Three numbers are in circulation and they are all correct. **The supply never changed; the KEY
changed.** ~3 pins are fetched a game and 93% carry a P18 image — that is the whole pool, and every
figure below is a subset of it selected by a different rule.

| measured | keyed on | mean | zero |
|---|---|---|---|
| S89–S91 | every **fed** pin | 3.1 | 5% |
| S103 | pins the **opener named** | 0.98 | 44% |
| S108 | items a **town clue was fed** | 2.45 | 20% |
| **S108** | items a **town clue NAMED** | **1.29** | **30%** |

**There is no headroom left in Wikidata.** Enumerating *every* image-valued property on the 226 QIDs
fed to town clues — interior, aerial, panorama, banner, nighttime, locator — moves supply from
**2.45 to 2.46** and does not move the zero at all. Every other property sits on an item that already
has P18. **P18 is the whole story; do not go looking again.**

### 3e. Commons geosearch is a TOWN-level source, not an item-level one — keep it out

47% of fed items are listings with no Wikidata id, and **172 of them (70%) do carry lat/lng**, so
`list=geosearch` is available and 26 of a 40-item sample (65%) have a Commons photo within 250 m.
**It is the wrong kind of image**, exactly as §The channel predicted:

| the clue's item | what geosearch returned |
|---|---|
| KitTea Cat Lounge | `Arizmendi Bakery New Year 2012 bread.jpg` |
| Thulii Negmba Café | `AU-NSW-Brewarrina-Catholic church-2021.jpg` |
| Purcell Tower | `Bus, Burma (32945751341).jpg` |

Geosearch answers *what is near this coordinate*, not *what does this thing look like*. Paired with a
clue naming the venue it is a mismatch **we** manufactured — worse than a confabulation, because it
is on our side of the line and no rail of ours would flag it. It is a legitimate **town-level**
channel and a different piece of work; **not in S109's first cut.**

### 4. The slot economy — there are TWO clue slots at the town rung, not three

Measured at S108 off the played records and the code. A rung has `GUESSES_PER_RUNG = 3` guesses but
only **two servable clue slots**, because on the third miss `resolveGuess` runs `revealAndAdvance`
(or `endGame(OUT_OF_GUESSES)` at the last rung) **before** `serveRungClueIfDue`. At the town rung
`dealTownCluePools` deals three slices, so **one town clue is generated and never served in every
game that goes the distance** — already visible on disk as `pre-generated, never reached the player`.

That decides the cost of the user's two shapes:

| shape | slot cost | what it is |
|---|---|---|
| **(a) with the text** | **none** | the image rides on the clue that describes it |
| (b) on its own | one of two | it displaces a text clue |

**Recommend (a) as the first cut.** It cannot make the rung quieter, it needs no policy for *which*
slot, and it is the strongest form of the thing this channel is for — the picture and the words are
about the **same fed item**, so "keyed to what Pip wrote about" stops being an inference. Build (b)
as the degrade for the case where the clue's item has an image and the generation failed.

**The one code change it needs:** `RevealedClue`'s contract is currently *"exactly one of text/image
is set"* (S62), and `ChatThread.toChatItems` branches `c.image != null -> photo` **before** it looks
at text — so a clue with both would render the photo and **silently drop the words**. Both halves
have to change together.

### 5. Blur-to-reveal: ask Commons for a TINY image, do not blur on the client

The doc's §Blur-to-reveal argues the mechanic and that argument stands. The **implementation** it
implies does not, and there are two problems with `Modifier.blur()`:

- **it is API 31+, and `minSdk` is 24.** Below 31 it is a **silent no-op** — the sharp photograph
  simply renders. That is the worst available failure for this feature and no counter would catch it;
- it is client-side, which is why this doc has a *"settled, don't re-litigate"* note conceding that
  **the sharp bytes are on the device**.

**Both go away by asking Commons for the blur.** `Special:FilePath?width=40` returns an **837-byte**
JPEG; upscaled into a bubble it reads exactly as the doc's own requirement for the blurred state —
*"a heavy blur still passes biome, palette, and built-vs-wild"*. Reveal swaps the same URL to
`?width=640`. Verified at S108 on `Bouzigues, Hérault 08.jpg`: 837 B against 157 KB.

⇒ **no API-level dependency, and the sharp bytes are genuinely not on the device until the player
asks.** That is strictly stronger than the concession the doc currently makes, so **the "settled"
note in §Blur-to-reveal can be retired rather than carried.** Cost is one extra request on reveal,
which is the moment the player chose to spend.

### 6. What to build, in order

1. **`RevealedClue` carries text AND an image**, and the projection renders both. Nothing works until
   this does, and it is the change that can silently eat a clue's words.
2. **Key the image on the clue's own fed items** — first fed item with a QID that has a P18. The QID
   is already on `NearPin`; for a `Listing` it is `wikidata`, which is fetched and recorded and has
   never been read by anything.
3. **Two URLs per image**, `?width=40` and `?width=640`, blurred → tap → sharp.
4. **The 20% with nothing**: the rung serves its text clue exactly as it does today. No fallback to
   the town's lead photo — that image is already in the opener and showing it twice is not a clue.
5. **The 2–3 cap is live again** (§3), but with two servable slots it binds at **two**, so it may not
   need writing at all. Check before building a budget for a ceiling the ladder already imposes.

### 7. Its read criteria, and none of the text counters transfer — again

The same warning the unit channel needed (S98: a pre-registered check nobody can compute is not a
check). Recitation, welds, residue, misattribution and the leak scan all take a string.

| row | what it asks | computable? |
|---|---|---|
| **does the blurred state read as a clue** | or as a broken thumbnail? | **no — a UI read, and cheap** |
| **does revealing end the game** | the town rung IS the answer; this is the leak question | **no — needs a player** |
| supply on the shipping path | against the 2.45 / 20%-zero projection | yes |
| which source answered | pin QID vs listing `wikidata` — 28% / 24% predicted | yes |
| did the image match the clue | same fed item, or a picture of somewhere else? | partly — the item is on disk |
| the no-image path | did the rung degrade to text cleanly? | yes |

### 8. What S108 learned that this inherits

- **`Special:FilePath?width=` rasterises for Coil on a real device** — proven when the Australia flag
  rendered in a played game. Without the width parameter an SVG returns `image/svg+xml` and the bubble
  is empty while every text counter reports a clean pass.
- **A media property may not be a media property.** P237 was in the unit channel's degrade chain and
  is `wikibase-item` in 62 of 62 corpus cases — it could never have served an image. **Check the
  DATATYPE of any new property before building on its coverage figure**; `wdt:` tells you a value
  exists, not that it is a file.
- **An image row must leave the text reader before any counter touches it**, or it both reports a
  clean pass on a channel it cannot see and drags the text channel's denominators.

## The idea (user)

More images in the story and the clues, with **image retrieval separated from the model** — searched and
fetched on **location + activity**, never chosen or generated by the narrator. Presented **blurred, click
to reveal**, and **capped at 2–3 per run** if images turn out to be plentiful.

The user's own framing of the fork: *"depends on how often they exist — if activities always have images
we may need to not always show; if they don't, that saves us."* **Measured below: they always have
images. The cap is required.**

## What exists today, and why it is keyed wrong

Exactly **one image per game**: the *town article's* lead image, `leadImage()`
(`androidApp/src/main/kotlin/uk/co/zlurgg/harness/WikivoyageFetcher.kt:972`) via `pageimages` +
`imageinfo` for the Commons attribution → `PostcardImage` (`:361`). S68 moved it into the opener,
always shown rather than gated behind Ask-Pip (`androidApp/src/main/kotlin/uk/co/zlurgg/game/ChatThread.kt:75`);
S62 had previously folded it into the clue rotation (`GameState.kt:147`).

That is **location-only**, and specifically the worst-shaped image available:

- It is the town's own headline photograph — **the single most-resolving image that exists for that
  place**, sitting in the opener, which is the earliest and highest-altitude moment in the game.
- It is **identical every game** for a given anchor, so it carries no variety.
- It says *town*, not *what Pip did* — it is disconnected from the day the opener describes.

"Location + activity" is therefore a **correction to the keying**, not merely an increase in count.

### The S93 amendment — key on what the opener NAMED, not on pin category

**Decided at S93, recorded here at S95 close** (it had been living only in CLAUDE.md's index line, which
is not where someone building this would look).

The category is the activity, but the *pin* is not necessarily the activity **Pip actually wrote
about**. S88 measured a fed landmark being named in the opener at roughly **3× an ordinary listing**,
and S90 then showed that lift is **primacy** — so which pins get named is both knowable and skewed.
Keying the image on a pin the opener never mentioned produces a picture of somewhere Pip did not go, in
a game whose whole conceit is that Pip really went.

So the key is the **named** set — the same set the clue pool subtracts from — which is reachable now
that `OpenerInfo.nearPins` exists (S94 carry-in) and `namedInOpener` is top-level. It also composes
with the clue work rather than competing with it: the clue and the image are then two channels on the
same anchor, which is what makes S97's *"images keyed to what was named"* row and this session's cap a
single economy rather than two.

**Consequence for the cap:** supply is no longer "images available per game" (median 3, below) but
"images available **among named fed items**", which is strictly smaller and **has not been measured**.
The S94 viability-gate work established that `named` is computable off the records, so this is a
retrospective read over the S94–S95 batches, not a new run.

The leak rail on the caption already exists and is anchor-scoped: `deLeakAttribution`
(`WikivoyageFetcher.kt:1170`, applied at `:235`) redacts country / anchor label / title from the
attribution string before it is rendered (`ChatThread.kt:217`). A stop-level image inherits it unchanged.

## The channel — already fetched, already typed

**`NearPin` carries a `qid`** (`androidApp/src/main/kotlin/uk/co/zlurgg/harness/NearPin.kt:69`). S89's
per-category fetch is 8 concurrent SPARQL queries returning real Wikidata entities, one query per
category. So the image is **one `OPTIONAL { ?item wdt:P18 ?img }` in a query that already runs** — zero
new round trips, no new source, no new client.

And **the category *is* the activity**: `museum`, `landform`, `religious building`, `body of water`,
`park / protected area`, `monument`, `tourist attraction`, `archaeological site`. This satisfies S90's
standing rule — *a cell arrives with the channel that gates it, or it does not arrive*
([[project-rotate-gated-cells]]) — and it keeps the model out of the loop entirely, which is the user's
requirement. The narrator never sees, picks, or describes the image.

**Fallback if P18 is ever thin** (it is not — see below): Commons `list=geosearch` on the anchor
coordinates. Dense but junky — car parks, road signs, the same noise `prop=images` returns and that
`leadImage()` already had to route around by using `pageimages`. **P18 is curated-but-sparse;
geosearch is the opposite.** Not needed on current evidence.

## The measurement (done — this is the load-bearing part)

**216 unique pin QIDs across 152 recorded games** (S89: 32, S90: 60, S91: 60; 147 of 152 pin-bearing),
batch-queried against Wikidata for P18.

| | |
|---|---|
| pins carrying an image | **200 / 216 — 93%** |
| images available per game | **median 3, mean 3.1** |
| games with **zero** images | **7 / 152 — 5%** |
| games with **3 or more** | **91 / 152 — 60%** |
| tail | up to **7**; 6–7 images in **23 games (15%)** |

Full per-game distribution (images available, not raw pins):

| images | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 |
|---|---|---|---|---|---|---|---|---|
| games | 7 | 35 | 19 | 26 | 27 | 15 | 22 | 1 |

Coverage by category:

| category | with image | coverage |
|---|---|---|
| monument | 55 / 55 | **100%** |
| museum | 61 / 62 | 98% |
| religious building | 76 / 78 | 97% |
| park / protected area | 60 / 63 | 95% |
| archaeological site | 36 / 38 | 95% |
| body of water | 65 / 70 | 93% |
| tourist attraction | 41 / 48 | 85% |
| landform | 79 / 98 | **81%** |

`landform` is the weak row and intuitively so — a generic valley or ridge item is the kind of Wikidata
entity least likely to have a chosen representative image.

**Reproducing it.** Pins are recorded at `opener_cell.near_pins[].qid` in every `game-*.json` under
`docs/test-results/session-{89,90,91}/`. Collect the unique QIDs and run one query against
`https://query.wikidata.org/sparql` (User-Agent per [[feedback-project-contact-address]]):

```sparql
SELECT ?item ?img WHERE { VALUES ?item { wd:Q… wd:Q… } OPTIONAL { ?item wdt:P18 ?img } }
```

216 QIDs fit comfortably in one `VALUES` clause. The collection script was ad-hoc and not kept — it is
~20 lines and worth rewriting per question, per the S92 convention.

## What the measurement decides

> ⚠️ **All four of these are computed over EVERY FED PIN, and S93 keyed the channel on the pins the
> opener NAMED. S103 measured the named set and DECISION 1 INVERTED** — see the header. The numbers
> below are correct about fed pins and are now an upper bound on a channel that is keyed elsewhere;
> they are kept because they are still what the *fetch* can reach, which is what a re-keying would
> recover.

1. ~~**The cap is required.** Sparsity does not save us at 93%.~~ **REVERSED (S103):** keyed on the
   named set, mean supply is **0.98** and 44% of games have none. Sparsity is the design problem.
2. ~~**But the cap is gentle.**~~ It bites on the 30% of games with two or more, and 6–7 is not a
   population that exists once naming is applied (max observed: 5, once).
3. **The zero-image path needs a defined behaviour** — and it is **44% of games, not 5%**, so it is
   the main path rather than a fallback. Today's town lead image is the obvious occupant, which makes
   the honest description of this channel *"sometimes upgrade the town photo to a named-stop photo"*
   rather than *"a stream of images"*.
4. **Do not gate images on the S91 pin dedup.** That dedup drops the 52% of pins whose name already
   appears as a listing name — but its reasoning is a **text-channel economy** (*don't spend a fed line
   on a duplicate name*), and none of it transfers to images. A pin that is also in the menu is arguably
   the **better** image target, because it is the stop Pip most likely wrote about.
   ⚠️ *Caveat on the median: these records are largely pre-dedup. If images were wrongly gated on the
   dedup, live supply would fall well below median 3.*

## Sequencing — SUPERSEDED as a schedule, but the trap below is live

> **Both halves now land together at S100** (see the header). What follows was the original reasoning
> for splitting them — the fetch half is inert with respect to a prompt A/B, so it could have ridden
> alongside S92's arms. It didn't, and there is no live A/B to protect any more. **Kept because the
> trap and the two conditions are unchanged and still bind.**

**The fetch + record half is inert with respect to the arms.** No prompt change, no `user_message`
change, no model time — so it does not contend with S92's voice work and does not perturb an A/B.
**The presentation half is not inert**: blur, reveal, the cap and the ladder placement all change what
a playtester sees.

### The trap — do NOT put the OPTIONAL inside `byCategory`

The obvious implementation is wrong. Adding `OPTIONAL { ?item wdt:P18 ?img }` to the per-category query
(`androidApp/src/main/kotlin/uk/co/zlurgg/harness/NearPin.kt:475`) **multiplies the result rows for any
item holding more than one P18 value** — and that query ends in `LIMIT 2`, where the second row is not a
second pin but the **spare**, the replacement used when the top row is a bare QID or names the answer.
A multi-image pin could therefore silently consume the spare and **change which pin gets fed**.

That is exactly the silent-failure class S88 found five of, and it would disturb the ordering S88 spent
a session stabilising — see the `?item` tiebreak note directly above that query, where two runs minutes
apart put the same candidate inside the pool once and outside it once.

### Do it as a separate lookup after pin selection

One batched query per game, keyed on the already-resolved QIDs. Then `byCategory` is **byte-identical**
and the fed pins are **provably** unchanged rather than merely likely-unchanged.

**That property still matters at S100, for a different reason than when it was written.** The original
argument was "safe to run next to a live A/B". By S100 the ladder is built and the town clues are tuned
on a *specific* fed pin set — so a change that silently reorders which pin gets fed would invalidate the
clue read of the session before it, not an arm. The requirement is unchanged; only what it protects has
moved.

### Two conditions

1. **Land it before an arm starts, never between the two sides of one.** Both sides of every arm run on
   the same build. Otherwise it is a second variable no matter how inert it is
   ([[feedback-verify-the-control-is-held]] — S91 had to exclude an anchor over an unnoticed input
   difference).
2. **The image URL must never reach `user_message`.** Record-only. Worth a **negative-invariant unit
   test** — the shape the project's testing convention explicitly endorses
   ([[feedback-dont-unit-test-prompt-prose]]).

### Why it pays for itself

`NearPin` is `@Serializable`, so a new nullable field flows into `opener_cell.near_pins` in every record
automatically. **Every S92 batch would then record live image availability on the real pipeline, after
the S91 dedup** — which retires the caveat on decision 4 above at **no extra runs**. The 93% in the table
is retrospective and largely pre-dedup; this replaces it with the number that actually ships.

Cost is **one HTTP round trip per game** against ~2 minutes of decode. Negligible.

## Blur-to-reveal — why it is the right mechanic, beyond the UI

An image resolves **far harder than any text clue**. Everything S85–S90 settled about leaks concerns
*words we handed over*; a photograph can end a game without the player knowing anything, and reverse
image search is one long-press away.

Blur-to-reveal answers that structurally rather than by rationing:

- **It converts the image from handed to chosen** — the player opts in. That is the user's own
  *derive, don't hand* line ([[feedback-answer-leak-definition]]) applied to the strongest resolver in
  the game, and it is why this is a better answer than simply showing fewer images.
- **One asset carries two clue strengths.** A heavy blur still passes biome, palette, and
  built-vs-wild. Weak-blurred in the opener; strong on reveal down the ladder.
- **The cap becomes a budget, and a budget is an economy** — which the ladder currently lacks. Its only
  economy today is the 3-guess-per-tier reset.

**Settled, don't re-litigate:** client-side blur means the sharp bytes are on the device. The arrow
decision already accepted this class of exposure — *the objective is engagement, not beating the
player; anyone who wants to cheat can look it up.*

## Open questions

- **Which pins get the image at a cap of 2–3.** S90 proved **primacy** drives naming, so image order and
  pin order are **not independent channels** — they interact, and picking naively may move the text
  results. This is the first thing to think through, not an implementation detail. **⚠️ It may not
  survive the re-measure**: keying on named items means the selection has already been made by the
  opener, so if named supply is ~1 there is nothing left to pick.
- **Placement on the ladder.** The strong candidate is an inversion of today: **stop-level, low-fame,
  blurred imagery in the opener; the town's lead image demoted to a late-tier clue or the reveal.**
  Unmeasured.
- **Does a blurred image actually read as a clue** — i.e. does the blurred state survive as signal, or
  does it just read as a broken thumbnail? A UI read, cheap to do.
- **`landform` at 81%** — the one category where a per-game gap is likely; may want a fallback ordering.
- **Reveal cost.** Free-but-deliberate, or does revealing spend something?

## A SECOND CHANNEL — unit imagery as an upper-rung clue (user, S102 close)

> **This does not touch anything above.** The channel in the rest of this doc is *town-level pin
> imagery keyed to what the opener named*, blurred-to-reveal, capped 2–3 per run — and it keeps that
> job, enriching the openers and the clues exactly as planned. **What follows is a different channel
> with a different source, a different altitude and a different job**, and the two should not be
> merged: one enriches a text surface, the other **replaces** one.

**The idea.** At the COUNTRY and REGION rungs, serve an **image that is distinctive of the unit** —
a flag, or something else the unit alone looks like — **instead of** the text clue, some of the time.
Separate from the chat response rather than decorating it.

### Why this is stronger than it first looks

**It costs no model call, so it has none of the failure modes S100–S102 spent three sessions on.**
Every defect those batches found is a *generation* defect: confabulation (New Zealand's invented
sponge cake), welds (`the ha Road sign`, `brunchesAustralian`), recitation (11/16 lifting ≥6 words),
length blowout (134 words), the dropped negation, the scrambled statistic. **A fetched image has no
generation step, so it cannot exhibit any of them.** It also cannot be *false* — the one gate that
matters ([[project-clue-gate-principle]]) is satisfied by construction.

**And it may fill a hole that is currently empty rather than replacing something that works.** A rung
whose article is under [MIN_RUNG_SOURCE_CHARS] degrades to **arrow-only** and says nothing at all —
the S100 probe found **5 of 27** admin-1 units in that state (three disambiguation pages, one missing
article, one with 1 character of Eat). Those games get no region clue today. **An image needs no
article**, so the degrade path is the most defensible place to try this first: it is strictly better
than silence, and it competes with nothing.

### The design question, and the project already has the rule

**Is a flag a leak?** By [[feedback-answer-leak-definition]] a leak is fame that resolves the place
*without knowledge* — and recognising a flag **is** knowledge. It is the same shape as **"derive,
don't hand"** (user, S85): *the player working the answer out of a named thing IS the game; the text
stating the answer is not.* A flag is a recognisable artefact, not a stated name — the same class as
Louisiana crawfish, Grünkohl or poutine, which are settled as good clues.

⇒ **A flag is legitimate by our own rule, and it is a very HIGH-RESOLUTION clue.** For a player who
knows flags it resolves to one country, immediately. So the question is not *whether* but **where on
the rung**: almost certainly late — the third guess rather than the first — and possibly as the thing
that fires just before reveal-and-advance rather than instead of it. That is a placement decision, and
it is the one thing here that genuinely needs thinking about rather than measuring.

### Probe before designing — DONE S103, and the supply is there

**`tools/probe_image_supply.py` half B · [read](../test-results/session-103/image-supply/read.md).**
Over the **32 distinct admin-1 units this corpus actually draws** (57 draws across 130 recorded
games), 31 of which resolve:

| property | all resolved | non-US only |
|---|---|---|
| **P41 flag** | **29/31 (94%)** | **11/13 (85%)** |
| P94 coat of arms | 22/31 (71%) | 11/13 (85%) |
| P237 seal | 7/31 (23%) | 6/13 (46%) |
| **any of the three** | **30/31 (97%)** | 12/13 |

**Three things the numbers are hedged by, all in the read:**

- **The corpus is 56% US states**, whose flags are universal, so the headline is flattered by the
  anchor pick's known US weighting — hence the non-US column beside it, which holds up.
- **It is a FLOOR, not a ceiling.** The probe resolves a unit by NAME; the app holds the unit's
  article and can take its QID from the sitelink (`pageWikidataId`, the call the S102 rail widening
  already makes). *Tierra del Fuego* label-matches an archipelago and a territory, neither of them the
  province — the same disambiguation class S100 hit with *Washington*, *Victoria* and *New York*.
  **⇒ build this on the QID, never on the label.**
- **Only two units have no flag:** Uttarakhand (has P94) and Yunnan (has none of the three). So the
  degrade needs a third state after flag → arms, and *"say nothing"* is what it already does.

**The arrow-only cross-tab is the strongest result.** All **four** of S100's five thin units that are
identifiable by name — *Washington*, *Victoria*, *New York*, *Novgorod Oblast* — **have a flag**. The
channel can speak in exactly the places the text rung cannot. **But that hole is projected, not
observed**: since the region rung gained a voice at S100, 16 region rungs spoke and **0** stayed
silent, because those five units have not been drawn. 5/27 is S100's probe figure, not this corpus's
rate, and the argument for building this rests on the probe.

### What the probe asked, for the record

It is cheap, host-side, and one SPARQL query:

- **P41 flag image** — near-total for countries; **the REGION rung is where it will strain**, and the
  region rung is also where the arrow-only hole is. Measure admin-1 coverage over the units the corpus
  actually draws, not over all of Wikidata ([[feedback-verify-the-control-is-held]] — the denominator
  is the corpus).
- **P94 coat of arms · P237 seal** — the fallbacks when P41 is absent. Lower recognition, and worth
  knowing whether they are *distinctive* or merely *present*.

**Beyond flags, the Geoguessr-native channels** — road signs, licence plates, plug sockets, the side
of the road people drive on. These are what a real player reads a country from, and they fit the
product's own framing. Sourcing is uneven: **P1622 driving side** is typed and clean, plug type is
typed, but sign and plate *images* live in Commons categories rather than in a property, so they need
a different retrieval shape. **Name them as candidates; do not commit until the supply read is in.**
The S100 kickoff's channel probe (`tools/probe_country_channels.py`) already sorted typed channels by
share-count and its rule applies unchanged: **an attribute with ~one value per country resolves and
leaks; one with a handful of values across 200 countries never can.**

### It needs its own read criteria, and none of ours transfer

Every counter the reader now prints is a **text** counter — recitation, welds, header residue, word
count, the leak scan. **An image clue has none of them.** *Is it grounded* does not apply; *did it
recite* does not apply; the leak scan has nothing to scan. What replaces them:

- **does it resolve the unit** — a human read, and the only question that matters;
- **does it resolve it TOO fast** — the placement question above, and the reason this cannot be read
  off a clue-only batch at all: it is a question about a player, so it needs the S104 end-to-end read;
- **coverage** — how often the channel can serve, which is the probe.

**Say this out loud when the work is scheduled**, because *a pre-registered check nobody can compute
is not a check* (S98) and it would be easy to run an image batch and report the text rows unchanged.

### Two smaller notes

- **Licensing is EASIER here, not harder.** Flags and coats of arms on Commons are typically public
  domain or CC0, unlike the photographs whose credit line was just removed from the play surface
  (S102 close). The obligation that created — attribution owed at the reveal — does not obviously
  extend to a PD flag, but **check per file rather than assuming a class**.

  **The debt itself, named here so it is not a surprise at Track-B** (kickoff §2b): the Commons credit
  under the town photo is gone from the play surface because `Artist` is free text and can name a
  famous thing that is not the answer's own name — which no enumerable rail can police, the same
  finding as leak-by-fame on a second surface. The data is still fetched, redacted and recorded; only
  the render went. **CC BY-SA attribution is therefore owed nowhere right now**, and its place is the
  **reveal**, where the answer is known and nothing printed can leak. Bench-acceptable to defer
  ([[feedback-engineering-bar]]); **any new image surface inherits the rule — no free text next to a
  live secret.**
- **"Sometimes instead of" needs a rule, and three shapes are available:** the **degrade path** (serve
  it only when the rung has no usable article — fills a hole, competes with nothing, and is the
  recommended first cut); **by guess index** (text first, image last — matches the high-resolution
  argument); or **by seed** (variety for its own sake, and the weakest, because it would displace a
  working text clue at random).

### Where it sits

**The probe ran at S103 as planned** (above), alongside the pin channel's re-measure and off the same
tooling. **The build still belongs after the S104 end-to-end read**, because placement-on-the-rung is
a question about a player and S104 is the first batch that will have one — and the probe did not
change that: it answered *can it serve* (yes, 94% at admin-1) and could not touch *when it should*.

## Not in scope here

**Clue = activity + prose + image** — the user's explicit park: *"good for clues as well … but that is a
separate concern when we do clue improvements."* It belongs with the clue arc, not this stub.
