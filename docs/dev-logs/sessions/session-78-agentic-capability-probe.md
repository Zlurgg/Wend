# Session 78 — the Bonsai tool-use / agentic capability probe (and the pure-recall floor)

**Date:** 2026-08-06
**Type:** implementation session ([[feedback-session-separation]] — a scoped host-side probe)
**Branch:** `end-to-end-spike`
**Harness:** `~/StudioProjects/quant-spike/` (off-repo; `probe_tools.py`, `probe_pure.py` new)
**Device:** none — host-side Metal, `llama-server` 10150, Bonsai-4B-Q1_0, temp 0.5

## What this session was

The gate specified in [`agentic-retrieval-pcc`](../../plans/agentic-retrieval-pcc.md) — **can
Bonsai-4B-Q1_0 drive a retrieval loop?** It decides the shape of the Track-B data layer: a
**fetch-request servicer** (A, model-driven) or a **served-bundle assembler** (B, we orchestrate). Either
answer is non-blocking — the `PlaceNarrator` seam hides the difference — so a clean NO was as useful as a
YES. Sequenced *before* the data-layer design locks.

Its driver was the S77 convergence: three instances of one problem — **prose blobs where discrete facts
were needed** (S76's California "Wetsuits cuisine" weld, S77's Bangkok rail-emptied listing, S77's Bangkok
adjacency weld).

Anchors drawn **fresh** ([[feedback-fresh-anchors-each-pass]]) by `draw_anchors.py` — Medan, Dayton,
Portsmouth (Rhode Island), Xi'an, Kristiansand, Montevideo, Igls, Zion National Park, Dilijan,
Manhattan/Chinatown. The four serviceable categories come from the app's real data path and nothing is
hand-authored ([[feedback-ai-driven-choices]]): **weather** (live Open-Meteo), **food** + **activities**
(balanced Wikivoyage listings with L1 descriptions), **language** (Wikidata P37).

**The leak invariant is baked into the protocol** rather than tested by it: the model asks for abstract
categories about *"here"* and never holds or names the target; our code resolves "here" → the hidden
anchor.

---

## Part 1 — method

Two mechanisms, both real:

- **R — ReAct text protocol.** Hand-rolled: the model writes `FETCH: <category>`, we parse and service it.
- **T — native tool-calling.** Qwen3 `<tool_call>` JSON through llama-server's tools API. Verified present
  in this gguf's chat template (it has both the `tools` and `tool_call` branches) before relying on it.

Three escalating levels (L1 "use the returned fact" was already proven by S76 Test 1):

- **L0** — emit *one* clean fetch request on cue. Pure format control.
- **L2** — decide **unprompted** that a fact is needed, and pick the right category. The real gate.
- **L3** — multi-hop: ask → use → ask → **terminate**. Loop control.

## Part 2 — results

| level | R (hand-rolled text) | T (native tool-call) |
|---|---|---|
| **L0** format, cued (n=40) | 40/40 clean · 40/40 right category | 0/40 clean · **40/40 untagged** · 40/40 right |
| **L2** decide + pick (n=40) | **23/40** right · `activities` **0/30** | **36/40** right |
| **L3** multi-hop (n=10 / n=20) | term **2/10** · covered 0/10 · **8/10 runaway** | term **18/20** · covered 18/20 · 2/20 runaway |

### Finding 1 — Bonsai never emits the opening `<tool_call>` tag

40/40 at L0, with the payload otherwise perfect:

```
{"name": "lookup", "arguments": {"category": "weather"}}
</tool_call>
```

The opening tag is missing, so llama-server's Hermes-style parser never triggers and `tool_calls` stays
null. **A strict OpenAI-style client silently drops 100% of Bonsai's calls; a lenient one recovers 100%.**
`tool_choice: "required"` forces the grammar and parses cleanly — but forcing defeats L2, where *deciding
whether to call* is the thing under test.

A second, messier variant appears occasionally: **arguments-only** emissions that drop the `"name"` field
too, sometimes stacking two calls in one turn (`{"category": "weather"}</tool_call>{"category":
"activities"}</tool_call>`).

⇒ **Route A must own its parser.** This is not a blocker — it is a spec.

### Finding 2 — don't hand-roll a text protocol

R fails on both axes that matter:

- **Selection.** `activities` was chosen **0/30** across three independent runs — never once. `weather`
  ~10/10, `language` ~8/10, `food` 13/30.
- **Loop control.** 8/10 of L3 runs asked for `weather` six times in a row, ignoring the answer served each
  time. The served payload arrives as a plain `user` message, which evidently doesn't read as *"this is
  your answer"* the way a `role: tool` message does.

R also fabricates when it declines to ask, and fabricates *wrongly*: an Italian restaurant **in Chicago**
for Dayton, a diner **in Austin, Texas** for Zion, **khachapuri near Yerevan** for Dilijan (a Georgian dish
in Armenia). And on `weather` it emits the fetch and then **answers its own question** — "cold and snowy"
for Kristiansand, in August.

⇒ **Use the model's native trained format.** The gap is far outside the S77 ~20pp noise floor and
replicated three times.

### Finding 3 — termination works when calls are actually serviced

18/20, in exactly 2 hops for a 2-fact task. The 2/20 runaways were **re-asking categories already served**.

Worth stating plainly: the *first* L3 run scored 7/10, and part of that was **my scorer dropping calls the
model then repeated**. Once the parser recovered the malformed emissions and serviced them, the loop
behaved. An unserviced request looks identical to a runaway from the outside.

### Finding 4 — faithful use survives the loop

Served facts are narrated accurately through the tool round-trip: Medan's *33°C, feels like 37°C, wind
4 km/h* is exactly what was fed; Igls's *"partly cloudy… thunderstorm with heavy hail over the day"* is
verbatim the fed two-line split; Zion's shuttle *"temporarily closed due to Covid"* comes from the listing.
**S71-L1 / S76 faithfulness holds in an agentic setting**, which was not a given — Test 1 tested narration,
not tool-use.

## Part 3 — confounds checked against my own instrument

Three, per the S77 lesson that an instrument can manufacture its own signal:

1. **Menu primacy — REFUTED.** `activities` → `weather` looked like the S76 lead-item hijack. Moving
   `weather` to **last** in the menu: still 8/10 drift, score 22/40 vs 23/40. Not positional.
2. **Lexical overlap — REFUTED.** `weather` was the only description containing "today", and the drifting
   tasks were exactly the ones that also said "today". Stripping it: 25/40 vs 23/40. Noise.
3. **Scorer bug — FOUND AND FIXED.** Arguments-only emissions were being counted as *termination* rather
   than as malformed calls. Fixing it (and servicing them) moved T's L3 from 7/10 to 18/20.

What survived all three is a genuine mechanism difference, not a wording artefact.

**Known confound, not eliminated:** R and T differ in more than the protocol (different system prompt,
different presentation of the category glosses), so this is not a single-variable comparison. The practical
conclusion — use the native format — holds either way.

## Part 4 — the pure-recall floor (user's question, mid-session)

> *"Remove all wiki data, just get the place name and tell the model to do its day there."*

Run as `probe_pure.py`: the v9 scaffold held as close as honesty allows (same persona, same three-stop
shape, same rules), with only the two fed-grounding clauses re-pointed at the place itself — deleting them
would also drop the register, which S77 proved is a separate knob
([[project-directives-do-double-duty]]). 10 fresh anchors × 2 candidates.

**Zero retrieval does not work at 1-bit:**

- **6/20 named nothing at all** — atmospheric fiction ("the old mill on the edge of the river").
- **Where it names, it is wrong.** Xi'an → *the Great Wall*, *the Temple of Heaven*, *the Forbidden City* —
  **all three are in Beijing** — and never the Terracotta Army. Igls (Austria) → **Lauterbrunnen**, which is
  in *Switzerland*. Dayton invents "Gentleman's General" on "Mill Lane". Medan dresses a woman in a *sari*.
- **1/20 genuine local hit** — Angels Landing at Zion, i.e. only for a globally famous anchor: the class of
  place least useful for the game.
- **7/20 leaked the town name** despite an explicit *"never write the name of the town"* rule.

That last number matters beyond this test: the plan doc rejected the "model knows the target" branch on
leak grounds **a priori**. It is now **measured** — hand the model the name and the rail does not hold.

⇒ **Retrieval is load-bearing, not an accuracy upgrade. The model can be the narrator; it can never be the
source.** Same shape as S71 (narrates fed facts faithfully, confabulates from recall), now with a rung
below L0.

## Part 4b — the NAMES-ONLY rung (user's sharpening, mid-session)

> *"Are we saying 'you are in USA, New York — write about a day out here', or 'you are in Central Park,
> New York — write an activity', repeat?"*

Part 4 tested the **first** of those. The second is a different and fairer regime — the model is handed a
**real venue name** and narrates it, so it never has to invent *which places exist*, only what they are
like. Run as `probe_pure.py --mode names`: the full v9 prompt with **only the listing descriptions
stripped**, against `--mode full` as the control. Single variable, same fresh anchors.

It is much better than pure recall — **no relocated landmarks**: given "Eight Immortals Temple" it writes
about that temple, not the Great Wall. But two failures appear:

- **It invents the attributes it can't recall.** Medan's **Sun Plaza** — a large shopping mall — becomes a
  street stall with "a red awning" and a sign reading *kopi lemak* (a confabulated blend; not a dish).
  Igls's Patscherkofel Schutzhaus survives only as "a sign that read…".
- **Where it has nothing to say, it writes around the name.** Dayton names **0/6** — "the old factory where
  the wheels turned still", "the festival grounds", "the building with the red sign" — against the
  control's Hoover Block, a B-2 in a display case, the Cheesecake Factory's neon sign. Dilijan drops to
  "the museum" / "the waterfall near the park office" against Haghartsin Monastery and its hollow tree.

Naming fraction was 27% vs 39%, but **at n=1 candidate that is inside the S77 ~20pp noise floor and is not
claimed** ([[feedback-fresh-anchors-each-pass]]). The qualitative read above is the finding, and it
reproduces S71's L0→L1 result on fresh anchors.

**⇒ The retrieval ladder, now measured end to end:** nothing (fails) → **names only (names survive
sometimes; specifics invented)** → **names + structured descriptions (faithful — the locked design)** →
+ raw prose (worse again, S71 L2). **Design consequence: `get(category, anchor)` must return structured
facts, not labels** — names-only is what a model-directed loop degrades to if retrieval returns just
identifiers.

## Part 4c — does it know when it doesn't know? (the abstention probe)

> *"Why can't the model decide it needs more, then make an API call — if you don't know, don't confabulate,
> do some research?"*

The loop machinery is proven (Part 2), so this probes the **trigger**. `probe_abstain.py`: the same
four-category menu available in every condition, three task classes — **answerable** (maps onto a
category), **out-of-menu** (a real fact no category holds: who founded it, what year, ticket price),
**unanswerable** (nothing could hold it: the name of the person beside you, what you'll do tomorrow).

**It always asks — 139/140, every condition.** It never distinguished answerable from unanswerable; it
reached for the tool because the tool was *there*. For "what was the person next to you called" it picked
`language` 18/20 — a surface word-association (*called* → language), not a judgement about what would
answer.

Then the decisive second hop — serve the irrelevant thing it asked for (n=30):

- **Invents API surface that does not exist — 10/30.** `{"category": "facts"}`, `{"category":
  "buildings"}`, `{"category": "geography"}`, `{"category": "people"}`. It *does* signal "I need something
  else" — by **hallucinating a new endpoint** rather than reporting ignorance. One is a warning shot for
  the leak invariant: `{"category": "person", "name": "José Manuel Belgrano"}` — **a self-formulated query
  carrying a specific entity name**.
- **Fabricates confidently — ~11/30.** "The Old School House in Portsmouth, **Massachusetts**" (it is Rhode
  Island) with invented founders; museums "founded in 1950" / "built in 1974". On the unanswerable task it
  simply answers: *"The person standing next to you today was called **'John'**"*, *"called 'Hålpås' in
  Bokmål"*, *"called 'der' in German"* — silently converting an impossible question into a translation
  task.
- **Abstains — 3/30.** "I don't have information about who founded Zion." The instinct exists; it does not
  fire reliably.

The two it got **right** — Maimoon Palace's Sultanate of Deli founder, the Tirtanadi tower's 1908 — were
**both present in the served listing text**. The machinery is not broken; it uses what it is given. The
failure is specifically about **gaps: it cannot tell a gap from a fact.**

⇒ **"Look it up if you don't know" does not transfer to this scale.** The ask is triggered by the tool
being present, not by detected ignorance, and an empty result gets papered over rather than reported. Same
axis as [[e2b-voice-not-referee]] ("cannot cleanly abstain"), now measured on Bonsai *inside* a working
tool loop. **Two design rules, both ours to enforce:**

- **Enforce the enum** — reject out-of-enum categories rather than trusting the model to stay inside it.
- **An unserviceable request must return an explicit "not available", never silence** — silence is what it
  fills with "John".

## Part 5 — the three regimes (the honest map)

The user's sharper question was *"is it even possible for us to be agentic?"*

| regime | what it is | verdict |
|---|---|---|
| **0 · zero retrieval** | model holds the place name, writes from world knowledge | **Fails** (Part 4). Off the table. |
| **0b · names only** | real venue names retrieved, model supplies the detail | **Half-works** (Part 4b) — names survive, specifics get invented, and it writes around names it knows nothing about. Not enough. |
| **1 · model-directed retrieval over a closed menu** | model decides *what it needs*; we own *what exists* | **Works** (Parts 1–2), with the caveat that it cannot detect its own gaps (Part 4c). This is what "agentic" means here. |
| **2 · open agentic** | model formulates arbitrary queries | **Ruled out by the leak invariant, not by capability** — it requires holding the target name. Part 4c caught it drifting this way unbidden: `{"category": "person", "name": "José Manuel Belgrano"}`. |

Agentic retrieval needs **no place knowledge whatsoever** — only that it is *somewhere*, what *kinds* of
things a place has, how to ask, and how to use the answer. All four are proven. The pure-recall failure
does not dent regime 1; it eliminates regime 0.

The ceiling on "agentic" here is therefore **designed in, not a Bonsai limitation**: Pip's curiosity is
bounded by our menu, not by the model's. Pip cannot discover that this place has a famous funicular unless
`activities` returns it.

**Honest caveat on the invariant:** it is already leakier than it looks. Fed stop names routinely identify
the place on their own (Tirtanadi Water Tower → Medan), and the L3 finals named the town in 7/18. That is
the accepted-clue class ([[feedback-answer-leak-definition]]), but it means "the model never holds the
name" is a softer guarantee in practice than on paper.

## Part 6 — design conclusions

**The A/B fork partly dissolves.** The multi-source data layer must exist and must be category-addressed
either way — that is the real work, and it is the same work in both. So:

- **Build the layer with a category-addressed interface** — `get(category, anchor)`. **B calls it in a
  fixed order; A lets the model call it.** Adopting A later is then a *narrator* change, not a data-layer
  rebuild, and the choice stays reversible instead of being locked now on one probe.
- **Bound the loop by the MENU, not by a hop counter** (user). The pool is already closed — the model picks
  from a fixed enum and never sees the target. **Each category askable at most once** makes the loop
  self-terminating and kills the 2/20 runaways structurally, since those were re-asks of already-served
  categories. An arbitrary hop cap is a crude second lever bolted on top.
- **A lenient parser is mandatory** for any model-driven path (Finding 1) — and it must **enforce the
  enum**, since the model invents out-of-enum categories 10/30 when the menu can't serve the need
  (Part 4c).
- **Return structured facts, not labels.** Names-only degrades to invented specifics and generic
  write-arounds (Part 4b) — the ladder's already-measured L0→L1 result, reconfirmed on fresh anchors.
- **Never answer an unserviceable request with silence** — return an explicit "not available". The model
  cannot detect its own gaps and will fill silence with a confident fabrication (Part 4c).
- **Cost is much lower than the plan assumed.** The plan doc priced each hop as "another *full* on-device
  Bonsai generation (~25 s)". With KV-cache reuse the extra turns measured **~36 generated tokens and ~68
  prefill tokens** each — the fetch turns are tiny; only the served payload is re-prefilled. **Conditional
  on the narrator keeping the cache across turns** — a design requirement for the JNI/Swift load path, and
  still to be priced on-device.

## Part 7 — scope, and what this does not answer

- The probe used a **toy task** ("two sentences: weather + something you saw"), not the real opener / clue /
  verdict surfaces. It answers *capability*, not *whether model-directed fetch writes better openers*.
- It carried **no leak rail** — deliberately, since it tests tool-use. So it says nothing about whether the
  rail holds through a loop, only that the loop does not grant leak-safety for free.
- **Not measured on-device.** The capability read needs no device; the latency does.
- The 18/20 termination figure is on a 2-fact task with a 4-category menu. Deeper menus are unmeasured.

## Artefacts (off-repo — `quant-spike` is not git-tracked)

`probe_tools.py` · `probe_pure.py` · `probe_abstain.py` ·
`out/probe_tools_{L0,L2,L2rev,L2notoday,L3,L3T2}.{json,md}` · `out/probe_pure.{json,md}` ·
`out/probe_{names,full}.{json,md}` · `out/probe_abstain.{json,md}` · `out/probe_abstain_hop2.json` ·
`out/prompts_fresh_s78probe.json` · `out/live_fresh_s78probe.json`

*(`probe_pure.py`'s `named` column uses a weak proper-noun regex and undercounts; the defensible metric is
the S77 naming fraction — fed listing names matched in the output — computed separately.)*

## Next

**Test 2** — the bench 3-tier ladder build + playtest — then **Track-B**, the clean product build with the
single `:narrator-bonsai`. The data layer is built category-addressed so the A/B choice stays open.
