# How far can a small on-device model carry a narrative game?

The results of the Wend investigation. Wend is a game: Pip goes out for the day, writes about it, and the player guesses
where Pip went. The game was the test bench and the answers are the deliverable ([investigation](../investigation.md)).
Every figure links to the session that measured it ([arc-map](../dev-logs/arc-map.md) indexes them).

## The question

*Can a model that runs on the phone itself, with no server, write a story for a product: grounded, reliable and worth
reading?* The investigation asked five things. Can it be done? How much refining does it take, and along which axis? How
reliable does it get, in numbers? Where does a hosted model become necessary? Below what hardware is the answer no?
([investigation, the research questions](../investigation.md#the-research-questions))

## The answer

**Yes, within bounds.** Apple's built-in on-device model writes a playable day's story. A fresh batch of 15 passed the
demo's whole review process, 15 of 15 ([S154](../dev-logs/sessions/session-154-the-process-work.md)), and of 119 seeded
openers (the day's story) that named their town, none took it from recall; one later played game did
([verdict §c](../notes/apple-foundation-model-verdict.md#the-opener--yes-this-is-where-it-works)).
It works only as a narrator. Code scores the guess by distance and masks the answer, because a small model asked to
judge a guess makes things up ([S42](../dev-logs/sessions/session-42-qa-dropped-clue-opener-fixes.md),
[S43](../dev-logs/sessions/session-43-twentyq-breakpoint.md)), and the 4B open model bundled in the app invents facts
outright ([S135 §4](../dev-logs/sessions/session-135-the-read.md)). That is the investigation's Path 2: a bounded process
with a map of where each tier breaks, rather than Path 3's *don't bother yet*
([investigation, the outcome paths](../investigation.md#what-comes-out-of-this)). No session named a path, so that label
is this page's reading of the evidence.

**The caveat:** every Apple figure was measured on a Mac, never on a phone
([verdict §0b](../notes/apple-foundation-model-verdict.md#0-two-corrections-before-any-number-is-used)). And the read
that put Apple's broken count (4 of 15) next to the hosted reference's (3 of 15) rated none of Apple's 15 good, against
12 of the reference's ([S135 §4](../dev-logs/sessions/session-135-the-read.md)).

**How it was measured:** each comparison draws fresh random places and runs every arm over the same draw, the reads are
blind ([S135 §4](../dev-logs/sessions/session-135-the-read.md)), and n=12 steers while n≈30 concludes
([S113](../dev-logs/sessions/session-113-the-four-levers-and-the-picker.md),
[S116](../dev-logs/sessions/session-116-the-playtest-fixes-and-the-baseline.md); caveats [below](#how-it-was-measured)).

## The routes

**In short.** Each figure here is from the table below, with the same source. Openers are graded good, flawed or broken
([reading-results](../notes/reading-results.md)); *broken* means a wrong fact or a spoiled game, such as the answer handed
over ([S135 §4](../dev-logs/sessions/session-135-the-read.md)). **Apple won because it repeats what it is fed, while
Bonsai makes facts up; the other two could not be the writer.**

- **Apple writes the web game:** 4 of 15 broken in the three-writer read ([S135 §4](../dev-logs/sessions/session-135-the-read.md)),
  15 of 15 through the demo's process ([S154](../dev-logs/sessions/session-154-the-process-work.md)). It retrieves rather
  than invents ([S135 §4](../dev-logs/sessions/session-135-the-read.md)), and has never been run on a phone.
- **Bonsai-4B** runs on Android phones with no platform model, a 572 MB download
  ([S69](../dev-logs/sessions/session-69-extreme-quant-read.md)), but it invents: 10 of 15 broken in the same read ([S135 §4](../dev-logs/sessions/session-135-the-read.md)).
- **AICore** never generated: the test phone was not on its supported list
  ([S110 §2–§3](../dev-logs/sessions/session-110-the-capability-check.md)).
- **The hosted reference:** 3 of 15 broken, 12 good ([S135 §4](../dev-logs/sessions/session-135-the-read.md)), ruled out
  because the writer must be on-device ([S135 §3](../dev-logs/sessions/session-135-the-read.md)).

A route is a model plus the runtime that serves it. Three were on-device routes. The fourth row is a hosted model, kept
as the reference the small models are measured against. Every cell names the record it was read from. A cell that the
record cannot fill says *not measured*.

| route | model and runtime | runs on | status | what it produced | how it fails | cost and speed | what it is good for in measurement | verdict |
|---|---|---|---|---|---|---|---|---|
| **Apple `SystemLanguageModel`** | `SystemLanguageModel.default` via FoundationModels. **Parameter count not in the record**, and `model_version` records as `null` ([verdict §0a](../notes/apple-foundation-model-verdict.md#0-two-corrections-before-any-number-is-used)) | iOS 26+ on Apple Intelligence devices, iPhone 15 Pro / A17 Pro and up (public documentation, not measured: [manufacturer-hosted-tiers](../notes/manufacturer-hosted-tiers.md), 2026-06-29 update). **Measured only on a Mac:** through the iOS simulator, whose model is the host Mac's ([verdict §0b–§0c](../notes/apple-foundation-model-verdict.md#0-two-corrections-before-any-number-is-used)), and natively on macOS 27.2 ([S136 §1](../dev-logs/sessions/session-136-the-harness-decision.md)). Never on a phone | the web game's writer ([S135 §3](../dev-logs/sessions/session-135-the-read.md): the writer must be on-device; [S136b §7](../dev-logs/sessions/session-136b-bonsai-on-its-own-rail.md): Apple stands) | **4 of 15 broken, 0 good** in the one-sitting, three-writer read ([S135 §4](../dev-logs/sessions/session-135-the-read.md)). A fresh batch of 15 then passed the demo's whole process, the user's review included: **15/15** ([S154](../dev-logs/sessions/session-154-the-process-work.md)) | **Retrieval, not invention:** off-anchor stops the fetch supplied, and names the mask did not cover ([S135 §4](../dev-logs/sessions/session-135-the-read.md)). Never invented a place from recall, **0/119** seeded openers ([verdict, the one-paragraph answer](../notes/apple-foundation-model-verdict.md#the-one-paragraph-answer)); one later played game did ([verdict §c](../notes/apple-foundation-model-verdict.md#the-opener--yes-this-is-where-it-works)). **Its guardrail fails closed:** a refusal loses the whole game, which happened twice, both on Hungarian anchors ([verdict §a.2, §e.3](../notes/apple-foundation-model-verdict.md#a-can-we-use-it)) | **5.4 s per opener**, natively on macOS 27.2, n=1 ([S136 §1](../dev-logs/sessions/session-136-the-harness-decision.md)). S136 does not name the chip; S136b, run in parallel, quotes this figure beside its own M3 run ([S136b §6](../dev-logs/sessions/session-136b-bonsai-on-its-own-rail.md)). **~7 s per opener, ~49 s per whole game** through the simulator on a Mac ([verdict §d](../notes/apple-foundation-model-verdict.md#d-compared-with-bonsai)). **No phone figure exists** ([verdict §0b](../notes/apple-foundation-model-verdict.md#0-two-corrections-before-any-number-is-used)). S111's *"134 s/game on the phone"* comes from its comparison against S110's Bonsai phone batch; Apple's side of it is *"48 s/game on a simulator running on an M3"* ([S111](../dev-logs/sessions/session-111-the-engine-moves.md)) | **Byte-deterministic per place × prompt × seed:** 11/11 openers identical across three replays (S118), 29/29 and 30/30 across four arms (S119), so a paired A/B reads at n=12 ([verdict §a.1](../notes/apple-foundation-model-verdict.md#a-can-we-use-it)) | Good enough to write the demo ([S135 §4](../dev-logs/sessions/session-135-the-read.md), [S154](../dev-logs/sessions/session-154-the-process-work.md)), and the best-instrumented model in the project ([verdict, the one-paragraph answer](../notes/apple-foundation-model-verdict.md#the-one-paragraph-answer)). Every figure is from a Mac, so its cost, heat and battery use on a phone are unknown ([verdict §0b](../notes/apple-foundation-model-verdict.md#0-two-corrections-before-any-number-is-used)) |
| **Bonsai, llama.cpp via JNI** | Bonsai-4B Q1_0 (1-bit), a 572 MB GGUF ([S69](../dev-logs/sessions/session-69-extreme-quant-read.md)), on mainline llama.cpp through JNI ([S73](../dev-logs/sessions/session-73-on-device-bonsai-bringup.md)); also mainline `llama-cli` on a Mac ([S136b §6](../dev-logs/sessions/session-136b-bonsai-on-its-own-rail.md)) | Android: S74's GPU-tier measurement was GO-leaning ([S74](../dev-logs/sessions/session-74-gpu-opencl-bringup.md)), and S75 records it as a go scoped to ~2022+ Snapdragon 8 flagships ([S75](../dev-logs/sessions/session-75-bonsai-rebase-plan.md)). Measured on a OnePlus CPH2581 / Adreno 750 ([S110 §1](../dev-logs/sessions/session-110-the-capability-check.md)), a Snapdragon 8 Gen 3 ([S110 §2](../dev-logs/sessions/session-110-the-capability-check.md)). **Older iOS: not measured.** No llama.cpp build exists in `iosApp` | the Android route; not the web writer ([S136b §7](../dev-logs/sessions/session-136b-bonsai-on-its-own-rail.md)) | **10 of 15 broken (7 strict), 0 good** in the one-sitting, three-writer read ([S135 §4](../dev-logs/sessions/session-135-the-read.md)). *The check:* a separate sitting re-ran Bonsai on its own tuned prompt rail, and it was still broken on **9 (7 strict)**. That sitting's judges move this arm by ~4, so its count is a check on S135, not a second comparison ([S136b §4](../dev-logs/sessions/session-136b-bonsai-on-its-own-rail.md)) | **Invents:** fuses two fed items into one false claim, misreads a fed sentence, or adds what nothing fed ([S135 §4](../dev-logs/sessions/session-135-the-read.md)). Its own rail shortens the prose ~13% and does not cut the invention ([S136b §5](../dev-logs/sessions/session-136b-bonsai-on-its-own-rail.md)) | **120 s median per whole game** (×10 ladder batch, n=10), device GPU, OnePlus CPH2581 / Adreno 750 ([S110 §1](../dev-logs/sessions/session-110-the-capability-check.md)). **10.6 s per opener** on an M3 Mac, Metal, n=1 ([S136b §6](../dev-logs/sessions/session-136b-bonsai-on-its-own-rail.md)). **No per-opener figure on a phone** | Samples without a stable seed, so every comparison must clear a **~20 pp between-draw noise floor at n=10** ([verdict §a.1, §d](../notes/apple-foundation-model-verdict.md#d-compared-with-bonsai); [S77](../dev-logs/sessions/session-77-opener-verdict-rebase.md)) | Runs on a phone that has no platform model, at a 572 MB download ([S69](../dev-logs/sessions/session-69-extreme-quant-read.md)). It invents facts, so it does not write the demo ([S135 §4](../dev-logs/sessions/session-135-the-read.md), [S136b §7](../dev-logs/sessions/session-136b-bonsai-on-its-own-rail.md)) |
| **Android on-device (ML Kit / AICore)** | Gemini Nano through ML Kit's GenAI Prompt API ([S109 §3](../dev-logs/sessions/session-109-the-common-noun.md)), compiled against `genai-prompt:1.0.0-beta2` ([S110 §5](../dev-logs/sessions/session-110-the-capability-check.md)). Model version unverified: the arm reports one only after a probe succeeds ([S110 §4](../dev-logs/sessions/session-110-the-capability-check.md)), and none did ([S110 §3](../dev-logs/sessions/session-110-the-capability-check.md)) | A per-device supported list. At S110 it held Pixel 9/10/11, Galaxy S25/S26, Honor Magic, OPPO Find X8/X9/N5 and Reno 14/15, and POCO F7/F8. **Not the OnePlus CPH2581** (Snapdragon 8 Gen 3), though AICore was installed, enabled and bound there ([S110 §2–§3](../dev-logs/sessions/session-110-the-capability-check.md)) | **Blocked:** every runtime call threw `606-FEATURE_NOT_FOUND`, including after Developer Preview enrolment. A retry after a longer settling time was never run, so *not provisioned on this device* is S110's likely reading, not a measured one ([S110 §2–§3](../dev-logs/sessions/session-110-the-capability-check.md)). No later session re-tried it ([arc-map](../dev-logs/arc-map.md): no AICore row after S110) | not measured: it never generated | not measured | not measured | not measured | Unanswered rather than failed: the test hardware could not reach it |
| *reference: strong model* | `claude-opus-5-5` via `claude -p`: one call per prompt, on Apple's exact prompts, with no retry, gate, trim or mask ([S133 §5](../dev-logs/sessions/session-133-the-three-arms.md)) | hosted ([S133 §5](../dev-logs/sessions/session-133-the-three-arms.md)) | a reference only: the writer must be on-device ([S135 §3](../dev-logs/sessions/session-135-the-read.md)) | **3 of 15 broken, 12 good** in the one-sitting, three-writer read ([S135 §4](../dev-logs/sessions/session-135-the-read.md)) | **Spoils the game:** of the flagged versions the fact-check read, none was a wrong fact. With no rails it handed over the answer through two unmasked names (Oxford, Oulu), and one opener looped ([S135 §4](../dev-logs/sessions/session-135-the-read.md); [S133 §5.3](../dev-logs/sessions/session-133-the-three-arms.md)) | **8.2 s median per opener** (6.8–11.7 s, n=15), wall clock of one hosted `claude -p` call. Computed at S194 from `duration_ms` in S133's `docs/test-results/session-133/g1/arm-strong/calls.jsonl` (a local artefact, not in the public repo) | **Flattered by its judges**, which come from the same model family ([S135 §4](../dev-logs/sessions/session-135-the-read.md), limits) | The ceiling the small models are read against, ruled out as the writer by design ([S135 §3](../dev-logs/sessions/session-135-the-read.md)) |

**No speed ranking can be read from the cost column.** Its units differ: per opener or per whole game, on a phone, on a
Mac, or hosted. Apple has no phone figure at all ([verdict §d](../notes/apple-foundation-model-verdict.md#d-compared-with-bonsai):
*the comparison cannot be made*).

**The broken counts compare only inside S135.** All three writers were read there in one judge sitting. S136b re-read
Bonsai in a separate sitting, and it serves only as a check on S135's Bonsai count.

### Tried and dropped

The models tried before the three routes settled, and the ones only ever named.

| model and runtime | when | the finding that mattered | why it was dropped |
|---|---|---|---|
| **Gemma 3 1B IT**, LiteRT-LM 0.12.0, Android | the base model from S2 until S8 | Coherent, menu-grounded postcards, **but only with generate-twice-pick-better and loop detection** as a hard condition ([S2](../dev-logs/sessions/session-2-measurement.md)) | Replaced by Gemma 4 E2B at S8. On the same fixture, length loops fell 5/48 → 0/48 and the *"imagined"* conceit leak fell 4/48 → 0/48 ([S8](../dev-logs/sessions/session-8-probe-1-gemma-4-e2b.md)) |
| **Llama 3.2 1B Instruct** (4-bit, mlx, on the Mac) | S21 | Base for a LoRA training pilot: a trained form token lifted form obedience 41% → 91% ([S21](../dev-logs/sessions/session-21-pilot-gate1.md); [S23](../dev-logs/sessions/session-23-gate2-270m-conversion.md)) | Never a product candidate: a stand-in chosen because it was the easiest to train ([S21](../dev-logs/sessions/session-21-pilot-gate1.md)) |
| **Gemma 3 4B** (4-bit, mlx, on the Mac) | S22 on the Mac; never run on a device, because no deployable build existed (S35) | **Obeyed the form prompt with no training:** ≈26/32 (≈81%) ([S22](../dev-logs/sessions/session-22-path1-prompt-only-variety.md)) | Could not be deployed at a competitive size: there was no functional int4 `.litertlm`, and int8 at ≈5 GB lost size parity with E2B ([S35](../dev-logs/sessions/session-35-android-poc-model-gate.md)) |
| **Gemma 3 270M**, LoRA-trained, converted to `.litertlm` (on the Mac) | S23 | The training recipe survived conversion into the real runtime ([S23](../dev-logs/sessions/session-23-gate2-270m-conversion.md)) | The content was not usable, and the cause was base capacity, not quantisation ([S23](../dev-logs/sessions/session-23-gate2-270m-conversion.md)) |
| **Gemma 3 1B, LoRA-trained**, int8 `.litertlm`, 1.2 GB | S24 on the Mac; S36 on an Android emulator, CPU | The smallest model whose content was usable on the Mac ([S24](../dev-logs/sessions/session-24-smallest-usable-1b.md)) | On device it fell below the content floor: loops, garble, padding and confabulation ([S36](../dev-logs/sessions/session-36-trained-1b-device.md)) |
| **Gemma 4 E4B**, LiteRT-LM, 3.66 GB | S35 | Only a marginal edge over E2B, and it kept E2B's gesture floor ([S35](../dev-logs/sessions/session-35-android-poc-model-gate.md); [S36](../dev-logs/sessions/session-36-trained-1b-device.md) table) | Out: +41% size for a marginal gain ([S35](../dev-logs/sessions/session-35-android-poc-model-gate.md)) |
| **Gemma 4 E2B IT** int4, LiteRT-LM 0.12.0, 2.59 GB ([S35](../dev-logs/sessions/session-35-android-poc-model-gate.md)) | S8–S80 | **14.3 s median per opener** (planner + writer, 24 openers), device GPU, OnePlus CPH2581 ([S19](../dev-logs/sessions/session-19-deliverable-gap-audit.md); [on-device-ai-notes](../notes/on-device-ai-notes.md), performance) | Replaced by Bonsai-4B. Bonsai had the best prose of the candidates in a 572 MB bundle ([S69](../dev-logs/sessions/session-69-extreme-quant-read.md)), its GPU tier measured GO-leaning on the Snapdragon 8 Gen 3 ([S74](../dev-logs/sessions/session-74-gpu-opencl-bringup.md)), recorded as a go at [S75](../dev-logs/sessions/session-75-bonsai-rebase-plan.md), and one llama.cpp narrator serves both platforms ([S75](../dev-logs/sessions/session-75-bonsai-rebase-plan.md)). E2B was fully removed at S80 ([arc-map](../dev-logs/arc-map.md)) |
| **Bonsai-8B Q1_0**, 1.16 GB (on the Mac) | S69 | More grounded than the 4B, but it **named the country, city or language** ([S69](../dev-logs/sessions/session-69-extreme-quant-read.md)) | Not taken forward. The 4B's 572 MB fits an install-time asset pack ([S69](../dev-logs/sessions/session-69-extreme-quant-read.md)) |
| **Llama 3.2 3B**; **Llama 3.1 70B** hosted on Cloudflare Workers AI | never run | Named as candidates and still marked *Open* ([investigation](../investigation.md), axis 1 and probes 3 and 8; [S12.8](../dev-logs/sessions/session-12.8-claude-comparison.md), probe 5k) | not measured |


---

## Where each tier breaks

**Apple: the clues, the guardrail and the OS.** About 1 in 5 clues invents a fact (21 and 19 of 102, two readers),
accepted as the clue design's cost ([S159](../dev-logs/sessions/session-159-the-invention-confirm.md)). The guardrail
fails closed and cannot be turned off: a refusal loses the whole game, twice so far, both on Hungarian places
([verdict §a.2](../notes/apple-foundation-model-verdict.md#a-can-we-use-it)). The model ships with the OS, so it cannot
be pinned: after a host macOS update the iOS 26.5 simulator runtime failed 15 of 15 openers
([verdict §0c](../notes/apple-foundation-model-verdict.md#0-two-corrections-before-any-number-is-used)). Its cost, heat
and battery use on a phone are unknown.

**Bonsai: it invents, and it needs a modern GPU.** It fuses two fed items into one false claim
([S135 §4](../dev-logs/sessions/session-135-the-read.md)), and its own tuned prompt shortened the prose without cutting
the invention ([S136b §5](../dev-logs/sessions/session-136b-bonsai-on-its-own-rail.md)). On a 2018 phone (Snapdragon 845)
the GPU never engaged and one opener took about 8 minutes on the CPU
([S74](../dev-logs/sessions/session-74-gpu-opencl-bringup.md)).

**AICore: blocked before any output.** Every call threw `606-FEATURE_NOT_FOUND` on a Snapdragon 8 Gen 3 flagship with
AICore installed ([S110 §2–§3](../dev-logs/sessions/session-110-the-capability-check.md)). Even on a supported phone, the
public documentation allows inference only in the foreground, under per-app and daily battery quotas (checked
2026-10-28, [S130 §0](../dev-logs/sessions/session-130-the-options.md)).

**The hosted reference: the premise, not the prose.** It is hosted, which the question rules out, and with no rails it
gave the answer away through two unmasked names ([S135 §4](../dev-logs/sessions/session-135-the-read.md)).

## What works instead

- **The model narrates and code referees.** The guess is a map pin scored by distance. Asked to judge, Gemma 4 E2B told a
  player who guessed *China* for Kyoto *"you've got the country!"*
  ([S42](../dev-logs/sessions/session-42-qa-dropped-clue-opener-fixes.md)) and answered 7 of 100 decisive yes/no
  questions about obscure things confidently wrong (0 of 95 on famous ones) ([S43](../dev-logs/sessions/session-43-twentyq-breakpoint.md)).
- **Retrieval is the feed.** Of 119 Apple openers that named their town, all took it from the fed message. Where the
  feed had a hole the answer fitted, one later game filled it from recall
  ([verdict §c](../notes/apple-foundation-model-verdict.md#the-opener--yes-this-is-where-it-works)).
- **Mask the answer; do not cut it out.** Cutting the town from the fed text left holes the model copied to the screen,
  and missed the name inside a fed place name. The mask covers each answer term on display
  ([S125](../dev-logs/sessions/session-125-the-loop-nobody-could-count.md)).
- **The input and its order, not an agent.** Four other ways to feed the day (an agent, two lists, a moved centre) were
  each paired against the main pipeline,
  which won or tied every blind story read except against MapKit, which the web game cannot use. Wrong-town stops traced
  to the input, not to what the model knew ([agentic-day findings](../notes/agentic-day-findings.md);
  [S184](../dev-logs/sessions/session-184-the-paired-read.md)).
- **Rules are earned on the model in use.** A prompt gains a rail only on measured output
  ([S120 §3](../dev-logs/sessions/session-120-the-prose-arms-and-the-invitation.md)), and each route has its own default
  ([S162 §5](../dev-logs/sessions/session-162-the-no-count-arm-and-one-arm-per-model.md)). On Apple the decoder was the
  largest lever: top-k sampling with a stable seed cut the longest opener from 1,504 words to 218
  ([verdict §b](../notes/apple-foundation-model-verdict.md#decoder--yes-and-it-is-the-largest-lever-found)).

## How it was measured

- **Paired on fresh draws:** each comparison draws its own random places, runs every arm over them and never reuses them
  ([S113](../dev-logs/sessions/session-113-the-four-levers-and-the-picker.md)). n=12 steers and n≈30 concludes
  ([S116](../dev-logs/sessions/session-116-the-playtest-fixes-and-the-baseline.md)).
- **Determinism as an instrument:** Apple replays byte-identical for the same place, prompt and seed, so a paired read
  works at n=12. Bonsai has no stable seed, so an effect must clear a ~20 pp spread between draws at n=10
  ([verdict §a.1, §d](../notes/apple-foundation-model-verdict.md#d-compared-with-bonsai)).
- **Placebos:** a meaningless prompt change of the same length showed that the words behind S118's proposed mechanism
  were doing none of it ([S119 §1](../dev-logs/sessions/session-119-the-placebo-the-playtest-and-the-verdict.md);
  [verdict §e.1](../notes/apple-foundation-model-verdict.md#e-anything-else)).
- **Readers varied, not repeated:** two subagent readers on one prompt agreed 98% on invention, so they were one reader;
  a different model and rubric agreed 90.4% ([S158](../dev-logs/sessions/session-158-the-own-words-confirm.md);
  [S159](../dev-logs/sessions/session-159-the-invention-confirm.md)).

**Where not to trust the numbers.** Every Apple figure is from a Mac
([verdict §0b](../notes/apple-foundation-model-verdict.md#0-two-corrections-before-any-number-is-used)). The three-writer
read's judges come from the reference model's family, which flatters it
([S135 §4](../dev-logs/sessions/session-135-the-read.md)). Two human reads of one batch disagree on 2 of 12, so a broken
count compares only within one sitting ([S118](../dev-logs/sessions/session-118-the-quality-instrument-and-the-framing-arm.md)).
The counters measure defects, not quality: four openers graded broken scored clean on every one
([verdict §e.4](../notes/apple-foundation-model-verdict.md#e-anything-else)). And the agentic probe ran at n=12
throughout, so its answers steer and none concludes ([agentic-day findings](../notes/agentic-day-findings.md)).

## Where to go next

- **Routes:** [Apple](../notes/apple-foundation-model-verdict.md) · Bonsai: [carried](../notes/carried.md),
  [on-device AI notes](../notes/on-device-ai-notes.md) · [AICore](../dev-logs/sessions/session-110-the-capability-check.md)
  · [agents](../notes/agentic-day-findings.md). **Method:** [lessons](../notes/lessons.md),
  [methodology principles](../notes/methodology-principles.md), [tools](../notes/tools.md). **Record:** [arc-map](../dev-logs/arc-map.md).
- **[Part 1](part-1-methodology.md)**, the methodology, dates from S19–S20 and was refreshed at S196–S197; its *feed and
  judgement* section is kept from Part 2. **Parts [2](archive/part-2-breakpoint-map.md) and [3](archive/part-3-planning.md)**
  are archived: Part 2's tiers are answered on this page, and Part 3's plans have all run
  ([results-writeup §4](../plans/results-writeup.md#4--parts-13-what-is-stale-and-what-happens-to-each)).
- **Raw outputs** in `docs/test-results/` are local and not in the public repo; the session files quote what this page uses.
