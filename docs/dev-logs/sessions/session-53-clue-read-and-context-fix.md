## Session 53 (read + context-fix half) — the ungate read, and repairing the context diet

> Continues the bench clue-tuning arc. This half of S53 is mostly **meta**: it read the ungate batch,
> then diagnosed and fixed *why* the recent clue work had felt less fluent — a context-loading
> regression, not a code problem. No committed code beyond docs; the S53 ungate+loosening stays
> uncommitted (reviewed → keep). Handover: [`session-54-clue-arc-remaining`](../../handovers/session-54-clue-arc-remaining.md).

### The presenting problem
Since a "recent commit" the work had been harder to do as fluently as before. Traced to **`d946dbd`
("docs: slim CLAUDE.md + devlog to thin pointers (context diet)", 2026-07-11)** — its first bullet
**stripped `@`-import markers from 44 docs (~222k tokens)**, converting them from auto-loaded to
read-on-demand. The diet was justified (the devlog was hitting the 150k char limit; force-loading 240k
tokens/session is wasteful) but it was **all-or-nothing**: it un-loaded the *active-work* context along
with the dead history. That's the fluency drop.

### The fix — targeted, not a revert
- Re-`@`-imported **only the active arc's** docs (the S52/now-S54 handover + `clue-bench-tuning.md`), and
  wrote a **convention** into CLAUDE.md: `@` the current arc's docs, un-`@` at arc close → exactly one
  arc's working context force-loaded at a time. Keeps the diet without starving live work.

### Did NOT roll back S52/S53 (the user's first instinct, examined and dropped)
The premise "those sessions worked without context and went wrong" **didn't hold**: the S52/S53 sessions
had read the plain-path handover and stayed on-plan (LINGUIST tightens, ARCHITECT ungate, skip-cause
instrumentation — all the handover's remaining items). Rails intact, `PromptsTest` green (79/0). Rolling
back would have re-opened exactly the items already done. **Fix forward, not discard.**

### First-pass read of the ungate batch (`READ-ungate.md`)
Filled candidate verdicts for all 10 cells / 4 lenses vs the material each saw. **The ungate works** (all
ARCHITECT cells fired, zero false-skips — the Amsterdam failure gone). Six findings, prioritized in the
handover. Headline: **ARCHITECT confabulates a famous *unlisted* building 4/10** (steer overpowers
listed-only), a **new building-name-leaks-the-town** rail gap, and **uniform length + one-template-per-lens
monotony**.

### The real gap the read exposed (the productive turn)
The clue arc had loaded the opener's **country-steering** (S46) and its **gesture-armature floor** (S31)
— but NOT the opener's **variety engine** (S28–S49). Confirmed by grep: **zero** references to appetite /
sense-lens / length-tracks-material / packaging-not-mode in any clue-arc doc. So the S53 "loosening" was a
thin re-derivation ("drop the recipe") of a problem the opener arc had already worked thoroughly — and
predictably hit the **structural armature floor** (loosening regressed nothing but didn't break the
skeleton, because the skeleton is E2B-base-deep, same as the opener's S48 finding).

**Wired it in:** added S28/S29/S39/S49 + `pip-personas-and-forms` to the clue plan's Read-first, a new
**"Opener variety toolkit"** section (the two halves: content/register variety IS prompt-achievable vs the
structural armature is an E2B floor), and `@`-imported `pip-personas-and-forms.md` for the arc.

### The length-tracks-material lever (drafted, not yet applied)
The sharp finding: **fixed clue length does double damage** — it's the monotony of finding #6 AND it
**causes** the bare-name confab (a name-only listing padded to 2 sentences forces the model to invent a
second-sentence feature). Applying S28's lever E — *say as much as the listing describes, no more; a bare
name earns one line* — fixes both at once and unifies length with the honest-out. Drafted in the plan with
exact wording, expected read signal, and files to touch. Applying + batching it is the next session's first
lever (#23 measure-first).

### Learnings
- **The context diet's failure mode:** un-loading is invisible until you notice work getting harder. The
  `@`-import-the-active-arc convention makes it self-correcting — the handover moves the markers.
- **A handover as a plain path is not the same as a handover in context.** S52/S53 *could* read theirs;
  they couldn't lean on the opener's variety engine they didn't know to fetch. The gap wasn't wrong code —
  it was a shallower *approach* than the loaded context would have produced.
- **Fixed output length can manufacture confabulation** — a quota the honest-out can't beat. Length-as-
  output-of-material is a de-confab lever, not just a variety one.
