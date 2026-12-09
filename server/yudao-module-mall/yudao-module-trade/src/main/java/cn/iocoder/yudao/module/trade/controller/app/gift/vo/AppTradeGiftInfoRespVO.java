package cn.iocoder.yudao.module.trade.controller.app.gift.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 App - 礼赠信息 Response VO（隐私隔离，仅返回单笔礼物最小集）")
@Data
public class AppTradeGiftInfoRespVO {

    @Schema(description = "礼赠领取状态（兼容旧版）：0 待领取 1 已填地址 2 已发货 3 已超时/失效", example = "0")
    private Integer status;

    @Schema(description = "V2 礼赠状态：UNPAID/UNCLAIMED/CLAIMED/EXPIRED/CANCELED/REFUNDED", example = "UNCLAIMED")
    private String giftStatus;

    @Schema(description = "当前是否允许领取", example = "true")
    private Boolean claimable;

    @Schema(description = "不可领取原因说明", example = "礼物已超时失效")
    private String unavailableReason;

    @Schema(description = "赠言", example = "祝你生日快乐")
    private String giftMessage;

    @Schema(description = "送礼人展示昵称（脱敏）", example = "张*")
    private String buyerName;

    @Schema(description = "商品名称", example = "杯间酒里精选佳酿")
    private String spuName;

    @Schema(description = "商品图片", example = "/static/demo/p1.png")
    private String picUrl;

    @Schema(description = "商品数量", example = "1")
    private Integer count;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "领取有效期截止时间")
    private LocalDateTime expireTime;

    @Schema(description = "是否向收礼人展示价格（读取 oq011.gift.policy.showPriceToReceiver）", example = "false")
    private Boolean showPrice;

    @Schema(description = "礼品金额（分），仅当 showPrice=true 时返回，否则为 null")
    private Integer payPrice;

    @Schema(description = "是否需要展示酒类仅向成年人提供提示", example = "true")
    private Boolean requireAdultTip;

    @Schema(description = "收货人（脱敏）", example = "李**")
    private String receiverName;

}
