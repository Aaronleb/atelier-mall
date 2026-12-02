SET NAMES utf8mb4;
-- 备份
DROP TABLE IF EXISTS system_menu_bak;
CREATE TABLE system_menu_bak AS SELECT * FROM system_menu;
DROP TABLE IF EXISTS system_role_menu_bak;
CREATE TABLE system_role_menu_bak AS SELECT * FROM system_role_menu;

-- 待删除的顶级菜单：作者动态、开发文档、报表、工作流、图表、EAM、AI2、CRM/ERP/WMS/MES/OA/HRM/FMS/PMS、AI大模型、AI Agent、IoT、IM、MP公众号、CMS网站
DROP TEMPORARY TABLE IF EXISTS tmp_del;
CREATE TEMPORARY TABLE tmp_del AS
WITH RECURSIVE t AS (
  SELECT id FROM system_menu
  WHERE id IN (194, 347, 348, 207, 148, 22430, 12940, 20738,
               480, 597, 1348, 959, 8200, 1476, 1894, 8000,
               791, 20410, 860, 1418, 272, 1637)
  UNION ALL
  SELECT m.id FROM system_menu m INNER JOIN t ON m.parent_id = t.id
)
SELECT id FROM t;

SELECT COUNT(*) AS delete_menu_count FROM tmp_del;
DELETE FROM system_role_menu WHERE menu_id IN (SELECT id FROM tmp_del);
DELETE FROM system_menu WHERE id IN (SELECT id FROM tmp_del);

SELECT COUNT(*) AS remain_total FROM system_menu;
SELECT id, name, path FROM system_menu WHERE parent_id = 0 ORDER BY sort;
