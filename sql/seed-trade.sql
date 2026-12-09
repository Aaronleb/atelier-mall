SET NAMES utf8mb4;
DELETE FROM member_user WHERE id = 1;
INSERT INTO member_user (id, mobile, password, nickname, name, status, register_ip, register_terminal, point, experience, level_id, group_id, sex, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES (1, '13800138000', '$2a$10$jN../rUa7PGrn4rQl5C7sObAUOX4..EjIXSYcl9p4HP2ilN.9mKou', '测试会员', '测试会员', 0, '127.0.0.1', 1, 1000, 0, 0, 0, 0, 'system', NOW(), 'system', NOW(), 0, 1);

DELETE FROM member_address WHERE id = 1;
INSERT INTO member_address (id, user_id, name, mobile, area_id, detail_address, default_status, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES (1, 1, '张三', '13800138000', 110101, '北京市东城区景山前街 4 号', 1, 'system', NOW(), 'system', NOW(), 0, 1);

DELETE FROM trade_config WHERE id = 1;
INSERT INTO trade_config (id, after_sale_refund_reasons, after_sale_return_reasons, delivery_express_free_enabled, delivery_express_free_price, delivery_pick_up_enabled, brokerage_enabled, brokerage_enabled_condition, brokerage_bind_mode, brokerage_poster_urls, brokerage_first_percent, brokerage_second_percent, brokerage_withdraw_min_price, brokerage_withdraw_fee_percent, brokerage_frozen_days, brokerage_withdraw_types, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES (1, '["质量问题","不想要了","拍错了"]', '["质量问题","不想要了"]', 1, 0, 0, 1, 2, 1, '[]', 10, 0, 0, 0, 7, '1,2', 'system', NOW(), 'system', NOW(), 0, 1);

DELETE FROM pay_channel WHERE id = 1;
INSERT INTO pay_channel (id, code, status, app_id, config, fee_rate, remark, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES (1, 'mock', 0, 'mock-app', '{}', 0, '模拟支付', 'system', NOW(), 'system', NOW(), 0, 1);
