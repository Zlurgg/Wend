// S144 — the demo's record (plan web-game-and-site §7): one row per finished game, written to Firestore over
// REST, with no SDK and no sign-in. The rules (web/firebase/firestore.rules) are the only guard: create-only,
// shape-checked, with `at` stamped by the server. Off until the player ticks the box (user, S144); off ⇒ nothing
// is sent and no id is created.
// Every storage access is wrapped, because the page must play without storage.
const PROJECT = "where-pip-went";
// The web API key identifies the project and is public by design; the rules, not the key, protect the data.
const API_KEY = "AIzaSyD9eniqLy7QebS1zh1ja5usPNbjWYplVw0";
const DB = `projects/${PROJECT}/databases/(default)/documents`;
const COMMIT = `https://firestore.googleapis.com/v1/${DB}:commit?key=${API_KEY}`;
const COUNT = `https://firestore.googleapis.com/v1/${DB}:runAggregationQuery?key=${API_KEY}`;
export const PAGE_VERSION = "s145";

const OPT_IN_KEY = "wend.recordOn";
const PID_KEY = "wend.pid";

const read = (k) => { try { return localStorage.getItem(k); } catch { return null; } };
const write = (k, v) => { try { v == null ? localStorage.removeItem(k) : localStorage.setItem(k, v); } catch {} };

// The choice and the id are also held in memory, so a page without storage still honours the box.
let optedIn = read(OPT_IN_KEY) === "1";
let sessionPid = null;

export const isRecording = () => optedIn;

export function setRecording(on) {
  optedIn = on;
  write(OPT_IN_KEY, on ? "1" : null);
  if (!on) { write(PID_KEY, null); sessionPid = null; }
}

// Made on first use, never before consent. Without storage it lives for this page load only.
function playerId() {
  const stored = read(PID_KEY);
  if (stored) return stored;
  const id = Array.from(crypto.getRandomValues(new Uint8Array(16)), (b) => b.toString(16).padStart(2, "0")).join("");
  write(PID_KEY, id);
  sessionPid = read(PID_KEY) ?? id;
  return sessionPid;
}

const enc = (v) =>
  v === null ? { nullValue: null }
  : typeof v === "boolean" ? { booleanValue: v }
  : typeof v === "string" ? { stringValue: v }
  : Array.isArray(v) ? { arrayValue: { values: v.map(enc) } }
  : Number.isInteger(v) ? { integerValue: String(v) }
  : { doubleValue: v };

const docId = () => Array.from(crypto.getRandomValues(new Uint8Array(10)), (b) => b.toString(16).padStart(2, "0")).join("");

// A create (the doc must not exist) with `at` set to the server's clock. Resolves to the HTTP status, or
// null on a network failure; a failed record never reaches the player.
function send(collection, data) {
  if (!isRecording()) return Promise.resolve(null);
  const fields = Object.fromEntries(Object.entries({ pid: sessionPid ?? playerId(), ver: PAGE_VERSION, ...data }).map(([k, v]) => [k, enc(v)]));
  const body = { writes: [{
    update: { name: `${DB}/${collection}/${docId()}`, fields },
    currentDocument: { exists: false },
    updateTransforms: [{ fieldPath: "at", setToServerValue: "REQUEST_TIME" }],
  }] };
  return fetch(COMMIT, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body), keepalive: true })
    .then((r) => r.status, () => null);
}

// km is null when no pin was dropped; the rules accept it as an int or a double.
export const recordGame = ({ day, clues, guesses, rung, solved, km, score, secs }) =>
  send("games", { day, clues, guesses, rung, solved, km, score, secs });

export const recordNote = ({ day, text }) => send("notes", { day, text });

// S145 — a COUNT of today's games matching `filters`, or null on any failure. `day` + a `score` range needs
// the composite index in web/firebase/firestore.indexes.json: without it the query is a 400.
function count(day, scoreBelow) {
  const filters = [{ fieldFilter: { field: { fieldPath: "day" }, op: "EQUAL", value: enc(day) } }];
  if (scoreBelow != null) filters.push({ fieldFilter: { field: { fieldPath: "score" }, op: "LESS_THAN", value: enc(scoreBelow) } });
  const body = { structuredAggregationQuery: {
    structuredQuery: { from: [{ collectionId: "games" }], where: { compositeFilter: { op: "AND", filters } } },
    aggregations: [{ alias: "n", count: {} }],
  } };
  return fetch(COUNT, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) })
    .then((r) => (r.ok ? r.json() : null))
    .then((j) => { const n = j?.[0]?.result?.aggregateFields?.n?.integerValue; return n == null ? null : Number(n); }, () => null);
}

// Where `score` stands among today's games: { below, total }, total including the player's own row. Call it
// only once that row has landed, or total is short by one. Off ⇒ nothing is sent, reads included (user, S144).
export function todaysRank({ day, score }) {
  if (!isRecording()) return Promise.resolve(null);
  return Promise.all([count(day, score), count(day, null)])
    .then(([below, total]) => (below == null || total == null ? null : { below, total }));
}
