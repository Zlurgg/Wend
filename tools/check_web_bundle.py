#!/usr/bin/env python3
"""Does the web bundle hold any of the method? (plan `web-generator-kmp` §3b, S137's F3 made permanent)

    tools/check_web_bundle.py web/build/dist/js/productionExecutable

Regenerates its probes from source on every run: each literal segment of 24+ characters in
`BonsaiPrompts.kt` and `Prompts.kt`, and the rail and persona names (the bare `Pip` in `web.js` only: the page names it). Exit 0 needs zero probe hits, zero
`@js-joda`, zero `io.ktor`, no `.map` file (a source map embeds the Kotlin sources, S140), AND every control found (the band names, every `@JsExport`, every game-rules literal segment), so a broken
instrument or an empty dist cannot read as a pass (S102). Exit 1 prints what failed.

WHAT THIS CANNOT SEE: a prompt built from segments under 24 characters, a string the bundler encoded in a
way `normalise` does not undo, or prose that is sensitive and lives outside those two files.
"""
import glob
import os
import re
import sys

ROOT = "shared/src/commonMain/kotlin/uk/co/zlurgg"
PROMPTS = [f"{ROOT}/narrator/BonsaiPrompts.kt", f"{ROOT}/harness/Prompts.kt"]
RAILS = f"{ROOT}/game/ArmRails.kt"
SCORING = "game-rules/src/commonMain/kotlin/uk/co/zlurgg/game/GuessScoring.kt"
RUNG_COPY = "game-rules/src/commonMain/kotlin/uk/co/zlurgg/game/RungCopy.kt"
EXPORTS = "web/src/jsMain/kotlin/uk/co/zlurgg/game/WebRules.kt"
MIN_SEGMENT = 24
MIN_PROBES = 220  # 233 at S140; far fewer means the extraction broke.
BANNED = ["@js-joda", "io.ktor"]


def literals(source):
    """Every Kotlin string literal's content, comments skipped. Raw strings keep their newlines."""
    found, i, n = [], 0, len(source)
    while i < n:
        if source.startswith("//", i):
            i = source.find("\n", i) if "\n" in source[i:] else n
        elif source.startswith("/*", i):
            i = source.index("*/", i) + 2
        elif source.startswith('"""', i):
            end = source.index('"""', i + 3)
            found.append(source[i + 3:end])
            i = end + 3
        elif source[i] == '"':
            j = i + 1
            while source[j] != '"':
                j += 2 if source[j] == "\\" else 1
            found.append(source[i + 1:j])
            i = j + 1
        elif source[i] == "'":
            i = source.index("'", i + 2 if source[i + 1] != "\\" else i + 3) + 1
        else:
            i += 1
    return found


def segments(literal):
    """The stretches of a literal with no interpolation or line break in them."""
    text = literal.replace('\\"', '"').replace("\\'", "'").replace("\\$", "$")
    parts = re.split(r"\$\{[^}]*\}|\$\w+|\\[ntr]|\n", text)
    return [p.strip() for p in parts if len(p.strip()) >= MIN_SEGMENT]


def normalise(text):
    """Undo what a JS bundler does to a string's spelling."""
    text = re.sub(r"\\u([0-9a-fA-F]{4})", lambda m: chr(int(m.group(1), 16)), text)
    return text.replace("\\'", "'").replace('\\"', '"').replace("\\n", "\n")


def read(path):
    with open(path, encoding="utf-8", errors="ignore") as f:
        return f.read()


def rail_names():
    source = read(RAILS)
    names = set(re.findall(r'@SerialName\("(\w+)"\)', source))
    prompts = read(PROMPTS[1])
    names.update(re.findall(r'^\s+[A-Z_]+\("([^"]+)"\)', prompts, re.M))  # Persona's display names
    return names


# S143: the bare character name is probed in the COMPILED rules only. The page's own copy (index.html, game.js)
# names Pip by design (the site is *Where Pip Went*); in Kotlin's output it would mean a prompt got through.
KOTLIN_ONLY = ["Pip"]
KOTLIN_BUNDLE = "web.js"


def main():
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    dist = sys.argv[1]
    files = [p for p in glob.glob(f"{dist}/**", recursive=True) if os.path.isfile(p)]
    code = [p for p in files if p.endswith((".js", ".mjs"))]
    everything = normalise("\n".join(read(p) for p in files))
    script = normalise("\n".join(read(p) for p in code))

    probes = sorted({s for path in PROMPTS for lit in literals(read(path)) for s in segments(lit)})
    rails = sorted(rail_names())
    bands = re.search(r"enum class DistanceBand.*?\{(.*?);", read(SCORING), re.S).group(1)
    controls = re.findall(r"^\s+([A-Z]+)\(", bands, re.M) + re.findall(r"@JsExport\s+fun (\w+)", read(EXPORTS))
    # Text that MUST be there, found by the same path as the probes, so a bundler that re-encodes strings fails loudly.
    controls += sorted({s for path in (SCORING, RUNG_COPY) for lit in literals(read(path)) for s in segments(lit)})

    hits = [p for p in probes if p in everything]
    rail_hits = [r for r in rails if re.search(rf"\b{re.escape(r)}\b", everything)]
    kotlin = [p for p in code if os.path.basename(p) == KOTLIN_BUNDLE]
    rail_hits += [r for r in KOTLIN_ONLY if re.search(rf"\b{r}\b", normalise("\n".join(read(p) for p in kotlin)))]
    banned = [b for b in BANNED if b in everything]
    maps = [p for p in files if p.endswith(".map")]
    missing = [c for c in controls if c not in script]

    print(f"files {len(files)} ({len(code)} script, {len(script) // 1024} KB)")
    print(f"prompt probes  {len(hits)}/{len(probes)}")
    print(f"rail/persona   {len(rail_hits)}/{len(rails) + len(KOTLIN_ONLY)}  {rail_hits}  (bare name in {KOTLIN_BUNDLE} only)")
    print(f"banned         {len(banned)}/{len(BANNED)}  {banned}")
    print(f"source maps    {len(maps)}  {maps}")
    print(f"controls found {len(controls) - len(missing)}/{len(controls)}  missing {missing}")
    for hit in hits[:20]:
        print(f"  HIT: {hit[:100]}")

    broken = len(probes) < MIN_PROBES or not code or not controls or missing or not kotlin
    if broken:
        print(f"BROKEN INSTRUMENT: probes {len(probes)} (floor {MIN_PROBES}), scripts {len(code)}, missing controls {missing}")
    if broken or hits or rail_hits or banned or maps:
        sys.exit(1)
    print("PASS")


if __name__ == "__main__":
    main()
