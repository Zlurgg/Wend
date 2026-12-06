# S123 — THE MASK HELD ITS FIRST HUMAN READ, AND EVERYTHING AROUND IT FAILED

**735 tests** (21 `androidApp`, 714 shared), **706 on Kotlin/Native**. Eleven commits, **30 played
games** — 10 by hand across three rounds, 20 in two ladder batches — one new record field, two new
readers, and **nine defects, of which the mask was none.**

The session was scoped as a playtest of the mask and that is exactly what it delivered: the mask is
fine, and reading a whole thread with a person's eyes found the game around it. **Every finding below
came from a human read; not one of them is visible to a counter that existed at the start of the day.**

---

## 1 · The mask passes — 0 rail misses in 30 games

`arm_rails.mask_answer_terms` verified true on every game before anything else was read, because
tapping the app icon drops `-arm mask` and S122 lost a game to exactly that. Run against the
simulator's pre-existing records the check reported **10 of 10 prior games as non-mask**, so the trap
is still armed and now caught mechanically.

Where the mask fires it reads as a hidden word, not as breakage:

> *"I was in ███. The Pantheon was still a church, and it was still silent."*
> *"…the history of ███ during the war."* · *"…being in ███, a country that has a rich and complex
> history."*

**Two partials, neither a rail miss and both worth knowing.** `Kret` printed inside *"the city of Pak
Kret"* against the answer **Ko Kret**, and `glacier` against **Fox Glacier** — the answer's own
distinctive word surviving inside a *different* name. No rail was ever going to catch those, and the
first is a genuine giveaway: the same game also printed *"the Big Bangkok Canal"*, and the player won
on guess one with a pin in central Bangkok.

**What is still untested: a covered clue.** Across 48 served clue rows in the confirming batch, **zero
carried a block.** The kickoff's third question — *is a covered clue still playable* — has no evidence
yet, because no covered clue has ever been served.

## 2 · The record now holds what the screen held

*Nothing records a display-only transform* (S115 → S122): `clue_reveals[].text` held `Canberra` where
the screen held `███`, so *"did a term print in the clear"* was unanswerable from a pulled record and
could not be recomputed offline either — `forbiddenPhrases` is Kotlin policy and `read_ladder.py` is
not.

`masked_text` and `masked_opener_text`, both **null off the mask arm**, so a null reads as *this game
covered nothing* rather than *nothing needed covering*. The clue field is the snapshot at **serve**
time, the most-covered state that text is ever in; the thread un-covers as rungs fall, so a term
blocked in the record is by design in the clear later.

The rung→severity mapping moved out of `GameState.hiddenPhrases` into `resolvedSeverityAt`, so the
recorder asks the projection's question rather than keeping a second copy of the staircase (S114). The
`hidden` parameter on `servedClueRecord` is **required, not defaulted** — an omitted list would
silently record an unmasked string as the display copy.

## 3 · THE VERDICT WAS TELLING WRONG GUESSES THEY WERE RIGHT, AND THE PROMPT WAS THE CAUSE

The worst surface in the game, and the user named the mechanism before I found it: *"the guess
response isn't recognising the shape of the game / level the answer is at."*

`buildVerdictUserMessage` handed the model the band NAME and a scale gloss and ended **"React to that
warmth."** So it read the metaphor as literal weather —

> *"Cold is cold. You're way off."* · *"Ah, cold. That's quite the contrast to the warmth I've been
> experiencing."* · *"It's a bit too warm for the spot I'm in."*

— and, worse, **affirmed wrong guesses.** A pin in Île-de-France against **Switzerland** is a country
miss that happens to be 416 km away, so it banded WARM and the message said *both* "They pinned the
wrong country" **and** "They have the right corner of the world". The model resolved the conflict in
favour of the compliment:

> *"Oh, you're right. I'm glad you guessed the right corner of the world."*
> *"Oh, you're right. You're just a little bit off."* — Finland against **Norway**, 1,336 km out.

**The fix is the separation, not the wording.** The ladder state now leads and is stated
categorically — *a wrong country is wrong at any distance* — and the distance is a bare magnitude in
S77's own scale terms (border / country / continent / world) with every evaluative word removed. **The
word "right" is not in the message at any band or any rung**, and a test walks all twenty-four
(rung × band) combinations to keep it out.

The same rule from the other end: a **921 km** pin at the TOWN rung was being told it *"pinned roughly
the right area"*, which is false. What a player has earned is a fact about the RUNG; how close they
are is a fact about the DISTANCE. Stated separately, neither can be asserted on the strength of the
other.

**And a rail, because a prompt is not the place to bet this.** `affirmsWrongGuess` refuses a candidate
that calls a wrong guess right, beside the leak refusal and for the reason that code already gives:
it is a **false statement about the state of the game**, not a judgement about quality, and geometry
owns that ([[e2b-voice-not-referee]]). Negation-aware, closed list. **0 of 49 in the confirming batch.**

### 3a · …and I had only changed half the prompt

The batch produced *"Getting warm — that's about the right sort of distance."* with the band **nowhere
in the user message**. It came from `VERDICT_SYSTEM_V6`, which I had not touched:

* *"You are told how warm the guess is — freezing, cold, lukewarm, warm, or hot"* — **promising an
  input that no longer arrives.** Handing the model a false claim about its own input is how a thin
  surface gets filled with invention (S99/S101).
* *"Hot or warm means it's near the right corner of the world"* — the temperature vocabulary actually
  lived here.
* *"a guess … for which country you went to, **and it's the wrong one**"* — asserted at **every rung**,
  so a player who had won the country was still told the country was wrong. **The S94 bug, sitting in
  the system prompt the whole time.**

V7 states none of them, keeps *"Never agree that the guess is right"* (the batch proves it
insufficient alone; the rail is what makes it sufficient), keeps addressing the guesser as "you", and
adds one clause for a failure the batch produced twice — *"I thought I knew exactly where I was, but
it seems I was wrong."* **Pip really goes; the guess is the only thing in question.**

## 4 · THE MODEL'S GUARDRAIL WAS BEING SERVED TO THE PLAYER AS PIP

**4 of 48 verdicts**, and one left the persona entirely:

> *"Oh, I'm sorry, but I'm afraid I can't help you with that. **I'm just a bot**, and I don't…"*

Apple's guardrail fails closed (`apple-foundation-model-verdict.md`) and **nothing downstream was
reading the result for it**, so a refusal shipped as a game bubble. `refusedByGuardrail` is the third
refusal beside the leak and the affirmation.

**And my first version of it was closed by enumeration.** Keyed on `"can't help you with that"`, it
let through *"I cannot help you with this **request**."* — one in 49 on the confirming batch. I had
written the list from the four refusals the previous batch happened to produce, which is the mistake
S102 has a rule about. **The refusal is in the inability**, so that is all it matches now — safe on
this surface specifically because reacting to a guess is Pip's whole job, so *"I can't help"* is never
his line.

## 5 · "SPOT ON — EXACTLY WHERE I WENT" FOR A PIN 18 KM AWAY

Four wins at **14, 15, 15 and 18 km** all got the same constant. The geometry was right — a 25 km
bullseye in any country over ~28,000 km² is the tuned rule — and **the sentence was false**. The same
shape as the near-antipodal arrow: a correct behaviour that reads as breakage, which is what a
playtest is for.

Three cases now: *exactly* only inside **5 km** (the precision the bullseye floor demands), *"within
~N"* otherwise, and a **landmark win NAMES what was found** — the game is over so it gives nothing
away, and it is the only line that tells the player what they actually got right.

### 5a · The landmark disc scales with the country — AND THIS REVERSES S116

The user's flag was *"answer given as spot on but its quite far off for such a small country not the
correct city"*, and it is **Luxembourg**: 2,593 km², ~51 km across, `bullseyeRadiusKm` = **5 km**, and
the winning pin was **14 km** from the answer in **Luxembourg City** — a different town. It won on the
S116 landmark disc, a flat **25 km**, 10.6 km from *Parc Merveilleux*.

S116 built a cap at the bullseye and the user removed it: *"it is unrealistic and unfun to expect a
user to zoom in on exact activities."* **That reasoning still holds and is not what this changes.** A
landmark disc is centred somewhere other than the answer, so it takes nothing from the warmth ladder —
still true at any radius. What it did not consider is **a country smaller than the disc**, where 25 km
around any named place covers most of the search space.

The constant's own justification already assumed the scaling: 25 km was chosen as *"the symmetry:
25 km is what `bullseyeRadiusKm` already allows around the ANSWER in any country over ~28,000 km²"* —
so below that area **the code was not doing what its rule said** (S109). Every country above it is
byte-identical, **including S116's own Mangshi case at 9.83M km²**. Defaulted to `bullseyeKm` rather
than passed at one call site, because a subtraction only one caller performs is one the next caller
forgets.

## 6 · THE DATE WAS NEVER ABOUT ITS POSITION — IT WAS THE PRECISION

Three attempts at one user complaint, and the first two are the finding.

| | fed as | result |
|---|---|---|
| before | `Today is Tuesday, 8 September 2026.` — its own line, head of the block | copied verbatim, **3 of 5** openers |
| attempt 1 | a bullet in the weather list | **datelines gone** — and a **three-day diary** |
| attempt 2 | on the heading line | **3 of 10** still opened on it |
| attempt 3 | `The weather on a Tuesday in September:` | **0 of 10** |

**It was never the position.** This block already had the rule it was breaking written down: it rounds
every temperature, bans clock times and forbids decimals, on S77's measured grounds that exact figures
get **recited rather than felt** ([[project-1bit-vivid-detail-hijack]]). The full date was the last
precise figure left in it. `formatLeanDate` feeds *"a Tuesday in September"* — the season and the
day-of-week feel survive, the day number and the year do not. `formatLongDate` is untouched: it is the
**record's** date and is cross-checked against the JVM original over a 12-year span.

The woven form is now what plays: *"I ate at Macey's. **It was a Tuesday in September.** I bought a
soft-serve cone."* and *"It was a **drizzly Tuesday in September**. I arrived at the ███ Wildlife
Conservation Education Center."*

### 6a · …and attempt 1 broke the weather, by changing two things at once

Moving the date into the bullet list also moved the heading, from *"The weather where you are, today:"*
to *"Today, where you are:"* — **and that heading is what tells the model the bullets are weather.**
Weather then vanished from 2 of 3 openers. Worse, **a list invites enumeration**: Mataró came back as
a three-day diary with three invented date headings, the weekday wrong and the day count wrong,
because the old sentence had quietly been holding the trip to ONE day and **nothing else was doing
that job** ([[project-directives-do-double-duty]], exactly).

## 7 · The small ones, and one that reached a player

* **`10&nbsp;km` was served to a player** at Fox Glacier. The entity is in the wikitext, so the model
  was fed it and copied it — the same failure mode as an excision's hole. Decoded at `cleanWikitext`,
  which fixes the feed and the output together. The named set is **closed**; an unknown `&word;` is
  left alone, because a wrong expansion is a silent content change. `amp` decodes **last**, so text
  that literally says `&nbsp;` still does. `nbsp` becomes an **ordinary** space, because `\s` does not
  match U+00A0 on the JVM and a kept one would survive the whitespace collapse.
* **The pin bubble said "Thailand"** for a pin in central Bangkok — the scoring lookup runs at
  `REGION_ZOOM`, which names no settlement. A second lookup at `FALLBACK_ZOOM` supplies one, resolved
  **inside the async block** where the verdict already costs 15–35 s, so it adds no wait the player
  feels. Display only; the fine result's geometry is never read.
* **The opener photo rotates**, keyed on the anchor through `stableSeedFor` rather than drawn — the
  projection re-runs on every state change, so a random slot would move the photo mid-game.

## 8 · FOUR INSTRUMENT ERRORS, ALL CAUGHT BEFORE A NUMBER WAS QUOTED

The session's own methodology row, and it is the largest one here.

1. **`read_mask.py` scanned for `the`.** It split `anchor_label` into words and kept everything over
   two characters, so an article inside *Land of the Red Rocks* matched ordinary English. It also
   conflated two different findings: `maskForbidden` covers **phrases**, so a whole town name
   surviving is a **rail miss**, while one of its words surviving inside another name is a **partial**
   that no rail was going to catch. Split, and the number retracted rather than footnoted (S117).
2. **The verdict reader scored our own advance message as an affirmation.** *"You've got it —
   Switzerland!"* has `matched: false` because it is not a bullseye, but the player **did** clear a
   rung and that line is deterministic copy saying so. It reported 4 failures on a batch with 2.
3. **The weather fed-rate was keyed on the heading string** — which this session moved twice — so it
   read **0/3 fed** and blamed the fetch for my edit. Keyed on a bullet now.
4. **The date row stopped matching the complaint.** It flagged any date in the opening line, which was
   right while the fed date was a stamp and wrong against the lean feed: it scored *"It was a drizzly
   Tuesday in September."* — the date and the weather in concert, the thing that was asked for — as a
   failure. A stamp is identified by its **figures**, and we no longer feed a day number or a year.
   Both rows print now; the loose one is an observation, the strict one is the bar.

**And a fifth, caught at the close: the test TOTAL was wrong in every commit message.** 21 + 714 is
**735**, not the 734 I published five times — right in every component, wrong in the sum. That is
`ADD THE COMPONENTS UP` (S115, S120) firing on its own author, one session after the rule was in the
file being read at the start of the day. The close checklist's *"add them up"* line is what caught it.

**And the weather word list had `drizzle` but not `drizzly`**, hiding one game. That moved the count
4/10 → 5/10, which fails the bar either way — worth saying, because a list widened *after* seeing the
data is a fitting risk and only morphological variants of words already on it were added.

## 9 · The confirming read, with its denominator

Ten games on the new build, against bars written before it ran.

| | old build | new build |
|---|---|---|
| **DATELINE in the opener** | 3 / 10 | **0 / 10** |
| affirmed a wrong guess | 0 / 48 | **0 / 49** |
| guardrail served as Pip | 4 / 48 | 1 / 49 → **0 by the widened frame** |
| temperature word in a verdict | 4 / 48 | **1 / 49**, and the survivor is the deterministic band string |
| ran to more than one day | 0 / 10 | **0 / 10** |
| HTML entity · win over 5 km "exactly" | 0 / 10 | **0 / 10** |
| weather used in the opener | 7 / 10 | 5 / 10 |
| mask rail misses | 0 | **0** |

**Two honest caveats, both structural.**

**The country rung never banded WARM in either batch** — HOT:1, COLD:5, FROZEN:20, then HOT:2, COLD:4,
FROZEN:20. That is the exact cell that failed in play. The 0/49 is real and **does not include the
cell that broke**; what covers that is the unit test over all twenty-four combinations, not the field.
The reader prints the coverage table for this reason.

**Weather 7/10 → 5/10 is 20pp at n=10, which is the noise floor** this project already names. Reported
as **no signal**, not as a hold and not as a regression.

## 10 · Read by eye, no bar, deliberately

* **Pip talks about the player in the third person** — 5/48, then 3/49. *"They have a good sense of
  direction."* Not a false claim, so no rail; V7 strengthened the clause rather than adding one.
* **The repetition attractor found the new phrase** — Provo's opener says *"in September"* three
  times. Apple exposes no repetition penalty, so there is still no lever (S122).
* **17 of 48 served clue rows are ≤8 words or empty.** The known supply-side clue defect, unmoved.
* **The upper rungs write in an encyclopaedia register**, not Pip's: *"under the control of the
  Habsburg family until the late Renaissance times"*, *"Gillespies Beach is a black sand/quartz pebble
  beach"*, *"There are ski fields in the Snowy Mountains."* Three games, three anchors, one register.

## 11 · The ski-fields clue — true, fed, and wrong three ways

Fact-checked at the user's request. Sydney/Parramatta, REGION rung (**New South Wales**): *"There are
ski fields in the Snowy Mountains."* The fed slice carries it almost verbatim, so it is **neither
confabulation nor a leak** and `leaked: []` is correct.

What is wrong with it separates cleanly, and **the three must not be fixed as one change**:

1. **It breaks the clue prompt's own rule** — *"Never state of the region what belongs to one place
   inside it."* The Snowy Mountains are one place inside NSW. **Nothing enforces the clause**; it asks
   the model to filter its own input. It also steers the player at alpine NSW when Pip spent a warm
   September day in suburban western Sydney.
2. **The fed slice welds ACROSS SECTIONS.** `lead_section: Climate`, and the slice runs climate →
   *"It's the best place in the state to seek out both gourmet food and international cuisine."*
   (Eat) → *"Later the colonies of Van Diemen's Land and New Zealand were separated…"* (History).
   **The S106 weld class on the upper rungs, where nobody has looked.**
3. **It is not in Pip's voice** — see §10.

**(2) is the data bug and is the one to measure first.** Fixing the prompt would hide it.

---

## Carried

**The map and the arrow are S124** (user): the great-circle path built OFF with a human read
pre-registered, the globe question **closed** (MapLibre Native is Mercator-only; globe shipped in
GL JS, a different renderer), and whether iOS should carry Android's scale bar.

**"Ask Pip" is dark by construction** (user): `clueAvailable` needs a guess at this rung that no clue
answered, and `serveRungClueIfDue` answers every miss immediately, so the condition can never be true.
The build is small; **what it costs is the decision.**

Unchanged from S122: the empty clue · the repetition attractor with no lever on this model ·
handed-name masking, now live again on mask terms · best-of-N, whose settling premise sampling
changed · **and no Apple number has ever been measured on a phone.**

## The context budget, honestly

**54.4 KB → 47.3 KB controlled** (CLAUDE.md + the `@`-import), against a ~40 KB target. Most of the
gain is the kickoff swap, 16.1 → 7.7 KB. Two genuine **copies** were cut rather than prose edited
down, which is the only move [`session-close.md`](../../notes/session-close.md) says holds: the parked
list was enumerated under a line saying it lives in [`carried.md`](../../notes/carried.md), and the
remaining road steps were enumerated under a line saying the live order is
[`session-roadmap`](../../plans/session-roadmap.md) — **both verified present in those files before the
cut**.

**Still 7 KB over, and the rules are why** — twelve added this session. S120 ruled explicitly against
compressing them further: at a ~116 B mean the trailing clause is the evidence that makes a trigger
recognisable, and their derivations already live in [`lessons.md`](../../notes/lessons.md). So the
number is reported rather than bought, and the standing test is the one to apply next: **is any
section a copy?**

