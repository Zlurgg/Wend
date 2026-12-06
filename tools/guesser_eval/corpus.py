"""Batch-JSON loading + per-anchor ground-truth ladder keys.

The ground-truth map is grading config (hardcoding answer keys is fine — the
handover calls this out explicitly; it is not content-filtering). Region keys
are the recognisable region a guess would name; the LLM judge absorbs synonym
variance, so these only need to be canonical, not exhaustive.
"""

import json

# anchor_label (verbatim from the batch JSON) -> ladder ground truth.
GROUND_TRUTH = {
    "Bristol harbourside": {"country": "United Kingdom", "region": "South West England", "town": "Bristol"},
    "Edinburgh Old Town": {"country": "United Kingdom", "region": "Scotland", "town": "Edinburgh"},
    "Snowdonia / Llanberis": {"country": "United Kingdom", "region": "Snowdonia (Wales)", "town": "Llanberis"},
    "Lake District / Keswick": {"country": "United Kingdom", "region": "Lake District (Cumbria)", "town": "Keswick"},
    "Whitstable": {"country": "United Kingdom", "region": "Kent", "town": "Whitstable"},
    "York": {"country": "United Kingdom", "region": "Yorkshire", "town": "York"},
    "Cornwall / St Ives": {"country": "United Kingdom", "region": "Cornwall", "town": "St Ives"},
    "Cambridge": {"country": "United Kingdom", "region": "Cambridgeshire", "town": "Cambridge"},
    "Kyoto": {"country": "Japan", "region": "Kansai", "town": "Kyoto"},
    "Lyon": {"country": "France", "region": "Auvergne-Rhône-Alpes", "town": "Lyon"},
    "Fez": {"country": "Morocco", "region": "Fès-Meknès", "town": "Fez"},
    "Salvador": {"country": "Brazil", "region": "Bahia", "town": "Salvador"},
}


class Cell:
    """One opener to guess: its provenance + ground truth."""

    __slots__ = ("index", "anchor_label", "rep", "opener", "truth")

    def __init__(self, index, anchor_label, rep, opener, truth):
        self.index = index
        self.anchor_label = anchor_label
        self.rep = rep
        self.opener = opener
        self.truth = truth


def load_cells(batch_path, limit=None):
    """Read a TwoStageOpener batch JSON and return a list of [Cell].

    The picked opener is `writer_attempts[picked_attempt_index].response_text`.
    Cells with a generation error, an empty opener, or an anchor missing from
    GROUND_TRUTH are skipped (with a count returned for transparency).
    """
    with open(batch_path, encoding="utf-8") as fh:
        # The on-device writer can emit raw control chars; tolerate them.
        data = json.loads(fh.read(), strict=False)

    cells, skipped = [], []
    for c in data.get("cells", []):
        label = c.get("anchor_label")
        if c.get("error"):
            skipped.append((c.get("index"), "generation_error"))
            continue
        truth = GROUND_TRUTH.get(label)
        if truth is None:
            skipped.append((c.get("index"), f"no_ground_truth:{label}"))
            continue
        attempts = c.get("writer_attempts") or []
        pick = c.get("picked_attempt_index", 0)
        if not (0 <= pick < len(attempts)):
            skipped.append((c.get("index"), "no_picked_attempt"))
            continue
        opener = (attempts[pick].get("response_text") or "").strip()
        if not opener:
            skipped.append((c.get("index"), "empty_opener"))
            continue
        cells.append(Cell(c.get("index"), label, c.get("jitter_index"), opener, truth))

    if limit is not None:
        cells = cells[:limit]
    return cells, skipped, data.get("batch_id")


def load_export_cells(games_dir, limit=None):
    """S135: the web-game EXPORT as the corpus — one `NNN.json` per game.

    The opener is the export's `opener`, which is what the player sees (masked where the arm masks).
    Ground truth is the export's own `answer`, never a hand-written key: country = `answer.country`,
    town = `answer.name` (a district may lead it — "Old Rome, Rome"). These games have NO region rung
    (the ladder is COUNTRY -> TOWN), so region truth is marked absent and is reached only through the
    town's superset; read the region column as a copy of the town one.
    """
    import glob
    import os

    cells, skipped = [], []
    for path in sorted(glob.glob(os.path.join(games_dir, "*.json"))):
        with open(path, encoding="utf-8") as fh:
            g = json.load(fh)
        opener = (g.get("opener") or "").strip()
        a = g.get("answer") or {}
        if not opener or not a.get("country") or not a.get("name"):
            skipped.append((g.get("id"), "no_opener_or_answer"))
            continue
        truth = {
            "country": a["country"],
            "region": a.get("region") or "(none: this game has no region rung; mark region_correct false)",
            "town": a["name"],
        }
        cells.append(Cell(g.get("id"), a["name"], None, opener, truth))
    if limit is not None:
        cells = cells[:limit]
    return cells, skipped, os.path.basename(os.path.dirname(os.path.normpath(games_dir)))
