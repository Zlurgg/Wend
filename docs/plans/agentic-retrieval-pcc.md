# Model-driven (agentic) retrieval — a PCC-tier architecture concept + an E2B breakpoint probe

> **Parked S58 (2026-07-15), during the climate-axis session.** A reframing the user raised and asked
> to park into the planning docs rather than act on now. It is **not** a bench change and **not** on the
> critical path (climate → map-pin/playtest → planning → Track-B). This doc captures the idea whole so
> the **planning session** (and the PCC-era build) can pick it up cold. Read alongside
> [`track-b-clean-build.md`](track-b-clean-build.md) (the tier-split spine this slots into) and
> [`wend-product-vision.md`](wend-product-vision.md).

## S76 reframe — this is now a BONSAI question, with its own gate (read first)

Three struts of the E2B analysis below shifted under Bonsai + the S75 architecture change; the net is
that model-driven retrieval is **back on the table as a real (not merely PCC-later) option, gated by a
cheap probe**. (Trigger: the user's S76 steer — *not* against new/deeper/on-demand data; use the model's
upper capacity — plus the Test-1 result that Bonsai narrates rich fed context faithfully.)

1. **The tier escape-hatch is GONE (S75).** This doc's spine is "E2B *served* now / bigger PCC model
   *self-fetch* later." But S75 collapsed the cross-platform fork: **one Bonsai/llama.cpp narrator serves
   both platforms, PCC off the critical path** ([[project-afm-gate-criterion]] superseded as the iOS plan).
   There is no "bigger PCC model later" to defer this to — **Bonsai IS the on-device model, so either
   Bonsai can drive the loop or nobody on-device does.** ⇒ the probe below is a **real go/no-go**, not the
   "document the breakpoint" nicety the E2B recommendation framed it as.
2. **The central "same well" objection is OVERTURNED by multi-source.** The doc's strongest skeptical
   point (§"Does it deliver…") — *"more context? No — same Wikivoyage article either way"* — held only
   because everything came from one article. The S76 direction breaks that: a **curated list of resources**
   (weather / cuisine / currency / language / activities, each its own source) means what the model pulls
   genuinely changes *what information exists in the prompt*, not just its timing. Under multi-source,
   model-driven fetch is **many wells, not one** — the doc's own best objection dissolves.
3. **The capability verdict can't be inherited — either direction.** The "reject on E2B" rests on
   [[e2b-voice-not-referee]] + FORM-control-only. Bonsai is different (4B, faithful narration *proven* in
   Test 1 [[project-clue-task-framing-steers-confab]]) — but Test 1 tested *narration*, not *tool-use /
   planning*, so we equally can't infer a yes from faithfulness. **Needs its own read.**

**Survives unchanged (model-agnostic invariants):** the **leak constraint** — the model queries abstract
*categories* ("weather *here*"), never names the target; our code resolves "here" → the hidden anchor
(the doc's only-viable branch, still correct); and the **two real costs** — each hop is *another* full
on-device Bonsai generation (~25 s on the GPU, possibly worse per-hop than E2B), and the loop makes the
pipeline **non-deterministic** (the guesser-eval + the place-matched A/B harness both assume a fixed
pipeline). A Test-1 argument *for us holding the reins*: 1-bit over-weights whatever vivid detail leads
the feed ([[project-1bit-vivid-detail-hijack]]) — if *we* assemble the bundle we can order it; if the
*model* fetches raw, that hijack risk returns unmanaged.

### The gate — the Bonsai tool-use capability probe (a scoped host-side session)

The E2B "one-hop breakpoint probe" (recommendation #3 below), re-aimed at Bonsai and escalated. Host-side,
llama.cpp — **no device needed for the capability read** (device only later to price the latency). Two
mechanisms: a cheap **ReAct text protocol** (model emits `FETCH: weather` → stop-token → we service it →
feed back → continue) and/or **native Qwen3 tool-calling** via `llama-server`'s tools API (Bonsai is
Qwen3-derived, so the chat template likely supports it). **Escalating levels:** (0) emit *one* clean fetch
request on cue — pure format control; (2) *decide unprompted* it needs a fact + pick the right category;
(3) multi-hop — ask → use → ask → **terminate** (loop control). [Level 1 "use the returned fact" is
effectively already proven by Test 1.] **Gate:** clean emission + sensible category choice + it terminates
→ (A) viable, design the agentic narrator behind the seam; fumbles level 0 or 2 → (A) answered *no*
on-device, **(B) multi-source-we-orchestrate stands** and the negative is a keeper breakpoint finding.
Sequence it **before the Track-B data-layer design locks** — it decides whether that layer is a
served-bundle assembler (B) or a fetch-request servicer (A); the `PlaceNarrator` seam hides the difference
either way, so either answer is non-blocking.

### S78 outcome — the gate is ANSWERED (probe run; see [`session-78`](../dev-logs/sessions/session-78-agentic-capability-probe.md))

Host-side, no device, 10 fresh anchors ([[feedback-fresh-anchors-each-pass]]), two mechanisms × three
levels. **Capability verdict: (A) is viable — via the model's NATIVE tool-call format with a lenient
parser.** Native tool-calling: L0 40/40 right category, L2 **36/40**, L3 **18/20 terminated in exactly 2
hops**, with served facts narrated faithfully through the round-trip (S71-L1 holds in an agentic setting).

Four things the probe pins down:

1. **Bonsai never emits the opening `<tool_call>` tag** (40/40) — payload otherwise perfect. A strict
   OpenAI-style client drops **100%** of its calls; a lenient one recovers 100%. There is also an
   arguments-only variant that drops `"name"` and sometimes stacks two calls in a turn. **Route A must own
   its parser** — a spec, not a blocker.
2. **Do not hand-roll a ReAct text protocol.** It fails at selection (`activities` **0/30**) and at loop
   control (**8/10** re-ask the same category, ignoring the answer just served), and fabricates wrongly
   when it declines to ask. Use the model's trained format.
3. **Bound the loop by the MENU, not a hop counter** (user, S78). The pool is already closed — the model
   picks from a fixed enum and never sees the target. **Each category askable at most once** is
   self-terminating and kills the 2/20 runaways structurally, since those were re-asks of served
   categories.
4. **The cost assumption below is wrong.** "Each hop is *another* full on-device generation (~25 s)"
   over-prices it: with KV-cache reuse the extra turns measured **~36 generated + ~68 prefill tokens**.
   Conditional on the narrator keeping the cache across turns — a load-path design requirement, still to
   be priced on-device.

**The leak fork is no longer a priori — it is measured.** A pure-recall run (place name only, zero
retrieval) **leaked the town name 7/20 despite an explicit rail**, confirming the "if the model knows the
target the leak risk explodes ⇒ reject this branch" call below. That run also settles the regime *below*
this doc's subject: **zero retrieval fails at 1-bit** (6/20 named nothing; Xi'an → the Great Wall + Temple
of Heaven + Forbidden City, all in **Beijing**; Igls → **Lauterbrunnen**, in Switzerland) ⇒ **retrieval is
load-bearing, not an accuracy upgrade — the model can be the narrator, never the source.**

**Design conclusion — the A/B fork partly dissolves.** The multi-source layer must exist and be
category-addressed either way; that is the same work in both. **Build it as `get(category, anchor)` — B
calls it in a fixed order, A lets the model call it** — so adopting A later is a *narrator* change, not a
data-layer rebuild, and the choice stays reversible rather than locked on one probe.

**Not answered:** the probe used a toy task, carried **no leak rail** (so it says nothing about whether a
rail holds through a loop), and was not measured on-device.

> Everything below is the **original S58 E2B analysis** — still valid as the reasoning history and for the
> model-agnostic parts (the leak fork, the latency/brittleness costs). Read it through the three shifts above.

## The idea

Today's architecture is **constrained RAG**: our code pre-fetches the Wikivoyage material, strips/steers
the place name out, and **stuffs a structured profile** into the prompt (country, language, stops,
eateries, get-around, and — as of S58 — climate). The model writes from what is placed in front of it.

The reframe: **let the model decide what and when to fetch.** We still fetch via our API calls and hold
the data exactly as now — we just don't hand it over up front. The model, mid-write, emits requests
("I want to know the weather here", "what's there to do here", "what do people eat here"); our code
services each against the (hidden) anchor and feeds the result back. Scaled up, the model is *pulling*
context at runtime rather than being *served* a fixed blob — the agentic / tool-use paradigm.

Philosophically it is the **same move** as the S58 "let the prompt/model do the load-bearing work"
steer ([[feedback-ai-driven-choices]]), extended one level: from *content-selection* (the model picks
which stops to foreground) to *retrieval-selection* (the model picks which facts even reach it).

## The load-bearing question: does the model know the place name?

This fork decides everything, because the entire game rests on the model never leaking where Pip went.

- **If the model knows the target** (has the place name to form its query) → the leak risk **explodes.**
  Today the model *cannot* leak the answer because it never holds it (we feed "somewhere in Canada,"
  never "Iqaluit"). The moment it holds "Iqaluit" to build a query, the whole game depends on it never
  saying the word. Strictly worse than today. **Reject this branch.**
- **If the model does NOT know the target** (it queries abstractly — "weather *here*", "food *here*" —
  and our code resolves "here" → the hidden anchor) → leak-safe, and genuinely Pip-like (*"I wonder what
  the weather's like"*). The model selects **categories**, never names the target. **This is the only
  viable branch** — lock it as the constraint.

So the honest shape of the concept is: **the model chooses which fields to pull for a hidden entity**,
not "the model decides what to research about a place it can name."

## Does it deliver the two hoped-for gains?

- **More context? No.** We fetch from the *same Wikivoyage article* either way — the ceiling on
  available information is identical. Agentic retrieval changes *when and which* facts reach the prompt,
  not *how many exist*. Same well, different bucket.
- **More expressive freedom? Plausibly — but via a subtler mechanism than "the model gets to choose."**
  The real lever is **on-demand fetch → a leaner prompt → less menu-walking.** Our biggest measured E2B
  reflex is structural list-walking ([[project-1b-reflex-pool]]): the model walks the menu *because the
  menu is sitting right there*. A prompt that starts near-empty and grows only what the model asked for
  might break that reflex and read more agent-driven. **Caveat:** that hypothesis is testable *far more
  cheaply* by simply feeding smaller menus — no agentic machinery required. Prove the lean-prompt effect
  first before paying for the loop.

## "Just hold the data and let the model fetch it — an extra layer, same fetch" — does it buy anything on E2B?

A narrower version of the reframe (raised S58): keep fetching exactly as now, but instead of stuffing
every channel, **hold them and serve each only when the model asks** — one extra layer between fetch and
prompt, no change to what we retrieve. Decompose what that layer could buy into two parts:

1. **A leaner prompt → less menu-walking.** The *only* genuine expressive upside, and it is real (the
   list-walk reflex fires *because the list is sitting there*). **But you do not need a fetch layer to
   get it — you get it for free by feeding less.** We already fully control the prompt; if the hypothesis
   is "smaller prompt → less list-walking → more freedom," test it directly by trimming channels / menu
   size — zero extra inferences, zero tool-call brittleness. The held-data-fetch layer produces the same
   lean prompt the *expensive* way.
2. **The model chooses *which* subset, dynamically.** The only thing the layer adds *over* feed-less —
   and exactly the part that (a) costs an **extra on-device inference per fetch** and (b) bets on E2B's
   weakest axis. High cost, speculative payoff.

**The kicker: the model already self-selects.** In the S58 batches we stuffed 6 stops + up to 16
eateries + get-around + climate, and E2B picked 4–6 and dropped the rest (and *used* the climate when
handed it). The big prompt is not *constraining* expression — the model self-selects inside the blob
already. Making it *fetch* to select unlocks no freedom it is not already exercising; it just moves the
same selection behind slower, more brittle plumbing.

**E2B recommendation (explicit):** do **not** build the held-data + model-fetch layer on E2B. If the
lean-prompt hypothesis is worth testing, test it the **free** way — feed fewer channels / smaller menus
and re-read — not by adding a fetch layer. The held-data + model-fetch layer only pays off once the model
is good enough to make the dynamic choice cheaply and reliably: **the PCC tier** (below).

## Why it is a PCC-tier feature, not an E2B one

Agentic retrieval bets on E2B's **weakest** axis. The investigation's own finding is that E2B is a
*voice, not a referee* ([[e2b-voice-not-referee]]): it confabulates, cannot reliably judge, cannot
cleanly abstain. An agentic loop demands exactly that — reason about what you need, emit a clean
structured tool-call, judge whether the result answered you, decide whether to continue. On top of that:

- **Latency.** Each fetch → decide → continue cycle is *another full on-device inference*. E2B is
  already slow (S19: 14.3 s/opener GPU). A 4-fetch opener could be ~4× that.
- **Brittleness.** Malformed tool-calls, retries, and loop control are all harder at ~2B
  ([[feedback-judge-content-not-shape]]: FORM-control trainable, but multi-step reasoning/judgement is
  base-capacity).

This maps cleanly onto the tier-split [`track-b-clean-build.md`](track-b-clean-build.md) already draws:

| Tier | Retrieval model |
|---|---|
| **E2B (Track-B, now)** | **Served** a structured profile — the compensation architecture. Keep. |
| **PCC / bigger cloud model (later)** | Could **drive its own retrieval** — sheds the stuffing. |

Bigger models are good at exactly the agentic loop E2B is weak at, so this is a natural PCC-era
capability behind the same `PlaceNarrator` seam (the served-vs-self-fetch difference lives entirely
inside the narrator adapter; the portable core still just *holds* the data and answers field requests).

## Why it is not wasted even if E2B can't do it

"**Where does model-driven retrieval break for small on-device models?**" is a high-value **breakpoint
finding** — that is literally the deliverable (a breakpoint map, [`deliverable/`](../deliverable/)). Even
the negative result — *"agentic retrieval doesn't hold at E2B scale; here is the failure mode; here is
the tier where it flips"* — is a keeper for the methodology.

## Recommendation (when this comes off the park bench)

Do **not** rebuild the bench around it. Instead:

1. **Keep the stuffed baseline** as the working E2B path — S58 proved it works (climate grounded, leak
   held on the prompt alone).
2. **Test the lean-prompt hypothesis the FREE way (E2B), if at all** — trim channels / menu size and
   re-read for less menu-walking. Do **not** build a held-data + model-fetch layer on E2B to get a lean
   prompt; feeding less gets the same effect with no extra inferences and no tool-call brittleness.
3. **Optional one-hop breakpoint probe (E2B):** give E2B *one* tool — "ask about the weather here" → we
   return the climate prose — single round-trip, to see if it can even (a) decide to ask, (b) emit a
   clean request, (c) use the result. Run only to *document the breakpoint*, not as a step toward
   shipping agentic retrieval on-device. If E2B fumbles one hop, the full agentic version is answered for
   on-device.
4. **Design the full agentic-retrieval path as the PCC-tier narrator** in the product build — model
   selects categories (never names the target), portable core services them. Non-blocking on the PCC
   entitlement; the seam already exists.

## Read-first / links
- [`track-b-clean-build.md`](track-b-clean-build.md) — the portable-core vs model-adaptation split this
  slots into (the served-vs-self-fetch difference is an adapter concern).
- [[e2b-voice-not-referee]] · [[project-1b-reflex-pool]] · [[feedback-ai-driven-choices]] — the three
  findings that shape the verdict (weak-axis bet, the menu-walk lever, the philosophy).
- [[project-afm-gate-criterion]] — the PCC target this would live on.
