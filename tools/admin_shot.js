
const { spawn } = require('child_process');
const fs = require('fs');
const path = require('path');

const SHELL = process.env.SHELL_BIN;
const PORT = Number(process.env.CDP_PORT || 9333);
const OUT = process.env.OUT_DIR || '/Users/aaron/Documents/project/mall/.tmp';
const URL0 = process.argv[2];
const ACTION = process.argv[3] || 'dump';
const USER = process.env.ADMIN_USER || 'admin';
const PASS = process.env.ADMIN_PASS || 'admin123';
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
    '--remote-debugging-port=' + PORT, '--user-data-dir=/tmp/cdp-profile-' + PORT,
    '--window-size=1440,900', 'about:blank'], { stdio: 'ignore' });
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
  const shot = async (name) => {
    const r = await send('Page.captureScreenshot', { format: 'png', captureBeyondViewport: false });
    fs.writeFileSync(path.join(OUT, name), Buffer.from(r.data, 'base64'));
    console.log('shot:', name);
  };

  await send('Page.enable');
  await send('Runtime.enable');
  await send('Page.navigate', { url: URL0 });
  await sleep(7000);

  if (ACTION === 'dump') {
    const info = await evalJs("JSON.stringify({url: location.href, title: document.title, inputs: [].slice.call(document.querySelectorAll('input')).map(function(i){return {t:i.type,ph:i.placeholder,v:i.value}}), btns: [].slice.call(document.querySelectorAll('button')).map(function(b){return b.innerText.trim().slice(0,20)}), body: document.body.innerText.slice(0,300)})");
    console.log(info);
    await shot('admin-login.png');
  }

  if (ACTION === 'login') {
    const filled = await evalJs([
      "(function(){",
      "  var set=Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype,'value').set;",
      "  function put(el,v){ set.call(el,v); el.dispatchEvent(new Event('input',{bubbles:true})); el.dispatchEvent(new Event('change',{bubbles:true})); }",
      "  var ins=[].slice.call(document.querySelectorAll('input'));",
      "  var pwd=ins.filter(function(i){return i.type==='password'});",
      "  var txt=ins.filter(function(i){return i.type!=='password' && i.type!=='checkbox'});",
      "  if(txt.length) put(txt[txt.length-1], " + JSON.stringify(USER) + ");",
      "  if(pwd.length) put(pwd[0], " + JSON.stringify(PASS) + ");",
      "  return JSON.stringify(ins.map(function(i){return {t:i.type,v:i.value}}));",
      "})()"
    ].join('\n'));
    console.log('filled:', filled);
    await sleep(800);
    const clicked = await evalJs("(function(){ var b=[].slice.call(document.querySelectorAll('button')).filter(function(x){return /登录/.test(x.innerText)}); if(b.length){b[0].click(); return 'clicked'} return 'none' })()");
    console.log('click:', clicked);
    await sleep(8000);
    console.log(await evalJs("JSON.stringify({url: location.href, body: document.body.innerText.slice(0,200)})"));
    await shot('admin-home.png');
  }

  if (ACTION === 'goto') {
    await send('Page.navigate', { url: process.argv[4] });
    await sleep(7000);
    await shot(process.argv[5] || 'page.png');
  }

  ws.close();
  proc.kill();
}
main().catch((e) => { console.error('ERR', e); process.exit(1); });
