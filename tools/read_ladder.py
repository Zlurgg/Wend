#!/usr/bin/env python3
"""Read a LADDER BATCH — the descent, not just the opener.

    python3 tools/read_ladder.py docs/test-results/session-94/<run>/game-sessions

Written S94, alongside `GameSession.runLadderBatch`. Every existing reader in this repo reads the
OPENER (`pick_key`, naming, words, `ends_clean`); nothing reads what happens after the first guess,
because until S94 nothing happened after the first guess. This reads the ladder:

  * the shape of the chains that got built (and whether the region rung appeared when it should),
  * where guesses were spent and what moved the player down,
  * how often reveal-and-advance fired vs a rung being earned,
  * whether the within-rung bands actually spread out below the country,
  * what the clue surface served — S97: the clue's TEXT, the pool it was drawn from, whether it
    named anything it was fed, and every clue that was attempted and not delivered,
  * S98: **the opener's own numbers**, and the clue's WAIT.

**S98 added the OPENER section, and it is not scope creep.** This session reserves the best-ranked
near-pins out of the opener's feed, which is a change to a surface S92 declared finished, so the
revert is pre-registered on the opener's naming and the viability gate's hit rate. Those two numbers
lived only in host-side opener readers, and a pre-registered check nobody can compute is not a check
— the S96b lesson, where the reader reported a clean result on data it could not read.

**The read it is FOR** is the S96 playtest question — *does the ladder read as progress, is the
tap-fest gone, is reveal-and-advance fair* — which is a question about the sequence a player
experiences, so the per-guess table is printed in order rather than only aggregated.

Prints; does not judge. [[feedback-good-clue-not-no-defects]] — the human read is the read.
"""
import json
import math
import pathlib
import re
import sys
from collections import Counter, defaultdict


def load(root: pathlib.Path):
    for f in sorted(root.rglob("game-*.json")):
        try:
            d = json.loads(f.read_text())
        except Exception as e:  # noqa: BLE001 - a half-written record should not kill the read
            print(f"  !! unreadable {f.name}: {e}")
            continue
        if isinstance(d, dict) and "guesses" in d:
            yield f, d


# ── S101: the fed slice, and the two things the S100 read had to find BY HAND ────────────────────
#
# `fed_slice` (S101) holds the clue's user message VERBATIM. Before it, `fed_items` carried only the
# article title, so *is it grounded* and *did it recite* were uncheckable offline and every S100
# finding needed the feed reproduced host-side from a cached article. These two functions are that
# reconstruction, done once, on disk, against the real input.

STOPWORDS = {"the", "a", "an", "and", "or", "of", "in", "on", "with", "is", "are", "was", "were",
             "to", "for", "by", "as", "that", "this", "it", "its", "at", "from", "has", "have"}

# Legitimate one- and two-letter words, so the stranded-fragment detector below does not flag
# ordinary English. Anything of that length NOT in here is a truncation suspect.
# `ha` is deliberately ABSENT: as an interjection it does not occur in encyclopedic place prose or
# in Pip's voice, and it is a live truncation (Morocco's Eat section ended `limited to the ha`,
# which the model welded into *"the ha Road sign"*). Its one honest use is HECTARES, which is always
# preceded by a digit -- excluded by the lookbehind on the pattern rather than by the word list.
# Two letters exactly. SINGLE letters are not matched at all: `°C`, `°F` and a lone initial fired on
# real feeds, and the one single-letter truncation seen (`Dupont C.`) is already excluded by the
# adjacent-period rule, so allowing them bought noise and no coverage.
SHORT_WORDS = {"am", "an", "as", "at", "ax", "be", "by", "do", "go", "he", "hi", "id", "if", "in",
               "is", "it", "me", "mr", "ms", "my", "no", "of", "oh", "ok", "on", "or", "ox", "pm",
               "so", "st", "to", "up", "us", "we", "ye", "yo",
               # units and the particles that carry through dish and place names untranslated --
               # general English/geography tokens, not tuning against one batch's places.
               "km", "mi", "ft", "sq", "eu", "uk", "un", "al", "da", "de", "di",
               "du", "el", "la", "le", "lo", "bc", "ad", "ce",
               # S103 -- three more of the same two classes, each seen firing on a healthy batch.
               # `kr` is a currency unit beside `km`/`mi`/`ft` (*"a badge for kr 70"*, Copenhagen);
               # `et` is the French/Latin conjunction inside a proper name (*"Rivières
               # Saint-Charles et du Berger"*, Quebec); `te` is the Maori article and the Dutch
               # preposition, which is two independent languages rather than one place (*"Te
               # Waka-a-Maui"*, *"Technische Hoogeschool te Bandoeng"*).
               "kr", "et", "te"}

# S103 -- three SHAPES that mean "not a truncation", found by reading the batches whose answers are
# already known rather than by testing the detector against itself.
#
# S102 reported *2 of 16 welds reached the player* and the truth was 0: Andorra's `II` is **World War
# II** and Fox Glacier's `th` is a **quoted phonetic** (*'words like "th" and "t"'*). Re-run over
# S99-S102 the same detector also flagged `KL` (*KL Sentral*), `Si` (*Wat Si Muang*) and `Te` (*Te
# Waka-a-Maui*) -- five false positives, none of them a cut.
#
# They are separable by shape, which is what keeps this a rule rather than a list of places:
#   * ALL-UPPERCASE is a Roman numeral or an initialism. Every observed truncation is lowercase
#     (`ha`) or Capitalised (`Pe`, `Te`); none is `II`-shaped.
#   * QUOTED is a token being MENTIONED, not used -- the one shape that says "this is a letter pair".
#   * CAPITALISED AND FOLLOWED BY A CAPITALISED WORD is a proper-name particle (*Te Waka*, *Si
#     Muang*). It deliberately does NOT match `the ha Road sign`, whose `ha` is lowercase, nor
#     `Langkawi and Pe,`, whose `Pe` is followed by a comma -- the two real cases this rule had to
#     survive, and the reason it keys on the token's own case as well as its neighbour's.
#
# All three EXCLUDE, so their failure mode is a missed weld rather than a false alarm. That is the
# right direction here: a detector that cries wolf on a healthy batch is the blind-instrument rule
# with its sign flipped (S99), and the two weld classes that matter most are already known not to be
# lexically detectable at all.
_FOLLOWING_CAP = re.compile(r"\s+[A-Z]")
_QUOTES = "\"'`‘’“”"


def longest_shared_run(fed: str, clue: str, floor: int = 6):
    """The longest run of consecutive words the clue lifted verbatim from its feed.

    S98b's moved target -- the clue RECITES its fed description -- measured rather than eyeballed.
    Short runs are unavoidable (a dish has one name); a long one is recitation. Returns (n, phrase).
    """
    if not fed or not clue:
        return 0, ""
    fw = [w for w in "".join(c.lower() if (c.isalnum() or c.isspace()) else " " for c in fed).split()]
    cw = [w for w in "".join(c.lower() if (c.isalnum() or c.isspace()) else " " for c in clue).split()]
    fed_runs = set()
    best, phrase = 0, ""
    # Index the feed's n-grams once, longest plausible run first.
    for n in range(min(len(cw), 40), floor - 1, -1):
        fed_runs = {" ".join(fw[i:i + n]) for i in range(len(fw) - n + 1)}
        for i in range(len(cw) - n + 1):
            cand = " ".join(cw[i:i + n])
            if cand in fed_runs:
                return n, cand
    return best, phrase


def leak_hit(term: str, text: str) -> bool:
    """Does [term] appear in [text] under the APP's OWN matching rule?

    A deliberate port of `LeakPolicy.leakRegex`, not an approximation of it: letter lookarounds
    rather than `\\b`, case-insensitive, plain containment for a non-Latin term. `\\b` cannot fire
    after a trailing `.`, so a word-boundary rail is blind to every dotted abbreviation -- which is
    how the off-repo `read_rungs.scan_terms` read *"D.C. was established"* as clean on a string the
    app's `detectLeak` flags (S101). **A harness must not be weaker than the thing it measures.**
    """
    if not term or not text:
        return False
    if any(ch.isalpha() and ord(ch) > 0x24F for ch in term):
        return term.lower() in text.lower()
    return re.search(r"(?<![^\W\d_])" + re.escape(term) + r"(?![^\W\d_])", text, re.I) is not None


def weld_suspects(text: str):
    """Fragments the caps or the name-strip welded into nouns -- the S100/S101 defect class.

    Three shapes, all measured: a lowercase word running straight into a Capitalised one
    (`brunchesAustralian`, which also carried a demonym THROUGH the name-strip); a stranded
    one-or-two-letter token mid-sentence (`the ha Road sign`, `Langkawi and Pe`, `Dupont C.`); and a
    section header welded to the sentence after it (`History. Until the Middle Ages`).
    """
    text = text or ""
    out = [m.group(0) for m in re.finditer(r"\b[a-z]{3,}[A-Z][a-z]+", text)]
    # A STRANDED short token -- what a mid-word cut leaves behind (`the ha`, `Langkawi and Pe`).
    # A token ADJACENT TO A PERIOD is excluded, which costs the `Dupont C.` shape and is the right
    # trade: without it `U.S.` and `D.C.` fire on every US feed, i.e. ~30% of games, and a detector
    # that cries wolf that often is worse than one with a known gap. Keyed on "1-2 characters and not a real word", because the first cut of this
    # keyed on the PRECEDING word and flagged `and a`, `to be`, `and an`, `and New` on the S101 pairs
    # -- ordinary English, four false positives in ten records. A detector that cries wolf on a
    # healthy batch is the blind-instrument rule with its sign flipped (S99).
    for m in re.finditer(r"(?<![\w'’.])(?<!\d\s)([A-Za-z]{2})(?![\w'’.])", text):
        tok = m.group(1)
        if tok.lower() in SHORT_WORDS:
            continue
        # The three S103 shapes. See [_FOLLOWING_CAP] above for what each one costs and why.
        if tok.isupper():
            continue
        before = text[m.start() - 1] if m.start() else ""
        after = text[m.end()] if m.end() < len(text) else ""
        if before and after and before in _QUOTES and after in _QUOTES:
            continue
        if tok[0].isupper() and _FOLLOWING_CAP.match(text, m.end()):
            continue
        out.append(tok)
    return out


# `cleanRungProse` turns `===History===` into `History. ` BY DESIGN (S100: a subheading becomes a
# sentence, not a run of equals), so a header token is residue rather than a defect on its own. It
# becomes one when the sentence after it is a truncated fragment -- Ein Gedi's `History. Until the
# Middle Ages.` came back as *"a Roman siege camp dating back until the Middle Ages"*. That pair is
# not lexically separable from the benign case, so this COUNTS the residue and does not judge it.
HEADER_RESIDUE = ("History", "Geography", "Understand", "Politics", "Etymology", "Economy",
                  "Culture", "Demographics", "Climate", "Talk", "Eat", "Respect")


# S103 — what an EXCISION leaves behind, which is a different defect from a weld: a weld is material
# we failed to cut, this is material we cut badly. Both shapes are `redactForbidden`'s own, and both
# were counted BY HAND for the S102 read, which is why the pre-registered *"must stay 0"* row could
# not be checked without re-reading sixteen feeds.
#
# `dangling` is S102's, fixed there (Utah's *"restaurant in ."* reached a player) and pre-registered
# to stay at zero. `possessive` is S103's, the only residue left in the post-rail batch: Fox Glacier's
# *"(the canoe of Māui). 's economic, social…"*, a sentence opening on a stranded `'s`.
#
# S107 added the two shapes below, and they are the reason this row stopped saying "none".
# `dangling punct` only fires where the excision left the SPACE behind (*"a restaurant in ."*).
# Where the whitespace collapsed with the noun, the scaffolding stands adjacent to its punctuation
# or its verb and nothing here could see it — so the row reported *"every excision closed up after
# itself"* on batches where 4-to-6 feeds in every ten carried one:
#
#     Cardiff   "Made up of four home countries, the comprises an area of 243,610 km²."
#     Groningen "The national language in the is (Nederlands)."
#     Taxila    "and English are the official languages of, serves as the lingua franca of."
#
# Both patterns were false-positive tested against four batches (S105/ladder, S106/ladder,
# S106/ladder-2, S107/verification — 176 feeds and clues) and BOTH lists are cut to what survived:
#
#   • `headless article` takes copulas, auxiliaries and verbs that are never also plural nouns.
#     Dropping *features/offers/covers/spans/borders/hosts/remains* is not fastidiousness — the
#     unrestricted list matched *"the remains of Mary Jemison’s grave"* and *"the remains of their
#     baths"*, i.e. it fired on clean prose twice.
#
#   • `stranded preposition` takes only *of*, *in* and *from*, and only ADJACENT to the punctuation
#     (no `\s*`), which is what keeps it disjoint from `dangling punct` rather than double-counting
#     the same excision. Admitting *to/by/between/around* cost four false positives on clean idiom
#     (*"few and far between,"*, *"festivals all around,"*, *"are accustomed to."*, *"which part of
#     the country you go to,"*). One known false positive survives — a phrasal verb closing a
#     sentence, *"watching the tide pull in."* (S105, Toms River) — and one true positive is
#     knowingly given up with *to*: *"the closer you get to. City Hall"*.
STRIP_RESIDUE = {
    "dangling punct": re.compile(r"\S\s+[.,;:!?]"),
    "orphan possessive": re.compile(r"(?<!\S)['’]s(?!\S)"),
    "headless article": re.compile(
        r"\b[Tt]he\s+(?:is|are|was|were|has|have|had|comprises|consists|contains|includes|became|remained)\b"),
    "stranded preposition": re.compile(r"\b(?:of|in|from)(?=[,.;])"),
}


def strip_residue(text: str):
    return [name for name, p in STRIP_RESIDUE.items() if p.search(text or "")]


def header_residue(text: str):
    return [m.group(1) for m in
            re.finditer(r"\b(%s)\.\s" % "|".join(HEADER_RESIDUE), text or "")]


# ── S107 — MISATTRIBUTION: a clue giving the UNIT a figure its slice gives to a place INSIDE it ──
#
# Toronto's country slice fed *"Iqaluit, the capital of Nunavut, ... the July average maximum is only
# 12 °C"* and the clue served *"The country has an average summer temperature of 12 °C"*. Every figure
# was fed, so RECITATION is happy; no forbidden term is written, so the leak scan is happy; nothing was
# invented, so the S107 figure grep is happy. **Three green rows on a false clue** — this is the audit
# column S105 asked for, the one that catches a defect pushing toward the expected answer.
#
# NARROWED TO THE NUMERIC SUBCLASS, after the first version failed both directions on known answers.
# Anchoring on a shared word run between clue and feed produced 10 false positives in 13 (demonyms,
# the frame line swallowed into sentence one, `the nation's` matching the unit test) and MISSED Toronto
# outright, because the model paraphrased and shared no 4-gram. The FIGURE survives paraphrase, so it
# is the key:
#
#     flag when  a clue sentence states a figure of the unit
#           and  the fed sentence carrying that figure OPENS on a proper noun
#           and  the clue no longer names that proper noun  (else the attribution was KEPT, not moved)
#
# Validated on known answers in both directions: it keeps St. Augustine/Miami (S106) and
# Toronto/Iqaluit (S107), and drops all nine false positives the wide version raised across the same
# three batches.
#
# BLIND TO, and stated so a zero is not read as clean:
#   * NON-NUMERIC misattribution — Briarcliff Manor's *"The area served as the nation's first capital"*
#     from *"and City served briefly as..."*. No figure, no sentence-initial subject. **2 of the 4
#     known sightings are this shape and stay a HUMAN READ.**
#   * a sub-place subject that is not first in its sentence.
# And the OPPORTUNITY denominator is printed because it is small — 1, 1 and 3 slices in the three
# batches above. A zero on a batch that offered nothing is unexercised, not passed.
MISATTR_UNIT = re.compile(r"\b[Tt]he\s+(?:country|nation|region|area|state|province|territory)\b(?!['’]s)")
MISATTR_SENT = re.compile(r"[^.!?]+[.!?]?")
MISATTR_NUM = re.compile(r"\d[\d,.]*")
MISATTR_LEAD = re.compile(r"^\s*([A-Z][a-z'’\-]+(?:\s+[A-Z][a-z'’\-]+)*)")
# Capitalised sentence openers that are not a place inside the unit. Every entry was raised as a
# false positive by the wide version on S106/S107 data, not guessed.
MISATTR_NOT_PLACE = {
    "Temperatures", "Summers", "Winters", "Rainfall", "Weather", "Climate", "Snow", "Human",
    "Settlement", "English", "French", "Spanish", "German", "Italian", "Dutch", "Danish", "Swedish",
    "Finnish", "Polish", "Hungarian", "Japanese", "Chinese", "Aboriginal", "Poles", "Danes", "Swedes",
    "Finns", "Germans", "Locals", "Made", "Located", "Known", "Being", "Founded", "Situated",
    "Archaeological", "Historical", "Traditional", "Modern", "Ancient", "Contemporary",
    "Despite", "Unlike", "Although", "Depending", "Perhaps", "However", "Also", "Most", "Every",
    "Some", "Three", "Many", "Almost", "Much", "Major", "Large", "Independence", "This", "They",
    "It", "The", "A", "In", "Using", "Never", "Then", "Even", "From", "When",
}


def _misattr_sentences(text):
    return [x.strip() for x in MISATTR_SENT.findall(text or "") if len(x.strip()) > 20]


def _misattr_lead(sent):
    m = MISATTR_LEAD.match(sent)
    if not m:
        return None
    return None if m.group(1).split()[0] in MISATTR_NOT_PLACE else m.group(1)


def misattribution(fed_slice: str, clue: str):
    """(offered, hits) — hits are (lead_name, figure, fed_sentence, clue_sentence)."""
    body = (fed_slice or "").split("Using only the details")[0]
    if ":" in body.split("\n")[0]:
        body = body.split(":", 1)[1]
    offers = [x for x in _misattr_sentences(body) if _misattr_lead(x) and MISATTR_NUM.search(x)]
    if not offers:
        return False, []
    hits = []
    for cs in _misattr_sentences(clue):
        if not MISATTR_UNIT.search(cs):
            continue
        for n in set(MISATTR_NUM.findall(cs)):
            for fs in offers:
                lead = _misattr_lead(fs) or ""
                if lead and lead.split()[0].lower() in cs.lower():
                    continue
                if n in MISATTR_NUM.findall(fs):
                    hits.append((lead, n, fs, cs))
                    break
    return True, hits


def bar(n, width=1):
    return "█" * max(0, int(n * width))


def main(root: pathlib.Path):
    recs = list(load(root))
    if not recs:
        print(f"no game records under {root}")
        return
    print(f"{len(recs)} games from {root}\n")

    outcomes = Counter()
    chain_shapes = Counter()
    guesses_per_game = []
    reveals = earned = exhausted = 0
    band_by_rung = defaultdict(Counter)
    voiced_by_rung = defaultdict(Counter)
    clue_rungs = Counter()
    # S97 — the clue surface's four states, kept apart on purpose. A clue SERVED, one attempted and
    # DROPPED (empty pool, or every attempt leaked), one that leaked and was served anyway (which
    # should never happen and is the loudest thing this reader can say), and a record that predates
    # the text field, where the honest answer is "unread".
    clues_served = []
    clue_recitations = []      # S101 — (anchor, rung, n_words, phrase)
    clue_welds = []            # S101 — (anchor, rung, [fragments])
    clue_rotations = []        # S101/S103 — (anchor, rung, unit, lead, window, fed_slice)
    clues_unsliced = []        # S101 — served upper-rung clues with no fed_slice on disk
    clue_headers = []          # S101 — (anchor, rung, [subheading tokens in the feed])
    clue_residue = []          # S103 — (anchor, rung, [shapes in feed], [shapes in clue])
    clue_misattr = []          # S107 — (anchor, rung, lead, figure, fed sent, clue sent)
    misattr_offered = 0        # S107 — slices that OFFERED the opportunity (the denominator)
    clue_typed = []            # S103 — (anchor, rung, [typed terms], [in feed], [in clue])
    clues_untyped = []         # S103 — upper-rung clues with no typed_forbidden on disk
    clue_picks = []            # S105 — (anchor, rung, index, name, default, parsed, offered)
    # ── S108 — THE UNIT IMAGE, AND THE REASON IT IS COUNTED SEPARATELY ───────────────────────────
    #
    # **Not one of the counters above can read an image.** Recitation, welds, header residue, strip
    # residue, misattribution, the leak scan, the word count and the grounding gate all take a STRING
    # and this channel has none — so an image row falling into the text path would do the two worst
    # things at once: report a clean pass on a channel it cannot see (the S96b blind-instrument rule)
    # AND drag the text channel's own denominators, because a 0-word clue that recited nothing would
    # be counted as a 0-word clue that recited nothing.
    #
    # So the row is branched out at the top of the loop, before `clue_rungs` and before anything
    # appends to `clues_served`. The text numbers stay comparable to S100-S107's
    # ([[feedback-verify-the-control-is-held]] — the denominator is the control), and the image gets
    # its own section with its own rows.
    unit_images = []           # S108 — (anchor, rung, unit, prop, file, qid, candidates, idx, served, sid)
    unit_image_rungs = Counter()
    # ── S109 — AND THE TOWN IMAGE DOES THE OPPOSITE, WHICH IS WHY IT IS A SECOND BRANCH ──────────
    #
    # The rule above is *an image row must leave the text path*. Applied to the town channel it would
    # be the S108 lesson producing the exact defect S109 was built to avoid: a town clue carries text
    # **and** a picture (`image-channel.md` §4, shape (a)), so branching on `image_url` alone would
    # drop a real clue's WORDS out of `clue_rungs`, `clues_served`, recitation, welds, residue and the
    # leak scan — the reader's own version of the projection bug, and just as silent.
    #
    # So the discriminator is the TEXT, not the image: image and no text is the unit channel and
    # leaves; image and text is the town channel, which prints its picture line and then **falls
    # through** to every text counter unchanged. `image_property` says the same thing independently
    # (P41/P94/P158 against P18) and the two must not disagree.
    town_images = []           # (anchor, item, source, named, file, qid, candidates, idx, served, sid, tapped)
    town_image_rows = 0        # town clues SERVED, image or not — the denominator for supply
    # S108 — (session_id, rung) for every rung that served a TEXT clue. Kept beside `clues_served`
    # rather than derived from it because that list is keyed on the anchor LABEL, and this batch drew
    # one anchor twice — so the placement join has to be on the game, not on the place.
    text_rung_keys = set()
    arms = Counter()           # S105 — which selection arm each game ran under

    clues_dropped = []
    # ── S127 — WHY A CLUE PRODUCED NOTHING USABLE, WHICH THE NOTE ALONE COULD NEVER SAY ──────────
    #
    # Until S127 a throw, an empty completion and a completion our own normaliser erased were the
    # same `null` at one `catch`, and every one of them wrote *"every attempt came back blank"* —
    # not a measured reason, the `else` of *did anything leak*. 36 of 898 Apple TOWN clues landed in
    # that bucket with no cause recoverable, so *is it the guardrail?* was unanswerable (S126).
    #
    # `attempt_outcomes` is the per-attempt log. **Null means the row cannot answer** — every record
    # written before S127, and a `pool empty` drop, which never reaches the generation loop — so it
    # is counted separately from a row that ran attempts, rather than folded in as a zero (the S95
    # rule about refusing to answer on unreadable data instead of reporting a clean "none").
    drop_outcomes = Counter()      # first-order: the multiset of outcomes across dropped rows
    drop_shapes = Counter()        # the ORDERED shape of one drop's attempts, e.g. LEAKED→RETURNED_EMPTY
    drop_throws = Counter()        # the throwable type+message — the row that says whether it is the guardrail
    drops_unlogged = 0             # dropped rows with no log on disk: pre-S127, or pool-empty
    drop_rungs_by_outcome = defaultdict(Counter)   # does the TOWN concentration survive the split?
    served_retry_shapes = Counter()  # what the DISCARDED attempt did on a clue that was served anyway
    clues_leaked = []
    clues_retried = []
    clues_unreadable = []
    # S100 — records from `runClueOnlyBatch`: upper-rung generations with no opener and no guessing.
    clue_only_games = []
    # S98 — the wait the PLAYER sat through, which is not the same number as what the clue cost.
    # `clues_unwaited` is the architecture's claim; `clues_unused` is its cost.
    clue_waits = []
    clues_pregenerated = 0
    pre_s98 = []
    clues_unused = []
    clues_untimed = []
    # S98 — an item fed to two clues in the same game. Zero BY CONSTRUCTION under the partition, so
    # anything here means the deal is wrong, not that the model repeated itself.
    clue_item_repeats = []
    # S99 — the same item fed to more than one clue that was DROPPED. Not a repeat the player saw; a
    # generation spent twice on material that failed twice.
    clue_items_burned = []
    # ── S98: the opener's own numbers, because the reserve changes its FEED ──────────────────────
    opener_named = []
    opener_pins_fed = []
    opener_pins_reserved = []
    opener_gate_fired = []
    opener_leaked = []            # S99 — leaks the PLAYER read (picked attempt)
    opener_leak_gate_fired = []   # attempt 0 leaked, so the leak gate spent a retry
    opener_leak_rescued = []      # …and the retry came back clean
    opener_leak_pre_s99 = []      # attempt 0 leaked with no retry ⇒ record predates the gate
    opener_ends_clean = []
    opener_words = []
    opener_unreadable = []
    opener_no_pin = []
    no_chain = []
    # S95 — the S94 finding, now computed rather than noticed by hand: a guess whose pin is in a
    # different country to the answer's. `wrong_country_misdescribed` is the bug itself — one of those
    # described at a rung BELOW the country, i.e. told it was a near miss.
    wrong_country = []
    wrong_country_misdescribed = []
    below_country_verdicts = 0
    # Games whose records predate `match_key` (S95): the pins are on disk but there is nothing to
    # compare them against, so the check is UNRUN, not passed. Saying "none" for those would report a
    # clean result on data this reader cannot read — the S94 batch has wrong-country pins in plain
    # sight and no match key to catch them with.
    uncheckable = []
    refusals = []
    # S96 — the camera's input, per game. S95 could prove the map RULE fired 39 times and could not
    # prove the map ever moved, because the two take their inputs from different places: the rule from
    # the geocode's country match, the camera from a centroid and a span. `unframed` is a game whose
    # established rung had no centre, so the board stayed on the globe however well the rule worked.
    framed = []
    bulk_only = []
    unframed = []
    centre_only = []
    # S96 — games with no country rung at all (the S95 Baku case): no constraint, no
    # reveal-and-advance, no camera. It degrades safely, which is what made it invisible for a session.
    degraded = []
    # Records written before S96, which carry no frame fields. Same principle as `uncheckable` below:
    # a reader that prints "0 unframed" for records that never stored a frame is reporting a clean
    # result on data it cannot read.
    unframeable = []

    for f, d in recs:
        anchor = d.get("anchor_label")
        # ── S100: the CLUE-ONLY batch ────────────────────────────────────────────────────────────
        #
        # `runClueOnlyBatch` generates at COUNTRY and REGION and nothing else — no opener, no town
        # clues, no guessing — because a whole game is ~340 s and this is ~4x faster, which is what
        # makes iterating on new upper-rung material affordable. So a null `opener_cell`, an empty
        # `guesses` and a null `wait_ms` are the MODE, not a game that failed early, and a reader
        # that could not tell them apart would report a broken batch on a healthy one (the S99
        # blind-instrument rule with its sign flipped, twice over).
        clue_only = d.get("outcome") == "CLUE_ONLY_SAMPLE"
        if clue_only:
            clue_only_games.append(anchor)
        ladder = d.get("ladder") or []
        answer_cc = next(
            (r.get("match_key") for r in ladder if r.get("kind") == "COUNTRY"), None
        )
        if answer_cc is None and any(r.get("kind") == "COUNTRY" for r in ladder):
            uncheckable.append(anchor)
        gs = d.get("guesses") or []
        outcomes[d.get("outcome")] += 1
        # S105b — the SELECTION arm was removed after its control batch (see
        # docs/test-results/session-105/shuffled/findings.md). These rows are kept because three
        # archived batches carry the fields; nothing writes them any more, so an absent stamp is
        # normal and must not print.
        if d.get("clue_select_arm"):
            arms[d["clue_select_arm"]] += 1
        if not clue_only:
            guesses_per_game.append(len(gs))
        shape = "→".join(r["kind"] for r in ladder) or "(none)"
        chain_shapes[shape] += 1
        if not ladder:
            no_chain.append(anchor)

        if d.get("chain_degraded") or (ladder and not any(r.get("kind") == "COUNTRY" for r in ladder)):
            degraded.append(anchor)

        area = d.get("country_area_km2")
        shown = " → ".join("{}({})".format(r["kind"], r["name"]) for r in ladder) or "(none)"
        print(f"── {anchor}   [{d.get('outcome')}]")
        print(f"   chain: {shown}" + (f"   country {int(area):,} km²" if area else ""))

        # ── S98: the opener, because the reserve changes what it was fed ─────────────────────────
        #
        # `named` is `pick_key.named` off the PICKED attempt — menu-only, the number every offline
        # read since S83 is scored against, deliberately not the wider `namedFedItems` the viability
        # gate uses. The gate's firing is read off the attempt COUNT: `ITINERARY_ATTEMPTS = 1`, so a
        # second attempt exists only because the gate spent its one retry.
        cell = d.get("opener_cell") or {}
        attempts = cell.get("attempts") or []
        picked = attempts[cell["picked_attempt_index"]] if (
            attempts and isinstance(cell.get("picked_attempt_index"), int)
            and cell["picked_attempt_index"] < len(attempts)
        ) else None
        key = (picked or {}).get("pick_key") or {}
        if not key:
            if not clue_only:
                opener_unreadable.append(anchor)
        else:
            opener_named.append(key.get("named") or 0)
            if key.get("ends_clean"):
                opener_ends_clean.append(anchor)
            if key.get("words"):
                opener_words.append(key["words"])
            # ── S99: THE OPENER'S LEAK, which no reader has ever printed ─────────────────────────
            #
            # The S98 read found **4 of 10 shipped openers naming the answer** and this file could not
            # have told you: `pick_key.leaked` was on disk from S83 and only the CLUE's leaks were ever
            # surfaced. That is the session's own rule biting the session that wrote it — *a
            # pre-registered check nobody can compute is not a check* — and S99 pre-registers exactly
            # this number, so it is computed here rather than by eye.
            #
            # Two different things, kept apart. What SHIPPED is the picked attempt's leak: what a
            # player actually read. Whether the GATE fired is attempt 0 leaking — with
            # `ITINERARY_ATTEMPTS = 1` a second attempt exists only because a gate spent its retry, so
            # a leaking attempt 0 with a clean pick is a RESCUE, and a leaking pick after two attempts
            # is the gate doing the one thing it cannot prevent (an opener cannot be silent).
            if key.get("leaked"):
                opener_leaked.append((anchor, key["leaked"]))
            first_key = (attempts[0].get("pick_key") or {}) if attempts else {}
            if first_key.get("leaked"):
                # A leaking first attempt on a build that HAS the gate always produces a second
                # attempt. One attempt means the record predates S99 — the gate did not decline to
                # fire, it did not exist — so count it as "would have fired" rather than reporting a
                # gate that never ran. Same discipline as `unframeable` and `clues_unreadable`.
                if len(attempts) > 1:
                    opener_leak_gate_fired.append(anchor)
                    if not key.get("leaked"):
                        opener_leak_rescued.append(anchor)
                else:
                    opener_leak_pre_s99.append(anchor)
            if len(attempts) > 1:
                opener_gate_fired.append(anchor)
        fed_pins = cell.get("near_pins")
        held_pins = cell.get("reserved_pins")
        if fed_pins is not None:
            opener_pins_fed.append(len(fed_pins))
            # `reserved_pins` is absent on pre-S98 records; None means UNREAD, not "nothing held
            # back", and the two are opposite readings of the same `near_pins: []`.
            if held_pins is not None:
                opener_pins_reserved.append(len(held_pins))
                if not fed_pins and held_pins:
                    opener_no_pin.append(anchor)
            named_of = f"{key.get('named')}/{key.get('menu_size')}" if key else "??"
            held = "??" if held_pins is None else len(held_pins)
            gate = "  ↻gate" if len(attempts) > 1 else ""
            print(f"   opener: named {named_of}   pins fed {len(fed_pins)}, reserved {held}{gate}")

        # S96 — what the camera was handed for the first unit the player can establish.
        country_rung = next((r for r in ladder if r.get("kind") == "COUNTRY"), None)
        if country_rung is None:
            pass  # a degraded chain; already counted, and there is nothing to frame
        elif "frame" not in country_rung:
            # S96b — this used to test `centre_lat`, which two S96-era records carried WITHOUT a
            # frame, so they were reported as "centre-only" — a clean-looking answer on data that
            # cannot give one, the exact thing this reader exists to refuse. The frame key itself is
            # the honest discriminator: a build that has the feature always writes it, explicitly null
            # when the camera had nothing to fit, so absent means the record predates the feature.
            unframeable.append(anchor)
            print("   frame: (pre-frame record — no frame on disk, so this is UNREAD, not absent)")
        elif country_rung.get("centre_lat") is None:
            unframed.append(anchor)
            print("   frame: NONE — no centre, so the board stayed on the globe")
        else:
            at = f"({country_rung['centre_lat']:.2f}, {country_rung['centre_lng']:.2f})"
            box = country_rung.get("frame")
            if box is None:
                centre_only.append(anchor)
                print(f"   frame: {at}   centre-only — panned, zoom left where the player put it")
            elif box.get("whole_unit"):
                framed.append(anchor)
                print(f"   frame: {at}   the whole country "
                      f"({box['south']:.1f}…{box['north']:.1f}N, {box['west']:.1f}…{box['east']:.1f}E)")
            else:
                # S96b — its box reached further than the clamp, so the player saw the bulk plus
                # whatever territories fall inside it. Either an antimeridian wrap (the USA, France,
                # Russia, New Zealand) or a far-flung dependency on any axis (Norway's Bouvet Island,
                # the Netherlands' Bonaire) — the second kind is invisible to a width test.
                bulk_only.append(anchor)
                print(f"   frame: {at}   the BULK only — its box reaches past the clamp "
                      f"({box['south']:.1f}…{box['north']:.1f}N, {box['west']:.1f}…{box['east']:.1f}E)")

        # S96 — the bullseye scales with the country, so the win radius is a per-game number now and
        # the read has to say which one this game played under. Mirrors `bullseyeRadiusKm`.
        if area:
            bullseye = min(25.0, max(5.0, 0.05 * math.sqrt(area)))
            if bullseye < 25.0:
                print(f"   bullseye: {bullseye:.1f} km (scaled down from 25 — country is "
                      f"{int(area):,} km²)")

        last_index = len(ladder) - 1
        for i, g in enumerate(gs):
            rung = g.get("rung") or "?"
            spent = g.get("guesses_at_rung")
            adv = g.get("advanced_to_rung")
            # `text` holds the band + km the player was shown.
            band = (g.get("text") or "").split()
            band_word = band[1] if len(band) > 1 else "?"
            km = band[2] if len(band) > 2 else "?"
            if adv is not None:
                move, earned = f"EARNED → rung {adv}", earned + 1
            elif spent is not None and spent >= 3:
                # At the LAST rung there is nowhere to advance to, so three spent is the game
                # ENDING, not reveal-and-advance. Conflating them inflated the reveal count by
                # exactly the number of OUT_OF_GUESSES games on this batch's first read.
                if g.get("rung_index") is not None and g["rung_index"] >= last_index:
                    move, exhausted = "OUT OF GUESSES (game ends)", exhausted + 1
                else:
                    move, reveals = "REVEAL-AND-ADVANCE", reveals + 1
            else:
                move = f"spent {spent}/3"
            band_by_rung[rung][band_word] += 1
            where = g.get("guess_label") or "—"

            # S95 — the rung the player STANDS on vs the rung this guess was DESCRIBED at. They
            # differ whenever a guess fails above the player's position, which is precisely the
            # wrong-country-from-below case; before S95 they were the same variable.
            voiced = g.get("verdict_rung")
            if voiced:
                voiced_by_rung[voiced][band_word] += 1
            if voiced and voiced != "COUNTRY":
                below_country_verdicts += 1
            drop = f"  ↑{voiced}" if voiced and voiced != rung else ""
            print(f"     {i}. {rung:7s} {band_word:8s} {km:>9s}  {move:20s}  📍 {where}{drop}")

            pin_cc = g.get("guess_country_code")
            if answer_cc and pin_cc and pin_cc != answer_cc:
                wrong_country.append((anchor, pin_cc, voiced, band_word, km))
                if voiced and voiced != "COUNTRY":
                    wrong_country_misdescribed.append(
                        (anchor, pin_cc, voiced, (g.get("verdict") or "").strip())
                    )
        # S95 — pins the map constraint bounced. Printed with the game rather than only aggregated,
        # because "how often did it fire, and did it feel like the board shrinking or like the map
        # fighting you" is a question about the sequence a player experienced.
        for p in d.get("pin_refusals") or []:
            refusals.append((anchor, p.get("rung"), p.get("guess_label")))
            print(f"     ⊘  refused: {p.get('guess_label') or '—'}  (outside {p.get('rung')})")
        # ── S97: the clue surface, with its TEXT ─────────────────────────────────────────────────
        #
        # Until S97 the clue was a stub and the record carried a rung, a timestamp and a leak flag —
        # enough to say a clue fired, nothing about what it said. This is the read the session is
        # for, so it prints every clue in full, in the order the player met it, with the pool it was
        # drawn from underneath. [[feedback-good-clue-not-no-defects]]: the human read is the read;
        # the counts below are a nav aid.
        # S98 — an item fed to two clues in the SAME game. Under the partition this is impossible by
        # construction, which is exactly why it is worth asserting: the S97 read's third finding was
        # 9 of 13 consecutive clues fed the same lead item, and a silent regression here would look
        # like the model repeating itself rather than like the deal being wrong.
        #
        # S99 — **counted WITHIN a rung, not across the game.** The partition is a property of a set
        # of clues dealt together, and only the town rung has one: `dealTownCluePools` slices a
        # candidate list disjointly, while `buildCountryCluePool` hands the SAME single item to every
        # slice on purpose, because one fed fact cannot be partitioned three ways. Counted across the
        # game this reader would print "the partition is BROKEN" on a correct build, every game, the
        # moment the country rung started serving — the S98 blind-instrument lesson with its sign
        # flipped, a red result on a healthy batch.
        #
        # S99 — counted over **SERVED** clues only. A dropped attempt spends a generation but consumes
        # nothing and reaches nobody, so a slice retried and refused twice (Quebec City: the same two
        # items, both attempts leaking `Québec`) is not a partition failure — it is the leak rail
        # working. Counting it printed "the partition is BROKEN" on a batch where no player saw a
        # repeat, which is the blind-instrument rule with its sign flipped. The wasted generations are
        # a real cost and are reported separately below rather than as a defect.
        by_rung = defaultdict(Counter)
        for c in d.get("clue_reveals") or []:
            if not c.get("served"):
                continue
            for item in c.get("fed_items") or []:
                by_rung[c.get("rung") or "?"][item] += 1
        for rung, fed_at_rung in by_rung.items():
            for item, n in fed_at_rung.items():
                if n > 1 and rung == "TOWN":
                    clue_item_repeats.append((anchor, item, n))
        dropped_items = Counter(
            i for c in (d.get("clue_reveals") or []) if not c.get("served")
            for i in (c.get("fed_items") or [])
        )
        for item, n in dropped_items.items():
            if n > 1:
                clue_items_burned.append((anchor, item, n))
        revealed_qids = set(d.get("image_reveals") or [])
        for c in d.get("clue_reveals") or []:
            # ── S109 — WHICH image channel, asked on the channel's own fields ────────────────────
            #
            # Not on `text`, which would be a discriminator by side effect: it happens to be true
            # that a town image always rides with words (shape (a)) and a unit image never does, and
            # a reader keyed on that coincidence would silently re-file every row the day shape (b)
            # ships. `image_item` is the town channel's and only the town channel's — a unit image is
            # of the unit, so there was never an item to choose among — and `image_property` says the
            # same thing independently, P18 against P41/P94/P158.
            has_image = bool(c.get("image_url"))
            is_town_image = has_image and (
                c.get("image_item") is not None or c.get("image_property") == "P18"
            )
            # ── S109 — the TOWN image prints and FALLS THROUGH; it is text AND a picture ─────────
            if is_town_image:
                served = bool(c.get("served"))
                town_images.append((
                    anchor, c.get("image_item"), c.get("image_source"), c.get("image_named"),
                    c.get("image_file"), c.get("image_qid"), c.get("image_candidates"),
                    c.get("clue_index"), served, d.get("session_id") or anchor,
                    c.get("image_qid") in revealed_qids,
                ))
                key = "the item it NAMED" if c.get("image_named") else "the item it was FED (named nothing)"
                mark = "" if served else "  · pre-generated, never reached the player"
                tap = "  · REVEALED by the player" if c.get("image_qid") in revealed_qids else ""
                many = "" if (c.get("image_candidates") or 1) == 1 \
                    else f"  ⚠ {c['image_candidates']} CANDIDATES — the pick chose, it did not resolve"
                print(f"     IMAGE [{c['rung']}] {c.get('image_file')!r} of {c.get('image_item')!r} "
                      f"({c.get('image_source')}, {key}){mark}{tap}{many}")
                # **NO `continue` while there are words** — they are a clue and every text counter
                # must see them, or this reader repeats the projection bug S109 was built to fix.
                # A picture that came WITHOUT words has nothing for them and leaves, like a unit one.
                if not (c.get("text") or "").strip():
                    continue
            # ── S108 — the unit image leaves the text path HERE, before any counter touches it ───
            elif has_image:
                unit = next(
                    (r.get("name") for r in (d.get("ladder") or []) if r.get("kind") == c["rung"]),
                    None,
                )
                served = bool(c.get("served"))
                # S108 — **keyed on the SESSION ID, not the anchor label.** Its first run said "the
                # same file served twice in one game" for Bangkok/Yaowarat and Phahurat, which the
                # batch drew TWICE: `anchorPicker.pick` only avoids the immediately-previous label,
                # so an anchor can recur inside one run. An anchor label is not a game identifier,
                # and a repeat detector that cannot tell two games apart reports the draw as a defect.
                unit_images.append((
                    anchor, c["rung"], unit, c.get("image_property"), c.get("image_file"),
                    c.get("image_qid"), c.get("image_candidates"), c.get("clue_index"), served,
                    d.get("session_id") or anchor,
                ))
                if served:
                    unit_image_rungs[c["rung"]] += 1
                where = (f"clue #{(c['clue_index'] or 0) + 1} at the rung"
                         if c.get("clue_index") is not None else "no index on disk")
                mark = "" if served else "  · pre-generated, never reached the player"
                many = "" if (c.get("image_candidates") or 1) == 1 \
                    else f"  ⚠ {c['image_candidates']} CANDIDATES — the pick chose, it did not resolve"
                print(f"     IMAGE [{c['rung']}] {c.get('image_property')} {c.get('image_file')!r} "
                      f"({c.get('image_qid')})  {where}{mark}{many}")
                continue
            clue_rungs[c["rung"]] += 1
            if "served" not in c:
                # The S96b discipline. `served` is always written by a build that has the feature
                # (encodeDefaults=true), explicitly false when a clue was attempted and dropped — so
                # its absence means the record predates S97 and this clue is UNREAD, not empty.
                clues_unreadable.append(anchor)
                print(f"     clue [{c['rung']}]: (pre-S97 record — no text on disk, UNREAD not absent)")
                continue
            if not c["served"]:
                # S98 — a clue that was pre-generated and simply never reached the player is not a
                # FAILURE, it is the architecture's cost. Counting it with the empty pools and the
                # leaks would make the surface look broken in exactly the games that went well.
                if "never reached" in (c.get("note") or ""):
                    clues_unused.append((anchor, c["rung"], (c.get("text") or "").strip()))
                    print(f"     clue [{c['rung']}]: · pre-generated, never reached the player")
                    continue
                clues_dropped.append((anchor, c["rung"], c.get("note")))
                print(f"     clue [{c['rung']}]: ⊘ NOTHING SERVED — {c.get('note') or 'no reason recorded'}")
                # S127 — the split. `is None` and `== []` are different facts and are kept apart.
                log = c.get("attempt_outcomes")
                if log is None:
                    drops_unlogged += 1
                else:
                    shape = [a.get("outcome") for a in log]
                    drop_shapes["→".join(shape)] += 1
                    for a in log:
                        drop_outcomes[a.get("outcome")] += 1
                        drop_rungs_by_outcome[a.get("outcome")][c["rung"]] += 1
                        if a.get("outcome") == "THREW":
                            drop_throws[a.get("detail") or "(no detail)"] += 1
                continue
            text = (c.get("text") or "").strip()
            words = len(text.split())
            named, fed = c.get("named"), c.get("fed_items") or []
            clues_served.append((anchor, c["rung"], text, named, len(fed), c.get("attempts"), words))
            # S127 — the served side of the same read. `attempts` is a count and never said what the
            # DISCARDED attempt failed on, which is the join S126 had to make offline to find that a
            # retried clue is 3× as likely to be thin. A shape of length > 1 IS a retry.
            served_log = c.get("attempt_outcomes")
            if served_log and len(served_log) > 1:
                served_retry_shapes["→".join(a.get("outcome") for a in served_log)] += 1
            text_rung_keys.add((d.get("session_id") or anchor, c["rung"]))
            # S109 — the town channel's own denominator. Supply is *pictures per SERVED TOWN CLUE*,
            # and no other count in this reader is keyed that way: `clues_served` spans three rungs
            # and the pre-generated-unserved rows are the difference between supply and supply the
            # player saw (S98). Counted here so it can only ever move with the clue it divides.
            if c["rung"] == "TOWN":
                town_image_rows += 1
            if c.get("leaked"):
                clues_leaked.append((anchor, c["rung"], c["leaked"], text))
            if c.get("attempts") and c["attempts"] > 1:
                clues_retried.append((anchor, c["rung"]))
            # S98 — the wait, and the pre-S98 records where it is UNREAD rather than zero.
            if c.get("wait_ms") is None:
                # S100 — a clue-only record has no player, so there is no wait to report and a null
                # is the right value. Only a PLAYED record with no wait is unread.
                if not clue_only:
                    clues_untimed.append(anchor)
                waited = ""
            else:
                clue_waits.append(c["wait_ms"])
                waited = f"  waited {c['wait_ms'] / 1000:.1f}s"
            if c.get("pregenerated") is None:
                pre_s98.append(anchor)
            elif c["pregenerated"]:
                clues_pregenerated += 1
            flag = "  ⚠ LEAKED " + ", ".join(c["leaked"]) if c.get("leaked") else ""
            retry = "  ↻retry" if (c.get("attempts") or 1) > 1 else ""
            shown_named = f"named {named}/{len(fed)}" if named is not None else "named n/a"
            # ── S101 — the rotation, the recitation and the welds ──────────────────────────────
            #
            # A null lead_section means "this rung does not rotate" at TOWN and "this record predates
            # S101" everywhere else, and those are different facts; the upper rungs are the only place
            # the distinction bites, so only they are counted as unread.
            # S102 renamed `sentence_offset` -> `slice_window` when the dial stopped being a sentence
            # count. Both are read so an S101-era record stays readable rather than silently losing
            # its rotation column (S95: refuse or report, never quietly degrade).
            slice_txt, lead = c.get("fed_slice"), c.get("lead_section")
            off = c.get("slice_window", c.get("sentence_offset"))
            upper = c["rung"] in ("COUNTRY", "REGION")
            rot = ""
            if lead is not None:
                # S103 — the SLICE ITSELF rides along, because `(lead, window)` is not the slice.
                # `buildRungSlice` seeds a window PER HEADING, so five of them decide what is fed and
                # these two describe only the first. See the distinctness block below.
                clue_rotations.append(
                    (anchor, c["rung"], (fed[:1] or ["?"])[0], lead, off, slice_txt))
                rot = f"  slice {lead}+{off}"
            elif upper:
                rot = "  slice UNREAD (pre-S101 record)"
            print(f"     clue [{c['rung']}] {shown_named}  {words}w{waited}{rot}{retry}{flag}")
            print(f"        “{text}”")
            print(f"        fed: {' · '.join(fed) or '—'}")
            # ── S105 — the SELECTION arm's pick, when this record carries one ────────────────
            offered = c.get("pick_offered")
            if offered:
                p_idx, p_name = c.get("pick_index"), c.get("pick_name")
                p_def, p_ok = c.get("pick_default"), c.get("pick_parsed")
                clue_picks.append((anchor, c["rung"], p_idx, p_name, p_def, p_ok, offered,
                                   c.get("pick_rank"), c.get("pick_order")))
                # A FALLBACK and an AGREEMENT are the same index and opposite facts, so they never
                # print the same way.
                if not p_ok:
                    how = f"FELL BACK (said {(c.get('pick_raw') or '').strip()[:32]!r})"
                elif p_name == p_def:
                    how = "= the ranking's own lead"
                else:
                    how = f"OVER the ranking's {p_def!r}"
                rk = c.get("pick_rank")
                where = (f"shown {(p_idx or 0) + 1}/{len(offered)}"
                         + (f" = rank {rk + 1}" if rk is not None else " (UNSHUFFLED, pre-S105b)"))
                print(f"        ↳ picked {where}: {p_name} — {how}")
            if slice_txt:
                n, phrase = longest_shared_run(slice_txt, text)
                if n >= 6:
                    clue_recitations.append((anchor, c["rung"], n, phrase))
                    print(f"        ↳ RECITED {n} words verbatim: “{phrase}”")
                # S101 — scan BOTH sides, and keep them apart. A weld in the FEED is damage we
                # caused and it is where the two S101 cases live: Sydney's `brunchesAustralian`
                # (which also carried a demonym through the name-strip) and Ein Gedi's
                # `History. Until the Middle Ages` are invisible in the output because the model
                # UN-welds them into fluent prose. A weld in the CLUE is one that reached a player
                # (S100's `the ha Road sign`). Same input-vs-output split as the leak rail itself,
                # and collapsing them would have made this detector miss 2 of the 3 known cases.
                welds_fed, welds_out = weld_suspects(slice_txt), weld_suspects(text)
                offered_m, mis = misattribution(slice_txt, text)
                if offered_m:
                    misattr_offered += 1
                for lead_, fig_, fs_, cs_ in mis:
                    clue_misattr.append((anchor, c["rung"], lead_, fig_, fs_, cs_))
                    print(f"        \u21b3 MISATTRIBUTED to the unit: \u00ab{fig_}\u00bb is {lead_}'s")
                res_fed, res_out = strip_residue(slice_txt), strip_residue(text)
                if res_fed or res_out:
                    clue_residue.append((anchor, c["rung"], res_fed, res_out))
                if res_fed:
                    print(f"        ↳ STRIP RESIDUE IN FEED (ours): {' · '.join(res_fed)}")
                if res_out:
                    print(f"        ↳ STRIP RESIDUE IN CLUE (reached the player): "
                          f"{' · '.join(res_out)}")
                hdr = header_residue(slice_txt)
                if hdr:
                    clue_headers.append((anchor, c["rung"], hdr))
                    print(f"        ↳ header residue in feed: {' · '.join(hdr)}")
                if welds_fed or welds_out:
                    clue_welds.append((anchor, c["rung"], welds_fed, welds_out))
                if welds_fed:
                    print(f"        ↳ WELD IN FEED (ours): {' · '.join(welds_fed)}")
                if welds_out:
                    print(f"        ↳ WELD IN CLUE (reached the player): {' · '.join(welds_out)}")
            elif upper:
                # S95's discipline: refuse to answer rather than report a clean "none" on data that
                # cannot carry the answer.
                clues_unsliced.append((anchor, c["rung"]))
            # ── S103 — the rung's own typed leak terms, and BOTH halves of what they bought ──────
            #
            # S102 widened the rail with the rung's capital (P36) and its unshared currency (P38,
            # with symbol and ISO code), which the FETCH excises from the prose and the GENERATION
            # forbids in the output — and recorded neither, so *did it fire* was unanswerable from a
            # batch and the two anchors that would have exercised it (Hawaii, Hungary) were not
            # drawn. With the terms on disk beside `fed_slice` both halves become checkable: a typed
            # term must appear in NEITHER the feed (the strip worked) nor the clue (the scan did).
            typed = c.get("typed_forbidden")
            if upper and typed is None:
                clues_untyped.append((anchor, c["rung"]))
            elif typed is not None:
                in_feed = [t for t in typed if leak_hit(t, slice_txt or "")]
                in_clue = [t for t in typed if leak_hit(t, text)]
                clue_typed.append((anchor, c["rung"], typed, in_feed, in_clue))
                if typed:
                    print(f"        ↳ typed forbidden: {' · '.join(typed)}")
                if in_feed:
                    print(f"        ↳ !! A TYPED TERM SURVIVED THE STRIP, in the feed: "
                          f"{' · '.join(in_feed)}")
                if in_clue:
                    print(f"        ↳ !! A TYPED TERM REACHED THE PLAYER: {' · '.join(in_clue)}")
        print()

    print("═" * 72)

    # ── S98: the pre-registered opener check ─────────────────────────────────────────────────────
    #
    # The reserve holds the best-ranked near-pins back from the opener, and a pin is the opener's
    # strongest naming lever (S88: a fed landmark named ~3× as often as an ordinary listing; S90:
    # 60% naming at menu position 1–3 against 11% at 7+). So this is the first row of the read and
    # the revert is named in advance — `CLUE_RESERVED_PINS` 3 → 1 if naming collapses or the gate
    # starts firing. It is printed against the S97 baseline so the comparison is not from memory.
    if opener_unreadable:
        print(f"OPENER           ?? {len(opener_unreadable)} record(s) carry no pick key — UNREAD: "
              f"{sorted(set(opener_unreadable))}")
    if opener_named:
        srt = sorted(opener_named)
        print(f"OPENER NAMING    min {srt[0]}  median {srt[len(srt)//2]}  max {srt[-1]}   "
              f"(S97 baseline: median 2)   {dict(sorted(Counter(opener_named).items()))}")
        # The S98 kickoff pre-registered this baseline as 0/10. Running this reader over the S97
        # batch says **1/10** — Sturgeon Bay, whose first attempt named 0 of 14 and whose retry named
        # 2 and was kept. The kickoff's number was wrong, and it is corrected here rather than in the
        # read afterwards, because a baseline is a measurement and moving one after the fact is how a
        # pre-registration stops meaning anything.
        # ── S99: the opener's leak, the session's loudest pre-registered row ─────────────────────
        #
        # S98 baseline: **4/10 shipped openers named the answer** — the same rate as S97, a standing
        # level nothing was measuring. The gate can only REDUCE it: an opener cannot be silent, so a
        # second leaking attempt is kept. Predicted ~2/10, never 0.
        print(f"OPENER LEAKS     SHIPPED {len(opener_leaked)}/{len(recs)}   "
              f"(S98 baseline: 4/10)")
        for anchor, terms in opener_leaked:
            print(f"  !! {anchor}: {', '.join(terms)}")
        if opener_leak_gate_fired:
            print(f"  leak gate fired  {len(opener_leak_gate_fired)}/{len(recs)}   "
                  f"rescued {len(opener_leak_rescued)}/{len(opener_leak_gate_fired)}"
                  + (f"   {opener_leak_rescued}" if opener_leak_rescued else ""))
        elif opener_leak_pre_s99:
            print(f"  ?? leak gate is UNREAD on {len(opener_leak_pre_s99)} game(s) — a first attempt "
                  f"leaked with no retry, so these records predate it: {opener_leak_pre_s99}")
        else:
            print("  leak gate never fired — no first attempt leaked")
        if opener_words:
            w = sorted(opener_words)
            print(f"OPENER LENGTH    words min {w[0]}  median {w[len(w)//2]}  max {w[-1]}   "
                  f"(S98: median 176, max 304)   ends_clean {len(opener_ends_clean)}/{len(recs)}")
        print(f"  viability gate fired  {len(opener_gate_fired)}/{len(recs)}   "
              f"(S97 baseline: 1/10 — if it starts firing more, the reserve is too big)"
              + (f"  {opener_gate_fired}" if opener_gate_fired else ""))
    if opener_pins_reserved:
        print(f"PINS             fed {Counter(opener_pins_fed)}   reserved {Counter(opener_pins_reserved)}")
        # The opener is fed FIRST up to `OPENER_MIN_PINS`, so the reserve can never take its last
        # pin. Replaying the rule over the S97 batch: the reserve is non-empty in **3 of 10** games,
        # the opener loses a pin in those same 3 and never drops below 3, and the 2 games that end
        # with no pin are the 2 whose anchor had none to begin with. A game here that is left with no
        # pin AND had a reserve is the floor being broken.
        print(f"  opener left with NO pin  {len(opener_no_pin)}/{len(recs)}   "
              f"(the floor means this should only ever be an anchor with no pins at all)"
              + (f"  !! {opener_no_pin}" if opener_no_pin else ""))
    elif opener_pins_fed:
        print(f"PINS             fed {Counter(opener_pins_fed)}   reserved: pre-S98 record, UNREAD")

    print("OUTCOMES        ", dict(outcomes))
    print("CHAIN SHAPES    ", dict(chain_shapes))
    if no_chain:
        print(f"  !! {len(no_chain)} game(s) resolved NO chain: {no_chain}")
    if degraded:
        print(f"  !! {len(degraded)} game(s) DEGRADED — no country rung, so no constraint, no "
              f"reveal-and-advance and no camera: {degraded}")

    # ── S96: the camera ──────────────────────────────────────────────────────────────────────────
    #
    # The half S95 shipped and could not read. A refusal count says the RULE fired; only this says
    # the board had anywhere to narrow to.
    print(f"CAMERA           whole-unit {len(framed)}   bulk-only {len(bulk_only)}   "
          f"centre-only {len(centre_only)}   unframed {len(unframed)}")
    if unframeable:
        print(f"  ?? {len(unframeable)} game(s) predate S96 and carry no frame — UNREAD, not absent: "
              f"{unframeable}")
    if unframed:
        print(f"  !! no centre for: {unframed} — the board stayed on the globe for these")
    if bulk_only:
        print(f"  ·  bulk only, box reaches past the clamp (a wrap, or a far-flung dependency): {bulk_only}")
    if centre_only:
        print(f"  ·  centre-only (panned, not zoomed): {centre_only}")
    # S100 — a batch can legitimately contain NO played game at all (`runClueOnlyBatch`), and the
    # guess rows then have an empty denominator. Printing "min 0" would be a claim about play that
    # nothing here measured; saying so is the honest version, and it is the same discipline as the
    # pre-S97 "UNREAD, not empty" rows above.
    if guesses_per_game:
        print(f"GUESSES/GAME     min {min(guesses_per_game)}  median "
              f"{sorted(guesses_per_game)[len(guesses_per_game)//2]}  max {max(guesses_per_game)}")
        # A game that played one guess is the S94 reset bug's signature — worth flagging by name.
        thin = [g for g in guesses_per_game if g <= 1]
        if thin:
            print(f"  !! {len(thin)} game(s) played <=1 guess — check the per-game reset (S94 beginGame)")
        print(f"RUNG MOVES       earned {earned}   reveal-and-advance {reveals}   "
              f"town-rung exhausted {exhausted}")
    else:
        print("GUESSES/GAME     no game in this batch was PLAYED — guesses, rung moves, bands and "
              "refusals are all unmeasured here, not zero.")
    if guesses_per_game and earned and reveals / max(earned, 1) > 3:
        print(f"  note: the SCRIPT earns rungs rarely ({earned} vs {reveals} conceded). Its "
              f"mid-range guesses use fixed bearings, so they seldom land in the answer's own "
              f"region — the EARNED path is under-exercised, which is the path a player takes.")
    # ── S97: the clue surface ────────────────────────────────────────────────────────────────────
    if clue_only_games:
        print(f"CLUE-ONLY BATCH  {len(clue_only_games)} of {len(recs)} records are upper-rung "
              f"generations with NO opener and NO guessing — every guess/band/outcome row above "
              f"excludes them, and they cannot answer whether a clue helps a PLAYER.")
    print(f"CLUES BY RUNG    {dict(clue_rungs) or 'none'}   "
          f"(served {len(clues_served)}, dropped {len(clues_dropped)})")
    if clues_unreadable:
        print(f"  ?? {len(clues_unreadable)} clue(s) predate S97 and carry no text — UNREAD, not "
              f"empty: {sorted(set(clues_unreadable))}")

    # ── S101: the rotation, the recitation and the welds ─────────────────────────────────────────
    #
    # These are the session's three pre-registered clue rows and none of them was computable before
    # `fed_slice` and `lead_section` landed. The order matters: read the ROTATION first (did the fix
    # fire at all), then RECITATION and WELDS (what the feed costs), because a weld count on a batch
    # where the rotation silently did not fire is a number about the wrong build.
    if clues_unsliced:
        print(f"  ?? {len(clues_unsliced)} upper-rung clue(s) carry no fed_slice — the feed is UNREAD, "
              f"so 'recited?' and 'welded?' CANNOT BE ANSWERED for them: {sorted(set(clues_unsliced))}")
    if clue_rotations:
        leads = Counter(r[3] for r in clue_rotations)
        offs = Counter(r[4] for r in clue_rotations)
        print(f"ROTATION         lead {dict(sorted(leads.items()))}   window {dict(sorted(offs.items()))}")
        if "Understand" in leads:
            print(f"  ⚠ Understand took the primacy slot {leads['Understand']}× — it must NEVER lead "
                  f"(S76's measured fix; S100 found its tail is politics boilerplate)")
        # S100's defect was per-COUNTRY repetition: two games drawing one unit got one slice. The fix
        # is only proven where a unit actually recurs, so say so rather than implying a clean result.
        #
        # ── S103: this compared the WRONG KEY, and its wrong half hid a right one ─────────────────
        #
        # It judged `(lead, window)` and printed *"United States: ⚠ ONLY 2 distinct of 3"* over three
        # feeds that were in fact all different. S102 gave every section its own window, seeded per
        # heading, so the pair above describes the LEADING slice and says nothing about the other
        # four — a check on the input to a fix, phrased as a check on the fix.
        #
        # Distinctness is now judged on `fed_slice`, which IS what was sent. The constant task text
        # rides along in every one of them and cancels; anything that differs is real difference.
        #
        # The leader is then warned about SEPARATELY, because the half that was wrong was hiding a
        # half that was right: Pittsburgh and Chicago both drew `Climate+1`, opened on the same source
        # sentence and produced the same falsehood (*"the Mediterranean coast"* of the USA) out of
        # feeds whose tails differed. The leading slice dominates the clue, so a leader collision is
        # worth flagging — just not as "the same slice".
        by_unit = defaultdict(list)
        for r in clue_rotations:
            by_unit[r[2]].append(r)
        repeated = {u: rows for u, rows in by_unit.items() if len(rows) > 1}
        if not repeated:
            print("  no unit was drawn twice in this batch, so the per-country repetition fix is "
                  "UNEXERCISED here — not passed. (S100's defect needed two USA games to show.)")
        else:
            for unit, rows in sorted(repeated.items()):
                n = len(rows)
                # S95's rule: refuse on data that cannot carry the answer rather than report a clean
                # "none". A row whose slice never reached disk cannot be compared to anything.
                unread = [r for r in rows if not r[5]]
                feeds = {r[5] for r in rows if r[5]}
                if unread:
                    verdict = (f"?? {len(unread)} of {n} carry no fed_slice — DISTINCTNESS UNREAD "
                               f"for this unit")
                elif len(feeds) == n:
                    verdict = f"{n} distinct feeds"
                else:
                    verdict = f"⚠ ONLY {len(feeds)} distinct FEEDS of {n}"
                print(f"  {unit}: drawn {n}× — {verdict}")
                leads = Counter((r[3], r[4]) for r in rows)
                for (lead_, off_), k in sorted(leads.items()):
                    if k > 1:
                        print(f"    ⚠ {k} of them opened on the SAME leading slice ({lead_}+{off_}) "
                              f"— the leader dominates the clue even when the tail differs, so "
                              f"expect a repeated opening (S102: Pittsburgh and Chicago)")
    if clue_recitations:
        runs = sorted(r[2] for r in clue_recitations)
        print(f"RECITATION       {len(clue_recitations)}/{len(clues_served)} clues lift ≥6 words "
              f"verbatim   longest {runs[-1]}w   median {runs[len(runs)//2]}w")
        for anchor_, rung, n, phrase in sorted(clue_recitations, key=lambda r: -r[2])[:5]:
            print(f"    {n:2d}w  {anchor_} [{rung}]: “{phrase}”")
    elif clues_served and not clues_unsliced:
        print("RECITATION       none ≥6 words — S98b's moved target is not firing in this batch")
    if clue_welds:
        in_feed = [w for w in clue_welds if w[2]]
        in_clue = [w for w in clue_welds if w[3]]
        print(f"WELDS            fed {len(in_feed)}/{len(clues_served)}   "
              f"reached the player {len(in_clue)}/{len(clues_served)}   "
              f"(S100: 4/15 in the clue, before the sentence cut)")
        for anchor_, rung, fedw, outw in clue_welds:
            where = []
            if fedw:
                where.append("feed: " + " · ".join(fedw))
            if outw:
                where.append("CLUE: " + " · ".join(outw))
            print(f"    {anchor_} [{rung}]  {'   '.join(where)}")
    elif clues_served and not clues_unsliced:
        print("WELDS            none detected on either side — the sentence cut is holding at the "
              "section boundary.")
    if clue_residue:
        in_feed = [r for r in clue_residue if r[2]]
        in_clue = [r for r in clue_residue if r[3]]
        shapes = Counter(s for _, _, f_, o in clue_residue for s in f_ + o)
        print(f"STRIP RESIDUE    fed {len(in_feed)}/{len(clues_served)}   "
              f"reached the player {len(in_clue)}/{len(clues_served)}   "
              f"{dict(sorted(shapes.items()))}")
        print("                 S102 pre-registered `dangling punct` and `orphan possessive` at 0; "
              "`headless article` and `stranded preposition` are S107's and have NO baseline \u2014 "
              "they ran at 4-6 feeds per ten on every batch back to S105, unseen.")
        for anchor_, rung, f_, o in clue_residue:
            where = []
            if f_:
                where.append("feed: " + " · ".join(f_))
            if o:
                where.append("CLUE: " + " · ".join(o))
            print(f"    {anchor_} [{rung}]  {'   '.join(where)}")
    elif clues_served and not clues_unsliced:
        print("STRIP RESIDUE    none on either side — every excision closed up after itself.")
    # ── S107 — the audit column: a true-looking clue that is false ─────────────────────────────
    if misattr_offered:
        print(f"MISATTRIBUTION   {len(clue_misattr)} clue(s) gave the UNIT a figure their slice gives "
              f"to a place inside it   (of {misattr_offered}/{len(clues_served)} slices that OFFERED "
              f"the chance)")
        for anchor_, rung, lead_, fig_, fs_, cs_ in clue_misattr:
            print(f"    {anchor_} [{rung}]  «{fig_}» belongs to {lead_}")
            print(f"        fed : {fs_[:150]}")
            print(f"        CLUE: {cs_[:150]}")
        print("    NOTE the NUMERIC subclass only. A misattribution with no figure — Briarcliff "
              "Manor's \u201cThe area served as the nation's first capital\u201d from \u201cand City "
              "served briefly as\u2026\u201d — is NOT counted here and stays a human read.")
    elif clues_served:
        print("MISATTRIBUTION   UNEXERCISED — no fed slice opened a sentence on a named place "
              "carrying a figure, so this row could not have failed.")
    # ── S105 — the SELECTION arm: did the model answer, and did it beat the ranking? ────────────
    if arms:
        print(f"CLUE ARM         {dict(arms)}")
    if clue_picks:
        parsed = [r for r in clue_picks if r[5]]
        agreed = [r for r in parsed if r[3] == r[4]]
        over = [r for r in parsed if r[3] != r[4]]
        idxs = Counter((r[2] or 0) + 1 for r in parsed)
        sizes = Counter(len(r[6]) for r in clue_picks)
        print(f"CLUE PICK        {len(parsed)}/{len(clue_picks)} answered with a usable number"
              f"   menu size {dict(sorted(sizes.items()))}")
        if not parsed:
            # The whole-batch mute case, called out rather than inferred from a silent agreement
            # rate. Every clue then narrated index 0, which is the BASELINE's choice — the arm ran
            # and changed nothing, and that is a finding, not a pass.
            print("  !! NOT ONE pick parsed — every clue fell back to the ranking's lead, so this "
                  "batch is the BASELINE wearing the arm's name. Read nothing else here as the arm.")
        else:
            print(f"  chose OVER the ranking {len(over)}/{len(parsed)}"
                  f"   ·   agreed with it {len(agreed)}/{len(parsed)}"
                  f"   ·   picked index {dict(sorted(idxs.items()))}")
            if len(agreed) == len(parsed):
                print("  note: the model endorsed the deal's own lead EVERY time it answered — a "
                      "real result (the ranking already picks what the model would), and it means "
                      "the arm's clue TEXT should match the baseline's. Check that before believing it.")
            for anchor_, rung, _idx, name, dflt, _ok, _off, _rk, _or in over:
                print(f"     {anchor_} [{rung}]  {name}   over   {dflt}")
        unparsed = [r for r in clue_picks if not r[5]]
        if unparsed and parsed:
            print(f"  {len(unparsed)} fell back (the deal's lead is OURS, not the model's): "
                  + ", ".join(f"{a} [{r}]" for a, r, *_ in unparsed))

        # ── S105b — THE CONTROL: does the pick track POSITION on the page, or RANK in our deal? ──
        #
        # Unshuffled these are the same number and the question is unanswerable, which is what the
        # first arm batch discovered the hard way (0/22 agreeing with the ranking AND 11/22 taking
        # the last item — one observation wearing two hats). Shuffled they are independent, so the
        # comparison below is the whole experiment.
        shuffled = [r for r in parsed if r[8] is not None and len(r[6]) > 1]
        if shuffled:
            def norm(v, n):
                return v / (n - 1)
            pos = [norm(r[2], len(r[6])) for r in shuffled]
            rnk = [norm(r[7], len(r[6])) for r in shuffled]
            mp, mr = sum(pos) / len(pos), sum(rnk) / len(rnk)
            last_pos = sum(1 for r in shuffled if r[2] == len(r[6]) - 1)
            print(f"  SHUFFLED CONTROL  n={len(shuffled)}"
                  f"   mean POSITION on page {mp:.2f}   mean RANK in our deal {mr:.2f}"
                  f"   (0.50 = no preference)")
            print(f"    position histogram {dict(sorted(Counter(r[2] + 1 for r in shuffled).items()))}"
                  f"   ·   last shown {last_pos}/{len(shuffled)}")
            print(f"    rank histogram     {dict(sorted(Counter(r[7] + 1 for r in shuffled).items()))}")
            # Deliberately descriptive rather than a significance test: n is small and the call is a
            # human's. What is printed is the one comparison that cannot be made without the shuffle.
            if mp > 0.65 and mr <= 0.60:
                print("    ⇒ tracks POSITION, not rank — the arm is a list-position artefact and the "
                      "'beats our ranking' result from the unshuffled batch does not survive.")
            elif mr > 0.65 and mp <= 0.60:
                print("    ⇒ tracks RANK, not position — a real preference for the TAIL of our deal, "
                      "i.e. our sitelink lead is the wrong item and the model is right to skip it.")
            elif mp > 0.65 and mr > 0.65:
                print("    ⇒ BOTH are high, which the shuffle should have made impossible. Suspect "
                      "the permutation is not reaching the prompt — check pick_order against the feed.")
            else:
                print("    ⇒ neither axis is strongly preferred: the pick looks content-driven "
                      "(or noisy). Read the chosen items, not the histograms.")

    # ── S108 — THE UNIT IMAGE CHANNEL, ON ITS OWN ROWS ──────────────────────────────────────────
    #
    # The plan pre-registered six ([`image-channel`](../docs/plans/image-channel.md)) and **three of
    # them are not computable from a record**, so they are printed as material for the human read
    # rather than as counts. Saying which is which is the point: *a pre-registered check nobody can
    # compute is not a check* (S98), and it would be very easy to run an image batch, print the four
    # rows below, and report a pass on the two that decide whether the channel is any good.
    if unit_images:
        served = [u for u in unit_images if u[8]]
        print()
        print(f"UNIT IMAGE       {len(served)} served / {len(unit_images)} fetched   "
              f"by rung {dict(unit_image_rungs) or 'none'}")

        # ── degrade: WHICH property answered, and how confident the pick was ─────────────────────
        props = Counter(u[3] for u in unit_images)
        print(f"  degrade        {dict(sorted(props.items()))}   "
              "(P41 flag → P94 arms → P237 seal; anything past P41 is the chain firing)")
        if set(props) <= {"P41"}:
            # S106's rule, pointed at this session's own fallback: a control nobody exercised has no
            # denominator, and "no P94 row" is what a WORKING fallback and a BROKEN one both look
            # like on disk. Uttarakhand and Yunnan are the corpus's two cases and neither was drawn.
            print("  ⇒ every unit answered on P41, so the P94/P237 fallback is RECORDED but "
                  "UNEXERCISED — it is not proven by this batch, only unneeded by it.")
        chose = [u for u in unit_images if (u[6] or 1) > 1]
        if chose:
            print(f"  !! {len(chose)} pick(s) had more than one CURRENT value, so the rule chose "
                  "arbitrarily rather than resolving: "
                  + ", ".join(f"{u[2]} ({u[6]})" for u in chose))

        # ── placement: which rung, at which index, and had that rung anything else to say ────────
        #
        # THE row, and it is a join: an image at a rung with no served text clue filled SILENCE, and
        # one at a rung that spoke is a second clue in a slot that was empty before this session.
        text_rungs = {(sid, r) for sid, r in text_rung_keys}
        filled_silence = [u for u in served if (u[9], u[1]) not in text_rungs]
        beside_text = [u for u in served if (u[9], u[1]) in text_rungs]
        print(f"  placement      {len(filled_silence)} filled a rung that said NOTHING   "
              f"{len(beside_text)} sat after a text clue at the same rung")
        idx = Counter(u[7] for u in served)
        if all(u[7] is None for u in served):
            # S108 — the clue-only batch serves nothing to anybody, so there is no index to report.
            # Printing `{None: 42}` would read as a measured distribution of a field that was never
            # written; the honest value is UNREAD, and the played game is what fills it (S95).
            print("  clue index     UNREAD — no clue in this batch was served to a player, so the "
                  "ORDER a player meets them in is not on disk. Needs a played game.")
        else:
            print(f"  clue index     {dict(sorted(idx.items(), key=lambda kv: (kv[0] is None, kv[0])))}"
                  "   (0 = the rung's first clue; 1 = after the text clue)")
        for u in served:
            if u[7] is not None and u[7] == 0 and (u[9], u[1]) in text_rungs:
                print(f"  !! {u[0]} [{u[1]}]: the image was the FIRST clue at a rung that also had a "
                      "text clue — the placement rule says text first")

        # ── the arrow-only rung: PROJECTED, not observed, and the read must say so ───────────────
        if filled_silence:
            print("  ⇒ the arrow-only case is OBSERVED in this batch, not projected: "
                  + ", ".join(f"{u[0]} [{u[1]}] {u[2]}" for u in filled_silence))
        else:
            print("  note: no image fired at a silent rung in this batch. S100's 5-of-27 thin-unit "
                  "figure is a PROBE figure, not this corpus's rate — the units it counted have not "
                  "been drawn, so the arrow-only case remains PROJECTED.")

        # ── repeat: within a game, and across the batch ──────────────────────────────────────────
        in_game = Counter()
        for u in unit_images:
            in_game[(u[9], u[4])] += 1
        twice = [k for k, n in in_game.items() if n > 1]
        across = Counter(u[4] for u in served)
        repeated = {f: n for f, n in across.items() if n > 1}
        print(f"  repeat         within a game {len(twice)}   "
              f"across the batch {repeated or 'none'}")
        if twice:
            print("  !! the same file served twice in one game: "
                  + ", ".join(f"{sid} — {f}" for sid, f in twice))

        # ── the two rows a record CANNOT answer ──────────────────────────────────────────────────
        print("  ?? DOES IT RESOLVE THE UNIT, and DOES IT RESOLVE IT TOO FAST — neither is "
              "computable here. Both are questions about a PLAYER, and this is what was served:")
        for u in served:
            print(f"       {u[0]} [{u[1]}] {u[2]}: {u[4]}")
    elif clues_served:
        # The blind-instrument guard, pointed at this session's own channel: a batch from a build
        # without it, or one where every unit lacked all three properties, look identical on disk
        # unless the reader distinguishes them.
        print("UNIT IMAGE       no image row on any record — either the build predates S108 or no "
              "drawn unit had a P41/P94/P237. UNREAD, not 'the channel served nothing'.")

    # ── S109 — THE TOWN IMAGE CHANNEL: text AND a picture, so its denominator is the town clue ──
    #
    # Four of its six pre-registered rows are computable and **two are not** — the blurred state is a
    # UI read and *does revealing end the game* is a question about a player. They are printed as
    # material, never as a count: a pre-registered check nobody can compute is not a check (S98), and
    # this batch would otherwise report four green rows on a channel whose two hard questions nobody
    # looked at.
    if town_images or town_image_rows:
        served = [t for t in town_images if t[8]]
        pct = f"{100 * len(served) / town_image_rows:.0f}%" if town_image_rows else "n/a"
        print()
        print(f"TOWN IMAGE       {len(served)} served with a picture / {town_image_rows} town clues "
              f"served = {pct}   (projection: 59%, 1.29 a game)")
        if len(town_images) > len(served):
            print(f"  unserved       {len(town_images) - len(served)} generated with a picture and "
                  "never reached the player — the town rung deals three slices and serves two, so "
                  "this is supply MINUS what a player saw, not a defect")

        # ── which source answered ───────────────────────────────────────────────────────────────
        src = Counter(t[2] for t in served)
        print(f"  source         {dict(sorted(src.items()))}   (predicted 28% pin / 24% listing; a "
              "listing's id has been on disk since S81 and read by nothing until now)")
        if "listing" not in src:
            # The S106 rule: a control nobody exercised has no denominator. No listing row and a
            # BROKEN listing path look identical on disk.
            print("  ⇒ no listing answered in this batch, so `Listing.wikidata` — a quarter of the "
                  "supply — is RECORDED but UNEXERCISED, not disproven.")

        # ── did the picture match what the clue said ────────────────────────────────────────────
        #
        # This is the row the key was chosen for, and it is only PARTLY computable: `named` says the
        # clue printed the item's name, so the picture is provably the sentence's subject. `not
        # named` is case B — it named nothing the string test could see, so no mismatch is POSSIBLE,
        # but whether the words were about that item is a human read.
        a = [t for t in served if t[3] is True]
        b = [t for t in served if t[3] is False]
        print(f"  keying         {len(a)} of the item the clue NAMED (case A, mismatch impossible)   "
              f"{len(b)} of the item it was FED after naming nothing (case B, needs the human read)")
        for t in b:
            print(f"       {t[0]}: {t[4]!r} of {t[1]!r} — read the clue, does it describe this?")
        chose = [t for t in served if (t[6] or 1) > 1]
        if chose:
            print(f"  !! {len(chose)} pick(s) had more than one CURRENT P18, so the rule chose "
                  "arbitrarily: " + ", ".join(f"{t[1]} ({t[6]})" for t in chose))

        # ── the no-image path ───────────────────────────────────────────────────────────────────
        silent = town_image_rows - len(served)
        print(f"  no picture     {silent} town clue(s) served text alone — the designed behaviour "
              "for the ~20% zero, and there is no fallback to the town's lead photo (it is already "
              "in the opener)")

        # ── the two rows a record cannot answer ─────────────────────────────────────────────────
        tapped = [t for t in served if t[10]]
        print(f"  revealed       {len(tapped)}/{len(served)} blurred pictures were tapped")
        if not served:
            pass
        elif not tapped:
            print("  ?? nobody tapped. In a BATCH that is honest — there is no player. In a PLAYED "
                  "game it is one of the two answers to *does the blurred state read as a clue*.")
        print("  ?? DOES THE BLURRED STATE READ AS A CLUE, and DOES REVEALING END THE GAME — "
              "neither is computable here. The town rung IS the answer, so the second is this "
              "channel's leak question. What was served:")
        for t in served:
            print(f"       {t[0]}: {t[4]!r} of {t[1]!r} ({t[2]})")
    elif clues_served:
        # The blind-instrument guard, same shape as the unit channel's above.
        print("TOWN IMAGE       no town-image row on any record — either the build predates S109, "
              "no fed item carried a QID, or none of them had a P18. UNREAD, not 'served nothing'.")

    if clue_headers:
        tok = Counter(t for _, _, ts in clue_headers for t in ts)
        print(f"HEADER RESIDUE   {len(clue_headers)}/{len(clues_served)} feeds carry a bare "
              f"subheading token   {dict(sorted(tok.items()))}   (by design, not a defect on its own)")
    # ── S103: did the S102 rail widening fire, and did it hold? ──────────────────────────────────
    if clues_untyped:
        print(f"  ?? {len(clues_untyped)} upper-rung clue(s) carry no typed_forbidden — *did the "
              f"S102 rail widening fire* is UNREAD for them, not 'it found nothing': "
              f"{sorted(set(clues_untyped))}")
    if clue_typed:
        fired = [r for r in clue_typed if r[2]]
        terms = Counter(t for _, _, ts, _, _ in clue_typed for t in ts)
        print(f"TYPED FORBIDDEN  {len(fired)}/{len(clue_typed)} rungs supplied their own typed terms"
              f"   {dict(sorted(terms.items()))}")
        breached = [r for r in clue_typed if r[3] or r[4]]
        for anchor_, rung, _, in_feed, in_clue in breached:
            where = []
            if in_feed:
                where.append("FEED (the strip missed it): " + " · ".join(in_feed))
            if in_clue:
                where.append("CLUE (it reached a player): " + " · ".join(in_clue))
            print(f"  !! {anchor_} [{rung}]  {'   '.join(where)}")
        if not fired:
            # No tick here, deliberately: a green result on a batch with nothing to check reads as
            # "the widening held" when what happened is "the widening was never asked" (S98).
            print("  note: every rung in this batch supplied an EMPTY typed set, so the widening is "
                  "RECORDED but UNEXERCISED — a unit with no P36/P38 of its own proves nothing "
                  "about one that has them (S102: Hawaii and Hungary, neither drawn).")
        elif not breached:
            print("  ✓ no typed term appears in a fed slice or in a clue — the strip and the scan "
                  "agree, which is the invariant the shared `leakRegex` exists to make structural")
    if clues_served and not clues_unsliced:
        print("  NOTE two known weld classes are NOT lexically detectable and stay a HUMAN-READ item: "
              "a CAPTION welded to the next paragraph (Canada's Beavertail/Ottawa, Florida's orange "
              "grove — both read as grammatical prose), and a subheading welded to a TRUNCATED "
              "sentence (Ein Gedi's `History. Until the Middle Ages`). Absence above is not absence.")
    if clues_served:
        # S99 — split BY RUNG. The country rung's clue is fed one typed fact and the town's is dealt
        # two listings, so pooling them moves `grounded` and the word spread at once and attributes
        # the change to neither. The S98 baselines every row below is read against are TOWN-only
        # numbers (grounded 20/25, median 67 w), so a combined figure is not comparable to them.
        # S100 — `named` is None above the town rung and that is not a zero. The fed "item" there is
        # a SOURCE ARTICLE whose name is the answer, so a naming count could only ever reward a leak
        # and it is not computed at all. Counting a null as ungrounded would print a red grounding
        # figure for every country and region clue on a healthy build.
        def grounding(rows):
            scored = [c for c in rows if c[3] is not None]
            if not scored:
                return "grounding n/a (nothing nameable was fed)"
            return f"grounded (named >=1 fed item) {sum(1 for c in scored if c[3] >= 1)}/{len(scored)}"

        for rung in sorted({c[1] for c in clues_served}):
            at = [c for c in clues_served if c[1] == rung]
            words = sorted(c[6] for c in at)
            print(f"  [{rung}] served {len(at)}   {grounding(at)}"
                  f"   words min {words[0]} median {words[len(words)//2]} max {words[-1]}")
        words = sorted(c[6] for c in clues_served)
        print(f"  all rungs: {grounding(clues_served)}   "
              f"words min {words[0]} median {words[len(words)//2]} max {words[-1]}")
        print(f"  gate retried  {len(clues_retried)}/{len(clues_served)}"
              + (f"  {clues_retried}" if clues_retried else ""))
        # ── S98: did the player wait? ────────────────────────────────────────────────────────────
        #
        # The session's headline. S97 measured a median 33 s per clue, in game, with the Commit
        # button held; pre-generation should put nearly all of these at ~0. A clue that WAS waited
        # for is the honest case where the player got there before the prefetch did — not a failure,
        # but the number that says whether "nobody waits" is true or aspirational.
        if clues_untimed:
            print(f"  ?? {len(clues_untimed)} clue(s) predate S98 and carry no wait — UNREAD, not "
                  f"instant: {sorted(set(clues_untimed))}")
        if clue_waits:
            w = sorted(clue_waits)
            instant = sum(1 for x in w if x < 1000)
            print(f"  WAITED  median {w[len(w)//2] / 1000:.1f}s  max {w[-1] / 1000:.1f}s   "
                  f"served without a wait (<1s) {instant}/{len(w)}   (S97 baseline: 0/22, median 33s)")
        if pre_s98:
            print(f"  ?? pre-generation is UNREAD on {len(pre_s98)} clue(s) — these records predate S98")
        else:
            print(f"  pre-generated  {clues_pregenerated}/{len(clues_served)}"
                  + ("   (the rest fell through to the inline degrade)"
                     if clues_pregenerated < len(clues_served) else ""))
    if clues_unused:
        # The cost side of the same coin: generations spent on clues the game never got to.
        print(f"  · {len(clues_unused)} clue(s) pre-generated and never reached the player — the "
              f"architecture's cost, not a failure")
    # S98 — 0 by construction under the partition. On a pre-S98 batch it is not a break, it IS the
    # S97 architecture: the newness rule subtracted what a clue NAMED, and a clue can spend an item
    # by describing it, after which the item returns to the head of the next pool. Run this reader
    # over `docs/test-results/session-97/ladder-batch` and it reproduces the finding: 19 items, with
    # Boston's Adams National Historical Park fed three times.
    if clue_item_repeats:
        verdict = ("the S97 architecture, which this measures retrospectively"
                   if pre_s98 else "the partition is BROKEN — this is 0 by construction")
        print(f"  !! {len(clue_item_repeats)} item(s) fed to more than one clue in the same game — "
              f"{verdict}:")
        for anchor, item, n in clue_item_repeats[:12]:
            print(f"     {anchor}: '{item}' fed {n}×")
        if len(clue_item_repeats) > 12:
            print(f"     … and {len(clue_item_repeats) - 12} more")
    if clue_items_burned:
        print(f"  · {len(clue_items_burned)} item(s) fed to two clues that were both DROPPED — "
              f"generations spent twice on material that failed twice (not a repeat any player saw):")
        for anchor, item, n in clue_items_burned[:6]:
            print(f"     {anchor}: '{item}' attempted {n}×")
    if clue_item_repeats:
        pass
    elif clues_served:
        print("  partition holds: no SERVED item was fed to two clues in one game.")
        ungrounded = [c for c in clues_served if c[3] is not None and c[3] < 1]
        if ungrounded:
            # Not a defect list — the honest reading is that these are either mush or, worse, a
            # PARAPHRASE of a fed place, which S84 measured becoming a false pin.
            print(f"  !! {len(ungrounded)} clue(s) named nothing they were fed (gate kept them after "
                  f"a retry):")
            for anchor, rung, text, _, fed, _, _ in ungrounded:
                print(f"     {anchor} [{rung}] fed {fed}: {text[:90]}")
    if clues_dropped:
        why = Counter(note for _, _, note in clues_dropped)
        print(f"  ⊘ {len(clues_dropped)} clue(s) attempted and NOT served: {dict(why)}")
    # ── S127 — THE DROP'S REASON, SPLIT AT THE BOUNDARY THAT USED TO DESTROY IT ─────────────────
    if drop_shapes or drops_unlogged:
        logged = sum(drop_shapes.values())
        print(f"  WHY A DROP DROPPED  {logged} row(s) with an attempt log, "
              f"{drops_unlogged} without (pre-S127 or pool-empty — UNREAD, not zero)")
        for shape, n in drop_shapes.most_common():
            print(f"     {n:4d}  {shape}")
        if drop_throws:
            # THE row this instrument was built for. S123 caught this model's guardrail shipping as
            # the persona; a refusal arriving as a throwable was previously indistinguishable from a
            # context-window error and from an empty completion.
            print("     — what threw:")
            for detail, n in drop_throws.most_common():
                print(f"       {n:4d}  {detail}")
        # The pre-registered second half: 100% of the drops were TOWN before the split, and a
        # concentration that survives it means something different from one that does not.
        for outcome, rungs in sorted(drop_rungs_by_outcome.items()):
            print(f"     — {outcome} by rung: {dict(rungs)}")
    if served_retry_shapes:
        print(f"  RETRIED AND SERVED  {sum(served_retry_shapes.values())} served clue(s) spent more "
              f"than one attempt:")
        for shape, n in served_retry_shapes.most_common():
            print(f"     {n:4d}  {shape}")
    if clues_leaked:
        print(f"  !! {len(clues_leaked)} SERVED clue(s) leaked — the one hard invariant:")
        for anchor, rung, leaked, text in clues_leaked:
            print(f"     {anchor} [{rung}] {leaked}: {text[:90]}")
    # S95 Build 1 — the map constraint. A refusal costs the player nothing, so this is not a failure
    # count; it is how often the board actually narrowed the search rather than merely describing it.
    by_rung = Counter(r[1] for r in refusals)
    print(f"PINS REFUSED     {sum(by_rung.values())} ({dict(by_rung) or 'none'})")
    if refusals:
        for anchor, rung, where in refusals[:12]:
            print(f"    {anchor:32s} {where or '—':38s} outside {rung}")
        if len(refusals) > 12:
            print(f"    … and {len(refusals) - 12} more")

    print("\nBANDS BY RUNG — the within-rung scale should SPREAD below the country rung.")
    print("  A rung whose bands are all FROZEN is a scale that is not doing its job.")
    order = ["BULLSEYE", "HOT", "WARM", "LUKEWARM", "COLD", "FROZEN"]

    def band_table(by_rung, label):
        print(f"  by {label}:")
        for rung in ("COUNTRY", "REGION", "TOWN"):
            c = by_rung.get(rung)
            if not c:
                continue
            total = sum(c.values())
            cells = "  ".join(f"{b}:{c[b]}" for b in order if c.get(b))
            print(f"    {rung:8s} n={total:3d}   {cells}")

    band_table(band_by_rung, "the rung the PLAYER stood on (the guess counter)")
    if voiced_by_rung:
        # S95 — the same guesses grouped by the rung they were DESCRIBED at. The two tables are
        # identical only when no guess ever failed above the player's position.
        band_table(voiced_by_rung, "the rung the guess was VOICED at (the description)")

    # ── S95: the wrong-country check, the S94 finding as an instrument ────────────────────────────
    print("\nWRONG-COUNTRY PINS — a pin outside the answer's country, whatever rung was reached.")
    if uncheckable:
        print(f"  !! NOT CHECKED for {len(uncheckable)} of {len(recs)} game(s): no `match_key` on the "
              f"country rung, so these records predate S95 and there is nothing to compare a pin to.")
        print(f"     {', '.join(uncheckable[:6])}{' …' if len(uncheckable) > 6 else ''}")
    if not wrong_country and not uncheckable:
        print("  none in this batch. (Not necessarily good news: if the map constraint is live, a "
              "pin outside the unit should be REFUSED, so check it was bounced and not just absent.)")
    elif wrong_country:
        print(f"  {len(wrong_country)} of {sum(len(d.get('guesses') or []) for _, d in recs)} guesses.")
        for anchor, cc, voiced, band, km in wrong_country:
            print(f"    {anchor:32s} pin in {cc:4s} {band:8s} {km:>9s}  voiced at {voiced}")
    if wrong_country_misdescribed:
        print(f"  !! {len(wrong_country_misdescribed)} of them were described BELOW the country rung "
              f"— the S94 bug (10 of 25 on the S94 clean batch). Each was told it was a near miss:")
        for anchor, cc, voiced, verdict in wrong_country_misdescribed:
            print(f"    {anchor} — pin in {cc}, voiced at {voiced}: {verdict[:100]}")
    elif wrong_country:
        print("  all of them were voiced at COUNTRY — the S95 routing is holding.")
    print(f"  below-country verdicts this batch: {below_country_verdicts}")


if __name__ == "__main__":
    if len(sys.argv) < 2:
        sys.exit(__doc__)
    main(pathlib.Path(sys.argv[1]))
