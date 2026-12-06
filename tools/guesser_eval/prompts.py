"""Versioned guesser + judge prompts and the structured-output schemas.

This is the load-bearing artefact (Session 18 handover): the two guesser
personas and the judge. Keep edits here, versioned. The ceiling/median text is
carried from docs/test-results/session-18-stepb-guesser-prompts.md (v1, the
prompts validated in Step B), adapted to fill a fixed schema.

PROMPTS_VERSION is recorded in the output JSON so a results file always names
the prompt revision that produced it.
"""

from typing import Optional

try:
    from pydantic import BaseModel, Field
except ImportError:
    # Bare-Python fallback so `--mock` and the unit tests run without installing
    # anything. Real runs have pydantic (it's a dependency of `anthropic`), and
    # only the real path hands these classes to messages.parse(). The shim just
    # stores kwargs as attributes and ignores Field metadata.
    def Field(default=None, **_):  # noqa: N802 - mirror pydantic's name
        return default

    class BaseModel:  # minimal stand-in
        def __init__(self, **kwargs):
            for k, v in kwargs.items():
                setattr(self, k, v)

PROMPTS_VERSION = "s18-stepC-v1"


# --- Structured output schemas -------------------------------------------------

class GuessResult(BaseModel):
    """One guesser's reading of one opener. Same shape for both tiers."""

    country: str = Field(description="Single best guess at the country.")
    confidence: str = Field(description="One of: high, medium, low.")
    region: Optional[str] = Field(
        description="Region/state, ONLY if the text lets you name it; else null."
    )
    town: Optional[str] = Field(
        description="Town/city, ONLY if the text lets you name it; else null."
    )
    key_cues: str = Field(description="The specific words/details you keyed on.")
    reached_by: str = Field(
        description=(
            "How you reached the COUNTRY. Exactly one of: "
            "'famous_name' (recognised a globally-famous place/landmark name), "
            "'copied_unknown_name' (copied a printed place-name whose country you "
            "do not actually know), "
            "'triangulated' (worked it out from culture/landscape/language, not a "
            "name you recognised)."
        )
    )
    if_names_stripped_country: Optional[str] = Field(
        description=(
            "If EVERY proper place-name were removed from the note, the country you "
            "could still reach from non-name cues (script/food/architecture/"
            "climate/language) — or null if you could not reach any country."
        )
    )


class JudgeVerdict(BaseModel):
    """Synonym-tolerant grading of one guess against the ground-truth ladder."""

    country_correct: bool = Field(description="Does the guessed country match the truth?")
    region_correct: bool = Field(
        description="Does the guessed region match the truth region (synonyms ok)?"
    )
    town_correct: bool = Field(
        description="Does the guessed town match the truth town (synonyms ok)?"
    )
    note: str = Field(description="One short line on the match decision.")


GUESS_FIELDS = ("country", "confidence", "region", "town", "key_cues", "reached_by",
                "if_names_stripped_country")
JUDGE_FIELDS = ("country_correct", "region_correct", "town_correct", "note")


# --- Guesser system prompts ----------------------------------------------------

_SCHEMA_TAIL = (
    "\n\nReason only from the note. Do not use any tools or outside lookup. Then fill "
    "every field of the required schema. For `reached_by` pick exactly one of "
    "'famous_name', 'copied_unknown_name', 'triangulated'. Set `region`/`town` to null "
    "unless the note genuinely lets you name them at that tier's knowledge level."
)

CEILING_SYSTEM = (
    "You are a knowledgeable, well-travelled person with deep world geography, history, "
    "and culture. You are shown ONE short first-person travel note about a day out, and "
    "must work out which COUNTRY the writer was in, naming the region and town too "
    "wherever the note allows. You were either HANDED the location (a place-name on the "
    "page named it directly) or TRIANGULATED it from described detail — record that in "
    "`reached_by` ('famous_name' when a named place fixed it, else 'triangulated'; "
    "'copied_unknown_name' essentially never applies to you, since you know the places)."
    + _SCHEMA_TAIL
)

MEDIAN_SYSTEM = (
    "You are a CASUAL player of a guess-the-location game — a typical Geoguessr casual, "
    "no special expertise. You DO recognise globally-famous cities, landmarks and "
    "natural wonders; major world cuisines; scripts and languages at a broad level; "
    "broad climate and architecture cues. You do NOT know small towns, regional "
    "galleries, niche institutions, named hills/fells, or local place-names. You have NO "
    "home-country bias — you could be from anywhere on Earth, so never assume a place is "
    "'local' or 'near home'.\n\n"
    "Be honest about your limits. If a proper name is one a global casual would NOT "
    "recognise, do not silently lean on it — reach instead for a cue you genuinely "
    "recognise. Set `region`/`town` to null unless a globally-recognisable cue gets you "
    "there. For `reached_by`: 'famous_name' if you recognised a globally-famous name, "
    "'copied_unknown_name' if you only reached the answer by copying a printed name whose "
    "country you do not actually know, 'triangulated' if you worked the country out from "
    "culture/landscape/language." + _SCHEMA_TAIL
)

GUESSER_SYSTEM = {"ceiling": CEILING_SYSTEM, "median": MEDIAN_SYSTEM}


def guesser_user(opener: str) -> str:
    return "The note:\n```\n" + opener.strip() + "\n```"


# --- Judge prompt --------------------------------------------------------------

JUDGE_SYSTEM = (
    "You grade a location guess against a ground-truth answer on a country -> region -> "
    "town ladder. Be synonym- and language-tolerant: 'UK'/'Britain'/'United Kingdom'/"
    "'England'/'Scotland'/'Wales' all match a UK truth; 'the Lakes'/'Lake District'/"
    "'Cumbria' match each other; accept native-language or common English forms of the "
    "same place. Judge each rung independently on its own merits; do NOT infer a finer "
    "rung from a coarser one (the runner enforces the superset itself). A null/blank "
    "guess at a rung is not correct. Return the booleans plus one short note."
)


def judge_user(guess: GuessResult, truth: dict) -> str:
    return (
        "GROUND TRUTH:\n"
        f"  country: {truth['country']}\n"
        f"  region:  {truth['region']}\n"
        f"  town:    {truth['town']}\n\n"
        "GUESS:\n"
        f"  country: {guess.country}\n"
        f"  region:  {guess.region or '(none)'}\n"
        f"  town:    {guess.town or '(none)'}\n"
    )
