#!/usr/bin/env python3
"""S132 — the G2 blind read: each place's versions side by side, writer labels hidden.

    tools/blind_read.py <out.md> <arm-name>=<export-root> [<arm-name>=<export-root> ...] [--seed N]

Each `<export-root>` is a directory `tools/export_web_game.py` wrote, one `games/NNN.json` per anchor
with NNN = the anchor's DRAW POSITION, so the same NNN is the same place in every arm.

**It reads the EXPORT, not the record**, so the read is of exactly what a player would see: the masked
opener, then each rung's clues in serving order, covered images marked as such. **Grouped by place and
shuffled WITHIN the group** (plan §2.2): pairing inside an anchor removes place variance, which is the
largest noise term. The place is named in each heading, because *broken* (a wrong landmark, a leak that
resolves the place without knowledge) cannot be judged without knowing it; only the writer is hidden.

**Nothing is truncated.** `blind-shuffle.py` cut samples at 400 words, which would hide a runaway, and
a runaway is one of the things the read exists to count.

The reveal key goes to `<out>.reveal.json`; do not open it before the read is written. The seed comes
from the arm names unless `--seed` is given, so a re-run prints the same order.
"""
import argparse
import hashlib
import json
import random
import sys
from pathlib import Path

LETTERS = "ABCDEFGH"


def load(root):
    games = {}
    for p in sorted(Path(root, "games").glob("[0-9][0-9][0-9].json")):
        g = json.loads(p.read_text())
        games[g["id"]] = g
    return games


def render(g):
    lines = [g["opener"].strip(), ""]
    for rung in g["ladder"]:
        clues = rung["clues"]
        lines.append(f"*{rung['kind']} clues ({len(clues)}):*")
        if not clues:
            lines.append("- (none)")
        for c in clues:
            bits = []
            if "text" in c:
                bits.append(c["text"].strip())
            if "image" in c:
                bits.append("[photo, covered]" if c.get("covered") else "[photo]")
            lines.append("- " + " ".join(bits))
        lines.append("")
    return "\n".join(lines)


def main(argv):
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    ap.add_argument("out", type=Path)
    ap.add_argument("arms", nargs="+", help="name=export-root")
    ap.add_argument("--seed", type=int)
    a = ap.parse_args(argv)

    arms = {}
    for spec in a.arms:
        name, _, root = spec.partition("=")
        if not root:
            sys.exit(f"arm must be name=export-root, got {spec!r}")
        arms[name] = load(root)
    ids = sorted(set().union(*[set(g) for g in arms.values()]))
    seed = a.seed if a.seed is not None else int.from_bytes(
        hashlib.sha256(",".join(sorted(arms)).encode()).digest()[:4], "big")
    rng = random.Random(seed)

    out = [f"# Blind read — {len(ids)} places × {len(arms)} writers", "",
           "Per version: **broken?** (wrong landmark · loop · a leak that resolves the place without "
           "knowledge · a refusal shipping as voice) · **good?** · one free line.", ""]
    reveal = []
    for i in ids:
        present = [n for n in arms if i in arms[n]]
        rng.shuffle(present)
        place = arms[present[0]][i]["answer"]
        where = ", ".join(x for x in (place["name"], place.get("region"), place.get("country")) if x)
        out += [f"## Place {i} — {where}", ""]
        missing = [n for n in arms if n not in present]
        if missing:
            out += [f"*{len(missing)} writer(s) produced no game here.*", ""]
        for letter, name in zip(LETTERS, present):
            out += [f"### {i}{letter}", "", render(arms[name][i]),
                    f"> broken: · good: · note: ", "", "---", ""]
            reveal.append({"place": i, "version": f"{i}{letter}", "writer": name})
        for name in missing:
            reveal.append({"place": i, "version": None, "writer": name, "missing": True})

    a.out.write_text("\n".join(out))
    a.out.with_suffix(".reveal.json").write_text(json.dumps({"seed": seed, "reveal": reveal}, indent=1))
    print(f"wrote {a.out} ({len(ids)} places); reveal key beside it — do not open before reading",
          file=sys.stderr)


if __name__ == "__main__":
    main(sys.argv[1:])
