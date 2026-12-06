# Session 82 — the port audit: get ALL of the Bonsai work into the game

> Called by the user at S81 close: *"if we still have work we've not ported over that's our 1st
> concern, as we still haven't got the bonsai into the game with all the work we did around it —
> check current game vs the expected outcome / the spike we designed bonsai harness on, and if there
> are gaps we fix them."*
>
> This displaces both the clue design ([`session-84`](session-84-clue-design.md)) and the read
> ([`session-83`](session-83-the-read.md)), and the priority is right: **the read is worthless while a
> surface is still running an E2B prompt** — it would measure the gap rather than the model.

## The framing correction this session exists to fix

S80 was described as "the model swap" and S81 as "the pipeline conversion". Both were true of the
**opener path**, and both were quietly assumed to be true of the *game*. They are not. The verdict
surface was tuned on Bonsai in **S77** and has never been ported — it still runs the E2B persona. That
is the same class of gap S81 closed for the opener (*"the swap is not the rebuild"*), one surface
over, and it went unnoticed because nobody diffed the game against the harness as a whole.

So the job is **systematic, not opportunistic**: walk every surface and every stage, compare against
the spike artefact that tuned it, and close what's open.

## Confirmed gap #1 — the verdict SYSTEM prompt (found while planning)

The game calls `systemInstructionFor(Persona.GUESS_VERDICT)` — the **E2B persona**, which is
`read_verdict.py`'s **v1 baseline**, the thing S77's whole arc was measured *against*.

**The played S81 game shows the cost.** A guess in Thailand, 4,640 km from Awashima, scored COLD, was
voiced:

> *"You're not far off, but you're definitely in the wrong corner of the world."*

Nonsense twice over: **"not far off" contradicts COLD**, and the guess was **in the right continent**
(Thailand and Japan are both Asia) which it never acknowledges. The vocabulary is traceable to the
prompt's own words — "near the right corner of the world" is lifted from the E2B line — and the
softening to "not far off" is what *"warm and a little teasing"* buys on a COLD band.

**What v6 changes** (`~/StudioProjects/quant-spike/read_verdict.py`, SYSTEM_V6). Four edits, each with
a measured reason:

| edit | why (S77) |
|---|---|
| `"React … warm and a little teasing, pitched to that warmth"` → `"Answer …: say how close or far off the guess is"` | the voice directive was doing double duty; replacing it with the **aim** is what stops the band being editorialised over |
| + `"never describe the place guessed or the land in between — you have not seen it"` | the no-landscape rail — fixed the ocean confab, 5/30 → 1–2/30 |
| + `"Never agree that the guess is right, and never promise a hint"` | earned in v4 |
| `"React to the guess, not to a person — don't address anyone"` → `"Speak to whoever guessed as \"you\"; never give them a name or a nickname"` | **the second person is load-bearing for CORRECTNESS.** Removing the addressee left the subject slot empty and Bonsai filled it with *itself* — "I'm still warm, but not close enough" — inverting who is far off. S65's de-friending was over-applied here; the guesser is a real addressee |

**Already correct, do not touch:** the band glosses in `buildVerdictUserMessage` (v6 ported them
*verbatim from the app*, and S77 proved stripping them collapses every band to "far off", including
HOT — the gloss is load-bearing **data**), and the sampler (`read_verdict.TEMP = 0.5`, "locked with
the opener"; `BonsaiNarrator` locks the same).

**Do NOT assume v6 fixes the observed line.** S77 measured v6 across the six band cases and it read as
a real ladder, but this specific COLD contradiction was not in that read. Port it, then re-run the
band cases and check.

## The audit — every surface and stage, against its spike artefact

The deliverable is this table, filled in, with a fix for every ✗. Spike artefacts live in
`~/StudioProjects/quant-spike/` (off-repo, not git-tracked).

| # | Surface / stage | Spike artefact | Expected | Status |
|---|---|---|---|---|
| 1 | Opener SYSTEM + TASK | `tune_opener_v5.py` v9 | byte-exact | ✓ S80 (verified by diff) |
| 2 | Opener message shape | `ab_feed_width.py` arm B | full menu, no cap, Get-around dropped, live weather replacing climate | ✓ S81 |
| 3 | Opener sampler | `t4.chat` @ TEMP 0.5 | 0.5 / 0.9 / 20 / 0 | ✓ S80 |
| 4 | Opener picker | `tune_opener.pick` | `(clean, ends_clean, named, -words)` | ✓ S81 |
| 5 | Live facts block | `fetch_live.render_live_block` | lean, condition-first, no clock/decimals | ✓ S81 |
| 6 | Leak rail | `tune_opener.forbidden_terms` + `leak_check` | phrases, handed-name stripping | ✓ S81 (improved — P1549/P1705 data-supplied) |
| 7 | **Verdict SYSTEM** | **`read_verdict.py` SYSTEM_V6** | **v6** | **✗ running E2B v1** |
| 8 | Verdict user message | `read_verdict.READING` | the app's own glosses | ✓ (v6 copied them from here) |
| 9 | Clue surfaces | `read_clues.py` / `read_rungs.py` | — | absent by design (Phase 3) |

**Then keep going — these were NOT checked while planning and are where a second gap would hide:**

- **The menu the model sees.** S76's data cleanup was **`alt=`-strip and KEEP captions** (captions
  carry the concrete gold; `alt=` text was being misread as content). S81 made `alt` a typed field —
  confirm the *description* text the app feeds matches what `fetch_context.py` produced, including
  captions.
- **Section order.** S76 measured a **primacy effect** — the leading section dominates, hence
  eat-first. Does the app's `balanceListings` round-robin present material in the order the spike fed
  it, or a different one?
- **Description truncation.** `MAX_DESC_CHARS = 160` in the app. What did the spike feed? A different
  cut is a different input.
- **Anchor selection.** S79 said keep it whole and that `draw_anchors.py` is a *port of the app's*
  path — so verify the app still matches the thing the harness was mirroring, in that direction.
- **`ITINERARY_ATTEMPTS = 2` vs the spike's best-of-N.** A deliberate S81 divergence on latency
  grounds, not a gap — but record it as a **known, reasoned difference** so the read accounts for it.
- **Anything else on the game path that calls the model.** Confirmed today: only `narrator.opener`
  and `narrator.verdict`. Re-verify after the port.

## Method

1. **Diff, don't eyeball.** S80's byte-exact prompt verification caught what reading would have
   missed; do the same here — extract the app's string, extract the spike's, `diff`.
2. **Port the intent, not the text, where the app has moved on.** The leak rail is the precedent: S81
   didn't copy the harness's hardcoded America/Britain table, it took the *rule* and sourced the terms
   from P1549. A spike artefact is a tuned result, not scripture.
3. **Record every deliberate divergence** in the table with its reason, so the next person diffing
   these doesn't "fix" a decision.
4. **Re-run the band cases after the verdict port** — six cases from `read_verdict.CASES`, including
   the S64 pair (Mexico guessed as Argentina at 7,017 km vs as Italy at 10,237 km) that **must not
   read the same**. That is a host-side check and needs no device.

## Runnable when

Every row in the table is ✓ or a recorded deliberate divergence; the verdict band cases re-read
cleanly; a game plays end to end on the emulator; and the S81 nonsense line is either gone or
understood.

## Outcome (done — three gaps, all closed)

Full record: [`session-82`](../../dev-logs/sessions/session-82-port-audit.md).

The plan's confirmed gap was real and is fixed (verdict → `BonsaiPrompts.VERDICT_SYSTEM_V6`, byte-exact;
it was the **last E2B prompt on the game path**). The band cases were re-read v1-vs-v6 with the S81
game's own case added — **the observed contradiction is gone**, and the far-band sameness it exposes
instead is S77's known band-granularity problem, now shown to be **wider than FROZEN** (COLD's and
FROZEN's glosses are near-synonyms).

**Two gaps the plan did not predict, both on the DATA side, and the bigger of the two was the
description budget** — the app cut every description at a flat 160 chars where the harness
sentence-capped stops at 500/3-sentences. 78% of the tuned feed's stop descriptions exceed 160 chars.
The plan's list asked about `MAX_DESC_CHARS` under "where a second gap would hide", and that instinct
was right; what it did not anticipate is that the answer was *per-channel*, not a single number. The
third gap (`DEFAULT_MAX_MENU_LINES = 13` still capping the adopted 18-line arm-B menu) was not on the
list at all.

**Method note for next time:** the two unpredicted gaps were both found by comparing *what the harness
actually fed* — measured off its stored run JSON — rather than by comparing code to code. Reading the
two implementations side by side would have shown a 160 and a `cap_desc` and might well have called
them equivalent-enough; measuring the fed messages made the 78% obvious.

## Then

[`session-83`](session-83-the-read.md) — the read, which only becomes meaningful once this lands,
because until then it would be measuring unported work rather than the model. Then
[`session-84`](session-84-clue-design.md), the clue design (the user's earlier call, still queued —
and the Awashima game is already recorded as evidence for it).
