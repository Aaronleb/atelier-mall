-- 真实酒款演示评价：使用虚拟评价 user_id=0，不关联订单。
-- 按商品名关联实际 SPU/SKU；相同商品与内容已存在时跳过，可重复执行。
-- 商家回复仅在尚未回复时补齐，不覆盖人工已修改的回复。
SET NAMES utf8mb4;

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '微醺的阿宁', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '开瓶是很清新的柑橘和青草香，冰镇后酸度很利落，搭配海鲜很合适。', JSON_ARRAY(sku.pic_url), 1, 1, '感谢你的细致分享。长相思充分冰镇后果香更清爽，期待它为你的下一顿海鲜餐增添风味。', NOW(), 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '云雾之湾长相思白葡萄酒 2025' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '开瓶是很清新的柑橘和青草香，冰镇后酸度很利落，搭配海鲜很合适。'
      AND existing.tenant_id = 1
  );

UPDATE product_comment c
JOIN product_spu spu ON spu.id = c.spu_id AND spu.deleted = 0 AND spu.tenant_id = 1
SET c.reply_status = 1, c.reply_user_id = 1,
    c.reply_content = '感谢你的细致分享。长相思充分冰镇后果香更清爽，期待它为你的下一顿海鲜餐增添风味。', c.reply_time = NOW(),
    c.updater = 'demo-comment-seed', c.update_time = NOW()
WHERE spu.name = '云雾之湾长相思白葡萄酒 2025'
  AND c.content = '开瓶是很清新的柑橘和青草香，冰镇后酸度很利落，搭配海鲜很合适。'
  AND c.user_id = 0 AND c.deleted = 0 AND c.tenant_id = 1
  AND COALESCE(c.reply_status, 0) = 0;

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '杯中小酌', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '包装稳妥，酒标和年份都与详情一致。周末小酌口感清爽，春夏还会回购。', '[]', 0, NULL, NULL, NULL, 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '云雾之湾长相思白葡萄酒 2025' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '包装稳妥，酒标和年份都与详情一致。周末小酌口感清爽，春夏还会回购。'
      AND existing.tenant_id = 1
  );

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '海风食堂', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 4, 4, 5, '果香干净，入口不会寡淡，配沙拉和清蒸鱼都很搭，送货也很快。', '[]', 0, NULL, NULL, NULL, 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '云雾之湾长相思白葡萄酒 2025' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '果香干净，入口不会寡淡，配沙拉和清蒸鱼都很搭，送货也很快。'
      AND existing.tenant_id = 1
  );

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '晚酌记', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '霞多丽的白桃和柑橘香比较明显，酒体柔顺，冰镇一个多小时刚刚好。', JSON_ARRAY(sku.pic_url), 1, 1, '谢谢认可。霞多丽冰镇后更显清爽，搭配烤鸡或海鲜都很合适，祝每次小酌都愉快。', NOW(), 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '蚝湾马尔堡霞多丽白葡萄酒' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '霞多丽的白桃和柑橘香比较明显，酒体柔顺，冰镇一个多小时刚刚好。'
      AND existing.tenant_id = 1
  );

UPDATE product_comment c
JOIN product_spu spu ON spu.id = c.spu_id AND spu.deleted = 0 AND spu.tenant_id = 1
SET c.reply_status = 1, c.reply_user_id = 1,
    c.reply_content = '谢谢认可。霞多丽冰镇后更显清爽，搭配烤鸡或海鲜都很合适，祝每次小酌都愉快。', c.reply_time = NOW(),
    c.updater = 'demo-comment-seed', c.update_time = NOW()
WHERE spu.name = '蚝湾马尔堡霞多丽白葡萄酒'
  AND c.content = '霞多丽的白桃和柑橘香比较明显，酒体柔顺，冰镇一个多小时刚刚好。'
  AND c.user_id = 0 AND c.deleted = 0 AND c.tenant_id = 1
  AND COALESCE(c.reply_status, 0) = 0;

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '橡木塞', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '作为日常餐酒很合适，入口清爽不腻，和朋友聚餐时接受度很高。', '[]', 0, NULL, NULL, NULL, 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '蚝湾马尔堡霞多丽白葡萄酒' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '作为日常餐酒很合适，入口清爽不腻，和朋友聚餐时接受度很高。'
      AND existing.tenant_id = 1
  );

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '半杯时光', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 4, 4, 5, '瓶身包装完整，风味和简介一致，搭配烤鸡很惊喜。', '[]', 0, NULL, NULL, NULL, 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '蚝湾马尔堡霞多丽白葡萄酒' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '瓶身包装完整，风味和简介一致，搭配烤鸡很惊喜。'
      AND existing.tenant_id = 1
  );

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '小满', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '百香果和柑橘香气很开胃，酸度活泼但不尖，冷藏后更好喝。', JSON_ARRAY(sku.pic_url), 1, 1, '感谢喜欢这款长相思。冷藏至适饮温度能更好地展现柑橘与百香果香，欢迎下次再来分享餐酒搭配。', NOW(), 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '木桐嘉棣纳坦长相思白葡萄酒 2024' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '百香果和柑橘香气很开胃，酸度活泼但不尖，冷藏后更好喝。'
      AND existing.tenant_id = 1
  );

UPDATE product_comment c
JOIN product_spu spu ON spu.id = c.spu_id AND spu.deleted = 0 AND spu.tenant_id = 1
SET c.reply_status = 1, c.reply_user_id = 1,
    c.reply_content = '感谢喜欢这款长相思。冷藏至适饮温度能更好地展现柑橘与百香果香，欢迎下次再来分享餐酒搭配。', c.reply_time = NOW(),
    c.updater = 'demo-comment-seed', c.update_time = NOW()
WHERE spu.name = '木桐嘉棣纳坦长相思白葡萄酒 2024'
  AND c.content = '百香果和柑橘香气很开胃，酸度活泼但不尖，冷藏后更好喝。'
  AND c.user_id = 0 AND c.deleted = 0 AND c.tenant_id = 1
  AND COALESCE(c.reply_status, 0) = 0;

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '酌友Lynn', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '木桐嘉棣这款白葡萄酒很轻盈，配生蚝和虾很搭，性价比不错。', '[]', 0, NULL, NULL, NULL, 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '木桐嘉棣纳坦长相思白葡萄酒 2024' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '木桐嘉棣这款白葡萄酒很轻盈，配生蚝和虾很搭，性价比不错。'
      AND existing.tenant_id = 1
  );

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '一杯秋月', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 4, 4, 5, '下单后发货很快，包装严实。酒感清爽，适合夏天冰饮。', '[]', 0, NULL, NULL, NULL, 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '木桐嘉棣纳坦长相思白葡萄酒 2024' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '下单后发货很快，包装严实。酒感清爽，适合夏天冰饮。'
      AND existing.tenant_id = 1
  );

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '喝酒的猫', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '颜色很漂亮，树莓和花香轻松易饮，冰镇后特别适合下午茶。', JSON_ARRAY(sku.pic_url), 1, 1, '谢谢你喜欢这份桃红的轻盈风味。搭配芝士、冷切肉或一份下午茶小点，都很合适。', NOW(), 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '木桐嘉棣玛蒂尔德桃红葡萄酒' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '颜色很漂亮，树莓和花香轻松易饮，冰镇后特别适合下午茶。'
      AND existing.tenant_id = 1
  );

UPDATE product_comment c
JOIN product_spu spu ON spu.id = c.spu_id AND spu.deleted = 0 AND spu.tenant_id = 1
SET c.reply_status = 1, c.reply_user_id = 1,
    c.reply_content = '谢谢你喜欢这份桃红的轻盈风味。搭配芝士、冷切肉或一份下午茶小点，都很合适。', c.reply_time = NOW(),
    c.updater = 'demo-comment-seed', c.update_time = NOW()
WHERE spu.name = '木桐嘉棣玛蒂尔德桃红葡萄酒'
  AND c.content = '颜色很漂亮，树莓和花香轻松易饮，冰镇后特别适合下午茶。'
  AND c.user_id = 0 AND c.deleted = 0 AND c.tenant_id = 1
  AND COALESCE(c.reply_status, 0) = 0;

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '今日宜小酌', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '桃红口感清爽，甜度不腻，搭配芝士和冷切肉很合适。', '[]', 0, NULL, NULL, NULL, 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '木桐嘉棣玛蒂尔德桃红葡萄酒' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '桃红口感清爽，甜度不腻，搭配芝士和冷切肉很合适。'
      AND existing.tenant_id = 1
  );

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '山岚', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 4, 4, 5, '礼盒包装很细致，酒瓶颜值也高，送朋友很拿得出手。', '[]', 0, NULL, NULL, NULL, 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '木桐嘉棣玛蒂尔德桃红葡萄酒' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '礼盒包装很细致，酒瓶颜值也高，送朋友很拿得出手。'
      AND existing.tenant_id = 1
  );

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '葡萄藤下', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '气泡细腻持久，开瓶有青苹果和烤面包香，庆祝时刻很有仪式感。', JSON_ARRAY(sku.pic_url), 1, 1, '感谢你让酩悦陪伴值得庆祝的时刻。充分冰镇后气泡与香气表现更佳，愿每一次开瓶都有好心情。', NOW(), 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '酩悦皇室干型香槟' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '气泡细腻持久，开瓶有青苹果和烤面包香，庆祝时刻很有仪式感。'
      AND existing.tenant_id = 1
  );

UPDATE product_comment c
JOIN product_spu spu ON spu.id = c.spu_id AND spu.deleted = 0 AND spu.tenant_id = 1
SET c.reply_status = 1, c.reply_user_id = 1,
    c.reply_content = '感谢你让酩悦陪伴值得庆祝的时刻。充分冰镇后气泡与香气表现更佳，愿每一次开瓶都有好心情。', c.reply_time = NOW(),
    c.updater = 'demo-comment-seed', c.update_time = NOW()
WHERE spu.name = '酩悦皇室干型香槟'
  AND c.content = '气泡细腻持久，开瓶有青苹果和烤面包香，庆祝时刻很有仪式感。'
  AND c.user_id = 0 AND c.deleted = 0 AND c.tenant_id = 1
  AND COALESCE(c.reply_status, 0) = 0;

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '南枝', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '经典香槟风味，酸度和酒体平衡，搭配生蚝非常出色。', '[]', 0, NULL, NULL, NULL, 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '酩悦皇室干型香槟' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '经典香槟风味，酸度和酒体平衡，搭配生蚝非常出色。'
      AND existing.tenant_id = 1
  );

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '酒里有光', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '外包装保护得很好，瓶身完好，冰到合适温度后表现更棒。', '[]', 0, NULL, NULL, NULL, 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '酩悦皇室干型香槟' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '外包装保护得很好，瓶身完好，冰到合适温度后表现更棒。'
      AND existing.tenant_id = 1
  );

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '知味', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '黑莓和李子的果香浓郁，入口柔顺，单宁不突兀，日常配餐很轻松。', JSON_ARRAY(sku.pic_url), 1, 1, '谢谢你的餐酒搭配分享。稍作醒酒能让果香更舒展，搭配牛排或烤肉都很合适。', NOW(), 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '奔富寇兰山西拉赤霞珠红葡萄酒 2023' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '黑莓和李子的果香浓郁，入口柔顺，单宁不突兀，日常配餐很轻松。'
      AND existing.tenant_id = 1
  );

UPDATE product_comment c
JOIN product_spu spu ON spu.id = c.spu_id AND spu.deleted = 0 AND spu.tenant_id = 1
SET c.reply_status = 1, c.reply_user_id = 1,
    c.reply_content = '谢谢你的餐酒搭配分享。稍作醒酒能让果香更舒展，搭配牛排或烤肉都很合适。', c.reply_time = NOW(),
    c.updater = 'demo-comment-seed', c.update_time = NOW()
WHERE spu.name = '奔富寇兰山西拉赤霞珠红葡萄酒 2023'
  AND c.content = '黑莓和李子的果香浓郁，入口柔顺，单宁不突兀，日常配餐很轻松。'
  AND c.user_id = 0 AND c.deleted = 0 AND c.tenant_id = 1
  AND COALESCE(c.reply_status, 0) = 0;

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '慢慢来', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '醒酒二十分钟后香气更开，搭配牛排很合适，这个价位很满意。', '[]', 0, NULL, NULL, NULL, 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '奔富寇兰山西拉赤霞珠红葡萄酒 2023' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '醒酒二十分钟后香气更开，搭配牛排很合适，这个价位很满意。'
      AND existing.tenant_id = 1
  );

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '一杯日落', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 4, 4, 5, '酒标年份清晰，包装扎实，口感比预期更平衡，适合家庭聚餐。', '[]', 0, NULL, NULL, NULL, 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '奔富寇兰山西拉赤霞珠红葡萄酒 2023' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '酒标年份清晰，包装扎实，口感比预期更平衡，适合家庭聚餐。'
      AND existing.tenant_id = 1
  );

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '开瓶有礼', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '成熟的黑色果香里带一点香草气息，入口有层次，醒一会儿更柔顺。', JSON_ARRAY(sku.pic_url), 1, 1, '感谢你品味到酒中的香草与果香层次。适当醒酒会让口感更舒展，期待与你的下一顿聚餐相伴。', NOW(), 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '瑞格尔侯爵珍藏红葡萄酒' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '成熟的黑色果香里带一点香草气息，入口有层次，醒一会儿更柔顺。'
      AND existing.tenant_id = 1
  );

UPDATE product_comment c
JOIN product_spu spu ON spu.id = c.spu_id AND spu.deleted = 0 AND spu.tenant_id = 1
SET c.reply_status = 1, c.reply_user_id = 1,
    c.reply_content = '感谢你品味到酒中的香草与果香层次。适当醒酒会让口感更舒展，期待与你的下一顿聚餐相伴。', c.reply_time = NOW(),
    c.updater = 'demo-comment-seed', c.update_time = NOW()
WHERE spu.name = '瑞格尔侯爵珍藏红葡萄酒'
  AND c.content = '成熟的黑色果香里带一点香草气息，入口有层次，醒一会儿更柔顺。'
  AND c.user_id = 0 AND c.deleted = 0 AND c.tenant_id = 1
  AND COALESCE(c.reply_status, 0) = 0;

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '微醺食刻', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '珍藏款的桶香和果香融合得不错，配烤肉和硬奶酪都很搭。', '[]', 0, NULL, NULL, NULL, 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '瑞格尔侯爵珍藏红葡萄酒' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '珍藏款的桶香和果香融合得不错，配烤肉和硬奶酪都很搭。'
      AND existing.tenant_id = 1
  );

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '浅酌', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 4, 4, 5, '瓶身和包装都很有质感，聚餐带过去很合适，朋友评价也不错。', '[]', 0, NULL, NULL, NULL, 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '瑞格尔侯爵珍藏红葡萄酒' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '瓶身和包装都很有质感，聚餐带过去很合适，朋友评价也不错。'
      AND existing.tenant_id = 1
  );

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '林间晚餐', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '果香直接，口感柔顺，不需要复杂醒酒，作为日常波尔多餐酒很方便。', JSON_ARRAY(sku.pic_url), 1, 1, '谢谢认可。轻松易饮正是这款波尔多红的日常魅力，搭配意面、烤鸡或家常菜肴都很合适。', NOW(), 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '木桐嘉棣波尔多红葡萄酒' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '果香直接，口感柔顺，不需要复杂醒酒，作为日常波尔多餐酒很方便。'
      AND existing.tenant_id = 1
  );

UPDATE product_comment c
JOIN product_spu spu ON spu.id = c.spu_id AND spu.deleted = 0 AND spu.tenant_id = 1
SET c.reply_status = 1, c.reply_user_id = 1,
    c.reply_content = '谢谢认可。轻松易饮正是这款波尔多红的日常魅力，搭配意面、烤鸡或家常菜肴都很合适。', c.reply_time = NOW(),
    c.updater = 'demo-comment-seed', c.update_time = NOW()
WHERE spu.name = '木桐嘉棣波尔多红葡萄酒'
  AND c.content = '果香直接，口感柔顺，不需要复杂醒酒，作为日常波尔多餐酒很方便。'
  AND c.user_id = 0 AND c.deleted = 0 AND c.tenant_id = 1
  AND COALESCE(c.reply_status, 0) = 0;

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '橘子海', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 5, 5, 5, '黑加仑和李子的味道比较明显，单宁细腻，配意面和烤鸡都合适。', '[]', 0, NULL, NULL, NULL, 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '木桐嘉棣波尔多红葡萄酒' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '黑加仑和李子的味道比较明显，单宁细腻，配意面和烤鸡都合适。'
      AND existing.tenant_id = 1
  );

INSERT INTO product_comment (user_id, user_nickname, user_avatar, anonymous, order_id, order_item_id, spu_id, spu_name, sku_id, sku_pic_url, sku_properties, visible, scores, description_scores, benefit_scores, content, pic_urls, reply_status, reply_user_id, reply_content, reply_time, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 0, '小酒馆掌柜', '/static/img/shop/default_avatar.png', 0, NULL, NULL, spu.id, spu.name, sku.id, sku.pic_url, sku.properties, 1, 4, 4, 5, '价格友好，风味干净易饮，家里常备几瓶也不会觉得有负担。', '[]', 0, NULL, NULL, NULL, 'demo-comment-seed', NOW(), 'demo-comment-seed', NOW(), 0, 1
FROM product_spu spu
JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1
WHERE spu.name = '木桐嘉棣波尔多红葡萄酒' AND spu.deleted = 0 AND spu.tenant_id = 1
  AND NOT EXISTS (
    SELECT 1 FROM product_comment existing
    WHERE existing.spu_id = spu.id AND existing.content = '价格友好，风味干净易饮，家里常备几瓶也不会觉得有负担。'
      AND existing.tenant_id = 1
  );
