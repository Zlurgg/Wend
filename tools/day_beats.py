#!/usr/bin/env python3
"""S165 — the planned-day trial's two untouched columns: HOW IT WENT and REACTIONS, per opener sentence.

    python3 tools/day_beats.py --validate
    python3 tools/day_beats.py docs/test-results/session-16[34]/*/*/ [--show]

Each DIR holds `game-*.json` records (one arm); the PICKED attempt's raw text is read, split into sentences.
Each sentence gets zero or more labels:

  * **went**     — the day as it unfolded: a wait, a queue, a crowd, something closed / full / sold out, a change
                   of plan, a detour, getting lost, something taking longer (or shorter) than expected, arriving
                   late / early / just in time, having to do X, turning back BECAUSE of something.
  * **reaction** — what surprised, pleased, annoyed or disappointed Pip: an evaluative verb or adjective with Pip
                   (or "it") as the reacting party — glad, surprised, didn't expect, worth it, annoyed, loved,
                   wished, favourite, better than ...
  * **why**      — reported BESIDE reaction, never inside it: a reaction sentence that also carries a reason or a
                   consequence (because / since / so I / which meant / until / instead / but). The kickoff's target
                   (*"the queue was an hour, so I walked up and was glad"*) is went + reaction + why.
  * **mood**     — the mush side, counted so an arm cannot buy `reaction` with it: a generic feeling with no object
                   — "felt at peace", "felt calm", "a sense of quiet", "felt alive". Sensation ("felt the cold on
                   my face") is NOT mood and NOT reaction: it is weather, and every arm already has it.

  * **stock**    — the stock causality and close the blind read found in the plan arms: "drawn by", "pulled me in",
                   "I stayed because", "the weight of the day", "that was enough". Mush that LOOKS like how-it-went.

Per arm: openers with >=1 went / reaction / why / mood sentence, and sentence totals.

WHAT IT MISSES (read before quoting a row):
- VALIDATED against a blind full read of S163+S164's 180 openers (S165): `went` caught 2 of the reader's 9 clear
  events (missed: "because the trail vanished", "arrived just as the concert ended", "left because the chill
  deepened", "the children had pointed the way") — a FLOOR at ~1/4 recall; `reaction` caught both clear ones (one
  sentence, twice). The primary row of any arm is therefore the READ; this counter only steers and catches tics.
- It is a lexicon, so it is a FLOOR for went/reaction: "the cable car line snaked round the block" has no cue
  word. And it is a CEILING-risk for invention: it cannot tell a fed event (a description saying "often
  queues") from an invented one. The invention row is a separate, human read against the fed bullets.
- "had to" / "instead" / "but" fire on narration that is not a change of plan ("the path had to be climbed").
- `reaction` cannot tell content from register: "I was glad of the coffee" is a reaction AND warm-diarist voice.
  The read decides which; the counter only says the shape is present.
- Sentence split is on . ! ? followed by space/newline; em-dash heading lines (`Name — ...`) stay one sentence.
"""
import argparse
import glob
import json
import os
import re
import sys

# S165 corpus read: the model's tics are NOT events, so they are excluded from the cues — objects "waiting" (the ferry
# waited, the Mojito waiting), "the day folded shut / closed", "crowd" as scenery, "late" as an era or an hour of light,
# and "just before" as plain sequence. A bare `crowd` is therefore not counted; `crowded` / `packed` are.
WENT = re.compile(
    r"\b(?:queue[sd]?|queuing|queueing|(?:the )?line (?:was|stretched|snaked|ran)|(?:I|we) (?:had )?waited|(?:I|we) (?:was |were )?waiting for"
    r"|waited (?:for|an?|over|nearly|almost)|a (?:long )?wait\b"
    r"|crowded|packed|heaving|too busy|so busy|was busy|were busy"
    r"|(?<!day )(?:was|were|had) (?:already )?(?:closed|shut|locked)|closed (?:for|on|until|today)|sold out|fully booked"
    r"|no (?:tables?|seats?|room) left|was full|were full"
    r"|took (?:longer|less time|ages|forever|an hour|half an hour|twice as long)|longer than|quicker than|faster than"
    r"|by the time I|too late|too early|just in time|missed (?:the|my)|ran out|run out"
    r"|had to|instead|changed (?:my )?(?:plan|mind)|gave up|detour|got lost|lost my way|wrong turn"
    r"|line (?:was )?(?:slow|long|thinned)|(?:didn['’]t|did not) go in"
    r"|couldn['’]?t|could not|wasn['’]t open|not open|didn['’]t open|cancell?ed|delayed|(?:was|ran|running|arrived) late)\b",
    re.I,
)
REACTION = re.compile(
    r"\b(?:glad|pleased|delighted|happy that|happy to|thrilled|relieved|grateful|thankful"
    r"|surpris(?:ed|ing|ingly|e)|didn['’]t expect|did not expect|hadn['’]t expected|expected|unexpected(?:ly)?"
    r"|couldn['’]t believe|amazed|astonish(?:ed|ing)|impressed|struck me|caught me off guard"
    r"|annoy(?:ed|ing)|irritat(?:ed|ing)|frustrat(?:ed|ing)|disappoint(?:ed|ing)|let down|fed up|regret(?:ted)?"
    r"|wish(?:ed)? I|sorry (?:I|to|that)|shame|pity"
    r"|loved|liked|enjoyed|hated|favourite|favorite|best (?:part|thing|bit)|worst (?:part|thing|bit)"
    r"|worth (?:it|the|every)|better than|worse than|not what I|more than I|less than I"
    r"|I laughed|I grinned|I smiled at|made me (?:laugh|smile|stop|wish|want|glad))\b",
    re.I,
)
WHY = re.compile(r"\b(?:because|since|so I|so we|which meant|meaning|until|instead|but|though|although|after all)\b", re.I)
MOOD = re.compile(
    r"\b(?:felt|feel|feeling)\s+(?:so\s+|very\s+|quite\s+|a\s+(?:little|bit)\s+)?"
    r"(?:at peace|peaceful|calm|alive|content|free|small|whole|grounded|present|serene|still|light|lighter|centred|centered"
    r"|connected|nostalgic|reflective|grateful|happy|joyful|at home|at ease|alone)\b"
    r"|\b(?:a|the) (?:sense|feeling) of (?:peace|calm|quiet|wonder|awe|stillness|belonging|freedom|serenity|nostalgia)\b",
    re.I,
)
# S165 blind read: the plan arms' stock causality and the stock close, counted as mush beside `mood` — an arm asked for
# "how it went" can buy `went` with "I stayed because the warmth pulled me in", which is no event.
STOCK = re.compile(r"\bdrawn by\b|\bpulled me (?:in|forward|toward)|\bweight of the day\b|\bthat was enough\b"
                   r"|\bI stayed because\b|\bthe day had given me\b", re.I)
SPLIT = re.compile(r"(?<=[.!?])[\"'’”)]*\s+|\n+")


def sentences(text):
    t = re.sub(r"[*_#]", "", text)
    return [s.strip() for s in SPLIT.split(t) if s and s.strip() and len(s.strip()) > 2]


def label(s):
    out = set()
    if WENT.search(s):
        out.add("went")
    if REACTION.search(s):
        out.add("reaction")
        if WHY.search(s):
            out.add("why")
    if MOOD.search(s):
        out.add("mood")
    if STOCK.search(s):
        out.add("stock")
    return out


def opener_text(g):
    c = g.get("opener_cell") or {}
    i = c.get("picked_attempt_index")
    if i is None or not c.get("attempts"):
        return None
    return c["attempts"][i].get("text")


# Planted sentences: (sentence, expected label set). Written BEFORE the counter was run on the corpus.
PLANTED = [
    ("The queue for the cable car was an hour, so I walked up and was glad.", {"went", "reaction", "why"}),
    ("The museum was closed on Mondays, so I sat by the harbour instead.", {"went"}),
    ("I waited forty minutes for a table at the noodle bar.", {"went"}),
    ("The market was packed by ten and I gave up on the cheese stall.", {"went"}),
    ("It took longer than I thought to climb to the fort.", {"went"}),
    ("I got there just in time for the last ferry.", {"went"}),
    ("I had not expected the cathedral to be so plain inside.", {"reaction"}),
    ("I didn't expect the cathedral to be so plain inside.", {"reaction"}),
    ("The view from the top was worth every step.", {"reaction"}),
    ("I was annoyed that the gallery's top floor was roped off.", {"reaction"}),
    ("The best part was the man selling roasted chestnuts by the gate.", {"reaction"}),
    ("I loved the tiled stairs, though my knees did not.", {"reaction", "why"}),
    ("I wished I had brought a coat.", {"reaction"}),
    ("I felt at peace by the water.", {"mood"}),
    ("A sense of calm settled over me.", {"mood"}),
    ("There was a sense of calm in the cloister.", {"mood"}),
    ("I felt the cold on my face as I climbed the path.", set()),
    ("The wind was sharp against my skin.", set()),
    ("I walked past the old mill and on to the river.", set()),
    ("The fountain's pink granite basin caught the dim light.", set()),
    ("I stopped at the café and drank a coffee.", set()),
    ("The tide pulled back, revealing the road only at low water.", set()),
    # Negatives taken FROM the S163/S164 corpus after the first pass over-fired (the second direction, on real text):
    ("Then I turned back, the metro waiting, and I took it home, the city fading behind the glass.", set()),
    ("I left the church as the day folded shut.", set()),
    ("Then I turned toward the Small Farmer's Market in Zalakaros, the crowd moving slow, the light dimming.", set()),
    ("The damp sand beneath my boots carried the weight of the late 12th-century bricks rising above the mist.", set()),
    ("I moved on toward the Glyptothek, drawn by the sight of the sculptures lit by late afternoon light.", {"stock"}),
    ("Then the path shifted, worn by boots, leading past the fence where a child laughed near the goats.", set()),
    ("I stood there, listening to the water, and the cold returned as the day closed.", set()),
    ("The pavement glistened, and I knew the day had closed.", set()),
    ("The gallery was closed, so I walked on to the pier.", {"went"}),
    ("I stayed because the warmth of the drink pulled me in.", {"stock"}),
    ("The weight of the day settled in my bones.", {"stock"}),
    ("The check-out line slow despite the quiet.", {"went"}),
    # Positives taken FROM the corpus (what the good ones already look like):
    ("I passed the shore, the tide pulling back, and saw the boats waiting—I had to go back to eat.", {"went"}),
    ("The green grass there surprised me—so alive in the dry stretch.", {"reaction"}),
    ("I watched the river and thought the rain had soaked deeper than I expected.", {"reaction"}),
]


def validate():
    bad = 0
    for s, want in PLANTED:
        got = label(s)
        mark = "ok " if got == want else "BAD"
        if got != want:
            bad += 1
        print(f"{mark} {sorted(got)!s:32} want {sorted(want)!s:32} {s}")
    print(f"\n{len(PLANTED) - bad}/{len(PLANTED)} planted sentences labelled as written")
    return bad


def run(dirs, show):
    for d in dirs:
        files = sorted(glob.glob(os.path.join(d, "game-*.json")))
        n = 0
        op = {k: 0 for k in ("went", "reaction", "why", "mood", "stock")}
        sent = {k: 0 for k in op}
        nsent = 0
        hits = []
        for f in files:
            g = json.load(open(f))
            t = opener_text(g)
            if not t:
                continue
            n += 1
            seen = set()
            for s in sentences(t):
                nsent += 1
                lab = label(s)
                for k in lab:
                    sent[k] += 1
                seen |= lab
                if lab:
                    hits.append((g.get("anchor_label"), sorted(lab), s))
            for k in seen:
                op[k] += 1
        name = os.path.normpath(d).split(os.sep)[-2:]
        print(f"{'/'.join(name):28} n={n:2} sentences={nsent:3}  " +
              "  ".join(f"{k} {op[k]:2} ({sent[k]})" for k in op))
        if show:
            for a, lab, s in hits:
                print(f"    [{','.join(lab)}] {a}: {s}")
            print()


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("dirs", nargs="*")
    ap.add_argument("--show", action="store_true")
    ap.add_argument("--validate", action="store_true")
    a = ap.parse_args()
    if a.validate:
        sys.exit(1 if validate() else 0)
    run(a.dirs, a.show)
