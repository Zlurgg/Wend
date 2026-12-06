### Session 37 — clue refinement on E2B: the reserve-grounded, name-first lens set (Phase 2)

**On-device (Wend_E2B emulator, CPU) + host-side fixture tooling.** Android PoC **Phase 2** — the
clue rounds, which had **never been measured on the current S16/S29 pipeline** (all prior clue data
was S13.2 Probe 6: Overpass menus + plain openers). S32 was a deliberately-light pass on that stale
data, premised on "tune clues AFM-side" — a premise **void** now that E2B ships in the PoC. So this is
the real measure-and-refine. Read first: the Phase 2 plan in
[`android-showcase-poc`](../../plans/android-showcase-poc.md) + handover
[`session-37-clue-refinement-e2b`](../../handovers/session-37-clue-refinement-e2b.md). Data (local):
[`session-37-clue-baseline`](../../test-results/session-37-clue-baseline.md).

#### Infra: the rig + a footgun cleanup

Built the measurement rig: `tools/build_clue_fixture.py` converts an E2B appetite×form opener batch →
an `OpenerFixtureSet` (one opener per anchor), and a harness **④ CLUE button** runs the canonical
`MultiCandidateClueCellRunner` over it. **First run came up on the rejected 1B** (the Wend_1B AVD's
sideloaded bundle won the per-AVD resolution) → closed the model-gate footgun: **`ModelStaging.resolveModel`
is now E2B-ONLY** (the app loads E2B regardless of AVD, fails loudly if missing), and the **Wend_1B /
Wend_E4B AVDs + their bundles were deleted** (Phase 1 is closed — E2B holds; [[feedback-isolated-model-envs]]).

#### The baseline read → the reframe

Baseline (current pipeline, E2B, guesser-question read [[feedback-good-clue-not-no-defects]]):
**the locating power in EVERY lens is the NAMED RESERVE FEATURE** — M Shed, Caernarfon, the Shambles,
Cadenhead's. When a lens leans on its sensory *attribute* (architecture prose, a person's clothes, a
sound) it produces **generic mush** (the grey-stone reflex, a yellow-raincoat-with-a-map person,
generic clangs). This is the **reserve-kind diagnosis** confirmed live: lenses that select a real
reserve item work; lenses with no reserve home (WATCHER/LINGUIST/SOUND ask for *attributes* — people /
script / sound — that no listing supplies) invent → mush.

So the reframe (constrained-RAG #2 applied to clues): **name-first, distinctive-only** — every lens
LEADS with a real named item, description secondary. **Dropped WATCHER + SOUND** (no reserve home,
pure invention, no locating value). **Re-pointed WALKER off transit → a TRANSIT lens** (WALKER had
converged with ARCHITECT). The user's bar throughout: *a clue must help a USER place it, not be flavour
text.*

#### The grounding + gating arc (the meat)

The non-reserve lenses needed material the menu pipeline *drops*. A Wikivoyage-structure survey
([[feedback-ai-driven-choices]] — fetched live, never hardcoded) found **"Get around"** carries the
distinctive transport (Venice vaporetti, Lyon funicular) and **"Talk"** the local language; Respect/
History/Climate too generic. Two findings emerged from grounding the lenses in these sections:

- **Section-grounding works only when the section names concrete tokens the model can lift.**
  "Get around" has transport *nouns* (vaporetto, ferry, streetcar) → TRANSIT lifts them. "Talk" is
  abstract *description* ("Kansai dialect") with nothing renderable → grounded-LINGUIST **regressed**,
  free-associating to food/sights. So **LINGUIST reverted** to sign-reading (which writes the actual
  characters) + a leak guard (don't transcribe a sign that just spells the place/country name —
  the "York Chocolate Festival" / "Australia Day" leak).
- **Gate on data-in-hand or rock-solid recall, never sparse recall — narrate-from-retrieval, not
  judge-from-recall.** First tried field-responsive gating (fire a section-grounded lens where the
  field exists), but Talk-presence was a bad proxy (skipped Fez-Arabic, which has no Talk section).
  Switched to model viability gates — and they split sharply: **LINGUIST's "non-English language?"
  gate is rock-solid** (the model nails national languages → fired exactly Kyoto/Fez/Lyon/Salvador,
  skipped English; wrote 永劫の時 / مكتبة, no leak — the standout win). **TRANSIT's "distinctive
  transit?" gate BACKFIRED** — the model doesn't reliably hold *which iconic mode per place*, so it
  gated OUT the wins (Sydney ferry, NOLA streetcar → 'no') and fired only the generic ones. The user's
  insight: *don't have the model judge what it might not know; let it through and narrate from the
  data.* → **TRANSIT ungated, data-fired from the Get-around prose** + a prompt tightened to stay on
  transport (killing the run-1 "blue A3 map" wander) with an honest-out. That restored the wins
  (Snowdonia railways, Keswick launch, Salvador Lacerda Elevator, NOLA streetcar, Sydney ferry) with
  no junk. A follow-up "prepend mode-headings" tweak (b) was tried to catch buried modes (Cambridge
  punts / Lyon funicular / Edinburgh tram) — **reverted**: it buried Salvador's prose-based elevator
  behind the generic heading list (a net downgrade), and the three targets stayed missed for
  *structural* reasons (in-Do / prose-buried / district-article).

#### The locked lens set (Phase 2 done)

| Lens | Mechanism | Quality (guesser-question read; eyeballed — real arbiter is the explicit-only guesser-eval) |
|---|---|---|
| **FORAGER** | model-gated on food (reads the reserve), name-first | **Strong** — dashi, m'semen, whisky+Cadenhead's, clotted cream, beignet |
| **ARCHITECT** | model-gated on buildings (reads the reserve), name-first | **Good when it names an iconic building** (Kinkaku-ji, Clifton Suspension Bridge, Fourvière); weak on obscure ones (grey-stone reflex still carries the description) |
| **TRANSIT** | data-fired from the Get-around prose, ungated, honest-out | **Marginal-but-clean** — ~5 wins, honest-out where there's nothing iconic, no junk/confab |
| **LINGUIST** | model-gated on non-English language, sign-reading + leak guard | **Strong** — writes real script (永劫の時 / مكتبة), locates by language, no place-name leak; narrow by design (English places skip) |

Four orthogonal axes (food / buildings / language / transit), all on E2B. The two honest weak spots —
ARCHITECT's obscure-building fallback + FORAGER's UK food-skips (the `EAT_DRINK_CAP=2` starves the
reserve) — both point at **#3 reserve richness**.

#### #3 reserve richness — checked, deferred to Phase 3

Data-level check (host-side dry-run, no wiring): building the clue reserve from the **raw uncapped
Wikivoyage listings** (minus opener-mentioned, kind-balanced ~18) **restores food on every UK anchor**
(FORAGER could fire on Keswick/Cambridge, which it skipped), **surfaces iconic buildings** (Cambridge's
King's/Trinity/St John's colleges vs the obscure "Goddards House" the capped menu left), and even
**surfaces punting** (Cambridge "Lets Go Punting" as a Do listing — the mode TRANSIT structurally
missed). Junk is a minority (~15-20%: Cabot Circus, John Lewis, an airport) — the curation the S28
distiller does. **Hypothesis confirmed; implementation folded into the Phase 3 plan** (the proper fix
is the distiller curating a richer, food-inclusive reserve on-device, which is a pipeline change best
done with the game wiring — not a junky host-side fixture hack).

#### Verdict + next

Phase 2 done: a clean, reserve-grounded, name-first 4-lens clue set, every lens reading as
user-actionable on E2B. **Next = Phase 3 (game integration)** — wire the appetite×form opener + these
clues into the playable loop (the game still runs baseline-config) **and** implement #3 (richer reserve
via the distiller) + measure. The real arbiter — the explicit-only guesser-eval
([[feedback-guesser-eval-explicit]]) — remains the only thing that would *confirm* rather than eyeball
the quality. Handover: [`session-38-game-integration`](../../handovers/session-38-game-integration.md).
See [[feedback-good-clue-not-no-defects]], [[feedback-answer-leak-definition]],
[[feedback-judge-content-not-shape]], [[feedback-ai-driven-choices]], [[project-clue-gate-principle]],
[[project-transit-confabulates-e2b]], #2, #16, #23.
