-- 后台：会员中心 > 来源管理（PRD B01）
SET @parent = 373;
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '来源管理', 'member:source:query', 2, 0, 373, 'source', 'ep:share', 'member/source/index', 'MemberSource', 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'member:source:query' AND deleted = 0);

SET @menu = (SELECT id FROM system_menu WHERE permission = 'member:source:query' AND deleted = 0 LIMIT 1);

INSERT INTO system_menu (name, permission, type, sort, parent_id, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '来源维护', 'member:source:update', 3, 1, @menu, 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'member:source:update' AND deleted = 0);
