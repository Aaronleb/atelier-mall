-- B06：画像完善任务（复用 A12 任务奖励机制）
INSERT INTO trade_task_config (type, name, description, weight, status, condition_value, reward_coupon_template_ids, reward_point, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 5, '画像完善礼', '完成 2 道画像题即可领取 100 积分', 70, 0, 2, NULL, 100, '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM trade_task_config WHERE name = '画像完善礼' AND deleted = 0);
