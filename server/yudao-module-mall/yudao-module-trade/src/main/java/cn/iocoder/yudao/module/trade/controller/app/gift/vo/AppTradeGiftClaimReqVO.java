package cn.iocoder.yudao.module.trade.controller.app.gift.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "用户 App - 礼赠领取 Request VO")
@Data
public class AppTradeGiftClaimReqVO {

    @Schema(description = "领取令牌", requiredMode = Schema.RequiredMode.REQUIRED, example = "xxxx")
    @NotBlank(message = "领取令牌不能为空")
    private String token;

    @Schema(description = "收货人姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @NotBlank(message = "收货人姓名不能为空")
    private String receiverName;

    @Schema(description = "收货人手机号", requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138001")
    @NotBlank(message = "收货人手机号不能为空")
    private String receiverMobile;

    @Schema(description = "收货地区编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "110101")
    @NotNull(message = "收货地区不能为空")
    private Integer receiverAreaId;

    @Schema(description = "收货详细地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "北京市东城区xx路1号")
    @NotBlank(message = "收货详细地址不能为空")
    private String receiverDetailAddress;

}
