# `site/` — the public web game, *Where Pip Went*

Everything in this folder is served as-is at **<https://zlurgg.github.io/Wend/>** by
[`.github/workflows/pages.yml`](../.github/workflows/pages.yml) on a push to `main` that touches `site/`.
There is no build step in CI: only output is committed here.

It used to be a separate repo (`Zlurgg/where-pip-went`) and was folded in when Wend went public
(2026-12-06). The layout is still the one in [`web-game-and-site` §9](../docs/plans/web-game-and-site.md):

```
index.html, game.js, record.js, style.css, *.js   the page: web/build/dist/js/productionExecutable/
games/NNN.json, games/img/                         tools/export_web_game.py <record> --id N --out site
about.html, blog/                                  hand-written
```

**Before you copy the bundle in**, run `tools/check_web_bundle.py web/build/dist/js/productionExecutable`
(the method must not ship in the page).
