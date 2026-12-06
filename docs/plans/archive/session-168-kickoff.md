# S168 kickoff — plan the structured day (a planning session, branch `planned-day`)

> **On branch `planned-day`.** Trial: [`planned-day-trial`](planned-day-trial.md). Last session:
> [`session-167`](../dev-logs/sessions/session-167-reach-played-not-merged.md). **A planning session: the output is a plan doc, not
> a batch** (session separation). Nothing touches the main docs or `APPLE_DEFAULT`.

## Why (the user, S167)

**No merge; stay on the branch.** *"Letting it be unplanned opens up to randomness · we can't fix it on a per place basis, it's meant
to fit any random place we get dropped."*

**Where it stands:**
- **Reach** keeps the day local by cutting far pins, but the model still picks by **position**. Boggabilla's 77 km menu listing sat at
  the top and became the day.
- **Pinless openers go from 10% to 35%.**
- **How it went and reactions** gave three nulls as prompt asks (S165–S166). The only bar beats come from the feed handing over a
  consequence.

## The idea to plan (S167 §5)

**Split the opener into two calls:**
1. **Plan** — a structured call. The model picks the day: which stops, in what order, and one fed fact that changed it (and, if it
   earns a place, what Pip made of it).
2. **Write** — the opener, written from that plan.

**The model still chooses** (*AI-driven*), and the **code can check what it chose**. Geometry decides, the model never referees. This
is the general mechanism the user asked for: nothing per place.

## Questions the plan doc must answer

1. **The schema.**
   - Stops picked **by id from the fed items**, so a name cannot be invented, or free text?
   - Fields: stops, order, the changing fact (quoted from the feed?), a reaction field or not.
   - What does Apple's guided generation (`@Generable` / `DynamicGenerationSchema`) support? **Verify against current docs** (*verify
     current standards*).
2. **Where reach lives.** Choose from three:
   - (a) The code orders or cuts the candidates by distance before the plan call.
   - (b) The code gives the model distances between candidates.
   - (c) The code checks the plan's stops against each other (haversine) after the call.
   - Which of these is a rail that has to be earned, and which is *geometry decides*?
   - What happens to a plan that fails the check: re-ask, or ship? Mind *best-of-N is a ranker* ([`settled.md`](../notes/settled.md)).
3. **What the writer sees.**
   - The plan only, the plan plus the chosen stops' text, or the whole feed?
   - A smaller feed may cut recitation and length (reach is 1.27× longer). Say which row would show it.
4. **The famous landmarks.**
   - Where does the fame order go: candidate order in call 1?
   - How does S98's clue hold-back interact with a plan that picks?
   - The user's S167 worry stands: the day must not thin to co-op, bookshop, café.
5. **The infrastructure.**
   - `fm-writer` is text-only: it needs a schema request and a structured response, byte-checked against the iOS sim (S137 F5).
   - `AppleNarrator` (Swift) and `PlaceNarrator`; `FmWriterNarrator`; the JVM generator.
   - **The plan serialised in the record** (*a counter computed and never serialised is a defect nobody can count*).
   - Bonsai's route is untouched.
6. **The instrument before the arm.**
   - Count the plan step directly, before any prose: are its stops within a day's reach, and is its *changing fact* really in the feed?
   - Validate both directions on known answers (a new instrument is an unread instrument).
7. **The run.**
   - Control = the reach arm.
   - **n=12 steer first** (does the plan call pick reachable stops and a real hook?), then a paired n=30 on a fresh draw.
   - Pre-register the rows it could buy its win with: lifted fact, echo, register, length, pinless mush, and the fame of named stops.
   - Latency of two calls on device, measured, not asserted.
8. **The cheaper rival.** Is a feed-order arm (distance bands, fame within each, nothing removed) a baseline the plan arm must beat?
   It costs one sort and no second call.

## Read first

- [`the Apple verdict`](../notes/apple-foundation-model-verdict.md) — its decoder surface, the guardrail that fails closed.
- [`tuning-rules.md`](../notes/tuning-rules.md), whole — before any prompt, rail or fetch change.
- [`settled.md`](../notes/settled.md) — `ITINERARY_ATTEMPTS`, best-of-N.
- [`planned-day-trial`](planned-day-trial.md), and S163/S164's pin split (`OpenerPins.kt`).
- **No prior structured-output probe exists on the Apple route.** S78 was Bonsai driving a retrieval loop, a different question.

## Output

`docs/plans/structured-day-plan.md`: the design, the answers above, a draft pre-registration, and the S169 build step. **No batch,
no code.**

## Carried

- From S167:
  - `looping` missed Baltimore's 312-word loop (`tools.md`).
  - Far menu listings are never cut or ordered.
  - The S167 blind pages are unplayed (`docs/test-results/session-167/play/`, key in `play-key.json`).
- From S166: the prompt echo; timetable openers.
- From S164/S165: wrong-place far-pin clues; pinless suburbs as mush; clue-side recitation; back-and-forth; °C recited.
- On `main`: the clue-half arm, phone paragraphing, `post_batch_check.py`'s *Siam* false fail, the stale `ArmRails.kt:1014` comment.
