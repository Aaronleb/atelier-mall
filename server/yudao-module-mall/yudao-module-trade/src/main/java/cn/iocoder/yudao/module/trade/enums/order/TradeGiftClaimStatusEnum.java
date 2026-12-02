package cn.iocoder.yudao.module.trade.enums.order;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 礼赠领取状态枚举
 */
@Getter
@AllArgsConstructor
public enum TradeGiftClaimStatusEnum {

    WAIT_CLAIM(0, "待领取"),
    CLAIMED(1, "已填地址"),
    DELIVERED(2, "已发货"),
    EXPIRED(3, "已超时");

    private final Integer status;
    private final String name;

    public static TradeGiftClaimStatusEnum valueOf(Integer status) {
        for (TradeGiftClaimStatusEnum value : values()) {
            if (value.getStatus().equals(status)) {
                return value;
            }
        }
        return null;
    }

}
