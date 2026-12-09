-- ============================================================================
-- Lane F (FR-070 ~ FR-072, FR-080 ~ FR-082)
-- 普通会员单层积分推荐 + 团长申请审核/单层佣金/提现结算分离 DDL & 菜单初始化
-- 菜单 ID 号段严格限定：5600 - 5699
-- ============================================================================

-- 1. 普通会员单层推荐关系表
CREATE TABLE IF NOT EXISTS `trade_member_referral` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `referrer_user_id` bigint NOT NULL COMMENT '推荐人会员编号',
  `invitee_user_id` bigint NOT NULL COMMENT '被推荐人会员编号（唯一，保证单层且单次绑定）',
  `entry_code` varchar(64) NOT NULL DEFAULT '' COMMENT '推荐入口码',
  `status` varchar(32) NOT NULL DEFAULT 'BOUND_WAIT_FIRST_ORDER' COMMENT '状态：BOUND_WAIT_FIRST_ORDER/REWARDED/REVOKED/REJECTED',
  `first_order_id` bigint DEFAULT NULL COMMENT '达成有效首购的订单编号',
  `first_order_pay_price` int NOT NULL DEFAULT 0 COMMENT '首购订单支付金额（分）',
  `reward_point` int NOT NULL DEFAULT 0 COMMENT '已发放推荐积分',
  `reward_time` datetime DEFAULT NULL COMMENT '积分发放时间',
  `revoke_time` datetime DEFAULT NULL COMMENT '积分扣回时间',
  `rule_version` int NOT NULL DEFAULT 1 COMMENT '适用规则版本',
  `remark` varchar(512) DEFAULT '' COMMENT '备注/原因说明',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_referral_invitee_tenant` (`invitee_user_id`, `tenant_id`, `deleted`),
  KEY `idx_referral_referrer` (`referrer_user_id`, `tenant_id`),
  KEY `idx_referral_first_order` (`first_order_id`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='V2 普通会员单层积分推荐关系表';

-- 2. 普通会员推荐异常改绑审计表
CREATE TABLE IF NOT EXISTS `trade_member_referral_audit` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `referral_id` bigint NOT NULL COMMENT '推荐关系编号',
  `invitee_user_id` bigint NOT NULL COMMENT '被推荐人会员编号',
  `old_referrer_user_id` bigint DEFAULT NULL COMMENT '原推荐人会员编号',
  `new_referrer_user_id` bigint DEFAULT NULL COMMENT '新推荐人会员编号',
  `old_status` varchar(32) DEFAULT '' COMMENT '变更前状态',
  `new_status` varchar(32) DEFAULT '' COMMENT '变更后状态',
  `reason` varchar(512) NOT NULL DEFAULT '' COMMENT '改绑/调整原因',
  `operator` varchar(64) DEFAULT '' COMMENT '操作人',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_referral_audit_referral_id` (`referral_id`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='V2 普通会员推荐异常改绑审计表';

-- 3. 团长申请与身份审核表（乐观锁 version 防并发重复审核）
CREATE TABLE IF NOT EXISTS `trade_captain_apply` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `user_id` bigint NOT NULL COMMENT '申请人会员编号',
  `apply_status` varchar(32) NOT NULL DEFAULT 'PENDING' COMMENT '审核状态：PENDING/APPROVED/REJECTED/DISABLED',
  `real_name` varchar(64) NOT NULL DEFAULT '' COMMENT '真实姓名',
  `contact_info` varchar(128) NOT NULL DEFAULT '' COMMENT '联系方式',
  `apply_reason` varchar(512) DEFAULT '' COMMENT '申请说明',
  `agreement_version` varchar(32) NOT NULL DEFAULT 'V2.0' COMMENT '同意的协议版本',
  `audit_reason` varchar(512) DEFAULT '' COMMENT '审核/停用/恢复原因',
  `auditor` varchar(64) DEFAULT '' COMMENT '审核人',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `version` int NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_captain_apply_user_tenant` (`user_id`, `tenant_id`, `deleted`),
  KEY `idx_captain_apply_status` (`apply_status`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='V2 团长申请与身份审核表';

-- 4. 团长审核/停用/恢复日志表
CREATE TABLE IF NOT EXISTS `trade_captain_apply_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `apply_id` bigint NOT NULL COMMENT '团长申请编号',
  `user_id` bigint NOT NULL COMMENT '申请人会员编号',
  `before_status` varchar(32) DEFAULT '' COMMENT '变更前状态',
  `after_status` varchar(32) NOT NULL DEFAULT '' COMMENT '变更后状态',
  `reason` varchar(512) DEFAULT '' COMMENT '审核/变更原因',
  `operator` varchar(64) DEFAULT '' COMMENT '操作人',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_captain_log_apply_id` (`apply_id`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='V2 团长审核状态变更日志表';

-- 5. 扩展 trade_brokerage_withdraw 表：增加审核人与结算打款分离字段（幂等安全）
DROP PROCEDURE IF EXISTS `v2_lane_f_alter_withdraw`;
DELIMITER $$
CREATE PROCEDURE `v2_lane_f_alter_withdraw`()
BEGIN
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'trade_brokerage_withdraw' AND COLUMN_NAME = 'settle_batch_no') THEN
    ALTER TABLE `trade_brokerage_withdraw` ADD COLUMN `settle_batch_no` varchar(64) DEFAULT '' COMMENT '财务结算批次号';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'trade_brokerage_withdraw' AND COLUMN_NAME = 'settle_receipt_no') THEN
    ALTER TABLE `trade_brokerage_withdraw` ADD COLUMN `settle_receipt_no` varchar(128) DEFAULT '' COMMENT '第三方真实打款回执单号';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'trade_brokerage_withdraw' AND COLUMN_NAME = 'auditor') THEN
    ALTER TABLE `trade_brokerage_withdraw` ADD COLUMN `auditor` varchar(64) DEFAULT '' COMMENT '审核操作人';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'trade_brokerage_withdraw' AND COLUMN_NAME = 'settler') THEN
    ALTER TABLE `trade_brokerage_withdraw` ADD COLUMN `settler` varchar(64) DEFAULT '' COMMENT '结算打款操作人';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'trade_brokerage_withdraw' AND COLUMN_NAME = 'settle_time') THEN
    ALTER TABLE `trade_brokerage_withdraw` ADD COLUMN `settle_time` datetime DEFAULT NULL COMMENT '结算完成时间';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'trade_brokerage_withdraw' AND COLUMN_NAME = 'settle_fail_reason') THEN
    ALTER TABLE `trade_brokerage_withdraw` ADD COLUMN `settle_fail_reason` varchar(512) DEFAULT '' COMMENT '结算失败原因';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'trade_brokerage_withdraw' AND COLUMN_NAME = 'balance_restored') THEN
    ALTER TABLE `trade_brokerage_withdraw` ADD COLUMN `balance_restored` bit(1) NOT NULL DEFAULT b'0' COMMENT '结算失败后余额是否已恢复';
  END IF;
END$$
DELIMITER ;
CALL `v2_lane_f_alter_withdraw`();
DROP PROCEDURE IF EXISTS `v2_lane_f_alter_withdraw`;

-- 6. 菜单与权限初始化（严格使用 Lane F 号段 5600 - 5699）
SET @trade_parent_id = IFNULL(
  (SELECT id FROM system_menu WHERE (path = 'brokerage' OR name LIKE '%分销%') AND deleted = 0 ORDER BY id ASC LIMIT 1),
  0
);

-- 5600: 普通会员推荐管理
INSERT IGNORE INTO `system_menu`
  (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
  (5600, '会员积分推荐', 'trade:referral:query', 2, 10, @trade_parent_id, 'referral', 'ep:share', 'mall/trade/referral/index', 'TradeMemberReferral', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5601, '会员推荐导出', 'trade:referral:export', 3, 1, 5600, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5602, '会员推荐异常改绑', 'trade:referral:rebind', 3, 2, 5600, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5603, '会员推荐审计查询', 'trade:referral:audit-query', 3, 3, 5600, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),

  -- 5610: 团长申请审核管理
  (5610, '团长申请审核', 'trade:captain-apply:query', 2, 11, @trade_parent_id, 'captain-apply', 'ep:user-filled', 'mall/trade/brokerage/captain/index', 'TradeCaptainApply', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5611, '团长申请审核/停用', 'trade:captain-apply:audit', 3, 1, 5610, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),

  -- 5620: 提现结算打款权限与财务导出（与 trade:brokerage-withdraw:audit 严格分离）
  (5620, '佣金提现结算打款', 'trade:brokerage-withdraw:settle', 3, 10, @trade_parent_id, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5621, '佣金提现财务导出', 'trade:brokerage-withdraw:export', 3, 11, @trade_parent_id, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
