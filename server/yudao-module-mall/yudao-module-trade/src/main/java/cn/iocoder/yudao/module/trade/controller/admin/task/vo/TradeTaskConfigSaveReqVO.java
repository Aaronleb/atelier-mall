package cn.iocoder.yudao.module.trade.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 任务配置新增/修改 Request VO")
@Data
public class TradeTaskConfigSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "任务类型：1 新人注册 2 资料完善 3 首单 4 复购", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "任务类型不能为空")
    private Integer type;

    @Schema(description = "任务名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "新人注册礼")
    @NotBlank(message = "任务名称不能为空")
    private String name;

    @Schema(description = "任务说明", example = "注册 7 天内可领取")
    private String description;

    @Schema(description = "权重", example = "100")
    private Integer weight;

    @Schema(description = "状态：0 启用 1 停用", example = "0")
    private Integer status;

    @Schema(description = "条件值", example = "7")
    private Integer conditionValue;

    @Schema(description = "奖励优惠券模板编号列表", example = "[1]")
    private List<Long> rewardCouponTemplateIds;

    @Schema(description = "奖励积分", example = "100")
    private Integer rewardPoint;

}
