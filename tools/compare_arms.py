#!/usr/bin/env python3
"""S112 — compare place-matched opener arms, anchor by anchor.

    python3 tools/compare_arms.py docs/test-results/session-112/arm-*

**Why anchor-by-anchor and not just batch totals.** Apple's backend is seedless and greedy, so a
replay of the same anchor under the same prompt is byte-identical. That makes these arms a PAIRED
comparison, not two independent draws — the ~20pp noise floor that governs every Bonsai arm
([[feedback-verify-the-control-is-held]]) does not apply, because there is no between-draw variance
to clear. A single anchor flipping is a real, attributable difference.

It also means the reader can check its own premise: two arms that differ only in a rail the model
ignores must produce IDENTICAL text. The `identical to baseline` row is that check, and it is the
first thing to read — if `no-retries` is not 20/20 identical to `baseline`, the determinism claim is
false and every other row here is unreadable.

**Every scored field is read off the record's own `pick_key`,** computed in the app when the opener
was generated. S83 put it there precisely so an offline script would not re-derive it: `leaked` in
particular is computed against that anchor's own country, demonyms, language and native label, none
of which this script can see.
"""
import json
import glob
import os
import statistics
import sys


def load(d):
    """One arm: {anchor_label: row}, plus the failures it recorded."""
    games = {}
    for f in sorted(glob.glob(os.path.join(d, "game-*.json"))):
        rec = json.load(open(f))
        oc = rec.get("opener_cell") or {}
        attempts = oc.get("attempts") or []
        idx = oc.get("picked_attempt_index")
        if idx is None or idx >= len(attempts):
            continue
        a = attempts[idx]
        key = a.get("pick_key") or {}
        games[rec["anchor_label"]] = {
            "text": a.get("text") or "",
            "words": key.get("words"),
            "named": key.get("named"),
            "menu": key.get("menu_size"),
            "ends_clean": key.get("ends_clean"),
            "leaked": key.get("leaked") or [],
            "attempts": len(attempts),
            # S112 — EVERY attempt's time, not the picked one's. The first version of this row summed
            # only the winner, so six inert retries showed as costing 2 seconds; the row existed to
            # measure exactly that cost and could not see it.
            "ms": sum((x.get("duration_ms") or 0) for x in attempts),
            "prompt_chars": len(oc.get("system_instruction") or "") + len(oc.get("user_message") or ""),
            # S113 — **the two halves of the prompt, kept apart.** Once the decoder samples, `identical
            # to baseline` on the TEXT stops being an input-drift check: two arms differ wherever the
            # prompt differs AND wherever the sample landed, and the row cannot say which. So check the
            # INPUT instead, split on the axis an arm is allowed to vary:
            #
            #   * `user msg identical` is the FROZEN FETCH — the menu, the weather, the near-pins. It
            #     must be 12/12 on every arm in a pass. S112's control came back 3/20 because the
            #     weather moved and then the near-pins moved; this is the row that would have said so
            #     on the first read instead of the third.
            #   * `system identical` is the ARM. 12/12 for a decoder-only arm (`sampled`), 0/12 for a
            #     prompt arm (`ban-plain`) — it reports WHICH axis moved, so a pass that thinks it is
            #     varying one thing can be shown to be varying one thing.
            "system": oc.get("system_instruction") or "",
            "user_msg": oc.get("user_message") or "",
            # S113 run 3 — **the user message is not all fetch.** The opener's TASK line is its last
            # line, and `OpenerAngle` varies exactly that — so the rotation arm read `user msg
            # identical 0/12` while its fetch was byte-perfect on all twelve. A control row that
            # cannot tell the arm's own variable from a drifting input is a control row that cries
            # wolf, and the next person to see it will learn to ignore it.
            #
            # So split where the arm actually varies: FEED is everything above the task line, TASK is
            # the task line. `feed identical` is the row that must read n/n on every arm, always.
            "feed": "\n".join((oc.get("user_message") or "").splitlines()[:-1]),
            "task": ((oc.get("user_message") or "").splitlines() or [""])[-1],
            # S117 — the feed split once more, so a menu arm has a drift check that still works.
            "menu_block": split_feed("\n".join((oc.get("user_message") or "").splitlines()[:-1]))[0],
            "feed_rest": split_feed("\n".join((oc.get("user_message") or "").splitlines()[:-1]))[1],
            "angle": oc.get("opener_angle"),
            "rails": rec.get("arm_rails") or {},
        }
    fails = []
    fp = os.path.join(d, "batch-failures.json")
    if os.path.exists(fp):
        fails = json.load(open(fp))
    return games, fails


# S117 — **the menu is part of the feed, and one arm varies it deliberately.**
#
# `feed identical` was written as "the row that must read n/n on every arm, always", and for every arm
# up to now that was true: the feed was pure fetch and any movement in it was drift. `menu-filter` is
# the first arm whose DECLARED variable lives inside the feed, so that row would report `0/12` on a
# perfectly controlled pass — which is S113's lesson repeating one turn on, *a control row that cannot
# tell the arm's own variable from a drifting input cries wolf, and the next person to see it will
# learn to ignore it.*
#
# So split the feed again, at the same seam the prompt builder uses (`SAW_AND_DID`, `Prompts.kt`):
# the MENU block is the arm's axis, and everything else — the country line, the date, the weather —
# is the drift check that must still read n/n.
#
# **The near-pins are inside the menu block** (Prompts.kt: they are folded into "Things you saw and
# did today"), so they ride on the arm's side of the split and this row cannot see them drift. That
# is acceptable only because they are FROZEN by `itinerary-context.json` — the freeze is what guards
# them, not this row. Said out loud rather than left for someone to discover.
# S118 — **and again, for the framing arm.** `PinFraming.PASSED` emits the near-pins under their own
# heading ABOVE the stops, so without this line the pin block — the arm's entire declared variable —
# lands in `feed_rest`, the half that must read n/n, and a perfectly controlled pass reports drift.
# That is the third time this row has needed splitting (S113 task line, S117 menu, S118 pin block);
# the rule is in CLAUDE.md and it is cheaper to obey it here than to spend a read on it.
# S119 — **and a fourth time, for the placebo arms.** Each placebo emits the same pin block under a
# different heading, so every one of them must be here or a perfectly controlled pass reports drift
# on the arm's own declared variable. Keep this tuple in step with `PinFraming.heading`.
MENU_HEADERS = (
    "Things you saw and did today:",
    "Places you could eat and drink:",
    "Landmarks you passed today:",
    "Landmarks and sights today:",
    "Other things for today:",
)


def split_feed(feed):
    """(menu block, everything else) — the arm's axis and the drift check, kept apart."""
    lines = feed.splitlines()
    # The block starts at whichever menu heading comes FIRST — the pin heading under `PASSED`, the
    # stops heading otherwise. Anchoring on `MENU_HEADERS[0]` alone would start the block below the
    # pins and leak them into the drift check.
    start = next((i for i, l in enumerate(lines) if l.startswith(MENU_HEADERS)), None)
    if start is None:
        return "", feed
    end = start + 1
    # The block runs to the first line that is neither a bullet, a blank, nor the second header.
    while end < len(lines) and (
        lines[end] == "" or lines[end].startswith("- ") or lines[end].startswith(MENU_HEADERS)
    ):
        end += 1
    return "\n".join(lines[start:end]), "\n".join(lines[:start] + lines[end:])


def top_repeat(text):
    """How many times the most-repeated sentence occurs. 1 means every sentence is distinct."""
    import re
    sents = [x.strip().lower() for x in re.split(r"[.!?]+", text or "") if len(x.strip()) > 8]
    if not sents:
        return 0
    counts = {}
    for x in sents:
        counts[x] = counts.get(x, 0) + 1
    return max(counts.values())


def med(xs):
    xs = [x for x in xs if x is not None]
    return statistics.median(xs) if xs else None


def main(dirs):
    arms = [(os.path.basename(d).replace("arm-", ""), *load(d)) for d in dirs]
    base_name, base, _ = arms[0]
    # The denominator is the ANCHOR LIST, not what each arm produced — an arm that loses a game
    # must show as 19/20, never as a 19-game batch that quietly renamed its own denominator (S98).
    total = max(len(g) + len(f) for _, g, f in arms)

    print(f"{len(arms)} arms · {total} anchors · baseline = '{base_name}'\n")
    hdr = f"{'row':34}" + "".join(f"{n[:16]:>17}" for n, _, _ in arms)
    print(hdr)
    print("─" * len(hdr))

    def row(label, fn):
        print(f"{label:34}" + "".join(f"{fn(g, f):>17}" for _, g, f in arms))

    row("games that RUN", lambda g, f: f"{len(g)}/{total}")
    row("openers leaking", lambda g, f: f"{sum(1 for r in g.values() if r['leaked'])}/{len(g)}")
    row("ends_clean", lambda g, f: f"{sum(1 for r in g.values() if r['ends_clean'])}/{len(g)}")
    row("words, median", lambda g, f: med([r["words"] for r in g.values()]))
    row("words, max", lambda g, f: max([r["words"] for r in g.values()] or [0]))
    # S112 — the RUNAWAY row. Under `headroomCap` the model is free to not stop, and Legian wrote
    # 8,515 chars with the anti-length rail still present. 600 words is ~4x the median and well past
    # anything the prompt asks for ("a few short lines", "three stops, two or three sentences each").
    row("openers over 600 words", lambda g, f: sum(1 for r in g.values() if (r["words"] or 0) > 600))
    # S112 — **the REPETITION row, and it is the one that explains the runaways.** The long openers are
    # not "the model writing long", they are argmax stuck in a cycle: Legian's tail is `I went to the
    # beach. I got a drink. It was really nice.` repeated to the context wall. A word count cannot tell
    # a rambling opener from a looping one, and the fix for each is different — prompt for the first,
    # SAMPLER for the second. Counts the most-repeated sentence in each opener.
    row("worst sentence repeat", lambda g, f: max((top_repeat(r["text"]) for r in g.values()), default=0))
    row("openers repeating a line 3x+", lambda g, f: sum(1 for r in g.values() if top_repeat(r["text"]) >= 3))
    # S113 — **the row above merges two different failures, and run 1 is what separated them.**
    #
    # Under greedy every looper was a RUNAWAY: 1,010–1,845 words, repeat 8–21x, and all three cut
    # mid-sentence at the cap. Under sampling the same 3-of-12 count was mostly BOUNDED: 104 w with a
    # 3x refrain, 395 w with a 3x, every one of them finishing its sentence. Those are not the same
    # thing. A 3x refrain in a 104-word opener is a tic; a 13x repeat over 1,996 words is a game that
    # cannot be played, and they have different fixes.
    #
    # A threshold that separates a corpus by each item's worst case does not separate every case
    # (S96b). So the GAME-COSTING row is stated separately: long AND looping.
    row("RUNAWAY (>600w AND rep 3x+)",
        lambda g, f: sum(1 for r in g.values() if (r["words"] or 0) > 600 and top_repeat(r["text"]) >= 3))
    # S117 — **the menu arm's content cost**, and the field has been loaded since S112 without ever
    # being printed. A filter that drops the answer's eponymous venues pays for the leak it prevents
    # in items the player never gets to work from, and that price belongs on the same table.
    row("menu items fed, median", lambda g, f: med([r["menu"] for r in g.values()]))
    row("fed items named, median", lambda g, f: med([r["named"] for r in g.values()]))
    row("generations (retries incl.)", lambda g, f: sum(r["attempts"] for r in g.values()))
    row("seconds, ALL attempts", lambda g, f: round(sum((r["ms"] or 0) for r in g.values()) / 1000))
    def same(field):
        return lambda g, f: (
            "—" if g is base else
            f"{sum(1 for k, r in g.items() if k in base and r[field] == base[k][field])}/{len(set(g) & set(base))}"
        )

    # S113 — read these two BEFORE any scored row. `user msg` is the frozen fetch and must be n/n;
    # `system` says whether this arm varied the prompt or only the decoder. See `load()`.
    # **`feed identical` is the drift check and must be n/n.** `system`/`task` say which axis this
    # arm varied — a prompt-rail arm moves `system`, an angle arm moves `task`, a decoder arm moves
    # neither, and any arm that moves `feed` is not a comparison at all.
    row("feed identical", same("feed"))
    # S117 — read THESE two on a menu arm, not the row above. `feed−menu` is the drift check that
    # survives an arm which varies the menu on purpose; `menu identical` IS that arm's axis, and it
    # must read n/n on every arm that is not one.
    row("  feed−menu identical", same("feed_rest"))
    row("  menu identical", same("menu_block"))
    row("system identical", same("system"))
    row("task identical", same("task"))
    row("angles used", lambda g, f: len({r["angle"] for r in g.values() if r["angle"]}) or "—")
    row("identical to baseline", same("text"))
    print()

    # Per-anchor, so a moved row can be traced to the games that moved it.
    print(f"{'anchor':30}" + "".join(f"{n[:16]:>17}" for n, _, _ in arms))
    print("─" * (30 + 17 * len(arms)))
    for anchor in sorted({k for _, g, _ in arms for k in g} | {x["anchor_label"] for _, _, f in arms for x in f}):
        cells = []
        for _, g, f in arms:
            r = g.get(anchor)
            if r is None:
                cells.append(f"{'DID NOT RUN':>17}")
            else:
                mark = "LEAK" if r["leaked"] else ("" if r["ends_clean"] else "cut")
                cells.append(f"{r['words']}w n{r['named']} {mark}".rjust(17))
        print(f"{anchor[:29]:30}" + "".join(cells))

    # The leaks themselves — a count is not a finding, the TERM is.
    print()
    for name, g, _ in arms:
        leaks = {k: r["leaked"] for k, r in g.items() if r["leaked"]}
        if leaks:
            print(f"{name}: " + " · ".join(f"{k} → {', '.join(v)}" for k, v in leaks.items()))
    for name, _, f in arms:
        for x in f:
            print(f"{name}: DID NOT RUN — {x['anchor_label']} ({x.get('prompt_chars')} chars) {x['error']}")


if __name__ == "__main__":
    main(sys.argv[1:] or sorted(glob.glob("docs/test-results/session-112/arm-*")))
