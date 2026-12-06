# Session 83 — the read (app vs the host-side v9 baseline)

> Written S81-close as S82; **pushed back twice** — first by the clue design, then by the port audit
> ([`session-84`](session-84-clue-design.md)). Nothing about the content changed — the read does not
> depend on the clue work, and the clue work does not depend on the read.
>
> This is the comparison the conversion existed to make honest: S81 finished Phases 1–2 of
> [`test-2-ladder-build`](../test-2-ladder-build.md), so **for the first time the app feeds what the host
> harness fed**. Until now an app-vs-host difference could always be blamed on the message shape. It
> can't be any more.
> Outcome of the conversion: [`session-81`](../../dev-logs/sessions/session-81-pipeline-conversion.md).

## What this session is

**A measurement session.** Read first, then decide what (if anything) to tune — the same order S81
followed for the same reason. The failure mode to avoid is the one S77 documented: iterating a
scaffold against whatever is in front of you, discovering a "collapse", and finding out later it was
the anchor draw ([[feedback-fresh-anchors-each-pass]]).

**It is NOT the rail audit** (its own session, later — user, S81 close). That audit needs this
session's baseline to argue against: you cannot say a rail has stopped earning its keep without a
current picture of what the pipeline produces without touching it.

## The instrument

`captureAnchors(n)` → `ab-anchors.json` → `replayCapturedBatch()`, both on `WendActivity`'s dev
dialog (built S66). Capture **once**, replay **per arm**, so every arm sees the same places — that is
what makes an A/B single-variable rather than a re-draw.

Two things S81 changed that this depends on:
- The recorder's `OpenerCell.menu` / `pickedItems` are **typed `Listing`s**, so a pulled record carries
  the address / coordinates / hours the model was holding when it wrote. An invented address becomes
  *checkable against the real one* rather than merely noticeable.
- The pick key `(clean, ends_clean, named, -words)` is logged per attempt, so the read can separate
  "the model wrote badly" from "the picker chose badly" — which the old tier scheme could not.

**Draw FRESH anchors.** Not S80's ten, not Awashima. The drawn-never-picked rule stands.

## Measurement 1 — the baseline read (the point of the session)

Replay the captured set, and read the openers **as a human, comparatively**, against the host-side v9
output from S77 ([[feedback-good-clue-not-no-defects]] — absence of defects is not value; sameness only
shows up side by side).

The question is narrow and worth keeping narrow: **does the app now produce what the harness produced?**
If it does, the scaffold work of S76–S79 transfers to the product and tuning can resume on the app. If
it doesn't, the remaining gap is a *new* finding, because the message shape is no longer a candidate
explanation.

Axes to score, all of which the log now gives for free: `clean`, `ends_clean`, `next_day`, `named/total`,
`words`. Plus the qualitative read, which is the actual deliverable.

**Hold the noise floor in mind before concluding anything about naming:** the same v9 scaffold scored
73% / 78% / 58% across three draws — **~20pp from the draw alone** — while v4 vs v9 differed by 0–3pp.
At n=10, a naming difference under ~20pp is nothing. Do not tune on naming.

## Measurement 2 — prompt size (cheap, and now a latency lever)

**The observation to confirm or kill:** Awashima came in at **793 prompt tokens feeding 12 stops**,
against S80 Madrid's **894 feeding 4**. That *suggests* deleting Get-around and climate more than paid
for the full menu. It is two different places with different-length descriptions, so it is currently
worth nothing as a claim.

Measure it properly over the captured set: mean prompt tokens, and the spread. It matters because
**prefill is 63–71% of wall clock on the CPU tier** (~10 tok/s, the Q1_0 general-kernel signature), so
prompt size is a latency lever it never was on E2B — and it bites hardest exactly where the device is
weakest.

If the mean is comfortably under the old shape's, that is a real S81 dividend and should be recorded
as one. If it isn't, the full menu is costing wall clock on CPU and `MAX_DESC_CHARS` / the menu
ceiling become candidate levers — for the *audit* session, not this one.

## Measurement 3 — are the typed fields worth feeding? (the one A/B)

S81 parsed, carried, recorded and tested the typed fields, and **deliberately did not feed them**. The
menu still renders `name — description`, the shape v9 was tuned against. Feeding more is a content
change and wants a measurement rather than a guess — "rich" means STRUCTURE, not VOLUME, and every
time 1-bit got more *prose* it got worse while every time it got more *typed fact* it got better.

**Single variable, same captured anchors, best-of-2 as the app now runs:**
- **Arm A** — today's line: `name — description`.
- **Arm B** — the line plus the typed fields the listing actually has, rendered as discrete facts
  rather than folded into prose (address / hours are the two with real coverage: 78% and 41%).

**The failure this attacks is measured, not hypothetical:** S77's residuals were *invented signage and
invented addresses* — the model fabricating exactly the material we hold and discard. So the primary
axis is **fabrication**, not naming: does a fed real address displace an invented one, or does it get
recited (the failure mode the fat weather block had, and the reason the lean block exists)?

Score: ungrounded propers and ungrounded numbers (S79's counters), plus recitation — a fed address
appearing verbatim as a string rather than as something Pip walked past.

**Decide deliberately, and be willing to reject.** Recitation would be a real cost, and the S77 lesson
is that precise figures are the vivid detail 1-bit latches onto. If it's a wash, the standing tiebreak
applies: prefer the arm where the model does the work — but a wash that *raises* prefill is not a wash,
because of Measurement 2.

**Do not fold `alt=` (native script) into this arm.** It is a second variable, and it has its own
unmeasured gate: whether Bonsai renders Thai / Cyrillic / Korean faithfully at 1-bit or garbles it.
That is a separate, cheap check and it can ride along as its own read — just not mixed into the same
comparison.

## What to read qualitatively (carried watch-list)

Each is 1/10-ish so far; the rule is to check how often something actually occurs on unseen data before
building a fix for it.

- **Invented dialogue** — S80's Madrid opener had "a woman… said". v9's SYSTEM forbids invented signs
  and notices but says nothing about invented *speech*. **Re-read it on the converted message first**:
  it may have been a symptom of junk-fed descriptions (that same menu fed box-office admin and
  cross-references) rather than a scaffold gap.
- **Invented signage despite an explicit rail** — likely the 1-bit floor, but confirm on this shape.
- **The Las Palmas break** — present tense *and* second person against an explicit "write it in the past".
- **Temperature recitation** — the one number left in the feed. The lean block was built for this; check it held.
- **Detail-stapling from list adjacency** — S77's Bangkok weld (three listings fused into one object).
  The full menu feeds *more* adjacent listings, so this is the one carried failure the S81 change could
  plausibly make **worse**. Worth looking for specifically.

## Out of scope, by decision

- **The rail audit** — its own session, later (user), after the clue design. Candidates when it comes: `ITINERARY_ATTEMPTS`
  best-of-N and the picker, `EAT_DRINK_CAP`, the prompt rails v9 inherited from v4. **The leak rail is
  not a candidate** — it is the game's invariant, not a model crutch. And **two S81 items already
  subtract a rail incidentally** (`ITINERARY_STOP_CAP`, `ATTEMPTS` 3→2) — don't count them twice.
- **The real-hardware GPU check** — still owed. The emulator is CPU-only, so `narrator ready on
  GPU/OpenCL Adreno …` is unconfirmed for *this* build (S74 measured the tier, in a separate process,
  before Bonsai moved into the main one). It is ten minutes with a device attached and it does not
  gate this session's reads, all of which are content.
- **Phase 3, the ladder** — after the audit. That is where clues return and `CLUES_AVAILABLE` flips
  back on.

## Runnable when

A written read over a fresh captured set: the app-vs-host verdict, the prompt-size number, the
typed-field A/B result with its decision, and the watch-list re-checked — each with its n, and each
separated into *measured* versus *inferred*.
