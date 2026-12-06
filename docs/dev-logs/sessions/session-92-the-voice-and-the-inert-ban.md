# Session 92 — the voice would not move, the ban was never the lever, and the gate is a failure test

> Follows [`session-91`](session-91-the-wind-and-the-verb.md). Plan:
> [`session-92-the-voice`](../../plans/archive/session-92-the-voice.md). Five batches on the emulator CPU tier
> (`Wend_Bonsai`, API 37) across **four independent fresh draws**, 50 openers, plus host-side
> measurements over the 100 records now carrying the shipping prompt.
>
> **Both prompt arms were rejected and nothing about the opener's wording changed.** What the session
> produced instead is a corrected diagnosis, a measured noise floor that retires a whole class of
> future arm, and the one structural change the data did support.
>
> The user's framing, unchanged: **we are not optimising for CPU speed** — the axis is *does each
> opener read well and give real clues to the location*. Two rules were added to it this session, both
> the user's: **a list is good for guessing but isn't telling a story — it is a 50:50 split between
> content and style** ([[feedback-list-vs-story-5050]]), and **levers won't always work; if we look for
> 10/10 we will be disappointed** ([[feedback-levers-are-partial]]).

## 1. THE SIMILE ENGINE — rejected twice, and the position measurement was descriptive only

S91 measured 177 similes across 60 openers, **72% in a trailing clause and 93% needing a comma in
front of them**, and concluded that sentence shape was a plausible lever. Two arms tested it.

**Arm 1a — *"Short sentences — one thing in each."*** Ten fresh anchors, menu-matched.

| | baseline | arm |
|---|---|---|
| mean sentence | 22.1 w | **13.3 w** |
| commas / sentence | 1.63 | 0.80 |
| similes | 18 | 13 |
| named | 31 | 33 |
| stops | 1,1,3×8 | 1,1,3×6,**9,11** |

The mechanism moved hard and naming — the cost S91 predicted — did not. But the obeyed half broke:
**Helsinki ran to nine stops, truncated, and leaked the town name outright** (*"The building is in the
centre of Helsinki"*); **Ventura ran to eleven**, listing the menu flatly and dropping the connective
tissue that made its own negations coherent (*"I didn't eat at the Sushi House. The fish were
fresh"*); Gothenburg shrank from a concert hall, a river and Liseberg to 52 words about a sausage.
Three records ignored the clause entirely (26–29 w/sentence).

**The arm also could not attribute its own result** — the S91 fault repeating. It changed sentence
LENGTH and one-thing-per-UNIT together, and *"each"* is ambiguous between sentence and **stop**; the
blow-outs read exactly as *one thing per paragraph*, colliding with *"three stops, two or three
sentences each"* two clauses earlier.

**Arm 1b — *"Short sentences."*** The single-variable version, and the weaker instruction, which is
the right direction under the freedom-vs-form tension. A second fresh draw, both sides on it, one
anchor excluded (Bedugul's pins drifted 2 → 0, which changed which cells were *viable* and therefore
changed its ANGLE — a different instruction, not a different arm).

| | baseline | arm |
|---|---|---|
| mean sentence | 27.3 w | 17.7 w |
| stops | 23 | **32** |
| `clean` | 7/9 | **3/9** |
| leaked records | 2 | **5** |
| named | 18 | 24 |

**The decisive test:** on identical menus, **Johor Bahru went 3 → 7 stops and truncated, Kanazawa
3 → 6**, while Canberra's thin 1-stop baseline went 1 → 3. The clause pushes stop count in *both*
directions — it rescues thin openers and detonates healthy ones — and the extra stops get filled with
weaker material (*"a jar of b"*, *"leaves turning gold in the autumn wind"* on 21 August, a *palace*
that does not exist; Johor Bahru wandered into **Singapore Zoo and Bukit Timah Hill**).

### The correction that matters more than either arm

**Similes never moved.** Measured per 100 words — the rate a reader actually meets — they ran
**1.09 → 0.97** on draw 1 and **1.26 → 1.34** on draw 2. Opposite signs, both small. Draw 1's apparent
win (*"one per 4.2 sentences → one per 7.7"*) was an artefact of cutting the same prose into more
sentences: same similes, same words, more full stops between them.

⇒ **Do not read a per-sentence rate as a per-prose rate when the instruction changes sentence
length.** The S91 finding that 72% of similes sit in a trailing clause describes *where* they sit; it
does not identify what puts them there. The engine is deeper than syntax, which is the outcome the
plan named in advance — so this is taken as the answer and **no third phrasing was tried**.

⇒ **Form-enforcement at this model's floor costs the day's structure whatever the wording.**

## 2. THE ENUMERATED BAN — inert, reverted, and the target was misdescribed

The hypothesis: the system prompt forbids *"no made-up dishes, signs, notices, dates, addresses,
prices, or history"* and the openers invent in the ban's own order, so the enumeration is a vocabulary
handout — the S86 mechanism that leaked the term the country rail named.

**A declared departure from the fresh-anchors-both-sides rule.** For an event this rare a 10-record
paired baseline is *weaker* than the 100-record multi-draw corpus we already hold, so the arm ran at
**n=20 on two fresh draws** and was read against every prior record carrying the enumeration
(**n=100**). Said out loud, as the plan requires; the cost is that non-rare metrics are not
menu-matched, which this arm had no reason to touch.

| | enumerated (n=100) | bare rule (n=20) |
|---|---|---|
| **any** invented artefact | 31% | 25% |
| invented document (sign/plaque/notice/quote) | 21% | 15% |
| invented content (a number not in the feed) | 12% | 15% |
| month contradicting the fed date | 3% | 0% |

Expected 6.2 flagged records under the baseline rate; **observed 5. No effect, and no cost** — stops 27
and 28 of a possible 30, `ends_clean` 19/20. **Reverted**, since a removal the read does not earn goes
back ([[feedback-removal-establishes-cause]] applies symmetrically), and 14 tokens of prompt budget do
not outweigh a standing rule when the budget is not binding.

### The finding worth carrying: it is not inventing facts, it is inventing DOCUMENTS

Checking every flagged item against the prompt that produced it, almost all of the "invented" facts
were **fed**: `1945`, `1738`, `1956`, `1886`, `Quaker Oats`, `The Oldest House`, `manatee`, `Kayak
fishing`. The model takes true fed material and wraps it in an invented carrier —

> *"a wooden plaque said '1738 – First free black settlement in America'"*
> *"the academy sign, the one that said 1956"*
> *"a note: 'Kayak fishing starts at 4 PM. Watch for manatee near the inlet.'"*

Genuinely invented content runs at **12%**, not the 31% a naive regex reports. **A future arm must
target the framing device, not the facts**, and must be sized for a ~21% base rate — which n=10 cannot
see. The regex is a proxy and one of its patterns was already known-dirty (it caught *"33.44"* metres
as a clock time), so every hit was hand-verified against the feed.

## 3. THE VIABILITY GATE — built, and it is a failure test rather than a ranker

`ITINERARY_ATTEMPTS` stays **1**. The gate asks one yes/no question — *did it write a day at all* — and
spends a second generation only on a no; **if the retry also fails the bar, the first opener is kept**,
so nothing is ever chosen on a quality proxy. The user's rule holds: *we cannot code for "best", only
gate failure.*

**The threshold is read off the corpus.** Over 100 recorded openers carrying the shipping prompt the
stop distribution is sharply bimodal — **14 at 1 stop, 1 at 2, 73 at 3**, tailing to 8. The gate fires
**15/100 = 15%**, against the ~67% of generation time best-of-3 cost. **All 15 are `ends_clean`** — the
model finished its sentence and stopped after one paragraph, which is exactly why no existing counter
caught them (`clean` and `ends_clean` both pass on a 75-word unplayable opener).

**Why stops and not the plan's proposed test.** Their 44–117 word range overlaps healthy openers, so
`words < 100` misses a 1-stop opener at 117 w; and `named < 2` would retry **seven full-length
three-stop openers** (Sendai 189 w, Little Rock 184 w) — a quality ranking, the thing the rule forbids.
At n=70 there was nothing at 2 stops, making `< 3` and `< 2` look interchangeable; **the hundredth
record (St. Louis, 2 stops, 171 w) is precisely what `< 2` would have missed.**

**`stopCount` counts non-blank LINES, not blank-line-separated blocks** — and this is not pedantry. It
corrupted this session's own arm-1 read before it was caught: Visegrád and Vienna wrote three stops
separated by single newlines and a block count scored them as one. Under the gate that would fire on
healthy openers and burn a generation for nothing. Seven tests lock the separator variants down.

## 4. The methodology findings — the most reusable output of the session

- **The stylistic-count noise floor, measured incidentally and cheaply.** The two arm-2 batches ran the
  **identical prompt** on consecutive fresh draws and produced **17 then 28 similes** per ten openers —
  a 65% swing. Any future opener arm resting on a count of a stylistic feature at n=10 is unreadable by
  construction. This retires the whole class, and it independently confirms that arm 1's 18 → 13 was
  inside the noise.
- **The same batches ran 5/10 and 0/10 on the invention counters** — the rare-event equivalent of the
  same lesson, and the reason the n=100 corpus baseline was worth building.
- **A pin-set drift can change the ANGLE, not just the menu.** `OpenerAngle.rotating` filters cells by
  viability before the round-robin, so an anchor that loses its pins between two runs can be handed a
  different cell. This is a *new* confound class for menu-matched replays — the control check must
  compare `opener_angle`, not only the menu ([[feedback-verify-the-control-is-held]]).
- **Live weather drifts between arms** and is expected; a date can flip too, where the anchor's local
  timezone crosses midnight during a batch (Ventura, Thursday 20 → Friday 21 August).

## 5. Verified

**260 tests green** (was 252; +7 `StopCountTest`, +1 ban invariant). Every arm string kept byte-exact
and re-runnable — `SHAPE_S92`, `SHAPE_MIN`, `SHAPE_NONE`, `BAN_ENUMERATED`, `BAN_PLAIN` — with the
shipping prompts byte-identical to S91's adopted form (the only source change is where the string
concatenation splits). Records in `docs/test-results/session-92/`: `baseline`, `shape-arm`,
`baseline-draw2`, `shape-min`, `ban-plain`, `ban-plain-b`, plus both anchor captures.

## 6. Carried

- **The gate has not yet been observed firing on device** — built and unit-tested, but no batch has
  been run since it landed. First job next session, or a ten-game batch whenever convenient.
- **Invented documents at ~21%** — the real target, now correctly described. Needs an arm sized for it.
- **`the air (was) thick with…`** — still opening ~25% of openers; by the noise floor above, not
  readable at n=10 either.
- Unchanged from S91: **false pins** (relocated listings, welds) · **the extent problem** · **does
  naming a pin move a PLAYER** (still explicit-request-only, [[feedback-guesser-eval-explicit]]) · the
  **leak-rail vs guessability tension** · **more rotation cells** (`landform` 24/40, `religious
  building` 19/40, `museum` 17/40 — a cell arrives with the channel that gates it, or it does not
  arrive).
