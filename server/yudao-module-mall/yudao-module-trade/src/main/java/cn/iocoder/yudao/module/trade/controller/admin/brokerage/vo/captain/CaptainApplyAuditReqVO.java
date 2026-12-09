package cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 团长申请审核/停用/恢复 Request VO")
@Data
public class CaptainApplyAuditReqVO {

    @Schema(description = "申请编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "申请编号不能为空")
    private Long id;

    @Schema(description = "目标状态：APPROVED / REJECTED / DISABLED", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "目标状态不能为空")
    private String targetStatus;

    @Schema(description = "审核/驳回/停用原因")
    private String auditReason;

    @Schema(description = "乐观锁版本号（可选，传入时严格比对防并发重复审核）")
    private Integer version;

}
