# 杯间酒里微信小程序商城 V2 — SQL 顺序执行与回滚指南

## 1. 执行前置要求（必读）

1. **字符集强制要求**：执行所有 SQL 文件时，必须显式指定 `--default-character-set=utf8mb4`，防止中文菜单名、规则说明、审计文案发生乱码。
2. **存量核心表自增主键自检**：若历史基础库导出的核心交易/支付表缺少 `AUTO_INCREMENT`，请先运行以下检查 SQL；如有输出，请补齐 `MODIFY COLUMN id BIGINT NOT NULL AUTO_INCREMENT`：
   ```sql
   SELECT TABLE_NAME, COLUMN_NAME, EXTRA
   FROM INFORMATION_SCHEMA.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE() AND COLUMN_NAME = 'id'
     AND TABLE_NAME IN (
       'trade_order', 'trade_order_item', 'trade_after_sale', 'trade_cart',
       'pay_order', 'pay_order_extension', 'pay_channel', 'pay_notify_log',
       'promotion_banner'
     )
     AND EXTRA NOT LIKE '%auto_increment%';
   ```
3. **幂等性保障**：全部 7 个脚本均采用 `CREATE TABLE IF NOT EXISTS`、`INSERT IGNORE` / `ON DUPLICATE KEY UPDATE` 及动态列存在性判断，支持按序重复执行。

---

## 2. 顺序执行清单（严禁乱序）

| 序号 | 文件名 | 所属泳道 / 模块 | 菜单 ID 号段 | 核心表与变更 |
| --- | --- | --- | --- | --- |
| 0 | `v2_00_base_contracts.sql` | Wave 0 共享契约 | — | `mall_v2_rule_config`（OQ-005 ~ OQ-016 规则中心初始化） |
| 1 | `v2_01_ui_ops_audit.sql` | Lane A（01 视觉/运营 + FR-090 审计） | `5100–5199` | `promotion_diy_page` 发布快照字段、`promotion_diy_publish_log`、`mall_v2_audit_log`、5 类岗位角色与权限矩阵 |
| 2 | `v2_02_trade_pay_refund.sql` | Lane B（02 商品交易/支付/售后） | `5200–5299` | `product_spu` 酒类风味/产区/年份字段、`trade_order` 成年确认/发货乐观锁、`trade_pay_reconcile_exception` |
| 3 | `v2_03_member_source_crm_entry.sql` | Lane C（03-04 会员来源/资料同步 + FR-091/092） | `5300–5399` | `member_user` 首次/最近/未知来源字段、`member_consent_log`、`member_third_party_sync_log`、`mall_product_entry`、`mall_product_entry_event` |
| 4 | `v2_04_points_budget_reversal.sql` | Lane D（05-06 积分规则/预算/冲正） | `5400–5499` | `member_point_record.idempotent_key`、`member_point_reward_rule`、`member_point_budget`、`member_point_manual_adjust_log`、`member_point_deficit_log` |
| 5 | `v2_05_social_gift.sql` | Lane E（07 社交送礼） | `5500–5599` | `trade_gift_record`（付款人/收礼人隔离 + 乐观锁 `version` + 礼赠积分状态）、`trade_gift_audit_log` |
| 6 | `v2_06_referral_captain.sql` | Lane F（08 普通推荐 + 09 团长双轨隔离） | `5600–5699` | `trade_member_referral`、`trade_member_referral_audit`、`trade_captain_apply`、`trade_captain_apply_log`、`trade_brokerage_withdraw` 审核/结算分离字段 |
| 7 | `v2_07_freeze_safe_baseline.sql` | 评估 P0-2 安全基线 | — | 已部署库中未经甲方确认的 OQ 规则（oq005/008/009/010/012/015）回退为 `frozen=0`；幂等 |
| 8 | `v2_08_brand_cleanup.sql` | 交付品牌清理 | — | 清理第三方框架演示名称与开发运维菜单 |
| 9 | `v2_09_fix_mojibake.sql` | 乱码修复 | — | 修复历史乱码文案，可重复执行 |
| 10 | `v2_10_rbac_menu_backfill.sql` | FR-090 RBAC 矩阵回填 | 5300–5699 | 回填 v2_01 执行时尚未创建的 V2 菜单；新增财务结算角色 5107（审核/结算分离） |
| 11 | `v2_11_demo_seed_repair.sql` | 演示数据修复（仅本地/演示/UAT） | — | 补齐演示会员 2/3；为演示会员初始积分补记流水，修复对账差异 |
| 12 | `v2_12_demo_menu_link_fix.sql` | 演示装修链接修复（仅本地/演示/UAT） | — | 首页“新品首发”由空结果的搜索页改为商品列表 `/pages/goods/list`；幂等 |

> 注意：`v2_10` 必须在 `v2_03`–`v2_06` 之后执行，否则 V2 业务菜单仍无法授予岗位角色。

### 一键按序导入命令

```bash
DB_NAME="ruoyi-vue-pro"
DB_USER="yudao"
for f in \
  sql/v2/v2_00_base_contracts.sql \
  sql/v2/v2_01_ui_ops_audit.sql \
  sql/v2/v2_02_trade_pay_refund.sql \
  sql/v2/v2_03_member_source_crm_entry.sql \
  sql/v2/v2_04_points_budget_reversal.sql \
  sql/v2/v2_05_social_gift.sql \
  sql/v2/v2_06_referral_captain.sql \
  sql/v2/v2_07_freeze_safe_baseline.sql \
  sql/v2/v2_08_brand_cleanup.sql \
  sql/v2/v2_09_fix_mojibake.sql \
  sql/v2/v2_10_rbac_menu_backfill.sql \
  sql/v2/v2_11_demo_seed_repair.sql \
  sql/v2/v2_12_demo_menu_link_fix.sql; do
  echo ">>> Executing $f"
  mysql -u"${DB_USER}" -p --default-character-set=utf8mb4 "${DB_NAME}" < "$f"
done
```

### 演示账号

| 账号 | 角色 | 说明 |
| --- | --- | --- |
| `v2mallops` | 5101 V2 商城运营 | 商品/装修编辑与发布、商品专属入口 |
| `v2orderaftersale` | 5102 V2 订单售后 | 订单履约、售后退款、礼赠异常处理 |
| `v2finance` | 5103 V2 财务审核 | 支付/退款查询、提现审核、积分预算与对账 |
| `v2membermgr` | 5104 V2 会员管理 | 会员/来源/资料同步/积分人工调整/推荐/团长审核 |
| `v2sysadmin` | 5105 V2 系统管理 | 角色权限、规则中心、V2 审计日志 |
| `v2opseditor` | 5106 V2 装修编辑员 | 仅保存草稿，无发布权 |
| `v2financesettle` | 5107 V2 财务结算 | 仅提现结算打款与财务导出，无审核权 |

---

## 3. 生产环境清理演示账号与安全回滚说明

- **正式生产上线前（Wave 3）**：请禁用或删除 `v2_01_ui_ops_audit.sql` 中的 6 个验收演示账号（`system_users.id IN (5101, 5102, 5103, 5104, 5105, 5106)`），并由甲方系统管理员在后台正式分配 5 类业务岗位账号。
- **UAT-022 不可破坏历史数据回滚原则**：
  - V2 所有新增表和字段均采用**增量兼容**设计，不删改存量订单、会员、积分、佣金表原有列。
  - 若灰度期间触发回滚，可通过 `mall_v2_rule_config` 将 `frozen = 0` 或关闭对应功能入口实现软回滚，**禁止 `DROP TABLE` 销毁已产生的历史订单、积分流水、礼赠及团长审核记录**。
