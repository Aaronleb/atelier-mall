-- 任务奖励（PRD A12）：新人券 / 资料完善 / 首单 / 复购
CREATE TABLE IF NOT EXISTS trade_task_config (
  id bigint NOT NULL AUTO_INCREMENT,
  type tinyint NOT NULL COMMENT '任务类型：1 新人注册 2 资料完善 3 首单 4 复购',
  name varchar(64) NOT NULL COMMENT '任务名称',
  description varchar(255) DEFAULT NULL COMMENT '任务说明',
  weight int NOT NULL DEFAULT 0 COMMENT '权重（越大越靠前）',
  status tinyint NOT NULL DEFAULT 0 COMMENT '状态：0 启用 1 停用',
  condition_value int DEFAULT NULL COMMENT '条件值：新人注册=注册天数内；资料完善=需完成项数；首单/复购=订单数',
  reward_coupon_template_ids varchar(255) DEFAULT NULL COMMENT '奖励优惠券模板编号，逗号分隔',
  reward_point int NOT NULL DEFAULT 0 COMMENT '奖励积分',
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='任务奖励配置';

CREATE TABLE IF NOT EXISTS trade_task_record (
  id bigint NOT NULL AUTO_INCREMENT,
  user_id bigint NOT NULL COMMENT '用户编号',
  task_id bigint NOT NULL COMMENT '任务编号',
  task_type tinyint NOT NULL COMMENT '任务类型',
  reward_coupon_ids varchar(255) DEFAULT NULL COMMENT '已发放的优惠券编号，逗号分隔',
  reward_point int NOT NULL DEFAULT 0 COMMENT '已发放积分',
  claim_time datetime NOT NULL COMMENT '领取时间',
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_task (user_id, task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='任务奖励领取记录';

-- 奖励优惠券模板（新人券 / 复购券），供任务奖励发放
INSERT INTO promotion_coupon_template (name, description, status, total_count, take_limit_count, take_type, use_price,
  product_scope, validity_type, fixed_start_term, fixed_end_term, discount_type, discount_price, take_count, use_count,
  creator, create_time, updater, update_time, deleted, tenant_id)
SELECT '新人专享券', '满 100 减 20', 0, 10000, 1, 2, 10000, 1, 2, 7, 7, 1, 2000, 0, 0, '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM promotion_coupon_template WHERE name = '新人专享券' AND deleted = 0);

INSERT INTO promotion_coupon_template (name, description, status, total_count, take_limit_count, take_type, use_price,
  product_scope, validity_type, fixed_start_term, fixed_end_term, discount_type, discount_price, take_count, use_count,
  creator, create_time, updater, update_time, deleted, tenant_id)
SELECT '复购专享券', '满 199 减 30', 0, 10000, 1, 2, 19900, 1, 2, 30, 30, 1, 3000, 0, 0, '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM promotion_coupon_template WHERE name = '复购专享券' AND deleted = 0);

-- 默认任务
INSERT INTO trade_task_config (type, name, description, weight, status, condition_value, reward_coupon_template_ids, reward_point, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, '新人注册礼', '注册 7 天内可领取：新人券 + 100 积分', 100, 0, 7,
  CAST((SELECT id FROM promotion_coupon_template WHERE name = '新人专享券' AND deleted = 0 LIMIT 1) AS CHAR), 100, '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM trade_task_config WHERE name = '新人注册礼' AND deleted = 0);

INSERT INTO trade_task_config (type, name, description, weight, status, condition_value, reward_coupon_template_ids, reward_point, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 2, '资料完善礼', '完善昵称、头像、手机号、收货地址中的任意 3 项，可领取 50 积分', 80, 0, 3, NULL, 50, '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM trade_task_config WHERE name = '资料完善礼' AND deleted = 0);

INSERT INTO trade_task_config (type, name, description, weight, status, condition_value, reward_coupon_template_ids, reward_point, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 3, '首单礼', '完成第一笔订单，可领取复购券 + 200 积分', 60, 0, 1,
  CAST((SELECT id FROM promotion_coupon_template WHERE name = '复购专享券' AND deleted = 0 LIMIT 1) AS CHAR), 200, '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM trade_task_config WHERE name = '首单礼' AND deleted = 0);

INSERT INTO trade_task_config (type, name, description, weight, status, condition_value, reward_coupon_template_ids, reward_point, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 4, '复购礼', '累计完成 2 笔订单，可领取复购券 + 300 积分', 40, 0, 2,
  CAST((SELECT id FROM promotion_coupon_template WHERE name = '复购专享券' AND deleted = 0 LIMIT 1) AS CHAR), 300, '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM trade_task_config WHERE name = '复购礼' AND deleted = 0);
