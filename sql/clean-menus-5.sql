SET NAMES utf8mb4;
DROP TEMPORARY TABLE IF EXISTS tmp_del5;
CREATE TEMPORARY TABLE tmp_del5 AS
WITH RECURSIVE t AS (
  -- 系统管理：租户/消息中心/OAuth2/三方登录/地区管理
  -- 基础设施：表单构建/API 接口/SSE 推送/WebSocket 推送
  SELECT id FROM system_menu WHERE id IN (181, 772, 201, 529, 271, 18, 20, 25379, 565)
  UNION ALL
  SELECT m.id FROM system_menu m INNER JOIN t ON m.parent_id = t.id
) SELECT id FROM t;
DELETE FROM system_role_menu WHERE menu_id IN (SELECT id FROM tmp_del5);
DELETE FROM system_menu WHERE id IN (SELECT id FROM tmp_del5);
SELECT COUNT(*) AS remain FROM system_menu;
