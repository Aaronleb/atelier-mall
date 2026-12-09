-- V2 客户交付品牌清理脚本（幂等）：清理默认租户、管理员、部门中的第三方框架演示名称
SET NAMES utf8mb4;

UPDATE system_tenant SET name = '杯间酒里', contact_name = '品牌运营' WHERE id = 1 AND (name LIKE '%芋道%' OR contact_name LIKE '%芋%');
UPDATE system_tenant SET contact_name = '测试联系人' WHERE id = 122 AND contact_name LIKE '%芋道%';
UPDATE system_users SET nickname = '超级管理员' WHERE id = 1 AND nickname LIKE '%芋道%';
UPDATE system_users SET nickname = '运营测试' WHERE id IN (100, 113) AND nickname LIKE '%芋道%';
UPDATE system_dept SET name = '杯间酒里总部' WHERE id = 100 AND name LIKE '%芋道%';

-- 隐藏并逻辑删除「基础设施」整个菜单树（id=2 及其所有子菜单），避免交付客户暴露开发运维与外部博客入口
UPDATE system_menu
SET deleted = b'1', status = 1
WHERE id IN (
  SELECT id FROM (
    WITH RECURSIVE infra_tree AS (
      SELECT id FROM system_menu WHERE id = 2
      UNION ALL
      SELECT m.id FROM system_menu m INNER JOIN infra_tree t ON m.parent_id = t.id
    )
    SELECT id FROM infra_tree
  ) AS tmp
);

-- 隐藏并逻辑删除「基础设施-审计日志」（id=12，含操作日志、登录日志子菜单）
-- 注意：V2「越权与运营审计」（id=5110）属于 FR-090 交付能力，必须保留可见，不能随开发运维菜单一起隐藏
UPDATE system_menu SET deleted = b'1', status = 1
WHERE id IN (
  SELECT id FROM (
    WITH RECURSIVE audit_tree AS (
      SELECT id FROM system_menu WHERE id = 12
      UNION ALL
      SELECT m.id FROM system_menu m INNER JOIN audit_tree t ON m.parent_id = t.id
    )
    SELECT id FROM audit_tree
  ) AS tmp
);

-- 将顶层菜单「MALL 商城系统」（id=449）更名为「商城管理」
UPDATE system_menu SET name = '商城管理' WHERE id = 449 AND deleted = b'0';
