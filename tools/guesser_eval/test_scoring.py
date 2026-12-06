"""Unit tests for the pure scoring core.

Runs standalone (`python test_scoring.py`) — no pytest, no network, no SDK —
matching the repo's plain-Python tooling convention; also discoverable by pytest
if it's installed. The LLM-driven parts are not tested here (they're thin and
pluggable); this guards the load-bearing grading/bucketing logic.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))

import scoring as s  # noqa: E402


def test_enforce_superset_promotes_upward():
    # town true must imply region + country, even if the judge said otherwise.
    assert s.enforce_superset(False, False, True) == (True, True, True)
    assert s.enforce_superset(False, True, False) == (True, True, False)
    assert s.enforce_superset(True, False, False) == (True, False, False)
    assert s.enforce_superset(False, False, False) == (False, False, False)


def test_ladder_score_is_height_climbed():
    assert s.ladder_score(False, False, False) == 0
    assert s.ladder_score(True, False, False) == 1
    assert s.ladder_score(True, True, False) == 2
    assert s.ladder_score(True, True, True) == 3
    # superset enforcement still applies inside the score
    assert s.ladder_score(False, False, True) == 3


def test_g_bucket_maps_reached_by():
    assert s.g_bucket("famous_name") == "G1"
    assert s.g_bucket("copied_unknown_name") == "G2"
    assert s.g_bucket("triangulated") == "G3"
    assert s.g_bucket("nonsense") is None
    assert s.g_bucket(None) is None


def test_spread_class():
    assert s.spread_class(True, True) == s.SPREAD_BOTH
    assert s.spread_class(False, True) == s.SPREAD_BOTH  # median solved => giveaway
    assert s.spread_class(True, False) == s.SPREAD_KNOWLEDGE_CLUE
    assert s.spread_class(False, False) == s.SPREAD_MUSH


def _tier(country, region, town, reached_by=None, stripped=None):
    return {
        "country": country,
        "region": region,
        "town": town,
        "reached_by": reached_by,
        "if_names_stripped_country": stripped,
    }


def test_score_cell_country_saturated_g3():
    # Step-B archetype: both tiers reach country, median triangulated, only the
    # ceiling pins the town. -> country giveaway, town knowledge-clue, G3.
    ceiling = _tier(True, True, True)
    median = _tier(True, False, False, reached_by="triangulated", stripped="UK")
    out = s.score_cell(ceiling, median)
    assert out["spread_country"] == s.SPREAD_BOTH
    assert out["spread_town"] == s.SPREAD_KNOWLEDGE_CLUE
    assert out["g_bucket"] == "G3"
    assert out["ceiling_ladder_score"] == 3
    assert out["median_ladder_score"] == 1
    assert out["if_stripped_reaches_country"] is True


def test_score_cell_famous_g1_full_solve():
    ceiling = _tier(True, True, True)
    median = _tier(True, True, True, reached_by="famous_name", stripped="Japan")
    out = s.score_cell(ceiling, median)
    assert out["spread_town"] == s.SPREAD_BOTH
    assert out["g_bucket"] == "G1"
    assert out["median_ladder_score"] == 3


def test_score_cell_mush_when_neither_reaches():
    ceiling = _tier(False, False, False)
    median = _tier(False, False, False, reached_by="triangulated")
    out = s.score_cell(ceiling, median)
    assert out["spread_country"] == s.SPREAD_MUSH
    assert out["g_bucket"] is None  # median didn't reach country


def test_aggregate_distributions():
    cells = []
    # 2 cells: country-saturated G3 (town knowledge-clue) + a full G1 solve.
    for ceiling, median in (
        (_tier(True, True, True), _tier(True, False, False, "triangulated", "UK")),
        (_tier(True, True, True), _tier(True, True, True, "famous_name", "Japan")),
    ):
        row = {"ceiling": ceiling, "median": median}
        row.update(s.score_cell(ceiling, median))
        cells.append(row)
    summ = s.aggregate(cells)
    assert summ["n_cells"] == 2
    assert summ["ceiling_country_solved"] == 2
    assert summ["median_country_solved"] == 2
    assert summ["ceiling_town_solved"] == 2
    assert summ["median_town_solved"] == 1  # only the famous one
    assert summ["spread_country"][s.SPREAD_BOTH] == 2
    assert summ["spread_town"][s.SPREAD_BOTH] == 1
    assert summ["spread_town"][s.SPREAD_KNOWLEDGE_CLUE] == 1
    assert summ["g_buckets"] == {"G1": 1, "G2": 0, "G3": 1}
    assert summ["if_stripped_reaches_country"] == 2


def test_aggregate_empty():
    assert s.aggregate([]) == {"n_cells": 0}


def _run():
    tests = [v for k, v in sorted(globals().items()) if k.startswith("test_")]
    failed = 0
    for t in tests:
        try:
            t()
            print(f"  ok   {t.__name__}")
        except AssertionError as e:
            failed += 1
            print(f"  FAIL {t.__name__}: {e}")
    print(f"\n{len(tests) - failed}/{len(tests)} passed")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(_run())
