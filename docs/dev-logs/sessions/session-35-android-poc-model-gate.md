### Session 35 — Android PoC Phase 1: model gate (E4B tested & out; Gemma 3 4B capable-but-undeployable; E2B holds; trained-1B next)

**On-device (clean per-model AVD, emulator CPU) + research; the iOS/PCC track stays parked on the
entitlement grant.** This is the Android self-bundled (A1) PoC showcase, Phase 1 — the **model gate**
([`android-showcase-poc`](../../plans/android-showcase-poc.md), [[project-android-poc-interim]]).
*(Session 34 = the parked iOS writer slice; this Android track ran in its place.)*

#### The reframe that set the bar (user-led)

The goal is **good as possible, *small* as possible.** So "is the bigger model better?" is the wrong
question — bigger always wins on raw quality (more params, more training data). The real test:
**does a bigger model cross a floor E2B *can't* reach, or just nudge a marginal edge — and is that
worth the size?** Only a fundamental floor justifies the bytes. This mirrors the deliverable thesis
(you move up tiers for *range/depth*, not reliability) and frames the whole gate.

#### Infra built — per-AVD model auto-resolve (reusable)

`ModelStaging.resolveModel()` picks the bundle per-AVD from what's sideloaded (prefer a special
candidate, else default E2B); `WendApplication` stages/loads/labels it; the harness header shows
`model=…`. So **one APK serves every AVD** — clone the working AVD per model, sideload one bundle
each, delete inherited ones, and the existing ①②③ buttons run whichever model that AVD carries
([[feedback-isolated-model-envs]] — clean isolated env per model beats two engines in one app). E4B +
Gemma 3 4B candidates added; compile + 197 tests green.

#### E4B (Gemma 4 E4B — 3.66 GB, +41% / +1.07 GB vs E2B's 2.59 GB) — TESTED, OUT

Clean `Wend_E4B` AVD (cloned from `Wend_E2B`; inherited E2B + pilot bundles deleted to free disk),
emulator CPU, all three arms (① baseline / ② appetite×form / ③ continent-stone probe), **0 errors,
no 4096 context-cap hits** (vs S33 on-device AFM which capped 3/6). N=1/cell (#23, hypothesis-grade).
- **Prose fluent, appetites bite, ② > ①** → the E2B-tuned appetite/form stack still *earns its keep*
  on E4B (answers "does a bigger model need less scaffolding": no, keep it).
- **CLEARED the S31 landmark-bleed floor.** E2B's tell was bleeding Fez → *Jemaa el-Fnaa* (Marrakech)
  when its street-knowledge ran out; E4B names only **correct deep-cut Fez landmarks** (Merenid Tombs,
  Borj Sud, Glaoui Palace, Synagogue Ibn Danan, Bou Inania, Al Quaraouiyine) — zero bleed, and clean
  across all six probe cities. The "does deeper place-knowledge stop the bleed?" vector S31 left for
  the gate → **yes.**
- **#21 leak inversion did NOT materialise.** E4B obeys the leak-suppression directive and reaches each
  place through landmarks + culturally-distinctive vocabulary (the intended clue mechanism), no bald
  "my day in Salvador" — *better* than S33's on-device AFM, which named the place outright.
- **Did NOT clear the gesture tic.** `under my [body-part]` ~40% of cells (E2B S30 ~50%); `traced/ran
  my finger` 90% of ② cells (partly appetite-amplified). The style floor S30/S31 called model-deep
  persists on the bigger same-family model.
- **Latency** (emulator-CPU, *not* the ship metric — device-GPU unmeasured): ② ≈ 53 s/opener (40 s
  writer + 13 s planner) vs E2B ~38 s. Heavier.
- **User ran ②③ on `Wend_E2B`** for the matched comparison and confirmed by read: **E4B better but not
  by much, same gesture-tic floor, costs +41% — resolves nothing we'd want.**
- **VERDICT: E4B out.** It's the *same Gemma 4 family* as E2B (S33.5), a deeper sibling not a tier
  change; for a self-bundled showcase whose quality-graduate is iOS→PCC by design, +1.07 GB for a
  marginal edge that leaves the style floor isn't the trade. (The landmark-depth win is real but
  E2B's S31 prompt-patch already closed most of its bleed — so it's an edge, not a floor E2B can't reach.)

#### Gemma 3 4B (the "same size as E2B, maybe more capable" candidate) — CAPABLE but UNDEPLOYABLE on our stack

The interesting "small as possible" rung: a full dense 4B at int4 ≈ 2.5 GB ≈ E2B's size, but
potentially more capable than E2B's ~2B-effective MatFormer slice. It **could not be tested on our
runtime**, and that itself is the finding:
- **No stock `.litertlm`** at `litert-community/Gemma3-4B-IT` — only deprecated **MediaPipe `.task`**
  files, which our **LiteRT-LM** engine can't load.
- **We can't self-convert a *functional* int4** (the S23 finding, [[project-pilot-training-toolchain]]):
  the 262k-vocab embedding table needs ≥8 bits, uniform int4 gibberishes, and the mixed-precision
  scheme that makes stock E2B/E4B int4 work (int4 transformer + higher-precision embedding) is
  **rejected by the public litert-torch nightly** (`GATHER has no int8-INTEGER policy` — it's
  Google-internal tooling). Our only functional output is **int8 ≈ 5 GB** — bigger than E4B, killing
  the size-parity premise the test was built on.
- **MediaPipe `.task` route rejected:** re-introduces the deprecated `tasks-genai` stack (CLAUDE.md
  says don't), a parallel second backend, a **runtime-confounded** comparison (4B-on-MediaPipe vs
  E2B-on-LiteRT-LM mixes model + runtime), and a **non-actionable** result (we wouldn't ship MediaPipe).
- **Content signal already exists** — S22 ran Gemma 3 4B host-side (mlx, prompt-only): capable,
  ~81% form-obedience. So we *know* 4B-class writes well; what's blocked is only a ship-compatible
  on-device bundle.
- **VERDICT: capable (S22) but not deployable on our stack at a competitive size.** A breakpoint-map
  data point (the deployability wall is real), not a gap to chase.

#### Net + next

The model gate's decision-relevant spread is **E2B (incumbent) vs E4B (bigger — out) vs trained-1B
(half size — next)**; the same-size-better rung (4B) is documented-out. **E2B holds the bar.** Next:
stand up the **trained Gemma 3 1B** (S24 bundle `tools/pilot/litertlm-out-1b-fixed/model.litertlm`,
int8 1.2 GB — the genuine "small as possible" candidate, and the skipped S25 device run) on a fresh
AVD, then decide across the three. **Caveat to plan around:** the 1B was trained on bare FORM tokens
(`PILOT_SYSTEM`), not the product appetite×form stack — so it's not a clean drop-in; judge **content**
through the real pipeline ([[feedback-judge-content-not-shape]]). Handover:
[`session-36-trained-1b-device`](../../handovers/session-36-trained-1b-device.md). Breakpoint-map +
plan-OUTCOME get their final update at Phase-1 close (after the 1B). See [[project-android-poc-interim]],
[[feedback-isolated-model-envs]], [[feedback-judge-content-not-shape]], [[project-pilot-training-toolchain]],
[[project-afm-gate-criterion]], [[feedback-answer-leak-definition]], #21, #23.
