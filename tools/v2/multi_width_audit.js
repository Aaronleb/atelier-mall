#!/usr/bin/env node
/**
 * 杯间酒里微信小程序商城 V2 — 多屏宽自动化视觉走查脚本（Wave 2 · UAT-019）
 * 复用 tools/mall_shot.js 的 Chrome CDP 模式，无需 Playwright/Puppeteer 外部依赖。
 * 覆盖逻辑像素宽度：320 / 375 / 390 / 414 / 430
 * 自动检测：
 *   1. 横向溢出（scrollWidth <= innerWidth + 1）
 *   2. 页面非白屏渲染（body text / DOM 节点检查）
 *   3. 破图、异常错误页与 NaN 等可见错误
 *   4. 商品图片与结算接口失败时的可恢复反馈
 *   5. 自动保存各宽度与关键页截图至输出目录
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
// 默认使用独立预览端口；素材采用同源相对路径，避免依赖外部演示服务
const WEB_PORT = Number(process.env.WEB_PORT || 48188);
const CDP_PORT = Number(process.env.CDP_PORT || 9348);

const WIDTHS = (process.env.UI_AUDIT_WIDTHS || '320,375,390,414,430')
  .split(',')
  .map(Number);
let confirmPath =
  '/pages/order/confirm?data=' +
  encodeURIComponent(JSON.stringify({ items: [{ skuId: 6, count: 1 }] }));
const ROUTES = [
  { key: 'home', hash: '/', label: '首页' },
  { key: 'category', hash: '/pages/index/category', label: '分类页' },
  { key: 'goods', hash: '/pages/goods/index?id=19', label: '商品详情' },
  { key: 'goods-terroir', hash: '/pages/goods/index?id=24', label: '商品详情（风土款）' },
  {
    key: 'goods-image-error',
    hash: '/pages/goods/index?id=19',
    label: '商品图片失败态',
    widths: [390],
    blockedUrls: ['*static/demo/*', '*static/catalog/*'],
    expectImageFallback: true,
  },
  { key: 'goods-list', hash: '/pages/goods/list', label: '商品列表' },
  { key: 'cart', hash: '/pages/index/cart', label: '购物车' },
  { key: 'confirm', hash: confirmPath, label: '结算页' },
  {
    key: 'confirm-error',
    hash: confirmPath,
    label: '结算失败态',
    widths: [390],
    blockedUrls: ['*trade/order/settlement*'],
    expectError: true,
  },
  { key: 'user', hash: '/pages/index/user', label: '我的汇聚页' },
  { key: 'points', hash: '/pages/user/wallet/score', label: '积分页' },
  { key: 'gift', hash: '/pages/gift/index', label: '礼赠中心' },
  { key: 'referral', hash: '/pages/referral/index', label: '推荐有礼' },
  { key: 'captain-apply', hash: '/pages/commission/apply', label: '团长申请' },
  { key: 'captain', hash: '/pages/commission/index', label: '团长中心' },
  { key: 'orders', hash: '/pages/order/list', label: '订单列表' },
];
if (process.env.UI_AUDIT_ORDER_ID) {
  ROUTES.push({
    key: 'order-detail',
    hash: `/pages/order/detail?id=${encodeURIComponent(process.env.UI_AUDIT_ORDER_ID)}`,
    label: '订单详情',
  });
}
const routeFilter = new Set(
  (process.env.UI_AUDIT_ROUTES || '')
    .split(',')
    .map((key) => key.trim())
    .filter(Boolean)
);
const activeRoutes = routeFilter.size
  ? ROUTES.filter((route) => routeFilter.has(route.key))
  : ROUTES;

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
      if (
        req.url.startsWith('/app-api/') ||
        req.url.startsWith('/admin-api/')
      ) {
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
      let filePath = path.join(
        H5_DIR,
        cleanUrl === '/' ? 'index.html' : cleanUrl
      );
      if (!fs.existsSync(filePath) || fs.statSync(filePath).isDirectory()) {
        filePath = path.join(H5_DIR, 'index.html');
      }
      const ext = path.extname(filePath);
      res.writeHead(200, {
        'Content-Type': MIME[ext] || 'application/octet-stream',
      });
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
    const resp = await fetch(
      `http://${API_HOST}:${API_PORT}/app-api/member/auth/login`,
      {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', 'tenant-id': '1' },
        body: JSON.stringify({ mobile: '13800138000', password: '123456' }),
      }
    );
    const json = await resp.json();
    return json?.data?.accessToken || '';
  } catch (_) {
    return '';
  }
}

async function resolveConfirmPath() {
  // 任一在售商品只要有可售 SKU 即可，避免写死单个 SPU 因下架/软删导致走查失败
  const candidateIds = [19, 20, 21, 22, 23, 24, 25, 26, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18];
  for (const id of candidateIds) {
    const response = await fetch(
      `http://${API_HOST}:${API_PORT}/app-api/product/spu/get-detail?id=${id}`,
      { headers: { 'tenant-id': '1' } }
    );
    const json = await response.json();
    const sku = (json?.data?.skus || []).find((item) => Number(item.stock) > 0);
    if (sku?.id) {
      confirmPath =
        '/pages/order/confirm?data=' +
        encodeURIComponent(
          JSON.stringify({ items: [{ skuId: sku.id, count: 1 }] })
        );
      for (const route of ROUTES) {
        if (route.key === 'confirm' || route.key === 'confirm-error') {
          route.hash = confirmPath;
        }
      }
      return;
    }
  }
  throw new Error('No in-stock SKU available for checkout UI audit');
}

async function main() {
  if (!fs.existsSync(H5_DIR)) {
    throw new Error(`H5 build directory missing: ${H5_DIR}`);
  }
  fs.mkdirSync(OUT_DIR, { recursive: true });

  const server = await startStaticServer();
  const token = await loginMemberToken();
  await resolveConfirmPath();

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
    const list = await (
      await fetch(`http://127.0.0.1:${CDP_PORT}/json/list`)
    ).json();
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
        msg.error
          ? p.reject(new Error(JSON.stringify(msg.error)))
          : p.resolve(msg.result);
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
    await send('Network.enable');

    // 先加载首页并写入测试会员 token
    await send('Page.navigate', { url: `http://127.0.0.1:${WEB_PORT}/` });
    await sleep(3000);
    if (token) {
      await evalJs(
        `(() => { try { localStorage.setItem('token', ${JSON.stringify(
          token
        )}); if (window.uni) uni.setStorageSync('token', ${JSON.stringify(
          token
        )}); } catch(e) {} return 'ok'; })()`
      );
    }

    for (const width of WIDTHS) {
      await send('Emulation.setDeviceMetricsOverride', {
        width,
        height: 844,
        deviceScaleFactor: 2,
        mobile: true,
      });

      for (const route of activeRoutes) {
        if (route.widths && !route.widths.includes(width)) {
          continue;
        }
        total++;
        const url = `http://127.0.0.1:${WEB_PORT}${route.hash}`;
        await send('Network.setBlockedURLs', { urls: route.blockedUrls || [] });
        await send('Page.navigate', { url });
        await sleep(Number(process.env.UI_AUDIT_WAIT_MS || 2200));

        // 可选：截图前滚动到指定位置，便于人工查看首屏以下的排版细节（不影响断言）
        const scrollY = Number(process.env.UI_AUDIT_SCROLL_Y || 0);
        if (scrollY) {
          await evalJs(`window.scrollTo(0, ${scrollY}); true`);
          await sleep(600);
        }

        const metrics = await evalJs(`(() => {
          const sw = document.documentElement.scrollWidth;
          const iw = window.innerWidth;
          const sh = document.documentElement.scrollHeight;
          const text = (document.body.innerText || '').trim();
          const textLen = text.length;
          const bg = getComputedStyle(document.body).backgroundColor;
          const brokenImages = Array.from(document.images)
            .filter((img) => img.getBoundingClientRect().width > 0 && img.getBoundingClientRect().height > 0)
            .filter((img) => !img.complete || img.naturalWidth === 0)
            .map((img) => img.currentSrc || img.src)
            .slice(0, 5);
          return {
            scrollWidth: sw,
            innerWidth: iw,
            scrollHeight: sh,
            overflow: sw > iw + 1,
            textLen,
            bg,
            hasNaN: text.includes('NaN'),
            hasErrorState: /加载失败|重新加载|服务器开小差/.test(text),
            hasImageFallback: text.includes('图片暂未加载'),
            brokenImages,
          };
        })()`);

        const baseOk =
          Boolean(metrics) &&
          !metrics.overflow &&
          metrics.textLen > 0 &&
          !metrics.hasNaN &&
          metrics.brokenImages.length === 0;
        const ok = route.expectError
          ? baseOk && metrics.hasErrorState
          : route.expectImageFallback
          ? baseOk && metrics.hasImageFallback
          : baseOk && !metrics.hasErrorState;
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
          fs.writeFileSync(
            path.join(OUT_DIR, shotName),
            Buffer.from(shot.data, 'base64')
          );
        }

        const line = `[${ok ? 'PASS' : 'FAIL'}] ${width}px | ${route.label} (${
          route.hash
        }) | scrollW=${metrics?.scrollWidth}/${metrics?.innerWidth} overflow=${
          metrics?.overflow
        } textLen=${metrics?.textLen} nan=${metrics?.hasNaN} errorState=${
          metrics?.hasErrorState
        } brokenImages=${metrics?.brokenImages?.length || 0}${
          shotName ? ` | shot=${shotName}` : ''
        }`;
        if (metrics?.brokenImages?.length) {
          console.log(`  broken: ${metrics.brokenImages.join(', ')}`);
        }
        console.log(line);
        report.push({
          width,
          route: route.hash,
          label: route.label,
          ok,
          metrics,
          shotName,
        });
      }
    }

    ws.close();
  } finally {
    chrome.kill();
    server.close();
  }

  console.log(
    `\n=== Multi-Width Visual Audit (320/375/390/414/430): ${
      total - failed
    }/${total} PASSED, ${failed} FAILED ===`
  );
  process.exit(failed > 0 ? 1 : 0);
}

main().catch((err) => {
  console.error('AUDIT_ERROR:', err);
  process.exit(1);
});
