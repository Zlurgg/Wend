# Session 86 — make the prompts work for us

> Written S85-close; ordered ahead of the fetch by the user (*"rails first then the fetch"*). Small
> and focused by explicit request ([[feedback-session-cost-ceiling]]). Evidence:
> [`session-85`](../../dev-logs/sessions/session-85-the-pin-is-not-in-the-menu.md) §6. The fetch it
> unblocks: [`session-87-near-pin-fetch`](session-87-near-pin-fetch.md).

## The policy this serves, in the user's words (S85-close)

> **"I think we need to ensure the prompts are working for us not against. If we risk leaking info
> that's acceptable. We want the user to be able to get the answer — we just don't want to hand it
> to them."**

The sharpest statement of [[feedback-answer-leak-definition]] we have: the line is between the player
**deriving** the answer from a named thing (the game) and the text **handing** it over (writing "I
went to Paris"). Exposure is an accepted cost; mush is not.

## Why the rails go first

**The prompts are on the wrong side of that line on a quarter of the material we feed** — measured,
S85, over 331 listings across 17 anchors:

- **18% of fed descriptions contain a banned town phrase.**
- **10% contain a banned judgement word** (`amazing`, `best`, `lovely`, …).

The same message says *"Stay to what you were given"* and *"Do not invent anything else"*, then bans
the town name and bans judging. For those listings **no option obeys every instruction**: quote it
and break a rule, **paraphrase it and lose the pin**, or drop the stop. Paraphrase is the measured
failure; dropping is a large part of the 19% naming rate.

**Paris/10th is the case in miniature.** Its 8-line menu — the thinnest of the draw — holds two
quotable lines and both are booby-trapped: `…viewing **amazing** sunsets over the canal…` and
`One of the **best** new bakeries in **Paris**.` Both were paraphrased away. "The canal" sent the
casual guesser to **Venice**; the bakery became a lavender croissant. **The leak rail did not delete
those names** — it made the two richest lines unusable *as given*, and paraphrase was the way out.

And this gates the fetch: a pin is only worth fetching if the model is allowed to name it, and a
fetched pin whose description carries the town lands in exactly this trap. Rails are prompt-only —
no new code, no data layer — so they are also the cheaper half.

## The changes, each a single variable — pick ONE per arm

Ordered by how directly each addresses the measured failure.

1. **Permit the name explicitly, keep the town ban.** Make it unambiguous that a listing's *name* is
   always safe to write, and that only Pip **stating** the town is not. The observed failure is the
   model dropping a whole line when it could have taken the name and left the town — which is
   precisely the derive-vs-hand line, expressed as an instruction. **Recommended first arm.**
2. **Drop the judgement ban** (`BonsaiPrompts.kt:48`) and read it
   ([[feedback-prompt-tuning-beat-baseline]]). It exists to stop Pip editorialising; it also
   disqualifies 10% of fed prose. **Check what else it holds up before subtracting**
   ([[project-directives-do-double-duty]]) — the v9 lineage was burned twice by exactly that.
3. **Strip the town name from fed descriptions, never from names** (data-side). Removes the conflict
   at source. S80 measured that name-stripping degrades by centrality and that *town listings
   survive* ([[project-name-stripping-degrades-by-centrality]]), so this is the tier where it is
   safe — but it is still a fabrication risk and must be read as one.
4. **Feed `alt` as sign text and drop the invitation to invent signs.** `Prompts.kt:867` says *"Signs
   here are in X. You may show the real words on signs"* while `BonsaiPrompts.kt` bans invented
   signage and **no sign text is fed at all** — a standing invitation to invent, against an explicit
   rail. We hold the material: `alt` on **26%** of listings, 96 non-Latin. **Gated on the `alt=`
   script gate passing first** (can a 1-bit model render Thai/Cyrillic/Korean faithfully, or does it
   garble it — host-side, no device).

**Not in scope, though they surfaced with these:** *"Open on something other than the place name"* is
ambiguous between the town name and a venue name (read the second way it bans opening on the pin,
where naming is ~2× more likely), and the rails **name what they forbid** — *"You are in France…
Signs here are in French"* in the message that bans both ([[feedback-prompts-instruct-not-explain]]).
Both are real; neither is the measured failure. Queue them behind the four above.

**One correction to the old plan item (a).** The naming instruction is **not weak** — the system
instruction already carries it with force: *"Name the real places below, by their names — that is
enough"* (`BonsaiPrompts.kt:38`). It sits immediately above three `never` rules that contradict it on
a quarter of the data. So the fix is **resolving the competition**, not adding force, which is
cheaper than the plan assumed.

## How it is read

**The baseline already exists** — S84's arm A ran 10 anchors × 3 candidates on this device at these
settings, and its records are local at `docs/test-results/session-84/arm-a-400/`. So this session
runs only the new arm(s), place-matched by replay against the same captured anchors. **Pull
`ab-anchors.json` first.**

- **Score per-anchor, never as a batch mean.** The error bar that survives pairing is **±2–3 at
  n=30**; the between-draw floor (±7/30) does not apply to a paired replay and must not be borrowed.
- **The axis is naming, not defect counts.** Baseline: fed items are named **19%** overall, 23.4%
  when they carry a Wikidata id, and the model writes the full proper name 83% of the time when it
  names anything. A rail change that works shows up as items named, and as *which* items.
- **Then the human read as a player** ([[feedback-good-clue-not-no-defects]]) — did the booby-trapped
  lines get used, or paraphrased again? Paris/10th is the pointed case and it is in the captured set.
- **Casual-tier guesser only on anchors that changed**, and **explicit-request only** — ask before
  running ([[feedback-guesser-eval-explicit]]).

**Watch for the thing subtraction usually costs.** Dropping the judgement ban may bring back
editorialising in Pip's voice; permitting names may raise recitation. Both are readable on the
existing counters, so neither needs a new instrument.
