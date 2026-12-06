# S109 — the common noun

**2026-09-02.** Built the town image, played it, batched it, and **the batch broke the rule the plan
had pre-registered at zero defects** — not because the rule was wrong, but because the sentence
written to justify it was a claim about pool size that the code never applied. Then a probe of a
question the arc has been circling for sessions: **can this run on the model the phone already has?**
Three of my four objections to it turned out to be about an API I had not read.

**526 tests** (was 506). One ×10 ladder batch, one played confirmation, one capability + literature
probe, four commits.

---

## 1. The town image shipped — and the first thing built was the one that fails silently

**`ItemImage.kt`, `GameSession.withItemImage`, `ChatThread.toChatItems`.** A town clue is served
**with** the picture of the item it named. No model call, no ranking, no cap: **the image is a
property of a fed item** (user, S108), so *does the image relate to the content* — the Test-2 item
this whole channel grew out of — is satisfied by construction rather than by a rule.

**`RevealedClue`'s contract was *exactly one of text/image* (S62), and `toChatItems` branched on
`image != null` FIRST.** A clue carrying both would have rendered the photograph and **dropped the
words** — and nothing would have reported it: the text is still on the record, every counter reads
the record, and only a player looking at the screen would ever have known. Both halves changed
together, with a projection test as the guard. `hasClueText()` needed the same correction for the
same reason: it read `image == null` as *"this is a text clue"*, which was the same statement until
this session and would have stripped the reveal lead-in from exactly the clues with most to go on.

**Keyed on the named item.** `namedInOpener` has run at the town rung since S100 for the grounding
gate and thrown away *which* items it matched; keeping the list is the whole change. The QID travels
on `ClueItem` — `NearPin.qid` for a pin, **`Listing.wikidata`** for a listing, a field parsed and
recorded since S81 and **read by nothing at all** until now.

**Blur-to-reveal is asked of Commons, never of the client.** `Modifier.blur` is API 31+ against
`minSdk = 24`, where it is a **silent no-op that renders the sharp photograph** — the worst available
failure for this feature and one no counter could catch. `?width=40` is 837 bytes, reads as the heavy
blur the plan asks for, and keeps the sharp bytes off the device until the player taps.

### The reader needed the S108 rule INVERTED

S108's lesson is *an image row must leave the text reader before its counters run*. Applied here it
would have been **the projection bug again, in the instrument**: a town clue carries text *and* a
picture, so branching on `image_url` alone would have dropped a real clue's words out of `clue_rungs`,
`clues_served`, recitation, welds, residue and the leak scan.

So a town row prints its picture line and **falls through**. The discriminator is `image_item` /
`image_property`, **not** text presence — text presence is true today by coincidence of shape (a), and
a reader keyed on a coincidence silently re-files every row the day shape (b) ships. Verified
byte-identical text-channel output on a real S108 record with and without a picture injected.

---

## 2. THE FINDING — case B's justification was a claim about pool size, applied without restricting pool size

**10 ladder games, 22 served town clues, `docs/test-results/session-109/town-image-batch/read.md`.**

Supply landed **exactly** on the projection: **13 of 22 = 59%** against a predicted 59%, 9 serving
text alone against a predicted 41%. Sources split **pin 7 / listing 6**, so `Listing.wikidata` is
carrying nearly half the channel. The keying split **10 case A / 3 case B**, and case A held — reading
all ten, nine are of the item the clue is actually about.

**Case B was 1 right and 2 wrong**, on the row the plan pre-registered at zero.

> **B is not a failure, it is `namedInOpener` being a string test.** … **no mismatch is possible** —
> there is no other item it wrote about instead.

**That sentence is true only when there is no other item**, and the rule as shipped admitted case B at
any pool size.

| anchor | fed | picture served | the clue is about |
|---|---|---|---|
| **Erice** | salt-pan reserve + winery | the reserve | *"salt pans lined with ancient windmills"* ✓ |
| **Figueres** | Basilica + typewriter museum | **the Basilica** | *"I saw **the museum** … antique typewriters"* ✗ |
| **Oakland** | San Francisco Bay + redwood park | **the Bay** | *"the trail … **redwood trees** … a hawk"* ✗ |

**The mechanism is a common noun.** The clue writes *"the museum"*, *"the trail"*, *"redwood trees"* —
so `namedInOpener` scores 0, and the rule reads that zero as *"it wrote about nothing in particular"*
when it means *"it wrote about one of these without using its name"*. **Case C arriving through case
B's door**, on the one rule chosen specifically to close it.

This is S107's shape one surface later: *a row can report clean because the thing before it made the
defect look grammatical.* The probe measured case B's **frequency** correctly and **assumed** its
safety — and a check keyed on a string test inherits the string test's blindness.

### The fix, and the number that sized it

Measured over **268 served town clues**: 64 named nothing, and **33 of those (52%) were fed exactly
one item** — where the plan's argument is literally true. Half the branch, not an edge case.

⇒ **the unnamed case is served only at pool size 1** (user's pick from three costed options). Not a
tuning change: it makes the code match the sentence written to justify it, the same shape as S108
swapping P237 for a property that can actually fire.

**Pre-registered for the next batch: coverage 45–55%, mismatches 0.** The corpus (keeps 52% of case B)
and this batch (all three case-B rows were fed two items, so it keeps none) **disagree at n=3**, and
that spread *is* the read.

### Two more out of the same batch

- **P18 itself can be a satellite image** — `Bay Area by Sentinel-2` for San Francisco Bay, 1 of 13.
  S108 disqualified satellite, relief and locator views as *"the answer as a diagram"* while
  enumerating the **other** image properties, so that exclusion never covered the one we ship on. Not
  enumerable away ([[feedback-watch-creeping-curation]]); a counter is wanted.
- **The reveal path is proven end to end, and by a human.** `image_reveals` caught 2 taps — both case
  A, both listing-sourced. **The scripted player does not tap**; the batch renders the live game
  underneath, so that was the user watching it run. The path works; **2/13 is not a rate**, and the two
  rows needing a player who does not know the answer are still open.

---

## 3. The platform-model probe — three of my four objections were about an API I had not read

**`docs/test-results/session-109/platform-model/read.md`.** *Can we use the model the phone already
has* — Gemini Nano via ML Kit's GenAI Prompt API, Apple Foundation Models on iOS?

| I said | actual |
|---|---|
| no seed control | **`seed` is exposed**, documented as giving deterministic results, with `temperature`, `topK`, `candidateCount`, `maxOutputTokens` |
| no system prompt | **both have one** |
| context too small | **half empty** — our opener measures median **1,541** tokens, max **1,999**, against a 4,000-token input cap |

The S104 lesson on a fourth surface: **verify against live docs, not against what you remember**
([[feedback-verify-current-standards]]).

**What survives is different in kind.** **An unpinnable model is an unpinnable baseline** — AICore
keeps the model current and Nano 4 lands in flagships this year, while every number this bench carries
across sessions assumes a fixed generator. And Apple's guardrail **cannot be disabled** and reportedly
over-triggers: a refusal rate is a new failure mode with no counter, landing on the opener, which is
the one surface with no fallback.

**And the hardware problem is ours, not the platform's.** The emulator has no AICore, and **1,158 of
1,256 recorded games are on it** — so the arm cannot be exercised on 92% of the corpus. The one real
handset (OnePlus CPH2581, Android 16) was not connected; its status is **UNREAD**, and one `adb`
command decides it.

**The same table re-read a number this session had already quoted at the user:** the **273 s median
per run** behind the backfill arithmetic is **emulator-CPU**. Every one of the 75 games behind it is
`sdk_gphone16k_arm64 / CPU`, and **there is no device-GPU cost-per-run figure in this corpus at all.**

**The seam is fine.** S75 built `PlaceNarrator` precisely so the generator could swap; a platform arm
is a second implementation, not a rebuild. The work is the **scaffolds** — thirty sessions of
compensation rails that exist because Bonsai does things a stronger model may not do at all
([[feedback-subtract-dont-port-for-new-model]]).

---

## 4. The fork, and what it does to the goal

**`docs/plans/session-roadmap.md`** (new). The session sequence forked, so it gets a doc rather than a
paragraph in CLAUDE.md.

**Main line, reserved not abandoned: the run store and backfill.** Decided before anything is built —
**daily cadence, ~3 in reserve** (one game a day is ~5 minutes of decode, which a phone does overnight
on charge; ten topped up is a binge-able product and a backfill that has to keep up with a binge
structurally cannot); **unique per user, not a shared corpus** (user — a shared daily run is the
Wordle property *and* the version where the on-device model stops being load-bearing); **drawn, never
picked**; **versioned and generated host-side**, because a run store is a cache of a surface still
being tuned. Sized rather than guessed: a full record is 48.3 KB, the **playable** run is **3.19 KB**,
500 runs is 1.6 MB — **storage is a non-issue and should not be designed around**. The image fork is
**ship the 837-byte blurs, fetch sharp on tap**.

**Then an exploration branch** (user): pause and try other shapes. Candidates in cost order — the
platform model, a bigger local model as the honest control, and a different game shape (the three
parked ones all ask *less* of the model than free prose, which is the direction a ceiling argues for).

**On the tension the user named** — *the quant model's glass ceiling versus the goal of making a game
on a small on-device model.* It conflicts less than it looks. The stated deliverable is *"a reusable
methodology, a breakpoint map, **or a 'don't bother yet, here's what works instead'"*** — three
options, and the third was named at the start. **Hitting the ceiling and being able to say exactly
where it is IS the result.** What would make it a failure is hitting it and not being able to locate
it, or quietly swapping in a bigger model and reporting the win.

---

## 5. Unrelated, and the worst player-visible defect in the batch

**`Rome/Vatican`: 14 pin refusals, 4 guesses, `GAVE_UP`.** Chain `Vatican City → Rome/Vatican`. Once
the player establishes the country the map constraint refuses every pin outside it — and the country
is **0.49 km²**, so every guess in Rome comes back *"Lazio, Italy — outside COUNTRY"*. The carried
*"an overseas answer under a globe-spanning country is off screen"* class **inverted**: an enclave so
small that the ladder's own constraint makes the game unwinnable. The batch also lost a clue here to
the leak rail (`every attempt leaked: Rome, Vatican`), correctly, which compounds it.

Nothing to do with images. It is the thing a player would notice first.

---

## 6. And the unit channel, 11 rungs later

11 served (10 COUNTRY, 1 REGION), **all P41**, **all at clue index 1** — text first, image second, as
the placement rule says. **Zero filled a silent rung.** Cumulatively **53 rungs across two batches
with 0 arrow-only**, so the channel's founding argument — *it speaks where the rung says nothing* —
has still had no opportunity. At some point that stops being *not yet drawn* and starts being evidence
the case is rarer than S100's 5-of-27 probe figure implies. The P94/P158 fallback is likewise
**unexercised**, not proven.
