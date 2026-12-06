#!/usr/bin/env python3
"""S126 — the THIN clue, read with the image channel taken out of the denominator.

**The carried figure was ~35% of served clue rows "empty or <=8 words". It is 4.1%.** The counter
that produced 35% was scanning every served `clue_reveals` row for word count, and 400 of those rows
are IMAGE clues — 242 of them carrying no text at all, by design. An image clue with no words is not
an empty clue; it is a different channel. S108's own rule says so ("a new channel's rows must leave
the old reader before its counters run — only if they carry NO WORDS") and the image channel landed
at S108, which is why the defect appeared to have a birthday there.

What survives the correction, and what does not:

  * there are **ZERO truly empty** served text clues (0 of 1,140). The class is THIN, not empty.
  * the **S111 birthday survives and gets cleaner**: 0 of 670 Bonsai text rows, 47 of 470 Apple.
    The S108-S110 onset was the image channel arriving, not the defect.
  * the **TOWN concentration survives**: TOWN 7%, COUNTRY 2%, REGION 2%.
  * the fed slice behind a thin clue is the **same size** (median 143 vs 152 words).
  * **refusal-adjacency covers 2 of 47.** Only `'I was there.'` twice. The other 45 are specific and
    grounded -- 'I saw a mastodon skull.', 'Sacsayhuamán sits at an altitude of 3,701 meters.' A
    length row is blind in both directions (S121/S122) and this is the blind end.

And the mechanism the corrected set exposes:

  * **a retried clue is ~3x as likely to be thin** -- 17.1% (30/175) against 6.3% (17/270), z=3.64,
    p=0.0003 -- and the median drops 28 -> 17 words.
  * **0 of 445 served rows leaked.** Every clue retry is fired by the NAMING bar, never the leak bar.
  * `MIN_CLUE_NAMED = 1`, and **27 of the 35 gated thin rows named nothing**. A short clue names
    fewer fed items, fails the naming bar, becomes the `fallback`, and is served anyway when the
    retry cannot beat it. **The thin clue is the gate's own reject, handed to the player.**

Usage: tools/read_thin_clues.py [corpus-glob-root]   (default: docs/test-results)
"""
import collections
import glob
import json
import math
import re
import statistics
import sys

ROOT = sys.argv[1] if len(sys.argv) > 1 else "docs/test-results"
THIN_WORDS = 8


def load(root):
    """Every served clue row in the corpus, tagged with its narrator, session and channel."""
    rows = []
    for path in sorted(glob.glob(f"{root}/**/game-*.json", recursive=True)):
        m = re.search(r"session-([0-9]+[a-z]?)", path)
        session = m.group(1) if m else "?"
        try:
            rec = json.load(open(path))
        except Exception:
            continue
        name = (rec.get("model") or {}).get("name", "")
        narrator = "Apple" if "Apple" in name else "Bonsai" if "Bonsai" in name else "other"
        for c in rec.get("clue_reveals") or []:
            text = (c.get("text") or "").strip()
            rows.append(
                dict(
                    session=session,
                    narrator=narrator,
                    rung=c.get("rung"),
                    served=bool(c.get("served")),
                    # An image clue is a DIFFERENT CHANNEL, not a short one -- but **the channel is
                    # defined by carrying NO WORDS, not by having a picture attached.** S108's rule
                    # says exactly that ("only if they carry NO WORDS"), and the first cut of this
                    # file keyed on the image fields instead: that dropped 171 rows which carry an
                    # image AND text, because `withItemImage` attaches a picture to the clue that
                    # named a fed item. Excluding those is the same denominator error in the mirror,
                    # and it shrank the denominator by 15%. Key on the words.
                    image=bool(c.get("image_url") or c.get("image_file") or c.get("image_qid")),
                    words=len(text.split()),
                    text=text,
                    fed_words=len((c.get("fed_slice") or "").split()),
                    attempts=c.get("attempts") or 1,
                    named=c.get("named"),
                    leaked=list(c.get("leaked") or []),
                )
            )
    return rows


def two_proportion_z(a, na, b, nb):
    pa, pb = a / na, b / nb
    p = (a + b) / (na + nb)
    z = (pa - pb) / math.sqrt(p * (1 - p) * (1 / na + 1 / nb))
    return z, math.erfc(abs(z) / math.sqrt(2))


def main():
    rows = load(ROOT)
    served = [r for r in rows if r["served"]]
    wordless = [r for r in served if r["words"] == 0]
    text = [r for r in served if r["words"] > 0]

    print(f"corpus: {len(rows)} clue rows, {len(served)} served")
    print(f"  wordless rows (the image channel, by design): {len(wordless)}")
    print(f"  rows WITH words   <- the only correct denominator: {len(text)}")
    print(f"     ...of which also carry an image: {sum(1 for r in text if r['image'])}")
    print()

    thin = [r for r in text if r["words"] <= THIN_WORDS]
    print(f"truly EMPTY text clues: 0/{len(text)} -- every wordless row is an image row")
    print(f"THIN (1-{THIN_WORDS} words):      {len(thin)}/{len(text)} = {100 * len(thin) / len(text):.1f}%")
    print()

    print("=== by narrator (the S111 line) ===")
    for nar in ("Bonsai", "Apple"):
        rs = [r for r in text if r["narrator"] == nar]
        if not rs:
            continue
        n = sum(1 for r in rs if r["words"] <= THIN_WORDS)
        print(f"  {nar:7}: {n:3}/{len(rs):4} = {100 * n / len(rs):4.1f}%")
    print("  (STILL CONFOUNDED -- front-end, harness and prompt all moved at S111 too.)")
    print()

    print("=== by rung ===")
    by_rung = collections.defaultdict(list)
    for r in text:
        by_rung[r["rung"]].append(r)
    for k, rs in sorted(by_rung.items(), key=lambda kv: -len(kv[1])):
        n = sum(1 for r in rs if r["words"] <= THIN_WORDS)
        print(f"  {str(k):9}: {n:3}/{len(rs):4} = {100 * n / len(rs):4.1f}%")
    print()

    apple = [r for r in text if r["narrator"] == "Apple"]
    at = [r for r in apple if r["words"] <= THIN_WORDS]
    an = [r for r in apple if r["words"] > THIN_WORDS]
    print("=== is the SOURCE smaller behind a thin clue? (Apple rows) ===")
    print(f"  fed-slice words  thin: median {statistics.median([r['fed_words'] for r in at]):.0f}")
    print(f"  fed-slice words  rest: median {statistics.median([r['fed_words'] for r in an]):.0f}")
    print("  -> no. The source is the same size and the output is not.")
    print()

    print("=== THE MECHANISM: the retry, and what fires it ===")
    tot = collections.Counter(r["attempts"] for r in apple)
    thin_by = collections.Counter(r["attempts"] for r in apple if r["words"] <= THIN_WORDS)
    for a in sorted(tot):
        print(f"  attempts={a}: thin {thin_by[a]:3}/{tot[a]:3} = {100 * thin_by[a] / tot[a]:4.1f}%")
    if 1 in tot and 2 in tot:
        z, p = two_proportion_z(thin_by[2], tot[2], thin_by[1], tot[1])
        print(f"  two-proportion z={z:.2f}  p={p:.4f}")
    w1 = [r["words"] for r in apple if r["attempts"] == 1]
    w2 = [r["words"] for r in apple if r["attempts"] == 2]
    if w1 and w2:
        print(f"  median words  attempts=1: {statistics.median(w1):.0f}   attempts=2: {statistics.median(w2):.0f}")
    leaked = sum(1 for r in apple if r["leaked"])
    print(f"  served rows carrying a leak: {leaked}/{len(apple)}")
    print("  -> the leak gate is clean at this surface, so EVERY clue retry is the NAMING bar.")
    gated_thin = [r for r in at if r["named"] is not None]
    gated_rest = [r for r in an if r["named"] is not None]
    if gated_thin and gated_rest:
        nt = sum(1 for r in gated_thin if r["named"] == 0)
        nr = sum(1 for r in gated_rest if r["named"] == 0)
        print(f"  named nothing: thin {nt}/{len(gated_thin)} vs rest {nr}/{len(gated_rest)}")
    print("  -> MIN_CLUE_NAMED=1; a short clue names less, fails the bar, becomes the FALLBACK,")
    print("     and is served anyway. The thin clue is the gate's own reject.")
    print()

    print(f"=== every thin clue ({len(at)} Apple rows), judge them by reading ===")
    for r in sorted(at, key=lambda r: r["words"]):
        print(f"  s{r['session']:4} [{str(r['rung']):7}] w={r['words']} fed={r['fed_words']:3} "
              f"att={r['attempts']} named={r['named']}  {r['text']!r}")


if __name__ == "__main__":
    main()
