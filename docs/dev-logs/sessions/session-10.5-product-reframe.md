### Session 10.5 — Product reframe: verbal Geoguessr

**Not a measurement session.** A pivot session that happened between Sessions 10 and 11, in the conversation that followed reading the Probe 3 outputs. No code, no batch, no analysis tooling changes. The deliverable is alignment: spec + investigation doc + handover + memories updated to a new product framing before Session 11 starts coding against the old one.

**Headline.** The original product framing — calm-postcard-reader app where Pip writes a daily postcard the user saves or dismisses — fits the model's strengths poorly. The model is *reliably* grounded in real OSM menus (clues are real, never invented). The model is *unreliably* varied on prose quality (the residual reflex pool is real, two probes' worth of evidence). The model has *no problem* with multi-turn statefulness — that's untested but should work fine with LiteRT-LM's default stateful `Conversation`. Reading the Probe 3 outputs surfaced that **verbal Geoguessr** fits the model's strengths much better: read Pip's writeup, guess where Pip went, ask for clues if stuck. The reflex pool becomes wallpaper between locale-specific clues. The "save / dismiss" engagement loop becomes "guess / ask / guess again" which is 3-5× more engaging and more naturally suited to multi-turn LLM interaction.

**Why this matters for the investigation.** The branch is still about the same feasibility question — *how reliable a fully-offline on-device AI can be for narrative products* — but the framing changes which metrics are load-bearing. Under postcard-reader framing, prose quality + variety was the headline (and the residual reflex pool was the bottleneck). Under guess-mode framing, **locale-coherent clue density** is the headline and the residual reflex pool is wallpaper. The same model, the same prompts, the same outputs — different question asked of them.

This crystallises a methodology principle worth carrying forward: **design prompts for what the USER needs to extract from the output, not just what shape of output you want.** Recorded in `investigation.md` Process Nucleus as principle 9.

---

#### The pivot conversation

After Probe 3 batch + analysis landed (Session 10 commits), I shared the Probe 3 postcards verbatim. The user read them and offered a thought:

> verbal equivlant to geoguesser  
> daily story/postcard from Pip about their travels  
> you play where is Pip (marco polo style hot or cold by clicking on a google earth (or similar) globe  
> can ask the model for clues  
> so initial story and guess, clue round if they get it wrong and ask for clues  
> more user interaction with the model more engagment than just the daily story

The reframe was immediately compelling — the Forager Marrakech moment ("mint tea in a small ceramic glass… the wooden floor… dust motes hanging in the air") reads as a perfect Geoguessr clue, not as a quiet diarist entry. The same data, different product frame, much better fit.

Three substantive design conversations followed:

##### 1. Personas — collapse or keep?

Initial reaction: collapse to one persona (Forager-shaped, highest clue density). User pushed back:

> the one Pip persona fallback can contain useeful traits from all the Pips but can also be explictly designed for what it is doing, bit of push back a tweed jacket could be useful as a clue as it is a very UK thing or US to own as long as the model isn't just picking clothles at random (so I'm at an oasis in the desert with people in ski gear levels of nonsense) it could help, the personas could actually form the basis for clue generation (under the hood) we ask what were the people like, what foods did you eat, this may not work

That landed the dual-role split that's now load-bearing:
- **Opener:** unified single Pip absorbing Watcher's people-noticing, Forager's textures+food, Walker's movement. Not named as any.
- **Clue rounds (under the hood):** personas return as attention-domain prompts — "what did you eat?" / "describe one person you saw" / "how did you get there?" The user never sees a persona name; they see a clue.

This rescues Walker from its Probe 3 failure mode (Walker overlaps with the model's default chronological-walk mode). At the *clue-round* level, Walker isn't competing with default — the default is "write coherent prose"; Walker as a focused clue prompt asks for routing detail specifically. The model is in answer-the-question mode, not write-a-day mode, so the same prompt that failed at opener level should work at clue level. Session 12 tests this directly.

##### 2. Coherence-policing

The "ski gear at the desert oasis" worry is real. Small models *can* embellish past their menu. Two mitigations land:
- OSM-grounded menus give implicit coherence for free (a desert anchor's menu doesn't include ski rental).
- The opener prompt should explicitly direct: "details you describe should fit where you actually are."

If both fail, the guess game's premise breaks. So coherence-policing becomes a success criterion for Session 11's opener probe.

##### 3. Don't redact, design

User on the anchor-name-leak risk:

> we could actually filter the answer as we'd know it at that point but I'd rather not edit what the model is giving us

This is consistent with the investigation principle that post-processing (Lever 4 — post-gen rewrite pass) is "still reserved; only justified if 1, 2, 3' all fail." The right tool is prompt design — clue prompts shouldn't pass the anchor name into context; clue prompts should explicitly say "don't name the place." If the model leaks anyway, the scorer flags it and the round ends honestly. *Detect-but-don't-rewrite* fits the principle.

---

#### What changed in this session (docs only)

- **`CLAUDE.md`** — updated headline framing (Pip's writeups are the input to a guess game), updated The Conceit (Mystery is no longer a toggle), updated Persona Discipline to reflect the dual role, updated next-session pointer to `session-11-opener-refinement.md`.
- **`docs/investigation.md`** — added the post-Probe-3 reframe note in the "What comes out of this" section. Probe 1e (AICore / Gemini Nano) marked **deferred** in the probe menu — still the right probe for the family-deep question, but no longer the most informative next step. Probes 4 and 5 (opener refinement + clue-round generation) added as the new Session 11 + 12 work. Process nucleus gains principle 9 about designing for user-extractable content.
- **`docs/specs/wend-v1.md`** — Mystery is now the entire app, not a 10% toggle. Postcard screen → Guess screen. Core loop updated for guess→clue→guess. Personas section refactored for the dual role. Mystery toggle section retitled "The guess loop." Onboarding loses the persona picker. The explicit "not in v1" list updated.
- **`docs/handovers/session-11-manufacturer-foundational.md`** — deleted. The git history preserves the AICore probe design if/when it returns.
- **`docs/handovers/session-11-opener-refinement.md`** — new. Scopes the opener prompt refinement + harness UI cleanup + verbatim opener fixture capture for Session 12.
- **`project-persona-voice-only` memory** — updated to reflect the dual role: opener uses unified Pip, clue rounds use personas as attention-domain prompts under the hood.
- **`project-1b-reflex-pool` memory** — addendum noting the reframe changes which attractors matter (the residual pool is wallpaper for guess-mode), but the underlying finding survives.
- **`docs/dev-logs/wend-devlog.md`** — index line added for this Session 10.5 entry.

#### Decisions captured for future-me

- **Do not rerun the Probe 3 matrix under the new framing as a like-for-like comparison.** The reframe isn't a new prompt-iteration cycle on the same problem — it's a different problem. Session 11 starts fresh with the new prompt against the new success criteria.
- **The AICore probe is deferred, not deleted.** If Session 12's clue-round work hits a Gemma-family limit, AICore is the right next step. The handover lives in git history.
- **The investigation's research questions (Q1–Q5) don't change.** What changes is which probes are next and which metric is headline for each.
- **The hardware floor question (Q5) is on hold until Session 13+.** The interactive guess loop matters more right now.

#### What didn't change

- The conceit (Pip really goes — never imagined / dreamed).
- The constrained-RAG architecture (OSM menus, model picks + narrates).
- Pattern N selection mechanism.
- The scorer / picker / post-processor.
- The batch-runner test bench infrastructure.
- The 108-test / 9-suite green state.
- The investigation deliverable (methodology guide, breakpoint map, or negative finding).

Code state at Session 10.5 end: identical to Session 10 end. The branch is doc-only changes; the next coding session is Session 11.
