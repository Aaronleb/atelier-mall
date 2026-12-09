package cn.iocoder.yudao.module.trade.controller.admin.referral.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 普通会员推荐异常改绑 Request VO")
@Data
public class TradeReferralRebindReqVO {

    @Schema(description = "推荐记录编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "推荐记录编号不能为空")
    private Long id;

    @Schema(description = "新推荐人会员编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "新推荐人会员编号不能为空")
    private Long newReferrerUserId;

    @Schema(description = "改绑原因（必填，完整留痕）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "改绑原因不能为空")
    private String reason;

}
