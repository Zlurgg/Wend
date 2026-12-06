# S112 — the two unrunnable games were a RUNAWAY, not an oversized feed

S111 lost **2 of 10** Apple games to `CONTEXT WINDOW EXCEEDED` and read them as the tuned feed
overflowing at the top of the distribution. The S112 kickoff made that its first action item:

> **The feed must shrink for this arm, so the subtraction is forced rather than optional.** The
> cheapest lever is `MAX_LISTING_CANDIDATES = 18`.

**It is wrong, and cutting the feed would have fixed nothing.** Three measurements, in the order they
were taken.

---

## 1. Where the window actually bites — `tools/fm-probe/window.swift`

FoundationModels runs on the Mac (S110), so the ceiling is measurable in seconds without the app. The
probe bisects prompt length on a real captured opener prompt, padded by repeating its own menu block
so the token/char ratio stays honest.

| `maximumResponseTokens` | largest prompt that still generated |
|---|---|
| **nil** (what S111 ran) | **17,334 chars ≈ 4,333** |
| **400** | **17,334 chars — identical, byte for byte** |

Two things fall out.

- **The ceiling is ~17,100 chars of natural prompt text.** Cross-checked against S110's captured
  prompt (7,384 chars = 1,768 real tokens → 4.18 chars/token) and against the probe's own top
  (17,334 / 4,096 = 4.23). The two agree.
- **`maximumResponseTokens` does not move it.** Apple's context check is on the **prompt alone**; it
  reserves nothing for the response. Same ceiling, and the same outputs at every size (516 chars at
  16,387; 1,002 at 17,334).

The largest S111 prompt that *played* was **8,416 chars**. The feed had more than 2× headroom in every
game that ran.

## 2. What the failing prompts actually measured — reproduced

The failing games write no record (`runBatch` discards the partial), so S111 had no size for them.
S112 adds two instruments: the prompt's size is logged **before** it is sent, and a game that cannot
be played writes one line to `batch-failures.json` (`BatchFailure`).

Both anchors were replayed by hand through `ab-anchors.json`:

| anchor | prompt | menu | pins | outcome |
|---|---|---|---|---|
| **Bilbao** | **7,150 chars** | 18 | 3 | `CONTEXT WINDOW EXCEEDED` after **37,961 ms** |
| **Washington, D.C./Shaw** | **6,485 chars** | 18 | 3 | `CONTEXT WINDOW EXCEEDED` after **37,766 ms** |
| *Miryang, for comparison (S111)* | *8,416 chars* | *18* | *2* | *played fine* |

**Both failing prompts are SMALLER than the one that played.** Neither is within 9,000 chars of the
ceiling. The feed was never the cause.

### The error names its own numbers

```
Content contains 4089 tokens, which exceeds the maximum allowed context size of 4096.   (Bilbao)
Content contains 4090 tokens, which exceeds the maximum allowed context size of 4096.   (Shaw)
```

Two independent anchors landing **six and seven tokens under the cap** is not two large prompts. That
is a context **filling up**.

And the clock says the same thing. A prompt-length refusal is immediate — the probe's were 873 ms to
6,591 ms. A normal generation took 5.8–8.5 s. These took **38 seconds**, five times a success.

**The model did not stop writing.** Prompt ≈ 1,700 tokens, then ~2,390 generated, and it hit the wall.

## 3. Why only this arm — the one axis the arms were unmatched on

| | Bonsai | Apple (S111) |
|---|---|---|
| context window | `n_ctx = 4096` (`wend_llama.cpp:115`) | 4,096 |
| **generation cap** | **400** opener / 120 verdict / 200 clue | **none at all** |
| overflow check | `toks + maxTokens > n_ctx` → refuse before decoding | prompt alone, at `respond` |
| effective prompt ceiling | **3,696 tokens** | **4,096 tokens** |

The windows are the same, and Apple's prompt budget is in fact **400 tokens larger**. The feed was
never "tuned on a model with room for it" — it was tuned on the model with *less* room.

What differed is that **Bonsai has something to stop it and Apple had nothing.** Bonsai hit this exact
wall at S89 (`GGML_ABORT` killed a whole batch on Edmonton/South Central) and was given a cap. The
iOS arm was written without one, because the cap lived in `BonsaiNarrator` where the iOS arm could not
see it.

**Fix, and it is harness alignment rather than rail porting:** the per-surface budgets move to
`NarratorBudgets` in `commonMain`, because they were never Bonsai's — an opener is ~400 tokens and a
clue a sentence or two on any model. Replayed with a cap in place, **both games play**, feed
untouched.

## 4. …and then the Bonsai cap turned out to be a rail after all

Matching 400 exactly was still wrong, and the 20-anchor baseline said so:

> **`ends_clean` 17/20 — and all three failures are the long openers**: Ames 319w, Nantucket 320w,
> Torquay 315w, every one cut off mid-sentence at the cap.

400 comes from the harness that tuned a model whose failure mode is *florid-and-won't-stop* (S70). It
is a **compensation constant**, and imposing it on a model without that failure mode is precisely what
this arm exists not to do ([[feedback-subtract-dont-port-for-new-model]]; user, S112: *"we don't want
to limit the foundational model by giving it the same rules as the bonsai that are there to help
bonsai"*).

But a cap is genuinely needed — with none, two games are lost. So **the cap's job changes**: it is not
a length instruction, it is the last thing between a runaway and a lost game. `NarratorBudgets
.headroomCap` gives the whole remaining window instead — `4096 − prompt/3.0 − 128` — which is
**1,163–2,815 tokens on real prompts, 2.9–7× Bonsai's**, and truncates none of the three.

The divisor is **3.0** against a measured 4.18–4.23 deliberately: the estimate must never *under*-count
the prompt, because an under-count sets too generous a cap and the runaway returns.

## What this costs the S111 read

**Apple's `ends_clean` 8/8 was survivorship bias.** The two games S111 dropped are exactly the ones
where the model most conspicuously failed to terminate — it wrote until the context ran out. Recovered
under the 400 cap they come back `ends_clean: false`, cut off. Termination was reported as Apple's one
clean win over Bonsai's 9/10; on the full ten it is **8/10 at best**, and the mechanism behind the two
missing games is the *opposite* of a clean win.

## Standing rules this earns

- **A FAILURE THAT WRITES NO RECORD IS A MEASUREMENT YOU DO NOT HAVE** — S111 read two lost games off
  console scrollback and inferred a cause; the instrument that would have settled it is one log line.
- **A CONTEXT-WINDOW ERROR DOES NOT SAY WHICH SIDE FILLED IT** — prompt or generation, and the
  ELAPSED TIME tells them apart: a length pre-check is instant, a runaway takes a full generation.
- **AN UNCAPPED GENERATION IS AN UNMATCHED ARM** — generation policy must be shared or the comparison
  measures the harness, not the model.
- **…and a CONSTANT can still be a rail.** Match the arms on the cap's *job*, not on its number.

## Caveats

- The reproduction ran 2026-09-04, one day after S111. Wikivoyage articles and the live-weather block
  move, so the prompts are not guaranteed byte-identical to S111's. What reproduced is the **failure,
  on the same two anchors, with the same error** — and then went away under the cap.
- The ~17,100-char ceiling is measured with a prompt padded by repeated menu lines. Repetition
  tokenises slightly better than novel text, so treat it as an upper bound; the independent 4.18
  chars/token figure from a real prompt is the one to reason with.
- Simulator on an M3. Nothing here is a cost figure.
