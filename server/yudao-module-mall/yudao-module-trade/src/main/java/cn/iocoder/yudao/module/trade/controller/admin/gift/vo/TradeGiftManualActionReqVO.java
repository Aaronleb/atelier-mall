package cn.iocoder.yudao.module.trade.controller.admin.gift.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 礼赠手工触发超时/取消 Request VO")
@Data
public class TradeGiftManualActionReqVO {

    @Schema(description = "交易订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    @NotNull(message = "订单编号不能为空")
    private Long orderId;

    @Schema(description = "操作原因（留存审计日志）", requiredMode = Schema.RequiredMode.REQUIRED, example = "运营手工触发超时退款")
    @NotBlank(message = "操作原因不能为空")
    private String reason;

}
