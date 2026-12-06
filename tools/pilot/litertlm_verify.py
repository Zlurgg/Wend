#!/usr/bin/env python3
"""
Verify a converted .litertlm reproduces form-obedience, using the LiteRT-LM
*runtime* (the same Engine/Conversation API the Android app uses) on the host.

This closes the loop between the host A/B (mlx) and the on-device run: it confirms
the fine-tune SURVIVED merge -> convert -> .litertlm, before staging to a device.

Mirrors stock_baseline.py's prompt exactly (SYSTEM + bare FORM-token user message)
and writes the same JSON shape, so ab_score.py scores it identically.

  python tools/pilot/litertlm_verify.py tools/pilot/litertlm-out/model.litertlm \
      --menu-id m2 --out tools/pilot/runs/g3-270m-litertlm-m2.json
"""
from __future__ import annotations
import argparse, json, sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from stock_baseline import SYSTEM, build_user, LOCKED_FORMS, load_menu

import litert_lm as L


def extract_text(resp) -> str:
    """Walk the send_message response dict for assistant text."""
    if isinstance(resp, str):
        return resp
    if isinstance(resp, dict):
        # {"content":[{"type":"text","text":...}]} or {"text":...} or nested message
        if "text" in resp and isinstance(resp["text"], str):
            return resp["text"]
        for k in ("content", "contents", "message", "messages"):
            if k in resp:
                return extract_text(resp[k])
    if isinstance(resp, list):
        return "".join(extract_text(x) for x in resp)
    return ""


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("model", help="path to .litertlm")
    ap.add_argument("--menu-id", default="m2")
    ap.add_argument("--forms", default=None, help="comma list; default = LOCKED_FORMS")
    ap.add_argument("--temp", type=float, default=0.8)
    ap.add_argument("--seed", type=int, default=1)
    ap.add_argument("--backend", default="cpu", choices=["cpu", "gpu"])
    ap.add_argument("--debug", action="store_true", help="print first raw response dict")
    ap.add_argument("--out", default=None)
    args = ap.parse_args()

    menu = load_menu(args.menu_id)
    forms = [t.strip().upper() for t in args.forms.split(",")] if args.forms else list(LOCKED_FORMS)

    backend = L.Backend.CPU() if args.backend == "cpu" else L.Backend.GPU()
    print(f"# .litertlm verify | {args.model} | menu={args.menu_id} | backend={args.backend} | temp={args.temp}")
    eng = L.Engine(args.model, backend=backend)
    sampler = L.SamplerConfig(temperature=args.temp, seed=args.seed)

    results = []
    for i, token in enumerate(forms):
        conv = eng.create_conversation(system_message=SYSTEM, sampler_config=sampler)
        user = build_user(menu, token, bare=True)
        resp = conv.send_message(user)
        if args.debug and i == 0:
            print("RAW RESPONSE:", json.dumps(resp, ensure_ascii=False)[:600])
        text = extract_text(resp).strip()
        results.append({"form": token, "output": text})
        print(f"\n----- FORM = {token} " + "-" * (60 - len(token)))
        print(text if text else "[EMPTY]")

    if args.out:
        Path(args.out).write_text(json.dumps(
            {"model": args.model, "menu_id": args.menu_id, "temp": args.temp,
             "seed": args.seed, "results": results}, indent=2, ensure_ascii=False))
        print(f"\nsaved -> {args.out}")


if __name__ == "__main__":
    main()
