### Session 2 — On-device measurement: the model works, the prompts mostly work, the public Overpass is the weak link

**Headline:** Gemma 3 1B on LiteRT-LM 0.12.0 produces coherent, menu-grounded, action-first postcards on Android — *conditional on Pattern 3 (generate-twice-pick-better with loop detection) as a hard requirement*. Persona-differentiation is the surprise weak link: all four personas converge on the same hobbit-y diarist register. The public Overpass instance is the operational weak link: 504s under repeat queries from the emulator are persistent enough that any production deployment of this pipeline would need a self-hosting story.

**The device chase.** Started on a OnePlus 6T (Snapdragon 845, 2018). Model loaded, but the LiteRT-LM 0.12.0 dispatch library shipped in the AAR has no implementation for SD845, so GPU init failed. The CPU fallback (TFLite + XNNPACK) then ran into a second wall: SELinux on Android 11 blocks writes to `/data/local/tmp/llm/` from the app's `untrusted_app` context, so the XNNPACK weight cache could not be persisted. Cold load on the 6T was attempting to delegate ~308 subgraphs sequentially with no cache; the first subgraph alone took **68 minutes**. Aborted. Useful finding for the writeup: "mid-tier Android in 2026" floor is now a 2023+ SoC (Snapdragon 8 Gen 2 or newer), not a 2018-era flagship. The runtime + model combination has moved past pre-2020 hardware.

Switched to a OnePlus 12 (Snapdragon 8 Gen 3). Same GPU dispatch-library failure (LiteRT-LM 0.12.0 ships no dispatch `.so` for this chip either — possibly a packaging gap; possibly only enabled in newer releases), but the CPU+XNNPACK path tore through all 308 subgraphs in ~18 seconds. Real measurement: model load ~20s cold, generations 4–7s steady-state for ~150-word postcards. Snappy enough to feel like Pip is out doing things, not so slow it feels like a freeze.

Then opened a parallel track on the Pixel 8 AVD (ARM64-native on Apple Silicon, 6 GB RAM after bumping config.ini from the 2 GB default). Same XNNPACK CPU path, ~7s steady-state generations. Confirms the emulator is a viable iteration environment for prompt work without burning USB. Real-device perf numbers should come back during Session 3 spot-checks, not be claimed solely from emulator data.

**LiteRT-LM 0.12.0 API — three corrections caught against the live AAR via `javap`:**

1. `ConversationConfig(systemInstruction: Contents, ...)` — typed `Contents`, not `String`. The planning docs initially had it as a string. Wrap with `Contents.of(s)`.
2. `Message.contents: Contents` is a wrapper, not a list. The actual `List<Content>` lives one level deeper at `message.contents.contents`. `Content` is sealed; `Content.Text.text` is the property we want. Final extraction: `message.contents.contents.filterIsInstance<Content.Text>().joinToString("") { it.text }`.
3. `BenchmarkInfo.lastDecodeTokensPerSecond` is reached via `getBenchmarkInfo()` (a function, not a property), **and it throws `LiteRtLmJniException: Benchmark is not enabled` unless `BenchmarkParams` is set in `EngineSettings`**. Pre-warm-up behaviour was an open question in the notes; now answered: it doesn't return a default value, it raises. Wrapped in try/catch and returning `-1.0` so we can still get duration metrics without yak-shaving the benchmark opt-in. Real tokens/sec capture is deferred to a Session 3 nice-to-have.

Net effect: the small-but-correct LiteRT-LM integration is ~70 lines of Kotlin behind a simple `GemmaEngine` class. The library does the hard work; we provide a GPU→CPU fallback wrapper and a `suspend fun generate(systemInstruction, userMessage)` that returns text + duration + tokens/sec (or -1 if not enabled). This is *much* less code than the equivalent MediaPipe path we abandoned in Session 1.5.

**Overpass adventures.** Real Overpass calls in the prototype were the right architectural call (Session 1.7 pushback was correct), and they revealed the operational risk that hand-authored fixtures would have hidden:

- **User-Agent filtering** — public Overpass refuses requests with `contact@example.com`-style UAs (returned HTTP 406). Switched to a real email in the UA string and got HTTP 200. Real-world friction worth flagging in the on-device-ai notes.
- **Mirror viability** — tested four public instances. `overpass-api.de` is the only one with reliable UK data for our 7-family `nwr` union query. `overpass.osm.ch` returns 0 elements for the same query against the same UK coordinate (data coverage is genuinely thinner). `overpass.kumi.systems` and `overpass.private.coffee` timed out. So the v1 architecture currently has *one* viable public source of truth.
- **504s under repeat load** — the .de instance reliably returned HTTP 504 to the emulator after ~3 generations into a 20-sample run. The same query from the dev machine succeeded in 700ms–7.6s during the same window, so it's not a server-wide outage; it's per-source-IP throttling or anti-abuse behaviour. Added a 3-attempt retry with 3s/6s backoff to `OverpassClient`; helps with transient 504s but does not save a sustained streak. After ~7 minutes of cooldown the .de instance recovered.
- **Pricing context** — Foursquare (Session 1.6's earlier choice) would have been $15/1000 calls past 10k/month. OSM remains genuinely free, but "free" now has the cost-of-flakiness column to weigh. This is the v1-needs-self-hosting risk the spec already flags; Session 2 confirms it empirically rather than theoretically.

**Prompt design journey.** The first throwaway probe (single hardcoded Bristol menu, system prompt = "You are Pip, a small pocket companion who writes short, warm, first-person postcards") produced a postcard that named no place, did nothing, and was about smelling: *"The smell hits you first – old paper and something sweet like cinnamon and salt water! This used bookshop feels like an old secret was kept here and I'm definitely going on an adventure with my nose."* No verbs of action. The bookshop is set dressing for a sensory moment.

User correction landed the principle: **"aspect should be secondary to the activity — they are flavours, not the meal."** Saved as memory `feedback-postcard-action-first`. The fix flowed into the user-message template: explicit "Open by naming where you went and what you did. Use real verbs of doing — went, sat, climbed, ordered, picked up, asked, waited. Sensory details belong inside those actions, not as the subject of them. Begin directly with the postcard. No introduction, no label."

After the fix, the very next generation against the same Bristol coord produced an action-grounded 163-word postcard that named the place, used 4 of 9 menu items, and folded sensory detail inside verbs. The prompt change worked. This is *the* methodology lesson of Session 2: 1B models will default to moodboard prose unless the prompt forbids it explicitly.

**Samples — 10 banked, 8 unique, 1 catastrophic dud.** Headline numbers from the JSONL:

| Metric | Result |
|---|---|
| Total samples saved | 10 |
| Unique generations (after dedup) | 8 |
| `mentionsMenuItem` = true | 8/8 (100%) — Pattern 1 holds |
| Banned phrases ("imagined", "dreamed") | 0/8 — conceit holds |
| `withinLengthBand` (70–170 words) | 6/8 |
| Catastrophic duds (loop pathology) | 1/8 (12.5%) |
| Inference duration (healthy) | 4–7s on emulator |
| Engine load duration (cold, with cache) | ~20s |
| Engine load duration (cold, no cache) | ≫68 min (SD845) — unusable |

**The catastrophic dud, recorded verbatim for the writeup:** sample #4 (Flâneur / Cambridge) decoded for **65 seconds** and produced **3,778 words**. The text begins coherently (*"Cambridge's grey-washed stones hummed beneath my feet as I sat by the riverbank…"*) and then collapses into *"…as I watched as I watched as I watched as I watched…"* for the remaining ~3,500 words, until the 4096-token cap stopped it. This is the loop pathology in pure form. It happened once in eight, so the per-sample dud rate is ~12%. Pattern 3 from on-device-ai-notes (generate twice, score, pick the better one) was framed as cheap insurance in planning; from the dud rate observed, it's now load-bearing — without it, ~1 in 8 daily postcards would be 65 seconds of nonsense. With it, the user-facing dud rate drops to ~1.5%.

**The patterns — what 1B Gemma actually wants to write about.** Independent of persona, independent of anchor:

- **"salt" / "brine"** appeared in 4/8 samples (Bristol, Whitstable, Whitstable again, Cornwall)
- **"old man" or "old woman"** as a character interaction appeared in 3/8 (York, Snowdonia, Cornwall)
- **"grey"** as the dominant colour-word appeared in 7/8
- **"old [noun]"** more generally appeared in 8/8 — old wooden structure, old salt, old map, old church, old book, old story, old world
- **"faintly" / "vaguely"** as a sensory hedge appeared in 4/8
- **"the weather shifted"** as a near-verbatim phrase appeared twice

These are training-data reflexes — what Gemma 3 1B's prose memory will reach for when asked to write reflective first-person about a place. The hobbit-adjacent tone we wanted (Session 1.6) is *also* in this reflex pool, which is partly why the conceit feels natural. The downside is that **all four personas surface the same reflex pool**, so persona differentiation is much weaker than the prompt design implies. The "Wanderer" sample about York and the "Diarist" sample about York are nearly indistinguishable: both grey morning, old pub, old man, an English map. The persona system instructions tilt the surface texture marginally; they do not give Pip four distinguishable voices.

This is the real Session 2 finding for the dev log writeup. Action-first prompting handles content shape (verbs over moodboard). It does not handle voice differentiation at this model scale. Larger personas — distinct vocabulary banks, distinct sentence structures, distinct topical affinities — may need stronger scaffolding than a paragraph of system instruction. Session 3 will test this.

**Investigation finding — Q1 partially answered: yes, conditional on Pattern 3.** Gemma 3 1B becomes the investigation's base model, on the conditions captured below. *(Originally framed as a "GO / NO-GO" ship verdict; the question actually being answered is Q1 from [the investigation](../../investigation.md) — "can fully-offline on-device AI produce reliable narrative results?" — not "is Wend ready to ship.")*

- Quality of healthy samples reads as coherent narrative prose
- Menu-grounding works (100% in this sample)
- Conceit holds (0% banned phrases)
- Performance is in budget (4–7s per gen on flagship-class hardware)
- Persona differentiation is weaker than planned but a tunable problem, not a stop-the-investigation problem
- Loop pathology is real but bounded by Pattern 3 (generate twice, score, pick better, *and* score must include a loop/n-gram detector)

The conditional matters. Without Pattern 3 and a loop detector in the scoring rubric, the 12% catastrophic rate would leave Q1's answer at *"no, not reliably."* With it, the answer becomes *"yes, with the variance + selection mechanism as load-bearing infrastructure."*

**The architectural realisation: what we've built is a constrained RAG pipeline.**

Until this session it was easy to describe Wend as "an on-device LLM that writes postcards." That undersells what's actually load-bearing. What's actually built — and what makes the on-device 1B model viable for this use case — is a small constrained RAG pipeline. Five distinct layers, each pulling its weight:

1. **On-device generation (LiteRT-LM + Gemma 3 1B)** — the narrative engine. Cheap, private, offline-capable, but unreliable for facts.
2. **Location-anchored retrieval with jitter (UkAnchors + Overpass)** — produces a real menu of ground-truth options near a real-world coordinate. Replaces the model's faulty world-knowledge with verified facts about a real place.
3. **Tag-to-phrase preprocessing (`toMenuPhrase`)** — the bridge between OSM's structured data and the model's narrative input. Determines what the model "sees" as the menu.
4. **Persona system prompt (voice-only)** — controls how the day gets told, not what happens. Keeps the model on a coherent voice without asking it to make preference judgments it can't reliably make.
5. **Scoring + safety net (Scorer + generate-twice-pick-better)** — filters duds before they reach the user. Length, menu-mention, banned-phrase, and (Session 3) loop detection.

Layer 1 alone — "ask the LLM for a Pip postcard" — fails. Layers 2–5 are what turn an unreliable 1B model into a product that works. This is the architecture worth writing about. It's RAG-shaped (retrieve real facts, ground the generator on them, post-filter the output), but applied to a narrative-product use case rather than a Q&A use case. **Worth a standalone section in the technical writeup, and worth naming as a pattern other devs can apply to their own small-model products.**

**Operational notes from this session (small):**

- **Save sample bug** — the harness's Save button has no debouncer, so tapping it twice on the same generation appends a duplicate JSONL line. 2 of 10 captured samples were dupes. Session 3 should disable Save after one press and re-enable on next Generate, or move to auto-save.
- **Engineering bar** held: the engine wrapper (`GemmaEngine.kt`, ~70 lines, no abstractions) and `OverpassClient.kt` (~210 lines including the long `toMenuPhrase` `when` block) are both deliberately throwaway-shaped per `feedback-engineering-bar`. The Compose harness UI is primitives + clickable Box, not Material3, to avoid yak-shaving styling. The shapes will firm up as the same code patterns survive into v1.

**Material worth using in the eventual writeup:**

- **The hardware floor finding.** "Mid-tier Android in 2026 starts at Snapdragon 8 Gen 2, not at SD845." The 68-minute subgraph delegation on the 6T is a concrete, memorable artefact of how on-device LLM has moved.
- **The salt-and-old-men reflex pool.** Genuinely useful insight for any dev shipping a small-model narrative product: your persona system prompt is fighting the model's training-data reflexes, and at 1B parameters it often loses. The vocabulary the model wants to write is the vocabulary you'll see in 70%+ of outputs. Design around it, not against it.
- **The catastrophic 65-second loop.** Quotable in the writeup as the load-bearing argument for why Pattern 3 isn't optional. Quote the *"as I watched as I watched"* directly; it's its own punchline.
- **The action-first correction.** "Aspects are flavours, not the meal." This is the prompt-design insight that took a postcard about smelling a bookshop and turned it into a postcard about going into a bookshop. Worth a short subsection.
- **The Overpass viability story.** Public-tier OSM is *almost* good enough for v1 scale; it's the *almost* that the dev log needs to be honest about. Useful real-world example of how free infra has hidden costs at the point you actually depend on it.
- **The "this is a constrained RAG pipeline" framing.** Strong subhead. The product story stops being "I put a small AI on a phone" and becomes "I built a five-stage pipeline that turns an unreliable small AI into a reliable product, and here's each stage and what it earns." Much more interesting for the technical audience.
- **The deprecation pivot → API correction → device chase → Overpass chase → patterns-in-outputs sequence** is itself a story about how on-device ML in 2026 is mostly *integration archaeology*, not modelling. The interesting code is small. The interesting work is the four layers around it.

**Investigation base model selected.** Gemma 3 1B becomes the foundation for subsequent comparative probes. Session 3 work pivots from "does this work at all?" to "what fails, how predictably, and what does the framework around it have to do." Specific Session 3 scope is captured in [`docs/handovers/session-3-harden-and-refine.md`](../../handovers/session-3-harden-and-refine.md).
