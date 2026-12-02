package cn.iocoder.yudao.module.promotion.controller.admin.pointexchange.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 积分兑券记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class PointExchangeRecordPageReqVO extends PageParam {

    @Schema(description = "会员编号", example = "1")
    private Long userId;
    @Schema(description = "规则编号", example = "1")
    private Long ruleId;

}
