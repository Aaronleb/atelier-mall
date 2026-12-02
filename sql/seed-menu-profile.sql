-- 后台：会员中心 > 画像配置（PRD B02）
SET @parent = 373;
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '画像配置', 'member:profile:query', 2, 1, 373, 'profile', 'ep:edit', 'member/profile/index', 'MemberProfile', 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'member:profile:query' AND deleted = 0);

SET @menu = (SELECT id FROM system_menu WHERE permission = 'member:profile:query' AND deleted = 0 LIMIT 1);

INSERT INTO system_menu (name, permission, type, sort, parent_id, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '画像题目维护', 'member:profile:update', 3, 1, @menu, 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'member:profile:update' AND deleted = 0);
