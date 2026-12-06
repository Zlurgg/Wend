# Session 102 — the rail and the ceiling, and what enumeration cannot reach

> **Two device batches with a build between them.** The first ran S101's rotation on real hardware for
> the first time and produced two leaks the rail could not see, one caption weld reciting verbatim to a
> player, a strip artefact, and a measured ceiling on the rotation itself. The second ran after both
> were fixed.
>
> **442 tests** green (was 435). The strip defects are gone from the feed. **And the batch found the
> thing that matters more than either fix: the chain hole cannot be closed by enumeration.**
>
> Evidence: [`session-102/clue-only`](../../test-results/session-102/clue-only) (before) ·
> [`session-102/clue-only-rail`](../../test-results/session-102/clue-only-rail) (after).

---

## 1. Batch one — the first device run since S100

Ten anchors, 15 clues, 10/10 COUNTRY and 5/5 REGION, 0 dropped, 0 retried. The plumbing worked:
rotation fired (lead Climate 7 · Eat 4 · Talk 4 · **Understand 0**), `fed_slice` landed, and the new
reader rows computed. **The repetition fix was exercised for the first time** — the USA was drawn 3×
and Australia 2×, all distinct.

### 1.1 The rotation had a ceiling, and the batch measured it

The two Australia clues came from different leaders and said the same things — *25 million · sixth
largest · 3,000 hours of sunshine · smashed avo*. Arches drew `Eat+0`, which **is** `ROTATION_OFF`, and
returned Buffalo wings with celery and blue cheese: S100's sentence, verbatim, again.

The cause is arithmetic. The per-section caps total **1,080 against a 900 budget**, so *every section
is fed every game* and S101's leader-only sentence offset (max ~200 characters) was **reordering a
fixed set of facts**. The primacy slot moved; the pool did not.

⇒ **Rotation changed the ORDER of the slice, not its CONTENT** — which is also why S101's food number
only moved 11/15 → 9/15.

### 1.2 Two leaks the rail could not see

- **Hawaii REGION:** *"Oahu, the largest island and home to **Honolulu**"*. Forbidden set was
  `[Hawaii, Hilo]`. Also **false** — Oahu is the most populous island, not the largest.
- **Hungary COUNTRY:** four prices in ***Ft***, over half of an 81-word clue.

Both resolve their unit; neither is in the chain; the rail reported **0 leaks**.

### 1.3 And two defects reaching a player in one clue

**Utah REGION:** *"…invented by Don Carlos at his Bar-B-Q restaurant **in .** It is commonly served on
french fries. **Public lands map** Dixie is a low-lying area in the southwest corner of the state."*

*"Public lands map"* is an image **caption** welded to the next sentence and recited verbatim — the
class the reader's own NOTE says is not lexically detectable, firing on the first batch under that
reader. *" in ."* is the name-strip removing the place and leaving orphaned punctuation.

---

## 2. What was built

### 2.1 The rail — one policy, one matching rule

The root was **two matching rules for one policy question**: a token-based input strip
(`answerTokens`, ≥3 letters, minus a `GENERIC` list) and a phrase-based output scan (`detectLeak`,
letter lookarounds). They disagree exactly where it cost us. **S81 deleted `detectBareLocationLeak` for
this precise reason** — *"two contradictory answers to one policy question"* — and it had reappeared
inside a single rail.

Both halves now go through one `leakRegex`, and **`LeakPolicyTest` asserts the invariant**: *nothing
the strip passes can be flagged by the scan*. The individual holes fall out of it rather than being
patched one by one:

| hole | why it closed |
|---|---|
| `D.C.` / `U.S.` | letter lookarounds fire after a trailing `.`; `\b` cannot |
| `New South Wales` → `New South` | whole-phrase removal, so `GENERIC` cannot delete the only visible part |
| `brunchesAustralian` | a second pass removes a phrase **welded to the end of a lowercase word** — a signature impossible in ordinary prose |
| `" in ."` | orphaned punctuation collapsed as part of the excision |

**A bug worth recording**: the first cut lowercased the *pattern* but not the *haystack*, so **`D.C.`
survived the very function written to catch it**. Six tests caught it. `redactKnownPlace` is
deliberately unchanged — it strips an anchor label out of a short venue description, where token
matching is right and where it also feeds pin *selection*. That path has the same asymmetry, unmeasured,
and saying so beats silently widening the change.

### 2.2 The chain hole — the two classes the batch measured

The rung's own Wikidata item now contributes, fetched only after a title clears the floor:

- **P36 capital** — always forbidden. A capital resolves its unit by definition; there is nothing to
  share. Catches **Honolulu**.
- **P38 currency + P5061 symbol + P498 ISO** — under the S99 **shared** treatment. Catches **forint /
  Ft / HUF**, while the Australian dollar (5 states) and the euro (28) stay free because they narrow
  rather than resolve.

Excised from the feed **and** returned so the output scan forbids them too — otherwise the same
two-rules split, one layer up.

**P47 neighbours deliberately excluded**: it leaked in the S101 *Wikipedia* arm, and that source was
rejected. On the shipping feed it has never fired. Building a rail for a failure that exists only in a
source we are not using is what S100 did once already.

**A fix I nearly made for a non-problem.** A probe suggested P36/P38 were returning *Melbourne* and
*pound sterling* for Australia. They are not: `allClaimEntityIds` already drops deprecated rank and any
statement carrying `P1001`/`P518`/`P582`, added at **S51** for the Hawaiian-language leak. My probe was
not replicating the filter. ⇒ **check the code before fixing the data.**

### 2.3 The rotation ceiling — every section gets its own window

Each section now reads its own window of the article, seeded from the rotation seed **mixed with the
section's own heading** so the sections slide independently rather than in lockstep. Bounded at three
windows: a Wikivoyage Eat section stops naming dishes well before its end and the tail is tipping and
opening hours. The **refuse-rather-than-thin** rule carries over from S101 — too little left past a
window and the section reads from its head, because S99 measured that a thin surface makes the model
write *more*.

Verified against the exact case that failed:

| | order | windows |
|---|---|---|
| Bendemeer | talk, eat, climate, understand | talk 0 · eat 1 · climate 1 · understand 0 |
| Werris Creek | climate, talk, eat, understand | climate 2 · talk 1 · eat 1 · understand 2 |

`sentenceOffset` → `sliceWindow` throughout, because the dial no longer holds a sentence count. The
reader accepts both names so S101-era records stay readable.

---

## 3. Batch two — what the fixes did, and what they did not

16 clues, 0 dropped. **Both input-strip defects are gone**: 0/16 dangling `" ."`, 0/16
lowercase→uppercase welds. No two games got the same feed, including the three USA draws.

### 3.1 THE FINDING — the chain hole cannot be closed by enumeration

Three leaks by definition, none catchable by anything built this session:

- **Pennsylvania:** *"the candy company headquartered in the eponymous town of **Hershey**"*
- **USA:** *"in major urban centers like **New York**"*
- **Saudi Arabia:** *"the **Kaaba** is generally seen as a vast desert expanse with scattered oil
  wells"* — a leak **and** nonsense

None is a capital, a currency or a neighbour. **The unit's own article names the unit's famous things,
and for every class we enumerate the article supplies another.** Capital and currency were worth adding
because they were measured; the class as a whole needs a different mechanism, and enumeration is not
it. That is the sentence this session exists to have written.

### 3.2 Three instrument defects, all mine, all from today

1. **The weld row over-reported.** It says *2/16 reached the player*; the truth is **0**. Andorra's
   `II` is **World War II** and Fox Glacier's `th` is a quoted phonetic — *"pronunciation of words like
   'th' and 't'"*. New false-positive class: Roman numerals and quoted letters.
2. **The rotation-distinctness warning is wrong.** It printed *"United States: ⚠ ONLY 2 distinct of
   3"* while the feeds differ. It judges on `(lead, leadWindow)` when the slice is now decided by
   **five** windows. Technically wrong and practically pointed at something real: Pittsburgh and
   Chicago both drew `Climate+1`, opened on the same source sentence, and produced the same falsehood.
   **The leader dominates even when the tail differs.**
3. **`typedForbidden` never reaches the record**, so *did the rail widening fire* is **unverifiable
   offline** — the third time this session's own class of hole was dug. And neither Hawaii nor Hungary
   was drawn, so the fix is **also unexercised**. Honest status: built, unit-tested, unproven in situ.

### 3.3 A metric moved the wrong way

Recitation **7/15 → 11/16**, longest 10w → **14w**. Length median 60 → 63, max 81 → **134**, two clues
over 100 words. Plausible mechanism: a window opening mid-section gives less narrative context, so the
model lifts more verbatim and pads more. **Not proven** — different draw, small n — but it is the first
number to move the wrong way and it is pre-registered for next time.

### 3.4 Falsehoods

- **New Zealand is the worst clue in the batch** — 134 words, *after a retry*, opening on *"a
  honey-glazed sponge cake and a roasted beet tart, and often features live acoustic music on
  weekends"*. Invention end to end.
- **India:** *"the west coast, where Tulu, Bhojpuri, and Ladakhi are widely spoken"* — a Climate→Talk
  weld putting two languages a thousand miles from where they are spoken.
- **USA, twice:** *"desert in the Far West and along the Mediterranean coast"* — a Mediterranean
  *climate*, not a coast. Same slice, same error, both games.
- **Andorra:** a claim to its national dish *"since the early days of Napoleon, even during periods of
  republican rule"*.

The good ones are very good: Thailand's *miang kham, som tam, larb, sticky rice* in 30 words;
Massachusetts' clambake — *seaweed steam pit, lobster, clams, ears of corn*; Brazil's *farofa* and the
*pau brasil* etymology; Uttarakhand's *ras-bhaat, jholi, Lakhamandal*.

---

## 4. Honest register

**Measured this session:** rotation fires with Understand never leading, across two batches · the
repetition fix exercised (USA ×3, Australia ×2, all distinct) · 0/16 dangling punctuation and 0/16
welds in the feed after the strip fix (from 1 and 1 reaching a player before) · 3 leaks by definition
in batch two, none enumerable · recitation 7/15 → 11/16 · 442 tests.

**Assumed, and worth naming:** that the rail widening works — it is **unexercised** (no Hawaii, no
Hungary) and **unverifiable** (`typedForbidden` unrecorded) · that the recitation rise is caused by the
windows rather than by the draw · that three windows is the right bound, which was reasoned about and
not measured.

**Not done:** the three instrument defects in §3.2 · the caption weld / raw-section extractor · the
negation drop (now five batches) · the region's area, so bands under a giant still scale to the
country · `CLOSE_S99_LENGTH`.

**What I got wrong:** I nearly rebuilt a Wikidata filter that S51 had already written, because my probe
did not replicate the code it was probing. And I dug the same "a fix nobody can compute" hole a third
time in one session — recording `fed_slice` and the rotation fields, then not recording the typed terms
that are the whole point of the rail change.
