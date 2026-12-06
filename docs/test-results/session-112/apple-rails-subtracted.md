# S112 — the rails subtracted from the Apple arm, 20 place-matched anchors

**Method: paired, not sampled.** Apple's backend is seedless `.greedy`, so the same prompt returns
the same bytes. Twenty anchors captured once; every arm replays the same list with **the same frozen
fetch** (weather, near-pins, steering, image). There is no between-draw variance to average, so the
~20pp noise floor that governs a Bonsai arm does not apply and a single anchor flipping is
attributable.

**The control earned that claim, at the third attempt** — see
[`the-weather-was-never-matched`](the-weather-was-never-matched.md).

| | identical to baseline |
|---|---|
| unfrozen | 3/20 |
| weather frozen | 18/20 |
| **whole fetch frozen** | **20/20** |

---

## The three arms

| row | baseline (v11, all rails) | −retries | **minimal** (bracket) |
|---|---|---|---|
| games that RUN | 20/20 | 20/20 | 20/20 |
| **openers leaking** | **5/20** | **5/20** | **6/20** |
| `ends_clean` | 15/20 | 15/20 | **19/20** |
| words, median | 188 | 188 | 222 |
| words, max | **2094** | 2094 | 2020 |
| **openers over 600 words** | **5** | **5** | **1** |
| **worst sentence repeat** | **145×** | 145× | 67× |
| **openers repeating a line 3×+** | **5** | **5** | **1** |
| fed items named, median | 3.0 | 3.0 | 2.0 |
| generations | 26 | **20** | 20 |
| seconds, all attempts | 308 | **249** | **146** |
| identical to baseline | — | **20/20** | 0/20 |

---

## 1. The retry rails are inert, and now measured as such

`no-retries` is **byte-identical to baseline on all twenty anchors**. Six retries fired and changed
nothing — not a row, not a character. S111 called this at 3 anchors / 7 attempts; this is n=20
paired, so it is settled rather than inferred.

**The cost is 59 seconds, 24% of total generation time, for zero effect.** `retries = false` is free
on this arm by measurement, which is the one subtraction that needed no argument.

*(The cost row had to be fixed to see it: it summed only the PICKED attempt, so six inert retries
showed as costing two seconds. The row existed to measure exactly that.)*

## 2. The leak is a RATE, not a SET — and the rails do not control it

Stripping every rail moved the leak count by one, 5/20 → 6/20. That reads as "no effect" and the
per-anchor view says something stronger:

```
both arms leak:   Budapest/Belváros
baseline only:    La Tuque · Seattle/Capitol Hill · Tromsø · Tykocin
minimal only:     Boston/South Boston · Munich · Nantucket · New Orleans/Bywater · Torquay
→ 9 of 10 leaking anchors changed side
```

**The rails move which games leak, not how many.** With near-total turnover the leak set is
effectively uncorrelated with the prompt, and the rate holds at 25–30% whether every rail is present
or none is.

Set against S111's 3/8 and S98's **pre-rail Bonsai** 4/10, that is four independent measurements
agreeing: **on this model the opener leak is a property of (model × feed), not of the prompt.** No
amount of prompt subtraction or addition is going to fix it, and the next attempt belongs on the feed
or on the game's design.

## 3. The finding that displaces the leak — 25% of openers are DEGENERATE LOOPS

Lifting Bonsai's 400-token cap (see [`the-window-was-never-the-feed`](the-window-was-never-the-feed.md))
exposed what it had been truncating away. **5 of 20 baseline openers run 1,527–2,094 words**, and they
are not long — they are stuck:

> **Legian, 1954 words**, the tail: *"I went to the beach. I got a drink. It was really nice. I went
> to the hotel. I got a room. It was really nice. I went to the beach. I got a drink. It was really
> nice…"*

> **Torquay, 2094 words**: *"I also went to a store, and I bought some clothes. It was a nice store,
> and I liked it. I also went to a restaurant, and I ate some food. It was a nice food, and I liked
> it…"*

**One sentence repeated 145 times.** And the counter matches the runaway count exactly — *openers
repeating a line 3×+* is **5/20**, the same five. Every runaway is a repetition loop; none is a model
that merely rambles.

**That is an argmax artefact, not a prompt failure.** Greedy decoding has no way out of a repetition
attractor — it is the failure mode top-k/top-p sampling exists to prevent, and `BonsaiNarrator`
samples (`temp 0.5, top_k 20, top_p 0.9`) where this arm does not. It also retro-explains S111's
Miryang opener, read there as a degenerate template and filed as a model property:

> *"I saw the valley, and I felt the cold… I saw the stream, and I felt the cold… I saw the temple…"*

**And S111's stated reason for choosing greedy is factually wrong.** It recorded *"`GenerationOptions`
has no seed"*; `SamplingMode.random(top:seed:)` takes one. Seedlessness is a property of `.greedy`,
which the arm *chose* — so the arm can be sampled AND stay exactly reproducible for a paired replay.

## 4. What `minimal` actually did, and why it is not a win

Removing every rail **cut the loops from 5/20 to 1/20** and took `ends_clean` from 15/20 to 19/20 —
the opposite of the pre-registered prediction, which expected removing the anti-length rail to produce
*more* runaways.

The mechanism is visible: a shorter, less template-y system prompt gives the loop fewer hooks. But it
is a reduction, not a cure — minimal's Legian is the same loop, just terminating:

> *"I went to the Bali Bird Park. It was a lot of birds. I saw a lot of birds. I went to the Bali
> Museum. It was a lot of paintings. I saw a lot of paintings…"*

And it costs grounding: **named median 3.0 → 2.0**. The one arm that is unambiguously better is
`no-retries`, which is better for free.

**`minimal` is a bracket and is reported as one.** It bounds the question — the rails *can* move
termination — but it changes five things at once and cannot say which. Attribution is S113's job, and
the three built-and-tested arms (`ban-plain`, `no-short-note`, `no-scoping`) are one command each.

## 5. Where the arm stands on the decision it exists to feed

| the question | answer |
|---|---|
| Does it play the game? | **Yes, 20/20.** S111's 8/10 was our missing generation cap, not the model. |
| Does it leak the answer? | **25–30%, uncontrolled by the prompt** — against rail'd Bonsai's 0/10. |
| Is it steerable? | **On termination, yes. On the leak, no.** |
| Does it write something worth reading? | **Not yet** — a quarter of openers are loops, and the rest are thin. |
| What does it cost? | **Unknown.** Simulator on an M3; needs a real iPhone. |

## Caveats

- **Openers only.** No clue-side rows — recitation, weld, the image channels — are measurable here.
  They need a ladder batch.
- **One draw of 20.** Place-matched is the right method for a prompt arm, but whatever wins must be
  confirmed on a **fresh draw** before adoption ([[feedback-fresh-anchors-each-pass]]).
- **Simulator on an M3.** No cost figure, and it is not established that it reaches the ANE.
- `minimal` is not attributable. Do not quote its rows as the effect of any single rail.
