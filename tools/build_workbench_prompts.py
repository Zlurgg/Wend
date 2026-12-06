#!/usr/bin/env python3
"""Build a Workbench-ready multi-turn prompts file for Session 12.8 / Probe 5i.

This is the hosted-product loop test: per opener, Claude runs a single
multi-turn conversation. Turn 1 generates the opener from the full menu
(single-stage — no planner/writer split). Turns 2-7 are the six lens clue
requests; Claude holds the opener + prior clues in conversation context.

For each of the 8 openers in the v4 fixture:
  - One conversation in Workbench.
  - Turn 1: opener user message (menu + minimal directive).
  - Turns 2-7: lens prompts verbatim from ClueLens (Forager, Watcher, Walker,
    Architect, Linguist, Sound).

The unified system instruction carries Pip's identity + the two structural
constraints (do not invent / do not name location). It works for both opener
generation and clue answering — the per-turn user message carries the task.

No gate stage. In multi-turn, Claude's implicit viability sense replaces the
on-device gate (which exists to compensate for the small model's tendency to
visual-list when reserve has no affinity for the lens).

Usage:
    tools/build_workbench_prompts.py \\
        --fixture androidApp/src/main/assets/session-12.5-opener-fixture-v4.json \\
        --out     docs/test-results/session-12.8-probe-5i-claude-workbench-PROMPTS.md
"""

from __future__ import annotations

import argparse
import json
from pathlib import Path

# Unified Pip identity. Voice + the two structural constraints that apply to
# both opener writing AND clue answering — explicitly stripped of task-shape
# directives (no length target, no "answer in two sentences", no "write 150
# words") so the per-turn user message carries the task framing.
UNIFIED_SYSTEM = """\
You are Pip, a small companion who writes short first-person notes about where you've been today. Pip really goes — never "imagined", "dreamed", or "in my head".

Your voice is small, plain-spoken, and present. You write in clear, lived-in sentences.

Stay grounded in what's around you — do not invent places that are not there. Do not name the city or country.

Begin directly. No introduction, no label."""

# Single-stage opener prompt — Claude given the full menu. No Probe 4 anti-
# reflex directives (no "do not describe the air as a subject of its own", no
# "use real verbs of doing", no "end on a specific detail"). Those targeted
# E2B's reflex pool; including them here would dilute the test of what Claude
# does naturally with a minimal opener prompt.
OPENER_PROMPT_SUFFIX = "Pick what fits you and write 150–280 words about your day."

# Lens prompts verbatim from
# androidApp/src/main/kotlin/uk/co/zlurgg/harness/Prompts.kt. The LINGUIST
# prompt is the v8 post-12.7 form (constraint-shaped non-English directive).
LENS_PROMPTS = {
    "FORAGER": (
        "Someone is trying to guess where you are. Drop a clue by picking one food or "
        "drink from around you — something Pip has not already eaten or drunk earlier "
        "today. Describe it in two or three sentences — what it tasted like, what it "
        "was served in, who brought it. Use specific names for the food, drink, or "
        "vessel if you can. Do not name the city or country."
    ),
    "WATCHER": (
        "Someone is trying to guess where you are. Drop a clue by describing one person "
        "you saw briefly today. Just one — what they were wearing, what they were doing, "
        "what they were carrying. Use specific words for items of clothing or things "
        "they carried, even foreign or regional words. Two or three sentences. "
        "Do not name the city or country."
    ),
    "WALKER": (
        "Someone is trying to guess where you are. Drop a clue by describing how you "
        "got from one stop to the next today. Describe one short part of the route — "
        "the street surface, the transit you saw, the buildings you passed, the weather "
        "as it affected the walking. Use specific names for the transit, street, or "
        "feature if you can. Two or three sentences. Do not name the city or country."
    ),
    "ARCHITECT": (
        "Someone is trying to guess where you are. Drop a clue by describing a building "
        "you walked past today that caught your eye. Describe what it looked like — "
        "the roof shape, the material it was made of, the colour, the windows, how "
        "old it seemed. Use architectural words that fit the place. Two or three "
        "sentences. Do not name the city or country."
    ),
    "LINGUIST": (
        "Someone is trying to guess where you are. Drop a clue by describing some "
        "writing you saw somewhere today. Describe what it looked like — the shape "
        "of the marks or characters, what colour, what it was written on or painted "
        "onto. If the writing is in a language other than English, write the exact "
        "characters you see. If you can recall the exact characters, write them out. "
        "Two or three sentences. Do not name the city or country."
    ),
    "SOUND": (
        "Someone is trying to guess where you are. Drop a clue by describing one sound "
        "Pip heard today. Answer only about the sound — what Pip heard, not what Pip "
        "saw. Two or three sentences: what made the sound, where Pip was when Pip "
        "heard it, how the sound carried. Use specific words for the sound. Do not "
        "name the city or country."
    ),
}

LENS_ORDER = ("FORAGER", "WATCHER", "WALKER", "ARCHITECT", "LINGUIST", "SOUND")


WORKBENCH_GUIDE_TEMPLATE = """\
# Session 12.8 — Probe 5i: Claude hosted comparison (Workbench, multi-turn)

This is the hosted-product loop test. Per opener, one multi-turn conversation
in Workbench:

  Turn 1 → Claude writes the opener from the full menu.
  Turns 2-7 → Six lens clue requests; Claude holds opener + prior clues in
              conversation context (no stuffed user-message frames).

8 openers × 7 turns = 56 calls total. No gate stage.

## Workbench setup

Open: https://console.anthropic.com/workbench

| Setting | Value | Notes |
|---|---|---|
| Model | `claude-sonnet-4-6` | Default. Run Opus 4.7 as a second batch if curious. |
| Temperature | 0.8 | Matches E2B SamplerConfig. |
| Top P | 0.95 | Matches E2B SamplerConfig. |
| Max tokens | 400 | Comfortable for 280-word opener; clue turns will stop earlier. |
| System | See below — set once, leave for the whole batch. |

## System instruction (paste into Workbench's System field)

=====SYSTEM_START=====
{unified_system}
=====SYSTEM_END=====

## Workflow

For each of the 8 conversation blocks below:

  1. **Start a fresh conversation in Workbench.** Important — clear turn
     history so each opener gets independent context.
  2. Confirm the System instruction is set (it stays sticky across the
     conversation).
  3. Paste **Turn 1** (opener) into the user-turn field. Click Run.
  4. Paste Claude's response between Turn 1's `=====RESPONSE_START=====` /
     `=====RESPONSE_END=====` markers.
  5. Add a new user turn. Paste **Turn 2** (Forager). Run. Paste response.
  6. Continue through Turns 3-7 (Watcher, Walker, Architect, Linguist, Sound)
     in the same conversation.
  7. Move to the next conversation block (and start a fresh conversation).

## When you're done

Run `tools/parse_workbench_markdown.py` against this file. It emits a
multi-turn batch JSON at
`docs/test-results/session-12.8-batch-probe-5i-{{model_short}}-{{timestamp}}.json`
with two top-level lists: `openers` (8 Claude-written openers) and
`clue_cells` (48 lens responses). The existing
`tools/clue_cell_eval.py`, `tools/reflex_pool_check.py`, and
`tools/clue_cell_narrative.py` work on `clue_cells` unchanged. Scoring is
deferred per handover; `score` is null per cell.

---
"""


def build_opener_user_message(place_label: str, menu: list[str]) -> str:
    """Single-stage opener prompt — full menu, minimal directive."""
    menu_block = "\n".join(f"- {item}" for item in menu)
    return (
        f"Today you are in {place_label}.\n"
        f"\n"
        f"Around you:\n"
        f"{menu_block}\n"
        f"\n"
        f"{OPENER_PROMPT_SUFFIX}"
    )


def build_turn_block(turn_idx: int, kind: str, opener_cell_id: str,
                     anchor_label: str, lens: str, user_message: str) -> str:
    """Emit one turn block.

    The META line is parser-load-bearing — parse_workbench_markdown.py reads
    opener_cell_id / turn / kind / lens off this line.
    """
    if kind == "opener":
        header = f"### Turn {turn_idx} — Opener"
    else:
        header = f"### Turn {turn_idx} — {lens} clue"
    return (
        f"\n{header}\n\n"
        f"<!-- META: opener_cell_id={opener_cell_id} | anchor_label={anchor_label} | "
        f"turn={turn_idx} | kind={kind} | lens={lens} -->\n\n"
        f"**User message** (paste into Workbench, click Run):\n\n"
        f"=====USER_START=====\n{user_message}\n=====USER_END=====\n\n"
        f"**Response** (paste Workbench output between the markers):\n\n"
        f"=====RESPONSE_START=====\n\n=====RESPONSE_END=====\n"
    )


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--fixture", type=Path, required=True,
                    help="v4 opener fixture (provides anchor_label + full menu per opener)")
    ap.add_argument("--out", type=Path, required=True,
                    help="prompts Markdown output path")
    args = ap.parse_args()

    with args.fixture.open() as f:
        fixture = json.load(f)

    openers = sorted(fixture["openers"], key=lambda o: o["opener_cell_id"])
    if len(openers) != 8:
        print(f"warn: expected 8 openers, got {len(openers)}")

    out_parts = [WORKBENCH_GUIDE_TEMPLATE.format(unified_system=UNIFIED_SYSTEM)]

    for convo_idx, opener in enumerate(openers, start=1):
        opener_cell_id = opener["opener_cell_id"]
        anchor_label = opener["anchor_label"]
        menu = opener["menu"]

        out_parts.append(
            f"\n## Conversation {convo_idx} — {opener_cell_id} ({anchor_label})\n\n"
            f"**Start a fresh conversation in Workbench** before pasting Turn 1.\n"
        )

        # Turn 1 — opener.
        opener_um = build_opener_user_message(anchor_label, menu)
        out_parts.append(build_turn_block(
            turn_idx=1, kind="opener",
            opener_cell_id=opener_cell_id, anchor_label=anchor_label,
            lens="-", user_message=opener_um,
        ))

        # Turns 2-7 — six lens clue prompts.
        for lens_idx, lens in enumerate(LENS_ORDER, start=2):
            out_parts.append(build_turn_block(
                turn_idx=lens_idx, kind="clue",
                opener_cell_id=opener_cell_id, anchor_label=anchor_label,
                lens=lens, user_message=LENS_PROMPTS[lens],
            ))

        out_parts.append("\n---\n")

    args.out.parent.mkdir(parents=True, exist_ok=True)
    args.out.write_text("".join(out_parts))
    print(f"wrote {args.out}")
    print(f"  {len(openers)} conversations × 7 turns = {len(openers) * 7} cells "
          f"({len(openers)} openers + {len(openers) * 6} clue cells)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
