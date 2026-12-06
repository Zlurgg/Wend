# The clue SELECTION arm (S105) — offer the ranking, let the model choose

**Built S105, unrun.** The question is the road's step-2 question, arrived at from the other side:
*are thin clues a **sourcing** problem or a **selection** problem?*

---

## What it changes, in one line

The baseline deals the town pool into three disjoint slices of **two** and the narration prompt says
*"pick one thing"*. The arm offers the deal's ranking **whole (six)**, asks the model in a separate
generation which one says most about where this is, and then narrates **that one alone** with
`CLUE_TASK_TOWN_V1` byte-identical.

## Why it is two generations and not one clause

S76 tested the merged form — *"build around the most distinctive thing"* — and measured it failing
twice: it **over-stripped the prose to a plaque**, and it **confabulated specifics on thin input**
(the USA case invented *"fermented mustard… elders"*). The standing rule from that read is that clue
tasks stay in the **narrate-the-thing** register, because inviting the model to *point at / place*
the location is what makes it reach for invented origins.

Splitting the stages keeps that rule whole. Stage 1 **can only emit a number**, so there is nothing
in it to confabulate — a bad pick is a worse clue, never an invented fact. Stage 2 is the measured
prompt, unchanged.

It is also the right side of the gate principle: the model judges from **data-in-hand** (six lines
with their descriptions, in front of it) rather than from **sparse per-entity recall**. It is never
asked *how famous is this*, which it cannot know — only *which of these six says most about where we
are*.

## Light touch

Stage 1 is one sentence and asks one thing:

> Which one of these would tell someone the most about where this place is? Answer with its number only.

No worked example, no criteria list, no persona. The model's judgement is the output we want to read;
scaffolding it would make the read about the scaffold. Nothing here is keyed to any place, any
country, or any category — the arm is a mechanism, and a place it does badly on is a result.

## Pre-registered read — write this down BEFORE the batch

### The trap: the grounding denominator MOVES, on purpose

`named` is counted against the pool, and the pool is **2 on the baseline and 1 under the arm**. With
`MIN_CLUE_NAMED = 1` that makes the arm's grounding gate **strictly harder**: the baseline may name
either of two items, the arm must name the one it chose.

⇒ **A higher retry rate under the arm is expected and is not evidence the clues are worse.**
`grounded 21/25` and `grounded n/25` are not the same measurement across arms. Read `gate retried`
and the drop count with this in hand, or do not read them.

### Rows

| row | baseline (S105, fresh draw) | what the arm has to do |
|---|---|---|
| `CLUE PICK` parsed | n/a | **the gate on everything else.** If nothing parses, the batch is the baseline wearing the arm's name |
| chose OVER the ranking | n/a | if this is 0, the deal already picks what the model would — a real and useful negative |
| grounding | 21/25 | **not comparable** — see above |
| `gate retried` | 7/40 | expected to RISE; only a large rise is a signal |
| clue words | median 62, max 125 | hold |
| recitation ≥6w | 23/40, longest 18w | hold or fall |
| clues served nothing | 3/10 games | must not rise |
| pick latency | n/a | new cost, ~1 short generation per town clue |

### The human read, which is the actual outcome

No counter says *this clue helps a player get there*. **The outcome variable is human-read** and the
goal is explicit: the player should **reach the answer**, not be stumped. Read the two arms' clue text
side by side on the same anchors and ask which one you would rather have been given.

## Harness

Place-matched, because this is a prompt arm and has to beat a ~20pp between-draw floor:

1. **Capture 10 random anchors** (existing button) — once.
2. **Replay LADDER — arm BASELINE (place-matched)**
3. **Replay LADDER — arm MODEL PICK (place-matched)**

`runLadderBatch` with no argument stays a fresh random draw and always will; the `fixed:` parameter
S94 removed is back **only** behind the separately-named replay buttons, which is the case S94's own
closing line held open (*"this does not overturn S86 for prompt/feed arms"*). Every record stamps
`clue_select_arm`, so the arms are told apart by reading a record, not by remembering a button.

## The cost, and why it gets cheaper rather than dearer

The arm adds one short generation per town clue — three per game. Today that is paid inside the
prefetch, where the S105 batch measured town clues reaching the player at **0.0 s wait, 20/25**; the
player-visible cost is the **first** clue of a game (~26 s), and the arm does not touch it.

Under the packaged-stock-pool architecture — generate a full set pre-release, top the pool up in the
background while the player plays — generation moves off the play path entirely and a selection step
costs nothing a player can feel. **A selection stage is more affordable there, not less.** That makes
this arm a reasonable thing to answer now and cash in later.

---

# S105b — the shuffle control

**Added after the first arm batch, because that batch could not answer its own question.**

## What it could not answer

It returned **0/22 picks agreeing with the deal's ranking** and, simultaneously, **11/22 picks taking
the LAST item on the menu** — with index 3 never chosen once. With the menu shown in rank order those
are the *same observation*: the deal leads with sitelink-famous pins and leaves the locally-identifying
fill at the tail, so "prefers what our ranking ranks last" and "prefers the end of a list" are
indistinguishable. One is a finding about our ranking; the other is an artefact of list position.

## The change

The menu is **shuffled before it is shown**, and the permutation is recorded:

- `pick_index` — where the chosen item appeared **on the page**
- `pick_rank` — what the chosen item was **in the deal's order**
- `pick_order` — the permutation, so every pick is recoverable

Shuffled, position and rank are independent, and the reader prints both:

```
SHUFFLED CONTROL  n=..  mean POSITION on page 0.xx   mean RANK in our deal 0.xx  (0.50 = no preference)
```

**The fallback still resolves by RANK, not position.** An unparseable pick degrades to the deal's
lead — which after shuffling is no longer shown position 0. Falling back to the first *shown* item
would put shuffle noise into the failure path and quietly stop the degrade being "the baseline's
choice".

## Pre-registered outcomes — decided before the batch, not after

| what the control shows | what it means | what follows |
|---|---|---|
| mean POSITION high, mean RANK ~0.5 | **position artefact** | the first batch's "beats our ranking" does not survive; the arm as built is not measuring judgement |
| mean RANK high, mean POSITION ~0.5 | **real preference for our deal's tail** | our sitelink lead is the wrong item — fix the ranking, which is cheaper than a per-clue generation |
| both ~0.5 | content-driven or noisy | read the chosen items; the histograms have nothing to say |
| both high | **the permutation is not reaching the prompt** | instrument bug, not a result — check `pick_order` against `fed_slice` |

Everything else carries from the first batch unchanged, including the warning that **`named` is not
readable across arms** — pool 2 → 1 makes the gate strictly harder, and the arm shifts item type
toward events, which resist naming while remaining grounded.

## Also still true

- Anchors are matched; **openers are not** (fresh seeds, and the town pool subtracts what the opener
  named). Anchor-matched, not state-matched.
- The latency cost stands: first batch measured median wait 0.0 s → 21.3 s.

---

# OUTCOME (S105b) — the arm is REMOVED

The shuffle control returned **mean POSITION 0.68 against mean RANK 0.55**, with 10 of 24 picks taking
the last item shown. The pre-registered reading of that row is *"tracks POSITION, not rank"*, so the
first batch's headline — *the model chose over our ranking 22/22* — **does not survive**: it was
choosing the end of a list, and unshuffled our lead always sat at the one position it never picks.

**The arm's code was reverted in full** rather than left switched off, on S94's rule that an unused
hook for a rejected practice is how it gets wired back in three sessions' time. What is kept:

- `read_ladder.py`'s `CLUE ARM` / `CLUE PICK` / `SHUFFLED CONTROL` rows, because **three archived
  batches carry the fields**. They no longer fire on new batches.
- The findings, in `docs/test-results/session-105/{select-arm,shuffled}/findings.md`.
- The two lessons, in [`lessons.md`](../notes/lessons.md).

**What the experiment actually bought**, and it is not nothing:

1. **A reusable negative** — a small model asked to pick from an enumerated list answers a *position*
   question; any such result is uninterpretable without an order control.
2. **The ranking finding**, which is the fix that shipped: the lead is now the **nearest** pin, not the
   most sitelinked. Free at runtime, and it serves *get the player to the answer*.
3. **The Louvre duplicate**, found only because the arm printed the menu it was offered.
