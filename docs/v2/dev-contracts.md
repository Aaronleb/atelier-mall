# 杯间酒里微信小程序商城 V2 · 多 Agent 并发开发共享契约（Wave 0 冻结）

> 基线分支：`v2-base`
> 适用范围：PRD V2 模块 01–10（P0 必选模块），模块 11/12 仅预留接口扩展点。
> 铁律：**所有 Wave 1 泳道 Agent 必须严格遵守本契约的目录所有权、扩展点签名、错误码号段与菜单 ID 号段，严禁越界修改共享热点文件。**

---

## 1. 共享扩展点契约（禁止跨泳道直接改主流程）

1. **订单生命周期扩展**：沿用 `cn.iocoder.yudao.module.trade.service.order.handler.TradeOrderHandler`。
2. **售后退款成功扩展（Wave 0 新增）**：
   - 接口：`cn.iocoder.yudao.module.trade.service.aftersale.handler.TradeAfterSaleRefundHandler`
   - 上下文：`AfterSaleRefundContext(order, orderItem, afterSale, payRefundId, refundPrice, fullRefund, idempotentKey)`
   - 调用点：`AfterSaleServiceImpl.updateAfterSaleRefunded` 退款成功事务内同步派发。
   - 各泳道职责：Lane D 实现积分冲正 Handler、Lane E 实现礼赠退款 Handler、Lane F 实现普通推荐扣回 & 团长佣金冲回 Handler。**所有实现必须按 `idempotentKey` 保证幂等。**
3. **会员注册完成事件（Wave 0 新增）**：
   - 事件：`cn.iocoder.yudao.module.member.event.MemberRegisteredEvent(userId, mobile, registerIp, terminal)`
   - 发布点：`MemberUserServiceImpl.createUser`。
   - 监听方：Lane C（来源归因补关联）、Lane F（普通推荐关系建立）。
4. **跨模块积分契约**：
   - `MemberPointApi.addPointIdempotent(userId, point, bizType, bizId)`
   - `MemberPointApi.reducePointIdempotent(userId, point, bizType, bizId)`
   - `MemberPointBizTypeEnum` 已预留：`ORDER_USE_PARTIAL_REFUND_RETURN(14)`、`ORDER_GIVE_PARTIAL_REFUND_DEDUCT(24)`、`GIFT_GIVE(31)`、`GIFT_GIVE_CANCEL(32)`、`REFERRAL_FIRST_ORDER(41)`、`REFERRAL_FIRST_ORDER_CANCEL(42)`、`TASK_REWARD(51)`、`ADMIN_MANUAL_DEDUCT(52)`。
5. **OQ 规则配置中心（Wave 0 新增）**：
   - 表：`mall_v2_rule_config`（DDL 见 `sql/v2/v2_00_base_contracts.sql`）
   - 服务：`cn.iocoder.yudao.module.member.service.ruleconfig.MallRuleConfigService`
   - 规则键约定：
     - `oq001.compliance.policy`（成年确认/协议版本）
     - `oq005.source.attribution`（首次/最近来源与归因优先级）
     - `oq008.point.deduct_rate`（1积分=0.1元、门槛与上限）
     - `oq009.point.refund_policy`（整单/部分退款积分冲正口径）
     - `oq010.point.budget_policy`（积分预算预警与拦截）
     - `oq011.gift.policy`（送礼超时、价格展示、礼赠积分归属 `pointOwner`）
     - `oq012.referral.policy`（普通会员单层首购门槛与积分）
     - `oq015.captain.commission_policy`（团长单层比例、基数与提现限额）

---

## 2. 六条泳道独占目录、号段与分支契约

### Lane A（`wt-ui-ops` / `feat/v2-lane-a-ui-ops` / 端口 `48081`）
- 覆盖：FR-001 ~ FR-004, FR-090
- 菜单 ID 号段：`5100 - 5199`
- 错误码段：Trade `1_011_020_000 - 1_011_020_099`
- SQL 文件：`sql/v2/v2_01_ui_ops_audit.sql`
- 独占目录：`app/sheep/scss/`、`app/pages/index/{index,category,search}.vue`、`app/sheep/components/`、`admin/src/views/mall/promotion/diy/`、`admin/src/views/system/`、对应 DIY/权限后端类
- 禁止修改：`app/pages/order/confirm.vue`、`app/pages/index/user.vue`、交易/积分/分销核心服务

### Lane B（`wt-trade-pay` / `feat/v2-lane-b-trade-pay` / 端口 `48082`）
- 覆盖：FR-010 ~ FR-016
- 菜单 ID 号段：`5200 - 5299`
- 错误码段：Trade `1_011_021_000 - 1_011_021_099`
- SQL 文件：`sql/v2/v2_02_trade_pay_refund.sql`
- 独占目录：`yudao-module-product/`、`yudao-module-trade/.../{cart,order,aftersale,price}/`（不动 `TradePoint*`/`TradeBrokerage*`）、`yudao-module-pay/`、`app/pages/{goods,order,pay}/`、`app/pages/index/cart.vue`、`admin/src/views/mall/{product,trade/order,trade/afterSale}/`

### Lane C（`wt-member-crm` / `feat/v2-lane-c-member-crm` / 端口 `48083`）
- 覆盖：FR-020 ~ FR-022, FR-030 ~ FR-032, FR-091 ~ FR-092
- 菜单 ID 号段：`5300 - 5399`
- 错误码段：Member `1_004_021_000 - 1_004_021_099`
- SQL 文件：`sql/v2/v2_03_member_source_crm_entry.sql`
- 独占目录：`yudao-module-member/`（除 `point/` 外）、`app/pages/index/login.vue`、`app/pages/user/profile/`、`admin/src/views/member/`（除 `point/` 外）

### Lane D（`wt-points` / `feat/v2-lane-d-points` / 端口 `48084`）
- 覆盖：FR-040 ~ FR-042, FR-050 ~ FR-052
- 菜单 ID 号段：`5400 - 5499`
- 错误码段：Member `1_004_022_000 - 1_004_022_099`；Trade `1_011_023_000 - 1_011_023_099`
- SQL 文件：`sql/v2/v2_04_points_budget_reversal.sql`
- 独占目录：`yudao-module-member/.../point/`、`yudao-module-trade/.../TradePoint*` & `TradeMemberPoint*`、`app/pages/user/wallet/score*.vue`、`admin/src/views/member/point/`

### Lane E（`wt-gift` / `feat/v2-lane-e-gift` / 端口 `48085`）
- 覆盖：FR-060 ~ FR-063
- 菜单 ID 号段：`5500 - 5599`
- 错误码段：Trade `1_011_024_000 - 1_011_024_099`
- SQL 文件：`sql/v2/v2_05_social_gift.sql`
- 独占目录：`yudao-module-trade/.../gift/`、`app/pages/gift/`、`admin/src/views/mall/trade/gift/`

### Lane F（`wt-growth` / `feat/v2-lane-f-growth` / 端口 `48086`）
- 覆盖：FR-070 ~ FR-072, FR-080 ~ FR-082
- 菜单 ID 号段：`5600 - 5699`
- 错误码段：Trade `1_011_025_000 - 1_011_025_099`
- SQL 文件：`sql/v2/v2_06_referral_captain.sql`
- 独占目录：`yudao-module-trade/.../{brokerage,referral}/`、`TradeBrokerageOrderHandler.java`、`app/pages/commission/`、`app/pages/referral/`、`admin/src/views/mall/trade/{brokerage,referral}/`

---

## 3. 前台预注册路由与 Store 契约（已在 Wave 0 冻结）

- 主题变量：`app/sheep/scss/theme/_v2-tokens.scss`
- 状态组件：`<s-state-view status="loading|empty|error|unauth|forbidden" ... />`
- 预注册路由：
  - `/pages/referral/index`（Lane F）
  - `/pages/commission/apply`（Lane F）
  - `/pages/public/privacy`、`/pages/public/agreement`、`/pages/public/entry-invalid`（Lane A/C）
- 上下文恢复：`sheep.$store('user').setRedirectContext(...)` / `setSourceContext(...)` / `setGiftContext(...)`

---

## 4. 合流门禁

每个泳道合入 `v2-integration` 前必须同时满足：
1. `git diff --name-only v2-base` 无越界修改共享热点文件；
2. `cd server && mvn -pl yudao-server -am -DskipTests compile` 编译通过；
3. 本泳道 `tools/v2/test_lane_*.py` 100% PASS。
