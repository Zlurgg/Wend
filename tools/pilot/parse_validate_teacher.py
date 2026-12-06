#!/usr/bin/env python3
"""
Steps 4-5 helper: parse hand-authored teacher postcards + auto-validate them.

Teacher postcards are authored (by this agent — the teacher) as delimited text
files, one per menu, at  tools/pilot/runs/teacher/<menu_id>.txt , in the format:

    === CHRONO ===
    <postcard text, may span multiple lines>

    === MOMENT ===
    <...>
    ... (all 8 forms)

This script:
  - parses every runs/teacher/*.txt into (menu_id, form, postcard);
  - joins each with its menu from docs/plans/pilot-corpus/menus.jsonl;
  - runs the step-5 auto-checks (form-adherence + leak scan + species + length);
  - writes the joined rows to docs/plans/pilot-corpus/teacher-raw.jsonl;
  - prints a per-cell PASS/FLAG report so failures can be re-authored.

Auto-checks are advisory flags (a human/teacher re-reads flags), per #22
"scorer measures, the prompt/author enforces" — except the mechanically-verifiable
forms (LIST/SNAPSHOTS/CAPTION), where the flag is reliable.
"""
from __future__ import annotations
import json, re, sys
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
MENUS = REPO / "docs/plans/pilot-corpus/menus.jsonl"
TEACHER_DIR = REPO / "tools/pilot/runs/teacher"
OUT = REPO / "docs/plans/pilot-corpus/teacher-raw.jsonl"

FORMS = ["CHRONO", "MOMENT", "LIST", "SNAPSHOTS", "CAPTION", "NOTEBOOK", "LETTER", "REVERSE"]

# Leak backstop: place proper nouns that must NOT appear (town/city/country/landmark).
# Dishes / cultures / region-adjectives are CLUES, not leaks (rule 4) — not listed.
LEAK_TERMS = [
    "Wales", "Welsh", "Scotland", "Scottish", "England", "English", "Britain", "British", "UK",
    "France", "French", "Japan", "Japanese", "Morocco", "Moroccan", "Brazil", "Brazilian",
    "Bristol", "York", "Yorkshire", "Edinburgh", "Cambridge", "Cornwall", "Kyoto", "Lyon",
    "Fez", "Fes", "Salvador", "Bahia", "Snowdon", "Snowdonia", "Llanberis", "Keswick",
    "Whitstable", "St Ives", "Lake District",
]
# NB "Welsh"/"Scottish"/"English"/"French"/"Japanese"/"Moroccan"/"Brazilian" are region
# adjectives — borderline. They CAN be clues ("Welsh cakes") but bare ("a Welsh village")
# they leak. Flag for human read; don't hard-fail.
ADJ_OK_IN_DISH = {"Welsh", "Scottish", "English", "French", "Japanese", "Moroccan", "Brazilian", "Yorkshire", "British"}

SPECIES = re.compile(r"\b(paws?|fur|furry|whiskers?|tails?|snout|muzzle|wagg\w*)\b", re.I)
TEMPORAL = re.compile(r"\b(then|after that|afterwards|later|next|and then|finally)\b", re.I)
REVERSE_MARK = re.compile(r"\b(before that|before any of it|right at the start|first of all|came last|at the end|by the end|earlier|to begin)\b", re.I)


def parse_file(path: Path):
    text = path.read_text()
    blocks = {}
    cur = None
    buf = []
    for line in text.splitlines():
        m = re.match(r"^===\s*([A-Z]+)\s*===\s*$", line.strip())
        if m:
            if cur:
                blocks[cur] = "\n".join(buf).strip()
            cur = m.group(1)
            buf = []
        else:
            buf.append(line)
    if cur:
        blocks[cur] = "\n".join(buf).strip()
    return blocks


def wc(s: str) -> int:
    return len(re.findall(r"\b[\w'-]+\b", s))


def check(form: str, pc: str) -> list[str]:
    flags = []
    lines = [l for l in pc.splitlines() if l.strip()]
    n = wc(pc)
    if form == "LIST":
        numbered = [l for l in lines if re.match(r"^\d+[.)]\s", l.strip())]
        if len(numbered) < 5:
            flags.append(f"LIST: only {len(numbered)} numbered lines (want 6-8)")
    elif form == "SNAPSHOTS":
        labelled = [l for l in lines if " — " in l or " - " in l]
        if not (3 <= len(labelled) <= 5):
            flags.append(f"SNAPSHOTS: {len(labelled)} 'Label — caption' lines (want 3-5)")
        if "**" in pc or re.search(r"^#{1,6}\s", pc, re.M):
            flags.append("SNAPSHOTS: markdown artifact (** or #) present")
    elif form == "CAPTION":
        if not (33 <= n <= 72):
            flags.append(f"CAPTION: {n} words (want ~40-60)")
        if len(lines) > 2:
            flags.append(f"CAPTION: {len(lines)} lines (want a single block)")
        if re.match(r"^(dear|hi|hello)\b", pc.strip(), re.I) or "— pip" in pc.lower():
            flags.append("CAPTION: has salutation/sign-off (want bare block)")
    elif form == "NOTEBOOK":
        if len(lines) < 4:
            flags.append(f"NOTEBOOK: {len(lines)} lines (want 6-8 jotted)")
        # jotted = should have dashes/abbreviations and few full-sentence periods
        if "—" not in pc and " - " not in pc and "/" not in pc:
            flags.append("NOTEBOOK: no dashes/abbreviations — may read as prose")
    elif form == "LETTER":
        if "— pip" not in pc.lower() and not pc.strip().lower().endswith("pip"):
            flags.append("LETTER: no '— Pip' sign-off")
        if not re.search(r"\byou(r|'d|'ll|'ve)?\b", pc, re.I):
            flags.append("LETTER: no second-person 'you'")
    elif form == "MOMENT":
        if TEMPORAL.search(pc):
            flags.append(f"MOMENT: temporal-progression word ({TEMPORAL.search(pc).group(0)}) — should hold one scene")
    elif form == "REVERSE":
        if not REVERSE_MARK.search(pc):
            flags.append("REVERSE: no end-first marker (before that / by the end / first of all)")
    # universal
    if form not in ("LIST", "SNAPSHOTS", "NOTEBOOK", "CAPTION") and not (90 <= n <= 230):
        flags.append(f"length: {n} words (openers want ~120-200)")
    if SPECIES.search(pc):
        flags.append(f"SPECIES slip: '{SPECIES.search(pc).group(0)}' (Pip is species-neutral)")
    for term in LEAK_TERMS:
        if re.search(rf"\b{re.escape(term)}\b", pc):
            if term in ADJ_OK_IN_DISH:
                flags.append(f"LEAK? region-adj '{term}' — ok only if modifying a dish/feature")
            else:
                flags.append(f"LEAK: place name '{term}'")
    return flags


def main() -> None:
    menus = {json.loads(l)["menu_id"]: json.loads(l) for l in MENUS.read_text().splitlines() if l.strip()}
    files = sorted(TEACHER_DIR.glob("c*.txt")) if TEACHER_DIR.exists() else []
    if not files:
        sys.exit(f"no teacher files in {TEACHER_DIR} yet")
    rows, total_flags, total_cells = [], 0, 0
    for f in files:
        mid = f.stem
        if mid not in menus:
            print(f"!! {mid}: no matching menu in menus.jsonl"); continue
        blocks = parse_file(f)
        missing = [x for x in FORMS if x not in blocks]
        if missing:
            print(f"!! {mid}: missing forms {missing}")
        print(f"\n## {mid}  [{menus[mid]['anchor_type']}]")
        for form in FORMS:
            if form not in blocks:
                continue
            pc = blocks[form]
            flags = check(form, pc)
            total_cells += 1
            total_flags += len(flags)
            status = "PASS" if not flags else "FLAG"
            print(f"  {form:10s} {wc(pc):3d}w  {status}")
            for fl in flags:
                print(f"             - {fl}")
            rows.append({"menu_id": mid, "anchor_type": menus[mid]["anchor_type"],
                         "form": form, "menu": menus[mid]["menu"], "postcard": pc,
                         "flags": flags})
    OUT.parent.mkdir(parents=True, exist_ok=True)
    with OUT.open("w") as out:
        for r in rows:
            out.write(json.dumps(r, ensure_ascii=False) + "\n")
    print(f"\n=== {len(rows)} cells from {len(files)} menus | {total_flags} flags across {total_cells} cells ===")
    print(f"wrote -> {OUT}")


if __name__ == "__main__":
    main()
