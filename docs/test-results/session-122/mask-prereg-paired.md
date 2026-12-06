# S122 · the mask arm, PAIRED — pre-registered before the run

Chasing one thing: `ladder mask + fold` showed **3 of 9 runaways** against **1/30 and 1/29** on the
controls. `ladder` is unpaired and draws fresh, so that comparison is between different *places* —
useless for the question. This pass makes it paired.

| arm | rails |
|---|---|
| control | `seeded-rotate-no-short-note` — `DEFAULT` + `deterministicSeed` |
| test | `seeded-rotate-mask` — the same, **plus `maskAnswerTerms`** |

Both seeded ⇒ same anchors, same seeds, same attempts. **The one thing that moves is the arm.**

## The mechanism actually under test

**The FOLD cannot change generation** — it runs after the model has written, on matching only. **The
CLEAN FEED can**: `maskAnswerTerms` turns off `stripKnownNames`, so the prompt is different text.
That is the only path by which this arm could produce more runaways, and it is what this pass reads.

## THE ROWS

1. **PRIMARY — runaways (>600 words AND a sentence repeated 3x+), paired.** Control has run at 1/30
   and 1/29. If the mask arm lands near that, the 3-of-9 was the draw. If it lands high, the clean
   feed is doing it and the arm is not shippable as built.
2. **The tail beside it** — `words` median and max, `ends_clean`, worst sentence repeat, wall clock.
   A runaway costs ~24 s against a ~4 s median, so seconds is a real row here, not a footnote.
3. **CONTROL — games where nothing was masked must still differ**, because this arm changes the
   FEED, not just the render. **Unlike the leak-severity arm, byte-identical is NOT expected here**
   and `identical to baseline` near 30/30 would mean the arm never fired.
4. **Leak rate**, read as *what the mask must cover* rather than as a regression: the model is being
   fed the real names.

## Then

A **ladder batch of 10** on the mask arm, to see whether the runaway recurs on whole games.

**n=30 concludes for the opener pass; the ladder n=10 steers.** And the Gillette game that started
this ran on **neither** arm (`mask_answer_terms: false`) — it is evidence about the attractor, not
about this change.

---

## RESULT — **THE PASS WAS INERT. It cannot test this arm.**

`identical to baseline 30/30`, `feed identical 30/30`, every row equal to the digit. The record
confirms the arms differed (`mask_answer_terms` false vs true), so the flag travelled; the *feed* did
not.

**Why, and it is structural.** `pass` = capture once, then **replay against a frozen
`itinerary-context.json`**. `stripKnownNames` lives inside `fetchItineraryContext`, which a replay
never calls — the frozen pins were stripped at capture and both arms replayed the same stripped text.
The rung-slice half (`forbidden = emptyList()`) only touches CLUES, and an opener pass generates none.

⇒ **A PLACE-MATCHED REPLAY CANNOT TEST AN ARM THAT CHANGES THE FETCH.** The freeze that makes the
replay a controlled comparison is the same freeze that removes this arm's variable. Every arm the
bench has run so far varied the PROMPT or the DECODER, both downstream of the freeze; this is the
first one upstream of it, and the harness silently reported it as a perfect null.

Caught only because row 3 was pre-registered as *"byte-identical would mean the arm never fired"*.
Without that line this reads as a flawless control.
