package cn.iocoder.yudao.module.trade.service.gift;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 礼赠积分发放状态枚举（FR-063 / OQ-011）
 */
@Getter
@AllArgsConstructor
public enum TradeGiftPointGrantStatusEnum {

    NONE("NONE", "无需发放"),
    PENDING_CONFIRM("PENDING_CONFIRM", "待规则确认"),
    GRANTED("GRANTED", "已发放"),
    REVERSED("REVERSED", "已扣回");

    private final String code;
    private final String name;

}
