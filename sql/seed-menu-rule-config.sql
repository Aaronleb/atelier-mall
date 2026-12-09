-- 后台：会员中心 > V2 规则配置中心（OQ 参数维护与冻结开关）
SET NAMES utf8mb4;

INSERT INTO system_menu
  (name, permission, type, sort, parent_id, path, icon, component, component_name,
   status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '规则配置', 'member:config:query', 2, 21, 373, 'rule-config', 'ep:set-up',
       'member/ruleConfig/index', 'MemberRuleConfig', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM system_menu
  WHERE name = '规则配置' AND path = 'rule-config' AND deleted = 0
);

SET @rule_config_menu = (
  SELECT id FROM system_menu WHERE path = 'rule-config' AND deleted = 0 LIMIT 1
);

-- 修正历史误插为隐藏的菜单
UPDATE system_menu SET visible = 1 WHERE id = @rule_config_menu;

-- V2 系统管理角色（5105）可查询/维护规则中心。
-- 查询权限复用已有 member:config:query，保存权限复用已有 member:config:save。
INSERT INTO system_role_menu
  (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 5105, m.id, '1', NOW(), '1', NOW(), b'0', 1
FROM system_menu m
WHERE m.deleted = 0
  AND (m.id = @rule_config_menu
       OR m.permission IN ('member:config:query', 'member:config:save'))
  AND NOT EXISTS (
    SELECT 1 FROM system_role_menu rm
    WHERE rm.role_id = 5105 AND rm.menu_id = m.id AND rm.deleted = 0
  );
