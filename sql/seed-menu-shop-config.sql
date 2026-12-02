-- 后台：营销中心 > 店铺配置（PRD A20）
SET @parent = 235;
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '店铺配置', 'trade:shop-config:query', 2, 9, 235, 'shop-config', 'ep:setting', 'mall/promotion/shop-config/index', 'TradeShopConfig', 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'trade:shop-config:query' AND deleted = 0);

SET @menu = (SELECT id FROM system_menu WHERE permission = 'trade:shop-config:query' AND deleted = 0 LIMIT 1);

INSERT INTO system_menu (name, permission, type, sort, parent_id, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '店铺配置保存', 'trade:shop-config:update', 3, 1, @menu, 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'trade:shop-config:update' AND deleted = 0);
