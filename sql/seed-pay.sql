SET NAMES utf8mb4;
DELETE FROM pay_app WHERE id = 1;
INSERT INTO pay_app (id, app_key, name, status, order_notify_url, refund_notify_url, transfer_notify_url, remark, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES (1, 'mall', '商城', 0, 'http://127.0.0.1:48080/app-api/trade/order/update-paid', 'http://127.0.0.1:48080/admin-api/trade/after-sale/update-refunded', 'http://127.0.0.1:48080/admin-api/pay/notify/transfer', '商城支付应用', 'system', NOW(), 'system', NOW(), 0, 1);

DELETE FROM pay_channel WHERE code = 'mock';
INSERT INTO pay_channel (id, app_id, code, status, config, fee_rate, remark, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES (1, 1, 'mock', 0, '{"@class":"cn.iocoder.yudao.module.pay.framework.pay.core.client.impl.NonePayClientConfig","name":"none-config"}', 0, '模拟支付', 'system', NOW(), 'system', NOW(), 0, 1);
