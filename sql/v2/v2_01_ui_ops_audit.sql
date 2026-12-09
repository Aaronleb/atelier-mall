-- ============================================================================
-- Lane A（wt-ui-ops）V2 DDL & RBAC 矩阵初始化脚本（幂等可重复执行）
-- 覆盖：FR-004（DIY 草稿/发布隔离与审计）、FR-090（5 类岗位权限矩阵与越权审计）
-- 菜单 ID 严格限定在 5100 - 5199 号段
-- 执行顺序：在 sql/v2/v2_00_base_contracts.sql 之后执行
-- ============================================================================

-- 1. 幂等扩展 promotion_diy_page：增加草稿隔离字段与发布元信息
SET @col_draft = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'promotion_diy_page' AND COLUMN_NAME = 'draft_property');
SET @sql_draft = IF(@col_draft = 0,
  'ALTER TABLE `promotion_diy_page` ADD COLUMN `draft_property` longtext NULL COMMENT ''V2 草稿页面属性 JSON（未发布变更不覆盖线上 property）'' AFTER `property`',
  'SELECT 1');
PREPARE stmt FROM @sql_draft; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_ver = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'promotion_diy_page' AND COLUMN_NAME = 'published_version');
SET @sql_ver = IF(@col_ver = 0,
  'ALTER TABLE `promotion_diy_page` ADD COLUMN `published_version` int NOT NULL DEFAULT 0 COMMENT ''当前线上已发布版本号'' AFTER `draft_property`',
  'SELECT 1');
PREPARE stmt FROM @sql_ver; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_pub_time = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'promotion_diy_page' AND COLUMN_NAME = 'last_publish_time');
SET @sql_pub_time = IF(@col_pub_time = 0,
  'ALTER TABLE `promotion_diy_page` ADD COLUMN `last_publish_time` datetime NULL COMMENT ''最近发布成功时间'' AFTER `published_version`',
  'SELECT 1');
PREPARE stmt FROM @sql_pub_time; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_pub_user = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'promotion_diy_page' AND COLUMN_NAME = 'last_publisher');
SET @sql_pub_user = IF(@col_pub_user = 0,
  'ALTER TABLE `promotion_diy_page` ADD COLUMN `last_publisher` varchar(64) DEFAULT '''' COMMENT ''最近发布操作人'' AFTER `last_publish_time`',
  'SELECT 1');
PREPARE stmt FROM @sql_pub_user; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2. 新增 DIY 页面草稿保存与发布审计表（FR-004）
CREATE TABLE IF NOT EXISTS `promotion_diy_publish_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `page_id` bigint NOT NULL COMMENT '装修页面编号',
  `page_name` varchar(255) NOT NULL DEFAULT '' COMMENT '装修页面名称',
  `template_id` bigint DEFAULT NULL COMMENT '装修模板编号',
  `action_type` varchar(32) NOT NULL COMMENT '动作类型：DRAFT_SAVE / PUBLISH',
  `operator_id` bigint DEFAULT NULL COMMENT '操作人编号',
  `operator_name` varchar(64) NOT NULL DEFAULT '' COMMENT '操作人名称',
  `before_summary` varchar(512) NOT NULL DEFAULT '' COMMENT '变更前摘要',
  `after_summary` varchar(512) NOT NULL DEFAULT '' COMMENT '变更后摘要',
  `target_check_passed` bit(1) NOT NULL DEFAULT b'1' COMMENT '发布前目标校验是否通过',
  `target_check_detail` varchar(1024) NOT NULL DEFAULT '' COMMENT '目标校验明细',
  `publish_status` varchar(32) NOT NULL COMMENT '发布状态：SUCCESS / FAILED',
  `fail_reason` varchar(512) NOT NULL DEFAULT '' COMMENT '失败原因',
  `published_version` int NOT NULL DEFAULT 0 COMMENT '当前线上版本号',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_page_id_create_time` (`page_id`, `create_time`),
  KEY `idx_action_status` (`action_type`, `publish_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='V2 装修页面草稿与发布审计日志';

-- 3. 新增 V2 运营关键操作与越权访问审计表（FR-090，只增不删）
CREATE TABLE IF NOT EXISTS `mall_v2_audit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `event_type` varchar(64) NOT NULL COMMENT '事件类型：ACCESS_DENIED / CRITICAL_OP',
  `user_id` bigint DEFAULT NULL COMMENT '用户编号',
  `username` varchar(64) NOT NULL DEFAULT '' COMMENT '用户名',
  `role_codes` varchar(256) NOT NULL DEFAULT '' COMMENT '角色编码（逗号分隔）',
  `request_method` varchar(16) NOT NULL DEFAULT '' COMMENT 'HTTP 请求方法',
  `request_url` varchar(512) NOT NULL DEFAULT '' COMMENT '请求路径',
  `target_resource` varchar(256) NOT NULL DEFAULT '' COMMENT '目标资源',
  `before_summary` varchar(512) NOT NULL DEFAULT '' COMMENT '变更前摘要',
  `after_summary` varchar(512) NOT NULL DEFAULT '' COMMENT '变更后摘要',
  `result_status` varchar(32) NOT NULL COMMENT '结果状态：DENIED / SUCCESS / FAILED',
  `reason` varchar(512) NOT NULL DEFAULT '' COMMENT '原因或拦截说明',
  `client_ip` varchar(64) NOT NULL DEFAULT '' COMMENT '客户端 IP',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_event_user_time` (`event_type`, `user_id`, `create_time`),
  KEY `idx_result_status` (`result_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='V2 运营关键操作与越权访问审计日志';

-- 4. 菜单权限初始化（ID 严格位于 Lane A 独占号段 5100 - 5199）
INSERT IGNORE INTO `system_menu`
  (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
  (5101, '装修页面发布', 'promotion:diy-page:publish', 3, 10, 524, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5102, '装修发布记录查询', 'promotion:diy-page:publish-log:query', 3, 11, 524, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
  (5110, 'V2 越权与运营审计', 'system:v2-audit-log:query', 2, 95, 1, 'v2-audit-log', 'ep:document-checked', 'system/v2audit/index', 'SystemV2AuditLog', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 5. 幂等初始化 5 类标准 V2 岗位角色 + 1 类装修仅编辑演示角色（职责分离 · FR-090）
INSERT IGNORE INTO `system_role`
  (`id`, `name`, `code`, `sort`, `data_scope`, `data_scope_dept_ids`, `status`, `type`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES
  (5101, 'V2 商城运营', 'mall_ops', 11, 1, '', 0, 2, '负责商品/营销/装修编辑与发布，无提现审核与积分人工调整权限', '1', NOW(), '1', NOW(), b'0', 1),
  (5102, 'V2 订单售后', 'mall_order_aftersale', 12, 1, '', 0, 2, '负责订单履约与售后退款，严禁访问积分人工调整、提现审核与页面发布', '1', NOW(), '1', NOW(), b'0', 1),
  (5103, 'V2 财务审核', 'mall_finance', 13, 1, '', 0, 2, '负责支付对账与团长提现审核，无装修发布与积分人工调整权限', '1', NOW(), '1', NOW(), b'0', 1),
  (5104, 'V2 会员管理', 'mall_member_mgr', 14, 1, '', 0, 2, '负责会员资料、来源标签与积分管理，无提现审核与装修发布权限', '1', NOW(), '1', NOW(), b'0', 1),
  (5105, 'V2 系统管理', 'mall_sys_admin', 15, 1, '', 0, 2, '负责角色权限、规则中心与 V2 审计日志查询', '1', NOW(), '1', NOW(), b'0', 1),
  (5106, 'V2 装修编辑员（无发布权）', 'mall_ops_editor', 16, 1, '', 0, 2, '仅允许编辑保存装修草稿，无 promotion:diy-page:publish 权限（FR-004 权限分离）', '1', NOW(), '1', NOW(), b'0', 1);

-- 6. 按最小权限原则绑定角色与菜单（职责分离，先清理该角色旧绑定确保幂等）
DELETE FROM `system_role_menu` WHERE `role_id` IN (5101, 5102, 5103, 5104, 5105, 5106) AND `tenant_id` = 1;

-- 6.1 mall_ops（5101）：商品、装修查询/创建/编辑/发布、营销查询
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 5101, id, '1', NOW(), '1', NOW(), b'0', 1
FROM `system_menu`
WHERE deleted = b'0' AND (
  id IN (5101, 5102)
  OR permission LIKE 'promotion:diy-page:%'
  OR permission LIKE 'promotion:diy-template:%'
  OR permission LIKE 'product:spu:%'
  OR permission LIKE 'product:category:%'
  OR permission LIKE 'promotion:banner:%'
);

-- 6.2 mall_order_aftersale（5102）：仅订单与售后，严禁积分调整、提现审核、DIY 发布
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 5102, id, '1', NOW(), '1', NOW(), b'0', 1
FROM `system_menu`
WHERE deleted = b'0' AND (
  permission LIKE 'trade:order:%'
  OR permission LIKE 'trade:after-sale:%'
);

-- 6.3 mall_finance（5103）：支付订单、退款、团长提现审核
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 5103, id, '1', NOW(), '1', NOW(), b'0', 1
FROM `system_menu`
WHERE deleted = b'0' AND (
  permission LIKE 'pay:order:%'
  OR permission LIKE 'pay:refund:%'
  OR permission IN ('trade:brokerage-withdraw:query', 'trade:brokerage-withdraw:audit', 'trade:brokerage-record:query')
);

-- 6.4 mall_member_mgr（5104）：会员、标签、积分
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 5104, id, '1', NOW(), '1', NOW(), b'0', 1
FROM `system_menu`
WHERE deleted = b'0' AND (
  (permission LIKE 'member:user:%' AND permission <> 'member:user:update-point')
  OR permission LIKE 'member:tag:%'
  OR permission LIKE 'member:level:%'
  OR permission LIKE 'point:%'
  OR permission LIKE 'member:point:%'
);

-- 6.5 mall_sys_admin（5105）：系统角色/用户/菜单、V2 审计日志、规则配置
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 5105, id, '1', NOW(), '1', NOW(), b'0', 1
FROM `system_menu`
WHERE deleted = b'0' AND (
  id = 5110
  OR permission LIKE 'system:user:%'
  OR permission LIKE 'system:role:%'
  OR permission LIKE 'system:menu:%'
  OR permission LIKE 'system:operate-log:query'
  OR permission LIKE 'member:rule-config:%'
);

-- 6.6 mall_ops_editor（5106）：仅装修查询/创建/更新草稿，严禁 5101 发布权限
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 5106, id, '1', NOW(), '1', NOW(), b'0', 1
FROM `system_menu`
WHERE deleted = b'0' AND (
  id = 5102
  OR permission IN ('promotion:diy-page:query', 'promotion:diy-page:create', 'promotion:diy-page:update')
);

-- 7. 幂等初始化 6 个 V2 演示账号（默认密码均为 admin123）
INSERT IGNORE INTO `system_users`
  (`id`, `username`, `password`, `nickname`, `remark`, `dept_id`, `post_ids`, `email`, `mobile`, `sex`, `avatar`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES
  (5101, 'v2mallops', '$2a$04$.vd8nPeLwxt6hnSzmAoAyul8BOLX7Cib6QhcxRe30rfvrIPQHH1OG', 'V2商城运营', 'V2 演示账号-商城运营', 103, '[]', '', '13900005101', 0, '', 0, '1', NOW(), '1', NOW(), b'0', 1),
  (5102, 'v2orderaftersale', '$2a$04$.vd8nPeLwxt6hnSzmAoAyul8BOLX7Cib6QhcxRe30rfvrIPQHH1OG', 'V2订单售后', 'V2 演示账号-订单售后', 103, '[]', '', '13900005102', 0, '', 0, '1', NOW(), '1', NOW(), b'0', 1),
  (5103, 'v2finance', '$2a$04$.vd8nPeLwxt6hnSzmAoAyul8BOLX7Cib6QhcxRe30rfvrIPQHH1OG', 'V2财务审核', 'V2 演示账号-财务审核', 103, '[]', '', '13900005103', 0, '', 0, '1', NOW(), '1', NOW(), b'0', 1),
  (5104, 'v2membermgr', '$2a$04$.vd8nPeLwxt6hnSzmAoAyul8BOLX7Cib6QhcxRe30rfvrIPQHH1OG', 'V2会员管理', 'V2 演示账号-会员管理', 103, '[]', '', '13900005104', 0, '', 0, '1', NOW(), '1', NOW(), b'0', 1),
  (5105, 'v2sysadmin', '$2a$04$.vd8nPeLwxt6hnSzmAoAyul8BOLX7Cib6QhcxRe30rfvrIPQHH1OG', 'V2系统管理', 'V2 演示账号-系统管理', 103, '[]', '', '13900005105', 0, '', 0, '1', NOW(), '1', NOW(), b'0', 1),
  (5106, 'v2opseditor', '$2a$04$.vd8nPeLwxt6hnSzmAoAyul8BOLX7Cib6QhcxRe30rfvrIPQHH1OG', 'V2装修编辑员', 'V2 演示账号-仅编辑无发布权', 103, '[]', '', '13900005106', 0, '', 0, '1', NOW(), '1', NOW(), b'0', 1);

-- 8. 绑定演示账号与角色
DELETE FROM `system_user_role` WHERE `user_id` IN (5101, 5102, 5103, 5104, 5105, 5106) AND `tenant_id` = 1;
INSERT IGNORE INTO `system_user_role` (`user_id`, `role_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES
  (5101, 5101, '1', NOW(), '1', NOW(), b'0', 1),
  (5102, 5102, '1', NOW(), '1', NOW(), b'0', 1),
  (5103, 5103, '1', NOW(), '1', NOW(), b'0', 1),
  (5104, 5104, '1', NOW(), '1', NOW(), b'0', 1),
  (5105, 5105, '1', NOW(), '1', NOW(), b'0', 1),
  (5106, 5106, '1', NOW(), '1', NOW(), b'0', 1);
