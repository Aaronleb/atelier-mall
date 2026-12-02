-- 店铺配置（PRD A20）：闪屏 / 品牌故事 / 搜索热词 / 客服企微码
CREATE TABLE IF NOT EXISTS trade_shop_config (
  id bigint NOT NULL AUTO_INCREMENT,
  splash_enabled bit(1) NOT NULL DEFAULT b'0' COMMENT '是否开启闪屏',
  splash_image varchar(500) DEFAULT NULL COMMENT '闪屏图片',
  splash_story varchar(500) DEFAULT NULL COMMENT '闪屏可跳转的品牌故事内容',
  brand_story text COMMENT '品牌故事（富文本）',
  search_hot_words varchar(500) DEFAULT NULL COMMENT '搜索热词，逗号分隔',
  kefu_qrcode varchar(500) DEFAULT NULL COMMENT '客服/企微二维码图片',
  kefu_wecom varchar(100) DEFAULT NULL COMMENT '企业微信客服号',
  creator varchar(64) DEFAULT '', create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater varchar(64) DEFAULT '', update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted bit(1) NOT NULL DEFAULT b'0', tenant_id bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='店铺配置';

INSERT INTO trade_shop_config (splash_enabled, search_hot_words, brand_story, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT b'0', '威士忌,干红,礼盒,商务宴请,单一麦芽', '品牌始于 2016 年，坚持小批次甄选与可追溯产区，只为把值得收藏的风味带到你的餐桌。', '1', NOW(), '1', NOW(), b'0', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM trade_shop_config WHERE deleted = 0);
