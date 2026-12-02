package cn.iocoder.yudao.module.trade.controller.app.gift.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 App - 礼赠信息 Response VO")
@Data
public class AppTradeGiftInfoRespVO {

    @Schema(description = "礼赠领取状态：0 待领取 1 已填地址 2 已发货 3 已超时", example = "0")
    private Integer status;

    @Schema(description = "赠言", example = "祝你生日快乐")
    private String giftMessage;

    @Schema(description = "下单人昵称（脱敏）", example = "张*")
    private String buyerName;

    @Schema(description = "商品名称", example = "每日坚果礼盒")
    private String spuName;

    @Schema(description = "商品图片", example = "/static/demo/p1.png")
    private String picUrl;

    @Schema(description = "商品数量", example = "1")
    private Integer count;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "收货人（脱敏）", example = "李*")
    private String receiverName;

}
