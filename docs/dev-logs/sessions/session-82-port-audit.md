# Session 82 — the port audit: getting ALL of the Bonsai work into the game

> Plan: [`session-82`](../../plans/archive/session-82-port-audit.md). Called by the user at S81 close —
> *"if we still have work we've not ported over that's our 1st concern."* Right, and it displaced
> both the read (S83) and the clue design (S84): **the read would have measured unported work
> rather than the model.**

## What this session was for

S80 was called "the model swap" and S81 "the pipeline conversion". Both were true of the **opener
path**, and both were quietly assumed to be true of the *game*. So the job was systematic rather
than opportunistic: walk every surface and every stage, diff it against the spike artefact that
tuned it, and close what was open.

**Three gaps found, all three closed.** One was known going in (the verdict). Two were not, and the
bigger of those had been feeding the model roughly 60% of its tuned material for months.

## The audit

Spike artefacts live in `~/StudioProjects/quant-spike/` (off-repo, not git-tracked).

| # | Surface / stage | Spike artefact | Status |
|---|---|---|---|
| 1 | Opener SYSTEM + TASK | `tune_opener_v5` v9 | ✓ re-verified **by diff** — 1,144 / 487 chars, byte-exact |
| 2 | Opener message shape | `ab_feed_width` arm B | **✗ → FIXED** — arm B fed **18** listing lines; the app fed **13** |
| 3 | Opener sampler | `t4.chat` @ TEMP 0.5 | ✓ 0.5 / 0.9 / 20 / 0 |
| 4 | Opener picker | `tune_opener.pick` | ✓ `(clean, ends_clean, named, -words)`, `clean` composed identically |
| 5 | Live-facts block | `fetch_live.render_live_block` | ✓ lean, condition-first, rounded, wind numeric |
| 6 | Leak rail | `forbidden_terms` + `leak_check` | ✓ phrases + handed-name stripping (improved: P1549/P1705) |
| 7 | **Verdict SYSTEM** | `read_verdict.SYSTEM_V6` | **✗ → FIXED** — was running the E2B v1 baseline |
| 8 | Verdict user message | `read_verdict.READING` | ✓ (v6 copied the glosses *from* the app) |
| 9 | **Stop description budget** | `fetch_context.cap_desc` | **✗ → FIXED** — was a flat 160-char mid-word cut |
| 10 | Eatery description budget | `draw_anchors.render_eatery` | ✓ 160 hard — now via its own renderer |
| 11 | Section order | `draw_anchors.build_user_message` | ✓ country → language → stops → food → weather → task |
| 12 | Anchor selection | `draw_anchors` pool + `classify` | ✓ same categories, aggregate reject, ≥4 listings, `{{geo}}` |
| 13 | Listing parse | `fetch_context.parse_listings` | ✓ `content` → `description`, same fallback |
| 14 | Stop tokens | `t4.STOP` | ✓ equivalent — the JNI breaks on `llama_vocab_is_eog` |
| 15 | Clue surfaces | `read_clues` / `read_rungs` | absent **by design** (Phase 3) |

### Gap 1 — the verdict was still the E2B persona

`systemInstructionFor(Persona.GUESS_VERDICT)` is `read_verdict.SYSTEM_V1` — the baseline S77's whole
arc was measured **against**. v6 was tuned on Bonsai in S77 and never ported, so every verdict the
game has voiced since ran the wrong prompt. This was **the last E2B prompt on the game path**; there
are now exactly two model calls in a game and both use Bonsai-tuned scaffolds.

Ported byte-exact into `BonsaiPrompts.VERDICT_SYSTEM_V6` (722 chars, verified by diff). The band
glosses in `buildVerdictUserMessage` and the sampler were already correct and deliberately untouched.

**Re-read against the band cases, v1 vs v6, best-of-5** — and with the S81 game's own case added to
the harness (`COLD @ 4,640 km`), so the port is checked against the observed failure, not only
against S77's sweep:

| case | v1 (what the game was running) | v6 (ported) |
|---|---|---|
| HOT @ 90 km | *"You're so close, I can feel the heat in the air — like the world is breathing just a little too close."* | *"You're very close, but not quite there."* |
| WARM @ 410 km | *"A warm corner of the world, just shy of the truth…"* | *"You're close, but still off."* |
| LUKEWARM @ 1,450 km | *"You're a little too close for comfort—still in a cozy corner…"* | *"You're a bit too close, but still far off."* |
| COLD @ 3,800 km | *"You're too far from the sun, I see…"* | *"You're far off, not close at all."* |
| **COLD @ 4,640 km (the S81 game)** | 2/5 clean; landscape confab *"buried in snow"*, *"icy corner of the world"* | **5/5 say "far off"; 4/5 clean** |
| FROZEN @ 7,017 km | *"buried in the frost, far from any sun"* | *"You're too far off to be near."* |

**The observed failure is gone.** No v6 candidate on the COLD case softens the band; v1's
characteristic embroidery — which is what produced *"not far off"* on a 4,640 km miss — is absent.
Note v1's LUKEWARM line reads *warmer* than its WARM line, which is the same defect one band over.

**The honest cost, recorded rather than buried:** v6's far bands collapse toward each other. Word
overlap between the two FROZEN cases is **0.75 for v6 against 0.17 for v1**, and COLD/FROZEN now
sound alike too. This is **not a regression the port introduced** — it is S77's *far-band sameness*
finding, which was measured as a **band-granularity problem, not a prompt one** (feeding the real km
*raised* cross-band overlap). v1 hid it under flowery variety that was wrong as often as it was
varied. Two things follow, both for `GuessScoring` / the ladder, not for this string:

- the carried item **split FROZEN (5,000 km → ∞)** stands, and
- **it is wider than FROZEN** — COLD's gloss (*"a long way off, wrong part of the world"*) and
  FROZEN's (*"the wrong side of the world entirely"*) are near-synonyms, so the verdict has nothing
  to differentiate them with. The glosses are **data**, and differentiating them is our side's job.

### Gap 2 — the stop-description budget (the big one, and not on the plan's list)

The app cut **every** description at a flat 160 chars, mid-word. The harness that tuned every
scaffold from v4 to v9 cut **stops** at a sentence boundary under a 500-char / 3-sentence budget,
keeping 160 for **eateries only**. `fetch_context.py` says why, in a comment that names the exact
case: the app's 160 *"is an EATERY-line rendering choice, and for stops it severs the identity facts
we're testing (the Kaaba's 'Covered in black cloth' sits at char ~152, cut at 160)"*.

That is the S71-L1 finding — structured listing descriptions close the recall-confab — and the app
was running at the cut the finding exists to replace.

**Measured on the adopted arm-B feed (139 stop descriptions): 78% were longer than 160 chars.
Median 267, max 496.** The app was feeding roughly 60% of the tuned material, severed mid-word.

Ported as `capStopDescription` (behaviourally identical to `cap_desc`) plus a separate
`renderEateryLine` for food — two renderers, which is what the harness fed. Five unit tests pin it,
built from a **real** Wikivoyage description with expected outputs taken from running the Python on
it, so the test pins the port and not my reading of it. One of them pins a non-obvious property so
nobody "fixes" it into a `max()`: with a long run of short sentences the 3-sentence rule bites
first and yields **less** than 160 chars.

### Gap 3 — a distiller-era ceiling still capping the menu

`DEFAULT_MAX_MENU_LINES = 13` was the **distiller's output ceiling**: how many lines that model pass
was asked to surface. The distiller went in S80; the number stayed, and kept working as a second cap
on top of `balanceListings`'s own `MAX_LISTING_CANDIDATES = 18` — silently dropping up to five
balanced candidates.

Same shape as the `ITINERARY_STOP_CAP` gap S81 closed one stage later. Arm B of the S79 feed-width
A/B was adopted, and **arm B fed 18 listing lines, not 13** (confirmed from the stored run: 23 fed
`- ` lines minus the 5 weather bullets). So the cap **moves** rather than disappearing, exactly as
the Eat/Drink cap did in S81: one ceiling now, applied where the balancing happens.

## Deliberate divergences (recorded so nobody "fixes" a decision)

- **`ITINERARY_ATTEMPTS = 2`** vs the harness's best-of-5 (reads) / best-of-3 (the A/B). S81's
  latency call, and a partial rail subtraction — don't count it twice in the rail audit.
- **Leak phrases floor at ≥3 chars** in the app vs ≥4 in the harness — stricter, so a three-letter
  town name is caught.
- **The live block gates its two halves independently** — a partial Open-Meteo response can't print
  a weather heading with nothing under it.

### One entry came OFF this list — it was never a divergence

I had recorded *"the verdict has no picker"* here as deliberate. It was not. The app took **one
unfiltered sample** where the harness reads best-of-5 **and chooses**, so every played verdict was
systematically worse than the read that adopted v6 — for reasons unrelated to the model or the
prompt. Nobody decided that: it sat next to `ITINERARY_ATTEMPTS = 2` (which *is* a reasoned S81 call)
and inherited its framing. **The same error class as `DEFAULT_MAX_MENU_LINES = 13`** — a leftover
that reads as a decision because it is adjacent to one — and I caught that one and missed this one.

The user's push (*"what is the reluctance to make the change?"*) was right twice over: raising N is
**alignment, which is this session's whole job**, not tuning; and leaving the setups unaligned means
later reads either get confounded or **re-derive verdict behaviour the harness already established**.

**Fixed: `VERDICT_ATTEMPTS = 3`, with a picker.** Affordable where the opener's N is not — a verdict
is ~215 prompt tokens / ~20 s on the CPU fallback against an opener's ~140 s, and ~2 s on GPU, so
best-of-3 costs ~60 s on CPU and ~6 s on GPU. It is not prefill-bound, which is why the two surfaces
get different N.

The key keeps the harness's SHAPE — `(clean, endsClean, brief, -words)` — with `clean` composed from
what we can source honestly. The harness computes `clean` off hardcoded landscape / direction /
address **vocabularies**, and `read_verdict.py` states in its own docstring that those are *"a
DETECTOR in a throwaway harness — never a filter in shipped code"* ([[feedback-ai-driven-choices]]),
so they are **not** ported. In their place:

- **the leak rail** — data-supplied (country, P1549 demonyms, language, P1705 native label), and a
  term the harness could not compute at all because its cases had no anchor. It is the game's one
  hard invariant, and a stronger term than any word list.
- **a `\d` scan** — v6 forbids a number outright, so this is a rule check, not a content judgement.

The no-landscape rail stays where S77 measured it working: **in the prompt** (ocean confab 5/30 →
1–2/30). A picker is the wrong place to re-litigate it.

## The decisive check — the WHOLE built message, app vs harness

The table above verifies alignment component by component. That is not the same as verifying the
thing the model actually receives, and S82's two unpredicted gaps were both found by comparing **what
was fed** rather than code. So, last: rebuild the harness's message from the **same listings** the app
used (the record carries them typed), and diff the whole string.

Feeding the app's own recorded menu, country, language and live block into
`draw_anchors.build_user_message` → `tune_opener_v5.rebuild(…, TASK_V9)` at arm-B caps:

| anchor | stops | eateries | result |
|---|---|---|---|
| Kingston (Ontario) | 16 | 2 | **IDENTICAL — 4,896 chars** |
| Deventer | 16 | 2 | **IDENTICAL — 4,286 chars** |

Byte-for-byte, headings, ordering, both description budgets, the live block and the task join. **The
opener input is aligned end to end, not just component-wise.** Selection still differs run to run
(each side seeds its own shuffle), which is why the test feeds one side's listings to the other —
that isolates *construction*, which is the thing a port can get wrong.

## Checked and fine, with the number

**Context headroom.** The port makes the prompt materially bigger — deliberately. The app's message
is now the same construction as arm B, whose largest over 10 anchors was **6,928 chars ≈ ~1,730
tokens**; with the system prompt and a 400-token generation that is ~2,450 of the JNI's **4,096**
context. Comfortable, and worth having the number because the JNI *logs* a decode failure rather
than throwing one.

**But prefill roughly doubles**, and prefill is 63–71% of wall clock on the CPU tier (~10 tok/s).
On GPU (~18× faster prefill) this is a few seconds. On the emulator it is minutes. This is exactly
the lever S81 flagged and **S83 is the session that measures it** — the observation to confirm or
kill is now a bigger one, not a smaller one.

## Not applicable today, owed at Phase 3

The plan asked about the S76 data cleanup and section order. Both apply to **article section prose**,
and the app feeds none of it to the model — `Understand` is fetched and stored as `rawExcerpt` for
the record only. So:

- **`alt=`-strip / keep-captions** (`fetch_context.strip_media_junk`) is missing from the app's
  `cleanWikitext` and is **not a gap today**. Phase 3's ladder feeds article sections; it becomes one
  the moment it does.
- **Section order (eat-first / primacy)** and the **per-altitude caption policy** (S80: captions are
  the gold at country/region and the misdirection vector at continent) are Phase 3 concerns for the
  same reason.

Flagged here so the ladder build inherits them rather than rediscovering them.

## Verification

- **202 unit tests green** (was 197; 5 new on the ported cap), `assembleDebug -PwendOpencl` clean.
- **All three ported scaffolds diffed, not eyeballed** — `OPENER_SYSTEM_V9` 1,144, `OPENER_TASK_V9`
  487, `VERDICT_SYSTEM_V6` 722 chars, byte-exact against the Python
  (`scratchpad/diffprompts.py` extracts the Kotlin literal and unified-diffs it).
- **Verdict band cases re-read host-side**, v1 vs v6 over 7 cases × best-of-5 →
  `~/StudioProjects/quant-spike/read_verdict_v1-v6.md`.
- **Emulator end-to-end run** — `Wend_Bonsai`, CPU tier, two random anchors, a full game played.

### The emulator run (Kingston (Ontario), then Deventer)

Both data fixes are visible in one line: `92 listings → 18 balanced candidates); 18 menu lines`,
where the deleted ceiling would have fed 13. **v6 voiced a live verdict** —
*"You're close, but not quite there. The warmth lingers just a little too close to the edge…"* on a
WARM guess 568 km out: second person, no number, no direction, no landscape, and it does not
contradict the band. That is the port working in the game, not just in the harness.

**Timings, and where they go** (CPU, no OpenCL on this emulator):

| | prompt | prefill | generation | attempt |
|---|---|---|---|---|
| Kingston attempt 0 | 1,401 tok | 123.0 s (11.4 tok/s) | 148 tok / 17.3 s | 140.5 s |
| Kingston attempt 1 | 1,401 tok | 127.9 s | 299 tok / 35.7 s | 163.7 s |
| Deventer attempt 0 | 1,322 tok | 116.1 s | 251 tok / 29.1 s | 145.3 s |
| **verdict** | 215 tok | 17.6 s | 28 tok / 2.8 s | 20.4 s |

**Prefill is ~88% of wall clock**, up from S81's 63–71%. Decomposing the Kingston prompt: 4,896
chars ≈ 1,224 tokens, of which the material restored above the old flat-160 cut is **915 chars ≈ 228
tokens ≈ 19% of the prompt**. So the size increase is roughly one fifth "the descriptions we were
severing" and the rest the five extra menu lines plus a naturally rich article (92 listings).

Two things follow. **Prefill barely beats generation (11.4 vs 8.4–8.6 tok/s)**, which is the Q1_0
general-kernel signature S72 predicted and S73/S80 measured — on a normal quant prefill runs
10–50× decode. And **the GPU tier is precisely what fixes that** (S74: prefill ~18× faster), so this
is a CPU-fallback cost, not a design cost. It does raise the value of the owed real-hardware check
from "nice to have" to "the next ten minutes worth spending".

### Two observations from the run — recorded, NOT fixed (this session does no tuning)

**1. Both Kingston attempts leaked, and the picker preferred the worse leak.** Attempt 0 wrote
*"aged English butter"* (the language name); attempt 1 wrote ***"the old docks at Kingston"*** — a
bare town name, the real thing. With `clean` false for both, the host key falls through
`ends_clean` (tied) to **naming**, and attempt 1 named 2 stops against attempt 0's 1 — so the term
that exists to reward locating detail selected the candidate that hands the answer over.

This is a property of the ported key, not a porting error: **the key has no leak-severity ordering,
because in the harness at best-of-5 an all-candidates-leak case was rare.** At `ITINERARY_ATTEMPTS
= 2` it is not rare. Belongs to the rail audit / S83, and the honest options are more attempts, a
severity rank (bare-name > language name), or accepting it.

**2. Deventer's opener came back `clean=true` on both attempts** with 3/18 named — so the leak above
tracks the anchor, not the change. `Kingston` is a common English word in a way `Deventer` is not.

**3. THE VERDICT FABRICATES A COMPARISON TO THE PREVIOUS GUESS — and the S77 harness cannot see
it.** The played Deventer sequence (user's read: *"the response hot cold to guesses honestly reads as
nonsense"*), and they are right:

| guess | distance | v6 said |
|---|---|---|
| 1 | 358 km (WARM) | *"You're close, but not quite there. The warmth whispers that you're near the edge, not the center."* |
| 2 | **625 km — FARTHER** (LUKEWARM) | *"You're **a bit closer than expected**, but still far from the spot."* |

The player moved **267 km further away** and was told they got closer. **The verdict is handed only
the current band** — it has never been told a previous guess exists — so *every* comparative it
produces is invented, and at 1-bit it reaches for them. This is **not** the defect S82 fixed (v1
contradicting its own band); it is a different one, and it survived S77 because **`read_verdict.py`
reads one case in isolation while the player experiences a SEQUENCE.** A per-case harness is
structurally blind to it.

**DECIDED (user, in session) — feed the guess HISTORY, don't rail the comparative off.** The
model reached for a comparison because a comparison is the natural thing to say; the defect is that
it had no data for one. So hand it **the previous guesses (or at least the last few)** and let it
ground the line in what actually happened. The user's framing is the important part: this is
*"actually allowing the model to try and guide us to the location via info its been fed"* — the same
principle as everywhere else in this project (the model narrates from fed facts; it is never the
source), applied to a surface that had been starved of them.

**This belongs to the clue tuning ([`session-84`](../../plans/archive/session-84-clue-design.md)), not to a
patch here** — the verdict and the ladder's clue are the same conversation to a player, and a guess
history is exactly what makes a clue *responsive* rather than lateral. Rejected alternative: a prompt
rail forbidding comparison to any other guess — cheaper, but it removes the capability instead of
supplying the data, and the whole point is the model doing more work, not less
([[feedback-ai-driven-choices]], and S79's *"the goal is the small model doing as much work as it can
be tuned to"*).

Carried caveat for whoever builds it: S77's v3 measured that feeding raw km *raised* cross-band
overlap — but that was feeding the CURRENT distance to differentiate bands, which is a different
question from feeding the HISTORY to make a comparison true.

Also visible in the same pair: **adjacent bands read alike** ("near the edge, not the center" vs "a
gentle push toward the right edge, but not quite there") — the same sameness the FROZEN pair showed,
now at WARM→LUKEWARM.

**4. THE MODEL DROPPED AN EXPLICIT CONDITIONAL OUT OF THE TEXT IT WAS NARRATING, then confabulated
against the fed weather.** The Deventer opener's second paragraph:

> *"The **De Scheg** stood in the early morning, **its ice skating rink frozen over with a fine layer
> of frost**, the curling rink lit with soft red glow…"*

What it was fed, in the same message:

> *"De Scheg — Sports and activity centre in Colmschate. Aside from **swimming pools**, De Scheg also
> allows for ice skating and curling **during some parts of the year**. It also offers facilities to
> play squash."*
>
> *"Today is **Monday 10 August 2026**. …partly cloudy · **25°C now**, feels like 25°C · high 26°C,
> low 18°C"*

So this is **not** the model merely failing to infer seasonality. Three separate failures stack:

- **The conditional was IN the fed text and got dropped.** *"during some parts of the year"* is
  right there, in the sentence it narrated from.
- **It chose the season-INAPPROPRIATE item from a listing that offered season-appropriate ones.**
  Swimming pools and squash were on the same line; it took the ice.
- **It then ADDED a detail contradicting the fed weather** — *"frozen over with a fine layer of
  frost"* against 25°C. That is confabulation, not faithful narration.

This is **[[project-1bit-vivid-detail-hijack]] one level down** — S76's mechanism (latch onto the most
vivid fed detail) operating *within a single listing* rather than across article sections. Ice beats
swimming pools; the qualifier attached to the ice is not weighed at all.

**And the same opener got the weekday wrong** — *"a quiet **Tuesday**"* against the fed *Monday 10
August 2026*. The live-facts lever exists partly to kill weekday-bleed ([[project-live-facts-lever]]);
here the real weekday was fed and overridden anyway.

**The weather channel itself is CORRECT** — verified against the live API: Deventer was fed *"partly
cloudy · 25°C now · high 26 low 18 · wind 14 km/h"* against a live `temperature_2m: 25.6,
weather_code: 0, max 25.5, min 17.5, wind 15.8, Europe/Amsterdam`, on the place's own local date. The
data layer did its job; the narrator did not use it.

Kingston shows the milder version of the same thing — *"The rink in Victoria Park was cold… like the
ice had grown thinner"* off a listing reading *"an open rink for skating amidst the trees"*, which
carries **no** seasonal qualifier, so there the model had nothing to drop.

⇒ **This is a NARRATION failure with a data-shaped fix available**, and it is squarely S83's read
material: the typed `hours` field carries opening season on 41% of listings, and the question is
whether feeding it as a *typed field* (rather than leaving the condition buried in prose, where it
demonstrably gets dropped) is one of the "are the typed fields worth feeding" A/B arms. Note the
honest counter-argument: a rink is a **good clue** about what kind of place this is, so the goal is
not to suppress it but to have Pip not be *frozen* in August.

**5. No clues exist yet, by design.** `clue_reveals: []`, and the Kingston game ended
`OUT_OF_GUESSES` after three guesses with nothing between them but the warmth band and the
deterministic right-country/wrong-region line. That is the S80 deletion (the E2B rotation generated
every clue before any guess existed) and clues return in Phase 3 as the ladder. **This game is a
second data point for the S84 clue design**, alongside the S81 Awashima record.

## The one thing this session did NOT do

**No tuning.** Every change here restores something measured elsewhere; nothing was adjusted by
taste. The read is S83's, deliberately, and it is now reading a game that actually runs the work.

**Still owed, still deferred:** the **real-hardware GPU check**. The emulator is CPU-only, so
`narrator ready on GPU/OpenCL Adreno …` remains unconfirmed for this build. Ten minutes with a
device attached; it gates nothing here.
