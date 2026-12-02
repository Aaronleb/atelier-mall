-- 后台：会员中心 > 会员筛选（PRD B05）
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '会员筛选', 'member:archive:query', 2, 2, 373, 'filter', 'ep:filter', 'member/filter/index', 'MemberFilter', 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'member:archive:query' AND deleted = 0);

SET @menu = (SELECT id FROM system_menu WHERE permission = 'member:archive:query' AND deleted = 0 LIMIT 1);

INSERT INTO system_menu (name, permission, type, sort, parent_id, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '档案编辑（打标/跟进）', 'member:archive:update', 3, 1, @menu, 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'member:archive:update' AND deleted = 0);
