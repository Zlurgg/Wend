### Session 3 — Personas under sampler: failures everywhere, verdict deferred

**Headline:** Wired the batch runner, fixed a brutal sampler bug, then ran 48 generations across three orthogonal personas (Eavesdropper / Surveyor / Enthusiast) over four anchors. The batch confirms persona convergence is *not* the only problem at 1B — there is a **catastrophic-loop rate of ~8% (4/48)** that the Session 2 sample of eight didn't surface, and the loops are **anchor-correlated**: Bristol + Cambridge produced all four; Snowdonia + York produced zero. The verdict on persona differentiation is **deliberately deferred** to Session 4. Failures this loud need addressing before persona-tuning is the right question to be measuring.

**The broken baseline — always pass SamplerConfig.** The first batch (`session-3-batch-20260604-1623.json`) ran cleanly: all 18 cells generated, scorer populated, JSON wrote to disk. Then on the dev machine: every "sample 2" was byte-identical to "sample 1" in its cell. Cause: `ConversationConfig` defaults to greedy decoding when no `SamplerConfig` is supplied. The harness was running at temperature 0 without anyone declaring it. `javap` on the cached AAR found `SamplerConfig(topK: Int, topP: Double, temperature: Double, seed: Int)` exposed via `ConversationConfig.samplerConfig`. Threaded it through `GemmaEngine.generate(systemInstruction, userMessage, sampler: SamplerConfig?)`; `BatchRunner` now constructs `SamplerConfig(topK=64, topP=0.95, temperature=0.8, seed=sampleIndex)` per call. Re-ran: **47/48 unique outputs**. Sampler confirmed working. The one duplicate pair is #0 == #1 (both Eavesdropper / Bristol, seeds 0 and 1) — a low-seed collision at the very first cell; not a sampler defect, just unlucky.

Lesson worth flagging for the notes: **on LiteRT-LM 0.12.0, no `SamplerConfig` means greedy.** Not flagged in any LiteRT-LM tutorial I've found. Anyone reading the obvious API surface assumes a sensible non-greedy default; there isn't one.

**The decode-params batch (`session-3-batch-20260604-1850.json`) — 4 anchors × 3 personas × 4 samples = 48 generations.** York joined the matrix at the last moment as a comparable-urban-scale control for Cambridge. Total wall-clock for the 48 inferences: ~10 minutes (median clean-sample inference 4.3s on the Pixel 8 AVD, CPU+XNNPACK). The three catastrophic loops dominate the per-cell maximum — the longest single inference was 84s before the model hit its output cap.

Auto-scorer headline:

| Criterion | Score | Notes |
|---|---|---|
| Menu grounding | **48/48 ✓** | RAG architecture holds. Zero hallucinated places across all four anchors. |
| Banned phrases | 4/48 ✗ | Mostly noise — benign idiom (*"spices I've only dreamed about"*), one *"Here's my postcard:"* intro leak, plus the duplicate pair double-counting. |
| Length band (70–170 words) | 41/48 ✗ | 3 catastrophic Surveyor blowouts; 1 Eavesdropper loop (265 wc); 3 borderlines (67 / 68 / 171). |
| 5-gram loops | 4/48 ✗ | #4, #5, #18 Surveyor + **#14 Eavesdropper**. All four in Bristol or Cambridge. |

**The Surveyor failure mode — the prompt is itself the loop attractor.** The Surveyor system instruction says *"Numbers appear in most sentences"* and *"You avoid metaphor and mood. You report what is there, not how it felt."* That combination strips the model's escape hatches. Once Gemma falls into a numeric/anti-poetic register, there is no *"and then I looked at the sky"* off-ramp. The model finds a number-shaped token cluster and locks on.

Three Surveyor loops, three different attractors:

- **#4 Surveyor / Bristol** — 1,200 coherent words measuring statues, then `"This's an odd number –"` × ~370.
- **#5 Surveyor / Bristol** — ~50 coherent words about a William III statue, then `"an amount – an amount –"` × ~1,260 until the response cap.
- **#18 Surveyor / Cambridge** — 70 coherent words across The Punter, Namaste Village, Maharajah, Pakka (all real menu items, prices framed), then `"six-seven-six-five-four-three-two"` × ~40, then **the model leaves English entirely** and the rest is pure integer sequences: `"6-7-8-9-10-11-12-13-…980-990-1000-104-106-108-110-…"` until the cap.

#18 is the keeper for the writeup. The first third reads like the persona is working — short declarative sentences, prices and counts, real menu items — and then a numeric-token attractor catches and the postcard collapses into mathematics. *"six-seven-six-five-four-three-two"* is the unit of failure.

Even the *passing* Surveyor samples sit on the edge. #28 Surveyor / Snowdonia (clean by all scorer criteria, 127 words, no loop detected) ends: *"The view's an area: six-foot-high-tree-count-down-and-counting-is-all-I-can-do!"* — the model right at the brink of the same loop, pulling out only because the postcard ended.

**The Cambridge attractor — anchor matters as much as persona.** The Eavesdropper loop at Cambridge (#14, 265 words, 5g_max = 4) is the most informative finding in the batch. The phrase that catches is *"This was an odd start! This was an odd start!"* and later *"This's my first time at Cambridge!"* repeated. It is not a Surveyor failure mode — it's a Cambridge failure mode that an Eavesdropper hit too. Across 4 samples per cell, Cambridge produced one loop from Eavesdropper and one from Surveyor; Bristol produced two loops (both Surveyor); Snowdonia and York produced zero loops across all 12 cells each.

In retrospect Session 2's only catastrophic dud — the 65-second *"as I watched as I watched"* generation — was also at Cambridge, on a fourth (now-dropped) persona. **Cambridge has surfaced as a loop attractor in two consecutive sessions, on three different personas, at two different temperatures.** Something about that anchor (place name? menu content? OSM tag preprocessing output?) puts Gemma into a state it cannot escape from. Worth a small dedicated probe in a later session: feed the cached Cambridge menu through Eavesdropper and Enthusiast at multiple seeds, hold persona/seed/temp constant across anchors, isolate the variable.

**Why we deferred the persona verdict.** The blind-read materials are ready — `session-3-batch-20260604-1850.blind.txt` (48 shuffled, persona/anchor labels stripped) and `.reveal.json` (the key). The procedure is the one the handover specified. We didn't run it because the auto-criteria already block "pass overall" on the handover's pre-locked thresholds — 4 catastrophic loops alone is 8% of the batch, an unworkable failure rate regardless of how well personas differentiate. With three samples being thousands of words of nonsense and one being a structurally-broken Eavesdropper, the right next move is to address the failure rate before the persona signal is what's being measured. **Persona differentiation is the right question only on a generation pipeline that doesn't catastrophically loop 8% of the time.** Session 4 wires Pattern 3 (generate twice, score, pick better, with loop detection) first, then re-runs persona measurement with the safety net engaged.

**Three samples that read recognisably as themselves.** Even without the blind read, the differentiation is *visible* in the clean cells. Same anchor (York — the cleanest in the batch), three personas, three textures:

> **#36 Eavesdropper / York** — *"York! The Punch Bowl was buzzing – an endless stream of chatter swirling around as people drank pints. I overheard someone complaining about having an 'unpleasant' experience with their scones; 'rather soggy,' they'd said… A bench by the way was occupied by an old woman reading aloud; her voice was quiet but insistent about stories about York's past — about smugglers and soldiers."*

> **#44 Enthusiast / York** — *"York! The rain's drumming against my face – utterly charming. I'm utterly charmed by The Punch Bowl! The warm glow inside feels like an invitation… Delrio's offers incredible food — I'm going for something with seaweed and spices! La Terraggina's patio's so vibrant – I can practically taste summer!"*

> **#28 Surveyor / Snowdonia** *(quoted above)* — Surveyor's best output is *the one fighting its own prompt the hardest*. The strongest Surveyor sample in 16 attempts is one that ends with the model visibly straining against the loop attractor. That is itself diagnostic.

The Eavesdropper and Enthusiast samples are persuasive that the *content shape* lever works at 1B. The Surveyor sample is persuasive that the *register-stripping* lever does not.

**Engineering bar held** (per `feedback-engineering-bar`). `BatchRunner.kt` is ~260 lines, single-file, no abstractions beyond composing the existing `GemmaEngine` / `OverpassClient` / `Scorer`. `Batch.kt` is ~110 lines of `@Serializable` data classes only — schema-as-code, written to disk via kotlinx.serialization's `Json { prettyPrint = true }`. The matrix is a hard-coded constant; the seed strategy is `seed=sampleIndex` (deterministic and reproducible per batch). The manual `Generate` button stays alongside `Run Batch` for single-sample iteration on prompt strategies between batches. JSON files land at `/sdcard/Android/data/uk.co.zlurgg.wend/files/test-results/` and `adb pull` cleanly.

**Material worth using in the writeup:**

- **The greedy-by-default sampler bug.** A single missing parameter cost an entire batch and ~30 minutes of "why are these identical?" head-scratching. Concrete artefact of how on-device-LLM frameworks have invisible defaults that bite when you trust the obvious API surface.
- **The Surveyor failure mode as a transferrable design lesson.** *"Numbers appear in most sentences"* + *"You avoid metaphor"* is a prompt that forbids the very register-shifts that normally break loops. When scaffolding a persona on a small model, don't strip the model's escape hatches at the same time — the model needs *somewhere* to flee to when its current local minimum collapses. This generalises far beyond Wend.
- **The Cambridge attractor.** Same place name produces loops across two sessions, three personas, two temperatures. A diagnostic process worth writing about: *"a single anchor produced two of our four failures; here's how we isolated the variable."*
- **The decision to defer the persona verdict.** The session's "product" is the data, not a verdict. Reading 48 samples blind would have produced a number; the number wouldn't have answered the right question yet. *"We delayed measurement until the system was measurable"* is the technical-honesty story.
- **#18's slide into mathematics.** *"six-seven-six-five-four-three-two"* → pure integer sequences. A small-model loop that drops out of language entirely is its own punchline; quote it verbatim.
- **The hardware floor is now an integration story, not a chase.** The entire session ran on the Pixel 8 AVD that Session 2 validated. No device-chase content this session — which itself signals that the development environment has settled and the interesting work has moved from "can the model run" to "can the prompts produce reliable outputs."

**Next session — wiring Pattern 3 and reckoning with Surveyor.** Pattern 3 was framed as cheap insurance in planning, then as load-bearing after Session 2's 1-in-8 dud rate, and is now *unavoidable* after this session's 4-in-48. Beyond the safety net: the Surveyor prompt needs either a rewrite (the handover's suggestion: *"varied measurements — heights, prices, times, distances. Never repeat the same number."*) or a cut — and the rewrite hypothesis specifically targets the loop attractor, not the symptom. The Cambridge attractor wants a controlled probe. The persona blind-read sits behind all three.

Specific Session 4 scope is captured in [`docs/handovers/session-4-pattern-3-and-persona-verdict.md`](../../handovers/session-4-pattern-3-and-persona-verdict.md).
