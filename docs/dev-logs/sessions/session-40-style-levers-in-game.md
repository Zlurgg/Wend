### Session 40 — style levers into the game + progressive reveal, win/give-up dialogs, two playtest bug-fixes

**On-device (Wend_E2B emulator, CPU); harness confirm-run + game wiring + live playtest + UX; 207 tests
green; 6 commits.** The S39 opener style-lever spike had wired Lever A + tense×person **in the harness
only**; this session confirmed the corrected run, brought the winners **into the playable game**, then —
driven by the playtest — pinned the person axis, fixed two real bugs the games surfaced, and added a
couple of game-feel changes. Read first: the OUTCOME box in
[`opener-style-lever-spike`](../../plans/opener-style-lever-spike.md); the run/pull/read reference:
[`opener-run-flow`](../../notes/opener-run-flow.md).

#### 1. The corrected ⑥ re-run — present recovered, person 100%

Re-ran harness **⑥ DOING-LED × VOICE** (32 UK cells, 0 errors) to confirm the S39 #16 regression fix (the
restored concrete "*climb* not *climbed*" present-tense example). **Both axes obey:**
- **Present-tense recovered** — ~13/16 present cells read clean present, **0/16 full past-collapse** (vs
  S39's 2/16-obeyed regression). The 3 "mixed" cells were all **REVERSE_CHRONO** (telling the day
  backwards is inherently retrospective → pulls toward past); still reads fine, fails benignly.
- **Person 100% pure** — every third cell has zero "I", every first cell zero "Pip". Third-person present
  reads charming *and* keeps the guess mechanic ("Pip grips the cold iron… They disembark at Llechwedd").

**Verdict: a genuine improvement on the S38 appetite×form baseline** — two obeyed variety axes (2 tense ×
2 person) + more in-media-res openings, no coherence or appetite cost. → wire it.

#### 2. Wired into `GameSession.generateOpener`

Added `doingLed = true` + a per-game **random tense/person draw** (drawn independently, unlike the
harness's `cellIdx%2` coupling, so all four combos occur), mirroring the S38 appetite×form wiring;
switched the recorder's writer-strategy label to the v5 doing-led-voice strategy. Crew stays hidden.

#### 3. The playtest correction — person pinned to FIRST (gender + the clue seam)

The live games surfaced two problems that **both** trace to **third person**, and the fix is the same move:
- **Third-person gendered Pip.** Whitstable (present/third) used **"he/his" ×11** for Pip despite the S39
  "they, never I" directive — Pip has no gender. (First-person openers have none; "she/her" hits there are
  *other people in the scene*, correct.)
- **The opener↔clue seam** (the untested coupling flagged pre-wiring): third-person opener ("Pip holds…
  **he**…") then first-person clue ("**I** tried a pint") reads as a voice jump within one game.

**First person is genderless (Pip = "I") and consistent with the always-first-person clue voice — so
keeping first always fixes both.** Decision: **the game pins `OpenerPerson.FIRST`** (tense {past, present}
stays the variety knob); **third stays a harness-only research axis**, now gender-neutralised (they/them,
never he/she). Re-played: first person everywhere, Pip never gendered, seam gone, **5/6 guessed correctly**.
The one short opener (St Ives, 126w) was **not a bug** — SNAPSHOTS × a thin place × length-tracks-material
(S28 lever E); it still solved. See [[project-persona-voice-only]] (voice is an output; here we *constrain*
it for the conceit) + [[feedback-answer-leak-definition]].

#### 4. Two playtest bug-fixes

- **The play-again session race (the real one).** A new game's opener **distiller** raced the previous
  game's still-tearing-down prefetch conversation — `createConversation` threw `FAILED_PRECONDITION: A
  session already exists` (LiteRT-LM allows one conversation at a time; `cancel()`→`cancelProcess()` is
  async, the `convo.use{}` that frees the native session runs seconds later). `GemmaEngine.generate()`
  had **no mutex** (only `load()` did). Fix: a **`generateMutex`** so a new call *waits* for the old
  conversation to release instead of crashing. This would hit the shipped PoC identically on Play-again.
- **The misleading error label.** That race surfaced to the user as *"OpenStreetMap having a moment,
  public overpass busy"* — a **stale label**: the game hasn't used Overpass since S16, and this wasn't
  even a fetch failure. Renamed `ErrorKind.OVERPASS_DOWN → MENU_FETCH_FAILED`, runner stage `"overpass"
  → "menu_fetch"`, with copy that no longer blames a service the game doesn't use ("Pip couldn't find
  their bearings…"). (`OverpassClient`/`LiveOverpassFetcher` stay — the *harness* still uses live
  Overpass for its batch button.)

#### 5. Game-feel changes (user-requested)

- **Progressive opener reveal** (ASKING phase) — the opener unfolds **one paragraph at a time** ("Read on
  · N more"), so you guess as the story comes; *"the earlier you get it, the better"* (a fictional bonus).
  Resets per game; the Reveal screen still shows the whole thing. Refactored `paragraphedOpener` →
  `openerParagraphs(text): List<String>`.
- **Reveal dialog on game-end** — a modal on **both** correct guess ("You got it! 🎉" + clue count) and
  **give-up** ("Pip made it home." + "Pip went to…" + encouragement), each offering **Next round** /
  **See the reveal**. Built in the existing paper/`OutlinedButton` style — no Material dependency.

#### Next session — the constrained live-Q&A spike (planned this session)

The most interesting idea to come out of the "what's the idle model doing?" thread: let the user **ask Pip
free-form questions**, answered **only from the day's retrieved material**, with a **deterministic honest
shrug** when the material doesn't cover it — a **gate-then-answer** structure (reuse the lens viability
gate) so E2B *structurally can't confabulate* on out-of-material questions. Kill-criterion driven,
harness-first; doubles as a PCC-pivot breakpoint vector (map where free Q&A stops confabulating as the
model scales). Plan (self-contained): [`live-qa-constrained-spike`](../../plans/live-qa-constrained-spike.md).
Feature ideas parked in [`android-showcase-poc`](../../plans/android-showcase-poc.md): pre-warm the next
game while idle, live Q&A, voice-to-text/TTS. Phase 4 (PoC polish) remains the other open thread.

Commits: `a5d5012` (wire levers + label tidy), `c618ec3` (generation mutex), `21832ab` (docs: run-flow +
Q&A plan), `ba43de3` (progressive reveal + win dialog), `a7d5e5f` (give-up dialog). Game JSONs local:
`docs/test-results/session-40-style-lever/` (gitignored). See [[project-persona-voice-only]],
[[feedback-answer-leak-definition]], [[feedback-judge-content-not-shape]], [[project-android-poc-interim]],
[[project-emulator-litertlm-constraints]], #16, #23.
