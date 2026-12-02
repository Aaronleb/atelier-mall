-- 菜单：企微联动 / 客户看板 / 积分兑券
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '企微联动', 'member:wecom:query', 2, 4, 373, 'wecom', 'ep:chat-dot-round', 'member/wecom/index', 'MemberWecom', 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'member:wecom:query' AND deleted = 0);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '客户看板', 'member:archive:query', 2, 5, 373, 'dashboard', 'ep:data-line', 'member/dashboard/index', 'MemberDashboard', 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE path = 'dashboard' AND parent_id = 373 AND deleted = 0);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '积分兑券', 'promotion:point-exchange:query', 2, 10, 235, 'point-exchange', 'ep:ticket', 'promotion/point-exchange/index', 'PointExchange', 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'promotion:point-exchange:query' AND deleted = 0);

SET @wecom = (SELECT id FROM system_menu WHERE permission = 'member:wecom:query' AND deleted = 0 LIMIT 1);
INSERT INTO system_menu (name, permission, type, sort, parent_id, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '企微联动维护', 'member:wecom:update', 3, 1, @wecom, 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'member:wecom:update' AND deleted = 0);

SET @pe = (SELECT id FROM system_menu WHERE permission = 'promotion:point-exchange:query' AND deleted = 0 LIMIT 1);
INSERT INTO system_menu (name, permission, type, sort, parent_id, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '积分兑券维护', 'promotion:point-exchange:update', 3, 1, @pe, 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'promotion:point-exchange:update' AND deleted = 0);
