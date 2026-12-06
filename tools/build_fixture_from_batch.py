#!/usr/bin/env python3
"""Retrofit a MenuFixture from a batch JSON (when RecordingFetcher wasn't wired).

The fixture is consumed by FixtureReplayFetcher in the Android harness so that
Phase 2 probes (model swap, hosted breakpoint, etc.) hold the menu + jittered
coord constant across batches. We only emit one entry per (anchor_label,
jitter_index) cell, taken from the first sample that produced menu_lines.

Usage:
    tools/build_fixture_from_batch.py <batch.json> > <fixture.json>
"""
import json
import pathlib
import sys
from datetime import datetime, timezone


def main() -> int:
    if len(sys.argv) != 2:
        print(__doc__, file=sys.stderr)
        return 2

    batch_path = pathlib.Path(sys.argv[1])
    batch = json.loads(batch_path.read_text())

    cells: dict[tuple[str, int], dict] = {}
    for s in batch["samples"]:
        key = (s["anchor_label"], s["jitter_index"])
        if key in cells:
            continue
        if not s.get("menu_lines"):
            continue
        cells[key] = {
            "anchor_label": s["anchor_label"],
            "jitter_index": s["jitter_index"],
            "jittered_coord": s["jittered_coord"],
            "overpass_query": s["overpass_query"],
            "overpass_raw_excerpt": s.get("overpass_raw_excerpt") or "",
            "overpass_element_count": s.get("overpass_element_count")
                or len(s["menu_lines"]),
            "menu_lines": s["menu_lines"],
            "attempts_at_capture": s.get("overpass_attempts") or 1,
        }

    fixture = {
        "captured_at": datetime.now(timezone.utc).isoformat(),
        "source_batch_id": batch["batch_id"],
        "retrofit": True,
        "matrix": batch["matrix"],
        "cells": list(cells.values()),
    }
    print(json.dumps(fixture, indent=2))
    return 0


if __name__ == "__main__":
    sys.exit(main())
