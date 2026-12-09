package cn.iocoder.yudao.module.trade.controller.app.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 交易订单支付结果轮询 Response VO")
@Data
public class AppTradeOrderPayStatusPollRespVO {

    public static final String STATUS_PAID = "PAID";
    public static final String STATUS_PENDING_CONFIRM = "PENDING_CONFIRM";
    public static final String STATUS_CLOSED = "CLOSED";
    public static final String STATUS_AMOUNT_MISMATCH = "AMOUNT_MISMATCH";

    @Schema(description = "交易订单编号", example = "1024")
    private Long orderId;

    @Schema(description = "交易订单号", example = "o202612090001")
    private String orderNo;

    @Schema(description = "支付订单编号", example = "2048")
    private Long payOrderId;

    @Schema(description = "订单实付金额（分）", example = "10000")
    private Integer payPrice;

    @Schema(description = "轮询状态：PAID / PENDING_CONFIRM / CLOSED / AMOUNT_MISMATCH", example = "PENDING_CONFIRM")
    private String pollStatus;

    @Schema(description = "面向用户的状态说明", example = "支付结果确认中，请稍候，请勿重复支付")
    private String message;

    @Schema(description = "当前是否允许重新发起支付", example = "false")
    private Boolean canRetryPay;

}
