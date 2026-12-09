# 杯间酒里微信小程序商城 V2 — Wave 3 外部真实依赖切换、真机验收与三阶段灰度 Runbook

> **合规红线声明**：本 Runbook 中所有外部真实依赖（微信小程序正式主体与酒类类目、微信支付商户号与 API v3 证书、第三方私域/标签平台正式接口、正式品牌授权素材与法律协议文本）均需甲方提供真实凭据与书面确认后方可切换。**严禁以本地沙箱 Mock 支付或模拟同步结果冒充 Wave 3 生产验收结论。**

---

## 一、上线前置冻结清单（OQ-001 至 OQ-024）

在正式放量前，由业务负责人与法务/财务逐项确认并在后台 `mall_v2_rule_config` 写入正式值、逐项置为 `frozen = 1`：

| OQ 编号 | 对应 `rule_key` | 冻结确认要点 | 未冻结默认安全态 |
| --- | --- | --- | --- |
| OQ-001 ~ OQ-004 | `oq001.compliance.policy` | 正式品牌名、Logo、授权摄影素材、18 岁酒类警示文案、用户协议与隐私政策正式版本号 | 保留合规提示，使用占位版本 |
| OQ-005 ~ OQ-007 | `oq005.source.attribution` | 首次来源永不覆盖、最近来源更新窗口、无来源/无效来源展示文案与导出脱敏口径 | 缺失标 `UNKNOWN_MISSING`，不伪造自然流量 |
| OQ-008 | `oq008.point.deduct_rate` | 确认 `1 积分 = 0.1 元`（`pointToCent=10`）、起用门槛、单笔抵扣上限比例、适用商品范围 | 默认不强制勾选（`defaultChecked=false`） |
| OQ-009 | `oq009.point.refund_policy` | 整单与部分退款的已用积分退回与获得积分扣回口径、余额不足挂差额台账策略 | 严格拆分退回/扣回流水，防负余额 |
| OQ-010 | `oq010.point.budget_policy` | 周期预算总额、预警阈值（默认 80%）、超预算拦截模式（`BLOCK` / `WARN`） | 默认支持超预算 `BLOCK` 拦截 |
| OQ-011 | `oq011.gift.policy` | 礼赠领取有效期（默认 72h）、收礼页价格隐藏策略、礼赠积分归属（`PAYER`/`RECEIVER`/`BOTH`） | 未冻结时标 `PENDING_CONFIRM`，不擅自发分 |
| OQ-012 ~ OQ-014 | `oq012.referral.policy` | 普通会员单层积分推荐有效首购门槛、奖励积分数、退款扣回口径 | 仅单层积分，严禁泄露或发放现金佣金 |
| OQ-015 ~ OQ-017 | `oq015.captain.commission_policy` | 团长计佣基数（实付净额）、单层比例、结算周期、单笔提现上下限与手续费 | 未通过审核拦截；无真实打款回执禁标已到账 |
| OQ-018 ~ OQ-024 | 外部平台/运维项 | 正式小程序 AppID/类目/域名、微信支付商户号、第三方私域接口、五类岗位真实管理员账号、灰度名单 | 未就绪前禁止切至全量发布 |

---

## 二、真实外部通道切换操作步骤

### 1. 微信小程序正式主体与合法域名
1. 在微信公众平台配置正式企业主体小程序，开通酒类销售所需资质类目（食品经营许可证/酒类备案）。
2. 配置 `request`、`uploadFile`、`downloadFile` 合法 HTTPS 域名，更新 `app/` 生产环境变量与 `manifest.json` 正式 `appid`。
3. 同步隐私保护指引（收货地址、手机号自愿授权、剪贴板/相册仅在主动触发时申请）。

### 2. 微信支付 API v3 正式切换（关闭 Mock 支付）
1. 在后台【支付管理 -> 应用/渠道管理】中：
   - **禁用并下线 `mock` 支付渠道**（`UPDATE pay_channel SET status = 1 WHERE code = 'mock';`）；
   - 配置正式 `wx_lite` 渠道（填入真实 `appId`、`mchId`、`apiV3Key`、商户私钥及证书序列号）；
   - 将 `pay_app.order_notify_url` 与 `refund_notify_url` 指向正式 HTTPS 域名：
     - `https://<prod-domain>/app-api/trade/order/update-paid`
     - `https://<prod-domain>/admin-api/trade/after-sale/update-refunded`（退款回调为 admin-api 且 `@PermitAll`，评估 P0 修正；本地沙箱同理）
2. 参考 `server/yudao-server/src/main/resources/application-prod-v2.example.yaml` 注入生产环境变量。
3. **小额真钱闭环验收（0.01 元 ~ 1.00 元）**：
   - 验证真实拉起微信支付 -> 支付成功回调 -> 重复回调幂等 -> 整单与部分原路退款 -> 微信支付商户账单与商城 `trade_pay_reconcile_exception`（应为 0 异常）对账一致。

### 3. 第三方标签/私域平台真实联调（FR-032）
1. 注入真实 `THIRD_PARTY_CRM_WEBHOOK_URL`、`THIRD_PARTY_CRM_API_TOKEN`（可选 `THIRD_PARTY_CRM_TIMEOUT_MS`），对应配置键 `mall.crm.third-party.webhook-url` / `api-token` / `timeout-ms`；未配置 webhook 时系统明确返回 `EXTERNAL_NOT_CONFIGURED`，严禁伪造成功。
2. 在测试账号提交自愿资料保存，验证 `member_third_party_sync_log` 状态变为 `SUCCESS` 且记录外部 `external_id`；模拟超时/5xx 验证不阻断前台购买且支持后台手工重试补同步。

### 4. 安全清理验收演示账号
```sql
-- 正式环境务必禁用 sql/v2/v2_01_ui_ops_audit.sql 中初始化的演示账号
UPDATE system_users SET status = 1 WHERE id IN (5101, 5102, 5103, 5104, 5105, 5106);
```

---

## 三、多屏宽与真机走查清单（UAT-019）

在发布体验版前，需覆盖 **320 / 375 / 390 / 414 / 430** 逻辑像素宽度及主流 iOS / Android 微信真机（含刘海屏/灵动岛与底部安全区）：

- [ ] 首页、分类、商品详情、购物车无横向溢出、文字截断或按钮遮挡；
- [ ] V2 米白 `#F9F7F5` / 橄榄绿 `#70776B` / 深棕灰 `#4D4844` 视觉一致，正文字体对比度满足 >= 4.5:1，可点击热区 >= 44×44；
- [ ] 结算页（`confirm.vue`）分列商品金额、积分抵扣、运费与实付，成年确认弹窗与防连点提交正常；
- [ ] 我的页（`user.vue`）按身份隔离展示：普通会员仅见“推荐有礼”与“成为团长”申请入口，审核通过团长可见“团长推广中心”；
- [ ] 礼赠分享卡片在微信真机打开后，未登录收礼人登录完通过 `giftContext` 自动回到原礼物领取页，价格隐藏且成年提示清晰。

---

## 四、三阶段灰度发布与红线熔断回滚预案

| 阶段 | 放量范围 | 准入条件 | 持续观测指标 |
| --- | --- | --- | --- |
| **Phase 1：内部验证** | 内部员工与测试白名单（10–20 人） | `uat_suite.py` 100% PASS + 真实微信支付 0.01 元闭环 + 5 类角色真实账号就绪 | 支付成功率、退款对账差异=0、积分对账差异=0 |
| **Phase 2：邀请灰度** | 种子会员与首批审核通过团长（100–500 人） | Phase 1 运行 >= 48h 零 P0/P1 异常、UAT-019 真机全部通过 | 礼赠领取并发无死锁、推荐/团长不串账、CRM 同步成功率 |
| **Phase 3：全量发布** | 全部小程序自然访问与推广渠道流量 | Phase 2 财务/积分/佣金日对账连续 3 天差异为 0 | 全链路异常告警、越权拦截日志（`mall_v2_audit_log`） |

### 立即停止发布与回滚红线（任一触发即熔断）
1. 出现任何资金错账（支付金额不匹配、超额退款、重复扣款未幂等）或 `trade_pay_reconcile_exception` 未预期激增；
2. `/admin-api/member/point/reconcile` 出现 `diffUserCount > 0`（积分余额与流水汇总不平账）；
3. 普通会员看到团长现金佣金/提现界面，或普通推荐错误产生现金佣金；
4. 后台出现角色越权成功操作高风险接口。

### 软回滚步骤（严守 UAT-022：历史数据 100% 保留可读）
1. 在 `mall_v2_rule_config` 将异常模块对应规则置 `frozen = 0`，立刻止血高风险自动发分/计佣；
2. 微信小程序后台回退至上一稳定线上版本，后端回滚至上一发布镜像；
3. 严禁删除 V2 数据表，确保已产生的历史订单、积分流水、礼赠记录、推荐与团长审核台账在后台持续可查可对账。

---

## 五、Wave 1 临时并发 Worktree 清理指令（合流确认后按需执行）

Wave 1 六条并发泳道已全量合入 `v2-integration`，并通过自动化验收（本轮复跑：六泳道 93/93、V2 业务闭环 33/33、跨模块 UAT 套件 20/20，口径见 `tools/v2/uat_suite.py`），确认无需再回溯各独立 worktree 时，可在主仓库根目录执行：

```bash
for wt in wt-ui-ops wt-trade-pay wt-member-crm wt-points wt-gift wt-growth; do
  git worktree remove "../atelier-mall-wt/${wt}" --force 2>/dev/null || true
done
git worktree prune
```
