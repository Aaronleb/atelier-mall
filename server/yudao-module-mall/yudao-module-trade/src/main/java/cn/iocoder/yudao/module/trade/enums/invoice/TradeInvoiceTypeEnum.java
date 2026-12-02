package cn.iocoder.yudao.module.trade.enums.invoice;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 交易发票类型枚举
 */
@Getter
@AllArgsConstructor
public enum TradeInvoiceTypeEnum {

    PERSONAL(1, "个人"),
    COMPANY(2, "企业");

    private final Integer type;
    private final String name;

}
