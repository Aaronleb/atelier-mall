package cn.iocoder.yudao.module.trade.controller.app.gift.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 礼赠分享信息 Response VO")
@Data
public class AppTradeGiftShareRespVO {

    @Schema(description = "订单编号", example = "1001")
    private Long orderId;

    @Schema(description = "领取令牌", example = "xxxx")
    private String token;

    @Schema(description = "赠言", example = "祝你生日快乐")
    private String giftMessage;

    @Schema(description = "领取状态", example = "0")
    private Integer status;

}
