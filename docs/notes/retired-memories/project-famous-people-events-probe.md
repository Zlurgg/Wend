---
name: project-famous-people-events-probe
description: "Famous-people/events as a clue source — probed S57, DON'T build a Wikidata lens; the good version (statues/festivals) is already in the data we fetch"
metadata: 
  node_type: memory
  type: project
  originSessionId: 17ede33f-f3e9-4597-9833-a16c5460fd59
---

> **RETIRED S82 — not wrong, no longer in live use.** A **"don't build this"** record from S57, and nothing has proposed rebuilding it since. The conclusion (P19 is wrong-signal / leak-or-obscure; the good version is already in the data we fetch) lives in the S57 session file.


Bench spike S57 (2026-07-14). The user's parked idea (S54→S55 handover): use famous people / events as a
new clue axis. **Live-probed the 10 spike anchors against Wikidata; finding = don't build a dedicated
Wikidata people/events source.**

**What the data holds:**
- **Notable people via reverse P19 "born here"** (needs the heavy `query.wikidata.org` SPARQL path, not our
  cheap REST P17/P37 client): returns real names, but it's the **wrong signal** — the people a place is
  *known for* usually lived/worked/died there, not were born there (Cambridge MA → a dogsled musher, not
  Harvard/MIT; Baltimore → two actors, not Poe/Babe Ruth). And it's **leak-or-obscure with almost no
  middle** ([[feedback-answer-leak-definition]]): either too obscure to be a clue (Torunn Janbu) or a
  giveaway (Lee Hsien Loong → Singapore). Plus **district mismatch** — P19 is on the CITY item, but half our
  anchors are districts (Hong Kong/Eastern, Baltimore/Fells Point), so a person points coarser than our
  other clues.
- **Events via P793 "significant event"** (cheap forward claim): essentially **empty** — 9/10 had none; Ko
  Tao's only one is "Koh Tao murders." Recurring **festivals** (the clue you'd actually want) aren't in
  Wikidata; they live in **Wikivoyage "Do"/"See" prose**, which we already parse.

**Why / How to apply:** don't spend Track-B effort on a famous-people/events Wikidata lens. The *good*,
conceit-safe version already flows through channels we fetch: **statues / memorials / "birthplace-of"
museums come through the buildings/See channel** (ARCHITECT narrates them today — amplify there for ~0
cost), and **festivals come through Wikivoyage listings**. "I saw a celebrity" openers are out (breaks the
conceit + confabulation; [[project-clue-gate-principle]]). Same lesson as [[project-linguist-signs-data-not-prompt]]:
probe the data before committing a lens — the reliable version is often already in hand.

## Detail carried in the index (moved here S82)

S57: don't build a Wikidata people/events lens; P19 "born here" is wrong-signal + leak-or-obscure + district-mismatched + heavy SPARQL, P793 events empty. The good version (statues/memorials via buildings channel, festivals via Wikivoyage) is already fetched.
