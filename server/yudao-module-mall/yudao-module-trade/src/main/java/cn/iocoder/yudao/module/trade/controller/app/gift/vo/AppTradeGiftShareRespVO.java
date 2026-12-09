package cn.iocoder.yudao.module.trade.controller.app.gift.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 App - 礼赠分享信息 Response VO")
@Data
public class AppTradeGiftShareRespVO {

    @Schema(description = "订单编号", example = "1001")
    private Long orderId;

    @Schema(description = "订单流水号", example = "202612090001")
    private String orderNo;

    @Schema(description = "领取令牌（单笔礼物唯一绑定）", example = "xxxx")
    private String token;

    @Schema(description = "赠言", example = "祝你生日快乐")
    private String giftMessage;

    @Schema(description = "领取状态（兼容旧版）", example = "0")
    private Integer status;

    @Schema(description = "V2 礼赠状态：UNPAID/UNCLAIMED/CLAIMED/EXPIRED/CANCELED/REFUNDED", example = "UNCLAIMED")
    private String giftStatus;

    @Schema(description = "是否已支付", example = "true")
    private Boolean payStatus;

    @Schema(description = "当前是否可分享", example = "true")
    private Boolean shareable;

    @Schema(description = "领取有效期（小时）", example = "72")
    private Integer expireHours;

    @Schema(description = "领取有效期截止时间")
    private LocalDateTime expireTime;

}
