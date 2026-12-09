-- ============================================================================
-- V2 · v2_10 RBAC 菜单回填与财务结算角色（FR-090 / FR-022 / FR-051 / FR-082）
-- 背景：v2_01 先于 v2_03~v2_06 执行，按权限通配授予角色时后续泳道菜单尚不存在，
--       导致 V2 会员来源/资料、商品入口、积分规则、礼赠、推荐、团长菜单未授予任何岗位角色。
-- 处理：全部泳道脚本执行完成后，按最终菜单表回填授权；并补齐财务“审核/结算”分离角色。
-- 幂等：INSERT IGNORE + 精确 DELETE，可重复执行。
-- ============================================================================
SET NAMES utf8mb4;

-- 1. 新增财务结算角色（与 5103 财务审核职责分离：5103 只审核，5107 只结算）
INSERT IGNORE INTO `system_role`
  (`id`, `name`, `code`, `sort`, `data_scope`, `data_scope_dept_ids`, `status`, `type`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES
  (5107, 'V2 财务结算', 'mall_finance_settle', 17, 1, '', 0, 2, '仅负责团长提现结算打款与财务导出，无提现审核、积分调整和页面发布权限', '1', NOW(), '1', NOW(), b'0', 1);

INSERT IGNORE INTO `system_users`
  (`id`, `username`, `password`, `nickname`, `remark`, `dept_id`, `post_ids`, `email`, `mobile`, `sex`, `avatar`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES
  (5107, 'v2financesettle', '$2a$04$.vd8nPeLwxt6hnSzmAoAyul8BOLX7Cib6QhcxRe30rfvrIPQHH1OG', 'V2财务结算', 'V2 演示账号-财务结算（仅打款）', 103, '[]', '', '13900005107', 0, '', 0, '1', NOW(), '1', NOW(), b'0', 1);

DELETE FROM `system_user_role` WHERE `user_id` = 5107 AND `tenant_id` = 1;
INSERT IGNORE INTO `system_user_role` (`user_id`, `role_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES (5107, 5107, '1', NOW(), '1', NOW(), b'0', 1);

-- 2. 会员管理角色改走“人工调整（强制原因 + 审计）”入口，移除可绕过原因留痕的旧积分修改按钮
DELETE FROM `system_role_menu` WHERE `role_id` = 5104 AND `menu_id` = 450 AND `tenant_id` = 1;

-- 3. 回填各岗位 V2 菜单（含父级目录，保证后台菜单树可渲染）
-- 3.1 商城运营：商品专属入口/入口维护/入口效果导出
DELETE FROM `system_role_menu` WHERE `role_id` = 5101 AND `menu_id` IN (373, 5310, 5311, 5312) AND `tenant_id` = 1;
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 5101, id, '1', NOW(), '1', NOW(), b'0', 1 FROM `system_menu`
WHERE deleted = b'0' AND id IN (373, 5310, 5311, 5312);

-- 3.2 订单售后：礼赠查询与超时/异常处理
DELETE FROM `system_role_menu` WHERE `role_id` = 5102 AND `menu_id` IN (449, 266, 5500, 5501, 5502) AND `tenant_id` = 1;
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 5102, id, '1', NOW(), '1', NOW(), b'0', 1 FROM `system_menu`
WHERE deleted = b'0' AND id IN (449, 266, 5500, 5501, 5502);

-- 3.3 财务审核：积分预算/奖励规则查询/对账核查（不含提现打款与积分调整）
DELETE FROM `system_role_menu` WHERE `role_id` = 5103 AND `menu_id` IN (373, 5400, 5401, 5404, 432, 442) AND `tenant_id` = 1;
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 5103, id, '1', NOW(), '1', NOW(), b'0', 1 FROM `system_menu`
WHERE deleted = b'0' AND id IN (373, 5400, 5401, 5404, 432, 442);

-- 3.4 会员管理：来源/资料同步、商品入口查询、敏感字段/导出、积分规则与人工调整、礼赠查询、推荐与团长审核
DELETE FROM `system_role_menu` WHERE `role_id` = 5104 AND `menu_id` IN (
  373, 449, 266,
  5300, 5301, 5310, 5320, 5321,
  5400, 5401, 5403, 5404,
  5500, 5501,
  432, 5600, 5601, 5602, 5603, 5610, 5611
) AND `tenant_id` = 1;
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 5104, id, '1', NOW(), '1', NOW(), b'0', 1 FROM `system_menu`
WHERE deleted = b'0' AND id IN (
  373, 449, 266,
  5300, 5301, 5310, 5320, 5321,
  5400, 5401, 5403, 5404,
  5500, 5501,
  432, 5600, 5601, 5602, 5603, 5610, 5611
);

-- 3.5 财务结算：提现查询、结算打款、财务导出（不授予审核 444）
DELETE FROM `system_role_menu` WHERE `role_id` = 5107 AND `menu_id` IN (449, 266, 432, 440, 441, 442, 443, 5620, 5621) AND `tenant_id` = 1;
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 5107, id, '1', NOW(), '1', NOW(), b'0', 1 FROM `system_menu`
WHERE deleted = b'0' AND id IN (449, 266, 432, 440, 441, 442, 443, 5620, 5621);

-- 3.6 系统管理：保留规则中心与 V2 审计日志（原有 system 权限不变）
DELETE FROM `system_role_menu` WHERE `role_id` = 5105 AND `menu_id` IN (373, 5401) AND `tenant_id` = 1;
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 5105, id, '1', NOW(), '1', NOW(), b'0', 1 FROM `system_menu`
WHERE deleted = b'0' AND id IN (373, 5401);

-- 4. 兜底：财务审核角色不得持有结算/导出按钮（防止旧库历史绑定残留）
DELETE FROM `system_role_menu` WHERE `role_id` = 5103 AND `menu_id` IN (5620, 5621) AND `tenant_id` = 1;