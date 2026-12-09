#!/usr/bin/env node
/**
 * 杯间酒里微信小程序商城 V2 — 多屏宽自动化视觉走查脚本（Wave 2 · UAT-019）
 * 复用 tools/mall_shot.js 的 Chrome CDP 模式，无需 Playwright/Puppeteer 外部依赖。
 * 覆盖逻辑像素宽度：320 / 375 / 390 / 414 / 430
 * 自动检测：
 *   1. 横向溢出（scrollWidth <= innerWidth + 1）
 *   2. 页面非白屏渲染（body text / DOM 节点检查）
 *   3. 自动保存各宽度与关键页截图至输出目录
 */
const http = require('http');
const fs = require('fs');
const path = require('path');
const { spawn } = require('child_process');

const ROOT = path.resolve(__dirname, '../..');
const H5_DIR = path.join(ROOT, 'app/dist/build/h5');
const OUT_DIR = path.join(ROOT, 'docs/v2/screenshots');
const CHROME_BIN =
  process.env.CHROME_BIN ||
  '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const API_HOST = '127.0.0.1';
const API_PORT = Number(process.env.API_PORT || 48080);
// 默认 3000：种子商品/Banner 图片地址为 http://127.0.0.1:3000/static/demo/*（评估 P1-1 根因），与 H5 预览同源才能加载素材
const WEB_PORT = Number(process.env.WEB_PORT || 3000);
const CDP_PORT = Number(process.env.CDP_PORT || 9348);

const WIDTHS = [320, 375, 390, 414, 430];
const ROUTES = [
  { key: 'home', hash: '/', label: '首页' },
  { key: 'category', hash: '/pages/index/category', label: '分类页' },
  { key: 'user', hash: '/pages/index/user', label: '我的汇聚页' },
  { key: 'referral', hash: '/pages/referral/index', label: '推荐有礼' },
];

const MIME = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.svg': 'image/svg+xml',
  '.woff': 'font/woff',
  '.woff2': 'font/woff2',
  '.ttf': 'font/ttf',
};

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

function startStaticServer() {
  return new Promise((resolve) => {
    const server = http.createServer((req, res) => {
      if (req.url.startsWith('/app-api/') || req.url.startsWith('/admin-api/')) {
        const proxyReq = http.request(
          {
            hostname: API_HOST,
            port: API_PORT,
            path: req.url,
            method: req.method,
            headers: { ...req.headers, host: `${API_HOST}:${API_PORT}` },
          },
          (proxyRes) => {
            res.writeHead(proxyRes.statusCode || 500, proxyRes.headers);
            proxyRes.pipe(res);
          }
        );
        proxyReq.on('error', (err) => {
          res.writeHead(502);
          res.end(String(err));
        });
        req.pipe(proxyReq);
        return;
      }

      const cleanUrl = (req.url || '/').split('?')[0];
      let filePath = path.join(H5_DIR, cleanUrl === '/' ? 'index.html' : cleanUrl);
      if (!fs.existsSync(filePath) || fs.statSync(filePath).isDirectory()) {
        filePath = path.join(H5_DIR, 'index.html');
      }
      const ext = path.extname(filePath);
      res.writeHead(200, { 'Content-Type': MIME[ext] || 'application/octet-stream' });
      fs.createReadStream(filePath).pipe(res);
    });
    server.listen(WEB_PORT, '127.0.0.1', () => resolve(server));
  });
}

async function waitCdp() {
  for (let i = 0; i < 60; i++) {
    try {
      const r = await fetch(`http://127.0.0.1:${CDP_PORT}/json/version`);
      if (r.ok) return;
    } catch (_) {}
    await sleep(250);
  }
  throw new Error('Chrome CDP port not ready');
}

async function loginMemberToken() {
  try {
    const resp = await fetch(`http://${API_HOST}:${API_PORT}/app-api/member/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'tenant-id': '1' },
      body: JSON.stringify({ mobile: '13800138000', password: '123456' }),
    });
    const json = await resp.json();
    return json?.data?.accessToken || '';
  } catch (_) {
    return '';
  }
}

async function main() {
  if (!fs.existsSync(H5_DIR)) {
    throw new Error(`H5 build directory missing: ${H5_DIR}`);
  }
  fs.mkdirSync(OUT_DIR, { recursive: true });

  const server = await startStaticServer();
  const token = await loginMemberToken();

  const chrome = spawn(
    CHROME_BIN,
    [
      '--headless=new',
      '--no-sandbox',
      '--disable-gpu',
      '--disable-dev-shm-usage',
      `--remote-debugging-port=${CDP_PORT}`,
      `--user-data-dir=/tmp/v2-audit-chrome-${CDP_PORT}`,
      '--window-size=390,844',
      'about:blank',
    ],
    { stdio: 'ignore' }
  );

  let failed = 0;
  let total = 0;
  const report = [];

  try {
    await waitCdp();
    const list = await (await fetch(`http://127.0.0.1:${CDP_PORT}/json/list`)).json();
    const page = list.find((t) => t.type === 'page');
    const ws = new WebSocket(page.webSocketDebuggerUrl);
    await new Promise((res, rej) => {
      ws.onopen = res;
      ws.onerror = rej;
    });

    let msgId = 0;
    const pending = new Map();
    ws.onmessage = (ev) => {
      const msg = JSON.parse(ev.data);
      if (msg.id && pending.has(msg.id)) {
        const p = pending.get(msg.id);
        pending.delete(msg.id);
        msg.error ? p.reject(new Error(JSON.stringify(msg.error))) : p.resolve(msg.result);
      }
    };
    const send = (method, params = {}) =>
      new Promise((resolve, reject) => {
        const id = ++msgId;
        pending.set(id, { resolve, reject });
        ws.send(JSON.stringify({ id, method, params }));
      });
    const evalJs = async (expression) => {
      const r = await send('Runtime.evaluate', {
        expression,
        awaitPromise: true,
        returnByValue: true,
      });
      return r?.result?.value;
    };

    await send('Page.enable');
    await send('Runtime.enable');

    // 先加载首页并写入测试会员 token
    await send('Page.navigate', { url: `http://127.0.0.1:${WEB_PORT}/` });
    await sleep(3000);
    if (token) {
      await evalJs(
        `(() => { try { localStorage.setItem('token', ${JSON.stringify(token)}); if (window.uni) uni.setStorageSync('token', ${JSON.stringify(token)}); } catch(e) {} return 'ok'; })()`
      );
    }

    for (const width of WIDTHS) {
      await send('Emulation.setDeviceMetricsOverride', {
        width,
        height: 844,
        deviceScaleFactor: 2,
        mobile: true,
      });

      for (const route of ROUTES) {
        total++;
        const url = `http://127.0.0.1:${WEB_PORT}${route.hash}`;
        await send('Page.navigate', { url });
        await sleep(2200);

        const metrics = await evalJs(`(() => {
          const sw = document.documentElement.scrollWidth;
          const iw = window.innerWidth;
          const sh = document.documentElement.scrollHeight;
          const textLen = (document.body.innerText || '').trim().length;
          const bg = getComputedStyle(document.body).backgroundColor;
          return { scrollWidth: sw, innerWidth: iw, scrollHeight: sh, overflow: sw > iw + 1, textLen, bg };
        })()`);

        const ok = Boolean(metrics) && !metrics.overflow && metrics.textLen > 0;
        if (!ok) failed++;

        // 保存 320 / 375 / 390 / 430 的首页与我的页截图，以及 390 的全套关键页截图
        const shouldShot =
          width === 390 ||
          (route.key === 'user' && [320, 375, 414, 430].includes(width)) ||
          (route.key === 'home' && [320, 430].includes(width));
        let shotName = '';
        if (shouldShot) {
          shotName = `${route.key}_${width}px.png`;
          const shot = await send('Page.captureScreenshot', {
            format: 'png',
            captureBeyondViewport: false,
          });
          fs.writeFileSync(path.join(OUT_DIR, shotName), Buffer.from(shot.data, 'base64'));
        }

        const line = `[${ok ? 'PASS' : 'FAIL'}] ${width}px | ${route.label} (${route.hash}) | scrollW=${metrics?.scrollWidth}/${metrics?.innerWidth} overflow=${metrics?.overflow} textLen=${metrics?.textLen}${shotName ? ` | shot=${shotName}` : ''}`;
        console.log(line);
        report.push({ width, route: route.hash, label: route.label, ok, metrics, shotName });
      }
    }

    ws.close();
  } finally {
    chrome.kill();
    server.close();
  }

  console.log(`\n=== Multi-Width Visual Audit (320/375/390/414/430): ${total - failed}/${total} PASSED, ${failed} FAILED ===`);
  process.exit(failed > 0 ? 1 : 0);
}

main().catch((err) => {
  console.error('AUDIT_ERROR:', err);
  process.exit(1);
});
