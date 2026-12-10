# 小程序本地 UI 走查报告（2026-12-10）

- 环境：微信开发者工具 2.02.2609250（Stable ARM64）+ 小程序模拟器
- 代码：`main` @ `dc4010e2` + 本轮工作区改动（未提交）
- 前端产物：`app/dist/dev/mp-weixin`（`pnpm dev:mp-weixin` 监听构建，热更新生效）
- 后端：`http://127.0.0.1:48080`，`local` profile，Mock 支付开启，`tenant-id: 1`
- 驱动：`miniprogram-automator`，脚本见 [`tools/v2/mp_ui_audit`](../../tools/v2/mp_ui_audit/README.md)
- 截图：`docs/v2/screenshots/mp-ui-audit/`

> 数据说明：15:00 重新执行了 `sql/seed-demo.sql` + `sql/seed-demo2-catalog.sql`，演示商品从
> 「无线降噪耳机 / 数码·美妆」换成酒款目录（山谷干白、赤霞珠干红…共 18 个 SPU）。
> 截图目录里 01–12、nav-* 已按新数据重跑；15 / 18 是问题修复前的对比图，仍是旧商品。

## 结论

主链路（首页 → 详情 → 加购 → 购物车 → 确认订单 → 收银台 → 支付 → 订单）**全流程可跑通**。
最后一轮复测：主流程 18 项断言、导航巡检 15 项断言全部通过。

本轮走查发现 6 个问题，其中 5 个已在工作区修复并复测通过，剩 1 个（分类页 CTA 配色）待处理。

## 覆盖范围

| 页面 | 操作 | 结果 |
| --- | --- | --- |
| 首页 | 轮播、搜索入口、装修菜单（新品首发/礼赠臻选/会员中心/全部分类） | 通过 |
| 首页 | 优惠券“领取” | 通过，按钮变“已领取” |
| 商品详情 | 进入、价格展示、选择规格弹窗 | 通过 |
| 商品详情 | 加入购物车（弹窗内确认） | 通过 |
| 购物车 | 数量 +/-、全选、合计联动 | 通过（399 → 798 → 399） |
| 购物车 | 编辑模式（取消/删除）、修改规格弹窗 | 通过 |
| 确认订单 | 地址选择页、订单备注输入 | 通过 |
| 确认订单 | 优惠券弹窗（含空态） | 通过 |
| 确认订单 | 积分抵扣勾选 | 通过（安全态提示可见） |
| 确认订单 | 礼赠开关开/关（祝福语、收礼人手机号） | 通过 |
| 确认订单 | 未勾选成年确认即提交 | 被拦截，提示“年满18周岁”，符合预期 |
| 确认订单 | 勾选成年确认后提交 | 通过，生成订单 |
| 收银台 | 支付方式切换（微信/支付宝/余额/Apple Pay/模拟）、立即支付 | 通过 |
| 支付结果 | 支付成功页 | 通过 |
| 订单 | 订单列表、订单详情、状态 | 通过（新单“待发货”） |
| 我的 | 订单、售后记录、积分、礼赠、品鉴偏好 | 通过 |

## 问题与处置

| # | 问题 | 处置 | 复测 |
| --- | --- | --- | --- |
| 1 | 分类页首屏偶发空白，没有 loading / 空态兜底 | `pages/index/category.vue`：默认样式 `second_one` → `first_one`，直接用一级分类展示商品 | 通过，首屏即有商品 |
| 2 | 购物车「修改规格」按钮贴近临界宽度、部分窗口下溢出右边缘被裁切 | `pages/index/cart.vue`：`titleWidth` 400 → 300，`.sku-edit-row` 改为独立一行并 `width:100%` | 通过，`right=336.5 < 390` |
| 3 | 优惠券弹窗两个 tab 都空白，无空态文案 | `s-coupon-select`：补“暂无可用优惠券 / 暂无不可用优惠券” | 通过，见 `08-coupon-popup.png` |
| 4 | 积分抵扣勾选后金额不变且无任何反馈 | `pages/order/confirm.vue`：安全态下展示“积分抵扣待运营确认后生效” | 通过，提示可见 |
| 5 | 首页“新品首发”指向 `search?keyword=新品`，演示数据命中 0 条 | `tools/gen_seed.py` + `sql/seed-demo.sql` 改指 `/pages/goods/list`，新增幂等脚本 `sql/v2/v2_12_demo_menu_link_fix.sql`（已执行） | 通过，跳转商品列表 |
| 6 | 分类页商品卡 CTA 仍是上游橙色「去购买」，与 V2 橄榄绿主题不一致 | **未处理** | — |

问题 1–5 的「修复前」截图（`18-before-category-empty.png`、`15-cart-sku-btn-overflow.png`）保留在截图目录，方便对比；`nav-03-category.png`、`08-coupon-popup.png` 为修复后效果。

### 关于问题 4 的判定

`mall_v2_rule_config.frozen=0` 是“未冻结安全态”，后端会主动拦截积分抵扣：

```
TradePointUsePriceCalculator:74 - [calculate][oq008 未冻结，积分抵扣待确认暂不生效 userId=1]
```

`frozen=0` 时“不抵扣”是预期行为，不是 bug；本次修复只补前端提示，规则状态未改动。

### 待办：问题 6

分类页 `first-one / first-two / second-one` 三个子组件里的购买按钮用的是默认橙色
（`app/pages/index/category.vue` 引用的组件 + 商品卡组件），没有套用
`app/sheep/scss/theme/_v2-tokens.scss` 的 `--ui-BG-Main`。建议统一后再跑一次多宽度视觉走查。

## 测试遗留数据

走查时用「模拟支付」真实创建并支付了一笔订单：

- `no = o202612101102501`，3 × 无线降噪耳机，￥1197.00，状态“待发货”
- 因自动化误触礼赠开关，`trade_gift_record` 同时生成了一条记录（`gift_status = UNCLAIMED`）

清理请走后台取消/退款流程，不要直接 `DELETE` 业务表。

## 复现

```bash
# 1) 后端 + 小程序监听构建
cd app && pnpm dev:mp-weixin

# 2) 开发者工具开启服务端口：设置 → 安全设置 → 服务端口

# 3) 跑脚本（默认不落单、不支付）
cd tools/v2/mp_ui_audit && pnpm install
node run-nav-probe.js
node run-happy-path.js

# 完整下单 + 模拟支付（会真实下单）
MP_PAY=1 node run-happy-path.js
```
