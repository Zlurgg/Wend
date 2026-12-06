### Session 31 — opener refinement: prompt-fixable vs E2B-floor (the last E2B squeeze)

**Implementation + measurement (on-device, emulator CPU).** The last E2B opener work before the
iOS/AFM pivot. Reading the S30 openers in bulk surfaced three residual issues; the session's job was
**classification, not polish** — for each, prompt-fixable (→ on-device win) or E2B model-floor (→
breakpoint-map evidence + the vector to measure AFM against). Three prompt-only edits, the two-arm
run (② APPETITE × FORM, 8 UK × 4; ③ PROBE, 6 non-UK × 5), 0 errors / 62 openers. Plan/handover:
[`session-31-opener-refinement`](../../handovers/session-31-opener-refinement.md); data + readable
openers: [`session-31-opener-refinement`](../../test-results/session-31-opener-refinement.md).

#### The three issues, classified

- **(1) wrong-place landmark bleed — PARTIAL prompt-fix; residual is a model knowledge-density
  floor.** A positive stay-on-the-picks directive (condition-shaped #16, same family as the
  inland-tide suppression) cut the bleed **~3 known S30 cases → 1**: it fixed **Koutoubia** (S30 Fez)
  and **"the Battery"** (S30 Salvador), where the model had real alternative material to stay on. The
  lone survivor is **Fez → "Jemaa el-Fnaa"** (Marrakech's icon — in the writer output only, not the
  picks). **The bleed tracks knowledge density, not the prompt** (the user's call, and the sharper
  finding): the model names *only correct* landmarks for every well-documented place (Kyoto Ryoan-ji /
  Fushimi Inari, New Orleans Bourbon St, Sydney The Rocks/Harbour Bridge) and even some real Fez (Al
  Quaraouiyine, Bou Inania) — then, where its Fez street-level detail runs out, it reaches for the
  nearest strong Morocco prior. The directive helps exactly where the model has alternatives and can't
  where it's data-thin. **Kept** (earns its place on the cases it fixes); the residual is the floor.
- **(2) "[texture] under my [body-part]" gesture tic — E2B floor.** A light nudge ("take a place in
  more than one way… don't fall back on the same touch-and-hold gesture at every stop") was added and
  **did not move the tic** (UK 59% of cells vs S30's 50%; INTL 33% = S30's 33% — within noise, and the
  nudge was *active* in the run). Confirms S30's split-finding: the gesture armature is model-deep.
  **Reverted** the dead directive (#17 — don't keep a constraint that doesn't bite).
- **(3) REVERSE_CHRONO recap-tail — prompt-fixable, FIXED.** The S30 fix was partial (Fez j2 still
  recapped). One more tightening ("the first thing you did is the very last thing you write — tell it
  as a moment… end there with no sentence after it") held: of 15 REVERSE cells, **12 end cleanly** on
  the first-thing-as-moment, 2 elaborate that first scene (fine), and **1 (Lyon)** has a genuine
  recap-reflection tail. Down from a recurring redundant "I started the day by…" paragraph to ~1/15
  noise. **Kept** REVERSE_CHRONO; form set stays CHRONO / NOTEBOOK / SNAPSHOTS / REVERSE_CHRONO.

#### The unifying finding (user-surfaced)

Lever 1's residual and lever 2 are the **same phenomenon** — the model falling back to a deep default
when its *specific* knowledge (of the place, or of how to register a sensation) runs out. That isn't
promptable; it's the model's data. Both are therefore **breakpoint-map evidence** and the **cleanest
single vectors to measure AFM against** at the pivot gate. It mirrors S14a's armature finding and the
S30 stone-probe gesture verdict, and connects to [[feedback-answer-leak-definition]] (the *leak*
vector is fame/knowledge): here the *bleed* vector is the inverse — thin knowledge → reach for the
famous-but-wrong prior. The genuine on-device win this session is lever 3.

#### Process

- **Build-shipped verification first** (S30 stale-build lesson): grepped the pulled JSON for the new
  prompt markers before reading anything — all present, so the installed build carried the edits.
- `tools/pull-results.sh` moved both batches off the device (pull + delete); `docs/test-results/` is
  gitignored, so the data + readable dumps stay local — the committed record is this entry + the index.
- Tests: +2 live assertions (landmark, REVERSE final-sentence); the gesture assertion was removed with
  its reverted directive. **197 tests green; debug APK clean** (no ICU-regex class-init surprise).

#### What this means for the pivot

This closes the E2B opener exploration. The two model-floor findings (knowledge-density bleed +
gesture armature) are the AFM-comparison vectors for the one-hour manual gate: does a bigger model
with deeper place-knowledge stop bleeding on thin places, and does it vary the sensory register?
Watch the predicted inversion (#21): it may bleed *less* on thin places yet leak the place-*name*
harder (the Fez bleed is the preview). Lever 3 is a portable-core prompt win that should carry.

#### Verdict

Classification done: one on-device win (REVERSE), two model-floor data points (landmark bleed
residual + gesture tic) — the right note to end the E2B opener work on. **Next:** a light clue-round
pass, then the AFM gate before any port. Lever 2 (tune Pip) stays parked. See
[[feedback-answer-leak-definition]], [[project-forms-packaging-not-mode]],
[[feedback-ai-driven-choices]], [[feedback-judge-content-not-shape]], #16, #17, #23.
