-- ============================================================================
-- Lane B (wt-trade-pay) V2 DDL & 菜单权限脚本（FR-010 ~ FR-016）
-- 菜单 ID 号段：5200 - 5299（严格遵守 dev-contracts.md）
-- 执行顺序：在 sql/v2/v2_00_base_contracts.sql 之后执行，支持幂等重跑
-- ============================================================================

-- 1. 新增支付对账异常表（FR-014：记录金额不一致、串单等异常，供后台核查与处理）
CREATE TABLE IF NOT EXISTS `trade_pay_reconcile_exception` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '异常记录编号',
  `order_id` bigint NOT NULL COMMENT '交易订单编号',
  `order_no` varchar(64) NOT NULL DEFAULT '' COMMENT '交易订单流水号',
  `pay_order_id` bigint DEFAULT NULL COMMENT '支付订单编号',
  `exception_type` varchar(64) NOT NULL COMMENT '异常类型：AMOUNT_MISMATCH / PAY_ORDER_MISMATCH',
  `order_pay_price` int NOT NULL DEFAULT 0 COMMENT '交易订单实付金额（分）',
  `actual_pay_price` int NOT NULL DEFAULT 0 COMMENT '支付渠道实收金额（分）',
  `handle_status` tinyint NOT NULL DEFAULT 0 COMMENT '处理状态：0=待处理 1=已核查处理 2=已忽略',
  `handle_remark` varchar(512) DEFAULT '' COMMENT '处理备注',
  `handler_user_id` bigint DEFAULT NULL COMMENT '处理人管理员编号',
  `handle_time` datetime DEFAULT NULL COMMENT '处理时间',
  `detail_message` varchar(1024) DEFAULT '' COMMENT '异常详情说明',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_pay_order_id` (`pay_order_id`),
  KEY `idx_handle_status_create_time` (`handle_status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='V2 交易支付对账异常表';

-- 2. 幂等扩展 trade_after_sale 表：增加退款失败原因与手工重试次数（FR-016）
SET @col_fail_reason = (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'trade_after_sale'
    AND COLUMN_NAME = 'refund_fail_reason'
);
SET @sql_add_fail_reason = IF(
  @col_fail_reason = 0,
  'ALTER TABLE `trade_after_sale` ADD COLUMN `refund_fail_reason` varchar(512) DEFAULT '''' COMMENT ''退款失败原因'' AFTER `refund_time`',
  'SELECT 1'
);
PREPARE stmt_fail_reason FROM @sql_add_fail_reason;
EXECUTE stmt_fail_reason;
DEALLOCATE PREPARE stmt_fail_reason;

SET @col_retry_count = (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'trade_after_sale'
    AND COLUMN_NAME = 'refund_retry_count'
);
SET @sql_add_retry_count = IF(
  @col_retry_count = 0,
  'ALTER TABLE `trade_after_sale` ADD COLUMN `refund_retry_count` int NOT NULL DEFAULT 0 COMMENT ''退款手工重试次数'' AFTER `refund_fail_reason`',
  'SELECT 1'
);
PREPARE stmt_retry_count FROM @sql_add_retry_count;
EXECUTE stmt_retry_count;
DEALLOCATE PREPARE stmt_retry_count;

-- 3. 写入 Lane B 菜单与按钮权限（号段 5200 - 5299）
SET @trade_parent_id = COALESCE(
  (SELECT id FROM system_menu WHERE path = 'trade' AND type = 1 AND deleted = b'0' LIMIT 1),
  (SELECT id FROM system_menu WHERE name LIKE '%交易%' AND type = 1 AND deleted = b'0' LIMIT 1),
  0
);

INSERT IGNORE INTO `system_menu`
  (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`, `deleted`)
VALUES
  (5200, '支付对账异常', 'trade:pay-reconcile:query', 2, 45, @trade_parent_id, 'pay-reconcile', 'ep:warning', 'mall/trade/order/index', 'TradePayReconcileException', 0, b'1', b'1', b'1', '1', '1', b'0'),
  (5201, '支付对账异常查询', 'trade:pay-reconcile:query', 3, 1, 5200, '', '', '', '', 0, b'1', b'1', b'1', '1', '1', b'0'),
  (5202, '支付对账异常处理', 'trade:pay-reconcile:handle', 3, 2, 5200, '', '', '', '', 0, b'1', b'1', b'1', '1', '1', b'0'),
  (5203, '售后退款失败重试', 'trade:after-sale:retry-refund', 3, 3, 5200, '', '', '', '', 0, b'1', b'1', b'1', '1', '1', b'0');
