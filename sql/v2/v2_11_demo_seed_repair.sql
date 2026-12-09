-- ============================================================================
-- V2 · v2_11 演示会员种子修复（仅用于本地/演示/UAT 环境，生产环境请勿执行）
-- 目的：修复历史演示库中“演示会员 2/3 缺失”和“会员初始积分无流水导致对账差异”的问题。
-- 说明：正式会员数据不得用本脚本补齐；生产对账差异应走人工核查流程。
-- 幂等：INSERT IGNORE / ON DUPLICATE KEY UPDATE，可重复执行。
-- ============================================================================
SET NAMES utf8mb4;

-- 1. 补齐收礼人（13800138001）与无关系第三人（13800138002）演示会员，密码 123456
INSERT IGNORE INTO `member_user` (id, mobile, password, nickname, name, status, register_ip, register_terminal, point, experience, level_id, group_id, sex, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES (2, '13800138001', '$2a$10$jN../rUa7PGrn4rQl5C7sObAUOX4..EjIXSYcl9p4HP2ilN.9mKou', '收礼会员', '收礼会员', 0, '127.0.0.1', 1, 0, 0, 0, 0, 0, 'system', NOW(), 'system', NOW(), 0, 1);
INSERT IGNORE INTO `member_user` (id, mobile, password, nickname, name, status, register_ip, register_terminal, point, experience, level_id, group_id, sex, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES (3, '13800138002', '$2a$10$jN../rUa7PGrn4rQl5C7sObAUOX4..EjIXSYcl9p4HP2ilN.9mKou', '无关会员', '无关会员', 0, '127.0.0.1', 1, 0, 0, 0, 0, 0, 'system', NOW(), 'system', NOW(), 0, 1);

-- 2. 为演示会员 1 的初始积分补记“种子入账”流水，使余额 == 流水汇总
SET @demo_user_point = (SELECT point FROM `member_user` WHERE id = 1 AND deleted = b'0' LIMIT 1);
SET @demo_record_sum = (SELECT COALESCE(SUM(point), 0) FROM `member_point_record` WHERE user_id = 1 AND deleted = b'0');
SET @demo_diff = COALESCE(@demo_user_point, 0) - @demo_record_sum;

INSERT INTO `member_point_record` (user_id, biz_id, biz_type, title, description, point, total_point, idempotent_key, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, 'seed-opening-1', 2, CONCAT('管理员修改 ', @demo_diff, ' 积分'),
       '演示会员初始积分入账（v2_11 种子修复）', @demo_diff, @demo_user_point,
       'seed:member:1:opening', 'system', NOW(), 'system', NOW(), b'0', 1
WHERE @demo_user_point IS NOT NULL AND @demo_diff > 0
ON DUPLICATE KEY UPDATE point = VALUES(point), total_point = VALUES(total_point);
