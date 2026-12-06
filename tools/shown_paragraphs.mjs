// S162 — **how many bubbles each opener SHOWS**, by the page's own rule: it calls the built bundle's
// `wendMessageParagraphs` (game-rules `messageParagraphs`), never a re-implementation, so the count is what a
// player sees on the page and in the app (S125: run the REAL function over the corpus).
//
//   ./gradlew :web:jsBrowserDistribution
//   node tools/shown_paragraphs.mjs <batch dir> [<batch dir> …]
//
// Per batch: the histogram of shown bubbles per opener, the modal count's share (the "every opener the same
// shape" row of `session-162-no-count-arm.md`), and the model's own `\n\n` blocks beside it. Reads the picked
// attempt's masked text when the record has it, the raw text otherwise.
//
// Wrong about: it reads the bundle in web/build, so a stale build reports the OLD rule — rebuild first. It
// counts bubbles, not words, so a 3-sentence bubble of 25-word sentences reads the same as a short one.
import { readdirSync, readFileSync } from "node:fs";
import { createRequire } from "node:module";
import { join, resolve } from "node:path";

const require = createRequire(import.meta.url);
const bundle = process.env.WEND_BUNDLE ?? resolve("web/build/dist/js/productionExecutable/web.js");
const R = require(bundle).uk.co.zlurgg.game;

const hist = (xs) => xs.reduce((h, n) => ((h[n] = (h[n] ?? 0) + 1), h), {});
const fmt = (h) => Object.keys(h).sort((a, b) => a - b).map((k) => `${k}:${h[k]}`).join(" ");

for (const dir of process.argv.slice(2)) {
  const files = readdirSync(dir).filter((f) => /^game-.*\.json$/.test(f)).sort();
  const shown = [];
  const blocks = [];
  for (const f of files) {
    const oc = JSON.parse(readFileSync(join(dir, f), "utf8")).opener_cell;
    const text = oc.masked_opener_text ?? oc.attempts[oc.picked_attempt_index].text;
    shown.push(R.wendMessageParagraphs(text, false).length);
    blocks.push(text.trim().split(/\n\s*\n/).filter((p) => p.trim()).length);
  }
  if (!files.length) { console.log(`${dir}  no games`); continue; }
  const h = hist(shown);
  const modal = Math.max(...Object.values(h));
  console.log(`${dir}  n=${files.length}  shown ${fmt(h)}  modal ${modal}/${files.length}  ·  model blocks ${fmt(hist(blocks))}`);
}
