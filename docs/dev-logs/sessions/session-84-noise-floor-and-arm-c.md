# Session 84 — the noise floor of our own pipeline, and what the openers are worth as a game

> Plan: [`session-84-typed-fields-arm-c`](../../plans/archive/session-84-typed-fields-arm-c.md). Setup was
> built and verified in S84a and handed over ready — this session started at the device.
> Hardware: the same OnePlus CPH2581 (SD8 Gen 3 / Adreno 750) as S83, GPU tier confirmed in-build.
>
> **Live document — arm C @ 400 and arm A @ 600 are still to land.** What is written below is
> settled.

## The headline

**The between-draw noise floor of this pipeline is larger than any arm effect S83 measured.** One
unchanged scaffold, one unchanged arm, one unchanged device, ten different anchors: `ends_clean`
26/30 → 19/30, `leaks` 1/30 → 7/30, cap-hits 4/30 → 11/30. Every one of those swings equals or
exceeds the arm-A→arm-B deltas S83 characterised arm B by.

**The cost axes did not move.** Prompt tokens 1,303 → 1,276 (−2%), prefill share 42% → 40%. So the
axes S83 *decided* on are the reproducible ones and the axes it *described* on are not — the arm-B
rejection survives this, better founded than when it was made.

## The runs

One capture, three place-matched replays (S83's arm A is the fourth comparison, unpaired).

| run | status |
|---|---|
| capture — 10 fresh anchors | done, no curated fallbacks |
| **arm A @ 400** | **done** — 21 min (10:47:49 → 11:11), 10/10 records, no errors |
| **arm C @ 400** | **done** — 10/10, all `C_HOURS_ONLY`, no errors. Interrupted once (phone battery) at 7/10; those 7 partial records were kept and became the seed-variance sample (Measurement 4) |
| arm A @ 600 | pending (needs a rebuild) |

Anchors, drawn never picked ([[feedback-fresh-anchors-each-pass]]):

Saintes · Erice · Grand-Bassam · Aigüestortes i Estany de Sant Maurici National Park · Munich/East ·
Canberra/Gungahlin · Paris/10th arrondissement · Yangon · San Francisco/Civic Center–Tenderloin ·
Newcastle (New South Wales)

Records: [`session-84/arm-a-400/`](../../test-results/session-84/arm-a-400/) plus
`ab-anchors.json`, pulled and stored per draw in its own directory — the `--by-dir` merge trap the
plan flagged, handled structurally rather than by remembering a flag.

## Measurement 1 — the noise floor (all-candidate, n=30 per row)

| axis | S83 arm A | S84 arm A | Δ | (S83 A→B, for scale) |
|---|---|---|---|---|
| ends_clean | 26/30 | 19/30 | **−7** | −6 |
| leaks | 1/30 | 7/30 | **+6** | +3 |
| ungrounded numbers | 5 | 7 | +2 | −2 |
| ungrounded propers | 8 | 14 | +6 | −2 |
| named (mean) | 2.1 | 3.0 | +0.9 | +0.9 |
| mean gen tokens | 294 | 320 | +26 | +27 |
| cap-hits (gen = 400) | 4/30 | 11/30 | +7 | +5 |
| attempt latency | 38.6 s | 44.9 s | +16% | +45% |
| prompt tokens (mean) | 1,303 | 1,276 | −2% | +23% |
| prefill share | 42% | 40% | −2pp | +3pp |

**Three consequences, stated at the precision the data supports.**

1. **The arm-B rejection stands.** It rested on prompt tokens and latency, and prompt tokens
   reproduce within 2% across draws. The decision was made on the stable axes.
2. **S83's quality comparison against the S79 harness carried no discriminating power.** It was
   *unpaired* — different anchors — and the unpaired swing on one unchanged arm is ±7 on
   `ends_clean` and ±6 on leaks. "The scaffold transfers" is not overturned; the matching digits
   were coincidence, not precision. **Any cross-draw quality claim at n=10 needs to clear this bar
   or be stated as unresolved.**
3. **This does not widen the error bar on arm C.** Arm C replays the *same ten anchors*, so it is
   paired, and pairing removes exactly this variance. Same for S83's A-vs-B. What the number
   invalidates is cross-draw comparison, not within-draw.

**It is composition, not chance.** Four of these ten are district slices — Munich/East,
Canberra/Gungahlin, Paris/10th, SF/Civic Center–Tenderloin — where the parent city's name is inside
the venue names themselves (`Staatliches Hofbräuhaus München`, `San Francisco Symphony`,
`Gungahlin Farmers Market`). Six of the seven leaks come from those four. S83's draw had one such
anchor. Between-draw variance therefore tracks **anchor-type composition**, which is a
stratification lever, not irreducible noise.

**One S83 sentence takes a direct hit.** Arm B "was written longer, 321 vs 294 mean gen tokens."
Our arm A writes 320 with 11/30 cap-hits and no typed fields at all. The paired reading stands; the
magnitude is one draw's worth of noise.

## Measurement 2 — the human read (the ten picked openers, as a player meets them)

Judged on the product's actual goal: *draw the player toward guessing the place, while being worth
reading* ([[feedback-good-clue-not-no-defects]]).

**It works about half the time, and the working half obeys one rule: the opener is guessable when
the fed menu contained exactly one uniquely-resolvable thing — and interesting for the same
reason.** Guessability and interest are not in tension; they have the same source.

- **Works.** *Yangon* opens at the Bahadur Shah Zafar grave — the last Mughal emperor is buried in
  one city on earth, so the phrase resolves, and it is an arresting thing to open with.
  *Aigüestortes* walks Taüll's Sant Climent and Santa Maria, the Ecomuseu de les Valls d'Àneu,
  Castell de Berrós: the Catalan toponyms hand over language, then region, then nearly the valley.
  *Erice* gives Palazzo La Porta, `CAI 601 – Sant'Anna Trail` (the Italian Alpine Club — an oblique
  country signal), Balio Towers.
- **Fails.** *Paris/10th* — a canal at golden hour, a lavender croissant, mirrors in a hall:
  pleasant, unguessable below "somewhere French", and it had the thinnest input of the draw
  (8-line menu, 789 prompt tokens, smallest of all thirty). **Thin data does not produce bad
  writing; it produces unguessable writing** — S76's density finding, reproduced against the game
  rather than against prose. *Newcastle NSW* buries its two real pins (Hunter Street, Mount
  Sugarloaf) in an unpicked attempt, recites the temperature, and stumbles
  (*"where the Lock Up had once stood and where the Lock Up now stood"*). *SF/Civic Center* ends the
  game in its second paragraph with "San Francisco Symphony".

### The five findings the counters do not see

1. **The pick key is blind to clue value, and repeatedly chose the worse game-opener.** In Saintes,
   Erice, Grand-Bassam and Newcastle a *non-picked* sibling held the stronger pin (Arc de Germanicus
   + the Charente named; the Castle of Venus; the un-named market day; Hunter Street + Mount
   Sugarloaf). The key ranks leak → termination → next_day → **naming count**, and a count scores
   "Centre E. Leclerc" and "Arc de Germanicus" alike. Saintes is the sharp case: the picked attempt
   names five things, two of them negated (*"I didn't go to the Marché St Palais or the Place
   Bassompierre"*) — naming that gives the player nothing. Best-of-N is selecting on an axis that
   is not the game's.
2. **District slices are structurally broken for the ladder as currently conceived** (4/10 here).
   The answer arrives in paragraph one via the venue names, so the top rungs are won at start and
   everything below has nothing to do.
3. **Two blind spots in the leak counter, both real, both invisible today.** Exonyms — Yangon's
   attempt 0 opens *"above Rangoon"* and scores clean — and the town name inside a venue's proper
   name (*"Mairie de Grand-Bassam"* on a mug; *"La Gabare de Saintes"* on the river). Under the
   standing policy these are accepted **exposure**, not defects
   ([[feedback-answer-leak-definition]]) — but S83's "5/30 wrote the town outright" is therefore a
   **floor**, not a measurement.
4. **Sameness across anchors, which nothing measures.** Over the ten picked openers: a coat is
   tugged in 4, "the wind" carries something in 6, five open with "I walked past", and all ten
   lean on a "like a —" simile. Within one opener that is voice; across ten places it is a template,
   and a player reading a week of these feels it before they can name it.
5. **Truncation is a visible product defect, not only a metric.** Two of the ten picked openers stop
   mid-sentence — Munich on *"a glass of iced lemon"*, Yangon on *"the city below"*. `ends_clean`
   8/10 (picked) understates how that reads on screen.

## Measurement 3 — arm C is REJECTED, and the pre-registered negative lands

Place-matched, same ten anchors, all-candidate (n=30 each):

| axis | arm A | arm C | Δ |
|---|---|---|---|
| ends_clean | 19/30 | 20/30 | +1 |
| leaks | 7/30 | 10/30 | +3 |
| ungrounded numbers | 7 | 4 | −3 |
| ungrounded propers | 14 | 19 | **+5** |
| named (mean) | 3.0 | 2.7 | −0.3 |
| **recited hours** | n/a | **0/9** | — |
| prompt tokens (mean) | 1,276 | 1,357 | **+81 (+6%)** |
| attempt latency | 44.9 s | 44.6 s | **−1%** |

**The plan's cost prediction held exactly.** `address` carried it: arm B was +23% tokens and +45%
latency; dropping address takes that to **+6% and nothing**. Arm C therefore fails on the *other*
half of the pre-registered criterion — it is cheap, and it does nothing.

**Recited hours 0/9** — the failure the arm was built to detect did not occur, matching arm B's
retro-finding. There is a built-in null control: Aigüestortes had **zero** listings carrying hours,
so for that anchor arm C is byte-identical to arm A, and any difference there is pure seed noise.

⇒ **Typed-field feeding is done as a lever for the opener.** Both arms rejected for different
reasons — B on cost, C on effect — which closes the question rather than leaving it open.

## Measurement 4 — seed variance, the error bar that survives pairing

The battery interruption was a gift: the restart re-ran the same seven anchors at fresh seeds
(seeds are drawn per run — Saintes was 628670 in arm A, 113421 in the first arm C, different again
in the second). Same arm, same places, **seeds the only variable** (n=21 candidates each):

| axis | run 1 | run 2 | Δ |
|---|---|---|---|
| ends_clean | 13/21 | 14/21 | 1 |
| leaks | 9/21 | 7/21 | 2 |
| ungrounded numbers | 4 | 3 | 1 |
| ungrounded propers | 6 | 8 | 2 |
| named (mean) | 2.7 | 2.6 | 0.1 |

**±1–2 counts per 21 candidates ⇒ roughly ±2–3 at n=30.** This is the error term that pairing does
*not* remove, so it is the one that applies to arm A vs arm C. Against it, every arm-C delta is
noise **except ungrounded propers +5** — above the band, and pointing the wrong way. The one axis
arm C moved measurably, it moved for the worse.

**Do not reuse the between-draw floor (Measurement 1) as the error bar for a paired A/B** — it is
2–3× larger and applies only to cross-draw comparison.

## Measurement 5 — the guesser-eval pilot: the instrument works, and it out-reads me

Run in-session as fresh-context subagents (subscription-covered; the `tools/guesser_eval` runner
would be separate API billing — [[feedback-guesser-eval-explicit]]). Three anchors × two tiers,
each agent given the picked opener text and **nothing else** — no anchor label, no menu, no repo
access, tool use forbidden. All six reported `TOOLS_USED: none` and reasoned rather than looked up.

| anchor | expert tier | casual tier | truth |
|---|---|---|---|
| Yangon | Myanmar / Yangon Region / **Yangon** ✓ | Myanmar / Yangon Region / **Yangon** ✓ | Yangon |
| Newcastle | Australia / NSW / **Newcastle** ✓ | **UK / Cumbria / Whitehaven** ✗ | Newcastle NSW |
| Paris/10th | France / Île-de-France / **Versailles** ✗ | **Italy / Veneto / Venice** ✗ | Paris 10th |

**It reproduced the human ranking and sharpened it twice.**

1. **Newcastle: maximum tier spread.** The expert resolved the town from *Miss Porter's House* and
   *The Lock-Up* — "two named institutions that co-occur in only one city." The casual player read
   the same text as salt air + clock tower + cobblestones + 10 °C and landed in **Cumbria, wrong
   hemisphere**. My read called this anchor "middling" because I thought the pins sat in the
   unpicked attempt; they are in fact *in* the shipped opener and simply not resolvable at median
   knowledge. That is a better diagnosis than mine, and it is exactly the ceiling-vs-median spread
   S18 built the metric for.
2. **Paris: generic paraphrase manufactures a FALSE pin.** Both tiers were misdirected, in
   different directions, by the two real landmarks the opener described instead of naming. The
   unnamed canal (Canal Saint-Martin) sent the casual player to **Venice**. The unnamed
   *Palais des Glaces* — rendered as "the grand hall of the palace… the mirrors" — sent the expert
   to the **Hall of Mirrors at Versailles**, 20 km from the answer. **The failure is not that pins
   are absent; it is that a real pin, paraphrased, becomes a wrong one.** The names were fed and
   would have been both correct and resolvable.

**This gives the S85 fame-band its criterion.** The three anchors sort cleanly into *resolvable by
anyone* (Yangon — several redundant pins), *expert-only* (Newcastle — two obscure ones), and
*nobody* (Paris). The target is not "has a pin" but **"has a pin the median player can resolve"** —
which was reasoning before this run and is now a measurement shape.

**Cost, measured: 233,701 tokens across six agents (~39k each; expert 41.9k, casual 36.0k).** The
floor is the agent harness, not the prompt or the model — the casual tier on a small model cost
about the same as the expert tier on a large one. A full 20-agent run is therefore **~780k**, not
the 150–250k first estimated. The expert tier agreed with ground truth on every anchor it has seen,
so it may already be saturated on this corpus (S18 found the same for the country rung) — **the
casual tier is where the signal is**, and running it alone halves the cost for little loss.

## The levers this points at

Ranked by expected game payoff per unit of work. **None of them is a prompt rail** — S77 concluded
prompt tuning is at its floor and every residual here points at data or selection.

1. **Guarantee one resolvable pin per menu, and lead with it** (data-side; biggest payoff).
   The working openers each had exactly one. Mark each listing with a retrieved resolvability
   signal — has its own Wikidata item / its own article / is a brand outlet (P1716) — and require at
   least one high-resolvability item in the menu, placed first to exploit the primacy effect
   ([[project-1bit-vivid-detail-hijack]]). Retrieved, never hand-authored
   ([[feedback-ai-driven-choices]]). This is the multi-source data layer earning its keep against
   the *game* rather than against fabrication counters.
2. **Make the pick key select for the game.** Rank on resolvability-weighted naming rather than a
   flat count. The weight comes from the same retrieved signal as lever 1, so the two share their
   input and neither hardcodes a judgement about places. Note the tension to respect: excluding
   negated mentions by pattern-matching prose is the kind of regex judgement
   [[feedback-ai-driven-choices]] warns off — prefer weighting by *what the item is* over parsing
   *how the sentence used it*.
3. **Let ladder depth be a property of the anchor** (design; free). For a district slice the answer
   *is* the sub-place, so naming the parent city is legitimate context rather than a leak, and the
   country/region rungs are already won at start. This is the same conclusion the S81 played game
   pointed at from the other side (which rung strands the player is anchor-dependent) and it belongs
   in [`session-84-clue-design`](../../plans/archive/session-84-clue-design.md).
4. **Settle the ceiling with the @600 read** (already scheduled). 11/30 stopping exactly at 400 means
   `ends_clean` is substantially measuring budget exhaustion on this draw. Watch for the opposite
   failure: more budget spent rambling.
5. **Two instrument levers that unlock the rest** — a cross-anchor repetition counter (finding 4 is
   currently unmeasurable, so no fix could be judged) and an exposure counter that catches exonyms
   and name-inside-venue-name (finding 3). Measurement, not tuning.

## Instrument and environment notes

- **The GPU tier is confirmed in this build, in the main process:**
  `ggml devices: GPUOpenCL (GPU);CPU (CPU)` → `Bonsai loaded on GPU/OpenCL GPUOpenCL in 16,462 ms`.
- **The emulator was considered and rejected on measurement grounds, not time.** Quality counters and
  token counts transfer (same weights, same sampler); absolute latency and prefill share do not
  (prefill is ~88% of wall clock on CPU fallback vs 40% here), which would have made the arm-C cost
  criterion unreadable at its own scale.
- **This phone's OEM log flow-control silently throttles the app's logcat**
  (`OPLUS_LOG_LOAD: LOGS OVER PROC QUOTA(300) … DROPPED`) — mid-batch it looks exactly like an app
  that has stopped. Monitor by polling the records directory, which is ground truth. Same class as
  S83's shell-script false reports.
- **A startup race, not a Wikimedia problem.** The app's auto-started first game failed
  (`MENU_FETCH_FAILED`): all five random pulls hit the fetcher's own 15 s request timeout while the
  16.5 s model load held the process, then the picker fell through to a **curated anchor**
  (`Snowdonia / Llanberis`) whose fetch also failed. That fallback is the same silent corruption of
  the fresh-draw rule S83 hit from a different cause, so it was checked rather than assumed: the
  anchor pool built fine on the same connection (1,113 titles over 8 categories) and a burst of
  requests from the device carrying the exact `WEND_USER_AGENT` returned 200s at 0.2–0.4 s. Anything
  started after the model is loaded is clear of it. The failed record was deleted before arm A so it
  could not pollute the pull.
