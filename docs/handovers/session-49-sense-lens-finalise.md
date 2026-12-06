# Session 49 handover — finish the sense-lens map, wire the rotation, finalise the opener

> **Written at S48 close (2026-07-09). This session (S48) ran very long** — items 1/3/4 → a full
> temperature sweep → the D-stance → a failed de-tic → the register-break spike → and the real find, a
> **positive sense-lens "register knob."** All of it is **on-device tested (Wend_E2B) but UNCOMMITTED.**
> S49 does: **(a)** finish the sense-lens map, **(b)** wire the rotation, **(c)** finalise + commit.
> Two-track guardrail unchanged: this is the **game path** (bench/harness untouched).

## Where we are (one paragraph)
The itinerary opener (S47) is content-approved. S48 refined it and, chasing the "caveat 2" sensory-
register sameness, discovered that **E2B *can* be steered off its default prose register — positively,
in its own voice, no examples** — by handing it one sensory **channel** to foreground. That's the
session's headline and the thing S49 productises.

## Uncommitted state (all on-device verified; nothing committed)
Code (8 files):
- `harness/Prompts.kt` — **item 1** (LINGUIST words+gloss, don't name the language); **item 4**
  (`ITINERARY_STOP_CAP=6`); the **D-stance** (varied stop lead-ins in `GUESS_ITINERARY`); a **de-tic
  clause** (I-found-myself — **FAILED, revert it**, see below); the **register-break** spike enum +
  `registerBreakInstruction` (ABSTRACT/CONCRETE — done, findings captured); the **`SenseLens` enum +
  `senseLensInstruction`** (the keeper).
- `game/GameSession.kt` — **item 3** (`stripMarkdownEmphasis` also strips `***`); **temp knob**
  `ITINERARY_TEMPERATURE = 0.8` (swept, reverted — keep the const wired); `registerBreak` + `senseLens`
  dev fields, both appended to the itinerary user message; auto-start-off wiring untouched.
- `game/GameScreen.kt` — **auto-start disabled** (IDLE landing with dev buttons); **`BATCH_COUNT = 5`**
  (dropped for quick sense-lens probes — **restore to 20** for the finalise); the **Sense-lens toggle**
  (cycles NONE/SOUND/SMELL/SIGHT/TASTE/ACTION/TALK).
- 3 test files (`PromptsTest`, `ItinerarySpikeTest`, `StripMarkdownEmphasisTest`) — item-1/3/4 tests,
  all green (253 tests).
- `docs/plans/itinerary-opener-spike.md` + `wend-product-vision.md` — item-2 leave-as-is resolution +
  the blur-difficulty idea recorded.

**Tests + `assembleDebug` + `installDebug` green throughout.** Data (gitignored):
`docs/test-results/session-48-*` (10 batch dirs + `session-48-*-read.md` reads).

## The S48 arc — what's decided (don't relitigate)
1. **Items 1/3/4 — DONE, verified.** LINGUIST renders words + English gloss, never names the language
   (11/13 clean); `***` stripped on display; see/do stops capped at 6 (median 5 ¶). Data:
   `session-48-itinerary-refine-batch/`.
2. **Temperature sweep — DONE, reverted to 0.8.** 0.8→0.9→1.0: higher temp loosens structure but trades
   coherence (1.0 = pervasive tail garble "rendition"/"Egerscug"/wrong glosses + more language-naming;
   0.9 = one catastrophic novel-regurgitation, Trabzon). **Key insight: the variety is PROMPTABLE at
   0.8** (the model already produces varied structure there), so take variety from the *prompt* at no
   coherence cost. Also: Trabzon-class regurgitation is a *peak* failure (worse at LOW temp); tail
   garble is worse at HIGH temp — temp trades two opposite failures. Data: `temp09-batch/`, `temp10-batch/`.
3. **D-stance — WIN, this is the finalise opener.** Varied stop lead-ins ("some the place, some what you
   did, some a detail, some overheard") broke the "[Place]. [detail]." template (**0/20 first-stop bare
   headings**), coherent at 0.8, no #16 rotation. Data: `session-48-D-batch/`.
4. **De-tic ("I found myself") — FAILED (inert). REVERT IT.** A 5-item negative connector list didn't
   bite (I-found-myself 11→14, "Later" 14→18). #17 says drop a dead directive. Connectors are a
   base-model floor (like the sensory register). The NONE batch ≈ D batch because the clause is inert.
   Data: `session-48-detic-batch/`.
5. **Register-break spike — DONE (led to the sense-lens).** ABSTRACT ("don't use your usual style") =
   **null** (E2B can't act on an abstract meta-instruction, #16/S41 — reflex vocab 2.5→2.7, identical).
   CONCRETE (ban the reflex vocabulary) = **obeyed** (2.5→0.2), the register **moved coherently** to
   smell/sound/colour — proving E2B has >1 native register, no examples needed. Data: `abstract-batch/`,
   `concrete-batch/`.

## The headline — the SENSE-LENS "register knob" (the S49 productisation target)
The clean, general successor to the ban-list (which we deliberately did **not** build —
[[feedback-ai-driven-choices]]): **hand the model one sensory *channel* to foreground per game.** It
supplies every word from its own training; we pick the channel. A rotating key = appetite×form for
sensory voice. `SenseLens { NONE, SOUND, SMELL, SIGHT, TASTE, ACTION, TALK }` +
`senseLensInstruction` (names the channel only, no example words — #16-safe; appended last).

**Measured so far (×5 each, touch reflex-vocab per opener, NONE baseline = 2.5):**
| Lens | touch-reflex | verdict |
|---|---|---|
| **SOUND** | **1.0** ↓↓ | strong displace — orthogonal → coherent soundscapes |
| **ACTION** | **1.6** ↓ | moderate displace — orthogonal → "active day" register |
| **SIGHT** | **3.6** ↑ | **layers** (overlaps the visual-tactile default) → **exclude** |

**The governing principle (confirmed both ways): a sense-lens bites IFF it's orthogonal to the model's
default register** (the appetite/#12/#4 principle, again). The default is visual-tactile ("grey stone,
light on surfaces"), so SIGHT overlaps and only reinforces; SOUND/ACTION are orthogonal and displace.
Displacement is **positive** — no ban, no list, no examples; disproves the "would need examples" fear.

## S49 work

### (a) Finish the map — quick, first
Run **TALK / SMELL / TASTE** at ×5 each (Sense-lens toggle → each → Run baseline batch). Predicted: all
three displace (orthogonal). Pull by the sense-lens marker in `writer_user_message` (`what people SAID`
/ `what you SMELLED` / `what you TASTED`), measure touch-reflex drop vs the 2.5 baseline, and **read for
the within-opener monotony concern below.** *(If S48 already ran these, they're in `_s48_stage` /
their own dirs — classify and read.)*

### (b) Wire the sense-lens rotation into the game
Per-game `SenseLens` draw (like the appetite×form draw), **over the orthogonal set only (exclude
SIGHT** and probably NONE as its own weight). The mechanism mirrors `GameSession.generateItinerary`'s
existing per-game randomness. **The load-bearing design decision (the user's concern):** the current
directive says *"describe mostly through X. **Lead with that at each stop**"* — the "at each stop" risks
**within-opener monotony** (every paragraph one-note; the SOUND batch's Riyadh was every-stop-a-sound).
Consider softening to *"let X be the **dominant thread** through the day"* (dominant, not every-stop) so
other senses stay in for texture while the register still shifts. **The (a) human read decides this** —
which channels go one-note (SOUND looked prone; ACTION less so, since activities vary).

### (c) Finalise + commit (the housekeeping)
- **Revert the dead de-tic clause** in `GUESS_ITINERARY` (#17 — it's inert; restore the pre-de-tic
  D-stance line: *"…don't begin them all with 'then', 'next', or 'later'."*).
- **Restore `BATCH_COUNT = 20`** in `GameScreen.kt`.
- **Decide on the register-break code** — keep as a documented dev spike (harmless, off the UI) or
  remove `RegisterBreak`/`registerBreakInstruction` + its `GameSession` field/append. (Lean: remove it;
  the finding is captured here + in the read docs, and the sense-lens supersedes it.)
- **Commit** the finalise (items 1/3/4 + D-stance + temp-0.8 + auto-start-off + sense-lens rotation).
  Nothing has been committed this whole session — one clean commit, or split opener-finalise vs
  sense-lens.
- **Write the S48 dev-log entry** (`docs/dev-logs/wend-devlog.md` index) — the full arc above — and
  update `itinerary-opener-spike.md` (mark items 1/3/4 + D done; record the temp-sweep + de-tic-failed +
  sense-lens findings). The **finalised "for-now" opener config = temp 0.8 + D-stance + items 1/3/4
  (NO de-tic) + sense-lens rotation.**

## Caveat 2, reframed (the deliverable-relevant finding)
The sensory-register sameness is **no longer just "a wall only a bigger model fixes."** It's confirmed
model-deep for a *single* opener (survives every prompt lever + E4B), **but the sense-lens shows we can
rotate E2B through ~4–5 of its *own* orthogonal registers** — still the model's voice, controlled by
positive channel selection, no examples. That's a genuine methodology point ("the model is the voice —
but you can pick which of its voices") worth folding into the deliverable later.

## Read-first for S49
- This handover; the S48 read docs (`session-48-{D,concrete,sound,sight,action}-read.md`).
- `harness/Prompts.kt` (`GUESS_ITINERARY`, `SenseLens`/`senseLensInstruction`, `RegisterBreak`),
  `game/GameSession.kt` (`generateItinerary`, `senseLens`/`registerBreak` fields, `ITINERARY_TEMPERATURE`),
  `game/GameScreen.kt` (`IdleBody`, `BATCH_COUNT`).
- Principles: #12/#4 orthogonality (the sense-lens governor), #16 (channel not word-list; abstract
  fails), #17 (drop the dead de-tic), #23; [[feedback-ai-driven-choices]], [[feedback-session-separation]],
  [[feedback-judge-content-not-shape]], [[project-forms-packaging-not-mode]], [[feedback-harness-driving]].
