-- 礼赠超时未领取自动退款 Job（PRD A09）
INSERT INTO infra_job (name, status, handler_name, handler_param, cron_expression, retry_count, retry_interval, monitor_timeout, creator, create_time, updater, update_time, deleted)
SELECT '礼赠超时未领取自动退款', 2, 'tradeGiftTimeoutJob', NULL, '0 0 2 * * ?', 0, 0, 0, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM infra_job WHERE handler_name = 'tradeGiftTimeoutJob');
