#!/usr/bin/env python3
"""
Step 2 of the controllability pilot — assemble the training-corpus menus.

Source: the named-item Wikivoyage menus in the S16/S18 batch JSONs
(`runs/menus-named-raw.json`, 42 distinct (anchor,menu) pairs). Those name real
places ("Banksy", "York Minster") and their framing names the anchor. For the
pilot we want menus that are:

  - PLACE-WITHHELD and place-AGNOSTIC ("a wall with a famous stencil artwork"),
    so the trained model learns "a different writing style each time, for a story
    that could be from anywhere" rather than memorising Bristol/York;
  - CONSISTENT with the hand-written gold seed (same described-particular style),
    so few-shot / train / eval are one style and the milestone-0 baseline is reused.

So each named menu is rewritten by hand (the capable model makes the semantic
choice — feedback-ai-driven-choices) into faithful described particulars:
generic items (supermarkets, stadiums) dropped, anything not honestly describable
dropped rather than fabricated (step-5 grounding filter is the backstop).

2 place-agnostic variants per place-type x 12 types = 24 training menus. Near-dup
within-anchor variants are intentionally NOT kept (they invite place-memorisation).
The 4 gold-seed menus (m1-m4) stay HELD OUT for the A/B — not emitted here.

Output: docs/plans/pilot-corpus/menus.jsonl  (committed; small curated artifact)
"""
from __future__ import annotations
import json
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
OUT = REPO / "docs/plans/pilot-corpus/menus.jsonl"

HEADER = "MENU (place withheld):\n"

# (anchor_type, source_anchor, [described place-withheld items])
MENUS: list[tuple[str, str, list[str]]] = [
    ("harbour-city", "Bristol harbourside", [
        "A famous stencilled street-artwork on a city wall",
        "A workshop blowing deep-blue glassware by hand",
        "A disused suburban airfield",
        "A small passenger ferry across the harbour",
        "A guided walking tour of the port's pirate history",
        "An indoor climbing centre in a converted church",
        "A covered shopping quarter in the centre",
        "An aviation museum built around a retired Concorde",
    ]),
    ("harbour-city", "Bristol harbourside", [
        "A famous stencilled street-artwork on a city wall",
        "A workshop blowing deep-blue glassware by hand",
        "A small passenger ferry across the harbour",
        "A guided walking tour of the port's pirate history",
        "An aviation museum built around a retired Concorde",
        "A glass-roofed modern shopping arcade",
        "A working harbourside of quays and old warehouses",
        "A disused suburban airfield on the city's edge",
    ]),
    ("collegiate-river-city", "Cambridge", [
        "A towering late-Gothic college chapel with fan vaulting",
        "A slow river winding behind the colleges",
        "Flat-bottomed boats you push along with a pole",
        "Riverside meadows leading to a famous tea-garden village",
        "A broad street facing the grandest college",
        "A medieval university church with a climbable tower",
        "A cafe set inside a converted church",
        "A narrow street of college gates and bookshops",
    ]),
    ("collegiate-river-city", "Cambridge", [
        "A towering late-Gothic college chapel with fan vaulting",
        "A slow river winding behind the colleges",
        "Flat-bottomed boats you push along with a pole",
        "A broad street facing the grandest college",
        "A medieval university church with a climbable tower",
        "A narrow street of college gates and bookshops",
        "An open-air market square in the centre",
        "An old pub down a side lane",
    ]),
    ("coastal-art-town", "Cornwall / St Ives", [
        "A clifftop modern-art gallery above a surf beach",
        "A sculpture garden in a former artist's studio and home",
        "A working studio pottery, wheels and kilns",
        "A wide pale-sand beach with surfers out late",
        "A beachside cafe down on the sand",
        "A curving bay of turquoise water",
        "A low-beamed harbourside inn",
    ]),
    ("coastal-art-town", "Cornwall / St Ives", [
        "A clifftop modern-art gallery above a surf beach",
        "A sculpture garden in a former artist's studio and home",
        "A working studio pottery, wheels and kilns",
        "A wide pale-sand beach with surfers out late",
        "A beachside cafe down on the sand",
        "A small-batch coffee roastery",
        "A low-beamed harbourside inn",
        "A curving bay of turquoise water",
    ]),
    ("old-town-castle-city", "Edinburgh Old Town", [
        "A castle on a black volcanic crag above the city",
        "A long sloping cobbled medieval high street",
        "A blackened gothic former church with a tall spire",
        "A theatrical underground horror attraction",
        "A whisky-tasting visitor attraction",
        "A vintage clothing shop on a steep close",
        "A small contemporary print gallery",
        "A royal palace at the foot of the old street",
    ]),
    ("old-town-castle-city", "Edinburgh Old Town", [
        "A castle on a black volcanic crag above the city",
        "A long sloping cobbled medieval high street",
        "A royal palace at the foot of the old street",
        "A blackened gothic former church with a tall spire",
        "A tour of hidden underground closes beneath the street",
        "A whisky-tasting visitor attraction",
        "A rooftop brewpub in a converted building",
        "A basement comedy club",
    ]),
    ("walled-medina", "Fez", [
        "An ancient mosque-university, one of the oldest in the world",
        "A vast walled old city of covered alleys, closed to cars",
        "Open-air tanneries of round stone dye-pits",
        "An intricately tiled and carved Quranic school",
        "A second ornate medieval Quranic school",
        "The old city's steep main artery of stalls and workshops",
        "A gate-square at the edge of the old city",
        "Workshops glazing tiles and mosaic zellij",
    ]),
    ("walled-medina", "Fez", [
        "An ancient mosque-university, one of the oldest in the world",
        "A vast walled old city of covered alleys, closed to cars",
        "Open-air tanneries of round stone dye-pits",
        "An intricately tiled and carved Quranic school",
        "A second ornate medieval Quranic school",
        "The old city's steep main artery of stalls and workshops",
        "Workshops firing and glazing mosaic tilework",
        "A riverside square inside the walls",
    ]),
    ("temple-city", "Kyoto", [
        "A gold-leaf-covered pavilion reflected in a still pond",
        "A raked-gravel zen rock garden",
        "A moated former warlord's castle with creaking 'nightingale' floors",
        "A wooden temple on stilts over a forested hillside",
        "A silver-named pavilion in a moss garden",
        "A walled imperial palace and its grounds",
        "An old neighbourhood public bathhouse",
        "A film-set park staged as a feudal-era town",
    ]),
    ("temple-city", "Kyoto", [
        "A gold-leaf-covered pavilion reflected in a still pond",
        "A raked-gravel zen rock garden",
        "A moated former warlord's castle with creaking floors",
        "A wooden temple on stilts over a forested hillside",
        "A silver-named pavilion in a moss garden",
        "A zen temple with a borrowed-scenery landscape garden",
        "A walled imperial palace and its grounds",
        "An old neighbourhood public bathhouse",
    ]),
    ("lakeland-town", "Lake District / Keswick", [
        "A museum devoted to the history of the pencil",
        "A small-town museum and art gallery",
        "A working brewery offering tours",
        "A historic lakeside house with gardens",
        "A quarry and mining museum with old machinery",
        "A broad smooth fell looming over the town",
        "A low scrambly ridge popular with walkers",
        "A launch that cruises the lake between jetties",
    ]),
    ("lakeland-town", "Lake District / Keswick", [
        "A museum devoted to the history of the pencil",
        "A small-town museum and art gallery",
        "A working brewery offering tours",
        "A quarry and mining museum with old machinery",
        "A broad smooth fell looming over the town",
        "A low scrambly ridge popular with walkers",
        "A launch that cruises the lake between jetties",
        "A street of outdoor-gear shops and tearooms",
    ]),
    ("french-old-town", "Lyon", [
        "A white hilltop basilica overlooking the river city",
        "A renaissance quarter of cobbled lanes",
        "Covered passageways cutting secretly between the buildings",
        "A city-history museum in a renaissance mansion",
        "A vast park with a lake and a free zoo",
        "A modern concert auditorium",
        "A patisserie famous for pink praline tarts",
        "A brewpub busy with students",
    ]),
    ("french-old-town", "Lyon", [
        "A white hilltop basilica overlooking the river city",
        "A renaissance quarter of cobbled lanes",
        "Covered passageways cutting secretly between the buildings",
        "A city-history museum in a renaissance mansion",
        "A vast park with a lake and a free zoo",
        "An opera house under a black vaulted roof",
        "A patisserie famous for pink praline tarts",
        "A brewpub busy with students",
    ]),
    ("afro-colonial-port", "Salvador", [
        "A hilltop old town of pastel baroque churches and squares",
        "An art-deco public lift linking the upper and lower city",
        "A craft market in an old customs building",
        "A baroque church drowning in gold-leaf carving",
        "A church whose railings are tied with thousands of wish-ribbons",
        "A waterfront colonial manor housing modern art",
        "A vast street carnival of drumming blocos",
        "Grilled fish stews of the coast",
    ]),
    ("afro-colonial-port", "Salvador", [
        "A hilltop old town of pastel baroque churches and squares",
        "An art-deco public lift linking the upper and lower city",
        "A craft market in an old customs building",
        "A baroque church drowning in gold-leaf carving",
        "A church whose railings are tied with thousands of wish-ribbons",
        "A drink-and-fish bar out on a headland point",
        "A vast street carnival of drumming blocos",
        "Grilled fish of the coast",
    ]),
    ("mountain-railway-village", "Snowdonia / Llanberis", [
        "A deep slate-mine cavern tour underground",
        "A rack-and-pinion railway grinding to a mountain summit",
        "A narrow-gauge steam railway along a lake shore",
        "A narrow-gauge steam line through the hills",
        "A jagged rock peak with a famous summit step",
        "A busy walkers' path up the highest mountain",
        "A small harbour town at the line's end",
    ]),
    ("mountain-railway-village", "Snowdonia / Llanberis", [
        "A deep slate-mine cavern tour underground",
        "A rack-and-pinion railway grinding to a mountain summit",
        "A narrow-gauge steam railway along a lake shore",
        "A narrow-gauge steam line restored by volunteers",
        "A jagged rock peak with a famous summit step",
        "The highest mountain in the country, its paths busy with walkers",
        "A little lakeside steam railway on old quarry tracks",
    ]),
    ("seaside-oyster-town", "Whitstable", [
        "A working harbour landing crab and oysters",
        "A seaside arts centre and gallery",
        "A small manor house with public gardens",
        "A local museum of seaside and diving history",
        "A white weatherboarded smock windmill",
        "A summer oyster festival on the beach",
        "A walking trail along a long-closed railway",
        "A tiny historic oyster bar, oldest in the town",
    ]),
    ("seaside-oyster-town", "Whitstable", [
        "A working harbour landing crab and oysters",
        "A seaside arts centre and gallery",
        "A small manor house with public gardens",
        "A local museum of seaside history",
        "A summer oyster festival on the beach",
        "A walking trail along a long-closed railway",
        "A tiny historic oyster bar",
        "A weatherboarded pub right on the shingle beach",
    ]),
    ("cathedral-city", "York", [
        "A vast gothic cathedral dominating the old city",
        "A narrow medieval lane of overhanging timber-framed shops",
        "A museum recreating a viking-age street, smells and all",
        "A great national museum of historic locomotives",
        "A busy riverside shopping street",
        "A street of old merchant shopfronts and cafes",
        "A crumbly white cheese from the surrounding dales",
        "Tall crisp batter puddings served with roast beef",
    ]),
    ("cathedral-city", "York", [
        "A vast gothic cathedral dominating the old city",
        "A narrow medieval lane of overhanging timber-framed shops",
        "A museum recreating a viking-age street",
        "A great national museum of historic locomotives",
        "A central shopping street down by the river",
        "A visitor centre for trips out into the dales",
        "A crumbly white cheese from the dales",
        "Tall crisp batter puddings with roast beef",
    ]),
]


def main() -> None:
    rows = []
    for i, (atype, src, items) in enumerate(MENUS, start=1):
        menu_text = HEADER + "\n".join(f"- {it}" for it in items)
        rows.append({
            "menu_id": f"c{i:02d}",
            "anchor_type": atype,
            "source_anchor": src,   # provenance only — NOT fed to the model
            "menu": menu_text,
        })
    OUT.parent.mkdir(parents=True, exist_ok=True)
    with OUT.open("w") as f:
        for r in rows:
            f.write(json.dumps(r, ensure_ascii=False) + "\n")
    types = sorted({r["anchor_type"] for r in rows})
    print(f"wrote {len(rows)} menus -> {OUT}")
    print(f"{len(types)} place-types: {', '.join(types)}")
    counts = {}
    for r in rows:
        counts[r["anchor_type"]] = counts.get(r["anchor_type"], 0) + 1
    assert all(v == 2 for v in counts.values()), counts
    print("balanced: 2 variants per type ✓")


if __name__ == "__main__":
    main()
