-- B02 动态画像 + B03 标签组（PRD B02/B03）
CREATE TABLE IF NOT EXISTS member_tag_group (
  id bigint NOT NULL AUTO_INCREMENT,
  name varchar(50) NOT NULL COMMENT '标签组名称',
  source_type tinyint NOT NULL DEFAULT 2 COMMENT '默认来源类型：1 自报 2 人工 3 订单行为 4 获客',
  sort int NOT NULL DEFAULT 0,
  status tinyint NOT NULL DEFAULT 0,
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='标签组';

ALTER TABLE member_tag
  ADD COLUMN group_id bigint DEFAULT NULL COMMENT '标签组编号',
  ADD COLUMN source_type tinyint NOT NULL DEFAULT 2 COMMENT '来源类型：1 自报 2 人工 3 订单行为 4 获客',
  ADD COLUMN status tinyint NOT NULL DEFAULT 0 COMMENT '状态：0 启用 1 停用',
  ADD COLUMN sort int NOT NULL DEFAULT 0 COMMENT '排序';

CREATE TABLE IF NOT EXISTS member_user_tag (
  id bigint NOT NULL AUTO_INCREMENT,
  user_id bigint NOT NULL,
  tag_id bigint NOT NULL,
  source_type tinyint NOT NULL DEFAULT 2 COMMENT '来源类型：1 自报 2 人工 3 订单行为 4 获客',
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_tag (user_id, tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='会员标签关联';

CREATE TABLE IF NOT EXISTS member_profile_question (
  id bigint NOT NULL AUTO_INCREMENT,
  title varchar(200) NOT NULL COMMENT '题目',
  type tinyint NOT NULL DEFAULT 1 COMMENT '类型：1 单选 2 多选',
  stage tinyint NOT NULL DEFAULT 1 COMMENT '阶段：1 核心 2 更多',
  sort int NOT NULL DEFAULT 0,
  status tinyint NOT NULL DEFAULT 0 COMMENT '状态：0 启用 1 停用',
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='画像题目';

CREATE TABLE IF NOT EXISTS member_profile_option (
  id bigint NOT NULL AUTO_INCREMENT,
  question_id bigint NOT NULL,
  label varchar(100) NOT NULL COMMENT '选项文案',
  value varchar(100) DEFAULT NULL COMMENT '选项值',
  tag_id bigint DEFAULT NULL COMMENT '对应标签编号',
  sort int NOT NULL DEFAULT 0,
  status tinyint NOT NULL DEFAULT 0,
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_question (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='画像选项';

CREATE TABLE IF NOT EXISTS member_profile_answer (
  id bigint NOT NULL AUTO_INCREMENT,
  user_id bigint NOT NULL,
  question_id bigint NOT NULL,
  option_ids varchar(255) NOT NULL COMMENT '选项编号，逗号分隔',
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_question (user_id, question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='画像答案';

INSERT INTO member_tag_group (name, source_type, sort, status, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT '画像标签', 1, 10, 0, '1', NOW(), '1', NOW(), b'0', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM member_tag_group WHERE name='画像标签' AND deleted=0);
INSERT INTO member_tag_group (name, source_type, sort, status, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT '人工标签', 2, 20, 0, '1', NOW(), '1', NOW(), b'0', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM member_tag_group WHERE name='人工标签' AND deleted=0);
INSERT INTO member_tag_group (name, source_type, sort, status, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT '行为标签', 3, 30, 0, '1', NOW(), '1', NOW(), b'0', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM member_tag_group WHERE name='行为标签' AND deleted=0);
INSERT INTO member_tag_group (name, source_type, sort, status, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT '获客标签', 4, 40, 0, '1', NOW(), '1', NOW(), b'0', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM member_tag_group WHERE name='获客标签' AND deleted=0);
