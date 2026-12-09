package cn.iocoder.yudao.module.member.controller.admin.point.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 积分奖励规则创建/更新 Request VO")
@Data
public class MemberPointRewardRuleSaveReqVO {

    @Schema(description = "规则编号（更新时必填）")
    private Long id;

    @Schema(description = "场景代码", requiredMode = Schema.RequiredMode.REQUIRED, example = "TASK_PROFILE_COMPLETE")
    @NotBlank(message = "场景代码不能为空")
    private String sceneCode;

    @Schema(description = "场景名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "完善资料奖励")
    @NotBlank(message = "场景名称不能为空")
    private String sceneName;

    @Schema(description = "奖励积分数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "20")
    @NotNull(message = "奖励积分数量不能为空")
    @Min(value = 1, message = "奖励积分数量必须大于 0")
    private Integer rewardPoint;

    @Schema(description = "每人限次（0表示不限）", example = "1")
    @Min(value = 0, message = "每人限次不能为负数")
    private Integer perUserLimit;

    @Schema(description = "是否允许跨场景叠加", example = "false")
    private Boolean stackable;

    @Schema(description = "生效开始时间")
    private LocalDateTime effectiveStartTime;

    @Schema(description = "生效结束时间")
    private LocalDateTime effectiveEndTime;

    @Schema(description = "状态：0 启用 1 停用", example = "0")
    private Integer status;

    @Schema(description = "变更审计说明")
    private String changeAuditRemark;

}
