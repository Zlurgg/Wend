### Session 29 — Pip's appetite-personas × forms: the opener gets a stance (implemented + measured)

**Implementation + measurement (on-device, emulator CPU).** S28 fixed *what* the opener is built
from (the menu) but its read of 64 openers found the *how* is the next wall — the rotation forms
vary *packaging*, not *mode* (a tour log, not an adventure), and Pip lacks a stance
([[project-forms-packaging-not-mode]]). S29 implements the settled plan
([`pip-personas-and-forms`](../../plans/pip-personas-and-forms.md)): two orthogonal HIDDEN rotation
axes — **appetite-persona × form** — appetite the *strong* content multiplier (what Pip selects +
foregrounds), form secondary packaging. Prompt-first (Lever 1). Data + openers:
[`session-29-appetite-form-ab`](../../test-results/session-29-appetite-form-ab.md),
[`session-29-openers-readable`](../../test-results/session-29-openers-readable.md).

#### What was built

- **`GUESS_OPENER_STANCE`** (new persona) — the Pip-with-a-stance writer: lead with the bit worth
  telling, don't tour the day flatly, active verbs not looked-at/watched/stood-near, suppress the
  inland-tide confabulation (#10). **Kept** every earned piece of `GUESS_OPENER` (really-goes conceit
  + banned list, plain register, purpose-framing, air/atmosphere suppression, end-on-specific). A
  **separate** persona so the BASELINE arm stays *exactly* S28 — the A/B's clean anchor.
- **`Appetite` crew** — each an attention-domain *want* (NOT a tone; voice is the output —
  [[project-persona-voice-only]]), injected into both the **planner** (bias picks where the menu
  allows) and the **writer** (bias foregrounding — the menu-independent variety + interiority engine).
- **Form set** — dropped THROUGH_THREAD (≈CHRONO, S28), tidied REVERSE_CHRONO's double-"morning"
  pad. 5 appetites × 4 forms, coprime → decorrelated pairs.
- **`TwoStageOpenerRunner`** — `openerAppetites` axis parallel to `openerForms`; selects the stance
  system instruction when appetites are active; records `appetite` per cell. Harness ② FORM rotation
  → **② APPETITE × FORM**. 195 tests green; `assembleDebug` clean.

#### The headline finding — persona-as-want bites at the opener, and orthogonality is the discipline

The appetite axis **works as a reader**, not just as a metric: each appetite re-frames the same
place (Forager → food/markets, Talker → overheard talk, Magpie → small finds, Time-digger →
age/layers, Rambler → movement). You can almost guess the appetite from the prose. The plan's core
hypothesis — *the proven clue-level hidden-persona mechanism lifts up to the opener* — is **confirmed**.

But the **sharpest finding came from a failure**: the first crew's **WATCHER ("watch people") FAILED**
— half its openers fell back to the generic stone/ramparts reflex (`watched/looked/stood = 7/7`).
Recut to **TALKER ("get talking to people")** → foregrounds people/overheard talk in 6/7,
stone-reflex 1/7, and produced the most characterful prose in the whole arm ("the way they pronounced
'cod' like it was a secret"; "locals argue over a particularly bad batch of cheese"). **An appetite
bites IFF it forces a NON-DEFAULT ACTION** (forage / talk / handle / date-the-age); an appetite that
is a *way of looking* (watch) overlaps the model's default observe-and-describe mode and dissolves.
This is **principle #12/#4 landing at the opener level** — the opener-level repeat of Probe-3 Walker.
(The clue-level `ClueLens.WATCHER` is untouched: there the user's clue request supplies orthogonality,
a different mechanism.) The user predicted Watcher would be the weak one — for the right reason, but
the collapse was *back into the default observe-mode*, not the feared "always an old woman" (0 hits).

#### Variety — up and reproduced (#23)

Per-anchor opener overlap **baseline ≈0.18 → appetite×form ≈0.13** across **two independent runs**
(0.175→0.132; 0.189→0.129); St Ives collapse case 0.24→0.17. **Caveat:** partly length-confounded —
the appetite arm runs 2–3× longer (158–545 w vs 86–307 w), and longer texts mechanically overlap
less. The **content differentiation in the read is the stronger evidence**.

#### Crew final: Forager / Talker / Rambler / Magpie / Time-digger

Drifter + a mood modifier deferred — a no-agenda want is the most likely to collapse back to the
tour-log default this work fights, and thins the clue set most.

#### Audit — are we suppressing model output? No.

Prompted by the user's anti-hardcoding stance, audited the pipeline: the displayed opener/clue prose
is **raw model output, whitespace-trimmed only**. The `PostProcessor` that once stripped output was
deleted in S13.0 (#22: scorer measures, the prompt enforces) — gone, no trace. Every `.replace()`
touches inputs/parsing (Wikivoyage wikitext → menu lines, OSM name normalisation, planner-pick
matching), never displayed prose. We do only **selection** (`pickBest` returns an *index*; the rest
discarded unedited — generate-twice-pick-better, #3) + **measurement** (scorer/`detectAnchorLeak`
write flags; the one runtime effect is the honest-failure mode — a leaked clue *ends the round and
reveals*, never redacts, S10.5). The only "tell it not to do X" lever is **prompt-side directives**
(banned conceits, air-suppression, the stance's passive/tide lines) — instructions, not code on
output. Per the user's call, **no stone-reflex suppression was added** — logged, not fought.

#### The next wall (seeds the next session) — three reader-level levers, all positive-steering

Reading 64, three fixable problems surfaced (none need the model tuned — the interiority works
prompt-only, so Lever 2 stays parked):

1. **Transit / getting-around (highest-value).** Nearly every opener moves by *"I walked… I moved
   toward… I headed to."* — walking is the universal glue; another mode only ever appears as a
   *destination* (ride the railway), never a *means between stops*. **How you get around is
   locale-distinctive** (punts/funicular/steam railway/ferry/tram) → foregrounding *local methods of
   getting between activities where the place has one* adds variety **and guessability** (it's the
   Walker clue-lens vector in the opener). Strengthen the writer's weak "Pip moves the way the place
   suggests" into a real positive directive, with the #2 caveat (**only where the place has a
   distinctive way — never invent transit**).
2. **Length + REVERSE_CHRONO ramble.** Appetite openers run long (300–445 w); REVERSE_CHRONO pads +
   tacks on a redundant "I started the day by…" final paragraph. Drop-or-fix candidate.
3. **The "the pull was…" meta-thesis tic** (new, stance-introduced) — the model over-narrates its own
   motive ("the whole day was about…", "that's what I chased"). Essayistic; a show-don't-tell nudge.
4. **Place as a lever (user-requested probe).** Drop 2 very different **non-UK** anchors
   (`MultiCountryAnchors.corpus` — Kyoto + Fez, already verified to resolve) into the same A/B. Tests
   (a) whether *place itself* is a variety lever (very different menus → very different days,
   independent of appetite/form) and (b) the **decisive test of the UK-stone hypothesis** — does the
   "stone under my hand" / grey-damp reflex pool persist in Kyoto (wood/paper/tatami) or Fez
   (zellij/cedar/tannery)? **Vanishes → it was grounded-UK detail (variety problem); persists
   regardless → a deeper model reflex** (a breakpoint-map data point). Cheap; reuses the corpus +
   runner.

**Deferred:** the **gold-corpus capture** (Lever-2 training set) until the opener settles
post-transit — freezing it now would capture soon-to-be-superseded openers. The **gated
guesser-eval** ([[feedback-guesser-eval-explicit]], explicit-only) remains the proper arbiter for
whether the appetites help the median guesser (they foreground recognisable signal, but could thin
the clue set — measure before concluding).

#### Verdict

The hypothesis is validated and the crew is shipped. Could be better (transit, length, the tic) —
all prompt-only, all positive-steering. Lever 2 (tune Pip) stays parked: the want + interiority work
on E2B prompt-only. See [[project-persona-voice-only]], [[project-forms-packaging-not-mode]],
[[feedback-ai-driven-choices]], [[feedback-judge-content-not-shape]], #12, #23.
