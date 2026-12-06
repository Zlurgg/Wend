// S144 — the record's rules, read off the wire with the same REST calls the page makes. Each case states
// the status it must get; a case that gets anything else fails the run.
//
//   firebase emulators:exec --only firestore "node check_rules.mjs"        (local, against the emulator)
//   WEND_FS_BASE=https://firestore.googleapis.com WEND_FS_KEY=<web api key> node check_rules.mjs
//
// Against the live project it leaves rows behind (one game, one note), marked ver "check-rules".
const PROJECT = "where-pip-went";
const BASE = process.env.WEND_FS_BASE ?? `http://${process.env.FIRESTORE_EMULATOR_HOST ?? "127.0.0.1:8080"}`;
const KEY = process.env.WEND_FS_KEY;
const DB = `projects/${PROJECT}/databases/(default)/documents`;
const url = (path) => `${BASE}/v1/${DB}${path}${KEY ? `?key=${KEY}` : ""}`;

const enc = (v) =>
  v === null ? { nullValue: null }
  : typeof v === "boolean" ? { booleanValue: v }
  : typeof v === "string" ? { stringValue: v }
  : Array.isArray(v) ? { arrayValue: { values: v.map(enc) } }
  : Number.isInteger(v) ? { integerValue: String(v) }
  : { doubleValue: Number(v) };
const fields = (o) => Object.fromEntries(Object.entries(o).map(([k, v]) => [k, enc(v)]));
const randomId = () => Array.from(crypto.getRandomValues(new Uint8Array(15)), (b) => b.toString(36).padStart(2, "0")).join("").slice(0, 20);

// The page's write: a create (the doc must not exist) with `at` stamped by the server.
function write(collection, id, data, { create = true, serverAt = true } = {}) {
  const w = { update: { name: `${DB}/${collection}/${id}`, fields: fields(data) } };
  if (create) w.currentDocument = { exists: false };
  if (serverAt) w.updateTransforms = [{ fieldPath: "at", setToServerValue: "REQUEST_TIME" }];
  return fetch(url(":commit"), { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ writes: [w] }) });
}

const pid = "check-" + randomId();
const game = { pid, day: 1, ver: "check-rules", clues: [0, 1, 2], guesses: 4, rung: 2, solved: true, km: 12.5, score: 80, secs: 95 };
const gameId = randomId();
const cases = [];
const expect = async (name, want, res) => {
  const body = await res.text();
  cases.push({ name, want, got: res.status, ok: res.status === want, body: res.status === want ? "" : body.slice(0, 300) });
  return body;
};

await expect("game: valid create", 200, await write("games", gameId, game));
await expect("game: get it back", 200, await fetch(url(`/games/${gameId}`)));
const countBody = await expect("game: count today's", 200, await fetch(url(":runAggregationQuery"), {
  method: "POST", headers: { "Content-Type": "application/json" },
  body: JSON.stringify({ structuredAggregationQuery: {
    structuredQuery: { from: [{ collectionId: "games" }], where: { fieldFilter: { field: { fieldPath: "day" }, op: "EQUAL", value: { integerValue: "1" } } } },
    aggregations: [{ alias: "n", count: {} }],
  } }),
}));
await expect("game: update an existing row", 403, await write("games", gameId, { ...game, solved: false }, { create: false }));
await expect("game: delete", 403, await fetch(url(`/games/${gameId}`), { method: "DELETE" }));
await expect("game: an extra field", 403, await write("games", randomId(), { ...game, name: "x" }));
await expect("game: a missing field", 403, await write("games", randomId(), (({ secs, ...g }) => g)(game)));
await expect("game: a wrong type", 403, await write("games", randomId(), { ...game, solved: "yes" }));
await expect("game: km out of range", 403, await write("games", randomId(), { ...game, km: 99999 }));
await expect("game: score above 100", 403, await write("games", randomId(), { ...game, score: 101 }));
await expect("game: km null (no pin)", 200, await write("games", randomId(), { ...game, km: null }));
await expect("game: client-set at", 403, await write("games", randomId(), { ...game, at: "2026-01-01" }, { serverAt: false }));
await expect("game: short pid", 403, await write("games", randomId(), { ...game, pid: "abc" }));
const noteId = randomId();
await expect("note: valid create", 200, await write("notes", noteId, { pid, day: 1, ver: "check-rules", text: "a check row" }));
await expect("note: read back", 403, await fetch(url(`/notes/${noteId}`)));
await expect("note: empty text", 403, await write("notes", randomId(), { pid, day: 1, ver: "check-rules", text: "" }));
await expect("other collection", 403, await write("other", randomId(), { pid }));

for (const c of cases) console.log(`${c.ok ? "ok  " : "FAIL"} ${String(c.got).padEnd(4)} (want ${c.want})  ${c.name}${c.body ? "\n       " + c.body.replace(/\s+/g, " ") : ""}`);
console.log("count:", countBody.replace(/\s+/g, " ").slice(0, 200));
const failed = cases.filter((c) => !c.ok).length;
console.log(`${cases.length - failed}/${cases.length} as expected`);
process.exit(failed ? 1 : 0);
