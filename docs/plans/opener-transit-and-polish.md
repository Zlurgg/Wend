# Plan — the transit / getting-around lever (+ two S29 polish levers + a place-as-a-lever probe)

> **OUTCOME — S30 continued (2026-06-27): polish DONE + probe DONE; plan complete.** The two polish
> levers and the place-probe all landed (the transit lever stayed struck — see the box below). **Pull-tic
> (lever C):** show-don't-tell line added to `GUESS_OPENER_STANCE` → over-narration gone **13/32 → 0/32**
> of openers; the model leads with the concrete bit instead. **REVERSE_CHRONO (lever B):** recap-tail
> forbidden → ends on the first stop, no *"I started the day by…"* tail, length back in band. Appetite
> character intact. **Continent/stone probe (lever D):** added New Orleans + Sydney plainly (no curation —
> [[feedback-dont-curate-anchors]]); **(Q1)** place is a strong variety lever (6 distinct non-UK places,
> 0 errors); **(Q2)** the UK-stone reflex SPLITS — material/mood UK-grounded (place dissolves it), the
> sensory-*gesture* armature model-deep (a breakpoint-map data point). Full record:
> [`session-30-opener-polish`](../test-results/session-30-opener-polish.md) +
> [`session-30-openers-readable`](../test-results/session-30-openers-readable.md). **This plan is closed.**
>
> **OUTCOME — S30 transit spike (2026-06-27): TRANSIT LEVER DROPPED.** Built a typed-only spike before
> committing; it returned a decisive negative — full record:
> [`session-30-transit-spike`](../test-results/session-30-transit-spike.md). **Step 0** found transit
> is *menu-gated* (Wikivoyage "Get around" is structurally dropped; only heritage-railway-as-attraction
> survives). Un-dropping `type=go` surfaced mostly **arrival-logistics junk** (airports / park-rides /
> stations), and the planner under-picked the one distinctive case (Cambridge punts). The writer
> "ride it as a means" directive **confabulated transport** (a hallucinated bus #13, an invented ferry
> — 11 ridden vehicles in the transit arm vs 0 without it). A reframe to "vary how Pip moves between
> scenes" **killed the confab (12→2)** but only **verb-swapped** the monotony (walked→moved) and read
> as a **wash / slight regression** vs S29 (it diluted the appetite — the load-bearing win). →
> **transit-as-means is an E2B wall** ([[project-transit-confabulates-e2b]]); spike code reverted to
> the S29 baseline. **Kept takeaways:** prose-mining is *not* needed; the structured-listing shape is
> right and the lever is section *selection* (the S29 See/Do/Buy/Eat/Drink set was already correct;
> `go`/`sleep` are junk). **The rest of this plan is UNCHANGED and live** — the pull-tic fix, the
> REVERSE_CHRONO fix, and the continent/stone probe go to a clean session:
> [`session-30-opener-polish`](../handovers/session-30-opener-polish.md). Strike lever A (transit) and
> Step 0 and the place-probe's transit-caveat line below; everything else stands.

> **Planned 2026-06-27 (S30 planning session), for a fresh implementation session.** S29 shipped
> the appetite × form opener (persona-as-want bites at the opener; crew =
> Forager/Talker/Rambler/Magpie/Time-digger — a validated, reproduced win). Reading those 64 openers
> surfaced the next wall: **nearly every opener moves by *"I walked… I headed to"* — walking is the
> universal connective tissue; another mode only ever appears as a *destination*, never a *means
> between stops*.** This plan lifts that, prompt-first, plus the two smaller S29 polish levers and a
> cheap user-requested place-probe. Read first:
> [`session-29-appetite-form-ab`](../test-results/session-29-appetite-form-ab.md) (the read that
> surfaced it) + [`session-29-appetite-personas-forms`](../dev-logs/sessions/session-29-appetite-personas-forms.md).

## Why (the finding, with evidence)

**Transit (highest-value).** Across the S29 appetite arm, Pip *gets around by walking* in essentially
every opener — *"I walked from… I moved toward… I headed to."* Where another mode appears it is a
**destination** ("ride the Llanberis Lake Railway"), never the **means between stops**. Yet **how you
get around is locale-distinctive** — punts in Cambridge, a steam railway / funicular in Snowdonia,
ferries at Whitstable, trams in Edinburgh — so foregrounding *local methods of getting between
activities, where the place has one*, adds **variety AND guessability** at once: it surfaces the
Walker clue-lens vector (Probe 5 Walker 8/8) inside the opener. The writer prompt already has a weak
line for this — `"Pip moves the way the place suggests."` / `"Pip travels the way the place
suggests."` (`buildOpenerWriteUserMessage`, both branches) — but it doesn't bite. Strengthen it into
a real positive directive, with the **#2 constrained-RAG caveat**: only where the place actually has a
distinctive way, **never invent transit that isn't there** (E2B confabulates when pushed past the
material — the S28 inland-tide reflex is the proof, #10/[[project-forms-packaging-not-mode]]).

Two smaller S29 reader-level problems, folded in (both prompt-only, positive-steering):

- **Length + REVERSE_CHRONO ramble.** The appetite openers run long (300–445 w); **REVERSE_CHRONO**
  pads and tacks on a redundant *"I started the day by…"* final paragraph restating the day. S29's
  tidy fixed the S28 double-"morning" but not the padding. → **drop-or-fix.**
- **The "the pull was…" meta-thesis tic** (new, introduced by the `GUESS_OPENER_STANCE` voice). The
  model over-narrates its own motive — *"the whole day was about…", "that's what I chased.", "the pull
  was always toward…"*. Essayistic / try-hard; the S29 analogue of the S28 "small" tic. → a
  show-don't-tell nudge.

Plus a cheap user-requested probe (separate run, not the main A/B):

- **Place as a lever** — drop **one distinctive non-UK city per continent** (Kyoto / Fez / Salvador /
  New Orleans / Sydney — UK covers Europe in the main A/B) into the same treatment arm to test (a)
  whether *place itself* is a variety lever (very different menus → very different days, independent of
  appetite/form) and (b) the **UK-stone hypothesis** — does the "stone under my hand" / grey-damp
  reflex pool persist off the UK material (wood/paper Kyoto, zellij/cedar Fez, brick/wrought-iron New
  Orleans)? **Vanishes → grounded-UK detail (a variety problem); persists across the whole material
  spread → a deeper model reflex (a breakpoint-map data point).** The continent spread also gives a
  free non-UK test of the transit caveat (Salvador funicular, NOLA streetcars, Sydney ferries).

## Hard constraints (carried — the plan must honour all; do not relitigate)

0. **One model, prompt-first (Lever 1).** Every change is a prompt-side directive on the shipped E2B.
   No model tuning — Lever 2 (tune Pip) stays parked; the want + interiority work prompt-only on E2B.
1. **No output suppression / no hardcoding the model off things** (the user's standing call; audited
   clean in S29). The only "don't do X" lever is **prompt-side directives** — steer *positively*. In
   particular **do not add stone-reflex suppression**: the "stone" reflex is largely *grounded* (UK
   places genuinely are stone) → a variety problem, not confabulation; logged not fought. The transit
   directive must be a *positive* "travel by the local way where it's here," not a "stop saying walked."
2. **Constrained RAG (#2).** Never demand more than the material supports. Transit Pip narrates must be
   **really there** — supported by the menu / picks. Never invent a ferry/tram/punt that isn't in the
   data. This is the load-bearing caveat for the whole lever.
3. **Appetite = want, never tone** ([[project-persona-voice-only]]) — unchanged. Voice is the output.
4. **Conditions, not example lists (#16).** The transit directive names a *property* ("the place's own
   particular way of getting around"), not an enumeration of modes — an example list
   (ferry/funicular/punt/tram) would crystallise as fixed vocabulary and get pasted regardless of
   place. Keep illustrative modes out of the prompt (they're fine in this doc; not in `Prompts.kt`).
5. **Measure-first (#23).** N=1 reads are hypothesis-generating; the arbiter is the A/B + the human
   read over ≥2 runs' worth of cells. Don't commit a wording on a single roll.
6. **Harness-driving** ([[feedback-harness-driving]]) — the user drives the buttons; I prep + monitor
   + analyse. Don't `adb input tap` the harness.

## The levers

### A. Transit — strengthen the weak "moves the way the place suggests" into a real positive directive

The directive lives in `buildOpenerWriteUserMessage` (the writer user message), gated by a new
**arm-level `transit: Boolean`** flag so the S30 A/B can isolate it. Shape (exact wording to settle in
the implementation session; #16 conditions-not-examples):

- **Use the place's own way of getting around, where it's really here.** "If this place has its own
  particular way of getting between places, and it's among what's around you, travel by it — and let
  the going be part of the day, not just somewhere you arrived."
- **Transit items are connective tissue, not destinations.** "When one of the things you went to is a
  way of moving — a railway, a boat, a lift — use it to get from one stop to the next, not only as a
  stop in itself."
- **The #2 caveat, positively framed.** "Don't make every leg a walk; but never invent a way of
  getting around that isn't really here." (Positive: *vary the mode where it exists*; not: *stop
  saying walked*.)

**Where it goes / how it toggles.** Add `transit: Boolean = false` to `buildOpenerWriteUserMessage`
and thread it through `TwoStageOpenerRunner.run` → `runCell`. `transit = false` reproduces the **exact
S29 appetite × form arm** (keeps the current weak line) — that is the S30 baseline, so transit is the
only moving part. `transit = true` swaps in the strong directive. Applies to the appetite arm (the
product arm); leave the bare-`GUESS_OPENER` path untouched.

**Planner dependency (the load-bearing risk — pre-check it before the run).** For the writer to travel
by a local mode, the **planner must have picked the transit item.** Menus usually carry them (Snowdon
Mtn Railway, Llanberis Lake Railway, ferries), and the **Rambler** appetite already biases "the going
itself" — so transit composes with Rambler for free. For other appetites the transit item may not be
picked. **Pre-check this on the existing S29 batch JSONs before burning a device run (Step 0 below):**
a human scan of the S29 `picked_items` counting how many of the 32 cells already include a transit-type
item. (Human scan, not code — "is this a transit item" is a semantic judgment we don't hardcode,
[[feedback-ai-driven-choices]].) **If it's near-zero, writer-only transit is dead on arrival** → the
light planner transit-bias must go into *this* pass after all (the `appetite` planner block in
`buildOpenerPlanUserMessage` is the natural home — "lean a pick toward how you'd get around here, where
the list has one"). **If it's healthy (say ≥⅓ of cells), keep the change writer-only** for a clean read
and leave the planner nudge as the named, deferred fallback. Either way, **measure** post-run whether
picks include a transit item and whether the writer used it.

### B. REVERSE_CHRONO — drop-or-fix (decision deferred to the read, default = one fix attempt then drop)

S29 already tidied the wording once (killed the S28 double-"morning"); it still pads + tails. Options:

- **Fix (try first, cheap):** tighten the shape directive to forbid the recap tail explicitly — e.g.
  "…tell each stop once, working backwards; do not add a closing paragraph that starts the day over or
  sums it up." Composes with lever E (natural length) already in place.
- **Drop (fallback):** remove `REVERSE_CHRONO` from `OPENER_FORM_SHAPES` → `OPENER_ROTATION_FORMS`
  becomes CHRONO / NOTEBOOK / SNAPSHOTS (3 forms). 3 × 5 appetites is still coprime → pairs still
  decorrelate. This is the safe outcome if the fix doesn't hold (S22 flagged reverse-tellings as
  coin-flips even at 4B; a form that reliably pads buys no net variety).

Applied to **both** S30 arms (it's a quality fix, not the A/B variable). Recommendation: ship the fix
attempt in the run; if the read still shows padding/recap-tails, drop it in the write-up.

### C. The "pull was…" meta-thesis tic — a show-don't-tell nudge in `GUESS_OPENER_STANCE`

The tic is *seeded by the stance itself* — "Lead with the part that was worth the trip" + the appetite
block's "That pull is what you noticed most" invite the model to *state* its motive. Fix: add a
show-don't-tell line to `GUESS_OPENER_STANCE` (and/or soften the appetite-block wording) that keeps the
lead-with-the-bit stance but **enacts the pull instead of narrating it** — e.g. "Show what pulled you in
by what you did and lingered on; don't tell the reader what the day 'was about' or what you 'chased'."
Careful not to undo the stance (the lead-with-the-bit core stays). Applied to **both** S30 arms (both
use the stance now). Watch in the read that lever-A's "let the going be part of the day" doesn't
re-introduce a *transit* version of the tic.

### D. Place-as-a-lever probe — one city per continent (a separate run, not the main A/B)

A **third harness button** runs the **treatment arm** (appetite × form + transit) over a spread of
**one distinctive city per continent**, plus a within-Europe stone control. The UK home set already
represents **Europe** in the main A/B (it's the comparison/baseline), so the probe adds the *other five*
inhabited continents — maximising the material-palette spread, which is what makes both reads below
decisive — and **Lyon** as a *European-stone* gradient point.

| Continent | City → country | Material palette *(our read-expectation, NOT prompt input — see below)* | In corpus? |
|---|---|---|---|
| Asia | **Kyoto → Japan** | wood / paper / tatami | ✅ verified |
| Africa | **Fez → Morocco** | zellij / cedar / tannery | ✅ verified |
| South America | **Salvador → Brazil** | colonial baroque / tropical (Elevador Lacerda transit) | ✅ verified |
| North America | **New Orleans → USA** | brick / wrought-iron / stucco (streetcars transit) | ⚠️ NEW — verify resolve |
| Oceania | **Sydney → Australia** | harbour / sandstone (ferries transit) | ⚠️ NEW — verify resolve |
| *Europe control* | **Lyon → France** | French *stone* (the gradient point) | ✅ verified |
| *(Europe ref)* | *UK home set = the baseline* | grey stone / damp (the reflex under test) | — |

> **No-hardcoding guardrail (the load-bearing point of this probe).** The material-palette column is
> **our expectation for *reading the output* — it never enters a prompt.** The model receives only the
> **label** (`"Kyoto"`) → the **live Wikivoyage article** it distils the menu from *itself* → the
> **place-agnostic** appetite / form / transit directives (conditions, #16; no place→material map, no
> example lists in `Prompts.kt`). We do **not** tell it "Japan → paper mats" — that is precisely what
> we're testing whether it reaches for *unprompted*. Hardcoding the palette would make the stone test
> answer itself and prove nothing ([[feedback-ai-driven-choices]], constraint 1). Same rule as lever
> A's transit illustration: examples live in this doc, never in the prompt.

Two reads:

- **(a) place as variety lever** — do very different menus produce very different days, independent of
  appetite/form? (Day-to-day divergence + content, compared against the UK anchors.)
- **(b) the UK-stone hypothesis (decisive test)** — scan the openers for the stone / grey-damp reflex
  pool. **Vanishes off the UK material → grounded-UK detail (a variety problem); persists regardless of
  place → a deeper model reflex** (breakpoint-map data point). No suppression either way — this is a
  *measurement*, per constraint 1. The spread sharpens this into a **gradient**: a reflex that survives
  into wood-Kyoto AND zellij-Fez AND brick-New-Orleans is far more clearly model-deep than one read off
  two places — and **Lyon is the control that closes it**: if the stone reflex persists in stone-Lyon
  but vanishes off the non-stone cities, that is the strongest form of *grounded-in-stone-material*
  evidence (stone places → stone reflex; non-stone → not). **Bonus — the transit lever rides along:**
  Salvador's funicular, New Orleans' streetcars, Sydney's ferries are a free non-UK test of lever A's
  never-invent caveat.

**Sample: 6 anchors × 5 jitters = 30 cells** (its own `TwoStageOpenerRunner`, `jittersPerAnchor = 5`,
vs 4 for the UK A/B). Why ×5: the appetite axis has **5** members and `appetite = cellIdx % 5`, so at
exactly 5 jitters **every anchor sees each appetite once** — clean coverage for the per-appetite
stone-reflex breakdown, with forms (3–4) decorrelating across the pairs (coprime). 30 cells is more
material-diverse *and* a firmer count than the earlier 2×8=16, at ~½ the main A/B (~30 openers on
emulator CPU).

**Two NEW anchors need live resolve-verification before the run** (same bar the corpus documents for
its members — does label-search land a rich See/Do/Eat article?): New Orleans, Sydney. Both are major
cities with extensive Wikivoyage articles, so this is a formality, but check it in the build (a thin
resolve falls back per the fetcher and would quietly weaken the probe). **Caveat — Sydney's sandstone
is a mild stone-confound** for read (b); if it muddies the verdict, **Auckland (NZ)** — volcanic /
non-grey-stone, ferries — is the cleaner-material Oceania alternative. Likewise **Oaxaca / Mexico City**
is the alt for North America if a non-Western-material contrast is wanted over New Orleans.

## Measurement (the arbiter)

The S30 A/B isolates **transit**; B + C are applied to both arms (read against S29 to confirm they
improved). The human read is load-bearing — overlap can't see character, and the S29 overlap drop was
partly **length-confounded** (the appetite arm runs 2–3× longer).

1. **① BASELINE = S29 appetite × form (transit off)** vs **② TREATMENT = appetite × form + transit
   (on)**, 8 UK anchors × 4, both with the B (reverse) + C (pull-tic) fixes applied. User drives.
2. **Transit read (the headline):** in the treatment arm, do openers move *by a local mode between
   stops* where the place has one — and only where it's really in the menu? Operational definition of
   the win — **means, not destination**: *"Pip boards/takes X and it carries Pip from one stop to the
   next"* counts; *"Pip visited X"* does not. Count cells where transit is (i) picked by the planner,
   (ii) used as a *means* (per that definition), (iii) **invented / wrong-for-place** (the failure to
   watch — must be ~0; if E2B confabulates transit, the lever is #2-bound → a breakpoint-map note).
   Stratify per anchor (Cambridge punts / Snowdonia railway / Whitstable ferry should be the strong
   cells; inland museum anchors the weak ones).
3. **Variety:** per-anchor opener word-overlap (same Jaccard calc as the S28/S29 docs), treatment vs
   baseline. **The within-S30 A/B is *cleaner* on length than S29's was** — both arms already run the
   long appetite stance, so transit's *incremental* length is small and the ①vs② overlap delta is far
   less length-driven than S29's baseline-vs-appetite delta. Still report per-arm word counts, and
   **watch that transit doesn't itself balloon length** (if it does, the overlap drop is suspect again
   and the content read is the arbiter).
4. **Polish reads (verified by direct inspection of the S30 output, NOT by a confounded cross-run
   overlap delta vs S29 — B and C changed together, and it's a different-seed run, #23):**
   REVERSE_CHRONO cells — is the recap-tail/padding gone *in the new output*? (decide fix-vs-drop
   here). Pull-tic scan — count "the day was about / the pull was / what I chased" sentences in the
   S30 arms (should be ~0); the S29 count is the reference point, not a controlled comparison.
5. **Continent probe (separate):** the one-city-per-continent set + Lyon control (Kyoto / Fez /
   Salvador / New Orleans / Sydney / **Lyon**) appetite×form+transit — stone-reflex scan across the
   material spread as a **gradient** (reflex surviving into wood/zellij/brick = model-deep; persisting
   in stone-Lyon but gone off the non-stone cities = grounded-in-stone — the decisive read) +
   place-as-variety read + free non-UK transit-caveat check.
6. **Gated guesser-eval** ([[feedback-guesser-eval-explicit]]) — **explicit-only, not run by default.**
   The proper arbiter for whether transit + appetites help the *median* guesser's ladder-climb
   (transit foregrounds recognisable signal, but watch it doesn't thin the clue set). Flag, don't run.

## Files + tests

- `androidApp/.../harness/Prompts.kt`
  - `GUESS_OPENER_STANCE` — add the show-don't-tell line (lever C).
  - `buildOpenerWriteUserMessage` — add `transit: Boolean = false`; strong positive transit directive
    when true, keep the weak line when false (lever A). Keep #16 conditions-not-examples.
  - `OPENER_FORM_SHAPES` (`REVERSE_CHRONO`) — tighten (lever B) or remove if dropped.
  - New `PROMPT_STRATEGY_OPENER_WRITER_V5_APPETITE_FORM_TRANSIT` const for the treatment arm's writer
    strategy label — **name it to encode the content, not just "V5"** (the doc-level "V5 form-rotation"
    of thread B is a different naming space; an unqualified `V5` would collide). The S30 baseline reuses
    the existing `..._V4_APPETITE_FORM` label since it *is* that arm with transit off.
- `androidApp/.../harness/TwoStageOpenerRunner.kt` — thread `transit: Boolean = false` through
  `run` → `runCell` → `buildOpenerWriteUserMessage`; record `transit` on the cell (parallel to
  `form`/`appetite`) for the analysis.
- `androidApp/.../harness/OverpassClient.kt` — add **New Orleans → USA** + **Sydney → Australia** to
  `MultiCountryAnchors.corpus` (extends the country spread — explicitly a Step-D corpus knob per S18,
  so it composes with the guesser-eval too; not a one-off). Then a small `continentProbe` list selects
  the six probe anchors from the corpus (Kyoto / Fez / Salvador / New Orleans / Sydney + the **Lyon**
  stone control) — keep it a list, don't add a new object (engineering bar). Coords for the two new
  anchors are the geo fallback only; the label is the primary resolver.
- `androidApp/.../harness/HarnessActivity.kt` + `HarnessScreen.kt` — re-point: ① baseline = appetite ×
  form transit-off; ② treatment = appetite × form transit-on; add ③ CONTINENT PROBE (treatment) over
  the `continentProbe` list — **its own `TwoStageOpenerRunner` instance with `jittersPerAnchor = 5`**
  (the ①/② UK runner stays at 4). `batchIdPrefix` → `session-30-opener`.
- `androidApp/src/test/.../PromptsTest.kt` — assert the transit directive is present iff
  `transit = true`; assert the strong directive carries the never-invent caveat; **regression guard:
  assert `buildOpenerWriteUserMessage(transit = false, …)` is byte-identical to the S29 appetite-arm
  message** (cheap proof the baseline arm is untouched — stronger than eyeballing the A/B files); if
  REVERSE_CHRONO is dropped, update the form-set test. (Host JVM — remember Android ICU regex
  strictness if any new regex lands, [[project-android-icu-regex]].)

## Risks / open questions

- **Planner doesn't pick the transit item → nothing to narrate.** Most likely failure. Mitigation:
  measure pick-inclusion; the Rambler appetite covers it for free; a light planner transit-bias is the
  named deferred fallback (don't pre-build).
- **E2B invents transit despite the #2 caveat** (the confabulation hazard the inland-tide reflex
  warns of). If wrong-for-place transit shows up, the lever is genuinely material-bound at E2B — a
  **breakpoint-map data point**, not a wording bug. Measure before concluding (#23).
- **Transit dilutes the appetite differentiation that *was* S29's win** (the subtle one). Rambler
  already = "the going itself"; bolting transit onto *all five* appetites pulls every opener toward
  movement content (a Forager opener now also foregrounds a tram ride), homogenising the crew back
  together. Transit must stay **subordinate to the appetite — one distinctive leg, not the spine.**
  The read must check the appetites still read as five different people (the S29 headline), not that
  they've all become Ramblers. If transit and appetite fight, appetite wins (it's the validated lever).
- **REVERSE_CHRONO × transit tangle** — a backwards-told day *plus* transit-between-stops is doubly
  hard for E2B. Another reason to lean **drop** on REVERSE if its fix wobbles, rather than carry a
  form that compounds with the new lever.
- **Transit re-tilts toward a walking/route tour-log** (over-correcting lever B's "the going as the
  day"). Watch the read — transit should be *one distinctive leg*, not the spine.
- **Length confound persists** — the overlap metric stays partly length-driven; lean on the content
  read.
- **REVERSE_CHRONO fix may not hold** (S22 coin-flip risk) — default to dropping it if so.

## Sequence (for the implementation session)

0. **Step 0 — planner pre-check (do this FIRST, before any code).** Human-scan the existing S29 batch
   JSONs' `picked_items` (in `docs/test-results/` / pulled device files) and count how many of the 32
   cells already include a transit-type item. **This decides whether lever A stays writer-only or needs
   the planner transit-bias in this pass** (see lever A's planner-dependency note). Costs minutes,
   reuses data we have, and can save a whole inconclusive device run (#23 measure-first).
1. Lever C (stance pull-tic fix) + lever B (REVERSE_CHRONO tighten) — they apply to both arms, so land
   them before the A/B split. Tests updated alongside.
2. Lever A (transit toggle) — builder + runner thread + prompt-strategy const + tests (incl. the
   baseline-byte-identical regression guard). Planner transit-bias too **only if Step 0 said so.**
3. Re-point the harness buttons (① baseline transit-off / ② treatment transit-on) + add ③ continent
   probe (6 cities × 5 = 30, incl. the Lyon stone control); add New Orleans + Sydney to the corpus +
   **verify both resolve live** before
   the run; `batchIdPrefix` → `session-30-opener`. `assembleDebug` green; unit tests green.
4. User drives ① + ② over 8 UK anchors × 4 → transit read (the qualitative headline) + variety +
   polish reads. **One run is enough for the transit *content* read; a second run only if the overlap
   *number* turns out load-bearing** (transit is a content lever, less seed-sensitive than a metric).
5. User drives ③ continent probe (transit-on, to match the UK treatment arm it's compared against) →
   stone-hypothesis across the material spread + place-as-variety read.
6. Decide REVERSE_CHRONO fix-vs-drop from the read. Write up:
   `docs/test-results/session-30-*` + `docs/dev-logs/sessions/session-30-*` + index line; update
   [[project-forms-packaging-not-mode]] if transit changes the tour-log verdict; note the place-probe
   result in `data-enrichment-direction.md` if it bears on the stone hypothesis.

## Carried-forward (don't re-derive)

- **S29 is the validated baseline** — appetite × form is a reproduced win (overlap ≈0.18→0.13 over two
  runs; persona-as-want bites as a reader). Crew final: Forager / Talker / Rambler / Magpie /
  Time-digger. S30 builds *on top of* it; the A/B baseline is the S29 treatment arm, not S28.
- **Orthogonality is the discipline (#12/#4 at the opener level).** An appetite/lever bites IFF it
  forces a *non-default action*. Transit-as-a-*means* is a non-default action (the model defaults to
  walking); transit-as-a-*destination* is already the default and won't add variety. This is exactly
  why the lever targets *getting between stops*, not "mention transit."
- **No PostProcessor / no output suppression anywhere** (audited S29; gone since S13.0, #22). Displayed
  prose is raw model output, whitespace-trimmed. Keep it that way — steer by prompt only.
- **Deferred (explicit-only / parked):** the **gold-corpus capture** (Lever-2 training set) — still
  deferred until the opener settles post-transit; **Lever 2 (tune Pip)** parked; the **gated
  guesser-eval** explicit-only.

## What this is NOT

- Not Lever 2 / pilot training / the model fork (prompt-first only this pass).
- Not a planner redesign (transit is writer-side; planner bias is a deferred fallback).
- Not stone-reflex suppression (the user's call — grounded, logged not fought).
- Not the gold-corpus capture (deferred until the opener settles post-transit).
- Not the gated guesser-eval as standard work (explicit-only).
