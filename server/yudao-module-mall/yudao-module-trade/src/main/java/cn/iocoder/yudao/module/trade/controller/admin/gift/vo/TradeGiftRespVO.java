package cn.iocoder.yudao.module.trade.controller.admin.gift.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 礼赠记录 Response VO")
@Data
public class TradeGiftRespVO {

    @Schema(description = "礼赠记录编号")
    private Long id;

    @Schema(description = "交易订单编号")
    private Long orderId;

    @Schema(description = "交易订单流水号")
    private String orderNo;

    @Schema(description = "分享令牌")
    private String giftToken;

    @Schema(description = "送礼人（付款会员）编号")
    private Long payerUserId;

    @Schema(description = "送礼人昵称")
    private String payerNickname;

    @Schema(description = "收礼人（收礼会员）编号")
    private Long receiverUserId;

    @Schema(description = "收礼人昵称")
    private String receiverNickname;

    @Schema(description = "礼赠状态：UNPAID/UNCLAIMED/CLAIMED/EXPIRED/CANCELED/REFUNDED")
    private String giftStatus;

    @Schema(description = "祝福语")
    private String giftMessage;

    @Schema(description = "领取有效期截止时间")
    private LocalDateTime expireTime;

    @Schema(description = "领取时间")
    private LocalDateTime claimTime;

    @Schema(description = "收货人姓名")
    private String receiverName;

    @Schema(description = "收货人手机号")
    private String receiverMobile;

    @Schema(description = "收货详细地址")
    private String receiverDetailAddress;

    @Schema(description = "商品名称")
    private String spuName;

    @Schema(description = "商品数量")
    private Integer productCount;

    @Schema(description = "实付金额（分）")
    private Integer payPrice;

    @Schema(description = "支付状态")
    private Boolean payStatus;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "订单状态（TradeOrderStatusEnum）")
    private Integer orderStatus;

    @Schema(description = "物流单号")
    private String logisticsNo;

    @Schema(description = "发货时间")
    private LocalDateTime deliveryTime;

    @Schema(description = "订单退款状态（TradeOrderRefundStatusEnum）")
    private Integer refundStatus;

    @Schema(description = "订单退款金额（分）")
    private Integer refundPrice;

    @Schema(description = "礼赠积分状态：NONE/PENDING_CONFIRM/GRANTED/REVERSED")
    private String pointGrantStatus;

    @Schema(description = "礼赠积分归属：PAYER/RECEIVER/BOTH/PENDING_CONFIRM")
    private String pointOwner;

    @Schema(description = "已发给送礼人的积分")
    private Integer pointPayerGranted;

    @Schema(description = "已发给收礼人的积分")
    private Integer pointReceiverGranted;

    @Schema(description = "乐观锁版本号")
    private Integer version;

    @Schema(description = "备注/异常处理原因")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
