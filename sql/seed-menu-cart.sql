-- 后台：订单中心 > 购物车查询（模块 02 后台购物车数据查询）
SET NAMES utf8mb4;

INSERT INTO system_menu
  (name, permission, type, sort, parent_id, path, icon, component, component_name,
   status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT '购物车查询', 'trade:cart:query', 2, 15, 266, 'cart', 'ep:shopping-cart',
       'mall/trade/cart/index', 'TradeCartQuery', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0'
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM system_menu
  WHERE name = '购物车查询' AND path = 'cart' AND deleted = 0
);

SET @cart_menu = (SELECT id FROM system_menu WHERE path = 'cart' AND parent_id = 266 AND deleted = 0 LIMIT 1);

-- 商城运营、订单售后角色可只读查询
INSERT INTO system_role_menu
  (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT r.role_id, @cart_menu, '1', NOW(), '1', NOW(), b'0', 1
FROM (SELECT 5101 AS role_id UNION ALL SELECT 5102) r
WHERE @cart_menu IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM system_role_menu rm
    WHERE rm.role_id = r.role_id AND rm.menu_id = @cart_menu AND rm.deleted = 0
  );
