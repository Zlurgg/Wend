// S143 — play the web page in headless Chrome at a phone viewport and screenshot each state, so a layout is
// LOOKED AT, not inferred (S114/S115). Real mouse events on the map and buttons; no dependencies (Node's own WebSocket).
//
//   node tools/drive_page.mjs <outdir> '<steps json>'
//
// Serve a dist + `games/` first (python3 -m http.server 8743 -d <dir>). Each step may hold, applied in this order:
//   {"go": url} · {"sel": css} (tap the last match) · {"pin": [lat, lng, zoom]} (camera to it, then a real tap) ·
//   {"button": id} · {"scroll": css} · {"wait": ms} · {"shot": name} · {"eval": js}
// The console, exceptions, failed requests, requests to WEND_WATCH's hosts, and a tap on a DISABLED button are
// printed and written to <outdir>/log.txt.
import { spawn } from "node:child_process";
import { writeFileSync, mkdirSync } from "node:fs";

const out = process.argv[2];
const steps = JSON.parse(process.argv[3]);
mkdirSync(out, { recursive: true });
const port = 9333;
const chrome = spawn("/Applications/Google Chrome.app/Contents/MacOS/Google Chrome", [
  "--headless=new", `--remote-debugging-port=${port}`, `--user-data-dir=${out}/profile`,
  "--enable-unsafe-swiftshader", "--use-angle=swiftshader", "--no-first-run", "--hide-scrollbars", "about:blank",
], { stdio: "ignore" });
// WEND_WATCH (a regex, default the record's host) names the requests to log with their status.
const watch = new RegExp(process.env.WEND_WATCH ?? "firestore\\.googleapis\\.com");
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

let ws;
for (let i = 0; i < 50; i++) {
  try {
    const list = await (await fetch(`http://127.0.0.1:${port}/json/list`)).json();
    const page = list.find((t) => t.type === "page");
    if (page) { ws = new WebSocket(page.webSocketDebuggerUrl); break; }
  } catch {}
  await sleep(200);
}
await new Promise((r) => ws.addEventListener("open", r));
let id = 0;
const pending = new Map();
const logs = [];
ws.addEventListener("message", (m) => {
  const msg = JSON.parse(m.data);
  if (msg.id && pending.has(msg.id)) { pending.get(msg.id)(msg); pending.delete(msg.id); }
  if (msg.method === "Runtime.consoleAPICalled") logs.push(`[${msg.params.type}] ${msg.params.args.map((a) => a.value ?? a.description).join(" ")}`);
  if (msg.method === "Runtime.exceptionThrown") logs.push(`[exception] ${JSON.stringify(msg.params.exceptionDetails.exception?.description ?? msg.params.exceptionDetails.text)}`);
  if (msg.method === "Network.loadingFailed") logs.push(`[netfail] ${msg.params.errorText} ${msg.params.blockedReason ?? ""} ${msg.params.corsErrorStatus ? JSON.stringify(msg.params.corsErrorStatus) : ""}`);
  // Every request to a watched host, and its status (S144: the record's writes, so an opt-out is READ, not assumed).
  if (msg.method === "Network.requestWillBeSent" && watch.test(msg.params.request.url)) logs.push(`[request] ${msg.params.request.method} ${msg.params.request.url.split("?")[0]}`);
  if (msg.method === "Network.responseReceived" && watch.test(msg.params.response.url)) logs.push(`[response] ${msg.params.response.status} ${msg.params.response.url.split("?")[0]}`);
});
const send = (method, params = {}) => new Promise((r) => { const i = ++id; pending.set(i, r); ws.send(JSON.stringify({ id: i, method, params })); });
const evaluate = async (expr) => (await send("Runtime.evaluate", { expression: expr, awaitPromise: true, returnByValue: true })).result?.result?.value;

await send("Runtime.enable");
await send("Network.enable");
// WEND_VIEWPORT=WxH (S161) plays the desktop layout (>= 720 px wide puts the sheet beside the map); unset is the phone.
const [vw, vh] = (process.env.WEND_VIEWPORT ?? "390x844").split("x").map(Number);
await send("Emulation.setDeviceMetricsOverride", { width: vw, height: vh, deviceScaleFactor: 2, mobile: vw < 720 });
// WEND_SCHEME=dark|light picks the theme (S143b): the page takes it from the system, and headless Chrome
// otherwise inherits THIS Mac's appearance, so an unset run is whichever the host happens to be in.
if (process.env.WEND_SCHEME) await send("Emulation.setEmulatedMedia", { features: [{ name: "prefers-color-scheme", value: process.env.WEND_SCHEME }] });
const click = async (x, y) => {
  for (const type of ["mousePressed", "mouseReleased"]) await send("Input.dispatchMouseEvent", { type, x, y, button: "left", clickCount: 1 });
};
const idle = () => evaluate(`new Promise(r => { const m = globalThis.wendMap; if (!m) return r(false); if (m.loaded() && !m.isMoving()) setTimeout(() => r(true), 300); else m.once('idle', () => r(true)); setTimeout(() => r('timeout'), 15000); })`);

let n = 0;
for (const s of steps) {
  if (s.go) { await send("Page.navigate", { url: s.go }); await sleep(1500); await idle(); }
  if (s.sel) {
    const r = await evaluate(`(() => { const all = document.querySelectorAll(${JSON.stringify(s.sel)}); const b = all[all.length-1]; b.scrollIntoView({block:'center'}); const q = b.getBoundingClientRect(); return [q.x + q.width/2, q.y + q.height/2]; })()`);
    await sleep(300);
    await click(r[0], r[1]);
    await sleep(400);
  }
  if (s.pin) {
    // Put the target in the open map above the sheet, then tap it with a real click.
    const [lat, lng, zoom] = s.pin;
    await evaluate(`wendMap.easeTo({center:[${lng},${lat}], zoom:${zoom}, offset:[0,-260], duration:0})`);
    await idle();
    const p = await evaluate(`(() => { const p = wendMap.project([${lng},${lat}]); return [p.x, p.y]; })()`);
    await click(p[0], p[1]);
    await sleep(300);
  }
  if (s.button) {
    const r = await evaluate(`(() => { const b = document.getElementById(${JSON.stringify(s.button)}); const q = b.getBoundingClientRect(); return [q.x + q.width/2, q.y + q.height/2, b.disabled]; })()`);
    if (r[2]) logs.push(`[driver] button ${s.button} DISABLED`);
    await click(r[0], r[1]);
    await sleep(400);
  }
  if (s.scroll) { await evaluate(`(() => { const all = document.querySelectorAll(${JSON.stringify(s.scroll)}); all[all.length-1].scrollIntoView({block:'center'}); })()`); await sleep(500); }
  if (s.wait) { await sleep(s.wait); await idle(); }
  if (s.shot) {
    const r = await send("Page.captureScreenshot", { format: "png" });
    writeFileSync(`${out}/${String(++n).padStart(2, "0")}-${s.shot}.png`, Buffer.from(r.result.data, "base64"));
  }
  if (s.eval) logs.push(`[eval] ${JSON.stringify(await evaluate(s.eval))}`);
}
writeFileSync(`${out}/log.txt`, logs.join("\n") + "\n");
console.log(logs.join("\n"));
ws.close();
chrome.kill();
