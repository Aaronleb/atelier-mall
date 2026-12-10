/**
 * 杯间酒里小程序 UI 自动化公共库（miniprogram-automator）
 *
 * 设计要点：
 * 1. 微信开发者工具的 `page.$()` 在本项目（uni-app + 自定义组件）下只能命中最外层节点，
 *    因此统一改用 `page.xpath()` 做元素定位。
 * 2. 文本节点（<text>/<view> 内的纯文本）大多不响应 tap 冒泡，点击时优先点可交互宿主元素
 *    （button / 带 @tap 的 view），必要时用 tapLabel() 回退到父节点。
 * 3. 元素可见性用 size() 判定，避免命中弹窗里 width=0 的隐藏节点。
 *
 * 环境变量：
 *   MP_CLI_PATH   开发者工具 CLI 路径，默认 /Applications/wechatwebdevtools.app/Contents/MacOS/cli
 *   MP_PROJECT    小程序构建产物目录，默认 app/dist/dev/mp-weixin
 *   MP_WS         已启动的 auto 端口，默认 ws://127.0.0.1:9421
 *   MP_SHOT_DIR   截图输出目录，默认工具目录下 screenshots/<runId>
 */
const automator = require('miniprogram-automator');
const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '../../..');
const CLI = process.env.MP_CLI_PATH || '/Applications/wechatwebdevtools.app/Contents/MacOS/cli';
const PROJECT = process.env.MP_PROJECT || path.join(ROOT, 'app/dist/dev/mp-weixin');
const WS = process.env.MP_WS || 'ws://127.0.0.1:9421';
const RUN_ID = process.env.MP_RUN_ID || new Date().toISOString().replace(/[:.]/g, '-').slice(0, 19);
const SHOTS = process.env.MP_SHOT_DIR || path.join(__dirname, 'screenshots', RUN_ID);

let mp = null;
const report = [];

const log = (...args) => console.log(new Date().toISOString().slice(11, 19), ...args);
const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

/** 连接已在 auto 模式运行的工具；连不上或会话僵死则用 automator 启动带窗口的会话 */
async function openSession() {
  if (!process.env.MP_WS_ONLY) {
    try {
      mp = await automator.connect({ wsEndpoint: WS });
      const page = await withTimeout(mp.currentPage(), 8000, 'currentPage');
      await withTimeout(page.size(), 8000, 'page.size');
      log('connected', WS);
      return attach(mp);
    } catch (e) {
      log('existing session unusable, launching devtools window...', e.message);
      try {
        await mp?.dispose?.();
      } catch (ignore) {
        /* noop */
      }
      mp = null;
    }
  }
  mp = await automator.launch({ cliPath: CLI, projectPath: PROJECT, timeout: 180000 });
  let ready = false;
  for (let i = 0; i < 30; i++) {
    await sleep(2000);
    const page = await mp.currentPage().catch(() => null);
    if (page && page.path) {
      ready = true;
      break;
    }
  }
  if (!ready) {
    // 上一个会话残留的窗口会让 launch 拿到空页面，杀掉工具进程重来一次
    log('no page after launch, restarting devtools...');
    try {
      require('child_process').execSync('pkill -f wechatwebdevtools || true');
    } catch (ignore) {
      /* noop */
    }
    await sleep(4000);
    mp = await automator.launch({ cliPath: CLI, projectPath: PROJECT, timeout: 180000 });
    for (let i = 0; i < 30; i++) {
      await sleep(2000);
      const page = await mp.currentPage().catch(() => null);
      if (page && page.path) {
        ready = true;
        break;
      }
    }
  }
  if (!ready) throw new Error('devtools window opened but no page');
  // 渲染健康检查：窗口被关掉/隐藏时 currentPage 仍能返回路径，但截图和 tap 会超时
  try {
    fs.mkdirSync(SHOTS, { recursive: true });
    await withTimeout(
      mp.screenshot({ path: path.join(SHOTS, '_healthcheck.png') }),
      12000,
      'healthcheck',
    );
  } catch (e) {
    log('simulator not rendering, restarting devtools...', e.message);
    try {
      await withTimeout(mp.close(), 8000, 'close');
    } catch (ignore) {
      /* noop */
    }
    try {
      require('child_process').execSync('pkill -f wechatwebdevtools || true');
    } catch (ignore) {
      /* noop */
    }
    await sleep(4000);
    mp = await automator.launch({ cliPath: CLI, projectPath: PROJECT, timeout: 180000 });
    for (let i = 0; i < 30; i++) {
      await sleep(2000);
      const page = await mp.currentPage().catch(() => null);
      if (page && page.path) {
        ready = true;
        break;
      }
    }
    if (!ready) throw new Error('devtools window opened but no page');
  }
  log('launched, page ready');
  return attach(mp);
}

/** 结束会话（关闭自动化窗口），避免下次 launch 抢到残留窗口 */
async function close() {
  try {
    await withTimeout(mp.close(), 15000, 'close');
  } catch (e) {
    log('close failed', e.message);
  }
}

function attach(instance) {
  instance.on('console', (msg) => {
    if (msg.type !== 'error') return;
    const text = (msg.args || [])
      .map((a) => (a && (a.value !== undefined ? a.value : a.description)) || '')
      .join(' ');
    log('[console.error]', text.slice(0, 200));
  });
  instance.on('exception', (e) => log('[exception]', JSON.stringify(e).slice(0, 300)));
  return instance;
}

function withTimeout(promise, ms, label) {
  return Promise.race([
    promise,
    new Promise((_, reject) => setTimeout(() => reject(new Error(`${label} timeout`)), ms)),
  ]);
}

const current = () => mp.currentPage();

async function shot(name) {
  fs.mkdirSync(SHOTS, { recursive: true });
  try {
    await mp.screenshot({ path: path.join(SHOTS, `${name}.png`) });
  } catch (e) {
    log('screenshot failed', name, e.message);
  }
}

function check(name, ok, detail = '') {
  report.push({ name, ok: !!ok, detail });
  console.log(`${ok ? 'PASS' : 'FAIL'} ${name}${detail ? ' :: ' + detail : ''}`);
}

/** 取 xpath 前 max 个匹配 */
async function all(page, xp, max = 12) {
  const out = [];
  for (let i = 1; i <= max; i++) {
    const el = await page.xpath(`(${xp})[${i}]`).catch(() => null);
    if (!el) break;
    out.push(el);
  }
  return out;
}

async function isVisible(el) {
  try {
    const s = await el.size();
    return parseFloat(s.width) > 0 && parseFloat(s.height) > 0;
  } catch (e) {
    return false;
  }
}

/** 返回第一个可见匹配（全部不可见时返回第一个匹配，便于排查） */
async function visible(page, xp, max = 12) {
  const els = await all(page, xp, max);
  for (const el of els) {
    if (await isVisible(el)) return el;
  }
  return els[0] || null;
}

async function tap(page, xp, label) {
  const el = await visible(page, xp);
  if (!el) {
    log('tap not found', label || xp);
    return false;
  }
  await el.tap();
  log('tap', label || xp);
  return true;
}

/** 点文字：先精确、再包含、最后退到父节点 */
async function tapLabel(page, text) {
  const safe = text.replace(/"/g, '');
  let el = await visible(page, `//*[text()="${safe}"]`);
  if (el) {
    await el.tap();
    log('tapLabel', text);
    return true;
  }
  el = await visible(page, `//*[contains(text(),"${safe}")]`, 20);
  if (el) {
    await el.tap();
    log('tapLabel~', text);
    return true;
  }
  el = await visible(page, `//*[text()="${safe}"]/..`);
  if (el) {
    await el.tap();
    log('tapLabel(parent)', text);
    return true;
  }
  log('tapLabel not found', text);
  return false;
}

/** 按可访问性/样式类点击（优先可见元素，自动跳过弹窗里 0 尺寸的副本） */
async function tapClass(page, cls, label) {
  return tap(page, `//*[contains(@class,"${cls}")]`, label || cls);
}

/** 页面文本快照（注意：不包含 input 的值，输入校验请读 element.value()） */
async function pageText(page) {
  // 页面根节点在不同页面层级不同（s-layout / v2-page / 直接 view），取前几个 view 的最长文本
  let best = '';
  const roots = await all(page, '//view', 4);
  for (const el of roots) {
    const text = (await el.text().catch(() => '')).replace(/\s+/g, ' ');
    if (text.length > best.length) best = text;
  }
  if (!best) {
    const pageEl = await page.xpath('//page').catch(() => null);
    if (pageEl) best = (await pageEl.text()).replace(/\s+/g, ' ');
  }
  return best;
}

async function exists(page, xp) {
  return !!(await page.xpath(xp).catch(() => null));
}

async function hasText(page, text) {
  const safe = text.replace(/"/g, '');
  return exists(page, `//*[contains(text(),"${safe}")]`);
}

function summary(title = 'UI 审计') {
  const failed = report.filter((r) => !r.ok);
  console.log(`\n==== ${title} ====`);
  console.log(`total ${report.length}, passed ${report.length - failed.length}, failed ${failed.length}`);
  failed.forEach((f) => console.log('  FAIL:', f.name, f.detail));
  fs.mkdirSync(SHOTS, { recursive: true });
  fs.writeFileSync(
    path.join(SHOTS, 'report.json'),
    JSON.stringify({ runId: RUN_ID, project: PROJECT, at: new Date().toISOString(), report }, null, 2),
  );
  console.log('screenshots:', SHOTS);
}

module.exports = {
  ROOT,
  CLI,
  PROJECT,
  WS,
  RUN_ID,
  SHOTS,
  openSession,
  close,
  mp: () => mp,
  current,
  shot,
  check,
  all,
  visible,
  isVisible,
  tap,
  tapClass,
  tapLabel,
  pageText,
  exists,
  hasText,
  sleep,
  log,
  summary,
};
