package cn.iocoder.yudao.module.trade.controller.app.gift.vo;

import cn.iocoder.yudao.module.trade.framework.delivery.core.client.dto.ExpressTrackRespDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "用户 App - 礼赠双方视角状态详情 Response VO（FR-062）")
@Data
public class AppTradeGiftRoleDetailRespVO {

    @Schema(description = "当前查看角色：PAYER(送礼人) / RECEIVER(收礼人)", example = "PAYER")
    private String viewRole;

    @Schema(description = "订单编号", example = "1001")
    private Long orderId;

    @Schema(description = "订单流水号", example = "202612090001")
    private String orderNo;

    @Schema(description = "礼物分享令牌（仅送礼人或当前有效收礼人可见）")
    private String giftToken;

    @Schema(description = "V2 礼赠状态：UNPAID/UNCLAIMED/CLAIMED/EXPIRED/CANCELED/REFUNDED", example = "CLAIMED")
    private String giftStatus;

    @Schema(description = "礼赠状态名称", example = "已领取")
    private String giftStatusName;

    @Schema(description = "交易订单状态（TradeOrderStatusEnum）", example = "10")
    private Integer orderStatus;

    @Schema(description = "是否已支付", example = "true")
    private Boolean payStatus;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "领取截止时间")
    private LocalDateTime expireTime;

    @Schema(description = "领取时间")
    private LocalDateTime claimTime;

    @Schema(description = "祝福语")
    private String giftMessage;

    @Schema(description = "送礼人展示名（脱敏）")
    private String payerDisplayName;

    @Schema(description = "商品名称")
    private String spuName;

    @Schema(description = "商品图片")
    private String picUrl;

    @Schema(description = "商品数量")
    private Integer count;

    @Schema(description = "是否展示价格")
    private Boolean showPrice;

    @Schema(description = "实付金额（分）：送礼人可见；收礼人仅当 showPriceToReceiver=true 时可见")
    private Integer payPrice;

    @Schema(description = "是否展示酒类成年提示")
    private Boolean requireAdultTip;

    // ========== 收货与物流（按角色最小化脱敏） ==========

    @Schema(description = "收货人姓名（送礼人视角脱敏，收礼人视角完整）")
    private String receiverName;

    @Schema(description = "收货人手机号（送礼人视角脱敏，收礼人视角完整）")
    private String receiverMobile;

    @Schema(description = "收货地区编号")
    private Integer receiverAreaId;

    @Schema(description = "收货详细地址（送礼人视角脱敏，收礼人视角完整）")
    private String receiverDetailAddress;

    @Schema(description = "发货时间")
    private LocalDateTime deliveryTime;

    @Schema(description = "收货时间")
    private LocalDateTime receiveTime;

    @Schema(description = "物流单号（已发货后授权可见）")
    private String logisticsNo;

    @Schema(description = "物流轨迹列表")
    private List<ExpressTrackRespDTO> logisticsTracks;

    @Schema(description = "物流不可用原因（如尚未发货或外部查询未配置时如实提示，不伪造轨迹）")
    private String logisticsUnavailableReason;

    // ========== 取消、退款与积分（仅送礼人视角或相关结果可见） ==========

    @Schema(description = "订单取消时间")
    private LocalDateTime cancelTime;

    @Schema(description = "订单退款状态（TradeOrderRefundStatusEnum）")
    private Integer refundStatus;

    @Schema(description = "订单退款金额（分）：仅送礼人视角返回")
    private Integer refundPrice;

    @Schema(description = "礼赠积分状态：NONE/PENDING_CONFIRM/GRANTED/REVERSED（仅送礼人视角返回）")
    private String pointGrantStatus;

    @Schema(description = "礼赠积分归属规则快照（仅送礼人视角返回）")
    private String pointOwner;

}
