### Session 39 — opener style-lever spike: the beat armature holds, but tense/person become variety knobs

**On-device (Wend_E2B emulator, CPU); built + two measured runs + joint read; 207 tests green.** The
scoped style-lever spike ([`opener-style-lever-spike`](../../plans/opener-style-lever-spike.md)): do
concrete **behavioural/structural** prompt levers break the stock-beat armature (walk→handle-object→
sit-and-watch) that survives appetite/form/place/E4B (S30/S31/S35/S38), or just re-word it? Kill-criterion
driven, prompt-only. The answer to the literal question was "no" — but the session turned productive when
the user reframed Lever B into a deliberate **tense × person** variety control.

#### Run 1 — the levers, and the kill-criterion answer

Built **Lever A** (opening-line disruption — forbid opening on "I walked to X" + lead with action verbs)
and **Lever B** (a grammatical-device rotation: present-tense / second-person / long-flowing), composed
WITH appetite×form; harness arms ② BASELINE / ⑤ DOING-LED / ⑥ DOING-LED × DEVICE, 32 UK cells each.

**The kill criterion — did the device break the BEAT SEQUENCE or just re-word it? Just re-worded.** The
broad sensory-gesture armature (a texture/temperature tied to a body part) was **22/32 baseline → 23/32
in both style arms — identical.** The narrow "under my [body-part]" marker's apparent drop (20→11) was
pure *displacement*: Lever A swapped the preposition ("under my hand" → "against your jacket" / "cold in
my hand"), the armature untouched. CELL 8 (Snowdonia/MAGPIE) was the clean tell — doing-led opens more
actively ("The grit of the slate dust stuck to my palms as I brushed the seam… I was pulling at a loose
piece") but lands right back in handle→watch→texture→linger. **So the beat armature is base-model-deep,
confirmed a fourth way → a bigger-model (AFM/PCC) job, not an E2B prompt fix** ([[project-forms-packaging-not-mode]]).
**Lever A is a small real win kept anyway** — more in-media-res openings, appetite intact, costless.

#### The reframe (user-led) — control the tense/person the model already slips

Reading the device arm surfaced the productive turn: the model **already slips tense uncontrolled**
(~1/3 of openers drift past↔present) and **always defaults to first person** — so instead of one-off
"devices", *control* those two knobs as deliberate variety axes (the model already proves it can do both
tenses; we're choosing which, not asking for a new capability). Reworked Lever B → two explicit rotation
axes: **tense {past, present} × person {first, second, third}** (no future — Pip already went). Re-ran ⑥
DOING-LED × VOICE.

#### Run 2 — person is fully controllable; the conceit is the arbiter

- **Person: 100% obedience** (first 11/11, second 11/11, third 10/10) — a fully reliable axis, and all
  three read cleanly as prose. **The conceit, not obedience, is the arbiter:**
  - **SECOND person DROPPED** — "You gripped the map… you sat on the stone" makes the *reader* the
    traveller, which breaks the **guess mechanic** ("guess where *Pip* went"; if *you* did it, you'd know
    where you were).
  - **THIRD person KEPT** — "Pip was standing in Bristol Cathedral… Pip picked up a wrinkled piece of
    dried spice" *keeps* the guess mechanic (Pip is still the traveller) and reads as charming external
    narration; its only cost is the diary-voice half of the conceit ("Pip writes to you"), which the user
    judged worth it for the variety.
  - **FIRST person** = the conceit-pure default.
- **Tense: past 16/16, present 2/16** — a regression I owned: reworking the present directive to be
  condition-shaped (#16) **dropped the concrete "*climb* not *climbed*" example**, and for a *grammatical*
  rule that example is load-bearing (present held 7/11 with it in run 1). **Restored** it, person-neutral
  (verb-form contrast, no pronoun, so it doesn't fight third person). Present still fails benignly (a slip
  is just a normal past opener); both tenses are conceit-safe.

**Methodology lesson (a refinement of #16):** *concrete example lists crystallise as fixed vocabulary* is
about **content**, not **grammatical form** — a grammatical directive (tense/shape) needs its concrete
illustrative example to be obeyed; stripping it to a pure condition kills obedience (present 7/11 → 2/16).
Don't condition-shape a grammar rule the way you condition-shape a content rule.

#### Decisions (locked) + what's left

- **Keep Lever A** (opening-line/doing-led). **Adopt the person axis {first, third}, drop second.** **Keep
  tense {past, present}** (present example restored; the weaker, benign-fail axis). **Drop long-flowing.**
- **Record the armature breakpoint finding** — no structural device breaks the beat mode at E2B; the
  honest lever for opener *mode/tone* variety is the bigger model (the parked iOS AFM/PCC track). This
  **closes the E2B opener exploration** at appetite × form × (tense × person) + Lever-A openings.
- Code: `OpenerTense`/`OpenerPerson` axes in `Prompts.kt` + `TwoStageOpenerRunner` (parallel to
  forms/appetites); harness ⑤/⑥; 207 tests green. Not yet in the game.
- **Next session:** re-run ⑥ with the corrected axis (first/third × past/present, present fixed) to
  confirm present recovers + first/third read well; then **wire the adopted levers into the game**
  (`GameSession.generateOpener` — Lever A + a per-game tense×person draw, the crew hidden). Then Phase 4
  polish. Data local: `docs/test-results/session-39-style-lever/` (gitignored).

See [[project-forms-packaging-not-mode]], [[project-persona-voice-only]], [[feedback-postcard-action-first]],
[[feedback-judge-content-not-shape]], [[project-android-poc-interim]], #12, #16, #23.
