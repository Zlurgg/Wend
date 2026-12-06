### Session 30 (continued) — opener polish + the continent/stone probe (implemented + measured)

**Implementation + measurement (on-device, emulator CPU).** The planned S30 work, after the transit
lever was spiked and dropped earlier in the session ([`session-30-transit-spike`](../../test-results/session-30-transit-spike.md)).
Two prompt-only polish fixes to the S29 appetite×form opener, then the formal appetite×form A/B + the
user-requested continent/stone probe. Plan: [`opener-transit-and-polish`](../../plans/opener-transit-and-polish.md);
handover: [`session-30-opener-polish`](../../handovers/session-30-opener-polish.md); data + readable
openers: [`session-30-opener-polish`](../../test-results/session-30-opener-polish.md),
[`session-30-openers-readable`](../../test-results/session-30-openers-readable.md).

#### What was built (prompt-only, both polish fixes positive-steering — no suppression)

- **Pull-tic show-don't-tell (lever C).** S29's `GUESS_OPENER_STANCE` over-narrated Pip's own motive
  (*"the whole day was about…"*, *"the pull was always toward…"*, *"that's what I chased."*). Added a
  show-don't-tell line that keeps the lead-with-the-bit stance but forbids **naming** the thesis —
  *"Let the pull show in what you did and lingered over — never name it."* Applies to both A/B arms.
- **REVERSE_CHRONO recap-tail (lever B).** The S29 tidy killed the double-start but not the redundant
  *"I started the day by…"* recap paragraph. Added an explicit stop-on-the-first-thing + no-closing-
  recap clause to `OPENER_FORM_SHAPES["REVERSE_CHRONO"]`.
- **Probe anchors.** Added **New Orleans** + **Sydney** to `MultiCountryAnchors.corpus` (continent
  spread: Asia/Europe/Africa/S.America/N.America/Oceania, Lyon = European stone control). Dropped in
  plainly — no curation ([[feedback-dont-curate-anchors]], surfaced this session: I over-engineered
  the additions with district resolve-checks; the user corrected it — add lots of places, let Pip
  write whatever's there, reject only if there's genuinely nothing to do).
- **Harness ③ button** — the appetite×form arm over the 6 non-UK anchors, `jittersPerAnchor=5`.
- 188 unit tests green (added: pull-tic suppression assertion + REVERSE recap-forbid assertion).

#### Process note — the stale-build trap

First "did 2 and 3" pull produced files **without the polish** (pull-tic still present, no
international anchors): `assembleDebug` had built the APK but it was never **installed**. Inspecting
the pulled JSON for the polish markers (the stance system instruction, the REVERSE user message)
caught it before reading the wrong data. Fix = `installDebug`; re-ran. **Lesson:** verify the polish
landed *in the data* (a grep for the new prompt line) before analysing — a green build ≠ an installed
build.

#### Polish — the gating deliverable (verified by inspection, #23, not an overlap delta)

- **Pull-tic — gone (13/32 → 0/32 of openers), and not relocated.** The model now **leads with the
  concrete bit** instead of naming the thesis (the stance's intent realised): Forager → *"piles of
  dried herbs that smelled sharp and earthy… smoked fish on a bed of ice"*; Time-digger → *"ran my
  fingers over the bindings of some old manuscripts, the ink faded to a sepia tone"*.
- **REVERSE_CHRONO recap-tail — fixed.** The cells now **end on the first thing** rather than tacking
  on a redundant recap (Snowdonia: *"The day started at Caernarfon. I remember the cold stone…"*); no
  double-start, length back in band (median 334→324 w).
- **Appetite character intact** — each appetite still re-frames the place sharply. The polish removed
  over-narration without denting the S29 load-bearing win.

#### The continent/stone probe — a sharp two-part answer (both probe runs reproduce, #23)

**Q1 — place is a strong variety lever (confirmed).** Six unmistakably distinct non-UK places, each
foregrounding its own material, named landmarks giving real guessability, **0 errors** — and **New
Orleans + Sydney resolved with no curation**, exactly as the "just add places" call predicted. Very
different menus → very different days, independent of appetite/form.

**Q2 — the UK-stone hypothesis splits into two reflexes with opposite verdicts.** Decomposing the
broad "stone" pool (which also catches legit stone buildings + `grey`/`damp`) into *material*, *mood*,
*gesture* (UK ② n=32 vs INTL ③ n=30):

| reflex | UK ② | INTL ③ | verdict |
|---|---|---|---|
| stone-as-cold-*material* | 21% | 10% | **UK-grounded** (~halves) |
| grey/damp/mist *mood* | 68% | 26–37% | **UK-grounded** (drops ~⅔) |
| texture-*under-my-body* gesture | 50% | 33–37% | **model-deep** (persists, re-skinned) |

- **Material + mood = UK-grounded** → the "stone under my hand" / grey-damp pool was **grounded true
  detail, repeated** (a variety problem, **not confabulation**), and **place dissolves it for free**
  (off UK the model reaches for wood/leather/brick/eucalyptus). Vindicates the S29 logged-not-fought
  call and [[feedback-dont-curate-anchors]]: variety comes from breadth of place, not suppression.
- **Gesture = model-deep** → the *"[texture] [material] under my [body-part]"* template survives even
  where the material changed (Kyoto: *"the wood of the Kiyomizu-dera steps was hot under my worn
  shoes"*). The S28 tour-log sensory reflex ([[project-forms-packaging-not-mode]]) at the gesture
  level — a **breakpoint-map data point**, the clearest target if the parked **Lever 2 (tune Pip)**
  is ever reopened (prompt-steering + place can't fully dissolve it).

#### Housekeeping

- **`tools/pull-results.sh`** — pulling batch JSONs off the device now **moves** them (pull + delete
  from device) so the device dir stops accruing tech debt; `--purge` deletes without pulling. Device
  cleared this session (was carrying ~30 stale batches). `docs/test-results/` is gitignored, so the
  raw data + readable dumps stay local; the committed record is this entry + the dev-log index.

#### Verdict

Polish done (pull-tic + recap-tail gone, appetite intact); the probe converted the UK-stone question
into a clean split — place is a strong variety lever, the reflex is half UK-grounded (place fixes it)
and half model-deep (a Lever-2 / bigger-base candidate). Lever 2 stays parked: the want + interiority
work prompt-only on E2B. See [[feedback-dont-curate-anchors]], [[project-forms-packaging-not-mode]],
[[project-transit-confabulates-e2b]], [[feedback-ai-driven-choices]], #12, #23.
