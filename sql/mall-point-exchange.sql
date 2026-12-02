-- E 积分兑券（PRD E03）
CREATE TABLE IF NOT EXISTS promotion_point_exchange_rule (
  id bigint NOT NULL AUTO_INCREMENT,
  coupon_template_id bigint NOT NULL COMMENT '优惠券模板编号',
  coupon_name varchar(120) NOT NULL COMMENT '券名称（冗余展示）',
  point_cost int NOT NULL COMMENT '所需积分',
  per_user_limit int NOT NULL DEFAULT 1 COMMENT '每人限兑次数',
  sort int NOT NULL DEFAULT 0,
  status tinyint NOT NULL DEFAULT 0 COMMENT '状态：0 启用 1 停用',
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='积分兑券规则';

CREATE TABLE IF NOT EXISTS promotion_point_exchange_record (
  id bigint NOT NULL AUTO_INCREMENT,
  user_id bigint NOT NULL,
  rule_id bigint NOT NULL,
  coupon_id bigint DEFAULT NULL COMMENT '发放的优惠券编号',
  coupon_template_id bigint NOT NULL,
  point_cost int NOT NULL,
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_user_rule (user_id, rule_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='积分兑券记录';

INSERT INTO promotion_point_exchange_rule (coupon_template_id, coupon_name, point_cost, per_user_limit, sort, status, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, '新人专享券（积分兑换）', 100, 1, 10, 0, '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM promotion_point_exchange_rule WHERE deleted = 0);

-- 兑换专用券模板（有库存，避免被其他活动占用）
INSERT INTO promotion_coupon_template (name, description, status, total_count, take_limit_count, take_type, use_price,
  product_scope, validity_type, fixed_start_term, fixed_end_term, discount_type, discount_price, discount_limit_price,
  take_count, use_count, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT '积分兑换 10 元券', '积分兑券专用（无门槛）', 0, 9999, 1, 2, 0, 1, 2, 30, 30, 1, 1000, 0, 0, 0, '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM promotion_coupon_template WHERE name = '积分兑换 10 元券' AND deleted = 0);

-- 将默认兑券规则指向该模板
UPDATE promotion_point_exchange_rule SET coupon_template_id = (SELECT id FROM promotion_coupon_template WHERE name = '积分兑换 10 元券' AND deleted = 0 LIMIT 1),
  coupon_name = '积分兑换 10 元券' WHERE deleted = 0 AND coupon_name LIKE '%新人专享%';
