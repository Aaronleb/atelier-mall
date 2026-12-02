-- B04 会员跟进记录（PRD B04）
CREATE TABLE IF NOT EXISTS member_follow_record (
  id bigint NOT NULL AUTO_INCREMENT,
  user_id bigint NOT NULL,
  content varchar(500) NOT NULL COMMENT '跟进内容',
  operator_id bigint DEFAULT NULL COMMENT '跟进人（运营）编号',
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='会员跟进记录';
