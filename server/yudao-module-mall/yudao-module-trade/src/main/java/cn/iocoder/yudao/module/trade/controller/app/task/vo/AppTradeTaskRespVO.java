package cn.iocoder.yudao.module.trade.controller.app.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 App - 任务奖励 Response VO")
@Data
public class AppTradeTaskRespVO {

    @Schema(description = "任务编号", example = "1")
    private Long id;
    @Schema(description = "任务类型", example = "1")
    private Integer type;
    @Schema(description = "任务名称", example = "新人注册礼")
    private String name;
    @Schema(description = "任务说明")
    private String description;
    @Schema(description = "权重", example = "100")
    private Integer weight;
    @Schema(description = "状态：1 未完成 2 可领取 3 已领取", example = "2")
    private Integer status;
    @Schema(description = "奖励积分", example = "100")
    private Integer rewardPoint;
    @Schema(description = "奖励券数量", example = "1")
    private Integer rewardCouponCount;
    @Schema(description = "领取时间")
    private LocalDateTime claimTime;

}
