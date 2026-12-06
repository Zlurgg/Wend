# Closing a session — how CLAUDE.md is kept small

**Read this at session close. It is deliberately NOT auto-loaded** (S106): every instruction in it
fires once per session, at the end, and carrying it in every context window is exactly the cost the
budget rule below exists to stop.

---

## The checklist is the `/close-session` skill

**[`.claude/skills/close-session/SKILL.md`](../../.claude/skills/close-session/SKILL.md)** holds the three
things, the swap and where a new rule's derivation goes. This file keeps the conventions and the budget.

---

## The `@`-import convention (context diet, S51)

CLAUDE.md keeps dead history as **plain paths** (read on demand) and the **current arc's** docs as
**`@`-imports** (auto-loaded). When an arc closes, **un-`@`** its docs and **`@`** the next arc's.

- **S82** extended it to prose: a session's narrative moves to its session file once its arc closes.
- **S95**: a plan doc's own summary is not repeated in CLAUDE.md — the index says what a doc is *for*
  and whether it is live, not what it contains.
- **S99**: `@`-imports count against the budget. They were 48 KB — more than the file auditing itself
  — because nothing had ever counted them. **A budget audited on one file is not a budget.**
- **S103** changed *which* doc gets the slot: the **session's kickoff**, not the arc's plan. The cost
  is a new obligation — an `@`-loaded kickoff must be swapped at **every** session close, and a stale
  one is worse than a plain path because it reads as current.
- **S106**: the kickoff is auto-loaded, so **CLAUDE.md's brief must not restate it.** Two auto-loaded
  files saying the same thing is the duplication test below, failed.

---

## The budget

**Everything auto-loaded counts: CLAUDE.md + `@`-imports + `MEMORY.md`.** **S120 re-set the target and
moved WHERE it applies** (reason below):

| | target | why |
|---|---|---|
| **CLAUDE.md + the `@`-import** | **≈ 40 KB** | the half I control; this is where regrowth happens |
| `MEMORY.md` | **watched, not capped** | one line per thing the USER told me — cutting it to hit a byte count means forgetting an instruction |

*(S120: 34.7 + 4.3 = **39.0 KB** controlled, `MEMORY.md` 6.9 KB across 48 entries, **45.9 KB total**.)*

| session | before → after | how |
|---|---|---|
| S99 | 108 → 60 KB | 48 KB of it was two `@`-imports nobody had counted |
| S103 | 70 → 56 KB | ladder plan pruned then un-`@`-ed for the kickoff; rule derivations moved to `lessons.md` |
| S104–S106 | 56 → 69 KB | four sessions of additions, no decision |
| S106 close | **69.9 → 42.2 KB** | **unloaded categories** rather than pruning prose: this file (5.1 KB), [`plans/README.md`](../plans/README.md) (3.0 KB), the plans lookup table, the close machinery — and **83 standing rules compressed from a 242-byte mean to one line each**, their derivations already in `lessons.md`. CLAUDE.md 48.2 → 27.5, the kickoff 14.3 → 7.7. **Nothing was dropped; 71 of 72 triggers verified present across the loaded-plus-linked set.** |
| S134 | **45.1 → 27.7 KB** | the bench stopped (S130), so **96 tuning-only rules** plus persona discipline, prompt patterns and the S78 road moved verbatim to [`tuning-rules.md`](tuning-rules.md); partition script-verified (every rule in exactly one file). 63 closed `session-*` plans archived to `plans/archive/`. |

### Why the target moved, and why it moved to a different DENOMINATOR (S120)

**40 KB total was set at S106 with 83 standing rules and a smaller `MEMORY.md`. There are now 144
rules**, each one line with a session citation, and they are an **accumulator by design** — this file
says so.

**The sharper fix is the denominator, not the number.** `MEMORY.md` is 48 entries of things the *user*
said, and it grows precisely when the project is going well. Capping a total that includes it creates
pressure to forget an instruction in order to hit a byte target — **the budget would be trading away
the most expensive thing in the file to buy back the cheapest.** So the cap now applies to the half
that regrows on its own, and `MEMORY.md` is watched instead. S120 ran the full compression
pass and got 49.6 → 45.5 KB by merging genuine duplicates (the placebo rule was in the file **twice**,
in two sections), deleting a closed step from a list of open work, unloading the parked list to
[`carried.md`](carried.md), and moving 11 model-fact rules to the verdict. **All 30 removed triggers
were verified present elsewhere before the cut; none was dropped.**

**What was NOT done, and why: further compression of the rules.** At a 116 B mean the trailing clause
is the evidence that makes a trigger *recognisable*. S106 reached 80 B by moving **derivations** out;
these already have theirs in [`lessons.md`](lessons.md). Cutting to 80 now would strip the half that
makes a rule fire, which buys bytes and loses the point.

**So the real test stands and the byte count is the proxy** — *is any section a copy?* After S120's
pass, none is. Re-open the number when that stops being true, not when the file grows.

### Arm-scoped loading (user, S120)

**A narrator is a ROUTE — Apple, Bonsai, Android on-device — and only the route in use should be
loaded.** Arm-specific findings go to that route's own doc and never into CLAUDE.md; the routes table
in CLAUDE.md says which doc is which.

**Measured before adopting, and the measurement is the surprise: 137 of 144 rules are
arm-INDEPENDENT.** The standing rules are *methodology*, not model knowledge — they fire whichever
narrator is behind the seam. So this policy buys almost nothing today, because the arm-specific
material had already been unloaded. **Its job is to stop it coming back**, which is the failure mode
that produced every previous regrowth.

**Editing it down does not hold — removing a duplicate or unloading a category does.** S95 pruned
53 → 40, S97 was 47, S98 finished at 50. Every time, the regrowth came from a section that was a copy
of a file that already existed. So the close-of-session test is not the byte count, it is: **is any
section a copy?**

### The four shapes, and they are the whole taxonomy

| shape | the move |
|---|---|
| a section that **duplicates a file that exists** — earlier arcs, the brief's findings, a second "Settled" list | delete it, point at the file |
| a **closed** item in a list of open work | delete it; the record is the session file |
| **two entries stating one thing** — rule pairs, a *Tonal note* already inside *Persona discipline* | merge |
| **detail only needed on demand** — a rule's derivation, a tool's caveats, a done phase, a close checklist | split trigger from evidence: [`lessons.md`](lessons.md), [`tools.md`](tools.md), this file, a plain path |

*(The log of which section was which lives in the session files, not here — a growing table of past
prunes becomes the thing it warns about. It reached thirteen rows at S103 before this line was
written.)*

### Also check for contradictions across sections

They are the other regrowth tell. S95 found *"split the FROZEN band"* owed in one paragraph and
superseded in another; S99 found the prompt patterns still saying *generate twice, score, pick better*
and the LLM section still documenting LiteRT-LM, deleted from the build 18 sessions earlier.

### The rules are an ACCUMULATOR, and the trigger/evidence split is what makes that survivable

S103's audit matters more than the cut did: asked to archive "closed-surface" rules, it found that
category nearly empty — earlier prunes had already moved the opener, the continent rung and the E2B
era — so **archiving by surface would have unloaded live lessons.** Every trigger was checked to
survive in one file or the other before the cut was committed.

**S106's version of the same discipline:** the rules were compressed to one line each rather than
archived, because the *trigger* is what must stay loaded and the *derivation* already had a home. 83
rules at a 242-byte mean became 83 rules at roughly a third of that, and nothing was dropped.
