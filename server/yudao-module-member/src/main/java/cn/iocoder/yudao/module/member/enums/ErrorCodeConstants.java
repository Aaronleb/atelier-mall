package cn.iocoder.yudao.module.member.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * Member 错误码枚举类
 * <p>
 * member 系统，使用 1-004-000-000 段
 */
public interface ErrorCodeConstants {

    // ========== 用户相关  1-004-001-000 ============
    ErrorCode USER_NOT_EXISTS = new ErrorCode(1_004_001_000, "用户不存在");
    ErrorCode USER_MOBILE_NOT_EXISTS = new ErrorCode(1_004_001_001, "手机号未注册用户");
    ErrorCode USER_MOBILE_USED = new ErrorCode(1_004_001_002, "修改手机失败，该手机号({})已经被使用");
    ErrorCode USER_POINT_NOT_ENOUGH = new ErrorCode(1_004_001_003, "用户积分余额不足");
    ErrorCode USER_EMAIL_USED = new ErrorCode(1_004_001_004, "修改邮箱失败，该邮箱({})已经被使用");

    // ========== AUTH 模块 1-004-003-000 ==========
    ErrorCode AUTH_LOGIN_BAD_CREDENTIALS = new ErrorCode(1_004_003_000, "登录失败，账号密码不正确");
    ErrorCode AUTH_LOGIN_USER_DISABLED = new ErrorCode(1_004_003_001, "登录失败，账号被禁用");
    ErrorCode AUTH_SOCIAL_USER_NOT_FOUND = new ErrorCode(1_004_003_005, "登录失败，解析不到三方登录信息");
    ErrorCode AUTH_MOBILE_USED = new ErrorCode(1_004_003_007, "手机号已经被使用");

    // ========== 用户收件地址 1-004-004-000 ==========
    ErrorCode ADDRESS_NOT_EXISTS = new ErrorCode(1_004_004_000, "用户收件地址不存在");

    //========== 用户标签 1-004-006-000 ==========
    ErrorCode TAG_NOT_EXISTS = new ErrorCode(1_004_006_000, "用户标签不存在");
    ErrorCode TAG_NAME_EXISTS = new ErrorCode(1_004_006_001, "用户标签已经存在");
    ErrorCode TAG_HAS_USER = new ErrorCode(1_004_006_002, "用户标签下存在用户，无法删除");

    //========== 积分配置 1-004-007-000 ==========

    //========== 积分记录 1-004-008-000 ==========
    ErrorCode POINT_RECORD_BIZ_NOT_SUPPORT = new ErrorCode(1_004_008_000, "用户积分记录业务类型不支持");

    //========== 签到配置 1-004-009-000 ==========
    ErrorCode SIGN_IN_CONFIG_NOT_EXISTS = new ErrorCode(1_004_009_000, "签到天数规则不存在");
    ErrorCode SIGN_IN_CONFIG_EXISTS = new ErrorCode(1_004_009_001, "签到天数规则已存在");

    //========== 签到配置 1-004-010-000 ==========
    ErrorCode SIGN_IN_RECORD_TODAY_EXISTS = new ErrorCode(1_004_010_000, "今日已签到，请勿重复签到");

    //========== 用户等级 1-004-011-000 ==========
    ErrorCode LEVEL_NOT_EXISTS = new ErrorCode(1_004_011_000, "用户等级不存在");
    ErrorCode LEVEL_NAME_EXISTS = new ErrorCode(1_004_011_001, "用户等级名称[{}]已被使用");
    ErrorCode LEVEL_VALUE_EXISTS = new ErrorCode(1_004_011_002, "用户等级值[{}]已被[{}]使用");
    ErrorCode LEVEL_EXPERIENCE_MIN = new ErrorCode(1_004_011_003, "升级经验必须大于上一个等级[{}]设置的升级经验[{}]");
    ErrorCode LEVEL_EXPERIENCE_MAX = new ErrorCode(1_004_011_004, "升级经验必须小于下一个等级[{}]设置的升级经验[{}]");
    ErrorCode LEVEL_HAS_USER = new ErrorCode(1_004_011_005, "用户等级下存在用户，无法删除");

    ErrorCode EXPERIENCE_BIZ_NOT_SUPPORT = new ErrorCode(1_004_011_201, "用户经验业务类型不支持");

    //========== 用户分组 1-004-012-000 ==========
    ErrorCode GROUP_NOT_EXISTS = new ErrorCode(1_004_012_000, "用户分组不存在");
    ErrorCode GROUP_HAS_USER = new ErrorCode(1_004_012_001, "用户分组下存在用户，无法删除");

    // ========== V2 扩展错误码号段（Wave 0 冻结） ==========
    // Wave 0 规则配置中心: 1_004_020_000 - 1_004_020_099
    ErrorCode RULE_CONFIG_NOT_EXISTS = new ErrorCode(1_004_020_001, "规则配置项不存在");
    ErrorCode RULE_CONFIG_KEY_DUPLICATE = new ErrorCode(1_004_020_002, "规则配置键已存在");

    // Lane C (会员来源/资料/第三方同步/商品专属入口): 1_004_021_000 - 1_004_021_099
    ErrorCode PROFILE_FIELD_IN_USE_CANNOT_DELETE = new ErrorCode(1_004_021_001, "该资料字段已有会员答案，不可物理删除或改变含义，请使用停用");
    ErrorCode THIRD_PARTY_SYNC_TASK_NOT_EXISTS = new ErrorCode(1_004_021_002, "第三方同步记录不存在");
    ErrorCode THIRD_PARTY_SYNC_NOT_RETRYABLE = new ErrorCode(1_004_021_003, "该同步失败记录为不可重试类型，请修正映射或权限后补同步");
    ErrorCode PRODUCT_ENTRY_NOT_EXISTS = new ErrorCode(1_004_021_010, "商品专属入口不存在");
    ErrorCode PRODUCT_ENTRY_DISABLED = new ErrorCode(1_004_021_011, "该推广入口已停用或失效");
    ErrorCode PRODUCT_ENTRY_CODE_DUPLICATE = new ErrorCode(1_004_021_012, "渠道入口编码已存在");

    // Lane D (积分预算/人工调整/冲正): 1_004_022_000 - 1_004_022_099
    ErrorCode POINT_BUDGET_NOT_EXISTS = new ErrorCode(1_004_022_001, "积分预算配置不存在");
    ErrorCode POINT_BUDGET_EXCEEDED = new ErrorCode(1_004_022_002, "当前周期积分预算已超限，已按规则拦截发放");
    ErrorCode POINT_MANUAL_ADJUST_REASON_REQUIRED = new ErrorCode(1_004_022_003, "人工调整积分必须填写明确原因");
    ErrorCode POINT_MANUAL_DEDUCT_INSUFFICIENT = new ErrorCode(1_004_022_004, "人工扣减数量超过会员当前可用积分余额");
    ErrorCode POINT_REWARD_RULE_NOT_EXISTS = new ErrorCode(1_004_022_005, "积分奖励规则不存在");

}
