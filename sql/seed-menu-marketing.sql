-- 后台：会员中心 > 营销日历（PRD D01–D03）
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '营销日历', 'member:marketing:query', 2, 3, 373, 'marketing', 'ep:calendar', 'member/marketing/index', 'MarketingCalendar', 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'member:marketing:query' AND deleted = 0);

SET @menu = (SELECT id FROM system_menu WHERE permission = 'member:marketing:query' AND deleted = 0 LIMIT 1);

INSERT INTO system_menu (name, permission, type, sort, parent_id, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '营销计划维护', 'member:marketing:update', 3, 1, @menu, 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'member:marketing:update' AND deleted = 0);
