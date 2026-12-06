# Session 2 Handover — On-device LLM Prototype

## Goal

De-risk the foundational assumption: **can the full anchor → real-Overpass → Gemma 3 1B → narration pipeline, on-device on a mid-tier Android phone, produce postcards that are coherent, pick from real menu items without inventing off-menu places, and vary recognisably in voice across personas?** Test this *before* building real product UI, Nominatim integration, iOS `expect/actual`, or preference profile.

## Why this first

- The pipeline (anchor → OSM menu → LLM picks + narrates) is the entire product. If any link is weak — model bad, OSM preprocessing producing junk menus, hallucinations — Wend doesn't work.
- Compose UI, Nominatim, expect/actual are well-known territory and can wait.
- Real Overpass in the prototype (rather than hand-authored fixtures) validates the *whole* pipeline at once. The OSM preprocessing pass is genuinely under test alongside the LLM.

## In scope

- KMP project skeleton already exists; LiteRT-LM 0.12.0 is wired; Gemma 3 1B `.litertlm` is on the test device (OnePlus 6T). See plan Section 2 for the corrected API surface.
- Build `GemmaEngine.kt` against the real LiteRT-LM 0.12.0 API (Message.contents iteration, BenchmarkInfo for tokens/sec, GPU→CPU fallback) per plan Section 2.
- Build `OverpassClient.kt`: minimal HTTP client posting Overpass QL queries for a tag set around a bbox, parsing JSON, returning OSM elements. Plus `tagToPhrase()` template per plan Section 4. Plus `UkAnchors.seed` list (~8 hand-curated UK anchors covering cities, national parks, places of interest).
- Minimal test harness Compose screen: "Generate" button, anchor/persona/jittered-coord display, collapsible menu view, generated text, real metrics (duration, tokens/sec, hallucination flag).
- Implement the unified one-prompt-path scaffolding (`OsmMenu` + persona system instruction) using Pattern 1 from `docs/notes/on-device-ai-notes.md`. **Mode collapsed to one** — no Local/Away/Mystery branching in the prompt. **Persona is voice-only** — does not shape Pip's activities or choices.
- Generate 20+ sample postcards: random persona × random anchor → jitter → real Overpass query → menu → LLM. Track dud rate, menu-hallucination rate, and real tokens/sec.
- Capture samples + observations in `docs/dev-logs/wend-devlog.md`.
- Make and document a go/no-go decision on Gemma 3 1B.

## Explicitly out of scope (do NOT do yet)

- iOS llama.cpp integration (next session).
- `expect/actual` abstraction — Android-only this session, don't generalize before having two concrete cases.
- Nominatim reverse-geocode — use the anchor label directly as `placeLabel` for prototype framing; Nominatim integration is Session 3 work.
- Real preference profile updates — hardcode 1-2 example profiles.
- Real product UI / postcard styling — this is a test harness, not product UI.
- Mystery toggle UI / share affordance / image generation.
- Persistence beyond the JSONL sample file.
- iOS app target work of any kind.
- Onboarding, settings, scrapbook, anything visual beyond the test harness.
- Caching of Overpass responses (re-query every Generate is fine for the PoC and useful for variance observation).

## Pre-reading (read in this order)

1. `CLAUDE.md` at repo root — workflow and project rules.
2. `docs/specs/wend-v1.md` — what Wend is and why.
3. `docs/notes/on-device-ai-notes.md` — model landscape, KMP integration strategy, the 4 prompt patterns.
4. `docs/dev-logs/wend-devlog.md` — Session 1 context, material worth preserving, tone for writeups.

## Suggested order of operations

1. Read pre-reading docs in the order above (especially the dev log Session 1.7 entry — it captures decisions you need to honour).
2. ~~Steps 1–3 of the plan~~ — already done (LiteRT-LM 0.12.0 wired, model on device, build green).
3. Build `GemmaEngine.kt` against the **corrected LiteRT-LM 0.12.0 API** in plan Section 2 (Message.contents iteration, BenchmarkInfo for tokens/sec, GPU→CPU fallback). Hand-test via a one-shot debug call in `HarnessActivity.onCreate` before wiring UI.
4. Build `OverpassClient.kt`: minimal HTTP client (Ktor or stdlib), Overpass QL query for the tag set in plan Section 4, JSON parse, `tagToPhrase()` template. Test against the public Overpass instance with one anchor before integrating — eyeball the preprocessed menu, tune tags and template iteratively. Capture the iterations in the dev log.
5. Hand-curate `UkAnchors.seed` — ~8 entries: mix of UK cities, national parks, places of interest. Each: `(label, lat, lng, jitterRadiusKm)`. Plan Section 4 has the seed list to start from.
6. Implement the one-prompt-path `buildPrompt(persona, menu, profile)`. Write the four `Persona.systemFragment` strings — voice-only, locale-agnostic, hobbit-adjacent warmth as background influence (never explicit). Archetypes: Wanderer / **Diarist** (replaces Regular) / Flâneur / Eavesdropper. Iterate and capture.
7. Build `HarnessActivity` + `HarnessScreen` per plan Section 6. Add manifest entry with its own `LAUNCHER` intent-filter.
8. Click Generate 20+ times. Each click: random persona × random anchor → jitter → Overpass query → menu → LLM → output card + JSONL append.
9. `adb pull` the samples file. Paste into the dev log Session 2 entry with annotations: persona, anchor, jittered coord, duration, `mentionsMenuItem`, one-line quality observation. Capture 3–5 raw Overpass JSON responses + their preprocessed menus for the technical record.
10. Capture outputs verbatim in `docs/dev-logs/wend-devlog.md` Session 2 entry with quality observations.
11. Make the go/no-go call on Gemma 3 1B. Document the call and reasoning.

## Verification criterion (session is "done" when)

- 20+ generated postcards captured verbatim in `docs/dev-logs/wend-devlog.md` Session 2 entry.
- Each annotated with a quality observation (e.g., "good — distinct voice, persona shows", "dud — repeated phrase 3x", "broke conceit — used 'imagined'").
- Explicit decision documented: **"Continue with Gemma 3 1B"** OR **"Fall back to Phi-3.5 mini"** with reasoning.
- Real measurements logged: tokens/sec or end-to-end time per postcard, dud rate %, **menu-hallucination rate %** (`mentionsMenuItem = false`).

## Known unknowns to capture (these become content for the notes and dev log)

- Real inference speed on a mid-tier Android device — tokens/sec or end-to-end time per postcard.
- Dud rate at the basic quality bar.
- Whether the prompt patterns from the notes deliver in practice or need iteration.
- LiteRT-LM integration gotchas (dependency setup, Engine/Conversation API, GPU vs CPU backend, threading, memory). Capture verbatim — this is content for the writeup and the notes file (LiteRT-LM tutorials are scarce, which is the opportunity).
- How persona archetype variations actually show in output — do small models distinguish them?

## Patterns to apply (from CLAUDE.md, restated for emphasis)

- Pip *really goes* in all prompt scaffolding. Never "imagined", never "dreamed", never "in my head".
- **Persona varies voice and style only** — does not shape Pip's activities, places, or menu selections. The LLM picks from the menu freely; the persona colours the narration after. (Memorised as `project-persona-voice-only`.)
- System-prompt-style persona, not narrative backstory.
- The OSM menu IS the fact sheet — Pip picks from real options, never invents a place not in the menu.
- For each iteration (persona prompt or OSM preprocessing), save what worked and what didn't — both feed the on-device AI notes file.

## After this session

- Update `docs/dev-logs/wend-devlog.md` with Session 2 entry (samples + decision + numbers).
- Update `docs/notes/on-device-ai-notes.md` with real performance numbers, gotchas, lessons learned (fill in the placeholder sections).
- Update `CLAUDE.md` if any habits or mistakes surface ("update CLAUDE.md so you don't repeat this").
- Write Session 3 handover: depending on go/no-go, either iOS llama.cpp integration or Phi-3.5 mini fallback.

---

**Note to the agent picking this up:** You are running a foundational experiment whose only output is data and a decision. You are NOT implementing v1. Resist scope creep into UI polish, app structure, or anything beyond proving the model works at the required quality. If you find yourself building something pretty, you're doing the wrong work.
