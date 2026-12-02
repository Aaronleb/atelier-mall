-- A11 优惠券分享领取
CREATE TABLE IF NOT EXISTS promotion_coupon_share (
  id bigint NOT NULL AUTO_INCREMENT,
  template_id bigint NOT NULL COMMENT '优惠券模板编号',
  user_id bigint NOT NULL COMMENT '分享人会员编号',
  token varchar(64) NOT NULL COMMENT '分享令牌',
  max_count int NOT NULL DEFAULT 100 COMMENT '最多领取人数',
  taken_count int NOT NULL DEFAULT 0 COMMENT '已领取人数',
  expire_time datetime DEFAULT NULL COMMENT '过期时间',
  status tinyint NOT NULL DEFAULT 0 COMMENT '状态：0 有效 1 失效',
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_token (token)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='优惠券分享领取';
