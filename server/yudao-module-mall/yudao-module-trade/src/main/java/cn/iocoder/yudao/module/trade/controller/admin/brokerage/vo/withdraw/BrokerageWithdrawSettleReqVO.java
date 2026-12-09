package cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.withdraw;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 佣金提现结算打款 Request VO（与审核权限分离）")
@Data
public class BrokerageWithdrawSettleReqVO {

    @Schema(description = "提现单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "提现单编号不能为空")
    private Long id;

    @Schema(description = "财务结算批次号", example = "BATCH-20261209-001")
    private String settleBatchNo;

    @Schema(description = "第三方真实打款回执单号（结算成功必填）")
    private String settleReceiptNo;

    @Schema(description = "结算失败原因（结算失败必填）")
    private String failReason;

    @Schema(description = "结算失败时是否恢复团长可提现余额（默认 true）")
    private Boolean restoreBalance;

}
