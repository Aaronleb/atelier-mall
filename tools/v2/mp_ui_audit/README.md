# 小程序 UI 自动化巡检（微信开发者工具）

基于 `miniprogram-automator` 驱动微信开发者工具的模拟器，对真机行为最接近的一层做点击回归：
首页装修、商品详情、购物车、确认订单、收银台、订单列表、我的页面。

scripts 里的 Python 泳道脚本覆盖接口，这里补齐「界面能不能点、点了有没有反应」。

## 前置条件

1. 后端已在 `48080` 运行，且已导入 V1/V2 SQL 与演示数据（`tenant-id: 1`）。
2. 小程序已构建并处于监听状态：

   ```bash
   cd app && pnpm dev:mp-weixin     # 产物 app/dist/dev/mp-weixin
   ```

3. 微信开发者工具已安装，并**开启服务端口**：
   `设置 → 安全设置 → 服务端口：开启`（CLI 与 automator 都依赖它）。
4. 打开自动化会话（保持后台运行，脚本通过 WebSocket 连它）：

   ```bash
   /Applications/wechatwebdevtools.app/Contents/MacOS/cli \
     auto --project "$PWD/app/dist/dev/mp-weixin" --auto-port 9421
   ```

   如果输出 `IDE service port disabled`，说明第 3 步没开。

## 运行

```bash
cd tools/v2/mp_ui_audit
pnpm install          # 只装 miniprogram-automator
node run-happy-path.js
node run-nav-probe.js
```

运行产物：`tools/v2/mp_ui_audit/screenshots/<runId>/`，内含逐步截图与 `report.json`（已 gitignore）。

## 开关

| 环境变量 | 作用 |
| --- | --- |
| `MP_ORDER=1` | 允许提交订单（**会真实创建订单**） |
| `MP_PAY=1` | 继续用「模拟支付」付款（隐含 `MP_ORDER`，**会产生已支付订单**） |
| `MP_GOODS=xxx` | 指定首页点击的商品名；不指定时自动取首页第一个商品 |
| `MP_WS=ws://127.0.0.1:9421` | 已启动的 auto 端口 |
| `MP_PROJECT=...` | 小程序产物目录 |
| `MP_SHOT_DIR=...` | 截图输出目录 |

默认只走到确认订单页：不落单、不支付，可以反复跑。加购这一步会往购物车里留一件商品。

脚本启动时会做一次渲染健康检查（尝试截图），若开发者工具窗口被关闭/隐藏导致模拟器不渲染，
会自动重启工具进程重开一次，避免半途 `timeout waiting for automator response`。

## 实现约定（改脚本前先看）

1. **用 `page.xpath()` 定位，不要用 `page.$()`**：本项目是 uni-app + 自定义组件 + `virtualHost`
   渲染，`page.$('.class')` 只能命中最外层节点，查不到组件内部元素。
2. **少点纯文本节点**：`<text>` / 纯文本的 `tap` 常常不冒泡到 `@tap` 宿主，
   优先点 `button` 或带 `@tap` 的 `view`；确实要按文案点，用 `tapLabel()`（含父节点回退）。
3. **可见性用 `size()` 判断**：弹窗未展开时 DOM 里仍有 width=0 的副本，直接命中的往往是隐藏那份。
4. **输入框用 `element.input()`，校验读 `element.value()`**：页面文本快照不包含 input 的值。

## 已知问题

最近一轮（2026-12-10）发现的 6 个问题里，5 个已修复并纳入断言；剩余 1 个待处理：

- 分类页商品卡 CTA 仍是上游橙色「去购买」，未套用 V2 橄榄绿主题（`--ui-BG-Main`）。

脚本里保留的回归断言：
- 分类页首屏必须有商品或空态（防“空白页”回归）。
- 购物车「修改规格」按钮右边不得超出视口。
- 积分抵扣勾选后必须有扣减或安全态提示。

结论与截图见 `docs/v2/mp-ui-audit-2026-12-10.md`。
