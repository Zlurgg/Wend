#!/usr/bin/env python3
"""Render a clue-cell batch as a UI-shaped representative run.

For each opener in the source fixture, show what a Wend user would see:
- Pip's writeup (the opener)
- Each clue request as a button + response, in UI order
  (always-on tier first: Watcher / Walker / Sound / Linguist,
   gated tier second: Forager / Architect)
- The reveal (anchor name)

Gate decisions are surfaced: if Forager / Architect gates fired `no`,
the button is shown disabled with the gate's reason in place of the clue.

Usage:
    tools/representative_run.py <clue-cell-batch.json> <opener-fixture.json> [> run.md]
"""

import json
import sys
from pathlib import Path


LENS_ORDER = ["WATCHER", "WALKER", "SOUND", "LINGUIST", "FORAGER", "ARCHITECT"]

BUTTON_COPY = {
    "WATCHER":   "Ask Pip what they overheard",
    "WALKER":    "Ask Pip how they got there",
    "SOUND":     "Ask Pip what they heard",
    "LINGUIST":  "Ask Pip about the writing they saw",
    "FORAGER":   "Ask Pip what they ate",
    "ARCHITECT": "Ask Pip about a building",
}

GATED_LENSES = {"FORAGER", "ARCHITECT"}


def main():
    if len(sys.argv) != 3:
        print(__doc__, file=sys.stderr)
        sys.exit(2)

    batch_path = Path(sys.argv[1])
    fixture_path = Path(sys.argv[2])

    with batch_path.open() as f:
        batch = json.load(f)
    with fixture_path.open() as f:
        fixture = json.load(f)

    openers = {o["opener_cell_id"]: o for o in fixture["openers"]}

    cells_by_opener = {}
    for cell in batch["clue_cells"]:
        cells_by_opener.setdefault(cell["opener_cell_id"], {})[cell["lens"]] = cell

    out = []
    out.append(f"# Representative run — {batch['batch_id']}")
    out.append("")
    out.append(
        "What a Wend user would see for each of the 8 fixture openers. "
        "Opener text shown as Pip wrote it; clue responses shown in UI button order "
        "(4 always-on tier first, 2 gated tier second). Anchor name is hidden until "
        "the reveal at the bottom of each section."
    )
    out.append("")
    out.append(f"- Model: {batch['model']['name']} ({batch['model']['backend']})")
    out.append(f"- Opener fixture: {fixture['source_batch_id']}")
    out.append(f"- Gate strategy: `{batch.get('prompt_strategy_gate', '—')}`")
    out.append(f"- Generator strategy: `{batch.get('prompt_strategy_gen', '—')}`")
    out.append("")
    out.append("---")
    out.append("")

    for day_index, opener_id in enumerate(
        sorted(openers.keys()), start=1
    ):
        opener = openers[opener_id]
        cells = cells_by_opener.get(opener_id, {})

        out.append(f"## Day {day_index} — `{opener_id}`")
        out.append("")
        out.append("### Pip's writeup")
        out.append("")
        for paragraph in opener["opener_text"].split("\n\n"):
            out.append(f"> {paragraph.strip()}")
            out.append(">")
        if out[-1] == ">":
            out.pop()
        out.append("")
        out.append("_What would you guess?_")
        out.append("")
        out.append("### Clue rounds")
        out.append("")

        for lens in LENS_ORDER:
            cell = cells.get(lens)
            button = BUTTON_COPY[lens]
            gated = lens in GATED_LENSES

            if cell is None:
                out.append(f"- **[{button}]** — _no data_")
                out.append("")
                continue

            viable = cell.get("lens_was_viable")
            gate_text = (cell.get("gate_response_text") or "").strip()

            if gated and viable is False:
                out.append(f"- **[{button}]** _(disabled — gate said no)_")
                if gate_text:
                    out.append(f"    - Gate: _{gate_text}_")
                out.append("")
                continue

            tier = "gated" if gated else "always-on"
            out.append(f"#### [{button}]  _<sub>{tier} · {lens.lower()}</sub>_")
            out.append("")
            response = (cell.get("response_text") or "").strip()
            for line in response.split("\n"):
                out.append(f"> {line}")
            out.append("")

        out.append(f"### Reveal — **{opener['anchor_label']}**")
        out.append("")
        out.append("---")
        out.append("")

    sys.stdout.write("\n".join(out))


if __name__ == "__main__":
    main()
