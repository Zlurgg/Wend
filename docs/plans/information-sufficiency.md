# Information sufficiency — does giving Bonsai the info it lacks kill the recall-confab?

> **Written S71-open (2026-07-30), a planning doc — no code yet ([[feedback-session-separation]]).** S70 locked
> the Bonsai-4B **v4** opener scaffold (`~/StudioProjects/quant-spike/tune_opener.py`): terminating, ~0-leak,
> paints better than E2B, mostly grounded, at **572 MB** bundleable. The one genuine residual is
> **low-frequency factual-recall confab about landmarks** (Kaaba-as-red-sandstone). S70's most important output
> was the user's reframe of *why*: **the residual is an info-gap, not a prose gap — and retrieval substitutes
> for recall.** The model confabulates the Kaaba's material because it neither *knows* it nor is *given* it.
> This session tests whether closing that gap closes the confab — and whether a 1-bit model can *use* provided
> context faithfully at all.

Read alongside: [`session-70`](../dev-logs/sessions/session-70-bonsai-4b-opener-tuning.md) (the v4 lock + the
info-gap finding), [`bonsai-4b-tuning-pass`](bonsai-4b-tuning-pass.md) (the tuning arc that reached the v4
floor), `../notes/data-enrichment-direction.md` (Path C — the enrichment framing + its open questions, several
of which this session finally answers at the 1-bit floor), and [`agentic-retrieval-pcc`](agentic-retrieval-pcc.md)
(flavour B — on-demand retrieval, gated behind flavour A here).

## Why this session exists — the question that gates the bundle "go"

S70 left the 572 MB bundle prize **go-leaning**, with one honest caveat: Bonsai still confabulates
wrong-for-place *facts* about landmarks at low frequency. If a guesser reads "the great red-sandstone Kaaba,"
that's a false clue — worse than a thin one. The v5 experiment proved this can't be prompted away
(describe-don't-assert was whack-a-mole → v4 is the floor of what *prompt* buys). So the remaining lever is not
the prompt but the **information**: we currently feed a **parsed, capped structured profile** (≤4 stops / ≤2
eateries / climate) and **no retrieval** — but the data layer **already fetches the full Wikivoyage article**,
and we just cap it away. So *more info is nearly free to test.*

> **THE QUESTION: does feeding Bonsai the richer/full article kill the recall-confab — and does a 1-bit model
> USE the extra context faithfully, or ignore/garble it?**
> - **Uses it faithfully → the last opener weakness closes → firmer bundle "go"**, and flavour B (on-demand
>   retrieval) becomes worth probing.
> - **Ignores or garbles it → the recall-confab is a true 1-bit ceiling → bank v4 as-is** (still go-leaning,
>   with the caveat named), and don't bother with tool-use (the same degraded axis, only harder).

Either answer is a real deliverable: it either firms the "go" or draws the ceiling precisely.

## The two flavours (gated)

- **(A, this session's spine) Fatter static context.** Feed more/all of what we *already fetch*, re-read the
  same 10 places through the locked v4 scaffold, and measure three things: (i) does the recall-confab drop,
  (ii) is the extra context *used faithfully* at 1-bit or ignored/garbled, (iii) does it cost leak-surface
  (more town-name mentions) + termination (v4's hard-won short-note ending). Cheap, deterministic, host-side.
- **(B, gated on A) On-demand retrieval / tool-use.** The [[agentic-retrieval-pcc]] concept — the model pulls
  a fact at runtime by category (never naming the hidden target) instead of getting a served profile. Full-
  precision Qwen3-4B tool-calls, but the 1-bit build's tool-use is **unmeasured and likely poor** (same degraded
  instruction-following axis as the confab). **Bounded probe only, and only if (A) shows the model can use
  provided context faithfully.** If (A) fails, (B) is moot.

## The plan — three steps (refining the user's sketch)

The user's sketch was: (1) change how much/what we fetch and how we organise it, (2) do a run to get a fresh
set of 10 with more data, (3) feed that to the Bonsai setup. Step 2 is the one to change:

### Step 1 — decide *what "fatter" means* and build the fetch (host-side)

"Fatter" is **not binary** — it's a richness ladder, and the design call (Path-C open question #3: full prose
vs structured aspects) is the heart of this session. Build the fetch host-side in the harness (a small
`fetch_context.py` in `~/StudioProjects/quant-spike/`), pulling the **Wikivoyage article for each of the same
10 anchors** directly from the API — matching S70's no-device approach. **Not** an app data-layer change; that
is a Track-B port we only do if a richness level proves out.

The ladder to test (each level = the level below + more), all through the **identical locked v4 scaffold** so
data-richness is the only variable:

| Level | What we feed | Cost | Hypothesis |
|---|---|---|---|
| **L0 (control)** | v4 as-is: capped names (≤4 stops / ≤2 eateries / climate) | — | the S70 baseline; carries the confab |
| **L1** | the same listings but **their `description` text** (we currently strip listings to names) | ~free | *the sharpest cheap test* — the Kaaba's material likely lives in the See-listing's own description we already throw away |
| **L2** | + the article's **"Understand" prose** (regional/cultural context) | low | contextual facts the confab reaches for |
| **L3** | + uncapped listings / more sections | low | breadth vs leak-surface + termination cost |
| **L4** | the **full article** (dump) | med | tests the ctx cap + faithful-use at scale |

**L1 is the load-bearing, cheapest, most-likely-to-win level** and where to start: the structured `{{listing}}`
templates we already fetch carry a description field we currently reduce to a bare name. Feeding those
descriptions is almost-free and is the most direct supply of the exact missing facts — do L1 first, and only
climb the ladder if L1 under-delivers or to map the cost curve.

**A real constraint to design around: the 4096-token context window.** The harness runs `llama-server -c 4096`
(and the on-device `.litertlm` cap was historically 4096 too — see `data-enrichment-direction.md`). The full
article (L4) will not fit; even L2/L3 may crowd the window. Two levers: (a) prioritise *which* prose (the
picked stops' own descriptions > generic Understand), and (b) note that Bonsai/Qwen3-4B supports a much larger
native window, so host-side we **can raise `-c`** to test whether more context *helps* — but the on-device
product budget is the real ceiling, so record what fits at 4096 as the shippable answer and treat a raised
`-c` as a diagnostic ("does more help *at all*"), not the product config.

### Step 2 — re-fetch fatter data for the SAME 10 anchors (not a fresh 10)

Hold the place-set **fixed**. The 10 S70 anchors are in `~/StudioProjects/quant-spike/records/`
(Igls, Washington DC, Mecca, Montserrat, Soltau, Andorra la Vella, Berkeley, Tokyo/Roppongi, Rome/Vatican,
New Orleans/Algiers) — Mecca (the Kaaba confab) is the marquee case. A fresh set of 10 would change **two**
variables (more data *and* different places), so we couldn't attribute a confab drop to the richer context.
Produce a `prompts_L1.json` / `prompts_L2.json` … per level, each identical to S70's `prompts.json` except the
place-data block is swapped for the fatter version. Continuity of the place-set is what makes the before/after
read legible against the S70 v4 read.

### Step 3 — feed each level through the locked v4 Bonsai setup and read

Run `tune_opener.py` (v4 scaffold, best-of-5, temp 0.5, no device) against each `prompts_Ln.json`. The scaffold
stays byte-identical to the S70 lock so the model + prompt are held constant and only the data changes. Output
one `read_L1.md` / `read_L2.md` … next to the S70 `read_tuned_v4.md`.

## The new instrument this session needs — a faithfulness read

S70's gate scored leak / termination / grounding. This session adds a third axis the old gate can't see:
**did the model USE a provided fact, and use it *right*?** For each place, before the run, note the
**target facts** the fatter context now supplies (e.g. Mecca-L1: the Kaaba's actual material from its listing
description). Then read each output against three outcomes:

- **Used-faithfully** — the fact appears, correct (Kaaba now described accurately, or simply not miscoloured).
- **Ignored** — the fact was in-context but the output still confabulates (or omits) — *this is the ceiling
  signal*: a 1-bit model that won't attend to provided facts can't be fixed by more data.
- **Garbled** — the fact was in-context but came out mangled (partial attention / 1-bit degradation).

The **human read is the verdict** ([[feedback-good-clue-not-no-defects]], [[feedback-judge-content-not-shape]]) —
this per-fact checklist is a nav aid over the read, exactly as the S70 pick-gate was. Watch simultaneously for
the **cost side**: did fatter context (i) re-introduce leaks (more prose = more chances to name the town —
[[feedback-answer-leak-definition]], only a *bare* announcement flags), and (ii) break v4's termination (more
input inviting the florid non-stop failure back).

## Deliverable / decision

A per-level `read_Ln.md` vs the S70 v4 baseline, and a clear answer to THE QUESTION:

- **Info-sufficiency closes it (uses context faithfully, confab drops, leak/termination hold).** The opener's
  last real weakness is closed → **firmer bundle "go."** The winning level becomes the Track-B data-layer spec
  (what to feed the on-device narrator), and flavour **(B)** on-demand retrieval is now worth a bounded probe.
- **1-bit can't use it (ignores/garbles, or the cost side breaks).** The recall-confab is a **true ceiling**,
  not an info-gap at this quant → **bank v4 as-is** (still go-leaning, caveat named), (B) is moot, and this is a
  crisp breakpoint-map data point: *at 1-bit, prose survives but faithful use of provided facts does not.*

## Open decisions to resolve in-session
1. **Where on the ladder to stop.** Start L1 (cheapest, sharpest). Climb only to map the cost curve or if L1
   under-delivers. Don't default to L4 — the point is to find the *knee*, not to dump the article.
2. **Structured vs prose (Path-C Q#3).** L1 (structured listing descriptions) vs L2 (Understand prose). #16
   (`project-1b-reflex-pool`) warns raw summary prose can crystallise as its own attractor — watch for it.
3. **Context budget — 4096 vs raised `-c`.** Record what fits at 4096 as the *shippable* answer; use a raised
   `-c` only as a "does more help at all" diagnostic, clearly labelled non-product.
4. **Does L1's win (if any) even *need* the ladder above it?** If L1 closes the confab, L2–L4 are cost we
   don't pay — the plan should be ready to stop early.
5. **The A→B gate criterion.** Concretely: (B) proceeds only if (A) shows ≥ mostly used-faithfully with leak +
   termination intact. Any "ignored/garbled" dominance kills (B) for this quant.
6. **Fetch fidelity.** The host-side `fetch_context.py` should reproduce the *real* data layer's article
   selection (most-specific destination article, the S28 listing parse) so the fatter block is what the app
   *would* feed — not a different articleset that muddies the Track-B port.
