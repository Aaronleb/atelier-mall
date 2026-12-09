package cn.iocoder.yudao.module.trade.controller.app.brokerage.vo.captain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 APP - 我的团长申请状态 Response VO")
@Data
public class AppCaptainApplyRespVO {

    @Schema(description = "申请编号（未申请时为 null）")
    private Long id;

    @Schema(description = "申请状态：UNAPPLIED / PENDING / APPROVED / REJECTED / DISABLED")
    private String applyStatus;

    @Schema(description = "状态说明")
    private String statusName;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "联系方式")
    private String contactInfo;

    @Schema(description = "申请说明")
    private String applyReason;

    @Schema(description = "审核/驳回/停用原因")
    private String auditReason;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "协议版本")
    private String agreementVersion;

    @Schema(description = "当前佣金比例说明（%）")
    private Integer commissionRatePercent;

    @Schema(description = "最低提现金额（分）")
    private Integer minWithdrawCent;

    @Schema(description = "最高提现金额（分）")
    private Integer maxWithdrawCent;

}
