-- 后台：订单中心 > 发票管理（PRD A17）
SET @parent = 266;
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '发票管理', 'trade:invoice:query', 2, 5, @parent, 'invoice', 'ep:document', 'mall/trade/invoice/index', 'TradeInvoice', 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'trade:invoice:query' AND deleted = 0);

SET @menu = (SELECT id FROM system_menu WHERE permission = 'trade:invoice:query' AND deleted = 0 LIMIT 1);

INSERT INTO system_menu (name, permission, type, sort, parent_id, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '发票开票/驳回', 'trade:invoice:update', 3, 1, @menu, 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'trade:invoice:update' AND deleted = 0);
