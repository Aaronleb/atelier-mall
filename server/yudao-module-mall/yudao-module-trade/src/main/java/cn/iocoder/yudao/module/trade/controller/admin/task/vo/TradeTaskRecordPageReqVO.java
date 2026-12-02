package cn.iocoder.yudao.module.trade.controller.admin.task.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 任务领取记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class TradeTaskRecordPageReqVO extends PageParam {

    @Schema(description = "用户编号", example = "1")
    private Long userId;
    @Schema(description = "任务类型", example = "1")
    private Integer taskType;

}
