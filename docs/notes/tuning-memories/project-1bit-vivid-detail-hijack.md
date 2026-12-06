---
name: project-1bit-vivid-detail-hijack
description: 1-bit Bonsai latches onto the most vivid detail in fed prose and confabulates a whole picture around it → lead the feed with distinctive sections
metadata: 
  node_type: memory
  type: project
  originSessionId: d5255be7-11da-4e17-8b79-aee494515d2e
---

S76 (Test 1, clue-generation read on Bonsai-4B-Q1_0): when fed a chunk of region/country prose, 1-bit
Bonsai **over-weights the single most vivid/concrete detail** and builds the whole clue around it, dropping
the more abstract but genuinely-narrowing facts. Marquee case: the **California** region clue confabulated
an *alpine / thin-air / snowmelt* picture off one stray "Emerald Bay, Lake Tahoe" image caption — and
dropped the actual narrowing content (Spanish missions, immigrant food diversity, huge agriculture) that
sat as more abstract prose. Result would misdirect a guesser toward Colorado/Switzerland, not California.

**Fix (proven same session): lead the fed context with the DISTINCTIVE/narrowing sections** (Eat / Climate
/ Talk before Understand) so an unrepresentative vivid caption can't anchor the picture. Reordering the
same facts fixed California with no other change.

**Why it matters:** clue quality at this tier is a **data-fetch/curation lever, not a prompt lever** (as
the re-base plan predicted). It also cuts *for* the "richer/better data" steer — cleaner/better-ordered
data directly improved the clue, and the model uses rich fed context faithfully → **on-demand/agentic
retrieval is genuinely viable on Bonsai** (it wasn't on E2B). Sibling of the S71 recall-vs-fed finding
([[project-extreme-quant-model-options]]): 1-bit narrates *fed* facts faithfully but is fragile to *which*
fed detail dominates. See [[project-clue-task-framing-steers-confab]] (the paired S76 finding).

**S76 refinement — the data-side rules that fell out of it:**
- **PRIMACY EFFECT:** whichever fed SECTION leads dominates the model's attention. Lead with the
  distinctive sections (**eat-first**: food/cuisine) → distinctive facts surface (buffalo wings, döner,
  gumbo); lead with a long generic Understand → the clue goes dry (USA). Kept eat-first.
- **`alt=` strip, KEEP captions.** File-caption *text* is the concrete gold (buffalo wings, Duden/Zuse
  statues, "wetsuits invented in Santa Cruz"); blanket-dropping `[[File:…]]` throws it out. The junk is the
  `alt=` accessibility text (1-bit misread "alt=Surfers on the water" as a cuisine). Strip only `alt=`.
  Live in `fetch_context.clean_wikitext`; the app mirrors the gap → Track-B fix.
- **Name-strip on PROSE is fragile → region tier wants DISCRETE facts.** Stripping a compound answer-name
  ("California cuisine") from prose leaves a run-on 1-bit welds into a false fact ("Wetsuits cuisine").
  Every prose fix regressed or dulled other places (sentence-drop nuked USA/Germany gold; source-order
  dulled long-Understand places) → California is the **accepted casualty and the poster child for: region
  tier wants discrete facts from a REAL structured source, not name-stripped prose** (the multi-source
  data direction — no hardcoding, [[feedback-ai-driven-choices]]). **Accepted leaks over mush** (user):
  town embedded-names like "Great Algiers Fire" stay (real clue, don't mangle).

## Detail carried in the index (moved here S82)

S76: Bonsai over-weights the most vivid fed detail (California→a stray Lake-Tahoe caption→whole-state alpine confab, dropped the real facts) → LEAD the feed with distinctive sections; clue quality is a data-curation lever, and it makes agentic/on-demand retrieval viable on Bonsai.
