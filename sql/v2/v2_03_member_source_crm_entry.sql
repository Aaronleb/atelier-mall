-- ============================================================================
-- Lane C (wt-member-crm) V2 数据库迁移与菜单权限脚本
-- 覆盖：FR-020 ~ FR-022, FR-030 ~ FR-032, FR-091 ~ FR-092
-- 菜单 ID 号段：5300 - 5399（严格遵守 dev-contracts.md）
-- ============================================================================

-- 1. 会员协议版本号与成年确认留痕表（FR-020）
CREATE TABLE IF NOT EXISTS `member_consent_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `user_id` bigint NOT NULL COMMENT '会员编号',
  `agreement_version` varchar(32) NOT NULL DEFAULT 'V2.0' COMMENT '用户协议版本号',
  `privacy_version` varchar(32) NOT NULL DEFAULT 'V2.0' COMMENT '隐私政策版本号',
  `adult_confirmed` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否确认已满18周岁',
  `consent_scene` varchar(32) NOT NULL DEFAULT 'MANUAL' COMMENT '同意场景：REGISTER/LOGIN/SMS_LOGIN/SOCIAL_LOGIN/MINI_APP/MANUAL',
  `consent_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '同意时间',
  `ip` varchar(64) DEFAULT NULL COMMENT '客户端IP',
  `terminal` tinyint DEFAULT NULL COMMENT '终端类型',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_consent_user_time` (`user_id`, `consent_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员协议与成年确认留痕表';

-- 2. 访客/会员来源访问日志表（FR-021）
CREATE TABLE IF NOT EXISTS `member_source_visit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `visitor_id` varchar(128) DEFAULT NULL COMMENT '访客匿名标识（注册前上下文追踪键）',
  `user_id` bigint DEFAULT NULL COMMENT '会员编号（注册后补关联）',
  `source_id` bigint DEFAULT NULL COMMENT '识别到的来源编号',
  `source_code` varchar(64) DEFAULT NULL COMMENT '原始来源编码',
  `entry_type` varchar(32) NOT NULL DEFAULT 'GENERAL' COMMENT '入口类型：HOME/SHARE/ACTIVITY/QRCODE/PRODUCT_ENTRY/GENERAL',
  `spu_id` bigint DEFAULT NULL COMMENT '商品 SPU 编号',
  `recognize_status` varchar(32) NOT NULL COMMENT '识别状态：RECOGNIZED/UNKNOWN_MISSING/UNKNOWN_INVALID/UNKNOWN_DISABLED',
  `unknown_reason` varchar(255) DEFAULT NULL COMMENT '无法识别原因说明',
  `bind_status` tinyint NOT NULL DEFAULT 0 COMMENT '关联状态：0 未关联 1 已关联 2 关联异常',
  `visit_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '访问时间',
  `ip` varchar(64) DEFAULT NULL COMMENT '客户端IP',
  `terminal` tinyint DEFAULT NULL COMMENT '终端类型',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_visit_visitor` (`visitor_id`, `user_id`),
  KEY `idx_visit_user_time` (`user_id`, `visit_time`),
  KEY `idx_visit_source_code` (`source_code`, `recognize_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='访客与会员来源访问日志表';

-- 3. 升级 member_user 表：新增首次/最近来源与无法识别原因列（幂等）
DROP PROCEDURE IF EXISTS `sp_v2_lane_c_alter_tables`;
DELIMITER $$
CREATE PROCEDURE `sp_v2_lane_c_alter_tables`()
BEGIN
  -- member_user 新增列
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user' AND COLUMN_NAME = 'first_source_code') THEN
    ALTER TABLE `member_user` ADD COLUMN `first_source_code` varchar(64) DEFAULT NULL COMMENT '首次来源编码（永不覆盖）';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user' AND COLUMN_NAME = 'last_source_id') THEN
    ALTER TABLE `member_user` ADD COLUMN `last_source_id` bigint DEFAULT NULL COMMENT '最近一次有效来源编号';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user' AND COLUMN_NAME = 'last_source_code') THEN
    ALTER TABLE `member_user` ADD COLUMN `last_source_code` varchar(64) DEFAULT NULL COMMENT '最近一次有效来源编码';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user' AND COLUMN_NAME = 'last_source_time') THEN
    ALTER TABLE `member_user` ADD COLUMN `last_source_time` datetime DEFAULT NULL COMMENT '最近一次有效来源更新时间';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user' AND COLUMN_NAME = 'source_unknown_reason') THEN
    ALTER TABLE `member_user` ADD COLUMN `source_unknown_reason` varchar(64) DEFAULT NULL COMMENT '无法识别来源原因（不伪造自然流量）';
  END IF;

  -- member_profile_question 新增列（FR-030 / FR-031）
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_profile_question' AND COLUMN_NAME = 'purpose') THEN
    ALTER TABLE `member_profile_question` ADD COLUMN `purpose` varchar(255) DEFAULT NULL COMMENT '用途说明';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_profile_question' AND COLUMN_NAME = 'collect_entry') THEN
    ALTER TABLE `member_profile_question` ADD COLUMN `collect_entry` varchar(64) NOT NULL DEFAULT 'PROFILE_PAGE' COMMENT '采集入口';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_profile_question' AND COLUMN_NAME = 'required') THEN
    ALTER TABLE `member_profile_question` ADD COLUMN `required` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否必填（默认否）';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_profile_question' AND COLUMN_NAME = 'allow_third_party_sync') THEN
    ALTER TABLE `member_profile_question` ADD COLUMN `allow_third_party_sync` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否允许同步第三方';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_profile_question' AND COLUMN_NAME = 'third_party_field_key') THEN
    ALTER TABLE `member_profile_question` ADD COLUMN `third_party_field_key` varchar(64) DEFAULT NULL COMMENT '第三方目标字段映射键';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_profile_question' AND COLUMN_NAME = 'field_version') THEN
    ALTER TABLE `member_profile_question` ADD COLUMN `field_version` int NOT NULL DEFAULT 1 COMMENT '字段版本号';
  END IF;
END $$
DELIMITER ;
CALL `sp_v2_lane_c_alter_tables`();
DROP PROCEDURE IF EXISTS `sp_v2_lane_c_alter_tables`;

-- 4. 第三方资料同步日志表（FR-032）
CREATE TABLE IF NOT EXISTS `member_third_party_sync_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `user_id` bigint NOT NULL COMMENT '会员编号',
  `masked_user_key` varchar(128) NOT NULL COMMENT '会员脱敏标识',
  `biz_event` varchar(64) NOT NULL DEFAULT 'PROFILE_SAVED' COMMENT '业务事件',
  `field_version` int NOT NULL DEFAULT 1 COMMENT '字段版本号',
  `payload_summary` varchar(1024) DEFAULT NULL COMMENT '同步字段摘要JSON（不含敏感明文）',
  `sync_status` varchar(32) NOT NULL COMMENT '同步状态：PENDING/SUCCESS/RETRYABLE_FAILED/NON_RETRYABLE_FAILED/EXTERNAL_NOT_CONFIGURED',
  `retryable` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否可重试',
  `retry_count` int NOT NULL DEFAULT 0 COMMENT '已重试次数',
  `error_code` varchar(64) DEFAULT NULL COMMENT '错误码',
  `error_msg` varchar(512) DEFAULT NULL COMMENT '异常原因说明',
  `external_id` varchar(128) DEFAULT NULL COMMENT '第三方外部记录ID',
  `idempotent_key` varchar(128) DEFAULT NULL COMMENT '幂等键',
  `last_sync_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最近同步时间',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_sync_user_status` (`user_id`, `sync_status`),
  KEY `idx_sync_idempotent` (`idempotent_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='第三方CRM/标签平台资料同步日志表';

-- 5. 商品专属链接/二维码推广入口表（FR-091）
CREATE TABLE IF NOT EXISTS `mall_product_entry` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `name` varchar(128) NOT NULL COMMENT '入口名称',
  `channel_code` varchar(64) NOT NULL COMMENT '唯一渠道码',
  `spu_id` bigint NOT NULL COMMENT '当前目标商品 SPU 编号',
  `spu_name` varchar(255) DEFAULT NULL COMMENT '目标商品名称快照',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0 启用 1 停用',
  `start_time` datetime DEFAULT NULL COMMENT '有效期开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '有效期结束时间',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注说明',
  `change_history_json` text COMMENT '目标商品变更历史 JSON',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_entry_code` (`channel_code`, `tenant_id`, `deleted`),
  KEY `idx_product_entry_spu` (`spu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品专属链接与二维码推广入口表';

-- 6. 商品专属入口事件事实表（FR-091 / FR-092）
CREATE TABLE IF NOT EXISTS `mall_product_entry_event` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `entry_id` bigint NOT NULL COMMENT '专属入口编号',
  `channel_code` varchar(64) NOT NULL COMMENT '渠道码快照',
  `spu_id` bigint NOT NULL COMMENT '事件发生时的目标商品 SPU 编号（历史不可覆盖）',
  `event_type` varchar(32) NOT NULL COMMENT '事件类型：VISIT/REGISTER/ORDER_PAID',
  `visitor_id` varchar(128) DEFAULT NULL COMMENT '访客匿名标识',
  `user_id` bigint DEFAULT NULL COMMENT '会员编号',
  `order_id` bigint DEFAULT NULL COMMENT '关联订单编号',
  `pay_price` int NOT NULL DEFAULT 0 COMMENT '实付金额（分）',
  `recognize_status` varchar(32) NOT NULL DEFAULT 'VALID' COMMENT '识别状态：VALID/DISABLED/EXPIRED/SPU_OFF_SHELF',
  `event_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '事件发生时间',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_pe_event_entry_time` (`entry_id`, `event_time`),
  KEY `idx_pe_event_code_spu` (`channel_code`, `spu_id`),
  KEY `idx_pe_event_visitor` (`visitor_id`, `event_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品专属入口访问与转化事实表';

-- 7. 会员数据导出与敏感操作审计日志表（FR-022 / FR-092）
CREATE TABLE IF NOT EXISTS `member_data_audit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `action_type` varchar(64) NOT NULL COMMENT '审计动作：MEMBER_EXPORT/PRODUCT_ENTRY_STATS_EXPORT/MEMBER_STATUS_CHANGE',
  `operator_id` bigint DEFAULT NULL COMMENT '操作人编号',
  `query_params_json` text COMMENT '筛选条件JSON',
  `field_scope` varchar(64) DEFAULT NULL COMMENT '导出字段范围（MASKED/FULL/STATS）',
  `record_count` int NOT NULL DEFAULT 0 COMMENT '导出或影响记录数',
  `result_status` varchar(32) NOT NULL DEFAULT 'SUCCESS' COMMENT '结果：SUCCESS/FAILED',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `operate_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_audit_action_time` (`action_type`, `operate_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员数据导出与敏感操作审计日志表';

-- 8. 后台菜单与按钮权限（严格使用 5300 - 5399 号段，挂载在会员中心 parent_id = 373）
INSERT IGNORE INTO `system_menu`
  (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
  (5300, '第三方资料同步', 'member:third-party-sync:query', 2, 12, 373, 'third-party-sync', 'ep:connection', 'member/thirdPartySync/index', 'MemberThirdPartySync', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5301, '重试与补同步', 'member:third-party-sync:retry', 3, 1, 5300, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5310, '商品专属入口', 'member:product-entry:query', 2, 13, 373, 'product-entry', 'ep:link', 'member/productEntry/index', 'MemberProductEntry', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5311, '商品入口维护', 'member:product-entry:update', 3, 1, 5310, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5312, '入口效果导出', 'member:product-entry:export', 3, 2, 5310, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5320, '会员敏感信息查看', 'member:user:view-sensitive', 3, 10, 373, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5321, '会员列表导出', 'member:user:export', 3, 11, 373, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
