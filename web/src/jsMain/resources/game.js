// S143 — the page (plan web-generator-kmp §3d, web-game-and-site §6.2). Every rule is the compiled
// game-rules bundle (`web.js`); this file holds the states, the map and the page's own copy, nothing that
// decides a guess. The order of a guess is GameSession.resolveGuess's, ported for its MEANING (S114).
import * as maplibregl from "https://cdn.jsdelivr.net/npm/maplibre-gl@6.16.0/dist/maplibre-gl.mjs";
import { isRecording, setRecording, recordGame, recordNote, todaysRank } from "./record.js";

const R = globalThis.web.uk.co.zlurgg.game;

// ── The page's copy (plan §3e, site plan §2.3). The bench's strings stay the bench's. ─────────────────
// The last rung asks for the PLACE: the bench asks for the exact spot, and the win is city-scale.
const LAST_RUNG_QUESTION = "Which place?";
const LAST_RUNG_ASK = "Now — which place was I in?";
// Never "exactly where I went": the reveal's distance carries the precision.
const WIN_LINE = "🎯  You found me!";
// A miss states the LADDER first, categorically, so a band line can never read as the verdict: the bench's
// fallback lines include "So warm! You're almost right on me.", which on a wrong country is S123's failure.
const LADDER_LEAD = { COUNTRY: "Not this country.", REGION: "Right country, not this region.", TOWN: "Right country, not the place yet." };
// The track's labels, by KIND (S114); the last rung is the place, as LAST_RUNG_QUESTION asks.
const TRACK_LABEL = { COUNTRY: "Country", REGION: "Region", TOWN: "Place" };
// A rung the player gave up: Pip names it, once asked.
const SKIP_ASK = { COUNTRY: "Just tell me the country", REGION: "Just tell me the region" };
const SKIP_LINE = (name) => `🗺️  Fair enough — I was in ${name}.`;

/**
 * S162 (user): *"we should warn that's what we are giving … so the user is aware it might give the country rung
 * away"*. A flag arrives covered and wordless; this line says what it is before the player chooses to uncover it.
 * Picked by day and rung, never at random, so a re-render does not change it. Region flags get their own lines:
 * a country line on a state flag would claim the wrong thing.
 */
const IMAGE_LINES = {
  flag: {
    COUNTRY: ["They were flying this flag.", "This flag was flying everywhere I went.", "I kept seeing this flag.", "This flag was up on every pole."],
    REGION: ["They fly their own flag round here.", "This local flag was flying too.", "I spotted this flag on the way — a local one.", "Round here they had this flag up."],
  },
  emblem: {
    COUNTRY: ["This emblem was everywhere."],
    REGION: ["This local emblem was on the signs."],
  },
};
function imageLine(clue, rung) {
  const set = IMAGE_LINES[clue.kind]?.[kinds[rung]];
  return set ? set[(day + rung) % set.length] : null;
}

const GUESSES_PER_RUNG = R.wendGuessesPerRung();

const $ = (id) => document.getElementById(id);
const el = (tag, cls, text) => {
  const e = document.createElement(tag);
  if (cls) e.className = cls;
  if (text != null) e.textContent = text;
  return e;
};

// ── Load ────────────────────────────────────────────────────────────────────────────────────────────
const day = Math.max(1, parseInt(new URLSearchParams(location.search).get("day") || "1", 10) || 1);
const base = `games/${String(day).padStart(3, "0")}`;
const game = await (await fetch(`${base}.json`)).json();

const ladder = game.ladder;
const kinds = ladder.map((s) => s.kind);
const names = ladder.map((s) => s.name);
const polygons = ladder.map((s) => s.polygon ?? null);
const last = ladder.length - 1;
const area = game.answer.country_area_km2 ?? null;
const answer = game.answer;
const bullseyeKm = R.wendBullseyeRadiusKm(area);
const landmarkKm = R.wendLandmarkRadiusKm(area);

const st = {
  rung: 0,
  guesses: 0, // guessesAtRung
  clues: 0, // cluesAtRung
  revealedClues: [], // every clue served, any rung: their landmarks are win discs from then on
  pins: [], // committed, scored guesses: { lat, lng, km }
  pending: null, // the pin on the map, not yet committed
  pendingRefused: false, // the pending pin was refused: move it before committing again
  winReached: false, // the last rung reached by guessing (GameSession's wonNow): the reveal's "closing in"
  landmarkWin: false,
  over: null, // "won" | "out" | "gaveup"
  cluesByRung: ladder.map(() => 0), // the record's clues per rung (S144): asked for and served after a guess
  given: new Set(), // rungs Pip gave away after three misses (reveal-and-advance): passed, not cleared
  startedAt: null,
};

// ── Map ─────────────────────────────────────────────────────────────────────────────────────────────
const map = new maplibregl.Map({
  container: "map",
  // One style for both themes (S161): dark dims it in style.css, since OpenFreeMap's `dark` is a black mass.
  style: "https://tiles.openfreemap.org/styles/liberty",
  center: [0, 25],
  zoom: 0.6,
  // North-up and flat, as the app locks it: the verdict's arrow is a geographic bearing on screen.
  dragRotate: false,
  pitchWithRotate: false,
  touchPitch: false,
  attributionControl: { compact: true },
});
// S146 (user: "no scale on the web map") — in the verdict's units; top, because the sheet covers the bottom.
map.addControl(new maplibregl.ScaleControl({ unit: R.wendUsesMiles() ? "imperial" : "metric" }), "top-left");
map.touchZoomRotate.disableRotation();
map.keyboard.disableRotation();
let styleReady = false;
map.once("load", () => { styleReady = true; });
globalThis.wendMap = map; // the screenshot driver projects coordinates with it

const pendingMarker = new maplibregl.Marker({ color: "#d9480f" });
const pastMarkers = [];

map.on("click", (e) => {
  if (st.over) return;
  st.pending = { lat: e.lngLat.lat, lng: wrapLng(e.lngLat.lng) };
  st.pendingRefused = false;
  pendingMarker.setLngLat([e.lngLat.lng, e.lngLat.lat]).addTo(map);
  renderActions();
});

/** A committed pin, wearing the emote its verdict bubble wore. */
function pastPin(emote) {
  const e = el("div", "past-pin", emote);
  e.setAttribute("aria-label", "An earlier guess");
  return e;
}

function wrapLng(lng) {
  return ((((lng + 180) % 360) + 360) % 360) - 180;
}

/**
 * The camera for the rung the player stands on: the last established unit's frame, else the world.
 *
 * S162 (user): *"I don't think we should unzoom the user if they are correct"*. A player already looking
 * inside the unit they just established keeps their camera; the frame is only applied when the view is
 * outside it or wider than it. A country's frame can be far bigger than where the player is looking (the
 * USA's runs 9°N–70°N), so fitting it unconditionally threw away the zoom they had just used to get it right.
 */
function frameRung() {
  for (let i = st.rung - 1; i >= 0; i--) {
    const f = ladder[i].frame;
    if (f) {
      if (viewInside(f)) return;
      map.fitBounds([[f.west, f.south], [f.east, f.north]], { padding: sheetPadding(), duration: 800 });
      return;
    }
  }
}

/** The view's centre is inside the frame and the view is no wider than it. A frame with west > east crosses ±180. */
function viewInside(f) {
  const c = map.getCenter();
  const lng = wrapLng(c.lng);
  const inLng = f.west <= f.east ? lng >= f.west && lng <= f.east : lng >= f.west || lng <= f.east;
  if (!inLng || c.lat < f.south || c.lat > f.north) return false;
  const b = map.getBounds();
  const viewW = b.getEast() - b.getWest();
  const frameW = f.west <= f.east ? f.east - f.west : f.east + 360 - f.west;
  return b.getNorth() - b.getSouth() <= f.north - f.south && viewW <= frameW;
}

function sheetPadding() {
  const h = $("sheet").getBoundingClientRect().height;
  return { top: 24, left: 24, right: 24, bottom: Math.min(h + 16, innerHeight * 0.7) };
}

// ── The thread ──────────────────────────────────────────────────────────────────────────────────────
function say(text, cls = "pip", bearing = null) {
  const b = el("div", `bubble ${cls}`);
  if (bearing != null) {
    const arrow = el("span", "arrow", "↑");
    arrow.style.transform = `rotate(${bearing}deg)`;
    arrow.setAttribute("aria-label", `this way: ${Math.round(bearing)}° from north`);
    b.append(arrow);
  }
  b.append(el("span", "text", text));
  $("thread").append(b);
  b.scrollIntoView({ behavior: "smooth", block: "end" });
  return b;
}

function image(file, covered, kind) {
  const wrap = el("button", covered ? "photo covered" : "photo");
  const what = kind ?? "photo";
  wrap.setAttribute("aria-label", covered ? `A covered ${what}: tap to uncover` : what[0].toUpperCase() + what.slice(1));
  const img = el("img");
  img.src = `games/img/${file}`;
  img.alt = "";
  img.loading = "lazy";
  img.decoding = "async";
  wrap.append(img);
  // Uncovering changes no game state: it spends nothing (GameSession.recordImageReveal).
  wrap.addEventListener("click", () => wrap.classList.remove("covered"));
  return wrap;
}

function serveClue() {
  const clue = ladder[st.rung].clues?.[st.clues];
  if (!clue || st.clues >= GUESSES_PER_RUNG) return false;
  st.clues += 1;
  st.cluesByRung[st.rung] += 1;
  st.revealedClues.push(clue);
  // A clue breaks like the opener (S99), on a single newline too; the picture rides in the last bubble.
  const intro = clue.text ? null : imageLine(clue, st.rung);
  const paras = clue.text ? R.wendMessageParagraphs(clue.text, true) : intro ? [intro] : [];
  let b;
  for (const para of paras.length ? paras : [null]) {
    b = el("div", "bubble pip clue");
    if (para) b.append(el("span", "text", para));
    $("thread").append(b);
  }
  if (clue.image) b.append(image(clue.image, clue.covered, clue.kind));
  b.scrollIntoView({ behavior: "smooth", block: "end" });
  return true;
}

// ── A guess: GameSession.resolveGuess, in its order ─────────────────────────────────────────────────
function commit() {
  const pin = st.pending;
  if (!pin || st.over) return;
  const from = st.rung;
  const discs = [...game.landmarks, ...st.revealedClues.flatMap((c) => c.landmarks ?? [])];
  const [band, kmText, wonOnLandmark] = R.wendScoreGuess(
    pin.lat, pin.lng, answer.lat, answer.lng,
    R.wendRungSpanKm(kinds[from], area), bullseyeKm,
    discs.map(() => ""), discs.map((d) => d.lat), discs.map((d) => d.lng), landmarkKm,
  );
  const km = Number(kmText);

  // The refusal: the win discs first, then the established unit. Free, and no distance.
  const refused = R.wendRefusedPin(kinds, names, polygons, from, pin.lat, pin.lng, band);
  if (refused != null) {
    say(R.wendPinRefusalMessage(kinds[refused], names[refused]));
    st.pendingRefused = true;
    renderActions();
    return;
  }

  st.pins.push({ ...pin, km });
  pendingMarker.remove();
  st.pending = null;
  say(`📍 Here?`, "me");

  const altitude = R.wendFailureAltitude(kinds, names, polygons, pin.lat, pin.lng);
  const advanced = !R.wendIsCorrect(band) && altitude > from;
  const to = advanced ? altitude : from;
  const voicedAt = kinds[R.wendDescribedAltitude(kinds, names, polygons, pin.lat, pin.lng, from, altitude, advanced)] ?? null;
  const finalBand = R.wendRebandedAt(band, km, wonOnLandmark != null, R.wendRungSpanKm(voicedAt, area), bullseyeKm);
  const correct = R.wendIsCorrect(finalBand);
  if (advanced && to === last) st.winReached = true;
  st.landmarkWin = correct && wonOnLandmark != null;
  const spentAfter = advanced ? 0 : st.guesses + 1;
  const away = `~${R.wendFormatDistance(km)} away`;
  // An advance is re-banded at the NEW rung's span, so its band can read 🧊 under a "Right — Australia!": it wears
  // the advance line's own leading emote (✅, or 🎉 onto the last rung) instead.
  const advanceLine = advanced && !correct ? R.wendAdvanceMessage(kinds, names, from, to, LAST_RUNG_ASK) : null;
  pastMarkers.push(new maplibregl.Marker({ element: pastPin(advanceLine ? advanceLine.split(/\s+/)[0] : R.wendBandEmote(finalBand)) })
    .setLngLat([pin.lng, pin.lat]).addTo(map));

  if (correct) {
    say(WIN_LINE, "pip win");
  } else if (advanced) {
    say(advanceLine, "step");
  } else if (spentAfter >= GUESSES_PER_RUNG) {
    say(`${R.wendBandEmote(finalBand)}  ${R.wendLastGuessLine()}  ·  ${away}`, "pip",
      R.wendBearingDegrees(pin.lat, pin.lng, answer.lat, answer.lng));
  } else {
    say(`${R.wendBandEmote(finalBand)}  ${LADDER_LEAD[voicedAt ?? "COUNTRY"]} ${R.wendFallbackVerdictLine(finalBand, voicedAt)}  ·  ${away}`, "pip",
      R.wendBearingDegrees(pin.lat, pin.lng, answer.lat, answer.lng));
  }

  st.rung = to;
  st.guesses = spentAfter;
  if (advanced) st.clues = 0;

  if (correct) return end("won");
  // S161 (user): three spent on ANY rung ends the game. The bench's reveal-and-advance kept serving clues to a player
  // who read "three guesses gone" as the end; moving on is the player's choice now (skipRung).
  if (spentAfter >= GUESSES_PER_RUNG) return end("out");
  if (st.rung !== from) frameRung();
  // A clue answers every guess that leaves the game open, at the rung the player now stands on.
  serveClue();
  render();
}

/** The player gives up a rung that is not the last: Pip names it and the next rung opens. No score change (user, S161). */
function skipRung() {
  if (st.over || st.rung >= last) return;
  const from = st.rung;
  say(SKIP_LINE(names[from]), "step");
  st.given.add(from);
  st.rung = from + 1;
  st.guesses = 0;
  st.clues = 0;
  frameRung();
  serveClue();
  render();
}

// ── The reveal ──────────────────────────────────────────────────────────────────────────────────────
function end(outcome) {
  st.over = outcome;
  pendingMarker.remove();
  // The reveal joins the thread, so the line that ended the game sits right above it.
  const box = $("reveal");
  box.replaceChildren();
  box.hidden = false;
  $("thread").append(box);

  box.append(el("p", "headline", outcome === "won" ? "You got it!"
    : outcome === "out" ? "Out of guesses!"
    : st.winReached ? "You were closing in!" : "Pip went to…"));
  box.append(el("h2", "place", answer.name));
  box.append(el("p", "where", [answer.region, answer.country].filter((x) => x && x !== answer.name).join(", ")));

  const best = st.pins.reduce((a, p) => (a == null || p.km < a.km ? p : a), null);
  const score = R.wendGameScore(outcome === "won", best ? best.km : null, st.pins.length, ladder.length);
  box.append(el("p", "score", `Score ${score} / 100`));
  // Filled once the record lands and today's counts come back; stays empty when recording is off.
  const rank = el("p", "rank");
  box.append(rank);
  // A win is a win: no distance beside it (user, S144).
  if (outcome !== "won") {
    box.append(el("p", "distance", best
      ? `Your closest guess was ~${R.wendFormatDistance(best.km)} from where I was.`
      : "You didn't drop a pin this time."));
  }

  // The page has no landmark names (coordinates only), so it says what kind of thing was found.
  if (st.landmarkWin) box.append(el("p", "distance", "You pinned one of Pip's stops that day."));
  // Pip's stops (S161): the opener's and the served clues'. Dots, never a route: they come in menu order, not visit order.
  const stops = [...new Map([...game.landmarks, ...st.revealedClues.flatMap((c) => c.landmarks ?? [])]
    .map((s) => [`${s.lat},${s.lng}`, s])).values()];
  // A button, not a caption: the stops sit within a few km of the answer, under its marker at the reveal's zoom.
  if (stops.length) {
    const b = el("button", "stops");
    b.append(el("i"), "See Pip's stops that day");
    b.addEventListener("click", () => {
      const lats = [answer.lat, ...stops.map((s) => s.lat)];
      // Relative to the answer, so a box never spans the ±180 seam the long way round (S125).
      const lngs = [answer.lng, ...stops.map((s) => answer.lng + wrapLng(s.lng - answer.lng))];
      map.fitBounds([[Math.min(...lngs), Math.min(...lats)], [Math.max(...lngs), Math.max(...lats)]],
        // The answer marker's head stands ~40 px above its point: clear it at the top edge.
        { padding: { ...sheetPadding(), top: 64 }, duration: 1000, maxZoom: 15 });
    });
    box.append(b);
  }

  // Shown only now: `sources` names the district (S142).
  const credit = el("p", "credit");
  credit.append("Written by an AI model from ");
  game.sources.forEach((s, i) => {
    if (i) credit.append(i === game.sources.length - 1 ? " and " : ", ");
    const a = el("a", null, `${s.site}: ${s.title}`);
    a.href = s.url;
    a.target = "_blank";
    a.rel = "noopener";
    credit.append(a);
  });
  credit.append(", CC BY-SA 4.0.");
  box.append(credit);

  const photos = Object.values(game.images ?? {});
  if (photos.length) {
    const p = el("p", "credit");
    p.append("Photos: ");
    photos.forEach((m, i) => {
      if (i) p.append(" · ");
      const a = el("a", null, `${m.author} (${m.license})`);
      a.href = m.page;
      a.target = "_blank";
      a.rel = "noopener";
      p.append(a);
    });
    box.append(p);
  }

  if (isRecording()) box.append(noteBox());

  const answerMarker = new maplibregl.Marker({ color: "#2b8a3e" }).setLngLat([answer.lng, answer.lat]).addTo(map);
  answerMarker.getElement().setAttribute("aria-label", "Where Pip went");
  const draw = () => {
    if (best) {
      const segments = R.wendGuessPathSegments(best.lat, best.lng, answer.lat, answer.lng);
      map.addSource("path", {
        type: "geojson",
        data: { type: "Feature", geometry: { type: "MultiLineString",
          coordinates: segments.map((seg) => seg.map(([lat, lng]) => [lng, lat])) } },
      });
      map.addLayer({ id: "path", type: "line", source: "path",
        paint: { "line-color": "#d9480f", "line-width": 3, "line-dasharray": [2, 1.5] } });
    }
    if (stops.length) {
      map.addSource("stops", {
        type: "geojson",
        data: { type: "FeatureCollection", features: stops.map((s) => ({
          type: "Feature", properties: {}, geometry: { type: "Point", coordinates: [s.lng, s.lat] } })) },
      });
      map.addLayer({ id: "stops", type: "circle", source: "stops",
        paint: { "circle-radius": 6, "circle-color": "#d9480f", "circle-stroke-width": 2, "circle-stroke-color": "#fff" } });
    }
  };
  // Not `isStyleLoaded()`: it is false while tiles load, and `load` fires once.
  styleReady ? draw() : map.once("load", draw);
  if (best) {
    const b = R.wendRevealBounds(best.lat, best.lng, answer.lat, answer.lng);
    if (b) {
      const [s, n, w, e] = b;
      map.fitBounds([[w, s], [e, n]], { padding: sheetPadding(), duration: 1000, maxZoom: 12 });
    } else {
      map.flyTo({ center: [answer.lng, answer.lat], zoom: 11, padding: sheetPadding() });
    }
  } else {
    map.flyTo({ center: [answer.lng, answer.lat], zoom: 9, padding: sheetPadding() });
  }
  render();
  (box.previousElementSibling ?? box).scrollIntoView({ block: "start" });

  // The record (S144): nothing is sent when opted out. The status is exposed for the driver to read.
  globalThis.wendRecorded = recordGame({
    day: game.id,
    clues: st.cluesByRung,
    guesses: st.pins.length,
    rung: st.rung,
    solved: outcome === "won",
    km: best ? Math.round(best.km * 10) / 10 : null,
    score,
    secs: Math.min(86400, Math.round((Date.now() - (st.startedAt ?? Date.now())) / 1000)),
  });
  // The percentile (S145): only after this game's row is written, so today's total includes it.
  globalThis.wendRanked = globalThis.wendRecorded
    .then((status) => (status === 200 ? todaysRank({ day: game.id, score }) : null))
    .then((r) => { if (r) rank.textContent = rankLine(r); return r; });
}

// S145 — "anything to add?": optional, shown only when recording is on, one `notes` row per send. The rules
// make notes unreadable from the page, so the status is exposed for the driver to read.
function noteBox() {
  const wrap = el("div", "note");
  const label = el("label", null, "Anything to add?");
  const text = el("textarea");
  text.id = "note";
  text.rows = 3;
  text.maxLength = 2000;
  label.htmlFor = "note";
  const send = el("button", "secondary", "Send");
  send.disabled = true;
  text.addEventListener("input", () => { send.disabled = !text.value.trim(); });
  send.addEventListener("click", () => {
    const body = text.value.trim();
    if (!body) return;
    send.disabled = text.disabled = true;
    globalThis.wendNoted = recordNote({ day: game.id, text: body }).then((status) => {
      if (status === 200) wrap.replaceChildren(el("p", "sent", "Thanks — sent."));
      else { send.textContent = "Couldn't send — try again"; send.disabled = text.disabled = false; }
      return status;
    });
  });
  wrap.append(label, text, send);
  return wrap;
}

// The others are today's games less the player's own; a tie is not "better than".
function rankLine({ below, total }) {
  if (total <= 1) return "You're the first to finish today.";
  return `Better than ${Math.round((100 * below) / (total - 1))}% of today's players.`;
}

// ── Render the controls for the state ───────────────────────────────────────────────────────────────
function renderActions() {
  const g = $("guess");
  g.disabled = !st.pending || st.pendingRefused || !!st.over;
  g.textContent = st.pendingRefused ? "Move the pin" : st.pending ? "Guess here" : "Drop a pin";
  const next = ladder[st.rung]?.clues?.[st.clues];
  $("clue").disabled = !!st.over || !next || st.clues >= GUESSES_PER_RUNG;
  $("clue").textContent = $("clue").disabled && !st.over ? "No more clues here" : "Ask Pip for a clue";
}

let trackShown = -1; // the rung the track last drew, so a newly passed rung gets its beat once
function renderTrack() {
  const passed = st.over === "won" ? ladder.length : st.rung;
  // Only the rungs reached (user, S161): a REGION chip says the country is big enough to have one, before it is
  // known. "…" stands for whatever is next; the reveal shows the whole ladder.
  const shown = st.over ? kinds : kinds.slice(0, st.rung + 1);
  const more = !st.over && st.rung < last;
  $("track").replaceChildren(...shown.map((k, i) => {
    const li = el("li", null, TRACK_LABEL[k] ?? k);
    if (i < passed) li.className = st.given.has(i) ? "given" : "cleared";
    else if (i === st.rung && !st.over) li.className = "now";
    if (i < passed && i >= trackShown && trackShown >= 0) li.classList.add("just");
    return li;
  }), ...(more ? [el("li", "more", "…")] : []));
  trackShown = passed;
  // Guesses left at this rung; none while the game is over.
  const left = st.over ? 0 : GUESSES_PER_RUNG - st.guesses;
  $("tries").replaceChildren(...(st.over ? [] : Array.from({ length: GUESSES_PER_RUNG }, (_, i) => el("i", i < left ? "left" : null))));
  $("tries").setAttribute("aria-label", st.over ? "" : `${left} ${left === 1 ? "guess" : "guesses"} left here`);
}

function render() {
  renderTrack();
  // The question comes from the rung's KIND, never its name (S114).
  $("question").textContent = st.over ? "" : st.rung === last ? LAST_RUNG_QUESTION : R.wendHuntingQuestion(kinds[st.rung]);
  $("actions").hidden = !!st.over;
  $("ends").hidden = !!st.over;
  $("skip").hidden = !!st.over || st.rung >= last;
  $("skip").textContent = SKIP_ASK[kinds[st.rung]] ?? "";
  renderActions();
}

$("guess").addEventListener("click", commit);
$("clue").addEventListener("click", () => { if (!st.over && serveClue()) renderActions(); });
$("giveup").addEventListener("click", () => { if (!st.over) end("gaveup"); });
$("skip").addEventListener("click", skipRung);
$("handle").addEventListener("click", () => $("sheet").classList.toggle("collapsed"));
$("start").textContent = `Start Day ${game.id}`;
$("start").addEventListener("click", () => { $("intro").hidden = true; st.startedAt = Date.now(); });
$("record").checked = isRecording();
$("record").addEventListener("change", (e) => setRecording(e.target.checked));

// ── Today: the day number and Pip's opener; nothing headlines the guessing ─────────────────────────
$("day").textContent = `Day ${game.id}`;
// One card, a paragraph per block by the app's rule (S155), styled as the clues are (S161).
const opener = el("div", "bubble pip opener");
for (const para of R.wendMessageParagraphs(game.opener, false)) opener.append(el("span", "text", para));
$("thread").append(opener);
$("thread").scrollTop = 0;
render();
