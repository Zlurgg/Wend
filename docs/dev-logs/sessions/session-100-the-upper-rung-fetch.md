# Session 100 — the upper-rung fetch, and the recipe that was not what we thought it was

> **Built, read, and it produced a better question than the one it was asked.** The country rung goes
> from 3 clues in 11 games to **10 in 10**, the region rung speaks for the first time, the clue is
> half the length it was, and nothing leaked. And the read says the material we fed is **the wrong
> material from the wrong source** — 12 of 15 clues opened on food because we hand food the primacy
> slot with a third of the budget, and both USA games opened with the identical sentence because the
> article is fixed and the pool is one item.
>
> **421 tests** (was 403). Evidence: [`session-100/clue-only`](../../test-results/session-100/clue-only).

---

## 0. The correction that changed the build before a line of it was written

The kickoff's job was *"give the rungs more than one fed fact"*, and its frame was S76's Test 1,
described in CLAUDE.md, in the kickoff, and in two KDoc blocks I wrote at S99 as:

> the country on **language + dish**

**It is not.** `~/StudioProjects/quant-spike/read_clues.py` is the harness that produced that result,
and its `COUNTRY_READS` feeds **the country's own Wikivoyage article**: Eat / Climate / Talk /
Understand in that order, per-section caps `340 / 220 / 200 / 320`, name-stripped, 900 characters
total, under one prose heading. Its own recorded fed contexts show it plainly — the USA cell's fed
block is Buffalo wings, Appalachian climate, "Almost all speak English", and a paragraph of
demographics.

**The döner kebab and the *Deutsch* came OUT of the prose. Nobody handed Bonsai a dish.** "Language +
dish" is a description of what the model *wrote*, promoted to a description of what it was *fed*, and
carried for two sessions — including into S99's build note, which shipped the country rung
*"deliberately half-fed"* against a half that never existed.

Two further divergences fell out of reading the source:

- **S99's country task added *"about what it was like to be there"*.** The measured task has no
  subject clause at all: *"Using only the details below, write a sentence or two — real specifics, no
  invented details, no generic scene-setting."* S99's read then found its two failures were **generic
  scene-setting** — and *what it was like to be there* is an invitation to exactly that.
- **S99's ban named one altitude** (*"the name of the country"*) where the rail forbids three. A clue
  refused for naming the town had never been told not to.

So the session ported the measured recipe byte-exact instead of assembling typed facts. That also
retired the kickoff's channel probe from the *feed* — the prose subsumes it (the Talk section **is**
the language, the Eat section **is** the dish) and leaves the semantic choice with the model
([[feedback-ai-driven-choices]]) — while keeping its finding where it is load-bearing: on the
**rail**.

**The rule this is an instance of:** *ten minutes of probing changes the question* (S96, three of four
fixes). Here it was ten minutes of reading the harness that produced the number everyone was quoting.
⇒ **a measured result is the HARNESS, not the sentence someone wrote about it afterwards.**

---

## 1. What was built

### Step 0 — the clue-only batch (`runClueOnlyBatch`)

Generates at COUNTRY and REGION only: **no opener, no town clues, no guessing**. Same chain
resolution (the forbidden set depends on it, so a chain built any other way is not comparable —
[[feedback-verify-the-control-is-held]]), same record rows, a new `GameOutcome.CLUE_ONLY_SAMPLE` so a
null `opener_cell` and an empty `guesses` read as the mode rather than as a game that failed early.

**Possible only because the upper rungs do not depend on the opener.** `buildUpperRungCluePool` reads
fetched material; the town pool subtracts what the opener *named* and cannot be built without one. Do
not generalise it downward without re-checking that.

**Measured: 8.1 minutes for 10 anchors, median 52 s a game**, against S99's ~60 minutes for 11. **~7×**,
better than the 4× predicted, because a clue-only game skips a 112 s opener *and* three town clues.

### The fetch — `UpperRung.kt`

- **Title resolution.** `{{IsPartOf}}` walk from the town article (a title read off a real article's
  parent link **cannot** be a disambiguation page) → `Unit (Country)` → `Unit (state)` → bare name →
  search. The walk is accepted only when it names the rung's own unit: Wikivoyage's parent chain can
  disagree with Nominatim's admin-1, and **the rung wins**, because the rung is what the guess is
  scored against.
- **One guard, two failure modes.** `MIN_RUNG_SOURCE_CHARS = 1500` on the raw sections. S80 asked for
  a floor because failure tracks article size; the S100 probe found 3 of 27 admin-1 names resolving to
  **disambiguation pages**, which have *zero* Understand/Eat/Talk — so the same floor rejects them
  without a separate test. Below it: arrow-only, recorded, no retry.
- **Section caps and order** byte-exact with `read_clues.SECTION_CAPS`; captions kept (S80's
  strip-captions rule is sub-continent-and-above); name-stripped with the **rung-scoped** forbidden
  set, applied to our own input.
- Cached on the article cache, **shared across games** — the hit rate rises with use.

### The region rung speaks

`servesClues = true` on REGION. It exists in 36 of 80 recorded games (45%), and S76 called it *the
hinge* and answered yes on it.

### The prompts

`CLUE_TASK_COUNTRY_V2` and `CLUE_TASK_REGION_V1`, byte-exact with `read_clues.TASK`; the two prose
headings; `buildUpperRungClueUserMessage` (heading, prose, blank line, task) — a **different message
shape** above the town rung, because the town feeds bulleted listings and the upper rungs feed a
continuous slice, and that is the shape S76 was read on. S99's task and heading stay in the file
byte-exact so the arm can be re-run.

### The five carried fixes

| fix | what it was |
|---|---|
| **the grounding gate** | `MIN_CLUE_NAMED` is now a **TOWN-rung gate**, and `named` is *not computed* above it. S99: St. Christoph's clue **used** German (*"Guten Morgen"*) without writing the word, scored 0, and the retry fired on the best clue in the batch. S100 makes it structural — the fed "item" up there is a source article whose name is the answer, so a naming count could only ever reward a leak |
| **`labelAndFirstClaim`** | gone. **Every** P37 value is read (`allClaimEntityIds`), each counted, **most-shared wins**, and every unshared loser joins both rails. Brazil stops being fed *Brazilian Sign Language* |
| **Virgin Gorda** | P297 vs Nominatim's country code. On disagreement the **rung wins**: the name falls back to the geocode's own label and the area is dropped, so the bullseye cannot be Britain's on a 21 km² island |
| **the sticky head** | the inline degrade partitions on what was **fed** (`ClueGeneration.fedItems`), not on what was named — the one path S98 did not replace |
| **`📍 Here?`** | `geocode_resolved` on the guess record: null = the call failed, false = Nominatim answered with nothing there |

Also: **one entity read, many properties** — the country resolve was making three identical
`wbgetentities` calls; reading two more properties off it is now free rather than a 66% cost rise.
`statesWithOfficialLanguage` generalised to `statesSharing(property, value)`.

`read_ladder.py` learned the mode, learned that a null `named` is *"the question does not apply"*
rather than a zero — and, on the first real run, **crashed**: `GUESSES/GAME` divided by an empty
sequence, because for the first time in the project *no record in the batch was played*.

---

## 2. The read — 10 anchors, 15 clues

| pre-registered check | S99 | S100 |
|---|---|---|
| clues served at COUNTRY | 3/11 (27%) | **10/10** |
| clues served at REGION | 0 | **5/5** where the rung exists |
| leaks reaching a player | 0 | **0** |
| generic scene-setting | 2 of 3 | **0 of 15** |
| clue words at COUNTRY | median **113** | median **59** (region 54) |
| the same opening sentence | 2 of 3 | **back, for a different reason** — see §3.4 |
| retries / drops | 12/25 retried | **0/15** — every clue passed first attempt |

**Every row moved the right way, and the material hypothesis held**: more material made the clue
*shorter*, from 113 words to 59, landing exactly on the town's own median. The refutation was
pre-registered and did not happen.

The good ones are genuinely good:

> A "smashed avo" toast is a common breakfast item, often served with butter and a slice of crusty
> bread, commonly found in local cafés and roadside stalls. *(Australia, COUNTRY)*

> The regional specialty is king crab, known as centolla in Spanish… The area is located at the
> southernmost tip of the Andes… and the name was derived from Ferdinand Magellan's observation of
> fires along the coastline. *(Tierra del Fuego, REGION)*

That last one explains the region's own name **without writing it**, which is the brief stated
exactly.

---

## 3. What the read found that the build did not anticipate

### 3.1 The caps cut mid-word, and the model welds the fragments — 4 of 15

`read_clues.py` cut with a bare `s[:cap]`, and this is what that costs once the **output** is read
rather than the input. Morocco's Eat section ended `…you'll be limited to the ha` and Talk began
`Road sign in Arabic, Berber and French`. Output:

> …such as tagine and couscous, and **the ha Road sign** is used in Arabic, Berber, and French.

Malaysia got *"Langkawi and **Pe**"* out of *Penang*; Washington D.C. got *"Dupont **C**."*, recited
verbatim, truncation and all. **This is S76's *"Wetsuits cuisine"* arriving through the CAP rather
than through the name-strip** — and it is the more common of the two, because a cap fires on every
section of every article while the strip only fires where the name appears.

**Fixed in-session** (`capAtSentence`): whole sentences while they fit, else the last **word**
boundary, never a raw cut. Cost: the fed slice drops from ~880 to ~600–720 chars, which is the honest
price of landing on a sentence.

⇒ **The model does not treat a fragment as noise. It treats it as a noun and builds a sentence around
it** — [[project-1bit-vivid-detail-hijack]] working exactly as measured, on damage we caused.

### 3.2 A caption with no full stop welds into the next paragraph — and the fix above does not touch it

Canada's fed prose:

```
…table manners in Canada are in line with standard European norms.
Beavertail with sugar and cinnamon, [[Ottawa]]English Canadians may be mystified if you…
```

An image **caption**, no terminal punctuation, running into the next paragraph once `cleanWikitext`
collapses the line break. Output, verbatim:

> **Beavertail with sugar and cinnamon, Ottawa English may be mystified** if you ask where you can get
> food.

It recited a broken weld word for word — and printed **Ottawa**, which resolves the country as surely
as a demonym does. Same class as 3.1, different cause, **still live**.

### 3.3 `D.C.` is never stripped from the fed prose

`answerTokens` keeps runs of **≥3 letters**, so `D.C.` yields no tokens at all and the DC region
article's first 220 characters of Climate went in with the answer's name intact, twice. The model did
not use it this time. The same hole exists for `U.S.` and `USA`.

⇒ **A rail built on word tokens cannot see an abbreviation**, and the fix is an abbreviation table,
which is curation ([[feedback-watch-creeping-curation]]) — so it is a decision, not a patch.

### 3.4 Two findings that turn out to be one: we feed food first, and we feed the same food every time

**12 of 15 clues opened on food.** Measured over the batch's own 13 units, **Eat is 35% of everything
fed and it is fed FIRST** (Argentina 49%, Malaysia 46%, Australia 38%). S90 measured menu position 1–3
named 60% against 11% at 7+. We put food in the primacy slot with a third of the budget and it came
back in the primacy slot.

The eat-first order is **S76's own primacy fix**, adopted to stop a stray image caption buried in
Understand hijacking the clue. **It fixed that by making food the hijacker instead** — and it was
never read as *does food dominate*, only as *does the caption stop dominating*.

And both USA games opened with the identical sentence:

> Buffalo wings are served with celery and blue cheese…

— the same sentence S76's own USA cell produced. One article, one pool, only the seed varies, and
~30% of games land in the USA.

⇒ **These are the same defect.** We feed a *fixed head of a fixed article*, so the primacy slot is a
constant: constant in topic across places, and constant in wording within a place.

### 3.5 The DC region clue is the worst thing in the batch, and it inverted its source

Article: *"D.C.'s climate has an **undeservedly bad** reputation… This is all untrue."*
Clue: *"The city has a climate with a **reputation for being harsh**, and the national government was
established primarily in the West End, East End, Georgetown, and Dupont C."*

29 words, the negation flattened into an assertion, then welded to History. **A model that drops a
negation turns a correction into a claim** — worth watching for, because no counter catches it.

### 3.6 The record does not carry the fed prose

`fed_items` holds only the article **title**. So *is it grounded* and *did it recite* cannot be
checked offline — every finding above needed the feed reproduced host-side. **Same class as S97's
missing `text`**, one surface later, and mine.

---

## 4. The source question, which is the real one (user)

A Wikivoyage **country** article is written for someone who has **already chosen** the destination.
Its job is *get in, get around, stay safe, sleep, eat*. It is not written to identify the country,
because the reader already knows which one it is. That is why the Understand tail we feed reads
*"Politics and government. The only constitutional monarchy in North Africa… 12 regions. **Name
transcriptions.**"*

**We inherited the source from the town rung**, where it is the right source — Wikivoyage's listings
*are* "named things in this town". Nobody asked whether it is the right source one rung up. The batch
shows the seams: politics boilerplate, name-transcription tables, `{{climate chart}}` residue,
captions.

⇒ **A source is not right because it is the one already wired up.**

---

## 5. What the model knows on its own — half-measured, and the untested half is ours

| altitude | zero-data recall | measured |
|---|---|---|
| **town** | **fails** — Xi'an → the Great Wall (in Beijing); false pins | S78 `probe_pure.py` |
| **country** | — | **never run** |
| **region** | — | **never run** |
| **continent** | **fails** — stereotype mush. Africa: *"dust, cracked earth, acacias"*; Europe: *"cobblestones, bread, cheese, a bell tower"*. Five runs each, all unusable | S80 `probe_continent_recall.py` |

S80's own docstring flagged this: *"a continent is the opposite end of the scale, so 'retrieval is
load-bearing' should not be assumed to carry up the ladder — this measures where it stops."* **It
measured one end. The two rungs this session is about are the untested cells.**

Its arm B is suggestive: told the real place, no article, forbidden everything at-or-below the
country, it wrote *"I walked along the Seine"* for Paris, and fish sauce, temple bells and sarongs for
Bangkok — and generic city for Chicago. **True and specific where the place is famous, mush where it
is not**, which is [[project-clue-gate-principle]] exactly.

---

## 6. The decision at close (user)

**Run the zero-data country/region recall probe before touching the fetch again.** It is the missing
cell in a map that is already half-drawn, it needs no fetch at all, and `Bonsai-4B-Q1_0.gguf` and
`llama-server` are both on this machine — host-side minutes rather than device batches.

It decides what everything else hangs off: whether the article is **load-bearing** or an **accuracy
upgrade**. If recall works, §3.4's repetition and food monoculture **dissolve for free** — the clue
varies because the *place* varies, not because we rotated a slice. If it does not, the fetch is
essential and the question becomes *which source*, at which point Wikipedia's country article and the
kickoff's typed channels are both on the table and worth a comparison rather than an inheritance.

Deliberately **not** done first: the slice rotation that would fix §3.4 directly. It is ~20 lines,
and tuning a feed before knowing whether it is needed is the thing this session already did once.

**Handover: [`session-101-kickoff`](../../plans/archive/session-101-kickoff.md).**

---

## 7. Honest register

**What I got wrong, and it is the same shape as the finding.** I chose to port S76's recipe
byte-exact because it had a baseline. That was a good way to get a working surface in one session,
and it answered *"can we reproduce S76"* — **not** *"what is the best country clue"*. I substituted
one question for the other, and the user named it.

**Measured this session:** Eat is 35% of the fed slice over 13 units · 12 of 15 clues open on food ·
4 of 15 carry a cap weld · 8.1 min for 10 anchors against 60 min for 11 · country coverage 27% → 100%
· clue words 113 → 59 · 0 leaks, 0 drops, 0 retries.

**Assumed, and worth naming:** that the sentence-boundary cut does not cost anything the read
depends on — the slices are ~25% shorter and nobody has read a batch under them · that the region
tier's five-in-five is representative (n=5) · that the caption weld is rare, which is untested.

**Not done:** the caption weld (3.2) · the abbreviation hole (3.3) · recording the fed prose (3.6) ·
the slice rotation (3.4) · `CLOSE_S99_LENGTH`, which cannot ride a clue-only batch because there is
no opener.
