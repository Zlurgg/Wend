# Session 55 — clue arc: de-cap + regurgitation (Pip narrates the one thing in his own words)

Commit `17f4019`. Bench clue-tuning arc, on the finalised itinerary pipeline. Five device batches, full
human comparative reads ([[feedback-good-clue-not-no-defects]]). Two-track unchanged (bench game path +
clue runners; harness untouched; one model E2B). Handover for S56:
[`session-55-clue-arc-remaining`](../../handovers/session-55-clue-arc-remaining.md).

## What shipped (two validated levers on the clue voice)

The frame the session found: **a good clue is Pip narrating the ONE distinctive thing in his own words** —
not a starved fragment, not the guidebook pasted. Reached over 5 batches:

1. **De-cap.** S54's "give the ONE thing … and stop" / "use that one feature" + the "small" register had
   crystallised as a terse reflex ([[project-1b-reflex-pool]]) that UNDER-read rich listings (batch-1:
   "National Alpine Museum Level 1." dropped "25,000 pieces of alpine memorabilia"). Fix: separate "use the
   grounded detail" from "don't invent" — CLUE_VOICE/FORAGER/ARCHITECT/TRANSIT reworded off the one-thing
   cap, KEEPING every "and no more"/anti-pad rail. Batch-2: ARCHITECT floor rose 3w→11w, all grounded.
2. **Regurgitation.** The de-cap raised the ceiling but the rich cells tipped into RECITING the guidebook
   (batch-4: "Real Alcázar. It is a beautiful palace in Mudéjar style, built in the 12th century by the
   Almohad Caliphs…"; Salzburg TRANSIT read out the bus timetable). User's frame: the clue is Pip narrating
   from the data in his OWN voice, not the model reading the data out (constrained-RAG #2, narrate-from-
   retrieval). Fix: CLUE_VOICE "the one thing that stood out most, told the way you'd tell a friend, not a
   line read off a page" + ARCHITECT/TRANSIT "in your own words rather than copied from what you were given"
   (the anti-copy line kept OUT of shared CLUE_VOICE — LINGUIST must render EXACT sign words). Batch-5: "The
   Smith Tower, it's a tall building that was built back in nineteen fourteen"; "I saw the Glyptothek… King
   Ludwig I wanted to make the place like Athens". No verbatim paste anywhere; no re-thinning; voice up.

## Tried + reverted (findings, don't re-attempt blind)

- **Tier-1 leak guard** (TRANSIT: don't leak the anchor inside a route name, e.g. "Sentosa Express") —
  reverted. User's call: a place name carried by a REAL venue/route/building name is an ACCEPTED risk;
  suppressing real proper names makes mush, the worse enemy ([[feedback-answer-leak-definition]]). Only a
  gratuitous bare "in Tallinn"/"in Riga" is a leak.
- **Opener-drop** (remove "Earlier you wrote:" from the clue message, to kill the de-cap's opener-bleed) —
  reverted. Batch-3 showed the opener does MORE than tempt copying: it MODELS Pip's first-person-doing voice
  ("I walked past…") and is LINGUIST's source of real signs. Dropped → clues flatten into guidebook
  statements and LINGUIST free-generates generic words. The opener stays; opener-bleed handled by the
  regurgitation lever + prompt, not by removing Pip's voice model.

## Process lesson (load-bearing, again)

The session's repeated failure mode was **grounding-checking instead of human-reading** — verifying "is the
string in the material?" rather than "does this read as a clue, is Pip present." The `_read.py` extractor's
900-char truncation false-flagged confabs ~20 times; every one was grounded on the full read (S52/S54
lesson, [[feedback-good-clue-not-no-defects]]). The user caught the drift directly. Read the full cell vs
its FULL material, as a human, comparatively.

## Left for S56 (see the handover)

FORAGER names a **cuisine not a dish** + steer misses (lever B); LINGUIST is **under-grounded** → generic
greetings / proper-noun mis-gloss; opener-bleed residual (copies the opener's line over the listing). Plan:
apply the validated ARCHITECT own-words pattern to FORAGER + LINGUIST. Deferred: extractor `⚠
pick-not-in-material` flag; the famous-people/events data-source probe.
