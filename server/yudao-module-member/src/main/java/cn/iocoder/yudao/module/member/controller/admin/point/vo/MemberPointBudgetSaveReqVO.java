package cn.iocoder.yudao.module.member.controller.admin.point.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 积分周期预算创建/更新 Request VO")
@Data
public class MemberPointBudgetSaveReqVO {

    @Schema(description = "预算编号（更新时必填）")
    private Long id;

    @Schema(description = "预算名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026年12月积分发放预算")
    @NotBlank(message = "预算名称不能为空")
    private String budgetName;

    @Schema(description = "统计周期：MONTHLY / QUARTERLY / YEARLY / CUSTOM", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "统计周期不能为空")
    private String periodType;

    @Schema(description = "周期标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-12")
    @NotBlank(message = "周期标识不能为空")
    private String periodKey;

    @Schema(description = "周期开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "周期开始时间不能为空")
    private LocalDateTime startTime;

    @Schema(description = "周期结束时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "周期结束时间不能为空")
    private LocalDateTime endTime;

    @Schema(description = "周期总额度（积分）", requiredMode = Schema.RequiredMode.REQUIRED, example = "100000")
    @NotNull(message = "周期总额度不能为空")
    @Min(value = 1, message = "周期总额度必须大于 0")
    private Integer totalBudget;

    @Schema(description = "预警阈值百分比（1-100）", example = "80")
    @Min(value = 1, message = "预警阈值最小为 1%")
    @Max(value = 100, message = "预警阈值最大为 100%")
    private Integer warnThresholdPercent;

    @Schema(description = "超预算策略：WARN_AND_RECORD / BLOCK", example = "WARN_AND_RECORD")
    private String exceedPolicy;

    @Schema(description = "状态：0 启用 1 停用", example = "0")
    private Integer status;

    @Schema(description = "备注说明")
    private String remark;

}
