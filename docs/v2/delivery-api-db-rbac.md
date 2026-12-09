# 杯间酒里微信小程序商城 V2 — 交付资产总表（数据库字典 · API 清单 · 角色权限矩阵）

> 对应范围：PRD V2 模块 01–10（FR-001 至 FR-092，共 36 项 P0 需求；模块 11/12 仅预留接口扩展点）
> 合流分支：`v2-integration`

---

## 一、V2 核心数据表字典（14 张新增核心表 + 关键增量字段）

| 表名 | 所属模块 | 业务职责 | 核心幂等/并发约束 |
| --- | --- | --- | --- |
| `mall_v2_rule_config` | Wave 0 配置中心 | 集中托管 OQ-001~OQ-016 业务规则 JSON 与 `frozen` 冻结态 | `UNIQUE (rule_key, tenant_id)`；未冻结时阻断高风险资金/积分自动发放 |
| `promotion_diy_publish_log` | 01 页面运营 | 记录装修页草稿保存、发布成功、发布校验失败前后摘要与操作人 | 发布失败保留线上 `published_property` 不覆盖 |
| `mall_v2_audit_log` | 10 权限与审计 | 记录高风险操作与 403 越权拦截日志（操作人、角色、URL、结果） | 统一由 `MallV2AuditLogService` 与安全切面写入 |
| `trade_pay_reconcile_exception` | 02 支付异常对账 | 记录金额不匹配、支付单号不匹配、回调异常待人工核查台账 | 独立事务 `REQUIRES_NEW` 落库，不随主事务回滚丢失 |
| `member_consent_log` | 03 免阻断登录 | 留痕会员同意用户协议/隐私政策版本号、成年确认及同意时间 | 每次登录/结算确认追加版本记录 |
| `member_third_party_sync_log` | 04 第三方同步 | 会员资料与行为向第三方私域/标签平台同步队列与脱敏日志 | `idempotent_key`；未配置真实外部地址时记为 `EXTERNAL_NOT_CONFIGURED` |
| `mall_product_entry` | 10 商品专属入口 | 商品专属推广链接/二维码 CRUD 与停用状态 | `UNIQUE (channel_code, tenant_id)` |
| `mall_product_entry_event` | 10 商品专属入口 | 入口访问/注册/支付订单/销售额不可变历史事实表 | 目标商品变更后保留原 `spu_id` 历史统计 |
| `member_point_reward_rule` | 05 积分奖励 | 场景化积分奖励规则、生效时段、单人限次与版本递增审计 | 配合 `member_point_record.idempotent_key` 唯一键防重 |
| `member_point_budget` | 06 积分预算 | 周期积分预算总额、已用、预警阈值及 `BLOCK` / `WARN` 策略 | 原子扣减防超发，触发预警留痕 |
| `member_point_manual_adjust_log` | 06 人工调分审计 | 后台人工增减积分的原因、凭证、前后余额、操作人留痕 | 禁止空原因、禁止扣成负余额 |
| `member_point_deficit_log` | 06 退款积分差额 | 退款扣回获得积分而会员余额不足时记录待追偿差额台账 | 与 `TradePointAfterSaleRefundHandler` 幂等联动 |
| `trade_gift_record` | 07 社交送礼 | 显式分离 `payer_user_id` 与 `receiver_user_id`、分享令牌与积分状态 | 数据库乐观锁 `WHERE id=? AND gift_status='UNCLAIMED' AND version=?` 保证领取/超时终态唯一 |
| `trade_gift_audit_log` | 07 社交送礼 | 礼赠分享、领取、超时取消、退款联动、积分发/扣全过程审计 | 按 `gift_id` / `order_id` 完整追踪 |
| `trade_member_referral` / `trade_member_referral_audit` | 08 普通会员推荐 | 普通会员单层积分推荐关系、有效首购发奖及异常改绑审计 | 拦截自我推荐、拦截非新客、仅单层不含现金佣金 |
| `trade_captain_apply` / `trade_captain_apply_log` | 09 团长审核隔离 | 团长申请状态机（`PENDING`/`APPROVED`/`REJECTED`/`DISABLED`）与审核日志 | `version` 乐观锁防并发重复审核；非 `APPROVED` 屏蔽佣金与提现 |

---

## 二、V2 核心 API 清单（App C 端 + Admin 管理端）

### 1. 共享规则配置与系统审计（Wave 0 + Lane A）
- `GET /app-api/member/rule-config/public-list`：免登录获取前台公开业务规则（品牌合规、积分 1:0.1、礼赠、推荐/团长说明）
- `GET /admin-api/member/rule-config/list` / `PUT /admin-api/member/rule-config/update`：后台规则配置与冻结开关管理
- `POST /admin-api/promotion/diy-page/publish`：装修页校验发布（草稿与发布权限分离，失败保留旧版）
- `GET /admin-api/promotion/diy-page/publish-log/page`：页面发布变更前后审计日志
- `GET /admin-api/system/v2-audit-log/page`：V2 安全与越权拦截审计日志分页

### 2. 商品、交易、支付异常与部分退款（Lane B）
- `GET /app-api/product/spu/page` / `get-detail`：免登录商品分页（酒类风味/产区筛选、价格排序、`soldOut` 真实库存）
- `POST /app-api/trade/order/create`：下单主链（成年确认强制校验、`idempotentKey` 防重提交、积分自主抵扣）
- `GET /app-api/trade/order/pay-status-poll`：支付结果确认中轮询接口（`PENDING_CONFIRM` / `PAID` / `CLOSED`）
- `POST /app-api/trade/order/update-paid`：支付回调入口（`FOR UPDATE` 当前读 + 金额校验 + 重复回调幂等 + 异常入对账表）
- `PUT /admin-api/trade/order/delivery`：发货乐观锁防重复冲突（`ORDER_DELIVERY_CONFLICT`）
- `POST /app-api/trade/after-sale/create` / `PUT /admin-api/trade/after-sale/refund`：整单与部分退款、累计可退上限校验、退款成功统一触发 `TradeAfterSaleRefundHandler`
- `GET /admin-api/trade/pay-reconcile/page` / `PUT /admin-api/trade/pay-reconcile/handle`：支付异常对账台账查询与处理

### 3. 免阻断登录、来源归因、自愿资料、第三方同步与商品入口（Lane C）
- `POST /app-api/member/consent/record` / `GET /app-api/member/consent/latest`：协议版本与成年确认留痕
- `POST /app-api/member/source/visit`：记录首次来源（永不覆盖）/最近来源（按规则更新）/未知来源原因（`UNKNOWN_MISSING` / `UNKNOWN_INVALID`）
- `GET /app-api/member/profile/fields` / `POST /app-api/member/profile/save`：自愿资料展示与保存（展示用途说明，不阻断购买）
- `DELETE /admin-api/member/profile-field/delete`：已有会员答案字段禁止物理删除（`PROFILE_FIELD_IN_USE_CANNOT_DELETE`）
- `GET /admin-api/member/crm-sync/page` / `POST /admin-api/member/crm-sync/retry`：第三方私域同步脱敏日志与手工重试
- `POST /admin-api/member/product-entry/create` / `update` / `GET /admin-api/member/product-entry/stats` / `GET /app-api/member/product-entry/resolve`：商品专属入口 CRUD、失效原因落地、历史事实统计

### 4. 积分规则、抵扣、预算、人工调分与退款冲正（Lane D）
- `POST /admin-api/member/point-rule/create` / `PUT /admin-api/member/point-rule/update` / `POST /admin-api/member/point-rule/grant-test`：奖励规则 CRUD、版本递增、唯一幂等键并发防重
- `POST /admin-api/member/point-budget/create` / `GET /admin-api/member/point-budget/page`：周期预算与 `BLOCK`/`WARN` 预警控制
- `POST /admin-api/member/point/manual-adjust` / `GET /admin-api/member/point/manual-adjust/page`：人工调分原因必填、余额保护与审计
- `GET /admin-api/member/point/reconcile` / `GET /admin-api/member/point/deficit/page`：账户余额与流水汇总实时对账、退款差额台账

### 5. 社交送礼与礼赠积分适配（Lane E）
- `GET /app-api/trade/gift/share`：仅已支付礼赠订单返回单笔唯一分享令牌
- `GET /app-api/trade/gift/info` / `POST /app-api/trade/gift/claim`：收礼人脱敏预览（默认不展示价格、带成年提示）与原子互斥领取
- `GET /app-api/trade/gift/detail-by-role`：送礼人/收礼人双视角脱敏查询，第三人越权拦截（`GIFT_NO_VIEW_PERMISSION`）
- `GET /admin-api/trade/gift/page` / `POST /admin-api/trade/gift/manual-timeout`：后台送礼人/收礼人双维度查询与手工超时处置

### 6. 普通会员单层积分推荐与团长双轨隔离（Lane F）
- `GET /app-api/trade/referral/entry` / `POST /app-api/trade/referral/bind` / `GET /app-api/trade/referral/page`：普通会员个人推荐码、单层绑定、自我推荐拦截（零现金字段）
- `GET /admin-api/trade/referral/page` / `GET /admin-api/trade/referral/audit/page`：推荐全链路与异常改绑审计
- `GET /app-api/trade/captain/apply/my` / `POST /app-api/trade/captain/apply/submit`：团长申请状态机与防重复提交
- `GET /admin-api/trade/captain/apply/page` / `PUT /admin-api/trade/captain/apply/audit` / `GET /admin-api/trade/captain/apply/logs`：团长审核并发乐观锁与变更日志
- `GET /app-api/trade/brokerage-user/get-summary` / `POST /app-api/trade/brokerage-withdraw/create`：未审核通过团长严格抛 `CAPTAIN_NOT_APPROVED`；多级团队恒为 0
- `PUT /admin-api/trade/brokerage-withdraw/approve` / `PUT /admin-api/trade/brokerage-withdraw/settle`：提现审核与财务结算岗位权限分离（无真实打款回执禁标已到账）

---

## 三、五类岗位角色权限矩阵（FR-090）

| 角色编码 | 角色名称 | 允许核心权限范围 | 明确禁止/越权拦截范围 |
| --- | --- | --- | --- |
| `v2_mall_ops` | 商城运营 | 商品管理、装修草稿与发布、积分奖励规则配置、商品专属入口配置、规则查看 | 禁止订单发货/退款、禁止财务提现打款、禁止删除系统审计日志 |
| `v2_order_aftersale` | 订单售后 | 订单查询/发货、售后审核/退款、礼赠查询与超时处理 | 禁止发布首页装修、禁止查看安全审计日志、禁止提现打款 |
| `v2_finance_audit` | 财务审核 | 支付异常对账处理、积分预算与对账查询、团长提现财务打款结算 | 禁止修改商品/装修、禁止越权审核团长资质、禁止修改系统权限 |
| `v2_member_manager` | 会员管理 | 会员来源/资料字段停用、第三方同步重试、普通推荐核查、团长资质审核 | 禁止财务打款、禁止订单发货退款、禁止系统角色变更 |
| `v2_system_admin` | 系统管理 | 角色菜单分配、规则中心冻结开关、全量 V2 安全与越权审计日志查看 | 遵循最小特权与操作全量留痕审计 |
