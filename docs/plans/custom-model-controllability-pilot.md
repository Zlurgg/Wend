# Plan — Controllability pilot: a trained, steerable small model

> **Status: design only (sketched S18, 2026-06-22; training-data sourcing +
> creation procedure added S20, 2026-06-23 after web research). Not started.** No
> code, no training run yet. This specs the cheapest experiment that tests one thesis
> before any commitment to the (large) "train a specialised model" direction.
> It is the concrete shape of **Path 3** from [`investigation.md`](../investigation.md)
> ("training a specialised model") and the top branch of a Path-2 breakpoint map.

## Why this exists

Across S14a/S14b/S16 the framework hit a limit it cannot cross: the stock model
has **one dominant writing mode it collapses into, and resists external
steering**. V3 (ask the model to self-generate variety) recursed to a single
moodboard angle; V5 form-rotation (feed form as an external condition) only
partly grips because the stock model slides off the instruction. Result:
day-to-day sameness, worst on landmark-monodominant anchors (S16).

The model is **stateless** — it will never "remember" yesterday's postcard, and
that is not the lever. The *pipeline* already holds the variety-state (the S13b
recorder + the rotation index). The missing piece is a model that **obeys** that
state. Hence the thesis.

## The thesis (the one thing the pilot tests)

> **Training a small model for *controllability* — reliable obedience to an
> external "today's form = X" conditioning token — makes the pipeline's existing
> variety levers (V5 form-rotation) grip where they slide off the stock model.**

NOT "train it to write better postcards" (that is style transfer and could make
it *more* samey). The win is the division of labour: **pipeline holds the
memory/variety-state; the model becomes obedient to it.** It attacks the floor at
the substrate instead of patching around it.

**Pilot success criterion (binary, cheap to read):** on a fixed menu, rotating
the form token across N distinct forms produces N *structurally distinct*
openers from the **tuned** model, where the **stock** model collapses them toward
its default. Measured with the instruments we already built (below), not by eye.

If the thesis fails on an easy-to-train model, we do **not** pursue the
production fine-tune — that is the point of doing this first.

## Scope discipline — decouple pilot model from production model

The pilot tests a *mechanism*, not a shippable artefact. So:

- **Pilot base model = whatever has the most mature LoRA tooling** — vanilla
  **Gemma 3 1B**, **Llama 3.2 1B**, or **Qwen2.5 1.5B**. These have rock-solid
  `peft`/`unsloth`/`mlx-lm` support.
- **Production base model = Gemma E2B** (the shipped one) is a *later* concern.
  Its Gemma-3n MatFormer architecture has newer, less-proven LoRA + on-device
  conversion support — don't let that risk block the thesis test.

This means a pilot pass needs **zero on-device conversion** — we evaluate the
tuned model on the host (Python), comparing it to the stock model on the same
fixtures. On-device packaging is a downstream concern only if the thesis holds.

## Compute — can we train in-house? Yes, plausibly, with no paid GPU

| Route | Cost | Notes |
|---|---|---|
| **Apple Silicon Mac, `mlx-lm` LoRA** | **free, local** | LoRA on a 1–2B model fits unified memory (16GB tight, 32GB+ fine). Slow vs a datacentre GPU but a pilot run is hours. Truly in-house. |
| **Free cloud GPU** (Kaggle / Colab free T4) | **free** | QLoRA on a ~2B model fits a 16GB T4. Account, not billing. Verify current free-tier quotas at run time. |
| Rented cloud GPU (RunPod/Lambda) | paid | Faster; only if the free routes prove too slow. Not needed for a pilot. |

**The compute is the cheap part.** The budget line is **corpus generation** (next
section) — distilling from a hosted teacher is pay-per-token API. The pilot
corpus is deliberately small to keep that bounded, and reuses data we already
have.

## The corpus — form-conditioned, grounded, diverse

The corpus is the whole ballgame: train on a *form-diverse* set or the model
collapses *harder*. Shape of each training example:

```
INPUT  : <the constrained-RAG menu for a place>  +  FORM = <one structural form>
OUTPUT : a postcard for that menu, written in that form
```

- **Forms (the conditioning axis)** — a curated set of real structural
  conditions (NOT named clichés — per #16, conditions not examples). Reuse the
  V5 `FORM_VARIANTS` thinking: e.g. *very short clauses no connectives one
  observation per line* / *single-scene moment* / *numbered list of stops* /
  *letter to a friend* / *captioned snapshots* / *chronological walk* (the
  default — include it so the model still does it on demand). ~6–10 forms.
- **Grounding** — menus come from the **real data layer we already have**
  (S16 Wikivoyage batches, the recorder JSONs, the S18 corpus). The model must
  stay a narrator over a menu (constrained-RAG, #2) — the corpus enforces this by
  always pairing a menu with its postcard.
- **Where the OUTPUT postcards come from — "the teacher":** each (menu, form)
  pair needs a postcard written for it. We don't hand-write hundreds; a stronger
  model writes them and the small model learns to imitate (this is
  *distillation*). The teacher choice is the cost lever (next).
- **Size (pilot):** small on purpose — e.g. ~30–60 menus × ~8 forms = a few
  hundred examples. Enough to test the mechanism; not a production corpus. LoRA
  can learn from surprisingly little *clean, form-diverse* data — diversity beats
  volume here.

### Teacher options — paid vs free (the real cost lever)

The compute (training) is cheap; **generating the OUTPUT postcards is the budget
line.** Options, costliest to free:

| Teacher | Cost | Tradeoff |
|---|---|---|
| **Hosted** (Claude/GPT) | pay-per-token API | Best, cleanest, most form-distinct outputs — the strong-teacher path. A clean use of the hosted tier Q4 measured. **Needs billing.** |
| **Free local/cloud model** (our Gemma, or a stronger open model on free Colab/Kaggle) | **free** | Weaker teacher → noisier, less cleanly-distinct forms. **And the student can only learn forms the teacher can actually produce** — a too-weak teacher muddies the very thesis. May be fine for a *pilot* (does the student obey a form token *at all*?), not for production. |
| **Reuse pairs already on disk** | **free** | The S16/S18 batches + S13b recorder JSONs are real `(menu → postcard)` pairs the on-device model already produced — grounded, ours, free. **Gap:** not form-labelled and not form-diverse (which is the whole point), so they're a *base to augment*, not the corpus. |
| **Hand-written gold set** | **free (time)** | A handful of human-written form exemplars per form. Tiny, high-quality; for a pilot this alone might suffice. The cleanest free route. |

**Free is achievable** — by swapping the *paid* teacher for a *free* one (or
hand-writing a tiny gold set), not by avoiding the pairing work. Mix-and-match is
fine (e.g. hand-write a few gold examples + bulk them out with a free local
teacher).

### Reusing existing data — what the landscape offers (S20 web research)

The question "is there training data we can use instead of generating our own" was
researched against the current (June 2026) dataset landscape. **Answer: no drop-in
dataset exists, for a structural reason** — the corpus needs three properties at
once (grounding to our menu #2; a labelled *structural-form* axis; Pip's postcard
voice with no leaks), and every public dataset family supplies one or two but never
all three, always missing the property that is *ours*:

| Family | Has | Missing |
|---|---|---|
| Data-to-text (E2E, WebNLG, ToTTo, DART) | grounding (struct input → text) | form axis; voice (factual, ~1-sentence) |
| Style-transfer parallel (GYAFC, CDS-11) | form-conditioning (content × style) | grounding; our *structural* forms |
| Format/instruction-following (Tulu 3, RLVR-IFEval; IFEval itself is eval-only) | the **controllability mechanism** (obey a verifiable "write in form X") | grounding; our domain/forms |
| Travel domain (TravelPlanner, travel-conversations, tourism finetunes) | travel domain | wrong task (planning/QA/recommendation — no narration, no forms) |

But the research **narrows what we generate**, because the three properties can be
sourced *separately* rather than all from one corpus:

1. **The mechanism is reusable — don't generate it.** "Obey a conditioning
   instruction" is a general capability open format-following data already teaches.
   **Start from an instruction/format-tuned base** (Gemma 3 1B-it / Llama 3.2
   1B-Instruct / Qwen2.5-1.5B-Instruct — all already format-tuned) so the model
   knows *how* to obey a token before we teach it *our* forms. A slice of open
   format-following data (Tulu 3's SFT mix) is an optional co-train, likely
   unnecessary for a pilot since the instruct base covers it. De-risks the thesis
   half for free.
2. **The grounding is reusable — we already have it.** Our on-disk `(menu →
   postcard)` pairs (S16/S18 batches, S13b recorder JSONs) supply the grounded
   inputs; they only lack a FORM label. So "generate our corpus" is really
   *re-label + augment our own pairs across the form axis*, not build from zero.
3. **Only the form-diversity + voice slice is genuinely ours — generate it, small.**
   That slice *is* the thesis; nobody has "grounded travel-menu narrated in a
   conditioned structural form" because that is exactly the experiment.

This matches the field norm: the 2025–26 strong small models were all built by
generate-your-own distillation, and the standard 2026 niche-task recipe is seed →
expand (Self-Instruct / Evol-Instruct) → **judge-filter** (the single highest-value
step — filtering by LLM-as-judge matches training on the full unpruned set). The
reusable asset for the domain half is the *recipe*, not a dataset.

**Considered — DPO de-slopping datasets (e.g. [`sam-paech/gutenberg3-…-dpo`](https://huggingface.co/datasets/sam-paech/gutenberg3-generalfiction-scifi-fantasy-romance-adventure-dpo)).** A class of `prompt/chosen/rejected` DPO sets where `chosen` is human-written Gutenberg fiction and `rejected` is an AI version of the same passage — built to push a model *off* its homogenised "AI-slop" default toward more human, varied prose (~5,652 examples / 629 public-domain novels). **Not our corpus**, for three reasons that recur: no grounding (the input is a free narrative prompt → trains *free invention*, the #2 failure), no form-conditioning axis (it tunes prose *quality*, gives no triggerable knob), and wrong voice (pre-1928 literary register — the opposite of Pip's terse present-day postcard). It is also the *wrong method* for our thesis: **DPO nudges an existing tendency (de-slop the default); SFT installs a new triggerable capability (obey a FORM token).** Our thesis wants the knob → SFT. *But* it flags a real **sibling lever** worth filing: DPO de-slopping attacks the same homogenised-default enemy that underlies the variety floor. The gutenberg *recipe* is adaptable to a **grounded** version — `chosen` = a good on-voice postcard for a menu, `rejected` = the stock model's samey version of that same menu — as an optional **Phase B** *after* the SFT controllability pilot. It still needs our own `chosen` examples (saves no corpus work) and still gives no control knob, so it complements rather than replaces the pilot.

### If you go hunting on HF / Kaggle — what to search, what you'll find

The searches confirm the no-drop-in conclusion but surface the reusable pieces. Hunt per-ingredient, not for one magic corpus:

| Hunting for | Search terms | What returns / verdict |
|---|---|---|
| **The mechanism** (most reusable) | `instruction following`, `IFEval`, `RLVR-IFEval`, `Tulu 3 SFT`, `format following`, `constraint following` | SFT data teaching "obey a verifiable format instruction" — the one genuinely reusable asset (optional co-train; Tulu 3 mix is permissively licensed) |
| **Grounded generation** (reference only) | `data-to-text`, `E2E NLG`, `WebNLG`, `DART`, `table-to-text` | structured-input → text — our exact shape, but factual / ~1-sentence / wrong voice; we already have our own menus, so reference only |
| **The de-slop sibling lever** (Phase B) | `creative writing DPO`, `gutenberg dpo`, `anti-slop`, `human-like writing preference` | DPO sets like the one above — wrong grounding/voice, but the technique for an optional Phase B |
| **The form axis** (closest to forms) | `text style transfer`, `controllable text generation`, `style conditioned generation` | parallel style corpora — formality/author taxonomy, not our *structural* forms |
| **The domain** (mostly wrong task) | `travelogue`, `place description`, `wikivoyage`, `trip report` | planning / QA / recommendation sets — wrong task, no narration |

Evaluate any candidate on four filters: (1) **task** = text-generation, not classification/QA; (2) **grounding** — does the input ground the output in *given facts*, or is it free-write? (free-write teaches invention — disqualifying, #2); (3) **format** — SFT `(input→output)` installs a *capability*, DPO `(chosen/rejected)` nudges a *tendency*; pick the one matching the goal; (4) **licence** — permissive (Apache / MIT / CC-BY / ODC-BY); avoid `-NC` or unspecified for a model you intend to ship.

### Why NOT just scrape short-story formats off the internet

A tempting "free corpus" idea that **does not work as training data**, for a
specific reason: scraped stories give the **output half without our input half**.

- **No grounding to our menus.** The skill is narrating *these real features of
  this place*. A scraped flash-fiction piece isn't tied to our York menu —
  training on it teaches **free invention**, the exact hallucination failure
  constrained-RAG (#2) exists to prevent. It would actively *hurt*.
- **No FORM labels.** Controllability needs each example tagged with its form;
  scraped text is unlabelled, and labelling it means running a model over it —
  back to teacher cost.
- **Wrong voice/constraints** (Pip's conceit, no leaks, action-first) and
  **licensing** — shipping a model trained on scraped copyrighted text is a real
  legal problem independent of quality.

**Scraped short-form genres have one legitimate, free role: a *reference* for
designing the FORM taxonomy** (what "telegram" vs "captioned snapshots" vs
"numbered list" actually look like structurally) — design input for *us*, not
training pairs for the model.

## Creating the corpus — the concrete procedure

What it actually takes to build the pilot corpus, given the sourcing above (reuse
the mechanism + our menus; generate only the form/voice slice). Seven steps; the
only real time-cost is step 3 (the gold set).

**Step 0 — Pick the base model.** An instruction/format-tuned small model with
mature LoRA tooling: Gemma 3 1B-it, Llama 3.2 1B-Instruct, or Qwen2.5-1.5B-Instruct.
Format-obedience is partly pre-installed (sourcing finding 1); we add *our* forms.

**Step 1 — Define the FORM taxonomy (the conditioning axis).** ~6–10 structural
forms, each a stable token + a *structural condition* (NOT example text — #16:
conditions, not examples). Include the default so the model still produces it on
demand. A short-form genre study is a legitimate free *reference* for designing
these (the one valid use of scraped formats, below), not training data. Starting
set:

**The taxonomy is drafted** — canonical version + the design rules live in
[`pilot-corpus/form-taxonomy.md`](pilot-corpus/form-taxonomy.md). The settled 8:

| Token | Structural condition (what defines the form) | Auto-verifiable? |
|---|---|---|
| `CHRONO` | chronological account, one stop after the next (the default — include it) | partly |
| `MOMENT` | a single scene, one place, held still — no day-spanning | no |
| `LIST` | a numbered sequence of stops, one line each | **yes** (numbered lines) |
| `SNAPSHOTS` | 3–5 captioned fragments, each a plain `Label — caption` line (not markdown) | **yes** (label lines) |
| `CAPTION` | one compressed block, **~40–60 words** — a single image, like a photo caption | **yes** (word count) |
| `NOTEBOOK` | jotted notes: fragments, dashes, abbreviations, no full sentences | partly (fragment ratio) |
| `LETTER` | addressed to the reader; opens addressing them, 2nd-person, closes with a sign-off | partly |
| `REVERSE` | the day told end-first, working back to the start | no — the hardest obedience test |

The auto-verifiable column matters for step 5 — some forms are checkable like IFEval
constraints, making the filter cheaper.

**Clue-sufficiency is invariant; length is not.** Openers (`CHRONO`/`MOMENT`/`SNAPSHOTS`/
`LETTER`/`REVERSE`) ~120–200 words; `CAPTION` ~40–60; `LIST`/`NOTEBOOK` 6–8 lines. But
**every form must reach the country (ideally region) from the opener alone** — clue rounds
are backup, not the primary signal (#9). Short forms hit this by *density* (every line a
distinct clue), never by going vague: **mush is the failure mode, not leaks.** A `CAPTION`
that's atmospheric-but-unguessable is a *bad* gold example — it teaches the wrong target.

**Step 2 — Assemble the menus (grounded inputs, reused).** Extract the `(menu)` half
from our on-disk pairs (S16/S18 Wikivoyage batches + S13b recorder JSONs). ~30–60
distinct menus, deliberately spanning anchor types (town / mountain / coast /
globally-famous / obscure) so grounding diversity is covered and the variety read
isn't confounded by a single anchor type. No generation — this is our data.

**Step 3 — Hand-write the gold set (the quality + diversity seed). DRAFTED (S20) —
[`pilot-corpus/gold-seed.jsonl`](pilot-corpus/gold-seed.jsonl), 32 examples (4 menus ×
8 forms), spanning anchor types (mountain-village `m1` / famous-city `m2` / coast `m3` /
inland `m4`).** They do three jobs: crisply *define* each form, carry Pip's voice + the
no-leak constraint correctly, and few-shot the teacher in step 4. The only real time cost
(a few hours) and the cleanest free route. Schema per example (the seed adds `menu_id` +
`anchor_type`):

```
{ "menu": "<the grounded menu text>",
  "form": "LIST",
  "postcard": "<human-written postcard for this menu, in this form>" }
```

**Step 4 — Bulk out with a teacher.** For the remaining menu × form cells, generate
the OUTPUT postcard with a teacher conditioned on (menu + FORM-condition + 1–2 gold
examples of that form as few-shot, so voice + form match). Teacher = free local (a
stronger open model on MLX/Colab) for a free pilot, or hosted (Claude/GPT) if billing
appears — the gold few-shots keep either teacher on-voice. Target a few hundred pairs.

**Step 5 — Judge-filter (the critical step).** Validate every generated pair and drop
failures: (a) **form-adherence** — auto-check the verifiable forms (numbered lines,
clause length), LLM-judge the rest; (b) **grounding** — mentions menu items, no
fabricated places (#2); (c) **no leak** — no bare city/country, incl. compound forms
(#21); (d) **voice + length band**. Per the research this filter is the
highest-leverage quality step — a small clean set beats a large noisy one.

**Step 6 — Format as training pairs.** `INPUT: <menu> + FORM=<token>` → `OUTPUT:
<postcard>`, JSONL in the base model's instruction format. The FORM token is the
conditioning signal the thesis tests.

**Step 7 — Hold out an eval split.** Reserve menus (and run *all* forms on them) for
the A/B variety read — tuned vs stock on identical (menu, rotated-form) inputs,
scored by the S16 variety metric + the guesser-eval. The fitness function, kept
strictly separate from training data.

Net: steps 0–2 and 7 are reuse/scripting; step 3 is the few-hour human seed; steps
4–6 are a scripted generate → filter → format pass. The corpus is small by design — a
few hundred form-diverse, grounded, judge-filtered pairs — because diversity, not
volume, is what a controllability LoRA needs.

## Training

- **Method:** LoRA / QLoRA (parameter-efficient; the base weights are frozen, we
  train small adapters). Standard recipe via `mlx-lm` (Mac) or `peft`/`unsloth`
  (cloud GPU).
- **Objective:** standard supervised fine-tune on the (menu+FORM → postcard)
  pairs. The model learns to *condition on the FORM token*.
- **Guardrail against forgetting/overfit:** keep it light (low LoRA rank, few
  epochs); the constrained-RAG menu keeps outputs grounded; the form-diverse
  corpus is the main defence against collapsing into one mode.

## Evaluation — reuse the instruments we already built

This is where the "drift" instruments pay off — they are the fitness function:

1. **Variety / form-responsiveness (the core read):** same menu, rotate the FORM
   token across all forms → measure structural divergence of the openers
   (word-overlap / the S16 variety metric). **Tuned model should diverge across
   forms; stock model should collapse.** That gap *is* the thesis result.
2. **Guessability didn't regress** (the [`guesser_eval`](../../tools/guesser_eval/)
   runner): the tuned model's openers must stay as guessable as the stock model's
   — controllability must not cost locale-distinctiveness. (Offline `--mock` for
   plumbing; a real run is gated/billed, per [[feedback-guesser-eval-explicit]].)
3. **Grounding / no-fabrication:** spot-check that tuned openers still narrate the
   menu (constrained-RAG held), don't hallucinate places, don't leak.

A/B the **tuned vs stock** base model on the **same fixtures** — one variable
(the adapter).

## Risks / unknowns to name up front

- **Overfit-to-sameness** — a non-diverse corpus makes it *worse*. Corpus
  diversity is the mitigation and the main risk.
- **Catastrophic forgetting** — narrow tuning can lose general capability. Light
  LoRA + grounding menu mitigate.
- **Teacher cost** — corpus generation is the real budget; pilot keeps it small.
- **Production-model gap** — pilot uses an easy-to-train model; carrying a
  positive result to Gemma E2B + on-device conversion (LiteRT-LM loading a
  fine-tune) is a *separate, later* verification, not part of the pilot.
- **"Free GPU" quotas drift** — verify Kaggle/Colab limits at run time.

## What a positive result means for the investigation

It reframes the deliverable: the answer shifts toward **Path 3** — *"don't tune a
general 1–2B model's prompt forever for day-to-day variety; distill a
controllable specialised one — here's the recipe,"* or, at minimum, adds that as
the **top branch of the Path-2 breakpoint map**. A negative result is equally
publishable: *"even a trained small model can't be made reliably steerable at
this scale"* — a sharper, evidence-backed Path-3 caution than we can write today.

## Decision gates (do not skip in order)

1. **Thesis test (this pilot):** easy model + small form-conditioned corpus +
   LoRA + the A/B variety read. Cheap, in-house-possible. → go/no-go.
   **DONE — S21, POSITIVE** (Llama-1B host-side; form-obedience 41%→91%, shapes 3–4→5–7;
   see [`session-21-pilot-gate1`](../dev-logs/sessions/session-21-pilot-gate1.md)).
2. Only if (1) passes: redo on the production base + verify on-device conversion (LiteRT-LM)
   + a larger corpus. **Base decided S21; gate-2 toolchain de-risk DONE on Gemma 3 270M
   (S23) — host-side end-to-end PASS.** Trained 270M obeys the bare FORM token (host A/B
   stock 4/24 → tuned 20/24) and the skill **survives merge → int8 `.litertlm` convert →
   the real LiteRT-LM runtime** (stock 4/24 → tuned 19/24), **all converted natively on the
   Mac** (the "needs Colab/Linux" caution didn't hold; pin `litert-torch-nightly==dev20260623`).
   **Smallest-functional = 435 MB int8** (262k-vocab embedding is the int4 floor). **Remaining
   in gate 2: the literal on-device Android run** ([`session-24-gate2-ondevice-run`](../handovers/session-24-gate2-ondevice-run.md))
   — then port to Gemma 4 E2B. Read-first
   [`gate-2-ondevice-base-selection`](gate-2-ondevice-base-selection.md) (S23 evidence section);
   data [`session-23-gate2-270m-ondevice-conversion`](../test-results/session-23-gate2-270m-ondevice-conversion.md).
3. Only if (2) passes: integrate the adapter into the shipped pipeline + measure
   end-to-end with the recorder + guesser-eval.

## What this plan is NOT

- Not a commitment to train a model — it is the experiment that *decides* whether
  to.
- Not started — design only. Running step 1 needs a (small) corpus + a training
  environment (Mac MLX or free cloud GPU).
- Not a replacement for the deliverable gap-audit — it is a parallel, higher-risk
  higher-ceiling thread the audit should weigh against the write-now option.

## Read-first when this is picked up

- [`investigation.md`](../investigation.md) Path 3 + the four refinement axes
  (axis 1 = model choice).
- [`session-14a-path-c-enrichment-spike`](../dev-logs/sessions/session-14a-path-c-enrichment-spike.md)
  + [`session-14b-armature-prompt-diagnostic`](../handovers/session-14b-armature-prompt-diagnostic.md)
  — where the stock-model steerability floor was diagnosed (V3 recursion, V5
  partial grip).
- [`session-16-data-layer-rewrite`](../dev-logs/sessions/session-16-data-layer-rewrite.md)
  — the menus the corpus draws on + the variety metric.
- `tools/guesser_eval/README.md` — the eval harness reused here.
- Methodology #1 (variance+selection), #2 (constrained-RAG), #16 (conditions not
  examples), #20 (framework substitutes structure for reasoning — a trained model
  changes the substrate instead).
