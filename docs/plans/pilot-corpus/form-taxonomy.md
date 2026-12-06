# Pilot gold-seed corpus

The hand-written gold seed for the [controllability pilot](../custom-model-controllability-pilot.md).
These human-authored exemplars (a) **define** each FORM, (b) carry Pip's voice + the
leak discipline, and (c) **few-shot the teacher** when bulking the corpus (pilot step 4).
They are training *targets*, never prompt content — so they don't crystallise (#16).

## The form taxonomy — 8 authored, **6 LOCKED for training/rotation** (S22)

Each form is a **structural condition**, not example text (#16). The "auto-check" column is
what the judge-filter (pilot step 5) can verify mechanically.

**Form set LOCKED at Session 22** (multi-seed-confirmed, 3 seeds × 4 menus): keep the 6
reliably-obeyed shapes; **drop `MOMENT` + `REVERSE`** — they're coin-flips even on a 4B base
prompt-only (MOMENT 7/12, REVERSE 6/12), the conceptually hardest to obey, and weakest for the
guess goal (REVERSE = gimmick; MOMENT *reduces* locale-clue spread). A coin-flip form in
rotation is anti-variety. The gate-1 corpus (`gold-seed.jsonl`, `teacher-raw.jsonl`) keeps all 8
authored as the record; the **training split and the A/B rotation use the 6** (driven by
`stock_baseline.LOCKED_FORMS`). MOMENT/REVERSE stay runnable explicitly via `--forms`.

| Token | Structural condition | Distinct on | Auto-check | S22 |
|---|---|---|---|---|
| `CHRONO` | The day in order, one stop leading to the next, connected full-sentence prose. **The default — include it so the model still does it on request.** | baseline | partly | **keep** |
| `LIST` | A numbered sequence; each stop or observation its own numbered line; minimal connective prose. | segmentation | **yes** (numbered lines) | **keep** |
| `SNAPSHOTS` | Three to five captioned fragments — each a short `Label — caption` line. | segmentation | **yes** (label lines) | **keep** |
| `CAPTION` | One compressed block, ~40–60 words — a single image of the day, like the line under a photograph. | compression | **yes** (word count) | **keep** |
| `NOTEBOOK` | Jotted working notes: fragments, dashes, abbreviations, no full sentences. | grammar | partly (fragment ratio) | **keep** |
| `LETTER` | Written as a letter to the reader: opens addressing them, second-person "you," closes with a sign-off line. | addressing | partly (open/close address) | **keep** |
| `MOMENT` | A single scene held still: one place, a span of minutes, no "then/after/later," no moving on. | temporal scope | no (semantic) | ~~drop~~ |
| `REVERSE` | The day told **end-first**, working back to where it started. | temporal order | no (semantic) — the hardest obedience test | ~~drop~~ |

> **Letter-greeting bleed (S22):** prose forms tend to open "Dearest…/Pip", which makes `CHRONO`
> overlap `LETTER`. De-greeting CHRONO is a cheap product fix to recover a clean 6th distinct
> shape — noted, not applied here.

## Design rules the gold set models (every example obeys these)

1. **Conditions, not examples (#16).** The prompt names forms abstractly; these gold texts
   are training *targets*, never shown in the prompt — so no crystallisation.
2. **Content constant, structure variable.** Within a menu, every form carries the *same*
   clues; only the structure changes. That contrast is the training signal. Cross-*menu*
   variety (4 menus here, ~30–60 in the full corpus) is what stops any single motif
   crystallising.
3. **Clue-sufficiency is invariant; length is not.** Openers ~120–200 words; `CAPTION`
   ~40–60; `LIST`/`NOTEBOOK` 6–8 lines. But **every form must reach the country (ideally
   region) from the opener alone** — clue rounds are backup, not the primary signal (#9).
   Short forms hit this by *density* (every line a distinct clue), never by going vague —
   **mush is the failure mode, not leaks.**
4. **Leak vs clue (player-relative; #15).** Name dishes, region-adjectives, cultures, and
   *features* — Welsh cakes, haggis, a pasty, a wool church, a narrow-gauge railway: these
   are **clues**. Never name the city / country / famous-landmark proper noun: that's the
   **leak**. (A famous place resolves from *fame* even names-stripped; an obscure named
   feature requires *knowledge* — so the named feature is a clue, not a giveaway.)
5. **Voice may vary across forms.** Pip reads differently in `LETTER` vs `NOTEBOOK` vs
   `MOMENT` — clipped, warm, still. This is wanted: the pilot is a proof-of-concept on
   *steering* a small model, and voice-freshness across forms is a feature, not a drift.
6. **`SNAPSHOTS` uses plain `Label — caption` lines, not markdown bold** — so the model
   isn't taught to emit markdown artifacts (a historically-suppressed reflex).

## The menus (4, spanning anchor types — the guesser-spread design)

| id | anchor_type | sketch | guess difficulty |
|---|---|---|---|
| `m1` | `mountain-village` | slate / narrow-gauge / Welsh-cakes (Llanberis-type) | obscure town; country via slate + dishes |
| `m2` | `famous-city` | castle-crag / Royal-Mile / haggis (Edinburgh-type) | **giveaway-famous (G1)** — solvable even names-stripped |
| `m3` | `coast` | art-gallery-over-surf / pasty / granite-lanes (St-Ives-type) | **region-reachable, town-obscure (G3 sweet spot)** |
| `m4` | `inland` | honey-limestone / wool-church / Sunday-roast (Cotswold-type) | obscure inland; country via stone + church + roast |

## The data

[`gold-seed.jsonl`](gold-seed.jsonl) — **32 examples** (4 menus × 8 forms; the MOMENT/REVERSE
exemplars remain as the gate-1 record but are not used in the locked-6 training split). Schema per line:

```
{ "menu_id": "m1",
  "anchor_type": "mountain-village",
  "form": "CHRONO",
  "menu": "<the grounded menu text>",
  "postcard": "<human-written postcard for this menu, in this form>" }
```

## Next (pilot steps 4–7)

- **Expand (step 4):** a teacher bulks these to ~30–60 menus × 8 forms, few-shot on the gold
  so voice + form match; pull the extra menus from our on-disk S16/S18 + recorder pairs.
- **Judge-filter (step 5):** form-adherence (auto-check the verifiable forms) + grounding +
  no-leak + clue-sufficiency + voice/length.
- **Eval split (step 7):** hold out a couple of these menus, run *the locked 6 forms* on them
  tuned-vs-stock — that A/B (does the tuned model diverge across forms where the stock model
  collapses?) is the entire pilot read.
