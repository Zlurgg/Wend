---
name: project-clue-task-framing-steers-confab
description: "Clue task framing steers Bonsai's confabulation — \"point at this place\" invents a town origin; \"write what you saw there\" narrates faithfully"
metadata: 
  node_type: memory
  type: project
  originSessionId: d5255be7-11da-4e17-8b79-aee494515d2e
---

S76 (Test 1, clue-generation read on Bonsai-4B-Q1_0): the **town-tier clue task wording** decided whether
the model confabulated. First draft asked for "one hint **pointing at this specific place**" → the model
reflexively invented a **town-origin myth** ("The town was built on the remnants of a 19th-century water
tower / a historic railway line") and *ignored* the gold fed facts (Roppongi's Mohri Garden killifish that
bred in space). Rewording to the opener's **narrate-the-thing** register — "Pick ONE real thing from below
and write one or two sentences on what you saw there" — killed the origin-confab completely: every town
clue then narrated a real fed listing faithfully (Roppongi finally used the killifish fact).

**Rule: keep clue tasks in the narrate-the-thing register** — describe a real fed thing, don't ask the
model to "point at / explain / place" the location (that reflex reaches for origin stories it invents).
The S71-L1 "narrate fed listing descriptions faithfully" win holds for clues *when the task doesn't invite
origins* — the earlier apparent failure was a PROMPT gap, not a capability gap.

Same session re-confirmed the prompt style (user corrections): **simple directives, no justification of
our reasoning to the model, no invented recipient** ("a friend") — voice is the model's own output or it
locks ([[feedback-prompts-instruct-not-explain]], [[project-persona-voice-only]]). Paired with
[[project-1bit-vivid-detail-hijack]] (the feed-ordering finding from the same read).

**S76 refinement — the FINAL clue task = a GROUNDING RAIL, not "headline".** Tested a "build around the
most distinctive thing" (headline) task: it over-stripped prose to a plaque AND confabulated specifics on
thin prose (USA invented "fermented mustard… elders"). "Headline" is the wrong description; **"grounded"
is right** — every concrete detail must trace to a fed fact. Winning task: **"Using only the details below,
write a sentence or two — real specifics, no invented details, no generic scene-setting."** Town tier adds
**"pick one thing"** (else it tour-dumps every listing and leaks the town name embedded in one). This kills
BOTH confab and vagueness without prescribing voice (voice stays the model's output). **Rich AND grounded
is achievable but gated on DATA density**, not the prompt (Germany's dense facts → rich+true; USA's thin
facts → true-but-dry). Recipe generalizes 13/14 (country/region/town). The lone failure (California region)
is a data-shape problem, not a task one — see [[project-1bit-vivid-detail-hijack]].

## Detail carried in the index (moved here S82)

S76: town clue "point at this place"→invented town-origin myth; "write what you saw there"→faithful narration. Keep clue tasks in the narrate-the-thing register; S71-L1 holds for clues when the task doesn't invite origins. Confab-free clue tiers on Bonsai (country/region/town all GO, Test 1).
