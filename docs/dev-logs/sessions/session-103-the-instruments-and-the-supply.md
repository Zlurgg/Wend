# Session 103 — the instruments, and the supply that dissolved a cap

> **No device, no batch.** Three instrument defects fixed against the batch that showed them, a fourth
> found while validating the second, and both image-channel supply questions answered host-side.
>
> **444 tests** green (was 442). **And the build did not compile when the session opened** — that is
> §0, and it was not a five-minute detour.
>
> Evidence: [`session-103/image-supply`](../../test-results/session-103/image-supply/read.md) ·
> re-reads of [`session-102/clue-only`](../../test-results/session-102/clue-only) and
> [`clue-only-rail`](../../test-results/session-102/clue-only-rail).

---

## 0. The build was broken on arrival, and the fix had a licence in it

`gradle/libs.versions.toml` carried an uncommitted dependency bump — the user's own, made between
sessions: AGP, Kotlin, Compose Multiplatform, Ktor, coroutines, coil, and **maplibre-compose
0.13.0 → 0.15.0**. The last one does not compile: `MapGuessSurface.kt` uses `OrnamentOptions`, which
0.15.0 deletes, and six `GestureOptions` flags it renames.

**My first move was wrong and the user corrected it.** I proposed preserving the file and reverting it
as out-of-brief. It was not stray state, it was work; the right response to a deliberate upgrade is to
port the code to it. Noted properly rather than in passing, because "revert to unblock" is a reflex
that reads as tidy and is actually a deletion of someone else's decision.

Ported against the library's own sources (unpacked from the Gradle cache — the API, not a guess):

- **Gestures.** S63's six hand-written flags became fifteen finer-grained ones in 0.15.0 (drag,
  two-finger, velocity and keyboard variants per axis). `GestureOptions.RotationLocked` is that exact
  policy as a preset — pan and zoom on, rotate and tilt off — so the port is one constant rather than
  fifteen, and it will not drift as the library adds a sixteenth.
- **Ornaments, and this is the load-bearing half.** 0.15.0 removed `ornamentOptions` from `MapOptions`
  and moved the scale bar, compass, logo and attribution into a composable `MapOverlay` drawn over the
  map. The scale bar is off for S62b's reason (its unit follows the device locale and the game speaks
  km), and it is now off by *not drawing it* rather than by a flag. **`MapOverlay.None` would have
  compiled, looked right, and silently dropped the OSM / OpenFreeMap attribution the tiles are served
  under.** The overlay we draw is `Default` minus the scale bar; the compass goes with it because
  under the rotation lock the bearing is always 0 and it never appears.

⇒ **A dependency bump that only breaks compilation is the easy kind.** This one also moved a licence
obligation from a default into a thing you have to write down, and the compiler had nothing to say
about that.

**It is COMPILE-VERIFIED ONLY.** No device ran this session, so *the attribution actually renders*,
*the scale bar is actually gone* and *pan/zoom still work while rotate/tilt do not* are all unchecked.
**Put the map surface on the S104 watch list** — it is the one thing S103 changed that a batch record
cannot show, and the whole bump is unexercised beyond `compileDebugKotlin` and 444 unit tests.

---

## 1. `typedForbidden` reaches the record — and the test is written against the projection

S102 fetched each upper rung's own **P36 capital** and **P38 currency (+ P5061 symbol, P498 ISO)**,
excised them from the fed prose, added them to the output scan's forbidden set — and recorded none of
it. On disk, a rung that forbade two terms and one that forbade none are identical, so *did the rail
widening fire* was unanswerable offline. **The third field this arc has had to add after the fact**,
after `fed_slice` and `lead_section`.

It now rides `ClueGeneration` → `ClueRevealRecord` at all four write sites, as
`typed_forbidden`. **Null means the question does not apply** (the TOWN rung has no rung material);
an **empty list** means the widening ran and this unit had nothing to add. Collapsing those two is
how a read divides by the wrong denominator — the same null-vs-zero distinction `named` carries.

**The test is the point, and it is deliberately not a test of this field.**
`everything the rung material knows reaches the record, not just the prose` asserts the *whole*
projection — lead section, window, typed terms, fed slice — and the fixture's every field is now
non-default, because at `""`, `0` and `[]` a projection that dropped them on the floor produces a
record indistinguishable from a correct one. That is exactly how `typed_forbidden` shipped
unverifiable. Three occurrences in one arc is a missing test, not three mistakes.

**What it makes computable.** With the terms on disk beside `fed_slice`, both halves of the widening
become checkable rather than one: a typed term must appear in **neither** the feed (the input strip
worked) nor the clue (the output scan did). `read_ladder.py` prints exactly that, and its scan is a
port of the app's own `leakRegex` — letter lookarounds, not `\b`, because `\b` cannot fire after a
trailing `.` and reads *"D.C. was established"* as clean (S101, on a weaker off-repo scanner).
**A harness must not be weaker than the thing it measures.**

---

## 2. The weld row — the kickoff named two false positives and the corpus had five

S102 reported **2 of 16 welds reached the player**; the truth was 0. Re-running the detector over
S99–S102 found five false positives, not two:

| flagged | actually | class |
|---|---|---|
| `II` | *World War **II*** | Roman numeral |
| `th` | *words like **"th"** and "t"* | quoted phonetic |
| `Te` | ***Te** Waka-a-Māui* | Māori article |
| `Si` | *Wat **Si** Muang* | Thai name particle |
| `KL` | ***KL** Sentral station* | initialism |
| `kr` | *a badge for **kr** 70* | currency unit |
| `et` | *Saint-Charles **et** du Berger* | French conjunction |

Three of them are separable **by shape**, which is what keeps this a rule rather than a list of
places: **ALL-UPPERCASE** is a numeral or an initialism (every observed truncation is lowercase `ha`
or Capitalised `Pe`); **quoted** is a token being mentioned rather than used; **Capitalised and
followed by a Capitalised word** is a proper-name particle. `kr`, `et` and `te` join the existing word
list beside `km`/`mi`/`ft` and `la`/`le`/`de`, whose classes they already are.

All three new rules **exclude**, so their failure mode is a missed weld rather than a false alarm —
the right direction when the two weld classes that matter most are already known not to be lexically
detectable at all.

**Validated in both directions before it was trusted**, which is the S102 rule this row exists to
honour. Over S99–S102 the detector now fires on exactly the three known truncations — `the ha Road
sign`, `Langkawi and Pe`, `brunchesAustralian` ×2 — and on nothing else, with twelve direct cases
(including `a plot of 5 ha`, which must stay clear) passing 12/12.

---

## 3. The rotation warning judged one window when five decide the slice

It printed *"United States: ⚠ ONLY 2 distinct of 3"* over three feeds that were all different. It
compared `(lead, window)`; S102 gave **every section its own window**, so that pair describes the
*leading* slice and is silent about the other four. **A check on the input to a fix, phrased as a
check on the fix.**

Distinctness is now judged on `fed_slice`, which is what was actually sent — the constant task text
rides along in each and cancels. On the batch that showed the problem: **`United States: drawn 3× — 3
distinct feeds`**.

**The wrong half was hiding a right one.** Pittsburgh and Chicago both drew `Climate+1`, opened on the
same source sentence and produced the same falsehood (*"the Mediterranean coast"* of the USA) out of
feeds whose tails differed. So a **leader collision** is now its own warning, distinct from
distinctness: *the leading slice dominates the clue even when the tail differs.*

---

## 4. The fourth defect, found by validating the second: the orphan possessive

Reading the flagged contexts by hand — which is what "validate in both directions" costs — turned up
something the detector was not looking for, in Fox Glacier's country feed:

> *An alternative (but unofficial) name for the South Island is Te Waka-a-Māui (the canoe of Māui).
> **'s** economic, social, linguistic and cultural character…*

`New Zealand's` → the phrase ends **before** the apostrophe, so `leakRegex`'s letter lookahead matches,
the name goes, and `'s` survives as its own word. S102's `ORPHAN_PUNCT` is the same defect one
character to the left and does not reach it. **A sentence opening on a stranded possessive**, fed to a
model that treats a fragment as a noun rather than as noise (S100's *"the ha Road sign"*).

Fixed in `redactForbidden`, safe by construction rather than by tuning: a possessive is always bound
to the word it follows, so a free-standing `'s` between two spaces cannot occur in prose that was not
cut.

**And it is now counted**, because the S102 read's *"dangling ` .` must stay 0"* row was a hand-scan of
sixteen feeds. `read_ladder.py` gained a **STRIP RESIDUE** row over both shapes, and the two S102
batches read as:

| | fed | reached the player |
|---|---|---|
| before the rail fix (`clue-only`, 15 clues) | **7/15** | 1/15 (Arches, *"restaurant in ."*) |
| after it (`clue-only-rail`, 16 clues) | **1/16** (this one) | 0/16 |

The instrument reproduces the hand-count exactly, then finds the case the hand-count missed.

---

## 5. The pin channel's cap dissolves — 44% of games can serve no image

[`image-channel`](../../plans/image-channel.md)'s own first task, and it forked the way the doc said it
might. The original measurement — 93% coverage, **median 3 images a game** — counts **every fed pin**,
while the S93 amendment keys images on what the opener **NAMED**. Over 390 recorded openers (S83–S99):

| | fed pins | pins NAMED | named pins WITH a P18 image |
|---|---|---|---|
| median | 3 | **1** | **1** |
| mean | 2.72 | 1.06 | **0.98** |

Distribution of servable images per game: **0: 172 · 1: 102 · 2: 76 · 3: 33 · 4: 6 · 5: 1**.

⇒ **44% of games can serve no image at all; only 30% could serve two or more.** In the doc's own
words, *"if named supply is around 1, there is no cap to design."* It is around 1.

**The cap is not the design problem — the fallback is.** The 5% zero-image edge case is a 44% common
case, which makes the honest description of this channel *"sometimes upgrade the town photo to a
named-stop photo"* rather than *"a stream of images"*. And **supply is lost at the naming step, not at
Wikidata**: 267 of 289 named QIDs (92%) have a P18, matching the original 93%.

**The port was checked before its numbers were used.** `named_in_opener` reproduces the app's recorded
`pick_key.named` on **390/390** openers — printed at the top of the read rather than the bottom,
because a supply figure computed with a looser rule than the app's would be measuring a channel we do
not have.

---

## 6. The unit channel has supply, and it reaches exactly the units that say nothing

Over the **32 distinct admin-1 units this corpus actually draws** (57 draws across 130 games), 31 of
which resolve:

| property | all resolved | non-US only |
|---|---|---|
| **P41 flag** | **29/31 (94%)** | **11/13 (85%)** |
| P94 coat of arms | 22/31 (71%) | 11/13 (85%) |
| P237 seal | 7/31 (23%) | 6/13 (46%) |
| any of the three | 30/31 (97%) | 12/13 |

**The corpus is the denominator on purpose**, and it cuts both ways: 56% of those units are US states,
whose flags are universal, so the headline is flattered by the anchor pick's known US weighting —
hence the non-US column, which holds up. Only two units have no flag: Uttarakhand (has arms) and
Yunnan (has none of the three), so the degrade needs a third state and *say nothing* is what it
already does.

**The strongest result is the cross-tab the channel was proposed on.** All four of S100's five
arrow-only units that are identifiable by name — *Washington*, *Victoria*, *New York*, *Novgorod
Oblast* — **have a flag**. The channel can speak precisely where the text rung cannot.

**Two hedges, both in the read.** The figures are a **floor**: the probe resolves a unit by *name*
while the app can take the QID from its article's sitelink, and *Tierra del Fuego* label-matches an
archipelago and a territory, neither of them the province — the same disambiguation class S100 hit
with *Washington*, *Victoria* and *New York*. ⇒ **build this on the QID, never on the label.** And the
hole is **projected, not observed**: since the region rung gained a voice at S100, 16 region rungs
spoke and **0** stayed silent, because those five thin units have not been drawn.

---

## 7. Deliberately not opened

**Leak by fame.** *Hershey*, *New York*, *the Kaaba* — the S102 finding that the chain hole cannot be
closed by enumeration. It is a design question with four non-obvious options and it wants a probe in
front of it. Named for S104 or in front of it; untouched here.

---

## Honest register

- **I proposed reverting the user's dependency bump instead of porting to it** (§0). Corrected before
  anything was lost, but the reflex is worth naming: "revert to unblock" deletes a decision.
- **My own probe had the session's defect.** The first run reported *"Minas Gerais (Q39109, Q39109)"*
  as ambiguous between an item and itself — a SPARQL row is one combination of the OPTIONALs, so an
  item with two flags answers twice. Two units dropped out of the denominator because the instrument
  reported its own shape as a finding. Folded by QID, and 29/31 became the honest 31/32 resolution.
- **And its first arrow-only row was confounded across build eras**: 16 spoke / 40 silent, a 71%
  silence rate that is an artefact of the region rung having had no voice before S100. Restricted to
  S100+, it is 16 / 0. **The denominator moved silently until it was moved on purpose** (S98).
- **Four defects fixed, three of them mine from one session, and the fourth found by checking one of
  the three.** The pattern is not carelessness in any single case; it is that a fix and the instrument
  that reads it were written in the same sitting, so nothing independent looked at the instrument.

## What this session did NOT do

No device run, so **every S102 pre-registered row is still pre-registered**: recitation (11/16, longest
14w) and clue length (max 134) moved the wrong way and remain unproven; the rail widening is now
*recordable* but still **unexercised** — no Hawaii or Hungary drawn; the caption weld, the dropped
negation, the region's area, `CLOSE_S99_LENGTH` are all untouched. **Nobody has played a game since
S100.**
