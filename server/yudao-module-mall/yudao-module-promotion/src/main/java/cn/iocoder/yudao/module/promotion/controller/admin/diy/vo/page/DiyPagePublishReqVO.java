package cn.iocoder.yudao.module.promotion.controller.admin.diy.vo.page;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 装修页面发布 Request VO（FR-004）")
@Data
public class DiyPagePublishReqVO {

    @Schema(description = "装修页面编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "装修页面编号不能为空")
    private Long id;

    @Schema(description = "发布备注说明", example = "秋季上新首页调整")
    private String remark;

    @Schema(description = "仅用于测试/演练：模拟发布失败以验证线上快照不被覆盖", example = "false")
    private Boolean simulateFail;

}
