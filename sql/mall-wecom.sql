-- C 企微联动（PRD C01–C04）
CREATE TABLE IF NOT EXISTS member_wecom_config (
  id bigint NOT NULL AUTO_INCREMENT,
  enabled bit(1) NOT NULL DEFAULT b'0' COMMENT '是否启用',
  corpid varchar(100) DEFAULT NULL COMMENT '企业微信 CorpId',
  agent_id varchar(64) DEFAULT NULL COMMENT '应用 AgentId',
  secret varchar(255) DEFAULT NULL COMMENT '应用 Secret（加密存储）',
  sync_tags bit(1) NOT NULL DEFAULT b'1' COMMENT '是否自动同步标签',
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='企微联动配置';

CREATE TABLE IF NOT EXISTS member_wecom_contact (
  id bigint NOT NULL AUTO_INCREMENT,
  user_id bigint NOT NULL COMMENT '会员编号',
  external_userid varchar(100) NOT NULL COMMENT '企微外部联系人ID',
  follow_user_id varchar(100) DEFAULT NULL COMMENT '企微员工ID',
  status tinyint NOT NULL DEFAULT 1 COMMENT '状态：0 未添加 1 待核对 2 已关联 3 同步失败',
  last_sync_time datetime DEFAULT NULL COMMENT '最近同步时间',
  remark varchar(255) DEFAULT NULL,
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_wecom_user (user_id, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='会员与企微联系人映射';

CREATE TABLE IF NOT EXISTS member_wecom_sync_log (
  id bigint NOT NULL AUTO_INCREMENT,
  type tinyint NOT NULL DEFAULT 1 COMMENT '类型：1 标签同步 2 身份关联',
  user_id bigint NOT NULL,
  detail varchar(500) DEFAULT NULL COMMENT '同步内容/失败原因',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0 成功 1 失败',
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='企微同步日志';

INSERT INTO member_wecom_config (enabled, sync_tags, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT b'0', b'1', '1', NOW(), '1', NOW(), b'0', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM member_wecom_config WHERE deleted = 0);
