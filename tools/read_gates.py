#!/usr/bin/env python3
"""S126 — WHICH GATE FIRED, and what it bought. The row `compare_arms.py` cannot print.

    python3 tools/read_gates.py docs/test-results/session-126/arm-default docs/.../arm-looptrim

`compare_arms.py` prints `generations (retries incl.)` — one number for the whole retry budget. That
cannot answer S126's pre-registered row 1 (*does the viability gate fire MORE, and does it buy a real
opener?*) because it merges the two gates, and they are different mechanisms with different costs.

**The seed offset separates them, exactly.** `ITINERARY_ATTEMPTS = 1`, and the opener path generates
with `seedBase + n`:

    n = 0                        the first attempt
    n = ITINERARY_ATTEMPTS   = 1 the VIABILITY retry   (named fewer than MIN_OPENER_NAMED fed items)
    n = ITINERARY_ATTEMPTS+1 = 2 the LEAK retry        (the shown copy named the answer)

So `attempt[i].seed - attempt[0].seed` names the gate that asked for attempt i. This is the S122
rule -- *the gate's incumbent is not attempt 0, key on the SEED OFFSET* -- used the other way round:
to read back which gate ran.

**"Bought a real opener" is a separate question from "fired".** A gate that fires and then keeps the
first attempt anyway has cost a generation and changed nothing, and that is invisible in any count of
attempts. `picked_attempt_index` says which one survived, so RESCUED means the gate fired AND the
retry was the one kept.

Reads what the PLAYER SAW, not the raw generation: `masked_opener_text` else
`loop_trimmed_opener_text` else the picked attempt's text (S123 -- a display-only transform is
recorded beside the raw because the policy is Kotlin and the reader is not).
"""
import glob
import json
import os
import statistics
import sys

VIABILITY_OFFSET = 1   # ITINERARY_ATTEMPTS
LEAK_OFFSET = 2        # ITINERARY_ATTEMPTS + 1
THIN_OPENER_WORDS = 60  # the bar S126 row 1 pre-registered: a trim that leaves less is a loss


def shown_text(rec):
    """What reached the player, in the order the render applies the transforms."""
    cell = rec.get("opener_cell") or {}
    for field in ("masked_opener_text", "loop_trimmed_opener_text"):
        if cell.get(field):
            return cell[field]
    attempts = cell.get("attempts") or []
    i = cell.get("picked_attempt_index")
    if i is None or i >= len(attempts):
        return ""
    return attempts[i].get("text") or ""


def load(d):
    games = []
    for p in sorted(glob.glob(os.path.join(d, "game-*.json"))):
        try:
            rec = json.load(open(p))
        except Exception:
            continue
        cell = rec.get("opener_cell") or {}
        attempts = cell.get("attempts") or []
        if not attempts:
            continue
        base = attempts[0].get("seed")
        offsets = [
            (a.get("seed") - base) if (a.get("seed") is not None and base is not None) else None
            for a in attempts
        ]
        picked = cell.get("picked_attempt_index")
        pk = (attempts[picked].get("pick_key") or {}) if picked is not None and picked < len(attempts) else {}
        text = shown_text(rec)
        games.append(
            dict(
                anchor=rec.get("anchor_label"),
                attempts=attempts,
                offsets=offsets,
                picked=picked,
                # A gate FIRED if its retry was generated at all.
                viability_fired=VIABILITY_OFFSET in offsets,
                leak_fired=LEAK_OFFSET in offsets,
                # ...and it RESCUED only if the retry is the attempt that was kept.
                viability_rescued=picked is not None and picked < len(offsets) and offsets[picked] == VIABILITY_OFFSET,
                leak_rescued=picked is not None and picked < len(offsets) and offsets[picked] == LEAK_OFFSET,
                leaked=list(pk.get("leaked") or []),
                # `looping` is serialised from S125 only; None on an older record means NOT RECORDED,
                # which is not the same as False (OpenerRecord.kt says so explicitly).
                looping=pk.get("looping") if "looping" in pk else None,
                raw_words=pk.get("words"),
                named=pk.get("named"),
                trimmed=bool((rec.get("opener_cell") or {}).get("loop_trimmed_opener_text")),
                shown_words=len(text.split()),
                text=text,
            )
        )
    return games


def main(dirs):
    arms = [(os.path.basename(d).replace("arm-", "") or d, load(d)) for d in dirs]
    width = 38
    hdr = f"{'row':{width}}" + "".join(f"{n[:16]:>18}" for n, _ in arms)
    print(hdr)
    print("─" * len(hdr))

    def row(label, fn):
        print(f"{label:{width}}" + "".join(f"{str(fn(g)):>18}" for _, g in arms))

    def frac(n, d):
        return f"{n}/{d}" + (f" ({100*n/d:.0f}%)" if d else "")

    row("games read", lambda g: len(g))
    print()
    row("VIABILITY gate fired", lambda g: frac(sum(x["viability_fired"] for x in g), len(g)))
    row("  ...and RESCUED (retry kept)", lambda g: frac(sum(x["viability_rescued"] for x in g), max(sum(x["viability_fired"] for x in g), 1)))
    row("LEAK gate fired", lambda g: frac(sum(x["leak_fired"] for x in g), len(g)))
    row("  ...and RESCUED (retry kept)", lambda g: frac(sum(x["leak_rescued"] for x in g), max(sum(x["leak_fired"] for x in g), 1)))
    row("generations spent", lambda g: sum(len(x["attempts"]) for x in g))
    print()
    row("openers SHIPPING a leak", lambda g: frac(sum(1 for x in g if x["leaked"]), len(g)))
    row("fed items named, median", lambda g: statistics.median([x["named"] or 0 for x in g]) if g else 0)
    print()
    row("loop trim FIRED", lambda g: frac(sum(1 for x in g if x["trimmed"]), len(g)))
    row("looping (serialised)", lambda g: frac(sum(1 for x in g if x["looping"]), sum(1 for x in g if x["looping"] is not None)))
    row("raw words, median", lambda g: statistics.median([x["raw_words"] or 0 for x in g]) if g else 0)
    row("raw words, max", lambda g: max([x["raw_words"] or 0 for x in g], default=0))
    row("raw >600 words (runaway)", lambda g: frac(sum(1 for x in g if (x["raw_words"] or 0) > 600), len(g)))
    print()
    row("SHOWN words, median", lambda g: statistics.median([x["shown_words"] for x in g]) if g else 0)
    row(f"SHOWN under {THIN_OPENER_WORDS} words", lambda g: frac(sum(1 for x in g if x["shown_words"] < THIN_OPENER_WORDS), len(g)))
    print()

    for name, g in arms:
        thin = [x for x in g if x["shown_words"] < THIN_OPENER_WORDS]
        if thin:
            print(f"{name}: openers under {THIN_OPENER_WORDS} words as SHOWN — the row this could lose on")
            for x in sorted(thin, key=lambda x: x["shown_words"]):
                print(f"   {x['shown_words']:4}w (raw {x['raw_words']}) named={x['named']} "
                      f"trim={'Y' if x['trimmed'] else 'n'}  {str(x['anchor'])[:34]}")
            print()


if __name__ == "__main__":
    main(sys.argv[1:] or ["."])
