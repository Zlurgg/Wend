### Session 1.5 — Implementation pivot: MediaPipe → LiteRT-LM

**Trigger:** the implementation agent, opening the MediaPipe LLM Inference Android setup docs for `com.google.mediapipe:tasks-genai:0.10.27`, hit a deprecation banner at the top of the page steering new projects to LiteRT-LM. Flagged back to planning context (per the session-separation rule) rather than pushing through. Plan had been through five review rounds against MediaPipe specifics — not a small detail.

**Verified verbatim from the official MediaPipe Android page:** *"Deprecated: MediaPipe LLM Inference API is still available, but we recommend migrating to LiteRT-LM."* Soft deprecation — still functional, still documented — but the steer is explicit.

**Decision: switch to LiteRT-LM.** Reasoning:
- *Portfolio positioning kills MediaPipe.* The whole point of the investigation is to demonstrate competence on the *current* path for on-device AI in KMP. Building the test bench on a deprecated framework on day one undermines that. "I used the deprecated thing" is a meaningfully worse story than "I used the current official path."
- *Future-proofing.* MediaPipe LLM Inference docs will degrade, examples will disappear, bug fixes will stop. Any forward-looking on-device AI work would have to migrate to LiteRT-LM eventually; doing it pre-build avoids burning a session on retrofit.
- *Content opportunity is bigger here.* Fewer LiteRT-LM tutorials exist right now. Our writeup fills a real gap, and the on-device AI notes file becomes a genuinely useful standalone reference. Better SEO, better portfolio material than another MediaPipe walkthrough.
- *Cost is bounded.* Extra friction in the first hours of Session 2 figuring out docs. Not weeks. And the deprecation-pivot itself is content.

**Key API shape differences captured from the LiteRT-LM Android docs review:**
- Dependency: `com.google.ai.edge.litertlm:litertlm-android` (Google Maven). Current pinned version reads as `latest.release` in the docs — verifying the resolved version is a Session 2 deliverable.
- Two-stage API: `Engine(EngineConfig).initialize()` then `engine.createConversation(ConversationConfig)`, then `conversation.sendMessage(content)`. Not a single stateless call.
- Model format: `.litertlm` extension. Sourced from HuggingFace `litert-community/Gemma3-1B-IT`.
- `Conversation` is **stateful by default** — fresh-Conversation-per-generation is the explicit choice for independent samples.
- `systemInstruction` is a first-class `ConversationConfig` field. **Pattern 4 (persona as system prompt) maps directly** — no prompt-string concatenation needed for the persona. Cleaner than MediaPipe.
- Explicit `Backend.GPU()` / `Backend.CPU()` choice (MediaPipe handled this internally). CPU fallback path added to the plan.

**Docs updated in planning context (this session):**
- `docs/specs/wend-v1.md` — tech stack one-line update
- `docs/notes/on-device-ai-notes.md` — Cross-platform integration section rewritten; model landscape updated with framework note; commonMain interface now exposes systemInstruction/userMessage split (more honest to both LiteRT-LM and llama.cpp's native shapes)
- `docs/handovers/session-2-prototype-llm.md` — framework name, model file format, source, gotcha-capture instruction
- `docs/plans/archive/session-2-prototype-llm-plan.md` — Section 2 rewritten against LiteRT-LM API; Sections 3, 4, 6 small updates; concrete steps 1–4 updated; assumptions/risks updated; `buildPrompt` now returns `PromptParts(systemInstruction, userMessage)` instead of a single concatenated string

**What's marked "VERIFY in Session 2"** (because the LiteRT-LM Android quickstart docs page was still thin):
- Exact resolved artifact version
- `Message.content` accessor exact shape
- `Backend.CPU()` exact symbol for the fallback path
- minSdk requirement (not stated in the docs page reviewed)

**Material worth using in the eventual writeup:**
- The deprecation pivot itself is a story. Pip got rewritten before being born. In the Pip-voice narrative: *"They told me I'd be born with MediaPipe. Then they read the docs again."*
- The honest acknowledgment of "AI-assisted scoping" gets stronger with this — the AI helping plan the AI app caught the deprecation in time to avoid a wasted build session against the deprecated framework. That's a real workflow win worth documenting, not glossed over.
- LiteRT-LM's `systemInstruction` field is a small but real example of the framework being a *better fit* for what we wanted to do than the previous one. Pattern 4 stopped being rhetorical.
- The dev log itself now demonstrates the planning/implementation session-separation rule in action: an implementation-context finding routed back to planning context, planning docs updated, then handover back to implementation. Good content for the workflow part of the writeup.

**Things still to revisit (resolved):**
- ~~Will the dev log writeup be one post or two? Current lean: split into narrative + technical reference.~~ Confirmed two-post split.
