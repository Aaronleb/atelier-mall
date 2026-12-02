
const { spawn } = require('child_process');
const fs = require('fs');
const path = require('path');

const SHELL = process.env.SHELL_BIN;
const PORT = Number(process.env.CDP_PORT || 9336);
const OUT = '/Users/aaron/Documents/project/mall/.tmp';
const TOKEN = process.env.MALL_TOKEN;
const TARGET = process.argv[2];
const FILE = process.argv[3] || 'mall.png';
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

async function waitPort() {
  for (let i = 0; i < 80; i++) {
    try { const r = await fetch('http://127.0.0.1:' + PORT + '/json/version'); if (r.ok) return; } catch (e) {}
    await sleep(300);
  }
  throw new Error('devtools port not ready');
}

async function main() {
  const proc = spawn(SHELL, ['--headless','--no-sandbox','--disable-gpu','--disable-dev-shm-usage',
    '--remote-debugging-port=' + PORT, '--user-data-dir=/tmp/mall-profile-' + PORT,
    '--window-size=390,844', 'about:blank'], { stdio: 'ignore' });
  await waitPort();
  const list = await (await fetch('http://127.0.0.1:' + PORT + '/json/list')).json();
  const page = list.find((t) => t.type === 'page');
  const ws = new WebSocket(page.webSocketDebuggerUrl);
  await new Promise((res, rej) => { ws.onopen = res; ws.onerror = rej; });
  let id = 0; const pending = new Map();
  ws.onmessage = (ev) => {
    const msg = JSON.parse(ev.data);
    if (msg.id && pending.has(msg.id)) {
      const p = pending.get(msg.id); pending.delete(msg.id);
      msg.error ? p.reject(new Error(JSON.stringify(msg.error))) : p.resolve(msg.result);
    }
  };
  const send = (method, params) => new Promise((resolve, reject) => {
    const mid = ++id; pending.set(mid, { resolve, reject });
    ws.send(JSON.stringify({ id: mid, method, params: params || {} }));
  });
  const evalJs = async (expr) => {
    const r = await send('Runtime.evaluate', { expression: expr, awaitPromise: true, returnByValue: true });
    return r.result ? r.result.value : undefined;
  };

  await send('Page.enable');
  await send('Runtime.enable');
  await send('Page.navigate', { url: 'http://127.0.0.1:3000/' });
  await sleep(7000);
  if (TOKEN) {
    const r = await evalJs('(function(){ try { uni.setStorageSync("token", ' + JSON.stringify(TOKEN) + '); uni.setStorageSync("refresh-token", ""); return "token-set"; } catch(e) { return "err:" + e.message } })()');
    console.log('token:', r);
    await sleep(1000);
  }
  await send('Page.navigate', { url: 'http://127.0.0.1:3000' + TARGET });
  await sleep(8000);
  const r = await send('Page.captureScreenshot', { format: 'png', captureBeyondViewport: false });
  fs.writeFileSync(path.join(OUT, FILE), Buffer.from(r.data, 'base64'));
  console.log('shot:', FILE, await evalJs('document.body.innerText.slice(0,120).replace(/\\n/g," | ")'));
  ws.close();
  proc.kill();
}
main().catch((e) => { console.error('ERR', e); process.exit(1); });
