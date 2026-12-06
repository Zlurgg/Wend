# Session 90 — the gate falls, and a constant directive becomes a constant tic

> Planned as "the gate, then four refinements" ([`session-90-opener-refinement`](../../plans/archive/session-90-opener-refinement.md)).
> The gate ran first and **collapsed**, which re-priced the whole fetch arc. What followed was five
> batches on the emulator's CPU tier and one adopted mechanism — plus **three subtractions that were
> built, run, and taken back out**, which is where most of the session's value ended up.
>
> Records: `docs/test-results/session-90/` (`pins-first`, `pins-mid`, `no-weather`, `no-weather-block`,
> `rotating`, `lean-rotating`), 60 openers over the same ten captured anchors.

## 1. THE GATE — the S88 pin lift was PRIMACY, not recognisability

The run the plan said to do before building anything else. Same ten anchors, same menus, one variable:
the pin lines moved from position 1 to the middle of the stop list.

| | pins first | pins mid |
|---|---|---|
| **pins named** (8 anchors, identical pin sets) | **14/32 = 44%** | **6/32 = 19%** |
| **listings named** (10 anchors, identical sets) | **13/122 = 11%** | **31/122 = 25%** |
| anchors naming ≥1 pin | 10/10 | 7/10 |

Both halves move by the same factor in opposite directions, and a demoted pin lands at **19%** — the
S88 figure for an *ordinary* listing. Pooled and resolved by position (335 lines, 20 openers):

| position | PIN | ordinary listing |
|---|---|---|
| 1–3 | 62% | 58% |
| 4–6 | 32% | 27% |
| 7+ | **14%** | **11%** |

**Position moves naming ~50pp. Being a pin moves it ~4pp**, inside the n=10 noise floor. The model is
not recognising the fetched landmark; **it names whatever leads.**

**What survives.** The fetch is not worthless — it changes what it is *for*. The lead slot gets named
~60% of the time whatever occupies it, so the question is what deserves to sit there, and S85 measured
that only **22% of fed listings resolve to a Wikidata item at all**. A pin is a far better occupant
than an arbitrary listing. The intervention works; **the mechanism is ours, not the model's.**

**What it kills.** Feeding all six pins is waste — a pin at 7+ is named 14%, indistinguishable from any
other line. And ranker precision (per-category selection, sitelinks, the carried extent problem) was
being tuned against list position. It still decides whether the named thing is a *good clue*, which is
the guesser-eval question, not this one.

**Found on the way:** **6 of 10 anchors feed the same place twice**, once as a pin and once as an
ordinary listing (`Caño Cristales`, `Monte Sano State Park`, `Stafford Hill Memorial`, `San Gervasio`,
`Mitre Peak`, `Golden Gate`). The pin channel does not dedup against the menu it is prepended to.

## 2. The CPU tier, measured — prompt length IS the latency budget

| tier | median opener | decode | prompt | prefill share |
|---|---|---|---|---|
| emulator CPU (6 vCPU → 4 threads) | **118 s** | 10.8 tok/s | 1,594 tok | **81%** |
| OnePlus GPU (S89) | **29 s** | 17.0 tok/s | 1,388 tok | 45% |

~4× the wall clock, and almost all of it **prefill** — decode is within 1.6×. Confirms S80's "CPU is a
correctness safety net, not a usable tier". The user's steer: **do not optimise for CPU**; the target
is the GPU tier, and quality is the axis.

## 3. THE WIND — three levers, two removed, and it was never the levers

Wind appears in **47 of 47** openers across four earlier draws, and a `like`-simile in 47 of 47: 121 and
173 instances in 9,980 words. Not a draw — the scaffold.

We were stating one rule twice: `renderLiveBlock` ended with *"Let the weather be something you felt at
one stop, not recited"* and the task said *"let one thing you felt of the weather in"*. Of the block's
five bullets, wind is the only one that is both *felt* and not a number, so the instruction can only
mean the wind — and it isn't even faithful (median fed wind **9 km/h**, arriving as *"tugging at my
coat"*, *"biting at my shoulders"*).

**Both were removed, in separate arms. Wind stayed 10/10 both times.**

| | task clause present | removed | block line also removed |
|---|---|---|---|
| wind | 10/10 | 10/10 | **10/10** |
| any weather word | 10/10 | 10/10 | 10/10 |
| words | 203 | 198 | **228** |
| `ends_clean` | 9/10 | 9/10 | 8/10 |

The **task clause was genuinely redundant** (weather still 10/10 without it) — that subtraction is kept.
The **block line was not free**: +15% words, one `ends_clean`, one `clean`, for no movement on its
target, so it was **restored** ([[feedback-prompt-tuning-beat-baseline]] — re-add only what the read
proves, and by the same logic don't keep a removal the read doesn't earn).

**What the round trip did establish** — it is *not* that every fed fact gets used. Measured per bullet
on the same records:

| fed bullet | used by the opener |
|---|---|
| `- wind N km/h` | **10/10** |
| the condition word (clear sky / overcast) | 6–7/10 |
| a temperature figure | **0–1/10** |

**Wind is privileged**, and the readable reason is that it is the only weather fact that can *act* in a
sentence — it carries a scent, tugs a coat, moves leaves. Sky and temperature are states; the prose
engine wants an agent and we hand it one. ⇒ **dropping the bullet is S91's first arm** (written,
unit-tested, deliberately not run, then reverted so no unmeasured change ships).

## 4. THE ROTATING KEY — adopted

The user's design, from the session's own evidence: *what we hand this model as a hint it uses verbatim,
every time, so the only way to get variety is a key of suggestions that changes each game.*

v11's constant emphasis clause — *"most room to the one that mattered"* — was measured **inert** first
(biggest paragraph a median **37%** of the piece against 33% for a perfectly even three-para day, only
1 in 19 past 45%; it cannot work, because *"two or three sentences each"* fixes the length two clauses
earlier). So the slot was spent on **where the piece starts**, rotated per game — the position S90's own
gate proved dominant.

| | v11 baseline | rotating |
|---|---|---|
| opens "I walked/stood/sat" | **9/10** | **3/10** |
| `clean` | 5/10 | **8/10** |
| records with a leak | 4 | **1** |
| listings named | 21/146 | **25/146** |
| wind sentences | 20 | **11** |
| wind dramatised vs fed speed | 3/20 | **0/11** |
| breath/breathing | 12 | **2** |

The directive is **obeyed, not surfaced** — *"Starting with"* appears nowhere in the prose. Openings are
genuinely various: *"El Café de Lithos smelled of old wood…"*, *"I bought a bottle of cider…"*, *"The
water at Stirling Falls was cold and steady"*. **Leaks fell 4 → 1** by a mechanism that follows from the
gate: the leaking names were pins that *carry* their region (*National Library of **Australia***,
*Royal **British Columbia** Museum*) and they leaked because they led.

### Every cell is GATED on a typed channel — and that killed two of them

A cell whose target we did not feed is an instruction to **invent** one, and an invented stop is a false
pin. The model cannot notice the gap itself (S78: it cannot tell a gap from a fact; S53: a model
viability gate rejected a reserve full of real buildings), so the gate is data-side and exact, over the
only two typed channels we hold — `WikiSection` on every listing, and `NearPin.category` from S89's
eight per-category queries.

| cell | fires only when | viable in 40 recorded games |
|---|---|---|
| `EATEN` | an EAT or DRINK listing exists | 37/40 |
| `DID` | a DO listing exists | 35/40 |
| `BOUGHT` | a BUY listing exists | 30/40 |
| `OLDEST` | an `archaeological site` or `monument` pin | 18/40 |
| `WATER` | a `body of water` pin | 15/40 |

**0 of 40 games fall back, median 4 cells viable.** Two drafted cells were **cut** for failing the same
test: *"the stop where something is made"* and *"where there were other people about"* have **no channel
at all** — the listings describe places, not manufacture or crowds — so both could only ever be answered
by inventing. Headroom, better-backed than the two used: `landform` 24/40, `religious building` 19/40,
`museum` 17/40; they need phrasing, not grounding.

## 5. THE LEAN TASK — built, run, REJECTED, and worth more than it cost

Checking every frequent opener word against **our scaffold** vs **the place's data** separated three
classes. Only one is ours:

| word | in openers | our scaffold | the data |
|---|---|---|---|
| `past` | 13/30 | **13/13** | 1/13 |
| `saw` | 24/30 | **24/24** | 13/24 |
| `wind` | 27/30 | 0/27 | **27/27** |
| `old` | 23/30 | 0/23 | **22/23** |
| `walk` | 27/30 | **0/27** | 9/27 |

`past` looked damning: the task says *"write it in the **past**"* — a tense instruction — and all 12 uses
in the openers are **spatial** (*walked past the lighthouse*). So both were removed, and the close went
meta on the user's steer: *"Close on something you saw, then stop"* → *"End cleanly"*.

| | measured base | lean base |
|---|---|---|
| `clean` | **8/10** | **3/10** |
| records with a leak | **1** | **6** |
| words | 196 | 220 |
| listings named | 25/146 | 38/146 |
| uses of `saw` | 14 | **6** |
| uses of `past` | 6 | **7** |

**Two findings out of one rejected arm.**

**(a) THE METHODOLOGICAL ONE, and the most durable thing in this session.** Removing *"close on
something you saw"* halved `saw` (14 → 6). Removing *"write it in the past"* moved `past` **not at all**
(6 → 7). The scaffold contains the word in *every* prompt, so a presence test can only ever show
correlation — **only removal establishes cause**. The same trap swallowed the wind hypothesis twice in
one session before the removals settled it. See [[feedback-removal-establishes-cause]].

**(b) The close's TARGET was load-bearing, not its wording.** *"End cleanly"* is the better instruction
by the no-prose-hinting rule and worse in every measured way, because *"close on something you saw"* was
keeping the whole piece pointed at ONE concrete thing. Without it the openers became **inventories** —
named 25 → 38, La Macarena naming **8 of 8** and truncating — and inventories leak, because listing
names carry town names (`Cheshire Glassworks`, `Huntsville Speedway`). All six leaks are town names.
S89's *"the leak is in the menu, not the pins"*, arriving through the front door.

⇒ The fix is **not** restoring `saw`. It is a **meta-worded target** — a close that still points at one
concrete thing without handing over a content word. S91's second arm.

## What the code ends the session as

The exact configuration of the best-measured batch: **rotation ON, gated, five cells**; v11's task minus
the duplicated weather clause; the weather block line and the wind bullet **fed**; `PinPlacement.FIRST`.
`WEATHER_V11`, `PLAIN` and the rejected lean base all stay in the file byte-exact, so every arm in this
session is re-runnable. 248 unit tests, 0 failures.

## Carried, unresolved

- **The simile engine — now the biggest readability problem.** 32 → 30 → 28 across arms, about one
  `like a…` per two sentences, untouched by everything tried. It is what makes ten openers read as one
  voice.
- **Number recitation against an explicit rail** — *"34°C today, feels like 30"* read straight off the
  block; Milford's opener is a gazetteer of waterfall heights (146 m, 160 m, 1,692 m).
- **False pins, with two named classes** — listings relocated to neighbouring towns (*Snack Shack in
  **Lanesborough***, *Common Table in **Adams***), and welds (*Blast Furnace VI at **Wörschweiler
  Abbey***, moving Brennender Berg's 1668 onto an abbey).
- **The extent problem, now visible in the feed** — Paris/9th was fed the **Louvre** and an arboretum
  **15 km outside Paris**.
- **`WATER` is ambiguously phrased** — gated on the `Nerl` pin, the model opened on *"The water tower"*,
  a listing.
- The pin channel **does not dedup against the menu** (§1).
