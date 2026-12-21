# S194 — the routes table: every cell cited, and an audit that found two wrong cells (2026-12-21, `main`)

> Kickoff: [`session-194-kickoff`](../../plans/archive/session-194-kickoff.md). Plan: [`results-writeup`](../../plans/results-writeup.md) §3.
>
> **Done:** goal 2, session 1. Both tables written into [`docs/deliverable/README.md`](../../deliverable/README.md) under
> *The routes*, with every LOOKUP closed. Documentation only; no code, no batch, credits 0. Commit `815c02b`, plus this close.
>
> **Tests:** no Kotlin was changed, so no suite ran this session. `tools/test_totals.py` reports S191's run:
> ```
> androidApp:testDebugUnitTest           29 run    0 failed  2026-12-14 17:24
> game-rules:testAndroidHostTest        129 run    0 failed  2026-12-08 11:58
> generator:test                         35 run    0 failed  2026-12-14 17:06
> shared:iosSimulatorArm64Test          866 run    0 failed  2026-12-14 17:06
> shared:jvmTest                        865 run    0 failed  2026-12-14 17:06
> shared:testAndroidHostTest            881 run    0 failed  2026-12-14 17:06
>
> androidApp 29 + (shared ∪ game-rules) Android-host 1010 = 1039 (the headline count)
> Native 866 · JVM 865 · generator 35 · js 0 (each separate, never added in)
> ```
>
> Next: [`session-195-kickoff`](../../plans/archive/session-195-kickoff.md): **the verdict page** around the table (goal 2, session 2).

## What the record filled

| LOOKUP | answer | source |
|---|---|---|
| Bonsai on older iOS | **never built**: no llama.cpp code in `iosApp`. The only Apple-hardware run is `llama-cli` on the M3 Mac | `iosApp` grep; S136b §6 |
| Bonsai per opener | **10.6 s on the M3 Mac**, Metal, n=1. On a phone there is only S110's 120 s per whole game | S136b §6; S110 §1 |
| AICore's model | Gemini Nano through ML Kit's GenAI Prompt API; its version was never verified | S109 §3; S110 §3–§5 |
| AICore after S110 | **nothing**: no arc-map row mentions AICore after S110 | arc-map |
| Strong model cost | **8.2 s median per opener** (6.8–11.7 s, n=15), computed this session from `duration_ms` in S133's local `calls.jsonl` | S133 artefact |
| Gemma 3 1B | the base model S2 until S8; replaced by E2B when loops fell 5/48 → 0/48 and the *"imagined"* leak fell 4/48 → 0/48 | S2; S8 |
| Gemma 3 4B | prompt-only form obedience ≈26/32 on the Mac; **never run on a device**: no functional int4 build, and int8 at ≈5 GB lost size parity | S22; S35 |
| Gemma 4 E2B → Bonsai | Bonsai had the best prose in a 572 MB bundle, its GPU tier measured GO-leaning on the SD8 Gen 3, and one llama.cpp narrator serves both platforms; E2B removed at S80 | S69; S74; S75; arc-map |
| Llama 3.2 3B | **never run**; still *Open* in `investigation.md`. Llama 3.2 1B *was* run, as the LoRA pilot base only (S21) | investigation.md; S21 |

**Five more models were in the record than the plan listed:** Llama 3.2 1B (S21), Gemma 3 270M (S23), the trained Gemma
3 1B (S24/S36), Gemma 4 E4B (S35) and Bonsai-8B (S69). All went into the tried-and-dropped table.

## A correction to the plan

**The plan put Apple's 5.4 s on the M3.** S136 does not name the chip. S136b, run in parallel on the same Mac, names it
(M3) and quotes the 5.4 s beside its own run. The cell now says which session says what.

## The audit

A fresh subagent got the tables and the repo, not my conclusions. It checked about 70 cells and recomputed the 8.2 s from
the artefact (it matched). **Two cells were wrong** and ten were imprecise or uncited. All are fixed:

- **Wrong:** Gemma 3 4B's *"device attempt S35"*. S35 says it could not be tested, because no deployable build existed.
- **Wrong:** the trained 1B *"on device"*. It ran on an Android emulator, CPU; elsewhere on the page "device" means the
  phone.
- **Imprecise:** *"a go"* for Bonsai's GPU tier. S74 says *GO-leaning*; the plain *go* is S75's.
- **Imprecise:** the SoC cited to S110 §1, where §2 has it.
- **Imprecise:** AICore's *blocked* dropped S110's own hedge, that a retry after a longer settling time was never run.
- **Imprecise:** the strong model's *"no wrong facts"* holds only for the flagged versions the fact-check read.
- **Uncited:** the three verdict cells.
- **A conflict, resolved from its source:** arc-map's S111 row says *"134 s/game on the phone"*, against Apple's *no
  phone figure*. S111 shows it is from the comparison with S110's Bonsai phone batch; Apple's side is 48 s on a simulator.
  The cell quotes S111 and claims no more.

**My first fix for that conflict over-claimed** (*"is Bonsai's figure"*). I re-read S111 before leaving it, and the cell
now says only what S111 says. *A fix to a citation is a new claim and gets its own source read.*

## Memory

None new.
