package cn.iocoder.yudao.module.member.controller.admin.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 营销执行结果回填 Request VO")
@Data
public class MarketingRecordUpdateReqVO {

    @Schema(description = "记录编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "记录编号不能为空")
    private Long id;
    @Schema(description = "实际触达人数")
    private Integer sentCount;
    @Schema(description = "反馈人数")
    private Integer feedbackCount;
    @Schema(description = "领券人数")
    private Integer couponTakeCount;
    @Schema(description = "成交订单数")
    private Integer orderCount;
    @Schema(description = "执行说明")
    private String remark;

}
