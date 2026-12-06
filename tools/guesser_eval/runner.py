"""Orchestration: for each cell x tier, guess -> judge -> superset-enforce, then
score and aggregate. Fresh guess per (cell, tier); the guesser sees opener text
only (no anchor label, no truth). The judge is the only stage that sees truth.
"""

from concurrent.futures import ThreadPoolExecutor

import scoring

TIERS = ("ceiling", "median")


def _graded_tier(client, tier, cell):
    """Run one tier on one cell: guess, judge, superset-enforce. Returns a dict
    carrying the bool ladder triple + (for median) reached_by + stripped, and the
    raw guess/verdict for the per-cell record."""
    guess = client.guess(tier, cell.opener)
    verdict = client.judge(guess, cell.truth)
    country, region, town = scoring.enforce_superset(
        verdict.country_correct, verdict.region_correct, verdict.town_correct
    )
    return {
        "country": country,
        "region": region,
        "town": town,
        "reached_by": guess.reached_by,
        "if_names_stripped_country": guess.if_names_stripped_country,
        "_guess": guess,
        "_verdict": verdict,
    }


def _run_cell(client, cell):
    graded = {t: _graded_tier(client, t, cell) for t in TIERS}
    row = {
        "index": cell.index,
        "anchor_label": cell.anchor_label,
        "rep": cell.rep,
        "truth": cell.truth,
        "ceiling": graded["ceiling"],
        "median": graded["median"],
    }
    row.update(scoring.score_cell(graded["ceiling"], graded["median"]))
    return row


def run(client, cells, concurrency=1, on_done=None):
    """Run all cells. `on_done(n_completed, total)` is an optional progress hook.
    Returns (cell_rows, summary). Cell order matches `cells`."""
    rows = [None] * len(cells)
    done = 0

    def work(i_cell):
        i, cell = i_cell
        return i, _run_cell(client, cell)

    if concurrency <= 1:
        for i, cell in enumerate(cells):
            rows[i] = _run_cell(client, cell)
            done += 1
            if on_done:
                on_done(done, len(cells))
    else:
        with ThreadPoolExecutor(max_workers=concurrency) as pool:
            for i, row in pool.map(work, enumerate(cells)):
                rows[i] = row
                done += 1
                if on_done:
                    on_done(done, len(cells))

    summary = scoring.aggregate(rows)
    return rows, summary


def cell_record(row):
    """Flatten one scored row to a JSON-serialisable per-cell record (drops the
    pydantic objects, keeps the human-readable guess fields)."""

    def guess_fields(tier):
        g = row[tier]["_guess"]
        v = row[tier]["_verdict"]
        return {
            "guess_country": g.country,
            "guess_region": g.region,
            "guess_town": g.town,
            "confidence": g.confidence,
            "reached_by": g.reached_by,
            "if_names_stripped_country": g.if_names_stripped_country,
            "key_cues": g.key_cues,
            "graded": {"country": row[tier]["country"], "region": row[tier]["region"], "town": row[tier]["town"]},
            "judge_note": v.note,
        }

    return {
        "index": row["index"],
        "anchor_label": row["anchor_label"],
        "rep": row["rep"],
        "truth": row["truth"],
        "ceiling": guess_fields("ceiling"),
        "median": guess_fields("median"),
        "spread_country": row["spread_country"],
        "spread_region": row["spread_region"],
        "spread_town": row["spread_town"],
        "g_bucket": row["g_bucket"],
        "ceiling_ladder_score": row["ceiling_ladder_score"],
        "median_ladder_score": row["median_ladder_score"],
    }
