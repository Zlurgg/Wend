#!/usr/bin/env python3
"""S121 — **what is THIS model's tic, and what is just what small models do?**

    python3 tools/backend_tics.py

Every sameness finding in the arc has been read against one backend at a time, so a repeated phrase
has always been ambiguous between two very different causes:

  * **the model** — Apple's `SystemLanguageModel` likes this phrase, and a prompt rail might move it;
  * **small models** — any 1–3 B model writing a first-person day-out note lands here, and no prompt
    rail we can write will move it.

They call for opposite responses, and the corpus can already separate them: it holds openers from
both backends against broadly the same task. This diffs the repeated 5-grams BETWEEN backends.

**Rates, never counts.** The two arms have different denominators (485 Bonsai, 683 Apple) and a
count is unreadable across them — the arc's own standing rule, and the exact defect that made the
monotony row collapse at n=12 (S119/S120). Every number here is *share of that backend's games*.

## What this CANNOT see, and it is a large caveat

**The backends did not run the same prompts.** Bonsai's openers span S48–S9x under the v1–v11 rails;
Apple's are S111 onward. So a difference between the columns confounds *backend* with *prompt era*,
and this instrument cannot split them. Read it as a SHORTLIST — a phrase heavy on both sides is
strong evidence of a small-model universal, because the prompts differed and it survived anyway.
A phrase heavy on one side only is a hypothesis, not a finding.

That asymmetry is the point: **the SHARED column is the trustworthy one.**

**And the denominator is not the place count.** Paired passes replay the SAME anchors across arms, so
the 606 Apple V11 openers cover **254 distinct anchors** — a mean of 2.4 correlated draws each. The
rate estimates are fine; their INTERVALS are narrower than the true ones, so do not read a small gap
between two rates here as significant.

## Section 2 — the CONTROL for section 1's confound

Section 1 cannot separate *backend* from *prompt era*. Section 2 can, for the Apple side alone,
because the corpus holds Apple openers under two very different prompts: `V11` (606) and `MINIMAL`
(32). **A phrase that does not move when the prompt is stripped to MINIMAL is the MODEL\'s**, and no
rail we write will shift it — which is the whole question a sameness finding needs answered before
anyone reaches for a prompt fix ([[feedback-rails-must-be-earned]]).

`MINIMAL` is n=32, so every rate there carries a **Wilson 95% interval** printed beside it. The rule
this file exists to respect is the arc\'s own: *check the denominator before reading the number.*
"""
import glob
import json
import math
import sys
from collections import Counter, defaultdict

sys.path.insert(0, __import__("os").path.dirname(__file__))
from read_quality import words  # noqa: E402  — one definition of a word, shared with the quality read

N = 5
TOP = 25


def wilson(k, n, z=1.96):
    """95% interval on a share. Printed wherever n is small enough for a point estimate to mislead."""
    if not n:
        return 0.0, 0.0
    p, d = k / n, 1 + z * z / n
    c, m = (p + z * z / (2 * n)) / d, z * math.sqrt(p * (1 - p) / n + z * z / (4 * n * n)) / d
    return max(0.0, c - m), min(1.0, c + m)


def opener_texts():
    """Every record that carries a picked attempt, split by backend.

    Records without `attempts` (570 older Bonsai runs) are skipped rather than guessed at: a schema
    that never stored the text cannot be back-filled, and including them would move the denominator
    without adding a single phrase.
    """
    out = defaultdict(list)
    rails = defaultdict(list)
    for p in glob.glob("docs/test-results/**/game-*.json", recursive=True):
        try:
            rec = json.load(open(p))
        except Exception:
            continue
        oc = rec.get("opener_cell") or {}
        attempts, idx = oc.get("attempts") or [], oc.get("picked_attempt_index")
        if idx is None or not isinstance(idx, int) or idx >= len(attempts):
            continue
        text = attempts[idx].get("text") or ""
        if not text.strip():
            continue
        backend = (rec.get("model") or {}).get("backend", "")
        key = "Apple" if ("Apple" in backend or "Foundation" in backend) else "Bonsai"
        out[key].append(text)
        if key == "Apple":
            rails[(rec.get("arm_rails") or {}).get("opener_rail", "(none)")].append(text)
    return out, rails


def rates(texts):
    """Share of games containing each 5-gram — set per game, so a runaway cannot stuff the count."""
    seen = Counter()
    for t in texts:
        w = words(t)
        seen.update({" ".join(w[i:i + N]) for i in range(len(w) - N + 1)})
    n = len(texts)
    return {g: c / n for g, c in seen.items()}, n


def main():
    texts, rails = opener_texts()
    apple, n_a = rates(texts["Apple"])
    bonsai, n_b = rates(texts["Bonsai"])
    print(f"Apple  {n_a} openers   ·   Bonsai  {n_b} openers   ·   {N}-grams, share of games\n")

    def table(title, keys, note):
        print("=" * 84)
        print(f"{title}\n{note}")
        print("=" * 84)
        print(f"{'phrase':52}{'Apple':>10}{'Bonsai':>10}{'diff':>10}")
        print("-" * 84)
        for g in keys[:TOP]:
            a, b = apple.get(g, 0), bonsai.get(g, 0)
            print(f"{g[:52]:52}{a * 100:>9.1f}%{b * 100:>9.1f}%{(a - b) * 100:>+9.1f}pp")
        print()

    both = [g for g in apple if g in bonsai]
    table("SHARED — present on BOTH backends under DIFFERENT prompts",
          sorted(both, key=lambda g: -min(apple[g], bonsai[g])),
          "→ the trustworthy column. A small-model universal; a prompt rail is unlikely to move it.")
    table("APPLE-LEANING", sorted(apple, key=lambda g: -(apple[g] - bonsai.get(g, 0))),
          "→ hypothesis only — confounded with prompt era. Worth a rail ONLY if a read confirms it.")
    table("BONSAI-LEANING", sorted(bonsai, key=lambda g: -(bonsai[g] - apple.get(g, 0))),
          "→ shown for symmetry: it is what the Apple column looks like when the model is NOT ours.")
    rail_split(rails, sorted(apple, key=lambda g: -(apple[g] - bonsai.get(g, 0)))[:TOP])


def rail_split(rails, phrases):
    """Section 2 — does the phrase survive stripping the prompt to MINIMAL?

    Ranked by how much the phrase MOVES, so the two groups separate themselves rather than being
    sorted into buckets by hand. A phrase that holds its rate is the model\'s; one that collapses —
    or explodes — belongs to the prompt.
    """
    v11, mini = rails.get("V11", []), rails.get("MINIMAL", [])
    v11r, _ = rates(v11)
    minr, _ = rates(mini)
    print("=" * 84)
    print("PROMPT CONTROL — the same model under V11 vs MINIMAL")
    print(f"→ the only confound-free column here. V11 n={len(v11)}, MINIMAL n={len(mini)}.")
    print("→ a rate that HOLDS across a stripped prompt is the MODEL\'s and no rail will move it.")
    print("→ MINIMAL is a DIFFERENT anchor draw, so place variance is in this column, not just prompt.")
    print("=" * 84)
    print(f"{'phrase':40}{'V11':>8}{'MINIMAL':>10}{'  95% CI (MINIMAL)':>22}{'verdict':>10}")
    print("-" * 84)
    for g in sorted(phrases, key=lambda g: abs(minr.get(g, 0) - v11r.get(g, 0))):
        a, b = v11r.get(g, 0), minr.get(g, 0)
        lo, hi = wilson(round(b * len(mini)), len(mini))
        # **"holds" is NO EVIDENCE OF A CHANGE, never evidence of no change.** At n=32 the interval
        # spans ~20pp, so a phrase can sit inside it and still have moved a lot. Only "prompt" — V11
        # outside the interval — is a positive result; read "holds" as *the strip did not move it*,
        # and weight it by how close the two point estimates actually are.
        verdict = "holds" if lo <= a <= hi else "prompt"
        print(f"{g[:40]:40}{a * 100:>7.1f}%{b * 100:>9.1f}%{f'{lo * 100:>8.1f}–{hi * 100:.1f}%':>22}{verdict:>10}")
    print()


if __name__ == "__main__":
    main()
