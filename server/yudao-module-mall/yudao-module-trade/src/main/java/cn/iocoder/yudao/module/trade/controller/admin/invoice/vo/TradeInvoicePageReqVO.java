package cn.iocoder.yudao.module.trade.controller.admin.invoice.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 发票分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class TradeInvoicePageReqVO extends PageParam {

    @Schema(description = "用户编号", example = "1")
    private Long userId;
    @Schema(description = "订单编号", example = "1")
    private Long orderId;
    @Schema(description = "状态", example = "0")
    private Integer status;
    @Schema(description = "发票类型", example = "1")
    private Integer type;

}
