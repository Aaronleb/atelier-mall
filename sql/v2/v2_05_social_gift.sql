-- ============================================================================
-- Lane E (社交送礼 V2 · FR-060 ~ FR-063) DDL 与菜单权限脚本
-- 执行顺序：在 sql/v2/v2_00_base_contracts.sql 之后执行
-- 菜单 ID 号段：5500 - 5599（严格遵守 dev-contracts.md）
-- ============================================================================

CREATE TABLE IF NOT EXISTS `trade_gift_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `order_id` bigint NOT NULL COMMENT '关联交易订单编号（单笔唯一绑定）',
  `order_no` varchar(64) NOT NULL DEFAULT '' COMMENT '交易订单流水号',
  `gift_token` varchar(64) NOT NULL COMMENT '分享唯一领取令牌',
  `payer_user_id` bigint NOT NULL COMMENT '付款会员编号（送礼人）',
  `receiver_user_id` bigint DEFAULT NULL COMMENT '收礼会员编号（收礼人，与付款人显式隔离）',
  `gift_status` varchar(32) NOT NULL DEFAULT 'UNPAID' COMMENT '礼物状态：UNPAID/UNCLAIMED/CLAIMED/EXPIRED/CANCELED/REFUNDED',
  `gift_message` varchar(255) DEFAULT '' COMMENT '送礼祝福语',
  `expire_time` datetime DEFAULT NULL COMMENT '领取有效期截止时间',
  `claim_time` datetime DEFAULT NULL COMMENT '实际领取时间',
  `receiver_name` varchar(64) DEFAULT '' COMMENT '收礼人收货姓名',
  `receiver_mobile` varchar(32) DEFAULT '' COMMENT '收礼人收货手机号',
  `receiver_area_id` int DEFAULT NULL COMMENT '收礼人收货地区编号',
  `receiver_detail_address` varchar(255) DEFAULT '' COMMENT '收礼人详细地址',
  `point_grant_status` varchar(32) NOT NULL DEFAULT 'NONE' COMMENT '礼赠积分状态：NONE/PENDING_CONFIRM/GRANTED/REVERSED',
  `point_owner` varchar(32) NOT NULL DEFAULT 'PENDING_CONFIRM' COMMENT '礼赠积分归属：PAYER/RECEIVER/BOTH/PENDING_CONFIRM',
  `point_amount` int NOT NULL DEFAULT 0 COMMENT '礼赠积分规则总额',
  `point_payer_granted` int NOT NULL DEFAULT 0 COMMENT '已发放给送礼人的积分',
  `point_receiver_granted` int NOT NULL DEFAULT 0 COMMENT '已发放给收礼人的积分',
  `version` int NOT NULL DEFAULT 0 COMMENT '乐观锁版本号（防领取与超时并发冲突）',
  `remark` varchar(512) DEFAULT '' COMMENT '异常/处理备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_gift_order_id` (`order_id`, `deleted`),
  UNIQUE KEY `uk_gift_token` (`gift_token`, `deleted`),
  KEY `idx_gift_payer` (`payer_user_id`, `gift_status`),
  KEY `idx_gift_receiver` (`receiver_user_id`, `gift_status`),
  KEY `idx_gift_status_expire` (`gift_status`, `expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='V2 社交送礼记录表（付款人与收礼人显式隔离）';

CREATE TABLE IF NOT EXISTS `trade_gift_audit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `gift_record_id` bigint NOT NULL COMMENT '礼赠记录编号',
  `order_id` bigint NOT NULL COMMENT '交易订单编号',
  `action_type` varchar(32) NOT NULL COMMENT '动作类型：CLAIM/TIMEOUT/MANUAL_TIMEOUT/MANUAL_CANCEL/REFUND/POINT_GRANT/POINT_REVERSE/POINT_PENDING',
  `operator_id` bigint DEFAULT NULL COMMENT '操作人编号',
  `operator_type` varchar(32) NOT NULL DEFAULT 'SYSTEM' COMMENT '操作人类型：SYSTEM/MEMBER/ADMIN',
  `before_status` varchar(32) DEFAULT '' COMMENT '变更前状态',
  `after_status` varchar(32) DEFAULT '' COMMENT '变更后状态',
  `reason` varchar(512) DEFAULT '' COMMENT '操作原因与说明',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_gift_audit_order` (`order_id`),
  KEY `idx_gift_audit_record` (`gift_record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='V2 社交送礼操作与异常审计日志';

-- ============================================================================
-- 后台菜单配置（订单中心 parent_id = 266，菜单 ID 独占号段 5500 - 5599）
-- ============================================================================
INSERT IGNORE INTO `system_menu`
  (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
  (5500, '礼赠管理', 'trade:gift:query', 2, 6, 266, 'gift', 'ep:present', 'mall/trade/gift/index', 'TradeGift', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5501, '礼赠查询', 'trade:gift:query', 3, 1, 5500, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5502, '礼赠超时与异常处理', 'trade:gift:update', 3, 2, 5500, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
