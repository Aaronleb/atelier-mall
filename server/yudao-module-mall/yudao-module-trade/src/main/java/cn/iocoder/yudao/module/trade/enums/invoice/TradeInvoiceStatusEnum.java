package cn.iocoder.yudao.module.trade.enums.invoice;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 交易发票状态枚举
 */
@Getter
@AllArgsConstructor
public enum TradeInvoiceStatusEnum {

    WAIT(0, "待开票"),
    ISSUED(1, "已开票"),
    REJECTED(2, "已驳回");

    private final Integer status;
    private final String name;

    public static TradeInvoiceStatusEnum valueOf(Integer status) {
        for (TradeInvoiceStatusEnum value : values()) {
            if (value.getStatus().equals(status)) {
                return value;
            }
        }
        return null;
    }

}
