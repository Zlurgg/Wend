### Session 49 — the sense-lens register knob: finish the map, ROTATE-v2, finalise the opener

**On-device (Wend_E2B emulator, CPU); harness batches + reads + finalise; two-track (bench/harness
untouched); 255 tests + `assembleDebug` + `installDebug` green.** Covers the S48 discovery (which ran
long and was left uncommitted, handed over in
[`session-49-sense-lens-finalise`](../../handovers/session-49-sense-lens-finalise.md)) through the S49
finish + wiring. Read alongside the consolidated read doc
`docs/test-results/session-49-sense-lens/session-49-sense-lens-read.md` (gitignored — all sense
batches, full openers, the comparative read, v2 metrics).

#### Predecessor — S48 (uncommitted, folded into this finalise)

S48 refined the S47 itinerary opener and, chasing "caveat 2" (sensory-register sameness — the
grey-stone / touch-gesture palette that survives every prompt lever + E4B, S30/S31/S35/S38/S39),
discovered the **sense-lens "register knob."** Arc: items 1/3/4 done (LINGUIST renders words + gloss,
never names the language; `***` stripped on display; see/do stops capped at 6); a temperature sweep
(0.8/0.9/1.0 → reverted to 0.8 — variety is promptable at 0.8, higher temp trades coherence); the
**D-stance** (varied stop lead-ins — the finalise opener); a failed de-tic clause (inert, reverted
this session per #17); and a **register-break spike** — ABSTRACT ("write in a different style") = null
(E2B can't act on an abstract meta-instruction, #16/S41), CONCRETE (ban the touch vocab, point at
other channels) = **obeyed, 2.5→0.2**, proving **E2B has more than one native sensory register** and
reaches for it coherently with no examples. That result seeded the sense-lens: hand the model one
sensory *channel* to foreground, positively — no ban-list ([[feedback-ai-driven-choices]]).

#### S49 — finish the sense-lens map (×5 each)

Measured touch-reflex displacement (NONE baseline = 2.5) across all channels:

| lens | reflex | read |
|---|---|---|
| SIGHT | 3.4 ↑ | layers onto the visual-tactile default → **excluded** |
| TALK | 0.4 | displaces hard, but Pip becomes a passive **listener** |
| ACTION | 1.2 | displaces, keeps agency — **workhorse** |
| SOUND | 1.0 | displaces, but Pip a passive **sensor** (fewest activities) |
| SMELL | 1.0 | displaces, but **one-note + compressed** (list of smells) |
| TASTE | 1.4 | displaces, keeps agency (eating) — **workhorse** |

**The governing principle (confirmed both ways):** a sense-lens bites IFF it's **orthogonal to the
model's default register** (visual-tactile) — SIGHT overlaps and reinforces; SOUND/SMELL/TALK/etc.
displace. Displacement is **positive** (no ban, no examples).

#### The two axes that decided the design (the comparative read)

1. **Within-opener monotony** — splits by how much scene-context a channel drags in. *Self-varying*
   (TALK/TASTE/ACTION — you talk/eat/do *at a place with things happening*, so other senses come in
   free) vs *atomic* (SMELL/SOUND — a pure sensation stands alone, reads as a list, compresses).
2. **Agency** (user-surfaced, the deciding one) — does Pip *do* things at named places (the guessing
   signal), or become a passive sensor? ACTION/TASTE keep agency; TALK/SMELL/SOUND name venues but
   Pip only *perceives* — good for **one accent paragraph**, hollow as a whole day.

#### ROTATE — the activity-level variant → v2

The user's idea: rotate the sense **per stop** rather than one channel per whole opener. **v1** (×5)
obeyed partially (3.8/5 distinct lead-senses, no smearing) and read best of any variant, but
crystallised a template (**smell opened 5/5, talk closed 5/5** — #16) and equal-weighting made Pip a
passive sensor on the accent stops. **v2** (agency-biased, weighted accents, de-fixed order):

> *write most stops around what you DID or ATE… for one or two stops (not the first every time), let a
> single sense carry it — sound, a smell, or overheard talk — as a change of texture. Vary which sense
> and where; don't lean on smell more than the others.*

**20-batch full test — v2 lands on every check:** first-stop = SMELL **5/5 → 3/20** (opens on DO
16/20, tic killed); 52% of stops agency (DO/TASTE), 32% accent (smell down-weighted to 16%, talk rare
4%); accents **1.8/opener** (target "one or two"), woven not leading; reflex **1.6** (< NONE 2.4); no
compression (141w); venues 4.4 (≈ NONE's 4.7 — naming preserved). Reads like Pip's day (runcorn a
clean active day; asheville richly multi-sensory but *doing* at every stop). **Residual = the
base-model gesture creep** (*"cool beneath my shoes/hand"*, ~1.6) — the S30/S31/S38 armature floor,
**not sense-lens-fixable**, low, and often *grounded* (sarajevo's "stone of the Latin Bridge" is
stone). Confirmed model-deep; **vanishes on the product model** (S33 AFM gate = 0 gesture tic) → not
worth chasing on E2B.

#### Finalise (task c)

- **v2 wired as the game default** — `GameSession.senseLens` defaults to `SenseLens.ROTATE`; "Start a
  game" sets ROTATE. The other lenses remain dev-set (harness batch button) research instruments.
- **De-tic clause reverted** (#17 — inert); **RegisterBreak spike removed** (superseded by the
  sense-lens; finding captured here); **`BATCH_COUNT` restored to 20**.
- Committed (nothing had been committed since S47): S48 WIP checkpoint + this S49 finalise.

#### The methodology finding (portable — survives the model swap)

The sense-lens is **E2B-specific scaffolding** (it compensates for a small model's single-register
default; a bigger model needs none of it). But the *finding* underneath is portable and
deliverable-worthy: **the model is the voice — but you can pick and weight *which of its voices*,
positively, by naming channels not words** (constrained-RAG #2 extended from facts to *register*).
This session was very E2B-focused (the bench's job); the value banked is the finding + a shippable
opener, and the recognition that **v2 / touch-suppression / appetite×form / forms are all a
model-adaptation *layer* that should be lifted out of the general pipeline in the Track-B clean
build.** Next: the Track-B clean-build plan (portable core vs E2B adaptation layer as a first-class
principle). See [`session-50-track-b-clean-build`](../../handovers/session-50-track-b-clean-build.md).

See [[feedback-ai-driven-choices]], [[feedback-judge-content-not-shape]], [[project-forms-packaging-not-mode]],
[[feedback-session-separation]], [[feedback-harness-driving]], #12, #16, #17, #23.
