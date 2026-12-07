# On-device AI Notes

Reference / guide for the on-device AI side of Wend. Grows as the prototype reveals real numbers and gotchas. Designed to stand alone — a dev who's never touched on-device LLMs could read this and learn something. Referenced by the [dev log](../dev-logs/wend-devlog.md); not redundant with it.

Intended to become publishable as a standalone reference guide, separate from the narrative dev log writeup.

> **S119 — the ANSWERS for Apple's platform model live in their own doc:**
> [`apple-foundation-model-verdict.md`](apple-foundation-model-verdict.md). It closes the S111–S119
> arc and answers *can we use it, can we tune it, can it work — where and how much*, against Bonsai.
> Kept separate because this file is running reference and that one is a conclusion; it is also the
> Track-B and write-up hand-off.

## What this covers

- Model selection for mobile on-device inference
- Cross-platform integration via KMP `expect/actual`
- Prompt patterns that work with small models
- State management around small-model limitations
- Quality safety nets
- Distribution: model downloads, file storage, install size
- Real performance numbers *(filled in once measured)*
- Lessons learned *(filled in as encountered)*

---

## Model landscape (early-mid 2026)

> **Framework note:** Google's MediaPipe LLM Inference API (`com.google.mediapipe:tasks-genai`) was officially deprecated mid-2026 in favour of **LiteRT-LM** (`com.google.ai.edge.litertlm:litertlm-android`). MediaPipe still works but new projects are steered toward LiteRT-LM. Wend uses LiteRT-LM. See *Cross-platform integration via KMP* below.

Realistic small models for mobile:

- **Gemma 3 1B** — Google. ~600MB int4. Multilingual. Available as LiteRT-LM `.litertlm` (from HuggingFace `litert-community/Gemma3-1B-IT`), MediaPipe `.task` (deprecated path), and GGUF. Recommended starting point for narrative-text use cases.
- **Phi-3.5 mini** — Microsoft. ~2GB int4. Better prose quality but a much larger download. Upgrade path.
- **Llama 3.2 1B / 3B** — Meta. Strong general capability, GGUF available, narrative voice slightly stiffer out of the box.

Manufacturer-shipped options (limited device coverage):

- **Gemini Nano via AICore (Android)** — Pixel 8+ and select Samsung. No download, no install size cost. Limited device reach.
- **Apple Foundation Models (iOS 18+, A17 Pro+)** — iOS-native API. Restrictive but truly native.

Why not bigger:

- 7-8B int4 models (~4-5GB) exist on mobile. Store conversion plummets at that size; inference is slow on mid-tier devices. Reserve for use cases that genuinely need them.

### Why Gemma 3 1B for Wend specifically

- Install size budget — ~600MB is on the edge of acceptable for free-app conversion.
- Format availability on both LiteRT-LM (Android) and GGUF (iOS llama.cpp) means the `expect/actual` story is clean.
- Quality is adequate for 80–150 word narrative postcards — the design target.
- First-class support from Google in the framework we're using (LiteRT-LM).
- Will revisit only if a 20-sample prototype reveals quality is unacceptable.

## Cross-platform integration via KMP

LLM inference is inherently platform-specific. The `expect/actual` strategy:

**`commonMain`** — define the contract. Both target frameworks support a system / user message split natively, so model that at the interface rather than concatenating a single string:

```kotlin
interface LlmEngine : AutoCloseable {
    suspend fun isReady(): Boolean
    suspend fun load(modelPath: String)
    suspend fun generate(systemInstruction: String, userMessage: String): String
}
```

Note: this interface is **deferred** until both Android and iOS have a working concrete impl. For the v1 prototype phase, inline the framework calls directly in the test harness — don't pre-build the abstraction.

**`androidMain`** — implement with **LiteRT-LM 0.12.0** (`com.google.ai.edge.litertlm:litertlm-android:0.12.0`).
- Pro: Google's current official path; first-class Gemma support; `systemInstruction` is a first-class `ConversationConfig` field, mapping cleanly to Pattern 4 below.
- Pro: optimised for Android hardware; explicit `Backend.GPU()` / `Backend.CPU(numOfThreads?)` choice.
- Con: ecosystem is younger than MediaPipe was — tutorials and Stack Overflow answers are scarcer (which is also the *content opportunity* — our writeup fills a gap).
- API shape: two-stage `Engine(EngineConfig).initialize()` then `engine.createConversation(ConversationConfig)`, then `conversation.sendMessage(...)`. **Conversation is stateful by default** — create a fresh one per generation when sample independence matters.
- API specifics verified against the 0.12.0 AAR via `javap` (Session 2 implementation start):
  - **`ConversationConfig(systemInstruction: Contents, ...)`** — the system instruction is typed `Contents`, not `String`. Wrap a string with `Contents.of(string)`.
  - **`Message.contents: Contents`** — a wrapper object, not a list. The list is one level deeper: `message.contents.contents: List<Content>`. `Content` is a sealed class with subclasses `Text` / `AudioBytes` / `AudioFile` / `ImageBytes` / `ImageFile` / `ToolResponse`; only `Content.Text` has a `.text` property. So to extract the response text: `message.contents.contents.filterIsInstance<Content.Text>().joinToString("") { it.text }`.
  - `Conversation.sendMessage(String)` is the sync overload. Async `Flow<Message>` exists.
  - `Conversation.cancelProcess()` exists — in-flight cancellation IS supported (early planning incorrectly assumed it wasn't).
  - `BenchmarkInfo.lastDecodeTokensPerSecond` is a non-nullable property on Conversation post-call. Use directly; don't compute a word-count proxy. Pre-warm-up behaviour is unverified — worth capturing what it returns before the first generation.
  - Both `Engine` and `Conversation` are `AutoCloseable`.
- Note on history: an earlier plan referenced `com.google.mediapipe:tasks-genai` with `LlmInference.createFromOptions` and `.generateResponse(prompt)`. That API was deprecated mid-2026; LiteRT-LM is the replacement, with a meaningfully different two-stage shape.

**`iosMain`** — implement with **llama.cpp via Swift bindings**.
- Pro: huge model ecosystem in GGUF, mature.
- Con: more manual integration. Compile binaries, handle Metal acceleration, manage memory carefully.
- Alternative: **MLX** if curious — Apple-blessed but newer and less battle-tested than llama.cpp.
- llama.cpp also natively supports system / user message split via chat templates, so the `expect/actual` interface above is honest to both platforms.

Keep the interface small. Resist exposing tokenization, streaming, or backend specifics in `commonMain` until something in the app actually needs them.

## Prompt patterns that survive small models

Small models fail in predictable ways. Patterns that mitigate:

### 1. Real menus, not free invention

> **Superseded in part (2026-12-07):** the grounding below still holds, but the model's *pick* from a list follows
> position, not choice (S105, S163/S169, S177). The current rule is pattern 1 in [`tuning-rules.md`](tuning-rules.md).

The architectural generalisation of the classic "fact sheets, not free invention" pattern. Small models hallucinate when given open-ended factual questions ("what's a good café in Lisbon?"). They are reliable when given an explicit list and asked to pick + narrate.

In Wend, the app queries OpenStreetMap for real features near a coordinate, preprocesses the tags into natural-language menu lines, and hands the menu to the LLM. The LLM's only job is to *choose one* and *narrate it in voice*. It never has to know specific places.

```
Today you are in central Lisbon.

Around you:
- A 24-hour bakery with outdoor seating
- The 28 tram stops here, going up to Alfama
- A small viewpoint over the river, 5 minutes uphill
- Two cafés on the next street, one with a terrace
- A ferry to Cacilhas from the docks 10 minutes away
- A small used bookshop next door

Pick what fits you and write an 80–150 word postcard about today.
```

The menu IS the fact sheet. Same pattern as RAG, generalised: the app handles ground-truth retrieval, the model handles narrative. The model is not asked to know Lisbon — it's asked to read a list and write.

**Hallucination check is critical:** the scorer should verify the output mentions at least one item from the menu. If small models routinely pick something not on the menu (i.e. invent a place from training-data Lisbon knowledge), the design fails even if the prose is good. This is the make-or-break metric for the menu-driven architecture.

### 2. Structured profile, not history

Small models can't hold meaningful conversation history. Maintain a structured profile *outside* the LLM and feed it in as 2–3 short lines.

For Wend's preference profile:

```
PIP KNOWS YOU LIKE: books (strong), coffee (mild), quiet places (strong)
PIP KNOWS YOU DISLIKE: crowds (mild)
PIP REMEMBERS: you love the canal area
```

Updates happen via a separate small LLM extraction call on user actions (save/dismiss), not by stuffing history into context.

### 3. Generate twice, score, pick better

Small models produce duds 10–20% of the time. For single-output flows (Wend produces one postcard per day), generate two candidates, score with a simple rubric:

- Length within expected range
- Mentions the destination
- No obvious repetition (n-gram check)
- No banned phrases ("As an AI", "I imagined", "I cannot")

Pick the higher-scoring candidate. Cheap insurance.

### 4. Persona as system prompt, not as character history

Don't write Pip's persona as a backstory in chat history. Write it as a system-prompt-style instruction block:

```
You are Pip, [archetype]. You write short first-person postcards about places you've been today.
Your voice is [voice traits]. You linger on [topic affinities].
You never say "I imagined" or "I dreamed" — you really went.
```

System-prompt-style framing is more reliably honored by small models than narrative scene-setting.

---

## State management

*(to be filled in once the preference profile schema is implemented and tested)*

## Quality safety nets

*(to be filled in with actual scoring rubric numbers and dud-rate observations)*

## Distribution and install size

*(to be filled in with model download UX details, file storage paths, progressive download considerations)*

## Performance numbers

First real on-device latency measurement (Session 19, 2026-06-23). **Gemma 4 E2B IT
int4** via **LiteRT-LM 0.12.0** on a **OnePlus CPH2581** (Snapdragon 8 Gen 3, Adreno
750, Android 16). GPU (Adreno/OpenCL) vs CPU+XNNPACK, same device, same workload (24
two-stage openers). Full method + caveats: [`session-19-q5-gpu-cpu-latency`](../test-results/session-19-q5-gpu-cpu-latency.md).

| Stage | GPU median | CPU median | GPU speedup |
|---|---|---|---|
| **Planner** (prefill-heavy — long menu in, ~10 words out) | 1.27 s | 10.53 s | **8.3×** |
| **Writer** (decode-heavy — ~214-word opener out) | 12.83 s | 28.19 s | **2.2×** |
| **Per-opener** (planner + writer) | **14.3 s** | **38.0 s** | **2.66×** |

- **Writer decode throughput:** GPU ≈ 22 tok/s, CPU ≈ 10 tok/s (words/sec proxy ×
  ~1.3 — `BenchmarkInfo` is not exposed in LiteRT-LM 0.12.0, so true tokens/sec can't
  be read directly; use a words/sec proxy from output length ÷ `durationMs`).
- **The GPU win is concentrated in prefill, not decode** — prefill is a parallel
  matmul over the whole prompt (GPU dominates, 8.3×); decode is sequential and
  memory-bandwidth-bound (GPU helps less, 2.2×). A long constrained-RAG menu makes the
  prefill stage the biggest single GPU beneficiary.
- **Warm model load:** GPU ≈ 3.85 s (the first-ever load is slower — it compiles +
  writes the ~13 MB program/weight cache; subsequent launches read it).
- **Gotcha:** the GPU *sampler* (`libLiteRtTopKOpenClSampler.so`) isn't bundled in the
  0.12.0 AAR, so top-k sampling falls back to CPU even on the GPU backend — the decode
  number above is achieved *with* a CPU sampling step in the loop. Negligible, but the
  true all-GPU decode ceiling is likely a little higher. Speculative decoding (MTP) is
  the untried further lever.

## Lessons learned

*(to be filled in as gotchas surface during the build)*
