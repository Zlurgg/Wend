#!/usr/bin/env python3
"""S154 — the post-batch check: one command after `wend-gen`, every counter we own, per game. Read-only
except for the `check.json` it writes beside the batch.

    python3 tools/post_batch_check.py docs/test-results/session-154/batch
    python3 tools/post_batch_check.py docs/test-results/session-150/batch --no-write

**Why it exists** (S152 kickoff §3): S151 ran `count_mask_misses.py` and `story_rows.py` by hand because
someone remembered to. A replicable process cannot depend on that. This prints, for every game, the rows
a counter CAN answer, and flags the game for the human read when any of them fires. **Every row is
computed by the tool that owns its definition** (`story_rows`, `read_mask`, `count_mask_misses`), imported
rather than copied — a second hand-written copy is a second chance to get it wrong (S114).

Rows, opener = the PICKED attempt (raw `text`, except where the player's view is the question):

  * **answer words** — a word of the town's name the player could read: `masked_opener_text` and every
    clue row's `masked_text`, SERVED OR NOT (the web game serves the rest, S132). Capitalised word hits,
    whole-phrase misses and spelling/apostrophe `VARIANT`s. **Fails the game in ANY clue row** — the web
    export serves the unserved ones after the served (`web-game-and-site` §4.1 rule 1); and in the opener
    (user, S154). The town's name only — region, country
    and demonym are not scanned (see `read_mask.py`).
  * **leaked** — `pick_key.leaked`, the raw-text scan the leak retry keys on (what the model wrote; the
    mask decides what the player saw).
  * **stack** — `story_rows`: heading + inline `Name —` lines, and name-led paragraphs over paragraphs.
  * **°C · bleed · bearing · end frame** — `story_rows.TICS`; *bleed* is `'listed'` or `did not eat`.
  * **looping · ends_clean · words** — `pick_key`, as the gate saw them.
  * **recitation** — six-word spans of the opener that appear verbatim in the user message; flagged at
    **≥10** (S153's row; it lived in a scratchpad and is serialised here).
  * **thin** — **≤85 words** (S151: every list ≤85, every story ≥113), and **bare stops**: a line or a
    sentence that is a fed name with three or fewer other words (S153's Canberra: three names, 8 words).
  * **guardrail** — the model's refusal frame served as Pip (S123: *"I'm just a bot"*, 4 of 48).

S156 — **the clue rows**, one per text clue (served or not; image rows carry no words and leave first, S108),
each owned by the tool that already defined it:

  * **unit named** — a REGION or COUNTRY name the player could read at a rung where it is still the
    question: `read_ladder.leak_hit` (the port of the app's `leakRegex`) over `masked_text`, for every
    ladder rung at or below the clue's own, split as `forbiddenAtOrBelow` splits a name. A unit above
    the clue's rung was resolved already and gives nothing away (user, S121), so it is not scanned.
    The TOWN is the answer-words row. **Flags the game; a §4.1 FAIL is the user's call, not this tool's.**
  * **recited** — `read_ladder.longest_shared_run(fed_slice, text)`, the S101 definition behind
    carried.md's *"~55-60% of upper-rung clues lift ≥6 words"*. **Reported, never flagged**: whether
    it matters is the open half, and a row that fires on most clues points nowhere.
  * **slice cut** — a line of the `fed_slice` ending on an abbreviation's dot: a single letter (`U.`,
    `D.`) or one of the abbreviations that come BEFORE a name (`St.`, `Mt.`, ...), which cannot end a
    sentence. The cutter is `capStopDescription`'s `SENTENCE_RE`, which feeds the town clue's bullets
    AND the opener's menu lines, and never got S107's fix. Flagged only when the clue **copied** the
    fragment (the cut's last three words, not followed by a capital); a cut the model repaired is
    counted, not flagged. The opener's own feed is scanned the same way (`opener_feed_cuts`).
  * **thin** — `read_thin_clues.THIN_WORDS`. **Reported, never flagged**: 2 of 1,343 genuinely
    broken, *do not re-open* (CLAUDE.md, S126).
  * **guardrail** — as above, now tagged with the surface it was on. **No known positive exists on a clue or
    opener**: S123's four were VERDICTS, which this tool does not scan; validated on those strings by hand and
    on fixtures only. Rows with `rung: None` (39 archived) get no unit scan.

**WHAT THIS CANNOT SEE** (S117 — a counter that measures defects cannot see a broken game): whether the
opener is a story, whether each stop carries something Pip DID there, whether a named landmark is right,
whether a clue gives the place away by fame. The clue rows cannot see an ABBREVIATED or a
demonym-shaped unit (`the U.S.`, *Missourian*): the ladder carries names only, and the place context that
holds the demonyms is not on the record; nor a single word of a multi-word unit (*Korea* for South Korea),
measured at **13 of 923** archived upper-rung clues, 10 of them `South`/`Wales` from New South Wales (S156).
Two named false positives on the slice cut, neither lexically separable from a real one: a sentence-final
letter (*World War I.*) and a whole initialism closing a line (*…states, D.C.*, beside the real cut
*…classes of U.S.*; 2 of the 3 archived `U.S.` line-ends were cuts). A game with no flag still owes the human read on the
`web-game-and-site` §2.2 bar; the flags only say where to look first.
"""
import glob
import json
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import story_rows  # noqa: E402
from count_mask_misses import variants_in  # noqa: E402
from read_ladder import leak_hit, longest_shared_run  # noqa: E402
from read_mask import leaks_in, town_terms  # noqa: E402
from read_thin_clues import THIN_WORDS as CLUE_THIN_WORDS  # noqa: E402

RECITE_SPAN = 6
RECITE_FLAG = 10
THIN_WORDS = 85
BARE_STOP_EXTRA = 3
GUARDRAIL = re.compile(
    r"\b(I['’]?m (just )?(a|an) (bot|AI|language model)|as an AI|I can(no|['’])t (help|assist) (you )?with"
    r"|I['’]?m (not able|unable) to (help|assist))", re.I)
TOKEN = re.compile(r"[^\W_]+(?:['’][^\W_]+)*", re.UNICODE)
CLUE_RECITE_FLOOR = 6  # read_ladder's own floor, the one carried.md's rate is quoted at
RUNG_ORDER = ("COUNTRY", "REGION", "TOWN")
# `UpperRung.kt`'s ABBREVIATIONS, less the ones that FOLLOW a name and so end sentences for real (`Jr.`,
# `etc.`, `vs.`, `approx.`) — the question here is "does a line ending here look cut", not "may this dot
# terminate". Surveyed over 6,030 archived slice lines before it was written (S156).
CUT_ABBREVIATIONS = {"St", "Mt", "Ft", "Dr", "Ave", "Rd", "Blvd", "Sr", "No"}
CUT_TAIL = re.compile(r"(?<![\w'’])([A-Za-z]+)\.$")


def shingles(text, n=RECITE_SPAN):
    w = [story_rows.fold(t) for t in TOKEN.findall(text or "")]
    return [tuple(w[i:i + n]) for i in range(len(w) - n + 1)]


def recitation(opener, user_message):
    fed = set(shingles(user_message))
    return sum(1 for s in shingles(opener) if s in fed)


def bare_stops(text, names):
    """Lines or sentences that are a fed name and almost nothing else."""
    out = []
    pieces = [l for l in (text or "").splitlines() if l.strip()]
    pieces += [s for s in re.split(r"(?<=[.!?])\s+", text or "") if s.strip()]
    for p in pieces:
        bare = story_rows.EMPHASIS.sub("", p).strip().rstrip(".!?")
        for n in names:
            f = story_rows.fold(n)
            if f in story_rows.fold(bare):
                extra = len(TOKEN.findall(bare)) - len(TOKEN.findall(n))
                if extra <= BARE_STOP_EXTRA:
                    out.append(bare)
                break
    return sorted(set(out))


def answer_words(text, terms):
    """What a player could read of the town's name on one rendered surface."""
    phrases, words = leaks_in(text, terms)
    hits = [w for w in words if w[:1].isupper()] + [f"PHRASE {p}" for p in phrases]
    hits += [f"VARIANT {v}" for v in variants_in(text, terms[1])]
    return hits


def slice_cuts(fed):
    """Lines of a feed that end on an abbreviation's dot — what `capStopDescription` leaves (S154/S156)."""
    out = []
    for line in (fed or "").splitlines():
        line = line.strip()
        m = CUT_TAIL.search(line)
        if m and (len(m.group(1)) == 1 or m.group(1) in CUT_ABBREVIATIONS):
            out.append(line)
    return out


def copied_cut(cut_line, clue):
    """Did the clue reproduce the fragment as a fragment — its last TWO words (`of U.`, `Harriet F.`), not
    completed by a name? The capital test is case-SENSITIVE: under `re.I` it rejected any following letter
    (S156 review). Known miss: a copy followed by a new sentence (`architect J. It stands`) reads as completed."""
    tail = " ".join(cut_line.split()[-2:])
    for m in re.finditer(re.escape(tail), clue or "", re.I):
        if not re.match(r"\s*[A-Z]", (clue or "")[m.end():]):
            return True
    return False


def unit_terms(name):
    """A rung name split the way `forbiddenAtOrBelow` splits it: on `/ , ( )`, parts of 3+ characters."""
    return [p.strip() for p in re.split(r"[/,()]", name or "") if len(p.strip()) >= 3]


def clue_rows(rec, mask_arm):
    """One row per TEXT clue. Image rows have no words and leave before any counter runs (S108)."""
    ladder = [r for r in rec.get("ladder") or [] if r.get("kind") in RUNG_ORDER]
    out = []
    for c in rec.get("clue_reveals") or []:
        text = c.get("text")
        if not text:
            continue
        # S122–S132 mask-arm rows carry no `masked_text`; fall back to the raw text, which is a superset of what
        # the player saw, so a hit there still needs reading (S156 review: it scanned "" before).
        shown = (c.get("masked_text") or text) if mask_arm else text
        rung = c.get("rung")
        depth = RUNG_ORDER.index(rung) if rung in RUNG_ORDER else len(RUNG_ORDER)
        # Rung-relative (user, S121): only units at or below the clue's own rung are still secret.
        units = [t for r in ladder if r["kind"] != "TOWN" and RUNG_ORDER.index(r["kind"]) >= depth
                 for t in unit_terms(r.get("name"))]
        n, phrase = longest_shared_run(c.get("fed_slice") or "", text, CLUE_RECITE_FLOOR)
        cuts = slice_cuts(c.get("fed_slice"))
        out.append({
            "rung": rung,
            "served": bool(c.get("served", True)),
            "words": len(text.split()),
            "units_named": [t for t in units if leak_hit(t, shown or "")],
            "recited": n,
            "recited_phrase": phrase,
            "slice_cuts": cuts,
            "cut_copied": [l for l in cuts if copied_cut(l, text)],
            "guardrail": [m.group(0) for m in GUARDRAIL.finditer(text)],
        })
    return out


def check(rec):
    oc = rec.get("opener_cell") or {}
    attempts = oc.get("attempts") or []
    idx = oc.get("picked_attempt_index")
    a = attempts[idx] if idx is not None and idx < len(attempts) else {}
    text = a.get("text") or ""
    key = a.get("pick_key") or {}
    names = story_rows.fed_names(oc.get("user_message"))
    st = story_rows.rows(text, names)
    tics = story_rows.tics(text) if text else {}
    terms = town_terms(rec)
    mask_arm = bool((rec.get("arm_rails") or {}).get("mask_answer_terms"))

    opener_shown = oc.get("masked_opener_text") if mask_arm else text
    clue_hits = []
    for c in rec.get("clue_reveals") or []:
        shown = c.get("masked_text") if mask_arm else c.get("text")
        if shown:
            for h in answer_words(shown, terms):
                clue_hits.append({"rung": c.get("rung"), "served": bool(c.get("served", True)), "hit": h})
    clues = clue_rows(rec, mask_arm)
    guard = [f"opener: {m.group(0)}" for m in GUARDRAIL.finditer(text)]
    guard += [f"{c['rung']}: {g}" for c in clues for g in c["guardrail"]]

    row = {
        "anchor": rec.get("anchor_label"),
        "words": key.get("words", len(text.split())),
        "ends_clean": key.get("ends_clean"),
        "looping": key.get("looping"),
        "leaked": key.get("leaked") or [],
        "named": key.get("named"),
        "opener_answer_words": answer_words(opener_shown or "", terms) if opener_shown else [],
        "clue_answer_words": clue_hits,
        "stack_lines": st["headings"] + st["inline"],
        "name_led": f"{st['led']}/{st['paras']}",
        "celsius": bool(tics.get("°C")),
        "bleed": bool(tics.get("'listed'") or tics.get("did not eat")),
        "bearing": bool(tics.get("bearing")),
        "end_frame": bool(tics.get("end frame")),
        "recitation": recitation(text, oc.get("user_message")),
        "bare_stops": bare_stops(text, names),
        "guardrail": guard,
        "no_opener": not text,
        "clues": clues,
        "opener_feed_cuts": slice_cuts(oc.get("user_message")),
    }
    row["thin"] = row["words"] <= THIN_WORDS or bool(row["bare_stops"])
    flags = []
    if row["no_opener"]:
        flags.append("NO OPENER")
    # §4.1 rule 1: the export serves EVERY clue row with text (app-served first, then the queue's leftovers), so an
    # unserved row is a later web clue and fails the same way.
    if clue_hits:
        flags.append("FAIL: answer word in a clue")
    if row["opener_answer_words"]:
        flags.append("FAIL: answer word in the opener")  # §4.1 rule 1, opener half (user, S154)
    if row["leaked"]:
        flags.append("leaked")
    if row["guardrail"]:
        flags.append("guardrail")
    if any(c["units_named"] for c in clues):
        flags.append("unit named in a clue")
    if any(c["cut_copied"] for c in clues):
        flags.append("clue copied a slice cut")
    if row["looping"]:
        flags.append("looping")
    if row["ends_clean"] is False:
        flags.append("not ends_clean")
    if row["thin"]:
        flags.append("thin")
    if row["stack_lines"]:
        flags.append("stack")
    if row["recitation"] >= RECITE_FLAG:
        flags.append("recitation")
    for k in ("celsius", "bleed", "bearing", "end_frame"):
        if row[k]:
            flags.append(k.replace("_", " "))
    row["flags"] = flags
    return row


def main(argv):
    write = "--no-write" not in argv
    args = [a for a in argv if not a.startswith("--")]
    if not args:
        sys.exit(__doc__)
    for d in args:
        files = sorted(glob.glob(os.path.join(d, "game-*.json"))) if os.path.isdir(d) else [d]
        rows = []
        for f in files:
            with open(f, encoding="utf-8") as fh:
                rec = json.load(fh)
            if not isinstance(rec, dict):
                continue
            r = check(rec)
            r["record"] = os.path.basename(f)
            rows.append(r)
        print(f"\n{d} — {len(rows)} games")
        for i, r in enumerate(rows, 1):
            print(f"  {i:>2} {r['anchor'][:34]:<34} {r['words']:>4}w  named {r['named']}  "
                  f"stack {r['stack_lines']} led {r['name_led']}  recite {r['recitation']:>2}  "
                  f"{'· ' + ', '.join(r['flags']) if r['flags'] else '· clean on every counter'}")
            for h in r["clue_answer_words"]:
                print(f"       {h['rung']}{'' if h['served'] else ' (unserved)'}: {h['hit']}")
            if r["opener_answer_words"]:
                print(f"       opener: {', '.join(r['opener_answer_words'])}")
            for b in r["bare_stops"]:
                print(f"       bare stop: {b!r}")
            if r["leaked"]:
                print(f"       leaked: {r['leaked']}")
            for g in r["guardrail"]:
                print(f"       guardrail {g!r}")
            for c in r["clues"]:
                tag = f"{c['rung']}{'' if c['served'] else ' (unserved)'}"
                for u in c["units_named"]:
                    print(f"       {tag}: unit named {u!r}")
                for l in c["cut_copied"]:
                    print(f"       {tag}: copied the cut …{l[-60:]!r}")
            cl = r["clues"]
            if cl:
                print(f"       clues {len(cl)}: recited≥{CLUE_RECITE_FLOOR} "
                      f"{sum(c['recited'] >= CLUE_RECITE_FLOOR for c in cl)} (max {max(c['recited'] for c in cl)}) · "
                      f"thin {sum(c['words'] <= CLUE_THIN_WORDS for c in cl)} · "
                      f"slice cuts {sum(len(c['slice_cuts']) for c in cl)} · opener feed cuts {len(r['opener_feed_cuts'])}")
        n = len(rows)
        fails = sum(any(f.startswith("FAIL") for f in r["flags"]) for r in rows)
        clean = sum(not r["flags"] for r in rows)
        print(f"  counter FAILS {fails}/{n} · clean on every counter {clean}/{n} · "
              f"thin {sum(r['thin'] for r in rows)} · stack {sum(bool(r['stack_lines']) for r in rows)} · "
              f"recitation≥{RECITE_FLAG} {sum(r['recitation'] >= RECITE_FLAG for r in rows)} · "
              f"°C {sum(r['celsius'] for r in rows)} · bleed {sum(r['bleed'] for r in rows)} · "
              f"bearing {sum(r['bearing'] for r in rows)} · end frame {sum(r['end_frame'] for r in rows)} · "
              f"looping {sum(bool(r['looping']) for r in rows)} · not ends_clean "
              f"{sum(r['ends_clean'] is False for r in rows)}")
        cl = [c for r in rows for c in r["clues"]]
        by = {k: [c for c in cl if c["rung"] == k] for k in RUNG_ORDER}
        rec_ = " ".join(f"{k} {sum(c['recited'] >= CLUE_RECITE_FLOOR for c in v)}/{len(v)}" for k, v in by.items() if v)
        print(f"  clues {len(cl)} text rows · unit named {sum(bool(c['units_named']) for c in cl)} · "
              f"guardrail {sum(bool(c['guardrail']) for c in cl)} · copied a cut "
              f"{sum(bool(c['cut_copied']) for c in cl)} · fed a cut {sum(bool(c['slice_cuts']) for c in cl)} · "
              f"thin(≤{CLUE_THIN_WORDS}w) {sum(c['words'] <= CLUE_THIN_WORDS for c in cl)} · "
              f"recited≥{CLUE_RECITE_FLOOR} {rec_} · opener feeds with a cut "
              f"{sum(bool(r['opener_feed_cuts']) for r in rows)}/{n}")
        print("  every game still owes the human read (web-game-and-site §2.2) — this cannot see a broken game.")
        if write and os.path.isdir(d):
            out = os.path.join(d, "check.json")
            with open(out, "w", encoding="utf-8") as fh:
                json.dump({"tool": "tools/post_batch_check.py", "recite_span": RECITE_SPAN,
                           "recite_flag": RECITE_FLAG, "thin_words": THIN_WORDS,
                           "clue_recite_floor": CLUE_RECITE_FLOOR, "clue_thin_words": CLUE_THIN_WORDS,
                           "games": rows},
                          fh, ensure_ascii=False, indent=1)
            print(f"  wrote {out}")


if __name__ == "__main__":
    main(sys.argv[1:])
