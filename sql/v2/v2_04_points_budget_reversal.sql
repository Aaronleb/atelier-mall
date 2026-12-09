-- ============================================================================
-- Lane D（积分体系、预算审计与退款冲正）DDL & 菜单脚本
-- 覆盖：FR-040 ~ FR-042, FR-050 ~ FR-052
-- 菜单 ID 号段：5400 - 5499
-- 执行顺序：在 sql/v2/v2_00_base_contracts.sql 之后执行，支持幂等重跑
-- ============================================================================

-- 1. 为 member_point_record 增加幂等键列 idempotent_key 及唯一索引（幂等兼容 MySQL 8）
DROP PROCEDURE IF EXISTS `sp_v2_lane_d_alter_point_record`;
DELIMITER $$
CREATE PROCEDURE `sp_v2_lane_d_alter_point_record`()
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'member_point_record'
      AND COLUMN_NAME = 'idempotent_key'
  ) THEN
    ALTER TABLE `member_point_record`
      ADD COLUMN `idempotent_key` varchar(128) DEFAULT NULL COMMENT '幂等键（同一业务事件只发/扣一次积分）' AFTER `total_point`;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'member_point_record'
      AND INDEX_NAME = 'uk_point_idempotent_key'
  ) THEN
    ALTER TABLE `member_point_record`
      ADD UNIQUE KEY `uk_point_idempotent_key` (`idempotent_key`, `tenant_id`, `deleted`);
  END IF;
END$$
DELIMITER ;
CALL `sp_v2_lane_d_alter_point_record`();
DROP PROCEDURE IF EXISTS `sp_v2_lane_d_alter_point_record`;

-- 2. 积分奖励规则表（FR-040）
CREATE TABLE IF NOT EXISTS `member_point_reward_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '规则编号',
  `scene_code` varchar(64) NOT NULL COMMENT '场景代码（租户内唯一）',
  `scene_name` varchar(128) NOT NULL COMMENT '场景展示名称',
  `reward_point` int NOT NULL DEFAULT 0 COMMENT '奖励积分数量',
  `per_user_limit` int NOT NULL DEFAULT 1 COMMENT '每人限次（0表示不限）',
  `stackable` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否允许跨场景叠加',
  `effective_start_time` datetime DEFAULT NULL COMMENT '生效开始时间',
  `effective_end_time` datetime DEFAULT NULL COMMENT '生效结束时间',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0启用 1停用',
  `version` int NOT NULL DEFAULT 1 COMMENT '版本号',
  `change_audit_remark` varchar(512) DEFAULT '' COMMENT '变更审计说明',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_point_reward_scene` (`scene_code`, `tenant_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员积分奖励规则表';

-- 3. 积分周期预算表（FR-051）
CREATE TABLE IF NOT EXISTS `member_point_budget` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '预算编号',
  `budget_name` varchar(128) NOT NULL COMMENT '预算名称',
  `period_type` varchar(32) NOT NULL DEFAULT 'MONTHLY' COMMENT '统计周期：MONTHLY/QUARTERLY/YEARLY/CUSTOM',
  `period_key` varchar(32) NOT NULL COMMENT '周期标识，如 2026-12',
  `start_time` datetime NOT NULL COMMENT '周期开始时间',
  `end_time` datetime NOT NULL COMMENT '周期结束时间',
  `total_budget` int NOT NULL DEFAULT 0 COMMENT '周期总额度（积分）',
  `used_budget` int NOT NULL DEFAULT 0 COMMENT '已用额度（积分）',
  `warn_threshold_percent` int NOT NULL DEFAULT 80 COMMENT '预警阈值百分比',
  `exceed_policy` varchar(32) NOT NULL DEFAULT 'WARN_AND_RECORD' COMMENT '超预算策略：WARN_AND_RECORD/BLOCK',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0启用 1停用',
  `warn_triggered` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否已触发预警',
  `exceed_count` int NOT NULL DEFAULT 0 COMMENT '触发超预算次数',
  `last_warn_time` datetime DEFAULT NULL COMMENT '最近预警时间',
  `remark` varchar(512) DEFAULT '' COMMENT '备注说明',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_budget_period_status` (`period_key`, `status`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员积分周期预算表';

-- 4. 积分人工调整审计日志表（FR-051，仅追加不修改）
CREATE TABLE IF NOT EXISTS `member_point_manual_adjust_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志编号',
  `user_id` bigint NOT NULL COMMENT '会员编号',
  `adjust_point` int NOT NULL COMMENT '变动积分值（正数增加，负数扣减）',
  `before_point` int NOT NULL DEFAULT 0 COMMENT '调整前余额',
  `after_point` int NOT NULL DEFAULT 0 COMMENT '调整后余额',
  `reason` varchar(512) NOT NULL COMMENT '调整原因（必填）',
  `voucher_desc` varchar(512) DEFAULT '' COMMENT '凭证说明/工单号',
  `operator_id` bigint DEFAULT NULL COMMENT '操作人编号',
  `operator_name` varchar(64) DEFAULT '' COMMENT '操作人名称',
  `point_record_id` bigint DEFAULT NULL COMMENT '关联积分流水编号',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1成功 0失败',
  `fail_reason` varchar(255) DEFAULT '' COMMENT '失败原因',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_manual_adjust_user` (`user_id`, `create_time`),
  KEY `idx_manual_adjust_operator` (`operator_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员积分人工调整审计日志表';

-- 5. 退款扣回积分不足差额台账表（FR-052）
CREATE TABLE IF NOT EXISTS `member_point_deficit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '差额编号',
  `user_id` bigint NOT NULL COMMENT '会员编号',
  `order_id` bigint DEFAULT NULL COMMENT '关联订单编号',
  `after_sale_id` bigint DEFAULT NULL COMMENT '关联售后单编号',
  `biz_type` int NOT NULL COMMENT '业务类型',
  `idempotent_key` varchar(128) NOT NULL COMMENT '幂等键',
  `expected_deduct_point` int NOT NULL DEFAULT 0 COMMENT '应扣回积分',
  `actual_deduct_point` int NOT NULL DEFAULT 0 COMMENT '实际扣回积分',
  `deficit_point` int NOT NULL DEFAULT 0 COMMENT '待补扣差额积分',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0待补扣 1已补扣 2已核销',
  `remark` varchar(512) DEFAULT '' COMMENT '说明',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_deficit_idempotent` (`idempotent_key`, `tenant_id`, `deleted`),
  KEY `idx_deficit_user_status` (`user_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='退款扣回积分不足差额台账表';

-- 6. 默认种子数据（幂等写入）
INSERT IGNORE INTO `member_point_reward_rule`
  (`scene_code`, `scene_name`, `reward_point`, `per_user_limit`, `stackable`, `status`, `version`, `change_audit_remark`, `tenant_id`)
VALUES
  ('TASK_PROFILE_COMPLETE', '完善会员档案奖励', 20, 1, b'0', 0, 1, 'V2 初始化默认场景规则', 1),
  ('TASK_FIRST_TASTE_NOTE', '首次品鉴笔记奖励', 30, 1, b'1', 0, 1, 'V2 初始化默认场景规则', 1);

INSERT INTO `member_point_budget`
  (`budget_name`, `period_type`, `period_key`, `start_time`, `end_time`, `total_budget`, `used_budget`, `warn_threshold_percent`, `exceed_policy`, `status`, `warn_triggered`, `exceed_count`, `remark`, `tenant_id`)
SELECT '2026年12月默认积分预算', 'MONTHLY', '2026-12', '2026-12-01 00:00:00', '2026-12-31 23:59:59', 100000, 0, 80, 'WARN_AND_RECORD', 0, b'0', 0, 'V2 初始化默认月度预算', 1
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM `member_point_budget` WHERE `period_key` = '2026-12' AND `tenant_id` = 1 AND `deleted` = b'0'
);

-- 7. 菜单与权限（严格使用 Lane D 菜单 ID 号段 5400 - 5499，挂在会员中心 parent_id = 373）
INSERT IGNORE INTO `system_menu`
  (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
  (5400, '积分预算管理', 'member:point-budget:manage', 2, 21, 373, 'point/budget', 'ep:coin', 'member/point/budget/index', 'MemberPointBudget', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5401, '积分奖励规则', 'member:point-rule:query', 2, 22, 373, 'point/reward-rule', 'ep:present', 'member/point/reward-rule/index', 'MemberPointRewardRule', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5402, '奖励规则维护', 'member:point-rule:manage', 3, 1, 5401, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5403, '积分人工调整', 'member:point:manual-adjust', 3, 2, 5400, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5404, '积分对账核查', 'member:point:reconcile', 3, 3, 5400, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
