-- ============================================================================
-- V2 · v2_12 首页装修菜单跳转修复（仅用于本地/演示/UAT 环境）
-- 目的：首页“新品首发”原先指向 /pages/index/search?keyword=新品，
--       而演示商品库中没有任何商品命中“新品”关键词，点击后是空结果页，看起来像坏链。
--       改为跳转商品列表 /pages/goods/list，用户可在列表中按“新品”排序浏览。
-- 说明：同步修正 property 与 draft_property，避免未发布草稿又把旧链接带回线上。
-- 幂等：REPLACE 仅在命中旧链接时生效，可重复执行。
-- ============================================================================
SET NAMES utf8mb4;

UPDATE `promotion_diy_page`
SET `property` = REPLACE(`property`, '/pages/index/search?keyword=新品', '/pages/goods/list'),
    `draft_property` = REPLACE(`draft_property`, '/pages/index/search?keyword=新品', '/pages/goods/list')
WHERE `deleted` = b'0'
  AND (`property` LIKE '%/pages/index/search?keyword=新品%'
    OR `draft_property` LIKE '%/pages/index/search?keyword=新品%');
