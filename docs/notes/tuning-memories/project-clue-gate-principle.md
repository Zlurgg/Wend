---
name: project-clue-gate-principle
description: "When to model-gate a generation step vs let it through — gate on data-in-hand or rock-solid recall, never sparse recall; narrate-from-retrieval, not judge-from-recall."
metadata: 
  node_type: memory
  type: project
  originSessionId: 42a0012e-47a5-41d1-bba8-05577d87922d
---

A model viability gate (asking the model yes/no whether to generate) is reliable **only when the
model judges from data you've put in front of it, or from rock-solid world-knowledge**. It backfires
when it must judge from **sparse/unreliable recall**.

Surfaced S37 (clue lenses). Three gates behaved differently:
- **FORAGER / ARCHITECT** gate "is there food / a building in [reserve list]?" → judges from
  **data-in-hand** (the reserve is shown to the gate) → reliable. Kept.
- **LINGUIST** gate "is the written language here non-English?" → **recall, but rock-solid** (the
  model knows national languages cold) → fired exactly the right places. Kept.
- **TRANSIT** gate "is there distinctive transit here?" → **sparse recall** (the model knows
  "France speaks French" far better than "Lyon has a funicular") → it gated OUT the wins (said 'no'
  for Sydney ferry / NOLA streetcar). Backfired → **ungated**.

The fix when a gate judges from sparse recall: **don't gate — let it through and narrate from the
retrieved data**, with an honest-out so it doesn't invent. TRANSIT became data-fired: it fires
wherever the fetched Wikivoyage "Get around" section exists and the model names the distinctive mode
*from that prose* (vaporetto/streetcar/launch), not from memory. The model is reliable at
**narrating from retrieval**, unreliable at **judging from recall** — design the gate accordingly.

General test before adding a gate: *can the model answer this from the data I'm handing it, or from
something it knows as solidly as a national language?* If yes → gate. If it needs niche per-entity
recall → skip the gate, let it through, ground the generation in retrieved data. Aligns with
[[feedback-ai-driven-choices]] (the model makes semantic calls from real data, not hardcoded facts)
and constrained-RAG (#2). See also [[project-transit-confabulates-e2b]], [[feedback-good-clue-not-no-defects]].

## Detail carried in the index (moved here S82)

model-gate a generation step only when it judges from data-in-hand or rock-solid recall (national language); for sparse per-entity recall (which iconic transit per place) DON'T gate — let it through, narrate from retrieved data + honest-out. Narrate-from-retrieval, not judge-from-recall.
