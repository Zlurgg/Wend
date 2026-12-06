# Session 94 — the ladder skeleton, and the harness that found its bug

> **The first BUILDING session of the Test-2 arc**, and the first since S92. Phase 3 (structure) of
> [`test-2-ladder-build`](../../plans/test-2-ladder-build.md), scoped by the S93 decision: **skeleton
> first, town rung only**, upper rungs degrading to arrow-only. Kickoff:
> [`session-94-kickoff`](../../plans/archive/session-94-kickoff.md).
>
> Scope grew twice mid-session, both times on the user's call and both times for the same reason:
> **the moment the ladder could be played, it started producing findings, and the findings were about
> the things the ladder had just changed.** The second growth — refining the test harness rather than
> pressing on to clue content — is the one that matters most for what comes next.

---

## What was built

| # | thing | why it is here |
|---|---|---|
| 1 | **The viability gate's unit: paragraphs → named fed items** | S93 carry-in |
| 2 | **`OpenerInfo.nearPins`** | S93 carry-in |
| 3 | **The ladder skeleton** — `Ladder.kt`, rung state, failure altitude, reveal-and-advance, within-rung bands, `GIANT_COUNTRIES` → P2046 | Phase 3 |
| 4 | **`VERDICT_ATTEMPTS` 3 → 1** | user, mid-session |
| 5 | **`trimToLastSentence`** | user, mid-session |
| 6 | **The ladder BATCH** — a scripted/peek auto-player, plus `tools/read_ladder.py` | user, mid-session |
| 7 | **`tools/pull_records.sh`** — pull-then-clear as one operation | after destroying a live batch with a bare `rm` |

**300 unit tests green** (was 186 at S80, 285 at the start of the build). Everything below the opener
is now exercisable without a device.

---

## 1 · The gate measures groundedness now, not paragraph shape

S93 verified the gate on device and found `stopCount` counted **non-blank lines**, so it fired on
paragraph shape: Buenos Aires attempt 0 was a complete day in one paragraph and burned a ~76 s
generation on an opener that had already worked.

The unit is now **named fed items** — menu listings *and* near-pins, matched by the existing
`namedInOpener`. **The threshold was re-derived, not carried across**, over the same 130 recorded
openers on the shipping prompt (S91 + S92 + S93). The Python port of `namedInOpener` reproduces the
app's own recorded `pick_key.named` on **130/130**, so these are the app's numbers, not an
approximation.

```
named fed items:  0:1  1:11  2:15  3:50  4:16  5:20  6:10  7:3  8:3  9:1
```

| threshold | fires | verdict |
|---|---|---|
| `< 1` | 1/130 = 1% | too rare to write code for; misses San Diego at 44 words |
| **`< 2`** | **12/130 = 9%** | **adopted** — cheaper than the old gate's 15% estimate / 20% observed |
| `< 3` | 27/130 = 21% | **a naming ranking**, which S89 forbids — 15 records sit at exactly 2, and naming swings ~20pp on the draw alone |

**Strictly better on both S93 cases.** Buenos Aires attempt 0 names 2 → the gate no longer fires.
Nusa Penida attempt 0 names 1 and its retry names 2 → **the one true rescue is preserved.**

And it catches a class the line count structurally could not see: **Cancún, 191 words over three
paragraphs, naming NOTHING of the 18 listings and 3 pins it was given** — plus Jenolan Caves (193 w,
1 named) and Bedugul (190 w, 1). An opener that grounds in nothing fed is unplayable in exactly the
way the gate exists to catch, and paragraph count passed all three.

`OpenerPickScore.named` stays **menu-only** on purpose — every offline read since S83 is scored
against it, and widening it silently would change what a recorded number means without changing its
name.

## 2 · `OpenerInfo.nearPins`

One field. The pins reached the recorder and died there; S93 decided they join the clue pool
(S88's ~3× naming lift, and they carry the QID that keys an image). Taken now because threading it
through after generation exists is the awkward version of the same change.

---

## 3 · The ladder

**The chain is built from the answer's own reverse-geocode**, per the kickoff's recommendation — no
fetch, and (the load-bearing part) **the same source the guess is compared against**, so the
comparison is Nominatim-to-Nominatim on both sides. `Rung.name` comes from Wikidata for the reveal
line; `Rung.matchKey` from Nominatim for the comparison; mixing them would score "Czechia" against
"Czech Republic" and route a correct guess as a miss.

**There is no continent rung, and that is a consequence of the source rather than a scope cut.**
Nominatim at zoom 5 returns country / admin-1 / county and no continent, so a continent rung would
need either a hardcoded ISO→continent table — the thing decision #8 just deleted — or the `IsPartOf`
walk, which genuinely reaches continents. It joins at S97 with the rest of the upper rungs.

**`GIANT_COUNTRIES` is gone, replaced by a Wikidata P2046 read** on the country entity the demonyms
already come from (no extra request). Area ≥ 2.5M km² → the chain gets a REGION rung. The threshold
reproduces the nine hand-picked codes (smallest included, Kazakhstan 2.72M; largest excluded, Algeria
2.38M), so the swap is a change of *source*, not of behaviour — and §12b names its own caveat: a
threshold is still a number we choose. What it buys is generalising to every country and never going
stale.

**Bands are scoped within the current rung** (decision #7). The country rung keeps the tuned global
table; below it the span is `sqrt(country area)` — the side of the equal-area square, a
characteristic width rather than a bounding box we would have to fetch. USA → 3,135 km, France → 742,
Luxembourg → 51. **The bullseye stays absolute at 25 km at every altitude**: it is a fact about the
*answer*, not about the search space.

**Verified on device**, unprompted, on the first real game:

```
Ladder for Adelaide: COUNTRY(Australia) → REGION(South Australia) → TOWN(Adelaide)
                     — country area 7692024 km²
Guess 0: FROZEN   15249 km (span=global) rung=0/2 COUNTRY altitude=0  spent 1/3
Guess 2: LUKEWARM  1018 km (span=global) rung=0/2 COUNTRY altitude=1  ADVANCED → 1
Guess 3: HOT         97 km (span=2773)   rung=1/2 REGION  altitude=2  ADVANCED → 2   ← the win
```

`span=2773` is √7,692,024. The P2046 read, the region rung it earned, the failure-altitude routing and
the within-rung scale are all live.

### The five booleans became one computation

`sameCountry` × `isGiant` × `sameRegion` × `alreadyWon` × `reachedWin` collapse into
`failureAltitude(chain, guess)` — the coarsest rung the guess got wrong. Three outcomes follow:
bullseye, earned advance, or a miss that spends a guess. Three misses at one rung is
**reveal-and-advance**; at the last rung the game ends instead.

**The arrow now fires at every rung** (design, 2026-08-04 — triangulation accepted, the objective is
engagement). The win is a *position on the ladder*: reaching the town rung by guessing.

---

## 4 · Best-of-N leaves the verdict (user)

> *"we dropped that for openings so drop it here as well"* — and, on why: *"if we can't run them
> concurrently it just cost us time."*

`voiceMiss` ran three generations and ranked them on `(clean, endsClean, brief, -words)`. `brief` and
`-words` are quality proxies — the exact move S89 rejected for the opener: **we cannot code for
"best", only gate failure.** S82's justification was alignment with a host-harness read that is done.

**The ladder forced the question.** A model-voiced verdict used to fire only on a wrong-country miss,
≤3 per game; under the ladder every non-advancing guess at every rung is voiced, up to 9.

**Measured on device** (Adelaide, CPU-tier emulator): three attempts at ~12 s each made a miss cost
**~36 s**, while both advancing guesses returned instantly on the deterministic branch. All six
attempts scored `clean=true ends_clean=true` — the picker had nothing to choose between.

What survives: `verdictPickKey` still runs and logs, as a **failure detector**. The one term still
allowed to decide is the **leak**, and it decides by *refusal* — best-of-3 was incidentally providing
leak cover, and refusing costs nothing because the deterministic band line is already the failure
path.

### Two consequences that were bugs, not extras

- **The verdict prompt asserted "the guess is the wrong country."** Once a miss can happen *inside*
  the right country, that is false, and the model was being handed a false fact about the one thing it
  is asked to react to. Now rung-aware. The **gloss is load-bearing** (S77: stripping it collapsed
  every band to "far off", including HOT) but was written against the world, so there is a parallel
  within-rung set. **New and untuned** — read it at S96.
- **The deterministic fallback had the same fault**, unfixed until later in the session:
  `DistanceBand.verdict`'s *"Brr — the wrong side of the world entirely"* firing for a pin 600 km
  inside France. `withinRungVerdict` added.

### Not closed — the concurrency question, answered properly

Thread-concurrency does **not** help: `nativeGenerate` builds a fresh `llama_context` per call and
decodes at batch 1; generation is compute/bandwidth-bound, `n_threads` is already 6 of 8 cores, so
three concurrent decodes each get two cores and run ~3× slower for the same wall clock.

**Shared-prefix batched decode would help, a lot.** Every attempt runs the *identical* prompt and
differs only in seed, so prefill once → `llama_kv_cache_seq_cp` into N sequences → decode all N per
step. Decode at batch 1 reads all 572 MB of weights to make one token; at batch N it reads them once
to make N. **Worth more on the opener than the verdict** — the S94 device log shows prefill at **82%
of wall clock on 2,031 tokens**, currently paid three times over by any best-of-3.

Native work in `wend_llama.cpp` (hand-built `llama_batch`, N samplers, per-sequence EOG, `n_ctx` × N
so ~3× KV cache, and the S89 `GGML_ABORT` landmine adjacent). **Its own session.** It would dissolve
the COST half of the best-of-N decision and not the principle half — but it would make a **failure
gate with a free retry** nearly free, which is the S89-sanctioned shape.

---

## 5 · The opener does not run on — it hits a wall (and it is not getting worse)

The user saw an opener that did not end cleanly and asked *when did that creep in*. Two free
measurements off the existing corpus, no generations:

**It did not creep in. Every metric has improved, monotonically.**

| session | N | shipped `ends_clean` | median words | `lines ≥ 4` |
|---|---|---|---|---|
| S83 | 3 | 95% | 242 | 40% |
| S84 | 3 | 85% | 258 | 48% |
| S86 | 3 | 95% | 235 | 32% |
| S89 | 2.2 | 100% | 218 | 25% |
| S90 | 1 | 88% | 197 | 15% |
| S91 | 1 | 95% | 183 | 17% |
| S92 | 1 | 93% | 179 | 10% |
| S93 | 1 | 100% | 194 | **0%** |

**The obvious suspect was wrong, for an interesting reason.** The opener picker's key folds
`endsClean` into `clean`, so at N=3 a truncated candidate lost to any non-truncated one — and the
picker *was* rescuing truncation (**+15, +15, +21pp** in S83/84/86). But by S89 the raw generation had
improved so much (attempt-0 `ends_clean` 70–80% → 93–100%) that only **+3pp** was left to rescue.
Pooled at the attempt level: **68% → 94%.** Cutting N cost almost nothing.

**Truncation is a pure length cliff.** All 18 truncated first attempts in the corpus sit at
**303–343 words** — they run to the `OPENER_MAX_TOKENS = 400` cap and get cut. El Hierro, the one the
user saw, is 323 words, dead centre, `named=2` (so it passes the new gate *and* would have passed the
old one — the gate change is not in this picture).

**Two measured fixes, and the cheaper one won:**

| fix | effectiveness | cost |
|---|---|---|
| retry on `!endsClean` | **56%** (10/18 by one retry, 12/18 by two) | a full generation on ~7% of games |
| **`trimToLastSentence`** | **81/81**, median **13 words** dropped | zero |

Adopted the trim, on the user's own argument from earlier in the session: spending a generation on
what a string operation fixes better is the trade just rejected for best-of-N. It runs on the
**display copy only** — the raw text still goes to the recorder, exactly as `stripMarkdownEmphasis`
does, so `ends_clean` stays an honest instrument. **Blinding the metric that detects the failure would
have been the one unacceptable version of this fix.**

**Carried, and named as unfixed:** a trimmed opener ends on whatever sentence completed, **not on a
day-ending**. An opener that reaches the cap never reaches S91's "Close on one detail", so there is no
close to preserve; the 44% of failed retries have the same problem. The real fix is a shorter opener —
a prompt lever — and the opener prompt is settled.

### A side finding, free: one-paragraph openers track the ANGLE

Chasing the wrong tail first (I read "run-on" as the Buenos Aires one-paragraph case) turned up
something worth keeping. Holding menu size at 18, so thin data cannot explain it:

| angle | one-paragraph on attempt 0 |
|---|---|
| EATEN | **7/27 = 26%** |
| BOUGHT | **6/27 = 22%** |
| DID | 1/24 = 4% |
| WATER · OLDEST · PLAIN | 0/7 · 0/6 · 0/2 |

A ~20pp spread. **Correlational** — the cells fall through when their channel is not viable, so
selection is not clean — but a plausible mechanism sits underneath: eating and buying are stationary,
single-moment acts, while "something you took part in" and "the water's edge" imply movement between
places. Carried, not chased.

---

## 6 · The ladder batch — and the bug it found on its first run

`runBatch` generates an opener and stops. **Everything below the opener had never been exercised
headlessly**, so the ladder's paths could only be reached by playing one game at a time and hoping.
The S94 device game reached two of them.

This un-parks the scripted half of the S63 automated-playtest design, to its spec: **injected by
lat/lng through `resolveGuess`, never faked taps** — one real code path, so a batch cannot pass
through a path a player does not. Peek, not cheat: the script reads the answer coord to place guesses
at *known distances* (`destinationPoint`), because the anchor is random and a fixed coordinate table
could not hit a chosen rung. Three far misses exhaust rung 0 and force reveal-and-advance; mid-range
guesses exercise the within-rung bands; **odd games end on a bullseye and even games run out**, so one
batch records both endings.

### THE FINDING: the batch inherited the previous game's ladder

The first real run, ten games:

```
Guess 7:  BULLSEYE  rung=2/2 TOWN  spent 2/3   ← game 1 (Point Reyes) ends
Guess 8:  FROZEN    rung=2/2 TOWN  spent 3/3   ← game 2 (Erlangen), ONE guess, over
Guess 9:  BULLSEYE  rung=2/2 TOWN  spent 4/3
...
Guess 15:                          spent 10/3
```

One `Ladder for …` line in the whole run. **Nine of ten games were routed against game 1's chain** —
Erlangen scored against `United States → California → Point Reyes`, starting at rung 2 with two
guesses already spent, ending after a single guess. The cached answer geocode carried over too, so
even the answer's country was the wrong game's. Erlangen's `span=597` is √(Germany): the *fresh*
opener's country area mixed with the *stale* chain.

**Cause.** `startNewGame` assigns a fresh `GameState`; the batch used
`_state.update { it.copy(phase = ASKING, …) }`, preserving `rungIndex`, `guessesAtRung`, `chain`,
`winReached` and `timeline`. `ensureChain` then short-circuited on the stale non-empty chain.

**Fix.** `beginGame` — one entry point, assigns a fresh state and resets
`answerLookup`/`answerResolved`. `ensureChain` additionally verifies the cached chain's town rung is
*this* game's answer, so a future entry point that forgets cannot silently route against another
game's geography.

**The lesson worth carrying, and the argument for the harness:** *this bug class is structurally
invisible to an opener-only batch*, because those never touch per-game **game** state. It appeared on
the auto-player's first run and would otherwise have waited for the S96 playtest to surface as
"the game feels broken sometimes".

### The regression tests were verified by re-breaking the code

`LadderBatchTest` drives `GameSession` end to end over fakes with a real `SessionRecorder` on a temp
dir, on virtual time (`kotlinx-coroutines-test`, added this session). **The first version passed on
the buggy code**: it asserted on opener counts and a progress string, both of which the bug left
intact. Rewritten to assert on the **records** — guesses per game, `rung_index` of the first guess,
each chain's town rung matching its own anchor — it now fails **5 of 7** when the bug is reintroduced,
which was checked by actually reintroducing it.

> A regression test that passes on the buggy code is worthless. Re-break the code and watch it fail,
> or it is decoration.

This also gives S95–S97 somewhere to test clue generation, rung routing and reveal-and-advance
**without a device** — the ladder's behaviour was otherwise only observable on real hardware at a
~2.5-minute feedback loop.

### `tools/read_ladder.py`

Every existing reader reads the *opener*. This reads the descent: chain shapes, where guesses were
spent, earned advances vs reveal-and-advance, bands by rung, clues served. It flagged the reset bug by
name on its first run (`!! 10 game(s) played <=1 guess — check the per-game reset`).

One useful signal survived the broken run — the within-rung scale visibly working at the region rung:

```
COUNTRY  n=6   LUKEWARM:1  COLD:1  FROZEN:4
REGION   n=4   HOT:1  WARM:2  LUKEWARM:1     ← spread, at span 3,134 km
TOWN     n=11  BULLSEYE:5  LUKEWARM:1  FROZEN:5
```

---

### And a decision: the ladder batch never gets a matched replay (user)

It was written with the same `fixed: List<Anchor>?` every other batch here takes, and the parameter
was **taken back out**. The two standing rules pull opposite ways, and this is where they resolve:
S86's place-matched control ([[feedback-verify-the-control-is-held]]) exists because a **prompt or
feed** arm must be read against a ~20pp between-draw naming noise floor. The **ladder is structure** —
does the chain build, does routing work, does reveal-and-advance fire, do the bands spread — and those
are near-deterministic given a place. So matching buys no signal here and costs the one thing
[[feedback-fresh-anchors-each-pass]] exists to prevent:

> *"I'm actually okay without that being a thing — it avoids the trap of tuning / changing for the
> same spot."*

Deleted rather than left unwired: an unused hook for a rejected practice is how it gets wired back in
three sessions' time. **This does not overturn S86 for prompt/feed arms** — `replayCapturedBatch`
keeps its captured anchors, and should.

### And an incident: the clean batch was destroyed before it was read

The user ran the fixed build's first clean batch — ten games, ~25 minutes — while I was editing code.
I then ran `adb shell rm -f .../game-*.json` + `adb logcat -c` + a reinstall as "prep for a clean
run", without checking whether anything was there. **The run was gone, with no recovery**: files
deleted from `/sdcard`, log buffer cleared.

The rule was already written down — [[feedback-clear-device-records-after-pull]] says to clear the
device *after* pulling. The failure was running the `rm` **on its own**, as a separate step, on a
device whose state I had handed to someone else ([[feedback-harness-driving]] — the user drives the
harness; I prep and analyse, which is precisely why the device was not mine to reset unannounced).

Fixed structurally rather than by remembering harder: **`tools/pull_records.sh`** couples the two
halves. It refuses outright when there is nothing to pull — an empty pull means the records are
somewhere unexpected, which is a reason to stop rather than to delete — and only clears after
verifying the pulled file count matches the device's. The bare `rm` is no longer a thing to issue.

Worth being precise about the cost, because it was smaller than it looks: **data was lost, not a
comparison.** This batch is the first clean read, so there was no baseline it needed to be matched
against — and under the same-session decision above, the ladder batch never gets a matched replay
anyway. That is partly luck, and it is the argument for coupling the script rather than against it.

### The clean batch, finally read — and it found a game bug

`docs/test-results/session-94/ladder-clean/` (has its own README). **The reset fix held:** 10/10
chains, each its own, **median 6 guesses/game** against the broken run's 1, both endings by design
(5 win / 5 out-of-guesses), 25 clues all at TOWN and capped. Chain shapes `COUNTRY→TOWN ×6`,
`COUNTRY→REGION→TOWN ×4` — P2046 picking Canada, the USA and Argentina out of ten random places.
Bands spread at both sub-country rungs.

**THE FINDING — 10 of 25 below-country verdicts went to pins in a different country.**

```
Kazincbarcika (Hungary)   pin in Lesser Poland Voivodeship, Poland
   → "You're a long way off, but still in the right place."
Villa la Angostura (AR)   pin in Los Lagos Region, Chile   → "You're close, but not quite"
Sallandse Heuvelrug (NL)  pin in England, United Kingdom   → a town-rung near-miss
```

The cause is a design decision of this session's, half-right. **The rung is monotonic** — a later
wrong-country guess never demotes you — which is correct for the guess **counter**, since the player
keeps their progress. But the same monotonic rung was used for the **verdict's wording** and the
**band's scale**, so a pin in Poland is told it is "in roughly the right area" and measured against
Hungary's 305 km span. *Two things shared one variable that should not: the counter follows the
player; the description should follow the guess.*

**Two harness limits, now printed by the reader itself rather than left for a human to notice:**
**earned advances 2 against 12 conceded** (the script's fixed bearings seldom land in the answer's own
region — Mesa Verde went Arizona, Nevada, Utah, never Colorado), so *the path a real player takes is
the one the batch least exercises*; and the **COUNTRY rung only ever shows COLD/FROZEN**, because the
script only guesses far. A reader bug was fixed mid-read: three spent at the **last** rung is the game
ending, not reveal-and-advance — conflating them had inflated the count 17 → 12, by exactly the number
of `OUT_OF_GUESSES` games.

### Which re-ordered the road (user)

The fix the finding points at is small — route the verdict and the band on *this guess's* failure
altitude. But the user's reading of it is better and larger: **once the country is established, narrow
the map to it** — zoom to fit, and refuse a pin outside — so the bad state becomes *impossible* rather
than correctly described. Two facts make it cheap: **Nominatim already returns `boundingbox`** on the
call we fire every guess and discard, and the **camera has been hoisted since S62**.

The recommended shape is **bbox for the camera** (approximate is fine, it is a view) and
**commit-time geocode for the rule** (exact, and already the source that decides the rung), with an
out-of-unit guess costing nothing. Point-in-polygon is the truly hard constraint and is Track-B scale
— `polygon_geojson` is megabytes for Canada.

**It does not remove the verdict fix**, only makes it rare: a pin can be inside the bbox and outside
the country, and a failed geocode must let the guess through. **And it has a claim to precede the clue
content**, by S93's own principle — *structure problems invalidate content work done underneath them*.
Tuning clue prose and then halving the search area beneath it would invalidate the read. **So S95
becomes the map constraint + the verdict fix, and the town clue moves to S96**; session numbering
follows the work, as it did at S93.

**Pre-registered as the thing to watch:** constrained country + arrow at every rung + 3 guesses may
make the town hunt trivial for small countries. *"The tap-fest is gone"* and *"the game is trivial"*
look alike in a playtest and are not the same result.

## What is NOT done

- **A clean ladder-batch run.** The only batch so far is the broken one
  (`docs/test-results/session-94/broken-reset-run/`, kept as the evidence). The fixed build is
  installed and untested at batch scale on device.
- **The image FETCH half** of [`image-channel`](../../plans/image-channel.md) — the optional
  side-item. Dropped, as the kickoff instructed, rather than running long.
- **Clue CONTENT.** By design: the town rung serves a stub, and S95 replaces one `RevealedClue(...)`
  line with a real generation.

## Carried into S95

- The within-rung verdict glosses are **new and untuned** — first read at S96.
- **Rung reveals are derivable, not recorded** (`guesses_at_rung == 3 && advanced_to_rung == null`).
  Explicit would be better if the S96 read finds it awkward.
- At the TOWN rung under a giant, the band's span is the **country's**, not the region's — we do not
  have the region's area until S97's upper-rung fetch. Degrades too coarse, never falsely hot.
- **`totalLensRounds` is gone**; `ClueRevealRecord.lens` → `rung`. The deleted lens axis is out of
  the state and the record.
