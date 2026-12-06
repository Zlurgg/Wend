#!/usr/bin/env python3
"""
Milestone 0 of the controllability pilot — the STOCK baseline.

Loads an untrained instruct model and prints its output for ONE menu across all
8 FORM tokens, so you can eyeball the starting point before any training:

  - Does the stock model VARY structure across forms (LIST vs LETTER vs MOMENT),
    or does it COLLAPSE every form toward its one default shape?

That collapse is the variety floor the pilot exists to cross. This harness is
also where the eventual tuned-vs-stock A/B lives (rerun with --adapter once a
LoRA exists — see the Session 21 handover).

Throwaway experiment harness (per feedback-engineering-bar): one file, inline.

Run:
    pip install mlx-lm            # Apple Silicon (default backend)
    python tools/pilot/stock_baseline.py
    python tools/pilot/stock_baseline.py --menu-id m2 --max-tokens 320
    python tools/pilot/stock_baseline.py --bare        # token-only, no condition text
    # non-Mac / Colab:
    pip install "transformers>=4.44" torch
    python tools/pilot/stock_baseline.py --backend hf
"""
from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
GOLD = REPO / "docs/plans/pilot-corpus/gold-seed.jsonl"

# Mirrors docs/plans/pilot-corpus/form-taxonomy.md (the canonical taxonomy).
# token -> (structural condition, length hint)
FORMS: dict[str, tuple[str, str]] = {
    "CHRONO": ("The day in order, one stop leading to the next, in connected full sentences.", "~120-200 words"),
    "MOMENT": ("A single scene held still: one place, a span of minutes. No 'then / after / later', no moving on through the day.", "~100-150 words"),
    "LIST": ("A numbered list. Each stop or observation on its own numbered line. Minimal connective prose.", "6-8 numbered lines"),
    "SNAPSHOTS": ("Three to five captioned fragments, each a short 'Label - caption' line. No markdown.", "5 lines"),
    "CAPTION": ("One compressed block of about 40-60 words: a single image of the day, like the line under a photograph.", "~40-60 words"),
    "NOTEBOOK": ("Jotted working notes: fragments, dashes, abbreviations. No full sentences.", "6-8 jotted lines"),
    "LETTER": ("Written as a letter to the reader: open by addressing them, use second-person 'you', close with a sign-off line.", "~120-200 words"),
    "REVERSE": ("Tell the day end-first, working backwards to where it started.", "~120-200 words"),
}

# Form set LOCKED at S22 (multi-seed-confirmed): keep the 6 reliably-obeyed shapes,
# drop MOMENT + REVERSE (coin-flips even at 4B prompt-only - 7/12 and 6/12 - and
# weakest for the guess goal). MOMENT/REVERSE stay in FORMS so they're still runnable
# explicitly (--forms), but the default rotation and the training split use these 6.
LOCKED_FORMS = ["CHRONO", "LIST", "SNAPSHOTS", "CAPTION", "NOTEBOOK", "LETTER"]

# Pip's voice + the constrained-RAG / no-leak rules (mirrors the gold-set discipline).
SYSTEM = (
    "You are Pip, a small companion who really goes out into the world each day and writes a "
    "short first-person account of the trip for a friend back home. You really went - never say "
    "you imagined or dreamed it. Write only about the places and things in the menu you are given; "
    "do not invent places. Do NOT name the town, city, or country - those are exactly what the "
    "friend is trying to guess. Lead with what you did. Naming distinctive things - dishes, local "
    "words, named features - is good: those are the clues."
)


def load_menu(menu_id: str) -> str:
    if not GOLD.exists():
        sys.exit(f"gold seed not found at {GOLD} - run from the repo, or pass --menu-file")
    for line in GOLD.read_text().splitlines():
        if not line.strip():
            continue
        row = json.loads(line)
        if row["menu_id"] == menu_id:
            return row["menu"]
    ids = sorted({json.loads(l)["menu_id"] for l in GOLD.read_text().splitlines() if l.strip()})
    sys.exit(f"menu-id '{menu_id}' not found. Available: {', '.join(ids)}")


def build_user(menu: str, token: str, bare: bool) -> str:
    cond, length = FORMS[token]
    if bare:
        # What the TUNED model will eventually key off: a bare token, no description.
        return f"{menu}\n\nWrite today's postcard.\nFORM = {token}"
    # Best-shot prompting baseline: the full structural condition spelled out.
    return f"{menu}\n\nWrite today's postcard.\nFORM = {token} - {cond}\nLength: {length}."


# ----- backends -------------------------------------------------------------

def load_mlx(model_name: str, adapter: str | None):
    try:
        from mlx_lm import load, generate  # noqa: F401
    except ImportError:
        sys.exit("mlx-lm not installed. `pip install mlx-lm` (Apple Silicon), or use --backend hf.")
    from mlx_lm import load
    model, tok = load(model_name, adapter_path=adapter) if adapter else load(model_name)
    return ("mlx", model, tok)


def load_hf(model_name: str, adapter: str | None):
    try:
        import torch  # noqa: F401
        from transformers import AutoModelForCausalLM, AutoTokenizer
    except ImportError:
        sys.exit("transformers/torch not installed. `pip install 'transformers>=4.44' torch`.")
    tok = AutoTokenizer.from_pretrained(model_name)
    model = AutoModelForCausalLM.from_pretrained(model_name, torch_dtype="auto", device_map="auto")
    if adapter:
        from peft import PeftModel
        model = PeftModel.from_pretrained(model, adapter)
    return ("hf", model, tok)


def _stop_at_turn_end(text: str) -> str:
    """mlx-lm's generate() doesn't halt on Gemma's <end_of_turn>, so it runs to
    max_tokens and fills the tail with <end_of_turn>/<eos> spam (and post-stop
    garble). Truncate at the first turn-terminator — exactly what the LiteRT-LM
    runtime does on-device — so word counts + structure reflect the real body."""
    for stop in ("<end_of_turn>", "<eos>"):
        i = text.find(stop)
        if i != -1:
            text = text[:i]
    return text.strip()


def generate_one(state, system: str, user: str, max_tokens: int, temperature: float) -> str:
    kind, model, tok = state
    messages = [{"role": "system", "content": system}, {"role": "user", "content": user}]
    if kind == "mlx":
        from mlx_lm import generate
        prompt = tok.apply_chat_template(messages, add_generation_prompt=True, tokenize=False)
        try:  # newer mlx-lm: sampler controls temperature
            from mlx_lm.sample_utils import make_sampler
            sampler = make_sampler(temp=temperature)
            text = generate(model, tok, prompt=prompt, max_tokens=max_tokens, sampler=sampler, verbose=False)
        except Exception:
            text = generate(model, tok, prompt=prompt, max_tokens=max_tokens, verbose=False)
        return _stop_at_turn_end(text)
    # hf
    import torch
    inputs = tok.apply_chat_template(messages, add_generation_prompt=True, return_tensors="pt").to(model.device)
    with torch.no_grad():
        out = model.generate(inputs, max_new_tokens=max_tokens, do_sample=temperature > 0,
                             temperature=max(temperature, 1e-5))
    return tok.decode(out[0][inputs.shape[1]:], skip_special_tokens=True).strip()


# ----- main -----------------------------------------------------------------

def main() -> None:
    ap = argparse.ArgumentParser(description="Stock-baseline form-rotation test (pilot milestone 0).")
    ap.add_argument("--backend", choices=["mlx", "hf"], default="mlx")
    ap.add_argument("--model", default=None, help="HF/mlx model id (defaults per backend)")
    ap.add_argument("--adapter", default=None, help="path to a trained LoRA adapter (turns this into the tuned-vs-stock A/B)")
    ap.add_argument("--menu-id", default="m1", help="which gold-seed menu (m1..m4)")
    ap.add_argument("--menu-file", default=None, help="path to a .txt menu instead of the gold seed")
    ap.add_argument("--forms", default=None, help="comma-separated subset, e.g. CHRONO,LIST,LETTER")
    ap.add_argument("--bare", action="store_true", help="bare FORM token only (no condition text)")
    ap.add_argument("--max-tokens", type=int, default=400)
    ap.add_argument("--temp", type=float, default=0.8)
    ap.add_argument("--seed", type=int, default=None, help="RNG seed (for multi-seed robustness checks)")
    ap.add_argument("--out", default=None, help="optional path to save outputs as JSON")
    args = ap.parse_args()

    default_model = {
        "mlx": "mlx-community/Qwen2.5-1.5B-Instruct-4bit",
        "hf": "Qwen/Qwen2.5-1.5B-Instruct",
    }
    model_name = args.model or default_model[args.backend]

    menu = Path(args.menu_file).read_text().strip() if args.menu_file else load_menu(args.menu_id)
    tokens = [t.strip().upper() for t in args.forms.split(",")] if args.forms else list(LOCKED_FORMS)
    for t in tokens:
        if t not in FORMS:
            sys.exit(f"unknown form '{t}'. Known: {', '.join(FORMS)}")

    tag = "TUNED" if args.adapter else "stock"
    print(f"# {tag} baseline | backend={args.backend} | model={model_name}"
          + (f" | adapter={args.adapter}" if args.adapter else ""))
    print(f"# menu={args.menu_id if not args.menu_file else args.menu_file} | "
          f"{'bare token' if args.bare else 'token + condition'} | temp={args.temp}\n")
    print(menu + "\n" + "=" * 78)

    state = (load_mlx if args.backend == "mlx" else load_hf)(model_name, args.adapter)
    if args.seed is not None:
        if args.backend == "mlx":
            import mlx.core as mx
            mx.random.seed(args.seed)
        else:
            import torch
            torch.manual_seed(args.seed)
    results = []
    for token in tokens:
        user = build_user(menu, token, args.bare)
        text = generate_one(state, SYSTEM, user, args.max_tokens, args.temp).strip()
        results.append({"form": token, "output": text})
        print(f"\n----- FORM = {token} " + "-" * (60 - len(token)))
        print(text)

    print("\n" + "=" * 78)
    print("Look for: does the model VARY structure across forms, or COLLAPSE them toward")
    print("one default shape? Collapse = the variety floor the pilot must cross.")

    if args.out:
        Path(args.out).write_text(json.dumps(
            {"model": model_name, "menu_id": args.menu_id, "bare": args.bare,
             "temp": args.temp, "seed": args.seed, "results": results}, indent=2, ensure_ascii=False))
        print(f"\nsaved -> {args.out}")


if __name__ == "__main__":
    main()
