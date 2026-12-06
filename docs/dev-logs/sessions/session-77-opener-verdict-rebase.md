# Session 77 — Opener polish + verdict re-base on Bonsai, and a methodology correction

**Date:** 2026-08-05
**Type:** implementation session ([[feedback-session-separation]] — beat-2 step 2, not planning)
**Branch:** `end-to-end-spike`
**Harness:** `~/StudioProjects/quant-spike/` (off-repo; `fetch_live.py`, `tune_opener_v5.py`,
`read_verdict.py`, `draw_anchors.py` all new)

## What this session was

Beat-2 step 2 of the Bonsai re-base ([`bonsai-pipeline-rebase`](../../plans/bonsai-pipeline-rebase.md)):
tune the opener's residuals and re-base the verdict surface E2B → Bonsai, host-side, no device.

It also produced a **standing methodology change** that matters more than either tuning result — see Part 4.

---

## Part 1 — the live-facts lever (new data source)

`fetch_live.py`, both retrievals keyless:

- **coordinates** — Wikivoyage `action=query&prop=coordinates&redirects=1` (the same title path the app
  resolves, so the coordinate is the one Haversine scores against). 10/10 resolved.
- **live weather** — Open-Meteo `/v1/forecast`, current + today's daily, `timezone=auto`.

The only decode is the WMO `weather_code` → its documented condition string — the same class of thing as
the listing parser's `type=eat → EAT` map: reading an API's own enumeration, not authoring content
([[feedback-ai-driven-choices]]). Everything else fed is raw numbers with units.

**It works.** v4 had Pip walking home through *"snow falling softly on the path"* at Igls **in August**,
straight from the Wikivoyage Climate prose. Fed the real weather instead, that became
*"watched the rain slide down the roof like silver beads"* ([[project-live-facts-lever]]).

Live weather **replaces** the climate prose rather than sitting alongside it — feeding both feeds a
contradiction.

---

## Part 2 — the opener (v4 → v5 → v6 → v7 → v9)

`tune_opener_v5.py` **imports** the locked v4 rather than editing it, and asserts its rebuild is
byte-identical to `tune_opener.rebuild_user`, so the baseline column is provably v4.

### v5 — the plan's changes, bundled

Dropped the scripted "head home" close, fed live weather + the real date, added S76's specifics rail.

**Ending variety solved, and termination *improved* rather than merely held.** v4 closes 6/10 on some form
of *walked home*; v5 and v6 are 10/10 distinct and grounded. Across all candidates, `ends_clean` went
22/30 → 29/30 — **the scripted ending was costing termination, not providing it** (v4's Tokyo ran past the
token ceiling on all three candidates).

**But three regressions**, all from one cause: v4's scripted close was doing **double duty**, marking the
ending *and* the story's arc. Removing it took both — 5/10 came back as a labelled gazetteer, tense
drifted to present, and *"real specifics from what you were given"* read as **produce** specifics
(an invented sign, `11:32`, `14 meters wide`, "the 1845 fire" when it was 1895).

### v6 — the correction, and where I went wrong

Restored the arc without re-scripting the event, named the past, **subtracted** the specifics push, and
moved the recitation fix upstream into the data (lean live block — no clock times, rounded temps).
Gazetteer 0/10, past tense 10/10, endings and termination held.

**But naming collapsed** — 56% of given stops named vs v5's 80%. Berkeley named none of four, writing
"the park", "a trail", "the garden" for three freely-nameable places. Prose with nothing named is mush:
the named things *are* the clue ([[project-clue-newness-locked]]), and without them the guesser has
nothing to work with (user, this session).

### Diagnosing it — three mechanisms excluded

Measured on existing data before changing anything. First the instrument had to be fixed: the `named`
metric required the **full** stop name as a substring, so *"At Rock Creek"* and *"watched Lincoln write"*
scored zero. Re-measured on distinctive tokens.

- **Leak rail bleeding into general name-avoidance** — refuted, and inverted. Stops whose names embed a
  forbidden term are named *more* (85–96%) than clean ones (47–77%).
- **Name length** — no support, reversed: v5 names 4-word-plus stops *more* (89%) than short ones (76%).
- **List position** — mild primacy in v4/v5, flat in v6/v7. Doesn't explain it.

What remained: **v6 is uniformly ~15–20pp worse on every cut.** A selective mechanism shows in one slice;
a uniform drop is the signature of **register**. v6's framing selects an impressionistic narrative voice
in which a common noun is idiomatic — "I walked through the park" is better prose than "I walked through
César Chávez Park". Naming is a *reportorial* register. And v5's *"real specifics from what you were
given"* is a register instruction in disguise, which is why it lifted naming uniformly.

**So shape and register are separate knobs, and I had been moving them together** — v6 changed shape
(list → story) and register in one move, then I blamed the register clause for a shape problem.

### v7 and v9

- **v7** made naming structural ("three of the places listed above, each one named"). It front-loads
  *coverage*, which is the S67 failure: length rose to 277w, termination fell to 20/30, naming only 63%.
- **v9** = v6's shape framing + v5's register clause restored verbatim. **Naming 71%, list-shape 0/30,
  termination 28/30, ungrounded numbers 7 (vs v5's 13).** The two were never in conflict — and the
  invented specifics were largely **the list's** doing, not the clause's: a list has no shape, so the
  model pads each entry with invented detail.

| | named | list-shape | terminated | ungrounded # | words |
|---|---|---|---|---|---|
| v4 (locked) | 71% | 0/30 | 22/30 | 2 | 256 |
| v5 | 80% | 5/30 | 29/30 | 13 | 216 |
| v6 | 56% | 0/30 | 28/30 | 5 | 230 |
| v7 | 63% | 0/30 | 20/30 | 6 | 277 |
| **v9** | 71% | 0/30 | 28/30 | 7 | 232 |

### A claim I got wrong

I recorded that Berkeley "reaches for the Golden Gate Bridge, which is not in its fed data" and banked an
observation about confabulated famous landmarks. **It is in the fed data** — César Chávez Park's listing
says *"the GG Bridge, and Mt. Tamalpais"* and Tilden Park's says *"vistas of San Francisco and the Golden
Gate Bridge"*. That was faithful use of a fed fact. The observation had no evidence behind it and is
withdrawn.

---

## Part 3 — the verdict surface (v1 → v6)

Six cases (one per band, plus the real S64 pair — Mexico guessed as Argentina 7,017 km and as Italy
10,237 km, both FROZEN), best-of-5. `read_verdict.py` ports `GUESS_VERDICT` and `buildVerdictUserMessage`
verbatim.

| | 2nd person | 1st-person subject | landscape confab | nickname | words |
|---|---|---|---|---|---|
| v1 E2B verbatim | 28/30 | 3/30 | 5/30 | 2/30 | 27 |
| v2 voice directive subtracted | 1/30 | 10/30 | 4/30 | 0 | 23 |
| v3 v2 + km fed as a gauge | 3/30 | 2/30 | 2/30 | 0 | 28 |
| v4 aim restored, one-sentence cap | 0/30 | 6/30 | 1/30 | 0 | 15 |
| v5 band gloss stripped | 0/30 | 1/30 | 2/30 | 0 | 12 |
| **v6 — TUNED** | **30/30** | **0/30** | 2/30 | 0 | 17 |

### The three captured failures, answered

1. **Landscape confab reproduces on Bonsai**, and the *"never describe the place guessed or the land in
   between — you have not seen it"* rail fixes it (5/30 → 1–2/30).
2. **LUKEWARM garble did not reproduce.** Coherent in every variant — an E2B artefact that dissolved with
   the model swap. Don't carry a rail for it.
3. **Far-band sameness is not prompt-fixable, and the km-feed hypothesis is disproved** — feeding the real
   distance *raised* cross-band overlap (0.05/0.00/0.13 → 0.20/0.24/0.23). The two FROZEN cases are the
   same band, so geometry genuinely says the same thing. **The fix is a band boundary in
   `GuessScoring.kt`** — FROZEN currently spans 5,000 km → ∞.

### Two decisions revised

**The second person is load-bearing for CORRECTNESS, not voice.** Removing *"warm and a little teasing"*
also removed the **addressee**, and Bonsai filled the empty subject slot with *itself* — 2nd person 28/30
→ 1/30, 1st-person-subject 3/30 → 10/30, producing *"I'm still warm, but not close enough to feel it"*,
which inverts the meaning. S65's de-friending **over-applied** to this prompt: the guesser is a **real**
addressee; it was the invented third party that was the problem. v6 restores "you" and forbids only the
nickname.

**The band gloss is load-bearing DATA.** v5 stripped it to a bare band word and every band collapsed to
*"The guess is far off."* — **including HOT, where that is wrong.**

### The design conclusion

A surface with **no facts to narrate** cannot be made good by prompt. This is the S76 data-density finding
in the negative, and unlike the clue tiers there is nothing to add — the verdict is by design forbidden
place, number and direction. **So keep the verdict short and geometric and let the ladder's clue, which
does have data, do the narrowing.** Input to Test 2.

---

## Part 4 — the methodology correction (the session's most important output)

**User, mid-session: "we need to be careful we aren't tailoring this to fit the test data… draw fresh
anchors for each pass… we need non-hardcoded solutions that fit all, rather than tailored solutions —
otherwise it's impossible to run this over any data with any degree of reliability."**

Correct, and worse than it looked: the v5→v6→v7→v9 lineage was tuned against the same ten anchors that
**v4 itself** was tuned on in S70 and that S71's L1/L2 reads used. Every scaffold in the lineage had only
ever seen one set. At n=3 candidates per place, single-place swings sat inside sampling noise and were
being read as signal. Banked as [[feedback-fresh-anchors-each-pass]].

### `draw_anchors.py` — fresh anchors, every pass

Mirrors the app's real data path so a draw is the same kind of thing the product would serve: pool from
the Guide/Star place categories via `list=categorymembers`; reject aggregate-type / `<4` listings / no
`{{geo}}`; Wikidata `wikibase_item → P17 → P37` for country + language; `balance_listings` with the app's
caps; L1 descriptions on stops; Open-Meteo weather off the `{{geo}}` coordinate. Drawn, never picked
([[feedback-dont-curate-anchors]]). Stamped output so draws are never overwritten. Backoff/retry added
after Wikimedia rate-limited the first attempt.

### The held-out evaluation — v4 vs v9, 10 unseen anchors, best-of-5

Buffalo/Downtown · Asheville · Wilmington (NC) · Norfolk Island · Keszthely · Visegrád · Cape Canaveral ·
Lynchburg · Kazincbarcika · San Diego/Balboa Park-Hillcrest. v9 evaluated exactly as tuned (wind still
numeric) so the scaffold was the only variable.

| | named | terminated | list-shape | closes on "home" | ungrounded # | words |
|---|---|---|---|---|---|---|
| v4 | 75% | 37/50 | 2/50 | 4/10 | 5 | 267 |
| **v9** | 78% | **43/50** | **0/50** | **0/10** | 3 | 254 |

**v9 is better or equal on every axis on unseen places → adopted.**

**But the naming advantage does not replicate.** 78% vs 75% is inside noise. On the fixed set I read v6's
56% as a collapse and spent three iterations chasing it; on fresh data v9 lands where v4 already was.
**That work was fitting the sample.**

**What replicates is the very first change** — dropping the scripted "head home": ending variety (4/10 →
0/10 closing on going home) and termination (43/50 vs 37/50; v4 had two places where *no* candidate
terminated). Those were v5's wins and they survived unseen data intact.

### Two things only a fresh draw could surface

**A flaw in the leak detector.** `forbidden_terms` split the anchor label into any token ≥4 chars, so
"Norfolk Island" forbade the word *island*, "Cape Canaveral" forbade *Cape*, "Buffalo/Downtown" forbade
*Downtown*, and "Wilmington (North Carolina)" forbade the literal strings `(North` and `Carolina)`. Most
flagged leaks were Pip writing "the island" about an island. **Fixed structurally, not with a stop-list**
(user: *"we don't want to hardcode out things"*): forbid the label's own **phrases** — slashes/commas
separate Wikivoyage title parts, parentheses hold its disambiguator — so single-word segments (Igls,
Roppongi, Algiers) still stand whole, which is what S71 wanted. Re-scored: v4 8→5, v9 9→8 flagged.

**Accepted by design:** a phrase that genuinely appears in the place's own material still flags — the
woodturner working *"with Norfolk Island pine"* is the real species name from the fed listing, the same
class as S76's Great Algiers Fire. A heavy clue we accept rather than mangle to mush (user).

**The language name leaking** — *"all labeled in clear English"*, *"Traditional Hungarian bread"*, *"a
model of a Hungarian oven"*. The old ten never exercised it. **User's reframe: this is not the defect —
the ideal is Pip writing the actual phrase in the real language and not naming the language.** That lands
on a known finding: native script is a **data-source** problem, not a prompt one — en.wikivoyage names
are romanized and native script is absent even from `alt`
([[project-linguist-signs-data-not-prompt]]). A retrievable route exists (each place resolves to a
Wikidata item, and P37 gives the language, so native-language labels are fetchable) — a Track-B data-layer
question, not a rail.

---

## Part 5 — the wind fix on a second fresh draw, and the noise floor

First application of the new rule: a **second** fresh draw (Pakse · Bangkok/Ratchadaphisek · Nature Park
Bulgarka · Kraainem · Traverse City · York · Chicago/Loop · Jensen Beach · Göttingen · Las Palmas —
markedly more diverse than draw A), used to test the one change left unread: **wind as a Beaufort word
instead of a figure**. Single variable — same anchors, same v9 scaffold, identical weather, only the wind
representation differs.

| | km/h cited | wind number | wind mentioned | parrots fed phrase | terminated |
|---|---|---|---|---|---|
| numeric | **1/50** | 1/50 | 50/50 | 0/50 | 47/50 |
| Beaufort | 0/50 | 0/50 | 48/50 | 0/50 | 44/50 |

**The problem it was built to solve occurs once in fifty on unseen data** (Kraainem: *"just a whisper of
17 km/h"*). It was inferred from two sentences on the old fixed set — overfitting, a second time. The wind
narrates fine without a number either way (*"the wind carried the scent of wet stone and pine"*), and the
Beaufort phrase is never parroted. **Not adopted; `wind_words` defaulted back off**, kept behind the flag.
(Beaufort did show fewer ungrounded numbers, 8 vs 14, and fewer leaks, 4 vs 7 — unmotivated secondary
differences, not a reason to ship a change whose premise failed.)

### The noise floor — the session's most useful number

Re-scored with **one identical metric** across every run:

| draw | v4 | v9 |
|---|---|---|
| tuning set | 73% | **73%** |
| held-out draw A | 75% | 78% |
| fresh draw B | — | 58% |

**Same scaffold, ~20pp swing purely from which places were drawn.** And on the tuning set under a
consistent metric **v4 and v9 name identically (83/114 each)** — the naming difference I chased through
three iterations is zero there and 3pp on draw A, against a ~20pp draw-to-draw spread.

⇒ **At n=10 anchors, treat any naming difference under ~20pp as nothing.** Resolving a real naming effect
would need far more anchors per draw, or one scaffold averaged over several draws — a cost that itself
suggests naming is not the axis to tune on. **v9's adoption stands, but on the right grounds: ending
variety and termination, both of which replicated on unseen data. Naming was never the reason.**

---

## Part 6 — the closing human read (v9 on draw B)

A last read of the adopted scaffold on the freshest unseen anchors, in draw order, unfiltered
([[feedback-good-clue-not-no-defects]] — the read is the verdict). **The good ones are genuinely good:**
Göttingen is the standout (Bismarck Tower, the Stadtwald, Albanifriedhof, *Gauss's grave*, Georg-August
students, Döner at Kebab King — a real day with six nameable clues in it); Nature Park Bulgarka and Jensen
Beach hold up too. Four observations to carry, none acted on:

1. **The naming failure recurs on fresh data — and it is DATA-driven, not scaffold-driven.**
   Bangkok/Ratchadaphisek names **0/4** ("the MRT station", "the Permanent Exhibition Hall", "the ice
   skating rink" — it reads as anywhere); York 1/4, Las Palmas 1/4. So Berkeley was not a fixed-set
   artefact, the failure is real. But the noise floor (Part 5) says it varies with **the place and its
   listings**, not with the scaffold — which is exactly why no scaffold change could move it. **Reframes
   naming as a data problem**, belonging with the region-tier discrete-facts need, not with prompt work.

   *What the fraction is:* the denominator is the stop names fed in the prompt (up to `ITINERARY_STOP_CAP`
   = 4, under "Things you saw and did today:"); the numerator is how many of those the model wrote. It says
   nothing about content quality — Bangkok's opener is full of concrete detail, it just hangs that detail
   on "the MRT station" rather than on the four places it was handed.

   *One qualifier, checked:* Bangkok's `Thai Life Permanent Exhibition Hall` embeds the forbidden **language**
   name, and the model wrote "the Permanent Exhibition Hall" — dropping exactly the forbidden part. That is
   the leak rail and the naming instruction genuinely colliding, and the model resolving it correctly, not a
   failure. It does **not** generalise: across draw B, stops embedding a forbidden term are named **more**
   (5/7 = 71%) than clean ones (14/33 = 42%) — the same inversion measured on draw A — so the rail is not
   the cause of the shortfall. Bangkok's other three stops are freely nameable and simply weren't named.

2. **Las Palmas breaks the scaffold outright** — present tense *and* second person throughout ("the heat
   press into *your* skin", "*You* sip from a glass"), against an explicit *"The day is done: write it in
   the past"*. One clear miss in ten. Watch whether it recurs on later draws rather than adding a rail for
   a single instance (Part 5's lesson).

3. **Invented signage survives an explicit rail** — Chicago's brass plaque *"1899 — Still in business"*, a
   lens labelled *"Frost-Resistant 1962 Model"*, a sandwich note; Bangkok's *"SFX Cinema – 2007"*. v4's
   SYSTEM already forbids invented signs, notices and dates, and it still happens. Reads like the **1-bit
   floor** (same shape as S70's residual), not a fixable rail.

4. **Temperature recitation persists** — Kraainem: *"as the heat climbed past 21°C"*. It is the one number
   left in the feed after the clock times were dropped, and the wind test showed removing a number costs
   nothing narratively. **The cheapest remaining data-side experiment** — but it occurs 1/10 here, so run
   the occurrence check first (Part 5).

5. **Detail-stapling from list adjacency — a prose-blob failure, and the clearest one yet.** Bangkok's
   closing line: *"a rink that had no name, just a red stripe and a faded sign: SFX Cinema – 2007"*.
   **Three separate listings collapsed into one object.** The mall listing says *"built on top of the MRT
   station … offers a branch of SFX Cinema, a gym and an ice skating rink"* — cinema and rink are two
   facilities in one sentence, and the model fused them, hanging the cinema's name on the rink. `2007`
   comes from a **different listing entirely** (*"Muangthai Ratchadalai Theatre — Opened in 2007"*). The
   tell is that it half-knew: it registers *"a rink that had no name"*, then supplies one from the nearest
   available text.

   This is a known class — S57 logged it at the E2B armature floor as FORAGER "stapling two details" and
   wrote it off as base capacity. **It reproduces on Bonsai.** What is new is *why this listing was
   vulnerable*: that one description packs seven-plus distinct entities into flowing prose (9 floors of
   shopping, 3 of beauticians, 2 of schools, languages, yoga, music, taekwondo, a cinema, a gym, a rink),
   giving the model no structural signal that they are separate things — so adjacency reads as association.

   Related, same place: **the leak rail can empty a listing outright.** `Thai Life Permanent Exhibition
   Hall`'s description is ~10 instances of *Thai / Thailand / Thais*, all forbidden, so Pip's richest
   material was unusable and that paragraph filled with generic temple imagery instead.

**The data observation worth more than any of them:** York drew outlet-mall and Winter-Wonderland listings,
so Pip wrote an outlet-mall day — very little of York in it. **The opener is only as locatable as the
listings that got drawn.** That is S76's "richness is data density" surfacing in the opener.

**And the convergence:** this session produced **three instances of one underlying problem — prose blobs
where discrete facts were needed.** S76's California weld (name-stripping fragmented prose into a fake
"Wetsuits cuisine"), Bangkok's Thai-saturated listing (the rail emptied the prose), and Bangkok's adjacency
weld (one prose sentence merged into one object). All three are the same argument the region tier reached
independently, and the clearest case yet for the **multi-source structured data layer** that the
agentic-retrieval probe gates.

---

## Rule audit

- Model's own voice throughout; the one restored element in the verdict is an **addressee**, not a register.
- No hardcoded content: the WMO/Beaufort decodes read API enumerations; the landscape/direction word lists
  are **detectors in a throwaway harness**, never filters in shipped code; the `forbidden_terms` fix is
  structural title-parsing, not a curated list of nouns to ignore ([[feedback-ai-driven-choices]]).
- Simple directives, no justification, no invented recipient ([[feedback-prompts-instruct-not-explain]]).
- v4 imported and asserted byte-identical rather than edited.

## Artefacts (off-repo, `~/StudioProjects/quant-spike/`)

`fetch_live.py` · `draw_anchors.py` · `tune_opener_v5.py` · `read_verdict.py` · reads
`read_opener_v5*.md`, `read_verdict*.md` · caches `out/live_cache.json`, `out/place_pool.json`,
`out/prompts_fresh_s77held.json`, `out/live_fresh_s77held.json`, `out/*_candidates*.json`

## Next

The **Bonsai tool-use / agentic capability probe** — its own cheap host-side session, before the Track-B
data-layer design locks ([`agentic-retrieval-pcc`](../../plans/agentic-retrieval-pcc.md)). Then **Test 2**
(bench ladder build + playtest), then **Track-B**.

Carried forward:
- **Every pass draws fresh anchors** ([[feedback-fresh-anchors-each-pass]]) — `draw_anchors.py` is the tool.
- **The noise floor:** at n=10 anchors, a naming difference under ~20pp is nothing. Don't tune on naming.
- **Naming is a DATA problem** (Part 6) — it tracks the listings drawn, not the scaffold; York's outlet-mall
  listings produced an outlet-mall day. Belongs with the multi-source data layer, not prompt work.
- **Watch, don't rail (single instances so far):** the Las Palmas present-tense/second-person break (1/10);
  the temperature figure being recited (1/10 — the cheapest remaining data-side experiment, occurrence
  check first). **Likely the 1-bit floor:** invented signage persists despite an explicit rail.
- **Split the FROZEN band** in `GuessScoring.kt` (5,000 km → ∞ is the S64 sameness).
- **Verdict stays short; the ladder's clue does the narrowing.**
- **Native-language phrases** as a data-layer want (Wikidata labels via P37), not a prompt rail.
- **Settled, don't revisit:** wind-as-Beaufort-word — tested on a fresh draw, premise didn't replicate
  (1/50 vs 0/50), not adopted, default off.
