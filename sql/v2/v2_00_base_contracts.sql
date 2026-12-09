-- ============================================================================
-- Wave 0 共享契约底座 DDL：V2 规则配置中心（mall_v2_rule_config）
-- 执行顺序：sql/v2/ 下第一个执行（v2_00 -> v2_01..v2_06）
-- ============================================================================

CREATE TABLE IF NOT EXISTS `mall_v2_rule_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `rule_key` varchar(128) NOT NULL COMMENT '规则唯一键',
  `oq_code` varchar(32) NOT NULL DEFAULT '' COMMENT '对应 PRD OQ 编号',
  `module_name` varchar(64) NOT NULL COMMENT '模块名：source/point/gift/referral/captain/compliance',
  `rule_name` varchar(128) NOT NULL COMMENT '规则展示名称',
  `rule_value_json` text NOT NULL COMMENT 'JSON 配置体',
  `frozen` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否已由甲方书面确认冻结（0=未冻结安全态 1=已冻结生效）',
  `public_visible` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否允许前台公开展示说明',
  `version` int NOT NULL DEFAULT 1 COMMENT '版本号',
  `remark` varchar(512) DEFAULT '' COMMENT '备注与变更说明',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rule_key_tenant` (`rule_key`, `tenant_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='V2 OQ 规则配置中心';

-- 幂等写入 Wave 0 默认规则种子。
-- 安全基线（评估 P0-2）：未经甲方书面确认的 OQ 规则一律 frozen=0；
-- 发放类规则（oq008 积分抵扣 / oq012 推荐积分 / oq015 团长佣金）在 frozen=0 时运行时拦截，不发放、不计佣、不抵扣。
-- 测试/演示环境需通过 PUT /admin-api/member/rule-config/freeze 显式冻结（仅沙箱，留痕）。
INSERT IGNORE INTO `mall_v2_rule_config`
  (`rule_key`, `oq_code`, `module_name`, `rule_name`, `rule_value_json`, `frozen`, `public_visible`, `version`, `remark`, `tenant_id`)
VALUES
  ('oq005.source.attribution', 'OQ-005', 'source', '会员来源首次/最近与归因优先级',
   '{"firstSourceImmutable":true,"attributionWindowDays":30,"priority":["captain","referral","product_entry","general_source"],"unknownLabel":"无法识别"}',
   b'0', b'0', 1, 'PRD FR-021 首次来源不覆盖，最近来源更新，无法识别单独标注', 1),

  ('oq008.point.deduct_rate', 'OQ-008', 'point', '积分抵扣兑换比例与门槛',
   '{"pointToCent":10,"minUsePoint":10,"maxDeductPercent":50,"defaultChecked":false,"roundingMode":"FLOOR"}',
   b'0', b'1', 1, 'PRD FR-041：1积分=0.1元(10分)，100积分=10元，默认不强制勾选', 1),

  ('oq009.point.refund_policy', 'OQ-009', 'point', '取消与部分退款积分冲正口径',
   '{"partialRefundMode":"PROPORTIONAL_BY_REFUND_PRICE","insufficientBalancePolicy":"RECORD_DEFICIT","deductOrderGiveOnRefund":true,"returnOrderUseOnRefund":true}',
   b'0', b'0', 1, 'PRD FR-052：区分使用积分退回与奖励积分扣回，余额不足记录差额', 1),

  ('oq010.point.budget_policy', 'OQ-010', 'point', '积分预算预警与超预算策略',
   '{"onExceed":"WARN_AND_RECORD","warnThresholdPercent":80,"manualAdjustRequireReason":true,"manualAdjustDoubleConfirm":true}',
   b'0', b'0', 1, 'PRD OQ-010 备选预案：未确认硬阻断前仅预警留痕，不阻断正常交易', 1),

  ('oq011.gift.policy', 'OQ-011', 'gift', '社交送礼有效期、价格展示与积分归属',
   '{"expireHours":72,"autoRefundOnExpire":true,"showPriceToReceiver":false,"pointOwner":"PENDING_CONFIRM","requireAdultTip":true}',
   b'0', b'1', 1, 'PRD FR-063：未冻结前 pointOwner=PENDING_CONFIRM，不擅自发放礼赠积分', 1),

  ('oq012.referral.policy', 'OQ-012', 'referral', '普通会员单层推荐有效首购与积分规则',
   '{"singleLayerOnly":true,"minFirstOrderCent":100,"triggerStage":"PAID","rewardPoint":50,"deductOnFullRefund":true,"recheckOnPartialRefund":true}',
   b'0', b'1', 1, 'PRD FR-070..072：单层积分推荐，无现金佣金，支持退款扣回', 1),

  ('oq015.captain.commission_policy', 'OQ-015', 'captain', '团长单层推广佣金与提现规则',
   '{"singleLayerOnly":true,"commissionRatePercent":10,"calcBase":"PAY_PRICE","settleStage":"PAID","minWithdrawCent":100,"maxWithdrawCent":500000,"requireRealTransferForSuccess":true}',
   b'0', b'1', 1, 'PRD FR-080..082：团长单层佣金，真实转账前不冒充已到账', 1),

  ('oq001.compliance.policy', 'OQ-001', 'compliance', '品牌合规与酒类成年确认配置',
   '{"brandName":"杯间酒里","adultConfirmRequired":true,"adultConfirmText":"我已年满18周岁，已阅读并同意《用户协议》与《隐私政策》","agreementVersion":"V2.0","privacyVersion":"V2.0"}',
   b'1', b'1', 1, 'PRD 酒类合规与隐私告知基线', 1);
