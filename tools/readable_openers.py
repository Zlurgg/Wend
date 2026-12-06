#!/usr/bin/env python3
"""
Render a TwoStageOpener batch JSON into a human-readable markdown file — verbatim
openers grouped by anchor, with form / word-count / picked-items, for eyeball
sanity checks (both the dev's and Claude's). Throwaway tool (engineering-bar:
one file, inline).

    python tools/readable_openers.py docs/test-results/session-26-opener-formrot-*.json
    python tools/readable_openers.py <batch.json> -o docs/test-results/readable/<name>.md

Default output: docs/test-results/readable/<batch-filename>.md
"""
from __future__ import annotations
import argparse, json, re, sys
from pathlib import Path
from collections import defaultdict


def picked_opener(cell: dict) -> str | None:
    i = cell.get("picked_attempt_index")
    if i is None:
        return None
    atts = cell.get("writer_attempts") or []
    if i < 0 or i >= len(atts):
        return None
    return atts[i].get("response_text")


def wc(t: str) -> int:
    return len(t.split())


def flags(t: str) -> str:
    ts = t.strip().lower()
    out = []
    if ts.startswith(("dear", "dearest", "hi ", "hello")) or "— pip" in ts or ts.endswith(("pip.", "pip")):
        out.append("LETTER-WRAP")
    if ts.startswith("form"):
        out.append("FORM-ECHO")
    if re.search(r"(\b\w+\b)(\s+\1\b){3,}", ts):
        out.append("WORD-LOOP")
    return ("  ⚠️ " + ", ".join(out)) if out else ""


def render(path: Path) -> str:
    d = json.loads(path.read_text())
    cells = d["cells"]
    by = defaultdict(list)
    for c in cells:
        by[c["anchor_label"]].append(c)

    out = [f"# Readable openers — `{d.get('batch_id', path.stem)}`", ""]
    out.append(f"- model: {d.get('model', {}).get('name')} · backend: {d.get('model', {}).get('backend')}")
    out.append(f"- cells: {len(cells)} · errors: {sum(1 for c in cells if c.get('error'))}")
    wcs = sorted(wc(t) for c in cells if (t := picked_opener(c)))
    if wcs:
        out.append(f"- word count: min {wcs[0]} · median {wcs[len(wcs)//2]} · max {wcs[-1]}")
    out.append("")

    for anchor in by:
        out.append(f"\n## {anchor}\n")
        for c in by[anchor]:
            form = c.get("form") or "—"
            err = c.get("error")
            head = f"### j{c['jitter_index'] + 1} · form={form}"
            if err:
                out.append(head + f"  ❌ ERROR: {err}")
                out.append("")
                continue
            t = picked_opener(c)
            if not t:
                out.append(head + "  (no opener)")
                out.append("")
                continue
            picks = c.get("picked_items") or []
            out.append(head + f"  ({wc(t)} w){flags(t)}")
            out.append(f"*picked: {', '.join(picks)}*")
            out.append("")
            out.append(t.strip())
            out.append("")
    return "\n".join(out)


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("batch", help="path to a TwoStageOpener batch JSON")
    ap.add_argument("-o", "--out", default=None)
    args = ap.parse_args()
    src = Path(args.batch)
    if not src.exists():
        sys.exit(f"not found: {src}")
    out = Path(args.out) if args.out else src.parent / "readable" / (src.stem + ".md")
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(render(src))
    print(f"wrote -> {out}")


if __name__ == "__main__":
    main()
