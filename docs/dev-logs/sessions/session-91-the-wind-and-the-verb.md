# Session 91 — the wind was never ours, and the close's verb was doing the work

> Follows [`session-90`](session-90-the-gate-and-the-rotating-key.md). Plan:
> [`session-91-opener-quality`](../../plans/archive/session-91-opener-quality.md). Five batches on the emulator
> CPU tier across **three independent fresh draws**, 50 openers, plus two host-side measurements over
> the 60 recorded S90 records. Two arms answered, one arm rejected and re-run correctly, two
> structural changes adopted, and one form confirmed on unseen places.
>
> The user's framing, carried from S90 and unchanged: **we are not optimising for CPU speed** — the
> axis is *does each opener read well and give real clues to the location*.

## 1. THE WIND BULLET — dropped, and the wind stayed

The last untested lever. Both weather *instructions* had already been removed in S90 with wind
holding 10/10 each time; per fed bullet the wind figure was used 10/10, the condition word 6–7/10,
a temperature figure 0–1/10. So the bullet itself was the only remaining candidate.

Ten fresh anchors, menu-matched, `- wind N km/h` the only difference:

| | wind fed | **wind dropped** |
|---|---|---|
| openers mentioning wind | 8/10 | **7/10** |
| total mentions | 17 | 12 |
| words (mean) | 182 | 172 |
| `ends_clean` | 9/10 | **10/10** |

**Wind persists with nothing feeding it** — *"just the wind and the echo of footsteps"* (Aberdeen),
*"the wind howled through the ancient kiva"* (Mesa Verde), *"watched the wind stir the rusted iron
gate"* (Zalaegerszeg). It is the model's own register, the same answer `walk` gave (0/27 from our
scaffold in S90). **No data change will ever touch it; only a structural one will.**

**What the drop earns is small and real: the fed figure can no longer be recited.** Measured across
corpora, the figure came back verbatim 1/59 in S90 and 1/9 in this baseline — *"The wind was
light—just one km/h—like something brushing past the edges of the trees"* — which is bad prose about
a non-fact at a median 9 km/h. Nothing shows the bullet load-bearing, so it stays out.

**A `clean` 9→5 and leaks 0→5 swing in the same arm was NOT attributable and was not treated as
one.** Two reasons, both checked before reading anything into it: **the seeds differ between runs**
(they are drawn per game, so a menu-matched pair is not a sample-matched pair), and **4 of the 5
leaked terms were in fed names** the scaffold's own first rule permits writing — `Letchworth State
Park Visitors Center`, `National Museum of Tanzania`, `Matsue Vogel Park`, `Norfolk Island National
Park`. S89's menu leak, arriving again.

## 2. THE CLOSE — the arm was wrong, the re-run was right, and the VERB was the variable

### 2a. The two-variable arm, run and rejected

S90 left the close as the second arm: keep the target, give up the content word `saw` (fed 60/60,
echoed 43/60). Which word to use was **measured rather than argued** — over the 80 recorded openers
whose prompts all carried the same close:

| word | fed in | echoed into the openers |
|---|---|---|
| `saw` | 60/60 | **43/60** (58 uses) |
| `real` | 60/60 | 9/60 |
| `things` | 60/60 | 1/60 |
| `last` | 60/60 | 1/60 |
| **`detail`** | **60/60** | **0/60** |

`detail` is handed over in every prompt (the system's *"not a diary and not every detail"*) and comes
back never — a word that can only be read as an instruction cannot be echoed as prose, which is the
entire failure mode. `last` behaving identically is why *"with your last sentence finished"* survives
verbatim.

So *"Close on something you saw, then stop"* became *"End on one detail, then stop"*. Ten anchors,
menu-matched:

| | v11 close | **End on one detail** |
|---|---|---|
| words | 1,425 | **2,236 (+57%)** |
| stops (paragraphs) | 24 | **40** |
| `saw` | 5 | **5** |
| `detail` echoed | — | 0 |
| `clean` · `ends_clean` | 9 · 10 | 8 · 9 |

`detail` behaved exactly as predicted. **`saw` did not move**, so the thing the arm existed to stop
was not happening in the baseline either — and against that it cost the piece its shape. Sendai ran
to **eight paragraphs and truncated**, Newport to six, Puerto Vallarta collapsed into comma-spliced
listing entries with prices (*"Tacos Chilo at Calle Honduras/Colombia, M$6 small taco, sat in the
fr,"*). Rejected.

### 2b. THE MISTAKE, AND THE FINDING IT BOUGHT

**The arm changed two things: the object (*"something you saw"* → *"one detail"*) and the verb
(*"Close on"* → *"End on"*).** `Close` is itself a termination word sitting next to *"then stop"*, so
the blow-out was at least as consistent with losing the verb — and the arm could not tell them apart.
That is the same single-variable discipline S86 was burned by, failed inside a session whose opening
rule was about attribution.

The re-run held the verb and changed one clause. Three closes, identical menus, identical cells:

| | v11 close | End on one detail | **Close on one detail** |
|---|---|---|---|
| words | 1,425 | 2,236 | **1,544** |
| stops | 24 | 40 | **27** |
| `saw` | 5 | 5 | **1** |
| similes | 29 | 33 | **24** |
| `air thick with` | 2 | 5 | **2** |
| `clean` · `ends_clean` | 9 · 10 | 8 · 9 | **8 · 10** |

**The length belonged to the verb.** Hold `Close` and the shape returns to baseline; and with the
verb held, the object swap finally does its job — **`saw` 5 → 1**. Adopted.

**Watch item:** `detail` echoed once in ten as a close target — Sendai's *"a single red lantern
flicker in the courtyard—**just a detail**, like a breath in the cold"*. It was 0/60 while the word
sat in the system prompt as a negation; promoted to the target slot it came back once. The tic
mechanism starting, small but real. It did **not** repeat on the confirmation draw (0/10).

## 3. THE SIMILE ENGINE — measured, not built (the plan's gating question, answered)

The plan required a measurement before any lever: do the similes ride trailing clauses, or sit in the
sentence's spine? Over the 60 S90 records — **177 similes, 59/60 openers, 3.0 each, 0.35 per
sentence**:

| where it sits | n | share |
|---|---|---|
| **trailing clause** (after the last comma, unbroken to the full stop) | 128 | **72%** |
| mid-sentence (commas both sides) | 36 | 20% |
| main clause (no comma before it) | 13 | **7%** |

**93% require a comma in front of them.** By family: appositive `like a/an/the…` **84 (47%)**, other
`like…` 58 (33%), sensory-verb predicates (*smelled/felt/looked like*) 35 (20%) — and the trailing
pattern holds inside all three (56/84, 47/58, 25/35). Simile-bearing sentences run **28.0 words
against 22.9**, though that gap is near-tautological since the simile supplies the extra words. Only
**12%** land in the opener's last sentence, so this is not the close's doing.

⇒ **Sentence shape is a plausible lever and a word-level ban is not** — 93% of these hang off the
spine rather than forming it. The caveat stands: position shows where they live, not that
constraining shape kills them; they could migrate into main clauses. **That is an arm, not an
argument, and it was deliberately not built this session.**

## 4. THE PIN DEDUP — 52%, and the rule that must not ship

S90 found anchors feeding the same place twice. Measured over the 110 recorded pin-bearing games
(S90 + S91): **a pin's own name is already a listing name in 57 of them, 52%** — a duplicate line
spending the slot the gate proved is worth ~60% naming.

**Exact match only, and that is measured, not cautious.** A containment rule would drop 35 further
pins, and the pairs say what they are: *Golden Gate, **Vladimir*** and *Dormition Cathedral,
**Vladimir*** both vanish because some listing is called *Vladimir* — the two best pins in that game.
That is the filter drifting into a curated database ([[feedback-watch-creeping-curation]]). The
shipped rule matches on `label` OR `title` (the sitelink carries disambiguators — *San Gervasio* vs
*San Gervasio (Maya site)*) after normalising case, punctuation, a leading article and parentheticals,
and it is pinned by a test asserting the Vladimir pins **survive**.

**The plan's other pin item died on contact with the data.** *"Feed 2–3 pins, not six"* assumed a
long tail: the fetch actually returns a **median of 3**, with only **4 of 40** games at six or more.
Not adopted — there is nothing to trim.

## 5. WHAT THE CODE ENDS THE SESSION AS — the final form, confirmed on a fresh draw

| | |
|---|---|
| close | *"Close on one detail, then stop — with your last sentence finished."* |
| wind bullet | **out** (`FEED_WIND = false`) |
| pins | deduped against the menu, exact-name match |
| `WATER` cell | *"starting at the water's edge"* (was *"starting with the water"*) |
| unchanged | v11 system · task minus the weather clause · rotation of 5 gated cells · `PinPlacement.FIRST` · `ITINERARY_ATTEMPTS = 1` |

Ten places it had never seen: **31 stops, mean 206 words** (historical band 172–228), **`ends_clean`
9/10**, similes 24, `detail` echoed 0, and **wind in 7/10 openers with no wind fact fed** —
reproducing §1 on unseen anchors. Both structural changes worked as built: `WATER` gated on a lake
and Hamamatsu opened *"I stood at the edge of Lake Hamana"* (no water tower); Kununurra's only pin
was `Mirima National Park`, also a listing, so it fed **zero** pins instead of the same name twice.

`clean` 6/10 is not readable at this n — all four leaks trace to fed names, and across six batches on
near-identical configs the leak count runs **0, 5, 1, 2, 2, 4**. The draw's exposure was measured
too, and it is *lower* than draw 2's (7/10 anchors with the town name inside a fed name, against
9/10), so the count is not tracking what was handed over.

**The read: five strong, three flawed, two failures.** Valletta, Easter Island, Puncak,
Százhalombatta and Hamamatsu hold up — Valletta closes on *"bought a small notebook from the Meli
Bookshop — leather binding, with a faded blue cover — and left it on the bench"*. Hyden, from the
close batch, is the session's best: *"The mozzies were buzzing by the kiosk when I walked back."*

## Carried, unresolved

- **THE VOICE, untouched and now the whole problem.** Similes at one per ~2.9 sentences with 93%
  riding commas, and **`the air (was) thick with…` opening a paragraph in 25% of all 60 S90 records**
  (3/10 on the confirmation draw). Nothing this session was aimed at either, and nothing moved them.
- **The thin opener — a sampling failure, not a prompt one.** Washington D.C./East End produced **75
  words, one stop, one place named** off an 18-item menu; San Diego produced **58, 231 and 44 words
  across three closes on the identical menu**. A 5× swing from the seed alone. This is the visible
  cost of `ITINERARY_ATTEMPTS = 1` and is recorded, not re-opened.
- **Invented documents.** Crawford wrote three: a sign reading *"Crawford Co-op, 1909"*, a diary
  quoting *"We lost the horse at the mill"*, and a playbill for *"Summer Revue: August 20"* — the
  invented-signage class, against an explicit rail, and the one that leaked the town.
- **The `Name — ` header format**, four times in fifty — the fed menu's own line shape coming back as
  prose (Aberdeen, Singapore ×2, Kununurra).
- **The leak rail is blind to states and regions.** *"the first real **Texas** brew"*, *"in
  **Clinton, Arkansas**"* — neither flags, and for a player a state is most of the answer.
- **False geography with real names** — *"La Lombarda in the heart of **Glasgow**"* on an Aberdeen
  game, the sea breaking on landlocked Bangkok/Ratchadaphisek, a *"faded kilt"* in the Negev. Worse
  than a leak: a confident falsehood a player can chase.
- **Date confabs against a fed date** — Newport's *"a cold April day"* and Hamamatsu's *"the second
  day of September"*, both on 20–21 August.
- Still open from S90: **false pins**, the **extent problem** (Valletta was fed Simar Nature Reserve,
  in Mġarr), **does naming a pin move a PLAYER** ([[feedback-guesser-eval-explicit]]).

## Method notes

- **The session broke its own opening rule and caught it in the read, not in review.** §2's arm was
  two variables; only the re-run separated them. The rule that made it visible: a result must be
  attributable to one change, and *"it looked strictly better in theory"* is not attribution.
- **Fresh anchors per arm, both sides on that draw** (user, mid-session): *"we should make sure we are
  randomising the places between runs — danger of overtuning creeping in."* Three independent
  captures this session; no arm inherited a baseline from an earlier draw. The one exception is
  deliberate and stated — the three closes share draw 2, because that comparison IS the arm.
- **Seeds are drawn per game**, so menu-matched is not sample-matched. Worth remembering before
  reading a 10-anchor difference on any noisy axis.
- **Two counters of mine were wrong before they were right**: a `wind` substring matched listing
  descriptions (reported 2/10 fed, actually 0/10), and a containment dedup over-counted duplicates.
  Both were caught by checking the examples rather than the totals.
- Records: `docs/test-results/session-91/` (five batches, three draws). **252 tests green** (was
  248). Every arm byte-exact and re-runnable: `CLOSE_V11`, `CLOSE_S91`, `CLOSE_MIN`, `FEED_WIND`,
  `WEATHER_V11`, `PLAIN`, the rejected lean base.
