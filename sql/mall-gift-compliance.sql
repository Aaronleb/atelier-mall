-- 礼赠 + 成年确认（PRD A06/A09）
ALTER TABLE trade_order
  ADD COLUMN adult_confirmed bit(1) NOT NULL DEFAULT b'1' COMMENT '是否已成年确认',
  ADD COLUMN gift_flag bit(1) NOT NULL DEFAULT b'0' COMMENT '是否礼赠订单',
  ADD COLUMN gift_message varchar(200) DEFAULT NULL COMMENT '赠言',
  ADD COLUMN gift_claim_token varchar(64) DEFAULT NULL COMMENT '收礼领取令牌',
  ADD COLUMN gift_claim_status tinyint NOT NULL DEFAULT 0 COMMENT '领取状态：0 待领取 1 已填地址 2 已发货 3 已超时',
  ADD COLUMN gift_claim_time datetime DEFAULT NULL COMMENT '领取时间',
  ADD COLUMN gift_recipient_mobile varchar(20) DEFAULT NULL COMMENT '收礼人手机号';

CREATE INDEX idx_trade_order_gift_claim_token ON trade_order (gift_claim_token);
