package cn.iocoder.yudao.module.trade.controller.admin.task.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 任务配置分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class TradeTaskPageReqVO extends PageParam {

    @Schema(description = "任务类型", example = "1")
    private Integer type;
    @Schema(description = "状态", example = "0")
    private Integer status;
    @Schema(description = "任务名称", example = "新人")
    private String name;

}
