SET NAMES utf8mb4;
-- 演示会员：1=付款/推荐人，2=收礼人，3=无关系第三人；密码均为 123456
DELETE FROM member_user WHERE id IN (1, 2, 3);
-- 演示会员积分流水一并重置，保证“账户余额 == 有效流水汇总”对账基线为 0 差异
DELETE FROM member_point_record WHERE user_id IN (1, 2, 3);
INSERT INTO member_user (id, mobile, password, nickname, name, status, register_ip, register_terminal, point, experience, level_id, group_id, sex, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES (1, '13800138000', '$2a$10$jN../rUa7PGrn4rQl5C7sObAUOX4..EjIXSYcl9p4HP2ilN.9mKou', '测试会员', '测试会员', 0, '127.0.0.1', 1, 1000, 0, 0, 0, 0, 'system', NOW(), 'system', NOW(), 0, 1);
INSERT INTO member_user (id, mobile, password, nickname, name, status, register_ip, register_terminal, point, experience, level_id, group_id, sex, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES (2, '13800138001', '$2a$10$jN../rUa7PGrn4rQl5C7sObAUOX4..EjIXSYcl9p4HP2ilN.9mKou', '收礼会员', '收礼会员', 0, '127.0.0.1', 1, 0, 0, 0, 0, 0, 'system', NOW(), 'system', NOW(), 0, 1);
INSERT INTO member_user (id, mobile, password, nickname, name, status, register_ip, register_terminal, point, experience, level_id, group_id, sex, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES (3, '13800138002', '$2a$10$jN../rUa7PGrn4rQl5C7sObAUOX4..EjIXSYcl9p4HP2ilN.9mKou', '无关会员', '无关会员', 0, '127.0.0.1', 1, 0, 0, 0, 0, 0, 'system', NOW(), 'system', NOW(), 0, 1);

-- 初始积分必须同时有流水，否则积分对账会出现“余额 1000 / 流水 0”的演示数据差异
INSERT INTO member_point_record (user_id, biz_id, biz_type, title, description, point, total_point, idempotent_key, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES (1, 'seed-opening-1', 2, '管理员修改 1000 积分', '演示会员初始积分入账（种子数据）', 1000, 1000, 'seed:member:1:opening', 'system', NOW(), 'system', NOW(), 0, 1);

DELETE FROM member_address WHERE id IN (1, 2);
INSERT INTO member_address (id, user_id, name, mobile, area_id, detail_address, default_status, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES (1, 1, '张三', '13800138000', 110101, '北京市东城区景山前街 4 号', 1, 'system', NOW(), 'system', NOW(), 0, 1);
INSERT INTO member_address (id, user_id, name, mobile, area_id, detail_address, default_status, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES (2, 2, '李四', '13800138001', 110101, '北京市东城区景山前街 5 号', 1, 'system', NOW(), 'system', NOW(), 0, 1);

DELETE FROM trade_config WHERE id = 1;
INSERT INTO trade_config (id, after_sale_refund_reasons, after_sale_return_reasons, delivery_express_free_enabled, delivery_express_free_price, delivery_pick_up_enabled, brokerage_enabled, brokerage_enabled_condition, brokerage_bind_mode, brokerage_poster_urls, brokerage_first_percent, brokerage_second_percent, brokerage_withdraw_min_price, brokerage_withdraw_fee_percent, brokerage_frozen_days, brokerage_withdraw_types, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES (1, '["质量问题","不想要了","拍错了"]', '["质量问题","不想要了"]', 1, 0, 0, 1, 2, 1, '[]', 10, 0, 0, 0, 7, '1,2', 'system', NOW(), 'system', NOW(), 0, 1);

DELETE FROM pay_channel WHERE id = 1;
INSERT INTO pay_channel (id, code, status, app_id, config, fee_rate, remark, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES (1, 'mock', 0, 'mock-app', '{}', 0, '模拟支付', 'system', NOW(), 'system', NOW(), 0, 1);
