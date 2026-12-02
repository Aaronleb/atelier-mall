SET NAMES utf8mb4;
DROP TEMPORARY TABLE IF EXISTS tmp_del3;
CREATE TEMPORARY TABLE tmp_del3 AS
WITH RECURSIVE t AS (
  SELECT id FROM system_menu WHERE id = 471
  UNION ALL
  SELECT m.id FROM system_menu m INNER JOIN t ON m.parent_id = t.id
) SELECT id FROM t;
DELETE FROM system_role_menu WHERE menu_id IN (SELECT id FROM tmp_del3);
DELETE FROM system_menu WHERE id IN (SELECT id FROM tmp_del3);
SELECT COUNT(*) AS remain FROM system_menu;
