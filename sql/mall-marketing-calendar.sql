-- D 营销日历（PRD D01–D03）
CREATE TABLE IF NOT EXISTS trade_marketing_plan (
  id bigint NOT NULL AUTO_INCREMENT,
  name varchar(120) NOT NULL COMMENT '计划名称/主题',
  plan_date date NOT NULL COMMENT '计划日期',
  theme varchar(200) DEFAULT NULL COMMENT '活动主题',
  channel varchar(100) DEFAULT NULL COMMENT '触达方式：企微群发/一对一/短信/朋友圈',
  target_tag_ids varchar(255) DEFAULT NULL COMMENT '目标标签编号，逗号分隔',
  exclude_tag_ids varchar(255) DEFAULT NULL COMMENT '排除标签编号，逗号分隔',
  goods varchar(255) DEFAULT NULL COMMENT '商品',
  benefit varchar(255) DEFAULT NULL COMMENT '权益/优惠',
  owner varchar(50) DEFAULT NULL COMMENT '负责人',
  status tinyint NOT NULL DEFAULT 0 COMMENT '状态：0 草稿 1 已就绪 2 已执行',
  remark varchar(500) DEFAULT NULL COMMENT '备注',
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_plan_date_name (plan_date, name, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='营销日历计划';

CREATE TABLE IF NOT EXISTS trade_marketing_record (
  id bigint NOT NULL AUTO_INCREMENT,
  plan_id bigint NOT NULL COMMENT '计划编号',
  audience_count int NOT NULL DEFAULT 0 COMMENT '目标人群数',
  audience_user_ids mediumtext COMMENT '人群快照（会员编号，逗号分隔）',
  sent_count int NOT NULL DEFAULT 0 COMMENT '实际触达人数',
  feedback_count int NOT NULL DEFAULT 0 COMMENT '反馈人数',
  coupon_take_count int NOT NULL DEFAULT 0 COMMENT '领券人数',
  order_count int NOT NULL DEFAULT 0 COMMENT '成交订单数',
  executed_at datetime DEFAULT NULL COMMENT '执行时间',
  remark varchar(500) DEFAULT NULL COMMENT '执行说明',
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_plan (plan_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='营销日历执行记录';

INSERT INTO trade_marketing_plan (name, plan_date, theme, channel, target_tag_ids, goods, benefit, owner, status, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT '12.12 商务礼赠推广', '2026-12-12', '商务礼赠选品与话术', '企微群发',
  CAST((SELECT GROUP_CONCAT(id) FROM member_tag WHERE name IN ('送礼','企业采购') AND deleted = 0) AS CHAR),
  '每日坚果礼盒 / 手冲咖啡礼盒', '满 199 减 30', '运营小 A', 1, '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM trade_marketing_plan WHERE name = '12.12 商务礼赠推广' AND deleted = 0);
