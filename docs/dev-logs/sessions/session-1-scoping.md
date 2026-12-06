### Session 1 — Scoping, naming, wizard config

**Started with three rough ideas:**
- Text-adventure AI Dungeon Master / roguelite
- Pocket Neighbor — location-based mini that has adventures and returns with stories
- AI expansion of an existing mood-journal app

**Reality-checked each against actual on-device LLM constraints** (small context windows, slow inference, state-tracking weakness). Picked Pocket Neighbor — slow async generation, short contexts, *personality from small-model quirks* rather than despite them. The text-adventure idea was the most exciting but the worst fit: maintaining game state across turns is exactly what small models can't do reliably.

**Scoped down for the test bench:**
- Text-only persona (no sprite — Pip's voice and the postcard artifact are the identity)
- Postcard / journal entry format, one per day, calm-tech pacing
- Generate-on-open, not background — skips WorkManager/BGTaskScheduler complexity for the prototype
- Four screens, four persona presets

**Three modes for Pip's daily adventure:**
- Local (~80%) — real Foursquare place nearby, grounded story
- Away (~10%) — invented far-flung destination from a curated pack, narrated openly
- Mystery (~10%) — same as Away but hidden behind a "guess where Pip went" affordance

Same first-person voice across all three. The conceit that *Pip really goes* is load-bearing. Initially framed Away as "Pip's daydream" — corrected: the moment Pip is fantasizing, the mini becomes passive and the postcard loses its weight. Pip really went to Rome. You're asked to accept the fiction the way you accept Toy Story.

**Key technical pattern: curated fact sheets for Away/Mystery.** Small models hallucinate factual details ("pasta near the Eiffel Tower"). Mitigation: keep a curated pack of ~30-50 iconic destinations, each with a fact sheet (sensory details, food, language phrase, landmark). Inject as hard constraints into the prompt. LLM writes Pip's *narrative voice*; fact sheet provides the *facts*. Hybrid engine + LLM pattern, applied to mobile narrative gen.

**Key technical pattern: structured preference profile, not history-in-context.** Small models can't hold meaningful conversation history. Maintain a structured profile *outside* the LLM (weighted tags + ~5 specific memories), feed in as 2-3 short prompt lines. Updates happen via a second small LLM extraction call on user save/dismiss — not by stuffing history into context.

**Key technical pattern: generate-twice, score, pick better.** Single postcard/day means a dud has nowhere to hide. Cheap safety net.

**Naming process** (worth writing up — turned into an interesting brand-design micro-journey):
- Started broad (Postmark, Wander, Jaunt, Outpost...)
- "Outpost" was rejected on character grounds — Pip visits, doesn't camp.
- User pushed for niche distinctive words with brand-recognition potential.
- Explored Pootle → Bimble → Gallivant → Wend.
- Landed on **Wend** (Old English: *to go on one's way*). Short, timeless, low-collision, brand-able at any size.
- Happy accident: Pip + Wend = Tolkien-adjacent warmth (Pippin Took). Kept as background tonal influence only, never explicit — explicit reference would invite IP friction and feel derivative.

**KMP wizard configuration landed on:**
- Android + iOS targets only
- Shared Compose Multiplatform UI
- Tests enabled
- No desktop, no web, no server (each adds maintenance for no product payoff; can be added later if v2 needs them)

**Positioning clarified mid-session:** this is not a personal-use hobby project. It's a solo-dev *exploration of on-device AI in KMP*, captured as a portfolio piece — the writeup + reusable methodology is the deliverable, not the shipped app. Wend is the test bench for the exploration; whether Wend is ever released as a real app is a downstream decision, separate from the investigation. *(Originally also pulled crash reporting / analytics / store-listing polish into scope as ship-side concerns; later sessions reframed the work as a feasibility investigation, and those production-hygiene items moved out of investigation scope. See [docs/investigation.md](../../investigation.md).)*

**Blog voice locked in: written as Pip.** The narrative writeup will be structured as a sequence of postcards from Pip about being built. Voice mirrors the app. Technical depth lives in the [on-device AI notes](../../notes/on-device-ai-notes.md) (linked, not inlined) so substance isn't obscured by charm. Two-post split confirmed: Pip's narrative (high shareability, brand-building) + standalone technical reference (SEO, depth-for-devs).

**Spec-driven dev principles synthesized** from Claude Code's [official best practices](https://code.claude.com/docs/en/best-practices):
- Context-appropriate planning, not spec-everything. Specs for non-trivial features, plan mode for risky changes, just-do-it for small/clear scope.
- CLAUDE.md must be short — every line passes the "would removing this cause a mistake?" test.
- Interview pattern reserved for *per-feature* scoping, not for re-scoping Wend overall (the spec exists).
- Every meaningful task ends with something verifiable: build, test, screenshot, documented sample.
- "Update CLAUDE.md so you don't repeat this" as the default response to correction.
- Subagents for codebase exploration to protect main context.
- Adversarial subagent review against the plan before claiming non-trivial work done.

**Project structure landed:**
- `CLAUDE.md` at repo root — short, references specs/notes via `@` paths.
- `docs/specs/` — durable design docs (wend-v1.md).
- `docs/dev-logs/` — this file.
- `docs/notes/` — on-device AI reference, growing through the build.
- `docs/handovers/` — between-session briefs for fresh-context execution.

**KMP wizard run successfully.** Project scaffolded at `~/StudioProjects/Wend/` with Android + iOS + shared modules, Compose Multiplatform shared UI, tests enabled, no desktop / web / server.

**Session 2 work decided:** test the LLM in minimal isolation before building app framework. Reasoning: Gemma 3 1B quality is the foundational unknown. Other components are well-trodden ground. Cheapest way to answer the foundational question is a throwaway test harness on Android only. Detailed brief in [`docs/handovers/session-2-prototype-llm.md`](../../handovers/session-2-prototype-llm.md).

### Material worth using in the eventual writeup

- **The reality-check process for what small on-device models can actually do** — most posts about on-device AI under-discuss the state-tracking weakness. This is the genuinely useful thing to share.
- **The structured preference profile pattern** — non-obvious, generalizable, deserves its own subhead.
- **The Mystery mode + curated fact sheet pattern** — turning small-model unreliability into a *feature* (it's a guessing game, "hallucinated" details are clues or red herrings) is the kind of design insight that travels.
- **The conceit-is-load-bearing point** — "Pip really goes" vs "Pip daydreams" is a copy-and-fiction decision that small-model app designers don't talk about enough.
- **The naming micro-journey** — turning the brand-design process into a short narrative is a relatable hook even for non-technical readers.
- **KMP shared UI on iOS in 2026** — concrete experience report is valuable; most posts are still hedging from when it was experimental.

### Things to revisit / open threads

- Will the dev log writeup be one post or two? Current lean: split into narrative (this file → blog post) + technical reference (on-device AI notes → standalone guide). Decide once we have material.
- Honest acknowledgment of the AI-assisted scoping process in the post. Pretending the dev planned it solo would be dishonest *and* miss the most timely hook.

### Open questions to capture during build

(populate as the build raises them)

- Real on-device inference speed numbers for Gemma 3 1B on a mid-tier Android phone (Pixel 6a-class)
- Real iOS inference speed numbers via llama.cpp
- Real Foursquare data quality observations in a rural UK location
- Quality scoring rubric numbers — what threshold actually correlates with "good" postcards
- Persona prompt iterations that worked vs didn't
- LiteRT-LM `Backend.GPU()` vs CPU on mid-tier devices — which is more reliable, which is faster
