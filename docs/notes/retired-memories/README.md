# Retired memories (S82)

These are memory files that were removed from the assistant's live memory store
(`~/.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/`) and archived here.

**Why archive rather than delete.** The memory store is not under version control, so a deletion
there is irreversible. The repo is. Everything below is kept verbatim, banner and all, so nothing is
lost — it simply stops surfacing during recall, which was the point.

**Why these ten.** Each fails the test in the memory instructions — *don't save what the repo already
records* — and, more importantly, each had gone **factually wrong**. A stale memory is worse than a
long one: it surfaces confidently at the moment it is least helpful. The audit that found them is
recorded in [`session-82`](../../dev-logs/sessions/session-82-port-audit.md).

| retired | what it claimed | why it went |
|---|---|---|
| `project-android-poc-interim` | Track-B = the Android app with **E2B fetched at first run**; iOS a later PCC port | Both halves dead — E2B is deleted (S80), the model is Bonsai-4B-Q1_0 **bundled** at 572 MB (S74), and **one llama.cpp narrator serves both platforms** (S75) |
| `project-clues-are-country-level` | E2B clues resolve to country/region only, never town | **Premise overturned** — S76 proved all three ladder tiers produce real clues on Bonsai, zero leaks |
| `project-climate-weather-axis` | feed Wikivoyage *Climate* prose into the opener | The channel was **deleted in S81** and replaced by live weather ([[project-live-facts-lever]]) — a climate average and today's weather is a contradiction 1-bit can't arbitrate |
| `project-emulator-litertlm-constraints` | LiteRT-LM GPU backend constraints | **LiteRT is gone from the app** (S80). The surviving fact — the emulator is CPU-only — is in CLAUDE.md |
| `project-afm-gate-criterion` | AFM/PCC as the iOS plan | **Self-marked superseded at S75**; PCC is off the critical path, surviving only as a possible later premium tier |
| `project-pilot-training-toolchain` | host-side fine-tuning / conversion toolchain | **There is no fine-tuning path.** Bonsai is used as-is via mainline llama.cpp; mlx and LiteRT conversion are both off the map |
| `project-forms-packaging-not-mode` | opener forms vary packaging, not mode | The **appetite × forms rotation was deleted in S80**; the opener is one tuned scaffold (v9) |
| `project-transit-confabulates-e2b` | transit-as-a-means is an E2B wall | The TRANSIT lens went in S57, E2B in S80, Get-around off the message in S81 |
| `feedback-isolated-model-envs` | a clean AVD per model for A/B | **One model now.** The preference still applies if a second is ever compared |
| `feedback-form-set-story-not-test` | the product opener form set | **The form set is deleted** (S80) |

## Second pass — five retired as no longer in live use (not wrong)

The ten above had gone *wrong*. These five were simply finished: correct, but nothing live depends on
them any more. Retired on the same rule — the repo is a better home for a finding than the recall
surface.

| retired | why it went |
|---|---|
| `project-1b-reflex-pool` | A **Gemma-3-1B** measurement. The model is Bonsai-4B-Q1_0, and the reflex findings that matter were re-derived on it (S53–S55, and [[project-directives-do-double-duty]]) |
| `project-extreme-quant-model-options` | **The decision it existed to inform is made** — S74 GO, Bonsai-4B-Q1_0 bundled at 572 MB, one narrator for both platforms. Kept as the record of *why that model*, and the sizes if bundling is re-costed |
| `project-famous-people-events-probe` | A **"don't build this"** record from S57; nothing has proposed rebuilding it since |
| `project-android-cloud-tier` | **Hosted-tier research** for the investigation's Q4 (where on-device stops being viable) — not live design since the gate was answered (S74) |
| `project-ios-cloud-tier` | The pair to the above; not live design since S75 put one llama.cpp narrator on both platforms and PCC off the critical path |

The last two are exactly the write-up's material for the **hosted-model breakpoint** question, so the
repo is where they belonged all along.

**They are still breakpoint-map evidence.** This repo's deliverable is *answers about what small
on-device models can do*, so several of these — the E2B transit wall, the 1-bit conversion dead ends,
the clue-altitude ceiling — are findings the write-up wants. They were retired from **recall**, not
from the investigation. The full narrative for each lives in its session file.

**Dangling links.** Twelve of the 35 surviving memories still contain `[[links]]` into this archive —
`feedback-answer-leak-definition`, `feedback-judge-content-not-shape`,
`feedback-prompts-instruct-not-explain`, `feedback-subtract-dont-port-for-new-model`,
`project-1bit-vivid-detail-hijack`, `project-android-icu-regex`, `project-bonsai-tool-use-capability`,
`project-clue-gate-principle`, `project-clue-newness-locked`,
`project-linguist-signs-data-not-prompt`, `project-live-facts-lever`, `project-persona-voice-only`.
**CLAUDE.md links to none of them.** The dangling links are deliberate: the relation was real, and
this directory is where they resolve to. Per the memory instructions a `[[name]]` with no matching
file is not an error.

**Three memories were considered and KEPT**, because only their referent moved while the rule stayed
live: `feedback-harness-driving` (the class it names is deleted; the rule — the user drives the UI —
is unchanged), `feedback-postcard-action-first` ("postcard" now means the image, not the prose), and
`project-persona-voice-only` (the hidden-crew rotation is gone; *persona is appetite, never tone* was
re-derived independently by S77). Each carries a dated "context moved, the rule stands" banner.
