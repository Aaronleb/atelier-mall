package cn.iocoder.yudao.module.trade.controller.admin.payreconcile.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 支付对账异常处理 Request VO")
@Data
public class TradePayReconcileExceptionHandleReqVO {

    @Schema(description = "异常记录编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "异常记录编号不能为空")
    private Long id;

    @Schema(description = "目标处理状态：1=已核查处理 2=已忽略", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "处理状态不能为空")
    private Integer handleStatus;

    @Schema(description = "处理备注", example = "已核查商户账单并联系客户处理")
    private String handleRemark;

}
