### Session 1.7 — Lock break: collapse to one mode, persona as voice-only, real Overpass in the prototype

**Trigger:** Session 2 implementation had started — LiteRT-LM 0.12.0 wired, model on device, build green — but the implementation agent flagged back to planning context with three questions that, taken together, were too big to absorb during implementation:

1. *What weight should Local vs Away actually be?* Saturation concerns surfaced.
2. *Should the world coordinates list really be 30–50 curated entries?* The implementation work of building it felt premature.
3. *Should the prototype hand-author menu fixtures, or use the real Overpass API right now?*

Plus a new project memory file the implementation agent surfaced — `project-persona-voice-only.md` — needed to be reconciled with the spec/plan that still had personas shaping selection ("Wanderer goes further on average").

The "lock" declared in Session 1.6 was a stronger commitment than the design actually was. Coordinate selection and persona behaviour were both under-specified. Re-opening planning context briefly to settle these was correct under the engineering-bar rule (no rework once locked, but pre-code is still pre-code).

**Decisions made this round:**

- **Drop Local mode entirely.** Weight is now 90% Anywhere / 10% Anywhere with the Mystery reveal. The "pocket discovery agent" angle is gone; Wend is purely the tiny-diarist product. No location permission asked at onboarding.
- **Working tagline: *"Pip's grand day out."*** (User: *"If every day is grand, is any?"* — accepted philosophical risk.)
- **Mystery becomes a user-controllable toggle** in Settings. Default ON → 10% of days are Mystery. OFF → 100% reveal. Mystery is opt-in delight, not forced.
- **Anchor + jitter mechanism confirmed.** Anchor list scope for v1: **UK only — cities + national parks + places of interest**, ~50–100 entries when complete (seed of 8 for the prototype). Other countries are post-v1 expansion; the mechanic is identical.
- **Persona is voice-only.** Memory file `project-persona-voice-only` promoted to the spec, CLAUDE.md, and the plan. Persona varies vocabulary, sentence rhythm, what details Pip notices. Persona does NOT vary Pip's activities, places, or menu selections. The LLM picks freely; the persona colours the narration after.
- **Replace the "Regular" archetype with "The Diarist."** Regular assumed Local-mode repetition ("knows the neighbourhood"); doesn't work in 100% Anywhere. Diarist is voice-coded (careful, small-detail-observant, short sentences) and travels.
- **Latency is a feature, not a cost.** ~1s probe + ~10s inference feels like Pip is actually out there doing things. The wait makes the postcard feel earned.
- **Move to real OSM Overpass in the prototype.** This is the biggest plan change. The original plan had hand-authored menu fixtures resembling preprocessed OSM data — user's pushback: *"make the location real so it accurately mimics how we'd give Pip the prompt."* Right call. Costs ~30% more Session 2 work (minimal Overpass client + tag preprocessing + UK anchor seed list). Benefit: prototype validates the *whole* pipeline (anchor → Overpass → preprocessing → LLM picks + narrates), not just the LLM piece. OSM preprocessing quality is now under test alongside model quality.

**Session 2 implementation findings flowed back into the plan:**

- LiteRT-LM **0.12.0** is the resolved version on Google Maven. Captured in plan + CLAUDE.md.
- Build gate is green against AGP 9.2.1 + Kotlin 2.4.0 + KMP plugin 9.2.1.
- Test device specs captured: OnePlus 6T (ONEPLUS_A6013), Android 11, arm64-v8a, ~9.4 GB RAM.
- Real LiteRT-LM 0.12.0 API surface, verified via `javap` against the live AAR — corrections vs. the plan's documented assumptions. Initial documentation in this entry called `Message.contents` "a list" which was half-right; corrected in a follow-up planning round once the implementation agent worked the actual code shape:
  - **`ConversationConfig(systemInstruction: Contents, ...)`** — typed `Contents`, not `String`. Wrap with `Contents.of(s)`.
  - **`Message.contents: Contents`** — a single wrapper, not a list. The `List<Content>` lives one level deeper at `message.contents.contents`. `Content` is a sealed class with subclasses `Text` / `AudioBytes` / `AudioFile` / `ImageBytes` / `ImageFile` / `ToolResponse`; only `Content.Text` exposes `.text`. So extraction is `message.contents.contents.filterIsInstance<Content.Text>().joinToString("") { it.text }`.
  - `Backend.GPU()` no-arg; `Backend.CPU(numOfThreads?)` optional thread count.
  - `Conversation.sendMessage(String)` is the sync overload.
  - **`Conversation.cancelProcess()` exists** — the plan's "no Cancel button because native inference can't be cancelled from Kotlin" was wrong. Still keeping no Cancel button in the PoC (UX clutter for marginal benefit), but it's now a UX choice, not a technical limit.
  - **`BenchmarkInfo.lastDecodeTokensPerSecond`** is a non-nullable property on Conversation post-call. **Drop the word-count proxy** for tokens/sec — use the real number. Pre-warm-up value (0.0? NaN?) is unverified — Session 2 should capture what it returns before the first generation.
- New project memory: `project-persona-voice-only.md`. Reconciled into spec/plan/CLAUDE.md.

**Docs updated in this planning round:**
- `docs/specs/wend-v1.md` — three modes section collapsed to one + Mystery toggle; weight 90/10; persona-as-voice-only section; "Diarist" replaces "Regular"; adventure-data section rewritten around anchor+jitter+Overpass+Nominatim with attribution + self-hosting note; Mystery section reframed as UI toggle; onboarding loses location permission; rural-fallback simplified to "no rural case in v1"; open-questions and build-order lists realigned
- `docs/plans/archive/session-2-prototype-llm-plan.md` — Section 2 rewritten against verified LiteRT-LM 0.12.0 API (Message.contents iteration, BenchmarkInfo for real tokens/sec, GPU→CPU fallback); Section 4 swaps hand-authored fixtures for `OverpassClient` + `UkAnchors.seed`, removes Mode enum, replaces Regular with Diarist, codifies persona-as-voice-only; Section 6 UI updated to surface the menu + real metrics; concrete steps reflect already-done LiteRT-LM bringup and add Overpass client work; file map gains `OverpassClient.kt` (six files now); verification adds raw-Overpass-JSON capture; sample matrix recalculated for 4×8×2 = 64 cells
- `docs/handovers/session-2-prototype-llm.md` — goal restated for full-pipeline validation; in-scope adds Overpass client + UK anchor seed; out-of-scope drops the hand-authored fixtures language and lifts Nominatim into Session 3; order of operations updated to reflect work-done-so-far; patterns-to-apply gains the persona-voice-only line
- `docs/notes/on-device-ai-notes.md` — Cross-platform integration section gets the verified LiteRT-LM 0.12.0 API specifics (contents iteration, cancelProcess, BenchmarkInfo)
- `CLAUDE.md` — conceit section reflects the one-mode world; new Persona Discipline section (voice-only); LLM integration reminders gain the verified API specifics

**Material worth using in the eventual writeup:**
- The persona-as-voice-only realisation. Small models can't reliably make persona-consistent preference judgments; they can reliably vary voice. The honest framing flowed through the whole design. Worth its own subhead.
- The lock break itself. Declaring "lock" felt right in 1.6 but coordinate selection was a placeholder. Honest commentary on knowing when you're actually settled.
- The "Pip's grand day out — if every day is grand, is any?" framing. The product accepts the philosophical risk that daily delight may be self-defeating, and ships anyway because the alternative is no delight.
- The shift from hand-authored fixtures to real Overpass. The user's instinct — "test the real thing" — is a small but important methodology point about prototype design: when a guess is cheap to remove, remove it.
- The Session 2 API findings illustrate the cost of writing detailed plans against thin docs. The plan was right structurally and wrong on three specifics (`Message.content`, `cancelProcess`, tokens/sec proxy). Honest acknowledgement of this in the writeup beats glossing.
- Latency-is-a-feature. Most "AI" products race to lower latency. Wend embraces it as part of the storytelling — Pip is out doing the thing. Worth a paragraph.

**Lock re-declared.** Coordinate-selection mechanism is now real design, not placeholder. Persona behaviour is real design, not "we'll figure it out." Real Overpass is in the prototype scope. Next event in this dev log is Session 2's measurement entry: real samples, real numbers, real evidence on whether on-device 1B can produce reliable narrative output at all (Q1 of the investigation).
