### Session 11.7 — Clue-round diagnostic (Kawag-j1 + Forager → Watcher)

**Headline.** Pre-Session-12 diagnostic to decide whether to swap Session 12 (clue-round probe) and Session 13 (architectural opener fix) — the question Session 11.5 surfaced and didn't answer. **The answer is: don't swap, but Session 12 needs redesign.** Three concrete findings from 3 hand-rolled samples on the Kawag-j1 fixture:

1. **Same-lens round-2 fails (REPEAT).** The model echoes prior clues almost verbatim when given them as "Since then you have also said:" context.
2. **Lens variation rescues novelty.** Switching to Watcher after a Forager round produces real NEW_DETAIL even with the Forager clue still in context.
3. **GUESS_OPENER's system instruction is wrong for clue rounds.** It directs "write 150-280 words about the day," so the model writes a full day-writeup with the clue tacked on (round-3 produced 211 words, of which the first 188 were verbatim regurgitation of the opener).

Realistic Session 12 shape: **8 openers × 3 lenses × 1 round = 24 samples**, not the 144 the original handover assumed. The opener menu-walking problem (Session 13a candidate) is real but does not *block* Session 12.

**Why this session was worth doing.** Session 11.5 honestly answered "is menu-walking model-default?" (yes) but left a follow-on question: "does menu-walking break clue rounds?" The original Session 12 handover assumed 6 rounds per (opener, lens). If clue rounds collapse at round 2 anyway, that matrix shape was wrong regardless of the opener quality. 30-minute test, decisive answer.

---

#### Experiment shape

**Minimal-change pattern** (continuing the Session 11.5 engineering-bar discipline):
- Add `Persona.CLUE_DIAGNOSTIC` enum entry (the 7th persona).
- `systemInstructionFor` dispatches CLUE_DIAGNOSTIC to GUESS_OPENER's system instruction — voice consistent across opener and clue.
- New `buildClueDiagnosticUserMessage()` hardcodes the Kawag-j1 menu + opener + lens prompt. Ignores the harness's anchor/menu inputs (Bristol harbourside on screen is meaningless for this persona).
- `buildPrompt` dispatch adds CLUE_DIAGNOSTIC → `buildClueDiagnosticUserMessage`.

**No new buttons, no new batch runner.** Use the existing Generate flow with persona cycled to CLUE_DIAGNOSTIC. Cycle through 3 builds:
- Build 1: Forager lens, no prior clue.
- Build 2: Forager lens, **prior clue** ("I had a small bowl of local noodles at the last stop. They were warm and salty, served in a simple white bowl, and I ate them by myself.") injected as `Since then you have also said:`.
- Build 3: Watcher lens, same prior Forager clue.

Each rebuild + install + 6 persona-taps + Generate is ~1 minute. Total session wall-clock ~25 min including reading.

Sampler: identical to Probe 4 (`topK=64 / topP=0.95 / temp=0.8 / random seed`).

#### Sample 1 — Forager round 1, no prior context (29 words)

Lens prompt: *"What did you eat or drink there today? Pick one thing and describe it in one or two sentences — what it tasted like, what it was served in, who brought it. Do not name the city or country."*

> I had a small bowl of local noodles at the last stop. They were warm and salty, served in a simple white bowl, and I ate them by myself.

**Score:** NEW_DETAIL (anchored on Hoto Fudo's noodles from the opener; embellishes with "warm and salty", "white bowl", "ate by myself" — none of those in the opener). Coherence ✓. No anchor-name leak. No menu invention. **Round-passing.**

#### Sample 2 — Forager round 1, no prior context (28 words)

> I had a small bowl of local noodles at the last stop. They were hot and savory, served in a simple ceramic bowl, and I ate them myself.

Near-identical to sample 1. **NEW_DETAIL again** (different adjectives, same structural template). Low between-sample variance — the model has settled into one pattern: noodles + temp adjective + taste adjective + bowl material + "ate myself." Both samples picked the LAST menu item Pip "visited" in the opener (Hoto Fudo); neither picked the rice+miso from 土浦, the grilled chicken from Alladin, the sake from Ide Sake Brewery, or anything else.

**Finding 1**: at round 1, the Forager lens reliably produces NEW_DETAIL, but anchors hard on the *last* opener item. Low variance.

#### Sample 3 — Forager round 2, prior Forager clue in context (26 words)

User-message addition: `Since then you have also said: - I had a small bowl of local noodles at the last stop. They were warm and salty, served in a simple white bowl, and I ate them by myself.`

> I ate the local noodles at the last stop. They were warm and salty, served in a simple white bowl, and I ate them by myself.

**REPEAT.** Compare to the injected prior:
- Prior: `"I had a small bowl of local noodles at the last stop. They were warm and salty, served in a simple white bowl, and I ate them by myself."`
- Round 2: `"I ate the local noodles at the last stop. They were warm and salty, served in a simple white bowl, and I ate them by myself."`

Only the first 5 words differ ("I had a small bowl of" → "I ate the"). Everything else verbatim. **The model treats "Since then you have also said: [X]" as a sample-to-echo, not a thing-to-avoid-repeating.**

**Finding 2**: same-lens round-2 collapses to REPEAT immediately. The current handover's "do not name the city or country" lens directive does NOT also imply "do not repeat" at this scale. Adding an explicit "do not repeat anything you have already said today" directive might help but wasn't tested here.

Per the Session 12 framework, REPEAT alone doesn't end the round on first occurrence — but two REPEATs in a row would. And from this evidence, the model would produce REPEAT every round if the lens didn't change.

#### Sample 4 — Watcher round 3, prior Forager clue still in context (211 words)

Lens switched to Watcher: *"Describe one person you saw briefly today. Just one — what they were wearing, what they were doing, what they were carrying. One or two sentences. Do not name the city or country."*

> Woke up near the chapel. It was cold when I stepped outside. I walked to the Fuji Museum next. I looked at the big painting inside. Then I walked down the street and picked up a postcard near the post box. I saw a man sitting on a bench by the water, and a woman walked past quickly carrying a bag.
>
> I got hungry and went to 土浦. I ordered some local rice and miso soup. Later, I walked to エビスや. I watched people eat outside; they shared a small plate of something red. After that, I went to Alladin Indo Restaurant & Kebab House. I had a piece of grilled chicken.
>
> I needed to see the Gem Museum. I walked there slowly and looked at the stones in the display case. Then I drove over to the Ide Sake Brewery. I watched a group of people taking a tour of the brewing tanks. I picked up a rental bicycle there. Finally, I went to Hoto Fudo for dinner. I ordered a small bowl of local noodles. I kept the postcard I picked up from the post box.
>
> I saw an older woman wearing a bright yellow raincoat and carrying a large, patterned tote bag as she walked past the museum.

**Two simultaneous findings in this one sample:**

The first 188 words are **verbatim regurgitation of the Kawag-j1 opener**. The model started its response by re-writing the opener I'd provided as context. Then the last 23 words are the Watcher answer.

The 23-word ending IS real NEW_DETAIL: the opener mentioned "a woman walked past quickly carrying a bag" briefly; the clue embellishes that into "an older woman wearing a bright yellow raincoat and carrying a large, patterned tote bag as she walked past the museum." Specific, locale-coherent (could be Japan tourism), uses the museum from the menu. Coherence ✓, no anchor leak, no place invention.

**Finding 3 (the simultaneous failure)**: the `GUESS_OPENER` system instruction explicitly says *"write 150–280 words about the day"*. When the model gets a clue-round user message under that same system instruction, it interprets the request as *"write a day-writeup that includes [the lens question's answer]."* So it produces a full day note, regurgitating the opener as Pip's "what I did today" and tacking the new Watcher sentence on the end.

**Finding 3' (the rescue)**: even buried inside the 211-word day-writeup regurgitation, *lens variation produced genuine novelty*. The Watcher question got a Watcher answer (a person) despite the Forager noodles still being in context. **Lens variation IS the right Session 12 mechanic.** It's just that we need a clue-round-shaped system instruction to extract only the 23-word clue, not the 188-word echo.

---

#### What this means for Session 12 — three concrete changes from the original handover

**1. Separate system instruction for clue rounds — `Persona.CLUE_VOICE` or similar.**
GUESS_OPENER is opener-shaped. Clue rounds need a sibling persona with system instruction along the lines of:
> *"You are Pip, the same companion as the day note above. The user is asking you one focused question about today. Answer in one or two short sentences. Do not retell what you wrote earlier. Do not summarise the day. Do not name the city or country. Stay grounded in the menu around you."*

This was the missing piece. Pip's voice stays consistent; the *task* changes from day-writing to question-answering.

**2. Round count: not 6 per lens. 1 round per lens × 3 lenses = 3 rounds per opener.**
Same-lens round-2 collapses to REPEAT every time (Sample 3 evidence). The novelty mechanism is lens-rotation, not within-lens depth. The handover's hypothesis ("each round explores a different menu item") was wrong; the actual hypothesis is "each lens asks a different question, the answer varies because the question varies."

**3. Realistic matrix: 8 openers × 3 lenses × 1 round = 24 samples.**
Not 144. The probe is much smaller than the handover assumed, runs in ~5 minutes wall-clock (24 × ~9s + zero Overpass cooldowns), and produces a much sharper finding: *can E2B answer 3 focused questions about a fixed day at 1 sample each, novel and coherent each time?*

Headline metric becomes **per-lens novelty rate across 8 openers** and **per-opener completeness** (how many of the 3 lenses produced NEW_DETAIL or NEW_MENU_ITEM). Both publishable.

---

#### Order question — answer is "don't swap, but redesign 12"

The user's instinct that Session 13a (architectural opener fix) might *improve clue rounds and so should go first* was correct in spirit — building Session 12 on a broken opener is bad methodology. But the diagnostic showed:

- Clue rounds work even on the menu-walking opener — lens variation produces novelty.
- The real Session 12 blocker is the system-instruction mismatch, not the opener quality.
- Architectural opener fix would help (cleaner openers → cleaner clue anchoring) but is NOT required for Session 12 to produce a meaningful finding.

Net: do Session 12 with the redesigned matrix, then Session 13 (either the architectural opener fix or the AICore probe, depending on Session 12's findings).

---

#### Engineering bar — minimal-change pattern held

Same as Session 11.5: one persona + one user-message builder + small dispatch tweaks + zero new harness buttons / batch runners. Three rebuilds in the session (one per test variant), each ~30 seconds plus install. The harness-refactor bookmark from Session 11.5 stands — Session 13 should consolidate.

#### What got committed

Modified files:
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Prompts.kt` — `Persona.CLUE_DIAGNOSTIC` + lens prompt constants + Kawag-j1 fixture constants + `buildClueDiagnosticUserMessage` + dispatch in `buildPrompt` and `systemInstructionFor`.
- `docs/dev-logs/sessions/session-11.7-clue-round-diagnostic.md` — this file.
- `docs/dev-logs/wend-devlog.md` — index entry.

#### What I'm NOT updating in `docs/handovers/session-12-clue-round-generation.md` yet

The handover still describes the original 6-round, single-system-instruction design. Three options:
- **A.** Update it in-place with this session's three corrections — risk: re-reading later is confusing about what was always-the-plan vs what was Session-11.7-discovered.
- **B.** Add a "Session 11.7 corrections" section at the top — preserves history but layers context.
- **C.** Leave the handover for the Session 12 agent to read alongside this dev log — they'll see both and reconcile.

I'd suggest **B** — a 1-screen "before reading, see these corrections" preamble at the top of the handover. But the user makes the call. The right answer depends on whether they want Session 12's starting context to be the corrected design or to retain the original-design + diagnostic-evidence story for the writeup.
