-- 后台：营销中心 > 任务奖励（PRD A12）
SET @parent = 235;
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '任务奖励', 'promotion:task:query', 2, 8, 235, 'task', 'ep:present', 'mall/promotion/task/index', 'TradeTask', 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'promotion:task:query' AND deleted = 0);

SET @menu = (SELECT id FROM system_menu WHERE permission = 'promotion:task:query' AND deleted = 0 LIMIT 1);

INSERT INTO system_menu (name, permission, type, sort, parent_id, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '任务配置新增/修改/删除', 'promotion:task:update', 3, 1, @menu, 0, 0, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'promotion:task:update' AND deleted = 0);
