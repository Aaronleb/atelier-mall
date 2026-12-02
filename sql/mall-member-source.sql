-- B01 来源管理（PRD B01）
CREATE TABLE IF NOT EXISTS member_source (
  id bigint NOT NULL AUTO_INCREMENT,
  name varchar(64) NOT NULL COMMENT '来源名称',
  code varchar(32) NOT NULL COMMENT '专属码',
  type tinyint NOT NULL DEFAULT 7 COMMENT '来源类型：1 个人推荐 2 线下活动 3 企微老客 4 礼赠收礼 5 团长/合作 6 自然流量 7 其他',
  description varchar(255) DEFAULT NULL COMMENT '说明',
  start_time datetime DEFAULT NULL COMMENT '开始时间',
  end_time datetime DEFAULT NULL COMMENT '结束时间',
  sort int NOT NULL DEFAULT 0 COMMENT '排序（越小越前）',
  status tinyint NOT NULL DEFAULT 0 COMMENT '状态：0 启用 1 停用',
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_source_code (code, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='客户来源';

ALTER TABLE member_user
  ADD COLUMN source_id bigint DEFAULT NULL COMMENT '首次来源编号',
  ADD COLUMN source_type tinyint DEFAULT NULL COMMENT '来源类型：1 自动 2 自报',
  ADD COLUMN source_scene varchar(64) DEFAULT NULL COMMENT '来源场景/活动码';

INSERT INTO member_source (name, code, type, description, sort, status, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT '个人微信分享', 'wx-share', 1, '朋友转发商城/商品进入', 10, 0, '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM member_source WHERE code = 'wx-share' AND deleted = 0);
INSERT INTO member_source (name, code, type, description, sort, status, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT '12 月品鉴会', 'tasting-1212', 2, '线下品鉴会现场扫码', 20, 0, '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM member_source WHERE code = 'tasting-1212' AND deleted = 0);
INSERT INTO member_source (name, code, type, description, sort, status, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT '企微老客', 'wecom-old', 3, '企业微信老客群发', 30, 0, '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM member_source WHERE code = 'wecom-old' AND deleted = 0);
INSERT INTO member_source (name, code, type, description, sort, status, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT '礼赠收礼', 'gift', 4, '收礼人进入商城', 40, 0, '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM member_source WHERE code = 'gift' AND deleted = 0);
INSERT INTO member_source (name, code, type, description, sort, status, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT '团长/合作渠道', 'partner', 5, '合作渠道或团长专属入口', 50, 0, '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM member_source WHERE code = 'partner' AND deleted = 0);
INSERT INTO member_source (name, code, type, description, sort, status, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT '自然流量', 'natural', 6, '搜索或普通分享进入，来源未知', 60, 0, '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM member_source WHERE code = 'natural' AND deleted = 0);
