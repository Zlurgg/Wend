# S121 · What is THIS model's tic, and what is just what small models do?

**Instrument:** `tools/backend_tics.py` · full output: [`backend-tics.txt`](backend-tics.txt)
**Cost:** one script run, no batch. This was item 4 of the S121 pre-registered read.

---

## The question

Every sameness finding in the arc — *"i felt a sense of"* in 11 of 30 games (S119), 27 five-grams
shared by three or more — has been read against **one backend at a time**. So a repeated phrase has
always been ambiguous between two causes that demand opposite responses:

| cause | what it means | what to do |
|---|---|---|
| **the model** | Apple's `SystemLanguageModel` likes this phrase | a prompt rail will not move it |
| **small models** | any small model writing a day-out note lands here | nothing we write will move it |

The corpus can already separate them: **485 Bonsai openers and 683 Apple openers**, same broad task.

## The result — the two backends have DISJOINT tic vocabularies

Top phrases by lean, as share of that backend's games:

| Apple-leaning | Apple | Bonsai | | Bonsai-leaning | Apple | Bonsai |
|---|---|---|---|---|---|---|
| `i felt a sense of` | **24.7%** | 0.0% | | `the air thick with the` | 0.3% | **18.6%** |
| `and i felt a sense` | 13.0% | 0.0% | | `the wind carried the scent` | 0.0% | **18.1%** |
| `today was a clear day` | 11.3% | 0.0% | | `and the wind carried the` | 0.0% | 14.8% |
| `i started my day at` | 11.0% | 0.0% | | `thick with the scent of` | 0.6% | 13.4% |
| `felt a sense of peace` | 10.1% | 0.0% | | `at the edge of the` | 0.0% | 10.9% |
| `finally i went to the` | 9.4% | 0.0% | | `carried the scent of wet` | 0.0% | 8.5% |

**Apple's tics are SENTIMENT and DAY-STRUCTURE. Bonsai's are SENSORY ATMOSPHERE. They barely
overlap** — the strongest genuinely-shared phrase is `i sat on a bench` (3.7% / 8.2%), an order of
magnitude below each backend's own favourites.

⇒ **The monotony is a property of the MODEL, not a small-model universal.** A prompt lever is not
ruled out by "they all do this" — because they don't all do this.

⇒ And it is direct evidence for [[feedback-subtract-dont-port-for-new-model]]: every Bonsai-era rail
built to suppress *"the air was thick with"* is policing a phrase **Apple has said 0.3% of the time**.

## The control — and it is the part that decides

Section 1 confounds *backend* with *prompt era* and cannot separate them. Section 2 can, on the Apple
side alone, because the corpus holds Apple openers under two very different prompts: **`V11` (606)**
and **`MINIMAL` (32)**. A phrase that does not move when the prompt is stripped belongs to the model.

| phrase | V11 | MINIMAL | 95% CI (MINIMAL) | verdict |
|---|---|---|---|---|
| **`i felt a sense of`** | **25.1%** | **25.0%** | 13.3–42.1% | **holds** |
| `felt a sense of peace` | 10.4% | 6.2% | 1.7–20.1% | holds |
| `learned about the history of` | 7.9% | 9.4% | 3.2–24.2% | holds |
| `i started my day at` | 10.4% | **34.4%** | 20.4–51.7% | **prompt** |
| `as the day came to` | 6.4% | **28.1%** | 15.6–45.4% | **prompt** |
| `started my day at the` | 7.9% | 25.0% | 13.3–42.1% | prompt |
| `today was a day of` | 5.6% | 21.9% | 11.0–38.8% | prompt |

**Two findings, opposite directions:**

1. **The strongest tic in the corpus did not move at all.** `i felt a sense of` is 25.1% under the
   full v11 rails and 25.0% with the prompt stripped to `MINIMAL`. **No prompt rail we have written
   has ever touched it, and the one time the prompt was removed entirely it stayed exactly put.**
2. **The day-arc scaffold is the PROMPT — and v11 SUPPRESSES it.** `i started my day at` runs 10.4%
   under v11 and **34.4%** under `MINIMAL`; the whole `as the day came to an end` family triples.
   v11's *"Three stops, two or three sentences each, one day going by"* reads like it would *invite*
   that scaffold; the measurement says the surrounding rails hold it down. **Another entry for S120's
   "three of four subtractions are harmful".**

## What this cannot see — read as a shortlist, not a verdict

- **The backends never ran the same prompt.** Bonsai's 485 openers are all pre-`arm_rails`; not one
  carries an `opener_rail` field. Section 1's split is *backend × prompt era* and this instrument
  cannot separate them. Section 2 is the only confound-free column here.
- **`holds` means NO EVIDENCE OF A CHANGE, never evidence of no change.** At n=32 the interval spans
  ~20pp. Only `prompt` — V11 outside the interval — is a positive result. Weight `holds` by how close
  the two point estimates actually are, which is why `i felt a sense of` carries this section and
  `felt a sense of awe` (6.8% → 3.1%) does not.
- **`MINIMAL` is a different anchor draw**, so place variance sits in that column alongside prompt.
- **The denominator is not the place count.** Paired passes replay the same anchors across arms, so
  606 Apple V11 openers cover **254 distinct anchors** — 2.4 correlated draws each. The intervals
  above are therefore narrower than the true ones.

## What it changes

**Nothing yet, by rule** ([[feedback-no-change-on-one-finding]]). It is a shortlist that redirects
where a fix could work:

- **Do not spend a prompt rail on `i felt a sense of`.** The best evidence available says the prompt
  does not reach it. Whether the decoder or the pick reaches it is an OPEN question the S121 pass is
  running — this row does not answer it and must not be read as if it did.
- **Do not port Bonsai's atmosphere rails.** They police phrases this model does not say.
- The day-arc family *is* prompt-reachable — but v11 already suppresses it, so the move would be
  *more* rail, not less, and that needs earning ([[feedback-rails-must-be-earned]]).
