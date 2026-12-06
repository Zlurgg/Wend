#!/usr/bin/env python3
"""
The gate-1 read: does the TUNED model diverge across forms where the STOCK model
collapses? Scores stock-vs-tuned form-rotation outputs on the held-out gold menus.

Two measures (the thesis is about STRUCTURE, not content):

1. Form-obedience rate — reuse parse_validate_teacher.check(), keep only the
   FORM-STRUCTURE flags (LIST numbered? SNAPSHOTS labelled? CAPTION one ~50w block?
   NOTEBOOK jotted? LETTER addressed+signed? MOMENT held? REVERSE end-first?).
   A form "obeys" if it has no structural flag. Stock should fail most; tuned should
   pass if the bare FORM token grips.

2. Distinct structural shapes — collapse each output to a coarse shape signature and
   count how many distinct ones appear across the 8 forms. Stock collapse -> few
   (everything is one default shape); obedient tuned -> many.

Inputs are stock_baseline.py --out JSON files ({"results":[{form,output}...]}).

  python tools/pilot/ab_score.py --stock runs/stock-m1.json --tuned runs/tuned-m1.json
"""
from __future__ import annotations
import argparse, json, re, sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from parse_validate_teacher import check, wc  # reuse the validator

# Which of check()'s flags are about FORM STRUCTURE (vs leak/species/length).
STRUCT_PREFIX = ("LIST", "SNAPSHOTS", "CAPTION", "NOTEBOOK", "LETTER", "MOMENT", "REVERSE")


def struct_flags(form: str, text: str) -> list[str]:
    return [f for f in check(form, text)
            if f.split(":")[0] in STRUCT_PREFIX and not f.startswith(("length", "SPECIES", "LEAK"))]


def shape_sig(text: str) -> tuple:
    lines = [l for l in text.splitlines() if l.strip()]
    n = len(lines)
    numbered = sum(1 for l in lines if re.match(r"^\d+[.)]\s", l.strip()))
    labelled = sum(1 for l in lines if " — " in l or " - " in l)
    salut = bool(re.match(r"^(dear|hi|hello)\b", text.strip(), re.I)) or ("— pip" in text.lower())
    w = wc(text)
    wbucket = "short" if w < 70 else "med" if w < 130 else "long"
    return (
        "numbered" if numbered >= 4 else "labelled" if labelled >= 3 else
        "letter" if salut else "block" if n <= 2 else "lines" if n >= 5 else "prose",
        wbucket,
    )


def load(path: str) -> dict:
    d = json.loads(Path(path).read_text())
    return {r["form"]: r["output"] for r in d["results"]}


def score(tag: str, outs: dict) -> dict:
    print(f"\n=== {tag} ===")
    obey = 0
    sigs = set()
    for form, text in outs.items():
        fl = struct_flags(form, text)
        ok = not fl
        obey += ok
        sig = shape_sig(text)
        sigs.add(sig)
        print(f"  {form:10s} {'OBEYS ' if ok else 'COLLAPS'} shape={sig[0]:8s} {wc(text):3d}w"
              + ("" if ok else "  <- " + "; ".join(fl)))
    print(f"  -> obeys {obey}/{len(outs)} forms | {len(sigs)} distinct shapes")
    return {"obey": obey, "n": len(outs), "shapes": len(sigs)}


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--stock", required=True)
    ap.add_argument("--tuned")
    ap.add_argument("--label", default="")
    args = ap.parse_args()
    s = score(f"STOCK {args.label}", load(args.stock))
    if args.tuned:
        t = score(f"TUNED {args.label}", load(args.tuned))
        print(f"\n### {args.label}  obedience: stock {s['obey']}/{s['n']} -> tuned {t['obey']}/{t['n']}"
              f" | shapes: stock {s['shapes']} -> tuned {t['shapes']}")


if __name__ == "__main__":
    main()
