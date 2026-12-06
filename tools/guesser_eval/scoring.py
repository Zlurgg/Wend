"""Pure ladder grading + bucketing + aggregation.

Dependency-free on purpose: no `anthropic`, no `pydantic`. Everything here takes
plain bools/strings so it can be unit-tested with `python test_scoring.py` (no
network, no SDK). This is the load-bearing logic the runner is an instrument for;
the LLM calls around it are thin and pluggable.

The ladder is country -> region -> town, scored as a superset: naming the town
proves the region and the country; naming the region proves the country. The
metric is the ceiling-vs-median SPREAD per rung, plus the G1/G2/G3 distribution
of how the median reached the country.
"""

from collections import Counter

# Ladder rungs, coarse -> fine. A correct guess at a finer rung implies all
# coarser rungs (superset).
RUNGS = ("country", "region", "town")

# G-bucket <- median "reached_by" (Step B taxonomy, country scope):
#   famous_name        -> G1 fame-giveaway   (recognised a globally-famous name)
#   copied_unknown_name-> G2 copy-to-win     (copied a name whose country is unknown)
#   triangulated       -> G3 real headroom   (reached country from culture/language)
REACHED_BY_TO_BUCKET = {
    "famous_name": "G1",
    "copied_unknown_name": "G2",
    "triangulated": "G3",
}

# Spread class at a rung, from (ceiling_correct, median_correct):
#   both          -> giveaway: even the median reaches it
#   knowledge_clue-> the band we want: only the knowledgeable tier reaches it
#   mush          -> worst: neither reaches it
SPREAD_BOTH = "both"
SPREAD_KNOWLEDGE_CLUE = "knowledge_clue"
SPREAD_MUSH = "mush"


def enforce_superset(country, region, town):
    """Coerce a (country, region, town) verdict so finer => coarser holds.

    An LLM judge can return town_correct=True with region_correct=False; the
    ladder requires the superset. Promote upward: town implies region implies
    country. Returns a normalised (country, region, town) bool triple.
    """
    country, region, town = bool(country), bool(region), bool(town)
    if town:
        region = True
    if region:
        country = True
    return country, region, town


def ladder_score(country, region, town):
    """Height climbed on the ladder: 3 town, 2 region, 1 country, 0 nothing."""
    country, region, town = enforce_superset(country, region, town)
    if town:
        return 3
    if region:
        return 2
    if country:
        return 1
    return 0


def g_bucket(reached_by):
    """Map a median guess's reached_by to G1/G2/G3 (None if unrecognised)."""
    return REACHED_BY_TO_BUCKET.get(reached_by)


def spread_class(ceiling_correct, median_correct):
    """Classify the ceiling-vs-median spread at one rung."""
    if median_correct:
        # If the median reached it, the (more knowledgeable) ceiling does too;
        # we don't require the ceiling verdict to agree to call it a giveaway.
        return SPREAD_BOTH
    if ceiling_correct:
        return SPREAD_KNOWLEDGE_CLUE
    return SPREAD_MUSH


def score_cell(ceiling, median):
    """Score one cell from its two graded tiers.

    `ceiling` / `median` are dicts with bool keys country/region/town (already
    superset-enforced) plus, for the median, `reached_by` and the optional
    `if_names_stripped_country`. Returns a flat dict of derived fields.
    """
    out = {}
    for rung in RUNGS:
        out[f"spread_{rung}"] = spread_class(ceiling[rung], median[rung])
    out["ceiling_ladder_score"] = ladder_score(
        ceiling["country"], ceiling["region"], ceiling["town"]
    )
    out["median_ladder_score"] = ladder_score(
        median["country"], median["region"], median["town"]
    )
    # G-bucket only carries meaning when the median actually reached the country.
    out["g_bucket"] = g_bucket(median.get("reached_by")) if median["country"] else None
    out["if_stripped_reaches_country"] = bool(median.get("if_names_stripped_country"))
    return out


def aggregate(cells):
    """Roll per-cell scored rows into the summary spread report.

    `cells` is a list of dicts each carrying `ceiling`, `median` (the graded
    bool triples + median extras) and the `score_cell` output merged in.
    """
    n = len(cells)
    summary = {"n_cells": n}
    if n == 0:
        return summary

    # Per-tier solve counts at each rung.
    for tier in ("ceiling", "median"):
        for rung in RUNGS:
            summary[f"{tier}_{rung}_solved"] = sum(1 for c in cells if c[tier][rung])

    # Spread distribution per rung (both / knowledge_clue / mush).
    for rung in RUNGS:
        dist = Counter(c[f"spread_{rung}"] for c in cells)
        summary[f"spread_{rung}"] = {
            SPREAD_BOTH: dist.get(SPREAD_BOTH, 0),
            SPREAD_KNOWLEDGE_CLUE: dist.get(SPREAD_KNOWLEDGE_CLUE, 0),
            SPREAD_MUSH: dist.get(SPREAD_MUSH, 0),
        }

    # G-bucket distribution among median-solved-country cells (the Step-B split).
    g = Counter(c["g_bucket"] for c in cells if c["g_bucket"])
    summary["g_buckets"] = {b: g.get(b, 0) for b in ("G1", "G2", "G3")}

    summary["if_stripped_reaches_country"] = sum(
        1 for c in cells if c["if_stripped_reaches_country"]
    )
    return summary
