package cn.iocoder.yudao.module.promotion.controller.admin.pointexchange.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 积分兑券规则保存 Request VO")
@Data
public class PointExchangeRuleSaveReqVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "优惠券模板编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "优惠券模板不能为空")
    private Long couponTemplateId;
    @Schema(description = "券名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String couponName;
    @Schema(description = "所需积分", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "所需积分不能为空")
    private Integer pointCost;
    @Schema(description = "每人限兑次数", example = "1")
    private Integer perUserLimit;
    @Schema(description = "排序", example = "0")
    private Integer sort;
    @Schema(description = "状态：0 启用 1 停用", example = "0")
    private Integer status;

}
