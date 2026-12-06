---
name: project-directives-do-double-duty
description: "S77 — before subtracting a prompt directive, check what ELSE it was holding up; both opener and verdict broke on a second, unnamed job the removed line was doing."
metadata: 
  node_type: memory
  type: project
  originSessionId: 96fdf10f-3a64-41d0-a18a-2d01e85d85ab
  modified: 2026-08-05T20:33:51.186Z
---

A prompt directive is often load-bearing for something **other than its apparent purpose**. Subtracting it
removes both jobs, and the second failure shows up somewhere you weren't looking. Two independent instances
in S77, on two different surfaces:

- **Opener** — v4's *"one short last line as you head home"* was homogenising the ending (6/10 closed on
  *walked home*) **and** marking the day's story-arc. Dropping it fixed the endings (10/10 distinct,
  grounded) but the opener reverted to a **labelled gazetteer** in present tense. Fix = restore the arc
  without re-scripting the event ("one day going by rather than a list of places" + "the day is done: write
  it in the past").
- **Verdict** — *"warm and a little teasing"* looked like a pure voice directive (and voice is an output,
  never an instruction — [[project-persona-voice-only]]). But it was also supplying the **addressee**.
  Removing it dropped second person 28/30 → 1/30 and Bonsai filled the empty subject slot with *itself*
  ("I'm still warm, but not close enough to feel it"), **inverting the meaning** — it is the guess that is
  far off, not Pip. Fix = restore "you" explicitly, forbid only the nickname.

**Why:** [[feedback-subtract-dont-port-for-new-model]] is right that a scaffold tuned to an old model's
failure can hinder a new one — but subtraction needs the same diagnosis discipline as addition. At 1-bit
especially, an emptied slot doesn't stay empty; the model fills it, often wrongly.

**The generalisation (S77, the opener arc):** the two knobs that get moved together are **SHAPE** and
**REGISTER**. Fixing the opener's shape (list → story) with "one day going by / the day is done, write it
in the past" silently changed its register to impressionistic — and naming came with the register, because
a common noun ("I walked through the park") is idiomatic in that voice while a proper noun is reportorial.
Naming dropped ~15–20pp **uniformly across every cut** (name length, list position, forbidden-token
embedding), which is how you tell a register effect from a selective one: a selective mechanism shows in
one slice. The fix was to hold the shape framing and restore the *register* clause — they were never in
conflict. **Diagnostic rule: a uniform shift across all slices = register; a shift in one slice = a
specific mechanism worth chasing.**

**How to apply:** before cutting a line, ask what it is doing *besides* the thing you object to (structure?
tense? addressee? termination signal?). Cut the objectionable job, re-supply the other one in a form that
doesn't reintroduce the problem. Then read for the failure appearing somewhere new, not just for the one
you were targeting. Corollary from the same session: the reverse also holds — v5 stripped the verdict's
band **gloss** as decoration, and it was the only *data* the surface had, so every band collapsed to "The
guess is far off", including HOT where that is wrong.

## Detail carried in the index (moved here S82)

S77: before subtracting a prompt line, check what ELSE it holds up — v4's "head home" was the ending AND the story-arc; the verdict's "a little teasing" was voice AND the addressee (removing it made Bonsai the subject, inverting who is far off). At 1-bit an emptied slot gets filled, often wrongly; the band gloss looked decorative but was the surface's only data. Generalises to SHAPE vs REGISTER as two knobs — diagnostic: a uniform shift across all slices = register, a shift in one slice = a specific mechanism.
