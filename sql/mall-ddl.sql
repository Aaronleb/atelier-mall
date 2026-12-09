-- generated 112 tables

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `member_address`;
CREATE TABLE `member_address` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `name` varchar(255) COMMENT 'name',
  `mobile` varchar(255) COMMENT 'mobile',
  `area_id` bigint COMMENT 'areaId',
  `detail_address` varchar(4096) COMMENT 'detailAddress',
  `default_status` bit(1) COMMENT 'defaultStatus',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_follow_record`;
CREATE TABLE `member_follow_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `content` varchar(4096) COMMENT 'content',
  `operator_id` bigint COMMENT 'operatorId',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_data_audit_log`;
CREATE TABLE `member_data_audit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `action_type` varchar(255) COMMENT 'actionType',
  `operator_id` bigint COMMENT 'operatorId',
  `query_params_json` varchar(4096) COMMENT 'queryParamsJson',
  `field_scope` varchar(255) COMMENT 'fieldScope',
  `record_count` int COMMENT 'recordCount',
  `result_status` varchar(255) COMMENT 'resultStatus',
  `remark` varchar(4096) COMMENT 'remark',
  `operate_time` datetime COMMENT 'operateTime',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_consent_log`;
CREATE TABLE `member_consent_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `agreement_version` varchar(255) COMMENT 'agreementVersion',
  `privacy_version` varchar(255) COMMENT 'privacyVersion',
  `adult_confirmed` bit(1) COMMENT 'adultConfirmed',
  `consent_scene` varchar(255) COMMENT 'consentScene',
  `consent_time` datetime COMMENT 'consentTime',
  `ip` varchar(255) COMMENT 'ip',
  `terminal` int COMMENT 'terminal',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_config`;
CREATE TABLE `member_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `point_trade_deduct_enable` bit(1) COMMENT 'pointTradeDeductEnable',
  `point_trade_deduct_unit_price` int COMMENT 'pointTradeDeductUnitPrice',
  `point_trade_deduct_max_price` int COMMENT 'pointTradeDeductMaxPrice',
  `point_trade_give_point` int COMMENT 'pointTradeGivePoint',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_group`;
CREATE TABLE `member_group` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `remark` varchar(4096) COMMENT 'remark',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_experience_record`;
CREATE TABLE `member_experience_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `biz_type` int COMMENT 'bizType',
  `biz_id` varchar(255) COMMENT 'bizId',
  `title` varchar(255) COMMENT 'title',
  `description` varchar(4096) COMMENT 'description',
  `experience` int COMMENT 'experience',
  `total_experience` int COMMENT 'totalExperience',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_level`;
CREATE TABLE `member_level` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `level` int COMMENT 'level',
  `experience` int COMMENT 'experience',
  `discount_percent` int COMMENT 'discountPercent',
  `icon` varchar(1024) COMMENT 'icon',
  `background_url` varchar(1024) COMMENT 'backgroundUrl',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_level_record`;
CREATE TABLE `member_level_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `level_id` bigint COMMENT 'levelId',
  `level` int COMMENT 'level',
  `discount_percent` int COMMENT 'discountPercent',
  `experience` int COMMENT 'experience',
  `user_experience` int COMMENT 'userExperience',
  `remark` varchar(4096) COMMENT 'remark',
  `description` varchar(4096) COMMENT 'description',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_marketing_plan`;
CREATE TABLE `trade_marketing_plan` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `plan_date` date COMMENT 'planDate',
  `theme` varchar(255) COMMENT 'theme',
  `channel` varchar(255) COMMENT 'channel',
  `target_tag_ids` varchar(1024) COMMENT 'targetTagIds',
  `exclude_tag_ids` varchar(1024) COMMENT 'excludeTagIds',
  `goods` varchar(255) COMMENT 'goods',
  `benefit` varchar(255) COMMENT 'benefit',
  `owner` varchar(255) COMMENT 'owner',
  `status` int COMMENT 'status',
  `remark` varchar(4096) COMMENT 'remark',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_marketing_record`;
CREATE TABLE `trade_marketing_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `plan_id` bigint COMMENT 'planId',
  `audience_count` int COMMENT 'audienceCount',
  `audience_user_ids` varchar(1024) COMMENT 'audienceUserIds',
  `sent_count` int COMMENT 'sentCount',
  `feedback_count` int COMMENT 'feedbackCount',
  `coupon_take_count` int COMMENT 'couponTakeCount',
  `order_count` int COMMENT 'orderCount',
  `executed_at` datetime COMMENT 'executedAt',
  `remark` varchar(4096) COMMENT 'remark',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_point_budget`;
CREATE TABLE `member_point_budget` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `budget_name` varchar(255) COMMENT 'budgetName',
  `period_type` varchar(255) COMMENT 'periodType',
  `period_key` varchar(255) COMMENT 'periodKey',
  `start_time` datetime COMMENT 'startTime',
  `end_time` datetime COMMENT 'endTime',
  `total_budget` int COMMENT 'totalBudget',
  `used_budget` int COMMENT 'usedBudget',
  `warn_threshold_percent` int COMMENT 'warnThresholdPercent',
  `exceed_policy` varchar(255) COMMENT 'exceedPolicy',
  `status` int COMMENT 'status',
  `warn_triggered` bit(1) COMMENT 'warnTriggered',
  `exceed_count` int COMMENT 'exceedCount',
  `last_warn_time` datetime COMMENT 'lastWarnTime',
  `remark` varchar(4096) COMMENT 'remark',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_point_deficit_log`;
CREATE TABLE `member_point_deficit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `order_id` bigint COMMENT 'orderId',
  `after_sale_id` bigint COMMENT 'afterSaleId',
  `biz_type` int COMMENT 'bizType',
  `idempotent_key` varchar(255) COMMENT 'idempotentKey',
  `expected_deduct_point` int COMMENT 'expectedDeductPoint',
  `actual_deduct_point` int COMMENT 'actualDeductPoint',
  `deficit_point` int COMMENT 'deficitPoint',
  `status` int COMMENT 'status',
  `remark` varchar(4096) COMMENT 'remark',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_point_manual_adjust_log`;
CREATE TABLE `member_point_manual_adjust_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `adjust_point` int COMMENT 'adjustPoint',
  `before_point` int COMMENT 'beforePoint',
  `after_point` int COMMENT 'afterPoint',
  `reason` varchar(255) COMMENT 'reason',
  `voucher_desc` varchar(255) COMMENT 'voucherDesc',
  `operator_id` bigint COMMENT 'operatorId',
  `operator_name` varchar(255) COMMENT 'operatorName',
  `point_record_id` bigint COMMENT 'pointRecordId',
  `status` int COMMENT 'status',
  `fail_reason` varchar(255) COMMENT 'failReason',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_point_record`;
CREATE TABLE `member_point_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `biz_id` varchar(255) COMMENT 'bizId',
  `biz_type` int COMMENT 'bizType',
  `title` varchar(255) COMMENT 'title',
  `description` varchar(4096) COMMENT 'description',
  `point` int COMMENT 'point',
  `total_point` int COMMENT 'totalPoint',
  `idempotent_key` varchar(255) COMMENT 'idempotentKey',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_point_reward_rule`;
CREATE TABLE `member_point_reward_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `scene_code` varchar(255) COMMENT 'sceneCode',
  `scene_name` varchar(255) COMMENT 'sceneName',
  `reward_point` int COMMENT 'rewardPoint',
  `per_user_limit` int COMMENT 'perUserLimit',
  `stackable` bit(1) COMMENT 'stackable',
  `effective_start_time` datetime COMMENT 'effectiveStartTime',
  `effective_end_time` datetime COMMENT 'effectiveEndTime',
  `status` int COMMENT 'status',
  `version` int COMMENT 'version',
  `change_audit_remark` varchar(4096) COMMENT 'changeAuditRemark',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `mall_product_entry`;
CREATE TABLE `mall_product_entry` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `channel_code` varchar(255) COMMENT 'channelCode',
  `spu_id` bigint COMMENT 'spuId',
  `spu_name` varchar(255) COMMENT 'spuName',
  `status` int COMMENT 'status',
  `start_time` datetime COMMENT 'startTime',
  `end_time` datetime COMMENT 'endTime',
  `remark` varchar(4096) COMMENT 'remark',
  `change_history_json` varchar(4096) COMMENT 'changeHistoryJson',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `mall_product_entry_event`;
CREATE TABLE `mall_product_entry_event` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `entry_id` bigint COMMENT 'entryId',
  `channel_code` varchar(255) COMMENT 'channelCode',
  `spu_id` bigint COMMENT 'spuId',
  `event_type` varchar(255) COMMENT 'eventType',
  `visitor_id` varchar(255) COMMENT 'visitorId',
  `user_id` bigint COMMENT 'userId',
  `order_id` bigint COMMENT 'orderId',
  `pay_price` int COMMENT 'payPrice',
  `recognize_status` varchar(255) COMMENT 'recognizeStatus',
  `event_time` datetime COMMENT 'eventTime',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_profile_answer`;
CREATE TABLE `member_profile_answer` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `question_id` bigint COMMENT 'questionId',
  `option_ids` varchar(1024) COMMENT 'optionIds',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_profile_option`;
CREATE TABLE `member_profile_option` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `question_id` bigint COMMENT 'questionId',
  `label` varchar(255) COMMENT 'label',
  `value` varchar(255) COMMENT 'value',
  `tag_id` bigint COMMENT 'tagId',
  `sort` int COMMENT 'sort',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_profile_question`;
CREATE TABLE `member_profile_question` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `title` varchar(255) COMMENT 'title',
  `type` int COMMENT 'type',
  `stage` int COMMENT 'stage',
  `purpose` varchar(255) COMMENT 'purpose',
  `collect_entry` varchar(255) COMMENT 'collectEntry',
  `required` bit(1) COMMENT 'required',
  `allow_third_party_sync` bit(1) COMMENT 'allowThirdPartySync',
  `third_party_field_key` varchar(255) COMMENT 'thirdPartyFieldKey',
  `field_version` int COMMENT 'fieldVersion',
  `sort` int COMMENT 'sort',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `mall_v2_rule_config`;
CREATE TABLE `mall_v2_rule_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `rule_key` varchar(255) COMMENT 'ruleKey',
  `oq_code` varchar(255) COMMENT 'oqCode',
  `module_name` varchar(255) COMMENT 'moduleName',
  `rule_name` varchar(255) COMMENT 'ruleName',
  `rule_value_json` varchar(4096) COMMENT 'ruleValueJson',
  `frozen` bit(1) COMMENT 'frozen',
  `public_visible` bit(1) COMMENT 'publicVisible',
  `version` int COMMENT 'version',
  `remark` varchar(4096) COMMENT 'remark',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_sign_in_config`;
CREATE TABLE `member_sign_in_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `day` int COMMENT 'day',
  `point` int COMMENT 'point',
  `experience` int COMMENT 'experience',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_sign_in_record`;
CREATE TABLE `member_sign_in_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `day` int COMMENT 'day',
  `point` int COMMENT 'point',
  `experience` int COMMENT 'experience',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_source`;
CREATE TABLE `member_source` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `code` varchar(255) COMMENT 'code',
  `type` int COMMENT 'type',
  `description` varchar(4096) COMMENT 'description',
  `start_time` datetime COMMENT 'startTime',
  `end_time` datetime COMMENT 'endTime',
  `sort` int COMMENT 'sort',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_source_visit_log`;
CREATE TABLE `member_source_visit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `visitor_id` varchar(255) COMMENT 'visitorId',
  `user_id` bigint COMMENT 'userId',
  `source_id` bigint COMMENT 'sourceId',
  `source_code` varchar(255) COMMENT 'sourceCode',
  `entry_type` varchar(255) COMMENT 'entryType',
  `spu_id` bigint COMMENT 'spuId',
  `recognize_status` varchar(255) COMMENT 'recognizeStatus',
  `unknown_reason` varchar(255) COMMENT 'unknownReason',
  `bind_status` int COMMENT 'bindStatus',
  `visit_time` datetime COMMENT 'visitTime',
  `ip` varchar(255) COMMENT 'ip',
  `terminal` int COMMENT 'terminal',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_tag`;
CREATE TABLE `member_tag` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `group_id` bigint COMMENT 'groupId',
  `source_type` int COMMENT 'sourceType',
  `status` int COMMENT 'status',
  `sort` int COMMENT 'sort',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_tag_group`;
CREATE TABLE `member_tag_group` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `source_type` int COMMENT 'sourceType',
  `sort` int COMMENT 'sort',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_user_tag`;
CREATE TABLE `member_user_tag` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `tag_id` bigint COMMENT 'tagId',
  `source_type` int COMMENT 'sourceType',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_third_party_sync_log`;
CREATE TABLE `member_third_party_sync_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `masked_user_key` varchar(255) COMMENT 'maskedUserKey',
  `biz_event` varchar(255) COMMENT 'bizEvent',
  `field_version` int COMMENT 'fieldVersion',
  `payload_summary` varchar(255) COMMENT 'payloadSummary',
  `sync_status` varchar(255) COMMENT 'syncStatus',
  `retryable` bit(1) COMMENT 'retryable',
  `retry_count` int COMMENT 'retryCount',
  `error_code` varchar(255) COMMENT 'errorCode',
  `error_msg` varchar(255) COMMENT 'errorMsg',
  `external_id` varchar(255) COMMENT 'externalId',
  `idempotent_key` varchar(255) COMMENT 'idempotentKey',
  `last_sync_time` datetime COMMENT 'lastSyncTime',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_user`;
CREATE TABLE `member_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `mobile` varchar(255) COMMENT 'mobile',
  `email` varchar(255) COMMENT 'email',
  `password` varchar(255) COMMENT 'password',
  `status` int COMMENT 'status',
  `register_ip` varchar(255) COMMENT 'registerIp',
  `register_terminal` int COMMENT 'registerTerminal',
  `login_ip` varchar(255) COMMENT 'loginIp',
  `login_date` datetime COMMENT 'loginDate',
  `nickname` varchar(255) COMMENT 'nickname',
  `introduction` varchar(255) COMMENT 'introduction',
  `avatar` varchar(255) COMMENT 'avatar',
  `name` varchar(255) COMMENT 'name',
  `sex` int COMMENT 'sex',
  `birthday` datetime COMMENT 'birthday',
  `area_id` int COMMENT 'areaId',
  `mark` varchar(255) COMMENT 'mark',
  `point` int COMMENT 'point',
  `tag_ids` varchar(1024) COMMENT 'tagIds',
  `level_id` bigint COMMENT 'levelId',
  `experience` int COMMENT 'experience',
  `group_id` bigint COMMENT 'groupId',
  `source_id` bigint COMMENT 'sourceId',
  `first_source_code` varchar(255) COMMENT 'firstSourceCode',
  `last_source_id` bigint COMMENT 'lastSourceId',
  `last_source_code` varchar(255) COMMENT 'lastSourceCode',
  `last_source_time` datetime COMMENT 'lastSourceTime',
  `source_unknown_reason` varchar(255) COMMENT 'sourceUnknownReason',
  `source_type` int COMMENT 'sourceType',
  `source_scene` varchar(255) COMMENT 'sourceScene',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_wecom_config`;
CREATE TABLE `member_wecom_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `enabled` bit(1) COMMENT 'enabled',
  `corpid` varchar(255) COMMENT 'corpid',
  `agent_id` varchar(255) COMMENT 'agentId',
  `secret` varchar(255) COMMENT 'secret',
  `sync_tags` bit(1) COMMENT 'syncTags',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_wecom_contact`;
CREATE TABLE `member_wecom_contact` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `external_userid` varchar(255) COMMENT 'externalUserid',
  `follow_user_id` varchar(255) COMMENT 'followUserId',
  `status` int COMMENT 'status',
  `last_sync_time` datetime COMMENT 'lastSyncTime',
  `remark` varchar(4096) COMMENT 'remark',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `member_wecom_sync_log`;
CREATE TABLE `member_wecom_sync_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `type` int COMMENT 'type',
  `user_id` bigint COMMENT 'userId',
  `detail` varchar(4096) COMMENT 'detail',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `pay_app`;
CREATE TABLE `pay_app` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `app_key` varchar(255) COMMENT 'appKey',
  `name` varchar(255) COMMENT 'name',
  `status` int COMMENT 'status',
  `remark` varchar(4096) COMMENT 'remark',
  `order_notify_url` varchar(1024) COMMENT 'orderNotifyUrl',
  `refund_notify_url` varchar(1024) COMMENT 'refundNotifyUrl',
  `transfer_notify_url` varchar(1024) COMMENT 'transferNotifyUrl',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `pay_channel`;
CREATE TABLE `pay_channel` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `code` varchar(255) COMMENT 'code',
  `status` int COMMENT 'status',
  `fee_rate` double COMMENT 'feeRate',
  `remark` varchar(4096) COMMENT 'remark',
  `app_id` bigint COMMENT 'appId',
  `config` varchar(4096) COMMENT 'config',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `pay_demo_order`;
CREATE TABLE `pay_demo_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `spu_id` bigint COMMENT 'spuId',
  `spu_name` varchar(255) COMMENT 'spuName',
  `price` int COMMENT 'price',
  `pay_status` bit(1) COMMENT 'payStatus',
  `pay_order_id` bigint COMMENT 'payOrderId',
  `pay_time` datetime COMMENT 'payTime',
  `pay_channel_code` varchar(255) COMMENT 'payChannelCode',
  `pay_refund_id` bigint COMMENT 'payRefundId',
  `refund_price` int COMMENT 'refundPrice',
  `refund_time` datetime COMMENT 'refundTime',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `pay_demo_withdraw`;
CREATE TABLE `pay_demo_withdraw` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `subject` varchar(255) COMMENT 'subject',
  `price` int COMMENT 'price',
  `user_account` varchar(255) COMMENT 'userAccount',
  `user_name` varchar(255) COMMENT 'userName',
  `type` int COMMENT 'type',
  `status` int COMMENT 'status',
  `pay_transfer_id` bigint COMMENT 'payTransferId',
  `transfer_channel_code` varchar(255) COMMENT 'transferChannelCode',
  `transfer_time` datetime COMMENT 'transferTime',
  `transfer_error_msg` varchar(255) COMMENT 'transferErrorMsg',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `pay_notify_log`;
CREATE TABLE `pay_notify_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `task_id` bigint COMMENT 'taskId',
  `notify_times` int COMMENT 'notifyTimes',
  `response` varchar(255) COMMENT 'response',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `pay_notify_task`;
CREATE TABLE `pay_notify_task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `app_id` bigint COMMENT 'appId',
  `type` int COMMENT 'type',
  `data_id` bigint COMMENT 'dataId',
  `merchant_order_id` varchar(255) COMMENT 'merchantOrderId',
  `merchant_refund_id` varchar(255) COMMENT 'merchantRefundId',
  `merchant_transfer_id` varchar(255) COMMENT 'merchantTransferId',
  `status` int COMMENT 'status',
  `next_notify_time` datetime COMMENT 'nextNotifyTime',
  `last_execute_time` datetime COMMENT 'lastExecuteTime',
  `notify_times` int COMMENT 'notifyTimes',
  `max_notify_times` int COMMENT 'maxNotifyTimes',
  `notify_url` varchar(1024) COMMENT 'notifyUrl',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `pay_order`;
CREATE TABLE `pay_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `app_id` bigint COMMENT 'appId',
  `channel_id` bigint COMMENT 'channelId',
  `channel_code` varchar(255) COMMENT 'channelCode',
  `user_id` bigint COMMENT 'userId',
  `user_type` int COMMENT 'userType',
  `merchant_order_id` varchar(255) COMMENT 'merchantOrderId',
  `subject` varchar(255) COMMENT 'subject',
  `body` varchar(255) COMMENT 'body',
  `notify_url` varchar(1024) COMMENT 'notifyUrl',
  `price` int COMMENT 'price',
  `channel_fee_rate` double COMMENT 'channelFeeRate',
  `channel_fee_price` int COMMENT 'channelFeePrice',
  `status` int COMMENT 'status',
  `user_ip` varchar(255) COMMENT 'userIp',
  `expire_time` datetime COMMENT 'expireTime',
  `success_time` datetime COMMENT 'successTime',
  `extension_id` bigint COMMENT 'extensionId',
  `no` varchar(255) COMMENT 'no',
  `refund_price` int COMMENT 'refundPrice',
  `channel_user_id` varchar(255) COMMENT 'channelUserId',
  `channel_order_no` varchar(255) COMMENT 'channelOrderNo',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `pay_order_extension`;
CREATE TABLE `pay_order_extension` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `no` varchar(255) COMMENT 'no',
  `order_id` bigint COMMENT 'orderId',
  `channel_id` bigint COMMENT 'channelId',
  `channel_code` varchar(255) COMMENT 'channelCode',
  `user_ip` varchar(255) COMMENT 'userIp',
  `status` int COMMENT 'status',
  `channel_extras` json COMMENT 'channelExtras',
  `channel_error_code` varchar(255) COMMENT 'channelErrorCode',
  `channel_error_msg` varchar(255) COMMENT 'channelErrorMsg',
  `channel_notify_data` varchar(255) COMMENT 'channelNotifyData',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `pay_refund`;
CREATE TABLE `pay_refund` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `no` varchar(255) COMMENT 'no',
  `app_id` bigint COMMENT 'appId',
  `channel_id` bigint COMMENT 'channelId',
  `channel_code` varchar(255) COMMENT 'channelCode',
  `order_id` bigint COMMENT 'orderId',
  `order_no` varchar(255) COMMENT 'orderNo',
  `user_id` bigint COMMENT 'userId',
  `user_type` int COMMENT 'userType',
  `merchant_order_id` varchar(255) COMMENT 'merchantOrderId',
  `merchant_refund_id` varchar(255) COMMENT 'merchantRefundId',
  `notify_url` varchar(1024) COMMENT 'notifyUrl',
  `status` int COMMENT 'status',
  `pay_price` int COMMENT 'payPrice',
  `refund_price` int COMMENT 'refundPrice',
  `reason` varchar(255) COMMENT 'reason',
  `user_ip` varchar(255) COMMENT 'userIp',
  `channel_order_no` varchar(255) COMMENT 'channelOrderNo',
  `channel_refund_no` varchar(255) COMMENT 'channelRefundNo',
  `success_time` datetime COMMENT 'successTime',
  `channel_error_code` varchar(255) COMMENT 'channelErrorCode',
  `channel_error_msg` varchar(255) COMMENT 'channelErrorMsg',
  `channel_notify_data` varchar(255) COMMENT 'channelNotifyData',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `pay_transfer`;
CREATE TABLE `pay_transfer` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `no` varchar(255) COMMENT 'no',
  `app_id` bigint COMMENT 'appId',
  `channel_id` bigint COMMENT 'channelId',
  `channel_code` varchar(255) COMMENT 'channelCode',
  `user_id` bigint COMMENT 'userId',
  `user_type` int COMMENT 'userType',
  `merchant_transfer_id` varchar(255) COMMENT 'merchantTransferId',
  `subject` varchar(255) COMMENT 'subject',
  `price` int COMMENT 'price',
  `user_account` varchar(255) COMMENT 'userAccount',
  `user_name` varchar(255) COMMENT 'userName',
  `status` int COMMENT 'status',
  `success_time` datetime COMMENT 'successTime',
  `notify_url` varchar(1024) COMMENT 'notifyUrl',
  `user_ip` varchar(255) COMMENT 'userIp',
  `channel_extras` json COMMENT 'channelExtras',
  `channel_transfer_no` varchar(255) COMMENT 'channelTransferNo',
  `channel_error_code` varchar(255) COMMENT 'channelErrorCode',
  `channel_error_msg` varchar(255) COMMENT 'channelErrorMsg',
  `channel_notify_data` varchar(255) COMMENT 'channelNotifyData',
  `channel_package_info` varchar(255) COMMENT 'channelPackageInfo',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `pay_wallet`;
CREATE TABLE `pay_wallet` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `user_type` int COMMENT 'userType',
  `balance` int COMMENT 'balance',
  `freeze_price` int COMMENT 'freezePrice',
  `total_expense` int COMMENT 'totalExpense',
  `total_recharge` int COMMENT 'totalRecharge',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `pay_wallet_recharge`;
CREATE TABLE `pay_wallet_recharge` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `wallet_id` bigint COMMENT 'walletId',
  `total_price` int COMMENT 'totalPrice',
  `pay_price` int COMMENT 'payPrice',
  `bonus_price` int COMMENT 'bonusPrice',
  `package_id` bigint COMMENT 'packageId',
  `pay_status` bit(1) COMMENT 'payStatus',
  `pay_order_id` bigint COMMENT 'payOrderId',
  `pay_channel_code` varchar(255) COMMENT 'payChannelCode',
  `pay_time` datetime COMMENT 'payTime',
  `pay_refund_id` bigint COMMENT 'payRefundId',
  `refund_total_price` int COMMENT 'refundTotalPrice',
  `refund_pay_price` int COMMENT 'refundPayPrice',
  `refund_bonus_price` int COMMENT 'refundBonusPrice',
  `refund_time` datetime COMMENT 'refundTime',
  `refund_status` int COMMENT 'refundStatus',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `pay_wallet_recharge_package`;
CREATE TABLE `pay_wallet_recharge_package` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `pay_price` int COMMENT 'payPrice',
  `bonus_price` int COMMENT 'bonusPrice',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `pay_wallet_transaction`;
CREATE TABLE `pay_wallet_transaction` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `no` varchar(255) COMMENT 'no',
  `wallet_id` bigint COMMENT 'walletId',
  `biz_type` int COMMENT 'bizType',
  `biz_id` varchar(255) COMMENT 'bizId',
  `title` varchar(255) COMMENT 'title',
  `price` int COMMENT 'price',
  `balance` int COMMENT 'balance',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `product_brand`;
CREATE TABLE `product_brand` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `pic_url` varchar(1024) COMMENT 'picUrl',
  `sort` int COMMENT 'sort',
  `description` varchar(4096) COMMENT 'description',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `product_category`;
CREATE TABLE `product_category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `parent_id` bigint COMMENT 'parentId',
  `name` varchar(255) COMMENT 'name',
  `pic_url` varchar(1024) COMMENT 'picUrl',
  `sort` int COMMENT 'sort',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `product_comment`;
CREATE TABLE `product_comment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `user_nickname` varchar(255) COMMENT 'userNickname',
  `user_avatar` varchar(255) COMMENT 'userAvatar',
  `anonymous` bit(1) COMMENT 'anonymous',
  `order_id` bigint COMMENT 'orderId',
  `order_item_id` bigint COMMENT 'orderItemId',
  `spu_id` bigint COMMENT 'spuId',
  `spu_name` varchar(255) COMMENT 'spuName',
  `sku_id` bigint COMMENT 'skuId',
  `sku_pic_url` varchar(1024) COMMENT 'skuPicUrl',
  `sku_properties` json COMMENT 'skuProperties',
  `visible` bit(1) COMMENT 'visible',
  `scores` int COMMENT 'scores',
  `description_scores` int COMMENT 'descriptionScores',
  `benefit_scores` int COMMENT 'benefitScores',
  `content` varchar(4096) COMMENT 'content',
  `pic_urls` json COMMENT 'picUrls',
  `reply_status` bit(1) COMMENT 'replyStatus',
  `reply_user_id` bigint COMMENT 'replyUserId',
  `reply_content` varchar(4096) COMMENT 'replyContent',
  `reply_time` datetime COMMENT 'replyTime',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `product_favorite`;
CREATE TABLE `product_favorite` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `spu_id` bigint COMMENT 'spuId',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `product_browse_history`;
CREATE TABLE `product_browse_history` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `spu_id` bigint COMMENT 'spuId',
  `user_id` bigint COMMENT 'userId',
  `user_deleted` bit(1) COMMENT 'userDeleted',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `product_property`;
CREATE TABLE `product_property` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `remark` varchar(4096) COMMENT 'remark',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `product_property_value`;
CREATE TABLE `product_property_value` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `property_id` bigint COMMENT 'propertyId',
  `name` varchar(255) COMMENT 'name',
  `remark` varchar(4096) COMMENT 'remark',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `product_sku`;
CREATE TABLE `product_sku` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `spu_id` bigint COMMENT 'spuId',
  `properties` json COMMENT 'properties',
  `price` int COMMENT 'price',
  `market_price` int COMMENT 'marketPrice',
  `cost_price` int COMMENT 'costPrice',
  `bar_code` varchar(255) COMMENT 'barCode',
  `pic_url` varchar(1024) COMMENT 'picUrl',
  `stock` int COMMENT 'stock',
  `weight` double COMMENT 'weight',
  `volume` double COMMENT 'volume',
  `first_brokerage_price` int COMMENT 'firstBrokeragePrice',
  `second_brokerage_price` int COMMENT 'secondBrokeragePrice',
  `sales_count` int COMMENT 'salesCount',
  `property_id` bigint COMMENT 'propertyId',
  `property_name` varchar(4096) COMMENT 'propertyName',
  `value_id` bigint COMMENT 'valueId',
  `value_name` varchar(255) COMMENT 'valueName',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `product_spu`;
CREATE TABLE `product_spu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `keyword` varchar(255) COMMENT 'keyword',
  `introduction` varchar(255) COMMENT 'introduction',
  `description` varchar(4096) COMMENT 'description',
  `category_id` bigint COMMENT 'categoryId',
  `brand_id` bigint COMMENT 'brandId',
  `pic_url` varchar(1024) COMMENT 'picUrl',
  `slider_pic_urls` json COMMENT 'sliderPicUrls',
  `sort` int COMMENT 'sort',
  `status` int COMMENT 'status',
  `spec_type` bit(1) COMMENT 'specType',
  `price` int COMMENT 'price',
  `market_price` int COMMENT 'marketPrice',
  `cost_price` int COMMENT 'costPrice',
  `stock` int COMMENT 'stock',
  `delivery_types` varchar(1024) COMMENT 'deliveryTypes',
  `delivery_template_id` bigint COMMENT 'deliveryTemplateId',
  `give_integral` int COMMENT 'giveIntegral',
  `sub_commission_type` bit(1) COMMENT 'subCommissionType',
  `sales_count` int COMMENT 'salesCount',
  `virtual_sales_count` int COMMENT 'virtualSalesCount',
  `browse_count` int COMMENT 'browseCount',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_article_category`;
CREATE TABLE `promotion_article_category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `pic_url` varchar(1024) COMMENT 'picUrl',
  `status` int COMMENT 'status',
  `sort` int COMMENT 'sort',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_article`;
CREATE TABLE `promotion_article` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `category_id` bigint COMMENT 'categoryId',
  `spu_id` bigint COMMENT 'spuId',
  `title` varchar(255) COMMENT 'title',
  `author` varchar(255) COMMENT 'author',
  `pic_url` varchar(1024) COMMENT 'picUrl',
  `introduction` varchar(255) COMMENT 'introduction',
  `browse_count` int COMMENT 'browseCount',
  `sort` int COMMENT 'sort',
  `status` int COMMENT 'status',
  `recommend_hot` bit(1) COMMENT 'recommendHot',
  `recommend_banner` bit(1) COMMENT 'recommendBanner',
  `content` varchar(4096) COMMENT 'content',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_banner`;
CREATE TABLE `promotion_banner` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `title` varchar(255) COMMENT 'title',
  `url` varchar(1024) COMMENT 'url',
  `pic_url` varchar(1024) COMMENT 'picUrl',
  `sort` int COMMENT 'sort',
  `status` int COMMENT 'status',
  `position` int COMMENT 'position',
  `memo` varchar(255) COMMENT 'memo',
  `browse_count` int COMMENT 'browseCount',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_bargain_activity`;
CREATE TABLE `promotion_bargain_activity` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `start_time` datetime COMMENT 'startTime',
  `end_time` datetime COMMENT 'endTime',
  `status` int COMMENT 'status',
  `spu_id` bigint COMMENT 'spuId',
  `sku_id` bigint COMMENT 'skuId',
  `bargain_first_price` int COMMENT 'bargainFirstPrice',
  `bargain_min_price` int COMMENT 'bargainMinPrice',
  `stock` int COMMENT 'stock',
  `total_stock` int COMMENT 'totalStock',
  `help_max_count` int COMMENT 'helpMaxCount',
  `bargain_count` int COMMENT 'bargainCount',
  `total_limit_count` int COMMENT 'totalLimitCount',
  `random_min_price` int COMMENT 'randomMinPrice',
  `random_max_price` int COMMENT 'randomMaxPrice',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_bargain_help`;
CREATE TABLE `promotion_bargain_help` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `activity_id` bigint COMMENT 'activityId',
  `record_id` bigint COMMENT 'recordId',
  `user_id` bigint COMMENT 'userId',
  `reduce_price` int COMMENT 'reducePrice',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_bargain_record`;
CREATE TABLE `promotion_bargain_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `activity_id` bigint COMMENT 'activityId',
  `spu_id` bigint COMMENT 'spuId',
  `sku_id` bigint COMMENT 'skuId',
  `bargain_first_price` int COMMENT 'bargainFirstPrice',
  `bargain_price` int COMMENT 'bargainPrice',
  `status` int COMMENT 'status',
  `end_time` datetime COMMENT 'endTime',
  `order_id` bigint COMMENT 'orderId',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_combination_activity`;
CREATE TABLE `promotion_combination_activity` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `spu_id` bigint COMMENT 'spuId',
  `total_limit_count` int COMMENT 'totalLimitCount',
  `single_limit_count` int COMMENT 'singleLimitCount',
  `start_time` datetime COMMENT 'startTime',
  `end_time` datetime COMMENT 'endTime',
  `user_size` int COMMENT 'userSize',
  `virtual_group` bit(1) COMMENT 'virtualGroup',
  `status` int COMMENT 'status',
  `limit_duration` int COMMENT 'limitDuration',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_combination_product`;
CREATE TABLE `promotion_combination_product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `activity_id` bigint COMMENT 'activityId',
  `spu_id` bigint COMMENT 'spuId',
  `sku_id` bigint COMMENT 'skuId',
  `combination_price` int COMMENT 'combinationPrice',
  `activity_status` int COMMENT 'activityStatus',
  `activity_start_time` datetime COMMENT 'activityStartTime',
  `activity_end_time` datetime COMMENT 'activityEndTime',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_combination_record`;
CREATE TABLE `promotion_combination_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `activity_id` bigint COMMENT 'activityId',
  `combination_price` int COMMENT 'combinationPrice',
  `spu_id` bigint COMMENT 'spuId',
  `spu_name` varchar(255) COMMENT 'spuName',
  `pic_url` varchar(1024) COMMENT 'picUrl',
  `sku_id` bigint COMMENT 'skuId',
  `count` int COMMENT 'count',
  `user_id` bigint COMMENT 'userId',
  `nickname` varchar(255) COMMENT 'nickname',
  `avatar` varchar(255) COMMENT 'avatar',
  `head_id` bigint COMMENT 'headId',
  `status` int COMMENT 'status',
  `order_id` bigint COMMENT 'orderId',
  `user_size` int COMMENT 'userSize',
  `user_count` int COMMENT 'userCount',
  `virtual_group` bit(1) COMMENT 'virtualGroup',
  `expire_time` datetime COMMENT 'expireTime',
  `start_time` datetime COMMENT 'startTime',
  `end_time` datetime COMMENT 'endTime',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_coupon`;
CREATE TABLE `promotion_coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `template_id` bigint COMMENT 'templateId',
  `name` varchar(255) COMMENT 'name',
  `status` int COMMENT 'status',
  `user_id` bigint COMMENT 'userId',
  `take_type` int COMMENT 'takeType',
  `use_price` int COMMENT 'usePrice',
  `valid_start_time` datetime COMMENT 'validStartTime',
  `valid_end_time` datetime COMMENT 'validEndTime',
  `product_scope` int COMMENT 'productScope',
  `product_scope_values` varchar(1024) COMMENT 'productScopeValues',
  `discount_type` int COMMENT 'discountType',
  `discount_percent` int COMMENT 'discountPercent',
  `discount_price` int COMMENT 'discountPrice',
  `discount_limit_price` int COMMENT 'discountLimitPrice',
  `use_order_id` bigint COMMENT 'useOrderId',
  `use_time` datetime COMMENT 'useTime',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_coupon_share`;
CREATE TABLE `promotion_coupon_share` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `template_id` bigint COMMENT 'templateId',
  `user_id` bigint COMMENT 'userId',
  `token` varchar(255) COMMENT 'token',
  `max_count` int COMMENT 'maxCount',
  `taken_count` int COMMENT 'takenCount',
  `expire_time` datetime COMMENT 'expireTime',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_coupon_template`;
CREATE TABLE `promotion_coupon_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `description` varchar(4096) COMMENT 'description',
  `status` int COMMENT 'status',
  `total_count` int COMMENT 'totalCount',
  `take_limit_count` int COMMENT 'takeLimitCount',
  `take_type` int COMMENT 'takeType',
  `use_price` int COMMENT 'usePrice',
  `product_scope` int COMMENT 'productScope',
  `product_scope_values` varchar(1024) COMMENT 'productScopeValues',
  `validity_type` int COMMENT 'validityType',
  `valid_start_time` datetime COMMENT 'validStartTime',
  `valid_end_time` datetime COMMENT 'validEndTime',
  `fixed_start_term` int COMMENT 'fixedStartTerm',
  `fixed_end_term` int COMMENT 'fixedEndTerm',
  `discount_type` int COMMENT 'discountType',
  `discount_percent` int COMMENT 'discountPercent',
  `discount_price` int COMMENT 'discountPrice',
  `discount_limit_price` int COMMENT 'discountLimitPrice',
  `take_count` int COMMENT 'takeCount',
  `use_count` int COMMENT 'useCount',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_discount_activity`;
CREATE TABLE `promotion_discount_activity` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `status` int COMMENT 'status',
  `start_time` datetime COMMENT 'startTime',
  `end_time` datetime COMMENT 'endTime',
  `remark` varchar(4096) COMMENT 'remark',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_discount_product`;
CREATE TABLE `promotion_discount_product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `activity_id` bigint COMMENT 'activityId',
  `spu_id` bigint COMMENT 'spuId',
  `sku_id` bigint COMMENT 'skuId',
  `discount_type` int COMMENT 'discountType',
  `discount_percent` int COMMENT 'discountPercent',
  `discount_price` int COMMENT 'discountPrice',
  `activity_name` varchar(255) COMMENT 'activityName',
  `activity_status` int COMMENT 'activityStatus',
  `activity_start_time` datetime COMMENT 'activityStartTime',
  `activity_end_time` datetime COMMENT 'activityEndTime',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_diy_page`;
CREATE TABLE `promotion_diy_page` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `template_id` bigint COMMENT 'templateId',
  `name` varchar(255) COMMENT 'name',
  `remark` varchar(4096) COMMENT 'remark',
  `preview_pic_urls` varchar(1024) COMMENT 'previewPicUrls',
  `property` varchar(4096) COMMENT 'property',
  `draft_property` varchar(4096) COMMENT 'draftProperty',
  `published_version` int COMMENT 'publishedVersion',
  `last_publish_time` datetime COMMENT 'lastPublishTime',
  `last_publisher` varchar(255) COMMENT 'lastPublisher',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_diy_publish_log`;
CREATE TABLE `promotion_diy_publish_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `page_id` bigint COMMENT 'pageId',
  `page_name` varchar(255) COMMENT 'pageName',
  `template_id` bigint COMMENT 'templateId',
  `action_type` varchar(255) COMMENT 'actionType',
  `operator_id` bigint COMMENT 'operatorId',
  `operator_name` varchar(255) COMMENT 'operatorName',
  `before_summary` varchar(255) COMMENT 'beforeSummary',
  `after_summary` varchar(255) COMMENT 'afterSummary',
  `target_check_passed` bit(1) COMMENT 'targetCheckPassed',
  `target_check_detail` varchar(4096) COMMENT 'targetCheckDetail',
  `publish_status` varchar(255) COMMENT 'publishStatus',
  `fail_reason` varchar(255) COMMENT 'failReason',
  `published_version` int COMMENT 'publishedVersion',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_diy_template`;
CREATE TABLE `promotion_diy_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `used` bit(1) COMMENT 'used',
  `used_time` datetime COMMENT 'usedTime',
  `remark` varchar(4096) COMMENT 'remark',
  `preview_pic_urls` varchar(1024) COMMENT 'previewPicUrls',
  `property` varchar(4096) COMMENT 'property',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_kefu_conversation`;
CREATE TABLE `promotion_kefu_conversation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `last_message_time` datetime COMMENT 'lastMessageTime',
  `last_message_content` varchar(4096) COMMENT 'lastMessageContent',
  `last_message_content_type` int COMMENT 'lastMessageContentType',
  `admin_pinned` bit(1) COMMENT 'adminPinned',
  `user_deleted` bit(1) COMMENT 'userDeleted',
  `admin_deleted` bit(1) COMMENT 'adminDeleted',
  `admin_unread_message_count` int COMMENT 'adminUnreadMessageCount',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_kefu_message`;
CREATE TABLE `promotion_kefu_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `conversation_id` bigint COMMENT 'conversationId',
  `sender_id` bigint COMMENT 'senderId',
  `sender_type` int COMMENT 'senderType',
  `receiver_id` bigint COMMENT 'receiverId',
  `receiver_type` int COMMENT 'receiverType',
  `content_type` int COMMENT 'contentType',
  `content` varchar(4096) COMMENT 'content',
  `read_status` bit(1) COMMENT 'readStatus',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_point_activity`;
CREATE TABLE `promotion_point_activity` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `spu_id` bigint COMMENT 'spuId',
  `status` int COMMENT 'status',
  `remark` varchar(4096) COMMENT 'remark',
  `sort` int COMMENT 'sort',
  `stock` int COMMENT 'stock',
  `total_stock` int COMMENT 'totalStock',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_point_product`;
CREATE TABLE `promotion_point_product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `activity_id` bigint COMMENT 'activityId',
  `spu_id` bigint COMMENT 'spuId',
  `sku_id` bigint COMMENT 'skuId',
  `count` int COMMENT 'count',
  `point` int COMMENT 'point',
  `price` int COMMENT 'price',
  `stock` int COMMENT 'stock',
  `activity_status` int COMMENT 'activityStatus',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_point_exchange_record`;
CREATE TABLE `promotion_point_exchange_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `rule_id` bigint COMMENT 'ruleId',
  `coupon_id` bigint COMMENT 'couponId',
  `coupon_template_id` bigint COMMENT 'couponTemplateId',
  `point_cost` int COMMENT 'pointCost',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_point_exchange_rule`;
CREATE TABLE `promotion_point_exchange_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `coupon_template_id` bigint COMMENT 'couponTemplateId',
  `coupon_name` varchar(255) COMMENT 'couponName',
  `point_cost` int COMMENT 'pointCost',
  `per_user_limit` int COMMENT 'perUserLimit',
  `sort` int COMMENT 'sort',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_reward_activity`;
CREATE TABLE `promotion_reward_activity` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `status` int COMMENT 'status',
  `start_time` datetime COMMENT 'startTime',
  `end_time` datetime COMMENT 'endTime',
  `remark` varchar(4096) COMMENT 'remark',
  `condition_type` int COMMENT 'conditionType',
  `product_scope` int COMMENT 'productScope',
  `product_scope_values` varchar(1024) COMMENT 'productScopeValues',
  `rules` json COMMENT 'rules',
  `limit` int COMMENT 'limit',
  `discount_price` int COMMENT 'discountPrice',
  `free_delivery` bit(1) COMMENT 'freeDelivery',
  `point` int COMMENT 'point',
  `give_coupon_template_counts` varchar(1024) COMMENT 'giveCouponTemplateCounts',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_seckill_activity`;
CREATE TABLE `promotion_seckill_activity` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `spu_id` bigint COMMENT 'spuId',
  `name` varchar(255) COMMENT 'name',
  `status` int COMMENT 'status',
  `remark` varchar(4096) COMMENT 'remark',
  `start_time` datetime COMMENT 'startTime',
  `end_time` datetime COMMENT 'endTime',
  `sort` int COMMENT 'sort',
  `config_ids` varchar(1024) COMMENT 'configIds',
  `total_limit_count` int COMMENT 'totalLimitCount',
  `single_limit_count` int COMMENT 'singleLimitCount',
  `stock` int COMMENT 'stock',
  `total_stock` int COMMENT 'totalStock',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_seckill_config`;
CREATE TABLE `promotion_seckill_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `start_time` varchar(255) COMMENT 'startTime',
  `end_time` varchar(255) COMMENT 'endTime',
  `slider_pic_urls` json COMMENT 'sliderPicUrls',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `promotion_seckill_product`;
CREATE TABLE `promotion_seckill_product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `activity_id` bigint COMMENT 'activityId',
  `config_ids` varchar(1024) COMMENT 'configIds',
  `spu_id` bigint COMMENT 'spuId',
  `sku_id` bigint COMMENT 'skuId',
  `seckill_price` int COMMENT 'seckillPrice',
  `stock` int COMMENT 'stock',
  `activity_status` int COMMENT 'activityStatus',
  `activity_start_time` datetime COMMENT 'activityStartTime',
  `activity_end_time` datetime COMMENT 'activityEndTime',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `product_statistics`;
CREATE TABLE `product_statistics` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `time` date COMMENT 'time',
  `spu_id` bigint COMMENT 'spuId',
  `browse_count` int COMMENT 'browseCount',
  `browse_user_count` int COMMENT 'browseUserCount',
  `favorite_count` int COMMENT 'favoriteCount',
  `cart_count` int COMMENT 'cartCount',
  `order_count` int COMMENT 'orderCount',
  `order_pay_count` int COMMENT 'orderPayCount',
  `order_pay_price` int COMMENT 'orderPayPrice',
  `after_sale_count` int COMMENT 'afterSaleCount',
  `after_sale_refund_price` int COMMENT 'afterSaleRefundPrice',
  `browse_convert_percent` int COMMENT 'browseConvertPercent',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_statistics`;
CREATE TABLE `trade_statistics` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `time` datetime COMMENT 'time',
  `order_create_count` int COMMENT 'orderCreateCount',
  `order_pay_count` int COMMENT 'orderPayCount',
  `order_pay_price` int COMMENT 'orderPayPrice',
  `after_sale_count` int COMMENT 'afterSaleCount',
  `after_sale_refund_price` int COMMENT 'afterSaleRefundPrice',
  `brokerage_settlement_price` int COMMENT 'brokerageSettlementPrice',
  `wallet_pay_price` int COMMENT 'walletPayPrice',
  `recharge_pay_count` int COMMENT 'rechargePayCount',
  `recharge_pay_price` int COMMENT 'rechargePayPrice',
  `recharge_refund_count` int COMMENT 'rechargeRefundCount',
  `recharge_refund_price` int COMMENT 'rechargeRefundPrice',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_after_sale`;
CREATE TABLE `trade_after_sale` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `no` varchar(255) COMMENT 'no',
  `status` int COMMENT 'status',
  `way` int COMMENT 'way',
  `type` int COMMENT 'type',
  `user_id` bigint COMMENT 'userId',
  `apply_reason` varchar(255) COMMENT 'applyReason',
  `apply_description` varchar(4096) COMMENT 'applyDescription',
  `apply_pic_urls` json COMMENT 'applyPicUrls',
  `order_id` bigint COMMENT 'orderId',
  `order_no` varchar(255) COMMENT 'orderNo',
  `order_item_id` bigint COMMENT 'orderItemId',
  `spu_id` bigint COMMENT 'spuId',
  `spu_name` varchar(255) COMMENT 'spuName',
  `sku_id` bigint COMMENT 'skuId',
  `properties` json COMMENT 'properties',
  `pic_url` varchar(1024) COMMENT 'picUrl',
  `count` int COMMENT 'count',
  `audit_time` datetime COMMENT 'auditTime',
  `audit_user_id` bigint COMMENT 'auditUserId',
  `audit_reason` varchar(255) COMMENT 'auditReason',
  `refund_price` int COMMENT 'refundPrice',
  `pay_refund_id` bigint COMMENT 'payRefundId',
  `refund_time` datetime COMMENT 'refundTime',
  `refund_fail_reason` varchar(255) COMMENT 'refundFailReason',
  `refund_retry_count` int COMMENT 'refundRetryCount',
  `logistics_id` bigint COMMENT 'logisticsId',
  `logistics_no` varchar(255) COMMENT 'logisticsNo',
  `delivery_time` datetime COMMENT 'deliveryTime',
  `receive_time` datetime COMMENT 'receiveTime',
  `receive_reason` varchar(255) COMMENT 'receiveReason',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_after_sale_log`;
CREATE TABLE `trade_after_sale_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `user_type` int COMMENT 'userType',
  `after_sale_id` bigint COMMENT 'afterSaleId',
  `before_status` int COMMENT 'beforeStatus',
  `after_status` int COMMENT 'afterStatus',
  `operate_type` int COMMENT 'operateType',
  `content` varchar(4096) COMMENT 'content',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_brokerage_record`;
CREATE TABLE `trade_brokerage_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `biz_id` varchar(255) COMMENT 'bizId',
  `biz_type` int COMMENT 'bizType',
  `title` varchar(255) COMMENT 'title',
  `description` varchar(4096) COMMENT 'description',
  `price` int COMMENT 'price',
  `total_price` int COMMENT 'totalPrice',
  `status` int COMMENT 'status',
  `frozen_days` int COMMENT 'frozenDays',
  `unfreeze_time` datetime COMMENT 'unfreezeTime',
  `source_user_level` int COMMENT 'sourceUserLevel',
  `source_user_id` bigint COMMENT 'sourceUserId',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_brokerage_user`;
CREATE TABLE `trade_brokerage_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `bind_user_id` bigint COMMENT 'bindUserId',
  `bind_user_time` datetime COMMENT 'bindUserTime',
  `brokerage_enabled` bit(1) COMMENT 'brokerageEnabled',
  `brokerage_time` datetime COMMENT 'brokerageTime',
  `brokerage_price` int COMMENT 'brokeragePrice',
  `frozen_price` int COMMENT 'frozenPrice',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_brokerage_withdraw`;
CREATE TABLE `trade_brokerage_withdraw` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `price` int COMMENT 'price',
  `fee_price` int COMMENT 'feePrice',
  `total_price` int COMMENT 'totalPrice',
  `type` int COMMENT 'type',
  `user_name` varchar(255) COMMENT 'userName',
  `user_account` varchar(255) COMMENT 'userAccount',
  `qr_code_url` varchar(1024) COMMENT 'qrCodeUrl',
  `bank_name` varchar(255) COMMENT 'bankName',
  `bank_address` varchar(255) COMMENT 'bankAddress',
  `status` int COMMENT 'status',
  `audit_reason` varchar(255) COMMENT 'auditReason',
  `audit_time` datetime COMMENT 'auditTime',
  `remark` varchar(4096) COMMENT 'remark',
  `pay_transfer_id` bigint COMMENT 'payTransferId',
  `transfer_channel_code` varchar(255) COMMENT 'transferChannelCode',
  `transfer_time` datetime COMMENT 'transferTime',
  `transfer_error_msg` varchar(255) COMMENT 'transferErrorMsg',
  `settle_batch_no` varchar(255) COMMENT 'settleBatchNo',
  `settle_receipt_no` varchar(255) COMMENT 'settleReceiptNo',
  `auditor` varchar(255) COMMENT 'auditor',
  `settler` varchar(255) COMMENT 'settler',
  `settle_time` datetime COMMENT 'settleTime',
  `settle_fail_reason` varchar(255) COMMENT 'settleFailReason',
  `balance_restored` bit(1) COMMENT 'balanceRestored',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_captain_apply`;
CREATE TABLE `trade_captain_apply` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `apply_status` varchar(255) COMMENT 'applyStatus',
  `real_name` varchar(255) COMMENT 'realName',
  `contact_info` varchar(255) COMMENT 'contactInfo',
  `apply_reason` varchar(255) COMMENT 'applyReason',
  `agreement_version` varchar(255) COMMENT 'agreementVersion',
  `audit_reason` varchar(255) COMMENT 'auditReason',
  `auditor` varchar(255) COMMENT 'auditor',
  `audit_time` datetime COMMENT 'auditTime',
  `version` int COMMENT 'version',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_captain_apply_log`;
CREATE TABLE `trade_captain_apply_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `apply_id` bigint COMMENT 'applyId',
  `user_id` bigint COMMENT 'userId',
  `before_status` varchar(255) COMMENT 'beforeStatus',
  `after_status` varchar(255) COMMENT 'afterStatus',
  `reason` varchar(255) COMMENT 'reason',
  `operator` varchar(255) COMMENT 'operator',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_cart`;
CREATE TABLE `trade_cart` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `spu_id` bigint COMMENT 'spuId',
  `sku_id` bigint COMMENT 'skuId',
  `count` int COMMENT 'count',
  `selected` bit(1) COMMENT 'selected',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_config`;
CREATE TABLE `trade_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `after_sale_refund_reasons` json COMMENT 'afterSaleRefundReasons',
  `after_sale_return_reasons` json COMMENT 'afterSaleReturnReasons',
  `delivery_express_free_enabled` bit(1) COMMENT 'deliveryExpressFreeEnabled',
  `delivery_express_free_price` int COMMENT 'deliveryExpressFreePrice',
  `delivery_pick_up_enabled` bit(1) COMMENT 'deliveryPickUpEnabled',
  `brokerage_enabled` bit(1) COMMENT 'brokerageEnabled',
  `brokerage_enabled_condition` int COMMENT 'brokerageEnabledCondition',
  `brokerage_bind_mode` int COMMENT 'brokerageBindMode',
  `brokerage_poster_urls` json COMMENT 'brokeragePosterUrls',
  `brokerage_first_percent` int COMMENT 'brokerageFirstPercent',
  `brokerage_second_percent` int COMMENT 'brokerageSecondPercent',
  `brokerage_withdraw_min_price` int COMMENT 'brokerageWithdrawMinPrice',
  `brokerage_withdraw_fee_percent` int COMMENT 'brokerageWithdrawFeePercent',
  `brokerage_frozen_days` int COMMENT 'brokerageFrozenDays',
  `brokerage_withdraw_types` varchar(1024) COMMENT 'brokerageWithdrawTypes',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_shop_config`;
CREATE TABLE `trade_shop_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `splash_enabled` bit(1) COMMENT 'splashEnabled',
  `splash_image` varchar(1024) COMMENT 'splashImage',
  `splash_story` varchar(255) COMMENT 'splashStory',
  `brand_story` varchar(255) COMMENT 'brandStory',
  `search_hot_words` varchar(255) COMMENT 'searchHotWords',
  `kefu_qrcode` varchar(255) COMMENT 'kefuQrcode',
  `kefu_wecom` varchar(255) COMMENT 'kefuWecom',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_delivery_express`;
CREATE TABLE `trade_delivery_express` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `code` varchar(255) COMMENT 'code',
  `name` varchar(255) COMMENT 'name',
  `logo` varchar(255) COMMENT 'logo',
  `sort` int COMMENT 'sort',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_delivery_express_template_charge`;
CREATE TABLE `trade_delivery_express_template_charge` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `template_id` bigint COMMENT 'templateId',
  `area_ids` varchar(1024) COMMENT 'areaIds',
  `charge_mode` int COMMENT 'chargeMode',
  `start_count` double COMMENT 'startCount',
  `start_price` int COMMENT 'startPrice',
  `extra_count` double COMMENT 'extraCount',
  `extra_price` int COMMENT 'extraPrice',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_delivery_express_template`;
CREATE TABLE `trade_delivery_express_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `charge_mode` int COMMENT 'chargeMode',
  `sort` int COMMENT 'sort',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_delivery_express_template_free`;
CREATE TABLE `trade_delivery_express_template_free` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `template_id` bigint COMMENT 'templateId',
  `area_ids` varchar(1024) COMMENT 'areaIds',
  `free_price` int COMMENT 'freePrice',
  `free_count` int COMMENT 'freeCount',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_delivery_pick_up_store`;
CREATE TABLE `trade_delivery_pick_up_store` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) COMMENT 'name',
  `introduction` varchar(255) COMMENT 'introduction',
  `phone` varchar(255) COMMENT 'phone',
  `area_id` int COMMENT 'areaId',
  `detail_address` varchar(4096) COMMENT 'detailAddress',
  `logo` varchar(255) COMMENT 'logo',
  `opening_time` time COMMENT 'openingTime',
  `closing_time` time COMMENT 'closingTime',
  `latitude` double COMMENT 'latitude',
  `longitude` double COMMENT 'longitude',
  `verify_user_ids` varchar(1024) COMMENT 'verifyUserIds',
  `status` int COMMENT 'status',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_gift_audit_log`;
CREATE TABLE `trade_gift_audit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `gift_record_id` bigint COMMENT 'giftRecordId',
  `order_id` bigint COMMENT 'orderId',
  `action_type` varchar(255) COMMENT 'actionType',
  `operator_id` bigint COMMENT 'operatorId',
  `operator_type` varchar(255) COMMENT 'operatorType',
  `before_status` varchar(255) COMMENT 'beforeStatus',
  `after_status` varchar(255) COMMENT 'afterStatus',
  `reason` varchar(255) COMMENT 'reason',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_gift_record`;
CREATE TABLE `trade_gift_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `order_id` bigint COMMENT 'orderId',
  `order_no` varchar(255) COMMENT 'orderNo',
  `gift_token` varchar(255) COMMENT 'giftToken',
  `payer_user_id` bigint COMMENT 'payerUserId',
  `receiver_user_id` bigint COMMENT 'receiverUserId',
  `gift_status` varchar(255) COMMENT 'giftStatus',
  `gift_message` varchar(255) COMMENT 'giftMessage',
  `expire_time` datetime COMMENT 'expireTime',
  `claim_time` datetime COMMENT 'claimTime',
  `receiver_name` varchar(255) COMMENT 'receiverName',
  `receiver_mobile` varchar(255) COMMENT 'receiverMobile',
  `receiver_area_id` int COMMENT 'receiverAreaId',
  `receiver_detail_address` varchar(4096) COMMENT 'receiverDetailAddress',
  `point_grant_status` varchar(255) COMMENT 'pointGrantStatus',
  `point_owner` varchar(255) COMMENT 'pointOwner',
  `point_amount` int COMMENT 'pointAmount',
  `point_payer_granted` int COMMENT 'pointPayerGranted',
  `point_receiver_granted` int COMMENT 'pointReceiverGranted',
  `version` int COMMENT 'version',
  `remark` varchar(4096) COMMENT 'remark',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_invoice`;
CREATE TABLE `trade_invoice` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `order_id` bigint COMMENT 'orderId',
  `type` int COMMENT 'type',
  `title` varchar(255) COMMENT 'title',
  `tax_no` varchar(255) COMMENT 'taxNo',
  `content` varchar(4096) COMMENT 'content',
  `amount` int COMMENT 'amount',
  `email` varchar(255) COMMENT 'email',
  `mobile` varchar(255) COMMENT 'mobile',
  `status` int COMMENT 'status',
  `file_url` varchar(1024) COMMENT 'fileUrl',
  `remark` varchar(4096) COMMENT 'remark',
  `audit_time` datetime COMMENT 'auditTime',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_order`;
CREATE TABLE `trade_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `no` varchar(255) COMMENT 'no',
  `type` int COMMENT 'type',
  `terminal` int COMMENT 'terminal',
  `user_id` bigint COMMENT 'userId',
  `user_ip` varchar(255) COMMENT 'userIp',
  `user_remark` varchar(4096) COMMENT 'userRemark',
  `status` int COMMENT 'status',
  `product_count` int COMMENT 'productCount',
  `finish_time` datetime COMMENT 'finishTime',
  `cancel_time` datetime COMMENT 'cancelTime',
  `cancel_type` int COMMENT 'cancelType',
  `remark` varchar(4096) COMMENT 'remark',
  `comment_status` bit(1) COMMENT 'commentStatus',
  `brokerage_user_id` bigint COMMENT 'brokerageUserId',
  `pay_order_id` bigint COMMENT 'payOrderId',
  `pay_status` bit(1) COMMENT 'payStatus',
  `pay_time` datetime COMMENT 'payTime',
  `pay_channel_code` varchar(255) COMMENT 'payChannelCode',
  `total_price` int COMMENT 'totalPrice',
  `discount_price` int COMMENT 'discountPrice',
  `delivery_price` int COMMENT 'deliveryPrice',
  `adjust_price` int COMMENT 'adjustPrice',
  `pay_price` int COMMENT 'payPrice',
  `delivery_type` int COMMENT 'deliveryType',
  `logistics_id` bigint COMMENT 'logisticsId',
  `logistics_no` varchar(255) COMMENT 'logisticsNo',
  `delivery_time` datetime COMMENT 'deliveryTime',
  `receive_time` datetime COMMENT 'receiveTime',
  `receiver_name` varchar(255) COMMENT 'receiverName',
  `receiver_mobile` varchar(255) COMMENT 'receiverMobile',
  `receiver_area_id` int COMMENT 'receiverAreaId',
  `receiver_detail_address` varchar(4096) COMMENT 'receiverDetailAddress',
  `pick_up_store_id` bigint COMMENT 'pickUpStoreId',
  `pick_up_verify_code` varchar(1024) COMMENT 'pickUpVerifyCode',
  `refund_status` int COMMENT 'refundStatus',
  `refund_price` int COMMENT 'refundPrice',
  `coupon_id` bigint COMMENT 'couponId',
  `coupon_price` int COMMENT 'couponPrice',
  `use_point` int COMMENT 'usePoint',
  `point_price` int COMMENT 'pointPrice',
  `give_point` int COMMENT 'givePoint',
  `refund_point` int COMMENT 'refundPoint',
  `vip_price` int COMMENT 'vipPrice',
  `give_coupon_template_counts` json COMMENT 'giveCouponTemplateCounts',
  `give_coupon_ids` varchar(1024) COMMENT 'giveCouponIds',
  `seckill_activity_id` bigint COMMENT 'seckillActivityId',
  `bargain_activity_id` bigint COMMENT 'bargainActivityId',
  `bargain_record_id` bigint COMMENT 'bargainRecordId',
  `combination_activity_id` bigint COMMENT 'combinationActivityId',
  `combination_head_id` bigint COMMENT 'combinationHeadId',
  `combination_record_id` bigint COMMENT 'combinationRecordId',
  `point_activity_id` bigint COMMENT 'pointActivityId',
  `adult_confirmed` bit(1) COMMENT 'adultConfirmed',
  `gift_flag` bit(1) COMMENT 'giftFlag',
  `gift_message` varchar(255) COMMENT 'giftMessage',
  `gift_claim_token` varchar(255) COMMENT 'giftClaimToken',
  `gift_claim_status` int COMMENT 'giftClaimStatus',
  `gift_claim_time` datetime COMMENT 'giftClaimTime',
  `gift_recipient_mobile` varchar(255) COMMENT 'giftRecipientMobile',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_order_item`;
CREATE TABLE `trade_order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `order_id` bigint COMMENT 'orderId',
  `cart_id` bigint COMMENT 'cartId',
  `spu_id` bigint COMMENT 'spuId',
  `spu_name` varchar(255) COMMENT 'spuName',
  `sku_id` bigint COMMENT 'skuId',
  `properties` json COMMENT 'properties',
  `pic_url` varchar(1024) COMMENT 'picUrl',
  `count` int COMMENT 'count',
  `comment_status` bit(1) COMMENT 'commentStatus',
  `price` int COMMENT 'price',
  `discount_price` int COMMENT 'discountPrice',
  `delivery_price` int COMMENT 'deliveryPrice',
  `adjust_price` int COMMENT 'adjustPrice',
  `pay_price` int COMMENT 'payPrice',
  `coupon_price` int COMMENT 'couponPrice',
  `point_price` int COMMENT 'pointPrice',
  `use_point` int COMMENT 'usePoint',
  `give_point` int COMMENT 'givePoint',
  `vip_price` int COMMENT 'vipPrice',
  `after_sale_id` bigint COMMENT 'afterSaleId',
  `after_sale_status` int COMMENT 'afterSaleStatus',
  `property_id` bigint COMMENT 'propertyId',
  `property_name` varchar(4096) COMMENT 'propertyName',
  `value_id` bigint COMMENT 'valueId',
  `value_name` varchar(255) COMMENT 'valueName',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_order_log`;
CREATE TABLE `trade_order_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `user_type` int COMMENT 'userType',
  `order_id` bigint COMMENT 'orderId',
  `before_status` int COMMENT 'beforeStatus',
  `after_status` int COMMENT 'afterStatus',
  `operate_type` int COMMENT 'operateType',
  `content` varchar(4096) COMMENT 'content',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_pay_reconcile_exception`;
CREATE TABLE `trade_pay_reconcile_exception` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `order_id` bigint COMMENT 'orderId',
  `order_no` varchar(255) COMMENT 'orderNo',
  `pay_order_id` bigint COMMENT 'payOrderId',
  `exception_type` varchar(255) COMMENT 'exceptionType',
  `order_pay_price` int COMMENT 'orderPayPrice',
  `actual_pay_price` int COMMENT 'actualPayPrice',
  `handle_status` int COMMENT 'handleStatus',
  `handle_remark` varchar(4096) COMMENT 'handleRemark',
  `handler_user_id` bigint COMMENT 'handlerUserId',
  `handle_time` datetime COMMENT 'handleTime',
  `detail_message` varchar(4096) COMMENT 'detailMessage',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_member_referral_audit`;
CREATE TABLE `trade_member_referral_audit` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `referral_id` bigint COMMENT 'referralId',
  `invitee_user_id` bigint COMMENT 'inviteeUserId',
  `old_referrer_user_id` bigint COMMENT 'oldReferrerUserId',
  `new_referrer_user_id` bigint COMMENT 'newReferrerUserId',
  `old_status` varchar(255) COMMENT 'oldStatus',
  `new_status` varchar(255) COMMENT 'newStatus',
  `reason` varchar(255) COMMENT 'reason',
  `operator` varchar(255) COMMENT 'operator',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_member_referral`;
CREATE TABLE `trade_member_referral` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `referrer_user_id` bigint COMMENT 'referrerUserId',
  `invitee_user_id` bigint COMMENT 'inviteeUserId',
  `entry_code` varchar(255) COMMENT 'entryCode',
  `status` varchar(255) COMMENT 'status',
  `first_order_id` bigint COMMENT 'firstOrderId',
  `first_order_pay_price` int COMMENT 'firstOrderPayPrice',
  `reward_point` int COMMENT 'rewardPoint',
  `reward_time` datetime COMMENT 'rewardTime',
  `revoke_time` datetime COMMENT 'revokeTime',
  `rule_version` int COMMENT 'ruleVersion',
  `remark` varchar(4096) COMMENT 'remark',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_task_config`;
CREATE TABLE `trade_task_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `type` int COMMENT 'type',
  `name` varchar(255) COMMENT 'name',
  `description` varchar(4096) COMMENT 'description',
  `weight` int COMMENT 'weight',
  `status` int COMMENT 'status',
  `condition_value` int COMMENT 'conditionValue',
  `reward_coupon_template_ids` varchar(1024) COMMENT 'rewardCouponTemplateIds',
  `reward_point` int COMMENT 'rewardPoint',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';

DROP TABLE IF EXISTS `trade_task_record`;
CREATE TABLE `trade_task_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint COMMENT 'userId',
  `task_id` bigint COMMENT 'taskId',
  `task_type` int COMMENT 'taskType',
  `reward_coupon_ids` varchar(1024) COMMENT 'rewardCouponIds',
  `reward_point` int COMMENT 'rewardPoint',
  `claim_time` datetime COMMENT 'claimTime',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';
