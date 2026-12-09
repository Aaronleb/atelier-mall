package cn.iocoder.yudao.module.trade.service.gift;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 礼赠 V2 业务状态枚举（FR-060 ~ FR-063）
 */
@Getter
@AllArgsConstructor
public enum TradeGiftStatusEnum {

    UNPAID("UNPAID", "待支付", 0),
    UNCLAIMED("UNCLAIMED", "待领取", 0),
    CLAIMED("CLAIMED", "已领取", 1),
    EXPIRED("EXPIRED", "已超时", 3),
    CANCELED("CANCELED", "已取消", 3),
    REFUNDED("REFUNDED", "已退款", 3);

    private final String code;
    private final String name;
    /**
     * 兼容旧版整型领取状态（0 待领取 1 已填地址 2 已发货 3 已超时/失效）
     */
    private final Integer legacyClaimStatus;

    public static TradeGiftStatusEnum ofCode(String code) {
        if (code == null) {
            return null;
        }
        for (TradeGiftStatusEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
