package cn.iocoder.yudao.module.trade.enums.referral;

import cn.hutool.core.util.EnumUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * 普通会员单层积分推荐状态枚举（FR-070 ~ FR-072）
 */
@AllArgsConstructor
@Getter
public enum TradeMemberReferralStatusEnum {

    BOUND_WAIT_FIRST_ORDER("BOUND_WAIT_FIRST_ORDER", "已关联待有效首购"),
    REWARDED("REWARDED", "已发放推荐积分"),
    REVOKED("REVOKED", "退款已撤销扣回"),
    REJECTED("REJECTED", "已拦截无效关系");

    private final String status;
    private final String name;

    public static TradeMemberReferralStatusEnum getByStatus(String status) {
        return EnumUtil.getBy(TradeMemberReferralStatusEnum.class, e -> Objects.equals(e.getStatus(), status));
    }

    public static String getNameByStatus(String status) {
        TradeMemberReferralStatusEnum e = getByStatus(status);
        return e != null ? e.getName() : status;
    }

}
