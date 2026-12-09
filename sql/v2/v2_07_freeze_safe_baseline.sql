-- ==============================================================================
-- V2 · v2_07 安全基线迁移（评估 P0-2）
-- 目的：已部署环境中，把未经甲方书面确认的 OQ 规则从 frozen=1 恢复为 frozen=0（未冻结安全态）。
-- 说明：
--   1. v2_00 种子已同步改为 frozen=0；本脚本用于修正已存在的数据库行（INSERT IGNORE 不会覆盖旧行）。
--   2. 发放类规则（oq008 / oq012 / oq015）在 frozen=0 时运行时拦截：不抵扣、不发推荐积分、不计团长佣金。
--   3. 仅甲方签字确认后，才允许通过 PUT /admin-api/member/rule-config/freeze 冻结（留痕 remark）。
--   4. 测试/演示沙箱需冻结时，由 tools/v2/common.py（freeze_rules_for_sandbox） 自动调用上述接口，禁止直接改库冒充确认。
--   5. oq001 合规文案基线不在本次回退范围内（需法务单独确认，见 docs/v2/delivery-api-db-rbac.md）。
-- 幂等：可重复执行。
-- ==============================================================================

UPDATE `mall_v2_rule_config`
SET `frozen` = b'0',
    `remark` = CONCAT('[v2_07 安全基线] 未经甲方书面确认，恢复未冻结；原备注：', IFNULL(`remark`, ''))
WHERE `rule_key` IN (
    'oq005.source.attribution',
    'oq008.point.deduct_rate',
    'oq009.point.refund_policy',
    'oq010.point.budget_policy',
    'oq012.referral.policy',
    'oq015.captain.commission_policy'
  )
  AND `frozen` = b'1'
  AND `tenant_id` = 1
  AND `deleted` = b'0'
  AND `remark` NOT LIKE '[v2_07 安全基线]%';
