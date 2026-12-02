SET NAMES utf8mb4;
DROP TEMPORARY TABLE IF EXISTS tmp_del4;
CREATE TEMPORARY TABLE tmp_del4 AS
WITH RECURSIVE t AS (
  SELECT id FROM system_menu WHERE id = 22429
  UNION ALL
  SELECT m.id FROM system_menu m INNER JOIN t ON m.parent_id = t.id
) SELECT id FROM t;
DELETE FROM system_role_menu WHERE menu_id IN (SELECT id FROM tmp_del4);
DELETE FROM system_menu WHERE id IN (SELECT id FROM tmp_del4);
SELECT COUNT(*) AS remain FROM system_menu;
SELECT id,name,path FROM system_menu WHERE parent_id=0 ORDER BY sort;
