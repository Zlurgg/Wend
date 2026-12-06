# Plan — Pip's appetite-personas × forms: the "how it writes" lever

> **Designed S28-close (2026-06-26), for a fresh implementation session.** S28 fixed *what* the
> opener is built from (the menu); reading 64 openers showed the *how* is the next wall — the
> rotation **forms vary packaging, not mode** (a tour log, not an adventure), and **Pip lacks
> character**: no interiority, no stakes, all even-toned observation ([[project-forms-packaging-not-mode]]).
> This plan changes **how Pip writes**, via two orthogonal hidden rotation axes:
> **appetite-persona × form.** It is prompt-first (Lever 1), and deliberately authors its gold
> examples so they double as the training corpus if we escalate to tuning Pip (Lever 2).

## The core idea (settled in the design discussion)

Two orthogonal rotation axes drive the opener:

- **Form (HOW it's told):** chrono / notebook / snapshots / journey / one-big-thing — the *structure*.
- **Appetite-persona (WHAT Pip's into + wants today):** the lens + the want — the *stance*.

`appetite × form` = **n×m** daily variations, where the **appetite axis is the strong multiplier**
(it changes *what gets selected and foregrounded* — content variety, the thing the overlap metric
sees and the thing that was missing) and **form is secondary texture** (packaging on top). This is a
true expansion of the space, not a bigger veneer (S28's 1×n forms only re-packaged).

### The appetite is the engine for *what Pip does*, not just how it reads (S30 framing)

The Wikivoyage menu (See/Do/Buy/Eat/Drink) is a **tourist's consumption checklist** — venues to
visit. It is *narrower than "what Pip can do"*: it has no listing for talking to a fisherman, finding
a small object, wandering with no destination, getting caught in the rain, handling something old, or
just *being* in a square. That gap is exactly why S28 read the openers as a **"tour log, not an
adventure"** — fed only a venue checklist, Pip can only tour venues. **The appetite is the mechanism
that adds the non-menu dimension of *doing*:** Talker → overheard talk, Magpie → small finds, Rambler
→ the journey, Forager → taste-and-handle, Time-digger → date-the-age — *none of which are listings*.
So the division of labour is clean: **the menu says *where* Pip is (constrained RAG, keeps it real);
the appetite says *what Pip does there* beyond touristing.**

**Consequence — "more things Pip can do" = extend the CREW, not the menu taxonomy.** Those extra
doings aren't fetchable (no guidebook lists "have a conversation"), and S30 proved that pushing the
model to do something *not in the menu* confabulates (the transit lever invented a "bus, the number
13" — [[project-transit-confabulates-e2b]]). So the appetite is **the only safe lever for breadth of
activity**, because it's a lens on the *real* material, not invented incident. This reframes the crew
from "5 fixed wants" into **the engine for Pip's range of doing** — and motivates growing it
(roster below), each new appetite passing the one discipline (#12/#4): it must force a **non-default
action** orthogonal to the model's observe-and-describe default (S29: Watcher *failed* — watching IS
the default; Talker *bit* — getting-into-talk is an action). A grounded-on-real-material doing, never
a demanded invention.

## Why this escapes the Session 2/4 persona-collapse trap

The original 4 personas collapsed to one voice because (Session 2) a shared tonal background was a
gravity well and (Session 4) **persona-as-*voice* is flaky at small scale**. The escape is a single
discipline, validated by Probe 3 → Probe 5:

> **A persona is defined by *appetite / attention-domain / want* — never by tone.** Persona-as-*want*
> bites (clue-level Walker hit 8/8); persona-as-*voice* collapses. The distinct voice the user reads
> is an **OUTPUT** of (what Pip foregrounds × how it's structured), **never an instruction.** The
> moment "voice" becomes a prompt directive instead of a consequence, it collapses.

This is the **existing dual-role persona mechanism lifted one level up.** The investigation already
runs personas as **hidden attention-domains at the *clue* level** (user never sees a persona name).
This plan lifts that exact hidden mechanism **up to the opener**, still hidden. (This revises the
documented "opener = unified single Pip, no persona rotation" rule — see *Doc updates* below; that
rule existed because Probe 3 found opener-level persona collapse, and the appetite-not-voice reframe
is precisely what unlocks it.)

## Locked design decisions (do not relitigate)

1. **User-facing: one mini-me on adventures.** The conceit is intact — Pip is *your* mini-me. The
   "crew" is an internal authoring/scaffolding device; **users never see persona names** (same as
   the clue-level personas today).
2. **Persona = appetite/want, not tone.** Voice is the output. No tone instructions.
3. **No shared tonal background** (Session 2). Each crew member stands alone with its own appetite.
4. **Appetite is the menu-independent variety + interiority engine.** It degrades gracefully for
   thin places: even when there are only 4 things and the picks can't vary, the *foregrounding*
   still varies by appetite (hungry-Pip lingers at the café; watcher-Pip on the people in the Tate).
5. **E2B confabulates when pushed past the material** (S28's inland-tide hallucination). Character
   comes from *reaction to the real material*, **never invented incident/stakes.** Foreground the
   real; don't fabricate drama.
6. **One model, prompt-first.** Lever 1 (writer-stance prompt) before any training. The openers it
   authors are the gold corpus for Lever 2 (tune Pip) iff the *want/interiority* layer plateaus.

## The crew roster (starter set — refine in-session)

Each is an attention-domain + want, standalone, vivid enough to author a concrete prompt from. (The
first three reuse the validated clue-level domains Watcher/Forager/Walker.)

| Pip's mood today | hungry for… | foregrounds |
|---|---|---|
| **The Forager** | tastes, markets, what's made here | food, craft, what gets bought/eaten |
| **The Watcher** | people | who's around, overheard, carried, worn |
| **The Rambler** | movement, getting *there* | the journey, distance, the way between |
| **The Magpie** | objects, oddments | things picked up, textures, small finds |
| **The Time-digger** | the old layers | ruins, what happened here, age |
| **The Drifter** | nothing in particular | whim, mood, aimless wander (low-agenda) |

Open: final count, whether Magpie/Drifter earn their place vs. overlap with the others, and whether
a light **mood** modifier (energetic / weary / wistful) rides on top of appetite or is folded in.

**Growing the crew (the breadth-of-activity lever, S30).** Since the appetite *is* the engine for
what Pip does beyond visiting venues, more modes-of-doing = more candidate appetites — e.g. a
**Maker** (tries a craft / how something's made), a **Tracker** (follows water / wildlife / a smell /
a sound through the place), a **Loafer** (rests, lingers, does nothing much). Each must pass the
orthogonality test (forces a non-default action) — and the *low-agenda* ones (Drifter, Loafer) are
the **riskiest**: a want with no action collapses straight back to the tour-log default this work
fights, and thins the clue set most. So add deliberately, measure each, and don't reach for "no
agenda" first. (S29 deferred Drifter + the mood modifier for exactly this reason.)

## Build sequence (Lever 1: prompt-first)

1. **Author the crew prompts** — one vivid appetite-stance block per persona (attention-domain +
   want), standalone, no shared warmth, no tone words. Define them as little characters *for us*;
   emit no persona name into the output.
2. **Writer-stance rewrite of `GUESS_OPENER`** — from the tour-guide instruction ("write about your
   day, going through these places") to **Pip-with-a-stance**: Pip *wants* something today, *reacts*,
   *leads with the bit worth telling*. Inject the rotating appetite. Suppress the passive-observer
   default (looked-at/watched/stood-near) and the **inland-tide closing reflex** (#10 direct
   suppression).
3. **Decide appetite's reach** — bias the **planner's picks** (rich places: forager picks the market,
   time-digger the ruin) **and** the **writer's foregrounding** (thin places: same picks, different
   emphasis). Both; picks where the menu allows, foregrounding always.
4. **Wire `appetite × form` rotation** into `TwoStageOpenerRunner` as two cycled axes (extend the
   existing `openerForms` rotation with a parallel `appetites` axis).
5. **On-device A/B** — baseline (S28 menu, fixed writer) vs appetite×form, 8 UK anchors × repeats,
   emulator, user drives. Keep the readable opener dump (the human read is load-bearing — the metric
   can't see character).
6. **Capture the gold openers** — the best cells authored here ARE the Lever-2 training corpus.

## Arbiter

1. **Human read** ([[feedback-judge-content-not-shape]]) — does Pip read as *having character / a
   want / a reaction*? Do the days feel *distinct* (not the same skeleton)? Is the tour-log voice
   gone? Tide hallucination gone? This is the primary signal — the overlap metric is secondary.
2. **Variety** — per-anchor overlap vs the S28 baseline/form-rot numbers (expect a further drop, led
   by the appetite axis; watch the thin-place floors — St Ives — for foregrounding-variety).
3. **Gated guesser-eval** ([[feedback-guesser-eval-explicit]], explicit-only) — does it still guess?
   Appetite that foregrounds people/food/history could *help* the median guesser, or thin the clue
   set — measure before concluding.

## Lever 2 — tune Pip (only if Lever 1's want/interiority layer plateaus)

The **appetite half will bite** (persona-as-domain is proven). The **want/feel/interiority half** is
the unproven part — it's closer to "voice" and may be where E2B-prompting plateaus (the Session-4
voice-collapse prior). If the human read says the appetite foregrounding works but Pip still reads
flat/even-toned, that collapse *is* the evidence to escalate: **LoRA a Gemma 3 1B/4B on the gold
corpus authored in step 6** (a *voice/stance* LoRA, not the FORM-structure one), using the proven
gate-1/gate-2 toolchain ([[project-pilot-training-toolchain]]). Corpus authoring is the named cost;
the openers from Lever 1 are most of it. This is the deliverable's Path 3 / controllability-pilot
next chapter — publishable either way (can a small model carry a *character*, prompt vs. trained?).

## Doc updates (do as part of this work — "so we don't fight ourselves later")

The new framing **revises a documented principle**; leaving the old text would make a future session
reject this design as rule-breaking. Update:
- **CLAUDE.md "Persona discipline"** — the opener is no longer "unified single Pip; variety from menu
  + sampler, not persona rotation." New: the opener rotates a **hidden crew of appetite-personas
  (attention-domain + want, NOT voice) × forms**; voice is the output; the clue-level hidden-persona
  mechanism is lifted to the opener. Keep the appetite-not-voice rationale (it's *why* it works now).
- **wend-v1.md "Personas — dual role"** + "The mechanic" + Onboarding ("no persona picker" stays
  true — the crew is hidden) — reflect opener-level hidden appetite rotation.
- **Memory [[project-persona-voice-only]]** — update with the appetite-vs-voice nuance + the
  opener-level unlock (persona-as-want bites at the opener; persona-as-voice still collapses).

## Honest risks

- **Want/interiority may need training** (Lever 2) — the unproven half; designed for above.
- **Appetite × form interference** — some combos may fight (Drifter × one-big-thing?); rotation can
  skip bad pairs or the model handles it. Measure.
- **Thin-place foregrounding-variety may be subtle** — appetite changes emphasis on the same 4
  things; the human read decides if it's enough.
- **Appetite could thin the clue set** (a Drifter day names fewer recognisable things) → the
  guesser-eval is the check.

## Carried-forward from S28 (don't re-derive)

- The menu rework is done + validated (overlap 0.269 → 0.161 stacked; junk class gone; length tracks
  material). This plan builds on those menus, unchanged.
- **THROUGH_THREAD drops** (≈ CHRONO) and **REVERSE_CHRONO needs tidying** (double "morning
  started…", length pad) — fold into the form axis here.
- The inland-tide reflex + occasional chain-junk are small parked fixes; the tide reflex is in scope
  for step 2 (suppression).
