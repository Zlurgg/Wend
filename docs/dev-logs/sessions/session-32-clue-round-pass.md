### Session 32 — light clue-round pass (then the AFM gate is next)

**Read + one surgical prompt edit; no device run.** S31 closed the E2B *opener* exploration. This
session is the *other half of the product* — the clue rounds (`CLUE_VOICE` + the 6 `ClueLens` + the
viability gate), barely touched since S12–13.2 — touched **lightly**, by design. The governing
instruction (handover) is restraint: the clue prompts carry the small-model scaffolding (lens gate,
multi-candidate, leak suppression) that *sheds* on a bigger model, so heavily tuning E2B clues right
before re-baselining on AFM is polishing what gets replaced. Read first:
[`session-32-clue-pass-and-afm-gate`](../../handovers/session-32-clue-pass-and-afm-gate.md).

#### What I read — and a mid-session correction (user push)

The latest clue data is old-pipeline (S13.2 Probe 6 — Overpass menus, pre-appetite openers); we have
**zero clue output from the current S16/S29 pipeline** (the clue cell takes the opener + reserve menu
as context, and both changed completely since S13.2). My first read was a **failure-mode scan** (spot
confabulation / place-naming), and I reported "the lenses are mostly working" — the user rightly
pushed: *that isn't a "is this a good clue?" read.* So I re-read all ~40 viable cells with the explicit
guesser question — **would a guesser get closer to the place from this?** ([[feedback-judge-content-not-shape]];
the real arbiter is the guesser-eval, which is explicit-only [[feedback-guesser-eval-explicit]] and was
not run.)

#### The good-clue read (the actual sanity check)

Roughly **~15 of ~38 cells are genuinely good clues, ~17 generic-could-be-anywhere, ~6 bad**
(confab / misleading / empty) — a soberer picture than "mostly working." Per-lens:

| lens | verdict |
|---|---|
| **WALKER** | **Strongest** — names real routes/features that point at the place (*"red double-decker bus on Oxford Street"*, *"narrow bridge over water"*, *"to Dung Gate"*). |
| **ARCHITECT** | **Strong when the material is region-specific** (*"weathered Istrian stone, muted ochre"*; *"rough-hewn limestone, pale warm beige"*); WEAK when generic (*"steeply pitched slate roof, dark brickwork"* = anywhere in N. Europe). |
| **FORAGER** | **Strong when the dish is distinctive** (*sarde in saor*, *qahwa*); **actively BAD otherwise** — *"Pad Thai"* in London misleads, *"dark chocolate"* locates nothing. (Reinforces the "who brought it" cut.) |
| **LINGUIST** | **Weak in practice** — Latin-script places (London/Venice) tell nothing; non-Latin *often fails to write the characters* (*"curved marks… faded white"* for Mt Fuji — the 5h recovery doesn't reliably hold). |
| **WATCHER** | **Mostly WEAK** — a recurring *"man in a dark coat reading a folded paper"* reflex = generic European; clothing only occasionally distinctive (*thobe*). |
| **SOUND** | **Weakest** — *"rhythmic clatter"*, *"distant clang"*, *"bell ringing"*: generic, rarely locates. |

**The clue load is carried by WALKER / ARCHITECT / FORAGER; LINGUIST / SOUND / WATCHER are weak more
often than not**, and the grey/damp/stone mood filler dilutes everything (S30: model-deep). These weak
lenses are **new AFM-comparison vectors** — the same shape as the opener floor findings: does a bigger
model with deeper knowledge make SOUND/WATCHER locate, and reliably write non-Latin script for LINGUIST?

#### The one clear, prompt-fixable defect — Forager's "who brought it"

The Forager prompt asked the model to describe, among other things, *"who brought it"*. **5/7 Forager
cells confabulated a server identity to answer it** — *"A person named Mr. Henderson brought it to
me"*, *"brought by a server named Chloe"*, *"A waitress brought it to me"*, *"a man with a dark shirt
brought it"*. A server's identity is **invented** (no server is in the menu) and has **zero guess
value** (it doesn't locate a place). Textbook constrained-RAG #2 / the S31 stay-with-what's-actually-
there lesson, transferred to clues: *don't ask for what isn't in the material — it just invites
confabulation.*

**Fix:** dropped *"who brought it"*; re-pointed the third descriptor slot at the **clue-bearing
aspect** — *"how it was made or what was in it"* — the property that made the *sarde in saor* line the
strongest Forager clue in the batch. Condition-shaped (#16), not an example list of dishes. Added a
regression-guard test (`who brought it` absent; preparation/ingredients present). 197 tests green.

#### What I deliberately left (restraint + measure-first)

- **Venue / landmark names in clues are mostly legit clue material**, not the opener's *wrong-place*
  bleed — naming *Osteria Ae Spezie* / *Dung Gate* / *The Kings Arms* is the clue, per
  [[feedback-answer-leak-definition]]. A blanket "don't name landmarks" directive would strip the
  named features that *are* the clues. The London memorials (*RAF Memorial*, *memorial to Alan
  Brooke*) *might* be parametric confabulations (the same bleed phenomenon), but I can't verify menu
  vs invention from old-pipeline data, and `CLUE_VOICE` already forbids inventing places → committing
  a stronger directive blind violates #23. Left.
- **The grey/damp/stone mood reflex** shows in clues too — S30 confirmed it model-deep, not
  prompt-fixable. Left (an AFM-comparison vector, like the opener gesture tic).
- **WATCHER's invented person** is fine — its *clothing* (thobe, fedora) is the clue, unlike Forager's
  noise-valued server identity. The distinction is the whole point: cut the bringer, keep the person.

#### Verdict + what's next

Light pass done: one validated opener→clue transfer (drop the confabulation-inviting "who brought
it"), one regression test, everything else left for AFM. **The clue prompts are now as tuned as is
worth doing on E2B.** Next is the pivot gate — the one-hour manual AFM probe (paste our menu + writer
prompt, read one opener) against the two S31 floor vectors (does AFM stop bleeding on thin places +
vary the sensory register?), watching the #21 inversion (it may write beautifully *and* leak
place-names harder). See [`session-32-clue-pass-and-afm-gate`](../../handovers/session-32-clue-pass-and-afm-gate.md).
See [[feedback-answer-leak-definition]], [[feedback-ai-driven-choices]],
[[feedback-judge-content-not-shape]], #2, #16, #23.
