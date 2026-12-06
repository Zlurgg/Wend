#!/usr/bin/env python3
"""
Step 6-7: format the validated teacher pairs into LoRA training data + split.

Reads docs/plans/pilot-corpus/teacher-raw.jsonl (192 validated cells) and emits
mlx-lm chat-format JSONL. Each example mirrors the milestone-0 inference exactly —
the SAME system prompt and the SAME *bare* FORM-token user message that
stock_baseline.py --bare builds — so the LoRA learns to key off the bare token
(the whole thesis), and tuned-vs-stock is one clean variable (the adapter).

  messages = [ {system: Pip voice + rules},
               {user:   "<menu>\n\nWrite today's postcard.\nFORM = <TOKEN>"},
               {assistant: <postcard>} ]

mlx-lm masks the prompt and trains loss only on the assistant turn.

Split:
  - valid = 2 held-out corpus menus (c12 temple-city, c24 cathedral-city) — all 8
    forms each — for training-loss monitoring on menus not seen in train.
  - train = the other 22 corpus menus (176 cells).
  - The 4 GOLD menus (m1-m4) are NOT here at all — they are the held-out A/B eval,
    run tuned-vs-stock via stock_baseline.py.

Output: tools/pilot/mlx-data/{train,valid}.jsonl  (gitignored runs-grade;
re-emit any time from the committed teacher-raw.jsonl).
"""
from __future__ import annotations
import json, sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from stock_baseline import SYSTEM, build_user, LOCKED_FORMS  # one source of truth for prompt + form set

REPO = HERE.parents[1]
RAW = REPO / "docs/plans/pilot-corpus/teacher-raw.jsonl"
OUTDIR = HERE / "mlx-data"
VALID_MENUS = {"c12", "c24"}   # held out for loss monitoring (all locked forms each)
KEEP_FORMS = set(LOCKED_FORMS)  # S22-locked 6 forms; teacher-raw keeps all 8 as the gate-1 record


def main() -> None:
    rows = [json.loads(l) for l in RAW.read_text().splitlines() if l.strip()]
    if not rows:
        sys.exit(f"no rows in {RAW} — run parse_validate_teacher.py first")
    train, valid = [], []
    for r in rows:
        if r["form"] not in KEEP_FORMS:
            continue  # MOMENT/REVERSE dropped from training per the S22 form-set lock
        user = build_user(r["menu"], r["form"], bare=True)
        ex = {"messages": [
            {"role": "system", "content": SYSTEM},
            {"role": "user", "content": user},
            {"role": "assistant", "content": r["postcard"]},
        ]}
        (valid if r["menu_id"] in VALID_MENUS else train).append(ex)

    OUTDIR.mkdir(parents=True, exist_ok=True)
    for name, data in (("train", train), ("valid", valid)):
        p = OUTDIR / f"{name}.jsonl"
        with p.open("w") as f:
            for ex in data:
                f.write(json.dumps(ex, ensure_ascii=False) + "\n")
        print(f"{name}: {len(data)} examples -> {p}")
    # form balance check on train
    from collections import Counter
    forms = Counter(json.loads(l)["messages"][1]["content"].rsplit("FORM = ", 1)[1].strip()
                    for l in (OUTDIR / "train.jsonl").read_text().splitlines())
    print("train form balance:", dict(sorted(forms.items())))
    print(f"\nHeld-out A/B eval = gold menus m1-m4 (32 cells), NOT in train/valid.")


if __name__ == "__main__":
    main()
