---
name: project-bonsai-tool-use-capability
description: "S78 probe — Bonsai CAN drive a retrieval loop via its native tool-call format (never a hand-rolled one), it never emits the opening <tool_call> tag, and zero-retrieval fails outright so the model is narrator-never-source"
metadata: 
  node_type: memory
  type: project
  originSessionId: 2be5a8af-ba08-402d-8d21-627a18b2bef5
  modified: 2026-08-06T14:52:41.015Z
---

S78 host-side probe (10 fresh anchors, [[feedback-fresh-anchors-each-pass]]), two mechanisms × three
levels, answering the gate in `docs/plans/agentic-retrieval-pcc.md`.

**Native tool-calling (T) works; a hand-rolled ReAct text protocol (R) does not.**
L0 format 40/40 right category both · L2 decide+pick **R 23/40 vs T 36/40** · L3 multi-hop **R term 2/10
with 8/10 runaway vs T term 18/20, covered 18/20, in exactly 2 hops**. R selects `activities` **0/30** and
re-asks the same category six times ignoring the answer just served; when it declines to ask it fabricates
wrongly (Dayton → a restaurant "in Chicago"). **Faithful use of served facts survives the loop** — S71-L1
holds in an agentic setting, which Test 1 had not shown (it tested narration, not tool-use).

**Bonsai NEVER emits the opening `<tool_call>` tag** (40/40; payload otherwise perfect), plus an
arguments-only variant that drops `"name"` and sometimes stacks two calls per turn. **A strict
OpenAI-style client silently drops 100% of its calls; a lenient one recovers 100%** ⇒ any model-driven
path must own its parser. Watch for this in any tool-use work with small/quantized models — and note an
unserviced request is indistinguishable from a runaway from the outside (my own scorer bug here moved the
L3 number 7/10 → 18/20).

**Bound the loop by the MENU, not a hop counter** (user): the pool is already closed (fixed enum, model
never sees the target), so **each category askable once** is self-terminating — the runaways were re-asks
of already-served categories.

**It cannot tell a GAP from a FACT — "look it up if you don't know" does not transfer at this scale.**
The abstention probe: **it ALWAYS asks (139/140)**, including for things nothing could answer — the ask is
triggered by the *tool's presence*, not by detected ignorance. Served the irrelevant thing it asked for
(n=30): **invents API surface that doesn't exist 10/30** (`{"category":"facts"}`, `"buildings"`,
`"people"` — it signals "I need something else" by hallucinating an endpoint, incl. a leak warning shot,
`{"category":"person","name":"José Manuel Belgrano"}`, a self-formulated query carrying an entity name),
**fabricates ~11/30** ("The Old School House in Portsmouth, *Massachusetts*"; "the person standing next to
you was called *John*"), **abstains only 3/30**. The two it got right were both *in the served text*.
⇒ **Enforce the enum in code, and never answer an unserviceable request with silence — return an explicit
"not available"** (silence is what it fills with "John").

**Retrieval must return STRUCTURED FACTS, not labels.** The names-only rung (real venue names, no
descriptions) is much better than pure recall — no relocated landmarks — but it **invents the attributes it
can't recall** and **writes around names it knows nothing about** (Dayton 0/6: "the old factory", "the
building with the red sign"). Ladder: nothing (fails) → names-only (half) → names + descriptions
(faithful, the locked design) → + raw prose (worse, S71-L2).

**Zero retrieval FAILS at 1-bit** (the pure-recall floor): 6/20 named nothing; where it names it is wrong
(Xi'an → Great Wall + Temple of Heaven + Forbidden City, all in **Beijing**; Igls → Lauterbrunnen, in
**Switzerland**); 1/20 genuine local hit, and only for a globally famous anchor; **7/20 leaked the town
name despite an explicit rail** — which measures the leak-explosion previously rejected a priori.
⇒ **retrieval is load-bearing, not an accuracy upgrade: the model is the NARRATOR, never the SOURCE.**

**Three regimes:** zero-retrieval **fails** · model-directed over a **closed menu works** (needs *no* place
knowledge — only that it is somewhere, what kinds of things a place has, how to ask, how to use the answer)
· open-agentic is **ruled out by the leak invariant, not by capability**. The ceiling on "agentic" is
designed in, not a model limit.

**Design conclusion — the A/B fork partly dissolves:** the multi-source layer must exist and be
category-addressed either way ⇒ build it as `get(category, anchor)`, B calls it in fixed order, A lets the
model call it, so the choice stays reversible (a narrator change, not a data-layer rebuild). Cost
correction: a hop is ~36 generated + ~68 prefill tokens with **KV-cache reuse across turns**, not another
full generation.

Related: [[project-extreme-quant-model-options]] · [[project-clue-task-framing-steers-confab]] ·
[[feedback-answer-leak-definition]] · [[project-1bit-vivid-detail-hijack]]

## Detail carried in the index (moved here S82)

Bonsai CAN drive a retrieval loop via its NATIVE tool-call format (L2 36/40, L3 18/20 terminating in 2 hops) but **never emits the opening `<tool_call>` tag** (40/40 — a strict OpenAI-style client drops 100% of its calls); a hand-rolled ReAct protocol fails outright. **It cannot tell a gap from a fact**: always asks (139/140) even for the unanswerable, invents out-of-enum categories 10/30, fabricates ~11/30, abstains 3/30 ⇒ enforce the enum, never answer with silence. **Zero retrieval fails and names-only half-works ⇒ retrieval is load-bearing and must return structured facts, not labels — the model is the narrator, never the source.** Design: build the layer `get(category, anchor)` so A-vs-B stays a narrator change.
