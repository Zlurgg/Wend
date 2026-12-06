# Session 71 — Information sufficiency: does giving Bonsai the info it lacks kill the recall-confab?

**Date:** 2026-07-30 · **Branch:** `end-to-end-spike` · **Model under test:** Bonsai-4B-Q1_0 (572 MB, 1-bit)
· **Harness:** `~/StudioProjects/quant-spike/` (host-side, mainline llama.cpp / Metal, no device)

## The question

S70 locked the Bonsai-4B **v4** opener scaffold — terminating, ~0-leak, paints ≥ E2B, at 572 MB
bundleable — with one honest residual: **low-frequency factual-recall confab about landmarks**
(Kaaba-as-red-sandstone). The user's S70 reframe: that residual is an **info-gap, not a prose gap —
retrieval substitutes for recall**. We already fetch the full Wikivoyage article and just *cap it away*.
S71 tested: **does feeding Bonsai the facts it lacks kill the confab — and does a 1-bit model *use*
provided context faithfully?**

## What was built (host-side)

- **`fetch_context.py`** — re-fetches each of the SAME 10 S70 anchors' Wikivoyage article **by title**
  (`action=parse`, `redirects=1` — the app's `resolvedTitle` path; the anchor labels ARE the article
  titles, incl. district sub-pages like `Tokyo/Roppongi`), byte-ports `parseListings`/`cleanWikitext`
  from `WikivoyageFetcher.kt`, caches the full parse (`out/context_cache.json`), and builds the
  richness ladder. Holds the **place-set AND the picked stop-set fixed** so *data richness is the only
  variable* vs the S70 read.
  - **L1** = the same picked stops, each with its listing **description** appended (the field we strip
    to a bare name), sentence-capped ~500 chars (the app's 160 cap severs the Kaaba's material fact at
    char 152 — it's an *eatery-line* cap, never applied to stops). 85% of stops matched a description
    (6/40 MISS = town/area names with no See-listing). → `out/prompts_L1.json`
  - **L2** = L1 + the article's **Understand** prose, capped 600 (the app's `MAX_UNDERSTAND_CHARS`),
    with structural parse-residue stripped (image-caption `thumb|300px|…` + `===Heading===`). →
    `out/prompts_L2.json`
- Each level run through the **byte-identical locked v4 scaffold** (`tune_opener.py`, best-of-5, temp
  0.5). Only metric/gate helpers touched (not the scaffold the model sees).

## The result

### L1 — info-sufficiency via structured descriptions CLOSES the confab, used faithfully

- **Marquee (Kaaba):** v4 said *"the red sandstone glowing."* L1, fed *"Covered in black cloth, circled
  seven times… direction of prayer,"* corrected it in **5/5** candidates — and lifted the seven-times /
  direction-of-prayer facts straight from the description. Zero sandstone.
- **Broad, not a one-off:** Rome grounds Hadrian's mausoleum + the "not the Pope's" nuance; Washington
  renders Lincoln drafting the Emancipation Proclamation; Andorra uses the glass spire + 70 °C spring +
  painted-pipes installation + *black rice at L'arroseria*; Berkeley the narrow-gauge steam train; Igls
  the *Verona flint arrowheads*. **All verified against the fed descriptions** — used, not confabulated.
- **Cost side neutral-to-BETTER:** Mecca leak-rate 3/5 → **0/5**, Tokyo 2/5 → **0/5** (grounding
  *removed* confab-driven language guesses). Termination fully intact (10/10 clean picks). The no-name
  rail held even where a fed description names the town (Masjid al-Haram's says "Mecca" twice → 0 leaks;
  Berkeley's data literally contains *"a kite flying Mecca"* + *The Kite Runner* → the model wrote *"a
  kite… just like the one in the film"*, copying neither).
- **Reproduced** on a fresh sample (`read_L1b.md`, with the corrected leak-check): **10/10 clean picks.**

### L2 — free prose is the WRONG kind of "more" (the boundary)

- **Almost no faithful gain over L1** — every win is still the L1 per-listing description; the Understand
  prose rarely surfaces as a specific fact, and when it does it's vague ("parliament building") or drives
  **new confab**: Mecca invented **fake signage** (*a plaque read "Haramain — History of the Sacred"* — the
  S68 "a sign that said…" reflex, re-fired by the richer context); Rome's stone bridge got *"iron beams."*
- **Cost rose:** leak-rate up in **7/10** places (+ a new **language-leak** class — "Italian"/"Japanese"
  from the culture prose). Best-of-5 still rescued 9/10, but the clean-pick margin shrank (Soltau 2/5).
- **Rail robustness datapoint:** Andorra held **0/5 leaky despite "Europe's highest capital" in context.**
- **Answer to open-decision #2 (structured vs prose): structured wins at 1-bit.** The model uses
  *structured facts* faithfully but does worse with *unstructured prose* — it can't reliably tell "context
  to know" from "text to echo" (consistent with degraded instruction-following). No reason to climb L3/L4.

## THE answer + the leaks-vs-clues correction

**Info-sufficiency via structured listing descriptions closes the opener's last real weakness → firmer
572 MB bundle "go."** Breakpoint-map datapoint: *at 1-bit, prose survives, faithful use of provided
**structured** facts survives, faithful use of provided **prose** does not.* Track-B data-layer spec:
**feed listing descriptions, not raw article prose**; flavour B (on-demand retrieval, now gated open by
L1) should return **structured facts, not prose chunks**.

**Mid-session correction (banked, [[feedback-answer-leak-definition]]) — I conflated leaks with clues
twice:** the ONLY leak is the model **bare-naming the specific place/country in its own voice**.
Famous landmarks (Kaaba, St Peter's) are **clues, not leaks** — players lack perfect recall. Naming a
given stop/venue whose name embeds the answer ("Igls", "Roppongi Hills", "Algiers Courthouse") is
**accepted and unpreventable** — the model can't know an obscure given name is the sensitive town.
Strip clues to be "safe" → **prose mush**, the real enemy. Goal: spark curiosity + make the player
think a bit; neither trivial nor impossible. → **Encoded in the leak-check** (`leak_check` now strips
*all* given stop/venue names, not just multi-word, before scanning for a bare answer-name; Igls
reclassified 5/5 → 0/5). True remaining leaks = only globally-famous names (Tokyo/Rome) in a couple of
non-picked candidates.

## The two product metrics (user reframe — necessary ≠ the verdict)

1. **Readability** — L1 improved the *body* (grounded specifics read better than v4's generic atmosphere).
   Two frame drags remain, both **scaffold-caused and fixable**: (a) endings are homogeneous ("Home." /
   "I head home." / "I'll be home soon.") because the v4 SYSTEM+TASK *mandate* "one short line as you head
   home"; (b) an **opener-echo** reflex (Mecca L1 repeats its opening line verbatim as the closer).
2. **Guessability (country → place)** — S71 did not directly measure this; it needs the **guesser-eval**
   ([[project-guesser-eval-loop]], explicit-only). Human-proxy read: country is almost always gettable;
   place is the variable, dominated by (i) whether the place has a famous landmark (uncontrollable) and
   (ii) the town-name-as-a-stop data artifact (**data-layer fix** — the bigger lever than any prose
   change). L1's added specifics push places toward the *reasoning-clue* band, which is the target.

## Forward lever captured

**Live facts** ([[project-live-facts-lever]]): since 1-bit uses in-context facts faithfully, feed *live*
real facts — the **date/weekday** (fixes the S68 weekday-bleed) and **live-fetched weather** (replaces
confabulated weather, extends the S58 climate axis). Same mechanism as the L1 win; Track-B/data-layer.

## Decision → the model question is NOT settled; on-device is the gate

The opener is **one of three generation surfaces** (opener/clue/verdict) and everything so far is
**host-side on a Mac**. A real E2B→Bonsai swap needs: clue pipeline + verdict voice on Bonsai, and —
the gating unknown — **does 572 MB Q1_0 run acceptably on-device** (runtime swap LiteRT-LM → mainline
llama.cpp). Anything else is wasted time until that's known. **Plan: S72 plan the on-device bring-up →
S73 build it (emulator then real device) → S74 test → decide** (rebuild the pipeline around Bonsai, or
re-orient and write the investigation up — a genuine no-go is a valid breakpoint-map deliverable).
See [`on-device-bring-up`](../../plans/on-device-bring-up.md) for the S72 seed (device map + setup how +
pass criteria) from this session's current research.

## Artefacts

`~/StudioProjects/quant-spike/`: `fetch_context.py` (new) · `tune_opener.py` (leak-check corrected;
scaffold byte-identical v4) · `out/prompts_L1.json` `out/prompts_L2.json` · `out/context_cache.json`
(full parse, no re-fetch needed for L3/L4) · `out/read_L1.md` `out/read_L1b.md` `out/read_L2.md` ·
baseline `out/read_tuned_v4.md`.
